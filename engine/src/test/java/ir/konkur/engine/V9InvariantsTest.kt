package ir.konkur.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.abs
import kotlin.math.max

/**
 * v9 engine3 (main 2026-12-03 20:25, the user: «the planner math must be extremely rigorous, down to the minute»):
 * invariants over own daily hours 60–720′ × three start dates on the sample سرباز معلم «از صفر» profile (V5.input).
 * Every invariant prints «INV <id> pass P fail F» plus the first failures, then asserts F == 0.
 *  I1 placed minutes ≤ the day's available minutes (budget + in-class), every day
 *  I2 pass-k reading minutes of a lesson = pages × max(0.8, pass-1 minutes/page × pass factor) (Planner catalog rule;
 *     factor = standards.passMultipliers 0.5 / 0.3 / 0.22, 0.2 beyond), within 1′
 *  I3 the displayed pass shares (PlanStats.pass1Share, passShares, the «دور اول: X٪» line) = placed / needed recomputed here
 *  I4 no lesson's pass k+1 reading starts before its pass k reading ends
 *  I5 prerequisite order (PrereqOrder.violations = 0) and نهایی exam days (nothing before 11:00, ≤ 120′; nothing on/after the Konkur)
 *  I6 monotone in hours: more set minutes never give fewer full passes that fit, fewer passes planned in full or a lower pass-1 %
 *  I7 minute-exact days: every block has start < end, minutes = Σ portion minutes, no overlap, every gap between blocks of one
 *     window is that block's breakAfter (a gap across windows = outside study time); every block traces to a lesson / lessons /
 *     the test it analyses / a named topic, or is a whole-syllabus kind, has a pass (0 = foundation before pass 1) and a
 *     non-blank reason (title + detail)
 */
object Inv {
    val hours = listOf(60, 120, 240, 360, 480, 600, 720)
    val starts: List<Long> get() = listOf(V5.input.startDay, V5.input.startDay + 45, V5.input.startDay + 90)
    val READ = setOf(TaskKind.READ_TEXTBOOK, TaskKind.READ_HELPER, TaskKind.VIDEO, TaskKind.PREREQ)
    private val cache = HashMap<Pair<Long, Int>, Pair<PlanResult, PlanInput>>()
    fun plan(s: Long, m: Int): Pair<PlanResult, PlanInput> = cache.getOrPut(s to m) {
        val inp = V5.input.copy(startDay = s, settings = V5.input.settings.copy(dailyMinutes = List(7) { m }))
        V5.planner.plan(inp) to inp
    }
    fun all() = starts.flatMap { s -> hours.map { m -> Triple(s, m, plan(s, m)) } }
    fun report(id: String, pass: Int, fails: List<String>) {
        println("INV $id pass $pass fail ${fails.size}" + if (fails.isEmpty()) "" else " e.g. ${fails.take(6)}")
        assertEquals("$id failures: ${fails.take(6)}", 0, fails.size)
    }
    /** independent share: Σ min(need, placed before the Konkur + done) / Σ need over the pass's reading items */
    fun share(r: PlanResult, inp: PlanInput, k: Int): Double {
        val items = r.catalog.filter { (if (k == 1) it.pass <= 1 else it.pass == k) && it.kind in READ && !it.id.startsWith("dp:") }
        if (items.isEmpty()) return Double.NaN
        val placed = HashMap<String, Double>()
        r.blocks.filter { it.epochDay < r.konkurDay }.forEach { b -> b.portions.forEach { p -> placed.merge(p.itemId, p.minutes.toDouble(), Double::plus) } }
        var need = 0.0; var have = 0.0
        for (it in items) { need += it.minutes; have += minOf(it.minutes, (placed[it.id] ?: 0.0) + it.minutes * (inp.progress[it.id]?.done ?: 0.0)) }
        return if (need <= 0) 1.0 else (have / need).coerceIn(0.0, 1.0)
    }
}

class V9InvariantsTest {
    @Test fun i1_placedWithinAvailable() {
        var ok = 0; val bad = mutableListOf<String>()
        for ((s, m, pr) in Inv.all()) { val (r, inp) = pr
            for ((d, l) in r.blocks.filter { !it.optional }.groupBy { it.epochDay }) {
                val info = V5.planner.dayInfo(d, inp)
                val cls = runCatching { V5.planner.inClassWindows(d, inp).sumOf { it.end - it.start } }.getOrDefault(0)
                val placed = l.sumOf { it.minutes }
                if (placed <= info.budget + cls) ok++ else bad += "s${s - V5.input.startDay} ${m}′ d${d - s}: $placed > ${info.budget}+$cls"
            }
        }
        Inv.report("I1", ok, bad)
    }

    @Test fun i2_passMinutesFollowTheFactor() {
        // Planner.buildCatalog: pass k reading = pages × max(0.8, base min/page × factor_k), factor = standards.passMultipliers
        // (0.5, 0.3, 0.22; 0.2 beyond). The base min/page (the no-video textbook pace) is read back from pass 2 when pass 2 is
        // above the 0.8′ floor; every later pass must then match the same base × its own factor
        val f = V5.d.standards.passMultipliers
        // نهایی-only subjects use the تشریحی ladder FINAL_LADDER (1, 0.6, 0.4, 0.25, 0.15) instead
        fun mult(k: Int, fin: Boolean) = if (fin) FINAL_LADDER[k - 1] else f.getOrNull(k - 2) ?: 0.2
        val finalOnly = V5.d.subjects.filter { V5.planner.isFinalOnly(it, V5.input.profile.target) }.map { it.id }.toSet()
        var ok = 0; val bad = mutableListOf<String>()
        for ((s, m, pr) in Inv.all().filter { it.second in listOf(120, 480) }) { val (r, _) = pr
            val byId = r.catalog.associateBy { it.id }
            for (it in r.catalog.filter { it.kind == TaskKind.READ_TEXTBOOK && it.id.startsWith("rd:") && it.pages > 0 }) {
                val p = it.id.split(':'); val k = p.getOrNull(3)?.toIntOrNull() ?: continue
                if (k < 3) continue
                val p2 = byId["rd:${p[1]}:${p[2]}:2"] ?: continue
                val mpp2 = p2.minutes / p2.pages
                if (mpp2 <= 0.8 + 1e-6) { ok++; continue }   // pass 2 at the floor: the base is not recoverable, pass k is ≥ the floor
                val fin = it.subjectId in finalOnly
                val base = mpp2 / mult(2, fin)
                val want = it.pages * max(0.8, base * mult(k, fin))
                if (abs(it.minutes - want) <= 0.5) ok++ else bad += "s${s - V5.input.startDay} $m′ ${it.id} ${"%.1f".format(it.minutes)} ≠ ${"%.1f".format(want)}"
            }
            // passes need = Σ items of the pass (the breakdown's passNeed is that sum over the Konkur tracks)
            val bd = r.breakdown ?: continue
            if (bd.passNeed.zipWithNext().all { (a, b) -> b <= a }) ok++ else bad += "s${s - V5.input.startDay} $m′ passNeed not decreasing ${bd.passNeed}"
        }
        Inv.report("I2", ok, bad)
    }

    @Test fun i3_displayedSharesAreRecomputed() {
        var ok = 0; val bad = mutableListOf<String>()
        for ((s, m, pr) in Inv.all()) { val (r, inp) = pr; val st = r.stats
            val p1 = Inv.share(r, inp, 1)
            if (abs(p1 - st.pass1Share) < 1e-6) ok++ else bad += "s${s - V5.input.startDay} $m′ pass1 ${st.pass1Share} vs $p1"
            for ((i, v) in st.passShares.withIndex()) { val x = Inv.share(r, inp, i + 1)
                if (abs(x - v) < 1e-6) ok++ else bad += "s${s - V5.input.startDay} $m′ pass${i + 1} $v vs $x" }
            if (r.messages.first().startsWith("دور اول: ${Fa.percent(p1)}")) ok++ else bad += "s${s - V5.input.startDay} $m′ line «${r.messages.first().take(30)}» vs ${Fa.percent(p1)}"
        }
        Inv.report("I3", ok, bad)
    }

    @Test fun i4_passOrderPerLesson() {
        var ok = 0; val bad = mutableListOf<String>()
        for ((s, m, pr) in Inv.all()) { val (r, _) = pr
            val first = HashMap<String, Pair<Long, Int>>(); val last = HashMap<String, Pair<Long, Int>>()
            val cmp = compareBy<Pair<Long, Int>>({ it.first }, { it.second })
            for (b in r.blocks) for (p in b.portions) {
                if (p.kind != TaskKind.READ_TEXTBOOK || !p.itemId.startsWith("rd:")) continue
                val q = p.itemId.split(':'); val k = q.getOrNull(3)?.toIntOrNull() ?: continue
                val key = "${q[1]}:${q[2]}:$k"; val at = b.epochDay to b.start; val en = b.epochDay to b.end
                if (first[key] == null || cmp.compare(at, first[key]!!) < 0) first[key] = at
                if (last[key] == null || cmp.compare(en, last[key]!!) > 0) last[key] = en
            }
            for ((key, st) in first) { val k = key.substringAfterLast(':').toInt(); if (k < 2) continue
                val prev = key.substringBeforeLast(':') + ":" + (k - 1)
                val e = last[prev]
                if (e == null) bad += "s${s - V5.input.startDay} $m′ $key without pass ${k - 1}"
                else if (cmp.compare(st, e) < 0) bad += "s${s - V5.input.startDay} $m′ $key starts ${st} before pass ${k - 1} ends $e" else ok++ }
        }
        Inv.report("I4", ok, bad)
    }

    @Test fun i5_prereqAndFinals() {
        var ok = 0; val bad = mutableListOf<String>()
        for ((s, m, pr) in Inv.all()) { val (r, inp) = pr
            val v = PrereqOrder.violations(V5.d, r.catalog, r.blocks, inp.progress)
            if (v.isEmpty()) ok++ else bad += "s${s - V5.input.startDay} $m′ prereq ${v.size} ${v.take(2)}"
            for ((d, l) in r.blocks.filter { !it.optional }.groupBy { it.epochDay }) {
                if (d >= r.konkurDay) { bad += "s${s - V5.input.startDay} $m′ block on/after Konkur d$d"; continue }
                if (!V5.planner.isFinalExamDay(d, inp.settings)) continue
                if (l.all { it.start >= EXAM_DAY_FIRST } && l.sumOf { it.minutes } <= EXAM_DAY_MAX) ok++
                else bad += "s${s - V5.input.startDay} $m′ exam day d${d - s}: ${l.sumOf { it.minutes }}′ first ${l.minOf { it.start }}"
            }
        }
        Inv.report("I5", ok, bad)
    }

    @Test fun i6_monotoneInHours() {
        var ok = 0; val bad = mutableListOf<String>()
        for (s in Inv.starts) {
            val st = Inv.hours.map { m -> m to Inv.plan(s, m).first.stats }
            println("INV I6 start +${s - V5.input.startDay}: " + st.joinToString { (m, x) -> "$m′ p1 ${"%.3f".format(x.pass1Share)} fit ${x.passesFit} full ${x.passesFullPlanned} shares ${x.passShares.map { "%.2f".format(it) }}" })
            for ((a, b) in st.zipWithNext()) {
                val tag = "s${s - V5.input.startDay} ${a.first}→${b.first}′"
                if (b.second.passesFit >= a.second.passesFit) ok++ else bad += "$tag passesFit ${a.second.passesFit}→${b.second.passesFit}"
                if (b.second.passesFullPlanned >= a.second.passesFullPlanned) ok++ else bad += "$tag full ${a.second.passesFullPlanned}→${b.second.passesFullPlanned}"
                if (b.second.pass1Share >= a.second.pass1Share - 1e-9) ok++ else bad += "$tag pass1 ${"%.4f".format(a.second.pass1Share)}→${"%.4f".format(b.second.pass1Share)}"
            }
        }
        Inv.report("I6", ok, bad)
    }

    @Test fun i7_minuteExactAndTraceable() {
        val whole = setOf(TaskKind.MOCK_EXAM, TaskKind.INSTITUTE_EXAM, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW, TaskKind.ERROR_NOTEBOOK,
            TaskKind.DRILL, TaskKind.MICRO, TaskKind.HOMEWORK, TaskKind.MINI_TEST, TaskKind.SKIM, TaskKind.FINAL_PREP, TaskKind.TEST_KONKUR)
        // a portion without one lesson traces to: its analysed test («an:<test id>»), a foundation topic («pre:»), the daily timed
        // practice of the lessons read («dp:»), فرهنگیان practice («fh:»/«fr:»), a review / consolidation / top-up of read lessons
        val topic = setOf("an", "pre", "dp", "fh", "fr", "rc", "rv", "cr", "ct", "ft", "sk", "fill", "px", "cq", "eve", "last", "mk", "wr", "mr")
        var ok = 0; val bad = mutableListOf<String>(); val untraced = HashMap<String, Int>()
        for ((s, m, pr) in Inv.all().filter { it.second in listOf(60, 240, 480, 720) }) { val (r, inp) = pr
            val tag = "s${s - V5.input.startDay} $m′"
            for ((d, l0) in r.blocks.filter { !it.optional }.groupBy { it.epochDay }) {
                val l = l0.sortedBy { it.start }
                val wins = runCatching { V5.planner.dayInfo(d, inp).windows }.getOrDefault(emptyList()) + runCatching { V5.planner.inClassWindows(d, inp) }.getOrDefault(emptyList())
                fun win(t: Int) = wins.indexOfFirst { t >= it.start && t <= it.end }
                var dayOk = true
                for (b in l) {
                    if (b.end <= b.start || b.minutes != b.portions.sumOf { it.minutes }) { dayOk = false; bad += "$tag d${d - s} ${b.start}-${b.end} minutes ${b.portions.sumOf { it.minutes }}" }
                    val traced = b.portions.isNotEmpty() && b.portions.all { p -> p.pass >= 0 && p.title.isNotBlank() && p.detail.isNotBlank() &&
                        ((p.bookId != null && p.lessonN != null) || p.lessons.isNotEmpty() || p.analysisOf != null || p.kind in whole ||
                            p.itemId.substringBefore(':') in topic) }
                    if (!traced) { dayOk = false; val p = b.portions.firstOrNull { p -> !(p.pass >= 0 && p.title.isNotBlank() && p.detail.isNotBlank() &&
                        ((p.bookId != null && p.lessonN != null) || p.lessons.isNotEmpty() || p.analysisOf != null || p.kind in whole || p.itemId.substringBefore(':') in topic)) }
                        untraced.merge("${p?.kind}:${p?.itemId?.take(22)}:pass${p?.pass}:${if (p?.detail.isNullOrBlank()) "noDetail" else ""}", 1, Int::plus) }
                }
                for ((a, b) in l.zipWithNext()) {
                    val gap = b.start - a.end
                    when {
                        gap < 0 -> { dayOk = false; bad += "$tag d${d - s} overlap ${a.start}-${a.end} / ${b.start}" }
                        gap == a.breakAfter -> {}
                        win(a.end) != win(b.start) || win(a.end) < 0 -> {}   // the gap leaves the study window (meal, class, sleep)
                        else -> { dayOk = false; bad += "$tag d${d - s} gap $gap′ after ${a.start}-${a.end} breakAfter ${a.breakAfter}" }
                    }
                }
                if (dayOk) ok++
            }
        }
        if (untraced.isNotEmpty()) bad += "untraced blocks by kind:item ${untraced.entries.sortedByDescending { it.value }.take(8)}"
        Inv.report("I7", ok, bad)
    }
}
