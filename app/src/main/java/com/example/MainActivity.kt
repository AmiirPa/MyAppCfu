package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.adaptive.AdaptiveEngine
import com.example.data.firebase.KonkoorCloudRepository
import com.example.data.firebase.authStateFlow
import com.example.data.focus.FocusSessionStore
import com.example.data.local.LocalKonkoorStore
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmAppRoot
import com.example.ui.calm.CalmTheme
import com.example.ui.sharedPomodoroTimer
import com.example.ui.theme.AppThemeController
import com.example.ui.theme.MyApplicationTheme
import com.example.util.CrashReporter
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // پیش‌بارگذاری فوری درس‌ها روی ترد پس‌زمینه در لحظهٔ ورود به برنامه
        com.example.data.curriculum.FlashcardAndQuizBank.warmUpAsync()
        // گزارش‌گیر خرابی: اگر برنامه به‌خاطر خطایی بمیرد، متن کامل خطا در
        // فایل crash-report.txt ذخیره می‌شود تا علت واقعی پیدا شود.
        CrashReporter.install(applicationContext)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themeController = remember { AppThemeController(context) }
            val authFlow = remember {
                try { Firebase.auth.authStateFlow() } catch (_: Exception) { null }
            }
            val currentUser = if (authFlow != null) {
                val s by authFlow.collectAsStateWithLifecycle(
                    initialValue = try { Firebase.auth.currentUser } catch (_: Exception) { null }
                )
                s
            } else null

            // The ViewModel is intentionally created once: its cloud session is NOT
            // frozen from this first snapshot. Every later auth emission below calls
            // onAuthChanged, which (re)starts or cleanly stops cloud sync. Recreating
            // the ViewModel per user would wipe UI state (tab, open lesson) instead.
            val viewModel = remember {
                // فروشگاه محلی: اگر ساخته نشد، ViewModel بدون آن کار می‌کند
                // (برنامه خراب نمی‌شود؛ فقط پیشرفت محلی ذخیره نمی‌شود).
                val store = try {
                    LocalKonkoorStore(context.applicationContext)
                } catch (_: Exception) { null }
                val user = try { Firebase.auth.currentUser } catch (_: Exception) { null }
                val repo = if (user != null) {
                    try { KonkoorCloudRepository(context.applicationContext) } catch (_: Exception) { null }
                } else null
                // موتور تطبیقی: اگر ساخته نشد، ViewModel با engine=null کار می‌کند
                // و صفحه‌های تطبیقی «داده کافی نیست» نشان می‌دهند (اپ خراب نمی‌شود).
                val adaptiveEngine = try {
                    AdaptiveEngine.create(context.applicationContext)
                } catch (_: Exception) { null }
                // جلسه‌های تمرکز (§۸): اگر ساخته نشد، تایمر بدون ثبت کار می‌کند.
                val focusStore = try {
                    FocusSessionStore(context.applicationContext)
                } catch (_: Exception) { null }
                // قلاب ثبت پومودورو: فقط ثانیه‌های واقعی تمرکز ثبت می‌شوند؛
                // استراحت و مکث هرگز ثبت نمی‌شوند.
                if (focusStore != null) {
                    sharedPomodoroTimer.sessionRecorder = focusStore
                }
                KonkoorViewModel(repo, user?.uid, store, adaptiveEngine, focusStore)
            }

            // authFlow is the Firebase AuthStateListener (see authStateFlow() in
            // GoogleAuthHelper.kt). It used to feed only the header UI; it now also
            // drives the ViewModel's cloud session, so signing in after launch starts
            // sync and signing out stops the Firestore listeners and falls back to
            // the local store. The first emission matches the snapshot above and is
            // a no-op inside onAuthChanged.
            val appContext = context.applicationContext
            LaunchedEffect(currentUser?.uid) {
                val user = currentUser
                val repo = if (user != null) {
                    try { KonkoorCloudRepository(appContext) } catch (_: Exception) { null }
                } else null
                viewModel.onAuthChanged(user?.uid, repo)
            }

            val systemDark = isSystemInDarkTheme()
            val isDark = themeController.resolveIsDarkTheme(systemDark)
            androidx.compose.runtime.SideEffect {
                val window = (context as? android.app.Activity)?.window
                if (window != null) {
                    androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)?.let { controller ->
                        controller.isAppearanceLightStatusBars = !isDark
                        controller.isAppearanceLightNavigationBars = !isDark
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyApplicationTheme(themeController = themeController) {
                    // رابط کاربری «آرام و مینیمال»
                    CalmTheme {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            CalmAppRoot(
                                viewModel = viewModel,
                                currentUserId = currentUser?.uid,
                                userDisplayName = "دانش‌آموز عزیز"
                            )
                        }
                    }
                }
            }
        }
    }
}



