package ir.konkur.planner.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.util.SizeF
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import ir.konkur.engine.Fa
import ir.konkur.engine.Jalali
import ir.konkur.engine.JalaliDate
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.R
import ir.konkur.planner.art.ArtStyle
import ir.konkur.planner.art.Col
import ir.konkur.planner.data.*
import ir.konkur.planner.ui.theme.subjectArgb
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt

/*
 * v4 home-screen widgets — real TextViews (app font through per-font layouts), shapes from drawables
 * (rounded background, clip-drawable bars/columns, ring shapes with level), no stretched bitmaps.
 * Responsive: on Android 12+ a RemoteViews(Map<SizeF, RemoteViews>) is built for the sizes the launcher reports
 * (OPTION_APPWIDGET_SIZES) — every size gets its own layout decisions. Older Android: the current min/max size.
 * Every resize (onAppWidgetOptionsChanged, also Samsung One UI) re-renders. Only the timeline is a bitmap, drawn
 * at the exact pixel size of that layout.
 */

abstract class W4Provider(private val kind: W4Kind) : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        val pr = goAsync()
        Widgets.scope.launch { try { W4.update(ctx, kind, ids) } finally { pr.finish() } }
    }
    override fun onAppWidgetOptionsChanged(ctx: Context, mgr: AppWidgetManager, id: Int, newOptions: Bundle?) {
        val pr = goAsync()
        Widgets.scope.launch { try { W4.update(ctx, kind, intArrayOf(id), newOptions) } finally { pr.finish() } }
    }
    // v15.2: every provider arms the midnight re-draw (scheduleClockTick arms it, and the 5-minute tick only for TICKING kinds)
    override fun onEnabled(ctx: Context) { Widgets.scheduleClockTick(ctx) }
    override fun onDeleted(ctx: Context, ids: IntArray) { WidgetStyles.forget(ctx, ids); ids.forEach { runCatching { ir.konkur.planner.data.Quotes.forget(ctx, it) } } }
}

/** Resolved widget look. */
class WLook(
    val font: Int, val scale: Float, val gravity: Int, val fg: Int, val fg2: Int, val accent: Int, val accent2: Int,
    val bg: Int, val alpha: Int, val radius: Int, val dense: Int, val dark: Boolean, val hidden: Set<String>, val arabic: Boolean,
    val auto: Boolean, val fgNight: Int, val fg2Night: Int, val bgNight: Int,
    val done: Int, val partial: Int, val missed: Int, val running: Int,
    /* v6: the font is drawn into bitmaps (launchers ignore @font in RemoteViews) */
    val family: String = "vazirmatn", val weight: Int = 0, val bitmap: Boolean = false,
    /** v13.1 per-widget «فونت آیه» / «فونت ترجمه» (bundled id or «file:<path>»), null = defaults */
    val verseFont: String? = null, val transFont: String? = null,
    /** v14: Arabic text colour (verse field and Arabic runs of mixed text); null = like the Persian text */
    val arColor: Int? = null
) {
    fun on(f: String) = f !in hidden
}

object W4 {
    /** kinds re-rendered by the light 5-minute non-waking tick (the clock itself is a TextClock and never ticks) */
    val TICKING = setOf(W4Kind.NEXT, W4Kind.DAYPROG, W4Kind.QUICK, W4Kind.TIMELINE, W4Kind.RING)

    /* ------------------------------------------------------------------ entry points */

    /**
     * v9 (audit «widget updateAll 2–3× per action rebuilding 30 widget types»): calls within [Debounce.WINDOW_MS] are
     * merged into ONE render pass (the last one wins); only widget kinds that are placed are rendered.
     */
    private val debounce = Debounce()
    fun updateAll(ctx: Context) {
        val app = ctx.applicationContext
        debounce.request(System.currentTimeMillis()) { Widgets.scope.launch { delay(Debounce.WINDOW_MS); if (debounce.fire()) renderAll(app) } }
    }

    /** v15.2 (speed): ONE snapshot for the whole pass (it was read again — ~10 database reads — for every placed provider) */
    private suspend fun renderAll(ctx: Context) {
        val placed = W4Kind.entries.filter { k -> runCatching { idsOf(ctx, k).isNotEmpty() }.getOrDefault(false) }
        if (placed.isEmpty()) return
        val snap = runCatching { W4Snap.load(ctx) }.getOrElse { null }
        for (k in placed) runCatching { update(ctx, k, idsOf(ctx, k), null, snap) }
    }
    private fun idsOf(ctx: Context, k: W4Kind): IntArray =
        AppWidgetManager.getInstance(ctx)?.let { m -> runCatching { m.getAppWidgetIds(ComponentName(ctx, k.cls)) }.getOrNull() } ?: IntArray(0)

    /** v6: re-renders every widget of every provider and waits until all are sent (settings path) */
    suspend fun updateAllNow(ctx: Context) {
        ir.konkur.planner.data.FocusState.invalidate()
        renderAll(ctx)
    }

    /** v13: the widgets that may show [k] — its own (legacy, hidden) provider and its family's host provider */
    suspend fun updateKind(ctx: Context, k: W4Kind) {
        updateClass(ctx, k)
        val host = W4Kind.host(k)
        if (host != k) updateClass(ctx, host)
    }

    /** every widget of provider [k]'s class (each renders its own variant) */
    suspend fun updateClass(ctx: Context, k: W4Kind) {
        val mgr = AppWidgetManager.getInstance(ctx) ?: return
        val ids = runCatching { mgr.getAppWidgetIds(ComponentName(ctx, k.cls)) }.getOrNull() ?: return
        if (ids.isNotEmpty()) update(ctx, k, ids)
    }

    fun anyPlaced(ctx: Context, kinds: Collection<W4Kind>): Boolean {
        val mgr = AppWidgetManager.getInstance(ctx) ?: return false
        return (kinds + kinds.map { W4Kind.host(it) }).toSet().any { runCatching { mgr.getAppWidgetIds(ComponentName(ctx, it.cls)).isNotEmpty() }.getOrDefault(false) }
    }

    /** v13: the kind widget [id] of provider [kind] shows (its variant chosen in «نوع ویجت»; default = the provider's own kind) */
    fun variantOf(a: AppPrefs, kind: W4Kind, id: Int): W4Kind {
        val stored = a.styles[WidgetStyles.idKey(id)]?.variant
        val name = ir.konkur.planner.art.WidgetFamilies.resolve(kind.name, stored)
        return W4Kind.entries.firstOrNull { it.name == name } ?: kind
    }

    suspend fun update(ctx: Context, kind: W4Kind, ids: IntArray, opts: Bundle? = null, loaded: W4Snap? = null) {
        val mgr = AppWidgetManager.getInstance(ctx) ?: return
        // v15.2: a snapshot that could not be read shows the calm error state (tap → refresh), not «برنامه‌ریز کنکور»
        val snap = loaded ?: runCatching { W4Snap.load(ctx) }.getOrElse { e -> android.util.Log.e("W4", "snapshot", e); null }
        if (snap == null) { for (id in ids) runCatching { mgr.updateAppWidget(id, fallback(ctx, kind, null)) }; return }
        val a = FocusState.app(ctx)
        for (id in ids) {
            val o = opts ?: runCatching { mgr.getAppWidgetOptions(id) }.getOrNull() ?: Bundle()
            val eff = variantOf(a, kind, id)
            val rv = runCatching { build(ctx, eff, id, snap, look(ctx, a, eff, id), o) }
                .getOrElse { e -> android.util.Log.e("W4", "render $kind", e); fallback(ctx, kind, e) }
            runCatching { mgr.updateAppWidget(id, rv) }.onFailure { e ->
                android.util.Log.e("W4", "update $kind", e)
                runCatching { mgr.updateAppWidget(id, fallback(ctx, kind, e)) }
            }
        }
    }

    /** sizes (dp) the launcher reports for this instance */
    fun sizesOf(o: Bundle, kind: W4Kind): List<SizeF> {
        if (Build.VERSION.SDK_INT >= 31) {
            @Suppress("DEPRECATION")
            val l = o.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
            if (!l.isNullOrEmpty()) return l.distinct().take(6)
        }
        val minW = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH); val maxW = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH)
        val minH = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT); val maxH = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT)
        if (minW > 0 && maxH > 0) return listOf(SizeF(minW.toFloat(), maxH.toFloat()), SizeF(maxW.toFloat(), minH.toFloat())).distinct()
        return listOf(SizeF(defaultW(kind), defaultH(kind)))
    }
    fun defaultW(k: W4Kind) = (70f * k.cellsW - 30f) + 16f
    fun defaultH(k: W4Kind) = (90f * k.cellsH - 20f)

    fun build(ctx: Context, kind: W4Kind, id: Int, s: W4Snap, look: WLook, o: Bundle): RemoteViews {
        // v6: bitmap text costs memory per size; two sizes (portrait + landscape) keep RemoteViews under its bitmap limit
        val sizes = sizesOf(o, kind).let { if (look.bitmap) it.take(2) else it }
        if (Build.VERSION.SDK_INT >= 31 && sizes.size > 1) {
            return RemoteViews(sizes.associateWith { sz -> render(ctx, kind, id, s, look, sz.width, sz.height) })
        }
        val portrait = ctx.resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
        val sz = if (sizes.size > 1) (if (portrait) sizes[0] else sizes[1]) else sizes[0]
        return render(ctx, kind, id, s, look, sz.width, sz.height)
    }

    private fun fallback(ctx: Context, kind: W4Kind, e: Throwable?): RemoteViews {
        val rv = RemoteViews(ctx.packageName, R.layout.w4_loading)
        // v15.2: the error state says what to do (it showed the app name only, as if still loading)
        rv.setTextViewText(R.id.w_loading_text, ir.konkur.planner.art.WidgetText.stateLine(ir.konkur.planner.art.WidgetText.State.ERROR))
        rv.setOnClickPendingIntent(android.R.id.background, refreshIntent(ctx, kind, -1))
        return rv
    }

    /* ------------------------------------------------------------------ style */

    /** v9 row 47/48: the phone's Material You / One UI palette (Android 12+) */
    fun dynamic(ctx: Context): ir.konkur.planner.art.WidgetSpec.Companion.Dyn? = if (Build.VERSION.SDK_INT < 31) null else runCatching {
        val r = ctx.resources
        ir.konkur.planner.art.WidgetSpec.Companion.Dyn(r.getColor(android.R.color.system_neutral1_50, null), r.getColor(android.R.color.system_neutral1_900, null),
            r.getColor(android.R.color.system_accent1_600, null), r.getColor(android.R.color.system_accent1_200, null))
    }.getOrNull()

    /**
     * integration (MyAppCfu): «the system» for the widgets is the host app's own light / dark choice when it forces one
     * (its «ظاهر» setting); only «خودکار» there follows the phone. Was: always the phone, so a student who set the app to
     * dark (or light) saw planner widgets in the other mode.
     */
    fun systemDark(ctx: Context): Boolean =
        ir.konkur.planner.bridge.PlannerSync.hostAppearance(ctx)?.dark
            ?: ((ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES)

    /** integration: «like the app» = the host app's Persian font (its «ظاهر» setting) when the planner has that font */
    fun hostFontOr(ctx: Context, fallback: String): String =
        ir.konkur.planner.bridge.PlannerSync.hostAppearance(ctx)?.font?.takeIf { it.isNotBlank() } ?: fallback

    fun look(ctx: Context, a: AppPrefs, kind: W4Kind, id: Int?, override: ArtStyle? = null): WLook {
        // integration: the host's week start, digits and subject colours (a widget can be drawn before any planner screen)
        runCatching { ir.konkur.planner.bridge.PlannerSync.applyHostLook(ctx) }
        ir.konkur.planner.ui.theme.SubjectColors.overrides = a.subjectColors
        val st = override ?: WidgetStyles.style4(a, kind, id)
        val (a1, a2) = ir.konkur.planner.ui.theme.accentArgb(ctx, a)
        // one look: inside the app its own font always wins (an older planner-imported font no longer overrides it)
        val appFont = ir.konkur.planner.bridge.PlannerSync.hostFontId(ctx) ?: if (a.customFontPath != null) "custom" else a.appFont
        val dyn = dynamic(ctx)
        val sp = ir.konkur.planner.art.WidgetSpec.resolve(st, appFont, systemDark(ctx), a1, Build.VERSION.SDK_INT, dyn)
        // v9: «رنگ‌های گوشی» keeps the phone's palette at night too (dark neutral + light accent)
        val night = ir.konkur.planner.art.WidgetSpec.resolve(if (st.theme == "you") st else st.copy(theme = "dark"), appFont, true, a1, Build.VERSION.SDK_INT, dyn)
        if (sp.family == "custom") ir.konkur.planner.art.Fonts.customPath = a.customFontPath
        // v12 «فونت اعلان و ویجت»: the widgets follow the same font setting as the notifications — a font (default: like
        // the app) is ALWAYS drawn as bitmaps (launchers ignore @font in RemoteViews, so a TextView is the phone font);
        // «فونت گوشی» keeps the TextViews. A per-widget font chosen in its own style still wins.
        // integration: inside the host the widgets are never in the phone font — «فونت گوشی» (or nothing chosen) means the
        // app's own Persian font (its «ظاهر», incl. «نون» / an imported font as a font file), always drawn as bitmaps
        val hosted = ir.konkur.planner.bridge.PlannerSync.hosted(ctx)
        val hostFont = if (hosted) (ir.konkur.planner.bridge.PlannerSync.hostFontId(ctx) ?: "vazirmatn") else null
        val pick = ir.konkur.planner.notify.FontPick.family(a) ?: hostFont
        // v14 (the user: «فونت ویجت عوض نمی‌شه»): ONE resolver for every widget kind — «app» at kind / instance level now means
        // inherit (in v13.1 a stored «مثل برنامه» shadowed the font chosen for all widgets) and the v14 «فونت و رنگ متن»
        // settings (Persian / Arabic font and colour) sit between the widget's own choice and the old global pick
        val typo = a.typo
        val allSt = a.styles["w:all"]; val kindSt = a.styles[WidgetStyles.kindKey4(kind)]; val instSt = id?.takeIf { it >= 0 }?.let { a.styles[WidgetStyles.idKey(it)] }
        val fam0 = if (override != null) (override.font?.takeIf { it != "app" } ?: typo.wFa ?: pick ?: sp.family)
            else ir.konkur.planner.art.TypoResolve.widgetFa(typo, allSt, kindSt, instSt, pick, sp.family.takeIf { st.font == null || st.font == "app" } ?: appFont)
        // one look: inside the app every widget text is in the app's font («فونت گوشی» included); the planner's own widget /
        // typo font choices apply only to the planner on its own
        val hostOwn = if (hosted) ir.konkur.planner.bridge.PlannerSync.hostFontId(ctx) else null
        val fam = hostOwn ?: if (hostFont != null && fam0 == "system") hostFont else fam0
        val verseFam = if (override != null) (override.verseFont ?: typo.wAr ?: ir.konkur.planner.notify.FontPick.verse(a))
            else ir.konkur.planner.art.TypoResolve.widgetAr(typo, kindSt, instSt, allSt, ir.konkur.planner.notify.FontPick.verse(a))
        val faColor = ir.konkur.planner.art.TypoResolve.widgetFaColor(typo, st.textColor)
        val arColor = ir.konkur.planner.art.TypoResolve.widgetArColor(typo, st.textColor).takeIf { typo.wArColor != null }
        // a font is always drawn as a bitmap (launchers ignore @font in RemoteViews); only «فونت گوشی» with no choice keeps TextViews
        val bmpOn = hosted || ((pick != null || typo.wFa != null || typo.wAr != null || (st.font != null && st.font != "app") || st.verseFont != null || st.transFont != null) && W4Text.supported())
        if (fam == "custom") ir.konkur.planner.art.Fonts.customPath = a.customFontPath
        val fg = faColor ?: sp.fg
        val useAuto = sp.auto && faColor == null
        return WLook(sp.layoutFont, sp.scale * ir.konkur.planner.notify.FontPick.scale(a), sp.gravity, fg, Col.a(fg, 0.66f), sp.accent, a2,
            sp.bg, sp.alpha, sp.radius, sp.dense, sp.dark, sp.hidden, sp.arabic,
            useAuto, night.fg, Col.a(night.fg, 0.66f), night.bg,
            a.status("done"), a.status("partial"), a.status("missed"), a.status("running"),
            fam, if (st.weight != null) sp.weight else ir.konkur.planner.notify.FontPick.weight(a), bmpOn, verseFam, st.transFont, arColor)
    }

    /* ------------------------------------------------------------------ intents */

    fun openIntent(ctx: Context, route: String): PendingIntent =
        PendingIntent.getActivity(ctx, ("w4" + route).hashCode(), ir.konkur.planner.PlannerEntry.intent(ctx).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP; putExtra("route", route)
        }, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    fun actionIntent(ctx: Context, what: String, block: Long): PendingIntent =
        PendingIntent.getBroadcast(ctx, ("w4" + what + block).hashCode(), Intent(ctx, WidgetActionReceiver::class.java).apply {
            action = "ir.konkur.planner.W4_$what.$block"; putExtra("what", what); putExtra("block", block)
        }, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    /** v14 verse widget «بعدی»: request code, action and extras carry the appWidgetId, so two verse widgets never share one
     *  PendingIntent (FLAG_UPDATE_CURRENT used to collapse them onto «quote_next.0», which advanced only a global slot) */
    fun quoteNextIntent(ctx: Context, kind: W4Kind, id: Int): PendingIntent =
        PendingIntent.getBroadcast(ctx, ("w4quote_next" + id).hashCode(), Intent(ctx, WidgetActionReceiver::class.java).apply {
            action = "ir.konkur.planner.W4_quote_next.w$id"; putExtra("what", "quote_next"); putExtra("kind", kind.name); putExtra("id", id)
        }, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    fun refreshIntent(ctx: Context, kind: W4Kind, id: Int): PendingIntent =
        PendingIntent.getBroadcast(ctx, ("w4refresh" + kind.name + id).hashCode(), Intent(ctx, WidgetActionReceiver::class.java).apply {
            action = "ir.konkur.planner.W4_refresh.${kind.name}.$id"; putExtra("what", "refresh"); putExtra("kind", kind.name); putExtra("id", id)
        }, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    /* ------------------------------------------------------------------ builder */

    class B(val ctx: Context, val kind: W4Kind, val id: Int, val l: WLook, val wDp: Float, val hDp: Float) {
        val pkg: String = ctx.packageName
        val root = RemoteViews(pkg, R.layout.w4_root)
        val f = l.font
        /** size class: 0 tiny (≤1 row), 1 small, 2 medium, 3 large */
        val rows: Int = when { hDp < 75 -> 0; hDp < 150 -> 1; hDp < 230 -> 2; else -> 3 }
        /** v10 (the user 2026-12-04 «ویجت‌های یک‌ردیفه خیلی ریزن»): one launcher row (70–110dp). Graphic widgets then drop
         *  their header and show their value large beside its caption instead of a few-dp ring / cell grid. */
        val oneRow: Boolean = hDp < 120
        val cols: Int = when { wDp < 120 -> 0; wDp < 200 -> 1; wDp < 290 -> 2; else -> 3 }
        val ts: Float = l.scale * when (l.dense) { 0 -> 0.92f; 2 -> 1.08f; else -> 1f }
        /** lines of ~20dp that fit under the header */
        val lineCap: Int get() = (((hDp - pad() * 2 - (if (rows > 0) 30 else 0)) / (19f * ts + 6)).toInt()).coerceAtLeast(1)
        /** v12: list rows that fit FULLY (a row is a 13sp bitmap line + 6dp padding ≈ 24dp × text scale) */
        val rowCap: Int get() = (((hDp - pad() * 2 - (if (rows > 0) 30 else 0)) / (24f * ts)).toInt()).coerceAtLeast(1)

        fun pad(): Float = when (l.dense) { 0 -> 8f; 2 -> 16f; else -> 12f }.let { if (rows == 0) it * 0.7f else it }

        /* ---------------- v13: real font metrics + ONE fitting rule ([ir.konkur.planner.art.WidgetLayoutFitter]) */
        val dens: Float = ctx.resources.displayMetrics.density
        fun dp(v: Float): Float = v * dens
        private fun wOf(bold: Boolean) = if (bold) maxOf(2, l.weight + 1).coerceAtMost(3) else l.weight.coerceIn(0, 3)
        /** size multiplier: [fam] drawn as large as Vazirmatn ([ir.konkur.planner.art.FontNorm]) */
        fun norm(fam: String = l.family, bold: Boolean = false): Float = runCatching { ir.konkur.planner.art.Fonts.norm(ctx, fam, wOf(bold)) }.getOrDefault(1f)
        /** normalized px size of [sp] (× text scale) in [fam] */
        fun sizePx(sp: Float, fam: String = l.family, bold: Boolean = false): Float = W4Text.px(ctx, sp * ts) * norm(fam, bold)
        fun metricsOf(fam: String = l.family, bold: Boolean = false) = runCatching { ir.konkur.planner.art.Fonts.metrics(ctx, fam, wOf(bold)) }.getOrNull()
        /** height in px of a one-line text bitmap of [sp] — the font's ascent + descent at its normalized size + padding */
        fun lineBmp(sp: Float, bold: Boolean = false, fam: String = l.family): Int {
            val sz = sizePx(sp, fam, bold); return W4Text.bmpH(ir.konkur.planner.art.FontNorm.lineHeight(metricsOf(fam, bold), sz), sz)
        }
        /** the root container's vertical padding (px) — the same value [init] sets */
        val padVPx: Float get() = ((pad() * dens).toInt() * 0.8f).toInt().toFloat()
        val radiusPx: Float get() = (if (l.radius < 0) 16f else l.radius.toFloat()) * dens
        /** content height = widget height − vertical padding − the bottom corner inset (− 1dp safety) */
        val contentH: Float get() = ir.konkur.planner.art.WidgetLayoutFitter.contentHeight(hDp * dens, padVPx, radiusPx) - dens

        private class Q(val v: RemoteViews, val item: ir.konkur.planner.art.WidgetLayoutFitter.Item, val fixed: Boolean)
        private val q = ArrayList<Q>()
        /** «+N …» line of dropped list rows */
        var moreLabel: String = "مورد دیگر"
        var moreClick: PendingIntent? = null
        /** what the fitter decided last (tests / preview checks) */
        var lastPlan: ir.konkur.planner.art.WidgetLayoutFitter.Plan? = null; private set
        fun addFixed(v: RemoteViews, hPx: Float, role: ir.konkur.planner.art.WidgetLayoutFitter.Role = ir.konkur.planner.art.WidgetLayoutFitter.Role.PRIMARY) {
            q += Q(v, ir.konkur.planner.art.WidgetLayoutFitter.Item(kotlin.math.ceil(hPx), role), true)
        }
        fun addFlex(v: RemoteViews, minPx: Float) { q += Q(v, ir.konkur.planner.art.WidgetLayoutFitter.Item(minPx, ir.konkur.planner.art.WidgetLayoutFitter.Role.FLEX, minPx), false) }
        /** room left for more items (content height − what is queued) */
        fun remaining(): Float = contentH - q.sumOf { it.item.need.toDouble() }.toFloat()
        private fun moreRowPx(): Float = lineBmp(11.5f) + dp(2f)
        /** lays the queued items into the widget: only what fits WHOLE; dropped list rows become one «+N …» line */
        fun finish() {
            val plan = ir.konkur.planner.art.WidgetLayoutFitter.plan(q.map { it.item }, contentH, moreRowPx())
            lastPlan = plan
            fun put(x: Q) {
                if (x.fixed && Build.VERSION.SDK_INT >= 31) {
                    val slot = RemoteViews(pkg, R.layout.w4_slot)
                    slot.removeAllViews(R.id.slot)
                    slot.addView(R.id.slot, x.v)
                    slot.setViewLayoutHeight(R.id.slot, x.item.heightPx, TypedValue.COMPLEX_UNIT_PX)
                    root.addView(R.id.w_content, slot)
                } else root.addView(R.id.w_content, x.v)
            }
            if (plan.moreAfter == -1) plan.keep.forEach { put(q[it]) }
            else for (i in plan.keep) {
                put(q[i])
                if (i == plan.moreAfter) {
                    val v = RemoteViews(pkg, W4Res.LINE[f])
                    val h = text(v, R.id.l_text, "+${Fa.digits(plan.more)} $moreLabel", 11.5f, l.fg2, true, maxLines = 1)
                    moreClick?.let { c -> v.setOnClickPendingIntent(R.id.l_text, c); v.setOnClickPendingIntent(R.id.l_text_img, c) }
                    put(Q(v, ir.konkur.planner.art.WidgetLayoutFitter.Item(maxOf(h.toFloat() + dp(2f), moreRowPx()), ir.konkur.planner.art.WidgetLayoutFitter.Role.LIST_ROW), true))
                }
            }
            // a flexible spacer at the end keeps the content at the top (rows never stretch)
            if (plan.keep.none { !q[it].fixed }) root.addView(R.id.w_content, RemoteViews(pkg, R.layout.w4_space))
        }

        init {
            val bgRes = when (l.radius) { -1 -> R.drawable.w4_bg_sys; 0 -> R.drawable.w4_bg_r0; in 1..9 -> R.drawable.w4_bg_r8; in 10..13 -> R.drawable.w4_bg_r12
                in 14..17 -> R.drawable.w4_bg_r16; in 18..21 -> R.drawable.w4_bg_r20; in 22..25 -> R.drawable.w4_bg_r24; in 26..29 -> R.drawable.w4_bg_r28
                in 30..35 -> R.drawable.w4_bg_r32; else -> R.drawable.w4_bg_r40 }
            root.removeAllViews(R.id.w_content)
            root.setImageViewResource(R.id.w_bg, bgRes)
            if (l.auto) root.setColorInt(R.id.w_bg, "setColorFilter", l.bg, l.bgNight) else root.setInt(R.id.w_bg, "setColorFilter", l.bg)
            root.setInt(R.id.w_bg, "setImageAlpha", l.alpha)
            if (Build.VERSION.SDK_INT >= 31 && l.radius >= 0) root.setViewOutlinePreferredRadius(android.R.id.background, l.radius.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
            val p = (pad() * ctx.resources.displayMetrics.density).toInt()
            root.setViewPadding(R.id.w_content, p, (p * 0.8f).toInt(), p, (p * 0.8f).toInt())
            root.setOnClickPendingIntent(R.id.w_content, openIntent(ctx, kind.route))
        }

        /** content width in px (widget width minus the side padding) */
        val contentPx: Int get() = W4Text.dpPx(ctx, wDp - pad() * 2)

        /** v13: returns the height in px the text takes (bitmap height, or the font's measured line box on the TextView path) */
        fun text(rv: RemoteViews, vid: Int, t: CharSequence, sp: Float? = null, color: Int = l.fg, second: Boolean = false, gravity: Int? = null,
                 bold: Boolean? = null, maxLines: Int? = null, widthPx: Int? = null, ellipsize: Boolean = false, fullWidth: Boolean = false, family: String? = null,
                 verse: Boolean = false, marks: W4Text.Marks? = null): Int {
            // v9: «·» reads as «۰» in Vazirmatn → Persian comma (plain strings only; styled text keeps its spans)
            // v9.2: every plain widget string follows «اعداد فارسی / انگلیسی» (Fa.text: Persian digits, Latin-script runs kept;
            // all Latin in English-digit mode)
            @Suppress("NAME_SHADOWING") val t: CharSequence = if (t is String) ir.konkur.planner.data.SubjectFa.sep(Fa.text(t)) else t
            val spec = W4Text.SPEC[vid]
            var drawnH = 0
            if (l.bitmap && spec != null) {
                val ok = runCatching {
                    val fam0 = family ?: l.family
                    val size = W4Text.px(ctx, (sp ?: spec.sp) * (if (spec.mode == W4Text.Mode.FIT) 1f else ts)) * (if (spec.mode == W4Text.Mode.FIT) 1f else norm(fam0, bold ?: spec.bold))
                    val tf = W4Text.typeface(ctx, family ?: l.family, l.weight, bold ?: spec.bold)
                    val cap = widthPx ?: when (spec.mode) {
                        W4Text.Mode.FULL -> contentPx
                        W4Text.Mode.TIGHT -> (contentPx * (if (vid == R.id.h_sub || vid == R.id.r_tail || vid == R.id.a_value) 0.45f else 0.8f)).toInt()
                        else -> (contentPx * 0.9f).toInt()
                    }
                    val ar = if (!verse && l.verseFont != null && ir.konkur.planner.art.ArabicRuns.hasMarks(t))
                        W4Text.ArStyle(W4Text.typeface(ctx, l.verseFont, l.weight, false), l.arColor, color) else null
                    val bmp0 = W4Text.draw(ctx, t, size, tf, if (fullWidth) W4Text.Mode.FULL else spec.mode, cap, maxLines ?: spec.maxLines, gravity ?: l.gravity,
                        lineMul = if (verse) 1.25f else 1.12f, ellipsize = ellipsize, verse = verse, marks = marks, ar = ar)
                    drawnH = bmp0?.height ?: 0
                    // v9 (device shot «۰٪» over the ring): the ring value is drawn on a transparent square whose text
                    // spans at most [RingFit.TEXT_SHARE] of it, so fitCenter keeps it inside the ring's hole
                    val bmp = if (vid == R.id.g_value && bmp0 != null) RingFit.pad(bmp0) else bmp0
                    val night = if (l.auto && (color == l.fg || color == l.fg2)) (if (second || color == l.fg2) l.fg2Night else l.fgNight) else null
                    W4Text.apply(rv, vid, spec, bmp, color, night, setHeight = spec.mode != W4Text.Mode.FIT && !(vid == R.id.l_text && (maxLines ?: 1) > 1))
                }.isSuccess
                if (ok) return drawnH
                rv.setViewVisibility(spec.img, View.GONE); rv.setViewVisibility(vid, View.VISIBLE)
            }
            rv.setTextViewText(vid, t)
            if (sp != null) rv.setTextViewTextSize(vid, TypedValue.COMPLEX_UNIT_SP, sp * ts)
            if (l.auto && (color == l.fg || color == l.fg2)) rv.setColorInt(vid, "setTextColor", color, if (second || color == l.fg2) l.fg2Night else l.fgNight)
            else rv.setTextColor(vid, color)
            if (gravity != null) rv.setInt(vid, "setGravity", gravity)
            return lineBmp(sp ?: spec?.sp ?: 13f, bold ?: spec?.bold ?: false) * (maxLines ?: 1).coerceAtLeast(1)
        }
        fun tint(rv: RemoteViews, vid: Int, c: Int, alpha: Int = 255) { rv.setInt(vid, "setColorFilter", c); if (alpha < 255) rv.setInt(vid, "setImageAlpha", alpha) }

        /** flexible item (rings, grids, big numbers): takes the room left, counted with a small minimum */
        fun add(v: RemoteViews) = addFlex(v, dp(18f))

        /** header: icon, one-line title, small sub, refresh button */
        fun head(title: String, sub: String = "", icon: Int = R.drawable.w4_ic_spark, showTitle: Boolean = l.on("title")) {
            val h = RemoteViews(pkg, W4Res.HEAD[f])
            // v9 row 57: colored static badge (gradient tile in the icon's hue + white glyph); RemoteViews can't animate
            // v15.2 (design kit: neutrals + ONE accent): a plain glyph in the accent, no coloured gradient tile per widget
            h.setImageViewResource(R.id.h_icon, icon); tint(h, R.id.h_icon, l.accent)
            // v13 ONE header rule ([ir.konkur.planner.art.HeaderFit], also used by the picker previews): whole title > sub > refresh;
            // the title is cut (at a word boundary, «…») only when it is wider than the whole header on its own
            val t = if (showTitle) title else ""
            val hp = ir.konkur.planner.art.HeaderFit.plan((contentPx - W4Text.dpPx(ctx, 22f + 2f)).toFloat(), natural(t, 13f, true).toFloat(),
                if (sub.isNotBlank() && cols > 0) natural(sub, 11f, false).toFloat() else 0f, W4Text.dpPx(ctx, 32f).toFloat(), W4Text.dpPx(ctx, 6f).toFloat(), narrow = cols <= 1)
            val shownTitle = if (hp.titleFits) t else ir.konkur.planner.art.TextFit.wordEllipsize(t) { c -> natural(c, 13f, true) <= hp.titleWidthPx }
            val th = text(h, R.id.h_title, shownTitle, 13f, widthPx = hp.titleWidthPx.toInt().coerceAtLeast(W4Text.dpPx(ctx, 24f)), ellipsize = false)
            if (!showTitle) h.setViewVisibility(R.id.h_icon, View.INVISIBLE)
            val sh = if (hp.showSub) text(h, R.id.h_sub, sub, 11f, l.fg2, true) else { h.setViewVisibility(R.id.h_sub, View.GONE); h.setViewVisibility(R.id.h_sub_img, View.GONE); 0 }
            if (hp.showRefresh) {
                tint(h, R.id.h_refresh, l.fg2, 220)
                // v14: on the verse widget the top button is «آیه‌ی بعدی» for THIS widget (it only re-rendered the same verse)
                h.setOnClickPendingIntent(R.id.h_refresh, if (kind == W4Kind.QUOTE && id >= 0) quoteNextIntent(ctx, kind, id) else refreshIntent(ctx, kind, id))
            } else h.setViewVisibility(R.id.h_refresh, View.GONE)
            h.setContentDescription(R.id.h_title_img, t)
            addFixed(h, maxOf(dp(30f), th.toFloat(), sh.toFloat()), ir.konkur.planner.art.WidgetLayoutFitter.Role.HEAD)
        }
        /** v9 (widget sheets 2026-12-03): on a narrow header the sub took its 45 % and squeezed the title bitmap to a few
         *  px («جلسه‌ی بعدی» at 2×1) → the sub is only shown when title + sub fit beside icon (22dp) and refresh (32dp) */
        /** natural one-line width in px of [t] at [sp] (× ts) in the widget font */
        fun natural(t: String, sp: Float, bold: Boolean): Int {
            val tp = android.text.TextPaint(Paint.ANTI_ALIAS_FLAG)
            tp.typeface = W4Text.typeface(ctx, l.family, l.weight, bold); tp.textSize = sizePx(sp, l.family, bold); tp.textLocale = ir.konkur.planner.art.Fonts.FA
            return kotlin.math.ceil(android.text.Layout.getDesiredWidth(Fa.text(ir.konkur.planner.data.SubjectFa.sep(t)), tp)).toInt() + 2
        }
        fun headFits(title: String, sub: String): Boolean {
            val tp = android.text.TextPaint(Paint.ANTI_ALIAS_FLAG)
            tp.typeface = W4Text.typeface(ctx, l.family, l.weight, true); tp.textSize = sizePx(13f, l.family, true); tp.textLocale = ir.konkur.planner.art.Fonts.FA
            val tw = android.text.Layout.getDesiredWidth(Fa.text(title), tp)
            tp.typeface = W4Text.typeface(ctx, l.family, l.weight, false); tp.textSize = sizePx(11f)
            val sw = android.text.Layout.getDesiredWidth(Fa.text(ir.konkur.planner.data.SubjectFa.sep(sub)), tp)
            return tw + sw + W4Text.dpPx(ctx, 22f + 32f + 6f + 4f) <= contentPx
        }
        /** for 1-row widgets: refresh as a tiny trailing icon on the same line */
        fun miniHead(title: String, sub: String) = head(title, sub)

        /** one line, never wrapped: cut at a word boundary with «…» when too wide; [role] OPTIONAL lines go first when space is short */
        fun line(t: String, sp: Float = 13f, bold: Boolean = false, color: Int = l.fg, click: PendingIntent? = null,
                 role: ir.konkur.planner.art.WidgetLayoutFitter.Role = ir.konkur.planner.art.WidgetLayoutFitter.Role.PRIMARY) {
            val v = RemoteViews(pkg, if (bold) W4Res.LINEB[f] else W4Res.LINE[f])
            val h = text(v, R.id.l_text, Fa.text(ir.konkur.planner.art.WidgetText.plain(t)), sp, color, gravity = l.gravity, bold = bold, maxLines = 1, ellipsize = true)
            if (click != null) { v.setOnClickPendingIntent(R.id.l_text, click); v.setOnClickPendingIntent(R.id.l_text_img, click) }
            addFixed(v, maxOf(h, lineBmp(sp, bold)).toFloat() + dp(2f), role)
        }
        /**
         * v13 complete text (the user: «پیام امروز» / the verse cut mid-sentence): [full] laid out on as many lines as the room
         * [availPx] holds, shrunk to 85 %, then shortened by whole sentences, then [short]; only if nothing fits is it cut at
         * a word boundary with «…». Returns whether the text shown is complete.
         */
        fun paraFit(full: String, short: String?, sp: Float, availPx: Float, color: Int = l.fg, click: PendingIntent? = null, family: String? = null,
                    verse: Boolean = false, marks: W4Text.Marks? = null, optional: Boolean = false): Boolean {
            // v15.2: the item is the text + 2dp; fit the text to the room minus those 2dp (a fitted paragraph was dropped by 3px)
            val availPx = availPx - dp(2f)
            val fam = family ?: l.family
            val tf = W4Text.typeface(ctx, fam, l.weight, false)
            val base = sizePx(sp, fam)
            val lm = if (verse) 1.25f else 1.12f
            val w = contentPx
            val clean = { t: String -> if (verse) t else ir.konkur.planner.data.SubjectFa.sep(Fa.text(t)) }
            val res = ir.konkur.planner.art.TextFit.fit(clean(full), short?.let(clean), availPx, 0.85f,
                height = { t, k -> W4Text.measureH(t, base * k, tf, w, lm, verse).toFloat() },
                wordCut = { t, k ->
                    val lineH = ir.konkur.planner.art.FontNorm.lineHeight(metricsOf(fam), base * k) * lm
                    val maxL = ((availPx - 2 * base * k * W4Text.PAD_K) / lineH).toInt().coerceAtLeast(1)
                    ir.konkur.planner.art.TextFit.wordEllipsize(t) { c -> W4Text.lineCount(c, base * k, tf, w, verse) <= maxL }
                })
            val v = RemoteViews(pkg, W4Res.LINE[f])
            val spec = W4Text.SPEC[R.id.l_text]
            var h = 0
            if (l.bitmap && spec != null) {
                val bmp = runCatching { W4Text.draw(ctx, res.text, base * res.scale, tf, W4Text.Mode.FULL, w, 40, l.gravity, lm, verse = verse, marks = marks) }.getOrNull()
                if (bmp != null) {
                    val night = if (l.auto && color == l.fg) l.fgNight else null
                    W4Text.apply(v, R.id.l_text, spec, bmp, color, night, true); h = bmp.height
                }
            }
            if (h == 0) {   // TextView path (Android < 12 / phone font): as many lines as fit
                v.setTextViewText(R.id.l_text, res.text); v.setInt(R.id.l_text, "setMaxLines", 40)
                v.setBoolean(R.id.l_text, "setSingleLine", false)
                v.setTextViewTextSize(R.id.l_text, TypedValue.COMPLEX_UNIT_SP, sp * ts * res.scale); v.setTextColor(R.id.l_text, color)
                h = W4Text.measureH(res.text, base * res.scale, tf, w, lm, verse)
            }
            if (click != null) { v.setOnClickPendingIntent(R.id.l_text, click); v.setOnClickPendingIntent(R.id.l_text_img, click) }
            addFixed(v, h.toFloat() + dp(2f), if (optional) ir.konkur.planner.art.WidgetLayoutFitter.Role.OPTIONAL else ir.konkur.planner.art.WidgetLayoutFitter.Role.PRIMARY)
            return res.complete
        }
        /** v13: every paragraph goes through [paraFit] (complete sentences in the room left) */
        @Suppress("UNUSED_PARAMETER")
        fun para(t: CharSequence, sp: Float = 14f, maxLines: Int = 4, color: Int = l.fg, click: PendingIntent? = null, family: String? = null) {
            paraFit(t.toString(), null, sp, remaining(), color, click, family)
        }
        fun big(value: String, captionFull: String, color: Int = l.fg, into: RemoteViews? = null, short: String = "") {
            // v15.2: a caption too wide for its room becomes its short form (whole words), never cut
            val caption = if (short.isBlank()) captionFull else ir.konkur.planner.art.WidgetText.caption(captionFull, short) { c ->
                if (rows <= 1 && into == null) natural(c, 12f, false) <= (contentPx / 2 - W4Text.dpPx(ctx, 4f)) * 2 - W4Text.dpPx(ctx, 12f)
                else natural(c, 12f, false) <= contentPx - W4Text.dpPx(ctx, 4f) }
            // v9 (widget sheets 2026-12-03): at one row the value got the few dp left under header + caption and was
            // drawn 5dp tall («۱۹۹», «۲۴») → value and caption side by side, the value gets the full height
            if (rows <= 1 && caption.isNotBlank() && into == null) {
                val box = hbox()
                stat(box, value, "", color)
                val c = RemoteViews(pkg, W4Res.STAT[f])
                c.setViewVisibility(R.id.s_value, View.GONE); c.setViewVisibility(R.id.s_value_img, View.GONE)
                val cw = contentPx / 2 - W4Text.dpPx(ctx, 4f)
                // two lines only when the caption fits in two (a 3-line caption ran out of the 1-row cell: «زنجیره» 2×1)
                text(c, R.id.s_label, Fa.text(caption), 12f, l.fg2, true, maxLines = if (natural(caption, 12f, false) <= cw * 2 - W4Text.dpPx(ctx, 12f)) 2 else 1, widthPx = cw)
                box.addView(R.id.x_box, c)
                addFlex(box, lineBmp(12f).toFloat()); return
            }
            val v = RemoteViews(pkg, W4Res.BIG[f])
            text(v, R.id.b_value, Fa.text(value), null, color)
            val ch = if (caption.isNotBlank()) text(v, R.id.b_caption, Fa.text(caption), 12f, l.fg2, true, ellipsize = true) else { v.setViewVisibility(R.id.b_caption, View.GONE); 0 }
            if (into != null) into.addView(R.id.x_box, v) else addFlex(v, ch + dp(22f))
        }
        /** v12: the ONE list-row component of every list widget — fixed title size, ellipsized (never shrunk); the tail
         *  (clock range) is a fixed-width, aligned column; status is the coloured icon, not text; past rows dimmed,
         *  the current / next row highlighted ([hi]) */
        fun row(dot: Int, title: String, tail: String, tailColor: Int = l.fg2, click: PendingIntent? = null, faded: Boolean = false, state: Int = 0, hi: Boolean = false) {
            val v = RemoteViews(pkg, W4Res.ROW[f])
            tint(v, R.id.r_dot, dot)
            // v9 row 56: «کامل / ناقص / نخواندم» as their own graphic icons (shape, not only colour)
            statusIcon(state)?.let { ic -> v.setImageViewResource(R.id.r_st, ic); v.setViewVisibility(R.id.r_st, View.VISIBLE); v.setViewVisibility(R.id.r_dot, View.GONE) }
            // v9: title capped at the width left beside the dot/icon and the tail (was 80 %, scaled down to a few px at 2×1)
            // fixed time column: as wide as the widest clock range «۲۰:۵۷ تا ۲۰:۵۷» (Persian digits are tabular in the bundled fonts)
            // v13: the time column is as wide as the widest time string of the chosen FORMAT (full «۰۶:۲۰ تا ۰۶:۴۰» → compact
            // «۰۶:۲۰–۰۶:۴۰» → start only «۰۶:۲۰»), the first that fits in 30 % of the width; the gap is constant (8dp);
            // the time is drawn at 88 % of the title size; the title gets the rest and is cut at a word boundary with «…»
            // v15.2: the clock is its own column and is NEVER cut: the widest form that fits 30 % (else 45 %) of the width, the
            // start clock otherwise at its full width; the title gets the rest (whole words + «…»)
            val fmt = timeFormat()
            val shownTail = if (tail.isNotBlank()) ir.konkur.planner.art.WidgetText.rowTime(tail) { natural(it, TIME_SP, false) <= contentPx * (if (fmt < 2) 0.30f else 0.45f) } else ""
            val col = if (shownTail.isNotBlank()) maxOf(natural(RowTime.probe(fmt), TIME_SP, false), natural(shownTail, TIME_SP, false)) else 0
            val gap = W4Text.dpPx(ctx, 8f)
            val cols = ir.konkur.planner.art.FontNorm.columns(contentPx, W4Text.dpPx(ctx, 21f), col.toFloat(), gap, shownTail.isNotBlank(), 0.6f)
            val th = text(v, R.id.r_title, Fa.text(ir.konkur.planner.art.WidgetText.plain(title)), ROW_SP, when { faded -> l.fg2; hi -> l.accent; else -> l.fg }, widthPx = cols.title, ellipsize = true, maxLines = 1, fullWidth = true)
            val tt = if (shownTail.isNotBlank()) text(v, R.id.r_tail, Fa.text(shownTail), TIME_SP, tailColor, true, gravity = Gravity.LEFT, widthPx = cols.time, ellipsize = false, fullWidth = true, maxLines = 1)
                else { v.setViewVisibility(R.id.r_tail, View.GONE); 0 }
            if (Build.VERSION.SDK_INT >= 31) {
                v.setViewLayoutWidth(R.id.r_tail_img, cols.time.toFloat(), TypedValue.COMPLEX_UNIT_PX)
                v.setViewLayoutMargin(R.id.r_tail_img, RemoteViews.MARGIN_START, gap.toFloat(), TypedValue.COMPLEX_UNIT_PX)
            }
            if (click != null) v.setOnClickPendingIntent(R.id.r_root, click)
            // v13 accessible text in the user's format «فارسی دوازدهم درس ۱۶ | از ۲۱:۳۵ تا ۲۱:۵۷»
            v.setContentDescription(R.id.r_root, if (tail.isNotBlank()) ir.konkur.planner.notify.SessionText.body(title, tail) else title)
            addFixed(v, rowPx().coerceAtLeast(maxOf(th, tt).toFloat() + dp(6f)), ir.konkur.planner.art.WidgetLayoutFitter.Role.LIST_ROW)
        }
        // v6: removeAllViews first — when a launcher RE-applies RemoteViews with the same layout (every update on
        // Samsung / Pixel), addView actions append to the views already there, which repeated the whole widget
        // content again and again («برنامه‌ی امروز» ×5). Clearing the container first makes every update replace it.
        fun hbox(wrap: Boolean = false, ltr: Boolean = false): RemoteViews =
            RemoteViews(pkg, if (ltr) R.layout.w4_hboxl else if (wrap) R.layout.w4_hboxw else R.layout.w4_hbox).also { it.removeAllViews(R.id.x_box) }
        fun stat(box: RemoteViews, value: String, label: String, color: Int = l.fg) {
            val v = RemoteViews(pkg, W4Res.STAT[f])
            text(v, R.id.s_value, Fa.text(value), null, color)
            if (label.isNotBlank()) text(v, R.id.s_label, Fa.text(label), 11f, l.fg2, true) else v.setViewVisibility(R.id.s_label, View.GONE)
            box.addView(R.id.x_box, v)
        }
        fun ring(box: RemoteViews, frac: Float, value: String, label: String, color: Int, click: PendingIntent? = null, perRow: Int = 1) {
            val v = RemoteViews(pkg, W4Res.RING[f])
            // v9: TextView path — the text box is inset to the ring's hole (ring ≈ the cell width of [perRow] rings)
            run {
                val cellW = contentPx / perRow.coerceAtLeast(1)
                val ringH = W4Text.dpPx(ctx, (hDp - pad() * 2 - (if (rows > 0) 30 else 0) - 16).coerceAtLeast(24f))
                val ring = minOf(cellW, ringH)
                val ix = RingFit.insetPx(ring) + (cellW - ring) / 2; val iy = RingFit.insetPx(ring)
                v.setViewPadding(R.id.g_value, ix, iy, ix, iy)
            }
            tint(v, R.id.g_track, color, 50); tint(v, R.id.g_prog, color)
            v.setInt(R.id.g_prog, "setImageLevel", (frac.coerceIn(0f, 1f) * 10000).roundToInt())
            text(v, R.id.g_value, Fa.text(value), null, l.fg)
            if (label.isNotBlank()) text(v, R.id.g_label, Fa.text(label), 11f, l.fg2, true) else v.setViewVisibility(R.id.g_label, View.GONE)
            if (click != null) { v.setOnClickPendingIntent(R.id.g_value, click); v.setOnClickPendingIntent(R.id.g_value_img, click) }
            box.addView(R.id.x_box, v)
        }
        fun bar(label: String, value: String, frac: Float, color: Int, role: ir.konkur.planner.art.WidgetLayoutFitter.Role = ir.konkur.planner.art.WidgetLayoutFitter.Role.PRIMARY) {
            val v = RemoteViews(pkg, W4Res.BAR[f])
            val vw = natural(value, 11.5f, false).coerceAtMost((contentPx * 0.45f).toInt())
            val lh = text(v, R.id.a_label, Fa.text(label), 12f, widthPx = (contentPx - vw - W4Text.dpPx(ctx, 8f)).coerceAtLeast(W4Text.dpPx(ctx, 24f)), ellipsize = true)
            val vh = text(v, R.id.a_value, Fa.text(value), 11.5f, l.fg2, true, ellipsize = true)
            // v13 (the user: at 0 % the bar was invisible): the track is the text colour at 30 % — visible on any background
            tint(v, R.id.a_track, l.fg2, 80); tint(v, R.id.a_fill, color)
            v.setInt(R.id.a_fill, "setImageLevel", (frac.coerceIn(0f, 1f) * 10000).roundToInt())
            addFixed(v, maxOf(lh, vh).toFloat() + dp(3f + 7f + 5f), role)
        }
        /** v13 list row height: the taller of title / time bitmaps and the 15dp status icon, + 6dp padding */
        fun rowPx(): Float = maxOf(lineBmp(ROW_SP, true), lineBmp(TIME_SP), W4Text.dpPx(ctx, 15f)).toFloat() + dp(6f)
        /** v13: the widest time format whose probe fits 30 % of the width */
        fun timeFormat(): Int = (0..2).firstOrNull { natural(RowTime.probe(it), TIME_SP, false) <= contentPx * 0.30f } ?: 2
        fun col(box: RemoteViews, frac: Float, label: String, color: Int, track: Int) {
            val v = RemoteViews(pkg, W4Res.COL[f])
            tint(v, R.id.c_track, track, 40); tint(v, R.id.c_fill, color)
            v.setInt(R.id.c_fill, "setImageLevel", (frac.coerceIn(0f, 1f) * 10000).roundToInt())
            if (label.isNotBlank()) text(v, R.id.c_label, label, 10.5f, l.fg2, true) else v.setViewVisibility(R.id.c_label, View.GONE)
            box.addView(R.id.x_box, v)
        }
        fun cell(box: RemoteViews, t: String, bg: Int, alpha: Int, fg: Int = l.fg) {
            val v = RemoteViews(pkg, W4Res.CELL[f])
            tint(v, R.id.k_bg, bg, alpha)
            if (t.isNotEmpty()) text(v, R.id.k_text, t, null, fg) else v.setViewVisibility(R.id.k_text, View.GONE)
            box.addView(R.id.x_box, v)
        }
        /** v15.2: [label] stays ≥ 9sp in its share of a row of [n] buttons (6dp gaps, 8dp inner padding) */
        fun btnFits(label: String, n: Int): Boolean {
            val bw = (contentPx - W4Text.dpPx(ctx, 6f) * (n - 1)) / n.coerceAtLeast(1)
            return natural(label, 9f, true) <= bw - W4Text.dpPx(ctx, 8f)
        }
        fun btn(box: RemoteViews, label: String, color: Int, pi: PendingIntent) {
            val v = RemoteViews(pkg, W4Res.BTN[f])
            // v9: opaque fill darkened until white reads ≥ 4.6:1 (was lum-threshold: white on green/orange 2.0–2.6:1)
            val fill = Col.fillForWhite(color)
            tint(v, R.id.n_bg, fill, 255)
            text(v, R.id.n_text, label, null, Col.onFill(fill))
            v.setOnClickPendingIntent(R.id.n_root, pi)
            box.addView(R.id.x_box, v)
        }
        fun space() = addFlex(RemoteViews(pkg, R.layout.w4_space), 0f)
        fun gap() = addFixed(RemoteViews(pkg, R.layout.w4_gap), dp(6f), ir.konkur.planner.art.WidgetLayoutFitter.Role.OPTIONAL)
        fun boxAdd(box: RemoteViews, minDp: Float = 18f) = addFlex(box, dp(minDp))
        fun timer(baseElapsed: Long, countDown: Boolean, color: Int) {
            // v12: the Chronometer is a TextView (phone font). In the chosen font the timer is a bitmap of the minutes
            // («۲۱» / «۱:۰۵»), re-drawn at every minute boundary by the clock tick (Widgets.bitmapClock covers TIMER)
            if (l.bitmap) {
                val ms = if (countDown) baseElapsed - SystemClock.elapsedRealtime() else SystemClock.elapsedRealtime() - baseElapsed
                val t = ir.konkur.planner.notify.CountdownText.format(ms.coerceAtLeast(0))
                val bmp = runCatching { W4Text.draw(ctx, "\u2066$t\u2069", W4Text.px(ctx, (if (rows <= 1) 28f else 40f) * ts), W4Text.typeface(ctx, l.family, l.weight, true),
                    W4Text.Mode.FIT, contentPx, 1, Gravity.CENTER_HORIZONTAL) }.getOrNull()
                if (bmp != null) {
                    val v = RemoteViews(pkg, R.layout.w4_img)
                    v.setImageViewBitmap(R.id.i_img, bmp)
                    v.setContentDescription(R.id.i_img, t)
                    v.setInt(R.id.i_img, "setColorFilter", color)
                    add(v); return
                }
            }
            val v = RemoteViews(pkg, W4Res.TIMER[f])
            val cid = ir.konkur.planner.notify.ChronoPick.pick(R.id.t_chrono, R.id.t_chrono_lat)
            v.setViewVisibility(R.id.t_chrono, if (cid == R.id.t_chrono) android.view.View.VISIBLE else android.view.View.GONE)
            v.setViewVisibility(R.id.t_chrono_lat, if (cid == R.id.t_chrono_lat) android.view.View.VISIBLE else android.view.View.GONE)
            v.setChronometer(cid, baseElapsed, null, true)
            if (Build.VERSION.SDK_INT >= 24) v.setChronometerCountDown(cid, countDown)
            v.setTextColor(cid, color)
            v.setTextViewTextSize(cid, TypedValue.COMPLEX_UNIT_SP, (if (rows <= 1) 28f else 40f) * ts)
            add(v)
        }
        fun textClock(color: Int) {
            if (l.bitmap) {
                // v6: the clock in the chosen font: drawn now, re-drawn every minute by ClockTickReceiver (exact, non-waking)
                val now = java.util.Calendar.getInstance()
                val t = Fa.digits("%02d:%02d".format(now.get(java.util.Calendar.HOUR_OF_DAY), now.get(java.util.Calendar.MINUTE)))
                val bmp = runCatching { W4Text.draw(ctx, "\u2066$t\u2069", W4Text.px(ctx, 64f), W4Text.typeface(ctx, l.family, l.weight, true),
                    W4Text.Mode.FIT, contentPx, 1, Gravity.CENTER_HORIZONTAL) }.getOrNull()
                if (bmp != null) {
                    val v = RemoteViews(pkg, R.layout.w4_img)
                    v.setImageViewBitmap(R.id.i_img, bmp)
                    if (l.auto && color == l.fg && Build.VERSION.SDK_INT >= 31) v.setColorInt(R.id.i_img, "setColorFilter", color, l.fgNight) else v.setInt(R.id.i_img, "setColorFilter", color)
                    add(v); return
                }
            }
            val v = RemoteViews(pkg, W4Res.TCLOCK[f])
            v.setTextColor(R.id.t_clock, color)
            add(v)
        }
        /** progress bar with label + value, used for block / day elapsed vs remaining */
        fun prog(label: String, value: String, frac: Float, color: Int) = bar(label, value, frac, color)
        fun image(bmp: Bitmap, desc: String? = null) {
            val v = RemoteViews(pkg, R.layout.w4_img)
            v.setImageViewBitmap(R.id.i_img, bmp)
            if (desc != null) v.setContentDescription(R.id.i_img, desc)
            addFlex(v, minOf(bmp.height.toFloat(), dp(30f)))
        }
        fun empty(t: String) { space(); paraFit(t, null, 13f, remaining(), l.fg2); space() }
    }

    /* ------------------------------------------------------------------ rendering per kind */

    fun render(ctx: Context, kind: W4Kind, id: Int, s: W4Snap, l: WLook, wDp: Float, hDp: Float): RemoteViews {
        val b = B(ctx, kind, id, l, wDp, hDp)
        if (!s.onboarded) {
            b.head(kind.fa); b.empty("برای شروع، برنامه را باز کن"); b.finish(); return b.root
        }
        when (kind) {
            W4Kind.TODAY -> today(b, s)
            W4Kind.NEXT -> next(b, s)
            W4Kind.CLOCK -> clock(b, s)
            W4Kind.RING -> todayRing(b, s)
            W4Kind.WEEK -> week(b, s)
            W4Kind.QUICK -> quick(b, s)
            W4Kind.REVIEWS -> listWidget(b, "مرورهای امروز", s.reviews, R.drawable.w4_ic_star, "امروز مروری نداری")
            W4Kind.TESTS -> tests(b, s)
            W4Kind.STREAK -> streak(b, s)
            W4Kind.MONTH -> month(b, s)
            W4Kind.QUOTE -> quote(b, s)
            W4Kind.TIMER -> timer(b, s)
            W4Kind.SUBJECTS -> subjects(b, s)
            W4Kind.OVERALL -> overall(b, s)
            W4Kind.KONKUR -> countdown(b, "تا کنکور", "کنکور", s.konkurDays, s.konkurDate, R.drawable.w4_ic_target)
            W4Kind.NAHAEI -> countdown(b, "تا نهایی", "امتحان نهایی", s.nahaeiDays, s.nahaeiDate, R.drawable.w4_ic_cal)
            W4Kind.FEEDBACK -> feedback(b, s)
            W4Kind.TOMORROW -> tomorrow(b, s)
            W4Kind.DAYPROG -> dayProg(b, s)
            W4Kind.HEAT -> heat(b, s)
            W4Kind.REPORT -> report(b, s)
            W4Kind.SARBAZ -> sarbaz(b, s)
            W4Kind.SARBAZ_QUICK -> sarbazQuick(b, s)
            W4Kind.TIP -> tip(b, s)
            W4Kind.BARS -> bars(b, s)
            W4Kind.TIMELINE -> timeline(b, s)
            W4Kind.NEXT3 -> next3(b, s)
            W4Kind.DATE -> date(b, s)
            W4Kind.PASS -> pass(b, s)
            W4Kind.BOOK -> book(b, s)
        }
        b.finish()
        return b.root
    }

    /** v6: never «تمام شد» while sessions of today are still unlogged */
    private fun doneText(s: W4Snap): String {
        if (s.rows.isEmpty()) return s.emptyText
        // v15.2: the calm state lines of [ir.konkur.planner.art.WidgetText] (no minutes, no pressure)
        val open0 = s.rows.count { it.state == 0 && it.end <= s.nowMin }
        val pending = s.rows.count { it.state == 0 && it.end > s.nowMin }
        if (pending == 0 && s.rows.none { it.state == 4 }) return ir.konkur.planner.art.WidgetText.stateLine(when {
            open0 > 0 -> ir.konkur.planner.art.WidgetText.State.DAY_OPEN_UNLOGGED
            s.rows.all { it.state == 1 } -> ir.konkur.planner.art.WidgetText.State.DAY_DONE_ALL
            else -> ir.konkur.planner.art.WidgetText.State.DAY_DONE_SOME }, open0)
        // v13: completed vs planned ([ir.konkur.planner.data.DaySummary]) — «آفرین» only when every session is DONE
        val ss = s.rows.map { DaySummary.Session(it.start, it.end, when (it.state) { 1 -> BlockStatus.DONE; 2 -> BlockStatus.PARTIAL; 3 -> BlockStatus.MISSED; else -> BlockStatus.PENDING }, it.state == 4) }
        val c = DaySummary.counts(ss, s.nowMin)
        val open = s.rows.count { it.state == 0 }
        return when (val st = DaySummary.state(c)) {
            DaySummary.State.ALL_DONE -> "همه‌ی جلسه‌های امروز انجام شد، آفرین"
            DaySummary.State.DAY_OVER_SOME, DaySummary.State.DAY_OVER_NONE -> DaySummary.text(st, c).let { "${it.title}. ${it.body}" }
            else -> if (open > 0) "${Fa.digits(open)} جلسه‌ی امروز ثبت نشده؛ بزن و ثبت کن" else DaySummary.text(st, c).title
        }
    }
    /** v9 row 56: 1 کامل, 2 ناقص, 3 نخواندم → vector icon (day / night variants in drawable / drawable-night) */
    fun statusIcon(state: Int): Int? = when (state) { 1 -> R.drawable.st_done; 2 -> R.drawable.st_partial; 3 -> R.drawable.st_missed; else -> null }
    /** widest clock range, the width of the aligned time column */
    const val RANGE_PROBE = "۲۰:۵۸\u00A0تا\u00A0۲۰:۵۸"
    /** v13 row title / time sizes: the time is ≈ 88 % of the title */
    const val ROW_SP = 13f
    const val TIME_SP = 11.5f
    private fun stateColor(l: WLook, st: Int, subject: Int) = when (st) { 1 -> l.done; 2 -> l.partial; 3 -> l.missed; 4 -> l.running; else -> subject }
    private fun stateWord(st: Int) = when (st) { 1 -> "کامل"; 2 -> "ناقص"; 3 -> "نخواندم"; 4 -> "در حال انجام"; else -> "" }

    private fun today(b: B, s: W4Snap) {
        val l = b.l
        b.head("برنامه‌ی امروز", if (l.on("date")) s.dateShort else "", R.drawable.w4_ic_book)
        // v13.1 (the user 2026-12-07): no plan at all → say so; a tap opens the app, which builds the plan by itself
        if (s.rows.isEmpty() && s.tomorrowRows.isEmpty()) {
            b.space()
            b.line(ir.konkur.planner.art.WidgetText.stateLine(ir.konkur.planner.art.WidgetText.State.NO_PLAN).let { t -> if (b.natural(t, 14f, true) <= b.contentPx) t else ir.konkur.planner.art.WidgetText.stateShort(ir.konkur.planner.art.WidgetText.State.NO_PLAN) }, 14f, true, click = openIntent(b.ctx, "home"))
            b.line("بزن تا برنامه خودکار چیده شود", 12f, color = l.fg2, click = openIntent(b.ctx, "home"), role = ir.konkur.planner.art.WidgetLayoutFitter.Role.OPTIONAL)
            b.space(); return
        }
        val rowH = b.rowPx()
        val cap = (b.remaining() / rowH).toInt().coerceAtLeast(1)
        // today's rows that are still ahead (not logged)
        val open = s.rows.count { it.state == 0 || it.state == 4 }
        if (s.rows.size >= cap || open >= cap) {
            // v13: the rows that fit WHOLE (measured row height, the «+N» line reserved); the window starts one row before the next session
            val fit = ir.konkur.planner.art.FontNorm.fitRows(s.rows.size, b.remaining(), rowH, b.lineBmp(11.5f) + b.dp(2f)).shown.coerceAtLeast(1)
            val start = (s.rows.indexOfFirst { it.isNext }.takeIf { it >= 0 } ?: 0).let { (it - 1).coerceAtLeast(0) }.coerceAtMost((s.rows.size - fit).coerceAtLeast(0))
            b.moreLabel = "جلسه‌ی دیگر"; b.moreClick = openIntent(b.ctx, "plan")
            s.rows.drop(start).forEach { r -> todayRow(b, r, "") }
            return
        }
        // v13.1 fill rule: today's rows, then tomorrow's sessions (absolute date), then the day line and a tip — never a blank half
        s.rows.forEach { r -> todayRow(b, r, "") }
        var left = cap - s.rows.size
        if (open == 0 && s.tomorrowRows.isNotEmpty() && left >= 2) {
            b.line(if (s.rows.isEmpty()) "امروز جلسه‌ای نمانده · فردا" else "فردا", 11.5f, true, color = l.fg2); left--
            s.tomorrowRows.take(left).forEach { r -> todayRow(b, r, "فردا "); left-- }
        }
        // v15.2: no minutes total here (stats noise); the room goes to the tip
        if (left >= 2 && s.tip.isNotBlank()) b.paraFit(s.tip, null, 12f, (b.remaining() - b.dp(4f)).coerceAtLeast(rowH), l.fg2)
        b.space()
    }

    private fun todayRow(b: B, r: W4Snap.Row, prefix: String) {
        val l = b.l
        // v15.2: «فردا» is the line above tomorrow's rows, never inside the time column (it pushed the clock out: «فردا…»)
        val tail = if (l.on("time")) r.range else ""
        val past = r.state in 1..3
        b.row(stateColor(l, r.state, r.color), RowTitle.short(if (l.on("detail") && b.cols >= 3 && r.detail.isNotBlank()) "${r.title} · ${r.detail}" else r.title),
            tail, if (past) stateColor(l, r.state, l.fg2) else l.fg2, openIntent(b.ctx, if (prefix.isEmpty()) "focus/${r.id}" else "plan"), faded = past, state = if (l.on("status")) r.state else 0, hi = r.isNext)
    }

    private fun next(b: B, s: W4Snap) {
        val l = b.l
        val n = s.next
        // v14 ONE fill rule ([ir.konkur.planner.art.WidgetFill]) by launcher cells: no plan → «بچین»; the next session; today's
        // progress + debt; tomorrow's sessions; a tip — in that order, as many as the widget holds (never an empty half)
        val (cc, cr) = ir.konkur.planner.art.WidgetFill.cells(b.wDp, b.hDp)
        // v15.2: no «بدهی» line (pressure, stats noise) — the open sessions are named calmly in the day-over state instead
        val debt = 0
        val fin = ir.konkur.planner.art.WidgetFill.In(hasPlan = s.rows.isNotEmpty() || s.tomorrowRows.isNotEmpty(), hasNext = n != null,
            todayOver = n == null && s.rows.isNotEmpty(), debt = debt, tomorrow = s.tomorrowRows.size, hasTip = s.tip.isNotBlank())
        val open = s.rows.count { it.state == 0 && it.end <= s.nowMin }
        val st = ir.konkur.planner.art.WidgetText.state(fin.hasPlan, n != null, n?.running == true, s.rows.size, open, s.rows.isNotEmpty() && s.rows.all { it.state == 1 }, s.sleeping)
        val parts = ir.konkur.planner.art.WidgetFill.plan(cc, cr, fin)
        if (ir.konkur.planner.art.WidgetFill.Part.MAKE_PLAN in parts) {
            if (!b.oneRow) b.head("جلسه‌ی بعدی", "", R.drawable.w4_ic_play)
            b.space()
            b.line(ir.konkur.planner.art.WidgetText.stateLine(ir.konkur.planner.art.WidgetText.State.NO_PLAN).let { t -> if (b.natural(t, 14f, true) <= b.contentPx) t else ir.konkur.planner.art.WidgetText.stateShort(ir.konkur.planner.art.WidgetText.State.NO_PLAN) }, 14f, true, click = openIntent(b.ctx, "home"))
            if (b.lineCap >= 3 || !b.oneRow) { val box = b.hbox(wrap = true); b.btn(box, "بچین", l.accent, openIntent(b.ctx, "home")); b.boxAdd(box) }
            b.space(); return
        }
        // v15.2 sleep hours: one calm line and the first session's clock — no buttons, no progress, no tip
        if (st == ir.konkur.planner.art.WidgetText.State.SLEEP && n != null) {
            if (!b.oneRow) b.head("وقت خواب", "", R.drawable.w4_ic_clock)
            b.space()
            val firstLine = ir.konkur.planner.art.WidgetText.firstSession(n.range) { b.natural(it, if (b.oneRow) 12f else 13f, false) <= b.contentPx }
            b.line(ir.konkur.planner.art.WidgetText.stateLine(st).let { t -> if (b.natural(t, 14f, true) <= b.contentPx) t else ir.konkur.planner.art.WidgetText.stateShort(st) }, 14f, true)
            if (!b.oneRow) b.line(firstLine, 13f, color = l.fg2) else b.line(firstLine, 12f, color = l.fg2, role = ir.konkur.planner.art.WidgetLayoutFitter.Role.OPTIONAL)
            b.space(); return
        }
        if (n == null) {
            // v14: one launcher row → no header (the one line gets the room, as in the verse widget)
            if (!b.oneRow) b.head("جلسه‌ی بعدی", if (l.on("date")) s.dateShort else "", R.drawable.w4_ic_play)
            val line = ir.konkur.planner.art.WidgetText.stateLine(st, open)
            if (b.oneRow) { b.line(line.let { t -> if (b.natural(t, 13f, true) <= b.contentPx) t else ir.konkur.planner.art.WidgetText.stateShort(st) }, 13f, true); b.space(); return }
            b.line(line.let { t -> if (b.natural(t, 13.5f, true) <= b.contentPx) t else ir.konkur.planner.art.WidgetText.stateShort(st) }, 13.5f, true, click = openIntent(b.ctx, "home"))
            fillRest(b, s, parts, debt, 0f)
            b.space(); return
        }
        // v14: one launcher row → no header; the session line alone, fitted to the width (it ran past the bottom under a header)
        if (!b.oneRow) b.head(if (n.running) "در حال مطالعه" else "جلسه‌ی بعدی", if (l.on("left")) n.left else "", R.drawable.w4_ic_play)
        // v14 (d) wording: clock first, then the subject — «بعدی: ۱۷:۰۶ تا ۱۷:۴۰، عربی ۱۲ — درس ۳»
        // v15.2: the clock range is its own segment — the title gets shorter first, the range never disappears
        fun oneLine(sp: Float) = ir.konkur.planner.art.WidgetText.sessionLine(n.range, RowTitle.short(n.title), if (n.running) "الان:" else "بعدی:") { b.natural(it, sp, true) <= b.contentPx }
        if (b.rows == 0) { b.line(oneLine(13f), 13f, true, n.color, click = openIntent(b.ctx, "focus/${n.id}")); return }
        // v9 (V9WidgetShots 4×1 / 2×1 at 88dp): title + range + buttons ran 34dp past the bottom → one line, no buttons
        if (b.lineCap < 2 || b.oneRow) { b.line(oneLine(15f), 15f, true, n.color, click = openIntent(b.ctx, "focus/${n.id}")); return }
        b.line(n.title, 17f, true, n.color)
        if (l.on("range")) b.line(ir.konkur.planner.art.WidgetText.rangeLine(n.range, if (n.running) "الان:" else null, n.dur.ifBlank { null }) { b.natural(it, 12.5f, false) <= b.contentPx }, 12.5f, color = l.fg2)
        // v13: details are OPTIONAL (dropped before the start buttons when the widget is short)
        if (l.on("detail") && b.rows >= 2 && n.detail.isNotBlank()) b.line(n.detail, 12.5f, role = ir.konkur.planner.art.WidgetLayoutFitter.Role.OPTIONAL)
        if (l.on("detail") && b.rows >= 2 && n.facts.isNotBlank()) b.line(n.facts, 12f, color = l.fg2, role = ir.konkur.planner.art.WidgetLayoutFitter.Role.OPTIONAL)
        if (l.on("progress") && n.running && b.rows >= 1)
            b.prog("گذشته ${Fa.durationShort(n.elapsedMin)}", "مانده ${Fa.durationShort((n.totalMin - n.elapsedMin).coerceAtLeast(0))}",
                if (n.totalMin > 0) n.elapsedMin.toFloat() / n.totalMin else 0f, n.color)
        val buttons = l.on("button") && b.rows >= 1 && b.lineCap >= 3
        // the fill rows go between the session and its buttons; the buttons keep their room
        fillRest(b, s, parts, debt, if (buttons) b.dp(44f) else 0f)
        b.space()
        if (buttons) {
            val box = b.hbox(wrap = true)
            if (n.running) {
                b.btn(box, "خواندم", l.done, actionIntent(b.ctx, "done", n.id))
                // v14 render check: two buttons did not fit a 2-cell width → «ناقص» from 3 cells up (the app has it too)
                if (b.cols >= 2) b.btn(box, "ناقص", l.partial, actionIntent(b.ctx, "partial_quick", n.id))
                if (b.cols >= 2) b.btn(box, "۱۵+ دقیقه", l.accent2, actionIntent(b.ctx, "ext15", n.id))
            } else {
                b.btn(box, "شروع", l.accent, actionIntent(b.ctx, "start", n.id))
                if (b.cols >= 2) b.btn(box, "۵ دقیقه بعد", Col.mix(l.bg, l.fg, 0.18f), actionIntent(b.ctx, "snooze", n.id))
            }
            if (l.on("pause") && b.cols >= 3) b.btn(box, if (s.pausedLeft > 0) "ادامه" else "توقف ۱۵", Col.mix(l.bg, l.fg, 0.25f),
                actionIntent(b.ctx, if (s.pausedLeft > 0) "resume" else "pause15", n.id))
            b.boxAdd(box)
        }
    }

    /**
     * v14 the [ir.konkur.planner.art.WidgetFill] parts after the session: progress, debt, tomorrow's sessions, a tip. A row is
     * added only when it fits WHOLE in the room left minus [reserve] (nothing clipped). Returns whether anything was added.
     */
    private fun fillRest(b: B, s: W4Snap, parts: List<ir.konkur.planner.art.WidgetFill.Part>, debt: Int, reserve: Float): Boolean {
        val l = b.l
        val lineH = b.lineBmp(12f) + b.dp(4f)
        val rowH = b.rowPx()
        var added = false
        var tomorrowLeft = s.tomorrowRows
        for (p in parts) {
            val room = b.remaining() - reserve
            when (p) {
                ir.konkur.planner.art.WidgetFill.Part.PROGRESS -> if (room >= lineH && s.rows.isNotEmpty()) {
                    val done = s.rows.count { it.state == 1 }
                    // v15.2: sessions only — no minutes totals (stats noise)
                    val t = ir.konkur.planner.art.WidgetFill.progressFit(Fa.digits(done), Fa.digits(s.rows.size), null) { b.natural(it, 12f, false) <= b.contentPx }
                    b.line(t, 12f, color = l.fg2); added = true }
                // v15.2: no «بدهی» line on a widget (debt is always 0 here; the part is kept so WidgetFill stays one rule)
                ir.konkur.planner.art.WidgetFill.Part.DEBT -> {}
                ir.konkur.planner.art.WidgetFill.Part.TOMORROW_HEAD -> if (room >= lineH + rowH && tomorrowLeft.isNotEmpty()) {
                    b.line(if (s.tomorrowDate.isNotBlank()) "فردا، ${s.tomorrowDate}" else "فردا", 11.5f, true, color = l.fg2); added = true }
                ir.konkur.planner.art.WidgetFill.Part.TOMORROW -> if (room >= rowH && tomorrowLeft.isNotEmpty()) {
                    val r = tomorrowLeft.first(); tomorrowLeft = tomorrowLeft.drop(1)
                    b.row(r.color, RowTitle.short(r.title), if (l.on("time")) r.range else "", l.fg2, openIntent(b.ctx, "plan")); added = true }
                ir.konkur.planner.art.WidgetFill.Part.TIP -> if (room >= lineH * 2 && s.tip.isNotBlank()) {
                    b.paraFit(s.tip, null, 12f, room, l.fg2); added = true
                    return added }
                else -> {}
            }
        }
        return added
    }

    private fun clock(b: B, s: W4Snap) {
        val l = b.l
        if (b.rows == 0) { b.textClock(l.fg); return }
        // v9: at one row the date joins the header (the date line left the clock 5dp tall)
        b.head(if (b.rows == 1 && l.on("date")) "${s.weekday} ${s.dateShort}" else s.weekday, if (l.on("countdown")) "${Fa.digits(s.konkurDays)} روز تا کنکور" else "", R.drawable.w4_ic_clock, true)
        b.textClock(l.fg)
        if (l.on("date") && b.rows >= 2) b.line(s.dateLong, 12.5f, color = l.fg2)
        if (l.on("phase") && b.rows >= 2 && s.phase.isNotBlank()) b.line(s.phase, 12f, color = l.fg2)
    }

    private fun todayRing(b: B, s: W4Snap) {
        val l = b.l
        val mins = if (l.on("minutes")) "${Fa.durationShort(s.doneMin)} از ${Fa.durationShort(s.plannedMin)}" else ""
        // v9: at one row the label moves into the header so the ring keeps a readable size
        if (b.oneRow) { b.big(RingFit.pct(s.todayFrac.toDouble()), if (mins.isNotBlank()) "امروز، $mins" else "از برنامه‌ی امروز", l.accent, short = if (mins.isNotBlank()) mins else "امروز"); return }
        if (b.rows >= 1) b.head("امروز", if (b.rows == 1) mins else "", R.drawable.w4_ic_target)
        val box = b.hbox()
        b.ring(box, s.todayFrac, ir.konkur.planner.ui.components.Pct.of(s.todayFrac.toDouble()), if (b.rows == 1) "" else mins, l.accent)
        b.boxAdd(box)
    }

    private fun week(b: B, s: W4Snap) {
        val l = b.l
        b.head("هفته‌ی اخیر", if (l.on("total")) s.weekTotal else "", R.drawable.w4_ic_chart)
        val box = b.hbox(ltr = false)
        val max = (s.week.maxOfOrNull { maxOf(it.planned, it.done) } ?: 1).coerceAtLeast(1)
        s.week.forEach { d ->
            b.col(box, d.done.toFloat() / max, if (l.on("labels")) d.label else "", if (d.today) l.accent else l.accent2, l.fg2)
        }
        b.boxAdd(box)
    }

    /** log + «هنوز تموم نکردم» + start/stop + pause, responsive */
    private fun quick(b: B, s: W4Snap) {
        val l = b.l
        val q = s.quick
        if (s.pausedLeft > 0) {
            if (b.rows >= 1) b.head("برنامه متوقف است", "${Fa.durationShort(s.pausedLeft)} مانده", R.drawable.w4_ic_clock)
            val box = b.hbox(); b.btn(box, "ادامه‌ی برنامه", l.done, actionIntent(b.ctx, "resume", 0)); b.boxAdd(box); return
        }
        if (b.rows >= 1) b.head(q?.title ?: "ثبت سریع", q?.range ?: "", R.drawable.w4_ic_check)
        if (q == null) { b.line("جلسه‌ای برای ثبت نیست", 12.5f, color = l.fg2); return }
        if (b.rows >= 2 && l.on("progress") && q.running)
            b.prog("گذشته ${Fa.durationShort(q.elapsedMin)}", "مانده ${Fa.durationShort((q.totalMin - q.elapsedMin).coerceAtLeast(0))}",
                if (q.totalMin > 0) q.elapsedMin.toFloat() / q.totalMin else 0f, q.color)
        val box = b.hbox()
        if (b.cols >= 2) b.btn(box, if (q.started) "توقف" else "شروع", if (q.started) Col.mix(l.bg, l.fg, 0.3f) else l.accent,
            actionIntent(b.ctx, if (q.started) "stop" else "start", q.id))
        // v15.2: «نخواندم» only when all three labels stay readable in their share of the row
        val three = b.cols >= 1 && ir.konkur.planner.art.WidgetText.buttonSet(listOf(listOf("خواندم", "ناقص", "نخواندم"), listOf("خواندم", "ناقص"))) { t, n -> b.btnFits(t, n + (if (b.cols >= 2) 1 else 0)) }.size == 3
        b.btn(box, "خواندم", l.done, actionIntent(b.ctx, "done", q.id))
        b.btn(box, "ناقص", l.partial, actionIntent(b.ctx, "partial_quick", q.id))
        if (three) b.btn(box, "نخواندم", l.missed, actionIntent(b.ctx, "missed", q.id))
        b.boxAdd(box)
        if (b.rows >= 1 && l.on("extend")) {
            b.gap()
            val e = b.hbox()
            // v13: the long label only where its button is wide enough to read it (at 4 cells it was drawn ~7sp); «۱۵+» is the same action
            if (b.cols >= 3) b.btn(e, "هنوز تموم نکردم", Col.mix(l.bg, l.accent2, 0.35f), actionIntent(b.ctx, "ext15", q.id))
            b.btn(e, "۱۰+", l.accent2, actionIntent(b.ctx, "ext10", q.id))
            b.btn(e, "۱۵+", l.accent2, actionIntent(b.ctx, "ext15", q.id))
            b.btn(e, "۳۰+", l.accent2, actionIntent(b.ctx, "ext30", q.id))
            b.boxAdd(e)
        }
        if (b.rows >= 2 && l.on("pause")) {
            b.gap()
            val p = b.hbox()
            b.btn(p, "توقف ۱۵", Col.mix(l.bg, l.fg, 0.2f), actionIntent(b.ctx, "pause15", q.id))
            b.btn(p, "۳۰ دقیقه", Col.mix(l.bg, l.fg, 0.2f), actionIntent(b.ctx, "pause30", q.id))
            b.btn(p, "۱ ساعت", Col.mix(l.bg, l.fg, 0.2f), actionIntent(b.ctx, "pause60", q.id))
            if (b.cols >= 2) b.btn(p, "۲ ساعت", Col.mix(l.bg, l.fg, 0.2f), actionIntent(b.ctx, "pause120", q.id))
            if (b.cols >= 3) b.btn(p, "دلخواه", Col.mix(l.bg, l.fg, 0.2f), openIntent(b.ctx, "pause"))
            b.boxAdd(p)
        }
    }

    /** block + day progress by the clock */
    private fun dayProg(b: B, s: W4Snap) {
        val l = b.l
        val n = s.next
        b.head(if (s.pausedLeft > 0) "برنامه متوقف است" else "ساعت امروز", if (s.dayTotal > 0) ir.konkur.planner.ui.components.Pct.of(s.dayElapsed.toDouble() / s.dayTotal) else "", R.drawable.w4_ic_clock)
        if (n != null && l.on("block")) {
            val tot = n.totalMin.coerceAtLeast(1)
            b.prog(n.title, if (n.running) "مانده ${Fa.durationShort((n.totalMin - n.elapsedMin).coerceAtLeast(0))}" else n.left,
                if (n.running) n.elapsedMin.toFloat() / tot else 0f, n.color)
        }
        if (l.on("day") && s.dayTotal > 0)
            b.prog("روز: گذشته ${Fa.durationShort(s.dayElapsed)}", "مانده ${Fa.durationShort((s.dayTotal - s.dayElapsed).coerceAtLeast(0))}",
                s.dayElapsed.toFloat() / s.dayTotal, l.accent)
        // v9 (V9WidgetShots 2×2 / 4×2): three bars + buttons ran 19–23px past the bottom at 154–188dp → third bar from 200dp
        if ((b.rows >= 3 || b.hDp >= 200f) && s.plannedMin > 0)
            b.prog("مطالعه‌ی ثبت‌شده ${Fa.durationShort(s.doneMin)}", "از ${Fa.durationShort(s.plannedMin)}", s.todayFrac, l.done)
        b.space()
        // v9: two bars + buttons were 3–4dp too tall at 154dp (2×2 / 4×2 narrow) → buttons from 165dp
        if (l.on("button") && b.rows >= 2 && b.hDp >= 165f && n != null) {
            val box = b.hbox(wrap = true)
            if (n.running) { b.btn(box, "خواندم", l.done, actionIntent(b.ctx, "done", n.id)); b.btn(box, "۱۵+", l.accent2, actionIntent(b.ctx, "ext15", n.id)) }
            else b.btn(box, "شروع", l.accent, actionIntent(b.ctx, "start", n.id))
            b.btn(box, if (s.pausedLeft > 0) "ادامه" else "توقف ۳۰", Col.mix(l.bg, l.fg, 0.22f), actionIntent(b.ctx, if (s.pausedLeft > 0) "resume" else "pause30", n.id))
            b.boxAdd(box)
        }
    }

    private fun listWidget(b: B, title: String, items: List<String>, icon: Int, empty: String) {
        b.head(title, if (b.l.on("count")) Fa.digits(items.size) else "", icon)
        if (items.isEmpty()) { b.empty(empty); return }
        b.moreLabel = "مورد دیگر"
        items.forEach { b.row(b.l.accent2, it, "") }
    }

    private fun tests(b: B, s: W4Snap) {
        val l = b.l
        if (b.oneRow) { b.big("${Fa.digits(s.testsDone)} از ${Fa.digits(s.testsPlanned)}", "تست امروز، درست ${Fa.digits(s.correct)}، غلط ${Fa.digits(s.wrong)}", l.accent, short = "درست ${Fa.digits(s.correct)}"); return }
        b.head("تست‌های امروز", "${Fa.digits(s.testsDone)} از ${Fa.digits(s.testsPlanned)}", R.drawable.w4_ic_target)
        val box = b.hbox()
        if (b.cols == 0) { b.stat(box, Fa.digits(s.testsPlanned), "تست") }
        else {
            b.stat(box, Fa.digits(s.correct), "درست", l.done)
            b.stat(box, Fa.digits(s.wrong), "غلط", l.missed)
            if (l.on("breakdown")) b.stat(box, Fa.digits(s.blank), "نزده", l.fg2)
        }
        b.boxAdd(box)
    }

    private fun streak(b: B, s: W4Snap) {
        val l = b.l
        if (b.rows >= 1 && !b.oneRow) b.head("زنجیره", "", R.drawable.w4_ic_flame)
        // v13: «بهترین …» only when the caption fits whole (it was «روز پشت سر هم · …» at 2×2)
        val full = "روز پشت سر هم، بهترین ${Fa.digits(s.best)}"
        b.big(Fa.digits(s.streak), if (l.on("best") && (b.oneRow || b.natural(full, 12f, false) <= b.contentPx - W4Text.dpPx(b.ctx, 4f))) full else "روز پشت سر هم", l.accent)
    }

    private fun month(b: B, s: W4Snap) {
        val l = b.l
        if (b.oneRow) {
            // one row: the current week of the month only, with the month as one bold line
            b.line(s.monthTitle, 13f, true)
            val cells = ArrayList<W4Snap.Cell?>(); repeat(s.monthOffset) { cells += null }; cells += s.cells
            while (cells.size % 7 != 0) cells += null
            val week = cells.chunked(7).firstOrNull { w -> w.any { it?.today == true } } ?: cells.chunked(7).first()
            val hb = b.hbox()
            week.forEach { c ->
                if (c == null) b.cell(hb, "", l.bg, 0)
                else {
                    val heat = if (l.on("heat") && c.ratio >= 0) Col.mix(l.missed, l.done, c.ratio.coerceIn(0f, 1f)) else l.fg2
                    b.cell(hb, c.n, if (c.today) l.accent else heat, if (c.today) 255 else if (c.ratio >= 0 && l.on("heat")) 110 else 22,
                        if (c.today) 0xFFFFFFFF.toInt() else if (c.holiday) l.missed else l.fg)
                }
            }
            b.boxAdd(hb); return
        }
        b.head(s.monthTitle, "", R.drawable.w4_ic_cal)
        if (l.on("weekdays") && b.rows >= 2) {
            val hb = b.hbox(wrap = true)
            ir.konkur.planner.data.WeekStart.order().forEach { b.cell(hb, Fa.weekdayShort(it).take(1), l.bg, 0, l.fg2) }   // the host's «شروع هفته»
            b.boxAdd(hb)
        }
        val cells = ArrayList<W4Snap.Cell?>()
        repeat(s.monthOffset) { cells += null }
        cells += s.cells
        while (cells.size % 7 != 0) cells += null
        cells.chunked(7).forEach { week ->
            val hb = b.hbox()
            week.forEach { c ->
                if (c == null) b.cell(hb, "", l.bg, 0)
                else {
                    val heat = if (l.on("heat") && c.ratio >= 0) Col.mix(l.missed, l.done, c.ratio.coerceIn(0f, 1f)) else l.fg2
                    val bg = if (c.today) l.accent else heat
                    val alpha = if (c.today) 255 else if (c.ratio >= 0 && l.on("heat")) 110 else 22
                    b.cell(hb, c.n, bg, alpha, if (c.today) 0xFFFFFFFF.toInt() else if (c.holiday) l.missed else l.fg)
                }
            }
            b.boxAdd(hb)
        }
    }

    private fun quote(b: B, s: W4Snap) {
        val l = b.l
        // v14: each verse widget shows ITS entry (set by its own «بعدی»), else the shared one of the snapshot
        val q = runCatching { Quotes.current(b.ctx, "w${b.id}")?.let { W4Snap.Q(it.display, it.ar.orEmpty(), Quotes.sourceLine(it), it.typeFa) } }.getOrNull() ?: s.quote
        val next = quoteNextIntent(b.ctx, b.kind, b.id)
        // v13.1 (the user: the 1×2 preview showed only the «آیه» header): in a tiny cell (one column or one short row) the header
        // gives its room to the text — a SHORT entry in small type, tap → the full text; never a body-less widget
        val tiny = b.cols == 0 || b.oneRow
        if (!tiny) b.head(if (l.on("type")) q?.type ?: "جمله‌ی امید" else "جمله‌ی امید", "", R.drawable.w4_ic_quote)
        if (q == null) { b.empty("جمله‌ای پیدا نشد"); return }
        if (tiny) {
            val sq = QuoteFit.shortest(b.ctx, q)
            // v14: no header (so no top button) in a tiny cell → a tap on the text is «بعدی» for this widget
            b.paraFit(sq, null, 11.5f, b.remaining().coerceAtLeast(b.lineBmp(11.5f) * 2f), click = next, family = l.transFont)
            return
        }
        // v12: the verse (آیه) in its own font and size («verseArabicFont» / «verseSize»); the translation keeps the
        // widget font. Diacritics are shaped by StaticLayout (the bitmap path), so اعراب render correctly.
        // v13 (the user: the verse was cut mid-verse, no sign): measure the whole verse + translation in their fonts; order:
        // 1 more lines up to the widget height · 2 shrink to 85 % · 3 another verse / quote that fits whole · 4 the verse alone
        // (translation hidden, tap → the full text) · only then a word-boundary cut WITH «…»
        val a = ir.konkur.planner.data.FocusState.app(b.ctx)
        // v13.1: the widget's own «فونت آیه» (per widget, incl. imported fonts «file:…»), else the app-wide verse font
        val verseFam = l.verseFont ?: ir.konkur.planner.notify.FontPick.verse(a)
        val verseSp = 16f * ir.konkur.planner.notify.FontPick.verseScale(a)
        val transSp = if (b.rows >= 2) 15f else 13.5f
        val room = b.remaining() - (if (l.on("source") && q.source.isNotBlank()) b.lineBmp(11f) + b.dp(2f) else 0f)
        val marks = QuoteFit.marks(a, l)
        val pick = QuoteFit.choose(b, q, room, verseFam, verseSp, transSp, l.arabic && l.on("arabic") && b.rows >= 2)
        val full = openIntent(b.ctx, "quotes")
        // v13.1 auto-fit: the chosen common scale (up to 1.9×) and the block centred vertically
        b.space()
        if (pick.showAr) b.paraFit(pick.q.ar, null, verseSp * pick.k, pick.arRoom, color = l.arColor ?: l.fg, click = if (pick.showTrans) next else full, family = verseFam, verse = true, marks = marks)
        if (pick.showTrans) b.paraFit(pick.q.text, null, transSp * pick.k, b.remaining() - (if (l.on("source") && pick.q.source.isNotBlank()) b.lineBmp(11f) + b.dp(2f) else 0f), click = next, family = l.transFont)
        if (l.on("source") && pick.q.source.isNotBlank() && b.rows >= 1) b.line(pick.q.source, 11f * pick.k.coerceIn(1f, 1.3f), color = l.fg2, role = ir.konkur.planner.art.WidgetLayoutFitter.Role.OPTIONAL)
        b.space()
    }

    private fun timer(b: B, s: W4Snap) {
        val l = b.l
        val n = s.next
        if (n == null) { b.head("زمان‌سنج", "", R.drawable.w4_ic_clock); b.empty("جلسه‌ای در جریان نیست"); return }
        b.head("زمان‌سنج", n.range, R.drawable.w4_ic_clock)
        if (b.rows >= 2) b.line(n.title, 13f, true, n.color)
        val nowWall = System.currentTimeMillis()
        val target = if (n.running) n.endMs else n.startMs
        b.timer(SystemClock.elapsedRealtime() + (target - nowWall), true, if (n.running) l.running else l.accent)
        if (b.rows >= 2) b.line(if (n.running) "تا پایان جلسه" else "تا شروع جلسه", 12f, color = l.fg2)
        if (b.rows >= 2 && !n.started) { val box = b.hbox(wrap = true); b.btn(box, "شروع", l.accent, actionIntent(b.ctx, "start", n.id)); b.boxAdd(box) }
    }

    private fun subjects(b: B, s: W4Snap) {
        if (b.oneRow) {
            val box = b.hbox()
            s.subjects.take(when (b.cols) { 0 -> 2; 1 -> 2; 2 -> 3; else -> 4 }).forEach { sp -> b.stat(box, RingFit.pct(sp.frac.toDouble()), sp.short, sp.color) }
            b.boxAdd(box); return
        }
        b.head("پیشرفت درس‌ها", RingFit.pct(s.overall), R.drawable.w4_ic_target)
        val n = when (b.cols) { 0 -> 2; 1 -> 3; 2 -> 4; else -> 6 }
        val per = if (b.rows >= 3) 2 else 1
        s.subjects.take(n * per).chunked(n).forEach { ch ->
            val box = b.hbox()
            ch.forEach { sp -> b.ring(box, sp.frac, RingFit.pct(sp.frac.toDouble()), sp.short, sp.color, openIntent(b.ctx, "progress/${sp.id}"), n) }
            b.boxAdd(box)
        }
    }

    private fun overall(b: B, s: W4Snap) {
        if (b.oneRow) { b.big(RingFit.pct(s.overall), "از کل کتاب‌ها خوانده‌شده", b.l.accent, short = "خوانده‌شده"); return }
        if (b.rows >= 1) b.head("پیشرفت", "", R.drawable.w4_ic_book)
        val box = b.hbox()
        b.ring(box, s.overall.toFloat(), RingFit.pct(s.overall), if (b.l.on("label") && b.rows != 1) "خوانده‌شده" else "", b.l.accent)
        b.boxAdd(box)
    }

    private fun countdown(b: B, title: String, what: String, days: Long, date: String, icon: Int) {
        if (b.rows >= 1 && !b.oneRow) b.head(title, "", icon)
        if (date.isBlank() && days <= 0) { b.big("؟", "تاریخ $what را در برنامه وارد کن", b.l.accent); return }
        // v13 (the user: «روز · ۳۰ مرداد» read in the wrong order): «روز تا ۳۰ مرداد», the date as one isolated run
        b.big(Fa.digits(days.coerceAtLeast(0)), ir.konkur.planner.art.CountdownCaption.of(what, date, b.rows >= 1 && !b.oneRow) { b.natural(it, 12f, false) <= b.contentPx - W4Text.dpPx(b.ctx, 4f) }, b.l.accent)
    }

    private fun feedback(b: B, s: W4Snap) {
        val l = b.l
        if (b.rows >= 1) b.head("پیام امروز", "", R.drawable.w4_ic_bulb)
        val msg = s.feedback.ifBlank { "هر روز یک قدم؛ امروز هم یک قدم." }
        b.paraFit(msg, ir.konkur.planner.data.FeedbackTone.short(msg), if (b.rows >= 1) 14f else 13f, b.remaining(), l.fg)
    }

    private fun tomorrow(b: B, s: W4Snap) {
        b.head("فردا", s.tomorrowDate, R.drawable.w4_ic_cal)
        if (s.tomorrowLines.isEmpty()) { b.empty("فردا برنامه‌ای ثبت نشده"); return }
        b.moreLabel = "مورد دیگر"; b.moreClick = openIntent(b.ctx, "plan")
        s.tomorrowLines.forEachIndexed { i, t -> b.line(t, if (i == 0) 14f else 12.5f, i == 0, if (i == 0) b.l.fg else b.l.fg2,
            role = if (i == 0) ir.konkur.planner.art.WidgetLayoutFitter.Role.PRIMARY else ir.konkur.planner.art.WidgetLayoutFitter.Role.LIST_ROW) }
    }

    private fun heat(b: B, s: W4Snap) {
        val l = b.l
        if (b.oneRow) { b.big(Fa.digits(s.heat.count { it >= 0.6f }), "روز خوب، نقشه‌ی تلاش", l.accent, short = "روز خوب"); return }
        b.head("نقشه‌ی تلاش", "${Fa.digits(s.heat.count { it >= 0.6f })} روز خوب", R.drawable.w4_ic_flame)
        val weeks = when (b.cols) { 0 -> 4; 1 -> 6; 2 -> 9; else -> 12 }.coerceAtMost(s.heat.size / 7)
        val data = s.heat.takeLast(weeks * 7)
        // rows = weekdays (شنبه..جمعه), columns = weeks (newest at the left in RTL)
        val rowsShown = if (b.rows <= 1) 7 else 7
        for (r in 0 until rowsShown) {
            val hb = b.hbox()
            for (c in 0 until weeks) {
                val v = data.getOrNull(c * 7 + r) ?: -1f
                b.cell(hb, "", if (v < 0) l.fg2 else l.accent, if (v < 0) 25 else (60 + 195 * v.coerceIn(0f, 1f)).toInt())
            }
            b.boxAdd(hb)
        }
    }

    private fun report(b: B, s: W4Snap) {
        val l = b.l
        b.head("گزارش امروز", ir.konkur.planner.ui.components.Pct.of(s.todayFrac.toDouble()), R.drawable.w4_ic_chart)
        val box = b.hbox()
        b.stat(box, Fa.durationShort(s.doneMin), "مطالعه", l.accent)
        if (b.cols >= 1) b.stat(box, Fa.digits(s.testsDone), "تست", l.accent2)
        if (b.cols >= 2) b.stat(box, if (s.testsDone > 0) ir.konkur.planner.ui.components.Pct.of(s.correct.toDouble() / s.testsDone.coerceAtLeast(1)) else "—", "درست", l.done)
        if (b.cols >= 3) b.stat(box, Fa.digits(s.pagesDone), "صفحه", l.fg)
        b.boxAdd(box)
        if (b.rows >= 2 && s.feedback.isNotBlank()) b.line(s.feedback, 12f, color = l.fg2)
    }

    private fun sarbaz(b: B, s: W4Snap) {
        val l = b.l
        val z = s.sarbaz
        b.head(z?.typeFa ?: "روز سرباز معلم", z?.hours ?: "", R.drawable.w4_ic_school)
        if (z == null) { b.empty("حالت سرباز معلم خاموش است"); return }
        b.moreLabel = "مورد دیگر"
        z.items.forEach { b.row(it.color, it.label, it.time) }
    }

    private val SARBAZ_QUICK_LABELS = listOf(listOf("مدرسه سنگین بود", "خسته‌ام", "دیر شروع کردم"), listOf("مدرسه سنگین", "خسته‌ام", "دیر شروع"),
        listOf("مدرسه", "خسته", "دیر"), listOf("مدرسه", "خسته"))
    private fun sarbazQuick(b: B, s: W4Snap) {
        val l = b.l
        if (b.rows >= 1) b.head(s.sarbaz?.typeFa ?: "امروز", "", R.drawable.w4_ic_school)
        val box = b.hbox()
        // v9: at 2 cells wide the long labels were scaled to unreadable → short labels (same actions)
        // v15.2: the labels are chosen by what really fits (long → medium → short → two buttons in a narrow cell)
        val set = ir.konkur.planner.art.WidgetText.buttonSet(SARBAZ_QUICK_LABELS) { t, n -> b.btnFits(t, n) }
        b.btn(box, set[0], l.partial, actionIntent(b.ctx, "sarbaz_heavy", 0))
        b.btn(box, set[1], l.accent2, actionIntent(b.ctx, "sarbaz_tired", 0))
        if (set.size > 2) b.btn(box, set[2], l.accent, actionIntent(b.ctx, "sarbaz_late", 0))
        b.boxAdd(box)
    }

    private fun tip(b: B, s: W4Snap) {
        val tiny = b.cols == 0 || b.oneRow   // v13.1: the text gets the room of the header in a tiny cell
        if (!tiny) b.head("نکته‌ی روز", s.tipCategory, R.drawable.w4_ic_bulb)
        if (s.tip.isBlank()) { b.empty("نکته‌ها به‌زودی"); return }
        b.paraFit(s.tip, null, if (tiny) 11.5f else if (b.rows >= 2) 14f else 13f, b.remaining(),
            click = actionIntent(b.ctx, "tip_next", 0), family = b.l.transFont)
    }

    private fun bars(b: B, s: W4Snap) {
        b.head("خوانده و مانده", ir.konkur.planner.ui.components.Pct.of(s.overall), R.drawable.w4_ic_chart)
        val cap = (b.lineCap * 19 / 30).coerceAtLeast(1)
        s.subjects.forEach { sp -> b.bar(sp.name, "${ir.konkur.planner.ui.components.Pct.of(sp.frac.toDouble())}، مانده ${ir.konkur.planner.ui.components.Pct.of(1.0 - sp.frac)}", sp.frac, sp.color,
            ir.konkur.planner.art.WidgetLayoutFitter.Role.LIST_ROW) }
        b.moreLabel = "درس دیگر"
    }

    private fun timeline(b: B, s: W4Snap) {
        if (b.rows >= 1) b.head("خط زمانی امروز", s.dateShort, R.drawable.w4_ic_clock)
        // v13: the current / next session in words above the strip (the strip alone was «coloured bars, no labels»)
        // v15.2: the range is kept whole (the title was cut off with the range at the end: «بعدی: عربی …»)
        s.next?.let { n -> b.line(ir.konkur.planner.art.WidgetText.sessionLine(n.range, RowTitle.short(n.title), if (n.running) "الان:" else "بعدی:") { b.natural(it, 12.5f, true) <= b.contentPx }, 12.5f, true, n.color) }
        val d = b.ctx.resources.displayMetrics.density
        val wPx = ((b.wDp - b.pad() * 2) * d).toInt().coerceIn(60, 1400)
        // v13 (the user: «فقط میله‌های رنگی، بدون نوشته و ساعت»): subject names in the bars that are wide enough, hours under the track
        val hPx = minOf((((if (b.rows >= 1) 46f else 40f)) * d * b.ts), b.remaining()).toInt().coerceAtLeast((20 * d).toInt())
        val tf = runCatching { W4Text.typeface(b.ctx, b.l.family, b.l.weight, false) }.getOrNull()
        val img = Timeline.draw(s, b.l, wPx, hPx, d, tf, labels = true)
        b.image(img, s.rows.joinToString("، ") { "${it.title} ${it.range}" })
    }

    private fun next3(b: B, s: W4Snap) {
        val l = b.l
        b.head("جلسه‌های بعد", s.dateShort, R.drawable.w4_ic_play)
        val up = s.rows.filter { it.state == 0 || it.state == 4 }
        if (up.isEmpty()) { b.empty(doneText(s)); return }
        // (v15.2: the time column of each row is never cut — see [B.row])
        // v13: three rows when they fit whole, else two and «+۱»
        b.moreLabel = "جلسه‌ی دیگر"; b.moreClick = openIntent(b.ctx, "plan")
        up.take(3).forEach { r -> b.row(stateColor(l, r.state, r.color), r.title, r.range, click = openIntent(b.ctx, "focus/${r.id}")) }
    }

    private fun date(b: B, s: W4Snap) {
        val l = b.l
        if (b.rows == 0) { b.line("${s.weekday} · ${s.dateLong}", 14f, true); return }
        b.head(s.weekday, s.holiday, R.drawable.w4_ic_cal)
        b.big(s.dayNumber, s.monthTitle)
    }

    private fun pass(b: B, s: W4Snap) {
        val l = b.l
        if (b.oneRow) { b.big("دور ${Fa.digits(s.currentPass)}", "از ${Fa.digits(s.totalPasses)} دور، کل خوانده ${RingFit.pct(s.overall)}", l.accent, short = "کل ${RingFit.pct(s.overall)}"); return }
        b.head("دور مطالعه", s.phase, R.drawable.w4_ic_target)
        val box = b.hbox()
        b.ring(box, s.passFrac, "دور ${Fa.digits(s.currentPass)}", "از ${Fa.digits(s.totalPasses)} دور", l.accent)
        if (b.cols >= 2) b.stat(box, ir.konkur.planner.ui.components.Pct.of(s.overall), "کل خوانده", l.fg)
        b.boxAdd(box)
    }

    private fun book(b: B, s: W4Snap) {
        val l = b.l
        val k = s.book
        b.head("کتاب در دست", k?.subject ?: "", R.drawable.w4_ic_book)
        if (k == null) { b.empty("امروز کتاب درسی در برنامه نیست"); return }
        b.line(k.title, 15f, true, k.color)
        b.bar(k.lesson, ir.konkur.planner.ui.components.Pct.of(k.frac.toDouble()), k.frac, k.color)
        b.line("${Fa.digits(k.pagesLeft)} صفحه مانده از این کتاب", 12f, color = l.fg2, role = ir.konkur.planner.art.WidgetLayoutFitter.Role.OPTIONAL)
    }
}

/** Bitmap only for the timeline strip, drawn at the exact pixel size of its layout. */
object Timeline {
    /**
     * v13: with [labels] the strip carries the subject name inside every bar wide enough for it and the hours under the
     * track (first, last and the whole hours that have room), drawn with the widget font [tf] (RTL: earlier = right).
     */
    fun draw(s: W4Snap, l: WLook, w: Int, h: Int, d: Float, tf: android.graphics.Typeface? = null, labels: Boolean = false): Bitmap {
        val bmp = Bitmap.createBitmap(w.coerceAtLeast(10), h.coerceAtLeast(10), Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val from = (s.rows.minOfOrNull { it.start } ?: 8 * 60).coerceAtMost(s.nowMin)
        val to = (s.rows.maxOfOrNull { it.end } ?: 22 * 60).coerceAtLeast(from + 60)
        val span = (to - from).toFloat()
        val inset = if (labels) 14f * d else 0f
        val ww = w - 2 * inset
        fun x(m: Int) = inset + ww - (m - from) / span * ww
        val trackH = if (labels) h * 0.45f else h * 0.42f
        val top = if (labels) 0f else (h - trackH) / 2
        p.color = Col.a(l.fg2, 0.25f)
        c.drawRoundRect(RectF(inset, top, w - inset, top + trackH), trackH / 2, trackH / 2, p)
        val tp = android.text.TextPaint(Paint.ANTI_ALIAS_FLAG).apply { if (tf != null) typeface = tf; textLocale = ir.konkur.planner.art.Fonts.FA }
        for (r in s.rows) {
            val fill = when (r.state) { 1 -> l.done; 2 -> l.partial; 3 -> l.missed; 4 -> l.running; else -> r.color }
            p.color = fill
            val x1 = x(r.end); val x2 = x(r.start)
            c.drawRoundRect(RectF(x1 + 1.5f * d, top, x2 - 1.5f * d, top + trackH), 4 * d, 4 * d, p)
            if (labels) {
                val name = RowTitle.short(r.title).substringBefore('·').substringBefore('،').trim()
                tp.textSize = trackH * 0.52f; tp.color = Col.onFill(Col.fillForWhite(fill))
                val room = (x2 - x1) - 6f * d
                if (name.isNotBlank() && tp.measureText(name) <= room) {
                    p.color = Col.fillForWhite(fill); c.drawRoundRect(RectF(x1 + 1.5f * d, top, x2 - 1.5f * d, top + trackH), 4 * d, 4 * d, p)
                    c.drawText(name, (x1 + x2) / 2 - tp.measureText(name) / 2, top + trackH / 2 - (tp.ascent() + tp.descent()) / 2, tp)
                }
            }
        }
        if (s.nowMin in from..to) {
            p.color = l.fg; val nx = x(s.nowMin)
            c.drawRoundRect(RectF(nx - 1.2f * d, 0f, nx + 1.2f * d, top + trackH + (if (labels) 2 * d else (h - top - trackH))), d, d, p)
        }
        if (labels) {
            tp.textSize = (h - trackH) * 0.72f; tp.color = l.fg2
            val baseY = h - tp.descent() - 1f
            val taken = ArrayList<ClosedFloatingPointRange<Float>>()
            fun put(m: Int) {
                val t = ir.konkur.engine.Fa.digits("%02d:%02d".format(m / 60, m % 60))
                val tw = tp.measureText(t); val cx = x(m).coerceIn(tw / 2, w - tw / 2)
                val r = (cx - tw / 2 - 4 * d)..(cx + tw / 2 + 4 * d)
                if (taken.any { it.start < r.endInclusive && r.start < it.endInclusive }) return
                taken += r; c.drawText(t, cx - tw / 2, baseY, tp)
            }
            put(from); put(to)
            var hr = (from / 60 + 1) * 60
            while (hr < to) { put(hr); hr += 60 }
        }
        return bmp
    }
}

/** Everything the widgets show, read once per update. */
class W4Snap(
    val onboarded: Boolean,
    val today: Long = 0, val nowMin: Int = 0,
    val rows: List<Row> = emptyList(), val emptyText: String = "",
    val next: Next? = null, val quick: Next? = null,
    val plannedMin: Int = 0, val doneMin: Int = 0, val todayFrac: Float = 0f,
    val testsPlanned: Int = 0, val testsDone: Int = 0, val correct: Int = 0, val wrong: Int = 0, val blank: Int = 0, val pagesDone: Int = 0,
    val reviews: List<String> = emptyList(),
    val week: List<Bar> = emptyList(), val weekTotal: String = "",
    val heat: List<Float> = emptyList(),
    val monthTitle: String = "", val monthOffset: Int = 0, val cells: List<Cell> = emptyList(),
    val streak: Int = 0, val best: Int = 0,
    val konkurDays: Long = 0, val konkurDate: String = "", val nahaeiDays: Long = 0, val nahaeiDate: String = "",
    val clock: String = "", val weekday: String = "", val dateShort: String = "", val dateLong: String = "", val dayNumber: String = "", val holiday: String = "",
    val phase: String = "",
    val quote: Q? = null, val feedback: String = "", val tip: String = "", val tipCategory: String = "",
    val tomorrowDate: String = "", val tomorrowLines: List<String> = emptyList(),
    /** v13.1: tomorrow's sessions (the today widget fills its height with them when today is over) */
    val tomorrowRows: List<Row> = emptyList(),
    val subjects: List<Subj> = emptyList(), val overall: Double = 0.0,
    val currentPass: Int = 1, val totalPasses: Int = 1, val passFrac: Float = 0f,
    val sarbaz: Sarbaz? = null, val book: BookNow? = null,
    val dayElapsed: Int = 0, val dayTotal: Int = 0, val pausedLeft: Int = 0,
    /** v15.2: now is inside the sleep hours (bedtime → wake) and no session runs */
    val sleeping: Boolean = false
) {
    class Row(val id: Long, val start: Int, val end: Int, val range: String, val title: String, val detail: String, val color: Int, val state: Int, val isNext: Boolean,
        /** v9 checklist 11: MISSED because nobody reported it («گزارش ندادی», not «نخواندم») */
        val unreported: Boolean = false)
    /** v15.2: [range] is the clock range alone («۱۷:۰۶ تا ۱۷:۴۰», own segment); [dur] its length («۳۴ دقیقه») */
    class Next(val id: Long, val title: String, val range: String, val detail: String, val left: String, val color: Int, val running: Boolean, val started: Boolean, val startMs: Long, val endMs: Long,
               val facts: String = "", val elapsedMin: Int = 0, val totalMin: Int = 0, val dur: String = "")
    class Bar(val label: String, val planned: Int, val done: Int, val today: Boolean)
    class Cell(val n: String, val ratio: Float, val today: Boolean, val holiday: Boolean)
    class Q(val text: String, val ar: String, val source: String, val type: String)
    class Subj(val id: String, val name: String, val short: String, val frac: Float, val color: Int)
    class Sarbaz(val typeFa: String, val hours: String, val items: List<Item>) { class Item(val label: String, val time: String, val color: Int) }
    class BookNow(val title: String, val subject: String, val lesson: String, val frac: Float, val pagesLeft: Int, val color: Int)

    companion object {
        val EMPTY = W4Snap(onboarded = false)
        /** v12: the isolates go (the bitmap text is laid out RTL already), and «۱۷:۰۶ تا ۱۷:۴۰» becomes ONE unbreakable unit
         *  (non-breaking spaces around «تا»): a widget line never wraps «تا ۱۷:۴۰» alone and the word-dropping fit drops
         *  the whole range or nothing */
        private fun clean(r: String) = r.replace("\u2066", "").replace("\u2069", "").replace(" تا ", "\u00A0تا\u00A0")
        private fun nbsp(s: String) = s.replace(' ', '\u00A0')

        suspend fun load(ctx: Context): W4Snap {
            val repo = KonkurApp.repo
            val a = FocusState.app(ctx)
            val prof = repo.prefs.profileNow()
            if (!prof.onboardingDone) return EMPTY
            val st = repo.prefs.settingsNow()
            val today = repo.today()
            val now = LocalTime.now().let { it.hour * 60 + it.minute }
            val blocks = repo.db.blocks().range(today, today + 1)
            val tb = blocks.filter { it.epochDay == today }
            val pend = tb.filter { it.status == BlockStatus.PENDING && !it.optional }
            val running = pend.firstOrNull { it.actualStart != null }
            val nb = running ?: pend.firstOrNull { it.end > now }
            // v10 (the user 2026-12-05): the same plain form as the notifications — «فیلم پیش‌نیاز ریاضی هفتم از دقیقه‌ی ۰ تا ۱۵»,
            // «۱۰ تست ریاضی درس ۲ از کتاب تست» — instead of the engine's «·»-joined short title
            fun name(b: BlockEntity) = Titles.block(repo, b).let { t -> ir.konkur.planner.art.WidgetText.plain(ir.konkur.planner.notify.BlockNotifs.phraseOf(b, t)) }
            fun state(b: BlockEntity) = when {
                b.status == BlockStatus.DONE -> 1; b.status == BlockStatus.PARTIAL -> 2; b.status == BlockStatus.MISSED -> 3
                b.actualStart != null || (b.start <= now && b.end > now) -> 4; else -> 0
            }
            val rows = tb.map { b -> Row(b.id, b.start, b.end, clean(Fa.range(b.start, b.end)), name(b), b.shortDetail ?: ShortText.block(repo.portions(b), 2),
                subjectArgb(b.subjectId), state(b), b.id == nb?.id, ir.konkur.planner.notify.Unreported.label(b.status, b.logMode) != null) }
            fun nx(b: BlockEntity?): Next? = b?.let {
                val startMs = repo.millis(it.epochDay, it.start)
                val realStart = it.actualStart ?: startMs
                Next(it.id, name(it), clean(Fa.range(it.start, it.end)), it.shortDetail ?: ShortText.block(repo.portions(it)),
                    if (it.start > now) "${Fa.duration(it.start - now)} دیگر" else "الان", subjectArgb(it.subjectId), it.actualStart != null || (it.start <= now && it.end > now),
                    it.actualStart != null, startMs, realStart + it.minutes * 60_000L,
                    BlockFacts.of(repo, it).line(), ClockProgress.block(repo, it).elapsedMin, it.minutes, nbsp(Fa.duration(it.minutes)))
            }
            val quickB = pend.lastOrNull { it.start <= now + 10 } ?: nb
            val counted = tb.filter { !it.optional }
            val planned = counted.sumOf { it.minutes }; val done = counted.sumOf { it.minutes * it.donePct / 100 }
            val ps = counted.flatMap { repo.portions(it) }
            val testsPlanned = ps.filter { it.kind.isTest }.sumOf { it.tests ?: 0 }
            val c = counted.sumOf { it.testsCorrect ?: 0 }; val w = counted.sumOf { it.testsWrong ?: 0 }; val bl = counted.sumOf { it.testsBlank ?: 0 }
            val reviews = counted.flatMap { b -> repo.portions(b).filter { it.kind.isReview }.map { "${name(b)}: ${ShortText.portion(it)}" } }
            val week = repo.days(today - 6, today)
            val heatDays = repo.days(today - 83, today).associateBy { it.day }
            // heat grid aligned to Iranian weeks (شنبه first): start at the شنبه 12 weeks ago
            val sat0 = today - Fa.WEEK.indexOf(LocalDate.ofEpochDay(today).dayOfWeek) - 77
            val heat = (0 until 84).map { i -> val d = sat0 + i; if (d > today) -1f else heatDays[d]?.ratio?.toFloat() ?: -1f }
            val j = JalaliDate.ofEpochDay(today)
            val mStart = JalaliDate(j.year, j.month, 1).toEpochDay()
            val mLen = Jalali.monthLength(j.year, j.month)
            val month = repo.days(mStart, mStart + mLen - 1).associateBy { it.day }
            val hol = repo.engine.holidays()
            val dash = runCatching { repo.dashboard() }.getOrNull()
            val q = Quotes.current(ctx, "w") ?: Quotes.next(ctx, a.quoteFilter, true, "w")
            val kd = repo.konkurDay(st)
            val nahaei = runCatching { repo.nahaeiDay(st) }.getOrNull()
            val subjects = dash?.subjects.orEmpty().filter { it.subjectId in (repo.meta().activeSubjects.ifEmpty { dash?.subjects?.map { s -> s.subjectId }.orEmpty() }) }
                .map { Subj(it.subjectId, repo.subjectTitle(it.subjectId), ir.konkur.engine.Presenter.subjectShort(it.subjectId, repo.data).ifBlank { repo.subjectTitle(it.subjectId) }, it.percent.toFloat().coerceIn(0f, 1f), subjectArgb(it.subjectId)) }
                .sortedBy { it.frac }
            val tom = blocks.filter { it.epochDay == today + 1 && !it.optional }
            val tomLines = if (tom.isEmpty()) emptyList() else {
                val subs = tom.mapNotNull { it.subjectId }.filter { it != "all" }.distinct().map { ir.konkur.engine.Presenter.subjectShort(it, repo.data).ifBlank { repo.subjectTitle(it) } }
                val tests = tom.flatMap { repo.portions(it) }.filter { it.kind.isTest }.sumOf { it.tests ?: 0 }
                val type = runCatching { Soldier.day(a.soldier, Fa.WEEK.indexOf(LocalDate.ofEpochDay(today + 1).dayOfWeek) + 1).note }.getOrDefault("")
                listOfNotNull(
                    "${Fa.durationShort(tom.sumOf { it.minutes })} مطالعه · از ${Fa.clock(tom.minOf { it.start })}",
                    subs.take(4).joinToString("، "),
                    if (tests > 0) "${Fa.digits(tests)} تست" else null,
                    type.takeIf { it.isNotBlank() && a.soldier.enabled })
            }
            val sz = if (a.soldier.enabled) SarbazToday.of(a, today, now) else null
            val bookNow = runCatching { BookProgress.current(repo, prof, nb ?: pend.firstOrNull()) }.getOrNull()
            val tip = runCatching { Tips.today(ctx) }.getOrNull()
            return W4Snap(
                onboarded = true, today = today, nowMin = now, rows = rows,
                emptyText = hol[today]?.let { "تعطیل: ${ShortText.clean(it)}" } ?: "امروز جلسه‌ای نداری",
                next = nx(nb), quick = nx(quickB), plannedMin = planned, doneMin = done, todayFrac = if (planned == 0) 0f else done.toFloat() / planned,
                testsPlanned = testsPlanned, testsDone = c + w + bl, correct = c, wrong = w, blank = bl,
                pagesDone = counted.sumOf { it.pagesRead ?: 0 },
                reviews = reviews,
                week = week.map { Bar(Fa.weekdayShort(LocalDate.ofEpochDay(it.day).dayOfWeek), it.planned, it.done, it.day == today) },
                weekTotal = Fa.durationShort(week.sumOf { it.done }), heat = heat,
                monthTitle = Fa.monthYear(j.year, j.month), monthOffset = ir.konkur.planner.data.WeekStart.monthOffset(mStart),
                cells = (0 until mLen).map { i ->
                    val day = mStart + i
                    Cell(Fa.digits(i + 1), month[day]?.ratio?.toFloat() ?: -1f, day == today, hol.containsKey(day) || LocalDate.ofEpochDay(day).dayOfWeek == DayOfWeek.FRIDAY)
                },
                streak = dash?.streak ?: 0, best = dash?.bestStreak ?: 0,
                konkurDays = kd - today, konkurDate = Fa.date(kd, false),
                nahaeiDays = (nahaei ?: kd) - today, nahaeiDate = nahaei?.let { Fa.date(it, false) } ?: "",
                clock = Fa.clock(now), weekday = Fa.weekday(LocalDate.ofEpochDay(today).dayOfWeek), dateShort = Fa.date(today, false), dateLong = Fa.date(today, true),
                dayNumber = Fa.digits(j.day), holiday = hol[today]?.let { ShortText.clean(it) } ?: "",
                phase = ShortText.clean(repo.engine.phaseTitle(today, st)),
                quote = q?.let { Q(it.display, it.ar.orEmpty(), Quotes.sourceLine(it), it.typeFa) },
                feedback = runCatching { Feedback.line(ctx, today) }.getOrDefault(""),
                tip = tip?.text.orEmpty(), tipCategory = tip?.category.orEmpty(),
                tomorrowDate = Fa.weekday(LocalDate.ofEpochDay(today + 1).dayOfWeek), tomorrowLines = tomLines,
                tomorrowRows = tom.sortedBy { it.start }.map { b -> Row(b.id, b.start, b.end, clean(Fa.range(b.start, b.end)), name(b), b.shortDetail ?: ShortText.block(repo.portions(b), 2), subjectArgb(b.subjectId), 0, false) },
                subjects = subjects, overall = dash?.overallPercent ?: 0.0,
                currentPass = dash?.currentPass ?: 1, totalPasses = dash?.totalPasses ?: 1,
                passFrac = run { val cp = dash?.currentPass ?: 1; val tp = (dash?.totalPasses ?: 1).coerceAtLeast(1); ((cp - 1).toFloat() / tp + (dash?.overallPercent ?: 0.0).toFloat() / tp).coerceIn(0f, 1f) },
                sarbaz = sz, book = bookNow,
                dayElapsed = ClockProgress.day(counted, now).elapsedMin, dayTotal = ClockProgress.day(counted, now).totalMin,
                pausedLeft = PlanPause.state(ctx)?.leftMin ?: 0,
                sleeping = running == null && runCatching { ir.konkur.planner.art.WidgetText.inSleep(now, ir.konkur.engine.SleepRules.bedtime(prof), prof.wakeMinute) }.getOrDefault(false)
            )
        }
    }
}


/** v9: pure debounce (unit-tested): the first request in a window schedules one render; later ones in it are merged */
class Debounce {
    companion object { const val WINDOW_MS = 400L }
    private var pending = false
    var renders = 0; private set
    @Synchronized fun request(now: Long, schedule: () -> Unit) { if (pending) return; pending = true; schedule() }
    @Synchronized fun fire(): Boolean { if (!pending) return false; pending = false; renders++; return true }
}


/**
 * v9 checklist 18: ring widgets. The value sits inside the ring's hole (≤ [TEXT_SHARE] of the ring), and a real share
 * below 10 % keeps one decimal («۰٫۴٪» — after a few days of study the whole-book share is small but not zero; it was
 * rounded to «۰٪»). Exactly zero stays «۰٪».
 */
object RingFit {
    const val TEXT_SHARE = 0.56f
    fun insetPx(ringPx: Int): Int = (ringPx * (1f - TEXT_SHARE) / 2f).toInt().coerceAtLeast(0)
    fun pct(x: Double): String {
        val v = x.coerceIn(0.0, 1.0) * 100
        if (v <= 0.0) return ir.konkur.planner.ui.components.Pct.iso(Fa.digits("0") + "٪")
        if (v < 10.0) { val r = Math.round(v * 10) / 10.0; val t = if (r == Math.floor(r)) "${r.toInt()}" else "%.1f".format(java.util.Locale.US, r)
            return ir.konkur.planner.ui.components.Pct.iso(Fa.digits(t).replace('.', '٫') + "٪") }
        return ir.konkur.planner.ui.components.Pct.of(x)
    }
    fun pad(b: android.graphics.Bitmap): android.graphics.Bitmap {
        val side = (maxOf(b.width, b.height) / TEXT_SHARE).toInt().coerceAtLeast(1)
        val out = android.graphics.Bitmap.createBitmap(side, side, android.graphics.Bitmap.Config.ARGB_8888)
        android.graphics.Canvas(out).drawBitmap(b, ((side - b.width) / 2f), ((side - b.height) / 2f), null)
        return out
    }
}

/** v9 row 57: widget header icon as a colored static badge (bitmap — works in every launcher's RemoteViews) */
object W4Badge {
    private val cache = HashMap<Pair<Int, Int>, android.graphics.Bitmap>()
    fun hue(res: Int): Int = ir.konkur.planner.ui.components.IconHues.ARGB[Math.floorMod(res * 31 + 7, ir.konkur.planner.ui.components.IconHues.ARGB.size)]
    fun of(ctx: Context, res: Int, px: Int): android.graphics.Bitmap = synchronized(cache) { cache.getOrPut(res to px) {
        val b = android.graphics.Bitmap.createBitmap(px, px, android.graphics.Bitmap.Config.ARGB_8888)
        val c = android.graphics.Canvas(b); val h = hue(res)
        val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(0f, 0f, px.toFloat(), px.toFloat(), h, ir.konkur.planner.ui.components.IconHues.deep(h), android.graphics.Shader.TileMode.CLAMP) }
        c.drawRoundRect(0f, 0f, px.toFloat(), px.toFloat(), px * 0.3f, px * 0.3f, p)
        androidx.core.content.ContextCompat.getDrawable(ctx, res)?.mutate()?.let { d ->
            val i = (px * 0.18f).toInt(); d.setBounds(i, i, px - i, px - i); d.setTint(0xFFFFFFFF.toInt()); d.draw(c) }
        b
    } }
}

/** v12: short list-row titles «ریاضی و آمار دهم · درس ۱ · ص ۱۰–۱۳» (pure) */
object RowTitle {
    private const val D = "[0-9۰-۹]+"
    // v15.2 (speed): compiled once (they were compiled for every row of every widget render)
    private val P_RANGE = Regex("\\s*(?:از\\s+)?صفحه(?:‌ی|ی|ٔ)?\\s+($D)\\s*تا\\s*($D)")
    private val P_ONE = Regex("\\s*(?:از\\s+)?صفحه(?:‌ی|ی|ٔ)?\\s+($D)")
    private val LESSON = Regex("(?<=\\S)\\s+درس\\s+($D)")
    private val DOTS = Regex("\\s*·\\s*·\\s*")
    private val LEAD = Regex("^\\s*·\\s*")
    private val memo = object : LinkedHashMap<String, String>(128, 0.75f, true) { override fun removeEldestEntry(e: MutableMap.MutableEntry<String, String>?) = size > 256 }
    fun short(t: String): String = synchronized(memo) { memo[t] } ?: run {
        var s = t.trim()
        s = s.replace(P_RANGE) { m -> " · ص ${m.groupValues[1]}–${m.groupValues[2]}" }
        s = s.replace(P_ONE) { m -> " · ص ${m.groupValues[1]}" }
        s = s.replace(LESSON) { m -> " · درس ${m.groupValues[1]}" }
        s.replace(DOTS, " · ").replace(LEAD, "").trim().also { r -> synchronized(memo) { memo[t] = r } }
    }
}
