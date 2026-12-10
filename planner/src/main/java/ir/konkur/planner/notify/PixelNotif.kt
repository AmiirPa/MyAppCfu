package ir.konkur.planner.notify

import android.app.Notification
import android.content.Context
import android.os.Build
import ir.konkur.planner.data.AppPrefs

/**
 * Pixel / Material 3 Expressive notification helpers:
 *  - [primary]: the tint of the monochrome status icon, app name and action buttons — Material You primary
 *    (system_accent1_600 day / _200 night are chosen by the system from this one colour) when dynamic colour is on.
 *  - [progress]: Android 16+ (API 36) progress-centric notification for the running focus session: the standard
 *    template with [Notification.ProgressStyle] (a rounded track styled by progress in the primary colour) instead of
 *    the custom bitmap view; the chronometer / countdown of the original notification is kept as it was.
 *    Below API 36 the notification is returned unchanged (custom view + its own progress bar).
 */
object PixelNotif {
    fun primary(ctx: Context, a: AppPrefs): Int =
        if (a.dynamicColor && Build.VERSION.SDK_INT >= 31) ctx.resources.getColor(android.R.color.system_accent1_600, null)
        else ir.konkur.planner.ui.theme.accentArgb(ctx, a).first

    fun progress(ctx: Context, n: Notification, card: NotifCard, primary: Int, sub: String): Notification {
        if (Build.VERSION.SDK_INT < 36) return n
        val p = card.progress ?: return n
        return runCatching {
            val b = Notification.Builder.recoverBuilder(ctx, n)
            b.setCustomContentView(null)
            b.setCustomBigContentView(null)
            b.setCustomHeadsUpContentView(null)
            if (sub.isNotBlank()) b.setSubText(sub)
            val track = Notification.ProgressStyle.Segment(1000).setColor(primary)
            b.setStyle(
                Notification.ProgressStyle()
                    .setStyledByProgress(true)
                    .setProgressSegments(listOf(track))
                    .setProgress((p * 1000).toInt().coerceIn(0, 1000))
            )
            b.build()
        }.getOrDefault(n)
    }
}
