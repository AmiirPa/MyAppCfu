package ir.konkur.engine

import kotlinx.serialization.Serializable

@Serializable
enum class Level(val key: String, val fa: String, val weakness: Double, val minutesPerPageFactor: Double) {
    /** "I know nothing" — foundation phase, video-first */
    ZERO("zero", "از صفر", 1.85, 1.7),
    VERY_WEAK("very_weak", "خیلی ضعیف", 1.6, 1.5),
    WEAK("weak", "ضعیف", 1.3, 1.2),
    MEDIUM("medium", "متوسط", 1.0, 1.0),
    GOOD("good", "خوب", 0.8, 0.85),
    EXCELLENT("excellent", "عالی", 0.65, 0.7);

    val isWeak: Boolean get() = this == ZERO || this == VERY_WEAK || this == WEAK

    companion object {
        fun of(s: String?): Level? {
            val k = s?.trim()?.lowercase()?.replace('-', '_')?.replace(' ', '_') ?: return null
            return entries.firstOrNull { it.key == k || it.name.lowercase() == k || it.fa == s.trim() }
        }
    }
}

@Serializable
enum class Role(val fa: String) {
    STUDENT("دانش‌آموز"), UNIVERSITY("دانشجو"), SOLDIER_TEACHER("سرباز معلم"),
    EMPLOYED("شاغل"), GRADUATE("پشت‌کنکوری")
}

@Serializable
enum class Target(val fa: String) {
    KONKUR("کنکور سراسری انسانی"), FARHANGIAN("دانشگاه فرهنگیان"), BOTH("هر دو")
}

/** A time interval inside one day, minutes from midnight. */
/** v9 row 53b: one period of the school day; [canStudy] = a free / quiet period the student may read in */
@Serializable
data class SchoolPeriod(val start: Int, val end: Int, val className: String = "", val canStudy: Boolean = false)

/** v9 row 53: «وقت خواندن داخل کلاس» of one weekday: [minutes] (0/30/60/90/120) inside [start]..[end] of the school window */
@Serializable
data class InClassSlot(val minutes: Int = 0, val start: Int = 10 * 60, val end: Int = 12 * 60)

@Serializable
data class TimeRange(val start: Int, val end: Int) {
    val minutes: Int get() = (end - start).coerceAtLeast(0)
    fun overlaps(o: TimeRange) = start < o.end && o.start < end
    operator fun contains(m: Int) = m in start until end
}

@Serializable
data class DaySchedule(
    /** 1=SATURDAY .. 7=FRIDAY (Iranian order); see [Fa.WEEK] */
    val weekdayIndex: Int,
    /** school / work / class hours (blocked, +30 min commute/rest after) */
    val busy: List<TimeRange> = emptyList(),
    val isOff: Boolean = false,
    /** Maximum minutes the student wants to study on this weekday. */
    val studyMinutes: Int = 300,
    /** legacy single manual window (v1) */
    val studyWindow: TimeRange? = null,
    /** v2: availability windows. Empty = automatic (whole awake day minus busy/meals). */
    val windows: List<TimeRange> = emptyList()
)

@Serializable
data class OwnedBook(
    val id: String,
    val name: String,
    val subjectId: String,
    val pages: Int,
    val tests: Int,
    /** Optional: which grades it covers (empty = all books of the subject) */
    val grades: List<Int> = emptyList()
)

@Serializable
data class VideoItem(
    val id: String,
    val title: String,
    val subjectId: String,
    val bookId: String? = null,
    val lessonN: Int? = null,
    val minutes: Int,
    val url: String? = null
)

@Serializable
enum class Preset(val fa: String, val note: String) {
    STUDENT("دانش‌آموز", "مدرسه صبح، مطالعه بعدازظهر و شب"),
    UNIVERSITY("دانشجو", "کلاس صبح، مطالعه عصر و شب"),
    SOLDIER_TEACHER("سرباز معلم", "شنبه تا چهارشنبه مدرسه، پنجشنبه و جمعه خانه"),
    EMPLOYED("شاغل", "کار ۸ تا ۱۶، مطالعه عصر و شب"),
    GRADUATE("پشت‌کنکوری", "تمام‌وقت؛ سه پنجره‌ی صبح، عصر و شب");
}

/**
 * v3: سرباز معلم routine (all editable; defaults from research v4). Times are minutes from midnight.
 * The weekly cycle: Saturday travel to school (leave 05:20, ride wait up to [rideWaitMax]), Sun–Tue stay at school and cook,
 * Wednesday teaching ends [wedTeachEnd] then travel home, Thursday/Friday at home (full study), holidays/نوروز = full day.
 */
@Serializable
data class SarbazSettings(
    val enabled: Boolean = true,
    val teachStart: Int = 7 * 60,
    val teachEnd: Int = 14 * 60,
    val wedTeachEnd: Int = 12 * 60,
    /** 1=شنبه … 7=جمعه */
    val schoolDays: List<Int> = listOf(1, 2, 3, 4, 5),
    val wakeSchool: Int = 6 * 60,
    val wakeCommute: Int = 5 * 60,
    val wakeHome: Int = 7 * 60,
    /** longest wait for a ride (dead time filled with optional micro tasks) */
    val rideWaitMax: Int = 120,
    /** lives at school during the week (cooks lunch and dinner) */
    val stayAtSchool: Boolean = true,
    val lunchMinutes: Int = 60,
    val dinnerMinutes: Int = 45,
    val napMinutes: Int = 25,
    /** study minutes per day kind (sat_commute_day, school_stay_day, wed_half_day, thu_full_home, fri_home_review, holiday_full); empty = research target */
    val targetMinutes: Map<String, Int> = emptyMap(),
    val holidayTargetMinutes: Int = 600,
    val holidayCeilingMinutes: Int = 720,
    /** Thursday/Friday may go up to 10 h */
    val homeCeilingMinutes: Int = 600,
    /** Friday afternoon catch-up block (بلوک جبرانی) */
    val fridayBuffer: Boolean = true,
    /** optional micro tasks while waiting for the ride / in the morning */
    val deadTimeTasks: Boolean = true,
    /* ---- v4 ---- */
    /** lesson preparation for tomorrow's classes, evening of a day before a school day (taken from the evening window) */
    val teachingPrepMinutes: Int = 15,
    /** summer 1406: "off_duty" (default: no school, full home days) or "office_7_16" */
    val summerMode: String? = null
)

/** v58.1: a city the student chose in «پروفایل من» (from [IranCities] or typed by hand); used for prayer times */
@Serializable
data class HomeCity(val name: String, val lat: Double, val lng: Double)

/** v6: where the student (or a book) is */
@Serializable
enum class Place(val fa: String) { HOME("خانه"), SCHOOL("مدرسه") }

@Serializable
data class UserProfile(
    val name: String = "",
    /** v5: overall study level (load curve); null = derived from the subject levels */
    val studyLevel: StudyLevel? = null,
    /** v6 «کیف کتاب»: where each book is (missing = خانه); only used when [booksTracked] */
    val bookPlaces: Map<String, Place> = emptyMap(),
    /** v6: books the student has as PDF on the phone (available everywhere) */
    val pdfBooks: Set<String> = emptySet(),
    /** v6: book locations are tracked (the student opened «کیف کتاب»); false = every book everywhere */
    val booksTracked: Boolean = false,
    /** v4: سرباز معلم is the default life of the planner (the user); other roles are opt-in */
    val role: Role = Role.SOLDIER_TEACHER,
    /** v3: fixed goal = Konkur انسانی + دفترچهٔ فرهنگیان (no goal question) */
    val target: Target = Target.BOTH,
    val wakeMinute: Int = 6 * 60 + 30,
    val sleepMinute: Int = 23 * 60,
    val week: List<DaySchedule> = defaultWeek(),
    /** v9 row 53b: the school timetable per weekday (0 = Saturday … 6 = Friday); periods with canStudy are in-class study windows */
    val schoolTimetable: Map<Int, List<SchoolPeriod>> = emptyMap(),
    /** v9 row 53 (fallback when a weekday has no timetable): minutes of in-class study and their time range */
    val inClassMinutes: Map<Int, InClassSlot> = emptyMap(),
    val levels: Map<String, Level> = emptyMap(),
    /** 0 = automatic by level/subject; otherwise the preferred block length in minutes (applies to all subjects) */
    val sessionMinutes: Int = 0,
    val textbookFirst: Boolean = true,
    val testFirst: Boolean = false,
    val ownedBooks: List<OwnedBook> = emptyList(),
    val videos: List<VideoItem> = emptyList(),
    val smartAuto: Boolean = true,
    /** Wants to sit نهایی again to improve GPA (ترمیم معدل). */
    val gpaImprovement: Boolean = false,
    /** Minutes the student can study on official holidays */
    val holidayStudyMinutes: Int = 420,
    val diagnosticScores: Map<String, Int> = emptyMap(),
    val onboardingDone: Boolean = false,
    /* ---------- v2 personalisation ---------- */
    val preset: Preset? = null,
    /** per subject block length override (minutes) */
    val blockMinutesBySubject: Map<String, Int> = emptyMap(),
    /** 0 = automatic short break */
    val breakMinutes: Int = 0,
    val longBreakMinutes: Int = 25,
    val longBreakEvery: Int = 2,
    /** 3..4 subjects per day */
    val subjectsPerDay: Int = 3,
    /** heavy (specialised) subjects first in the day */
    val heavyFirst: Boolean = true,
    val lunch: TimeRange? = TimeRange(13 * 60 + 30, 14 * 60 + 30),
    val dinner: TimeRange? = TimeRange(20 * 60 + 15, 21 * 60),
    /** topics the student knows nothing about, e.g. "aroz" (عروض و قافیه inside literature) */
    val zeroTopics: Set<String> = emptySet(),
    /** 1..7 (Iranian index) of the weekly review day; 7 = Friday */
    val weeklyReviewDay: Int = 7,
    /** 0 = automatic (by level) */
    val analysisFactor: Double = 0.0,
    /** Konkur session start (for the last weeks: mocks at the real exam time) */
    val examStartMinute: Int = 8 * 60,
    /** lessons found weak by the placement test: "bookId:lessonN" (more time + more tests) */
    val weakLessons: Set<String> = emptySet(),
    /**
     * merge (MyAppCfu): lessons the HOST app's own tests / reviews call weak, "bookId:lessonN" (also in [weakLessons]). Each
     * one raises its subject's share of the pass work ([CapacityFirst.weakShareFactor]); the day's minutes stay the student's.
     */
    val hostWeakLessons: Set<String> = emptySet(),
    /* ---------- v3 ---------- */
    /** سرباز معلم routine; used when [role] is SOLDIER_TEACHER */
    val sarbaz: SarbazSettings = SarbazSettings(),
    /** ترمیم معدل: also retake the grade-11 نهایی courses (default on with [gpaImprovement]) */
    val retakeGrade11: Boolean = true,
    /** v15.1 «مدرسه غیرحضوری (شاد)»: online classes replace the school / teaching routine of a school day (no commute) */
    val onlineSchool: OnlineSchool = OnlineSchool(),
    /** v58.1 «پروفایل من»: the home city the student chose (prayer times); null = not chosen yet → [PrayerTimes.DEFAULT] */
    val homeCity: HomeCity? = null
) {
    val sarbazActive: Boolean get() = role == Role.SOLDIER_TEACHER && sarbaz.enabled
    fun levelOf(subjectId: String): Level = levels[subjectId] ?: Level.MEDIUM
    fun dayOf(dow: java.time.DayOfWeek): DaySchedule {
        val idx = Fa.WEEK.indexOf(dow) + 1
        return week.firstOrNull { it.weekdayIndex == idx } ?: DaySchedule(idx)
    }

    companion object {
        fun defaultWeek(): List<DaySchedule> = (1..7).map { i ->
            if (i == 7) DaySchedule(i, emptyList(), isOff = true, studyMinutes = 480)
            else DaySchedule(i, listOf(TimeRange(7 * 60 + 30, 13 * 60 + 30)), studyMinutes = 300)
        }

        /** Ready-made weekly templates. */
        fun presetWeek(p: Preset): List<DaySchedule> {
            fun t(h: Int, m: Int = 0) = h * 60 + m
            return when (p) {
                Preset.STUDENT -> (1..7).map { i ->
                    when (i) {
                        7 -> DaySchedule(i, isOff = true, studyMinutes = 7 * 60)
                        6 -> DaySchedule(i, listOf(TimeRange(t(7, 30), t(12, 30))), studyMinutes = 6 * 60)
                        else -> DaySchedule(i, listOf(TimeRange(t(7, 30), t(13, 30))), studyMinutes = 5 * 60)
                    }
                }
                Preset.UNIVERSITY -> (1..7).map { i ->
                    when (i) {
                        7 -> DaySchedule(i, isOff = true, studyMinutes = 7 * 60)
                        5, 6 -> DaySchedule(i, studyMinutes = 7 * 60)
                        else -> DaySchedule(i, listOf(TimeRange(t(8), t(12, 30))), studyMinutes = 5 * 60)
                    }
                }
                Preset.SOLDIER_TEACHER -> (1..7).map { i ->
                    // windows/budgets come from the day-kind routine (Routine.kt); busy hours are kept for display and legacy checks
                    when (i) {
                        7 -> DaySchedule(i, isOff = true, studyMinutes = 7 * 60)
                        6 -> DaySchedule(i, isOff = true, studyMinutes = 8 * 60 + 30)
                        5 -> DaySchedule(i, listOf(TimeRange(t(7), t(12))), studyMinutes = 3 * 60 + 30)
                        1 -> DaySchedule(i, listOf(TimeRange(t(7), t(14))), studyMinutes = 3 * 60 + 30)
                        else -> DaySchedule(i, listOf(TimeRange(t(7), t(14))), studyMinutes = 4 * 60 + 30)
                    }
                }
                Preset.EMPLOYED -> (1..7).map { i ->
                    when (i) {
                        7 -> DaySchedule(i, isOff = true, studyMinutes = 7 * 60)
                        6 -> DaySchedule(i, listOf(TimeRange(t(8), t(13))), studyMinutes = 5 * 60,
                            windows = listOf(TimeRange(t(15), t(20)), TimeRange(t(21), t(23))))
                        else -> DaySchedule(i, listOf(TimeRange(t(8), t(16))), studyMinutes = 3 * 60 + 30,
                            windows = listOf(TimeRange(t(17, 30), t(20, 15)), TimeRange(t(21), t(23, 15))))
                    }
                }
                Preset.GRADUATE -> (1..7).map { i ->
                    if (i == 7) DaySchedule(i, isOff = true, studyMinutes = 6 * 60)
                    else DaySchedule(i, studyMinutes = 9 * 60,
                        windows = listOf(TimeRange(t(8), t(13)), TimeRange(t(15), t(20)), TimeRange(t(21), t(23))))
                }
            }
        }

        fun roleOf(p: Preset) = when (p) {
            Preset.STUDENT -> Role.STUDENT; Preset.UNIVERSITY -> Role.UNIVERSITY; Preset.SOLDIER_TEACHER -> Role.SOLDIER_TEACHER
            Preset.EMPLOYED -> Role.EMPLOYED; Preset.GRADUATE -> Role.GRADUATE
        }

        /** v3: the user's defaults — سرباز معلم, Konkur انسانی + فرهنگیان, ترمیم معدل (grade 12 + grade 11). All editable. */
        fun sarbazDefaults(base: UserProfile = UserProfile()): UserProfile =
            applyPreset(base, Preset.SOLDIER_TEACHER).copy(target = Target.BOTH, gpaImprovement = true, retakeGrade11 = true, studyLevel = base.studyLevel ?: StudyLevel.VERY_WEAK)

        fun applyPreset(base: UserProfile, p: Preset): UserProfile = base.copy(
            preset = p, role = roleOf(p), week = presetWeek(p),
            gpaImprovement = base.gpaImprovement || p == Preset.SOLDIER_TEACHER,
            wakeMinute = if (p == Preset.SOLDIER_TEACHER) 6 * 60 else if (p == Preset.GRADUATE) 7 * 60 else 6 * 60 + 30,
            sleepMinute = if (p == Preset.GRADUATE) 23 * 60 + 30 else 23 * 60 + 15,
            lunch = if (p == Preset.SOLDIER_TEACHER) TimeRange(14 * 60, 15 * 60) else TimeRange(13 * 60 + 30, 14 * 60 + 30),
            dinner = TimeRange(20 * 60 + 15, 21 * 60),
            holidayStudyMinutes = if (p == Preset.GRADUATE) 8 * 60 else if (p == Preset.SOLDIER_TEACHER) 10 * 60 else 7 * 60
        )
    }
}

/** Planner knobs editable from settings. */
@Serializable
data class PlanSettings(
    /** v7: prayer slots (times of the student's home city, computed offline) are kept free of study */
    val prayerSlots: Boolean = false,
    /** v7: «برای این درس فیلم می‌بینی؟» per subject id (or "sid:bookId:lessonN"): "yes" | "no" | "sometimes"; missing = not answered */
    val videoPref: Map<String, String> = emptyMap(),
    /** v7: «کتاب‌های من» section maps: "bookId:lessonN" → headings of the student's helper book with page / test ranges */
    val sectionMaps: Map<String, List<HelperSection>> = emptyMap(),
    /** v7: precise break table + short gaps inside study windows filled with light blocks */
    val v7Polish: Boolean = true,
    /** v7: owned book types («کتاب‌های من»): subjectId -> generic types owned (textbook, helper, test_book, video, flashcards, tashrihi) */
    val ownedTypes: Map<String, Set<String>> = emptyMap(),
    /** v5: progressive load curve by study level (LoadCurve); false = the full day-type budgets from day one */
    val rampUp: Boolean = true,
    /**
     * v9 «ساعت مطالعه‌ی من»: the student's own study minutes per day, 7 values Saturday-first (null = the routine
     * targets of the day types). The plan fits as many passes / reviews / tests as these minutes hold (pass 1 first).
     * With [rampUp] the first weeks start gently and reach these minutes by week [USER_RAMP_WEEKS].
     */
    val dailyMinutes: List<Int>? = null,
    /** v9: the first reading of every lesson is the floor of the plan (PassFirst); always on with [dailyMinutes] */
    val passFirst: Boolean = false,
    /** v5: weekly minutes per subject by coefficient × weakness × volume (WeeklyAllocation) steer the daily choice */
    val weeklyAllocation: Boolean = true,
    /** v5: grades 10/11/12 of a subject run as parallel streams respecting prereqs.json */
    val parallelGrades: Boolean = true,
    /** v6: the تشریحی pass ladder 100/60/40/25/15 % for Konkur subjects with a نهایی exam (one read serves both) */
    val finalLadderKonkur: Boolean = true,
    /** v6: what-if scale of the ramp minutes (PassGrowth: 1.15 = 15 % more each week); 1.0 = the real ramp */
    val loadScale: Double = 1.0,
    /** spaced review offsets in days after a lesson is first learned; 0 = same night */
    val reviewIntervals: List<Int> = listOf(0, 1, 3, 7, 14, 30, 60),
    /** v7 «تعداد مرور»: normal (عادی = REVIEW_OFFSETS_V6) | high (زیاد, default) | very_high (خیلی زیاد) */
    val reviewLevel: String = "high",
    /** wanted number of full passes over grades 10–12 (the planner fits 3–4 into the time left and warns when it cannot) */
    val passesTarget: Int = 4,
    /** null = take from methodology.json */
    val payeEndJalali: String? = null,
    val nowruzStartJalali: String? = null,
    val nowruzEndJalali: String? = null,
    val konkurDateOverrideJalali: String? = null,
    val includeTashrihi: Boolean = true,
    val weeklyMockExam: Boolean = true,
    /** subjectId -> multiplier for test counts (advisor adjusts this) */
    val testAdjust: Map<String, Double> = emptyMap(),
    /** minimum length of a reading/test block */
    val minBlockMinutes: Int = 40,
    val sameDayReview: Boolean = true,
    val weeklyReview: Boolean = true,
    /** settings schema version (2 = v2 defaults) */
    val version: Int = 2,
    /** v3: REMOVED — ignored by the engine (kept only so old saved settings still load) */
    @Deprecated("v3: institute alignment removed; ignored")
    val alignInstitute: Boolean = false,
    /** v3: REMOVED — ignored by the engine */
    @Deprecated("v3: institute mocks removed; ignored")
    val mockInstitute: String? = null,
    /** all passes over the books should be finished by this date (safety margin for an early Konkur) */
    val mainPassesEndJalali: String? = "1406/04/11",
    /** override of the test+analysis share of study time (0 = by phase: 50–70% during the year, 80–90% after نوروز) */
    val testShare: Double = 0.0,
    /* ---- v2 ---- */
    /** null = automatic (student, or ترمیم معدل) */
    val includeNahaei: Boolean? = null,
    /** official نهایی dates when published: bookId -> "1406/03/05" (the day before becomes «شب امتحان») */
    val finalExamDates: Map<String, String> = emptyMap(),
    /** v5.1: bookId -> weight of its final in the record (RetakeRules); steers the daily تشریحی slot */
    val finalWeights: Map<String, Double> = emptyMap(),
    val monthlyReview: Boolean = true,
    /** daily short drills (لغت عربی، عروض، لغت انگلیسی) */
    val dailyDrills: Boolean = true,
    /** mandatory video lessons for math & Arabic (and English for نهایی) */
    val videosRequired: Boolean = true,
    /** foundation (پیش‌نیاز) units for subjects at «از صفر» / «خیلی ضعیف» */
    val foundation: Boolean = true,
    /** weekly mini test size override (0 = by level) */
    val miniTestSize: Int = 0,
    /* ---- v3 ---- */
    /** نهایی خرداد ۱۴۰۶ window (estimate, editable); null = strategy_v4 estimate 1406/03/02 – 1406/03/31 */
    val nahaeiStartJalali: String? = null,
    val nahaeiEndJalali: String? = null,
    /** nightly homework «تکلیف شب» */
    val nightlyHomework: Boolean = true,
    /** daily تشریحی for نهایی subjects until the exams */
    val dailyTashrihi: Boolean = true,
    /** consolidation sessions: review + tests of the previous lessons before new lessons */
    val consolidation: Boolean = true,
    /** optional dead-time micro tasks (ride wait, mornings) */
    val deadTimeTasks: Boolean = true,
    /** weekly Farhangian practice (هوش و تعلیم و تربیت) following the research ramp */
    val farhangianPractice: Boolean = true,
    /* ---- v10 ---- */
    /** v10: day-budget template; "SARBAZ_TOP" = سرباز معلم 4-week ramp (420/795/1245/1560 then ~1800′/week; Nowruz and
     *  summer days ~600′) that replaces the load-curve cap. null = the v9 ramp (LoadCurve / own hours). */
    val rampProfile: String? = null,
    /** v10 (fix 2): new first-pass lessons per subject per day: school day / home, holiday or summer day */
    val maxNewLessonsSchool: Int = 1,
    val maxNewLessonsHome: Int = 3,
    /** v10 (fix 1): days between the end of a lesson's pass k and the start of its pass k+1 (per lesson, no global barrier) */
    val laterPassGapDays: Int = 7,
    /** v10 (fix 1): until the pass-1 target day ([pass1EndBeforeFinalsDays]) pass 1 keeps priority and later passes take only
     *  the time pass 1 cannot use (blocked chains, new-lesson cap); from that day a later-pass unit whose previous pass ended
     *  ≥ this many days ago goes before new pass-1 lessons (0 = never) */
    val laterPassRipeDays: Int = 21,
    /** v10: pass 1 of the Konkur subjects is paced to end by this many days before the first نهایی exam (no نهایی: before
     *  the Konkur − 60 days), so passes 2..4 get the time after it */
    val pass1EndBeforeFinalsDays: Int = 21,
    /** v10 (fix 5): ترمیم معدل phase — from this many days before the first نهایی exam to the last exam the ترمیم books
     *  lead, with a Konkur floor of max([konkurFloorMin], [konkurFloorShare] × day budget) every day */
    val nahaeiLeadDays: Int = 21,
    val konkurFloorShare: Double = 0.25,
    val konkurFloorMin: Int = 30,
    /* ---- v11 ---- */
    /** v11: pass-1-first scheduling (later passes never preempt an open pass 1 of the same subject; pass-1 pace reserved in the
     *  weekly allocation before the coefficient share; same-day «چک فوری»; R+1 / +7 guarantees; research timed split) */
    val engineV11: Boolean = false,
    /** v11: the day pass 1 of the Konkur subjects is paced to end by (Jalali); null = [pass1EndBeforeFinalsDays] rule */
    val pass1PaceEndJalali: String? = null,
    /** v11 «مباحث حذفی من»: lessons the student dropped by choice ("bookId:lessonN"). They get no Konkur reading, test or review
     *  in any pass; prerequisite chains treat them as satisfied (a warning names a lesson that hard-depends on one); a نهایی
     *  lesson keeps its نهایی preparation. The freed time goes to the other lessons. */
    val droppedLessons: Set<String> = emptySet(),
    /** v15.2 «حذف یک بخش»: sections the student dropped by choice ("bookId:lessonN:sectionIndex" — the index in the lesson's
     *  sections of books.json). Their pages leave the Konkur reading of every pass; the نهایی pages are untouched; reversible. */
    val droppedSections: Set<String> = emptySet(),
    /* ---- v13.1 (the user 2026-12-06: «۱۰۰٪ — همه‌ی درس‌ها در هر چهار دور») ---- */
    /** v13.1 FitAll: every lesson in every pass 1..[passesTarget] — the per-lesson durations are scaled to the available time
     *  (floors per activity), the pending savings are applied, passes 2..4 interleave as spaced review ([FitAll]) */
    val fitAll: Boolean = false,
    /** v13.1: the duration scale FitAll found (1.0 = standard; ≥ [FitAll.S_MIN]); kept as the next plan's starting point */
    val fitScale: Double = 1.0,
    /** v13.1 «اعمال»: extra study minutes on every study day (on top of the routine / template / own hours) */
    val extraDailyMinutes: Int = 0,
    /* ---- v13.2 (the user 2026-12-07: five passes with coverage targets, tests, reviews, mocks and نهایی all in the time budget) ---- */
    /** v13.2: every number of the capacity plan (pass targets, tests per pass, review offsets, mock slots, نهایی prep, coefficients) */
    val capacityConfig: CapacityConfig = CapacityConfig(),
    /** v13.2 (experimental, off): place the FitAll blocks by the capacity-first deadlines ([CapacityFirst]) */
    val capacityFirstBlocks: Boolean = false,
    /** v15.2: capacity-first plans give every pass-1 lesson its short reviews +1 / +3 / +7 / +21 right after the reading */
    val shortReviews: Boolean = true,
    /** v15.2: when not every Konkur lesson fits, the lowest-value lessons are the ones left out ([CapacityFirst.lessonValue]) */
    val valueOrder: Boolean = true,
    /** v15.2 (internal, set by [FitAll]): minutes of pass-1 work to leave out from the lowest-value lessons; −1 = none */
    val cfDeferMinutes: Int = -1,
    /** MyAppCfu «مدل برنامه»: [PlanStyle.id] — "auto" (the planner's own lengths), "pomodoro" 25/5, "block" 50/10, "deep" 90/20,
     *  "test_review" (each test and its analysis back to back), "light" (≈ 70% of the minutes) */
    val planStyle: String = "auto"
) {
    companion object {
        /** v10 «سرباز معلم، رتبه برتر»: the SARBAZ_TOP day template, review chain 0,1,3,7,14,30,60, pass 1 of every lesson in full (no fast-read deferral) */
        fun sarbazTop(base: PlanSettings = PlanSettings()): PlanSettings = base.copy(rampProfile = "SARBAZ_TOP", reviewLevel = "normal", passFirst = true,
            engineV11 = true, pass1PaceEndJalali = "1406/01/15", mainPassesEndJalali = null)
    }
    val v10: Boolean get() = rampProfile == "SARBAZ_TOP"
}


/** v15.1: one online class the student enters himself, e.g. 08:00–09:30 «کلاس دهم» (minutes from midnight) */
@Serializable
data class OnlineClass(val start: Int, val end: Int, val label: String = "")

/**
 * v15.1 «مدرسه غیرحضوری است (شاد)» (schools online, e.g. during an influenza closure): on a SCHOOL day (the usual
 * detection, the check-in «مدرسه داری؟» and the day overrides still decide that) the school / teaching routine is replaced by
 * the student's own class ranges — busy, no commute; the rest of the school hours and the commute become study windows.
 * Nothing is hard-coded: the ranges come from the student. [week] key = Iranian weekday 1=شنبه … 7=جمعه.
 * [untilDay] = last epoch day it applies (null = open-ended).
 */
@Serializable
data class OnlineSchool(
    val enabled: Boolean = false,
    val week: Map<Int, List<OnlineClass>> = emptyMap(),
    val untilDay: Long? = null
) {
    fun activeOn(day: Long): Boolean = enabled && (untilDay == null || day <= untilDay)
    /** the valid ranges of [day] (start < end), sorted and merged where they overlap */
    fun classesOn(day: Long): List<OnlineClass> {
        val wd = Fa.WEEK.indexOf(java.time.LocalDate.ofEpochDay(day).dayOfWeek) + 1
        val raw = week[wd].orEmpty().filter { it.end > it.start && it.start >= 0 && it.end <= 24 * 60 }.sortedBy { it.start }
        val out = mutableListOf<OnlineClass>()
        for (c in raw) { val l = out.lastOrNull(); if (l != null && c.start < l.end) out[out.size - 1] = l.copy(end = maxOf(l.end, c.end)) else out += c }
        return out
    }
    companion object {
        const val KIND = "online_class"
        /** «کلاس شاد» or «کلاس شاد · کلاس دهم» */
        fun label(c: OnlineClass) = if (c.label.isBlank()) "کلاس شاد" else "کلاس شاد · ${c.label.trim()}"
        /** routine kinds an online school day removes (the school itself and the way there / back) */
        val SCHOOL_KINDS = setOf("teaching", "busy", "commute", "prep")

        /**
         * the routine of an online school day: the school-kind items are cut out; each class is a busy [KIND] item; the freed
         * school / commute time minus the classes (and a 10′ margin after each class) becomes «مطالعه» study items (≥ 30′; a
         * shorter piece is a light micro slot). Pure; unit-tested ([OnlineSchoolTest]).
         */
        fun apply(items: List<RoutineItem>, classes: List<OnlineClass>): List<RoutineItem> {
            val school = items.filter { it.kind in SCHOOL_KINDS && it.end > it.start }
            if (school.isEmpty() && classes.isEmpty()) return items
            val rest = items - school.toSet()
            var free = mutableListOf<TimeRange>().also { acc ->
                for (r in school.map { TimeRange(it.start, it.end) }.sortedBy { it.start }) {
                    val l = acc.lastOrNull(); if (l != null && r.start <= l.end) acc[acc.size - 1] = TimeRange(l.start, maxOf(l.end, r.end)) else acc += r
                }
            }.toList()
            for (c in classes) free = free.flatMap { r -> cut(r, TimeRange(c.start, minOf(24 * 60, c.end + 10))) }
            // the freed time never runs into another routine item (meal, nap, study …)
            for (o in rest.filter { it.kind != "sleep" && it.end > it.start }) free = free.flatMap { r -> cut(r, TimeRange(o.start, o.end)) }
            val freed = free.filter { it.end - it.start >= 10 }.map { r ->
                if (r.end - r.start >= 30) RoutineItem(r.start, r.end, "study", "مطالعه", weight = "medium")
                else RoutineItem(r.start, r.end, "micro", "کار سبک", deadTime = true, weight = "light") }
            val cls = classes.map { RoutineItem(it.start, it.end, KIND, label(it)) }
            return (rest + cls + freed).sortedBy { if (it.kind == "sleep") 48 * 60 else it.start }
        }
        private fun cut(r: TimeRange, b: TimeRange): List<TimeRange> = if (b.end <= r.start || b.start >= r.end) listOf(r) else listOfNotNull(
            if (b.start > r.start) TimeRange(r.start, b.start) else null, if (b.end < r.end) TimeRange(b.end, r.end) else null)
    }
}
