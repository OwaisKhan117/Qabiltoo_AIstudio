package com.example.qabiltoo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt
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
import com.example.qabiltoo.WorldLocationData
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
    var showSearchBar by rememberSaveable { mutableStateOf(true) }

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
            containerColor = Color.White,
        ) {
            AdvancedFiltersSheetContent(
                current = af,
                enforcedDiscoverGender = uiState.enforcedDiscoverGender,
                onDismiss = { showFiltersSheet = false },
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
        // 1. Clean Brand Top Bar with Prominent AI Matchmaker CTA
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
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenMatchAssistant)
                        .testTag("discover_open_ai_matchmaker"),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = QabiltooEmerald,
                        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.75f)),
                        modifier = Modifier.height(40.dp),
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
                                text = "AI Rishta",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { showSearchBar = !showSearchBar },
                    modifier = Modifier.testTag("discover_toggle_search"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (showSearchBar || uiState.rawSearchQuery.isNotBlank()) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                        },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Nikah Forever search",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                BadgedBox(
                    badge = {
                        if (af.activeCount > 0) {
                            Badge(containerColor = QabiltooEmerald) {
                                Text(af.activeCount.toString())
                            }
                        }
                    },
                ) {
                    IconButton(
                        onClick = { showFiltersSheet = true },
                        modifier = Modifier.testTag("discover_open_filters_sheet"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ActionInterestRose,
                            modifier = Modifier.size(40.dp),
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
                }

                IconButton(
                    onClick = { onUpdateAdvancedFilters { it.copy(compactList = !it.compactList) } },
                    modifier = Modifier.testTag("discover_layout_toggle"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                        modifier = Modifier.size(40.dp),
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
        }

        // Branded "Nikah Forever" debounced search + sort strip
        AnimatedVisibility(visible = showSearchBar || uiState.rawSearchQuery.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Nikah Forever",
                        style = MaterialTheme.typography.labelLarge,
                        color = QabiltooEmerald,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("nikah_forever_search_brand"),
                    )
                    if (uiState.enforcedDiscoverGender != null) {
                        Text(
                            text = if (uiState.enforcedDiscoverGender == "female") "Showing Brides" else "Showing Grooms",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("discover_opposite_gender_badge"),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = uiState.rawSearchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = "Search your Nikah Forever...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.rawSearchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchChange("") },
                                    modifier = Modifier.testTag("discover_clear_search"),
                                ) {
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
                                    DiscoverSort.TRUST -> "Match"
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
        }

        // 2. Four Clearly Visible Discover Categories:
        //    1) Best Matches, 2) New Profiles, 3) Unlimited Profiles, 4) Shortlisted Profiles
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("discover_categories_row"),
        ) {
            items(DiscoverFilter.entries) { filter ->
                val selected = uiState.activeFilter == filter
                val pillLabel = when (filter) {
                    DiscoverFilter.BEST_MATCHES -> "Best Matches"
                    DiscoverFilter.NEW_PROFILES -> "New Profiles"
                    DiscoverFilter.UNLIMITED_PROFILES -> "Unlimited Profiles"
                    DiscoverFilter.SHORTLISTED -> if (uiState.shortlistedIds.isNotEmpty()) {
                        "Shortlisted (${uiState.shortlistedIds.size})"
                    } else {
                        "Shortlisted Profiles"
                    }
                }
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onFilterSelect(filter) }
                        .testTag("filter_${filter.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) ActivePillDark else MaterialTheme.colorScheme.surface,
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = pillLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        }

        // 3. Main Content Area — Full-Screen VerticalPager or Compact List
        if (uiState.isLoading && profiles.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Loading verified profiles...",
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
                                "No matches yet. Try widening your search."
                            },
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = if (uiState.activeFilter == DiscoverFilter.SHORTLISTED) {
                                "Tap the Shortlist button on any profile card to save them for your family."
                            } else {
                                "Search by name initial, city, profession, education, sect, or age range (e.g. 24-29), or reset filters."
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
                        compatibilityScore = uiState.compatibilityScoreFor(member),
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
                    val member = profiles.getOrNull(page) ?: return@VerticalPager
                    val photoUnlocked = uiState.isPhotoUnlocked(member.id)
                    val activeProposal = uiState.proposalFor(member.id)
                    FullScreenProfileCard(
                        profile = member,
                        pageIndex = page,
                        totalCount = profiles.size,
                        compatibilityScore = uiState.compatibilityScoreFor(member),
                        photoUnlocked = photoUnlocked,
                        shortlisted = member.id in uiState.shortlistedIds,
                        activeProposal = activeProposal,
                        onViewProfile = { onProfileClick(member.id) },
                        onToggleShortlist = { onToggleShortlist(member.id) },
                        onMessageClick = {
                            if (member.id in uiState.mutualMatchIds) {
                                onOpenChat(member.id)
                            } else {
                                proposalTarget = member
                            }
                        },
                        onInterestClick = {
                            when {
                                member.id in uiState.mutualMatchIds -> onOpenChat(member.id)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FullScreenProfileCard(
    profile: MemberProfile,
    pageIndex: Int,
    totalCount: Int,
    compatibilityScore: Int,
    photoUnlocked: Boolean,
    shortlisted: Boolean,
    activeProposal: ProposalItem?,
    onViewProfile: () -> Unit,
    onToggleShortlist: () -> Unit,
    onMessageClick: () -> Unit,
    onInterestClick: () -> Unit,
) {
    val photoRes = QabiltooSeedMembers.profileDrawableRes(profile.photoKey)
    val gallery = profile.photoGallery
    var selectedPhotoIndex by remember(profile.id) { mutableIntStateOf(0) }
    val activeDataUri = gallery.getOrNull(selectedPhotoIndex.coerceIn(0, (gallery.size - 1).coerceAtLeast(0)))

    val sectDetail = buildString {
        append(profile.sect.ifBlank { "Sunni" })
        val m = profile.maslak.takeIf { it.isNotBlank() && it != "Prefer not to say" }
        if (m != null) append("/$m")
    }
    val isMutualMatch = activeProposal?.status == ProposalStatus.ACCEPTED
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
        // Full-bleed portrait photo (supports uploaded multi-photo gallery or seed portrait)
        if (activeDataUri != null || photoRes != null) {
            MemberPhotoImage(
                photoSource = activeDataUri,
                fallbackDrawableRes = photoRes,
                contentDescription = if (photoUnlocked) {
                    "Portrait of ${profile.displayName}"
                } else {
                    stringResource(R.string.cd_locked_photo)
                },
                blurred = !photoUnlocked,
                modifier = Modifier.fillMaxSize(),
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

        // Deep bottom dark gradient scrim for crisp legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.24f),
                        0.28f to Color.Transparent,
                        0.50f to Color(0x550C100F),
                        0.72f to Color(0xCC0C100F),
                        1.0f to Color(0xF50A0D0C),
                    ),
                ),
        )

        // Top Bar Overlay: Verification + Match % + Counter & Photo switcher / Gallery badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FlowRow(
                modifier = Modifier.weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                VerificationBadgeChip(tier = profile.tier)
                ProfileManagementBadge(createdBy = profile.createdBy, darkSurface = true)
                Surface(
                    color = QabiltooEmerald.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.65f)),
                ) {
                    Text(
                        text = "$compatibilityScore% Match",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.42f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "${pageIndex + 1}/$totalCount",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    )
                }
            }

            IconButton(
                onClick = {
                    if (photoUnlocked && gallery.size > 1) {
                        selectedPhotoIndex = (selectedPhotoIndex + 1) % gallery.size
                    } else {
                        onViewProfile()
                    }
                },
                modifier = Modifier.testTag("view_profile_${profile.id}"),
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (photoUnlocked) Icons.Filled.PhotoLibrary else Icons.Filled.Lock,
                            contentDescription = if (photoUnlocked) "Cycle photos or view profile" else "Photos privacy-locked",
                            tint = if (photoUnlocked) Color.White else QabiltooGold,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }

        // Subtle Privacy Protection Badge when locked (Request Photo is available on Full Profile)
        if (!photoUnlocked) {
            Surface(
                color = Color.Black.copy(alpha = 0.44f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(start = 16.dp, end = 16.dp, bottom = 115.dp)
                    .testTag("discover_photo_locked_badge_${profile.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = QabiltooGold,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Photo privacy-protected",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
            }
        } else if (gallery.size > 1) {
            // Subtle photo pagination dots for multi-photo gallery
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 64.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                gallery.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .size(width = if (idx == selectedPhotoIndex) 20.dp else 7.dp, height = 7.dp)
                            .clip(CircleShape)
                            .background(if (idx == selectedPhotoIndex) QabiltooGold else Color.White.copy(alpha = 0.5f)),
                    )
                }
            }
        }

        // Bottom Profile Info + 3 Large Circular Action Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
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

                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onViewProfile),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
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
            }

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

            Text(
                text = "${profile.height} • ${profile.maritalStatus}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.76f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(6.dp))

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
                    icon = if (isMutualMatch) Icons.Filled.LockOpen else Icons.Filled.ChatBubble,
                    label = if (isMutualMatch) "Halal Chat" else "Message",
                    containerColor = ActionMessageBlue,
                    iconTint = Color.White,
                    borderColor = Color.White.copy(alpha = 0.20f),
                    testTag = "open_chat_${profile.id}",
                    onClick = onMessageClick,
                )

                FullscreenActionCircle(
                    icon = when {
                        proposalSent || isMutualMatch -> Icons.Filled.Check
                        else -> Icons.Filled.Favorite
                    },
                    label = when {
                        isMutualMatch -> "Matched"
                        proposalIncoming -> "Review"
                        proposalSent -> "Sent"
                        else -> "Interest"
                    },
                    containerColor = when {
                        isMutualMatch || proposalSent -> QabiltooEmerald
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
    compatibilityScore: Int,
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
                    text = "${profile.profession} · ${profile.city}, ${profile.country}",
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
                    ProfileManagementBadge(createdBy = profile.createdBy)
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = "$compatibilityScore% Match",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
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

private data class FilterPickerDialogState(
    val title: String,
    val selectedValue: String,
    val options: List<String>,
    val onPicked: (String) -> Unit,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdvancedFiltersSheetContent(
    current: AdvancedFilterState,
    enforcedDiscoverGender: String?,
    onDismiss: () -> Unit,
    onApply: (AdvancedFilterState) -> Unit,
    onReset: () -> Unit,
) {
    var draft by remember(current) { mutableStateOf(current) }
    var activePicker by remember { mutableStateOf<FilterPickerDialogState?>(null) }

    val stateOptions = remember(draft.country) {
        if (draft.country == "all") {
            QabiltooSeedMembers.STATE_NAMES
        } else {
            WorldLocationData.statesForCountry(draft.country)
        }
    }
    val cityOptions = remember(draft.country, draft.state) {
        when {
            draft.country != "all" && draft.state != "all" ->
                WorldLocationData.citiesFor(draft.country, draft.state)
            draft.country != "all" ->
                WorldLocationData.allCitiesForCountry(draft.country)
            draft.state != "all" ->
                QabiltooSeedMembers.citiesForState(draft.state)
            else ->
                QabiltooSeedMembers.ALL_21_MEMBERS
                    .asSequence()
                    .filter { it.role != "admin" }
                    .map { it.city }
                    .distinct()
                    .sorted()
                    .toList()
        }
    }

    activePicker?.let { picker ->
        SearchProfilesOptionDialog(
            title = picker.title,
            selectedValue = picker.selectedValue,
            options = picker.options,
            onSelect = { chosen ->
                picker.onPicked(chosen)
                activePicker = null
            },
            onDismiss = { activePicker = null },
        )
    }

    val minHeightLabels = WorldLocationData.formatHeightRangeEndpoint(draft.heightMinCm, isMin = true)
    val maxHeightLabels = WorldLocationData.formatHeightRangeEndpoint(draft.heightMaxCm, isMin = false)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 760.dp)
            .background(Color.White),
    ) {
        // Screenshot-aligned Top Header: <  Search Profiles   Reset
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("search_profiles_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Back",
                    tint = Color(0xFF111827),
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = "Search Profiles",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827),
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
                    .testTag("search_profiles_title"),
            )
            TextButton(
                onClick = onReset,
                modifier = Modifier.testTag("search_profiles_reset_button"),
            ) {
                Text(
                    text = "Reset",
                    color = ActionInterestRose,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Height Range Slider Card matching screenshot
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Height",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF374151),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = minHeightLabels.first,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827),
                            )
                            Text(
                                text = minHeightLabels.second,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF6B7280),
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = maxHeightLabels.first,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF111827),
                            )
                            Text(
                                text = maxHeightLabels.second,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF6B7280),
                            )
                        }
                    }
                    RangeSlider(
                        value = draft.heightMinCm.toFloat()..draft.heightMaxCm.toFloat(),
                        onValueChange = { range ->
                            val lo = range.start.roundToInt().coerceIn(137, 188)
                            val hi = range.endInclusive.roundToInt().coerceIn(lo, 188)
                            draft = draft.copy(heightMinCm = lo, heightMaxCm = hi)
                        },
                        valueRange = 137f..188f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = ActionInterestRose,
                            inactiveTrackColor = Color(0xFFE5E7EB),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_profiles_height_slider"),
                    )
                }
            }

            // Primary demographic cards (IMG_1239)
            SearchProfileFilterRowCard(
                title = "Marital Status",
                selectedValue = if (draft.maritalStatus == "all") "Open to all" else draft.maritalStatus,
                icon = Icons.Filled.FavoriteBorder,
                isCrownHighlighted = false,
                testTagName = "filter_row_marital_status",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Marital Status",
                        selectedValue = draft.maritalStatus,
                        options = QabiltooSeedMembers.MARITAL_STATUSES,
                        onPicked = { draft = draft.copy(maritalStatus = it) },
                    )
                },
            )

            SearchProfileFilterRowCard(
                title = "Mother Tongue",
                selectedValue = if (draft.motherTongue == "all") null else draft.motherTongue,
                icon = Icons.Filled.Translate,
                isCrownHighlighted = true,
                testTagName = "filter_row_mother_tongue",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Mother Tongue",
                        selectedValue = draft.motherTongue,
                        options = WorldLocationData.MOTHER_TONGUE_OPTIONS,
                        onPicked = { draft = draft.copy(motherTongue = it) },
                    )
                },
            )

            SearchProfileFilterRowCard(
                title = "Nationality",
                selectedValue = if (draft.nationality == "all") "Open to all" else draft.nationality,
                icon = Icons.Filled.Flag,
                isCrownHighlighted = false,
                testTagName = "filter_row_nationality",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Nationality",
                        selectedValue = draft.nationality,
                        options = WorldLocationData.NATIONALITY_OPTIONS,
                        onPicked = { draft = draft.copy(nationality = it) },
                    )
                },
            )

            SearchProfileFilterRowCard(
                title = "Ethnicity",
                selectedValue = if (draft.ethnicity == "all") null else draft.ethnicity,
                icon = Icons.Filled.Groups,
                isCrownHighlighted = true,
                testTagName = "filter_row_ethnicity",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Ethnicity",
                        selectedValue = draft.ethnicity,
                        options = WorldLocationData.ETHNICITY_OPTIONS,
                        onPicked = { draft = draft.copy(ethnicity = it) },
                    )
                },
            )

            // Community Section (IMG_1239 + IMG_1240)
            SearchSectionHeader("Community")

            SearchProfileFilterRowCard(
                title = "Sect",
                selectedValue = if (draft.sect == "all") "Open to all" else draft.sect,
                icon = Icons.Filled.NightsStay,
                isCrownHighlighted = false,
                testTagName = "filter_row_sect",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Sect",
                        selectedValue = draft.sect,
                        options = QabiltooSeedMembers.SECTS,
                        onPicked = { draft = draft.copy(sect = it) },
                    )
                },
            )

            SearchProfileFilterRowCard(
                title = "Caste",
                selectedValue = if (draft.caste == "all") "Open to all" else draft.caste,
                icon = Icons.Filled.NightsStay,
                isCrownHighlighted = false,
                testTagName = "filter_row_caste",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Caste",
                        selectedValue = draft.caste,
                        options = WorldLocationData.CASTE_OPTIONS,
                        onPicked = { draft = draft.copy(caste = it) },
                    )
                },
            )

            SearchProfileFilterRowCard(
                title = "Maslak",
                selectedValue = if (draft.maslak == "all") "Open to all" else draft.maslak,
                icon = Icons.Filled.MenuBook,
                isCrownHighlighted = false,
                testTagName = "filter_row_maslak",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Maslak / School of Thought",
                        selectedValue = draft.maslak,
                        options = QabiltooSeedMembers.MASLAK_OPTIONS.filter { it != "Other" },
                        onPicked = { draft = draft.copy(maslak = it) },
                    )
                },
            )

            SearchProfileFilterRowCard(
                title = "Namaz Commitment",
                selectedValue = if (draft.prayerHabit == "all") "Open to all" else draft.prayerHabit,
                icon = Icons.Filled.Mosque,
                isCrownHighlighted = false,
                testTagName = "filter_row_namaz",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Namaz Commitment",
                        selectedValue = draft.prayerHabit,
                        options = QabiltooSeedMembers.NAMAZ_OPTIONS,
                        onPicked = { draft = draft.copy(prayerHabit = it) },
                    )
                },
            )

            // Location Section (IMG_1240)
            SearchSectionHeader("Location")

            SearchProfileFilterRowCard(
                title = "Country",
                selectedValue = if (draft.country == "all") "Open to all" else draft.country,
                icon = Icons.Filled.Public,
                isCrownHighlighted = false,
                testTagName = "filter_country_picker",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Country",
                        selectedValue = draft.country,
                        options = WorldLocationData.countryNames,
                        onPicked = { chosen ->
                            draft = draft.copy(country = chosen, state = "all", city = "all")
                        },
                    )
                },
            )

            SearchProfileFilterRowCard(
                title = "State",
                selectedValue = if (draft.state == "all") "Open to all" else draft.state,
                icon = Icons.Filled.LocationOn,
                isCrownHighlighted = false,
                testTagName = "filter_state_picker",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "State",
                        selectedValue = draft.state,
                        options = stateOptions,
                        onPicked = { chosen ->
                            draft = draft.copy(state = chosen, city = "all")
                        },
                    )
                },
            )

            SearchProfileFilterRowCard(
                title = "City",
                selectedValue = if (draft.city == "all") null else draft.city,
                icon = Icons.Filled.LocationCity,
                isCrownHighlighted = true,
                testTagName = "filter_city_picker",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "City",
                        selectedValue = draft.city,
                        options = cityOptions,
                        onPicked = { chosen -> draft = draft.copy(city = chosen) },
                    )
                },
            )

            // Education & Income Section (IMG_1240)
            SearchSectionHeader("Education & Income")

            SearchProfileFilterRowCard(
                title = "Education",
                selectedValue = if (draft.educationFilter == "all") null else draft.educationFilter,
                icon = Icons.Filled.School,
                isCrownHighlighted = true,
                testTagName = "filter_row_education",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Education",
                        selectedValue = draft.educationFilter,
                        options = WorldLocationData.EDUCATION_FILTER_OPTIONS,
                        onPicked = { chosen -> draft = draft.copy(educationFilter = chosen) },
                    )
                },
            )

            SearchProfileFilterRowCard(
                title = "Annual Income",
                selectedValue = if (draft.income == "all") null else draft.income,
                icon = Icons.Filled.AccountBalanceWallet,
                isCrownHighlighted = true,
                testTagName = "filter_row_income",
                onClick = {
                    activePicker = FilterPickerDialogState(
                        title = "Annual Income",
                        selectedValue = draft.income,
                        options = QabiltooSeedMembers.INCOME_BRACKETS,
                        onPicked = { chosen -> draft = draft.copy(income = chosen) },
                    )
                },
            )

            // Additional Preferences Section
            SearchSectionHeader("Additional Preferences")

            if (enforcedDiscoverGender != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = QabiltooEmerald.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, QabiltooEmerald.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (enforcedDiscoverGender == "female") {
                            "Showing Bride (Female) profiles matched for your Groom account."
                        } else {
                            "Showing Groom (Male) profiles matched for your Bride account."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = QabiltooEmerald,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            } else {
                Text(
                    text = "Looking For",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF374151),
                    fontWeight = FontWeight.SemiBold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("all" to "All", "female" to "Brides", "male" to "Grooms").forEach { (key, label) ->
                        FilterChip(
                            selected = draft.gender == key,
                            onClick = { draft = draft.copy(gender = key) },
                            label = { Text(label) },
                        )
                    }
                }
            }

            Text(
                text = "Age Range",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF374151),
                fontWeight = FontWeight.SemiBold,
            )
            val agePresets = listOf(
                Triple(18, 75, "All Ages"),
                Triple(20, 26, "20–26"),
                Triple(24, 30, "24–30"),
                Triple(28, 36, "28–36"),
                Triple(35, 50, "35–50"),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                agePresets.forEach { (minA, maxA, label) ->
                    FilterChip(
                        selected = draft.ageMin == minA && draft.ageMax == maxA,
                        onClick = { draft = draft.copy(ageMin = minA, ageMax = maxA) },
                        label = { Text(label) },
                    )
                }
            }

            Text(
                text = "Verification Tier",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF374151),
                fontWeight = FontWeight.SemiBold,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf("all" to "Any", "GOLD" to "Elite Verified", "GREEN" to "Verified & Active", "BLUE" to "ID Verified")
                    .forEach { (key, label) ->
                        FilterChip(
                            selected = draft.verificationTier == key,
                            onClick = { draft = draft.copy(verificationTier = key) },
                            label = { Text(label) },
                        )
                    }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Only show members open to relocate",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF1F2937),
                )
                Switch(
                    checked = draft.relocateOnly,
                    onCheckedChange = { draft = draft.copy(relocateOnly = it) },
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Sticky Bottom Rose Pill CTA matching IMG_1239 / IMG_1240
        HorizontalDivider(color = Color(0xFFF3F4F6))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            Button(
                onClick = { onApply(draft) },
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ActionInterestRose,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("apply_search_profiles_button"),
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Search Profiles",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun SearchSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF111827),
        modifier = Modifier.padding(top = 6.dp),
    )
}

@Composable
private fun SearchProfileFilterRowCard(
    title: String,
    selectedValue: String?,
    icon: ImageVector,
    isCrownHighlighted: Boolean,
    testTagName: String,
    onClick: () -> Unit,
) {
    val cardBorderColor = if (isCrownHighlighted) Color(0xFFE8C97A) else Color(0xFFE5E7EB)
    val cardModifier = Modifier
        .fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .then(
            if (isCrownHighlighted) {
                Modifier.background(
                    Brush.horizontalGradient(listOf(Color.White, Color(0xFFFFF6DC))),
                )
            } else {
                Modifier.background(Color.White)
            },
        )
        .border(1.dp, cardBorderColor, RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTagName)

    Row(
        modifier = cardModifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (isCrownHighlighted) Color.White else Color(0xFFF3F4F6))
                .then(
                    if (isCrownHighlighted) {
                        Modifier.border(1.dp, Color(0xFFE0BA58), CircleShape)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isCrownHighlighted) Color(0xFF9E7316) else Color(0xFF4B5563),
                modifier = Modifier.size(20.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827),
            )
            if (!selectedValue.isNullOrBlank()) {
                Text(
                    text = selectedValue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF374151),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (isCrownHighlighted) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD4A741)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = "Unlimited Filter",
                    tint = Color(0xFF3F2B00),
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = Color(0xFF374151),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun SearchProfilesOptionDialog(
    title: String,
    selectedValue: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var search by remember(title) { mutableStateOf("") }
    val filteredOptions = remember(search, options) {
        if (search.isBlank()) {
            options
        } else {
            options.filter { it.contains(search.trim(), ignoreCase = true) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (options.size > 8) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search $title...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    item {
                        val isOpen = selectedValue == "all"
                        Surface(
                            onClick = { onSelect("all") },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isOpen) ActionInterestRose.copy(alpha = 0.1f) else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Open to all",
                                    fontWeight = if (isOpen) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isOpen) ActionInterestRose else MaterialTheme.colorScheme.onSurface,
                                )
                                if (isOpen) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = ActionInterestRose,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                    items(filteredOptions) { option ->
                        val isSelected = selectedValue.equals(option, ignoreCase = true)
                        Surface(
                            onClick = { onSelect(option) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) ActionInterestRose.copy(alpha = 0.1f) else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = option,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) ActionInterestRose else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = ActionInterestRose,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
    )
}

@Composable
fun SendProposalDialog(
    member: MemberProfile,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        SendProposalCardContent(
            member = member,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
        )
    }
}

@Composable
fun SendProposalCardContent(
    member: MemberProfile,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var note by remember(member.id) {
        mutableStateOf(
            "Assalamu Alaikum ${member.displayName}, our families share similar values around deen and nikah. Would you and your ${member.waliRelation.lowercase()} be open to an introduction?",
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        shadowElevation = 16.dp,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 560.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Send Proposal to ${member.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_send_proposal_dialog"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close proposal dialog",
                    )
                }
            }

            Proposal3DEmblemHeader(memberDisplayName = member.displayName)

            Text(
                text = "Write a respectful salam & family note. Portraits remain locked until mutual acceptance or photo approval.",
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val trimmed = note.trim()
                        if (trimmed.length < 5) {
                            validationError = "Please enter at least 5 characters."
                        } else {
                            onConfirm(trimmed)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("confirm_send_proposal_button"),
                ) {
                    Text("Send Proposal")
                }
            }
        }
    }
}
