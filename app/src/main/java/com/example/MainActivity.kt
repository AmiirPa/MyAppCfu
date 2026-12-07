package com.example

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.ReportDrawnWhen
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.adaptive.AdaptiveEngine
import com.example.data.firebase.KonkoorCloudRepository
import com.example.data.firebase.CloudWriteOutbox
import com.example.data.firebase.authStateFlow
import com.example.data.focus.FocusSessionStore
import com.example.data.local.ActiveAccount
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

/**
 * Factory owned by [MainActivity]'s [androidx.lifecycle.ViewModelStore] so
 * [KonkoorViewModel] survives every Android 16 / 17 configuration change
 * (rotation, foldable fold/unfold, split-screen, desktop windowing resize,
 * dark mode toggle, and font-scale change) without losing UI state or leaking
 * Firestore listeners.
 */
private class KonkoorViewModelFactory(
    private val appContext: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(KonkoorViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        val user = try { Firebase.auth.currentUser } catch (_: Exception) { null }
        // Per-account local data: the signed-in uid gets its own store (guest = null).
        // App-wide singletons (memorised items, lesson marks) read the active account too.
        ActiveAccount.set(user?.uid)
        val store = try {
            LocalKonkoorStore(appContext, user?.uid)
        } catch (_: Exception) { null }
        val outbox = try {
            CloudWriteOutbox(appContext)
        } catch (_: Exception) { null }
        val repo = if (user != null) {
            try { KonkoorCloudRepository(appContext) } catch (_: Exception) { null }
        } else null
        val adaptiveEngine = try {
            AdaptiveEngine.create(appContext, user?.uid)
        } catch (_: Exception) { null }
        val focusStore = try {
            FocusSessionStore(appContext, accountId = user?.uid)
        } catch (_: Exception) { null }
        if (focusStore != null) {
            sharedPomodoroTimer.sessionRecorder = focusStore
        }
        return KonkoorViewModel(repo, user?.uid, store, adaptiveEngine, focusStore, outbox) as T
    }
}

class MainActivity : ComponentActivity() {

    private val viewModel: KonkoorViewModel by lazy(LazyThreadSafetyMode.NONE) {
        ViewModelProvider(
            this,
            KonkoorViewModelFactory(applicationContext)
        )[KonkoorViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // پیش‌بارگذاری فوری درس‌ها روی ترد پس‌زمینه در لحظهٔ ورود به برنامه
        com.example.data.curriculum.FlashcardAndQuizBank.warmUpAsync()
        // گزارش‌گیر خرابی: اگر برنامه به‌خاطر خطایی بمیرد، متن کامل خطا در
        // فایل crash-report.txt ذخیره می‌شود تا علت واقعی پیدا شود.
        CrashReporter.install(applicationContext)

        // ui-beauty: خروج نرم از صفحهٔ آغازین (Android 12+): نشان کمی بزرگ می‌شود و کل لایه
        // در ۲۸۰ میلی‌ثانیه محو می‌شود، به‌جای پرش ناگهانی به اولین قاب برنامه.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                splashScreen.setOnExitAnimationListener { splashView ->
                    val interpolator = android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f)
                    splashView.iconView?.animate()
                        ?.scaleX(1.12f)?.scaleY(1.12f)?.alpha(0f)
                        ?.setDuration(240L)?.setInterpolator(interpolator)?.start()
                    splashView.animate()
                        .alpha(0f)
                        .setStartDelay(40L)
                        .setDuration(280L)
                        .setInterpolator(interpolator)
                        .withEndAction { splashView.remove() }
                        .start()
                }
            }
        }

        // Android 15 / 16 / 17 Edge-to-Edge: transparent system bars with system-managed contrast
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        val activityViewModel = viewModel

        setContent {
            val context = LocalContext.current
            val themeController = remember { AppThemeController(context) }
            val uiState by activityViewModel.uiState.collectAsStateWithLifecycle()

            // Android 16 / 17 ProfilingManager & ART cold-start readiness signal
            ReportDrawnWhen { uiState.allLessons.isNotEmpty() }

            val authFlow = remember {
                try { Firebase.auth.authStateFlow() } catch (_: Exception) { null }
            }
            val currentUser = if (authFlow != null) {
                val s by authFlow.collectAsStateWithLifecycle(
                    initialValue = try { Firebase.auth.currentUser } catch (_: Exception) { null }
                )
                s
            } else null

            val appContext = context.applicationContext
            LaunchedEffect(currentUser?.uid) {
                val user = currentUser
                val repo = if (user != null) {
                    try { KonkoorCloudRepository(appContext) } catch (_: Exception) { null }
                } else null
                activityViewModel.onAuthChanged(user?.uid, repo)
            }

            val systemDark = isSystemInDarkTheme()
            val isDark = themeController.resolveIsDarkTheme(systemDark)
            DisposableEffect(isDark) {
                val statusBarStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                val navigationBarStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = statusBarStyle,
                    navigationBarStyle = navigationBarStyle
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
                onDispose {}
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
                                viewModel = activityViewModel,
                                currentUserId = currentUser?.uid,
                                userDisplayName = "دانش‌آموز عزیز"
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        runCatching {
            com.example.widget.StudyWidgetProvider.updateAllWidgets(applicationContext)
        }
    }
}
