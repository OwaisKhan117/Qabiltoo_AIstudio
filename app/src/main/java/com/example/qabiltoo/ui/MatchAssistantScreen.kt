package com.example.qabiltoo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.qabiltoo.AdvancedFilterState
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.QabiltooUiState
import com.example.qabiltoo.ai.AiExtractedFilters
import com.example.qabiltoo.ai.AiProfileRecommendation
import com.example.qabiltoo.ai.AssistantMessageItem
import com.example.qabiltoo.ai.AssistantStatus
import com.example.qabiltoo.ai.MatchAssistantUiState
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold

import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchAssistantScreen(
    appState: QabiltooUiState,
    assistantState: MatchAssistantUiState,
    onDraftChange: (String) -> Unit,
    onSendKeywords: (String) -> Unit,
    onRetry: () -> Unit,
    onResetConversation: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onToggleShortlist: (String) -> Unit,
    onSendProposal: (String, String) -> Unit = { _, _ -> },
    onApplyFiltersToDiscover: (AdvancedFilterState, String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val listState = rememberLazyListState()
    val profilesById = remember(appState.allDirectoryProfiles) {
        appState.allDirectoryProfiles.associateBy { it.id }
    }
    var proposalTarget by remember { mutableStateOf<MemberProfile?>(null) }

    proposalTarget?.let { target ->
        SendProposalDialog(
            member = target,
            onDismiss = { proposalTarget = null },
            onConfirm = { note ->
                onSendProposal(target.id, note)
                proposalTarget = null
            },
        )
    }

    val starterKeywords = remember(appState.myProfile) {
        buildList {
            add("Suggest my best compatible Rishtas")
            val myCity = appState.myProfile?.city?.takeIf { it.isNotBlank() }
            val myMaslak = appState.myProfile?.maslak?.takeIf { it.isNotBlank() && it != "Prefer not to say" }
            if (myMaslak != null && myCity != null) {
                add("$myMaslak Rishta in $myCity")
            } else if (myCity != null) {
                add("Best matches in $myCity")
            }
            add("Practicing Doctor or Engineer in Mumbai")
            add("Deobandi family in Hyderabad or Delhi")
            add("Open to relocate · Business family")
            add("Elite Verified · Age 24-30")
        }.distinct().take(6)
    }

    val isThinking = assistantState.status is AssistantStatus.Thinking

    LaunchedEffect(assistantState.messages.size, assistantState.status) {
        val extraFooter = if (isThinking || assistantState.status is AssistantStatus.Error) 1 else 0
        val totalItems = 1 + assistantState.messages.size + extraFooter
        if (assistantState.messages.isNotEmpty() || extraFooter > 0) {
            listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .testTag("ai_matchmaker_screen"),
    ) {
        // 1. Emerald & Gold Header Bar
        Surface(
            color = QabiltooEmeraldDeep,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("ai_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(QabiltooGold.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = QabiltooGold,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ai_matchmaker_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.ai_matchmaker_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = QabiltooGold.copy(alpha = 0.92f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (assistantState.messages.isNotEmpty()) {
                    IconButton(
                        onClick = onResetConversation,
                        modifier = Modifier.testTag("ai_reset_chat_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = stringResource(R.string.cd_reset_assistant),
                            tint = Color.White,
                        )
                    }
                }
            }
        }

        // 2. Chat Timeline
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Welcome & Quick Keyword Chips Card
            item(key = "welcome_card") {
                AssistantWelcomeCard(
                    memberCount = appState.discoverProfiles.size,
                    starterKeywords = starterKeywords,
                    enabled = !isThinking,
                    onKeywordTap = onSendKeywords,
                )
            }

            items(assistantState.messages, key = { it.id }) { item ->
                when (item) {
                    is AssistantMessageItem.UserKeywords -> {
                        UserKeywordBubble(text = item.text)
                    }

                    is AssistantMessageItem.AiSuggestion -> {
                        AiSuggestionBubble(
                            item = item,
                            profilesById = profilesById,
                            appState = appState,
                            isThinking = isThinking,
                            onOpenProfile = onOpenProfile,
                            onToggleShortlist = onToggleShortlist,
                            onRequestProposal = { member -> proposalTarget = member },
                            onKeywordTap = onSendKeywords,
                            onApplyFiltersToDiscover = { extracted ->
                                val summary = extracted.summaryLabels().joinToString(" · ")
                                onApplyFiltersToDiscover(
                                    extracted.toAdvancedFilterState(appState.advancedFilters),
                                    summary,
                                )
                            },
                        )
                    }
                }
            }

            if (isThinking) {
                item(key = "thinking_indicator") {
                    AiThinkingCard()
                }
            }

            val errState = assistantState.status as? AssistantStatus.Error
            if (errState != null) {
                item(key = "error_card") {
                    AiErrorCard(
                        message = errState.message,
                        onRetry = onRetry,
                    )
                }
            }
        }

        // 3. Sticky Bottom Keyword Composer
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = assistantState.draftInput,
                    onValueChange = onDraftChange,
                    placeholder = {
                        Text(
                            text = "Keywords: maslak, city, job, age...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    singleLine = true,
                    enabled = !isThinking,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (assistantState.draftInput.isNotBlank() && !isThinking) {
                                onSendKeywords(assistantState.draftInput)
                            }
                        },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_keyword_input"),
                )

                val canSend = assistantState.draftInput.isNotBlank() && !isThinking
                Surface(
                    onClick = {
                        if (canSend) onSendKeywords(assistantState.draftInput)
                    },
                    enabled = canSend,
                    shape = CircleShape,
                    color = if (canSend) QabiltooEmerald else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(50.dp)
                        .testTag("ai_send_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.cd_send_message),
                            tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssistantWelcomeCard(
    memberCount: Int,
    starterKeywords: List<String>,
    enabled: Boolean,
    onKeywordTap: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(QabiltooEmeraldDeep, QabiltooEmerald)),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = QabiltooGold,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Assalamu Alaikum! Find your match effortlessly",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Searching across $memberCount verified Qabiltoo members",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Text(
                text = "Just enter simple keywords like maslak, city, profession, age range, or relocation preference — I will recommend the closest profiles and suggest helpful next steps.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text = "Try a quick keyword search:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                starterKeywords.forEachIndexed { idx, kw ->
                    KeywordSuggestionChip(
                        label = kw,
                        enabled = enabled,
                        testTag = "ai_starter_chip_$idx",
                        onClick = { onKeywordTap(kw) },
                    )
                }
            }
        }
    }
}

@Composable
private fun UserKeywordBubble(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        Surface(
            color = QabiltooEmerald,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = 20.dp,
                bottomEnd = 6.dp,
            ),
            modifier = Modifier.testTag("ai_user_bubble"),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiSuggestionBubble(
    item: AssistantMessageItem.AiSuggestion,
    profilesById: Map<String, MemberProfile>,
    appState: QabiltooUiState,
    isThinking: Boolean,
    onOpenProfile: (String) -> Unit,
    onToggleShortlist: (String) -> Unit,
    onRequestProposal: (MemberProfile) -> Unit,
    onKeywordTap: (String) -> Unit,
    onApplyFiltersToDiscover: (AiExtractedFilters) -> Unit,
) {
    val resolvedMatches = remember(item.recommendations, profilesById) {
        item.recommendations.mapNotNull { rec ->
            profilesById[rec.profileId]?.let { profile -> rec to profile }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_assistant_bubble"),
        shape = RoundedCornerShape(
            topStart = 6.dp,
            topEnd = 20.dp,
            bottomStart = 20.dp,
            bottomEnd = 20.dp,
        ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = QabiltooGold,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Matchmaker Suggestions",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Text(
                text = item.reply,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Recommended Profile Cards
            if (resolvedMatches.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    resolvedMatches.forEach { (rec, profile) ->
                        RecommendedMemberCard(
                            recommendation = rec,
                            profile = profile,
                            photoUnlocked = appState.isPhotoUnlocked(profile.id),
                            shortlisted = profile.id in appState.shortlistedIds,
                            proposalAlreadySent = appState.proposalFor(profile.id) != null,
                            onViewProfile = { onOpenProfile(profile.id) },
                            onToggleShortlist = { onToggleShortlist(profile.id) },
                            onSendProposalClick = { onRequestProposal(profile) },
                        )
                    }
                }
            }

            // 1-Tap Apply Filters to Discover
            val extracted = item.extractedFilters
            if (extracted != null && extracted.hasActiveFilter) {
                val filterSummary = extracted.summaryLabels().joinToString(" · ")
                OutlinedButton(
                    onClick = { onApplyFiltersToDiscover(extracted) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, QabiltooEmerald.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ai_apply_discover_filters"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.FilterList,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (filterSummary.isNotBlank()) {
                            "View in Discover: $filterSummary"
                        } else {
                            "Apply Filters to Discover"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Tappable Follow-Up Suggestions
            if (item.suggestedKeywords.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Suggested follow-ups:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item.suggestedKeywords.forEachIndexed { idx, kw ->
                            KeywordSuggestionChip(
                                label = kw,
                                enabled = !isThinking,
                                testTag = "ai_followup_chip_${item.id}_$idx",
                                onClick = { onKeywordTap(kw) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecommendedMemberCard(
    recommendation: AiProfileRecommendation,
    profile: MemberProfile,
    photoUnlocked: Boolean,
    shortlisted: Boolean,
    proposalAlreadySent: Boolean,
    onViewProfile: () -> Unit,
    onToggleShortlist: () -> Unit,
    onSendProposalClick: () -> Unit,
) {
    val maslakLabel = profile.maslak.takeIf { it.isNotBlank() && it != "Prefer not to say" }
    val subtitleLine = buildString {
        append("${profile.profession} · ${profile.city}, ${profile.country}")
        if (maslakLabel != null) append(" · $maslakLabel")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewProfile)
            .testTag("ai_recommended_card_${profile.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        ),
        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PrivacyAvatarCard(
                    profile = profile,
                    photoUnlocked = photoUnlocked,
                    size = 54.dp,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "${profile.displayName}, ${profile.age}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitleLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            color = QabiltooEmerald,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = "${recommendation.compatibilityScore}% Match",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        VerificationBadgeChip(tier = profile.tier)
                    }
                }
                IconButton(
                    onClick = onToggleShortlist,
                    modifier = Modifier.testTag("ai_shortlist_${profile.id}"),
                ) {
                    Icon(
                        imageVector = if (shortlisted) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (shortlisted) "Remove from shortlist" else "Save to shortlist",
                        tint = if (shortlisted) QabiltooGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                color = QabiltooEmerald.copy(alpha = 0.10f),
                shape = RoundedCornerShape(10.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = recommendation.highlightTag,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = recommendation.matchReason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onViewProfile,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_view_profile_${profile.id}"),
                ) {
                    Text(
                        text = "View Profile",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Button(
                    enabled = !proposalAlreadySent,
                    onClick = onSendProposalClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QabiltooEmerald,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1.1f)
                        .height(48.dp)
                        .testTag("ai_send_proposal_${profile.id}"),
                ) {
                    Icon(Icons.Filled.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (proposalAlreadySent) "Sent" else "Send Proposal",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun KeywordSuggestionChip(
    label: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.5f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
        )
    }
}

@Composable
private fun AiThinkingCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_thinking_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = QabiltooEmerald,
            )
            Text(
                text = "Finding your best matches across verified profiles...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AiErrorCard(
    message: String,
    onRetry: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_error_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Matchmaker AI Notice",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            OutlinedButton(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("ai_retry_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Retry")
            }
        }
    }
}
