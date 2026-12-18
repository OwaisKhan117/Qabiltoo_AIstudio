package com.example.qabiltoo.data

import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val GOOGLE_AUTH_TAG = "QabiltooGoogleAuth"

/** Safely unwraps any Compose ContextWrapper to its host ComponentActivity for Credential Manager. */
tailrec fun Context?.findActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Silent auto-sign-in for returning users who have previously authorized Google Sign-In.
 * Uses strictly one credential option (GetGoogleIdOption) per GetCredentialRequest.
 */
fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope,
) {
    val activity = context.findActivity()
    if (activity == null) {
        onUnauthenticated()
        return
    }
    scope.launch {
        try {
            val serverClientId = context.getString(R.string.default_web_client_id)
            if (serverClientId.isBlank()) {
                onUnauthenticated()
                return@launch
            }
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(
                request = request,
                context = activity,
            )
            val user = signInWithGoogleCredential(response.credential)
            if (user != null) {
                onAuthSuccess(user)
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.d(GOOGLE_AUTH_TAG, "No previously authorized Google account available for auto sign-in.")
            onUnauthenticated()
        } catch (e: GetCredentialCancellationException) {
            Log.d(GOOGLE_AUTH_TAG, "Auto sign-in dismissed by user.")
            onUnauthenticated()
        } catch (e: Exception) {
            Log.w(GOOGLE_AUTH_TAG, "Silent Google auto sign-in skipped", e)
            onUnauthenticated()
        }
    }
}

/**
 * Explicit interactive "Continue with Google" flow triggered by user button tap.
 * Uses GetSignInWithGoogleOption with the auto-generated R.string.default_web_client_id.
 */
fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (FirebaseUser) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
) {
    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Unable to open Google Sign-In from this screen. Please restart the app and try again.")
        return
    }
    scope.launch {
        try {
            val serverClientId = context.getString(R.string.default_web_client_id)
            require(serverClientId.isNotBlank()) {
                "Google Sign-In client configuration is missing."
            }
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            val response = credentialManager.getCredential(
                request = request,
                context = activity,
            )
            val user = signInWithGoogleCredential(response.credential)
            if (user != null) {
                onAuthSuccess(user)
            } else {
                onAuthError("Could not verify your Google account. Please try again.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.d(GOOGLE_AUTH_TAG, "Google Sign-In cancelled by user.")
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.w(GOOGLE_AUTH_TAG, "No Google account available on device.", e)
            onAuthError("No Google account found on this device. Add a Google account in Android Settings and try again.")
        } catch (e: GetCredentialException) {
            Log.e(GOOGLE_AUTH_TAG, "Google Sign-In credential error", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In could not be completed. Please try again.")
        } catch (e: Exception) {
            Log.e(GOOGLE_AUTH_TAG, "Firebase Google authentication failed", e)
            onAuthError(e.localizedMessage ?: "Sign-in failed. Please check your connection and try again.")
        }
    }
}

/**
 * Links a Google account to an already signed-in Firebase user (e.g. a user who signed in with Mobile OTP)
 * so both sign-in methods access the same account and Firestore profile.
 */
fun linkGoogleAccountToCurrentUser(
    context: Context,
    credentialManager: CredentialManager,
    onLinkSuccess: (FirebaseUser) -> Unit,
    onLinkError: (String) -> Unit,
    scope: CoroutineScope,
    onLinkCancelled: () -> Unit = {},
) {
    val currentUser = Firebase.auth.currentUser
    if (currentUser == null) {
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onLinkSuccess,
            onAuthError = onLinkError,
            scope = scope,
            onAuthCancelled = onLinkCancelled,
        )
        return
    }
    val activity = context.findActivity()
    if (activity == null) {
        onLinkError("Unable to open Google account linking from this screen.")
        return
    }
    scope.launch {
        try {
            val serverClientId = context.getString(R.string.default_web_client_id)
            require(serverClientId.isNotBlank()) { "Google Sign-In client configuration is missing." }
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId).build())
                .build()
            val response = credentialManager.getCredential(request = request, context = activity)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val linkedUser = withContext(Dispatchers.IO) {
                    currentUser.linkWithCredential(firebaseCredential).await().user ?: currentUser
                }
                onLinkSuccess(linkedUser)
            } else {
                onLinkError("Could not read Google account token.")
            }
        } catch (e: GetCredentialCancellationException) {
            onLinkCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthUserCollisionException) {
            onLinkError("This Gmail account is already linked to another Qabiltoo profile. Sign out and use Continue with Google to access that account.")
        } catch (e: Exception) {
            onLinkError(e.localizedMessage ?: "Failed to link Gmail account.")
        }
    }
}

private suspend fun signInWithGoogleCredential(credential: androidx.credentials.Credential): FirebaseUser? =
    withContext(Dispatchers.IO) {
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
            return@withContext authResult.user
        }
        null
    }

/**
 * Signs out of FirebaseAuth and clears cached Credential Manager state so the next
 * sign-in shows the account picker instead of silently re-selecting the previous account.
 */
suspend fun clearCredentialsAndSignOut(credentialManager: CredentialManager) {
    withContext(NonCancellable + Dispatchers.IO) {
        Firebase.auth.signOut()
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w(GOOGLE_AUTH_TAG, "Failed to clear credential state on sign-out", e)
        }
    }
}
