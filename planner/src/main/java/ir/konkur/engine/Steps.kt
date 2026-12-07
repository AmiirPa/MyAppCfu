package ir.konkur.engine

import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * v4: one named sub-part of a task with its own minutes and quantity, e.g.
 * «قواعد: حروف مشبهة بالفعل» 15′, «۸ لغت تازهٔ درس ۱» 6′, «ترجمهٔ متن ص ۲ تا ۴» 15′.
 * Steps of a portion always add up to the portion's minutes. Order follows the research: skill/grammar first while
 * fresh, then translation/reading, short vocab bursts at the end (and in the morning micro slots, spaced).
 */
@Serializable
data class Step(
    val title: String,
    val minutes: Int,
    /** a count when the step has one (words, tests, questions, verses, pages) */
    val quantity: Int? = null,
    /** «لغت» «تست» «سؤال» «بیت» «صفحه» … */
    val unit: String? = null,
    /** skill id: grammar, vocab, translation, comprehension, reading, text, examples, tests, mixed_tests, recall, aruz, arayeh,
     *  mani, dastoor, loghat, tarikh_adabiat, video, pause_recall, analysis, review, writing, listening, gate, summary */
    val skill: String
)

object Steps {
    private fun lessonOf(data: StudyData?, bookId: String?, n: Int?): Lesson? =
        if (data == null || bookId == null || n == null) null else data.bookById[bookId]?.lessons?.firstOrNull { it.n == n }

    /** topic name for a lesson: research topic map → lesson title */
    fun topicOf(data: StudyData?, bookId: String?, n: Int?): String? {
        if (bookId == null || n == null) return null
        data?.v5?.topics?.get(bookId)?.get(n)?.let { return it }
        return lessonOf(data, bookId, n)?.title?.let { Tone.clean(Fa.text(it)) }
    }

    /** «ریاضی ۱۲، درس ۲: …» */
    fun lessonLabel(data: StudyData?, sid: String, bookId: String?, n: Int?): String {
        val g = bookId?.let { data?.bookById?.get(it)?.grade }?.takeIf { it in 10..12 }?.let { " ${Fa.digits(it)}" } ?: ""
        val s = Presenter.subjectShort(sid, data)
        val t = lessonOf(data, bookId, n)?.title?.let { Tone.clean(Fa.text(it)) }
        return if (n == null) "$s$g" else "$s$g، درس ${Fa.digits(n)}" + (t?.let { ": $it" } ?: "")
    }

    private fun pagesText(ps: List<Int>): String = if (ps.isEmpty()) "" else if (ps.size == 1) "ص ${Fa.digits(ps[0])}" else "ص ${Fa.digits(ps.first())} تا ${Fa.digits(ps.last())}"

    /** distribute [total] minutes over weights; steps < 3 minutes are merged into the previous one */
    private fun alloc(total: Int, parts: List<Pair<Int, (Int) -> Step>>): List<Step> {
        val ps = parts.filter { it.first > 0 }
        if (ps.isEmpty() || total <= 0) return emptyList()
        val w = ps.sumOf { it.first }.toDouble()
        val mins = ps.map { max(0, (total * it.first / w).roundToInt()) }.toMutableList()
        mins[mins.lastIndex] += total - mins.sum()
        val out = mutableListOf<Step>()
        var carry = 0
        for (i in ps.indices) {
            val m = mins[i] + carry
            if (m < 3 && i < ps.lastIndex) { carry = m; continue }
            carry = 0
            if (m < 3 && out.isNotEmpty()) { val l = out.removeAt(out.lastIndex); out += l.copy(minutes = l.minutes + m); continue }
            out += ps[i].second(m)
        }
        return out
    }

    private fun words(min: Int, perMin: Double = 0.8) = max(3, (min * perMin).roundToInt())

    fun forPortion(p: Portion, data: StudyData?, level: Level = Level.MEDIUM): List<Step> {
        val m = p.minutes
        if (m <= 0) return emptyList()
        val v5 = data?.v5 ?: StrategyV5()
        val voc = v5.vocabFor(level)
        val n = p.lessonN ?: p.lessons.lastOrNull()
        val topic = topicOf(data, p.bookId, n)
        val pages = p.pages
        val lessonPages = lessonOf(data, p.bookId, n)?.let { l -> l.pagesFor(p.scope).ifEmpty { (l.startPage..l.endPage).toList() } }.orEmpty()
        val firstHalf = pages.isEmpty() || lessonPages.isEmpty() || lessonPages.indexOf(pages.first()).let { it < 0 || it < lessonPages.size / 2 }
        val sid = p.subjectId
        val lbl = n?.let { "درس ${Fa.digits(it)}" } ?: ""
        val reading = p.kind == TaskKind.READ_TEXTBOOK || p.kind == TaskKind.READ_HELPER || p.kind == TaskKind.PREREQ || p.kind == TaskKind.FINAL_PREP
        fun st(t: String, sk: String, q: Int? = null, u: String? = null): (Int) -> Step = { mm -> Step(Tone.clean(Fa.text(t)), mm, q, u, sk) }
        return when {
            p.kind == TaskKind.VIDEO -> {
                val seg = v5.videoSegment.coerceIn(15, 30)
                val from = p.videoFrom ?: 0
                val to = p.videoTo ?: (from + m)
                val footage = max(1, to - from)
                val chunks = max(1, (m + seg - 1) / seg)
                val out = mutableListOf<Step>()
                var used = 0
                for (i in 0 until chunks) {
                    val a = from + footage * i / chunks; val b = from + footage * (i + 1) / chunks
                    val wall = if (i == chunks - 1) m - used else m / chunks
                    val pause = if (wall >= 12) 3 else 0
                    out += Step("فیلم قطعهٔ ${Fa.digits(i + 1)}: دقیقه ${Fa.digits(a)} تا ${Fa.digits(b)} · وسطش ۲۰-۲۰-۲۰", wall - pause, null, null, "video")
                    if (pause > 0) out += Step("مکث: ۳ نکته از حفظ بنویس یا مثال را خودت حل کن", pause, 3, "نکته", "pause_recall")
                    used += wall
                }
                out
            }
            sid == "arabic" && reading && !p.itemId.startsWith("pre:") -> {
                val vw = level <= Level.VERY_WEAK
                val sp = v5.split(if (vw) "arabic_vw" else "arabic")
                if (firstHalf) alloc(m, listOf(
                    (sp["vocab"] ?: 10) to st("${Fa.digits(voc.arNew)} لغت تازهٔ $lbl در جمله + مرور کارت‌ها", "vocab", voc.arNew, "لغت"),
                    ((sp["translation"] ?: 20) + 10) to st("متن و ترجمهٔ $lbl ${pagesText(pages)}", "translation"),
                    (sp["comprehension"] ?: 0) to st("یک درک مطلب کوتاه از متن درس", "comprehension", 1, "متن"),
                    5 to st("ترجمهٔ ۳ جمله از حفظ و تطبیق با کتاب", "recall", 3, "جمله")))
                else alloc(m, listOf(
                    (sp["grammar"] ?: 20) + 5 to st("قواعد: ${topic ?: lbl} · بخش اعلموا", "grammar"),
                    (sp["translation"] ?: 20) to st("تمرین‌های کتاب ${pagesText(pages)} و تعریب", "translation"),
                    (sp["vocab"] ?: 10) to st("${Fa.digits(voc.arNew)} لغت $lbl · مرور چندروز بعد", "vocab", voc.arNew, "لغت")))
            }
            sid == "english" && reading && !p.itemId.startsWith("pre:") -> {
                val sp = v5.split("english")
                alloc(m, listOf(
                    (sp["grammar"] ?: 15) to st("گرامر: ${topic ?: lbl}", "grammar"),
                    (sp["vocab"] ?: 15) to st("${Fa.digits(voc.enNew)} لغت Lesson ${n ?: 1} ${pagesText(pages)} در جمله", "vocab", voc.enNew, "لغت"),
                    (sp["reading"] ?: 15) to st("یک Reading و یک Cloze درس", "reading", 1, "متن"),
                    (sp["writing"] ?: 8) to st("Writing: ۳ جمله با گرامر درس", "writing", 3, "جمله"),
                    (sp["listening"] ?: 7) to st("Listening درس با تکرار بلند", "listening")))
            }
            sid == "math" && reading && !p.itemId.startsWith("pre:") -> {
                val sp = v5.split("math")
                val name = lessonLabel(data, sid, p.bookId, n)
                alloc(m, listOf(
                    (sp["lesson_or_video"] ?: 25) to st("درسنامهٔ $name ${pagesText(pages)}", "text"),
                    (sp["worked_examples"] ?: 10) to st("مثال‌های حل‌شده را بدون نگاه دوباره حل کن", "examples"),
                    (sp["tutorial_tests"] ?: 20) to st("${Fa.digits(max(3, (sp["tutorial_tests"] ?: 20) * m / 60 / 4))} تمرین کار در کلاس", "tests", max(3, (sp["tutorial_tests"] ?: 20) * m / 60 / 4), "تمرین"),
                    (sp["mixed_tests"] ?: 5) to st("۲ تست مختلط از درس‌های قبل", "mixed_tests", 2, "تست")))
            }
            sid == "literature" && reading -> {
                val sp = v5.split("fonoon")
                val verses = max(5, m / 4)
                alloc(m, listOf(
                    (sp["aruz_qafie"] ?: 25) to st("عروض و قافیه: تقطیع ${Fa.digits(verses)} بیت و تعیین وزن", "aruz", verses, "بیت"),
                    (sp["arayeh"] ?: 20) to st("آرایه‌های ${topic ?: lbl} ${pagesText(pages)}: هر آرایه با ۲ مثال", "arayeh"),
                    (sp["tarikh_adabiat_sabk"] ?: 15) to st("تاریخ ادبیات و سبک: کارت شاعر و اثر", "tarikh_adabiat")))
            }
            sid == "farsi" && reading -> {
                val sp = v5.split("farsi")
                alloc(m, listOf(
                    (sp["mani_mafhoom"] ?: 25) to st("معنی و مفهوم $lbl ${pagesText(pages)}", "mani"),
                    (sp["dastoor"] ?: 10) to st("دستور درس با ۳ مثال از متن", "dastoor", 3, "مثال"),
                    (sp["arayeh"] ?: 10) to st("آرایه‌های متن درس", "arayeh"),
                    (sp["loghat_emla"] ?: 10) to st("لغت و املای $lbl با پوشاندن معنی", "loghat"),
                    (sp["tarikh_adabiat"] ?: 5) to st("تاریخ ادبیات درس", "tarikh_adabiat")))
            }
            reading -> {
                // memory/concept subjects: preview → read in two chunks → keywords → retrieval
                val half = pages.size / 2
                val a = pages.take(max(1, half)); val b = pages.drop(max(1, half))
                val parts = mutableListOf<Pair<Int, (Int) -> Step>>()
                parts += 8 to st("پیش‌خوانی تیترها و شکل‌های ${topic?.let { "«$it»" } ?: lbl}", "preview")
                if (b.isEmpty()) parts += 60 to st("خواندن دقیق ${pagesText(a)}", "reading", a.size.takeIf { it > 0 }, "صفحه")
                else { parts += 30 to st("خواندن دقیق ${pagesText(a)}", "reading", a.size, "صفحه"); parts += 30 to st("خواندن دقیق ${pagesText(b)}", "reading", b.size, "صفحه") }
                parts += 12 to st("کلیدواژه‌ها و خلاصهٔ یک‌صفحه‌ای", "summary")
                parts += 10 to st("از حفظ: کتاب را ببند و ۵ نکته را بگو", "recall", 5, "نکته")
                alloc(m, parts)
            }
            p.kind.isTest -> {
                val t = p.tests ?: 0
                listOf(Step(if (t > 0) "${Fa.digits(t)} تست ${topic?.let { "«$it»" } ?: lbl} با زمان‌سنج" else "تست با زمان‌سنج", m, t.takeIf { it > 0 }, "تست", "tests"))
            }
            p.kind == TaskKind.ANALYSIS -> {
                val t = p.tests ?: 0
                alloc(m, listOf(60 to st("پاسخ تشریحی تست‌های غلط و نزده", "analysis", t.takeIf { it > 0 }, "تست"), 25 to st("علت هر غلط در دفتر خطا", "analysis"),
                    15 to st("۲ تست مشابه غلط‌ها دوباره بزن", "mixed_tests", 2, "تست")))
            }
            p.kind == TaskKind.TASHRIHI -> {
                val q = Regex("[۰-۹0-9]+").find(p.detail)?.value?.let { Fa.latinDigits(it).toIntOrNull() }
                alloc(m, listOf(70 to st("${q?.let { Fa.digits(it) + " " } ?: ""}سؤال نهایی $lbl را کامل بنویس", "writing", q, "سؤال"),
                    20 to st("تصحیح با پاسخ‌نامه و بارم", "analysis"), 10 to st("نکته‌های جاافتاده در دفتر خطا", "summary")))
            }
            p.kind == TaskKind.REVIEW || p.kind == TaskKind.WEEKLY_REVIEW || p.kind == TaskKind.MONTHLY_REVIEW ->
                alloc(m, listOf(40 to st("یادآوری از حفظ ${topic?.let { "«$it»" } ?: lbl} بدون کتاب", "recall"), 40 to st("تطبیق با خلاصه و هایلایت‌ها", "review"),
                    20 to st("۳ نکتهٔ جاافتاده روی کارت", "summary", 3, "کارت")))
            p.kind == TaskKind.HOMEWORK -> listOf(Step(Tone.clean(p.title), m, null, null, "recall"))
            p.kind == TaskKind.DRILL && sid == "arabic" -> alloc(m, listOf(60 to st("${Fa.digits(voc.arNew)} لغت عربی تازه + مرور کارت‌های لغت", "vocab", voc.arNew, "لغت"), 40 to st("ترجمهٔ ۵ جملهٔ کتاب", "translation", 5, "جمله")))
            p.kind == TaskKind.DRILL && sid == "english" -> alloc(m, listOf(60 to st("${Fa.digits(voc.enNew)} لغت انگلیسی تازه با تلفظ", "vocab", voc.enNew, "لغت"), 40 to st("۵ جمله با گرامر درس", "writing", 5, "جمله")))
            p.kind == TaskKind.DRILL && sid == "literature" -> listOf(Step("تقطیع ۱۰ بیت و تعیین وزن", m, 10, "بیت", "aruz"))
            else -> listOf(Step(Tone.shorten(p.title, 60), m, p.tests, if (p.tests != null) "تست" else null, if (p.kind == TaskKind.MICRO) "vocab" else "other"))
        }
    }

    /** prepends the soft-start gate to a block's steps, taking its minutes from the first step */
    fun withGate(b: PlannedBlock, minutes: Int): PlannedBlock {
        val st = b.steps
        if (st.isEmpty() || st.first().skill == "gate") return b
        val g = minutes.coerceIn(5, 10).coerceAtMost(st.first().minutes - 3)
        if (g < 5) return b
        return b.copy(steps = listOf(gate(g), st.first().copy(minutes = st.first().minutes - g)) + st.drop(1))
    }

    /** the 5–10 minute soft start after teaching (research v5 post_teaching_gate) */
    fun gate(minutes: Int): Step = Step("شروع آرام: خط آخر جلسهٔ قبل و ۳ سؤال از حفظ", minutes, 3, "پرسش", "gate")
}
