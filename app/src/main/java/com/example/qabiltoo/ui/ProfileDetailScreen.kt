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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.ProposalItem
import com.example.qabiltoo.ProposalStatus
import com.example.qabiltoo.QabiltooContentData
import com.example.qabiltoo.QabiltooSeedMembers
import com.example.ui.theme.QabiltooGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileDetailScreen(
    profile: MemberProfile,
    isOwnProfile: Boolean,
    photoUnlocked: Boolean,
    shortlisted: Boolean,
    contactUnlocked: Boolean,
    activeProposal: ProposalItem?,
    onBack: () -> Unit,
    onEditOwnProfile: () -> Unit,
    onToggleShortlist: () -> Unit,
    onUnlockContact: () -> Unit,
    onOpenPricing: () -> Unit,
    onSendProposal: (String) -> Unit,
    onAcceptProposal: (String) -> Unit,
    onDeclineProposal: (String) -> Unit,
    onOpenChat: () -> Unit,
    onReportMember: (reason: String, details: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var showProposalDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showUnlockDialog by remember { mutableStateOf(false) }

    val canShowContactDirectly = isOwnProfile ||
        photoUnlocked ||
        contactUnlocked ||
        profile.contactVisibility == "open"

    if (showProposalDialog) {
        SendProposalDialog(
            member = profile,
            onDismiss = { showProposalDialog = false },
            onConfirm = { note ->
                onSendProposal(note)
                showProposalDialog = false
            },
        )
    }

    if (showReportDialog) {
        ReportMemberDialog(
            memberName = profile.displayName,
            onDismiss = { showReportDialog = false },
            onConfirm = { reason, details ->
                onReportMember(reason, details)
                showReportDialog = false
            },
        )
    }

    if (showUnlockDialog) {
        AlertDialog(
            onDismissRequest = { showUnlockDialog = false },
            title = { Text("Unlock Contact Details?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (profile.contactVisibility == "private") {
                        Text(
                            text = "${profile.displayName} has set their contact details to Private. Please send a dignified Halal Proposal first so families can connect respectfully.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    } else {
                        Text(
                            text = "Confirm unlocking ${profile.displayName}'s family contact card. Please introduce yourself with salam and adab, and involve your Wali early.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = {
                if (profile.contactVisibility == "private") {
                    Button(
                        onClick = {
                            showUnlockDialog = false
                            showProposalDialog = true
                        },
                    ) {
                        Text("Send Proposal Instead")
                    }
                } else {
                    Button(
                        onClick = {
                            showUnlockDialog = false
                            onUnlockContact()
                        },
                        modifier = Modifier.testTag("confirm_unlock_contact_button"),
                    ) {
                        Text("Unlock Contact")
                    }
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showUnlockDialog = false; onOpenPricing() }) {
                        Text("Plans")
                    }
                    TextButton(onClick = { showUnlockDialog = false }) {
                        Text("Cancel")
                    }
                }
            },
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("profile_detail_back"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                TrustScorePill(score = profile.trustScore)
                if (!isOwnProfile) {
                    IconButton(
                        onClick = onToggleShortlist,
                        modifier = Modifier.testTag("profile_shortlist_button"),
                    ) {
                        Icon(
                            imageVector = if (shortlisted) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (shortlisted) "Remove from shortlist" else "Save to shortlist",
                            tint = if (shortlisted) QabiltooGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = { showReportDialog = true },
                        modifier = Modifier.testTag("profile_report_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flag,
                            contentDescription = "Report profile",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(profile.avatarAccent, profile.avatarSecondary.copy(alpha = 0.85f)),
                            ),
                        )
                        .padding(20.dp),
                ) {
                    IslamicGeometricPattern(
                        modifier = Modifier.matchParentSize(),
                        lineColor = Color.White.copy(alpha = 0.16f),
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PrivacyAvatarCard(
                            profile = profile,
                            photoUnlocked = photoUnlocked,
                            size = 104.dp,
                        )
                        Text(
                            text = "${profile.displayName}, ${profile.age}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        val location = listOf(profile.city, profile.state, profile.country)
                            .filter { it.isNotBlank() }
                            .joinToString(", ")
                        Text(
                            text = "${profile.profession} • $location",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${profile.height} · ${profile.maritalStatus} · Managed by ${if (profile.onBehalfOf == "family") "Family" else "Self"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.86f),
                            textAlign = TextAlign.Center,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            VerificationBadgeChip(tier = profile.tier)
                            if (profile.membershipTier != "Free" && profile.membershipTier.isNotBlank()) {
                                Surface(
                                    color = QabiltooGold.copy(alpha = 0.24f),
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.6f)),
                                ) {
                                    Text(
                                        text = "${QabiltooSeedMembers.tierDisplayName(profile.membershipTier)} Member",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        Surface(
                            color = Color.Black.copy(alpha = 0.30f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (photoUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = QabiltooGold,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = when {
                                        isOwnProfile -> "This is your public-safe directory card"
                                        photoUnlocked -> "Mutual match confirmed — portrait & halal chat unlocked"
                                        else -> "Photos remain privacy-locked until mutual proposal acceptance"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }

            item {
                val introLines = buildList {
                    add(profile.bio)
                    add("Education: ${profile.education}")
                    if (profile.income.isNotBlank()) add("Annual Income: ${profile.income}")
                    add("Height: ${profile.height} · Marital Status: ${profile.maritalStatus}")
                    add("Open to Relocate: ${if (profile.openToRelocate) "Yes" else "Prefers ${profile.city}"}")
                }
                DetailInfoCard(
                    title = "Personal Introduction & Career",
                    icon = Icons.Filled.School,
                    lines = introLines,
                )
            }

            if (profile.partnerPreference.isNotBlank()) {
                item {
                    DetailInfoCard(
                        title = "What I'm Looking For",
                        icon = Icons.Filled.Favorite,
                        lines = listOf(profile.partnerPreference),
                    )
                }
            }

            item {
                val deenLines = buildList {
                    add("Sect & Practice: ${profile.sectAndPractice}")
                    if (profile.maslak.isNotBlank()) {
                        val maslakText = if (profile.maslak == "Other" && profile.maslakOther.isNotBlank()) {
                            profile.maslakOther
                        } else {
                            profile.maslak
                        }
                        add("Maslak / Tradition: $maslakText")
                    }
                    add("Namaz Commitment: ${profile.prayerHabit}")
                    add("Quran Level: ${profile.quranLevel}")
                    if (profile.gender == "female" && profile.hijabBeard.isNotBlank()) {
                        add("Hijab / Modesty: ${profile.hijabBeard}")
                    }
                    add("Target Nikah Timeline: ${profile.nikahTimeline}")
                }
                DetailInfoCard(
                    title = "Deen & Nikah Intent",
                    icon = Icons.Filled.Mosque,
                    lines = deenLines,
                )
            }

            item {
                val maskedWali = QabiltooSeedMembers.maskPhone(profile.waliPhone)
                val waliLines = buildList {
                    add("Guardian: ${profile.waliRelation} (${profile.waliName})")
                    add("Wali Status: ${if (profile.waliActive) "Verified & actively participating" else "Shared respectfully upon family acceptance"}")
                    if (maskedWali != null) {
                        add(
                            if (canShowContactDirectly && !profile.waliPhone.isNullOrBlank()) {
                                "Wali Phone: ${profile.waliPhone}"
                            } else {
                                "Wali Phone (Masked): $maskedWali"
                            },
                        )
                    }
                    add(profile.familySummary)
                }
                DetailInfoCard(
                    title = "Family & Wali Guardian",
                    icon = Icons.Filled.Diversity3,
                    lines = waliLines,
                )
            }

            if (!isOwnProfile) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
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
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Family Contact Card",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }

                            if (canShowContactDirectly) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "Full Name: ${profile.fullName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        profile.contactPhone?.takeIf { it.isNotBlank() }?.let {
                                            Text(text = "Member Phone: $it", style = MaterialTheme.typography.bodySmall)
                                        }
                                        profile.waliPhone?.takeIf { it.isNotBlank() }?.let {
                                            Text(text = "Wali (${profile.waliRelation}) Phone: $it", style = MaterialTheme.typography.bodySmall)
                                        }
                                        profile.contactEmail?.takeIf { it.isNotBlank() }?.let {
                                            Text(text = "Email: $it", style = MaterialTheme.typography.bodySmall)
                                        }
                                        if (profile.contactPhone.isNullOrBlank() && profile.waliPhone.isNullOrBlank() && profile.contactEmail.isNullOrBlank()) {
                                            Text(
                                                text = "Coordinate directly via Halal Guardian-Aware Chat.",
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Direct phone & email stay protected for modesty. Unlock respectfully or connect through a mutual proposal.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                OutlinedButton(
                                    onClick = { showUnlockDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("detail_unlock_contact_button"),
                                ) {
                                    Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "View / Unlock Contact Details",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            tonalElevation = 3.dp,
            shadowElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when {
                    isOwnProfile -> {
                        Button(
                            onClick = onEditOwnProfile,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("detail_edit_own_profile"),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit My Profile")
                        }
                    }

                    photoUnlocked -> {
                        Button(
                            onClick = onOpenChat,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("detail_open_chat_button"),
                        ) {
                            Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Guardian-Aware Chat")
                        }
                    }

                    activeProposal != null && activeProposal.incoming && activeProposal.status == ProposalStatus.PENDING -> {
                        OutlinedButton(
                            onClick = { onDeclineProposal(activeProposal.id) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("detail_decline_proposal_button"),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Decline", maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = { onAcceptProposal(activeProposal.id) },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(50.dp)
                                .testTag("detail_accept_proposal_button"),
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Accept & Unlock", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    activeProposal != null && activeProposal.status == ProposalStatus.PENDING -> {
                        Button(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                        ) {
                            Text(
                                text = "Proposal Sent • Awaiting Family Response",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    else -> {
                        Button(
                            onClick = { showProposalDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("detail_send_proposal_button"),
                        ) {
                            Icon(Icons.Filled.FavoriteBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Halal Proposal")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportMemberDialog(
    memberName: String,
    onDismiss: () -> Unit,
    onConfirm: (reason: String, details: String) -> Unit,
) {
    var selectedReason by remember { mutableStateOf(QabiltooContentData.REPORT_REASONS.first()) }
    var details by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report $memberName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Every report is reviewed by a human moderator within 24 hours — safety concerns even sooner.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QabiltooContentData.REPORT_REASONS) { reason ->
                        FilterChip(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason },
                            label = { Text(reason) },
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it.take(600); error = null },
                    label = { Text("Details for our moderation team") },
                    minLines = 3,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (details.trim().length < 5) {
                        error = "Please provide a brief explanation (at least 5 characters)."
                    } else {
                        onConfirm(selectedReason, details.trim())
                    }
                },
                modifier = Modifier.testTag("confirm_report_button"),
            ) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun DetailInfoCard(
    title: String,
    icon: ImageVector,
    lines: List<String>,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            lines.forEach { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
