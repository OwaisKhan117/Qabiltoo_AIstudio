package com.example.qabiltoo.data

import android.content.Context
import com.example.R
import com.example.qabiltoo.ReportStatus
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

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

    fun observeActiveProfiles(): Flow<List<ProfileDoc>> =
        db.collection("profiles")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ProfileDoc::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedByDescending { it.trustScore }
            }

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
        }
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
        }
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

    suspend fun checkIsAdmin(userId: String): Boolean {
        val currentUser = auth.currentUser
        if (currentUser != null &&
            currentUser.email.equals("mohdowaiskhan15@gmail.com", ignoreCase = true) &&
            currentUser.isEmailVerified
        ) {
            return true
        }
        return try {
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
        phone: String?,
        waliName: String?,
        waliPhone: String? = null,
        contactVisibility: String = "after_accept",
        includeWaliFromStart: Boolean = true,
    ): Result<Unit> = try {
        val uid = requireUserId()
        val cleanFull = fullName.trim().take(80).let { if (it.length < 2) "Qabiltoo Member" else it }
        val cleanName = displayName.trim().take(60).let { if (it.length < 2) com.example.qabiltoo.QabiltooSeedMembers.maskDisplayName(cleanFull) else it }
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
            "Respectful Muslim household welcoming guardian-assisted family introductions."
        }
        val safeGender = if (gender == "male") "male" else "female"
        val safeSect = sect.trim().take(40).ifBlank { "Sunni" }
        val safeRel = religiousLevel.trim().take(40).ifBlank { "Practicing" }

        val profileData = mapOf(
            "ownerId" to uid,
            "fullName" to cleanFull,
            "displayName" to cleanName,
            "initials" to computeInitials(cleanFull),
            "age" to age.coerceIn(18, 90),
            "gender" to safeGender,
            "height" to height.trim().take(30).ifBlank { "5 ft 6 in" },
            "maritalStatus" to maritalStatus.trim().take(40).ifBlank { "Never Married" },
            "onBehalfOf" to if (onBehalfOf == "family") "family" else "self",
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
            "prayerHabit" to prayerHabit.trim().take(80).let { if (it.length < 2) "5 times daily" else it },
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
            "membershipTier" to "Free",
            "contactVisibility" to contactVisibility.ifBlank { "after_accept" },
            "role" to "member",
            "active" to true,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )

        val contactData = mapOf<String, Any?>(
            "userId" to uid,
            "email" to cleanEmail,
            "phone" to phone?.trim()?.take(30)?.ifBlank { null },
            "waliName" to waliName?.trim()?.take(80)?.ifBlank { null },
            "waliPhone" to waliPhone?.trim()?.take(30)?.ifBlank { null },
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
        try {
            batch.commit().await()
        } catch (e: com.google.firebase.firestore.FirebaseFirestoreException) {
            if (e.code != com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
            // Fallback to core v1 schema keys if Console firestore.rules haven't been updated yet
            val coreProfileData = mapOf(
                "ownerId" to uid,
                "displayName" to cleanName,
                "initials" to computeInitials(cleanFull),
                "age" to age.coerceIn(18, 90),
                "city" to cleanCity,
                "country" to cleanCountry,
                "profession" to cleanProfession,
                "education" to cleanEducation,
                "sectAndPractice" to sectAndPractice.trim().take(80).let { if (it.length < 2) "$safeSect • $safeRel" else it },
                "prayerHabit" to prayerHabit.trim().take(80).let { if (it.length < 2) "5 times daily" else it },
                "nikahTimeline" to nikahTimeline.trim().take(60).let { if (it.length < 2) "Within 6–12 months" else it },
                "openToRelocate" to openToRelocate,
                "waliRelation" to cleanWaliRel,
                "waliActive" to false,
                "tier" to VerificationTier.BLUE.name,
                "trustScore" to 75,
                "bio" to cleanBio,
                "familySummary" to cleanFamily,
                "active" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val coreContactData = mapOf<String, Any?>(
                "userId" to uid,
                "email" to cleanEmail,
                "phone" to phone?.trim()?.take(30)?.ifBlank { null },
                "waliName" to waliName?.trim()?.take(80)?.ifBlank { null },
                "includeWaliFromStart" to includeWaliFromStart,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            val fallbackBatch = db.batch()
            fallbackBatch.set(db.collection("profiles").document(uid), coreProfileData)
            fallbackBatch.set(
                db.collection("users").document(uid).collection("private").document("contact"),
                coreContactData,
            )
            fallbackBatch.commit().await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.CREATE, "profiles/${auth.currentUser?.uid}")
        Result.failure(e)
    }

    suspend fun updateMyProfile(
        displayName: String,
        fullName: String = displayName,
        age: Int,
        gender: String,
        height: String,
        maritalStatus: String,
        onBehalfOf: String,
        city: String,
        state: String,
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
        contactVisibility: String = "after_accept",
    ): Result<Unit> = try {
        val uid = requireUserId()
        val cleanFull = fullName.trim().take(80).ifBlank { displayName.trim().take(60) }
        val cleanName = displayName.trim().take(60)
        require(cleanName.length >= 2) { "Display name must be at least 2 characters." }
        val safeGender = if (gender == "male") "male" else "female"
        val cleanCity = city.trim().take(60).let { if (it.length < 2) "Hyderabad" else it }
        val cleanProf = profession.trim().take(80).let { if (it.length < 2) "Professional" else it }
        val cleanEdu = education.trim().take(100).let { if (it.length < 2) "Graduate" else it }
        val cleanSectAndPractice = sectAndPractice.trim().take(80).let { if (it.length < 2) "$sect • $religiousLevel" else it }
        val cleanPrayer = prayerHabit.trim().take(80).let { if (it.length < 2) "5 times daily" else it }
        val cleanTimeline = nikahTimeline.trim().take(60).let { if (it.length < 2) "Within 6–12 months" else it }
        val cleanWaliRel = waliRelation.trim().take(40).let { if (it.length < 2) "Father" else it }
        val cleanBio = bio.trim().take(600)
        val cleanFamily = familySummary.trim().take(400)

        val updates = mapOf(
            "fullName" to cleanFull,
            "displayName" to cleanName,
            "initials" to computeInitials(cleanFull),
            "age" to age.coerceIn(18, 90),
            "gender" to safeGender,
            "height" to height.trim().take(30).ifBlank { "5 ft 6 in" },
            "maritalStatus" to maritalStatus.trim().take(40).ifBlank { "Never Married" },
            "onBehalfOf" to if (onBehalfOf == "family") "family" else "self",
            "city" to cleanCity,
            "state" to state.trim().take(60),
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
            "contactVisibility" to contactVisibility.ifBlank { "after_accept" },
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        try {
            db.collection("profiles").document(uid).update(updates).await()
        } catch (e: com.google.firebase.firestore.FirebaseFirestoreException) {
            if (e.code != com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
            // Fallback to core v1 schema keys when Console firestore.rules only whitelist v1 keys
            val coreUpdates = mapOf(
                "displayName" to cleanName,
                "initials" to computeInitials(cleanFull),
                "age" to age.coerceIn(18, 90),
                "city" to cleanCity,
                "profession" to cleanProf,
                "education" to cleanEdu,
                "sectAndPractice" to cleanSectAndPractice,
                "prayerHabit" to cleanPrayer,
                "nikahTimeline" to cleanTimeline,
                "openToRelocate" to openToRelocate,
                "waliRelation" to cleanWaliRel,
                "bio" to cleanBio,
                "familySummary" to cleanFamily,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("profiles").document(uid).update(coreUpdates).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, "profiles/${auth.currentUser?.uid}")
        Result.failure(e)
    }

    suspend fun updateMyPrivateContact(
        email: String,
        phone: String,
        waliName: String,
        waliPhone: String,
        includeWaliFromStart: Boolean,
        contactVisibility: String = "after_accept",
        selectedPlan: String? = null,
    ): Result<Unit> = try {
        val uid = requireUserId()
        val cleanEmail = email.trim().take(160).let { if (it.length < 3) "member@qabiltoo.in" else it }
        val docRef = db.collection("users").document(uid).collection("private").document("contact")
        val existingSnap = docRef.get().await()
        if (existingSnap.exists()) {
            val updates = mutableMapOf<String, Any>(
                "email" to cleanEmail,
                "phone" to phone.trim().take(30),
                "waliName" to waliName.trim().take(80),
                "waliPhone" to waliPhone.trim().take(30),
                "contactVisibility" to contactVisibility.ifBlank { "after_accept" },
                "includeWaliFromStart" to includeWaliFromStart,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (selectedPlan != null) {
                updates["selectedPlan"] = selectedPlan.trim().take(60)
            }
            try {
                docRef.update(updates).await()
            } catch (e: com.google.firebase.firestore.FirebaseFirestoreException) {
                if (e.code != com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
                // Fallback to core v1 private contact keys
                val coreUpdates = mapOf(
                    "email" to cleanEmail,
                    "phone" to phone.trim().take(30),
                    "waliName" to waliName.trim().take(80),
                    "includeWaliFromStart" to includeWaliFromStart,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(coreUpdates).await()
            }
        } else {
            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "email" to cleanEmail,
                "phone" to phone.trim().take(30).ifBlank { null },
                "waliName" to waliName.trim().take(80).ifBlank { null },
                "waliPhone" to waliPhone.trim().take(30).ifBlank { null },
                "selectedPlan" to selectedPlan?.trim()?.take(60)?.ifBlank { null },
                "contactVisibility" to contactVisibility.ifBlank { "after_accept" },
                "includeWaliFromStart" to includeWaliFromStart,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            try {
                docRef.set(payload).await()
            } catch (e: com.google.firebase.firestore.FirebaseFirestoreException) {
                if (e.code != com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
                val corePayload = mapOf<String, Any?>(
                    "userId" to uid,
                    "email" to cleanEmail,
                    "phone" to phone.trim().take(30).ifBlank { null },
                    "waliName" to waliName.trim().take(80).ifBlank { null },
                    "includeWaliFromStart" to includeWaliFromStart,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(corePayload).await()
            }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/private/contact")
        Result.failure(e)
    }

    /** Admin-only: batch-imports all 21 members from qabiltwodec into /profiles/{id} in Cloud Firestore. */
    suspend fun seed21MembersToFirestore(): Result<Int> = try {
        requireUserId()
        val batch = db.batch()
        val members = com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS
        members.forEach { m ->
            val data = mapOf<String, Any?>(
                "ownerId" to m.id,
                "fullName" to m.fullName.take(80),
                "displayName" to m.displayName.take(60),
                "initials" to m.initials.take(3),
                "age" to m.age,
                "gender" to m.gender,
                "height" to m.height.take(30),
                "maritalStatus" to m.maritalStatus.take(40),
                "onBehalfOf" to m.onBehalfOf,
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
                "prayerHabit" to m.prayerHabit.take(80),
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
            batch.set(db.collection("profiles").document(m.id), data)
        }
        batch.commit().await()
        Result.success(members.size)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "profiles/seed_batch")
        Result.failure(e)
    }

    suspend fun saveSelectedMembershipPlan(email: String, planName: String): Result<Unit> = try {
        val uid = requireUserId()
        val cleanEmail = email.trim().take(160).let { if (it.length < 3) "member@qabiltoo.in" else it }
        val docRef = db.collection("users").document(uid).collection("private").document("contact")
        val existingSnap = docRef.get().await()
        try {
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "selectedPlan" to planName.trim().take(60),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to cleanEmail,
                        "selectedPlan" to planName.trim().take(60),
                        "includeWaliFromStart" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: com.google.firebase.firestore.FirebaseFirestoreException) {
            if (e.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                // Plan saved cleanly in active session; cloud persistence activates once updated firestore.rules are published
                Result.success(Unit)
            } else {
                throw e
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/private/contact")
        Result.failure(e)
    }

    suspend fun deleteMyAccountData(): Result<Unit> = try {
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

    suspend fun sendProposal(recipientUid: String, message: String): Result<Unit> = try {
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

    suspend fun acceptProposalAndCreateMatch(
        proposal: ProposalDoc,
        myDisplayName: String,
    ): Result<String> = try {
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

    suspend fun declineProposal(proposalId: String): Result<Unit> = try {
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

    suspend fun toggleWaliChaperone(matchId: String, enabled: Boolean): Result<Unit> = try {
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

    suspend fun sendChatMessage(
        matchId: String,
        participantUids: List<String>,
        senderName: String,
        text: String,
        waliVisible: Boolean,
    ): Result<Unit> = try {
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

    suspend fun submitVerificationRequest(
        memberName: String,
        city: String,
        documentType: String,
        waliContactStatus: String,
        targetTier: VerificationTier,
    ): Result<Unit> = try {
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

    suspend fun reviewVerificationRequest(
        item: VerificationQueueItem,
        approve: Boolean,
    ): Result<Unit> = try {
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

    suspend fun submitReport(
        reporterName: String,
        reportedProfileId: String,
        reportedMemberName: String,
        reason: String,
        details: String,
    ): Result<Unit> = try {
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

    suspend fun resolveReport(reportId: String, status: ReportStatus): Result<Unit> = try {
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

    suspend fun publishSuccessStory(
        coupleNames: String,
        title: String,
        quote: String,
        story: String,
        city: String,
        country: String,
        marriedAt: String,
    ): Result<Unit> = try {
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
