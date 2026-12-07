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
 * @param route a deep-link route («focus/12», «plan/20500», «pause», …) to open once; [onRouteConsumed] clears it
 * @param trusted false for a route that came from outside the app (another app's intent): only the read-only routes of
 *   [PlannerRoutes.EXTERNAL] are opened then (audit M15)
 */
@Composable
fun KonkurPlannerSection(modifier: Modifier = Modifier, route: String? = null, trusted: Boolean = false, onRouteConsumed: () -> Unit = {}) {
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { ir.konkur.planner.PlannerNs.activate(ctx.applicationContext) }
    val vm: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e ->
            val act = ctx.findActivity()
            when (e) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> {
                    ir.konkur.planner.bridge.PlannerSync.onHostProgressChanged(ctx); vm.refreshDashboard()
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
    CompositionLocalProvider(LocalContext provides faCtx, androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
        Box(modifier) {
            val appState by vm.appPrefs.collectAsStateWithLifecycle()
            val app = appState
            if (app == null) {
                KonkurTheme { Splash() }
                return@Box
            }
            ir.konkur.engine.Fa.englishDigits = app.englishDigits
            ir.konkur.planner.ui.theme.SubjectColors.overrides = app.subjectColors
            KonkurTheme(app.theme, app.customFontPath, app.accent, app.fontScale, app.dynamicColor, app.statusColors, app.appFont, app.englishDigits) {
                val profile by vm.profile.collectAsStateWithLifecycle()
                val p = profile
                if (p == null) Splash()
                else {
                    val nav = rememberNavController()
                    var tab by rememberSaveable { mutableStateOf("today") }
                    val appP by vm.appPrefs.collectAsStateWithLifecycle()
                    if (ir.konkur.planner.data.AutoPopups.mayOpen(appP, ir.konkur.planner.data.AutoPopups.PERMISSION)) NotificationPermissionAsk()
                    AppNav(nav, vm, if (p.onboardingDone) "main" else "onboarding", tab) { tab = it }
                    LaunchedEffect(pendingRoute, p.onboardingDone) {
                        val r = pendingRoute
                        if (r != null && p.onboardingDone) {
                            // v13.1: «plan/<epochDay>» opens the plan on THAT day; v14 «start_next» starts the next session
                            if (r == "start_next") { vm.startNext { id -> if (id != null) nav.safeNavigate("focus/$id") }; pendingRoute = null; return@LaunchedEffect }
                            val dl = DeepLink.parse(r)
                            if (dl.day != null) vm.planTarget = dl.day
                            val m = routeAlias(dl.route)
                            if (m in TAB_ROUTES) { tab = m; nav.popBackStack("main", false) }
                            else nav.safeNavigate(m)
                            pendingRoute = null
                        }
                    }
                    vm.diff?.let { d -> DiffDialog(d) { vm.diff = null } }
                    vm.capacity?.let { c -> CapacitySheet(c) { vm.capacity = null } }
                    val ctxT = LocalContext.current
                    if (!ir.konkur.planner.data.AutoPopups.mayOpen(appP, ir.konkur.planner.data.AutoPopups.MESSAGE)) vm.message?.let { m ->
                        LaunchedEffect(m) { android.widget.Toast.makeText(ctxT, Fa.text(m), android.widget.Toast.LENGTH_LONG).show(); vm.message = null }
                    } else vm.message?.let { m ->
                        AlertDialog(onDismissRequest = { vm.message = null }, confirmButton = { TextButton({ vm.message = null }) { Text("باشه") } },
                            text = { Text(Fa.text(m)) })
                    }
                    if (vm.busy) BusyOverlay()
                }
            }
        }
    }
}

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
        "pause", "notifications", "flash_review", "report_day", "report_week")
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

@Composable
private fun NotificationPermissionAsk() {
    if (Build.VERSION.SDK_INT < 33) return
    val ctx = LocalContext.current
    val sp = remember(ctx) { ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("perm"), Context.MODE_PRIVATE) }
    // audit L6: asked once automatically; after a denial the explainer never re-opens by itself on every start — the
    // permissions screen (Settings › بررسی اجازه‌ها) opens the system notification settings instead
    var asked by rememberSaveable { mutableStateOf(sp.getBoolean("notifAsked", false)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { sp.edit().putBoolean("notifAsked", true).apply(); asked = true }
    val granted = androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
    if (!granted && !asked) {
        PermissionExplainDialog(
            "اجازه‌ی اعلان",
            "برای اینکه سر هر جلسه بنویسد «الان شروع درس …»، پایان جلسه و استراحت را خبر بدهد و مرورهای روزانه را یادت بیندازد، برنامه باید اعلان نشان دهد. هیچ تبلیغی ارسال نمی‌شود.",
            onConfirm = { launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS) },
            onDismiss = { sp.edit().putBoolean("notifAsked", true).apply(); asked = true })
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector, val iconSel: ImageVector)
private val tabs = listOf(
    Tab("today", "امروز", Icons.Outlined.WbSunny, Icons.Filled.WbSunny),
    Tab("lessons", "درس‌ها", Icons.Outlined.AutoStories, Icons.Filled.AutoStories),
    Tab("tests", "آزمون", Icons.Outlined.Quiz, Icons.Filled.Quiz),
    Tab("settings", "تنظیمات", Icons.Outlined.Settings, Icons.Filled.Settings)
)

@Composable
fun AppNav(nav: NavHostController, vm: MainViewModel, start: String, tab: String, onTab: (String) -> Unit) {
    NavHost(nav, startDestination = start,
        enterTransition = { fadeIn(tween(160)) },
        exitTransition = { fadeOut(tween(180)) },
        popEnterTransition = { fadeIn(tween(160)) },
        popExitTransition = { fadeOut(tween(140)) }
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
        composable("calc") { CalcScreen(vm) { nav.popBackStack() } }
        composable("notifications") { NotificationSettingsScreen(vm, { nav.popBackStack() }) { nav.navigate(it) } }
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
    vm.suspectFor?.let { id ->
        val sb by vm.block(id).collectAsStateWithLifecycle(null)
        sb?.let { SuspectSheet(vm, it) { vm.suspectFor = null } }
    }
}

@Composable
fun MainTabs(vm: MainViewModel, nav: NavHostController, tab: String, onTab: (String) -> Unit) {
    // v13: Material window-size classes + font scale ([WindowSizes]): rail from «medium», short labels when compact
    val cfg = LocalConfiguration.current
    val ws = remember(cfg.screenWidthDp, cfg.fontScale) { WindowSizes.of(cfg.screenWidthDp, cfg.fontScale) }
    val wide = ws.navRail
    val unseen by vm.unseen.collectAsStateWithLifecycle()
    val go: (String) -> Unit = { r -> val m = routeAlias(r); if (m in TAB_ROUTES) onTab(m) else nav.safeNavigate(m) }
    // v6: tabs switch with a short crossfade, no horizontal slide. v5 used an outer HorizontalPager whose
    // currentPage fed back into the selected tab: jumping two tabs (خانه → تقویم) passed «برنامه» midway, which
    // restarted the animation and cancelled it, leaving two tabs half on screen. Each tab keeps its own state.
    val holder = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    // v7: horizontal swipe between tabs restored (HorizontalPager follows the RTL layout: the first tab is on the right).
    // Taps jump with scrollToPage (no animation through the tabs in between — the v5 bug), and only the SETTLED page
    // feeds back into the selected tab, so a jump never passes through a middle tab.
    // v12: the PAGER is the single source of truth for the visible tab. The bar's selected item follows targetPage (the
    // page a swipe / an animation is heading to: no flicker through middle tabs, no flip back mid-gesture); a tap
    // animates the pager (a far jump first snaps to the neighbour of the target, so only one page slides); the parent's
    // [tab] is told only when the pager SETTLES, and an outside change of [tab] (deep link, «go») animates the pager.
    val routes = tabs.map { it.route }
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    val natural = app?.swipeNatural != false
    val pager = androidx.compose.foundation.pager.rememberPagerState(initialPage = routes.indexOf(tab).coerceAtLeast(0)) { routes.size }
    val scope = rememberCoroutineScope()
    val shownTab by remember { derivedStateOf { routes[pager.targetPage.coerceIn(0, routes.size - 1)] } }
    val goTab: (String) -> Unit = { r ->
        val i = routes.indexOf(r)
        if (i >= 0 && i != pager.targetPage) scope.launch {
            if (kotlin.math.abs(i - pager.currentPage) > 1) pager.scrollToPage(i + if (i > pager.currentPage) -1 else 1)
            pager.animateScrollToPage(i)
        }
    }
    LaunchedEffect(tab) { val i = routes.indexOf(tab); if (i >= 0 && i != pager.settledPage && !pager.isScrollInProgress) goTab(tab) }
    LaunchedEffect(pager.settledPage) { val r = routes[pager.settledPage]; if (r != tab) onTab(r) }
    val content: @Composable (Modifier) -> Unit = { m ->
        ir.konkur.planner.ui.components.TabsPager(pager, m.fillMaxSize(), natural, key = { routes[it] }) { page ->
            val t = routes[page]
            holder.SaveableStateProvider(t) {
                when (t) {
                    "today" -> { HomeScreen(vm, go); MethodWalkthrough(vm) }
                    "lessons" -> LessonsHub(vm, go)
                    "tests" -> TestsHub(vm, go)
                    else -> SettingsHub(vm, go)
                }
            }
        }
    }
    if (wide) {
        Row(Modifier.fillMaxSize()) {
            NavigationRail(Modifier.fillMaxHeight(), header = { AppLogo(44.dp, modifier = Modifier.padding(vertical = 12.dp)) }) {
                Spacer(Modifier.weight(1f))
                tabs.forEach { t ->
                    NavigationRailItem(selected = shownTab == t.route, onClick = { goTab(t.route) },
                        icon = { BadgedIcon(t, shownTab == t.route, if (t.route == "settings") unseen else 0) }, label = { Text(t.label) })
                }
                Spacer(Modifier.weight(1f))
            }
            content(Modifier.weight(1f))
        }
    } else {
        Scaffold(
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                NavigationBar(tonalElevation = 0.dp, containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    tabs.forEach { t ->
                        NavigationBarItem(selected = shownTab == t.route, onClick = { goTab(t.route) },
                            icon = { BadgedIcon(t, shownTab == t.route, if (t.route == "settings") unseen else 0) },
                            label = { ir.konkur.planner.ui.components.AutoText(WindowSizes.tabLabel(t.route, t.label, ws.compactLabels), singleLine = true) })
                    }
                }
            }
        ) { pad -> content(Modifier.padding(pad)) }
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

@Composable
private fun BadgedIcon(t: Tab, sel: Boolean, badge: Int) {
    val icon: @Composable () -> Unit = {
        androidx.compose.animation.Crossfade(sel, label = "ti") { s -> ir.konkur.planner.ui.components.MotionIcon(if (s) t.iconSel else t.icon, s, contentDescription = t.label) }
    }
    if (badge > 0) BadgedBox(badge = { Badge { Text(Fa.digits(badge.coerceAtMost(99))) } }) { icon() } else icon()
}
