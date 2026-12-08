package ir.konkur.engine

import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.roundToInt

/* =====================================================================================================================
 * v7 «سخت‌گیری»: a firm-warning ladder from what the student actually did (postpones, «نخوندم», «ناقص»), per day
 * and over rolling 3 / 7 days. Firm, direct, short, never insulting or hopeless, always ending with one action now.
 *  L1 short firm notification with «شروع ۱۰ دقیقه»
 *  L2 full-screen card on app open: the concrete cost on coverage % and a one-tap rescue plan
 *  L3 strict focus for the next block automatically, postpone limited to 1 per block
 * ===================================================================================================================== */
@Serializable
enum class Strictness(val fa: String) { GENTLE("ملایم"), FIRM("قاطع"), VERY_FIRM("خیلی قاطع") }

/** one day of behaviour; [postpones] = postpone count per block id */
@Serializable
data class DayDiscipline(val day: Long, val plannedMin: Int, val doneMin: Int, val notRead: Int, val partial: Int,
                         val postpones: Map<String, Int> = emptyMap()) {
    val ratio: Double get() = if (plannedMin <= 0) 1.0 else doneMin.toDouble() / plannedMin
    /** «روز قرمز»: less than half of a real plan done */
    val red: Boolean get() = plannedMin >= 20 && ratio < 0.5
}

data class Thresholds(val postponeSameBlock: Int, val notReadDay: Int, val redDaysRow: Int, val coverageFall: Double, val maxLevel: Int, val red7ForL2: Int)

enum class Trigger(val fa: String) {
    POSTPONE_BLOCK("چند بار عقب انداختن یک جلسه"), NOT_READ_DAY("چند «نخوندم» در یک روز"), RED_DAYS("روزهای قرمز پشت سر هم"),
    COVERAGE_FALL("کند شدن پیشرفت"), PARTIAL_PILE("جلسه‌های ناقص زیاد"), WEEK_LOW("هفته‌ی کم‌کار")
}

data class RescueStep(val minutes: Int, val text: String)
data class Ladder(val level: Int, val triggers: List<Trigger>, val coverageCostPct: Double, val rescue: List<RescueStep>,
                  val strictNextBlock: Boolean, val postponeLimit: Int?, val action: String)

object WarningLadder {
    fun thresholds(s: Strictness): Thresholds = when (s) {
        Strictness.GENTLE -> Thresholds(postponeSameBlock = 3, notReadDay = 4, redDaysRow = 3, coverageFall = 0.5, maxLevel = 2, red7ForL2 = 4)
        Strictness.FIRM -> Thresholds(postponeSameBlock = 2, notReadDay = 3, redDaysRow = 2, coverageFall = 0.6, maxLevel = 3, red7ForL2 = 3)
        Strictness.VERY_FIRM -> Thresholds(postponeSameBlock = 2, notReadDay = 2, redDaysRow = 2, coverageFall = 0.7, maxLevel = 3, red7ForL2 = 2)
    }

    /**
     * [history] days up to and including [today]. [coverageGain7] = coverage points gained in the last 7 days,
     * [coverageNeeded7] = points the plan needed in those days. [minutesPerPct] = study minutes worth 1 % of the syllabus.
     */
    fun evaluate(history: List<DayDiscipline>, today: Long, s: Strictness, coverageGain7: Double = 0.0, coverageNeeded7: Double = 0.0,
                 minutesPerPct: Double = 600.0, nextBlockMinutes: Int = 25): Ladder {
        val th = thresholds(s)
        val byDay = history.associateBy { it.day }
        val t = byDay[today]
        val last3 = (today - 2..today).mapNotNull { byDay[it] }
        val last7 = (today - 6..today).mapNotNull { byDay[it] }
        val trig = mutableListOf<Trigger>()
        if (t != null && t.postpones.values.any { it >= th.postponeSameBlock }) trig += Trigger.POSTPONE_BLOCK
        if (t != null && t.notRead >= th.notReadDay) trig += Trigger.NOT_READ_DAY
        // red days in a row ending today or yesterday (today may still be in progress)
        fun redRun(end: Long): Int { var n = 0; var d = end; while (byDay[d]?.red == true) { n++; d-- }; return n }
        val run = max(redRun(today), redRun(today - 1))
        if (run >= th.redDaysRow) trig += Trigger.RED_DAYS
        if (coverageNeeded7 > 0 && coverageGain7 < coverageNeeded7 * th.coverageFall) trig += Trigger.COVERAGE_FALL
        if (last3.sumOf { it.partial } >= th.notReadDay + 2) trig += Trigger.PARTIAL_PILE
        val red7 = last7.count { it.red }
        if (red7 >= th.red7ForL2) trig += Trigger.WEEK_LOW
        var level = when {
            trig.isEmpty() -> 0
            trig.size >= 2 || Trigger.RED_DAYS in trig || Trigger.WEEK_LOW in trig -> 2
            else -> 1
        }
        // L3: the ladder stayed at L2 for the rolling 3 days (≥ 2 red days in the last 3 and a fresh trigger today)
        val red3 = last3.count { it.red }
        if (level >= 2 && red3 >= 2 && (t?.postpones?.values?.sum() ?: 0) + (t?.notRead ?: 0) >= 1) level = 3
        if (s == Strictness.VERY_FIRM && level == 2 && red3 >= 2) level = 3
        level = level.coerceAtMost(th.maxLevel)
        val missed7 = last7.sumOf { max(0, it.plannedMin - it.doneMin) }
        val cost = if (minutesPerPct <= 0) 0.0 else (missed7 / minutesPerPct * 10).roundToInt() / 10.0
        val rescue = rescuePlan(nextBlockMinutes, level)
        return Ladder(level, trig, cost, rescue, level >= 3, if (level >= 3) 1 else null, "شروع ۱۰ دقیقه")
    }

    /** one-tap rescue: start small now, then the next block, then a short test that seals it */
    fun rescuePlan(nextBlockMinutes: Int, level: Int): List<RescueStep> {
        val first = if (level >= 2) 10 else 10
        val second = nextBlockMinutes.coerceIn(15, 30)
        return listOf(RescueStep(first, "۱۰ دقیقه همین الان، فقط شروع"), RescueStep(5, "۵ دقیقه استراحت"),
            RescueStep(second, "جلسه‌ی بعدی با حالت تمرکز"), RescueStep(10, "۱۰ دقیقه تست کوتاه و تحلیل"))
    }

    /** banned words for firm messages (never insulting or hopeless) */
    val BANNED = listOf("تنبل", "بی‌عرضه", "نمی‌رسی", "فایده نداره", "دیگه دیره", "شکست خوردی", "ناامید", "بدبخت", "هیچ‌وقت", "احمق")
}
