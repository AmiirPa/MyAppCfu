package ir.konkur.planner.data

import ir.konkur.engine.CoverageReport
import ir.konkur.engine.Fa
import ir.konkur.engine.ItemInfo

/**
 * v15.2 (the user: «یه چیزایی رو قایم می‌کنی، روشن بگو») — the read-only coverage block of «وقت تا کنکور», in plain Persian (pure,
 * JVM-tested): target vs what fits now for each part (first read → short reviews → passes 2..4, the order the plan fills), the
 * daily time the whole target needs, and the lessons that do not fit by name with their pages. No button, no push: the needed
 * time is a fact on the screen, never a suggestion to change his hours.
 */
object CoverageText {
    data class Row(val label: String, val target: String, val now: String, val met: Boolean)

    private val ORD = listOf("دوم", "سوم", "چهارم")
    fun pct(x: Double): String = Fa.percent(x.coerceIn(0.0, 1.0))

    fun rows(c: CoverageReport): List<Row> = buildList {
        add(Row("خواندن اول همه‌ی درس‌ها", pct(c.targets.getOrElse(0) { 1.0 }), pct(c.firstRead), c.firstRead >= 0.995))
        add(Row("مرورهای کوتاه بعد از هر درس (۱، ۳، ۷ و ۲۱ روز بعد)", pct(1.0), pct(c.shortReviews), c.shortReviews >= 0.95))
        c.laterReads.forEachIndexed { i, v ->
            val t = c.targets.getOrElse(i + 1) { 0.0 }
            add(Row("خواندن ${ORD.getOrElse(i) { Fa.digits(i + 2) }}", pct(t), pct(v), v >= t - 0.005))
        }
    }

    /**
     * [extraMin] = the minutes per study day on top of his own time the whole target needs (0 = fits now, null = not even +8 h);
     * [currentMin] = his usual daily time when known. Plain fact, no advice: «برای همه‌ی هدف‌ها حدود ۵ ساعت و ۳۰ دقیقه در روز
     * لازم است؛ الان ۴ ساعت و ۵ دقیقه است. فقط برای دانستن؛ برنامه با همان وقت خودت چیده شده.»
     */
    fun neededLine(extraMin: Int?, currentMin: Int?, computing: Boolean): String = when {
        computing -> "وقت لازم برای همه‌ی هدف‌ها در حال حساب شدن است…"
        extraMin == null -> "همه‌ی هدف‌ها حتی با ۱۰ ساعت بیشتر در روز هم تا کنکور جا نمی‌شود."
        extraMin <= 0 -> "با وقت فعلی‌ات همه‌ی هدف‌ها جا می‌شود."
        currentMin != null && currentMin > 0 -> "برای همه‌ی هدف‌ها حدود ${Fa.duration(currentMin + extraMin)} در روز لازم است؛ الان ${Fa.duration(currentMin)} است. فقط برای دانستن؛ برنامه با همان وقت خودت چیده شده."
        else -> "برای همه‌ی هدف‌ها روزی حدود ${Fa.duration(extraMin)} وقت دیگر لازم است. فقط برای دانستن؛ برنامه با همان وقت خودت چیده شده."
    }

    /** the lessons that do not fit, grouped by book: «دین و زندگی یازدهم: درس ۱۴، ۱۵ و ۱۶ (۴۰ صفحه)» */
    fun unplacedLines(c: CoverageReport): List<String> {
        if (c.unplaced.isEmpty()) return emptyList()
        return c.unplaced.groupBy { it.title.substringBefore(" — ").trim() }.map { (book, ls) ->
            val ns = ls.mapNotNull { Regex("درس\\s*([0-9۰-۹]+)").find(it.title)?.groupValues?.get(1) }
            val list = if (ns.size == ls.size) "درس " + joinFa(ns) else ls.joinToString("، ") { it.title.substringAfter(" — ") }
            "$book: $list (${Fa.digits(ls.sumOf { it.pages })} صفحه)"
        }
    }
    fun unplacedHead(c: CoverageReport): String = if (c.unplaced.isEmpty()) "همه‌ی درس‌ها دست‌کم یک بار تا کنکور خوانده می‌شوند."
        else "${Fa.digits(c.unplaced.size)} درس (${Fa.digits(c.unplacedPages)} صفحه) با وقت فعلی تا کنکور جا نمی‌شود؛ کم‌ارزش‌ترین درس‌ها (ضریب × سهم در تست‌های کنکور) بیرون مانده‌اند:"

    private fun joinFa(xs: List<String>): String = when (xs.size) { 0 -> ""; 1 -> xs[0]; else -> xs.dropLast(1).joinToString("، ") + " و " + xs.last() }

    /**
     * minutes the student frees by dropping lesson [key] ("bookId:n") — all its passes' work in the CURRENT plan's catalog — or,
     * for a section, that work × the section's share of the lesson's pages ([pageShare] 0..1)
     */
    fun freedMinutes(catalog: List<ItemInfo>, key: String, pageShare: Double = 1.0): Int {
        val mine = catalog.filter { val p = it.id.split(':'); p.size >= 3 && p[2].toIntOrNull() != null && "${p[1]}:${p[2]}" == key }
        return (mine.sumOf { it.minutes } * pageShare.coerceIn(0.0, 1.0)).toInt()
    }
}
