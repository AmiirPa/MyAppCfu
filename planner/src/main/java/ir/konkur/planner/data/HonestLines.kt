package ir.konkur.planner.data

/**
 * v9 checklist 6: the honest shortfall lines of the last plan (pass-1 share + lessons fully read, hours/day for one and
 * three passes vs planned/day, deferred lessons) — shown on Home exactly as the engine wrote them, never softened.
 */
object HonestLines {
    private val MARKERS = listOf("دور اول:", "در روز لازم است", "با خواندن سریع می‌آید", "درس کامل جا نمی‌شود")
    /** v14: never a line that asks for more daily time ([NoHoursPush]) */
    fun of(warnings: List<String>): List<String> = NoHoursPush.clean(warnings.filter { w -> MARKERS.any { w.contains(it) } }).distinct().take(3)
    /** a shortfall exists when any line says time is missing */
    fun short(lines: List<String>): Boolean = lines.any { it.contains("جا نمی‌شود") || it.contains("در روز لازم است") || it.contains("با خواندن سریع") }
}
