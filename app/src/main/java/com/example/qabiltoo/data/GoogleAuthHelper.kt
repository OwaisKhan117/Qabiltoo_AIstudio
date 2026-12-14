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
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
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
 * Explicit interactive "Sign in with Google" flow triggered by user button tap.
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

private suspend fun signInWithGoogleCredential(credential: androidx.credentials.Credential): FirebaseUser? {
    if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
        val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
        return authResult.user
    }
    return null
}

/**
 * Signs out of FirebaseAuth and clears cached Credential Manager state so the next
 * sign-in shows the account picker instead of silently re-selecting the previous account.
 */
suspend fun clearCredentialsAndSignOut(credentialManager: CredentialManager) {
    withContext(NonCancellable) {
        Firebase.auth.signOut()
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.w(GOOGLE_AUTH_TAG, "Failed to clear credential state on sign-out", e)
        }
    }
}
