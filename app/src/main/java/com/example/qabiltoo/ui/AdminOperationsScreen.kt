package com.example.qabiltoo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flag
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.qabiltoo.ExplorePage
import com.example.qabiltoo.ModerationReportItem
import com.example.qabiltoo.QabiltooSeedMembers
import com.example.qabiltoo.QabiltooUiState
import com.example.qabiltoo.ReportStatus
import com.example.qabiltoo.VerificationDecision
import com.example.qabiltoo.VerificationQueueItem
import com.example.qabiltoo.VerificationTier

private val ADMIN_TABS = listOf("Overview", "Verifications", "Members", "Moderation", "Stories")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOperationsScreen(
    uiState: QabiltooUiState,
    onSubmitVerification: (String, String, VerificationTier) -> Unit,
    onReviewVerification: (String, Boolean) -> Unit,
    onResolveReport: (String, ReportStatus) -> Unit,
    onPublishStory: (String, String, String, String, String, String, String) -> Unit,
    onImport21Members: () -> Unit,
    onRefreshAdminStatus: () -> Unit,
    onOpenProfileEditor: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenExplorePage: (ExplorePage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var selectedAdminTab by rememberSaveable { mutableIntStateOf(0) }
    val allMembers = uiState.allDirectoryProfiles
    val syncedSeedCount = QabiltooSeedMembers.ALL_21_MEMBERS.count { it.id in uiState.firestoreProfileIds }
    val pendingCount = uiState.verificationQueue.count { it.decision == VerificationDecision.PENDING }
    val openReportsCount = uiState.moderationReports.count { it.status == ReportStatus.OPEN }
    val goldOrGreenCount = allMembers.count { it.tier != VerificationTier.BLUE }
    val avgTrust = if (allMembers.isNotEmpty()) {
        allMembers.sumOf { it.trustScore } / allMembers.size
    } else {
        0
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
    var storyDate by rememberSaveable { mutableStateOf("May 2025") }
    var storyError by rememberSaveable { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        ExplorePageTopBar(
            title = "Qabiltoo Operations",
            onBack = onBack,
        )
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                    Text(
                        text = if (uiState.isAdmin) "Qabiltoo Operations" else "Trust & Verification",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Text(
                    text = if (uiState.isAdmin) {
                        "Full 5-tab Operations console synced with Cloud Firestore: Overview, Verifications, Members, Moderation, and Stories."
                    } else {
                        "Submit your free ID & Wali verification request below, or view how our 3-tier verification system works."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (uiState.isAdmin) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ADMIN_TABS.indices.toList()) { idx ->
                            val label = when (idx) {
                                1 -> "Verifications ($pendingCount)"
                                3 -> "Moderation ($openReportsCount)"
                                else -> ADMIN_TABS[idx]
                            }
                            FilterChip(
                                selected = selectedAdminTab == idx,
                                onClick = { selectedAdminTab = idx },
                                label = { Text(label) },
                                modifier = Modifier.testTag("admin_tab_${ADMIN_TABS[idx].lowercase()}"),
                            )
                        }
                    }
                }
            }
        }

        if (!uiState.isAdmin || selectedAdminTab == 0) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AdminKpiTile("Members", "${allMembers.size}", Modifier.weight(1f))
                    AdminKpiTile("Verified+", "$goldOrGreenCount", Modifier.weight(1f))
                    AdminKpiTile("Avg Trust", "$avgTrust%", Modifier.weight(1f))
                }
            }

            if (uiState.isAdmin) {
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
            }

            if (!uiState.isAdmin) {
                item {
                    OutlinedButton(
                        onClick = { onOpenExplorePage(ExplorePage.TRUST) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text("Read 3-Tier Trust System & Etiquette Guide →")
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(text = "Admin Console Activation", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Your Firebase UID: ${uiState.currentUserId}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "To unlock Operations tabs, either verify mohdowaiskhan15@gmail.com or create document /admins/${uiState.currentUserId} with { role: \"admin\" } in Firebase Console.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedButton(
                                onClick = onRefreshAdminStatus,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .testTag("refresh_admin_status_button"),
                            ) {
                                Text("Refresh Admin Status")
                            }
                        }
                    }
                }
            }

            // Verification Request Submission Card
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
                            Text(text = "Request Verified & Active or Premium Badge", style = MaterialTheme.typography.titleMedium)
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
                                label = { Text("Gold (Premium)") },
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

        // Tab 1 (or Non-Admin overview): Verification Queue
        if (!uiState.isAdmin || selectedAdminTab == 1) {
            item {
                Text(
                    text = if (uiState.isAdmin) "Verification Queue (${uiState.verificationQueue.size})" else "Your Verification Submissions",
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            if (uiState.verificationQueue.isEmpty()) {
                item { EmptyAdminCard("No verification submissions yet.") }
            } else {
                items(uiState.verificationQueue, key = { it.id }) { item ->
                    VerificationQueueCard(
                        item = item,
                        canReview = uiState.isAdmin,
                        onApprove = { onReviewVerification(item.id, true) },
                        onReject = { onReviewVerification(item.id, false) },
                    )
                }
            }
        }

        // Tab 2: Members Directory (Admin — All 21+ Members including Owais Khan)
        if (uiState.isAdmin && selectedAdminTab == 2) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Directory Members (${allMembers.size})",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = onImport21Members,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Sync 21", maxLines = 1, softWrap = false)
                    }
                }
            }
            if (allMembers.isEmpty()) {
                item { EmptyAdminCard("No registered members found yet.") }
            } else {
                items(allMembers, key = { it.id }) { member ->
                    val inCloud = member.id in uiState.firestoreProfileIds
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${member.fullName.ifBlank { member.displayName }}, ${member.age}",
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${member.profession} · ${member.city} · ${member.maritalStatus}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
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
                                                else -> "Imported"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                            OutlinedButton(
                                onClick = { onOpenProfile(member.id) },
                                contentPadding = PaddingValues(horizontal = 12.dp),
                            ) {
                                Text("View", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        // Tab 3: Moderation Reports (Admin)
        if (uiState.isAdmin && selectedAdminTab == 3) {
            item {
                Text(text = "Safety & Moderation Reports (${uiState.moderationReports.size})", style = MaterialTheme.typography.titleLarge)
            }
            if (uiState.moderationReports.isEmpty()) {
                item { EmptyAdminCard("Alhamdulillah — no open safety reports.") }
            } else {
                items(uiState.moderationReports, key = { it.id }) { report ->
                    ModerationReportCard(
                        report = report,
                        onMarkReviewed = { onResolveReport(report.id, ReportStatus.REVIEWED) },
                        onDismiss = { onResolveReport(report.id, ReportStatus.DISMISSED) },
                    )
                }
            }
        }

        // Tab 4: Curated Blessed Union Stories (Admin)
        if (uiState.isAdmin && selectedAdminTab == 4) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(text = "Publish a Blessed Union Story", style = MaterialTheme.typography.titleMedium)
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
private fun AdminKpiTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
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
