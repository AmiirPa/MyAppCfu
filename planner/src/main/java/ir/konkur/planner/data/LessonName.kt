package ir.konkur.planner.data

import ir.konkur.engine.Fa
import ir.konkur.engine.Portion

/**
 * MyAppCfu 2026-12-11 (the user's notification «اقتصاد دهم درس ۱ و ۵ تست» — which lesson is that?): every place the planner
 * names a lesson says its real title, «درس ۱: کسب و کار و کارآفرینی», not the bare number.
 *
 * The title is the host app's own lesson name (its «دروس» tab, through [hostTitle], installed by the planner bridge) when
 * the lesson is linked there, else the textbook title the engine wrote into the portion («اقتصاد — درس ۱: کسب و کار و
 * کارآفرینی — مطالعه»). Pure (unit-tested in LessonNameTest).
 */
object LessonName {
    /** the host's title of the lesson a portion teaches (null = no host / not linked); set by PlannerSync */
    @Volatile var hostTitle: ((Portion) -> String?)? = null

    private val IN_TITLE = Regex("درس\\s*[0-9۰-۹]+\\s*[:：]\\s*([^—·(\\[]+)")
    private val LEAD = Regex("^\\s*(?:درس\\s*[0-9۰-۹]+|[0-9۰-۹]+)\\s*[:：.\\-–—]\\s*")
    const val MAX = 48

    /** «کسب و کار و کارآفرینی» from a portion title, null when the title names no lesson */
    fun fromTitle(title: String): String? = IN_TITLE.find(Fa.text(title))?.groupValues?.get(1)?.let { clean(it) }?.takeIf { it.length >= 2 }

    /** the host's name without a leading «درس ۱:» and with one space between words */
    fun clean(s: String): String {
        var t = s.replace('\u00A0', ' ')
        // the host's «درس ۱ دین ۱ (دهم): هدف زندگی» → «هدف زندگی»
        val colon = t.indexOfFirst { it == ':' || it == '：' }
        if (colon > 0 && t.substring(0, colon).contains("درس")) t = t.substring(colon + 1)
        t = t.replace(LEAD, "").replace(Regex("\\s*[(（][^)）]*[)）]"), "")
        return t.replace(Regex("\\s+"), " ").trim().trimEnd('،', '.', ':', '-', '—').trim()
    }

    /** the lesson's title (host first, then the textbook), null when unknown */
    fun of(p: Portion): String? {
        if (p.lessonN == null) return null
        val host = runCatching { hostTitle?.invoke(p) }.getOrNull()?.let { clean(it) }?.takeIf { it.length in 2..MAX }
        return host ?: fromTitle(p.title)?.takeIf { it.length <= MAX }
    }

    /** « درس ۱: کسب و کار و کارآفرینی» (leading space), « درس ۱» when the title is unknown, "" without a lesson */
    fun label(p: Portion): String {
        val n = p.lessonN ?: return ""
        val t = of(p)
        return " درس ${Fa.digits(n)}" + (t?.let { ": $it" } ?: "")
    }
}
