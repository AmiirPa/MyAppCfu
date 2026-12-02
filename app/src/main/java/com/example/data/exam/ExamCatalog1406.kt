package com.example.data.exam

import com.example.data.curriculum.KonkoorReal1397to1400_1406
import com.example.data.curriculum.KonkoorReal1402Sessions1406
import com.example.data.curriculum.KonkoorReal1403Logic1406
import com.example.data.curriculum.KonkoorReal1403Ordibehesht1406
import com.example.data.curriculum.KonkoorReal1404Ordibehesht1406
import com.example.data.curriculum.KonkoorReal1404Tir1406
import com.example.data.curriculum.KonkoorReal1405Sessions1406
import com.example.data.curriculum.KonkoorRealFarhangian1406
import com.example.data.curriculum.KonkoorRealQuestions1406
import com.example.data.curriculum.PastKonkoorExamPaper
import com.example.data.curriculum.QuizQuestionItem

/**
 * فهرست جلسه‌های آزمون واقعی که در حالت «جلسهٔ کنکور» برگزار می‌شوند.
 * فقط از دفترچه‌های واقعی ثبت‌شده در بانک اپ (هر سؤال با منبع و کلید رسمی) ساخته می‌شود؛
 * هیچ سؤال تألیفی در این جلسه‌ها نیست.
 */
object ExamCatalog1406 {

    enum class Kind { KONKOOR, FARHANGIAN }

    data class ExamQuestion(
        /** شمارهٔ سؤال در دفترچهٔ رسمی. */
        val number: Int,
        val item: QuizQuestionItem,
        val section: KonkoorExamBlueprint1406.Section
    )

    data class BookletRun(
        val booklet: KonkoorExamBlueprint1406.Booklet,
        val questions: List<ExamQuestion>
    ) {
        val missingCount: Int get() = booklet.questionCount - questions.size
        val isComplete: Boolean get() = missingCount == 0
        /**
         * زمان این جلسه: اگر حداقل ۹۰٪ سؤال‌ها موجود باشد زمان رسمی کامل؛
         * وگرنه به نسبت تعداد سؤال موجود (گرد به بالا) تا فشار زمانی واقعی بماند.
         */
        val minutes: Int get() {
            if (questions.size * 10 >= booklet.questionCount * 9) return booklet.minutes
            val ratio = questions.size.toDouble() / booklet.questionCount
            return kotlin.math.ceil(booklet.minutes * ratio).toInt().coerceAtLeast(5)
        }
        val usesOfficialTime: Boolean get() = minutes == booklet.minutes
    }

    data class ExamSet(
        val id: String,
        val title: String,
        val subtitle: String,
        val year: Int,
        val kind: Kind,
        val booklets: List<BookletRun>,
        val sourceNote: String
    ) {
        val totalQuestions: Int get() = booklets.sumOf { it.questions.size }
        val officialQuestions: Int get() = booklets.sumOf { it.booklet.questionCount }
    }

    private val numberRegex = Regex("سؤال\\s*\\(?\\s*([0-9۰-۹]+)")

    fun questionNumber(item: QuizQuestionItem): Int? {
        val m = numberRegex.findAll(item.difficultyTag).lastOrNull() ?: return null
        val digits = m.groupValues[1].map { c ->
            if (c in '۰'..'۹') ('0' + (c - '۰')) else c
        }.joinToString("")
        return digits.toIntOrNull()
    }

    private data class Def(
        val id: String,
        val title: String,
        val subtitle: String,
        val year: Int,
        val kind: Kind,
        val paperIds: Set<String>,
        val source: String
    )

    private val defs = listOf(
        Def("k1405_mordad", "کنکور سراسری ۱۴۰۵", "مرداد ۱۴۰۵ — تنها نوبت", 1405, Kind.KONKOOR,
            setOf("exam_real_1405_mordad_b1", "exam_real_1405_mordad_b2"),
            "دفترچه‌های رسمی A321/A322 مرداد ۱۴۰۵ و کلید سنجش"),
        Def("k1404_tir", "کنکور سراسری ۱۴۰۴ — نوبت دوم", "تیر ۱۴۰۴", 1404, Kind.KONKOOR,
            setOf("exam_real_1404_tir", "exam_real_1404_tir_b2_logic", "exam_real_1404_tir_fill"),
            "دفترچه‌های رسمی 321A/322A تیر ۱۴۰۴ (dl.aligebra.com/PACKAGES/31/565) و کلید اولیهٔ سنجش"),
        Def("k1404_ord", "کنکور سراسری ۱۴۰۴ — نوبت اول", "اردیبهشت ۱۴۰۴", 1404, Kind.KONKOOR,
            setOf("exam_real_1404_ordibehesht", "exam_real_1404_ordibehesht_b1", "exam_real_1404_ordibehesht_b2"),
            "dl.aligebra.com/PACKAGES/31/564 — دفترچهٔ ۱ و ۲ و کلید رسمی سنجش"),
        Def("k1403_tir", "کنکور سراسری ۱۴۰۳ — نوبت دوم", "تیر ۱۴۰۳", 1403, Kind.KONKOOR,
            setOf("exam_real_1403_tir_b1", "exam_real_1403_tir_b2", "exam_real_1403_tir_b2_rest", "exam_real_1403_tir_b2_fill"),
            "دفترچه‌های رسمی 321A/322A تیر ۱۴۰۳ (dl.aligebra.com/PACKAGES/31/562) و کلید رسمی سنجش"),
        Def("k1403_ord", "کنکور سراسری ۱۴۰۳ — نوبت اول", "اردیبهشت ۱۴۰۳", 1403, Kind.KONKOOR,
            setOf(
                "exam_real_1403_ordibehesht_b1_math", "exam_real_1403_ordibehesht_b1_farsi",
                "exam_real_1403_ordibehesht_b1_soc", "exam_real_1403_ordibehesht_b1_psych",
                "exam_real_1403_ordibehesht_b2_arabic", "exam_real_1403_ordibehesht_b2_hist",
                "exam_real_1403_ordibehesht_b2_geo", "exam_real_1403_ordibehesht_b2_logic",
                "exam_real_1403_ordibehesht_b2_phil", "exam_real_1403_ordibehesht_b2_eco"
            ),
            "dl.aligebra.com/PACKAGES/31/561 — دفترچهٔ ۱ و ۲ و کلید رسمی سنجش"),
        Def("k1402_tir", "کنکور سراسری ۱۴۰۲ — نوبت دوم", "تیر ۱۴۰۲", 1402, Kind.KONKOOR,
            setOf("exam_real_1402_tir", "exam_real_1402_tir_fill"),
            "دفترچه‌های رسمی 321A/322A تیر ۱۴۰۲ (dl.aligebra.com/PACKAGES/31/559) و کلید اولیهٔ سنجش"),
        Def("k1402_dey", "کنکور سراسری ۱۴۰۲ — نوبت اول", "دی ۱۴۰۱", 1402, Kind.KONKOOR,
            setOf("exam_real_1402_dey", "exam_real_1402_dey_fill"),
            "دفترچه‌های رسمی 321A/322A دی ۱۴۰۱ (dl.aligebra.com/PACKAGES/31/558) و کلید اولیهٔ سنجش"),
        Def("f1405", "آزمون اختصاصی فرهنگیان ۱۴۰۵", "دفترچهٔ ویژهٔ دانشجو-معلم — مرداد ۱۴۰۵", 1405, Kind.FARHANGIAN,
            setOf("exam_real_farhangian_1405"),
            "دفترچهٔ رسمی A603 مرداد ۱۴۰۵ و کلید سنجش"),
        Def("f1404", "آزمون اختصاصی فرهنگیان ۱۴۰۴", "دفترچهٔ ویژهٔ دانشجو-معلم — اردیبهشت ۱۴۰۴", 1404, Kind.FARHANGIAN,
            setOf("exam_real_farhangian_1404"),
            "دفترچهٔ رسمی 603A اردیبهشت ۱۴۰۴ و کلید اولیهٔ سنجش")
    )

    /** همهٔ دفترچه‌های واقعی بانک اپ. */
    val allRealPapers: List<PastKonkoorExamPaper> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        KonkoorRealQuestions1406.papers + KonkoorReal1404Tir1406.papers + KonkoorReal1404Ordibehesht1406.papers +
            KonkoorReal1405Sessions1406.papers + KonkoorReal1402Sessions1406.papers + KonkoorReal1397to1400_1406.papers +
            KonkoorRealFarhangian1406.papers + KonkoorReal1403Logic1406.papers + KonkoorReal1403Ordibehesht1406.papers
    }

    private fun build(def: Def): ExamSet {
        val items = allRealPapers.filter { it.id in def.paperIds }.flatMap { it.questions }
        val byNumber = LinkedHashMap<Int, QuizQuestionItem>()
        for (q in items) {
            val n = questionNumber(q) ?: continue
            if (!byNumber.containsKey(n)) byNumber[n] = q
        }
        val booklets = if (def.kind == Kind.FARHANGIAN) listOf(KonkoorExamBlueprint1406.BOOKLET_FARHANGIAN)
        else KonkoorExamBlueprint1406.ENSANI_BOOKLETS
        val runs = booklets.map { b ->
            val qs = byNumber.entries
                .filter { (n, _) -> n in b.firstNumber..b.lastNumber }
                .sortedBy { it.key }
                .mapNotNull { (n, q) -> b.sectionFor(n)?.let { ExamQuestion(n, q, it) } }
            BookletRun(b, qs)
        }.filter { it.questions.isNotEmpty() }
        return ExamSet(def.id, def.title, def.subtitle, def.year, def.kind, runs, def.source)
    }

    val sets: List<ExamSet> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        defs.map(::build).filter { it.booklets.isNotEmpty() }
    }

    fun byId(id: String): ExamSet? = sets.firstOrNull { it.id == id }
}
