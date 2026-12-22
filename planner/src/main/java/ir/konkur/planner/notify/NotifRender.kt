package ir.konkur.planner.notify

import android.app.PendingIntent
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import ir.konkur.planner.R
import ir.konkur.planner.notify.NotifStyles.Family

/**
 * v7 graphical notification views: subject icon + colour, accent strip, big Chronometer countdown, progress bar,
 * next-block preview and up to 3 buttons, in 5 layout families × 3 alignments (generated layouts «nv_*»).
 * Colours come as a light / dark pair; on Android 12+ the shade re-resolves them itself when the phone changes mode.
 */
object NotifRender {
    fun big(f: Family, a: TextAlign): Int = when (f) {
        Family.CARD -> when (a) { TextAlign.RIGHT -> R.layout.nv_card_r; TextAlign.CENTER -> R.layout.nv_card_c; TextAlign.LEFT -> R.layout.nv_card_l }
        Family.HERO -> when (a) { TextAlign.RIGHT -> R.layout.nv_hero_r; TextAlign.CENTER -> R.layout.nv_hero_c; TextAlign.LEFT -> R.layout.nv_hero_l }
        Family.COMPACT -> when (a) { TextAlign.RIGHT -> R.layout.nv_compact_r; TextAlign.CENTER -> R.layout.nv_compact_c; TextAlign.LEFT -> R.layout.nv_compact_l }
        Family.BAND -> when (a) { TextAlign.RIGHT -> R.layout.nv_band_r; TextAlign.CENTER -> R.layout.nv_band_c; TextAlign.LEFT -> R.layout.nv_band_l }
        Family.SPLIT -> when (a) { TextAlign.RIGHT -> R.layout.nv_split_r; TextAlign.CENTER -> R.layout.nv_split_c; TextAlign.LEFT -> R.layout.nv_split_l }
    }
    fun small(a: TextAlign): Int = when (a) { TextAlign.RIGHT -> R.layout.nv_small_r; TextAlign.CENTER -> R.layout.nv_small_c; TextAlign.LEFT -> R.layout.nv_small_l }
    fun headsUp(a: TextAlign): Int = when (a) { TextAlign.RIGHT -> R.layout.nv_hu_r; TextAlign.CENTER -> R.layout.nv_hu_c; TextAlign.LEFT -> R.layout.nv_hu_l }

    fun icon(key: String): Int = when (key) {
        "quill" -> R.drawable.nv_ic_quill; "arabic" -> R.drawable.nv_ic_arabic; "sigma" -> R.drawable.nv_ic_sigma
        "coins" -> R.drawable.nv_ic_coins; "column" -> R.drawable.nv_ic_column; "globe" -> R.drawable.nv_ic_globe
        "people" -> R.drawable.nv_ic_people; "bulb" -> R.drawable.nv_ic_bulb; "brain" -> R.drawable.nv_ic_brain
        "crescent" -> R.drawable.nv_ic_crescent; "abc" -> R.drawable.nv_ic_abc; "school" -> R.drawable.nv_ic_school
        "heart" -> R.drawable.nv_ic_heart; "sun" -> R.drawable.nv_ic_sun; "moon" -> R.drawable.nv_ic_moon
        "test" -> R.drawable.nv_ic_test; "exam" -> R.drawable.nv_ic_exam; "review_book" -> R.drawable.ic_stat_review
        "cup" -> R.drawable.nv_ic_cup; "pause" -> R.drawable.nv_ic_pause; "shield" -> R.drawable.nv_ic_shield
        // MyAppCfu: subject glyphs added with [SubjectIcons]
        "feather" -> R.drawable.nv_ic_feather; "scroll" -> R.drawable.nv_ic_scroll; "scales" -> R.drawable.nv_ic_scales
        "chart" -> R.drawable.nv_ic_chart; "atom" -> R.drawable.nv_ic_atom; "flask" -> R.drawable.nv_ic_flask
        "leaf" -> R.drawable.nv_ic_leaf; "triangle" -> R.drawable.nv_ic_triangle
        else -> R.drawable.nv_ic_book
    }

    fun isDark(ctx: Context) = (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    /** what to draw: the card, its style, alignment and the two palettes */
    class Spec(val card: NotifCard, val style: NotifStyles.Style, val align: TextAlign,
               val day: NotifStyles.Palette, val night: NotifStyles.Palette)

    fun spec(card: NotifCard, styleId: String?, align: TextAlign, subjectArgb: Int, appAccent: Int): Spec {
        val st = NotifStyles.of(styleId)
        return Spec(card, st, align, NotifStyles.palette(st, subjectArgb, appAccent, false), NotifStyles.palette(st, subjectArgb, appAccent, true))
    }

    private class Painter(val rv: RemoteViews, val dark: Boolean) {
        fun color(id: Int, method: String, day: Int, night: Int) {
            if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(id, method, day, night) else rv.setInt(id, method, if (dark) night else day)
        }
        fun text(id: Int, day: Int, night: Int) = color(id, "setTextColor", day, night)
        fun tint(id: Int, day: Int, night: Int) = color(id, "setColorFilter", day, night)
    }

    private val BTN = intArrayOf(R.id.nv_b1, R.id.nv_b2, R.id.nv_b3)
    private val BTN_BG = intArrayOf(R.id.nv_b1_bg, R.id.nv_b2_bg, R.id.nv_b3_bg)
    private val BTN_T = intArrayOf(R.id.nv_b1_t, R.id.nv_b2_t, R.id.nv_b3_t)
    /** Android 12+: the label drawn as a bitmap in the app font (box = icon + label, centred in the pill) */
    private val BTN_BOX = intArrayOf(R.id.nv_b1_box, R.id.nv_b2_box, R.id.nv_b3_box)
    private val BTN_IC = intArrayOf(R.id.nv_b1_ic, R.id.nv_b2_ic, R.id.nv_b3_ic)
    private val BTN_IMG = intArrayOf(R.id.nv_b1_img, R.id.nv_b2_img, R.id.nv_b3_img)

    /** test hook: every text drawn as a bitmap (view id, text, typeface, final size px) */
    @androidx.annotation.VisibleForTesting
    var onBitmapText: ((id: Int, text: String, tf: android.graphics.Typeface, sizePx: Float) -> Unit)? = null

    /**
     * Fills one generated layout. [buttons] = draw the action row (big + heads-up); [pi] resolves an action to its
     * PendingIntent — set on the exact button text view AND its frame, so the whole pill takes the tap.
     */
    fun fill(ctx: Context, layout: Int, s: Spec, buttons: Boolean, pi: (NotifCard.Act) -> PendingIntent?, nowMs: Long = System.currentTimeMillis()): RemoteViews {
        val rv = RemoteViews(ctx.packageName, layout)
        val p = Painter(rv, isDark(ctx))
        fun has(id: Int) = NvIds.has(layout, id)
        val c = s.card; val st = s.style
        // v7: wake / bed cards sit on a sunrise / moon sky (gradient drawable, night variant from drawable-night)
        val sky = NotifStyles.sky(c.kind)
        val d = sky?.let { NotifStyles.skyPalette(it, false) } ?: s.day
        val n = sky?.let { NotifStyles.skyPalette(it, true) } ?: s.night
        if (sky != null) rv.setImageViewResource(R.id.nv_bg, if (sky == NotifStyles.Sky.SUNRISE) R.drawable.nv_bg_sunrise else R.drawable.nv_bg_moon)
        else p.tint(R.id.nv_bg, d.bg, n.bg)
        // v9: Android 12+ (DecoratedCustomViewStyle) and every collapsed view: the system draws the card → no second
        // card inside it, no own drag handle; the palette is then the SOFT one (text checked against a plain card)
        val small = layout == R.layout.nv_small_r || layout == R.layout.nv_small_c || layout == R.layout.nv_small_l
        val bare = (Build.VERSION.SDK_INT >= 31 || small) && sky == null
        if (bare) {
            rv.setViewVisibility(R.id.nv_bg, View.INVISIBLE)
            if (has(R.id.nv_topstrip)) rv.setViewVisibility(R.id.nv_topstrip, View.GONE)
        }
        // title / meta
        rv.setTextViewText(R.id.nv_title, Notifications.rtl(c.headline))
        if (sky != null && has(R.id.nv_band)) rv.setViewVisibility(R.id.nv_band, View.INVISIBLE)
        val band = sky == null && st.family == Family.BAND && has(R.id.nv_band)
        if (band) { p.tint(R.id.nv_band, d.bandBg, n.bandBg); p.text(R.id.nv_title, d.bandFg, n.bandFg) } else p.text(R.id.nv_title, d.fg, n.fg)
        // v9.2 (the user's testPhone shot: «هم‌اکنون: …» tiny + faint): line 2 is a real TextView at META_SP inside the meta row —
        // the shade lays it out at the column's REAL width (beside the countdown), so it wraps onto more lines and is
        // never shrunk (the v9 bitmap was rendered for an estimated width — textWidthPx / BTN_ROW_INSET_S_DP — and the
        // ImageView scaled it down to fit, on top of NotifText.fit's 85 % shrink); opaque secondary colour, ≥ 7:1
        val metaDay = NotifStyles.metaFg(d); val metaNight = NotifStyles.metaFg(n)
        val metaLines = if (buttons) META_MAX_LINES else 1
        rv.setViewVisibility(R.id.nv_meta, View.GONE)
        if (c.meta.isNotBlank()) {
            val mid = if (has(R.id.nv_meta_txt)) R.id.nv_meta_txt else R.id.nv_meta
            rv.setViewVisibility(mid, View.VISIBLE)
            rv.setTextViewText(mid, Notifications.rtl(c.meta))
            rv.setTextViewTextSize(mid, android.util.TypedValue.COMPLEX_UNIT_SP, META_SP)
            rv.setInt(mid, "setMaxLines", metaLines)
            p.text(mid, metaDay, metaNight)
        }
        // accent strip / top strip (centre layouts)
        // v9 (device shots 16:25 / 16:37): on the system card the accent bar looked like a second card's handle and the
        // subject icon sat between the text and the buttons («pencil in the middle») — both go; the system shows the app
        // icon, and the text gets the full width
        if (has(R.id.nv_strip)) { if (st.strip && !bare) p.tint(R.id.nv_strip, d.accentOnBg, n.accentOnBg) else rv.setViewVisibility(R.id.nv_strip, View.GONE) }
        if (st.strip && s.align == TextAlign.CENTER && has(R.id.nv_topstrip)) { rv.setViewVisibility(R.id.nv_topstrip, View.VISIBLE); p.tint(R.id.nv_topstrip, d.accentOnBg, n.accentOnBg) }
        // subject icon
        if (st.icon == NotifStyles.Icon.NONE || bare) rv.setViewVisibility(R.id.nv_icon_box, View.GONE) else {
            rv.setImageViewResource(R.id.nv_icon_bg, if (st.icon == NotifStyles.Icon.SQUARE) R.drawable.nv_sq else R.drawable.nv_circle)
            rv.setImageViewResource(R.id.nv_icon, icon(SubjectIcons.forCard(c.subject, c.icon)))
            if (band) { p.tint(R.id.nv_icon_bg, d.bandFg, n.bandFg); p.tint(R.id.nv_icon, d.bandBg, n.bandBg) }
            else { p.tint(R.id.nv_icon_bg, d.iconBg, n.iconBg); p.tint(R.id.nv_icon, d.iconFg, n.iconFg) }
        }
        // big countdown (the Chronometer counts by itself: no per-second posts)
        val target = c.countdownTo
        if (target != null && target > nowMs && !ChronoPick.live() && has(R.id.nv_count)) {
            // v9.2 (testPhone shot «4:21:56»): the shade ignores the *_fd_* font, so a Chronometer shows Latin digits there →
            // «اعداد فارسی» shows the minutes left as plain Persian text («۴:۲۱», «۲۱»), re-posted once a minute
            // (CountdownTick); no seconds
            rv.setViewVisibility(R.id.nv_count, View.VISIBLE)
            rv.setTextViewText(R.id.nv_count, CountdownText.format(target - nowMs))
            if (band) p.text(R.id.nv_count, d.bandFg, n.bandFg) else p.text(R.id.nv_count, d.accentOnBg, n.accentOnBg)
        } else if (target != null && target > nowMs && ChronoPick.live()) {
            // «اعداد انگلیسی»: the live per-second Chronometer (plain-font twin «nv_chrono_lat»)
            val cid = ChronoPick.pick(R.id.nv_chrono, R.id.nv_chrono_lat)
            rv.setViewVisibility(cid, View.VISIBLE)
            rv.setChronometer(cid, SystemClock.elapsedRealtime() + (target - nowMs), null, true)
            rv.setChronometerCountDown(cid, true)
            if (band) p.text(cid, d.bandFg, n.bandFg) else p.text(cid, d.accentOnBg, n.accentOnBg)
        }
        // progress
        val pr = c.progress
        if (pr != null && st.bar != NotifStyles.Bar.NONE && has(R.id.nv_prog)) {
            rv.setViewVisibility(R.id.nv_prog, View.VISIBLE)
            rv.setProgressBar(R.id.nv_prog, 1000, (pr.coerceIn(0f, 1f) * 1000).toInt(), false)
            if (Build.VERSION.SDK_INT >= 31) {
                rv.setColorStateList(R.id.nv_prog, "setProgressTintList", ColorStateList.valueOf(d.accentOnBg), ColorStateList.valueOf(n.accentOnBg))
                rv.setColorStateList(R.id.nv_prog, "setProgressBackgroundTintList", ColorStateList.valueOf(d.track), ColorStateList.valueOf(n.track))
            }
        }
        // next block preview
        val nx = c.next
        if (!nx.isNullOrBlank() && has(R.id.nv_next_row)) {
            rv.setViewVisibility(R.id.nv_next_row, View.VISIBLE)
            rv.setTextViewText(R.id.nv_next, Notifications.rtl(nx)); p.text(R.id.nv_next, metaDay, metaNight)
            // v9.2: «بعدی» at the same size / colour as «هم‌اکنون», wrapping instead of shrinking
            rv.setTextViewTextSize(R.id.nv_next, android.util.TypedValue.COMPLEX_UNIT_SP, META_SP)
            rv.setInt(R.id.nv_next, "setMaxLines", META_MAX_LINES)
            p.tint(R.id.nv_next_dot, d.accentOnBg, n.accentOnBg)
        }
        // buttons: max 3, first = primary (filled), others tonal
        if (buttons && c.actions.isNotEmpty() && has(R.id.nv_btn_row)) {
            rv.setViewVisibility(R.id.nv_btn_row, View.VISIBLE)
            // v9.2 (testPhone: «۵ دقیقه بیشتر» on two lines): the text fallback is one line too — each label at the largest
            // size ≤ BTN_SP that fits its pill (shared size, floor BTN_MIN_SP; a label that still does not fit shrinks
            // further on its own); measured with the system bold face, which is what the shade draws it in
            val fbActs = c.actions.take(3)
            val fbPill = pillWidthPx(ctx, ctx.resources.displayMetrics.widthPixels, fbActs.size)
            val fbPad = ir.konkur.planner.widget.W4Text.dpPx(ctx, 2 * 3f)
            val fbIcon = ir.konkur.planner.widget.W4Text.dpPx(ctx, 18f + 4f)
            val fbSizes = buttonLabelSizesPx(ctx, fbActs.map { Notifications.rtl(it.label) },
                fbActs.map { a -> fbPill - fbPad - (if (statusIconSmall(a.icon) != null) fbIcon else 0) }, android.graphics.Typeface.DEFAULT_BOLD)
            fbActs.forEachIndexed { i, _ -> rv.setTextViewTextSize(BTN_T[i], android.util.TypedValue.COMPLEX_UNIT_PX, fbSizes[i]); rv.setInt(BTN_T[i], "setMaxLines", 1) }
            c.actions.take(3).forEachIndexed { i, a ->
                rv.setViewVisibility(BTN[i], View.VISIBLE)
                rv.setTextViewText(BTN_T[i], Notifications.rtl(a.label))
                val primary = i == 0
                p.tint(BTN_BG[i], if (primary) d.btnBg else d.btn2Bg, if (primary) n.btnBg else n.btn2Bg)
                p.text(BTN_T[i], if (primary) d.btnFg else d.btn2Fg, if (primary) n.btnFg else n.btn2Fg)
                pi(a)?.let { intent -> rv.setOnClickPendingIntent(BTN_T[i], intent); rv.setOnClickPendingIntent(BTN[i], intent) }
                // v9 row 56: colored status glyph before the label («همه کامل» ✓, «ناقص» ◐, «نخواندم» ✕)
                rv.setTextViewCompoundDrawables(BTN_T[i], 0, 0, statusIconSmall(a.icon) ?: 0, 0)  // absolute right = before the label in Persian
            }
        }
        // v9: the shade ignores android:fontFamily="@font/…" on many phones (Samsung One UI: system font) → title, meta
        // and «بعدی» are drawn as bitmaps in the app's font (twin ImageViews «…_img», tinted day/night, with the text as
        // contentDescription for TalkBack). Android < 12 keeps the TextViews (their XML font).
        if (ir.konkur.planner.widget.W4Text.supported()) runCatching {
            val a = ir.konkur.planner.data.FocusState.app(ctx)
            val fam = if (a.customFontPath != null) "custom" else a.appFont
            val cap = textWidthPx(ctx, ctx.resources.displayMetrics.widthPixels)
            // expanded / heads-up: detail and «بعدی» wrap (v10: up to 3 lines — the full task + session clock must be there,
            // never cut); collapsed (≤ 64dp) keeps one line each
            val lines = if (buttons) EXPANDED_LINES else 1
            fun bmp(id: Int, img: Int, t: String?, sp: Float, bold: Boolean, day: Int, night: Int, maxLines: Int = lines, capOverride: Int? = null) {
                if (t.isNullOrBlank() || !has(img)) return
                val txt = Notifications.rtl(t)
                val tf = ir.konkur.planner.widget.W4Text.typeface(ctx, fam, 0, bold)
                val b = NotifText.render(ctx, txt, ir.konkur.planner.widget.W4Text.px(ctx, sp), tf, capOverride ?: if (id == R.id.nv_next) cap - ir.konkur.planner.widget.W4Text.dpPx(ctx, 13f) else cap, maxLines) ?: return
                rv.setViewVisibility(id, View.GONE); rv.setViewVisibility(img, View.VISIBLE)
                rv.setImageViewBitmap(img, b)
                rv.setContentDescription(img, txt)
                onBitmapText?.invoke(img, txt, tf, ir.konkur.planner.widget.W4Text.px(ctx, sp))
                if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(img, "setColorFilter", day, night) else rv.setInt(img, "setColorFilter", if (p.dark) night else day)
            }
            // v10: expanded title may wrap to a 2nd line rather than lose a word (collapsed keeps 1)
            val tl = if (buttons) 2 else 1
            if (band) bmp(R.id.nv_title, R.id.nv_title_img, c.headline, TITLE_SP, true, d.bandFg, n.bandFg, tl) else bmp(R.id.nv_title, R.id.nv_title_img, c.headline, TITLE_SP, true, d.fg, n.fg, tl)
            // v10: «هم‌اکنون:» / «بعدی:» lines open with a small task-kind icon (book, play, checklist, pencil, refresh, cup,
            // sun / moon) in the subject's colour on a soft disc of the same hue, day and night colours each ≥ 3:1 on the card
            fun kindIcon(box: Int, bg: Int, glyph: Int, key: String?, subjDay: Int, subjNight: Int): Boolean {
                if (key == null || !has(box)) return false
                val res = KIND_ICON[key] ?: return false
                rv.setViewVisibility(box, View.VISIBLE)
                rv.setImageViewResource(glyph, res)
                val gd = NotifStyles.onBg(subjDay, d.bg, 3.2); val gn = NotifStyles.onBg(subjNight, n.bg, 3.2)
                val bd = ir.konkur.planner.art.Col.mix(d.bg, subjDay or (0xFF shl 24), 0.16f); val bn = ir.konkur.planner.art.Col.mix(n.bg, subjNight or (0xFF shl 24), 0.24f)
                if (Build.VERSION.SDK_INT >= 31) { rv.setColorInt(glyph, "setColorFilter", gd, gn); rv.setColorInt(bg, "setColorFilter", bd, bn) }
                else { rv.setInt(glyph, "setColorFilter", if (p.dark) gn else gd); rv.setInt(bg, "setColorFilter", if (p.dark) bn else bd) }
                return true
            }
            // v9.2: the «هم‌اکنون» / «بعدی» text itself stays the TextViews set above (real width, META_SP, wraps) — only
            // their task-kind icons are drawn here
            if (c.meta.isNotBlank()) kindIcon(R.id.nv_meta_icbox, R.id.nv_meta_icbg, R.id.nv_meta_ic, NotifWork.iconKind(c.meta, c.kind), s.day.accent, s.night.accent)
            if (!nx.isNullOrBlank() && has(R.id.nv_next_row)) {
                val ns = c.nextSubject?.let { ir.konkur.planner.ui.theme.subjectArgb(it) }
                val nextIcon = kindIcon(R.id.nv_next_icbox, R.id.nv_next_icbg, R.id.nv_next_ic, NotifWork.iconKind(nx, null), ns ?: s.day.accent, ns ?: s.night.accent)
                if (nextIcon) rv.setViewVisibility(R.id.nv_next_dot, View.GONE)
            }
            // device shot device-shot (testPhone, One UI 7): the button labels were the last TextViews → system font, and
            // «توقف برنامه» was cut to «توقف برن...». They are bitmaps in the title's typeface + weight now, all three at
            // ONE size that fits the narrowest pill (shrunk from 13.5sp down to BTN_MIN_SP, never «…»); the ImageView is
            // centerInside, so a shade narrower than estimated scales the whole label down instead of clipping it.
            if (buttons && c.actions.isNotEmpty() && has(R.id.nv_btn_row) && has(R.id.nv_b1_img)) {
                val acts = c.actions.take(3)
                val tf = ir.konkur.planner.widget.W4Text.typeface(ctx, fam, 0, true)
                val pill = pillWidthPx(ctx, ctx.resources.displayMetrics.widthPixels, acts.size)
                val glyph = ir.konkur.planner.widget.W4Text.dpPx(ctx, 18f + 3f)     // nv_bN_ic 18dp + 3dp gap
                val pad = ir.konkur.planner.widget.W4Text.dpPx(ctx, 2 * 4f)         // nv_bN_box padding
                val texts = acts.map { Notifications.rtl(it.label) }
                val caps = acts.map { a -> pill - pad - (if (statusIconSmall(a.icon) != null) glyph else 0) }
                val sizes = buttonLabelSizesPx(ctx, texts, caps, tf)
                acts.forEachIndexed { i, a ->
                    // v9.2 (testPhone: «۵ دقیقه بیشتر» drawn on two lines): ALWAYS one line — the row's shared size (≥ BTN_MIN_SP),
                    // and a label that does not fit even at BTN_MIN_SP shrinks further on its own; never «…», text unchanged
                    val size = sizes[i]
                    val b = NotifText.renderLabel(ctx, texts[i], size, tf) ?: return@forEachIndexed
                    val primary = i == 0
                    rv.setViewVisibility(BTN_T[i], View.GONE); rv.setViewVisibility(BTN_BOX[i], View.VISIBLE); rv.setViewVisibility(BTN_IMG[i], View.VISIBLE)
                    rv.setImageViewBitmap(BTN_IMG[i], b)
                    rv.setContentDescription(BTN_IMG[i], texts[i])
                    val day = if (primary) d.btnFg else d.btn2Fg; val night = if (primary) n.btnFg else n.btn2Fg
                    if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(BTN_IMG[i], "setColorFilter", day, night) else rv.setInt(BTN_IMG[i], "setColorFilter", if (p.dark) night else day)
                    statusIconSmall(a.icon)?.let { ic -> rv.setViewVisibility(BTN_IC[i], View.VISIBLE); rv.setImageViewResource(BTN_IC[i], ic) }
                    onBitmapText?.invoke(BTN_IMG[i], texts[i], tf, size)
                }
            }
        }
        return rv
    }

    /** v9 row 56: 18dp colored status glyphs for buttons (day / night variants in drawable / drawable-night) */
    /** v10 task-kind icons of the «هم‌اکنون:» / «بعدی:» lines */
    val KIND_ICON: Map<String, Int> = mapOf("read" to R.drawable.nv_k_read, "video" to R.drawable.nv_k_video, "test" to R.drawable.nv_k_test,
        "analysis" to R.drawable.nv_k_analysis, "review" to R.drawable.nv_k_review, "break" to R.drawable.nv_k_break, "exam" to R.drawable.nv_k_exam,
        "sun" to R.drawable.nv_k_sun, "moon" to R.drawable.nv_k_moon)

    fun statusIconSmall(key: String?): Int? = when (key) {
        "done" -> R.drawable.st_done_sm; "partial" -> R.drawable.st_partial_sm; "missed" -> R.drawable.st_missed_sm; else -> null
    }

    /** v9 row 57: the colored large icon of a card — a gradient disc in the subject / kind colour with the white glyph of
     *  the card; the day-end summary shows the «گزارش ندادی» status mark. Bitmap (the shade takes no animation here). */
    fun largeIconSpec(card: NotifCard): Pair<Int, Int> {
        val glyph = when {
            card.icon == "dayend" -> R.drawable.st_missed
            // MyAppCfu: a session card (start / running / end) always shows its subject — never the break cup on a study card
            card.what != null -> icon(SubjectIcons.forCard(card.subject, card.icon))
            card.kind == NotifCard.Kind.WAKE -> R.drawable.nv_ic_sun
            card.kind == NotifCard.Kind.BED || card.kind == NotifCard.Kind.LIGHTS_OUT -> R.drawable.nv_ic_moon
            card.kind == NotifCard.Kind.BREAK -> R.drawable.nv_ic_cup
            card.kind == NotifCard.Kind.PAUSE -> R.drawable.nv_ic_pause
            card.kind == NotifCard.Kind.FOCUS -> R.drawable.nv_ic_shield
            // MyAppCfu: the subject's own glyph (an analysis of an economy test is the coin, not a generic sheet); the kind of
            // work is the small status-bar icon. Kind glyphs only without a subject.
            else -> icon(SubjectIcons.forCard(card.subject, card.icon))
        }
        val col = if (card.what != null && card.subject != "break" && card.subject != null) ir.konkur.planner.ui.theme.subjectArgb(card.subject)
        else if (card.what != null && card.subject == "break") 0xFF17803F.toInt() else when (card.kind) {
            NotifCard.Kind.WAKE -> 0xFFE8892B.toInt(); NotifCard.Kind.BED, NotifCard.Kind.LIGHTS_OUT -> 0xFF4B4FC4.toInt()
            NotifCard.Kind.BREAK -> 0xFF17803F.toInt()
            else -> if (card.icon == "dayend") 0xFFB4235A.toInt() else card.subject?.let { ir.konkur.planner.ui.theme.subjectArgb(it) } ?: 0xFF5B6CF0.toInt()
        }
        return glyph to col
    }
    fun largeIcon(ctx: Context, card: NotifCard, sizeDp: Float = 48f, accent: Int? = null): android.graphics.Bitmap? {
        val (glyph, col0) = largeIconSpec(card)
        val col = accent ?: col0
        val px = (sizeDp * ctx.resources.displayMetrics.density).toInt()
        val bmp = android.graphics.Bitmap.createBitmap(px, px, android.graphics.Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(bmp)
        val dark = ir.konkur.planner.art.Col.mix(col or (0xFF shl 24), 0xFF000000.toInt(), 0.28f)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(0f, 0f, px.toFloat(), px.toFloat(), col or (0xFF shl 24), dark, android.graphics.Shader.TileMode.CLAMP) }
        c.drawCircle(px / 2f, px / 2f, px / 2f, paint)
        val d = androidx.core.content.ContextCompat.getDrawable(ctx, glyph)?.mutate() ?: return bmp
        val inset = (px * if (glyph == R.drawable.st_missed) 0.16f else 0.26f).toInt()
        d.setBounds(inset, inset, px - inset, px - inset)
        if (glyph != R.drawable.st_missed) d.setTint(0xFFFFFFFF.toInt())
        else { val bg = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }; c.drawCircle(px / 2f, px / 2f, px / 2f - inset * 0.6f, bg) }
        d.draw(c)
        return bmp
    }

    /** v9: width of the text column on a [screenPx]-wide screen: system card margins + padding (2 × 16dp + 2 × 12dp),
     *  our padding (2 × 12dp), accent strip (14dp) and the 30dp icon box with its 10dp gap */
    fun textWidthPx(ctx: Context, screenPx: Int): Int =
        (screenPx - ir.konkur.planner.widget.W4Text.dpPx(ctx, if (Build.VERSION.SDK_INT >= 31) BTN_ROW_INSET_S_DP else TEXT_INSET_DP)).coerceAtLeast(160)
    const val TEXT_INSET_DP = 32f + 24f + 24f + 14f + 40f
    /** v9: Android 12+ — no strip, no own icon (system card + app icon) */
    const val TEXT_INSET_BARE_DP = 32f + 24f + 24f
    const val TITLE_SP = 15.5f
    /** v10: lines of line 2 / «بعدی» in the expanded and heads-up views */
    const val EXPANDED_LINES = 3
    /** button label: the XML size of nv_bN_t, and the smallest it may shrink to (≈ 0.8 ×, still above the 11sp of
     *  Material «label small»; below this the ImageView's centerInside takes over rather than any «…») */
    const val BTN_SP = 13.5f
    const val BTN_MIN_SP = 9f
    /** v9.2: «هم‌اکنون» / «بعدی» lines — about the title's second line (the user 2026-12-05), wrap up to this many lines */
    const val META_SP = 14f
    const val META_MAX_LINES = 6
    /** gap between pills (nv_b2 / nv_b3 layout_marginStart) */
    const val BTN_GAP_DP = 6f
    /**
     * Android 12+, measured on the user's test phone shot (device-shot, 411dp wide): the shade's custom area next to the
     * app icon column and the large icon is 203dp wide, the button row the same → 208dp of insets in total. The
     * screen-based [TEXT_INSET_BARE_DP] (80dp) over-estimated the pills by ~40dp each, which is how «توقف برنامه» got cut.
     */
    const val BTN_ROW_INSET_S_DP = 208f

    /** width of one of [n] equal pills (layout_weight 1 each) on a [screenPx]-wide screen */
    fun pillWidthPx(ctx: Context, screenPx: Int, n: Int): Int {
        val dp = ctx.resources.displayMetrics.density
        val row = if (Build.VERSION.SDK_INT >= 31) (screenPx - BTN_ROW_INSET_S_DP * dp).toInt().coerceAtLeast((150 * dp).toInt()) else textWidthPx(ctx, screenPx)
        val k = n.coerceIn(1, 3)
        return ((row - (k - 1) * BTN_GAP_DP * dp) / k).toInt()
    }

    /**
     * v9.2: the size of each label: ONE shared size for the row — the largest ≤ [BTN_SP] at which every label fits its
     * cap on one line, floored at [BTN_MIN_SP] — and, for a label that does not fit even at [BTN_MIN_SP], its own smaller
     * size at which it does (that label only). Every label is then exactly one line in its pill.
     */
    fun buttonLabelSizesPx(ctx: Context, texts: List<String>, capsPx: List<Int>, tf: android.graphics.Typeface): List<Float> {
        val shared = buttonTextPx(ctx, texts, capsPx, tf)
        val p = android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; textLocale = ir.konkur.planner.art.Fonts.FA }
        return texts.indices.map { i ->
            var size = shared
            p.textSize = size
            // own shrink below the floor, to a 1px hard stop (a pill is never that narrow)
            while (size > 1f && android.text.Layout.getDesiredWidth(texts[i], p) > capsPx[i]) { size *= 0.96f; p.textSize = size }
            size
        }
    }

    /** ONE label size for the whole row: the largest ≤ [BTN_SP] at which every label fits its cap on one line
     *  (floored at [BTN_MIN_SP]) — the pills then read as one even row */
    fun buttonTextPx(ctx: Context, texts: List<String>, capsPx: List<Int>, tf: android.graphics.Typeface): Float {
        val p = android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; textLocale = ir.konkur.planner.art.Fonts.FA }
        val max = ir.konkur.planner.widget.W4Text.px(ctx, BTN_SP); val min = ir.konkur.planner.widget.W4Text.px(ctx, BTN_MIN_SP)
        var size = max
        while (size > min) {
            p.textSize = size
            if (texts.indices.all { android.text.Layout.getDesiredWidth(texts[it], p) <= capsPx[it] }) return size
            size = (size * 0.96f).coerceAtLeast(min)
        }
        return min
    }

    /** collapsed, expanded, heads-up */
    fun views(ctx: Context, s0: Spec, pi: (NotifCard.Act) -> PendingIntent?): Triple<RemoteViews, RemoteViews, RemoteViews> {
        val s = plainCard(s0, Build.VERSION.SDK_INT)
        // collapsed: no buttons (≤ 64dp, CollapsedHeightTest); expanded + heads-up carry the buttons
        return Triple(fill(ctx, small(s.align), plainCard(s0, 31), false, pi), fill(ctx, big(s.style.family, s.align), s, true, pi), fill(ctx, headsUp(s.align), s, true, pi))
    }
    /** v9: on Android 12+ the custom view sits on the system card → palettes of the SOFT scheme (no own SOLID/INK fill) */
    fun plainCard(s: Spec, sdk: Int): Spec {
        if (sdk < 31 || s.style.scheme == NotifStyles.Scheme.SOFT || s.style.scheme == NotifStyles.Scheme.MONO) return s
        val st = s.style.copy(scheme = NotifStyles.Scheme.SOFT)
        return Spec(s.card, st, s.align, NotifStyles.palette(st, s.day.accent, s.day.accent, false), NotifStyles.palette(st, s.night.accent, s.night.accent, true))
    }
}
