package com.example.qabiltoo.data

import android.content.Context
import com.example.R
import com.example.qabiltoo.LeadFollowUpStatus
import com.example.qabiltoo.MembershipPlan
import com.example.qabiltoo.ReportStatus
import com.example.qabiltoo.UnlimitedLeadStage
import com.example.qabiltoo.VerificationQueueItem
import com.example.qabiltoo.VerificationTier
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class QabiltooFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: error("User must be signed in before writing to Firestore.")

    // --- Real-Time Streams (Aligned 1:1 with firestore.rules allow list predicates) ---

    fun observeActiveProfiles(
        myGender: String? = null,
        isAdmin: Boolean = false,
    ): Flow<List<ProfileDoc>> {
        val baseQuery = db.collection("profiles").whereEqualTo("active", true)
        val targetedQuery = if (!isAdmin && myGender.equals("male", ignoreCase = true)) {
            baseQuery.whereEqualTo("gender", "female")
        } else if (!isAdmin && myGender.equals("female", ignoreCase = true)) {
            baseQuery.whereEqualTo("gender", "male")
        } else {
            baseQuery
        }
        return targetedQuery
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ProfileDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedByDescending { it.trustScore }
            }
            .flowOn(Dispatchers.Default)
    }

    fun observeBlockedProfileIds(userId: String): Flow<Set<String>> =
        db.collection("users")
            .document(userId)
            .collection("blocked")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapTo(HashSet(snapshot.size())) { it.id }
            }
            .flowOn(Dispatchers.Default)

    fun observeMyProfile(userId: String): Flow<ProfileDoc?> =
        db.collection("profiles")
            .document(userId)
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(
                        ProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                } else {
                    null
                }
            }
            .flowOn(Dispatchers.Default)

    fun observeMyPrivateContact(userId: String): Flow<PrivateContactDoc?> =
        db.collection("users")
            .document(userId)
            .collection("private")
            .document("contact")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(
                        PrivateContactDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                } else {
                    null
                }
            }
            .flowOn(Dispatchers.Default)

    fun observeMyProposals(userId: String): Flow<List<ProposalDoc>> =
        db.collection("proposals")
            .whereArrayContains("participantUids", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ProposalDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedByDescending { it.createdAt ?: Timestamp.now() }
            }
            .flowOn(Dispatchers.Default)

    fun observeMyPhotoRequests(userId: String): Flow<List<PhotoRequestDoc>> =
        db.collection("photoRequests")
            .whereArrayContains("participantUids", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    PhotoRequestDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp.now() }
            }
            .flowOn(Dispatchers.Default)

    fun observeMyMatches(userId: String): Flow<List<MatchDoc>> =
        db.collection("matches")
            .whereArrayContains("participantUids", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    MatchDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp.now() }
            }
            .flowOn(Dispatchers.Default)

    fun observeMatchMessages(matchId: String, currentUserId: String): Flow<List<ChatMessageDoc>> =
        db.collection("matches")
            .document(matchId)
            .collection("messages")
            .whereArrayContains("participantUids", currentUserId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ChatMessageDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedBy { it.createdAt ?: Timestamp.now() }
            }
            .flowOn(Dispatchers.Default)

    fun observeVerificationQueue(userId: String, isAdmin: Boolean): Flow<List<VerificationRequestDoc>> {
        val query = if (isAdmin) {
            db.collection("verificationRequests")
        } else {
            db.collection("verificationRequests").whereEqualTo("userId", userId)
        }
        return query.snapshots().map { snapshot ->
            snapshot.toObjects(
                VerificationRequestDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ).sortedByDescending { it.createdAt ?: Timestamp.now() }
        }.flowOn(Dispatchers.Default)
    }

    fun observeModerationReports(userId: String, isAdmin: Boolean): Flow<List<ModerationReportDoc>> {
        val query = if (isAdmin) {
            db.collection("reports")
        } else {
            db.collection("reports").whereEqualTo("reporterUid", userId)
        }
        return query.snapshots().map { snapshot ->
            snapshot.toObjects(
                ModerationReportDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ).sortedByDescending { it.createdAt ?: Timestamp.now() }
        }.flowOn(Dispatchers.Default)
    }

    fun observeApprovedStories(): Flow<List<SuccessStoryDoc>> =
        db.collection("stories")
            .whereEqualTo("approved", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SuccessStoryDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedByDescending { it.createdAt ?: Timestamp.now() }
            }
            .flowOn(Dispatchers.Default)

    /** Admin-only real-time stream of Unlimited Membership Visitors, Interested Members, and Purchased Members. */
    fun observeAllUnlimitedLeads(): Flow<List<UnlimitedLeadDoc>> =
        db.collection("unlimitedLeads")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    UnlimitedLeadDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedByDescending { it.activityAt ?: it.updatedAt ?: it.createdAt ?: Timestamp.now() }
            }
            .flowOn(Dispatchers.Default)

    suspend fun checkIsAdmin(userId: String): Boolean = withContext(Dispatchers.IO) {
        val currentUser = auth.currentUser
        if (currentUser != null &&
            currentUser.email.equals("mohdowaiskhan15@gmail.com", ignoreCase = true) &&
            currentUser.isEmailVerified
        ) {
            return@withContext true
        }
        try {
            db.collection("admins").document(userId).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$userId")
            false
        }
    }

    // --- Authenticated Crash-Safe Mutations (Result<Unit>) ---

    suspend fun createInitialProfileAndContact(
        displayName: String,
        fullName: String = displayName,
        email: String,
        age: Int,
        gender: String = "female",
        height: String = "5 ft 6 in",
        maritalStatus: String = "Never Married",
        onBehalfOf: String = "self",
        createdBy: String = com.example.qabiltoo.ProfileCreatedBy.fromRaw(null, onBehalfOf, waliRelation).name,
        city: String,
        state: String = "",
        country: String = "India",
        profession: String,
        education: String,
        income: String = "",
        sect: String = "Sunni",
        religiousLevel: String = "Practicing",
        maslak: String = "",
        maslakOther: String = "",
        sectAndPractice: String = "$sect • $religiousLevel",
        prayerHabit: String = "5 times daily",
        quranLevel: String = "Reads regularly",
        hijabBeard: String = "",
        nikahTimeline: String = "Within 6–12 months",
        openToRelocate: Boolean = true,
        waliRelation: String = "Father",
        bio: String,
        partnerPreference: String = "",
        familySummary: String,
        fatherName: String = "",
        motherName: String = "",
        brothersCount: Int = 0,
        sistersCount: Int = 0,
        fatherOccupation: String = "",
        fatherOccupationOther: String = "",
        photoGallery: List<String> = emptyList(),
        photoPrivacy: String = "mutual_or_approved",
        phoneCountryCode: String = "+91",
        phone: String?,
        waliName: String?,
        waliCountryCode: String = "+91",
        waliPhone: String? = null,
        contactVisibility: String = "after_accept",
        includeWaliFromStart: Boolean = true,
        nationality: String = "Indian",
        motherTongue: String = "Urdu",
        ethnicity: String = "",
        caste: String = "",
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
        val cleanFull = fullName.trim().take(80).let { if (it.length < 2) "Qabiltoo Member" else it }
        val cleanName = displayName.trim().take(60).let {
            if (it.length < 2) com.example.qabiltoo.QabiltooSeedMembers.maskDisplayName(cleanFull) else it
        }
        val cleanCity = city.trim().take(60).let { if (it.length < 2) "Hyderabad" else it }
        val cleanCountry = country.trim().take(60).let { if (it.length < 2) "India" else it }
        val cleanProfession = profession.trim().take(80).let { if (it.length < 2) "Professional" else it }
        val cleanEducation = education.trim().take(100).let { if (it.length < 2) "Graduate" else it }
        val cleanWaliRel = waliRelation.trim().take(40).let { if (it.length < 2) "Father" else it }
        val cleanEmail = email.trim().take(160).let { if (it.length < 3) "member@qabiltoo.in" else it }
        val cleanBio = bio.trim().take(600).ifBlank {
            "Seeking a sincere, family-oriented nikah rooted in faith and mutual respect."
        }
        val cleanFamily = familySummary.trim().take(400).ifBlank {
            buildDefaultFamilySummary(fatherName, fatherOccupation, fatherOccupationOther, brothersCount, sistersCount)
        }
        val safeGender = if (gender == "male") "male" else "female"
        val safeSect = sect.trim().take(40).ifBlank { "Sunni" }
        val safeRel = religiousLevel.trim().take(40).ifBlank { "Practicing" }
        val safePhotoPrivacy = photoPrivacy.takeIf { it in listOf("mutual_or_approved", "all_verified", "private") }
            ?: "mutual_or_approved"

        val resolvedCreatedBy = com.example.qabiltoo.ProfileCreatedBy.fromRaw(createdBy, onBehalfOf, cleanWaliRel)
        val safePrayerHabit = com.example.qabiltoo.ProfileCreatedBy.normalizeNamazHabit(
            prayerHabit.trim().take(80).let { if (it.length < 2) "5 times daily" else it },
        )

        val profileData = mapOf(
            "ownerId" to uid,
            "fullName" to cleanFull,
            "displayName" to cleanName,
            "initials" to computeInitials(cleanFull),
            "age" to age.coerceIn(18, 90),
            "gender" to safeGender,
            "height" to height.trim().take(30).ifBlank { "5 ft 6 in" },
            "maritalStatus" to maritalStatus.trim().take(40).ifBlank { "Never Married" },
            "onBehalfOf" to resolvedCreatedBy.onBehalfOfValue,
            "createdBy" to resolvedCreatedBy.name,
            "city" to cleanCity,
            "state" to state.trim().take(60),
            "country" to cleanCountry,
            "profession" to cleanProfession,
            "education" to cleanEducation,
            "income" to income.trim().take(40),
            "sect" to safeSect,
            "religiousLevel" to safeRel,
            "maslak" to maslak.trim().take(60),
            "maslakOther" to maslakOther.trim().take(60),
            "sectAndPractice" to sectAndPractice.trim().take(80).let { if (it.length < 2) "$safeSect • $safeRel" else it },
            "prayerHabit" to safePrayerHabit,
            "quranLevel" to quranLevel.trim().take(80).ifBlank { "Reads regularly" },
            "hijabBeard" to if (safeGender == "female") hijabBeard.trim().take(40) else "",
            "nikahTimeline" to nikahTimeline.trim().take(60).let { if (it.length < 2) "Within 6–12 months" else it },
            "openToRelocate" to openToRelocate,
            "waliRelation" to cleanWaliRel,
            "waliActive" to false,
            "tier" to VerificationTier.BLUE.name,
            "trustScore" to 75,
            "bio" to cleanBio,
            "partnerPreference" to partnerPreference.trim().take(600),
            "familySummary" to cleanFamily,
            "fatherName" to fatherName.trim().take(80),
            "motherName" to motherName.trim().take(80),
            "brothersCount" to brothersCount.coerceIn(0, 20),
            "sistersCount" to sistersCount.coerceIn(0, 20),
            "fatherOccupation" to fatherOccupation.trim().take(50),
            "fatherOccupationOther" to fatherOccupationOther.trim().take(80),
            "photoGallery" to photoGallery.take(3),
            "photoPrivacy" to safePhotoPrivacy,
            "membershipTier" to "Free",
            "contactVisibility" to contactVisibility.ifBlank { "after_accept" },
            "nationality" to nationality.trim().take(60),
            "motherTongue" to motherTongue.trim().take(60),
            "ethnicity" to ethnicity.trim().take(80),
            "caste" to caste.trim().take(60),
            "role" to "member",
            "active" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )

        val formattedPhone = combineDialCode(phoneCountryCode, phone)
        val formattedWaliPhone = combineDialCode(waliCountryCode, waliPhone)

        val contactData = mapOf<String, Any?>(
            "userId" to uid,
            "email" to cleanEmail,
            "phoneCountryCode" to phoneCountryCode.trim().take(10),
            "phone" to formattedPhone,
            "waliName" to waliName?.trim()?.take(80)?.ifBlank { null },
            "waliCountryCode" to waliCountryCode.trim().take(10),
            "waliPhone" to formattedWaliPhone,
            "membershipStatus" to "FREE",
            "contactVisibility" to contactVisibility.ifBlank { "after_accept" },
            "includeWaliFromStart" to includeWaliFromStart,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        ).filterValues { it != null }

        val batch = db.batch()
        batch.set(db.collection("profiles").document(uid), profileData)
        batch.set(
            db.collection("users").document(uid).collection("private").document("contact"),
            contactData,
        )
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "profiles/${auth.currentUser?.uid}")
        Result.failure(e)
    }
    }

    suspend fun updateMyProfile(
        displayName: String,
        fullName: String = displayName,
        age: Int,
        gender: String,
        height: String,
        maritalStatus: String,
        onBehalfOf: String,
        createdBy: String = com.example.qabiltoo.ProfileCreatedBy.fromRaw(null, onBehalfOf, waliRelation).name,
        city: String,
        state: String,
        country: String = "India",
        profession: String,
        education: String,
        income: String = "",
        sect: String = "Sunni",
        religiousLevel: String = "Practicing",
        maslak: String = "",
        maslakOther: String = "",
        sectAndPractice: String,
        prayerHabit: String,
        quranLevel: String,
        hijabBeard: String = "",
        nikahTimeline: String,
        openToRelocate: Boolean,
        waliRelation: String,
        bio: String,
        partnerPreference: String = "",
        familySummary: String,
        fatherName: String = "",
        motherName: String = "",
        brothersCount: Int = 0,
        sistersCount: Int = 0,
        fatherOccupation: String = "",
        fatherOccupationOther: String = "",
        photoGallery: List<String>? = null,
        photoPrivacy: String? = null,
        contactVisibility: String = "after_accept",
        nationality: String? = null,
        motherTongue: String? = null,
        ethnicity: String? = null,
        caste: String? = null,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
        val cleanFull = fullName.trim().take(80).ifBlank { displayName.trim().take(60) }
        val cleanName = displayName.trim().take(60)
        require(cleanName.length >= 2) { "Display name must be at least 2 characters." }
        val safeGender = if (gender == "male") "male" else "female"
        val cleanCity = city.trim().take(60).let { if (it.length < 2) "Hyderabad" else it }
        val cleanCountry = country.trim().take(60).let { if (it.length < 2) "India" else it }
        val cleanProf = profession.trim().take(80).let { if (it.length < 2) "Professional" else it }
        val cleanEdu = education.trim().take(100).let { if (it.length < 2) "Graduate" else it }
        val cleanSectAndPractice = sectAndPractice.trim().take(80).let { if (it.length < 2) "$sect • $religiousLevel" else it }
        val cleanPrayer = com.example.qabiltoo.ProfileCreatedBy.normalizeNamazHabit(
            prayerHabit.trim().take(80).let { if (it.length < 2) "5 times daily" else it },
        )
        val cleanTimeline = nikahTimeline.trim().take(60).let { if (it.length < 2) "Within 6–12 months" else it }
        val cleanWaliRel = waliRelation.trim().take(40).let { if (it.length < 2) "Father" else it }
        val resolvedCreatedBy = com.example.qabiltoo.ProfileCreatedBy.fromRaw(createdBy, onBehalfOf, cleanWaliRel)
        val cleanBio = bio.trim().take(600)
        val cleanFamily = familySummary.trim().take(400).ifBlank {
            buildDefaultFamilySummary(fatherName, fatherOccupation, fatherOccupationOther, brothersCount, sistersCount)
        }

        val updates = mutableMapOf<String, Any>(
            "fullName" to cleanFull,
            "displayName" to cleanName,
            "initials" to computeInitials(cleanFull),
            "age" to age.coerceIn(18, 90),
            "gender" to safeGender,
            "height" to height.trim().take(30).ifBlank { "5 ft 6 in" },
            "maritalStatus" to maritalStatus.trim().take(40).ifBlank { "Never Married" },
            "onBehalfOf" to resolvedCreatedBy.onBehalfOfValue,
            "createdBy" to resolvedCreatedBy.name,
            "city" to cleanCity,
            "state" to state.trim().take(60),
            "country" to cleanCountry,
            "profession" to cleanProf,
            "education" to cleanEdu,
            "income" to income.trim().take(40),
            "sect" to sect.trim().take(40).ifBlank { "Sunni" },
            "religiousLevel" to religiousLevel.trim().take(40).ifBlank { "Practicing" },
            "maslak" to maslak.trim().take(60),
            "maslakOther" to maslakOther.trim().take(60),
            "sectAndPractice" to cleanSectAndPractice,
            "prayerHabit" to cleanPrayer,
            "quranLevel" to quranLevel.trim().take(80).ifBlank { "Reads regularly" },
            "hijabBeard" to if (safeGender == "female") hijabBeard.trim().take(40) else "",
            "nikahTimeline" to cleanTimeline,
            "openToRelocate" to openToRelocate,
            "waliRelation" to cleanWaliRel,
            "bio" to cleanBio,
            "partnerPreference" to partnerPreference.trim().take(600),
            "familySummary" to cleanFamily,
            "fatherName" to fatherName.trim().take(80),
            "motherName" to motherName.trim().take(80),
            "brothersCount" to brothersCount.coerceIn(0, 20),
            "sistersCount" to sistersCount.coerceIn(0, 20),
            "fatherOccupation" to fatherOccupation.trim().take(50),
            "fatherOccupationOther" to fatherOccupationOther.trim().take(80),
            "contactVisibility" to contactVisibility.ifBlank { "after_accept" },
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (photoGallery != null) {
            updates["photoGallery"] = photoGallery.take(3)
        }
        if (photoPrivacy != null && photoPrivacy in listOf("mutual_or_approved", "all_verified", "private")) {
            updates["photoPrivacy"] = photoPrivacy
        }
        if (nationality != null) updates["nationality"] = nationality.trim().take(60)
        if (motherTongue != null) updates["motherTongue"] = motherTongue.trim().take(60)
        if (ethnicity != null) updates["ethnicity"] = ethnicity.trim().take(80)
        if (caste != null) updates["caste"] = caste.trim().take(60)

        db.collection("profiles").document(uid).update(updates).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "profiles/${auth.currentUser?.uid}")
        Result.failure(e)
    }
    }

    suspend fun updateMyPhotosAndPrivacy(
        photoGallery: List<String>,
        photoPrivacy: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            val safePrivacy = photoPrivacy.takeIf { it in listOf("mutual_or_approved", "all_verified", "private") }
                ?: "mutual_or_approved"
            db.collection("profiles").document(uid).update(
                mapOf(
                    "photoGallery" to photoGallery.take(3),
                    "photoPrivacy" to safePrivacy,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "profiles/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    suspend fun updateMyPrivateContact(
        email: String,
        phoneCountryCode: String = "+91",
        phone: String,
        waliName: String,
        waliCountryCode: String = "+91",
        waliPhone: String,
        includeWaliFromStart: Boolean,
        contactVisibility: String = "after_accept",
        selectedPlan: String? = null,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            val cleanEmail = email.trim().take(160).let { if (it.length < 3) "member@qabiltoo.in" else it }
            val formattedPhone = combineDialCode(phoneCountryCode, phone)
            val formattedWaliPhone = combineDialCode(waliCountryCode, waliPhone)
            val docRef = db.collection("users").document(uid).collection("private").document("contact")
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "email" to cleanEmail,
                    "phoneCountryCode" to phoneCountryCode.trim().take(10),
                    "phone" to (formattedPhone ?: ""),
                    "waliName" to waliName.trim().take(80),
                    "waliCountryCode" to waliCountryCode.trim().take(10),
                    "waliPhone" to (formattedWaliPhone ?: ""),
                    "contactVisibility" to contactVisibility.ifBlank { "after_accept" },
                    "includeWaliFromStart" to includeWaliFromStart,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (selectedPlan != null) {
                    updates["selectedPlan"] = selectedPlan.trim().take(60)
                }
                docRef.update(updates).await()
            } else {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "email" to cleanEmail,
                    "phoneCountryCode" to phoneCountryCode.trim().take(10),
                    "phone" to formattedPhone,
                    "waliName" to waliName.trim().take(80).ifBlank { null },
                    "waliCountryCode" to waliCountryCode.trim().take(10),
                    "waliPhone" to formattedWaliPhone,
                    "selectedPlan" to selectedPlan?.trim()?.take(60)?.ifBlank { null },
                    "membershipStatus" to "FREE",
                    "contactVisibility" to contactVisibility.ifBlank { "after_accept" },
                    "includeWaliFromStart" to includeWaliFromStart,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/private/contact")
            Result.failure(e)
        }
    }

    /** Activates a chosen Unlimited Membership plan and updates PrivateContact + Profile membershipTier in parallel/batch. */
    suspend fun activateMembershipPlan(
        email: String,
        plan: MembershipPlan,
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            val cleanEmail = email.trim().take(160).let { if (it.length < 3) "member@qabiltoo.in" else it }
            val isFreePlan = plan.priceInr <= 0
            val validityLabel = computeMembershipValidUntil(plan.duration, isFreePlan)
            val contactRef = db.collection("users").document(uid).collection("private").document("contact")
            val profileRef = db.collection("profiles").document(uid)

            val (existingContactExists, profileExists) = coroutineScope {
                val contactDeferred = async { contactRef.get().await().exists() }
                val profileDeferred = async { runCatching { profileRef.get().await().exists() }.getOrDefault(false) }
                contactDeferred.await() to profileDeferred.await()
            }

            val contactPayload = mutableMapOf<String, Any>(
                "selectedPlan" to plan.name.take(60),
                "membershipStatus" to if (isFreePlan) "FREE" else "ACTIVE",
                "membershipPriceInr" to plan.priceInr,
                "membershipValidUntil" to validityLabel,
                "contactUnlocksTotal" to plan.contactUnlocks,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val batch = db.batch()
            if (existingContactExists) {
                batch.update(contactRef, contactPayload)
            } else {
                contactPayload["userId"] = uid
                contactPayload["email"] = cleanEmail
                contactPayload["contactUnlocksUsed"] = 0
                contactPayload["includeWaliFromStart"] = true
                contactPayload["createdAt"] = FieldValue.serverTimestamp()
                batch.set(contactRef, contactPayload)
            }

            if (profileExists) {
                batch.update(
                    profileRef,
                    mapOf(
                        "membershipTier" to plan.name.take(30),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(validityLabel)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/private/contact")
            Result.failure(e)
        }
    }

    suspend fun incrementContactUnlocksUsed(newUsedCount: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            val contactRef = db.collection("users").document(uid).collection("private").document("contact")
            if (contactRef.get().await().exists()) {
                contactRef.update(
                    mapOf(
                        "contactUnlocksUsed" to newUsedCount.coerceAtLeast(0),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun savePasswordSecurityHash(
        encodedHash: String,
        algorithm: String = "PBKDF2WithHmacSHA256",
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            require(encodedHash.startsWith("\$pbkdf2-sha256\$") || encodedHash.startsWith("\$2")) {
                "Password credential must be securely hashed before persistence."
            }
            db.collection("users")
                .document(uid)
                .collection("private")
                .document("security")
                .set(
                    mapOf(
                        "userId" to uid,
                        "hash" to encodedHash,
                        "algorithm" to algorithm.take(40),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/private/security")
            Result.failure(e)
        }
    }

    suspend fun blockMember(
        targetUid: String,
        displayName: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            require(targetUid.isNotBlank() && targetUid != uid) { "Cannot block your own profile." }
            db.collection("users")
                .document(uid)
                .collection("blocked")
                .document(targetUid)
                .set(
                    mapOf(
                        "blockedUid" to targetUid,
                        "displayName" to displayName.trim().take(60).ifBlank { "Member" },
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/blocked/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun unblockMember(targetUid: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            db.collection("users")
                .document(uid)
                .collection("blocked")
                .document(targetUid)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/blocked/$targetUid")
            Result.failure(e)
        }
    }

    // --- Photo Access Requests ---

    suspend fun sendPhotoRequest(
        requesterName: String,
        targetUid: String,
        targetName: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            require(targetUid.isNotBlank() && targetUid != uid) { "Cannot request your own photos." }
            val payload = mapOf(
                "requesterUid" to uid,
                "requesterName" to requesterName.trim().take(60).ifBlank { "Member" },
                "targetUid" to targetUid,
                "targetName" to targetName.trim().take(60).ifBlank { "Member" },
                "participantUids" to listOf(uid, targetUid),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("photoRequests").document().set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "photoRequests")
            Result.failure(e)
        }
    }

    suspend fun respondToPhotoRequest(requestId: String, accept: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            requireUserId()
            db.collection("photoRequests").document(requestId).update(
                mapOf(
                    "status" to if (accept) "ACCEPTED" else "DECLINED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "photoRequests/$requestId")
            Result.failure(e)
        }
    }

    // --- Unlimited Membership Lead Tracking (Visitors, Interested, Purchased) ---

    suspend fun recordUnlimitedLeadActivity(
        memberName: String,
        mobileNumber: String,
        email: String,
        stage: UnlimitedLeadStage,
        plan: MembershipPlan? = null,
        membershipValidity: String? = null,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            val leadId = "lead_$uid".take(120)
            val leadRef = db.collection("unlimitedLeads").document(leadId)
            val existingSnap = runCatching { leadRef.get().await() }.getOrNull()

            val cleanName = memberName.trim().take(80).ifBlank { "Qabiltoo Member" }
            val cleanPhone = mobileNumber.trim().take(35).ifBlank { null }
            val cleanEmail = email.trim().take(160).ifBlank { null }

            if (existingSnap != null && existingSnap.exists()) {
                // Preserve higher funnel stage (PURCHASED > INTERESTED > VISITOR)
                val currentStage = existingSnap.getString("stage") ?: "VISITOR"
                val effectiveStage = when {
                    currentStage == "PURCHASED" && stage != UnlimitedLeadStage.PURCHASED -> "PURCHASED"
                    currentStage == "INTERESTED" && stage == UnlimitedLeadStage.VISITOR -> "INTERESTED"
                    else -> stage.name
                }
                val updates = mutableMapOf<String, Any>(
                    "profileId" to uid,
                    "memberName" to cleanName,
                    "stage" to effectiveStage,
                    "activityAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cleanPhone != null) updates["mobileNumber"] = cleanPhone
                if (cleanEmail != null) updates["email"] = cleanEmail
                if (plan != null) {
                    updates["planId"] = plan.id.take(40)
                    updates["planName"] = plan.name.take(60)
                    updates["planPriceInr"] = plan.priceInr
                }
                if (!membershipValidity.isNullOrBlank()) {
                    updates["membershipValidity"] = membershipValidity.take(40)
                }
                leadRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "profileId" to uid,
                    "memberName" to cleanName,
                    "stage" to stage.name,
                    "followUpStatus" to LeadFollowUpStatus.PENDING.name,
                    "activityAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cleanPhone != null) payload["mobileNumber"] = cleanPhone
                if (cleanEmail != null) payload["email"] = cleanEmail
                if (plan != null) {
                    payload["planId"] = plan.id.take(40)
                    payload["planName"] = plan.name.take(60)
                    payload["planPriceInr"] = plan.priceInr
                }
                if (!membershipValidity.isNullOrBlank()) {
                    payload["membershipValidity"] = membershipValidity.take(40)
                }
                leadRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "unlimitedLeads/lead_${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    suspend fun updateUnlimitedLeadFollowUp(
        leadId: String,
        status: LeadFollowUpStatus,
        notes: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            requireUserId()
            db.collection("unlimitedLeads").document(leadId).update(
                mapOf(
                    "followUpStatus" to status.name,
                    "followUpNotes" to notes.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "unlimitedLeads/$leadId")
            Result.failure(e)
        }
    }

    /** Admin-only: batch-imports all 21 members from qabiltwodec into /profiles/{id} in Cloud Firestore. */
    suspend fun seed21MembersToFirestore(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            requireUserId()
            val members = com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS
            val existencePairs = coroutineScope {
                members.map { m ->
                    async {
                        val exists = runCatching {
                            db.collection("profiles").document(m.id).get().await().exists()
                        }.getOrDefault(false)
                        m to exists
                    }
                }.awaitAll()
            }
            val batch = db.batch()
            existencePairs.forEach { (m, exists) ->
                val docRef = db.collection("profiles").document(m.id)
                if (exists) {
                    // Matches firestore.rules allow update for Admin: only allowed keys without modifying createdAt
                    batch.update(
                        docRef,
                        mapOf(
                            "tier" to m.tier.name,
                            "trustScore" to m.trustScore,
                            "waliActive" to m.waliActive,
                            "membershipTier" to m.membershipTier.take(30),
                            "prayerHabit" to com.example.qabiltoo.ProfileCreatedBy.normalizeNamazHabit(m.prayerHabit).take(80),
                            "createdBy" to m.createdBy.name,
                            "active" to true,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                } else {
                    val data = mapOf<String, Any?>(
                        "ownerId" to m.id,
                        "fullName" to m.fullName.take(80),
                        "displayName" to m.displayName.take(60),
                        "initials" to m.initials.take(3),
                        "age" to m.age,
                        "gender" to m.gender,
                        "height" to m.height.take(30),
                        "maritalStatus" to m.maritalStatus.take(40),
                        "onBehalfOf" to m.createdBy.onBehalfOfValue,
                        "createdBy" to m.createdBy.name,
                        "city" to m.city.take(60),
                        "state" to m.state.take(60),
                        "country" to m.country.take(60),
                        "profession" to m.profession.take(80),
                        "education" to m.education.take(100),
                        "income" to m.income.take(40),
                        "sect" to m.sect.take(40),
                        "religiousLevel" to m.religiousLevel.take(40),
                        "maslak" to m.maslak.take(60),
                        "maslakOther" to m.maslakOther.take(60),
                        "sectAndPractice" to m.sectAndPractice.take(80),
                        "prayerHabit" to com.example.qabiltoo.ProfileCreatedBy.normalizeNamazHabit(m.prayerHabit).take(80),
                        "quranLevel" to m.quranLevel.take(80),
                        "hijabBeard" to m.hijabBeard.take(40),
                        "nikahTimeline" to m.nikahTimeline.take(60),
                        "openToRelocate" to m.openToRelocate,
                        "waliRelation" to m.waliRelation.take(40),
                        "waliActive" to m.waliActive,
                        "tier" to m.tier.name,
                        "trustScore" to m.trustScore,
                        "bio" to m.bio.take(600),
                        "partnerPreference" to m.partnerPreference.take(600),
                        "familySummary" to m.familySummary.take(400),
                        "photoKey" to m.photoKey,
                        "membershipTier" to m.membershipTier.take(30),
                        "contactVisibility" to m.contactVisibility,
                        "role" to m.role,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ).filterValues { it != null }
                    batch.set(docRef, data)
                }
            }
            batch.commit().await()
            Result.success(members.size)
        } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "profiles/seed_batch")
        Result.failure(e)
    }
    }

    /**
     * Idempotent backfill/migration for legacy Firestore profile documents:
     * 1) Converts Namaz Commitment `"Sometimes"` -> `"Occasionally"`
     * 2) Backfills missing/blank `"createdBy"` (`SELF` by default, or `PARENT`/`RELATIVE` when `onBehalfOf == "family"`).
     * Admins can migrate all active docs; regular members safely normalize their own doc.
     */
    suspend fun migrateLegacyProfilesIfNeeded(isAdmin: Boolean = false): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            val docs = if (isAdmin) {
                db.collection("profiles").get().await().documents
            } else {
                listOfNotNull(db.collection("profiles").document(uid).get().await().takeIf { it.exists() })
            }
            var updatedCount = 0
            val batch = db.batch()
            for (snap in docs) {
                val doc = snap.toObject(ProfileDoc::class.java) ?: continue
                val normalizedPrayer = com.example.qabiltoo.ProfileCreatedBy.normalizeNamazHabit(doc.prayerHabit)
                val needsPrayerFix = doc.prayerHabit.equals("Sometimes", ignoreCase = true)
                val needsCreatedByBackfill = doc.createdBy.isBlank()
                if (!needsPrayerFix && !needsCreatedByBackfill) continue

                val resolvedCreatedBy = if (doc.createdBy.isNotBlank()) {
                    com.example.qabiltoo.ProfileCreatedBy.fromRaw(doc.createdBy, doc.onBehalfOf, doc.waliRelation)
                } else if (doc.onBehalfOf.equals("family", ignoreCase = true)) {
                    com.example.qabiltoo.ProfileCreatedBy.fromRaw(null, doc.onBehalfOf, doc.waliRelation)
                } else {
                    com.example.qabiltoo.ProfileCreatedBy.SELF
                }

                val patch = mutableMapOf<String, Any>(
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (needsPrayerFix) {
                    patch["prayerHabit"] = normalizedPrayer
                }
                if (needsCreatedByBackfill) {
                    patch["createdBy"] = resolvedCreatedBy.name
                }
                batch.update(snap.reference, patch)
                updatedCount++
            }
            if (updatedCount > 0) {
                batch.commit().await()
            }
            Result.success(updatedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "profiles/migrate_legacy")
            Result.failure(e)
        }
    }

    suspend fun deleteMyAccountData(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            val batch = db.batch()
            batch.delete(db.collection("profiles").document(uid))
            batch.delete(db.collection("users").document(uid).collection("private").document("contact"))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "profiles/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    suspend fun sendProposal(recipientUid: String, message: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            require(recipientUid.isNotBlank() && recipientUid != uid) { "Cannot send proposal to yourself." }
            val cleanMsg = message.trim().take(600)
            require(cleanMsg.length >= 5) { "Proposal message must be at least 5 characters." }

            val proposalRef = db.collection("proposals").document()
            val payload = mapOf(
                "senderUid" to uid,
                "recipientUid" to recipientUid,
                "participantUids" to listOf(uid, recipientUid),
                "message" to cleanMsg,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            proposalRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "proposals")
            Result.failure(e)
        }
    }

    suspend fun acceptProposalAndCreateMatch(
        proposal: ProposalDoc,
        myDisplayName: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
        require(proposal.recipientUid == uid) { "Only the proposal recipient can accept." }
        val matchId = buildDeterministicMatchId(proposal.senderUid, proposal.recipientUid)
        val sortedParticipants = listOf(proposal.senderUid, proposal.recipientUid).sorted()

        val proposalRef = db.collection("proposals").document(proposal.id)
        val matchRef = db.collection("matches").document(matchId)
        val welcomeMsgRef = matchRef.collection("messages").document()

        val matchAlreadyExists = try {
            matchRef.get().await().exists()
        } catch (_: Exception) {
            false
        }

        val batch = db.batch()
        batch.update(
            proposalRef,
            mapOf(
                "status" to "ACCEPTED",
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        if (!matchAlreadyExists) {
            batch.set(
                matchRef,
                mapOf(
                    "proposalId" to proposal.id,
                    "participantUids" to sortedParticipants,
                    "waliChaperoneEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        batch.set(
            welcomeMsgRef,
            mapOf(
                "senderUid" to uid,
                "senderName" to myDisplayName.ifBlank { "Member" }.take(60),
                "participantUids" to sortedParticipants,
                "text" to "Assalamu Alaikum! Proposal accepted — portraits are now unlocked and we can coordinate a dignified family introduction.",
                "waliVisible" to true,
                "createdAt" to FieldValue.serverTimestamp(),
            ),
        )
        batch.commit().await()
        Result.success(matchId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "proposals/${proposal.id}")
        Result.failure(e)
    }
    }

    suspend fun declineProposal(proposalId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            requireUserId()
            db.collection("proposals").document(proposalId).update(
                mapOf(
                    "status" to "DECLINED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "proposals/$proposalId")
            Result.failure(e)
        }
    }

    suspend fun toggleWaliChaperone(matchId: String, enabled: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            requireUserId()
            db.collection("matches").document(matchId).update(
                mapOf(
                    "waliChaperoneEnabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "matches/$matchId")
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(
        matchId: String,
        participantUids: List<String>,
        senderName: String,
        text: String,
        waliVisible: Boolean,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            val cleanText = text.trim().take(1000)
            require(cleanText.isNotEmpty()) { "Message cannot be empty." }
            val msgRef = db.collection("matches").document(matchId).collection("messages").document()
            msgRef.set(
                mapOf(
                    "senderUid" to uid,
                    "senderName" to senderName.ifBlank { "Member" }.take(60),
                    "participantUids" to participantUids,
                    "text" to cleanText,
                    "waliVisible" to waliVisible,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "matches/$matchId/messages")
            Result.failure(e)
        }
    }

    suspend fun submitVerificationRequest(
        memberName: String,
        city: String,
        documentType: String,
        waliContactStatus: String,
        targetTier: VerificationTier,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            val safeTier = if (targetTier == VerificationTier.GOLD) VerificationTier.GOLD else VerificationTier.GREEN
            val cleanName = memberName.trim().take(60).let { if (it.length < 2) "Member" else it }
            val cleanCity = city.trim().take(60).let { if (it.length < 2) "India" else it }
            val cleanDoc = documentType.trim().take(120).let { if (it.length < 3) "Government ID + Selfie" else it }
            val cleanWali = waliContactStatus.trim().take(120).let { if (it.length < 2) "Family contact submitted" else it }
            val reqRef = db.collection("verificationRequests").document()
            reqRef.set(
                mapOf(
                    "userId" to uid,
                    "memberName" to cleanName,
                    "city" to cleanCity,
                    "documentType" to cleanDoc,
                    "waliContactStatus" to cleanWali,
                    "targetTier" to safeTier.name,
                    "decision" to "PENDING",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "verificationRequests")
            Result.failure(e)
        }
    }

    suspend fun reviewVerificationRequest(
        item: VerificationQueueItem,
        approve: Boolean,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            requireUserId()
        val reqRef = db.collection("verificationRequests").document(item.id)
        val profileRef = db.collection("profiles").document(item.profileId)
        val profileExists = if (approve) {
            try {
                profileRef.get().await().exists()
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }

        val batch = db.batch()
        batch.update(
            reqRef,
            mapOf(
                "decision" to if (approve) "APPROVED" else "REJECTED",
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
        if (approve && profileExists) {
            val newTrust = if (item.targetTier == VerificationTier.GOLD) 97 else 91
            batch.update(
                profileRef,
                mapOf(
                    "tier" to item.targetTier.name,
                    "trustScore" to newTrust,
                    "waliActive" to (item.targetTier == VerificationTier.GOLD),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
        }
        batch.commit().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "verificationRequests/${item.id}")
        Result.failure(e)
    }
    }

    /** Admin CRM action: updates a member's verification tier, trust score, membership plan, or active status. */
    suspend fun adminManageMemberProfile(
        profileId: String,
        tier: VerificationTier,
        membershipTier: String,
        active: Boolean,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            requireUserId()
            val profileRef = db.collection("profiles").document(profileId)
            if (!profileRef.get().await().exists()) {
                return@withContext Result.failure(IllegalStateException("Member is not yet synced to Firestore. Tap Sync 21 first."))
            }
            val trustScore = when (tier) {
                VerificationTier.GOLD -> 96
                VerificationTier.GREEN -> 88
                VerificationTier.BLUE -> 75
            }
            profileRef.update(
                mapOf(
                    "tier" to tier.name,
                    "trustScore" to trustScore,
                    "waliActive" to (tier == VerificationTier.GOLD),
                    "membershipTier" to membershipTier.take(30).ifBlank { "Free" },
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "profiles/$profileId")
            Result.failure(e)
        }
    }

    suspend fun submitReport(
        reporterName: String,
        reportedProfileId: String,
        reportedMemberName: String,
        reason: String,
        details: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val uid = requireUserId()
            require(reportedProfileId != uid) { "Cannot report your own profile." }
            val cleanDetails = details.trim().take(600)
            require(cleanDetails.length >= 5) { "Please provide at least 5 characters explaining the concern." }
            db.collection("reports").document().set(
                mapOf(
                    "reporterUid" to uid,
                    "reporterName" to reporterName.trim().take(60).ifBlank { "Member" },
                    "reportedProfileId" to reportedProfileId,
                    "reportedMemberName" to reportedMemberName.trim().take(60).ifBlank { "Member" },
                    "reason" to reason.trim().take(80).ifBlank { "Safety concern" },
                    "details" to cleanDetails,
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reports")
            Result.failure(e)
        }
    }

    suspend fun resolveReport(reportId: String, status: ReportStatus): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            requireUserId()
            val next = if (status == ReportStatus.DISMISSED) "DISMISSED" else "REVIEWED"
            db.collection("reports").document(reportId).update(
                mapOf(
                    "status" to next,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "reports/$reportId")
            Result.failure(e)
        }
    }

    suspend fun publishSuccessStory(
        coupleNames: String,
        title: String,
        quote: String,
        story: String,
        city: String,
        country: String,
        marriedAt: String,
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            requireUserId()
            db.collection("stories").document().set(
                mapOf(
                    "coupleNames" to coupleNames.trim().take(80),
                    "title" to title.trim().take(120),
                    "quote" to quote.trim().take(300),
                    "story" to story.trim().take(1600),
                    "city" to city.trim().take(60),
                    "country" to country.trim().take(60).ifBlank { "India" },
                    "marriedAt" to marriedAt.trim().take(40),
                    "featured" to true,
                    "approved" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "stories")
            Result.failure(e)
        }
    }

    private fun combineDialCode(dialCode: String, number: String?): String? {
        val raw = number?.trim().orEmpty()
        if (raw.isBlank()) return null
        if (raw.startsWith("+")) return raw.take(35)
        val cleanCode = dialCode.trim().ifBlank { "+91" }
        return "$cleanCode $raw".take(35)
    }

    private fun buildDefaultFamilySummary(
        fatherName: String,
        fatherOccupation: String,
        fatherOccupationOther: String,
        brothersCount: Int,
        sistersCount: Int,
    ): String {
        val parts = mutableListOf<String>()
        if (fatherName.isNotBlank()) parts += "Father: $fatherName"
        val occ = if (fatherOccupation.equals("Other", ignoreCase = true) && fatherOccupationOther.isNotBlank()) {
            fatherOccupationOther
        } else {
            fatherOccupation
        }
        if (occ.isNotBlank()) parts += "Occupation: $occ"
        if (brothersCount > 0 || sistersCount > 0) {
            parts += "$brothersCount brother(s), $sistersCount sister(s)"
        }
        return if (parts.isNotEmpty()) {
            parts.joinToString(" • ").take(400)
        } else {
            "Respectful Muslim household welcoming guardian-assisted family introductions."
        }
    }

    companion object {
        fun computeMembershipValidUntil(
            durationLabel: String,
            isFreePlan: Boolean = false,
        ): String {
            if (isFreePlan) return "Free Plan"
            if (durationLabel.contains("Nikah", ignoreCase = true) ||
                durationLabel.contains("Unlimited", ignoreCase = true)
            ) {
                return "Until Nikah (Lifetime)"
            }
            val cal = Calendar.getInstance()
            val months = when {
                durationLabel.contains("12", ignoreCase = true) -> 12
                durationLabel.contains("6", ignoreCase = true) -> 6
                durationLabel.contains("3", ignoreCase = true) -> 3
                else -> 0
            }
            if (months == 0) return "Active Membership"
            cal.add(Calendar.MONTH, months)
            val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            return "Valid until ${fmt.format(cal.time)}"
        }
    }
}
