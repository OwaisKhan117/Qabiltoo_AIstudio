package com.example

import com.example.qabiltoo.QabiltooSeedMembers
import com.example.qabiltoo.ai.AiExtractedFilters
import com.example.qabiltoo.ai.AssistantTurnHistory
import com.example.qabiltoo.ai.MatchmakerAiService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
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

    @Test
    fun parseMatchmakerResponseJson_filtersInvalidIdsAndExtractsFilters() {
        val rawJson = """
            {
              "reply": "Assalamu Alaikum! Here are two strong matches from Hyderabad.",
              "recommendations": [
                {
                  "profileId": "seed_f1",
                  "matchReason": "Matches Deobandi practice and city.",
                  "highlightTag": "Hyderabad · Doctor",
                  "compatibilityScore": 94
                },
                {
                  "profileId": "invented_fake_id",
                  "matchReason": "Should be ignored.",
                  "highlightTag": "Fake",
                  "compatibilityScore": 99
                },
                {
                  "profileId": "seed_f1",
                  "matchReason": "Duplicate should be ignored.",
                  "highlightTag": "Duplicate",
                  "compatibilityScore": 90
                }
              ],
              "suggestedKeywords": ["Open to relocate", "Elite Verified", "open to relocate"],
              "extractedFilters": {
                "gender": "female",
                "city": "Hyderabad",
                "maslak": "Deobandi",
                "ageMin": 23,
                "ageMax": 29
              }
            }
        """.trimIndent()

        val parsed = MatchmakerAiService.parseMatchmakerResponseJson(
            rawText = rawJson,
            validProfileIds = setOf("seed_f1", "seed_f2"),
        )

        assertEquals("Assalamu Alaikum! Here are two strong matches from Hyderabad.", parsed.reply)
        assertEquals(1, parsed.recommendations.size)
        assertEquals("seed_f1", parsed.recommendations.first().profileId)
        assertEquals(94, parsed.recommendations.first().compatibilityScore)
        assertEquals(listOf("Open to relocate", "Elite Verified"), parsed.suggestedKeywords)
        assertTrue(parsed.extractedFilters?.hasActiveFilter == true)
        assertEquals("Hyderabad", parsed.extractedFilters?.city)
    }

    @Test
    fun buildMatchmakerPrompt_prioritizesOppositeGenderProfilesFirst() {
        val members = QabiltooSeedMembers.ALL_21_MEMBERS.filter { it.role != "admin" }
        val maleUser = members.first { it.gender == "male" }
        val prompt = MatchmakerAiService.buildMatchmakerPrompt(
            userKeywords = "Suggest compatible Rishtas",
            myProfile = maleUser,
            directoryProfiles = members,
            recentHistory = emptyList(),
        )
        val firstFemaleIdx = prompt.indexOf("gender=female")
        val firstMaleIdx = prompt.indexOf("gender=male", startIndex = prompt.indexOf("LIVE QABILTOO MEMBER DIRECTORY"))
        assertTrue(firstFemaleIdx > 0 && firstMaleIdx > firstFemaleIdx)
    }
}
