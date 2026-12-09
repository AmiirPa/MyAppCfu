package ir.konkur.engine

import org.junit.Assert.*
import org.junit.Test

class V8BudgetTest {
    private val v = V5

    /** audit serious: DailyPractice put 20–30′ on top of the day budget (60 → 78–80). Now every day stays within its budget. */
    @Test fun dailyPracticeStaysInsideTheBudget() {
        val inp = v.input.copy(horizonDays = 28)
        val r = v.planner.plan(inp)
        var days = 0; var withPractice = 0
        val over = mutableListOf<String>()
        for ((d, bs) in r.blocks.groupBy { it.epochDay }) {
            val budget = v.planner.dayInfo(d, inp).budget
            // the only allowed extra: the week-2 «آشنایی» (FirstTouch, ft:, 15′) when the day cannot give the minutes
            val ft = bs.filter { b -> b.portions.any { it.itemId.startsWith("ft:") } }
            assertTrue("آشنایی only in week 2", ft.all { it.epochDay in (v.start + 7) until (v.start + 14) })
            val used = bs.filter { !it.optional && it !in ft }.sumOf { it.minutes }
            days++
            if (d < v.start + 7) println("W1 ${Fa.date(d)} budget $budget used $used: " + bs.filter { !it.optional }.joinToString { "${it.kind}${it.minutes}" })
            if (bs.any { b -> b.portions.any { it.itemId.startsWith("dp:") } }) withPractice++
            if (used > budget + 5) { over += "${Fa.date(d)} $used′ > $budget′"; bs.filter { !it.optional }.forEach { println("   ${Fa.date(d)} ${Fa.clock(it.start)}-${Fa.clock(it.end)} ${it.kind} ${it.title} ${it.portions.map { p -> p.itemId }}") } }
        }
        println("days $days, with timed practice $withPractice, over budget ${over.size}: ${over.take(6)}")
        assertTrue("over budget: $over", over.isEmpty())
        assertTrue("practice still on most study days: $withPractice / $days", withPractice * 2 >= days)
    }
}
