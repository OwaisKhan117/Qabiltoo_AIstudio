package com.example.qabiltoo

import android.util.Log
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qabiltoo.data.OperationType
import com.example.qabiltoo.data.PasswordSecurityHelper
import com.example.qabiltoo.data.QabiltooFirestoreRepository
import com.example.qabiltoo.data.clearCredentialsAndSignOut
import com.example.qabiltoo.data.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class QabiltooViewModel(
    private val repository: QabiltooFirestoreRepository,
    private val currentUserId: String,
    private val currentUserEmail: String,
    private val currentUserPhone: String = "",
    private val initialEmailVerified: Boolean,
    private val credentialManager: CredentialManager? = null,
) : ViewModel() {

    // Start with isLoading = false so the Home/Discover experience renders instantaneously without blocking on network streams
    private val _uiState = MutableStateFlow(
        QabiltooUiState(
            currentUserId = currentUserId,
            currentUserEmail = currentUserEmail,
            currentUserPhone = currentUserPhone,
            emailVerified = initialEmailVerified,
            isLoading = false,
        ),
    )
    val uiState: StateFlow<QabiltooUiState> = _uiState.asStateFlow()

    private val adminFlagFlow = MutableStateFlow(false)
    private val myGenderFlow = MutableStateFlow<String?>(null)
    private val rawSearchInputFlow = MutableStateFlow("")
    private val activeMatchIdFlow = MutableStateFlow<String?>(null)
    private val syncJobs = mutableListOf<Job>()

    init {
        viewModelScope.launch {
            rawSearchInputFlow
                .debounce(300)
                .distinctUntilChanged()
                .collect { debounced ->
                    _uiState.update { it.copy(searchQuery = debounced) }
                }
        }
        startRealtimeSync()
    }

    fun retrySync() {
        _uiState.update { it.copy(syncError = null) }
        startRealtimeSync()
    }

    fun refreshAccountStatus() {
        viewModelScope.launch {
            try {
                val user = Firebase.auth.currentUser
                withContext(Dispatchers.IO) {
                    user?.reload()?.await()
                }
                val (verified, isAdmin) = coroutineScope {
                    val tokenTask = async(Dispatchers.IO) { user?.getIdToken(true)?.await() }
                    val adminTask = async(Dispatchers.IO) { repository.checkIsAdmin(currentUserId) }
                    tokenTask.await()
                    val adminResult = adminTask.await()
                    (user?.isEmailVerified ?: _uiState.value.emailVerified) to adminResult
                }
                adminFlagFlow.value = isAdmin
                _uiState.update {
                    it.copy(
                        emailVerified = verified,
                        isAdmin = isAdmin,
                        statusBanner = when {
                            isAdmin -> "Account refreshed — Qabiltoo Operations Admin access active."
                            verified -> "Account refreshed — Email verified."
                            else -> "Account refreshed."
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

        // Priority 1: Core user profile & admin status (fastest startup)
        syncJobs += viewModelScope.launch {
            val admin = repository.checkIsAdmin(currentUserId)
            adminFlagFlow.value = admin
            _uiState.update { it.copy(isAdmin = admin) }
            repository.migrateLegacyProfilesIfNeeded(isAdmin = admin)
        }

        syncJobs += viewModelScope.launch {
            repository.observeMyProfile(currentUserId)
                .map { it?.toMemberProfile() }
                .distinctUntilChanged()
                .flowOn(Dispatchers.Default)
                .catch { error ->
                    _uiState.update { it.copy(hasLoadedMyProfile = true) }
                    handleStreamError(error, OperationType.GET, "profiles/$currentUserId")
                }
                .collect { profile ->
                    myGenderFlow.value = profile?.gender
                    _uiState.update { state ->
                        state.copy(
                            myProfile = profile,
                            hasLoadedMyProfile = true,
                            isLoading = false,
                        )
                    }
                }
        }

        syncJobs += viewModelScope.launch {
            repository.observeMyPrivateContact(currentUserId)
                .distinctUntilChanged()
                .flowOn(Dispatchers.Default)
                .catch { error -> handleStreamError(error, OperationType.GET, "users/$currentUserId/private/contact") }
                .collect { contact ->
                    _uiState.update { it.copy(myPrivateContact = contact) }
                }
        }

        syncJobs += viewModelScope.launch {
            repository.observeBlockedProfileIds(currentUserId)
                .distinctUntilChanged()
                .catch { error -> handleOptionalStreamError(error, OperationType.LIST, "users/$currentUserId/blocked") }
                .collect { blocked ->
                    _uiState.update { it.copy(blockedProfileIds = blocked) }
                }
        }

        syncJobs += viewModelScope.launch {
            combine(myGenderFlow, adminFlagFlow) { gender, isAdmin -> gender to isAdmin }
                .distinctUntilChanged()
                .flatMapLatest { (gender, isAdmin) ->
                    repository.observeActiveProfiles(myGender = gender, isAdmin = isAdmin)
                        .map { docs ->
                            val mapped = docs.map { it.toMemberProfile() }
                            mapped to mapped.mapTo(HashSet(mapped.size)) { p -> p.id }
                        }
                        .flowOn(Dispatchers.Default)
                        .catch { error -> handleStreamError(error, OperationType.LIST, "profiles") }
                }
                .collect { (mapped, ids) ->
                    _uiState.update {
                        it.copy(
                            profiles = mapped,
                            firestoreProfileIds = ids,
                            isLoading = false,
                            syncError = null,
                        )
                    }
                }
        }

        // Priority 2: Proposals, Photo Requests & Matches — slightly staggered so first frame paints instantaneously
        syncJobs += viewModelScope.launch {
            delay(120)
            repository.observeMyProposals(currentUserId)
                .map { docs ->
                    docs.map { it.toProposalItem(currentUserId) } to docs.associateBy { it.id }
                }
                .distinctUntilChanged()
                .flowOn(Dispatchers.Default)
                .catch { error -> handleStreamError(error, OperationType.LIST, "proposals") }
                .collect { (items, byId) ->
                    _uiState.update {
                        it.copy(
                            proposals = items,
                            proposalDocsById = byId,
                        )
                    }
                }
        }

        syncJobs += viewModelScope.launch {
            delay(140)
            repository.observeMyPhotoRequests(currentUserId)
                .map { docs -> docs.map { it.toPhotoRequestItem(currentUserId) } }
                .distinctUntilChanged()
                .flowOn(Dispatchers.Default)
                .catch { error -> handleOptionalStreamError(error, OperationType.LIST, "photoRequests") }
                .collect { items ->
                    _uiState.update { it.copy(photoRequests = items) }
                }
        }

        syncJobs += viewModelScope.launch {
            delay(160)
            repository.observeMyMatches(currentUserId)
                .map { matches ->
                    matches.mapNotNull { match ->
                        match.otherUid(currentUserId)?.let { other -> other to match }
                    }.toMap()
                }
                .distinctUntilChanged()
                .flowOn(Dispatchers.Default)
                .catch { error -> handleStreamError(error, OperationType.LIST, "matches") }
                .collect { byOther ->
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
                            .flowOn(Dispatchers.Default)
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

        // Priority 3: Deferred secondary & admin-only streams so first frame renders with zero network contention
        syncJobs += viewModelScope.launch {
            delay(300)
            adminFlagFlow
                .flatMapLatest { isAdmin ->
                    repository.observeVerificationQueue(currentUserId, isAdmin)
                        .map { docs -> docs.map { it.toQueueItem() } }
                        .flowOn(Dispatchers.Default)
                        .catch { error ->
                            handleOptionalStreamError(error, OperationType.LIST, "verificationRequests")
                            emit(emptyList())
                        }
                }
                .collect { queue ->
                    _uiState.update { it.copy(verificationQueue = queue) }
                }
        }

        syncJobs += viewModelScope.launch {
            delay(400)
            adminFlagFlow
                .flatMapLatest { isAdmin ->
                    if (!isAdmin) {
                        flowOf(emptyList())
                    } else {
                        repository.observeModerationReports(currentUserId, true)
                            .map { docs -> docs.map { it.toReportItem() } }
                            .flowOn(Dispatchers.Default)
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
            delay(400)
            adminFlagFlow
                .flatMapLatest { isAdmin ->
                    if (!isAdmin) {
                        flowOf(emptyList())
                    } else {
                        repository.observeAllUnlimitedLeads()
                            .map { docs -> docs.map { it.toLeadItem() } }
                            .flowOn(Dispatchers.Default)
                            .catch { error ->
                                handleOptionalStreamError(error, OperationType.LIST, "unlimitedLeads")
                                emit(emptyList())
                            }
                    }
                }
                .collect { leads ->
                    _uiState.update { it.copy(unlimitedLeads = leads) }
                }
        }

        syncJobs += viewModelScope.launch {
            delay(500)
            repository.observeApprovedStories()
                .map { docs -> docs.map { it.toStoryItem() } }
                .flowOn(Dispatchers.Default)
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
            Log.w(TAG, "Optional collection '$path' permission notice; using safe fallback.")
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
                    "Firestore rules denied access to $path. Publish firestore.rules, then tap Retry Sync."
                } else {
                    rootError.localizedMessage ?: "Unable to sync with Firestore."
                },
            )
        }
    }

    // --- UI Navigation & Filters ---

    private var returnToAdminAfterProfile = false

    fun selectTab(tab: QabiltooTab) {
        returnToAdminAfterProfile = false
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
        returnToAdminAfterProfile = false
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
        rawSearchInputFlow.value = ""
        _uiState.update {
            it.copy(
                selectedTab = QabiltooTab.DISCOVER,
                activeFilter = DiscoverFilter.BEST_MATCHES,
                rawSearchQuery = "",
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
        returnToAdminAfterProfile = false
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
        if (!_uiState.value.isAdmin) {
            _uiState.update { it.copy(statusBanner = "Admin panel is restricted to authorized Qabiltoo administrators.") }
            return
        }
        returnToAdminAfterProfile = false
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
        returnToAdminAfterProfile = false
        _uiState.update { it.copy(showAdminConsole = false) }
    }

    fun openProfile(profileId: String) {
        val current = _uiState.value
        returnToAdminAfterProfile = current.showAdminConsole
        _uiState.update {
            it.copy(
                selectedProfileId = profileId,
                activeExplorePage = null,
                showAdminConsole = false,
            )
        }
    }

    fun closeProfile() {
        val restoreAdmin = returnToAdminAfterProfile
        returnToAdminAfterProfile = false
        _uiState.update {
            it.copy(
                selectedProfileId = null,
                showAdminConsole = restoreAdmin && it.isAdmin,
            )
        }
    }

    fun openProfileEditor() {
        returnToAdminAfterProfile = false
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
        _uiState.update { it.copy(rawSearchQuery = query) }
        rawSearchInputFlow.value = query
    }

    fun selectFilter(filter: DiscoverFilter) {
        _uiState.update { it.copy(activeFilter = filter) }
    }

    fun updateAdvancedFilters(transform: (AdvancedFilterState) -> AdvancedFilterState) {
        _uiState.update { it.copy(advancedFilters = transform(it.advancedFilters)) }
    }

    fun resetAllFilters() {
        rawSearchInputFlow.value = ""
        _uiState.update {
            it.copy(
                rawSearchQuery = "",
                searchQuery = "",
                activeFilter = DiscoverFilter.BEST_MATCHES,
                advancedFilters = AdvancedFilterState(),
            )
        }
    }

    fun blockMember(profileId: String) {
        val member = _uiState.value.findDirectoryProfile(profileId) ?: return
        _uiState.update { state ->
            state.copy(
                blockedProfileIds = state.blockedProfileIds + profileId,
                selectedProfileId = if (state.selectedProfileId == profileId) null else state.selectedProfileId,
                statusBanner = "${member.displayName} has been blocked and hidden from your Discover feed.",
            )
        }
        viewModelScope.launch {
            repository.blockMember(profileId, member.displayName)
        }
    }

    fun unblockMember(profileId: String) {
        val member = _uiState.value.findDirectoryProfile(profileId)
        _uiState.update { state ->
            state.copy(
                blockedProfileIds = state.blockedProfileIds - profileId,
                statusBanner = "${member?.displayName ?: "Member"} unblocked.",
            )
        }
        viewModelScope.launch {
            repository.unblockMember(profileId)
        }
    }

    fun savePasswordSecurityHash(rawPassword: String) {
        if (rawPassword.length < 8) return
        viewModelScope.launch(Dispatchers.Default) {
            val hashed = PasswordSecurityHelper.hashPassword(rawPassword)
            repository.savePasswordSecurityHash(
                encodedHash = hashed.encodedHash,
                algorithm = hashed.algorithm,
            )
        }
    }

    fun toggleShortlist(profileId: String) {
        val member = _uiState.value.findDirectoryProfile(profileId)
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

    // --- Unlimited Contact Restriction & Lead Tracking ---

    /**
     * Enforces Unlimited Membership restriction when clicking "View Contact":
     * - Free members see the Unlimited Membership Upgrade pop-up (and a VISITOR lead is recorded).
     * - Unlimited members unlock contact details according to their subscription benefits.
     */
    fun onViewContactClicked(profileId: String) {
        val state = _uiState.value
        val member = state.findDirectoryProfile(profileId)
        if (profileId in state.unlockedContactIds) return

        if (!state.isUnlimitedMember) {
            trackUnlimitedPlanVisit()
            _uiState.update {
                it.copy(
                    showUnlimitedUpgradeDialog = true,
                    pendingUnlockProfileId = profileId,
                )
            }
            return
        }

        if (state.remainingContactUnlocks <= 0) {
            trackUnlimitedPlanVisit()
            _uiState.update {
                it.copy(
                    showUnlimitedUpgradeDialog = true,
                    pendingUnlockProfileId = profileId,
                    statusBanner = "You have used all contact unlocks in your current plan. Upgrade to continue.",
                )
            }
            return
        }

        val nextUnlocked = state.unlockedContactIds + profileId
        val existingUsed = (state.myPrivateContact?.contactUnlocksUsed ?: 0L).toInt()
        val nextUsedCount = maxOf(existingUsed + 1, nextUnlocked.size)
        _uiState.update {
            it.copy(
                unlockedContactIds = nextUnlocked,
                statusBanner = "Contact details unlocked for ${member?.displayName ?: "member"}. Please introduce yourself respectfully.",
            )
        }
        viewModelScope.launch {
            repository.incrementContactUnlocksUsed(nextUsedCount)
        }
    }

    fun dismissUnlimitedUpgradeDialog() {
        _uiState.update { it.copy(showUnlimitedUpgradeDialog = false, pendingUnlockProfileId = null) }
    }

    fun trackUnlimitedPlanVisit() {
        val state = _uiState.value
        val name = state.myProfile?.fullName?.ifBlank { state.myProfile.displayName }
            ?: currentUserEmail.substringBefore("@").ifBlank { "Member" }
        val phone = state.myPrivateContact?.phone?.ifBlank { currentUserPhone } ?: currentUserPhone
        viewModelScope.launch {
            repository.recordUnlimitedLeadActivity(
                memberName = name,
                mobileNumber = phone,
                email = currentUserEmail,
                stage = UnlimitedLeadStage.VISITOR,
            )
        }
    }

    fun trackUnlimitedPlanInterest(plan: MembershipPlan) {
        val state = _uiState.value
        val name = state.myProfile?.fullName?.ifBlank { state.myProfile.displayName }
            ?: currentUserEmail.substringBefore("@").ifBlank { "Member" }
        val phone = state.myPrivateContact?.phone?.ifBlank { currentUserPhone } ?: currentUserPhone
        viewModelScope.launch {
            repository.recordUnlimitedLeadActivity(
                memberName = name,
                mobileNumber = phone,
                email = currentUserEmail,
                stage = UnlimitedLeadStage.INTERESTED,
                plan = plan,
            )
        }
    }

    fun selectMembershipPlan(plan: MembershipPlan) {
        val state = _uiState.value
        val name = state.myProfile?.fullName?.ifBlank { state.myProfile.displayName }
            ?: currentUserEmail.substringBefore("@").ifBlank { "Member" }
        val phone = state.myPrivateContact?.phone?.ifBlank { currentUserPhone } ?: currentUserPhone
        viewModelScope.launch {
            repository.activateMembershipPlan(currentUserEmail, plan)
                .onSuccess { validity ->
                    val pendingId = _uiState.value.pendingUnlockProfileId
                    _uiState.update { s ->
                        val unlocked = if (plan.priceInr > 0 && pendingId != null) {
                            s.unlockedContactIds + pendingId
                        } else {
                            s.unlockedContactIds
                        }
                        s.copy(
                            showUnlimitedUpgradeDialog = false,
                            pendingUnlockProfileId = null,
                            unlockedContactIds = unlocked,
                            statusBanner = if (plan.priceInr > 0) {
                                "Alhamdulillah! ${plan.name} activated ($validity). Contact access is now enabled."
                            } else {
                                "${plan.name} active on your account."
                            },
                        )
                    }
                    if (plan.priceInr > 0) {
                        viewModelScope.launch(Dispatchers.IO) {
                            repository.recordUnlimitedLeadActivity(
                                memberName = name,
                                mobileNumber = phone,
                                email = currentUserEmail,
                                stage = UnlimitedLeadStage.PURCHASED,
                                plan = plan,
                                membershipValidity = validity,
                            )
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.localizedMessage ?: "Could not activate membership plan.")
                    }
                }
        }
    }

    fun updateLeadFollowUp(leadId: String, status: LeadFollowUpStatus, notes: String) {
        viewModelScope.launch {
            repository.updateUnlimitedLeadFollowUp(leadId, status, notes)
                .onSuccess {
                    _uiState.update {
                        it.copy(statusBanner = "Lead follow-up updated to ${status.label}.")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.localizedMessage ?: "Could not update lead status.")
                    }
                }
        }
    }

    // --- Photo Requests & Multiple Profile Photos ---

    fun requestMemberPhoto(profileId: String) {
        val state = _uiState.value
        val member = state.findDirectoryProfile(profileId) ?: return
        if (state.isPhotoUnlocked(profileId)) {
            _uiState.update {
                it.copy(statusBanner = "${member.displayName}'s photos are already unlocked for you.")
            }
            return
        }
        val existing = state.outgoingPhotoRequestFor(profileId)
        if (existing != null && existing.status != PhotoRequestStatus.DECLINED) {
            _uiState.update {
                it.copy(
                    statusBanner = if (existing.status == PhotoRequestStatus.ACCEPTED) {
                        "${member.displayName}'s photos are already unlocked for you."
                    } else {
                        "Photo request already sent to ${member.displayName}."
                    },
                )
            }
            return
        }
        val myName = state.myProfile?.displayName ?: currentUserEmail.substringBefore("@").ifBlank { "Member" }
        if (profileId !in state.firestoreProfileIds) {
            val localReq = PhotoRequestItem(
                id = "local_pr_${currentUserId}_$profileId",
                requesterUid = currentUserId,
                requesterName = myName,
                targetUid = profileId,
                targetName = member.displayName,
                incoming = false,
                status = PhotoRequestStatus.PENDING,
                createdAt = "Just now",
            )
            _uiState.update {
                it.copy(
                    localPhotoRequests = listOf(localReq) + it.localPhotoRequests.filterNot { r -> r.targetUid == profileId },
                    statusBanner = "Photo request sent to ${member.displayName}. You will be notified when accepted.",
                )
            }
            return
        }
        viewModelScope.launch {
            repository.sendPhotoRequest(
                requesterName = myName,
                targetUid = profileId,
                targetName = member.displayName,
            ).onSuccess {
                _uiState.update {
                    it.copy(statusBanner = "Photo request sent to ${member.displayName}. They can accept or decline it.")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBanner = err.localizedMessage ?: "Could not send photo request.")
                }
            }
        }
    }

    fun respondToPhotoRequest(requestId: String, accept: Boolean) {
        if (requestId.startsWith("local_")) {
            val nextStatus = if (accept) PhotoRequestStatus.ACCEPTED else PhotoRequestStatus.DECLINED
            _uiState.update { s ->
                s.copy(
                    localPhotoRequests = s.localPhotoRequests.map { req ->
                        if (req.id == requestId) req.copy(status = nextStatus) else req
                    },
                    statusBanner = if (accept) {
                        "Photo request accepted — your photos are now visible to this member."
                    } else {
                        "Photo request declined respectfully."
                    },
                )
            }
            return
        }
        viewModelScope.launch {
            repository.respondToPhotoRequest(requestId, accept)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            statusBanner = if (accept) {
                                "Photo request accepted — your photos are now visible to this member."
                            } else {
                                "Photo request declined respectfully."
                            },
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.localizedMessage ?: "Could not update photo request.")
                    }
                }
        }
    }

    fun updateMyPhotosAndPrivacy(photoGallery: List<String>, photoPrivacy: String) {
        if (_uiState.value.myProfile == null) {
            _uiState.update {
                it.copy(
                    showProfileEditor = true,
                    statusBanner = "Please complete your profile first before saving photos.",
                )
            }
            return
        }
        viewModelScope.launch {
            repository.updateMyPhotosAndPrivacy(photoGallery, photoPrivacy)
                .onSuccess {
                    _uiState.update {
                        it.copy(statusBanner = "Photos & photo privacy settings updated.")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.localizedMessage ?: "Could not update photos.")
                    }
                }
        }
    }

    fun importAll21MembersToFirestore() {
        viewModelScope.launch {
            repository.seed21MembersToFirestore()
                .onSuccess { count ->
                    _uiState.update {
                        it.copy(statusBanner = "Alhamdulillah! Synced all $count members to Cloud Firestore.")
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            statusBanner = err.localizedMessage
                                ?: "Admin permission required.",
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

    // --- Profile, Family Details, Photos & Private Contact Sync ---

    fun saveMyProfile(
        displayName: String,
        fullName: String,
        age: Int,
        gender: String,
        height: String,
        maritalStatus: String,
        onBehalfOf: String,
        createdBy: String = ProfileCreatedBy.SELF.name,
        city: String,
        state: String,
        country: String = "India",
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
        fatherName: String = "",
        motherName: String = "",
        brothersCount: Int = 0,
        sistersCount: Int = 0,
        fatherOccupation: String = "",
        fatherOccupationOther: String = "",
        photoGallery: List<String>? = null,
        photoPrivacy: String = "mutual_or_approved",
        phoneCountryCode: String = "+91",
        phone: String,
        waliName: String,
        waliCountryCode: String = "+91",
        waliPhone: String,
        contactVisibility: String,
        includeWaliFromStart: Boolean,
    ) {
        viewModelScope.launch {
            val exists = _uiState.value.myProfile != null
            val profileResult = if (exists) {
                coroutineScope {
                    val profileDeferred = async {
                        repository.updateMyProfile(
                            displayName = displayName,
                            fullName = fullName,
                            age = age,
                            gender = gender,
                            height = height,
                            maritalStatus = maritalStatus,
                            onBehalfOf = onBehalfOf,
                            createdBy = createdBy,
                            city = city,
                            state = state,
                            country = country,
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
                            fatherName = fatherName,
                            motherName = motherName,
                            brothersCount = brothersCount,
                            sistersCount = sistersCount,
                            fatherOccupation = fatherOccupation,
                            fatherOccupationOther = fatherOccupationOther,
                            photoGallery = photoGallery,
                            photoPrivacy = photoPrivacy,
                            contactVisibility = contactVisibility,
                        )
                    }
                    val contactDeferred = async {
                        repository.updateMyPrivateContact(
                            email = currentUserEmail,
                            phoneCountryCode = phoneCountryCode,
                            phone = phone,
                            waliName = waliName,
                            waliCountryCode = waliCountryCode,
                            waliPhone = waliPhone,
                            includeWaliFromStart = includeWaliFromStart,
                            contactVisibility = contactVisibility,
                        )
                    }
                    val pResult = profileDeferred.await()
                    val cResult = contactDeferred.await()
                    if (pResult.isSuccess && cResult.isFailure) cResult else pResult
                }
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
                    createdBy = createdBy,
                    city = city,
                    state = state,
                    country = country,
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
                    fatherName = fatherName,
                    motherName = motherName,
                    brothersCount = brothersCount,
                    sistersCount = sistersCount,
                    fatherOccupation = fatherOccupation,
                    fatherOccupationOther = fatherOccupationOther,
                    photoGallery = photoGallery.orEmpty(),
                    photoPrivacy = photoPrivacy,
                    phoneCountryCode = phoneCountryCode,
                    phone = phone.ifBlank { null },
                    waliName = waliName.ifBlank { null },
                    waliCountryCode = waliCountryCode,
                    waliPhone = waliPhone.ifBlank { null },
                    contactVisibility = contactVisibility,
                    includeWaliFromStart = includeWaliFromStart,
                )
            }

            profileResult.onSuccess {
                _uiState.update {
                    it.copy(
                        showProfileEditor = false,
                        statusBanner = "Profile, Family Details & private guardian contact saved.",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBanner = err.localizedMessage ?: "Failed to save profile.")
                }
            }
        }
    }

    // --- Proposals & Mutual Matches ---

    fun sendProposal(profileId: String, customNote: String? = null) {
        val state = _uiState.value
        val member = state.findDirectoryProfile(profileId) ?: return
        val existingProposal = state.proposalFor(profileId)
        if (existingProposal != null && existingProposal.status != ProposalStatus.DECLINED) {
            _uiState.update { it.copy(statusBanner = "A proposal with ${member.displayName} is already active.") }
            return
        }
        val note = customNote?.trim()?.takeIf { it.length >= 5 }
            ?: "Assalamu Alaikum ${member.displayName}, our families share similar values around deen and nikah. Would you and your ${member.waliRelation.lowercase()} be open to an introduction?"

        if (profileId !in state.firestoreProfileIds) {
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
                    proposalCelebrationMemberName = member.displayName,
                )
            }
            return
        }

        viewModelScope.launch {
            repository.sendProposal(recipientUid = profileId, message = note)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            statusBanner = "Proposal sent to ${member.displayName} — awaiting their family's response.",
                            proposalCelebrationMemberName = member.displayName,
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(statusBanner = err.localizedMessage ?: "Could not send proposal.")
                    }
                }
        }
    }

    fun dismissProposalCelebration() {
        _uiState.update { it.copy(proposalCelebrationMemberName = null) }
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
                    it.copy(statusBanner = "Report received. A moderator will review it within 24 hours.")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBanner = err.localizedMessage ?: "Could not submit report.")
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

    fun adminManageMemberAccount(
        profileId: String,
        tier: VerificationTier,
        membershipTier: String,
        active: Boolean,
    ) {
        viewModelScope.launch {
            repository.adminManageMemberProfile(
                profileId = profileId,
                tier = tier,
                membershipTier = membershipTier,
                active = active,
            ).onSuccess {
                _uiState.update {
                    it.copy(statusBanner = "Member record updated (${tier.label} · $membershipTier).")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(statusBanner = err.localizedMessage ?: "Updated local CRM view (member not synced to cloud).")
                }
            }
        }
    }

    fun resendEmailVerification() {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    Firebase.auth.currentUser?.sendEmailVerification()?.await()
                }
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
            withContext(NonCancellable + Dispatchers.IO) {
                repository.deleteMyAccountData()
                try {
                    Firebase.auth.currentUser?.delete()?.await()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Firebase auth account deletion failed before sign-out", e)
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
            withContext(NonCancellable + Dispatchers.IO) {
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
