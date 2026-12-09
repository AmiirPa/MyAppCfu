package ir.konkur.planner.data

import ir.konkur.engine.Fa
import ir.konkur.engine.PlanStats

/**
 * v13 → v13.1 (the user 22:53: «۶۴٪ … دور ۳ ۰٪ دور ۴ ۰٪» + «۱۰۰٪ می‌خواهم»): ONE model built only from the plan's numbers
 * ([PlanStats], the engine's own final-plan measurements) — no number is parsed from text, so the sheet cannot contradict
 * the engine (V131CapacityEngineTest runs a real plan and compares).
 *  • FitAll plan (v13.1): «همه‌ی ۳۴۰ درس در ۴ دور جا شد» with the minutes per lesson of each pass.
 *  • v14 (the user 2026-12-07): PROGRESS ONLY — no «اعمال: روزی X بیشتر», no «لازم برای …» row, no «ساعت بیشتر در روز» option,
 *    no extra-hours headline. The minutes that would be needed appear only in [settingsLine], read-only, in Settings.
 *  • older plans: the verdict, the pass table — never a bare «۰٪»: each pass says how many lessons and WHY the rest is missing —
 *    and the concrete options with their effect (hours per day for 1..4 passes, the pending decisions).
 * Pure Kotlin (CapacitySummaryTest).
 */
object CapacitySummary {
    data class Row(val icon: String, val label: String, val value: String)
    data class Group(val subject: String, val count: Int, val lessons: List<String>)
    /** one pass: «دور ۲», «۸۱ از ۳۴۰ درس», share text, the minutes per lesson, and why it is not complete (null = complete) */
    data class PassRow(val label: String, val lessons: String, val pct: String, val perLesson: String?, val why: String?)
    data class Option(val title: String, val effect: String)
    data class Summary(val headline: String, val rows: List<Row>, val priority: String?, val groups: List<Group>, val otherFast: Int,
                       val passes: List<Pair<String, String>>, val notes: List<String>, val short: Boolean,
                       val passRows: List<PassRow> = emptyList(), val options: List<Option> = emptyList(),
                       /** extra minutes per study day the «اعمال» button adds (0 = no button) */
                       val applyMinutes: Int = 0, val applyLabel: String? = null, val fastLine: String? = null)

    fun hours(m: Int): String = when {
        m <= 0 -> "۰ ساعت"
        m % 60 == 0 -> "${Fa.digits(m / 60)} ساعت"
        m < 60 -> "${Fa.digits(m)} دقیقه"
        else -> "${Fa.digits(m / 60)} ساعت و ${Fa.digits(m % 60)} دقیقه"
    }
    private fun pct(x: Double) = Fa.digits(Math.round(x.coerceIn(0.0, 1.0) * 100).toInt()) + "٪"

    /** paragraphs without repeats (the v12 dialog showed the first paragraph twice: warnings + messages) */
    fun dedupe(lines: List<String>): List<String> {
        val seen = HashSet<String>(); val out = ArrayList<String>()
        for (l in lines) { val k = l.replace(Regex("\\s+"), " ").trim(); if (k.isNotEmpty() && seen.add(k)) out += k }
        return out
    }

    private val FAST = "با خواندن سریع"
    /** «تاریخ ۲ درس ۹، … و ۲۳۷ درس دیگر» → groups by subject + the count of the unnamed rest (lesson NAMES only; counts come from stats) */
    fun fastLessons(lines: List<String>): Pair<List<Group>, Int> {
        val l = lines.firstOrNull { it.contains(FAST) } ?: return emptyList<Group>() to 0
        val list = l.substringAfter(":", "").substringBefore(". ").trim()
        var rest = 0
        val m = Regex("و\\s*([0-9۰-۹]+)\\s*درس دیگر").find(list)
        if (m != null) rest = Fa.latinDigits(m.groupValues[1]).toIntOrNull() ?: 0
        val items = (if (m != null) list.substring(0, m.range.first) else list).split("،").map { it.trim().trimEnd('.') }.filter { it.isNotBlank() }
        val groups = items.groupBy { it.substringBefore(" درس").substringBefore(" - ").replace(Regex("\\s*[0-9۰-۹]+$"), "").trim() }
            .map { (s, ls) -> Group(s, ls.size, ls) }.sortedByDescending { it.count }
        return groups to rest
    }

    fun priority(lines: List<String>): String? = lines.firstOrNull { it.startsWith("اولویت‌ها") }?.let { l ->
        val subjects = l.substringAfter("؛", "").substringBefore(" اول").trim().trimEnd('.')
        if (subjects.isBlank()) null else "اول: $subjects (با تست بیشتر)"
    }

    /** the pending decisions (v11 measurement, HEURISTIC estimates) — applied automatically in a FitAll plan */
    val PENDING = listOf(
        Option("تست‌های کوتاه‌تر در دور اول", "حدود ۶۰ ساعت کمتر کار"),
        Option("پنجره‌های مطالعه‌ی بازتر در تابستان", "حدود ۱۰۰ ساعت وقت بیشتر"),
        Option("ترمیم سبک‌تر برای درس‌های فقط نهایی", "پلکان دورها ۲٫۴ برابر ← ۲ برابر"),
        Option("بدون وقت درسنامه برای درس‌های حفظی", "حدود ۲۵ ساعت کمتر کار"),
        Option("اندازه‌ی دورهای ۲ تا ۴: ۴۰ / ۲۰ / ۱۰ درصد دور اول", "همین الان در موتور به کار می‌رود"))

    private val ORD = listOf("اول", "دوم", "سوم", "چهارم", "پنجم")

    fun of(st: PlanStats?, warnings: List<String>): Summary {
        val lines = dedupe(warnings)
        val (groups, rest) = fastLessons(lines)
        if (st == null) return Summary("برنامه چیده شد.", emptyList(), priority(lines), groups, rest, emptyList(), NoHoursPush.clean(lines), false)
        val total = st.lessonsTotal.coerceAtLeast(st.passLessonsFull.firstOrNull() ?: 0)
        val planned = st.plannedPerDay
        // notes: the other engine messages, minus what this model says itself (capacity, fast list, priority, passes, FitAll line)
        val said = listOf("در روز لازم است", FAST, "اولویت‌ها", "دور اول:", "درس‌های پرامتیاز", "درس کامل جا نمی‌شود", "جا شد.", "بیشتر لازم است")
        val notes = NoHoursPush.clean(lines.filter { l -> said.none { l.contains(it) } })
        val perDay = st.perDayForPasses

        if (st.fitAll) {
            val n = st.passLessonsFull.size.coerceAtLeast(4)
            val rows = buildList {
                add(Row("clock", "میانگین وقت مطالعه در روز", hours(planned)))
                add(Row("book", "درس‌ها", Fa.digits(total)))
            }
            val passRows = st.passLessonsFull.mapIndexed { i, full ->
                val k = i + 1
                val share = st.passShares.getOrNull(i) ?: 0.0
                val per = st.passMinutesPerLesson.getOrNull(i)?.takeIf { it > 0 }?.let { "هر درس حدود ${hours(it)}" }
                PassRow("دور ${Fa.digits(k)}", "${Fa.digits(full)} از ${Fa.digits(total)} درس", pct(share), per, why(k, full, total, share))
            }
            val ok = st.fitExtraPerDay <= 0
            val headline = if (ok) "همه‌ی ${Fa.digits(total)} درس در ${Fa.digits(n)} دور جا شد."
                else "برنامه با همان ساعت‌های خودت چیده شد؛ دور اول ${pct(st.passShares.firstOrNull() ?: 0.0)}."
            val scaleNote = if (st.fitScale < 0.999) "زمان هر درس ${Fa.digits(Math.round(st.fitScale * 100).toInt())}٪ زمان استاندارد است تا همه جا شوند؛ کمتر از ۶۰٪ نمی‌شود." else null
            return Summary(headline, rows, priority(lines), emptyList(), 0,
                passRows.map { it.label to it.pct }, listOfNotNull(scaleNote) + notes, !ok,
                passRows = passRows,
                // one number only (the user: «یکدست»): the FitAll extra minutes, not a second per-day estimate from the catalog
                options = emptyList(),
                applyMinutes = 0, applyLabel = null)
        }

        // ---- older (non-FitAll) plan: the engine's measurements, explained
        val share = st.pass1Share.takeIf { it > 0 } ?: st.passShares.firstOrNull() ?: 0.0
        val need1 = st.onePassPerDay
        val left = (st.lessonsTotal - st.lessonsFull).coerceAtLeast(st.pass1LessonsLeft).coerceAtLeast(0)
        val short = share < 0.98 || left > 0
        val headline = if (!short) "با ${hours(planned)} در روز، دور اول کامل در برنامه است."
            else "با ${hours(planned)} در روز، دور اول ${pct(share)} کامل می‌شود."
        val rows = buildList {
            add(Row("clock", "میانگین وقت مطالعه در روز", hours(planned)))
            if (st.lessonsTotal > 0) add(Row("book", "درس‌هایی که کامل جا نشده", if (left == 0) "هیچ" else "${Fa.digits(left)} از ${Fa.digits(st.lessonsTotal)}"))
        }
        val passRows = st.passShares.take(4).mapIndexed { i, s ->
            val k = i + 1
            PassRow("دور ${Fa.digits(k)}", if (k == 1 && st.lessonsTotal > 0) "${Fa.digits(st.lessonsFull)} از ${Fa.digits(st.lessonsTotal)} درس" else "", pct(s), null,
                if (s >= 0.98) null else if (k == 1) "وقت تا کنکور برای خواندن کامل همه‌ی درس‌ها کافی نیست"
                else if (s < 0.005) "شروع نمی‌شود: دور ${ORD.getOrElse(k - 2) { Fa.digits(k - 1) }} درس‌ها تا کنکور تمام نمی‌شود و دور بعدی هر درس بعد از آن می‌آید"
                else "فقط بخشی جا شد: دور قبلی بیشتر درس‌ها تا کنکور تمام نمی‌شود")
        }
        val fastLine = if (st.deferredLessons > 0) "${Fa.digits(st.deferredLessons)} درس با خواندن سریع (حدود ۶۰٪ زمان) در برنامه‌اند؛ " +
            "${Fa.digits(left)} درس از ${Fa.digits(st.lessonsTotal)} حتی همین‌طور هم تا کنکور کامل جا نمی‌شود." else null
        return Summary(headline, rows, priority(lines), groups, rest, passRows.map { it.label to it.pct }, notes, short,
            passRows = passRows, options = emptyList(), fastLine = fastLine)
    }

    /**
     * v14: the ONLY place the needed minutes are named — one quiet, read-only line for Settings (no button, never repeated
     * elsewhere): «دور ۱: ۹۸٪، دور ۲: ۷۰٪، … · برای کامل شدن همه‌ی دورها حدود ۴۰ دقیقه در روز بیشتر لازم بود.»
     */
    fun settingsLine(st: PlanStats?): String? {
        st ?: return null
        // v15.2: the plain coverage line (first read, short reviews, later reads) — the needed daily time is shown once, in the
        // read-only coverage block of «وقت تا کنکور», never as «… بیشتر لازم بود»
        st.syllabus?.let { return ir.konkur.engine.Coverage.line(it) }
        val passes = st.passShares.take(5).mapIndexed { i, s -> "دور ${Fa.digits(i + 1)}: ${pct(s)}" }
        if (passes.isEmpty()) return null
        val need = when {
            st.fitAll && st.fitExtraPerDay > 0 -> st.fitExtraPerDay
            !st.fitAll -> st.perDayForPasses.lastOrNull { it > 0 }?.let { (it - st.plannedPerDay).coerceAtLeast(0) } ?: 0
            else -> 0
        }
        return passes.joinToString("، ") + if (need > 0) "؛ برای کامل شدن همه‌ی دورها حدود ${hours(need)} در روز بیشتر لازم بود." else "؛ همه‌ی دورها با همین ساعت‌ها جا شد."
    }

    /** why pass [k] is not complete — null when every lesson of it is scheduled */
    fun why(k: Int, full: Int, total: Int, share: Double): String? = when {
        full >= total && share >= 0.995 -> null
        k == 1 -> "${Fa.digits(total - full)} درس کامل جا نشد"
        share < 0.005 -> "شروع نمی‌شود: دور قبلی درس‌ها تا کنکور تمام نمی‌شود"
        else -> "${Fa.digits(total - full)} درس جا نشد؛ دور هر درس بعد از دور قبلی همان درس و با فاصله می‌آید"
    }

    /** every paragraph of the sheet, top to bottom (tests: no duplicates, no bare «۰٪») */
    fun paragraphs(s: Summary): List<String> = buildList {
        add(s.headline); s.rows.forEach { add("${it.label}: ${it.value}") }
        s.priority?.let { add(it) }
        s.fastLine?.let { add(it) }
        s.groups.forEach { add("${it.subject}: ${Fa.digits(it.count)} درس سریع") }
        if (s.otherFast > 0) add("و ${Fa.digits(s.otherFast)} درس دیگر")
        s.passRows.forEach { add(listOf(it.label, it.lessons, it.pct, it.perLesson ?: "", it.why ?: "").filter { x -> x.isNotBlank() }.joinToString("، ")) }
        s.options.forEach { add("${it.title}: ${it.effect}") }
        s.applyLabel?.let { add(it) }
        addAll(s.notes)
    }
}
