package com.example.ui.calm

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EventNote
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
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

/** پنج تب اصلی ناوبری (استاندارد M3). */
/** پنج تب اصلی ناوبری: امروز / دروس / تمرین / ابزارها / من. */
enum class CalmTab(val label: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    TODAY("امروز", Icons.Outlined.WbSunny, Icons.Filled.WbSunny),
    SUBJECTS("دروس", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Filled.MenuBook),
    PRACTICE("تمرین", Icons.Outlined.EditNote, Icons.Filled.EditNote),
    TOOLS("ابزارها", Icons.Outlined.EventNote, Icons.Filled.EventNote),
    ME("من", Icons.Outlined.Person, Icons.Filled.Person)
}

/** ابزارهایی که از صفحهٔ اصلی بیرون آمده‌اند و فقط از «ابزارها» در دسترس‌اند. */
enum class ToolId {
    PLANNER, DAILY_PLAN, ROADMAP, PATH_100, LABS, LEXICON, LIBRARY, COUNSELING,
    ALL_LESSONS, HISTORY_VAULT, PROGRESS_REPORT, DIAGNOSTIC, EXAM_ARCHIVE, ADVANCED_SETTINGS, JARGON
}

sealed interface Route {
    val key: String

    data class Subject(val subjectId: String) : Route { override val key get() = "subject/$subjectId" }
    data class Chapter(val subjectId: String, val chapterKey: String) : Route { override val key get() = "chapter/$subjectId/$chapterKey" }
    data class Lesson(val lessonId: String) : Route { override val key get() = "lesson/$lessonId" }
    data object Review : Route { override val key get() = "review" }
    data class Flashcards(val subjectId: String?) : Route { override val key get() = "flash/$subjectId" }
    data class Quiz(val subjectId: String?) : Route { override val key get() = "quiz/$subjectId" }
    data class PickSubject(val forQuiz: Boolean) : Route { override val key get() = "pick/$forQuiz" }
    data object Saved : Route { override val key get() = "saved" }
    data object Tools : Route { override val key get() = "tools" }
    data class Tool(val tool: ToolId, val arg: String? = null) : Route { override val key get() = "tool/$tool/$arg" }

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
            is Lesson -> listOf("lesson", route.lessonId).joinToString(SEP)
            Review -> "review"
            is Flashcards -> listOf("flash", route.subjectId ?: NULL_TOKEN).joinToString(SEP)
            is Quiz -> listOf("quiz", route.subjectId ?: NULL_TOKEN).joinToString(SEP)
            is PickSubject -> listOf("pick", route.forQuiz.toString()).joinToString(SEP)
            Saved -> "saved"
            Tools -> "tools"
            is Tool -> listOf("tool", route.tool.name, route.arg ?: NULL_TOKEN).joinToString(SEP)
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
                "lesson" -> parts.getOrNull(1)?.let { Lesson(it) }
                "review" -> Review
                "flash" -> Flashcards(parts.getOrNull(1)?.takeUnless { it == NULL_TOKEN })
                "quiz" -> Quiz(parts.getOrNull(1)?.takeUnless { it == NULL_TOKEN })
                "pick" -> PickSubject(parts.getOrNull(1)?.toBooleanStrictOrNull() ?: true)
                "saved" -> Saved
                "tools" -> Tools
                "tool" -> {
                    val toolId = parts.getOrNull(1)?.let { name -> runCatching { ToolId.valueOf(name) }.getOrNull() }
                        ?: return null
                    val arg = parts.getOrNull(2)?.takeUnless { it == NULL_TOKEN }
                    Tool(toolId, arg)
                }
                else -> null
            }
        }
    }
}

/** ناوبری پشته‌ای با ذخیرهٔ خودکار در برابر چرخش و تغییر اندازهٔ پنجره در اندروید ۱۶ و ۱۷. */
class CalmNavigator(initialRoutes: List<Route> = emptyList()) {
    val stack = mutableStateListOf<Route>().apply { addAll(initialRoutes) }
    var onTabSelect: ((CalmTab) -> Unit)? = null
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
        clear()
        onTabSelect?.invoke(tab)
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

private data class ScreenKey(val tab: CalmTab, val route: Route?, val depth: Int) {
    val key: String get() = route?.key ?: "tab/${tab.name}"
}

@Composable
fun CalmAppRoot(
    viewModel: KonkoorViewModel,
    currentUserId: String?,
    userDisplayName: String?
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val nav = rememberSaveable(saver = CalmNavigator.Saver) { CalmNavigator() }
    var tabName by rememberSaveable { mutableStateOf(CalmTab.TODAY.name) }
    val tab = runCatching { CalmTab.valueOf(tabName) }.getOrDefault(CalmTab.TODAY)
    nav.onTabSelect = { t -> tabName = t.name }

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

    val uiPrefs = com.example.ui.theme.rememberUiPrefs()
    val reduceMotion = LocalAppThemeController.current.reduceMotionEnabled || !uiPrefs.transitionMotion
    var backProgress by remember { mutableFloatStateOf(0f) }
    var backSwipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }

    // Android 14 / 15 / 16 / 17 native Predictive Back gesture handling with live preview
    PredictiveBackHandler(enabled = nav.stack.isNotEmpty() || tab != CalmTab.TODAY) { progress: Flow<BackEventCompat> ->
        try {
            progress.collect { event ->
                backProgress = event.progress.coerceIn(0f, 1f)
                backSwipeEdge = event.swipeEdge
            }
            backProgress = 0f
            if (!nav.pop()) tabName = CalmTab.TODAY.name
        } catch (e: CancellationException) {
            backProgress = 0f
            throw e
        }
    }

    val top = nav.stack.lastOrNull()
    val immersive = top is Route.Lesson || top is Route.Quiz || top is Route.Flashcards
    val screen = ScreenKey(tab, top, nav.stack.size)
    // صفحه‌های با جدول، نقشه یا کتابخانه از تمام عرض تبلت و دسکتاپ بهره می‌برند.
    val allowFullWidth = top is Route.Tool && top.tool in setOf(
        ToolId.LIBRARY, ToolId.LABS, ToolId.ROADMAP, ToolId.PATH_100, ToolId.EXAM_ARCHIVE
    )

    // Android 16 / 17 mandatory large-screen adaptability (sw >= 600dp: tablets, foldables, desktop windowing)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavigationRail = maxWidth >= 600.dp
        val maxReadableWidth: Dp = if (allowFullWidth || !useNavigationRail) Dp.Unspecified else 920.dp

        // پس‌زمینهٔ تزئینی برداری (در صفحه‌های مطالعهٔ تمام‌صفحه برای تمرکز خاموش است).
        if (!immersive) {
            com.example.ui.calm.art.AppBackdrop(uiPrefs.backgroundStyle)
        }

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            // WindowInsets.safeDrawing covers status bar, nav bar, desktop caption bar, and display cutouts
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                if (!useNavigationRail) {
                    AnimatedVisibility(
                        visible = !immersive,
                        enter = if (reduceMotion) EnterTransition.None else slideInVertically(tween(220)) { it } + fadeIn(tween(220)),
                        exit = if (reduceMotion) ExitTransition.None else slideOutVertically(tween(180)) { it } + fadeOut(tween(180))
                    ) {
                        CalmBottomBar(selected = tab) { t ->
                            nav.clear()
                            tabName = t.name
                        }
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
                if (useNavigationRail && !immersive) {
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
                                val selected = t == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        nav.clear()
                                        tabName = t.name
                                    },
                                    icon = {
                                        com.example.ui.calm.art.NavGlyphIcon(
                                            glyph = t.glyph(),
                                            progress = if (selected) 1f else 0f,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = t.label,
                                            style = MaterialTheme.typography.labelMedium,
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

                val activeBackProgress = if (reduceMotion) 0f else backProgress
                val cornerRadius = (activeBackProgress * 24f).dp

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .graphicsLayer {
                            if (activeBackProgress > 0f) {
                                val scale = 1f - (activeBackProgress * 0.08f)
                                scaleX = scale
                                scaleY = scale
                                val direction = if (backSwipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f
                                translationX = direction * activeBackProgress * 36.dp.toPx()
                            }
                        }
                        .clip(RoundedCornerShape(cornerRadius)),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .then(
                                if (maxReadableWidth != Dp.Unspecified) {
                                    Modifier.widthIn(max = maxReadableWidth)
                                } else {
                                    Modifier
                                }
                            )
                            .fillMaxSize()
                    ) {
                        AnimatedContent(
                            targetState = screen,
                            contentKey = { it.key },
                            transitionSpec = {
                                if (reduceMotion) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    val enterSpec = tween<Float>(320, easing = FastOutSlowInEasing)
                                    val exitSpec = tween<Float>(200)
                                    val targetImmersive = targetState.route.let { it is Route.Lesson || it is Route.Quiz || it is Route.Flashcards }
                                    val initialImmersive = initialState.route.let { it is Route.Lesson || it is Route.Quiz || it is Route.Flashcards }
                                    when {
                                        // ورود به درس/آزمون: صفحه از پایین بالا می‌آید و بزرگ می‌شود (حس برگهٔ تمام‌صفحه).
                                        targetState.depth > initialState.depth && targetImmersive ->
                                            (slideInVertically(tween(360, easing = FastOutSlowInEasing)) { it / 8 } + scaleIn(enterSpec, initialScale = 0.96f) + fadeIn(enterSpec)) togetherWith
                                                (fadeOut(exitSpec) + scaleOut(exitSpec, targetScale = 0.98f))
                                        targetState.depth < initialState.depth && initialImmersive ->
                                            (fadeIn(enterSpec) + scaleIn(enterSpec, initialScale = 0.98f)) togetherWith
                                                (slideOutVertically(tween(260)) { it / 8 } + fadeOut(exitSpec))
                                        // جلو رفتن در RTL: محور مشترک افقی؛ صفحهٔ تازه از سمت چپ می‌آید.
                                        targetState.depth > initialState.depth ->
                                            (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { -it / 5 } + fadeIn(enterSpec)) togetherWith
                                                (slideOutHorizontally(tween(260)) { it / 12 } + fadeOut(exitSpec))
                                        targetState.depth < initialState.depth ->
                                            (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { it / 5 } + fadeIn(enterSpec)) togetherWith
                                                (slideOutHorizontally(tween(260)) { -it / 12 } + fadeOut(exitSpec))
                                        // تعویض تب: جهت لغزش بر اساس ترتیب تب‌ها (راست‌به‌چپ) + بزرگ‌نمایی ملایم.
                                        targetState.tab != initialState.tab -> {
                                            val forward = targetState.tab.ordinal > initialState.tab.ordinal
                                            val dir = if (forward) -1 else 1
                                            (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { dir * it / 10 } + fadeIn(enterSpec) + scaleIn(enterSpec, initialScale = 0.985f)) togetherWith
                                                (slideOutHorizontally(tween(220)) { -dir * it / 14 } + fadeOut(tween(160)))
                                        }
                                        else -> fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                                    }
                                }
                            },
                            label = "calmNav"
                        ) { s ->
                            val route = s.route
                            if (route == null) {
                                when (s.tab) {
                                    CalmTab.TODAY -> TodayScreen(viewModel, uiState, nav)
                                    CalmTab.TOOLS -> ToolsHubScreen(nav, asTab = true)
                                    CalmTab.SUBJECTS -> SubjectsScreen(uiState, nav)
                                    CalmTab.PRACTICE -> PracticeScreen(viewModel, uiState, nav)
                                    CalmTab.ME -> ProfileScreen(viewModel, uiState, nav, currentUserId)
                                }
                            } else {
                                RouteContent(
                                    route = route,
                                    viewModel = viewModel,
                                    uiState = uiState,
                                    nav = nav,
                                    currentUserId = currentUserId,
                                    userDisplayName = userDisplayName,
                                    onSelectTab = { t -> nav.clear(); tabName = t.name },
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

@Composable
private fun RouteContent(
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
        is Route.Lesson -> {
            val linkTitles = androidx.compose.runtime.remember(uiState.allLessons) { uiState.allLessons.associate { it.id to it.title } }
            val linker = androidx.compose.runtime.remember(linkTitles, nav) { LessonLinker(linkTitles) { id -> nav.push(Route.Lesson(id)) } }
            androidx.compose.runtime.CompositionLocalProvider(LocalLessonLinker provides linker) {
                LessonReaderScreen(com.example.data.LessonIdAliases.resolve(route.lessonId), viewModel, uiState, nav)
            }
        }
        is Route.Review -> ReviewScreen(viewModel, uiState, nav)
        is Route.Flashcards -> FlashcardScreen(route.subjectId, viewModel, uiState, nav)
        is Route.Quiz -> QuizScreen(route.subjectId, viewModel, uiState, nav)
        is Route.PickSubject -> PickSubjectScreen(route.forQuiz, uiState, nav)
        is Route.Saved -> SavedLessonsScreen(viewModel, uiState, nav)
        is Route.Tools -> ToolsHubScreen(nav, asTab = false)
        is Route.Tool -> ToolHost(route, viewModel, uiState, nav, currentUserId, userDisplayName, onSelectTab, onMessage)
    }
}
