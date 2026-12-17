package ir.konkur.planner.v10

import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.*
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.Prefs
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.Pct
import ir.konkur.planner.ui.screens.PlanModes
import ir.konkur.planner.ui.screens.PlanTotals
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.text.Bidi

/**
 * v10 (the user 2026-12-04 «گرافیکی‌تر، حالت‌های نمایش، ٪ درست»):
 *  1. the plan mode chosen with a real tap on the switcher is stored and read back by a fresh Prefs (and the app VM)
 *  2. every mode's minute total = the engine's own sum of its blocks for that day / week / month
 *  3. «٪» always sits on the same side of its number (bidi isolate), in the logical text AND in a real text layout
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = KonkurApp::class, qualifiers = "fa-w360dp-h780dp-xxhdpi", shadows = [ir.konkur.planner.shots.FixVirtualDeviceManager::class])
class V10GraphicsTest {
    private val app: KonkurApp get() = ApplicationProvider.getApplicationContext()

    private fun settle(n: Int = 6) = repeat(n) {
        Thread.sleep(80)
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50))
        val lp = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        var k = 0
        while (!lp.isIdle && k++ < 4000) lp.runOneTask()
    }

    private fun planned(): MainViewModel {
        runBlocking {
            val base = UserProfile.applyPreset(UserProfile(target = ir.konkur.engine.Target.BOTH, onboardingDone = true), Preset.SOLDIER_TEACHER)
            app.repo.prefs.setProfile(base)
            app.repo.replan()
        }
        settle(4)
        return MainViewModel(app)
    }

    /* ---------------------------------------------------------------- 1. mode switch persistence (real tap) */

    @Test fun modeSwitchTapIsRemembered() {
        val vm = MainViewModel(app)
        val ctl = org.robolectric.Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        val act = ctl.get()
        val cv = androidx.compose.ui.platform.ComposeView(act)
        act.setContentView(cv)
        cv.setContent {
            ir.konkur.planner.ui.theme.KonkurTheme(theme = "light") {
                // the same callback PlanScreen gives the switcher
                ir.konkur.planner.ui.screens.ModeSwitcher("list") { id -> vm.updateApp { it.copy(planView = id) } }
            }
        }
        settle(6)
        val root = act.window.decorView
        val w = (360 * app.resources.displayMetrics.density).toInt(); val h = (780 * app.resources.displayMetrics.density).toInt()
        root.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)); root.layout(0, 0, w, h)
        settle(2)
        val d = app.resources.displayMetrics.density
        val loc = IntArray(2); cv.getLocationInWindow(loc)
        val segW = (cv.width - 8 * d) / 4f
        // RTL: فهرست | روز | هفته | ماه from the right → «ماه» is the left-most segment, «روز» the third from the left
        fun tap(index: Int) {
            val x = loc[0] + 4 * d + segW * (3 - index) + segW / 2; val y = loc[1] + 28 * d
            val t = SystemClock.uptimeMillis()
            root.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, y, 0))
            root.dispatchTouchEvent(MotionEvent.obtain(t, t + 60, MotionEvent.ACTION_UP, x, y, 0))
            settle(6)
        }
        for ((i, id) in listOf(3 to "month", 2 to "week", 1 to "pager", 0 to "list")) {
            tap(i)
            val stored = runBlocking { Prefs(app).appNow().planView }
            println("MODE tap $i → stored $stored")
            assertEquals("tap on segment $i", id, stored)
            assertEquals(id, PlanModes.main(stored))
        }
        // a legacy list style stays a «فهرست» sub-style, never lost
        runBlocking { app.repo.prefs.updateApp { it.copy(planView = "cards") } }
        assertEquals("list", PlanModes.main(runBlocking { Prefs(app).appNow().planView }))
        assertEquals("cards", runBlocking { Prefs(app).appNow().planView })
        // every older view id is still reachable
        val all = (PlanModes.MAIN + PlanModes.LIST_STYLES).map { it.id }.toSet()
        listOf("list", "compact", "cards", "pager", "table", "vtimeline", "htimeline", "week", "day", "month").forEach { assertTrue(it, it in all) }
        cv.disposeComposition(); runCatching { ctl.pause().stop().destroy() }
    }

    /* ---------------------------------------------------------------- 2. totals == engine */

    @Test fun everyModeTotalEqualsTheEngine() {
        planned()
        val repo = app.repo
        val eng = repo.lastEngineBlocks
        assertTrue("engine produced blocks", eng.isNotEmpty())
        val today = repo.today()
        fun engDay(d: Long) = eng.filter { it.epochDay == d }.sumOf { it.end - it.start }
        fun engRange(a: Long, b: Long) = eng.filter { it.epochDay in a..b }.sumOf { it.end - it.start }
        var checked = 0
        // days after today (today may keep a block in progress), 3 weeks
        for (d in today + 1..today + 21) {
            val db = runBlocking { repo.db.blocks().range(d, d) }
            val e = engDay(d)
            assertEquals("day $d minutes (list / روز / home)", e, PlanTotals.dayMinutes(db))
            assertEquals("day $d line", "${Fa.digits(eng.count { it.epochDay == d })} جلسه، ${Fa.duration(e)}", PlanTotals.dayLine(db))
            // the week grid's column head and the month cell print the same per-day sum
            assertEquals(PlanTotals.cellMinutes(e), PlanTotals.cellMinutes(PlanTotals.byDay(db)[d] ?: 0))
            if (e > 0) checked++
        }
        val sat = PlanTotals.saturdayOf(today + 7)
        val wk = runBlocking { repo.db.blocks().range(sat, sat + 6) }
        assertEquals("week", engRange(sat, sat + 6), PlanTotals.dayMinutes(wk))
        assertEquals("week line", "این هفته ${Fa.duration(engRange(sat, sat + 6))}", PlanTotals.weekLine(wk))
        val j = JalaliDate.ofEpochDay(today + 35)
        val m0 = JalaliDate(j.year, j.month, 1).toEpochDay(); val m1 = m0 + Jalali.monthLength(j.year, j.month) - 1
        val mb = runBlocking { repo.db.blocks().range(m0, m1) }
        assertEquals("month", engRange(m0, m1), PlanTotals.dayMinutes(mb))
        assertEquals("month line", "این ماه ${Fa.duration(engRange(m0, m1))}", PlanTotals.monthLine(mb))
        println("TOTALS days with study checked $checked, week ${engRange(sat, sat + 6)}′, month ${engRange(m0, m1)}′")
        assertTrue("at least 10 study days compared", checked >= 10)
    }

    /* ---------------------------------------------------------------- 3. ٪ */

    /** visual order (left → right) of [s] in an RTL paragraph, bidi controls dropped */
    private fun visual(s: String): String {
        val b = Bidi(s, Bidi.DIRECTION_RIGHT_TO_LEFT)
        val n = b.runCount
        val lv = ByteArray(n) { b.getRunLevel(it).toByte() }
        val order = Array<Any>(n) { it }
        Bidi.reorderVisually(lv, 0, order, 0, n)
        return order.joinToString("") { o -> val i = o as Int; val r = s.substring(b.getRunStart(i), b.getRunLimit(i)); if (lv[i].toInt() and 1 == 1) r.reversed() else r }.let(Pct::plain)
    }

    @Test fun percentSignAlwaysOnTheSameSide() {
        val keep = Fa.englishDigits
        try {
            for (latin in listOf(false, true)) {
                Fa.englishDigits = latin
                val a = Pct.of(0.10); val b = Pct.of(0.9)
                val samples = listOf("$a، مانده $b", "مانده $b", "$a از برنامه", "امروز $a از برنامه، ${Fa.duration(45)}", "$a", "دور اول $a، دور دوم $b")
                for (s in samples) {
                    val v = visual(s)
                    // «٪» directly LEFT of every number: visual «٪۱۰», never «۱۰٪»
                    val digits = if (latin) "0-9" else "۰-۹"
                    assertTrue("«$s» → «$v»: a ٪ sits right of its digits", !Regex("[$digits]٪").containsMatchIn(v))
                    assertEquals("«$s» → «$v»", s.count { it == '٪' }, Regex("٪[$digits]").findAll(v).count())
                }
                // without the isolate the same line was mixed (the v9 bug, kept as proof)
                val raw = visual("${Fa.percent(0.1)}، مانده ${Fa.percent(0.9)}")
                assertTrue("raw v9 text is mixed: $raw", Regex("[0-9۰-۹]٪").containsMatchIn(raw) && Regex("٪[0-9۰-۹]").containsMatchIn(raw))
            }
        } finally { Fa.englishDigits = keep }
        // the same in a real Android text layout (minikin / ICU): the ٪ of «… مانده ۹۰٪» is drawn left of «۹۰»
        val tp = android.text.TextPaint(); tp.textSize = 40f
        tp.typeface = app.resources.getFont(ir.konkur.planner.R.font.vazirmatn_regular)
        for (s in listOf("${Pct.of(0.1)}، مانده ${Pct.of(0.9)}", "${Pct.of(0.1)} از برنامه")) {
            val l = android.text.StaticLayout.Builder.obtain(s, 0, s.length, tp, 2000).setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL).build()
            var i = s.indexOf('٪')
            while (i >= 0) {
                // the digit just before the ٪ in logical order
                var dgt = i - 1; while (dgt >= 0 && !s[dgt].isDigit()) dgt--
                val xp = l.getPrimaryHorizontal(i); val xd = l.getPrimaryHorizontal(dgt)
                println("LAYOUT «${Pct.plain(s)}» ٪@$i x=$xp digit@$dgt x=$xd")
                assertTrue("٪ left of its number in «${Pct.plain(s)}»", xp < xd)
                i = s.indexOf('٪', i + 1)
            }
        }
    }
}
