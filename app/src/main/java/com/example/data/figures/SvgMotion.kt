package com.example.data.figures

import kotlin.math.abs

/**
 * قاعدهٔ حرکت شکل‌های SVG درس (pure Kotlin؛ در تست واحد هم اجرا می‌شود).
 *
 * هیچ حلقهٔ بی‌پایانی خودبه‌خود پخش نمی‌شود:
 *  - انیمیشن حلقه‌ای (repeatCount="indefinite" یا بیش از ۱ بار) ایستا کشیده می‌شود:
 *    جابه‌جایی‌ها (x/y/cx/cy/…، translate/rotate) فقط با لمس کاربر یک قدم جلو می‌روند؛
 *    چشمک/تپش (opacity، r، width، stroke-width …) روی «کامل‌ترین» حالت ثابت می‌ماند؛ خط‌کشی (dashoffset) کامل.
 *  - قاب نشانگر خالی/کم‌رنگی که فقط دور ردیف‌ها می‌چرخید ([isOverlay]) تا لمس اول پنهان است.
 *  - انیمیشن یک‌باره (بدون تکرار) یک بار هنگام باز شدن پخش می‌شود (با «کاهش حرکت» حالت پایانی).
 */
object SvgMotion {
    private val positional = setOf("x", "y", "cx", "cy", "x1", "y1", "x2", "y2")
    private val fullest = setOf("opacity", "fill-opacity", "stroke-opacity", "r", "rx", "ry", "width", "height", "stroke-width")

    fun isAnim(n: MiniSvg.Node): Boolean = n.tag == "animate" || n.tag == "animateTransform"

    fun isLoop(a: MiniSvg.Node): Boolean {
        val rc = a.attr("repeatCount") ?: return false
        return rc == "indefinite" || (rc.toFloatOrNull() ?: 1f) > 1f
    }

    fun isPositional(a: MiniSvg.Node): Boolean = when (a.tag) {
        "animate" -> a.attr("attributeName") in positional
        "animateTransform" -> (a.attr("type") ?: "translate") in setOf("translate", "rotate")
        else -> false
    }

    /** تعداد قدم‌های یک چرخه (مقدار آخرِ برابر با اول تکراری است و شمرده نمی‌شود). */
    fun cycleLength(values: List<Any>): Int {
        if (values.size <= 1) return values.size.coerceAtLeast(1)
        return if (values.first() == values.last()) values.size - 1 else values.size
    }

    /** مقدار ایستای یک انیمیشن حلقه‌ای عددی در قدم [step] (‎-1 = پیش از اولین لمس). */
    fun loopValue(name: String, values: List<Float>, step: Int): Float {
        if (values.isEmpty()) return 0f
        return when {
            name in positional -> values[step.coerceAtLeast(0) % cycleLength(values)]
            name in fullest -> values.max()
            name == "stroke-dashoffset" -> values.minBy { abs(it) }
            else -> values.last()
        }
    }

    fun hasPositionalLoop(n: MiniSvg.Node): Boolean = n.children.any { isAnim(it) && isLoop(it) && isPositional(it) }

    /** قاب/لکهٔ نشانگری که فقط جابه‌جا می‌شد: بی‌پرشدگی یا نیمه‌شفاف. */
    fun isOverlay(n: MiniSvg.Node): Boolean {
        if (!hasPositionalLoop(n)) return false
        if (n.tag !in setOf("rect", "circle", "ellipse", "g")) return false
        val fill = n.attr("fill")
        val fo = n.attr("fill-opacity")?.toFloatOrNull() ?: 1f
        val op = n.attr("opacity")?.toFloatOrNull() ?: 1f
        return fill == "none" || fo < 0.5f || op < 0.5f
    }

    fun countPositionalLoops(n: MiniSvg.Node): Int = (if (hasPositionalLoop(n)) 1 else 0) + n.children.sumOf { countPositionalLoops(it) }

    /** پایان آخرین انیمیشن یک‌باره (ثانیه)؛ ۰ یعنی چیزی برای پخش یک‌باره نیست. */
    fun finiteEndSec(n: MiniSvg.Node): Float {
        var end = 0f
        if (isAnim(n) && !isLoop(n)) {
            val begin = MiniSvg.parseDurationSec(n.attr("begin") ?: "0")
            val dur = MiniSvg.parseDurationSec(n.attr("dur"))
            val rc = n.attr("repeatCount")?.toFloatOrNull() ?: 1f
            end = begin + dur * rc
        }
        for (c in n.children) end = maxOf(end, finiteEndSec(c))
        return end
    }

    /** اندازهٔ قلمی که بیشتر نوشته‌های شکل دست‌کم به آن اندازه‌اند (صدک ۲۵)، یا null وقتی متنی نیست. */
    fun readingFontSize(root: MiniSvg.Node): Float? {
        val sizes = ArrayList<Float>()
        fun walk(n: MiniSvg.Node, inherited: Float) {
            val fs = n.attr("font-size")?.let { MiniSvg.parseLength(it) } ?: inherited
            if (n.tag == "text" && n.text.isNotBlank()) sizes.add(fs)
            for (c in n.children) walk(c, fs)
        }
        walk(root, 16f)
        if (sizes.isEmpty()) return null
        sizes.sort()
        return sizes[(sizes.size / 4).coerceIn(0, sizes.lastIndex)]
    }

    /**
     * نشانه‌های حرکت روی «ـ» تنها (مثل «ـَتْ»، «ـْتَ») حرکتِ حرفِ پیشین است که در شکل دیده نمی‌شود و
     * روی خط کشیده بی‌معنا می‌نشیند؛ فقط در نمایش برداشته می‌شود تا شناسه روشن باشد («ـتْ»، «ـتَ»).
     */
    fun cleanTatweelMarks(s: String): String {
        if (s.indexOf('\u0640') < 0) return s
        val sb = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val ch = s[i]
            sb.append(ch)
            i++
            if (ch == '\u0640') {
                var k = sb.length - 2
                while (k >= 0 && (isMark(sb[k]) || sb[k] == '\u0640')) k--
                val bare = k < 0 || !isArabicLetter(sb[k])
                // فقط وقتی پس از نشانه‌ها حرفی می‌آید (نشانه مال حرف پیشینِ نادیده است)؛ «ـُ» تنها خودِ شناسه است و می‌ماند
                var j = i
                while (j < s.length && isMark(s[j])) j++
                if (bare && j > i && j < s.length && isArabicLetter(s[j])) i = j
            }
        }
        return sb.toString()
    }

    private fun isMark(c: Char): Boolean = c in '\u064B'..'\u065F' || c == '\u0670'
    private fun isArabicLetter(c: Char): Boolean = (c in '\u0621'..'\u064A') || (c in '\u0671'..'\u06D3') || c in '\u06FA'..'\u06FF'
}
