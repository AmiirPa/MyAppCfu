package ir.konkur.planner.notify

import ir.konkur.engine.Fa

/**
 * MyAppCfu 2026-12-11 (the user's shots 16:37 / 16:42: «۱۳ دقیقه مانده» — of what? «در حال مطالعه» though he never tapped
 * start; «کتاب درسی ۲۵ دقیقه» over a 34-minute slot; the lesson had no name; «از الان شروع کردم» / «نخواندم» under a card
 * that said he was studying).
 *
 * He keeps the phone shut while he studies, so the session notification must carry the whole session by itself. ONE card
 * per session (the chain id, updated in place; the previous session's card is replaced, two sessions never share a card),
 * always in the same order:
 *  1. what  — subject + the lesson's real title + amount (title row);
 *  2. when  — «۱۶:۱۵ تا ۱۶:۴۹»;
 *  3. status — what is true NOW, followed by the system countdown it names («تا شروع» / «تا پایان»), exact to the second;
 *  4. actions that run the session from the notification without opening the app (broadcasts only).
 *
 * States: [State.BEFORE] (the pre-reminder / next-session card) → [State.DUE] (its start time, not confirmed) → [State.LATE]
 * (started on the clock more than [LATE_MIN] minutes ago, still not confirmed) → [State.RUNNING] (only after «شروع کردم»)
 * → [State.ENDED] (outcome buttons + the next session). Pure (no Android), unit-tested in SessionCardTest.
 */
object SessionCard {
    enum class State { BEFORE, DUE, LATE, RUNNING, ENDED }

    /** a start alert later than this is «late»: the card says so instead of «وقت شروع است» */
    const val LATE_MIN = 2
    /** «۱۰ دقیقه بعد» */
    const val SNOOZE_MIN = 10
    /** a start alert with less than this left of the session is not shown (the end card follows in a moment) */
    const val TOO_LATE_LEFT_MIN = 3

    val ACTS_DUE = listOf(NotifCard.Act("شروع کردم", "start", true), NotifCard.Act("${Fa.digits(SNOOZE_MIN)} دقیقه بعد", "snooze"), NotifCard.Act("انجام نمی‌دهم", "missed"))
    val ACTS_RUNNING = listOf(NotifCard.Act("تمام کردم", "done", true), NotifCard.Act("۱۰ دقیقه بیشتر", "ext10"), NotifCard.Act("توقف", "stop"))
    val ACTS_END = listOf(NotifCard.Act("کامل انجام دادم", "done", true), NotifCard.Act("نیمه‌کاره", "partial_quick"), NotifCard.Act("انجام ندادم", "missed"))
    /** the break / next card: start the next session early */
    val ACTS_NEXT = listOf(NotifCard.Act("شروع کردم", "start", true))

    /** the title's first word: which moment of the session this card is */
    fun prefix(s: State): String = when (s) {
        State.BEFORE -> "بعدی"
        State.DUE -> "وقت شروع"
        State.LATE -> "شروع نشده"
        State.RUNNING -> "در حال انجام"
        State.ENDED -> "پایان"
    }
    /** «پایان: اقتصاد دهم · تحلیل ۵ تست غلط درس ۱» */
    fun title(s: State, what: String): String = "${prefix(s)}: $what"

    /**
     * what = subject + exact task: the task phrase, led by the subject's name when the phrase does not already say it
     * («تحلیل ۵ تست غلط درس ۱» → «اقتصاد · تحلیل ۵ تست غلط درس ۱»)
     */
    fun what(subjectName: String?, phrase: String): String {
        val p = phrase.trim()
        val n = subjectName?.trim()?.takeIf { it.isNotBlank() } ?: return p
        return if (p.contains(n)) p else "$n · $p"
    }

    /**
     * the end card's «what comes next»: «بعدی: استراحت ۱۰ دقیقه تا ۱۷:۰۵، بعد ریاضی …» / «بعدی: ریاضی … ساعت ۱۷:۰۵» /
     * «بعدی: فردا ساعت ۰۷:۰۰، …» / «برای امروز جلسه‌ی دیگری نمانده». [nextDayOffset] 0 = today, 1 = tomorrow, …
     */
    fun nextLine(endMin: Int, nextWhat: String?, nextStart: Int?, nextDayOffset: Int): String {
        if (nextWhat == null || nextStart == null) return "برای امروز جلسه‌ی دیگری نمانده"
        val at = Fa.clock(nextStart)
        return when {
            nextDayOffset == 1 -> "بعدی: فردا ساعت $at، $nextWhat"
            nextDayOffset > 1 -> "بعدی: ساعت $at، $nextWhat"
            nextStart - endMin in 1..45 -> "بعدی: استراحت ${Fa.digits(nextStart - endMin)} دقیقه تا $at، بعد $nextWhat"
            else -> "بعدی: ساعت $at، $nextWhat"
        }
    }

    const val TO_START = "تا شروع"
    const val TO_END = "تا پایان"

    /** the state of a session at [nowMs]; [startedAt] = the real start the student confirmed (null = not confirmed) */
    fun state(nowMs: Long, startMs: Long, endMs: Long, startedAt: Long?): State = when {
        startedAt != null -> if (nowMs >= endMs) State.ENDED else State.RUNNING
        nowMs >= endMs -> State.ENDED
        nowMs < startMs -> State.BEFORE
        nowMs - startMs > LATE_MIN * 60_000L -> State.LATE
        else -> State.DUE
    }

    /** the status words; [withCountdown] = a countdown is drawn right after them, so they end with what it counts to */
    fun status(s: State, startClock: String, withCountdown: Boolean = true): String = when (s) {
        State.BEFORE -> "هنوز شروع نشده" + if (withCountdown) "، $TO_START" else ""
        State.DUE -> "وقت شروع است؛ هنوز تأیید نکردی" + if (withCountdown) "، $TO_END" else ""
        State.LATE -> "از ${startClock} شروع شده؛ هنوز تأیید نکردی" + if (withCountdown) "، $TO_END" else ""
        State.RUNNING -> "در حال مطالعه" + if (withCountdown) "، $TO_END" else ""
        State.ENDED -> "وقتش تمام شد؛ چقدر انجام شد؟"
    }

    fun actions(s: State): List<NotifCard.Act> = when (s) {
        State.BEFORE, State.DUE, State.LATE -> ACTS_DUE
        State.RUNNING -> ACTS_RUNNING
        State.ENDED -> ACTS_END
    }

    /** what the countdown counts to (null = no countdown) */
    fun countdownTo(s: State, startMs: Long, endMs: Long): Long? = when (s) {
        State.BEFORE -> startMs
        State.DUE, State.LATE, State.RUNNING -> endMs
        State.ENDED -> null
    }

    fun kind(s: State, last: Boolean): NotifCard.Kind = when (s) {
        State.BEFORE -> NotifCard.Kind.BEFORE
        State.DUE -> NotifCard.Kind.START
        State.LATE, State.RUNNING -> NotifCard.Kind.RUNNING
        State.ENDED -> if (last) NotifCard.Kind.DAY_END else NotifCard.Kind.BREAK
    }

    /** «۱۶:۱۵ تا ۱۶:۴۹» as one bidi-safe unit */
    fun range(startMin: Int, endMin: Int): String = NotifStd.range(Fa.clock(startMin), Fa.clock(endMin))!!

    /** the start alert is pointless when the session is nearly over (its end card follows) */
    fun startAlertUseful(nowMs: Long, endMs: Long): Boolean = endMs - nowMs >= TOO_LATE_LEFT_MIN * 60_000L

    /**
     * the card of one session. [what] = subject + lesson + amount; [startMin]/[endMin] = the real clock range (the confirmed
     * start + minutes once started); [next] = «بعدی …» line (end card only); [lastOfDay] picks the end channel.
     */
    fun card(s: State, what: String, startMin: Int, endMin: Int, startMs: Long, endMs: Long, subject: String?, blockId: Long,
             next: String? = null, lastOfDay: Boolean = false, icon: String? = null, nextSubject: String? = null): NotifCard {
        val st = status(s, Fa.clock(startMin))
        return NotifCard(kind(s, lastOfDay), title(s, what), "", next?.takeIf { s == State.ENDED }, subject,
            countdownTo = countdownTo(s, startMs, endMs), actions = actions(s), icon = icon, nextSubject = nextSubject,
            what = title(s, what), whenRange = range(startMin, endMin), status = st, blockId = blockId)
    }

    /**
     * the break after a logged session (its own card, never mixed into a study card): «استراحت تا ۱۷:۰۵» with the next
     * session under it and the countdown to its start; or «برنامه‌ی امروز تمام شد» with tomorrow's first session.
     * [loggedLine] = one short word on what was recorded («ثبت شد: کامل»).
     */
    fun breakCard(loggedLine: String, nextWhat: String?, nextStartMin: Int?, nextEndMin: Int?, nextStartMs: Long?, nextDayOffset: Int,
                  nextSubject: String?, nextBlockId: Long?, nowMin: Int = -1): NotifCard {
        if (nextWhat == null || nextStartMin == null || nextEndMin == null || nextStartMs == null)
            return NotifCard(NotifCard.Kind.BREAK, "برنامه‌ی امروز تمام شد", "", null, "break",
                what = "برنامه‌ی امروز تمام شد", whenRange = null, status = loggedLine)
        val at = Fa.clock(nextStartMin)
        val today = nextDayOffset == 0
        val rest = today && (nowMin < 0 || nextStartMin - nowMin <= 45)
        val head = if (rest) "استراحت تا $at" else if (today) "جلسه‌ی بعدی ساعت $at" else if (nextDayOffset == 1) "برنامه‌ی امروز تمام شد؛ فردا ساعت $at" else "جلسه‌ی بعدی ساعت $at"
        val st = if (today) "$loggedLine؛ $TO_START جلسه‌ی بعدی" else loggedLine
        val nextLine = "بعدی: $nextWhat · " + Fa.clock(nextStartMin) + " تا " + Fa.clock(nextEndMin)
        return NotifCard(NotifCard.Kind.BREAK, head, "", nextLine, if (today) "break" else nextSubject,
            countdownTo = nextStartMs.takeIf { today }, actions = if (today) ACTS_NEXT else emptyList(), nextSubject = nextSubject,
            what = head, whenRange = null, status = st, blockId = nextBlockId)
    }

    /** the line under the title: «۱۶:۱۵ تا ۱۶:۴۹ · در حال مطالعه، تا پایان» (when first, then the status) */
    fun line(c: NotifCard, withCountdown: Boolean = true): String {
        val st = c.status?.let { if (withCountdown) it else it.removeSuffix("، $TO_END").removeSuffix("، $TO_START") }
        return listOfNotNull(c.whenRange, st).joinToString(" · ")
    }

    /** a session card as the notification's text lines: title = what; line = when · status; expanded = the next session */
    fun lines(c: NotifCard, withCountdown: Boolean = true): NotifLines.Lines =
        NotifLines.Lines(c.what.orEmpty(), line(c, withCountdown), null, listOfNotNull(c.next?.takeIf { it.isNotBlank() }))
}
