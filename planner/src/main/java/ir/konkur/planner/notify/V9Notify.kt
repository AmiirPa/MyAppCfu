package ir.konkur.planner.notify

import ir.konkur.engine.Fa
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * v9 (audit medium «notifId collides with fixed ids»): every notification id of the app, one place, dedicated ranges.
 * 4300 = the one study chain; 7100–7199 day summaries; 7200–7299 quotes; 7500–7599 reports; 7700–7799 wake / bed;
 * 7800–7899 day-end «گزارش ندادی»; 7900–7999 misc / test. No id is computed from a block id any more.
 */
/** PendingIntent request codes (not notification ids): one per block and alarm type, outside every [NotifIds] range use */
object ReqCode {
    fun of(id: Long, mod: Long, mul: Int, add: Int): Int = (Math.floorMod(id, mod).toInt()) * mul + add
}

object NotifIds {
    const val CHAIN = 4300
    const val MORNING = 7100
    const val NIGHT = 7101
    const val QUOTE = 7200
    const val REPORT_DAY = 7500
    const val REPORT_WEEK = 7501
    const val BACKLOG = 7502
    const val WAKE = 7700
    const val BED = 7701
    const val DAY_END = 7800
    const val FOCUS_SUMMARY = 7901
    const val REPLAN_READY = 7902
    const val TEST = 7999
    val ALL = listOf(CHAIN, MORNING, NIGHT, QUOTE, REPORT_DAY, REPORT_WEEK, BACKLOG, WAKE, BED, DAY_END, FOCUS_SUMMARY, REPLAN_READY, TEST)
    /** the range each fixed id belongs to (the test checks that no two kinds share a range) */
    fun range(id: Int): IntRange = when (id) {
        CHAIN -> 4300..4399; in 7100..7199 -> 7100..7199; in 7200..7299 -> 7200..7299; in 7500..7599 -> 7500..7599
        in 7700..7799 -> 7700..7799; in 7800..7899 -> 7800..7899; else -> 7900..7999
    }
}

/**
 * v9 (audit 4): a receiver's work runs with a CoroutineExceptionHandler and the alarm chain is re-armed in `finally`,
 * so one exception (a missing block, a DB error) can never break every later alarm.
 */
object ReceiverSafety {
    val handler = CoroutineExceptionHandler { _, e -> android.util.Log.w("Konkur", "receiver: ${e.javaClass.simpleName}") }
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default + handler)

    /** runs [body]; [after] (the reschedule) ALWAYS runs, even when [body] throws; [done] (goAsync finish) last */
    suspend fun guarded(body: suspend () -> Unit, after: suspend () -> Unit, done: () -> Unit) {
        try { runCatching { body() }.onFailure { android.util.Log.w("Konkur", "receiver body: ${it.javaClass.simpleName}") } }
        finally {
            try { runCatching { after() } } finally { done() }
        }
    }

    fun launch(body: suspend () -> Unit, after: suspend () -> Unit, done: () -> Unit) { scope.launch { guarded(body, after, done) } }
}

/** v9 (audit «Ack.isAcked ignores kind»): an acknowledged START no longer silences the END reminder of the same block */
object AckKeys {
    const val ALL = -1
    fun key(blockId: Long, kind: Int) = if (kind == ALL) "b$blockId" else "b$blockId:$kind"
    /** acked for [kind] when that kind (or every kind) was acked within 3 hours */
    fun isAcked(get: (String) -> Long, blockId: Long, kind: Int, now: Long): Boolean {
        val limit = now - 3 * 3600_000L
        // 0 = never acked (a fresh store), whatever the clock says
        val a = get(key(blockId, kind)); val b = get(key(blockId, ALL))
        return (a > 0 && a > limit) || (b > 0 && b > limit)
    }
}

/**
 * v9: when may a block alert fire? A START / snooze / repeat for a block that is already logged (or deleted) never
 * fires (audit «snooze notification not cancelled after logging»); an END reminder only while it is still unreported.
 */
object AlertGuard {
    fun shouldAlert(status: String?, logged: Boolean): Boolean = status == ir.konkur.planner.data.BlockStatus.PENDING && !logged

    /**
     * v9 checklist 12: the «خوندی؟» reminder at the end of every lesson block is reminded ONCE more after
     * [REREMIND_MINUTES] when not insistent; insistent mode keeps its own count. Returns the next repeat count or null.
     */
    const val REREMIND_MINUTES = 10
    fun nextRepeat(insistent: Boolean, count: Int, insistMax: Int): Int? =
        if (insistent) (count + 1).takeIf { count + 1 <= insistMax } else if (count == 0) 1 else null
}

/**
 * v9 checklist 11/12: «گزارش ندادی». A block nobody reported is NOT read: after the day cutoff (the end of its day) it
 * becomes MISSED with logMode [MODE] (the plan re-schedules it like «نخواندم»), but it is shown as «گزارش ندادی», not
 * as «نخواندم». The day-end summary lists every unreported block of today with one-tap buttons.
 */
object Unreported {
    const val MODE = "unreported"
    const val LABEL = "گزارش ندادی"

    data class Row(val id: Long, val day: Long, val start: Int, val end: Int, val status: String, val started: Boolean, val logged: Boolean, val optional: Boolean, val title: String)

    /** an unlogged, unstarted block whose day is over (cutoff = midnight after its day) */
    fun pastCutoff(r: Row, today: Long): Boolean = r.status == ir.konkur.planner.data.BlockStatus.PENDING && !r.started && !r.logged && r.day < today

    /** today's blocks that ended and were never reported (the day-end list) */
    fun today(rows: List<Row>, today: Long, nowMinute: Int): List<Row> =
        rows.filter { it.day == today && it.end <= nowMinute && it.status == ir.konkur.planner.data.BlockStatus.PENDING && !it.logged && !it.optional }.sortedBy { it.start }

    /** title + one line per block (no parentheses, absolute clock times, Persian digits) */
    fun summary(rows: List<Row>): Pair<String, List<String>>? {
        if (rows.isEmpty()) return null
        val title = "${Fa.digits(rows.size)} جلسه‌ی امروز را گزارش ندادی"
        // v10: each unreported session in the plain form «۱۶:۰۰ فیلم پیش‌نیاز ریاضی هفتم از دقیقه‌ی ۰ تا ۱۵» (no inner « · » that sep() garbles)
        val lines = rows.map { "${Fa.clockIso(it.start)} ${NotifWork.phraseOfTitle(NotifPlain.clean(it.title))}" }
        return title to lines
    }

    fun label(status: String?, logMode: String?): String? = if (status == ir.konkur.planner.data.BlockStatus.MISSED && logMode == MODE) LABEL else null
}

/** v9: notification text rules — no parentheses (book titles «(۲)» / «(ویژهٔ …)»), no stray quote marks, one space */
object NotifPlain {
    private val PAREN = Regex("\\s*[()（）]\\s*")
    fun clean(s: String): String = s
        .replace(Regex("([0-9\u06F0-\u06F9])\\s*[\u2032\u2019']")) { m -> m.groupValues[1] + " دقیقه" }
        .replace(Regex("\\(([^()]*)\\)")) { m -> " " + m.groupValues[1].trim() + " " }
        .replace(PAREN, " ")
        .replace(Regex("[\u0027\u2019\u2018\u02BC\u055A]"), "")
        .replace(Regex("\\s+"), " ").trim()
}
