package ir.konkur.planner.v14

import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * v14 flash cards: FSRS-6 scheduler, a line-by-line port of the reference implementation py-fsrs 6.3.4
 * (open-spaced-repetition/py-fsrs, `fsrs/scheduler.py`, Scheduler.review_card). NOT a port of FSRS-Kotlin (11 known defects).
 *
 * Kept exactly as the reference:
 *  - 21 default parameters, decay = -w[20], factor = 0.9^(1/decay) - 1
 *  - new cards are LEARNING with step 0 and no stability/difficulty; learning steps 1 min, 10 min; relearning step 10 min
 *  - same-day (< 1 whole day since the last review) reviews use the short-term stability formula
 *  - whole days since the last review are FLOORED (Python timedelta.days); intervals are rounded HALF-TO-EVEN (Python round)
 *  - interval ≥ 1 day and ≤ maximumInterval; fuzz only on REVIEW cards with interval ≥ 2.5 days and only when enabled
 * FsrsTest compares every step of six rating sequences with values produced by py-fsrs itself (fuzz off).
 * Pure Kotlin (no Android), times in epoch milliseconds (UTC).
 */
object Fsrs {
    const val LEARNING = 1; const val REVIEW = 2; const val RELEARNING = 3
    const val AGAIN = 1; const val HARD = 2; const val GOOD = 3; const val EASY = 4

    val DEFAULT_W = doubleArrayOf(0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194, 0.001, 1.8722, 0.1666, 0.796, 1.4835,
        0.0614, 0.2629, 1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658, 0.1542)
    const val STABILITY_MIN = 0.001
    const val MIN_D = 1.0; const val MAX_D = 10.0
    const val MIN = 60_000L; const val DAY = 86_400_000L

    /** the scheduling state of one card (what the flash_cards table stores) */
    data class Card(
        val state: Int = LEARNING,
        val step: Int? = 0,
        val stability: Double? = null,
        val difficulty: Double? = null,
        val due: Long,
        val lastReview: Long? = null
    )

    class Scheduler(
        val w: DoubleArray = DEFAULT_W,
        val desiredRetention: Double = 0.9,
        val learningSteps: LongArray = longArrayOf(1 * MIN, 10 * MIN),
        val relearningSteps: LongArray = longArrayOf(10 * MIN),
        val maximumInterval: Int = 36500,
        /** null = no fuzz; else a source of uniform [0,1) numbers (tests pass a fixed one) */
        val fuzz: (() -> Double)? = null
    ) {
        init { require(w.size == 21) { "FSRS-6 needs 21 parameters" } }
        private val decay = -w[20]
        private val factor = 0.9.pow(1 / decay) - 1

        private fun clampD(d: Double) = min(max(d, MIN_D), MAX_D)
        private fun clampS(s: Double) = max(s, STABILITY_MIN)

        fun initialStability(r: Int) = clampS(w[r - 1])
        fun initialDifficulty(r: Int, clamp: Boolean): Double { val d = w[4] - exp(w[5] * (r - 1)) + 1; return if (clamp) clampD(d) else d }

        /** Python round(): half to even */
        private fun pyRound(x: Double): Long = Math.rint(x).toLong()

        fun nextInterval(stability: Double): Int {
            val iv = (stability / factor) * (desiredRetention.pow(1 / decay) - 1)
            return min(max(pyRound(iv), 1L), maximumInterval.toLong()).toInt()
        }

        fun shortTermStability(s: Double, r: Int): Double {
            var inc = exp(w[17] * (r - 3 + w[18])) * s.pow(-w[19])
            if (r >= HARD) inc = max(inc, 1.0)
            return clampS(s * inc)
        }

        fun nextDifficulty(d: Double, r: Int): Double {
            val arg1 = initialDifficulty(EASY, clamp = false)
            val delta = -(w[6] * (r - 3))
            val arg2 = d + (10.0 - d) * delta / 9.0
            return clampD(w[7] * arg1 + (1 - w[7]) * arg2)
        }

        fun nextStability(d: Double, s: Double, rr: Double, r: Int): Double = clampS(
            if (r == AGAIN) min(w[11] * d.pow(-w[12]) * ((s + 1).pow(w[13]) - 1) * exp((1 - rr) * w[14]), s / exp(w[17] * w[18]))
            else s * (1 + exp(w[8]) * (11 - d) * s.pow(-w[9]) * (exp((1 - rr) * w[10]) - 1) * (if (r == HARD) w[15] else 1.0) * (if (r == EASY) w[16] else 1.0))
        )

        private fun wholeDays(from: Long, to: Long): Long = Math.floorDiv(to - from, DAY)

        fun retrievability(c: Card, now: Long): Double {
            val lr = c.lastReview ?: return 0.0; val s = c.stability ?: return 0.0
            val el = max(0L, wholeDays(lr, now))
            return (1 + factor * el / s).pow(decay)
        }

        /** one review of [c] with rating [r] (1..4) at [now] → the updated card (the reference's review_card) */
        fun review(c: Card, r: Int, now: Long): Card {
            require(r in AGAIN..EASY)
            var state = c.state; var step = c.step; var s = c.stability; var d = c.difficulty
            val since = c.lastReview?.let { wholeDays(it, now) }
            val nextIvMs: Long
            fun daysMs(st: Double) = nextInterval(st) * DAY
            when (state) {
                LEARNING, RELEARNING -> {
                    val steps = if (state == LEARNING) learningSteps else relearningSteps
                    if (s == null || d == null) {
                        // only reachable in LEARNING (a new card)
                        s = initialStability(r); d = initialDifficulty(r, clamp = true)
                    } else if (since != null && since < 1) {
                        s = shortTermStability(s, r); d = nextDifficulty(d, r)
                    } else {
                        s = nextStability(d, s, retrievability(c, now), r); d = nextDifficulty(d, r)
                    }
                    val st = step ?: 0
                    if (steps.isEmpty() || (st >= steps.size && r >= HARD)) {
                        state = REVIEW; step = null; nextIvMs = daysMs(s)
                    } else when (r) {
                        AGAIN -> { step = 0; nextIvMs = steps[0] }
                        HARD -> nextIvMs = when {
                            st == 0 && steps.size == 1 -> (steps[0] * 1.5).toLong()
                            st == 0 && steps.size >= 2 -> (steps[0] + steps[1]) / 2
                            else -> steps[st]
                        }
                        GOOD -> if (st + 1 == steps.size) { state = REVIEW; step = null; nextIvMs = daysMs(s) }
                                else { step = st + 1; nextIvMs = steps[st + 1] }
                        else -> { state = REVIEW; step = null; nextIvMs = daysMs(s) }
                    }
                }
                else -> { // REVIEW
                    val s0 = s ?: initialStability(GOOD); val d0 = d ?: initialDifficulty(GOOD, true)
                    s = if (since != null && since < 1) shortTermStability(s0, r) else nextStability(d0, s0, retrievability(c, now), r)
                    d = nextDifficulty(d0, r)
                    if (r == AGAIN) {
                        if (relearningSteps.isEmpty()) nextIvMs = daysMs(s)
                        else { state = RELEARNING; step = 0; nextIvMs = relearningSteps[0] }
                    } else nextIvMs = daysMs(s)
                }
            }
            val iv = if (fuzz != null && state == REVIEW) fuzzed(nextIvMs) else nextIvMs
            return Card(state, step, s, d, now + iv, now)
        }

        private fun fuzzed(ivMs: Long): Long {
            val days = Math.floorDiv(ivMs, DAY)
            if (days < 2.5) return ivMs
            var delta = 1.0
            for ((a, b, f) in listOf(Triple(2.5, 7.0, 0.15), Triple(7.0, 20.0, 0.1), Triple(20.0, Double.POSITIVE_INFINITY, 0.05)))
                delta += f * max(min(days.toDouble(), b) - a, 0.0)
            var lo = pyRound(days - delta); var hi = pyRound(days + delta)
            lo = max(2, lo); hi = min(hi, maximumInterval.toLong()); lo = min(lo, hi)
            val v = min(floor(fuzz!!() * (hi - lo + 1) + lo).toLong(), maximumInterval.toLong())
            return v * DAY
        }

        /** what each button would schedule (shown under the four buttons) */
        fun preview(c: Card, now: Long): List<Long> = (AGAIN..EASY).map { review(c, it, now).due - now }
    }

    fun newCard(now: Long) = Card(due = now)

    /** short Persian label of an interval («۱۰ دقیقه», «۳ روز», «۲ ماه») */
    fun ivLabel(ms: Long, digits: (Long) -> String = { it.toString() }): String = when {
        ms < 60 * MIN -> "${digits(max(1, ms / MIN))} دقیقه"
        ms < DAY -> "${digits(ms / (60 * MIN))} ساعت"
        ms < 30 * DAY -> "${digits(ms / DAY)} روز"
        ms < 365 * DAY -> "${digits(ms / (30 * DAY))} ماه"
        else -> "${digits(ms / (365 * DAY))} سال"
    }
}
