package com.example.util

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp

/**
 * I1 (audit 2026-12-26): the APKs built by CI carry no google-services.json, so Firebase is never set up there.
 * Instead of letting cloud sync, Google sign-in and the AI tutor fail silently, the app asks here once whether each
 * part can work in this build on this phone, and shows [UNAVAILABLE_NOTE] in place of a part that cannot.
 *
 * - Cloud sync (Firestore) needs a configured Firebase app. It does not need Google Play services.
 * - Google sign-in needs Firebase and Google Play services (Credential Manager). Without either, no sign-in.
 * - The AI tutor (Firebase AI Logic, App Check enforced) needs Firebase and, in release builds, Play Integrity,
 *   which only works with Google Play services.
 */
object CloudFeatures {
    const val UNAVAILABLE_NOTE = "این بخش در این نسخه فعال نیست"
    private const val TAG = "CloudFeatures"

    /** What this build on this phone can do. */
    data class Availability(
        val cloudSync: Boolean,
        val googleSignIn: Boolean,
        val aiTutor: Boolean
    )

    /** Pure decision, kept apart from Android so it can be unit-tested. */
    fun decide(firebaseConfigured: Boolean, gmsAvailable: Boolean, appCheckProvider: String): Availability {
        val aiNeedsGms = appCheckProvider == "play_integrity"
        return Availability(
            cloudSync = firebaseConfigured,
            googleSignIn = firebaseConfigured && gmsAvailable,
            aiTutor = firebaseConfigured && (gmsAvailable || !aiNeedsGms)
        )
    }

    @Volatile private var cachedFirebase: Boolean? = null

    /**
     * True when a Firebase app exists or can be created from this build's resources. Without google-services.json
     * [FirebaseApp.initializeApp] returns null (no google_app_id), and any exception counts as "not configured".
     */
    fun isFirebaseConfigured(context: Context): Boolean {
        cachedFirebase?.let { return it }
        val ctx = context.applicationContext ?: context
        val ok = try {
            FirebaseApp.getApps(ctx).isNotEmpty() || FirebaseApp.initializeApp(ctx) != null
        } catch (t: Throwable) {
            Log.w(TAG, "Firebase is not usable in this build", t)
            false
        }
        if (!ok) Log.i(TAG, "Firebase not configured: cloud sync, Google sign-in and AI tutor are hidden")
        cachedFirebase = ok
        return ok
    }

    fun availability(context: Context): Availability = decide(
        firebaseConfigured = isFirebaseConfigured(context),
        gmsAvailable = GmsAvailability.isAvailable(context),
        appCheckProvider = runCatching { com.example.data.ai.AppCheckSetup.providerName }.getOrDefault("play_integrity")
    )

    fun cloudSyncAvailable(context: Context): Boolean = availability(context).cloudSync
    fun googleSignInAvailable(context: Context): Boolean = availability(context).googleSignIn
    fun aiTutorAvailable(context: Context): Boolean = availability(context).aiTutor

    /** فقط برای آزمون. */
    internal fun resetForTest() { cachedFirebase = null }
}
