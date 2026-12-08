package ir.konkur.planner.data

import ir.konkur.engine.*

/**
 * The ONLY place in the app module that calls the planning engine's API (Planner, loader, differ, advisor).
 * When the engine API changes, adapt this file; the rest of the app talks to [EngineBridge] and to plain
 * engine model types (UserProfile, PlanSettings, Portion, Level, Fa, JalaliDate, StudyData).
 */
class EngineBridge(val data: StudyData, val assessment: Assessment = Assessment.EMPTY) {
    val planner = Planner(data)

    fun konkurDay(s: PlanSettings): Long = planner.konkurDay(s.copy(konkurDateOverrideJalali = s.konkurDateOverrideJalali ?: DEFAULT_KONKUR))
    fun phaseTitle(day: Long, s: PlanSettings): String = runCatching { planner.phaseOf(day, s).title }.getOrDefault("")
    fun holiday(day: Long): String? = data.holidays[day]?.title
    fun holidays(): Map<Long, String> = data.holidays.mapValues { it.value.title }
    fun activeSubjects(p: UserProfile): List<Subject> = runCatching { planner.activeSubjects(p) }.getOrDefault(data.subjects)
    fun isFinalOnly(s: Subject, t: ir.konkur.engine.Target): Boolean = planner.isFinalOnly(s, t)

    data class Generated(
        val blocks: List<PlannedBlock>, val warnings: List<String>, val stats: PlanStats?, val konkurDay: Long,
        val activeSubjects: List<String>, val catalog: List<ItemInfo>, val messages: List<String> = emptyList(),
        /* v5: the full engine result and the input it was planned from (finals, allocation, day operations) */
        val result: PlanResult? = null, val input: PlanInput? = null
    )

    companion object {
        /** merge: the host app's weak lessons as planner «bookId:n» keys; set by KonkurApp.attach (PlannerSync.weakKeys) */
        @Volatile var hostWeakLessons: () -> Set<String> = { emptySet() }

        /** v14: conservative Konkur date, NOT official (the 1406 date is not announced) */
        const val DEFAULT_KONKUR = "1406/04/11"

        /** goal is fixed (کنکور انسانی + دفترچه‌ی فرهنگیان); سرباز معلم cycle applied to the weekly template */
        fun withApp(p: UserProfile, a: AppPrefs): UserProfile =
            Soldier.apply(p.copy(target = ir.konkur.engine.Target.BOTH), a.soldier).copy(onlineSchool = a.onlineSchool)

        fun override(o: OverrideEntity, windows: List<TimeRange>?): DayOverride =
            DayOverride(o.deltaMinutes, o.cancelled, o.totalMinutes, windows, o.dayOff)

        fun shortTitle(b: PlannedBlock): String? = b.shortTitle.ifBlank { null }
        fun shortDetail(b: PlannedBlock): String? = b.shortDetail.ifBlank { null }
    }

    /**
     * v5 input: planStartDay (ramp weeks count from it), loadHistory (finished weeks, LoadCurve.history) and the
     * personal pace from the logged minutes/pages (PaceTracker.adapt). قلم‌چی alignment stays off.
     */
    fun input(
        profile: UserProfile, settings: PlanSettings, startDay: Long, startMinute: Int,
        progress: Map<String, ItemProgress>, overrides: Map<Long, DayOverride>,
        testResults: Map<String, TestResult>, usedToday: Int,
        previous: List<PlannedBlock> = emptyList(), planStartDay: Long? = null,
        loadHistory: List<WeekLoad> = emptyList(), logs: List<StudyLog> = emptyList()
    ): PlanInput {
        // v13.1 (the user: «۱۰۰٪»): the app always solves the plan with FitAll — every lesson in every pass 1..4 with scaled
        // durations, or the extra minutes per day reported
        // v14 Phase B: the day-by-day blocks follow the capacity-first placement (passes in order, highest value first), and the
        // Konkur date defaults to the conservative, UNOFFICIAL 1406/04/11 (editable in «وقت کم و دورها»)
        val st = settings.copy(mockInstitute = null, alignInstitute = false, fitAll = true, capacityFirstBlocks = true,
            konkurDateOverrideJalali = settings.konkurDateOverrideJalali ?: DEFAULT_KONKUR)
        // merge: the host app's weak lessons (its own tests) — more time inside each lesson and a bigger share for its subject,
        // inside the student's own daily time (PlannerSync keeps [hostWeakLessons] current)
        val host = runCatching { hostWeakLessons() }.getOrDefault(emptySet())
        val prof = if (host.isEmpty()) profile else profile.copy(weakLessons = profile.weakLessons + host, hostWeakLessons = host)
        val base = PlanInput(prof, st, startDay, startMinute, progress, overrides,
            testResults = testResults, usedToday = usedToday, previous = previous, planStartDay = planStartDay, loadHistory = loadHistory)
        return runCatching { PaceTracker.adapt(base, logs) }.getOrDefault(base)
    }

    fun generate(input: PlanInput): Generated {
        val r = planner.plan(input)
        val bs = r.blocks.map { b -> if (b.shortTitle.isBlank()) runCatching { Presenter.decorate(b, data) }.getOrDefault(b) else b }
        return Generated(bs, r.messages.ifEmpty { r.warnings }.filter { Tone.isEncouraging(it) }, r.stats, r.konkurDay, r.activeSubjects, r.catalog, r.messages,
            r.copy(blocks = bs), input)
    }

    fun diff(old: List<PlannedBlock>, new: List<PlannedBlock>, today: Long, unscheduled: Int): PlanDiff =
        PlanDiffer.diff(old, new, today, unscheduled)

    fun subjectProgress(catalog: List<ItemInfo>, progress: Map<String, ItemProgress>) = ProgressCalc.subjects(catalog, progress)
    fun streak(planned: Map<Long, Int>, done: Map<Long, Int>, today: Long) = ProgressCalc.streak(planned, done, today)
    fun advise(ctx: AdvisorContext): List<Advice> = RuleBasedAdvisor().adviseSync(ctx)

    /* ---------------- mastery questionnaire -> profile ---------------- */

    /** Default length of one teaching video (minutes) when the student needs videos; long videos are real (2–3h+). */
    fun defaultVideoMinutes(subjectId: String): Int = when (subjectId) {
        "math" -> 150; "arabic" -> 120; "english" -> 100; "economy" -> 90; "literature" -> 120
        else -> 75
    }

    /**
     * Level of one questionnaire block. «از صفر» self-report always wins (the student knows nothing).
     * Otherwise strategy.json scoring: 0.7 × weighted diagnostic % + 0.3 × self-report %, capped at «ضعیف»
     * when ≥2 prerequisite questions are wrong. Fallback (no strategy data): simple heuristic.
     */
    fun levelFrom(a: MasteryAnswers, key: String? = null): Level? {
        val self = Level.of(a.selfLevel)
        if (self == Level.ZERO) return Level.ZERO
        assessment.score(key, a)?.let { r ->
            return if (self != null) Level.entries[minOf(r.level.ordinal, self.ordinal + 1)] else r.level
        }
        val scores = mutableListOf<Double>()
        self?.let { scores += it.ordinal.toDouble() }
        a.basics?.let { scores += when (it) { 0 -> 0.5; 1 -> 2.0; else -> 3.5 } }
        a.testExperience?.let { scores += when (it) { 0 -> 1.0; 1 -> 2.5; else -> 3.8 } }
        a.lastGrade?.let { g -> scores += when { g < 10 -> 0.5; g < 13 -> 1.5; g < 16 -> 2.5; g < 18 -> 3.5; else -> 4.5 } }
        a.diagnosticScore?.takeIf { a.diagnosticAnswered > 0 }?.let { s -> scores += (s * 5.0).coerceIn(0.0, 5.0) }
        if (scores.isEmpty()) return null
        val avg = scores.average()
        val v = avg * 0.6 + (scores.minOrNull() ?: avg) * 0.4
        return Level.entries[Math.round(v).toInt().coerceIn(0, Level.entries.size - 1)]
    }

    /** questionnaire keys: subject ids, plus "aruz" (merged into literature 0.4 / 0.6). */
    fun levelsFrom(answers: Map<String, MasteryAnswers>): Map<String, Level> {
        val out = HashMap<String, Level>()
        answers.forEach { (key, a) -> if (key != "aruz") levelFrom(a, assessKey(key))?.let { out[key] = it } }
        val ar = answers["aruz"]?.let { levelFrom(it, "aruz") }
        val lit = out["literature"]
        if (ar != null) out["literature"] = if (lit == null) ar else Level.entries[Math.round(ar.ordinal * 0.4 + lit.ordinal * 0.6).toInt()]
        return out
    }

    /** subject id -> assessment block key in strategy.json */
    fun assessKey(subjectId: String): String? = assessment.subjects.firstOrNull { it.subjectId == subjectId && it.key != "aruz" }?.key

    fun applyMastery(p: UserProfile, answers: Map<String, MasteryAnswers>, zeroTopics: Set<String>): UserProfile {
        val levels = p.levels.toMutableMap()
        levels.putAll(levelsFrom(answers))
        val zero = zeroTopics.toMutableSet()
        answers["aruz"]?.let { a -> levelFrom(a, "aruz")?.let { if (it.ordinal <= Level.VERY_WEAK.ordinal) zero += "aroz" else zero -= "aroz" } }
        // videos: one per lesson of the studied books for subjects that need them
        val keepManual = p.videos.filter { !it.id.startsWith("auto_") }
        val auto = mutableListOf<VideoItem>()
        val withLevels = p.copy(levels = levels, zeroTopics = zero)
        for (s in activeSubjects(withLevels)) {
            val a = answers[s.id] ?: continue
            if (a.needsVideo != true) continue
            val per = if (a.videoMinutesPerLesson > 0) a.videoMinutesPerLesson else defaultVideoMinutes(s.id)
            for (b in runCatching { planner.plannableBooks(s, withLevels) }.getOrDefault(emptyList())) for (l in b.lessons) {
                auto += VideoItem("auto_${b.id}_${l.n}", "فیلم آموزشی ${b.title} — درس ${l.n}", s.id, b.id, l.n, per)
            }
        }
        // engine placement scoring for weak lessons (bookId:lessonN) and the «از صفر» rule (combined < 15)
        val weak = runCatching {
            val ans = AssessmentAnswers(
                selfReport = answers.mapKeys { (k, _) -> if (k == "aruz") "aruz" else assessKey(k) ?: k }
                    .mapValues { (_, a) -> a.selfRaw.mapValues { e -> if (e.value % 1.0 == 0.0) e.value.toInt().toString() else e.value.toString() } },
                diagnostic = answers.values.flatMap { it.diag.entries }.associate { it.key to it.value })
            ir.konkur.engine.Assessment.evaluate(data, ans)
        }.getOrNull()
        val lv2 = withLevels.levels.toMutableMap()
        weak?.levels?.forEach { (sid, l) -> if (l == Level.ZERO && answers.containsKey(sid)) lv2[sid] = Level.ZERO }
        return withLevels.copy(levels = lv2, videos = keepManual + auto,
            weakLessons = weak?.weakLessons ?: withLevels.weakLessons,
            zeroTopics = withLevels.zeroTopics + (weak?.zeroTopics ?: emptySet()))
    }
}
