package ir.konkur.planner.v13

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * v13 four tabs (the user «برنامه خیلی پیچیده و شلوغ شده»; «هیچ چیزی حذف نکن»): every v12 screen route is in exactly one hub
 * (درس‌ها / آزمون / تنظیمات) or is a tab itself, and is still a screen in the nav graph. Source scan (the hubs are Compose).
 */
class V13ReachabilityTest {
    private fun src(rel: String) = listOf(File("src/main/java/ir/konkur/planner/$rel"), File("app/src/main/java/ir/konkur/planner/$rel"),
        File("/workspace/work/kp4/app/app/src/main/java/ir/konkur/planner/$rel")).first { it.exists() }.readText()

    private val v12Routes = listOf("all_lessons", "report_day", "schedule", "school", "calc", "wake_bed", "notifications", "pause",
        "plan_settings", "study_style", "books", "report_week", "feasibility", "method_guide", "v7settings", "soldier", "nahaei", "exam_dates",
        "v6tools", "exclusions", "permissions", "quotes", "pdf", "style_n", "style_w", "appearance", "mastery", "blocked", "focus_settings",
        "usage", "advisor_hub", "backup", "widgets", "about", "llm",
        /* v12 tabs */ "plan", "calendar", "stats")

    @Test fun everyRouteInExactlyOneHubAndInTheNavGraph() {
        val hubs = src("ui/screens/V13Hubs.kt")
        val routes = Regex("HubEntry\\(\"([a-z_0-9]+)\"").findAll(hubs).map { it.groupValues[1] }.toList()
        // v15.1 (the user): «خروجی پی‌دی‌اف» and «خلاصه‌های صوتی» were removed on purpose — no hub entry, no route
        val removed = setOf("pdf", "voice")
        v12Routes.filter { it !in removed }.forEach { r -> assertEquals("route $r in exactly one hub entry", 1, routes.count { it == r }) }
        val nav = src("ui/MainActivity.kt")
        removed.forEach { r -> assertEquals("removed route $r", 0, routes.count { it == r }); assertFalse("removed route $r", nav.contains("composable(\"$r\")")) }
        routes.forEach { r -> assertTrue("route $r is a screen", nav.contains("composable(\"$r\")")) }
        assertTrue("four tabs", nav.contains("val TAB_ROUTES = setOf(\"today\", \"lessons\", \"tests\", \"settings\")"))
        assertTrue("old tab names still open", nav.contains("r == \"home\" -> \"today\"") && nav.contains("r == \"more\" -> \"settings\""))
        println("V13 hubs: ${routes.size} entries")
    }

    @Test fun noTruncatedTitlesInRowsWithTrailingActions() {
        // the row audit (tools/row_audit.py) must report 0 non-wrapping titles beside a trailing action
        val p = ProcessBuilder("python3", "/workspace/work/kp4/app/tools/row_audit.py", "/workspace/work/kp4/app/app/src/main/java/ir/konkur/planner/ui").redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText(); p.waitFor()
        println(out.lines().first())
        assertTrue(out, out.contains("non-wrapping titles: 0"))
    }
}
