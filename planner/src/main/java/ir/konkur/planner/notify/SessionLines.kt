package ir.konkur.planner.notify

import ir.konkur.engine.Fa

/**
 * v13.1 (the user 23:01–23:16: «در حال مطالعه13:50», «بعدی: … از صفحه‌ی ۱۰ تا ۱۳، از ۱۶:۰۰» at 23:15 although the next session is
 * tomorrow 06:20, left-aligned lines on an English phone). ONE pure formatter for the session lines of every surface:
 *  • every line starts with RLM (U+200F) so it right-aligns whatever the phone language; clocks are LRI…PDI isolated;
 *  • Persian digits only, single spaces;
 *  • the time and the pages never share one «از … تا …» sentence: «ساعت ۰۶:۲۰ تا ۰۶:۴۰», «ص ۱۰–۱۳»;
 *  • the next session is the first one with an ABSOLUTE start after now (day + minute), labelled «فردا» / weekday.
 * Unit-tested: V131SessionLinesTest.
 */
object SessionLines {
    const val RLM = '\u200F'; const val LRI = '\u2066'; const val PDI = '\u2069'
    private val WEEK = listOf("دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه", "یکشنبه")

    /** RLM at the start of every line, Persian digits, no double spaces */
    fun rtl(s: String): String {
        val t = Fa.digits(s).replace('\u00A0', ' ').replace(Regex(" {2,}"), " ").trim()
        return t.split('\n').joinToString("\n") { l -> if (l.startsWith(RLM)) l else RLM + l }
    }
    fun clock(m: Int): String = Fa.FSI + Fa.digits("%02d:%02d".format((m / 60) % 24, m % 60)) + PDI
    fun timeLine(start: Int, end: Int) = "ساعت ${clock(start)} تا ${clock(end)}"

    /** «فلان درس ۱ از صفحه‌ی ۱۰ تا ۱۳» → «فلان · درس ۱ · ص ۱۰–۱۳» (pages compact; never mixed with a clock) */
    fun compact(phrase: String): String {
        var s = phrase.replace('\u00A0', ' ')
        s = s.replace(Regex("\\s*،?\\s*از\\s+صفحه(?:‌ی|ی|ٔ)?\\s+([0-9۰-۹]+)\\s+تا\\s+([0-9۰-۹]+)")) { m -> " · ص ${m.groupValues[1]}–${m.groupValues[2]}" }
        s = s.replace(Regex("\\s+درس\\s+([0-9۰-۹]+)")) { m -> " · درس ${m.groupValues[1]}" }
        s = s.replace("کار سبک مرور سبک درس فردا", "مرور سبک درس فردا").replace("کار سبک ورق زدن درس فردا", "مرور سبک درس فردا").replace("ورق زدن درس فردا", "مرور سبک درس فردا")
        return Fa.digits(s).replace(Regex(" {2,}"), " ").replace(Regex("^ · "), "").trim()
    }

    /** «» today, «فردا», else the weekday */
    fun dayLabel(nowDay: Long, day: Long): String = when (day - nowDay) {
        0L -> ""; 1L -> "فردا"
        else -> WEEK[java.time.LocalDate.ofEpochDay(day).dayOfWeek.value - 1]
    }

    data class Slot(val id: Long, val day: Long, val start: Int, val end: Int)
    /** the first session whose absolute start is after max(now, [after] on the same day) — any later day too */
    fun pickNext(slots: List<Slot>, nowDay: Long, nowMin: Int, excludeId: Long? = null, afterMin: Int? = null): Slot? {
        val from = maxOf(nowMin, afterMin ?: 0)
        return slots.filter { it.id != excludeId && (it.day > nowDay || (it.day == nowDay && it.start >= from)) }
            .minWithOrNull(compareBy({ it.day }, { it.start }))
    }

    /** «بعدی · فردا ساعت ۰۶:۲۰ — ریاضی و آمار دهم · درس ۱ · ص ۱۰–۱۳» */
    fun next(nowDay: Long, s: Slot, phrase: String): String {
        val d = dayLabel(nowDay, s.day)
        return "بعدی · ${if (d.isEmpty()) "" else "$d "}ساعت ${clock(s.start)} — ${compact(phrase)}"
    }

    /** «در حال مطالعه · ۱۳ دقیقه مانده» (the Live Update title; re-posted each minute) */
    fun runningTitle(remainingMs: Long): String {
        val m = ((remainingMs.coerceAtLeast(0) + 59_999) / 60_000).toInt()
        return "در حال مطالعه · ${Fa.digits(m)} دقیقه مانده"
    }

    /** tomorrow-ready body: «مرور سبک درس فردا | از ۰۶:۲۰ تا ۰۶:۴۰» (the user's session format; no pages in it) */
    fun tomorrow(phrase: String, start: Int, end: Int): String = "${compact(phrase).substringBefore(" · ص ")} | از ${clock(start)} تا ${clock(end)}"
    /** collapsed form: the name only up to a word boundary (no mid-word cut) + the start clock */
    fun tomorrowShort(phrase: String, start: Int, max: Int = 26): String {
        val n = compact(phrase).substringBefore(" · ص ")
        val cut = if (n.length <= max) n else n.take(max).substringBeforeLast(' ').ifBlank { n.take(max) } + "…"
        return "$cut | ${clock(start)}"
    }
}
