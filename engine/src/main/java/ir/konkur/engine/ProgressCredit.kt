package ir.konkur.engine

import kotlin.math.max

/**
 * v11 (gz audit «done counted twice»): logging a block credits its items as a DELTA to what the same block credited before, so
 * tapping «انجام شد» again (or re-logging the same result) changes nothing; only a changed result moves the progress.
 * Used by the app's Repository.log (under its mutex).
 */
object ProgressCredit {
    data class Item(val itemId: String, val fraction: Double)
    /** @return the items whose progress changed, with their new done share (0..1) */
    fun apply(progress: Map<String, Double>, items: List<Item>, oldCredit: Map<String, Double>, newCredit: Map<String, Double>): Map<String, Double> {
        val out = LinkedHashMap<String, Double>()
        for (p in items) {
            val delta = (newCredit[p.itemId] ?: 0.0) - (oldCredit[p.itemId] ?: 0.0)
            if (delta == 0.0) continue
            val cur = out[p.itemId] ?: progress[p.itemId] ?: 0.0
            val nd = (cur + p.fraction * delta).coerceIn(0.0, 1.0).let { if (it > 0.995) 1.0 else if (it < 0.001) 0.0 else it }
            out[p.itemId] = max(0.0, nd)
        }
        return out
    }
}
