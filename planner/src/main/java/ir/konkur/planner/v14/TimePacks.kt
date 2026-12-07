package ir.konkur.planner.v14

/**
 * v14 «چند دقیقه وقت دارم»: 5 / 10 / 15 / 20 minutes → ONE short task picked from what the app holds right now.
 * Order of value (feature_research.md): due wrong answers (re-solving mistakes pays most) → due flash cards → open doubts
 * to look at → a mini test (when a test time is around) → a quick review of the last lesson read. Pure Kotlin.
 *
 * Rough speeds used to size a pack: a flash card ≈ 12 s, a wrong question ≈ 2 min, a mini-test question ≈ 1.5 min.
 */
object TimePacks {
    val MINUTES = listOf(5, 10, 15, 20)
    enum class Kind { WRONGS, FLASH, MINI_TEST, QUICK_REVIEW, DOUBTS }
    data class Input(
        val dueCards: Int, val dueWrongs: Int, val openDoubts: Int,
        /** the subject with the weakest recent percent (from report cards), if any */
        val weakSubject: String? = null,
        /** title of the last lesson read (for the quick review) */
        val lastLesson: String? = null,
        val lastLessonSubject: String? = null
    )
    data class Pack(val kind: Kind, val minutes: Int, val count: Int, val title: String, val detail: String, val subject: String? = null)

    fun cardsFor(min: Int) = (min * 60 / 12).coerceAtLeast(1)
    fun wrongsFor(min: Int) = (min / 2).coerceAtLeast(2)
    fun testsFor(min: Int) = (min * 2 / 3).coerceAtLeast(3)

    fun pick(min: Int, i: Input, digits: (Int) -> String = { it.toString() }): Pack {
        require(min > 0)
        val alt = alternatives(min, i, digits)
        return alt.first()
    }

    /** every pack that fits, best first (the screen shows the best and lets the student take another) */
    fun alternatives(min: Int, i: Input, digits: (Int) -> String = { it.toString() }): List<Pack> {
        val out = ArrayList<Pack>()
        // 5 minutes: cards first (a wrong question needs ~2 min each; cards fit better), wrongs if no cards
        val wrongFirst = min >= 10
        val wrongs = if (i.dueWrongs > 0) { val n = minOf(i.dueWrongs, wrongsFor(min))
            Pack(Kind.WRONGS, min, n, "${digits(n)} سؤال از دفتر غلط‌ها", "دوباره حل کن و بگو بلد بودی یا نه") } else null
        val cards = if (i.dueCards > 0) { val n = minOf(i.dueCards, cardsFor(min))
            Pack(Kind.FLASH, min, n, "${digits(n)} کارت برای مرور", "مرور با دوباره، سخت، خوب، آسان") } else null
        if (wrongFirst) { wrongs?.let(out::add); cards?.let(out::add) } else { cards?.let(out::add); wrongs?.let(out::add) }
        if (min >= 10) {
            val n = testsFor(min)
            out += Pack(Kind.MINI_TEST, min, n, "تست کوتاه: ${digits(n)} سؤال" + (i.weakSubject?.let { " ${KonkurSubjects.fa(it)}" } ?: ""),
                "با زمان‌سنج و پاسخ‌برگ؛ نتیجه به کارنامه می‌رود", i.weakSubject)
        }
        if (i.openDoubts > 0) out += Pack(Kind.DOUBTS, min, minOf(i.openDoubts, maxOf(1, min / 5)), "${digits(minOf(i.openDoubts, maxOf(1, min / 5)))} اشکال باز",
            "یکی را حل کن یا برای پرسیدن آماده کن")
        out += Pack(Kind.QUICK_REVIEW, min, 1, i.lastLesson?.let { "مرور سریع: $it" } ?: "مرور سریع آخرین درس",
            "درسنامه یا یادداشتت را مرور کن و ${digits(maxOf(1, min / 5))} نکته بنویس", i.lastLessonSubject)
        return out
    }
}
