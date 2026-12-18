package com.example.qabiltoo.ui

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.qabiltoo.QabiltooUiState
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold

/**
 * Clean, refined Member Home Dashboard shown directly after login.
 * Surfaces the 4 core navigation options (Discover, Matches, Chat, Profile),
 * highlights opposite-gender Today's Picks, prioritizes the AI Rishta Matchmaker,
 * shows incoming photo request alerts, and provides one-tap Call for Guidance.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemberHomeDashboard(
    uiState: QabiltooUiState,
    onNavigateDiscover: () -> Unit,
    onNavigateMatches: () -> Unit,
    onNavigateChat: () -> Unit,
    onNavigateProfile: () -> Unit,
    onOpenAiMatchmaker: () -> Unit,
    onOpenPricing: () -> Unit,
    onOpenProfileEditor: () -> Unit,
    onRespondPhotoRequest: (requestId: String, accept: Boolean) -> Unit,
    onOpenAdminConsole: () -> Unit,
    onOpenProfile: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val myProfile = uiState.myProfile
    val firstName = myProfile?.fullName
        ?.trim()
        ?.substringBefore(" ")
        ?.ifBlank { myProfile.displayName.substringBefore(" ") }
        ?: uiState.currentUserEmail.substringBefore("@").ifBlank { "Member" }
    val pendingProposalsCount = uiState.pendingIncomingCount
    val pendingPhotoRequests = uiState.pendingIncomingPhotoRequests
    val matchesBadgeCount = pendingProposalsCount + pendingPhotoRequests.size
    val activePlanLabel = uiState.myPrivateContact?.selectedPlan?.ifBlank { "Free Plan" } ?: "Free Plan"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Clean Brand + Greeting Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(QabiltooEmeraldDeep, QabiltooEmerald, QabiltooEmeraldDeep),
                        ),
                    )
                    .padding(18.dp),
            ) {
                IslamicGeometricPattern(
                    modifier = Modifier.matchParentSize(),
                    lineColor = QabiltooGold.copy(alpha = 0.14f),
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        QabiltooBrandWordmark(dark = true, fontSize = 20.sp)
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(onClick = onOpenPricing)
                                .testTag("home_plan_pill"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                color = QabiltooGold.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = null,
                                        tint = QabiltooGold,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = activePlanLabel.substringBefore(" ("),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (myProfile != null) {
                            PrivacyAvatarCard(
                                profile = myProfile,
                                photoUnlocked = true,
                                size = 56.dp,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Assalamu Alaikum, $firstName",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (myProfile != null) {
                                    "${myProfile.city}, ${myProfile.country} · Trust ${myProfile.trustScore}%"
                                } else {
                                    "Welcome back to Qabiltoo Matrimony"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.86f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (myProfile != null) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    VerificationBadgeChip(tier = myProfile.tier)
                                    ProfileManagementBadge(createdBy = myProfile.createdBy, darkSurface = true)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1b. Interactive 3D Nikah Rings Showcase
        item {
            Home3DShowcaseCard(onExploreClick = onNavigateDiscover)
        }

        // Only if profile has not been completed yet, show a subtle optional completion bar (never replaces the 4 main options)
        if (myProfile == null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = QabiltooGold.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Finish Your Member Profile",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Add your bio, family details, and photos so families can connect.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Button(
                            onClick = onOpenProfileEditor,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("home_finish_profile_button"),
                        ) {
                            Text("Complete", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        // 2. Four Main Navigation Options (Discover, Matches, Chat, Profile)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Quick Navigation",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HomeNavTile(
                        title = "Discover",
                        subtitle = "Explore new & suitable profiles",
                        icon = Icons.Filled.Explore,
                        accentColor = QabiltooEmerald,
                        badgeCount = 0,
                        onClick = onNavigateDiscover,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_nav_discover"),
                    )
                    HomeNavTile(
                        title = "Matches",
                        subtitle = "Recommended & compatible profiles",
                        icon = Icons.Filled.Favorite,
                        accentColor = Color(0xFFD9466E),
                        badgeCount = matchesBadgeCount,
                        onClick = onNavigateMatches,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_nav_matches"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    HomeNavTile(
                        title = "Chat",
                        subtitle = "Connect with matched members",
                        icon = Icons.Filled.ChatBubble,
                        accentColor = Color(0xFF4F67E3),
                        badgeCount = uiState.mutualMatchIds.size,
                        onClick = onNavigateChat,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_nav_chat"),
                    )
                    HomeNavTile(
                        title = "Profile",
                        subtitle = "Manage personal & family details",
                        icon = Icons.Filled.Person,
                        accentColor = Color(0xFFB48124),
                        badgeCount = 0,
                        onClick = onNavigateProfile,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_nav_profile"),
                    )
                }
            }
        }

        // 2b. Today's Picks (Strictly opposite gender when signed in as Bride or Groom, excluding blocked & self)
        val todaysPicks = uiState.curatedMatches.take(6)
        if (todaysPicks.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Today's Picks",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = when (uiState.enforcedDiscoverGender) {
                                    "female" -> "Verified Brides matched for you"
                                    "male" -> "Verified Grooms matched for you"
                                    else -> "Verified profiles selected for your family"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(
                            onClick = onNavigateDiscover,
                            modifier = Modifier.testTag("home_todays_picks_see_all"),
                        ) {
                            Text("See All")
                        }
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.testTag("home_todays_picks_row"),
                    ) {
                        items(todaysPicks, key = { it.id }) { member ->
                            Card(
                                modifier = Modifier
                                    .width(176.dp)
                                    .clickable { onOpenProfile(member.id) }
                                    .testTag("todays_pick_card_${member.id}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        PrivacyAvatarCard(
                                            profile = member,
                                            photoUnlocked = uiState.isPhotoUnlocked(member.id),
                                            size = 48.dp,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${member.displayName}, ${member.age}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = member.city,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Text(
                                        text = member.profession,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${member.sect} · ${member.height}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = QabiltooEmerald,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    ProfileManagementBadge(createdBy = member.createdBy)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. AI Rishta Matchmaker — Featured Priority Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAiMatchmaker)
                    .testTag("home_ai_rishta_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2E27)),
                border = BorderStroke(1.5.dp, QabiltooGold.copy(alpha = 0.8f)),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IslamicGeometricPattern(
                        modifier = Modifier.matchParentSize(),
                        lineColor = QabiltooGold.copy(alpha = 0.12f),
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                color = QabiltooGold.copy(alpha = 0.24f),
                                shape = CircleShape,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = QabiltooGold,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(20.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI Rishta Matchmaker",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "PRIORITY MATCHING ASSISTANT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QabiltooGold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Text(
                            text = "Tell our AI Chatbot what you're looking for — city, country, maslak, education, or family background — and get instant compatible Rishta recommendations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                        Button(
                            onClick = onOpenAiMatchmaker,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = QabiltooGold,
                                contentColor = QabiltooEmeraldDeep,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("home_open_ai_matchmaker_button"),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Find Suitable Rishtas with AI", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // 4. Incoming Photo Request Notification Banner (if any pending)
        if (pendingPhotoRequests.isNotEmpty()) {
            item {
                val firstReq = pendingPhotoRequests.first()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    ),
                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Photo Request (${pendingPhotoRequests.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "${firstReq.requesterName} requested to view your protected photos.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (pendingPhotoRequests.size > 1) {
                                TextButton(onClick = onNavigateMatches) { Text("All") }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onRespondPhotoRequest(firstReq.id, false) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_decline_photo_req"),
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Decline")
                            }
                            Button(
                                onClick = { onRespondPhotoRequest(firstReq.id, true) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("home_accept_photo_req"),
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Approve Photos")
                            }
                        }
                    }
                }
            }
        }

        // 5. Call for Guidance — Qabiltoo Customer Support
        item {
            CallForGuidanceCard()
        }

        // 6. Admin Panel Shortcut (Strictly visible to verified Admin ONLY — never regular members)
        if (uiState.isAdmin) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = QabiltooGold.copy(alpha = 0.16f)),
                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Admin Panel & Unlimited Tracking",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${uiState.unlimitedLeads.size} tracked Unlimited leads · Admin only",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Button(
                            onClick = onOpenAdminConsole,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("home_open_admin_button"),
                        ) {
                            Text("Open")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeNavTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Surface(
                    color = accentColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(46.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = accentColor,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                if (badgeCount > 0) {
                    Badge(containerColor = accentColor) {
                        Text(
                            text = badgeCount.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
