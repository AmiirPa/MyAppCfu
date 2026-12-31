package com.example

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import com.example.ui.calm.skin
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
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
 * وابستگی‌های ViewModel (خواندن SharedPreferences/JSON، Firebase Auth، موتور تطبیقی) — fast-startup:
 * روی Dispatchers.IO ساخته می‌شوند تا ترد UI در onCreate درگیر دیسک نشود. معنای داده همان قبلی است.
 */
private class KonkoorDeps(
    val userId: String?,
    val store: LocalKonkoorStore?,
    val outbox: CloudWriteOutbox?,
    val repo: KonkoorCloudRepository?,
    val adaptiveEngine: AdaptiveEngine?,
    val focusStore: FocusSessionStore?
) {
    companion object {
        suspend fun build(appContext: Context): KonkoorDeps = withContext(Dispatchers.IO) {
            // کارهای شروع برنامه به شکل منظم و کم‌تعارض روی IO انجام می‌شوند تا هسته‌های CPU و دیسک قفل نشوند.
            com.example.data.ai.AppCheckSetup.install(appContext)
            runCatching { com.example.ui.theme.SystemFontMigration.runOnce(appContext) }
            runCatching { com.example.ui.calm.reading.ArabicFontStore.get(appContext) }
            runCatching { com.example.ui.calm.reading.FigureFontStore.get(appContext) }
            runCatching { com.example.ui.calm.AppLookState.init(appContext) }
            val user = try { Firebase.auth.currentUser } catch (_: Exception) { null }
            // Per-account local data: the signed-in uid gets its own store (guest = null).
            // App-wide singletons (memorised items, lesson marks) read the active account too.
            ActiveAccount.set(user?.uid)
            val store = try { LocalKonkoorStore(appContext, user?.uid) } catch (_: Exception) { null }
            val outbox = try { CloudWriteOutbox.get(appContext) } catch (_: Exception) { null }
            val repo = if (user != null) {
                try { KonkoorCloudRepository(appContext) } catch (_: Exception) { null }
            } else null
            val adaptiveEngine = try { AdaptiveEngine.create(appContext, user?.uid) } catch (_: Exception) { null }
            val focusStore = try { FocusSessionStore(appContext, accountId = user?.uid) } catch (_: Exception) { null }
            KonkoorDeps(user?.uid, store, outbox, repo, adaptiveEngine, focusStore)
        }
    }
}

/**
 * Factory owned by [MainActivity]'s [androidx.lifecycle.ViewModelStore] so
 * [KonkoorViewModel] survives every Android 16 / 17 configuration change
 * (rotation, foldable fold/unfold, split-screen, desktop windowing resize,
 * dark mode toggle, and font-scale change) without losing UI state or leaking
 * Firestore listeners. [deps] is null only when the ViewModel already exists
 * (configuration change), in which case [create] is never called.
 */
private class KonkoorViewModelFactory(
    private val deps: KonkoorDeps?
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(KonkoorViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        val d = deps ?: throw MissingDeps()
        if (d.focusStore != null) {
            sharedPomodoroTimer.sessionRecorder = d.focusStore
        }
        return KonkoorViewModel(d.repo, d.userId, d.store, d.adaptiveEngine, d.focusStore, d.outbox) as T
    }
}

private class MissingDeps : RuntimeException()

class MainActivity : ComponentActivity() {

    /** ViewModel موجود (تغییر پیکربندی) بدون ساخت وابستگی‌ها؛ null اگر هنوز ساخته نشده. */
    private fun existingViewModelOrNull(): KonkoorViewModel? = try {
        ViewModelProvider(this, KonkoorViewModelFactory(null))[KonkoorViewModel::class.java]
    } catch (_: MissingDeps) {
        null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // v78: debug builds log every disk read/write and network call made on the main thread (logcat «StrictMode»),
        // so a regression in startup or lesson opening shows up at once; release builds are untouched.
        if (BuildConfig.DEBUG) {
            android.os.StrictMode.setThreadPolicy(
                android.os.StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().detectNetwork().penaltyLog().build()
            )
        }
        // راه‌اندازی سبک: هیچ کاتالوگ فرعی، پیش‌بارگذاری دیسک یا بنر سنگینی در شروع برنامه بارگذاری نمی‌شود.
        // گزارش‌گیر خرابی: اگر برنامه به‌خاطر خطایی بمیرد، متن کامل خطا در
        // فایل crash-report.txt ذخیره می‌شود تا علت واقعی پیدا شود.
        CrashReporter.install(applicationContext)
        // v76: Moalem28 timer — each recorded focus interval also counts for the subject chosen in the timer
        val appCtx = applicationContext
        com.example.ui.calm.M28Profile.ensure(appCtx)
        sharedPomodoroTimer.focusSecondsListener = { secs -> com.example.ui.calm.M28TimerSubjects.add(appCtx, secs) }
        // v58.1: App Check (Play Integrity in release, debug provider in debug builds) before any Firebase AI Logic call.
        // perf-jank: installed on the IO thread that builds the ViewModel's dependencies (KonkoorDeps.build, which already
        // starts Firebase there), still before any screen — and so before any AI tutor call — is shown.

        // خروج سریع و نرم از صفحهٔ آغازین (Android 12+) بدون تأخیر مصنوعی اضافه.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                splashScreen.setOnExitAnimationListener { splashView ->
                    val interpolator = android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f)
                    splashView.iconView?.animate()
                        ?.scaleX(1.06f)?.scaleY(1.06f)?.alpha(0f)
                        ?.setDuration(90L)?.setInterpolator(interpolator)?.start()
                    splashView.animate()
                        .alpha(0f)
                        .setDuration(110L)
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

        // fast-startup: ViewModel موجود بی‌درنگ؛ وگرنه وابستگی‌ها روی IO ساخته می‌شوند و تا آن لحظه
        // (معمولاً چند ده میلی‌ثانیه) صفحهٔ آغازین/پس‌زمینهٔ پنجره دیده می‌شود — نه کل فهرست درس‌ها.
        val existing = existingViewModelOrNull()
        if (existing != null) {
            com.example.data.ai.AppCheckSetup.install(applicationContext)
            showContent(existing)
        } else {
            val appContext = applicationContext
            lifecycleScope.launch {
                val deps = withContext(Dispatchers.IO) { KonkoorDeps.build(appContext) }
                val vm = ViewModelProvider(this@MainActivity, KonkoorViewModelFactory(deps))[KonkoorViewModel::class.java]
                showContent(vm)
            }
        }
    }

    private fun showContent(activityViewModel: KonkoorViewModel) {
        shownViewModel = activityViewModel
        // merge «چفت و سینک»: planner logs write into this ViewModel (one source of truth for lesson progress)
        com.example.planner.bridge.PlannerLaunch.init(applicationContext)
        com.example.planner.bridge.PlannerProgressHub.attach(activityViewModel)
        handlePlannerIntent(intent, activityViewModel)
        setContent {
            // بلافاصله پس از رسم اولین قاب، بارگذاری پس‌زمینه را شروع کن تا کارت «درس امروز» بی‌درنگ آماده شود.
            LaunchedEffect(Unit) {
                androidx.compose.runtime.withFrameNanos { }
                com.example.data.curriculum.FlashcardAndQuizBank.warmUpAsync()
            }
            val context = LocalContext.current
            val themeController = remember { AppThemeController(context) }

            // Android 16 / 17 ProfilingManager & ART cold-start readiness signal (isolated so uiState changes never recompose the app root)
            ReportDrawnWhenLessonsReady(activityViewModel)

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
                    withContext(Dispatchers.IO) {
                        try { KonkoorCloudRepository(appContext) } catch (_: Exception) { null }
                    }
                } else null
                activityViewModel.onAuthChanged(user?.uid, repo)
            }

            val systemDark = isSystemInDarkTheme()
            // looks-10: «شب کم‌نور» همیشه تیره است؛ آیکون‌های نوار وضعیت روشن بمانند
            val isDark = themeController.resolveIsDarkTheme(systemDark) ||
                com.example.ui.calm.AppLookState.look.skin?.alwaysDark == true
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

    /**
     * «حالت هانوفر / گوشی دکمه‌ای»: کلیدهای عددی، * / #، منو و ← → پیش از فوکوس به میان‌برهای برنامه می‌روند
     * (فقط وقتی حالت روشن است و کاربر در حال تایپ نیست؛ وگرنه رفتار همیشگی).
     */
    override fun dispatchKeyEvent(event: android.view.KeyEvent): Boolean {
        val keys = com.example.ui.keypad.KeypadKeys
        if (runCatching { keys.dispatch(event) }.getOrDefault(false)) return true
        // کلید نرم راست گوشی دکمه‌ای = بازگشت (بعضی گوشی‌ها آن را خودشان BACK نمی‌فرستند)
        if (keys.enabled && event.keyCode == android.view.KeyEvent.KEYCODE_SOFT_RIGHT) {
            if (event.action == android.view.KeyEvent.ACTION_UP) onBackPressedDispatcher.onBackPressed()
            return true
        }
        if (super.dispatchKeyEvent(event)) return true
        // داخل درس ↑/↓ وقتی چیزی برای فوکوس نیست: پیمایش متن
        return runCatching { keys.dispatchFallback(event) }.getOrDefault(false)
    }

    /** «حالت هانوفر» / گوشی ۲ گیگ: کش‌های قابل‌بازسازی را به وقت نیاز اندروید خالی کن (هیچ دادهٔ کاربری پاک نمی‌شود). */
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        val lowRam = com.example.ui.calm.ds.CompactUi.on || runCatching {
            (getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager)?.isLowRamDevice == true
        }.getOrDefault(false)
        if (com.example.util.MemoryTrim.shouldTrim(level, lowRam)) com.example.util.MemoryTrim.trimAll()
    }

    /** the ViewModel [showContent] is showing; used by [onNewIntent] (Konkur planner lesson deep link) */
    private var shownViewModel: KonkoorViewModel? = null

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val vm = shownViewModel ?: return
        handlePlannerIntent(intent, vm)
    }

    /** Konkur planner deep links: a lesson to open, or a planner route (notification / widget / tile) */
    private fun handlePlannerIntent(intent: android.content.Intent?, vm: KonkoorViewModel) {
        com.example.planner.bridge.PlannerLaunch.takeLessonId(intent)?.let { vm.openLesson(it); return }
        // CalmAppRoot opens the planner screen when a route is pending
        com.example.planner.bridge.PlannerLaunch.takePlannerRoute(applicationContext, intent)
    }

    override fun onResume() {
        super.onResume()
        // planner repair: opening the app rebuilds a missing / stale planner day and re-arms its alarms (once a minute at most)
        com.example.planner.bridge.PlannerLaunch.onAppOpened(applicationContext)
    }

    override fun onStop() {
        super.onStop()
        runCatching {
            com.example.widget.StudyWidgetProvider.updateAllWidgets(applicationContext)
        }
        // Konkur planner: lessons completed here close the matching planner sessions and refresh its widgets
        com.example.planner.bridge.PlannerLaunch.onProgressMaybeChanged(applicationContext)
    }

    override fun onDestroy() {
        // merge: when the screen really goes away, planner writes go straight to the local store until the next start
        if (isFinishing) shownViewModel?.let { com.example.planner.bridge.PlannerProgressHub.detach(it) }
        super.onDestroy()
    }
}

@androidx.compose.runtime.Composable
private fun ReportDrawnWhenLessonsReady(viewModel: KonkoorViewModel) {
    val readyFlow = remember(viewModel) {
        viewModel.uiState.map { it.allLessons.isNotEmpty() }.distinctUntilChanged()
    }
    val ready by readyFlow.collectAsStateWithLifecycle(initialValue = false)
    ReportDrawnWhen { ready }
}
