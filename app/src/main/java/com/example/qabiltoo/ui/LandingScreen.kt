package com.example.qabiltoo.ui

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.qabiltoo.ExplorePage
import com.example.qabiltoo.MemberProfile
import com.example.qabiltoo.QabiltooContentData
import com.example.qabiltoo.QabiltooUiState
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold
import kotlinx.coroutines.delay

@Composable
fun LandingScreen(
    uiState: QabiltooUiState,
    isSignedIn: Boolean,
    onExploreClick: () -> Unit,
    onOpenMatchAssistant: () -> Unit,
    onOpenAuth: (Boolean) -> Unit,
    onEditProfileClick: () -> Unit,
    onProfileClick: (String) -> Unit,
    onOpenExplorePage: (ExplorePage) -> Unit,
    onRetrySync: () -> Unit,
    onRefreshAccountStatus: () -> Unit,
    onResendVerificationEmail: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val featured = uiState.discoverProfiles.take(6)
    val stories = uiState.allStories
    var storyIndex by rememberSaveable { mutableIntStateOf(0) }
    var newsletterEmail by rememberSaveable { mutableStateOf("") }
    var newsletterSubscribed by rememberSaveable { mutableStateOf(false) }

    // Rotate live activity ticker inside an isolated composable so only the ticker pill recomposes every 4s
    val tickerItems = remember(uiState.profiles.size) {
        val liveJoins = uiState.profiles.take(3).map {
            "${it.displayName} from ${it.city} is active on Qabiltoo"
        }
        (liveJoins + QabiltooContentData.ACTIVITY_TICKER_TEMPLATES).take(12)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Hero Section + Live Activity Ticker
        item {
            HeroBannerCard(
                isSignedIn = isSignedIn,
                tickerItems = tickerItems,
                onPrimaryAction = {
                    if (isSignedIn) onEditProfileClick() else onOpenAuth(true)
                },
                onSecondaryAction = onExploreClick,
                onSignInClick = { onOpenAuth(false) },
                onSignOut = onSignOut,
            )
        }

        // Quick Explore Navigation Pills (matches website Navbar links)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val quickLinks = listOf(
                    ExplorePage.APPROACH to "Our Approach",
                    ExplorePage.TRUST to "Trust & Safety",
                    ExplorePage.STORIES to "Stories",
                    ExplorePage.PRICING to "Membership",
                    ExplorePage.ABOUT to "About",
                    ExplorePage.FAQ to "FAQ",
                    ExplorePage.CONTACT to "Contact",
                )
                items(quickLinks) { (page, label) ->
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onOpenExplorePage(page) }
                            .testTag("explore_pill_${page.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            )
                        }
                    }
                }
            }
        }

        // Interactive 3D Nikah Rings Showcase
        item {
            Home3DShowcaseCard(onExploreClick = onExploreClick)
        }

        // AI Matchmaker Quick Launch Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenMatchAssistant)
                    .testTag("landing_open_ai_matchmaker"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, QabiltooGold.copy(alpha = 0.65f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(QabiltooEmeraldDeep, QabiltooEmerald))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_ai_matchmaker),
                            tint = QabiltooGold,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "Qabiltoo AI Matchmaker",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Type simple keywords like maslak, city, or job — get instant profile matches & suggestions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Call for Guidance — Direct Customer Support
        item {
            CallForGuidanceCard()
        }

        // Signed-in Sync Error & Account Card
        if (isSignedIn) {
            uiState.syncError?.let { errorMsg ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "Firestore Sync Notice",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Text(
                                text = errorMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            OutlinedButton(
                                onClick = onRetrySync,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("home_retry_sync_button"),
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Retry Sync")
                            }
                        }
                    }
                }
            }

            item {
                SignedInAccountCard(
                    uiState = uiState,
                    onEditProfileClick = onEditProfileClick,
                    onRefreshAccountStatus = onRefreshAccountStatus,
                    onResendVerificationEmail = onResendVerificationEmail,
                )
            }
        }

        // 2. Quranic Verse Banner (Surah Ar-Rum 30:21)
        item {
            QuranVerseCard()
        }

        // 3. Community Stats Strip
        item {
            CommunityStatsStrip()
        }

        // 4. Trust Badges ("Your trust is our amanah")
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderBlock(
                    arabic = "الأمانة",
                    eyebrow = "Trust & Safety",
                    title = "Your trust is our amanah",
                    description = "Four promises we keep with every family that joins Qabiltoo.",
                )
                QabiltooContentData.TRUST_PROMISES.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { promise ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(18.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = when (promise.title) {
                                            "Verified Profiles" -> Icons.Filled.Verified
                                            "Privacy Protected" -> Icons.Filled.Lock
                                            "Guardian Approved" -> Icons.Filled.Shield
                                            else -> Icons.Filled.Diversity3
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Text(
                                        text = promise.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = promise.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Our Islamic Approach Preview
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(22.dp),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "OUR ISLAMIC APPROACH",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Matchmaking the way Islam intended it",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Nikah is half of one's deen — too important to leave to chance, and too sacred to rush. Qabiltoo honours the sunnah: sincere intention, guarded interaction, and two families united in blessing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    QabiltooContentData.APPROACH_PREVIEW_VALUES.forEach { item ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Surface(
                                color = QabiltooGold.copy(alpha = 0.22f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .size(10.dp),
                            ) {}
                            Column {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = item.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { onOpenExplorePage(ExplorePage.APPROACH) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("landing_read_approach_button"),
                    ) {
                        Text("Read Our Approach")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // 6. Featured Verified Profiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Featured Members",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "Photos are private until connected",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = onExploreClick) {
                        Text("View all")
                    }
                }

                if (!isSignedIn) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "Member Directory Is Privacy-Gated",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            Text(
                                text = "To honour every family's modesty, live Firestore member profiles are visible only to signed-in Qabiltoo members. Sign in or create your free profile to browse verified families.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = { onOpenAuth(true) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("landing_directory_signin_button"),
                            ) {
                                Text("Create Free Profile / Sign In")
                            }
                        }
                    }
                } else if (featured.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text(
                            text = if (uiState.isLoading) {
                                "Syncing live verified profiles from Cloud Firestore..."
                            } else {
                                "Your profile is live! Invite or register another member account in your Firebase project to browse profiles and send halal proposals."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(featured, key = { it.id }) { member ->
                            FeaturedMemberTile(
                                profile = member,
                                photoUnlocked = uiState.isPhotoUnlocked(member.id),
                                onClick = { onProfileClick(member.id) },
                            )
                        }
                    }
                }
            }
        }

        // 7. Blessed Unions / Success Stories Carousel
        if (stories.isNotEmpty()) {
            item {
                val safeIndex = storyIndex.coerceIn(0, stories.lastIndex)
                val currentStory = stories[safeIndex]
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderBlock(
                    arabic = "قصص مباركة",
                    eyebrow = "Blessed Unions",
                    title = "Nikahs written, du'aas answered",
                    description = "Real couples who found each other the dignified way — with families involved and barakah throughout.",
                )
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenExplorePage(ExplorePage.STORIES) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(22.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FormatQuote,
                            contentDescription = null,
                            tint = QabiltooGold,
                            modifier = Modifier.size(28.dp),
                        )
                        Text(
                            text = currentStory.coupleNames,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "\"${currentStory.quote}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = "${currentStory.city}, ${currentStory.country}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Surface(
                                color = QabiltooGold.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(999.dp),
                            ) {
                                Text(
                                    text = "Married ${currentStory.marriedAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = {
                                        storyIndex = if (safeIndex == 0) stories.lastIndex else safeIndex - 1
                                    },
                                    modifier = Modifier.testTag("story_prev_button"),
                                ) {
                                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous story")
                                }
                                IconButton(
                                    onClick = {
                                        storyIndex = (safeIndex + 1) % stories.size
                                    },
                                    modifier = Modifier.testTag("story_next_button"),
                                ) {
                                    Icon(Icons.Filled.ChevronRight, contentDescription = "Next story")
                                }
                            }
                            TextButton(onClick = { onOpenExplorePage(ExplorePage.STORIES) }) {
                                Text("Read their stories →")
                            }
                        }
                    }
                }
            }
            }
        }

        // 8. Landing FAQ Accordion
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeaderBlock(
                    arabic = "سؤال وجواب",
                    eyebrow = "Good to Know",
                    title = "Questions, answered with honesty",
                    description = "Everything you and your family need to know before beginning this blessed journey.",
                )
                QabiltooContentData.LANDING_FAQS.forEach { faq ->
                    ExpandableFaqCard(faq = faq)
                }
                TextButton(
                    onClick = { onOpenExplorePage(ExplorePage.FAQ) },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text("Visit the full Help Centre →")
                }
            }
        }

        // 9. CTA Banner ("Your nikah is written — we help you find it")
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(QabiltooEmeraldDeep, QabiltooEmerald, QabiltooEmeraldDeep),
                        ),
                    )
                    .padding(22.dp),
            ) {
                IslamicGeometricPattern(
                    modifier = Modifier.matchParentSize(),
                    lineColor = Color.White.copy(alpha = 0.08f),
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "رِزْقٌ مَكْتُوب",
                        style = MaterialTheme.typography.headlineSmall,
                        color = QabiltooGold,
                    )
                    Text(
                        text = "Your nikah is written — we help you find it",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Trust in Allah, take the dignified first step. Join thousands of families who began with a single Salaam — free, private and blessed with barakah.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = { if (isSignedIn) onExploreClick() else onOpenAuth(true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QabiltooGold,
                            contentColor = QabiltooEmeraldDeep,
                        ),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cta_begin_free_button"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSignedIn) "Explore Verified Profiles" else "Begin Free — Create Profile",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    OutlinedButton(
                        onClick = { onOpenExplorePage(ExplorePage.PRICING) },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("cta_explore_membership_button"),
                    ) {
                        Text("Explore Membership")
                    }
                }
            }
        }

        // 10. Footer
        item {
            QabiltooFooter(
                newsletterEmail = newsletterEmail,
                newsletterSubscribed = newsletterSubscribed,
                onNewsletterEmailChange = { newsletterEmail = it },
                onSubscribe = {
                    if (newsletterEmail.contains("@")) newsletterSubscribed = true
                },
                onOpenExplorePage = onOpenExplorePage,
            )
        }
    }
}

@Composable
private fun HeroBannerCard(
    isSignedIn: Boolean,
    tickerItems: List<String>,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit,
    onSignInClick: () -> Unit,
    onSignOut: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(QabiltooEmeraldDeep),
    ) {
        AsyncDrawableImage(
            drawableRes = R.drawable.img_hero_nikah_1797078056871,
            contentDescription = stringResource(R.string.cd_hero_art),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            QabiltooEmeraldDeep.copy(alpha = 0.72f),
                            QabiltooEmerald.copy(alpha = 0.88f),
                            QabiltooEmeraldDeep.copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    QabiltooBrandWordmark(dark = true, fontSize = 25.sp)
                    Text(
                        text = QabiltooContentData.HERO_ARABIC + " · HALAL MATRIMONY",
                        style = MaterialTheme.typography.labelSmall,
                        color = QabiltooGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isSignedIn) {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onSignOut)
                            .testTag("home_sign_out_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = stringResource(R.string.cd_sign_out),
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Sign Out",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                } else {
                    Surface(
                        color = QabiltooGold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onSignInClick)
                            .testTag("home_sign_in_button"),
                    ) {
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.labelMedium,
                            color = QabiltooGold,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Text(
                text = QabiltooContentData.HERO_EYEBROW,
                style = MaterialTheme.typography.labelLarge,
                color = QabiltooGold,
            )

            Text(
                text = buildAnnotatedString {
                    append(QabiltooContentData.HERO_TITLE_PREFIX)
                    withStyle(SpanStyle(color = QabiltooGold)) {
                        append(QabiltooContentData.HERO_TITLE_ACCENT)
                    }
                },
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
            )

            Text(
                text = QabiltooContentData.HERO_SUBTITLE,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onPrimaryAction,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QabiltooGold,
                        contentColor = QabiltooEmeraldDeep,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .weight(1.15f)
                        .height(48.dp)
                        .testTag("hero_primary_cta"),
                ) {
                    Text(
                        text = if (isSignedIn) "My Profile" else "Create Free Profile",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onSecondaryAction,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_secondary_cta"),
                ) {
                    Text(
                        text = "Meet Members",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Text(
                text = QabiltooContentData.HERO_TRUST_PILLS.joinToString("  ·  "),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.82f),
            )

            LiveActivityTickerPill(tickerItems = tickerItems)
        }
    }
}

@Composable
private fun LiveActivityTickerPill(
    tickerItems: List<String>,
) {
    var tickerIndex by remember { mutableIntStateOf(0) }
    val isRobolectric = remember { Build.FINGERPRINT.equals("robolectric", ignoreCase = true) }
    LaunchedEffect(tickerItems.size, isRobolectric) {
        if (tickerItems.size <= 1 || isRobolectric) return@LaunchedEffect
        while (true) {
            delay(4000L)
            tickerIndex = (tickerIndex + 1) % tickerItems.size
        }
    }
    val tickerText = tickerItems.getOrNull(tickerIndex % tickerItems.size.coerceAtLeast(1)).orEmpty()
    Surface(
        color = Color.Black.copy(alpha = 0.30f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.PersonAdd,
                contentDescription = null,
                tint = QabiltooGold,
                modifier = Modifier.size(15.dp),
            )
            AnimatedContent(targetState = tickerText, label = "activity_ticker") { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SignedInAccountCard(
    uiState: QabiltooUiState,
    onEditProfileClick: () -> Unit,
    onRefreshAccountStatus: () -> Unit,
    onResendVerificationEmail: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.myProfile?.displayName ?: "Complete Your Profile",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = uiState.currentUserEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                uiState.myProfile?.let { profile ->
                    VerificationBadgeChip(tier = profile.tier)
                }
            }
            if (!uiState.emailVerified) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Email not verified yet",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        Row {
                            TextButton(onClick = onRefreshAccountStatus) { Text("Refresh") }
                            TextButton(onClick = onResendVerificationEmail) { Text("Resend") }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = onEditProfileClick,
                contentPadding = PaddingValues(horizontal = 12.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("home_edit_profile_button"),
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Edit Public Profile & Private Wali Contact",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun CommunityStatsStrip() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(QabiltooEmeraldDeep, QabiltooEmerald)))
            .padding(18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                QabiltooContentData.COMMUNITY_STATS.take(2).forEach { (num, lbl) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                    ) {
                        Text(
                            text = num,
                            style = MaterialTheme.typography.headlineMedium,
                            color = QabiltooGold,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                QabiltooContentData.COMMUNITY_STATS.drop(2).forEach { (num, lbl) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                    ) {
                        Text(
                            text = num,
                            style = MaterialTheme.typography.headlineMedium,
                            color = QabiltooGold,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            Text(
                text = "Figures shown are illustrative sample data",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun SectionHeaderBlock(
    arabic: String,
    eyebrow: String,
    title: String,
    description: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text = arabic, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
        Text(
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FeaturedMemberTile(
    profile: MemberProfile,
    photoUnlocked: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .width(260.dp)
            .clickable(onClick = onClick)
            .testTag("featured_card_${profile.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PrivacyAvatarCard(profile = profile, photoUnlocked = photoUnlocked, size = 62.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "${profile.displayName}, ${profile.age}",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = profile.profession,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${profile.city} • ${profile.maritalStatus}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                VerificationBadgeChip(tier = profile.tier)
                TrustScorePill(score = profile.trustScore)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QabiltooFooter(
    newsletterEmail: String,
    newsletterSubscribed: Boolean,
    onNewsletterEmailChange: (String) -> Unit,
    onSubscribe: () -> Unit,
    onOpenExplorePage: (ExplorePage) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(QabiltooEmeraldDeep)
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            QabiltooBrandWordmark(dark = true, fontSize = 22.sp)
            Text(
                text = "السلام عليكم ورحمة الله",
                style = MaterialTheme.typography.titleMedium,
                color = QabiltooGold,
            )
            Text(
                text = "Qabiltoo — Where faith finds its forever. Dignified, guardian-approved Muslim matrimony built as an amanah.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.Mail, contentDescription = null, tint = QabiltooGold, modifier = Modifier.size(16.dp))
                Text(text = "care@qabiltoo.in", style = MaterialTheme.typography.bodySmall, color = Color.White)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = QabiltooGold, modifier = Modifier.size(16.dp))
                Text(
                    text = "Okhla, New Delhi, India, 110025",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                )
            }

            // Explore links
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(
                    ExplorePage.APPROACH to "Approach",
                    ExplorePage.TRUST to "Trust",
                    ExplorePage.PRICING to "Pricing",
                    ExplorePage.ABOUT to "About",
                    ExplorePage.CONTACT to "Contact",
                ).forEach { (page, label) ->
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onOpenExplorePage(page) },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = QabiltooGold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Text(
                text = "Monthly reminders & nikah wisdom — no spam, ever",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f),
            )
            if (newsletterSubscribed) {
                Surface(
                    color = QabiltooGold.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, tint = QabiltooGold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Jazak Allah khair — you're subscribed.",
                            style = MaterialTheme.typography.labelMedium,
                            color = QabiltooGold,
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newsletterEmail,
                        onValueChange = onNewsletterEmailChange,
                        placeholder = { Text("your@email.com", color = Color.White.copy(alpha = 0.55f)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = QabiltooGold,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                            cursorColor = QabiltooGold,
                        ),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.weight(1f),
                    )
                    Button(
                        onClick = onSubscribe,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QabiltooGold,
                            contentColor = QabiltooEmeraldDeep,
                        ),
                        shape = CircleShape,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("footer_newsletter_subscribe"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Subscribe", modifier = Modifier.size(18.dp))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = QabiltooGold, modifier = Modifier.size(13.dp))
                Text(
                    text = "Made for the Ummah · Privacy · Terms · Halal by design",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
