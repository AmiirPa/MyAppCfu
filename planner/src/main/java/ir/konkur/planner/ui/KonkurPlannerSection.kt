package ir.konkur.planner.ui

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import ir.konkur.engine.Fa
import ir.konkur.planner.ui.components.AppLogo
import ir.konkur.planner.ui.components.PermissionExplainDialog
import ir.konkur.planner.ui.screens.*
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch
import ir.konkur.planner.ui.theme.KonkurTheme
import java.util.Locale

/**
 * integration (MyAppCfu): the planner has no Activity of its own any more. Its whole UI (onboarding, the four inner tabs
 * امروز / درس‌ها / آزمون / تنظیمات and every settings / tools route) is this composable, shown as the «برنامهٔ امروز»
 * section of the host app's single planner screen. Notifications, widgets, the QS tile and the focus service open the
 * host app through [ir.konkur.planner.PlannerEntry] with a route, and the host passes it here as [route].
 *
 * @param tab the inner section shown: «today», «lessons», «tests» or «settings» — chosen by the host screen's own section
 *   switcher (the planner draws no tab bar of its own inside the host); [onTab] asks the host to switch
 * @param route a deep-link route («focus/12», «plan/20500», «pause», …) to open once; [onRouteConsumed] clears it
 * @param trusted false for a route that came from outside the app (another app's intent): only the read-only routes of
 *   [PlannerRoutes.EXTERNAL] are opened then (audit M15)
 * @param hostVerseFont the host's Arabic font for verses (see [LocalHostVerseFont])
 * @param active false while the section is composed but not on screen (the host's tab pager builds the page next to the
 *   one shown): the planner's self-opening dialogs (permission explainer, method walkthrough, plan diff, capacity sheet,
 *   messages, «ثبت مشکوک») wait until it is shown, instead of popping up over another tab of the host
 * @param ui the host app's own design-system components ([ir.konkur.planner.bridge.PlannerUiKit]): with it every planner
 *   card, header, button, section title, pill, progress bar, empty state, icon tile and subject badge is the app's own, so
 *   the planner reads as part of the app rather than a second app inside it; null = the planner's own look
 * @param onRootChanged true while the planner shows one of its tab roots, false while a pushed planner screen (a settings
 *   page, the focus timer, a tool …) is open — the host hides its section switcher then, like any other pushed screen of
 *   the app (its header with the back button is the only bar)
 */
@Composable
fun KonkurPlannerSection(
    modifier: Modifier = Modifier,
    tab: String = "today",
    onTab: (String) -> Unit = {},
    route: String? = null,
    trusted: Boolean = false,
    onRouteConsumed: () -> Unit = {},
    active: Boolean = true,
    hostVerseFont: androidx.compose.ui.text.font.FontFamily? = null,
    ui: ir.konkur.planner.bridge.PlannerUiKit? = null,
    onRootChanged: (Boolean) -> Unit = {},
    /** MyAppCfu v73: true while the planner shows its own setup wizard (the host then hides its header) */
    onOnboarding: (Boolean) -> Unit = {}
) {
    val ctx = LocalContext.current
    // one app: the host's subject icons, and (on every show) its week start, digits and subject colours
    DisposableEffect(ui) {
        ir.konkur.planner.ui.components.SubjectIcons.host = ui?.let { k -> { id: String -> k.subjectIcon(id) } }
        onDispose { }
    }
    LaunchedEffect(active) { if (active) ir.konkur.planner.bridge.PlannerSync.applyHostLook(ctx.applicationContext) }
    // opening the planner tab pulls what changed in «دروس» (a finished / unticked lesson) right away, not only on resume
    // speed: activation only here; the sync runs once the section is actually on screen (below), not also while the
    // host's pager pre-builds this page next to «امروز»
    LaunchedEffect(Unit) { ir.konkur.planner.PlannerNs.activate(ctx.applicationContext) }
    // MyAppCfu: once, when exact alarms / the battery exemption are missing — what makes session notifications late
    if (active) ir.konkur.planner.notify.DeliveryPrompt()
    val vm: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    // the host's tab pager keeps this section composed while the student is on another tab, so neither the first
    // composition nor ON_RESUME runs when they come back to it: what changed in «دروس» / مرورها meanwhile is pulled now
    LaunchedEffect(active) {
        if (active) { ir.konkur.planner.bridge.PlannerSync.onHostProgressChanged(ctx.applicationContext); vm.refreshDashboard() }
    }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    val activeNow by androidx.compose.runtime.rememberUpdatedState(active)
    DisposableEffect(lifecycle) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e ->
            val act = ctx.findActivity()
            when (e) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> {
                    // speed: only when the planner is the page on screen (the host syncs on its own onStop otherwise)
                    if (activeNow) { ir.konkur.planner.bridge.PlannerSync.onHostProgressChanged(ctx); vm.refreshDashboard() }
                    ir.konkur.planner.bridge.PlannerSync.onAppOpened(ctx)
                    act?.let { ir.konkur.planner.island.IslandController.setAppInFront(it, true) }
                }
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> act?.let { ir.konkur.planner.island.IslandController.setAppInFront(it, false) }
                else -> {}
            }
        }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }
    var pendingRoute by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(route, trusted) {
        if (route != null) { pendingRoute = PlannerRoutes.accept(route, trusted); onRouteConsumed() }
    }
    // the planner keeps its own Persian locale / RTL whatever the host is set to
    val baseCfg = LocalConfiguration.current
    val faCtx = remember(ctx, baseCfg) {
        val cfg = Configuration(baseCfg); cfg.setLocale(Locale("fa", "IR")); cfg.setLayoutDirection(Locale("fa", "IR"))
        object : android.content.ContextWrapper(ctx) {
            private val res = ctx.createConfigurationContext(cfg).resources
            override fun getResources(): android.content.res.Resources = res
        }
    }
    // off screen the planner's NavHost must not take the system back press: with a planner screen open and the host's
    // «امروز» tab shown, back popped the hidden planner instead of acting on the visible tab. A private dispatcher nobody
    // calls stands in for the real one until the section is shown again.
    val hostBackOwner = androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current
    val hostLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val idleBackOwner = remember(hostLifecycleOwner) {
        object : androidx.activity.OnBackPressedDispatcherOwner {
            override val onBackPressedDispatcher: androidx.activity.OnBackPressedDispatcher = androidx.activity.OnBackPressedDispatcher()
            override val lifecycle: androidx.lifecycle.Lifecycle get() = hostLifecycleOwner.lifecycle
        }
    }
    val backOwner: androidx.activity.OnBackPressedDispatcherOwner = if (active && hostBackOwner != null) hostBackOwner else idleBackOwner
    CompositionLocalProvider(LocalContext provides faCtx, androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl,
        LocalPlannerActive provides active, androidx.activity.compose.LocalOnBackPressedDispatcherOwner provides backOwner,
        LocalHostVerseFont provides hostVerseFont, ir.konkur.planner.bridge.LocalPlannerUi provides ui) {
        // the host screen already sits below the status bar (its header): the planner's own status-bar paddings are 0 here
        Box(modifier.consumeWindowInsets(WindowInsets.statusBars)) {
            val appState by vm.appPrefs.collectAsStateWithLifecycle()
            val app = appState
            if (app == null) {
                ir.konkur.planner.ui.theme.KonkurThemeHosted { if (ui == null) Splash() else HostedLoading() }
                return@Box
            }
            // one app: digits like the host app everywhere (its «اعداد فارسی»; Persian when it cannot be read) — the
            // planner's own digit / theme / font choices are the host's appearance settings now
            ir.konkur.engine.Fa.englishDigits = remember(active) {
                ir.konkur.planner.bridge.PlannerSync.hostAppearance(ctx.applicationContext)?.persianDigits == false
            }
            ir.konkur.planner.ui.theme.SubjectColors.overrides = app.subjectColors
            // one look: inside the app the planner's own status-colour choice (its hidden «شکل برنامه» screen) does not apply
            ir.konkur.planner.ui.theme.KonkurThemeHosted(if (ui != null) ir.konkur.planner.data.AppPrefs.DEFAULT_STATUS else app.statusColors) {
                val profile by vm.profile.collectAsStateWithLifecycle()
                val p = profile
                if (p == null) { if (ui == null) Splash() else HostedLoading() }
                else {
                    val nav = rememberNavController()
                    // a pushed planner screen hides the host's section switcher (one header, one navigation, like the app)
                    val entry by nav.currentBackStackEntryAsState()
                    val atRoot = entry?.destination?.route.let { it == null || it == "main" || it == "onboarding" }
                    LaunchedEffect(atRoot) { onRootChanged(atRoot) }
                    LaunchedEffect(p.onboardingDone) { onOnboarding(!p.onboardingDone) }
                    val appP by vm.appPrefs.collectAsStateWithLifecycle()
                    // the host's section switcher picks the inner tab: back to the tab's root screen when it changes
                    LaunchedEffect(tab) { if (p.onboardingDone) runCatching { nav.popBackStack("main", false) } }
                    // clean-ui: the notification explainer is asked once at the host app's first start (CalmApp), not here;
                    // a denial shows the one-line «اعلان‌ها خاموش است — روشن کن» row at the top of the host's «برنامه‌ریز» tab
                    AppNav(nav, vm, if (p.onboardingDone) "main" else "onboarding", tab) { onTab(it) }
                    LaunchedEffect(pendingRoute, p.onboardingDone) {
                        val r = pendingRoute
                        if (r != null && p.onboardingDone) {
                            // v13.1: «plan/<epochDay>» opens the plan on THAT day; v14 «start_next» starts the next session
                            if (r == "start_next") { vm.startNext { id -> if (id != null) nav.safeNavigate("focus/$id") }; pendingRoute = null; return@LaunchedEffect }
                            val dl = DeepLink.parse(r)
                            if (dl.day != null) vm.planTarget = dl.day
                            val m = routeAlias(dl.route)
                            if (m in TAB_ROUTES) { onTab(m); nav.popBackStack("main", false) }
                            else nav.safeNavigate(m)
                            pendingRoute = null
                        }
                    }
                    if (active) vm.diff?.let { d -> DiffDialog(d) { vm.diff = null } }
                    if (active) vm.capacity?.let { c -> CapacitySheet(c) { vm.capacity = null } }
                    val ctxT = LocalContext.current
                    if (active) {
                        if (!ir.konkur.planner.data.AutoPopups.mayOpen(appP, ir.konkur.planner.data.AutoPopups.MESSAGE)) vm.message?.let { m ->
                            LaunchedEffect(m) { android.widget.Toast.makeText(ctxT, Fa.text(m), android.widget.Toast.LENGTH_LONG).show(); vm.message = null }
                        } else vm.message?.let { m ->
                            AlertDialog(onDismissRequest = { vm.message = null }, confirmButton = { TextButton({ vm.message = null }) { Text("باشه") } },
                                text = { Text(Fa.text(m)) })
                        }
                    }
                    if (vm.busy) BusyOverlay()
                }
            }
        }
    }
}

/**
 * the host app's font for Arabic verses / phrases (its «فونت عبارات عربی» setting), so a verse in the planner looks like
 * the same verse anywhere else in the app; null = the planner's own verse font
 */
val LocalHostVerseFont = compositionLocalOf<androidx.compose.ui.text.font.FontFamily?> { null }

/** false while the planner section is composed off screen (see [KonkurPlannerSection]'s `active`) */
val LocalPlannerActive = compositionLocalOf { true }

/** the Activity behind a (wrapped) context */
tailrec fun Context.findActivity(): android.app.Activity? = when (this) {
    is android.app.Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

/** screen pinning during focus (was MainActivity.pinScreen / unpinScreen) */
fun Context.pinScreen() = runCatching { findActivity()?.startLockTask() }
fun Context.unpinScreen() = runCatching { findActivity()?.stopLockTask() }

/**
 * audit M15: routes a deep link may open. Our own notifications / widgets / tile carry the install token
 * ([ir.konkur.planner.PlannerEntry]) and may open any planner route; a route from anywhere else may only open a screen
 * (never start a session, change data or open the backup).
 */
object PlannerRoutes {
    private val ACTING = setOf("start_next", "backup", "doubt_add", "wrong_add", "report_new")
    val EXTERNAL_PREFIXES = listOf("today", "home", "lessons", "tests", "settings", "more", "plan", "plan/", "calendar", "stats", "focus/", "log/",
        "pause", "notifications", "notif_layout", "flash_review", "report_day", "report_week")
    fun accept(route: String, trusted: Boolean): String? {
        val r = route.trim().take(80)
        if (r.isEmpty()) return null
        if (trusted) return r
        if (r in ACTING) return null
        return r.takeIf { x -> EXTERNAL_PREFIXES.any { p -> if (p.endsWith("/")) x.startsWith(p) else x == p } }
    }
}

/** v13: four tabs (the user «برنامه خیلی پیچیده و شلوغ شده»): امروز / درس‌ها / آزمون / تنظیمات */
val TAB_ROUTES = setOf("today", "lessons", "tests", "settings")

/** routes used by widgets / notifications that are not screens of their own; v12 tab names map onto the v13 tabs */
/** v13.1 notification / widget deep links: «plan/<epochDay>» → the plan screen on that day; «focus/<id>» kept as is */
object DeepLink {
    data class Target(val route: String, val day: Long? = null)
    fun parse(r: String): Target {
        val m = Regex("^plan/(-?\\d+)$").find(r) ?: return Target(r)
        return Target("plan", m.groupValues[1].toLongOrNull())
    }
    fun planDay(day: Long) = "plan/$day"
}

fun routeAlias(r: String): String = when {
    r == "home" -> "today"
    r == "more" -> "settings"
    r == "progress" || r.startsWith("progress/") -> "books"
    r == "advisor" -> "advisor_hub"
    else -> r
}

/** never crash on a route from an old widget / notification: unknown routes open Home */
fun androidx.navigation.NavHostController.safeNavigate(r0: String) {
    val r = routeAlias(r0)
    runCatching { navigate(r) { launchSingleTop = true } }.onFailure { runCatching { popBackStack("main", false) } }
}

@Composable
private fun Splash() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { AppLogo(96.dp) }
}

@Composable
private fun BusyOverlay() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LinearProgressIndicator(Modifier.fillMaxWidth().statusBarsPadding())
    }
}

private const val NOTIF_ASKED_KEY = "notifAsked2"

/**
 * clean-ui: the notification permission explainer (Android 13+), asked once. The host app shows it at its first start
 * (CalmApp, after the first-run choices), not only when the planner opens. Same SharedPreferences key as before
 * ([NOTIF_ASKED_KEY]), so a user who was already asked is not asked again.
 */
@Composable
fun NotificationPermissionAsk() {
    if (Build.VERSION.SDK_INT < 33) return
    val ctx = LocalContext.current
    val sp = remember(ctx) { NotificationAsk.prefs(ctx) }
    // audit L6: asked once automatically; after a denial the explainer never re-opens by itself on every start — the
    // permissions screen (Settings › بررسی اجازه‌ها) and the «برنامه‌ریز» row open the system notification settings instead.
    // «notifAsked2»: an older build could show this explainer over the host's first screen, where «بعداً» stopped it for
    // good; it is asked once more (same key as before this change, so nobody is asked twice).
    var asked by rememberSaveable { mutableStateOf(sp.getBoolean(NOTIF_ASKED_KEY, false)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { sp.edit().putBoolean(NOTIF_ASKED_KEY, true).apply(); asked = true }
    val granted = androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
    if (!granted && !asked) {
        PermissionExplainDialog(
            "اجازه‌ی اعلان",
            "برای اینکه سر هر جلسه بنویسد «الان شروع درس …»، پایان جلسه و استراحت را خبر بدهد و مرورهای روزانه را یادت بیندازد، برنامه باید اعلان نشان دهد. هیچ تبلیغی ارسال نمی‌شود.",
            onConfirm = { NotificationAsk.markRequested(ctx); launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS) },
            onDismiss = { sp.edit().putBoolean(NOTIF_ASKED_KEY, true).apply(); asked = true })
    }
}

/** clean-ui: shared state of the notification ask (host first-start dialog and the «برنامه‌ریز» row). */
object NotificationAsk {
    fun prefs(ctx: Context): android.content.SharedPreferences =
        ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("perm"), Context.MODE_PRIVATE)
    /** true once the explainer was answered (allowed or «بعداً») */
    fun asked(ctx: Context): Boolean = prefs(ctx).getBoolean(NOTIF_ASKED_KEY, false)
    fun markAsked(ctx: Context) { prefs(ctx).edit().putBoolean(NOTIF_ASKED_KEY, true).apply() }
    /** true once the system permission dialog was really launched from this app */
    fun requested(ctx: Context): Boolean = prefs(ctx).getBoolean("notifRequested", false)
    fun markRequested(ctx: Context) { prefs(ctx).edit().putBoolean("notifRequested", true).apply() }
    /** notifications can be shown (permission on Android 13+, and the app's notifications not switched off) */
    fun enabled(ctx: Context): Boolean {
        val perm = Build.VERSION.SDK_INT < 33 || androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        return perm && androidx.core.app.NotificationManagerCompat.from(ctx).areNotificationsEnabled()
    }
    /** the system notification settings of this app (falls back to the app details page) */
    fun openSettings(ctx: Context) {
        val i = if (Build.VERSION.SDK_INT >= 26) Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, ctx.packageName)
        else Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.fromParts("package", ctx.packageName, null))
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { ctx.startActivity(i) }.onFailure {
            runCatching {
                ctx.startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.fromParts("package", ctx.packageName, null)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        }
    }
}


@Composable
fun AppNav(nav: NavHostController, vm: MainViewModel, start: String, tab: String, onTab: (String) -> Unit) {
    // the host app's own screen transitions (CalmApp: forward = a short slide in from the left in RTL + fade, 220 ms
    // «emphasized»; back = from the right; the old screen fades out in 120 ms), none with reduce-motion
    val still = ir.konkur.planner.ui.components.reduceMotion()
    val emph = androidx.compose.animation.core.CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    NavHost(nav, startDestination = start,
        enterTransition = { if (still) EnterTransition.None else slideInHorizontally(tween(220, easing = emph)) { -it / 12 } + fadeIn(tween(220, easing = emph)) },
        exitTransition = { if (still) ExitTransition.None else fadeOut(tween(120)) },
        popEnterTransition = { if (still) EnterTransition.None else slideInHorizontally(tween(220, easing = emph)) { it / 12 } + fadeIn(tween(220, easing = emph)) },
        popExitTransition = { if (still) ExitTransition.None else fadeOut(tween(120)) }
    ) {
        composable("onboarding") {
            OnboardingScreen(vm) { nav.navigate("main") { popUpTo("onboarding") { inclusive = true } } }
        }
        composable("main") { MainTabs(vm, nav, tab, onTab) }
        composable("focus/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) {
            FocusScreen(vm, it.arguments?.getLong("id") ?: -1, onLog = { id -> nav.navigate("log/$id") }, onBlocked = { nav.navigate("blocked") }, go = { r -> nav.safeNavigate(r) }) { nav.popBackStack() }
        }
        composable("log/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) {
            LogScreen(vm, it.arguments?.getLong("id") ?: -1) { nav.popBackStack() }
        }
        composable("blocked") { BlockedLogScreen(vm) { nav.popBackStack() } }
        composable("schedule") { ScheduleEditorScreen(vm) { nav.popBackStack() } }
        composable("mastery") { MasteryEditScreen(vm) { nav.popBackStack() } }
        composable("study_style") { StudyStyleScreen(vm) { nav.popBackStack() } }
        composable("plan_settings") { PlanSettingsScreen(vm) { nav.popBackStack() } }
        composable("school") { SchoolScreen(vm) { nav.popBackStack() } }
        composable("my_profile") { MyProfileScreen(vm) { nav.popBackStack() } }
        composable("calc") { CalcScreen(vm) { nav.popBackStack() } }
        composable("notifications") { NotificationSettingsScreen(vm, { nav.popBackStack() }) { nav.navigate(it) } }
        composable("notif_layout") { NotifPrefsScreen(vm, { nav.popBackStack() }) { nav.navigate(it) } }
        composable("style_w") { StyleScreen(vm, "w") { nav.popBackStack() } }
        composable("style_n") { StyleScreen(vm, "n") { nav.popBackStack() } }
        composable("soldier") { SoldierScreen(vm) { nav.popBackStack() } }
        composable("quotes") { QuotesScreen(vm) { nav.popBackStack() } }
        composable("focus_settings") { FocusSettingsScreen(vm, onLog = { nav.navigate("blocked") }) { nav.popBackStack() } }
        composable("appearance") { AppearanceScreen(vm) { nav.popBackStack() } }
        composable("backup") { BackupScreen(vm) { nav.popBackStack() } }
        composable("llm") { LlmSettingsScreen(vm) { nav.popBackStack() } }
        composable("books") { BooksScreen(vm) { nav.popBackStack() } }
        composable("advisor") { AdvisorScreen(vm) { nav.popBackStack() } }
        composable("widgets") { WidgetsHelpScreen({ nav.popBackStack() }) { nav.navigate(it) } }
        composable("usage") { UsageScreen(vm) { nav.popBackStack() } }
        composable("wake_bed") { WakeBedScreen { nav.popBackStack() } }
        composable("all_lessons") { AllLessonsScreen({ nav.popBackStack() }) }
        composable("v7settings") { V7SettingsScreen(vm, { nav.popBackStack() }) { nav.navigate(it) } }
        composable("method_guide") { MethodGuideScreen(vm) { nav.popBackStack() } }
        composable("about") { AboutScreen(vm) { nav.popBackStack() } }
        composable("pause") { PauseScreen(vm) { nav.popBackStack() } }
        composable("report_day") { ReportScreen(vm, false, { nav.popBackStack() }) { nav.safeNavigate(it) } }
        composable("report_week") { ReportScreen(vm, true, { nav.popBackStack() }) { nav.safeNavigate(it) } }
        composable("exam_dates") { ExamDatesScreen(vm) { nav.popBackStack() } }
        composable("feasibility") { FeasibilityScreen { nav.popBackStack() } }
        composable("nahaei") { NahaeiScreen(vm, { nav.popBackStack() }) { nav.safeNavigate(it) } }
        composable("exclusions") { ExclusionsScreen(vm) { nav.popBackStack() } }
        composable("v6tools") { V6ToolsScreen(vm) { nav.popBackStack() } }
        composable("permissions") { PermissionsScreen { nav.popBackStack() } }
        /* ---- v14 ---- */
        composable("report_cards") { ReportCardsScreen(vm, { nav.safeNavigate(it) }) { nav.popBackStack() } }
        composable("report_new") { ReportNewScreen(vm) { nav.popBackStack() } }
        composable("capacity") { CapacityScreen(vm, { nav.safeNavigate(it) }) { nav.popBackStack() } }
        composable("typo") { TypoScreen(vm) { nav.popBackStack() } }
        composable("coefficients") { CoefficientsScreen { nav.popBackStack() } }
        composable("wrongs") { WrongsScreen(vm, { nav.safeNavigate(it) }) { nav.popBackStack() } }
        composable("wrong_add") { WrongAddScreen { nav.popBackStack() } }
        composable("doubts") { DoubtsScreen(vm, false) { nav.popBackStack() } }
        composable("doubt_add") { DoubtsScreen(vm, true) { nav.popBackStack() } }
        composable("flash") { FlashDecksScreen(vm, { nav.safeNavigate(it) }) { nav.popBackStack() } }
        composable("flash_review") { FlashReviewScreen(null) { nav.popBackStack() } }
        composable("flash_review/{s}") { FlashReviewScreen(it.arguments?.getString("s")) { nav.popBackStack() } }
        // v15.1 (E, the user): «خروجی پی‌دی‌اف» (pdf) and «خلاصه‌های صوتی» (voice) have no route any more (code and data kept)
        composable("minutes") { MinutesScreen({ nav.safeNavigate(it) }) { nav.popBackStack() } }
        composable("answer_sheet") { AnswerSheetScreen(null, null) { nav.popBackStack() } }
        composable("answer_sheet_q/{s}/{n}") { AnswerSheetScreen(it.arguments?.getString("s"), it.arguments?.getString("n")?.toIntOrNull()) { nav.popBackStack() } }
        composable("advisor_hub") { AdvisorHubScreen(vm, { nav.popBackStack() }) { nav.safeNavigate(it) } }
        // v13: the v12 tabs «برنامه / تقویم / آمار» are screens of «درس‌ها» now (a back button above, same content)
        composable("plan") { PushedTab("برنامه‌ی روزها", { nav.popBackStack() }) { PlanScreen(vm) { r -> val m = routeAlias(r); if (m in TAB_ROUTES) { onTab(m); nav.popBackStack("main", false) } else nav.safeNavigate(m) } } }
        composable("calendar") { PushedTab("تقویم", { nav.popBackStack() }) { CalendarScreen(vm) { r -> val m = routeAlias(r); if (m in TAB_ROUTES) { onTab(m); nav.popBackStack("main", false) } else nav.safeNavigate(m) } } }
        composable("stats") { PushedTab("آمار", { nav.popBackStack() }) { StatsScreen(vm) { r -> val m = routeAlias(r); if (m in TAB_ROUTES) { onTab(m); nav.popBackStack("main", false) } else nav.safeNavigate(m) } } }
    }
    // v9 row 43: a too-early «خواندم» anywhere in the app → «ثبت مشکوک» asks for the real minutes
    if (LocalPlannerActive.current) vm.suspectFor?.let { id ->
        val sb by vm.block(id).collectAsStateWithLifecycle(null)
        sb?.let { SuspectSheet(vm, it) { vm.suspectFor = null } }
    }
}

@Composable
fun MainTabs(vm: MainViewModel, nav: NavHostController, tab: String, onTab: (String) -> Unit) {
    // integration (MyAppCfu): no bottom bar / rail / pager of the planner's own — the host planner screen's section
    // switcher is the one navigation (one app, one navigation style). Each inner tab keeps its own saved state.
    val go: (String) -> Unit = { r -> val m = routeAlias(r); if (m in TAB_ROUTES) onTab(m) else nav.safeNavigate(m) }
    val holder = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    val t = if (tab in TAB_ROUTES) tab else "today"
    Box(Modifier.fillMaxSize()) {
        holder.SaveableStateProvider(t) {
            when (t) {
                "today" -> { HomeScreen(vm, go); if (LocalPlannerActive.current) MethodWalkthrough(vm) }
                "lessons" -> LessonsHub(vm, go)
                "tests" -> TestsHub(vm, go)
                else -> SettingsHub(vm, go)
            }
        }
    }
}

/** a former tab shown as a pushed screen: header with back, the screen below (its own status-bar inset consumed) */
@Composable
fun PushedTab(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ir.konkur.planner.ui.components.ScreenHeader(title, onBack = onBack)
        Box(Modifier.weight(1f).consumeWindowInsets(WindowInsets.statusBars)) { content() }
    }
}


/** v69: inside the app, while the planner's saved data loads: one quiet line instead of an empty page. */
@Composable
private fun HostedLoading() {
    Box(androidx.compose.ui.Modifier.fillMaxSize().padding(24.dp), contentAlignment = androidx.compose.ui.Alignment.TopCenter) {
        Text("در حال آماده کردن برنامه…", color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
    }
}
