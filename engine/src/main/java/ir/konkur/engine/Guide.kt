package ir.konkur.engine

import kotlin.math.roundToInt

/**
 * v3: per-book / per-lesson page guide (what to read, what not to read, per exam) and page progress
 * (pages read / remaining per lesson, book and subject) for charts.
 */
data class PageRange(val from: Int, val to: Int, val label: String) {
    val pages: Int get() = (to - from + 1).coerceAtLeast(0)
}

data class LessonGuide(
    val bookId: String,
    val n: Int,
    val title: String,
    val startPage: Int,
    val endPage: Int,
    /** printed pages of the lesson */
    val totalPages: Int,
    /** pages to read for the Konkur / for the نهایی */
    val konkurPages: Int,
    val nahaeiPages: Int,
    /** «بخوان»: page ranges to read for [scope] */
    val mustRead: List<PageRange>,
    /** «نخوان»: page ranges not asked in [scope], with the reason */
    val skip: List<PageRange>,
    val notes: List<String>,
    val scope: Scope,
    /** whole lesson out of this exam */
    val excluded: Boolean
)

data class BookGuide(
    val bookId: String,
    val title: String,
    val grade: Int,
    val subjectId: String,
    val totalPages: Int,
    val konkurPages: Int,
    val nahaeiPages: Int,
    val inKonkur: Boolean,
    val isFinalExam: Boolean,
    val lessons: List<LessonGuide>,
    /** whole-book notes for the scope («نخوان» rules that apply to every lesson) */
    val notes: List<String>,
    val chapUrl: String?,
    val pdfUrl: String?
)

data class LessonPages(val bookId: String, val n: Int, val title: String, val pages: Int, val read: Int, val passesDone: Int) {
    val left: Int get() = (pages - read).coerceAtLeast(0)
    val percent: Double get() = if (pages == 0) 1.0 else read.toDouble() / pages
}

data class BookPages(val bookId: String, val title: String, val subjectId: String, val lessons: List<LessonPages>) {
    val pages: Int get() = lessons.sumOf { it.pages }
    val read: Int get() = lessons.sumOf { it.read }
    val left: Int get() = pages - read
    val percent: Double get() = if (pages == 0) 1.0 else read.toDouble() / pages
}

data class SubjectPages(val subjectId: String, val title: String, val books: List<BookPages>) {
    val pages: Int get() = books.sumOf { it.pages }
    val read: Int get() = books.sumOf { it.read }
    val left: Int get() = pages - read
    val percent: Double get() = if (pages == 0) 1.0 else read.toDouble() / pages
}

object Guide {
    private fun ranges(pages: List<Int>): List<IntRange> {
        if (pages.isEmpty()) return emptyList()
        val s = pages.distinct().sorted()
        val out = mutableListOf<IntRange>()
        var a = s[0]; var p = s[0]
        for (x in s.drop(1)) { if (x == p + 1) p = x else { out += a..p; a = x; p = x } }
        out += a..p
        return out
    }

    fun lesson(b: Book, l: Lesson, scope: Scope): LessonGuide {
        val read = l.pagesFor(scope)
        val sections = l.sections
        val must = ranges(read).map { r ->
            val lbl = sections.filter { s -> s.startPage <= r.last && s.endPage >= r.first &&
                    (if (scope == Scope.KONKUR) s.mustReadKonkur ?: s.mustRead else s.mustReadNahaei ?: s.mustRead) }
                .mapNotNull { it.note?.substringBefore(" —")?.trim()?.takeIf { n -> n.isNotBlank() } ?: it.type.fa }.distinct().joinToString("، ")
            PageRange(r.first, r.last, Tone.clean(Fa.text(lbl.ifBlank { "متن درس" })))
        }
        val skipSec = l.skippedSections(scope).map { PageRange(it.startPage, it.endPage, Tone.clean(Fa.text(it.note ?: it.type.fa))) }
        val all = (l.startPage..maxOf(l.startPage, l.endPage)).toList()
        val notRead = all.filter { it !in read }
        val exNote = l.exclusionNotes.filter { it.isNotBlank() }.joinToString("؛ ").ifBlank { null }
        val extra = ranges(notRead).filter { r -> skipSec.none { it.from <= r.first && it.to >= r.last } }
            .map { PageRange(it.first, it.last, Tone.clean(Fa.text(if (scope == Scope.KONKUR) exNote ?: "حذف از کنکور" else "خارج از امتحان نهایی"))) }
        return LessonGuide(b.id, l.n, Tone.clean(Fa.text(l.title)), l.startPage, l.endPage, all.size, l.konkurPages.size, l.nahaeiPages.size,
            must, (skipSec + extra).sortedBy { it.from }, listOfNotNull(l.notes?.let { Tone.clean(Fa.text(it)) }).take(1) + l.exclusionNotes.map { Tone.clean(Fa.text(it)) },
            scope, l.pagesKnown && read.isEmpty())
    }

    /** scope of a book for this student: Konkur books → KONKUR, نهایی-only books → NAHAEI */
    fun scopeOf(b: Book): Scope = if (b.inKonkur) Scope.KONKUR else Scope.NAHAEI

    fun book(data: StudyData, bookId: String, scope: Scope? = null): BookGuide? {
        val b = data.bookById[bookId] ?: return null
        val sc = scope ?: scopeOf(b)
        val ls = b.lessons.filter { it.pagesKnown }.map { lesson(b, it, sc) }
        return BookGuide(b.id, Texts.bookShort(b), b.grade, b.subjectId, ls.sumOf { it.totalPages }, b.lessons.sumOf { it.konkurPages.size },
            b.lessons.sumOf { it.nahaeiPages.size }, b.inKonkur, b.isFinalExam, ls,
            (if (sc == Scope.KONKUR) b.bookNotesKonkur else b.bookNotesNahaei).map { Tone.clean(Fa.text(it)) }, b.chapUrl, b.pdfUrl)
    }

    /** every real (paged) book of the three grades, in grade order */
    fun books(data: StudyData, scope: Scope? = null): List<BookGuide> =
        data.books.filter { it.grade in 10..12 && it.lessons.any { l -> l.pagesKnown } }.sortedWith(compareBy({ it.grade }, { it.id })).mapNotNull { book(data, it.id, scope) }

    /**
     * Pages read per lesson/book/subject from the planner progress (reading items `rd:{book}:{lesson}:{pass}`).
     * [pass] = which pass to count (1 = first reading); passesDone = passes completed for the lesson.
     */
    fun progress(data: StudyData, planner: Planner, profile: UserProfile, progress: Map<String, ItemProgress>, pass: Int = 1,
                 settings: PlanSettings = PlanSettings()): List<SubjectPages> =
        planner.activeSubjects(profile, settings = settings).map { s ->
            val final = planner.isFinalOnly(s, profile.target)
            val scope = if (final) Scope.NAHAEI else Scope.KONKUR
            val books = planner.plannableBooks(s, profile, settings).filter { it.lessons.any { l -> l.pagesKnown } }.map { b ->
                BookPages(b.id, Texts.bookShort(b), s.id, b.lessons.filter { it.pagesKnown && it.pagesFor(scope).isNotEmpty() }.map { l ->
                    val n = l.pagesFor(scope).size
                    val done = progress["rd:${b.id}:${l.n}:$pass"]?.done ?: 0.0
                    val passes = (1..4).takeWhile { k -> (progress["rd:${b.id}:${l.n}:$k"]?.done ?: 0.0) >= 0.999 }.count()
                    LessonPages(b.id, l.n, Tone.clean(Fa.text(l.title)), n, (done * n).roundToInt().coerceIn(0, n), passes)
                })
            }
            SubjectPages(s.id, s.title, books)
        }
}
