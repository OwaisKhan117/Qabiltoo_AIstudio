package com.example.qabiltoo.data

import androidx.activity.ComponentActivity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

data class PhoneValidationResult(
    val isValid: Boolean,
    val e164: String = "",
    val errorMessage: String? = null,
)

data class SendRateLimitResult(
    val allowed: Boolean,
    val retryAfterSeconds: Long = 0L,
    val reason: String? = null,
)

data class OtpChallengeInfo(
    val e164Phone: String,
    val expiresAtMs: Long,
    val attemptsUsed: Int = 0,
    val locked: Boolean = false,
)

data class OtpValidationOutcome(
    val canSubmit: Boolean,
    val errorMessage: String? = null,
    val remainingAttempts: Int = MobileOtpManager.MAX_ATTEMPTS,
)

/**
 * Enforces Qabiltoo Mobile OTP policy:
 * - Strict 6-digit numeric OTP format
 * - 5-minute (300s) challenge expiry
 * - Max 3 wrong verification attempts per challenge
 * - Per-number cooldown + 15-minute send quota AND per-client/IP global rate limit
 * - Never generates, stores, returns, or logs plaintext OTP codes
 */
class MobileOtpManager(
    private val clockMs: () -> Long = { System.currentTimeMillis() },
) {
    private val sendsByPhone = mutableMapOf<String, MutableList<Long>>()
    private val globalClientSends = mutableListOf<Long>()
    private val activeChallenges = mutableMapOf<String, OtpChallengeInfo>()

    @Synchronized
    fun canSendOtp(e164Phone: String): SendRateLimitResult {
        val now = clockMs()
        pruneOldTimestamps(now)

        if (globalClientSends.size >= MAX_SENDS_PER_CLIENT) {
            val oldest = globalClientSends.first()
            val retrySec = ((oldest + RATE_WINDOW_MS - now).coerceAtLeast(1000L) + 999L) / 1000L
            return SendRateLimitResult(
                allowed = false,
                retryAfterSeconds = retrySec,
                reason = "Too many OTP requests from this device/IP. Please wait ${retrySec}s before trying again.",
            )
        }

        val phoneTimestamps = sendsByPhone[e164Phone].orEmpty()
        val lastSent = phoneTimestamps.lastOrNull()
        if (lastSent != null && now - lastSent < RESEND_COOLDOWN_MS) {
            val waitSec = ((RESEND_COOLDOWN_MS - (now - lastSent)).coerceAtLeast(1000L) + 999L) / 1000L
            return SendRateLimitResult(
                allowed = false,
                retryAfterSeconds = waitSec,
                reason = "Please wait ${waitSec}s before requesting another OTP for this number.",
            )
        }

        if (phoneTimestamps.size >= MAX_SENDS_PER_PHONE) {
            val oldest = phoneTimestamps.first()
            val retrySec = ((oldest + RATE_WINDOW_MS - now).coerceAtLeast(1000L) + 999L) / 1000L
            return SendRateLimitResult(
                allowed = false,
                retryAfterSeconds = retrySec,
                reason = "OTP limit reached for this mobile number. Try again in ${(retrySec / 60).coerceAtLeast(1)} min.",
            )
        }

        return SendRateLimitResult(allowed = true)
    }

    @Synchronized
    fun recordOtpSent(e164Phone: String): OtpChallengeInfo {
        val now = clockMs()
        pruneOldTimestamps(now)
        globalClientSends.add(now)
        sendsByPhone.getOrPut(e164Phone) { mutableListOf() }.add(now)
        val challenge = OtpChallengeInfo(
            e164Phone = e164Phone,
            expiresAtMs = now + EXPIRY_MS,
            attemptsUsed = 0,
            locked = false,
        )
        activeChallenges[e164Phone] = challenge
        return challenge
    }

    @Synchronized
    fun validateOtpSubmission(e164Phone: String, enteredCode: String): OtpValidationOutcome {
        val challenge = activeChallenges[e164Phone]
            ?: return OtpValidationOutcome(
                canSubmit = false,
                errorMessage = "Please request a 6-digit OTP first.",
                remainingAttempts = MAX_ATTEMPTS,
            )

        val now = clockMs()
        if (now > challenge.expiresAtMs) {
            return OtpValidationOutcome(
                canSubmit = false,
                errorMessage = "Your 5-minute OTP has expired. Tap Resend OTP for a new code.",
                remainingAttempts = 0,
            )
        }

        val remaining = (MAX_ATTEMPTS - challenge.attemptsUsed).coerceAtLeast(0)
        if (challenge.locked || remaining <= 0) {
            return OtpValidationOutcome(
                canSubmit = false,
                errorMessage = "Maximum 3 OTP attempts reached. Request a new OTP to continue.",
                remainingAttempts = 0,
            )
        }

        if (!OTP_REGEX.matches(enteredCode.trim())) {
            return OtpValidationOutcome(
                canSubmit = false,
                errorMessage = "Enter the 6-digit numeric OTP sent via SMS.",
                remainingAttempts = remaining,
            )
        }

        return OtpValidationOutcome(
            canSubmit = true,
            remainingAttempts = remaining,
        )
    }

    @Synchronized
    fun recordFailedVerificationAttempt(e164Phone: String): OtpChallengeInfo? {
        val current = activeChallenges[e164Phone] ?: return null
        val nextAttempts = (current.attemptsUsed + 1).coerceAtMost(MAX_ATTEMPTS)
        val updated = current.copy(
            attemptsUsed = nextAttempts,
            locked = nextAttempts >= MAX_ATTEMPTS,
        )
        activeChallenges[e164Phone] = updated
        return updated
    }

    @Synchronized
    fun clearChallenge(e164Phone: String) {
        activeChallenges.remove(e164Phone)
    }

    @Synchronized
    fun remainingAttemptsFor(e164Phone: String): Int {
        val c = activeChallenges[e164Phone] ?: return MAX_ATTEMPTS
        return (MAX_ATTEMPTS - c.attemptsUsed).coerceAtLeast(0)
    }

    @Synchronized
    fun remainingSeconds(e164Phone: String): Long {
        val c = activeChallenges[e164Phone] ?: return 0L
        return ((c.expiresAtMs - clockMs()).coerceAtLeast(0L)) / 1000L
    }

    private fun pruneOldTimestamps(now: Long) {
        globalClientSends.removeAll { now - it > RATE_WINDOW_MS }
        sendsByPhone.values.forEach { list -> list.removeAll { now - it > RATE_WINDOW_MS } }
    }

    companion object {
        const val OTP_LENGTH = 6
        const val EXPIRY_MS = 5 * 60 * 1000L
        const val MAX_ATTEMPTS = 3
        const val RESEND_COOLDOWN_MS = 60_000L
        const val RATE_WINDOW_MS = 15 * 60 * 1000L
        const val MAX_SENDS_PER_PHONE = 3
        const val MAX_SENDS_PER_CLIENT = 5
        private val OTP_REGEX = Regex("^\\d{6}$")
    }
}

/**
 * International phone formatting, validation (+91 strict 10-digit + global codes),
 * and Firebase PhoneAuthProvider SMS verification utilities.
 */
object PhoneAuthHelper {
    val sharedOtpManager = MobileOtpManager()

    fun formatE164(countryCode: String, localNumber: String): String {
        val cleanCode = countryCode.trim().let { if (it.startsWith("+")) it else "+$it" }
            .filter { it.isDigit() || it == '+' }
        val cleanLocal = localNumber.filter { it.isDigit() }.trimStart('0')
        return "$cleanCode$cleanLocal"
    }

    fun validatePhoneNumber(countryCode: String, rawLocalNumber: String): PhoneValidationResult {
        val cleanCode = countryCode.trim().let { if (it.startsWith("+")) it else "+$it" }
            .filter { it.isDigit() || it == '+' }
        val digits = rawLocalNumber.filter { it.isDigit() }.trimStart('0')
        if (cleanCode == "+91") {
            return if (digits.length == 10 && digits.first() in '6'..'9') {
                PhoneValidationResult(isValid = true, e164 = "+91$digits")
            } else {
                PhoneValidationResult(
                    isValid = false,
                    errorMessage = "Enter a valid 10-digit Indian mobile number (+91).",
                )
            }
        }
        return if (digits.length in 7..15) {
            PhoneValidationResult(isValid = true, e164 = "$cleanCode$digits")
        } else {
            PhoneValidationResult(
                isValid = false,
                errorMessage = "Enter a valid mobile number (7–15 digits).",
            )
        }
    }

    fun startPhoneVerification(
        activity: ComponentActivity,
        e164Phone: String,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks,
    ) {
        val options = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(e164Phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    suspend fun verifyOtpAndSignInOrLink(
        verificationId: String,
        code: String,
        linkToCurrentUser: Boolean = false,
    ): Result<FirebaseUser> = withContext(Dispatchers.IO) {
        try {
            val credential = PhoneAuthProvider.getCredential(verificationId, code.trim())
            val auth = Firebase.auth
            val currentUser = auth.currentUser
            val authResult = if (linkToCurrentUser && currentUser != null) {
                currentUser.linkWithCredential(credential).await()
            } else {
                auth.signInWithCredential(credential).await()
            }
            val user = authResult.user
                ?: return@withContext Result.failure(IllegalStateException("Phone verification completed without an active user."))
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthUserCollisionException) {
            Result.failure(
                IllegalStateException(
                    "This mobile number is already registered with another Qabiltoo account. Sign in with Mobile Number directly to access it.",
                ),
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
