package com.example.data.ai

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck

/**
 * v58.1: Firebase App Check for Firebase AI Logic (App Check is enforced for AI Logic). Installed once, before the AI tutor
 * makes its first call (MainActivity.onCreate):
 *  - release builds: Play Integrity ([AppCheckProviders] in src/release);
 *  - debug builds: the App Check debug provider ([AppCheckProviders] in src/debug, a debugImplementation dependency), so a
 *    release build never contains it. The debug provider prints its own token in Logcat on the first run; that token is
 *    registered by hand in the Firebase console (App Check → Manage debug tokens). No token is written in the code.
 * Without google-services.json (CI / AI Studio builds) Firebase is not set up: nothing is installed and the tutor shows its
 * plain Persian message.
 */
object AppCheckSetup {
    @Volatile private var installed = false

    /** the provider this build uses: "play_integrity" (release) or "debug" */
    val providerName: String get() = AppCheckProviders.NAME

    fun install(context: Context) {
        if (installed) return
        synchronized(this) {
            if (installed) return
            runCatching {
                val ctx = context.applicationContext
                // بدون خدمات گوگل‌پلی (هانوفر ۵۳۰۰): Play Integrity توکن نمی‌گیرد و تازه‌سازی خودکارش بی‌فایده تکرار می‌شود
                // (باتری و شبکه). نصب نمی‌شود؛ مشاور هوشمند پیام فارسی روشن می‌دهد و بقیهٔ برنامه کامل کار می‌کند.
                if (AppCheckProviders.NAME == "play_integrity" && !com.example.util.GmsAvailability.isAvailable(ctx)) {
                    installed = true
                    return
                }
                val app = FirebaseApp.getApps(ctx).firstOrNull() ?: FirebaseApp.initializeApp(ctx) ?: return
                FirebaseAppCheck.getInstance(app).apply {
                    installAppCheckProviderFactory(AppCheckProviders.factory())
                    setTokenAutoRefreshEnabled(true)
                }
                installed = true
            }
        }
    }
}
