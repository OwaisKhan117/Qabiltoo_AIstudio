package com.example.qabiltoo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.qabiltoo.AdvancedFilterState
import com.example.qabiltoo.DiscoverFilter
import com.example.qabiltoo.DiscoverSort
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.ProposalItem
import com.example.qabiltoo.ProposalStatus
import com.example.qabiltoo.QabiltooSeedMembers
import com.example.qabiltoo.QabiltooUiState
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooGold

private val ActionMessageBlue = Color(0xFF5B73E8)
private val ActionInterestRose = Color(0xFFE11D48)
private val ActionShortlistDark = Color(0xFF1A1D1E)
private val OnlineStatusGreen = Color(0xFF22C55E)
private val ActivePillDark = Color(0xFF141817)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    uiState: QabiltooUiState,
    onSearchChange: (String) -> Unit,
    onFilterSelect: (DiscoverFilter) -> Unit,
    onUpdateAdvancedFilters: ((AdvancedFilterState) -> AdvancedFilterState) -> Unit,
    onResetAllFilters: () -> Unit,
    onToggleShortlist: (String) -> Unit,
    onProfileClick: (String) -> Unit,
    onSendProposal: (String, String) -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenMatchAssistant: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val profiles = uiState.filteredProfiles
    val af = uiState.advancedFilters
    var proposalTarget by remember { mutableStateOf<MemberProfile?>(null) }
    var showFiltersSheet by remember { mutableStateOf(false) }
    var showSearchBar by rememberSaveable { mutableStateOf(false) }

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

    if (showFiltersSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFiltersSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            AdvancedFiltersSheetContent(
                current = af,
                onApply = { next ->
                    onUpdateAdvancedFilters { next }
                    showFiltersSheet = false
                },
                onReset = {
                    onResetAllFilters()
                    showFiltersSheet = false
                },
            )
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        // 1. Clean Brand Top Bar (matching Nikah Forever layout with official Qabiltoo rings wordmark)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QabiltooBrandWordmark(
                dark = false,
                fontSize = 23.sp,
                modifier = Modifier
                    .weight(1f)
                    .testTag("discover_brand_wordmark"),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // AI Matchmaker pill button
                Surface(
                    onClick = onOpenMatchAssistant,
                    shape = RoundedCornerShape(999.dp),
                    color = QabiltooEmerald,
                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("discover_open_ai_matchmaker"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_ai_matchmaker),
                            tint = QabiltooGold,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "AI Match",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                // Search toggle circle
                Surface(
                    onClick = { showSearchBar = !showSearchBar },
                    shape = CircleShape,
                    color = if (showSearchBar || uiState.searchQuery.isNotBlank()) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("discover_toggle_search"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search profiles",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Filters circular button (rose accent like screenshot's top-right icon when active)
                BadgedBox(
                    badge = {
                        if (af.activeCount > 0) {
                            Badge(containerColor = QabiltooEmerald) {
                                Text(af.activeCount.toString())
                            }
                        }
                    },
                ) {
                    Surface(
                        onClick = { showFiltersSheet = true },
                        shape = CircleShape,
                        color = ActionInterestRose,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("discover_open_filters_sheet"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = stringResource(R.string.cd_filter),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Deck / Compact List toggle circle
                Surface(
                    onClick = { onUpdateAdvancedFilters { it.copy(compactList = !it.compactList) } },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("discover_layout_toggle"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (af.compactList) Icons.Filled.Style else Icons.AutoMirrored.Filled.ViewList,
                            contentDescription = if (af.compactList) "Switch to full-screen cards" else "Switch to compact list",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Optional expandable search + sort strip
        AnimatedVisibility(visible = showSearchBar || uiState.searchQuery.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search name, city, profession, maslak...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_close))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("discover_search_input"),
                )
                Surface(
                    onClick = {
                        val entries = DiscoverSort.entries
                        val nextSort = entries[(entries.indexOf(af.sortBy) + 1) % entries.size]
                        onUpdateAdvancedFilters { it.copy(sortBy = nextSort) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("discover_sort_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort", modifier = Modifier.size(18.dp))
                        Text(
                            text = when (af.sortBy) {
                                DiscoverSort.TRUST -> "Trust"
                                DiscoverSort.RECENT -> "New"
                                DiscoverSort.AGE_ASC -> "Age ↑"
                                DiscoverSort.AGE_DESC -> "Age ↓"
                            },
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }

        // 2. Pill Segment Tabs ("Matches", "Premium", "Verified", "Wali", "Shortlisted"...)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(DiscoverFilter.entries) { filter ->
                val selected = uiState.activeFilter == filter
                val pillLabel = when (filter) {
                    DiscoverFilter.ALL -> "Matches"
                    DiscoverFilter.GOLD_VERIFIED -> "Premium"
                    DiscoverFilter.GREEN_VERIFIED -> "Verified"
                    DiscoverFilter.WALI_INVOLVED -> "Wali Active"
                    DiscoverFilter.OPEN_TO_RELOCATE -> "Relocate"
                    DiscoverFilter.NEVER_MARRIED -> "Never Married"
                    DiscoverFilter.SHORTLISTED -> if (uiState.shortlistedIds.isNotEmpty()) {
                        "Shortlisted (${uiState.shortlistedIds.size})"
                    } else {
                        "Shortlisted"
                    }
                }
                Surface(
                    onClick = { onFilterSelect(filter) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) ActivePillDark else MaterialTheme.colorScheme.surface,
                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
                ) {
                    Text(
                        text = pillLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    )
                }
            }
        }

        // 3. Main Content Area — Full-Screen VerticalPager (1 profile fills entire viewport!) or Compact List
        if (uiState.isLoading && profiles.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Syncing verified profiles from Firestore...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (profiles.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(22.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (uiState.activeFilter == DiscoverFilter.SHORTLISTED) {
                                "No shortlisted profiles yet"
                            } else {
                                "No matching profiles"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (uiState.activeFilter == DiscoverFilter.SHORTLISTED) {
                                "Tap the Shortlist button on any profile card to save them for your family."
                            } else {
                                "Try clearing your search or resetting your filters."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = onResetAllFilters,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("discover_reset_filters_button"),
                            ) {
                                Text("Reset Filters", maxLines = 1, softWrap = false)
                            }
                            Button(
                                onClick = onOpenMatchAssistant,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("discover_empty_ai_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ask AI", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        } else if (af.compactList) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(profiles, key = { it.id }) { member ->
                    CompactMemberRow(
                        profile = member,
                        photoUnlocked = uiState.isPhotoUnlocked(member.id),
                        shortlisted = member.id in uiState.shortlistedIds,
                        onToggleShortlist = { onToggleShortlist(member.id) },
                        onViewProfile = { onProfileClick(member.id) },
                    )
                }
            }
        } else {
            androidx.compose.runtime.key(uiState.activeFilter, uiState.searchQuery, af) {
                val pagerState = rememberPagerState(pageCount = { profiles.size })
                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("discover_fullscreen_pager"),
                ) { page ->
                    val member = profiles[page]
                    val photoUnlocked = uiState.isPhotoUnlocked(member.id)
                    val activeProposal = uiState.proposalFor(member.id)
                    FullScreenProfileCard(
                        profile = member,
                        pageIndex = page,
                        totalCount = profiles.size,
                        photoUnlocked = photoUnlocked,
                        shortlisted = member.id in uiState.shortlistedIds,
                        activeProposal = activeProposal,
                        onViewProfile = { onProfileClick(member.id) },
                        onToggleShortlist = { onToggleShortlist(member.id) },
                        onMessageClick = {
                            if (photoUnlocked) {
                                onOpenChat(member.id)
                            } else {
                                proposalTarget = member
                            }
                        },
                        onInterestClick = {
                            when {
                                photoUnlocked -> onOpenChat(member.id)
                                activeProposal != null && activeProposal.incoming && activeProposal.status == ProposalStatus.PENDING -> {
                                    onProfileClick(member.id)
                                }
                                activeProposal != null && activeProposal.status == ProposalStatus.PENDING -> {
                                    onProfileClick(member.id)
                                }
                                else -> proposalTarget = member
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FullScreenProfileCard(
    profile: MemberProfile,
    pageIndex: Int,
    totalCount: Int,
    photoUnlocked: Boolean,
    shortlisted: Boolean,
    activeProposal: ProposalItem?,
    onViewProfile: () -> Unit,
    onToggleShortlist: () -> Unit,
    onMessageClick: () -> Unit,
    onInterestClick: () -> Unit,
) {
    val photoRes = QabiltooSeedMembers.profileDrawableRes(profile.photoKey)
    val sectDetail = buildString {
        append(profile.sect.ifBlank { "Sunni" })
        val m = profile.maslak.takeIf { it.isNotBlank() && it != "Prefer not to say" }
        if (m != null) append("/$m")
    }
    val proposalSent = activeProposal != null && !activeProposal.incoming && activeProposal.status == ProposalStatus.PENDING
    val proposalIncoming = activeProposal != null && activeProposal.incoming && activeProposal.status == ProposalStatus.PENDING

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(profile.avatarAccent, profile.avatarSecondary, Color(0xFF0E1312)),
                ),
            )
            .clickable(onClick = onViewProfile)
            .testTag("member_card_${profile.id}"),
    ) {
        // Full-bleed portrait photo or Islamic geometric fallback
        if (photoRes != null) {
            Image(
                painter = painterResource(id = photoRes),
                contentDescription = if (photoUnlocked) {
                    "Portrait of ${profile.displayName}"
                } else {
                    stringResource(R.string.cd_locked_photo)
                },
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (photoUnlocked) Modifier else Modifier.blur(18.dp)),
            )
            if (!photoUnlocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0A1D18).copy(alpha = 0.24f)),
                )
            }
        } else {
            IslamicGeometricPattern(
                modifier = Modifier.fillMaxSize(),
                lineColor = Color.White.copy(alpha = 0.14f),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 110.dp)
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.5.dp, QabiltooGold.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = profile.initials,
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        // Deep bottom dark gradient scrim (matches Nikah Forever screenshot legibility)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.22f),
                        0.28f to Color.Transparent,
                        0.50f to Color(0x550C100F),
                        0.72f to Color(0xCC0C100F),
                        1.0f to Color(0xF50A0D0C),
                    ),
                ),
        )

        // Top Bar Overlay: Verification + Deck Counter (left) & Gallery/Privacy Badge (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VerificationBadgeChip(tier = profile.tier)
                Surface(
                    color = Color.Black.copy(alpha = 0.42f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "${pageIndex + 1} / $totalCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            // Top-right circular photo/privacy badge (matching screenshot's circular gallery button)
            Surface(
                onClick = onViewProfile,
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.36f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                modifier = Modifier
                    .size(40.dp)
                    .testTag("view_profile_${profile.id}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (photoUnlocked) Icons.Filled.PhotoLibrary else Icons.Filled.Lock,
                        contentDescription = if (photoUnlocked) "View unlocked profile" else "Photos privacy-locked — view full profile",
                        tint = if (photoUnlocked) Color.White else QabiltooGold,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }

        // Center subtle privacy pill when blurred (keeps modesty messaging crystal clear)
        if (!photoUnlocked) {
            Surface(
                color = Color.Black.copy(alpha = 0.44f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(start = 16.dp, end = 16.dp, bottom = 120.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = QabiltooGold,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Photo blurred · Unlocks on mutual match",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Bottom Profile Info + 3 Large Circular Action Buttons (exact Nikah Forever hierarchy)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Online / Active status + Full Profile link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(OnlineStatusGreen)
                            .border(1.5.dp, Color.White, CircleShape),
                    )
                    Text(
                        text = if (profile.waliActive) "Online · Wali Endorsed" else "Online · Trust ${profile.trustScore}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    onClick = onViewProfile,
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "Full Profile ›",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            // Bold Name, Age
            Text(
                text = "${profile.displayName}, ${profile.age}",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 31.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            // Profession • City, Country • Sect/Maslak
            Text(
                text = "${profile.profession} • ${profile.city}, ${profile.country} • $sectDetail",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = Color.White.copy(alpha = 0.94f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            // Secondary quick details (height • marital • namaz)
            Text(
                text = "${profile.height} • ${profile.maritalStatus} • ${profile.prayerHabit}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.76f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(6.dp))

            // 3 Large Circular Action Buttons: Shortlist | Message | Interest
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FullscreenActionCircle(
                    icon = if (shortlisted) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    label = if (shortlisted) "Shortlisted" else "Shortlist",
                    containerColor = ActionShortlistDark.copy(alpha = 0.88f),
                    iconTint = if (shortlisted) QabiltooGold else Color.White,
                    borderColor = if (shortlisted) QabiltooGold.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.25f),
                    testTag = "shortlist_${profile.id}",
                    onClick = onToggleShortlist,
                )

                FullscreenActionCircle(
                    icon = if (photoUnlocked) Icons.Filled.LockOpen else Icons.Filled.ChatBubble,
                    label = if (photoUnlocked) "Halal Chat" else "Message",
                    containerColor = ActionMessageBlue,
                    iconTint = Color.White,
                    borderColor = Color.White.copy(alpha = 0.20f),
                    testTag = "open_chat_${profile.id}",
                    onClick = onMessageClick,
                )

                FullscreenActionCircle(
                    icon = when {
                        proposalSent || photoUnlocked -> Icons.Filled.Check
                        else -> Icons.Filled.Favorite
                    },
                    label = when {
                        photoUnlocked -> "Matched"
                        proposalIncoming -> "Review"
                        proposalSent -> "Sent"
                        else -> "Interest"
                    },
                    containerColor = when {
                        photoUnlocked || proposalSent -> QabiltooEmerald
                        else -> ActionInterestRose
                    },
                    iconTint = Color.White,
                    borderColor = Color.White.copy(alpha = 0.20f),
                    testTag = "send_proposal_${profile.id}",
                    onClick = onInterestClick,
                )
            }

            if (pageIndex < totalCount - 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowUp,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Swipe up for next profile",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.55f),
                    )
                }
            }
        }
    }
}

@Composable
private fun FullscreenActionCircle(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    iconTint: Color,
    borderColor: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = containerColor,
            border = BorderStroke(1.5.dp, borderColor),
            shadowElevation = 6.dp,
            modifier = Modifier
                .size(60.dp)
                .testTag(testTag),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactMemberRow(
    profile: MemberProfile,
    photoUnlocked: Boolean,
    shortlisted: Boolean,
    onToggleShortlist: () -> Unit,
    onViewProfile: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewProfile)
            .testTag("compact_member_${profile.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PrivacyAvatarCard(profile = profile, photoUnlocked = photoUnlocked, size = 58.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${profile.displayName}, ${profile.age} · ${profile.height}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${profile.profession} · ${profile.city}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    VerificationBadgeChip(tier = profile.tier)
                    TrustScorePill(score = profile.trustScore)
                }
            }
            IconButton(
                onClick = onToggleShortlist,
                modifier = Modifier.testTag("shortlist_${profile.id}"),
            ) {
                Icon(
                    imageVector = if (shortlisted) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = if (shortlisted) "Remove from shortlist" else "Add to shortlist",
                    tint = if (shortlisted) QabiltooGold else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AdvancedFiltersSheetContent(
    current: AdvancedFilterState,
    onApply: (AdvancedFilterState) -> Unit,
    onReset: () -> Unit,
) {
    var draft by remember(current) { mutableStateOf(current) }
    val stateCities = remember(draft.state) {
        if (draft.state == "all") emptyList() else QabiltooSeedMembers.citiesForState(draft.state)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = "Filter Profiles", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onReset) { Text("Reset All") }
        }

        // Gender
        FilterGroupTitle("Looking For")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to "All", "female" to "Brides", "male" to "Grooms").forEach { (key, label) ->
                FilterChip(
                    selected = draft.gender == key,
                    onClick = { draft = draft.copy(gender = key) },
                    label = { Text(label) },
                )
            }
        }

        // Age Range
        FilterGroupTitle("Age Range")
        val agePresets = listOf(
            Triple(18, 75, "All Ages"),
            Triple(20, 26, "20–26"),
            Triple(24, 30, "24–30"),
            Triple(28, 36, "28–36"),
            Triple(35, 50, "35–50"),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(agePresets) { (minA, maxA, label) ->
                FilterChip(
                    selected = draft.ageMin == minA && draft.ageMax == maxA,
                    onClick = { draft = draft.copy(ageMin = minA, ageMax = maxA) },
                    label = { Text(label) },
                )
            }
        }

        // State
        FilterGroupTitle("State / Region")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item {
                FilterChip(
                    selected = draft.state == "all",
                    onClick = { draft = draft.copy(state = "all", city = "all") },
                    label = { Text("All States") },
                )
            }
            items(QabiltooSeedMembers.STATE_NAMES) { st ->
                FilterChip(
                    selected = draft.state == st,
                    onClick = { draft = draft.copy(state = st, city = "all") },
                    label = { Text(st) },
                )
            }
        }

        // City (cascading)
        if (stateCities.isNotEmpty()) {
            FilterGroupTitle("City in ${draft.state}")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = draft.city == "all",
                        onClick = { draft = draft.copy(city = "all") },
                        label = { Text("All Cities") },
                    )
                }
                items(stateCities) { c ->
                    FilterChip(
                        selected = draft.city == c,
                        onClick = { draft = draft.copy(city = c) },
                        label = { Text(c) },
                    )
                }
            }
        }

        // Marital Status
        FilterGroupTitle("Marital Status")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = draft.maritalStatus == "all",
                    onClick = { draft = draft.copy(maritalStatus = "all") },
                    label = { Text("Any") },
                )
            }
            items(QabiltooSeedMembers.MARITAL_STATUSES) { status ->
                FilterChip(
                    selected = draft.maritalStatus == status,
                    onClick = { draft = draft.copy(maritalStatus = status) },
                    label = { Text(status) },
                )
            }
        }

        // Sect
        FilterGroupTitle("Sect")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = draft.sect == "all",
                    onClick = { draft = draft.copy(sect = "all") },
                    label = { Text("Any") },
                )
            }
            items(QabiltooSeedMembers.SECTS) { s ->
                FilterChip(
                    selected = draft.sect == s,
                    onClick = { draft = draft.copy(sect = s) },
                    label = { Text(s) },
                )
            }
        }

        // Maslak
        FilterGroupTitle("Maslak / School of Thought")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = draft.maslak == "all",
                    onClick = { draft = draft.copy(maslak = "all") },
                    label = { Text("Any") },
                )
            }
            items(QabiltooSeedMembers.MASLAK_OPTIONS.filter { it != "Other" }) { m ->
                FilterChip(
                    selected = draft.maslak == m,
                    onClick = { draft = draft.copy(maslak = m) },
                    label = { Text(m) },
                )
            }
        }

        // Income Bracket
        FilterGroupTitle("Annual Income")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = draft.income == "all",
                    onClick = { draft = draft.copy(income = "all") },
                    label = { Text("Any") },
                )
            }
            items(QabiltooSeedMembers.INCOME_BRACKETS) { inc ->
                FilterChip(
                    selected = draft.income == inc,
                    onClick = { draft = draft.copy(income = inc) },
                    label = { Text(inc) },
                )
            }
        }

        // Verification Tier
        FilterGroupTitle("Verification Tier")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to "Any", "GOLD" to "Gold (Premium)", "GREEN" to "Green (Verified)", "BLUE" to "Blue (ID Checked)")
                .forEach { (key, label) ->
                    item {
                        FilterChip(
                            selected = draft.verificationTier == key,
                            onClick = { draft = draft.copy(verificationTier = key) },
                            label = { Text(label) },
                        )
                    }
                }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Only show members open to relocate", style = MaterialTheme.typography.bodyMedium)
            Switch(
                checked = draft.relocateOnly,
                onCheckedChange = { draft = draft.copy(relocateOnly = it) },
            )
        }

        Button(
            onClick = { onApply(draft) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("apply_advanced_filters_button"),
        ) {
            Text("Apply Filters")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun FilterGroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
    )
}

@Composable
fun SendProposalDialog(
    member: MemberProfile,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var note by remember(member.id) {
        mutableStateOf(
            "Assalamu Alaikum ${member.displayName}, our families share similar values around deen and nikah. Would you and your ${member.waliRelation.lowercase()} be open to an introduction?",
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Send Proposal to ${member.displayName}",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Write a respectful salam & family note. Portraits remain locked until mutual acceptance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        note = it.take(600)
                        validationError = null
                    },
                    label = { Text("Introduction Note") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("proposal_note_input"),
                )
                validationError?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = note.trim()
                    if (trimmed.length < 5) {
                        validationError = "Please enter at least 5 characters."
                    } else {
                        onConfirm(trimmed)
                    }
                },
                modifier = Modifier.testTag("confirm_send_proposal_button"),
            ) {
                Text("Send Proposal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
