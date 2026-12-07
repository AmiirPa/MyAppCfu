package ir.konkur.engine

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * v9 checklist 9 «فاصله‌ی ۱ تا ۳ روزه بین درس و تست آن»: the first-pass lesson test (tt:…:1 with its analysis) comes
 * [TEST_GAP_MIN]–[TEST_GAP_MAX] days after the last day of that lesson's first reading.
 *
 * [measure] / [readEnd] only; the placement is [LessonTests] (runs after PassFirst + PrereqOrder on the final readings).
 */
object TestGap {
    data class Report(val tests: Int, val inWindow: Int, val sameDayOrBefore: Int, val moved: Int)

    private fun lessonKey(p: Portion): String? {
        val id = p.itemId.removePrefix("an:")
        if (!id.startsWith("tt:") || p.pass > 1) return null
        val s = id.split(':'); return if (s.size >= 3) s[1] + ":" + s[2] else null
    }
    fun isTestBlock(b: PlannedBlock) = b.portions.isNotEmpty() && b.portions.all { lessonKey(it) != null || it.kind == TaskKind.ANALYSIS && it.itemId.startsWith("an:tt:") }

    fun partnerOk(b: PlannedBlock): Boolean = !b.optional && b.portions.isNotEmpty() && b.kind != TaskKind.MOCK_EXAM && b.kind != TaskKind.INSTITUTE_EXAM &&
        b.portions.none { PrereqOrder.isFirstRead(it) || it.kind == TaskKind.REVIEW || it.kind == TaskKind.WEEKLY_REVIEW || it.kind == TaskKind.MONTHLY_REVIEW ||
            it.kind == TaskKind.HOMEWORK || lessonKey(it) != null || it.itemId.startsWith("an:tt:") ||
            // v9 engine5: a coverage «آشنایی» (CoverageGuard, sk:) is the only session of its lesson — moved later it can fall
            // after the lesson's deadline (V7SmartTest.coverageAudit: دینی/سلامت دوازدهم درس ۱۰ lost their only session)
            it.itemId.startsWith("sk:") } &&
        PassFirst.flexible(b)

    /** the last day of each lesson's first reading */
    fun readEnd(blocks: List<PlannedBlock>): Map<String, Long> {
        val out = HashMap<String, Long>()
        for (b in blocks) for (p in b.portions) if (p.kind == TaskKind.READ_TEXTBOOK && p.pass <= 1 && p.bookId != null && p.lessonN != null) {
            val k = "${p.bookId}:${p.lessonN}"; if ((out[k] ?: Long.MIN_VALUE) < b.epochDay) out[k] = b.epochDay
        }
        return out
    }

    fun measure(blocks: List<PlannedBlock>, earliest: (Long) -> Long = { it }): Report {
        val re = readEnd(blocks)
        var n = 0; var inW = 0; var bad = 0
        for (b in blocks) for (p in b.portions) { val k = lessonKey(p) ?: continue; if (p.itemId.startsWith("an:")) continue
            val e = re[k] ?: continue; n++
            val lo = earliest(e + TEST_GAP_MIN); val hi = maxOf(lo, e + TEST_GAP_MAX) + (lo - (e + TEST_GAP_MIN))
            if (b.epochDay <= e) bad++ else if (b.epochDay in lo..hi) inW++ }
        return Report(n, inW, bad, 0)
    }
}
