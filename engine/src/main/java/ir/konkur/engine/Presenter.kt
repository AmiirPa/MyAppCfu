package ir.konkur.engine

import kotlin.math.roundToInt

/**
 * v3: short, clean texts for list rows, widgets and notifications. shortTitle ≤ 28 chars, shortDetail ≤ 40 chars,
 * fullDetail = the complete instruction; none of them has parentheses, teacher or course names.
 */
object Presenter {
    const val TITLE_MAX = 28
    const val DETAIL_MAX = 40

    private val SHORT = mapOf(
        "math" to "ریاضی", "literature" to "فنون ادبی", "arabic" to "عربی", "history" to "تاریخ", "geography" to "جغرافیا",
        "sociology" to "جامعه‌شناسی", "philosophy_logic" to "فلسفه و منطق", "economy" to "اقتصاد", "psychology" to "روان‌شناسی",
        "farsi" to "فارسی", "dini" to "دینی", "english" to "زبان", "negaresh" to "نگارش", "salamat" to "سلامت", "all" to "",
        "hoosh_moallemi" to "هوش معلمی", "talim_tarbiat" to "تعلیم و تربیت")

    fun subjectShort(sid: String?, data: StudyData? = null): String =
        SHORT[sid] ?: sid?.let { id -> data?.subjectById?.get(id)?.title?.let { Tone.clean(it) } } ?: ""

    private fun lessonsOf(p: Portion): List<Int> = p.lessons.ifEmpty { listOfNotNull(p.lessonN) }

    private fun lessonText(ns: List<Int>): String = when {
        ns.isEmpty() -> ""
        ns.size == 1 -> "درس ${Fa.digits(ns[0])}"
        else -> "درس ${ns.dropLast(1).joinToString("، ") { Fa.digits(it) }} و ${Fa.digits(ns.last())}"
    }

    private fun grade(p: Portion, data: StudyData?): String =
        p.bookId?.let { data?.bookById?.get(it)?.grade }?.takeIf { it in 10..12 }?.let { " ${Fa.digits(it)}" } ?: ""

    /** «منطق ۱۰» for the portion's book (null when it has no grade-10..12 book) */
    private fun bookLabel(p: Portion, data: StudyData?, tiny: Boolean = false): String? =
        p.bookId?.let { data?.bookById?.get(it) }?.let { Grades.shortLabel(it, tiny) }

    /** lessons as «درس ۲» / «درس ۲ و ۳» / «درس ۲ تا ۵» */
    private fun lessonTextCompact(ns: List<Int>): String = when {
        ns.size >= 3 && ns.zipWithNext().all { (a, b) -> b == a + 1 } -> "درس ${Fa.digits(ns.first())} تا ${Fa.digits(ns.last())}"
        ns.size > 3 -> "درس ${Fa.digits(ns.first())} تا ${Fa.digits(ns.last())}"
        else -> lessonText(ns)
    }

    /**
     * v5: builds «‹prefix› ‹subject grade› · ‹lessons›» within [max] chars: drops the dot, shortens the subject, then the
     * prefix — the grade and the lesson numbers are never cut.
     */
    fun fit(prefix: String, label: String, lessons: String, max: Int = TITLE_MAX, tinyLabel: String? = null): String {
        val cands = buildList {
            val labels = listOfNotNull(label, tinyLabel).distinct()
            for (lb in labels) {
                add(listOf(prefix, lb).filter { it.isNotBlank() }.joinToString(" ") + if (lessons.isNotBlank()) " · $lessons" else "")
                add(listOf(prefix, lb, lessons).filter { it.isNotBlank() }.joinToString(" "))
            }
            for (lb in labels) add(listOf(lb, lessons).filter { it.isNotBlank() }.joinToString(" "))
        }
        return (cands.firstOrNull { it.length <= max } ?: cands.last()).replace("  ", " ").trim()
    }

    private fun foundationLabel(p: Portion): String {
        // «پیش‌نیاز — عربی هفتم — اسم: …» → «پایهٔ عربی هفتم»
        val t = Tone.clean(p.title).removePrefix("پیش‌نیاز — ").substringBefore(" — ").trim()
        return if (t.isNotBlank() && t.length <= 22) "پایهٔ $t" else "پایهٔ ${subjectShort(p.subjectId)}"
    }

    fun portionShortTitle(p: Portion, data: StudyData? = null): String {
        val s = subjectShort(p.subjectId, data)
        val ns = lessonsOf(p)
        val ls = lessonTextCompact(ns)
        val lb = bookLabel(p, data) ?: s
        val tiny = bookLabel(p, data, tiny = true)
        val pre = p.itemId.startsWith("pre:")
        val t = when (p.kind) {
            TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.PREREQ, TaskKind.FINAL_PREP ->
                if (pre) foundationLabel(p) else if (p.itemId.startsWith("fx:")) fit("امتحان کامل", lb, "", tinyLabel = tiny) else fit("", lb, ls, tinyLabel = tiny)
            TaskKind.VIDEO -> if (pre) "فیلم " + foundationLabel(p) else fit("فیلم", lb, ls, tinyLabel = tiny)
            TaskKind.TEST_TALIFI -> fit("تست", lb, ls, tinyLabel = tiny)
            TaskKind.TEST_KONKUR -> fit("تست کنکور", s, "")
            TaskKind.ANALYSIS -> if (s.isEmpty()) "تحلیل آزمون" else fit("تحلیل تست", lb, ls, tinyLabel = tiny)
            TaskKind.REVIEW -> fit("مرور", lb, ls, tinyLabel = tiny)
            TaskKind.HOMEWORK -> if (ls.isNotEmpty()) fit("تکلیف", lb, ls, tinyLabel = tiny) else "تکلیف شب"
            TaskKind.TASHRIHI -> fit("تشریحی", lb, ls, tinyLabel = tiny)
            TaskKind.MICRO -> Tone.clean(p.title)
            TaskKind.MOCK_EXAM -> "آزمون جامع"
            TaskKind.MINI_TEST -> "آزمونک $s".trim()
            TaskKind.WEEKLY_REVIEW -> "مرور هفتگی $s".trim()
            TaskKind.MONTHLY_REVIEW -> "مرور ماهانه $s".trim()
            TaskKind.ERROR_NOTEBOOK -> "دفتر خطا"
            TaskKind.DRILL -> Tone.clean(p.title)
            TaskKind.SKIM -> fit("تورق سریع", lb, "", tinyLabel = tiny)
            TaskKind.INSTITUTE_EXAM -> "آزمون"
        }
        return Tone.shorten(t.replace("  ", " ").trim(), TITLE_MAX)
    }

    fun portionShortDetail(p: Portion): String {
        val m = "${Fa.digits(p.minutes)} دقیقه"
        val t = when {
            p.kind == TaskKind.VIDEO && p.videoFrom != null -> "فیلم: دقیقه\u00A0${Fa.digits(p.videoFrom)}\u00A0تا\u00A0${Fa.digits(p.videoTo ?: p.videoFrom)} · با مکث و یادداشت"
            p.pages.isNotEmpty() -> "ص ${Fa.digits(p.pages.first())} تا ${Fa.digits(p.pages.last())} · ${Fa.digits(p.pages.size)} صفحه"
            p.kind.isTest && p.tests != null -> "${Fa.digits(p.tests)} تست · $m"
            p.kind == TaskKind.ANALYSIS && p.tests != null -> "${Fa.digits(p.tests)} تست · $m"
            p.kind == TaskKind.REVIEW -> "مرور فعال · $m"
            p.kind == TaskKind.HOMEWORK -> "بدون کتاب · $m"
            p.kind == TaskKind.MICRO -> "اختیاری · $m"
            else -> m
        }
        return Tone.shorten(t, DETAIL_MAX)
    }

    fun decoratePortion(p: Portion, data: StudyData? = null, level: Level = Level.MEDIUM): Portion {
        val title = Tone.unparen(p.title)
        val detail = Tone.unparen(p.detail)
        val steps = if (p.steps.isNotEmpty() && p.steps.sumOf { it.minutes } == p.minutes) p.steps else Steps.forPortion(p, data, level)
        val imp = Importance.of(p, data)
        return p.copy(title = title, detail = detail, fullDetail = detail, shortTitle = portionShortTitle(p, data), shortDetail = portionShortDetail(p), steps = steps, importance = imp)
    }

    fun blockShortTitle(b: PlannedBlock, ps: List<Portion>, data: StudyData?): String {
        val s = subjectShort(b.subjectId, data)
        val main = ps.firstOrNull { it.kind != TaskKind.REVIEW } ?: ps.firstOrNull()
        val t = when {
            ps.any { it.session == "review_prev" } && ps.any { it.session == "tests_prev" } -> ps.first { it.session == "review_prev" }.let { rp ->
                fit("مرور و تست", bookLabel(rp, data) ?: s, lessonTextCompact(lessonsOf(rp)), tinyLabel = bookLabel(rp, data, true)) }
            (b.kind == TaskKind.WEEKLY_REVIEW || b.kind == TaskKind.MONTHLY_REVIEW || b.kind == TaskKind.MINI_TEST) && ps.map { it.subjectId }.distinct().size > 1 -> when (b.kind) {
                TaskKind.MINI_TEST -> "آزمونک هفته · ${Fa.digits(ps.sumOf { it.tests ?: 0 })} تست"
                TaskKind.WEEKLY_REVIEW -> "مرور هفتگی · ${Fa.digits(ps.map { it.subjectId }.distinct().size)} درس"
                else -> "مرور ماهانه · ${Fa.digits(ps.map { it.subjectId }.distinct().size)} درس" }
            b.kind == TaskKind.HOMEWORK -> "تکلیف شب"
            b.kind == TaskKind.MICRO -> if (b.title.contains("انتظار")) "کار سبک وقت انتظار" else "مرور سریع حفظیات (صبح)"
            b.kind == TaskKind.MOCK_EXAM -> if (b.title.contains("۲")) "آزمون جامع دفترچهٔ ۲" else "آزمون جامع دفترچهٔ ۱"
            ps.size == 1 || b.subjectId == null -> main?.let { portionShortTitle(it, data) } ?: Tone.clean(b.title)
            else -> {
                val reads = ps.filter { it.kind == TaskKind.READ_TEXTBOOK || it.kind == TaskKind.VIDEO }
                val ls = reads.flatMap { lessonsOf(it) }.distinct()
                val r0 = reads.firstOrNull { it.bookId != null }
                val lb = r0?.let { bookLabel(it, data) } ?: s
                val tiny = r0?.let { bookLabel(it, data, true) }
                when {
                    r0 == null && reads.any { it.itemId.startsWith("pre:") } -> portionShortTitle(reads.first(), data)
                    reads.any { it.kind == TaskKind.VIDEO } -> fit("فیلم و مطالعه", lb, lessonTextCompact(ls), tinyLabel = tiny)
                    ls.isNotEmpty() && ps.any { it.kind.isTest } -> fit("", lb, lessonTextCompact(ls) + " و تست", tinyLabel = tiny)
                    ls.isNotEmpty() -> fit("", lb, lessonTextCompact(ls), tinyLabel = tiny)
                    else -> main?.let { portionShortTitle(it, data) } ?: s
                }
            }
        }
        return Tone.shorten(t.replace("  ", " ").trim(), TITLE_MAX)
    }

    fun blockShortDetail(b: PlannedBlock, ps: List<Portion>): String {
        val parts = mutableListOf<String>()
        val pages = ps.sumOf { it.pages.size }
        val tests = ps.filter { it.kind.isTest }.sumOf { it.tests ?: 0 }
        if (pages > 0) parts += "${Fa.digits(pages)} صفحه"
        if (tests > 0) parts += "${Fa.digits(tests)} تست"
        val vid = ps.firstOrNull { it.kind == TaskKind.VIDEO && it.videoFrom != null }
        if (vid != null) parts += "فیلم دقیقه\u00A0${Fa.digits(vid.videoFrom!!)}\u00A0تا\u00A0${Fa.digits(vid.videoTo ?: vid.videoFrom)}"
        if (b.kind == TaskKind.ANALYSIS) parts += "تحلیل و دفتر خطا"
        if (b.optional) parts += "اختیاری"
        parts += "${Fa.digits(b.minutes)} دقیقه"
        return Tone.shorten(parts.joinToString(" · "), DETAIL_MAX)
    }

    fun decorate(b: PlannedBlock, data: StudyData? = null, level: (String) -> Level = { Level.MEDIUM }): PlannedBlock {
        val ps = b.portions.map { decoratePortion(it, data, level(it.subjectId)) }
        val full = ps.joinToString(" | ") { "${it.title}: ${it.detail}" }
        val act = b.activity ?: Breaks.activityOf(b, ps)
        return b.copy(title = blockLongTitle(b, ps, data), portions = ps, note = b.note?.let { Tone.unparen(it) },
            shortTitle = blockShortTitle(b, ps, data), shortDetail = blockShortDetail(b, ps), fullDetail = full,
            steps = if (b.steps.isNotEmpty()) b.steps else ps.flatMap { it.steps }, activity = act,
            breakTip = b.breakTip ?: Breaks.tip(act, b.breakAfter, b.longBreak), importance = ps.maxOfOrNull { it.importance } ?: 0)
    }

    /**
     * v5: long title with subject + grade + lesson, e.g. «ریاضی و آمار دهم — درس ۲ · مطالعه + تست»; blocks without a
     * book keep their own title (parentheses removed).
     */
    fun blockLongTitle(b: PlannedBlock, ps: List<Portion>, data: StudyData?): String {
        val withBook = ps.filter { it.bookId != null && it.kind != TaskKind.REVIEW || it.session == "review_prev" && it.bookId != null }
        val books = withBook.mapNotNull { p -> p.bookId?.let { data?.bookById?.get(it) } }.distinctBy { it.id }
        if (books.size != 1 || b.kind == TaskKind.HOMEWORK || b.kind == TaskKind.MICRO) return Tone.unparen(b.title)
        val ls = withBook.flatMap { lessonsOf(it) }.distinct().sorted()
        val kinds = ps.map { it.kind }.distinct().joinToString(" + ") { when (it) { TaskKind.READ_TEXTBOOK -> "مطالعه"; TaskKind.TEST_TALIFI -> "تست"; else -> it.fa } }
        val label = Texts.bookShort(books[0])
        return Tone.unparen(listOf(label, lessonTextCompact(ls)).filter { it.isNotBlank() }.joinToString(" — ") + " · " + kinds)
    }

    /** notification text for a block: title = shortTitle, body = «تا ‹end› · ‹output›» (audit 23: one line, no repeated duration) */
    data class Notice(val title: String, val body: String, val silent: Boolean = false)

    fun notice(b: PlannedBlock, kind: String = "start"): Notice {
        val bb = if (b.shortTitle.isBlank()) decorate(b) else b
        val title = Tone.shorten(when (kind) { "end" -> "پایان ${bb.shortTitle}"; else -> bb.shortTitle }, TITLE_MAX + 2)
        val ps = bb.portions
        val pages = ps.sumOf { it.pages.size }
        val tests = ps.filter { it.kind.isTest }.sumOf { it.tests ?: 0 }
        val out = when {
            kind == "end" && bb.breakAfter > 0 -> "${Fa.digits(bb.breakAfter)} دقیقه استراحت"
            pages > 0 -> "${Fa.digits(pages)} صفحه"
            tests > 0 -> "${Fa.digits(tests)} تست"
            ps.any { it.kind == TaskKind.VIDEO } -> "فیلم با مکث و یادداشت"
            bb.kind == TaskKind.ANALYSIS -> "تحلیل و دفتر خطا"
            bb.kind.isReview -> "مرور فعال بدون کتاب"
            bb.kind == TaskKind.HOMEWORK -> "بدون کتاب"
            else -> ""
        }
        val body = Tone.shorten(listOf("تا ${Fa.clock(bb.end)}", out).filter { it.isNotBlank() }.joinToString(" · "), DETAIL_MAX)
        return Notice(title, body, silent = bb.optional || bb.kind == TaskKind.MICRO)
    }

    @Suppress("unused") private fun r(x: Double) = x.roundToInt()
}
