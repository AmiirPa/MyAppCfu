package ir.konkur.planner.data

/**
 * v15.2 (speed): settings edits in a row are merged into ONE re-plan, [WINDOW_MS] after the last edit (pure, JVM-tested).
 * [Gate] is the same rule as a plain state machine: every request replaces the pending one; only the last one fires.
 */
object ReplanDebounce {
    const val WINDOW_MS = 700L
    class Gate {
        private var due = -1L
        var fired = 0; private set
        /** an edit at [now]: the re-plan is due [WINDOW_MS] later (earlier pending one dropped) */
        fun request(now: Long) { due = now + WINDOW_MS }
        /** the clock moved to [now]: fires once when the pending re-plan is due */
        fun tick(now: Long): Boolean { if (due < 0 || now < due) return false; due = -1; fired++; return true }
    }
}
