package ir.konkur.planner.data

import ir.konkur.engine.Fa
import ir.konkur.engine.Portion
import ir.konkur.engine.TaskKind

/**
 * Short, clean lines for notifications, widgets and compact cards: no parentheses, no teacher / course names,
 * built from the structured portion fields. Engine v3 short texts are preferred when present (see EngineBridge).
 */
object ShortText {
    private val parens = Regex("\\s*[(\\[（][^)\\]）]*[)\\]）]")
    private val quotes = Regex("[«»\"]")
    private val dashTail = Regex("\\s+[—–-]\\s+.*$")

    fun clean(s: String?): String = Fa.text((s ?: "").replace(parens, "").replace(quotes, "").replace(Regex("\\s{2,}"), " ").trim())

    private fun lesson(p: Portion) = p.lessonN?.let { " درس ${Fa.digits(it)}" } ?: ""

    fun portion(p: Portion): String {
        EngineShort.title(p)?.let { return clean(it) }
        val l = lesson(p)
        return when (p.kind) {
            TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER -> "خواندن$l" + pages(p)
            TaskKind.VIDEO -> "فیلم آموزشی$l"
            TaskKind.PREREQ -> "پایه:" + " " + clean(p.title).replace(dashTail, "").take(28)
            TaskKind.TEST_TALIFI, TaskKind.TEST_KONKUR -> (p.tests?.let { "${Fa.digits(it)} تست" } ?: "تست") + (if (p.kind == TaskKind.TEST_KONKUR) " کنکور" else "") + l
            TaskKind.ANALYSIS -> "تحلیل تست‌ها"
            TaskKind.REVIEW -> "مرور$l"
            TaskKind.TASHRIHI -> "تشریحی$l"
            else -> p.kind.fa
        }
    }

    private fun pages(p: Portion): String {
        val a = p.pages.firstOrNull() ?: p.pageFrom ?: return ""
        val b = p.pages.lastOrNull() ?: p.pageTo ?: a
        return if (a == b) " ص ${Fa.digits(a)}" else " ص ${Fa.digits(a)} تا ${Fa.digits(b)}"
    }

    /** one line for a whole block: «مرور درس ۱ و ۲ · خواندن درس ۳ · ۱۵ تست» */
    fun block(ps: List<Portion>, max: Int = 3): String {
        EngineShort.detail(ps)?.let { return clean(it) }
        return ps.map { portion(it) }.distinct().take(max).joinToString(" · ")
    }
}

/** Hook for engine v3 `shortTitle` / `shortDetail` (filled in by EngineBridge when the engine provides them). */
object EngineShort {
    var titleOf: ((Portion) -> String?)? = null
    var detailOf: ((List<Portion>) -> String?)? = null
    fun title(p: Portion): String? = titleOf?.invoke(p)?.takeIf { it.isNotBlank() }
    fun detail(ps: List<Portion>): String? = detailOf?.invoke(ps)?.takeIf { it.isNotBlank() }
}
