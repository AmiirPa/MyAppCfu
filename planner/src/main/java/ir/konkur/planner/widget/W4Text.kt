package ir.konkur.planner.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import ir.konkur.planner.R
import ir.konkur.planner.art.Fonts
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * v6: widget text in the app's fonts.
 *
 * Launchers inflate RemoteViews with a restricted context, and TextView ignores android:fontFamily="@font/…" there,
 * so every widget fell back to the system font (the v5 bug). Here each text is drawn into an ALPHA_8 bitmap with the
 * chosen Typeface and shown in the twin ImageView «<id>_img» (tools/gen_widget_textimg.py); its colour is a tint, so
 * the day/night automatic colours of Android 12+ still work. TextView stays as the fallback (Android < 12 or the
 * setting «فونت سیستم»). Chronometer and the notification shade cannot use custom fonts.
 */
object W4Text {
    enum class Mode {
        /** full content width, the alignment is drawn inside the bitmap */
        FULL,
        /** natural width (capped), start-aligned slot (fitEnd = right side in RTL) */
        TIGHT,
        /** natural width, centred slot */
        CENTER,
        /** auto-size: drawn large, the ImageView scales it down to fit (fitCenter) */
        FIT
    }
    class Spec(val img: Int, val mode: Mode, val sp: Float, val bold: Boolean, val maxLines: Int = 1)

    val SPEC: Map<Int, Spec> = mapOf(
        R.id.h_title to Spec(R.id.h_title_img, Mode.TIGHT, 13f, true),
        R.id.h_sub to Spec(R.id.h_sub_img, Mode.TIGHT, 11f, false),
        R.id.l_text to Spec(R.id.l_text_img, Mode.FULL, 13f, false),
        R.id.b_value to Spec(R.id.b_value_img, Mode.FIT, 64f, true),
        R.id.b_caption to Spec(R.id.b_caption_img, Mode.FULL, 12f, false),
        R.id.r_title to Spec(R.id.r_title_img, Mode.TIGHT, 13f, true),
        R.id.r_tail to Spec(R.id.r_tail_img, Mode.TIGHT, 11.5f, false),
        R.id.s_value to Spec(R.id.s_value_img, Mode.FIT, 30f, true),
        R.id.s_label to Spec(R.id.s_label_img, Mode.CENTER, 11f, false),
        R.id.g_value to Spec(R.id.g_value_img, Mode.FIT, 26f, true),
        R.id.g_label to Spec(R.id.g_label_img, Mode.CENTER, 11f, false),
        R.id.a_label to Spec(R.id.a_label_img, Mode.TIGHT, 12f, true),
        R.id.a_value to Spec(R.id.a_value_img, Mode.TIGHT, 11.5f, false),
        R.id.c_label to Spec(R.id.c_label_img, Mode.CENTER, 10.5f, false),
        R.id.k_text to Spec(R.id.k_text_img, Mode.FIT, 14f, false),
        R.id.n_text to Spec(R.id.n_text_img, Mode.FIT, 14f, true)
    )

    /** bitmap text works from Android 12 (setViewLayoutHeight); older phones keep the TextView */
    fun supported(): Boolean = Build.VERSION.SDK_INT >= 31

    fun typeface(ctx: Context, family: String, weight: Int, bold: Boolean): Typeface {
        val w = if (bold) max(2, weight + 1).coerceAtMost(3) else weight.coerceIn(0, 3)
        return Fonts.get(ctx, family, w)
    }

    /** v13: vertical bitmap padding as a share of the size (the font's own ascent / descent already hold accents and harakat) */
    const val PAD_K = 0.06f
    /** height in px of a one-line bitmap of a font with line height [lineH] at [sizePx] (StaticLayout height + padding) */
    fun bmpH(lineH: Float, sizePx: Float): Int = (kotlin.math.ceil(lineH).toInt() + 2 * (sizePx * PAD_K).toInt()).coerceAtLeast(4)

    /** v14: Arabic runs of a mixed line — their font, and their colour (null = same as the line; then the bitmap stays an alpha mask) */
    class ArStyle(val tf: Typeface, val color: Int?, val faColor: Int)

    /** v14: [t] with the Arabic runs ([ir.konkur.planner.art.ArabicRuns]) in [ar]'s font (and colour when [colored]) */
    fun spanned(t: CharSequence, ar: ArStyle, colored: Boolean): CharSequence {
        val runs = ir.konkur.planner.art.ArabicRuns.find(t)
        if (runs.isEmpty()) return t
        val sp = android.text.SpannableString(t)
        if (colored) sp.setSpan(android.text.style.ForegroundColorSpan(ar.faColor), 0, t.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        for (r in runs) {
            if (Build.VERSION.SDK_INT >= 28) sp.setSpan(android.text.style.TypefaceSpan(ar.tf), r.start, r.end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            sp.setSpan(android.text.style.LocaleSpan(Fonts.AR), r.start, r.end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            if (colored && ar.color != null) sp.setSpan(android.text.style.ForegroundColorSpan(ar.color), r.start, r.end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return sp
    }

    /** v13 harakat colouring: base / mark / tanween-shadda colours of an ARGB verse bitmap */
    class Marks(val base: Int, val mark: Int, val tanween: Int?)

    /**
     * Draws [t] as an alpha mask (ARGB when [marks] colours the harakat). [widthPx]: FULL = exact width; others = cap.
     * v13: Persian locale on the paint (OpenType locl → Persian ک / ی / digits; [verse] → Arabic); one-line text that is too
     * wide is cut at a WORD boundary with «…» — never shrunk, never cut mid-word; multi-line text uses the font's own line
     * height × [lineMul] and ends with «…» if it still does not fit (callers fit the text first: [measureH]).
     */
    fun draw(ctx: Context, t: CharSequence, sizePx: Float, tf: Typeface, mode: Mode, widthPx: Int, maxLines: Int,
             gravity: Int, lineMul: Float = 1.12f, shadow: Boolean = false, shrinkTo: Float = 1f, ellipsize: Boolean = false,
             verse: Boolean = false, marks: Marks? = null, ar: ArStyle? = null): Bitmap? {
        if (t.isBlank()) return null
        // v14 mixed text: Arabic runs in the Arabic font; with an Arabic colour the bitmap is drawn in colour (ARGB)
        if (ar != null) {
            val colored = ar.color != null && ar.color != ar.faColor
            val sp = spanned(t, ar, colored)
            if (sp !== t) {
                if (!colored) return draw(ctx, sp, sizePx, tf, mode, widthPx, maxLines, gravity, lineMul, shadow, shrinkTo, ellipsize, verse, null, null)
                val mask = draw(ctx, sp, sizePx, tf, mode, widthPx, maxLines, gravity, lineMul, shadow, shrinkTo, ellipsize, verse, null, null) ?: return null
                // same layout drawn in colour: the spans carry the Persian / Arabic colours
                val out = Bitmap.createBitmap(mask.width, mask.height, Bitmap.Config.ARGB_8888)
                val p = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG); p.typeface = tf; p.textSize = sizePx; p.color = ar.faColor; p.textLocale = Fonts.FA
                val str: CharSequence = if (sp.isNotEmpty() && sp[0] != '\u200F') android.text.SpannableStringBuilder("\u200F").append(sp) else sp
                val sl = StaticLayout.Builder.obtain(str, 0, str.length, p, mask.width).setAlignment(alignFor(mode, gravity)).setTextDirection(TextDirectionHeuristics.RTL)
                    .setIncludePad(false).setLineSpacing(0f, if (maxLines > 1) lineMul else 1f).setMaxLines(maxLines.coerceAtLeast(1)).build()
                val c = Canvas(out); c.translate(0f, (sizePx * PAD_K)); sl.draw(c)
                return out
            }
        }
        val loc = if (verse) Fonts.AR else Fonts.FA
        if (shrinkTo < 1f) {
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG); tp.typeface = tf; tp.textLocale = loc
            var sz = sizePx
            while (sz > sizePx * shrinkTo) {
                tp.textSize = sz
                val lay = StaticLayout.Builder.obtain(t, 0, t.length, tp, widthPx.coerceAtLeast(8)).setTextDirection(TextDirectionHeuristics.RTL).build()
                if (lay.lineCount <= maxLines.coerceAtLeast(1)) break
                sz *= 0.95f
            }
            return draw(ctx, t, sz.coerceAtLeast(sizePx * shrinkTo), tf, mode, widthPx, maxLines, gravity, lineMul, shadow, 1f, ellipsize, verse, marks)
        }
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG)
        p.typeface = tf; p.textSize = sizePx; p.color = Color.WHITE; p.textLocale = loc
        if (shadow) p.setShadowLayer(sizePx * 0.08f, 0f, sizePx * 0.05f, Color.argb(160, 255, 255, 255))
        val cap = widthPx.coerceIn(8, 2400)
        val natural = ceil(Layout.getDesiredWidth(t, p)).toInt() + 2
        val w = when (mode) { Mode.FULL -> cap; else -> min(natural, cap).coerceAtLeast(4) }
        var text: CharSequence = t
        if (maxLines <= 1 && natural > w) {
            text = ir.konkur.planner.art.TextFit.wordEllipsize(t.toString()) { s -> Layout.getDesiredWidth(s, p) <= w - 2 }
        }
        // v13 (the user: «+۵ جلسه‌ی دیگر» drawn on the left): the paragraph is RTL and starts with an RLM so a leading «+» / digit
        // never flips it; START / RIGHT / default → the right edge
        if (text.isNotEmpty() && text[0] != '\u200F') text = "\u200F" + text
        val align = alignFor(mode, gravity)
        val padV = (sizePx * PAD_K).toInt()
        fun layout(str: CharSequence, paint: TextPaint) = StaticLayout.Builder.obtain(str, 0, str.length, paint, w)
            .setAlignment(align)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(false)
            .setLineSpacing(0f, if (maxLines > 1) lineMul else 1f)
            .setMaxLines(maxLines.coerceAtLeast(1))
            .setEllipsize(if (maxLines > 1) TextUtils.TruncateAt.END else null)
            .build()
        val sl = layout(text, p)
        val h = (sl.height + padV * 2).coerceIn(4, 1600)
        if (w.toLong() * h > 1_400_000L) return null
        if (marks != null && ir.konkur.planner.art.Harakat.hasMarks(text)) {
            // two-pass harakat colouring (marks have zero advance → the base glyphs of both passes coincide)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp); c.translate(0f, padV.toFloat())
            p.color = marks.mark; sl.draw(c)
            marks.tanween?.let { tc -> layout(ir.konkur.planner.art.Harakat.onlyTanweenShadda(text.toString()), TextPaint(p).apply { color = tc }).draw(c) }
            layout(ir.konkur.planner.art.Harakat.strip(text.toString()), TextPaint(p).apply { color = marks.base }).draw(c)
            return bmp
        }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ALPHA_8)
        val c = Canvas(bmp)
        c.translate(0f, padV.toFloat())
        sl.draw(c)
        return bmp
    }

    /** v13: height in px of [t] laid out like [draw] with unlimited lines (for fitting before drawing) */
    fun measureH(t: CharSequence, sizePx: Float, tf: Typeface, widthPx: Int, lineMul: Float, verse: Boolean = false): Int {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG); p.typeface = tf; p.textSize = sizePx; p.textLocale = if (verse) Fonts.AR else Fonts.FA
        val str = "\u200F" + t
        val sl = StaticLayout.Builder.obtain(str, 0, str.length, p, widthPx.coerceAtLeast(8)).setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(false).setLineSpacing(0f, lineMul).build()
        return sl.height + 2 * (sizePx * PAD_K).toInt()
    }
    fun lineCount(t: CharSequence, sizePx: Float, tf: Typeface, widthPx: Int, verse: Boolean = false): Int {
        val p = TextPaint(Paint.ANTI_ALIAS_FLAG); p.typeface = tf; p.textSize = sizePx; p.textLocale = if (verse) Fonts.AR else Fonts.FA
        return StaticLayout.Builder.obtain(t, 0, t.length, p, widthPx.coerceAtLeast(8)).setTextDirection(TextDirectionHeuristics.RTL).build().lineCount
    }

    /** RTL paragraph: ALIGN_NORMAL = right edge. Only an absolute LEFT (or END in RTL) is drawn on the left. */
    fun alignFor(mode: Mode, gravity: Int): Layout.Alignment {
        val rel = (gravity and Gravity.RELATIVE_LAYOUT_DIRECTION) != 0
        val hg = gravity and Gravity.HORIZONTAL_GRAVITY_MASK
        return when {
            mode == Mode.CENTER || mode == Mode.FIT || hg == Gravity.CENTER_HORIZONTAL -> Layout.Alignment.ALIGN_CENTER
            !rel && hg == Gravity.LEFT -> Layout.Alignment.ALIGN_OPPOSITE
            rel && hg == Gravity.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE   // END in an RTL layout
            else -> Layout.Alignment.ALIGN_NORMAL
        }
    }

    /** puts [bmp] into the twin ImageView of [vid] (TextView hidden), tinted with [day]/[night] */
    fun apply(rv: RemoteViews, vid: Int, spec: Spec, bmp: Bitmap?, day: Int, night: Int?, setHeight: Boolean) {
        if (bmp == null) {
            rv.setTextViewText(vid, ""); rv.setViewVisibility(spec.img, View.GONE); return
        }
        rv.setViewVisibility(vid, View.GONE)
        rv.setViewVisibility(spec.img, View.VISIBLE)
        rv.setImageViewBitmap(spec.img, bmp)
        if (night != null && Build.VERSION.SDK_INT >= 31) rv.setColorInt(spec.img, "setColorFilter", day, night)
        else rv.setInt(spec.img, "setColorFilter", day)
        if (setHeight && Build.VERSION.SDK_INT >= 31) rv.setViewLayoutHeight(spec.img, bmp.height.toFloat(), TypedValue.COMPLEX_UNIT_PX)
        if (bmp.config == Bitmap.Config.ARGB_8888) rv.setInt(spec.img, "setColorFilter", 0)   // v13 coloured harakat: drawn in colour
    }

    fun px(ctx: Context, sp: Float): Float = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, ctx.resources.displayMetrics)
    fun dpPx(ctx: Context, dp: Float): Int = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, ctx.resources.displayMetrics).toInt()
}
