package ir.konkur.planner.data

/**
 * Which session «حالت تمرکز» shows (bug v58.1: an old id → «جلسه پیدا نشد», a dead screen).
 *
 * The focus screen is opened with a session id from a notification, an alarm, a widget, the tile or a restored screen.
 * A re-plan replaces today's future sessions with new rows (new ids), so such an id can point at a row that no longer
 * exists. Then the screen opens today's session that matters now instead: the running one, else the one whose time is
 * now, else the next one today. When today has none left, the screen says so and offers a free focus timer.
 */
sealed interface FocusPick {
    /** still reading the database (nothing is shown yet, so no «not found» flash) */
    data object Loading : FocusPick
    data class Found(val block: BlockEntity) : FocusPick
    /** no session today right now or later */
    data object None : FocusPick

    /** one of today's rows, reduced to what the choice needs (pure, unit-tested) */
    data class Row(val id: Long, val pending: Boolean, val started: Boolean, val ended: Boolean, val start: Int, val end: Int)

    companion object {
        /** today's session to open in place of a missing one, or null when none is running, due now or still ahead */
        fun fallback(rows: List<Row>, nowMinute: Int): Long? {
            val open = rows.filter { it.pending }
            open.firstOrNull { it.started && !it.ended }?.let { return it.id }
            open.filter { !it.started && it.start <= nowMinute && it.end > nowMinute }.minByOrNull { it.start }?.let { return it.id }
            return open.filter { !it.started && it.start > nowMinute }.minByOrNull { it.start }?.id
        }

        fun row(b: BlockEntity) = Row(b.id, b.status == BlockStatus.PENDING, b.actualStart != null, b.actualEnd != null, b.start, b.end)
    }
}
