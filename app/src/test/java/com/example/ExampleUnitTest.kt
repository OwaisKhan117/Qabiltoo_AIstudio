package com.example

import com.example.qabiltoo.DiscoverFilter
import com.example.qabiltoo.QabiltooUiState
import com.example.qabiltoo.VerificationTier
import com.example.qabiltoo.data.ProfileDoc
import com.example.qabiltoo.data.buildDeterministicMatchId
import com.example.qabiltoo.data.computeInitials
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun deterministicMatchId_isOrderIndependent() {
        val ab = buildDeterministicMatchId("uid_omar", "uid_ayesha")
        val ba = buildDeterministicMatchId("uid_ayesha", "uid_omar")
        assertEquals("uid_ayesha_uid_omar", ab)
        assertEquals(ab, ba)
    }

    @Test
    fun computeInitials_handlesFullAndSingleNames() {
        assertEquals("AS", computeInitials("Ayesha S."))
        assertEquals("OM", computeInitials("Omar"))
        assertEquals("QM", computeInitials("   "))
    }

    @Test
    fun photoPrivacyLock_onlyUnlocksForSelfAndMutualMatches() {
        val state = QabiltooUiState(
            currentUserId = "uid_me",
            mutualMatchIds = setOf("uid_matched"),
        )
        assertTrue(state.isPhotoUnlocked("uid_me"))
        assertTrue(state.isPhotoUnlocked("uid_matched"))
        assertFalse(state.isPhotoUnlocked("uid_stranger"))
    }

    @Test
    fun profileDoc_mapsTierSafelyAndFiltersDiscoverProfiles() {
        val ayesha = ProfileDoc(
            id = "uid_ayesha",
            ownerId = "uid_ayesha",
            displayName = "Ayesha S.",
            city = "Hyderabad",
            profession = "Pediatric Resident",
            tier = "GOLD",
            waliActive = true,
            openToRelocate = true,
            trustScore = 98,
        ).toMemberProfile()

        val unknownTier = ProfileDoc(
            id = "uid_other",
            ownerId = "uid_other",
            displayName = "Zaid M.",
            city = "Lucknow",
            profession = "Policy Fellow",
            tier = "UNKNOWN_FUTURE_TIER",
            waliActive = false,
            openToRelocate = false,
            trustScore = 82,
        ).toMemberProfile()

        assertEquals(VerificationTier.GOLD, ayesha.tier)
        assertEquals(VerificationTier.BLUE, unknownTier.tier)

        val state = QabiltooUiState(
            currentUserId = "uid_me",
            profiles = listOf(ayesha, unknownTier),
            activeFilter = DiscoverFilter.UNLIMITED_PROFILES,
        )
        val filteredIds = state.filteredProfiles.map { it.id }
        assertTrue("uid_ayesha" in filteredIds)
        assertFalse("uid_other" in filteredIds)
        assertTrue(state.filteredProfiles.all { it.hasUnlimitedMembership })

        // Verify all 4 required Discover categories exist in exact order
        assertEquals(
            listOf("Best Matches", "New Profiles", "Unlimited Profiles", "Shortlisted Profiles"),
            DiscoverFilter.entries.map { it.label },
        )
    }

    @Test
    fun worldLocationData_includesCountriesStatesCitiesAndCountryCodes() {
        val world = com.example.qabiltoo.WorldLocationData
        assertTrue(world.ALL_COUNTRIES.size >= 50)
        assertTrue(world.ALL_COUNTRIES.any { it.dialCode == "+91" && it.name == "India" })
        assertTrue(world.ALL_COUNTRIES.any { it.dialCode == "+971" && it.name == "United Arab Emirates" })
        assertTrue(world.ALL_COUNTRIES.any { it.dialCode == "+966" && it.name == "Saudi Arabia" })
        assertTrue(world.statesForCountry("India").contains("Telangana"))
        assertTrue(world.citiesFor("India", "Telangana").contains("Hyderabad"))
        assertTrue(world.citiesFor("United Arab Emirates", "Dubai").contains("Dubai"))
        assertEquals("6398199363", world.GUIDANCE_PHONE_NUMBER)
    }

    @Test
    fun photoPrivacyLock_unlocksOnAcceptedPhotoRequest() {
        val acceptedRequest = com.example.qabiltoo.PhotoRequestItem(
            id = "req_1",
            requesterUid = "uid_me",
            requesterName = "Me",
            targetUid = "uid_member",
            targetName = "Member",
            incoming = false,
            status = com.example.qabiltoo.PhotoRequestStatus.ACCEPTED,
            createdAt = "Just now",
        )
        val state = QabiltooUiState(
            currentUserId = "uid_me",
            photoRequests = listOf(acceptedRequest),
        )
        assertTrue(state.isPhotoUnlocked("uid_member"))
        assertFalse(state.isPhotoUnlocked("uid_other"))
    }

    @Test
    fun phoneFormatE164_normalizesInternationalNumbers() {
        val helper = com.example.qabiltoo.data.PhoneAuthHelper
        assertEquals("+919849000011", helper.formatE164("+91", "098490 00011"))
        assertEquals("+971504821190", helper.formatE164("971", "50-482-1190"))
        assertEquals("+447700900412", helper.formatE164("+44", "07700 900412"))
    }

    @Test
    fun photoReRequestResolution_prefersNewestPendingOverOlderDeclined() {
        val newestPending = com.example.qabiltoo.PhotoRequestItem(
            id = "req_new",
            requesterUid = "uid_me",
            requesterName = "Me",
            targetUid = "uid_member",
            targetName = "Member",
            incoming = false,
            status = com.example.qabiltoo.PhotoRequestStatus.PENDING,
            createdAt = "Just now",
        )
        val olderDeclined = com.example.qabiltoo.PhotoRequestItem(
            id = "req_old",
            requesterUid = "uid_me",
            requesterName = "Me",
            targetUid = "uid_member",
            targetName = "Member",
            incoming = false,
            status = com.example.qabiltoo.PhotoRequestStatus.DECLINED,
            createdAt = "Yesterday",
        )
        val state = QabiltooUiState(
            currentUserId = "uid_me",
            photoRequests = listOf(newestPending, olderDeclined),
        )
        assertEquals(
            com.example.qabiltoo.PhotoRequestStatus.PENDING,
            state.outgoingPhotoRequestFor("uid_member")?.status,
        )
        assertFalse(state.isPhotoUnlocked("uid_member"))
    }

    @Test
    fun seedMembers_satisfyFirestorePublicProfileRuleConstraints() {
        com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS.forEach { m ->
            assertTrue("${m.id} displayName", m.displayName.length in 2..60)
            assertTrue("${m.id} initials", m.initials.length in 1..3)
            assertTrue("${m.id} age", m.age in 18..90)
            assertTrue("${m.id} city", m.city.length in 2..60)
            assertTrue("${m.id} country", m.country.length in 2..60)
            assertTrue("${m.id} profession", m.profession.length in 2..80)
            assertTrue("${m.id} education", m.education.length in 2..100)
            assertTrue("${m.id} sectAndPractice", m.sectAndPractice.length in 2..80)
            assertTrue("${m.id} prayerHabit", m.prayerHabit.length in 2..80)
            assertTrue("${m.id} nikahTimeline", m.nikahTimeline.length in 2..60)
            assertTrue("${m.id} waliRelation", m.waliRelation.length in 2..40)
            assertTrue("${m.id} trustScore", m.trustScore in 0..100)
            assertTrue("${m.id} bio", m.bio.length <= 600)
            assertTrue("${m.id} familySummary", m.familySummary.length <= 400)
            assertTrue("${m.id} role", m.role in listOf("member", "admin"))
        }
    }

    @Test
    fun qabiltooSeedMembers_importsAll21MembersAndHelpers() {
        val all21 = com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS
        assertEquals(21, all21.size)
        assertEquals(10, all21.count { it.gender == "female" && it.role == "member" })
        assertEquals(10, all21.count { it.gender == "male" && it.role == "member" })
        assertEquals(1, all21.count { it.role == "admin" })

        val state = QabiltooUiState(currentUserId = "uid_test")
        assertEquals(21, state.allDirectoryProfiles.size)
        assertEquals(20, state.discoverProfiles.size)
        assertEquals("Ayesha S.", com.example.qabiltoo.QabiltooSeedMembers.maskDisplayName("Ayesha Siddiqui"))
        assertEquals("+91 98490 •• ••11", com.example.qabiltoo.QabiltooSeedMembers.maskPhone("+91 98490 00011"))
        assertTrue(com.example.qabiltoo.QabiltooSeedMembers.citiesForState("Telangana").contains("Hyderabad"))
    }

    @Test
    fun qabiltooContentData_matchesReferenceSiteInventory() {
        assertEquals(5, com.example.qabiltoo.QabiltooContentData.BUILTIN_SUCCESS_STORIES.size)
        assertEquals(3, com.example.qabiltoo.QabiltooContentData.MEMBERSHIP_SECTIONS.size)
        assertEquals(7, com.example.qabiltoo.QabiltooContentData.MEMBERSHIP_SECTIONS.sumOf { it.plans.size })
        assertEquals(6, com.example.qabiltoo.QabiltooContentData.LANDING_FAQS.size)
        assertEquals(10, com.example.qabiltoo.QabiltooContentData.HELP_CENTRE_FAQS.size)
        assertEquals(3, com.example.qabiltoo.QabiltooContentData.VERIFICATION_TIER_DETAILS.size)
        assertEquals(6, com.example.qabiltoo.QabiltooContentData.ETIQUETTE_GUIDELINES.size)
        assertEquals("ID Verified", VerificationTier.BLUE.label)
        assertEquals("Verified & Active", VerificationTier.GREEN.label)
        assertEquals("Elite Verified", VerificationTier.GOLD.label)
    }

    @Test
    fun splitInternationalPhone_preservesGlobalCountryCodes() {
        val world = com.example.qabiltoo.WorldLocationData
        assertEquals("+91" to "9849000011", world.splitInternationalPhone("+919849000011"))
        assertEquals("+971" to "504821190", world.splitInternationalPhone("+971 50 482 1190"))
        assertEquals("+966" to "553198420", world.splitInternationalPhone("+966553198420"))
        assertEquals("+44" to "7700900412", world.splitInternationalPhone("+44 7700 900412"))
        assertEquals("+1" to "4155551234", world.splitInternationalPhone("+14155551234"))
        assertEquals("+971" to "501234567", world.splitInternationalPhone("501234567", fallbackDialCode = "+971"))
        assertEquals("+91" to "", world.splitInternationalPhone(null))
    }

    @Test
    fun computeMembershipValidUntil_handlesFreeTimedAndUnlimitedPlans() {
        val repo = com.example.qabiltoo.data.QabiltooFirestoreRepository
        assertEquals("Free Plan", repo.computeMembershipValidUntil("Forever", isFreePlan = true))
        assertEquals("Until Nikah (Lifetime)", repo.computeMembershipValidUntil("Until Nikah", isFreePlan = false))
        assertEquals("Until Nikah (Lifetime)", repo.computeMembershipValidUntil("Unlimited Access", isFreePlan = false))
        assertTrue(repo.computeMembershipValidUntil("3 Months", isFreePlan = false).startsWith("Valid until "))
        assertTrue(repo.computeMembershipValidUntil("6 Months", isFreePlan = false).startsWith("Valid until "))
        assertTrue(repo.computeMembershipValidUntil("12 Months", isFreePlan = false).startsWith("Valid until "))
    }

    @Test
    fun allPhotoRequests_mergesCloudAndLocalSeedRequests() {
        val localReq = com.example.qabiltoo.PhotoRequestItem(
            id = "local_photo_seed_f1",
            requesterUid = "uid_me",
            requesterName = "Me",
            targetUid = "seed_f1",
            targetName = "Ayesha S.",
            incoming = false,
            status = com.example.qabiltoo.PhotoRequestStatus.PENDING,
            createdAt = "Just now",
        )
        val cloudReq = com.example.qabiltoo.PhotoRequestItem(
            id = "cloud_photo_1",
            requesterUid = "uid_other",
            requesterName = "Omar K.",
            targetUid = "uid_me",
            targetName = "Me",
            incoming = true,
            status = com.example.qabiltoo.PhotoRequestStatus.PENDING,
            createdAt = "Today",
        )
        val state = QabiltooUiState(
            currentUserId = "uid_me",
            photoRequests = listOf(cloudReq),
            localPhotoRequests = listOf(localReq),
        )
        assertEquals(2, state.allPhotoRequests.size)
        assertEquals(1, state.pendingIncomingPhotoRequests.size)
        assertEquals("local_photo_seed_f1", state.outgoingPhotoRequestFor("seed_f1")?.id)
    }

    @Test
    fun peekCachedBytes_and_findDirectoryProfile_behaveSafely() {
        val helper = com.example.qabiltoo.data.PhotoEncodingHelper
        assertEquals(null, helper.peekCachedBytes(null))
        assertEquals(null, helper.peekCachedBytes("https://example.com/photo.jpg"))
        assertEquals(null, helper.peekCachedBytes("data:image/jpeg;base64,not_cached_yet"))

        val myProf = com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS.first().copy(id = "uid_custom_me")
        val state = QabiltooUiState(
            currentUserId = "uid_custom_me",
            myProfile = myProf,
        )
        assertEquals(myProf, state.findDirectoryProfile("uid_custom_me"))
        assertEquals("seed_f1", state.findDirectoryProfile("seed_f1")?.id)
        assertEquals(null, state.findDirectoryProfile("missing_id"))
    }

    @Test
    fun passwordSecurityHelper_generatesStrong16CharPasswordsAndHashesWithoutPlaintext() {
        val helper = com.example.qabiltoo.data.PasswordSecurityHelper
        val generated = helper.generateSecurePassword()
        assertEquals(16, generated.length)
        assertTrue(generated.any { it.isUpperCase() })
        assertTrue(generated.any { it.isLowerCase() })
        assertTrue(generated.any { it.isDigit() })
        assertTrue(generated.any { !it.isLetterOrDigit() })

        val strength = helper.evaluatePasswordStrength(generated)
        assertTrue(strength.score >= 3)

        val hashed = helper.hashPassword(generated)
        assertTrue(hashed.encodedHash.startsWith("\$pbkdf2-sha256\$120000\$"))
        assertFalse(hashed.encodedHash.contains(generated))
        assertTrue(helper.verifyPassword(generated, hashed.encodedHash))
        assertFalse(helper.verifyPassword("WrongPassword!99", hashed.encodedHash))
    }

    @Test
    fun mobileOtpPolicy_validatesIndianAndInternationalNumbersAndEnforcesExpiryAttemptsAndRateLimits() {
        val helper = com.example.qabiltoo.data.PhoneAuthHelper
        assertTrue(helper.validatePhoneNumber("+91", "9849000011").isValid)
        assertEquals("+919849000011", helper.validatePhoneNumber("+91", "9849000011").e164)
        assertFalse(helper.validatePhoneNumber("+91", "1234567890").isValid)
        assertFalse(helper.validatePhoneNumber("+91", "984900001").isValid)
        assertTrue(helper.validatePhoneNumber("+971", "504821190").isValid)
        assertFalse(helper.validatePhoneNumber("+44", "12345").isValid)

        var nowMs = 1_000_000L
        val manager = com.example.qabiltoo.data.MobileOtpManager(clockMs = { nowMs })
        val phone = "+919849000011"

        assertTrue(manager.canSendOtp(phone).allowed)
        manager.recordOtpSent(phone)

        // Resend cooldown within 60s
        nowMs += 10_000L
        assertFalse(manager.canSendOtp(phone).allowed)

        // Non-6-digit OTP rejected without burning challenge
        assertFalse(manager.validateOtpSubmission(phone, "12345").canSubmit)
        assertTrue(manager.validateOtpSubmission(phone, "123456").canSubmit)

        // 3 wrong attempts lock the challenge
        manager.recordFailedVerificationAttempt(phone)
        manager.recordFailedVerificationAttempt(phone)
        val third = manager.recordFailedVerificationAttempt(phone)
        assertTrue(third?.locked == true)
        assertFalse(manager.validateOtpSubmission(phone, "123456").canSubmit)

        // After cooldown, request a fresh OTP and verify 5-minute expiry
        nowMs += 65_000L
        manager.recordOtpSent(phone)
        assertTrue(manager.validateOtpSubmission(phone, "654321").canSubmit)
        nowMs += com.example.qabiltoo.data.MobileOtpManager.EXPIRY_MS + 1_000L
        val expiredOutcome = manager.validateOtpSubmission(phone, "654321")
        assertFalse(expiredOutcome.canSubmit)
        assertTrue(expiredOutcome.errorMessage?.contains("expired", ignoreCase = true) == true)

        // Per-client/IP global limit of 5 requests within 15 minutes
        val managerClientLimit = com.example.qabiltoo.data.MobileOtpManager(clockMs = { 5_000_000L })
        repeat(5) { idx ->
            val p = "+91984900001$idx"
            assertTrue(managerClientLimit.canSendOtp(p).allowed)
            managerClientLimit.recordOtpSent(p)
        }
        assertFalse(managerClientLimit.canSendOtp("+919849000099").allowed)
    }

    @Test
    fun discoverOppositeGenderAndBlocking_andNikahForeverSearch_workAccurately() {
        val groomMe = com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS.first { it.gender == "male" && it.role != "admin" }
            .copy(id = "uid_groom_me")
        val brideMe = com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS.first { it.gender == "female" && it.role != "admin" }
            .copy(id = "uid_bride_me")

        // Groom logged in -> sees only Brides even if client filter tries gender = "male"
        val groomState = QabiltooUiState(
            currentUserId = "uid_groom_me",
            myProfile = groomMe,
            blockedProfileIds = setOf("seed_f1"),
            advancedFilters = com.example.qabiltoo.AdvancedFilterState(gender = "male"),
        )
        assertTrue(groomState.discoverProfiles.isNotEmpty())
        assertTrue(groomState.discoverProfiles.all { it.gender == "female" && it.id != "seed_f1" })
        assertTrue(groomState.curatedMatches.all { it.gender == "female" && it.id != "seed_f1" })
        assertTrue(groomState.filteredProfiles.all { it.gender == "female" && it.id != "seed_f1" })

        // Bride logged in -> sees only Grooms
        val brideState = QabiltooUiState(
            currentUserId = "uid_bride_me",
            myProfile = brideMe,
        )
        assertTrue(brideState.discoverProfiles.isNotEmpty())
        assertTrue(brideState.discoverProfiles.all { it.gender == "male" })
        assertTrue(brideState.curatedMatches.all { it.gender == "male" })

        // Guest logged out -> mixed Grooms + Brides
        val guestState = QabiltooUiState()
        assertTrue(guestState.discoverProfiles.any { it.gender == "female" })
        assertTrue(guestState.discoverProfiles.any { it.gender == "male" })

        // Nikah Forever search supports initials, age range, and height bounds
        val ageRangeResults = groomState.copy(searchQuery = "24-27").filteredProfiles
        assertTrue(ageRangeResults.isNotEmpty())
        assertTrue(ageRangeResults.all { it.age in 24..27 && it.gender == "female" })

        val initialResults = guestState.copy(searchQuery = "AS").filteredProfiles
        assertTrue(initialResults.any { it.initials.equals("AS", ignoreCase = true) })

        val heightLabels = com.example.qabiltoo.WorldLocationData.formatHeightRangeEndpoint(137, isMin = true)
        assertEquals("Min Below 4ft 6in" to "Min Below 137 cm", heightLabels)
    }

    @Test
    fun namazCommitment_andProfileCreatedBy_modelAndFilterChecks() {
        // 1. Namaz Commitment uses Occasionally instead of Sometimes; Hijab keeps Sometimes
        assertTrue(com.example.qabiltoo.QabiltooSeedMembers.NAMAZ_OPTIONS.contains("Occasionally"))
        assertFalse(com.example.qabiltoo.QabiltooSeedMembers.NAMAZ_OPTIONS.contains("Sometimes"))
        assertTrue(com.example.qabiltoo.QabiltooSeedMembers.HIJAB_OPTIONS.contains("Sometimes"))
        assertEquals("Occasionally", com.example.qabiltoo.ProfileCreatedBy.normalizeNamazHabit("Sometimes"))
        assertEquals("Occasionally", com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS.first { it.id == "seed_f6" }.prayerHabit)
        assertEquals("Occasionally", com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS.first { it.id == "seed_m7" }.prayerHabit)

        // Filter on Occasionally matches both normalized and legacy "Sometimes" docs
        val state = QabiltooUiState(
            currentUserId = "uid_me",
            advancedFilters = com.example.qabiltoo.AdvancedFilterState(prayerHabit = "Occasionally"),
        )
        assertTrue(state.filteredProfiles.any { it.id == "seed_f6" })
        assertTrue(state.filteredProfiles.any { it.id == "seed_m7" })
        assertTrue(state.filteredProfiles.all { it.prayerHabit == "Occasionally" })

        // 2. ProfileCreatedBy mapping & defaults
        assertEquals(com.example.qabiltoo.ProfileCreatedBy.SELF, com.example.qabiltoo.ProfileCreatedBy.fromRaw(null, "self", "Father"))
        assertEquals("Self Managed", com.example.qabiltoo.ProfileCreatedBy.SELF.badgeText)
        assertEquals("This member manages their own profile", com.example.qabiltoo.ProfileCreatedBy.SELF.tooltipText)

        listOf(
            com.example.qabiltoo.ProfileCreatedBy.PARENT,
            com.example.qabiltoo.ProfileCreatedBy.GUARDIAN,
            com.example.qabiltoo.ProfileCreatedBy.RELATIVE,
        ).forEach { familyType ->
            assertEquals("Managed by Family", familyType.badgeText)
            assertEquals("This profile is managed by the member's family", familyType.tooltipText)
        }
        assertEquals(
            com.example.qabiltoo.ProfileCreatedBy.PARENT,
            com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS.first { it.id == "seed_f3" }.createdBy,
        )
        assertEquals(
            com.example.qabiltoo.ProfileCreatedBy.RELATIVE,
            com.example.qabiltoo.QabiltooSeedMembers.ALL_21_MEMBERS.first { it.id == "seed_f7" }.createdBy,
        )
    }
}
