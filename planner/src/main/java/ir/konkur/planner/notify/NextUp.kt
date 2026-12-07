package ir.konkur.planner.notify

import ir.konkur.engine.Fa

/**
 * v15.1 (G, the user: «خواندم را می‌زنم و اعلان غیب می‌شود»): right after «خواندم» / «ناقص» / «نخواندم» on the session
 * notification, ONE card in the session slot says what comes next — never nothing:
 *  • a break: «استراحت تا ساعت ۱۶:۰۰» + the next lesson with its clock range + «۱۲ دقیقه تا شروع»;
 *  • a later session today: «جلسه‌ی بعدی ساعت ۱۸:۰۰» + the lesson + how long until it starts;
 *  • nothing left today: «برنامه‌ی امروز تمام شد» (or «امروز جلسه‌ی دیگری نمانده» when not everything was done) + tomorrow's
 *    first lesson with its clock range.
 * «شروع» is offered when the next session starts within [START_SOON_MIN] minutes. The clock range sits at the END of the meta
 * line in the « · ۱۶:۰۰ تا ۱۶:۳۳» form, so [NotifStd.split] lifts it out as its own unbreakable part (rule D: never cut).
 * Pure; unit-tested (V151Test).
 */
object NextUp {
    const val START_SOON_MIN = 5
    const val BREAK_MAX_MIN = 30
    /** (H) the «۱۵ دقیقه مانده» line only under an hour; never h:mm labelled as minutes */
    const val COUNTDOWN_MAX_MIN = 59
    /** (H) a persistent «next session» card only when it is at most ~2 hours away (and never in sleep hours) */
    const val PERSIST_MAX_MIN = 120
    /** (H) «از الان شروع کردم» only within 15 minutes of the session */
    const val FROM_NOW_MAX_MIN = 15

    data class Next(val name: String, val day: Long, val start: Int, val end: Int)
    /** title + one line + (optional) time line — nothing else ([actions] decided by the caller from [startSoon]) */
    data class Out(val title: String, val meta: String, val next: String?, val startSoon: Boolean, val sameDay: Boolean, val quiet: Boolean = false)

    private fun clock(m: Int) = Fa.digits("%02d:%02d".format((m / 60) % 24, m % 60))
    fun timeLine(start: Int, end: Int) = "ساعت ${clock(start)} تا ${clock(end)}"
    /** «۱۵ دقیقه مانده» under an hour, else null */
    fun left(wait: Int): String? = if (wait in 1..COUNTDOWN_MAX_MIN) "${Fa.digits(wait)} دقیقه مانده" else null
    /** the lesson name in full and in plain words: «کار سبک مرور سبک درس فردا» → «مرور سبک درس فردا» */
    fun plainName(phrase: String): String = NotifStd.shortName(SessionLines.compact(Fa.text(phrase)))

    fun inSleep(nowMin: Int, bed: Int, wake: Int): Boolean = ir.konkur.planner.data.FromNow.inSleep(nowMin, bed, wake)
    /** (H) is a persistent «next session» card worth showing at all? */
    fun persistNext(nowMin: Int, start: Int, sameDay: Boolean, bed: Int, wake: Int): Boolean =
        sameDay && !inSleep(nowMin, bed, wake) && start - nowMin in 0..PERSIST_MAX_MIN
    fun fromNowAllowed(nowMin: Int, start: Int, sameDay: Boolean): Boolean = sameDay && start - nowMin <= FROM_NOW_MAX_MIN

    /** (H) the ongoing «next session» card: title = the lesson, line = «ساعت ۰۶:۲۰ تا ۰۶:۴۰», «۱۵ دقیقه مانده» under an hour */
    fun nextCard(name: String, start: Int, end: Int, nowMin: Int): Out =
        Out(plainName(name), timeLine(start, end), left(start - nowMin), start - nowMin <= START_SOON_MIN, true)

    /**
     * (G + H) after «خواندم» / «ناقص» / «نخواندم»: a break → «استراحت تا ساعت ۱۶:۰۰» / the lesson / «۱۲ دقیقه مانده»; a later
     * session today → the lesson / «ساعت … تا …» / the minutes only under an hour; nothing left today → «برنامه‌ی امروز
     * تمام شد» / «فردا ساعت ۰۶:۲۰ تا ۰۶:۴۰ · …». [quiet] = shown briefly, not kept (sleep hours, or more than ~2 h away).
     */
    fun of(nowDay: Long, nowMin: Int, next: Next?, @Suppress("UNUSED_PARAMETER") praise: String?, allDone: Boolean, bed: Int = 24 * 60, wake: Int = 0): Out {
        if (next != null && next.day == nowDay) {
            val wait = (next.start - nowMin).coerceAtLeast(0)
            val name = plainName(next.name)
            val quiet = !persistNext(nowMin, next.start, true, bed, wake)
            return if (wait in 1..BREAK_MAX_MIN) Out("استراحت تا ساعت ${clock(next.start)}", name, left(wait), wait <= START_SOON_MIN, true, quiet)
            else Out(name, timeLine(next.start, next.end), left(wait), wait <= START_SOON_MIN, true, quiet)
        }
        val title = if (allDone) "برنامه‌ی امروز تمام شد" else "امروز جلسه‌ی دیگری نمانده"
        if (next == null) return Out(title, "برنامه‌ی فردا هنوز چیده نشده", null, false, false, true)
        val label = SessionLines.dayLabel(nowDay, next.day).ifEmpty { "فردا" }
        return Out(title, "$label ${timeLine(next.start, next.end)} · ${plainName(next.name)}", null, false, false, true)
    }
}

/**
 * v15.1 (H widened, the user: «کل اعلان ها همینن»): the last pass every notification goes through ([Notifications.build],
 * the Live Update): a short title, ONE content line with what is needed (lesson + time) and nothing else —
 *  • the content line is the first line only; segments with stats or sleep maths («تا خواب», «باقی‌مانده», «٪», «درصد»,
 *    «گذشته») are dropped; the labels «هم‌اکنون:», «بعدی:», «تموم‌شده:», «اولین جلسه:» go (the title already says it);
 *    the kind words «کار سبک» go; a segment equal to the title goes;
 *  • «۵:۰۵ دقیقه» (h:mm called minutes) becomes «۵ ساعت و ۵ دقیقه»;
 *  • the extra lines (the «بعدی …» preview, page details) are not shown — the time left is the separate time line.
 * The clock range at the end of the line is lifted out whole by [NotifStd.split] (rule D). Pure; unit-tested (V151Test).
 */
object NotifTidy {
    private val LABELS = Regex("^(?:هم‌اکنون|بعدی|تموم‌شده|تمام‌شده|اولین جلسه|جلسه)\\s*[:：]\\s*")
    private val STATS = listOf("تا خواب", "تا وقت خواب", "باقی‌مانده", "باقیمانده", "٪", "%", "درصد", "گذشته")
    private val HMM_MIN = Regex("([0-9۰-۹]{1,2}):([0-9۰-۹]{2})\\s*دقیقه")
    private fun num(s: String) = Fa.latinDigits(s).toInt()

    fun title(t: String): String = fixHmm(NotifStd.shortName(Fa.text(t).lines().firstOrNull().orEmpty().replace(Regex("\\s{2,}"), " ").trim()))

    fun fixHmm(s: String): String = HMM_MIN.replace(s) { m -> Fa.duration(num(m.groupValues[1]) * 60 + num(m.groupValues[2])) }

    fun line(meta: String, title: String = ""): String {
        val first = Fa.text(meta).lines().firstOrNull().orEmpty().trim()
        val t = title.trim()
        val segs = first.split(" · ").map { it.trim() }.filter { it.isNotEmpty() }
            .filterNot { s -> STATS.any { s.contains(it) } }
            .map { s -> NotifStd.shortName(s.replace(LABELS, "").trim()) }
            .filter { it.isNotEmpty() && it != t }
        val out = fixHmm(segs.joinToString(" · ").replace(Regex("\\s{2,}"), " ").trim())
        // a clock range glued to words («استراحت ۱۶:۳۳ تا ۱۶:۴۳») becomes its own trailing part, so it is never ellipsized
        return GLUED.replace(out) { m -> val a = m.groupValues[1].trimEnd()
            if (a == "ساعت" || a.endsWith(" ساعت")) m.value else a + " · " + m.groupValues[2].removePrefix("از").trim() }
    }
    private val GLUED = Regex("^(.*[^·\\s])\\s+((?:از\\s+)?[\\u2066\\u2068]?[0-9۰-۹]{1,2}:[0-9۰-۹]{2}\\u2069?\\s*تا\\s*[\\u2066\\u2068]?[0-9۰-۹]{1,2}:[0-9۰-۹]{2}\\u2069?)$")

    /** the card as shown: tidy title + one line; the preview / detail lines dropped */
    fun card(c: NotifCard): NotifCard { val h = title(c.headline); return c.copy(headline = h, meta = line(c.meta, h), next = null) }
}
