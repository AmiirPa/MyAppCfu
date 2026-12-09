package ir.konkur.planner.shots

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.*
import ir.konkur.planner.R
import ir.konkur.planner.art.ArtStyle
import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.widget.W4
import ir.konkur.planner.widget.W4Kind
import ir.konkur.planner.widget.W4Snap
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * v9 rows 46–49: every widget at 2×1, 2×2, 4×1, 4×2, 4×3, 4×4, 5×5, light + dark, with the app font drawn into the widget
 * text (Vazirmatn bitmaps, Persian digits) and real numbers of a real day of the default plan. Two cell geometries:
 * a roomy one (Pixel / One UI phone, PNG sheets dist/v9-screens/widgets_<w>x<h>_<light|dark>.png) and a narrow one
 * (small phone, dense launcher grid) — in both, no content may run past the widget's bottom edge (clipping) at any size.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "fa-w411dp-h891dp-xxhdpi", shadows = [FixVirtualDeviceManager::class])
class V9WidgetShots {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val out = File(System.getProperty("konkur.v9screens") ?: "/workspace/konkur/dist/v9-screens").also { it.mkdirs() }
    private fun dp(v: Float) = (v * ctx.resources.displayMetrics.density).toInt()
    private val now = System.currentTimeMillis()

    private fun raw(n: String): String? = listOf(File("data/$n"), File("app/data/$n"), File("/workspace/konkur/app/app/data/$n")).firstOrNull { it.exists() }?.readText()
    private val data: StudyData by lazy {
        StudyDataLoader.load(raw("books.json"), raw("exam.json"), raw("holidays.json"), raw("methodology.json"), raw("exclusions.json"), raw("standards.json"),
            raw("strategy.json"), raw("strategy_v4.json"), raw("strategy_v5.json"), raw("levels.json"), raw("prereqs.json"), raw("rampup.json"), raw("prereqs_audit.json"))
    }
    private val start = JalaliDate(1405, 9, 9).toEpochDay()
    private val plan: PlanResult by lazy {
        val base = UserProfile.applyPreset(UserProfile(target = ir.konkur.engine.Target.BOTH, onboardingDone = true), Preset.SOLDIER_TEACHER)
        Planner(data).plan(PlanInput(base.copy(levels = data.subjects.associate { it.id to Level.WEAK }), PlanSettings(), start))
    }

    private fun snap(): W4Snap {
        val day = plan.blocks.first { it.epochDay > start + 14 && !it.optional }.epochDay
        val todays = plan.blocks.filter { it.epochDay == day && !it.optional }
        val planned = todays.sumOf { it.minutes }
        val half = (todays.size + 1) / 2
        val done = todays.take(half).sumOf { it.minutes }
        val tests = todays.flatMap { it.portions }.sumOf { it.tests ?: 0 }
        val col = 0xFF5B6CF0.toInt()
        val rows = todays.mapIndexed { i, b -> W4Snap.Row(i.toLong(), b.start, b.end, Fa.range(b.start, b.end), V7Titles.title(b), V7Titles.detail(b), ir.konkur.planner.ui.theme.subjectArgb(b.subjectId),
            state = if (i == 1) 3 else if (i < half) 1 else if (i == half) 4 else 0, isNext = i == half, unreported = i == 1) }
        val nx = todays[half % todays.size]
        val next = W4Snap.Next(9, V7Titles.title(nx), Fa.range(nx.start, nx.end), V7Titles.detail(nx), "۲۵ دقیقه", col, false, false, now, now + nx.minutes * 60_000L, totalMin = nx.minutes)
        // subject shares: the real share of pass-1 minutes per subject in this plan (no invented numbers)
        val bySubj = plan.blocks.filter { it.subjectId != null && it.pass == 1 }.groupBy { it.subjectId!! }.mapValues { e -> e.value.sumOf { it.minutes } }
        val before = plan.blocks.filter { it.subjectId != null && it.pass == 1 && it.epochDay <= day }.groupBy { it.subjectId!! }.mapValues { e -> e.value.sumOf { it.minutes } }
        val subs = data.subjects.filter { bySubj.containsKey(it.id) }.take(6).map { s -> W4Snap.Subj(s.id, Fa.text(s.title), Fa.text(s.title).take(6),
            ((before[s.id] ?: 0).toFloat() / (bySubj[s.id] ?: 1)).coerceIn(0f, 1f), ir.konkur.planner.ui.theme.subjectArgb(s.id)) }
        val weekDays = (0..6).map { d -> plan.blocks.filter { it.epochDay == day - 6 + d && !it.optional }.sumOf { it.minutes } }
        val tomorrow = plan.blocks.filter { it.epochDay == day + 1 && !it.optional }
        return W4Snap(onboarded = true, today = day, nowMin = todays[half % todays.size].start + 10, rows = rows, next = next, quick = next, plannedMin = planned, doneMin = done,
            todayFrac = done.toFloat() / planned, testsPlanned = tests, testsDone = todays.take(half).flatMap { it.portions }.sumOf { it.tests ?: 0 }, correct = 0, wrong = 0, blank = 0, pagesDone = 0,
            reviews = todays.filter { b -> b.portions.any { it.kind.isReview } }.map { V7Titles.title(it) }.take(4),
            week = weekDays.mapIndexed { i, m -> W4Snap.Bar(Fa.digits(i + 1), m, if (i < 6) m else done, i == 6) }, weekTotal = Fa.duration(weekDays.sum()),
            heat = List(28) { 0f }, monthTitle = Fa.date(day).substringAfter(' '), cells = (1..30).map { W4Snap.Cell(Fa.digits(it), 0f, it == JalaliDate.ofEpochDay(day).day, false) }, streak = 0, best = 0,
            konkurDays = (JalaliDate(1406, 4, 11).toEpochDay() - day).toLong(), konkurDate = "۱۱ تیر ۱۴۰۶", nahaeiDays = 0, nahaeiDate = "", clock = Fa.clock(todays[half % todays.size].start + 10),
            weekday = Fa.dateWithWeekday(day, false).substringBefore(' '), dateShort = Fa.date(day).substringBeforeLast(' '), dateLong = Fa.dateWithWeekday(day), dayNumber = Fa.digits(JalaliDate.ofEpochDay(day).day),
            phase = "دور اول", quote = W4Snap.Q("هر روز یک قدم؛ امروز هم یک قدم.", "", "", ""),
            tomorrowDate = Fa.dateWithWeekday(day + 1, false), tomorrowLines = tomorrow.take(3).map { "${Fa.clock(it.start)} ${V7Titles.title(it)}" }, subjects = subs,
            overall = subs.map { it.frac.toDouble() }.average(), currentPass = 1, totalPasses = 3, passFrac = subs.map { it.frac }.average().toFloat(), dayElapsed = done, dayTotal = planned)
    }

    private val vz by lazy { ctx.resources.getFont(R.font.vazirmatn_regular) }

    /** content that runs past the bottom of the widget (clipped by the launcher) */
    private fun clipped(root: View): String? {
        val c = root.findViewById<ViewGroup>(R.id.w_content) ?: return null
        val limit = c.height - c.paddingBottom + dp(2f)
        val last = (0 until c.childCount).map { c.getChildAt(it) }.lastOrNull { it.visibility == View.VISIBLE } ?: return null
        if (last.bottom > limit) return "content ${last.bottom - (c.height - c.paddingBottom)}px past the bottom"
        // a child wider than the content box (text box / row overflow)
        val wide = (0 until c.childCount).map { c.getChildAt(it) }.firstOrNull { it.visibility == View.VISIBLE && it.measuredWidth > c.width - c.paddingLeft - c.paddingRight + dp(2f) }
        return wide?.let { "child ${it.measuredWidth}px wider than ${c.width - c.paddingLeft - c.paddingRight}px" }
    }

    private fun drawView(v: View, w: Int, h: Int): Bitmap {
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, w, h)
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); v.draw(Canvas(b)); return b
    }

    private val SIZES = listOf(2 to 1, 2 to 2, 4 to 1, 4 to 2, 4 to 3, 4 to 4, 5 to 5)
    private fun roomy(cw: Int, ch: Int) = (84f * cw - 12f) to (100f * ch - 12f)
    private fun narrow(cw: Int, ch: Int) = (70f * cw - 14f) to (84f * ch - 14f)

    @Test fun everyWidgetEverySizeLightAndDark() {
        val s = snap()
        val problems = mutableListOf<String>()
        for (dark in listOf(false, true)) {
            RuntimeEnvironment.setQualifiers(if (dark) "+night" else "+notnight")
            val look = { k: W4Kind -> W4.look(ctx, AppPrefs(), k, null, ArtStyle(bitmapText = true)) }
            for ((cw, ch) in SIZES) for ((geo, fn) in listOf("roomy" to ::roomy, "narrow" to ::narrow)) {
                val (wDp, hDp) = fn(cw, ch)
                val cellW = dp(wDp); val cellH = dp(hDp); val pad = dp(10f)
                val kinds = W4Kind.entries
                val perRow = when { cw <= 2 -> 5; cw == 4 -> 3; else -> 2 }
                val draw = geo == "roomy"
                // sheets drawn at 0.6× (memory: the full-size 5×5 sheets got the test JVM OOM-killed, exit 137, 2026-12-03)
                val sc = 0.6f
                val sheet = if (draw) Bitmap.createBitmap(((perRow * (cellW + pad) + pad) * sc).toInt(), ((((kinds.size + perRow - 1) / perRow) * (cellH + pad + dp(16f)) + pad) * sc).toInt(), Bitmap.Config.ARGB_8888) else null
                val c = sheet?.let { Canvas(it).also { cv -> cv.drawColor(if (dark) 0xFF1B2330.toInt() else 0xFF8FA3B8.toInt()); cv.scale(sc, sc) } }
                val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = dp(11f).toFloat(); typeface = vz }
                kinds.forEachIndexed { i, k ->
                    val rv = runCatching { W4.render(ctx, k, 100 + i, s, look(k), wDp, hDp) }.getOrElse { e -> problems += "$k ${cw}x$ch $geo render: $e"; return@forEachIndexed }
                    val frame = FrameLayout(ctx)
                    val v = runCatching { rv.apply(ctx, frame) }.getOrElse { e -> problems += "$k ${cw}x$ch $geo apply: $e"; return@forEachIndexed }
                    frame.addView(v)
                    val bmp = drawView(frame, cellW, cellH)
                    clipped(v)?.let { problems += "$k ${cw}x$ch $geo ${if (dark) "dark" else "light"}: $it" }
                    if (c != null) {
                        val x = pad + (i % perRow) * (cellW + pad); val y = pad + (i / perRow) * (cellH + pad + dp(16f))
                        c.drawText("${k.fa} · ${Fa.digits(cw)}×${Fa.digits(ch)}", x.toFloat(), (y + dp(12f)).toFloat(), lp)
                        c.drawBitmap(bmp, x.toFloat(), (y + dp(16f)).toFloat(), null)
                    }
                    bmp.recycle()
                }
                if (sheet != null) { File(out, "widgets_${cw}x${ch}_${if (dark) "dark" else "light"}.png").outputStream().use { sheet.compress(Bitmap.CompressFormat.PNG, 90, it) }; sheet.recycle() }
            }
        }
        problems.forEach { println("WIDGET: $it") }
        println("WIDGET problems: ${problems.size}")
        assertTrue("widget clipping / errors (${problems.size}): ${problems.take(12)}", problems.isEmpty())
    }

    /** row 49: the outline icon set, drawn the way widgets tint it */
    @Test fun iconSet() {
        val names = listOf("book", "test", "review", "timer", "check", "moon", "flame", "target", "cal", "clock", "chart", "bulb", "school", "quote", "spark", "star", "play", "refresh", "word")
        val sz = dp(40f); val pad = dp(14f)
        val b = Bitmap.createBitmap(7 * (sz + pad) + pad, 3 * (sz + pad + dp(14f)) + pad, Bitmap.Config.ARGB_8888)
        val c = Canvas(b); c.drawColor(Color.WHITE)
        val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF333333.toInt(); textSize = dp(9f).toFloat() }
        names.forEachIndexed { i, n ->
            val id = ctx.resources.getIdentifier("w4_ic_$n", "drawable", ctx.packageName)
            assertTrue("icon w4_ic_$n", id != 0)
            val d = ctx.resources.getDrawable(id, null).mutate()
            d.setTint(0xFF3D4FD6.toInt())
            val x = pad + (i % 7) * (sz + pad); val y = pad + (i / 7) * (sz + pad + dp(14f))
            d.setBounds(x, y, x + sz, y + sz); d.draw(c)
            c.drawText(n, x.toFloat(), (y + sz + dp(11f)).toFloat(), lp)
        }
        File(out, "widget_icons.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
