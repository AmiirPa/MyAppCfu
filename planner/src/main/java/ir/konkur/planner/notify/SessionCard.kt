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

    /* MyAppCfu 2026-12-22 (the user: «اعلان‌ها گنگ و بی‌هدف»): buttons say exactly what they do */
    val ACTS_DUE = listOf(NotifCard.Act("شروع", "start", true), NotifCard.Act("${Fa.digits(SNOOZE_MIN)} دقیقه بعد", "snooze"), NotifCard.Act("رد کن", "missed"))
    val ACTS_RUNNING = listOf(NotifCard.Act("تمام کردم", "done", true), NotifCard.Act("${Fa.digits(10)} دقیقه بیشتر", "ext10"), NotifCard.Act("توقف", "stop"))
    val ACTS_END = listOf(NotifCard.Act("کامل خوندم", "done", true), NotifCard.Act("نصفه", "partial_quick"), NotifCard.Act("نخوندم", "missed"))
    /** the break / next card: start the next session early */
    val ACTS_NEXT = listOf(NotifCard.Act("شروع زودتر", "start", true))

    const val TO_START = "تا شروع"
    const val LEFT = "مانده"

    private val GRADES = listOf("دهم", "یازدهم", "دوازدهم", "هفتم", "هشتم", "نهم", "۱۰", "۱۱", "۱۲")
    private fun tidy(s: String) = s.replace('\u00A0', ' ').replace(Regex("\\s+"), " ").trim().trim('·', '—', '،', ':', ' ')

    /**
     * WHAT: «اقتصاد دهم — تحلیل ۵ تست غلط درس ۱: کسب و کار» — the book / subject [head] once, then the task without it.
     * When the phrase names the head with its grade («اقتصاد» + «اقتصاد دهم»), the grade stays with the head.
     */
    fun what(head: String?, phrase: String): String {
        val p = tidy(phrase)
        var h = head?.let { tidy(it) }?.takeIf { it.isNotBlank() } ?: return p
        var i = p.indexOf(h)
        // a partial word («عربی» inside «عربیِ…») is not the head
        while (i >= 0 && i + h.length < p.length && p[i + h.length] != ' ' && p[i + h.length] != ':' && p[i + h.length] != '،') i = p.indexOf(h, i + 1)
        if (i < 0) return if (p.isBlank()) h else "$h — $p"
        val after = p.substring(i + h.length).trimStart()
        GRADES.firstOrNull { after.startsWith("$it ") || after == it || after.startsWith("$it:") }?.let { g -> h = "$h $g" }
        val rest = tidy((p.substring(0, i) + " " + p.substring(i).removePrefix(h)).replace(Regex("\\s+"), " "))
        return if (rest.isBlank()) h else "$h — $rest"
    }

    /** «۱۶:۴۵» as a bidi-safe unit (left-to-right isolate) */
    fun clock(m: Int): String = Fa.clockIso(m)
    /**
     * «۱۶:۴۵ تا ۱۷:۱۰» (the user 2026-12-22: never a dash between two times): one right-to-left isolate holding two
     * left-to-right-isolated clocks and «تا» between non-breaking spaces — start on the right, never flipped next to a «:»,
     * never broken across lines
     */
    fun range(startMin: Int, endMin: Int): String = "${Fa.RLI}${clock(startMin)}\u00A0تا\u00A0${clock(endMin)}${Fa.PDI}"

    /** the short state word of the card header («صفر تا فرهنگیان · …») */
    fun badge(s: State): String = when (s) {
        State.BEFORE -> "یادآور جلسه"
        State.DUE -> "وقت شروع"
        State.LATE -> "دیر شده"
        State.RUNNING -> "در حال مطالعه"
        State.ENDED -> "جلسه تمام شد"
    }

    private val LESSON = Regex("(?:^|\\s)((?:درس|فصل|گفتار|بخش|مبحث|صفحه‌ی|صفحه|ص)\\s*[0-9۰-۹]+.*)$")

    /**
     * the user 2026-12-22 («... ۵ تست / غلط درس ۱: کسب و کار و / کارآفرینی» broke mid-phrase): the title as TWO fields —
     * line 1 = subject + activity («اقتصاد دهم — تحلیل ۵ تست غلط»), line 2 = the lesson («درس ۱: کسب و کار و کارآفرینی»).
     * No text is repeated or dropped: line1 + " " + line2 is the whole title (without the joining dash). No lesson part
     * (or nothing before it) → (title, null).
     */
    fun splitTitle(title: String): Pair<String, String?> {
        val t = title.replace('\u00A0', ' ').trim()
        val m = LESSON.find(t) ?: return t to null
        val g = m.groups[1] ?: return t to null
        val head = t.substring(0, g.range.first).trim().trimEnd('—', '-', '–', '،', ':', '·', ' ').trim()
        if (head.isBlank()) return t to null
        return head to g.value.trim()
    }

    /** «ریاضی دهم — درس ۲: معادله» → «ریاضی دهم»: the subject alone, for the one-line «بعدی» */
    fun headOf(what: String): String = what.substringBefore(" — ").let { splitTitle(it).first }.trim().ifBlank { what.trim() }
    fun minutes(n: Int): String = "${Fa.digits(n.coerceAtLeast(0))} دقیقه"

    /** the state of a session at [nowMs]; [startedAt] = the real start the student confirmed (null = not confirmed) */
    fun state(nowMs: Long, startMs: Long, endMs: Long, startedAt: Long?): State = when {
        startedAt != null -> if (nowMs >= endMs) State.ENDED else State.RUNNING
        nowMs >= endMs -> State.ENDED
        nowMs < startMs -> State.BEFORE
        nowMs - startMs > LATE_MIN * 60_000L -> State.LATE
        else -> State.DUE
    }

    /** STATUS (the expanded line): what is true now, in words — never a number the cells already show */
    fun status(s: State, startMin: Int): String = when (s) {
        State.BEFORE -> "جلسه‌ی بعدی؛ هنوز شروع نشده"
        State.DUE -> "وقت شروع است"
        State.LATE -> "از ساعت ${clock(startMin)} وقتش بود؛ هنوز شروع نکردی"
        State.RUNNING -> "در حال خواندن"
        State.ENDED -> "وقتش تمام شد؛ چقدر خوندی؟"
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

    /** the bottom-row parts of a session in state [s] (each its own cell) */
    fun cells(s: State, startMin: Int, endMin: Int, startMs: Long, endMs: Long): NotifCard.Cells {
        val to = countdownTo(s, startMs, endMs)
        val fixed = when (s) {
            State.BEFORE -> "شروع نشده"
            State.DUE, State.LATE, State.RUNNING -> "تا ${clock(endMin)}"
            State.ENDED -> "تمام شد ${clock(endMin)}"
        }
        return NotifCard.Cells("شروع ${clock(startMin)}", minutes(endMin - startMin), range(startMin, endMin),
            if (s == State.BEFORE) TO_START else LEFT, to, fixed)
    }

    fun kind(s: State, last: Boolean): NotifCard.Kind = when (s) {
        State.BEFORE -> NotifCard.Kind.BEFORE
        State.DUE -> NotifCard.Kind.START
        State.LATE, State.RUNNING -> NotifCard.Kind.RUNNING
        State.ENDED -> if (last) NotifCard.Kind.DAY_END else NotifCard.Kind.BREAK
    }

    /**
     * WHAT NEXT: «بعدی: استراحت ۱۰ دقیقه تا ۱۷:۰۵، بعد ریاضی …» / «بعدی: ساعت ۱۷:۰۵، ریاضی …» / «بعدی: فردا ساعت ۰۷:۰۰، …» /
     * «برای امروز جلسه‌ی دیگری نمانده». [nextDayOffset] 0 = today, 1 = tomorrow, …
     */
    fun nextLine(endMin: Int, nextWhat: String?, nextStart: Int?, nextDayOffset: Int): String {
        if (nextWhat == null || nextStart == null) return "برای امروز جلسه‌ی دیگری نمانده"
        // MyAppCfu 2026-12-22: ONE clean line — the subject only («بعدی: استراحت ۱۰ دقیقه، بعد ریاضی دهم»), the clock isolated
        val at = Fa.clockIso(nextStart)
        val head = headOf(nextWhat)
        return when {
            nextDayOffset == 1 -> "بعدی: فردا ساعت $at، $head"
            nextDayOffset > 1 -> "بعدی: ساعت $at، $head"
            nextStart - endMin in 1..45 -> "بعدی: استراحت ${Fa.digits(nextStart - endMin)} دقیقه، بعد $head"
            else -> "بعدی: ساعت $at، $head"
        }
    }

    /** the start alert is pointless when the session is nearly over (its end card follows) */
    fun startAlertUseful(nowMs: Long, endMs: Long): Boolean = endMs - nowMs >= TOO_LATE_LEFT_MIN * 60_000L

    /**
     * the card of one session: NAME = [what] (subject + full lesson), cells = start / length / remaining, status in words,
     * [next] = what comes after it (every state). [lastOfDay] picks the end channel.
     */
    fun card(s: State, what: String, startMin: Int, endMin: Int, startMs: Long, endMs: Long, subject: String?, blockId: Long,
             next: String? = null, lastOfDay: Boolean = false, icon: String? = null, nextSubject: String? = null): NotifCard =
        NotifCard(kind(s, lastOfDay), what, "", next?.takeIf { it.isNotBlank() }, subject,
            countdownTo = countdownTo(s, startMs, endMs), actions = actions(s), icon = icon, nextSubject = nextSubject,
            what = what, whenRange = range(startMin, endMin), status = status(s, startMin), blockId = blockId,
            cells = cells(s, startMin, endMin, startMs, endMs), badge = badge(s))

    /**
     * the break after a logged session (its own card, the same parts): NAME «استراحت تا ۱۷:۰۵», cells «بعدی ۱۷:۰۵» / break
     * length / countdown to the next start, status = what was recorded, next = the next session in full. A later session
     * today: NAME «جلسه‌ی بعدی: …» with its own start / length; nothing left today: «برنامه‌ی امروز تمام شد» + tomorrow.
     */
    fun breakCard(loggedLine: String, nextWhat: String?, nextStartMin: Int?, nextEndMin: Int?, nextStartMs: Long?, nextDayOffset: Int,
                  nextSubject: String?, nextBlockId: Long?, nowMin: Int = -1): NotifCard {
        if (nextWhat == null || nextStartMin == null || nextEndMin == null || nextStartMs == null)
            return NotifCard(NotifCard.Kind.BREAK, "برنامه‌ی امروز تمام شد", "", null, null,
                what = "برنامه‌ی امروز تمام شد", whenRange = null, status = loggedLine,
                cells = NotifCard.Cells(null, null, null, null, null, null), badge = loggedLine)
        val at = clock(nextStartMin)
        val today = nextDayOffset == 0
        val rest = today && (nowMin < 0 || nextStartMin - nowMin <= 45)
        val nextLen = minutes(nextEndMin - nextStartMin)
        return when {
            // MyAppCfu 2026-12-22 (the user's mock «استراحت / بعدی: عربی یازدهم — ترجمهٔ درس ۳»): the title is what comes next,
            // the header says it is a break, the cells are its start / the break's length / the countdown
            rest -> NotifCard(NotifCard.Kind.BREAK, "بعدی: $nextWhat", "", null, "break",
                countdownTo = nextStartMs, actions = ACTS_NEXT, nextSubject = nextSubject,
                what = "بعدی: $nextWhat", whenRange = null, status = loggedLine, blockId = nextBlockId,
                cells = NotifCard.Cells("شروع $at", if (nowMin >= 0) minutes(nextStartMin - nowMin) else null, null, TO_START, nextStartMs, "ساعت $at"),
                badge = "استراحت · $loggedLine")
            today -> NotifCard(NotifCard.Kind.BREAK, "جلسه‌ی بعدی: $nextWhat", "", null, nextSubject,
                countdownTo = nextStartMs, actions = ACTS_NEXT, nextSubject = nextSubject,
                what = "جلسه‌ی بعدی: $nextWhat", whenRange = range(nextStartMin, nextEndMin), status = loggedLine, blockId = nextBlockId,
                cells = NotifCard.Cells("شروع $at", nextLen, range(nextStartMin, nextEndMin), TO_START, nextStartMs, "ساعت $at"), badge = loggedLine)
            else -> {
                val day = if (nextDayOffset == 1) "فردا" else "بعداً"
                NotifCard(NotifCard.Kind.BREAK, "برنامه‌ی امروز تمام شد", "", "$day: $nextWhat", nextSubject,
                    nextSubject = nextSubject, what = "برنامه‌ی امروز تمام شد", whenRange = null, status = loggedLine, blockId = nextBlockId,
                    cells = NotifCard.Cells("$day $at", nextLen, range(nextStartMin, nextEndMin), null, null, null), badge = loggedLine)
            }
        }
    }

    /** the parts as ONE line, only for surfaces that cannot hold separate cells (phone-font fallback, Live Update) */
    fun line(c: NotifCard, withCountdown: Boolean = true): String {
        val k = c.cells ?: return listOfNotNull(c.whenRange, c.status).joinToString(" · ")
        val left = if (withCountdown && k.leftTo != null) null else k.leftText
        return listOfNotNull(k.start, k.length, left).filter { it.isNotBlank() }.joinToString(" · ")
    }

    /** a session card as text lines: title = what; line = the cells; expanded = status, then what comes next */
    fun lines(c: NotifCard, withCountdown: Boolean = true): NotifLines.Lines =
        NotifLines.Lines(c.what.orEmpty(), line(c, withCountdown), null, listOfNotNull(c.status?.takeIf { it.isNotBlank() }, c.next?.takeIf { it.isNotBlank() }))
}
