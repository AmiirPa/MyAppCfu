package com.example.ui.calm

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.size
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.example.ui.calm.reading.ArabicAwareText as Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.LocalAppThemeController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow

/**
 * چهار تب اصلی (declutter): امروز / درس‌ها / تمرین / من.
 * - «امروز» دو بخش دارد: «امروز من» (خلاصه) و «برنامه» (برنامه‌ریز کنکور؛ همان تب قبلی «برنامه‌ی امروز»).
 * - تب «ابزارها» پخش شد: تمرین و حفظی‌ها → «تمرین»؛ نقشهٔ راه و مسیرها → امروز › «مسیر و نقشهٔ راه»؛
 *   منابع → درس‌ها › «کتابخانه»؛ مشاوره → من › «راهنما». هیچ ابزاری حذف نشده، فقط درش جابه‌جا شده.
 */
enum class CalmTab(val label: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    TODAY("امروز", Icons.Outlined.WbSunny, Icons.Filled.WbSunny),
    SUBJECTS("درس‌ها", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Filled.MenuBook),
    PRACTICE("تمرین", Icons.Outlined.EditNote, Icons.Filled.EditNote),
    ME("من", Icons.Outlined.Person, Icons.Filled.Person)
}

/**
 * false while the tab pager keeps a page composed beside the one on screen; the Konkur planner (امروز › «برنامه»)
 * holds its dialogs until its page is really shown.
 */
val LocalTabPageVisible = androidx.compose.runtime.compositionLocalOf { true }
val LocalScreenWidthDp = androidx.compose.runtime.compositionLocalOf<Int?> { null }

/** بخش‌های تب «امروز». */
object TodaySegment {
    const val MINE = 0
    const val PLAN = 1
}

/** کار کلیدهای «حالت هانوفر» بیرون از درس. */
internal sealed interface RootKeyAction {
    data class Tab(val tab: CalmTab) : RootKeyAction
    /** امروز › برنامه */
    data object PlanSegment : RootKeyAction
    /** صفحه‌ای زیر یکی از تب‌ها (حفظی‌ها، نشان‌شده‌ها، تنظیمات) */
    data class Open(val tab: CalmTab, val route: Route) : RootKeyAction
    /** جلسهٔ مطالعهٔ الان در برنامه‌ریز (صفحهٔ تمرکز: «شروع» / «پایان و ثبت») */
    data object StudySession : RootKeyAction
    /** فوکوس روی نوار پایین */
    data object FocusNavBar : RootKeyAction
    /** کلید مصرف شد ولی کاری نیست (مثلاً * روی تب اول) */
    data object Consumed : RootKeyAction
}

/**
 * نگاشت کلیدهای عددی: ۱ امروز، ۲ درس‌ها، ۳ تمرین، ۴ من، ۵ امروز › برنامه، ۶ حفظ‌کردنی‌ها، ۷ نشان‌شده‌ها، ۸ تنظیمات،
 * ۹ جلسهٔ مطالعهٔ الان (شروع / پایان)، ۰/منو نوار پایین، * و # تب قبلی/بعدی. ← → به فوکوس (D-pad) می‌رسند.
 */
internal fun rootKeyAction(k: com.example.ui.keypad.KeypadKey, selected: CalmTab): RootKeyAction? {
    val tabs = CalmTab.entries
    return when (k) {
        com.example.ui.keypad.KeypadKey.D1 -> RootKeyAction.Tab(CalmTab.TODAY)
        com.example.ui.keypad.KeypadKey.D2 -> RootKeyAction.Tab(CalmTab.SUBJECTS)
        com.example.ui.keypad.KeypadKey.D3 -> RootKeyAction.Tab(CalmTab.PRACTICE)
        com.example.ui.keypad.KeypadKey.D4 -> RootKeyAction.Tab(CalmTab.ME)
        com.example.ui.keypad.KeypadKey.D5 -> RootKeyAction.PlanSegment
        com.example.ui.keypad.KeypadKey.D6 -> RootKeyAction.Open(CalmTab.PRACTICE, Route.Memorize(null))
        com.example.ui.keypad.KeypadKey.D7 -> RootKeyAction.Open(CalmTab.ME, Route.Saved)
        com.example.ui.keypad.KeypadKey.D8 -> RootKeyAction.Open(CalmTab.ME, Route.Tool(ToolId.ADVANCED_SETTINGS))
        com.example.ui.keypad.KeypadKey.D9 -> RootKeyAction.StudySession
        com.example.ui.keypad.KeypadKey.D0, com.example.ui.keypad.KeypadKey.MENU -> RootKeyAction.FocusNavBar
        com.example.ui.keypad.KeypadKey.STAR -> tabs.getOrNull(selected.ordinal - 1)?.let { RootKeyAction.Tab(it) } ?: RootKeyAction.Consumed
        com.example.ui.keypad.KeypadKey.POUND -> tabs.getOrNull(selected.ordinal + 1)?.let { RootKeyAction.Tab(it) } ?: RootKeyAction.Consumed
        else -> null
    }
}

/** ابزارهایی که از صفحهٔ اصلی بیرون آمده‌اند و فقط از «ابزارها» در دسترس‌اند. */
enum class ToolId {
    PLANNER, DAILY_PLAN, ROADMAP, PATH_100, LABS, LEXICON, LIBRARY, COUNSELING,
    ALL_LESSONS, HISTORY_VAULT, PROGRESS_REPORT, DIAGNOSTIC, EXAM_ARCHIVE, ADVANCED_SETTINGS, JARGON,
    /** مسیر مرحله‌ای کنکور ۱۴۰۶ (ایستگاه‌ها) برای ۵ درس کلیدی. */
    STAGED_PATH
}

sealed interface Route {
    val key: String

    data class Subject(val subjectId: String) : Route { override val key get() = "subject/$subjectId" }
    data class Chapter(val subjectId: String, val chapterKey: String) : Route { override val key get() = "chapter/$subjectId/$chapterKey" }
    /** کتاب/پایهٔ یک درس (سطح میانی سلسله‌مراتب). */
    data class Book(val subjectId: String, val bookKey: String) : Route { override val key get() = "book/$subjectId/$bookKey" }
    data class Lesson(val lessonId: String) : Route { override val key get() = "lesson/$lessonId" }
    data object Review : Route { override val key get() = "review" }
    data class Flashcards(val subjectId: String?) : Route { override val key get() = "flash/$subjectId" }
    data class Quiz(val subjectId: String?) : Route { override val key get() = "quiz/$subjectId" }
    data class PickSubject(val forQuiz: Boolean) : Route { override val key get() = "pick/$forQuiz" }
    data object Saved : Route { override val key get() = "saved" }
    data class Tool(val tool: ToolId, val arg: String? = null) : Route { override val key get() = "tool/$tool/$arg" }
    /** صفحهٔ کامل تمرین و آزمون (قبلاً تب «تمرین»؛ حالا زیر «ابزارها»). */
    data object Practice : Route { override val key get() = "practice" }
    /** منابع و ابزارهای درسی (کتاب‌ها، آزمایشگاه‌ها، واژگان، تاریخ…) زیر «دروس». */
    data object Resources : Route { override val key get() = "resources" }
    /** ابزارها و منابع اختصاصی یک درس. */
    data class SubjectTools(val subjectId: String) : Route { override val key get() = "subjtools/$subjectId" }
    /** قسمت‌های حفظی: null = فهرست همهٔ دروس، در غیر این صورت یک درس. */
    data class Memorize(val subjectId: String?) : Route { override val key get() = "memo/$subjectId" }
    /** قسمت‌های حفظی یک درسِ مشخص (پیش از مطالعه). */
    data class LessonMemorize(val lessonId: String) : Route { override val key get() = "lmemo/$lessonId" }
    /** دفترچهٔ حفظی کتاب‌محور (null = همهٔ دروس). */
    data class MemoBook(val subjectId: String?) : Route { override val key get() = "memobook/$subjectId" }
    /** «پایه‌های لازم»: درس‌های دهمِ پیش‌نیاز یازدهم و دوازدهم (فقط از تب دروس). */
    data object Foundations : Route { override val key get() = "foundations" }
    /** «کتابخانهٔ اختیاری»: null = فهرست بخش‌ها، در غیر این صورت یک بخش (درس‌های غیرضروری برای کنکور/نهایی). */
    data class OptionalLibrary(val sectionId: String?) : Route { override val key get() = "optlib/$sectionId" }
    /** پیشرفت درس‌ها (فهرست پیشرفت هر درس کنکور + نکته‌های مطالعه)؛ قبلاً کارت‌های پایین «امروز». */
    data object Progress : Route { override val key get() = "progress" }
    /** «مسیر و نقشهٔ راه»: نقشهٔ راه ۱۴۰۶، مسیر ۱ تا ۱۰۰، مسیر مرحله‌ای (قبلاً در تب «ابزارها»). */
    data object Paths : Route { override val key get() = "paths" }
    /** آکادمی صفرِ مطلق برای ۵ درس پایه (ریاضی، علوم و فنون، عروض و قافیه، عربی، زبان انگلیسی). */
    data class ZeroAcademy(val initialTrackId: String? = null) : Route {
        override val key get() = "zeroacademy/$initialTrackId"
    }
    /** استودیوی مایند مپ و کدینگ معنادار (دسترسی مستقیم از صفحهٔ امروز و دروس). */
    data object MindMapStudio : Route { override val key get() = "mindmapstudio" }
    /** راهنمای کامل از زیر صفر: توضیح سادهٔ ۴ تب، ۳ مرحلهٔ شروع از صفر و فرق همهٔ بخش‌ها. */
    data object AppGuide : Route { override val key get() = "appguide" }
    /** راهنمای «چی حفظی است؟ چی فهمیدنی؟» از منفی صفر برای همهٔ دروس. */
    data object StudyMethodMatrix : Route { override val key get() = "studymethodmatrix" }

    companion object {
        private const val SEP = "\u001F"
        private const val NULL_TOKEN = "\u0000"

        /**
         * Encodes any [Route] into a lossless string so the entire backstack survives
         * Android 16 / 17 configuration changes (rotation, foldable posture changes,
         * split-screen, and desktop window resizing).
         */
        fun encode(route: Route): String = when (route) {
            is Subject -> listOf("subject", route.subjectId).joinToString(SEP)
            is Chapter -> listOf("chapter", route.subjectId, route.chapterKey).joinToString(SEP)
            is Book -> listOf("book", route.subjectId, route.bookKey).joinToString(SEP)
            is Lesson -> listOf("lesson", route.lessonId).joinToString(SEP)
            Review -> "review"
            Foundations -> "foundations"
            is OptionalLibrary -> listOf("optlib", route.sectionId ?: NULL_TOKEN).joinToString(SEP)
            is Flashcards -> listOf("flash", route.subjectId ?: NULL_TOKEN).joinToString(SEP)
            is Quiz -> listOf("quiz", route.subjectId ?: NULL_TOKEN).joinToString(SEP)
            is PickSubject -> listOf("pick", route.forQuiz.toString()).joinToString(SEP)
            Saved -> "saved"
            is Tool -> listOf("tool", route.tool.name, route.arg ?: NULL_TOKEN).joinToString(SEP)
            Practice -> "practice"
            Resources -> "resources"
            is SubjectTools -> listOf("subjtools", route.subjectId).joinToString(SEP)
            is Memorize -> listOf("memo", route.subjectId ?: NULL_TOKEN).joinToString(SEP)
            is LessonMemorize -> listOf("lmemo", route.lessonId).joinToString(SEP)
            is MemoBook -> listOf("memobook", route.subjectId ?: NULL_TOKEN).joinToString(SEP)
            Progress -> "progress"
            Paths -> "paths"
            is ZeroAcademy -> listOf("zeroacademy", route.initialTrackId ?: NULL_TOKEN).joinToString(SEP)
            MindMapStudio -> "mindmapstudio"
            AppGuide -> "appguide"
            StudyMethodMatrix -> "studymethodmatrix"
        }

        fun decode(raw: String): Route? {
            val parts = raw.split(SEP)
            return when (parts.firstOrNull()) {
                "subject" -> parts.getOrNull(1)?.let { Subject(it) }
                "chapter" -> {
                    val sub = parts.getOrNull(1) ?: return null
                    val ch = parts.getOrNull(2) ?: return null
                    Chapter(sub, ch)
                }
                "book" -> {
                    val sub = parts.getOrNull(1) ?: return null
                    val bk = parts.getOrNull(2) ?: return null
                    Book(sub, bk)
                }
                "lesson" -> parts.getOrNull(1)?.let { Lesson(it) }
                "review" -> Review
                "foundations" -> Foundations
                "optlib" -> OptionalLibrary(parts.getOrNull(1)?.takeUnless { it == NULL_TOKEN })
                "flash" -> Flashcards(parts.getOrNull(1)?.takeUnless { it == NULL_TOKEN })
                "quiz" -> Quiz(parts.getOrNull(1)?.takeUnless { it == NULL_TOKEN })
                "pick" -> PickSubject(parts.getOrNull(1)?.toBooleanStrictOrNull() ?: true)
                "saved" -> Saved
                "tool" -> {
                    val toolId = parts.getOrNull(1)?.let { name -> runCatching { ToolId.valueOf(name) }.getOrNull() }
                        ?: return null
                    val arg = parts.getOrNull(2)?.takeUnless { it == NULL_TOKEN }
                    Tool(toolId, arg)
                }
                "practice" -> Practice
                "resources" -> Resources
                "subjtools" -> parts.getOrNull(1)?.let { SubjectTools(it) }
                "memo" -> Memorize(parts.getOrNull(1)?.takeUnless { it == NULL_TOKEN })
                "lmemo" -> parts.getOrNull(1)?.let { LessonMemorize(it) }
                "memobook" -> MemoBook(parts.getOrNull(1)?.takeUnless { it == NULL_TOKEN })
                "progress" -> Progress
                "paths" -> Paths
                "zeroacademy" -> ZeroAcademy(parts.getOrNull(1)?.takeUnless { it == NULL_TOKEN })
                "mindmapstudio" -> MindMapStudio
                "appguide" -> AppGuide
                "studymethodmatrix" -> StudyMethodMatrix
                else -> null
            }
        }
    }
}

/** ناوبری پشته‌ای با ذخیرهٔ خودکار در برابر چرخش و تغییر اندازهٔ پنجره در اندروید ۱۶ و ۱۷. */
class CalmNavigator(initialRoutes: List<Route> = emptyList()) {
    val stack = mutableStateListOf<Route>().apply { addAll(initialRoutes) }
    var onTabSelect: ((CalmTab) -> Unit)? = null
    /** امروز › «برنامه» (جای تب قبلی «برنامه‌ی امروز»). */
    var onPlanSelect: (() -> Unit)? = null
    fun push(route: Route) {
        if (stack.lastOrNull()?.key == route.key) return
        stack.add(route)
    }
    fun replaceTop(route: Route) {
        if (stack.isEmpty()) stack.add(route) else stack[stack.lastIndex] = route
    }
    fun pop(): Boolean {
        if (stack.isEmpty()) return false
        stack.removeAt(stack.lastIndex)
        return true
    }
    fun clear() = stack.clear()
    fun selectTab(tab: CalmTab) {
        val handler = onTabSelect
        if (handler != null) handler(tab) else clear()
    }
    /** بخش «برنامه» تب «امروز» را باز می‌کند (برنامه‌ریز کنکور؛ زیر اندروید ۸ برنامهٔ قبلی). */
    fun openPlan() {
        val handler = onPlanSelect
        if (handler != null) handler() else selectTab(CalmTab.TODAY)
    }
    /** برای breadcrumb: اگر [route] در پشته هست تا آن برمی‌گردد، وگرنه آن را باز می‌کند. */
    fun goTo(route: Route) {
        val idx = stack.indexOfLast { it.key == route.key }
        if (idx >= 0) {
            while (stack.lastIndex > idx) stack.removeAt(stack.lastIndex)
        } else {
            push(route)
        }
    }
    /** ریشهٔ «دروس»: پشته خالی و تب دروس. */
    fun goToSubjectsRoot() {
        clear()
        onTabSelect?.invoke(CalmTab.SUBJECTS)
    }
    fun openLesson(id: String) {
        val top = stack.lastOrNull()
        if (top is Route.Lesson) replaceTop(Route.Lesson(id)) else push(Route.Lesson(id))
    }

    companion object {
        val Saver: Saver<CalmNavigator, Any> = listSaver<CalmNavigator, String>(
            save = { navigator -> navigator.stack.map { Route.encode(it) } },
            restore = { saved -> CalmNavigator(saved.mapNotNull { Route.decode(it) }) }
        )
    }
}

/** How many already-left screens keep their saved state (scroll position, open section) besides the back stack. */
private const val KEEP_LEFT_SCREEN_STATES = 40

/** کلید صفحه: همهٔ تب‌ها یک صفحه‌اند («tabs») و جابه‌جایی بینشان را HorizontalPager انجام می‌دهد. */
private data class ScreenKey(val route: Route?, val depth: Int) {
    val key: String get() = route?.key ?: "tabs"
}

private fun Route?.isImmersive(): Boolean = this is Route.Lesson || this is Route.Quiz || this is Route.Flashcards

/**
 * «حالت هانوفر»: روی کدام مسیرها میان‌برهای سراسری کلیدی (۱ تا ۹، ۰ / منو، * / #) کار نمی‌کنند؟ همهٔ مسیرهای تمام‌صفحه
 * (درس، آزمون کوتاه، فلش‌کارت). ریشهٔ تب‌ها (null) و صفحه‌های فهرستی مجازند. لایه‌های تمام‌صفحهٔ داخل یک مسیر (شبیه‌ساز
 * آزمون، دفترچهٔ کنکور، آزمون نقشهٔ ذهنی، خوانندهٔ آکادمی صفر) و پنجره‌ها / برگه‌ها خودشان قفل می‌گذارند.
 */
internal fun keypadShortcutsBlockedOn(route: Route?): Boolean = route.isImmersive()

/** قفل مسیر بالای پشته برای [com.example.ui.keypad.KeypadShortcutGuard] (یک جا، در CalmApp). */
@Composable
internal fun KeypadRouteShortcutGuard(top: Route?) {
    com.example.ui.keypad.BlockKeypadShortcuts(active = keypadShortcutsBlockedOn(top))
}

@Composable
fun CalmAppRoot(
    viewModel: KonkoorViewModel,
    currentUserId: String?,
    userDisplayName: String?
) {
    // «حالت هانوفر / گوشی دکمه‌ای»: پرکنتراست، حروف درشت‌تر، حلقهٔ فوکوس و میان‌برها فقط وقتی روشن است.
    com.example.ui.keypad.KeypadModeScope {
        CalmAppRootBody(viewModel = viewModel, currentUserId = currentUserId, userDisplayName = userDisplayName)
    }
}

@OptIn(ExperimentalFoundationApi::class, androidx.compose.animation.ExperimentalSharedTransitionApi::class)
@Composable
private fun CalmAppRootBody(
    viewModel: KonkoorViewModel,
    currentUserId: String?,
    userDisplayName: String?
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val nav = rememberSaveable(saver = CalmNavigator.Saver) { CalmNavigator() }
    var tabName by rememberSaveable { mutableStateOf(CalmTab.TODAY.name) }
    // بخش تب «امروز»: ۰ «امروز من»، ۱ «برنامه». حالت ذخیره‌شدهٔ نسخهٔ قبل («PLAN» / «TOOLS») به «امروز» نگاشت می‌شود.
    var todaySegment by rememberSaveable { mutableIntStateOf(if (tabName == "PLAN") TodaySegment.PLAN else TodaySegment.MINE) }
    val tab = runCatching { CalmTab.valueOf(tabName) }.getOrDefault(CalmTab.TODAY)
    val pagerState = rememberPagerState(initialPage = tab.ordinal) { CalmTab.entries.size }
    val scope = rememberCoroutineScope()
    val saveableHolder = rememberSaveableStateHolder()
    // crash-fix (release sweep, API 27, run 49674883738): the holder kept the saved state of EVERY screen ever shown, and that
    // state is restored after process death, so it only grew. After ~320 lessons the activity's saved state passed Binder's
    // limit (~530 KB parcel) and Android killed the app with TransactionTooLargeException as soon as it went to the
    // background (Home, another app, screen off). Screens on the back stack keep their state; of the screens already left,
    // the [KEEP_LEFT_SCREEN_STATES] most recent keep theirs too (reopening a recent lesson still returns to where it was);
    // only older ones are dropped.
    val screenStateKeys = rememberSaveable(
        saver = listSaver<ArrayList<String>, String>(save = { ArrayList(it) }, restore = { ArrayList(it) })
    ) { ArrayList<String>() }
    LaunchedEffect(nav, saveableHolder) {
        snapshotFlow { nav.stack.mapIndexed { i, r -> r.key + "#" + (i + 1) } }.collect { live ->
            val liveSet = live.toHashSet()
            val left = screenStateKeys.filter { it !in liveSet }
            val drop = left.size - KEEP_LEFT_SCREEN_STATES
            if (drop > 0) left.take(drop).forEach { k -> saveableHolder.removeState(k); screenStateKeys.remove(k) }
        }
    }

    // «ظاهر و چیدمان» › چیدمان: تب‌های پایین (پیش‌فرض) یا «یک فهرست خانه» (بی نوار پایین؛ همهٔ درها سر جایشان)
    val homeList = AppLookState.navMode == AppNavMode.HOME_LIST
    val uiPrefs = com.example.ui.theme.rememberUiPrefs()
    val reduceMotion = com.example.ui.calm.art.reduceMotion() || !uiPrefs.transitionMotion

    // perf-jank: the tab a tap is moving to, while the pager jumps there (the bar never shows the page in between)
    var jumpTarget by remember { mutableStateOf<CalmTab?>(null) }
    // انتخاب تب از هر جا (نوار پایین، ریل کناری، ابزارهای قدیمی): پشته خالی و صفحه‌گردان همگام می‌شود.
    val selectTab: (CalmTab) -> Unit = { t ->
        val hadStack = nav.stack.isNotEmpty()
        nav.clear()
        tabName = t.name
        if (hadStack || reduceMotion) {
            pagerState.requestScrollToPage(t.ordinal)
        } else if (pagerState.currentPage != t.ordinal) {
            scope.launch {
                // perf-jank: a tap on a far tab (e.g. «امروز» → «من») slid through every tab in between, composing each
                // whole screen for a few frames. Jump next to the target first; the visible slide is the last page only.
                val from = pagerState.currentPage
                jumpTarget = t
                try {
                    if (kotlin.math.abs(t.ordinal - from) > 1) {
                        pagerState.scrollToPage(if (t.ordinal > from) t.ordinal - 1 else t.ordinal + 1)
                    }
                    pagerState.animateScrollToPage(t.ordinal, animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.90f, stiffness = 460f))
                } finally {
                    if (jumpTarget == t) jumpTarget = null
                }
            }
        }
    }
    nav.onTabSelect = { t -> selectTab(t) }
    val openPlan: () -> Unit = {
        todaySegment = TodaySegment.PLAN
        selectTab(CalmTab.TODAY)
    }
    nav.onPlanSelect = openPlan

    // perf-emulator: neighbouring tabs stay lazy (beyondViewportPageCount = 0) so heavy tabs
    // like SUBJECTS are only composed when the user actually navigates or swipes to them.

    // کشیدن افقی ← تب فعال نوار پایین (در RTL تب بعدی از سمت چپ می‌آید).
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            val t = CalmTab.entries.getOrNull(page) ?: return@collect
            if (t.name != tabName && nav.stack.isEmpty() && jumpTarget == null) tabName = t.name
        }
    }

    // برنامه‌ریز کنکور: اعلان/ویجت/کاشی با یک مسیر برنامه‌ریز آمده → صفحهٔ «برنامه‌ریز هوشمند» باز می‌شود
    val plannerRoute by com.example.planner.bridge.PlannerLaunch.pendingRoute.collectAsState()
    // (حالا امروز › «برنامه» است؛ زیر اندروید ۸ که برنامه‌ریز کنکور نیست، همان برنامهٔ قبلی باز می‌شود)
    // the route is read once here, at composition: the planner section may consume (clear) it before this effect runs,
    // and reading the delegated state inside the effect then saw null and the planner never opened
    val plannerRouteNow = plannerRoute
    LaunchedEffect(plannerRouteNow) {
        if (plannerRouteNow == null) return@LaunchedEffect
        // یک برنامه‌ریز: همیشه امروز › «برنامه» (ویجت، اعلان، کاشی تنظیمات سریع)
        if (nav.stack.isNotEmpty() || tab != CalmTab.TODAY || todaySegment != TodaySegment.PLAN) openPlan()
    }

    // هر جای قدیمی که درسی را با openLesson باز کند، در ناوبری تازه هم باز می‌شود.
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
    var backSwipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }

    // بازگشت پیش‌بینانه (Predictive Back) با پیش‌نمایش زنده
    PredictiveBackHandler(enabled = nav.stack.isNotEmpty() || tab != CalmTab.TODAY || todaySegment != TodaySegment.MINE) { progress: Flow<BackEventCompat> ->
        try {
            progress.collect { event ->
                backProgress = event.progress.coerceIn(0f, 1f)
                backSwipeEdge = event.swipeEdge
            }
            backProgress = 0f
            if (!nav.pop()) {
                if (tab == CalmTab.TODAY && todaySegment != TodaySegment.MINE) todaySegment = TodaySegment.MINE
                else selectTab(CalmTab.TODAY)
            }
        } catch (e: CancellationException) {
            backProgress = 0f
            throw e
        }
    }

    val top = nav.stack.lastOrNull()
    val immersive = top.isImmersive()
    val screen = ScreenKey(top, nav.stack.size)
    val allowFullWidth = top is Route.Tool && top.tool in setOf(
        ToolId.LIBRARY, ToolId.LABS, ToolId.ROADMAP, ToolId.PATH_100, ToolId.EXAM_ARCHIVE
    )
    val selectedTab = if (nav.stack.isEmpty()) {
        jumpTarget ?: CalmTab.entries.getOrElse(pagerState.targetPage) { tab }
    } else tab

    // ── «حالت هانوفر»: میان‌برهای کلیدی به همان مقصدهای فعلی (نه وقتی در حال تایپ است؛ داخل درس، خواننده کلیدهای خودش را دارد) ──
    val keypadOn = com.example.ui.keypad.LocalKeypadActive.current
    val keypadNavFocus = com.example.ui.keypad.LocalKeypadNavFocus.current
    val keyView = androidx.compose.ui.platform.LocalView.current
    val keyImm = remember(keyView) {
        keyView.context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
    }
    val keyRtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    // میان‌برهای سراسری وسط درس / آزمون / فلش‌کارت کار نمی‌کنند؛ کلید مال همان صفحه است
    KeypadRouteShortcutGuard(top)
    com.example.ui.keypad.RegisterRootKeys(
        enabled = keypadOn,
        rtl = keyRtl,
        typing = { runCatching { keyImm?.isAcceptingText == true }.getOrDefault(false) }
    ) { k ->
        when (val action = rootKeyAction(k, selectedTab)) {
            null -> false
            is RootKeyAction.Tab -> {
                // ۱ = امروز، همان بخشی که کاربر آخر دیده بود؛ ۵ مستقیم امروز › برنامه
                selectTab(action.tab); true
            }
            RootKeyAction.PlanSegment -> { openPlan(); true }
            is RootKeyAction.Open -> {
                // همان صفحه‌ای که با لمس باز می‌شود؛ اگر همین الان بالای پشته است، دوباره روی هم نمی‌آید
                if (nav.stack.lastOrNull()?.key != action.route.key) { selectTab(action.tab); nav.push(action.route) }
                true
            }
            RootKeyAction.StudySession -> {
                // برنامه‌ریز (اندروید ۸+): صفحهٔ تمرکزِ جلسهٔ در حال اجرا / الان / بعدی (شناسهٔ ۰ = همان را خودش پیدا می‌کند)
                if (com.example.planner.bridge.PlannerLaunch.available) com.example.planner.bridge.PlannerLaunch.openRoute("focus/0")
                openPlan(); true
            }
            RootKeyAction.Consumed -> true
            RootKeyAction.FocusNavBar -> {
                // صفحه‌های تمام‌صفحه این کلید را اصلاً به این‌جا نمی‌رسانند (KeypadShortcutGuard)؛ احتیاط برای حالت گذار.
                if (nav.stack.lastOrNull().isImmersive()) selectTab(tab)
                scope.launch {
                    androidx.compose.runtime.withFrameNanos { }
                    androidx.compose.runtime.withFrameNanos { }
                    runCatching { keypadNavFocus.requestFocus() }
                }
                true
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val windowMaxWidth = maxWidth
        val useNavigationRail = windowMaxWidth >= 600.dp
        // اندازهٔ پنجره (گوشی کوچک/بزرگ، تاشو، تبلت، افقی): نوار پایین در Compact، ریل کناری از ۶۰۰dp،
        // و ستون محتوای حداکثر ۸۴۰dp وسط‌چین روی صفحه‌های پهن تا خطوط خیلی بلند نشوند.
        val widthClass = com.example.ui.theme.WindowWidthClass.fromWidth(maxWidth.value.toInt())
        val maxReadableWidth: Dp = when {
            allowFullWidth || widthClass == com.example.ui.theme.WindowWidthClass.COMPACT -> Dp.Unspecified
            else -> 840.dp
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                if (!useNavigationRail && !homeList) {
                    AnimatedVisibility(
                        visible = !immersive,
                        enter = if (reduceMotion) EnterTransition.None else slideInVertically(androidx.compose.animation.core.spring(dampingRatio = 0.90f, stiffness = 420f)) { it } + fadeIn(tween(220)),
                        exit = if (reduceMotion) ExitTransition.None else slideOutVertically(tween(180, easing = com.example.ui.calm.ds.Motion.Exit)) { it } + fadeOut(tween(150))
                    ) {
                        CalmBottomBar(selected = selectedTab) { t -> selectTab(t) }
                    }
                }
            }
        ) { padding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding)
                    .imePadding()
            ) {
                if (useNavigationRail && !immersive && !homeList) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier
                            .fillMaxHeight()
                            .testTag("app_navigation_rail")
                    ) {
                        Spacer(Modifier.height(12.dp))
                        Column(
                            modifier = Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CalmTab.entries.forEach { t ->
                                val selected = t == selectedTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { selectTab(t) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) t.selectedIcon else t.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = t.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    },
                                    alwaysShowLabel = true,
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${t.name.lowercase()}")
                                )
                            }
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }

                // perf: پیشرفت «بازگشت پیش‌بینانه» فقط داخل graphicsLayer خوانده می‌شود (مرحلهٔ رسم)،
                // پس کشیدن انگشت دیگر کل درخت صفحه را در هر فریم دوباره ترکیب (recompose) نمی‌کند.
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            val activeBackProgress = if (reduceMotion) 0f else backProgress
                            if (activeBackProgress > 0f) {
                                val scale = 1f - (activeBackProgress * 0.08f)
                                scaleX = scale
                                scaleY = scale
                                val direction = if (backSwipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f
                                translationX = direction * activeBackProgress * 36.dp.toPx()
                                shape = RoundedCornerShape((activeBackProgress * 28f).dp)
                                clip = true
                            } else {
                                clip = false
                            }
                        },
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .then(
                                if (maxReadableWidth != Dp.Unspecified) Modifier.widthIn(max = maxReadableWidth) else Modifier
                            )
                            .fillMaxSize()
                    ) {
                        // crash-jank-fix: لایهٔ «عنصر مشترک» (SharedTransitionLayout) برداشته شد. کل درخت ناوبری را
                        // در هر فریم گذار دوبار اندازه‌گیری می‌کرد (lookahead) و کلید یکسان مدال درس در صفحه‌های
                        // پیش‌ساختهٔ صفحه‌گردان (Compose 1.7) خطرِ خرابی داشت. گذار حالا ارزان است: محوشدن + لغزش کوتاه
                        // (۲۲۰ میلی‌ثانیه، بدون scale که لایهٔ تمام‌صفحه می‌خواست) و بدون انیمیشن اندازه.
                        AnimatedContent(
                            targetState = screen,
                            contentKey = { it.key },
                            transitionSpec = {
                                if (reduceMotion) {
                                    (EnterTransition.None togetherWith ExitTransition.None).using(null)
                                } else {
                                    val inSpec = tween<Float>(NAV_ENTER_MS, easing = com.example.ui.calm.ds.Motion.Emphasized)
                                    val outSpec = tween<Float>(NAV_EXIT_MS, easing = com.example.ui.calm.ds.Motion.Exit)
                                    val slideInSpec = tween<androidx.compose.ui.unit.IntOffset>(NAV_ENTER_MS, easing = com.example.ui.calm.ds.Motion.Emphasized)
                                    val slideOutSpec = tween<androidx.compose.ui.unit.IntOffset>(NAV_EXIT_MS, easing = com.example.ui.calm.ds.Motion.Standard)
                                    val targetImmersive = targetState.route.isImmersive()
                                    val initialImmersive = initialState.route.isImmersive()
                                    when {
                                        targetState.depth > initialState.depth && targetImmersive ->
                                            (slideInVertically(slideInSpec) { it / 14 } + fadeIn(inSpec)) togetherWith
                                                fadeOut(outSpec)
                                        targetState.depth < initialState.depth && initialImmersive ->
                                            fadeIn(inSpec) togetherWith
                                                (slideOutVertically(slideOutSpec) { it / 14 } + fadeOut(outSpec))
                                        // جلو رفتن در RTL: صفحهٔ تازه از چپ سر می‌خورد و صفحهٔ قبلی نرم به راست می‌لغزد.
                                        targetState.depth > initialState.depth ->
                                            (slideInHorizontally(slideInSpec) { -it / 6 } + fadeIn(inSpec)) togetherWith
                                                (slideOutHorizontally(slideOutSpec) { it / 14 } + fadeOut(outSpec))
                                        targetState.depth < initialState.depth ->
                                            (slideInHorizontally(slideInSpec) { it / 14 } + fadeIn(inSpec)) togetherWith
                                                (slideOutHorizontally(slideOutSpec) { -it / 6 } + fadeOut(outSpec))
                                        else -> fadeIn(tween(200)) togetherWith fadeOut(tween(NAV_EXIT_MS))
                                    }.using(null)
                                }
                            },
                            label = "calmNav"
                        ) { s ->
                          // crash-jank-fix: حلقه‌های تزئینی (صحنه‌ها، هنر متحرک) در طول گذار متوقف می‌مانند تا
                          // فریم‌های گذار فقط صرف جابه‌جایی صفحه شوند؛ پس از نشستن صفحه از همان فاز ادامه می‌دهند.
                          val navSettled = transition.currentState == transition.targetState &&
                              transition.targetState == androidx.compose.animation.EnterExitState.Visible
                          val contentMaxW = (windowMaxWidth - (if (useNavigationRail && !immersive && !homeList) 80.dp else 0.dp)).value.toInt()
                              .let { w -> if (maxReadableWidth != Dp.Unspecified) minOf(w, maxReadableWidth.value.toInt()) else w }
                          androidx.compose.runtime.CompositionLocalProvider(
                            com.example.ui.calm.art.LocalNavAnimatedScope provides this,
                            com.example.ui.calm.art.LocalArtMotionActive provides navSettled,
                            LocalScreenWidthDp provides contentMaxW
                          ) {
                            val route = s.route
                            if (route == null) {
                                saveableHolder.SaveableStateProvider("tabs") {
                                    HorizontalPager(
                                        state = pagerState,
                                        key = { CalmTab.entries[it].name },
                                        // «حالت هانوفر» (۲ گیگ رم) و حالت عادی: تب‌های کناری پیش‌ساخته نمی‌شوند
                                        beyondViewportPageCount = 0,
                                        userScrollEnabled = !homeList,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .testTag("main_tabs_pager")
                                    ) { page ->
                                        // perf: فقط صفحهٔ دیده‌شده (یا در حال کشیدن به سمتش) تصاویر متحرکش را اجرا می‌کند؛
                                        // صفحهٔ کناریِ از پیش ساخته‌شده حلقه‌های تزئینی را متوقف نگه می‌دارد.
                                        val pageVisible by remember(page) {
                                            androidx.compose.runtime.derivedStateOf {
                                                page == pagerState.currentPage || page == pagerState.targetPage
                                            }
                                        }
                                        androidx.compose.runtime.CompositionLocalProvider(
                                            com.example.ui.calm.art.LocalArtMotionActive provides (pageVisible && navSettled),
                                            LocalHomeSections provides (if (homeList) selectTab else null),
                                            LocalTabPageVisible provides pageVisible
                                        ) {
                                            HomeListFrame(
                                                tab = CalmTab.entries[page],
                                                enabled = homeList,
                                                onHome = { selectTab(CalmTab.TODAY) },
                                                isCurrent = CalmTab.entries[page] == selectedTab
                                            ) {
                                                CalmTabPage(
                                                    tab = CalmTab.entries[page],
                                                    viewModel = viewModel,
                                                    uiState = uiState,
                                                    nav = nav,
                                                    currentUserId = currentUserId,
                                                    todaySegment = todaySegment,
                                                    onTodaySegment = { todaySegment = it }
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                val screenStateKey = route.key + "#" + s.depth
                                androidx.compose.runtime.SideEffect {
                                    // most recently shown last (see screenStateKeys)
                                    if (screenStateKeys.lastOrNull() != screenStateKey) { screenStateKeys.remove(screenStateKey); screenStateKeys.add(screenStateKey) }
                                }
                                saveableHolder.SaveableStateProvider(screenStateKey) {
                                    RouteContent(
                                        route = route,
                                        viewModel = viewModel,
                                        uiState = uiState,
                                        nav = nav,
                                        currentUserId = currentUserId,
                                        userDisplayName = userDisplayName,
                                        onSelectTab = selectTab,
                                        onMessage = { viewModel.showMessage(it) }
                                    )
                                }
                            }
                          }
                        }
                    }
                }
            }
        }

        // ── اولین اجرا: «از کجا شروع کنیم؟» (از صفر / بلدم / سنجش سطح) ──
        val calmPrefs = LocalCalmPrefs.current
        // I2: as soon as the first-run choice exists (now, or from an earlier run), the planner is activated, so its
        // alarms re-arm after a reboot even if the student never opens the planner tab.
        val startLevelChosen = calmPrefs.startLevel != null
        val activationContext = androidx.compose.ui.platform.LocalContext.current.applicationContext
        LaunchedEffect(startLevelChosen) {
            if (startLevelChosen && com.example.planner.bridge.PlannerLaunch.available) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    runCatching { ir.konkur.planner.PlannerNs.activateForHostOnboarding(activationContext) }
                }
            }
        }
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

    }
}

@Composable
internal fun RouteContent(
    route: Route,
    viewModel: KonkoorViewModel,
    uiState: com.example.ui.KonkoorUiState,
    nav: CalmNavigator,
    currentUserId: String?,
    userDisplayName: String?,
    onSelectTab: (CalmTab) -> Unit,
    onMessage: (String) -> Unit
) {
    when (route) {
        is Route.Subject -> SubjectDetailScreen(route.subjectId, uiState, nav)
        is Route.Chapter -> ChapterScreen(route.subjectId, route.chapterKey, uiState, nav)
        is Route.Book -> BookScreen(route.subjectId, route.bookKey, uiState, nav)
        is Route.Lesson -> {
            // crash-jank-fix: نقشهٔ عنوان‌ها یک بار برای کل فهرست (کش + گرم‌شده در پس‌زمینه)، نه با هر باز شدن درس.
            val linkTitles = androidx.compose.runtime.remember(uiState.allLessons) { lessonTitleMap(uiState.allLessons) }
            val linker = androidx.compose.runtime.remember(linkTitles, nav) { LessonLinker(linkTitles) { id -> nav.push(Route.Lesson(id)) } }
            androidx.compose.runtime.CompositionLocalProvider(LocalLessonLinker provides linker) {
                LessonReaderScreen(route.lessonId, viewModel, uiState, nav)
            }
        }
        is Route.Review -> ReviewScreen(viewModel, uiState, nav)
        is Route.Flashcards -> FlashcardScreen(route.subjectId, viewModel, uiState, nav)
        is Route.Quiz -> QuizScreen(route.subjectId, viewModel, uiState, nav)
        is Route.PickSubject -> PickSubjectScreen(route.forQuiz, uiState, nav)
        is Route.Saved -> SavedLessonsScreen(viewModel, uiState, nav)
        is Route.Tool -> ToolHost(route, viewModel, uiState, nav, currentUserId, userDisplayName, onSelectTab, onMessage)
        is Route.Practice -> PracticeScreen(viewModel, uiState, nav, asPage = true)
        is Route.Resources -> StudyResourcesScreen(nav)
        is Route.SubjectTools -> StudyResourcesScreen(nav) // مسیر قدیمی؛ ورودی جدا ندارد
        is Route.Memorize -> if (route.subjectId == null) MemorizeHubScreen(uiState, nav) else SubjectMemorizeScreen(route.subjectId, uiState, nav)
        is Route.LessonMemorize -> LessonMemorizeScreen(route.lessonId, uiState, nav)
        is Route.MemoBook -> MemoBookScreen(route.subjectId, nav)
        is Route.Foundations -> FoundationsScreen(uiState, nav)
        is Route.OptionalLibrary -> if (route.sectionId == null) OptionalLibraryHubScreen(nav) else OptionalLibrarySectionScreen(route.sectionId, uiState, nav)
        is Route.Progress -> SubjectsProgressScreen(uiState, nav)
        is Route.Paths -> PathsScreen(nav)
        is Route.ZeroAcademy -> com.example.ui.zeroacademy.ZeroAcademyScreen(
            initialTrackId = route.initialTrackId,
            nav = nav
        )
        is Route.MindMapStudio -> com.example.ui.mindmap.MindMapStudioScreen(
            onBack = { nav.pop() }
        )
        is Route.AppGuide -> AppZeroGuideScreen(nav)
        is Route.StudyMethodMatrix -> StudyMethodMatrixScreen(nav)
    }
}

/** محتوای هر تب پایین (در صفحه‌گردان). جدا شده تا تست‌ها و تصویرها همان صفحه را بسازند. */
@Composable
internal fun CalmTabPage(
    tab: CalmTab,
    viewModel: KonkoorViewModel,
    uiState: com.example.ui.KonkoorUiState,
    nav: CalmNavigator,
    currentUserId: String?,
    todaySegment: Int,
    onTodaySegment: (Int) -> Unit
) {
    when (tab) {
        // امروز: «امروز من» (خلاصه) یا «برنامه» (برنامه‌ریز کنکور؛ زیر اندروید ۸ برنامهٔ قبلی)
        CalmTab.TODAY -> TodayTabScreen(viewModel, uiState, nav, todaySegment, onTodaySegment)
        CalmTab.SUBJECTS -> SubjectsScreen(uiState, nav)
        CalmTab.PRACTICE -> PracticeScreen(viewModel, uiState, nav)
        CalmTab.ME -> ProfileScreen(viewModel, uiState, nav, currentUserId)
    }
}

/** گذار ناوبری: روان، سریع و هم‌جهت با حرکت دست. */
private const val NAV_ENTER_MS = 270
private const val NAV_EXIT_MS = 190
