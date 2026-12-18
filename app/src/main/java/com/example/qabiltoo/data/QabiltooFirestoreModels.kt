package com.example.qabiltoo.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.qabiltoo.ChatMessage
import com.example.qabiltoo.LeadFollowUpStatus
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.ModerationReportItem
import com.example.qabiltoo.PhotoRequestItem
import com.example.qabiltoo.PhotoRequestStatus
import com.example.qabiltoo.ProposalItem
import com.example.qabiltoo.ProposalStatus
import com.example.qabiltoo.ReportStatus
import com.example.qabiltoo.SuccessStoryItem
import com.example.qabiltoo.UnlimitedLeadItem
import com.example.qabiltoo.UnlimitedLeadStage
import com.example.qabiltoo.VerificationDecision
import com.example.qabiltoo.VerificationQueueItem
import com.example.qabiltoo.VerificationTier
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

private val AvatarPalettes = listOf(
    Color(0xFF0B5345) to Color(0xFFD4AF37),
    Color(0xFF146C5B) to Color(0xFFC59B27),
    Color(0xFF0E6251) to Color(0xFFD4AF37),
    Color(0xFF09473B) to Color(0xFFE0BA4A),
    Color(0xFF165B4D) to Color(0xFFD4AF37),
    Color(0xFF1A5276) to Color(0xFFD4AF37),
)

@Keep
@IgnoreExtraProperties
data class ProfileDoc(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val fullName: String = "",
    val displayName: String = "",
    val initials: String = "",
    val age: Long = 26L,
    val gender: String = "female",
    val height: String = "5 ft 6 in",
    val maritalStatus: String = "Never Married",
    val onBehalfOf: String = "self",
    val createdBy: String = "",
    val nationality: String = "Indian",
    val motherTongue: String = "Urdu",
    val ethnicity: String = "North Indian / South Asian",
    val caste: String = "",
    val city: String = "",
    val state: String = "",
    val country: String = "India",
    val profession: String = "",
    val education: String = "",
    val income: String = "",
    val sect: String = "Sunni",
    val religiousLevel: String = "Practicing",
    val maslak: String = "",
    val maslakOther: String = "",
    val sectAndPractice: String = "Sunni • Practicing",
    val prayerHabit: String = "5 times daily",
    val quranLevel: String = "Reads regularly",
    val hijabBeard: String = "",
    val nikahTimeline: String = "Within 6–12 months",
    val openToRelocate: Boolean = true,
    val waliRelation: String = "Father",
    val waliActive: Boolean = false,
    val tier: String = "BLUE",
    val trustScore: Long = 75L,
    val bio: String = "",
    val partnerPreference: String = "",
    val familySummary: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val brothersCount: Long = 0L,
    val sistersCount: Long = 0L,
    val fatherOccupation: String = "",
    val fatherOccupationOther: String = "",
    val photoKey: String? = null,
    val photoGallery: List<String> = emptyList(),
    val photoPrivacy: String = "mutual_or_approved",
    val membershipTier: String = "Free",
    val contactVisibility: String = "after_accept",
    val role: String = "member",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toMemberProfile(): MemberProfile {
        val uid = ownerId.ifBlank { id }
        val palette = AvatarPalettes[abs(uid.hashCode()) % AvatarPalettes.size]
        val parsedTier = VerificationTier.entries.firstOrNull { it.name == tier } ?: VerificationTier.BLUE
        val computedSect = sect.ifBlank { sectAndPractice.substringBefore("•").trim().ifBlank { "Sunni" } }
        val computedRel = religiousLevel.ifBlank { sectAndPractice.substringAfter("•", "Practicing").trim() }
        val seedMatch = com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS.firstOrNull { it.id == uid }
        val resolvedCreatedBy = com.example.qabiltoo.ProfileCreatedBy.fromRaw(
            rawCreatedBy = createdBy,
            onBehalfOf = onBehalfOf,
            waliRelation = waliRelation,
        )
        return MemberProfile(
            id = uid,
            fullName = fullName.ifBlank { seedMatch?.fullName ?: displayName.ifBlank { "Member" } },
            displayName = displayName.ifBlank { "Member" },
            initials = initials.ifBlank { computeInitials(displayName) },
            age = age.toInt().coerceIn(18, 90),
            gender = if (gender == "male") "male" else "female",
            height = height.ifBlank { "5 ft 6 in" },
            maritalStatus = maritalStatus.ifBlank { "Never Married" },
            onBehalfOf = resolvedCreatedBy.onBehalfOfValue,
            createdBy = resolvedCreatedBy,
            city = city.ifBlank { "India" },
            state = state,
            country = country.ifBlank { "India" },
            profession = profession.ifBlank { "Professional" },
            education = education.ifBlank { "Graduate" },
            income = income,
            sect = computedSect,
            religiousLevel = computedRel,
            maslak = maslak,
            maslakOther = maslakOther,
            sectAndPractice = sectAndPractice.ifBlank { "$computedSect • $computedRel" },
            prayerHabit = com.example.qabiltoo.ProfileCreatedBy.normalizeNamazHabit(prayerHabit.ifBlank { "5 times daily" }),
            quranLevel = quranLevel.ifBlank { "Reads regularly" },
            hijabBeard = hijabBeard,
            nikahTimeline = nikahTimeline.ifBlank { "Within 6–12 months" },
            openToRelocate = openToRelocate,
            waliRelation = waliRelation.ifBlank { "Family" },
            waliName = seedMatch?.waliName ?: if (waliActive) "Verified ${waliRelation.ifBlank { "Family" }}" else "Shared upon mutual match",
            waliPhone = seedMatch?.waliPhone,
            waliActive = waliActive,
            tier = parsedTier,
            trustScore = trustScore.toInt().coerceIn(0, 100),
            bio = bio.ifBlank { "Seeking a sincere, family-oriented nikah rooted in faith." },
            partnerPreference = partnerPreference,
            familySummary = familySummary.ifBlank { "Respectful Muslim family welcoming serious introductions." },
            fatherName = fatherName,
            motherName = motherName,
            brothersCount = brothersCount.toInt().coerceIn(0, 20),
            sistersCount = sistersCount.toInt().coerceIn(0, 20),
            fatherOccupation = fatherOccupation,
            fatherOccupationOther = fatherOccupationOther,
            photoKey = photoKey ?: seedMatch?.photoKey,
            photoGallery = photoGallery.take(3),
            photoPrivacy = photoPrivacy.ifBlank { "mutual_or_approved" },
            membershipTier = membershipTier.ifBlank { "Free" },
            contactEmail = seedMatch?.contactEmail,
            contactPhone = seedMatch?.contactPhone,
            contactVisibility = contactVisibility.ifBlank { "after_accept" },
            role = role.ifBlank { "member" },
            avatarAccent = palette.first,
            avatarSecondary = palette.second,
            featured = parsedTier != VerificationTier.BLUE || trustScore >= 85L,
            isSeededDemo = seedMatch != null,
            createdAtMillis = createdAt?.toDate()?.time ?: 0L,
            nationality = nationality.ifBlank { seedMatch?.nationality ?: "Indian" },
            motherTongue = motherTongue.ifBlank { seedMatch?.motherTongue ?: "Urdu" },
            ethnicity = ethnicity.ifBlank { seedMatch?.ethnicity ?: "North Indian / South Asian" },
            caste = caste.ifBlank { seedMatch?.caste ?: "" },
        )
    }
}

@Keep
@IgnoreExtraProperties
data class PrivateContactDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val phoneCountryCode: String? = "+91",
    val phone: String? = null,
    val waliName: String? = null,
    val waliCountryCode: String? = "+91",
    val waliPhone: String? = null,
    val selectedPlan: String? = null,
    val membershipStatus: String = "FREE",
    val membershipPriceInr: Long = 0L,
    val membershipValidUntil: String? = null,
    val contactUnlocksTotal: Long = 0L,
    val contactUnlocksUsed: Long = 0L,
    val contactVisibility: String = "after_accept",
    val includeWaliFromStart: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ProposalDoc(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val recipientUid: String = "",
    val participantUids: List<String> = emptyList(),
    val message: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toProposalItem(currentUserId: String): ProposalItem {
        val incoming = recipientUid == currentUserId
        val otherUid = if (incoming) senderUid else recipientUid
        val parsedStatus = ProposalStatus.entries.firstOrNull { it.name == status } ?: ProposalStatus.PENDING
        return ProposalItem(
            id = id,
            profileId = otherUid,
            incoming = incoming,
            message = message,
            sentAt = formatTimestampShort(createdAt ?: updatedAt),
            status = parsedStatus,
        )
    }
}

@Keep
@IgnoreExtraProperties
data class PhotoRequestDoc(
    @DocumentId val id: String = "",
    val requesterUid: String = "",
    val requesterName: String = "",
    val targetUid: String = "",
    val targetName: String = "",
    val participantUids: List<String> = emptyList(),
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toPhotoRequestItem(currentUserId: String): PhotoRequestItem {
        val incoming = targetUid == currentUserId
        val parsed = PhotoRequestStatus.entries.firstOrNull { it.name == status } ?: PhotoRequestStatus.PENDING
        return PhotoRequestItem(
            id = id,
            requesterUid = requesterUid,
            requesterName = requesterName.ifBlank { "Member" },
            targetUid = targetUid,
            targetName = targetName.ifBlank { "Member" },
            incoming = incoming,
            status = parsed,
            createdAt = formatTimestampShort(createdAt ?: updatedAt),
        )
    }
}

@Keep
@IgnoreExtraProperties
data class MatchDoc(
    @DocumentId val id: String = "",
    val proposalId: String = "",
    val participantUids: List<String> = emptyList(),
    val waliChaperoneEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun otherUid(currentUserId: String): String? =
        participantUids.firstOrNull { it != currentUserId }
}

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val participantUids: List<String> = emptyList(),
    val text: String = "",
    val waliVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun toChatMessage(currentUserId: String): ChatMessage = ChatMessage(
        id = id,
        senderName = senderName.ifBlank { "Member" },
        fromMe = senderUid == currentUserId,
        text = text,
        timestamp = formatTimestampShort(createdAt),
        waliVisible = waliVisible,
    )
}

@Keep
@IgnoreExtraProperties
data class VerificationRequestDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberName: String = "",
    val city: String = "",
    val documentType: String = "",
    val waliContactStatus: String = "",
    val targetTier: String = "GREEN",
    val decision: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toQueueItem(): VerificationQueueItem {
        val tier = VerificationTier.entries.firstOrNull { it.name == targetTier } ?: VerificationTier.GREEN
        val parsedDecision = VerificationDecision.entries.firstOrNull { it.name == decision }
            ?: VerificationDecision.PENDING
        return VerificationQueueItem(
            id = id,
            profileId = userId,
            memberName = memberName,
            city = city,
            documentType = documentType,
            waliContactStatus = waliContactStatus,
            submittedAt = formatTimestampShort(createdAt ?: updatedAt),
            targetTier = tier,
            decision = parsedDecision,
        )
    }
}

@Keep
@IgnoreExtraProperties
data class ModerationReportDoc(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val reportedProfileId: String = "",
    val reportedMemberName: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toReportItem(): ModerationReportItem {
        val parsedStatus = ReportStatus.entries.firstOrNull { it.name == status } ?: ReportStatus.OPEN
        return ModerationReportItem(
            id = id,
            reporterUid = reporterUid,
            reporterName = reporterName.ifBlank { "Member" },
            reportedProfileId = reportedProfileId,
            reportedMemberName = reportedMemberName.ifBlank { "Member" },
            reason = reason.ifBlank { "Safety concern" },
            details = details,
            status = parsedStatus,
            createdAt = formatTimestampShort(createdAt ?: updatedAt),
        )
    }
}

@Keep
@IgnoreExtraProperties
data class SuccessStoryDoc(
    @DocumentId val id: String = "",
    val coupleNames: String = "",
    val title: String = "",
    val quote: String = "",
    val story: String = "",
    val city: String = "",
    val country: String = "India",
    val marriedAt: String = "",
    val featured: Boolean = true,
    val approved: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun toStoryItem(): SuccessStoryItem = SuccessStoryItem(
        id = id,
        coupleNames = coupleNames.ifBlank { "Blessed Couple" },
        title = title.ifBlank { "Nikah Written" },
        quote = quote,
        story = story,
        city = city.ifBlank { "India" },
        country = country.ifBlank { "India" },
        marriedAt = marriedAt.ifBlank { "Recently" },
        featured = featured,
    )
}

@Keep
@IgnoreExtraProperties
data class UnlimitedLeadDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val profileId: String = "",
    val memberName: String = "",
    val mobileNumber: String? = null,
    val email: String? = null,
    val stage: String = "VISITOR",
    val planId: String? = null,
    val planName: String? = null,
    val planPriceInr: Long? = null,
    val membershipValidity: String? = null,
    val followUpStatus: String = "PENDING",
    val followUpNotes: String? = null,
    @ServerTimestamp val activityAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toLeadItem(): UnlimitedLeadItem {
        val parsedStage = UnlimitedLeadStage.entries.firstOrNull { it.name == stage } ?: UnlimitedLeadStage.VISITOR
        val parsedFollowUp = LeadFollowUpStatus.entries.firstOrNull { it.name == followUpStatus }
            ?: LeadFollowUpStatus.PENDING
        return UnlimitedLeadItem(
            id = id,
            userId = userId,
            profileId = profileId.ifBlank { userId },
            memberName = memberName.ifBlank { "Member" },
            mobileNumber = mobileNumber.orEmpty(),
            email = email.orEmpty(),
            stage = parsedStage,
            planId = planId.orEmpty(),
            planName = planName.orEmpty(),
            planPriceInr = (planPriceInr ?: 0L).toInt(),
            membershipValidity = membershipValidity.orEmpty(),
            followUpStatus = parsedFollowUp,
            followUpNotes = followUpNotes.orEmpty(),
            activityAt = formatTimestampShort(activityAt ?: updatedAt ?: createdAt),
        )
    }
}

fun computeInitials(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "QM"
        parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
        else -> "${parts.first().first()}${parts.last().first()}".uppercase(Locale.getDefault())
    }
}

fun buildDeterministicMatchId(uidA: String, uidB: String): String {
    val sorted = listOf(uidA, uidB).sorted()
    return "${sorted[0]}_${sorted[1]}"
}

fun formatTimestampShort(ts: Timestamp?): String {
    if (ts == null) return "Just now"
    val formatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    return formatter.format(ts.toDate())
}
