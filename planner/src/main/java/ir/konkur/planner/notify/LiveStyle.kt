package ir.konkur.planner.notify

import android.app.Notification
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings

/**
 * v13 Android 16 Live Updates, applied on top of the NotificationCompat notification ([LiveSpec] holds the pure plan).
 * SDK ≥ 36: the platform Notification.ProgressStyle (segments coloured by subject, points at the breaks, the progress =
 * minutes studied) plus setRequestPromotedOngoing / setShortCriticalText, by reflection — the offline SDK is android-34
 * and the cached androidx core has no NotificationCompat.ProgressStyle. Any failure keeps the normal notification.
 * Below 36 the notification is returned unchanged (ongoing + chronometer + progress bar, the extras are ignored).
 * NOT device-verified (no Android 16 / One UI 8 device here).
 */
object LiveStyle {
    fun apply(ctx: Context, n: Notification, p: LiveSpec.Plan, color: Int? = null): Notification {
        if (Build.VERSION.SDK_INT < 36) return n
        return runCatching {
            val b = Notification.Builder.recoverBuilder(ctx, n)
            val ps = Class.forName("android.app.Notification\$ProgressStyle")
            val seg = Class.forName("android.app.Notification\$ProgressStyle\$Segment")
            val pt = Class.forName("android.app.Notification\$ProgressStyle\$Point")
            val style = ps.getConstructor().newInstance()
            val segs = p.segments.map { s -> seg.getConstructor(Int::class.javaPrimitiveType).newInstance(s.minutes).also { seg.getMethod("setColor", Int::class.javaPrimitiveType).invoke(it, s.color) } }
            ps.getMethod("setProgressSegments", java.util.List::class.java).invoke(style, segs)
            if (p.points.isNotEmpty()) {
                val pts = p.points.map { q -> pt.getConstructor(Int::class.javaPrimitiveType).newInstance(q.atMinute).also { pt.getMethod("setColor", Int::class.javaPrimitiveType).invoke(it, q.color) } }
                ps.getMethod("setProgressPoints", java.util.List::class.java).invoke(style, pts)
            }
            ps.getMethod("setProgress", Int::class.javaPrimitiveType).invoke(style, p.progressMin)
            runCatching { ps.getMethod("setStyledByProgress", Boolean::class.javaPrimitiveType).invoke(style, true) }
            // v13.1 (the user: a grey square thumb in the bar): a small round tracker in the subject colour instead of the default
            runCatching {
                val d = (8 * ctx.resources.displayMetrics.density).toInt().coerceAtLeast(12)
                val bmp = android.graphics.Bitmap.createBitmap(d, d, android.graphics.Bitmap.Config.ARGB_8888)
                android.graphics.Canvas(bmp).drawCircle(d / 2f, d / 2f, d / 2f, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { this.color = color ?: p.segments.first().color })
                ps.getMethod("setProgressTrackerIcon", android.graphics.drawable.Icon::class.java).invoke(style, android.graphics.drawable.Icon.createWithBitmap(bmp))
            }
            b.setStyle(style as Notification.Style)
            runCatching { Notification.Builder::class.java.getMethod("setRequestPromotedOngoing", Boolean::class.javaPrimitiveType).invoke(b, p.promoted) }
            // MyAppCfu: a blank short text = the chip shows the live countdown (setUsesChronometer) instead of a frozen minute
            if (p.shortText.isNotBlank()) runCatching { Notification.Builder::class.java.getMethod("setShortCriticalText", CharSequence::class.java).invoke(b, p.shortText) }
            if (color == null) b.setColorized(false)
            b.build()
        }.getOrElse { e -> android.util.Log.w("LiveStyle", "progress style", e); n }
    }

    /** Android 16: whether the user still allows promoted (Live Update) notifications for the app; null = unknown / older */
    fun canPromote(ctx: Context): Boolean? = if (Build.VERSION.SDK_INT < 36) null else runCatching {
        val nm = ctx.getSystemService(android.app.NotificationManager::class.java)
        nm.javaClass.getMethod("canPostPromotedNotifications").invoke(nm) as Boolean
    }.getOrNull()

    /** the system screen where Live Updates are switched on again (falls back to the app's notification settings) */
    fun settingsIntent(ctx: Context): Intent {
        val promo = Intent("android.settings.MANAGE_APP_PROMOTED_NOTIFICATIONS").putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
        return if (promo.resolveActivity(ctx.packageManager) != null) promo.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        else Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}


/**
 * v13 the Live Update as an ADDITIONAL notification (its own id and silent channel): the standard chain notification stays
 * exactly as it is (app font, colours, actions) whatever «اعلان زنده‌ی جلسه» / «جزیره‌ی پویا» are set to. Posted only on
 * Android 16+ (where the system can promote it to the status-bar chip / Now Bar / lock screen); cancelled at the end of the
 * session, on a break, pause or log, and when the toggle is switched off.
 */
object LiveNotif {
    const val ID = 7742
    const val CH = "kp_live_update"

    /** v13.1: posted under [id] — the session's own (chain) id, so there is ONE session notification, promoted when supported */
    fun post(ctx: Context, card: NotifCard, p: LiveSpec.Plan, actions: List<Pair<String, android.app.PendingIntent?>>, open: android.app.PendingIntent?,
             id: Int = ID, color: Int? = null): Boolean {
        if (Build.VERSION.SDK_INT < 36) return false
        return runCatching {
            val nm = ctx.getSystemService(android.app.NotificationManager::class.java)
            nm.createNotificationChannel(android.app.NotificationChannel(CH, "اعلان زنده‌ی جلسه", android.app.NotificationManager.IMPORTANCE_LOW).apply {
                description = "زمان مانده‌ی جلسه در نوار وضعیت و صفحه‌ی قفل (اندروید ۱۶)"; setSound(null, null); enableVibration(false); setShowBadge(false)
            })
            val lines = NotifLines.of(NotifTidy.card(card))   // v15.1 (H): the same tidy pass as every notification
            val b = androidx.core.app.NotificationCompat.Builder(ctx, CH)
                .setSmallIcon(ir.konkur.planner.R.drawable.ic_stat_study)
                // MyAppCfu 2026-12-11 (the user 16:42: «۵ دقیقه مانده» at 3 minutes left — the per-minute re-post came late): the same
                // order as every session card — title = what, text = when · status — and the system's own countdown (exact,
                // counts by itself, also in the status-bar chip) instead of a minute number written into the title
                .setContentTitle(SessionLines.rtl(card.what ?: SessionLines.runningTitle(p.endAt - System.currentTimeMillis())))
                .setContentText(SessionLines.rtl(if (card.what != null) SessionCard.line(card) else listOfNotNull(lines.range?.let { SessionText.clean(it) }, NotifStd.shortName(SessionText.split(lines.name).first))
                    .filter { it.isNotBlank() }.joinToString(" · ")))
                .setOngoing(true).setOnlyAlertOnce(true).setSilent(true)
                .setCategory(androidx.core.app.NotificationCompat.CATEGORY_PROGRESS)
                .setVisibility(androidx.core.app.NotificationCompat.VISIBILITY_PUBLIC)
                .setWhen(p.endAt).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
                .setProgress(p.segments.first().minutes, p.progressMin, false)
                .addExtras(android.os.Bundle().apply { putBoolean(LiveSpec.EXTRA_REQUEST_PROMOTED, p.promoted); if (card.what == null) putCharSequence(LiveSpec.EXTRA_SHORT_TEXT, p.shortText) })
            if (open != null) b.setContentIntent(open)
            actions.forEach { (label, pi) -> if (pi != null) b.addAction(0, SessionLines.rtl(label), pi) }
            // v13.1 (One UI ignores span colours on actions): a colorized ongoing card in the subject colour, darkened until white
            // text on it reaches 4.5:1 — the actions get the coloured background
            color?.let { c -> b.setColorized(true).setColor(ir.konkur.planner.island.Island.onWhite(c)) }
            if (!nm.areNotificationsEnabled()) return false
            nm.notify(id, LiveStyle.apply(ctx, b.build(), p, color))
            true
        }.onFailure { android.util.Log.w("LiveNotif", "post", it) }.getOrDefault(false)
    }

    fun cancel(ctx: Context) { runCatching { ctx.getSystemService(android.app.NotificationManager::class.java).cancel(ID) } }
}
