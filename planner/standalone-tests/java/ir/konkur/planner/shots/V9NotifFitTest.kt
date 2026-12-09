package ir.konkur.planner.shots

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.text.TextPaint
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.test.core.app.ApplicationProvider
import ir.konkur.planner.R
import ir.konkur.planner.notify.*
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * v9 (the user's device screenshots, 16:17 + 16:37): notification text never ends in «…». The LONGEST real lesson titles of
 * books.json, through the notification text builder and the real layouts, at a 360dp-wide phone:
 *  - expanded / heads-up: title 1 line, detail and «بعدی» ≤ 2 lines, every word kept (TextView path and the
 *    Android 12+ bitmap path, measured with StaticLayout at the real column width);
 *  - collapsed: ≤ 64dp, one line each, no «…».
 * PNGs (collapsed + expanded) go to dist/v9-screens.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "fa-w360dp-h780dp-xxhdpi", shadows = [FixVirtualDeviceManager::class])
class V9NotifFitTest {
    private val ctx: Context get() = ApplicationProvider.getApplicationContext()
    private val out = File(System.getProperty("konkur.v9screens") ?: "/workspace/konkur/dist/v9-screens").also { it.mkdirs() }
    private fun dp(v: Float) = (v * ctx.resources.displayMetrics.density).toInt()

    /**
     * The longest titles a notification really gets: the engine's one-line block title ([ir.konkur.engine.V7Titles.title],
     * stored as shortTitle and used by Titles.block) over every block of the default plan, books with the longest names
     * («عربی، زبان قرآن ۲ ویژهٔ علوم انسانی», «تاریخ ۳ - ایران و جهان معاصر») included.
     */
    private fun longestTitles(n: Int): List<String> {
        fun raw(f: String): String? = listOf(File("data/$f"), File("app/data/$f"), File("/workspace/konkur/app/app/data/$f")).firstOrNull { it.exists() }?.readText()
        val d = ir.konkur.engine.StudyDataLoader.load(raw("books.json"), raw("exam.json"), raw("holidays.json"), raw("methodology.json"), raw("exclusions.json"), raw("standards.json"),
            raw("strategy.json"), raw("strategy_v4.json"), raw("strategy_v5.json"), raw("levels.json"), raw("prereqs.json"), raw("rampup.json"), raw("prereqs_audit.json"))
        val base = ir.konkur.engine.UserProfile.applyPreset(ir.konkur.engine.UserProfile(target = ir.konkur.engine.Target.BOTH, onboardingDone = true), ir.konkur.engine.Preset.SOLDIER_TEACHER)
        val plan = ir.konkur.engine.Planner(d).plan(ir.konkur.engine.PlanInput(base.copy(levels = d.subjects.associate { it.id to ir.konkur.engine.Level.ZERO }),
            ir.konkur.engine.PlanSettings(), ir.konkur.engine.JalaliDate(1405, 9, 9).toEpochDay()))
        return plan.blocks.map { ir.konkur.engine.V7Titles.title(it) }.distinct().sortedByDescending { it.length }.take(n)
    }

    private val vz by lazy { ctx.resources.getFont(R.font.vazirmatn_regular) }
    private val vzB by lazy { ctx.resources.getFont(R.font.vazirmatn_bold) }
    private fun font(v: View) {
        if (v is android.widget.TextView && v !is android.widget.Chronometer) { v.typeface = if (v.typeface?.isBold == true) vzB else vz; v.setHorizontallyScrolling(false); if (v.maxLines !in 2..10) v.maxLines = 1; v.ellipsize = null }
        if (v is ViewGroup) for (i in 0 until v.childCount) font(v.getChildAt(i))
    }

    private fun render(card: NotifCard, big: Boolean, name: String): Pair<View, Int> {
        val s = NotifRender.spec(card, "card", TextAlign.RIGHT, ir.konkur.planner.ui.theme.subjectArgb(card.subject), 0xFF5B6CF0.toInt())
        val layout = if (big) NotifRender.big(s.style.family, TextAlign.RIGHT) else NotifRender.small(TextAlign.RIGHT)
        val rv = NotifRender.fill(ctx, layout, NotifRender.plainCard(s, 34), big, { null }, System.currentTimeMillis())
        val frame = FrameLayout(ctx)
        val v = rv.apply(ctx, frame).also { font(it) }
        frame.addView(v)
        // the custom view's width on a 360dp phone: screen minus the system card's margins and padding (2 × 16 + 2 × 12dp)
        val w = dp(360f) - dp(56f)
        frame.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
        frame.layout(0, 0, w, frame.measuredHeight)
        val b = Bitmap.createBitmap(w + dp(24f), frame.measuredHeight + dp(24f), Bitmap.Config.ARGB_8888)
        val c = Canvas(b); c.drawColor(0xFFEEF0F4.toInt()); c.translate(dp(12f).toFloat(), dp(12f).toFloat()); frame.draw(c)
        File(out, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return v to frame.measuredHeight
    }

    private fun problems(name: String, v: View, out: MutableList<String>) {
        if (v.visibility != View.VISIBLE) return
        if (v is android.widget.TextView && v !is android.widget.Chronometer && v.text.isNotEmpty() && v.width > 0) {
            val avail = v.width - v.totalPaddingLeft - v.totalPaddingRight
            val lines = android.text.StaticLayout.Builder.obtain(v.text, 0, v.text.length, v.paint, avail).build().lineCount
            // v9.2: the collapsed «هم‌اکنون» line (nv_meta_txt, maxLines 1) is a real TextView at 14sp that is never shrunk —
            // in the ≤ 64dp collapsed view it shows its first line (whole words); the expanded view carries all of it
            val collapsedMeta = v.id == R.id.nv_meta_txt && v.maxLines == 1
            if (lines > v.maxLines.coerceAtMost(10) && !collapsedMeta) out += "$name «${v.text}» $lines lines > ${v.maxLines}"
            if (v.text.contains('…')) out += "$name «${v.text}» has …"
        }
        if (v is android.widget.ImageView && v.drawable is android.graphics.drawable.BitmapDrawable && (v.contentDescription?.length ?: 0) > 0) {
            // bitmap text (Android 12+): its description is the full text; the bitmap must be no wider than its box
            val bw = (v.drawable as android.graphics.drawable.BitmapDrawable).bitmap.width
            if (v.width in 1 until bw - 2) out += "$name bitmap «${v.contentDescription}» ${bw}px > box ${v.width}px"
        }
        if (v is ViewGroup) for (i in 0 until v.childCount) problems(name, v.getChildAt(i), out)
    }

    @Test fun longestLessonTitlesFitWithoutEllipsis() {
        val titles = longestTitles(6)
        println("longest titles: ${titles.map { it.length }}")
        val bad = mutableListOf<String>()
        // the bitmap path: every word kept at the real column width (title 1 line, detail / next 2 lines)
        val col = NotifRender.textWidthPx(ctx, dp(360f))
        val p = TextPaint().apply { typeface = vz; textSize = 13f * ctx.resources.displayMetrics.scaledDensity }
        titles.forEachIndexed { i, t ->
            val end = NotifTexts.end(t, "بعدی · ${titles[(i + 1) % titles.size]} · ۱۷:۲۵", "literature", false)
            val start = NotifTexts.start(t, "۴۵", "۱۷:۱۵", "بعدی · ${titles[(i + 2) % titles.size]} · ۱۷:۲۵", "literature")
            for ((k, c) in listOf("end" to end, "start" to start)) {
                for (line in listOfNotNull(c.meta, c.next)) {
                    val txt = Notifications.rtl(line)
                    val fit = NotifText.fit(txt, TextPaint(p), col, 2)
                    if (fit.replace(" ", "") != txt.trimEnd('،', ' ', '—', '·').replace(" ", "")) bad += "bitmap $k#$i: «$txt» → «$fit»"
                }
                val hp = TextPaint().apply { typeface = vzB; textSize = 15.5f * ctx.resources.displayMetrics.scaledDensity }
                val h = Notifications.rtl(c.headline)
                if (NotifText.fit(h, hp, col, 1) != h.trimEnd('،', ' ', '—', '·')) bad += "title $k#$i: «$h» does not fit one line"
                val (bv, _) = render(c, true, if (i == 0) "notif_fit_${k}_expanded" else "tmp_fit")
                problems("$k#$i expanded", bv, bad)
                val (sv, sh) = render(c, false, if (i == 0) "notif_fit_${k}_collapsed" else "tmp_fit")
                problems("$k#$i collapsed", sv, bad)
                if (sh > dp(64f)) bad += "$k#$i collapsed ${sh / ctx.resources.displayMetrics.density}dp > 64dp"
            }
        }
        File(out, "tmp_fit.png").delete()
        bad.forEach { println("FIT: $it") }
        assertTrue("notification text cut: ${bad.take(8)}", bad.isEmpty())
    }
}
