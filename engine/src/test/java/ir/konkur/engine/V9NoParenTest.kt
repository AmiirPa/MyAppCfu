package ir.konkur.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v9 (app worker 18:40, main 19:19): one source of truth for «′/day for k passes», and no parentheses in any
 * user-facing engine string (plan messages, warnings, tips, block / portion / step texts, breakdown lines, day lines).
 */
class V9NoParenTest {
    private fun texts(r: PlanResult): List<String> = r.blocks.flatMap { b ->
        listOf(b.title, b.shortTitle, b.shortDetail, b.fullDetail, b.note ?: "", b.breakTip ?: "") + b.steps.map { it.title } + b.split.map { it.line } +
            b.portions.flatMap { p -> listOf(p.title, p.detail, p.shortTitle, p.shortDetail, p.fullDetail) + p.steps.map { it.title } }
    } + r.warnings + r.messages + r.tips + r.breakdown?.lines.orEmpty()

    @Test fun onePassPerDayIsTheBreakdownNumber() {
        for (m in listOf(120, 360, 600)) {
            val st = V9Hours.plan(m).first.stats
            println("PERDAY $m′: onePass ${st.onePassPerDay} threePass ${st.threePassPerDay} perDayForPasses ${st.perDayForPasses}")
            if (st.onePassPerDay == 0 && st.threePassPerDay == 0) continue   // the time holds the passes: no shortfall numbers
            assertEquals(st.perDayForPasses[0], st.onePassPerDay)
            assertEquals(st.perDayForPasses[2], st.threePassPerDay)
        }
    }

    @Test fun noParenthesesInUserText() {
        val plans = listOf(V9Hours.plan(120).first, V9Hours.plan(360).first, V3.plan, Plans.medium)
        val bad = plans.flatMap { texts(it) }.filter { it.contains('(') || it.contains(')') }.distinct()
        println("PAREN ${bad.size}: ${bad.take(12)}")
        assertTrue("parentheses in ${bad.size} user strings, e.g. ${bad.take(5)}", bad.isEmpty())
    }
}
