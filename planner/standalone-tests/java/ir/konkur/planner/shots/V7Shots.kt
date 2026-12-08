package ir.konkur.planner.shots

import ir.konkur.planner.ui.screens.FeasibilityContent
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.GuardRules
import ir.konkur.planner.R
import ir.konkur.planner.focus.BlockScreen
import ir.konkur.planner.notify.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp

/** v7 PNG renders (Robolectric native graphics). Output: system property konkur.screens (default build/v7-screens). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "fa-w411dp-h891dp-xxhdpi", shadows = [FixVirtualDeviceManager::class])
class V7Shots {
    private val out = File(System.getProperty("konkur.screens") ?: "build/v7-screens").also { it.mkdirs() }
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val now = System.currentTimeMillis()

    private fun mode(dark: Boolean) = RuntimeEnvironment.setQualifiers(if (dark) "+night" else "+notnight")

    private fun save(name: String, v: View, w: Int, bg: Int) {
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        v.layout(0, 0, w, v.measuredHeight)
        val b = Bitmap.createBitmap(w, v.measuredHeight.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        val c = Canvas(b); c.drawColor(bg); v.draw(c)
        File(out, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        checkFit(name, v)
        if (name.startsWith("notif_") || name.startsWith("align_")) checkContrast(name, v, v, b)
    }
    private fun saveFixed(name: String, v: View, w: Int, h: Int, bg: Int) {
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, w, h)
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b); c.drawColor(bg); v.draw(c)
        File(out, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private val acts3 = NotifTexts.ACTS_LOG
    private fun cards(): List<Pair<String, NotifCard>> = listOf(
        "before" to NotifTexts.before("منطق دهم درس ۲", "۱۶:۳۰", "philosophy_logic", now + 5 * 60_000),
        "start" to NotifTexts.start("خواندن عربی یازدهم درس ۳ · صفحه ۲۵ تا ۳۲", "۴۵", "۱۷:۱۵", "بعدی · تاریخ دهم درس ۴ · ۱۷:۲۵", "arabic"),
        "running" to NotifTexts.running("خواندن عربی یازدهم درس ۳", "درسنامه · صفحه ۲۸ تا ۳۰", "بعدی · تاریخ دهم درس ۴ · ۱۷:۲۵", "arabic", 0.42f, now + 26 * 60_000),
        "test" to NotifTexts.running("تست‌زنی علوم و فنون دهم درس ۱ · ۲۰ تست", "تست ۱ تا ۲۰", null, "literature", 0.2f, now + 32 * 60_000).copy(icon = "test"),
        "exam" to NotifTexts.start("آزمون جامع · ۸۰ سؤال", "۸۵", "۱۰:۲۵", null, null).copy(icon = "exam"),
        "end" to NotifTexts.end("تحلیل تست‌های غلط علوم و فنون دهم", "بعدی · روان‌شناسی درس ۲ · ۱۶:۴۰", "literature", false),
        "day_end" to NotifTexts.end("جامعه‌شناسی دوازدهم درس ۱", null, "sociology", true),
        "after_done" to NotifTexts.afterDone(3, -1, false, "استراحت تا ۱۶:۴۰", "بعدی · روان‌شناسی درس ۲ · ۱۶:۴۰").first.copy(countdownTo = now + 9 * 60_000),
        "review" to NotifCard(NotifCard.Kind.INFO, "مرور درس ۳ عربی · ۱۵ دقیقه", "بدون کتاب ۳ نکته رو بنویس، بعد چک کن", null, "arabic", icon = "review",
            actions = listOf(NotifCard.Act("شروع", "start", true))),
        "pause" to NotifCard(NotifCard.Kind.PAUSE, "برنامه متوقف است", "ادامه از ۱۸:۰۰", null, "pause", countdownTo = now + 50 * 60_000,
            actions = listOf(NotifCard.Act("ادامه", "resume", true))),
        "wake" to NotifCard(NotifCard.Kind.WAKE, "وقت بیداری · ۰۵:۳۰", "اولین جلسه · منطق دهم · ۰۶:۱۵", null, "wake",
            actions = listOf(NotifCard.Act("بیدار شدم", "wake_up", true), NotifCard.Act("۵ دقیقه دیگه", "wake_snooze"))),
        "bed" to NotifCard(NotifCard.Kind.BED, "وقت آماده شدن برای خوابه", "گوشی رو کنار بذار · خواب ۲۳:۰۰", null, "bed", countdownTo = now + 30 * 60_000),
        "lights_out" to NotifCard(NotifCard.Kind.LIGHTS_OUT, "وقت خوابه", "فردا اولین جلسه · منطق دهم · ۰۶:۱۵", null, "bed"),
        "review_start" to NotifTexts.reviewStart(listOf("مرور — عربی یازدهم درس ۳"), 15, "۱۷:۱۵", "بعدی · تاریخ دهم درس ۴ · ۱۷:۲۵", "arabic"),
        "after_partial" to NotifTexts.afterPartial("بعدی · روان‌شناسی درس ۲ · ۱۶:۴۰"),
        "after_missed" to NotifTexts.afterMissed("این ساعت دیگه برنمی‌گرده؛ جلسه‌ی بعدی رو از دست نده", "بعدی · روان‌شناسی درس ۲ · ۱۶:۴۰")
    )

    private fun shade(dark: Boolean) = if (dark) 0xFF1B1C20.toInt() else 0xFFEEF0F4.toInt()

    private fun notif(card: NotifCard, style: String, align: TextAlign, big: Boolean, headsUp: Boolean = false): View {
        val s = NotifRender.spec(card, style, align, ir.konkur.planner.ui.theme.subjectArgb(card.subject), 0xFF5B6CF0.toInt())
        val layout = if (headsUp) NotifRender.headsUp(align) else if (big) NotifRender.big(s.style.family, align) else NotifRender.small(align)
        val rv = NotifRender.fill(ctx, layout, s, big || headsUp, { null }, now)
        val frame = FrameLayout(ctx).apply { setPadding(24, 18, 24, 18) }
        frame.addView(rv.apply(ctx, frame).also { deviceFont(it) })
        return frame
    }

    /** Robolectric's system font has no Persian glyphs; a phone's system font does. Vazirmatn stands in for it here only. */
    private val vzReg by lazy { ctx.resources.getFont(R.font.vazirmatn_regular) }
    private val vzBold by lazy { ctx.resources.getFont(R.font.vazirmatn_bold) }
    private fun deviceFont(v: View) {
        if (v is android.widget.TextView && v !is android.widget.Chronometer) {
            val bold = v.typeface?.isBold == true || v.paint.isFakeBoldText
            v.typeface = if (bold) vzBold else vzReg
            // Robolectric's text layout ellipsizes RTL single-line text to nothing; the fit is checked in [overflow] instead
            v.ellipsize = null
            // singleLine = horizontally scrolling: on a phone onPreDraw scrolls a right-aligned line into view; a view
            // that is never attached to a window keeps scrollX 0 and the glyphs land off-screen (blank PNGs). One line
            // without horizontal scrolling draws the same pixels the phone shows (the width check is in [checkFit]).
            v.setHorizontallyScrolling(false); v.maxLines = if (v.maxLines in 2..10) v.maxLines else 1
        }
        if (v is ViewGroup) for (i in 0 until v.childCount) deviceFont(v.getChildAt(i))
    }
    /** every visible TextView whose text is wider than its box (would be cut / «…» on the phone) */
    val overflow = mutableListOf<String>()
    private fun checkFit(name: String, v: View) {
        if (v.visibility != View.VISIBLE) return
        if (v is android.widget.TextView && v.text.isNotEmpty() && v !is android.widget.Chronometer) {
            val avail = v.width - v.totalPaddingLeft - v.totalPaddingRight
            val need = v.paint.measureText(v.text.toString())
            // v9: a 2-line field may wrap; it must fit its lines without «…»
            val lines = if (v.maxLines in 2..10 && avail > 0) android.text.StaticLayout.Builder.obtain(v.text, 0, v.text.length, v.paint, avail).build().lineCount else 1
            if (v.maxLines in 2..10) { if (lines > v.maxLines) overflow += "$name: «${v.text}» needs $lines lines, has ${v.maxLines}" }
            // v9.2: the collapsed «هم‌اکنون» line (nv_meta_txt, maxLines 1, 14sp, never shrunk) shows its first line of
            // whole words in the ≤ 64dp collapsed view; the expanded / heads-up views wrap it in full (checked above)
            else if (avail > 0 && need > avail + 1 && v.id != ir.konkur.planner.R.id.nv_meta_txt) overflow += "$name: «${v.text}» needs ${need.toInt()} px, has $avail"
        }
        if (v is ViewGroup) for (i in 0 until v.childCount) checkFit(name, v.getChildAt(i))
    }

    /**
     * Pixel check of the rendered card: every visible text (title, body, next row, countdown, buttons) against the
     * colour actually drawn behind it (the most common pixel colour of its box) must reach 4.5:1 in light AND dark.
     * Guards the v6 bug «dim grey text on a dark grey card in Samsung dark mode».
     */
    val lowContrast = mutableListOf<String>()
    private fun checkContrast(name: String, root: View, v: View, bmp: Bitmap) {
        if (v.visibility != View.VISIBLE) return
        if (v is android.widget.TextView && v.text.isNotEmpty() && v.width > 0 && v.height > 0) {
            var x = 0; var y = 0; var cur: View? = v
            while (cur != null && cur !== root) { x += cur.left - cur.scrollX; y += cur.top - cur.scrollY; cur = cur.parent as? View }
            val counts = HashMap<Int, Int>()
            for (yy in y.coerceAtLeast(0) until (y + v.height).coerceAtMost(bmp.height)) for (xx in x.coerceAtLeast(0) until (x + v.width).coerceAtMost(bmp.width)) {
                val px = bmp.getPixel(xx, yy) and 0xFFF8F8F8.toInt() or 0xFF000000.toInt(); counts[px] = (counts[px] ?: 0) + 1
            }
            val bg = counts.maxByOrNull { it.value }?.key
            if (bg != null) {
                val cr = ir.konkur.planner.art.Col.contrast(v.currentTextColor or 0xFF000000.toInt(), bg)
                // the text must actually be drawn: enough pixels clearly different from the background (catches blank renders)
                var ink = 0
                for (yy in y.coerceAtLeast(0) until (y + v.height).coerceAtMost(bmp.height)) for (xx in x.coerceAtLeast(0) until (x + v.width).coerceAtMost(bmp.width))
                    if (ir.konkur.planner.art.Col.contrast(bmp.getPixel(xx, yy) or 0xFF000000.toInt(), bg) >= 3.0) ink++
                if (ink < 20) lowContrast += "$name: «${v.text}» not drawn ($ink ink px)"
                if (cr < 4.5) lowContrast += "$name: «${v.text}» ${"%.2f".format(cr)}:1 text #${Integer.toHexString(v.currentTextColor)} on #${Integer.toHexString(bg)}"
            }
        }
        if (v is ViewGroup) for (i in 0 until v.childCount) checkContrast(name, root, v.getChildAt(i), bmp)
    }
    private fun column(views: List<View>, gap: Int = 18): LinearLayout = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL; setPadding(0, gap, 0, gap)
        views.forEach { addView(it, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = gap }) }
    }
    private fun label(t: String, dark: Boolean) = android.widget.TextView(ctx).apply {
        text = t; textSize = 11f; setTextColor(if (dark) Color.LTGRAY else Color.DKGRAY); setPadding(28, 6, 28, 0)
        typeface = androidx.core.content.res.ResourcesCompat.getFont(ctx, R.font.vazirmatn_regular)
    }

    @Test fun notificationTypes() {
        for (dark in listOf(false, true)) {
            mode(dark)
            val m = if (dark) "dark" else "light"
            for ((n, c) in cards()) {
                save("notif_${n}_$m", column(listOf(label("جمع‌شده", dark), notif(c, NotifStyles.DEFAULT, TextAlign.RIGHT, false),
                    label("بالای صفحه", dark), notif(c, NotifStyles.DEFAULT, TextAlign.RIGHT, false, headsUp = true),
                    label("باز", dark), notif(c, NotifStyles.DEFAULT, TextAlign.RIGHT, true))), 1080, shade(dark))
            }
        }
        File(out, "text_fit_report.txt").writeText(if (overflow.isEmpty()) "every notification line fits its box\n" else overflow.joinToString("\n"))
        File(out, "contrast_report.txt").writeText(if (lowContrast.isEmpty()) "every notification text reaches 4.5:1 on its drawn background, light and dark\n" else lowContrast.joinToString("\n"))
        org.junit.Assert.assertTrue("lines that would be cut:\n" + overflow.joinToString("\n"), overflow.isEmpty())
        org.junit.Assert.assertTrue("text below 4.5:1:\n" + lowContrast.joinToString("\n"), lowContrast.isEmpty())
    }

    @Test fun alignments() {
        for (dark in listOf(false, true)) {
            mode(dark)
            val c = cards().first { it.first == "running" }.second
            val vs = TextAlign.entries.flatMap { a -> listOf(label(a.fa, dark), notif(c, NotifStyles.DEFAULT, a, true)) }
            save("align_${if (dark) "dark" else "light"}", column(vs), 1080, shade(dark))
        }
    }

    @Test fun styleContactSheet() {
        for (dark in listOf(false, true)) {
            mode(dark)
            val c = cards().first { it.first == "running" }.second
            val rows = NotifStyles.ALL.chunked(2).map { pair ->
                LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    pair.forEach { st -> addView(column(listOf(label("${st.fa} · ${st.id}", dark), notif(c, st.id, TextAlign.RIGHT, true)), 4), LinearLayout.LayoutParams(0, -2, 1f)) }
                }
            }
            save("styles_sheet_${if (dark) "dark" else "light"}", column(rows, 6), 2160, shade(dark))
        }
    }

    @Test fun blockScreen() {
        for (dark in listOf(false, true)) {
            mode(dark)
            val m = if (dark) "dark" else "light"
            val st = GuardRules.State()
            saveFixed("block_screen_$m", BlockScreen(ctx, dark, "خواندن عربی یازدهم درس ۳", "اینستاگرام", now + 23 * 60_000,
                "{m} دقیقه تا استراحت مونده؛ همینو تموم کن".replace("{m}", "۲۳"), GuardRules.exits(st, 1), {}, {}, {}, now), 1080, 2340, 0)
            saveFixed("block_screen_hard_$m", BlockScreen(ctx, dark, "خواندن عربی یازدهم درس ۳", "chatgpt.com", now + 23 * 60_000,
                "این ساعت دیگه برنمی‌گرده.", GuardRules.exits(st.copy(hard = true), 1), {}, {}, {}, now), 1080, 2340, 0)
        }
    }

    private val ICONS = listOf("study" to R.drawable.ic_stat_study, "break" to R.drawable.ic_stat_break, "review" to R.drawable.ic_stat_review,
        "test" to R.drawable.ic_stat_test, "exam" to R.drawable.ic_stat_exam, "wake" to R.drawable.ic_stat_wake, "bed" to R.drawable.ic_stat_bed,
        "focus" to R.drawable.ic_stat_shield)

    @Test fun statusIcons() {
        // each glyph at real status-bar size (24 px, 1x) and 72 px / 96 px (3x, 4x), white on dark and tinted on light
        val sizes = listOf(24, 72, 96)
        zoom24()
        for (dark in listOf(true, false)) {
            val bg = if (dark) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
            val pad = 16; val cell = 96 + pad * 2
            val bmp = Bitmap.createBitmap(cell * sizes.size + 260, cell * ICONS.size, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp); c.drawColor(bg)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 26f; color = if (dark) Color.WHITE else Color.BLACK; typeface = Typeface.MONOSPACE }
            ICONS.forEachIndexed { r, (name, id) ->
                c.drawText(name, 16f, r * cell + cell / 2f + 9, p)
                sizes.forEachIndexed { i, s ->
                    val d = ContextCompat.getDrawable(ctx, id)!!.mutate()
                    if (!dark) d.setTint(Color.BLACK)
                    val x = 260 + i * cell + (cell - s) / 2; val y = r * cell + (cell - s) / 2
                    d.setBounds(x, y, x + s, y + s); d.draw(c)
                }
            }
            File(out, "icons_status_${if (dark) "dark" else "light"}.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun statusBarMock() {
        // status bar strip at real size: clock + the chain's one small icon, for each type
        for (dark in listOf(true, false)) {
            val w = 1080; val h = 96 * ICONS.size
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(bmp)
            c.drawColor(if (dark) 0xFF101114.toInt() else 0xFFF3F4F7.toInt())
            val fg = if (dark) Color.WHITE else Color.BLACK
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 42f; color = fg; typeface = Typeface.DEFAULT_BOLD }
            ICONS.forEachIndexed { r, (name, id) ->
                val y = r * 96
                c.drawText("16:32", 40f, y + 62f, p)
                val d = ContextCompat.getDrawable(ctx, id)!!.mutate(); d.setTint(fg)
                // status-bar icons are 24dp; at xxhdpi (3x) that is 72 px … Samsung draws them ~17dp → 51 px
                d.setBounds(170, y + 22, 170 + 51, y + 73); d.draw(c)
                p.textSize = 28f; c.drawText(name, 260f, y + 58f, p); p.textSize = 42f
            }
            File(out, "status_bar_${if (dark) "dark" else "light"}.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    /** the 24 px (1x) render enlarged 4x with nearest-neighbour: shows the real pixels the status bar gets */
    private fun zoom24() {
        val bmp = Bitmap.createBitmap(ICONS.size * 120, 140, Bitmap.Config.ARGB_8888); val c = Canvas(bmp); c.drawColor(Color.BLACK)
        val p = Paint().apply { isFilterBitmap = false }
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 18f; color = Color.LTGRAY; typeface = Typeface.MONOSPACE }
        ICONS.forEachIndexed { i, (name, id) ->
            val small = Bitmap.createBitmap(24, 24, Bitmap.Config.ARGB_8888)
            ContextCompat.getDrawable(ctx, id)!!.mutate().apply { setBounds(0, 0, 24, 24); draw(Canvas(small)) }
            c.drawBitmap(small, android.graphics.Rect(0, 0, 24, 24), android.graphics.Rect(i * 120 + 12, 10, i * 120 + 108, 106), p)
            c.drawText(name, i * 120 + 12f, 130f, tp)
        }
        File(out, "icons_status_24px_x4.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** adaptive launcher icon: full, circle and squircle masks, and the themed monochrome layer; 48 px and 192 px */
    @Test fun launcherIcons() {
        for (dark in listOf(false, true)) {
            mode(dark)
            val bmp = Bitmap.createBitmap(4 * 210 + 20, 2 * 210, Bitmap.Config.ARGB_8888); val c = Canvas(bmp)
            c.drawColor(if (dark) 0xFF101114.toInt() else 0xFFF3F4F7.toInt())
            val bg = ContextCompat.getDrawable(ctx, R.drawable.ic_launcher_background)!!
            val fg = ContextCompat.getDrawable(ctx, R.drawable.ic_launcher_foreground)!!
            val mono = ContextCompat.getDrawable(ctx, R.drawable.ic_launcher_monochrome)!!.mutate().apply { setTint(if (dark) 0xFFD9E2FF.toInt() else 0xFF1F2A58.toInt()) }
            listOf(48, 192).forEachIndexed { row, sz ->
                val y = row * 210 + (210 - sz) / 2
                for (col in 0 until 4) {
                    val x = 20 + col * 210 + (190 - sz) / 2
                    c.save()
                    when (col) {
                        1 -> c.clipPath(android.graphics.Path().apply { addCircle(x + sz / 2f, y + sz / 2f, sz / 2f * 0.92f, android.graphics.Path.Direction.CW) })
                        2 -> c.clipPath(android.graphics.Path().apply { addRoundRect(android.graphics.RectF(x + sz * 0.04f, y + sz * 0.04f, x + sz * 0.96f, y + sz * 0.96f), sz * 0.3f, sz * 0.3f, android.graphics.Path.Direction.CW) })
                    }
                    if (col < 3) { bg.setBounds(x, y, x + sz, y + sz); bg.draw(c); fg.setBounds(x, y, x + sz, y + sz); fg.draw(c) }
                    else { c.drawCircle(x + sz / 2f, y + sz / 2f, sz / 2f * 0.92f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (dark) 0xFF2B3150.toInt() else 0xFFDCE3FF.toInt() })
                        mono.setBounds(x, y, x + sz, y + sz); mono.draw(c) }
                    c.restore()
                }
            }
            File(out, "launcher_icon_${if (dark) "dark" else "light"}.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun composeShot(name: String, dark: Boolean, h: Int, content: @androidx.compose.runtime.Composable () -> Unit) {
        mode(dark)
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
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        // the live notification preview is a real RemoteViews TextView tree: same off-window scroll quirk as [deviceFont]
        fun unscroll(v: View) { if (v is android.widget.TextView && v !is android.widget.Chronometer) { v.setHorizontallyScrolling(false); v.maxLines = if (v.maxLines in 2..10) v.maxLines else 1 }
            if (v is ViewGroup) for (i in 0 until v.childCount) unscroll(v.getChildAt(i)) }
        unscroll(act.window.decorView)
        // a few frames: text that measures itself (AutoText) settles over more than one layout pass
        repeat(6) { org.robolectric.shadows.ShadowLooper.idleMainLooper(20, java.util.concurrent.TimeUnit.MILLISECONDS) }
        saveFixed(name, act.window.decorView, 1080, h, if (dark) 0xFF101114.toInt() else Color.WHITE)
    }

    @Test fun settingsScreen() {
        val app = ir.konkur.planner.data.AppPrefs().let { it.copy(v7 = it.v7.copy(tone = "HARSH", myWhy = "می‌خوام معلم بشم", myWho = "مادرم")) }
        for (dark in listOf(false, true)) composeShot("settings_v7_${if (dark) "dark" else "light"}", dark, 8600) {
            androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.padding(16.dp)) {
                ir.konkur.planner.ui.screens.V7SettingsContent0(this, app, now)
            }
        }
    }

    @Test fun allLessonsScreen() {
        val today = 20_400L
        fun row(u: String, s: String, t: String, read: Boolean, next: Long?, off: Int?) =
            ir.konkur.planner.data.LessonIndex.Row(u, s, t, read, if (read) today - 3 else null, next, off, if (read) 2 else 0, if (next != null) 6 else 0)
        val rows = listOf(row("a1", "arabic", "عربی یازدهم درس ۳", true, today, 2), row("a2", "arabic", "عربی یازدهم درس ۴", true, today + 4, 4),
            row("a3", "arabic", "عربی یازدهم درس ۵", false, null, null), row("h1", "history", "تاریخ دهم درس ۴", true, today + 12, 12),
            row("h2", "history", "تاریخ دهم درس ۵", true, null, null))
        for (dark in listOf(false, true)) composeShot("all_lessons_${if (dark) "dark" else "light"}", dark, 2340) {
            ir.konkur.planner.ui.screens.AllLessonsScreen({}, rows, today) { mapOf("arabic" to "عربی", "history" to "تاریخ")[it] ?: it }
        }
    }

    /** v8b: the «چقدر جا می‌شود؟» screen with the numbers V8DataTest.feasibilityIsComputedAndHonest printed for the user's plan */
    @Test fun feasibilityScreen() {
        val lines = listOf(ir.konkur.engine.Feasibility.headline(0, 0.28, "حدود ۲۸٪ دور اول"),
            "یک دور کامل همه‌ی درس‌ها: حدود ۱۱۲۷ ساعت خواندن و تست", "وقت تو تا کنکور با این برنامه: حدود ۱۱۱۸ ساعت",
            "از این وقت حدود ۳۱۸ ساعت به خواندن اول و تست درس‌ها می‌رسد؛ بقیه مرور و آزمون است",
            "۱۰۲ درس کامل خوانده می‌شود و ۲۴۶ درس فقط آشنایی سریع", "اگر ساعت‌ها در حد این هفته بماند: حدود ۶٪ دور اول",
            "برای یک دور کامل تا کنکور روزی حدود ۴٫۳ ساعت فقط برای دور اول لازم است",
            "درس‌های پربازده اول می‌آیند؛ هر ساعت بیشتر، درس کامل بیشتری اضافه می‌کند")
        val f = ir.konkur.planner.data.V5Feas(67620, 67080, 264, 0.28, 0, 256, 253, 102, 246, lines)
        for (dark in listOf(false, true)) composeShot("feasibility_${if (dark) "dark" else "light"}", dark, 1900) {
            androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.padding(16.dp)) {
                FeasibilityContent(f)
            }
        }
    }

    /** v8b regression (audit crash 3): BarChart with no labels / no series must draw without throwing */
    @Test fun barChartEmptyDoesNotCrash() {
        composeShot("barchart_empty_light", false, 600) {
            androidx.compose.foundation.layout.Column {
                ir.konkur.planner.ui.components.BarChart(emptyList(), emptyList())
                ir.konkur.planner.ui.components.BarChart(emptyList(), listOf(ir.konkur.planner.ui.components.Series("x", androidx.compose.ui.graphics.Color.Red, emptyList())))
            }
        }
    }
}
