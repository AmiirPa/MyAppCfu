package com.example.ui.fullpass

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.planner.fullpass.DoneRec
import com.example.planner.fullpass.FinalCfg
import com.example.planner.fullpass.FrozenDay
import com.example.planner.fullpass.KonkurTable
import com.example.planner.fullpass.PassConfig
import com.example.planner.fullpass.PassData
import com.example.planner.fullpass.PassEngine
import com.example.planner.fullpass.PassFileStore
import com.example.planner.fullpass.PassLesson
import com.example.planner.fullpass.PassPlan
import com.example.planner.fullpass.PassState
import com.example.planner.fullpass.PassSubject
import com.example.planner.fullpass.SKind
import com.example.planner.fullpass.Session
import com.example.ui.KonkoorUiState
import com.example.ui.calm.SubjectGroup
import com.example.ui.calm.isFinalExamSubject
import com.example.ui.calm.isFromZeroFoundation
import com.example.ui.calm.subjectGroupOf
import java.time.LocalDate
import java.util.concurrent.Executors

/** Syllabus of the pass, built off the main thread from the app's lessons and the bundled table. */
class PassContent(val lessons: List<PassLesson>, val subjects: List<PassSubject>, val table: KonkurTable?) {
    val lessonById: Map<String, PassLesson> = lessons.associateBy { it.id }
    val subjectById: Map<String, PassSubject> = subjects.associateBy { it.id }

    companion object {
        private val groups = listOf(SubjectGroup.SPECIALIZED, SubjectGroup.GENERAL, SubjectGroup.FINAL_EXAM)

        fun build(state: KonkoorUiState, table: KonkurTable?): PassContent {
            val bySubject = state.allLessons
                .filter { subjectGroupOf(it.subjectId) in groups && !com.example.data.catalog.OptionalLibrary1406.isOptional(it.id) }
                .groupBy { it.subjectId }
            val subjects = state.subjects.filter { subjectGroupOf(it.id) in groups && bySubject[it.id].orEmpty().isNotEmpty() }.map { s ->
                val g = subjectGroupOf(s.id)
                val coef = table?.konkurCoefficients?.get(s.id) ?: if (g == SubjectGroup.SPECIALIZED) coefficientOf(s.konkoorCoefficient) else 0
                val rec = table?.records?.get(s.id).orEmpty()
                PassSubject(s.id, s.shortTitle.ifBlank { s.title }, coef, isFinalExamSubject(s.id), rec[11] ?: 0.0, rec[12] ?: 0.0, optional = g == SubjectGroup.FINAL_EXAM)
            }
            val lessons = ArrayList<PassLesson>()
            subjects.forEach { s ->
                bySubject[s.id].orEmpty().sortedWith(compareBy({ it.grade.ordinal }, { it.orderIndex }, { it.id })).forEachIndexed { i, l ->
                    val q = runCatching { com.example.data.curriculum.KonkoorQuestionLessonMap1406.questionsForLesson(l.id).size }.getOrDefault(0)
                    val grade = when (l.grade) {
                        com.example.data.curriculum.Grade.G10 -> 10
                        com.example.data.curriculum.Grade.G11 -> 11
                        com.example.data.curriculum.Grade.G12 -> 12
                        else -> 0
                    }
                    lessons += PassLesson(l.id, s.id, l.title, i, grade, l.estimatedMinutes, q, zero = l.isFromZeroFoundation())
                }
            }
            return PassContent(lessons, subjects, table)
        }

        /** «ضریب ۸ کنکور …» → 8 (when the table has no coefficient). */
        fun coefficientOf(text: String): Int {
            val t = buildString { for (ch in text) append(if (ch in '۰'..'۹') '0' + (ch - '۰') else ch) }
            return Regex("ضریب\\s*(\\d+)").find(t)?.groupValues?.get(1)?.toIntOrNull() ?: 1
        }
    }
}

/** The bundled dates / weights table, read once. */
object PassTable {
    @Volatile private var cached: KonkurTable? = null
    @Volatile private var tried = false
    fun get(ctx: Context): KonkurTable? {
        if (tried) return cached
        synchronized(this) {
            if (!tried) {
                cached = runCatching { ctx.assets.open("planner/konkur1406.json").bufferedReader(Charsets.UTF_8).use { KonkurTable.parse(it.readText()) } }
                    .onFailure { android.util.Log.w("MyAppCfuPlan", "table: $it") }.getOrNull()
                tried = true
            }
        }
        return cached
    }
}

/** Last built [PassContent] (one lesson set at a time), so reopening the tab draws at once; tests fill it. */
object PassContentCache {
    @Volatile private var entry: Pair<Any, PassContent>? = null
    fun peek(key: Any?): PassContent? = entry?.let { (k, c) -> if (key == null || k == key) c else null }
    fun put(key: Any, c: PassContent) { entry = key to c }
}

fun todayEpoch(): Long = LocalDate.now().toEpochDay()

/** Jalali «yyyy/MM/dd» → epoch day (Persian or Latin digits); null when not a real date. */
fun parseJalali(text: String): Long? = ir.konkur.planner.m28.Jalali.parse(text)?.toEpochDay()

fun jalaliText(day: Long): String {
    val j = ir.konkur.planner.m28.Jalali.of(LocalDate.ofEpochDay(day))
    return "%04d/%02d/%02d".format(java.util.Locale.US, j[0], j[1], j[2])
}

/**
 * Owns the planner data (fullpass_planner.properties in filesDir) and the generated plan. Generation runs on one
 * background thread; results are posted to the main thread. All edits go through [update] so saving, the day-change
 * rebalance, today's freeze and the reference plan are handled in one place.
 */
class PassController private constructor(private val app: Context) {
    private val store = PassFileStore(app.filesDir)
    private val exec = Executors.newSingleThreadExecutor { r -> Thread(r, "fullpass-plan").apply { isDaemon = true; priority = Thread.NORM_PRIORITY - 1 } }
    private val main = Handler(Looper.getMainLooper())

    var data: PassData? by mutableStateOf(null)
        private set
    var plan: PassPlan? by mutableStateOf(null)
        private set
    var error: String? by mutableStateOf(null)
        private set

    @Volatile private var content: PassContent? = null
    @Volatile private var external: Map<String, Long> = emptyMap()
    @Volatile private var current: PassData? = null
    private var generation = 0

    /** Reads the file (or migrates the old planner once) and builds a first plan when content is bound. */
    fun bind(c: PassContent, externalDone: Map<String, Long>) {
        val changed = c !== content || externalDone != external
        content = c; external = externalDone
        if (current == null) {
            exec.execute {
                val loaded = store.load() ?: runCatching { PassMigration.fromOldPlanner(app, c) }.getOrNull() ?: PassData(PassConfig(examDay = defaultExamDay(app)))
                val fixed = if (loaded.config.examDay <= 0) loaded.copy(config = loaded.config.copy(examDay = defaultExamDay(app))) else loaded
                current = fixed
                if (!store.exists()) store.save(fixed)
                compute(fixed, refreeze = false, reref = false)
            }
        } else if (changed) current?.let { d -> exec.execute { compute(d, refreeze = false, reref = false) } }
    }

    /** Synchronous variant for tests: load + generate on the calling thread. */
    fun bindNow(c: PassContent, externalDone: Map<String, Long>, d: PassData? = null) {
        content = c; external = externalDone
        val base = d ?: store.load() ?: PassData(PassConfig(examDay = defaultExamDay(app)))
        current = base
        compute(base, refreeze = false, reref = false, post = false)
    }

    fun update(refreeze: Boolean = false, reref: Boolean = false, f: (PassData) -> PassData) {
        exec.execute {
            val cur = current ?: return@execute
            val next = f(cur)
            current = next
            compute(next, refreeze, reref)
        }
    }

    private fun compute(d0: PassData, refreeze: Boolean, reref: Boolean, post: Boolean = true) {
        val c = content ?: return
        val today = todayEpoch()
        var d = d0
        runCatching {
            // day change: yesterday's undone sessions are counted and the plan is laid again from today
            val fz = d.state.frozen
            if (fz != null && fz.day < today) {
                val missed = fz.sessions.count { s -> d.state.done[s.key]?.let { it.day == fz.day || !it.skipped } != true && s.kind != SKind.SECOND && s.kind != SKind.MOCK }
                d = d.copy(state = d.state.copy(frozen = null, missedLast = missed, notBefore = d.state.notBefore.filterValues { it > today }))
            }
            if (refreeze) d = d.copy(state = d.state.copy(frozen = null))
            var p = PassEngine.generate(PassEngine.Input(c.lessons, c.subjects, d, external, today))
            if (d.config.setupDone && d.state.frozen == null) {
                val todaySessions = p.todayPlan?.sessions.orEmpty()
                d = d.copy(state = d.state.copy(frozen = FrozenDay(today, todaySessions)))
                p = PassEngine.generate(PassEngine.Input(c.lessons, c.subjects, d, external, today))
            }
            if (d.config.setupDone && (reref || d.state.ref.isEmpty())) {
                d = d.copy(state = d.state.copy(ref = p.finishOf))
                p = p.copy(behindBy = 0, onTrack = p.feasibility.feasible && p.unplaced == 0)
            }
            if (d != d0 || !store.exists()) store.save(d)
            current = d
            val gen = ++generation
            val publish = { if (gen == generation) { data = d; plan = p; error = null } }
            if (post) main.post(publish) else publish()
        }.onFailure { e ->
            android.util.Log.e("MyAppCfuPlan", "generate failed", e)
            val msg = "برنامه ساخته نشد (${e.javaClass.simpleName})."
            if (post) main.post { data = d; error = msg } else { data = d; error = msg }
        }
    }

    // ------------------------------------------------------------------ actions

    fun isDone(s: Session, d: PassData? = data): Boolean = d?.state?.done?.get(s.key)?.let { !it.skipped } == true
    fun isSkipped(s: Session, d: PassData? = data): Boolean = d?.state?.done?.get(s.key)?.let { it.skipped && it.day == s.day } == true

    /** Tick / untick a session of today. */
    fun tick(s: Session, done: Boolean) = update { d ->
        val today = todayEpoch()
        val map = if (done) d.state.done + (s.key to DoneRec(today, s.lessonId, s.kind, s.minutes, false, s.finishesLesson)) else d.state.done - s.key
        d.copy(state = d.state.copy(done = map))
    }

    /** Not today: the session leaves today; a lesson waits until tomorrow, a review is dropped. */
    fun skip(s: Session) = update { d ->
        val today = todayEpoch()
        var st = d.state.copy(done = d.state.done + (s.key to DoneRec(today, s.lessonId, s.kind, 0, skipped = true)))
        if (s.lessonId.isNotEmpty() && (s.kind == SKind.STUDY || s.kind == SKind.SUMMARY || s.kind == SKind.TEST)) {
            st = st.copy(notBefore = st.notBefore + (s.lessonId to today + 1), pins = st.pins - s.lessonId)
        }
        d.copy(state = st)
    }

    fun unskip(s: Session) = update { d -> d.copy(state = d.state.copy(done = d.state.done - s.key, notBefore = d.state.notBefore - s.lessonId)) }

    /** Move a lesson (its remaining work) to [day]. A session of today that moves away counts as skipped today. */
    fun move(lessonId: String, day: Long, fromToday: Session? = null) = update(refreeze = false) { d ->
        var st = d.state.copy(pins = d.state.pins + (lessonId to day), notBefore = d.state.notBefore - lessonId)
        if (fromToday != null && day != todayEpoch()) st = st.copy(done = st.done + (fromToday.key to DoneRec(todayEpoch(), lessonId, fromToday.kind, 0, skipped = true)))
        d.copy(state = st)
    }

    fun toggleLock(lessonId: String, day: Long) = update { d ->
        val st = d.state
        if (lessonId in st.locks) d.copy(state = st.copy(locks = st.locks - lessonId))
        else d.copy(state = st.copy(locks = st.locks + lessonId, pins = st.pins + (lessonId to (st.pins[lessonId] ?: day))))
    }

    fun setDuration(lessonId: String, minutes: Int?) = update(refreeze = true) { d ->
        d.copy(state = d.state.copy(durations = if (minutes == null) d.state.durations - lessonId else d.state.durations + (lessonId to minutes.coerceIn(10, 300))))
    }

    fun setKnown(lessonId: String, known: Boolean) = update(refreeze = true) { d ->
        d.copy(state = d.state.copy(known = if (known) d.state.known + (lessonId to todayEpoch()) else d.state.known - lessonId))
    }

    fun setDayMinutes(day: Long, minutes: Int?) = update(refreeze = day == todayEpoch()) { d ->
        d.copy(state = d.state.copy(dayMinutes = if (minutes == null) d.state.dayMinutes - day else d.state.dayMinutes + (day to minutes.coerceIn(0, 20 * 60))))
    }

    fun config(reref: Boolean = true, f: (PassConfig) -> PassConfig) = update(refreeze = true, reref = reref) { d -> d.copy(config = f(d.config)) }

    /** «چیدن دوباره»: moves (not locked) and postponements are forgotten, today and the reference plan are laid again. */
    fun rebalance() = update(refreeze = true, reref = true) { d ->
        val st = d.state
        d.copy(state = st.copy(pins = st.pins.filterKeys { it in st.locks }, notBefore = emptyMap(), missedLast = 0))
    }

    fun dismissMissed() = update { d -> d.copy(state = d.state.copy(missedLast = 0)) }

    fun finishSetup(cfg: PassConfig) = update(refreeze = true, reref = true) { d ->
        d.copy(config = cfg.copy(setupDone = true, createdDay = if (cfg.createdDay > 0) cfg.createdDay else todayEpoch()))
    }

    fun reopenSetup() = update { d -> d.copy(config = d.config.copy(setupDone = false)) }

    fun resetAll() = update(refreeze = true, reref = true) { d -> PassData(d.config.copy(setupDone = false)) }

    companion object {
        @Volatile private var instance: PassController? = null
        fun get(ctx: Context): PassController = instance ?: synchronized(this) {
            instance ?: PassController(ctx.applicationContext).also { instance = it }
        }

        /** Tests: a fresh controller. */
        internal fun resetForTest() { instance = null }

        fun defaultExamDay(ctx: Context): Long = runCatching { com.example.ui.calm.konkoor1406EpochDay(ctx) }.getOrDefault(LocalDate.of(2027, 7, 2).toEpochDay())
    }
}

/** One-time seed from the previous (Moalem28-style hourly) planner: its file is only read. */
object PassMigration {
    fun fromOldPlanner(app: Context, c: PassContent): PassData? {
        val f = java.io.File(app.filesDir, "m28_planner.json")
        if (!f.isFile) return null
        val old = ir.konkur.planner.m28.M28PlannerJson.decode(f.readText()) ?: return null
        return fromOld(old, c, PassController.defaultExamDay(app))
    }

    /** Pure mapping (unit-tested). */
    fun fromOld(old: ir.konkur.planner.m28.PlannerData, c: PassContent, defaultExam: Long): PassData {
        val oc = old.config
        val exam = ir.konkur.planner.m28.Jalali.parse(oc.examDate)?.toEpochDay()
        val hours = (0..6).map { wd ->
            val p = oc.days.getOrNull(wd) ?: ir.konkur.planner.m28.DayProfile()
            val cap = runCatching { ir.konkur.planner.m28.PlanEngine.capacityOf(p, null, oc) }.getOrDefault(0)
            ((cap + 7) / 15 * 15).coerceIn(0, 16 * 60)
        }
        val levels = oc.levels.filterKeys { it in c.subjectById }.mapValues { it.value.coerceIn(-1, 1) }
        val done = HashMap<String, DoneRec>()
        val known = HashMap<String, Long>()
        val byLesson = old.log.values.filter { it.key.startsWith("les:") && it.status == ir.konkur.planner.m28.LogStatus.DONE }
            .groupBy { it.key.removePrefix("les:").substringBefore(':') }
        byLesson.forEach { (lid, entries) ->
            if (lid !in c.lessonById) return@forEach
            val n = entries.first().key.substringAfterLast("of").toIntOrNull() ?: 1
            if (entries.size >= n) known[lid] = entries.maxOf { it.date }
            else entries.forEach { e -> done["S:$lid:old:${e.key.substringAfterLast(':')}"] = DoneRec(e.date, lid, SKind.STUDY, e.minutes.coerceAtLeast(0)) }
        }
        old.log.values.filter { it.key.startsWith("lt:") && it.status == ir.konkur.planner.m28.LogStatus.DONE }.forEach { e ->
            val lid = e.key.removePrefix("lt:")
            if (lid in c.lessonById) done["T:$lid"] = DoneRec(e.date, lid, SKind.TEST, e.minutes.coerceAtLeast(0))
        }
        val cfg = PassConfig(
            setupDone = false,
            examDay = exam ?: defaultExam,
            examFromTable = exam == null,
            weekdayMinutes = if (hours.sum() > 0) hours else PassConfig().weekdayMinutes,
            levels = levels,
            createdDay = oc.createdDay,
        )
        return PassData(cfg, PassState(done = done, known = known))
    }
}

/** Finals of a session from the table, as the planner's per-subject config. */
fun finalsFromTable(table: KonkurTable?, session: String, grades: Set<Int>, subjects: Collection<String>): Map<String, FinalCfg> {
    if (table == null) return emptyMap()
    val out = LinkedHashMap<String, FinalCfg>()
    // one entry per exam («subject@grade»): a subject with a grade-11 and a grade-12 exam gets two deadlines
    for (g in grades.sortedDescending()) {
        table.finals.filter { it.session == session && it.grade == g && it.subjectId != null && it.subjectId in subjects }.forEach { f ->
            val sid = f.subjectId!!
            parseJalali(f.jalali)?.let { out["$sid@$g"] = FinalCfg(it, g, f.farje) }
        }
    }
    return out
}
