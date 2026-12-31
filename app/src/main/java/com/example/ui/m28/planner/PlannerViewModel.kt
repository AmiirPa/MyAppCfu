package com.example.ui.m28.planner

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ir.konkur.planner.m28.Jalali
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

import ir.konkur.planner.m28.*

/** Inputs the planner takes from the rest of the app (content + the user's existing lesson ticks). */
data class PlannerInputs(
    val content: Content,
    val jobId: String,
    val planDone: Map<String, Long>,
    val planRev: Set<String>,
    val today: LocalDate,
)

/**
 * Owns the planner's data (m28_planner.json in filesDir) and the generated [Schedule].
 * All file IO and generation run off the main thread; the screen only collects [schedule] / [data].
 * v76: Moalem28's PlannerViewModel; the first open seeds the config once from the Konkur planner's saved plan
 * ([M28PlanMigration]) — that plan itself is only read, never changed.
 */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class PlannerViewModel(private val app: Application) : AndroidViewModel(app) {
    private val file: File get() = File(app.filesDir, FILE)
    private val ioLock = Mutex()

    private val _data = MutableStateFlow<PlannerData?>(null)
    val data: StateFlow<PlannerData?> = _data.asStateFlow()

    private val _inputs = MutableStateFlow<PlannerInputs?>(null)
    private val _tick = MutableStateFlow(0)
    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    /** v76: generation or loading failed / timed out → the screen shows an error card with «تلاش دوباره» instead of hanging. */
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val schedule: StateFlow<Schedule?> = combine(_data.filterNotNull(), _inputs.filterNotNull(), _tick) { d, i, _ -> d to i }
        .debounce(40)
        .mapLatest { (d, i) ->
            _busy.value = true
            val r = offMain(GEN_TIMEOUT_MS) { build(d, i) }
            _busy.value = false
            val s = r?.getOrNull()
            _error.value = when {
                r == null -> "چیدن برنامه بیش از حد طول کشید."
                r.isFailure -> "برنامه چیده نشد (" + (r.exceptionOrNull()?.javaClass?.simpleName ?: "خطا") + ")."
                else -> null
            }
            s?.let { onGenerated(it, d) }
            s
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init { load() }

    /**
     * Reads m28_planner.json (or seeds it once from the Konkur planner). Never leaves [data] null: a slow or failing read
     * or migration falls back to a fresh plan (an unreadable file is not overwritten until the user changes something).
     */
    private fun load() {
        viewModelScope.launch {
            val read = offMain(READ_TIMEOUT_MS) { if (file.exists()) M28PlannerJson.decode(file.readText()) else null }
            val fromFile = read?.getOrNull()
            val fileThere = read == null || read.isFailure || runCatching { file.exists() }.getOrDefault(false)
            val d = fromFile ?: if (fileThere) null
                else runCatching { withTimeoutOrNull(MIGRATE_TIMEOUT_MS) { withContext(Dispatchers.IO) { migrateFromKonkurPlanner() } } }.getOrNull()
            _data.value = d ?: PlannerData()
            if (d != null && fromFile == null) scheduleSave()
        }
    }

    /** «تلاش دوباره» on the error card: regenerate the plan. */
    fun retry() {
        _error.value = null
        _tick.value++
    }

    /** One-time seed from the Konkur planner (:planner DataStore). Its data stays untouched and readable. */
    private suspend fun migrateFromKonkurPlanner(): PlannerData? {
        val prefs = ir.konkur.planner.data.Prefs(app)
        val profile = if (prefs.hasProfile()) prefs.profileNow() else null
        val settings = runCatching { prefs.settingsNow() }.getOrNull()
        val official = runCatching {
            val j = Jalali.of(LocalDate.ofEpochDay(com.example.ui.calm.konkoor1406EpochDay(app)))
            "%04d/%02d/%02d".format(java.util.Locale.US, j[0], j[1], j[2])
        }.getOrDefault("")
        val cfg = M28PlanMigration.seed(profile, settings, LocalDate.now(), official)
        return PlannerData(config = cfg)
    }

    fun bind(i: PlannerInputs) {
        val cur = _inputs.value
        if (cur == null || cur.content !== i.content || cur.jobId != i.jobId || cur.planDone != i.planDone || cur.planRev != i.planRev || cur.today != i.today) _inputs.value = i
    }

    // ------------------------------------------------------------ generation

    fun examOf(cfg: PlannerConfig, today: LocalDate): Pair<LocalDate, Boolean> {
        Jalali.parse(cfg.examDate)?.let { return it to true }
        Jalali.parse(cfg.placeholderDate)?.let { return it to false }
        return today.plusDays(240) to false
    }

    private fun build(d: PlannerData, i: PlannerInputs): Schedule {
        val (exam, userSet) = examOf(d.config, i.today)
        val safeExam = if (exam.isAfter(i.today)) exam else i.today.plusDays(1)
        return PlanEngine.generate(
            EngineInput(d, i.content.units, i.content.subjects, i.planDone, i.planRev, i.today, safeExam, userSet, i.jobId),
        )
    }

    /** Saves today's planned minutes (frozen once the day is over). */
    private fun onGenerated(s: Schedule, d: PlannerData) {
        val today = s.days.firstOrNull() ?: return
        val snap = PlanEngine.snapOf(today)
        if (d.history[today.date.toString()] != snap) {
            // keep ~120 days of history
            val cut = today.date - 120
            mutate(save = true, regen = false) { it.copy(history = (it.history.filterKeys { k -> (k.toLongOrNull() ?: 0) >= cut } + (today.date.toString() to snap))) }
        }
    }

    companion object {
        const val FILE = "m28_planner.json"
        private const val READ_TIMEOUT_MS = 6_000L
        private const val MIGRATE_TIMEOUT_MS = 6_000L
        private const val GEN_TIMEOUT_MS = 20_000L

        /**
         * Runs [block] on Dispatchers.Default in a detached job and waits at most [ms]: unlike withContext, a block that
         * never returns cannot keep the caller (and the screen) waiting. null = timed out.
         */
        internal suspend fun <T> offMain(ms: Long, block: () -> T): Result<T>? {
            val job = kotlinx.coroutines.CoroutineScope(Dispatchers.Default).async { runCatching(block) }
            return withTimeoutOrNull(ms) { job.await() } ?: run { job.cancel(); null }
        }
    }

    // ------------------------------------------------------------ persistence

    private var saveJob: Job? = null

    /**
     * Applies [f] to the data. [regen] = false only for bookkeeping that must not trigger a new plan
     * (the history snapshot), so generation never loops.
     */
    private fun mutate(save: Boolean = true, regen: Boolean = true, f: (PlannerData) -> PlannerData) {
        val cur = _data.value ?: return
        val next = f(cur)
        if (next == cur) return
        if (regen) _data.value = next else silentSet(next)
        if (save) scheduleSave()
    }

    private fun silentSet(next: PlannerData) {
        // history-only change: the generated plan does not depend on today's own snapshot, so the regeneration it
        // triggers produces the same schedule and the same snapshot, which ends the cycle.
        _data.value = next
    }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(250)
            val snapshot = _data.value ?: return@launch
            withContext(Dispatchers.IO) {
                ioLock.withLock {
                    runCatching {
                        val tmp = File(app.filesDir, "$FILE.tmp")
                        tmp.writeText(M28PlannerJson.encode(snapshot))
                        if (!tmp.renameTo(file)) { file.delete(); tmp.renameTo(file) }
                    }
                }
            }
        }
    }

    override fun onCleared() {
        // flush a pending save synchronously-ish: the scope is cancelled, so use a plain thread
        val snapshot = _data.value
        if (saveJob?.isActive == true && snapshot != null) {
            Thread { runCatching { file.writeText(M28PlannerJson.encode(snapshot)) } }.start()
        }
        super.onCleared()
    }

    // ------------------------------------------------------------ actions

    fun updateConfig(f: (PlannerConfig) -> PlannerConfig) = mutate { it.copy(config = f(it.config)) }

    fun finishSetup(cfg: PlannerConfig) = mutate {
        val today = LocalDate.now().toEpochDay()
        it.copy(config = cfg.copy(setupDone = true, createdDay = if (cfg.createdDay > 0) cfg.createdDay else today))
    }

    fun setFlag(day: Long, flag: DayFlag?) = mutate {
        it.copy(flags = if (flag == null) it.flags - day.toString() else it.flags + (day.toString() to flag))
    }

    /** Marks a block done/undone. Returns the lesson id whose every part is now done (or no longer done). */
    fun setDone(b: PBlock, done: Boolean): Pair<String, Boolean>? {
        val today = LocalDate.now().toEpochDay()
        var result: Pair<String, Boolean>? = null
        mutate { d ->
            val log = if (done) d.log + (b.key to LogEntry(b.key, today, b.minutes, b.minutes, LogStatus.DONE, b.subjectId, b.track.name, b.kind.name, b.start)) else d.log - b.key
            if (b.kind == PKind.STUDY && b.lessonId.isNotEmpty()) {
                val n = b.key.substringAfterLast("of").toIntOrNull() ?: 1
                val all = (1..n).all { k -> log["les:${b.lessonId}:${k}of$n"]?.status == LogStatus.DONE }
                result = b.lessonId to all
            }
            d.copy(log = log)
        }
        return result
    }

    fun setPartial(b: PBlock, minutes: Int) = mutate { d ->
        val today = LocalDate.now().toEpochDay()
        val m = minutes.coerceIn(1, b.minutes)
        val st = if (m >= b.minutes) LogStatus.DONE else LogStatus.PARTIAL
        d.copy(log = d.log + (b.key to LogEntry(b.key, today, m, b.minutes, st, b.subjectId, b.track.name, b.kind.name, b.start)))
    }

    private fun ov(d: PlannerData, key: String) = d.overrides[key] ?: BlockOverride()
    private fun putOv(d: PlannerData, key: String, o: BlockOverride) =
        d.copy(overrides = if (o == BlockOverride()) d.overrides - key else d.overrides + (key to o))

    /** Skip / postpone: the block leaves this day; generic blocks move to the next day. */
    fun postpone(b: PBlock) = mutate { d ->
        val o = ov(d, b.key)
        if (b.generic) putOv(d, b.key, o.copy(date = b.date + 1, locked = false, start = null, notBefore = null))
        else putOv(d, b.key, o.copy(date = null, locked = false, start = null, notBefore = b.date + 1))
    }

    fun moveTo(b: PBlock, day: Long, start: Int?) = mutate { d ->
        val o = ov(d, b.key)
        val locked = o.locked && start != null
        var next = putOv(d, b.key, o.copy(date = day, start = if (locked) start else null, locked = locked, notBefore = null))
        if (start != null && !locked) {
            // place it by time inside the day's manual order
            val key = day.toString()
            val cur = next.dayOrder[key].orEmpty().filter { it != b.key }
            next = next.copy(dayOrder = next.dayOrder + (key to (listOf(b.key) + cur)))
        }
        next
    }

    fun setDuration(b: PBlock, minutes: Int) = mutate { d ->
        putOv(d, b.key, ov(d, b.key).copy(minutes = minutes.coerceIn(5, 300)))
    }

    fun toggleLock(b: PBlock) = mutate { d ->
        val o = ov(d, b.key)
        if (o.locked) putOv(d, b.key, o.copy(locked = false, start = null))
        else putOv(d, b.key, o.copy(locked = true, date = b.date, start = b.start, minutes = o.minutes ?: b.minutes, notBefore = null))
    }

    fun drop(b: PBlock) = mutate { d -> putOv(d, b.key, ov(d, b.key).copy(dropped = true)) }

    /** New manual order of one day's blocks (drag & drop / up-down). */
    fun reorder(day: Long, keys: List<String>) = mutate { d -> d.copy(dayOrder = d.dayOrder + (day.toString() to keys)) }

    /**
     * Recompute: forget manual moves, orders and postponements from today on (locked blocks, durations,
     * day flags and progress stay), then rebuild the plan.
     */
    fun recompute() {
        val today = LocalDate.now().toEpochDay()
        mutate { d ->
            val ovs = d.overrides.mapNotNull { (k, o) ->
                if (o.locked || o.dropped) k to o
                else { val n = o.copy(date = null, notBefore = null); if (n == BlockOverride()) null else k to n }
            }.toMap()
            d.copy(overrides = ovs, dayOrder = d.dayOrder.filterKeys { (it.toLongOrNull() ?: 0) < today })
        }
        _tick.value++
    }

    fun resetProgress() = mutate { it.copy(log = emptyMap(), overrides = emptyMap(), dayOrder = emptyMap(), flags = emptyMap(), history = emptyMap()) }

    fun reopenSetup() = mutate { it.copy(config = it.config.copy(setupDone = false)) }
}

/** Groups of block kinds used for the Home card and colours. */
object PlanKindGroups {
    val test = PKind.WEEKLY_TEST
    val testKinds = setOf(PKind.LESSON_TEST, PKind.SUBJECT_TEST, PKind.WEEKLY_TEST, PKind.MOCK, PKind.FH_TEST)
    val reviewKinds = setOf(PKind.REVIEW, PKind.QUICK, PKind.SUMMARY, PKind.FH_REVIEW, PKind.BUFFER)
}
