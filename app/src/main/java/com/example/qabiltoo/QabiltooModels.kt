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
    GOLD("Premium Verified", "Highest trust: ID + documents + references fully vetted."),
}

enum class ProposalStatus(val label: String) {
    PENDING("Pending Response"),
    ACCEPTED("Mutual Match"),
    DECLINED("Politely Declined"),
}

enum class DiscoverFilter(val label: String) {
    ALL("All Members"),
    GOLD_VERIFIED("Premium Verified"),
    GREEN_VERIFIED("Verified & Active"),
    WALI_INVOLVED("Wali Active"),
    OPEN_TO_RELOCATE("Open to Relocate"),
    NEVER_MARRIED("Never Married"),
    SHORTLISTED("Shortlisted"),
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
    val state: String = "all",
    val city: String = "all",
    val maritalStatus: String = "all",
    val sect: String = "all",
    val maslak: String = "all",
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
            if (state != "all") count++
            if (city != "all") count++
            if (maritalStatus != "all") count++
            if (sect != "all") count++
            if (maslak != "all") count++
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
    val photoKey: String? = null,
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
)

data class ProposalItem(
    val id: String,
    val profileId: String,
    val incoming: Boolean,
    val message: String,
    val sentAt: String,
    val status: ProposalStatus,
)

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

data class QabiltooUiState(
    val currentUserId: String = "",
    val currentUserEmail: String = "",
    val emailVerified: Boolean = false,
    val isAdmin: Boolean = false,
    val isLoading: Boolean = true,
    val syncError: String? = null,
    val selectedTab: QabiltooTab = QabiltooTab.HOME,
    val activeExplorePage: ExplorePage? = null,
    val selectedProfileId: String? = null,
    val showProfileEditor: Boolean = false,
    val showAdminConsole: Boolean = false,
    val showMatchAssistant: Boolean = false,
    val searchQuery: String = "",
    val activeFilter: DiscoverFilter = DiscoverFilter.ALL,
    val advancedFilters: AdvancedFilterState = AdvancedFilterState(),
    val myProfile: MemberProfile? = null,
    val myPrivateContact: PrivateContactDoc? = null,
    val profiles: List<MemberProfile> = emptyList(),
    val firestoreProfileIds: Set<String> = emptySet(),
    val shortlistedIds: Set<String> = emptySet(),
    val unlockedContactIds: Set<String> = emptySet(),
    val localProposals: List<ProposalItem> = emptyList(),
    val mutualMatchIds: Set<String> = emptySet(),
    val matchDocsByOtherUid: Map<String, MatchDoc> = emptyMap(),
    val proposals: List<ProposalItem> = emptyList(),
    val proposalDocsById: Map<String, ProposalDoc> = emptyMap(),
    val activeChatProfileId: String? = null,
    val activeChatMessages: List<ChatMessage> = emptyList(),
    val verificationQueue: List<VerificationQueueItem> = emptyList(),
    val moderationReports: List<ModerationReportItem> = emptyList(),
    val firestoreStories: List<SuccessStoryItem> = emptyList(),
    val statusBanner: String? = null,
) {
    val allStories: List<SuccessStoryItem>
        get() = firestoreStories + QabiltooContentData.BUILTIN_SUCCESS_STORIES

    /** All profiles = live Firestore members + any not-yet-synced members from the 21-member Qabiltoo directory. */
    val allDirectoryProfiles: List<MemberProfile>
        get() {
            val byId = LinkedHashMap<String, MemberProfile>()
            profiles.forEach { byId[it.id] = it }
            QabiltooSeedMembers.ALL_21_MEMBERS.forEach { seed ->
                if (!byId.containsKey(seed.id)) {
                    byId[seed.id] = seed
                }
            }
            return byId.values.toList()
        }

    /** Matchmaking profiles shown in Discover (excludes self and role == "admin" operations account). */
    val discoverProfiles: List<MemberProfile>
        get() = allDirectoryProfiles.filter { it.id != currentUserId && it.role != "admin" }

    /** Curated "Today's Matches" — highest trust scores, prioritizing opposite gender when known. */
    val curatedMatches: List<MemberProfile>
        get() {
            val myGender = myProfile?.gender
            val preferred = if (myGender == "male" || myGender == "female") {
                discoverProfiles.filter { it.gender != myGender }
            } else {
                discoverProfiles
            }
            return (preferred.ifEmpty { discoverProfiles })
                .sortedByDescending { it.trustScore }
                .take(8)
        }

    val allProposals: List<ProposalItem>
        get() {
            val existingTargets = proposals.map { it.profileId }.toSet()
            return proposals + localProposals.filter { it.profileId !in existingTargets }
        }

    val selectedProfile: MemberProfile?
        get() = allDirectoryProfiles.firstOrNull { it.id == selectedProfileId }
            ?: myProfile?.takeIf { it.id == selectedProfileId }

    val filteredProfiles: List<MemberProfile>
        get() {
            val af = advancedFilters
            val base = discoverProfiles.filter { member ->
                val matchesQuery = searchQuery.isBlank() ||
                    member.displayName.contains(searchQuery, ignoreCase = true) ||
                    member.fullName.contains(searchQuery, ignoreCase = true) ||
                    member.city.contains(searchQuery, ignoreCase = true) ||
                    member.state.contains(searchQuery, ignoreCase = true) ||
                    member.country.contains(searchQuery, ignoreCase = true) ||
                    member.profession.contains(searchQuery, ignoreCase = true) ||
                    member.education.contains(searchQuery, ignoreCase = true) ||
                    member.sectAndPractice.contains(searchQuery, ignoreCase = true) ||
                    member.bio.contains(searchQuery, ignoreCase = true)

                val matchesQuickFilter = when (activeFilter) {
                    DiscoverFilter.ALL -> true
                    DiscoverFilter.GOLD_VERIFIED -> member.tier == VerificationTier.GOLD
                    DiscoverFilter.GREEN_VERIFIED -> member.tier == VerificationTier.GREEN || member.tier == VerificationTier.GOLD
                    DiscoverFilter.WALI_INVOLVED -> member.waliActive
                    DiscoverFilter.OPEN_TO_RELOCATE -> member.openToRelocate
                    DiscoverFilter.NEVER_MARRIED -> member.maritalStatus.equals("Never Married", ignoreCase = true)
                    DiscoverFilter.SHORTLISTED -> member.id in shortlistedIds
                }

                val matchesGender = af.gender == "all" || member.gender.equals(af.gender, ignoreCase = true)
                val matchesAge = member.age in af.ageMin..af.ageMax
                val matchesState = af.state == "all" ||
                    member.state.equals(af.state, ignoreCase = true) ||
                    (af.state.startsWith("Delhi") && member.state.equals("Delhi", ignoreCase = true)) ||
                    (af.state.startsWith("International") && !member.country.equals("India", ignoreCase = true))
                val matchesCity = af.city == "all" || member.city.equals(af.city, ignoreCase = true)
                val matchesMarital = af.maritalStatus == "all" || member.maritalStatus.equals(af.maritalStatus, ignoreCase = true)
                val matchesSect = af.sect == "all" || member.sect.equals(af.sect, ignoreCase = true)
                val matchesMaslak = af.maslak == "all" || member.maslak.equals(af.maslak, ignoreCase = true)
                val matchesIncome = af.income == "all" || member.income.equals(af.income, ignoreCase = true)
                val matchesTier = af.verificationTier == "all" || member.tier.name.equals(af.verificationTier, ignoreCase = true)
                val matchesRelocate = !af.relocateOnly || member.openToRelocate

                matchesQuery && matchesQuickFilter && matchesGender && matchesAge &&
                    matchesState && matchesCity && matchesMarital && matchesSect &&
                    matchesMaslak && matchesIncome && matchesTier && matchesRelocate
            }

            return when (af.sortBy) {
                DiscoverSort.TRUST -> base.sortedByDescending { it.trustScore }
                DiscoverSort.RECENT -> base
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

    fun isPhotoUnlocked(profileId: String): Boolean =
        profileId == currentUserId || profileId in mutualMatchIds

    fun proposalFor(profileId: String): ProposalItem? =
        allProposals.firstOrNull { it.profileId == profileId }
}
