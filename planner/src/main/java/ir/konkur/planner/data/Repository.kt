package ir.konkur.planner.data

import android.content.Context
import androidx.room.withTransaction
import ir.konkur.engine.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.roundToInt

@Serializable
data class PlanMeta(
    val generatedAt: Long = 0,
    val konkurDay: Long = 0,
    val warnings: List<String> = emptyList(),
    val stats: PlanStats? = null,
    val activeSubjects: List<String> = emptyList(),
    val catalog: List<ItemInfo> = emptyList(),
    /** positive prioritisation messages (engine v3) */
    val messages: List<String> = emptyList()
)

@Serializable
data class DiagnosticQuestion(val q: String, val options: List<String>, val answer: Int)

/** What the student logs for one block (quick or detailed mode). */
data class LogInput(
    val read: String?,              // ReadStatus or null (block without reading)
    val readPct: Int? = null,       // for PARTIAL
    val pagesRead: Int? = null,     // for PARTIAL (alternative to pct)
    val test: String? = null,       // TestStatus or null
    val correct: Int? = null, val wrong: Int? = null, val blank: Int? = null,
    val note: String? = null,
    val mode: String = "quick",
    /** v58.1: درست / غلط / نزده per topic of the session ([ir.konkur.engine.TopicScores.topicsOf]); null = only the totals */
    val topics: List<TopicAnswer>? = null
)

/** v58.1: one topic's answers in a session log */
data class TopicAnswer(val topicKey: String, val correct: Int, val wrong: Int, val blank: Int)

/** Aggregates for one day (stats, calendar heat, widgets). */
data class DayAgg(
    val day: Long,
    val planned: Int,
    val done: Int,
    val actual: Int,
    val blocks: Int,
    val logged: Int,
    val missed: Int,
    val pages: Int,
    val testsPlanned: Int,
    val correct: Int, val wrong: Int, val blank: Int,
    val reviews: Int,
    val screen: Int? = null, val studyScreen: Int? = null, val pickups: Int? = null
) {
    val tests get() = correct + wrong + blank
    /** 0..1 performance (done / planned); -1 = nothing planned */
    val ratio: Double get() = if (planned <= 0) -1.0 else (done.toDouble() / planned).coerceIn(0.0, 1.2)
}

data class SubjectAgg(val subjectId: String, val planned: Int, val done: Int, val correct: Int, val wrong: Int, val blank: Int, val pages: Int) {
    val tests get() = correct + wrong + blank
    val accuracy: Double? get() = if (tests == 0) null else (correct - wrong / 3.0) / tests  // Konkur net percentage (negative marking)
}

data class Dashboard(
    val today: Long,
    val konkurDay: Long,
    val todayPlanned: Int,
    val todayDone: Int,
    val week: List<DayAgg>,
    val streak: Int,
    val bestStreak: Int,
    val subjects: List<ProgressCalc.SubjectProgress>,
    val overallPercent: Double,
    val currentPass: Int,
    val totalPasses: Int,
    val totalDoneMinutes: Int,
    val missedLast7: Int,
    val testAccuracy: Map<String, Pair<Int, Int>>,
    val warnings: List<String>
)

/** phase id of a hand-added session («جلسه‌ی دستی»); re-planning keeps these blocks */
const val CUSTOM_PHASE = "custom"
/** «روز سبک»: minutes left for the rest of today (about two short sessions) */
const val LIGHT_DAY_MINUTES = 50

class Repository(private val ctx: Context, val db: AppDatabase, val prefs: Prefs) {
    val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }
    private val mutex = Mutex()
    private val portionList = ListSerializer(Portion.serializer())
    private val creditSer = MapSerializer(String.serializer(), Double.serializer())

    private fun asset(n: String): String? = try { ctx.assets.open("data/$n").bufferedReader().use { it.readText() } } catch (e: Exception) { null }

    val data: StudyData by lazy {
        StudyDataLoader.load(asset("books.json"), asset("exam.json"), asset("holidays.json"), asset("methodology.json"),
            asset("exclusions.json"), asset("standards.json"), asset("strategy.json"),
            strategyV4Json = asset("strategy_v4.json"), strategyV5Json = asset("strategy_v5.json"),
            levelsJson = asset("levels.json"), prereqsJson = asset("prereqs.json"),
            rampupJson = asset("rampup.json"), prereqsAuditJson = asset("prereqs_audit.json"))
    }
    /** v5: ترمیم معدل rules (17 Khordad finals, coefficients, estimated dates) */
    val retake: RetakeRules by lazy { RetakeRules.parse(asset("retake_rules.json")) }
    /** v5: non-repeating daily feedback lines */
    val feedback: FeedbackPicker by lazy { FeedbackPicker.parse(asset("feedback_lines.json")) }
    /** background work (full re-plans after a day operation) */
    val bgScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + Dispatchers.Default)
    val assessment: Assessment by lazy { Assessment.parse(asset("strategy.json")) }
    val engine: EngineBridge by lazy { EngineBridge(data, assessment) }

    val diagnostic: Map<String, List<DiagnosticQuestion>> by lazy {
        try {
            val el = json.parseToJsonElement(asset("diagnostic.json") ?: return@lazy emptyMap()) as JsonObject
            val subj = el["subjects"] as? JsonObject ?: return@lazy emptyMap()
            subj.mapValues { (_, v) ->
                runCatching { json.decodeFromJsonElement(ListSerializer(DiagnosticQuestion.serializer()), v) }.getOrDefault(emptyList())
                    .filter { it.options.size >= 2 && it.answer in it.options.indices }
            }.filterValues { it.isNotEmpty() }
        } catch (e: Exception) { emptyMap() }
    }

    fun subjectTitle(id: String?): String = when (id) {
        null, "all" -> "همه درس‌ها"
        // one source of names: the host's «دروس» tab names its subjects; the planner's own data title only without a host
        else -> ir.konkur.planner.bridge.PlannerSync.hostSubjectName(ctx, id) ?: SubjectFa.name(id, data.subjectById[id]?.title?.let { Fa.text(it) })
    }

    /* ---------------- plan meta ---------------- */
    private val metaFile get() = File(ir.konkur.planner.PlannerNs.files(ctx), "plan_meta.json")
    @Volatile private var metaCache: PlanMeta? = null
    /** the plan meta when it was already read (no disk access) — for callers on the main thread */
    fun metaIfLoaded(): PlanMeta? = metaCache
    fun meta(): PlanMeta = metaCache ?: runCatching { json.decodeFromString<PlanMeta>(metaFile.readText()) }.getOrDefault(PlanMeta()).also { metaCache = it }
    private fun saveMeta(m: PlanMeta) { metaCache = m; metaFile.writeText(json.encodeToString(m)) }

    /** v15.2 (speed): decoded once per distinct JSON (the Today rows, widgets, notifications and titles decoded the same block
     *  again and again on every recomposition / render) — an access-ordered LRU of 512 entries, keyed by the JSON string itself */
    private val portionMemo = object : LinkedHashMap<String, List<Portion>>(256, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<Portion>>?) = size > 512
    }
    fun portions(b: BlockEntity): List<Portion> {
        val k = b.portionsJson
        synchronized(portionMemo) { portionMemo[k]?.let { return it } }
        val v = runCatching { json.decodeFromString(portionList, k) }.getOrDefault(emptyList())
        synchronized(portionMemo) { portionMemo[k] = v }
        return v
    }
    private fun credits(b: BlockEntity): Map<String, Double> {
        b.creditJson?.let { s -> runCatching { return json.decodeFromString(creditSer, s) } }
        val share = b.donePct / 100.0
        return if (share <= 0) emptyMap() else portions(b).associate { it.itemId to share }
    }

    fun today(): Long = LocalDate.now().toEpochDay()
    fun nowMinute(): Int = LocalTime.now().let { it.hour * 60 + it.minute }
    // MyAppCfu: one tested clock ([ir.konkur.planner.notify.SessionClock]); a minute past midnight lands on the next day's
    // wall clock (was start-of-day + minutes, which drifts by the offset change on a DST day in zones that still have one)
    fun millis(day: Long, minute: Int): Long = ir.konkur.planner.notify.SessionClock.millis(day, minute, ZoneId.systemDefault())
    fun minuteOf(ms: Long): Int = ir.konkur.planner.notify.SessionClock.minuteOf(ms, ZoneId.systemDefault())

    fun konkurDay(settings: PlanSettings): Long = meta().konkurDay.takeIf { it > 0 } ?: engine.konkurDay(settings)

    /* ---------------- generation / rebalancing ---------------- */

    data class ReplanResult(val diff: PlanDiff, val warnings: List<String>)

    /**
     * Re-plans from now on, keeping history.
     *  - blocks that ended without a mark and were never started become MISSED;
     *  - a block in progress (by clock, or started late with «شروع») is kept, and the rest of today starts
     *    after its *expected* end: minute-level drift is compensated by shifting/shrinking the rest;
     *  - real studied minutes today are subtracted from today's budget; logged test results feed analysis time.
     */
    suspend fun replan(): ReplanResult = replan(false)

    /** v10: the engine's blocks of the last full re-plan, kept only so tests can check every plan display mode shows the
     *  engine's own minute sums (V10GraphicsTest) */
    @Volatile var lastEngineBlocks: List<PlannedBlock> = emptyList(); private set

    /**
     * [fromTomorrow] = true after a day operation (pause / overrun / unfinished): today's blocks stay exactly as the engine's
     * DayFlow laid them, and the full re-plan (≈ 0.5–0.7 s) runs from tomorrow on; [moved] are the pieces DayFlow moved out of
     * today, passed as `previous` so the planner places them as «جبرانی».
     */
    suspend fun replan(fromTomorrow: Boolean, moved: List<PlannedBlock> = emptyList()): ReplanResult = withContext(Dispatchers.Default) {
        mutex.withLock {
            val settings0 = prefs.settingsNow()
            val today = today()
            val now = nowMinute()
            val nowMs = System.currentTimeMillis()
            // v7: a night «از الان» plan (01:49 …) or auto-missed copies of work planned again later today are removed, and a
            // stale night «از الان» override is forgotten, so today's list and the now-card read one fresh plan
            run {
                val prof0 = prefs.profileNow()
                val ov = db.overrides().get(today)
                if (ov != null && ir.konkur.engine.StalePlan.overrideStale(ov.startMinute, prof0.wakeMinute, ir.konkur.engine.SleepRules.bedtime(prof0)))
                    db.overrides().upsert(ov.copy(startMinute = null, windowsJson = null))
                // hand-added sessions («جلسه‌ی دستی») are the student's own and are never discarded here
                val rows = db.blocks().range(today, today).filter { it.phaseId != CUSTOM_PHASE }.map { b ->
                    val ps = portions(b)
                    ir.konkur.engine.StalePlan.Row(b.id, b.epochDay, b.start, b.end, b.status == BlockStatus.PENDING, b.actualStart != null, b.loggedAt != null,
                        ps.isNotEmpty() && ps.all { it.kind == TaskKind.MICRO || it.itemId.startsWith("gf:") }, ps.map { it.itemId }.toSet())
                }
                val gone = ir.konkur.engine.StalePlan.discard(rows, today, now, prof0.wakeMinute, ir.konkur.engine.SleepRules.bedLimit(prof0))
                if (gone.isNotEmpty()) { db.blocks().deleteIds(gone.toList()); event(Ev.REPLAN, null, gone.size, extra = "stale_removed") }
            }
            val blocks = db.blocks().all()

            val past = blocks.filter { it.status == BlockStatus.PENDING && it.actualStart == null &&
                    (it.epochDay < today || (it.epochDay == today && it.end <= now)) }
            // v7: optional light extras that passed unused are simply removed (never «missed»)
            past.filter { it.optional }.takeIf { it.isNotEmpty() }?.let { db.blocks().deleteIds(it.map { b -> b.id }) }
            // v9 checklist 11: an ended block nobody reported stays reportable until the day cutoff (midnight); after it
            // it counts as not read (MISSED → its work is planned again) but is labelled «گزارش ندادی», not «نخواندم»
            past.filter { !it.optional && it.loggedAt == null && ir.konkur.planner.notify.Unreported.pastCutoff(
                ir.konkur.planner.notify.Unreported.Row(it.id, it.epochDay, it.start, it.end, it.status, it.actualStart != null, false, false, it.title), today) }
                .forEach { db.blocks().update(it.copy(status = BlockStatus.MISSED, readStatus = null, logMode = ir.konkur.planner.notify.Unreported.MODE)) }

            // block in progress: by clock, or started with «شروع» and not yet logged
            val started = blocks.filter { it.epochDay == today && it.actualStart != null && it.status == BlockStatus.PENDING }
            val byClock = blocks.firstOrNull { it.epochDay == today && it.start <= now && it.end > now && it.status == BlockStatus.PENDING }
            val keep = if (fromTomorrow) blocks.filter { it.epochDay == today } else (started + listOfNotNull(byClock)).distinctBy { it.id }
            val expectedEnd = keep.maxOfOrNull { b ->
                val s = b.actualStart?.let { minuteOf(it) } ?: b.start
                s + b.minutes + b.breakAfter
            } ?: 0
            val startMinute = if (fromTomorrow) 0 else maxOf(now, expectedEnd).coerceAtMost(24 * 60 - 1)
            val startDay = if (fromTomorrow) today + 1 else today
            val keepIds = keep.map { it.id }.toSet()
            // hand-added sessions («جلسه‌ی دستی», [CUSTOM_PHASE]) are never replaced by a re-plan
            val oldFuture = blocks.filter {
                it.phaseId != CUSTOM_PHASE &&
                it.status == BlockStatus.PENDING && it.id !in keepIds && it.actualStart == null &&
                        (it.epochDay > today || (it.epochDay == today && it.end > now))
            }
            val usedToday = if (fromTomorrow) 0 else blocks.filter { it.epochDay == today && it.id !in keepIds && it.status != BlockStatus.PENDING && it.status != BlockStatus.MISSED }
                .sumOf { UsedMinutes.of(it.actualMinutes, it.minutes, it.donePct) } + keep.sumOf { it.minutes }
            // pending hand-added sessions reach the engine as fixed time (overridesMap → DayOverride.fixed): their
            // minutes leave the day's budget there and the generated sessions are laid around them

            val app = prefs.appNow()
            val fromMinute = if (fromTomorrow) null else db.overrides().get(today)?.startMinute
            val start2 = if (fromMinute != null) maxOf(startMinute, fromMinute) else startMinute
            val previous = blocks.filter { it.epochDay >= today - 14 && it.status != BlockStatus.DONE && it.id !in keepIds && it.phaseId != CUSTOM_PHASE }.map { it.toPlanned() } + moved
            val input = planInput(blocks, settings0, app, startDay, start2, usedToday, previous)
            val result = engine.generate(input)
            lastEngineBlocks = result.blocks

            // keep per-block notification choice for blocks that stay at (about) the same place
            val muted = oldFuture.filter { !it.notify }
            // v15.1 (A): a kept (started / running) block of today already holds its slot and its work — a fresh copy of the same
            // task on that slot (the morning «لایتنر صبح» started early at 00:38 came back at 06:20) is not inserted again
            val keptSlots = keep.filter { it.epochDay == today }.flatMap { k ->
                val items = portions(k).map { it.itemId }.toSet()
                listOfNotNull(TodayRows.Slot(k.start, k.end, items),
                    k.actualStart?.let { minuteOf(it) }?.let { a -> TodayRows.Slot(a, a + k.minutes, items) })
            }
            val freshToday = result.blocks.withIndex().filter { it.value.epochDay == today }
            val dropIdx = if (fromTomorrow || keptSlots.isEmpty()) emptySet() else TodayRows.dropFresh(keptSlots,
                freshToday.map { TodayRows.Slot(it.value.start, it.value.end, it.value.portions.map { p -> p.itemId }.toSet()) })
                .map { freshToday[it].index }.toSet()
            if (dropIdx.isNotEmpty()) event(Ev.REPLAN, null, dropIdx.size, extra = "kept_dup_dropped")
            val newBlocks = result.blocks.filterIndexed { i, _ -> i !in dropIdx }.map { pb ->
                val off = muted.any { it.epochDay == pb.epochDay && it.subjectId == pb.subjectId && it.start < pb.end && pb.start < it.end }
                pb.toEntity().copy(notify = !off)
            }
            // «دستی»: blocks of today the student arranged by hand stay as they are
            val manualToday = app.dayMode == "manual" && oldFuture.any { it.epochDay == today && it.manual }
            val removeOld = if (manualToday) oldFuture.filter { it.epochDay != today } else oldFuture
            val insertNew = if (manualToday) newBlocks.filter { it.epochDay != today } else newBlocks
            val diff = engine.diff(removeOld.map { it.toPlanned() }, result.blocks.filter { !manualToday || it.epochDay != today }, today, result.stats?.unscheduledMinutes ?: 0)
            db.swapBlocks(removeOld.map { it.id }, insertNew)
            saveMeta(PlanMeta(nowMs, result.konkurDay, Positive.filter(result.warnings), result.stats, result.activeSubjects, result.catalog, result.messages))
            runCatching { saveV5(result, input, today) }.onFailure { event(Ev.REPLAN, null, -2, extra = it.javaClass.simpleName) }
            ReplanResult(diff, Positive.filter(result.warnings) + result.messages)
        }
    }

    /**
     * v13.1 hotfix (the user 2026-12-07: «برنامه‌ی جدید نمی‌سازد»): the plan is rebuilt by itself — no button — when it is
     * missing or stale: built on an earlier day, or no session left for the rest of today AND none tomorrow.
     * Returns the reason it re-planned (null = the plan was fine). Errors are kept in [lastPlanError] for the UI.
     */
    // perf: at a cold start the warm-up thread and the open/resume repair both call this at once; a stale plan was
    // then rebuilt twice in parallel (full engine runs on two cores during the first frames). One at a time: the
    // second caller finds the fresh plan and returns at once.
    private val ensureMutex = kotlinx.coroutines.sync.Mutex()

    suspend fun ensurePlan(): String? = ensureMutex.withLock { ensurePlanLocked() }

    private suspend fun ensurePlanLocked(): String? {
        if (!prefs.profileNow().onboardingDone) return null
        val today = today(); val now = nowMinute()
        val bs = db.blocks().range(today, today + 1).filter { it.status == BlockStatus.PENDING && !it.optional }
        val left = bs.count { (it.epochDay == today && it.end > now) || it.epochDay == today + 1 }
        val genDay = meta().generatedAt.takeIf { it > 0 }?.let { java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay() }
        val reason = when {
            genDay == null -> "no_plan"
            genDay < today -> "stale"
            left == 0 -> "empty"
            else -> null
        } ?: return null
        val r = runCatching { replan() }
        lastPlanError = r.exceptionOrNull()?.let { "${it.javaClass.simpleName}: ${it.message ?: ""}".take(160) }
        event(Ev.REPLAN, null, if (r.isSuccess) 1 else -4, extra = "ensure:$reason" + (lastPlanError?.let { ":$it" } ?: ""))
        return reason
    }
    /** v13.1: the last automatic re-plan error (shown on Home instead of silence) */
    @Volatile var lastPlanError: String? = null

    /** full re-plan off the caller's coroutine (DayFlow already answered the user); errors are swallowed and logged as events */
    fun replanInBackground(fromTomorrow: Boolean, moved: List<PlannedBlock> = emptyList(), after: (suspend () -> Unit)? = null) {
        bgScope.launch {
            runCatching {
                replan(fromTomorrow, moved)
                runCatching { ir.konkur.planner.notify.AlarmScheduler.rescheduleAll(ctx); ir.konkur.planner.widget.W4.updateAll(ctx) }
                after?.invoke()
            }.onFailure { event(Ev.REPLAN, null, -1, extra = it.javaClass.simpleName) }
        }
    }

    /* ---------------- v5 engine inputs ---------------- */

    private fun enginePrefs() = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("engine_v5"), Context.MODE_PRIVATE)

    /** the day the student started (ramp weeks are 7-day chunks from it); fixed once, earliest stored block day before that */
    fun planStartDay(blocks: List<BlockEntity>): Long {
        val sp = enginePrefs()
        val stored = sp.getLong("planStart", Long.MIN_VALUE)
        if (stored != Long.MIN_VALUE) return stored
        val d = blocks.minOfOrNull { it.epochDay } ?: today()
        // v6: first run: the plan starts now (that day's ramp minutes are pro-rated to the hours left)
        sp.edit().putLong("planStart", d).apply { if (blocks.isEmpty()) putInt("freshMinute", (nowMinute() + FreshStart.LEAD_MINUTES).coerceAtMost(24 * 60 - 1)) }.apply()
        return d
    }

    /** BacklogMonitor «ShrinkLoad»: week indices marked as low weeks in the load history */
    fun markLowWeek(week: Int) { val sp = enginePrefs(); sp.edit().putStringSet("lowWeeks", (sp.getStringSet("lowWeeks", emptySet()).orEmpty() + week.toString())).apply() }
    private fun lowWeeks(): Set<Int> = enginePrefs().getStringSet("lowWeeks", emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()

    /** finished weeks for the load curve, with BacklogMonitor's low-week marks applied */
    fun loadHistory(blocks: List<BlockEntity>, logs: List<StudyLog>, planStart: Long, today: Long): List<WeekLoad> {
        val h = runCatching { LoadCurve.history(blocks.map { it.toPlanned() }, logs, planStart, today) }.getOrDefault(emptyList()).toMutableList()
        for (w in lowWeeks().sorted()) {
            if (w < h.size) h[w] = h[w].let { WeekLoad(minOf(it.completion, 0.5), 0, it.days) }
            else if (w == h.size) h += WeekLoad(0.5, 0, 7)
        }
        return h
    }

    /** one engine StudyLog per portion of every logged block (actual minutes from «شروع»/«پایان», pages, tests) */
    fun studyLogs(blocks: List<BlockEntity>): List<StudyLog> = blocks.filter { it.status != BlockStatus.PENDING }.flatMap { b ->
        val ps = portions(b)
        if (ps.isEmpty()) return@flatMap emptyList<StudyLog>()
        val totalMin = ps.sumOf { it.minutes }.coerceAtLeast(1)
        val pagesAll = readingPages(ps)
        val testsAll = plannedTests(ps).coerceAtLeast(1)
        val act = UsedMinutes.pace(b.actualMinutes, b.minutes)
        val c = b.testsCorrect ?: 0; val w = b.testsWrong ?: 0; val bl = b.testsBlank ?: 0
        val credit = credits(b)
        ps.map { p ->
            val share = p.minutes.toDouble() / totalMin
            val pPages = readingPages(listOf(p))
            val pct = ((credit[p.itemId] ?: (b.donePct / 100.0)) * 100).roundToInt().coerceIn(0, 100)
            val st = if (p.kind.isTest) (if (pct >= 98) TaskStatus.TESTED else if (pct <= 0) TaskStatus.NOT_TESTED else TaskStatus.PARTIAL)
                     else (if (pct >= 98) TaskStatus.DONE else if (pct <= 0) TaskStatus.NOT_DONE else TaskStatus.PARTIAL)
            val pagesDone = if (pPages == 0) 0 else b.pagesRead?.let { pr -> if (pagesAll > 0) (pr.toDouble() * pPages / pagesAll).roundToInt() else 0 } ?: (pPages * pct / 100)
            val tf = if (p.kind.isTest) (p.tests ?: 0).toDouble() / testsAll else 0.0
            StudyLog(b.epochDay, p.itemId, p.subjectId, p.kind, st, p.minutes, (act * share).roundToInt(), pct,
                pPages, pagesDone, if (p.kind.isTest) p.tests ?: 0 else 0, if (p.kind.isTest) ((c + w + bl) * tf).roundToInt() else 0,
                (c * tf).roundToInt(), (w * tf).roundToInt(), (bl * tf).roundToInt(),
                blockId = "${b.epochDay}-${b.start}", actualStart = b.actualStart?.let { minuteOf(it) })
        }
    }

    private suspend fun overridesMap(): Map<Long, DayOverride> = withCustomSessions(overridesMap0())

    /**
     * merge (MyAppCfu): pending hand-added sessions («جلسه‌ی دستی») from now on go to the engine as fixed time, so the
     * generated sessions are planned around them (no silent overlap) and their minutes come out of that day's budget.
     */
    private suspend fun withCustomSessions(base: Map<Long, DayOverride>): Map<Long, DayOverride> {
        val today = today(); val now = nowMinute()
        val fixed = db.blocks().range(today, today + 400)
            .filter { it.phaseId == CUSTOM_PHASE && it.status == BlockStatus.PENDING && (it.epochDay > today || it.end > now) }
            .groupBy({ it.epochDay }, { TimeRange(if (it.epochDay == today) maxOf(it.start, now) else it.start, it.end) })
        if (fixed.isEmpty()) return base
        val out = base.toMutableMap()
        for ((d, f) in fixed) out[d] = (out[d] ?: DayOverride()).copy(fixed = f.filter { it.end > it.start })
        return out
    }

    private suspend fun overridesMap0(): Map<Long, DayOverride> {
        val base = db.overrides().all().associate { it.epochDay to it.toEngine() }
        // v6: «کجا هستی؟» and the engine check-ins (day type, place, energy, budget level) kept beside the Room rows
        val extra = v6Overrides()
        if (extra.isEmpty()) return base
        return (base.keys + extra.keys).associateWith { d ->
            val b = base[d]; val e = extra[d]
            if (b == null) e!! else if (e == null) b else b.copy(dayType = e.dayType ?: b.dayType, place = e.place ?: b.place,
                energy = e.energy ?: b.energy, budgetLevel = e.budgetLevel ?: b.budgetLevel, endAt = e.endAt ?: b.endAt,
                totalMinutes = b.totalMinutes ?: e.totalMinutes, deltaMinutes = b.deltaMinutes + e.deltaMinutes, booksAway = e.booksAway ?: b.booksAway)
        }
    }

    /* ---------------- v6 ---------------- */
    private val v6Json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true; encodeDefaults = false }
    fun v6Overrides(): Map<Long, DayOverride> = runCatching {
        v6Json.decodeFromString<Map<String, DayOverride>>(enginePrefs().getString("v6_overrides", "{}") ?: "{}").mapKeys { it.key.toLong() }
    }.getOrDefault(emptyMap())
    fun saveV6Overrides(m: Map<Long, DayOverride>) {
        val keep = m.filterKeys { it >= today() - 1 }.mapValues { it.value.copy(fixed = null) }
        enginePrefs().edit().putString("v6_overrides", v6Json.encodeToString(keep.mapKeys { it.key.toString() })).apply()
    }
    /** the minute the plan (re)started on its start day: that day's ramp minutes are pro-rated */
    fun freshStartMinute(): Int? = enginePrefs().getInt("freshMinute", -1).takeIf { it >= 0 }

    /** «کجا هستی؟»: day type + place for today and the following days, then re-plan from now */
    /** v9 «کتاب‌ها پیشم نیست» from today to Friday (empty = books back) — saved with the other v6 overrides, then one replan */
    suspend fun booksAway(books: Set<String>): ReplanResult {
        val input = todayInput()
        val t = today()
        val ov = ir.konkur.engine.Whereabouts.booksAway(input, t, ir.konkur.engine.Whereabouts.weekEnd(t), books)
        val extra = v6Overrides().toMutableMap()
        for (d in t..ir.konkur.engine.Whereabouts.weekEnd(t)) extra[d] = (extra[d] ?: DayOverride()).copy(booksAway = ov[d]?.booksAway)
        saveV6Overrides(extra)
        return replan()
    }

    suspend fun whereabouts(choice: WhereChoice): ReplanResult {
        val input = todayInput()
        val ov = Whereabouts.apply(engine.planner, input, today(), choice)
        val extra = v6Overrides().toMutableMap()
        for ((d, o) in ov) if (o.place != null || o.dayType != null) extra[d] = (extra[d] ?: DayOverride()).copy(dayType = o.dayType, place = o.place)
        saveV6Overrides(extra)
        enginePrefs().edit().putLong("whereAnswered", today()).apply()
        return replan()
    }
    fun whereAnsweredToday(): Boolean = enginePrefs().getLong("whereAnswered", Long.MIN_VALUE) == today()

    /** the 5 engine check-ins (one tap): the override goes to today and the rest of today is re-planned */
    suspend fun engineCheckIn(kind: CheckInKind): String {
        val input = todayInput()
        val r = CheckIns.apply(engine.planner, input, today(), kind)
        val extra = v6Overrides().toMutableMap()
        extra[today()] = r.override
        saveV6Overrides(extra)
        replan()
        return listOf(r.message, r.tip).filter { !it.isNullOrBlank() }.joinToString(" · ")
    }

    /** «شروع از اول از همین لحظه»: plan start = today at now + 5′, ramp back to its first step; logs and backups stay */
    suspend fun freshStart(): ReplanResult {
        runCatching { autoBackup(true) }
        val now = nowMinute()
        enginePrefs().edit().putLong("planStart", today()).putInt("freshMinute", (now + FreshStart.LEAD_MINUTES).coerceAtMost(24 * 60 - 1))
            .remove("lowWeeks").apply()
        return replan()
    }

    /** v6: sessions of [day] that sit in the protected sleep / wind-down time (SleepRules) */
    suspend fun sleepIntruders(day: Long = today()): List<BlockEntity> {
        val p = prefs.profileNow()
        val limit = SleepRules.bedLimit(p)
        return db.blocks().range(day, day).filter { it.status == BlockStatus.PENDING && (it.end > limit || it.start < p.wakeMinute) }
    }
    /** v6: «یه بخش بره فردا»: today ends at bedtime − 30′ and what does not fit flows to the next days */
    suspend fun moveSleepOverflow(): ReplanResult {
        val p = prefs.profileNow()
        val limit = SleepRules.bedLimit(p)
        val bad = sleepIntruders()
        if (bad.isNotEmpty()) db.blocks().updateAll(bad.map { it.copy(manual = false) })
        val extra = v6Overrides().toMutableMap()
        extra[today()] = (extra[today()] ?: DayOverride()).copy(endAt = limit)
        saveV6Overrides(extra)
        return replan()
    }

    /** «کیف کتاب» */
    suspend fun setBookPlace(bookId: String, place: Place) {
        val p = prefs.profileNow(); prefs.setProfile(p.copy(booksTracked = true, bookPlaces = p.bookPlaces + (bookId to place)))
    }
    suspend fun setPdfBook(bookId: String, on: Boolean) {
        val p = prefs.profileNow(); prefs.setProfile(p.copy(booksTracked = true, pdfBooks = if (on) p.pdfBooks + bookId else p.pdfBooks - bookId))
    }
    suspend fun bagSuggestion(): BagSuggestion = withContext(Dispatchers.Default) {
        val input = todayInput()
        val ws = today() + ((7 - (Fa.WEEK.indexOf(java.time.LocalDate.ofEpochDay(today()).dayOfWeek) + 1)) + 1)   // next Saturday
        val blocks = db.blocks().range(ws, ws + 6).map { it.toPlanned() }
        Bag.suggest(engine.planner, data, input, ws, blocks)
    }
    suspend fun confirmBag(s: BagSuggestion) { prefs.setProfile(Bag.confirm(prefs.profileNow(), s)); replanInBackground(false) }

    /** engine daily / weekly reports and the offline advisor report */
    suspend fun dailyReport(day: Long): DailyReport = withContext(Dispatchers.Default) {
        val bs = db.blocks().range(day, day)
        Reports.daily(data, day, bs.map { it.toPlanned() }, studyLogs(bs), feedback, emptySet())
    }
    suspend fun weeklyReport(weekStart: Long): WeeklyReport = withContext(Dispatchers.Default) {
        val bs = db.blocks().range(weekStart - 7, weekStart + 6)
        Reports.weekly(engine.planner, data, todayInput(), weekStart, bs.map { it.toPlanned() }, studyLogs(bs), emptyList())
    }
    suspend fun advisorReport(): AdvisorReportData = withContext(Dispatchers.Default) {
        val all = db.blocks().range(today() - 28, today() + 120)
        val input = todayInput()
        val res = engine.planner.plan(input.copy(horizonDays = 14))
        AdvisorReport.build(engine.planner, data, input, res, today(), studyLogs(all))
    }
    suspend fun passGrowth(): PassGrowth = withContext(Dispatchers.Default) {
        // v9 (audit: a hard-coded نهایی end date): the student's own نهایی end (settings), else the latest final exam date of the plan, else strategy
        val inp = todayInput()
        PassGrowthApi.of(engine.planner, data, inp, FinalsEnd.of(inp.settings, data.v4.nahaeiEnd.toEpochDay()))
    }
    suspend fun markUnfinishedNow(id: Long) = log(id, LogInput(ReadStatus.PARTIAL, readPct = 50, test = null, mode = "quick"))

    /** settings with the نهایی dates the student sees (estimated or edited) and the retake weights (RetakeRules.applyTo) */
    fun withFinals(settings: PlanSettings, app: AppPrefs): PlanSettings {
        if (settings.includeNahaei == false || !retake.loaded) return settings
        val shown = runCatching { ir.konkur.planner.ui.screens.ExamDates.defaults(ctx, settings, this) }.getOrDefault(emptyMap()) + app.examDates
        val byBook = shown.mapNotNull { (rid, v) -> RetakeRules.BOOK_OF[rid]?.let { bid -> v.substringBefore(' ').trim().takeIf { it.isNotBlank() }?.let { bid to it } } }.toMap()
        return retake.applyTo(settings.copy(finalExamDates = settings.finalExamDates + byBook))
    }

    /** the engine input for a plan / day operation starting at [startDay] [startMinute] */
    suspend fun planInput(blocks: List<BlockEntity>, settings: PlanSettings, app: AppPrefs, startDay: Long, startMinute: Int,
                          usedToday: Int, previous: List<PlannedBlock>): PlanInput {
        val today = today()
        val progress = db.progress().all().associate { it.itemId to ItemProgress(it.done, it.completedDay) }
        val logs = studyLogs(blocks)
        val planStart = planStartDay(blocks)
        // v13.1 FitAll: the last plan's duration scale is the solver's starting point (fewer plan runs on the phone)
        val hint = runCatching { meta()?.stats?.takeIf { it.fitAll }?.fitScale }.getOrNull() ?: settings.fitScale
        return engine.input(EngineBridge.withApp(prefs.profileNow(), app), withFinals(settings.copy(fitScale = hint), app), startDay, startMinute, progress, overridesMap(),
            testResults(blocks), usedToday, previous = previous, planStartDay = planStart,
            loadHistory = loadHistory(blocks, logs, planStart, today), logs = logs).copy(freshStartMinute = freshStartMinute())
    }

    /**
     * v15.1 (B): the day's routine (school / teaching, «کلاس شاد», commute, meals, nap …) for the Today timeline rows — the
     * same planner.routine the plan is built on (check-in answers and day overrides included). Empty when it cannot be built.
     */
    suspend fun routineItems(day: Long): List<TodayRows.Busy> = withContext(Dispatchers.Default) {
        runCatching {
            val app = prefs.appNow()
            val input = engine.input(EngineBridge.withApp(prefs.profileNow(), app), prefs.settingsNow(), day, 0, emptyMap(), overridesMap(), emptyMap(), 0)
            engine.planner.routine(day, input).items.map { TodayRows.Busy(it.start, it.end, it.kind, it.label) }
        }.getOrDefault(emptyList())
    }

    /** input for today's day operations (DayFlow): today from minute 0, nothing used */
    suspend fun todayInput(blocks: List<BlockEntity>? = null): PlanInput =
        planInput(blocks ?: db.blocks().all(), prefs.settingsNow(), prefs.appNow(), today(), 0, 0, emptyList())

    suspend fun regenerate(): ReplanResult = replan()

    /** Logged test counts per test item (input for analysis-time adaptation). */
    private fun testResults(blocks: List<BlockEntity>): Map<String, TestResult> {
        val out = HashMap<String, TestResult>()
        for (b in blocks) {
            val c = b.testsCorrect ?: continue
            val w = b.testsWrong ?: 0; val bl = b.testsBlank ?: 0
            val tp = portions(b).filter { it.kind.isTest }
            if (tp.isEmpty()) continue
            val total = tp.sumOf { it.tests ?: 1 }.coerceAtLeast(1)
            for (p in tp) {
                val f = (p.tests ?: 1).toDouble() / total
                val prev = out[p.itemId] ?: TestResult(0, 0, 0)
                out[p.itemId] = TestResult(prev.correct + (c * f).roundToInt(), prev.wrong + (w * f).roundToInt(), prev.blank + (bl * f).roundToInt())
            }
        }
        return out
    }

    private fun PlannedBlock.toEntity() = BlockEntity(
        epochDay = epochDay, start = start, end = end, subjectId = subjectId, title = title,
        portionsJson = json.encodeToString(portionList, portions), breakAfter = breakAfter, phaseId = phaseId, pass = pass,
        planNote = note?.let { Positive.clean(it) }, compensation = compensation,
        shortTitle = EngineBridge.shortTitle(this), shortDetail = EngineBridge.shortDetail(this),
        splitJson = split.takeIf { it.isNotEmpty() }?.let { json.encodeToString(ListSerializer(SubStep.serializer()), it) },
        breakTip = breakTip, optional = optional
    )

    /** v7: textbook · درسنامه · تست sub-steps of a stored block */
    fun split(b: BlockEntity): List<SubStep> = b.splitJson?.let { runCatching { json.decodeFromString(ListSerializer(SubStep.serializer()), it) }.getOrNull() } ?: emptyList()

    private fun OverrideEntity.toEngine(): DayOverride = EngineBridge.override(this, windowsJson?.let {
        runCatching { json.decodeFromString(ListSerializer(TimeRange.serializer()), it) }.getOrNull() })

    /* ---------------- day modes / check-ins ---------------- */

    /** «از الان» / «شروع از ساعت…»: the rest of [day] is laid from [minute] (null = back to the normal day, «از اول روز»). */
    /** v13.1 «نه، همین الان بچین»: today from [minute] in one window that may run past bedtime (the student's choice) */
    suspend fun startDayLate(minute: Int, day: Long = today()): ReplanResult {
        val cur = db.overrides().get(day) ?: OverrideEntity(day, 0, false)
        val (a, b) = FromNow.lateWindow(minute)
        db.overrides().upsert(cur.copy(startMinute = minute, windowsJson = json.encodeToString(ListSerializer(TimeRange.serializer()), listOf(TimeRange(a, b)))))
        return replan()
    }

    suspend fun startDayAt(minute: Int?, day: Long = today()): ReplanResult {
        val cur = db.overrides().get(day) ?: OverrideEntity(day, 0, false)
        val prof = prefs.profileNow()
        val sleep = prof.sleepMinute.let { if (it < 4 * 60) 23 * 60 + 45 else it }
        val upd = if (minute == null) cur.copy(startMinute = null, windowsJson = null)
        else {
            // v6: «از الان» keeps the day's own study windows (school day: from 16:00) clipped from [minute]. A window
            // in a gap opens only when it is daytime (after waking, before sleep) and lasts at most 2 hours; at night
            // nothing is pulled into the small hours — the plan stays in the normal windows.
            if (cur.startMinute != null) db.overrides().upsert(cur.copy(startMinute = null, windowsJson = null))   // forget the last «از الان» windows
            val input = todayInput()
            val dp = ir.konkur.engine.DayPlanner(engine.planner, data)
            val natural = runCatching { dp.windowsFrom(day, input, 0, null) }.getOrDefault(emptyList())
            val night = minute < prof.wakeMinute || minute >= sleep - 10
            val out = mutableListOf<TimeRange>()
            val inside = natural.any { minute >= it.start && minute < it.end }
            if (!inside && !night) {
                val nextStart = natural.firstOrNull { it.start > minute }?.start
                val e = minOf(minute + 120, nextStart ?: (sleep - 10), sleep - 10)
                if (e - minute >= 15) out += TimeRange(minute, e)
            }
            natural.filter { it.end > minute }.forEach { out += TimeRange(maxOf(it.start, minute), it.end) }
            if (out.isEmpty() && !night) out += TimeRange(minute, maxOf(minute + 60, sleep - 10).coerceAtMost(24 * 60 - 1))
            val base = if (cur.startMinute != null) cur.copy(windowsJson = null) else cur
            if (out.isEmpty()) base.copy(startMinute = null)
            else base.copy(startMinute = minute, windowsJson = json.encodeToString(ListSerializer(TimeRange.serializer()), out.sortedBy { it.start }))
        }
        db.overrides().upsert(upd)
        return replan()
    }

    /* ---------------- folded from the old Planner app («یار فرهنگیان») ---------------- */

    /**
     * «روز سبک»: the old app's anti-panic rescue («نجات اضطراب») folded into the one planner. The rest of today becomes
     * about two short sessions (50 minutes in total); everything else moves to the next days the usual way. Uses the
     * same day override as the «چقدر وقت داری؟» check-in, so nothing is deleted and «پاک کردن» brings the day back.
     */
    suspend fun lightDay(): ReplanResult {
        val today = today()
        val used = db.blocks().range(today, today)
            .filter { it.status != BlockStatus.PENDING && it.status != BlockStatus.MISSED }
            .sumOf { UsedMinutes.of(it.actualMinutes, it.minutes, it.donePct) }
        return setDayPlan(today, null, used + LIGHT_DAY_MINUTES)
    }

    /**
     * A session the student adds by hand («جلسه‌ی دستی»): replaces the old separate «کارهای روزانه» list. It is a normal
     * block (start, notify, log, report, widgets) with phase [CUSTOM_PHASE]; re-planning keeps it and never moves it, and the
     * engine plans the generated sessions AROUND it ([DayOverride.fixed], see [withCustomSessions]) — no silent overlap.
     * Without [start] it goes after the day's last session and before bedtime; when that day is full, to the next day.
     * With [start] (e.g. «۲۵ دقیقه تمرکز» = now) it is placed exactly there. [replan] = re-lay the generated sessions around it.
     */
    suspend fun addCustomSession(title: String, minutes: Int, subjectId: String? = null, day: Long = today(), start: Int? = null,
                                 breakAfter: Int = 0, replan: Boolean = true): Long {
        val id = insertCustomSessions(listOf(CustomSpec(title, minutes, subjectId, day, start, breakAfter))).firstOrNull() ?: -1L
        if (replan && id > 0) runCatching { replan() }
        return id
    }

    data class CustomSpec(val title: String, val minutes: Int, val subjectId: String? = null, val day: Long, val start: Int? = null,
                          val breakAfter: Int = 0, val note: String? = null)

    /** inserts hand-added sessions one after another (each after the last session of its day); returns their ids */
    suspend fun insertCustomSessions(specs: List<CustomSpec>): List<Long> = withContext(Dispatchers.Default) {
        mutex.withLock {
            val prof = prefs.profileNow()
            val wake = prof.wakeMinute
            val bedLimit = ir.konkur.engine.SleepRules.bedLimit(prof).coerceAtMost(24 * 60 - 1)
            val today = today()
            val out = ArrayList<Long>()
            for (sp in specs) {
                val m = sp.minutes.coerceIn(10, 240)
                suspend fun startOn(d: Long, notBefore: Int): Int? {
                    val tail = db.blocks().range(d, d).filter { it.status != BlockStatus.MISSED }.maxOfOrNull { it.end + it.breakAfter } ?: 0
                    val st = maxOf(notBefore, tail, wake)
                    return st.takeIf { it + m <= bedLimit }
                }
                var d = maxOf(sp.day, today)
                val st: Int
                if (sp.start != null) {
                    st = sp.start.coerceIn(0, 24 * 60 - 1 - m)
                } else {
                    var s0 = startOn(d, if (d == today) nowMinute() else 0)
                    var tries = 0
                    while (s0 == null && tries < 14) { d += 1; tries++; s0 = startOn(d, 0) }
                    st = s0 ?: wake
                }
                val name = sp.title.trim().take(160).ifBlank { "جلسه‌ی دستی" }
                val b = BlockEntity(epochDay = d, start = st, end = (st + m).coerceAtMost(24 * 60 - 1), subjectId = sp.subjectId,
                    title = name, portionsJson = "[]", breakAfter = sp.breakAfter.coerceIn(0, 30),
                    phaseId = CUSTOM_PHASE, pass = 0, manual = true, shortTitle = name, planNote = sp.note)
                val id = db.blocks().insertAllIds(listOf(b)).first()
                event(Ev.REPLAN, id, m, extra = "custom_added")
                out += id
            }
            out
        }
    }

    /**
     * Pending sessions of [day] that share time with a hand-added session (title of the custom one to the other one). The
     * engine plans around hand-added sessions, so this is normally empty; it can only happen with a session already
     * started / logged, or one the student placed by hand over another — then it is said, never silent.
     */
    suspend fun customOverlaps(day: Long): List<Pair<BlockEntity, BlockEntity>> {
        val bs = db.blocks().range(day, day).filter { it.status == BlockStatus.PENDING || it.actualStart != null }
        val custom = bs.filter { it.phaseId == CUSTOM_PHASE }
        if (custom.isEmpty()) return emptyList()
        val out = ArrayList<Pair<BlockEntity, BlockEntity>>()
        for (c in custom) for (o in bs) {
            if (o.id == c.id || (o.phaseId == CUSTOM_PHASE && o.id < c.id)) continue
            if (c.start < o.end && o.start < c.end) out += c to o
        }
        return out
    }

    /** check-in answers: custom windows and/or total minutes for one day */
    suspend fun setDayPlan(day: Long, windows: List<TimeRange>?, totalMinutes: Int?): ReplanResult {
        val cur = db.overrides().get(day) ?: OverrideEntity(day, 0, false)
        db.overrides().upsert(cur.copy(totalMinutes = totalMinutes, dayOff = if (windows != null) true else cur.dayOff, school = if (windows != null) false else cur.school,
            windowsJson = windows?.let { json.encodeToString(ListSerializer(TimeRange.serializer()), it) } ?: cur.windowsJson))
        return replan()
    }
    suspend fun clearDayPlan(day: Long): ReplanResult {
        val cur = db.overrides().get(day) ?: return replan()
        db.overrides().upsert(cur.copy(totalMinutes = null, windowsJson = null, dayOff = null, school = null))
        return replan()
    }

    /** «دستی»: new order and lengths for the remaining blocks of a day; re-timed back to back with their breaks. */
    suspend fun arrangeDay(day: Long, order: List<Long>, minutes: Map<Long, Int>) = withContext(Dispatchers.Default) {
        mutex.withLock {
            val bs = db.blocks().range(day, day).associateBy { it.id }
            val list = order.mapNotNull { bs[it] }
            if (list.isEmpty()) return@withLock
            var t = list.minOf { it.start }
            val upd = list.map { b ->
                val m = (minutes[b.id] ?: b.minutes).coerceIn(10, 240)
                val nb = b.copy(start = t, end = (t + m).coerceAtMost(24 * 60 - 1), manual = true)
                t = nb.end + b.breakAfter
                nb
            }
            db.blocks().updateAll(upd)
        }
    }

    private fun BlockEntity.toPlanned() = PlannedBlock(epochDay, start, end, subjectId, title, portions(this), breakAfter, phaseId, pass,
        optional = optional, shortTitle = shortTitle ?: "", shortDetail = shortDetail ?: "", breakTip = breakTip, split = split(this))
    fun plannedOf(b: BlockEntity): PlannedBlock = b.toPlanned()

    /* ---------------- start / logging ---------------- */

    /** «شروع»: records the real start time. Returns minutes of delay vs the plan (negative = early). */
    suspend fun startBlock(id: Long): Int = withContext(Dispatchers.Default) {
        mutex.withLock {
            val b = db.blocks().byId(id) ?: return@withLock 0
            val now = System.currentTimeMillis()
            db.blocks().update(b.copy(actualStart = now, actualEnd = null))
            event(Ev.START, id)
            ((now - millis(b.epochDay, b.start)) / 60_000L).toInt()
        }
    }

    suspend fun stopBlock(id: Long) = withContext(Dispatchers.Default) {
        mutex.withLock {
            val b = db.blocks().byId(id) ?: return@withLock
            db.blocks().update(b.copy(actualEnd = System.currentTimeMillis()))
            event(Ev.STOP, id)
        }
    }

    /** records one event; never throws (logging must not break an action) */
    suspend fun event(type: String, blockId: Long? = null, value: Int? = null, source: String = "app", extra: String? = null) {
        runCatching {
            val now = System.currentTimeMillis()
            db.events().insert(EventEntity(0, now, Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay(), blockId, type, value, source, extra))
        }
    }

    suspend fun setDayLog(day: Long, f: (DayLogEntity) -> DayLogEntity) {
        val cur = db.events().day(day) ?: DayLogEntity(day)
        db.events().upsertDay(f(cur).copy(updatedAt = System.currentTimeMillis()))
    }

    /* ---------------- v5 day operations (engine DayFlow) ---------------- */

    data class DayOpResult(val messages: List<String>, val moved: Int, val pause: PauseState? = null, val newEnd: Int? = null)

    /**
     * Writes a DayFlow reflow back to today's stored blocks: re-timed blocks are updated, a remainder (id «…-p» / «…-r») becomes
     * a new block, blocks moved or dropped out of today are removed (the background full re-plan places the moved work from
     * tomorrow on as «جبرانی»; nothing is lost because their progress is not credited). Blocks already started or logged are
     * never removed. [keepTimes] = ids whose own start/end must stay as stored.
     */
    private suspend fun applyReflow(day: Long, stored: List<BlockEntity>, r: DayReflow, keepTimes: Set<String> = emptySet()): List<PlannedBlock> {
        val byId = stored.associateBy { "${it.epochDay}-${it.start}" }
        val outIds = r.blocks.map { it.id }.toSet()
        for (nb in r.blocks) {
            val e = byId[nb.id]
            if (e != null) {
                if (nb.id in keepTimes) continue
                if (e.start != nb.start || e.end != nb.end || e.breakAfter != nb.breakAfter)
                    db.blocks().update(e.copy(start = nb.start, end = nb.end, breakAfter = nb.breakAfter))
            } else if (nb.epochDay == day) {
                db.blocks().insertAll(listOf(nb.toEntity()))
            }
        }
        val movedOut = stored.filter { e -> e.epochDay == day && "${e.epochDay}-${e.start}" !in outIds &&
            e.status == BlockStatus.PENDING && e.actualStart == null && e.phaseId != CUSTOM_PHASE }
        db.blocks().deleteIds(movedOut.map { it.id })
        val movedIds = r.moved.filter { it.toDay != day }.map { it.blockId }.toSet()
        return movedOut.map { it.toPlanned() }.filter { it.id in movedIds } +
            r.moved.filter { it.toDay != day && it.blockId !in byId.keys && it.portions.isNotEmpty() }.map { m ->
                PlannedBlock(day, 0, m.minutes, m.portions.first().subjectId, m.title, m.portions, 0, "", m.portions.first().pass, id = m.blockId) }
    }

    /**
     * «هنوز تموم نکردم»: the block runs [minutes] longer; engine DayFlow.extendBlock re-lays the rest of today (breaks ≥ 5′,
     * optional work first, then the least valuable blocks move to the catch-up day). Returns the new end minute.
     */
    suspend fun extendBlock(id: Long, minutes: Int): Int = extendBlockV5(id, minutes).newEnd ?: 0

    suspend fun extendBlockV5(id: Long, minutes: Int): DayOpResult {
        val moved: List<PlannedBlock>
        val res = withContext(Dispatchers.Default) {
            mutex.withLock {
                val b = db.blocks().byId(id) ?: return@withLock null
                val m = minutes.coerceIn(1, 180)
                val stored = db.blocks().range(b.epochDay, b.epochDay)
                val input = todayInput()
                val r = DayFlow.extendBlock(engine.planner, input, b.epochDay, stored.map { it.toPlanned() }, "${b.epochDay}-${b.start}", m)
                val mv = applyReflow(b.epochDay, stored, r)
                db.blocks().byId(id)?.let { db.blocks().update(it.copy(actualEnd = null)) }
                event(Ev.EXTEND, id, m)
                mv to DayOpResult(r.messages, r.moved.count { it.toDay != b.epochDay }, newEnd = r.blocks.firstOrNull { it.id == "${b.epochDay}-${b.start}" }?.end ?: (b.end + m))
            }
        } ?: return DayOpResult(emptyList(), 0)
        moved = res.first
        replanInBackground(true, moved)
        return res.second
    }

    /** a block of today logged as partly done: the rest of the lesson goes to the next slot today or to the catch-up day */
    private suspend fun reflowUnfinished(b: BlockEntity, pct: Int): List<PlannedBlock>? {
        if (b.epochDay != today() || pct !in 10..95) return null
        val stored = db.blocks().range(b.epochDay, b.epochDay)
        val input = todayInput()
        val now = maxOf(nowMinute(), b.end)
        val bid = "${b.epochDay}-${b.start}"
        val r = DayFlow.markUnfinished(engine.planner, input, b.epochDay, now, stored.map { it.toPlanned() }, bid, pct / 100.0, input.progress, input.testResults)
        // progress was already credited by log(); only the re-timing and the remainder are taken from the engine
        return applyReflow(b.epochDay, stored, r, keepTimes = setOf(bid))
    }

    /** «توقف برنامه» through engine DayFlow.pausePlan; [prev] = the running pause when it is extended */
    suspend fun pausePlanV5(minutes: Int, prev: PauseState?): DayOpResult {
        val res = withContext(Dispatchers.Default) {
            mutex.withLock {
                val today = today(); val now = nowMinute(); val nowMs = System.currentTimeMillis()
                val stored0 = db.blocks().range(today, today)
                // the block in progress is cut at «now» and stays loggable
                stored0.firstOrNull { it.status == BlockStatus.PENDING && it.actualStart != null && it.actualEnd == null }?.let {
                    db.blocks().update(it.copy(actualEnd = nowMs))
                }
                val stored = db.blocks().range(today, today)
                val r = DayFlow.pausePlan(engine.planner, todayInput(), today, stored.map { it.toPlanned() }, now, minutes, null, prev)
                val mv = applyReflow(today, stored, r)
                // a later full re-plan keeps the pause: today starts again when it ends
                val cur = db.overrides().get(today) ?: OverrideEntity(today, 0, false)
                db.overrides().upsert(cur.copy(startMinute = (now + minutes).coerceAtMost(24 * 60 - 1)))
                mv to DayOpResult(r.messages, r.moved.count { it.toDay != today }, r.pause)
            }
        }
        replanInBackground(true, res.first)
        return res.second
    }

    /** «ادامه از همین حالا» through engine DayFlow.resumePlan */
    suspend fun resumePlanV5(p: PauseState?): DayOpResult {
        val res = withContext(Dispatchers.Default) {
            mutex.withLock {
                val today = today(); val now = nowMinute()
                db.overrides().get(today)?.let { db.overrides().upsert(it.copy(startMinute = null)) }
                if (p == null || p.day != today) return@withLock emptyList<PlannedBlock>() to DayOpResult(emptyList(), 0)
                val stored = db.blocks().range(today, today)
                val r = DayFlow.resumePlan(engine.planner, todayInput(), today, stored.map { it.toPlanned() }, now, p)
                val mv = applyReflow(today, stored, r)
                mv to DayOpResult(r.messages, r.moved.count { it.toDay != today })
            }
        }
        replanInBackground(true, res.first)
        return res.second
    }

    /* ---------------- v5 summaries: allocation, finals, passes ---------------- */

    private val v5File get() = File(ir.konkur.planner.PlannerNs.files(ctx), "plan_v5.json")
    @Volatile private var v5Cache: V5Summary? = null
    fun v5Summary(): V5Summary? = v5Cache ?: runCatching { json.decodeFromString<V5Summary>(v5File.readText()) }.getOrNull()?.also { v5Cache = it }

    private fun saveV5(result: EngineBridge.Generated, input: PlanInput, today: Long) {
        val r = result.result ?: return
        // the full plan includes today's kept blocks only when re-planned from today; finals/passes read the stored future too
        val alloc = r.allocations.firstOrNull { today in it.weekStart until it.weekStart + 7 } ?: r.allocations.firstOrNull()
        val tash = runCatching { TashrihiSchedule.of(r, data, input.settings, retake) }.getOrDefault(emptyList())
        val passes = runCatching { PassReport.of(r, data, input.settings.nahaeiEndJalali?.let { JalaliDate.parseOrNull(it)?.toEpochDay() }
            ?: FinalsEnd.of(input.settings, data.v4.nahaeiEnd.toEpochDay()), input.progress) }.getOrDefault(emptyList())
        val load = runCatching { Load.week(engine.planner, data, input, today) }.getOrNull()
        val feas = runCatching { ir.konkur.engine.Feasibility.of(engine.planner, input, r) }.getOrNull()?.let { f ->
            V5Feas(f.contentMinutes, f.capacityMinutes, f.daysLeft, f.passesFit, f.realisticPasses, f.perDayForOnePass, f.perDayNow, f.fullLessons, f.skimLessons,
                f.lines.map { Titles.unparen(it) }) }
        val sum = V5Summary(
            generatedAt = System.currentTimeMillis(),
            weekStart = alloc?.weekStart ?: today, weekBudget = alloc?.budgetMinutes ?: 0,
            allocation = alloc?.rows.orEmpty().map { V5Alloc(it.subjectId, Titles.unparen(it.title), it.coefficient, it.gap, it.pages, it.difficulty, it.importance, it.share, it.minutes, it.weight) },
            finals = tash.map { t -> V5Final(t.bookId, Titles.unparen(t.title), t.examDay, t.weight, t.minutes, t.items.size, t.items.count { it.mock }, Titles.unparen(t.hoursLine),
                t.items.take(80).map { V5FinalItem(it.day, it.start, it.minutes, it.lessons, Titles.unparen(it.title), it.mock) }) },
            passes = passes.map { V5Pass(it.subjectId, Titles.unparen(it.title), it.passesByFinals, it.passesByKonkur, it.pass1PercentByFinals, it.weight, Titles.unparen(it.line)) },
            weights = retake.subjects.filter { it.bookId != null }.associate { it.bookId!! to it.coefficient },
            loadLine = load?.line?.let { Titles.unparen(it) }, formula = WeeklyAllocation.FORMULA_FA,
            feasibility = feas,
            calc = r.breakdown?.let { V9CalcSum.of(it) }
        )
        v5Cache = sum
        v5File.writeText(json.encodeToString(sum))
    }

    suspend fun setNotify(id: Long, on: Boolean) = withContext(Dispatchers.Default) {
        mutex.withLock { db.blocks().byId(id)?.let { db.blocks().update(it.copy(notify = on)) } }
    }

    fun readingPages(ps: List<Portion>): Int = ps.filter { !it.kind.isTest && (it.pages.isNotEmpty() || it.pageFrom != null) }
        .sumOf { if (it.pages.isNotEmpty()) it.pages.size else ((it.pageTo ?: it.pageFrom!!) - it.pageFrom!! + 1).coerceAtLeast(1) }
    fun plannedTests(ps: List<Portion>): Int = ps.filter { it.kind.isTest }.sumOf { it.tests ?: 0 }

    /**
     * Logs a block. Reading portions are credited by the reading result, test portions by the test result,
     * other portions (review, analysis, video...) by the reading result. Credits are applied as a delta to what
     * this block credited before, so changing a log is safe.
     */
    suspend fun log(id: Long, inp: LogInput) = withContext(Dispatchers.Default) {
        mutex.withLock {
            val b = db.blocks().byId(id) ?: return@withLock
            event(Ev.LOG, id, inp.readPct, extra = "${inp.read}|${inp.test}|p${inp.pagesRead ?: ""}|c${inp.correct ?: ""}|w${inp.wrong ?: ""}|b${inp.blank ?: ""}|${inp.mode}")
            val ps = portions(b)
            val pages = readingPages(ps)
            val readShare: Double = when (inp.read) {
                ReadStatus.FULL -> 1.0
                ReadStatus.NONE -> 0.0
                ReadStatus.PARTIAL -> when {
                    inp.pagesRead != null && pages > 0 -> (inp.pagesRead.toDouble() / pages).coerceIn(0.05, 0.95)
                    inp.readPct != null -> (inp.readPct / 100.0).coerceIn(0.05, 0.95)
                    else -> 0.5
                }
                else -> if (inp.test == TestStatus.DONE) 1.0 else if (inp.test == TestStatus.NOT) 0.0 else 1.0
            }
            val testShare: Double = when (inp.test) { TestStatus.DONE -> 1.0; TestStatus.NOT -> 0.0; else -> readShare }
            val newCredit = ps.associate { it.itemId to if (it.kind.isTest) testShare else readShare }
            val oldCredit = credits(b)
            val prog = db.progress().all().associate { it.itemId to it }.toMutableMap()
            val changed = mutableListOf<ProgressEntity>()
            // v11 (gz audit): the delta credit lives in the engine (ProgressCredit, JUnit V11AppLogicTest) — «done» twice counts once
            val upd = ir.konkur.engine.ProgressCredit.apply(prog.mapValues { it.value.done }, ps.map { ir.konkur.engine.ProgressCredit.Item(it.itemId, it.fraction) }, oldCredit, newCredit)
            for ((itemId, nd) in upd) {
                val cur = prog[itemId]
                val e = ProgressEntity(itemId, nd, if (nd >= 1.0) (cur?.completedDay ?: b.epochDay) else null)
                prog[itemId] = e; changed += e
            }
            if (changed.isNotEmpty()) db.progress().upsertAll(changed)
            val totalMin = ps.sumOf { it.minutes }.coerceAtLeast(1)
            // a hand-added session has no book portions: its share is simply the reported share
            val pct = if (ps.isEmpty()) (readShare * 100).roundToInt().coerceIn(0, 100)
                else (ps.sumOf { it.minutes * (newCredit[it.itemId] ?: 0.0) } / totalMin * 100).roundToInt().coerceIn(0, 100)
            val status = when { pct >= 98 -> BlockStatus.DONE; pct <= 0 -> BlockStatus.MISSED; else -> BlockStatus.PARTIAL }
            val now = System.currentTimeMillis()
            val total = listOfNotNull(inp.correct, inp.wrong, inp.blank).sum().takeIf { inp.correct != null || inp.wrong != null || inp.blank != null }
            db.blocks().update(b.copy(
                status = status, donePct = pct,
                readStatus = inp.read, pagesRead = inp.pagesRead ?: inp.readPct?.let { if (pages > 0) (pages * it / 100) else null },
                testStatus = inp.test,
                testsCorrect = inp.correct ?: b.testsCorrect, testsWrong = inp.wrong ?: b.testsWrong, testsBlank = inp.blank ?: b.testsBlank,
                testsTotal = total ?: b.testsTotal,
                note = inp.note ?: b.note,
                actualEnd = b.actualEnd ?: if (b.actualStart != null) now else null,
                loggedAt = now, logMode = inp.mode,
                creditJson = json.encodeToString(creditSer, newCredit)
            ))
            if (status == BlockStatus.PARTIAL && b.phaseId != CUSTOM_PHASE) runCatching { reflowUnfinished(b, pct) }.getOrNull()?.let { mv -> replanInBackground(true, mv) }
            // v58.1: the test result per topic (one lesson each), not one number for the whole session
            runCatching { saveTopicResults(b, ps, inp, now) }
        }
        // v58.1: weak lessons from these results join the weak-lesson share; re-plan when the set changed
        if (runCatching { TopicWeak.refresh(ctx, db, today()) }.getOrDefault(false)) replanInBackground(false)
        // merge (MyAppCfu): the same log is written back to the app's lesson progress / test results (one source of truth)
        runCatching { ir.konkur.planner.bridge.PlannerSync.onPlannerLogged(ctx, id, inp) }
    }

    /**
     * v58.1: the topic rows of a logged session. «تست نزدم» clears the session's rows; answers per topic replace them; a session
     * with a single topic gets one row from its totals; totals of a session with several topics add no rows (they cannot say
     * which lesson went wrong). Only this session's rows are ever replaced.
     */
    private suspend fun saveTopicResults(b: BlockEntity, ps: List<Portion>, inp: LogInput, now: Long) {
        val topics = TopicScores.topicsOf(ps)
        if (topics.isEmpty()) return
        val rows: List<TopicResultEntity>? = when {
            inp.test == TestStatus.NOT -> emptyList()
            !inp.topics.isNullOrEmpty() -> inp.topics.mapNotNull { a ->
                val t = topics.firstOrNull { it.key == a.topicKey } ?: return@mapNotNull null
                if (a.correct + a.wrong + a.blank <= 0) null
                else TopicResultEntity(0, b.id, b.epochDay, t.key, t.weakKey, t.title, a.correct.coerceAtLeast(0), a.wrong.coerceAtLeast(0), a.blank.coerceAtLeast(0), now)
            }
            topics.size == 1 && (inp.correct != null || inp.wrong != null || inp.blank != null) -> {
                val t = topics[0]
                val c = inp.correct ?: 0; val w = inp.wrong ?: 0; val bl = inp.blank ?: 0
                if (c + w + bl <= 0) emptyList() else listOf(TopicResultEntity(0, b.id, b.epochDay, t.key, t.weakKey, t.title, c, w, bl, now))
            }
            else -> null
        }
        if (rows == null) return
        db.withTransaction {
            db.topicResults().deleteForBlock(b.id)
            if (rows.isNotEmpty()) db.topicResults().insertAll(rows)
        }
    }

    /** v58.1: the topics of a session that has tests (for the per-topic log) */
    fun testTopics(b: BlockEntity): List<TopicScores.Topic> = runCatching { TopicScores.topicsOf(portions(b)) }.getOrDefault(emptyList())

    /** v58.1: the per-topic rows already logged for a session */
    suspend fun topicResultsOf(blockId: Long): List<TopicResultEntity> = runCatching { db.topicResults().forBlock(blockId) }.getOrDefault(emptyList())

    /**
     * v58.1 (untick «تمام شد» in the app): a session the host sync closed goes back to «not done» — only while it still carries
     * that sync log ([ir.konkur.planner.bridge.HostUndo.mayReopen]); a session the student logged or started since stays as
     * it is. Progress rows are put back by the caller from its own record. true when the session was reopened.
     */
    suspend fun reopenHostClosed(id: Long, loggedAt: Long?, syncMode: String): Boolean = withContext(Dispatchers.Default) {
        val ok = mutex.withLock {
            val b = db.blocks().byId(id) ?: return@withLock false
            if (b.actualStart != null) return@withLock false
            if (!ir.konkur.planner.bridge.HostUndo.mayReopen(ir.konkur.planner.bridge.HostUndo.BlockMark(id, loggedAt), b.logMode, b.loggedAt, syncMode)) return@withLock false
            db.blocks().update(b.copy(status = BlockStatus.PENDING, donePct = 0, readStatus = null, pagesRead = null, testStatus = null,
                loggedAt = null, logMode = null, creditJson = null, actualEnd = null))
            true
        }
        if (ok) event("host_sync_reopen", id, source = "host")
        ok
    }

    /* ---------------- v9 rows 43–45 (seams in V9Day.kt; engine APIs wired there when they land) ---------------- */

    /** the share of the block a log claims (1.0 «خواندم», readPct for «ناقص», 0 «نخواندم») */
    fun claimedShare(b: BlockEntity, inp: LogInput): Double {
        val pages = readingPages(portions(b))
        return when (inp.read) {
            ReadStatus.FULL -> 1.0
            ReadStatus.NONE -> 0.0
            ReadStatus.PARTIAL -> when {
                inp.pagesRead != null && pages > 0 -> inp.pagesRead.toDouble() / pages
                inp.readPct != null -> inp.readPct / 100.0
                else -> 0.5
            }.coerceIn(0.0, 1.0)
            else -> if (inp.test == TestStatus.NOT) 0.0 else 1.0
        }
    }

    /** row 43: how long ago did block [b] really start (focus timer / «شروع», start notification, planned start) */
    fun elapsedOf(b: BlockEntity, nowMs: Long = System.currentTimeMillis()): Pair<Int, String> {
        val st = BlockClock.start(b.actualStart, BlockClock.posted(ctx, b.id), millis(b.epochDay, b.start))
        return BlockClock.elapsedMin(st.ms, nowMs) to st.source
    }

    /**
     * row 43: every «خواندم» / «ناقص» (notification, Home, log sheet, day-end) goes through the anti-cheat gate. A claim
     * the elapsed time does not allow is NOT counted: the block stays open, a «ثبت مشکوک» mark waits for the real
     * minutes. Returns the verdict when suspicious, null when the log was saved.
     */
    suspend fun logChecked(id: Long, inp: LogInput, source: String = "app", nowMs: Long = System.currentTimeMillis()): ReportGate.Verdict? {
        val b = db.blocks().byId(id) ?: return null
        val (el, from) = elapsedOf(b, nowMs)
        val v = ReportGate.evaluate(b.minutes, el, claimedShare(b, inp))
        if (v.suspicious) {
            SuspectStore.put(ctx, SuspectStore.Mark(id, b.epochDay, b.minutes, el, nowMs, "$source/$from", claimedShare(b, inp)))
            event("suspect", id, el, source, "${b.minutes}|$from|${inp.read}")
            return v
        }
        // between 25 % and 70 % of the planned time: proportional credit (engine ReportCheck.Partial), never the full claim
        val claimed = claimedShare(b, inp)
        val inp2 = if (v.credit < claimed - 0.001 && v.credit > 0.0)
            inp.copy(read = if (portions(b).any { !it.kind.isTest }) ReadStatus.PARTIAL else inp.read, readPct = (v.credit * 100).roundToInt().coerceIn(5, 95), pagesRead = null,
                test = if (inp.test == TestStatus.DONE) null else inp.test)
        else inp
        if (inp2 !== inp) event("elapsed_partial", id, el, source, "${b.minutes}|$from")
        log(id, inp2)
        if (SuspectStore.open(ctx, id) != null) SuspectStore.resolve(ctx, id)
        return null
    }

    /** row 43: the «ثبت مشکوک» sheet's answer: real minutes → full (≥ 70 % of planned) or proportional credit */
    suspend fun answerSuspect(id: Long, realMin: Int, nowMs: Long = System.currentTimeMillis()) {
        val b = db.blocks().byId(id) ?: return
        val (el, _) = elapsedOf(b, nowMs)
        val share = ReportGate.shareForMinutes(realMin, b.minutes, el)
        val hasTests = portions(b).any { it.kind.isTest }
        val hasReading = portions(b).any { !it.kind.isTest }
        val pct = (share * 100).roundToInt()
        val inp = when {
            share >= 1.0 -> LogInput(if (hasReading) ReadStatus.FULL else null, test = if (hasTests) TestStatus.DONE else null, mode = "quick")
            pct <= 0 -> LogInput(if (hasReading) ReadStatus.NONE else null, test = if (hasTests) TestStatus.NOT else null, mode = "quick")
            else -> LogInput(ReadStatus.PARTIAL, readPct = pct.coerceIn(5, 95), test = null, mode = "quick")
        }
        event("suspect_answer", id, realMin, "app", "$el")
        log(id, inp)
        SuspectStore.resolve(ctx, id)
    }

    /** rows 42 / 44: today's items for [DayTime] */
    suspend fun dayItems(day: Long = today()): List<DayTime.Item> = db.blocks().range(day, day).map {
        DayTime.Item(it.start, it.end, it.status == BlockStatus.PENDING, it.actualStart != null, Titles.block(this, it))
    }

    /** row 44: bedtime (minute of day) from the profile, the engine's own rule (never later than 23:59, ≥ 7 h sleep) */
    suspend fun bedMinute(): Int = ir.konkur.engine.SleepRules.bedtime(prefs.profileNow())

    /**
     * row 45: «از الان شروع کردم» — today is re-planned from exactly [nowMin] until bedtime (the rest shifts / compresses,
     * priorities kept, honest shortfall in the plan's lines) and the first block starts now (its real start = now).
     * Engine: DayTime.replanFrom(planner, input, current, logs, day, now, done, bed) — today's not-started pending blocks
     * from now on are replaced by its layout (logged / started / past blocks stay untouched), the work that no longer
     * fits ([DayTime.Replan.pushed]) goes to the next days through the fromTomorrow re-plan, and the engine's honest
     * lines are returned with the warnings. If the engine call fails the old «از الان» path ([startDayAt]) runs.
     */
    suspend fun replanFrom(nowMin: Int = nowMinute()): ReplanResult {
        val day = today()
        val eng = runCatching { replanFromEngine(day, nowMin) }.onFailure { event(Ev.REPLAN, null, -3, extra = "replanFrom:" + it.javaClass.simpleName) }.getOrNull()
        var r = eng ?: startDayAt(nowMin)
        // v14.1 (the user 23:39 «میگم از الان بچین نمیچینه»): never end with an empty rest of today when there is time left.
        // 1) the normal windows from now; 2) still nothing → one window from now (the student asked for it).
        fun leftCount(bs: List<BlockEntity>) = bs.count { !it.optional && it.status == BlockStatus.PENDING && it.end > nowMin }
        if (leftCount(db.blocks().range(day, day)) == 0 && eng != null) r = startDayAt(nowMin)
        if (leftCount(db.blocks().range(day, day)) == 0) r = startDayLate(nowMin, day)
        db.blocks().range(day, day).filter { it.status == BlockStatus.PENDING && it.end > nowMin }.minByOrNull { it.start }?.let { first ->
            if (first.start <= nowMin + 5 && first.actualStart == null) startBlock(first.id)
        }
        event("from_now", null, nowMin)
        return r
    }

    /** row 45: the engine part of [replanFrom]; null when the engine returned nothing for today */
    private suspend fun replanFromEngine(day: Long, nowMin: Int): ReplanResult? {
        val r = withContext(Dispatchers.Default) {
            mutex.withLock {
                val all = db.blocks().all()
                val stored = all.filter { it.epochDay == day }
                val done = stored.filter { it.status != BlockStatus.PENDING || it.loggedAt != null }.map { "${it.epochDay}-${it.start}" }.toSet()
                val input = todayInput(all).copy(previous = all.filter { it.phaseId != CUSTOM_PHASE }.map { it.toPlanned() })
                val bed = ir.konkur.engine.SleepRules.bedtime(prefs.profileNow())
                val rp = ir.konkur.engine.DayTime.replanFrom(engine.planner, input, null, studyLogs(all), day, nowMin, done, bed)
                val fresh = rp.blocks.filter { it.epochDay == day && it.id !in done && it.end > nowMin }
                // v14.1: the engine placed nothing for the rest of today → keep today's sessions (they were deleted before
                // when only «pushed» work came back, which emptied the day) and let the fallback in [replanFrom] lay it
                if (fresh.none { !it.optional }) return@withLock null
                // replace today's untouched future blocks by the engine's layout
                // a hand-added session («جلسه‌ی دستی») stays; the engine already planned around it (DayOverride.fixed)
                val gone = stored.filter { it.status == BlockStatus.PENDING && it.loggedAt == null && it.actualStart == null && it.end > nowMin && it.phaseId != CUSTOM_PHASE }
                db.blocks().deleteIds(gone.map { it.id })
                db.blocks().insertAll(fresh.map { it.toEntity() })
                val cur = db.overrides().get(day) ?: OverrideEntity(day, 0, false)
                db.overrides().upsert(cur.copy(startMinute = nowMin, windowsJson = null))
                rp
            }
        } ?: return null
        val res = replan(true, r.pushed)
        return res.copy(warnings = r.lines + res.warnings)
    }

    /** "I lost N minutes" (negative), "I have extra" (positive) or cancel today. */
    suspend fun adjustToday(deltaMinutes: Int = 0, cancel: Boolean = false): ReplanResult {
        val today = today()
        val cur = db.overrides().get(today)
        db.overrides().upsert((cur ?: OverrideEntity(today, 0, false)).copy(deltaMinutes = (cur?.deltaMinutes ?: 0) + deltaMinutes,
            cancelled = cancel || (cur?.cancelled ?: false) && deltaMinutes == 0))
        return replan()
    }

    suspend fun setDayOverride(day: Long, delta: Int, cancelled: Boolean): ReplanResult {
        val cur = db.overrides().get(day) ?: OverrideEntity(day, 0, false)
        db.overrides().upsert(cur.copy(deltaMinutes = delta, cancelled = cancelled)); return replan()
    }

    suspend fun clearTodayOverride(): ReplanResult {
        db.overrides().delete(today())
        return replan()
    }

    /* ---------------- stats ---------------- */

    fun aggregate(day: Long, bs: List<BlockEntity>, usage: UsageDayEntity?): DayAgg {
        var pages = 0; var testsPl = 0; var reviews = 0
        for (b in bs) {
            val ps = portions(b)
            testsPl += plannedTests(ps)
            reviews += ps.count { it.kind == TaskKind.REVIEW }
            pages += b.pagesRead ?: if (b.readStatus == ReadStatus.FULL || (b.readStatus == null && b.status == BlockStatus.DONE)) readingPages(ps) else 0
        }
        return DayAgg(
            day, bs.sumOf { it.minutes }, bs.sumOf { it.minutes * it.donePct / 100 },
            bs.sumOf { UsedMinutes.pace(it.actualMinutes, it.minutes) }, bs.size, bs.count { it.logged }, bs.count { it.status == BlockStatus.MISSED },
            pages, testsPl, bs.sumOf { it.testsCorrect ?: 0 }, bs.sumOf { it.testsWrong ?: 0 },
            bs.sumOf { it.testsBlank ?: if (it.testsTotal != null && it.testsWrong == null) (it.testsTotal - (it.testsCorrect ?: 0)) else 0 },
            reviews, usage?.screenMinutes, usage?.studyScreenMinutes, usage?.pickups
        )
    }

    suspend fun days(from: Long, to: Long): List<DayAgg> = withContext(Dispatchers.Default) {
        val bs = db.blocks().range(from, to).groupBy { it.epochDay }
        val us = db.usage().range(from, to).associateBy { it.epochDay }
        (from..to).map { aggregate(it, bs[it].orEmpty(), us[it]) }
    }

    suspend fun subjectsAgg(from: Long, to: Long): List<SubjectAgg> = withContext(Dispatchers.Default) {
        db.blocks().range(from, to).filter { it.subjectId != null }.groupBy { it.subjectId!! }.map { (sid, bs) ->
            SubjectAgg(sid, bs.sumOf { it.minutes }, bs.sumOf { it.minutes * it.donePct / 100 },
                bs.sumOf { it.testsCorrect ?: 0 }, bs.sumOf { it.testsWrong ?: 0 }, bs.sumOf { it.testsBlank ?: 0 },
                bs.sumOf { it.pagesRead ?: 0 })
        }.sortedByDescending { it.planned }
    }

    suspend fun dashboard(): Dashboard = withContext(Dispatchers.Default) {
        val today = today()
        // speed: every number here is about days up to today; the plan's future (often months of blocks up to Konkur) is
        // no longer loaded on each refresh
        val all = db.blocks().range(0L, today)
        val meta = meta()
        val progress = db.progress().all().associate { it.itemId to ItemProgress(it.done, it.completedDay) }
        val planned = all.groupBy { it.epochDay }.mapValues { (_, bs) -> bs.sumOf { it.minutes } }
        val done = all.groupBy { it.epochDay }.mapValues { (_, bs) -> bs.sumOf { it.minutes * it.donePct / 100 } }
        val us = db.usage().range(today - 6, today).associateBy { it.epochDay }
        val byDay = all.groupBy { it.epochDay }
        val week = (today - 6..today).map { aggregate(it, byDay[it].orEmpty(), us[it]) }
        val subjects = engine.subjectProgress(meta.catalog, progress).sortedBy { meta.activeSubjects.indexOf(it.subjectId) }
        val totalMin = meta.catalog.filter { it.kind != TaskKind.REVIEW }.sumOf { it.minutes }.coerceAtLeast(1.0)
        val doneMin = meta.catalog.filter { it.kind != TaskKind.REVIEW }.sumOf { it.minutes * (progress[it.id]?.done ?: 0.0) }
        val acc = HashMap<String, Pair<Int, Int>>()
        all.filter { it.epochDay >= today - 14 && (it.testsTotal ?: 0) > 0 && it.subjectId != null }.forEach {
            val c = acc[it.subjectId!!] ?: (0 to 0)
            acc[it.subjectId] = (c.first + (it.testsCorrect ?: 0)) to (c.second + it.testsTotal!!)
        }
        // best streak
        var best = 0; var run = 0
        val firstDay = all.minOfOrNull { it.epochDay } ?: today
        for (d in firstDay..today) {
            val p = planned[d] ?: 0; val dn = done[d] ?: 0
            if (p == 0) continue
            if (dn >= 0.6 * p && dn > 0) { run++; best = maxOf(best, run) } else if (d < today) run = 0
        }
        Dashboard(
            today = today,
            konkurDay = konkurDay(prefs.settingsNow()),
            todayPlanned = planned[today] ?: 0,
            todayDone = done[today] ?: 0,
            week = week,
            streak = engine.streak(planned, done, today),
            bestStreak = best,
            subjects = subjects,
            overallPercent = doneMin / totalMin,
            currentPass = subjects.minOfOrNull { it.currentPass } ?: 1,
            totalPasses = subjects.maxOfOrNull { it.totalPasses } ?: (meta.stats?.passesPlanned ?: 1),
            totalDoneMinutes = done.values.sum(),
            missedLast7 = all.count { it.epochDay in (today - 7) until today && it.status == BlockStatus.MISSED },
            testAccuracy = acc,
            warnings = performanceWarnings(week, all, today)
        )
    }

    /** Performance notes — always encouraging, always with the next concrete step (never «نمی‌رسی»). */
    private fun performanceWarnings(week: List<DayAgg>, all: List<BlockEntity>, today: Long): List<String> {
        val out = mutableListOf<String>()
        val past = week.filter { it.day < today && it.planned > 0 }
        if (past.size >= 3) {
            val r = past.sumOf { it.done }.toDouble() / past.sumOf { it.planned }.coerceAtLeast(1)
            if (r < 0.75) out += "این هفته ${Fa.percent(r)} از برنامه انجام شد. برنامه خودش کارهای عقب‌مانده را بین روزهای بعد پخش کرد؛ فقط جلسه‌ی بعدی را شروع کن."
        }
        val missedRow = past.takeLastWhile { it.done == 0 }.size
        if (missedRow >= 2) out += "یک جلسه‌ی کوتاه امروز کافی است تا دوباره راه بیفتی؛ از درسی که دوستش داری شروع کن."
        val bySubj = all.filter { it.epochDay in (today - 14) until today && it.subjectId != null }.groupBy { it.subjectId!! }
        for ((sid, bs) in bySubj) {
            val c = bs.sumOf { it.testsCorrect ?: 0 }; val w = bs.sumOf { it.testsWrong ?: 0 }; val bl = bs.sumOf { it.testsBlank ?: 0 }
            val t = c + w + bl
            if (t >= 15 && (c - w / 3.0) / t < 0.25) out += "در «${subjectTitle(sid)}» قبل از تست بعدی، درسنامه و تحلیل غلط‌ها را جدی بگیر؛ درصدت با همین سریع بالا می‌رود."
            val pl = bs.sumOf { it.minutes }; val dn = bs.sumOf { it.minutes * it.donePct / 100 }
            if (pl >= 180 && dn < pl * 0.4) out += "«${subjectTitle(sid)}» در اولویت روزهای آینده قرار گرفت تا جبران شود."
        }
        val scr = week.filter { it.day < today && (it.studyScreen ?: 0) > 0 }
        if (scr.isNotEmpty() && scr.sumOf { it.studyScreen ?: 0 } / scr.size >= 20)
            out += "حالت تمرکز و فیلتر اعلان‌ها را روشن کن تا وقت مطالعه‌ات کامل برای خودت بماند."
        return Positive.filter(out)
    }

    suspend fun advisorContext(): AdvisorContext {
        val d = dashboard()
        val all = db.blocks().range(0, d.today - 1)
        return AdvisorContext(
            prefs.profileNow(), prefs.settingsNow(), d.today, d.konkurDay,
            data.subjects.associate { it.id to it.title }, d.subjects,
            all.sumOf { it.minutes }, all.sumOf { it.minutes * it.donePct / 100 },
            d.missedLast7, d.streak, d.testAccuracy, meta().warnings + d.warnings, data.methodology
        )
    }

    /* ---------------- phone usage ---------------- */

    /** Recomputes usage of the last [days] days (UsageStats keeps events only for a few days) and caches it. */
    suspend fun syncUsage(days: Int = 7) = withContext(Dispatchers.IO) {
        if (!prefs.appNow().trackUsage || !Usage.hasAccess(ctx)) return@withContext
        val today = today()
        for (d in (today - days + 1)..today) {
            val bs = db.blocks().range(d, d).map { b ->
                val s = b.actualStart ?: millis(b.epochDay, b.start)
                val e = b.actualEnd ?: (s + b.minutes * 60_000L)
                s to e
            }
            val u = Usage.day(ctx, d, bs) ?: continue
            if (u.screenMinutes == 0 && d < today - 5) continue // events expired; keep older cached value
            db.usage().upsert(UsageDayEntity(d, u.screenMinutes, u.studyScreenMinutes, u.pickups, System.currentTimeMillis()))
        }
    }

    fun usageDetail(day: Long, blocks: List<BlockEntity>): Usage.DayUsage? =
        Usage.day(ctx, day, blocks.map { b -> val s = b.actualStart ?: millis(b.epochDay, b.start); s to (b.actualEnd ?: (s + b.minutes * 60_000L)) })

    /* ---------------- backup ---------------- */

    @Serializable
    data class Backup(
        val version: Int = 7,
        val createdAt: Long,
        val profile: String,
        val settings: String,
        val app: String,
        val blocks: List<BlockRow>,
        val progress: List<ProgRow>,
        val overrides: List<OvRow>,
        val notifications: List<NotifRow> = emptyList(),
        val calls: List<CallRow> = emptyList(),
        val usage: List<UsageRow> = emptyList(),
        val events: List<EventRow> = emptyList(),
        val dayLogs: List<DayLogRow> = emptyList(),
        /* v7 */
        val autoChanges: List<AutoRow> = emptyList(),
        /** engine side prefs kept beside Room (plan start day, low weeks, «کجا هستی؟» overrides, message history) */
        val enginePrefs: Map<String, String> = emptyMap(),
        /** v9: plan_meta.json, plan_v5.json and the custom font («font:<name>»), base64; v14: photos / voice («v14:<dir>/<name>») */
        val files: Map<String, String> = emptyMap(),
        /** v14 (db 6): report cards, wrong answers, doubts, flash cards, voice notes, timed sets; null in older files */
        val v14: V14Backup? = null,
        /** v58.1 (db 7): per-topic test results of each session; null in older files (the table is then left as it is) */
        val topicResults: List<TopicRow>? = null
    )
    @Serializable data class TopicRow(val blockId: Long, val day: Long, val key: String, val weakKey: String? = null, val title: String,
                                      val correct: Int, val wrong: Int, val blank: Int, val loggedAt: Long)
    @Serializable data class AutoRow(val time: Long, val day: Long, val key: String, val line: String, val undo: String? = null, val shown: Boolean = true, val undone: Boolean = false)
    @Serializable data class EventRow(val time: Long, val day: Long, val blockId: Long?, val type: String, val value: Int?, val source: String, val extra: String?)
    @Serializable data class DayLogRow(val day: Long, val mood: Int?, val energy: Int?, val sleep: Int?, val school: Boolean?, val note: String?, val checkin: String?)
    @Serializable data class BlockRow(val day: Long, val start: Int, val end: Int, val subjectId: String?, val title: String, val portions: String,
                                      val breakAfter: Int, val phaseId: String, val pass: Int, val status: String, val donePct: Int,
                                      val testsCorrect: Int?, val testsTotal: Int?,
                                      val note: String? = null, val notify: Boolean = true, val actualStart: Long? = null, val actualEnd: Long? = null,
                                      val readStatus: String? = null, val pagesRead: Int? = null, val testStatus: String? = null,
                                      val testsWrong: Int? = null, val testsBlank: Int? = null, val loggedAt: Long? = null,
                                      val logMode: String? = null, val creditJson: String? = null,
                                      val planNote: String? = null, val compensation: Boolean = false, val manual: Boolean = false,
                                      val shortTitle: String? = null, val shortDetail: String? = null,
                                      /* v7: the row id is kept so events keep pointing at their block after an import */
                                      val id: Long? = null, val split: String? = null, val breakTip: String? = null, val optional: Boolean = false)
    @Serializable data class ProgRow(val id: String, val done: Double, val completedDay: Long?)
    @Serializable data class OvRow(val day: Long, val delta: Int, val cancelled: Boolean, val total: Int? = null, val windows: String? = null,
                                   val dayOff: Boolean? = null, val school: Boolean? = null, val startMinute: Int? = null)
    @Serializable data class NotifRow(val time: Long, val pkg: String, val app: String, val title: String?, val text: String?, val seen: Boolean = true)
    @Serializable data class CallRow(val time: Long, val number: String)
    @Serializable data class UsageRow(val day: Long, val screen: Int, val study: Int, val pickups: Int)

    suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        val app = prefs.appNow().copy(llmKey = "") // never export the API key
        val v14 = runCatching { V14BackupMap.export(db.v14()) }.getOrNull()
        val topics = runCatching { db.topicResults().all().map { TopicRow(it.blockId, it.epochDay, it.topicKey, it.weakKey, it.title, it.correct, it.wrong, it.blank, it.loggedAt) } }.getOrNull()
        json.encodeToString(Backup(
            v14 = v14,
            topicResults = topics,
            createdAt = System.currentTimeMillis(),
            profile = prefs.encodeProfile(prefs.profileNow()),
            settings = prefs.encodeSettings(prefs.settingsNow()),
            app = prefs.encodeApp(app),
            blocks = db.blocks().all().map { BackupCodec.row(it) },
            progress = db.progress().all().map { ProgRow(it.itemId, it.done, it.completedDay) },
            overrides = db.overrides().all().map { OvRow(it.epochDay, it.deltaMinutes, it.cancelled, it.totalMinutes, it.windowsJson, it.dayOff, it.school, it.startMinute) },
            notifications = db.logs().allNotifications().map { NotifRow(it.time, it.pkg, it.appName, it.title, it.text, it.seen) },
            calls = db.logs().allCalls().map { CallRow(it.time, it.number) },
            usage = db.usage().all().map { UsageRow(it.epochDay, it.screenMinutes, it.studyScreenMinutes, it.pickups) },
            events = db.events().all().map { EventRow(it.time, it.epochDay, it.blockId, it.type, it.value, it.source, it.extra) },
            dayLogs = db.events().allDays().map { DayLogRow(it.epochDay, it.mood, it.energy, it.sleepMinutes, it.school, it.note, it.checkinJson) },
            autoChanges = db.autoChanges().all().map { AutoRow(it.time, it.epochDay, it.key, it.line, it.undoJson, it.shown, it.undone) },
            enginePrefs = enginePrefs().all.mapNotNull { (k, v) -> v?.let { k to BackupCodec.prefValue(it) } }.toMap(),
            files = BackupCodec.packFiles(buildMap {
                listOf(metaFile, v5File).forEach { f -> if (f.exists()) put(f.name, f.readBytes()) }
                prefs.appNow().customFontPath?.let { File(it) }?.takeIf { it.exists() && it.length() < 4_000_000 }?.let { put("font:" + it.name, it.readBytes()) }
                // v14 media (wrong-answer / doubt photos, voice notes), size-capped
                var total = 0L
                val paths = v14?.let { b -> b.wrongs.map { it.photoPath } + b.doubts.map { it.photoPath } + b.voice.map { it.path } }.orEmpty()
                for (p in paths.filterNotNull().distinct()) {
                    val k = V14Backup.mediaKey(p, ir.konkur.planner.PlannerNs.files(ctx).absolutePath) ?: continue
                    val f = File(p); if (!f.exists() || f.length() > V14Backup.MAX_FILE || total + f.length() > V14Backup.MAX_TOTAL) continue
                    put(k, f.readBytes()); total += f.length()
                }
            })
        ))
    }

    /** Replaces all data with the backup (v1 or v2 files). Throws on invalid file (nothing is changed then). */
    suspend fun importJson(text: String, replanAfter: Boolean = true): Unit = withContext(Dispatchers.IO) {
        val b = json.decodeFromString<Backup>(text)
        val profile = prefs.decodeProfile(b.profile) ?: error("profile")
        val settings = prefs.decodeSettings(b.settings) ?: PlanSettings()
        val app = prefs.decodeApp(b.app) ?: AppPrefs()
        // v8b (audit data loss): a safety copy first, then every table is replaced inside ONE Room transaction
        val safety = runCatching { autoBackup(force = true)?.let { it.copyTo(File(it.parentFile, "pre-restore.json"), overwrite = true) } }.getOrNull()
        mutex.withLock {
            db.withTransaction {
            db.blocks().clear(); db.progress().clear(); db.overrides().clear(); db.logs().clearNotifications(); db.logs().clearCalls(); db.usage().clear()
            db.events().clear(); db.events().clearDays()
            // v9: new ids come back in insert order; events point at the restored blocks (or at none)
            val newIds = db.blocks().insertAllIds(b.blocks.map { BackupCodec.entity(it) })
            val idMap = BackupCodec.idMap(b.blocks.map { it.id }, newIds)
            db.autoChanges().clear()
            db.autoChanges().insertAll(b.autoChanges.map { AutoChangeEntity(0, it.time, it.day, it.key, it.line, it.undo, it.shown, it.undone) })
            db.progress().upsertAll(b.progress.map { ProgressEntity(it.id, it.done, it.completedDay) })
            db.overrides().insertAll(b.overrides.map { OverrideEntity(it.day, it.delta, it.cancelled, it.total, it.windows, it.dayOff, it.school, it.startMinute) })
            // v8b (privacy): other apps' notification titles / texts are not restored — only that one arrived
            db.logs().insertNotifications(b.notifications.map { BlockedNotificationEntity(0, it.time, it.pkg, it.app, "", "", it.seen) })
            db.logs().insertCalls(b.calls.map { BlockedCallEntity(0, it.time, it.number) })
            b.usage.forEach { db.usage().upsert(UsageDayEntity(it.day, it.screen, it.study, it.pickups, 0)) }
            db.events().insertAll(b.events.map { EventEntity(0, it.time, it.day, BackupCodec.remap(it.blockId, idMap), it.type, it.value, it.source, it.extra) })
            b.dayLogs.forEach { db.events().upsertDay(DayLogEntity(it.day, it.mood, it.energy, it.sleep, it.school, it.note, it.checkin, System.currentTimeMillis())) }
            // v14: the db-6 tables come back only from a file that has them (an older backup leaves them as they are)
            b.v14?.let { V14BackupMap.restore(db.v14(), it, idMap, ir.konkur.planner.PlannerNs.files(ctx).absolutePath) }
            // v58.1: per-topic results belong to sessions, and every session is replaced above, so the old rows go too
            // (kept, they would point at other sessions' new ids). They come back from a file that has them; each row
            // follows its restored session, and a row whose session is not in the file is dropped (as an event's link is).
            db.topicResults().clear()
            b.topicResults?.let { rows ->
                db.topicResults().insertAll(rows.mapNotNull { r -> BackupCodec.remap(r.blockId, idMap)?.let { id ->
                    TopicResultEntity(0, id, r.day, r.key, r.weakKey, r.title, r.correct, r.wrong, r.blank, r.loggedAt) } })
            }
            }
            if (b.enginePrefs.isNotEmpty()) BackupCodec.restorePrefs(enginePrefs(), b.enginePrefs)
            // v9: plan files + custom font back in place (font path rewritten to this phone's files dir)
            var fontPath: String? = app.customFontPath
            BackupCodec.unpackFiles(b.files).forEach { (name, bytes) ->
                if (name.startsWith("font:")) { val n = name.removePrefix("font:"); if (BackupCodec.safeName(n)) {
                    val f = File(File(ir.konkur.planner.PlannerNs.files(ctx), "fonts").apply { mkdirs() }, n); f.writeBytes(bytes); fontPath = f.absolutePath } }
                else if (name == metaFile.name || name == v5File.name) File(ir.konkur.planner.PlannerNs.files(ctx), name).writeBytes(bytes)
                else V14Backup.parseKey(name)?.let { (dir, n) -> File(File(ir.konkur.planner.PlannerNs.files(ctx), dir).apply { mkdirs() }, n).writeBytes(bytes) }
            }
            if (fontPath != null && !File(fontPath!!).exists()) fontPath = null
            val keepKey = prefs.appNow().llmKey
            prefs.setProfile(profile); prefs.setSettings(settings); prefs.setApp(app.copy(llmKey = keepKey, customFontPath = fontPath))
        }
        // v9 (audit «import + replan not atomic»): the tables are replaced in ONE transaction and the replan swaps its
        // blocks in ONE transaction (swapBlocks); a replan that fails puts the pre-restore copy back, so the restore
        // either completes with a plan or leaves the previous state
        if (replanAfter) {
            val ok = runCatching { replan() }.isSuccess
            if (!ok) { safety?.takeIf { it.exists() }?.let { runCatching { importJson(it.readText(), replanAfter = false) } }; error("replan after restore failed") }
        }
    }

    /** Daily automatic local backup; keeps the newest 14 files (v9: comment matched to drop(14)). */
    suspend fun autoBackup(force: Boolean = false): File? = withContext(Dispatchers.IO) {
        if ((!prefs.appNow().autoBackup && !force) || !prefs.profileNow().onboardingDone) return@withContext null
        val dir = File(ir.konkur.planner.PlannerNs.files(ctx), "backups").apply { mkdirs() }
        val f = File(dir, "auto-${LocalDate.now()}.json")
        f.writeText(exportJson())
        dir.listFiles()?.sortedByDescending { it.name }?.drop(14)?.forEach { it.delete() }
        prefs.appNow().backupTreeUri?.let { uri -> runCatching { SafBackup.writeToTree(ctx, uri, f.name, f.readText()) } }
        f
    }

    fun localBackups(): List<File> = File(ir.konkur.planner.PlannerNs.files(ctx), "backups").listFiles()?.sortedByDescending { it.name }.orEmpty()
}


/** v9: the last نهایی day — the student's setting, else the latest exam date they set, else the strategy estimate */
object FinalsEnd {
    fun of(settings: ir.konkur.engine.PlanSettings, strategyEnd: Long): Long =
        settings.nahaeiEndJalali?.let { JalaliDate.parseOrNull(it)?.toEpochDay() }
            ?: settings.finalExamDates.values.mapNotNull { JalaliDate.parseOrNull(it)?.toEpochDay() }.maxOrNull()
            ?: strategyEnd
}
