package com.example.data.exam

import com.example.data.adaptive.Konkoor1406TarazCalculator
import kotlin.math.roundToInt

/**
 * نمره‌دهی جلسهٔ کنکور با نمرهٔ منفی (۳ غلط = ۱ درست) و برآورد تراز/رتبه.
 *
 * درصد هر درس = (۳ × درست − غلط) ÷ (۳ × کل سؤال‌ها) × ۱۰۰ ؛ می‌تواند منفی شود (کمینه −۳۳٫۳).
 * تراز و رتبه فقط «تخمینی» است: تراز واقعی به میانگین و انحراف معیار همهٔ داوطلبان همان سال
 * بستگی دارد و سنجش جدول رسمیِ درصد به رتبه منتشر نمی‌کند.
 */
object ExamScoring1406 {

    enum class Outcome { CORRECT, WRONG, BLANK }

    data class SubjectScore(
        val key: String,
        val title: String,
        val total: Int,
        val correct: Int,
        val wrong: Int,
        val blank: Int
    ) {
        val percent: Double get() = percentOf(correct, wrong, total)
    }

    data class Estimate(
        val weightedPercent: Double,
        val konkoorTaraz: Int,
        val rankLow: Int,
        val rankHigh: Int
    )

    fun percentOf(correct: Int, wrong: Int, total: Int): Double {
        if (total <= 0) return 0.0
        val raw = (correct * KonkoorExamBlueprint1406.WRONG_PENALTY_DIVISOR - wrong).toDouble() /
            (total * KonkoorExamBlueprint1406.WRONG_PENALTY_DIVISOR) * 100.0
        return raw.coerceIn(-100.0 / KonkoorExamBlueprint1406.WRONG_PENALTY_DIVISOR, 100.0)
    }

    fun outcome(chosen: Int?, correctIndex: Int): Outcome = when (chosen) {
        null -> Outcome.BLANK
        correctIndex -> Outcome.CORRECT
        else -> Outcome.WRONG
    }

    /** [answers]: شمارهٔ سؤال → گزینهٔ انتخابی (۰ تا ۳). */
    fun score(set: ExamCatalog1406.ExamSet, answers: Map<Int, Int>): List<SubjectScore> {
        val out = LinkedHashMap<String, IntArray>() // total, correct, wrong, blank
        val titles = LinkedHashMap<String, String>()
        for (run in set.booklets) for (q in run.questions) {
            val key = q.section.scoreKey
            titles.putIfAbsent(key, q.section.title)
            val a = out.getOrPut(key) { IntArray(4) }
            a[0]++
            when (outcome(answers[q.number], q.item.correctOptionIndex)) {
                Outcome.CORRECT -> a[1]++
                Outcome.WRONG -> a[2]++
                Outcome.BLANK -> a[3]++
            }
        }
        return out.map { (k, a) -> SubjectScore(k, titles[k].orEmpty(), a[0], a[1], a[2], a[3]) }
    }

    /**
     * برآورد تراز بخش آزمون با ضرایب KONKOOR_SPECS (همان ماشین‌حساب تراز اپ) و بازهٔ رتبه.
     * تاریخ و جغرافیا در ضرایب یک کلید «history» دارند؛ میانگین وزنی دو درس گرفته می‌شود.
     */
    fun estimate(scores: List<SubjectScore>): Estimate {
        val byKey = scores.associateBy { it.key }
        fun pct(vararg keys: String): Double? {
            val list = keys.mapNotNull { byKey[it] }
            if (list.isEmpty()) return null
            val total = list.sumOf { it.total }
            return percentOf(list.sumOf { it.correct }, list.sumOf { it.wrong }, total)
        }
        val mapped = mapOf(
            "fonoon" to pct("fonoon"),
            "math" to pct("math"),
            "arabic" to pct("arabic"),
            "philosophy" to pct("philosophy"),
            "sociology" to pct("sociology"),
            "history" to pct("history", "geography"),
            "economics" to pct("economics"),
            "psychology" to pct("psychology")
        )
        val specs = Konkoor1406TarazCalculator.KONKOOR_SPECS.filter { mapped[it.id] != null }
        val coeff = specs.sumOf { it.coefficient }
        val weighted = if (coeff <= 0.0) 0.0 else specs.sumOf { (mapped[it.id] ?: 0.0) * it.coefficient } / coeff
        val taraz = (4600.0 + (weighted.coerceAtLeast(0.0) / 100.0) * 6400.0).roundToInt().coerceIn(4000, 11200)
        val (lo, hi) = rankBand(taraz)
        return Estimate(weighted, taraz, lo, hi)
    }

    /**
     * بازهٔ رتبهٔ کشوری بسیار تقریبی (گروه انسانی، حدود ۲۹۰ هزار داوطلب در ۱۴۰۴) فقط برای جهت‌گیری.
     * جدول رسمی نیست؛ در صفحهٔ نتیجه با برچسب «تخمینی» نشان داده می‌شود.
     */
    fun rankBand(taraz: Int): Pair<Int, Int> = when {
        taraz >= 10000 -> 1 to 300
        taraz >= 9500 -> 300 to 1_500
        taraz >= 9000 -> 1_500 to 4_000
        taraz >= 8500 -> 4_000 to 9_000
        taraz >= 8000 -> 9_000 to 18_000
        taraz >= 7500 -> 18_000 to 32_000
        taraz >= 7000 -> 32_000 to 55_000
        taraz >= 6500 -> 55_000 to 85_000
        taraz >= 6000 -> 85_000 to 125_000
        taraz >= 5500 -> 125_000 to 175_000
        else -> 175_000 to 290_000
    }
}
