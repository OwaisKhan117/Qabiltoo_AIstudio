package com.example.qabiltoo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.qabiltoo.ExplorePage
import com.example.qabiltoo.FaqEntry
import com.example.qabiltoo.MembershipPlan
import com.example.qabiltoo.QabiltooContentData
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold
import java.text.NumberFormat
import java.util.Locale

private fun formatInr(amount: Int): String =
    "₹" + NumberFormat.getNumberInstance(Locale("en", "IN")).format(amount)

@Composable
fun PricingScreen(
    selectedPlanName: String?,
    isSignedIn: Boolean,
    onBack: () -> Unit,
    onSelectPlan: (MembershipPlan) -> Unit,
    onRequireAuth: () -> Unit,
    onTrackPlanVisit: () -> Unit = {},
    onTrackPlanInterest: (MembershipPlan) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    var selectedSectionIndex by rememberSaveable { mutableIntStateOf(0) }
    var pendingPlan by remember { mutableStateOf<MembershipPlan?>(null) }
    val activeSection = QabiltooContentData.MEMBERSHIP_SECTIONS[selectedSectionIndex]

    LaunchedEffect(isSignedIn) {
        if (isSignedIn) {
            onTrackPlanVisit()
        }
    }

    pendingPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { pendingPlan = null },
            title = { Text(text = plan.name, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${formatInr(plan.priceInr)} · ${plan.duration}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = plan.tagline,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (isSignedIn) {
                            "Confirming activates your chosen Unlimited Membership tier in Cloud Firestore so you can unlock direct contact details and full benefits."
                        } else {
                            "Sign in or create your free Qabiltoo profile first to activate this Unlimited Membership plan."
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val chosen = plan
                        pendingPlan = null
                        if (isSignedIn) onSelectPlan(chosen) else onRequireAuth()
                    },
                    modifier = Modifier.testTag("confirm_membership_plan"),
                ) {
                    Text(if (isSignedIn) "Activate Plan" else "Sign In to Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPlan = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        ExplorePageTopBar(title = "Membership & Pricing", onBack = onBack)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "العضوية",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = "Transparent, dignified plans",
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Creating a profile, browsing matches, sending proposals and earning verification badges are always free. Upgrade only when you want contact unlocks, advanced filters or family-assisted matchmaking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (!selectedPlanName.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = "Current Plan Preference: $selectedPlanName",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QabiltooContentData.MEMBERSHIP_SECTIONS.forEachIndexed { idx, section ->
                        FilterChip(
                            selected = selectedSectionIndex == idx,
                            onClick = { selectedSectionIndex = idx },
                            label = {
                                Text(
                                    text = section.title,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pricing_tab_${section.id}"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = activeSection.caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            items(activeSection.plans, key = { it.id }) { plan ->
                val isCurrent = selectedPlanName == plan.name
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plan_card_${plan.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (plan.popular) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                    ),
                    border = BorderStroke(
                        width = if (plan.popular) 2.dp else 1.dp,
                        color = if (plan.popular) QabiltooGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                    ),
                    shape = RoundedCornerShape(22.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = plan.shortName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = plan.duration,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (plan.popular) {
                                Surface(
                                    color = QabiltooGold,
                                    shape = RoundedCornerShape(999.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.WorkspacePremium,
                                            contentDescription = null,
                                            tint = QabiltooEmeraldDeep,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "MOST POPULAR",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = QabiltooEmeraldDeep,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = formatInr(plan.priceInr),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            val monthly = plan.durationMonths?.let { plan.priceInr / it }
                            if (monthly != null) {
                                Text(
                                    text = "(${formatInr(monthly)}/mo)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 5.dp),
                                )
                            } else {
                                Text(
                                    text = "one-time · no expiry",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(bottom = 5.dp),
                                )
                            }
                        }

                        Text(
                            text = plan.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        plan.features.forEach { feat ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp),
                                )
                                Text(
                                    text = feat,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (isSignedIn) onTrackPlanInterest(plan)
                                pendingPlan = plan
                            },
                            colors = if (plan.popular) {
                                ButtonDefaults.buttonColors(
                                    containerColor = QabiltooGold,
                                    contentColor = QabiltooEmeraldDeep,
                                )
                            } else {
                                ButtonDefaults.buttonColors()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("select_plan_${plan.id}"),
                        ) {
                            Text(
                                text = if (isCurrent) "Selected Plan" else "Choose ${plan.shortName}",
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            item {
                CallForGuidanceCard()
            }

            item {
                Text(
                    text = "Membership & Billing Questions",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            items(QabiltooContentData.BILLING_FAQS, key = { it.question }) { faq ->
                ExpandableFaqCard(faq = faq)
            }
        }
    }
}

@Composable
fun InfoHubScreen(
    initialPage: ExplorePage,
    onBack: () -> Unit,
    onSwitchPage: (ExplorePage) -> Unit,
    onBeginJourney: () -> Unit,
    onSupportSubmitted: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val activeInfoPage = when (initialPage) {
        ExplorePage.ABOUT, ExplorePage.FAQ, ExplorePage.CONTACT -> initialPage
        else -> ExplorePage.ABOUT
    }

    Column(modifier = modifier.fillMaxSize()) {
        ExplorePageTopBar(title = activeInfoPage.title, onBack = onBack)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                ExplorePage.ABOUT to "About Us",
                ExplorePage.FAQ to "Help & FAQ",
                ExplorePage.CONTACT to "Contact",
            ).forEach { (page, label) ->
                FilterChip(
                    selected = activeInfoPage == page,
                    onClick = { onSwitchPage(page) },
                    label = {
                        Text(
                            text = label,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("info_tab_${page.name.lowercase()}"),
                )
            }
        }

        when (activeInfoPage) {
            ExplorePage.ABOUT -> AboutContent(onBeginJourney = onBeginJourney, modifier = Modifier.weight(1f))
            ExplorePage.FAQ -> HelpCentreFaqContent(modifier = Modifier.weight(1f))
            ExplorePage.CONTACT -> ContactSupportContent(
                onOpenFaq = { onSwitchPage(ExplorePage.FAQ) },
                onSubmitted = onSupportSubmitted,
                modifier = Modifier.weight(1f),
            )
            else -> Unit
        }
    }
}

@Composable
private fun AboutContent(
    onBeginJourney: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "عنّا", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
                Text(
                    text = "A matrimonial platform built as an amanah",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Qabiltoo exists for one purpose: to help Muslim families find righteous matches for their sons and daughters — with dignity, involvement and trust. Not engagement metrics, not swipes. Nikah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(22.dp),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(text = "حكايتنا · Our story", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Qabiltoo began in Mumbai in 2024, around a dining table after a family nikah — where four of us, all Muslims frustrated with casual apps, compared notes. One had deleted three matrimonial apps in a month. One's sister had been asked for photos before anyone had spoken to her wali. All of us had watched elders lament that finding a spouse had stopped feeling like a family's duaa and started feeling like a marketplace.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "So we built the thing we wished existed: proposals instead of swipes, blurred photos until acceptance, guardians with their own dashboard, verification reviewed by humans from our own community — and not a single casual word anywhere in the product.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "We are Muslims first, builders second. Everything on Qabiltoo must be something we would gladly show our own mothers — and we mean that literally: our mothers use it.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        item {
            Text(text = "The values we hold", style = MaterialTheme.typography.titleLarge)
        }

        items(QabiltooContentData.ABOUT_VALUES, key = { it.title }) { value ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = value.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = value.body,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(QabiltooEmeraldDeep, QabiltooEmerald)))
                    .padding(18.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        listOf("28" to "Countries", "400+" to "Cities", "12,400+" to "Families served").forEach { (num, lbl) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp),
                            ) {
                                Text(
                                    text = num,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = QabiltooGold,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                    Text(
                        text = "Illustrative sample data — live figures shared on request.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        item {
            Text(text = "The people behind it", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QabiltooContentData.ABOUT_TEAM.take(2).forEach { member ->
                    TeamCard(member.role, member.initials, member.note, Modifier.weight(1f).fillMaxHeight())
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QabiltooContentData.ABOUT_TEAM.drop(2).forEach { member ->
                    TeamCard(member.role, member.initials, member.note, Modifier.weight(1f).fillMaxHeight())
                }
            }
        }

        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "بارك الله فيكم", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
                Text(
                    text = "However you begin, may Allah write for you a spouse who is the coolness of your eyes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onBeginJourney,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("Join Qabiltoo free")
                }
            }
        }
    }
}

@Composable
private fun TeamCard(role: String, initials: String, note: String, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(QabiltooEmeraldDeep),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = initials, style = MaterialTheme.typography.titleLarge, color = QabiltooGold)
            }
            Text(
                text = role,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = note,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun HelpCentreFaqContent(modifier: Modifier = Modifier) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) QabiltooContentData.HELP_CENTRE_FAQS
        else QabiltooContentData.HELP_CENTRE_FAQS.filter {
            it.question.contains(query, ignoreCase = true) || it.answer.contains(query, ignoreCase = true)
        }
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search questions about verification, wali, privacy...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("faq_search_input"),
            )
        }
        items(filtered, key = { it.question }) { faq ->
            ExpandableFaqCard(faq = faq)
        }
    }
}

@Composable
private fun ContactSupportContent(
    onOpenFaq: () -> Unit,
    onSubmitted: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var topic by rememberSaveable { mutableStateOf(QabiltooContentData.CONTACT_TOPICS.first()) }
    var message by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "تواصل · We're here to help", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                Text(
                    text = "Questions about verification, billing, a safety concern, or a success story to share — call or write to us and a real person will help.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            CallForGuidanceCard()
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(20.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "Send us a message", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "All fields are read by our Mumbai team — nothing is automated.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; error = null },
                        label = { Text("Your name (e.g. Fatima Khan)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; error = null },
                        label = { Text("Email") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(text = "Topic", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(QabiltooContentData.CONTACT_TOPICS) { t ->
                            FilterChip(
                                selected = topic == t,
                                onClick = { topic = t },
                                label = { Text(t) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it; error = null },
                        label = { Text("Message") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    error?.let {
                        Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    Button(
                        onClick = {
                            if (name.isBlank() || email.isBlank() || message.isBlank()) {
                                error = "Please share your name, email and message so we can help."
                            } else {
                                name = ""
                                email = ""
                                message = ""
                                onSubmitted("Jazak Allah khair — our team responds within 24 hours (safety concerns even sooner).")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("contact_send_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send message")
                    }
                    Text(
                        text = "Please never share financial details in messages — our team will never ask for them.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        items(QabiltooContentData.CONTACT_CARDS, key = { it.title }) { card ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(text = card.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(text = card.primaryLine, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Text(text = card.secondaryLine, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = QabiltooGold.copy(alpha = 0.14f)),
                border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(text = "Safety concerns are prioritised", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Reports involving safety, fraud or harassment jump to the top of our queue and are reviewed by a senior moderator within hours — day or night.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenFaq,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("Browse the FAQ first →")
            }
        }
    }
}

@Composable
fun ExpandableFaqCard(
    faq: FaqEntry,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable(faq.question) { mutableStateOf(false) }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = faq.question,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse answer" else "Expand answer",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            if (expanded) {
                Text(
                    text = faq.answer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
