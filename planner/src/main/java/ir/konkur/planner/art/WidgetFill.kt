package ir.konkur.planner.art

/**
 * v14 (v13.1 leftover) ONE fill rule for the resizable widgets: what a widget of a given launcher size shows, in priority
 * order, so a large widget is filled with useful rows and a small one keeps only the essential. Sizes are launcher cells
 * (2×1, 2×2, 4×1, 4×2, 4×3, 5×5). Content, in order:
 *  1. no plan → «برنامه‌ای چیده نشده — بزن تا بچیند» (one line + the «بچین» action), nothing else;
 *  2. the next (or running) session: subject + clock range, and at ≥ 2 rows its task line;
 *  3. at ≥ 2 rows: today «X از Y جلسه» progress, + debt when there is one;
 *  4. at ≥ 3 rows (or when today is over): tomorrow's sessions, as many as fit;
 *  5. any rows left: a tip filler (never an empty half widget).
 * Pure Kotlin (V14WidgetFillTest + the offline renders in review/v14_shots/fill_*.png).
 */
object WidgetFill {
    enum class Part { MAKE_PLAN, NEXT, NEXT_TASK, PROGRESS, DEBT, TOMORROW_HEAD, TOMORROW, TIP }
    data class In(val hasPlan: Boolean, val hasNext: Boolean, val todayOver: Boolean, val debt: Int, val tomorrow: Int, val hasTip: Boolean)

    /** launcher cells of a widget [wDp]×[hDp] (inverse of the launcher cell size 70·n − 14 dp wide, 90·n − 20 dp tall; 1..5) */
    fun cells(wDp: Float, hDp: Float): Pair<Int, Int> =
        Math.round((wDp + 14f) / 70f).coerceIn(1, 5) to Math.round((hDp + 20f) / 90f).coerceIn(1, 5)

    /** text rows a widget of [cols]×[rows] cells holds (one cell ≈ 2 rows of 13sp text; the header takes one row) */
    fun capacity(cols: Int, rows: Int): Int = (rows * 2 - 1).coerceAtLeast(1) + if (cols >= 4 && rows >= 3) 1 else 0

    fun plan(cols: Int, rows: Int, i: In): List<Part> {
        if (!i.hasPlan) return listOf(Part.MAKE_PLAN)
        val cap = capacity(cols, rows)
        val out = ArrayList<Part>()
        fun add(p: Part) { if (out.size < cap) out += p }
        if (i.hasNext && !i.todayOver) { add(Part.NEXT); if (rows >= 2) add(Part.NEXT_TASK) }
        if (rows >= 2 || i.todayOver || !i.hasNext) { add(Part.PROGRESS); if (i.debt > 0) add(Part.DEBT) }
        if ((rows >= 3 || i.todayOver || !i.hasNext) && i.tomorrow > 0) {
            add(Part.TOMORROW_HEAD)
            repeat(i.tomorrow) { add(Part.TOMORROW) }
        }
        while (out.size < cap && i.hasTip) out += Part.TIP
        return out
    }

    /** v14 (d) wording of a session row in a widget: «۱۷:۰۶ تا ۱۷:۴۰ · عربی ۱۲ — درس ۳» → clock first, then the subject and lesson;
     *  the running one says «الان:», the next «بعدی:», a done one «✓» is never drawn (status icon instead) */
    fun sessionRow(range: String, name: String, running: Boolean, next: Boolean): String =
        (if (running) "الان: " else if (next) "بعدی: " else "") + "$range، $name"

    /** v14: the session row that FITS [fits] (one line, never cut): full wording → without «الان/بعدی» → clock + subject without
     *  the lesson → start time + subject → the subject alone */
    fun sessionRowFit(range: String, name: String, running: Boolean, next: Boolean, fits: (String) -> Boolean): String {
        val subject = name.substringBefore(" — ").substringBefore(" · ").trim()
        val startClock = range.substringBefore("\u00A0تا").substringBefore(" تا").trim()
        val c = listOf(sessionRow(range, name, running, next), sessionRow(range, name, false, false), sessionRow(range, subject, running, next),
            sessionRow(range, subject, false, false), (if (running) "الان، " else "") + "$startClock، $subject", subject).distinct()
        return c.firstOrNull(fits) ?: c.last()
    }

    /** v14 progress line, longest form that fits: «امروز ۳ از ۷ جلسه، ۱:۲۰ از ۴:۰۵» → «امروز ۳ از ۷ جلسه» → «۳ از ۷ جلسه» */
    fun progressFit(done: String, total: String, minutes: String?, fits: (String) -> Boolean): String {
        val c = listOfNotNull(minutes?.let { "امروز $done از $total جلسه، $it" }, "امروز $done از $total جلسه", "$done از $total جلسه")
        return c.firstOrNull(fits) ?: c.last()
    }
}
