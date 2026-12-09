package ir.konkur.planner.shots

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.*
import ir.konkur.planner.R
import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.ui.screens.FocusContent
import ir.konkur.planner.notify.*
import ir.konkur.planner.widget.W4
import ir.konkur.planner.widget.W4Kind
import ir.konkur.planner.widget.W4Snap
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * v9 checklist 40: PNGs in dist/v9-screens for the day-end report notification, a plan card «گزارش ندادی», every widget
 * at standard sizes with real percentages, the Home honest card and the focus screen of a real test block of the default
 * plan (row 41). Notifications start/end collapsed + expanded at 360dp are [V9NotifFitTest].
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "fa-w360dp-h780dp-xxhdpi", shadows = [FixVirtualDeviceManager::class])
class V9Shots {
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
    private val pj = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private fun entity(b: PlannedBlock, id: Long, status: String = BlockStatus.PENDING, logMode: String? = null) = BlockEntity(id = id, epochDay = b.epochDay, start = b.start, end = b.end,
        subjectId = b.subjectId, title = b.shortTitle.ifBlank { b.title }, portionsJson = pj.encodeToString(ListSerializer(Portion.serializer()), b.portions), breakAfter = b.breakAfter,
        phaseId = b.phaseId, pass = b.pass, status = status, logMode = logMode)

    private val vz by lazy { ctx.resources.getFont(R.font.vazirmatn_regular) }
    private val vzB by lazy { ctx.resources.getFont(R.font.vazirmatn_bold) }
    private fun font(v: View) {
        if (v is android.widget.TextView && v !is android.widget.Chronometer) { v.typeface = if (v.typeface?.isBold == true) vzB else vz; v.setHorizontallyScrolling(false); if (v.maxLines !in 2..10) v.maxLines = 1; v.ellipsize = null }
        if (v is ViewGroup) for (i in 0 until v.childCount) font(v.getChildAt(i))
    }
    private fun png(name: String, b: Bitmap) { File(out, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) } }
    private fun drawView(v: View, w: Int, h: Int? = null): Bitmap {
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), if (h == null) View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED) else View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, w, v.measuredHeight)
        val b = Bitmap.createBitmap(w, v.measuredHeight.coerceAtLeast(1), Bitmap.Config.ARGB_8888); val c = Canvas(b); v.draw(c); return b
    }

    /** day-end summary notification (row 12): every unreported block of today, with its buttons */
    @Test fun dayEndNotification() {
        val day = plan.blocks.first { it.epochDay > start + 14 && !it.optional }.epochDay
        val rows = plan.blocks.filter { it.epochDay == day && !it.optional }.mapIndexed { i, b ->
            Unreported.Row(i.toLong(), day, b.start, b.end, BlockStatus.PENDING, false, false, false, V7Titles.title(b)) }
        val (title, lines) = Unreported.summary(Unreported.today(rows, day, 24 * 60))!!
        // same card as Alarms.dayEnd: status glyphs on the buttons (row 56), «dayend» colored large icon (row 57)
        val card = NotifCard(NotifCard.Kind.INFO, title, lines.joinToString("، "), null, null, icon = "dayend",
            actions = listOf(NotifCard.Act("ثبت گزارش", "open", true, "partial"), NotifCard.Act("همه کامل", "dayend_done", false, "done"), NotifCard.Act("نخواندم", "dayend_missed", false, "missed")))
        for (dark in listOf(false, true)) {
            RuntimeEnvironment.setQualifiers(if (dark) "+night" else "+notnight")
            val li = NotifRender.largeIcon(ctx, card, 64f)!!
            val sheet = Bitmap.createBitmap(li.width + dp(24f), li.height + dp(24f), Bitmap.Config.ARGB_8888)
            Canvas(sheet).apply { drawColor(if (dark) 0xFF1F2024.toInt() else 0xFFEEF0F4.toInt()); drawBitmap(li, dp(12f).toFloat(), dp(12f).toFloat(), null) }
            png("notif_day_end_large_icon_${if (dark) "dark" else "light"}", sheet)
        }
        RuntimeEnvironment.setQualifiers("+notnight")
        for (big in listOf(false, true)) {
            val s = NotifRender.spec(card, "card", TextAlign.RIGHT, ir.konkur.planner.ui.theme.subjectArgb(card.subject), 0xFF5B6CF0.toInt())
            val layout = if (big) NotifRender.big(s.style.family, TextAlign.RIGHT) else NotifRender.small(TextAlign.RIGHT)
            val rv = NotifRender.fill(ctx, layout, NotifRender.plainCard(s, 34), big, { null }, now)
            val frame = FrameLayout(ctx).apply { setBackgroundColor(0xFFEEF0F4.toInt()); setPadding(dp(12f), dp(12f), dp(12f), dp(12f)) }
            frame.addView(rv.apply(ctx, frame).also { font(it) })
            png("notif_day_end_${if (big) "expanded" else "collapsed"}", drawView(frame, dp(360f) - dp(32f)))
            // row 56: each button label + its status glyph fits inside its pill (no cut label)
            if (big) for ((bid, tid) in listOf(R.id.nv_b1 to R.id.nv_b1_t, R.id.nv_b2 to R.id.nv_b2_t, R.id.nv_b3 to R.id.nv_b3_t)) {
                val pill = frame.findViewById<View>(bid); val tv = frame.findViewById<android.widget.TextView>(tid)
                val need = tv.paint.measureText(tv.text.toString()) + tv.compoundPaddingLeft + tv.compoundPaddingRight
                println("DAYEND button «${tv.text}» need ${need / ctx.resources.displayMetrics.density}dp pill ${pill.width / ctx.resources.displayMetrics.density}dp icon ${tv.compoundDrawables[2] != null}")
                assertTrue("button «${tv.text}» cut: need $need > ${pill.width}", need <= pill.width)
                assertTrue("button «${tv.text}» has no status glyph", tv.compoundDrawables[2] != null)
            }
        }
        println("DAYEND «$title» ${lines.size} lines: $lines")
        assertTrue(title.contains("گزارش ندادی") && lines.isNotEmpty())
    }

    private fun composeShot(name: String, dark: Boolean, h: Int, content: @androidx.compose.runtime.Composable () -> Unit) {
        RuntimeEnvironment.setQualifiers(if (dark) "+night" else "+notnight")
        val act = org.robolectric.Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup().get()
        val cv = androidx.compose.ui.platform.ComposeView(act)
        act.setContentView(cv)
        cv.setContent {
            ir.konkur.planner.ui.theme.KonkurTheme(theme = if (dark) "dark" else "light") {
                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                    androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) { content() }
                }
            }
        }
        repeat(6) { org.robolectric.shadows.ShadowLooper.idleMainLooper(20, java.util.concurrent.TimeUnit.MILLISECONDS) }
        val v = act.window.decorView
        val w = dp(360f)
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)); v.layout(0, 0, w, h)
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b); c.drawColor(if (dark) 0xFF101114.toInt() else Color.WHITE); v.draw(c)
        png(name, b)
    }

    /** plan tab card of a block nobody reported (row 11): pill «گزارش ندادی», never «نخواندم» */
    @Test fun planUnreportedCard() {
        val bs = plan.blocks.filter { !it.optional && it.epochDay > start + 14 }.take(3)
        val es = listOf(entity(bs[0], 1, BlockStatus.MISSED, Unreported.MODE), entity(bs[1], 2, BlockStatus.MISSED, null), entity(bs[2], 3, BlockStatus.DONE))
        assertTrue(ir.konkur.planner.ui.screens.pillText(es[0]) == Unreported.LABEL && ir.konkur.planner.ui.screens.pillText(es[1]) == "نخواندم")
        for (dark in listOf(false, true)) composeShot("plan_unreported_${if (dark) "dark" else "light"}", dark, dp(560f)) {
            Column(Modifier.padding(12.dp)) {
                es.forEach { e ->
                    val ps = pj.decodeFromString(ListSerializer(Portion.serializer()), e.portionsJson)
                    ir.konkur.planner.ui.screens.BlockCardContent(e, e.title, ps, emptyList(), 23 * 60, false, e.epochDay + 1, Modifier.padding(bottom = 10.dp),
                        onToggleNotify = {}, clockOf = { "" }, portionRow = { _, _ -> }, onStart = {}, onLog = {})
                }
            }
        }
    }

    /** Home «وقت تا کنکور، بدون تعارف» card with the default plan's own lines (row 6) */
    @Test fun homeHonestCard() {
        val lines = ir.konkur.planner.data.HonestLines.of(plan.warnings)
        println("HONEST $lines")
        assertTrue("honest lines from the plan: ${plan.warnings.take(5)}", lines.isNotEmpty())
        for (dark in listOf(false, true)) composeShot("home_honest_${if (dark) "dark" else "light"}", dark, dp(300f)) {
            Column(Modifier.padding(12.dp)) { ir.konkur.planner.ui.screens.HonestCard(lines) }
        }
    }

    /** focus screen of a real lesson-test block of the default plan (row 41): book + lesson + count, no «درس امروز» */
    @Test fun focusTestBlock() {
        val tb = plan.blocks.first { b -> !b.optional && b.epochDay > start + 7 && b.portions.any { it.kind == TaskKind.TEST_TALIFI && it.lessonN != null } }
        val e = entity(tb, 7)
        val ps = tb.portions
        val name = V7Titles.title(tb)
        println("FOCUS «$name» ${ps.map { it.detail }}")
        assertTrue(ps.none { it.detail.contains("درس امروز") } && Regex("درس [۰-۹]+").containsMatchIn(name + ps.joinToString { it.detail }))
        for (dark in listOf(false, true)) composeShot("focus_test_block_${if (dark) "dark" else "light"}", dark, dp(780f)) {
            Column(Modifier.padding(16.dp)) {
                FocusContent(e, name, ps, data, now, now - 5 * 60_000, 0, false, false, { "" }, {}, {}, {}, {})
            }
        }
    }

    /** every widget at the standard launcher sizes, with real numbers from today's plan */
    // 2026-12-03: was @Ignore after two OOM kills (exit 137, 1686×16500 px sheets); now drawn at 0.5× with every cell bitmap recycled
    @Test fun widgetsEverySize() {
        val day = plan.blocks.first { it.epochDay > start + 14 && !it.optional }.epochDay
        val todays = plan.blocks.filter { it.epochDay == day && !it.optional }
        val planned = todays.sumOf { it.minutes }
        val done = todays.take((todays.size + 1) / 2).sumOf { it.minutes }
        val tests = todays.flatMap { it.portions }.sumOf { it.tests ?: 0 }
        val col = 0xFF5B6CF0.toInt()
        val half = (todays.size + 1) / 2
        val rows = todays.mapIndexed { i, b -> W4Snap.Row(i.toLong(), b.start, b.end, Fa.range(b.start, b.end), V7Titles.title(b), V7Titles.detail(b), ir.konkur.planner.ui.theme.subjectArgb(b.subjectId),
            state = if (i == 1) 3 else if (i < half) 1 else if (i == half) 4 else 0, isNext = i == half, unreported = i == 1) }
        val nx = todays[half % todays.size]
        val next = W4Snap.Next(9, V7Titles.title(nx), Fa.range(nx.start, nx.end), V7Titles.detail(nx), "۲۵ دقیقه", col, false, false, now, now + nx.minutes * 60_000L, totalMin = nx.minutes)
        val subs = data.subjects.take(6).mapIndexed { i, s -> W4Snap.Subj(s.id, Fa.text(s.title), Fa.text(s.title).take(6), 0.12f + 0.11f * i, ir.konkur.planner.ui.theme.subjectArgb(s.id)) }
        val snap = W4Snap(onboarded = true, today = day, nowMin = 16 * 60, rows = rows, next = next, quick = next, plannedMin = planned, doneMin = done, todayFrac = done.toFloat() / planned,
            testsPlanned = tests, testsDone = tests / 2, correct = tests / 3, wrong = tests / 8, blank = tests / 12, pagesDone = 34,
            reviews = listOf("مرور عربی یازدهم درس ۳", "مرور تاریخ دهم درس ۲"), week = (0..6).map { W4Snap.Bar(Fa.digits(it + 1), 240, 100 + 20 * it, it == 4) }, weekTotal = "۱۱ ساعت",
            heat = List(28) { (it % 5) / 4f }, monthTitle = "آذر ۱۴۰۵", cells = (1..30).map { W4Snap.Cell(Fa.digits(it), (it % 4) / 3f, it == 12, it % 7 == 0) }, streak = 6, best = 11,
            konkurDays = 211, konkurDate = "۱۱ تیر ۱۴۰۶", nahaeiDays = 180, nahaeiDate = "۱ خرداد ۱۴۰۶", clock = "۱۶:۰۰", weekday = "چهارشنبه", dateShort = "۱۲ آذر",
            dateLong = "چهارشنبه ۱۲ آذر ۱۴۰۵", dayNumber = "۱۲", phase = "دور اول", quote = W4Snap.Q("هر روز یک قدم؛ امروز هم یک قدم.", "", "", ""),
            tomorrowDate = "پنجشنبه", tomorrowLines = listOf("۰۸:۰۰ عربی یازدهم درس ۴"), subjects = subs, overall = 0.31, currentPass = 1, totalPasses = 3, passFrac = 0.39f,
            dayElapsed = done, dayTotal = planned)
        println("WIDGET real today ${done}/${planned}′ = ${(100 * done / planned)}%, tests $tests")
        val sizes = listOf(2 to 2, 4 to 2, 4 to 3, 4 to 4)
        val look = { k: W4Kind -> W4.look(ctx, AppPrefs(), k, null) }
        for ((cw, ch) in sizes) {
            val wDp = (70f * cw - 30f) + 16f; val hDp = 90f * ch - 20f
            val cellW = dp(wDp); val cellH = dp(hDp); val pad = dp(10f)
            val kinds = W4Kind.entries
            val perRow = if (cw == 2) 4 else 2
            val sc = 0.5f
            val sheet = Bitmap.createBitmap(((perRow * (cellW + pad) + pad) * sc).toInt(), ((((kinds.size + perRow - 1) / perRow) * (cellH + pad + dp(16f)) + pad) * sc).toInt(), Bitmap.Config.ARGB_8888)
            val c = Canvas(sheet); c.drawColor(0xFF33414F.toInt()); c.scale(sc, sc)
            val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = dp(11f).toFloat(); typeface = vz }
            kinds.forEachIndexed { i, k ->
                val rv = runCatching { W4.render(ctx, k, 100 + i, snap, look(k), wDp, hDp) }.getOrElse { e -> println("WIDGET $k ${cw}x$ch FAIL $e"); return@forEachIndexed }
                val frame = FrameLayout(ctx)
                val v = runCatching { rv.apply(ctx, frame) }.getOrElse { e -> println("WIDGET $k apply FAIL $e"); return@forEachIndexed }
                frame.addView(v); font(frame)
                val bmp = drawView(frame, cellW, cellH)
                val x = pad + (i % perRow) * (cellW + pad); val y = pad + (i / perRow) * (cellH + pad + dp(16f))
                c.drawText("${k.fa} · ${cw}×$ch", x.toFloat(), (y + dp(12f)).toFloat(), lp)
                c.drawBitmap(bmp, x.toFloat(), (y + dp(16f)).toFloat(), null)
                bmp.recycle()
            }
            png("widgets_${cw}x$ch", sheet)
            sheet.recycle()
        }
    }
}
