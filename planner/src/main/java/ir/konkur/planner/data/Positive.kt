package ir.konkur.planner.data

/**
 * v9 (the user, 2026-12-02): feasibility information is NEVER dropped or rewritten. The old filter removed every line with
 * «کافی نیست / حذف شد / اختیاری شد / عقب افتاده …» and swapped in a vague priority line — that hid the time shortfall.
 * Now every line passes through unchanged (only exact duplicates are removed); the engine writes the numbers in a calm tone.
 */
object Positive {
    /** kept for callers; nothing is treated as «bad» any more */
    @Suppress("UNUSED_PARAMETER")
    fun isBad(s: String) = false

    fun clean(s: String): String = s

    fun filter(list: List<String>): List<String> = list.distinct()
}
