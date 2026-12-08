package ir.konkur.engine

import kotlinx.serialization.json.*

/* ------------------------------------------------------------------
 * Content data (books.json / exam.json / holidays.json / methodology.json)
 * Parsing is deliberately tolerant: every field may be missing, null, a string
 * instead of a number, or wrapped in an object. Nothing here throws on bad data;
 * problems are collected in [StudyData.problems].
 * ------------------------------------------------------------------ */

enum class SectionType(val key: String, val fa: String) {
    DARSNAME("darsname", "درسنامه"),
    KAR_DAR_KELAS("kar_dar_kelas", "کار در کلاس"),
    TAMRIN("tamrin", "تمرین"),
    FAALIAT("fa'aliat", "فعالیت"),
    KHODARZYABI("khodarzyabi", "خودارزیابی"),
    MOTALE_AZAD("motale_azad", "مطالعه آزاد"),
    OTHER("other", "سایر");

    companion object {
        fun of(s: String?): SectionType {
            val k = s?.trim()?.lowercase()?.replace("’", "'") ?: return OTHER
            return entries.firstOrNull { it.key == k || it.name.lowercase() == k }
                ?: if (k.startsWith("fa")) FAALIAT else OTHER
        }
    }
}

data class Section(
    val type: SectionType,
    val startPage: Int,
    val endPage: Int,
    val mustRead: Boolean,
    val note: String?,
    /** null = not stated (inherit [mustRead] when the book is in that exam) */
    val mustReadKonkur: Boolean? = null,
    val mustReadNahaei: Boolean? = null
) {
    val pages: Int get() = (endPage - startPage + 1).coerceAtLeast(1)
}

data class Lesson(
    val n: Int,
    val title: String,
    val startPage: Int,
    val endPage: Int,
    val pages: Int,
    val difficulty: Int,
    val sections: List<Section>,
    val minutesByLevel: Map<Level, Int>,
    val konkurWeight: Int,
    val notes: String?,
    val chapter: String? = null,
    val estKonkurQuestions: Double? = null,
    /** false for virtual lessons (e.g. Farhangian topics) that have no page numbers */
    val pagesKnown: Boolean = true,
    /** topic tag, e.g. "aroz" for عروض و قافیه lessons of علوم و فنون ادبی */
    val topic: String? = null,
    /** pages excluded from the Konkur («حذفیات») */
    val excludedPages: Set<Int> = emptySet(),
    /** the whole lesson is out of the Konkur */
    val excludedWhole: Boolean = false,
    val exclusionNotes: List<String> = emptyList(),
    /** pdf page = printed page + offset (from start_pdf_page - start_page, else the book offset) */
    val pdfOffset: Int = 0,
    /** pages to read for the Konkur, in order (sections + exclusions applied at load time) */
    val konkurPages: List<Int> = emptyList(),
    /** pages to read for the نهایی exam, in order */
    val nahaeiPages: List<Int> = emptyList(),
    /** raw "excluded" flag of books.json: "both" | "konkur" | "nahaei" */
    val excludedFlag: String? = null,
    /** v3: week (1..39 from 1405/09/07) in which قلم‌چی-aligned syllabus places this lesson */
    val syllabusWeek: Int? = null,
    /** v3: date of the قلم‌چی exam that first asks this lesson */
    val kanoonTargetDay: Long? = null
) {
    fun pagesFor(scope: Scope): List<Int> = if (scope == Scope.KONKUR) konkurPages else nahaeiPages
    /** section notes («متن درس، تمرین») of the sections that touch [pages] in [scope] */
    fun sectionNotes(pages: Collection<Int>, scope: Scope): List<String> = sections.filter { s ->
        val inScope = if (scope == Scope.KONKUR) s.mustReadKonkur ?: s.mustRead else s.mustReadNahaei ?: s.mustRead
        inScope && pages.any { it in s.startPage..s.endPage }
    }.mapNotNull { it.note?.substringBefore(" —")?.trim()?.takeIf { n -> n.isNotBlank() } ?: it.type.fa }.distinct()
    /** sections skipped in [scope] that fall inside the lesson (for "نخوان" hints) */
    fun skippedSections(scope: Scope): List<Section> = sections.filter { s ->
        !(if (scope == Scope.KONKUR) s.mustReadKonkur ?: s.mustRead else s.mustReadNahaei ?: s.mustRead)
    }

    /** All pages to read in order (must_read sections, or the whole lesson), ignoring Konkur exclusions. */
    val allReadPages: List<Int>
        get() {
            val must = sections.filter { it.mustRead }.sortedBy { it.startPage }
            val ranges = if (must.isEmpty()) listOf(startPage..maxOf(startPage, endPage)) else must.map { it.startPage..maxOf(it.startPage, it.endPage) }
            return ranges.flatMap { it.toList() }.distinct().sorted()
        }

    /** Pages to read for the Konkur (must_read minus exclusions). */
    val konkurReadPages: List<Int> get() = konkurPages

    /** Pages that must be read (respects section must_read). */
    val mustReadPages: Int
        get() {
            if (sections.isEmpty()) return pages
            val p = sections.filter { it.mustRead }.sumOf { it.pages }
            return if (p <= 0) pages else p
        }

    /** Page ranges to read in order (must_read sections, or the whole lesson). */
    val readRanges: List<IntRange>
        get() {
            val must = sections.filter { it.mustRead }.sortedBy { it.startPage }
            if (must.isEmpty()) return listOf(startPage..maxOf(startPage, endPage))
            return must.map { it.startPage..maxOf(it.startPage, it.endPage) }
        }
}

data class Book(
    val id: String,
    val title: String,
    val grade: Int,
    val code: String?,
    val editionYear: String?,
    val chapUrl: String?,
    val pdfUrl: String?,
    val pdfPages: Int,
    val contentPages: Int,
    val subjectId: String,
    val isFinalExam: Boolean,
    val lessons: List<Lesson>,
    val pdfPageOffset: Int = 0,
    val examExclusions: String? = null,
    val notes: String? = null,
    val newerEdition: NewerEdition? = null,
    /** Konkur exclusions («حذفیات کنکور») from exclusions.json */
    val exclusions: List<Exclusion> = emptyList(),
    /** books.json in_konkur (general books: false) */
    val inKonkur: Boolean = true,
    /** whole-book notes from exclusions.json, by scope */
    val bookNotesKonkur: List<String> = emptyList(),
    val bookNotesNahaei: List<String> = emptyList(),
    /** v3 book priority (0..100) from strategy research */
    val priorityV3: Double? = null
)

@kotlinx.serialization.Serializable
enum class Scope(val fa: String) { KONKUR("کنکور"), NAHAEI("امتحان نهایی") }

data class NewerEdition(val editionYear: String?, val chapUrl: String?, val pdfUrl: String?, val pdfPages: Int?)

data class Subject(
    val id: String,
    val title: String,
    val bookIds: List<String>,
    val konkurQuestions: Int,
    val konkurMinutes: Int,
    val coefficient: Double,
    val coefficientFarhangian: Double?,
    val finalExamNote: String?,
    /** only for Farhangian applicants (دفترچه ۴) */
    val farhangianOnly: Boolean = false,
    /** past national Konkur booklets contain this subject's questions */
    val usesBooklets: Boolean = true,
    val note: String? = null,
    val booklet: Int? = null
)

data class PastBooklet(
    val year: Int,
    val label: String,
    /** subjectId -> number of questions of that subject in this booklet (falls back to subject.konkurQuestions). */
    val questionsBySubject: Map<String, Int>,
    val url: String?,
    val note: String? = null,
    /** subjectId -> absolute number of its first question in the booklet (new 2-booklet structure) */
    val subjectStart: Map<String, Int> = emptyMap(),
    val id: String = "k$year"
)

data class Holiday(val epochDay: Long, val jalali: String, val title: String)

data class Phase(val id: String, val title: String, val startEpochDay: Long?, val endEpochDay: Long?)

data class TestCount(val talifi: Int, val konkur: Int)

data class BreakRule(val focus: Int, val brk: Int)

data class Prerequisite(
    val subjectId: String,
    val levels: Set<Level>,
    val title: String,
    val bookGrade: Int?,
    val lessons: List<Int>,
    val tip: String?
)

data class Methodology(
    val reviewIntervals: List<Int>,
    val reviewRatio: Double,
    val passesTarget: Int,
    val passFactors: List<Double>,
    val phases: List<Phase>,
    /** phaseId -> level -> counts (per study session of a subject) */
    val dailyTests: Map<String, Map<Level, TestCount>>,
    val minutesPerTalifi: Double,
    val minutesPerKonkur: Double,
    val breakRules: Map<Level, BreakRule>,
    val longBreakEvery: Int,
    val longBreakMinutes: Int,
    val minutesPerPage: Map<Level, Double>,
    val prerequisites: List<Prerequisite>,
    val tips: List<String>,
    val sources: List<String>,
    /** research format: total tests per day by phase (learning / consolidation / review / mock) */
    val testsPerDay: Map<String, Int> = emptyMap(),
    val levelTestMultiplier: Map<Level, Double> = emptyMap()
) {
    fun testsFor(phaseId: String, level: Level): TestCount =
        dailyTests[phaseId]?.get(level) ?: dailyTests["default"]?.get(level)
        ?: dailyTests.values.firstOrNull()?.get(level) ?: DEFAULT_TESTS.getValue(phaseKind(phaseId)).getValue(level)

    fun breakFor(level: Level): BreakRule = breakRules[level] ?: DEFAULT_BREAKS.getValue(level)

    companion object {
        private fun phaseKind(id: String) = if (id == "paye") "paye" else "jambandi"
        val DEFAULT_TESTS: Map<String, Map<Level, TestCount>> = mapOf(
            "paye" to mapOf(
                Level.ZERO to TestCount(10, 0), Level.VERY_WEAK to TestCount(10, 0), Level.WEAK to TestCount(15, 5),
                Level.MEDIUM to TestCount(20, 10), Level.GOOD to TestCount(20, 15),
                Level.EXCELLENT to TestCount(15, 20)
            ),
            "jambandi" to mapOf(
                Level.ZERO to TestCount(10, 5), Level.VERY_WEAK to TestCount(10, 10), Level.WEAK to TestCount(10, 15),
                Level.MEDIUM to TestCount(10, 20), Level.GOOD to TestCount(5, 30),
                Level.EXCELLENT to TestCount(5, 35)
            )
        )
        val DEFAULT_BREAKS: Map<Level, BreakRule> = mapOf(
            Level.ZERO to BreakRule(45, 10), Level.VERY_WEAK to BreakRule(25, 5), Level.WEAK to BreakRule(30, 5),
            Level.MEDIUM to BreakRule(40, 8), Level.GOOD to BreakRule(45, 10),
            Level.EXCELLENT to BreakRule(50, 10)
        )
        val DEFAULT_MIN_PER_PAGE: Map<Level, Double> = mapOf(
            Level.ZERO to 8.0, Level.VERY_WEAK to 7.0, Level.WEAK to 5.5, Level.MEDIUM to 4.5,
            Level.GOOD to 3.5, Level.EXCELLENT to 3.0
        )
    }
}

data class FinalExamWindow(val title: String, val startEpochDay: Long, val endEpochDay: Long, val grades: Set<Int>)

data class StudyData(
    val books: List<Book>,
    val subjects: List<Subject>,
    val konkurDate: JalaliDate,
    val konkurDateNote: String? = null,
    val konkurDateConservative: JalaliDate? = null,
    val konkurDateConservativeNote: String? = null,
    val booklets: List<PastBooklet>,
    val holidays: Map<Long, Holiday>,
    val methodology: Methodology,
    val finalExams: List<FinalExamWindow>,
    val farhangianSubjects: List<String>,
    val farhangianNote: String?,
    val sabegheNote: String?,
    val examSources: List<String>,
    val problems: List<String>,
    val standards: Standards = Standards(),
    val exclusions: List<Exclusion> = emptyList(),
    val strategy: Strategy = Strategy.EMPTY,
    /** v3: research v4 (strategy_v4.json) on top of [strategy]; built-in defaults when absent */
    val v4: StrategyV4 = StrategyV4(),
    /** v4 engine: research v5 (strategy_v5.json); built-in defaults when absent */
    val v5: StrategyV5 = StrategyV5(),
    /** v5: level rules (levels.json, rampup.json override) */
    val levels: LevelRules = LevelRules(LevelRules.DEFAULTS),
    /** v5: lesson prerequisites (prereqs.json + prereqs_audit.json) */
    val prereqs: Prereqs = Prereqs(),
    /** v5: audit ramp table (rampup.json) */
    val ramp: RampTables = RampTables()
) {
    val bookById: Map<String, Book> = books.associateBy { it.id }
    val subjectById: Map<String, Subject> = subjects.associateBy { it.id }
    fun booksOf(subjectId: String): List<Book> {
        val s = subjectById[subjectId]
        val listed = s?.bookIds?.mapNotNull { bookById[it] }.orEmpty()
        val linked = books.filter { it.subjectId == subjectId }
        return (listed + linked).distinctBy { it.id }.sortedWith(compareBy({ it.grade }, { it.id }))
    }
}

/* ------------------------------------------------------------------ */

object StudyDataLoader {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** Subject order inside the booklets since 1402 (دفترچه ۱: ریاضی، ادبیات، اجتماعی، روان‌شناسی؛ دفترچه ۲: عربی، تاریخ، جغرافیا، فلسفه و منطق، اقتصاد) */
    val NEW_BOOKLET_ORDER = listOf("math", "literature", "sociology", "psychology", "arabic", "history", "geography", "philosophy_logic", "economy")

    fun load(booksJson: String?, examJson: String?, holidaysJson: String?, methodologyJson: String?,
             exclusionsJson: String? = null, standardsJson: String? = null, strategyJson: String? = null,
             strategyV4Json: String? = null, strategyV5Json: String? = null,
             /* v5 */ levelsJson: String? = null, prereqsJson: String? = null, rampupJson: String? = null, prereqsAuditJson: String? = null): StudyData {
        val problems = mutableListOf<String>()
        fun parse(name: String, s: String?): JsonElement? {
            if (s.isNullOrBlank()) { problems += "$name missing"; return null }
            return try { json.parseToJsonElement(s) } catch (e: Exception) { problems += "$name invalid: ${e.message}"; null }
        }
        val booksEl = parse("books.json", booksJson)
        val examEl = parse("exam.json", examJson)
        val holEl = parse("holidays.json", holidaysJson)
        val methEl = parse("methodology.json", methodologyJson)

        val exam = examEl as? JsonObject
        var books = parseBooks(booksEl, problems)
        var subjects = parseSubjects(exam, problems)
        // general (عمومی) books have no konkur subject: group them per course so they can be planned for نهایی
        books = books.map { b ->
            if (b.subjectId != "other") b else {
                val g = GENERAL.entries.firstOrNull { b.id.startsWith(it.key) }
                if (g != null) b.copy(subjectId = g.key) else b
            }
        }
        val generalIds = books.map { it.subjectId }.filter { it in GENERAL }.distinct()
        subjects = subjects + generalIds.filter { id -> subjects.none { it.id == id } }.map { id ->
            Subject(id, GENERAL.getValue(id), emptyList(), 0, 0, 0.0, null, "درس عمومی: فقط امتحان نهایی (سوابق تحصیلی)", usesBooklets = false)
        }
        // Farhangian booklet 4 subjects (+ virtual study units)
        val farhObj = exam?.get("farhangian") as? JsonObject
        val (fSubjects, fBooks) = farhangianSubjects(farhObj, books)
        subjects = subjects + fSubjects.filter { f -> subjects.none { it.id == f.id } }
        books = books + fBooks
        // v8: salamat12 now lives in books.json (subject «salamat»); its subject keeps the نهایی-only definition
        if (books.any { it.subjectId == "salamat" } && subjects.none { it.id == "salamat" }) subjects = subjects + Salamat.subject()
        // books whose subject is not declared in exam.json -> synthesize a subject so nothing is lost
        val known = subjects.map { it.id }.toMutableSet()
        val extra = books.map { it.subjectId }.distinct().filter { it !in known && it.isNotBlank() }.map { sid ->
            Subject(sid, books.first { it.subjectId == sid }.title.substringBefore(" ("), emptyList(), 0, 0, 0.0, null, null, usesBooklets = false)
        }
        subjects = subjects + extra

        // Konkur / نهایی exclusions + topic tags + per-scope page lists
        val exclusions = ExclusionParser.parse(exclusionsJson)
        books = books.map { b -> applyScopes(b, exclusions.filter { it.bookId == b.id }) }
        // v3: سلامت و بهداشت (grade-12 نهایی, all majors) — since v8 in books.json (tools/v8_align_data.py); this built-in copy of
        // the official table of contents is only a fallback for an older books.json
        if (books.none { it.id == "salamat12" }) {
            books = books + Salamat.book()
            if (subjects.none { it.id == "salamat" }) subjects = subjects + Salamat.subject()
        }
        val konkurDate = exam?.let {
            JalaliDate.parseOrNull(it.str("konkur_date_estimate_jalali"))
                ?: it.str("konkur_date_estimate_gregorian")?.let { g -> runCatching { Jalali.fromGregorian(java.time.LocalDate.parse(g.take(10))) }.getOrNull() }
        } ?: JalaliDate(1406, 4, 12).also { problems += "konkur date missing; default 1406/04/12" }

        val booklets = (exam?.arr("past_konkur_booklets") ?: JsonArray(emptyList())).mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val year = o.int("year") ?: return@mapNotNull null
            val qs = (o["questions_by_subject"] as? JsonObject)?.mapNotNull { (k, v) ->
                (v as? JsonPrimitive)?.intOrNullLenient()?.let { k to it }
            }?.toMap().orEmpty()
            val raw = o.str("label") ?: "سراسری $year"
            val label = Fa.text(if (raw.contains("کنکور")) raw else "کنکور $raw")
            val newStruct = (o.str("structure")?.contains("2") == true) || year >= 1402
            val starts = HashMap<String, Int>()
            (o["subject_ranges"] as? JsonObject)?.forEach { (k, v) ->
                ((v as? JsonArray)?.getOrNull(0) as? JsonPrimitive)?.intOrNullLenient()?.let { starts[k] = it }
            }
            if (starts.isEmpty() && newStruct) {
                var q = 1
                for (sid in NEW_BOOKLET_ORDER) {
                    val n = qs[sid] ?: subjects.firstOrNull { it.id == sid }?.konkurQuestions ?: 0
                    if (n > 0) { starts[sid] = q; q += n }
                }
            }
            PastBooklet(year, label, qs, o.str("url") ?: o.str("source_url") ?: o.str("pdf_url"), o.str("note_fa")?.let { Fa.text(it) }, starts, o.str("id") ?: "k${year}_${label.hashCode() and 0xffff}")
        }.sortedWith(compareByDescending<PastBooklet> { it.year }.thenBy { it.label })

        val holidays = parseHolidays(holEl, problems)
        var methodology = parseMethodology(methEl as? JsonObject)
        if (methodology.prerequisites.isEmpty()) methodology = methodology.copy(prerequisites = defaultPrerequisites(books))
        val finalExams = parseFinalExams(exam?.get("final_exams"))
        val farh = exam?.get("farhangian") as? JsonObject
        val farhSubjects = farh?.arr("booklet_subjects")?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()

        return StudyData(
            books = books,
            subjects = subjects,
            konkurDate = konkurDate,
            konkurDateNote = exam?.str("konkur_date_estimate_note_fa"),
            konkurDateConservative = JalaliDate.parseOrNull(exam?.str("konkur_date_conservative_jalali")),
            konkurDateConservativeNote = exam?.str("konkur_date_conservative_note_fa"),
            booklets = booklets,
            holidays = holidays,
            methodology = methodology,
            finalExams = finalExams,
            farhangianSubjects = farhSubjects + fSubjects.map { it.id },
            farhangianNote = farh?.str("notes_fa"),
            sabegheNote = (exam?.get("final_exams") as? JsonObject)?.str("sabeghe_weight_note_fa"),
            examSources = exam?.arr("source_urls")?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty(),
            problems = problems,
            standards = Standards.parse(standardsJson),
            exclusions = exclusions,
            strategy = Strategy.parse(strategyJson),
            v4 = StrategyV4.parse(strategyV4Json),
            v5 = StrategyV5.parse(strategyV5Json),
            levels = LevelRules.parse(levelsJson),
            ramp = RampTables.parse(rampupJson),
            prereqs = Prereqs.parse(prereqsJson).merge(Prereqs.parse(prereqsAuditJson))
        )
    }

    private fun parseBooks(el: JsonElement?, problems: MutableList<String>): List<Book> {
        val arr = when (el) {
            is JsonArray -> el
            is JsonObject -> el.arr("books") ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        return arr.mapNotNull { b ->
            val o = b as? JsonObject ?: return@mapNotNull null
            val id = o.str("id") ?: return@mapNotNull null
            try {
                val lessonsArr = o.arr("lessons") ?: JsonArray(emptyList())
                val lessons = lessonsArr.mapIndexedNotNull { idx, l ->
                    val lo = l as? JsonObject ?: return@mapIndexedNotNull null
                    val sp = lo.int("start_page") ?: 1
                    val ep = lo.int("end_page") ?: (sp + (lo.int("pages") ?: 10) - 1)
                    val pages = lo.int("pages")?.takeIf { it > 0 } ?: (ep - sp + 1).coerceAtLeast(1)
                    val sections = (lo.arr("sections") ?: JsonArray(emptyList())).mapNotNull { s ->
                        val so = s as? JsonObject ?: return@mapNotNull null
                        val ssp = so.int("start_page") ?: return@mapNotNull null
                        Section(SectionType.of(so.str("type")), ssp, so.int("end_page") ?: ssp,
                            so.bool("must_read") ?: true, so.str("note_fa"), so.bool("must_read_konkur"), so.bool("must_read_nahaei"))
                    }
                    val mbl = (lo["minutes_by_level"] as? JsonObject)?.mapNotNull { (k, v) ->
                        val lv = Level.of(k) ?: return@mapNotNull null
                        (v as? JsonPrimitive)?.intOrNullLenient()?.let { lv to it }
                    }?.toMap().orEmpty()
                    Lesson(
                        n = lo.int("n") ?: (idx + 1),
                        title = Fa.text(lo.str("title_fa") ?: "درس ${Fa.digits(idx + 1)}"),
                        startPage = sp, endPage = maxOf(sp, ep), pages = pages,
                        difficulty = (lo.int("difficulty") ?: 3).coerceIn(1, 5),
                        sections = sections, minutesByLevel = mbl,
                        konkurWeight = (lo.int("konkur_weight") ?: 3).coerceIn(1, 5),
                        notes = lo.str("notes_fa"),
                        chapter = lo.str("chapter_fa"),
                        estKonkurQuestions = lo.dbl("est_konkur_questions"),
                        pdfOffset = lo.int("start_pdf_page")?.let { it - sp } ?: (o.int("pdf_page_offset") ?: 0),
                        excludedFlag = lo.str("excluded"),
                        syllabusWeek = lo.int("syllabus_week_v3"),
                        kanoonTargetDay = JalaliDate.parseOrNull(lo.str("kanoon_v3_target_date"))?.toEpochDay()
                    )
                }.sortedBy { it.n }
                val pdfPages = o.int("pdf_pages") ?: 0
                val synthesized = if (lessons.isEmpty()) {
                    // No lesson breakdown yet: split the content pages into ~10 page chunks so the book is still planned.
                    val cp = (o.int("content_pages") ?: pdfPages).takeIf { it > 0 } ?: 0
                    (0 until (cp + 9) / 10).map { i ->
                        val s = 1 + i * 10; val e = minOf(cp, s + 9)
                        Lesson(i + 1, "صفحات ${Fa.digits(s)} تا ${Fa.digits(e)}", s, e, e - s + 1, 3, emptyList(), emptyMap(), 3, null)
                    }
                } else lessons
                Book(
                    id = id,
                    title = Tone.clean(Fa.text(o.str("title_fa") ?: id)),
                    grade = o.int("grade") ?: 12,
                    code = o.str("code"),
                    editionYear = o.str("edition_year"),
                    chapUrl = o.str("chap_url"),
                    pdfUrl = o.str("pdf_url"),
                    pdfPages = pdfPages,
                    contentPages = o.int("content_pages") ?: synthesized.sumOf { it.pages },
                    subjectId = o.str("konkur_subject") ?: o.str("subject") ?: "other",
                    isFinalExam = o.bool("is_final_exam") ?: false,
                    inKonkur = o.bool("in_konkur") ?: (o.str("konkur_subject") != null),
                    priorityV3 = (o["priority_v3"] as? JsonObject)?.dbl("priority_score"),
                    lessons = synthesized,
                    pdfPageOffset = o.int("pdf_page_offset") ?: 0,
                    examExclusions = o.str("exam_exclusions_fa"),
                    notes = o.str("notes_fa"),
                    newerEdition = (o["newer_edition"] as? JsonObject)?.let { ne ->
                        NewerEdition(ne.str("edition_year"), ne.str("chap_url"), ne.str("pdf_url"), ne.int("pdf_pages"))
                    }
                )
            } catch (e: Exception) {
                problems += "book $id skipped: ${e.message}"; null
            }
        }
    }

    private fun parseSubjects(exam: JsonObject?, problems: MutableList<String>): List<Subject> {
        val arr = exam?.arr("subjects") ?: return emptyList<Subject>().also { problems += "no subjects in exam.json" }
        return arr.mapNotNull { s ->
            val o = s as? JsonObject ?: return@mapNotNull null
            val id = o.str("id") ?: return@mapNotNull null
            Subject(
                id = id,
                title = Tone.clean(Fa.text(o.str("title_fa") ?: id)),
                bookIds = o.arr("books")?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull ?: (it as? JsonObject)?.str("id") }.orEmpty(),
                konkurQuestions = o.int("konkur_questions") ?: 0,
                konkurMinutes = o.int("konkur_minutes") ?: 0,
                coefficient = o.dbl("coefficient_ensani") ?: o.dbl("coefficient") ?: 1.0,
                coefficientFarhangian = o.dbl("coefficient_farhangian_or_null") ?: o.dbl("coefficient_farhangian"),
                finalExamNote = o.str("final_exam_weight_note_fa"),
                note = o.str("note_fa"),
                booklet = o.int("booklet")
            )
        }
    }

    private fun parseHolidays(el: JsonElement?, problems: MutableList<String>): Map<Long, Holiday> {
        val arr = when (el) {
            is JsonArray -> el
            is JsonObject -> el.arr("holidays") ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        val out = HashMap<Long, Holiday>()
        for (h in arr) {
            val o = h as? JsonObject ?: continue
            val j = JalaliDate.parseOrNull(o.str("jalali"))
            val day = j?.toEpochDay() ?: o.str("gregorian")?.let { runCatching { java.time.LocalDate.parse(it.take(10)).toEpochDay() }.getOrNull() }
            if (day == null) { problems += "holiday unparsable: $o"; continue }
            val title = o.str("title_fa") ?: "تعطیل رسمی"
            out[day] = out[day]?.let { it.copy(title = it.title + "، " + title) } ?: Holiday(day, j?.toIso() ?: "", title)
        }
        return out
    }

    private fun parseFinalExams(el: JsonElement?): List<FinalExamWindow> {
        val o = el as? JsonObject ?: return emptyList()
        (o["dates_estimate"] as? JsonObject)?.let { de ->
            // {"grade12_start_jalali": "...", "grade12_end_jalali": "...", "grade11_start_jalali": ...}
            val out = mutableListOf<FinalExamWindow>()
            for (g in listOf(12, 11)) {
                val s = JalaliDate.parseOrNull(de.str("grade${g}_start_jalali")) ?: continue
                val e = JalaliDate.parseOrNull(de.str("grade${g}_end_jalali")) ?: s
                if (out.any { it.startEpochDay == s.toEpochDay() }) continue
                // grade-11 retakes (ترمیم معدل) sit in the same Khordad session when no own window is given
                val grades = if (g == 12 && de.str("grade11_start_jalali") == null) setOf(11, 12) else setOf(g)
                out += FinalExamWindow("امتحانات نهایی خرداد ${Fa.digits(Jalali.fromGregorian(s.toLocalDate()).year)}", s.toEpochDay(), e.toEpochDay(), grades)
            }
            if (out.isNotEmpty()) return out
        }
        val arr = o.arr("dates_estimate") ?: o.arr("windows") ?: return emptyList()
        return arr.mapNotNull { w ->
            val wo = w as? JsonObject ?: return@mapNotNull null
            val s = JalaliDate.parseOrNull(wo.str("start_jalali") ?: wo.str("start")) ?: return@mapNotNull null
            val e = JalaliDate.parseOrNull(wo.str("end_jalali") ?: wo.str("end")) ?: s
            val grades = wo.arr("grades")?.mapNotNull { (it as? JsonPrimitive)?.intOrNullLenient() }?.toSet()
                ?: setOfNotNull(wo.int("grade")).ifEmpty { setOf(11, 12) }
            FinalExamWindow(wo.str("title_fa") ?: "امتحانات نهایی", s.toEpochDay(), e.toEpochDay(), grades)
        }
    }

    fun parseMethodology(o: JsonObject?): Methodology {
        if (o != null && (o.containsKey("spaced_repetition") || o.containsKey("phases_1405_1406") || o.containsKey("breaks"))) return parseResearchMethodology(o)
        val intervals = (o?.arr("review_intervals_days") ?: o?.arr("review_intervals"))
            ?.mapNotNull { (it as? JsonPrimitive)?.intOrNullLenient() }?.filter { it > 0 }?.sorted()
            ?.takeIf { it.isNotEmpty() } ?: listOf(1, 3, 7, 14, 30, 60)
        val phases = (o?.arr("phases") ?: JsonArray(emptyList())).mapNotNull { p ->
            val po = p as? JsonObject ?: return@mapNotNull null
            val id = po.str("id") ?: return@mapNotNull null
            Phase(id, po.str("title_fa") ?: id,
                JalaliDate.parseOrNull(po.str("start_jalali"))?.toEpochDay(),
                JalaliDate.parseOrNull(po.str("end_jalali"))?.toEpochDay())
        }
        val dailyTests = HashMap<String, Map<Level, TestCount>>()
        (o?.get("daily_tests") as? JsonObject)?.forEach { (phaseId, byLevel) ->
            val m = (byLevel as? JsonObject)?.mapNotNull { (lk, v) ->
                val lv = Level.of(lk) ?: return@mapNotNull null
                val vo = v as? JsonObject ?: return@mapNotNull null
                lv to TestCount(vo.int("talifi") ?: 0, vo.int("konkur") ?: 0)
            }?.toMap()
            if (!m.isNullOrEmpty()) dailyTests[phaseId] = m
        }
        val mpt = o?.get("minutes_per_test") as? JsonObject
        val br = o?.get("break_rules") as? JsonObject
        val breakRules = br?.mapNotNull { (k, v) ->
            val lv = Level.of(k) ?: return@mapNotNull null
            val vo = v as? JsonObject ?: return@mapNotNull null
            val f = vo.int("focus") ?: vo.int("study") ?: return@mapNotNull null
            lv to BreakRule(f.coerceIn(15, 120), (vo.int("break") ?: 5).coerceIn(3, 30))
        }?.toMap().orEmpty()
        val mpp = (o?.get("minutes_per_page_by_level") as? JsonObject)?.mapNotNull { (k, v) ->
            val lv = Level.of(k) ?: return@mapNotNull null
            (v as? JsonPrimitive)?.doubleOrNullLenient()?.let { lv to it }
        }?.toMap().orEmpty()
        val prereq = (o?.arr("prerequisites") ?: JsonArray(emptyList())).mapNotNull { p ->
            val po = p as? JsonObject ?: return@mapNotNull null
            Prerequisite(
                subjectId = po.str("subject") ?: return@mapNotNull null,
                levels = po.arr("levels")?.mapNotNull { Level.of((it as? JsonPrimitive)?.contentOrNull) }?.toSet()
                    ?: setOf(Level.VERY_WEAK, Level.WEAK),
                title = po.str("title_fa") ?: "مرور پیش‌نیاز",
                bookGrade = po.int("book_grade"),
                lessons = po.arr("lessons")?.mapNotNull { (it as? JsonPrimitive)?.intOrNullLenient() }.orEmpty(),
                tip = po.str("tip_fa")
            )
        }
        return Methodology(
            reviewIntervals = intervals,
            reviewRatio = (o?.dbl("review_minutes_ratio") ?: 0.15).coerceIn(0.03, 0.6),
            passesTarget = (o?.int("passes_target") ?: 5).coerceIn(1, 8),
            passFactors = o?.arr("pass_time_factors")?.mapNotNull { (it as? JsonPrimitive)?.doubleOrNullLenient() }
                ?.takeIf { it.isNotEmpty() } ?: listOf(1.0, 0.55, 0.4, 0.3, 0.25, 0.2),
            phases = phases,
            dailyTests = dailyTests,
            minutesPerTalifi = mpt?.dbl("talifi") ?: 1.5,
            minutesPerKonkur = mpt?.dbl("konkur") ?: 1.2,
            breakRules = breakRules,
            longBreakEvery = (br?.int("long_break_every") ?: 3).coerceIn(2, 8),
            longBreakMinutes = (br?.int("long_break_minutes") ?: 20).coerceIn(10, 60),
            minutesPerPage = mpp,
            prerequisites = prereq,
            tips = o?.arr("tips_fa")?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty(),
            sources = o?.arr("sources")?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull ?: (it as? JsonObject)?.str("url") }.orEmpty()
        )
    }
}

/** Computes per-scope page lists of every lesson: section must_read_konkur / must_read_nahaei, lesson "excluded", exclusion pages. */
internal fun applyScopes(b: Book, ex: List<Exclusion>): Book {
    val real = ex.filter { !it.note.contains("استثنا") }
    val lessons = b.lessons.map { l ->
        val mine = real.filter { e -> e.lessonN == l.n || (e.lessonN == null && e.hasPages && e.pageFrom!! <= l.endPage && (e.pageTo ?: e.pageFrom) >= l.startPage) }
        fun pagesOff(scope: Scope) = mine.filter { it.hasPages && it.appliesTo(scope) }
            .flatMap { e -> (e.pageFrom!!..maxOf(e.pageFrom, e.pageTo ?: e.pageFrom)).toList() }.toSet()
        fun list(scope: Scope): List<Int> {
            val inExam = if (scope == Scope.KONKUR) b.inKonkur else b.isFinalExam
            if (!inExam) return emptyList()
            val flag = l.excludedFlag?.lowercase()
            if (flag == "both" || flag == (if (scope == Scope.KONKUR) "konkur" else "nahaei")) return emptyList()
            if (mine.any { ((it.wholeLesson && !it.hasPages) || it.wholeByPages) && it.appliesTo(scope) }) return emptyList()
            val secs = if (l.sections.isEmpty()) null else l.sections.filter { s ->
                if (scope == Scope.KONKUR) s.mustReadKonkur ?: s.mustRead else s.mustReadNahaei ?: s.mustRead }
            val pages = (secs?.flatMap { (it.startPage..maxOf(it.startPage, it.endPage)).toList() }
                ?: (l.startPage..maxOf(l.startPage, l.endPage)).toList()).distinct().sorted()
            val off = pagesOff(scope)
            return pages.filter { it !in off }
        }
        val kp = list(Scope.KONKUR)
        val topic = if (b.subjectId == "literature" && AROZ_WORDS.any { w -> l.title.contains(w) }) "aroz" else null
        val excludedPages = pagesOff(Scope.KONKUR)
        l.copy(topic = topic, excludedPages = excludedPages, excludedWhole = b.inKonkur && kp.isEmpty() && l.pagesKnown,
            exclusionNotes = mine.map { it.note }, konkurPages = if (l.pagesKnown) kp else emptyList(),
            nahaeiPages = if (l.pagesKnown) list(Scope.NAHAEI) else emptyList())
    }
    val bookLevel = real.filter { it.lessonN == null && !it.hasPages }
    return b.copy(lessons = lessons, exclusions = ex,
        bookNotesKonkur = bookLevel.filter { it.appliesTo(Scope.KONKUR) }.map { it.note }.distinct(),
        bookNotesNahaei = bookLevel.filter { it.appliesTo(Scope.NAHAEI) }.map { it.note }.distinct())
}

private val AROZ_WORDS = listOf("وزن", "قافیه", "آوایی", "اختیارات شاعری", "هجا", "عروض")

private val GENERAL = linkedMapOf(
    "farsi" to "فارسی", "negaresh" to "نگارش", "dini" to "دین و زندگی", "english" to "زبان انگلیسی"
)

/** Farhangian booklet-4 subjects. تعلیم و تربیت gets the dini10/dini11 lessons named in its sources + مهارت معلمی. */
private fun farhangianSubjects(farh: JsonObject?, books: List<Book>): Pair<List<Subject>, List<Book>> {
    val arr = farh?.arr("booklet_subjects") ?: return emptyList<Subject>() to emptyList()
    val subjects = mutableListOf<Subject>()
    val vbooks = mutableListOf<Book>()
    fun virtualLesson(n: Int, title: String, base: Int) = Lesson(n, title, 1, 1, 1, 3, emptyList(),
        mapOf(Level.VERY_WEAK to (base * 1.5).toInt(), Level.WEAK to (base * 1.2).toInt(), Level.MEDIUM to base,
            Level.GOOD to (base * 0.85).toInt(), Level.EXCELLENT to (base * 0.7).toInt()), 3, null, pagesKnown = false)
    for (el in arr) {
        val o = el as? JsonObject ?: continue
        val id = o.str("id") ?: continue
        val title = o.str("title_fa") ?: id
        val src = o.str("sources_fa")
        subjects += Subject(id, title, emptyList(), o.int("questions") ?: 20, o.int("minutes") ?: 20, 0.0,
            o.dbl("coefficient") ?: 1.0, src, farhangianOnly = true, usesBooklets = false, note = src, booklet = 4)
        if (id.contains("talim") || title.contains("تربیت")) {
            // dini10 lessons 9-14, dini11 lessons 16-18 (from the research sources_fa)
            val picks = listOf("dini10" to (9..14), "dini11" to (16..18))
            for ((bid, range) in picks) {
                val b = books.firstOrNull { it.id == bid } ?: continue
                val ls = b.lessons.filter { it.n in range }
                if (ls.isNotEmpty()) vbooks += b.copy(id = "${id}_$bid", title = "${b.title} (تعلیم و تربیت)", subjectId = id, isFinalExam = false, lessons = ls)
            }
            vbooks += Book("${id}_maharat", "مهارت معلمی — سه فصل اول", 0, null, null, null, null, 0, 0, id, false,
                (1..3).map { virtualLesson(it, "فصل ${Fa.digits(it)}", 50) }, notes = src)
        } else {
            val topics = src?.substringAfter('(', "")?.substringBefore(')')?.split('،', ',')?.map { it.trim() }?.filter { it.isNotBlank() }
                ?.takeIf { it.size >= 2 } ?: listOf("درک متن", "استدلال منطقی", "طبقه‌بندی", "مقایسه کمّی", "مسائل عددی")
            vbooks += Book("${id}_topics", "$title (تمرین مبحثی)", 0, null, null, null, null, 0, 0, id, false,
                topics.mapIndexed { i, t -> virtualLesson(i + 1, t, 45) }, notes = src)
        }
    }
    return subjects to vbooks
}

private fun defaultPrerequisites(books: List<Book>): List<Prerequisite> {
    val weak = setOf(Level.VERY_WEAK, Level.WEAK)
    val out = mutableListOf<Prerequisite>()
    fun has(sid: String) = books.any { it.subjectId == sid && it.grade == 10 }
    if (has("arabic")) out += Prerequisite("arabic", weak, "مرور قواعد پایه عربی دهم (درس ۱ تا ۴)", 10, listOf(1, 2, 3, 4),
        "چون در عربی ضعیف هستی، اول قواعد پایه‌ی دهم (درس ۱ تا ۴) را مرور کن؛ قواعد و ترجمه‌ی دوازدهم روی همین‌ها بنا شده.")
    if (has("math")) out += Prerequisite("math", weak, "مرور معادله و تابع ریاضی و آمار ۱", 10, listOf(1, 2),
        "پیش از آمار و احتمال دوازدهم، معادله و تابعِ ریاضی و آمار ۱ را مرور کن.")
    if (has("philosophy_logic")) out += Prerequisite("philosophy_logic", weak, "مرور مبانی منطق دهم (درس ۱ تا ۳)", 10, listOf(1, 2, 3),
        "منطق را از مفهوم، تعریف و قضیه شروع کن؛ پیش‌نیاز فلسفه‌ی یازدهم و دوازدهم است.")
    return out
}

/** Adapter for the research methodology.json (sourced/derived structure). */
private fun parseResearchMethodology(o: JsonObject): Methodology {
    val base = StudyDataLoader.parseMethodology(null)
    val sr = o["spaced_repetition"] as? JsonObject
    val intervals = sr?.arr("app_default_intervals_days")?.mapNotNull { (it as? JsonPrimitive)?.intOrNullLenient() }?.filter { it > 0 }
        ?.takeIf { it.isNotEmpty() } ?: base.reviewIntervals
    val passes = (o["passes"] as? JsonObject)?.int("recommended_max") ?: base.passesTarget
    // phases
    val phases = mutableListOf<Phase>()
    val parr = o.arr("phases_1405_1406") ?: JsonArray(emptyList())
    fun win(id: String): Pair<Long?, Long?>? {
        val p = parr.firstOrNull { (it as? JsonObject)?.str("id") == id } as? JsonObject ?: return null
        val w = p.arr("window_jalali") ?: return null
        val s = JalaliDate.parseOrNull((w.getOrNull(0) as? JsonPrimitive)?.contentOrNull)?.toEpochDay()
        val e = JalaliDate.parseOrNull((w.getOrNull(1) as? JsonPrimitive)?.contentOrNull)?.toEpochDay()
        return s to e
    }
    fun title(id: String, d: String) = (parr.firstOrNull { (it as? JsonObject)?.str("id") == id } as? JsonObject)?.str("title_fa") ?: d
    val nowruz = win("nowruz_golden") ?: win("nowruz")
    if (nowruz != null) {
        phases += Phase("paye", "پایه", null, nowruz.first?.minus(1))
        phases += Phase("nowruz", title("nowruz_golden", "نوروز طلایی"), nowruz.first, nowruz.second)
        phases += Phase("jambandi", "جمع‌بندی", nowruz.second?.plus(1), null)
    }
    win("final_exams")?.let { phases += Phase("final_exams", title("final_exams", "امتحانات نهایی"), it.first, it.second) }
    win("final_jambandi")?.let { phases += Phase("final_jambandi", title("final_jambandi", "جمع‌بندی نهایی"), it.first, it.second) }
    // tests per day by phase × level multiplier
    val tests = o["tests"] as? JsonObject
    val perDay = HashMap<String, Int>()
    tests?.arr("by_phase_per_day")?.forEach { el ->
        val po = el as? JsonObject ?: return@forEach
        val id = po.str("phase") ?: return@forEach
        val mn = po.int("min"); val mx = po.int("max")
        val v = when { mn != null && mx != null -> (mn + mx) / 2; else -> mn ?: mx }
        if (v != null) perDay[id] = v
    }
    val mult = (tests?.get("level_multipliers") as? JsonObject)?.mapNotNull { (k, v) ->
        val lv = Level.of(k) ?: return@mapNotNull null
        (v as? JsonPrimitive)?.doubleOrNullLenient()?.let { lv to it }
    }?.toMap().orEmpty()
    // breaks by level
    val br = o["breaks"] as? JsonObject
    val byLevel = br?.get("by_level") as? JsonObject
    val rules = byLevel?.mapNotNull { (k, v) ->
        val lv = Level.of(k) ?: return@mapNotNull null
        val vo = v as? JsonObject ?: return@mapNotNull null
        // research suggests 12/3 for very weak students; a planning block shorter than 20 minutes is impractical, so clamp
        lv to BreakRule((vo.int("work_min") ?: 25).coerceIn(20, 90), (vo.int("break_min") ?: 5).coerceIn(3, 20))
    }?.toMap().orEmpty()
    val medium = byLevel?.get("medium") as? JsonObject
    val tips = mutableListOf<String>()
    (o["weekly_coverage"] as? JsonObject)?.arr("rules_fa")?.forEach { (it as? JsonPrimitive)?.contentOrNull?.let { t -> tips += t } }
    (o["study_order"] as? JsonObject)?.arr("notes_fa")?.forEach { (it as? JsonPrimitive)?.contentOrNull?.let { t -> tips += t.substringBefore(" [") } }
    (tests?.get("talifi_vs_konkuri") as? JsonObject)?.arr("rules_fa")?.forEach { (it as? JsonPrimitive)?.contentOrNull?.let { t -> tips += t } }
    val sources = mutableSetOf<String>()
    fun collect(e: JsonElement) {
        when (e) {
            is JsonObject -> e.forEach { (k, v) -> if ((k == "source" || k == "sources" || k.endsWith("_source")) && v is JsonPrimitive) v.contentOrNull?.let { if (it.startsWith("http")) sources += it } ; collect(v) }
            is JsonArray -> e.forEach { if (it is JsonPrimitive && it.contentOrNull?.startsWith("http") == true) sources += it.content else collect(it) }
            else -> {}
        }
    }
    collect(o)
    return base.copy(
        reviewIntervals = intervals,
        passesTarget = passes.coerceIn(1, 8),
        phases = phases,
        breakRules = rules,
        longBreakEvery = (medium?.int("long_break_after") ?: 4).coerceIn(2, 8),
        longBreakMinutes = (medium?.int("long_break_min") ?: 20).coerceIn(10, 60),
        testsPerDay = perDay,
        levelTestMultiplier = mult,
        tips = tips,
        sources = sources.toList()
    )
}

/* tolerant json accessors */
internal fun JsonObject.str(k: String): String? = (this[k] as? JsonPrimitive)?.takeIf { it !is JsonNull }?.contentOrNull?.takeIf { it.isNotBlank() }
internal fun JsonObject.int(k: String): Int? = (this[k] as? JsonPrimitive)?.intOrNullLenient()
internal fun JsonObject.dbl(k: String): Double? = (this[k] as? JsonPrimitive)?.doubleOrNullLenient()
internal fun JsonObject.bool(k: String): Boolean? = (this[k] as? JsonPrimitive)?.let {
    if (it is JsonNull) null else it.booleanOrNull ?: when (it.contentOrNull?.lowercase()) { "1", "yes", "true" -> true; "0", "no", "false" -> false; else -> null }
}
internal fun JsonObject.arr(k: String): JsonArray? = this[k] as? JsonArray
internal fun JsonPrimitive.intOrNullLenient(): Int? = if (this is JsonNull) null else intOrNull ?: doubleOrNull?.toInt() ?: contentOrNull?.let { Fa.toLatinDigits(it).trim().toDoubleOrNull()?.toInt() }
internal fun JsonPrimitive.doubleOrNullLenient(): Double? = if (this is JsonNull) null else doubleOrNull ?: contentOrNull?.let { Fa.toLatinDigits(it).trim().toDoubleOrNull() }


/**
 * v3: «سلامت و بهداشت» پایه دوازدهم (code 112268, chap.sch.ir/books/13334, چاپ ۱۴۰۵), 14 lessons.
 * Lesson start pages from the book's own فهرست (منابع at p. 185). Per the book's introduction, «آیا می‌دانید»،
 * «بیشتر بدانید» and «پاورقی» are not asked in the final exam (section pages inside lessons are not mapped yet).
 */
internal object Salamat {
    private val TITLES = listOf("سلامت چیست؟", "سبک زندگی سالم", "برنامهٔ غذایی سالم", "کنترل وزن و تناسب اندام", "بهداشت و ایمنی مواد غذایی",
        "بیماری‌های غیر واگیر", "بیماری‌های واگیردار", "بهداشت فردی", "بهداشت ازدواج و فرزندآوری", "بهداشت روان", "مصرف دخانیات و الکل",
        "اعتیاد و عوارض آن", "پیشگیری از کمر درد و اختلالات اسکلتی عضلانی", "پیشگیری از حوادث خانگی")
    private val STARTS = listOf(3, 12, 19, 33, 40, 49, 67, 79, 101, 111, 129, 139, 157, 172)
    const val NOTE = "از بخش‌های «آیا می‌دانید»، «بیشتر بدانید» و «پاورقی» در امتحان نهایی سؤال طرح نمی‌شود."

    fun subject() = Subject("salamat", "سلامت و بهداشت", listOf("salamat12"), 0, 0, 0.0, null, "درس عمومی: فقط امتحان نهایی", usesBooklets = false)

    fun book(): Book {
        val lessons = STARTS.mapIndexed { i, st ->
            val end = (STARTS.getOrNull(i + 1) ?: 185) - 1
            val pages = (st..end).toList()
            val m = pages.size * 3
            Lesson(i + 1, TITLES[i], st, end, pages.size, 2, emptyList(),
                mapOf(Level.ZERO to (m * 1.5).toInt(), Level.VERY_WEAK to (m * 1.4).toInt(), Level.WEAK to (m * 1.2).toInt(), Level.MEDIUM to m,
                    Level.GOOD to (m * 0.8).toInt(), Level.EXCELLENT to (m * 0.7).toInt()), 0, NOTE,
                konkurPages = emptyList(), nahaeiPages = pages, excludedFlag = "konkur")
        }
        return Book("salamat12", "سلامت و بهداشت", 12, "112268", "1405-1406", "http://www.chap.sch.ir/books/13334", null, 192, 183, "salamat", true,
            lessons, notes = NOTE, inKonkur = false, bookNotesNahaei = listOf(NOTE))
    }
}
