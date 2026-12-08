package ir.konkur.planner.data

import android.content.Context
import ir.konkur.engine.Fa

/*
 * v9 rows 42–45, app side. Thin seams over the engine APIs the v9-engine worker adds (ReportCheck.evaluate,
 * remainingToday, replanFrom(now), timeWarnings(now)). Until they land, these objects are the app's own pure
 * implementations; the app calls ONLY these, so wiring the engine later is a one-line change per seam.
 * Every text here: Persian, Persian digits (Fa.digits), no parentheses, no teacher / course names, no invented numbers
 * (only planned minutes, clock times and elapsed time that the app really knows).
 */

/**
 * row 43: «خواندم» anti-cheat — wired to the engine's [ir.konkur.engine.ReportCheck] (single rule: credible elapsed
 * ≥ 70 % of planned = full, < 25 % = suspicious, between = proportional). The app only adds: a claim is never credited
 * above what it claimed, and «نخواندم» is never suspicious.
 */
object ReportGate {
    const val FULL_SHARE = ir.konkur.engine.ReportCheck.FULL_SHARE
    const val LABEL = ir.konkur.engine.ReportCheck.LABEL

    data class Verdict(val suspicious: Boolean, val credit: Double, val elapsedMin: Int, val plannedMin: Int, val credible: Double)

    /** [claimed] = share the user reported (1.0 «خواندم», 0.5 «ناقص» …); suspicious → credit 0 (NOT counted) */
    fun evaluate(plannedMin: Int, elapsedMin: Int, claimed: Double): Verdict {
        val e = elapsedMin.coerceAtLeast(0)
        val v = ir.konkur.engine.ReportCheck.evaluate(plannedMin, 0L, e * 60_000L)
        if (claimed <= 0.0) return Verdict(false, 0.0, e, plannedMin, v.credit)
        val sus = v is ir.konkur.engine.ReportCheck.Verdict.Suspicious
        return Verdict(sus, if (sus) 0.0 else minOf(claimed, v.credit), e, plannedMin, v.credit)
    }

    /** the «ثبت مشکوک» answer: real minutes → share (engine ReportCheck.answer; never more than elapsed) */
    fun shareForMinutes(realMin: Int, plannedMin: Int, elapsedMin: Int): Double =
        ir.konkur.engine.ReportCheck.answer(plannedMin, elapsedMin, realMin).credit
}

/** row 43: when did the block really start? focus timer / «شروع» → start notification post time → planned start */
object BlockClock {
    data class Start(val ms: Long, val source: String)

    /** the EARLIEST known start (the most generous elapsed time — no false «مشکوک» for an early starter) */
    fun start(actualStartMs: Long?, notifPostMs: Long?, plannedStartMs: Long): Start {
        val c = listOfNotNull(actualStartMs?.let { Start(it, "focus") }, notifPostMs?.let { Start(it, "notif") }, Start(plannedStartMs, "plan"))
        return c.minByOrNull { it.ms }!!
    }

    fun elapsedMin(start: Long, nowMs: Long): Int = ((nowMs - start) / 60_000L).toInt()

    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("v9_clock"), Context.MODE_PRIVATE)
    /** the start notification of block [id] was posted now (first post wins) */
    fun notePosted(ctx: Context, id: Long, ms: Long = System.currentTimeMillis()) {
        val s = sp(ctx); if (!s.contains("post:$id")) s.edit().putLong("post:$id", ms).apply()
    }
    fun posted(ctx: Context, id: Long): Long? = sp(ctx).getLong("post:$id", -1L).takeIf { it > 0 }
}

/** row 43: suspicious marks waiting for the real minutes (SharedPreferences, survives restarts; no DB migration) */
object SuspectStore {
    data class Mark(val blockId: Long, val day: Long, val plannedMin: Int, val elapsedMin: Int, val atMs: Long, val source: String, val claimed: Double, val resolved: Boolean = false) {
        fun encode() = listOf(blockId, day, plannedMin, elapsedMin, atMs, source, claimed, resolved).joinToString("|")
        companion object {
            fun decode(s: String): Mark? = runCatching {
                val p = s.split('|')
                Mark(p[0].toLong(), p[1].toLong(), p[2].toInt(), p[3].toInt(), p[4].toLong(), p[5], p[6].toDouble(), p[7].toBoolean())
            }.getOrNull()
        }
    }

    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("v9_suspect"), Context.MODE_PRIVATE)
    fun put(ctx: Context, m: Mark) { sp(ctx).edit().putString("m:${m.blockId}", m.encode()).apply(); version++ }
    fun get(ctx: Context, blockId: Long): Mark? = sp(ctx).getString("m:$blockId", null)?.let { Mark.decode(it) }
    fun open(ctx: Context, blockId: Long): Mark? = get(ctx, blockId)?.takeIf { !it.resolved }
    fun all(ctx: Context): List<Mark> = sp(ctx).all.values.mapNotNull { (it as? String)?.let(Mark::decode) }
    fun ofDay(ctx: Context, day: Long): List<Mark> = all(ctx).filter { it.day == day }
    fun resolve(ctx: Context, blockId: Long) { get(ctx, blockId)?.let { put(ctx, it.copy(resolved = true)) } }
    fun clear(ctx: Context, blockId: Long) { sp(ctx).edit().remove("m:$blockId").apply(); version++ }
    /** keeps 30 days */
    fun prune(ctx: Context, today: Long) { val e = sp(ctx).edit(); all(ctx).filter { it.day < today - 30 }.forEach { e.remove("m:${it.blockId}") }; e.apply() }
    @Volatile var version = 0

    /** day-end summary line for the pattern of suspicious marks (engine ReportCheck.dayPattern); null = none today */
    fun summaryLine(marks: List<Mark>): String? {
        if (marks.isEmpty()) return null
        val open = marks.filter { !it.resolved }
        val line = ir.konkur.engine.ReportCheck.dayPattern(marks.map { ir.konkur.engine.ReportCheck.Verdict.Suspicious(it.plannedMin, it.elapsedMin.coerceAtLeast(0)) }).line ?: return null
        return if (open.isEmpty()) "${ReportGate.LABEL} امروز: ${Fa.digits(marks.size)} جلسه، همه با دقیقه‌ی واقعی ثبت شد" else line
    }

    /** the sheet's sentence: what the app saw */
    fun why(m: Mark): String = "از شروع این جلسه فقط ${Fa.duration(m.elapsedMin.coerceAtLeast(0))} گذشته، برنامه‌اش ${Fa.duration(m.plannedMin)} است"
}

/** rows 42 + 44: time left until bedtime vs the planned time still left today */
object DayTime {
    data class Item(val start: Int, val end: Int, val pending: Boolean, val started: Boolean, val title: String)

    /** minutes from [nowMin] until [bedMin] (bed after midnight: [bedMin] < 4:00 counts as the next day) */
    fun untilBed(nowMin: Int, bedMin: Int): Int = ir.konkur.engine.DayTime.remainingToday(nowMin, bedMin).untilBed.coerceAtLeast(0)

    /** planned study minutes still ahead today: the rest of the running block + every later pending block */
    fun plannedLeft(items: List<Item>, nowMin: Int): Int = items.filter { it.pending && it.end > nowMin }.sumOf { it.end - maxOf(it.start, nowMin) }

    /** row 44: «امروز X ساعت و Y دقیقه تا وقت خواب» */
    fun bedLine(nowMin: Int, bedMin: Int): String {
        val m = untilBed(nowMin, bedMin)
        return if (m <= 0) "وقت خوابه؛ بقیه‌اش برای فردا" else "امروز ${Fa.duration(m)} تا وقت خواب"
    }

    /** row 42 day level: planned left vs time left; null when nothing is planned any more */
    fun dayLine(items: List<Item>, nowMin: Int, bedMin: Int): String? {
        val left = plannedLeft(items, nowMin)
        if (left <= 0) return null
        val free = untilBed(nowMin, bedMin)
        return if (left > free) "برنامه‌ی باقی‌مانده ${Fa.duration(left)}، ولی تا خواب فقط ${Fa.duration(free)} وقت داری"
        else "برنامه‌ی باقی‌مانده ${Fa.duration(left)} از ${Fa.duration(free)} وقت تا خواب"
    }

    data class Warning(val kind: String, val text: String, val title: String? = null)

    /**
     * row 42: «وقت این جلسه داره تموم میشه» (≤ [soonMin] left, not logged), «وقت این جلسه گذشته» (ended, not logged), and the
     * day-level «برنامه بیشتر از وقت تا خوابه». Pure (unit-tested); the receiver / Home show them.
     */
    fun warnings(items: List<Item>, nowMin: Int, bedMin: Int, soonMin: Int = 5): List<Warning> {
        val out = mutableListOf<Warning>()
        items.filter { it.pending && nowMin >= it.start && it.end - nowMin in 1..soonMin }.forEach {
            out += Warning("ending", "${Fa.digits(it.end - nowMin)} دقیقه تا پایان وقت این جلسه", it.title)
        }
        items.filter { it.pending && nowMin >= it.end && nowMin - it.end <= 180 }.forEach {
            out += Warning("passed", "وقت این جلسه ${Fa.duration(nowMin - it.end)} پیش تموم شد؛ خوندی؟", it.title)
        }
        val left = plannedLeft(items, nowMin); val free = untilBed(nowMin, bedMin)
        if (left > free && left > 0) out += Warning("day", "برنامه‌ی باقی‌مانده ${Fa.duration(left)}، تا خواب ${Fa.duration(free)}؛ بزن «از الان شروع کردم» تا بقیه‌ی روز جا بشه")
        return out
    }
}
