package ir.konkur.planner.notify

/**
 * v13 (the user, One UI shot 1796580319831: «شروع سمت راست باشه … توقف قرمز»): session notification buttons for an RTL reader —
 * the primary action on the RIGHT, the neutral one in the middle, «توقف» (stop / pause) on the LEFT and red.
 * The shade lays the action row out in the SYSTEM's direction (an English-language phone = left→right, so the first action
 * added is on the left; a Persian-language phone mirrors it). [addOrder] returns the order to add them in so the visual order
 * is always [primary | neutral | stop] from right to left. Pure (ActionOrderTest).
 */
object ActionOrder {
    const val GREEN = 0xFF2E7D32.toInt()   // ≥ 4.5:1 on white, ≥ 3:1 on the dark shade
    const val RED = 0xFFE53935.toInt()     // contrast-checked ≥ 3:1 on both shade backgrounds (bold button text)
    private val STOP = setOf("pause_custom", "pause15", "pause30", "stop", "missed")

    enum class Tone { PRIMARY, NEUTRAL, STOP }
    fun tone(a: NotifCard.Act): Tone = when { a.primary -> Tone.PRIMARY; a.what in STOP -> Tone.STOP; else -> Tone.NEUTRAL }
    /** text colour of the button title, null = the system default */
    fun color(a: NotifCard.Act): Int? = when (tone(a)) { Tone.PRIMARY -> GREEN; Tone.STOP -> RED; else -> null }
    /** label shown on the button («▶ شروع» for the primary start) */
    fun label(a: NotifCard.Act): String = if (a.primary && a.what == "start") "▶ ${a.label}" else a.label

    /** visual order right → left */
    fun visual(acts: List<NotifCard.Act>): List<NotifCard.Act> = acts.sortedBy { tone(it).ordinal }
    /** the order to call addAction in: the system draws the first one on its START side */
    fun addOrder(acts: List<NotifCard.Act>, systemRtl: Boolean): List<NotifCard.Act> = visual(acts).let { if (systemRtl) it else it.reversed() }
}

/**
 * v13 session text (the user: «فارسی دوازدهم درس ۱۶ | از ۲۱:۳۵ تا ۲۱:۵۷»): collapsed body = subject + lesson, « | », the clock range;
 * bidi-safe (each segment starts with an RLM, each clock is an FSI…PDI isolate, so «|», digits and «:» never reorder);
 * pages / question numbers go to the second (expanded) line «ص ۱۰–۱۳ · سؤال‌های ۲ و ۳». On narrow screens (< 360dp or font
 * scale > 1.15) the short variant drops «از» and writes the grade as a number. Title: «وقت شروع جلسه». Pure (ActionOrderTest).
 */
object SessionText {
    const val RLM = '\u200F'; const val FSI = '\u2068'; const val PDI = '\u2069'
    const val TITLE = "وقت شروع جلسه"
    private val HEAD = Regex("^(.*?درس\\s*[0-9۰-۹]+)(.*)$")
    private val ISO = Regex("[\u2066-\u2069\u200E\u200F]")
    fun clean(s: String) = s.replace(ISO, "").replace('\u00A0', ' ').replace(Regex("\\s{2,}"), " ").trim()
    fun narrow(screenWidthDp: Int, fontScale: Float) = screenWidthDp < 360 || fontScale > 1.15f
    private fun shortGrade(s: String) = s.replace("دوازدهم", "۱۲").replace("یازدهم", "۱۱").replace("دهم", "۱۰")
    /** subject + lesson part of a phrase, and the rest (pages / questions) */
    fun split(name: String): Pair<String, String> {
        val n = clean(name); val m = HEAD.find(n) ?: return n to ""
        return m.groupValues[1].trim() to m.groupValues[2].trim().trim('،', '·', ' ')
    }
    private fun clocks(range: String?): Pair<String, String>? {
        val r = clean(range ?: return null); val i = r.indexOf("تا"); if (i < 0) return null
        return r.substring(0, i).trim() to r.substring(i + 2).trim()
    }
    /** the collapsed line */
    fun body(name: String, range: String?, narrow: Boolean = false): String {
        val (head, _) = split(name)
        val h = if (narrow) shortGrade(head) else head
        val c = clocks(range) ?: return "$RLM$h"
        val from = if (narrow) "" else "از "
        return "$RLM$h $RLM| $RLM$from$FSI${c.first}$PDI تا $FSI${c.second}$PDI"
    }
    /** the expanded second line: «ص ۱۰–۱۳ · سؤال‌های ۲ و ۳» (null when the phrase has no amount) */
    fun detail(name: String, extra: String? = null): String? {
        val rest = split(name).second
        val pages = Regex("(?:از )?صفحه‌ی ([0-9۰-۹]+)(?: تا ([0-9۰-۹]+))?").find(rest)?.let { m -> "ص " + m.groupValues[1] + (m.groupValues[2].takeIf { it.isNotEmpty() }?.let { "–$it" } ?: "") }
        val qs = Regex("سؤال(?:‌های)? [0-9۰-۹، و]+(?: تا [0-9۰-۹]+)?").find(rest)?.value?.trim()
        val other = if (pages == null && qs == null) rest.takeIf { it.isNotBlank() } else null
        return listOfNotNull(pages, qs, other, extra?.takeIf { it.isNotBlank() }).joinToString(" · ").takeIf { it.isNotBlank() }?.let { RLM + clean(it) }
    }
    /** v15.1 (D): the clock range stays its OWN part ([NotifLines.Lines.range]) — never inside the ellipsized name line */
    fun start(l: NotifLines.Lines, narrow: Boolean = false): NotifLines.Lines {
        val (head, _) = split(l.name)
        return NotifLines.Lines(TITLE, RLM + (if (narrow) shortGrade(head) else head), l.range,
            listOfNotNull(detail(l.name, l.details.firstOrNull())) + l.details.drop(1))
    }
}
