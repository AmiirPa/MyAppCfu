package ir.konkur.engine

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v9 row 51: where the pass minutes go, per subject and per kind, and how many passes fit per daily-hours setting.
 * Writes notes/v9_pass_budget.md (sample profile: سرباز معلم, every subject «از صفر», عروض از صفر).
 */
object PassBudget {
    val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    fun cat(id: String, k: TaskKind): String = when {
        k == TaskKind.VIDEO -> "video"
        k == TaskKind.READ_TEXTBOOK -> "textbook"
        k == TaskKind.READ_HELPER -> "helper (درسنامه/کمک‌درسی)"
        k == TaskKind.PREREQ -> "foundation practice"
        k == TaskKind.ANALYSIS -> "analysis"
        k.isTest -> "tests"
        k == TaskKind.TASHRIHI -> "تشریحی"
        k == TaskKind.FINAL_PREP -> "نهایی-only pages"
        else -> k.name.lowercase()
    }
    /** a pass-k item is «done» when its minutes are planned before [until] */
    fun passShare(r: PlanResult, k: Int, until: Long): Double {
        val ids = r.catalog.filter { it.pass == k && it.kind in READ && !it.id.startsWith("dp:") }.associateBy { it.id }
        val need = ids.values.sumOf { it.minutes }
        if (need < 1) return Double.NaN
        val got = r.blocks.filter { it.epochDay < until }.flatMap { it.portions }.filter { ids.containsKey(it.itemId) }.groupBy { it.itemId }
            .entries.sumOf { (id, l) -> minOf(l.sumOf { it.minutes }.toDouble(), ids.getValue(id).minutes) }
        return got / need
    }
    fun lessonTests(r: PlanResult, k: Int): Double {
        val ts = r.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.TEST_TALIFI && it.pass == k && it.itemId.startsWith("tt:") }
        val lessons = ts.map { it.itemId.split(':').let { p -> p[1] + ":" + p[2] } }.toSet().size
        return if (lessons == 0) 0.0 else ts.sumOf { it.tests ?: 0 }.toDouble() / lessons
    }
    fun reviewsPerLesson(r: PlanResult): Double {
        val rv = r.blocks.flatMap { it.portions }.filter { it.kind == TaskKind.REVIEW && it.itemId.startsWith("rv:") }
        val lessons = r.catalog.filter { it.pass <= 1 && it.kind == TaskKind.READ_TEXTBOOK }.size.coerceAtLeast(1)
        return rv.size.toDouble() / lessons
    }
    /** a sample profile's levels (memory 2026-11-28): از صفر in math, Arabic, English and عروض; weak elsewhere */
    fun sampleUser(): UserProfile = V5.prof.copy(levels = V5.d.subjects.associate { it.id to (if (it.id in setOf("math", "arabic", "english")) Level.ZERO else Level.WEAK) },
        zeroTopics = setOf("aroz"))
    fun fullPasses(r: PlanResult, until: Long): Int { var n = 0; for (k in 1..5) { val s = passShare(r, k, until); if (s.isNaN() || s < 0.98) break; n++ }; return n }
}

class V9PassBudgetTest {
    @Test fun writePassBudget() {
        val sb = StringBuilder()
        val khordad = JalaliDate.parseOrNull("1406/03/01")!!.toEpochDay()
        sb.appendLine("# v9 pass budget (engine output, V9PassBudgetTest)\n")
        sb.appendLine("Profile: sample سرباز معلم, every subject «از صفر», عروض از صفر, start 1405/09/09, Konkur 1406/05/30, same minutes all 7 days. Generated ${java.time.LocalDateTime.now()} UTC.\n")
        sb.appendLine("## Pass-1 minutes per subject and kind (catalog need → planned before the Konkur)\n")
        for (m in listOf(240, 360, 480)) {
            val (r, _) = V9Hours.plan(m)
            val p1 = r.blocks.filter { it.epochDay < r.konkurDay }.flatMap { it.portions }.filter { it.pass <= 1 && !it.itemId.startsWith("dp:") && !it.itemId.startsWith("rv:") }
            val needBy = r.catalog.filter { it.pass <= 1 && !it.id.startsWith("dp:") }.groupBy { it.subjectId }
            sb.appendLine("### $m′/day — passes planned ${r.stats.passesPlanned}, scale ${"%.2f".format(r.stats.passFactorScale)}\n")
            val cats = listOf("video", "textbook", "helper (درسنامه/کمک‌درسی)", "foundation practice", "tests", "analysis", "تشریحی")
            sb.appendLine("| subject | " + cats.joinToString(" | ") { "$it need/planned" } + " | total need | total planned |")
            sb.appendLine("|---" + "|---".repeat(cats.size + 2) + "|")
            var tn = 0.0; var tp = 0.0
            val colN = DoubleArray(cats.size); val colP = DoubleArray(cats.size)
            for (sid in needBy.keys.sorted()) {
                val need = needBy.getValue(sid).groupBy { PassBudget.cat(it.id, it.kind) }.mapValues { e -> e.value.sumOf { it.minutes } }.toMutableMap()
                val plan = p1.filter { it.subjectId == sid }.groupBy { PassBudget.cat(it.itemId, it.kind) }.mapValues { e -> e.value.sumOf { it.minutes }.toDouble() }
                // the catalog holds no analysis item: its need = the planned analysis ratio × the test need
                val ratio = (plan["analysis"] ?: 0.0) / (plan["tests"] ?: 0.0).coerceAtLeast(1.0)
                need["analysis"] = (need["tests"] ?: 0.0) * ratio
                val n = cats.sumOf { need[it] ?: 0.0 }; val p = cats.sumOf { plan[it] ?: 0.0 }
                tn += n; tp += p
                cats.forEachIndexed { i, c -> colN[i] += need[c] ?: 0.0; colP[i] += plan[c] ?: 0.0 }
                sb.appendLine("| $sid | " + cats.joinToString(" | ") { "${(need[it] ?: 0.0).toInt()}/${(plan[it] ?: 0.0).toInt()}" } + " | ${n.toInt()} | ${p.toInt()} |")
            }
            sb.appendLine("| **all** | " + cats.indices.joinToString(" | ") { "${colN[it].toInt()}/${colP[it].toInt()}" } + " | ${tn.toInt()} | ${tp.toInt()} |")
            val days = (r.konkurDay - V5.start).toInt()
            sb.appendLine("\nPass-1 need ${tn.toInt()}′ = ${(tn / days).toInt()}′/day over $days days. Shares of the pass-1 need: " +
                cats.indices.joinToString(", ") { "${cats[it]} ${"%.0f".format(colN[it] * 100 / tn.coerceAtLeast(1.0))} %" } + "\n")
        }
        sb.appendLine("## Passes that fit\n")
        sb.appendLine("«fit» = the catalog need of passes 1..k (reading, video, tests + analysis) against the planner's capacity for passes (70 % of the day budgets, test-share adjusted) up to the end of the main passes (1406/04/11) / up to the نهایی (finals start). «planned» = share of each pass's reading actually in the plan before the Konkur 1406/05/30.\n")
        for ((label, prof) in listOf("sample profile (every subject از صفر)" to V5.prof, "user's own levels (از صفر: ریاضی، عربی، انگلیسی، عروض؛ ضعیف: بقیه)" to PassBudget.sampleUser())) {
            sb.appendLine("### $label\n")
            sb.appendLine("| set ′/day | avg planned ′/day | goal | full passes fit by 1406/04/11 | by finals | ′/day needed for 1 / 2 / 3 / 4 passes | planned pass 1 % | 2 % | 3 % | 4 % | lessons fully read | tests/lesson p1 | p2 | p3+ | reviews/lesson |")
            sb.appendLine("|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|")
            for (m in listOf(120, 240, 360, 480, 600, 720)) {
                val inp = PlanInput(prof, PlanSettings(dailyMinutes = List(7) { m }), V5.start)
                val r = if (prof === V5.prof) V9Hours.plan(m).first else V5.planner.plan(inp)
                val st = r.stats
                val days = (r.konkurDay - V5.start).toInt()
                val avg = r.blocks.filter { !it.optional && it.epochDay < r.konkurDay }.sumOf { it.minutes } / days
                fun pc(k: Int) = st.passShares.getOrNull(k - 1)?.let { "%.1f".format(it * 100) } ?: "—"
                val p3 = listOf(3, 4).map { PassBudget.lessonTests(r, it) }.filter { it > 0 }.average().let { if (it.isNaN()) 0.0 else it }
                sb.appendLine("| $m | $avg | ${st.passGoal} | ${st.passesFit} | ${st.passesFitByFinals} | ${st.perDayForPasses.take(4).joinToString(" / ")} | ${pc(1)} | ${pc(2)} | ${pc(3)} | ${pc(4)} | ${st.lessonsFull}/${st.lessonsTotal} | " +
                    "${"%.1f".format(PassBudget.lessonTests(r, 1))} | ${"%.1f".format(PassBudget.lessonTests(r, 2))} | ${"%.1f".format(p3)} | ${"%.1f".format(PassBudget.reviewsPerLesson(r))} |")
            }
            // row 53: in-class study on school days (+60′ / +120′ inside the school window, light book work only)
            for (m in listOf(240, 360)) for (cls in listOf(60, 120)) {
                val pr = prof.copy(inClassMinutes = (0..6).associateWith { InClassSlot(cls, 10 * 60, 12 * 60) })
                val r = V5.planner.plan(PlanInput(pr, PlanSettings(dailyMinutes = List(7) { m }), V5.start))
                val st = r.stats
                val days = (r.konkurDay - V5.start).toInt()
                val avg = r.blocks.filter { !it.optional && it.epochDay < r.konkurDay }.sumOf { it.minutes } / days
                fun pc(k: Int) = st.passShares.getOrNull(k - 1)?.let { "%.1f".format(it * 100) } ?: "—"
                val p3 = listOf(3, 4).map { PassBudget.lessonTests(r, it) }.filter { it > 0 }.average().let { if (it.isNaN()) 0.0 else it }
                sb.appendLine("| $m + $cls′ in class | $avg | ${st.passGoal} | ${st.passesFit} | ${st.passesFitByFinals} | ${st.perDayForPasses.take(4).joinToString(" / ")} | ${pc(1)} | ${pc(2)} | ${pc(3)} | ${pc(4)} | ${st.lessonsFull}/${st.lessonsTotal} | " +
                    "${"%.1f".format(PassBudget.lessonTests(r, 1))} | ${"%.1f".format(PassBudget.lessonTests(r, 2))} | ${"%.1f".format(p3)} | ${"%.1f".format(PassBudget.reviewsPerLesson(r))} |")
            }
            // the planner's own calculation at 360′ (row 55)
            val b = V5.planner.breakdown(PlanInput(prof, PlanSettings(dailyMinutes = List(7) { 360 }), V5.start))
            sb.appendLine("\nCalculation at 360′/day (Planner.breakdown): home ${b.homeMinutes}′, in class ${b.inClassMinutes}′, capacity for passes ${b.passCapacity}′, reviews/practice reserve ${b.reviewReserve}′, Konkur pass need 1..5 ${b.passNeed}′, نهایی work ${b.nahaeiNeed}′, spaced reviews of pass 1 ${b.reviewNeed}′, passes 2..${b.goal} reserved ${b.reservedLaterPasses}′, pass-1 time share ${"%.2f".format(b.pass1TimeShare)}.\n")
            for (l in b.lines) sb.appendLine("- $l")
            sb.appendLine("\n| subject | exam | lessons | pages | min/page | reading ′ | video ′ | foundation ′ | tests | tests ′ | analysis ′ | تشریحی ′ | total ′ |")
            sb.appendLine("|---|---|---|---|---|---|---|---|---|---|---|---|---|")
            for (x in b.pass1) sb.appendLine("| ${x.subjectId} | ${x.exam} | ${x.lessons} | ${x.pages} | ${"%.1f".format(x.minPerPage)} | ${x.readingMinutes} | ${x.videoMinutes} | ${x.foundationMinutes} | ${x.tests} | ${x.testMinutes} | ${x.analysisMinutes} | ${x.tashrihiMinutes} | ${x.total} |")
            sb.appendLine()
        }
        val out = java.io.File((System.getProperty("konkur.notes") ?: "/workspace/konkur/notes") + "/" + (System.getProperty("budget.out") ?: "v9_pass_budget.md"))
        out.parentFile?.mkdirs(); out.writeText(sb.toString())
        println(sb)
        assertTrue(out.length() > 100)
    }
}
