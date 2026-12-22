package ir.konkur.planner.art

/**
 * v15.2 (the user: «ویجت‌ها شدیدا مشکل دارن») — the words of every home-screen widget, decided in ONE pure place (JVM-tested,
 * used by W4 on the phone and by the Java2D widget simulation):
 *
 *  - a clock range «۱۷:۰۶ تا ۱۷:۴۰» is its OWN segment: it is never cut, never ellipsized and never dropped while any time
 *    fits; the title next to it is what gets shorter (whole words + «…»), then the range gets a shorter form
 *    («۱۷:۰۶–۱۷:۴۰», then the start «۱۷:۰۶»);
 *  - titles are shortened by whole words with «…» (never mid-word, except a single word that is wider than the line);
 *  - the calm state lines (no plan, day finished, sleep time, nothing now, could not update) in plain Persian;
 *  - no stats noise and no push for more study hours (no «بدهی», no minutes totals) — see [NoPush].
 */
object WidgetText {
    const val NBSP = '\u00A0'
    private const val TA = "\u00A0تا\u00A0"
    private val ISO = Regex("[\u2066-\u2069\u200E\u200F]")

    /** «۱۷:۰۶ تا ۱۷:۴۰» → start, end (null when it is a single clock) */
    fun parts(range: String): Pair<String, String?> {
        val r = range.replace(ISO, "").replace(NBSP, ' ').trim()
        val i = r.indexOf(" تا ")
        if (i < 0) return r to null
        return r.substring(0, i).trim() to r.substring(i + 4).trim().ifBlank { null }
    }

    /** the forms of a range, widest first, each one unbreakable (NBSP): full «a تا b», then the start «a» alone — never «a–b»
     *  (MyAppCfu 2026-12-22, the user: a time range is always written with «تا») */
    fun rangeForms(range: String): List<String> {
        val (a, b) = parts(range)
        if (b == null) return listOf(a)
        return listOf("\u2068$a\u2069${TA}\u2068$b\u2069", a)
    }

    /** the widest range form that fits (the start clock when none does — it is the most important part) */
    fun rangeFit(range: String, fits: (String) -> Boolean): String = rangeForms(range).let { f -> f.firstOrNull(fits) ?: f.last() }

    /** v15.2: «اولین جلسه ۰۸:۰۰ تا ۰۹:۲۰» → … → «اولین جلسه ۰۸:۰۰» → «از ۰۸:۰۰» (a narrow cell at a large font keeps the clock) */
    fun firstSession(range: String, fits: (String) -> Boolean): String {
        val forms = rangeForms(range)
        return forms.map { "اولین جلسه $it" }.firstOrNull(fits) ?: "از ${forms.last()}"
    }

    /** v15.2: a caption under / beside a big number: the full one when it fits, else the short one (never cut mid-word) */
    fun caption(full: String, short: String, fits: (String) -> Boolean): String = if (full.isBlank() || fits(full)) full else short

    /** v15.2: the first set of button labels in which every label stays readable in its share of the row ([fits] gets the
     *  label and how many buttons share the row); the last set when none fits. Fewer labels = fewer buttons. */
    fun buttonSet(sets: List<List<String>>, fits: (String, Int) -> Boolean): List<String> =
        sets.firstOrNull { set -> set.all { fits(it, set.size) } } ?: sets.last()

    /** whole words + «…»; a single word wider than the line is cut by letters (+ «…») — never an empty string */
    fun titleFit(t: String, fits: (String) -> Boolean): String = TextFit.wordEllipsize(t.trim(), fits)

    /**
     * One session line «بعدی: ۱۷:۰۶ تا ۱۷:۴۰، عربی ۱۲ — درس ۳» that FITS, keeping the clock range:
     * full → without the prefix → shorter title (whole words …) → subject only → the range alone (full → compact → start).
     * The returned line always contains one form of the range.
     */
    fun sessionLine(range: String, title: String, prefix: String?, fits: (String) -> Boolean): String {
        val forms = rangeForms(range)
        val subject = title.substringBefore(" — ").substringBefore(" · ").substringBefore("، ").trim()
        for (r in forms.take(2)) {
            val cands = listOfNotNull(prefix?.let { "$it $r، $title" }, "$r، $title")
            cands.firstOrNull(fits)?.let { return it }
            // the title shortened by whole words, while at least its first word stays
            val head = "$r، "
            val words = title.split(' ').filter { it.isNotEmpty() }
            for (n in words.size - 1 downTo 1) {
                val t = head + words.take(n).joinToString(" ").trimEnd('،', ',', '؛', '—', '-', ':', '·') + "…"
                if (fits(t)) return t
            }
            if (subject.isNotBlank() && subject != title && fits("$r، $subject")) return "$r، $subject"
        }
        return forms.firstOrNull(fits) ?: forms.last()
    }

    /** the range line under a title: «الان: ۱۷:۰۶ تا ۱۷:۴۰، ۳۴ دقیقه» → … → the range alone (full → compact → start) */
    fun rangeLine(range: String, prefix: String?, extra: String?, fits: (String) -> Boolean): String {
        val forms = rangeForms(range)
        val c = ArrayList<String>()
        for (r in forms) {
            if (prefix != null && extra != null) c += "$prefix $r، $extra"
            if (extra != null) c += "$r، $extra"
            if (prefix != null) c += "$prefix $r"
            c += r
        }
        return c.firstOrNull(fits) ?: forms.last()
    }

    /** a list row's time column: the widest form of [range] whose width ≤ the room; the title gets the rest */
    fun rowTime(range: String, roomFits: (String) -> Boolean): String = rangeFit(range, roomFits)

    /* ---------------------------------------------------------------- states */
    enum class State { NO_PLAN, NEXT, RUNNING, DAY_DONE_ALL, DAY_DONE_SOME, DAY_OPEN_UNLOGGED, SLEEP, NOTHING_TODAY, ERROR }

    /**
     * The state of the «جلسه‌ی بعدی» family from plain facts. [sleep] = now is inside the sleep hours and nothing runs.
     * [loggedAll] = every session of today has a mark; [allDone] = every one is «کامل».
     */
    fun state(hasPlan: Boolean, hasNext: Boolean, running: Boolean, todayRows: Int, open: Int, allDone: Boolean, sleep: Boolean): State = when {
        !hasPlan -> State.NO_PLAN
        running -> State.RUNNING
        sleep -> State.SLEEP
        hasNext -> State.NEXT
        todayRows == 0 -> State.NOTHING_TODAY
        open > 0 -> State.DAY_OPEN_UNLOGGED
        allDone -> State.DAY_DONE_ALL
        else -> State.DAY_DONE_SOME
    }

    /** one calm line per state (no numbers of hours, no pressure); [openN] = today's sessions without a mark */
    fun stateLine(s: State, openN: Int = 0, firstTomorrow: String? = null): String = when (s) {
        State.NO_PLAN -> "برنامه‌ای چیده نشده"
        State.SLEEP -> "وقت خواب است" + (firstTomorrow?.let { "؛ اولین جلسه $it" } ?: "")
        State.NOTHING_TODAY -> "امروز جلسه‌ای نداری"
        State.DAY_OPEN_UNLOGGED -> "${ir.konkur.engine.Fa.digits(openN)} جلسه ثبت نشده؛ بزن و ثبت کن"
        State.DAY_DONE_ALL -> "جلسه‌های امروز تمام شد، آفرین"
        State.DAY_DONE_SOME -> "جلسه‌های امروز تمام شد"
        State.ERROR -> "به‌روز نشد؛ بزن تا دوباره بیاید"
        State.NEXT, State.RUNNING -> ""
    }

    /** the short form of [stateLine] for one launcher row */
    fun stateShort(s: State): String = when (s) {
        State.NO_PLAN -> "برنامه‌ای نیست"
        State.SLEEP -> "وقت خواب"
        State.NOTHING_TODAY -> "امروز جلسه‌ای نیست"
        State.DAY_OPEN_UNLOGGED -> "ثبت نشده"
        State.DAY_DONE_ALL, State.DAY_DONE_SOME -> "امروز تمام شد"
        State.ERROR -> "بزن تا به‌روز شود"
        else -> ""
    }

    /** now (minute of day) is inside the sleep hours [bed] → [wake] (over midnight when bed > wake) */
    fun inSleep(now: Int, bed: Int, wake: Int): Boolean = if (bed == wake) false else if (bed > wake) now >= bed || now < wake else now in bed until wake

    /* ---------------------------------------------------------------- plain words (cached) */
    /** jargon that must not reach a widget (v15.1 wording table) → plain Persian; applied once per distinct string */
    val PLAIN: List<Pair<String, String>> = listOf(
        "اسلات" to "وقت", "بلوک‌ها" to "جلسه‌ها", "بلوک" to "جلسه", "پیمانه" to "تست زمان‌دار", "SRS" to "مرور", "Pomodoro" to "جلسه")
    private val cache = object : LinkedHashMap<String, String>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String>?) = size > 512
    }
    fun plain(s: String): String {
        if (s.isEmpty()) return s
        synchronized(cache) { cache[s]?.let { return it } }
        var t = ir.konkur.engine.PlainWords.plain(s)
        for ((a, b) in PLAIN) if (t.contains(a)) t = t.replace(a, b)
        synchronized(cache) { cache[s] = t }
        return t
    }

    /** strings no widget may show (hours push, debt, stats noise); the tests scan every widget text with this */
    object NoPush {
        val BANNED = listOf("بدهی", "بیشتر بخوان", "ساعت بیشتر", "دقیقه بیشتر لازم") + ir.konkur.engine.PlainWords.BANNED_UI
        fun ok(s: String): Boolean = BANNED.none { s.contains(it) }
    }
}
