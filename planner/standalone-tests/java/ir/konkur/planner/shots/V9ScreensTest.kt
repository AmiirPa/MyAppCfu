package ir.konkur.planner.shots

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.*
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.data.DayTime
import ir.konkur.planner.ui.MainViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * v9 row 50 (the user 2026-12-03 «too complex»): the REAL screens (Home, Plan, «بیشتر» / settings, plan settings) with the
 * real app, database and default plan, before and after the declutter, plus the new v9 parts (time left until bed,
 * «ثبت مشکوک» sheet and pill). PNGs in dist/v9-screens/screen_<phase>_<name>_<light|dark>.png
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = KonkurApp::class, qualifiers = "fa-w360dp-h780dp-xxhdpi", shadows = [FixVirtualDeviceManager::class])
class V9ScreensTest {
    /** "before" shots (v8 Home, mode panel) were rendered 2026-12-03 from the code before phase2; "after" = v9 */
    private val planPhase = PHASE
    private val app: KonkurApp get() = ApplicationProvider.getApplicationContext()
    private val out = File(System.getProperty("konkur.v9screens") ?: "/workspace/konkur/dist/v9-screens").also { it.mkdirs() }
    private fun dp(v: Float) = (v * app.resources.displayMetrics.density).toInt()

    /** bounded: a screen that keeps re-composing (ticking clock, endless animation) can't hang the run — at most
     *  [MAX_TASKS] main-looper tasks per step (the unbounded idleMainLooper hung 25 min on the old Home, 2026-12-03) */
    private fun settle(n: Int = 6) = repeat(n) {
        Thread.sleep(120)
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50))
        val lp = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        var k = 0
        while (!lp.isIdle && k++ < MAX_TASKS) lp.runOneTask()
        if (k >= MAX_TASKS) println("SETTLE cap reached (screen keeps scheduling work)")
    }

    private fun vm(): MainViewModel {
        runBlocking {
            val base = UserProfile.applyPreset(UserProfile(target = ir.konkur.engine.Target.BOTH, onboardingDone = true), Preset.SOLDIER_TEACHER)
            app.repo.prefs.setProfile(base)
            app.repo.replan()
        }
        settle(5)
        return MainViewModel(app)
    }

    private fun shot(name: String, dark: Boolean, hDp: Float = 780f, content: @androidx.compose.runtime.Composable () -> Unit) {
        RuntimeEnvironment.setQualifiers(if (dark) "+night" else "+notnight")
        val ctl = org.robolectric.Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        val act = ctl.get()
        val cv = androidx.compose.ui.platform.ComposeView(act)
        act.setContentView(cv)
        cv.setContent {
            ir.konkur.planner.ui.theme.KonkurTheme(theme = if (dark) "dark" else "light") {
                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                    androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) { content() }
                }
            }
        }
        settle(7)
        val v = act.window.decorView
        val w = dp(360f); val h = dp(hDp)
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)); v.layout(0, 0, w, h)
        settle(1)
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b); c.drawColor(if (dark) 0xFF101114.toInt() else Color.WHITE); v.draw(c)
        File(out, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        // a screen with an endless animation keeps scheduling frames: stop its composition BEFORE the next activity's
        // setup() idles the main looper (that idle hung 2026-12-03), then tear the activity down
        cv.disposeComposition()
        runCatching { ctl.pause().stop().destroy() }
    }

    @Test fun realScreens() {
        val vm = vm()
        val today = runBlocking { app.repo.db.blocks().range(app.repo.today(), app.repo.today()) }
        println("SCREENS today ${today.size} blocks, phase $planPhase")
        for (dark in listOf(false, true)) {
            val m = if (dark) "dark" else "light"
            shot("screen_suite_home_$m", dark) { ir.konkur.planner.ui.screens.HomeScreen(vm) {} }
            shot("screen_suite_plan_$m", dark) { ir.konkur.planner.ui.screens.PlanScreen(vm) {} }
            shot("screen_suite_settings_$m", dark, 1100f) { ir.konkur.planner.ui.screens.MoreScreen(vm) {} }
            shot("screen_after_plan_settings_$m", dark) { ir.konkur.planner.ui.screens.PlanSettingsScreen(vm) {} }
        }
        // v10: Home / Plan / «بیشتر» after-shots are V10Shots (screen_after_*); these are the suite copies
        assertTrue(File(out, "screen_suite_home_light.png").length() > 10_000)
    }

    /** row 55: the «محاسبات» screen shows exactly the engine's numbers of the stored plan; rows 53/53b + 54 screens */
    @Test fun calcSchoolAndNotes() {
        val vm = vm()
        val st = app.repo.meta().stats!!
        val lines = ir.konkur.planner.ui.screens.CalcLines.of(st)
        val byLabel = lines.associate { it.label to it.value }
        println("CALC ${lines.map { "${it.label}=${it.value}" }}")
        assertTrue(byLabel["وقت درس از امروز تا کنکور"] == Fa.hours(st.capacityMinutes))
        assertTrue(byLabel["چند دور کامل جا می‌شه"] == Fa.digits(st.passesFit))
        st.passShares.forEachIndexed { i, sh -> assertTrue(byLabel["دور ${Fa.digits(i + 1)}: چقدرش تا کنکور جا شده"] == ir.konkur.planner.ui.components.Pct.of(sh)) }
        if (st.onePassPerDay > 0) assertTrue(byLabel["برای یک دور کامل هر روز لازمه"] == Fa.duration(st.onePassPerDay))
        lines.forEach { l -> assertTrue("Persian only: $l", (l.label + l.value).none { it in '0'..'9' || it in 'a'..'z' || it in 'A'..'Z' || it == '(' }) }
        // row 55: the breakdown the screen shows is the engine's PlanBreakdown of this plan (PlanResult.breakdown), and the
        // planner's own PlanStats were filled from the same object
        val calc = app.repo.v5Summary()?.calc
        assertTrue("engine breakdown stored", calc != null)
        calc!!
        println("CALC_BD days=${calc.days} home=${calc.homeMinutes} inClass=${calc.inClassMinutes} cap=${calc.passCapacity} rev=${calc.reviewReserve} need=${calc.passNeed} fit=${calc.passesFit} perDay=${calc.perDayForPasses} subjects=${calc.pass1.size}")
        assertTrue(calc.passesFit == st.passesFit && calc.passesFitByFinals == st.passesFitByFinals && calc.perDayForPasses == st.perDayForPasses)
        val bl = ir.konkur.planner.ui.screens.CalcLines.breakdown(calc).associate { it.label to it.value }
        assertTrue(bl["وقت درس در خونه"] == Fa.hours(calc.homeMinutes) && bl["وقت برای دورها"] == Fa.hours(calc.passCapacity))
        calc.passNeed.forEachIndexed { i, m -> if (m > 0) assertTrue(bl["دور ${Fa.digits(i + 1)} لازم داره"] == Fa.hours(m)) }
        assertTrue(calc.pass1.isNotEmpty())
        calc.pass1.forEach { sub ->
            val sl = ir.konkur.planner.ui.screens.CalcLines.subject(sub)
            assertTrue(sl.last().value == Fa.duration(sub.total))
            assertTrue(sub.total == sub.readingMinutes + sub.videoMinutes + sub.foundationMinutes + sub.testMinutes + sub.analysisMinutes + sub.tashrihiMinutes + sub.otherMinutes)
            (sl + ir.konkur.planner.ui.screens.CalcLines.breakdown(calc)).forEach { l -> assertTrue("Persian only: $l", (l.label + l.value).none { it in '0'..'9' || it in 'a'..'z' || it in 'A'..'Z' || it == '(' }) }
        }
        calc.lines.forEach { assertTrue("no parentheses / Latin digits: $it", it.none { c -> c in '0'..'9' || c == '(' }) }
        val prof = runBlocking { app.repo.prefs.profileNow() }.copy(
            inClassMinutes = mapOf(0 to ir.konkur.engine.InClassSlot(60, 10 * 60, 11 * 60 + 30)),
            schoolTimetable = mapOf(1 to listOf(ir.konkur.engine.SchoolPeriod(7 * 60 + 30, 8 * 60 + 45, "ریاضی"), ir.konkur.engine.SchoolPeriod(9 * 60, 10 * 60 + 15, "ورزش", true))))
        for (dark in listOf(false, true)) {
            val m = if (dark) "dark" else "light"
            shot("screen_after_calc_$m", dark, 1600f) { ir.konkur.planner.ui.screens.CalcScreen(vm) {} }
            shot("screen_after_school_$m", dark, 900f) { androidx.compose.foundation.layout.Column(Modifier.padding(16.dp)) { ir.konkur.planner.ui.screens.SchoolContent(prof, {}) } }
            shot("v9_note_guide_$m", dark, 620f) {
                androidx.compose.foundation.layout.Column(Modifier.padding(16.dp)) {
                    ir.konkur.planner.ui.screens.NoteGuideCard(listOf(Portion("x", TaskKind.ANALYSIS, "arabic", "تحلیل تست‌ها", "", 20, 1.0)), startOpen = true)
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(6.dp))
                    ir.konkur.planner.ui.screens.NoteGuideCard(listOf(Portion("y", TaskKind.READ_TEXTBOOK, "arabic", "کتاب درسی", "", 40, 1.0)), startOpen = true)
                }
            }
            shot("v9_status_icons_$m", dark, 120f) {
                androidx.compose.foundation.layout.Row(Modifier.padding(16.dp)) {
                    for (st2 in listOf(BlockStatus.DONE, BlockStatus.PARTIAL, BlockStatus.MISSED)) {
                        ir.konkur.planner.ui.components.StatusGlyph(st2, 40.dp); androidx.compose.foundation.layout.Spacer(Modifier.padding(4.dp))
                        ir.konkur.planner.ui.components.StatusPill(when (st2) { BlockStatus.DONE -> "کامل"; BlockStatus.PARTIAL -> "ناقص"; else -> "نخواندم" }, androidx.compose.ui.graphics.Color(0xFF5B6CF0))
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(8.dp))
                    }
                }
            }
        }
    }

    /** row 45 wiring: Repository.replanFrom runs the ENGINE DayTime.replanFrom (no fallback event), today's new blocks start at
     *  or after «now», logged / started blocks are untouched */
    @Test fun replanFromUsesEngine() {
        vm()
        val repo = app.repo
        val now = 15 * 60 + 7
        val res = runBlocking { repo.replanFrom(now) }
        val day = repo.today()
        val today = runBlocking { repo.db.blocks().range(day, day) }
        val evs = runBlocking { repo.db.events().range(day - 1, day + 1) }
        println("REPLANFROM ${today.size} blocks today, lines ${res.warnings.take(2)}, events ${evs.filter { it.type == ir.konkur.planner.data.Ev.REPLAN }.map { it.value to it.extra }}")
        assertTrue("engine path failed", evs.none { it.type == ir.konkur.planner.data.Ev.REPLAN && it.value == -3 })
        val fresh = today.filter { it.status == BlockStatus.PENDING && it.actualStart == null && it.end > now }
        assertTrue("block before now: ${fresh.filter { it.start < now }.map { it.start }}", fresh.all { it.start >= now })
    }

    /** rows 42–45 parts with fixed, real-shaped data (planned blocks of a real evening) */
    @Test fun v9Parts() {
        val items = listOf(DayTime.Item(16 * 60, 17 * 60, false, true, "عربی یازدهم درس ۳، ص ۲۸ تا ۳۴"),
            DayTime.Item(17 * 60 + 10, 18 * 60, true, false, "تاریخ دهم درس ۲، ص ۱۲ تا ۱۸"),
            DayTime.Item(18 * 60 + 10, 19 * 60 + 40, true, false, "فارسی دوازدهم درس ۴، ص ۳۰ تا ۳۷"),
            DayTime.Item(20 * 60 + 30, 22 * 60, true, false, "۲۰ تست از عربی یازدهم درس ۳ با زمان‌سنج"))
        for (dark in listOf(false, true)) {
            val m = if (dark) "dark" else "light"
            shot("v9_timeleft_ok_$m", dark, 300f) { Column(Modifier.padding(12.dp)) { ir.konkur.planner.ui.screens.TimeLeftContent(items, 17 * 60 + 56, 23 * 60 + 15) {} } }
            shot("v9_timeleft_short_$m", dark, 330f) { Column(Modifier.padding(12.dp)) { ir.konkur.planner.ui.screens.TimeLeftContent(items, 18 * 60 + 20, 21 * 60) {} } }
            shot("v9_suspect_sheet_$m", dark, 520f) {
                ir.konkur.planner.ui.screens.SuspectContent("تاریخ دهم درس ۲، ص ۱۲ تا ۱۸", 120, 6, null, Modifier.padding(18.dp)) {}
            }
        }
    }

    companion object { const val PHASE = "after"; const val MAX_TASKS = 4000 }
}
