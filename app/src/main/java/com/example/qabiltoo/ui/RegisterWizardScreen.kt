package com.example.qabiltoo.ui

import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diversity3
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.qabiltoo.QabiltooSeedMembers
import com.example.qabiltoo.VerificationTier
import com.example.qabiltoo.data.QabiltooFirestoreRepository
import com.example.qabiltoo.data.onGoogleSignInClicked
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val STEP_TITLES = listOf(
    "Welcome & Intent",
    "Account & Contact",
    "Basic Details",
    "Faith & Practice",
    "Career & Family",
    "Photo & Preview",
    "ID Verification",
    "Barakallahu Feek",
)

private val ID_DOC_TYPES = listOf("Aadhaar", "Passport", "Driving Licence")

@Composable
fun RegisterWizardScreen(
    onBack: (() -> Unit)?,
    onSwitchToSignIn: () -> Unit,
    onSignUpInProgressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { QabiltooFirestoreRepository(context) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var step by rememberSaveable { mutableIntStateOf(1) }

    // Step 1 — Intent
    var onBehalfOf by rememberSaveable { mutableStateOf("self") }
    var gender by rememberSaveable { mutableStateOf("female") }

    // Step 2 — Google Account & Private Contact
    var phone by rememberSaveable { mutableStateOf("") }
    var connectedGoogleEmail by rememberSaveable {
        mutableStateOf(Firebase.auth.currentUser?.email.orEmpty())
    }
    var isConnectingGoogle by remember { mutableStateOf(false) }

    // Step 3 — Basic Details
    var fullName by rememberSaveable {
        mutableStateOf(Firebase.auth.currentUser?.displayName.orEmpty())
    }
    var ageText by rememberSaveable { mutableStateOf("26") }
    var height by rememberSaveable { mutableStateOf("5 ft 5 in") }
    var maritalStatus by rememberSaveable { mutableStateOf("Never Married") }
    var state by rememberSaveable { mutableStateOf("Maharashtra") }
    var city by rememberSaveable { mutableStateOf("Mumbai") }
    var relocate by rememberSaveable { mutableStateOf(true) }

    // Step 4 — Faith & Practice
    var sect by rememberSaveable { mutableStateOf("Sunni") }
    var religiousLevel by rememberSaveable { mutableStateOf("Practicing") }
    var maslak by rememberSaveable { mutableStateOf("Prefer not to say") }
    var maslakOther by rememberSaveable { mutableStateOf("") }
    var namaz by rememberSaveable { mutableStateOf("5 times daily") }
    var quranLevel by rememberSaveable { mutableStateOf("Reads regularly") }
    var hijab by rememberSaveable { mutableStateOf("Yes, always") }

    // Step 5 — Career, Bio & Family
    var educationLevel by rememberSaveable { mutableStateOf("Master") }
    var educationDetail by rememberSaveable { mutableStateOf("") }
    var profession by rememberSaveable { mutableStateOf("") }
    var income by rememberSaveable { mutableStateOf("₹10–15 LPA") }
    var nikahTimeline by rememberSaveable { mutableStateOf("Within 6–12 months") }
    var about by rememberSaveable { mutableStateOf("") }
    var partnerPreference by rememberSaveable { mutableStateOf("") }
    var familyInfo by rememberSaveable { mutableStateOf("") }
    var waliRelation by rememberSaveable { mutableStateOf("Father") }
    var waliName by rememberSaveable { mutableStateOf("") }
    var waliPhone by rememberSaveable { mutableStateOf("") }
    var includeWaliFromStart by rememberSaveable { mutableStateOf(true) }

    // Step 6 — Photo (on-device preview using Android Photo Picker — zero storage permission)
    var selectedPhotoUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var showPreview by rememberSaveable { mutableStateOf(true) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPhotoUriString = uri.toString()
        }
    }

    // Step 7 — Free ID Verification
    var selectedDocType by rememberSaveable { mutableStateOf("Aadhaar") }
    var submitIdNow by rememberSaveable { mutableStateOf(true) }
    var idReferenceNote by rememberSaveable { mutableStateOf("Government photo ID ready for 24h moderator review") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    BackHandler {
        when {
            step == 8 -> onSignUpInProgressChange(false)
            step > 1 -> {
                errorMessage = null
                step -= 1
            }
            onBack != null -> onBack()
        }
    }

    fun validateCurrentStep(): String? = when (step) {
        1 -> null
        2 -> {
            val digits = phone.filter { it.isDigit() }
            when {
                Firebase.auth.currentUser == null -> "Please connect your Google account to create your Qabiltoo profile."
                digits.length < 10 -> "Please enter a valid 10-digit mobile number."
                else -> null
            }
        }
        3 -> {
            val age = ageText.toIntOrNull()
            when {
                fullName.trim().length < 2 -> "Please enter the full name."
                age == null || age !in 18..80 -> "Age should be between 18 and 80."
                city.trim().length < 2 -> "Please choose or enter a city."
                else -> null
            }
        }
        4 -> {
            if (maslak == "Other" && maslakOther.trim().isEmpty()) {
                "Please specify your maslak, or choose a listed option."
            } else {
                null
            }
        }
        5 -> {
            when {
                profession.trim().length < 2 -> "Please add your profession or occupation."
                about.trim().length < 30 -> "Please write at least 30 characters about yourself so families can get to know you (${about.trim().length}/30)."
                else -> null
            }
        }
        else -> null
    }

    fun submitRegistration() {
        if (isSubmitting) return
        scope.launch {
            isSubmitting = true
            errorMessage = null
            onSignUpInProgressChange(true)
            try {
                val signedInUser = Firebase.auth.currentUser
                    ?: error("Please connect your Google account in Step 2 before publishing your profile.")
                val trimmedEmail = signedInUser.email?.trim().takeIf { !it.isNullOrBlank() }
                    ?: connectedGoogleEmail.trim().ifBlank { "${signedInUser.uid}@qabiltoo.in" }

                val masked = QabiltooSeedMembers.maskDisplayName(fullName)
                val fullEducation = listOf(educationLevel, educationDetail.trim())
                    .filter { it.isNotBlank() }
                    .joinToString(", ")
                val country = if (state.startsWith("International")) {
                    when (city) {
                        "Dubai" -> "United Arab Emirates"
                        "London" -> "United Kingdom"
                        "Toronto" -> "Canada"
                        else -> "International"
                    }
                } else {
                    "India"
                }

                val saveResult = withContext(NonCancellable) {
                    repository.createInitialProfileAndContact(
                        displayName = masked,
                        fullName = fullName.trim(),
                        email = trimmedEmail,
                        age = ageText.toIntOrNull()?.coerceIn(18, 80) ?: 26,
                        gender = gender,
                        height = height,
                        maritalStatus = maritalStatus,
                        onBehalfOf = onBehalfOf,
                        city = city.trim(),
                        state = state.removeSuffix(" (NCT)"),
                        country = country,
                        profession = profession.trim(),
                        education = fullEducation.ifBlank { educationLevel },
                        income = income,
                        sect = sect,
                        religiousLevel = religiousLevel,
                        maslak = if (maslak == "Prefer not to say") "" else maslak,
                        maslakOther = if (maslak == "Other") maslakOther.trim() else "",
                        sectAndPractice = "$sect • $religiousLevel",
                        prayerHabit = namaz,
                        quranLevel = quranLevel,
                        hijabBeard = if (gender == "female") hijab else "",
                        nikahTimeline = nikahTimeline,
                        openToRelocate = relocate,
                        waliRelation = waliRelation,
                        bio = about.trim(),
                        partnerPreference = partnerPreference.trim(),
                        familySummary = familyInfo.trim().ifBlank {
                            "Respectful Muslim family welcoming serious introductions."
                        },
                        phone = "+91 ${phone.filter { it.isDigit() }.takeLast(10)}",
                        waliName = waliName.trim().ifBlank { null },
                        waliPhone = waliPhone.trim().ifBlank { null },
                        includeWaliFromStart = includeWaliFromStart,
                    )
                }

                if (saveResult.isSuccess && submitIdNow) {
                    withContext(NonCancellable) {
                        repository.submitVerificationRequest(
                            memberName = masked,
                            city = city.trim(),
                            documentType = "$selectedDocType — ${idReferenceNote.trim().ifBlank { "Submitted at onboarding" }}",
                            waliContactStatus = if (waliName.isNotBlank()) "$waliRelation: $waliName" else "Guardian details added",
                            targetTier = VerificationTier.GREEN,
                        )
                    }
                }
                step = 8
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Registration failed. Please review your details and try again."
                onSignUpInProgressChange(false)
            } finally {
                isSubmitting = false
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Top Bar + Step Indicator
                if (step < 8) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = {
                                    if (step > 1) {
                                        errorMessage = null
                                        step -= 1
                                    } else {
                                        onBack?.invoke()
                                    }
                                },
                                modifier = Modifier.testTag("wizard_back_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Step $step of 7 · ${STEP_TITLES[step - 1]}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Begin Your Journey to Nikah",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        TextButton(onClick = onSwitchToSignIn, modifier = Modifier.testTag("wizard_signin_link")) {
                            Text("Sign In", maxLines = 1, softWrap = false)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { step / 7f },
                        color = QabiltooGold,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                    )
                }

                // Scrollable Step Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Compact Live Preview Card on steps 3..6
                    if (step in 3..6) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Live Family Preview Card",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            TextButton(onClick = { showPreview = !showPreview }) {
                                Text(if (showPreview) "Hide Preview" else "Show Preview")
                            }
                        }
                        AnimatedVisibility(visible = showPreview) {
                            LiveOnboardingPreviewCard(
                                fullName = fullName,
                                age = ageText.toIntOrNull() ?: 26,
                                gender = gender,
                                city = city,
                                state = state,
                                profession = profession,
                                sect = sect,
                                religiousLevel = religiousLevel,
                                hasPhoto = selectedPhotoUriString != null,
                            )
                        }
                    }

                    when (step) {
                        1 -> {
                            BismillahStepHero()
                            Text(
                                text = "Who is this profile for?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SelectableIntentCard(
                                    title = "For Myself",
                                    subtitle = "I am sincerely seeking my spouse for nikah",
                                    selected = onBehalfOf == "self",
                                    onClick = { onBehalfOf = "self" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .testTag("wizard_intent_self"),
                                )
                                SelectableIntentCard(
                                    title = "Family Member",
                                    subtitle = "Parent, sibling, or wali creating on behalf",
                                    selected = onBehalfOf == "family",
                                    onClick = { onBehalfOf = "family" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .testTag("wizard_intent_family"),
                                )
                            }

                            Text(
                                text = "Registering profile as",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                SelectableIntentCard(
                                    title = "Bride (Female)",
                                    subtitle = "Modesty-first, hijab & wali tools included",
                                    selected = gender == "female",
                                    onClick = { gender = "female" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .testTag("wizard_gender_female"),
                                )
                                SelectableIntentCard(
                                    title = "Groom (Male)",
                                    subtitle = "Family-inclusive proposals & ID badges",
                                    selected = gender == "male",
                                    onClick = { gender = "male" },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .testTag("wizard_gender_male"),
                                )
                            }
                        }

                        2 -> {
                            Text(
                                text = "Google Account & Private Contact",
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Text(
                                text = "Connect your Google account for verified sign-in. Your mobile number and email remain private — never shown on public search cards.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            val signedInEmail = Firebase.auth.currentUser?.email ?: connectedGoogleEmail
                            if (Firebase.auth.currentUser != null && signedInEmail.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Google Account Connected",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = signedInEmail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            )
                                        }
                                    }
                                }
                            } else {
                                Button(
                                    enabled = !isConnectingGoogle,
                                    onClick = {
                                        isConnectingGoogle = true
                                        errorMessage = null
                                        onSignUpInProgressChange(true)
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = { user ->
                                                isConnectingGoogle = false
                                                connectedGoogleEmail = user.email.orEmpty()
                                                if (fullName.isBlank() && !user.displayName.isNullOrBlank()) {
                                                    fullName = user.displayName.orEmpty()
                                                }
                                            },
                                            onAuthError = { msg ->
                                                isConnectingGoogle = false
                                                onSignUpInProgressChange(false)
                                                errorMessage = msg
                                            },
                                            scope = scope,
                                            onAuthCancelled = {
                                                isConnectingGoogle = false
                                                onSignUpInProgressChange(false)
                                            },
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = QabiltooEmerald,
                                        contentColor = Color.White,
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("wizard_google_connect_button"),
                                ) {
                                    if (isConnectingGoogle) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    } else {
                                        Icon(Icons.Filled.Email, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Sign in with Google to Continue", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' || c == ' ' }.take(15); errorMessage = null },
                                label = { Text("Mobile Number (+91)") },
                                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_phone_input"),
                            )
                        }

                        3 -> {
                            Text(text = "Basic Details", style = MaterialTheme.typography.headlineSmall)
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it; errorMessage = null },
                                label = { Text("Full Name (shown masked as '${QabiltooSeedMembers.maskDisplayName(fullName.ifBlank { "Ayesha Siddiqui" })}')") },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_fullname_input"),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = ageText,
                                    onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(2); errorMessage = null },
                                    label = { Text("Age (18–80)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(0.8f),
                                )
                                OutlinedTextField(
                                    value = height,
                                    onValueChange = { height = it },
                                    label = { Text("Height") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1.2f),
                                )
                            }
                            Text(text = "Quick Height Picker", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(QabiltooSeedMembers.HEIGHTS) { h ->
                                    FilterChip(selected = height == h, onClick = { height = h }, label = { Text(h) })
                                }
                            }
                            Text(text = "Marital Status", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(QabiltooSeedMembers.MARITAL_STATUSES) { status ->
                                    FilterChip(selected = maritalStatus == status, onClick = { maritalStatus = status }, label = { Text(status) })
                                }
                            }
                            Text(text = "State / Region", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(QabiltooSeedMembers.STATE_NAMES) { st ->
                                    FilterChip(
                                        selected = state == st,
                                        onClick = {
                                            state = st
                                            val firstCity = QabiltooSeedMembers.citiesForState(st).firstOrNull()
                                            if (firstCity != null) city = firstCity
                                        },
                                        label = { Text(st) },
                                    )
                                }
                            }
                            val stateCities = QabiltooSeedMembers.citiesForState(state)
                            if (stateCities.isNotEmpty()) {
                                Text(text = "City in $state", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(stateCities) { c ->
                                        FilterChip(selected = city == c, onClick = { city = c }, label = { Text(c) })
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it; errorMessage = null },
                                label = { Text("City") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Open to relocate after nikah",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(checked = relocate, onCheckedChange = { relocate = it })
                            }
                        }

                        4 -> {
                            Text(text = "Faith & Practice", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Deen is the foundation of a blessed home. Share your practice honestly — sincerity here matters far more than appearance.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            ChipPickerSection("Sect", QabiltooSeedMembers.SECTS, sect) { sect = it }
                            ChipPickerSection("Religious Level", QabiltooSeedMembers.RELIGIOUS_LEVELS, religiousLevel) { religiousLevel = it }
                            ChipPickerSection("Maslak (Optional)", QabiltooSeedMembers.MASLAK_OPTIONS, maslak) { maslak = it }
                            if (maslak == "Other") {
                                OutlinedTextField(
                                    value = maslakOther,
                                    onValueChange = { maslakOther = it; errorMessage = null },
                                    label = { Text("Specify your maslak") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            ChipPickerSection("Namaz Commitment", QabiltooSeedMembers.NAMAZ_OPTIONS, namaz) { namaz = it }
                            ChipPickerSection("Quran Level", QabiltooSeedMembers.QURAN_LEVELS, quranLevel) { quranLevel = it }
                            if (gender == "female") {
                                ChipPickerSection("Hijab Practice", QabiltooSeedMembers.HIJAB_OPTIONS, hijab) { hijab = it }
                            }
                        }

                        5 -> {
                            Text(text = "Education, Career & Family", style = MaterialTheme.typography.headlineSmall)
                            ChipPickerSection("Highest Education", QabiltooSeedMembers.EDUCATION_LEVELS, educationLevel) { educationLevel = it }
                            OutlinedTextField(
                                value = educationDetail,
                                onValueChange = { educationDetail = it },
                                label = { Text("Degree & University (e.g., B.Tech, IIT Bombay)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = profession,
                                onValueChange = { profession = it; errorMessage = null },
                                label = { Text("Profession / Occupation *") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_profession_input"),
                            )
                            ChipPickerSection("Annual Income (Optional)", QabiltooSeedMembers.INCOME_BRACKETS, income) { income = it }
                            ChipPickerSection("Target Nikah Timeline", QabiltooSeedMembers.NIKAH_TIMELINES, nikahTimeline) { nikahTimeline = it }
                            OutlinedTextField(
                                value = about,
                                onValueChange = { about = it.take(600); errorMessage = null },
                                label = { Text("About Yourself * (min 30 chars · ${about.trim().length}/600)") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_about_input"),
                            )
                            OutlinedTextField(
                                value = partnerPreference,
                                onValueChange = { partnerPreference = it.take(600) },
                                label = { Text("What You're Looking For (Partner Preference)") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = familyInfo,
                                onValueChange = { familyInfo = it.take(400) },
                                label = { Text("Family Background") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            ChipPickerSection("Wali / Guardian Relationship", QabiltooSeedMembers.WALI_RELATIONS, waliRelation) { waliRelation = it }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = waliName,
                                    onValueChange = { waliName = it },
                                    label = { Text("Wali Name (Private)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = waliPhone,
                                    onValueChange = { waliPhone = it },
                                    label = { Text("Wali Phone") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Include Wali from initial family intro",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(checked = includeWaliFromStart, onCheckedChange = { includeWaliFromStart = it })
                            }
                        }

                        6 -> {
                            Text(text = "Your Photograph (Modesty Protected)", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Photos stay frosted and locked from public view. They unblur only for a member after a proposal is mutually accepted.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(20.dp),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = CircleShape,
                                        modifier = Modifier.size(64.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (selectedPhotoUriString != null) Icons.Filled.CheckCircle else Icons.Filled.AddPhotoAlternate,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(16.dp),
                                        )
                                    }
                                    Text(
                                        text = if (selectedPhotoUriString != null) {
                                            "Photo selected privately on-device"
                                        } else {
                                            "Choose a modest portrait (Optional)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        textAlign = TextAlign.Center,
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("wizard_pick_photo_button"),
                                    ) {
                                        Text(if (selectedPhotoUriString != null) "Change Photo" else "Pick Photo from Gallery")
                                    }
                                    if (selectedPhotoUriString != null) {
                                        TextButton(onClick = { selectedPhotoUriString = null }) {
                                            Text("Use Modest Monogram Instead")
                                        }
                                    }
                                }
                            }
                        }

                        7 -> {
                            Text(text = "Free ID Verification", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Every badge on Qabiltoo is earned through human review — never sold. Submit your ID reference now to enter the 24-hour review queue, or complete it later from your Profile tab.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Submit ID verification request now (Free)",
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(checked = submitIdNow, onCheckedChange = { submitIdNow = it })
                            }
                            if (submitIdNow) {
                                ChipPickerSection("Accepted Government ID", ID_DOC_TYPES, selectedDocType) { selectedDocType = it }
                                OutlinedTextField(
                                    value = idReferenceNote,
                                    onValueChange = { idReferenceNote = it.take(100) },
                                    label = { Text("Verification Note (e.g., Aadhaar + Selfie ready)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(16.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = "Your profile will be created in Cloud Firestore with masked display name (${QabiltooSeedMembers.maskDisplayName(fullName.ifBlank { "Member" })}) and strict PII protection.",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }

                        8 -> {
                            // Step 8 — Celebratory Completion Screen (step-complete.tsx)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Brush.linearGradient(listOf(QabiltooEmeraldDeep, QabiltooEmerald, QabiltooEmeraldDeep)))
                                    .padding(24.dp),
                            ) {
                                IslamicGeometricPattern(
                                    modifier = Modifier.matchParentSize(),
                                    lineColor = QabiltooGold.copy(alpha = 0.16f),
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Surface(
                                        color = QabiltooGold.copy(alpha = 0.24f),
                                        shape = CircleShape,
                                        modifier = Modifier.size(64.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = QabiltooGold,
                                            modifier = Modifier.padding(16.dp),
                                        )
                                    }
                                    Text(
                                        text = "بَارَكَ اللَّهُ فِيكَ",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = QabiltooGold,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = "Welcome to Qabiltoo, ${fullName.trim().substringBefore(" ").ifBlank { "Friend" }}!",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                    )
                                    Text(
                                        text = "Your halal profile is live and synced to Cloud Firestore. May Allah bless your search with tranquility and barakah.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.88f),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }

                            NextStepCard(
                                icon = Icons.Filled.Badge,
                                title = "ID reviewed within 24 hours",
                                body = "Our human moderation team confirms your document privately, then your verification badge appears.",
                            )
                            NextStepCard(
                                icon = Icons.Filled.AutoAwesome,
                                title = "Your profile appears in Discover",
                                body = "Serious members and families can find you with your name masked and portrait privacy-locked.",
                            )
                            NextStepCard(
                                icon = Icons.Filled.Favorite,
                                title = "Families may send proposals",
                                body = "You decide who to accept — every conversation begins with sincere intention and guardian awareness.",
                            )
                        }
                    }

                    errorMessage?.let { msg ->
                        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp)) {
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                            )
                        }
                    }
                }

                // Bottom Action Bar
                if (step < 8) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (step > 1) {
                            OutlinedButton(
                                enabled = !isSubmitting,
                                onClick = {
                                    errorMessage = null
                                    step -= 1
                                },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(0.85f)
                                    .height(50.dp),
                            ) {
                                Text("Previous", maxLines = 1, softWrap = false)
                            }
                        }
                        Button(
                            enabled = !isSubmitting,
                            onClick = {
                                val err = validateCurrentStep()
                                if (err != null) {
                                    errorMessage = err
                                } else if (step < 7) {
                                    errorMessage = null
                                    step += 1
                                } else {
                                    submitRegistration()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1.45f)
                                .height(50.dp)
                                .testTag("wizard_next_button"),
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                Text(
                                    text = if (step == 7) "Create My Halal Profile" else "Continue",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = { onSignUpInProgressChange(false) },
                        colors = ButtonDefaults.buttonColors(containerColor = QabiltooGold, contentColor = QabiltooEmeraldDeep),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("wizard_enter_app_button"),
                    ) {
                        Text("Enter Qabiltoo & Explore Matches", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BismillahStepHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(QabiltooEmeraldDeep, QabiltooEmerald)))
            .padding(18.dp),
    ) {
        IslamicGeometricPattern(
            modifier = Modifier.matchParentSize(),
            lineColor = QabiltooGold.copy(alpha = 0.14f),
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.ic_qabiltoo_rings_mark),
                    contentDescription = stringResource(R.string.cd_brand_mark),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(38.dp),
                )
                Text(text = "بسم الله", style = MaterialTheme.typography.titleLarge, color = QabiltooGold)
            }
            Text(text = "Assalamu Alaikum", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
            Text(
                text = "You are beginning a serious and halal journey — one taken with intention, modesty and trust in Allah's plan. Everything you share is reserved for sincere families seeking nikah.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
            )
        }
    }
}

@Composable
private fun SelectableIntentCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
        ),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LiveOnboardingPreviewCard(
    fullName: String,
    age: Int,
    gender: String,
    city: String,
    state: String,
    profession: String,
    sect: String,
    religiousLevel: String,
    hasPhoto: Boolean,
) {
    val masked = QabiltooSeedMembers.maskDisplayName(fullName.ifBlank { if (gender == "male") "Zaid Ahmed" else "Ayesha Siddiqui" })
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(18.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = QabiltooEmeraldDeep,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = QabiltooGold,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = "$masked, $age", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = "${profession.ifBlank { "Profession" }} · ${city.ifBlank { "City" }}, ${state.removeSuffix(" (NCT)")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "$sect · $religiousLevel · ${if (hasPhoto) "Photo frosted until matched" else "Modest monogram"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun ChipPickerSection(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { opt ->
                FilterChip(
                    selected = selected == opt,
                    onClick = { onSelect(opt) },
                    label = { Text(opt) },
                )
            }
        }
    }
}

@Composable
private fun NextStepCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(text = body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
