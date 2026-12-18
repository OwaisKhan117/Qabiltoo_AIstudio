package com.example.qabiltoo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.qabiltoo.ChatMessage
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.PhotoRequestItem
import com.example.qabiltoo.PhotoRequestStatus
import com.example.qabiltoo.ProposalItem
import com.example.qabiltoo.ProposalStatus
import com.example.qabiltoo.QabiltooContentData
import com.example.qabiltoo.QabiltooUiState
import com.example.ui.theme.QabiltooGold

@Composable
fun MatchesScreen(
    uiState: QabiltooUiState,
    onAcceptProposal: (String) -> Unit,
    onDeclineProposal: (String) -> Unit,
    onRespondPhotoRequest: (requestId: String, accept: Boolean) -> Unit,
    onProfileClick: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // 0 = Received, 1 = Sent, 2 = Mutual Matches, 3 = Photo Requests
    var selectedSegment by rememberSaveable { mutableIntStateOf(0) }
    val incoming = uiState.allProposals.filter { it.incoming && it.status != ProposalStatus.ACCEPTED }
    val sent = uiState.allProposals.filter { !it.incoming && it.status != ProposalStatus.ACCEPTED }
    val mutual = uiState.allProposals.filter { it.status == ProposalStatus.ACCEPTED }
    val photoRequests = uiState.allPhotoRequests
    val pendingPhotoCount = uiState.pendingIncomingPhotoRequests.size
    val displayed = when (selectedSegment) {
        0 -> incoming
        1 -> sent
        else -> mutual
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Matches & Requests",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Manage incoming proposals, mutual matches, and photo access requests with modesty and full family control.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedSegment == 0,
                            onClick = { selectedSegment = 0 },
                            label = { Text("Received (${incoming.count { it.status == ProposalStatus.PENDING }})") },
                            modifier = Modifier.testTag("matches_tab_received"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedSegment == 3,
                            onClick = { selectedSegment = 3 },
                            label = {
                                Text(
                                    if (pendingPhotoCount > 0) "Photo Requests ($pendingPhotoCount)"
                                    else "Photo Requests (${photoRequests.size})",
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            modifier = Modifier.testTag("matches_tab_photo_requests"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedSegment == 1,
                            onClick = { selectedSegment = 1 },
                            label = { Text("Sent (${sent.size})") },
                            modifier = Modifier.testTag("matches_tab_sent"),
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedSegment == 2,
                            onClick = { selectedSegment = 2 },
                            label = { Text("Mutual Matches (${mutual.size})") },
                            modifier = Modifier.testTag("matches_tab_mutual"),
                        )
                    }
                }
            }
        }

        if (selectedSegment == 3) {
            if (photoRequests.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text(
                            text = "No photo requests yet. Open any member's full profile and tap 'Request Photo' to request access, and members requesting your photos will appear here to approve or decline.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
            } else {
                items(photoRequests, key = { it.id }) { req ->
                    val otherId = if (req.incoming) req.requesterUid else req.targetUid
                    val member = uiState.findDirectoryProfile(otherId)
                    PhotoRequestCard(
                        request = req,
                        member = member,
                        photoUnlocked = uiState.isPhotoUnlocked(otherId),
                        onAccept = { onRespondPhotoRequest(req.id, true) },
                        onDecline = { onRespondPhotoRequest(req.id, false) },
                        onViewProfile = { onProfileClick(otherId) },
                    )
                }
            }
        } else if (displayed.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text(
                        text = when (selectedSegment) {
                            0 -> "No incoming proposals right now. Keep your profile complete and verified so families can reach out."
                            1 -> "You haven't sent any pending proposals yet. Explore Discover to send a dignified proposal."
                            else -> "No mutual matches yet. Once a proposal is mutually accepted, portraits unlock and halal chat opens here."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else {
            items(displayed, key = { it.id }) { proposal ->
                val member = uiState.findDirectoryProfile(proposal.profileId)
                if (member != null) {
                    ProposalCard(
                        proposal = proposal,
                        member = member,
                        photoUnlocked = uiState.isPhotoUnlocked(member.id),
                        onAccept = { onAcceptProposal(proposal.id) },
                        onDecline = { onDeclineProposal(proposal.id) },
                        onViewProfile = { onProfileClick(member.id) },
                        onOpenChat = { onOpenChat(member.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoRequestCard(
    request: PhotoRequestItem,
    member: MemberProfile?,
    photoUnlocked: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onViewProfile: () -> Unit,
) {
    val displayTitle = if (request.incoming) {
        "${request.requesterName} requested your photos"
    } else {
        "Photo request sent to ${request.targetName}"
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewProfile)
            .testTag("photo_request_card_${request.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (request.incoming && request.status == PhotoRequestStatus.PENDING) 1.5.dp else 1.dp,
            color = if (request.incoming && request.status == PhotoRequestStatus.PENDING) QabiltooGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
        ),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (member != null) {
                    PrivacyAvatarCard(profile = member, photoUnlocked = photoUnlocked, size = 54.dp)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${if (request.incoming) "Received" else "Sent"} ${request.createdAt} · Status: ${request.status.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (request.incoming && request.status == PhotoRequestStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDecline,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("decline_photo_${request.id}"),
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Decline")
                    }
                    Button(
                        onClick = onAccept,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("accept_photo_${request.id}"),
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Accept")
                    }
                }
            } else if (!request.incoming && request.status == PhotoRequestStatus.ACCEPTED) {
                Button(
                    onClick = onViewProfile,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Unlocked Photos")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProposalCard(
    proposal: ProposalItem,
    member: MemberProfile,
    photoUnlocked: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onViewProfile: () -> Unit,
    onOpenChat: () -> Unit,
) {
    val isMutual = proposal.status == ProposalStatus.ACCEPTED
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewProfile)
            .testTag("proposal_card_${proposal.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isMutual) 1.5.dp else 1.dp,
            color = if (isMutual) QabiltooGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        ),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PrivacyAvatarCard(
                    profile = member,
                    photoUnlocked = photoUnlocked,
                    size = 64.dp,
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "${member.displayName}, ${member.age}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${member.profession} • ${member.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        VerificationBadgeChip(tier = member.tier)
                        ProfileManagementBadge(createdBy = member.createdBy)
                        StatusPill(status = proposal.status)
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = proposal.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${if (proposal.incoming) "Received" else "Sent"} ${proposal.sentAt} • Wali: ${member.waliRelation}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            when {
                isMutual -> {
                    Button(
                        onClick = onOpenChat,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("proposal_chat_${member.id}"),
                    ) {
                        Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Photos Unlocked • Open Halal Chat")
                    }
                }

                proposal.incoming && proposal.status == ProposalStatus.PENDING -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDecline,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("decline_${proposal.id}"),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Decline", maxLines = 1, softWrap = false)
                        }
                        Button(
                            onClick = onAccept,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("accept_${proposal.id}"),
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Accept & Unlock", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                else -> {
                    Text(
                        text = "Status: ${proposal.status.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(status: ProposalStatus) {
    val (bg, fg) = when (status) {
        ProposalStatus.ACCEPTED -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        ProposalStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        ProposalStatus.DECLINED -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(color = bg, shape = RoundedCornerShape(999.dp)) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HalalChatScreen(
    uiState: QabiltooUiState,
    onSelectThread: (String) -> Unit,
    onToggleWaliChaperone: () -> Unit,
    onSendMessage: (String, String) -> Unit,
    onGoToMatches: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val matchedProfiles = uiState.allDirectoryProfiles.filter { it.id in uiState.mutualMatchIds }
    val activeProfile = matchedProfiles.firstOrNull { it.id == uiState.activeChatProfileId }
        ?: matchedProfiles.firstOrNull()

    if (activeProfile == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Halal Chat Unlocks on Mutual Match",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Accept a proposal in Matches to unlock portraits and start a dignified, guardian-aware conversation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onGoToMatches,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("View Proposals")
                }
            }
        }
        return
    }

    val messages = uiState.activeChatMessages
    val listState = rememberLazyListState()
    var threadDraft by rememberSaveable(activeProfile.id) { mutableStateOf("") }
    var showAdabBanner by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(activeProfile.id, messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Halal Family Chat",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                ProfileManagementBadge(createdBy = activeProfile.createdBy)
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(matchedProfiles, key = { it.id }) { match ->
                    FilterChip(
                        selected = match.id == activeProfile.id,
                        onClick = { onSelectThread(match.id) },
                        leadingIcon = {
                            Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        label = { Text(match.displayName) },
                        modifier = Modifier.testTag("chat_thread_${match.id}"),
                    )
                }
            }

            if (showAdabBanner) {
                Surface(
                    color = QabiltooGold.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "A wali may review this conversation — write with adab and sincerity.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { showAdabBanner = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss reminder", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Diversity3,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column {
                            Text(
                                text = "Guardian-Aware Mode",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = if (uiState.waliChaperoneEnabled) {
                                    "Wali (${activeProfile.waliName}) included in transcript"
                                } else {
                                    "Direct mutual-match messaging (always respectful)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                            )
                        }
                    }
                    Switch(
                        checked = uiState.waliChaperoneEnabled,
                        onCheckedChange = { onToggleWaliChaperone() },
                        modifier = Modifier.testTag("wali_mode_switch"),
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(message = msg)
            }
        }

        // Dignified Halal Icebreakers
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(QabiltooContentData.CHAT_ICEBREAKERS) { prompt ->
                SuggestionChip(
                    onClick = { threadDraft = prompt },
                    label = {
                        Text(
                            text = prompt,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 220.dp),
                        )
                    },
                )
            }
        }

        Surface(
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = threadDraft,
                    onValueChange = { threadDraft = it },
                    placeholder = { Text("Write a respectful message...") },
                    shape = RoundedCornerShape(16.dp),
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input"),
                )
                FilledIconButton(
                    onClick = {
                        if (threadDraft.isNotBlank()) {
                            onSendMessage(activeProfile.id, threadDraft)
                            threadDraft = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_send_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromMe) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            color = if (message.fromMe) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surface
            },
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.fromMe) 18.dp else 4.dp,
                bottomEnd = if (message.fromMe) 4.dp else 18.dp,
            ),
            border = if (message.fromMe) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            modifier = Modifier.widthIn(max = 296.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.fromMe) Color.White else MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = message.timestamp,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (message.fromMe) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (message.waliVisible) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Wali visible",
                            tint = if (message.fromMe) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "Wali-aware",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = if (message.fromMe) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
