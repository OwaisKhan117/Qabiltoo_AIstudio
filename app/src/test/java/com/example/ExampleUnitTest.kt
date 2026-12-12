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
            activeFilter = DiscoverFilter.GOLD_VERIFIED,
        )
        val filteredIds = state.filteredProfiles.map { it.id }
        assertTrue("uid_ayesha" in filteredIds)
        assertFalse("uid_other" in filteredIds)
        assertTrue(state.filteredProfiles.all { it.tier == VerificationTier.GOLD })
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
        assertEquals("Premium Verified", VerificationTier.GOLD.label)
    }
}

