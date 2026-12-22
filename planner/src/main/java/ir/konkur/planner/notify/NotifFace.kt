package ir.konkur.planner.notify

import android.content.Context
import android.content.res.Configuration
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
import android.util.LruCache
import android.view.View
import android.widget.RemoteViews
import ir.konkur.planner.R
import ir.konkur.planner.art.Fonts
import ir.konkur.planner.data.AppPrefs
import kotlin.math.ceil

/**
 * v12 «فونت اعلان و ویجت»: which font notifications and widgets are drawn in.
 *
 * Why the font never applied before (v9–v11, test phone One UI 7 / Android 15): the shade inflates custom views with a
 * restricted context and ignores android:fontFamily="@font/…", so every TextView there is the PHONE font. v11's custom
 * view drew only the title and the button pills as bitmaps; the «هم‌اکنون / تموم‌شده …» line, «بعدی», the progress
 * text and the minute countdown stayed TextViews (NotifRender.fill: «the text itself stays the TextViews») — i.e. the
 * lines the user reads were always in the system font. The font id was also always the app font (no own setting).
 */
object FontPick {
    /** the bundled OFL Persian fonts (res/font), id → name shown in the picker */
    val BUNDLED: List<Pair<String, String>> get() = ir.konkur.planner.art.BUNDLED_FONTS

    /** font family for notifications / widgets; null = the phone font */
    fun family(a: AppPrefs): String? = hostFamily() ?: when (a.notifFont) {
        // MyAppCfu 2026-12-11 (the user: every planner notification in the APP's Persian font, never the phone's): the old
        // «فونت گوشی» choice now also means the app's font; the system template stays only as the fallback if drawing fails.
        // integration: «like the app» = the host app's own Persian font (its «ظاهر» setting) when the planner has it
        "app", "", "system" -> if (a.customFontPath != null) "custom"
            else runCatching { ir.konkur.planner.widget.W4.hostFontOr(ir.konkur.planner.KonkurApp.instance, a.appFont) }.getOrDefault(a.appFont)
        else -> a.notifFont
    }
    /** one look: inside the app its own Persian font, whatever the planner's own notification / imported font says */
    private fun hostFamily(): String? =
        runCatching { ir.konkur.planner.bridge.PlannerSync.hostFontId(ir.konkur.planner.KonkurApp.instance) }.getOrNull()

    fun scale(a: AppPrefs): Float = a.notifFontScale.coerceIn(0.85f, 1.3f)

    /** v12 verse (آیه) font — the existing «verseArabicFont» / «verseSize» prefs, now applied: widget + home verse */
    val VERSE: List<Pair<String, String>> get() = ir.konkur.planner.art.VERSE_FONTS + listOf("system" to "فونت گوشی")
    fun verse(a: AppPrefs): String = when (val v = a.v7.verseArabicFont) { "", "amiri" -> "amiriquran"; else -> v }
    fun verseScale(a: AppPrefs): Float = a.v7.verseSize.coerceIn(0.8f, 1.6f)
    fun weight(a: AppPrefs): Int = a.notifFontWeight.coerceIn(0, 3)
}

/**
 * v12: the chain notification's custom content in the chosen font — DecoratedCustomViewStyle, collapsed ≤ 48dp (title
 * + «subject … ۱۷:۰۶ تا ۱۷:۴۰»), expanded adds the details. Every text element is an ALPHA_8 bitmap drawn with
 * StaticLayout (RTL, Persian digits, ellipsized, the clock range never split), tinted with a day / night colour pair
 * the shade re-resolves itself when the phone switches mode. Bitmaps are cached. No TextView, no buttons: the actions
 * are standard addAction buttons, so they are never clipped.
 */
object NotifFace {
    const val TITLE_SP = 14.5f
    const val LINE_SP = 13f
    const val DETAIL_SP = 13f
    private const val DAY_FG = 0xFF1B1C1F.toInt(); private const val NIGHT_FG = 0xFFEDEEF0.toInt()
    private const val DAY_FG2 = 0xFF4A4D55.toInt(); private const val NIGHT_FG2 = 0xFFC4C7CE.toInt()

    /** test / debug hook: every text element that was drawn as a bitmap (view id, text) */
    @Volatile var onBitmapText: ((Int, String) -> Unit)? = null

    private val cache = object : LruCache<String, Bitmap>(6 * 1024 * 1024) { override fun sizeOf(key: String, value: Bitmap) = value.byteCount }

    /** width of the text column of a decorated custom view (system card margins + padding + large icon + chevron) */
    fun columnPx(ctx: Context): Int {
        val dm = ctx.resources.displayMetrics
        // MyAppCfu 2026-12-22: on a 240×320 phone (Hanofer 5300) the 176dp of insets left almost nothing and the old 160dp
        // floor was WIDER than the real column (the image was squeezed); small screens have smaller insets
        val wDp = dm.widthPixels / dm.density
        val inset = if (wDp < 360f) 104 else 176
        return (dm.widthPixels - (inset * dm.density).toInt()).coerceAtLeast((120 * dm.density).toInt())
    }

    fun dark(ctx: Context) = (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    /** v14: the Persian / Arabic colours and the Arabic font of the notification being built (null colour = automatic day / night) */
    class TypoNow(val faColor: Int?, val arTf: Typeface?, val arColor: Int?)
    @Volatile var typo: TypoNow = TypoNow(null, null, null)

    private fun paint(tf: Typeface, sizePx: Float) = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply { typeface = tf; textSize = sizePx; color = Color.WHITE; textLocale = Fonts.FA }

    /** one bitmap of [text] (RTL), at most [maxLines] lines in [cap] px; the last line ellipsized */
    fun render(ctx: Context, text: String, tf: Typeface, sizePx: Float, cap: Int, maxLines: Int, key: String): Bitmap? {
        if (text.isBlank()) return null
        val ty = typo
        val k = "$key|$sizePx|$cap|$maxLines|${tf.hashCode()}|${ty.arTf?.hashCode()}|${ty.faColor}|${ty.arColor}|$text"
        cache.get(k)?.let { return it }
        val p = paint(tf, sizePx)
        // v14 mixed text: Arabic runs in the Arabic font; in colour (ARGB bitmap) when an Arabic colour is chosen
        val arStyle = ty.arTf?.takeIf { ir.konkur.planner.art.ArabicRuns.hasMarks(text) }?.let { ir.konkur.planner.widget.W4Text.ArStyle(it, ty.arColor, ty.faColor ?: Color.WHITE) }
        val colored = arStyle?.color != null && ty.faColor != null
        val str: CharSequence = arStyle?.let { ir.konkur.planner.widget.W4Text.spanned(text, it, colored) } ?: text
        if (colored) p.color = ty.faColor!!
        val one = Layout.getDesiredWidth(str, p)
        val w = if (one <= cap) (ceil(one).toInt() + 2).coerceIn(4, cap) else cap
        val sl = StaticLayout.Builder.obtain(str, 0, str.length, p, w).setTextDirection(TextDirectionHeuristics.RTL)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).setMaxLines(maxLines)
            .setEllipsize(TextUtils.TruncateAt.END).setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY).build()
        val b = Bitmap.createBitmap(w, sl.height.coerceAtLeast(1), if (colored) Bitmap.Config.ARGB_8888 else Bitmap.Config.ALPHA_8)
        b.density = ctx.resources.displayMetrics.densityDpi
        sl.draw(Canvas(b))
        cache.put(k, b)
        return b
    }

    /** «name … range» on ONE line: the range is kept whole, the name is ellipsized into what is left */
    fun nameAndRange(name: String, range: String?, p: TextPaint, cap: Int): String {
        // v15.1 (D): fitted on the exact string that is drawn (rtl-processed), with a safety margin; the range is never cut
        val r = range?.let { Notifications.rtl(it) }
        val line = NotifStd.fitLine(Notifications.rtl(name), r, cap - 8f, { t -> Layout.getDesiredWidth(t, p) })
        return line
    }

    private fun put(ctx: Context, rv: RemoteViews, id: Int, b: Bitmap?, text: String, day: Int, night: Int) {
        if (b == null) { rv.setViewVisibility(id, View.GONE); return }
        rv.setViewVisibility(id, View.VISIBLE)
        rv.setImageViewBitmap(id, b)
        rv.setContentDescription(id, text)
        val fixed = typo.faColor
        if (b.config == Bitmap.Config.ARGB_8888) rv.setInt(id, "setColorFilter", 0)          // v14: drawn in its own colours
        else if (fixed != null) rv.setInt(id, "setColorFilter", fixed)                        // v14: the chosen Persian colour
        else if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(id, "setColorFilter", day, night)
        else rv.setInt(id, "setColorFilter", if (dark(ctx)) night else day)
        onBitmapText?.invoke(id, text)
    }

    /** collapsed + expanded views for [card] in [family]; extra = expanded-only lines (e.g. «۲۱ دقیقه مانده») */
    fun views(ctx: Context, card: NotifCard, family: String, scale: Float, weight: Int, extra: List<String> = emptyList(), linesOverride: NotifLines.Lines? = null,
              countdownTo: Long? = null): Pair<RemoteViews, RemoteViews> {
        val l = linesOverride ?: NotifLines.of(card)
        val dpx = ctx.resources.displayMetrics.scaledDensity
        val now = System.currentTimeMillis()
        // MyAppCfu: a live system countdown (Chronometer) beside the status line — exact, and never a frozen number
        val chrono = countdownTo?.takeIf { it > now }
        val cap0 = columnPx(ctx)
        val cap = if (chrono != null) (cap0 - (64 * ctx.resources.displayMetrics.density).toInt()).coerceAtLeast((120 * ctx.resources.displayMetrics.density).toInt()) else cap0
        val tfTitle = Fonts.get(ctx, family, (weight + 2).coerceAtMost(3))
        val tfText = Fonts.get(ctx, family, weight)
        // v13: sizes normalized to Vazirmatn's look ([ir.konkur.planner.art.FontNorm]); the collapsed card (title + one line)
        // must fit 48dp minus the card's own padding → both shrink together when a tall font (نستعلیق) would overflow it
        val nT = Fonts.norm(ctx, family, (weight + 2).coerceAtMost(3)); val nX = Fonts.norm(ctx, family, weight)
        var titleSz = TITLE_SP * scale * dpx * nT; var lineSz = LINE_SP * scale * dpx * nX; val detSz = DETAIL_SP * scale * dpx * nX
        run {
            val hT = ir.konkur.planner.art.FontNorm.lineHeight(Fonts.metrics(ctx, family, (weight + 2).coerceAtMost(3)), titleSz)
            val hL = ir.konkur.planner.art.FontNorm.lineHeight(Fonts.metrics(ctx, family, weight), lineSz)
            val k = ir.konkur.planner.art.FontNorm.fitStack(listOf(hT, hL), 44f * ctx.resources.displayMetrics.density)
            titleSz *= k; lineSz *= k
        }
        val title = Notifications.rtl(l.title)
        // MyAppCfu 2026-12-22: the name and the range are joined whole (no word dropped, no «…»); the line wraps instead
        val line = listOfNotNull(Notifications.rtl(l.name).takeIf { it.isNotBlank() }, l.range?.let { Notifications.rtl(it) }).joinToString("، ")
        val details = (l.details + extra).filter { it.isNotBlank() }.map { Notifications.rtl(it) }
        fun build(layout: Int, big: Boolean): RemoteViews {
            val rv = RemoteViews(ctx.packageName, layout)
            put(ctx, rv, R.id.nf_title, NotifLayoutViews.fit(ctx, title, tfTitle, titleSz, cap0, if (big) 4 else 2, "t$family$weight")  /* MyAppCfu: the whole lesson title when expanded */, title, DAY_FG, NIGHT_FG)
            put(ctx, rv, R.id.nf_line, NotifLayoutViews.fit(ctx, line, tfText, lineSz, cap, if (big) 3 else 2, "l$family$weight"), line, DAY_FG2, NIGHT_FG2)
            if (chrono != null) {
                rv.setViewVisibility(R.id.nf_chrono, android.view.View.VISIBLE)
                rv.setChronometer(R.id.nf_chrono, android.os.SystemClock.elapsedRealtime() + (chrono - System.currentTimeMillis()), null, true)
                rv.setChronometerCountDown(R.id.nf_chrono, true)
                if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(R.id.nf_chrono, "setTextColor", DAY_FG, NIGHT_FG)
                else rv.setTextColor(R.id.nf_chrono, if (dark(ctx)) NIGHT_FG else DAY_FG)
            } else rv.setViewVisibility(R.id.nf_chrono, android.view.View.GONE)
            if (big) {
                put(ctx, rv, R.id.nf_detail, details.getOrNull(0)?.let { NotifLayoutViews.fit(ctx, it, tfText, detSz, cap0, 3, "d$family$weight") }, details.getOrNull(0).orEmpty(), DAY_FG2, NIGHT_FG2)
                val rest = details.drop(1).joinToString("\n")
                put(ctx, rv, R.id.nf_next, NotifLayoutViews.fit(ctx, rest, tfText, detSz, cap0, 4, "n$family$weight"), rest, DAY_FG2, NIGHT_FG2)
            }
            return rv
        }
        return build(R.layout.nf_small, false) to build(R.layout.nf_big, true)
    }

    /** settings preview: the collapsed card as one bitmap (title above the line), drawn in [color] */
    fun preview(ctx: Context, card: NotifCard, family: String?, scale: Float, weight: Int, widthPx: Int, color: Int): Bitmap {
        val l = NotifLines.of(card)
        val dpx = ctx.resources.displayMetrics.scaledDensity
        val tfT = if (family == null) Typeface.DEFAULT_BOLD else Fonts.get(ctx, family, (weight + 2).coerceAtMost(3))
        val tf = if (family == null) Typeface.DEFAULT else Fonts.get(ctx, family, weight)
        val pt = paint(tfT, TITLE_SP * scale * dpx).apply { this.color = color }
        val pl = paint(tf, LINE_SP * scale * dpx).apply { this.color = color; alpha = 200 }
        val title = Notifications.rtl(l.title); val line = nameAndRange(l.name, l.range, pl, widthPx)
        fun lay(t: String, p: TextPaint) = StaticLayout.Builder.obtain(t, 0, t.length, p, widthPx).setTextDirection(TextDirectionHeuristics.RTL)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL).setMaxLines(1).setEllipsize(TextUtils.TruncateAt.END).setIncludePad(false).build()
        val a = lay(title, pt); val b = lay(line, pl)
        val gap = (4 * dpx).toInt()
        val bmp = Bitmap.createBitmap(widthPx.coerceAtLeast(8), a.height + gap + b.height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp); a.draw(c); c.translate(0f, (a.height + gap).toFloat()); b.draw(c)
        return bmp
    }
}
