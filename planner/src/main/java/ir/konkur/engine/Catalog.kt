package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * One schedulable piece of work in a subject queue. Amounts are pages (reading), tests, video minutes or plain minutes.
 * Simulation state ([doneAmt]) is mutable; a fresh catalog is built for every plan.
 */
internal class WorkUnit(
    val id: String,
    val kind: TaskKind,
    val subjectId: String,
    val pass: Int,
    val title: String,
    val book: Book? = null,
    val lesson: Lesson? = null,
    val scope: Scope = Scope.KONKUR,
    val pages: List<Int> = emptyList(),
    val minPerPage: Double = 0.0,
    val tests: Int = 0,
    val perTest: Double = 0.0,
    val source: String? = null,
    val booklet: PastBooklet? = null,
    val qFrom: Int? = null,
    val timed: Boolean = false,
    val footage: Int = 0,
    val watch: Double = 1.5,
    val timeMinutes: Double = 0.0,
    val analysisRatio: Double = 0.0,
    val url: String? = null,
    /** reading of a lesson (pass ≥ 1) → spaced reviews when finished */
    val reviewable: Boolean = false,
    /** free text instruction for time-based units */
    val instruction: String? = null,
    val note: String? = null
) {
    val totalAmt: Double = when {
        pages.isNotEmpty() -> pages.size.toDouble()
        tests > 0 -> tests.toDouble()
        footage > 0 -> footage.toDouble()
        else -> timeMinutes
    }
    val unitCost: Double = when {
        pages.isNotEmpty() -> minPerPage
        tests > 0 -> perTest
        footage > 0 -> watch
        else -> 1.0
    }
    val totalMinutes: Double get() = totalAmt * unitCost
    var doneAmt = 0.0
    val remainingAmt: Double get() = (totalAmt - doneAmt).coerceAtLeast(0.0)
    val remainingMinutes: Double get() = remainingAmt * unitCost
    val finished: Boolean get() = remainingAmt < 1e-6
    /** amount already done before the plan started (from progress) */
    var doneAtStart = 0.0
    /** قلم‌چی-aligned deadline of this unit (pass 1), after level spreading */
    var targetDay: Long? = null
    val isTestUnit: Boolean get() = tests > 0
}

/** A queue of units with its own deadline curve (main syllabus, نهایی stream, تورق). */
internal class Track(
    val id: String,
    val subjectId: String,
    val units: List<WorkUnit>,
    /** first day this track may be scheduled (null = any) */
    val windowStart: Long,
    /** day the track should be finished */
    val windowEnd: Long,
    val kindLabel: String
) {
    var cursor = 0
    var scheduled = 0.0
    var scheduledAligned = 0.0
    /** prefix of (targetDay, minutes) for aligned units, sorted by day */
    var aligned: List<Pair<Long, Double>> = emptyList()
    fun alignedTarget(day: Long): Double = aligned.takeWhile { it.first <= day }.sumOf { it.second }
    /** remaining minutes when the simulation starts (set after progress is applied) */
    var remainingAtStart: Double = 0.0
    /* v5: parallel grade streams inside the first pass (foundation = stream 0, then grades 10/11/12) */
    var streamed = false
    /** may this unit start now? (cross-stream prerequisites, memory-subject test delay) */
    var allow: (WorkUnit) -> Boolean = { true }
    /** v9 row 51: a unit whose reserved time is over (pass 1 after its share) or whose lesson has no first reading yet */
    var cut: (WorkUnit) -> Boolean = { false }
    /** v10 (fix 1): a later-pass unit whose previous pass of the same lesson ended long enough ago (it goes before new pass-1 lessons) */
    var ripe: (WorkUnit) -> Boolean = { false }
    /** v10 (fix 1): the first later-pass unit (pass ≥ 2) that may start now — per-lesson barrier, no global one */
    private fun laterUnit(ripeOnly: Boolean): WorkUnit? = (cursor until units.size).asSequence().map { units[it] }
        .firstOrNull { it.pass >= 2 && !it.finished && !cut(it) && allow(it) && (!ripeOnly || it.doneAmt > 0 || ripe(it)) }
    private val p1: List<WorkUnit> by lazy { units.filter { it.pass <= 1 } }
    private val WorkUnit.lessonKey: String? get() = if (book != null && lesson != null) "${book.id}:${lesson.n}" else if (id.startsWith("pre:")) id.substringBeforeLast(':') else null
    private val p1Streams: Map<Int, List<WorkUnit>> by lazy { p1.groupBy { it.book?.grade ?: 0 } }
    private val p1Total: Map<Int, Double> by lazy { p1Streams.mapValues { e -> e.value.sumOf { it.totalMinutes }.coerceAtLeast(1.0) } }

    /** v13.2 capacity-first (FitAll): the earliest-deadline unit of this track that may start now (replaces the stream order) */
    var picker: (() -> WorkUnit?)? = null

    fun next(): WorkUnit? {
        while (cursor < units.size && units[cursor].finished) cursor++
        picker?.let { return it() }
        // v6: the gate (book at this place, weekly video cap, نهایی reading first) applies to every track;
        // an always-open gate gives the old cursor order
        if (!streamed) return (cursor until units.size).asSequence().map { units[it] }.firstOrNull { !it.finished && !cut(it) && allow(it) }
        val left = p1.filter { !it.finished && !cut(it) }
        if (left.isEmpty()) return (cursor until units.size).asSequence().map { units[it] }.firstOrNull { !it.finished && !cut(it) && allow(it) }
        // head of a stream = its first unit that may start: earlier units of the same lesson done, prerequisites met
        // (a blocked lesson lets a later free lesson of the same grade go first)
        fun okHere(us: List<WorkUnit>, u: WorkUnit): Boolean {
            if (u.finished || !allow(u)) return false
            val k = u.lessonKey ?: return true
            return us.takeWhile { it !== u }.none { it.lessonKey == k && !it.finished }
        }
        val heads = p1Streams.mapNotNull { (s, us) -> us.firstOrNull { okHere(us, it) }?.let { s to it } }
        // v10 (fix 1): while every pass-1 head waits (prerequisite chain, new-lesson cap), the later passes of lessons whose
        // previous pass is done go on — the global «all of pass 1 first» barrier is gone
        if (heads.isEmpty()) return laterUnit(false)
        // 1) a grade stream not touched yet (no grade left behind), 2) a started lesson (no fragments), 3) the furthest-behind stream
        // 0) the foundation (پیش‌نیاز) opens the subject
        heads.firstOrNull { (s, _) -> s == 0 && p1Streams.getValue(0).none { it.doneAmt > 0 } }?.let { return it.second }
        heads.firstOrNull { (s, _) -> s != 0 && p1Streams.getValue(s).none { it.doneAmt > 0 } }?.let { return it.second }
        left.firstOrNull { it.doneAmt > 0 && allow(it) }?.let { return it }
        // v10 (fix 1): a ripe later pass (previous pass ended ≥ laterPassRipeDays ago) or one already started comes next
        laterUnit(true)?.let { return it }
        return heads.minBy { (s, _) ->
            val done = p1Streams.getValue(s).sumOf { it.totalMinutes - it.remainingMinutes } / p1Total.getValue(s)
            (if (s == 0) done * 0.5 else done) + s * 1e-4
        }.second
    }
    fun peekAfter(u: WorkUnit): WorkUnit? {
        val i = units.indexOf(u)
        return units.drop(i + 1).firstOrNull { !it.finished }
    }
    val remaining: Double get() = units.sumOf { it.remainingMinutes }
    /** every unit finished (a stream blocked by a prerequisite is not empty) */
    val empty: Boolean get() = units.all { it.finished }
}

/** Per-subject planning context. */
internal class SubjectCtx(
    val subject: Subject,
    val level: Level,
    val priority: Double,
    val heaviness: Double,
    val tracks: MutableList<Track> = mutableListOf()
) {
    val id: String get() = subject.id
    var lastMainDay: Long = Long.MIN_VALUE / 4
    var minutesScheduled = 0.0
    /** simulated study minutes (no video/foundation) and practice minutes (tests + analysis + تشریحی), for the test-share rule */
    var studyMin = 0.0
    var practiceMin = 0.0
    /** v3: lessons read in earlier sessions, waiting for the consolidation step (review + tests) of the next session */
    val consolQueue: MutableList<Pair<WorkUnit, Long>> = mutableListOf()
}

internal object Texts {
    fun pagesText(pages: List<Int>): String {
        if (pages.isEmpty()) return ""
        val ranges = mutableListOf<IntRange>()
        var s = pages[0]; var p = pages[0]
        for (x in pages.drop(1)) { if (x == p + 1) p = x else { ranges += s..p; s = x; p = x } }
        ranges += s..p
        return ranges.joinToString(" و ") { if (it.first == it.last) Fa.digits(it.first) else "${Fa.digits(it.first)} تا ${Fa.digits(it.last)}" }
    }

    /** v5: «‹subject› ‹grade word›» e.g. «ریاضی و آمار دهم», «علوم و فنون ادبی یازدهم» (no parentheses, never the book number) */
    fun bookShort(b: Book): String = Grades.longLabel(b) ?: Tone.clean(Fa.text(b.title.substringBefore(" (ویژه").substringBefore("، زبان قرآن").let {
        if (b.title.contains("زبان قرآن")) "عربی " + b.title.substringAfter("زبان قرآن").substringBefore(" (ویژه").trim() else it
    }.trim()))

    fun minutes(x: Double): String = if (x >= 10 || x == x.roundToInt().toDouble()) Fa.digits(x.roundToInt()) else Fa.digits(((x * 10).roundToInt() / 10.0).toString()).replace('.', '٫')
}

/** Built-in foundation (پیش‌نیاز) syllabus for students who start from zero. Topic lists of the official middle-school books. */
internal object Foundation {
    data class Topic(val title: String, val videoMin: Int, val practiceMin: Int, val instruction: String)

    val MATH = listOf(
        Topic("ریاضی هفتم — عددهای صحیح و جمع و تفریق و ضرب آن‌ها", 60, 50, "فصل «عددهای صحیح» ریاضی هفتم: مثال‌ها و کار در کلاس را خودت حل کن."),
        Topic("ریاضی هفتم — جبر و معادله (عبارت جبری، معادلهٔ ساده)", 70, 60, "فصل «جبر و معادله» ریاضی هفتم: همهٔ تمرین‌های پایان فصل."),
        Topic("ریاضی هفتم و هشتم — توان، جذر و ترتیب عملیات", 60, 50, "فصل «توان و جذر» هفتم و هشتم: تمرین‌های کتاب."),
        Topic("ریاضی هشتم — عددهای گویا و کسرها", 60, 50, "فصل «عددهای صحیح و گویا» ریاضی هشتم: جمع، ضرب و تقسیم کسرها."),
        Topic("ریاضی هشتم — جبر و معادله (ساده کردن، حل معادله)", 70, 60, "فصل «جبر و معادله» ریاضی هشتم: کار در کلاس و تمرین‌ها."),
        Topic("ریاضی هفتم و هشتم — آمار و احتمال مقدماتی", 60, 45, "فصل «آمار و احتمال» هفتم و هشتم: میانگین، نمودار و احتمال ساده."),
        Topic("ریاضی نهم — مجموعه‌ها", 60, 45, "فصل «مجموعه‌ها» ریاضی نهم."),
        Topic("ریاضی نهم — عددهای حقیقی و توان و ریشه", 70, 60, "فصل‌های «عددهای حقیقی» و «توان و ریشه» ریاضی نهم."),
        Topic("ریاضی نهم — عبارت‌های جبری، اتحادها و تجزیه", 80, 70, "فصل «عبارت‌های جبری» ریاضی نهم: اتحادها و تجزیه."),
        Topic("ریاضی نهم — خط و معادله‌های خطی (شیب، رسم خط)", 70, 60, "فصل «خط و معادله‌های خطی» ریاضی نهم."),
        Topic("ریاضی نهم — عبارت‌های گویا و حل معادله", 60, 50, "فصل «عبارت‌های گویا» ریاضی نهم.")
    )
    val ARABIC = listOf(
        Topic("عربی هفتم — اسم: مفرد، مثنی، جمع؛ اسم اشاره", 60, 45, "عربی هفتم درس‌های ۱ تا ۴: جدول‌ها و تمرین‌ها."),
        Topic("عربی هفتم — کلمات پرسشی، ضمیرها و فعل ماضی", 70, 50, "عربی هفتم درس‌های ۵ تا ۱۰: صرف ماضی را بنویس و حفظ کن."),
        Topic("عربی هشتم — فعل مضارع، امر و نهی", 70, 55, "عربی هشتم: صرف مضارع، امر و نهی را بنویس."),
        Topic("عربی هشتم — نفی، مستقبل و اعداد", 60, 45, "عربی هشتم: فعل منفی، آینده و اعداد اصلی و ترتیبی."),
        Topic("عربی نهم — جمع‌بندی صرف فعل و وزن کلمات (فاعل، مفعول، مصدر)", 70, 55, "عربی نهم: صرف کامل فعل و وزن‌ها؛ لغت‌های کتاب."),
        Topic("عربی نهم — جملهٔ اسمیه و فعلیه، ترجمهٔ جمله", 60, 50, "عربی نهم: ترجمهٔ جمله‌های کتاب به فارسی.")
    )
    val ENGLISH = listOf(
        Topic("Prospect 1 — الفبا، تلفظ و جمله با فعل «بودن»", 60, 45, "Prospect 1: درس‌های ۱ تا ۴; واژه‌ها را با تلفظ تکرار کن."),
        Topic("Prospect 1 و Prospect 2 — ضمیرها، حال ساده و کلمات پرسشی", 60, 45, "Prospect 1–2: جمله‌سازی با حال ساده."),
        Topic("Prospect 2 — حال استمراری، گذشتهٔ ساده و اعداد", 60, 45, "Prospect 2: گذشتهٔ ساده و استمراری."),
        Topic("Prospect 3 — آینده، صفت‌ها و مقایسه، واژگان پایه", 60, 45, "Prospect 3: درس‌های ۱ تا ۶؛ ۳۰ لغت در هر جلسه.")
    )
    val AROZ = listOf(
        Topic("عروض پایه — هجا، تقطیع و خط عروضی", 60, 45, "از علوم و فنون دهم: درس‌های وزن؛ ۱۰ بیت را هجابندی کن.")
    )
}


/** v5: grade labels for every title (subject + grade + lesson) */
object Grades {
    private val LONG = linkedMapOf("riazi" to "ریاضی و آمار", "fonoon" to "علوم و فنون ادبی", "arabi" to "عربی", "tarikh" to "تاریخ", "joghrafi" to "جغرافیا",
        "jameeh" to "جامعه‌شناسی", "eqtesad" to "اقتصاد", "mantegh" to "منطق", "falsafe" to "فلسفه", "ravan" to "روان‌شناسی", "farsi" to "فارسی",
        "dini" to "دین و زندگی", "english" to "انگلیسی", "negaresh" to "نگارش", "salamat" to "سلامت و بهداشت")
    private val SHORT = mapOf("riazi" to "ریاضی", "fonoon" to "فنون", "arabi" to "عربی", "tarikh" to "تاریخ", "joghrafi" to "جغرافیا",
        "jameeh" to "جامعه‌شناسی", "eqtesad" to "اقتصاد", "mantegh" to "منطق", "falsafe" to "فلسفه", "ravan" to "روان‌شناسی", "farsi" to "فارسی",
        "dini" to "دینی", "english" to "زبان", "negaresh" to "نگارش", "salamat" to "سلامت")
    /** even shorter, only when a short title would not fit */
    private val TINY = mapOf("jameeh" to "جامعه", "ravan" to "روان", "joghrafi" to "جغرافی", "salamat" to "سلامت", "eqtesad" to "اقتصاد")

    fun word(g: Int): String = when (g) { 7 -> "هفتم"; 8 -> "هشتم"; 9 -> "نهم"; 10 -> "دهم"; 11 -> "یازدهم"; 12 -> "دوازدهم"; else -> "" }

    private fun prefix(id: String): String? = LONG.keys.firstOrNull { id.startsWith(it) && id.drop(it.length).take(2).all { c -> c.isDigit() } }

    fun longLabel(b: Book): String? { val p = prefix(b.id) ?: return null; if (b.grade !in 10..12) return null; return "${LONG.getValue(p)} ${word(b.grade)}" }
    /** «منطق ۱۰», «جامعه‌شناسی ۱۲» */
    fun shortLabel(b: Book, tiny: Boolean = false): String? { val p = prefix(b.id) ?: return null; if (b.grade !in 10..12) return null
        return "${(if (tiny) TINY[p] else null) ?: SHORT.getValue(p)} ${Fa.digits(b.grade)}" }
}
