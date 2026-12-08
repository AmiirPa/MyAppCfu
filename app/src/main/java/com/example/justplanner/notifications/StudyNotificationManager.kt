package com.example.justplanner.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.justplanner.JustPlannerActivity
import com.example.R
import com.example.justplanner.data.AppPreferencesState
import com.example.justplanner.data.AppPreferencesStore
import com.example.justplanner.data.MotivationLibrary
import com.example.justplanner.model.DailyStudyTask
import com.example.justplanner.util.JalaliCalendar
import com.example.justplanner.util.PersianUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.util.Calendar

data class InAppNotificationBanner(
    val title: String,
    val subtitle: String,
    val isBreak: Boolean,
    val taskId: String = ""
)

object StudyNotificationManager {
    const val CHANNEL_STUDY_ALERTS = "jp_study_alerts_v2"
    const val CHANNEL_ONGOING = "jp_study_ongoing_v2"
    const val CHANNEL_MOTIVATION = "jp_motivation_v2"

    const val ACTION_ALARM_FIRE = "com.example.justplanner.notifications.ACTION_ALARM_FIRE"
    const val ACTION_MARK_DONE = "com.example.justplanner.notifications.ACTION_MARK_DONE"
    const val ACTION_MARK_PARTIAL = "com.example.justplanner.notifications.ACTION_MARK_PARTIAL"
    const val ACTION_MARK_NOT_READ = "com.example.justplanner.notifications.ACTION_MARK_NOT_READ"
    const val ACTION_EXTEND_LESSON = "com.example.justplanner.notifications.ACTION_EXTEND_LESSON"
    const val ACTION_PAUSE_SCHEDULE = "com.example.justplanner.notifications.ACTION_PAUSE_SCHEDULE"
    const val ACTION_PLAY_CHIME = "com.example.justplanner.notifications.ACTION_PLAY_CHIME"

    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_SUBTITLE = "extra_subtitle"
    const val EXTRA_IS_BREAK = "extra_is_break"
    const val EXTRA_SCHEDULED_START_MIN = "extra_scheduled_start_min"
    const val EXTRA_SCHEDULED_DATE_KEY = "extra_scheduled_date_key"

    fun isQuietSleepHours(
        prefs: AppPreferencesState,
        minuteOfDay: Int = PersianUtils.currentMinutesOfDay()
    ): Boolean {
        val m = ((minuteOfDay % 1440) + 1440) % 1440
        val wakeMin = prefs.wakeHour.coerceIn(4, 11) * 60
        return if (prefs.sleepHour >= 24) {
            // Sleep starts at 00:30 AM until wakeHour
            m in 30 until wakeMin
        } else {
            val sleepStartMin = prefs.sleepHour.coerceIn(20, 23) * 60 + 30
            m >= sleepStartMin || m < wakeMin
        }
    }

    fun isTimeAllowedForNotification(prefs: AppPreferencesState, minuteOfDay: Int): Boolean {
        return !isQuietSleepHours(prefs, minuteOfDay)
    }

    private val _inAppBanner = MutableSharedFlow<InAppNotificationBanner>(extraBufferCapacity = 4)
    val inAppBanner: SharedFlow<InAppNotificationBanner> = _inAppBanner.asSharedFlow()

    private val _externalActionEvents = MutableSharedFlow<Pair<String, String>>(extraBufferCapacity = 8)
    val externalActionEvents: SharedFlow<Pair<String, String>> = _externalActionEvents.asSharedFlow()

    fun emitExternalAction(action: String, taskId: String) {
        _externalActionEvents.tryEmit(action to taskId)
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val studyChannel = NotificationChannel(
                CHANNEL_STUDY_ALERTS,
                "هشدارهای هوشمند مطالعه و استراحت",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "اعلان شروع و پایان پارت‌های مطالعه با فونت سفارشی و دکمه‌های سریع"
                enableVibration(true)
                setSound(null, null) // We play our own soothing harmonic StudyAudioEngine chime!
            }
            val ongoingChannel = NotificationChannel(
                CHANNEL_ONGOING,
                "اعلان ثابت برنامه امروز",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "نمایش دائمی درس فعلی و زمان باقی‌مانده در نوار اعلان"
                setSound(null, null)
            }
            val motivChannel = NotificationChannel(
                CHANNEL_MOTIVATION,
                "آیات، احادیث، اشعار و گزارش‌های هوشمند",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            nm.createNotificationChannels(listOf(studyChannel, ongoingChannel, motivChannel))
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.canScheduleExactAlarms()
        } else true
    }

    fun showStudyAlertNotification(
        context: Context,
        title: String,
        subtitle: String,
        taskId: String = "",
        isBreak: Boolean = false,
        statusLabel: String = "در حال مطالعه",
        statusColorInt: Int? = null,
        notificationId: Int = 2001,
        bypassQuietHours: Boolean = false
    ): Boolean {
        ensureChannels(context)
        val prefs = AppPreferencesStore(context).reloadFromDisk()

        if (!bypassQuietHours && isQuietSleepHours(prefs)) {
            return false
        }

        // ALWAYS fire soothing chime + in-app live heads-up banner so notifications work INSIDE the app too!
        StudyAudioEngine.playChime(isBreakSound = isBreak, volumeLevel = prefs.notifVolumeLevel, context = context)
        _inAppBanner.tryEmit(InAppNotificationBanner(title, subtitle, isBreak, taskId))

        if (!hasNotificationPermission(context)) return false

        val resolvedStatusColor = statusColorInt ?: if (isBreak) {
            prefs.doneColorHex.toInt()
        } else {
            prefs.partialColorHex.toInt()
        }
        val header = if (isBreak) {
            "زمان استراحت و ریکاوری ذهن • ${PersianUtils.currentTimePersian()}"
        } else {
            "یار فرهنگیان ۱۴۰۶ • ${PersianUtils.currentTimePersian()} • $statusLabel"
        }

        val renderedBitmap = CustomFontBitmapRenderer.renderNotificationBitmap(
            context = context,
            header = header,
            title = title,
            subtitle = if (prefs.notifShowDetails) subtitle else "برای ثبت وضعیت روی دکمه‌های زیر بزنید",
            statusLabel = statusLabel,
            statusColorInt = resolvedStatusColor,
            prefs = prefs
        )

        val openAppIntent = PendingIntent.getActivity(
            context, 100,
            Intent(context, JustPlannerActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val donePi = PendingIntent.getBroadcast(
            context, 101 + (notificationId % 50),
            Intent(context, StudyNotificationReceiver::class.java).apply {
                action = ACTION_MARK_DONE
                putExtra(EXTRA_TASK_ID, taskId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val partialPi = PendingIntent.getBroadcast(
            context, 201 + (notificationId % 50),
            Intent(context, StudyNotificationReceiver::class.java).apply {
                action = ACTION_MARK_PARTIAL
                putExtra(EXTRA_TASK_ID, taskId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notReadPi = PendingIntent.getBroadcast(
            context, 301 + (notificationId % 50),
            Intent(context, StudyNotificationReceiver::class.java).apply {
                action = ACTION_MARK_NOT_READ
                putExtra(EXTRA_TASK_ID, taskId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val doneBtnBmp = CustomFontBitmapRenderer.renderNotificationActionButton(
            context, "کامل خواندم ✓", prefs.doneColorHex.toInt(), android.graphics.Color.WHITE, prefs
        )
        val partialBtnBmp = CustomFontBitmapRenderer.renderNotificationActionButton(
            context, "ناقص خواندم", prefs.partialColorHex.toInt(), android.graphics.Color.WHITE, prefs
        )
        val notReadBtnBmp = CustomFontBitmapRenderer.renderNotificationActionButton(
            context, "نخواندم", prefs.notReadColorHex.toInt(), android.graphics.Color.WHITE, prefs
        )

        fun buildInteractiveRemoteViews(): RemoteViews =
            RemoteViews(context.packageName, R.layout.jp_notification_study_custom).apply {
                setImageViewBitmap(R.id.notif_rendered_body, renderedBitmap)
                setViewVisibility(R.id.notif_actions_row, android.view.View.VISIBLE)
                setImageViewBitmap(R.id.notif_btn_done, doneBtnBmp)
                setImageViewBitmap(R.id.notif_btn_extend, partialBtnBmp)
                setImageViewBitmap(R.id.notif_btn_pause, notReadBtnBmp)
                setOnClickPendingIntent(R.id.notif_btn_done, donePi)
                setOnClickPendingIntent(R.id.notif_btn_extend, partialPi)
                setOnClickPendingIntent(R.id.notif_btn_pause, notReadPi)
            }

        val collapsedView = buildInteractiveRemoteViews()
        val expandedView = buildInteractiveRemoteViews()

        val builder = NotificationCompat.Builder(context, CHANNEL_STUDY_ALERTS)
            .setSmallIcon(R.drawable.jp_ic_launcher_monochrome)
            .setContentTitle(PersianUtils.toPersianDigits(title))
            .setContentText(PersianUtils.toPersianDigits(subtitle))
            .setCustomContentView(collapsedView)
            .setCustomBigContentView(expandedView)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openAppIntent)
            .addAction(0, "کامل خواندم ✓", donePi)
            .addAction(0, "ناقص خواندم", partialPi)
            .addAction(0, "نخواندم", notReadPi)
            .setAutoCancel(!prefs.notifPersistentNag)
            .setOngoing(prefs.notifPersistentNag)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (_: SecurityException) {
            return false
        }
        return true
    }

    fun updateOngoingPinnedNotification(context: Context, prefs: AppPreferencesState) {
        ensureChannels(context)
        val nm = NotificationManagerCompat.from(context)
        if (!prefs.notifOngoingPinned || !hasNotificationPermission(context)) {
            nm.cancel(2099)
            return
        }
        val bmp = CustomFontBitmapRenderer.renderNotificationBitmap(
            context = context,
            header = "برنامه فعال امروز • ${JalaliCalendar.today().formattedShort}",
            title = prefs.widgetCurrentTaskTitle,
            subtitle = "${prefs.widgetCurrentTaskSlot} | ${prefs.widgetCurrentTaskMeta}",
            statusLabel = "امروز ${PersianUtils.toPersianDigits(prefs.widgetTodayLoggedMinutes)} دقیقه",
            statusColorInt = prefs.doneColorHex.toInt(),
            prefs = prefs
        )
        val rv = RemoteViews(context.packageName, R.layout.jp_notification_study_custom).apply {
            setImageViewBitmap(R.id.notif_rendered_body, bmp)
        }
        val openAppIntent = PendingIntent.getActivity(
            context, 199,
            Intent(context, JustPlannerActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, CHANNEL_ONGOING)
            .setSmallIcon(R.drawable.jp_ic_launcher_monochrome)
            .setContentTitle(PersianUtils.toPersianDigits(prefs.widgetCurrentTaskTitle))
            .setContentText(PersianUtils.toPersianDigits(prefs.widgetCurrentTaskSlot))
            .setCustomContentView(rv)
            .setCustomBigContentView(rv)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openAppIntent)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            nm.notify(2099, notif)
        } catch (_: SecurityException) {
            // Ignored when permission revoked
        }
    }

    fun showMotivationOrReportNotification(
        context: Context,
        customTitle: String? = null,
        customBody: String? = null,
        bypassQuietHours: Boolean = false
    ): Boolean {
        ensureChannels(context)
        val prefs = AppPreferencesStore(context).reloadFromDisk()
        if (!bypassQuietHours && isQuietSleepHours(prefs)) return false
        val item = MotivationLibrary.getItem(prefs.motivationFilter, prefs.motivationIndex)
        val title = customTitle ?: "${item.kind.persianLabel} • ${item.source}"
        val body = customBody ?: "${item.primaryText}\n${item.translationOrNote}"
        _inAppBanner.tryEmit(InAppNotificationBanner(title, body, false))
        if (!hasNotificationPermission(context)) return false

        val bmp = CustomFontBitmapRenderer.renderNotificationBitmap(
            context = context,
            header = "پیام امیدبخش یار فرهنگیان",
            title = title,
            subtitle = body,
            statusLabel = item.kind.persianLabel,
            statusColorInt = 0xFF0B8A78.toInt(),
            prefs = prefs
        )
        val rv = RemoteViews(context.packageName, R.layout.jp_notification_study_custom).apply {
            setImageViewBitmap(R.id.notif_rendered_body, bmp)
        }
        val openPi = PendingIntent.getActivity(
            context, 188,
            Intent(context, JustPlannerActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, CHANNEL_MOTIVATION)
            .setSmallIcon(R.drawable.jp_ic_launcher_monochrome)
            .setContentTitle(title)
            .setContentText(body)
            .setCustomContentView(rv)
            .setCustomBigContentView(rv)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setAutoCancel(true)
            .setContentIntent(openPi)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        try {
            NotificationManagerCompat.from(context).notify(2050, notif)
        } catch (_: SecurityException) {
            return false
        }
        return true
    }

    /**
     * Schedules exact alarms for today's upcoming tasks (Study start + Break start)
     * while strictly respecting sleep/quiet hours and cancelling any stale alarms.
     */
    fun scheduleAlarmsForTodayTasks(context: Context, tasks: List<DailyStudyTask>) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = AppPreferencesStore(context).reloadFromDisk()
        val todayKey = JalaliCalendar.today().dateKey
        val nowMs = System.currentTimeMillis()
        val canExact = canScheduleExactAlarms(context)

        // Cancel all previous alarm slots (0..19) first so removed/old tasks never fire later
        for (slotIdx in 0 until 20) {
            val cancelIntent = Intent(context, StudyNotificationReceiver::class.java).apply {
                action = ACTION_ALARM_FIRE
            }
            val cancelPi = PendingIntent.getBroadcast(
                context,
                4000 + slotIdx,
                cancelIntent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (cancelPi != null) {
                alarmManager.cancel(cancelPi)
                cancelPi.cancel()
            }
        }

        tasks.take(20).forEachIndexed { idx, task ->
            val isSleepTask = task.title.contains("خواب") || (task.category == "rest" && task.durationMinutes >= 120L)
            if (!task.notifyEnabled || task.completed || task.studyStatus == "done" || isSleepTask) {
                return@forEachIndexed
            }

            if (task.dateKey.isNotBlank() && task.dateKey != todayKey) {
                return@forEachIndexed
            }

            val range = PersianUtils.parseTimeSlotRangeMinutes(task.timeSlot) ?: return@forEachIndexed
            // Strictly forbid scheduling inside sleep / quiet hours (e.g., 22:30 - 05:00)
            if (!isTimeAllowedForNotification(prefs, range.first)) {
                return@forEachIndexed
            }

            val triggerCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, (range.first / 60).coerceIn(0, 23))
                set(Calendar.MINUTE, (range.first % 60).coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val triggerMs = triggerCal.timeInMillis
            if (triggerMs <= nowMs + 15_000L) return@forEachIndexed

            val reqCode = 4000 + idx
            val intent = Intent(context, StudyNotificationReceiver::class.java).apply {
                action = ACTION_ALARM_FIRE
                putExtra(EXTRA_TASK_ID, task.id)
                putExtra(EXTRA_TITLE, task.title)
                putExtra(
                    EXTRA_SUBTITLE,
                    buildString {
                        append(task.timeSlot)
                        if (task.testsTarget > 0) append(" | ${PersianUtils.toPersianDigits(task.testsTarget)} تست")
                        if (task.analysisMinutes > 0) append(" + ${PersianUtils.toPersianDigits(task.analysisMinutes)}د تحلیل")
                    }
                )
                putExtra(EXTRA_IS_BREAK, task.category == "rest")
                putExtra(EXTRA_SCHEDULED_START_MIN, range.first)
                putExtra(EXTRA_SCHEDULED_DATE_KEY, task.dateKey.ifBlank { todayKey })
            }
            val pi = PendingIntent.getBroadcast(
                context, reqCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            runCatching {
                if (canExact) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMs, pi)
                }
            }
        }
    }
}
