package com.example

import com.example.qabiltoo.QabiltooSeedMembers
import com.example.qabiltoo.ai.AiExtractedFilters
import com.example.qabiltoo.ai.AssistantTurnHistory
import com.example.qabiltoo.ai.MatchmakerAiService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchmakerAiUnitTest {

    @Test
    fun extractedFilters_normalizesCityStateMaslakAndRanges() {
        val extracted = AiExtractedFilters(
            gender = "bride",
            city = "hyderabad",
            state = "all",
            sect = "sunni",
            maslak = "deobandi",
            maritalStatus = "Never Married",
            verificationTier = "gold",
            relocateOnly = true,
            ageMin = 23,
            ageMax = 29,
        )

        assertTrue(extracted.hasActiveFilter)
        val summary = extracted.summaryLabels()
        assertTrue(summary.contains("deobandi"))
        assertTrue(summary.contains("hyderabad"))
        assertTrue(summary.contains("Open to Relocate"))

        val advanced = extracted.toAdvancedFilterState()
        assertEquals("female", advanced.gender)
        assertEquals("Hyderabad", advanced.city)
        assertEquals("Telangana", advanced.state)
        assertEquals("Sunni", advanced.sect)
        assertEquals("Deobandi", advanced.maslak)
        assertEquals("Never Married", advanced.maritalStatus)
        assertEquals("GOLD", advanced.verificationTier)
        assertTrue(advanced.relocateOnly)
        assertEquals(23, advanced.ageMin)
        assertEquals(29, advanced.ageMax)
    }

    @Test
    fun extractedFilters_defaultsReportNoActiveFilters() {
        val empty = AiExtractedFilters()
        assertFalse(empty.hasActiveFilter)
        assertTrue(empty.summaryLabels().isEmpty())
    }

    @Test
    fun buildMatchmakerPrompt_includesDirectoryMembersHistoryAndKeywords() {
        val members = QabiltooSeedMembers.ALL_21_MEMBERS
            .filter { it.role != "admin" }
            .mapIndexed { idx, p -> if (idx == 0) p.copy(maslak = "Deobandi") else p }
        val prompt = MatchmakerAiService.buildMatchmakerPrompt(
            userKeywords = "Deobandi Mumbai UX Designer",
            myProfile = QabiltooSeedMembers.ALL_21_MEMBERS.first { it.gender == "male" && it.role != "admin" },
            directoryProfiles = members,
            recentHistory = listOf(
                AssistantTurnHistory(fromUser = true, text = "Mumbai matches"),
                AssistantTurnHistory(fromUser = false, text = "Found matches in Mumbai."),
            ),
        )

        assertTrue(prompt.contains("LIVE QABILTOO MEMBER DIRECTORY (20 MEMBERS)"))
        assertTrue(prompt.contains("id=seed_f1"))
        assertTrue(prompt.contains("city=Mumbai"))
        assertTrue(prompt.contains("sect=Sunni"))
        assertTrue(prompt.contains("maslak=Deobandi"))
        assertTrue(prompt.contains("Deobandi Mumbai UX Designer"))
        assertTrue(prompt.contains("RECENT CONVERSATION"))
    }
}
