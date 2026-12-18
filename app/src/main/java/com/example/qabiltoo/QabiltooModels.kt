package com.example.qabiltoo

import androidx.compose.ui.graphics.Color
import com.example.qabiltoo.data.MatchDoc
import com.example.qabiltoo.data.PrivateContactDoc
import com.example.qabiltoo.data.ProposalDoc

enum class QabiltooTab(val route: String) {
    HOME("home"),
    DISCOVER("discover"),
    MATCHES("matches"),
    CHAT("chat"),
    PROFILE("profile"),
}

enum class ExplorePage(val title: String) {
    APPROACH("Our Islamic Approach"),
    TRUST("Trust & Verification"),
    STORIES("Blessed Unions"),
    PRICING("Membership Plans"),
    ABOUT("About Qabiltoo"),
    FAQ("Help Centre & FAQ"),
    CONTACT("Contact & Support"),
}

enum class VerificationTier(val label: String, val subtitle: String) {
    BLUE("ID Verified", "Government ID checked by our review team. Identity confirmed."),
    GREEN("Verified & Active", "ID verified + activity reviewed. A reliable, engaged member."),
    GOLD("Elite Verified", "Highest trust: ID + documents + references fully vetted."),
}

enum class ProfileCreatedBy(
    val label: String,
    val badgeText: String,
    val tooltipText: String,
) {
    SELF(
        label = "Self",
        badgeText = "Self Managed",
        tooltipText = "This member manages their own profile",
    ),
    PARENT(
        label = "Parent",
        badgeText = "Managed by Family",
        tooltipText = "This profile is managed by the member's family",
    ),
    GUARDIAN(
        label = "Guardian (Wali)",
        badgeText = "Managed by Family",
        tooltipText = "This profile is managed by the member's family",
    ),
    RELATIVE(
        label = "Sibling or Relative",
        badgeText = "Managed by Family",
        tooltipText = "This profile is managed by the member's family",
    );

    val isFamilyManaged: Boolean get() = this != SELF
    val onBehalfOfValue: String get() = if (isFamilyManaged) "family" else "self"

    companion object {
        fun fromRaw(
            rawCreatedBy: String?,
            onBehalfOf: String? = null,
            waliRelation: String? = null,
        ): ProfileCreatedBy {
            if (!rawCreatedBy.isNullOrBlank()) {
                entries.firstOrNull { it.name.equals(rawCreatedBy.trim(), ignoreCase = true) }?.let { return it }
            }
            if (onBehalfOf.equals("family", ignoreCase = true)) {
                val rel = waliRelation.orEmpty()
                return when {
                    rel.contains("Father", ignoreCase = true) ||
                        rel.contains("Mother", ignoreCase = true) -> PARENT
                    rel.contains("Brother", ignoreCase = true) ||
                        rel.contains("Sister", ignoreCase = true) ||
                        rel.contains("Uncle", ignoreCase = true) -> RELATIVE
                    else -> GUARDIAN
                }
            }
            return SELF
        }

        fun normalizeNamazHabit(raw: String?): String {
            val cleaned = raw?.trim().orEmpty()
            return when {
                cleaned.equals("Sometimes", ignoreCase = true) -> "Occasionally"
                cleaned.isBlank() -> "5 times daily"
                else -> cleaned
            }
        }
    }
}

enum class ProposalStatus(val label: String) {
    PENDING("Pending Response"),
    ACCEPTED("Mutual Match"),
    DECLINED("Politely Declined"),
}

enum class PhotoRequestStatus(val label: String) {
    PENDING("Photo Requested"),
    ACCEPTED("Photos Unlocked"),
    DECLINED("Declined"),
}

enum class DiscoverFilter(val label: String) {
    BEST_MATCHES("Best Matches"),
    NEW_PROFILES("New Profiles"),
    UNLIMITED_PROFILES("Unlimited Profiles"),
    SHORTLISTED("Shortlisted Profiles"),
}

enum class DiscoverSort(val label: String) {
    TRUST("Highest trust"),
    RECENT("Recently joined"),
    AGE_ASC("Age: Low to High"),
    AGE_DESC("Age: High to Low"),
}

data class AdvancedFilterState(
    val gender: String = "all",
    val ageMin: Int = 18,
    val ageMax: Int = 75,
    val heightMinCm: Int = 137,
    val heightMaxCm: Int = 188,
    val country: String = "all",
    val state: String = "all",
    val city: String = "all",
    val maritalStatus: String = "all",
    val nationality: String = "all",
    val motherTongue: String = "all",
    val ethnicity: String = "all",
    val caste: String = "all",
    val sect: String = "all",
    val maslak: String = "all",
    val prayerHabit: String = "all",
    val educationFilter: String = "all",
    val income: String = "all",
    val verificationTier: String = "all",
    val relocateOnly: Boolean = false,
    val sortBy: DiscoverSort = DiscoverSort.TRUST,
    val compactList: Boolean = false,
) {
    val activeCount: Int
        get() {
            var count = 0
            if (gender != "all") count++
            if (ageMin > 18 || ageMax < 75) count++
            if (heightMinCm > 137 || heightMaxCm < 188) count++
            if (country != "all") count++
            if (state != "all") count++
            if (city != "all") count++
            if (maritalStatus != "all") count++
            if (nationality != "all") count++
            if (motherTongue != "all") count++
            if (ethnicity != "all") count++
            if (caste != "all") count++
            if (sect != "all") count++
            if (maslak != "all") count++
            if (prayerHabit != "all") count++
            if (educationFilter != "all") count++
            if (income != "all") count++
            if (verificationTier != "all") count++
            if (relocateOnly) count++
            return count
        }
}

enum class VerificationDecision {
    PENDING,
    APPROVED,
    REJECTED,
}

enum class ReportStatus(val label: String) {
    OPEN("Open"),
    REVIEWED("Reviewed"),
    DISMISSED("Dismissed"),
}

enum class UnlimitedLeadStage(val label: String) {
    VISITOR("Plan Visitor"),
    INTERESTED("Interested Member"),
    PURCHASED("Purchased Member"),
}

enum class LeadFollowUpStatus(val label: String) {
    PENDING("Pending"),
    CONTACTED("Contacted"),
    INTERESTED("Interested"),
    CONVERTED("Converted"),
    NOT_INTERESTED("Not Interested"),
}

data class MemberProfile(
    val id: String,
    val displayName: String,
    val initials: String,
    val age: Int,
    val gender: String = "female",
    val height: String = "5 ft 6 in",
    val maritalStatus: String = "Never Married",
    val onBehalfOf: String = "self",
    val city: String,
    val state: String = "",
    val country: String,
    val profession: String,
    val education: String,
    val income: String = "",
    val sect: String = "Sunni",
    val religiousLevel: String = "Practicing",
    val maslak: String = "",
    val maslakOther: String = "",
    val sectAndPractice: String,
    val prayerHabit: String,
    val quranLevel: String = "Reads regularly",
    val hijabBeard: String = "",
    val nikahTimeline: String,
    val openToRelocate: Boolean,
    val waliRelation: String,
    val waliName: String,
    val waliPhone: String? = null,
    val waliActive: Boolean,
    val tier: VerificationTier,
    val trustScore: Int,
    val bio: String,
    val partnerPreference: String = "",
    val familySummary: String,
    val fatherName: String = "",
    val motherName: String = "",
    val brothersCount: Int = 0,
    val sistersCount: Int = 0,
    val fatherOccupation: String = "",
    val fatherOccupationOther: String = "",
    val photoKey: String? = null,
    val photoGallery: List<String> = emptyList(),
    val photoPrivacy: String = "mutual_or_approved",
    val membershipTier: String = "Free",
    val fullName: String = displayName,
    val contactEmail: String? = null,
    val contactPhone: String? = null,
    val contactVisibility: String = "after_accept",
    val role: String = "member",
    val avatarAccent: Color,
    val avatarSecondary: Color,
    val featured: Boolean = false,
    val isSeededDemo: Boolean = false,
    val createdAtMillis: Long = 0L,
    val nationality: String = "Indian",
    val motherTongue: String = "Urdu",
    val ethnicity: String = "North Indian / South Asian",
    val caste: String = "",
    val createdBy: ProfileCreatedBy = ProfileCreatedBy.fromRaw(null, onBehalfOf, waliRelation),
) {
    val heightCm: Int
        get() = WorldLocationData.parseHeightToCm(height)

    val hasUnlimitedMembership: Boolean
        get() = tier == VerificationTier.GOLD ||
            (!membershipTier.equals("Free", ignoreCase = true) && membershipTier.isNotBlank())

    val resolvedFatherOccupation: String
        get() = when {
            fatherOccupation.equals("Other", ignoreCase = true) && fatherOccupationOther.isNotBlank() ->
                fatherOccupationOther
            else -> fatherOccupation
        }

    val hasStructuredFamilyDetails: Boolean
        get() = fatherName.isNotBlank() || motherName.isNotBlank() ||
            fatherOccupation.isNotBlank() || brothersCount > 0 || sistersCount > 0
}

data class ProposalItem(
    val id: String,
    val profileId: String,
    val incoming: Boolean,
    val message: String,
    val sentAt: String,
    val status: ProposalStatus,
)

data class PhotoRequestItem(
    val id: String,
    val requesterUid: String,
    val requesterName: String,
    val targetUid: String,
    val targetName: String,
    val incoming: Boolean,
    val status: PhotoRequestStatus,
    val createdAt: String,
) {
    val otherProfileId: String get() = if (incoming) requesterUid else targetUid
    val otherName: String get() = if (incoming) requesterName else targetName
}

data class ChatMessage(
    val id: String,
    val senderName: String,
    val fromMe: Boolean,
    val text: String,
    val timestamp: String,
    val waliVisible: Boolean = true,
)

data class VerificationQueueItem(
    val id: String,
    val profileId: String,
    val memberName: String,
    val city: String,
    val documentType: String,
    val waliContactStatus: String,
    val submittedAt: String,
    val targetTier: VerificationTier,
    val decision: VerificationDecision = VerificationDecision.PENDING,
)

data class ModerationReportItem(
    val id: String,
    val reporterUid: String,
    val reporterName: String,
    val reportedProfileId: String,
    val reportedMemberName: String,
    val reason: String,
    val details: String,
    val status: ReportStatus,
    val createdAt: String,
)

data class SuccessStoryItem(
    val id: String,
    val coupleNames: String,
    val title: String,
    val quote: String,
    val story: String,
    val city: String,
    val country: String,
    val marriedAt: String,
    val featured: Boolean = true,
)

data class UnlimitedLeadItem(
    val id: String,
    val userId: String,
    val profileId: String,
    val memberName: String,
    val mobileNumber: String,
    val email: String,
    val stage: UnlimitedLeadStage,
    val planId: String = "",
    val planName: String = "",
    val planPriceInr: Int = 0,
    val membershipValidity: String = "",
    val followUpStatus: LeadFollowUpStatus = LeadFollowUpStatus.PENDING,
    val followUpNotes: String = "",
    val activityAt: String = "Just now",
    val isDemoRecord: Boolean = false,
)

enum class CrmPipelineStage(val label: String) {
    NEW_LEAD("New Lead"),
    ONBOARDING("Onboarding"),
    VERIFICATION_PENDING("Verification Due"),
    ACTIVE_MATCHMAKING("Active Matchmaking"),
    ASSISTED_COUNSELING("Assisted / VIP"),
    PROPOSAL_IN_PROGRESS("Proposal Active"),
    NIKAH_FIXED("Nikah Fixed"),
    PAUSED("Paused"),
}

enum class MemberAccountStatus(val label: String) {
    ACTIVE("Active"),
    UNDER_REVIEW("Under Review"),
    SUSPENDED("Suspended"),
}

data class CrmInteractionLog(
    val id: String,
    val timestamp: String,
    val counselor: String,
    val channel: String,
    val summary: String,
)

data class MemberCrmRecord(
    val profileId: String,
    val crmCode: String,
    val mobileNumber: String,
    val email: String,
    val waliPhone: String,
    val stage: CrmPipelineStage,
    val accountStatus: MemberAccountStatus = MemberAccountStatus.ACTIVE,
    val assignedCounselor: String = "Owais Khan",
    val lastContactedAt: String = "Today",
    val nextFollowUpDate: String = "In 3 days",
    val proposalsSent: Int = 0,
    val proposalsReceived: Int = 0,
    val mutualMatches: Int = 0,
    val messagesSent: Int = 0,
    val crmTags: List<String> = emptyList(),
    val interactionLogs: List<CrmInteractionLog> = emptyList(),
)

data class QabiltooUiState(
    val currentUserId: String = "",
    val currentUserEmail: String = "",
    val currentUserPhone: String = "",
    val emailVerified: Boolean = false,
    val isAdmin: Boolean = false,
    val isLoading: Boolean = false,
    val syncError: String? = null,
    val selectedTab: QabiltooTab = QabiltooTab.HOME,
    val activeExplorePage: ExplorePage? = null,
    val selectedProfileId: String? = null,
    val showProfileEditor: Boolean = false,
    val showAdminConsole: Boolean = false,
    val showMatchAssistant: Boolean = false,
    val showUnlimitedUpgradeDialog: Boolean = false,
    val pendingUnlockProfileId: String? = null,
    val searchQuery: String = "",
    val rawSearchQuery: String = searchQuery,
    val activeFilter: DiscoverFilter = DiscoverFilter.BEST_MATCHES,
    val advancedFilters: AdvancedFilterState = AdvancedFilterState(),
    val myProfile: MemberProfile? = null,
    val hasLoadedMyProfile: Boolean = false,
    val myPrivateContact: PrivateContactDoc? = null,
    val profiles: List<MemberProfile> = emptyList(),
    val firestoreProfileIds: Set<String> = emptySet(),
    val blockedProfileIds: Set<String> = emptySet(),
    val shortlistedIds: Set<String> = emptySet(),
    val unlockedContactIds: Set<String> = emptySet(),
    val localProposals: List<ProposalItem> = emptyList(),
    val localPhotoRequests: List<PhotoRequestItem> = emptyList(),
    val photoRequests: List<PhotoRequestItem> = emptyList(),
    val mutualMatchIds: Set<String> = emptySet(),
    val matchDocsByOtherUid: Map<String, MatchDoc> = emptyMap(),
    val proposals: List<ProposalItem> = emptyList(),
    val proposalDocsById: Map<String, ProposalDoc> = emptyMap(),
    val activeChatProfileId: String? = null,
    val activeChatMessages: List<ChatMessage> = emptyList(),
    val verificationQueue: List<VerificationQueueItem> = emptyList(),
    val moderationReports: List<ModerationReportItem> = emptyList(),
    val firestoreStories: List<SuccessStoryItem> = emptyList(),
    val unlimitedLeads: List<UnlimitedLeadItem> = emptyList(),
    val statusBanner: String? = null,
    val proposalCelebrationMemberName: String? = null,
) {
    val isUnlimitedMember: Boolean
        get() {
            val contact = myPrivateContact
            if (contact?.membershipStatus.equals("ACTIVE", ignoreCase = true)) return true
            val plan = contact?.selectedPlan.orEmpty()
            if (plan.isNotBlank() && !plan.equals("Free", ignoreCase = true) && !plan.contains("Free", ignoreCase = true)) {
                return true
            }
            val tier = myProfile?.membershipTier.orEmpty()
            return tier.isNotBlank() && !tier.equals("Free", ignoreCase = true)
        }

    val activePlanDisplayName: String
        get() = myPrivateContact?.selectedPlan?.takeIf { it.isNotBlank() }
            ?: myProfile?.membershipTier?.takeIf { it.isNotBlank() && !it.equals("Free", ignoreCase = true) }
            ?: "Free Member"

    val remainingContactUnlocks: Int
        get() {
            if (!isUnlimitedMember) return 0
            val total = (myPrivateContact?.contactUnlocksTotal ?: 30L).toInt()
            val used = ((myPrivateContact?.contactUnlocksUsed ?: 0L).toInt()).coerceAtLeast(unlockedContactIds.size)
            return (total - used).coerceAtLeast(0)
        }

    val allStories: List<SuccessStoryItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        firestoreStories + QabiltooContentData.BUILTIN_SUCCESS_STORIES
    }

    /** All profiles = live Firestore members + any not-yet-synced members from the 21-member Qabiltoo directory. */
    val allDirectoryProfiles: List<MemberProfile> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val byId = LinkedHashMap<String, MemberProfile>(profiles.size + QabiltooSeedMembers.ALL_21_MEMBERS.size)
        profiles.forEach { byId[it.id] = it }
        QabiltooSeedMembers.ALL_21_MEMBERS.forEach { seed ->
            if (!byId.containsKey(seed.id)) {
                byId[seed.id] = seed
            }
        }
        byId.values.toList()
    }

    private val directoryProfileById: Map<String, MemberProfile> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        allDirectoryProfiles.associateBy { it.id }
    }

    /** Server-aligned opposite-gender rule when a signed-in Bride or Groom is browsing (mixed for guests/admin). */
    val enforcedDiscoverGender: String?
        get() {
            if (isAdmin) return null
            return when (myProfile?.gender?.lowercase()) {
                "male" -> "female"
                "female" -> "male"
                else -> null
            }
        }

    /** Matchmaking profiles shown in Discover, Today's Picks & Featured (excludes self, admin, blocked & same-gender when signed in). */
    val discoverProfiles: List<MemberProfile> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val requiredGender = enforcedDiscoverGender
        allDirectoryProfiles.filter { member ->
            member.id != currentUserId &&
                member.role != "admin" &&
                member.id !in blockedProfileIds &&
                (requiredGender == null || member.gender.equals(requiredGender, ignoreCase = true))
        }
    }

    val allPhotoRequests: List<PhotoRequestItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val combined = if (localPhotoRequests.isEmpty()) {
            photoRequests
        } else {
            val existingKeys = photoRequests.mapTo(HashSet(photoRequests.size)) { "${it.requesterUid}_${it.targetUid}" }
            photoRequests + localPhotoRequests.filter { "${it.requesterUid}_${it.targetUid}" !in existingKeys }
        }
        if (blockedProfileIds.isEmpty()) combined else combined.filter { it.otherProfileId !in blockedProfileIds }
    }

    val pendingIncomingPhotoRequests: List<PhotoRequestItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        allPhotoRequests.filter { it.incoming && it.status == PhotoRequestStatus.PENDING }
    }

    val acceptedPhotoRequestProfileIds: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        allPhotoRequests
            .asSequence()
            .filter { it.status == PhotoRequestStatus.ACCEPTED }
            .map { it.otherProfileId }
            .toSet()
    }

    private val photoRequestByOtherId: Map<String, PhotoRequestItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val map = HashMap<String, PhotoRequestItem>(allPhotoRequests.size)
        allPhotoRequests.forEach { req -> map.putIfAbsent(req.otherProfileId, req) }
        map
    }

    private val outgoingPhotoRequestByTargetId: Map<String, PhotoRequestItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val map = HashMap<String, PhotoRequestItem>()
        allPhotoRequests.forEach { req ->
            if (!req.incoming) map.putIfAbsent(req.targetUid, req)
        }
        map
    }

    fun photoRequestFor(profileId: String): PhotoRequestItem? = photoRequestByOtherId[profileId]

    fun outgoingPhotoRequestFor(profileId: String): PhotoRequestItem? = outgoingPhotoRequestByTargetId[profileId]

    /** Compatibility score helper for Best Matches ranking. */
    fun compatibilityScoreFor(member: MemberProfile): Int {
        val me = myProfile
        var score = (member.trustScore * 0.6f).toInt().coerceIn(40, 62)
        if (me != null) {
            if (me.gender != member.gender) score += 14
            if (me.city.equals(member.city, ignoreCase = true)) score += 10
            else if (me.state.isNotBlank() && me.state.equals(member.state, ignoreCase = true)) score += 6
            else if (me.country.equals(member.country, ignoreCase = true)) score += 3
            if (me.sect.equals(member.sect, ignoreCase = true)) score += 6
            if (me.maslak.isNotBlank() && me.maslak.equals(member.maslak, ignoreCase = true)) score += 5
            if (member.waliActive) score += 3
        } else {
            score += if (member.waliActive) 18 else 12
            if (member.tier == VerificationTier.GOLD) score += 12
        }
        return score.coerceIn(68, 99)
    }

    fun findDirectoryProfile(profileId: String): MemberProfile? =
        directoryProfileById[profileId] ?: myProfile?.takeIf { it.id == profileId }

    /** Curated "Best Matches" / "Today's Picks" — respects discoverProfiles (opposite gender + non-blocked). */
    val curatedMatches: List<MemberProfile> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        discoverProfiles
            .map { it to compatibilityScoreFor(it) }
            .sortedByDescending { it.second }
            .take(8)
            .map { it.first }
    }

    val allProposals: List<ProposalItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val combined = if (localProposals.isEmpty()) {
            proposals
        } else {
            val existingTargets = proposals.mapTo(HashSet(proposals.size)) { it.profileId }
            proposals + localProposals.filter { it.profileId !in existingTargets }
        }
        if (blockedProfileIds.isEmpty()) combined else combined.filter { it.profileId !in blockedProfileIds }
    }

    private val proposalByProfileId: Map<String, ProposalItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val map = HashMap<String, ProposalItem>(allProposals.size)
        allProposals.forEach { p -> map.putIfAbsent(p.profileId, p) }
        map
    }

    val pendingIncomingCount: Int by lazy(LazyThreadSafetyMode.PUBLICATION) {
        allProposals.count { it.incoming && it.status == ProposalStatus.PENDING }
    }

    val selectedProfile: MemberProfile?
        get() = selectedProfileId?.let { id ->
            directoryProfileById[id] ?: myProfile?.takeIf { it.id == id }
        }

    val filteredProfiles: List<MemberProfile> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val af = advancedFilters
        val query = searchQuery.trim()
        val hasQuery = query.isNotEmpty()
        val ageRangeMatch = Regex("^(\\d{2})\\s*(?:-|to)\\s*(\\d{2})$", RegexOption.IGNORE_CASE).matchEntire(query)
        val singleAgeQuery = query.toIntOrNull()?.takeIf { it in 18..90 }
        val effectiveGenderFilter = enforcedDiscoverGender ?: af.gender
        val base = discoverProfiles.filter { member ->
            val matchesCategory = when (activeFilter) {
                DiscoverFilter.BEST_MATCHES -> true
                DiscoverFilter.NEW_PROFILES -> true
                DiscoverFilter.UNLIMITED_PROFILES -> member.hasUnlimitedMembership
                DiscoverFilter.SHORTLISTED -> member.id in shortlistedIds
            }
            if (!matchesCategory) return@filter false

            val matchesGender = effectiveGenderFilter == "all" || member.gender.equals(effectiveGenderFilter, ignoreCase = true)
            if (!matchesGender) return@filter false

            if (member.age !in af.ageMin..af.ageMax) return@filter false

            if (af.heightMinCm > 137 && member.heightCm < af.heightMinCm) return@filter false
            if (af.heightMaxCm < 188 && member.heightCm > af.heightMaxCm) return@filter false

            val matchesCountry = af.country == "all" || member.country.equals(af.country, ignoreCase = true)
            if (!matchesCountry) return@filter false

            val matchesState = af.state == "all" ||
                member.state.equals(af.state, ignoreCase = true) ||
                (af.state.startsWith("Delhi") && member.state.equals("Delhi", ignoreCase = true)) ||
                (af.state.startsWith("International") && !member.country.equals("India", ignoreCase = true))
            if (!matchesState) return@filter false

            val matchesCity = af.city == "all" || member.city.equals(af.city, ignoreCase = true)
            if (!matchesCity) return@filter false

            val matchesMarital = af.maritalStatus == "all" || member.maritalStatus.equals(af.maritalStatus, ignoreCase = true)
            if (!matchesMarital) return@filter false

            val matchesNationality = af.nationality == "all" || member.nationality.equals(af.nationality, ignoreCase = true)
            if (!matchesNationality) return@filter false

            val matchesMotherTongue = af.motherTongue == "all" || member.motherTongue.equals(af.motherTongue, ignoreCase = true)
            if (!matchesMotherTongue) return@filter false

            val matchesEthnicity = af.ethnicity == "all" || member.ethnicity.equals(af.ethnicity, ignoreCase = true)
            if (!matchesEthnicity) return@filter false

            val matchesCaste = af.caste == "all" || af.caste == "Prefer Not to Say" ||
                member.caste.equals(af.caste, ignoreCase = true) ||
                member.fullName.contains(af.caste, ignoreCase = true)
            if (!matchesCaste) return@filter false

            val matchesSect = af.sect == "all" || member.sect.equals(af.sect, ignoreCase = true)
            if (!matchesSect) return@filter false

            val matchesMaslak = af.maslak == "all" || member.maslak.equals(af.maslak, ignoreCase = true)
            if (!matchesMaslak) return@filter false

            val normalizedPrayerFilter = ProfileCreatedBy.normalizeNamazHabit(af.prayerHabit)
            val normalizedMemberPrayer = ProfileCreatedBy.normalizeNamazHabit(member.prayerHabit)
            val matchesPrayerHabit = af.prayerHabit == "all" || normalizedMemberPrayer.equals(normalizedPrayerFilter, ignoreCase = true)
            if (!matchesPrayerHabit) return@filter false

            val matchesEduFilter = af.educationFilter == "all" || matchesEducationCategory(member.education, af.educationFilter)
            if (!matchesEduFilter) return@filter false

            val matchesIncome = af.income == "all" || member.income.equals(af.income, ignoreCase = true)
            if (!matchesIncome) return@filter false

            val matchesTier = af.verificationTier == "all" || member.tier.name.equals(af.verificationTier, ignoreCase = true)
            if (!matchesTier) return@filter false

            if (af.relocateOnly && !member.openToRelocate) return@filter false

            if (!hasQuery) return@filter true

            if (ageRangeMatch != null) {
                val low = ageRangeMatch.groupValues[1].toIntOrNull() ?: 18
                val high = ageRangeMatch.groupValues[2].toIntOrNull() ?: 75
                return@filter member.age in minOf(low, high)..maxOf(low, high)
            }
            if (singleAgeQuery != null) {
                return@filter member.age == singleAgeQuery
            }

            member.initials.contains(query, ignoreCase = true) ||
                member.displayName.contains(query, ignoreCase = true) ||
                member.fullName.contains(query, ignoreCase = true) ||
                member.city.contains(query, ignoreCase = true) ||
                member.state.contains(query, ignoreCase = true) ||
                member.country.contains(query, ignoreCase = true) ||
                member.profession.contains(query, ignoreCase = true) ||
                member.education.contains(query, ignoreCase = true) ||
                member.sect.contains(query, ignoreCase = true) ||
                member.sectAndPractice.contains(query, ignoreCase = true) ||
                member.maslak.contains(query, ignoreCase = true) ||
                member.caste.contains(query, ignoreCase = true) ||
                member.motherTongue.contains(query, ignoreCase = true) ||
                member.nationality.contains(query, ignoreCase = true) ||
                member.bio.contains(query, ignoreCase = true)
        }

        if (activeFilter == DiscoverFilter.NEW_PROFILES && af.sortBy == DiscoverSort.TRUST) {
            return@lazy base.sortedWith(
                compareByDescending<MemberProfile> { it.createdAtMillis }
                    .thenByDescending { !it.isSeededDemo }
                    .thenByDescending { it.id },
            )
        }
        if (activeFilter == DiscoverFilter.BEST_MATCHES && af.sortBy == DiscoverSort.TRUST) {
            return@lazy base
                .map { it to compatibilityScoreFor(it) }
                .sortedByDescending { it.second }
                .map { it.first }
        }

        when (af.sortBy) {
            DiscoverSort.TRUST -> base.sortedByDescending { it.trustScore }
            DiscoverSort.RECENT -> base.sortedByDescending { it.createdAtMillis }
            DiscoverSort.AGE_ASC -> base.sortedBy { it.age }
            DiscoverSort.AGE_DESC -> base.sortedByDescending { it.age }
        }
    }

    val activeMatchDoc: MatchDoc?
        get() {
            val targetId = activeChatProfileId ?: mutualMatchIds.firstOrNull()
            return targetId?.let { matchDocsByOtherUid[it] }
        }

    val waliChaperoneEnabled: Boolean
        get() = activeMatchDoc?.waliChaperoneEnabled ?: true

    fun isPhotoUnlocked(profileId: String): Boolean {
        if (profileId == currentUserId) return true
        val profile = directoryProfileById[profileId]
        if (profile?.photoPrivacy == "all_verified") return true
        if (profile?.photoPrivacy == "private") return profileId in acceptedPhotoRequestProfileIds
        return profileId in mutualMatchIds || profileId in acceptedPhotoRequestProfileIds
    }

    fun proposalFor(profileId: String): ProposalItem? = proposalByProfileId[profileId]

    private fun matchesEducationCategory(education: String, category: String): Boolean {
        val edu = education.lowercase()
        return when {
            category.contains("Doctorate", ignoreCase = true) -> edu.contains("phd") || edu.contains("doctorate")
            category.contains("Medical", ignoreCase = true) -> edu.contains("mbbs") || edu.contains("md") || edu.contains("bds") || edu.contains("mpharm") || edu.contains("medical")
            category.contains("Masters", ignoreCase = true) -> edu.contains("mba") || edu.contains("m.tech") || edu.contains("msc") || edu.contains("ma ") || edu.startsWith("ma") || edu.contains("master")
            category.contains("Engineering", ignoreCase = true) -> edu.contains("b.tech") || edu.contains("m.tech") || edu.contains("engineering") || edu.contains("iit")
            category.contains("Law", ignoreCase = true) -> edu.contains("llb") || edu.contains("law")
            category.contains("CA", ignoreCase = true) -> edu.contains("ca") || edu.contains("cpa") || edu.contains("b.com")
            category.contains("Graduate", ignoreCase = true) -> edu.contains("b.") || edu.contains("bba") || edu.contains("graduate") || edu.contains("bachelor")
            category.contains("Alim", ignoreCase = true) -> edu.contains("alim") || edu.contains("hafiz")
            else -> education.contains(category, ignoreCase = true)
        }
    }
}
