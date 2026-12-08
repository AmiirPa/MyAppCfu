package com.example.justplanner.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.widget.WidgetProviders
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StudyNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val taskId = intent.getStringExtra(StudyNotificationManager.EXTRA_TASK_ID).orEmpty()
        val store = AppPreferencesStore(context)

        when (action) {
            StudyNotificationManager.ACTION_ALARM_FIRE -> {
                val prefs = store.reloadFromDisk()
                if (StudyNotificationManager.isQuietSleepHours(prefs)) {
                    return
                }
                val scheduledDate = intent.getStringExtra(StudyNotificationManager.EXTRA_SCHEDULED_DATE_KEY).orEmpty()
                val todayDate = com.example.justplanner.util.JalaliCalendar.today().dateKey
                if (scheduledDate.isNotBlank() && scheduledDate != todayDate) {
                    return
                }
                val scheduledStartMin = intent.getIntExtra(StudyNotificationManager.EXTRA_SCHEDULED_START_MIN, -1)
                if (scheduledStartMin >= 0) {
                    val nowMin = com.example.justplanner.util.PersianUtils.currentMinutesOfDay()
                    // Drop alarms delayed by Android Doze (>25 min late) or fired too early
                    if ((nowMin - scheduledStartMin) > 25 || (scheduledStartMin - nowMin) > 10) {
                        return
                    }
                }
                if (taskId.isNotBlank() && store.getLocalTaskStatusOverride(taskId) == "done") {
                    return
                }

                val title = intent.getStringExtra(StudyNotificationManager.EXTRA_TITLE) ?: "زمان شروع مطالعه"
                val subtitle = intent.getStringExtra(StudyNotificationManager.EXTRA_SUBTITLE) ?: "پارت برنامه‌ریزی‌شده شما شروع شد"
                val isBreak = intent.getBooleanExtra(StudyNotificationManager.EXTRA_IS_BREAK, false)
                StudyNotificationManager.showStudyAlertNotification(
                    context = context,
                    title = title,
                    subtitle = subtitle,
                    taskId = taskId,
                    isBreak = isBreak,
                    statusLabel = if (isBreak) "استراحت" else "نوبت مطالعه",
                    notificationId = 2100 + (taskId.hashCode() and 0x3F)
                )
            }

            StudyNotificationManager.ACTION_MARK_DONE -> {
                if (taskId.isNotBlank()) store.setLocalTaskStatusOverride(taskId, "done")
                store.enqueuePendingNotificationStatus(taskId, "done")
                store.update {
                    it.copy(
                        widgetTodayCompletedTasks = (it.widgetTodayCompletedTasks + 1).coerceAtMost(20),
                        widgetTodayLoggedMinutes = it.widgetTodayLoggedMinutes + 40
                    )
                }
                if (taskId.isNotBlank()) {
                    val pendingResult = goAsync()
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                        runCatching {
                            com.example.justplanner.data.StudyRepository(context).updateTaskStatusAndMeta(taskId = taskId, studyStatus = "done")
                        }
                        pendingResult.finish()
                    }
                }
                NotificationManagerCompat.from(context).cancelAll()
                StudyNotificationManager.emitExternalAction(action, taskId)
                WidgetProviders.refreshAllWidgets(context)
            }

            StudyNotificationManager.ACTION_MARK_PARTIAL -> {
                if (taskId.isNotBlank()) store.setLocalTaskStatusOverride(taskId, "partial")
                store.enqueuePendingNotificationStatus(taskId, "partial")
                store.update {
                    it.copy(widgetTodayLoggedMinutes = it.widgetTodayLoggedMinutes + 20)
                }
                if (taskId.isNotBlank()) {
                    val pendingResult = goAsync()
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                        runCatching {
                            com.example.justplanner.data.StudyRepository(context).updateTaskStatusAndMeta(taskId = taskId, studyStatus = "partial")
                        }
                        pendingResult.finish()
                    }
                }
                NotificationManagerCompat.from(context).cancelAll()
                StudyNotificationManager.emitExternalAction(action, taskId)
                WidgetProviders.refreshAllWidgets(context)
            }

            StudyNotificationManager.ACTION_MARK_NOT_READ -> {
                if (taskId.isNotBlank()) store.setLocalTaskStatusOverride(taskId, "not_read")
                store.enqueuePendingNotificationStatus(taskId, "not_read")
                if (taskId.isNotBlank()) {
                    val pendingResult = goAsync()
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                        runCatching {
                            com.example.justplanner.data.StudyRepository(context).updateTaskStatusAndMeta(taskId = taskId, studyStatus = "not_read")
                        }
                        pendingResult.finish()
                    }
                }
                NotificationManagerCompat.from(context).cancelAll()
                StudyNotificationManager.emitExternalAction(action, taskId)
                WidgetProviders.refreshAllWidgets(context)
            }

            StudyNotificationManager.ACTION_EXTEND_LESSON -> {
                store.update {
                    it.copy(totalPausedMinutesToday = it.totalPausedMinutesToday + 15)
                }
                StudyNotificationManager.emitExternalAction(action, taskId)
                StudyNotificationManager.showStudyAlertNotification(
                    context = context,
                    title = "۱۵ دقیقه به درس فعلی اضافه شد",
                    subtitle = "بقیه برنامه امروز خودکار ۱۵ دقیقه جابجا شد — بدون استرس ادامه بده!",
                    taskId = taskId,
                    isBreak = false,
                    statusLabel = "ناقص (در حال ادامه)",
                    notificationId = 2002
                )
                WidgetProviders.refreshAllWidgets(context)
            }

            StudyNotificationManager.ACTION_PAUSE_SCHEDULE -> {
                store.update {
                    it.copy(
                        totalPausedMinutesToday = it.totalPausedMinutesToday + 30,
                        pausedUntilEpochMs = System.currentTimeMillis() + 30 * 60_000L
                    )
                }
                StudyNotificationManager.emitExternalAction(action, taskId)
                StudyNotificationManager.showStudyAlertNotification(
                    context = context,
                    title = "برنامه ۳۰ دقیقه متوقف شد",
                    subtitle = "خیالت راحت؛ کارهای باقی‌مانده ۳۰ دقیقه جلو رفتند تا وقتی برگشتی ادامه دهی.",
                    taskId = taskId,
                    isBreak = true,
                    statusLabel = "توقف موقت ۳۰د",
                    notificationId = 2003
                )
                WidgetProviders.refreshAllWidgets(context)
            }

            Intent.ACTION_BOOT_COMPLETED -> {
                val prefs = store.reloadFromDisk()
                StudyNotificationManager.updateOngoingPinnedNotification(context, prefs)
                WidgetProviders.refreshAllWidgets(context)
            }
        }
    }
}
