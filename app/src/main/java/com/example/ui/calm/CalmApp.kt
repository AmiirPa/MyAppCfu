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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.CalendarMonth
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
 * پنج تب اصلی (clean-ui): امروز / برنامه‌ریز / درس‌ها / تمرین / من.
 * - «برنامه‌ریز» دوباره تب خودش است (برنامه‌ریز کنکور؛ همان بخش «برنامه» که قبلاً داخل «امروز» بود). «امروز» فقط خلاصه است.
 * - تب «ابزارها» پخش شد: تمرین و حفظی‌ها → «تمرین»؛ نقشهٔ راه و مسیرها → امروز › «مسیر و نقشهٔ راه»؛
 *   منابع → درس‌ها › «کتابخانه»؛ مشاوره → من › «راهنما». هیچ ابزاری حذف نشده، فقط درش جابه‌جا شده.
 */
enum class CalmTab(val label: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    TODAY("امروز", Icons.Outlined.WbSunny, Icons.Filled.WbSunny),
    PLANNER("برنامه‌ریز", Icons.Outlined.CalendarMonth, Icons.Filled.CalendarMonth),
    SUBJECTS("درس‌ها", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Filled.MenuBook),
    PRACTICE("تمرین", Icons.Outlined.EditNote, Icons.Filled.EditNote),
    ME("من", Icons.Outlined.Person, Icons.Filled.Person)
}

/**
 * false while the tab pager keeps a page composed beside the one on screen; the Konkur planner (تب «برنامه‌ریز»)
 * holds its dialogs until its page is really shown.
 */
val LocalTabPageVisible = androidx.compose.runtime.compositionLocalOf { true }
val LocalScreenWidthDp = androidx.compose.runtime.compositionLocalOf<Int?> { null }

/** clean-ui: «امروز» دیگر بخش ندارد (برنامه‌ریز تب خودش است). فقط برای سازگاری امضای [CalmTabPage] در تست‌ها مانده. */
object TodaySegment {
    const val MINE = 0
    const val PLAN = 1
}

/** کار کلیدهای «حالت هانوفر» بیرون از درس. */
internal sealed interface RootKeyAction {
    data class Tab(val tab: CalmTab) : RootKeyAction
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
 * نگاشت کلیدهای عددی به ترتیب نوار پایین: ۱ امروز، ۲ برنامه‌ریز، ۳ درس‌ها، ۴ تمرین، ۵ من، ۶ حفظ‌کردنی‌ها، ۷ نشان‌شده‌ها،
 * ۸ تنظیمات، ۹ جلسهٔ مطالعهٔ الان (شروع / پایان)، ۰/منو نوار پایین، * و # تب قبلی/بعدی. ← → به فوکوس (D-pad) می‌رسند.
 */
internal fun rootKeyAction(k: com.example.ui.keypad.KeypadKey, selected: CalmTab, m28: Boolean = false): RootKeyAction? {
    val tabs = if (m28) M28_TABS else CalmTab.entries
    // v73 (Moalem28 bar «۱ خانه ۲ درسنامه ۳ آزمون ۴ بیشتر»): 1–4 follow the four tabs, 5 opens the planner
    if (m28) when (k) {
        com.example.ui.keypad.KeypadKey.D1 -> return RootKeyAction.Tab(CalmTab.TODAY)
        com.example.ui.keypad.KeypadKey.D2 -> return RootKeyAction.Tab(CalmTab.SUBJECTS)
        com.example.ui.keypad.KeypadKey.D3 -> return RootKeyAction.Tab(CalmTab.PRACTICE)
        com.example.ui.keypad.KeypadKey.D4 -> return RootKeyAction.Tab(CalmTab.ME)
        com.example.ui.keypad.KeypadKey.D5 -> return RootKeyAction.Tab(CalmTab.PLANNER)
        com.example.ui.keypad.KeypadKey.STAR -> return tabs.getOrNull(tabs.indexOf(selected) - 1)?.let { RootKeyAction.Tab(it) } ?: RootKeyAction.Consumed
        com.example.ui.keypad.KeypadKey.POUND -> return tabs.getOrNull(tabs.indexOf(selected) + 1)?.let { RootKeyAction.Tab(it) } ?: RootKeyAction.Consumed
        else -> {}
    }
    return when (k) {
        com.example.ui.keypad.KeypadKey.D1 -> RootKeyAction.Tab(CalmTab.TODAY)
        com.example.ui.keypad.KeypadKey.D2 -> RootKeyAction.Tab(CalmTab.PLANNER)
        com.example.ui.keypad.KeypadKey.D3 -> RootKeyAction.Tab(CalmTab.SUBJECTS)
        com.example.ui.keypad.KeypadKey.D4 -> RootKeyAction.Tab(CalmTab.PRACTICE)
        com.example.ui.keypad.KeypadKey.D5 -> RootKeyAction.Tab(CalmTab.ME)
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
    STAGED_PATH,
    /** v73: «تایمر» of the Moalem28 home tiles (focus / Pomodoro timer). */
    FOCUS_TIMER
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
    /** [source] (v77): a past-booklet pool for the Moalem28 runner («pastall» / «past:<set>» / «pastsec:<set>|<booklet>|<i>», see M28PastQuiz). */
    data class Quiz(val subjectId: String?, val count: Int = 10, val ordered: Boolean = false, val wrongOnly: Boolean = false, val source: String? = null) : Route {
        override val key get() = (if (count == 10) "quiz/$subjectId" else "quiz/$subjectId/$count") + (if (ordered) "/o" else "") + (if (wrongOnly) "/w" else "") + (source?.let { "/s:$it" } ?: "")
    }
    /** v74: Moalem28 QuizSetupScreen («تست <درس>»: source / order / count, «سؤال‌های غلط من»). */
    data class QuizSetup(val subjectId: String) : Route { override val key get() = "quizset/$subjectId" }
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
            is Quiz -> (listOf("quiz", route.subjectId ?: NULL_TOKEN) +
                (if (route.count != 10 || route.ordered || route.wrongOnly || route.source != null) listOf(route.count.toString(), route.ordered.toString(), route.wrongOnly.toString()) else emptyList()) +
                (route.source?.let { listOf(it) } ?: emptyList())).joinToString(SEP)
            is QuizSetup -> listOf("quizset", route.subjectId).joinToString(SEP)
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
                "quiz" -> Quiz(
                    parts.getOrNull(1)?.takeUnless { it == NULL_TOKEN },
                    parts.getOrNull(2)?.toIntOrNull() ?: 10,
                    parts.getOrNull(3)?.toBooleanStrictOrNull() ?: false,
                    parts.getOrNull(4)?.toBooleanStrictOrNull() ?: false,
                    parts.getOrNull(5)?.takeIf { M28PastQuiz.isPast(it) },
                )
                "quizset" -> parts.getOrNull(1)?.let { QuizSetup(it) }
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
    /** تب «برنامه‌ریز». */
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
    /** تب «برنامه‌ریز» را باز می‌کند (برنامه‌ریز کنکور؛ زیر اندروید ۸ برنامهٔ قبلی). */
    fun openPlan() {
        val handler = onPlanSelect
        if (handler != null) handler() else selectTab(CalmTab.PLANNER)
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
    // v76: in the Moalem28 shell the planner is a page opened from a tab (home / بیشتر); back returns to that tab
    var plannerFrom by rememberSaveable { mutableStateOf(CalmTab.TODAY.name) }
    // حالت ذخیره‌شدهٔ نسخه‌های قبل: «PLAN» (تب قدیمی برنامه) → «برنامه‌ریز»؛ «TOOLS» و هر نام ناشناخته → «امروز»
    val tab = if (tabName == "PLAN") CalmTab.PLANNER else runCatching { CalmTab.valueOf(tabName) }.getOrDefault(CalmTab.TODAY)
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
    // v78.4: pages under the top one and visited tabs stay composed (not on the keypad phone / low-RAM devices)
    val keepAlive = navKeepAliveAllowed()

    // perf-jank: the tab a tap is moving to, while the pager jumps there (the bar never shows the page in between)
    var jumpTarget by remember { mutableStateOf<CalmTab?>(null) }
    val tabFade = remember { androidx.compose.animation.core.Animatable(1f) }
    // انتخاب تب از هر جا (نوار پایین، ریل کناری، ابزارهای قدیمی): پشته خالی و صفحه‌گردان همگام می‌شود.
    val selectTab: (CalmTab) -> Unit = { t ->
        val hadStack = nav.stack.isNotEmpty()
        nav.clear()
        if (t == CalmTab.PLANNER && tabName != CalmTab.PLANNER.name && tabName != "PLAN") plannerFrom = tabName
        tabName = t.name
        // v68 (the user: «پرش داره»): a tap never slides the pager through pages any more (each slide composed a whole
        // heavy tab mid-animation). The tab switches at once and the new page fades in quickly (alpha only, one layer).
        if (pagerState.currentPage != t.ordinal || hadStack) {
            pagerState.requestScrollToPage(t.ordinal)
            // v78.4: the fade starts after the new tab's first frame (the clock used to start inside that heavy frame, so
            // most of the fade was lost and the switch looked like a jump); alpha + an 8 dp rise, emphasized-decelerate.
            if (!reduceMotion && !hadStack) scope.launch(start = kotlinx.coroutines.CoroutineStart.UNDISPATCHED) {
                tabFade.snapTo(0f)
                SmoothMotion.awaitFrames(2)
                tabFade.animateTo(1f, androidx.compose.animation.core.tween(SmoothMotion.TAB_ENTER_MS, easing = SmoothMotion.EmphasizedDecelerate))
            } else if (tabFade.value < 1f) scope.launch { tabFade.snapTo(1f) }
        }
    }
    nav.onTabSelect = { t -> selectTab(t) }
    val openPlan: () -> Unit = { selectTab(CalmTab.PLANNER) }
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
    // (تب «برنامه‌ریز»؛ زیر اندروید ۸ که برنامه‌ریز کنکور نیست، همان برنامهٔ قبلی باز می‌شود)
    // the route is read once here, at composition: the planner section may consume (clear) it before this effect runs,
    // and reading the delegated state inside the effect then saw null and the planner never opened
    val plannerRouteNow = plannerRoute
    LaunchedEffect(plannerRouteNow) {
        if (plannerRouteNow == null) return@LaunchedEffect
        // یک برنامه‌ریز: همیشه تب «برنامه‌ریز» (ویجت، اعلان، کاشی تنظیمات سریع)
        if (nav.stack.isNotEmpty() || tab != CalmTab.PLANNER) openPlan()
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

    val m28ShellBack = LocalLookSkin.current == null
    // بازگشت پیش‌بینانه (Predictive Back) با پیش‌نمایش زنده
    PredictiveBackHandler(enabled = nav.stack.isNotEmpty() || tab != CalmTab.TODAY) { progress: Flow<BackEventCompat> ->
        try {
            progress.collect { event ->
                backProgress = event.progress.coerceIn(0f, 1f)
                backSwipeEdge = event.swipeEdge
            }
            backProgress = 0f
            if (!nav.pop()) selectTab(
                if (tab == CalmTab.PLANNER && m28ShellBack) runCatching { CalmTab.valueOf(plannerFrom) }.getOrDefault(CalmTab.TODAY).takeIf { it != CalmTab.PLANNER } ?: CalmTab.TODAY
                else CalmTab.TODAY
            )
        } catch (e: CancellationException) {
            backProgress = 0f
            throw e
        }
    }

    val top = nav.stack.lastOrNull()
    // v73: Moalem28 shell (default look): four tabs, no swiping between them, the planner is a page without the bar
    val m28Shell = LocalLookSkin.current == null
    val immersive = top.isImmersive() || (m28Shell && top == null && tab == CalmTab.PLANNER && jumpTarget == null)
    val allowFullWidth = top is Route.Tool && top.tool in setOf(
        ToolId.LIBRARY, ToolId.LABS, ToolId.ROADMAP, ToolId.PATH_100, ToolId.EXAM_ARCHIVE
    )
    // v78.4: Moalem28 shell (no swiping between tabs): visited tabs are kept composed instead of the pager
    val keepAliveTabs = keepAlive && m28Shell && !homeList
    val selectedTab = if (nav.stack.isEmpty()) {
        jumpTarget ?: if (keepAliveTabs) tab else CalmTab.entries.getOrElse(pagerState.targetPage) { tab }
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
        when (val action = rootKeyAction(k, selectedTab, m28 = m28Shell)) {
            null -> false
            is RootKeyAction.Tab -> {
                // ۱ تا ۵ = تب‌ها به ترتیب نوار پایین
                selectTab(action.tab); true
            }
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
                        // v70 smoothness: the bottom bar appears/disappears at once. Its slide changed the height of the
                        // page area on every frame of the lesson/subject open, so the whole new page re-measured per frame.
                        enter = EnterTransition.None,
                        exit = ExitTransition.None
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
                if (useNavigationRail && !immersive && !homeList && m28Shell) {
                    // v75: literal Moalem28 AppRoot NavigationRail (surfaceContainerLow, centred items, TabIcon pop,
                    // primaryContainer indicator, labelMedium capped at font 1.3).
                    val cs = MaterialTheme.colorScheme
                    val fsc = androidx.compose.ui.platform.LocalDensity.current.fontScale
                    val railLabel = MaterialTheme.typography.labelMedium.let { it.copy(fontSize = it.fontSize * (minOf(fsc, 1.3f) / fsc)) }
                    NavigationRail(
                        containerColor = cs.surfaceContainerLow,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier.fillMaxHeight().testTag("app_navigation_rail"),
                    ) {
                        Spacer(Modifier.weight(1f))
                        M28_TABS.forEach { t ->
                            val selected = t == selectedTab
                            NavigationRailItem(
                                selected = selected, onClick = { selectTab(t) },
                                icon = { M28TabIcon(t, selected) },
                                label = { Text(t.m28Label(), style = railLabel, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    indicatorColor = cs.primaryContainer, selectedIconColor = cs.onPrimaryContainer, selectedTextColor = cs.primary,
                                    unselectedIconColor = cs.onSurfaceVariant, unselectedTextColor = cs.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_tab_${t.name.lowercase()}"),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                } else if (useNavigationRail && !immersive && !homeList) {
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
                            (if (m28Shell) M28_TABS else CalmTab.entries).forEach { t ->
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
                                            text = if (m28Shell) t.m28Label() else t.label,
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
                        // v78.4 smoothness: SmoothNavHost replaces AnimatedContent. Pages fade + slide slightly (280 ms in,
                        // 200 ms out, emphasized easing) and the animation starts after the new page's first frame, so the
                        // heavy first frame no longer eats the transition. Pages under the top one (and visited tabs) stay
                        // composed but hidden, so «back» shows the previous page at once instead of building it again.
                        // Reduced motion / system animations off / keypad phone: instant switch, nothing kept alive there.
                        val navTargets = buildList {
                            add("tabs#0" to ScreenKey(null, 0))
                            nav.stack.forEachIndexed { i, r -> add(r.key + "#" + (i + 1) to ScreenKey(r, i + 1)) }
                        }
                        SmoothNavHost(
                            targets = navTargets,
                            keepAliveBelow = if (keepAlive) 3 else 0,
                            animate = !reduceMotion,
                            layerBackground = MaterialTheme.colorScheme.background,
                        ) { s, isTop, navSettled ->
                          val contentMaxW = (windowMaxWidth - (if (useNavigationRail && !immersive && !homeList) 80.dp else 0.dp)).value.toInt()
                              .let { w -> if (maxReadableWidth != Dp.Unspecified) minOf(w, maxReadableWidth.value.toInt()) else w }
                          androidx.compose.runtime.CompositionLocalProvider(
                            com.example.ui.calm.art.LocalArtMotionActive provides navSettled,
                            LocalScreenWidthDp provides contentMaxW
                          ) {
                            val route = s.route
                            if (route == null) {
                                saveableHolder.SaveableStateProvider("tabs") {
                                    if (keepAliveTabs) {
                                        KeepAliveTabs(
                                            current = tab,
                                            fade = tabFade,
                                            neverKeep = setOf(CalmTab.PLANNER),
                                            modifier = Modifier.testTag("main_tabs_pager")
                                        ) { t, vis ->
                                            val pageVisible = vis && isTop
                                            androidx.compose.runtime.CompositionLocalProvider(
                                                com.example.ui.calm.art.LocalArtMotionActive provides (pageVisible && navSettled),
                                                LocalHomeSections provides null,
                                                LocalTabPageVisible provides pageVisible
                                            ) {
                                                CalmTabPage(
                                                    tab = t,
                                                    viewModel = viewModel,
                                                    uiState = uiState,
                                                    nav = nav,
                                                    currentUserId = currentUserId,
                                                    isCurrentPage = pageVisible
                                                )
                                            }
                                        }
                                    } else HorizontalPager(
                                        state = pagerState,
                                        key = { CalmTab.entries[it].name },
                                        // «حالت هانوفر» (۲ گیگ رم) و حالت عادی: تب‌های کناری پیش‌ساخته نمی‌شوند
                                        beyondViewportPageCount = 0,
                                        userScrollEnabled = !homeList && !m28Shell,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                val a = tabFade.value
                                                alpha = a
                                                translationY = (1f - a) * SmoothMotion.TAB_RISE_DP.dp.toPx()
                                            }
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
                                            LocalTabPageVisible provides (pageVisible && isTop)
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
                                                    isCurrentPage = pageVisible && isTop
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                val screenStateKey = route.key + "#" + s.depth
                                if (isTop) androidx.compose.runtime.SideEffect {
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

        // ── clean-ui: اجازهٔ اعلان (اندروید ۱۳ به بالا) در اولین اجرا، با همان متن توضیح برنامه‌ریز؛ یک بار.
        // بعد از انتخاب سطح شروعِ اولین اجرا، تا دو پنجره روی هم باز نشوند.
        val onboardingOpen = calmPrefs.startLevel == null && uiState.completedLessonsCount == 0
        // v76: Moalem28 has no explainer: in its look the permission is asked by the system dialog when the timer first starts
        if (!onboardingOpen && uiState.allLessons.isNotEmpty() && !m28SubjectPort()) {
            ir.konkur.planner.ui.NotificationPermissionAsk()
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
        is Route.Review -> if (m28Look()) M28ReviewScreen(viewModel, uiState, nav) else ReviewScreen(viewModel, uiState, nav)
        is Route.Flashcards -> if (hanoferOn()) HFlash(route.subjectId, viewModel, uiState, nav) else if (m28Look() && rememberReadingStyle().forCards() == ReadingStyle.VERTICAL) M28FlashcardScreen(route.subjectId, viewModel, uiState, nav) else FlashcardScreen(route.subjectId, viewModel, uiState, nav)
        is Route.Quiz -> if (hanoferOn()) HQuizRun(route.subjectId, route.count, viewModel, uiState, nav, route.source) else if (route.source != null || (m28Look() && rememberReadingStyle().forCards() == ReadingStyle.VERTICAL)) M28QuizRunScreen(route.subjectId, route.count, route.ordered, route.wrongOnly, viewModel, uiState, nav, route.source)
            else QuizScreen(route.subjectId, viewModel, uiState, nav, count = if (route.count <= 0) 60 else route.count)
        is Route.QuizSetup -> M28QuizSetupScreen(route.subjectId, viewModel, uiState, nav)
        is Route.PickSubject -> if (m28Look() && !com.example.ui.m28.Compact.on) M28PickSubjectScreen(route.forQuiz, uiState, nav, viewModel) else PickSubjectScreen(route.forQuiz, uiState, nav, viewModel)
        is Route.Saved -> SavedLessonsScreen(viewModel, uiState, nav)
        is Route.Tool -> ToolHost(route, viewModel, uiState, nav, currentUserId, userDisplayName, onSelectTab, onMessage)
        is Route.Practice -> PracticeScreen(viewModel, uiState, nav, asPage = true)
        is Route.Resources -> if (m28Look()) M28BooksScreen(nav) else StudyResourcesScreen(nav)
        is Route.SubjectTools -> StudyResourcesScreen(nav) // مسیر قدیمی؛ ورودی جدا ندارد
        is Route.Memorize -> if (route.subjectId == null) MemorizeHubScreen(uiState, nav) else SubjectMemorizeScreen(route.subjectId, uiState, nav)
        is Route.LessonMemorize -> LessonMemorizeScreen(route.lessonId, uiState, nav)
        is Route.MemoBook -> MemoBookScreen(route.subjectId, nav)
        is Route.Foundations -> FoundationsScreen(uiState, nav)
        is Route.OptionalLibrary -> if (route.sectionId == null) OptionalLibraryHubScreen(nav) else OptionalLibrarySectionScreen(route.sectionId, uiState, nav)
        is Route.Progress -> if (m28Look() && !com.example.ui.m28.Compact.on) M28DomainsScreen(uiState, nav) else SubjectsProgressScreen(uiState, nav)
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
    isCurrentPage: Boolean = true
) {
    when (tab) {
        // امروز: فقط خلاصه (درس بعدی، جلسه‌های امروز، یک پیوند؛ بقیه پشت «بیشتر»)
        CalmTab.TODAY -> if (hanoferOn()) HHome(viewModel, uiState, nav) else TodayScreen(viewModel, uiState, nav)
        // برنامه‌ریز کنکور (زیر اندروید ۸ برنامهٔ قبلی) — تب خودش
        CalmTab.PLANNER -> PlannerTabScreen(viewModel, uiState, nav, isCurrentPage)
        CalmTab.SUBJECTS -> SubjectsScreen(uiState, nav)
        CalmTab.PRACTICE -> if (hanoferOn()) HQuizHome(viewModel, uiState, nav) else PracticeScreen(viewModel, uiState, nav)
        CalmTab.ME -> if (hanoferOn()) HMore(nav) else ProfileScreen(viewModel, uiState, nav, currentUserId)
    }
}

