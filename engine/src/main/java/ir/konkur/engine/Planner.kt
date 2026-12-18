package ir.konkur.engine

import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** One calendar day as the planner sees it. */
data class DayInfo(
    val epochDay: Long,
    /** net study minutes available (breaks not included) */
    val budget: Int,
    /** wall-clock windows in which blocks may be placed */
    val windows: List<TimeRange>,
    val holiday: String?,
    val off: Boolean,
    val phase: Phase
)

/**
 * Konkur 1406 humanities (+ Farhangian, + نهایی) study planner. Pure and deterministic: the same [PlanInput]
 * always yields the same [PlanResult]. Re-plan whenever anything changes (status logged, late start, early end,
 * skipped block, new available hours): unfinished work flows into the next free slot and the per-subject deadline
 * curves make the following days compensate.
 */
/** v5.1: تشریحی pass ladder of نهایی-only subjects (share of the first pass per pass; the last pass ends with a timed mock final) */
val FINAL_LADDER: List<Double> = listOf(1.0, 0.6, 0.4, 0.25, 0.15)
/** v6 (audit 12): video ≤ 35 % of the week in weeks 1–4 (aim 33 % so rounding stays under) */
const val VIDEO_WEEK_SHARE = 0.30
/** v6 (audit 2): first study minute on a school day */
const val SCHOOL_START = 16 * 60
private val SKILL_VIDEO = setOf("math", "arabic", "english")
/** v9: a first-pass lesson test 1–3 days after the reading */
const val TEST_GAP_MIN = 1
const val TEST_GAP_MAX = 3
/** v9 D: the smallest remainder a split first-pass lesson test may leave for a later window day (it is topped up to the
 *  standard block with whole questions when placed). HEURISTIC — engine choice, see notes/v9_constants.md */
const val LT_SPLIT_REMAINDER_MIN = 15
/** v6 (audit 26): «جبرانی» per day ≤ 15 % of the day's budget */
const val CATCHUP_SHARE = 0.15
/** v8: a نهایی exam day: nothing before 11:00, at most 120′ (the next exam's «شب امتحان») */
const val EXAM_DAY_FIRST = 11 * 60
const val EXAM_DAY_MAX = 120
/**
 * v9 checklist 7: ONE review schedule. «عادی» = the default [PlanSettings.reviewIntervals] = [Standards] = 0,1,3,7,14,30,60
 * (was 0,1,4,10,21,45 here beside 0,1,3,7,14,30,60 in the settings — two lists for the same thing). −14/−3 before each
 * final are FINAL_REVIEW_OFFSETS. Every pass (1, 2, 3) gets this chain; [ReviewLevels.minutes] gives every interval its duration.
 */
val REVIEW_OFFSETS: List<Int> = listOf(0, 1, 3, 7, 14, 30, 60)
val REVIEW_OFFSETS_V6: List<Int> = REVIEW_OFFSETS
/**
 * v7 «تعداد مرور». high (زیاد) = 0,1,2,4,7,12,20,35,60,90 then every 45 days; very_high (خیلی زیاد) adds 3 and 15 and
 * repeats every 30 days; normal (عادی) = [REVIEW_OFFSETS_V6]. Offsets are generated up to [horizonDays].
 */
object ReviewLevels {
    val LEVELS = listOf("normal" to "عادی", "high" to "زیاد", "very_high" to "خیلی زیاد")
    fun offsets(level: String, horizonDays: Int = 800): List<Int> {
        val (base, every) = when (level) {
            "normal" -> return REVIEW_OFFSETS_V6
            "very_high" -> listOf(0, 1, 2, 3, 4, 7, 12, 15, 20, 35, 60, 90) to 30
            else -> listOf(0, 1, 2, 4, 7, 12, 20, 35, 60, 90) to 45
        }
        val out = base.toMutableList()
        while (out.last() + every <= horizonDays) out += out.last() + every
        return out
    }
    /** short active review (offset ≤ 2) or a longer one with tests */
    fun isShort(interval: Int) = interval <= 2
    /** v9: the duration of the review at [interval] of a lesson worth [lessonMinutes]: offsets ≤ 2 = 10–15′ (۳ نکته بدون
     *  کتاب), later ones 15–20′ with ۱۰ تست — defined for EVERY interval of every level */
    fun minutes(interval: Int, lessonMinutes: Double): Int =
        if (isShort(interval)) (lessonMinutes * 0.10).roundToInt().coerceIn(10, 15) else (lessonMinutes * 0.12).roundToInt().coerceIn(15, 20)
}
/** v10 SARBAZ_TOP template rows (Sat, Sun–Tue, Wed, Thu, Fri) for plan weeks 1..4 and 5+ (sums 420, 795, 1245, 1560, 1800) */
val SARBAZ_ROWS: List<List<Int>> = listOf(
    listOf(30, 60, 30, 90, 90), listOf(45, 105, 60, 180, 195), listOf(60, 165, 75, 300, 315), listOf(75, 210, 90, 360, 405), listOf(90, 240, 90, 420, 480))
const val SARBAZ_FULL_DAY = 600
/** v10 research review chain (cumulative days after the reading): R1, R2, R3, R4; maintenance after it */
val V10_CHAIN: List<Int> = listOf(1, 3, 7, 21)
/** v5.1: days before each نهایی exam with a spaced review block of that book */
val FINAL_REVIEW_OFFSETS: List<Int> = listOf(14, 3)

class Planner(private val data: StudyData, private val sectionsApplied: Boolean = false) {
    /** v15.2 «حذف یک بخش از درس»: a planner over the data with the student's dropped sections taken out of the Konkur pages */
    @Volatile private var sectionCache: Pair<Set<String>, Planner>? = null
    private fun forSections(keys: Set<String>): Planner = sectionCache?.takeIf { it.first == keys }?.second
        ?: Planner(SectionDrops.apply(data, keys), true).also { sectionCache = keys to it }
    private fun delegate(input: PlanInput): Planner? = if (!sectionsApplied && input.settings.droppedSections.isNotEmpty()) forSections(input.settings.droppedSections) else null

    /** v11: the data, for the post-steps (V7Day) */
    internal val data0: StudyData get() = data
    internal val dataV5: StrategyV5 get() = data.v5
    /** v7: read-only access for the post-passes (titles, first touch, audits) */
    val studyData: StudyData get() = data
    internal val std: Standards get() = data.standards

    /* ======================= public helpers ======================= */

    fun konkurDay(settings: PlanSettings): Long =
        (JalaliDate.parseOrNull(settings.konkurDateOverrideJalali) ?: data.konkurDate).toEpochDay()

    fun nahaeiEnabled(profile: UserProfile, settings: PlanSettings): Boolean =
        settings.includeNahaei ?: (profile.role == Role.STUDENT || profile.gpaImprovement)

    fun coefficient(s: Subject, target: Target): Double = when (target) {
        Target.KONKUR -> s.coefficient
        Target.FARHANGIAN -> s.coefficientFarhangian ?: s.coefficient
        Target.BOTH -> max(s.coefficient, s.coefficientFarhangian ?: 0.0)
    }

    /** subject without Konkur questions for this target (عمومی): planned only for نهایی */
    /**
     * v9 row 53 / 53b: in-class study windows of [day] — on a school / teaching day only, inside the school window
     * (the routine's teaching / busy time): the timetable's canStudy periods (exact minutes), else the weekday's
     * [InClassSlot] (its minutes from its start, inside its range). Only light book work goes there (textbook reading,
     * spaced reviews, short untimed lesson tests; never a video or a timed test).
     */
    fun inClassWindows(day: Long, input: PlanInput): List<TimeRange> {
        val p = input.profile
        if (p.schoolTimetable.isEmpty() && p.inClassMinutes.isEmpty()) return emptyList()
        if (input.overrides[day]?.cancelled == true) return emptyList()
        val r = runCatching { routine(day, input) }.getOrNull() ?: return emptyList()
        if (!r.type.isSchool || r.online) return emptyList()
        val school = r.items.filter { it.kind == "teaching" || it.kind == "busy" }.map { TimeRange(it.start, it.end) }
        if (school.isEmpty()) return emptyList()
        val wd = Fa.WEEK.indexOf(LocalDate.ofEpochDay(day).dayOfWeek)
        // v9 engine4 (main 21:09, the user): a free period counts as study time — marked «می‌شود خواند» or named like one (زنگ ورزش، هنر …)
        val raw = p.schoolTimetable[wd]?.filter { (it.canStudy || isFreePeriod(it.className)) && it.end > it.start }?.map { TimeRange(it.start, it.end) }
            ?: p.inClassMinutes[wd]?.takeIf { it.minutes > 0 }?.let { listOf(TimeRange(it.start, min(it.end, it.start + it.minutes))) }
            ?: return emptyList()
        return mergeRanges(raw.flatMap { w -> school.mapNotNull { s -> val a = max(w.start, s.start); val b = min(w.end, s.end); if (b - a >= 10) TimeRange(a, b) else null } })
    }

    /** a school period the student can study in by its name: ورزش / تربیت بدنی، هنر، زنگ آزاد / خالی، پرورشی، مطالعه */
    fun isFreePeriod(name: String): Boolean { val n = Fa.text(name).replace('\u200c', ' ')
        return FREE_PERIOD_WORDS.any { n.contains(it) } }

    /** v9 row 51: the goal «تعداد دور» as the planner uses it (2..5) */
    fun passGoalOf(settings: PlanSettings): Int = settings.passesTarget.coerceIn(2, 5)
    fun isFinalOnly(s: Subject, target: Target): Boolean =
        !s.farhangianOnly && coefficient(s, target) <= 0.0 && s.konkurQuestions <= 0

    /** v15.2: a subject of the Konkur booklets (not نهایی-only, not Farhangian-only) */
    fun konkurSubjectId(sid: String, p: UserProfile): Boolean = data.subjectById[sid]?.let { !isFinalOnly(it, p.target) && !it.farhangianOnly } ?: false

    fun plannableBooks(s: Subject, profile: UserProfile, settings: PlanSettings = PlanSettings()): List<Book> {
        val all = data.booksOf(s.id)
        if (!isFinalOnly(s, profile.target)) return all.filter { it.inKonkur || it.grade == 0 || s.farhangianOnly }
        if (!nahaeiEnabled(profile, settings)) return emptyList()
        return all.filter { isNahaeiBook(it, profile) }
    }

    /** v3: a نهایی book in the plan: grade 12 always; grade 11 for ترمیم معدل with [UserProfile.retakeGrade11] (research list of effective courses) */
    fun isNahaeiBook(b: Book, profile: UserProfile): Boolean = b.isFinalExam && (b.grade == 12 ||
            (b.grade == 11 && profile.gpaImprovement && profile.retakeGrade11 && (b.id in data.v4.grade11Retake || data.v4.grade11Retake.isEmpty())))

    /** v3: نهایی خرداد ۱۴۰۶ window (settings → research v4 estimate 1406/03/02–03/31, editable) */
    fun nahaeiWindow(settings: PlanSettings): Pair<Long, Long> {
        val s = JalaliDate.parseOrNull(settings.nahaeiStartJalali)?.toEpochDay() ?: data.v4.nahaeiStart.toEpochDay()
        val e = JalaliDate.parseOrNull(settings.nahaeiEndJalali)?.toEpochDay() ?: data.v4.nahaeiEnd.toEpochDay()
        return s to max(s, e)
    }

    /** v3: auto-detected day type (holiday, نوروز, Thursday/Friday at home, school day, travel day) */
    fun dayTypeFor(day: Long, input: PlanInput): DayType = Routines.dayTypeFor(this, day, input)

    /** v3: the whole day's timeline (wake, ride, teaching, cooking, nap, study windows, sleep) */
    fun routine(day: Long, input: PlanInput): DayRoutine = Routines.forDay(this, data, day, input)

    fun activeSubjects(profile: UserProfile, excluded: Set<String> = emptySet(), settings: PlanSettings = PlanSettings()): List<Subject> =
        data.subjects.filter { s ->
            s.id !in excluded && plannableBooks(s, profile, settings).isNotEmpty() &&
                    (!s.farhangianOnly || profile.target != Target.KONKUR)
        }

    /** Priority = coefficient × Konkur question share × book difficulty × page volume × weakness. */
    fun priority(s: Subject, profile: UserProfile, settings: PlanSettings = PlanSettings()): Double {
        val books = plannableBooks(s, profile, settings)
        val lessons = books.flatMap { it.lessons }
        val final = isFinalOnly(s, profile.target)
        val coef = if (final) 2.5 else coefficient(s, profile.target).takeIf { it > 0 } ?: (s.coefficientFarhangian ?: 1.0)
        val share = if (final) 0.06 else (s.konkurQuestions.takeIf { it > 0 } ?: 15) / 160.0
        val diff = (lessons.map { it.difficulty }.average().takeIf { !it.isNaN() } ?: 3.0) / 3.0
        val pages = lessons.sumOf { (if (final) it.nahaeiPages else it.konkurPages).size }.coerceAtLeast(30)
        val volume = sqrt(pages / 330.0)
        return coef * share * 10 * diff * volume * profile.levelOf(s.id).weakness
    }

    fun isHoliday(day: Long): Holiday? = data.holidays[day]

    /** v8: [day] is the date of one of the user's نهایی exams (only when نهایی is planned) */
    fun isFinalExamDay(day: Long, settings: PlanSettings): Boolean = settings.includeNahaei != false &&
        settings.finalExamDates.values.any { JalaliDate.parseOrNull(it)?.toEpochDay() == day }

    fun phases(settings: PlanSettings): List<Phase> {
        val kd = konkurDay(settings)
        val m = data.methodology.phases.associateBy { it.id }
        val nStart = JalaliDate.parseOrNull(settings.nowruzStartJalali)?.toEpochDay() ?: m["nowruz"]?.startEpochDay ?: JalaliDate(1405, 12, 22).toEpochDay()
        val nEnd = JalaliDate.parseOrNull(settings.nowruzEndJalali)?.toEpochDay() ?: m["nowruz"]?.endEpochDay ?: JalaliDate(1406, 1, 20).toEpochDay()
        val payeEnd = JalaliDate.parseOrNull(settings.payeEndJalali)?.toEpochDay() ?: (nStart - 1)
        val (nxS, nxE) = nahaeiWindow(settings)
        val list = mutableListOf(
            Phase("paye", "پایه: دور اول و یادگیری", null, payeEnd),
            Phase("nowruz", "نوروز طلایی", nStart, nEnd),
            Phase("jambandi", "جمع‌بندی", nEnd + 1, kd - 31)
        )
        list += Phase("final_exams", "ماه امتحانات نهایی", nxS - 30, nxE)
        list += Phase("last30", "۳۰ روز آخر: کنکورهای سال‌های قبل با زمان واقعی", kd - 30, kd - 15)
        list += Phase("last14", "۱۴ روز آخر: تورق سریع و آزمون", kd - 14, kd - 8)
        list += Phase("last7", "هفتهٔ آخر: فقط تورق و دفتر خطا", kd - 7, kd - 3)
        list += Phase("last2", "دو روز آخر: بدون مطلب جدید", kd - 2, kd - 1)
        list += Phase("konkur", "روز کنکور", kd, kd)
        return list
    }

    /** The most specific (shortest) phase containing [day]. */
    fun phaseOf(day: Long, settings: PlanSettings): Phase {
        val ps = phases(settings)
        return ps.filter { p -> (p.startEpochDay == null || day >= p.startEpochDay) && (p.endEpochDay == null || day <= p.endEpochDay) }
            .minByOrNull { (it.endEpochDay ?: 100_000L) - (it.startEpochDay ?: -100_000L) } ?: ps.last()
    }

    /** School break around نوروز (students and سرباز معلم have no classes). */
    internal fun schoolBreakDay(day: Long, settings: PlanSettings): Boolean = schoolBreak(day, settings)

    private fun schoolBreak(day: Long, settings: PlanSettings): Boolean {
        val n = phases(settings).first { it.id == "nowruz" }
        val s = n.startEpochDay ?: return false
        return day in (s + 5)..(s + 23)
    }

    /**
     * v10 (fix 4) SARBAZ_TOP day template, minutes by plan week (rows: Sat travel day, Sun–Tue school day, Wed half day,
     * Thu home, Fri home) — weeks 1–4 = 420 / 795 / 1245 / 1560′, week 5+ = 1800′ (school day 240′, Thu 420′, Fri 480′);
     * Nowruz school break and the summer (no school) = 600′ every home day. HEURISTIC (the user's sign-off pending).
     */
    fun templateMinutes(day: Long, input: PlanInput, type: DayType): Int? {
        if (!input.settings.v10 || type == DayType.SICK) return null
        val week = ((day - (input.planStartDay ?: input.startDay)).coerceAtLeast(0) / 7).toInt()
        if (!type.isSchool && (schoolBreak(day, input.settings) || Routines.inSummer(this, day, input.profile) || type == DayType.SUMMER_FULL)) return SARBAZ_FULL_DAY
        val row = SARBAZ_ROWS[min(week, SARBAZ_ROWS.size - 1)]
        return when (type) {
            DayType.TRAVEL_TO_SCHOOL, DayType.STUCK -> row[0]
            DayType.SCHOOL, DayType.HEAVY_WORK -> row[1]
            DayType.SCHOOL_THEN_HOME -> row[2]
            DayType.HOME_REVIEW -> row[4]
            else -> row[3]
        }
    }

    /** v9: the student's own minutes for [day] (PlanSettings.dailyMinutes, Saturday-first), null = routine target */
    fun userMinutes(day: Long, input: PlanInput): Int? {
        val l = input.settings.dailyMinutes ?: return null
        if (l.isEmpty()) return null
        val i = Fa.WEEK.indexOf(LocalDate.ofEpochDay(day).dayOfWeek).coerceAtLeast(0)
        return l.getOrElse(i) { l.last() }.coerceIn(0, 16 * 60)
    }

    fun dayInfo(day: Long, input: PlanInput): DayInfo {
        val p = input.profile
        val ov = input.overrides[day]
        val ds = p.dayOf(LocalDate.ofEpochDay(day).dayOfWeek)
        val hol = data.holidays[day]
        val phase = phaseOf(day, input.settings)
        val brk = (p.role == Role.STUDENT || p.role == Role.SOLDIER_TEACHER) && schoolBreak(day, input.settings)
        val off = ov?.dayOff ?: (ds.isOff || hol != null || brk)
        if (ov?.cancelled == true) return DayInfo(day, 0, emptyList(), hol?.title, off, phase)
        if (p.sarbazActive) return sarbazDayInfo(day, input, phase)
        // v15.1 «مدرسه غیرحضوری»: on a school (busy) day the student's online classes are the busy time instead of the school hours
        val onlineDay = !off && ds.busy.isNotEmpty() && p.onlineSchool.activeOn(day)
        val busy = if (onlineDay) p.onlineSchool.classesOn(day).map { TimeRange(it.start, it.end) } else ds.busy
        var windows: List<TimeRange> = when {
            ov?.windows != null -> ov.windows
            ds.windows.isNotEmpty() && (!off || ds.isOff) && !onlineDay -> ds.windows
            else -> {
                val sleep = if (p.sleepMinute > p.wakeMinute) p.sleepMinute else 24 * 60
                var w = listOf(TimeRange(p.wakeMinute + 30, min(sleep - 30, 24 * 60 - 1)))
                if (!off) for (b in busy) w = subtract(w, TimeRange(b.start, b.end + if (onlineDay) 10 else 30))
                p.lunch?.let { w = subtract(w, it) }
                p.dinner?.let { w = subtract(w, it) }
                w
            }
        }
        if (!off && ov?.windows == null) for (b in busy) windows = subtract(windows, b)
        val budget0 = ov?.totalMinutes ?: ((userMinutes(day, input) ?: if (off) max(ds.studyMinutes, p.holidayStudyMinutes) else ds.studyMinutes) + (ov?.deltaMinutes ?: 0))
        // v5: progressive load curve (never above the day's own budget)
        // v13.1 «اعمال»: the extra minutes come on top of the ramp (never cut by it)
        val budget = Load.cap(data, input, day, dayTypeFor(day, input), budget0).let { if (it > 0 && ov?.totalMinutes == null) it + input.settings.extraDailyMinutes.coerceIn(0, 600) else it }
        return finishInfo(day, input, windows, budget, hol?.title, off, phase, 0.85)
    }

    /** v3: start exactly at the minute (no rounding), end-of-day clip, Konkur-eve caps, breaks room */
    private fun finishInfo(day: Long, input: PlanInput, w0: List<TimeRange>, budget0: Int, hol: String?, off: Boolean, phase: Phase, focus: Double): DayInfo {
        var windows = w0
        val ov = input.overrides[day]
        ov?.endAt?.let { e -> windows = windows.mapNotNull { r -> if (r.start >= e) null else TimeRange(r.start, min(r.end, e)) } }
        var share = 1.0
        val fresh = input.freshStartMinute?.takeIf { day == (input.planStartDay ?: input.startDay) }
        if (fresh != null) {
            // v6 fresh start: pro-rate the first day's minutes to the wall time left; open a window until 22:30 when none is left
            val whole = windows.filter { it.minutes >= 10 }
            share = FreshStart.remainingShare(whole, fresh)
            val left = whole.sumOf { r -> if (r.end <= fresh) 0 else r.end - max(r.start, fresh) }
            if (left < 20 && FreshStart.FIRST_DAY_END - fresh >= 20) {
                windows = listOf(TimeRange(fresh, FreshStart.FIRST_DAY_END))
                share = ((FreshStart.FIRST_DAY_END - fresh).toDouble() / max(60, whole.sumOf { it.minutes })).coerceIn(0.6, 1.0)
            }
        }
        if (day == input.startDay && (input.startMinute > 0 || fresh != null)) {
            val sm = max(input.startMinute, if (day == input.startDay) fresh ?: 0 else 0)
            windows = windows.mapNotNull { r -> if (r.end <= sm) null else TimeRange(max(r.start, sm), r.end) }
        }
        // v6: protected sleep — nothing before waking, nothing in the 30′ wind-down before bed (SleepRules)
        // v13.1 (the user: «نه، همین الان بچین» — nothing forced except study): windows the student set for the day by hand (an
        // override, e.g. «از الان» past bedtime) are his choice and are not clipped by the sleep rule
        if (ov?.windows == null) windows = SleepRules.clip(input.profile, windows)
        // v7: optional prayer slots stay free of study
        if (input.settings.prayerSlots) for (ps in PrayerTimes.slots(day, input.profile.wakeMinute, place = PrayerTimes.placeOf(input.profile.homeCity))) windows = subtract(windows, TimeRange(ps.start, ps.end))
        // merge (MyAppCfu): hand-added sessions («جلسه‌ی دستی») keep their time; generated sessions go around them
        val fixed = ov?.fixed.orEmpty().filter { it.end > it.start }
        for (f in fixed) windows = subtract(windows, f)
        windows = windows.filter { it.minutes >= 10 }.sortedBy { it.start }
        var budget = if (share < 1.0) (budget0 * share).toInt() else budget0
        budget -= fixed.sumOf { it.end - it.start }
        if (day == input.startDay) budget -= input.usedToday
        val kd = konkurDay(input.settings)
        if (day >= kd) budget = 0
        if (day == kd - 1) budget = min(budget, 60)
        if (day == kd - 2) budget = min(budget, 90)
        // v8 (audit): a نهایی exam day is not a normal day — the exam is 07:30–~10:00, then rest; at most the next exam's
        // «شب امتحان» (≤ 120′) from 11:00
        if (isFinalExamDay(day, input.settings)) {
            windows = windows.mapNotNull { r -> if (r.end <= EXAM_DAY_FIRST) null else TimeRange(max(r.start, EXAM_DAY_FIRST), r.end) }.filter { it.minutes >= 10 }
            budget = min(budget, EXAM_DAY_MAX)
        }
        // breaks need room: at most ~85–90% of the wall time is focus
        val wall = windows.sumOf { it.minutes }
        budget = min(budget, (wall * focus).toInt()).coerceAtLeast(0)
        // MyAppCfu «مدل برنامه»: «سبک» plans ≈ 70% of the minutes; every style leaves its own breaks room in the windows ([PlanStyle.focus])
        val style = PlanStyle.of(input.settings.planStyle)
        if (style.load < 1.0) budget = (budget * style.load).toInt()
        style.focus?.let { f -> budget = min(budget, (wall * f).toInt()) }
        return DayInfo(day, budget, windows, hol, off, phase)
    }

    private fun sarbazDayInfo(day: Long, input: PlanInput, phase: Phase): DayInfo {
        val ov = input.overrides[day]
        val r = routine(day, input)
        var windows = ov?.windows ?: r.studyWindows
        // v7: «از الان» windows never pull study into the school / teaching hours of a school day
        // v13.1: an evening window chosen by hand (from 18:00 on, e.g. «نه، همین الان بچین» at 23:06) is kept as is
        if (ov?.windows != null && r.type.isSchool && ov.windows.any { it.start < 18 * 60 }) windows = windows.flatMap { w -> r.studyWindows.mapNotNull { s ->
            val a = max(w.start, s.start); val b = min(w.end, s.end); if (b - a >= 10) TimeRange(a, b) else null } }
        // v10 (fix 4): the SARBAZ_TOP day template is the budget (own hours still win)
        val tpl = templateMinutes(day, input, r.type)
        var budget = ov?.totalMinutes ?: ((userMinutes(day, input)?.takeIf { r.type != DayType.SICK } ?: tpl ?: Routines.budgetOf(r, ov?.budgetLevel)) + (ov?.deltaMinutes ?: 0))
        // v4: low energy → half the target (never under the floor); a nap is cut out of the windows
        if (ov?.totalMinutes == null && ov?.energy == 1) budget = min(budget, max(r.floor, (r.target * 0.55).toInt()))
        if (ov?.totalMinutes == null && ov?.energy == 3) budget = max(budget, min(r.ceiling, (r.target * 1.15).toInt()))
        ov?.nap?.let { n -> windows = windows.flatMap { w -> subtract(listOf(w), TimeRange(n.start, n.end + 10)) } }
        // v9 (window cap): with the student's own hours, a day whose study windows cannot hold those minutes opens its
        // «free» time (e.g. Friday 17:30–21:00) for study; teaching, rides, meals, nap and sleep stay protected.
        // What still does not fit is reported by [HoursFit] (never hidden).
        if ((userMinutes(day, input) != null || tpl != null || input.settings.extraDailyMinutes > 0) && ov?.windows == null && r.type != DayType.SICK && r.type != DayType.STUCK) {
            val wall = windows.sumOf { it.minutes }
            if (budget + input.settings.extraDailyMinutes > wall * 0.9) windows = mergeRanges(windows + r.items.filter { it.kind == "free" && it.end - it.start >= 30 }.map { TimeRange(it.start, it.end) })
        }
        // v6 (audit 2): on school days the study starts at 16:00 (30′ after lunch + nap, the mind leaves the class first)
        if (Load.active(input) && ov?.windows == null && r.type == DayType.SCHOOL && !r.online)
            windows = windows.mapNotNull { w -> if (w.end <= SCHOOL_START) null else TimeRange(max(w.start, SCHOOL_START), w.end) }
        // v5: progressive load curve by study level (never above the day type's own target)
        // v10: the template has its own 4-week ramp — the load curve does not cut it a second time
        if (tpl == null || userMinutes(day, input) != null) budget = Load.cap(data, input, day, r.type, budget)
        // v13.1 «اعمال»: extra minutes on every study day, after the ramp
        if (ov?.totalMinutes == null && r.type != DayType.SICK && budget > 0) budget += input.settings.extraDailyMinutes.coerceIn(0, 600)
        // research v5: no day is zero (20 minutes keeps the chain) — except a sick day the student marked
        if (r.type != DayType.SICK && ov?.cancelled != true) budget = max(budget, data.v5.floorNeverZero)
        return finishInfo(day, input, windows, budget, r.holiday, r.type.isHome, phase, 0.9)
    }

    /** v1 name kept for the app. */
    fun generate(input: PlanInput): PlanResult = plan(input)

    /** v9 row 55: the whole calculation behind the plan (available minutes, pass-1 need per subject, reserved later passes and reviews, passes that fit) */
    fun breakdown(input: PlanInput): PlanBreakdown = plan(input).breakdown ?: error("no breakdown (empty plan)")

    /** v6: every study day gets its timed test + analysis (DailyPractice); sleep is clipped in finishInfo */
    /** v11 «مباحث حذفی من»: what dropping [keys] ("bookId:lessonN") changes — two full plans (≈ 2 × a plan's time; call it off the
     *  main thread). The line reads like «با حذف این مبحث حدود ۱۲ ساعت آزاد شد؛ دور سوم از ۶۰٪ به ۷۵٪». */
    fun dropEffect(input: PlanInput, keys: Set<String>): DropEffect {
        val base = input.settings.droppedLessons - keys
        val before = plan(input.copy(settings = input.settings.copy(droppedLessons = base)))
        val after = plan(input.copy(settings = input.settings.copy(droppedLessons = base + keys)))
        fun need(r: PlanResult) = r.catalog.sumOf { it.minutes }
        val freed = (need(before) - need(after)).coerceAtLeast(0.0).roundToInt()
        val b = before.stats.passShares; val a = after.stats.passShares
        val ord = listOf("اول", "دوم", "سوم", "چهارم", "پنجم")
        // the pass that gains most (later passes first on a tie)
        val k = (0 until minOf(a.size, b.size, 4)).maxByOrNull { (a[it] - b[it]) * 1000 + it } ?: 0
        val gain = if (k < a.size && k < b.size && a[k] > b[k] + 0.005) "؛ دور ${ord[k]} از ${Fa.percent(b[k])} به ${Fa.percent(a[k])}" else "؛ درصد دورها تقریباً همان می‌ماند"
        val line = "با حذف ${if (keys.size == 1) "این مبحث" else "این ${Fa.digits(keys.size)} مبحث"} حدود ${Fa.duration(freed)} آزاد شد$gain"
        return DropEffect(freed, b, a, line)
    }

    /** v13.1: with [PlanSettings.fitAll] the FitAll solver (scaled durations, every lesson in every pass) runs [planOnce] */
    fun plan(input: PlanInput): PlanResult = delegate(input)?.plan(input) ?: (if (input.settings.fitAll) FitAll.plan(this, input) else planOnce(input)).let { r0 ->
        // MyAppCfu 2026-12-11: sessions start on whole 5 minutes inside the study windows ([TimeGrid]; «۱۶:۱۱ تا ۱۶:۴۵» → «۱۶:۱۵ تا ۱۶:۴۹»)
        val r1 = runCatching { TimeGrid.snap(r0) { day -> dayInfo(day, input).windows } }.getOrDefault(r0)
        // MyAppCfu «مدل برنامه»: each study window in the chosen style's session / break rhythm ([PlanStyles]; «خودکار» = as laid out)
        val style = PlanStyle.of(input.settings.planStyle)
        val r = if (style == PlanStyle.AUTO) r1 else runCatching { PlanStyles.apply(r1, style) { day -> dayInfo(day, input).windows } }.getOrDefault(r1)
        // v15.2: the plain coverage numbers (first read, short reviews, passes 2..4, the lessons that do not fit) ride on the stats
        runCatching { r.copy(stats = r.stats.copy(syllabus = Coverage.of(r, input, data))) }.getOrDefault(r)
    }

    /** v13.2: everything (5 passes with coverage targets, tests, reviews, mocks, نهایی) as one capacity problem — coverage at the
     *  student's minutes, the exact minimum extra minutes per study day for all targets, the time split ([CapacityPlan]) */
    fun capacityPlan(input: PlanInput, cfg: CapacityConfig = input.settings.capacityConfig): CapacityReport =
        CapacityPlan.solve(capacityInput(input, cfg))
    fun capacityInput(input: PlanInput, cfg: CapacityConfig = input.settings.capacityConfig): CapacityPlan.Input {
        val s = if (input.settings.fitAll) FitAll.base(input.settings).copy(fitScale = FitAll.S_MIN) else input.settings
        return PlanBuilder(this, data, input.copy(settings = s)).capacityInput(cfg)
    }

    fun planOnce(input: PlanInput): PlanResult = delegate(input)?.planOnce(input) ?: planOnceHere(input)
    private fun planOnceHere(input: PlanInput): PlanResult = PlanBuilder(this, data, input).run()
        .let { r -> if (CapacityFirst.on(input.settings)) r else runCatching { DailyPractice.apply(this, data, input, r) }.getOrDefault(r) }
        .let { r -> if (input.settings.v7Polish) runCatching { V7Day.polish(this, input, r) }.onFailure { if (System.getProperty("konkur.tgdebug") != null) it.printStackTrace() }.getOrDefault(r) else r }

    /* ======================= utils ======================= */

    internal fun mergeRanges(list: List<TimeRange>): List<TimeRange> {
        val out = mutableListOf<TimeRange>()
        for (r in list.sortedBy { it.start }) {
            val l = out.lastOrNull()
            if (l != null && r.start <= l.end) out[out.size - 1] = TimeRange(l.start, max(l.end, r.end)) else out += r
        }
        return out
    }

    internal fun subtract(list: List<TimeRange>, b: TimeRange): List<TimeRange> = list.flatMap { r ->
        if (!r.overlaps(b)) listOf(r) else listOfNotNull(
            if (b.start > r.start) TimeRange(r.start, b.start) else null,
            if (b.end < r.end) TimeRange(b.end, r.end) else null
        )
    }
}

/* =================================================================================================== */

private class Due(
    val itemId: String, val unitId: String, val subjectId: String, val title: String,
    val interval: Int, val dueDay: Long, val minutes: Int, val pass: Int
)

private class PendingAnalysis(val testUnit: WorkUnit, val fraction: Double, val tests: Int, val minutes: Int, val resized: Boolean)

internal const val IN_CLASS_NOTE = "داخل کلاس"
/** v9 engine4: school periods that are free study time by their name (زنگ ورزش، هنر and the like) */
internal val FREE_PERIOD_WORDS = listOf("ورزش", "تربیت بدنی", "هنر", "آزاد", "خالی", "پرورشی", "مطالعه", "کتابخانه")

private class Content(
    val subjectId: String?, val title: String, val portions: List<Portion>, val kind: TaskKind,
    val note: String? = null, val chainNext: Boolean = false
) {
    val minutes: Int get() = portions.sumOf { it.minutes }
}

internal class PlanBuilder(private val planner: Planner, private val data: StudyData, private val input: PlanInput) {
    private val std = data.standards
    private val profile = input.profile
    private val settings = input.settings
    private val start = input.startDay
    private val kd = planner.konkurDay(settings)
    private val nahaei = planner.nahaeiEnabled(profile, settings)
    private val nahaeiStart = planner.nahaeiWindow(settings).first
    private val nahaeiEnd = planner.nahaeiWindow(settings).second
    private val v4 = data.v4
    private val warnings = mutableListOf<String>()
    private val days: List<Long> = if (kd > start) (start until kd).toList() else emptyList()
    private val infos: Map<Long, DayInfo> = days.associateWith { planner.dayInfo(it, input) }
    /** v9 row 53: in-class study windows (school days, light book work only) */
    private val inClass: Map<Long, List<TimeRange>> = days.associateWith { planner.inClassWindows(it, input) }.filterValues { it.isNotEmpty() }
    private val capPrefix = DoubleArray(days.size + 1).also { a -> days.forEachIndexed { i, d -> a[i + 1] = a[i] + (infos[d]?.budget ?: 0) } }
    private val subjects = planner.activeSubjects(profile, input.excludedSubjects, settings)
    // v5: with the ramp, the levels.json spacing (0, 1, 3, 7, 21, 60) replaces the untouched default
    // v7: «تعداد مرور» (default زیاد); a custom reviewIntervals list still wins when the user set one
    private val intervals = (if (settings.reviewIntervals != PlanSettings().reviewIntervals) settings.reviewIntervals
        else if (settings.reviewLevel == "normal" && !settings.rampUp) settings.reviewIntervals
        else ReviewLevels.offsets(settings.reviewLevel))
        .filter { it >= 0 }.distinct().sorted().ifEmpty { std.reviewIntervals }
    private val mainEnd: Long = min(JalaliDate.parseOrNull(settings.mainPassesEndJalali)?.toEpochDay() ?: (kd - 15), kd - 15)
    private val strategy = data.strategy
    private val nowruzStart = planner.phases(settings).first { it.id == "nowruz" }.startEpochDay ?: JalaliDate(1405, 12, 22).toEpochDay()
    private val nowruzEnd = planner.phases(settings).first { it.id == "nowruz" }.endEpochDay ?: JalaliDate(1406, 1, 20).toEpochDay()
    private val examDates: Map<String, Long> = settings.finalExamDates.mapNotNull { (k, v) -> JalaliDate.parseOrNull(v)?.let { k to it.toEpochDay() } }.toMap()
    /** v10 (fix 5): the ترمیم معدل phase [first exam − nahaeiLeadDays, last exam] (null = no نهایی exam dates / not v10) */
    private val nahaeiPhase: LongRange? = if (!settings.v10 || !nahaei || examDates.isEmpty()) null
        else (examDates.values.min() - settings.nahaeiLeadDays)..examDates.values.max()
    /** v10: the day pass 1 of the Konkur subjects is paced to end by */
    private val pass1Target: Long = (examDates.values.minOrNull()?.takeIf { nahaei }?.minus(settings.pass1EndBeforeFinalsDays) ?: (kd - 60)).coerceIn(start + 28, kd - 3)

    private fun idx(day: Long) = (day - start).toInt().coerceIn(0, days.size)
    private fun cap(from: Long, toIncl: Long): Double = if (toIncl < from) 0.0 else capPrefix[idx(toIncl + 1)] - capPrefix[idx(from)]

    /* ---------------- levels / per-subject constants ---------------- */
    private fun level(sid: String) = profile.levelOf(sid)
    private fun arozZero() = "aroz" in profile.zeroTopics || level("literature") == Level.ZERO
    private fun isSkill(sid: String) = sid == "math" || sid == "arabic"
    /** v9 row 51: videos only where the level is zero / very weak in math, Arabic, English (and عروض, see hasVideo) */
    private fun videoSubject(sid: String) = (sid == "math" || sid == "arabic" || sid == "english") && (level(sid) == Level.ZERO || level(sid) == Level.VERY_WEAK)
    private fun videoMandatory(sid: String) = settings.videosRequired && videoSubject(sid)
    // v9 engine4: researched solve / analysis minutes per learning test (standards.json «reading_rates_v9»; «از صفر» values,
    // another level keeps the old level ratio); without the table the old rule (pacing × level factor, analysis ratio by level)
    // the table is the «از صفر» value; another level keeps the old rule, never slower than «از صفر» (same as Standards.mpp)
    private fun learnPerTest(sid: String, lv: Level): Double {
        val old = std.pacingMinutes(sid) * (std.learningSolveFactor[lv] ?: 2.0)
        val t = std.testMinutesZero(sid) ?: return old
        return if (lv == Level.ZERO) t.first else min(old, t.first)
    }
    private fun anRatio(sid: String, lv: Level): Double {
        val old = std.analysisLearning[lv] ?: 1.0
        val t = std.testMinutesZero(sid) ?: return old
        val zero = t.second / t.first
        return if (lv == Level.ZERO) zero else min(old, zero)
    }
    private fun timedPerTest(sid: String, day: Long?): Double {
        val ramp = if (day == null) std.timedRampStart else {
            val left = (kd - day).toDouble()
            (1.0 + (std.timedRampStart - 1.0) * (left / 120.0).coerceIn(0.0, 1.0))
        }
        return std.pacingMinutes(sid) * ramp
    }
    private fun analysisCap(perTest: Double) = max(std.maxSolvePlusAnalysis - perTest, 0.8)
    private fun heaviness(sid: String): Double {
        val base = when (sid) {
            "math" -> 1.0; "arabic" -> 0.95; "literature" -> if (arozZero()) 0.92 else 0.85; "philosophy_logic" -> 0.8
            "english" -> 0.75; "economy" -> 0.65; "psychology", "sociology" -> 0.5; "history" -> 0.45; "geography" -> 0.4
            "farsi" -> 0.45; "dini" -> 0.3; else -> 0.5
        }
        return base + (level(sid).weakness - 1.0) * 0.2
    }
    private fun blockRule(sid: String?): BlockRule {
        val r = std.block(if (sid == null) avgLevel() else level(sid))
        // MyAppCfu «مدل برنامه»: a chosen style lays blocks of its session length (pomodoro two sessions), so they split into whole sessions
        val custom = sid?.let { profile.blockMinutesBySubject[it] } ?: PlanStyle.of(settings.planStyle).engineBlock ?: profile.sessionMinutes.takeIf { it > 0 }
        val b0 = (custom ?: r.block).coerceIn(settings.minBlockMinutes.coerceAtLeast(40), 90)
        // v5: short blocks in the first weeks of the level (25–35 for شدیداً ضعیف), level block range afterwards
        val b = dayBlock?.let { rg -> b0.coerceIn(rg.first, rg.last) } ?: b0
        val brk = if (profile.breakMinutes > 0) profile.breakMinutes.coerceIn(10, 15) else r.brk
        return r.copy(block = b, brk = brk, longBreak = profile.longBreakMinutes.coerceIn(20, 30).takeIf { profile.longBreakMinutes != 25 } ?: r.longBreak)
    }
    /** v5: block bounds of the day being simulated (null = standard table) */
    private var dayBlock: IntRange? = null
    /** v5: minimum length of a reading/test block today (40 normally, the level's short block in the first weeks) */
    private val MB: Int get() = dayBlock?.first?.coerceAtMost(40) ?: 40
    private fun slack(soft: Int): Int = dayBlock?.let { max(0, it.last - soft) } ?: 15
    /** v5: rampup.json row of the day (null = no ramp) */
    private var rampRow: RampWeek? = null
    private fun unlocked(unitId: String): Boolean = unitsById[unitId]?.finished == true
    private fun anyRead(sid: String): Boolean = unitsById.values.any { it.subjectId == sid && it.kind == TaskKind.READ_TEXTBOOK && it.book != null && it.doneAmt > 0 }
    private fun lessonsRead(sid: String): Int = unitsById.values.count { it.subjectId == sid && it.kind == TaskKind.READ_TEXTBOOK && it.pass <= 1 && it.finished }
    /** v5 ramp (rampup.json content mix): Farhangian from week 5 for the weakest level (4/3/2/1 for stronger ones); سلامت from اسفند */
    private fun rampHeld(c: SubjectCtx, day: Long): Boolean {
        if (!Load.active(input)) return false
        val wk = Load.weekNo(data, input, day)
        val st = LoadCurve.levelOf(profile)
        if (c.subject.farhangianOnly) return wk < (data.levels.farhangianStartWeek[st] ?: when (st) { StudyLevel.BELOW_ZERO -> 6; StudyLevel.VERY_WEAK -> 5; StudyLevel.WEAK -> 4; StudyLevel.MEDIUM -> 3; StudyLevel.GOOD -> 2; else -> 1 })
        if (c.id == "salamat") return JalaliDate.ofEpochDay(day).let { it.year == 1405 && it.month < 12 }
        return false
    }
    private fun avgLevel(): Level {
        val l = subjects.filter { !planner.isFinalOnly(it, profile.target) }.map { level(it.id).ordinal }
        return if (l.isEmpty()) Level.MEDIUM else Level.entries[l.average().roundToInt().coerceIn(0, Level.entries.size - 1)]
    }

    /* ---------------- catalog ---------------- */
    private lateinit var ctxs: List<SubjectCtx>
    private val unitsById = HashMap<String, WorkUnit>()
    private var passes = 3
    private var passScale = 1.0
    private val sliceCursor = HashMap<String, Int>()
    /** "bookId:lesson" moved to the end of the queue because time is too short (lowest value per hour first) */
    private var deferred: Set<String> = emptySet()
    /** v9: the honest numbers behind the shortfall line (minutes per day) */
    internal var shortfall: Shortfall? = null
    internal var deferredSaved = 0
    private var shortfallPerDay3: Int? = null
    /** v9: feasibility lines with exact numbers — never filtered, rewritten or capped */
    private val honest = mutableListOf<String>()
    private var deferredCount = 0
    /** v9 row 51: the goal «تعداد دور», the minutes of passes 2..goal, and the last day pass-1 reading may take (its reserved share) */
    internal var passGoal = 4
    private var laterNeed = 0.0
    internal var p1Deadline: Long = Long.MAX_VALUE
    private val P1_SHARE = System.getProperty("konkur.p1share") != null
    private var fitPasses = 0
    internal var breakdown: PlanBreakdown? = null
    private var fitPassesFinals = 0
    private var perDayPasses: List<Int> = emptyList()
    private lateinit var sliceBooklets: List<PastBooklet>
    private lateinit var mockBookletsLate: List<PastBooklet>
    private lateinit var mockBookletsEarly: List<PastBooklet>

    private fun prepareBooklets() {
        // only the 2-booklet structure (1402+) has known absolute question numbers per subject
        val numbered = data.booklets.filter { it.subjectStart.isNotEmpty() && it.year >= 1402 }.sortedByDescending { it.year * 100 + (it.id.substringAfterLast('_').toIntOrNull() ?: 0) }
        mockBookletsLate = numbered.take(5)
        sliceBooklets = numbered.drop(5).ifEmpty { numbered }.reversed()
        mockBookletsEarly = data.booklets.filter { it.subjectStart.isEmpty() || it.year < 1402 }.sortedByDescending { it.year * 100 + (it.id.substringAfterLast('_').toIntOrNull() ?: 0) }
    }

    /** next past-Konkur slice of a subject: (booklet, qFrom, qTo, round) */
    private fun nextSlice(sid: String, full: Boolean): Triple<PastBooklet, IntRange, Int>? {
        val subj = data.subjectById[sid] ?: return null
        val list = mutableListOf<Pair<PastBooklet, IntRange>>()
        for (b in sliceBooklets) {
            val s0 = b.subjectStart[sid] ?: continue
            val n = b.questionsBySubject[sid] ?: subj.konkurQuestions
            if (n <= 0) continue
            if (full || n <= 15) list += b to (s0 until s0 + n)
            else { var q = s0; while (q < s0 + n) { val e = min(q + 10, s0 + n); list += b to (q until e); q = e } }
        }
        if (list.isEmpty()) return null
        val key = sid + if (full && subj.konkurQuestions > 15) "#f" else ""
        val i = sliceCursor.getOrDefault(key, 0)
        sliceCursor[key] = i + 1
        val round = i / list.size + 1
        if (round > 2) return null // a booklet is never solved more than twice; mixed talifi tests take over
        val (b, r) = list[i % list.size]
        return Triple(b, r, round)
    }

    private fun konkurSliceUnit(sid: String, pass: Int, full: Boolean, tag: String): WorkUnit? {
        val (b, r, round) = nextSlice(sid, full) ?: return null
        val subj = data.subjectById.getValue(sid)
        val per = timedPerTest(sid, null)
        val lv = level(sid)
        val n = r.last - r.first + 1
        return WorkUnit(
            id = "tk:$sid:${b.id}:${r.first}-${r.last}:$round", kind = TaskKind.TEST_KONKUR, subjectId = sid, pass = pass,
            title = "${subj.title} — ${Fa.digits(n)} تست ${b.label}",
            tests = n, perTest = per, booklet = b, qFrom = r.first, timed = true,
            analysisRatio = std.analysisTimed[lv] ?: 1.0, url = b.url,
            source = b.label + if (round > 1) "، بار ${Fa.digits(round)}" else "",
            note = tag
        )
    }

    private fun round5(x: Double) = max(5, ((x / 5).roundToInt()) * 5)
    /** v11 (the user 2026-12-06): pass-1 reading time includes the helper-book درسنامه ([ReadingConstants.DARSNAME_SKILL] /
     *  [ReadingConstants.DARSNAME_MEMO]); نهایی-only and Farhangian subjects unchanged */
    private val FARH_WHILE_P1 = 0.4
    /** v11 «مباحث حذفی من» (off while the freed time is measured) */
    private var ignoreDrops = false
    internal var droppedFreedMinutes = 0
    private fun dropped(key: String) = !ignoreDrops && key in settings.droppedLessons
    /** HEURISTIC (v11): share of a pass-1 lesson's study time that is its lesson test + analysis (research 40:60) */
    private val PASS1_TEST_SHARE_V11 = 0.4
    private val TRACE_DAY: String? = System.getProperty("konkur.v11trace")
    private fun darsnameFactor(sid: String, final: Boolean): Double {
        if (!settings.engineV11 || final) return 1.0
        // v13.1 FitAll (pending decision d, applied): no درسنامه time for memorization subjects
        if (settings.fitAll && SessionOrder.kindOf(sid) == SessionOrder.Kind.MEMO) return 1.0
        return when (SessionOrder.kindOf(sid)) { SessionOrder.Kind.SKILL -> 1 + ReadingConstants.DARSNAME_SKILL; SessionOrder.Kind.MEMO -> 1 + ReadingConstants.DARSNAME_MEMO; else -> 1.0 }
    }

    /**
     * v10 (fix 3, design §3.1): per-lesson weight of the later passes. w = coefficient × (1 + 2·errRate) (errRate = wrong +
     * blank of the lesson's logged pass-1 test, 0 without data), f = clamp(w / mean w, 0.4, 1.8) with the mean weighted by
     * the lesson's pass-1 reading minutes, renormalised so Σ pass-k reading = baseMult_k × Σ pass-1 reading. HEURISTIC.
     */
    private val laterWeights: Map<String, Double> by lazy {
        data class L(val key: String, val r: Double, val w: Double)
        val ls = subjects.filter { !planner.isFinalOnly(it, profile.target) }.flatMap { s ->
            val coef = planner.coefficient(s, profile.target).takeIf { it > 0 } ?: (s.coefficientFarhangian ?: 1.0)
            planner.plannableBooks(s, profile, settings).flatMap { b -> b.lessons.mapNotNull { l ->
                val pages = l.pagesFor(Scope.KONKUR)
                if (l.pagesKnown && pages.isEmpty()) return@mapNotNull null
                val key = "${b.id}:${l.n}"
                if (key in settings.droppedLessons) return@mapNotNull null
                val r = if (l.pagesKnown) pages.size * std.mpp(s.id, b.id, level(s.id)) else (l.minutesByLevel[level(s.id)] ?: ReadingConstants.UNKNOWN_LESSON_MIN.toInt()).toDouble()
                val tr = input.testResults["tt:$key:1"]
                val err = if (tr != null && tr.total > 0) (tr.wrong + tr.blank).toDouble() / tr.total else 0.0
                L(key, r.coerceAtLeast(1.0), coef * (1 + 2 * err))
            } }
        }
        if (ls.isEmpty()) return@lazy emptyMap()
        val sumR = ls.sumOf { it.r }
        val mean = ls.sumOf { it.r * it.w } / sumR
        val f = ls.associate { it.key to (it.w / mean).coerceIn(0.4, 1.8) }
        val z = sumR / ls.sumOf { it.r * f.getValue(it.key) }
        f.mapValues { it.value * z }
    }

    private fun buildCatalog(P: Int, scale: Double): List<SubjectCtx> {
        unitsById.clear(); sliceCursor.clear()
        val out = mutableListOf<SubjectCtx>()
        for (s in subjects) {
            val sid = s.id
            val lv = level(sid)
            val final = planner.isFinalOnly(s, profile.target)
            val books = planner.plannableBooks(s, profile, settings)
            val scope = if (final) Scope.NAHAEI else Scope.KONKUR
            val ctx = SubjectCtx(s, lv, planner.priority(s, profile, settings), heaviness(sid))
            val main = mutableListOf<WorkUnit>()
            val lessonsAll = books.flatMap { b -> b.lessons.map { b to it } }
            val avgPages = lessonsAll.map { it.second.pagesFor(scope).size }.filter { it > 0 }.average().takeIf { !it.isNaN() } ?: 8.0
            val owned = profile.ownedBooks.firstOrNull { it.subjectId == sid }
            val talifiSource = owned?.let { "«${Fa.text(it.name)}»" } ?: "کتاب تست/کمک‌درسی خودت"
            val testAdj = settings.testAdjust[sid] ?: 1.0

            // ---- foundation (پیش‌نیاز) ----
            if (settings.foundation) {
                val topics = when {
                    sid == "math" && (lv == Level.ZERO || lv == Level.VERY_WEAK) -> Foundation.MATH
                    sid == "arabic" && (lv == Level.ZERO || lv == Level.VERY_WEAK) -> Foundation.ARABIC
                    sid == "english" && (lv == Level.ZERO || lv == Level.VERY_WEAK) -> Foundation.ENGLISH
                    sid == "literature" && arozZero() -> Foundation.AROZ
                    else -> emptyList()
                }
                val f = if (lv == Level.ZERO) 1.0 else 0.8
                topics.forEachIndexed { i, t ->
                    val vid = "pre:$sid:${i + 1}:v"
                    // v7: no video unless the student watches videos for this subject («برای این درس فیلم می‌بینی؟» ≠ نه)
                    if (settings.videoPref[sid] != "no") main += WorkUnit(vid, TaskKind.VIDEO, sid, 0, "پیش‌نیاز — ${t.title}", footage = round5(t.videoMin * f), watch = watchFactor(lv),
                        instruction = "فیلم آموزشی پایه ${t.title.substringAfter("— ").trim()}")
                    main += WorkUnit("pre:$sid:${i + 1}:p", TaskKind.PREREQ, sid, 0, "پیش‌نیاز — ${t.title}", timeMinutes = round5(t.practiceMin * f).toDouble(),
                        instruction = t.instruction)
                }
            }

            // ---- ordering of lessons for pass 1 ----
            val ordered: List<Pair<Book, Lesson>> = orderLessons(sid, lv, books, scope)
            fun lessonTitle(b: Book, l: Lesson) = "${Texts.bookShort(b)} — درس ${Fa.digits(l.n)}: ${Fa.text(l.title)}"
            fun mpp(b: Book, l: Lesson, video: Boolean): Double {
                // v5: personal pace from the logs (PaceTracker, 0.6–2.0 × the standard)
                val base = std.mpp(sid, b.id, lv) * (1 + ReadingConstants.DIFFICULTY_STEP * (l.difficulty - 3)) * (input.paceFactors[sid]?.coerceIn(0.6, 2.0) ?: 1.0)
                return base * (if (video) ReadingConstants.VIDEO_READ_FACTOR else 1.0)
            }
            fun hasVideo(b: Book, l: Lesson): Boolean = settings.videoPref["$sid:${b.id}:${l.n}"]?.let { it != "no" } ?: (settings.videoPref[sid] != "no") && (videoMandatory(sid) || videoSubject(sid) ||
                    (sid == "literature" && l.topic == "aroz" && arozZero()) ||
                    profile.videos.any { it.subjectId == sid && (it.bookId == null || it.bookId == b.id) && (it.lessonN == null || it.lessonN == l.n) })

            var lessonCount = 0
            val pass1: List<WorkUnit> = buildList {
                for ((b, l) in ordered) {
                    val pages = l.pagesFor(scope)
                    val known = l.pagesKnown
                    if (known && pages.isEmpty()) continue // whole lesson excluded for this exam
                    if (!final && dropped("${b.id}:${l.n}")) continue // v11 «مباحث حذفی من»
                    lessonCount++
                    val key = "${b.id}:${l.n}"
                    // v3: lower-yield lessons come later as a compressed fast pass (shorter reading, fewer tests)
                    val fast = key in deferred
                    val fastF = if (fast) ReadingConstants.FAST_PASS_KEEP else 1.0
                    val video = hasVideo(b, l) && (!fast || videoMandatory(sid))
                    if (video && known) {
                        val user = profile.videos.firstOrNull { it.subjectId == sid && it.bookId == b.id && it.lessonN == l.n }
                        val (perLesson, _) = videoPerLesson(sid, l, lessonsAll.size)
                        val foot = user?.minutes ?: round5(perLesson * (pages.size / avgPages).coerceIn(0.6, 1.5))
                        // v3: no teacher or course names — «فیلم آموزشی درس X — دقیقه ۰ تا ۵۰»
                        add(WorkUnit("vd:$key", TaskKind.VIDEO, sid, 1, lessonTitle(b, l), book = b, lesson = l, scope = scope,
                            footage = foot, watch = watchFactor(lv), url = user?.url,
                            instruction = "فیلم آموزشی درس ${Fa.digits(l.n)} ${Texts.bookShort(b)}"))
                    }
                    if (known) {
                        add(WorkUnit("rd:$key:1", TaskKind.READ_TEXTBOOK, sid, 1, lessonTitle(b, l), book = b, lesson = l, scope = scope,
                            pages = pages, minPerPage = FitAll.readMpp(settings, mpp(b, l, video) * fastF * (if (key in profile.hostWeakLessons) CapacityFirst.HOST_WEAK_READ else if (key in profile.weakLessons) ReadingConstants.WEAK_LESSON_READ else 1.0) * darsnameFactor(sid, final)), reviewable = true, url = b.pdfUrl,
                            note = if (fast) "fast" else null))
                    } else {
                        val m = (l.minutesByLevel[lv] ?: l.minutesByLevel[Level.VERY_WEAK] ?: ReadingConstants.UNKNOWN_LESSON_MIN.toInt()).toDouble()
                        add(WorkUnit("rd:$key:1", TaskKind.READ_TEXTBOOK, sid, 1, "${Fa.text(b.title)} — ${Fa.text(l.title)}", book = b, lesson = l,
                            timeMinutes = FitAll.readMin(settings, m), reviewable = true, instruction = "مطالعهٔ «${Fa.text(l.title)}» از منبع معرفی‌شده"))
                    }
                    if (!final && key in hardBases) {
                        // v10 (fix 2): same-day «چک فوری» right after the reading of a hard base (6 questions, ≤ 10′, no separate analysis);
                        // the next lesson of the chain may start after it on the same day. The lesson test (tt:) stays 1–3 days later.
                        val perCk = min(learnPerTest(sid, lv), 1.5)
                        add(WorkUnit("ck:$key", TaskKind.TEST_TALIFI, sid, 1, "${lessonTitle(b, l)} — چک فوری", book = b, lesson = l,
                            tests = 6, perTest = perCk, source = talifiSource, analysisRatio = 0.0,
                            instruction = "چک فوری همان روز: ۶ سؤال کوتاه از همین درس، بدون کتاب؛ غلط‌ها را همان‌جا با کتاب چک کن"))
                    }
                    if (!final) {
                        val base = when (lv) { Level.ZERO, Level.VERY_WEAK -> 10.0; Level.WEAK -> 12.0; Level.MEDIUM, Level.GOOD -> 15.0; Level.EXCELLENT -> 10.0 }
                        val nBase = base * (pages.size.coerceAtLeast(4) / avgPages).coerceIn(0.7, 1.5) * (if (isSkill(sid)) 1.2 else 1.0) *
                            (if (settings.fitAll) FitAll.PASS1_TEST_FLOOR_CUT else 1.0)   // v13.1 pending decision a: smaller pass-1 tests
                        // tests + analysis ≈ 50% of the lesson's study time in the first pass (top-rank practice; strategy.json)
                        val per1 = learnPerTest(sid, lv); val ra = anRatio(sid, lv)
                        // v11 (goal 1, research §4 قاعدهٔ ۳ «تست به مطالعهٔ آموزشی ۴۰:۶۰» to Nowruz): the pass-1 lesson test + its analysis
                        // ≈ 0.67 × the reading (share 0.4), not 1.0 × (share 0.5) — v10 priced pass 1 at about twice its reading
                        val share = if (settings.testShare > 0) settings.testShare.coerceIn(0.2, 0.9) else if (settings.engineV11) PASS1_TEST_SHARE_V11 else 0.5
                        val readMin = if (known) pages.size * mpp(b, l, video) else 0.0
                        val nShare = share / (1 - share) * readMin / (per1 * (1 + ra))
                        val cap = when (lv) { Level.ZERO, Level.VERY_WEAK -> 25.0; Level.WEAK -> 30.0; else -> 40.0 }
                        val n = FitAll.userTests(settings, 1) ?: FitAll.tests(settings, round5(max(nBase, min(nShare, cap)) * testAdj * fastF * (if (key in profile.hostWeakLessons) CapacityFirst.HOST_WEAK_TESTS else if (key in profile.weakLessons) 1.25 else 1.0)))
                        if (n > 0) add(WorkUnit("tt:$key:1", TaskKind.TEST_TALIFI, sid, 1, lessonTitle(b, l), book = b, lesson = l,
                            tests = n, perTest = learnPerTest(sid, lv), source = talifiSource, analysisRatio = anRatio(sid, lv)))
                    } else {
                        val t = when (lv) { Level.ZERO, Level.VERY_WEAK -> 30.0; Level.WEAK -> 25.0; Level.MEDIUM -> 20.0; else -> 15.0 }
                        add(WorkUnit("ts:$key:1", TaskKind.TASHRIHI, sid, 1, lessonTitle(b, l), book = b, lesson = l, scope = Scope.NAHAEI,
                            timeMinutes = t, instruction = "حل تمرین‌های پایان درس و سؤالات امتحان نهایی سال‌های قبل همین درس (تشریحی، روی کاغذ)"))
                    }
                }
            }
            // triage (time too short even for the first pass): the lowest-value lessons go to the end as «اختیاری»
            val isDeferred = { u: WorkUnit -> u.book != null && u.lesson != null && "${u.book.id}:${u.lesson.n}" in deferred }
            if (settings.parallelGrades) {
                // v5: foundation units and grades 10/11/12 advance as parallel streams; hard prerequisites first
                val groupKey = { u: WorkUnit -> if (u.id.startsWith("pre:")) u.id.split(':').take(3).joinToString(":") else "${u.book?.id}:${u.lesson?.n}" }
                val groups = LinkedHashMap<String, MutableList<WorkUnit>>()
                // deferred (fast-pass) lessons stay in their grade stream too, so no grade is left behind
                for (u in main + pass1) groups.getOrPut(groupKey(u)) { mutableListOf() } += u
                val items = groups.map { (k, us) -> Interleave.Item(k, us.first().book?.grade ?: 0, us.first().lesson?.difficulty ?: 2) }
                val rule = data.levels.of(LoadCurve.levelOf(profile))
                val ord = Interleave.order(items, orderPrereqs, easyFirst = lv.isWeak && sid !in setOf("math", "arabic", "philosophy_logic"), streams = rule.gradeStreams)
                main.clear()
                for (k in ord) main += groups.getValue(k)
            } else {
                main += pass1.filter { !isDeferred(it) }
                // v3: the lower-yield lessons follow right after (fast pass), before any later pass of the subject
                main += pass1.filter { isDeferred(it) }
            }

            // ---- later passes ----
            // v3: نهایی-only subjects get three passes before خرداد (ترمیم معدل): understanding, past finals, quick final pass
            // v5.1: نهایی-only subjects follow the تشریحی pass ladder 100/60/40/25/15 % of the first pass; the last pass ends with a timed mock final
            val lastPass = if (final) FINAL_LADDER.size else P
            for (k in 2..lastPass) {
                // v10 (fix 3): ONE multiplier source (standards.json reading_rates_v9.pass_multipliers = 0.40 / 0.20 / 0.10 of pass 1),
                // weighted per lesson by coefficient × (1 + 2·error rate) and renormalised ([laterWeights]); fails loudly when missing
                val baseMult = if (final) FINAL_LADDER[k - 1] * FitAll.ladder(settings) * FitAll.scale(settings) else std.passMultipliers.let { pm -> require(pm.isNotEmpty()) { "pass_multipliers missing" }; pm.getOrElse(k - 2) { pm.last() } } * scale
                var i = 0
                for ((b, l) in ordered) {
                    val pages = l.pagesFor(scope)
                    if (l.pagesKnown && pages.isEmpty()) continue
                    if (!final && dropped("${b.id}:${l.n}")) continue // v11 «مباحث حذفی من»
                    i++
                    val key = "${b.id}:${l.n}"
                    val mult = if (final) baseMult else baseMult * (laterWeights[key] ?: 1.0) * FitAll.scale(settings)
                    // v9 row 51: a lesson read fast in pass 1 still gets passes 2..P
                    val label = when (k) { 2 -> "دور دوم"; 3 -> "دور سوم"; 4 -> "دور چهارم"; else -> "دور ${Fa.digits(k)}" }
                    if (l.pagesKnown) main += WorkUnit("rd:$key:$k", TaskKind.READ_TEXTBOOK, sid, k, "${lessonTitle(b, l)} — $label", book = b, lesson = l, scope = scope,
                        pages = pages, minPerPage = max(ReadingConstants.PAGE_FLOOR_MIN, mpp(b, l, false) * mult), reviewable = true, url = b.pdfUrl)
                    else main += WorkUnit("rd:$key:$k", TaskKind.READ_TEXTBOOK, sid, k, "${Fa.text(l.title)} — $label", book = b, lesson = l,
                        timeMinutes = max(20.0, (l.minutesByLevel[lv] ?: ReadingConstants.UNKNOWN_LESSON_MIN.toInt()) * mult), reviewable = true)
                    if (final) {
                        // past نهایی questions of the lesson (pass 2); pass 3 ends with a timed full exam per book
                        if (k == 2) main += WorkUnit("ts:$key:2", TaskKind.TASHRIHI, sid, 2, "${lessonTitle(b, l)} — $label", book = b, lesson = l, scope = Scope.NAHAEI,
                            timeMinutes = if (settings.fitAll) 15.0 else 20.0, instruction = "سؤالات امتحان نهایی سال‌های قبل همین درس؛ کامل بنویس و با پاسخ‌نامه بارم بده")
                        continue
                    }
                    if (k == 2) {
                        val per2 = learnPerTest(sid, lv) * 0.85; val ra = anRatio(sid, lv)
                        val read2 = if (l.pagesKnown) pages.size * max(ReadingConstants.PAGE_FLOOR_MIN, mpp(b, l, false) * mult) else 0.0
                        // second pass: tests + analysis ≈ 65% (the Konkur slices every 2 lessons add more)
                        val n2 = 0.65 / 0.35 * read2 / (per2 * (1 + ra)) * 0.6
                        val n = FitAll.userTests(settings, 2) ?: FitAll.tests(settings, round5(max(when (lv) { Level.ZERO, Level.VERY_WEAK, Level.WEAK -> 10.0; Level.MEDIUM -> 8.0; else -> 5.0 }, min(n2, 30.0)) * testAdj))
                        if (n > 0) main += WorkUnit("tt:$key:2", TaskKind.TEST_TALIFI, sid, 2, "${lessonTitle(b, l)} — $label", book = b, lesson = l,
                            tests = n, perTest = learnPerTest(sid, lv) * 0.85, source = talifiSource, analysisRatio = anRatio(sid, lv))
                        if (i % 2 == 0) konkurSliceUnit(sid, 2, false, "دور دوم")?.let { main += it }
                    } else if (k < P) {
                        konkurSliceUnit(sid, k, false, label)?.let { main += it }
                    }
                }
                if (final && k == lastPass) for (b in books) main += WorkUnit("fx:${b.id}", TaskKind.FINAL_PREP, sid, lastPass, "امتحان کامل ${Texts.bookShort(b)}", book = b, scope = Scope.NAHAEI,
                    timeMinutes = 90.0, instruction = "یک امتحان نهایی کامل سال‌های قبل با زمان واقعی؛ بعد تصحیح و بارم")
                if (!final && k == P && k >= 2) {
                    // last pass: one full subject section of a past Konkur per grade book, timed
                    for (b in books.filter { it.inKonkur }) konkurSliceUnit(sid, k, true, LAST_PASS_TIMED_TAG)?.let { main += it }
                }
            }
            if (final) {
                // general subjects must be ready a few days before the نهایی
                ctx.tracks += Track("$sid#main", sid, main, start, nahaeiStart - 5, "نهایی")
            } else {
                ctx.tracks += Track("$sid#main", sid, main, start, mainEnd, "کنکور")
            }

            // ---- نهایی stream for Konkur subjects (grade 12, + 11 for ترمیم معدل) ----
            if (nahaei && !final) {
                val nb = data.booksOf(sid).filter { planner.isNahaeiBook(it, profile) }
                val nu = mutableListOf<WorkUnit>()
                for (b in nb) for (l in b.lessons) {
                    if (l.nahaeiPages.isEmpty()) continue
                    val key = "${b.id}:${l.n}"
                    val extra = if (dropped(key)) l.nahaeiPages else l.nahaeiPages.filter { it !in l.konkurPages }
                    if (extra.isNotEmpty()) nu += WorkUnit("rn:$key", TaskKind.FINAL_PREP, sid, 1, "${lessonTitle(b, l)} — ویژهٔ نهایی", book = b, lesson = l,
                        scope = Scope.NAHAEI, pages = extra, minPerPage = std.mpp(sid, b.id, lv) * 0.8, url = b.pdfUrl)
                    val t = when (lv) { Level.ZERO, Level.VERY_WEAK -> 30.0; Level.WEAK -> 25.0; Level.MEDIUM -> 20.0; else -> 15.0 }
                    nu += WorkUnit("ts:$key", TaskKind.TASHRIHI, sid, 1, lessonTitle(b, l), book = b, lesson = l, scope = Scope.NAHAEI, timeMinutes = t,
                        instruction = "حل سؤالات امتحان نهایی سال‌های قبل و تمرین‌های تشریحی همین درس (پاسخ کامل روی کاغذ)")
                }
                // v6: the تشریحی pass ladder 100/60/40/25/15 % also for Konkur subjects with a نهایی exam (grade 11 + 12);
                // the shared pages are read once in the Konkur track, so later نهایی passes re-read only the نهایی-only pages
                // and write the تشریحی answers; the last pass ends with a timed mock final per book
                if (nu.isNotEmpty() && (settings.finalLadderKonkur && settings.parallelGrades)) {
                    for (k in 2..FINAL_LADDER.size) {
                        val m = FINAL_LADDER[k - 1] * FitAll.ladder(settings)
                        val label = when (k) { 2 -> "دور دوم"; 3 -> "دور سوم"; 4 -> "دور چهارم"; else -> "دور پنجم" }
                        for (b in nb) for (l in b.lessons) {
                            if (l.nahaeiPages.isEmpty()) continue
                            val key = "${b.id}:${l.n}"
                            val extra = if (dropped(key)) l.nahaeiPages else l.nahaeiPages.filter { it !in l.konkurPages }
                            if (extra.isNotEmpty()) nu += WorkUnit("rn:$key:p$k", TaskKind.FINAL_PREP, sid, k, "${lessonTitle(b, l)} — ویژهٔ نهایی $label", book = b, lesson = l,
                                scope = Scope.NAHAEI, pages = extra, minPerPage = max(0.5, std.mpp(sid, b.id, lv) * 0.8 * m), url = b.pdfUrl)
                            val t = when (lv) { Level.ZERO, Level.VERY_WEAK -> 30.0; Level.WEAK -> 25.0; Level.MEDIUM -> 20.0; else -> 15.0 }
                            nu += WorkUnit("ts:$key:p$k", TaskKind.TASHRIHI, sid, k, "${lessonTitle(b, l)} — $label", book = b, lesson = l, scope = Scope.NAHAEI,
                                timeMinutes = max(5.0, round5(t * m).toDouble()),
                                instruction = if (k == 2) "سؤالات امتحان نهایی سال‌های قبل همین درس؛ کامل بنویس و با پاسخ‌نامه بارم بده"
                                    else "دور تشریحی ${label.removePrefix("دور ")}: سؤالات دیگری از نهایی‌های قبل، کوتاه و با زمان")
                        }
                    }
                    for (b in nb) nu += WorkUnit("fx:${b.id}", TaskKind.FINAL_PREP, sid, FINAL_LADDER.size, "امتحان کامل ${Texts.bookShort(b)}", book = b, scope = Scope.NAHAEI,
                        timeMinutes = 90.0, instruction = "یک امتحان نهایی کامل سال‌های قبل با زمان واقعی؛ بعد تصحیح و بارم")
                }
                if (nu.isNotEmpty()) {
                    // v6: with the ladder the stream opens earlier (its units still wait for the Konkur reading of each lesson)
                    val ws = if ((settings.finalLadderKonkur && settings.parallelGrades)) min(nahaeiStart - 35, max(start + 14, nahaeiStart - 120)) else nahaeiStart - 35
                    ctx.tracks += Track("$sid#nahaei", sid, nu, ws, examDates.filterKeys { k2 -> nb.any { it.id == k2 } }.values.minOrNull()?.minus(1) ?: (nahaeiEnd - 3), "نهایی")
                }
            } else if (nahaei && final) {
                // the tashrihi units of general subjects already live in their main track
            }

            // ---- تورق سریع (last 14 days) ----
            if (!final) {
                val sk = books.filter { it.inKonkur }.mapNotNull { b ->
                    val pages = b.lessons.sumOf { it.konkurPages.size }
                    if (pages == 0) null else WorkUnit("sk:${b.id}", TaskKind.SKIM, sid, 9, "تورق سریع «${Texts.bookShort(b)}»", book = b,
                        timeMinutes = max(40.0, pages * std.mpp(sid, b.id, lv) * std.skimMultiplier).roundToInt().toDouble(),
                        instruction = "تورق سریع بخش‌های کنکوری کل کتاب، هایلایت‌ها و دفتر خطای همین کتاب")
                }
                if (sk.isNotEmpty()) ctx.tracks += Track("$sid#skim", sid, sk, kd - 14, kd - 3, "تورق")
            }
            out += ctx
        }
        out.flatMap { it.tracks }.flatMap { it.units }.forEach { unitsById[it.id] = it }
        assignTargetDays(out)
        return out
    }

    /**
     * v3 (replaces the removed institute alignment): per-unit target days.
     * ترمیم معدل — pass 1 of every نهایی book by the end of research pass 1 (1405/12/15), pass 2 by 1406/02/10, the
     * نهایی stream (pass 3) in the exam month. Score yield — pass 1 of the three easiest-to-score subjects
     * (economy → psychology → sociology) by the end of دی.
     */
    private fun assignTargetDays(out: List<SubjectCtx>) {
        val p1End = v4.tarmimPasses.firstOrNull { it.n == 1 }?.to ?: JalaliDate(1405, 12, 15).toEpochDay()
        val p2End = v4.tarmimPasses.firstOrNull { it.n == 2 }?.to ?: JalaliDate(1406, 2, 10).toEpochDay()
        val topYield = v4.yieldOrder.filter { id -> out.any { it.id == id } }.take(3).toSet()
        val deyEnd = JalaliDate(1405, 10, 30).toEpochDay()
        fun fit(d: Long) = d.coerceIn(start + 14, max(start + 14, mainEnd))
        for (c in out) for (t in c.tracks) {
            if (!t.id.endsWith("#main")) continue
            for (u in t.units) {
                val b = u.book ?: continue
                var td: Long? = null
                if (nahaei && planner.isNahaeiBook(b, profile)) td = when (u.pass) { 0, 1 -> fit(p1End); 2 -> fit(p2End); else -> null }
                if (c.id in topYield && u.pass <= 1) td = min(td ?: Long.MAX_VALUE, fit(deyEnd))
                if (td != null && td < nahaeiStart) u.targetDay = td
            }
        }
    }

    private fun orderLessons(sid: String, lv: Level, books: List<Book>, scope: Scope): List<Pair<Book, Lesson>> {
        val byGradeAsc = books.sortedWith(compareBy({ it.grade }, { it.id }))
        val all = byGradeAsc.flatMap { b -> b.lessons.map { b to it } }
        val fromZeroSkill = (sid == "math" || sid == "arabic") && (lv == Level.ZERO || lv == Level.VERY_WEAK)
        val base: List<Pair<Book, Lesson>> = when {
            fromZeroSkill -> {
                // weak-student chain (strategy.weak_student_plans) then the rest in grade order
                val chain = strategy.chains[sid].orEmpty().filter { it.bookId != null && it.lessons.isNotEmpty() }
                val first = chain.flatMap { st -> st.lessons.mapNotNull { n -> all.firstOrNull { it.first.id == st.bookId && it.second.n == n } } }.distinct()
                val rest = all.filter { it !in first }
                first + rest
            }
            else -> {
                val cumulative = sid in setOf("math", "arabic", "literature", "philosophy_logic", "english")
                if (cumulative || !nahaei) all else books.sortedBy { if (it.grade == 12) 0 else it.grade }.flatMap { b -> b.lessons.map { b to it } }
            }
        }
        return if (sid == "literature" && arozZero()) base.sortedBy { (b, le) -> if (le.topic == "aroz" && b.grade == 10) 0 else 1 } else base
    }

    private fun watchFactor(lv: Level) = when (lv) { Level.ZERO -> 2.0; Level.VERY_WEAK -> 1.8; Level.WEAK -> 1.6; Level.MEDIUM -> 1.5; Level.GOOD -> 1.3; Level.EXCELLENT -> 1.2 }

    /** footage minutes per lesson + suggested course name (strategy.weak_student_plans videos) */
    private fun videoPerLesson(sid: String, l: Lesson, lessonsOfSubject: Int): Pair<Double, String?> {
        val key = when { sid == "literature" && l.topic == "aroz" -> "aruz"; sid == "english" -> "english_nahaei"; else -> sid }
        val vs = strategy.videos[key].orEmpty()
        val v = vs.firstOrNull { it.perLessonMinutes != null || it.totalMinutes != null }
        val per = when {
            key == "arabic" -> vs.mapNotNull { it.perLessonMinutes }.average().takeIf { !it.isNaN() }
            key == "aruz" -> v?.perLessonMinutes?.toDouble()
            v?.totalMinutes != null -> v.totalMinutes.toDouble() / lessonsOfSubject.coerceAtLeast(1)
            else -> v?.perLessonMinutes?.toDouble()
        } ?: (std.videoHoursPerLesson[level(sid)]?.takeIf { it > 0 }?.let { min(it, 1.5) * 60 } ?: 45.0)
        return max(20.0, per) to v?.title
    }

    private fun applyProgress() {
        for (u in unitsById.values) {
            val f = input.progress[u.id]?.done ?: 0.0
            if (f <= 0) continue
            u.doneAmt = if (u.pages.isNotEmpty() || u.tests > 0) floor(f * u.totalAmt + 1e-6) else f * u.totalAmt
            if (f >= 0.999) u.doneAmt = u.totalAmt
            u.doneAtStart = u.doneAmt
        }
    }

    /* ---------------- simulation state ---------------- */
    private val blocks = mutableListOf<PlannedBlock>()
    private val dues = mutableListOf<Due>()
    private val pendingAnalysis = mutableListOf<PendingAnalysis>()
    private val weekLessons = LinkedHashMap<String, MutableList<String>>() // sid -> lesson titles studied this week
    private val monthSubjects = LinkedHashSet<String>()
    private var lastMock = Long.MIN_VALUE / 4
    private val pass1Done = HashSet<String>()
    private val compItems = HashSet<String>()
    private val touchedToday = LinkedHashMap<String, WorkUnit>()
    /** v3: lessons studied on the last days (homework falls back to them on video/test-only days) */
    private val recentTouched = LinkedHashMap<String, WorkUnit>()
    private var mockLateIdx = 0
    private var mockEarlyIdx = 0
    private val lastUnitDay = HashMap<String, Long>()

    /** v7: every pass gets the full chain (v6 gave pass 2 only offset 7, which REVIEW_OFFSETS_V6 lacks → zero reviews) */
    private fun reviewIvs(u: WorkUnit): List<Int> = intervals.filter { it > 0 }

    /** v7: short active reviews — offsets 1–2: 10–15′ (۳ نکته بدون کتاب); later: 15–20′ with ۱۰ تست */
    private fun reviewDue(u: WorkUnit, i: Int, dueDay: Long): Due {
        val m = ReviewLevels.minutes(i, u.totalMinutes)
        return Due("rv:${u.id}:$i", u.id, u.subjectId, u.title, i, dueDay, m, u.pass)
    }

    /**
     * v7 review chain: only the NEXT review of a lesson is pending at a time. Its day = the day the previous step was
     * actually done (reading or review) + the gap between the two offsets, so a late review shifts every later one
     * (forgetting curve restarts from the real review). The chain starts only when the reading is actually finished.
     * [afterInterval] = the offset just completed (0 = the reading itself), [doneDay] = when it was really done.
     */
    private fun registerReviews(u: WorkUnit, doneDay: Long, afterInterval: Int = 0) {
        if (cf) { registerReviewsCf(u, doneDay, afterInterval); return }
        if (settings.v10) { registerReviewsV10(u, doneDay, afterInterval); return }
        val ivs = reviewIvs(u)
        var prev = afterInterval; var anchor = doneDay
        for (i in ivs.filter { it > afterInterval }) {
            val id = "rv:${u.id}:$i"
            val pr = input.progress[id]
            if ((pr?.done ?: 0.0) >= 0.999) { anchor = pr?.completedDay ?: (anchor + (i - prev)); prev = i; continue }
            val due = anchor + (i - prev)
            if (due <= kd) dues += reviewDue(u, i, due)
            return
        }
    }

    /**
     * v10 (research §4 قاعدهٔ ۱): R1 = +1 d (15′, mandatory), R2 = +3 d (10′), R3 = +7 d (12′, timed), R4 = +21 d (12′, mixed
     * test), then maintenance every clamp(round(0.12 × T), 4, 30) days (T = days left to the Konkur, 10′) until the lesson's
     * next pass is read. The chain runs from the day a review was really placed (a late review is pushed, never dropped).
     * R0 (same night) is the «تکلیف شب» / 5′ recall of the day. Offsets are cumulative days from the reading (the review id).
     */
    private fun registerReviewsV10(u: WorkUnit, doneDay: Long, afterInterval: Int) {
        if (u.book != null && u.lesson != null && unitsById["rd:${u.book.id}:${u.lesson.n}:${u.pass + 1}"]?.finished == true) return
        var prev = afterInterval; var anchor = doneDay
        while (true) {
            // v11 (goal 1): while the Konkur pass 1 is open the maintenance step is at least 7 days (research floor 4 d), so the
            // maintenance of ~180 read lessons does not crowd out the lessons not read yet
            val maintMin = if (settings.engineV11 && !konkurPass1Done()) 7 else 4
            val next = V10_CHAIN.firstOrNull { it > prev } ?: (prev + ((0.12 * (kd - anchor)).roundToInt()).coerceIn(maintMin, 30))
            val id = "rv:${u.id}:$next"
            val pr = input.progress[id]
            if ((pr?.done ?: 0.0) >= 0.999) { anchor = pr?.completedDay ?: (anchor + (next - prev)); prev = next; continue }
            val due = anchor + (next - prev)
            val m = when (next) { 1 -> 15; 3 -> 10; 7, 21 -> 12; else -> 10 }
            if (due < kd - 2) dues += Due(id, u.id, u.subjectId, u.title, next, due, m, u.pass)
            return
        }
    }

    /** a review was placed on [day] in the plan: the chain continues from that day */
    private fun reviewPlaced(d: Due, day: Long) {
        val u = unitsById[d.unitId] ?: return
        registerReviews(u, day, d.interval)
    }

    private fun initReviewsFromProgress() {
        for (u in unitsById.values) {
            if (!u.reviewable || !u.finished) continue
            val c = input.progress[u.id]?.completedDay ?: continue
            val before = dues.size
            registerReviews(u, c)
            // a missed review is never skipped: it is carried to today (shown «جابه‌جاشده از …»)
            val mine = dues.subList(before, dues.size).toList()
            for (o in mine.filter { it.dueDay < start }) {
                dues.remove(o)
                dues += Due(o.itemId, o.unitId, o.subjectId, o.title, o.interval, start, o.minutes, o.pass).also { compItems += it.itemId }
                overdueOriginal[o.itemId] = o.dueDay
            }
        }
        // analysis still owed for tests already done
        for (u in unitsById.values) {
            if (!u.isTestUnit || u.doneAtStart <= 0) continue
            val tf = u.doneAtStart / u.totalAmt
            val af = input.progress["an:${u.id}"]?.done ?: 0.0
            val owed = tf - af
            if (owed > 0.05) pendingAnalysis += makeAnalysis(u, owed)
        }
        // compensation: items of the previous plan that were due before now and are not done
        for (b in input.previous) {
            val past = b.epochDay < start || (b.epochDay == start && b.end <= input.startMinute)
            if (!past) continue
            for (p in b.portions) if ((input.progress[p.itemId]?.done ?: 0.0) < 0.999) compItems += p.itemId
        }
    }
    private val overdueOriginal = HashMap<String, Long>()
    /* v11 (goal 4, research §4 قاعدهٔ ۳): timed / untimed test minutes per phase, counted as the days are planned */
    private val timedMin = DoubleArray(4); private val untimedMin = DoubleArray(4)
    /** 0 = to Nowruz, 1 = Nowruz to the ترمیم phase / خرداد, 2 = ترمیم phase (no target), 3 = after the last نهایی exam (تیر–مرداد) */
    private fun timedPhase(day: Long): Int = when {
        day < nowruzStart -> 0
        nahaeiPhase != null && day in nahaeiPhase -> 2
        nahaeiPhase != null && day > nahaeiPhase.last -> 3
        nahaeiPhase == null && day >= JalaliDate(1406, 4, 1).toEpochDay() -> 3
        nahaeiPhase == null && day >= JalaliDate(1406, 3, 1).toEpochDay() -> 2
        else -> 1
    }
    private fun timedTarget(day: Long): Double = when (timedPhase(day)) { 0 -> 0.30; 1 -> 0.60; 2 -> 0.0; else -> 0.875 }
    /** the phase's timed share so far is under its target (the next set should be timed) */
    private fun timedBehind(day: Long): Boolean {
        val ph = timedPhase(day); val tgt = timedTarget(day)
        if (tgt <= 0) return false
        val t = timedMin[ph]; val u = untimedMin[ph]
        return t < tgt * (t + u + 30)
    }
    private fun countTimed(day: Long, p: Portion) {
        val ph = timedPhase(day)
        if (p.kind == TaskKind.TEST_KONKUR || p.kind == TaskKind.MOCK_EXAM) timedMin[ph] += p.minutes.toDouble()
        else if ((p.kind == TaskKind.TEST_TALIFI || p.kind == TaskKind.MINI_TEST) && !p.itemId.startsWith("ck:")) untimedMin[ph] += p.minutes.toDouble()
    }

    private fun makeAnalysis(u: WorkUnit, fraction: Double): PendingAnalysis {
        val r = input.testResults[u.id]
        val n = max(1, (u.tests * fraction).roundToInt())
        val pace = std.pacingMinutes(u.subjectId)
        val m: Double
        val resized: Boolean
        if (r != null && r.total > 0) {
            val scaleN = n.toDouble() / r.total.coerceAtLeast(1)
            m = ((r.wrong + r.blank) * std.analysisPerWrong * pace + r.correct * std.analysisPerCorrect) * scaleN.coerceAtMost(1.0)
            resized = true
        } else {
            m = n * min(u.perTest * u.analysisRatio, analysisCap(u.perTest))
            resized = false
        }
        return PendingAnalysis(u, fraction, n, m.roundToInt().coerceIn(10, if (u.kind == TaskKind.MOCK_EXAM) 90 else 60), resized)
    }

    /* ---------------- taking work out of a unit ---------------- */

    private fun take(u: WorkUnit, soft: Int, hard: Int, day: Long): Portion? {
        if (u.finished || hard < 5) return null
        val c = u.unitCost
        val rem = u.remainingAmt
        val amt: Double = when {
            u.pages.isNotEmpty() -> {
                val remP = rem.roundToInt()
                var k = floor(soft / c).toInt()
                if (k <= 0) { if (c <= hard) k = 1 else return null }
                k = min(k, remP)
                val tail = remP - k
                if (tail > 0 && tail * c < 20) {
                    if (remP * c <= hard) k = remP
                    else { val keep = ceil(20 / c).toInt(); k = max(1, remP - keep).coerceAtMost(k) }
                }
                k.toDouble()
            }
            u.tests > 0 -> {
                val remT = rem.roundToInt()
                if (remT * c <= min(hard.toDouble(), soft + 12.0)) remT.toDouble()
                else {
                    var k = floor(soft / c).toInt()
                    if (k < 5) { if (remT <= 5 && remT * c <= hard) k = remT else return null }
                    if (remT - k in 1..4) k = remT - 5
                    if (k < 5) return null
                    k.toDouble()
                }
            }
            else -> {
                var a = min(rem, soft / c)
                val tailMin = (rem - a) * c
                if (tailMin in 0.01..15.0) a = if (rem * c <= hard) rem else max(0.0, rem - 15 / c)
                if (a * c < 10 && rem * c > 10) return null
                a
            }
        }
        if (amt <= 0) return null
        if (cf && u.doneAmt <= 0.0) cfLogRelax(u)
        markStarted(u)
        val minutes = max(1, (amt * c).roundToInt())
        val from = u.doneAmt
        u.doneAmt = min(u.totalAmt, u.doneAmt + amt)
        val frac = amt / u.totalAmt
        lastUnitDay[u.subjectId + "#" + u.id] = day
        return portionFor(u, from, amt, minutes, frac, day)
    }

    private fun subjTitle(sid: String) = data.subjectById[sid]?.title ?: sid

    private fun portionFor(u: WorkUnit, from: Double, amt: Double, minutes: Int, frac: Double, day: Long): Portion {
        val comp = u.id in compItems
        val b = u.book; val l = u.lesson
        return when {
            u.pages.isNotEmpty() -> {
                val i0 = from.roundToInt(); val pg = u.pages.subList(i0, min(u.pages.size, i0 + amt.roundToInt()))
                val off = l?.pdfOffset ?: b?.pdfPageOffset ?: 0
                val notes = l?.sectionNotes(pg, u.scope).orEmpty()
                val skipped = l?.skippedSections(u.scope).orEmpty().filter { s -> s.startPage <= pg.last() && s.endPage >= pg.first() }
                    .map { "«${Fa.text(it.note ?: it.type.fa)}» ص ${Fa.digits(it.startPage)}" }.distinct()
                val exNotes = if (u.scope == Scope.KONKUR) l?.exclusionNotes.orEmpty().filter { it.isNotBlank() }.take(2) else emptyList()
                val passTxt = when (u.pass) { 1 -> ""; 2 -> " — دور دوم: سریع‌تر بخوان، نکته‌ها را علامت بزن"; 3 -> " — دور سوم: مرور نکته‌ها و هایلایت‌ها"; else -> " — مرور سریع" }
                val pages = "صفحهٔ ${Texts.pagesText(pg)} (PDF ${Texts.pagesText(pg.map { it + off })})"
                val detail = buildString {
                    append(if (u.kind == TaskKind.FINAL_PREP) "مطالعهٔ بخش‌های ویژهٔ امتحان نهایی، " else "")
                    append(pages)
                    if (notes.isNotEmpty()) append(" — ${notes.joinToString("، ") { Fa.text(it) }}")
                    append(" — ${Fa.digits(pg.size)} صفحه، حدود ${Texts.minutes(u.minPerPage)} دقیقه برای هر صفحه")
                    append(passTxt)
                    if (u.pass <= 1 && u.kind == TaskKind.READ_TEXTBOOK && u.scope == Scope.KONKUR) SessionOrder.line(u.subjectId)?.let { append(". "); append(it) }
                    if (skipped.isNotEmpty()) append(". نخوان برای ${u.scope.fa}: ${skipped.joinToString("، ")}")
                    if (exNotes.isNotEmpty()) append(". حذفیات: ${exNotes.joinToString("؛ ") { Fa.text(it) }}")
                }
                Portion(u.id, u.kind, u.subjectId, u.title, detail, minutes, frac, u.pass, pg.first(), pg.last(),
                    source = b?.title, url = u.url, lessonPages = u.pages.size, itemMinutes = u.totalMinutes.roundToInt(),
                    bookId = b?.id, lessonN = l?.n, pages = pg, pdfFrom = pg.first() + off, pdfTo = pg.last() + off, scope = u.scope, compensation = comp)
            }
            u.tests > 0 -> {
                // v7: a merged / stretched portion never runs past its unit's slice (was 32 questions from a 30-question slice)
                val n = amt.roundToInt().coerceAtMost((u.tests - from.roundToInt()).coerceAtLeast(1))
                val qf = u.qFrom?.let { it + from.roundToInt() }
                val qt = qf?.let { it + n - 1 }
                val per = Texts.minutes(u.perTest)
                val detail = if (u.kind == TaskKind.TEST_KONKUR && u.booklet != null) {
                    "${Fa.digits(n)} تست ${u.source}، سؤال ${Fa.digits(qf!!)} تا ${Fa.digits(qt!!)} ${subjTitle(u.subjectId)} — با زمان‌سنج، هر تست ${per} دقیقه، جمعاً ${Fa.digits(minutes)} دقیقه" +
                            (u.note?.let { " — $it" } ?: "") + ". بعد: «تحلیل تست‌ها»"
                } else {
                    "${Fa.digits(n)} تست تألیفی ${l?.let { "درس ${Fa.digits(it.n)} " } ?: ""}${b?.let { "«${Texts.bookShort(it)}» " } ?: ""}از ${u.source} — هر تست حدود ${per} دقیقه، جمعاً ${Fa.digits(minutes)} دقیقه. بعد: «تحلیل تست‌ها»"
                }
                // v11 (goal 4): a later-pass lesson test after Nowruz is taken with the Konkur timer while the phase is under its timed target
                // and in تیر–مرداد (after the last نهایی exam) every lesson test is timed while under target (research: untimed only 10–15 %)
                val asTimed = settings.engineV11 && u.kind == TaskKind.TEST_TALIFI && !u.id.startsWith("ck:") && day > 0 &&
                    ((u.pass >= 2 && day >= nowruzStart) || timedPhase(day) == 3) && timedBehind(day)
                if (asTimed) return Portion(u.id, TaskKind.TEST_KONKUR, u.subjectId, u.title,
                    "${Fa.digits(n)} تست ${l?.let { "درس ${Fa.digits(it.n)} " } ?: ""}${b?.let { "«${Texts.bookShort(it)}» " } ?: ""}از ${u.source} با زمان‌سنج کنکور — جمعاً ${Fa.digits(minutes)} دقیقه. بعد: «تحلیل تست‌ها»",
                    minutes, frac, u.pass, tests = n, source = u.source, url = u.url, itemMinutes = u.totalMinutes.roundToInt(), qFrom = qf, qTo = qt,
                    perTest = u.perTest, bookId = b?.id, lessonN = l?.n, scope = u.scope, compensation = comp, bookletId = u.booklet?.id)
                Portion(u.id, u.kind, u.subjectId, u.title, detail, minutes, frac, u.pass, tests = n, source = u.source, url = u.url,
                    itemMinutes = u.totalMinutes.roundToInt(), qFrom = qf, qTo = qt, perTest = u.perTest, bookId = b?.id, lessonN = l?.n,
                    scope = u.scope, compensation = comp, bookletId = u.booklet?.id)
            }
            u.footage > 0 -> {
                // v6 (audit 20): footage bounds on multiples of 5; «دقیقه ۰ تا ۵۰» kept together (no-break spaces), the wall
                // time stays in the time range only
                fun r5(x: Double) = if (x >= u.footage - 0.5) u.footage else ((x / 5).roundToInt() * 5)
                val vf = r5(from); val vt = max(vf + 5, r5(from + amt)).coerceAtMost(max(vf + 1, u.footage))
                val nb = "\u00A0"
                val detail = "${u.instruction ?: "فیلم آموزشی"} — دقیقه$nb${Fa.digits(vf)}${nb}تا$nb${Fa.digits(vt)} از ${Fa.digits(u.footage)}. با مکث و یادداشت"
                Portion(u.id, u.kind, u.subjectId, u.title, detail, minutes, frac, u.pass, url = u.url, itemMinutes = u.totalMinutes.roundToInt(),
                    videoFrom = vf, videoTo = vt, bookId = b?.id, lessonN = l?.n, scope = u.scope, compensation = comp)
            }
            else -> {
                val detail = "${u.instruction ?: u.kind.fa} — ${Fa.duration(minutes)}" +
                        if (u.totalAmt > amt + 0.5) "، بخش ${Fa.digits((from / u.totalAmt * 100).roundToInt())}٪ تا ${Fa.digits(((from + amt) / u.totalAmt * 100).roundToInt())}٪" else ""
                Portion(u.id, u.kind, u.subjectId, u.title, detail, minutes, frac, u.pass, itemMinutes = u.totalMinutes.roundToInt(),
                    bookId = b?.id, lessonN = l?.n, scope = u.scope, compensation = comp)
            }
        }
    }

    /* ---------------- deficit / scoring ---------------- */

    private fun gamma(c: SubjectCtx): Double {
        val maxP = ctxs.maxOf { it.priority }.coerceAtLeast(1e-6)
        return (1.0 - 0.3 * (c.priority / maxP - 0.5)).coerceIn(0.8, 1.2)
    }

    private var curDay: Long = 0
    /** hard prerequisites of the unit's lesson are finished (first reading; foundation units) */
    private fun prereqDone(u: WorkUnit): Boolean {
        val b = u.book ?: return true; val l = u.lesson ?: return true
        if (u.pass > 1) return true
        // v9 (hard): data prerequisites + the lesson before it in the same book + cross-grade chains of the sequential
        // subjects ([PrereqOrder.edges]); a prerequisite counts once ALL its first-pass reading is placed
        val k = "${b.id}:${l.n}"
        val hardOk = data.prereqs.of(k).all { r ->
            // v15.2: a left-out (lowest-value) lesson is not waited for
            if ("rd:$r:1" in cfDeferred) return@all true
            if (r.startsWith("pre:")) listOf("$r:v", "$r:p").all { unitsById[it]?.finished ?: true }
            // v10 (fix 2): read + the same-day «چک فوری» (ck:) — no longer «read + lesson test» (the test sits 1–3 days later and
            // stalled every hard chain to ≤ 1 lesson per ~2 days)
            else (unitsById["rd:$r:1"]?.finished ?: true) && (unitsById["ck:$r"]?.finished ?: true) && (unitsById["vd:$r"]?.finished ?: true)
        }
        if (!hardOk || u.kind !in FIRST_READ) return hardOk
        return orderEdges[k].orEmpty().all { r -> "rd:$r:1" in cfDeferred || firstReadByKey[r].orEmpty().all { it.finished } }
    }
    private val FIRST_READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    /** v10 (fix 2): lessons started today per subject, and every lesson started so far */
    private val newToday = HashMap<String, Int>()
    private val startedKeys = HashSet<String>()
    private fun newLessonCap(day: Long): Int = if (dayTypeOf(day).isSchool) settings.maxNewLessonsSchool else settings.maxNewLessonsHome
    /** v11 (goal 1): every Konkur subject's pass 1 is finished */
    private fun konkurPass1Done(): Boolean = ctxs.all { c -> planner.isFinalOnly(c.subject, profile.target) || c.subject.farhangianOnly || c.id in pass1Done }
    /** v11 (goal 1): a subject whose pass 1 is still open close to / after the pass-1 pace day may start more new lessons a day
     *  (+1 from 45 days before it, +2 after it) — the chain is behind */
    private fun newLessonCapFor(sid: String, day: Long): Int {
        val base = newLessonCap(day)
        if (!settings.engineV11 || sid in pass1Done) return base
        return base + when { day > pass1PaceEnd -> 2; day > pass1PaceEnd - 45 -> 1; else -> 0 }
    }
    /** v10 (fix 2): at most 1 new first-pass lesson per subject on a school day, 3 on a home / holiday day */
    private fun newLessonOk(u: WorkUnit): Boolean {
        if (u.pass > 1 || u.kind !in FIRST_READ || u.lesson == null || u.book == null) return true
        val key = "${u.book.id}:${u.lesson.n}"
        if (key in startedKeys || u.doneAmt > 0) return true
        return (newToday[u.subjectId] ?: 0) < newLessonCapFor(u.subjectId, curDay).coerceAtLeast(1)
    }
    private fun markStarted(u: WorkUnit) {
        if (u.pass > 1 || u.kind !in FIRST_READ || u.lesson == null || u.book == null) return
        if (startedKeys.add("${u.book.id}:${u.lesson.n}")) newToday[u.subjectId] = (newToday[u.subjectId] ?: 0) + 1
    }
    /** v10 (fix 2): data-hard lesson bases (a lesson needs them read) — each gets a same-day «چک فوری» */
    private val hardBases: Set<String> by lazy { data.prereqs.hard.values.flatten().filter { !it.startsWith("pre:") }.toSet() }
    private val firstReadByKey: Map<String, List<WorkUnit>> by lazy {
        unitsById.values.filter { it.pass == 1 && it.kind in FIRST_READ && !it.id.startsWith("dp:") }.mapNotNull { w -> PrereqOrder.key(data, w.id)?.let { it to w } }
            .groupBy({ it.first }, { it.second })
    }
    private val orderEdges: Map<String, Set<String>> by lazy {
        PrereqOrder.edges(data, data.books.flatMap { b -> b.lessons.map { "${b.id}:${it.n}" } }.toSet() + data.prereqs.hard.values.flatten().filter { it.startsWith("pre:") })
    }
    /** v9: the order the grade streams are interleaved in knows every hard order edge */
    private val orderPrereqs: Prereqs by lazy { Prereqs(orderEdges.mapValues { (k, v) -> (v + data.prereqs.of(k)).toList() } + data.prereqs.hard.filterKeys { it !in orderEdges }, data.prereqs.soft, data.prereqs.assumptions, true) }
    /* ---------------- v6 gate ---------------- */
    private var weekVideo = 0
    private var weekVideoOther = 0
    private var weekBudget = 0
    private var dayVideo = 0
    private var placeToday: Place = Place.HOME
    /** v9: books away today (DayOverride.booksAway) */
    private var awayToday: Set<String> = emptySet()
    private val NO_BOOK_KINDS = setOf(TaskKind.VIDEO, TaskKind.REVIEW, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW, TaskKind.MICRO)
    private fun bookHere(id: String): Boolean = Whereabouts.bookAvailable(profile, id, placeToday) &&
        (awayToday.isEmpty() || id in profile.pdfBooks || ("*" !in awayToday && id !in awayToday))
    /** v6: a unit may start today: its book is at today's place (or a PDF on the phone); video ≤ 33 % of the week in weeks 1–4 */
    private var dayComp = 0
    private fun level0Weak(): Boolean = avgLevel().let { it == Level.ZERO || it == Level.VERY_WEAK || it == Level.WEAK }
    private fun gate(u: WorkUnit): Boolean {
        // v6 (audit 26): catch-up work ≤ 15 % of the day; the rest waits for the next days / the Friday buffer
        if (Load.active(input) && u.id in compItems) {
            val db = infos[curDay]?.budget ?: 0
            if (dayComp + 10 > max(15.0, CATCHUP_SHARE * db)) return false
        }
        val b = u.book
        // v8 (audit): نهایی work of a book (and any work of a نهایی-only book) stops on the day of that book's own exam
        if (b != null && !finalStillAhead(b.id, curDay) && (u.scope == Scope.NAHAEI || u.kind == TaskKind.FINAL_PREP || u.kind == TaskKind.TASHRIHI ||
                data.subjectById[u.subjectId]?.let { planner.isFinalOnly(it, profile.target) } == true)) return false
        // v9: without the physical book only what works without it: videos, spaced reviews / flashcards from memory
        if (b != null && u.kind != TaskKind.VIDEO && !Whereabouts.bookAvailable(profile, b.id, placeToday)) return false
        if (b != null && u.kind !in NO_BOOK_KINDS && !bookHere(b.id)) return false
        if (u.kind == TaskKind.VIDEO && Load.active(input) && ((curDay - (input.planStartDay ?: start)) / 7) < 4) {
            // v7: the skill subjects' videos (ریاضی، عربی، انگلیسی) may use up to 35 % so each gets two sessions in week 1
            if (weekBudget > 0 && weekVideo + 25 > (if (u.subjectId in SKILL_VIDEO) max(VIDEO_WEEK_SHARE, 0.35) else VIDEO_WEEK_SHARE) * weekBudget) return false
            // نهایی-only subjects (فارسی، دینی، سلامت) read the textbook in weeks 1–4; their videos wait
            if (u.subjectId != "english" && data.subjectById[u.subjectId]?.let { planner.isFinalOnly(it, profile.target) } == true) return false
            // the skill subjects (ریاضی، عربی، انگلیسی) need their videos most: the others share at most 6 % of the week
            if (weekBudget > 0 && u.subjectId !in SKILL_VIDEO && weekVideoOther + 20 > 0.06 * weekBudget) return false
            val db = infos[curDay]?.budget ?: 0
            if (db > 0 && dayVideo + 15 > 0.5 * db) return false
        }
        return true
    }
    /** v6: نهایی تشریحی of a Konkur lesson only after its Konkur reading (one read serves both); pass k after pass k−1 */
    private fun nahaeiReady(u: WorkUnit): Boolean {
        val b = u.book ?: return true; val l = u.lesson ?: return true
        val key = "${b.id}:${l.n}"
        if (u.id.startsWith("fx:")) return true
        if (unitsById["rd:$key:1"]?.finished == false) return false
        if (u.id.startsWith("ts:") && unitsById["rn:$key"]?.finished == false) return false
        if (u.pass >= 2) {
            val prev = if (u.pass == 2) "ts:$key" else "ts:$key:p${u.pass - 1}"
            if (unitsById[prev]?.finished == false) return false
        }
        return true
    }

    /** v9 checklist 9 (was memory subjects with the ramp only): every first-pass lesson test comes 1–3 days after its
     *  reading ([TEST_GAP_MIN]..[TEST_GAP_MAX], levels.json 24–72 h) — never on the reading's own day */
    private fun memoryDelayed(u: WorkUnit): Boolean = u.kind == TaskKind.TEST_TALIFI && u.pass <= 1 && u.lesson != null &&
        u.id.startsWith("tt:") && (readDoneDay["${u.book?.id}:${u.lesson.n}"] ?: Long.MIN_VALUE) > curDay - TEST_GAP_MIN

    /** v9 checklist 9: the pass-1 lesson tests (tt:…:1) whose reading ended 1–3 days ago get a reserved slot, like the
     *  spaced reviews: the oldest reading first; before the window's last day they share ≤ 45 % of the day, on the last
     *  day (or later) they take what the day has left. A test never sits on or before its reading's day. */
    private fun placeDueLessonTests(cur: DayCursor, day: Long, B: Int, reserve: Int) {
        if (day >= kd - 2 || B < 45) return
        data class D(val c: SubjectCtx, val t: Track, val u: WorkUnit, val e: Long)
        val due = mutableListOf<D>()
        for (c in ctxs) for (t in c.tracks) {
            if (!available(t, day)) continue
            for ((i, u) in t.units.withIndex()) {
                if (u.finished || u.pass > 1 || u.kind != TaskKind.TEST_TALIFI || !u.id.startsWith("tt:") || u.lesson == null || u.book == null) continue
                val k = "${u.book.id}:${u.lesson.n}"
                val e = readDoneDay[k] ?: continue
                if (day < e + TEST_GAP_MIN) continue
                if (t.units.subList(0, i).any { it.book?.id == u.book.id && it.lesson?.n == u.lesson.n && !it.finished }) continue
                if (!t.allow(u)) continue
                due += D(c, t, u, e)
            }
        }
        val dbgDue = System.getProperty("konkur.ltdue")
        if (dbgDue != null) for (c in ctxs) for (t in c.tracks) for (u in t.units) if (u.id == "tt:$dbgDue:1" && !u.finished) {
            val k = "${u.book?.id}:${u.lesson?.n}"
            println("LTDUE d${day - input.startDay} ${u.id} rem=${u.remainingMinutes} e=${readDoneDay[k]?.let { it - input.startDay }} avail=${available(t, day)} allow=${t.allow(u)} due=${due.any { it.u === u }} left=${cur.left} reserve=$reserve B=$B prevUnf=${t.units.takeWhile { it !== u }.filter { it.book?.id == u.book?.id && it.lesson?.n == u.lesson?.n && !it.finished }.map { it.id }}")
        }
        if (due.isEmpty()) return
        var cap = (B * 0.45).toInt()
        for (d in due.sortedWith(compareBy({ it.e }, { -it.c.priority }))) {
            val last = day >= d.e + TEST_GAP_MAX
            var guard = 0
            while (!d.u.finished && guard++ < 3) {
                val rem = d.u.remainingMinutes.roundToInt()
                val an = (d.u.remainingAmt * min(d.u.perTest * d.u.analysisRatio, analysisCap(d.u.perTest))).roundToInt()
                val allow = if (last) cur.left - reserve else min(cap, cur.left - reserve)
                // v9: after the ramp a lesson-test block is ≥ 40′ (or the whole rest of the test), never a 9′ remainder
                val minPiece = if (Load.active(input) && Load.weekNo(data, input, day) <= 5) 15 else min(40, rem)
                if (allow < minPiece || (!last && allow < min(rem + an, 40))) break
                val ramp5 = Load.active(input) && Load.weekNo(data, input, day) <= 5
                // v9 engine5 (PlannerV2Test.blockLengthsAreStandard, researched 2′/test: 34′ and 27′ + 12′ = 39′ blocks): the room asked
                // for a short whole test holds its top-up of ≥ 3 whole previous-lesson tests past 40′ (tests are whole, never 39′)
                val topRoom = if (ramp5 || rem >= 40) 0 else learnPerTest(d.c.id, d.c.level).let { per ->
                    rem + ceil(ceil(max(40.0 - rem + 1, 3 * per) / per) * per).toInt() }
                val r = cur.room(minPiece, minOf(90, max(rem + 12, max(topRoom, if (ramp5) 0 else 40)), allow))
                if (r < minPiece) break
                // engine5: after the ramp a lesson test shorter than 40′ goes only where its top-up fits too (else a later slot / day)
                if (topRoom > 0 && r < topRoom) break
                // leave either nothing or a remainder of at least one block.
                // v9 D (row 9 at 120′: a 75′ Arabic/Math lesson test + 50′ analysis never fits one 120′ day, and «≥ 40′ + ≥ 40′»
                // made a 75′ test unsplittable, so it waited 4–7 days): after the ramp the test is split over the window days —
                // the remainder may be ≥ 15′ ([LT_SPLIT_REMAINDER_MIN]); when it is placed it is topped up to the standard 40′
                // with whole questions (topRoom / prevTests / snapTests below), so no sitting is shorter than the standard
                // only for a test that can never be one sitting on this day: test + analysis longer than the whole day budget
                val tooLong = rem + an > B
                val minRem = if (minPiece >= 40 && tooLong) min(minPiece, LT_SPLIT_REMAINDER_MIN) else minPiece
                val piece = if (rem <= r) rem else min(r, rem - minRem)
                if (piece < minPiece) break
                val p = take(d.u, piece, r, day) ?: break
                // v9 engine3 (PlannerV2 block ≥ 40′ after the ramp, V3 consolidation «tests_prev»): a whole lesson test shorter
                // than 40′ is topped up in the same block with tests of the subject's lessons read before it — never a 14′ test block
                val parts = mutableListOf(p)
                if (!ramp5 && d.u.finished && p.minutes < 40) prevTests(d.c, d.u, day, 40 - p.minutes, r - p.minutes)?.let { parts += it }
                // v9 (PlannerV2Test.blockLengthsAreStandard: a 24′ remainder of 8 tests × 3′ had no previous-lesson top-up): the
                // sitting is snapped to the standard length with whole questions of the same lesson test (the standard stays)
                if (!ramp5 && parts.size == 1) snapTests(p, ReadingConstants.MAIN_BLOCK_MIN, r)?.let { parts[0] = it }
                // v9 D: a split remainder whose previous-lesson top-up came out short is snapped with its own questions to the standard
                if (!ramp5 && parts.size == 2 && parts.sumOf { it.minutes } < ReadingConstants.MAIN_BLOCK_MIN)
                    snapTests(parts[0], ReadingConstants.MAIN_BLOCK_MIN - parts[1].minutes, r - parts[1].minutes)?.let { parts[0] = it }
                val content = Content(d.c.id, "${d.c.subject.title} — ${TaskKind.TEST_TALIFI.fa}", parts, TaskKind.TEST_TALIFI, chainNext = true)
                cur.place(content, d.c.id)
                d.t.scheduled += p.minutes
                if (d.u.targetDay != null) d.t.scheduledAligned += p.minutes
                if (p.compensation) dayComp += p.minutes
                val cm = content.minutes
                d.c.minutesScheduled += cm
                d.c.lastMainDay = day; monthSubjects += d.c.id
                weekMin[d.c.id] = (weekMin[d.c.id] ?: 0) + cm
                dayStudy += cm; dayPractice += cm; d.c.studyMin += cm; d.c.practiceMin += cm
                val nt = parts.sumOf { it.tests ?: 0 }
                testsToday += nt; testsLogged += nt
                if (d.u.finished) onUnitFinished(d.c, d.u, day)
                val before = cur.used
                placeAnalysisFor(cur, content, d.c.id, reserve, d.c.level)
                d.c.studyMin += cur.used - before; d.c.practiceMin += cur.used - before
                cap -= cur.used - before + cm
            }
        }
    }
    /** a test portion shorter than [std] with whole questions added (same per-test time) until it is ≥ [std], within [room]; null = unchanged */
    private fun snapTests(p: Portion, std: Int, room: Int): Portion? {
        val n = p.tests ?: return null; val per = p.perTest ?: return null
        if (p.minutes >= std || per <= 0 || n <= 0) return null
        val k = ceil((std - p.minutes) / per).toInt()
        val m = p.minutes + ceil(k * per).toInt()
        if (k <= 0 || m > room || m > 90) return null
        return p.copy(minutes = m, tests = n + k, fraction = p.fraction * m / p.minutes,
            detail = p.detail.replaceFirst(Fa.digits(n), Fa.digits(n + k)).replaceFirst(Fa.digits(p.minutes) + " دقیقه", Fa.digits(m) + " دقیقه"))
    }
    /** v9 engine3: tests of the lessons of [c] read before [u]'s lesson (consolidation «tests_prev»), at most [minutes] */
    private fun prevTests(c: SubjectCtx, u: WorkUnit, day: Long, want0: Int, room: Int): Portion? {
        // v9 engine4 (PlannerV2Test.blockLengthsAreStandard: a 34′ lesson test had no top-up): a short gap to 40′ (< 3 tests)
        // still gets the smallest sitting of 3 previous-lesson tests when the room allows it (the block then ends a little past 40′)
        // (+1′: whole tests round down, a 10′ + 29′ sitting was 39′)
        val want = max(want0 + 1, ceil(3 * learnPerTest(c.id, c.level)).toInt())
        val minutes = min(want, room)
        val own = "${u.book?.id}:${u.lesson?.n}"
        val units = c.consolQueue.filter { it.second < day && it.first.lesson != null && it.first.book != null && "${it.first.book!!.id}:${it.first.lesson!!.n}" != own }
            .map { it.first }.distinctBy { "${it.book!!.id}:${it.lesson!!.n}" }.takeLast(v4.prevLessonsBack)
        // no tested lesson waiting for consolidation: the subject's lessons already read before today (a read lesson may be tested)
        val read = if (units.isNotEmpty()) emptyList() else readDoneDay.entries.filter { (k, d) -> d < day && k != own &&
            data.bookById[k.substringBefore(':')]?.subjectId == c.id }.sortedBy { it.value }.takeLast(2).mapNotNull { (k, _) ->
            data.bookById[k.substringBefore(':')]?.let { b -> b to (k.substringAfter(':').toIntOrNull() ?: return@mapNotNull null) } }
        val per = learnPerTest(c.id, c.level)
        // the smallest sitting is 3 whole tests (was a fixed 8′, which refused a 7′ top-up of 3 × 2′ tests)
        if ((units.isEmpty() && read.isEmpty()) || minutes < ceil(3 * per)) return null
        // enough tests to reach [want] (the 40′ block), never past [room]
        val n = min(v4.maxTestsOneSitting, min(ceil(want / per).toInt(), floor(room / per).toInt()))
        if (n < 3) return null
        val label = if (units.isNotEmpty()) lessonsLabel(units) else read.map { it.first }.distinctBy { it.id }.let { bs ->
            val ns = read.map { it.second }
            val nums = if (ns.size <= 1) "درس ${Fa.digits(ns.first())}" else "درس ${ns.dropLast(1).joinToString("، ") { Fa.digits(it) }} و ${Fa.digits(ns.last())}"
            if (bs.size == 1) "$nums ${Texts.bookShort(bs[0])}" else read.joinToString(" و ") { "درس ${Fa.digits(it.second)} ${Texts.bookShort(it.first)}" } }
        val owned = profile.ownedBooks.firstOrNull { it.subjectId == c.id }
        val unit = WorkUnit("ct:${c.id}:$day:${u.id}", TaskKind.TEST_TALIFI, c.id, 9, "${c.subject.title} — تست $label", tests = n, perTest = per,
            source = owned?.let { "«${Fa.text(it.name)}»" } ?: "کتاب تست خودت", analysisRatio = anRatio(c.id, c.level))
        unitsById[unit.id] = unit
        val tp = take(unit, ceil(n * per).toInt(), room, day) ?: return null
        return tp.copy(title = "تست $label", detail = "${Fa.digits(tp.tests ?: n)} تست از $label، هر تست حدود ${Texts.minutes(per)} دقیقه. بعد تحلیل",
            session = "tests_prev", lessons = if (units.isNotEmpty()) units.mapNotNull { it.lesson?.n } else read.map { it.second },
            bookId = units.lastOrNull()?.book?.id ?: read.last().first.id, lessonN = units.lastOrNull()?.lesson?.n ?: read.last().second)
    }
    /** v5: day each first reading was finished (memory subjects test 24–72 h later) */
    private val readDoneDay = HashMap<String, Long>()
    /** v10 (fix 5): 0 = every track, 1 = Konkur tracks only (the daily Konkur floor), 2 = ترمیم معدل tracks only (نهایی stream of a
     *  Konkur subject, main track of a نهایی-only subject) */
    private var trackMode = 0
    private fun isNahaeiTrack(t: Track) = t.id.endsWith("#nahaei") || (t.id.endsWith("#main") && t.kindLabel == "نهایی")
    private fun available(t: Track, day: Long): Boolean {
        if (t.empty) return false
        if (trackMode == 1 && (isNahaeiTrack(t) || data.subjectById[t.subjectId]?.farhangianOnly == true)) return false
        if (trackMode == 2 && !isNahaeiTrack(t)) return false
        if (t.streamed && t.next() == null) return false
        if (day >= kd - 2) return false
        if (day > nahaeiEnd && (t.id.endsWith("#nahaei") || (t.id.endsWith("#main") && t.kindLabel == "نهایی"))) return false
        if (t.id.endsWith("#skim") || t.id.endsWith("#nahaei")) return day >= t.windowStart
        return true
    }

    private fun deficit(c: SubjectCtx, t: Track, day: Long): Double {
        val ws = max(t.windowStart, start)
        val total = cap(ws, t.windowEnd).coerceAtLeast(1.0)
        val frac = if (day > t.windowEnd) 1.0 + (day - t.windowEnd) * 0.05 else (cap(ws, day) / total).coerceIn(0.0, 1.0)
        val target = t.remainingAtStart * frac.pow(gamma(c))
        val lin = target - t.scheduled
        if (t.aligned.isEmpty()) return lin
        return max(lin, t.alignedTarget(day) - t.scheduledAligned)
    }

    private fun subjectScore(c: SubjectCtx, day: Long): Double {
        val maxP = ctxs.maxOf { it.priority }.coerceAtLeast(1e-6)
        val w = 0.6 + 0.4 * (c.priority / maxP)
        val ts = c.tracks.filter { available(it, day) }
        if (ts.isEmpty()) return Double.NEGATIVE_INFINITY
        return ts.maxOf { t ->
            val d = deficit(c, t, day)
            val boost = when { t.id.endsWith("#nahaei") && day >= t.windowStart -> 1.3; t.id.endsWith("#skim") -> 3.0; else -> 1.0 }
            (d + 30) * w * boost
        }
    }

    private fun bestTrack(c: SubjectCtx, day: Long): Track? = if (cf) cfBestTrack(c, day) else
        // v9 (PlannerV2Test.passesAndPhases): the last-14-day «تورق» is its own phase — while the skim track is behind its own
        // pace (deficit > 0) it goes first; a pass-2+ backlog (deficit in thousands of minutes) never outranks it by size alone
        c.tracks.firstOrNull { it.id.endsWith("#skim") && available(it, day) && it.next() != null && deficit(c, it, day) > 0 } ?:
        c.tracks.filter { available(it, day) }.maxByOrNull { t -> (deficit(c, t, day) + 30) * (when { t.id.endsWith("#nahaei") -> 1.3; t.id.endsWith("#skim") -> 3.0; else -> 1.0 }) + (if (t.id.endsWith("#main")) 0.01 else 0.0) }

    /* ---------------- day cursor ---------------- */

    private inner class DayCursor(val day: Long, val info: DayInfo, val inClass: Boolean = false) {
        var wi = 0
        var t = info.windows.firstOrNull()?.start ?: 0
        var used = 0
        var pendingBreak = 0
        var sinceLong = 0
        val out = mutableListOf<PlannedBlock>()
        /** v8 (audit): room kept for the day's timed test + analysis (DailyPractice), so the day stays within its budget */
        // v13.2 capacity-first: the passes' own lesson tests are the day's practice — no separate 20′ timed-test reserve
        val practiceReserve: Int = if (!cf && !inClass && Load.active(input) && input.overrides[day]?.totalMinutes == null && !planner.isFinalExamDay(day, settings) && day < kd - 2 && info.budget >= DailyPractice.MIN_DAY)
            DailyPractice.reserveFor(info.budget) else 0
        val budget get() = info.budget - practiceReserve
        val left get() = budget - used

        /** longest block (≤ want) placeable now, skipping windows that cannot hold [minLen]. 0 if none. */
        fun room(minLen: Int, want: Int, at: Int? = null): Int {
            if (left < minLen) return 0
            // v3: probing never skips a window for good (a failed 40-minute probe must not hide room for a 15-minute block)
            var j = wi
            while (j < info.windows.size) {
                val w = info.windows[j]
                val s = (if (j == wi) max(t + pendingBreak, w.start) else w.start).let { if (at != null) max(it, at) else it }
                val avail = w.end - s
                if (avail >= minLen) return min(min(want, avail), left)
                j++
            }
            return 0
        }

        fun place(c0: Content, sid: String?, at: Int? = null): PlannedBlock {
            var c = c0
            // v9 engine2 (row 53b): an in-class block never runs past its class period — a 1–3′ rounding overshoot of the
            // last portion is cut (the work's own minutes stay planned later)
            if (inClass && c.portions.isNotEmpty()) {
                val w1 = info.windows[min(wi, info.windows.size - 1)]
                val s1 = max(t + pendingBreak, w1.start).let { if (at != null) max(it, at) else it }
                val over = s1 + c.minutes - w1.end
                if (over > 0 && pendingBreak - over >= data.v5.minBreak && s1 - over >= w1.start) pendingBreak -= over
                else if (over in 1..3 && c.portions.last().minutes > over + 5) {
                    val lp = c.portions.last()
                    c = Content(c.subjectId, c.title, c.portions.dropLast(1) + lp.copy(minutes = lp.minutes - over, fraction = lp.fraction * (lp.minutes - over) / lp.minutes), c.kind, c.note, c.chainNext)
                }
            }
            val m = c.minutes
            // first window (from the current one) that holds the block
            while (wi < info.windows.size - 1) {
                val w0 = info.windows[wi]
                val s0 = max(t + pendingBreak, w0.start).let { if (at != null) max(it, at) else it }
                if (s0 + m <= w0.end) break
                wi++; t = info.windows[wi].start; pendingBreak = 0; sinceLong = 0
            }
            val w = info.windows[wi]
            val s = max(t + pendingBreak, w.start).let { if (at != null) max(it, at) else it }
            val pass = c.portions.maxOfOrNull { it.pass } ?: 1
            val wcat = sid?.let { id -> ctxs.firstOrNull { it.id == id }?.let { weightCat(it) } } ?: if (c.kind.isShortKind) "light" else null
            val b = PlannedBlock(day, s, s + m, c.subjectId, c.title, c.portions, 0, info.phase.id, pass, kind = c.kind, note = c.note, weight = wcat)
            if (c.portions.any { it.kind.isMainStudy || it.kind == TaskKind.TEST_KONKUR }) c.portions.forEach { weekTouched += it.subjectId }
            out += b
            used += m
            t = s + m
            val rule = blockRule(sid)
            // v4: break scales with the block's heaviness (research v5 break table)
            val act = Breaks.activityOf(b)
            val v5 = data.v5
            pendingBreak = when {
                c.chainNext -> 0
                c.kind.isShortKind || c.kind == TaskKind.REVIEW -> v5.minBreak
                else -> { sinceLong++
                    if (sinceLong >= Breaks.longEvery(act, v5, rule.longEvery)) { sinceLong = 0; Breaks.longBreak(act, v5, rule.longBreak) }
                    else Breaks.shortBreak(act, v5, rule.brk) }
            }
            out[out.lastIndex] = b.copy(activity = act)
            return out.last()
        }

        /** Persist with real breakAfter values (gap to next block inside the same window, ≤ 30). */
        fun finish(): List<PlannedBlock> {
            val sorted = out.sortedBy { it.start }
            return sorted.mapIndexed { i, b ->
                val n = sorted.getOrNull(i + 1)
                val gap = if (n != null && sameWindow(b.end, n.start)) n.start - b.end else 0
                b.copy(breakAfter = if (gap in 1..30) gap else 0, longBreak = gap in 20..30)
            }
        }

        private fun sameWindow(a: Int, b: Int) = info.windows.any { a >= it.start && b <= it.end }
    }

    /* ---------------- content builders ---------------- */

    private fun mainContent(c: SubjectCtx, soft: Int, hard: Int, day: Long): Content? {
        val portions = mutableListOf<Portion>()
        var rem = soft
        var hardRem = hard
        var guard = 0
        while (rem >= 8 && guard++ < 12) {
            val t = bestTrack(c, day) ?: break
            val u = t.next() ?: break
            val p = take(u, rem, hardRem, day) ?: break
            portions += p
            if (p.kind == TaskKind.VIDEO) { weekVideo += p.minutes; dayVideo += p.minutes; if (p.subjectId !in SKILL_VIDEO) weekVideoOther += p.minutes }
            if (p.compensation) dayComp += p.minutes
            t.scheduled += p.minutes
            if (u.targetDay != null) t.scheduledAligned += p.minutes
            rem -= p.minutes; hardRem -= p.minutes
            if (u.reviewable) { touchedToday[u.id] = u; recentTouched.remove(u.id); recentTouched[u.id] = u; if (recentTouched.size > 8) recentTouched.remove(recentTouched.keys.first()) }
            if (u.finished) onUnitFinished(c, u, day)
            if (u.isTestUnit && !u.id.startsWith("ck:")) break // tests end the block: analysis follows (a «چک فوری» does not)
        }
        // v11 (goal 2): a hard base's reading that ended in this block takes its same-day «چک فوری» with it (≤ 10′ over the soft length)
        if (settings.engineV11) portions.lastOrNull()?.let { last ->
            val k = PrereqOrder.key(data, last.itemId)
            val rdU = unitsById[last.itemId]
            if (k != null && rdU != null && rdU.kind == TaskKind.READ_TEXTBOOK && rdU.pass <= 1 && rdU.finished) {
                val ck = unitsById["ck:$k"]
                if (ck != null && !ck.finished && hardRem + 12 >= ck.remainingMinutes) take(ck, ck.remainingMinutes.roundToInt() + 1, max(hardRem, 0) + 12, day)?.let { p ->
                    portions += p; c.tracks.firstOrNull { it.units.contains(ck) }?.let { t -> t.scheduled += p.minutes }
                    rem -= p.minutes; hardRem -= p.minutes
                    if (ck.finished) onUnitFinished(c, ck, day)
                }
            }
        }
        mergeSameItem(portions)
        var total = portions.sumOf { it.minutes }
        if (total < MB && hard >= MB && dayBlock == null) {
            // pad with extra practice so a reading/test block is never a tiny fragment
            val need = MB - total
            filler(c, need, day)?.let { portions += it; total += it.minutes }
        }
        if (portions.isEmpty()) return null
        c.minutesScheduled += total
        val kinds = portions.map { it.kind }.distinct()
        val title = "${c.subject.title} — ${kinds.joinToString(" + ") { it.fa }}"
        val hasTests = portions.any { it.kind.isTest && !it.itemId.startsWith("ck:") }
        return Content(c.id, title, portions, kinds.first(), chainNext = hasTests)
    }

    /** two consecutive pieces of the same item (e.g. pages 3–4 and 5) become one portion */
    private fun mergeSameItem(ps: MutableList<Portion>) {
        var i = 1
        while (i < ps.size) {
            val a = ps[i - 1]; val b = ps[i]
            if (a.itemId == b.itemId && a.kind == b.kind) {
                val u = unitsById[a.itemId]
                val m = if (u != null && a.pages.isNotEmpty()) {
                    val pg = a.pages + b.pages
                    val off = (a.pdfFrom ?: a.pageFrom ?: 0) - (a.pageFrom ?: 0)
                    val re = portionFor(u, (u.pages.indexOf(pg.first())).toDouble(), pg.size.toDouble(), a.minutes + b.minutes, a.fraction + b.fraction, 0)
                    re.copy(pdfFrom = pg.first() + off, pdfTo = pg.last() + off)
                } else if (u != null && a.videoFrom != null) {
                    portionFor(u, a.videoFrom.toDouble(), (b.videoTo ?: a.videoTo!!) - a.videoFrom.toDouble(), a.minutes + b.minutes, a.fraction + b.fraction, 0)
                } else if (u != null && a.tests != null && b.tests != null) {
                    portionFor(u, (a.qFrom?.let { it - (u.qFrom ?: it) } ?: 0).toDouble(), (a.tests + b.tests).toDouble(), a.minutes + b.minutes, a.fraction + b.fraction, 0)
                } else a.copy(minutes = a.minutes + b.minutes, fraction = a.fraction + b.fraction)
                ps[i - 1] = if (m.kind != a.kind) m.copy(kind = a.kind, detail = a.detail) else m; ps.removeAt(i)
            } else i++
        }
    }

    private fun filler(c: SubjectCtx, minutes: Int, day: Long): Portion? {
        val sid = c.id
        val lv = c.level
        return if (!planner.isFinalOnly(c.subject, profile.target)) {
            val per = learnPerTest(sid, lv)
            val n = max(3, ceil(minutes / per).toInt())
            val m = (n * per).roundToInt()
            val lessons = weekLessons[sid]?.takeLast(2)?.joinToString("، ") ?: "درس‌هایی که تا امروز خوانده‌ای"
            Portion("fill:$sid:$day", TaskKind.TEST_TALIFI, sid, "${c.subject.title} — تست تکمیلی",
                "${Fa.digits(n)} تست تألیفی تکمیلی از $lessons — هر تست حدود ${Texts.minutes(per)} دقیقه", m, 1.0, tests = n, perTest = per)
        } else {
            Portion("fill:$sid:$day", TaskKind.TASHRIHI, sid, "${c.subject.title} — تمرین تشریحی",
                "حل تمرین‌های پایان درس‌هایی که خوانده‌ای (تشریحی) — ${Fa.duration(minutes)}", minutes, 1.0)
        }
    }

    private fun onUnitFinished(c: SubjectCtx, u: WorkUnit, day: Long) {
        if (u.kind == TaskKind.READ_TEXTBOOK && u.lesson != null) readDoneDay["${u.book?.id}:${u.lesson.n}"] = day
        if (u.reviewable) registerReviews(u, day)
        // v3: a lesson waits for its consolidation step once it was read and tested (نهایی-only subjects: once read)
        val final = planner.isFinalOnly(c.subject, profile.target)
        if (u.lesson != null && u.pass <= 2 && ((u.kind == TaskKind.TEST_TALIFI && u.id.startsWith("tt:")) || (final && u.kind == TaskKind.READ_TEXTBOOK)))
            c.consolQueue += u to day
        if (u.lesson != null) weekLessons.getOrPut(c.id) { mutableListOf() }.let { l ->
            val t = "درس ${Fa.digits(u.lesson.n)} ${u.book?.let { Texts.bookShort(it) } ?: ""}".trim()
            if (t !in l) l += t
        }
        if (c.id !in pass1Done) {
            val main = c.tracks.firstOrNull { it.id.endsWith("#main") }
            if (main != null && main.units.filter { it.pass <= 1 }.all { it.finished }) pass1Done += c.id
        }
    }

    private fun analysisContent(list: List<PendingAnalysis>, soft: Int): Content? {
        if (list.isEmpty()) return null
        val ps = mutableListOf<Portion>()
        var rem = soft
        for (a in list) {
            if (rem < 5) break
            val m = min(a.minutes, rem)
            val f = a.fraction * m / a.minutes
            val u = a.testUnit
            val r = input.testResults[u.id]
            val detail = if (a.resized && r != null)
                "تحلیل ${Fa.digits(r.wrong + r.blank)} تست غلط/نزده و مرور ${Fa.digits(r.correct)} تست درست — علت هر غلط را در دفتر خطا بنویس"
            else "تحلیل ${Fa.digits(a.tests)} تست (پاسخ تشریحی همه، علت غلط‌ها در دفتر خطا) — حدود ${Texts.minutes(m.toDouble() / a.tests)} دقیقه برای هر تست"
            ps += Portion("an:${u.id}", TaskKind.ANALYSIS, u.subjectId, "تحلیل تست‌ها — ${if (u.title.all { it.code < 128 }) "تست‌های ترکیبی" else u.title}", detail, m, f, u.pass,
                tests = a.tests, analysisOf = u.id, resized = a.resized, bookletId = u.booklet?.id, compensation = "an:${u.id}" in compItems)
            rem -= m
        }
        if (ps.isEmpty()) return null
        val sid = ps.map { it.subjectId }.distinct().singleOrNull()
        // v9: a mixed analysis («all») has no subject name (was «تحلیل تست‌ها — all»)
        return Content(sid, "تحلیل تست‌ها" + (sid?.let { data.subjectById[it]?.title }?.let { " — $it" } ?: ""), ps, TaskKind.ANALYSIS)
    }

    /**
     * v7 review block: due lessons GROUPED PER SUBJECT (one subject after the other, never interleaved). The first
     * subject always goes in; further subjects are added while they fit, so three small subjects make one 30′ block
     * instead of three stretched 15′ blocks (that ate the main study time). When a subject does not fit [cap], its
     * longer-interval items are shrunk (merged into a quicker pass, ≥ 4′ each); offsets 1–2 keep their time.
     */
    private fun reviewContent(list: List<Due>, cap: Int, day: Long): Pair<Content, List<Due>>? {
        val minBlock = if (cf && cfShortIds.isNotEmpty()) CapacityFirst.MIN_REVIEW_BLOCK else 15
        if (list.isEmpty() || cap < minBlock) return null
        val order = list.map { it.subjectId }.distinct()
        val ps = mutableListOf<Portion>(); val used = mutableListOf<Due>()
        var rem = cap
        val sids = mutableListOf<String>()
        for ((k, sid) in order.withIndex()) {
            val mine = list.filter { it.subjectId == sid }
            val shortM = mine.filter { shortReview(it) }.sumOf { it.minutes }
            val longs = mine.filter { !shortReview(it) }
            val longM = longs.sumOf { it.minutes }
            // a second subject joins only when its short reviews fit whole and its long ones keep ≥ 4′ each
            if (k > 0 && (shortM + 4 * longs.size > rem || rem < 8)) continue
            val scale = if (shortM + longM <= rem || longM == 0) 1.0 else ((rem - shortM).toDouble() / longM).coerceAtLeast(0.0)
            val final = planner.isFinalOnly(data.subjectById[sid] ?: continue, profile.target)
            var any = false
            for (d in mine) {
                val short = shortReview(d)
                val m = (if (short) d.minutes else max(4, (d.minutes * scale).roundToInt())).coerceAtMost(rem)
                if (m < 4) break
                val orig = overdueOriginal[d.itemId] ?: d.dueDay
                val late = if (orig < day) " · از ${Fa.date(orig, withYear = false)}" else ""
                val how = if (short) "بدون کتاب ۳ نکته رو بنویس، بعد با کتاب چک کن"
                    else if (final) "بدون کتاب ۳ نکته بنویس، بعد ۵ سؤال تشریحی کوتاه"
                    else "بدون کتاب ۳ نکته بنویس، بعد ۱۰ تست"
                // v11 (research §4 قاعدهٔ ۱ و ۳): R3 (+7), R4 (+21) and maintenance are a short closed-book recall + a timed Konkur
                // set while the phase's timed share is below its target (to Nowruz 30 %, Nowruz–خرداد 60 %, تیر–مرداد 87 %)
                if (settings.engineV11 && !short && !final && d.interval >= 7 && m >= 10 && timedBehind(day)) {
                    val rec = 4; val tm = m - rec
                    val per = timedPerTest(d.subjectId, day)
                    val n = max(3, floor(tm / per).toInt())
                    ps += Portion(d.itemId, TaskKind.REVIEW, d.subjectId, "مرور — ${d.title}", "بدون کتاب ۳ نکته بنویس$late", rec, 1.0, d.pass,
                        reviewInterval = d.interval, dueDay = orig, compensation = late.isNotEmpty())
                    ps += Portion("rt:${d.itemId.removePrefix("rv:")}", TaskKind.TEST_KONKUR, d.subjectId, "تست زمان‌دار — ${d.title}",
                        "${Fa.digits(n)} تست زمان‌دار همین درس با زمان کنکور، هر تست ${Texts.minutes(per)} دقیقه؛ غلط‌ها به دفتر خطا", tm, 1.0, d.pass,
                        tests = n, perTest = per, dueDay = orig)
                    used += d; rem -= m; any = true
                    continue
                }
                ps += Portion(d.itemId, TaskKind.REVIEW, d.subjectId, "مرور — ${d.title}", "$how$late", m, 1.0, d.pass,
                    reviewInterval = d.interval, dueDay = orig, compensation = late.isNotEmpty(), tests = if (!short && !final) 10 else null)
                used += d; rem -= m; any = true
            }
            if (any) sids += sid
            if (rem < 8) break
        }
        if (ps.isEmpty()) return null
        var total = ps.sumOf { it.minutes }
        if (total < minBlock) {
            val diff = minBlock - total
            ps[ps.lastIndex] = ps.last().let { it.copy(minutes = it.minutes + diff) }; total = minBlock
        }
        val sid0 = sids.singleOrNull()
        val title = if (sid0 != null) "مرور — ${subjTitle(sid0)}" else if (sids.size == 2) "مرور — " + sids.joinToString(" و ") { subjTitle(it) } else "مرور — ${Fa.digits(sids.size)} درس"
        return Content(sid0, title, ps, TaskKind.REVIEW) to used
    }

    /* ---------------- main loop ---------------- */

    /** v9 row 55: the numbers behind the fitting (see [PlanBreakdown]) */
    internal fun makeBreakdown(capTotal: Double, goal: Int): PlanBreakdown {
        val cs = buildCatalog(5, 1.0); applyProgress()
        fun need(u: WorkUnit) = u.remainingMinutes + if (u.isTestUnit) u.remainingMinutes * u.analysisRatio.coerceAtMost(1.0) else 0.0
        val konkur = cs.flatMap { it.tracks }.filter { it.id.endsWith("#main") && it.kindLabel == "کنکور" }.flatMap { it.units }
        val others = cs.flatMap { it.tracks }.filter { !it.id.endsWith("#skim") && !(it.id.endsWith("#main") && it.kindLabel == "کنکور") }.flatMap { it.units }
        // v9 engine6 (I2: pass-5 need 3 772′ > pass-4 3 716′): the last pass's timed whole Konkur sections (one past Konkur subject
        // section per grade book, «دور آخر — با زمان کنکور») are mock-exam practice, not a reading pass. They are counted on their
        // own ([PlanBreakdown.timedSectionsNeed]) and still added to the total of all 5 passes, so every «k passes fit» sum is unchanged.
        fun timedSection(u: WorkUnit) = u.kind == TaskKind.TEST_KONKUR && u.timed && u.note == LAST_PASS_TIMED_TAG
        val timedSections = konkur.filter { timedSection(it) }.sumOf { need(it) }.roundToInt()
        val passNeed = (1..5).map { k -> konkur.filter { (if (k == 1) it.pass <= 1 else it.pass == k) && !timedSection(it) }.sumOf { need(it) }.roundToInt() }
        val nahaeiNeed = others.sumOf { need(it) }.roundToInt()
        // the spaced reviews of every pass-1 lesson at the review schedule (row 7: 1, 3, 7, 14, 30, 60 days)
        val ivs = settings.reviewIntervals.filter { it > 0 }
        val reviewNeed = konkur.filter { it.pass <= 1 && it.reviewable }.sumOf { u -> ivs.sumOf { iv -> ReviewLevels.minutes(iv, u.totalMinutes) } }
        val activeDays = days.count { it <= mainEnd && (infos[it]?.budget ?: 0) > 0 }.coerceAtLeast(1)
        val capFinals = days.filter { it < nahaeiStart && it <= mainEnd }.sumOf { d -> passCapOf(d) }
        // full passes k fit when the Konkur passes 1..k plus the نهایی work (fixed) fit the capacity for passes
        val cum = (1..5).map { k -> passNeed.take(k).sum() + nahaeiNeed + (if (k == 5) timedSections else 0) }
        val fit = cum.count { it <= capTotal }
        val fitF = cum.count { it <= capFinals }
        val perDay = cum.map { (it / ReadingConstants.PASS_CAPACITY_SHARE / activeDays).roundToInt() }
        val later = passNeed.drop(1).take(goal - 1).sum()
        val p1Share = if (passNeed[0] + later > 0) passNeed[0].toDouble() / (passNeed[0] + later) else 1.0
        // pass 1 per subject (Konkur and نهایی-only main tracks)
        val rows = cs.mapNotNull { c -> val t = c.tracks.firstOrNull { it.id.endsWith("#main") } ?: return@mapNotNull null
            val us = t.units.filter { it.pass <= 1 }
            if (us.isEmpty()) return@mapNotNull null
            val rd = us.filter { it.kind == TaskKind.READ_TEXTBOOK }
            val pages = rd.sumOf { it.pages.size }
            val readMin = rd.sumOf { it.remainingMinutes }
            val vid = us.filter { it.kind == TaskKind.VIDEO }.sumOf { it.remainingMinutes }
            val found = us.filter { it.kind == TaskKind.PREREQ }.sumOf { it.remainingMinutes }
            val tt = us.filter { it.isTestUnit }
            val tash = us.filter { it.kind == TaskKind.TASHRIHI }.sumOf { it.remainingMinutes }
            val known = setOf(TaskKind.READ_TEXTBOOK, TaskKind.VIDEO, TaskKind.PREREQ, TaskKind.TASHRIHI)
            val other = us.filter { it.kind !in known && !it.isTestUnit }.sumOf { it.remainingMinutes }
            SubjectPass1(c.id, Fa.text(c.subject.title), t.kindLabel, rd.size, pages, if (pages > 0) readMin / pages else 0.0, readMin.roundToInt(),
                vid.roundToInt(), found.roundToInt(), tt.sumOf { it.tests }, tt.sumOf { it.remainingMinutes }.roundToInt(),
                tt.sumOf { it.remainingMinutes * it.analysisRatio.coerceAtMost(1.0) }.roundToInt(), tash.roundToInt(), other.roundToInt())
        }
        val bdDays = days.map { d -> BreakdownDay(d, runCatching { planner.dayTypeFor(d, input).name }.getOrDefault(""), infos[d]?.budget ?: 0, inClass[d]?.sumOf { it.minutes } ?: 0) }
        val weeks = bdDays.groupBy { (it.epochDay - start) / 7 }.map { (_, l) -> BreakdownWeek(l.first().epochDay, l.sumOf { it.homeMinutes }, l.sumOf { it.inClassMinutes }) }
        val home = bdDays.sumOf { it.homeMinutes }; val cls = bdDays.sumOf { it.inClassMinutes }
        val capAll = days.filter { it <= mainEnd }.sumOf { d -> (infos[d]?.budget ?: 0) + (inClass[d]?.sumOf { it.minutes } ?: 0) }
        val reserve = (capAll - capTotal).roundToInt().coerceAtLeast(0)
        val p1 = rows.filter { it.exam == "کنکور" }
        fun h(m: Int) = Fa.duration(m)
        val lines = listOf(
            "وقت مطالعه تا کنکور: ${h(home)} در خانه" + (if (cls > 0) " و ${h(cls)} داخل کلاس" else "") + "؛ سهم دورها تا پایان دورهای اصلی ${h(capTotal.roundToInt())}، مرور و تمرین روزانه ${h(reserve)}.",
            "دور اول کنکور ${h(passNeed[0])}: خواندن ${Fa.digits(p1.sumOf { it.pages })} صفحه ${h(p1.sumOf { it.readingMinutes })}، فیلم ${h(p1.sumOf { it.videoMinutes })}، پیش‌نیاز ${h(p1.sumOf { it.foundationMinutes })}، " +
                "${Fa.digits(p1.sumOf { it.tests })} تست ${h(p1.sumOf { it.testMinutes })} و تحلیل ${h(p1.sumOf { it.analysisMinutes })}.",
            "دورهای دوم تا ${ORD_FA.getOrElse(goal - 1) { Fa.digits(goal) }} ${h(later)} لازم دارد و بعد از تمام شدن دور اول چیده می‌شود؛ مرورهای چندروز بعد ${h(reviewNeed)}؛ کارهای نهایی ${h(nahaeiNeed)}.",
            "با این ساعت‌ها ${Fa.digits(fit)} دور کامل تا پایان دورهای اصلی جا می‌شود" + (if (fit < goal) "؛ برای ${Fa.digits(goal)} دور حدود ${h(perDay[goal - 1])} در روز لازم است." else ".")
        )
        return PlanBreakdown(start, kd, mainEnd, nahaeiStart, bdDays, weeks, home, cls, capTotal.roundToInt(), reserve, rows, passNeed, nahaeiNeed, reviewNeed,
            goal, later, p1Share, null, fit, fitF, perDay, lines, timedSections)
    }
    private val LAST_PASS_TIMED_TAG = "دور آخر — با زمان کنکور"
    private val ORD_FA = listOf("اول", "دوم", "سوم", "چهارم", "پنجم")

    /** capacity of a day for the passes: 70 % of its budget (reviews, weekly reviews, drills take the rest), test-share
     *  adjusted, plus its in-class minutes (row 53) at the same share */
    // v10 (fix 3): the tests of passes ≥ 2 are part of passNeed already — the test-share factor subtracted them a second time
    private fun passCapOf(d: Long): Double = ((infos[d]?.budget ?: 0) + (inClass[d]?.sumOf { it.minutes } ?: 0)) * ReadingConstants.PASS_CAPACITY_SHARE

    /**
     * v9 row 53: the in-class windows of [day] get only light book work — due spaced reviews first (≤ half), then the
     * next textbook reading or short untimed lesson test of the subject that needs it most (never a video, a timed
     * test or a mock). It counts toward the passes like any other block; the analysis of a test follows later today.
     */
    private fun placeInClass(day: Long) {
        val ws = inClass[day] ?: return
        val total = ws.sumOf { it.minutes }
        val info0 = infos[day] ?: return
        val cur = DayCursor(day, DayInfo(day, total, ws, info0.holiday, info0.off, info0.phase), inClass = true)
        val latest = dues.filter { it.dueDay <= day && it.interval >= 1 }.groupBy { it.unitId }.mapValues { e -> e.value.maxBy { it.interval } }
        var queue = latest.values.sortedBy { it.dueDay }
        var revLeft = total / 2
        while (queue.isNotEmpty() && revLeft >= 15) {
            val r = cur.room(15, min(30, revLeft)); if (r < 15) break
            val (c, used) = reviewContent(queue, r, day) ?: break
            cur.place(Content(c.subjectId, c.title, c.portions, c.kind, note = IN_CLASS_NOTE, chainNext = false), c.subjectId)
            dues.removeAll(used.toSet()); used.forEach { reviewPlaced(it, day) }
            revLeft -= c.minutes; queue = queue - used.toSet()
        }
        var guard = 0
        while (cur.left >= 15 && guard++ < 8) {
            val want = cur.room(15, min(45, cur.left)); if (want < 15) break
            val pick = ctxs.mapNotNull { c -> val t = bestTrack(c, day) ?: return@mapNotNull null; val u = t.next() ?: return@mapNotNull null
                if (!(u.kind == TaskKind.READ_TEXTBOOK || (u.kind == TaskKind.TEST_TALIFI && !u.timed && u.id.startsWith("tt:")))) null else Triple(c, t, u) }
                .maxByOrNull { (c, _, _) -> subjectScore(c, day) } ?: break
            val (c, t, u) = pick
            val p = take(u, want, want, day) ?: break
            t.scheduled += p.minutes; if (u.targetDay != null) t.scheduledAligned += p.minutes
            c.minutesScheduled += p.minutes
            if (u.reviewable) touchedToday[u.id] = u
            cur.place(Content(c.id, "${c.subject.title} — ${p.kind.fa}", listOf(p), p.kind, note = IN_CLASS_NOTE), c.id)
            if (u.isTestUnit) pendingAnalysis += makeAnalysis(u, p.fraction)
            if (u.finished) onUnitFinished(c, u, day)
        }
        blocks += cur.finish()
    }

    fun run(): PlanResult {
        prepareBooklets()
        val active = subjects
        if (days.isEmpty() || active.isEmpty()) {
            return PlanResult(emptyList(), emptyList(), emptyList(), listOf("تاریخ کنکور گذشته یا درسی برای برنامه‌ریزی نیست."),
                PlanStats(0, 0, 0, 0, 1.0, 0), kd, active.map { it.id })
        }
        // ---- fit passes into the capacity ----
        // capacity left for the passes: 80% of the budget (reviews, weekly, drills take the rest) minus the extra practice
        // time the test-share rule adds on top of the tests that are part of the passes (~35%)
        val capTotal = days.filter { it <= mainEnd }.sumOf { d -> passCapOf(d) }
        // v9 row 51 (the user: passes 2–4 and reviews are extremely important; default goal 4 passes): the goal «تعداد دور» is
        // kept, later passes keep the research ratios of pass 1 (standards.json passes: ×0.5, ×0.3; pass 4 ×0.22 and pass 5
        // ×0.2 are engine assumptions, notes/v9_pass_budget.md), and pass 1 is the part that is sized to fit: its share of
        // the time is reserved up front ([p1Deadline]) and, when it is short, the lower-value lessons are read fast first.
        val wanted = settings.passesTarget.coerceIn(2, 5)
        passGoal = wanted
        fun required(P: Int, s: Double): Double {
            val cs = buildCatalog(P, s)
            applyProgress()
            val units = cs.flatMap { it.tracks }.filter { !it.id.endsWith("#skim") }.flatMap { it.units }
            val tests = units.filter { it.isTestUnit }.sumOf { it.remainingMinutes * it.analysisRatio.coerceAtMost(1.0) }
            return units.sumOf { it.remainingMinutes } + tests
        }
        val chosenP = wanted; val chosenS = 1.0
        var req = required(wanted, 1.0)
        val need1All = required(1, 1.0)
        // v11 «مباحث حذفی من»: the time the dropped lessons free (all their passes, tests + analysis) and lessons that hard-depend on one
        if (settings.droppedLessons.isNotEmpty()) {
            ignoreDrops = true; val full = required(wanted, 1.0); ignoreDrops = false
            req = required(wanted, 1.0)
            droppedFreedMinutes = (full - req).coerceAtLeast(0.0).roundToInt()
            val names = settings.droppedLessons.sorted().mapNotNull { k -> data.bookById[k.substringBefore(':')]?.let { "${Texts.bookShort(it)} درس ${Fa.digits(k.substringAfter(':').toIntOrNull() ?: 0)}" } }
            honest += "مباحث حذفی تو: ${names.take(6).joinToString("، ")}${if (names.size > 6) " و ${Fa.digits(names.size - 6)} درس دیگر" else ""}؛ با حذف آن‌ها حدود ${Fa.duration(droppedFreedMinutes)} آزاد شد و به مرور و دورهای بعدی درس‌های دیگر می‌رسد."
            val deps = data.books.flatMap { b -> b.lessons.map { "${b.id}:${it.n}" } }.filter { it !in settings.droppedLessons }
                .mapNotNull { k -> data.prereqs.of(k).firstOrNull { it in settings.droppedLessons }?.let { k to it } }
            deps.take(4).forEach { (k, r) ->
                val bk = data.bookById[k.substringBefore(':')]; val br = data.bookById[r.substringBefore(':')]
                if (bk != null && br != null) honest += "درس ${Fa.digits(k.substringAfter(':').toIntOrNull() ?: 0)} ${Texts.bookShort(bk)} به مبحث حذفی درس ${Fa.digits(r.substringAfter(':').toIntOrNull() ?: 0)} ${Texts.bookShort(br)} وابسته است؛ قبلش پایهٔ آن را کوتاه مرور کن."
            }
        }
        laterNeed = (req - need1All).coerceAtLeast(0.0)
        // v9 row 51 / 55: how many full passes the time holds (by the end of the main passes / by the نهایی), minutes per
        // study day for 1..5 full passes, and the whole calculation (PlanBreakdown) — the same capacity rule as the fitting
        breakdown = makeBreakdown(capTotal, wanted)
        fitPasses = breakdown!!.passesFit; fitPassesFinals = breakdown!!.passesFitByFinals; perDayPasses = breakdown!!.perDayForPasses
        if (req > capTotal) {
            val need3 = required(3, 1.0)
            val activeDays = days.count { it <= mainEnd && (infos[it]?.budget ?: 0) > 0 }.coerceAtLeast(1)
            shortfallPerDay3 = (need3 / 0.8 / activeDays).roundToInt()
            req = required(wanted, 1.0)
        }
        passes = chosenP; passScale = chosenS
        // v9 (the user: never hide the shortfall): the exact numbers on every plan, calm wording
        run {
            val activeDays = days.count { it <= mainEnd && (infos[it]?.budget ?: 0) > 0 }.coerceAtLeast(1)
            // all the work of passes ≤ k (reading, video, tests + their analysis, reviews) of a full 3-pass catalog, spread over the study days
            val cs3 = buildCatalog(3, 1.0); applyProgress()
            val us3 = cs3.flatMap { it.tracks }.filter { !it.id.endsWith("#skim") }.flatMap { it.units }
            fun upTo(k: Int) = us3.filter { it.pass in 1..k }.sumOf { it.remainingMinutes + if (it.isTestUnit) it.remainingMinutes * it.analysisRatio.coerceAtMost(1.0) else 0.0 }
            // v9 engine2: ONE source of truth for «′/day for k passes» — the breakdown's capacity rule (PlanBreakdown.perDayForPasses);
            // the old separate estimate (all work of passes ≤ k / study days, without the 70 % pass share) gave 241′ vs 432′
            val per1 = perDayPasses.getOrNull(0) ?: (upTo(1) / activeDays).roundToInt()
            val per3 = perDayPasses.getOrNull(2) ?: (upTo(3) / activeDays).roundToInt()
            val planned = (days.filter { it <= mainEnd }.sumOf { infos[it]?.budget ?: 0 }.toDouble() / activeDays).roundToInt()
            shortfall = Shortfall(per1, per3, planned)
            if (req > capTotal) honest += "برای یک دور کامل با خواندن، فیلم، تست و تحلیل حدود ${Fa.duration(per1)} در روز لازم است و برای سه دور کامل حدود ${Fa.duration(per3)} در روز؛ " +
                "برنامه‌ی الان ${Fa.duration(planned)} در روز است؛ اول دور اول همه‌ی درس‌ها چیده می‌شود و دورهای دوم تا ${when (chosenP) { 2 -> "دوم"; 3 -> "سوم"; 4 -> "چهارم"; else -> "پنجم" }} در وقتی که بعد از آن می‌ماند."
        }
        // if even the first pass (with its tests + analysis) does not fit, defer the lowest-value lessons
        run {
            val cs = buildCatalog(passes, passScale); applyProgress()
            val p1 = cs.flatMap { it.tracks }.filter { it.id.endsWith("#main") || it.id.endsWith("#nahaei") }.flatMap { it.units }.filter { it.pass <= 1 }
            fun need(us: List<WorkUnit>) = us.sumOf { it.remainingMinutes + if (it.isTestUnit) it.remainingMinutes * it.analysisRatio else 0.0 }
            val total = need(p1)
            // v9 row 51: pass 1 gets only its share of the time; the later passes keep theirs
            // v9 engine3 (main 20:23, the user): pass 1 of every lesson comes FIRST and may take the whole pass capacity; passes
            // 2..goal only fill the time left after it (row 51's proportional share starved pass 1: 360′ 83 % → 35 %).
            // -Dkonkur.p1share restores the old proportional share (diagnostics only).
            val room = if (laterNeed > 0 && P1_SHARE) capTotal * (total / (total + laterNeed)).coerceAtMost(1.0) else capTotal * ReadingConstants.PASS1_ROOM_SHARE
            // v9 engine4 (main 21:08, the user decided: pass 1 must fit the WHOLE syllabus): with own hours / passFirst the first
            // reading of every lesson is the floor ([PassFirst]), so no lesson is cut to a «خواندن سریع» (60 %) reading there;
            // what does not fit is reported as pass-1 minutes left, never hidden by a smaller need
            if (total > room && !PassFirst.active(settings)) {
                val byLesson = p1.filter { it.book != null && it.lesson != null && it.book.inKonkur && !it.book.subjectId.let { s -> data.subjectById[s]?.farhangianOnly == true } }
                    .groupBy { "${it.book!!.id}:${it.lesson!!.n}" }
                fun value(k: String, us: List<WorkUnit>): Double {
                    val b = us.first().book!!; val l = us.first().lesson!!
                    val bookValue = (b.priorityV3 ?: 50.0) / 100.0
                    val q = l.estKonkurQuestions ?: (l.konkurWeight / 3.0)
                    // v3: score per hour — subject yield (coefficient × questions × realistic target) × lesson weight ÷ hours
                    return yieldWeight(b.subjectId) * (bookValue * 0.5 + q * 0.5 + l.konkurWeight * 0.1) / (need(us) / 60.0).coerceAtLeast(0.3)
                }
                val sorted = byLesson.entries.sortedBy { value(it.key, it.value) }
                var cut = total - room
                val d = LinkedHashSet<String>()
                // a fast pass keeps ~60% of the time: defer until the saving covers the gap
                for (e in sorted) { if (cut <= 0) break; d += e.key; cut -= need(e.value) * (1 - ReadingConstants.FAST_PASS_KEEP) }
                deferred = d
                if (d.isNotEmpty()) {
                    // v9: name them and say how much time the fast reading saves (never hidden)
                    val saved = d.sumOf { k -> need(byLesson.getValue(k)) * (1 - ReadingConstants.FAST_PASS_KEEP) }.roundToInt()
                    val names = d.mapNotNull { k -> val b = data.bookById[k.substringBefore(':')]; val n = k.substringAfter(':').toIntOrNull()
                        b?.let { "${Fa.text(it.title)} درس ${Fa.digits(n ?: 0)}" } }
                    honest += "${Fa.digits(d.size)} درس با خواندن سریع می‌آید (حدود ${Fa.duration(saved)} کمتر از خواندن کامل): ${names.take(12).joinToString("، ")}${if (names.size > 12) " و ${Fa.digits(names.size - 12)} درس دیگر" else ""}. با بالا رفتن ساعت‌ها کامل می‌شوند."
                    deferredSaved = saved; deferredCount = d.size
                }
            }
        }
        ctxs = buildCatalog(passes, passScale)
        applyProgress()
        // v9 row 51: pass 1 of the Konkur subjects ends where its share of the study time ends; from then on the time is
        // reserved for passes 2..goal and the spaced reviews (pass-1 reading left over is reported, never hidden)
        run {
            val mains = ctxs.flatMap { it.tracks }.filter { it.id.endsWith("#main") && it.kindLabel == "کنکور" }
            val us = mains.flatMap { it.units }
            fun need(l: List<WorkUnit>) = l.sumOf { it.remainingMinutes + if (it.isTestUnit) it.remainingMinutes * it.analysisRatio.coerceAtMost(1.0) else 0.0 }
            val n1 = need(us.filter { it.pass <= 1 }); val nL = need(us.filter { it.pass >= 2 })
            if (P1_SHARE && n1 > 0 && nL > 0 && settings.passesTarget >= 2) {
                val frac = n1 / (n1 + nL)
                val total = cap(start, mainEnd)
                p1Deadline = days.firstOrNull { it <= mainEnd && cap(start, it) >= frac * total } ?: mainEnd
            }
        }
        fun cutP1(u: WorkUnit): Boolean = curDay > p1Deadline && u.pass <= 1
        // v10 (fix 1, replaces the v9 engine3 global barrier «a later pass starts only when pass 1 of EVERY Konkur lesson is
        // finished»): per lesson — pass k of a lesson may start once its pass k−1 reading is finished and
        // [PlanSettings.laterPassGapDays] have passed; a non-reading unit of pass k waits for its own pass-k reading; a past-Konkur
        // slice of pass k waits for the pass-k reading listed before it. Pass-1 units keep priority in [Track.next].
        val prevRead = HashMap<String, WorkUnit>()
        for (c in ctxs) for (t in c.tracks) if (t.id.endsWith("#main") && t.kindLabel == "کنکور") {
            var lastRd: WorkUnit? = null
            for (u in t.units) { if (u.kind == TaskKind.READ_TEXTBOOK) lastRd = u else if (u.pass >= 2 && u.book == null && lastRd != null && lastRd.pass == u.pass) prevRead[u.id] = lastRd }
        }
        fun prevEnd(u: WorkUnit): Long = lastUnitDay[u.subjectId + "#" + u.id] ?: (Long.MIN_VALUE / 4)
        fun prevPassDone(u: WorkUnit, gap: Int): Boolean {
            val b = u.book; val l = u.lesson
            if (b == null || l == null) return prevRead[u.id]?.let { it.finished && curDay - prevEnd(it) >= 0 } ?: true
            val key = "${b.id}:${l.n}"
            val prev = unitsById["rd:$key:${u.pass - 1}"] ?: return true
            if (!prev.finished || curDay - prevEnd(prev) < gap) return false
            if (u.kind != TaskKind.READ_TEXTBOOK) unitsById["rd:$key:${u.pass}"]?.let { if (!it.finished) return false }
            return true
        }
        for (c in ctxs) for (t in c.tracks) if (t.id.endsWith("#main") && t.kindLabel == "کنکور") {
            t.cut = { u -> cutP1(u) || (u.pass >= 2 && !prevPassDone(u, settings.laterPassGapDays)) }
            // v11: a ripe later pass never goes before an open pass 1 of its own subject (v10 let it, from the pass-1 target day on, and
            // pass 1 stalled: 9221′ left, 5 h of pass-1 reading in all of تیر); while pass 1 is open, later passes only take the time
            // its blocked heads leave ([Track.next] heads.isEmpty())
            val sid0 = c.id
            if (settings.v10 && settings.laterPassRipeDays > 0) t.ripe = { u -> u.pass >= 2 && curDay >= pass1Target && prevPassDone(u, settings.laterPassRipeDays) &&
                (!settings.engineV11 || sid0 in pass1Done) }
            // v13.1 FitAll: passes 2..4 are spaced review across the year — a lesson's pass k comes once its pass k−1 ended
            // [FitAll.SPACING_DAYS] (k) ago, before new pass-1 lessons (the durations are scaled so that everything fits)
            if (settings.fitAll && FitAll.INTERLEAVE) t.ripe = { u -> u.pass >= 2 && prevPassDone(u, FitAll.spacing(u.pass)) }
        }
        // v5: parallel grade streams in the first pass (each stream advances; cross-stream prerequisites respected)
        if (settings.parallelGrades) for (c in ctxs) for (t in c.tracks) if (t.id.endsWith("#main")) {
            t.streamed = true
            t.allow = { u -> prereqDone(u) && !memoryDelayed(u) && gate(u) && newLessonOk(u) }
        }
        // v6: every other track goes through the same gate; the نهایی stream of Konkur subjects waits for the Konkur reading
        for (c in ctxs) for (t in c.tracks) if (!t.streamed) {
            t.allow = if (t.id.endsWith("#nahaei")) { u -> gate(u) && nahaeiReady(u) } else { u -> gate(u) }
        }
        // v13.2 capacity-first (FitAll): latest-finish deadlines for every lesson × pass, EDF pickers, adaptive caps
        if (cf) cfSetup()
        ctxs.flatMap { it.tracks }.forEach { t ->
            t.remainingAtStart = t.remaining
            t.aligned = t.units.filter { it.targetDay != null && !it.finished }.groupBy { it.targetDay!! }.map { (d, us) -> d to us.sumOf { it.remainingMinutes } }.sortedBy { it.first }
        }
        initReviewsFromProgress()
        // v3: lessons finished in the last week (before this re-plan) wait for their consolidation step
        for (c in ctxs) {
            val fin = planner.isFinalOnly(c.subject, profile.target)
            val recent = c.tracks.flatMap { it.units }.filter { it.lesson != null && it.pass <= 2 && it.finished &&
                    ((it.kind == TaskKind.TEST_TALIFI && it.id.startsWith("tt:")) || (fin && it.kind == TaskKind.READ_TEXTBOOK)) }
                .mapNotNull { u -> input.progress[u.id]?.completedDay?.takeIf { it >= start - 7 }?.let { u to it } }.sortedBy { it.second }
            c.consolQueue += recent
        }
        val requiredMinutes = req.roundToInt()

        for (c in ctxs) {
            val main = c.tracks.first()
            if (main.units.filter { it.pass <= 1 }.all { it.finished }) pass1Done += c.id
            val lastDone = input.progress.entries.filter { (k, v) -> v.completedDay != null && unitsById[k]?.subjectId == c.id && unitsById[k]?.kind?.isMainStudy == true }
                .maxOfOrNull { it.value.completedDay!! }
            if (lastDone != null) c.lastMainDay = lastDone
        }

        for (day in days) simulateDay(day)

        // ---- results ----
        val leftover = ctxs.flatMap { it.tracks }.flatMap { it.units }.filter { !it.finished }
        val unscheduledMin = leftover.sumOf { it.remainingMinutes }.roundToInt()
        if (passes < wanted || passScale < 1.0) {
            warnings += "برنامهٔ ${Fa.digits(passes)} دوره چیده شد؛ دورهای بعدی سریع و تست‌محورند."
        }
        if (unscheduledMin > 30) warnings += "درس‌های پرامتیاز جلوتر چیده شد؛ هر ساعت اضافه خودکار به درس‌های بعدی می‌رسد."
        if (nahaei) {
            val late = ctxs.filter { c ->
                val g12 = c.tracks.first().units.filter { it.pass == 1 && it.book?.grade == 12 && it.kind == TaskKind.READ_TEXTBOOK }
                val endDay = g12.mapNotNull { u -> lastUnitDay[u.subjectId + "#" + u.id] }.maxOrNull()
                g12.isNotEmpty() && (g12.any { !it.finished } || (endDay != null && endDay > nahaeiStart))
            }
            if (late.isNotEmpty()) warnings += "ماه امتحان نهایی روی خلاصه و سؤالات امتحانی دوازدهم تمرکز دارد."
        }
        val catalog = unitsById.values.map { u ->
            ItemInfo(u.id, u.kind, u.subjectId, u.pass, u.totalMinutes, u.title, u.pages.size, u.tests, footage = u.footage)
        }.sortedBy { it.id }
        val status = subjectStatus(leftover)
        status.filter { it.behindMinutes >= 120 }.forEach {
            warnings += "«${it.title}» در روزهای آینده کمی بیشتر وقت گرفت تا هم‌گام شود."
        }
        val pass1End = ctxs.flatMap { c -> c.tracks.first().units.filter { it.pass <= 1 } }.mapNotNull { lastUnitDay[it.subjectId + "#" + it.id] }.maxOrNull()
        val out = blocks.sortedWith(compareBy({ it.epochDay }, { it.start })).let { bs ->
            input.horizonDays?.let { h -> bs.filter { it.epochDay < start + h } } ?: bs
        }
        val totalWork = ctxs.flatMap { it.tracks }.flatMap { it.units }.sumOf { it.totalMinutes }.coerceAtLeast(1.0)
        val stats = PlanStats(
            days = days.size, capacityMinutes = capPrefix.last().roundToInt(), requiredMinutes = requiredMinutes,
            passesPlanned = passes, passFactorScale = passScale, unscheduledMinutes = unscheduledMin,
            plannedMinutes = blocks.filter { !it.optional }.sumOf { it.minutes }, pass1EndDay = pass1End, mainEndDay = mainEnd,
            coverage = ((totalWork - unscheduledMin) / totalWork).coerceIn(0.0, 1.0),
            nahaeiPasses = if (nahaei) 3 else 0,
            onePassPerDay = shortfall?.onePassPerDay ?: 0, threePassPerDay = shortfall?.threePassPerDay ?: 0, plannedPerDay = shortfall?.plannedPerDay ?: 0,
            deferredLessons = deferredCount, deferredSavedMinutes = deferredSaved,
            passGoal = passGoal, passesFit = fitPasses, passesFitByFinals = fitPassesFinals,
            pass1DeadlineDay = p1Deadline.takeIf { it != Long.MAX_VALUE }, perDayForPasses = perDayPasses,
            fitCapacityFirst = cf, fitSigma = if (cf) cfSigma else 0.0, fitAlapShortMinutes = cfAlap?.shortMinutes?.roundToInt() ?: 0,
            fitRelaxations = cfRelax.groupingBy { it.kind }.eachCount(),
            fitRelaxSample = cfRelax.take(40).map { "${JalaliDate.ofEpochDay(it.day).toIso()} ${it.kind} ${it.unitId}" }
        )
        // v13.2: a lesson started before its prerequisite was finished (only when its deadline left no other way) is said, never hidden
        if (cf) cfRelax.count { it.kind == "prereq" }.takeIf { it > 0 }?.let { n ->
            honest += "برای جا شدن همه‌ی درس‌ها، ${Fa.digits(n)} درس پیش از تمام شدن پیش‌نیازش شروع می‌شود؛ قبل از آن درس، پایه‌اش را کوتاه مرور کن."
        }
        val plan = priorityPlan()
        if (plan.isNotEmpty()) warnings.add(0, "اولویت‌ها چیده شد؛ ${plan.take(3).joinToString("، ") { it.title }} اول با تست بیشتر.")
        if (nahaei) warnings += "ترمیم معدل: همهٔ درس‌های نهایی تا خرداد سه دور مرور می‌شوند."
        val msgs = warnings.map { Tone.clean(Fa.digits(it)) }.filter { Tone.isEncouraging(it, v4.bannedPhrases) }.distinct()
        val bufferOf = HashMap<Long, TimeRange?>()
        // v4: soft-start gate (5–10 minutes) on the first block after teaching
        val gateIds = if (!profile.sarbazActive) emptySet() else out.filter { !it.optional && it.start >= 14 * 60 }.groupBy { it.epochDay }
            .filter { (d, _) -> planner.dayTypeFor(d, input).let { t -> t == DayType.SCHOOL || t == DayType.TRAVEL_TO_SCHOOL || t == DayType.SCHOOL_THEN_HOME } }
            .mapNotNull { (_, bs) -> bs.minByOrNull { it.start }?.id }.toSet()
        val decorated = out.map { b ->
            val buf = if (profile.sarbazActive && b.epochDay - start < 400) bufferOf.getOrPut(b.epochDay) { planner.routine(b.epochDay, input).buffer } else null
            val b2 = if (buf != null && b.start >= buf.start && b.start < buf.end && b.note == null && !b.optional) b.copy(note = "وقت جبرانِ هفته") else b
            Presenter.decorate(b2, data) { profile.levelOf(it) }.let { d -> if (d.id in gateIds) Steps.withGate(d, data.v5.postTeachingGate) else d }
        }
        return PlanResult(
            blocks = decorated, catalog = catalog,
            unscheduled = leftover.map { ItemInfo(it.id, it.kind, it.subjectId, it.pass, it.remainingMinutes, it.title, it.pages.size, it.tests) },
            warnings = honest + homeMessages(msgs, stats), stats = stats, konkurDay = kd, activeSubjects = active.map { it.id },
            subjectStatus = status, tips = tips().map { Tone.clean(it) }, priorities = ctxs.associate { it.id to it.priority },
            priorityPlan = plan, messages = honest + homeMessages(msgs, stats), allocations = allocations.toList(),
            breakdown = breakdown?.copy(pass1Deadline = p1Deadline.takeIf { it != Long.MAX_VALUE })
        )
    }

    /** v5 (audit 19): at most two home messages, no repeated root, no numeric claims the stats do not support */
    private fun homeMessages(msgs: List<String>, stats: PlanStats): List<String> {
        val low = stats.coverage < 0.6
        val seen = HashSet<String>()
        val out = msgs.filter { m -> !(low && (m.any { it in '۰'..'۹' } || m.contains("سه دور") || m.contains("دو دور"))) }
            .filter { m -> seen.add(m.take(12)) }
        // v9: the exact feasibility lines ([honest]) replace the old vague line; nothing about time is hidden
        val base = emptyList<String>()
        return (base + out).distinct().take(2)
    }

    private fun subjectStatus(leftover: List<WorkUnit>): List<SubjectStatus> {
        val ps = input.planStartDay ?: start
        return ctxs.map { c ->
            val units = c.tracks.filter { !it.id.endsWith("#skim") }.flatMap { it.units }
            val total = units.sumOf { it.totalMinutes }
            val done = units.sumOf { it.doneAtStart * it.unitCost }
            val main = c.tracks.first()
            // capacity of the past is estimated from the weekly template (overrides of past days are not known)
            val pastCap = if (ps < start) (ps until start).sumOf { planner.dayInfo(it, input.copy(startDay = ps, startMinute = 0, usedToday = 0)).budget }.toDouble() else 0.0
            val futureCap = cap(start, main.windowEnd)
            val frac = if (pastCap + futureCap <= 0) 0.0 else pastCap / (pastCap + futureCap)
            val expected = total * frac.pow(gamma(c))
            val behind = max(0.0, expected - done)
            val left = leftover.filter { it.subjectId == c.id }.sumOf { it.remainingMinutes }
            val finish = if (left > 1) null else units.mapNotNull { lastUnitDay[it.subjectId + "#" + it.id] }.maxOrNull()
            val cur = main.units.firstOrNull { it.doneAtStart < it.totalAmt - 1e-6 }?.pass ?: passes
            SubjectStatus(c.id, c.subject.title, c.level, c.priority, total.roundToInt(), done.roundToInt(), expected.roundToInt(),
                behind.roundToInt(), if (total <= 0) 1.0 else done / total, max(1, cur), passes, finish, left.roundToInt())
        }.sortedByDescending { it.priority }
    }

    private fun tips(): List<String> {
        val ph = planner.phaseOf(start, settings).id
        val t = mutableListOf<String>()
        when (ph) {
            "paye" -> t += "دور اول: اول فیلم، بعد کتاب درسی صفحه‌به‌صفحه، بعد تست تألیفی و تحلیل. مرورهای چندروز بعد را جا نینداز."
            "nowruz" -> t += "نوروز طلایی: روزهای تعطیل را برای جبران عقب‌ماندگی و مرور استفاده کن؛ استراحت کوتاه داشته باش."
            "jambandi", "final_exams" -> t += "جمع‌بندی: سهم تست کنکور بیشتر می‌شود؛ هر آزمون را همان روز تحلیل کن."
            "last30" -> t += "۳۰ روز آخر: کنکورهای ۵ سال اخیر را ساعت ${Fa.clock(profile.examStartMinute)} و با زمان واقعی بزن."
            "last14" -> t += "۱۴ روز آخر: تورق سریع کتاب‌ها و دفتر خطا؛ منبع جدید شروع نکن. بیداری ۶ تا ۶:۳۰ هم‌ساعت کنکور."
            "last7" -> t += "هفتهٔ آخر: آخرین آزمون کامل حداکثر ۷ روز قبل؛ فقط تورق و دفتر خطا."
            "last2" -> t += "دو روز آخر: مطلب جدید نخوان؛ سبک مرور کن و زود بخواب."
        }
        if (avgLevel().isWeak) t += "پایه‌ها را با پیش‌نیازها محکم می‌کنیم؛ روز کم‌وقت هم یک جلسهٔ کوتاه کافی است."
        return t.map { Fa.digits(it) }
    }

    /** wanted share of test + analysis time in the day's study (strategy phases; user rule 50–70% during the year, 80–90% after نوروز) */
    internal fun testShareTarget(day: Long): Double {
        if (settings.testShare > 0) return settings.testShare.coerceIn(0.2, 0.95)
        val sp = strategy.phases.filter { day in it.fromDay..it.toDay }.minByOrNull { it.toDay - it.fromDay }
        val v = sp?.let { strategy.testShareByPhase[it.id] }
        return when {
            nahaei && day in (nahaeiStart - 30)..nahaeiEnd -> (v ?: 0.3).coerceIn(0.3, 0.5)
            day < nowruzStart -> (v ?: 0.5).coerceIn(0.5, 0.7)
            day <= nowruzEnd -> (v ?: 0.6).coerceIn(0.6, 0.7)
            else -> (v ?: 0.8).coerceIn(0.8, 0.9)
        }
    }

    private var dayPractice = 0
    private var dayStudy = 0

    /** A practice block (tests then analysis) for a subject that already has studied material. */
    private fun practiceContent(c: SubjectCtx, soft: Int, hard: Int, day: Long): Content? {
        val sid = c.id
        if (planner.isFinalOnly(c.subject, profile.target)) {
            val studied = c.tracks.flatMap { it.units }.any { it.kind == TaskKind.READ_TEXTBOOK && it.doneAmt > 0 }
            if (!studied) return null
            val m = min(soft, hard)
            return Content(sid, "${c.subject.title} — تمرین تشریحی", listOf(Portion("px:$sid:$day:${dayStudy}", TaskKind.TASHRIHI, sid, "${c.subject.title} — تمرین تشریحی",
                "حل سؤالات امتحان نهایی سال‌های قبل از درس‌هایی که خوانده‌ای (روی کاغذ، با زمان) — ${Fa.duration(m)}", m, 1.0, scope = Scope.NAHAEI)), TaskKind.TASHRIHI)
        }
        val finishedReads = c.tracks.flatMap { it.units }.filter { it.kind == TaskKind.READ_TEXTBOOK && it.finished && it.lesson != null }
        if (finishedReads.isEmpty()) return null
        val ratio = anRatio(sid, c.level)
        val solveShare = 1.0 / (1.0 + ratio)
        val solveMin = max(MB, (min(soft, hard) * solveShare).roundToInt()).coerceAtMost(hard)
        // v10 (research §4 قاعدهٔ ۳): from Nowruz on, practice blocks are timed Konkur tests once ≥ 3 lessons of the subject are read
        val timedOk = settings.v10 && day >= nowruzStart && finishedReads.size >= 3
        if (!c.subject.farhangianOnly && (sid in pass1Done || timedOk || finishedReads.size >= 10 && day > nowruzEnd)) {
            // timed past-Konkur slices until the block is at least 40 minutes
            val ps = mutableListOf<Portion>()
            var rem = solveMin
            var guard = 0
            while (rem >= 8 && guard++ < 6) {
                val u = konkurSliceUnit(sid, 9, false, "تمرین تست کنکور") ?: break
                val per = timedPerTest(sid, day)
                val unit = WorkUnit(u.id + ":d$day", u.kind, sid, u.pass, u.title, tests = u.tests, perTest = per, booklet = u.booklet, qFrom = u.qFrom,
                    timed = true, analysisRatio = std.analysisTimed[c.level] ?: 1.0, url = u.url, source = u.source, note = "تمرین زمان‌دار")
                unitsById[unit.id] = unit
                val p = take(unit, rem, hard - ps.sumOf { it.minutes }, day) ?: break
                ps += p; rem -= p.minutes
            }
            if (ps.isNotEmpty() && ps.sumOf { it.minutes } >= min(MB, hard)) return Content(sid, "${c.subject.title} — ${TaskKind.TEST_KONKUR.fa}", ps, TaskKind.TEST_KONKUR, chainNext = true)
            if (ps.isNotEmpty()) {
                // pad with mixed talifi tests to reach 40'
                filler(c, MB - ps.sumOf { it.minutes }, day)?.let { ps += it }
                return Content(sid, "${c.subject.title} — ${TaskKind.TEST_KONKUR.fa}", ps, TaskKind.TEST_KONKUR, chainNext = true)
            }
        }
        val per = learnPerTest(sid, c.level)
        val n = max(5, ceil(solveMin / per).toInt())
        val recent = finishedReads.takeLast(4)
        val lessons = recent.joinToString("، ") { "درس ${Fa.digits(it.lesson!!.n)} ${Texts.bookShort(it.book!!)}" }
        val mixed = if (sid == "math" || sid == "arabic") "مختلط " else ""
        val id = "px:$sid:$day:${dayStudy}"
        val unit = WorkUnit(id, TaskKind.TEST_TALIFI, sid, 9, "${c.subject.title} — تست ${mixed}از درس‌های خوانده‌شده", tests = n, perTest = per,
            source = "کتاب تست خودت، $lessons", analysisRatio = ratio)
        unitsById[id] = unit
        val p = take(unit, ceil(n * per).toInt(), hard, day) ?: return null
        return Content(sid, "${c.subject.title} — تمرین تست", listOf(p.copy(detail = "${Fa.digits(n)} تست ${mixed}تألیفی از $lessons — هر تست حدود ${Texts.minutes(per)} دقیقه. بعد: «تحلیل تست‌ها»")),
            TaskKind.TEST_TALIFI, chainNext = true)
    }

    /* ---------------- one day ---------------- */

    private fun weekIndex(day: Long): Int = Fa.WEEK.indexOf(LocalDate.ofEpochDay(day).dayOfWeek) + 1

    private fun isMonthlyDay(day: Long): Boolean {
        if (!settings.monthlyReview) return false
        val j = JalaliDate.ofEpochDay(day)
        val next = JalaliDate.ofEpochDay(day + 7)
        return next.month != j.month
    }

    /**
     * v10 (fix 7 + research §4/قاعدهٔ ۵): full mocks — every 14 days (from plan week 5) until the end of اسفند, 2 in the Nowruz
     * break, weekly فروردین–اردیبهشت, none from 3 days before the first نهایی exam to the last one, then every 4 days while
     * 31–60 days are left and every 3 days in the last 30; in the last week at most one, early (7–5 days before). Home days
     * only (a mock is one morning sitting) until the summer.
     */
    private fun mockAtV10(day: Long, info: DayInfo): Boolean {
        val left = kd - day
        if (left < 5 || info.budget < 160) return false
        if (examDates.isNotEmpty() && day in (examDates.values.min() - 3)..examDates.values.max()) return false
        val gap = day - lastMock
        val type = dayTypeOf(day)
        if (left <= 7) return gap >= 3 && left >= 5 && mocksLastWeek == 0
        if (left <= 30) return gap >= 3
        if (left <= 60) return gap >= 4
        if (!type.isHome || day - start < 28) return false
        val j = JalaliDate.ofEpochDay(day)
        val inNowruz = planner.schoolBreakDay(day, settings)
        return when {
            inNowruz -> gap >= 6 && mocksNowruz < 2
            j.year == 1405 -> gap >= 14 && weekIndex(day) == profile.weeklyReviewDay
            else -> gap >= 7 && (weekIndex(day) == profile.weeklyReviewDay || gap >= 8)
        }
    }
    private var mocksNowruz = 0
    private var mocksLastWeek = 0

    private fun mockAt(day: Long, info: DayInfo): Boolean {
        if (settings.v10) return mockAtV10(day, info)
        val left = kd - day
        if (left in 7..30) {
            val targets = listOf(28, 24, 21, 17, 14, 10, 7)
            if (targets.none { it == left.toInt() }) return false
            return true
        }
        val ph = info.phase.id
        // after the main passes (safety margin before an early Konkur): one full mock every week
        if (day > mainEnd && left > 30 && weekIndex(day) == profile.weeklyReviewDay) return true
        if (ph == "jambandi" && weekIndex(day) == profile.weeklyReviewDay && day - lastMock >= 14) {
            val konkurSubs = ctxs.filter { !planner.isFinalOnly(it.subject, profile.target) && !it.subject.farhangianOnly }
            val share = konkurSubs.count { it.id in pass1Done }.toDouble() / konkurSubs.size.coerceAtLeast(1)
            return share >= 0.7
        }
        return false
    }

    private fun simulateDay(day: Long) {
        val info = infos.getValue(day)
        dayBlock = Load.blockBounds(data, input, day)
        curDay = day
        rampRow = Load.row(data, input, day)
        touchedToday.clear(); testsToday = 0; newToday.clear()
        val wd = weekIndex(day)
        if (wd == 1) { weekLessons.clear(); farhWeekUsed = 0; weekTouched.clear(); weekMin.clear() }
        // v6: weekly video cap (plan weeks from the start day) and today's place for the book bag
        run {
            val ps = input.planStartDay ?: start
            val ws = ps + ((day - ps).coerceAtLeast(0) / 7) * 7L
            if (day == start || day == ws) { weekVideo = 0; weekVideoOther = 0; weekBudget = (ws until ws + 7).sumOf { d -> infos[d]?.budget ?: 0 } }
            dayVideo = 0; dayComp = 0
            placeToday = Whereabouts.placeOf(planner, input, day)
            awayToday = input.overrides[day]?.booksAway.orEmpty()
        }
        if (settings.weeklyAllocation && (wd == 1 || day == start)) computeAllocation(day)
        if (JalaliDate.ofEpochDay(day).day == 1) monthSubjects.clear()
        // v3: optional dead-time micro tasks (ride wait, mornings): outside the budget, never counted as missed
        if (input.overrides[day]?.cancelled != true) placeDeadTime(day)
        // v9 row 53: in-class time (school day) first — it lies inside the school window, before the afternoon
        if (input.overrides[day]?.cancelled != true) placeInClass(day)
        // v11: no spaced review of a نهایی-only book after its own exam (v10 kept reviewing سلامت in تیر)
        if (settings.engineV11) dues.removeAll { d -> unitsById[d.unitId]?.let { u -> u.book != null && !finalStillAhead(u.book.id, day) &&
            data.subjectById[u.subjectId]?.let { planner.isFinalOnly(it, profile.target) } == true } == true }
        val todayDues = dues.filter { it.dueDay <= day }.sortedBy { it.dueDay }
        if (info.budget <= 0 || info.windows.isEmpty()) {
            // nothing today: everything due moves to the next day
            return
        }
        val cur = DayCursor(day, info)
        val left = (kd - day).toInt()
        dayPractice = 0; dayStudy = 0

        // ---- last two days: no new material ----
        if (left <= 2) {
            val total = min(info.budget, if (left == 1) 60 else 90)
            var remaining = total
            while (remaining >= 40) {
                val len = min(remaining, 45)
                val r = cur.room(40, len)
                if (r < 40) break
                val c = Content(null, "مرور دفتر خطا و خلاصه‌ها", listOf(Portion("last:$day:${cur.used}", TaskKind.SKIM, "all", "مرور سبک بدون مطلب جدید",
                    "فقط دفتر خطا، خلاصه‌ها و هایلایت‌های خودت؛ مطلب و تست جدید نه." + if (left == 1) " امشب زود بخواب و ساعت ۶ بیدار شو." else "", r, 1.0)), TaskKind.SKIM,
                    note = if (left == 1) "روز قبل از کنکور: سبک و آرام" else "بدون مطلب جدید")
                cur.place(c, null); remaining -= r
            }
            blocks += cur.finish(); return
        }

        // ---- reserve ----
        val B = info.budget
        // v7: reviews may take up to ~35 % of the day (more with «خیلی زیاد»); day+1/+2 reviews always get room
        // v7: long-interval reviews share ~25 % of the day (merged when many); day+1/+2 reviews always get room up to ~35 %
        val reviewCap0 = if (B <= 75) 15 else max(30, (B * (if (B < 240) 0.15 else if (settings.reviewLevel == "normal") 0.2 else 0.25)).toInt())
        // v11 (goal 1): while the Konkur pass 1 is open the long reviews (R4, maintenance) share at most 15 % of a long day; R1–R3 keep their room
        val reviewCap1 = if (settings.engineV11 && !konkurPass1Done() && B >= 300) min(reviewCap0, max(30, (B * 0.15).toInt())) else reviewCap0
        // v13.2 capacity-first: reviews, homework, drills, تشریحی and Farhangian practice share the day's slack (σ × budget)
        val slackE = if (cf) (cfSigma * B).toInt() else Int.MAX_VALUE
        val reviewCap = if (cf) min(reviewCap1, max(10, (slackE * 0.6).toInt())) else reviewCap1
        // v3: «تکلیف شب» replaces the same-night review (15–25 minutes, last block before sleep)
        // v6 (audit 16): beginners in plan weeks 1–4 get a 5-minute same-night recall instead of a full review / homework block
        val recall5 = Load.active(input) && intervals.contains(0) && Load.weekNo(data, input, day) <= 4 && level0Weak()
        val homeworkMin = if (cf && slackE < 40) 0 else if (!recall5 && settings.nightlyHomework && B >= 100) (v4.homeworkMinByLevel[avgLevel()] ?: 20).coerceIn(15, if (cf) 15 else 25) else 0
        val reserveNight = if (recall5) 5 else if (homeworkMin > 0) homeworkMin else if (!(cf && slackE < 40) && B >= 120 && settings.sameDayReview && intervals.contains(0)) 15 else 0
        val tashMin = dailyTashrihiMinutes(day, B).let { if (cf) min(it, (slackE * 0.3).toInt()).takeIf { m -> m >= 10 } ?: 0 else it }
        val farhMin = farhangianMinutes(day, info, B).let { if (cf) min(it, (slackE * 0.3).toInt()).takeIf { m -> m >= 10 } ?: 0 else it }
        var drillsWanted = mutableListOf<String>()

        // 0) the evening before a mock / institute exam: mistake notebook (placed at night below)
        val examTomorrow = settings.weeklyMockExam && infos[day + 1]?.let { mockAt(day + 1, it) } == true
        // 1) mock exam at exam hour
        if (!mockToday && settings.weeklyMockExam && mockAt(day, info) && B >= 160) placeMock(cur, day, info)

        // 2) analysis carried over
        if (pendingAnalysis.isNotEmpty()) {
            val list = pendingAnalysis.toList(); pendingAnalysis.clear()
            // v9 engine3 (FlexibilityTest.oneHourDayStillGetsAPlan): a short day keeps one real main block (≥ 40′) and its
            // day-after review — carried analyses take only what is left above that; the rest waits for the next day
            var anLeft = if (B < 100) max(0, cur.left - 55) else Int.MAX_VALUE
            for (a in list) {
                val r = cur.room(10, minOf(60, a.minutes, anLeft))
                if (r >= 10) anLeft -= r
                if (r < 10) { pendingAnalysis += a; continue }
                analysisContent(listOf(a), r)?.let { cur.place(it, a.testUnit.subjectId) }
                val placedF = r.toDouble() / a.minutes
                if (placedF < 0.999) pendingAnalysis += PendingAnalysis(a.testUnit, a.fraction * (1 - placedF), a.tests, a.minutes - r, a.resized)
            }
        }

        // 3) spaced reviews due today (interval ≥ 1): one or two 15–30' blocks; an overdue review is superseded by a newer one of the same lesson
        run {
            val latest = todayDues.groupBy { it.unitId }.mapValues { e -> e.value.maxBy { it.interval } }
            val minRv = if (cf && cfShortIds.isNotEmpty()) CapacityFirst.MIN_REVIEW_BLOCK else 15
            val superseded = todayDues.filter { latest[it.unitId] !== it }
            dues.removeAll(superseded.toSet())
            // v7: the day-after review comes first (after the same-night recall) and always gets its room
            var queue = todayDues.filter { latest[it.unitId] === it }
                .sortedWith(compareBy<Due> { if (it.interval == 1) 0 else if (it.itemId in cfShortIds) 1 else 2 }.thenBy { it.dueDay }.thenByDescending { d -> ctxs.firstOrNull { it.id == d.subjectId }?.heaviness ?: 0.0 })
            val dayAfterMin = queue.filter { ReviewLevels.isShort(it.interval) }.sumOf { it.minutes }.let { if (it > 0) max(15, it) else 0 }
                .coerceAtMost(max(15, (B * 0.35).toInt())).let { if (cf) min(it, max(10, (slackE * 0.6).toInt())) else it }
            var capLeft = max(min(reviewCap, max(0, cur.left - 40).coerceAtLeast(if (B < 55) cur.left else 15)), min(dayAfterMin, cur.left))
            // a short day keeps one real main block (≥ 40′): reviews get the rest only
            if (B < 100) capLeft = min(capLeft, max(15, B - 45))
            // v15.2: the compact short reviews due today always get their room (≤ 25 % of the day), whatever the passes' slack
            if (cf && cfShortIds.isNotEmpty()) {
                val shortNeed = queue.filter { it.itemId in cfShortIds }.sumOf { it.minutes }
                if (shortNeed > 0) capLeft = max(capLeft, min(max(minRv, shortNeed), max(minRv, (B * CapacityFirst.SHORT_REVIEW_SHARE).toInt()))).coerceAtMost(cur.left)
            }
            // v7 «merge oldest intervals»: when the long-interval reviews of today do not fit, each becomes a quicker
            // pass (≥ 5′) on its own due day instead of being pushed to later days; offsets 1–2 keep their full time
            val origOf = java.util.IdentityHashMap<Due, Due>()
            run {
                val shortSum = queue.filter { shortReview(it) }.sumOf { it.minutes }
                val longs = queue.filter { !shortReview(it) }
                val longSum = longs.sumOf { it.minutes }
                val longBudget = capLeft - shortSum - 5
                if (longs.isNotEmpty() && longSum > longBudget && longBudget >= 5 * min(longs.size, 3)) {
                    val k = longBudget.toDouble() / longSum
                    queue = queue.map { d -> if (shortReview(d)) d else
                        Due(d.itemId, d.unitId, d.subjectId, d.title, d.interval, d.dueDay, max(5, (d.minutes * k).roundToInt()), d.pass).also { origOf[it] = d } }
                }
            }
            while (queue.isNotEmpty() && capLeft >= minRv) {
                val r = cur.room(minRv, min(30, capLeft))
                if (r < minRv) break
                val (c, used) = reviewContent(queue, r, day) ?: break
                cur.place(c, c.subjectId)
                val usedOrig = used.map { origOf[it] ?: it }
                dues.removeAll(usedOrig.toSet())
                usedOrig.forEach { reviewPlaced(it, day) }
                capLeft -= c.minutes
                queue = queue - used.toSet()
            }
        }

        // 3b) v9 checklist 9: first-pass lesson tests are scheduled like reviews — a reserved slot on reading day +1..+3
        if (!mockToday) placeDueLessonTests(cur, day, B, reserveNight + tashMin)

        // 4) weekly / monthly review + mini test
        val weekly = settings.weeklyReview && wd == profile.weeklyReviewDay && B >= 90 && left > 7 && (!cf || cfSigma >= 0.12)
        if (weekly && !mockToday) placeWeekly(cur, day, isMonthlyDay(day))

        // 4b) v10 (fix 5): ترمیم معدل phase — the Konkur floor max(30′, 25 % of the day) comes first (due Konkur reviews / lesson
        // tests already placed today count toward it); a Konkur block when one fits, else a short timed Konkur test set
        if (nahaeiPhase != null && day in nahaeiPhase && !mockToday) {
            val res = reserveNight + tashMin
            val floor = min(B, max(settings.konkurFloorMin.toDouble(), settings.konkurFloorShare * B).roundToInt())
            val need = floor - cur.out.flatMap { it.portions }.filter { konkurWork(it) }.sumOf { it.minutes }
            if (need > 0) {
                val want = max(need, MB).coerceAtMost(max(0, cur.left - res))
                trackMode = 1
                if (want >= MB && need >= 25) mainBlocks(cur, day, info, cur.left - want, emptyList())
                trackMode = 0
                val still = floor - cur.out.flatMap { it.portions }.filter { konkurWork(it) }.sumOf { it.minutes }
                if (still > 0) konkurFloorSet(cur, day, min(still.coerceAtLeast(15), max(0, cur.left - res)))
            }
        }

        // 5) نهایی eve
        examDates.filterValues { it == day + 1 }.keys.forEach { bid ->
            val b = data.bookById[bid] ?: return@forEach
            for (k in 0 until 2) {
                val r = cur.room(40, 60); if (r < 40) break
                cur.place(Content(b.subjectId, "شب امتحان نهایی «${Texts.bookShort(b)}»", listOf(Portion("eve:$bid:$k", TaskKind.FINAL_PREP, b.subjectId,
                    "شب امتحان «${Texts.bookShort(b)}»", "مرور خلاصه‌ها، نکته‌های تشریحی و سؤالات امتحانی سال‌های قبل؛ زود بخواب", r, 1.0, scope = Scope.NAHAEI, bookId = bid)), TaskKind.FINAL_PREP), b.subjectId)
            }
        }

        // 5b) v5.1: spaced reviews of each نهایی book 14 and 3 days before its exam
        //     (a day without room hands the review to the next day: −13 / −2)
        for (off in FINAL_REVIEW_OFFSETS) examDates.filter { (bid, d) -> "rv$off:$bid" !in finalReviewsDone && (d == day + off || d == day + off - 1) }.keys.forEach { bid ->
            val b = data.bookById[bid] ?: return@forEach
            val r = cur.room(25, if (off >= 14) 45 else 60); if (r < 25) return@forEach
            finalReviewsDone += "rv$off:$bid"
            val t = "مرور نهایی ${Texts.bookShort(b)}"
            cur.place(Content(b.subjectId, t, listOf(Portion("rv$off:$bid", TaskKind.FINAL_PREP, b.subjectId, t,
                "${Fa.digits(off)} روز تا امتحان؛ خلاصه‌ها و سؤالات نهایی درس‌های خوانده‌شده را مرور کن", r, 1.0, scope = Scope.NAHAEI, bookId = bid)), TaskKind.FINAL_PREP), b.subjectId)
        }

        // 6) drills (decided now, placed at night)
        if (settings.dailyDrills && B >= 150 && (!cf || slackE >= 45)) {
            if (ctxs.any { it.id == "literature" } && arozZero() && left > 30 && (!Load.active(input) || unlocked("rd:fonoon10:8:1"))) {
                val sinceStart = day - (input.planStartDay ?: start)
                if (sinceStart < 75 || wd in setOf(1, 3, 5)) drillsWanted += "aroz"
            }
            if (ctxs.any { it.id == "arabic" } && level("arabic").isWeak && (!Load.active(input) || anyRead("arabic"))) drillsWanted += "arabic"
            if (ctxs.any { it.id == "english" } && level("english").isWeak && day < nahaeiEnd && (!Load.active(input) || unlocked("pre:english:1:p") || anyRead("english"))) drillsWanted += "english"
        }
        val drillReserve = drillsWanted.size.coerceAtMost(2) * 15

        // 7) main blocks
        val reserve7 = reserveNight + drillReserve + tashMin + farhMin
        if (nahaeiPhase != null && day in nahaeiPhase) {
            // v10 (fix 5): ترمیم معدل phase — the Konkur floor was placed before the exam-eve blocks (step 4b); now the ترمیم books by
            // the next exam, then anything left
            trackMode = 2
            mainBlocks(cur, day, info, reserve7, drillsWanted)
            trackMode = 0
        }
        if (cf) cfMainBlocks(cur, day, reserve7)
        if (cf && CF_TRACE != null) unitsById[CF_TRACE]?.let { u -> val t = ctxs.flatMap { it.tracks }.first { u in it.units }
            println("CFTRACE ${JalaliDate.ofEpochDay(day).toIso()} ${u.id} done=${"%.2f".format(u.doneAmt)}/${u.totalAmt} dl=${JalaliDate.ofEpochDay(cfDeadline(u)).toIso()} ls=${cfLs[u.id]?.let { JalaliDate.ofEpochDay(it).toIso() }} avail=${available(t, day)} allow=${t.allow(u)} gate=${gate(u)} next=${t.next()?.id} left=${cur.left} reserve=$reserve7 " +
                ctxs.first { it.id == u.subjectId }.let { c -> val bt = cfBestTrack(c, day); val h = bt?.next(); "best=${bt?.id} head=${h?.id} hdl=${h?.let { JalaliDate.ofEpochDay(cfDeadline(it)).toIso() }} last=${c.lastMainDay == day} blocks=${cur.out.count { it.subjectId == c.id }}" }) }
        mainBlocks(cur, day, info, reserve7, drillsWanted)

        // 7b) v3: daily تشریحی for the نهایی subjects (ترمیم معدل), evening slot
        if (tashMin > 0) placeDailyTashrihi(cur, day, tashMin, reserveNight + drillReserve + farhMin)
        // 7c) v3: weekly Farhangian practice (هوش و تعلیم و تربیت) on home days, research ramp
        if (farhMin > 0) placeFarhangian(cur, day, farhMin, reserveNight + drillReserve)

        // 8) drills
        var nd = 0
        for (d in drillsWanted) {
            if (nd >= 2) break
            if (d == "arabic" && touchedToday.values.any { it.subjectId == "arabic" }) continue
            if (d == "english" && touchedToday.values.any { it.subjectId == "english" }) continue
            val r = min(cur.room(15, std.arozNightlyMinutes.coerceAtLeast(15)), cur.left - reserveNight); if (r < 15) break
            val (sid, title, detail) = when (d) {
                "aroz" -> Triple("literature", "تمرین روزانهٔ عروض و قافیه", "۱۰ بیت را بلند بخوان، هجابندی و تقطیع کن و وزن را بنویس (از تمرین‌های علوم و فنون)")
                "arabic" -> Triple("arabic", "لغت و ترجمهٔ عربی", "۲۰ لغت درس‌های خوانده‌شده + ترجمهٔ ۵ جملهٔ کتاب (حتی روزهایی که عربی نداری)")
                else -> Triple("english", "لغت انگلیسی", "۲۰ لغت کتاب با تلفظ + ۵ جمله با گرامر درسی که خوانده‌ای")
            }
            cur.place(Content(sid, title, listOf(Portion("dr:$d:$day", TaskKind.DRILL, sid, title, Fa.digits(detail), r, 1.0)), TaskKind.DRILL), sid)
            nd++
        }

        // 8b) mistake notebook the evening before an exam (top-rank practice: مرور دفتر خطا قبل از آزمون)
        if (examTomorrow) {
            val r = cur.room(15, 20)
            if (r >= 15) cur.place(Content(null, "دفتر خطا برای آزمون فردا", listOf(Portion("en:$day", TaskKind.ERROR_NOTEBOOK, "all", "مرور دفتر خطا",
                "دفتر خطا و نکته‌های تست‌های غلط اخیر را مرور کن؛ تست‌های نزدهٔ هفتهٔ قبل را دوباره حل کن", r, 1.0)), TaskKind.ERROR_NOTEBOOK), null)
        }

        // 9) v3: nightly homework (تکلیف شب) — or, when switched off, the same-night review
        if (recall5) {
            if (touchedToday.isNotEmpty()) {
                val r = cur.room(5, 5)
                if (r >= 5) {
                    val names = touchedToday.values.take(2).joinToString("، ") { it.lesson?.let { l -> "درس ${Fa.digits(l.n)} ${it.book?.let { b -> Texts.bookShort(b) } ?: ""}".trim() } ?: subjTitle(it.subjectId) }
                    val t = "نوشتن تیترهای امروز از حفظ"
                    cur.place(Content(null, t, listOf(Portion("rc:$day", TaskKind.REVIEW, touchedToday.values.first().subjectId, t,
                        "بدون کتاب: ۳ تیتر $names را از حفظ بنویس", r, 1.0, reviewInterval = 0, dueDay = day)), TaskKind.REVIEW), null)
                }
            }
        } else if (homeworkMin > 0 && (touchedToday.isNotEmpty() || recentTouched.isNotEmpty())) placeHomework(cur, day, homeworkMin)
        else if (reserveNight > 0 && touchedToday.isNotEmpty()) {
            val list = touchedToday.values.map { u ->
                Due("rv:${u.id}:0:$day", u.id, u.subjectId, u.title, 0, day, max(5, (u.totalMinutes * 0.06).roundToInt().coerceAtMost(10)), u.pass)
            }
            val r = cur.room(15, min(30, max(15, list.sumOf { it.minutes })))
            if (r >= 15) reviewContent(list, r, day)?.let { (c, _) -> cur.place(c.let { Content(null, "مرور همان شب", it.portions, TaskKind.REVIEW) }, null) }
        }

        mockToday = false
        if (settings.engineV11) for (b in cur.out) for (p in b.portions) countTimed(day, p)
        blocks += cur.finish()
    }
    /** v10: a portion that is Konkur work (a Konkur subject, not ترمیم / نهایی scope, not Farhangian) */
    private fun konkurWork(p: Portion): Boolean {
        if (p.scope == Scope.NAHAEI || p.kind == TaskKind.TASHRIHI || p.kind == TaskKind.FINAL_PREP) return false
        if (p.subjectId == "all") return p.kind == TaskKind.MOCK_EXAM
        val s = data.subjectById[p.subjectId] ?: return false
        return !s.farhangianOnly && !planner.isFinalOnly(s, profile.target)
    }
    /** v10 (fix 5): the Konkur floor when no Konkur block fits: a timed test set from the Konkur lessons read so far */
    private fun konkurFloorSet(cur: DayCursor, day: Long, minutes: Int) {
        if (minutes < 15) return
        val c = ctxs.filter { !planner.isFinalOnly(it.subject, profile.target) && !it.subject.farhangianOnly &&
            it.tracks.flatMap { t -> t.units }.any { u -> u.kind == TaskKind.READ_TEXTBOOK && u.finished } }.minByOrNull { it.lastMainDay } ?: return
        val r = cur.room(15, minutes); if (r < 15) return
        val per = timedPerTest(c.id, day)
        val n = max(5, floor(r / per).toInt())
        val m = min(r, ceil(n * per).toInt())
        cur.place(Content(c.id, "${c.subject.title} — تست زمان‌دار کنکور", listOf(Portion("kf:${c.id}:$day", TaskKind.TEST_KONKUR, c.id,
            "${c.subject.title} — تست زمان‌دار", "${Fa.digits(n)} تست زمان‌دار از درس‌های خوانده‌شده؛ کف کنکور در ماه امتحان‌های نهایی", m, 1.0, tests = n, perTest = per)),
            TaskKind.TEST_KONKUR), c.id)
        c.lastMainDay = day
    }
    private var mockToday = false
    private val lastReviewed = HashMap<String, Long>()

    private fun placeAnalysisFor(cur: DayCursor, c: Content, sid: String, reserve: Int, level: Level) {
        val testPs = c.portions.filter { it.kind.isTest && !it.itemId.startsWith("ck:") }
        if (testPs.isEmpty()) return
        val list = testPs.map { tp ->
            val u = unitsById[tp.itemId]
            if (u != null) makeAnalysis(u, tp.fraction) else {
                val ratio = anRatio(tp.subjectId, level)
                val per = tp.perTest ?: 1.0
                val wu = WorkUnit(tp.itemId, tp.kind, tp.subjectId, 0, tp.title, tests = tp.tests ?: 1, perTest = per, analysisRatio = ratio)
                PendingAnalysis(wu, 1.0, tp.tests ?: 1, ((tp.tests ?: 1) * min(per * ratio, analysisCap(per))).roundToInt().coerceAtLeast(10), false)
            }
        }
        val total = list.sumOf { it.minutes }
        val rr = cur.room(10, min(45, total))
        if (rr >= 10 && cur.left - reserve >= 10) {
            analysisContent(list, rr)?.let { cur.place(it, sid); dayPractice += it.minutes; dayStudy += it.minutes }
            // what did not fit goes to the next free slot
            var left = rr
            for (a in list) {
                val used = min(a.minutes, left); left -= used
                if (used < a.minutes) pendingAnalysis += PendingAnalysis(a.testUnit, a.fraction * (1 - used.toDouble() / a.minutes), a.tests, a.minutes - used, a.resized)
            }
        } else {
            pendingAnalysis += list
            cur.pendingBreak = blockRule(sid).brk // no analysis now: a normal break follows the test block
        }
    }

    private fun similar(a: String, b: String) = setOf(a, b) == setOf("history", "geography") || setOf(a, b) == setOf("sociology", "psychology")

    private fun mainBlocks(cur: DayCursor, day: Long, info: DayInfo, reserve: Int, drills: List<String>) {
        val B = info.budget
        val mainBudget = cur.left - reserve
        if (mainBudget < MB) return
        val lvRule = blockRule(null)
        val (minK, maxK0) = std.subjectsPerDay[avgLevel()] ?: (3 to 4)
        val maxK = max(minK, min(maxK0, profile.subjectsPerDay.coerceIn(3, 4)))
        var k = when {
            // v5 ramp: two short blocks of two different subjects even on a 50–60′ day
            dayBlock != null && B >= 2 * MB + 10 -> max(2, (mainBudget / 70).coerceIn(2, maxK))
            B <= 90 -> 1
            B < 150 -> 2
            // long home/holiday days hold one more subject (research: 6–7 blocks on a full day)
            B >= 420 -> (mainBudget / 70).coerceIn(minK, maxK + 1)
            else -> (mainBudget / 70).coerceIn(minK, maxK)
        }
        val target0 = testShareTarget(day)
        var avail = ctxs.filter { c -> c.tracks.any { available(it, day) } && !rampHeld(c, day) }
        if (trackMode == 2 && avail.isEmpty()) return
        if (trackMode == 1) avail = avail.filter { !planner.isFinalOnly(it.subject, profile.target) && !it.subject.farhangianOnly }
        val practiceOnly = avail.isEmpty()
        if (practiceOnly && trackMode == 2) return
        if (practiceOnly) {
            // every pass is done: keep sharp with timed Konkur tests (Konkur subjects) until the تورق days
            avail = ctxs.filter { !planner.isFinalOnly(it.subject, profile.target) || day <= nahaeiEnd }
                .filter { trackMode != 1 || (!planner.isFinalOnly(it.subject, profile.target) && !it.subject.farhangianOnly) }
            if (avail.isEmpty()) return
        }
        // subjects whose passes are all done are still touched every week (timed practice) until the تورق days
        val finishedKonkur = if (practiceOnly || day >= kd - 14 || trackMode == 2) emptyList() else
            ctxs.filter { it !in avail && !planner.isFinalOnly(it.subject, profile.target) && (day - it.lastMainDay >= 5 || (weekIndex(day) >= 4 && it.id !in weekTouched && day - it.lastMainDay >= 2)) && !rampHeld(it, day) }
        avail = avail + finishedKonkur
        k = min(k, max(1, mainBudget / max(MB + 5, 30))).coerceAtMost(avail.size)
        rampRow?.let { k = min(k, it.maxSubjects) }
        // with many subjects (ترمیم معدل + فرهنگیان) a subject is pulled in after 4 days so each one is studied every week
        val forceAfter = if (avail.size > 11) 4 else 5
        // from Tuesday on, subjects not studied yet this week come first (every subject every week)
        val wdx = weekIndex(day)
        // v11: the Farhangian subjects have their own weekly slot ([placeFarhangian]); they no longer jump the queue of the Konkur
        // pass 1 through the every-subject-every-week pull (v10 opened تیر days with هوش + تعلیم و تربیت)
        val weekMissing = if (wdx >= 4 && !practiceOnly) avail.filter { it.id !in weekTouched && day - it.lastMainDay >= 2 && !(settings.engineV11 && it.subject.farhangianOnly) }.sortedByDescending { it.priority } else emptyList()
        // v7: during the ramp a skill subject (ریاضی، عربی) is pulled in every 3 days, so the first week has ≥ 2 sessions of each
        fun forceGap(c: SubjectCtx) = if (dayBlock != null && isSkill(c.id)) min(3, forceAfter) else forceAfter
        val skillDue = if (dayBlock != null) avail.filter { isSkill(it.id) && it.lastMainDay > Long.MIN_VALUE / 8 && day - it.lastMainDay >= 3 } else emptyList()
        val forced = (skillDue + weekMissing + avail.filter { day - it.lastMainDay >= forceGap(it) && it !in weekMissing }).distinct().sortedWith(compareByDescending<SubjectCtx> { day - it.lastMainDay }.thenByDescending { it.priority })
        // the weekly allocation steers the first passes; after the passes' end the v3 coverage rules decide
        val alloc = weekAlloc?.takeIf { day <= mainEnd }
        val ranked = if (practiceOnly) avail.sortedWith(compareBy<SubjectCtx> { it.lastMainDay }.thenByDescending { it.priority })
            else if (alloc != null && alloc.rows.isNotEmpty()) avail.sortedByDescending { allocScore(it, alloc) * 1000 + subjectScore(it, day).coerceIn(-1e6, 1e6) * 1e-4 }
            else avail.sortedByDescending { subjectScore(it, day) }
        // late in the week, one more subject per day while some subject is still waiting for its weekly session
        if (weekMissing.isNotEmpty() && wdx >= 5 && mainBudget >= 70) k = min(k + min(weekMissing.size, 2), max(k, mainBudget / 35)).coerceAtMost(avail.size)
        // engine5 (PlannerV2Test.everySubjectEveryWeek, سرباز 19–23/34): on the week's last two days every subject still missing
        // gets its block when the day holds one block each (the plan's every-subject-every-week rule)
        if (weekMissing.isNotEmpty() && wdx >= 6) k = max(k, min(weekMissing.size, mainBudget / (MB + 10))).coerceAtMost(avail.size)
        // v5: with a weekly allocation the open minutes decide (untouched subjects get a bonus there)
        val stale = avail.filter { it.lastMainDay > Long.MIN_VALUE / 8 && day - it.lastMainDay >= forceGap(it) }.sortedByDescending { day - it.lastMainDay }
        // v9 engine5 (paced pass 1): the 4–5-day «stale» pull made 15 subjects a round robin (each lesson got ~25′ every 3–4 days,
        // ZE8: a 315′ Arabic lesson took 25 days); paced, the open minutes of the week's allocation decide and the weekly
        // session of every subject (weekMissing, from Tuesday) is still forced
        val pacedDay = PassFirst.active(settings) && day <= mainEnd && alloc != null
        // v10 (fix 5): in the ترمیم phase the ترمیم books go by their exam date (the next exam's book first)
        fun nextExam(c: SubjectCtx): Long = c.tracks.filter { isNahaeiTrack(it) }.flatMap { it.units }.mapNotNull { it.book?.id }.distinct()
            .mapNotNull { examDates[it] }.filter { it >= day }.minOrNull() ?: Long.MAX_VALUE
        val chosen = if (trackMode == 2) avail.filter { !practiceOnly }.sortedWith(compareBy<SubjectCtx> { nextExam(it) }.thenByDescending { it.priority }).take(k)
            else (if (alloc != null && alloc.rows.isNotEmpty() && !practiceOnly) (skillDue + weekMissing + (if (pacedDay) emptyList() else stale) + ranked).distinct()
            else ((if (wdx >= 6) weekMissing else emptyList()) + forced + ranked).distinct()).take(k)
        if (TRACE_DAY != null && JalaliDate.ofEpochDay(day).toIso() == TRACE_DAY) println("V11TRACE ${JalaliDate.ofEpochDay(day).toIso()} mode=$trackMode B=$B main=$mainBudget k=$k avail=${avail.map { it.id }} " +
            "alloc=${alloc?.rows?.joinToString { "${it.subjectId}:${it.minutes}/${weekMin[it.subjectId] ?: 0}" }} chosen=${chosen.map { it.id }} next=${chosen.map { c -> c.id + "=" + (bestTrack(c, day)?.next()?.id) }}")
        val nb = max(chosen.size, mainBudget / lvRule.block)
        val count = chosen.associateWith { 1 }.toMutableMap()
        val dfc = chosen.associateWith { if (practiceOnly) it.priority else subjectScore(it, day) }.toMutableMap()
        repeat(nb - chosen.size) {
            val maxPer = (if (B >= 420) 3 else 2).let { m -> rampRow?.let { min(m, it.maxSameSubject) } ?: m }
            val c = chosen.filter { count.getValue(it) < maxPer }.maxByOrNull { dfc.getValue(it) } ?: return@repeat
            count[c] = count.getValue(c) + 1
            dfc[c] = dfc.getValue(c) - blockRule(c.id).block * 1.2
        }
        // v3 time-of-day placement: heavy/analytic first (after the nap / in the morning), heavy and light alternate,
        // memorization later, review/homework before sleep; two similar subjects not back to back
        val order = timeOfDayOrder(chosen)
        val sessionStarted = HashSet<String>()
        val consolToday = HashSet<String>()
        fun oneBlock(c: SubjectCtx): Boolean {
            val rule = blockRule(c.id)
            val t = bestTrack(c, day)
            val isVideo = t?.next()?.kind == TaskKind.VIDEO
            val soft = if (isVideo) min(dayBlock?.last ?: 90, rule.block + 15) else rule.block
            val r = cur.room(MB, min(90, soft + slack(soft)))
            if (r < MB || cur.left - reserve < MB) return false
            val hard = min(r, cur.left - reserve)
            // keep the share of tests + analysis near the phase target
            // after نوروز the 80–90% test share applies to subjects whose first pass is done; before that the first-pass share (≈50%) holds
            val target = if (c.id in pass1Done || day < nowruzStart) target0 else min(target0, 0.55)
            // later passes are test-centred themselves (talifi + past-Konkur slices); extra practice only when far below the target
            val margin = if (c.tracks.first().next()?.pass ?: 1 >= 2) 0.25 else 0.1
            val skimLeft = day >= kd - 14 && c.tracks.any { it.id.endsWith("#skim") && !it.empty }
            // v3: right after the consolidation step the session continues with the new lessons
            val afterConsol = c.id in sessionStarted && consolToday.contains(c.id)
            // v10: while a Konkur subject's pass 1 is still open, its lesson tests are its practice — no extra practice blocks
            val p1Open = settings.v10 && c.id !in pass1Done && !planner.isFinalOnly(c.subject, profile.target) && c.tracks.first().next()?.pass ?: 9 <= 1
            val wantPractice = !skimLeft && !afterConsol && (practiceOnly || (!p1Open && c.studyMin >= 120 && c.practiceMin < (target - margin) * (c.studyMin + soft) &&
                (dayBlock == null || lessonsRead(c.id) >= 3)))
            val done = c.tracks.none { available(it, day) }
            // v3: a one-block session still opens with a short active review of the previous lessons
            val miniReview = if (settings.consolidation && c.id !in sessionStarted && (count[c] ?: 1) < 2 && !wantPractice && !done && hard >= 50 && soft >= 45)
                consolReviewPortion(c, day, 10) else null
            val rm = miniReview?.minutes ?: 0
            val content0 = (if (wantPractice || done) practiceContent(c, min(soft, r), hard, day) else null)
                ?: (if (!practiceOnly) mainContent(c, min(soft, r) - rm, hard - rm, day) else null) ?: return false
            val content = if (miniReview != null && content0.portions.none { it.kind.isTest && it.itemId.startsWith("px:") }) {
                c.consolQueue.removeAll { it.second < day }
                Content(c.id, content0.title, listOf(miniReview) + content0.portions, content0.kind, content0.note, content0.chainNext)
            } else content0
            sessionStarted += c.id
            cur.place(content, c.id)
            c.lastMainDay = day
            monthSubjects += c.id
            weekMin[c.id] = (weekMin[c.id] ?: 0) + content.minutes
            dayStudy += content.portions.filter { it.kind != TaskKind.VIDEO && it.kind != TaskKind.PREREQ }.sumOf { it.minutes }
            dayPractice += content.portions.filter { it.kind.isPractice }.sumOf { it.minutes }
            c.studyMin += content.portions.filter { it.kind != TaskKind.VIDEO && it.kind != TaskKind.PREREQ }.sumOf { it.minutes }
            c.practiceMin += content.portions.filter { it.kind.isPractice }.sumOf { it.minutes }
            val before = cur.used
            placeAnalysisFor(cur, content, c.id, reserve, c.level)
            c.studyMin += cur.used - before; c.practiceMin += cur.used - before
            return true
        }
        for (c in order) {
            // v3 consolidation session: review + tests + analysis of the previous lessons, then the new lessons
            var n = count.getValue(c)
            if (settings.consolidation && n >= 2 && consolidationBlock(cur, c, day, reserve)) { n--; sessionStarted += c.id; consolToday += c.id }
            repeat(n) { oneBlock(c) }
        }
        // leftover time (e.g. a long holiday): more blocks of the most behind subjects
        var extra = 0
        while (cur.left - reserve >= MB && extra++ < 4) {
            val c = (if (practiceOnly) avail.minByOrNull { it.lastMainDay } else avail.filter { it.tracks.any { t -> available(t, day) } }.maxByOrNull { subjectScore(it, day) }) ?: break
            if (!oneBlock(c)) break
        }
    }

    /* ======================= v13.2 capacity plan (everything in the time budget) ======================= */

    /** the input of [CapacityPlan]: every lesson's pass-1 minutes at the current settings (FitAll floors when fitAll), the day
     *  budgets, the نهایی exam dates (config > PlanSettings.finalExamDates > spread over the نهایی window, not official) */
    internal fun capacityInput(cfg: CapacityConfig): CapacityPlan.Input {
        val cs = buildCatalog(1, 1.0); applyProgress()
        val lessons = ArrayList<CapLesson>()
        val perTrack = cs.map { c -> c to c.tracks.first().units.filter { it.book != null && it.lesson != null }.groupBy { "${it.book!!.id}:${it.lesson!!.n}" } }
        for ((c, groups) in perTrack) {
            val final = planner.isFinalOnly(c.subject, profile.target)
            val nG = groups.size.coerceAtLeast(1)
            groups.entries.forEachIndexed { i, (k, us) ->
                val b = us.first().book!!; val l = us.first().lesson!!
                val read = us.filter { it.kind in FIRST_READ && it.pass <= 1 }.sumOf { it.remainingMinutes }
                val tt = us.firstOrNull { it.id.startsWith("tt:") }
                lessons += CapLesson(k, c.id, b.id, b.grade, l.n, "${Texts.bookShort(b)} — درس ${Fa.digits(l.n)}", read,
                    tt?.perTest ?: learnPerTest(c.id, c.level), tt?.analysisRatio ?: anRatio(c.id, c.level).coerceAtMost(1.0),
                    (l.estKonkurQuestions ?: (l.konkurWeight / 3.0)).coerceAtLeast(0.1), c.level, final,
                    nahaei && b.isFinalExam && (final || planner.isNahaeiBook(b, profile)), c.subject.farhangianOnly,
                    (i * 1_000_000L / nG).toInt(), data.prereqs.of(k).filter { !it.startsWith("pre:") })
            }
        }
        val books = lessons.filter { it.nahaeiBook }.map { it.bookId }.distinct()
        val given = (cfg.nahaeiExamDates.ifEmpty { settings.finalExamDates }).mapNotNull { (k, v) -> JalaliDate.parseOrNull(v)?.let { k to it.toEpochDay() } }.toMap()
        val official = books.all { it in given } && cfg.nahaeiExamDates.isNotEmpty()
        val missing = books.filter { it !in given }.sortedWith(compareByDescending<String> { b -> data.bookById[b]?.grade ?: 0 }.thenBy { it })
        val (ws, we) = nahaeiStart to nahaeiEnd
        val spread = missing.mapIndexed { i, b -> b to (ws + (i + 1) * (we - ws) / (missing.size + 1)) }.toMap()
        val budgets = LongArray(days.size) { (infos[days[it]]?.budget ?: 0).toLong() }
        return CapacityPlan.Input(start, kd, budgets, lessons, given.filterKeys { it in books } + spread, official, profile.weeklyReviewDay, cfg)
    }

    /* ======================= v13.2 capacity-first (FitAll) ======================= */

    /** capacity-first placement: FitAll plans with [CapacityFirst.ON] */
    private val cf: Boolean = CapacityFirst.on(settings)
    private val cfDl = HashMap<String, Long>()
    private val cfLs = HashMap<String, Long>()
    private val cfJobOf = HashMap<String, CapacityFirst.Job>()
    private val cfPrevRead = HashMap<String, WorkUnit>()
    private var cfFinalOnly: Set<String> = emptySet()

    /** v15.2 the value of a lesson for the «what is left out when not everything fits» order (see [CapacityFirst.generalLessonValue]) */
    private fun cfValue(u: WorkUnit): Double {
        val l = u.lesson ?: return 0.0
        val coef = data.subjectById[u.subjectId]?.coefficient ?: 1.0
        val b = u.book
        // merge: a lesson the host app's tests call weak is kept before the others when not everything fits
        if (b != null && "${b.id}:${l.n}" in profile.hostWeakLessons) return CapacityFirst.HOST_WEAK_VALUE_FACTOR *
            (if (coef <= 0.0) CapacityFirst.generalLessonValue(u.subjectId, b.grade, b.isFinalExam, b.lessons.size, l.difficulty)
             else CapacityFirst.lessonValue(coef, l.estKonkurQuestions, l.konkurWeight, l.difficulty))
        return if (coef <= 0.0 && b != null) CapacityFirst.generalLessonValue(u.subjectId, b.grade, b.isFinalExam, b.lessons.size, l.difficulty)
        else CapacityFirst.lessonValue(coef, l.estKonkurQuestions, l.konkurWeight, l.difficulty)
    }
    /** share of every day kept for reviews, mocks, homework, drills (the rest is the passes' capacity) */
    private var cfSigma = 0.0
    /** v14 share keeping: each subject's share of the pass work, the block minutes placed so far per subject and in total */
    private val cfShare = HashMap<String, Double>()
    private val cfPlaced = HashMap<String, Double>()
    private var cfPlacedTotal = 0.0
    /** set for the rest of a day once no unit could start under the preferred gaps: later passes may start at the minimum gap */
    private var cfIdle = false
    private val DBG_IDLE = System.getProperty("konkur.dbgIdle") != null
    /** v15.2: the lowest-value Konkur lessons (and their later passes) left out of the schedule when not everything fits */
    private val cfDeferred = HashSet<String>()
    private val cfDeferredJobs = LinkedHashSet<CapacityFirst.Job>()
    /** v14 gap cap: study days with pass room so far, the last such day each subject got a pass block, blocks forced by the cap */
    private var cfStudyIdx = 0
    private val cfLastIdx = HashMap<String, Int>()
    private var cfGapForced = 0
    /** v14 gap cap switch: [CF_GAP_DEFAULT_ON] or -Dkonkur.cfGapCap; -Dkonkur.cfGapCapOff wins */
    private val cfGapCap: Boolean = System.getProperty("konkur.cfGapCapOff") == null && (System.getProperty("konkur.cfGapCap") != null || CF_GAP_DEFAULT_ON)
    private var cfAlap: CapacityFirst.Alap? = null
    private var cfNeed = 0.0
    private var cfCapacity = 0.0
    private val cfRelax = mutableListOf<CapacityFirst.Relax>()
    private val cfRelaxed = HashSet<String>()
    private var cfSkippedEdges = 0

    private val CF_TRACE: String? = System.getProperty("konkur.cftrace")
    private fun cfDeadline(u: WorkUnit): Long = cfDl[u.id] ?: kd
    private fun cfUrgent(u: WorkUnit): Boolean = cfDeadline(u) - curDay <= CapacityFirst.URGENT_DAYS
    private fun cfSmallGap(u: WorkUnit): Boolean = u.subjectId in cfFinalOnly

    /** jobs (lesson × pass) with their gaps and prerequisite edges, the slack share σ, the latest-finish schedule, the EDF pickers */
    private fun cfSetup() {
        val jobs = LinkedHashMap<String, CapacityFirst.Job>()
        cfJobOf.clear(); cfDl.clear(); cfLs.clear(); cfPrevRead.clear()
        cfFinalOnly = ctxs.filter { planner.isFinalOnly(it.subject, profile.target) }.map { it.id }.toSet()
        fun keyOf(u: WorkUnit): String? = if (u.book != null && u.lesson != null) "${u.book.id}:${u.lesson.n}" else if (u.id.startsWith("pre:")) u.id.substringBeforeLast(':') else null
        val trackList = ctxs.flatMap { it.tracks }.filter { it.id.endsWith("#main") || it.id.endsWith("#nahaei") }
        val pos = HashMap<CapacityFirst.Job, Int>()
        for (t in trackList) {
            val end = min(t.windowEnd, mainEnd).coerceAtLeast(start)
            var prev: CapacityFirst.Job? = null
            val n = t.units.size.coerceAtLeast(1)
            t.units.forEachIndexed { i, u ->
                val k = keyOf(u)
                val pass = max(1, u.pass)
                val own = k == null && (prev == null || u.note == LAST_PASS_TIMED_TAG || u.id.startsWith("fx:"))
                val j = if (k == null && !own) prev!!
                    else { val id = if (k == null) "${t.id}|${u.id}" else "${t.id}|$k|$pass"
                        jobs.getOrPut(id) { CapacityFirst.Job(id, pass, (i.toLong() * 1_000_000 / n).toInt(), end).also { pos[it] = i } } }
                j.units += u; cfJobOf[u.id] = j; prev = j
            }
        }
        fun link(a: CapacityFirst.Job, b: CapacityFirst.Job, pref: Int, mn: Int) {
            // within one track the track order wins (it already respects the prerequisites): no edge against it, no cycle
            if (a.id.substringBefore('|') == b.id.substringBefore('|') && (pos[a] ?: 0) >= (pos[b] ?: 0)) { cfSkippedEdges++; return }
            CapacityFirst.link(a, b, pref, mn)
        }
        for (j in jobs.values) {
            val parts = j.id.split('|')
            if (parts.size != 3) continue
            val tid = parts[0]; val k = parts[1]; val pass = parts[2].toInt()
            val nah = tid.endsWith("#nahaei"); val sid = tid.substringBefore('#')
            val small = nah || sid in cfFinalOnly
            if (pass >= 2) jobs["$tid|$k|${pass - 1}"]?.let { link(it, j, if (small) CapacityFirst.NAHAEI_PREF_GAP else CapacityFirst.prefGap(pass),
                if (small) CapacityFirst.NAHAEI_MIN_GAP else CapacityFirst.minGap(pass)) }
            if (nah && pass == 1) jobs["$sid#main|$k|1"]?.let { CapacityFirst.link(it, j, 0, 0) }
            if (!nah && pass == 1 && !k.startsWith("pre:")) {
                for (r in (data.prereqs.of(k) + orderEdges[k].orEmpty()).distinct()) {
                    val rs = if (r.startsWith("pre:")) r.split(':').getOrNull(1) else data.bookById[r.substringBefore(':')]?.subjectId
                    jobs["$rs#main|$r|1"]?.let { link(it, j, 0, 0) }
                }
            }
        }
        // the pass-1 lessons of one book keep their track order
        for (t in trackList) if (t.id.endsWith("#main")) {
            val p1 = t.units.filter { it.pass <= 1 && it.book != null && it.lesson != null }.mapNotNull { cfJobOf[it.id] }.distinct()
            p1.groupBy { it.units.first().book!!.id }.values.forEach { l -> l.zipWithNext { a, b -> link(a, b, 0, 0) } }
        }
        var list = jobs.values.toList()
        cfNeed = list.sumOf { it.minutes() }
        val raw = DoubleArray(days.size) { i -> val d = days[i]
            if (d > mainEnd || d >= kd - 2) 0.0 else max(0, (infos[d]?.budget ?: 0) - CapacityFirst.DAY_RESERVE) * CapacityFirst.EFFICIENCY }
        cfSigma = CapacityFirst.sigma(cfNeed, raw.sum())
        val cap = DoubleArray(raw.size) { raw[it] * (1 - cfSigma) }
        // v15.2 (the user + advisors, very weak student): when the first reading of every Konkur lesson + its short reviews does not
        // fit, the lessons left out are the LOWEST-value ones ([CapacityFirst.lessonValue]: coefficient × how often the lesson
        // shows up in the Konkur, easier ones first), never simply the last lessons of each book. They are taken out of the
        // latest-finish schedule (deadline = after the Konkur → read only on days with nothing else open)
        cfDeferred.clear(); cfDeferredJobs.clear()
        if (CapacityFirst.valueOrder(settings)) {
            // v15.2 (merge fix): نهایی-only books (فارسی، دین، انگلیسی، سلامت) are ranked too, with their real value ([cfValue])
            val p1 = list.filter { j -> j.pass == 1 && j.id.substringBefore('|').endsWith("#main") }
            val readJobs = p1.filter { j -> j.units.any { it.kind == TaskKind.READ_TEXTBOOK } }
            val needP1 = list.filter { it.pass == 1 }.sumOf { it.minutes() }
            val reviews = if (CapacityFirst.shortReviews(settings)) readJobs.size * CapacityFirst.CHAIN_SHORT.size * CapacityFirst.SHORT_REVIEW_MIN * CapacityFirst.REVIEW_REACH else 0.0
            // v15.2: the amount comes from the plan itself (FitAll: what the plan without this rule could not place)
            val over = settings.cfDeferMinutes.toDouble()
            if (over > 0) {
                // a lesson another subject builds on (cross-track prerequisite) is never left out
                val protectedJobs = readJobs.filter { j -> j.succs.any { (b, _, _) -> b.pass == 1 && b.id.substringBefore('|') != j.id.substringBefore('|') } }.toSet()
                fun later(j: CapacityFirst.Job): List<CapacityFirst.Job> { val parts = j.id.split('|'); return (2..6).mapNotNull { k -> jobs["${parts[0]}|${parts[1]}|$k"] } }
                val ranked = readJobs.filter { it !in protectedJobs }.sortedWith(compareBy<CapacityFirst.Job> { j ->
                    cfValue(j.units.first { it.lesson != null })
                }.thenByDescending { it.minutes() })
                // a lesson another lesson needs first (data prerequisite or the chain of a sequential subject) is left out only
                // after every lesson that needs it: sweeps in value order until enough minutes are freed
                val dependents = HashMap<String, MutableSet<String>>()
                for (j in readJobs) { val k = j.id.split('|')[1]; for (r in (data.prereqs.of(k) + orderEdges[k].orEmpty())) dependents.getOrPut(r) { HashSet() } += k }
                val outKeys = HashSet<String>()
                var freed = 0.0
                var progress = true
                while (freed < over && progress) {
                    progress = false
                    for (j in ranked) {
                        val k = j.id.split('|')[1]
                        if (k in outKeys || dependents[k].orEmpty().any { it !in outKeys }) continue
                        outKeys += k; freed += j.minutes(); cfDeferredJobs += listOf(j) + later(j); progress = true
                        break   // re-scan from the lowest value: a lesson freed by this one may now be next
                    }
                }
            }
            // passes 2..4 up to their targets (95 / 90 / 85 % of the lessons by minutes, not more), highest value first; the rest of a
            // pass is left out the same way (its time goes to the earlier passes / reviews that come first in the order)
            val targets = settings.capacityConfig.passTargets
            fun valueOf(j: CapacityFirst.Job): Double { val u = j.units.firstOrNull { it.lesson != null } ?: return 0.0
                return cfValue(u) }
            for (k in 2..4) {
                val t = targets.getOrNull(k - 1) ?: continue
                if (t >= 0.999) continue
                val pk = list.filter { j -> j.pass == k && j !in cfDeferredJobs && j.id.substringBefore('|').endsWith("#main") && j.id.substringBefore('|').substringBefore('#') !in cfFinalOnly && j.id.split('|').size == 3 }
                val tot = pk.sumOf { it.minutes() }
                if (tot <= 0) continue
                var kept = 0.0
                for (j in pk.sortedByDescending { valueOf(it) }) {
                    if (kept >= t * tot - 1e-6) { val parts = j.id.split('|'); cfDeferredJobs += listOf(j) + (k + 1..6).mapNotNull { jobs["${parts[0]}|${parts[1]}|$it"] } }
                    else kept += j.minutes()
                }
            }
            if (cfDeferredJobs.isNotEmpty()) {
                // unlink the left-out jobs: their predecessors lead straight to their successors (a book's order is kept)
                for (d in cfDeferredJobs) {
                    for ((a, _, _) in d.preds.toList()) for ((b, gp, gm) in d.succs.toList()) if (a !in cfDeferredJobs && b !in cfDeferredJobs) CapacityFirst.link(a, b, gp, gm)
                    for ((a, _, _) in d.preds) a.succs.removeAll { it.first === d }
                    for ((b, _, _) in d.succs) b.preds.removeAll { it.first === d }
                    d.preds.clear(); d.succs.clear()
                }
                for (d in cfDeferredJobs) for (u in d.units) cfDeferred += u.id
                if (System.getProperty("konkur.dbgVO") != null) System.err.println("VO deferred over=${settings.cfDeferMinutes} p1=" + cfDeferredJobs.filter { it.pass == 1 }.joinToString(" ") { it.id.split('|')[1] + "(" + it.minutes().toInt() + ")" } + " later=" + cfDeferredJobs.count { it.pass > 1 })
                list = list.filter { it !in cfDeferredJobs }
            }
        }
        cfCapacity = cap.sum()
        var a = CapacityFirst.alap(start, cap, list, true)
        if (a.shortMinutes > 1.0) a = CapacityFirst.alap(start, cap, list, false)
        cfAlap = a
        if (System.getProperty("konkur.cfdebug") != null) {
            val by = list.groupBy { j -> val t = j.id.substringBefore('|'); (if (t.endsWith("#nahaei")) "nahaei" else if (t.substringBefore('#') in cfFinalOnly) "finalOnly" else "konkur") + "/p" + j.pass }
                .mapValues { e -> e.value.sumOf { it.minutes() }.roundToInt() }.toSortedMap()
            println("CFDEBUG need=${cfNeed.roundToInt()} raw=${raw.sum().roundToInt()} sigma=${"%.3f".format(cfSigma)} cap=${cfCapacity.roundToInt()} short=${a.shortMinutes.roundToInt()} pref=${a.preferredGaps} jobs=${list.size} skippedEdges=$cfSkippedEdges by=$by")
        }
        for (j in list) for (u in j.units) { cfDl[u.id] = j.deadline; cfLs[u.id] = j.latestStart }
        for (j in cfDeferredJobs) for (u in j.units) { cfDl[u.id] = kd + 365L + j.pass; cfLs[u.id] = kd }
        // v14 (the user: «ریاضی جا می‌ماند»): every subject keeps its share of the pass work over the days — its share of all jobs'
        // minutes; [cfMainBlocks] gives the next block to the subject furthest behind that share unless a job is urgent
        cfShare.clear(); cfPlaced.clear(); cfPlacedTotal = 0.0
        val bySub = list.groupBy { it.id.substringBefore('|').substringBefore('#') }.mapValues { e -> e.value.sumOf { it.minutes() } }
        // merge: the host app's weak lessons raise their subject's share (moved from the others; the total stays 1)
        val weakBySub = profile.hostWeakLessons.mapNotNull { k -> data.books.firstOrNull { it.id == k.substringBefore(':') }?.subjectId }
            .groupingBy { it }.eachCount()
        val weighted = bySub.mapValues { (k, v) -> v * CapacityFirst.weakShareFactor(weakBySub[k] ?: 0) }
        val tot = weighted.values.sum().coerceAtLeast(1.0)
        weighted.forEach { (k, v) -> cfShare[k] = v / tot }
        for (t in trackList) if (t.id.endsWith("#main")) {
            var lastRd: WorkUnit? = null
            for (u in t.units) { if (u.kind == TaskKind.READ_TEXTBOOK) lastRd = u else if (u.pass >= 2 && u.book == null && lastRd != null && lastRd.pass == u.pass) cfPrevRead[u.id] = lastRd }
        }
        for (t in trackList) {
            t.picker = { cfPick(t) }
            if (t.id.endsWith("#main")) { t.cut = { false }; t.allow = { u -> cfAllow(u) } }
        }
    }

    /** EDF: of every job of the track, its first open unit; the one with the earliest latest-finish day that may start now */
    private fun cfPick(t: Track): WorkUnit? {
        var best: WorkUnit? = null; var bd = Long.MAX_VALUE; var bp = Int.MAX_VALUE
        val seen = HashSet<CapacityFirst.Job>()
        for (i in t.cursor until t.units.size) {
            val u = t.units[i]
            if (u.finished) continue
            val j = cfJobOf[u.id]
            if (j != null && !seen.add(j)) continue
            val d = cfDeadline(u)
            if (d > bd || (d == bd && u.pass >= bp)) continue
            if (!t.allow(u)) continue
            best = u; bd = d; bp = u.pass
        }
        return best
    }

    private fun cfBestTrack(c: SubjectCtx, day: Long): Track? {
        var best: Track? = null; var bd = Long.MAX_VALUE
        for (t in c.tracks) {
            if (!available(t, day)) continue
            val u = t.next() ?: continue
            val d = cfDeadline(u)
            if (best == null || d < bd) { best = t; bd = d }
        }
        return best
    }

    /** v14: the subject is more than 1.5 blocks (90′) behind its share of the pass work → it may start an extra new lesson */
    private fun cfBehind(sid: String): Boolean = (cfShare[sid] ?: 0.0) * (cfPlacedTotal + 60.0) - (cfPlaced[sid] ?: 0.0) > 90.0

    /** the soft rules (prerequisite, lesson-test day, new-lesson cap, preferred pass gap) hold while the job has slack */
    private fun cfAllow(u: WorkUnit): Boolean {
        if (!gate(u)) return false
        // a left-out (lowest-value) lesson only on a day when nothing else of the passes can be placed
        if (u.id in cfDeferred && !cfIdle) return false
        val urgent = cfUrgent(u)
        if (!urgent && (!prereqDone(u) || memoryDelayed(u))) return false
        if (!cfNewLessonOk(u, urgent)) return false
        return cfReleased(u, urgent || cfIdle)
    }

    /** adaptive new-lesson cap: the normal cap, plus up to [CapacityFirst.CAP_EXTRA] lessons whose latest start has come */
    private fun cfNewLessonOk(u: WorkUnit, urgent: Boolean): Boolean {
        if (u.pass > 1 || u.kind !in FIRST_READ || u.lesson == null || u.book == null) return true
        if ("${u.book.id}:${u.lesson.n}" in startedKeys || u.doneAmt > 0) return true
        val base = newLessonCapFor(u.subjectId, curDay).coerceAtLeast(1)
        val n = newToday[u.subjectId] ?: 0
        if (n < base) return true
        return n < base + CapacityFirst.CAP_EXTRA && (urgent || (cfLs[u.id] ?: kd) <= curDay + 1 || cfBehind(u.subjectId))
    }

    /** pass k of a lesson after its pass k−1 reading, [CapacityFirst.prefGap] days later (the minimum gap when urgent) */
    private fun cfReleased(u: WorkUnit, loose: Boolean): Boolean {
        if (u.pass < 2) return true
        val b = u.book; val l = u.lesson
        if (b == null || l == null) return cfPrevRead[u.id]?.finished ?: true
        val key = "${b.id}:${l.n}"
        val prev = unitsById["rd:$key:${u.pass - 1}"] ?: return true
        if (!prev.finished) return false
        val gap = if (cfSmallGap(u)) (if (loose) CapacityFirst.NAHAEI_MIN_GAP else CapacityFirst.NAHAEI_PREF_GAP)
            else if (loose) CapacityFirst.minGap(u.pass) else CapacityFirst.prefGap(u.pass)
        if (curDay - (lastUnitDay[prev.subjectId + "#" + prev.id] ?: (Long.MIN_VALUE / 4)) < gap) return false
        if (u.kind != TaskKind.READ_TEXTBOOK) unitsById["rd:$key:${u.pass}"]?.let { if (!it.finished) return false }
        return true
    }

    /** a unit taken for the first time against a soft rule: logged (prereq | testgap | gap | cap) */
    private fun cfLogRelax(u: WorkUnit) {
        if (!cfRelaxed.add(u.id)) return
        val kinds = ArrayList<String>(2)
        if (u.pass <= 1 && u.kind in FIRST_READ && !prereqDone(u)) kinds += "prereq"
        if (memoryDelayed(u)) kinds += "testgap"
        if (u.pass >= 2 && u.book != null && u.lesson != null) unitsById["rd:${u.book.id}:${u.lesson.n}:${u.pass - 1}"]?.let { p ->
            val pe = lastUnitDay[p.subjectId + "#" + p.id]
            val pref = if (cfSmallGap(u)) CapacityFirst.NAHAEI_PREF_GAP else CapacityFirst.prefGap(u.pass)
            if (pe != null && curDay - pe < pref) kinds += "gap"
        }
        if (u.pass <= 1 && u.kind in FIRST_READ && u.lesson != null && u.book != null && "${u.book.id}:${u.lesson.n}" !in startedKeys &&
            (newToday[u.subjectId] ?: 0) >= newLessonCapFor(u.subjectId, curDay).coerceAtLeast(1)) kinds += "cap"
        kinds.forEach { cfRelax += CapacityFirst.Relax(curDay, u.id, it) }
    }

    /** the passes first: blocks of the subject whose next unit has the earliest deadline, until the day's pass room is used */
    private fun cfMainBlocks(cur: DayCursor, day: Long, reserve: Int) {
        if (day >= kd - 2) return
        val per = HashMap<String, Int>(); val skip = HashSet<String>()
        val maxPer = if ((infos[day]?.budget ?: 0) >= 420) 4 else 3
        // v14 gap cap (the user: math crowded out at 4h05–5h), applied BEFORE the earliest-deadline rule: a subject with ≥ [CF_GAP_SHARE]
        // of the pass work gets at least one pass block every [CF_GAP_DAYS] study days; the longest-waiting goes first
        if (cur.left - reserve >= min(MB, CapacityFirst.MIN_BLOCK)) {
            cfStudyIdx++
            if (cfGapCap) {
                val due = ctxs.filter { (cfShare[it.id] ?: 0.0) >= CF_GAP_SHARE && !rampHeld(it, day) && cfStudyIdx - (cfLastIdx[it.id] ?: 0) >= CF_GAP_DAYS }
                    .sortedWith(compareByDescending<SubjectCtx> { cfStudyIdx - (cfLastIdx[it.id] ?: 0) }.thenByDescending { cfShare[it.id] ?: 0.0 })
                for (c in due) {
                    if (cur.left - reserve < min(MB, CapacityFirst.MIN_BLOCK)) break
                    if (cfBestTrack(c, day)?.next() == null) continue
                    if (cfOneBlock(cur, c, day, reserve)) { per[c.id] = (per[c.id] ?: 0) + 1; cfGapForced++ }
                }
            }
        }
        var guard = 0
        while (cur.left - reserve >= min(MB, CapacityFirst.MIN_BLOCK) && guard++ < 60) {
            // v14: an urgent job (latest finish ≤ URGENT_DAYS away) goes first, earliest deadline; otherwise the subject furthest
            // behind its share of the pass work ([cfShare]) — EDF alone starved a subject whose deadlines were all late (math)
            var pick: SubjectCtx? = null; var pd = Long.MAX_VALUE; var urgentPick = false; var bestDef = -Double.MAX_VALUE
            for (c in ctxs) {
                if (c.id in skip || rampHeld(c, day)) continue
                val t = cfBestTrack(c, day) ?: continue
                val u = t.next() ?: continue
                val d = cfDeadline(u)
                if ((per[c.id] ?: 0) >= maxPer && d - day > CapacityFirst.URGENT_DAYS) continue
                val urgent = d - day <= CapacityFirst.URGENT_DAYS
                val def = (cfShare[c.id] ?: 0.0) * (cfPlacedTotal + 60.0) - (cfPlaced[c.id] ?: 0.0)
                val better = when {
                    pick == null -> true
                    urgent != urgentPick -> urgent
                    urgent -> d < pd || (d == pd && c.lastMainDay < pick.lastMainDay)
                    else -> def > bestDef + 1e-6 || (kotlin.math.abs(def - bestDef) <= 1e-6 && d < pd)
                }
                if (better) { pick = c; pd = d; urgentPick = urgent; bestDef = def }
            }
            if (pick == null) { if (!cfIdle) { cfIdle = true; continue }
                if (DBG_IDLE && cur.left - reserve >= 40) {
                    val sb = StringBuilder("IDLE ${JalaliDate.ofEpochDay(day).toIso()} left=${cur.left - reserve}")
                    for (c in ctxs) for (t in c.tracks) if (t.id.endsWith("#main")) {
                        val u = t.units.firstOrNull { it.pass <= 1 && !it.finished && it.kind in FIRST_READ } ?: continue
                        sb.append(" | ${u.id} av=${available(t, day)} g=${gate(u)} def=${u.id in cfDeferred} urg=${cfUrgent(u)} pre=${prereqDone(u)} mem=${memoryDelayed(u)} new=${cfNewLessonOk(u, cfUrgent(u))} rel=${cfReleased(u, true)} ramp=${rampHeld(c, day)}")
                    }
                    System.err.println(sb)
                }
                break }
            val okB = cfOneBlock(cur, pick, day, reserve)
            if (CF_TRACE != null && System.getProperty("konkur.cftraceAll") != null) println("CFPICK ${JalaliDate.ofEpochDay(day).toIso()} ${pick.id} dl=${JalaliDate.ofEpochDay(pd).toIso()} ok=$okB left=${cur.left} head=${cfBestTrack(pick, day)?.next()?.id}")
            if (okB) per[pick.id] = (per[pick.id] ?: 0) + 1 else skip += pick.id
        }
        cfIdle = false
    }

    private fun cfOneBlock(cur: DayCursor, c: SubjectCtx, day: Long, reserve: Int): Boolean {
        val rule = blockRule(c.id)
        val isVideo = cfBestTrack(c, day)?.next()?.kind == TaskKind.VIDEO
        val soft = if (isVideo) min(dayBlock?.last ?: 90, rule.block + 15) else rule.block
        // the day's last block may be shorter ([CapacityFirst.MIN_BLOCK]) when that is all the room left
        // v15.2: once nothing fits a normal block (cfIdle), the day's leftover windows (≥ [CapacityFirst.IDLE_MIN_BLOCK]′) still take
        // the passes — measured at 4h05: 161 of 208 days ended with 40–75′ unused in windows shorter than a normal block
        val minLen = if (cfIdle) min(MB, CapacityFirst.IDLE_MIN_BLOCK) else if (cur.left - reserve >= MB) MB else min(MB, CapacityFirst.MIN_BLOCK)
        val r = cur.room(minLen, min(90, soft + slack(soft)))
        if (DBG_IDLE && cfIdle) System.err.println("IDLEBLOCK ${JalaliDate.ofEpochDay(day).toIso()} ${c.id} left=${cur.left - reserve} r=$r")
        if (r < minLen || cur.left - reserve < minLen) return false
        val hard = min(r, cur.left - reserve)
        val content = mainContent(c, min(soft, r), hard, day) ?: return false
        cur.place(content, c.id)
        c.lastMainDay = day; monthSubjects += c.id
        weekMin[c.id] = (weekMin[c.id] ?: 0) + content.minutes
        cfPlaced[c.id] = (cfPlaced[c.id] ?: 0.0) + content.minutes; cfPlacedTotal += content.minutes
        cfLastIdx[c.id] = cfStudyIdx
        val study = content.portions.filter { it.kind != TaskKind.VIDEO && it.kind != TaskKind.PREREQ }.sumOf { it.minutes }
        val prac = content.portions.filter { it.kind.isPractice }.sumOf { it.minutes }
        dayStudy += study; dayPractice += prac; c.studyMin += study; c.practiceMin += prac
        val before = cur.used
        placeAnalysisFor(cur, content, c.id, reserve, c.level)
        c.studyMin += cur.used - before; c.practiceMin += cur.used - before
        return true
    }

    /** capacity-first review chain: +1 / +3 days between two passes (the next pass is the spaced review), +1 / +7 / +21 / +45 after the last */
    private fun registerReviewsCf(u: WorkUnit, doneDay: Long, afterInterval: Int) {
        val b = u.book; val l = u.lesson
        val nextPass = if (b != null && l != null) unitsById["rd:${b.id}:${l.n}:${u.pass + 1}"] else null
        if (nextPass != null && nextPass.doneAmt > 0) return
        // v15.2 (the user: «مرور پوششی همراه با خوندن»): a pass-1 lesson ALWAYS gets its short reviews +1 / +3 / +7 / +21 after the
        // reading (compact, [CapacityFirst.SHORT_REVIEW_MIN]′ each) until its next pass starts; v14–v15.1 gave it +1 / +3 only, and
        // at a tight budget those never found room (0 reviews in the whole plan at 4h05)
        val shortChain = CapacityFirst.shortReviews(settings) && u.pass <= 1
        val chain = if (shortChain) CapacityFirst.CHAIN_SHORT else if (nextPass != null) CapacityFirst.CHAIN_MID else CapacityFirst.CHAIN_LAST
        var prev = afterInterval; var anchor = doneDay
        while (true) {
            val next = chain.firstOrNull { it > prev } ?: return
            val id = "rv:${u.id}:$next"
            val pr = input.progress[id]
            if ((pr?.done ?: 0.0) >= 0.999) { anchor = pr?.completedDay ?: (anchor + (next - prev)); prev = next; continue }
            val due = anchor + (next - prev)
            if (due < kd - 2) {
                val short = shortChain && next in CapacityFirst.CHAIN_SHORT
                dues += Due(id, u.id, u.subjectId, u.title, next, due, if (short) CapacityFirst.SHORT_REVIEW_MIN else 10, u.pass)
                if (short) cfShortIds += id
            }
            return
        }
    }
    /** v15.2: the compact short reviews (+1 / +3 / +7 / +21 of a pass-1 lesson) of the capacity-first plan */
    private val cfShortIds = HashSet<String>()
    private fun shortReview(d: Due): Boolean = ReviewLevels.isShort(d.interval) || d.itemId in cfShortIds

    /* ======================= v3 helpers ======================= */

    private var testsToday = 0
    /** tests placed so far in the simulation (stock for «دفتر خطا» micro tasks) */
    private var testsLogged = 0
    /* v5 weekly allocation */
    private var weekAlloc: WeekAllocation? = null
    private val weekMin = HashMap<String, Int>()
    private val allocations = mutableListOf<WeekAllocation>()

    /** share of this week's allocation still open (1 = untouched, ≤ 0 = done); untouched subjects get +0.5 */
    private fun allocScore(c: SubjectCtx, a: WeekAllocation): Double {
        val done = weekMin[c.id] ?: 0
        // not in this week's allocation (e.g. its first pass ended): an untouched subject still gets its weekly session
        if (a.rows.none { it.subjectId == c.id }) return if (done == 0) 1.0 else -1.0
        val m = a.minutesOf(c.id).coerceAtLeast(1)
        // open minutes in block units (a subject owed two blocks outranks one owed one) + a small bonus for untouched subjects
        // from Tuesday on an untouched subject goes first (every subject every week)
        val late = weekIndex(curDay) >= 4
        val bonus = if (settings.engineV11 && c.subject.farhangianOnly) 0.0 else if (late) 50.0 else 0.3
        return (m - done).toDouble() / max(MB, 20) + (if (done == 0) bonus else 0.0)
    }

    private fun computeAllocation(day: Long) {
        val ws = LoadCurve.weekStartOf(day)
        val budget = (day..(ws + 6)).sumOf { infos[it]?.budget ?: 0 }
        val ins = ctxs.mapNotNull { c ->
            val main = c.tracks.filter { it.id.endsWith("#main") || it.id.endsWith("#nahaei") }
            val vol = main.flatMap { it.units }.filter { !it.finished && it.pass <= 1 }.sumOf { it.remainingMinutes }
                .let { v -> if (v > 1) v else main.sumOf { it.remaining } }
            val ls = main.flatMap { it.units }.filter { it.pass <= 1 && it.kind == TaskKind.READ_TEXTBOOK && it.lesson != null && it.book != null }
            val pages = ls.sumOf { it.pages.size }
            val diff = ls.map { it.lesson!!.difficulty.toDouble() }.average().takeIf { !it.isNaN() } ?: 3.0
            val imp = ls.map { Importance.ofLesson(it.book!!, it.lesson!!).toDouble() }.average().takeIf { !it.isNaN() } ?: 2.0
            if (vol <= 0.5) null else WeeklyAllocation.Input(c.id, subjTitle(c.id), WeeklyAllocation.coefficientFor(planner, c.subject, profile.target),
                c.level.weakness, vol, weightCat(c), pages, diff, imp)
        }
        val main = (budget * 0.75).roundToInt()
        // coefficient ≥ 5 skill subjects (math, Arabic) get at least two blocks a week (audit 6)
        val blk = (dayBlock?.last ?: 45)
        // every Konkur subject of coefficient ≥ 5 and every high-yield subject (importance ≥ 2.5) gets at least 6 % (grade streams move every week)
        val mins = ins.associate { i -> i.subjectId to when {
            i.subjectId == "math" || i.subjectId == "arabic" -> max(0.06, 2.0 * blk / main.coerceAtLeast(1))
            i.coefficient >= 5 || i.importance >= 2.5 -> 0.06
            else -> 0.0 } }
        // سلامت ≤ 3 %, Farhangian ≤ 8 % of the week (audit 7)
        val maxs = ins.associate { i -> i.subjectId to when { i.subjectId == "salamat" -> 0.03; ctxs.first { it.id == i.subjectId }.subject.farhangianOnly -> 0.08; else -> 1.0 } }
        // v9 engine5 (the user, pass 1 must cover every source first; engine4 PFDIAG: the heavy chains — ریاضی، عربی، فنون — got a
        // √volume share capped at 18 % and finished their first reading at d200–d260 or never): with own hours / passFirst
        // the share is PACED — each subject's remaining first-pass minutes ÷ the days left to its deadline (Konkur; a
        // نهایی-only subject: its last نهایی exam), so every subject's first pass ends by its deadline at the same pace
        val paced = PassFirst.active(settings) && day <= mainEnd
        // v10 (fix 5, coefficient weighting): a Konkur subject's share = 0.3 × its pace (remaining minutes ÷ days to its deadline,
        // as a share of all paces) + 0.7 × its Konkur coefficient share (literature 8/38 …); نهایی-only / Farhangian keep their pace share
        val paceRaw = ins.associate { it.subjectId to it.volumeMinutes / max(7L, deadlineOf0(it.subjectId, day) - day).toDouble() }
        val paceSum = paceRaw.values.sum().coerceAtLeast(1e-9)
        val konkurIns = ins.filter { i -> ctxs.first { it.id == i.subjectId }.let { !planner.isFinalOnly(it.subject, profile.target) && !it.subject.farhangianOnly } }
        val coefSum = konkurIns.sumOf { coefOf(ctxs.first { c -> c.id == it.subjectId }) }.coerceAtLeast(1e-9)
        val konkurPace = konkurIns.sumOf { paceRaw.getValue(it.subjectId) } / paceSum
        paceShareMap = ins.associate { i -> i.subjectId to (paceRaw.getValue(i.subjectId) / paceSum).let { ps ->
            if (konkurIns.any { it.subjectId == i.subjectId }) 0.3 * ps + 0.7 * konkurPace * coefOf(ctxs.first { it.id == i.subjectId }) / coefSum else ps } }
        if (settings.engineV11) paceShareMap = v11Shares(ins, main, day)
        fun deadlineOf(sid: String): Long {
            val c = ctxs.first { it.id == sid }
            // v10: pass 1 of a Konkur subject is paced to end before the ترمیم phase (or Konkur − 60 d), not at the Konkur itself
            if (!planner.isFinalOnly(c.subject, profile.target)) return if (settings.v10) pass1Target else kd - 3
            return c.tracks.flatMap { it.units }.mapNotNull { it.book?.id }.distinct().mapNotNull { examDates[it] }.maxOrNull() ?: (kd - 3)
        }
        weekAlloc = WeeklyAllocation.compute(ws, main, ins.filter { i -> ctxs.first { it.id == i.subjectId }.let { !rampHeld(it, day) } }, minFor = mins, maxFor = maxs,
            // no 18 % ceiling when paced: the pace itself is the share each subject needs (math ≈ 20 % of the need)
            maxShare = if (paced) 1.0 else null,
            weightOf = if (paced && settings.v10) { i -> paceShare(i, day) } else if (paced) { i -> i.volumeMinutes / max(7L, deadlineOf(i.subjectId) - day).toDouble() } else null)
        if (allocations.size < 12) allocations += weekAlloc!!
    }
    private var paceShareMap: Map<String, Double> = emptyMap()
    /** v11 (goal 1 + 3): the pass-1 pace is reserved first — each subject's open pass-1 work (reading + its tests and analysis)
     *  ÷ the days to its pass-1 deadline ([pass1PaceEnd] for a Konkur subject, its last نهایی exam for a نهایی-only one); what the
     *  week has above the summed paces goes to the Konkur subjects by coefficient (literature 8/38 …). A Konkur subject whose
     *  pass 1 is done keeps its later-pass volume ÷ days to the Konkur plus its coefficient share. */
    private fun v11Shares(ins: List<WeeklyAllocation.Input>, mainWeek: Int, day: Long): Map<String, Double> {
        val perDay = mainWeek / 7.0
        val pace = HashMap<String, Double>()
        val konkur = HashSet<String>()
        for (i in ins) {
            val c = ctxs.first { it.id == i.subjectId }
            val isK = !planner.isFinalOnly(c.subject, profile.target) && !c.subject.farhangianOnly
            if (isK) konkur += i.subjectId
            val p1 = c.tracks.filter { it.id.endsWith("#main") }.flatMap { it.units }.filter { !it.finished && it.pass <= 1 }
                .sumOf { it.remainingMinutes * (1 + if (it.isTestUnit) it.analysisRatio.coerceAtMost(1.0) else 0.0) }
            val dl = if (isK) pass1PaceEnd else deadlineOf0(i.subjectId, day)
            pace[i.subjectId] = if (p1 > 1) p1 / max(7L, dl - day).toDouble()
                else i.volumeMinutes / max(14L, kd - day).toDouble()
        }
        val sumPace = pace.values.sum()
        val extra = max(0.0, perDay - sumPace)
        val coefSum = konkur.sumOf { k -> coefOf(ctxs.first { it.id == k }) }.coerceAtLeast(1e-9)
        val raw = ins.associate { i -> i.subjectId to pace.getValue(i.subjectId) +
            (if (i.subjectId in konkur) extra * coefOf(ctxs.first { it.id == i.subjectId }) / coefSum else 0.0) }
        val tot = raw.values.sum().coerceAtLeast(1e-9)
        return raw.mapValues { it.value / tot }
    }
    /** v11: pass 1 of the Konkur subjects is paced to end by this day (settings.pass1PaceEndJalali, never after [pass1Target]) */
    private val pass1PaceEnd: Long by lazy { settings.pass1PaceEndJalali?.let { JalaliDate.parseOrNull(it)?.toEpochDay() }?.let { min(it, pass1Target) } ?: pass1Target }
    private fun paceShare(i: WeeklyAllocation.Input, @Suppress("UNUSED_PARAMETER") day: Long): Double = paceShareMap[i.subjectId] ?: 1e-6
    private fun deadlineOf0(sid: String, @Suppress("UNUSED_PARAMETER") day: Long): Long {
        val c = ctxs.first { it.id == sid }
        if (!planner.isFinalOnly(c.subject, profile.target)) return if (settings.v10) pass1Target else kd - 3
        return c.tracks.flatMap { it.units }.mapNotNull { it.book?.id }.distinct().mapNotNull { examDates[it] }.maxOrNull() ?: (kd - 3)
    }
    private val weekTouched = HashSet<String>()
    private var farhWeekUsed = 0
    private val tashCursor = HashMap<String, Int>()
    private var tashRot = 0
    private val tashLast = HashMap<String, Long>()
    private val finalReviewsDone = HashSet<String>()
    private val deadCursor = HashMap<String, Int>()

    private fun weightCat(c: SubjectCtx): String =
        if (c.id == "literature" && arozZero()) "heavy" else v4.weightOf(c.id)

    /** heavy first, then heavy ↔ light alternation, memorization subjects later; similar subjects never adjacent */
    private fun timeOfDayOrder(chosen: List<SubjectCtx>): List<SubjectCtx> {
        val pool = chosen.sortedByDescending { it.heaviness }.toMutableList()
        val out = mutableListOf<SubjectCtx>()
        while (pool.isNotEmpty()) {
            val prev = out.lastOrNull()
            val pick = when {
                prev == null -> pool.first()
                weightCat(prev) == "heavy" -> pool.firstOrNull { weightCat(it) != "heavy" && !similar(prev.id, it.id) && !isLastLight(pool, it) }
                    ?: pool.firstOrNull { weightCat(it) != "heavy" && !similar(prev.id, it.id) }
                    ?: pool.firstOrNull { !similar(prev.id, it.id) } ?: pool.first()
                else -> pool.firstOrNull { !similar(prev.id, it.id) } ?: pool.first()
            }
            out += pick; pool.remove(pick)
        }
        return out
    }

    /** keep the lightest subject for the end of the day (memorization in the evening) when a heavier alternative exists */
    private fun isLastLight(pool: List<SubjectCtx>, c: SubjectCtx): Boolean = pool.size >= 3 && c === pool.last() &&
            pool.any { it !== c && weightCat(it) != "heavy" }

    /** subject yield (coefficient × questions × realistic target): drives the score-per-hour priority */
    private fun yieldWeight(sid: String): Double {
        val s = data.subjectById[sid] ?: return 1.0
        val coef = planner.coefficient(s, profile.target).takeIf { it > 0 } ?: 1.0
        val q = s.konkurQuestions.takeIf { it > 0 } ?: 15
        val tgt = v4.yieldTargets[sid] ?: 0.5
        return coef * q / 20.0 * tgt
    }

    private fun coefOf(c: SubjectCtx): Double = planner.coefficient(c.subject, profile.target)
    private fun priorityPlan(): List<SubjectPriority> {
        val rows = ctxs.filter { !planner.isFinalOnly(it.subject, profile.target) && !it.subject.farhangianOnly }.map { c ->
            val p1 = c.tracks.first().units.filter { it.pass <= 1 }.sumOf { it.totalMinutes + if (it.isTestUnit) it.totalMinutes * it.analysisRatio else 0.0 }
            val hours = (p1 / 60.0).coerceAtLeast(1.0)
            val coef = planner.coefficient(c.subject, profile.target).takeIf { it > 0 } ?: 1.0
            val tgt = v4.yieldTargets[c.id] ?: 0.5
            Triple(c, coef * c.subject.konkurQuestions.coerceAtLeast(1) * tgt / hours, tgt)
        }.sortedWith(compareByDescending<Triple<SubjectCtx, Double, Double>> { it.second }
            .thenBy { v4.yieldOrder.indexOf(it.first.id).let { i -> if (i < 0) 99 else i } })
        val fastSubjects = deferred.map { it.substringBefore(':') }.mapNotNull { data.bookById[it]?.subjectId }.toSet()
        return rows.mapIndexed { i, (c, sph, tgt) ->
            val tier = when { i < 3 -> "high"; c.id in fastSubjects -> "fast"; else -> "mid" }
            val line = when (tier) {
                "high" -> "${c.subject.title}: هدف ${Fa.percent(tgt)}، اول و با تست بیشتر"
                // v5 (audit 6): no «کم‌سؤال» label and no low target shown for a coefficient ≥ 5 subject
                "fast" -> if (coefOf(c) >= 5) "${c.subject.title}: هر هفته پیوسته، اول درس‌های پرامتیاز" else "${c.subject.title}: هدف ${Fa.percent(tgt)}، درس‌های پرامتیاز اول"
                else -> if (coefOf(c) >= 5 && tgt < 0.35) "${c.subject.title}: هر هفته پیوسته و منظم" else "${c.subject.title}: هدف ${Fa.percent(tgt)}، پیوسته و منظم"
            }
            SubjectPriority(c.id, c.subject.title, sph, tgt, i + 1, tier, Tone.clean(line))
        }
    }

    /** a short active-recall review of the previous lessons (consolidation step 1) */
    private fun consolReviewPortion(c: SubjectCtx, day: Long, minutes: Int): Portion? {
        val q = c.consolQueue.filter { it.second < day }
        if (q.isEmpty()) return null
        val units = q.takeLast(v4.prevLessonsBack).map { it.first }
        val label = lessonsLabel(units)
        return Portion("cr:${c.id}:$day", TaskKind.REVIEW, c.id, "مرور $label", "مرور فعال $label: بدون کتاب نکته‌ها را بنویس، بعد با کتاب چک کن",
            minutes, 1.0, 1, bookId = units.last().book?.id, lessonN = units.last().lesson?.n, session = "review_prev",
            lessons = units.mapNotNull { it.lesson?.n }, reviewInterval = null)
    }

    private fun lessonsLabel(units: List<WorkUnit>): String {
        val ns = units.mapNotNull { it.lesson?.n }.distinct()
        val books = units.mapNotNull { it.book }.distinctBy { it.id }
        val nums = if (ns.size <= 1) "درس ${Fa.digits(ns.firstOrNull() ?: 1)}" else "درس ${ns.dropLast(1).joinToString("، ") { Fa.digits(it) }} و ${Fa.digits(ns.last())}"
        return if (books.size == 1) "$nums ${Texts.bookShort(books[0])}" else nums
    }

    /**
     * Consolidation session step 1–3 (research v4 + the user's example): review of the lessons read in the previous sessions of this
     * subject + N tests on them; the analysis follows directly. The new lessons come in the next block of the same session.
     */
    private fun consolidationBlock(cur: DayCursor, c: SubjectCtx, day: Long, reserve: Int): Boolean {
        val q = c.consolQueue.filter { it.second < day }
        if (q.isEmpty()) return false
        val units = q.takeLast(v4.prevLessonsBack).map { it.first }
        val lv = c.level
        val cl = v4.consolByLevel[lv] ?: StrategyV4.DEFAULT_CONSOL.getValue(Level.WEAK)
        val ov = v4.consolOverrides[c.id]
        val per = learnPerTest(c.id, lv)
        val reviewMin = (cl.reviewMin * units.size / 2.0).roundToInt().coerceIn(8, 20)
        val final = planner.isFinalOnly(c.subject, profile.target)
        val r = cur.room(MB, if (dayBlock != null) dayBlock!!.last * 2 else 90)
        if (r < MB || cur.left - reserve < MB + 10) return false
        val label = lessonsLabel(units)
        val review = Portion("cr:${c.id}:$day", TaskKind.REVIEW, c.id, "مرور $label", "مرور فعال $label: بدون کتاب نکته‌ها را بنویس، بعد با کتاب چک کن",
            reviewMin, 1.0, 1, bookId = units.last().book?.id, lessonN = units.last().lesson?.n, session = "review_prev", lessons = units.mapNotNull { it.lesson?.n })
        val content: Content
        if (final) {
            // نهایی-only subjects: written questions instead of multiple-choice tests
            val m = max(MB - reviewMin, min(r - reviewMin, 30))
            val qn = max(3, (v4.tashrihiQuestionsPer30[lv] ?: 6) * m / 30)
            val t = Portion("cq:${c.id}:$day", TaskKind.TASHRIHI, c.id, "تشریحی $label", "${Fa.digits(qn)} سؤال تشریحی $label؛ کامل بنویس و با پاسخ‌نامه بارم بده",
                m, 1.0, 1, scope = Scope.NAHAEI, session = "tests_prev", lessons = units.mapNotNull { it.lesson?.n }, bookId = units.last().book?.id)
            content = Content(c.id, "${c.subject.title} — مرور و تشریحی درس‌های قبل", listOf(review, t), TaskKind.TASHRIHI)
        } else {
            var n = (cl.reviewTests * (ov?.testsFactor ?: 1.0) * (settings.testAdjust[c.id] ?: 1.0) * max(1.0, units.size / 2.0)).roundToInt()
            n = max(n, ceil((MB - reviewMin) / per).toInt()).coerceAtLeast(5)
            n = min(n, min(v4.maxTestsOneSitting, floor((r - reviewMin) / per).toInt()))
            if (n < 3 || reviewMin + n * per < 39.5) return false
            val owned = profile.ownedBooks.firstOrNull { it.subjectId == c.id }
            val unit = WorkUnit("ct:${c.id}:$day", TaskKind.TEST_TALIFI, c.id, 9, "${c.subject.title} — تست $label", tests = n, perTest = per,
                source = owned?.let { "«${Fa.text(it.name)}»" } ?: "کتاب تست خودت", analysisRatio = anRatio(c.id, lv))
            unitsById[unit.id] = unit
            val tp = take(unit, ceil(n * per).toInt() + 1, r - reviewMin, day) ?: return false
            val tp2 = tp.copy(title = "تست $label", detail = "${Fa.digits(tp.tests ?: n)} تست از $label، هر تست حدود ${Texts.minutes(per)} دقیقه. بعد تحلیل",
                session = "tests_prev", lessons = units.mapNotNull { it.lesson?.n })
            content = Content(c.id, "${c.subject.title} — مرور و تست درس‌های قبل", listOf(review, tp2), TaskKind.TEST_TALIFI, chainNext = true)
        }
        cur.place(content, c.id)
        c.consolQueue.removeAll { it.second < day }
        c.lastMainDay = day
        monthSubjects += c.id
        val m = content.minutes
        dayStudy += m; dayPractice += m - reviewMin
        c.studyMin += m; c.practiceMin += m - reviewMin
        testsToday += content.portions.sumOf { it.tests ?: 0 }; testsLogged += content.portions.sumOf { it.tests ?: 0 }
        val before = cur.used
        placeAnalysisFor(cur, content, c.id, reserve, lv)
        c.studyMin += cur.used - before; c.practiceMin += cur.used - before
        return true
    }

    private fun dayTypeOf(day: Long): DayType = planner.dayTypeFor(day, input)

    /** daily تشریحی minutes (research v4: school 40 / home 75 for weak levels), only before the end of the نهایی */
    private fun dailyTashrihiMinutes(day: Long, B: Int): Int {
        if (!settings.dailyTashrihi || !nahaei || day > nahaeiEnd || B < 90) return 0
        // v5 ramp: تشریحی from week 3, only home days with room, ≤ 10 % of the day (one short block)
        if (dayBlock != null) { if (Load.weekNo(data, input, day) < 3 || B < 150 || !dayTypeOf(day).isHome) return 0; if (readFinalLessons().isEmpty()) return 0 }
        if (ctxs.none { c -> planner.plannableBooks(c.subject, profile, settings).any { planner.isNahaeiBook(it, profile) } || c.tracks.any { it.id.endsWith("#nahaei") } }) return 0
        val lv = avgLevel()
        val home = dayTypeOf(day).isHome
        val want = if (home) v4.tashrihiHomeMin[lv] ?: 60 else v4.tashrihiSchoolMin[lv] ?: 40
        val capShare = if (day >= nahaeiStart - 30) 0.35 else 0.18
        return min(want, max(40, (B * capShare).roundToInt())).coerceIn(40, 90).let { if (B < 150) (if (dayBlock != null) MB else 40) else it }
    }

    /** final books whose lessons were read (any pass) → lesson numbers read */
    private fun readFinalLessons(): Map<String, List<Int>> {
        val m = LinkedHashMap<String, MutableList<Int>>()
        for (u in unitsById.values) {
            val b = u.book ?: continue; val l = u.lesson ?: continue
            if (u.kind != TaskKind.READ_TEXTBOOK || u.doneAmt <= 0 || !planner.isNahaeiBook(b, profile)) continue
            // v5: تشریحی only for lessons whose first reading is finished
            if (dayBlock != null && !u.finished) continue
            m.getOrPut(b.id) { mutableListOf() }.let { if (l.n !in it) it += l.n }
        }
        return m.mapValues { it.value.sorted() }
    }

    /** v8: the book's final exam is still ahead of [day] (no date known = ahead) */
    private fun finalStillAhead(bookId: String, day: Long): Boolean = examDates[bookId]?.let { day < it } ?: true

    private fun placeDailyTashrihi(cur: DayCursor, day: Long, minutes: Int, reserve: Int) {
        val r = min(cur.room(MB, min(90, minutes)), cur.left - reserve)
        if (r < MB) return
        // v6: only books at today's place (or PDFs on the phone)
        // v8 (audit): never a تشریحی for a book whose final is today or already over, and never for a lesson not read yet
        val read = readFinalLessons().filterKeys { bookHere(it) && finalStillAhead(it, day) }
        // 1) a نهایی book studied today, 2) the نهایی-only subjects in turn (فارسی، دینی، انگلیسی، سلامت), 3) any read نهایی book
        val todayBook = touchedToday.values.mapNotNull { it.book }.firstOrNull { planner.isNahaeiBook(it, profile) && read.containsKey(it.id) }
        val finalOnly = ctxs.filter { planner.isFinalOnly(it.subject, profile.target) }.flatMap { c -> planner.plannableBooks(c.subject, profile, settings) }
            .filter { bookHere(it.id) && finalStillAhead(it.id, day) }
        val rotation = (finalOnly.filter { read.containsKey(it.id) } + read.keys.mapNotNull { data.bookById[it] }).distinctBy { it.id }
        val stale = rotation.minByOrNull { b -> ctxs.firstOrNull { it.id == b.subjectId }?.lastMainDay ?: Long.MIN_VALUE }
        // v5.1: with retake weights (RetakeRules.applyTo) the slot goes to the final with the highest weight × days since its last تشریحی
        val weighted = if (settings.finalWeights.isNotEmpty() && rotation.isNotEmpty()) rotation.maxWithOrNull(compareBy<Book>(
            { (settings.finalWeights[it.id] ?: 0.5) * min(14L, day - (tashLast[it.id] ?: (day - 14))).toDouble() },
            { -(examDates[it.id] ?: Long.MAX_VALUE) })) else null
        // v7: from mid-week a نهایی subject that has had no session yet this week takes the slot (every subject every week)
        // v9 engine4 (V51Test, v5.1 retake weights): the gap is per SUBJECT; among that subject's read books (دینی ۱۱ / ۱۲) the
        // retake weight × days since its last تشریحی picks the book (it used to be always the first book in the rotation)
        val gapSubject = if (weekIndex(day) >= 3) rotation.filter { it.subjectId !in weekTouched }
            .minByOrNull { b -> ctxs.firstOrNull { it.id == b.subjectId }?.lastMainDay ?: Long.MIN_VALUE }?.subjectId else null
        val weekGap = gapSubject?.let { sid0 -> rotation.filter { it.subjectId == sid0 }.maxWithOrNull(compareBy<Book>(
            { (settings.finalWeights[it.id] ?: 0.5) * min(14L, day - (tashLast[it.id] ?: (day - 14))).toDouble() },
            { -(examDates[it.id] ?: Long.MAX_VALUE) })) }
        val book = weekGap ?: weighted ?: todayBook ?: (if (tashRot++ % 2 == 0) stale else rotation.getOrNull(Math.floorMod(tashRot, rotation.size.coerceAtLeast(1)))) ?: stale ?: return
        val lessons = read[book.id] ?: return
        tashLast[book.id] = day
        val i = tashCursor.getOrDefault(book.id, 0); tashCursor[book.id] = i + 1
        val n = lessons[Math.floorMod(i, lessons.size)]
        val lv = avgLevel()
        val qn = max(3, (v4.tashrihiQuestionsPer30[lv] ?: 6) * r / 30)
        val sid = book.subjectId
        val title = "تشریحی ${Texts.bookShort(book)} درس ${Fa.digits(n)}"
        val p = Portion("dt:${book.id}:$n:$day", TaskKind.TASHRIHI, sid, title,
            "${Fa.digits(qn)} سؤال امتحان نهایی درس ${Fa.digits(n)}؛ جواب را کامل بنویس، با پاسخ‌نامه تصحیح کن و بارم بده",
            r, 1.0, scope = Scope.NAHAEI, bookId = book.id, lessonN = n)
        cur.place(Content(sid, title, listOf(p), TaskKind.TASHRIHI, note = "تشریحی روزانه برای ترمیم معدل"), sid)
        dayPractice += r; dayStudy += r
        ctxs.firstOrNull { it.id == sid }?.let { it.lastMainDay = day }
    }

    /** weekly Farhangian minutes (research ramp by month), placed on home days */
    private fun farhangianMinutes(day: Long, info: DayInfo, B: Int): Int {
        if (!settings.farhangianPractice || profile.target == Target.KONKUR || B < 150) return 0
        val farh = ctxs.filter { it.subject.farhangianOnly && !rampHeld(it, day) }
        if (farh.isEmpty()) return 0
        val home = if (profile.sarbazActive) dayTypeOf(day).isHome else info.off
        if (!home || day > kd - 15) return 0
        val j = JalaliDate.ofEpochDay(day)
        val mi = (j.year - 1405) * 12 + j.month
        val ramp = v4.farhangianRamp.firstOrNull { mi in it.fromMonth..it.toMonth } ?: v4.farhangianRamp.lastOrNull() ?: return 0
        var weekly = ((ramp.hooshHours + ramp.talimHours) * 60).roundToInt()
        if (day in (nahaeiStart - 30)..nahaeiEnd) weekly /= 2
        // v11 (goal 1): while the Konkur pass 1 is open the Farhangian practice keeps 40 % of its ramp (design §4: its time is
        // 6–10 % of the Konkur TEST time, not 8 % of the day; v10 gave it 115 h = 8.8 % of all minutes)
        if (settings.engineV11 && !konkurPass1Done()) weekly = (weekly * FARH_WHILE_P1).roundToInt()
        val left = weekly - farhWeekUsed
        if (left < 40) return 0
        return min(left, if (dayTypeOf(day) == DayType.HOLIDAY_FULL) 120 else 60).coerceAtLeast(40)
    }

    private fun placeFarhangian(cur: DayCursor, day: Long, minutes: Int, reserve: Int) {
        val hoosh = ctxs.firstOrNull { it.subject.farhangianOnly && (it.id.contains("hoosh") || it.subject.title.contains("هوش")) }
        val talim = ctxs.firstOrNull { it.subject.farhangianOnly && it !== hoosh }
        var left = minutes
        var k = 0
        while (left >= 40 && k++ < 2) {
            // هوش gets most of the time (research ramp ≈ 2:1); تعلیم و تربیت at least once a week
            val useHoosh = hoosh != null && (talim == null || (day - talim.lastMainDay < 6 && k == 1) || (k == 2 && talim.lastMainDay == day))
            val c = (if (useHoosh) hoosh else talim) ?: break
            val r = cur.room(40, 40)
            if (r < 40 || cur.left - reserve < 40) break
            val per = 2.0
            val n = 20
            val ps = if (useHoosh) listOf(Portion("fh:${c.id}:$day:$k", TaskKind.TEST_TALIFI, c.id, "هوش معلمی ۲۰ تست", "۲۰ تست هوش و استعداد معلمی زمان‌دار در ۴۰ دقیقه. بعد تحلیل",
                40, 1.0, tests = n, perTest = per))
            else listOf(Portion("fr:${c.id}:$day:$k", TaskKind.READ_HELPER, c.id, "تعلیم و تربیت", "۲۰ دقیقه خواندن منبع تعلیم و تربیت اسلامی", 20, 1.0),
                Portion("fh:${c.id}:$day:$k", TaskKind.TEST_TALIFI, c.id, "تعلیم و تربیت ۲۰ تست", "۲۰ تست تعلیم و تربیت در ۲۰ دقیقه. بعد تحلیل", 20, 1.0, tests = n, perTest = 1.0))
            val content = Content(c.id, "${Tone.clean(c.subject.title)} — تمرین فرهنگیان", ps, TaskKind.TEST_TALIFI, chainNext = true)
            cur.place(content, c.id)
            left -= 40; farhWeekUsed += 40
            val before = cur.used
            placeAnalysisFor(cur, content, c.id, reserve, c.level)
            val an = cur.used - before
            left -= an; farhWeekUsed += an
            c.lastMainDay = day
        }
    }

    private val HOMEWORK_LATEST = 22 * 60 + 30

    /** «تکلیف شب»: per lesson studied today 5 short questions from memory + a 5-line summary; 3 wrong tests again */
    private fun placeHomework(cur: DayCursor, day: Long, minutes: Int) {
        val src = touchedToday.values.filter { it.lesson != null }.ifEmpty { recentTouched.values.filter { it.lesson != null } }
        val us = src.distinctBy { "${it.book?.id}:${it.lesson?.n}" }.takeLast(if (touchedToday.isEmpty()) 2 else 3)
        if (us.isEmpty()) return
        // homework is the last thing before sleep: a short break before it, and it may run up to 15 minutes past the
        // last study window (the window already stops 15+ minutes before sleep)
        cur.pendingBreak = min(cur.pendingBreak, 10)
        var r = cur.room(12, min(25, minutes))
        if (r < 12 && cur.info.windows.isNotEmpty()) {
            cur.wi = cur.info.windows.lastIndex
            val w = cur.info.windows[cur.wi]
            val st = max(cur.t + cur.pendingBreak, w.start)
            // v8b (audit: homework ran to 22:45): the 15′ grace never passes 22:30 unless the student's own window is later
            val latest = max(w.end, min(w.end + 15, HOMEWORK_LATEST))
            r = minOf(min(25, minutes), latest - st, max(cur.left, 12))
        }
        if (r < 12) return
        if (r < 15) return
        val ps = mutableListOf<Portion>()
        val testPart = if (testsToday > 0 && r >= 18) 5 else 0
        val each = max(4, (r - testPart) / us.size)
        us.forEachIndexed { i, u ->
            val m = if (i == us.lastIndex) r - testPart - each * (us.size - 1) else each
            val lbl = "درس ${Fa.digits(u.lesson!!.n)} ${u.book?.let { Texts.bookShort(it) } ?: subjTitle(u.subjectId)}"
            ps += Portion("hw:${u.id}:$day", TaskKind.HOMEWORK, u.subjectId, "تکلیف $lbl", "بدون کتاب ۵ سؤال کوتاه از $lbl بنویس و جواب بده، بعد خلاصهٔ ۵ خطی",
                m, 1.0, u.pass, bookId = u.book?.id, lessonN = u.lesson.n, reviewInterval = 0, dueDay = day)
        }
        if (testPart > 0) ps += Portion("hw:tests:$day", TaskKind.HOMEWORK, ps.first().subjectId, "۳ تست غلط امروز", "۳ تست غلط یا نزدهٔ امروز را دوباره بزن", testPart, 1.0, reviewInterval = 0, dueDay = day)
        cur.place(Content(null, "تکلیف شب", ps, TaskKind.HOMEWORK, note = "بدون کتاب، قبل از خواب"), null)
    }

    /** optional micro tasks in the day's dead time (ride wait, morning slot) */
    private fun placeDeadTime(day: Long) {
        if (!profile.sarbazActive || !settings.deadTimeTasks || !profile.sarbaz.deadTimeTasks) return
        val r = planner.routine(day, input)
        val active = ctxs.map { it.id }.toSet()
        // v5 (audit 14): with the ramp, micro tasks only from real stock (cards of lessons already read)
        val ramp = Load.active(input)
        fun has(sid: String) = sid in active && (!ramp || anyRead(sid))
        val tasks0 = v4.deadTasks.filter { t ->
            when (t.id) {
                "leitner_arabic" -> has("arabic"); "leitner_english", "english" -> has("english")
                "definitions_cards" -> has("economy") || has("psychology"); "sociology_concepts" -> has("sociology")
                "history_dates" -> has("history"); "arayeh_cards" -> has("literature"); "dini_ayat" -> has("dini")
                "farsi_hefz" -> has("farsi"); "mistake_notebook" -> !ramp || testsLogged >= 5; else -> !ramp
            }
        }
        val tasks = if (tasks0.isNotEmpty()) tasks0 else if (ramp) listOf(DeadTask("preview", "مرور سبک درس فردا", 10)) else v4.deadTasks
        for (w in r.deadWindows) {
            if (day == start && w.end <= input.startMinute) continue
            val s0 = if (day == start) max(w.start, input.startMinute) else w.start
            val room = w.end - s0
            if (room < 5) continue
            val ps = mutableListOf<Portion>()
            var used = 0
            val key = if (w.kind == "commute") "c" else "m"
            var i = deadCursor.getOrDefault(key, 0)
            var guard = 0
            while (guard++ < 12 && used < room) {
                val t = tasks[Math.floorMod(i++, tasks.size)]
                if (used + t.minutes > room) break
                ps += Portion("mc:${t.id}:$day:${w.start}", TaskKind.MICRO, "all", t.title, "اختیاری؛ هر وقت لازم شد قطع کن و بعد ادامه بده", t.minutes, 1.0)
                used += t.minutes
                if (w.kind != "commute" && ps.size >= 2) break
                if (ps.size >= 6) break
            }
            deadCursor[key] = i
            if (ps.isEmpty()) continue
            val title = if (w.kind == "commute") "کارهای سبک وقت انتظار" else "مرور سریع حفظیات (صبح)"
            blocks += PlannedBlock(day, s0, s0 + used, null, title, ps, 0, infos[day]?.phase?.id ?: "", 1, kind = TaskKind.MICRO,
                note = "اختیاری", optional = true, weight = "light")
        }
    }

    private fun placeMock(cur: DayCursor, day: Long, info: DayInfo) {
        val late = (kd - day) <= 30
        val b = if (late && mockBookletsLate.isNotEmpty()) mockBookletsLate[mockLateIdx++ % mockBookletsLate.size]
        else if (mockBookletsEarly.isNotEmpty()) mockBookletsEarly[mockEarlyIdx++ % mockBookletsEarly.size]
        else mockBookletsLate.getOrNull(mockLateIdx++ % max(1, mockBookletsLate.size)) ?: return
        val numbered = b.subjectStart.isNotEmpty()
        val at = profile.examStartMinute
        val r1 = cur.room(85, 85, at)
        if (r1 < 85) return
        val atHour = info.windows.getOrNull(cur.wi)?.let { at >= it.start && at + 175 <= it.end } == true
        val note = if (atHour) "رأس ساعت ${Fa.clock(at)}، دقیقاً با زمان واقعی کنکور" else "با زمان واقعی کنکور (ساعت ${Fa.clock(at)} در دسترس نبود)"
        val p1 = Portion("mk:${b.id}:1", TaskKind.MOCK_EXAM, "all", "آزمون جامع — ${b.label} — دفترچهٔ ۱",
            if (numbered) "دفترچهٔ ۱: سؤال ۱ تا ۸۰ (ریاضی، علوم و فنون، جامعه‌شناسی، روان‌شناسی) — ۸۵ دقیقه" else "بخش اول دروس اختصاصی همان سال — ۸۵ دقیقه (ساختار قبل از ۱۴۰۲؛ دروس عمومی را نزن)",
            85, 0.5, tests = 80, qFrom = if (numbered) 1 else null, qTo = if (numbered) 80 else null, bookletId = b.id, url = b.url)
        val c1 = cur.place(Content(null, "آزمون جامع ${b.label} — دفترچهٔ ۱", listOf(p1), TaskKind.MOCK_EXAM, note = Fa.digits(note)), null, if (atHour) at else null)
        cur.pendingBreak = 15
        val r2 = cur.room(75, 75)
        if (r2 >= 75) {
            val p2 = Portion("mk:${b.id}:2", TaskKind.MOCK_EXAM, "all", "آزمون جامع — ${b.label} — دفترچهٔ ۲",
                if (numbered) "دفترچهٔ ۲: سؤال ۸۱ تا ۱۶۰ (عربی، تاریخ، جغرافیا، فلسفه و منطق، اقتصاد) — ۷۵ دقیقه" else "بخش دوم دروس اختصاصی همان سال — ۷۵ دقیقه",
                75, 0.5, tests = 80, qFrom = if (numbered) 81 else null, qTo = if (numbered) 160 else null, bookletId = b.id, url = b.url)
            cur.place(Content(null, "آزمون جامع ${b.label} — دفترچهٔ ۲", listOf(p2), TaskKind.MOCK_EXAM), null)
        }
        lastMock = day; mockToday = true
        if (planner.schoolBreakDay(day, settings)) mocksNowruz++
        if (kd - day <= 7) mocksLastWeek++
        mockAnalysis(cur, day, "mk:${b.id}", "آزمون جامع ${b.label}", 160)
    }

    /** analysis right after an exam (same day), split in ≤ 90-minute blocks; what does not fit continues on the next day */
    private fun mockAnalysis(cur: DayCursor, day: Long, id: String, title: String, examMinutes: Int) {
        val ratio = std.analysisTimed[avgLevel()] ?: 1.0
        var an = (examMinutes * ratio * 0.75).roundToInt()
        cur.pendingBreak = 30
        var part = 1
        while (an >= 20) {
            val r = cur.room(20, min(90, an))
            if (r < 20) break
            cur.place(Content(null, "تحلیل $title", listOf(Portion("an:$id:$part", TaskKind.ANALYSIS, "all", "تحلیل $title",
                "کارنامه را درس‌به‌درس بررسی کن؛ اول غلط‌ها و نزده‌ها، بعد درست‌های شانسی. علت هر غلط را برچسب بزن: بلد نبودم، بی‌دقتی، زمان، قید؛ بعد در دفتر خطا بنویس. بخش ${Fa.digits(part)}", r, 1.0)), TaskKind.ANALYSIS), null)
            an -= r; part++
        }
        if (an >= 20) {
            val wu = WorkUnit("an-src:$id", TaskKind.MOCK_EXAM, "all", 0, title, tests = 160, perTest = 1.0, analysisRatio = 1.0)
            pendingAnalysis += PendingAnalysis(wu, 1.0, 160, an.coerceAtMost(90), false)
        }
    }

    private fun placeWeekly(cur: DayCursor, day: Long, monthly: Boolean) {
        if (monthly && dayBlock != null && day - (input.planStartDay ?: start) < 21) return placeWeekly(cur, day, false)
        val subs = (if (monthly) monthSubjects.toList() else weekLessons.keys.toList()).ifEmpty { if (dayBlock != null) emptyList() else ctxs.filter { it.lastMainDay > day - 7 }.map { it.id } }
            // v11 (goal 5): a نهایی-only subject whose exams are all over is not reviewed any more
            .filter { sid -> !settings.engineV11 || ctxs.firstOrNull { it.id == sid }?.let { c -> planner.isFinalOnly(c.subject, profile.target) &&
                c.tracks.flatMap { it.units }.mapNotNull { it.book?.id }.distinct().none { finalStillAhead(it, day) } } != true }
        if (subs.isEmpty()) return
        val per = if (monthly) 10 else (std.weeklyReviewPerSubject / 2).coerceIn(10, 15)
        val total = min(if (monthly) 90 else 60, subs.size * per).let { if (dayBlock != null) min(it, max(15, cur.budget / 4)) else it }
        val kind = if (monthly) TaskKind.MONTHLY_REVIEW else TaskKind.WEEKLY_REVIEW
        var queue = subs
        var remaining = total
        var part = 0
        while (queue.isNotEmpty() && remaining >= 15) {
            val want = min(remaining, if (remaining > 60) (remaining + 1) / 2 else remaining)
            val r = cur.room(min(40, want), want)
            if (r < 15) break
            val n = max(1, r / per)
            val take = queue.take(n)
            val m = r / take.size
            val ps = take.mapIndexed { i, sid ->
                val ls = weekLessons[sid]?.joinToString("، ")
                Portion("${if (monthly) "mr" else "wr"}:$day:$sid", kind, sid, "${kind.fa} — ${subjTitle(sid)}",
                    (if (monthly) "مرور ماهانه: خلاصه‌ها و دفتر خطای این ماه" else "مرور هفتگی: ${ls ?: "درس‌های این هفته"} + دفتر خطا"),
                    if (i == take.lastIndex) r - m * (take.size - 1) else m, 1.0)
            }
            cur.place(Content(null, kind.fa + if (part > 0) "، ادامه" else "", ps, kind), null)
            queue = queue.drop(take.size); remaining -= r; part++
        }
        // mistake notebook of the week (+ re-solve this week's blank tests)
        val re = cur.room(15, 20)
        if (re >= 15) cur.place(Content(null, "دفتر خطای هفته", listOf(Portion("en:w:$day", TaskKind.ERROR_NOTEBOOK, "all", "دفتر خطای هفته",
            "همهٔ نکته‌های دفتر خطای این هفته را مرور کن و تست‌های نزده/غلط هفته را دوباره حل کن", re, 1.0)), TaskKind.ERROR_NOTEBOOK), null)

        // mini test over the week's lessons
        val size0 = if (settings.miniTestSize > 0) settings.miniTestSize else when (avgLevel()) {
            Level.ZERO, Level.VERY_WEAK -> 20; Level.WEAK -> 25; Level.MEDIUM -> 30; else -> 40
        }
        val ks = weekLessons.keys.filter { sid -> ctxs.any { it.id == sid && !planner.isFinalOnly(it.subject, profile.target) } }
        if (ks.isEmpty()) return
        // v5: no weekly mini test before the level's test weeks; a small one (≤ 10) in the short-block weeks
        if (Load.testsScale(data, input, day) < 1.0) return
        val size = (if (dayBlock != null && cur.budget < 150) min(size0, 10) else size0)
        val pr = ks.associateWith { sid -> ctxs.first { it.id == sid }.priority }
        val sumP = pr.values.sum()
        var counts = ks.associateWith { max(2, (size * pr.getValue(it) / sumP).roundToInt()) }
        val minutes = { cs: Map<String, Int> -> cs.entries.sumOf { (sid, n) -> n * learnPerTest(sid, level(sid)) } }
        while (minutes(counts) > 90 && counts.values.sum() > ks.size * 2) counts = counts.mapValues { max(2, it.value - 1) }
        val m = minutes(counts).roundToInt()
        val r = cur.room(MB, max(MB, m))
        if (r < MB) return
        val ps = counts.map { (sid, n) ->
            val per = learnPerTest(sid, level(sid))
            Portion("mt:$day:$sid", TaskKind.MINI_TEST, sid, "آزمونک هفتگی — ${subjTitle(sid)}",
                "${Fa.digits(n)} تست ${subjTitle(sid)} از ${weekLessons[sid]?.joinToString("، ") ?: "درس‌های این هفته"}", max(1, (n * per * r / max(m, 1).toDouble()).roundToInt()), 1.0,
                tests = n, perTest = per)
        }
        cur.place(Content(null, "آزمونک هفتگی ${Fa.digits(counts.values.sum())} تستی", ps, TaskKind.MINI_TEST, chainNext = true), null)
        val an = ps.sumOf { p -> (p.tests!! * min(p.perTest!! * anRatio(p.subjectId, level(p.subjectId)), analysisCap(p.perTest))) }.roundToInt().coerceIn(10, 45)
        val ra = cur.room(10, an)
        if (ra >= 10) cur.place(Content(null, "تحلیل آزمونک هفتگی", listOf(Portion("an:mt:$day", TaskKind.ANALYSIS, "all", "تحلیل آزمونک هفتگی",
            "همهٔ تست‌های غلط و نزده را تحلیل کن و در دفتر خطا بنویس", ra, 1.0, tests = counts.values.sum())), TaskKind.ANALYSIS), null)
    }
}


/** v14 gap cap (HEURISTIC): subjects with at least this share of the pass work … */
internal const val CF_GAP_SHARE = 0.10
/** … get a pass block at least every this many study days */
internal val CF_GAP_DAYS: Int = System.getProperty("konkur.cfGapDays")?.toIntOrNull() ?: 3
/** default of the gap cap (decided by the v14 measurement, see review/v14_report.md) */
internal const val CF_GAP_DEFAULT_ON = true
