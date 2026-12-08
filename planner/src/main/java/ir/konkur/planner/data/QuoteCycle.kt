package ir.konkur.planner.data

import kotlin.random.Random

/**
 * v14 (the user: «دکمه‌ی بالای ویجت آیه آیه را عوض نمی‌کند»). Pure next-entry rule for ONE verse widget instance:
 * every appWidgetId walks its own seeded permutation of the pool, so each tap shows a different entry and nothing repeats
 * until the whole pool was shown; at the start of a new round the first entry is never the one on screen.
 * Unit-tested in V14QuoteCycleTest; [Quotes.nextFor] stores the [State] per widget id.
 */
object QuoteCycle {
    data class State(val seed: Long, val pos: Int, val size: Int, val last: Int)

    fun permutation(n: Int, seed: Long): IntArray {
        val a = IntArray(n) { it }; val r = Random(seed)
        for (i in n - 1 downTo 1) { val j = r.nextInt(i + 1); val t = a[i]; a[i] = a[j]; a[j] = t }
        return a
    }

    /**
     * Next index into a pool of [size] for a widget whose stored state is [st] (null = first tap). [shown] = the index on
     * screen now (skipped when it would come up next), [newSeed] makes the seed of a new round.
     */
    fun next(size: Int, st: State?, shown: Int?, newSeed: () -> Long): Pair<Int, State> {
        require(size > 0)
        fun fresh() = newSeed().let { if (it == 0L) 1L else it }
        var seed = st?.seed ?: 0L; var pos = st?.pos ?: 0
        if (st == null || seed == 0L || st.size != size || pos >= size) { seed = fresh(); pos = 0 }
        var perm = permutation(size, seed)
        val avoid = shown ?: st?.last
        // the entry on screen would come up next → skip it (it was seen, so the round still has no repeat)
        if (size > 1 && avoid != null && perm[pos] == avoid) {
            if (pos + 1 < size) pos++ else { seed = fresh(); perm = permutation(size, seed); pos = if (perm[0] == avoid) 1 else 0 }
        }
        return perm[pos] to State(seed, pos + 1, size, perm[pos])
    }
}
