package com.example.qabiltoo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.qabiltoo.data.MobileOtpManager
import com.example.qabiltoo.data.PhoneAuthHelper
import com.example.qabiltoo.data.attemptAutoSignIn
import com.example.qabiltoo.data.findActivity
import com.example.qabiltoo.data.onGoogleSignInClicked
import com.example.ui.theme.QabiltooEmerald
import com.example.ui.theme.QabiltooEmeraldDeep
import com.example.ui.theme.QabiltooGold
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Locale

private enum class SignInTab(val label: String) {
    GMAIL("Gmail"),
    MOBILE("Mobile Number"),
}

@Composable
fun AuthScreen(
    initialSignUpMode: Boolean = false,
    onBack: (() -> Unit)? = null,
    onSignUpInProgressChange: (Boolean) -> Unit = {},
    onOpenDemoAdmin: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var isSignUpMode by rememberSaveable(initialSignUpMode) { mutableStateOf(initialSignUpMode) }

    if (isSignUpMode) {
        RegisterWizardScreen(
            onBack = onBack,
            onSwitchToSignIn = { isSignUpMode = false },
            onSignUpInProgressChange = onSignUpInProgressChange,
            modifier = modifier,
        )
        return
    }

    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedTab by rememberSaveable { mutableStateOf(SignInTab.GMAIL) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    // Mobile Number + OTP state
    var countryCode by rememberSaveable { mutableStateOf("+91") }
    var mobileNumber by rememberSaveable { mutableStateOf("") }
    var otpCode by rememberSaveable { mutableStateOf("") }
    var activeE164 by rememberSaveable { mutableStateOf<String?>(null) }
    var verificationId by rememberSaveable { mutableStateOf<String?>(null) }
    var remainingAttempts by remember { mutableIntStateOf(MobileOtpManager.MAX_ATTEMPTS) }
    var countdownSeconds by remember { mutableLongStateOf(0L) }

    LaunchedEffect(activeE164, verificationId) {
        val targetPhone = activeE164
        if (targetPhone != null && verificationId != null) {
            while (true) {
                val secs = PhoneAuthHelper.sharedOtpManager.remainingSeconds(targetPhone)
                countdownSeconds = secs
                if (secs <= 0L) break
                delay(1000L)
            }
        } else {
            countdownSeconds = 0L
        }
    }

    // Silent Google auto-sign-in for previously authorized accounts (skip on local Robolectric JVM harness)
    LaunchedEffect(Unit) {
        if (!android.os.Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { errorMessage = null },
                onUnauthenticated = {},
                scope = scope,
            )
        }
    }

    if (showForgotPasswordDialog) {
        ForgotPasswordDialog(
            onDismiss = { showForgotPasswordDialog = false },
            onSuccessMessage = { msg ->
                showForgotPasswordDialog = false
                errorMessage = null
                infoMessage = msg
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (onBack != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("auth_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                        }
                        Text(text = "Back to Qabiltoo", style = MaterialTheme.typography.titleMedium)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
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
                                        QabiltooEmerald.copy(alpha = 0.90f),
                                        QabiltooEmeraldDeep.copy(alpha = 0.97f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                QabiltooBrandWordmark(dark = true, fontSize = 25.sp)
                                Text(
                                    text = "HALAL-FIRST MATRIMONY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QabiltooGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                color = QabiltooGold.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, QabiltooGold.copy(alpha = 0.55f)),
                            ) {
                                Text(
                                    text = "نكاح",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = QabiltooGold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Text(
                            text = "Assalamu Alaikum — Sign in to Qabiltoo",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Text(
                            text = "Sign in securely with Gmail or your Mobile Number OTP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(22.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Two-Tab Sign In Switcher: "Gmail" | "Mobile Number"
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                SignInTab.entries.forEach { tab ->
                                    val selected = selectedTab == tab
                                    val tag = if (tab == SignInTab.GMAIL) "auth_tab_gmail" else "auth_tab_mobile_otp"
                                    Surface(
                                        color = if (selected) QabiltooEmerald else Color.Transparent,
                                        shape = RoundedCornerShape(11.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .clickable {
                                                selectedTab = tab
                                                errorMessage = null
                                                infoMessage = null
                                            }
                                            .testTag(tag),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = if (tab == SignInTab.GMAIL) Icons.Filled.Email else Icons.Filled.Phone,
                                                contentDescription = null,
                                                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(17.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        infoMessage?.let { msg ->
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                )
                            }
                        }

                        errorMessage?.let { msg ->
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(14.dp),
                            ) {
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

                        if (selectedTab == SignInTab.GMAIL) {
                            Text(
                                text = "Continue with your Gmail account",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "New Google users are automatically guided into profile onboarding. If your email already exists, we link smoothly into your Qabiltoo profile.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Button(
                                enabled = !isLoading,
                                onClick = {
                                    isLoading = true
                                    errorMessage = null
                                    infoMessage = null
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = { isLoading = false },
                                        onAuthError = { msg ->
                                            isLoading = false
                                            errorMessage = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = { isLoading = false },
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = QabiltooEmerald,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("auth_google_signin_button"),
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(22.dp),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.AccountCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Continue with Google",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Sign in with Mobile Number OTP",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Enter your 10-digit Indian (+91) or international mobile number to receive a 6-digit SMS verification code (valid for 5 minutes, up to 3 attempts).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CountryCodePickerButton(
                                    selectedDialCode = countryCode,
                                    onSelectCountry = { picked ->
                                        countryCode = picked.dialCode
                                        errorMessage = null
                                    },
                                    testTagName = "auth_mobile_country_code",
                                )
                                OutlinedTextField(
                                    value = mobileNumber,
                                    onValueChange = {
                                        mobileNumber = it.filter { ch -> ch.isDigit() }.take(15)
                                        errorMessage = null
                                    },
                                    label = {
                                        Text(
                                            if (countryCode == "+91") "10-digit Mobile Number" else "Mobile Number",
                                        )
                                    },
                                    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("auth_mobile_input"),
                                )
                            }

                            Button(
                                enabled = !isLoading,
                                onClick = {
                                    errorMessage = null
                                    infoMessage = null
                                    val validation = PhoneAuthHelper.validatePhoneNumber(countryCode, mobileNumber)
                                    if (!validation.isValid) {
                                        errorMessage = validation.errorMessage
                                        return@Button
                                    }
                                    val rateLimit = PhoneAuthHelper.sharedOtpManager.canSendOtp(validation.e164)
                                    if (!rateLimit.allowed) {
                                        errorMessage = rateLimit.reason
                                        return@Button
                                    }
                                    val activity = context.findActivity()
                                    if (activity == null) {
                                        errorMessage = "Unable to start SMS verification from this screen."
                                        return@Button
                                    }
                                    isLoading = true
                                    PhoneAuthHelper.startPhoneVerification(
                                        activity = activity,
                                        e164Phone = validation.e164,
                                        callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                                                scope.launch {
                                                    try {
                                                        Firebase.auth.signInWithCredential(credential).await()
                                                        PhoneAuthHelper.sharedOtpManager.clearChallenge(validation.e164)
                                                        isLoading = false
                                                    } catch (e: Exception) {
                                                        isLoading = false
                                                        errorMessage = e.localizedMessage ?: "Instant verification failed."
                                                    }
                                                }
                                            }

                                            override fun onVerificationFailed(e: FirebaseException) {
                                                isLoading = false
                                                errorMessage = e.localizedMessage ?: "Could not send SMS OTP. Please verify the number and try again."
                                            }

                                            override fun onCodeSent(
                                                verId: String,
                                                token: PhoneAuthProvider.ForceResendingToken,
                                            ) {
                                                isLoading = false
                                                PhoneAuthHelper.sharedOtpManager.recordOtpSent(validation.e164)
                                                activeE164 = validation.e164
                                                verificationId = verId
                                                otpCode = ""
                                                remainingAttempts = MobileOtpManager.MAX_ATTEMPTS
                                                countdownSeconds = MobileOtpManager.EXPIRY_MS / 1000L
                                                infoMessage = "A 6-digit OTP has been sent to ${validation.e164}. Valid for 5 minutes."
                                            }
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
                                    .testTag("auth_send_otp_button"),
                            ) {
                                Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (verificationId == null) "Send 6-Digit OTP" else "Resend 6-Digit OTP",
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            if (verificationId != null && activeE164 != null) {
                                val mins = countdownSeconds / 60
                                val secs = countdownSeconds % 60
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "Expires in %02d:%02d · %d attempt(s) remaining",
                                        mins,
                                        secs,
                                        remainingAttempts,
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (countdownSeconds > 0 && remainingAttempts > 0) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    },
                                )

                                OutlinedTextField(
                                    value = otpCode,
                                    onValueChange = {
                                        otpCode = it.filter { ch -> ch.isDigit() }.take(MobileOtpManager.OTP_LENGTH)
                                        errorMessage = null
                                    },
                                    label = { Text("Enter 6-digit OTP") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_otp_code_input"),
                                )

                                Button(
                                    enabled = !isLoading,
                                    onClick = {
                                        val phoneKey = activeE164 ?: return@Button
                                        val verId = verificationId ?: return@Button
                                        val check = PhoneAuthHelper.sharedOtpManager.validateOtpSubmission(phoneKey, otpCode)
                                        if (!check.canSubmit) {
                                            errorMessage = check.errorMessage
                                            remainingAttempts = check.remainingAttempts
                                            return@Button
                                        }
                                        isLoading = true
                                        errorMessage = null
                                        scope.launch {
                                            PhoneAuthHelper.verifyOtpAndSignInOrLink(
                                                verificationId = verId,
                                                code = otpCode,
                                                linkToCurrentUser = false,
                                            ).onSuccess {
                                                PhoneAuthHelper.sharedOtpManager.clearChallenge(phoneKey)
                                                isLoading = false
                                            }.onFailure { err ->
                                                isLoading = false
                                                val updated = PhoneAuthHelper.sharedOtpManager.recordFailedVerificationAttempt(phoneKey)
                                                val left = updated?.let { MobileOtpManager.MAX_ATTEMPTS - it.attemptsUsed } ?: 0
                                                remainingAttempts = left.coerceAtLeast(0)
                                                errorMessage = if (left <= 0) {
                                                    "Maximum 3 OTP attempts reached. Request a new OTP to continue."
                                                } else {
                                                    "${err.localizedMessage ?: "Invalid OTP."} ($left attempt(s) left)"
                                                }
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("auth_verify_otp_button"),
                                ) {
                                    Text("Verify & Sign In", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = { showForgotPasswordDialog = true },
                                modifier = Modifier.testTag("auth_forgot_password_button"),
                            ) {
                                Text("Forgot password?")
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AuthTrustLine(
                                icon = Icons.Filled.Lock,
                                text = "Photos stay blurred until mutual match or accepted photo request",
                            )
                            AuthTrustLine(
                                icon = Icons.Filled.Shield,
                                text = "Private Wali contact stored in an isolated subcollection",
                            )
                            AuthTrustLine(
                                icon = Icons.Filled.CheckCircle,
                                text = "Verified human moderation & Islamic etiquette",
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { isSignUpMode = true },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("auth_create_profile_cta"),
                ) {
                    Text(
                        text = "New Member? Create Free Profile (8-Step Wizard)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }

                CallForGuidanceCard(compact = true)

                // Dedicated Admin Demo Access for reviewing the Admin Panel & Unlimited Lead Tracking
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Admin Demo Account",
                                tint = QabiltooEmerald,
                                modifier = Modifier.size(20.dp),
                            )
                            Column {
                                Text(
                                    text = "Qabiltoo Admin Team",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Preview Admin Panel with Demo Admin Account",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        TextButton(
                            onClick = onOpenDemoAdmin,
                            modifier = Modifier.testTag("auth_demo_admin_button"),
                        ) {
                            Text("Admin Demo", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(
                    text = "Need assistance? Contact care@qabiltoo.in",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ForgotPasswordDialog(
    onDismiss: () -> Unit,
    onSuccessMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var recoveryViaOtp by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf("+91") }
    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var verifiedE164 by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var dialogError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .testTag("auth_forgot_password_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Reset or Recover Account",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { recoveryViaOtp = false; dialogError = null },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Email Link",
                        fontWeight = if (!recoveryViaOtp) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                OutlinedButton(
                    onClick = { recoveryViaOtp = true; dialogError = null },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Mobile OTP",
                        fontWeight = if (recoveryViaOtp) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            if (!recoveryViaOtp) {
                Text(
                    text = "Enter your email address to receive a password reset link.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it; dialogError = null },
                    label = { Text("Registered Email") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("forgot_password_email_input"),
                )
            } else {
                Text(
                    text = "Verify your mobile number via 6-digit SMS OTP to regain access.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CountryCodePickerButton(
                        selectedDialCode = countryCode,
                        onSelectCountry = { countryCode = it.dialCode },
                        testTagName = "forgot_password_country_code",
                    )
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it.filter { c -> c.isDigit() }.take(15); dialogError = null },
                        label = { Text("Mobile") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (verificationId != null) {
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6); dialogError = null },
                        label = { Text("6-digit OTP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            dialogError?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    enabled = !busy,
                    onClick = {
                        if (!recoveryViaOtp) {
                            val trimmed = emailInput.trim()
                            if (!trimmed.contains("@") || trimmed.length < 5) {
                                dialogError = "Please enter a valid email address."
                                return@Button
                            }
                            busy = true
                            scope.launch {
                                try {
                                    Firebase.auth.sendPasswordResetEmail(trimmed).await()
                                    busy = false
                                    onSuccessMessage("Password reset link sent to $trimmed.")
                                } catch (e: Exception) {
                                    busy = false
                                    dialogError = e.localizedMessage ?: "Could not send reset email."
                                }
                            }
                        } else if (verificationId == null || verifiedE164 == null) {
                            val validation = PhoneAuthHelper.validatePhoneNumber(countryCode, phoneInput)
                            if (!validation.isValid) {
                                dialogError = validation.errorMessage
                                return@Button
                            }
                            val rateLimit = PhoneAuthHelper.sharedOtpManager.canSendOtp(validation.e164)
                            if (!rateLimit.allowed) {
                                dialogError = rateLimit.reason
                                return@Button
                            }
                            val activity = context.findActivity()
                            if (activity == null) {
                                dialogError = "Unable to start SMS OTP verification."
                                return@Button
                            }
                            busy = true
                            PhoneAuthHelper.startPhoneVerification(
                                activity = activity,
                                e164Phone = validation.e164,
                                callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                    override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                                        scope.launch {
                                            try {
                                                Firebase.auth.signInWithCredential(credential).await()
                                                busy = false
                                                onSuccessMessage("Mobile OTP verified.")
                                            } catch (e: Exception) {
                                                busy = false
                                                dialogError = e.localizedMessage
                                            }
                                        }
                                    }

                                    override fun onVerificationFailed(e: FirebaseException) {
                                        busy = false
                                        dialogError = e.localizedMessage ?: "Could not send recovery OTP."
                                    }

                                    override fun onCodeSent(verId: String, token: PhoneAuthProvider.ForceResendingToken) {
                                        busy = false
                                        PhoneAuthHelper.sharedOtpManager.recordOtpSent(validation.e164)
                                        verifiedE164 = validation.e164
                                        verificationId = verId
                                    }
                                },
                            )
                        } else {
                            val phoneKey = verifiedE164 ?: return@Button
                            val check = PhoneAuthHelper.sharedOtpManager.validateOtpSubmission(phoneKey, otpInput)
                            if (!check.canSubmit) {
                                dialogError = check.errorMessage
                                return@Button
                            }
                            busy = true
                            scope.launch {
                                PhoneAuthHelper.verifyOtpAndSignInOrLink(
                                    verificationId = verificationId ?: "",
                                    code = otpInput,
                                ).onSuccess {
                                    PhoneAuthHelper.sharedOtpManager.clearChallenge(phoneKey)
                                    busy = false
                                    onSuccessMessage("Mobile verified. You are now signed in.")
                                }.onFailure { err ->
                                    busy = false
                                    PhoneAuthHelper.sharedOtpManager.recordFailedVerificationAttempt(phoneKey)
                                    dialogError = err.localizedMessage ?: "Invalid OTP."
                                }
                            }
                        }
                    },
                ) {
                    Text(
                        when {
                            !recoveryViaOtp -> "Send Reset Link"
                            verificationId == null -> "Send OTP"
                            else -> "Verify OTP"
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthTrustLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
