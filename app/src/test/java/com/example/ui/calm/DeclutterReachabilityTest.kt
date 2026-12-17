package com.example.ui.calm

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * declutter: every entry point of the old 5-tab layout (امروز · برنامه‌ی امروز · دروس · ابزارها · من) is still reachable
 * from the 4 tabs (امروز · درس‌ها · تمرین · من). Each case names the OLD door and walks the NEW one: it renders the new
 * host screen, presses the new control and checks the route that opens (or the callback that switches to امروز › برنامه).
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h3000dp-xhdpi")
class DeclutterReachabilityTest(private val look: AppLook, private val navMode: AppNavMode) {

    /*
     * «ظاهر و چیدمان»: همهٔ این درها زیر هر مدل ظاهر (آرام، فشرده، کارت بزرگ، فقط متن) و هر دو چیدمان
     * (تب‌های پایین / یک فهرست خانه) باز می‌شوند. هیچ مدلی چیزی را حذف یا پنهان نمی‌کند.
     */
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}-{1}")
        fun models(): List<Array<Any>> = listOf(
            arrayOf(AppLook.CALM, AppNavMode.TABS),
            arrayOf(AppLook.COMPACT, AppNavMode.HOME_LIST),
            arrayOf(AppLook.LARGE, AppNavMode.TABS),
            arrayOf(AppLook.TEXT_ONLY, AppNavMode.HOME_LIST),
            // visual-redesign: سه ظاهر تازه
            arrayOf(AppLook.PAGE, AppNavMode.TABS),
            arrayOf(AppLook.TILES, AppNavMode.HOME_LIST),
            arrayOf(AppLook.BOLD, AppNavMode.TABS),
            // looks-10: ظاهرهای مطالعه‌محور با رفتار ویژه (بی‌آیکون/بی‌کارت، همیشه تیره، تمرکز، تست‌زنی، AAA)
            arrayOf(AppLook.PLAIN, AppNavMode.TABS),
            arrayOf(AppLook.NIGHT_DIM, AppNavMode.HOME_LIST),
            arrayOf(AppLook.FOCUS, AppNavMode.TABS),
            arrayOf(AppLook.QUIZ, AppNavMode.HOME_LIST),
            arrayOf(AppLook.HIGH_CONTRAST, AppNavMode.TABS)
        )
    }

    private val appCtx: android.content.Context get() = androidx.test.core.app.ApplicationProvider.getApplicationContext()

    @Before
    fun applyModel() {
        AppLookState.updateLook(appCtx, look)
        AppLookState.updateNavMode(appCtx, navMode)
    }

    @After
    fun resetModel() {
        AppLookState.updateLook(appCtx, AppLook.CALM)
        AppLookState.updateNavMode(appCtx, AppNavMode.TABS)
    }

    private val homeList get() = navMode == AppNavMode.HOME_LIST

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val vm by lazy { KonkoorViewModel(null, null) }
    private val state by lazy {
        KonkoorUiState(
            allLessons = FlashcardAndQuizBank.allLessons,
            allFlashcards = FlashcardAndQuizBank.flashcards,
            allQuizQuestions = FlashcardAndQuizBank.quizQuestions
        )
    }

    private fun host(content: @Composable () -> Unit) {
        rule.setContent {
            MyApplicationTheme { CalmTheme { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() } } }
        }
        rule.waitForIdle()
    }

    private fun waitTag(tag: String, timeout: Long = 60_000) {
        rule.waitUntil(timeout) { rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun exists(tag: String) = rule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** press [tag] and expect [expected] on top of the back stack */
    private fun press(nav: CalmNavigator, tag: String, expected: Route) {
        waitTag(tag)
        nav.clear()
        rule.onNodeWithTag(tag, useUnmergedTree = true).apply { runCatching { performScrollTo() } }.performClick()
        rule.waitForIdle()
        assertEquals("door $tag", expected.key, nav.stack.lastOrNull()?.key)
    }

    /** مثل برنامهٔ واقعی: در «یک فهرست خانه» صفحهٔ تب داخل قاب «خانه» و با فهرست بخش‌ها روی «امروز». */
    private fun tabPage(tab: CalmTab, nav: CalmNavigator, segment: Int = TodaySegment.MINE, onSegment: (Int) -> Unit = {}) =
        host {
            androidx.compose.runtime.CompositionLocalProvider(LocalHomeSections provides (if (homeList) { t: CalmTab -> nav.selectTab(t) } else null)) {
                HomeListFrame(tab, enabled = homeList, onHome = { nav.selectTab(CalmTab.TODAY) }) {
                    CalmTabPage(tab, vm, state, nav, null, segment, onSegment)
                }
            }
        }

    // ── «ظاهر و چیدمان»: هر چهار بخش از چیدمان فعلی در دسترس است ──
    @Test
    fun everySectionReachable_inThisLayout() {
        val picked = mutableListOf<CalmTab>()
        if (homeList) {
            val nav = CalmNavigator().also { it.onTabSelect = { t -> picked += t } }
            tabPage(CalmTab.TODAY, nav)
            listOf(CalmTab.SUBJECTS, CalmTab.PRACTICE, CalmTab.ME).forEach { t ->
                val tag = "home_section_${t.name.lowercase()}"
                waitTag(tag)
                rule.onNodeWithTag(tag, useUnmergedTree = true).apply { runCatching { performScrollTo() } }.performClick()
                rule.waitForIdle()
                assertEquals(t, picked.lastOrNull())
            }
            // امروز › «برنامه» هم همان‌جاست
            assertTrue(exists("today_seg_plan"))
        } else {
            host { CalmBottomBar(selected = CalmTab.TODAY) { t -> picked += t } }
            CalmTab.entries.forEach { t ->
                val tag = "nav_tab_${t.name.lowercase()}"
                waitTag(tag)
                rule.onNodeWithTag(tag, useUnmergedTree = true).performClick()
                rule.waitForIdle()
            }
            assertEquals(listOf(CalmTab.SUBJECTS, CalmTab.PRACTICE, CalmTab.ME), picked.filter { it != CalmTab.TODAY })
        }
    }

    @Test
    fun homeList_everySectionHasHomeButton() {
        if (!homeList) return
        val picked = mutableListOf<CalmTab>()
        val nav = CalmNavigator().also { it.onTabSelect = { x -> picked += x } }
        var current by mutableStateOf(CalmTab.SUBJECTS)
        host {
            HomeListFrame(current, enabled = true, onHome = { nav.selectTab(CalmTab.TODAY) }) {
                CalmTabPage(current, vm, state, nav, null, TodaySegment.MINE) {}
            }
        }
        listOf(CalmTab.SUBJECTS, CalmTab.PRACTICE, CalmTab.ME).forEach { t ->
            rule.runOnUiThread { current = t }
            rule.waitForIdle()
            val tag = "home_back_${t.name.lowercase()}"
            waitTag(tag)
            picked.clear()
            rule.onNodeWithTag(tag, useUnmergedTree = true).performClick()
            rule.waitForIdle()
            assertEquals("home from $t", CalmTab.TODAY, picked.lastOrNull())
        }
    }

    // ── tabs ──
    @Test
    fun fourTabsInOrder() {
        assertEquals(listOf("امروز", "درس‌ها", "تمرین", "من"), CalmTab.entries.map { it.label })
    }

    // ── old tab «ابزارها» → «تمرین» ──
    @Test
    fun oldTools_practiceAndMemorize_areInPracticeTab() {
        val nav = CalmNavigator()
        tabPage(CalmTab.PRACTICE, nav)
        waitTag("practice_hero") // old tile «تمرین و آزمون» (Route.Practice) = the tab itself
        assertTrue(exists("practice_review_button"))
        press(nav, "today_memorizables_card", Route.Memorize(null)) // old tile «حفظ‌کردنی‌ها» + old Today card
    }

    @Test
    fun routePractice_stillOpens() {
        val nav = CalmNavigator()
        host { RouteContent(Route.Practice, vm, state, nav, null, null, {}, {}) }
        waitTag("practice_hero")
    }

    // ── old tab «ابزارها» › «برنامه‌ریزی و مسیر» → امروز › «مسیر و نقشهٔ راه» ──
    @Test
    fun oldTools_roadmapAndPaths_areInTodayPaths() {
        val nav = CalmNavigator()
        tabPage(CalmTab.TODAY, nav)
        press(nav, "today_paths_link", Route.Paths)
        press(nav, "today_header_progress_ring", Route.Tool(ToolId.PATH_100)) // old Today ring, unchanged
    }

    @Test
    fun pathsScreen_hasEveryOldPlanningDoor() {
        val nav = CalmNavigator()
        host { RouteContent(Route.Paths, vm, state, nav, null, null, {}, {}) }
        press(nav, "paths_roadmap", Route.Tool(ToolId.ROADMAP))
        press(nav, "paths_path100", Route.Tool(ToolId.PATH_100))
        press(nav, "paths_staged", Route.Tool(ToolId.STAGED_PATH))
        if (!com.example.planner.bridge.PlannerLaunch.available) {
            press(nav, "paths_daily", Route.Tool(ToolId.DAILY_PLAN)) // old «کارهای روزانه و تقویم» (below Android 8 only)
        }
    }

    // ── old tab «ابزارها» › «منابع و ابزارهای درسی» → درس‌ها › «کتابخانه» ──
    @Test
    fun oldTools_resources_areInSubjectsLibrary() {
        val nav = CalmNavigator()
        tabPage(CalmTab.SUBJECTS, nav)
        press(nav, "subjects_link_library", Route.Resources)
        press(nav, "subjects_link_progress", Route.Progress)
        press(nav, "subjects_link_saved", Route.Saved)
        press(nav, "foundations_entry", Route.Foundations)
        // last row of the long subject list: scroll the list to it first
        rule.onNodeWithTag("calm_subjects_screen").performScrollToNode(hasTestTag("optional_library_entry"))
        press(nav, "optional_library_entry", Route.OptionalLibrary(null))
    }

    @Test
    fun library_keepsEveryResourceDoor() {
        val nav = CalmNavigator()
        host { RouteContent(Route.Resources, vm, state, nav, null, null, {}, {}) }
        press(nav, "res_mnemonic_lab", Route.Tool(ToolId.LABS, "0"))
        press(nav, "res_jargon", Route.Tool(ToolId.JARGON, "all"))
        press(nav, "res_library", Route.Tool(ToolId.LIBRARY))
        press(nav, "res_all_lessons", Route.Tool(ToolId.ALL_LESSONS))
        press(nav, "res_staged_path", Route.Tool(ToolId.STAGED_PATH))
        press(nav, "res_labs", Route.Tool(ToolId.LABS))
        press(nav, "res_lexicon", Route.Tool(ToolId.LEXICON))
        press(nav, "res_history", Route.Tool(ToolId.HISTORY_VAULT))
    }

    // ── old tab «ابزارها» › «مشاوره و روش مطالعه» → من › «راهنما»; old Today «سطح شروع» → من ──
    @Test
    fun oldTools_counseling_andStartLevel_areInMe() {
        val nav = CalmNavigator()
        tabPage(CalmTab.ME, nav)
        press(nav, "profile_counseling_tile", Route.Tool(ToolId.COUNSELING))
        press(nav, "profile_saved_tile", Route.Saved)
        press(nav, "profile_progress_tile", Route.Tool(ToolId.PROGRESS_REPORT))
        press(nav, "profile_settings_tile", Route.Tool(ToolId.ADVANCED_SETTINGS))
        waitTag("profile_start_level")
        assertTrue(exists("start_level_from_zero"))
        assertTrue(exists("start_level_knows_basics"))
    }

    // ── old Today cards: summary stays, lists move to درس‌ها › پیشرفت ──
    @Test
    fun today_keepsSummary_andOneAllLink() {
        val nav = CalmNavigator()
        tabPage(CalmTab.TODAY, nav)
        waitTag("today_hero")
        waitTag("today_week_card")
        waitTag("today_next_lesson_card")
        assertTrue("per-subject list must not be on Today", !exists("today_subject_progress"))
        assertTrue("insights must not be on Today", !exists("today_insights"))
        assertTrue("memorize card moved to تمرین", !exists("today_memorizables_card"))
        press(nav, "today_all_link", Route.Progress)
    }

    @Test
    fun progressScreen_hasOldTodayLists() {
        val nav = CalmNavigator()
        host { RouteContent(Route.Progress, vm, state, nav, null, null, {}, {}) }
        waitTag("today_subject_progress")
        waitTag("today_insights")
    }

    // ── old tab «برنامه‌ی امروز» → امروز › «برنامه» ──
    @Test
    fun oldPlanTab_isTodayPlanSegment() {
        val nav = CalmNavigator()
        // the switch only reports the choice here (the planner itself is drawn in DeclutterTabsShotsTest)
        var seg = TodaySegment.MINE
        host { TodayTabScreen(vm, state, nav, TodaySegment.MINE) { seg = it } }
        waitTag("today_segment_switch")
        rule.onNodeWithTag("today_seg_plan", useUnmergedTree = true).performClick()
        rule.waitForIdle()
        assertEquals(TodaySegment.PLAN, seg)
    }

    @Test
    fun konkurTodayCard_opensPlanSegment_noTabJump() {
        var opened = 0
        host { KonkurTodayCard(emptyList(), onOpenLesson = {}, onOpenPlan = { opened++ }) }
        rule.onNodeWithTag("konkur_today_open", useUnmergedTree = true).performClick()
        rule.waitForIdle()
        assertEquals(1, opened)
    }

    @Test
    fun navigatorOpenPlan_usesPlanHandler() {
        val nav = CalmNavigator()
        var plan = 0
        var tab: CalmTab? = null
        nav.onPlanSelect = { plan++ }
        nav.onTabSelect = { tab = it }
        nav.openPlan()
        assertEquals(1, plan)
        assertEquals(null, tab)
        // without a plan handler it still lands on امروز
        val bare = CalmNavigator()
        bare.onTabSelect = { tab = it }
        bare.openPlan()
        assertEquals(CalmTab.TODAY, tab)
    }

    /** old callers of selectTab(PLAN): ToolHost PLANNER / DAILY_PLAN / PROGRESS_REPORT now call nav.openPlan() */
    private fun expectPlanRedirect(r: Route.Tool) {
        val nav = CalmNavigator()
        val plan = intArrayOf(0)
        nav.onPlanSelect = { plan[0]++ }
        nav.push(r)
        host { RouteContent(r, vm, state, nav, null, null, {}, {}) }
        rule.waitUntil(20_000) { plan[0] == 1 }
        com.example.planner.bridge.PlannerLaunch.consumeRoute()
    }

    @Test
    fun toolHost_planner_opensPlanSegment() = expectPlanRedirect(Route.Tool(ToolId.PLANNER))

    @Test
    fun toolHost_dailyPlan_opensPlanSegment() {
        if (com.example.planner.bridge.PlannerLaunch.available) expectPlanRedirect(Route.Tool(ToolId.DAILY_PLAN))
    }

    @Test
    fun toolHost_progressReport_opensPlanSegment() {
        if (com.example.planner.bridge.PlannerLaunch.available) expectPlanRedirect(Route.Tool(ToolId.PROGRESS_REPORT))
    }

    // ── every route (old and new) survives the back-stack string encoding ──
    @Test
    fun everyRouteEncodesAndDecodes() {
        val routes = buildList {
            add(Route.Subject("math")); add(Route.Chapter("math", "c1")); add(Route.Book("math", "G10")); add(Route.Lesson("x"))
            add(Route.Review); add(Route.Flashcards(null)); add(Route.Flashcards("math")); add(Route.Quiz(null)); add(Route.Quiz("arabic"))
            add(Route.PickSubject(true)); add(Route.PickSubject(false)); add(Route.Saved); add(Route.Practice); add(Route.Resources)
            add(Route.SubjectTools("math")); add(Route.Memorize(null)); add(Route.Memorize("math")); add(Route.LessonMemorize("x"))
            add(Route.MemoBook(null)); add(Route.MemoBook("math")); add(Route.Foundations); add(Route.OptionalLibrary(null))
            add(Route.OptionalLibrary("s")); add(Route.Progress); add(Route.Paths)
            add(Route.ZeroAcademy(null)); add(Route.ZeroAcademy("arooz"))
            ToolId.entries.forEach { add(Route.Tool(it)); add(Route.Tool(it, "a")) }
        }
        routes.forEach { r -> assertEquals(r, Route.decode(Route.encode(r))) }
    }
}
