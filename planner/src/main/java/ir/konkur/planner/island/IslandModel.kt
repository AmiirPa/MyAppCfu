package ir.konkur.planner.island

import ir.konkur.engine.Fa

/**
 * v13 «جزیره‌ی پویا» (the user: a Dynamic-Island-like floating pill for the running session). Pure state machine, time
 * format, visibility / tick rules and the settings codec — unit-tested on the JVM (V13LiveIslandTest). The Android
 * side is [IslandWindow] (overlay view) + [IslandService] (foreground service while a session is shown).
 */
object Island {
    enum class State { IDLE, RUNNING, PAUSED, BREAK, ENDED }

    /** what the island shows; [body] is the user's line «فارسی دوازدهم درس ۱۶ | از ۲۱:۳۵ تا ۲۱:۵۷» */
    data class Session(val blockId: Long, val short: String, val body: String, val details: String, val color: Int, val startMs: Long, val endMs: Long)

    data class Model(val state: State = State.IDLE, val session: Session? = null, val pausedAt: Long? = null, val breakUntil: Long? = null,
                     val endedAt: Long? = null, val hiddenForSession: Boolean = false)

    sealed class Ev {
        data class Start(val s: Session) : Ev()
        data class Pause(val at: Long) : Ev()
        data class Resume(val at: Long) : Ev()
        data class Break(val until: Long) : Ev()
        data class End(val at: Long) : Ev()
        data class Tick(val now: Long) : Ev()
        object Hide : Ev()
        object Clear : Ev()
    }

    /** the ✓ of «ENDED» stays this long, then the island goes */
    const val ENDED_MS = 2_500L

    fun reduce(m: Model, e: Ev): Model = when (e) {
        is Ev.Start -> Model(State.RUNNING, e.s, hiddenForSession = m.hiddenForSession && m.session?.blockId == e.s.blockId)
        is Ev.Pause -> if (m.state == State.RUNNING) m.copy(state = State.PAUSED, pausedAt = e.at) else m
        is Ev.Resume -> if (m.state == State.PAUSED && m.session != null) {
            val shift = (e.at - (m.pausedAt ?: e.at)).coerceAtLeast(0)
            m.copy(state = State.RUNNING, pausedAt = null, session = m.session.copy(endMs = m.session.endMs + shift))
        } else m
        is Ev.Break -> m.copy(state = State.BREAK, breakUntil = e.until, pausedAt = null, endedAt = null)
        is Ev.End -> if (m.state == State.IDLE) m else m.copy(state = State.ENDED, endedAt = e.at, pausedAt = null)
        is Ev.Tick -> when {
            m.state == State.ENDED && e.now >= (m.endedAt ?: 0) + ENDED_MS -> Model()
            m.state == State.BREAK && e.now >= (m.breakUntil ?: Long.MAX_VALUE) -> Model()
            m.state == State.RUNNING && m.session != null && e.now >= m.session.endMs -> m.copy(state = State.ENDED, endedAt = e.now)
            else -> m
        }
        Ev.Hide -> m.copy(hiddenForSession = true)
        Ev.Clear -> Model()
    }

    fun remainingMs(m: Model, now: Long): Long = when (m.state) {
        State.RUNNING -> (m.session?.endMs ?: now) - now
        State.PAUSED -> (m.session?.endMs ?: now) - (m.pausedAt ?: now)
        State.BREAK -> (m.breakUntil ?: now) - now
        else -> 0L
    }.coerceAtLeast(0)

    fun progress(m: Model, now: Long): Float {
        val s = m.session ?: return 0f
        if (m.state == State.ENDED) return 1f
        val total = (s.endMs - s.startMs).coerceAtLeast(1)
        return (1f - remainingMs(m, now).toFloat() / total).coerceIn(0f, 1f)
    }

    /** «۱۲:۳۴», an hour or more «۱:۰۲:۰۳» — Persian digits (tabular in the bundled fonts), wrapped in LRI…PDI */
    fun timeText(ms: Long): String {
        val t = (ms.coerceAtLeast(0) + 999) / 1000
        val h = t / 3600; val mi = (t % 3600) / 60; val s = t % 60
        val core = if (h > 0) "$h:${"%02d".format(mi)}:${"%02d".format(s)}" else "${"%02d".format(mi)}:${"%02d".format(s)}"
        return "\u2066" + Fa.digits(core) + "\u2069"
    }

    /** accessibility: «۱۲ دقیقه و ۳۴ ثانیه مانده» */
    fun spoken(ms: Long): String {
        val t = (ms.coerceAtLeast(0) + 999) / 1000
        val mi = t / 60; val s = t % 60
        return (if (mi > 0) "${Fa.digits(mi.toInt())} دقیقه" + (if (s > 0) " و ${Fa.digits(s.toInt())} ثانیه" else "") else "${Fa.digits(s.toInt())} ثانیه") + " مانده"
    }

    fun label(m: Model): String = when (m.state) {
        State.RUNNING -> m.session?.short ?: ""
        State.PAUSED -> "مکث"
        State.BREAK -> "استراحت"
        State.ENDED -> "جلسه تموم شد"
        State.IDLE -> ""
    }

    /** shown only when switched on, permitted, not hidden for this session, not over the app itself; in fullscreen only the
     *  «اپل» style stays, as its minimal circle (the others hide) */
    fun visible(m: Model, s: Settings, permitted: Boolean, appInFront: Boolean, fullscreen: Boolean): Boolean =
        s.island && permitted && m.state != State.IDLE && m.state != State.PAUSED && !m.hiddenForSession && !appInFront && (!fullscreen || s.style == "apple")

    /** battery: 1 s while visible with the screen on; 60 s with the screen off (state only); nothing when idle */
    fun tickMs(m: Model, visible: Boolean, screenOn: Boolean): Long? = when {
        m.state == State.IDLE -> null
        !screenOn -> 60_000L
        visible -> 1_000L
        else -> 60_000L
    }

    /** the foreground service runs only while there is something to show */
    fun serviceNeeded(m: Model, s: Settings, permitted: Boolean) = s.island && permitted && m.state != State.IDLE

    /** «اعلان زنده‌ی جلسه» (default on), «جزیره‌ی پویا» (default OFF), its position and size */
    data class Settings(val live: Boolean = true, val island: Boolean = false, val pos: String = "cutout", val size: String = "medium",
                        val style: String = "apple", val seconds: Boolean = true, val color: String = "subject") {
        fun encode(): String = "live=$live;island=$island;pos=$pos;size=$size;style=$style;seconds=$seconds;color=$color"
        companion object {
            /** «زیر دوربین» / چپ / راست / پایین (پایین: Now Bar style) */
            val POSITIONS = listOf("cutout", "left", "right", "bottom"); val SIZES = listOf("small", "medium")
            /** «اپل»، «سامسونگ / Now Bar»، «حلقه دوربین»، «مینیمال»، «شیشه‌ای»، «تراشه‌ی متریال» */
            val STYLES = listOf("apple", "samsung", "ring", "minimal", "glass", "chip")
            val COLORS = listOf("subject", "accent", "mono")
            fun decode(s: String?): Settings {
                if (s.isNullOrBlank()) return Settings()
                val m = s.split(';').mapNotNull { kv -> kv.split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] } }.toMap()
                return Settings(m["live"]?.toBooleanStrictOrNull() ?: true, m["island"]?.toBooleanStrictOrNull() ?: false,
                    m["pos"]?.takeIf { it in POSITIONS } ?: "cutout", m["size"]?.takeIf { it in SIZES } ?: "medium",
                    m["style"]?.takeIf { it in STYLES } ?: "apple", m["seconds"]?.toBooleanStrictOrNull() ?: true, m["color"]?.takeIf { it in COLORS } ?: "subject")
            }
        }
    }

    /* ------------------------------------------------------------------ Material 3 tokens used by every style */
    object M3 {
        /** shape: corner.full (capsules), extra-large 28dp (expanded card), small 8dp (chip) */
        const val CORNER_EXTRA_LARGE_DP = 28f
        const val CORNER_SMALL_DP = 8f
        /** motion: emphasized 500 ms (expand), emphasized-accelerate 200 ms (collapse), standard 300 ms (snap) */
        const val DUR_EMPHASIZED_MS = 500L
        const val DUR_EMPHASIZED_ACCEL_MS = 200L
        const val DUR_STANDARD_MS = 300L
        val EMPHASIZED_DECELERATE = floatArrayOf(0.05f, 0.7f, 0.1f, 1f)
        val EMPHASIZED_ACCELERATE = floatArrayOf(0.3f, 0f, 0.8f, 0.15f)
        val STANDARD = floatArrayOf(0.2f, 0f, 0f, 1f)
        /** accessibility: the touch target is at least 48dp tall (the window gets the extra margin) */
        const val MIN_TOUCH_DP = 48f
        fun touchMargin(shapeHDp: Float): Float = ((MIN_TOUCH_DP - shapeHDp) / 2f).coerceAtLeast(4f)
    }

    /* ------------------------------------------------------------------ the visual layer shared by every style */

    /** what a renderer draws: the state machine's state plus the short visual phases */
    enum class Phase { HIDDEN, STARTING, RUNNING, PAUSED, BREAK, LAST_MINUTE, ENDED }
    const val POP_MS = 600L

    /** [shownAt] = when the island appeared for this session (pop-in for [POP_MS]) */
    fun phase(m: Model, now: Long, shownAt: Long): Phase = when (m.state) {
        State.IDLE -> Phase.HIDDEN
        State.PAUSED -> Phase.PAUSED
        State.BREAK -> Phase.BREAK
        State.ENDED -> Phase.ENDED
        State.RUNNING -> when { now - shownAt in 0 until POP_MS -> Phase.STARTING; remainingMs(m, now) <= 60_000L -> Phase.LAST_MINUTE; else -> Phase.RUNNING }
    }

    /** opacity multiplier: paused = slow pulse (1.6 s), last minute = gentle attention pulse (1 s), else 1 */
    fun pulse(p: Phase, now: Long): Float = when (p) {
        Phase.PAUSED -> 0.55f + 0.45f * ((kotlin.math.cos(now % 1600 / 1600.0 * 2 * Math.PI) + 1) / 2).toFloat()
        Phase.LAST_MINUTE -> 0.8f + 0.2f * ((kotlin.math.cos(now % 1000 / 1000.0 * 2 * Math.PI) + 1) / 2).toFloat()
        else -> 1f
    }

    /** pop-in scale of STARTING (0.6 → 1 with a small overshoot) */
    fun popScale(p: Phase, now: Long, shownAt: Long): Float {
        if (p != Phase.STARTING) return 1f
        val x = ((now - shownAt).toFloat() / POP_MS).coerceIn(0f, 1f)
        return 0.6f + 0.4f * (1 - kotlin.math.exp(-6.0 * x) * kotlin.math.cos(9.0 * x)).toFloat()
    }

    const val BREAK_COLOR = 0xFF26A69A.toInt()
    const val DONE_COLOR = 0xFF2EAD62.toInt()
    /** the island's colour: subject / app accent / mono (white on dark, ink on light); break and ended have their own */
    fun color(p: Phase, mode: String, subject: Int, accent: Int, darkBg: Boolean): Int = when {
        p == Phase.BREAK -> BREAK_COLOR
        p == Phase.ENDED -> DONE_COLOR
        mode == "accent" -> accent
        mode == "mono" -> if (darkBg) 0xFFFFFFFF.toInt() else 0xFF1B1C22.toInt()
        else -> subject
    }

    /* ---- v13.1 contrast (the user: «۱۴:۳۴» dark grey on black for the grey «کار» subject): every island text / mark colour
     *  reaches 4.5:1 against its background — the subject colour is lightened (on dark) or darkened (on light) in HSL. */
    private fun lin(c: Int): Double { val v = c / 255.0; return if (v <= 0.03928) v / 12.92 else Math.pow((v + 0.055) / 1.055, 2.4) }
    fun luminance(argb: Int): Double = 0.2126 * lin((argb shr 16) and 0xFF) + 0.7152 * lin((argb shr 8) and 0xFF) + 0.0722 * lin(argb and 0xFF)
    fun contrast(a: Int, b: Int): Double { val x = luminance(a); val y = luminance(b); return (maxOf(x, y) + 0.05) / (minOf(x, y) + 0.05) }
    private fun toHsl(c: Int): FloatArray {
        val r = ((c shr 16) and 0xFF) / 255f; val g = ((c shr 8) and 0xFF) / 255f; val b = (c and 0xFF) / 255f
        val mx = maxOf(r, g, b); val mn = minOf(r, g, b); val l = (mx + mn) / 2; val d = mx - mn
        if (d == 0f) return floatArrayOf(0f, 0f, l)
        val s = if (l > 0.5f) d / (2 - mx - mn) else d / (mx + mn)
        val h = when (mx) { r -> ((g - b) / d + (if (g < b) 6 else 0)); g -> ((b - r) / d + 2); else -> ((r - g) / d + 4) } * 60f
        return floatArrayOf(h, s, l)
    }
    private fun fromHsl(h: Float, s: Float, l: Float): Int {
        val c = (1 - Math.abs(2 * l - 1)) * s; val x = c * (1 - Math.abs((h / 60f) % 2 - 1)); val m = l - c / 2
        val (r, g, b) = when { h < 60 -> Triple(c, x, 0f); h < 120 -> Triple(x, c, 0f); h < 180 -> Triple(0f, c, x); h < 240 -> Triple(0f, x, c); h < 300 -> Triple(x, 0f, c); else -> Triple(c, 0f, x) }
        fun ch(v: Float) = ((v + m) * 255).toInt().coerceIn(0, 255)
        return (0xFF shl 24) or (ch(r) shl 16) or (ch(g) shl 8) or ch(b)
    }
    /** [fg] moved in lightness (keeping its hue) until it has [min] contrast on [bg]; white / ink as the last resort */
    fun readable(fg: Int, bg: Int, min: Double = 4.5): Int {
        val opaque = fg or (0xFF shl 24)
        if (contrast(opaque, bg) >= min) return opaque
        val hsl = toHsl(opaque); val up = luminance(bg) < 0.4
        var l = hsl[2]
        repeat(40) {
            l = if (up) (l + 0.025f).coerceAtMost(1f) else (l - 0.025f).coerceAtLeast(0f)
            val c = fromHsl(hsl[0], hsl[1], l)
            if (contrast(c, bg) >= min) return c
        }
        return if (up) 0xFFFFFFFF.toInt() else 0xFF111111.toInt()
    }
    /** a background colour on which WHITE text reaches 4.5:1 (colorized notification, filled buttons) */
    fun onWhite(c: Int): Int = readable(c, 0xFFFFFFFF.toInt())
    /** the island background of [style] (dark / light), the surface its texts are measured against */
    fun background(style: String, dark: Boolean): Int = when (style) {
        "samsung" -> if (dark) 0xFF2B2C30.toInt() else 0xFFF2F3F5.toInt()
        "chip" -> if (dark) 0xFF2B2D33.toInt() else 0xFFF1F1F6.toInt()
        "glass" -> if (dark) 0xFF1E1E22.toInt() else 0xFFF4F4F6.toInt()
        else -> 0xFF000000.toInt()   // apple, ring (backing), minimal (over the dark status bar)
    }
    /** the island colour of [p] made readable on [bg] */
    fun textColor(p: Phase, mode: String, subject: Int, accent: Int, bg: Int): Int =
        readable(color(p, mode, subject, accent, luminance(bg) < 0.4), bg)

    /** the time text; [seconds] off → whole minutes «۱۳ دقیقه» (updated once a minute) */
    fun timeText(ms: Long, seconds: Boolean): String = if (seconds) timeText(ms)
        else "${Fa.digits(((ms.coerceAtLeast(0) + 59_999) / 60_000).toInt())} دقیقه"

    /** px geometry of one device (from DisplayCutout / insets) */
    data class Screen(val w: Int, val h: Int, val density: Float, val statusTop: Int, val navBottom: Int,
                      val cutoutLeft: Int = -1, val cutoutTop: Int = -1, val cutoutRight: Int = -1, val cutoutBottom: Int = -1) {
        val hasCutout get() = cutoutRight > cutoutLeft && cutoutBottom > cutoutTop
        val cutoutCx get() = if (hasCutout) (cutoutLeft + cutoutRight) / 2f else w / 2f
        val cutoutCy get() = if (hasCutout) (cutoutTop + cutoutBottom) / 2f else statusTop / 2f
        val cutoutD get() = if (hasCutout) maxOf(cutoutRight - cutoutLeft, cutoutBottom - cutoutTop).toFloat() else 10f * density
    }

    /** collapsed size (px) of [style]: [timeW] / [labelW] are the measured text widths in px */
    fun collapsedSize(style: String, size: String, scr: Screen, timeW: Float, labelW: Float, minimal: Boolean): Pair<Float, Float> {
        val d = scr.density; val small = size == "small"
        val h = (if (small) 30f else 36f) * d
        return when (style) {
            "apple" -> if (minimal) (h * 0.8f) to (h * 0.8f)
                // a capsule around the camera: dot · camera gap · time, never wider than 42 % of the screen (status icons)
                else minOf(scr.w * 0.42f, 12 * d + 8 * d + 10 * d + maxOf(scr.cutoutD + 12 * d, 24 * d) + timeW + 14 * d) to maxOf(h, scr.cutoutD + 10 * d)
            "samsung" -> minOf(scr.w - 32 * d, maxOf(200 * d, 16 * d + 28 * d + labelW + 12 * d + timeW + 16 * d)) to (h + 12 * d)
            "ring" -> (scr.cutoutD + 12 * d + 6 * d + timeW + 8 * d) to (scr.cutoutD + 12 * d)
            "minimal" -> scr.w.toFloat() to (3 * d)
            "chip" -> minOf(scr.w * 0.5f, 12 * d + 18 * d + labelW + 12 * d + timeW + 12 * d) to (32 * d)   // M3 assist chip: 32dp, 8dp corners
            else -> minOf(scr.w * 0.5f, 12 * d + 8 * d + 8 * d + labelW + 12 * d + timeW + 14 * d) to h   // glass
        }
    }

    /** top-left (px) of the collapsed island: on the camera (apple / ring), under the status bar, at the bottom (Now Bar),
     *  or along the top edge (minimal) — always inside the safe insets */
    fun origin(style: String, pos: String, scr: Screen, w: Float, h: Float): Pair<Float, Float> {
        val d = scr.density
        val cx = when (pos) { "left" -> 16 * d + w / 2; "right" -> scr.w - 16 * d - w / 2; else -> scr.cutoutCx }
        val x = when (style) {
            "minimal" -> 0f
            "ring" -> scr.cutoutCx - (scr.cutoutD + 12 * d) / 2       // the ring is centred on the camera, the time to its right
            else -> cx - w / 2
        }.coerceIn(0f, (scr.w - w).coerceAtLeast(0f))
        val y = when {
            style == "minimal" -> 0f
            style == "ring" -> scr.cutoutCy - h / 2
            style == "apple" && pos == "cutout" && scr.hasCutout -> scr.cutoutCy - h / 2
            pos == "bottom" || (style == "samsung" && pos == "bottom") -> scr.h - scr.navBottom - h - 16 * d
            else -> scr.statusTop + 4 * d
        }.coerceIn(0f, (scr.h - scr.navBottom - h).coerceAtLeast(0f))
        return x to y
    }

    /* ---- v13.1 gestures (the user: «چند بار باید بزنم تا باز شود») */
    enum class Gesture { TAP, SWIPE_UP, SWIPE_SIDE, DRAG_END, NONE }
    const val AUTO_COLLAPSE_MS = 6_000L
    /** the decision on ACTION_UP from the movement in dp: a long-press drag ends a drag (never expands), a short upward fling
     *  collapses / hides, a long sideways one hides, an UP within the touch slop is a TAP (also while the shape is morphing) */
    fun gesture(dxDp: Float, dyDp: Float, slopDp: Float, expanded: Boolean, dragging: Boolean): Gesture = when {
        dragging -> Gesture.DRAG_END
        dyDp < -24f && kotlin.math.abs(dyDp) > kotlin.math.abs(dxDp) -> Gesture.SWIPE_UP
        !expanded && kotlin.math.abs(dxDp) > 70f && kotlin.math.abs(dxDp) > kotlin.math.abs(dyDp) * 2 -> Gesture.SWIPE_SIDE
        kotlin.math.abs(dxDp) <= slopDp * 1.5f && kotlin.math.abs(dyDp) <= slopDp * 1.5f -> Gesture.TAP
        else -> Gesture.NONE
    }
    /** invisible touch height (dp) under a collapsed pill of [pillDp] with [marginDp] around it: ≥ 48dp target + 12dp below */
    fun hitBelowDp(pillDp: Float, marginDp: Float): Float = (M3.MIN_TOUCH_DP - (pillDp + 2 * marginDp)).coerceAtLeast(0f) + 12f

    /** the short subject for the pill: «فارسی دوازدهم درس ۱۶» → «فارسی ۱۲» (≤ 12 characters) */
    fun shortSubject(name: String): String {
        val head = name.substringBefore(" درس").substringBefore('،').trim()
        val g = head.replace("دوازدهم", "۱۲").replace("یازدهم", "۱۱").replace("دهم", "۱۰").trim()
        return if (g.length <= 12) g else g.substringBefore(' ').take(12)
    }
}
