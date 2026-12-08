package ir.konkur.engine

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * v5: weekly minutes per subject = Konkur coefficient × weakness gap × remaining volume, clamped to a min/max share
 * so every subject is studied every week and none takes over the week. The planner steers its daily choice with it.
 */
data class AllocationRow(
    val subjectId: String,
    val title: String,
    val coefficient: Double,
    /** weakness gap of the subject level (1.85 از صفر … 0.65 عالی) */
    val gap: Double,
    /** remaining first-pass work in minutes (volume) */
    val volumeMinutes: Int,
    val rawWeight: Double,
    /** final share of the week (0..1) after the min/max clamp */
    val share: Double,
    val minutes: Int,
    val minShare: Double,
    val maxShare: Double,
    val pages: Int = 0,
    val difficulty: Double = 3.0,
    val importance: Double = 2.0,
    /** "heavy" | "medium" | "light" (alternate heavy and light in a day) */
    val weight: String
)

data class WeekAllocation(val weekStart: Long, val budgetMinutes: Int, val rows: List<AllocationRow>) {
    fun minutesOf(sid: String): Int = rows.firstOrNull { it.subjectId == sid }?.minutes ?: 0
    /** plain text table (Persian) for the report / debug */
    fun table(): String = buildString {
        append(WeeklyAllocation.FORMULA_FA + "\n")
        append("درس | ضریب | فاصله | صفحه | سختی | اهمیت | حجم دقیقه | وزن | سهم | دقیقهٔ هفته\n")
        for (r in rows) append("${r.title} | ${Fa.digits(r.coefficient.toString())} | ${Fa.digits("%.2f".format(r.gap))} | ${Fa.digits(r.pages)} | ${Fa.digits("%.1f".format(r.difficulty))} | ${Fa.digits("%.1f".format(r.importance))} | ${Fa.digits(r.volumeMinutes)} | ${Fa.digits("%.1f".format(r.rawWeight))} | ${Fa.percent(r.share)} | ${Fa.digits(r.minutes)}\n")
    }
}

object WeeklyAllocation {
    data class Input(val subjectId: String, val title: String, val coefficient: Double, val gap: Double, val volumeMinutes: Double, val weight: String,
                     val pages: Int = 0, val difficulty: Double = 3.0, val importance: Double = 2.0)

    /**
     * @param minShare floor of every subject's share (default: half of an equal share, at least 3 %)
     * @param maxShare ceiling (default 18 %, or two equal shares when there are few subjects)
     */
    fun compute(weekStart: Long, budget: Int, subjects: List<Input>, minShare: Double? = null, maxShare: Double? = null,
                minFor: Map<String, Double> = emptyMap(), maxFor: Map<String, Double> = emptyMap(),
                weightOf: ((Input) -> Double)? = null): WeekAllocation {
        val live = subjects.filter { it.volumeMinutes > 0.5 }
        if (live.isEmpty() || budget <= 0) return WeekAllocation(weekStart, budget, emptyList())
        val n = live.size
        val lo = minShare ?: max(0.03, 0.5 / n)
        val hi = max(maxShare ?: max(0.18, 2.0 / n), lo)
        val raw = live.associate { it.subjectId to max(1e-6, weightOf?.invoke(it) ?: rawWeight(it)) }
        val sum = raw.values.sum()
        var share = raw.mapValues { it.value / sum }.toMutableMap()
        fun hiOf(k: String) = min(hi, maxFor[k] ?: 1.0)
        // iterative clamp + renormalise of the free shares
        repeat(12) {
            fun loOf(k: String) = min(max(lo, minFor[k] ?: 0.0), hiOf(k))
            val fixedLo = share.filter { (k, v) -> v <= loOf(k) }.keys
            val fixedHi = share.filter { (k, v) -> v >= hiOf(k) }.keys - fixedLo
            val fixedSum = fixedLo.sumOf { loOf(it) } + fixedHi.sumOf { hiOf(it) }
            val free = share.keys - fixedLo - fixedHi
            val freeRaw = free.sumOf { raw.getValue(it) }
            val next = share.keys.associateWith { k -> when (k) { in fixedLo -> loOf(k); in fixedHi -> hiOf(k)
                else -> if (freeRaw > 0) (1 - fixedSum).coerceAtLeast(0.0) * raw.getValue(k) / freeRaw else 0.0 } }
            if (next.all { (k, v) -> kotlin.math.abs(v - share.getValue(k)) < 1e-9 }) return@repeat
            share = next.toMutableMap()
        }
        val tot = share.values.sum().takeIf { it > 0 } ?: 1.0
        share = share.mapValues { it.value / tot }.toMutableMap()
        val rows = live.map { s ->
            val sh = share.getValue(s.subjectId)
            AllocationRow(s.subjectId, s.title, s.coefficient, s.gap, s.volumeMinutes.roundToInt(), raw.getValue(s.subjectId), sh,
                (sh * budget).roundToInt(), max(lo, minFor[s.subjectId] ?: 0.0), min(hi, maxFor[s.subjectId] ?: 1.0), s.pages, s.difficulty, s.importance, s.weight)
        }.sortedByDescending { it.share }
        return WeekAllocation(weekStart, budget, rows)
    }

    /**
     * weight = coefficient × weakness gap × √(remaining minutes ÷ 60) × difficulty ÷ 3 × (0.7 + 0.15 × importance)
     * (importance = average lesson yield 1–3; pages and difficulty from books.json). The share is then clamped to the
     * min/max share so every subject gets time every week and no subject takes over.
     */
    fun rawWeight(i: Input): Double = i.coefficient.coerceAtLeast(0.5) * i.gap * kotlin.math.sqrt(i.volumeMinutes / 60.0) *
        (i.difficulty / 3.0) * (0.7 + 0.15 * i.importance)

    const val FORMULA_FA = "وزن = ضریب × فاصلهٔ سطح × جذر ساعت باقی‌مانده × سختی ÷ ۳ × (۰٫۷ + ۰٫۱۵ × اهمیت)؛ سهم بین کف و سقف"

    /** helper used by the planner and by the app (no plan needed): coefficient for a نهایی-only subject is 1 */
    fun coefficientFor(planner: Planner, s: Subject, target: Target): Double =
        if (planner.isFinalOnly(s, target)) 1.0 else planner.coefficient(s, target).takeIf { it > 0 } ?: (s.coefficientFarhangian ?: 1.0)

    @Suppress("unused") private fun clamp(x: Double, a: Double, b: Double) = min(max(x, a), b)
}
