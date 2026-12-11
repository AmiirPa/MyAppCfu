package ir.konkur.planner.focus

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Chronometer
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import ir.konkur.engine.Fa
import ir.konkur.engine.GuardRules
import ir.konkur.planner.R
import ir.konkur.planner.art.Col

/**
 * v7 full-screen block screen (RTL): current block, a big countdown to the next break, one kind line (or the تند
 * line when he chose it), «برگرد سر درس», and the exits the rules allow: «۵ دقیقه آزاد» (limited per day) and, in
 * strict mode, a 30-second hold to exit. «قفل سخت» shows no exit at all. Plain Views so it is also rendered to PNG in tests.
 */
class BlockScreen(
    ctx: Context,
    val dark: Boolean,
    title: String,
    what: String,
    breakAt: Long?,
    line: String,
    exits: GuardRules.Exits,
    private val onBack: () -> Unit,
    private val onFreePass: () -> Unit,
    private val onExit: () -> Unit,
    nowMs: Long = System.currentTimeMillis()
) : FrameLayout(ctx) {
    private val dp = resources.displayMetrics.density
    val bg = if (dark) 0xFF0F1426.toInt() else 0xFFF4F1EA.toInt()
    val fg = if (dark) 0xFFF3F4F8.toInt() else 0xFF16181F.toInt()
    val fg2 = Col.readable(if (dark) 0xFFB9C0D4.toInt() else 0xFF4A4F5C.toInt(), bg, 4.6)
    val accent = Col.readable(if (dark) 0xFF9AA8FF.toInt() else 0xFF3C4BC8.toInt(), bg, 4.6)
    private val btnBg = if (dark) 0xFF9AA8FF.toInt() else 0xFF3C4BC8.toInt()
    private val btnFg = Col.readable(if (dark) 0xFF0E1220.toInt() else 0xFFFFFFFF.toInt(), btnBg, 4.6)
    // integration: the app's own Persian font (its «ظاهر»), else Vazirmatn — never the phone font
    private val bold = runCatching { ir.konkur.planner.bridge.PlannerSync.appTypeface(ctx, 2) }.getOrNull()
        ?: runCatching { resources.getFont(R.font.kp_vazirmatn_bold) }.getOrDefault(Typeface.DEFAULT_BOLD)
    private val reg = runCatching { ir.konkur.planner.bridge.PlannerSync.appTypeface(ctx, 0) }.getOrNull()
        ?: runCatching { resources.getFont(R.font.vazirmatn_regular) }.getOrDefault(Typeface.DEFAULT)
    private val h = Handler(Looper.getMainLooper())

    private fun tv(t: String, size: Float, color: Int, b: Boolean = false, top: Int = 0) = TextView(context).apply {
        text = "\u200F" + Fa.digits(t).replace(" · ", "، "); textSize = size; setTextColor(color); typeface = if (b) bold else reg
        gravity = Gravity.CENTER; textDirection = View.TEXT_DIRECTION_RTL; setPadding(0, (top * dp).toInt(), 0, 0)
        maxLines = 2
    }
    private fun pill(t: String, fill: Int, text: Int, stroke: Int? = null) = TextView(context).apply {
        this.text = "\u200F" + Fa.digits(t).replace(" · ", "، "); textSize = 16f; typeface = bold; gravity = Gravity.CENTER; setTextColor(text)
        background = GradientDrawable().apply { cornerRadius = 28 * dp; setColor(fill); stroke?.let { setStroke((1.5f * dp).toInt(), it) } }
        setPadding((20 * dp).toInt(), (14 * dp).toInt(), (20 * dp).toInt(), (14 * dp).toInt())
        isClickable = true; isFocusable = true
    }

    init {
        setBackgroundColor(bg)
        layoutDirection = View.LAYOUT_DIRECTION_RTL
        val col = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding((28 * dp).toInt(), (40 * dp).toInt(), (28 * dp).toInt(), (40 * dp).toInt())
        }
        // shield badge
        col.addView(FrameLayout(context).apply {
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Col.mix(bg, accent, 0.16f)) }
            addView(android.widget.ImageView(context).apply {
                setImageResource(R.drawable.nv_ic_shield); setColorFilter(accent)
                val p = (14 * dp).toInt(); setPadding(p, p, p, p)
            }, LayoutParams((72 * dp).toInt(), (72 * dp).toInt()))
        }, LinearLayout.LayoutParams((72 * dp).toInt(), (72 * dp).toInt()).apply { gravity = Gravity.CENTER_HORIZONTAL })
        col.addView(tv("الان وقت درسه", 15f, fg2, top = 18))
        col.addView(tv(title, 22f, fg, b = true, top = 6))
        if (breakAt != null && breakAt > nowMs) {
            col.addView(tv("تا استراحت", 13.5f, fg2, top = 22))
            col.addView(Chronometer(context).apply {
                base = SystemClock.elapsedRealtime() + (breakAt - nowMs); isCountDown = true; textSize = 52f; typeface = bold
                setTextColor(accent); gravity = Gravity.CENTER; layoutDirection = View.LAYOUT_DIRECTION_LTR
                start()
            }, LinearLayout.LayoutParams(-2, -2).apply { gravity = Gravity.CENTER_HORIZONTAL })
        }
        col.addView(tv(line, 16f, fg, top = 22))
        col.addView(tv("$what در زمان درس بسته‌ست", 12.5f, fg2, top = 10))
        col.addView(pill("برگرد سر درس", btnBg, btnFg).apply { setOnClickListener { onBack() } },
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = (30 * dp).toInt() })
        if (exits.freePass) col.addView(pill("۵ دقیقه آزاد · ${Fa.digits(exits.freePassLeft)} بار مونده امروز", Col.mix(bg, fg, 0.06f), fg)
            .apply { setOnClickListener { onFreePass() } }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = (12 * dp).toInt() })
        if (exits.exitButton) {
            if (exits.holdSeconds > 0) col.addView(holdButton(exits.holdSeconds), LinearLayout.LayoutParams(-1, -2).apply { topMargin = (12 * dp).toInt() })
            else col.addView(pill("خروج", bg, fg2, stroke = fg2).apply { setOnClickListener { onExit() } }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = (12 * dp).toInt() })
        }
        addView(col, LayoutParams(-1, -1).apply { gravity = Gravity.CENTER })
    }

    /** strict exit: keep the finger down for [sec] seconds; lifting resets */
    @SuppressLint("ClickableViewAccessibility")
    private fun holdButton(sec: Int): View {
        val box = FrameLayout(context)
        val label = pill("برای خروج ${Fa.digits(sec)} ثانیه نگه دار", bg, fg2, stroke = fg2)
        val bar = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply { max = sec * 10; progress = 0; alpha = 0.35f
            progressTintList = android.content.res.ColorStateList.valueOf(accent) }
        box.addView(bar, LayoutParams(-1, -1)); box.addView(label, LayoutParams(-1, -2))
        var down = 0L
        val tick = object : Runnable {
            override fun run() {
                val el = SystemClock.uptimeMillis() - down
                bar.progress = (el / 100).toInt()
                val left = (sec - el / 1000).coerceAtLeast(0)
                label.text = "\u200F" + Fa.digits("نگه دار · $left ثانیه")
                if (el >= sec * 1000L) onExit() else h.postDelayed(this, 100)
            }
        }
        label.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { down = SystemClock.uptimeMillis(); h.post(tick) }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { h.removeCallbacks(tick); bar.progress = 0
                    label.text = "\u200F" + Fa.digits("برای خروج $sec ثانیه نگه دار") }
            }
            true
        }
        return box
    }

    override fun onDetachedFromWindow() { h.removeCallbacksAndMessages(null); super.onDetachedFromWindow() }
}
