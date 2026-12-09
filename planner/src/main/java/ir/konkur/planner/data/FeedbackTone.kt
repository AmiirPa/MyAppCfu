package ir.konkur.planner.data

/**
 * v13 (the user: «زنجیره پاره شد» is a negative opening): a firm line leads with its next action; its short form (used when
 * the widget cannot hold the whole message) is that action sentence alone — always a complete sentence.
 */
object FeedbackTone {
    private val NEG = listOf("پاره شد", "در شأن تو نبود", "جدا شدی", "کافی است", "عقب افتادی", "نخواندی", "از دست رفت", "کم بود")
    fun sentences(s: String): List<String> = s.trim().split(Regex("(?<=[.!؟?])\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
    fun isNegative(sentence: String): Boolean = NEG.any { sentence.contains(it) }
    fun actionFirst(s: String): String {
        val ss = sentences(s)
        if (ss.size < 2 || !isNegative(ss[0])) return s
        return (listOf(ss[1], ss[0]) + ss.drop(2)).joinToString(" ")
    }
    /** the action sentence (the first after [actionFirst]) */
    fun short(s: String): String = sentences(actionFirst(s)).firstOrNull() ?: s
}
