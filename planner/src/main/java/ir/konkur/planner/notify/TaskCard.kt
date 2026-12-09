package ir.konkur.planner.notify

import ir.konkur.engine.Fa
import ir.konkur.engine.Portion

/**
 * v13 (the user «سوال ۲ و ۳ چیه؟»): ONE description of a task, the same on Today, the session screen, notifications and widgets:
 * what (subject + lesson, from [NotifWork.phrase]), pages, EXPLICIT question numbers, time and source.
 * Pure Kotlin (TaskCardTest).
 */
object TaskCard {
    data class Card(val title: String, val pages: String?, val questions: String?, val time: String, val source: String?)

    /** «سؤال ۲» · «سؤال‌های ۲ و ۳» · «سؤال‌های ۲، ۳ و ۴» (up to 6 numbers written out) · «سؤال ۴ تا ۲۰» */
    fun questions(from: Int?, to: Int?): String? {
        if (from == null) return null
        val z = (to ?: from).coerceAtLeast(from)
        if (z == from) return "سؤال ${Fa.digits(from)}"
        if (z - from <= 5) {
            val ns = (from..z).map { Fa.digits(it) }
            return "سؤال‌های " + ns.dropLast(1).joinToString("، ") + " و " + ns.last()
        }
        return "سؤال ${Fa.digits(from)} تا ${Fa.digits(z)}"
    }

    fun pages(p: Portion): String? {
        val a = p.pages.minOrNull() ?: p.pageFrom ?: return null
        val z = p.pages.maxOrNull() ?: p.pageTo ?: a
        return if (a == z) "صفحه‌ی ${Fa.digits(a)}" else "صفحه‌ی ${Fa.digits(a)} تا ${Fa.digits(z)}"
    }

    fun of(p: Portion, source: String? = null): Card = Card(
        title = NotifWork.phrase(p),
        pages = pages(p),
        questions = questions(p.qFrom, p.qTo),
        time = Fa.duration(p.minutes),
        source = (source ?: p.source)?.takeIf { it.isNotBlank() }?.let { NotifWork.words(Fa.text(it)) }
    )

    /** the card as labelled lines (session screen) */
    fun lines(c: Card): List<Pair<String, String>> = buildList {
        c.pages?.let { add("صفحه‌ها" to it) }
        c.questions?.let { add("سؤال‌ها" to it) }
        add("زمان" to c.time)
        c.source?.let { add("منبع" to it) }
    }
}
