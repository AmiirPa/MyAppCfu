package com.example.planner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RemoteViews
import android.widget.TextView
import ir.konkur.planner.notify.NotifCard
import ir.konkur.planner.notify.NotifCardViews
import ir.konkur.planner.notify.NotifFace
import ir.konkur.planner.notify.NotifLayoutViews
import ir.konkur.planner.notify.NotifLines
import ir.konkur.planner.notify.NotifPrefs
import ir.konkur.planner.notify.NotifRender
import ir.konkur.planner.notify.SessionCard
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * MyAppCfu 2026-12-22: renders of EVERY planner notification (collapsed + expanded), drawn by the real view code
 * ([NotifLayoutViews] for session-style cards, [NotifFace] for the others) inside a shade-like frame (app name, large icon,
 * action buttons), in the app font. Phone width (360dp) and Hanofer 5300 (240×320 px, ldpi). PNGs go to
 * app/build/notif-shots (CI artifact «notif-shots»). A render that fails is written to errors.txt; the test never fails the build.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NotifShotsTest {
    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private val dir: File? = System.getProperty("user.dir")?.let { File(it, "build/notif-shots") }?.also { it.mkdirs() }
    private val font = "vazirmatn"
    private val min = 60_000L

    private fun now() = System.currentTimeMillis()
    private val what = "اقتصاد دهم — تحلیل ۵ تست غلط درس ۱: کسب و کار و کارآفرینی"
    private val next = SessionCard.nextLine(17 * 60 + 10, "ریاضی دهم — درس ۲: معادله‌ی درجه دوم", 17 * 60 + 20, 0)

    private fun session(s: SessionCard.State, last: Boolean = false): NotifCard = when (s) {
        SessionCard.State.BEFORE -> SessionCard.card(s, what, 16 * 60 + 45, 17 * 60 + 10, now() + 5 * min, now() + 30 * min, "economy", 1L, next)
        SessionCard.State.DUE -> SessionCard.card(s, what, 16 * 60 + 45, 17 * 60 + 10, now(), now() + 25 * min, "economy", 1L, next)
        SessionCard.State.LATE -> SessionCard.card(s, what, 16 * 60 + 45, 17 * 60 + 10, now() - 6 * min, now() + 19 * min, "economy", 1L, next)
        SessionCard.State.RUNNING -> SessionCard.card(s, what, 16 * 60 + 45, 17 * 60 + 10, now() - 9 * min, now() + 16 * min, "economy", 1L, next)
        SessionCard.State.ENDED -> SessionCard.card(s, what, 16 * 60 + 45, 17 * 60 + 10, now() - 25 * min, now(), "economy", 1L,
            if (last) SessionCard.nextLine(17 * 60 + 10, "ریاضی دهم — درس ۲", 7 * 60, 1) else next, lastOfDay = last)
    }

    private fun legacy(kind: NotifCard.Kind, title: String, body: String, subject: String? = null, icon: String? = null, acts: List<String> = emptyList()) =
        NotifCard(kind, title, body, subject = subject, icon = icon, actions = acts.mapIndexed { i, l -> NotifCard.Act(l, "a$i", i == 0) })

    private val cases: List<Pair<String, NotifCard>> by lazy {
        listOf(
            "01_session_before" to session(SessionCard.State.BEFORE),
            "02_session_start_due" to session(SessionCard.State.DUE),
            "03_session_start_late" to session(SessionCard.State.LATE),
            "04_session_running" to session(SessionCard.State.RUNNING),
            "05_session_ended" to session(SessionCard.State.ENDED),
            "06_session_ended_last_of_day" to session(SessionCard.State.ENDED, last = true),
            "07_break_after_log" to SessionCard.breakCard("ثبت شد: کامل خوندی", "ریاضی دهم — درس ۲: معادله‌ی درجه دوم", 17 * 60 + 20, 17 * 60 + 50, now() + 10 * min, 0, "math", 2L, 17 * 60 + 10),
            "08_next_session_later_today" to SessionCard.breakCard("ثبت شد: نصفه؛ بقیه‌اش در برنامه می‌آید", "عربی یازدهم — درس ۳: ترجمه", 19 * 60, 19 * 60 + 40, now() + 110 * min, 0, "arabic", 3L, 17 * 60 + 10),
            "09_day_over_tomorrow_first" to SessionCard.breakCard("ثبت شد: کامل خوندی", "ریاضی دهم — درس ۲", 7 * 60, 7 * 60 + 30, now() + 600 * min, 1, "math", 4L, 22 * 60),
            "10_suspect_too_early" to NotifCard(NotifCard.Kind.BREAK, what, "هنوز ۳ دقیقه از شروع گذشته", subject = "economy",
                actions = listOf(NotifCard.Act("ثبت دقیقه‌ی واقعی", "suspect", true), NotifCard.Act("نخوندم", "missed")),
                what = what, status = "زود ثبت شد؛ چند دقیقه خوندی؟", next = "هنوز ۳ دقیقه از شروع گذشته",
                cells = NotifCard.Cells("شروع ${SessionCard.clock(16 * 60 + 45)}", SessionCard.minutes(25), null, null, null, "ثبت نشد")),
            "11_morning_plan" to legacy(NotifCard.Kind.INFO, "برنامه‌ی امروز: ۶ جلسه", "اولی ${SessionCard.range(7 * 60, 7 * 60 + 30)}: ریاضی دهم — درس ۲: معادله", icon = "plan"),
            "12_evening_tomorrow" to legacy(NotifCard.Kind.INFO, "برنامه‌ی فردا", "اولی ${SessionCard.range(7 * 60, 7 * 60 + 30)}: ریاضی دهم — درس ۲: معادله", icon = "tomorrow", acts = listOf("دیدن برنامه فردا")),
            "13_day_end_unreported" to legacy(NotifCard.Kind.INFO, "۲ جلسه‌ی امروز را گزارش ندادی", "${SessionCard.clock(16 * 60 + 45)} تحلیل ۵ تست غلط اقتصاد دهم درس ۱\n${SessionCard.clock(17 * 60 + 20)} ریاضی دهم درس ۲", icon = "dayend", acts = listOf("همه کامل", "همه نخوندم", "تک‌تک ثبت کن")),
            "14_wake" to legacy(NotifCard.Kind.WAKE, "وقت بیداری", "اولین جلسه ${SessionCard.range(7 * 60, 7 * 60 + 30)}: ریاضی دهم — درس ۲"),
            "15_bed" to legacy(NotifCard.Kind.BED, "وقت آماده شدن برای خواب", "اولین جلسه‌ی فردا ${SessionCard.range(7 * 60, 7 * 60 + 30)}: ریاضی دهم — درس ۲"),
            "16_lights_out" to legacy(NotifCard.Kind.LIGHTS_OUT, "وقت خاموشی؛ گوشی را کنار بگذار", "اولین جلسه‌ی فردا ${SessionCard.range(7 * 60, 7 * 60 + 30)}: ریاضی دهم — درس ۲"),
            "17_pause" to legacy(NotifCard.Kind.PAUSE, "برنامه تا ${SessionCard.clock(18 * 60)} متوقف است", "بعد از آن از جلسه‌ی بعدی ادامه می‌دهد", acts = listOf("ادامه")),
            "18_backlog" to legacy(NotifCard.Kind.INFO, "۳ جلسه عقب افتادی", "برای جلسه‌ی بعد، پنج دقیقه زودتر کتاب و دفتر را آماده کن تا با زنگ شروع شود", icon = "backlog", acts = listOf("تنظیم یادآوری"))
        )
    }

    private fun dp(v: Float) = (v * ctx.resources.displayMetrics.density).toInt()

    /** a white rounded notification card on the shade background (the default card draws its own header, icon and buttons) */
    private fun frame(content: View): Bitmap {
        val dm = ctx.resources.displayMetrics
        val w = dm.widthPixels - dp(16f)
        val root = FrameLayout(ctx).apply {
            background = GradientDrawable().apply { setColor(Color.WHITE); cornerRadius = dp(22f).toFloat() }
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        root.addView(content, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT))
        return draw(root, w)
    }

    private fun draw(root: View, w: Int): Bitmap {
        val dm = ctx.resources.displayMetrics
        val frame = FrameLayout(ctx).apply { setBackgroundColor(0xFFD9E3D6.toInt()); setPadding(dp(8f), dp(8f), dp(8f), dp(8f)) }
        frame.addView(root, FrameLayout.LayoutParams(w, FrameLayout.LayoutParams.WRAP_CONTENT))
        val ws = View.MeasureSpec.makeMeasureSpec(dm.widthPixels, View.MeasureSpec.EXACTLY)
        frame.measure(ws, View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        frame.layout(0, 0, frame.measuredWidth, frame.measuredHeight)
        val b = Bitmap.createBitmap(frame.measuredWidth.coerceAtLeast(1), frame.measuredHeight.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        frame.draw(Canvas(b))
        return b
    }

    /** the other presets inside a shade-like decorated card: header row = large icon (right) + app name, content, buttons */
    private fun shade(content: View, card: NotifCard, acts: List<String>): Bitmap {
        val dm = ctx.resources.displayMetrics
        val w = dm.widthPixels - dp(16f)
        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
            background = GradientDrawable().apply { setColor(Color.WHITE); cornerRadius = dp(22f).toFloat() }
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        val head = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; layoutDirection = View.LAYOUT_DIRECTION_RTL; gravity = Gravity.CENTER_VERTICAL }
        runCatching { NotifRender.largeIcon(ctx, card, 28f) }.getOrNull()?.let { bmp ->
            head.addView(ImageView(ctx).apply { setImageBitmap(bmp) }, LinearLayout.LayoutParams(dp(28f), dp(28f)).apply { leftMargin = dp(8f) })
        }
        head.addView(TextView(ctx).apply { text = NotifCardViews.APP_FA; textSize = 11f; setTextColor(0xFF5F6368.toInt()); gravity = Gravity.RIGHT },
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(head)
        root.addView(content, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(4f) })
        if (acts.isNotEmpty()) {
            val ar = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL; layoutDirection = View.LAYOUT_DIRECTION_RTL; setPadding(0, dp(8f), 0, 0) }
            acts.forEach { l ->
                ar.addView(TextView(ctx).apply { text = l; textSize = 13f; gravity = Gravity.CENTER; setTextColor(0xFF2E7D32.toInt()) },
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            }
            root.addView(ar)
        }
        return draw(root, w)
    }

    private fun save(name: String, b: Bitmap) {
        dir?.let { d -> File(d, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) } }
    }

    private fun views(card: NotifCard, prefs: NotifPrefs): Pair<RemoteViews, RemoteViews> =
        if (card.what != null) NotifLayoutViews.views(ctx, card, font, 0, prefs, ir.konkur.planner.ui.theme.subjectArgb(card.subject))
        else NotifFace.views(ctx, card, font, prefs.scale(), 0, emptyList(), NotifLines.Lines(card.headline, card.meta, null, emptyList()), null)

    private fun accent(card: NotifCard) = card.subject?.takeIf { it != "break" }?.let { ir.konkur.planner.ui.theme.subjectArgb(it) } ?: 0xFF2E7D32.toInt()

    private fun renderAll(tag: String, prefs: NotifPrefs, only: List<Pair<String, NotifCard>> = cases) {
        val errors = StringBuilder()
        for ((name, card) in only) {
            for (big in listOf(false, true)) {
                runCatching {
                    val parent = FrameLayout(ctx)
                    if (prefs.layout == NotifPrefs.Layout.FOUR_PART) {
                        // the default card (the user's mock), as Android 8.1–11 shows it (it fills the notification)
                        val v = NotifCardViews.views(ctx, card, font, 0, prefs, accent(card), { null }, ownFrame = true)
                        save("${tag}_${name}_${if (big) "expanded" else "collapsed"}", frame((if (big) v.big else v.small).apply(ctx, parent)))
                        if (big) save("${tag}_${name}_headsup", frame(v.headsUp.apply(ctx, FrameLayout(ctx))))
                    } else {
                        val (s, b) = views(card, prefs)
                        val v = (if (big) b else s).apply(ctx, parent)
                        val acts = when (prefs.buttons) { "none" -> emptyList(); "primary" -> card.actions.filter { it.primary }.take(1); else -> card.actions.take(3) }.map { it.label }
                        save("${tag}_${name}_${if (big) "expanded" else "collapsed"}", shade(v, card, if (big) acts else emptyList()))
                    }
                }.onFailure { e -> errors.append("$tag $name big=$big: ${e.javaClass.simpleName}: ${e.message}\n${e.stackTrace.take(8).joinToString("\n")}\n") }
            }
        }
        if (errors.isNotEmpty()) dir?.let { File(it, "errors_$tag.txt").writeText(errors.toString()) }
    }

    /** every glyph of the shared icon set on its circle, with its key — one contact sheet */
    private fun iconSheet(tag: String) {
        runCatching {
            val keys = ir.konkur.planner.notify.GlyphRes.KEYS
            val cols = 6; val cell = dp(58f); val rows = (keys.size + cols - 1) / cols
            val b = Bitmap.createBitmap(cols * cell, rows * cell + dp(8f), Bitmap.Config.ARGB_8888)
            val c = Canvas(b); c.drawColor(Color.WHITE)
            val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF3C4043.toInt(); textSize = dp(8f).toFloat(); textAlign = android.graphics.Paint.Align.CENTER }
            val palette = intArrayOf(0xFF2E7D32.toInt(), 0xFF1565C0.toInt(), 0xFF6A1B9A.toInt(), 0xFFC62828.toInt(), 0xFF00838F.toInt(), 0xFFEF6C00.toInt())
            keys.forEachIndexed { i, k ->
                val x = (i % cols) * cell; val y = (i / cols) * cell
                val col = palette[i % palette.size]
                val r = dp(18f).toFloat()
                c.drawCircle(x + cell / 2f, y + dp(4f) + r, r, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = col })
                val d = androidx.core.content.ContextCompat.getDrawable(ctx, ir.konkur.planner.notify.GlyphRes.drawable(k))!!.mutate()
                val inset = (r * 0.5f).toInt()
                d.setBounds((x + cell / 2f - r).toInt() + inset, y + dp(4f) + inset, (x + cell / 2f + r).toInt() - inset, (y + dp(4f) + 2 * r).toInt() - inset)
                d.setTint(Color.WHITE); d.draw(c)
                c.drawText(k, x + cell / 2f, y + dp(4f) + 2 * r + dp(11f), p)
            }
            save("${tag}_icons_contact_sheet", b)
        }.onFailure { e -> dir?.let { File(it, "errors_icons_$tag.txt").writeText("${e.javaClass.simpleName}: ${e.message}\n${e.stackTrace.take(8).joinToString("\n")}") } }
    }

    private val running by lazy { listOf("04_session_running" to session(SessionCard.State.RUNNING), "05_session_ended" to session(SessionCard.State.ENDED), "07_break_after_log" to cases[6].second) }

    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi")
    fun phone_allTypes_fourPart() { renderAll("phone", NotifPrefs()); iconSheet("phone") }

    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi")
    fun phone_layoutPresets() {
        for (l in listOf(NotifPrefs.Layout.COMPACT, NotifPrefs.Layout.BIG_COUNTDOWN, NotifPrefs.Layout.MINIMAL, NotifPrefs.Layout.CUSTOM))
            renderAll("phone_layout_${l.name.lowercase()}", NotifPrefs(layout = l), running)
        renderAll("phone_range_large", NotifPrefs(lengthAsRange = true, size = 2), running)
    }

    @Test @Config(qualifiers = "w320dp-h427dp-ldpi")
    fun hanofer240x320_allTypes() = renderAll("hanofer", NotifPrefs.defaults(smallScreen = true))

    @Test @Config(qualifiers = "w320dp-h427dp-ldpi")
    fun hanofer240x320_presets() {
        for (l in listOf(NotifPrefs.Layout.COMPACT, NotifPrefs.Layout.BIG_COUNTDOWN, NotifPrefs.Layout.MINIMAL, NotifPrefs.Layout.CUSTOM))
            renderAll("hanofer_layout_${l.name.lowercase()}", NotifPrefs.defaults(true).copy(layout = l), running)
    }
}
