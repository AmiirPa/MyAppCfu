package ir.konkur.engine

/**
 * v4 break rules (research v5 blocks_and_breaks + standards.json): the break after a block scales with how heavy the
 * block was. Heavy analytic subjects (ریاضی، قواعد عربی، منطق و فلسفه، عروض) get the longer short break and a long break
 * every 2 blocks; memory/concept subjects every 3; videos get off-screen time (20-20-20 inside, 15 minutes after) and
 * a long break every 2; light reviews/vocab the shortest. Breaks are never under [StrategyV5.minBreak] (10) minutes
 * between blocks, as the user asked. Meals, nap and sleep are routine items, not breaks, and are never moved.
 */
object Breaks {
    val HEAVY_SUBJECTS = setOf("math", "arabic", "philosophy_logic", "hoosh_moallemi")
    val LIGHT_SUBJECTS = setOf("dini", "salamat", "talim_tarbiat")

    fun activityOf(b: PlannedBlock, ps: List<Portion> = b.portions): String = when {
        ps.any { it.kind == TaskKind.VIDEO } -> "video"
        b.kind == TaskKind.MOCK_EXAM || b.kind == TaskKind.MINI_TEST || (ps.isNotEmpty() && ps.all { it.kind.isTest }) -> "timed_test"
        b.kind.isShortKind || b.kind.isReview -> "light_review_vocab"
        b.subjectId in HEAVY_SUBJECTS || (b.subjectId == "literature" && ps.any { it.itemId.startsWith("pre:") || it.kind == TaskKind.DRILL }) -> "heavy_analytic"
        else -> "memory_conceptual"
    }

    /** short break after a block of [activity] (≥ 10) */
    fun shortBreak(activity: String, v5: StrategyV5, base: Int): Int {
        val row = v5.breakFor(activity)
        val b = when (activity) {
            "heavy_analytic" -> maxOf(base, row.shortBreak)
            "video" -> maxOf(15, row.shortBreak)
            "light_review_vocab" -> v5.minBreak
            "timed_test" -> maxOf(base, 10)
            else -> base
        }
        return b.coerceAtLeast(v5.minBreak).coerceAtMost(30)
    }

    /** blocks before a long break */
    fun longEvery(activity: String, v5: StrategyV5, base: Int): Int = when (activity) {
        "heavy_analytic", "video" -> 2
        "memory_conceptual" -> maxOf(base, v5.breakFor("memory_conceptual").longAfterBlocks).coerceAtMost(3)
        else -> base
    }

    fun longBreak(activity: String, v5: StrategyV5, base: Int): Int = when (activity) {
        "heavy_analytic" -> maxOf(base, v5.breakFor("heavy_analytic").longBreak)
        "video" -> maxOf(base, v5.videoOffScreenAfter120 + 5)
        else -> base
    }.coerceIn(20, 30)

    /** one short line for the break (no parentheses) */
    fun tip(activity: String?, minutes: Int, long: Boolean): String? {
        if (minutes <= 0) return null
        val m = Fa.digits(minutes)
        return when {
            activity == "video" -> "$m دقیقه بی‌صفحه: ۲۰ ثانیه به دوردست نگاه کن، پلک بزن، گردن و شانه را بکش"
            long -> "$m دقیقه استراحت بلند: راه برو، آب بخور، میان‌وعدهٔ سبک؛ گوشی نه"
            activity == "heavy_analytic" -> "$m دقیقه: بلند شو، کشش کمر و مچ، آب؛ فضای مجازی نه"
            activity == "timed_test" -> "$m دقیقه: نفس عمیق و آب، بعد تحلیل"
            activity == "light_review_vocab" -> "$m دقیقه: چند قدم راه برو و آب بخور"
            else -> "$m دقیقه: بلند شو، آب بخور، به دوردست نگاه کن"
        }
    }
}
