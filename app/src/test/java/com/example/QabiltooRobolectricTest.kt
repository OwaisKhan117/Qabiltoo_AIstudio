package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.qabiltoo.DiscoverFilter
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.MembershipPlan
import com.example.qabiltoo.PhotoRequestItem
import com.example.qabiltoo.PhotoRequestStatus
import com.example.qabiltoo.QabiltooSeedMembers
import com.example.qabiltoo.QabiltooUiState
import com.example.qabiltoo.ui.AdminOperationsScreen
import com.example.qabiltoo.ui.DiscoverScreen
import com.example.qabiltoo.ui.MatchesScreen
import com.example.qabiltoo.ui.MemberHomeDashboard
import com.example.qabiltoo.ui.ProfileDetailScreen
import com.example.qabiltoo.ui.ProposalSent3DCelebrationOverlay
import com.example.qabiltoo.ui.SendProposalDialog
import com.example.qabiltoo.ui.UnlimitedUpgradeDialog
import com.example.ui.theme.QabiltooTheme
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class QabiltooRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun sampleMyProfile(): MemberProfile =
        QabiltooSeedMembers.ALL_21_MEMBERS.first { it.id == "seed_m1" }.copy(
            id = "uid_me",
            fullName = "Zaid Siddiqui",
            displayName = "Zaid S.",
            fatherName = "Tariq Siddiqui",
            motherName = "Farida Siddiqui",
            brothersCount = 1,
            sistersCount = 2,
            fatherOccupation = "Business",
        )

    @Test
    fun memberHomeDashboard_showsFourNavOptionsAndHidesAdminAndCreateProfileForMembers() {
        var navigatedTo = ""
        val memberProfile = sampleMyProfile()
        val uiState = QabiltooUiState(
            currentUserId = "uid_me",
            currentUserEmail = "zaid@qabiltoo.in",
            isAdmin = false,
            myProfile = memberProfile,
            profiles = listOf(memberProfile),
        )

        composeTestRule.setContent {
            QabiltooTheme {
                MemberHomeDashboard(
                    uiState = uiState,
                    onNavigateDiscover = { navigatedTo = "discover" },
                    onNavigateMatches = { navigatedTo = "matches" },
                    onNavigateChat = { navigatedTo = "chat" },
                    onNavigateProfile = { navigatedTo = "profile" },
                    onOpenAiMatchmaker = { navigatedTo = "ai" },
                    onOpenPricing = {},
                    onOpenProfileEditor = {},
                    onRespondPhotoRequest = { _, _ -> },
                    onOpenAdminConsole = { navigatedTo = "admin" },
                )
            }
        }
        composeTestRule.waitForIdle()

        // All 4 core navigation tiles are displayed on a phone screen
        composeTestRule.onNodeWithTag("home_nav_discover").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_nav_matches").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_nav_chat").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_nav_profile").assertIsDisplayed()

        // "Create Profile" / Finish profile banner does NOT appear once profile exists
        composeTestRule.onNodeWithTag("home_finish_profile_button").assertDoesNotExist()

        // Strict Admin-only visibility: regular member does NOT see Admin button
        composeTestRule.onNodeWithTag("home_open_admin_button").assertDoesNotExist()

        // Clicking Discover tile triggers navigation
        composeTestRule.onNodeWithTag("home_nav_discover").performClick()
        composeTestRule.waitForIdle()
        assertEquals("discover", navigatedTo)

        // Priority AI Rishta button triggers AI Matchmaker (scroll past Today's Picks carousel)
        composeTestRule.onAllNodes(hasScrollAction()).onFirst()
            .performScrollToNode(hasTestTag("home_open_ai_matchmaker_button"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_open_ai_matchmaker_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("ai", navigatedTo)
    }

    @Test
    fun memberHomeDashboard_showsAdminShortcutOnlyForVerifiedAdmin() {
        var openedAdmin = false
        val adminState = QabiltooUiState(
            currentUserId = "uid_admin",
            currentUserEmail = "mohdowaiskhan15@gmail.com",
            isAdmin = true,
            myProfile = sampleMyProfile().copy(id = "uid_admin"),
        )

        composeTestRule.setContent {
            QabiltooTheme {
                MemberHomeDashboard(
                    uiState = adminState,
                    onNavigateDiscover = {},
                    onNavigateMatches = {},
                    onNavigateChat = {},
                    onNavigateProfile = {},
                    onOpenAiMatchmaker = {},
                    onOpenPricing = {},
                    onOpenProfileEditor = {},
                    onRespondPhotoRequest = { _, _ -> },
                    onOpenAdminConsole = { openedAdmin = true },
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodes(hasScrollAction()).onFirst()
            .performScrollToNode(hasTestTag("home_open_admin_button"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_open_admin_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(openedAdmin)
    }

    @Test
    fun discoverScreen_rendersFourCategoriesAndHandlesShortlistedEmptyState() {
        var currentState by mutableStateOf(
            QabiltooUiState(
                currentUserId = "uid_me",
                activeFilter = DiscoverFilter.BEST_MATCHES,
                shortlistedIds = emptySet(),
            ),
        )

        composeTestRule.setContent {
            QabiltooTheme {
                DiscoverScreen(
                    uiState = currentState,
                    onSearchChange = { q -> currentState = currentState.copy(searchQuery = q, rawSearchQuery = q) },
                    onFilterSelect = { f -> currentState = currentState.copy(activeFilter = f) },
                    onUpdateAdvancedFilters = { transform ->
                        currentState = currentState.copy(advancedFilters = transform(currentState.advancedFilters))
                    },
                    onResetAllFilters = {
                        currentState = currentState.copy(
                            activeFilter = DiscoverFilter.BEST_MATCHES,
                            searchQuery = "",
                            rawSearchQuery = "",
                        )
                    },
                    onToggleShortlist = { id ->
                        val next = if (id in currentState.shortlistedIds) currentState.shortlistedIds - id else currentState.shortlistedIds + id
                        currentState = currentState.copy(shortlistedIds = next)
                    },
                    onProfileClick = {},
                    onSendProposal = { _, _ -> },
                    onOpenChat = {},
                    onOpenMatchAssistant = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        // Nikah Forever search box + placeholder and all 4 categories exist
        composeTestRule.onNodeWithTag("nikah_forever_search_brand").assertIsDisplayed()
        composeTestRule.onNodeWithText("Search your Nikah Forever...").assertExists()
        composeTestRule.onNodeWithTag("filter_best_matches").assertExists()
        composeTestRule.onNodeWithTag("filter_new_profiles").assertExists()
        composeTestRule.onNodeWithTag("filter_unlimited_profiles").assertExists()
        composeTestRule.onNodeWithTag("filter_shortlisted").assertExists()

        // Full-screen VerticalPager is shown for Best Matches and Request Photo is NOT overlaid on Discover photos
        composeTestRule.onNodeWithTag("discover_fullscreen_pager").assertIsDisplayed()
        composeTestRule.onNodeWithText("Request Photo", substring = true).assertDoesNotExist()
        composeTestRule.onAllNodesWithText("Photo privacy-protected").onFirst().assertIsDisplayed()

        // Open Search Profiles modal sheet -> screenshot-aligned Height & Mother Tongue filters appear
        composeTestRule.onNodeWithTag("discover_open_filters_sheet").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("search_profiles_title").assertIsDisplayed()
        composeTestRule.onNodeWithTag("filter_row_mother_tongue").assertExists()
        composeTestRule.onNodeWithTag("apply_search_profiles_button").performClick()
        composeTestRule.waitForIdle()

        // Unmatched Nikah Forever query shows friendly empty state
        composeTestRule.onNodeWithTag("discover_search_input").performTextInput("zzzznomatch999")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("No matches yet. Try widening your search.").assertIsDisplayed()

        // Clear search and switch to Shortlisted Profiles when empty -> clean empty state without crash
        composeTestRule.onNodeWithTag("discover_clear_search").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("filter_shortlisted").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("No shortlisted profiles yet").assertIsDisplayed()
    }

    @Test
    fun adminOperationsScreen_blocksRegularMemberAndShowsOverviewCrmAndUnlimitedLeads() {
        val nonAdminState = QabiltooUiState(
            currentUserId = "uid_regular",
            currentUserEmail = "member@qabiltoo.in",
            isAdmin = false,
        )

        var demoMode by mutableStateOf(false)
        var lastManagedProfileId = ""

        composeTestRule.setContent {
            QabiltooTheme {
                AdminOperationsScreen(
                    uiState = nonAdminState,
                    isDemoAdminMode = demoMode,
                    onSubmitVerification = { _, _, _ -> },
                    onReviewVerification = { _, _ -> },
                    onResolveReport = { _, _ -> },
                    onPublishStory = { _, _, _, _, _, _, _ -> },
                    onUpdateLeadFollowUp = { _, _, _ -> },
                    onManageMemberAccount = { pid, _, _, _ -> lastManagedProfileId = pid },
                    onImport21Members = {},
                    onRefreshAdminStatus = {},
                    onOpenProfileEditor = {},
                    onOpenProfile = {},
                    onOpenExplorePage = {},
                    onBack = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        // Regular member sees strict restriction screen and NO operations overview or CRM
        composeTestRule.onNodeWithText("Admin Access Only").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_operations_overview_tab").assertDoesNotExist()

        // Switch to Demo Admin mode -> lands on Qabiltoo Operations Overview with 8 KPIs & charts
        demoMode = true
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Qabiltoo Operations").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_operations_overview_tab").assertIsDisplayed()
        composeTestRule.onNodeWithTag("kpi_pending_verifications").assertExists()
        composeTestRule.onNodeWithTag("kpi_total_profiles").assertExists()

        // Scroll to charts & quick actions in Overview
        composeTestRule.onNodeWithTag("overview_signups_chart_card")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("overview_verified_share_card")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("overview_gender_balance_card")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("overview_quick_actions_card")
            .performScrollTo()
            .assertIsDisplayed()

        // Switch to CRM tab -> displays complete member CRM records and allows managing a member
        composeTestRule.onNodeWithTag("admin_tab_crm").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("admin_crm_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_crm_search_input").performTextInput("Ayesha")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("admin_manage_crm_seed_f1").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("crm_new_log_input").performScrollTo().performTextInput("Spoke with Wali; confirmed Nikah plan.")
        composeTestRule.onNodeWithTag("save_member_crm_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals("seed_f1", lastManagedProfileId)
        composeTestRule.onNodeWithText("Spoke with Wali; confirmed Nikah plan.", substring = true).assertExists()

        // Switch to Unlimited Leads tab -> all 3 Unlimited Lead categories are visible & interactive
        composeTestRule.onNodeWithTag("admin_tab_unlimited_leads").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("admin_leads_cat_visitor").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_leads_cat_interested").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_leads_cat_purchased").assertIsDisplayed()

        // Default Visitors category displays demo visitor Aarish Khan
        composeTestRule.onNodeWithText("Aarish Khan", substring = true).assertExists()

        // Switch to 2. Interested -> shows interested lead Ayesha Siddiqui
        composeTestRule.onNodeWithTag("admin_leads_cat_interested").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Ayesha Siddiqui", substring = true).assertExists()

        // Switch to 3. Purchased -> shows purchased lead Danish Siddiqui
        composeTestRule.onNodeWithTag("admin_leads_cat_purchased").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Danish Siddiqui", substring = true).assertExists()

        // Search filters leads accurately
        composeTestRule.onNodeWithTag("admin_leads_search_input").performTextInput("Hamza")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Hamza Ansari", substring = true).assertExists()
    }

    @Test
    fun unlimitedUpgradeDialog_tracksInterestClickAndActivatesSelectedPlan() {
        var trackedPlan: MembershipPlan? = null
        var purchasedPlan: MembershipPlan? = null

        composeTestRule.setContent {
            QabiltooTheme {
                UnlimitedUpgradeDialog(
                    memberDisplayName = "Ayesha S.",
                    onDismiss = {},
                    onTrackPlanInterest = { trackedPlan = it },
                    onPurchasePlan = { purchasedPlan = it },
                    onViewAllPlans = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Upgrade to View Contact Details").assertIsDisplayed()
        composeTestRule.onNodeWithTag("upgrade_popup_plan_gold-3m").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertNotNull(trackedPlan)
        assertEquals("gold-3m", trackedPlan?.id)

        composeTestRule.onNodeWithTag("confirm_upgrade_plan_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertNotNull(purchasedPlan)
        assertEquals("gold-3m", purchasedPlan?.id)
    }

    @Test
    fun matchesScreen_displaysLocalAndCloudPhotoRequestsAndRespondsToActions() {
        var respondedId = ""
        var respondedAccept: Boolean? = null

        val incomingReq = PhotoRequestItem(
            id = "req_incoming_1",
            requesterUid = "seed_f1",
            requesterName = "Ayesha S.",
            targetUid = "uid_me",
            targetName = "Zaid S.",
            incoming = true,
            status = PhotoRequestStatus.PENDING,
            createdAt = "Just now",
        )
        val localOutgoingReq = PhotoRequestItem(
            id = "local_photo_seed_f2",
            requesterUid = "uid_me",
            requesterName = "Zaid S.",
            targetUid = "seed_f2",
            targetName = "Zoya F.",
            incoming = false,
            status = PhotoRequestStatus.PENDING,
            createdAt = "Just now",
        )

        val uiState = QabiltooUiState(
            currentUserId = "uid_me",
            photoRequests = listOf(incomingReq),
            localPhotoRequests = listOf(localOutgoingReq),
        )

        composeTestRule.setContent {
            QabiltooTheme {
                MatchesScreen(
                    uiState = uiState,
                    onAcceptProposal = {},
                    onDeclineProposal = {},
                    onRespondPhotoRequest = { id, accept ->
                        respondedId = id
                        respondedAccept = accept
                    },
                    onProfileClick = {},
                    onOpenChat = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("matches_tab_photo_requests").performClick()
        composeTestRule.waitForIdle()

        // Both cloud incoming AND local outgoing seed photo requests appear (regression test for Bug 3)
        composeTestRule.onNodeWithText("Ayesha S.", substring = true).assertExists()
        composeTestRule.onNodeWithText("Zoya F.", substring = true).assertExists()

        // Accepting incoming photo request invokes callback cleanly
        composeTestRule.onNodeWithTag("accept_photo_req_incoming_1").performClick()
        composeTestRule.waitForIdle()
        assertEquals("req_incoming_1", respondedId)
        assertTrue(respondedAccept == true)
    }

    @Test
    fun profileDetailScreen_triggersViewContactRestrictionAndDisplaysFamilyDetails() {
        var viewContactTapped = false
        var photoRequestTapped = false
        val profile = sampleMyProfile().copy(id = "seed_f1", displayName = "Ayesha S.")

        composeTestRule.setContent {
            QabiltooTheme {
                ProfileDetailScreen(
                    profile = profile,
                    isOwnProfile = false,
                    isUnlimitedViewer = false,
                    photoUnlocked = false,
                    outgoingPhotoRequest = null,
                    shortlisted = false,
                    contactUnlocked = false,
                    activeProposal = null,
                    onBack = {},
                    onEditOwnProfile = {},
                    onToggleShortlist = {},
                    onRequestPhoto = { photoRequestTapped = true },
                    onViewContactClick = { viewContactTapped = true },
                    onSendProposal = {},
                    onAcceptProposal = {},
                    onDeclineProposal = {},
                    onOpenChat = {},
                    onReportMember = { _, _ -> },
                )
            }
        }
        composeTestRule.waitForIdle()

        // Request Photo remains available on the member's full profile screen
        composeTestRule.onNodeWithTag("detail_request_photo_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertTrue(photoRequestTapped)

        // Scroll to Family Details card and verify structured family info renders
        composeTestRule.onAllNodes(hasScrollAction()).onFirst()
            .performScrollToNode(hasText("Family Details & Wali Guardian", substring = true))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Father's Name: Tariq Siddiqui", substring = true).assertExists()
        composeTestRule.onNodeWithText("Mother's Name: Farida Siddiqui", substring = true).assertExists()
        composeTestRule.onNodeWithText("Father's Occupation: Business", substring = true).assertExists()

        // Scroll to View Contact button as a Free viewer -> triggers Unlimited upgrade callback
        composeTestRule.onAllNodes(hasScrollAction()).onFirst()
            .performScrollToNode(hasTestTag("detail_unlock_contact_button"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("detail_unlock_contact_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(viewContactTapped)
    }

    @Test
    fun memberHomeDashboard_rendersInteractive3DShowcaseCardAndTriggersExplore() {
        var explored = false
        val uiState = QabiltooUiState(
            currentUserId = "uid_me",
            currentUserEmail = "zaid@qabiltoo.in",
            myProfile = sampleMyProfile(),
        )

        composeTestRule.setContent {
            QabiltooTheme {
                MemberHomeDashboard(
                    uiState = uiState,
                    onNavigateDiscover = { explored = true },
                    onNavigateMatches = {},
                    onNavigateChat = {},
                    onNavigateProfile = {},
                    onOpenAiMatchmaker = {},
                    onOpenPricing = {},
                    onOpenProfileEditor = {},
                    onRespondPhotoRequest = { _, _ -> },
                    onOpenAdminConsole = {},
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_3d_showcase_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("3D SUNNAH NIKAH", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_3d_showcase_card").performClick()
        composeTestRule.waitForIdle()
        assertTrue(explored)
    }

    @Test
    fun proposal3DEmblemAndCelebrationOverlay_renderAndDismissCleanly() {
        val targetMember = QabiltooSeedMembers.ALL_21_MEMBERS.first { it.id == "seed_f1" }
        var showCelebration by mutableStateOf(false)
        var dismissedCelebration by mutableStateOf(false)

        composeTestRule.setContent {
            QabiltooTheme {
                if (!showCelebration) {
                    com.example.qabiltoo.ui.Proposal3DEmblemHeader(
                        memberDisplayName = targetMember.displayName,
                    )
                } else if (!dismissedCelebration) {
                    ProposalSent3DCelebrationOverlay(
                        memberDisplayName = targetMember.displayName,
                        onDismiss = { dismissedCelebration = true },
                        autoDismissMillis = 0L,
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // 3D wax-seal emblem header renders cleanly
        composeTestRule.onNodeWithTag("proposal_3d_emblem_header").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sealed With Respect & Adab").assertIsDisplayed()

        // Transition to full-screen 3D celebration overlay
        showCelebration = true
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("proposal_sent_3d_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bismillah! Proposal Sent").assertIsDisplayed()
        composeTestRule.onNodeWithText(targetMember.displayName, substring = true).assertExists()
        composeTestRule.onNodeWithTag("proposal_3d_celebration_dismiss").performClick()
        composeTestRule.waitForIdle()

        assertTrue(dismissedCelebration)
    }

    @Test
    fun sendProposalCard_shows3DEmblemAndConfirmsNoteAndTriggersCelebration() {
        val targetMember = QabiltooSeedMembers.ALL_21_MEMBERS.first { it.id == "seed_f1" }
        var sentNote by mutableStateOf<String?>(null)
        var dismissedCelebration by mutableStateOf(false)

        composeTestRule.setContent {
            QabiltooTheme {
                if (sentNote == null) {
                    com.example.qabiltoo.ui.SendProposalCardContent(
                        member = targetMember,
                        onDismiss = {},
                        onConfirm = { note -> sentNote = note },
                    )
                } else if (!dismissedCelebration) {
                    ProposalSent3DCelebrationOverlay(
                        memberDisplayName = targetMember.displayName,
                        onDismiss = { dismissedCelebration = true },
                        autoDismissMillis = 0L,
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("proposal_3d_emblem_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_send_proposal_button").performClick()
        composeTestRule.waitForIdle()

        assertNotNull(sentNote)
        composeTestRule.onNodeWithTag("proposal_sent_3d_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bismillah! Proposal Sent").assertIsDisplayed()
        composeTestRule.onNodeWithTag("proposal_3d_celebration_dismiss").performClick()
        composeTestRule.waitForIdle()

        assertTrue(dismissedCelebration)
    }

    @Test
    fun authScreen_showsTwoTabGmailAndMobileOtpAndForgotPasswordDialog() {
        val appContext = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        if (com.google.firebase.FirebaseApp.getApps(appContext).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(appContext)
        }
        var demoAdminTapped = false
        composeTestRule.setContent {
            QabiltooTheme {
                com.example.qabiltoo.ui.AuthScreen(
                    initialSignUpMode = false,
                    onOpenDemoAdmin = { demoAdminTapped = true },
                )
            }
        }
        composeTestRule.waitForIdle()

        // Two-tab switcher ("Gmail" and "Mobile Number") + Google Sign-In
        composeTestRule.onNodeWithTag("auth_tab_gmail").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_tab_mobile_otp").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_google_signin_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_create_profile_cta").performScrollTo().assertIsDisplayed()

        // Switch to Mobile Number tab -> shows +91 / international input & Send OTP button
        composeTestRule.onNodeWithTag("auth_tab_mobile_otp").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_mobile_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("auth_send_otp_button").performScrollTo().assertIsDisplayed()

        // Forgot password dialog opens cleanly
        composeTestRule.onNodeWithTag("auth_forgot_password_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_forgot_password_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").performClick()
        composeTestRule.waitForIdle()

        // Demo Admin button remains functional
        composeTestRule.onNodeWithTag("auth_demo_admin_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(demoAdminTapped)
    }

    @Test
    fun registerWizardStep2_showsGoogleConnectPhoneAnd16CharPasswordGenerator() {
        val appContext = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        if (com.google.firebase.FirebaseApp.getApps(appContext).isEmpty()) {
            com.google.firebase.FirebaseApp.initializeApp(appContext)
        }
        composeTestRule.setContent {
            QabiltooTheme {
                com.example.qabiltoo.ui.AuthScreen(
                    initialSignUpMode = true,
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("wizard_next_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("wizard_phone_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("wizard_google_connect_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("wizard_password_strength_meter").performScrollTo().assertIsDisplayed()

        // Generate 16-char password -> Copy button & Regenerate label appear
        composeTestRule.onNodeWithTag("wizard_generate_password_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("wizard_copy_password_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Regenerate", substring = true).assertExists()
    }

    @Test
    fun wordmark_profileHeaderBadges_andDedicatedNamazSection_renderProperly() {
        val familyMember = QabiltooSeedMembers.ALL_21_MEMBERS.first { it.id == "seed_f6" }
            .copy(createdBy = com.example.qabiltoo.ProfileCreatedBy.PARENT, onBehalfOf = "family")

        composeTestRule.setContent {
            QabiltooTheme {
                Column(modifier = Modifier.fillMaxSize()) {
                    com.example.qabiltoo.ui.QabiltooBrandWordmark(fontSize = 18.sp)
                    com.example.qabiltoo.ui.QabiltooBrandWordmark(fontSize = 24.sp)
                    com.example.qabiltoo.ui.QabiltooBrandWordmark(fontSize = 32.sp)
                    com.example.qabiltoo.ui.QabiltooBrandWordmark(fontSize = 48.sp)
                    ProfileDetailScreen(
                        profile = familyMember,
                        isOwnProfile = false,
                        isUnlimitedViewer = false,
                        photoUnlocked = false,
                        outgoingPhotoRequest = null,
                        shortlisted = false,
                        contactUnlocked = false,
                        activeProposal = null,
                        onBack = {},
                        onEditOwnProfile = {},
                        onToggleShortlist = {},
                        onRequestPhoto = {},
                        onViewContactClick = {},
                        onSendProposal = {},
                        onAcceptProposal = {},
                        onDeclineProposal = {},
                        onOpenChat = {},
                        onReportMember = { _, _ -> },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        // Wordmark never renders truncated "Qabilt"; shows full "Qabiltoo" across all heights
        assertTrue(composeTestRule.onAllNodesWithText("Qabiltoo").fetchSemanticsNodes().size >= 4)
        composeTestRule.onNodeWithText("Qabilt").assertDoesNotExist()

        // Managed by Family badge in ProfileDetail header
        composeTestRule.onNodeWithTag("profile_management_badge_parent").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Managed by Family").assertExists()

        // Dedicated Namaz Commitment section inside Deen details
        composeTestRule.onAllNodes(hasScrollAction()).onFirst()
            .performScrollToNode(hasTestTag("profile_detail_namaz_section"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_detail_namaz_section").assertIsDisplayed()
        composeTestRule.onNodeWithText("Namaz Commitment: Occasionally").assertExists()
    }
}

