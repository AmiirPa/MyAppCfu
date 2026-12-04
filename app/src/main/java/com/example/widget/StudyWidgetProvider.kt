package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Layout
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.curriculum.SubjectCatalog
import com.example.data.focus.FocusSessionStore
import com.example.data.local.ActiveAccount
import com.example.data.local.LocalKonkoorStore
import com.example.data.local.PlannerProfileStore
import com.example.ui.PomodoroState
import com.example.ui.components.BidiFormatter
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.ui.sharedPomodoroTimer
import com.example.util.StreakCalculator
import kotlin.math.roundToInt

/**
 * ویجت هوشمند صفحهٔ اصلی گوشی برای پیگیری مطالعه، گام فعال برنامه و تمرکز روزانه.
 * - تایپوگرافی استاندارد با فونت‌های فارسی داخل برنامه (بدون کشیدگی متن).
 * - پشتیبانی کامل از تنظیمات با نگه داشتن روی ویجت (Reconfigurable) و دکمهٔ چرخ‌دنده.
 */
class StudyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateWidget(context, appWidgetManager, appWidgetId, newOptions)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        for (appWidgetId in appWidgetIds) {
            WidgetPrefs.delete(context, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH_WIDGET -> {
                val appWidgetId = intent.getIntExtra(
                    AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID
                )
                val manager = AppWidgetManager.getInstance(context)
                if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                    updateWidget(context, manager, appWidgetId)
                } else {
                    updateAllWidgets(context)
                }
            }

            ACTION_COMPLETE_ACTIVE_TASK -> {
                val taskId = intent.getStringExtra(EXTRA_TASK_ID)
                if (!taskId.isNullOrBlank()) {
                    runCatching {
                        val store = LocalKonkoorStore(context, widgetAccountId())
                        val match = store.studyTasks.value.firstOrNull { it.id == taskId }
                        if (match != null && !match.isCompleted) {
                            store.toggleStudyTask(match.id, match.isCompleted)
                        }
                    }
                }
                updateAllWidgets(context)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.example.widget.ACTION_REFRESH_WIDGET"
        const val ACTION_COMPLETE_ACTIVE_TASK = "com.example.widget.ACTION_COMPLETE_ACTIVE_TASK"
        private const val EXTRA_TASK_ID = "extra_task_id"

        data class WidgetSnapshot(
            val headerLine: String,
            val titleLine: String,
            val subtitleLine: String,
            val progressLine: String,
            val progressFraction: Float,
            val activeTaskId: String?,
            val hasPendingTask: Boolean
        )

        /**
         * v7 per-account safety: the widget shows (and completes tasks in) the data of the account
         * signed in to the app, never another account's or the guest file. ActiveAccount is set by
         * MainActivity; when the app process was not started by the UI it falls back to Firebase's
         * current user (null = guest, same as the app when signed out).
         */
        fun widgetAccountId(): String? =
            ActiveAccount.uid ?: runCatching { Firebase.auth.currentUser?.uid }.getOrNull()

        fun buildSnapshot(context: Context, config: StudyWidgetConfig): WidgetSnapshot {
            val today = StreakCalculator.todayEpochDay()
            val focusMinutes = runCatching {
                FocusSessionStore(context, accountId = widgetAccountId()).netFocusMinutes(today)
            }.getOrDefault(0)

            val profile = runCatching {
                PlannerProfileStore(context).loadProfile()
            }.getOrNull()

            val goalMinutes = if (config.syncGoalFromPlanner && profile != null) {
                (profile.dailyHours * 60).coerceIn(60, 600)
            } else {
                config.dailyGoalMinutes.coerceIn(30, 600)
            }

            val store = runCatching { LocalKonkoorStore(context, widgetAccountId()) }.getOrNull()
            val pendingTask = store?.studyTasks?.value?.firstOrNull { !it.isCompleted }
            val completedLessons = store?.lessonProgress?.value?.count { it.isCompleted } ?: 0
            val streak = store?.completedDays?.value?.let {
                StreakCalculator.currentStreak(it, today)
            } ?: 0

            val timerState = sharedPomodoroTimer.state.value
            val timerBadge = if (timerState.isRunning ||
                (!timerState.isBreak && timerState.secondsLeft < PomodoroState.FOCUS_SECONDS)
            ) {
                val m = timerState.secondsLeft / 60
                val s = timerState.secondsLeft % 60
                val clock = BidiFormatter.toPersianDigits("%02d:%02d".format(m, s))
                if (timerState.isBreak) " • استراحت $clock" else " • تمرکز $clock"
            } else {
                ""
            }

            val jalaliHeader = WidgetTextRenderer.formatJalaliHeaderDate()
            val trackLabel = profile?.goal?.shortTitle ?: "کنکور ۱۴۰۶"
            val headerLine = "$jalaliHeader • $trackLabel$timerBadge"

            val (titleLine, subtitleLine) = when (config.displayMode) {
                WidgetDisplayMode.NEXT_TASK_AND_PROGRESS -> {
                    if (pendingTask != null) {
                        val subjectName = SubjectCatalog.getSubjectById(pendingTask.subjectId).shortTitle
                        val mins = BidiFormatter.toPersianDigits(pendingTask.durationMinutes.toString())
                        val stage = pendingTask.stageTag.ifBlank { "مسیر مطالعه" }
                        pendingTask.title to "$subjectName • $stage • $mins دقیقه"
                    } else {
                        val doneStr = BidiFormatter.toPersianDigits(completedLessons.toString())
                        "همهٔ کارهای امروز کامل شد!" to "درس‌های تکمیل‌شده: $doneStr • آماده برای مرور و تست"
                    }
                }

                WidgetDisplayMode.FOCUS_ONLY -> {
                    val streakStr = BidiFormatter.toPersianDigits(streak.toString())
                    val doneStr = BidiFormatter.toPersianDigits(completedLessons.toString())
                    val fMinStr = BidiFormatter.toPersianDigits(focusMinutes.toString())
                    "تمرکز ثبت‌شدهٔ امروز: $fMinStr دقیقه" to "پیوستگی مطالعه: $streakStr روز • درس‌های تکمیل‌شده: $doneStr"
                }

                WidgetDisplayMode.CUSTOM_MOTIVATION -> {
                    val note = config.customNote.trim().ifBlank {
                        "هر روز یک قدم پیوسته؛ استمرار از کمال‌گرایی قوی‌تر است"
                    }
                    val sub = if (pendingTask != null) {
                        val subjectName = SubjectCatalog.getSubjectById(pendingTask.subjectId).shortTitle
                        "گام فعال: $subjectName — ${pendingTask.title}"
                    } else {
                        "مسیر کنکور انسانی و فرهنگیان ۱۴۰۶"
                    }
                    note to sub
                }
            }

            val pct = ((focusMinutes.toFloat() / goalMinutes.toFloat()) * 100f)
                .roundToInt()
                .coerceIn(0, 100)
            val fraction = (focusMinutes.toFloat() / goalMinutes.toFloat()).coerceIn(0f, 1f)
            val fStr = BidiFormatter.toPersianDigits(focusMinutes.toString())
            val gStr = BidiFormatter.toPersianDigits(goalMinutes.toString())
            val pStr = BidiFormatter.toPersianDigits(pct.toString())
            val streakSuffix = if (streak > 0) {
                " • ${BidiFormatter.toPersianDigits(streak.toString())} روز پیوسته"
            } else {
                ""
            }
            val progressLine = "امروز: $fStr از $gStr دقیقه ($pStr٪)$streakSuffix"

            return WidgetSnapshot(
                headerLine = headerLine,
                titleLine = titleLine,
                subtitleLine = subtitleLine,
                progressLine = progressLine,
                progressFraction = fraction,
                activeTaskId = pendingTask?.id,
                hasPendingTask = pendingTask != null
            )
        }

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, StudyWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            for (id in ids) {
                updateWidget(context, manager, id)
            }
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            overrideOptions: Bundle? = null
        ) {
            val config = WidgetPrefs.load(context, appWidgetId)
            val options = overrideOptions ?: appWidgetManager.getAppWidgetOptions(appWidgetId)
            val density = context.resources.displayMetrics.density.coerceIn(1.5f, 3.5f)
            val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 290).coerceAtLeast(180)
            val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160).coerceAtLeast(95)

            // عرض دقیق متن بر اساس عرض واقعی ویجت در لانچر (با حاشیهٔ ۱:۱ بدون کشیدگی)
            val contentWidthPx = ((minWidthDp - 36) * density).roundToInt().coerceIn(240, 1080)
            val innerTextWidthPx = ((minWidthDp - 60) * density).roundToInt().coerceIn(200, 1020)
            val headerWidthPx = ((minWidthDp - 110) * density).roundToInt().coerceIn(160, 920)
            val isCompactHeight = minHeightDp < 145

            val snapshot = buildSnapshot(context, config)
            val views = RemoteViews(context.packageName, R.layout.widget_study_card)

            val theme = config.theme
            val alpha = ((config.backgroundOpacityPercent.coerceIn(55, 100) / 100f) * 255f)
                .roundToInt()
                .coerceIn(110, 255)

            // پس‌زمینه کارتی برداری و پنل میانی
            views.setInt(R.id.widget_card_bg, "setColorFilter", theme.bgStartColor)
            views.setInt(R.id.widget_card_bg, "setImageAlpha", alpha)

            views.setInt(R.id.widget_inner_bg, "setColorFilter", theme.innerSurfaceColor)
            views.setInt(
                R.id.widget_inner_bg,
                "setImageAlpha",
                if (theme == WidgetThemeStyle.MINIMAL_LIGHT) 235 else 95
            )

            // رنگ دکمه‌های آیکونی بالا
            views.setInt(R.id.widget_btn_refresh_bg, "setColorFilter", theme.secondaryBtnBgColor)
            views.setInt(R.id.widget_btn_refresh_bg, "setImageAlpha", 180)
            views.setInt(R.id.widget_btn_refresh_icon, "setColorFilter", theme.primaryTextColor)

            views.setInt(R.id.widget_btn_settings_bg, "setColorFilter", theme.secondaryBtnBgColor)
            views.setInt(R.id.widget_btn_settings_bg, "setImageAlpha", 180)
            views.setInt(R.id.widget_btn_settings_icon, "setColorFilter", theme.primaryTextColor)

            val scale = config.textScale.multiplier

            // رندر متون با فونت انتخابی کاربر و نسبت ۱:۱
            views.setImageViewBitmap(
                R.id.widget_header_text_img,
                WidgetTextRenderer.renderTextBitmap(
                    context = context,
                    text = snapshot.headerLine,
                    font = config.font,
                    weight = WidgetTextRenderer.Weight.MEDIUM,
                    textSizeSp = 11.2f * scale,
                    color = theme.accentColor,
                    maxWidthPx = headerWidthPx,
                    maxLines = 1
                )
            )

            views.setImageViewBitmap(
                R.id.widget_title_text_img,
                WidgetTextRenderer.renderTextBitmap(
                    context = context,
                    text = snapshot.titleLine,
                    font = config.font,
                    weight = WidgetTextRenderer.Weight.BOLD,
                    textSizeSp = (if (isCompactHeight) 13.5f else 15.0f) * scale,
                    color = theme.primaryTextColor,
                    maxWidthPx = innerTextWidthPx,
                    maxLines = if (isCompactHeight) 1 else 2,
                    lineSpacingMultiplier = 1.18f
                )
            )

            views.setImageViewBitmap(
                R.id.widget_subtitle_text_img,
                WidgetTextRenderer.renderTextBitmap(
                    context = context,
                    text = snapshot.subtitleLine,
                    font = config.font,
                    weight = WidgetTextRenderer.Weight.REGULAR,
                    textSizeSp = 11.8f * scale,
                    color = theme.secondaryTextColor,
                    maxWidthPx = innerTextWidthPx,
                    maxLines = if (isCompactHeight) 1 else 2,
                    lineSpacingMultiplier = 1.15f
                )
            )

            // نوار پیشرفت گرد و تمیز
            views.setImageViewBitmap(
                R.id.widget_progress_bar_img,
                WidgetTextRenderer.renderProgressBarBitmap(
                    widthPx = contentWidthPx.coerceAtMost(720),
                    heightPx = (7f * density).roundToInt().coerceIn(10, 22),
                    fraction = snapshot.progressFraction,
                    trackColor = theme.progressTrackColor,
                    fillColor = theme.accentColor
                )
            )

            views.setImageViewBitmap(
                R.id.widget_progress_text_img,
                WidgetTextRenderer.renderTextBitmap(
                    context = context,
                    text = snapshot.progressLine,
                    font = config.font,
                    weight = WidgetTextRenderer.Weight.MEDIUM,
                    textSizeSp = 11.2f * scale,
                    color = theme.secondaryTextColor,
                    maxWidthPx = contentWidthPx,
                    maxLines = 1
                )
            )

            // دکمه‌های سریع پایین ویجت
            val showActions = config.showActionButtons && !isCompactHeight
            views.setViewVisibility(R.id.widget_actions_row, if (showActions) View.VISIBLE else View.GONE)
            if (showActions) {
                val pillWidthPx = ((contentWidthPx / 2) - (16 * density).roundToInt()).coerceIn(120, 460)
                views.setInt(R.id.widget_btn_open_app_bg, "setColorFilter", theme.accentColor)
                views.setInt(R.id.widget_btn_open_app_bg, "setImageAlpha", 255)
                views.setImageViewBitmap(
                    R.id.widget_btn_open_app_label,
                    WidgetTextRenderer.renderTextBitmap(
                        context = context,
                        text = "شروع مطالعه",
                        font = config.font,
                        weight = WidgetTextRenderer.Weight.BOLD,
                        textSizeSp = 11.8f * scale,
                        color = theme.accentTextColor,
                        maxWidthPx = pillWidthPx,
                        maxLines = 1,
                        alignment = Layout.Alignment.ALIGN_CENTER
                    )
                )

                val secondLabel = if (snapshot.hasPendingTask) "تکمیل گام فعلی ✓" else "مشاهدهٔ برنامه"
                views.setInt(R.id.widget_btn_complete_step_bg, "setColorFilter", theme.secondaryBtnBgColor)
                views.setInt(R.id.widget_btn_complete_step_bg, "setImageAlpha", 220)
                views.setImageViewBitmap(
                    R.id.widget_btn_complete_step_label,
                    WidgetTextRenderer.renderTextBitmap(
                        context = context,
                        text = secondLabel,
                        font = config.font,
                        weight = WidgetTextRenderer.Weight.MEDIUM,
                        textSizeSp = 11.6f * scale,
                        color = theme.secondaryBtnTextColor,
                        maxWidthPx = pillWidthPx,
                        maxLines = 1,
                        alignment = Layout.Alignment.ALIGN_CENTER
                    )
                )
            }

            // کلیک روی بدنه یا دکمهٔ شروع مطالعه -> باز کردن اپلیکیشن
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPending = PendingIntent.getActivity(
                context,
                appWidgetId * 10 + 1,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_content_card, openAppPending)
            views.setOnClickPendingIntent(R.id.widget_btn_open_app, openAppPending)

            // کلیک روی آیکون بروزرسانی
            val refreshIntent = Intent(context, StudyWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_WIDGET
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                appWidgetId * 10 + 2,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_refresh, refreshPending)

            // کلیک روی آیکون چرخ‌دنده -> تنظیمات همین ویجت
            val configIntent = Intent(context, StudyWidgetConfigureActivity::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val configPending = PendingIntent.getActivity(
                context,
                appWidgetId * 10 + 3,
                configIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_settings, configPending)

            // کلیک روی دکمهٔ تکمیل گام فعال (یا باز کردن برنامه اگر کاری نمانده)
            val secondBtnPending = if (snapshot.hasPendingTask && snapshot.activeTaskId != null) {
                val completeIntent = Intent(context, StudyWidgetProvider::class.java).apply {
                    action = ACTION_COMPLETE_ACTIVE_TASK
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                    putExtra(EXTRA_TASK_ID, snapshot.activeTaskId)
                }
                PendingIntent.getBroadcast(
                    context,
                    appWidgetId * 10 + 4,
                    completeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            } else {
                openAppPending
            }
            views.setOnClickPendingIntent(R.id.widget_btn_complete_step, secondBtnPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
