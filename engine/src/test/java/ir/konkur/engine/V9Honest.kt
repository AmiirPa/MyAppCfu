package ir.konkur.engine

/** v9 checklist 6: lines of the honest shortfall report (same markers as the app's HonestLines) */
object V9Honest {
    private val MARKERS = listOf("دور اول:", "در روز لازم است", "با خواندن سریع می‌آید", "درس کامل جا نمی‌شود", "جا نمی‌شود")
    fun isHonest(s: String) = MARKERS.any { s.contains(it) }
}
