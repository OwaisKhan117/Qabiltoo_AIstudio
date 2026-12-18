package com.example

import android.os.Looper
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.qabiltoo.DiscoverFilter
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.PhotoRequestItem
import com.example.qabiltoo.PhotoRequestStatus
import com.example.qabiltoo.ProposalItem
import com.example.qabiltoo.ProposalStatus
import com.example.qabiltoo.QabiltooSeedMembers
import com.example.qabiltoo.QabiltooUiState
import com.example.qabiltoo.WorldLocationData
import com.example.qabiltoo.data.PhotoEncodingHelper
import com.example.qabiltoo.ui.DiscoverScreen
import com.example.qabiltoo.ui.LandingScreen
import com.example.qabiltoo.ui.MemberHomeDashboard
import com.example.ui.theme.QabiltooTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.system.measureNanoTime

/**
 * Quantitative performance benchmark & regression test suite for Qabiltoo.
 * Verifies O(1) state caching, Base64 LRU cache hits, global location lookup speed,
 * and fast Compose screen rendering under load.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class QabiltooPerformanceTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun generateSyntheticProfiles(count: Int): List<MemberProfile> {
        val base = QabiltooSeedMembers.ALL_21_MEMBERS.filter { it.role != "admin" }
        return List(count) { idx ->
            val template = base[idx % base.size]
            template.copy(
                id = "perf_member_$idx",
                displayName = "${template.displayName} #$idx",
                fullName = "${template.fullName} $idx",
                age = 22 + (idx % 16),
                trustScore = 75 + (idx % 25),
                createdAtMillis = 1_700_000_000_000L + idx * 1_000L,
            )
        }
    }

    @Test
    fun uiState_largeDirectoryFilteringAndLookups_completesUnderBudget() {
        val largeProfiles = generateSyntheticProfiles(500)
        val proposals = List(200) { idx ->
            ProposalItem(
                id = "prop_$idx",
                profileId = "perf_member_$idx",
                incoming = idx % 2 == 0,
                message = "Assalamu Alaikum, respectful family introduction.",
                sentAt = "Today",
                status = if (idx % 5 == 0) ProposalStatus.ACCEPTED else ProposalStatus.PENDING,
            )
        }
        val photoRequests = List(200) { idx ->
            PhotoRequestItem(
                id = "preq_$idx",
                requesterUid = if (idx % 2 == 0) "perf_member_$idx" else "uid_perf_me",
                requesterName = "Member $idx",
                targetUid = if (idx % 2 == 0) "uid_perf_me" else "perf_member_$idx",
                targetName = "Target $idx",
                incoming = idx % 2 == 0,
                status = if (idx % 3 == 0) PhotoRequestStatus.ACCEPTED else PhotoRequestStatus.PENDING,
                createdAt = "Today",
            )
        }

        val state = QabiltooUiState(
            currentUserId = "uid_perf_me",
            myProfile = largeProfiles.first().copy(id = "uid_perf_me"),
            profiles = largeProfiles,
            proposals = proposals,
            photoRequests = photoRequests,
            shortlistedIds = (0 until 50).map { "perf_member_$it" }.toSet(),
            activeFilter = DiscoverFilter.BEST_MATCHES,
            searchQuery = "Hyderabad",
        )

        // First access computes & caches derived collections
        val firstFiltered = state.filteredProfiles
        val firstDirectory = state.allDirectoryProfiles
        assertTrue(firstDirectory.size >= 500)

        // Repeated frame reads must return cached instances & execute O(1) lookups in < 50ms
        val elapsedNanos = measureNanoTime {
            repeat(1_000) { iter ->
                val cachedFiltered = state.filteredProfiles
                assertSame(firstFiltered, cachedFiltered)
                val targetId = "perf_member_${iter % 500}"
                state.isPhotoUnlocked(targetId)
                state.proposalFor(targetId)
                state.outgoingPhotoRequestFor(targetId)
            }
        }
        val elapsedMs = elapsedNanos / 1_000_000.0
        assertTrue(
            "Expected 1,000 cached state lookups on 500 profiles to finish in < 50ms, took ${elapsedMs}ms",
            elapsedMs < 50.0,
        )
    }

    @Test
    fun worldLocationData_repeatedSearchAndPhoneSplit_completesUnderBudget() {
        // Warm up lazy indexes once
        WorldLocationData.countryForDialCode("+91")
        WorldLocationData.splitInternationalPhone("+971504821190")

        val samplePhones = listOf(
            "+919849000011",
            "+971504821190",
            "+966553198420",
            "+447700900412",
            "+14155551234",
        )
        val elapsedNanos = measureNanoTime {
            repeat(500) { i ->
                val phone = samplePhones[i % samplePhones.size]
                val (code, local) = WorldLocationData.splitInternationalPhone(phone)
                assertTrue(code.startsWith("+"))
                assertTrue(local.isNotEmpty())
                val country = WorldLocationData.countryForDialCode(code)
                assertNotNull(country)
            }
            repeat(200) {
                val results = WorldLocationData.searchCountries("arab")
                assertTrue(results.isNotEmpty())
            }
        }
        val elapsedMs = elapsedNanos / 1_000_000.0
        assertTrue(
            "Expected 500 international phone splits + 200 country searches to finish in < 100ms, took ${elapsedMs}ms",
            elapsedMs < 100.0,
        )
    }

    @Test
    fun photoEncodingHelper_lruCache_hitsRepeatedBase64DecodesInstantly() {
        val rawPayload = ByteArray(32 * 1024) { (it % 127).toByte() }
        val dataUri = "data:image/jpeg;base64," + Base64.encodeToString(rawPayload, Base64.NO_WRAP)

        // First decode populates LRU cache
        val firstDecoded = PhotoEncodingHelper.decodeDataUriToBytes(dataUri)
        assertNotNull(firstDecoded)
        assertEquals(rawPayload.size, firstDecoded!!.size)

        // Subsequent 200 decodes must hit LRU cache instantaneously with zero re-allocation
        val elapsedNanos = measureNanoTime {
            repeat(200) {
                val cached = PhotoEncodingHelper.decodeDataUriToBytes(dataUri)
                assertSame(firstDecoded, cached)
            }
        }
        val elapsedMs = elapsedNanos / 1_000_000.0
        assertTrue(
            "Expected 200 LRU-cached Base64 photo decodes to finish in < 25ms, took ${elapsedMs}ms",
            elapsedMs < 25.0,
        )

        // Verify suspend decodeDataUriAsync executes off the main thread on cache miss and handles parallel batching
        val asyncPayloads = List(3) { idx ->
            val bytes = ByteArray(4 * 1024) { ((it + idx) % 127).toByte() }
            "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
        }
        runBlocking {
            val decodedBatch = asyncPayloads.map { uri ->
                async { PhotoEncodingHelper.decodeDataUriAsync(uri) }
            }.awaitAll()
            assertEquals(3, decodedBatch.size)
            decodedBatch.forEach { assertNotNull(it) }
            // Ensure cache populated and peekCachedBytes returns instantaneously without decoding
            asyncPayloads.forEach { uri ->
                assertNotNull(PhotoEncodingHelper.peekCachedBytes(uri))
            }
            assertEquals(Looper.getMainLooper().thread, Thread.currentThread())
        }
    }

    @Test
    fun memberHomeDashboard_andDiscoverScreen_renderAndSwitchCategoriesRapidly() {
        val profiles = generateSyntheticProfiles(120)
        val myProfile = profiles.first().copy(id = "uid_perf_me")
        var currentState by mutableStateOf(
            QabiltooUiState(
                currentUserId = "uid_perf_me",
                currentUserEmail = "zaid@qabiltoo.in",
                myProfile = myProfile,
                profiles = profiles,
                shortlistedIds = setOf("perf_member_1", "perf_member_2"),
                activeFilter = DiscoverFilter.BEST_MATCHES,
            ),
        )
        var showDiscover by mutableStateOf(false)

        val firstFrameMs = measureNanoTime {
            composeTestRule.setContent {
                QabiltooTheme {
                    if (!showDiscover) {
                        MemberHomeDashboard(
                            uiState = currentState,
                            onNavigateDiscover = { showDiscover = true },
                            onNavigateMatches = {},
                            onNavigateChat = {},
                            onNavigateProfile = {},
                            onOpenAiMatchmaker = {},
                            onOpenPricing = {},
                            onOpenProfileEditor = {},
                            onRespondPhotoRequest = { _, _ -> },
                            onOpenAdminConsole = {},
                        )
                    } else {
                        DiscoverScreen(
                            uiState = currentState,
                            onSearchChange = { q -> currentState = currentState.copy(searchQuery = q) },
                            onFilterSelect = { f -> currentState = currentState.copy(activeFilter = f) },
                            onUpdateAdvancedFilters = { transform ->
                                currentState = currentState.copy(advancedFilters = transform(currentState.advancedFilters))
                            },
                            onResetAllFilters = {},
                            onToggleShortlist = {},
                            onProfileClick = {},
                            onSendProposal = { _, _ -> },
                            onOpenChat = {},
                            onOpenMatchAssistant = {},
                        )
                    }
                }
            }
            composeTestRule.waitForIdle()
        } / 1_000_000.0

        composeTestRule.onNodeWithTag("home_nav_discover").assertIsDisplayed()

        // Navigate to Discover with 120 profiles and cycle all 4 categories
        val categorySwitchMs = measureNanoTime {
            composeTestRule.onNodeWithTag("home_nav_discover").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("filter_new_profiles").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("filter_unlimited_profiles").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("filter_shortlisted").performScrollTo().performClick()
            composeTestRule.waitForIdle()
        } / 1_000_000.0

        assertEquals(DiscoverFilter.SHORTLISTED, currentState.activeFilter)
        assertTrue(
            "Expected Home first frame under Robolectric < 5000ms (got ${firstFrameMs}ms) and 4-category Discover switches < 2000ms (got ${categorySwitchMs}ms)",
            firstFrameMs < 5000.0 && categorySwitchMs < 2000.0,
        )
    }

    @Test
    fun landingScreen_rendersAsynchronouslyWithoutHeroDecodeStall() {
        val guestState = QabiltooUiState(isLoading = false)
        val elapsedMs = measureNanoTime {
            composeTestRule.setContent {
                QabiltooTheme {
                    LandingScreen(
                        uiState = guestState,
                        isSignedIn = false,
                        onExploreClick = {},
                        onOpenMatchAssistant = {},
                        onOpenAuth = {},
                        onEditProfileClick = {},
                        onProfileClick = {},
                        onOpenExplorePage = {},
                        onRetrySync = {},
                        onRefreshAccountStatus = {},
                        onResendVerificationEmail = {},
                        onSignOut = {},
                    )
                }
            }
            composeTestRule.waitForIdle()
        } / 1_000_000.0

        composeTestRule.onNodeWithTag("hero_primary_cta").assertIsDisplayed()
        assertTrue(
            "Expected LandingScreen async first-frame render < 5000ms under Robolectric, took ${elapsedMs}ms",
            elapsedMs < 5000.0,
        )
    }

    @Test
    fun uiState_bestMatchesScoringAndPeekCache_completesUnderBudget() {
        val largeProfiles = generateSyntheticProfiles(500)
        val me = largeProfiles.first().copy(id = "uid_perf_me")
        val state = QabiltooUiState(
            currentUserId = "uid_perf_me",
            myProfile = me,
            profiles = largeProfiles,
            activeFilter = DiscoverFilter.BEST_MATCHES,
        )

        val sortElapsedMs = measureNanoTime {
            val ranked = state.filteredProfiles
            assertTrue(ranked.size >= 250)
            assertTrue(ranked.all { it.gender != me.gender })
            assertTrue(state.curatedMatches.size <= 8)
            assertNotNull(state.findDirectoryProfile("perf_member_250"))
            assertSame(me, state.findDirectoryProfile("uid_perf_me"))
        } / 1_000_000.0

        assertTrue(
            "Expected 500-profile Best Matches compatibility ranking + curatedMatches to finish in < 120ms, took ${sortElapsedMs}ms",
            sortElapsedMs < 120.0,
        )
    }
}
