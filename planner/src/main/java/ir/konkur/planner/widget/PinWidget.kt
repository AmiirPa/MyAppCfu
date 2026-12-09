package ir.konkur.planner.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build

/**
 * «افزودن به صفحه‌ی اصلی» (folded from the old Planner app): asks the launcher to pin one of the ten widget families.
 * The launcher shows its own preview and confirmation; after pinning, the widget's settings screen opens as usual.
 */
object PinWidget {
    private val HOST_CLASS = mapOf(
        "TODAY" to WSchedule::class.java, "NEXT" to WNext::class.java, "QUICK" to WQuick::class.java,
        "OVERALL" to WOverall::class.java, "STREAK" to WStreak::class.java, "KONKUR" to WKonkur::class.java,
        "QUOTE" to WQuote::class.java, "FEEDBACK" to WFeedback::class.java, "TIMELINE" to WTimeline::class.java,
        "CLOCK" to WClock::class.java,
    )

    fun supported(ctx: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            runCatching { AppWidgetManager.getInstance(ctx).isRequestPinAppWidgetSupported }.getOrDefault(false)

    fun request(ctx: Context, host: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val cls = HOST_CLASS[host] ?: return false
        return runCatching { AppWidgetManager.getInstance(ctx).requestPinAppWidget(ComponentName(ctx, cls), null, null) }.getOrDefault(false)
    }
}
