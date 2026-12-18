package com.example.qabiltoo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WorkspacePremium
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
import com.example.qabiltoo.QabiltooUiState
import com.example.qabiltoo.ReportStatus
import com.example.qabiltoo.VerificationDecision
import com.example.qabiltoo.VerificationQueueItem
import com.example.qabiltoo.VerificationTier
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemberProfileTabScreen(
    uiState: QabiltooUiState,
    onEditProfile: () -> Unit,
    onUpdatePhotos: (List<String>, String) -> Unit,
    onPreviewPublicProfile: (String) -> Unit,
    onSubmitVerification: (String, String, VerificationTier) -> Unit,
    onOpenExplorePage: (ExplorePage) -> Unit,
    onOpenAdminConsole: () -> Unit,
    onRefreshAccountStatus: () -> Unit,
    onResendVerificationEmail: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val myProfile = uiState.myProfile
    val privateContact = uiState.myPrivateContact
    val mySubmissions = uiState.verificationQueue.filter { it.profileId == uiState.currentUserId }
    val pendingAdminReviews = uiState.verificationQueue.count { it.decision == VerificationDecision.PENDING }
    val openAdminReports = uiState.moderationReports.count { it.status == ReportStatus.OPEN }
    val accountIdentity = uiState.currentUserEmail.ifBlank {
        uiState.currentUserPhone.ifBlank { privateContact?.phone.orEmpty().ifBlank { "Qabiltoo Member" } }
    }

    var docSummary by rememberSaveable { mutableStateOf("Government ID (Aadhaar / Passport) + Selfie") }
    var waliNote by rememberSaveable { mutableStateOf("Father / Family reference confirmed") }
    var requestedTier by rememberSaveable { mutableStateOf(VerificationTier.GOLD) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Member Hero Card with Trust Ring & Badge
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
                    .padding(20.dp),
            ) {
                IslamicGeometricPattern(
                    modifier = Modifier.matchParentSize(),
                    lineColor = QabiltooGold.copy(alpha = 0.14f),
                )
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            if (myProfile != null) {
                                PrivacyAvatarCard(
                                    profile = myProfile,
                                    photoUnlocked = true,
                                    size = 68.dp,
                                )
                            } else {
                                Surface(
                                    color = QabiltooGold.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.size(68.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = QabiltooGold,
                                        modifier = Modifier.padding(16.dp),
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = myProfile?.let { "${it.displayName}, ${it.age}" } ?: "Complete Your Profile",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = myProfile?.let { "${it.profession} • ${it.city}, ${it.country}" } ?: accountIdentity,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                myProfile?.let {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        VerificationBadgeChip(tier = it.tier)
                                        ProfileManagementBadge(createdBy = it.createdBy, darkSurface = true)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TrustRingGauge(
                            score = myProfile?.trustScore ?: 45,
                            size = 66.dp,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onEditProfile,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = QabiltooGold,
                                contentColor = QabiltooEmeraldDeep,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(48.dp)
                                .testTag("profile_tab_edit_button"),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (myProfile == null) "Create Profile" else "Edit Profile",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (myProfile != null) {
                            OutlinedButton(
                                onClick = { onPreviewPublicProfile(myProfile.id) },
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("profile_tab_preview_button"),
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Preview", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }

        // 2. Quick Stats Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ProfileStatTile("Proposals", "${uiState.allProposals.size}", Modifier.weight(1f))
                ProfileStatTile("Matches", "${uiState.mutualMatchIds.size}", Modifier.weight(1f))
                ProfileStatTile(
                    label = "Plan",
                    value = privateContact?.selectedPlan?.substringBefore(" ")?.ifBlank { "Free" } ?: "Free",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 3. Multi-Photo Gallery & Privacy Manager (2–3 photos)
        if (myProfile != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "My Photos & Privacy",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        MultiPhotoGalleryManager(
                            photos = myProfile.photoGallery,
                            photoPrivacy = myProfile.photoPrivacy,
                            onPhotosChange = { updated -> onUpdatePhotos(updated, myProfile.photoPrivacy) },
                            onPrivacyChange = { privacy -> onUpdatePhotos(myProfile.photoGallery, privacy) },
                        )
                    }
                }
            }
        }

        // 4. Admin Operations Entry (visible ONLY to verified Admins — never regular members)
        if (uiState.isAdmin) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = QabiltooGold.copy(alpha = 0.16f)),
                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "Qabiltoo Admin Panel",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = "${uiState.unlimitedLeads.size} Unlimited leads · $pendingAdminReviews pending verifications · $openAdminReports open reports",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onOpenAdminConsole,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_open_admin_console"),
                        ) {
                            Text("Open Admin Panel & Unlimited Tracking")
                        }
                    }
                }
            }
        }

        // 5. Call for Guidance — Qabiltoo Customer Support
        item {
            CallForGuidanceCard()
        }

        // 6. Membership & Account Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Account & Membership", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = accountIdentity,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (uiState.isUnlimitedMember && !privateContact?.membershipValidUntil.isNullOrBlank()) {
                                Text(
                                    text = "${privateContact?.selectedPlan} · Valid until ${privateContact?.membershipValidUntil}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QabiltooEmerald,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        val verifiedBadge = uiState.emailVerified
                        Surface(
                            color = if (verifiedBadge) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = if (uiState.emailVerified) "Email Verified" else "Unverified",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (verifiedBadge) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                },
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    if (!uiState.emailVerified && uiState.currentUserEmail.isNotBlank()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            TextButton(onClick = onResendVerificationEmail) { Text("Resend Verification Email") }
                            TextButton(onClick = onRefreshAccountStatus) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Refresh")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onOpenExplorePage(ExplorePage.PRICING) },
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_membership_button"),
                        ) {
                            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Unlimited Plans", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onOpenExplorePage(ExplorePage.TRUST) },
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_trust_guide_button"),
                        ) {
                            Text("Trust Guide", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // 7. Public Bio, Deen, Dedicated Family Details & Private Wali Summary
        if (myProfile != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Mosque, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text(text = "My Profile Details", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "${myProfile.height} · ${myProfile.maritalStatus} · ${myProfile.education}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${myProfile.sectAndPractice} · Namaz Commitment: ${myProfile.prayerHabit} · Quran: ${myProfile.quranLevel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Location: ${myProfile.city}, ${myProfile.state}, ${myProfile.country} · Relocate: ${if (myProfile.openToRelocate) "Yes" else "No"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = myProfile.bio,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Dedicated Family Details Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(18.dp),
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.Diversity3, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(text = "Family Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = onEditProfile) { Text("Update") }
                        }
                        if (myProfile.fatherName.isNotBlank()) {
                            Text(text = "Father's Name: ${myProfile.fatherName}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (myProfile.motherName.isNotBlank()) {
                            Text(text = "Mother's Name: ${myProfile.motherName}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (myProfile.resolvedFatherOccupation.isNotBlank()) {
                            Text(
                                text = "Father's Occupation: ${myProfile.resolvedFatherOccupation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Text(
                            text = "Siblings: ${myProfile.brothersCount} Brother(s) · ${myProfile.sistersCount} Sister(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (myProfile.familySummary.isNotBlank()) {
                            Text(
                                text = myProfile.familySummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text(text = "Private Family & Wali Settings", style = MaterialTheme.typography.titleMedium)
                            }
                            ProfileManagementBadge(createdBy = myProfile.createdBy)
                        }
                        Text(
                            text = "Stored privately — never exposed on public directory cards.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Diversity3, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Wali (${myProfile.waliRelation}): ${privateContact?.waliName?.ifBlank { "Not added yet" } ?: "Not added yet"}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Text(
                            text = "Private Phone: ${privateContact?.phone?.ifBlank { uiState.currentUserPhone.ifBlank { "Not added yet" } } ?: "Not added yet"} · Include Wali from start: ${if (privateContact?.includeWaliFromStart != false) "Yes" else "No"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // 8. Member ID & Wali Verification Center
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(text = "Upgrade Your Verification Badge (Free)", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Every verification request is reviewed by a human moderator within 24 hours. Badges are earned, never sold.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FilterChip(
                            selected = requestedTier == VerificationTier.GREEN,
                            onClick = { requestedTier = VerificationTier.GREEN },
                            label = { Text("Verified & Active") },
                        )
                        FilterChip(
                            selected = requestedTier == VerificationTier.GOLD,
                            onClick = { requestedTier = VerificationTier.GOLD },
                            label = { Text("Elite Verified") },
                        )
                    }

                    OutlinedTextField(
                        value = docSummary,
                        onValueChange = { docSummary = it },
                        label = { Text("Document Reference (Aadhaar / Passport / Edu)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = waliNote,
                        onValueChange = { waliNote = it },
                        label = { Text("Wali / Family Reference Note") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Button(
                        onClick = { onSubmitVerification(docSummary, waliNote, requestedTier) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_verification_button"),
                    ) {
                        Text("Submit Verification Request")
                    }
                }
            }
        }

        if (mySubmissions.isNotEmpty()) {
            item {
                Text(
                    text = "Your Verification Requests",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            items(mySubmissions, key = { it.id }) { submission ->
                MemberSubmissionStatusCard(item = submission)
            }
        }

        // 9. Sign Out Button
        item {
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_tab_sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }
        }
    }
}

@Composable
private fun ProfileStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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

@Composable
private fun MemberSubmissionStatusCard(item: VerificationQueueItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VerificationBadgeChip(tier = item.targetTier)
                Text(
                    text = item.submittedAt,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = item.documentType, style = MaterialTheme.typography.bodySmall)
            val statusText = when (item.decision) {
                VerificationDecision.PENDING -> "Pending review by Qabiltoo moderation team (within 24h)"
                VerificationDecision.APPROVED -> "Approved — upgraded to ${item.targetTier.label}"
                VerificationDecision.REJECTED -> "Flagged for clearer document re-submission"
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
