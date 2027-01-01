package com.example.planner.fullpass

/*
 * v78.5 «برنامه‌ریز دور کامل» — models. Pure Kotlin (no Android), so the scheduler is unit-tested on the JVM.
 * Days are epoch days (LocalDate.toEpochDay()); weekdays are Saturday = 0 … Friday = 6 (Iranian week).
 * Minutes are whole minutes.
 */

/** One lesson of the syllabus (a lesson of the app). */
data class PassLesson(
    val id: String,
    val subjectId: String,
    val title: String,
    /** Position inside its subject (book order). */
    val order: Int,
    /** 10, 11, 12 for high-school books; 0 for anything else (foundation lessons). */
    val grade: Int,
    /** The lesson's own reading time (ZeroLesson.estimatedMinutes). */
    val baseMinutes: Int,
    /** Real konkur questions linked to this lesson (its question bank). */
    val questions: Int,
    /** A «پایه از صفر» foundation lesson (only in the pass when the student asks for it). */
    val zero: Boolean = false,
)

data class PassSubject(
    val id: String,
    val title: String,
    /** Konkur coefficient (humanities 1406); 0 = not a konkur subject (final-exam-only subject). */
    val coefficient: Int,
    /** Subject has an official final exam (امتحان نهایی). */
    val hasFinal: Boolean = false,
    /** Records (سوابق تحصیلی) coefficient of its grade-11 / grade-12 final exam (0 = none). */
    val records11: Double = 0.0,
    val records12: Double = 0.0,
    /** Default-out of the pass (final-exam-only subjects): in only when the student adds it or marks its final. */
    val optional: Boolean = false,
)

enum class Level(val code: Int, val title: String) {
    WEAK(-1, "ضعیف"), NORMAL(0, "معمولی"), STRONG(1, "قوی");
    companion object { fun of(code: Int): Level = entries.firstOrNull { it.code == code } ?: NORMAL }
}

enum class Compress { OFF, ON }

/** A final exam (امتحان نهایی) the student sits for one subject. */
data class FinalCfg(
    /** Exam day; null = date not known yet (the subject is still prioritised, deadline = konkur target). */
    val day: Long? = null,
    /** Which grade's book the exam covers (12 = دوازدهم, 11 = یازدهم, 0 = every high-school lesson of the subject). */
    val grade: Int = 12,
    /** Days right before the exam kept for that subject (فرجه); null = automatic (gap since the previous exam, 1..4). */
    val farje: Int? = null,
)

data class PassConfig(
    val setupDone: Boolean = false,
    /** Konkur day; 0 = not set (the engine then needs one from the host). */
    val examDay: Long = 0,
    /** Study minutes available on each weekday, Saturday … Friday. */
    val weekdayMinutes: List<Int> = List(7) { if (it == 6) 300 else 240 },
    /** Reading pace: 100 = the lesson's own time, 130 = 30 % slower, 80 = faster. */
    val pacePercent: Int = 100,
    /** subjectId → strength. */
    val levels: Map<String, Int> = emptyMap(),
    val excludedSubjects: Set<String> = emptySet(),
    val excludedLessons: Set<String> = emptySet(),
    /** Subjects the student explicitly put back in (default-excluded final-only subjects). */
    val includedSubjects: Set<String> = emptySet(),
    /** «پایه از صفر» lessons in the pass. */
    val includeZero: Boolean = false,
    /** subjectId → final exam. */
    val finals: Map<String, FinalCfg> = emptyMap(),
    val compress: Compress = Compress.OFF,
    /** Spaced reviews 1/3/7 days after a lesson. */
    val reviews: Boolean = true,
    /** Maximum length of one study session; longer lessons are split into parts. */
    val sessionMax: Int = 60,
    val createdDay: Long = 0,
    /** Konkur date comes from the bundled table (false = the student typed it). */
    val examFromTable: Boolean = true,
)

/** A session the student ticked (or skipped). */
data class DoneRec(
    val day: Long, val lessonId: String, val kind: SKind, val minutes: Int, val skipped: Boolean = false,
    /** The last study part of its lesson was ticked: the lesson counts as studied from [day]. */
    val finishes: Boolean = false,
)

/** The sessions of one day, frozen when the day is first shown (so finishing early never reshuffles today). */
data class FrozenDay(val day: Long, val sessions: List<Session>)

data class PassState(
    /** session key → record */
    val done: Map<String, DoneRec> = emptyMap(),
    /** lesson → day the student marked it as already studied («قبلاً خوانده‌ام» / finished in the lesson screen). */
    val known: Map<String, Long> = emptyMap(),
    /** lesson → day it was moved to (held until that day and placed there first). */
    val pins: Map<String, Long> = emptyMap(),
    /** pinned lessons that survive «چیدن دوباره». */
    val locks: Set<String> = emptySet(),
    /** lesson → study minutes chosen by the student (whole lesson). */
    val durations: Map<String, Int> = emptyMap(),
    /** lesson → not before this day (skip / postpone). */
    val notBefore: Map<String, Long> = emptyMap(),
    /** day → available minutes for that one day (0 = day off). */
    val dayMinutes: Map<Long, Int> = emptyMap(),
    val frozen: FrozenDay? = null,
    /** Reference plan: lesson → day its study finished in the plan made at setup / last «چیدن دوباره». */
    val ref: Map<String, Long> = emptyMap(),
    /** Sessions of past frozen days left undone (count), for the «جا ماند» line. */
    val missedLast: Int = 0,
)

data class PassData(val config: PassConfig = PassConfig(), val state: PassState = PassState())

enum class SKind(val code: String, val title: String) {
    STUDY("S", "مطالعه"),
    SUMMARY("Z", "مطالعهٔ فشرده"),
    TEST("T", "تست"),
    REVIEW("R", "مرور"),
    FARJE("F", "مرور پیش از نهایی"),
    SECOND("X", "مرور دور دوم"),
    MOCK("M", "آزمون جامع");
    companion object { fun of(code: String): SKind? = entries.firstOrNull { it.code == code } }
}

/** One planned session. */
data class Session(
    val key: String,
    val kind: SKind,
    val day: Long,
    val minutes: Int,
    val lessonId: String = "",
    val subjectId: String = "",
    /** Study: part index (1-based) and count known at planning time; review: 1..3. */
    val part: Int = 0,
    val parts: Int = 0,
    /** A lesson's last study part (its test follows). */
    val finishesLesson: Boolean = false,
    /** Moved by the student / locked. */
    val pinned: Boolean = false,
    val locked: Boolean = false,
    /** Test: number of questions to open. */
    val questions: Int = 0,
)

data class DayPlan(
    val day: Long,
    val weekday: Int,
    val capacity: Int,
    val sessions: List<Session>,
    /** A final exam on this day (subject ids). */
    val finalsToday: List<String> = emptyList(),
    val frozen: Boolean = false,
) {
    val planned: Int get() = sessions.sumOf { it.minutes }
    val overload: Int get() = (planned - capacity).coerceAtLeast(0)
}

data class SubjectProgress(
    val id: String, val title: String, val total: Int, val done: Int,
    val minutesLeft: Int, val excluded: Boolean, val finalDay: Long?, val finalDeadline: Long?,
    /** Day the subject's pass ends in the plan (null = not within the simulated range). */
    val finishDay: Long?,
    val meetsDeadline: Boolean,
)

enum class Severity { INFO, WARN, ERROR }
data class Warning(val severity: Severity, val text: String)

/** Feasibility numbers shown to the student. */
data class Feasibility(
    /** Study + test minutes left for the pass (included lessons only). */
    val requiredMinutes: Int,
    /** Lesson minutes available from today to the pass target (reserve kept). */
    val availableMinutes: Int,
    /** … up to the day before the konkur (reserve used too). */
    val availableToExam: Int,
    val feasible: Boolean,
    /** Feasible only by eating the last-days reserve. */
    val usesReserve: Boolean,
    /** Minutes per week the student would need (same weekday shape) for the pass to fit before the target. */
    val neededWeeklyMinutes: Int,
    val currentWeeklyMinutes: Int,
    /** With «فشرده» (summary sessions for low-weight lessons): required minutes and whether it would fit. */
    val compressedRequired: Int,
    val compressedFeasible: Boolean,
    /** Days left until the konkur / active study days until the target. */
    val daysLeft: Int,
    val activeDays: Int,
)

data class PassPlan(
    val today: Long,
    val examDay: Long,
    /** Last day of the pass target (exam − reserve − 1). */
    val targetDay: Long,
    val reserveDays: Int,
    val days: List<DayPlan>,
    val lessonsTotal: Int,
    val lessonsDone: Int,
    val minutesTotal: Int,
    val minutesDone: Int,
    val subjects: List<SubjectProgress>,
    /** Day the last lesson of the pass is finished in the plan; null = not even within a year. */
    val projectedFinish: Long?,
    val onTrack: Boolean,
    /** Lessons the reference plan had finished before today that are still not studied. */
    val behindBy: Int,
    val feasibility: Feasibility,
    val warnings: List<Warning>,
    /** Lessons that do not fit before the konkur (count). */
    val unplaced: Int,
    /** Lesson → day its study finishes in this plan. */
    val finishOf: Map<String, Long>,
    /** The review budget actually used (share of a day) and whether the simple EDF fallback was needed. */
    val reviewShare: Double,
    val strictFallback: Boolean,
) {
    val percent: Int get() = if (minutesTotal <= 0) (if (lessonsTotal == 0) 100 else 0) else ((minutesDone * 100.0) / minutesTotal).toInt().coerceIn(0, 100)
    val todayPlan: DayPlan? get() = days.firstOrNull { it.day == today }
}
