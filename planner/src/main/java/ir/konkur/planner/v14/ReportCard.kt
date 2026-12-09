package ir.konkur.planner.v14

import kotlin.math.roundToInt

/**
 * v14 کارنامه: Konkur percent with negative marking (every 3 wrong answers cancel 1 correct one):
 *   percent = (3·correct − wrong) / (3·questions) × 100, questions = correct + wrong + blank (can be negative, min −33.3).
 * Weighted score = Σ coef·percent / Σ coef over the subjects that were in the test (a «تراز»-free honest summary).
 * Pure Kotlin; ReportCardTest checks the numbers.
 */
object ReportCard {
    data class Row(val subject: String, val correct: Int, val wrong: Int, val blank: Int) {
        val questions: Int get() = correct + wrong + blank
    }

    fun percent(correct: Int, wrong: Int, blank: Int): Double {
        val n = correct + wrong + blank
        if (n <= 0) return 0.0
        return (3.0 * correct - wrong) / (3.0 * n) * 100.0
    }
    fun percent(r: Row) = percent(r.correct, r.wrong, r.blank)

    /** Σ coef·pct / Σ coef; subjects with no questions or a coefficient of 0 are left out; null when nothing counts */
    fun weighted(rows: List<Row>, coef: Map<String, Int>): Double? {
        var num = 0.0; var den = 0
        for (r in rows) { val c = coef[r.subject] ?: 0; if (r.questions <= 0 || c <= 0) continue; num += c * percent(r); den += c }
        return if (den == 0) null else num / den
    }

    /** the same with a whole test: correct / wrong / blank summed */
    fun total(rows: List<Row>): Double = percent(rows.sumOf { it.correct }, rows.sumOf { it.wrong }, rows.sumOf { it.blank })

    /** «۴۵٫۸٪» style: one decimal, Persian digits through [digits] */
    fun label(p: Double, digits: (String) -> String = { it }): String {
        val v = (p * 10).roundToInt() / 10.0
        val s = if (v == v.toInt().toDouble()) v.toInt().toString() else v.toString().replace('.', '٫')
        return digits(s) + "٪"
    }

    /** input checks: non-negative, and not more answers than the subject's Konkur questions × 2 (a typo guard) */
    fun validate(r: Row, max: Int = 200): String? = when {
        r.correct < 0 || r.wrong < 0 || r.blank < 0 -> "عدد منفی نمی‌شود"
        r.questions > max -> "تعداد سؤال‌ها زیاد است"
        else -> null
    }

    data class Point(val day: Long, val percent: Double)
    /** trend of one subject over reports (oldest first): one point per report that had this subject */
    fun trend(reports: List<Pair<Long, List<Row>>>, subject: String): List<Point> =
        reports.sortedBy { it.first }.mapNotNull { (day, rows) -> rows.firstOrNull { it.subject == subject && it.questions > 0 }?.let { Point(day, percent(it)) } }

    /** change of the last point vs the one before (null when < 2 points) */
    fun delta(points: List<Point>): Double? = if (points.size < 2) null else points.last().percent - points[points.size - 2].percent
}
