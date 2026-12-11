package ir.konkur.planner.art

import android.content.Context
import android.graphics.*
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import ir.konkur.planner.R
import java.io.File

/** Typefaces by family id + weight; cached. "custom" = the user's font file. */
object Fonts {
    private val cache = HashMap<String, Typeface>()
    private val VARIABLE = setOf("notonaskh", "notonastaliq")
    private val SINGLE = setOf("amiriquran", "gf_notokufi", "gf_notosans", "gf_alexandria", "gf_rubik", "gf_markazi", "gf_lateef",
        "gf_katibeh", "gf_marhey", "gf_ruqaa", "gf_schnew", "gf_gulzar")
    /** v6: every bundled font: id → Persian label */
    val ALL: List<Pair<String, String>> get() = BUNDLED_FONTS
    @Volatile var customPath: String? = null

    /** v13.1: an imported font addressed by its file — «file:/data/…/files/fonts/custom_….ttf» (per widget, survives reboots:
     *  app-private storage, read by the widget provider in the app's own process) */
    const val FILE = FontIds.FILE
    fun pathOf(family: String): String? = FontIds.pathOf(family)
    /** the file loader (tests replace it: the JVM has no android.graphics) */
    @JvmStatic var fromFile: (String) -> Typeface? = { p -> runCatching { if (File(p).exists()) Typeface.createFromFile(p) else null }.getOrNull() }

    fun get(ctx: Context, family: String, weight: Int): Typeface {
        val key = "$family/$weight/${if (family == "custom") customPath else ""}"
        cache[key]?.let { return it }
        // the host app's «فونت عبارات عربی» fonts (res/font of the app module) — [HostArabicFont]
        HostArabicFont.resName(family, weight)?.let { n ->
            val rid = ctx.resources.getIdentifier(n, "font", ctx.packageName)
            val base = if (rid != 0) runCatching { ctx.resources.getFont(rid) }.getOrNull() else null
            val tf = when {
                base == null -> if (weight >= 2) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                weight >= 2 && !n.endsWith("_bold") -> Typeface.create(base, Typeface.BOLD)
                else -> base
            }
            cache[key] = tf; return tf
        }
        pathOf(family)?.let { p ->
            val base = fromFile(p) ?: return get(ctx, "vazirmatn", weight)
            val tf = if (weight >= 2) Typeface.create(base, Typeface.BOLD) else base
            cache[key] = tf; return tf
        }
        val res = when (family) {
            "shabnam" -> if (weight >= 2) R.font.shabnam_bold else R.font.shabnam_regular
            "sahel" -> when { weight >= 3 -> R.font.sahel_black; weight >= 2 -> R.font.sahel_bold; else -> R.font.sahel_regular }
            "samim" -> if (weight >= 2) R.font.samim_bold else R.font.samim_regular
            // v6: more bundled OFL fonts (licences in assets/fonts)
            "estedad" -> if (weight >= 2) R.font.estedad_bold else R.font.estedad_regular
            "lalezar" -> R.font.lalezar_regular
            "notonaskh" -> R.font.notonaskh_regular
            "amiriquran" -> R.font.amiriquran_regular
            "scheherazade" -> if (weight >= 2) R.font.kp_scheherazade_bold else R.font.scheherazade_regular
            "notonastaliq" -> R.font.notonastaliq_regular
            // v13 Google Fonts (OFL, subset to Arabic + Persian + Latin basics by gf/prep.py)
            "gf_plex" -> if (weight >= 2) R.font.gf_plex_bold else R.font.gf_plex
            "gf_mirza" -> if (weight >= 2) R.font.gf_mirza_bold else R.font.gf_mirza
            "gf_notokufi" -> R.font.gf_notokufi
            "gf_notosans" -> R.font.gf_notosans
            "gf_alexandria" -> R.font.gf_alexandria
            "gf_rubik" -> R.font.gf_rubik
            "gf_markazi" -> R.font.gf_markazi
            "gf_lateef" -> R.font.gf_lateef
            "gf_katibeh" -> R.font.gf_katibeh
            "gf_marhey" -> R.font.gf_marhey
            "gf_ruqaa" -> R.font.gf_ruqaa
            "gf_gulzar" -> R.font.gf_gulzar
            "gf_schnew" -> R.font.gf_schnew
            "custom" -> 0
            // v12: «فونت گوشی» drawn as a bitmap too (verse font / previews)
            "system" -> -1
            else -> when (weight) { 3 -> R.font.vazirmatn_black; 2 -> R.font.kp_vazirmatn_bold; 1 -> R.font.kp_vazirmatn_medium; else -> R.font.vazirmatn_regular }
        }
        val tf = if (res == -1) (if (weight >= 2) Typeface.DEFAULT_BOLD else Typeface.DEFAULT) else if (res == 0) {
            val p = customPath
            val base = runCatching { if (p != null && File(p).exists()) Typeface.createFromFile(p) else null }.getOrNull()
            if (base == null) get(ctx, "vazirmatn", weight) else if (weight >= 2) Typeface.create(base, Typeface.BOLD) else base
        } else runCatching {
            val base = ctx.resources.getFont(res)
            // variable fonts (Noto Naskh / Nastaliq) and single-weight fonts: synthesize the weight
            if (weight >= 2 && family in VARIABLE && Build.VERSION.SDK_INT >= 28) Typeface.create(base, 700, false)
            else if (weight >= 2 && family in SINGLE) Typeface.create(base, Typeface.BOLD) else base
        }.getOrDefault(if (weight >= 2) Typeface.DEFAULT_BOLD else Typeface.DEFAULT)
        cache[key] = tf
        return tf
    }
    fun clear() { cache.clear(); metricsCache.clear() }

    /** v13: Persian text must shape with the Persian locale (OpenType locl → Persian ک / ی / digits); verse text uses ar */
    val FA: java.util.Locale = java.util.Locale("fa", "IR")
    val AR: java.util.Locale = java.util.Locale("ar")

    private val metricsCache = HashMap<String, FontNorm.Metrics>()
    /** v13: the font's REAL metrics at [FontNorm.PROBE_PX] (ink of «سلام» / «ب», ascent, descent) — see [FontNorm] */
    fun metrics(ctx: Context, family: String, weight: Int): FontNorm.Metrics {
        val key = "$family/$weight/${if (family == "custom") customPath else ""}"
        metricsCache[key]?.let { return it }
        val m = runCatching {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = get(ctx, family, weight); textSize = FontNorm.PROBE_PX; textLocale = FA }
            val r = Rect()
            p.getTextBounds(FontNorm.REF_WORD, 0, FontNorm.REF_WORD.length, r); val wordH = r.height().toFloat()
            p.getTextBounds(FontNorm.REF_LETTER, 0, FontNorm.REF_LETTER.length, r); val letterH = r.height().toFloat()
            val fm = p.fontMetrics
            FontNorm.Metrics(wordH, letterH, -fm.ascent, fm.descent)
        }.getOrDefault(FontNorm.VAZIRMATN)
        metricsCache[key] = m
        return m
    }
    /** size multiplier that makes [family] look as large as Vazirmatn (same weight) */
    fun norm(ctx: Context, family: String, weight: Int = 0): Float =
        if (family == "vazirmatn") 1f else FontNorm.factor(metrics(ctx, family, weight), metrics(ctx, "vazirmatn", weight.coerceIn(0, 3)))
}

class AndroidGfx(private val ctx: Context, val bitmap: Bitmap, var family: String = "vazirmatn") : Gfx {
    private val c = Canvas(bitmap)
    override val w = bitmap.width.toFloat()
    override val h = bitmap.height.toFloat()
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun paint(color: Int): Paint { p.reset(); p.isAntiAlias = true; p.color = color; return p }

    override fun roundRect(x: Float, y: Float, ww: Float, hh: Float, r: Float, color: Int) {
        if (ww <= 0 || hh <= 0) return
        c.drawRoundRect(RectF(x, y, x + ww, y + hh), r, r, paint(color))
    }
    override fun roundRectGrad(x: Float, y: Float, ww: Float, hh: Float, r: Float, c1: Int, c2: Int, diagonal: Boolean) {
        if (ww <= 0 || hh <= 0) return
        val pp = paint(c1)
        pp.shader = if (diagonal) LinearGradient(x + ww, y, x, y + hh, c1, c2, Shader.TileMode.CLAMP)
                    else LinearGradient(x, y + hh, x, y, c1, c2, Shader.TileMode.CLAMP)
        c.drawRoundRect(RectF(x, y, x + ww, y + hh), r, r, pp)
    }
    override fun roundRectStroke(x: Float, y: Float, ww: Float, hh: Float, r: Float, stroke: Float, color: Int) {
        val pp = paint(color); pp.style = Paint.Style.STROKE; pp.strokeWidth = stroke
        c.drawRoundRect(RectF(x, y, x + ww, y + hh), r, r, pp)
    }
    override fun circle(cx: Float, cy: Float, r: Float, color: Int) { c.drawCircle(cx, cy, r, paint(color)) }
    override fun arc(cx: Float, cy: Float, r: Float, stroke: Float, startDeg: Float, sweepDeg: Float, color: Int, c2: Int?) {
        val pp = paint(color); pp.style = Paint.Style.STROKE; pp.strokeWidth = stroke; pp.strokeCap = Paint.Cap.ROUND
        if (c2 != null) pp.shader = SweepGradient(cx, cy, intArrayOf(color, c2, color), null).also {
            val m = Matrix(); m.setRotate(startDeg, cx, cy); it.setLocalMatrix(m)
        }
        c.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), startDeg, sweepDeg, false, pp)
    }
    override fun line(x1: Float, y1: Float, x2: Float, y2: Float, stroke: Float, color: Int) {
        val pp = paint(color); pp.strokeWidth = stroke; pp.strokeCap = Paint.Cap.ROUND; c.drawLine(x1, y1, x2, y2, pp)
    }
    override fun path(xs: FloatArray, ys: FloatArray, stroke: Float, color: Int, fillTo: Float?, fillColor: Int) {
        if (xs.size < 2) return
        val path = Path().apply { moveTo(xs[0], ys[0]); for (i in 1 until xs.size) lineTo(xs[i], ys[i]) }
        if (fillTo != null) {
            val f = Path(path).apply { lineTo(xs.last(), fillTo); lineTo(xs[0], fillTo); close() }
            c.drawPath(f, paint(fillColor))
        }
        val pp = paint(color); pp.style = Paint.Style.STROKE; pp.strokeWidth = stroke; pp.strokeCap = Paint.Cap.ROUND; pp.strokeJoin = Paint.Join.ROUND
        c.drawPath(path, pp)
    }

    private fun tp(size: Float, color: Int, weight: Int) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size * Fonts.norm(ctx, family, weight); this.color = color; typeface = Fonts.get(ctx, family, weight); textLocale = Fonts.FA
    }
    override fun measure(s: String, size: Float, weight: Weight): Float = tp(size, 0, weight).measureText(s)

    override fun text(s: String, x: Float, top: Float, width: Float, size: Float, color: Int, weight: Weight, align: Align, minScale: Float): Float {
        if (width <= 2 || s.isEmpty()) return size
        var sz = size
        val t = tp(sz, color, weight)
        val tw = t.measureText(s)
        if (tw > width) { sz = (size * width / tw).coerceAtLeast(size * minScale); t.textSize = sz }
        // v6: no «…»: drop whole trailing words instead
        var str = s
        if (t.measureText(str) > width) {
            var ws = str.split(' ')
            while (ws.size > 1 && t.measureText(ws.joinToString(" ")) > width) ws = ws.dropLast(1)
            str = ws.joinToString(" ").trimEnd('،', ' ', '—', '·', '·', '-')
        }
        val l = StaticLayout.Builder.obtain(str, 0, str.length, t, width.toInt().coerceAtLeast(1))
            .setAlignment(alignOf(align)).setTextDirection(TextDirectionHeuristics.RTL)
            .setMaxLines(1).setIncludePad(false).build()
        // vertically: keep the line box roughly size*1.25 tall, centered on the requested top
        val dy = top + (size * 1.25f - l.height) / 2
        c.save(); c.translate(x, dy); l.draw(c); c.restore()
        return sz
    }

    override fun paragraph(s: String, x: Float, top: Float, width: Float, size: Float, color: Int, weight: Weight, align: Align, maxLines: Int, lineHeight: Float): Float {
        if (width <= 2 || s.isEmpty()) return 0f
        val t = tp(size, color, weight)
        val l = StaticLayout.Builder.obtain(s, 0, s.length, t, width.toInt())
            .setAlignment(alignOf(align)).setTextDirection(TextDirectionHeuristics.RTL)
            .setLineSpacing(0f, lineHeight / 1.17f).setMaxLines(maxLines).setEllipsize(TextUtils.TruncateAt.END)
            .setIncludePad(false).build()
        c.save(); c.translate(x, top); l.draw(c); c.restore()
        return l.height.toFloat()
    }

    /** RTL paragraph: ALIGN_NORMAL = right. */
    private fun alignOf(a: Align) = when (a) {
        Align.RIGHT -> Layout.Alignment.ALIGN_NORMAL
        Align.CENTER -> Layout.Alignment.ALIGN_CENTER
        Align.LEFT -> Layout.Alignment.ALIGN_OPPOSITE
    }
}
