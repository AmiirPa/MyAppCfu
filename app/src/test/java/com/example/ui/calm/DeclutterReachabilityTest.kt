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
import androidx.compose.ui.test.onFirst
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
 * declutter + clean-ui: every entry point of the old layouts (امروز · برنامه‌ی امروز · دروس · ابزارها · من, then the
 * 4 tabs with امروز › «برنامه») is still reachable from the 5 tabs (امروز · برنامه‌ریز · درس‌ها · تمرین · من). Each case
 * names the OLD door and walks the NEW one: it renders the new host screen, opens the «بیشتر» fold when the door was
 * folded, presses the new control and checks the route that opens (or the callback that opens the «برنامه‌ریز» tab).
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

    /** v77: the Moalem28 look is every look without a skin except «فقط متن» (m28Look(): CALM, COMPACT, LARGE). */
    private val m28: Boolean get() = look.skin == null && look != AppLook.TEXT_ONLY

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

    /** clean-ui: open a «بیشتر» fold (its row is [tag]); the folded doors must not be drawn before it opens */
    private fun openFold(tag: String, folded: String? = null) {
        waitTag(tag)
        if (folded != null) assertTrue("$folded must be folded behind $tag", !exists(folded))
        rule.onNodeWithTag(tag, useUnmergedTree = true).apply { runCatching { performScrollTo() } }.performClick()
        rule.waitForIdle()
    }

    /** press [tag] and expect [expected] on top of the back stack */
    private fun press(nav: CalmNavigator, tag: String, expected: Route) {
        // v77: a door further down a lazy list (Moalem28 «بیشتر» grid) is composed only once scrolled to
        if (!exists(tag)) runCatching { rule.onAllNodes(androidx.compose.ui.test.hasScrollAction()).onFirst().performScrollToNode(hasTestTag(tag)) }
        waitTag(tag)
        nav.clear()
        rule.onNodeWithTag(tag, useUnmergedTree = true).apply { runCatching { performScrollTo() } }.performClick()
        rule.waitForIdle()
        assertEquals("door $tag", expected.key, nav.stack.lastOrNull()?.key)
    }

    /** مثل برنامهٔ واقعی: در «یک فهرست خانه» صفحهٔ تب داخل قاب «خانه» و با فهرست بخش‌ها روی «امروز». */
    private fun tabPage(tab: CalmTab, nav: CalmNavigator, isCurrentPage: Boolean = true) =
        host {
            androidx.compose.runtime.CompositionLocalProvider(LocalHomeSections provides (if (homeList) { t: CalmTab -> nav.selectTab(t) } else null)) {
                HomeListFrame(tab, enabled = homeList, onHome = { nav.selectTab(CalmTab.TODAY) }) {
                    CalmTabPage(tab, vm, state, nav, null, isCurrentPage)
                }
            }
        }

    // ── «ظاهر و چیدمان»: هر پنج بخش از چیدمان فعلی در دسترس است ──
    @Test
    fun everySectionReachable_inThisLayout() {
        val picked = mutableListOf<CalmTab>()
        if (homeList) {
            val nav = CalmNavigator().also { it.onTabSelect = { t -> picked += t } }
            tabPage(CalmTab.TODAY, nav)
            listOf(CalmTab.PLANNER, CalmTab.SUBJECTS, CalmTab.PRACTICE, CalmTab.ME).forEach { t ->
                val tag = "home_section_${t.name.lowercase()}"
                waitTag(tag)
                rule.onNodeWithTag(tag, useUnmergedTree = true).apply { runCatching { performScrollTo() } }.performClick()
                rule.waitForIdle()
                assertEquals(t, picked.lastOrNull())
            }
        } else {
            host { CalmBottomBar(selected = CalmTab.TODAY) { t -> picked += t } }
            // v77: the Moalem28 bar has Moalem28's four tabs (خانه، درسنامه، آزمون، بیشتر); the planner is the home «برنامه»
            // tile / «بیشتر › پلنر مطالعه» (today_plannerLink_opensPlannerTab)
            val tabs = if (m28) M28_TABS else CalmTab.entries
            tabs.forEach { t ->
                val tag = "nav_tab_${t.name.lowercase()}"
                waitTag(tag)
                rule.onNodeWithTag(tag, useUnmergedTree = true).performClick()
                rule.waitForIdle()
            }
            assertEquals(tabs.filter { it != CalmTab.TODAY }, picked.filter { it != CalmTab.TODAY })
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
                // the planner tab is drawn as not-yet-visited (the planner module cannot start under Robolectric)
                CalmTabPage(current, vm, state, nav, null, isCurrentPage = current != CalmTab.PLANNER)
            }
        }
        listOf(CalmTab.PLANNER, CalmTab.SUBJECTS, CalmTab.PRACTICE, CalmTab.ME).forEach { t ->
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
    fun fiveTabsInOrder() {
        assertEquals(listOf("امروز", "برنامه‌ریز", "درس‌ها", "تمرین", "من"), CalmTab.entries.map { it.label })
    }

    // ── old tab «ابزارها» → «تمرین» ──
    @Test
    fun oldTools_practiceAndMemorize_areInPracticeTab() {
        val nav = CalmNavigator()
        tabPage(CalmTab.PRACTICE, nav)
        waitTag("practice_hero") // old tile «تمرین و آزمون» (Route.Practice) = the tab itself
        if (m28) {
            // v77: Moalem28 QuizHomeScreen — «ادوار» card on the tab; «مرور امروز» only when reviews are due (Moalem28's
            // «سؤال‌های غلط من» rule); flashcards / memorize / diagnostic are «بیشتر» doors in Moalem28's MoreScreen
            // (those doors are pressed in oldTools_counseling_andStartLevel_areInMe)
            press(nav, "practice_exam", Route.Tool(ToolId.EXAM_ARCHIVE))
            return
        }
        assertTrue(exists("practice_review_button"))
        press(nav, "practice_quiz", Route.PickSubject(forQuiz = true))
        press(nav, "practice_flash", Route.PickSubject(forQuiz = false))
        press(nav, "practice_exam", Route.Tool(ToolId.EXAM_ARCHIVE))
        press(nav, "practice_memo_row", Route.Memorize(null)) // clean-ui: visible «حفظ‌کردنی‌ها» row
        // clean-ui: «سنجش سطح» and the full memorizables card are behind «بیشتر»
        openFold("practice_more_fold", folded = "practice_diag")
        press(nav, "practice_diag", Route.Tool(ToolId.DIAGNOSTIC))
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
        if (m28) {
            // v77: Moalem28 home — the countdown card opens «مسیر ۱۰۰ درصد»; «مسیر و نقشهٔ راه» is a «بیشتر» door
            tabPage(CalmTab.TODAY, nav)
            // (the «بیشتر» door is pressed in oldTools_counseling_andStartLevel_areInMe)
            press(nav, "m28_countdown_card", Route.Tool(ToolId.PATH_100))
            return
        }
        tabPage(CalmTab.TODAY, nav)
        openFold("today_more_fold", folded = "today_paths_link")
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
        // the shared «کتابخانه و منابع مشترک» card is the last item of the long subject list: scroll to it first
        rule.onNodeWithTag("calm_subjects_screen").performScrollToNode(hasTestTag("foundations_entry"))
        press(nav, "foundations_entry", Route.Foundations)
        press(nav, "subjects_link_library", Route.Resources)
        press(nav, "optional_library_entry", Route.OptionalLibrary(null))
    }

    @Test
    fun library_keepsEveryResourceDoor() {
        val nav = CalmNavigator()
        if (m28) {
            // v77: «منابع» is Moalem28 BooksScreen; the library tools are «بیشتر» doors (all lessons = home «دروس» tile)
            tabPage(CalmTab.ME, nav)
            press(nav, "res_library", Route.Tool(ToolId.LIBRARY))
            press(nav, "res_labs", Route.Tool(ToolId.LABS))
            press(nav, "res_jargon", Route.Tool(ToolId.JARGON, "all"))
            press(nav, "res_lexicon", Route.Tool(ToolId.LEXICON))
            press(nav, "res_history", Route.Tool(ToolId.HISTORY_VAULT))
            return
        }
        host { RouteContent(Route.Resources, vm, state, nav, null, null, {}, {}) }
        press(nav, "res_library", Route.Tool(ToolId.LIBRARY))
        press(nav, "res_all_lessons", Route.Tool(ToolId.ALL_LESSONS))
        press(nav, "res_labs", Route.Tool(ToolId.LABS))
        press(nav, "res_jargon", Route.Tool(ToolId.JARGON, "all"))
        press(nav, "res_lexicon", Route.Tool(ToolId.LEXICON))
        press(nav, "res_history", Route.Tool(ToolId.HISTORY_VAULT))
    }

    // ── old tab «ابزارها» › «مشاوره و روش مطالعه» → من › «راهنما»; old Today «سطح شروع» → من ──
    @Test
    fun oldTools_counseling_andStartLevel_areInMe() {
        val nav = CalmNavigator()
        tabPage(CalmTab.ME, nav)
        if (m28) {
            // v77: Moalem28 MoreScreen — every door is one visible FancyCard (no «بیشتر» fold); same doors, same routes
            press(nav, "profile_saved_tile", Route.Saved)
            press(nav, "profile_all_progress_tile", Route.Progress)
            press(nav, "profile_progress_tile", Route.Tool(ToolId.PROGRESS_REPORT))
            press(nav, "profile_settings_tile", Route.Tool(ToolId.ADVANCED_SETTINGS))
            press(nav, "profile_app_guide_tile", Route.AppGuide)
            press(nav, "profile_counseling_tile", Route.Tool(ToolId.COUNSELING))
            press(nav, "practice_flash", Route.PickSubject(forQuiz = false))
            press(nav, "practice_memo_row", Route.Memorize(null))
            press(nav, "practice_diag", Route.Tool(ToolId.DIAGNOSTIC))
            press(nav, "today_paths_link", Route.Paths)
            assertTrue("start level lives only inside Settings", !exists("profile_start_level"))
            return
        }
        // clean-ui: visible group = تنظیمات, نشان‌شده‌ها, گزارش پیشرفت
        press(nav, "profile_saved_tile", Route.Saved)
        press(nav, "profile_all_progress_tile", Route.Progress)
        press(nav, "profile_progress_tile", Route.Tool(ToolId.PROGRESS_REPORT))
        press(nav, "profile_settings_tile", Route.Tool(ToolId.ADVANCED_SETTINGS))
        assertTrue("start level lives only inside Settings", !exists("profile_start_level"))
        // behind «بیشتر»: stats, راهنمای برنامه, مشاوره
        openFold("profile_more_fold", folded = "profile_counseling_tile")
        waitTag("profile_hero")
        press(nav, "profile_app_guide_tile", Route.AppGuide)
        press(nav, "profile_counseling_tile", Route.Tool(ToolId.COUNSELING))
    }

    // ── old Today cards: summary stays, progress lives exclusively in «من» ──
    @Test
    fun today_keepsSummary_andOneAllLink() {
        val nav = CalmNavigator()
        tabPage(CalmTab.TODAY, nav)
        if (m28) {
            // v77: in the Moalem28 look «خانه» is Moalem28 HomeScreen — countdown card, one «برنامه» tile (the link to the
            // planner tab), no per-subject list / insights / memorize card; «مسیر و نقشهٔ راه» is a «بیشتر» door
            waitTag("m28_countdown_card")
            waitTag("m28_tile_plan")
            assertTrue("per-subject list must not be on Today", !exists("today_subject_progress"))
            assertTrue("insights must not be on Today", !exists("today_insights"))
            assertTrue("memorize card moved to تمرین", !exists("today_memorizables_card"))
            return
        }
        waitTag("today_next_lesson_card")
        // clean-ui: today's plan card, or one link to the «برنامه‌ریز» tab (v68 declutter, m28 look: the «برنامه» tile is
        // that link; the plan card itself sits behind «بیشتر»)
        assertTrue(exists("konkur_today_card") || exists("today_plan_card") || exists("today_planner_link") || exists("m28_tile_plan"))
        openFold("today_more_fold", folded = "today_week_card")
        waitTag("today_hero")
        waitTag("today_countdown")
        waitTag("today_week_card")
        assertTrue("per-subject list must not be on Today", !exists("today_subject_progress"))
        assertTrue("insights must not be on Today", !exists("today_insights"))
        assertTrue("memorize card moved to تمرین", !exists("today_memorizables_card"))
        press(nav, "today_paths_link", Route.Paths)
    }

    @Test
    fun progressScreen_hasOldTodayLists() {
        val nav = CalmNavigator()
        host { RouteContent(Route.Progress, vm, state, nav, null, null, {}, {}) }
        if (m28) {
            // v75/v76: in the Moalem28 look «پیشرفت» is Moalem28 DomainsScreen (per-subject progress per domain)
            waitTag("m28_domains_screen")
            return
        }
        waitTag("today_subject_progress")
        waitTag("today_insights")
    }

    // ── old tab «برنامه‌ی امروز» / امروز › «برنامه» → tab «برنامه‌ریز» ──
    @Test
    fun oldPlanTab_isPlannerTab() {
        val nav = CalmNavigator()
        // not yet visited: only the frame (the planner module itself is opened on emulators by ScreensSweepTest)
        tabPage(CalmTab.PLANNER, nav, isCurrentPage = false)
        waitTag("planner_tab")
        assertTrue("planner is built only once the tab was visited", !exists("smart_planner_roadmap_screen"))
    }

    @Test
    fun plannerTab_notificationsOffRow_onlyWhenOff() {
        val app = appCtx as android.app.Application
        org.robolectric.Shadows.shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        val nm = app.getSystemService(android.app.NotificationManager::class.java)
        org.robolectric.Shadows.shadowOf(nm).setNotificationsEnabled(true)
        var on by mutableStateOf(true)
        host { androidx.compose.runtime.key(on) { PlannerTabScreen(vm, state, CalmNavigator(), isCurrentPage = false) } }
        waitTag("planner_tab")
        assertTrue("no row while notifications are on", !exists("planner_notif_off"))
        org.robolectric.Shadows.shadowOf(nm).setNotificationsEnabled(false)
        rule.runOnUiThread { on = false }
        rule.waitForIdle()
        if (com.example.planner.bridge.PlannerLaunch.available) {
            // Android 8+: the Konkur planner shows its own «اعلان‌های برنامه نمی‌رسد» card (PermissionCard) on its Today
            // screen, so the tab adds no second notifications-off prompt
            assertTrue("one notifications-off prompt only", !exists("planner_notif_off"))
        } else {
            waitTag("planner_notif_off")
        }
        org.robolectric.Shadows.shadowOf(nm).setNotificationsEnabled(true)
    }

    @Test
    fun today_plannerLink_opensPlannerTab() {
        val nav = CalmNavigator()
        var opened = 0
        nav.onPlanSelect = { opened++ }
        tabPage(CalmTab.TODAY, nav)
        if (m28) {
            // v77: Moalem28 home — the «برنامه» quick tile opens the planner tab (nav.openPlan)
            waitTag("m28_tile_plan")
            rule.onNodeWithTag("m28_tile_plan", useUnmergedTree = true).apply { runCatching { performScrollTo() } }.performClick()
            rule.waitForIdle()
            assertEquals(1, opened)
            return
        }
        waitTag("today_next_lesson_card")
        if (exists("today_planner_link")) {
            rule.onNodeWithTag("today_planner_link", useUnmergedTree = true).apply { runCatching { performScrollTo() } }.performClick()
            rule.waitForIdle()
            assertEquals(1, opened)
        }
    }

    @Test
    fun settings_everyLookReachable_mainSixVisible() {
        val nav = CalmNavigator()
        host { CalmSettingsScreen(nav) }
        if (m28) {
            // v76: Moalem28 settings order — no closed appearance group; the look models are the «مدل ظاهر و چیدمان» card
            waitTag("settings_group_appearance")
            runCatching { rule.onAllNodes(androidx.compose.ui.test.hasScrollAction()).onFirst().performScrollToNode(androidx.compose.ui.test.hasTestTag("look_calm")) }
            rule.waitForIdle()
        } else {
            // «ظاهر، رنگ و حرکت» is a closed group at first: open it
            openFold("settings_group_appearance")
            waitTag("look_preview")
        }
        waitTag("look_calm")
        val shown = MAIN_LOOKS + look
        shown.forEach { l -> assertTrue("look ${l.name} visible", exists("look_${l.name.lowercase()}")) }
        val folded = AppLook.entries.filter { it !in shown }
        folded.forEach { l -> assertTrue("look ${l.name} folded", !exists("look_${l.name.lowercase()}")) }
        openFold("look_more_fold")
        AppLook.entries.forEach { l -> assertTrue("look ${l.name} reachable", exists("look_${l.name.lowercase()}")) }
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
        // without a plan handler it lands on the «برنامه‌ریز» tab
        val bare = CalmNavigator()
        bare.onTabSelect = { tab = it }
        bare.openPlan()
        assertEquals(CalmTab.PLANNER, tab)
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
