package ir.konkur.planner.notify

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import kotlin.math.ceil
import kotlin.math.min

/**
 * v9: notification text drawn in the app's Typeface (the shade ignores res/font on many phones).
 * ALPHA_8 mask (tinted by the ImageView colour filter, so day/night colours work), RTL. Measured with StaticLayout at the
 * REAL available width [capPx]: wraps up to [maxLines] lines; only if that is not enough the size shrinks to 85 %, then
 * trailing words are dropped — never «…». Bitmap density = the screen's, so it is laid out at its real size.
 */
object NotifText {
    fun layout(text: String, p: TextPaint, width: Int, maxLines: Int): StaticLayout =
        StaticLayout.Builder.obtain(text, 0, text.length, p, width).setTextDirection(TextDirectionHeuristics.RTL)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).setMaxLines(maxLines + 1).setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY).build()

    /** the text that fits [maxLines] lines at [cap] px (shrinking the paint to ≥ 85 % first); same text when it fits */
    fun fit(text: String, p: TextPaint, cap: Int, maxLines: Int, minScale: Float = 0.85f): String {
        val size0 = p.textSize
        fun fits(t: String) = layout(t, p, cap, maxLines).lineCount <= maxLines && (maxLines > 1 || Layout.getDesiredWidth(t, p) <= cap)
        while (!fits(text) && p.textSize > size0 * minScale) p.textSize *= 0.96f
        var words = text.split(' ')
        while (words.size > 1 && !fits(words.joinToString(" "))) words = words.dropLast(1)
        return words.joinToString(" ").trimEnd('،', ' ', '—', '·')
    }

    fun render(ctx: Context, text: String, sizePx: Float, tf: Typeface, capPx: Int, maxLines: Int = 1): Bitmap? {
        if (text.isBlank()) return null
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply { typeface = tf; textSize = sizePx; color = Color.WHITE; textLocale = ir.konkur.planner.art.Fonts.FA }
        val cap = capPx.coerceIn(16, 2400)
        val t = fit(text, p, cap, maxLines)
        val one = Layout.getDesiredWidth(t, p)
        val w = if (one <= cap) (ceil(one).toInt() + 2).coerceAtMost(cap).coerceAtLeast(4) else cap
        val sl = layout(t, p, w, maxLines)
        val h = sl.height.coerceAtLeast(1)
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ALPHA_8)
        b.density = ctx.resources.displayMetrics.densityDpi
        sl.draw(Canvas(b))
        return b
    }

    /** v9.2: the layout of a button label — exactly one line (the box is as wide as the text), centred, RTL */
    fun labelLayout(text: String, p: TextPaint): StaticLayout {
        val w = (ceil(Layout.getDesiredWidth(text, p)).toInt() + 2).coerceIn(4, 4000)
        return StaticLayout.Builder.obtain(text, 0, text.length, p, w).setTextDirection(TextDirectionHeuristics.RTL)
            .setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(false).setMaxLines(1).build()
    }

    /**
     * v9.2 button label (testPhone: «۵ دقیقه بیشتر» was wrapped to two lines): always ONE line at [sizePx] — the caller picks
     * a size at which it fits its pill ([NotifRender.buttonLabelSizesPx]); never wrapped, never «…», no word dropped.
     */
    fun renderLabel(ctx: Context, text: String, sizePx: Float, tf: Typeface): Bitmap? {
        if (text.isBlank()) return null
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply { typeface = tf; textSize = sizePx; color = Color.WHITE; textLocale = ir.konkur.planner.art.Fonts.FA }
        val sl = labelLayout(text, p)
        val b = Bitmap.createBitmap(sl.width, sl.height.coerceAtLeast(1), Bitmap.Config.ALPHA_8)
        b.density = ctx.resources.displayMetrics.densityDpi
        sl.draw(Canvas(b))
        return b
    }
}
