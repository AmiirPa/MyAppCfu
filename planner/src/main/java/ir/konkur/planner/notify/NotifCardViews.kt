package ir.konkur.planner.notify

import android.app.PendingIntent
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.os.SystemClock
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.style.AbsoluteSizeSpan
import android.util.LruCache
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import ir.konkur.engine.Fa
import ir.konkur.planner.R
import ir.konkur.planner.art.Fonts
import kotlin.math.ceil

/**
 * MyAppCfu 2026-12-22 — the DEFAULT notification card, after the mock the user picked («این خوشگله»):
 *
 *   [icon]  صفر تا فرهنگیان · در حال مطالعه          ← grey header line, subject icon circle on the RIGHT
 *           اقتصاد دهم — تحلیل ۵ تست غلط             ← bold title (subject + activity), one line, shrinks first
 *           درس ۱: کسب و کار و کارآفرینی              ← the lesson, its own smaller line
 *   شروع ۱۶:۴۵        ۲۵ دقیقه        ۱۲ دقیقه مانده  ← three EQUAL cells: right / centre / left (bold, subject colour)
 *   بعدی: استراحت ۱۰ دقیقه، بعد ریاضی دهم              ← one clean line (expanded)
 *   ───────────────────────────────────────────────
 *     تمام کردم          ۱۰ دقیقه بیشتر          توقف    ← buttons: bold subject-colour text, evenly spaced
 *
 * Rules the user asked for (all checked by NotifShotsTest renders):
 *  - nothing is ever cut with «…»: text shrinks first (down to a floor), then wraps at word boundaries (balanced lines);
 *  - the icon lives in the header, so the bottom row has the whole width — nothing overlaps;
 *  - Persian digits everywhere, also in the countdown: the shade's Chronometer can only draw the phone's (Latin) digits
 *    (RemoteViews inflate in a restricted context that ignores app fonts), so the remaining time is drawn by us in whole
 *    minutes («۱۲ دقیقه» / «۱:۴۹ ساعت») and re-drawn at each minute boundary by [CountdownTick]; only «اعداد انگلیسی»
 *    ([ChronoPick.live]) keeps the per-second Chronometer;
 *  - every word is drawn in the app font (ALPHA_8 bitmaps tinted day / night), on Android 8.1 as on 16.
 * Android 8.1–11: the views fill the whole notification (no system header / buttons — they are ours). Android 12+: the
 * system wraps them in its decorated frame; our header, cells and buttons are the same.
 */
object NotifCardViews {
    const val APP_FA = "صفر تا فرهنگیان"

    private const val META_SP = 12f
    private const val TITLE_SP = 16f
    private const val LESSON_SP = 13.5f
    private const val CELL_SP = 13f
    private const val LEFT_SP = 14f
    private const val NEXT_SP = 13f
    private const val BTN_SP = 14f
    /** the smallest a title / lesson may become (the user: «≥12sp» on Hanofer) */
    private const val MIN_TITLE_SP = 12f

    private const val FG = 0xFF1B1C1F.toInt(); private const val FG_N = 0xFFEDEEF0.toInt()
    private const val FG2 = 0xFF3C4043.toInt(); private const val FG2_N = 0xFFC9CCD3.toInt()
    private const val META = 0xFF70757A.toInt(); private const val META_N = 0xFF9AA0A6.toInt()

    class Built(val small: RemoteViews, val big: RemoteViews, val headsUp: RemoteViews)

    private val cache = object : LruCache<String, Bitmap>(4 * 1024 * 1024) { override fun sizeOf(key: String, value: Bitmap) = value.byteCount }

    // ---------------------------------------------------------------------------------------------------------------
    // text → bitmap, never cut

    private fun paint(tf: Typeface, px: Float) = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        typeface = tf; textSize = px; color = Color.WHITE; textLocale = Fonts.FA
    }

    private fun layout(t: CharSequence, p: TextPaint, w: Int, align: Layout.Alignment): StaticLayout =
        StaticLayout.Builder.obtain(t, 0, t.length, p, w.coerceAtLeast(4)).setTextDirection(TextDirectionHeuristics.RTL)
            .setAlignment(align).setIncludePad(false).setBreakStrategy(Layout.BREAK_STRATEGY_BALANCED)
            .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE).build()

    /** the widest line of [l] */
    private fun widest(l: StaticLayout): Float = (0 until l.lineCount).maxOfOrNull { l.getLineWidth(it) } ?: 0f

    /**
     * [text] within [cap] px: one line, shrinking down to [minPx]; else 2, 3 … [maxLines] lines at the largest size from
     * [px] down to [minPx]; else as many lines as it needs at [minPx]. Never «…». Lines break between words only.
     */
    fun fit(ctx: Context, text: CharSequence, tf: Typeface, px: Float, minPx: Float, cap: Int, maxLines: Int, key: String,
            align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL): Bitmap? {
        if (text.isBlank()) return null
        val c = cap.coerceIn(16, 4000)
        val k = "$key|$px|$minPx|$c|$maxLines|${tf.hashCode()}|$align|$text"
        cache.get(k)?.let { return it }
        val p = paint(tf, px)
        val floor = minPx.coerceAtMost(px)
        var size = px
        while (Layout.getDesiredWidth(text, p) > c && size > floor) { size = (size * 0.96f).coerceAtLeast(floor); p.textSize = size }
        var sl: StaticLayout? = null
        if (Layout.getDesiredWidth(text, p) <= c) sl = layout(text, p, c, align).takeIf { it.lineCount == 1 }
        if (sl == null) {
            loop@ for (lines in 2..maxLines.coerceAtLeast(2)) {
                size = px; p.textSize = size
                while (true) {
                    val l = layout(text, p, c, align)
                    if (l.lineCount <= lines) { sl = l; break@loop }
                    if (size <= floor) break
                    size = (size * 0.95f).coerceAtLeast(floor); p.textSize = size
                }
            }
        }
        if (sl == null) { p.textSize = floor; sl = layout(text, p, c, align) }
        val w = ceil(widest(sl)).toInt().coerceIn(1, c) + 2
        val shift = when (align) { Layout.Alignment.ALIGN_CENTER -> (c - w) / 2f; Layout.Alignment.ALIGN_OPPOSITE -> 0f; else -> (c - w).toFloat() }
        val b = Bitmap.createBitmap(w, sl.height.coerceAtLeast(1), Bitmap.Config.ALPHA_8)
        b.density = ctx.resources.displayMetrics.densityDpi
        Canvas(b).apply { translate(-shift.coerceAtLeast(0f), 0f); sl.draw(this) }
        cache.put(k, b)
        NotifLayoutViews.onText?.invoke(key, text.toString())
        return b
    }

    /**
     * several short [pieces] (text, font, px) each on its OWN line(s), one under the other, in one bitmap: every piece
     * shrinks to one line first (down to 60 %), so a narrow cell breaks only between the pieces (subject / activity /
     * lesson), never mid-phrase. [align] places the narrower lines (right / centre / left).
     */
    fun stack(ctx: Context, pieces: List<Triple<String, Typeface, Float>>, cap: Int, key: String,
              align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL): Bitmap? {
        val bs = pieces.mapIndexedNotNull { i, (t, tf, px) -> fit(ctx, Notifications.rtl(t), tf, px, px * 0.6f, cap, 2, "$key$i", align) }
        if (bs.isEmpty()) return null
        if (bs.size == 1) return bs[0]
        val w = bs.maxOf { it.width }; val gap = (ctx.resources.displayMetrics.density * 1f).toInt()
        val out = Bitmap.createBitmap(w, bs.sumOf { it.height } + gap * (bs.size - 1), Bitmap.Config.ALPHA_8)
        out.density = ctx.resources.displayMetrics.densityDpi
        val c = Canvas(out); var y = 0f
        val pt = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        bs.forEach { b ->
            val x = when (align) { Layout.Alignment.ALIGN_CENTER -> (w - b.width) / 2f; Layout.Alignment.ALIGN_OPPOSITE -> 0f; else -> (w - b.width).toFloat() }
            c.drawBitmap(b, x, y, pt); y += b.height + gap
        }
        return out
    }

    /** the title split for a narrow place: «اقتصاد دهم — تحلیل ۵ تست غلط» → [«اقتصاد دهم», «تحلیل ۵ تست غلط»] when it does not fit one line */
    fun titlePieces(t1: String, tf: Typeface, px: Float, cap: Int): List<String> {
        val p = paint(tf, px * 0.8f)
        if (Layout.getDesiredWidth(Notifications.rtl(t1), p) <= cap || !t1.contains(" — ")) return listOf(t1)
        return t1.split(" — ").map { it.trim() }.filter { it.isNotBlank() }
    }

    // ---------------------------------------------------------------------------------------------------------------
    // the remaining time in Persian digits

    /** «۱۲ دقیقه» under an hour, «۱:۴۹ ساعت» above (whole minutes, rounded down like the Chronometer; «۱» in the last minute) */
    fun leftValue(remainingMs: Long): String {
        val m = (remainingMs / 60_000L).coerceAtLeast(if (remainingMs > 0) 1L else 0L)
        return if (m < 60) "${Fa.digits(m.toInt())} دقیقه"
        else "${Fa.FSI}${Fa.digits("${m / 60}:${(m % 60).toString().padStart(2, '0')}")}${Fa.PDI} ساعت"
    }

    /** the LEFT cell as one bitmap: «۱۲ دقیقه مانده» on one line when it fits, else the value over its label */
    fun leftCell(ctx: Context, value: String, label: String?, tf: Typeface, px: Float, cap: Int, key: String): Bitmap? {
        val one = Notifications.rtl(listOfNotNull(value, label).joinToString(" "))
        val p = paint(tf, px)
        if (label == null || Layout.getDesiredWidth(one, p) <= cap * 1.0f) return fit(ctx, one, tf, px, px * 0.86f, cap, 2, key, Layout.Alignment.ALIGN_CENTER)
        val p2 = paint(tf, px * 0.88f)
        if (Layout.getDesiredWidth(one, p2) <= cap) return fit(ctx, one, tf, px * 0.88f, px * 0.88f, cap, 1, key, Layout.Alignment.ALIGN_CENTER)
        val v = Notifications.rtl(value); val l = Notifications.rtl(label)
        val s = SpannableString("$v\n$l")
        s.setSpan(AbsoluteSizeSpan((px * 0.78f).toInt()), v.length + 1, s.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return fit(ctx, s, tf, px, px * 0.7f, cap, 3, key + "s", Layout.Alignment.ALIGN_CENTER)
    }

    // ---------------------------------------------------------------------------------------------------------------

    /** the header's short state word */
    fun badge(card: NotifCard): String = card.badge?.takeIf { it.isNotBlank() }
        ?: card.status?.takeIf { it.isNotBlank() && it.length <= 30 }
        ?: when {
            card.icon == "dayend" -> "گزارش روز"
            card.icon == "plan" -> "برنامه‌ی امروز"
            card.icon == "tomorrow" -> "برنامه‌ی فردا"
            card.icon == "backlog" -> "عقب‌افتاده‌ها"
            else -> when (card.kind) {
                NotifCard.Kind.BEFORE -> "یادآور جلسه"; NotifCard.Kind.START -> "وقت شروع"; NotifCard.Kind.RUNNING -> "در حال مطالعه"
                NotifCard.Kind.BREAK -> "استراحت"; NotifCard.Kind.DAY_END -> "پایان روز"; NotifCard.Kind.PAUSE -> "توقف برنامه"
                NotifCard.Kind.RESUMED -> "ادامه‌ی برنامه"; NotifCard.Kind.IDLE -> "برنامه"; NotifCard.Kind.FOCUS -> "تمرکز"
                NotifCard.Kind.INFO -> "یادآوری"; NotifCard.Kind.WAKE -> "بیداری"; NotifCard.Kind.BED -> "خواب"
                NotifCard.Kind.LIGHTS_OUT -> "خاموشی"
            }
        }

    /** title (line 1) and the second line: session = subject + activity / lesson; others = headline / body */
    fun titles(card: NotifCard): Pair<String, String?> {
        val what = card.what
        if (what != null) return SessionCard.splitTitle(what)
        val body = card.meta.takeIf { it.isNotBlank() } ?: card.next?.takeIf { it.isNotBlank() }
        return card.headline to body
    }

    private fun tint(ctx: Context, rv: RemoteViews, id: Int, day: Int, night: Int) {
        if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(id, "setColorFilter", day, night)
        else rv.setInt(id, "setColorFilter", if (NotifFace.dark(ctx)) night else day)
    }

    private val BTN = intArrayOf(R.id.nc_b1, R.id.nc_b2, R.id.nc_b3)
    private val BTN_T = intArrayOf(R.id.nc_b1_t, R.id.nc_b2_t, R.id.nc_b3_t)

    /**
     * collapsed / expanded / heads-up views of [card]. [ownFrame] = the views fill the whole notification (Android < 12);
     * else they sit in the system's decorated frame. [resolve] gives each button its PendingIntent.
     */
    fun views(ctx: Context, card: NotifCard, family: String, weight: Int, prefs: NotifPrefs, accent: Int,
              resolve: (NotifCard.Act) -> PendingIntent?, ownFrame: Boolean = Build.VERSION.SDK_INT < 31,
              now: Long = System.currentTimeMillis()): Built {
        val dm = ctx.resources.displayMetrics
        val d = dm.density
        fun dp(v: Float) = (v * d).toInt()
        val sp = dm.scaledDensity
        val wDp = dm.widthPixels / d
        val compact = wDp < 360f
        val sc = prefs.scale()
        val pad = if (ownFrame) dp(if (compact) 12f else 16f) else 0
        val inset = if (ownFrame) dp(if (compact) 8f else 16f) else dp(if (compact) 48f else 64f)
        val cap = (dm.widthPixels - inset - 2 * pad).coerceAtLeast(dp(140f))
        val tfB = Fonts.get(ctx, family, (weight + 2).coerceAtMost(3))
        val tfR = Fonts.get(ctx, family, weight)
        val accDay = ir.konkur.planner.art.Col.readable(accent, 0xFFFFFFFF.toInt())
        val accNight = ir.konkur.planner.art.Col.readable(accent, 0xFF1F2024.toInt())

        val (t1, t2) = titles(card)
        val meta = "$APP_FA · ${badge(card)}"
        // the header keeps the mock's middle dot «صفر تا فرهنگیان · وضعیت» (the user liked it): the app name has no digit, so the
        // dot cannot be read as «۰» there; only the state word goes through the usual «·» → «،» rule
        val metaText = "\u200F$APP_FA · " + Notifications.rtl(badge(card)).removePrefix("\u200F")
        val cells = card.cells?.takeIf { it.start != null || it.length != null || it.leftTo != null || it.leftText != null }
        val next = if (card.what != null) card.next?.takeIf { it.isNotBlank() } else null
        val acts = when (prefs.buttons) { "none" -> emptyList(); "primary" -> card.actions.filter { it.primary }.take(1); else -> card.actions.take(3) }
        val to = NotifLayoutViews.countdown(card, prefs, now)
        val live = to != null && ChronoPick.live()

        fun icon(sizeDp: Float): Bitmap? = when (prefs.icon) {
            "none" -> null
            "app" -> runCatching { Notifications.appIcon(ctx) }.getOrNull()?.let { Bitmap.createScaledBitmap(it, dp(sizeDp), dp(sizeDp), true) }
            else -> runCatching { NotifRender.largeIcon(ctx, card, sizeDp, accent = if (prefs.color == "app") accent else null) }.getOrNull()
        }

        /** mode 0 = collapsed, 1 = expanded, 2 = heads-up; [k] shrinks everything together; returns the content height */
        fun build(mode: Int, k: Float, withLesson: Boolean, titleLines: Int): Pair<RemoteViews, Int> {
            val rv = RemoteViews(ctx.packageName, R.layout.nc_card)
            val big = mode == 1
            val s = sc * k
            fun px(v: Float) = v * s * sp
            val minTitle = MIN_TITLE_SP * sp
            var h = 0
            // padding
            val top = if (mode == 0) dp(if (ownFrame) 8f else 2f) else dp(if (ownFrame) 14f else 4f)
            val bottom = if (mode == 0 || acts.isEmpty()) dp(if (ownFrame) 8f else 2f) else dp(2f)
            rv.setViewPadding(R.id.nc_root, pad, top, pad, bottom)
            // header icon
            val iconDp = when { mode == 0 -> if (compact) 30f else 36f; compact -> 34f; else -> 40f }
            val ic = icon(iconDp)
            if (ic != null) { rv.setImageViewBitmap(R.id.nc_icon, ic); rv.setContentDescription(R.id.nc_icon, badge(card)) }
            else rv.setViewVisibility(R.id.nc_icon, View.GONE)
            val colW = cap - (if (ic != null) dp(iconDp) + dp(12f) else 0)
            fun put(id: Int, bmp: Bitmap?, desc: String, day: Int, night: Int): Int {
                if (bmp == null) { rv.setViewVisibility(id, View.GONE); return 0 }
                rv.setImageViewBitmap(id, bmp); rv.setContentDescription(id, desc); tint(ctx, rv, id, day, night)
                return bmp.height
            }
            var colH = 0
            colH += if (mode == 1 || mode == 2) put(R.id.nc_meta, fit(ctx, metaText, tfR, px(META_SP), px(META_SP) * 0.85f, colW, 2, "m"), meta, META, META_N)
                else put(R.id.nc_meta, null, "", 0, 0)
            val tt = Notifications.rtl(t1)
            colH += put(R.id.nc_title, fit(ctx, tt, tfB, px(TITLE_SP).coerceAtLeast(minTitle), (px(TITLE_SP) * 0.8f).coerceAtLeast(minTitle), colW, titleLines, "t"), tt, FG, FG_N)
            val showLesson = withLesson && t2 != null
            colH += if (showLesson) {
                val lt = Notifications.rtl(t2!!)
                put(R.id.nc_lesson, fit(ctx, lt, tfR, px(LESSON_SP).coerceAtLeast(minTitle), (px(LESSON_SP) * 0.85f).coerceAtLeast(minTitle), colW,
                    if (card.what != null) 2 else (if (big) 4 else 2), "l"), lt, FG2, FG2_N)
            } else put(R.id.nc_lesson, null, "", 0, 0)
            h += maxOf(colH + dp(3f), ic?.height ?: 0)
            // cells
            if (cells == null) rv.setViewVisibility(R.id.nc_cells, View.GONE) else {
                val cellPad = if (mode == 0) dp(4f) else dp(10f)
                rv.setViewPadding(R.id.nc_cells, 0, cellPad, 0, 0)
                val cw = cap / 3 - dp(4f)
                val c1 = cells.start?.let { Notifications.rtl(it) }
                val c2 = (if (prefs.lengthAsRange) (cells.range ?: cells.length) else (cells.length ?: cells.range))?.let { Notifications.rtl(it) }
                var rowH = 0
                rowH = maxOf(rowH, put(R.id.nc_c1, c1?.let { fit(ctx, it, tfR, px(CELL_SP), px(CELL_SP) * 0.7f, cw, 2, "c1", Layout.Alignment.ALIGN_NORMAL) }, c1.orEmpty(), FG2, FG2_N))
                rowH = maxOf(rowH, put(R.id.nc_c2, c2?.let { fit(ctx, it, tfR, px(CELL_SP), px(CELL_SP) * 0.7f, cw, 2, "c2", Layout.Alignment.ALIGN_CENTER) }, c2.orEmpty(), FG2, FG2_N))
                val label = cells.leftLabel ?: SessionCard.LEFT
                if (to != null && live) {
                    rv.setViewVisibility(R.id.nc_chrono, View.VISIBLE)
                    rv.setChronometer(R.id.nc_chrono, SystemClock.elapsedRealtime() + (to - System.currentTimeMillis()), null, true)
                    if (Build.VERSION.SDK_INT >= 24) rv.setChronometerCountDown(R.id.nc_chrono, true)
                    rv.setTextViewTextSize(R.id.nc_chrono, TypedValue.COMPLEX_UNIT_PX, px(LEFT_SP))
                    if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(R.id.nc_chrono, "setTextColor", accDay, accNight)
                    else rv.setTextColor(R.id.nc_chrono, if (NotifFace.dark(ctx)) accNight else accDay)
                    val lb = Notifications.rtl(label)
                    rowH = maxOf(rowH, put(R.id.nc_c3, fit(ctx, lb, tfB, px(LEFT_SP) * 0.9f, px(LEFT_SP) * 0.7f, (cw * 0.5f).toInt(), 2, "c3l"), lb, accDay, accNight), (px(LEFT_SP) * 1.35f).toInt())
                } else if (to != null) {
                    val v = leftValue(to - now)
                    rowH = maxOf(rowH, put(R.id.nc_c3, leftCell(ctx, v, label, tfB, px(LEFT_SP), cw, "c3"), "$v $label", accDay, accNight))
                } else {
                    val lt = cells.leftText?.let { Notifications.rtl(it) }
                    rowH = maxOf(rowH, put(R.id.nc_c3, lt?.let { fit(ctx, it, tfB, px(LEFT_SP), px(LEFT_SP) * 0.7f, cw, 2, "c3t", Layout.Alignment.ALIGN_CENTER) }, lt.orEmpty(), accDay, accNight))
                }
                h += rowH + cellPad
            }
            // «بعدی» (expanded only)
            if (big && next != null) {
                val nt = Notifications.rtl(next)
                h += put(R.id.nc_next, fit(ctx, nt, tfR, px(NEXT_SP), px(NEXT_SP) * 0.78f, cap, 2, "n"), nt, FG2, FG2_N) + dp(8f)
            } else rv.setViewVisibility(R.id.nc_next, View.GONE)
            // divider + buttons (expanded / heads-up)
            if (mode == 0 || acts.isEmpty()) {
                rv.setViewVisibility(R.id.nc_div_box, View.GONE); rv.setViewVisibility(R.id.nc_btns, View.GONE)
            } else {
                if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(R.id.nc_div, "setBackgroundColor", 0x1F000000, 0x33FFFFFF)
                else rv.setInt(R.id.nc_div, "setBackgroundColor", if (NotifFace.dark(ctx)) 0x33FFFFFF else 0x1F000000)
                val bw = cap / 3 - dp(6f)
                var bh = 0
                for (i in 0 until 3) {
                    val a = acts.getOrNull(i)
                    if (a == null) { rv.setViewVisibility(BTN[i], View.GONE); continue }
                    val lb = Notifications.rtl(ActionOrder.label(a))
                    bh = maxOf(bh, put(BTN_T[i], fit(ctx, lb, tfB, px(BTN_SP), px(BTN_SP) * 0.72f, bw, 2, "b$i", Layout.Alignment.ALIGN_CENTER), lb, accDay, accNight))
                    resolve(a)?.let { pi -> rv.setOnClickPendingIntent(BTN[i], pi) }
                }
                h += dp(13f) + bh + dp(22f)
            }
            return rv to (h + top + bottom)
        }

        // collapsed: ≤ 64dp on Android < 12 (own frame), ≤ 48dp in the decorated frame; the title keeps ≥ 12sp
        val maxSmall = dp(if (ownFrame) 64f else 48f)
        var small = build(0, 1f, true, 2)
        if (small.second > maxSmall) small = build(0, 1f, false, 2)
        if (small.second > maxSmall) small = build(0, 1f, false, 1)
        var k = 1f
        while (small.second > maxSmall && k > 0.8f) { k *= 0.94f; small = build(0, k, false, 1) }
        val big = build(1, 1f, true, 2).first
        val heads = build(2, 1f, false, 2).first
        return Built(small.first, big, heads)
    }
}
