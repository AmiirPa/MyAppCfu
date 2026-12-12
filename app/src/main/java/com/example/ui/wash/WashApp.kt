package com.example.ui.wash

import android.view.KeyEvent as AndroidKeyEvent
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.CalmTab
import com.example.ui.calm.LocalCalmPrefs
import com.example.ui.calm.Route
import com.example.ui.calm.RouteContent
import com.example.ui.calm.StartLevel
import com.example.ui.calm.StartLevelOnboarding
import com.example.ui.calm.ToolId
import com.example.ui.calm.faDigits
import com.example.ui.calm.hasAnyFromZero
import com.example.ui.calm.isImmersive
import com.example.ui.svgtext.Text
import com.example.util.StreakCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

/*
 * ریشهٔ «موج رنگ»
 * --------------
 * فقط دو جای اصلی: «امروز» (مستقیم درس بعدی، تمام‌صفحه به رنگ همان درس) و «درس‌ها».
 * بقیهٔ برنامه (برنامه‌ریز، حفظی‌ها، فلش‌کارت، آزمون‌ها، تمرین، مرور، پیشرفت، ابزارها، منابع، ذخیره‌ها،
 * پایه‌ها، کتابخانهٔ اختیاری، سنجش سطح، مشاوره، من و تنظیمات) از منوی کوچک «همه‌چیز اینجاست» باز می‌شود.
 * همهٔ صفحه‌های قدیمی همان RouteContent را اجرا می‌کنند؛ فقط داخل WashScope با رنگ و نقش درس/بخش خودشان.
 */

/** بازگشت برای صفحه‌هایی که پیش‌تر تب بودند و دکمهٔ بازگشت نداشتند (من، درس‌ها). */
val LocalWashBack = staticCompositionLocalOf<(() -> Unit)?> { null }

/** آیا «موج رنگ» تاریک است؟ (از تم پایه، پیش از هر WashScope) */
internal val LocalWashDark = staticCompositionLocalOf { false }

/** صفحه‌های ریشه. */
internal enum class WashPlace(val label: String) { TODAY("امروز"), LESSONS("درس‌ها") }

/**
 * تم یک درس/بخش: ColorScheme کامل Material از رنگ آن، نشانگر لمس/فوکوس «موج رنگ» و (اختیاری) پس‌زمینهٔ موجی با نقش.
 */
@Composable
fun WashScope(key: String, background: Boolean = true, content: @Composable () -> Unit) {
    val dark = LocalWashDark.current
    val wc = remember(key, dark) { WashPalette.colors(key, dark) }
    val scheme = remember(wc) { WashPalette.scheme(wc) }
    MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography, shapes = MaterialTheme.shapes) {
        val indication = remember(wc) {
            WashIndication(ring = if (wc.dark) Color.White else Color(0xFF111316), ringInner = if (wc.dark) Color(0xFF111316) else Color.White, press = wc.ink.copy(alpha = 0.10f))
        }
        val fonts = rememberWashFonts()
        val numberFont = fonts.fonts[WashFontArea.NUMBERS]
        CompositionLocalProvider(
            LocalWashColors provides wc,
            LocalIndication provides indication,
            LocalContentColor provides wc.ink,
            LocalWashNumberFont provides numberFont?.family()
        ) {
            ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                if (background) {
                    Box(Modifier.fillMaxSize().washBackground(wc)) { content() }
                } else content()
            }
        }
    }
}

/** کلید رنگ/تصویر هر مسیر. */
internal fun washKeyFor(route: Route, subjectOfLesson: (String) -> String?): String = when (route) {
    is Route.Subject -> route.subjectId
    is Route.Chapter -> route.subjectId
    is Route.Book -> route.subjectId
    is Route.SubjectTools -> route.subjectId
    is Route.Lesson -> subjectOfLesson(route.lessonId) ?: "today"
    is Route.LessonMemorize -> subjectOfLesson(route.lessonId) ?: "memorize"
    is Route.Memorize -> route.subjectId ?: "memorize"
    is Route.MemoBook -> route.subjectId ?: "memorize"
    is Route.Flashcards -> route.subjectId ?: "flashcards"
    is Route.Quiz -> route.subjectId ?: "exams"
    is Route.PickSubject -> if (route.forQuiz) "exams" else "flashcards"
    is Route.Review -> "review"
    is Route.Saved -> "saved"
    is Route.Practice -> "practice"
    is Route.Resources -> "library"
    is Route.Foundations -> "onboard_start"
    is Route.OptionalLibrary -> "library"
    is Route.WashTools -> "tools"
    is Route.WashMe -> "profile"
    is Route.Tool -> when (route.tool) {
        ToolId.PLANNER, ToolId.DAILY_PLAN -> "planner"
        ToolId.ROADMAP, ToolId.STAGED_PATH -> "onboard_summit"
        ToolId.PATH_100 -> "onboard_start"
        ToolId.EXAM_ARCHIVE -> "exams"
        ToolId.DIAGNOSTIC -> "onboard_check"
        ToolId.PROGRESS_REPORT -> "progress"
        ToolId.ADVANCED_SETTINGS -> "settings"
        ToolId.COUNSELING -> "psychology"
        ToolId.HISTORY_VAULT -> "history"
        ToolId.LEXICON, ToolId.JARGON -> "english"
        ToolId.LABS -> "science"
        ToolId.LIBRARY, ToolId.ALL_LESSONS -> "library"
    }
}

private data class WashScreen(val route: Route?, val depth: Int) { val key: String get() = route?.key ?: "root" }

@Composable
fun WashAppRoot(viewModel: KonkoorViewModel, currentUserId: String?, userDisplayName: String?) {
    val baseDark = MaterialTheme.colorScheme.background.luminanceIsDark()
    val keypad = keypadModeActive()
    WashPalette.highContrast = keypad
    CompositionLocalProvider(LocalWashDark provides baseDark) {
        // تغییر «حالت هانوفر» کل درخت را با پالت/چیدمان تازه از نو می‌سازد (وضعیت ناوبری ذخیره‌شدنی می‌ماند).
        androidx.compose.runtime.key(keypad) {
            WashAppRootBody(viewModel, currentUserId, userDisplayName, keypad)
        }
    }
}

@Composable
private fun WashAppRootBody(viewModel: KonkoorViewModel, currentUserId: String?, userDisplayName: String?, keypad: Boolean) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val nav = rememberSaveable(saver = CalmNavigator.Saver) { CalmNavigator() }
    var placeName by rememberSaveable { mutableStateOf(WashPlace.TODAY.name) }
    val place = runCatching { WashPlace.valueOf(placeName) }.getOrDefault(WashPlace.TODAY)
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    var todayKey by remember { mutableStateOf("today") }
    var scrollTodayTo by remember { mutableStateOf<String?>(null) }
    val holder = rememberSaveableStateHolder()
    val motion = washMotionLevel()

    val goPlace: (WashPlace) -> Unit = { p -> nav.clear(); placeName = p.name; menuOpen = false }
    nav.onTabSelect = { t ->
        when (t) {
            CalmTab.TODAY -> goPlace(WashPlace.TODAY)
            CalmTab.SUBJECTS -> goPlace(WashPlace.LESSONS)
            CalmTab.TOOLS -> { menuOpen = false; nav.push(Route.WashTools) }
            CalmTab.ME -> { menuOpen = false; nav.push(Route.WashMe) }
        }
    }

    LaunchedEffect(uiState.activeLessonId) {
        val id = uiState.activeLessonId
        if (id != null) {
            nav.openLesson(id)
            viewModel.openLesson(null)
        }
    }
    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            viewModel.clearStatusMessage()
            snackbar.showSnackbar(msg)
        }
    }

    var backProgress by remember { mutableFloatStateOf(0f) }
    PredictiveBackHandler(enabled = menuOpen || nav.stack.isNotEmpty() || place != WashPlace.TODAY) { progress: Flow<BackEventCompat> ->
        try {
            progress.collect { e -> backProgress = e.progress.coerceIn(0f, 1f) }
            backProgress = 0f
            when {
                menuOpen -> menuOpen = false
                nav.pop() -> Unit
                else -> placeName = WashPlace.TODAY.name
            }
        } catch (e: CancellationException) {
            backProgress = 0f
            throw e
        }
    }

    val lessonById = remember(uiState.allLessons) {
        if (FlashcardAndQuizBank.isGlobalCatalog(uiState.allLessons)) FlashcardAndQuizBank.lessonsById
        else uiState.allLessons.associateBy { it.id }
    }
    val subjectOfLesson: (String) -> String? = { id -> lessonById[id]?.normalizedSubjectId() }
    val top = nav.stack.lastOrNull()
    val screen = WashScreen(top, nav.stack.size)
    val rootKey = if (place == WashPlace.TODAY) todayKey else "lessons"
    val streak = remember(uiState.completedStudyDays) { StreakCalculator.currentStreak(uiState.completedStudyDays) }

    val menuFocus = remember { FocusRequester() }
    val view = androidx.compose.ui.platform.LocalView.current
    val imm = remember(view) { view.context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager }
    Box(
        Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { ev ->
                if (ev.type != KeyEventType.KeyUp) return@onPreviewKeyEvent false
                val code = ev.key.nativeKeyCode
                // کلید «منو»ی گوشی‌های دکمه‌ای و کلید نرم چپ: باز/بسته کردن منوی کوچک.
                if (code == AndroidKeyEvent.KEYCODE_MENU || code == AndroidKeyEvent.KEYCODE_SOFT_LEFT) {
                    menuOpen = !menuOpen
                    return@onPreviewKeyEvent true
                }
                // میان‌برهای عددی «حالت هانوفر» — نه وقتی یک فیلد متنی در حال تایپ است و نه داخل درس
                // (آنجا ۲/۴/۵/۶/۸ برای ورق زدن و پیمایش‌اند).
                if (!keypad) return@onPreviewKeyEvent false
                val typing = runCatching { imm?.isAcceptingText == true }.getOrDefault(false)
                if (typing) return@onPreviewKeyEvent false
                val inReader = nav.stack.lastOrNull() is Route.Lesson
                when (code) {
                    AndroidKeyEvent.KEYCODE_0 -> { menuOpen = !menuOpen; true }
                    AndroidKeyEvent.KEYCODE_1 -> if (inReader) false else { goPlace(WashPlace.TODAY); true }
                    AndroidKeyEvent.KEYCODE_2 -> if (inReader) false else { goPlace(WashPlace.LESSONS); true }
                    AndroidKeyEvent.KEYCODE_3 -> if (inReader) false else { menuOpen = false; nav.push(Route.Tool(ToolId.PLANNER)); true }
                    AndroidKeyEvent.KEYCODE_4 -> if (inReader) false else { menuOpen = false; nav.push(Route.PickSubject(forQuiz = false)); true }
                    AndroidKeyEvent.KEYCODE_5 -> if (inReader) false else { menuOpen = false; nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)); true }
                    else -> false
                }
            }
    ) {
        AnimatedContent(
            targetState = screen,
            contentKey = { it.key },
            transitionSpec = {
                if (motion == WashMotionLevel.OFF) {
                    (EnterTransition.None togetherWith ExitTransition.None).using(null)
                } else if (motion == WashMotionLevel.SIMPLE) {
                    (fadeIn(tween(140)) togetherWith fadeOut(tween(90))).using(null)
                } else {
                    val forward = targetState.depth > initialState.depth
                    val immersive = targetState.route.isImmersive()
                    when {
                        forward && immersive -> (slideInVertically(tween(260)) { it / 14 } + fadeIn(tween(220))) togetherWith fadeOut(tween(120))
                        forward -> (slideInHorizontally(tween(260)) { -it / 10 } + fadeIn(tween(220))) togetherWith fadeOut(tween(120))
                        targetState.depth < initialState.depth && initialState.route.isImmersive() ->
                            fadeIn(tween(200)) togetherWith (slideOutVertically(tween(160)) { it / 14 } + fadeOut(tween(140)))
                        targetState.depth < initialState.depth -> (slideInHorizontally(tween(260)) { it / 10 } + fadeIn(tween(220))) togetherWith fadeOut(tween(120))
                        else -> fadeIn(tween(220)) togetherWith fadeOut(tween(140))
                    }.using(null)
                }
            },
            label = "washNav",
            modifier = Modifier.fillMaxSize().graphicsLayer {
                val p = if (motion == WashMotionLevel.FULL) backProgress else 0f
                if (p > 0f) { val s = 1f - p * 0.06f; scaleX = s; scaleY = s }
            }
        ) { s ->
            val route = s.route
            if (route == null) {
                holder.SaveableStateProvider("root") {
                    WashScope(rootKey, background = false) {
                        WashRootPages(
                            place = place,
                            viewModel = viewModel,
                            uiState = uiState,
                            nav = nav,
                            streak = streak,
                            scrollTo = scrollTodayTo,
                            onScrolled = { scrollTodayTo = null },
                            onTodayKey = { k -> if (k != todayKey) todayKey = k },
                            onPlace = { p -> placeName = p.name },
                            onMenu = { menuOpen = true }
                        )
                    }
                }
            } else {
                holder.SaveableStateProvider(route.key + "#" + s.depth) {
                    val key = remember(route, lessonById) { washKeyFor(route, subjectOfLesson) }
                    WashScope(key, background = route !is Route.Lesson) {
                        CompositionLocalProvider(LocalWashBack provides { nav.pop(); Unit }) {
                            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                                RouteContent(
                                    route = route,
                                    viewModel = viewModel,
                                    uiState = uiState,
                                    nav = nav,
                                    currentUserId = currentUserId,
                                    userDisplayName = userDisplayName,
                                    onSelectTab = { t -> nav.selectTab(t) },
                                    onMessage = { viewModel.showMessage(it) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── منوی کوچک «همه‌چیز اینجاست» ──
        AnimatedVisibility(
            visible = menuOpen,
            enter = if (motion == WashMotionLevel.OFF) EnterTransition.None else fadeIn(tween(120)) + slideInVertically(tween(if (motion == WashMotionLevel.FULL) 240 else 120)) { it / 3 },
            exit = if (motion == WashMotionLevel.OFF) ExitTransition.None else fadeOut(tween(100)) + slideOutVertically(tween(140)) { it / 3 }
        ) {
            WashScope("menu", background = false) {
                WashMenuSheet(
                    asList = keypad,
                    reviewCount = viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle().value.size,
                    focusRequester = menuFocus,
                    onDismiss = { menuOpen = false },
                    onOpen = { r -> menuOpen = false; nav.push(r) },
                    onWeek = { menuOpen = false; goPlace(WashPlace.TODAY); scrollTodayTo = "week" },
                    onPlace = { p -> goPlace(p) }
                )
            }
        }
        LaunchedEffect(menuOpen) { if (menuOpen) runCatching { menuFocus.requestFocus() } }

        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 76.dp))

        // ── اولین اجرا: «از کجا شروع کنیم؟» ──
        val calmPrefs = LocalCalmPrefs.current
        if (calmPrefs.startLevel == null && uiState.completedLessonsCount == 0 && uiState.allLessons.isNotEmpty()) {
            val hasZero = remember(uiState.allLessons) { hasAnyFromZero(uiState.allLessons) }
            StartLevelOnboarding(
                hasFromZeroLessons = hasZero,
                onChoose = { calmPrefs.updateStartLevel(it) },
                onLevelCheck = {
                    calmPrefs.updateStartLevel(StartLevel.FROM_ZERO)
                    nav.push(Route.Tool(ToolId.DIAGNOSTIC))
                }
            )
        }

        // ── اولین اجرا روی گوشی دکمه‌ای: پیشنهاد «حالت هانوفر» ──
        val ctx = androidx.compose.ui.platform.LocalContext.current
        val config = androidx.compose.ui.platform.LocalConfiguration.current
        val kMode = rememberKeypadMode()
        if (!KeypadModeState.offered && kMode == KeypadMode.AUTO && (hasHardwareKeypad(config) || config.screenWidthDp < 360) && calmPrefs.startLevel != null) {
            KeypadOfferDialog(
                onEnable = { KeypadModeState.update(ctx, KeypadMode.ON) },
                onKeepAuto = { KeypadModeState.markOffered(ctx) }
            )
        }
    }
}

@Composable
private fun KeypadOfferDialog(onEnable: () -> Unit, onKeepAuto: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onKeepAuto) {
        WashScope("menu", background = false) {
            val c = MaterialTheme.colorScheme
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(WashShapes.l)
                    .background(c.surface)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
                    .testTag("keypad_offer"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("گوشی دکمه‌ای؟", style = MaterialTheme.typography.headlineSmall, color = c.onSurface)
                Text(
                    "«حالت هانوفر» صفحه‌ها را برای صفحهٔ کوچک و کلیدهای گوشی می‌چیند: حروف درشت، رنگ پرکنتراست، منوی فهرستی و میان‌برهای عددی (۱ امروز، ۲ درس‌ها، ۳ برنامه‌ریز، ۴ فلش‌کارت، ۵ آزمون‌ها، ۰ منو).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurface
                )
                WashButton("روشن کن", onClick = onEnable, modifier = Modifier.fillMaxWidth().testTag("keypad_offer_on"))
                WashGhostButton("خودکار بماند", onClick = onKeepAuto, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

/** امروز / درس‌ها + نوار بالا (منو و عدد پیوستگی) + نوار پایین دوگزینه‌ای. */
@Composable
private fun WashRootPages(
    place: WashPlace,
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    streak: Int,
    scrollTo: String?,
    onScrolled: () -> Unit,
    onTodayKey: (String) -> Unit,
    onPlace: (WashPlace) -> Unit,
    onMenu: () -> Unit
) {
    val motion = washMotionLevel()
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            AnimatedContent(
                targetState = place,
                transitionSpec = {
                    if (motion == WashMotionLevel.OFF) (EnterTransition.None togetherWith ExitTransition.None).using(null)
                    else (fadeIn(tween(200)) togetherWith fadeOut(tween(120))).using(null)
                },
                label = "washPlace"
            ) { p ->
                when (p) {
                    WashPlace.TODAY -> WashTodayScreen(viewModel, uiState, nav, streak, scrollTo, onScrolled, onTodayKey, onMenu)
                    WashPlace.LESSONS -> WashScope("lessons") {
                        Column(Modifier.fillMaxSize().statusBarsPadding()) {
                            WashTopBar(streak = streak, onMenu = onMenu)
                            Box(Modifier.weight(1f)) { WashLessonsScreen(uiState, nav) }
                        }
                    }
                }
            }
        }
        WashBottomBar(place = place, onPlace = onPlace)
    }
}

/** نوار بالای صفحه‌های ریشه: عدد پیوستگی با شعله (شمارش بالا رونده) و دکمهٔ منو. */
@Composable
internal fun WashTopBar(streak: Int, onMenu: () -> Unit, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WashStreakBadge(streak)
        Spacer(Modifier.weight(1f))
        WashIconButton(Icons.Filled.MoreVert, "منو: همهٔ بخش‌ها", onClick = onMenu, tint = c.onBackground)
    }
}

/** نوار پایین: فقط دو جای اصلی، درشت و با حلقهٔ فوکوس. */
@Composable
private fun WashBottomBar(place: WashPlace, onPlace: (WashPlace) -> Unit) {
    val dark = LocalWashDark.current
    val paper = if (dark) Color(0xFF16181B) else Color(0xFFFFFDF8)
    val ink = if (dark) Color(0xFFF5F3EE) else Color(0xFF14161A)
    val sel = if (dark) Color(0xFF2A2E33) else Color(0xFF14161A)
    val onSel = if (dark) Color.White else Color(0xFFFFFDF8)
    Row(
        Modifier
            .fillMaxWidth()
            .background(paper)
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("wash_bottom_bar"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WashPlace.entries.forEach { p ->
            val selected = p == place
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(WashShapes.pill)
                    .background(if (selected) sel else Color.Transparent)
                    .border(2.dp, sel, WashShapes.pill)
                    .clickable(role = Role.Tab) { onPlace(p) }
                    .semantics { this.selected = selected }
                    .testTag("wash_place_${p.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    p.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (selected) onSel else ink,
                    maxLines = 1
                )
            }
        }
    }
}

/** مدخل‌های منوی کوچک: هر ورودی قدیمی برنامه یک کاشی تصویردار دارد. */
private class MenuEntry(val title: String, val art: String, val tag: String, val route: Route?)

@Composable
private fun WashMenuSheet(
    asList: Boolean,
    reviewCount: Int,
    focusRequester: FocusRequester,
    onDismiss: () -> Unit,
    onOpen: (Route) -> Unit,
    onWeek: () -> Unit,
    onPlace: (WashPlace) -> Unit
) {
    val c = MaterialTheme.colorScheme
    val main = listOf(
        MenuEntry("برنامه‌ریزی", "planner", "menu_planner", Route.Tool(ToolId.PLANNER)),
        MenuEntry("حفظ‌کردنی‌ها", "memorize", "menu_memorize", Route.Memorize(null)),
        MenuEntry("آزمون‌ها", "exams", "menu_exams", Route.Tool(ToolId.EXAM_ARCHIVE)),
        MenuEntry("پیشرفت", "progress", "menu_progress", Route.Tool(ToolId.PROGRESS_REPORT)),
        MenuEntry("برنامهٔ امروز", "daily", "menu_daily", Route.Tool(ToolId.DAILY_PLAN)),
        MenuEntry("هفتهٔ من", "streak", "menu_week", null)
    )
    val more = listOf(
        MenuEntry("تمرین و تست", "practice", "menu_practice", Route.Practice),
        MenuEntry("فلش‌کارت", "flashcards", "menu_flash", Route.PickSubject(forQuiz = false)),
        MenuEntry("مرور", "review", "menu_review", Route.Review),
        MenuEntry("نقشهٔ راه ۱۴۰۶", "onboard_summit", "menu_roadmap", Route.Tool(ToolId.ROADMAP)),
        MenuEntry("مسیر ۱ تا ۱۰۰", "onboard_start", "menu_path", Route.Tool(ToolId.PATH_100)),
        MenuEntry("ابزارها", "tools", "menu_tools", Route.WashTools),
        MenuEntry("منابع درسی", "library", "menu_resources", Route.Resources),
        MenuEntry("ذخیره‌ها", "saved", "menu_saved", Route.Saved),
        MenuEntry("پایه‌های لازم", "social_studies", "menu_foundations", Route.Foundations),
        MenuEntry("کتابخانهٔ اختیاری", "library", "menu_optlib", Route.OptionalLibrary(null)),
        MenuEntry("سنجش سطح", "onboard_check", "menu_diagnostic", Route.Tool(ToolId.DIAGNOSTIC)),
        MenuEntry("مشاوره", "psychology", "menu_counseling", Route.Tool(ToolId.COUNSELING)),
        MenuEntry("من", "profile", "menu_me", Route.WashMe),
        MenuEntry("تنظیمات", "settings", "menu_settings", Route.Tool(ToolId.ADVANCED_SETTINGS))
    )
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(indication = null, interactionSource = null) { onDismiss() }
            .semantics { contentDescription = "بستن منو" },
        contentAlignment = Alignment.BottomCenter
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().widthIn(max = 640.dp)) {
            val cols = when {
                maxWidth < 300.dp -> 2
                maxWidth < 560.dp -> 3
                else -> 4
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(c.surface)
                    .clickable(indication = null, interactionSource = null) { }
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("wash_menu_sheet")
            ) {
                Box(Modifier.align(Alignment.CenterHorizontally).width(44.dp).height(5.dp).clip(WashShapes.pill).background(c.outline))
                Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("همه‌چیز اینجاست", style = MaterialTheme.typography.headlineSmall, color = c.onSurface, modifier = Modifier.weight(1f))
                    WashIconButton(Icons.Outlined.Close, "بستن منو", onClick = onDismiss, modifier = Modifier.focusRequester(focusRequester))
                }
                Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WashChip("امروز", selected = false, onClick = { onPlace(WashPlace.TODAY) }, modifier = Modifier.weight(1f))
                    WashChip("درس‌ها", selected = false, onClick = { onPlace(WashPlace.LESSONS) }, modifier = Modifier.weight(1f))
                }
                if (asList) MenuList(main, reviewCount, onOpen, onWeek) else MenuGrid(main, cols, reviewCount, onOpen, onWeek)
                Text(
                    "بیشتر",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.onSurface,
                    modifier = Modifier.padding(top = 14.dp, bottom = 8.dp)
                )
                if (asList) MenuList(more, reviewCount, onOpen, onWeek) else MenuGrid(more, cols, reviewCount, onOpen, onWeek)
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

/**
 * منوی فهرستی «حالت هانوفر» (han3): یک ستون ردیف درشت با تصویر کوچک؛ ردیف فوکوس‌شده پرِ رنگ و حلقه‌دار است.
 * با بالا/پایین D-pad حرکت و با OK باز می‌شود.
 */
@Composable
private fun MenuList(entries: List<MenuEntry>, reviewCount: Int, onOpen: (Route) -> Unit, onWeek: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val wc = LocalWashColors.current
    val keyInput = androidx.compose.ui.platform.LocalInputModeManager.current.inputMode == androidx.compose.ui.input.InputMode.Keyboard
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        entries.forEach { e ->
            var focused by remember { mutableStateOf(false) }
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(WashShapes.m)
                    .background(if (focused && keyInput) c.primaryContainer else Color.Transparent)
                    .onFocusChanged { focused = it.isFocused }
                    .clickable(role = Role.Button) { val r = e.route; if (r == null) onWeek() else onOpen(r) }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag(e.tag),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tc = remember(e.art) { WashPalette.colors(e.art, wc?.dark ?: false) }
                WashIllustration(e.art, tc, Modifier.size(40.dp), idle = false)
                Spacer(Modifier.width(10.dp))
                Text(e.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = c.onSurface, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (e.tag == "menu_review" && reviewCount > 0) {
                    Text(faDigits(reviewCount), style = MaterialTheme.typography.labelLarge, color = c.onPrimary, modifier = Modifier.clip(WashShapes.pill).background(c.primary).padding(horizontal = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun MenuGrid(entries: List<MenuEntry>, cols: Int, reviewCount: Int, onOpen: (Route) -> Unit, onWeek: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        entries.chunked(cols).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { e ->
                    WashArtTile(
                        title = e.title,
                        artKey = e.art,
                        badge = if (e.tag == "menu_review" && reviewCount > 0) faDigits(reviewCount) else null,
                        onClick = { val r = e.route; if (r == null) onWeek() else onOpen(r) },
                        modifier = Modifier.weight(1f).testTag(e.tag)
                    )
                }
                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** «من» به‌صورت صفحه (در «موج رنگ» از منو): همان صفحهٔ پروفایل، با دکمهٔ بازگشت در سربرگ. */
@Composable
fun WashMeScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator, currentUserId: String?) {
    com.example.ui.calm.ProfileScreen(viewModel, uiState, nav, currentUserId)
}

