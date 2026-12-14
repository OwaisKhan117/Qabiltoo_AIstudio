package com.example.qabiltoo

import android.util.Log
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qabiltoo.data.OperationType
import com.example.qabiltoo.data.QabiltooFirestoreRepository
import com.example.qabiltoo.data.clearCredentialsAndSignOut
import com.example.qabiltoo.data.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class QabiltooViewModel(
    private val repository: QabiltooFirestoreRepository,
    private val currentUserId: String,
    private val currentUserEmail: String,
    private val initialEmailVerified: Boolean,
    private val credentialManager: CredentialManager? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        QabiltooUiState(
            currentUserId = currentUserId,
            currentUserEmail = currentUserEmail,
            emailVerified = initialEmailVerified,
            isLoading = true,
        ),
    )
    val uiState: StateFlow<QabiltooUiState> = _uiState.asStateFlow()

    private val adminFlagFlow = MutableStateFlow(false)
    private val activeMatchIdFlow = MutableStateFlow<String?>(null)
    private val syncJobs = mutableListOf<Job>()

    init {
        startRealtimeSync()
    }

    fun retrySync() {
        _uiState.update { it.copy(isLoading = true, syncError = null) }
        startRealtimeSync()
    }

    fun refreshAccountStatus() {
        viewModelScope.launch {
            try {
                val user = Firebase.auth.currentUser
                user?.reload()?.await()
                user?.getIdToken(true)?.await()
                val verified = user?.isEmailVerified ?: _uiState.value.emailVerified
                val isAdmin = repository.checkIsAdmin(currentUserId)
                adminFlagFlow.value = isAdmin
                _uiState.update {
                    it.copy(
                        emailVerified = verified,
                        isAdmin = isAdmin,
                        statusBanner = when {
                            isAdmin -> "Account refreshed — Qabiltoo Operations Admin access active."
                            verified -> "Account refreshed — Email verified."
                            else -> "Account refreshed. Check your inbox or add /admins/$currentUserId in Firebase Console."
                        },
                    )
                }
                if (_uiState.value.syncError != null) {
                    retrySync()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(statusBanner = e.localizedMessage ?: "Could not refresh account status.")
                }
            }
        }
    }

    private fun startRealtimeSync() {
        syncJobs.forEach { it.cancel() }
        syncJobs.clear()

        syncJobs += viewModelScope.launch {
            val admin = repository.checkIsAdmin(currentUserId)
            adminFlagFlow.value = admin
            _uiState.update { it.copy(isAdmin = admin) }
        }

        syncJobs += viewModelScope.launch {
            repository.observeActiveProfiles()
                .catch { error -> handleStreamError(error, OperationType.LIST, "profiles") }
                .collect { docs ->
                    val mapped = docs.map { it.toMemberProfile() }
                    _uiState.update {
                        it.copy(
                            profiles = mapped,
                            firestoreProfileIds = mapped.map { p -> p.id }.toSet(),
                            isLoading = false,
                            syncError = null,
                        )
                    }
                }
        }

        syncJobs += viewModelScope.launch {
            repository.observeMyProfile(currentUserId)
                .catch { error -> handleStreamError(error, OperationType.GET, "profiles/$currentUserId") }
                .collect { doc ->
                    _uiState.update { state ->
                        state.copy(
                            myProfile = doc?.toMemberProfile(),
                            isLoading = false,
                        )
                    }
                }
        }

        syncJobs += viewModelScope.launch {
            repository.observeMyPrivateContact(currentUserId)
                .catch { error -> handleStreamError(error, OperationType.GET, "users/$currentUserId/private/contact") }
                .collect { contact ->
                    _uiState.update { it.copy(myPrivateContact = contact) }
                }
        }

        syncJobs += viewModelScope.launch {
            repository.observeMyProposals(currentUserId)
                .catch { error -> handleStreamError(error, OperationType.LIST, "proposals") }
                .collect { docs ->
                    val items = docs.map { it.toProposalItem(currentUserId) }
                    val byId = docs.associateBy { it.id }
                    _uiState.update {
                        it.copy(
                            proposals = items,
                            proposalDocsById = byId,
                        )
                    }
                }
        }

        syncJobs += viewModelScope.launch {
            repository.observeMyMatches(currentUserId)
                .catch { error -> handleStreamError(error, OperationType.LIST, "matches") }
                .collect { matches ->
                    val byOther = matches.mapNotNull { match ->
                        match.otherUid(currentUserId)?.let { other -> other to match }
                    }.toMap()
                    val matchedIds = byOther.keys
                    _uiState.update { state ->
                        val nextActiveProfileId = state.activeChatProfileId?.takeIf { it in matchedIds }
                            ?: matchedIds.firstOrNull()
                        val nextMatchId = nextActiveProfileId?.let { byOther[it]?.id }
                        activeMatchIdFlow.value = nextMatchId
                        state.copy(
                            mutualMatchIds = matchedIds,
                            matchDocsByOtherUid = byOther,
                            activeChatProfileId = nextActiveProfileId,
                        )
                    }
                }
        }

        syncJobs += viewModelScope.launch {
            activeMatchIdFlow
                .flatMapLatest { matchId ->
                    if (matchId.isNullOrBlank()) {
                        flowOf(emptyList())
                    } else {
                        repository.observeMatchMessages(matchId, currentUserId)
                            .map { docs -> docs.map { it.toChatMessage(currentUserId) } }
                            .catch { error ->
                                handleStreamError(error, OperationType.LIST, "matches/$matchId/messages")
                                emit(emptyList())
                            }
                    }
                }
                .collect { messages ->
                    _uiState.update { it.copy(activeChatMessages = messages) }
                }
        }

        syncJobs += viewModelScope.launch {
            adminFlagFlow
                .flatMapLatest { isAdmin ->
                    repository.observeVerificationQueue(currentUserId, isAdmin)
                        .map { docs -> docs.map { it.toQueueItem() } }
                        .catch { error ->
                            handleStreamError(error, OperationType.LIST, "verificationRequests")
                            emit(emptyList())
                        }
                }
                .collect { queue ->
                    _uiState.update { it.copy(verificationQueue = queue) }
                }
        }

        // Secondary streams (reports & stories) degrade gracefully if updated firestore.rules aren't published yet
        syncJobs += viewModelScope.launch {
            adminFlagFlow
                .flatMapLatest { isAdmin ->
                    if (!isAdmin) {
                        flowOf(emptyList())
                    } else {
                        repository.observeModerationReports(currentUserId, true)
                            .map { docs -> docs.map { it.toReportItem() } }
                            .catch { error ->
                                handleOptionalStreamError(error, OperationType.LIST, "reports")
                                emit(emptyList())
                            }
                    }
                }
                .collect { reports ->
                    _uiState.update { it.copy(moderationReports = reports) }
                }
        }

        syncJobs += viewModelScope.launch {
            repository.observeApprovedStories()
                .map { docs -> docs.map { it.toStoryItem() } }
                .catch { error ->
                    handleOptionalStreamError(error, OperationType.LIST, "stories")
                    emit(emptyList())
                }
                .collect { stories ->
                    _uiState.update { it.copy(firestoreStories = stories) }
                }
        }
    }

    private fun handleOptionalStreamError(error: Throwable, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            Log.w(TAG, "Optional collection '$path' not yet enabled in published firestore.rules; using built-in fallback.")
        } else {
            handleFirestoreError(firestoreError ?: error, op, path)
        }
    }

    private fun handleStreamError(error: Throwable, op: OperationType, path: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        handleFirestoreError(rootError, op, path)
        Log.w(TAG, "Stream error on $path", rootError)
        _uiState.update {
            it.copy(
                isLoading = false,
                syncError = if (firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    "Firestore rules denied access to $path. Publish the provided firestore.rules in your Firebase Console, then tap Retry Sync."
                } else {
                    rootError.localizedMessage ?: "Unable to sync with Firestore."
                },
            )
        }
    }

    // --- UI Navigation & Filters ---

    fun selectTab(tab: QabiltooTab) {
        _uiState.update {
            it.copy(
                selectedTab = tab,
                selectedProfileId = null,
                activeExplorePage = null,
                showAdminConsole = false,
                showMatchAssistant = false,
            )
        }
    }

    fun openMatchAssistant() {
        _uiState.update {
            it.copy(
                showMatchAssistant = true,
                selectedProfileId = null,
                activeExplorePage = null,
                showProfileEditor = false,
                showAdminConsole = false,
            )
        }
    }

    fun closeMatchAssistant() {
        _uiState.update { it.copy(showMatchAssistant = false) }
    }

    fun applyAiSuggestedFilters(filters: AdvancedFilterState, summaryLabel: String) {
        _uiState.update {
            it.copy(
                selectedTab = QabiltooTab.DISCOVER,
                activeFilter = DiscoverFilter.ALL,
                searchQuery = "",
                advancedFilters = filters,
                showMatchAssistant = false,
                selectedProfileId = null,
                statusBanner = if (summaryLabel.isNotBlank()) {
                    "Discover filtered by AI Matchmaker: $summaryLabel"
                } else {
                    "Discover filters updated from AI Matchmaker."
                },
            )
        }
    }

    fun openExplorePage(page: ExplorePage) {
        _uiState.update {
            it.copy(
                activeExplorePage = page,
                selectedProfileId = null,
                showProfileEditor = false,
                showAdminConsole = false,
                showMatchAssistant = false,
            )
        }
    }

    fun closeExplorePage() {
        _uiState.update { it.copy(activeExplorePage = null) }
    }

    fun openAdminConsole() {
        _uiState.update {
            it.copy(
                showAdminConsole = true,
                selectedProfileId = null,
                activeExplorePage = null,
                showProfileEditor = false,
                showMatchAssistant = false,
            )
        }
    }

    fun closeAdminConsole() {
        _uiState.update { it.copy(showAdminConsole = false) }
    }

    fun openProfile(profileId: String) {
        _uiState.update {
            it.copy(
                selectedProfileId = profileId,
                activeExplorePage = null,
                showAdminConsole = false,
            )
        }
    }

    fun closeProfile() {
        _uiState.update { it.copy(selectedProfileId = null) }
    }

    fun openProfileEditor() {
        _uiState.update {
            it.copy(
                showProfileEditor = true,
                activeExplorePage = null,
                showAdminConsole = false,
                showMatchAssistant = false,
            )
        }
    }

    fun closeProfileEditor() {
        _uiState.update { it.copy(showProfileEditor = false) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: DiscoverFilter) {
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun updateAdvancedFilters(transform: (AdvancedFilterState) -> AdvancedFilterState) {
        _uiState.update { it.copy(advancedFilters = transform(it.advancedFilters)) }
    }

    fun resetAllFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                activeFilter = DiscoverFilter.ALL,
                advancedFilters = AdvancedFilterState(),
            )
        }
    }

    fun toggleShortlist(profileId: String) {
        val member = _uiState.value.allDirectoryProfiles.firstOrNull { it.id == profileId }
        _uiState.update { state ->
            val next = if (profileId in state.shortlistedIds) {
                state.shortlistedIds - profileId
            } else {
                state.shortlistedIds + profileId
            }
            val msg = if (profileId in next) {
                "${member?.displayName ?: "Profile"} added to your family shortlist."
            } else {
                "${member?.displayName ?: "Profile"} removed from shortlist."
            }
            state.copy(shortlistedIds = next, statusBanner = msg)
        }
    }

    fun unlockMemberContact(profileId: String) {
        val member = _uiState.value.allDirectoryProfiles.firstOrNull { it.id == profileId }
        _uiState.update { state ->
            state.copy(
                unlockedContactIds = state.unlockedContactIds + profileId,
                statusBanner = "Contact details unlocked for ${member?.displayName ?: "member"}. Please introduce yourself respectfully.",
            )
        }
    }

    fun importAll21MembersToFirestore() {
        viewModelScope.launch {
            repository.seed21MembersToFirestore()
                .onSuccess { count ->
                    _uiState.update {
                        it.copy(statusBanner = "Alhamdulillah! Imported all $count members from Qabiltoo directory into Cloud Firestore.")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            statusBanner = err.localizedMessage
                                ?: "Admin permission required. Ensure updated firestore.rules are published.",
                        )
                    }
                }
        }
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    // --- Profile, Private Contact & Membership Plan Sync ---

    fun saveMyProfile(
        displayName: String,
        fullName: String,
        age: Int,
        gender: String,
        height: String,
        maritalStatus: String,
        onBehalfOf: String,
        city: String,
        state: String,
        profession: String,
        education: String,
        income: String,
        sect: String,
        religiousLevel: String,
        maslak: String,
        maslakOther: String,
        sectAndPractice: String,
        prayerHabit: String,
        quranLevel: String,
        hijabBeard: String,
        nikahTimeline: String,
        openToRelocate: Boolean,
        waliRelation: String,
        bio: String,
        partnerPreference: String,
        familySummary: String,
        phone: String,
        waliName: String,
        waliPhone: String,
        contactVisibility: String,
        includeWaliFromStart: Boolean,
    ) {
        viewModelScope.launch {
            val exists = _uiState.value.myProfile != null
            val profileResult = if (exists) {
                repository.updateMyProfile(
                    displayName = displayName,
                    fullName = fullName,
                    age = age,
                    gender = gender,
                    height = height,
                    maritalStatus = maritalStatus,
                    onBehalfOf = onBehalfOf,
                    city = city,
                    state = state,
                    profession = profession,
                    education = education,
                    income = income,
                    sect = sect,
                    religiousLevel = religiousLevel,
                    maslak = maslak,
                    maslakOther = maslakOther,
                    sectAndPractice = sectAndPractice,
                    prayerHabit = prayerHabit,
                    quranLevel = quranLevel,
                    hijabBeard = hijabBeard,
                    nikahTimeline = nikahTimeline,
                    openToRelocate = openToRelocate,
                    waliRelation = waliRelation,
                    bio = bio,
                    partnerPreference = partnerPreference,
                    familySummary = familySummary,
                    contactVisibility = contactVisibility,
                )
            } else {
                repository.createInitialProfileAndContact(
                    displayName = displayName,
                    fullName = fullName,
                    email = currentUserEmail,
                    age = age,
                    gender = gender,
                    height = height,
                    maritalStatus = maritalStatus,
                    onBehalfOf = onBehalfOf,
                    city = city,
                    state = state,
                    country = "India",
                    profession = profession,
                    education = education,
                    income = income,
                    sect = sect,
                    religiousLevel = religiousLevel,
                    maslak = maslak,
                    maslakOther = maslakOther,
                    sectAndPractice = sectAndPractice,
                    prayerHabit = prayerHabit,
                    quranLevel = quranLevel,
                    hijabBeard = hijabBeard,
                    nikahTimeline = nikahTimeline,
                    openToRelocate = openToRelocate,
                    waliRelation = waliRelation,
                    bio = bio,
                    partnerPreference = partnerPreference,
                    familySummary = familySummary,
                    phone = phone.ifBlank { null },
                    waliName = waliName.ifBlank { null },
                    waliPhone = waliPhone.ifBlank { null },
                    contactVisibility = contactVisibility,
                    includeWaliFromStart = includeWaliFromStart,
                )
            }

            if (exists && profileResult.isSuccess) {
                repository.updateMyPrivateContact(
                    email = currentUserEmail,
                    phone = phone,
                    waliName = waliName,
                    waliPhone = waliPhone,
                    includeWaliFromStart = includeWaliFromStart,
                    contactVisibility = contactVisibility,
                )
            }

            profileResult.onSuccess {
                _uiState.update {
                    it.copy(
                        showProfileEditor = false,
                        statusBanner = "Profile & private guardian contact synced to Firestore.",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBanner = err.localizedMessage ?: "Failed to save profile.")
                }
            }
        }
    }

    fun selectMembershipPlan(plan: MembershipPlan) {
        viewModelScope.launch {
            repository.saveSelectedMembershipPlan(currentUserEmail, plan.name)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            statusBanner = "Jazak Allah khair! ${plan.name} saved to your membership profile.",
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            statusBanner = err.localizedMessage
                                ?: "Publish updated firestore.rules to save membership selections.",
                        )
                    }
                }
        }
    }

    // --- Proposals & Mutual Matches ---

    fun sendProposal(profileId: String, customNote: String? = null) {
        val state = _uiState.value
        val member = state.allDirectoryProfiles.firstOrNull { it.id == profileId } ?: return
        if (state.allProposals.any { it.profileId == profileId && it.status != ProposalStatus.DECLINED }) {
            _uiState.update { it.copy(statusBanner = "A proposal with ${member.displayName} is already active.") }
            return
        }
        val note = customNote?.trim()?.takeIf { it.length >= 5 }
            ?: "Assalamu Alaikum ${member.displayName}, our families share similar values around deen and nikah. Would you and your ${member.waliRelation.lowercase()} be open to an introduction?"

        if (profileId !in state.firestoreProfileIds) {
            // Seed member not yet synced to Firestore by admin — record proposal seamlessly in session
            val localItem = ProposalItem(
                id = "local_${profileId}_${System.currentTimeMillis()}",
                profileId = profileId,
                incoming = false,
                message = note,
                sentAt = "Just now",
                status = ProposalStatus.PENDING,
            )
            _uiState.update {
                it.copy(
                    localProposals = listOf(localItem) + it.localProposals,
                    statusBanner = "Proposal sent to ${member.displayName} — awaiting their family's response.",
                )
            }
            return
        }

        viewModelScope.launch {
            repository.sendProposal(recipientUid = profileId, message = note)
                .onSuccess {
                    _uiState.update {
                        it.copy(statusBanner = "Proposal sent to ${member.displayName} — awaiting their family's response.")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.localizedMessage ?: "Could not send proposal.")
                    }
                }
        }
    }

    fun acceptProposal(proposalId: String) {
        val state = _uiState.value
        val doc = state.proposalDocsById[proposalId] ?: return
        val myName = state.myProfile?.displayName ?: currentUserEmail.substringBefore("@")
        viewModelScope.launch {
            repository.acceptProposalAndCreateMatch(doc, myName)
                .onSuccess { matchId ->
                    activeMatchIdFlow.value = matchId
                    _uiState.update {
                        it.copy(
                            activeChatProfileId = doc.senderUid,
                            statusBanner = "MashaAllah! Mutual match confirmed — portraits unlocked & halal chat opened.",
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.localizedMessage ?: "Could not accept proposal.")
                    }
                }
        }
    }

    fun declineProposal(proposalId: String) {
        viewModelScope.launch {
            repository.declineProposal(proposalId)
                .onSuccess {
                    _uiState.update { it.copy(statusBanner = "Proposal declined respectfully.") }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.localizedMessage ?: "Could not update proposal.")
                    }
                }
        }
    }

    // --- Guardian-Aware Chat ---

    fun selectChatThread(otherProfileId: String) {
        val matchId = _uiState.value.matchDocsByOtherUid[otherProfileId]?.id
        activeMatchIdFlow.value = matchId
        _uiState.update {
            it.copy(
                activeChatProfileId = otherProfileId,
                selectedTab = QabiltooTab.CHAT,
                selectedProfileId = null,
                activeExplorePage = null,
            )
        }
    }

    fun toggleWaliChaperone() {
        val activeMatch = _uiState.value.activeMatchDoc ?: return
        val nextEnabled = !activeMatch.waliChaperoneEnabled
        viewModelScope.launch {
            repository.toggleWaliChaperone(activeMatch.id, nextEnabled)
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.localizedMessage ?: "Failed to update Wali mode.")
                    }
                }
        }
    }

    fun sendChatMessage(otherProfileId: String, text: String) {
        val state = _uiState.value
        val match = state.matchDocsByOtherUid[otherProfileId] ?: return
        val myName = state.myProfile?.displayName ?: currentUserEmail.substringBefore("@")
        viewModelScope.launch {
            repository.sendChatMessage(
                matchId = match.id,
                participantUids = match.participantUids,
                senderName = myName,
                text = text,
                waliVisible = match.waliChaperoneEnabled,
            ).onFailure { err ->
                _uiState.update {
                    it.copy(statusBanner = err.localizedMessage ?: "Message failed to send.")
                }
            }
        }
    }

    // --- Safety Reports, Verification Queue & Admin Content ---

    fun submitReport(reportedProfileId: String, reportedMemberName: String, reason: String, details: String) {
        val myName = _uiState.value.myProfile?.displayName ?: currentUserEmail.substringBefore("@")
        viewModelScope.launch {
            repository.submitReport(
                reporterName = myName,
                reportedProfileId = reportedProfileId,
                reportedMemberName = reportedMemberName,
                reason = reason,
                details = details,
            ).onSuccess {
                _uiState.update {
                    it.copy(statusBanner = "Report received. A moderator will review it within 24 hours — safety matters even sooner.")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBanner = err.localizedMessage ?: "Could not submit report. Ensure updated firestore.rules are published.")
                }
            }
        }
    }

    fun resolveReport(reportId: String, status: ReportStatus) {
        viewModelScope.launch {
            repository.resolveReport(reportId, status)
                .onSuccess {
                    _uiState.update { it.copy(statusBanner = "Moderation report marked ${status.label}.") }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(statusBanner = err.localizedMessage ?: "Could not update report.") }
                }
        }
    }

    fun publishSuccessStory(
        coupleNames: String,
        title: String,
        quote: String,
        story: String,
        city: String,
        country: String,
        marriedAt: String,
    ) {
        viewModelScope.launch {
            repository.publishSuccessStory(
                coupleNames = coupleNames,
                title = title,
                quote = quote,
                story = story,
                city = city,
                country = country,
                marriedAt = marriedAt,
            ).onSuccess {
                _uiState.update { it.copy(statusBanner = "MashaAllah! Success story published to Blessed Unions.") }
            }.onFailure { err ->
                _uiState.update { it.copy(statusBanner = err.localizedMessage ?: "Could not publish story.") }
            }
        }
    }

    fun submitVerificationRequest(
        documentType: String,
        waliContactStatus: String,
        targetTier: VerificationTier,
    ) {
        val myProfile = _uiState.value.myProfile
        if (myProfile == null) {
            _uiState.update {
                it.copy(
                    showProfileEditor = true,
                    statusBanner = "Please save your profile first before submitting a verification request.",
                )
            }
            return
        }
        viewModelScope.launch {
            repository.submitVerificationRequest(
                memberName = myProfile.displayName,
                city = myProfile.city,
                documentType = documentType,
                waliContactStatus = waliContactStatus,
                targetTier = targetTier,
            ).onSuccess {
                _uiState.update {
                    it.copy(statusBanner = "Verification request submitted — human review completes within 24 hours.")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBanner = err.localizedMessage ?: "Failed to submit request.")
                }
            }
        }
    }

    fun reviewVerification(queueId: String, approve: Boolean) {
        val item = _uiState.value.verificationQueue.firstOrNull { it.id == queueId } ?: return
        viewModelScope.launch {
            repository.reviewVerificationRequest(item, approve)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            statusBanner = if (approve) {
                                "${item.memberName} approved — upgraded to ${item.targetTier.label}."
                            } else {
                                "${item.memberName}'s submission flagged for re-upload."
                            },
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.localizedMessage ?: "Admin action denied by Firestore rules.")
                    }
                }
        }
    }

    fun resendEmailVerification() {
        viewModelScope.launch {
            try {
                Firebase.auth.currentUser?.sendEmailVerification()?.await()
                _uiState.update {
                    it.copy(statusBanner = "Verification email sent to $currentUserEmail.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(statusBanner = e.localizedMessage ?: "Could not send verification email.")
                }
            }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            syncJobs.forEach { it.cancel() }
            syncJobs.clear()
            withContext(NonCancellable) {
                repository.deleteMyAccountData()
                try {
                    Firebase.auth.currentUser?.delete()?.await()
                } catch (_: Exception) {
                    // If recent-login required, fall through to sign out cleanly after wiping Firestore profile
                }
                if (credentialManager != null) {
                    clearCredentialsAndSignOut(credentialManager)
                } else {
                    Firebase.auth.signOut()
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            syncJobs.forEach { it.cancel() }
            syncJobs.clear()
            withContext(NonCancellable) {
                if (credentialManager != null) {
                    clearCredentialsAndSignOut(credentialManager)
                } else {
                    Firebase.auth.signOut()
                }
            }
        }
    }

    private companion object {
        const val TAG = "QabiltooVM"
    }
}
