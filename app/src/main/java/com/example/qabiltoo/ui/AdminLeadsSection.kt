package com.example.qabiltoo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.qabiltoo.LeadFollowUpStatus
import com.example.qabiltoo.UnlimitedLeadItem
import com.example.qabiltoo.UnlimitedLeadStage
import com.example.qabiltoo.WorldLocationData
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooGold

/**
 * Realistic seeded leads for the Admin Demo Account so the Qabiltoo team can preview
 * all 3 Unlimited Membership tracking categories, calling, and follow-up management.
 */
val DEMO_ADMIN_LEADS: List<UnlimitedLeadItem> = listOf(
    // Category 1: Unlimited Plan Visitors
    UnlimitedLeadItem(
        id = "demo_vis_1",
        userId = "seed_m1",
        profileId = "seed_m1",
        memberName = "Aarish Khan",
        mobileNumber = "+91 98201 44102",
        email = "aarish.k@qabiltoo.in",
        stage = UnlimitedLeadStage.VISITOR,
        followUpStatus = LeadFollowUpStatus.PENDING,
        followUpNotes = "Viewed Membership Plans from View Contact popup.",
        activityAt = "Today, 11:20 AM",
        isDemoRecord = true,
    ),
    UnlimitedLeadItem(
        id = "demo_vis_2",
        userId = "seed_f2",
        profileId = "seed_f2",
        memberName = "Zoya Fatima",
        mobileNumber = "+91 98490 33219",
        email = "zoya.f@qabiltoo.in",
        stage = UnlimitedLeadStage.VISITOR,
        followUpStatus = LeadFollowUpStatus.CONTACTED,
        followUpNotes = "Spoke with father; requested Silver 3M brochure on WhatsApp.",
        activityAt = "Today, 09:45 AM",
        isDemoRecord = true,
    ),
    UnlimitedLeadItem(
        id = "demo_vis_3",
        userId = "seed_m4",
        profileId = "seed_m4",
        memberName = "Farhan Ahmed",
        mobileNumber = "+971 50 482 1190",
        email = "farhan.ae@qabiltoo.in",
        stage = UnlimitedLeadStage.VISITOR,
        followUpStatus = LeadFollowUpStatus.PENDING,
        followUpNotes = "NRI member from Dubai browsing Unlimited options.",
        activityAt = "Yesterday, 08:15 PM",
        isDemoRecord = true,
    ),
    // Category 2: Unlimited Plan Interested Members (Clicked a specific plan)
    UnlimitedLeadItem(
        id = "demo_int_1",
        userId = "seed_f1",
        profileId = "seed_f1",
        memberName = "Ayesha Siddiqui",
        mobileNumber = "+91 98490 00011",
        email = "ayesha.s@qabiltoo.in",
        stage = UnlimitedLeadStage.INTERESTED,
        planId = "gold-3m",
        planName = "Gold — 3 Months",
        planPriceInr = 3999,
        followUpStatus = LeadFollowUpStatus.INTERESTED,
        followUpNotes = "Clicked Gold 3 Months; family discussing assisted matchmaking.",
        activityAt = "Today, 12:05 PM",
        isDemoRecord = true,
    ),
    UnlimitedLeadItem(
        id = "demo_int_2",
        userId = "seed_m2",
        profileId = "seed_m2",
        memberName = "Imran Qureshi",
        mobileNumber = "+91 98111 72045",
        email = "imran.q@qabiltoo.in",
        stage = UnlimitedLeadStage.INTERESTED,
        planId = "silver-6m",
        planName = "Silver — 6 Months",
        planPriceInr = 2999,
        followUpStatus = LeadFollowUpStatus.CONTACTED,
        followUpNotes = "Interested in 6-month plan; call back after 6 PM IST.",
        activityAt = "Today, 10:12 AM",
        isDemoRecord = true,
    ),
    UnlimitedLeadItem(
        id = "demo_int_3",
        userId = "seed_f3",
        profileId = "seed_f3",
        memberName = "Mariyam Sheikh",
        mobileNumber = "+966 55 319 8420",
        email = "mariyam.sa@qabiltoo.in",
        stage = UnlimitedLeadStage.INTERESTED,
        planId = "unlimited",
        planName = "Unlimited — Until Nikah",
        planPriceInr = 6999,
        followUpStatus = LeadFollowUpStatus.PENDING,
        followUpNotes = "Clicked Unlimited Plan from Riyadh; priority call needed.",
        activityAt = "Yesterday, 06:30 PM",
        isDemoRecord = true,
    ),
    // Category 3: Unlimited Plan Purchased Members
    UnlimitedLeadItem(
        id = "demo_pur_1",
        userId = "seed_m3",
        profileId = "seed_m3",
        memberName = "Danish Siddiqui",
        mobileNumber = "+91 98330 65120",
        email = "danish.s@qabiltoo.in",
        stage = UnlimitedLeadStage.PURCHASED,
        planId = "gold-3m",
        planName = "Gold — 3 Months",
        planPriceInr = 3999,
        membershipValidity = "3 Months (Active)",
        followUpStatus = LeadFollowUpStatus.CONVERTED,
        followUpNotes = "Gold membership activated; assigned relationship manager.",
        activityAt = "12 Dec 2026, 04:10 PM",
        isDemoRecord = true,
    ),
    UnlimitedLeadItem(
        id = "demo_pur_2",
        userId = "seed_f5",
        profileId = "seed_f5",
        memberName = "Sana Mirza",
        mobileNumber = "+91 99002 51890",
        email = "sana.m@qabiltoo.in",
        stage = UnlimitedLeadStage.PURCHASED,
        planId = "silver-3m",
        planName = "Silver — 3 Months",
        planPriceInr = 1799,
        membershipValidity = "3 Months (Active)",
        followUpStatus = LeadFollowUpStatus.CONVERTED,
        followUpNotes = "Completed payment and unlocked 5 verified contacts.",
        activityAt = "10 Dec 2026, 02:25 PM",
        isDemoRecord = true,
    ),
    UnlimitedLeadItem(
        id = "demo_pur_3",
        userId = "seed_m6",
        profileId = "seed_m6",
        memberName = "Hamza Ansari",
        mobileNumber = "+44 7700 900412",
        email = "hamza.uk@qabiltoo.in",
        stage = UnlimitedLeadStage.PURCHASED,
        planId = "unlimited",
        planName = "Unlimited — Until Nikah",
        planPriceInr = 6999,
        membershipValidity = "Until Nikah (Lifetime)",
        followUpStatus = LeadFollowUpStatus.CONVERTED,
        followUpNotes = "London NRI member — Elite Verified & Unlimited active.",
        activityAt = "08 Dec 2026, 07:50 PM",
        isDemoRecord = true,
    ),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminUnlimitedLeadsHeader(
    allLeads: List<UnlimitedLeadItem>,
    selectedCategory: UnlimitedLeadStage,
    onSelectCategory: (UnlimitedLeadStage) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
) {
    val visitorCount = allLeads.count { it.stage == UnlimitedLeadStage.VISITOR }
    val interestedCount = allLeads.count { it.stage == UnlimitedLeadStage.INTERESTED }
    val purchasedCount = allLeads.count { it.stage == UnlimitedLeadStage.PURCHASED }
    val totalRevenue = allLeads
        .filter { it.stage == UnlimitedLeadStage.PURCHASED }
        .sumOf { it.planPriceInr }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // KPI Summary Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LeadStatPill("Visitors", "$visitorCount", Color(0xFF2563EB), Modifier.weight(1f))
            LeadStatPill("Interested", "$interestedCount", Color(0xFFD97706), Modifier.weight(1f))
            LeadStatPill("Purchased", "$purchasedCount", QabiltooEmerald, Modifier.weight(1f))
        }

        if (totalRevenue > 0) {
            Surface(
                color = QabiltooEmerald.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, QabiltooEmerald.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            tint = QabiltooEmerald,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Tracked Unlimited Revenue",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        text = "₹$totalRevenue",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = QabiltooEmerald,
                    )
                }
            }
        }

        // 3 Separate Tracking Categories
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = selectedCategory == UnlimitedLeadStage.VISITOR,
                onClick = { onSelectCategory(UnlimitedLeadStage.VISITOR) },
                label = { Text("1. Plan Visitors ($visitorCount)") },
                modifier = Modifier.testTag("admin_leads_cat_visitor"),
            )
            FilterChip(
                selected = selectedCategory == UnlimitedLeadStage.INTERESTED,
                onClick = { onSelectCategory(UnlimitedLeadStage.INTERESTED) },
                label = { Text("2. Interested ($interestedCount)") },
                modifier = Modifier.testTag("admin_leads_cat_interested"),
            )
            FilterChip(
                selected = selectedCategory == UnlimitedLeadStage.PURCHASED,
                onClick = { onSelectCategory(UnlimitedLeadStage.PURCHASED) },
                label = { Text("3. Purchased ($purchasedCount)") },
                modifier = Modifier.testTag("admin_leads_cat_purchased"),
            )
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            placeholder = { Text("Search name, Profile ID, mobile, or plan...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_leads_search_input"),
        )
    }
}

@Composable
private fun LeadStatPill(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = tint.copy(alpha = 0.09f)),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = tint,
                fontWeight = FontWeight.Bold,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminUnlimitedLeadCard(
    lead: UnlimitedLeadItem,
    onOpenProfile: (String) -> Unit,
    onUpdateFollowUp: (LeadFollowUpStatus, String) -> Unit,
) {
    val context = LocalContext.current
    var showFollowUpDialog by remember { mutableStateOf(false) }

    if (showFollowUpDialog) {
        UpdateLeadFollowUpDialog(
            lead = lead,
            onDismiss = { showFollowUpDialog = false },
            onSave = { status, notes ->
                onUpdateFollowUp(status, notes)
                showFollowUpDialog = false
            },
        )
    }

    val statusColor = when (lead.followUpStatus) {
        LeadFollowUpStatus.PENDING -> Color(0xFFD97706)
        LeadFollowUpStatus.CONTACTED -> Color(0xFF2563EB)
        LeadFollowUpStatus.INTERESTED -> Color(0xFF7C3AED)
        LeadFollowUpStatus.CONVERTED -> QabiltooEmerald
        LeadFollowUpStatus.NOT_INTERESTED -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_lead_card_${lead.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = lead.memberName.ifBlank { "Qabiltoo Member" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Profile ID: ${lead.profileId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Mobile: ${lead.mobileNumber.ifBlank { "Not provided yet" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    color = statusColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = lead.followUpStatus.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            // Category-specific tracking details
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    when (lead.stage) {
                        UnlimitedLeadStage.VISITOR -> {
                            Text(
                                text = "Visited Unlimited Plans Page",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Visit Date & Time: ${lead.activityAt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        UnlimitedLeadStage.INTERESTED -> {
                            Text(
                                text = "Interested Plan: ${lead.planName.ifBlank { "Unlimited Plan" }}${if (lead.planPriceInr > 0) " (₹${lead.planPriceInr})" else ""}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = QabiltooGold,
                            )
                            Text(
                                text = "Clicked On: ${lead.activityAt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        UnlimitedLeadStage.PURCHASED -> {
                            Text(
                                text = "Purchased Plan: ${lead.planName.ifBlank { "Unlimited Plan" }} · Paid ₹${lead.planPriceInr}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = QabiltooEmerald,
                            )
                            Text(
                                text = "Purchase Date: ${lead.activityAt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Membership Validity: ${lead.membershipValidity.ifBlank { "Active" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                    if (lead.followUpNotes.isNotBlank()) {
                        Text(
                            text = "Note: ${lead.followUpNotes}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Admin Action Bar: Call Directly, View Profile, Update Follow-up
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        val dialTarget = lead.mobileNumber.ifBlank { WorldLocationData.GUIDANCE_PHONE_E164 }
                        WorldLocationData.openDialer(context, dialTarget)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = QabiltooEmerald),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_call_lead_${lead.id}"),
                ) {
                    Icon(Icons.Filled.Call, contentDescription = "Call Member", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call", maxLines = 1, softWrap = false)
                }

                OutlinedButton(
                    onClick = { onOpenProfile(lead.profileId) },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_view_lead_${lead.id}"),
                ) {
                    Icon(Icons.Filled.Person, contentDescription = "View Member", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Profile", maxLines = 1, softWrap = false)
                }

                OutlinedButton(
                    onClick = { showFollowUpDialog = true },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("admin_followup_lead_${lead.id}"),
                ) {
                    Icon(Icons.Filled.EditNote, contentDescription = "Update Follow-Up", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Follow-Up", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpdateLeadFollowUpDialog(
    lead: UnlimitedLeadItem,
    onDismiss: () -> Unit,
    onSave: (LeadFollowUpStatus, String) -> Unit,
) {
    var selectedStatus by remember(lead.id) { mutableStateOf(lead.followUpStatus) }
    var notes by remember(lead.id) { mutableStateOf(lead.followUpNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Update Follow-Up · ${lead.memberName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select current sales / guidance follow-up status:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LeadFollowUpStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label) },
                            modifier = Modifier.testTag("followup_status_${st.name.lowercase()}"),
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Follow-Up Notes") },
                    placeholder = { Text("e.g., Called member, interested in Gold 3M...") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedStatus, notes.trim()) },
                modifier = Modifier.testTag("save_lead_followup_button"),
            ) {
                Text("Save Status")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
