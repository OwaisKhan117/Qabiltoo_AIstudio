package com.example.qabiltoo.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PhoneCallback
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.qabiltoo.CrmInteractionLog
import com.example.qabiltoo.CrmPipelineStage
import com.example.qabiltoo.MemberAccountStatus
import com.example.qabiltoo.MemberCrmRecord
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.ModerationReportItem
import com.example.qabiltoo.ReportStatus
import com.example.qabiltoo.VerificationDecision
import com.example.qabiltoo.VerificationQueueItem
import com.example.qabiltoo.VerificationTier
import com.example.qabiltoo.WorldLocationData
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold

enum class CrmQuickFilter(val label: String) {
    ALL("All Records"),
    ACTIVE_MATCHMAKING("Active"),
    ASSISTED_VIP("Assisted / VIP"),
    NEEDS_REVIEW("Verification Due"),
    BRIDES("Brides"),
    GROOMS("Grooms"),
    SUSPENDED("Suspended"),
}

object DemoAdminSeedData {

    val COUNSELORS = listOf(
        "Owais Khan",
        "Zainab Wali Desk",
        "Tariq Assisted Desk",
        "Amina Counselor",
    )

    val PLAN_OPTIONS = listOf(
        "Free",
        "Silver — 3 Months",
        "Gold — 3 Months",
        "Unlimited — Until Nikah",
    )

    val FOLLOW_UP_WINDOWS = listOf(
        "Tomorrow",
        "In 3 days",
        "This Friday",
        "Next week",
        "Completed",
    )

    val DEMO_WEEKLY_SIGNUPS = listOf(
        SignupDayMetric("Fri", 1),
        SignupDayMetric("Sat", 2),
        SignupDayMetric("Sun", 1),
        SignupDayMetric("Mon", 3),
        SignupDayMetric("Tue", 2),
        SignupDayMetric("Wed", 4),
        SignupDayMetric("Thu", 2, isToday = true),
    )

    val DEMO_VERIFICATION_QUEUE = listOf(
        VerificationQueueItem(
            id = "demo_ver_1",
            profileId = "seed_f4",
            memberName = "Hina Siddiqui",
            city = "Lucknow",
            documentType = "Passport + Degree Certificate",
            waliContactStatus = "Father verified on call (+91 98391 11402)",
            submittedAt = "2h ago",
            targetTier = VerificationTier.GOLD,
            decision = VerificationDecision.PENDING,
        ),
        VerificationQueueItem(
            id = "demo_ver_2",
            profileId = "seed_m7",
            memberName = "Hamza Ali",
            city = "Pune",
            documentType = "Aadhaar ID + Bank Employment Letter",
            waliContactStatus = "Father contact verified via SMS",
            submittedAt = "5h ago",
            targetTier = VerificationTier.GREEN,
            decision = VerificationDecision.PENDING,
        ),
        VerificationQueueItem(
            id = "demo_ver_3",
            profileId = "seed_f8",
            memberName = "Nadia Begum",
            city = "Kolkata",
            documentType = "Government ID + Nikah Khwani Ref",
            waliContactStatus = "Elder brother phone confirmed",
            submittedAt = "Yesterday",
            targetTier = VerificationTier.GREEN,
            decision = VerificationDecision.PENDING,
        ),
        VerificationQueueItem(
            id = "demo_ver_4",
            profileId = "seed_m9",
            memberName = "Nabeel Aslam",
            city = "Toronto",
            documentType = "Canadian PR Card + CPA License",
            waliContactStatus = "Father in Bengaluru verified",
            submittedAt = "2d ago",
            targetTier = VerificationTier.GOLD,
            decision = VerificationDecision.PENDING,
        ),
    )

    val DEMO_MODERATION_REPORTS = listOf(
        ModerationReportItem(
            id = "demo_rep_1",
            reporterUid = "seed_f2",
            reporterName = "Zoya Fatima",
            reportedProfileId = "seed_m10",
            reportedMemberName = "Sameer Khan",
            reason = "Requested direct phone before Wali intro",
            details = "Member politely reminded about Wali-first chat guideline; awaiting operations warning review.",
            status = ReportStatus.OPEN,
            createdAt = "Today, 09:40 AM",
        ),
        ModerationReportItem(
            id = "demo_rep_2",
            reporterUid = "seed_m4",
            reporterName = "Farhan Ahmed",
            reportedProfileId = "seed_f6",
            reportedMemberName = "Sana Farooqi",
            reason = "Profile city mismatch check",
            details = "Automated quality check flagged travel city vs permanent family residence for clarification.",
            status = ReportStatus.OPEN,
            createdAt = "Yesterday, 06:15 PM",
        ),
    )

    fun buildCrmRecordForMember(index: Int, member: MemberProfile): MemberCrmRecord {
        val codeNumber = 1001 + index
        val defaultPhone = member.contactPhone?.takeIf { it.isNotBlank() } ?: when {
            member.country.contains("Emirates", ignoreCase = true) -> "+971 50 ${480 + index} 11${10 + index}"
            member.country.contains("Canada", ignoreCase = true) -> "+1 416 555 01${10 + index}"
            member.country.contains("United Kingdom", ignoreCase = true) -> "+44 7700 900${110 + index}"
            member.country.contains("Saudi", ignoreCase = true) -> "+966 55 319 ${8400 + index}"
            else -> "+91 98${200 + index} ${44100 + index * 17}"
        }
        val defaultEmail = member.contactEmail?.takeIf { it.isNotBlank() }
            ?: "${member.displayName.substringBefore(" ").lowercase()}@demo.qabiltoo.in"
        val defaultWaliPhone = member.waliPhone?.takeIf { it.isNotBlank() }
            ?: if (defaultPhone.startsWith("+971")) {
                "+91 98490 22${100 + index}"
            } else {
                defaultPhone.dropLast(2) + "${(20 + index).coerceAtMost(99)}"
            }

        val stage = when {
            member.role == "admin" -> CrmPipelineStage.PAUSED
            member.hasUnlimitedMembership && member.tier == VerificationTier.GOLD -> CrmPipelineStage.ASSISTED_COUNSELING
            member.tier == VerificationTier.BLUE && member.trustScore < 72 -> CrmPipelineStage.VERIFICATION_PENDING
            index % 5 == 0 -> CrmPipelineStage.PROPOSAL_IN_PROGRESS
            else -> CrmPipelineStage.ACTIVE_MATCHMAKING
        }

        val counselor = COUNSELORS[index % COUNSELORS.size]
        val tags = buildList {
            if (member.hasUnlimitedMembership) add("Unlimited")
            if (member.tier == VerificationTier.GOLD) add("Elite Verified")
            if (!member.country.equals("India", ignoreCase = true)) add("NRI")
            if (member.waliActive) add("Wali Verified")
            if (member.quranLevel.contains("Hafiz", ignoreCase = true)) add("Hafiz")
            if (member.profession.contains("Doctor", ignoreCase = true) ||
                member.profession.contains("Surgeon", ignoreCase = true)
            ) {
                add("Medical")
            }
        }

        val logs = listOf(
            CrmInteractionLog(
                id = "log_${member.id}_1",
                timestamp = if (index % 3 == 0) "Today, 11:15 AM" else "Yesterday, 05:30 PM",
                counselor = counselor,
                channel = if (index % 2 == 0) "Phone Call" else "Wali Desk",
                summary = when (stage) {
                    CrmPipelineStage.ASSISTED_COUNSELING ->
                        "VIP assisted matchmaking active; shared 3 curated ${member.sect} family profiles."
                    CrmPipelineStage.VERIFICATION_PENDING ->
                        "Requested clear ID & Wali confirmation before upgrading trust badge."
                    CrmPipelineStage.PROPOSAL_IN_PROGRESS ->
                        "Family reviewing active introduction note with ${member.waliRelation}."
                    else ->
                        "Completed onboarding check with ${member.waliRelation}; profile active in ${member.city}."
                },
            ),
        )

        return MemberCrmRecord(
            profileId = member.id,
            crmCode = "QBL-$codeNumber",
            mobileNumber = defaultPhone,
            email = defaultEmail,
            waliPhone = defaultWaliPhone,
            stage = stage,
            accountStatus = MemberAccountStatus.ACTIVE,
            assignedCounselor = counselor,
            lastContactedAt = if (index % 2 == 0) "Today" else "${(index % 4) + 1}d ago",
            nextFollowUpDate = FOLLOW_UP_WINDOWS[index % FOLLOW_UP_WINDOWS.size],
            proposalsSent = (index % 4) + 1,
            proposalsReceived = ((index + 2) % 5) + 1,
            mutualMatches = if (index % 3 == 0) 1 else 0,
            messagesSent = (index % 6) + 2,
            crmTags = tags,
            interactionLogs = logs,
        )
    }

    fun buildInitialCrmMap(members: List<MemberProfile>): Map<String, MemberCrmRecord> =
        members.mapIndexed { idx, member ->
            member.id to buildCrmRecordForMember(idx, member)
        }.toMap()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminCrmHeader(
    members: List<MemberProfile>,
    crmRecords: Map<String, MemberCrmRecord>,
    selectedFilter: CrmQuickFilter,
    onSelectFilter: (CrmQuickFilter) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
) {
    val activeCount = remember(members, crmRecords) {
        members.count { crmRecords[it.id]?.accountStatus == MemberAccountStatus.ACTIVE }
    }
    val assistedCount = remember(members, crmRecords) {
        members.count {
            crmRecords[it.id]?.stage == CrmPipelineStage.ASSISTED_COUNSELING || it.hasUnlimitedMembership
        }
    }
    val actionNeededCount = remember(members, crmRecords) {
        members.count {
            val rec = crmRecords[it.id]
            rec?.stage == CrmPipelineStage.VERIFICATION_PENDING ||
                rec?.accountStatus != MemberAccountStatus.ACTIVE
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_crm_header"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Member CRM & Complete Records",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Manage every member's identity, family Wali details, verification tier, membership plan, and counseling timeline.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CrmSummaryPill("Total", "${members.size}", QabiltooEmerald, Modifier.weight(1f))
            CrmSummaryPill("Active", "$activeCount", Color(0xFF047857), Modifier.weight(1f))
            CrmSummaryPill("VIP / Paid", "$assistedCount", QabiltooGold, Modifier.weight(1f))
            CrmSummaryPill("Action Due", "$actionNeededCount", Color(0xFFD97706), Modifier.weight(1f))
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search name, QBL ID, mobile, city, maslak, Wali, or tag...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_crm_search_input"),
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CrmQuickFilter.entries.forEach { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    label = { Text(filter.label) },
                    modifier = Modifier.testTag("crm_filter_${filter.name.lowercase()}"),
                )
            }
        }
    }
}

@Composable
private fun CrmSummaryPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminMemberCrmCard(
    member: MemberProfile,
    crmRecord: MemberCrmRecord,
    onOpenProfile: (String) -> Unit,
    onUpdateCrmAndMember: (
        updatedRecord: MemberCrmRecord,
        newTier: VerificationTier,
        newMembershipTier: String,
        isActive: Boolean,
    ) -> Unit,
) {
    val context = LocalContext.current
    var showManageDialog by remember { mutableStateOf(false) }
    var showTimeline by remember { mutableStateOf(false) }

    if (showManageDialog) {
        ManageMemberCrmDialog(
            member = member,
            crmRecord = crmRecord,
            onDismiss = { showManageDialog = false },
            onSave = { updatedRecord, newTier, newMembershipTier, isActive ->
                onUpdateCrmAndMember(updatedRecord, newTier, newMembershipTier, isActive)
                showManageDialog = false
            },
        )
    }

    val statusColor = when (crmRecord.accountStatus) {
        MemberAccountStatus.ACTIVE -> QabiltooEmerald
        MemberAccountStatus.UNDER_REVIEW -> Color(0xFFD97706)
        MemberAccountStatus.SUSPENDED -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_crm_card_${member.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (crmRecord.accountStatus == MemberAccountStatus.SUSPENDED) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
            },
        ),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Identity Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(member.avatarAccent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = member.initials.ifBlank { member.displayName.take(2).uppercase() },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = member.avatarAccent,
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${member.fullName.ifBlank { member.displayName }}, ${member.age}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Surface(
                            color = QabiltooGold.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = crmRecord.crmCode,
                                style = MaterialTheme.typography.labelSmall,
                                color = QabiltooEmeraldDeep,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }

                    Text(
                        text = "${if (member.gender.equals("female", true)) "Bride" else "Groom"} · ${member.city}, ${member.country} · ${member.maritalStatus}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = crmRecord.accountStatus.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }

            // Badges & CRM Stage Strip
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                VerificationBadgeChip(tier = member.tier)
                ProfileManagementBadge(createdBy = member.createdBy)
                TrustScorePill(score = member.trustScore)
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "Plan: ${member.membershipTier.ifBlank { "Free" }}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                Surface(
                    color = QabiltooEmerald.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = crmRecord.stage.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = QabiltooEmerald,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                crmRecord.crmTags.forEach { tag ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(999.dp),
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            // Complete Member Dossier Panel
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CrmDetailLine("Contact", "${crmRecord.mobileNumber} · ${crmRecord.email}")
                    CrmDetailLine("Career", "${member.education} · ${member.profession}${if (member.income.isNotBlank()) " · ${member.income}" else ""}")
                    CrmDetailLine(
                        "Deen",
                        "${member.sect}${if (member.maslak.isNotBlank()) " (${member.maslak})" else ""} · Namaz Commitment: ${member.prayerHabit} · ${member.nikahTimeline}",
                    )
                    CrmDetailLine(
                        "Family & Wali",
                        buildString {
                            if (member.fatherName.isNotBlank()) append("Father: ${member.fatherName}")
                            if (member.resolvedFatherOccupation.isNotBlank()) append(" (${member.resolvedFatherOccupation})")
                            if (member.motherName.isNotBlank()) {
                                if (isNotEmpty()) append(" · ")
                                append("Mother: ${member.motherName}")
                            }
                            if (member.brothersCount > 0 || member.sistersCount > 0) {
                                if (isNotEmpty()) append(" · ")
                                append("${member.brothersCount}B / ${member.sistersCount}S")
                            }
                            if (isNotEmpty()) append(" · ")
                            append("Wali: ${member.waliName} (${member.waliRelation}) ${crmRecord.waliPhone}")
                        },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    CrmDetailLine(
                        "CRM Pipeline",
                        "Counselor: ${crmRecord.assignedCounselor} · Last: ${crmRecord.lastContactedAt} · Next: ${crmRecord.nextFollowUpDate}",
                    )
                    CrmDetailLine(
                        "Engagement",
                        "Sent ${crmRecord.proposalsSent} · Received ${crmRecord.proposalsReceived} · Matches ${crmRecord.mutualMatches} · Chats ${crmRecord.messagesSent}",
                    )
                }
            }

            // Interaction Logs Accordion
            if (crmRecord.interactionLogs.isNotEmpty()) {
                val latest = crmRecord.interactionLogs.first()
                Surface(
                    color = QabiltooEmeraldDeep.copy(alpha = 0.05f),
                    border = BorderStroke(1.dp, QabiltooEmerald.copy(alpha = 0.20f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showTimeline = !showTimeline },
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SupportAgent,
                                    contentDescription = null,
                                    tint = QabiltooEmerald,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Latest CRM Note (${crmRecord.interactionLogs.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = QabiltooEmerald,
                                )
                            }
                            Icon(
                                imageVector = if (showTimeline) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (showTimeline) "Collapse CRM logs" else "Expand CRM logs",
                                tint = QabiltooEmerald,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = "${latest.channel} · ${latest.timestamp}: ${latest.summary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        AnimatedVisibility(visible = showTimeline && crmRecord.interactionLogs.size > 1) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                crmRecord.interactionLogs.drop(1).forEach { log ->
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                                    Text(
                                        text = "${log.channel} (${log.counselor}) · ${log.timestamp}\n${log.summary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Admin Management Actions Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { showManageDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = QabiltooEmerald),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.35f)
                        .height(48.dp)
                        .testTag("admin_manage_crm_${member.id}"),
                ) {
                    Icon(Icons.Filled.ManageAccounts, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Manage", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }

                OutlinedButton(
                    onClick = { WorldLocationData.openDialer(context, crmRecord.mobileNumber) },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(48.dp)
                        .testTag("admin_call_member_${member.id}"),
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Call Member", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call", maxLines = 1, softWrap = false)
                }

                OutlinedButton(
                    onClick = { WorldLocationData.openDialer(context, crmRecord.waliPhone) },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(48.dp)
                        .testTag("admin_call_wali_${member.id}"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.PhoneCallback, contentDescription = "Call Wali", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Wali", maxLines = 1, softWrap = false)
                }

                OutlinedButton(
                    onClick = { onOpenProfile(member.id) },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_crm_view_profile_${member.id}"),
                ) {
                    Icon(Icons.Filled.Person, contentDescription = "View Profile", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("View", maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable
private fun CrmDetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(86.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManageMemberCrmDialog(
    member: MemberProfile,
    crmRecord: MemberCrmRecord,
    onDismiss: () -> Unit,
    onSave: (
        updatedRecord: MemberCrmRecord,
        newTier: VerificationTier,
        newMembershipTier: String,
        isActive: Boolean,
    ) -> Unit,
) {
    var selectedStage by remember(crmRecord.profileId) { mutableStateOf(crmRecord.stage) }
    var selectedAccountStatus by remember(crmRecord.profileId) { mutableStateOf(crmRecord.accountStatus) }
    var selectedTier by remember(member.id) { mutableStateOf(member.tier) }
    var selectedPlan by remember(member.id) { mutableStateOf(member.membershipTier.ifBlank { "Free" }) }
    var selectedCounselor by remember(crmRecord.profileId) { mutableStateOf(crmRecord.assignedCounselor) }
    var selectedFollowUp by remember(crmRecord.profileId) { mutableStateOf(crmRecord.nextFollowUpDate) }
    var interactionChannel by remember { mutableStateOf("Phone Call") }
    var newLogNote by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .widthIn(max = 560.dp)
                .heightIn(max = 640.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Manage CRM · ${member.fullName.ifBlank { member.displayName }}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${crmRecord.crmCode} · ${crmRecord.mobileNumber} · ${member.city}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Text("Account Status", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MemberAccountStatus.entries) { st ->
                        FilterChip(
                            selected = selectedAccountStatus == st,
                            onClick = { selectedAccountStatus = st },
                            label = { Text(st.label, maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("crm_account_status_${st.name.lowercase()}"),
                        )
                    }
                }

                Text("Verification Badge Tier", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VerificationTier.entries) { tier ->
                        FilterChip(
                            selected = selectedTier == tier,
                            onClick = { selectedTier = tier },
                            label = { Text(tier.label, maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("crm_tier_${tier.name.lowercase()}"),
                        )
                    }
                }

                Text("Membership Plan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DemoAdminSeedData.PLAN_OPTIONS) { plan ->
                        FilterChip(
                            selected = selectedPlan.equals(plan, ignoreCase = true) ||
                                (plan.startsWith(selectedPlan) && selectedPlan.isNotBlank()),
                            onClick = { selectedPlan = plan },
                            label = { Text(plan, maxLines = 1, softWrap = false) },
                        )
                    }
                }

                Text("CRM Pipeline Stage", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CrmPipelineStage.entries) { stage ->
                        FilterChip(
                            selected = selectedStage == stage,
                            onClick = { selectedStage = stage },
                            label = { Text(stage.label, maxLines = 1, softWrap = false) },
                            modifier = Modifier.testTag("crm_stage_${stage.name.lowercase()}"),
                        )
                    }
                }

                Text("Assigned Counselor", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DemoAdminSeedData.COUNSELORS) { counselor ->
                        FilterChip(
                            selected = selectedCounselor == counselor,
                            onClick = { selectedCounselor = counselor },
                            label = { Text(counselor, maxLines = 1, softWrap = false) },
                        )
                    }
                }

                Text("Next Follow-Up", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DemoAdminSeedData.FOLLOW_UP_WINDOWS) { window ->
                        FilterChip(
                            selected = selectedFollowUp == window,
                            onClick = { selectedFollowUp = window },
                            label = { Text(window, maxLines = 1, softWrap = false) },
                        )
                    }
                }

                Text("Add Call / Counseling Log", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Phone Call", "WhatsApp", "Wali Desk", "Email")) { channel ->
                        FilterChip(
                            selected = interactionChannel == channel,
                            onClick = { interactionChannel = channel },
                            label = { Text(channel, maxLines = 1, softWrap = false) },
                        )
                    }
                }

                OutlinedTextField(
                    value = newLogNote,
                    onValueChange = { newLogNote = it.take(300) },
                    label = { Text("CRM Note / Action Summary") },
                    placeholder = { Text("e.g., Spoke with Wali, confirmed Nikah timeline & upgraded badge...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("crm_new_log_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val updatedLogs = if (newLogNote.trim().isNotBlank()) {
                                val entry = CrmInteractionLog(
                                    id = "log_${System.currentTimeMillis()}",
                                    timestamp = "Just now",
                                    counselor = selectedCounselor,
                                    channel = interactionChannel,
                                    summary = newLogNote.trim(),
                                )
                                listOf(entry) + crmRecord.interactionLogs
                            } else {
                                crmRecord.interactionLogs
                            }
                            val updatedRecord = crmRecord.copy(
                                stage = selectedStage,
                                accountStatus = selectedAccountStatus,
                                assignedCounselor = selectedCounselor,
                                nextFollowUpDate = selectedFollowUp,
                                lastContactedAt = if (newLogNote.isNotBlank()) "Just now" else crmRecord.lastContactedAt,
                                interactionLogs = updatedLogs,
                            )
                            onSave(
                                updatedRecord,
                                selectedTier,
                                selectedPlan,
                                selectedAccountStatus != MemberAccountStatus.SUSPENDED,
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = QabiltooEmerald),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("save_member_crm_button"),
                    ) {
                        Text("Save CRM Record")
                    }
                }
            }
        }
    }
}
