package ir.konkur.planner.data

/**
 * v10 setting «پنجره‌های بازشو» (the user 2026-12-05): dialogs / sheets the app opens BY ITSELF. On (default) = as before.
 * Off: none of them opens on its own; whatever the user opens by tapping still works, and an auto dialog whose action
 * matters stays reachable inline (the «ثبت مشکوک» sheet → a card on Home that opens it on tap). Stored in AppPrefs.flags.
 * The auto-opening popups: [DIFF] the «what changed in the plan» dialog after a re-plan, [SUSPECT] the «ثبت مشکوک»
 * sheet after a too-early «خواندم», [PERMISSION] the notification-permission explanation at start, [MESSAGE] the result
 * dialog after an action (shown as a short toast instead).
 */
object AutoPopups {
    const val FLAG = "ui:nopopup"
    const val DIFF = "diff"; const val SUSPECT = "suspect"; const val PERMISSION = "permission"; const val MESSAGE = "message"
    val ALL = listOf(DIFF, SUSPECT, PERMISSION, MESSAGE)
    fun enabled(a: AppPrefs?) = a == null || FLAG !in a.flags
    fun set(a: AppPrefs, on: Boolean) = a.copy(flags = if (on) a.flags - FLAG else a.flags + FLAG)
    /** may [kind] open by itself? (a tap-opened popup never asks) */
    fun mayOpen(a: AppPrefs?, kind: String) = enabled(a) || kind !in ALL
}
