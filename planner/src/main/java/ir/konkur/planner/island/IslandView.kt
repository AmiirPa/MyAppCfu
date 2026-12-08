package ir.konkur.planner.island

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min

/**
 * The island drawn as ONE plain Canvas View (Compose in a TYPE_APPLICATION_OVERLAY window needs hand-made lifecycle /
 * savedState / viewModelStore owners and has been unstable in One UI overlays). Every style shares the [Island] state
 * machine and geometry ([Island.collapsedSize] / [Island.origin] / [Island.phase] / [Island.pulse]); only the drawing
 * differs: «اپل» capsule on the camera (minimal circle in fullscreen), «سامسونگ / Now Bar» pill with a subject chip and a
 * progress bar, «حلقه دوربین» ring around the punch-hole, «مینیمال» line along the top edge, «شیشه‌ای» translucent pill.
 * Tap → the expanded card (spring), buttons right → left «مکث / ادامه» · «۵ دقیقه» · «توقف».
 * [onShape] gets the window rect (screen px) on every frame so the transparent area never blocks touches.
 */
@SuppressLint("ViewConstructor")
class IslandView(ctx: Context, private val tf: Typeface, private val tfBold: Typeface, var settings: Island.Settings, private val dark: Boolean,
                 private val accent: Int, private val screen: () -> Island.Screen,
                 private val onShape: (x: Int, y: Int, w: Int, h: Int) -> Unit, private val onAction: (String) -> Unit, private val onHide: () -> Unit,
                 private val onDrag: (dx: Float, done: Boolean) -> Unit, private val preview: Boolean = false) : View(ctx) {
    private val d = resources.displayMetrics.density
    private fun dp(v: Float) = v * d
    /** M3: the window reaches a 48dp touch target around the shape (the drawn shape stays its own size) */
    val marginPx: Float get() = margin
    private val margin get() = dp(if (expanded || settings.style == "minimal") 4f else Island.M3.touchMargin(drawn.height() / d))

    var model: Island.Model = Island.Model(); private set
    var now: Long = System.currentTimeMillis()
    var minimal = false                // fullscreen → «اپل» minimal circle
    private var shownAt = 0L
    private var expandT = 0f
    private var expandTarget = 0f
    private var checkT = 0f
    private var anim: android.animation.ValueAnimator? = null
    val expanded: Boolean get() = expandTarget > 0.5f
    /** x offset (px) while dragging horizontally */
    var dragDx = 0f

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tp = android.text.TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val buttons = ArrayList<Pair<RectF, String>>()

    fun update(m: Island.Model, nowMs: Long) {
        val was = model.state
        model = m; now = nowMs
        if (was == Island.State.IDLE && m.state != Island.State.IDLE) shownAt = nowMs
        if (m.state == Island.State.ENDED && was != Island.State.ENDED) { expandTarget = 0f; animateCheck() }
        contentDescription = describe()
        layoutShape(); invalidate()
    }
    /** for the settings preview / renders: a fixed phase moment */
    fun setShownAt(t: Long) { shownAt = t }

    private fun phase() = Island.phase(model, now, shownAt)
    private fun canExpand() = settings.style != "minimal" && model.state != Island.State.ENDED && model.state != Island.State.IDLE && !minimal

    private fun describe(): String {
        val s = model.session; val rem = Island.remainingMs(model, now)
        return when (model.state) {
            Island.State.RUNNING -> "جزیره‌ی پویا: ${s?.body ?: ""}، ${Island.spoken(rem)}"
            Island.State.PAUSED -> "جزیره‌ی پویا: مکث، ${s?.body ?: ""}"
            Island.State.BREAK -> "جزیره‌ی پویا: استراحت، ${Island.spoken(rem)}"
            Island.State.ENDED -> "جزیره‌ی پویا: جلسه تموم شد"
            Island.State.IDLE -> ""
        } + if (!canExpand()) "" else if (expanded) "، برای بستن بالا بکشید" else "، برای باز کردن بزنید"
    }

    /* ------------------------------------------------------------------ geometry */
    private fun timeStr() = if (model.state == Island.State.ENDED) "" else Island.timeText(Island.remainingMs(model, now), settings.seconds)
    private fun textSize() = dp(if (settings.size == "small") 12.5f else 13.5f)
    private fun measure(t: String, bold: Boolean, size: Float = textSize()): Float { tp.typeface = if (bold) tfBold else tf; tp.textSize = size; return tp.measureText(t) }
    private fun collapsed(): RectF {
        val scr = screen()
        val (w, h) = Island.collapsedSize(settings.style, settings.size, scr, measure(timeStr(), false, if (settings.style == "ring") dp(11f) else textSize()),
            measure(Island.label(model), true), minimal)
        val (x, y) = Island.origin(settings.style, settings.pos, scr, w, h)
        val xx = (x + dragDx).coerceIn(0f, (scr.w - w).coerceAtLeast(0f))
        return RectF(xx, y, xx + w, y + h)
    }
    private fun expandedRect(c: RectF): RectF {
        val scr = screen()
        val w = min(scr.w - dp(24f), dp(380f)); val h = dp(156f)
        val x = (c.centerX() - w / 2).coerceIn(dp(12f), scr.w - dp(12f) - w)
        val y = if (settings.pos == "bottom") c.bottom - h else if (settings.style == "ring" || settings.style == "minimal" || settings.style == "chip") scr.statusTop + dp(4f) else c.top
        return RectF(x, y, x + w, y + h)
    }
    private fun spring(x: Float): Float = (1 - exp(-6.0 * x) * cos(9.0 * x)).toFloat()
    private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
    private fun currentRect(): RectF {
        val c = collapsed(); if (expandT <= 0.001f) return c
        val e = expandedRect(c); val t = expandT.coerceIn(0f, 1.06f)
        return RectF(lerp(c.left, e.left, t), lerp(c.top, e.top, t), lerp(c.right, e.right, t), lerp(c.bottom, e.bottom, t))
    }
    private var drawn = RectF()
    private fun layoutShape() {
        val r = currentRect(); drawn = r
        if (preview) { requestLayout(); return }
        // v13.1 (the user: «چند بار باید بزنم»): the collapsed pill sits on the cutout, where the area above it is off-screen and the
        // system takes touches; the invisible hit area extends BELOW the pill to a ≥ 48dp target (+12dp), never above
        onShape((r.left - margin).toInt(), (r.top - margin).toInt(), (r.width() + 2 * margin).toInt(), (r.height() + 2 * margin + hitBelow(r)).toInt())
    }
    override fun onMeasure(wSpec: Int, hSpec: Int) {
        if (!preview) return super.onMeasure(wSpec, hSpec)
        val r = currentRect(); setMeasuredDimension((r.width() + 2 * margin).toInt(), (r.height() + 2 * margin).toInt())
    }
    /** extra invisible touch height under the collapsed pill ([Island.hitBelowDp]) */
    private fun hitBelow(r: RectF): Float = if (expandT > 0.01f || settings.style == "minimal") 0f else dp(Island.hitBelowDp(r.height() / d, margin / d))

    private val autoCollapse = Runnable { setExpanded(false) }
    fun setExpanded(e: Boolean) {
        if (e && !canExpand()) return
        removeCallbacks(autoCollapse); if (e && !preview) postDelayed(autoCollapse, Island.AUTO_COLLAPSE_MS)
        expandTarget = if (e) 1f else 0f
        val from = expandT
        anim?.cancel()
        // M3 motion: expand = emphasized-decelerate 500 ms, collapse = emphasized-accelerate 200 ms
        val k = if (e) Island.M3.EMPHASIZED_DECELERATE else Island.M3.EMPHASIZED_ACCELERATE
        anim = android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
            duration = if (e) Island.M3.DUR_EMPHASIZED_MS else Island.M3.DUR_EMPHASIZED_ACCEL_MS
            interpolator = android.view.animation.PathInterpolator(k[0], k[1], k[2], k[3])
            addUpdateListener { a -> expandT = from + (expandTarget - from) * (a.animatedValue as Float); layoutShape(); invalidate() }
            start()
        }
        contentDescription = describe()
    }
    private fun animateCheck() {
        val from = expandT
        android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 600
            addUpdateListener { a -> checkT = a.animatedFraction; expandT = from * (1 - a.animatedFraction); layoutShape(); invalidate() }
            start()
        }
    }

    /* ------------------------------------------------------------------ drawing */
    override fun onDraw(c: Canvas) {
        val ph = phase()
        if (ph == Island.Phase.HIDDEN) return
        now = if (preview) now else System.currentTimeMillis()
        val r = RectF(margin, margin, margin + drawn.width(), margin + drawn.height())
        val pulse = if (model.state == Island.State.PAUSED && now - (model.pausedAt ?: now) > 30_000L) 0.6f else Island.pulse(ph, now)
        val sc = Island.popScale(ph, now, shownAt)
        c.save(); c.scale(sc, sc, r.centerX(), r.centerY())
        val e = expandT.coerceIn(0f, 1f)
        if (e < 0.5f) drawCollapsed(c, r, ph, pulse, (255 * (1 - e * 2)).toInt())
        if (e > 0.5f) drawCard(c, r, ph, (255 * (e * 2 - 1)).toInt())
        c.restore()
        // smooth pulses / pop-in only while they run (battery: otherwise the controller's 1 s / 60 s tick)
        if (ph == Island.Phase.STARTING) postInvalidateDelayed(32)
        else if (ph == Island.Phase.LAST_MINUTE || (ph == Island.Phase.PAUSED && now - (model.pausedAt ?: now) <= 30_000L)) postInvalidateDelayed(100)
    }

    /** v13.1: always ≥ 4.5:1 on the style's background ([Island.textColor]) */
    private fun colorOf(ph: Island.Phase, onDark: Boolean) = Island.textColor(ph, settings.color, model.session?.color ?: accent, accent,
        if (expandT > 0.5f) (if (onDark) 0xFF000000.toInt() else 0xFFF7F7FA.toInt()) else Island.background(settings.style, onDark))
    private fun Paint.a(v: Int): Paint { alpha = v.coerceIn(0, 255); return this }
    private fun centerY(t: android.text.TextPaint, cy: Float) = cy - (t.ascent() + t.descent()) / 2

    private fun drawCollapsed(c: Canvas, r: RectF, ph: Island.Phase, pulse: Float, a: Int) {
        val ca = (a * pulse).toInt()
        when (settings.style) {
            "apple" -> {
                p.color = Color.BLACK; p.a(a); c.drawRoundRect(r, r.height() / 2, r.height() / 2, p)
                val col = colorOf(ph, true)
                if (minimal) { ring(c, r.centerX(), r.centerY(), r.height() / 2 - dp(4f), col, ca, dp(2.5f)); dot(c, r.centerX(), r.centerY(), dp(3f), col, ca, ph); return }
                // leading (right, RTL) = subject dot / state glyph · trailing (left) = time + thin ring
                glyph(c, r.right - r.height() / 2, r.centerY(), dp(5f), col, ca, ph)
                time(c, r.left + dp(12f) + dp(16f), r.centerY(), Color.WHITE, ca, ph, rightAlign = false)
                ring(c, r.left + dp(12f) + dp(6f), r.centerY(), dp(6f), col, ca, dp(2f))
            }
            "samsung" -> {
                val bg = if (dark) 0xFF2B2C30.toInt() else 0xFFF2F3F5.toInt(); val fg = if (dark) Color.WHITE else 0xFF1B1C22.toInt()
                if (!dark) { p.color = 0x22000000; p.a(a * 0x22 / 255); c.drawRoundRect(RectF(r.left, r.top + dp(1.5f), r.right, r.bottom + dp(1.5f)), r.height() / 2, r.height() / 2, p) }
                p.color = bg; p.a(a); c.drawRoundRect(r, r.height() / 2, r.height() / 2, p)
                val col = colorOf(ph, dark)
                val cy = r.top + (r.height() - dp(6f)) / 2
                // subject chip (right)
                tp.typeface = tfBold; tp.textSize = textSize()
                val lab = Island.label(model); val lw = tp.measureText(lab)
                val chip = RectF(r.right - dp(12f) - lw - dp(26f), cy - dp(12f), r.right - dp(12f), cy + dp(12f))
                p.color = col; p.a((ca * 0.18f).toInt()); c.drawRoundRect(chip, dp(12f), dp(12f), p)
                glyph(c, chip.right - dp(11f), cy, dp(4f), col, ca, ph)
                tp.color = fg; tp.alpha = ca; c.drawText(lab, chip.right - dp(20f) - lw, centerY(tp, cy), tp)
                time(c, r.left + dp(16f), cy, fg, ca, ph, rightAlign = false)
                // progress bar (bottom)
                val bar = RectF(r.left + dp(16f), r.bottom - dp(9f), r.right - dp(16f), r.bottom - dp(6f))
                p.color = fg; p.a(a * 40 / 255); c.drawRoundRect(bar, dp(2f), dp(2f), p)
                val f = Island.progress(model, now)
                p.color = col; p.a(ca); c.drawRoundRect(RectF(bar.right - bar.width() * f, bar.top, bar.right, bar.bottom), dp(2f), dp(2f), p)
            }
            "ring" -> {
                val scr = screen()
                val dRing = scr.cutoutD + dp(12f)
                val cx = r.left + dRing / 2; val cy = r.centerY()
                val col = colorOf(ph, true)
                p.style = Paint.Style.STROKE; p.strokeWidth = dp(3f)
                p.color = col; p.a(a * 70 / 255); c.drawCircle(cx, cy, dRing / 2 - dp(2f), p)
                p.a(ca); p.strokeCap = Paint.Cap.ROUND
                c.drawArc(RectF(cx - dRing / 2 + dp(2f), cy - dRing / 2 + dp(2f), cx + dRing / 2 - dp(2f), cy + dRing / 2 - dp(2f)), -90f, 360f * Island.progress(model, now), false, p)
                p.style = Paint.Style.FILL
                if (ph == Island.Phase.ENDED) { check(c, cx, cy, dRing / 2 - dp(5f), ca); return }
                // tiny time label beside the camera, on a dark rounded backing for any wallpaper
                tp.typeface = tf; tp.textSize = dp(11f)
                val t = timeStr(); val tw = tp.measureText(t)
                val back = RectF(cx + dRing / 2 + dp(4f), cy - dp(9f), cx + dRing / 2 + dp(10f) + tw, cy + dp(9f))
                p.color = Color.BLACK; p.a(a * 200 / 255); c.drawRoundRect(back, dp(9f), dp(9f), p)
                tp.color = if (ph == Island.Phase.PAUSED) 0xFF9AA0AE.toInt() else Color.WHITE; tp.alpha = ca
                c.drawText(t, back.left + dp(3f), centerY(tp, cy), tp)
            }
            "minimal" -> {
                val col = colorOf(ph, true)
                val f = if (ph == Island.Phase.ENDED) 1f else Island.progress(model, now)
                p.color = col; p.a(ca); c.drawRect(r.right - r.width() * f, r.top, r.right, r.bottom, p)   // RTL: fills from the right
            }
            "chip" -> {   // M3 assist chip: 32dp, corner.small 8dp, tonal surface + outline
                val bg = if (dark) 0xFF2B2D33.toInt() else 0xFFF1F1F6.toInt(); val fg = if (dark) 0xFFE3E2E9.toInt() else 0xFF1B1C22.toInt()
                val cr = dp(Island.M3.CORNER_SMALL_DP)
                p.color = bg; p.a(a); c.drawRoundRect(r, cr, cr, p)
                p.style = Paint.Style.STROKE; p.strokeWidth = dp(1f); p.color = if (dark) 0xFF8E9099.toInt() else 0xFF74777F.toInt(); p.a(a * 120 / 255)
                c.drawRoundRect(r, cr, cr, p); p.style = Paint.Style.FILL
                val col = colorOf(ph, dark)
                glyph(c, r.right - dp(17f), r.centerY(), dp(5f), col, ca, ph)
                tp.typeface = tfBold; tp.textSize = textSize(); tp.color = fg; tp.alpha = ca
                val lab = Island.label(model); c.drawText(lab, r.right - dp(30f) - tp.measureText(lab), centerY(tp, r.centerY()), tp)
                time(c, r.left + dp(12f), r.centerY(), fg, ca, ph, rightAlign = false)
                val f = Island.progress(model, now)
                p.color = col; p.a(ca); c.drawRect(r.right - cr - (r.width() - 2 * cr) * f, r.bottom - dp(2f), r.right - cr, r.bottom, p)
            }
            else -> {   // glass: translucent pill (+ a hairline) — a real background blur is not available to overlay windows
                val bg = if (dark) Color.argb(150, 20, 20, 24) else Color.argb(175, 255, 255, 255); val fg = if (dark) Color.WHITE else 0xFF1B1C22.toInt()
                p.color = bg; p.a(Color.alpha(bg) * a / 255); c.drawRoundRect(r, r.height() / 2, r.height() / 2, p)
                p.style = Paint.Style.STROKE; p.strokeWidth = dp(1f); p.color = if (dark) Color.WHITE else Color.BLACK; p.a(a * 40 / 255)
                c.drawRoundRect(r, r.height() / 2, r.height() / 2, p); p.style = Paint.Style.FILL
                val col = colorOf(ph, dark)
                glyph(c, r.right - dp(16f), r.centerY(), dp(4.5f), col, ca, ph)
                tp.typeface = tfBold; tp.textSize = textSize(); tp.color = fg; tp.alpha = ca
                val lab = Island.label(model); c.drawText(lab, r.right - dp(28f) - tp.measureText(lab), centerY(tp, r.centerY()), tp)
                time(c, r.left + dp(14f), r.centerY(), fg, ca, ph, rightAlign = false)
            }
        }
    }

    /** subject dot; ⏸ when paused; ☕-like cup ring for the break; ✓ when ended */
    private fun glyph(c: Canvas, cx: Float, cy: Float, rad: Float, col: Int, a: Int, ph: Island.Phase) {
        when (ph) {
            Island.Phase.ENDED -> check(c, cx, cy, rad + dp(3f), a)
            Island.Phase.PAUSED -> { p.color = col; p.a(a); c.drawRoundRect(RectF(cx - rad, cy - rad, cx - rad * 0.25f, cy + rad), dp(1f), dp(1f), p); c.drawRoundRect(RectF(cx + rad * 0.25f, cy - rad, cx + rad, cy + rad), dp(1f), dp(1f), p) }
            Island.Phase.BREAK -> { p.color = col; p.a(a); p.style = Paint.Style.STROKE; p.strokeWidth = dp(1.8f); c.drawRoundRect(RectF(cx - rad, cy - rad * 0.6f, cx + rad * 0.6f, cy + rad), dp(2f), dp(2f), p); c.drawArc(RectF(cx + rad * 0.3f, cy - rad * 0.3f, cx + rad * 1.2f, cy + rad * 0.6f), -90f, 180f, false, p); p.style = Paint.Style.FILL }
            else -> dot(c, cx, cy, rad, col, a, ph)
        }
    }
    private fun dot(c: Canvas, cx: Float, cy: Float, rad: Float, col: Int, a: Int, @Suppress("UNUSED_PARAMETER") ph: Island.Phase) { p.color = col; p.a(a); c.drawCircle(cx, cy, rad, p) }
    private fun ring(c: Canvas, cx: Float, cy: Float, rad: Float, col: Int, a: Int, w: Float) {
        p.style = Paint.Style.STROKE; p.strokeWidth = w; p.strokeCap = Paint.Cap.ROUND
        p.color = col; p.a(a * 70 / 255); c.drawCircle(cx, cy, rad, p)
        p.a(a); c.drawArc(RectF(cx - rad, cy - rad, cx + rad, cy + rad), -90f, 360f * (if (model.state == Island.State.ENDED) 1f else Island.progress(model, now)), false, p)
        p.style = Paint.Style.FILL
    }
    private fun check(c: Canvas, cx: Float, cy: Float, rad: Float, a: Int) {
        p.color = Island.DONE_COLOR; p.a(a); c.drawCircle(cx, cy, rad * min(1f, checkT * 2 + 0.01f), p)
        p.color = Color.WHITE; p.a(a); p.style = Paint.Style.STROKE; p.strokeWidth = rad * 0.28f; p.strokeCap = Paint.Cap.ROUND; p.strokeJoin = Paint.Join.ROUND
        val k = ((checkT - 0.3f) / 0.7f).coerceIn(0f, 1f)
        val path = Path(); path.moveTo(cx - rad * 0.45f, cy)
        val k1 = min(1f, k * 2); path.lineTo(cx - rad * 0.45f + rad * 0.3f * k1, cy + rad * 0.3f * k1)
        if (k > 0.5f) { val k2 = (k - 0.5f) * 2; path.lineTo(cx - rad * 0.15f + rad * 0.6f * k2, cy + rad * 0.3f - rad * 0.65f * k2) }
        c.drawPath(path, p); p.style = Paint.Style.FILL
    }
    private fun time(c: Canvas, x: Float, cy: Float, fg: Int, a: Int, ph: Island.Phase, rightAlign: Boolean) {
        if (ph == Island.Phase.ENDED) return
        tp.typeface = tf; tp.textSize = textSize()
        tp.color = when (ph) { Island.Phase.PAUSED -> 0xFF9AA0AE.toInt(); Island.Phase.LAST_MINUTE -> 0xFFF2A33A.toInt(); else -> fg }; tp.alpha = a
        val t = timeStr(); c.drawText(t, if (rightAlign) x - tp.measureText(t) else x, centerY(tp, cy), tp)
    }

    /** the expanded card (shared by every style; the style tints it) */
    private fun drawCard(c: Canvas, r: RectF, ph: Island.Phase, a: Int) {
        val s = model.session ?: return
        val light = (settings.style == "samsung" || settings.style == "glass") && !dark
        val bg = when { settings.style == "glass" -> if (dark) Color.argb(200, 20, 20, 24) else Color.argb(220, 255, 255, 255); light -> 0xFFF7F7FA.toInt(); settings.style == "samsung" -> 0xFF232428.toInt(); else -> Color.BLACK }
        val fg = if (light) 0xFF1B1C22.toInt() else Color.WHITE; val fg2 = if (light) 0xFF62666F.toInt() else 0xFFB0B4C0.toInt()
        val rad = dp(Island.M3.CORNER_EXTRA_LARGE_DP)   // M3 shape token corner.extraLarge
        if (light) { p.color = 0x22000000; p.a(a * 0x22 / 255); c.drawRoundRect(RectF(r.left, r.top + dp(2f), r.right, r.bottom + dp(2f)), rad, rad, p) }
        p.color = bg; p.a(Color.alpha(bg) * a / 255); c.drawRoundRect(r, rad, rad, p)
        val col = colorOf(ph, !light); val pad = dp(16f); val right = r.right - pad
        var y = r.top + dp(14f)
        glyph(c, right - dp(5f), y + dp(10f), dp(5f), col, a, ph)
        tp.typeface = tfBold; tp.textSize = dp(14f); tp.color = fg; tp.alpha = a
        val lab = Island.label(model); c.drawText(lab, right - dp(16f) - tp.measureText(lab), centerY(tp, y + dp(10f)), tp)
        tp.textSize = dp(22f); tp.color = if (ph == Island.Phase.PAUSED) fg2 else col
        c.drawText(Island.timeText(Island.remainingMs(model, now)), r.left + pad, centerY(tp, y + dp(12f)), tp)
        y += dp(34f)
        tp.typeface = tf; tp.textSize = dp(14f); tp.color = fg
        val body = android.text.TextUtils.ellipsize(s.body, tp, r.width() - pad * 2, android.text.TextUtils.TruncateAt.END).toString()
        c.drawText(body, right - tp.measureText(body), y - tp.ascent(), tp); y += dp(22f)
        if (s.details.isNotBlank()) {
            tp.textSize = dp(12.5f); tp.color = fg2
            val dt = android.text.TextUtils.ellipsize(s.details, tp, r.width() - pad * 2, android.text.TextUtils.TruncateAt.END).toString()
            c.drawText(dt, right - tp.measureText(dt), y - tp.ascent(), tp)
        }
        y += dp(26f)
        val paused = model.state == Island.State.PAUSED
        val acts = listOf(Triple(if (paused) "ادامه" else "مکث", if (paused) "resume" else "pause15", 0xFF1E8E4A.toInt()),
            Triple("۵ دقیقه", "ext5", if (light) 0xFF6B7280.toInt() else 0xFF3A3D46.toInt()), Triple("توقف", "stop", 0xFFD03A3F.toInt()))
        val gap = dp(8f); val bw = (r.width() - pad * 2 - gap * 2) / 3; val bh = dp(40f)
        buttons.clear()
        acts.forEachIndexed { i, (la, what, bc) ->
            val bx = right - (i + 1) * bw - i * gap
            val rect = RectF(bx, y, bx + bw, y + bh)
            p.color = bc; p.a(a); c.drawRoundRect(rect, bh / 2, bh / 2, p)
            tp.typeface = tfBold; tp.textSize = dp(13.5f); tp.color = Color.WHITE; tp.alpha = a
            c.drawText(la, rect.centerX() - tp.measureText(la) / 2, centerY(tp, rect.centerY()), tp)
            buttons += rect to what
        }
    }

    /* ------------------------------------------------------------------ gestures */
    private var downX = 0f; private var downY = 0f
    private var dragging = false
    private val slop = ViewConfiguration.get(ctx).scaledTouchSlop
    private val longPress = Runnable { if (!expanded && settings.style != "minimal") { dragging = true; performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS) } }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(ev: MotionEvent): Boolean {
        if (preview) return false
        when (ev.actionMasked) {
            MotionEvent.ACTION_OUTSIDE -> { if (expanded) setExpanded(false); return false }
            MotionEvent.ACTION_DOWN -> { downX = ev.rawX; downY = ev.rawY; dragging = false; postDelayed(longPress, ViewConfiguration.getLongPressTimeout().toLong()) }
            MotionEvent.ACTION_MOVE -> {
                val dx = ev.rawX - downX; val dy = ev.rawY - downY
                if (!dragging && (abs(dx) > slop || abs(dy) > slop)) removeCallbacks(longPress)
                if (dragging) onDrag(dx, false)
            }
            MotionEvent.ACTION_UP -> {
                removeCallbacks(longPress)
                val dx = ev.rawX - downX; val dy = ev.rawY - downY
                // v13.1: one pure decision ([Island.gesture], unit-tested): a tap is an UP within the slop, also during the morph
                when (Island.gesture(dx / d, dy / d, slop / d, expanded, dragging)) {
                    Island.Gesture.DRAG_END -> { onDrag(dx, true); dragging = false }
                    Island.Gesture.SWIPE_UP -> if (expanded) setExpanded(false) else onHide()   // swipe up: collapse / hide for this session
                    Island.Gesture.SWIPE_SIDE -> onHide()                                     // swipe away sideways
                    Island.Gesture.TAP -> {
                        val hit = buttons.firstOrNull { it.first.contains(ev.x, ev.y) }
                        if (expanded && hit != null) onAction(hit.second)
                        else {
                            if (!expanded) performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                            setExpanded(!expanded); performClick()
                        }
                    }
                    Island.Gesture.NONE -> {}
                }
            }
            MotionEvent.ACTION_CANCEL -> { removeCallbacks(longPress); if (dragging) onDrag(0f, true); dragging = false }
        }
        return true
    }
    override fun performClick(): Boolean { super.performClick(); return true }
}
