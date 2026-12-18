package com.example.qabiltoo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.qabiltoo.MembershipPlan
import com.example.qabiltoo.QabiltooContentData
import com.example.qabiltoo.WorldLocationData
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooGold

/**
 * Shown whenever a Free member taps "View Contact".
 * Encourages upgrading to an Unlimited Membership Plan, tracks plan interest clicks,
 * and allows instant activation or opening the full Pricing screen / Call for Guidance.
 */
@Composable
fun UnlimitedUpgradeDialog(
    memberDisplayName: String?,
    onDismiss: () -> Unit,
    onTrackPlanInterest: (MembershipPlan) -> Unit,
    onPurchasePlan: (MembershipPlan) -> Unit,
    onViewAllPlans: () -> Unit,
) {
    val context = LocalContext.current
    val featuredPlans = remember {
        QabiltooContentData.MEMBERSHIP_SECTIONS.flatMap { it.plans }
            .filter { it.id in setOf("silver-3m", "gold-3m", "silver-6m", "unlimited") }
    }
    var selectedPlanForConfirm by remember { mutableStateOf<MembershipPlan?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Surface(
                color = QabiltooGold.copy(alpha = 0.2f),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = "Unlimited Membership",
                    tint = QabiltooGold,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(28.dp),
                )
            }
        },
        title = {
            Text(
                text = "Upgrade to View Contact Details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = QabiltooEmerald,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Contact details${if (!memberDisplayName.isNullOrBlank()) " for $memberDisplayName" else ""} are exclusive to Unlimited members. Upgrade to connect directly with verified families.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                if (selectedPlanForConfirm != null) {
                    val chosen = selectedPlanForConfirm!!
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                        border = BorderStroke(1.5.dp, QabiltooEmerald),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Confirm ${chosen.name}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "₹${chosen.priceInr} • ${chosen.duration} • Unlock up to ${chosen.contactUnlocks} contacts",
                                style = MaterialTheme.typography.bodySmall,
                                color = QabiltooEmerald,
                                fontWeight = FontWeight.SemiBold,
                            )
                            chosen.features.take(4).forEach { feat ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = QabiltooEmerald,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(text = feat, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { selectedPlanForConfirm = null },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text("Back")
                                }
                                Button(
                                    onClick = { onPurchasePlan(chosen) },
                                    colors = ButtonDefaults.buttonColors(containerColor = QabiltooEmerald),
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .testTag("confirm_upgrade_plan_button"),
                                ) {
                                    Text("Activate ₹${chosen.priceInr}")
                                }
                            }
                        }
                    }
                } else {
                    featuredPlans.forEach { plan ->
                        Card(
                            onClick = {
                                onTrackPlanInterest(plan)
                                selectedPlanForConfirm = plan
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                width = if (plan.popular) 1.5.dp else 1.dp,
                                color = if (plan.popular) QabiltooGold else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("upgrade_popup_plan_${plan.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = plan.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "₹${plan.priceInr}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = QabiltooEmerald,
                                    )
                                }
                                Text(
                                    text = "${plan.duration} • ${plan.contactUnlocks} contact unlocks",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = plan.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                OutlinedButton(
                    onClick = { WorldLocationData.openDialer(context, WorldLocationData.GUIDANCE_PHONE_E164) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upgrade_popup_call_guidance"),
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call for Guidance (${WorldLocationData.GUIDANCE_PHONE_NUMBER})")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    onViewAllPlans()
                },
                modifier = Modifier.testTag("upgrade_popup_all_plans"),
            ) {
                Text("Compare All Plans")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Maybe Later")
            }
        },
    )
}
