package com.example.qabiltoo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.qabiltoo.AdvancedFilterState
import com.example.qabiltoo.DiscoverFilter
import com.example.qabiltoo.DiscoverSort
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.ProposalItem
import com.example.qabiltoo.ProposalStatus
import com.example.qabiltoo.QabiltooSeedMembers
import com.example.qabiltoo.QabiltooUiState
import com.example.ui.theme.QabiltooGold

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
    modifier: Modifier = Modifier,
) {
    val profiles = uiState.filteredProfiles
    val curated = uiState.curatedMatches
    val af = uiState.advancedFilters
    var proposalTarget by remember { mutableStateOf<MemberProfile?>(null) }
    var showFiltersSheet by remember { mutableStateOf(false) }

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

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Discover Verified Members",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Photos stay privacy-locked until mutual proposal acceptance.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search name, city, profession, maslak...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.cd_filter),
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_close),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input"),
                )

                // Advanced Filters + Sort + View Mode Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { showFiltersSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("discover_open_filters_sheet"),
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (af.activeCount > 0) "Filters (${af.activeCount})" else "Filters",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val entries = DiscoverSort.entries
                            val nextSort = entries[(entries.indexOf(af.sortBy) + 1) % entries.size]
                            onUpdateAdvancedFilters { it.copy(sortBy = nextSort) }
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("discover_sort_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = af.sortBy.label,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    IconButton(
                        onClick = { onUpdateAdvancedFilters { it.copy(compactList = !it.compactList) } },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("discover_layout_toggle"),
                    ) {
                        Icon(
                            imageVector = if (af.compactList) Icons.Filled.GridView else Icons.AutoMirrored.Filled.ViewList,
                            contentDescription = if (af.compactList) "Switch to detailed cards" else "Switch to compact list",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DiscoverFilter.entries) { filter ->
                        val label = if (filter == DiscoverFilter.SHORTLISTED && uiState.shortlistedIds.isNotEmpty()) {
                            "${filter.label} (${uiState.shortlistedIds.size})"
                        } else {
                            filter.label
                        }
                        FilterChip(
                            selected = uiState.activeFilter == filter,
                            onClick = { onFilterSelect(filter) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
                        )
                    }
                }

                SampleDataBanner(
                    text = "Qabiltoo Directory • ${uiState.discoverProfiles.size} verified members • ${profiles.size} matching • Last names masked",
                )
            }
        }

        // Curated "Today's Matches" horizontal strip (shown when no narrow search/filter is active)
        if (curated.isNotEmpty() && uiState.searchQuery.isBlank() && uiState.activeFilter == DiscoverFilter.ALL && af.activeCount == 0) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Today's Curated Matches",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Highest-trust verified profiles selected for your family",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(curated, key = { "curated_${it.id}" }) { member ->
                            CuratedMatchMiniCard(
                                profile = member,
                                photoUnlocked = uiState.isPhotoUnlocked(member.id),
                                onClick = { onProfileClick(member.id) },
                            )
                        }
                    }
                }
            }
        }

        if (uiState.isLoading && profiles.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text(
                        text = "Syncing verified profiles from Firestore...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            }
        } else if (profiles.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (uiState.activeFilter == DiscoverFilter.SHORTLISTED) {
                                "No shortlisted profiles yet"
                            } else {
                                "No matching profiles"
                            },
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (uiState.activeFilter == DiscoverFilter.SHORTLISTED) {
                                "Tap the bookmark icon on any member card to save them to your family shortlist."
                            } else {
                                "Try clearing your search or resetting your advanced filters."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedButton(
                            onClick = onResetAllFilters,
                            modifier = Modifier.testTag("discover_reset_filters_button"),
                        ) {
                            Text("Reset All Filters")
                        }
                    }
                }
            }
        } else {
            items(profiles, key = { it.id }) { member ->
                if (af.compactList) {
                    CompactMemberRow(
                        profile = member,
                        photoUnlocked = uiState.isPhotoUnlocked(member.id),
                        shortlisted = member.id in uiState.shortlistedIds,
                        onToggleShortlist = { onToggleShortlist(member.id) },
                        onViewProfile = { onProfileClick(member.id) },
                    )
                } else {
                    DiscoverMemberCard(
                        profile = member,
                        photoUnlocked = uiState.isPhotoUnlocked(member.id),
                        shortlisted = member.id in uiState.shortlistedIds,
                        activeProposal = uiState.proposalFor(member.id),
                        onToggleShortlist = { onToggleShortlist(member.id) },
                        onViewProfile = { onProfileClick(member.id) },
                        onSendProposal = { proposalTarget = member },
                        onOpenChat = { onOpenChat(member.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CuratedMatchMiniCard(
    profile: MemberProfile,
    photoUnlocked: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .width(168.dp)
            .clickable(onClick = onClick)
            .testTag("curated_card_${profile.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PrivacyAvatarCard(
                profile = profile,
                photoUnlocked = photoUnlocked,
                size = 64.dp,
            )
            Text(
                text = "${profile.displayName}, ${profile.age}",
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = profile.profession,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = profile.city,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            TrustScorePill(score = profile.trustScore)
        }
    }
}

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
            PrivacyAvatarCard(profile = profile, photoUnlocked = photoUnlocked, size = 56.dp)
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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

@Composable
private fun DiscoverMemberCard(
    profile: MemberProfile,
    photoUnlocked: Boolean,
    shortlisted: Boolean,
    activeProposal: ProposalItem?,
    onToggleShortlist: () -> Unit,
    onViewProfile: () -> Unit,
    onSendProposal: () -> Unit,
    onOpenChat: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onViewProfile)
            .testTag("member_card_${profile.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                PrivacyAvatarCard(
                    profile = profile,
                    photoUnlocked = photoUnlocked,
                    size = 78.dp,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${profile.displayName}, ${profile.age}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onToggleShortlist,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("shortlist_${profile.id}"),
                        ) {
                            Icon(
                                imageVector = if (shortlisted) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = if (shortlisted) "Remove from shortlist" else "Add to shortlist",
                                tint = if (shortlisted) QabiltooGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        text = buildString {
                            append(profile.profession)
                            if (profile.income.isNotBlank()) append(" · ${profile.income}")
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "${profile.city}, ${profile.state.ifBlank { profile.country }} • ${profile.height} • ${profile.maritalStatus}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        VerificationBadgeChip(tier = profile.tier)
                        TrustScorePill(score = profile.trustScore)
                        if (profile.membershipTier != "Free" && profile.membershipTier.isNotBlank()) {
                            Surface(
                                color = QabiltooGold.copy(alpha = 0.20f),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = QabiltooSeedMembers.tierDisplayName(profile.membershipTier),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = profile.bio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Diversity3,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp),
                )
                val maslakLabel = profile.maslak.takeIf { it.isNotBlank() && it != "Prefer not to say" }
                Text(
                    text = buildString {
                        append(if (profile.waliActive) "Wali Endorsed (${profile.waliRelation})" else "Family Profile (${profile.waliRelation})")
                        append(" • ${profile.prayerHabit}")
                        if (maslakLabel != null) append(" • $maslakLabel")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onViewProfile,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("view_profile_${profile.id}"),
                ) {
                    Text("View Profile")
                }

                when {
                    photoUnlocked -> {
                        Button(
                            onClick = onOpenChat,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_chat_${profile.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChatBubbleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Halal Chat")
                        }
                    }

                    activeProposal != null && activeProposal.incoming && activeProposal.status == ProposalStatus.PENDING -> {
                        Button(
                            onClick = onViewProfile,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("review_incoming_${profile.id}"),
                        ) {
                            Text("Review Proposal")
                        }
                    }

                    activeProposal != null && activeProposal.status == ProposalStatus.PENDING -> {
                        OutlinedButton(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Text("Proposal Sent")
                        }
                    }

                    else -> {
                        Button(
                            onClick = onSendProposal,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("send_proposal_${profile.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Send Proposal")
                        }
                    }
                }
            }
        }
    }
}
