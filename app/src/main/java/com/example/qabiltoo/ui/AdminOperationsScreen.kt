package com.example.qabiltoo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.qabiltoo.CrmPipelineStage
import com.example.qabiltoo.ExplorePage
import com.example.qabiltoo.LeadFollowUpStatus
import com.example.qabiltoo.MemberAccountStatus
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.ModerationReportItem
import com.example.qabiltoo.QabiltooSeedMembers
import com.example.qabiltoo.QabiltooUiState
import com.example.qabiltoo.ReportStatus
import com.example.qabiltoo.UnlimitedLeadStage
import com.example.qabiltoo.VerificationDecision
import com.example.qabiltoo.VerificationQueueItem
import com.example.qabiltoo.VerificationTier
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOperationsScreen(
    uiState: QabiltooUiState,
    isDemoAdminMode: Boolean = false,
    onSubmitVerification: (String, String, VerificationTier) -> Unit,
    onReviewVerification: (String, Boolean) -> Unit,
    onResolveReport: (String, ReportStatus) -> Unit,
    onPublishStory: (String, String, String, String, String, String, String) -> Unit,
    onUpdateLeadFollowUp: (String, LeadFollowUpStatus, String) -> Unit = { _, _, _ -> },
    onManageMemberAccount: (profileId: String, tier: VerificationTier, membershipTier: String, active: Boolean) -> Unit = { _, _, _, _ -> },
    onImport21Members: () -> Unit,
    onRefreshAdminStatus: () -> Unit,
    onOpenProfileEditor: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenExplorePage: (ExplorePage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val hasAdminAccess = uiState.isAdmin || isDemoAdminMode

    // Strict admin-only isolation: regular members never see admin tabs or CRM/Unlimited leads
    if (!hasAdminAccess) {
        Column(modifier = modifier.fillMaxSize()) {
            ExplorePageTopBar(
                title = "Restricted Area",
                onBack = onBack,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Admin Access Required",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                )
                Text(
                    text = "Admin Access Only",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "The Qabiltoo Operations Console, Member CRM, and Unlimited Membership Tracking are strictly restricted to verified administrators.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_restricted_back_button"),
                ) {
                    Text("Return to App")
                }
            }
        }
        return
    }

    var selectedAdminTab by rememberSaveable { mutableIntStateOf(0) }
    var refreshEpoch by rememberSaveable { mutableIntStateOf(0) }

    // Unlimited Leads state
    var selectedLeadCategory by rememberSaveable { mutableStateOf(UnlimitedLeadStage.VISITOR) }
    var leadSearchQuery by rememberSaveable { mutableStateOf("") }
    var demoLeads by remember { mutableStateOf(DEMO_ADMIN_LEADS) }

    // Demo interactive state for Verifications, Reports & Member Overrides
    var demoVerifications by remember { mutableStateOf(DemoAdminSeedData.DEMO_VERIFICATION_QUEUE) }
    var demoReports by remember { mutableStateOf(DemoAdminSeedData.DEMO_MODERATION_REPORTS) }
    var memberOverrides by remember { mutableStateOf<Map<String, MemberProfile>>(emptyMap()) }
    var managedDirectoryMember by remember { mutableStateOf<MemberProfile?>(null) }

    val baseDirectoryMembers = uiState.allDirectoryProfiles
    val allMembers = remember(baseDirectoryMembers, memberOverrides) {
        if (memberOverrides.isEmpty()) {
            baseDirectoryMembers
        } else {
            baseDirectoryMembers.map { memberOverrides[it.id] ?: it }
        }
    }

    // Complete CRM Records keyed by member.id — preserve admin edits across Firestore sync refreshes
    var crmRecords by remember {
        mutableStateOf(DemoAdminSeedData.buildInitialCrmMap(allMembers))
    }
    LaunchedEffect(baseDirectoryMembers) {
        val missing = baseDirectoryMembers.filter { it.id !in crmRecords }
        if (missing.isNotEmpty()) {
            crmRecords = crmRecords + DemoAdminSeedData.buildInitialCrmMap(missing)
        }
    }
    var crmSearchQuery by rememberSaveable { mutableStateOf("") }
    var crmFilter by rememberSaveable { mutableStateOf(CrmQuickFilter.ALL) }
    var memberDirSearch by rememberSaveable { mutableStateOf("") }

    val activeLeads = if (isDemoAdminMode) demoLeads else uiState.unlimitedLeads
    val activeVerifications = if (isDemoAdminMode) demoVerifications else uiState.verificationQueue
    val activeReports = if (isDemoAdminMode) demoReports else uiState.moderationReports

    val pendingCount = activeVerifications.count { it.decision == VerificationDecision.PENDING }
    val openReportsCount = activeReports.count { it.status == ReportStatus.OPEN }
    val syncedSeedCount = QabiltooSeedMembers.ALL_21_MEMBERS.count { it.id in uiState.firestoreProfileIds }

    val filteredLeads = remember(activeLeads, selectedLeadCategory, leadSearchQuery) {
        val query = leadSearchQuery.trim()
        activeLeads.filter { lead ->
            lead.stage == selectedLeadCategory && (
                query.isBlank() ||
                    lead.memberName.contains(query, ignoreCase = true) ||
                    lead.profileId.contains(query, ignoreCase = true) ||
                    lead.mobileNumber.contains(query, ignoreCase = true) ||
                    lead.planName.contains(query, ignoreCase = true) ||
                    lead.followUpStatus.label.contains(query, ignoreCase = true)
                )
        }
    }

    val filteredCrmMembers = remember(allMembers, crmRecords, crmFilter, crmSearchQuery) {
        val query = crmSearchQuery.trim()
        allMembers.filter { member ->
            val rec = crmRecords[member.id]
            val matchesFilter = when (crmFilter) {
                CrmQuickFilter.ALL -> true
                CrmQuickFilter.ACTIVE_MATCHMAKING -> rec?.accountStatus == MemberAccountStatus.ACTIVE
                CrmQuickFilter.ASSISTED_VIP -> rec?.stage == CrmPipelineStage.ASSISTED_COUNSELING || member.hasUnlimitedMembership
                CrmQuickFilter.NEEDS_REVIEW -> rec?.stage == CrmPipelineStage.VERIFICATION_PENDING || rec?.accountStatus == MemberAccountStatus.UNDER_REVIEW
                CrmQuickFilter.BRIDES -> member.gender.equals("female", ignoreCase = true)
                CrmQuickFilter.GROOMS -> !member.gender.equals("female", ignoreCase = true)
                CrmQuickFilter.SUSPENDED -> rec?.accountStatus == MemberAccountStatus.SUSPENDED
            }
            if (!matchesFilter) return@filter false
            query.isBlank() ||
                member.fullName.contains(query, ignoreCase = true) ||
                member.displayName.contains(query, ignoreCase = true) ||
                member.city.contains(query, ignoreCase = true) ||
                member.country.contains(query, ignoreCase = true) ||
                member.profession.contains(query, ignoreCase = true) ||
                member.maslak.contains(query, ignoreCase = true) ||
                member.waliName.contains(query, ignoreCase = true) ||
                (rec?.crmCode?.contains(query, ignoreCase = true) == true) ||
                (rec?.mobileNumber?.contains(query, ignoreCase = true) == true) ||
                (rec?.email?.contains(query, ignoreCase = true) == true) ||
                (rec?.crmTags?.any { it.contains(query, ignoreCase = true) } == true)
        }
    }

    val filteredDirectoryMembers = remember(allMembers, memberDirSearch) {
        val q = memberDirSearch.trim()
        if (q.isBlank()) allMembers else allMembers.filter { m ->
            m.fullName.contains(q, ignoreCase = true) ||
                m.displayName.contains(q, ignoreCase = true) ||
                m.city.contains(q, ignoreCase = true) ||
                m.profession.contains(q, ignoreCase = true)
        }
    }

    val tabs = remember(allMembers.size, activeLeads.size, pendingCount, openReportsCount) {
        listOf(
            AdminConsoleTabSpec("overview", "Overview"),
            AdminConsoleTabSpec("crm", "CRM", allMembers.size),
            AdminConsoleTabSpec("unlimited_leads", "Unlimited Leads", activeLeads.size),
            AdminConsoleTabSpec("members", "Members", allMembers.size),
            AdminConsoleTabSpec("verifications", "Verifications", pendingCount),
            AdminConsoleTabSpec("moderation", "Moderation", openReportsCount),
            AdminConsoleTabSpec("content", "Content"),
        )
    }

    var docSummary by rememberSaveable { mutableStateOf("Government ID (Aadhaar / Passport) + Selfie") }
    var waliNote by rememberSaveable { mutableStateOf("Father / Family reference confirmed") }
    var requestedTier by rememberSaveable { mutableStateOf(VerificationTier.GOLD) }

    // Admin Publish Story Form State
    var storyCouples by rememberSaveable { mutableStateOf("") }
    var storyTitle by rememberSaveable { mutableStateOf("") }
    var storyQuote by rememberSaveable { mutableStateOf("") }
    var storyBody by rememberSaveable { mutableStateOf("") }
    var storyCity by rememberSaveable { mutableStateOf("Mumbai") }
    var storyCountry by rememberSaveable { mutableStateOf("India") }
    var storyDate by rememberSaveable { mutableStateOf("May 2026") }
    var storyError by rememberSaveable { mutableStateOf<String?>(null) }

    managedDirectoryMember?.let { targetMember ->
        val record = crmRecords[targetMember.id] ?: DemoAdminSeedData.buildCrmRecordForMember(0, targetMember)
        ManageMemberCrmDialog(
            member = targetMember,
            crmRecord = record,
            onDismiss = { managedDirectoryMember = null },
            onSave = { updatedRecord, newTier, newMembershipTier, isActive ->
                crmRecords = crmRecords + (targetMember.id to updatedRecord)
                val nextTrust = when (newTier) {
                    VerificationTier.GOLD -> 96
                    VerificationTier.GREEN -> 88
                    VerificationTier.BLUE -> 75
                }
                memberOverrides = memberOverrides + (
                    targetMember.id to targetMember.copy(
                        tier = newTier,
                        trustScore = nextTrust,
                        membershipTier = newMembershipTier,
                        waliActive = newTier == VerificationTier.GOLD,
                    )
                )
                onManageMemberAccount(targetMember.id, newTier, newMembershipTier, isActive)
                managedDirectoryMember = null
            },
        )
    }

    val listState = rememberLazyListState()
    LaunchedEffect(selectedAdminTab) {
        listState.scrollToItem(0)
    }

    Column(modifier = modifier.fillMaxSize()) {
        AdminOperationsConsoleHeader(
            isDemoAdminMode = isDemoAdminMode,
            tabs = tabs,
            selectedTabIndex = selectedAdminTab,
            refreshEpoch = refreshEpoch,
            onSelectTab = { selectedAdminTab = it },
            onRefresh = {
                refreshEpoch++
                if (!isDemoAdminMode) {
                    onRefreshAdminStatus()
                }
            },
            onExitConsole = onBack,
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("admin_console_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Tab 0: Operations Overview (matches screenshots 1 & 2)
            if (selectedAdminTab == 0) {
                item {
                    val acceptedCount = if (isDemoAdminMode) {
                        6
                    } else {
                        uiState.proposals.count { it.status == com.example.qabiltoo.ProposalStatus.ACCEPTED }.coerceAtLeast(uiState.mutualMatchIds.size)
                    }
                    val messagesCount = if (isDemoAdminMode) {
                        10
                    } else {
                        uiState.activeChatMessages.size.coerceAtLeast(crmRecords.values.sumOf { it.messagesSent })
                    }
                    val newSignupsToday = if (isDemoAdminMode) 2 else allMembers.count { !it.isSeededDemo }

                    AdminOperationsOverviewTab(
                        allMembers = allMembers,
                        newSignupsToday = newSignupsToday,
                        pendingVerificationsCount = pendingCount,
                        openReportsCount = openReportsCount,
                        acceptedProposalsCount = acceptedCount,
                        messagesSentCount = messagesCount,
                        weeklySignups = DemoAdminSeedData.DEMO_WEEKLY_SIGNUPS,
                        crmRecordsCount = allMembers.size,
                        onJumpToVerifications = { selectedAdminTab = 4 },
                        onJumpToModeration = { selectedAdminTab = 5 },
                        onJumpToContent = { selectedAdminTab = 6 },
                        onJumpToCrm = { selectedAdminTab = 1 },
                        onJumpToLeads = { selectedAdminTab = 2 },
                    )
                }

                if (!isDemoAdminMode) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Qabiltoo 21-Member Directory Sync",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "$syncedSeedCount of 21 imported Qabiltoo members (10 brides, 10 grooms, 1 admin) are currently synced in Cloud Firestore.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Button(
                                    onClick = onImport21Members,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_import_21_members_button"),
                                ) {
                                    Text(
                                        if (syncedSeedCount >= 21) {
                                            "Re-Sync All 21 Members to Cloud Firestore"
                                        } else {
                                            "Import All 21 Members to Cloud Firestore"
                                        },
                                    )
                                }
                            }
                        }
                    }

                    // Verification Request Submission Card for Live Admin
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(text = "Submit Verification Badge Request", style = MaterialTheme.typography.titleMedium)
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = requestedTier == VerificationTier.GREEN,
                                        onClick = { requestedTier = VerificationTier.GREEN },
                                        label = { Text("Green (Verified & Active)") },
                                    )
                                    FilterChip(
                                        selected = requestedTier == VerificationTier.GOLD,
                                        onClick = { requestedTier = VerificationTier.GOLD },
                                        label = { Text("Gold (Unlimited)") },
                                    )
                                }

                                OutlinedTextField(
                                    value = docSummary,
                                    onValueChange = { docSummary = it },
                                    label = { Text("Document Reference (Aadhaar / Passport / Edu)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                OutlinedTextField(
                                    value = waliNote,
                                    onValueChange = { waliNote = it },
                                    label = { Text("Wali / Family Reference Note") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = onOpenProfileEditor,
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                    ) {
                                        Text("Edit Profile", maxLines = 1, softWrap = false)
                                    }
                                    Button(
                                        onClick = { onSubmitVerification(docSummary, waliNote, requestedTier) },
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .height(48.dp)
                                            .testTag("submit_verification_button"),
                                    ) {
                                        Text("Submit Request", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tab 1: Complete Member CRM & Record Management
            if (selectedAdminTab == 1) {
                item {
                    AdminCrmHeader(
                        members = allMembers,
                        crmRecords = crmRecords,
                        selectedFilter = crmFilter,
                        onSelectFilter = { crmFilter = it },
                        searchQuery = crmSearchQuery,
                        onSearchQueryChange = { crmSearchQuery = it },
                    )
                }
                if (filteredCrmMembers.isEmpty()) {
                    item {
                        EmptyAdminCard("No member CRM records match your search or selected pipeline filter.")
                    }
                } else {
                    items(filteredCrmMembers, key = { it.id }) { member ->
                        val record = crmRecords[member.id] ?: DemoAdminSeedData.buildCrmRecordForMember(0, member)
                        AdminMemberCrmCard(
                            member = member,
                            crmRecord = record,
                            onOpenProfile = onOpenProfile,
                            onUpdateCrmAndMember = { updatedRecord, newTier, newMembershipTier, isActive ->
                                crmRecords = crmRecords + (member.id to updatedRecord)
                                val nextTrust = when (newTier) {
                                    VerificationTier.GOLD -> 96
                                    VerificationTier.GREEN -> 88
                                    VerificationTier.BLUE -> 75
                                }
                                memberOverrides = memberOverrides + (
                                    member.id to member.copy(
                                        tier = newTier,
                                        trustScore = nextTrust,
                                        membershipTier = newMembershipTier,
                                        waliActive = newTier == VerificationTier.GOLD,
                                    )
                                )
                                onManageMemberAccount(member.id, newTier, newMembershipTier, isActive)
                            },
                        )
                    }
                }
            }

            // Tab 2: Unlimited Membership Tracking (Visitors / Interested / Purchased)
            if (selectedAdminTab == 2) {
                item {
                    AdminUnlimitedLeadsHeader(
                        allLeads = activeLeads,
                        selectedCategory = selectedLeadCategory,
                        onSelectCategory = { selectedLeadCategory = it },
                        searchQuery = leadSearchQuery,
                        onSearchQueryChange = { leadSearchQuery = it },
                    )
                }

                if (filteredLeads.isEmpty()) {
                    item {
                        EmptyAdminCard(
                            when (selectedLeadCategory) {
                                UnlimitedLeadStage.VISITOR -> "No Unlimited Plan visitors recorded in this view yet. When members visit Membership Plans or tap View Contact, their profile ID, name, mobile, and visit time appear here automatically."
                                UnlimitedLeadStage.INTERESTED -> "No interested Unlimited Plan clicks recorded in this view yet. When members tap an Unlimited plan to inspect or upgrade, their selected plan and timestamp appear here."
                                UnlimitedLeadStage.PURCHASED -> "No Unlimited Plan purchases recorded in this view yet. Completed upgrades appear here with payment amount, purchase date, and membership validity."
                            },
                        )
                    }
                } else {
                    items(filteredLeads, key = { it.id }) { lead ->
                        AdminUnlimitedLeadCard(
                            lead = lead,
                            onOpenProfile = onOpenProfile,
                            onUpdateFollowUp = { newStatus, newNotes ->
                                if (isDemoAdminMode) {
                                    demoLeads = demoLeads.map { existing ->
                                        if (existing.id == lead.id) {
                                            existing.copy(
                                                followUpStatus = newStatus,
                                                followUpNotes = newNotes,
                                            )
                                        } else {
                                            existing
                                        }
                                    }
                                }
                                onUpdateLeadFollowUp(lead.id, newStatus, newNotes)
                            },
                        )
                    }
                }
            }

            // Tab 3: Directory Members (All 21+ Members with CRM & Profile Inspection)
            if (selectedAdminTab == 3) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Directory Members (${allMembers.size})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            if (!isDemoAdminMode) {
                                OutlinedButton(
                                    onClick = onImport21Members,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("Sync 21", maxLines = 1, softWrap = false)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = memberDirSearch,
                            onValueChange = { memberDirSearch = it },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            placeholder = { Text("Filter directory by name, city, or profession...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                if (filteredDirectoryMembers.isEmpty()) {
                    item { EmptyAdminCard("No matching directory members found.") }
                } else {
                    items(filteredDirectoryMembers, key = { it.id }) { member ->
                        val inCloud = member.id in uiState.firestoreProfileIds
                        val crm = crmRecords[member.id]
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(member.avatarAccent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = member.initials.ifBlank { member.displayName.take(2).uppercase() },
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = member.avatarAccent,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "${member.fullName.ifBlank { member.displayName }}, ${member.age}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${member.profession} · ${member.city}, ${member.country} · ${member.maritalStatus}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (crm != null) {
                                            Text(
                                                text = "${crm.crmCode} · ${crm.mobileNumber} · ${crm.stage.label}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = QabiltooEmerald,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    VerificationBadgeChip(tier = member.tier)
                                    TrustScorePill(score = member.trustScore)
                                    Surface(
                                        color = if (member.role == "admin") {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        } else if (inCloud) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                    ) {
                                        Text(
                                            text = when {
                                                member.role == "admin" -> "Admin"
                                                inCloud -> "Cloud"
                                                else -> "Demo / Seed"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Button(
                                        onClick = { managedDirectoryMember = member },
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                    ) {
                                        Icon(Icons.Filled.ManageAccounts, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Manage CRM", maxLines = 1, softWrap = false)
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenProfile(member.id) },
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .height(48.dp),
                                    ) {
                                        Text("View Profile", maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Tab 4: Verification Queue
            if (selectedAdminTab == 4) {
                item {
                    Text(
                        text = "Verification Queue (${activeVerifications.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (activeVerifications.isEmpty()) {
                    item { EmptyAdminCard("No pending verification submissions.") }
                } else {
                    items(activeVerifications, key = { it.id }) { item ->
                        VerificationQueueCard(
                            item = item,
                            canReview = uiState.isAdmin || isDemoAdminMode,
                            onApprove = {
                                if (isDemoAdminMode) {
                                    demoVerifications = demoVerifications.map { existing ->
                                        if (existing.id == item.id) {
                                            existing.copy(decision = VerificationDecision.APPROVED)
                                        } else {
                                            existing
                                        }
                                    }
                                    allMembers.firstOrNull { it.id == item.profileId }?.let { target ->
                                        memberOverrides = memberOverrides + (
                                            target.id to target.copy(
                                                tier = item.targetTier,
                                                trustScore = if (item.targetTier == VerificationTier.GOLD) 96 else 89,
                                                waliActive = item.targetTier == VerificationTier.GOLD,
                                            )
                                        )
                                    }
                                    onManageMemberAccount(
                                        item.profileId,
                                        item.targetTier,
                                        allMembers.firstOrNull { it.id == item.profileId }?.membershipTier ?: "Free",
                                        true,
                                    )
                                } else {
                                    onReviewVerification(item.id, true)
                                }
                            },
                            onReject = {
                                if (isDemoAdminMode) {
                                    demoVerifications = demoVerifications.map { existing ->
                                        if (existing.id == item.id) {
                                            existing.copy(decision = VerificationDecision.REJECTED)
                                        } else {
                                            existing
                                        }
                                    }
                                } else {
                                    onReviewVerification(item.id, false)
                                }
                            },
                        )
                    }
                }
            }

            // Tab 5: Moderation Reports
            if (selectedAdminTab == 5) {
                item {
                    Text(
                        text = "Safety & Moderation Reports (${activeReports.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (activeReports.isEmpty()) {
                    item { EmptyAdminCard("Alhamdulillah — no open safety reports.") }
                } else {
                    items(activeReports, key = { it.id }) { report ->
                        ModerationReportCard(
                            report = report,
                            onMarkReviewed = {
                                if (isDemoAdminMode) {
                                    demoReports = demoReports.map { existing ->
                                        if (existing.id == report.id) existing.copy(status = ReportStatus.REVIEWED) else existing
                                    }
                                } else {
                                    onResolveReport(report.id, ReportStatus.REVIEWED)
                                }
                            },
                            onDismiss = {
                                if (isDemoAdminMode) {
                                    demoReports = demoReports.map { existing ->
                                        if (existing.id == report.id) existing.copy(status = ReportStatus.DISMISSED) else existing
                                    }
                                } else {
                                    onResolveReport(report.id, ReportStatus.DISMISSED)
                                }
                            },
                        )
                    }
                }
            }

            // Tab 6: Content Desk (Success Stories & Guidance)
            if (selectedAdminTab == 6) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Content Desk · Publish Blessed Union Story",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            OutlinedTextField(
                                value = storyCouples,
                                onValueChange = { storyCouples = it },
                                label = { Text("Couple Names (e.g., Bilal & Amna)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = storyTitle,
                                onValueChange = { storyTitle = it },
                                label = { Text("Story Headline") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = storyQuote,
                                onValueChange = { storyQuote = it },
                                label = { Text("Pull Quote") },
                                maxLines = 2,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = storyBody,
                                onValueChange = { storyBody = it },
                                label = { Text("Full Story (min 20 characters)") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = storyCity,
                                    onValueChange = { storyCity = it },
                                    label = { Text("City") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = storyDate,
                                    onValueChange = { storyDate = it },
                                    label = { Text("Nikah Date") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            storyError?.let { errMsg ->
                                Text(
                                    text = errMsg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                            Button(
                                onClick = {
                                    when {
                                        isDemoAdminMode -> storyError = "Sign in with the verified Admin account to publish live stories."
                                        storyCouples.trim().length < 3 -> storyError = "Enter couple names (at least 3 characters)."
                                        storyTitle.trim().length < 4 -> storyError = "Enter a story headline (at least 4 characters)."
                                        storyQuote.trim().length < 8 -> storyError = "Enter a pull quote (at least 8 characters)."
                                        storyBody.trim().length < 20 -> storyError = "Write at least 20 characters for the full story."
                                        else -> {
                                            storyError = null
                                            onPublishStory(storyCouples, storyTitle, storyQuote, storyBody, storyCity, storyCountry, storyDate)
                                            storyCouples = ""
                                            storyTitle = ""
                                            storyQuote = ""
                                            storyBody = ""
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_publish_story_button"),
                            ) {
                                Text("Publish Story to Firestore")
                            }
                        }
                    }
                }

                items(uiState.allStories, key = { it.id }) { story ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "${story.coupleNames} · ${story.city}, ${story.country}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = QabiltooEmerald,
                            )
                            Text(
                                text = story.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "\"${story.quote}\"",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyAdminCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(18.dp),
        )
    }
}

@Composable
private fun ModerationReportCard(
    report: ModerationReportItem,
    onMarkReviewed: () -> Unit,
    onDismiss: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Reported: ${report.reportedMemberName}",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = report.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Text(text = "Reason: ${report.reason}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(text = report.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "Submitted by ${report.reporterName} · ${report.createdAt}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (report.status == ReportStatus.OPEN) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismiss,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) { Text("Dismiss", maxLines = 1, softWrap = false) }
                    Button(
                        onClick = onMarkReviewed,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.weight(1f).height(48.dp),
                    ) { Text("Mark Reviewed", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                }
            }
        }
    }
}

@Composable
private fun VerificationQueueCard(
    item: VerificationQueueItem,
    canReview: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("queue_card_${item.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.memberName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${item.city} • ${item.submittedAt}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                VerificationBadgeChip(tier = item.targetTier)
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = "Documents: ${item.documentType}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    Text(text = "Guardian Check: ${item.waliContactStatus}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            when (item.decision) {
                VerificationDecision.PENDING -> {
                    if (canReview) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onReject,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reject_${item.id}"),
                            ) {
                                Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Flag")
                            }
                            Button(
                                onClick = onApprove,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("approve_${item.id}"),
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Approve Tier")
                            }
                        }
                    } else {
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(12.dp)) {
                            Text(
                                text = "Pending review by Qabiltoo Operations (within 24h)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                VerificationDecision.APPROVED -> {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                        Text(
                            text = "Approved — upgraded to ${item.targetTier.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                VerificationDecision.REJECTED -> {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp)) {
                        Text(
                            text = "Flagged for clearer document re-submission",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
