package ir.konkur.planner.notify

/**
 * Planner repair (Amir 2026-12-10, Samsung SM-A566B: «هیچ اعلانی نمی‌آید»): what stops session notifications, in the order
 * they must be fixed, and the ONE next step of the single «اجازه بده» button on the planner's Today screen.
 * Pure (JVM-tested in PermissionGateTest); [PermissionCard] reads the phone and acts.
 *
 * - NOTIFY: Android 13+ runtime permission POST_NOTIFICATIONS not granted, or the app's notifications switched off;
 * - EXACT: exact alarms not allowed (Android 12+): the start alert comes late or, in deep sleep, hours late;
 * - BATTERY: the phone limits the app in the background (Samsung «برنامه‌های در خواب»), alarms and workers are dropped.
 */
object PermissionGate {
    enum class Need { NOTIFY, EXACT, BATTERY }

    /** how the button resolves [Need.NOTIFY]: ask the system dialog, or open the app's notification settings */
    enum class NotifyStep { REQUEST, SETTINGS }

    data class State(
        val sdk: Int,
        val notifPermission: Boolean,
        val notifEnabled: Boolean,
        val exactAllowed: Boolean,
        val batteryUnrestricted: Boolean
    )

    /** what is missing, most important first; empty = every alert can arrive on time */
    fun missing(s: State): List<Need> = buildList {
        if ((s.sdk >= 33 && !s.notifPermission) || !s.notifEnabled) add(Need.NOTIFY)
        if (s.sdk >= 31 && !s.exactAllowed) add(Need.EXACT)
        if (s.sdk >= 23 && !s.batteryUnrestricted) add(Need.BATTERY)
    }

    /**
     * the system dialog can be shown when the runtime permission is missing and Android still lets the app ask (never asked,
     * or [canAskAgain] after one denial); otherwise only the app's notification settings can turn it on
     */
    fun notifyStep(s: State, askedBefore: Boolean, canAskAgain: Boolean): NotifyStep =
        if (s.sdk >= 33 && !s.notifPermission && (!askedBefore || canAskAgain)) NotifyStep.REQUEST else NotifyStep.SETTINGS

    /** one short plain line of what is missing (the card's body) */
    fun line(needs: List<Need>): String = needs.joinToString("، ") {
        when (it) {
            Need.NOTIFY -> "اعلان‌ها خاموش است"
            Need.EXACT -> "زنگ سر ساعت اجازه ندارد"
            Need.BATTERY -> "گوشی برنامه را در پس‌زمینه محدود می‌کند"
        }
    }
}
