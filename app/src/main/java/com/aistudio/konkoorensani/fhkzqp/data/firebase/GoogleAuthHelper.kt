package com.aistudio.konkoorensani.fhkzqp.data.firebase

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.aistudio.konkoorensani.fhkzqp.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private const val TAG = "Auth"
private const val FALLBACK_WEB_CLIENT_ID =
    "477717264566-vud2f2e2jah6bpci6ad8p7ktsamhm84n.apps.googleusercontent.com"

private fun resolveDefaultWebClientId(context: Context): String {
    val resId = runCatching {
        context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    }.getOrDefault(0)
    if (resId != 0) {
        val fromRes = runCatching { context.getString(resId) }.getOrNull()
        if (!fromRes.isNullOrBlank()) return fromRes
    }
    return FALLBACK_WEB_CLIENT_ID
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val currentUser = try {
        Firebase.auth.currentUser
    } catch (e: Exception) {
        Log.w(TAG, "Unable to access current Firebase user", e)
        null
    }
    if (currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = resolveDefaultWebClientId(context)
    if (clientId.isBlank()) {
        onUnauthenticated()
        return
    }

    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()

    // One option per request for Android 16 (API 36) responsiveness
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                Firebase.auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Silent auto sign-in skipped or unavailable", e)
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val clientId = resolveDefaultWebClientId(context)
    if (clientId.isBlank()) {
        onAuthError("تنظیمات ورود گوگل (default_web_client_id) یافت نشد.")
        return
    }

    // One option per request: GetSignInWithGoogleOption exclusively for interactive sign-in
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val activityContext = context as? Activity ?: context
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                Firebase.auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onAuthError("نوع اعتبارسنجی دریافت‌شده نامعتبر است.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            val raw = e.localizedMessage.orEmpty()
            val friendlyMessage = when {
                raw.contains("Invalid argument", ignoreCase = true) ||
                    raw.contains("DEVELOPER_ERROR", ignoreCase = true) ||
                    raw.contains("28444", ignoreCase = true) ->
                    "ورود ابری گوگل در این نسخه در دسترس نیست؛ تمام امکانات و ذخیره‌سازی آفلاین روی دستگاه شما ۱۰۰٪ فعال است."
                raw.contains("NoCredential", ignoreCase = true) ||
                    raw.contains("no credentials", ignoreCase = true) ->
                    "حساب گوگل فعالی روی این دستگاه یافت نشد؛ برنامه در حالت آفلاین کامل کار می‌کند."
                else -> "امکان اتصال به حساب گوگل وجود نداشت؛ ذخیره‌سازی آفلاین فعال است."
            }
            onAuthError(friendlyMessage)
        }
    }
}

fun signOut(
    context: Context,
    credentialManager: CredentialManager,
    onSignOutComplete: () -> Unit,
    scope: CoroutineScope
) {
    try {
        Firebase.auth.signOut()
    } catch (e: Exception) {
        Log.w(TAG, "Firebase signOut failed", e)
    }
    scope.launch {
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            Log.e(TAG, "Failed to clear credential state", e)
        } finally {
            onSignOutComplete()
        }
    }
}
