package com.example.qabiltoo.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.qabiltoo.ExplorePage
import com.example.qabiltoo.ProposalStatus
import com.example.qabiltoo.QabiltooTab
import com.example.qabiltoo.QabiltooUiState
import com.example.qabiltoo.QabiltooViewModel
import com.example.qabiltoo.VerificationDecision
import com.example.qabiltoo.ai.MatchAssistantViewModel
import com.example.qabiltoo.data.QabiltooFirestoreRepository
import com.example.qabiltoo.data.authStateFlow
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private data class NavDestination(
    val tab: QabiltooTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

@Composable
fun QabiltooApp(
    auth: FirebaseAuth = Firebase.auth,
) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var isCompletingSignUp by remember { mutableStateOf(false) }
    var guestAuthPromptSignUp by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val user = currentUser

    if (user == null || isCompletingSignUp) {
        if (guestAuthPromptSignUp != null || isCompletingSignUp) {
            AuthScreen(
                initialSignUpMode = guestAuthPromptSignUp ?: true,
                onBack = if (isCompletingSignUp) null else {
                    { guestAuthPromptSignUp = null }
                },
                onSignUpInProgressChange = { inProgress -> isCompletingSignUp = inProgress },
            )
        } else {
            // Guest Public Browsing (zero Firestore reads/listeners while unauthenticated)
            GuestQabiltooShell(
                onRequestAuth = { signUpMode -> guestAuthPromptSignUp = signUpMode },
            )
        }
    } else {
        LaunchedEffect(user.uid) {
            guestAuthPromptSignUp = null
        }
        // Key composition and ViewModel by uid so sign-out or account switches tear down listeners cleanly
        key(user.uid) {
            val viewModel: QabiltooViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        QabiltooViewModel(
                            repository = QabiltooFirestoreRepository(db, auth),
                            currentUserId = user.uid,
                            currentUserEmail = user.email.orEmpty(),
                            initialEmailVerified = user.isEmailVerified,
                            credentialManager = CredentialManager.create(app),
                        )
                    }
                },
            )
            val assistantViewModel: MatchAssistantViewModel = viewModel(
                key = "match_assistant_${user.uid}",
            )
            AuthenticatedQabiltooShell(
                viewModel = viewModel,
                assistantViewModel = assistantViewModel,
            )
        }
    }
}

@Composable
private fun GuestQabiltooShell(
    onRequestAuth: (signUpMode: Boolean) -> Unit,
) {
    var activeExplorePage by rememberSaveable { mutableStateOf<ExplorePage?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val guestState = remember { QabiltooUiState(isLoading = false) }

    val destinations = remember {
        listOf(
            NavDestination(QabiltooTab.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavDestination(QabiltooTab.DISCOVER, R.string.nav_discover, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
            NavDestination(QabiltooTab.MATCHES, R.string.nav_matches, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_matches"),
            NavDestination(QabiltooTab.CHAT, R.string.nav_chat, Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chat"),
            NavDestination(QabiltooTab.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (activeExplorePage == null) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    destinations.forEach { dest ->
                        val selected = dest.tab == QabiltooTab.HOME
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (dest.tab == QabiltooTab.HOME) {
                                    activeExplorePage = null
                                } else {
                                    onRequestAuth(false)
                                }
                            },
                            modifier = Modifier.testTag(dest.testTag),
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes),
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(dest.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val contentModifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)

            when (val page = activeExplorePage) {
                ExplorePage.APPROACH -> ApproachScreen(
                    onBack = { activeExplorePage = null },
                    onBeginJourney = { onRequestAuth(true) },
                    onOpenTrust = { activeExplorePage = ExplorePage.TRUST },
                    modifier = contentModifier,
                )

                ExplorePage.TRUST -> TrustSafetyScreen(
                    onBack = { activeExplorePage = null },
                    onRequestVerification = { onRequestAuth(true) },
                    modifier = contentModifier,
                )

                ExplorePage.STORIES -> StoriesScreen(
                    stories = guestState.allStories,
                    onBack = { activeExplorePage = null },
                    onBeginJourney = { onRequestAuth(true) },
                    modifier = contentModifier,
                )

                ExplorePage.PRICING -> PricingScreen(
                    selectedPlanName = null,
                    isSignedIn = false,
                    onBack = { activeExplorePage = null },
                    onSelectPlan = { onRequestAuth(true) },
                    onRequireAuth = { onRequestAuth(true) },
                    modifier = contentModifier,
                )

                ExplorePage.ABOUT, ExplorePage.FAQ, ExplorePage.CONTACT -> InfoHubScreen(
                    initialPage = page,
                    onBack = { activeExplorePage = null },
                    onSwitchPage = { activeExplorePage = it },
                    onBeginJourney = { onRequestAuth(true) },
                    onSupportSubmitted = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                    modifier = contentModifier,
                )

                null -> LandingScreen(
                    uiState = guestState,
                    isSignedIn = false,
                    onExploreClick = { onRequestAuth(false) },
                    onOpenMatchAssistant = { onRequestAuth(false) },
                    onOpenAuth = onRequestAuth,
                    onEditProfileClick = { onRequestAuth(true) },
                    onProfileClick = { onRequestAuth(false) },
                    onOpenExplorePage = { activeExplorePage = it },
                    onRetrySync = {},
                    onRefreshAccountStatus = {},
                    onResendVerificationEmail = {},
                    onSignOut = {},
                    modifier = contentModifier,
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedQabiltooShell(
    viewModel: QabiltooViewModel,
    assistantViewModel: MatchAssistantViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val assistantState by assistantViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBanner) {
        val message = uiState.statusBanner
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearStatusBanner()
        }
    }

    val pendingIncomingCount = uiState.allProposals.count {
        it.incoming && it.status == ProposalStatus.PENDING
    }
    val pendingQueueCount = uiState.verificationQueue.count {
        it.decision == VerificationDecision.PENDING
    }

    val destinations = remember {
        listOf(
            NavDestination(QabiltooTab.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavDestination(QabiltooTab.DISCOVER, R.string.nav_discover, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
            NavDestination(QabiltooTab.MATCHES, R.string.nav_matches, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_matches"),
            NavDestination(QabiltooTab.CHAT, R.string.nav_chat, Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chat"),
            NavDestination(QabiltooTab.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
        )
    }

    val showBottomBar = uiState.selectedProfile == null &&
        !uiState.showProfileEditor &&
        !uiState.showAdminConsole &&
        !uiState.showMatchAssistant &&
        uiState.activeExplorePage == null

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    destinations.forEach { dest ->
                        val selected = uiState.selectedTab == dest.tab
                        val badgeCount = when (dest.tab) {
                            QabiltooTab.MATCHES -> pendingIncomingCount
                            QabiltooTab.PROFILE -> if (uiState.isAdmin) pendingQueueCount else 0
                            else -> 0
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(dest.tab) },
                            modifier = Modifier.testTag(dest.testTag),
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (badgeCount > 0) {
                                            Badge { Text(badgeCount.toString()) }
                                        }
                                    },
                                ) {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes),
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = stringResource(dest.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val contentModifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)

            val selectedProfile = uiState.selectedProfile
            val activeExplore = uiState.activeExplorePage

            when {
                uiState.showProfileEditor -> {
                    ProfileEditorOverlay(
                        uiState = uiState,
                        onClose = viewModel::closeProfileEditor,
                        onSave = viewModel::saveMyProfile,
                        onDeleteAccount = viewModel::deleteAccount,
                        modifier = contentModifier,
                    )
                }

                uiState.showAdminConsole -> {
                    AdminOperationsScreen(
                        uiState = uiState,
                        onSubmitVerification = viewModel::submitVerificationRequest,
                        onReviewVerification = viewModel::reviewVerification,
                        onResolveReport = viewModel::resolveReport,
                        onPublishStory = viewModel::publishSuccessStory,
                        onImport21Members = viewModel::importAll21MembersToFirestore,
                        onRefreshAdminStatus = viewModel::refreshAccountStatus,
                        onOpenProfileEditor = viewModel::openProfileEditor,
                        onOpenProfile = viewModel::openProfile,
                        onOpenExplorePage = viewModel::openExplorePage,
                        onBack = viewModel::closeAdminConsole,
                        modifier = contentModifier,
                    )
                }

                activeExplore != null -> {
                    when (activeExplore) {
                        ExplorePage.APPROACH -> ApproachScreen(
                            onBack = viewModel::closeExplorePage,
                            onBeginJourney = { viewModel.selectTab(QabiltooTab.DISCOVER) },
                            onOpenTrust = { viewModel.openExplorePage(ExplorePage.TRUST) },
                            modifier = contentModifier,
                        )

                        ExplorePage.TRUST -> TrustSafetyScreen(
                            onBack = viewModel::closeExplorePage,
                            onRequestVerification = { viewModel.selectTab(QabiltooTab.PROFILE) },
                            modifier = contentModifier,
                        )

                        ExplorePage.STORIES -> StoriesScreen(
                            stories = uiState.allStories,
                            onBack = viewModel::closeExplorePage,
                            onBeginJourney = { viewModel.selectTab(QabiltooTab.DISCOVER) },
                            modifier = contentModifier,
                        )

                        ExplorePage.PRICING -> PricingScreen(
                            selectedPlanName = uiState.myPrivateContact?.selectedPlan,
                            isSignedIn = true,
                            onBack = viewModel::closeExplorePage,
                            onSelectPlan = viewModel::selectMembershipPlan,
                            onRequireAuth = {},
                            modifier = contentModifier,
                        )

                        ExplorePage.ABOUT, ExplorePage.FAQ, ExplorePage.CONTACT -> InfoHubScreen(
                            initialPage = activeExplore,
                            onBack = viewModel::closeExplorePage,
                            onSwitchPage = viewModel::openExplorePage,
                            onBeginJourney = { viewModel.selectTab(QabiltooTab.DISCOVER) },
                            onSupportSubmitted = viewModel::showStatusMessage,
                            modifier = contentModifier,
                        )
                    }
                }

                selectedProfile != null -> {
                    ProfileDetailScreen(
                        profile = selectedProfile,
                        isOwnProfile = selectedProfile.id == uiState.currentUserId,
                        photoUnlocked = uiState.isPhotoUnlocked(selectedProfile.id),
                        shortlisted = selectedProfile.id in uiState.shortlistedIds,
                        contactUnlocked = selectedProfile.id in uiState.unlockedContactIds,
                        activeProposal = uiState.proposalFor(selectedProfile.id),
                        onBack = viewModel::closeProfile,
                        onEditOwnProfile = {
                            viewModel.closeProfile()
                            viewModel.openProfileEditor()
                        },
                        onToggleShortlist = { viewModel.toggleShortlist(selectedProfile.id) },
                        onUnlockContact = { viewModel.unlockMemberContact(selectedProfile.id) },
                        onOpenPricing = { viewModel.openExplorePage(ExplorePage.PRICING) },
                        onSendProposal = { note -> viewModel.sendProposal(selectedProfile.id, note) },
                        onAcceptProposal = viewModel::acceptProposal,
                        onDeclineProposal = viewModel::declineProposal,
                        onOpenChat = { viewModel.selectChatThread(selectedProfile.id) },
                        onReportMember = { reason, details ->
                            viewModel.submitReport(
                                reportedProfileId = selectedProfile.id,
                                reportedMemberName = selectedProfile.displayName,
                                reason = reason,
                                details = details,
                            )
                        },
                        modifier = contentModifier,
                    )
                }

                uiState.showMatchAssistant -> {
                    MatchAssistantScreen(
                        appState = uiState,
                        assistantState = assistantState,
                        onDraftChange = assistantViewModel::updateDraftInput,
                        onSendKeywords = { query ->
                            assistantViewModel.sendKeywords(
                                rawQuery = query,
                                myProfile = uiState.myProfile,
                                directoryProfiles = uiState.discoverProfiles,
                            )
                        },
                        onRetry = {
                            assistantViewModel.retryLastQuery(
                                myProfile = uiState.myProfile,
                                directoryProfiles = uiState.discoverProfiles,
                            )
                        },
                        onResetConversation = assistantViewModel::resetConversation,
                        onOpenProfile = viewModel::openProfile,
                        onToggleShortlist = viewModel::toggleShortlist,
                        onApplyFiltersToDiscover = viewModel::applyAiSuggestedFilters,
                        onBack = viewModel::closeMatchAssistant,
                        modifier = contentModifier,
                    )
                }

                else -> {
                    when (uiState.selectedTab) {
                        QabiltooTab.HOME -> LandingScreen(
                            uiState = uiState,
                            isSignedIn = true,
                            onExploreClick = { viewModel.selectTab(QabiltooTab.DISCOVER) },
                            onOpenMatchAssistant = viewModel::openMatchAssistant,
                            onOpenAuth = {},
                            onEditProfileClick = viewModel::openProfileEditor,
                            onProfileClick = viewModel::openProfile,
                            onOpenExplorePage = viewModel::openExplorePage,
                            onRetrySync = viewModel::retrySync,
                            onRefreshAccountStatus = viewModel::refreshAccountStatus,
                            onResendVerificationEmail = viewModel::resendEmailVerification,
                            onSignOut = viewModel::signOut,
                            modifier = contentModifier,
                        )

                        QabiltooTab.DISCOVER -> DiscoverScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSearchQuery,
                            onFilterSelect = viewModel::selectFilter,
                            onUpdateAdvancedFilters = viewModel::updateAdvancedFilters,
                            onResetAllFilters = viewModel::resetAllFilters,
                            onToggleShortlist = viewModel::toggleShortlist,
                            onProfileClick = viewModel::openProfile,
                            onSendProposal = { profileId, note -> viewModel.sendProposal(profileId, note) },
                            onOpenChat = viewModel::selectChatThread,
                            onOpenMatchAssistant = viewModel::openMatchAssistant,
                            modifier = contentModifier,
                        )

                        QabiltooTab.MATCHES -> MatchesScreen(
                            uiState = uiState,
                            onAcceptProposal = viewModel::acceptProposal,
                            onDeclineProposal = viewModel::declineProposal,
                            onProfileClick = viewModel::openProfile,
                            onOpenChat = viewModel::selectChatThread,
                            modifier = contentModifier,
                        )

                        QabiltooTab.CHAT -> HalalChatScreen(
                            uiState = uiState,
                            onSelectThread = viewModel::selectChatThread,
                            onToggleWaliChaperone = viewModel::toggleWaliChaperone,
                            onSendMessage = viewModel::sendChatMessage,
                            onGoToMatches = { viewModel.selectTab(QabiltooTab.MATCHES) },
                            modifier = contentModifier,
                        )

                        QabiltooTab.PROFILE -> MemberProfileTabScreen(
                            uiState = uiState,
                            onEditProfile = viewModel::openProfileEditor,
                            onPreviewPublicProfile = viewModel::openProfile,
                            onSubmitVerification = viewModel::submitVerificationRequest,
                            onOpenExplorePage = viewModel::openExplorePage,
                            onOpenAdminConsole = viewModel::openAdminConsole,
                            onRefreshAccountStatus = viewModel::refreshAccountStatus,
                            onResendVerificationEmail = viewModel::resendEmailVerification,
                            onSignOut = viewModel::signOut,
                            modifier = contentModifier,
                        )
                    }
                }
            }
        }
    }
}
