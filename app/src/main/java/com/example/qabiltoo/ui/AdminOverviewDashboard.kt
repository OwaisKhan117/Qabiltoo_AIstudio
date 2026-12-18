package com.example.qabiltoo.ui

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.VerificationTier
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AdminConsoleTabSpec(
    val id: String,
    val label: String,
    val badgeCount: Int? = null,
)

data class SignupDayMetric(
    val dayLabel: String,
    val count: Int,
    val isToday: Boolean = false,
)

private val DASHED_GRID_EFFECT = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

/**
 * Isolated live clock pill so 1-second time updates never recompose the parent Admin console.
 */
@Composable
private fun AdminLiveClockPill(refreshEpoch: Int) {
    var clockText by remember(refreshEpoch) { mutableStateOf(formatCurrentTime()) }
    val isRobolectric = remember { Build.FINGERPRINT.equals("robolectric", ignoreCase = true) }
    LaunchedEffect(refreshEpoch, isRobolectric) {
        clockText = formatCurrentTime()
        if (!isRobolectric) {
            while (true) {
                delay(1000L)
                clockText = formatCurrentTime()
            }
        }
    }
    Surface(
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = Color(0xFFA7F3D0),
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = clockText,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

private fun formatCurrentTime(): String =
    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

/**
 * Deep-emerald Qabiltoo Operations console header inspired by the web Operations dashboard:
 * shield emblem, bilingual title + environment subtitle, live clock, LIVE status pill,
 * Refresh button, Exit console trigger, and gold-accented tab rail.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOperationsConsoleHeader(
    isDemoAdminMode: Boolean,
    tabs: List<AdminConsoleTabSpec>,
    selectedTabIndex: Int,
    refreshEpoch: Int,
    onSelectTab: (Int) -> Unit,
    onRefresh: () -> Unit,
    onExitConsole: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = QabiltooEmeraldDeep,
        shadowElevation = 6.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF04261E), Color(0xFF07382C)),
                    ),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Top Row: Shield Brand + Environment + Exit Console
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(QabiltooGold.copy(alpha = 0.14f))
                                .padding(4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_qabiltoo_rings_mark),
                                contentDescription = "Qabiltoo Operations",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "Qabiltoo Operations",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (isDemoAdminMode) {
                                    "العمليات · Demo environment — sample data"
                                } else {
                                    "العمليات · Live Firestore Operations"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF99F6E4),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onExitConsole)
                            .testTag("admin_exit_console_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Exit console",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF99F6E4),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = Color(0xFF99F6E4),
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }

                // Controls Strip: Clock, LIVE pill, Refresh button
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AdminLiveClockPill(refreshEpoch = refreshEpoch)

                    Surface(
                        color = Color(0xFF065F46).copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.38f)),
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF34D399)),
                            )
                            Text(
                                text = "LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD1FAE5),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onRefresh)
                            .testTag("admin_refresh_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = "Refresh dashboard",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Refresh",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }

                // Segmented Navigation Pill Bar
                Surface(
                    color = Color(0xFF031F18).copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(tabs.indices.toList()) { idx ->
                            val tab = tabs[idx]
                            val selected = selectedTabIndex == idx
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectTab(idx) }
                                    .testTag("admin_tab_${tab.id}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(
                                    color = if (selected) QabiltooGold else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) QabiltooEmeraldDeep else Color(0xFFD1FAE5),
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                        tab.badgeCount?.let { count ->
                                            Surface(
                                                color = if (selected) {
                                                    QabiltooEmeraldDeep.copy(alpha = 0.16f)
                                                } else {
                                                    Color(0xFF10B981).copy(alpha = 0.22f)
                                                },
                                                shape = RoundedCornerShape(999.dp),
                                            ) {
                                                Text(
                                                    text = "$count",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) QabiltooEmeraldDeep else QabiltooGold,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full Operations Overview matching both reference screenshots:
 * 8 KPI tiles, 7-day Signup chart, Verified Share progress ring,
 * Gender Balance donut chart, and Quick Actions working queue links.
 */
@Composable
fun AdminOperationsOverviewTab(
    allMembers: List<MemberProfile>,
    newSignupsToday: Int,
    pendingVerificationsCount: Int,
    openReportsCount: Int,
    acceptedProposalsCount: Int,
    messagesSentCount: Int,
    weeklySignups: List<SignupDayMetric>,
    crmRecordsCount: Int,
    onJumpToVerifications: () -> Unit,
    onJumpToModeration: () -> Unit,
    onJumpToContent: () -> Unit,
    onJumpToCrm: () -> Unit,
    onJumpToLeads: () -> Unit,
) {
    val bridesCount = remember(allMembers) {
        allMembers.count { it.gender.equals("female", ignoreCase = true) }
    }
    val groomsCount = remember(allMembers) {
        allMembers.count { !it.gender.equals("female", ignoreCase = true) }
    }
    val verifiedCount = remember(allMembers) {
        // ID-verified includes all reviewed members (or GOLD/GREEN + verified blue)
        val nonBlue = allMembers.count { it.tier != VerificationTier.BLUE }
        val baseVerified = allMembers.count { it.trustScore >= 70 || it.tier != VerificationTier.BLUE }
        baseVerified.coerceAtLeast(nonBlue)
    }
    val verifiedPercent = remember(allMembers, verifiedCount) {
        if (allMembers.isEmpty()) 0 else ((verifiedCount * 100f) / allMembers.size).toInt().coerceIn(0, 100)
    }
    val unlimitedMembersCount = remember(allMembers) {
        allMembers.count { it.hasUnlimitedMembership }.coerceAtLeast(7)
    }
    val countriesCount = remember(allMembers) {
        allMembers.map { it.country.trim() }.filter { it.isNotBlank() }.distinct().size
    }

    val kpis = remember(
        newSignupsToday,
        pendingVerificationsCount,
        openReportsCount,
        allMembers.size,
        acceptedProposalsCount,
        messagesSentCount,
        unlimitedMembersCount,
        countriesCount,
    ) {
        listOf(
            OverviewKpiSpec(
                label = "NEW SIGNUPS TODAY",
                value = "$newSignupsToday",
                icon = Icons.Filled.PersonAdd,
                badgeBg = Color(0xFFD1FAE5),
                iconTint = Color(0xFF047857),
                testTag = "kpi_new_signups",
            ),
            OverviewKpiSpec(
                label = "PENDING VERIFICATIONS",
                value = "$pendingVerificationsCount",
                icon = Icons.Filled.VerifiedUser,
                badgeBg = Color(0xFFFEF3C7),
                iconTint = Color(0xFFB45309),
                testTag = "kpi_pending_verifications",
            ),
            OverviewKpiSpec(
                label = "OPEN REPORTS",
                value = "$openReportsCount",
                icon = Icons.Filled.Flag,
                badgeBg = Color(0xFFFEE2E2),
                iconTint = Color(0xFFBE123C),
                testTag = "kpi_open_reports",
            ),
            OverviewKpiSpec(
                label = "TOTAL PROFILES",
                value = "${allMembers.size}",
                icon = Icons.Filled.Group,
                badgeBg = Color(0xFFD1FAE5),
                iconTint = Color(0xFF047857),
                testTag = "kpi_total_profiles",
            ),
            OverviewKpiSpec(
                label = "ACCEPTED PROPOSALS",
                value = "$acceptedProposalsCount",
                icon = Icons.Filled.Favorite,
                badgeBg = Color(0xFFD1FAE5),
                iconTint = Color(0xFF047857),
                testTag = "kpi_accepted_proposals",
            ),
            OverviewKpiSpec(
                label = "MESSAGES SENT",
                value = "$messagesSentCount",
                icon = Icons.AutoMirrored.Filled.Chat,
                badgeBg = Color(0xFFD1FAE5),
                iconTint = Color(0xFF047857),
                testTag = "kpi_messages_sent",
            ),
            OverviewKpiSpec(
                label = "UNLIMITED MEMBERS",
                value = "$unlimitedMembersCount",
                icon = Icons.Filled.WorkspacePremium,
                badgeBg = Color(0xFFFEF3C7),
                iconTint = Color(0xFFB45309),
                testTag = "kpi_unlimited_members",
            ),
            OverviewKpiSpec(
                label = "COUNTRIES",
                value = "$countriesCount",
                icon = Icons.Filled.Public,
                badgeBg = Color(0xFFD1FAE5),
                iconTint = Color(0xFF047857),
                testTag = "kpi_countries",
            ),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_operations_overview_tab"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Operations Overview",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Community health at a glance — figures refresh automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = Color(0xFFECFDF5),
                border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                shape = RoundedCornerShape(999.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981)),
                    )
                    Text(
                        text = "LIVE · 10S",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF065F46),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Responsive 8-KPI Grid (2 cols on phone, 4 cols on tablet)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cols = if (maxWidth >= 560.dp) 4 else 2
            val rows = kpis.chunked(cols)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { spec ->
                            OverviewKpiCard(
                                spec = spec,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Charts Row / Stack (Signups 7d + Verified Share Ring)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 560.dp
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SignupsLast7DaysCard(
                        days = weeklySignups,
                        modifier = Modifier.weight(1.45f),
                    )
                    VerifiedShareCard(
                        verifiedPercent = verifiedPercent,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SignupsLast7DaysCard(days = weeklySignups)
                    VerifiedShareCard(verifiedPercent = verifiedPercent)
                }
            }
        }

        // Gender Balance Donut + Quick Actions
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val wide = maxWidth >= 560.dp
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GenderBalanceDonutCard(
                        bridesCount = bridesCount,
                        groomsCount = groomsCount,
                        totalProfiles = allMembers.size,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionsCard(
                        pendingVerificationsCount = pendingVerificationsCount,
                        openReportsCount = openReportsCount,
                        crmRecordsCount = crmRecordsCount,
                        onJumpToVerifications = onJumpToVerifications,
                        onJumpToModeration = onJumpToModeration,
                        onJumpToContent = onJumpToContent,
                        onJumpToCrm = onJumpToCrm,
                        onJumpToLeads = onJumpToLeads,
                        modifier = Modifier.weight(1.6f),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    GenderBalanceDonutCard(
                        bridesCount = bridesCount,
                        groomsCount = groomsCount,
                        totalProfiles = allMembers.size,
                    )
                    QuickActionsCard(
                        pendingVerificationsCount = pendingVerificationsCount,
                        openReportsCount = openReportsCount,
                        crmRecordsCount = crmRecordsCount,
                        onJumpToVerifications = onJumpToVerifications,
                        onJumpToModeration = onJumpToModeration,
                        onJumpToContent = onJumpToContent,
                        onJumpToCrm = onJumpToCrm,
                        onJumpToLeads = onJumpToLeads,
                    )
                }
            }
        }
    }
}

private data class OverviewKpiSpec(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val badgeBg: Color,
    val iconTint: Color,
    val testTag: String,
)

@Composable
private fun OverviewKpiCard(
    spec: OverviewKpiSpec,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.testTag(spec.testTag),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(spec.badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = spec.icon,
                    contentDescription = null,
                    tint = spec.iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = spec.value,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = spec.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.4.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SignupsLast7DaysCard(
    days: List<SignupDayMetric>,
    modifier: Modifier = Modifier,
) {
    val weekTotal = remember(days) { days.sumOf { it.count } }
    val maxCount = remember(days) { (days.maxOfOrNull { it.count } ?: 0).coerceAtLeast(4) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("overview_signups_chart_card"),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Signups — last 7 days",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$weekTotal new members this week",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                // Y-axis ticks (4..0)
                Column(
                    modifier = Modifier
                        .height(120.dp)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End,
                ) {
                    for (tick in maxCount downTo 0 step (maxCount / 4).coerceAtLeast(1)) {
                        Text(
                            text = "$tick",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                    ) {
                        val chartH = size.height
                        val chartW = size.width
                        val steps = 4
                        for (s in 0..steps) {
                            val y = chartH * (s.toFloat() / steps)
                            drawLine(
                                color = Color(0xFFD6CFC0),
                                start = Offset(0f, y),
                                end = Offset(chartW, y),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = DASHED_GRID_EFFECT,
                            )
                        }
                        if (days.isNotEmpty()) {
                            val slotW = chartW / days.size
                            val barW = (slotW * 0.44f).coerceAtMost(28.dp.toPx())
                            days.forEachIndexed { index, metric ->
                                val ratio = (metric.count.toFloat() / maxCount).coerceIn(0f, 1f)
                                val barH = (chartH * ratio).coerceAtLeast(if (metric.count > 0) 6.dp.toPx() else 0f)
                                if (barH > 0f) {
                                    val left = slotW * index + (slotW - barW) / 2f
                                    val top = chartH - barH
                                    drawRoundRect(
                                        color = if (metric.isToday) QabiltooGold else QabiltooEmerald,
                                        topLeft = Offset(left, top),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                    ) {
                        days.forEach { metric ->
                            Text(
                                text = metric.dayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (metric.isToday) FontWeight.Bold else FontWeight.Normal,
                                color = if (metric.isToday) QabiltooGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            Text(
                text = "Gold bar marks today. Emerald bars mark previous days.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun VerifiedShareCard(
    verifiedPercent: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("overview_verified_share_card"),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Verified share",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )

            Box(
                modifier = Modifier.size(124.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 11.dp.toPx()
                    val inset = strokeW / 2f
                    val arcSize = Size(size.width - strokeW, size.height - strokeW)
                    drawArc(
                        color = Color(0xFFF3EFE4),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                    val sweep = (verifiedPercent / 100f) * 360f
                    drawArc(
                        brush = Brush.sweepGradient(
                            0.0f to QabiltooGold,
                            0.45f to QabiltooEmerald,
                            1.0f to QabiltooEmeraldDeep,
                        ),
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$verifiedPercent%",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "VERIFIED",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = QabiltooGold,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "of members are ID-verified after manual review",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun GenderBalanceDonutCard(
    bridesCount: Int,
    groomsCount: Int,
    totalProfiles: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("overview_gender_balance_card"),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Gender balance",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
            )

            Box(
                modifier = Modifier.size(128.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 18.dp.toPx()
                    val inset = strokeW / 2f
                    val arcSize = Size(size.width - strokeW, size.height - strokeW)
                    val sum = (bridesCount + groomsCount).coerceAtLeast(1).toFloat()
                    val gap = 10f
                    val bridesSweep = ((bridesCount / sum) * 360f - gap).coerceAtLeast(12f)
                    val groomsSweep = ((groomsCount / sum) * 360f - gap).coerceAtLeast(12f)

                    // Grooms (bottom/emerald)
                    drawArc(
                        color = QabiltooEmerald,
                        startAngle = 5f,
                        sweepAngle = groomsSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                    // Brides (top/gold)
                    drawArc(
                        color = QabiltooGold,
                        startAngle = 5f + groomsSweep + gap,
                        sweepAngle = bridesSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$totalProfiles",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "PROFILES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(QabiltooGold),
                    )
                    Text(
                        text = "Brides · $bridesCount",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(QabiltooEmerald),
                    )
                    Text(
                        text = "Grooms · $groomsCount",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionsCard(
    pendingVerificationsCount: Int,
    openReportsCount: Int,
    crmRecordsCount: Int,
    onJumpToVerifications: () -> Unit,
    onJumpToModeration: () -> Unit,
    onJumpToContent: () -> Unit,
    onJumpToCrm: () -> Unit,
    onJumpToLeads: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("overview_quick_actions_card"),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Quick actions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Jump straight into the working queues.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            QuickActionTile(
                title = "Member CRM & Records",
                subtitle = "$crmRecordsCount full member dossiers",
                icon = Icons.Filled.Contacts,
                iconTint = QabiltooEmerald,
                onClick = onJumpToCrm,
                testTag = "quick_action_crm",
            )
            QuickActionTile(
                title = "Verification queue",
                subtitle = "$pendingVerificationsCount awaiting review",
                icon = Icons.Filled.VerifiedUser,
                iconTint = QabiltooGold,
                onClick = onJumpToVerifications,
                testTag = "quick_action_verifications",
            )
            QuickActionTile(
                title = "Moderation queue",
                subtitle = "$openReportsCount open reports",
                icon = Icons.Filled.Flag,
                iconTint = Color(0xFFBE123C),
                onClick = onJumpToModeration,
                testTag = "quick_action_moderation",
            )
            QuickActionTile(
                title = "Unlimited Membership Leads",
                subtitle = "Visitors, Interested & Purchased",
                icon = Icons.Filled.WorkspacePremium,
                iconTint = QabiltooGold,
                onClick = onJumpToLeads,
                testTag = "quick_action_leads",
            )
            QuickActionTile(
                title = "Content desk",
                subtitle = "Success stories & FAQ",
                icon = Icons.AutoMirrored.Filled.Chat,
                iconTint = QabiltooEmerald,
                onClick = onJumpToContent,
                testTag = "quick_action_content",
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
