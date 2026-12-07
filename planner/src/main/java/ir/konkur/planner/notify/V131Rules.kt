package ir.konkur.planner.notify

/**
 * v13.1 hotfix rules (pure, unit-tested in V131RulesTest).
 * the user 2026-12-07: «فردا اولین جلسه: کار سبک ورق زدن… — فقط تکراری و بی‌فایده».
 */
object NotifDedupe {
    /** only summary / info cards are deduped; session alerts (before / start / running / end / break), wake / bed,
     *  pause and the ongoing card are NEVER deduped (coverage of every v12 type stays) */
    val DEDUPED = setOf(NotifCard.Kind.INFO, NotifCard.Kind.DAY_END)
    fun key(card: NotifCard): String = listOf(card.kind.type, card.headline.trim(), card.meta.trim(), (card.next ?: "").trim()).joinToString("¦").hashCode().toString(16)
    /** may [card] be posted given the hashes [seen] already posted today */
    fun decide(card: NotifCard, seen: Set<String>): Boolean = card.kind !in DEDUPED || key(card) !in seen
}

/** the first REAL session of a day for every «tomorrow / first session» line: pending, not optional, not a light MICRO
 *  page-flip; falls back to the first block of the day */
object FirstRealRule {
    fun <T> of(list: List<T>, start: (T) -> Int, eligible: (T) -> Boolean): T? {
        val s = list.sortedBy(start)
        return s.firstOrNull(eligible) ?: s.firstOrNull()
    }
}
