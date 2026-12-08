package com.example.justplanner.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import android.view.View
import android.widget.RemoteViews
import com.example.justplanner.JustPlannerActivity
import com.example.R
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.data.WidgetPresetsCatalog
import com.example.justplanner.notifications.CustomFontBitmapRenderer
import com.example.justplanner.notifications.StudyNotificationManager

object WidgetProviders {
    const val ACTION_REFRESH = "com.example.justplanner.widget.ACTION_REFRESH"
    const val ACTION_NEXT_QUOTE = "com.example.justplanner.widget.ACTION_NEXT_QUOTE"
    const val ACTION_WIDGET_ADD_MIN = "com.example.justplanner.widget.ACTION_WIDGET_ADD_MIN"
    const val ACTION_WIDGET_ADD_TEST = "com.example.justplanner.widget.ACTION_WIDGET_ADD_TEST"
    const val ACTION_WIDGET_MARK_DONE = "com.example.justplanner.widget.ACTION_WIDGET_MARK_DONE"
    const val ACTION_WIDGET_PAUSE_15 = "com.example.justplanner.widget.ACTION_WIDGET_PAUSE_15"

    fun refreshAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val classes = listOf(
            TodayScheduleWidgetProvider::class.java,
            KonkoorCountdownWidgetProvider::class.java,
            ProgressStatsWidgetProvider::class.java,
            MotivationWidgetProvider::class.java
        )
        classes.forEach { cls ->
            val ids = manager.getAppWidgetIds(ComponentName(context, cls))
            if (ids.isNotEmpty()) {
                val intent = Intent(context, cls).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                }
                context.sendBroadcast(intent)
            }
        }
    }

    /**
     * Builds a live custom-font RemoteViews preview for Samsung One UI 9 / Android 17
     * "Add to Home screen?" pin dialog so it NEVER shows an empty grey rectangle!
     */
    fun buildLivePinPreviewBundle(context: Context, kind: Int): Bundle {
        val prefs = AppPreferencesStore(context).reloadFromDisk()
        val preset = WidgetPresetsCatalog.byId(prefs.widgetPresetId)
        val rv = when (kind) {
            0 -> RemoteViews(context.packageName, R.layout.jp_widget_today_schedule).apply {
                setImageViewBitmap(R.id.widget_canvas_image, CustomFontBitmapRenderer.renderTodayScheduleWidget(context, prefs, 320, 175))
                setImageViewBitmap(R.id.btn_widget_done, CustomFontBitmapRenderer.renderPillButton(context, "کامل شد ✓", prefs.doneColorHex.toInt(), Color.WHITE, prefs))
                setImageViewBitmap(R.id.btn_widget_add_min, CustomFontBitmapRenderer.renderPillButton(context, "+۳۰د مطالعه", preset.accentHex.toInt(), Color.parseColor("#0F172A"), prefs))
                setImageViewBitmap(R.id.btn_widget_pause, CustomFontBitmapRenderer.renderPillButton(context, "توقف ۱۵د", prefs.partialColorHex.toInt(), Color.WHITE, prefs))
            }
            1 -> RemoteViews(context.packageName, R.layout.jp_widget_countdown).apply {
                setImageViewBitmap(R.id.widget_canvas_image, CustomFontBitmapRenderer.renderCountdownWidget(context, prefs, 260, 150))
                setImageViewBitmap(R.id.btn_widget_add_min, CustomFontBitmapRenderer.renderPillButton(context, "+۱۵د مطالعه", preset.accentHex.toInt(), Color.parseColor("#0F172A"), prefs))
            }
            2 -> RemoteViews(context.packageName, R.layout.jp_widget_stats).apply {
                setImageViewBitmap(R.id.widget_canvas_image, CustomFontBitmapRenderer.renderStatsWidget(context, prefs, 310, 165))
                setImageViewBitmap(R.id.btn_widget_add_test, CustomFontBitmapRenderer.renderPillButton(context, "+۱۰ تست", prefs.doneColorHex.toInt(), Color.WHITE, prefs))
                setImageViewBitmap(R.id.btn_widget_add_min, CustomFontBitmapRenderer.renderPillButton(context, "+۳۰د مطالعه", preset.accentHex.toInt(), Color.parseColor("#0F172A"), prefs))
            }
            else -> RemoteViews(context.packageName, R.layout.jp_widget_motivation).apply {
                setImageViewBitmap(R.id.widget_canvas_image, CustomFontBitmapRenderer.renderMotivationWidget(context, prefs, 310, 155))
                setImageViewBitmap(R.id.btn_widget_next_quote, CustomFontBitmapRenderer.renderPillButton(context, "متن بعدی ⏭", preset.accentHex.toInt(), Color.parseColor("#0F172A"), prefs))
            }
        }
        return Bundle().apply {
            putParcelable(AppWidgetManager.EXTRA_APPWIDGET_PREVIEW, rv)
        }
    }

    internal fun openAppPendingIntent(context: Context, reqCode: Int): PendingIntent {
        val intent = Intent(context, JustPlannerActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    internal fun broadcastPi(context: Context, cls: Class<*>, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, cls).apply { this.action = action }
        return PendingIntent.getBroadcast(
            context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    @Suppress("DEPRECATION")
    internal fun readSizeDp(manager: AppWidgetManager, widgetId: Int, fallbackW: Int, fallbackH: Int): Pair<Int, Int> {
        val opts = manager.getAppWidgetOptions(widgetId)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val sizes = opts.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
            val primary = sizes?.firstOrNull()
            if (primary != null && primary.width > 60f && primary.height > 50f) {
                return primary.width.toInt() to primary.height.toInt()
            }
        }
        val minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        val maxH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0)
        val minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
        val w = if (minW > 60) minW else fallbackW
        val h = when {
            maxH > 50 -> maxH
            minH > 50 -> minH
            else -> fallbackH
        }
        return w to h
    }
}

class TodayScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateSingle(context, appWidgetManager, id) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        updateSingle(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val store = AppPreferencesStore(context)
        when (intent.action) {
            WidgetProviders.ACTION_REFRESH -> WidgetProviders.refreshAllWidgets(context)
            WidgetProviders.ACTION_WIDGET_ADD_MIN -> {
                store.update { it.copy(widgetTodayLoggedMinutes = it.widgetTodayLoggedMinutes + 30) }
                StudyNotificationManager.emitExternalAction(WidgetProviders.ACTION_WIDGET_ADD_MIN, "30")
                WidgetProviders.refreshAllWidgets(context)
            }
            WidgetProviders.ACTION_WIDGET_MARK_DONE -> {
                store.update {
                    it.copy(
                        widgetTodayCompletedTasks = (it.widgetTodayCompletedTasks + 1).coerceAtMost(it.widgetTodayTotalTasks.coerceAtLeast(1)),
                        widgetTodayLoggedMinutes = it.widgetTodayLoggedMinutes + 40
                    )
                }
                StudyNotificationManager.emitExternalAction(WidgetProviders.ACTION_WIDGET_MARK_DONE, "done")
                WidgetProviders.refreshAllWidgets(context)
            }
            WidgetProviders.ACTION_WIDGET_PAUSE_15 -> {
                store.update { it.copy(totalPausedMinutesToday = it.totalPausedMinutesToday + 15) }
                StudyNotificationManager.emitExternalAction(WidgetProviders.ACTION_WIDGET_PAUSE_15, "15")
                WidgetProviders.refreshAllWidgets(context)
            }
        }
    }

    private fun updateSingle(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val prefs = AppPreferencesStore(context).reloadFromDisk()
        val (wDp, hDp) = WidgetProviders.readSizeDp(manager, widgetId, 320, 175)
        val preset = WidgetPresetsCatalog.byId(prefs.widgetPresetId)
        val views = RemoteViews(context.packageName, R.layout.jp_widget_today_schedule)

        val canvasBmp = CustomFontBitmapRenderer.renderTodayScheduleWidget(context, prefs, wDp, hDp)
        views.setImageViewBitmap(R.id.widget_canvas_image, canvasBmp)
        views.setOnClickPendingIntent(R.id.widget_canvas_image, WidgetProviders.openAppPendingIntent(context, 701))
        views.setOnClickPendingIntent(
            R.id.btn_widget_refresh,
            WidgetProviders.broadcastPi(context, TodayScheduleWidgetProvider::class.java, WidgetProviders.ACTION_REFRESH, 702)
        )

        val showActions = prefs.widgetShowActionButtons && hDp >= 120
        views.setViewVisibility(R.id.widget_action_bar, if (showActions) View.VISIBLE else View.GONE)
        if (showActions) {
            views.setImageViewBitmap(
                R.id.btn_widget_done,
                CustomFontBitmapRenderer.renderPillButton(context, "کامل شد ✓", prefs.doneColorHex.toInt(), Color.WHITE, prefs)
            )
            views.setImageViewBitmap(
                R.id.btn_widget_add_min,
                CustomFontBitmapRenderer.renderPillButton(context, "+۳۰د مطالعه", preset.accentHex.toInt(), Color.parseColor("#0F172A"), prefs)
            )
            views.setImageViewBitmap(
                R.id.btn_widget_pause,
                CustomFontBitmapRenderer.renderPillButton(context, "توقف ۱۵د", prefs.partialColorHex.toInt(), Color.WHITE, prefs)
            )
            views.setOnClickPendingIntent(
                R.id.btn_widget_done,
                WidgetProviders.broadcastPi(context, TodayScheduleWidgetProvider::class.java, WidgetProviders.ACTION_WIDGET_MARK_DONE, 703)
            )
            views.setOnClickPendingIntent(
                R.id.btn_widget_add_min,
                WidgetProviders.broadcastPi(context, TodayScheduleWidgetProvider::class.java, WidgetProviders.ACTION_WIDGET_ADD_MIN, 704)
            )
            views.setOnClickPendingIntent(
                R.id.btn_widget_pause,
                WidgetProviders.broadcastPi(context, TodayScheduleWidgetProvider::class.java, WidgetProviders.ACTION_WIDGET_PAUSE_15, 705)
            )
        }
        manager.updateAppWidget(widgetId, views)
    }
}

class KonkoorCountdownWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateSingle(context, appWidgetManager, id) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        updateSingle(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            WidgetProviders.ACTION_REFRESH -> WidgetProviders.refreshAllWidgets(context)
            WidgetProviders.ACTION_WIDGET_ADD_MIN -> {
                AppPreferencesStore(context).update { it.copy(widgetTodayLoggedMinutes = it.widgetTodayLoggedMinutes + 15) }
                StudyNotificationManager.emitExternalAction(WidgetProviders.ACTION_WIDGET_ADD_MIN, "15")
                WidgetProviders.refreshAllWidgets(context)
            }
        }
    }

    private fun updateSingle(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val prefs = AppPreferencesStore(context).reloadFromDisk()
        val (wDp, hDp) = WidgetProviders.readSizeDp(manager, widgetId, 240, 145)
        val preset = WidgetPresetsCatalog.byId(prefs.widgetPresetId)
        val views = RemoteViews(context.packageName, R.layout.jp_widget_countdown)
        views.setImageViewBitmap(
            R.id.widget_canvas_image,
            CustomFontBitmapRenderer.renderCountdownWidget(context, prefs, wDp, hDp)
        )
        views.setOnClickPendingIntent(R.id.widget_canvas_image, WidgetProviders.openAppPendingIntent(context, 711))
        views.setOnClickPendingIntent(
            R.id.btn_widget_refresh,
            WidgetProviders.broadcastPi(context, KonkoorCountdownWidgetProvider::class.java, WidgetProviders.ACTION_REFRESH, 712)
        )
        views.setImageViewBitmap(
            R.id.btn_widget_add_min,
            CustomFontBitmapRenderer.renderPillButton(context, "+۱۵د مطالعه", preset.accentHex.toInt(), Color.parseColor("#0F172A"), prefs)
        )
        views.setOnClickPendingIntent(
            R.id.btn_widget_add_min,
            WidgetProviders.broadcastPi(context, KonkoorCountdownWidgetProvider::class.java, WidgetProviders.ACTION_WIDGET_ADD_MIN, 713)
        )
        manager.updateAppWidget(widgetId, views)
    }
}

class ProgressStatsWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateSingle(context, appWidgetManager, id) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        updateSingle(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val store = AppPreferencesStore(context)
        when (intent.action) {
            WidgetProviders.ACTION_REFRESH -> WidgetProviders.refreshAllWidgets(context)
            WidgetProviders.ACTION_WIDGET_ADD_TEST -> {
                store.update { it.copy(widgetTodayTestsDone = it.widgetTodayTestsDone + 10) }
                WidgetProviders.refreshAllWidgets(context)
            }
            WidgetProviders.ACTION_WIDGET_ADD_MIN -> {
                store.update { it.copy(widgetTodayLoggedMinutes = it.widgetTodayLoggedMinutes + 30) }
                StudyNotificationManager.emitExternalAction(WidgetProviders.ACTION_WIDGET_ADD_MIN, "30")
                WidgetProviders.refreshAllWidgets(context)
            }
        }
    }

    private fun updateSingle(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val prefs = AppPreferencesStore(context).reloadFromDisk()
        val (wDp, hDp) = WidgetProviders.readSizeDp(manager, widgetId, 300, 165)
        val preset = WidgetPresetsCatalog.byId(prefs.widgetPresetId)
        val views = RemoteViews(context.packageName, R.layout.jp_widget_stats)
        views.setImageViewBitmap(
            R.id.widget_canvas_image,
            CustomFontBitmapRenderer.renderStatsWidget(context, prefs, wDp, hDp)
        )
        views.setOnClickPendingIntent(R.id.widget_canvas_image, WidgetProviders.openAppPendingIntent(context, 721))
        views.setOnClickPendingIntent(
            R.id.btn_widget_refresh,
            WidgetProviders.broadcastPi(context, ProgressStatsWidgetProvider::class.java, WidgetProviders.ACTION_REFRESH, 722)
        )
        views.setImageViewBitmap(
            R.id.btn_widget_add_test,
            CustomFontBitmapRenderer.renderPillButton(context, "+۱۰ تست", prefs.doneColorHex.toInt(), Color.WHITE, prefs)
        )
        views.setImageViewBitmap(
            R.id.btn_widget_add_min,
            CustomFontBitmapRenderer.renderPillButton(context, "+۳۰د مطالعه", preset.accentHex.toInt(), Color.parseColor("#0F172A"), prefs)
        )
        views.setOnClickPendingIntent(
            R.id.btn_widget_add_test,
            WidgetProviders.broadcastPi(context, ProgressStatsWidgetProvider::class.java, WidgetProviders.ACTION_WIDGET_ADD_TEST, 723)
        )
        views.setOnClickPendingIntent(
            R.id.btn_widget_add_min,
            WidgetProviders.broadcastPi(context, ProgressStatsWidgetProvider::class.java, WidgetProviders.ACTION_WIDGET_ADD_MIN, 724)
        )
        manager.updateAppWidget(widgetId, views)
    }
}

class MotivationWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateSingle(context, appWidgetManager, id) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        updateSingle(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            WidgetProviders.ACTION_REFRESH -> WidgetProviders.refreshAllWidgets(context)
            WidgetProviders.ACTION_NEXT_QUOTE -> {
                AppPreferencesStore(context).update { it.copy(motivationIndex = it.motivationIndex + 1) }
                WidgetProviders.refreshAllWidgets(context)
            }
        }
    }

    private fun updateSingle(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val prefs = AppPreferencesStore(context).reloadFromDisk()
        val (wDp, hDp) = WidgetProviders.readSizeDp(manager, widgetId, 300, 155)
        val preset = WidgetPresetsCatalog.byId(prefs.widgetPresetId)
        val views = RemoteViews(context.packageName, R.layout.jp_widget_motivation)
        views.setImageViewBitmap(
            R.id.widget_canvas_image,
            CustomFontBitmapRenderer.renderMotivationWidget(context, prefs, wDp, hDp)
        )
        views.setOnClickPendingIntent(R.id.widget_canvas_image, WidgetProviders.openAppPendingIntent(context, 731))
        views.setOnClickPendingIntent(
            R.id.btn_widget_refresh,
            WidgetProviders.broadcastPi(context, MotivationWidgetProvider::class.java, WidgetProviders.ACTION_REFRESH, 732)
        )
        views.setImageViewBitmap(
            R.id.btn_widget_next_quote,
            CustomFontBitmapRenderer.renderPillButton(context, "متن بعدی ⏭", preset.accentHex.toInt(), Color.parseColor("#0F172A"), prefs)
        )
        views.setOnClickPendingIntent(
            R.id.btn_widget_next_quote,
            WidgetProviders.broadcastPi(context, MotivationWidgetProvider::class.java, WidgetProviders.ACTION_NEXT_QUOTE, 733)
        )
        manager.updateAppWidget(widgetId, views)
    }
}
