package ir.konkur.planner.notify

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.os.SystemClock
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import android.util.LruCache
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import ir.konkur.planner.R
import ir.konkur.planner.art.Fonts
import kotlin.math.ceil

/**
 * MyAppCfu 2026-12-22 (the user: the app font is not used, «متن دو تیکه میشه», the parts must be separate): the session
 * notification as SEPARATE parts ([NotifPrefs.Part]) in a DecoratedCustomViewStyle — collapsed and expanded have the same
 * structure; expanded adds the status and «بعدی …» lines.
 *  - every word is an ALPHA_8 bitmap drawn in the chosen font with StaticLayout (RTL, Persian digits, bidi-isolated clocks),
 *    tinted with a day / night colour pair — works the same on Android 8.1 (the shade ignores res/font in TextViews);
 *  - text is never cut mid-phrase: a part first shrinks (down to [MIN_SCALE]), then wraps onto another line; only a part
 *    that still cannot fit at the smallest size is ended with «…» (never seen at the default sizes, also on 240×320);
 *  - the remaining time is the system Chronometer counting down by itself (API 24+), next to the word «مانده»;
 *  - every container has layoutDirection=rtl and explicit gravity, so nothing flips on an English-language phone.
 */
object NotifLayoutViews {
    private const val TITLE_SP = 14f
    private const val CELL_SP = 12.5f
    private const val DETAIL_SP = 12.5f
    private const val MIN_SCALE = 0.72f
    private const val DAY_FG = 0xFF1B1C1F.toInt(); private const val NIGHT_FG = 0xFFEDEEF0.toInt()
    private const val DAY_FG2 = 0xFF41444C.toInt(); private const val NIGHT_FG2 = 0xFFC9CCD3.toInt()

    private val cache = object : LruCache<String, Bitmap>(4 * 1024 * 1024) { override fun sizeOf(key: String, value: Bitmap) = value.byteCount }

    /** test / debug hook: every text drawn (part key, text) */
    @Volatile var onText: ((String, String) -> Unit)? = null

    private fun paint(tf: Typeface, sizePx: Float) = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        typeface = tf; textSize = sizePx; color = Color.WHITE; textLocale = Fonts.FA
    }

    private fun layout(t: CharSequence, p: TextPaint, w: Int, maxLines: Int, ellipsize: Boolean): StaticLayout {
        val b = StaticLayout.Builder.obtain(t, 0, t.length, p, w.coerceAtLeast(4)).setTextDirection(TextDirectionHeuristics.RTL)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY)
        if (ellipsize) b.setMaxLines(maxLines).setEllipsize(TextUtils.TruncateAt.END)
        return b.build()
    }

    /**
     * [text] in at most [maxLines] lines of [cap] px: shrinks first (one line preferred), then wraps at word boundaries; the
     * last resort at [MIN_SCALE] is «…». Returns the bitmap (its width = the text's own width, so gravity places it).
     */
    fun fit(ctx: Context, text: String, tf: Typeface, sizePx: Float, cap: Int, maxLines: Int, key: String): Bitmap? =
        // MyAppCfu 2026-12-22 (the user: «ناقص میوفتن»): never «…» — shrink, then wrap between words, then more lines
        NotifCardViews.fit(ctx, text, tf, sizePx, sizePx * MIN_SCALE, cap, maxLines, key)

    private fun tint(ctx: Context, rv: RemoteViews, id: Int, day: Int, night: Int) {
        if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(id, "setColorFilter", day, night)
        else rv.setInt(id, "setColorFilter", if (NotifFace.dark(ctx)) night else day)
    }

    private fun suffix(a: NotifPrefs.Align) = when (a) { NotifPrefs.Align.RIGHT -> "r"; NotifPrefs.Align.CENTER -> "c"; NotifPrefs.Align.LEFT -> "l" }
    private fun lineLayout(a: NotifPrefs.Align) = when (a) { NotifPrefs.Align.RIGHT -> R.layout.nf2_line_r; NotifPrefs.Align.CENTER -> R.layout.nf2_line_c; NotifPrefs.Align.LEFT -> R.layout.nf2_line_l }
    private fun cellLayout(a: NotifPrefs.Align) = when (a) { NotifPrefs.Align.RIGHT -> R.layout.nf2_cell_r; NotifPrefs.Align.CENTER -> R.layout.nf2_cell_c; NotifPrefs.Align.LEFT -> R.layout.nf2_cell_l }
    private fun cdLine(a: NotifPrefs.Align) = when (a) { NotifPrefs.Align.RIGHT -> R.layout.nf2_cd_line_r; NotifPrefs.Align.CENTER -> R.layout.nf2_cd_line_c; NotifPrefs.Align.LEFT -> R.layout.nf2_cd_line_l }
    private fun cdCell(a: NotifPrefs.Align) = when (a) { NotifPrefs.Align.RIGHT -> R.layout.nf2_cd_cell_r; NotifPrefs.Align.CENTER -> R.layout.nf2_cd_cell_c; NotifPrefs.Align.LEFT -> R.layout.nf2_cd_cell_l }

    /** the text of one part (null = nothing to show for this card) */
    fun partText(card: NotifCard, part: NotifPrefs.Part, prefs: NotifPrefs): String? {
        val k = card.cells
        return when (part) {
            NotifPrefs.Part.NAME -> card.what ?: card.headline
            NotifPrefs.Part.START -> k?.start
            NotifPrefs.Part.LENGTH -> if (prefs.lengthAsRange) (k?.range ?: k?.length) else (k?.length ?: k?.range)
            NotifPrefs.Part.LEFT -> k?.leftText
        }?.takeIf { it.isNotBlank() }
    }

    /** the live countdown target of the LEFT part (null = show its fixed text) */
    fun countdown(card: NotifCard, prefs: NotifPrefs, now: Long = System.currentTimeMillis()): Long? =
        card.cells?.leftTo?.takeIf { prefs.countdown && it > now + 1_000L }

    /**
     * collapsed + expanded views of a session-style [card] in [family] following [prefs] (layout, parts, size). [accent] =
     * the countdown colour (light / dark readable pair is derived).
     */
    fun views(ctx: Context, card: NotifCard, family: String, weight: Int, prefs: NotifPrefs, accent: Int): Pair<RemoteViews, RemoteViews> {
        val dm = ctx.resources.displayMetrics
        val cap0 = NotifFace.columnPx(ctx)
        val tfTitle = Fonts.get(ctx, family, (weight + 2).coerceAtMost(3))
        val tfText = Fonts.get(ctx, family, weight)
        val now = System.currentTimeMillis()
        val parts = prefs.parts()
        val top = parts.filter { it.row == 0 }
        val bottom = parts.filter { it.row == 1 }
        val to = countdown(card, prefs, now)
        val accDay = ir.konkur.planner.art.Col.readable(accent, 0xFFFFFFFF.toInt())
        val accNight = ir.konkur.planner.art.Col.readable(accent, 0xFF1F2024.toInt())
        val details = listOfNotNull(card.status, card.next).filter { it.isNotBlank() }.map { Notifications.rtl(it) }

        fun build(big: Boolean, k: Float): Pair<RemoteViews, Int> {
            val root = RemoteViews(ctx.packageName, R.layout.nf2_root)
            root.removeAllViews(R.id.nf2_rows)
            var h = 0
            val sc = prefs.scale() * k
            fun textPart(container: RemoteViews, containerId: Int, layoutId: Int, text: String, tf: Typeface, sp: Float, cap: Int, lines: Int, keyName: String, title: Boolean): Int {
                val v = RemoteViews(ctx.packageName, layoutId)
                val t = Notifications.rtl(text)
                val bmp = fit(ctx, t, tf, sp * sc * dm.scaledDensity, cap, lines, keyName) ?: return 0
                v.setImageViewBitmap(R.id.nf2_img, bmp); v.setContentDescription(R.id.nf2_img, t)
                tint(ctx, v, R.id.nf2_img, if (title) DAY_FG else DAY_FG2, if (title) NIGHT_FG else NIGHT_FG2)
                container.addView(containerId, v)
                return bmp.height
            }
            fun countdownPart(container: RemoteViews, containerId: Int, layoutId: Int, label: String, target: Long, bigText: Boolean, cap: Int,
                              textLayout: Int): Int {
                if (!ChronoPick.live()) {
                    // Persian digits: the shade's Chronometer can only show the phone's Latin digits → whole minutes drawn by us,
                    // re-drawn each minute ([CountdownTick]); value and label never cut (stacked when the cell is narrow)
                    val v = RemoteViews(ctx.packageName, textLayout)
                    val sp = CELL_SP * sc * (if (bigText) 1.8f else 1.08f) * dm.scaledDensity
                    val bmp = NotifCardViews.leftCell(ctx, NotifCardViews.leftValue(target - System.currentTimeMillis()), label, tfTitle, sp, cap, "cd$bigText") ?: return 0
                    v.setImageViewBitmap(R.id.nf2_img, bmp); v.setContentDescription(R.id.nf2_img, label)
                    tint(ctx, v, R.id.nf2_img, accDay, accNight)
                    container.addView(containerId, v)
                    return bmp.height
                }
                val v = RemoteViews(ctx.packageName, layoutId)
                v.setChronometer(R.id.nf2_chrono, SystemClock.elapsedRealtime() + (target - System.currentTimeMillis()), null, true)
                if (Build.VERSION.SDK_INT >= 24) v.setChronometerCountDown(R.id.nf2_chrono, true)
                val sp = CELL_SP * sc * (if (bigText) 1.8f else 1f)
                v.setTextViewTextSize(R.id.nf2_chrono, TypedValue.COMPLEX_UNIT_SP, sp)
                if (Build.VERSION.SDK_INT >= 31) v.setColorInt(R.id.nf2_chrono, "setTextColor", accDay, accNight)
                else v.setTextColor(R.id.nf2_chrono, if (NotifFace.dark(ctx)) accNight else accDay)
                val lbl = fit(ctx, Notifications.rtl(label), tfText, CELL_SP * sc * dm.scaledDensity, (cap * 0.5f).toInt(), 2, "lbl")
                if (lbl != null) { v.setImageViewBitmap(R.id.nf2_lbl, lbl); v.setContentDescription(R.id.nf2_lbl, label); tint(ctx, v, R.id.nf2_lbl, DAY_FG2, NIGHT_FG2) }
                else v.setViewVisibility(R.id.nf2_lbl, View.GONE)
                container.addView(containerId, v)
                return (sp * dm.scaledDensity * 1.3f).toInt()
            }
            fun part(container: RemoteViews, containerId: Int, s: NotifPrefs.PartSpec, cap: Int, line: Boolean, nameLines: Int): Int {
                if (s.part == NotifPrefs.Part.LEFT && to != null) {
                    val label = card.cells?.leftLabel ?: SessionCard.LEFT
                    return countdownPart(container, containerId, if (line) cdLine(s.align) else cdCell(s.align), label, to, s.big, cap,
                        if (line) lineLayout(s.align) else cellLayout(s.align))
                }
                val text = partText(card, s.part, prefs) ?: return 0
                val isName = s.part == NotifPrefs.Part.NAME
                if (isName) {
                    // the title as two fields: subject + activity (bold), then the lesson (smaller) — never one ragged block
                    val (t1, t2) = if (card.what != null) SessionCard.splitTitle(text) else (text to null)
                    val titleSp = TITLE_SP * (if (s.big) 1.5f else 1f)
                    if (line) {
                        var hh = textPart(container, containerId, lineLayout(s.align), t1, tfTitle, titleSp, cap, if (big) 2 else 1, "N1${suffix(s.align)}", true)
                        if (t2 != null && big) hh += textPart(container, containerId, lineLayout(s.align), t2, tfText, titleSp * 0.88f, cap, 2, "N2${suffix(s.align)}", false)
                        return hh
                    }
                    val layoutId = if (bottom.size == 2 && s.align == NotifPrefs.Align.RIGHT) R.layout.nf2_cell2_r else cellLayout(s.align)
                    val v = RemoteViews(ctx.packageName, layoutId)
                    // a narrow cell: subject / activity / lesson each on its own line, each shrunk to one line first
                    val px1 = titleSp * sc * dm.scaledDensity
                    val pieces = NotifCardViews.titlePieces(t1, tfTitle, px1, cap).map { Triple(it, tfTitle, px1) } +
                        listOfNotNull(t2?.takeIf { big }?.let { Triple(it, tfText, px1 * 0.86f) })
                    val al = when (s.align) { NotifPrefs.Align.RIGHT -> android.text.Layout.Alignment.ALIGN_NORMAL; NotifPrefs.Align.CENTER -> android.text.Layout.Alignment.ALIGN_CENTER; else -> android.text.Layout.Alignment.ALIGN_OPPOSITE }
                    val bmp = NotifCardViews.stack(ctx, pieces, cap, "Nc${suffix(s.align)}", al) ?: return 0
                    v.setImageViewBitmap(R.id.nf2_img, bmp); v.setContentDescription(R.id.nf2_img, text)
                    tint(ctx, v, R.id.nf2_img, DAY_FG, NIGHT_FG)
                    container.addView(containerId, v)
                    return bmp.height
                }
                val layoutId = if (line) lineLayout(s.align) else if (isName && bottom.size == 2 && s.align == NotifPrefs.Align.RIGHT) R.layout.nf2_cell2_r else cellLayout(s.align)
                return textPart(container, containerId, layoutId, text, if (isName) tfTitle else tfText,
                    (if (isName) TITLE_SP else CELL_SP) * (if (s.big) 1.5f else 1f), cap, if (isName) nameLines else 2, "${s.part}${suffix(s.align)}", isName)
            }
            top.forEach { s -> h += part(root, R.id.nf2_rows, s, cap0, true, if (big) 4 else 2) }
            if (bottom.isNotEmpty()) {
                val row = RemoteViews(ctx.packageName, R.layout.nf2_row)
                row.removeAllViews(R.id.nf2_cells)
                val weights = bottom.map { if (it.part == NotifPrefs.Part.NAME && bottom.size == 2 && it.align == NotifPrefs.Align.RIGHT) 2 else 1 }
                val unit = (cap0 - (bottom.size - 1) * (6 * dm.density).toInt()) / weights.sum().coerceAtLeast(1)
                var rowH = 0
                bottom.forEachIndexed { i, s -> rowH = maxOf(rowH, part(row, R.id.nf2_cells, s, unit * weights[i], false, if (big) 3 else 2)) }
                root.addView(R.id.nf2_rows, row)
                h += rowH + (2 * dm.density).toInt()
            }
            if (big) details.forEachIndexed { i, d ->
                h += textPart(root, R.id.nf2_rows, R.layout.nf2_line_r, d, tfText, DETAIL_SP, cap0, 3, "d$i", false)
            }
            return root to h
        }
        // the collapsed card must fit the shade's collapsed height (≈ 48dp of content): everything shrinks together
        val maxH = (46 * dm.density).toInt()
        var k = 1f
        var small = build(false, k)
        // MyAppCfu 2026-12-22: never below 85 % (the user: text was too tiny on the Hanofer); the lesson line is already dropped
        while (small.second > maxH && k > 0.86f) { k *= 0.95f; small = build(false, k) }
        return small.first to build(true, 1f).first
    }
}
