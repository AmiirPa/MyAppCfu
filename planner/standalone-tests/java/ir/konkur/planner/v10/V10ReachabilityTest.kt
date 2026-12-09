package ir.konkur.planner.v10

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * v10 (the user 2026-12-04 «از شلوغی کم کن، هیچ چیزی حذف نکن»): every feature / info item of v9 is still reachable after
 * the declutter. Checklist with the place each item lives now: /workspace/konkur/notes/v10_reachability.md.
 * Checks: (1) the 34 «بیشتر» routes of v9 are each in exactly one section and still a screen in the nav graph;
 * (2) every Home card of v9 is still composed by HomeScreen (now under the hero, the time-left fold or a «بیشتر» tab);
 * (3) every plan view of v9 is a mode or a list style; (4) every stats chart title of v9 is still on the stats screen.
 * v13 (four tabs «امروز / درس‌ها / آزمون / تنظیمات»): the «بیشتر» menu is gone — its 34 routes now live in the three hubs
 * ([ir.konkur.planner.ui.screens.V13Menu], source-scanned so it also runs without Compose on the classpath); Home's
 * «بیشتر» fold has two segments («یادآوری» / «ابزار»), the former «امروز» items are composed inside them.
 */
class V10ReachabilityTest {
    private fun src(rel: String): String = listOf(File("src/main/java/ir/konkur/planner/$rel"), File("app/src/main/java/ir/konkur/planner/$rel"),
        File("/workspace/work/kp4/app/app/src/main/java/ir/konkur/planner/$rel"), File("/workspace/konkur/app/app/src/main/java/ir/konkur/planner/$rel")).first { it.exists() }.readText()

    private val v9MoreRoutes = listOf("all_lessons", "report_day", "schedule", "school", "calc", "wake_bed", "notifications", "pause",
        "plan_settings", "study_style", "books", "report_week", "feasibility", "method_guide", "v7settings", "soldier", "nahaei", "exam_dates",
        "v6tools", "exclusions", "permissions", "quotes", "pdf", "style_n", "style_w", "appearance", "mastery", "blocked", "focus_settings",
        "usage", "advisor_hub", "backup", "widgets", "about")

    @Test fun moreRoutesAllReachable() {
        // v13: the hubs of the four tabs hold every former «بیشتر» route
        val hubs = src("ui/screens/V13Hubs.kt")
        val routes = Regex("HubEntry\\(\"([a-z_0-9]+)\"").findAll(hubs).map { it.groupValues[1] }.toList()
        assertEquals("v9 had 34 items", 34, v9MoreRoutes.size)
        // v15.1 (the user): «خروجی پی‌دی‌اف» removed on purpose (code kept, no entry point)
        val removed = setOf("pdf")
        v9MoreRoutes.filter { it !in removed }.forEach { r -> assertEquals("route $r in exactly one hub entry", 1, routes.count { it == r }) }
        assertTrue("nothing else lost", routes.toSet().containsAll(v9MoreRoutes - removed))
        removed.forEach { r -> assertEquals("removed $r", 0, routes.count { it == r }) }
        val nav = src("ui/MainActivity.kt")
        routes.forEach { r -> assertTrue("route $r still a screen", nav.contains("composable(\"$r\")")) }
        assertTrue("four tabs", nav.contains("val TAB_ROUTES = setOf(\"today\", \"lessons\", \"tests\", \"settings\")"))
        println("V10→V13 hubs: ${routes.size} entries")
    }

    @Test fun homeCardsStillComposed() {
        val home = src("ui/screens/HomeScreen.kt")
        val v9Home = mapOf(
            "NowNextCard(" to "hero card (top)", "NextAfterCard(" to "under the hero", "TimeLeftFold(" to "one-line fold → TimeLeftContent",
            "TimeLeftContent(" to "inside the fold", "CompactClock(" to "بیشتر › ابزار", "SleepRules.WARNING" to "بیشتر › یادآوری",
            "CheckInCards(" to "بیشتر › یادآوری", "HonestCard(" to "بیشتر › یادآوری", "TodayRow(" to "بیشتر › امروز",
            "DayModeBar(" to "بیشتر › امروز", "PauseRow(" to "بیشتر › یادآوری", "BacklogCards(" to "بیشتر › یادآوری",
            "TodayProgress(" to "بیشتر › امروز", "\"قدم بعدی\"" to "بیشتر › یادآوری", "QuoteCard(" to "بیشتر › ابزار",
            "QuickActions(" to "بیشتر › ابزار", "CountdownCard(" to "بیشتر › ابزار", "DayAdjustDialog(" to "ابزار › وقت امروز",
            "LogSheet(" to "tap a block", "go(\"blocked\")" to "bell in the header")
        v9Home.forEach { (k, where) -> assertTrue("Home item $k ($where)", home.contains(k)) }
        // v13: Home's «بیشتر» fold has two segments; the former «امروز» items are composed inside them
        listOf("\"notes\"", "\"tools\"").forEach { assertTrue(home.contains(it)) }
    }

    @Test fun planViewsAllReachable() {
        // source scan of PlanModes.MAIN + LIST_STYLES (Mode("id", …)) so the test runs without Compose on the classpath
        val ids = Regex("Mode\\(\"([a-z]+)\"").findAll(src("ui/screens/PlanModes.kt")).map { it.groupValues[1] }.toSet()
        // v9 MODES: list, compact, cards, pager, table, vtimeline, htimeline, week
        listOf("list", "compact", "cards", "pager", "table", "vtimeline", "htimeline", "week").forEach { assertTrue("v9 view $it", it in ids) }
        listOf("day", "month").forEach { assertTrue("new v10 mode $it", it in ids) }
        val plan = src("ui/screens/PlanScreen.kt")
        listOf("TableView(", "VerticalTimeline(", "HorizontalTimeline(", "CompactList(", "CardsGrid(", "LessonPager(", "DayTimeline(",
            "WeekModeView(", "MonthModeView(", "ReviewsSection(", "JalaliDatePickerDialog(", "LogSheet(").forEach { assertTrue("Plan $it", plan.contains(it)) }
        assertFalse("v15.1: no PDF button on the plan", plan.contains("go(\"pdf\")"))
    }

    @Test fun statsChartsAllThere() {
        val st = src("ui/screens/StatsScreen.kt")
        listOf("ساعت مطالعه: برنامه در برابر انجام‌شده", "صفحه‌های خوانده‌شده", "تست‌ها", "درصد تست هر درس (با نمره‌ی منفی)", "انجام برنامه‌ی هر درس",
            "استفاده از گوشی", "هشدار عملکرد ضعیف", "زنجیره", "روز تا کنکور", "go(\"usage\")",
            // v10 additions
            "دور اول هر درس تا خرداد", "دقیقه‌های مطالعه در هفته", "روند درصد تست‌های درس", "دور اول تا کنکور", "برنامه‌ی امروز").forEach { assertTrue("Stats «$it»", st.contains(it)) }
    }
}
