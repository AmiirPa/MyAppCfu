package ir.konkur.planner.notify

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ir.konkur.planner.R
import ir.konkur.planner.art.*
import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.data.Ev
import ir.konkur.planner.data.ShortText
import ir.konkur.planner.KonkurApp
import ir.konkur.engine.Fa
import kotlinx.coroutines.launch
import ir.konkur.planner.data.FocusState
import kotlin.math.min

object Notifications {
    // integration (MyAppCfu): every planner channel id carries the «kp_» prefix so it can never clash with the host app's
    const val CH_STUDY = "kp_v5_study"
    const val CH_BREAK = "kp_v5_break"
    const val CH_END = "kp_v5_end"
    const val CH_INFO = "kp_v3_info"
    const val CH_ONGOING = "kp_v3_ongoing"
    const val CH_ALARM = "kp_study_alarm"
    const val CH_FOCUS = "kp_focus"
    const val CH_NUDGE = "kp_nudge"
    const val CH_GENERAL = "kp_general"
    /** MyAppCfu 2026-12-22: the same alerts without heads-up (NotifPrefs.headsUp off) */
    const val CH_QUIET = "kp_quiet"

    /** v7: the status notification shares the block chain's id — one app notification on screen at a time */
    const val ID_ONGOING = 4300

    /**
     * v3 channels are silent on purpose: the app plays its own soft tones (MediaPlayer, per-sound volume) and its
     * own vibration pattern, so every tone / volume / pattern is changeable without recreating channels.
     */
    fun createChannels(ctx: Context) {
        if (Build.VERSION.SDK_INT < 26) return   // integration: host minSdk is 24; the planner itself only runs on 26+
        val nm = ctx.getSystemService(NotificationManager::class.java)
        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        fun silent(id: String, name: String, desc: String, imp: Int) = NotificationChannel(id, name, imp).apply {
            description = desc; setSound(null, null); enableVibration(false); lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        // MyAppCfu 2026-12-22: plain Persian names that say what each channel carries (the tones are the app's own, per type)
        val chans = listOf(
            silent(CH_STUDY, "شروع جلسه", "وقت شروع هر جلسه: نام درس، ساعت شروع، تایم جلسه و دکمه‌های «شروع / ۱۰ دقیقه بعد / رد کن»", NotificationManager.IMPORTANCE_HIGH),
            silent(CH_BREAK, "پایان جلسه", "وقتی جلسه تمام می‌شود: «کامل خوندم / نصفه / نخوندم» و جلسه‌ی بعدی", NotificationManager.IMPORTANCE_HIGH),
            silent(CH_END, "پایان آخرین جلسه‌ی روز", "ثبت آخرین جلسه‌ی امروز و اولین جلسه‌ی فردا", NotificationManager.IMPORTANCE_HIGH),
            silent(CH_INFO, "برنامه‌ی روز و یادآوری‌ها", "برنامه‌ی صبح، برنامه‌ی فردا، یادآوری قبل از جلسه، جلسه‌های ثبت‌نشده", NotificationManager.IMPORTANCE_DEFAULT),
            silent(CH_ONGOING, "جلسه‌ی در حال اجرا", "اعلان ثابت جلسه‌ی فعلی یا استراحت با زمان مانده؛ بی‌صدا", NotificationManager.IMPORTANCE_LOW),
            silent(CH_QUIET, "اعلان‌های بدون بالاآمدن", "وقتی «بالا آمدن روی صفحه» در تنظیمات اعلان خاموش است؛ صدای خود برنامه پخش می‌شود", NotificationManager.IMPORTANCE_DEFAULT),
            NotificationChannel(CH_ALARM, "زنگ تمام‌صفحه‌ی جلسه", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "فقط وقتی «زنگ قوی تمام‌صفحه» روشن است: صفحه‌ی زنگ با صدا و لرزش"
                enableVibration(true); vibrationPattern = longArrayOf(0, 600, 300, 600, 300, 900)
                setSound(alarmSound, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                setBypassDnd(true); lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(CH_FOCUS, "حالت تمرکز", NotificationManager.IMPORTANCE_LOW).apply { description = "زمان‌سنج جلسه وقتی حالت تمرکز روشن است" },
            NotificationChannel(CH_NUDGE, "هشدار حواس‌پرتی", NotificationManager.IMPORTANCE_HIGH).apply { description = "وقتی در جلسه‌ی مطالعه برنامه‌ی سرگرمی باز شود" },
            NotificationChannel(CH_GENERAL, "نتیجه‌ی کارهای خودت", NotificationManager.IMPORTANCE_DEFAULT).apply { description = "پیام کوتاه بعد از کاری که خودت از ویجت یا برنامه خواستی" }
        )
        chans.forEach { nm.createNotificationChannel(it) }
    }

    fun openAppIntent(ctx: Context, route: String? = null): PendingIntent {
        val i = ir.konkur.planner.PlannerEntry.intent(ctx).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP   // v13.1: onNewIntent when open
            route?.let { putExtra("route", it) }
        }
        return PendingIntent.getActivity(ctx, route?.hashCode() ?: 0, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    fun canPost(ctx: Context) = NotificationManagerCompat.from(ctx).areNotificationsEnabled()
    /** v7: every id is the one chain notification; a secondary id only removes it while that id is what it shows */
    fun cancel(ctx: Context, id: Int) {
        val chain = BlockNotifs.CHAIN_ID
        if (id != chain) {
            val origin = runCatching { ctx.getSystemService(NotificationManager::class.java).activeNotifications.firstOrNull { it.id == chain }?.notification?.extras?.getInt(EXTRA_ORIGIN, chain) }.getOrNull()
            if (origin != id) return
        }
        gate.forget(chain); shown = null; CountdownTick.stop(); NotificationManagerCompat.from(ctx).cancel(chain)
    }
    fun canUseFullScreen(ctx: Context): Boolean =
        if (Build.VERSION.SDK_INT >= 34) ctx.getSystemService(NotificationManager::class.java).canUseFullScreenIntent() else true

    /* ---------------- styled content ---------------- */

    /** v9 row 56: [icon] = "done" | "partial" | "missed" → colored status glyph on the button */
    class Btn(val label: String, val color: Int, val intent: PendingIntent, val icon: String? = null)
    class Chrono(val targetWallMs: Long, val countDown: Boolean)
    /** v6: heads-up view built by the last [views] call (two-line body) */
    @Volatile private var headsUp: RemoteViews? = null

    /** style for a notification type: type → all notifications → default */
    fun style(a: AppPrefs, type: String): ArtStyle = (a.styles["n:$type"] ?: ArtStyle()).over(a.styles["n:all"] ?: ArtStyle())

    /** approximate notification-shade background for the current system theme */
    fun shadeBg(ctx: Context): Int = if (shadeDark(ctx)) 0xFF1F2024.toInt() else 0xFFFFFFFF.toInt()
    private fun shadeDark(ctx: Context) = (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    private class Painter(val ctx: Context, val look: Look, val family: String) {
        val dp = ctx.resources.displayMetrics.density
        val maxW: Int = ((ctx.resources.configuration.screenWidthDp - 76).coerceAtLeast(200) * dp).toInt()
        val measurer = AndroidGfx(ctx, Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888), family)

        fun line(text: String, sizeDp: Float, weight: Int, color: Int, heightDp: Float, maxWidth: Int = maxW): Bitmap {
            val sz = sizeDp * look.scale * dp
            val w = min(measurer.measure(text, sz, weight) + 4 * dp, maxWidth.toFloat()).toInt().coerceAtLeast(8)
            val h = (heightDp * look.scale.coerceAtMost(1.25f) * dp).toInt()
            val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val g = AndroidGfx(ctx, b, family)
            g.text(text, 0f, (h - sz * 1.25f) / 2, w.toFloat(), sz, color, weight, look.align, 0.6f)
            return b
        }

        /** greedy word wrap into at most [max] lines that fit [maxW] */
        fun wrap(text: String, sizeDp: Float, weight: Int, max: Int): List<String> {
            val sz = sizeDp * look.scale * dp
            val out = mutableListOf<String>(); var cur = ""
            for (w in text.split(' ', '\n')) {
                if (w.isEmpty()) continue
                val t = if (cur.isEmpty()) w else "$cur $w"
                if (measurer.measure(t, sz, weight) <= maxW - 4 * dp || cur.isEmpty()) cur = t else { out += cur; cur = w }
            }
            if (cur.isNotEmpty()) out += cur
            return if (out.size <= max) out else out.take(max - 1) + out.drop(max - 1).joinToString(" ")
        }

        fun pill(label: String, color: Int, wPx: Int): Bitmap {
            val h = (38 * dp).toInt()
            val b = Bitmap.createBitmap(wPx.coerceAtLeast(40), h, Bitmap.Config.ARGB_8888)
            NotifArt.drawPill(AndroidGfx(ctx, b, family), label, color, if (Col.lum(color) > 0.72f) 0xFF15171F.toInt() else Col.WHITE, NotifArt.BTN * dp, dp)
            return b
        }
    }

    private fun gravity(a: Align) = when (a) { Align.RIGHT -> Gravity.RIGHT; Align.CENTER -> Gravity.CENTER_HORIZONTAL; Align.LEFT -> Gravity.LEFT } or Gravity.CENTER_VERTICAL

    /** extra rich content: facts line («۱۲ صفحه · ۲۰ تست · تحلیل ۱۰ دقیقه») and elapsed / total minutes for the time bar */
    class Rich(val facts: String = "", val elapsedMin: Int = -1, val totalMin: Int = 0, val buttons2: List<Btn> = emptyList())

    /**
     * v5: collapsed + expanded custom views made of real TextViews (per-font layouts, text colours from the shade's
     * notification text styles so light / dark shades both read well). No bitmaps: v4 drew every line and button as a
     * full-width bitmap, which made the notification parcel exceed the binder limit on some phones — the post failed
     * silently («اعلان آزمایشی کاری نمی‌کند»). Buttons are small shape drawables tinted per button.
     */
    fun views(ctx: Context, type: String, title: String, body: String, buttons: List<Btn>, chrono: Chrono?, rich: Rich? = null): Pair<RemoteViews, RemoteViews> {
        val a = FocusState.app(ctx)
        val st = style(a, type)
        val (a1, _) = ir.konkur.planner.ui.theme.accentArgb(ctx, a)
        val fontId = when (st.font) { null, "app", "custom" -> a.appFont; else -> st.font }
        val f = ir.konkur.planner.widget.W4Res.font(fontId)
        val scale = (st.fontScale ?: 1f).coerceIn(0.75f, 1.5f)
        val hidden = st.hidden ?: emptySet()
        fun on(k: String) = k !in hidden
        // v7: absolute RIGHT (not START): the shade may resolve START as left when the phone language is English
        val g = when (st.align) { "center" -> Gravity.CENTER_HORIZONTAL; "left" -> Gravity.LEFT; else -> Gravity.RIGHT } or Gravity.CENTER_VERTICAL
        val pkg = ctx.packageName
        // v6: the shade inflates custom views with a restricted context, so TextView ignores @font there (system font).
        // The title alone is drawn in the chosen font as a small alpha mask tinted with the shade's own primary text
        // colour (readable on light and dark / Samsung shades); the body stays real text. Off = all system font.
        val family = when (st.font) { null, "app" -> if (a.customFontPath != null) "custom" else a.appFont; else -> st.font }
        if (family == "custom") ir.konkur.planner.art.Fonts.customPath = a.customFontPath
        val titleBitmap = (st.bitmapText ?: false) && Build.VERSION.SDK_INT >= 31  // v7: real right-aligned TextViews by default (bitmap lines were drawn at their own width and landed left on Samsung heads-up)
        // content width of a decorated custom view: screen minus the side margins and the small-icon column (≈ 96dp)
        val wPx = (ctx.resources.displayMetrics.widthPixels - ir.konkur.planner.widget.W4Text.dpPx(ctx, 96f)).coerceAtLeast(200)
        // v6: a chosen text colour is kept only when it reads on the real shade (light / dark); else it is adjusted
        val userTc: Int? = st.textColor?.let { Col.readable(it, shadeBg(ctx)) }
        // v7: every line is one line (title, body, facts); nothing wraps to two lines
        fun fill(rv: RemoteViews, big: Boolean, bodyLines: Int = 1) {
            rv.setTextViewText(R.id.n_title, rtl(ShortText.clean(title)))
            rv.setTextViewTextSize(R.id.n_title, TypedValue.COMPLEX_UNIT_SP, (if (big) 15f else 14f) * scale)
            rv.setInt(R.id.n_title, "setGravity", g)
            userTc?.let { rv.setTextColor(R.id.n_title, it) }
            if (titleBitmap) runCatching {
                val tf = ir.konkur.planner.widget.W4Text.typeface(ctx, family, st.weight ?: 0, true)
                val bmp = ir.konkur.planner.widget.W4Text.draw(ctx, ShortText.clean(title), ir.konkur.planner.widget.W4Text.px(ctx, (if (big) 15f else 14f) * scale),
                    tf, ir.konkur.planner.widget.W4Text.Mode.TIGHT, wPx, 1, g, shrinkTo = 0.8f)
                if (bmp != null) {
                    rv.setViewVisibility(R.id.n_title, View.GONE); rv.setViewVisibility(R.id.n_title_img, View.VISIBLE)
                    rv.setImageViewBitmap(R.id.n_title_img, bmp)
                    rv.setContentDescription(R.id.n_title_img, ShortText.clean(title))
                    val tc = userTc
                    if (tc != null) rv.setInt(R.id.n_title_img, "setColorFilter", tc)
                    else rv.setColorAttr(R.id.n_title_img, "setColorFilter", android.R.attr.textColorPrimary)
                    rv.setViewLayoutHeight(R.id.n_title_img, bmp.height.toFloat(), TypedValue.COMPLEX_UNIT_PX)
                }
            }
            val b = if (on("detail")) ShortText.clean(body) else ""
            if (b.isBlank()) rv.setViewVisibility(R.id.n_body, View.GONE) else {
                rv.setTextViewText(R.id.n_body, rtl(b)); rv.setInt(R.id.n_body, "setGravity", g)
                rv.setTextViewTextSize(R.id.n_body, TypedValue.COMPLEX_UNIT_SP, (if (big) 13f else 12.5f) * scale)
                userTc?.let { rv.setTextColor(R.id.n_body, Col.a(it, 0.8f)) }
                // v6: the body in the chosen font too (small alpha mask, shade's secondary text colour); shrinks instead of «…»
                if (titleBitmap) runCatching {
                    val tf = ir.konkur.planner.widget.W4Text.typeface(ctx, family, st.weight ?: 0, false)
                    val bmp = ir.konkur.planner.widget.W4Text.draw(ctx, b, ir.konkur.planner.widget.W4Text.px(ctx, (if (big) 13f else 12.5f) * scale),
                        tf, ir.konkur.planner.widget.W4Text.Mode.FULL, wPx, bodyLines, g, shrinkTo = 0.78f)
                    if (bmp != null) {
                        rv.setViewVisibility(R.id.n_body, View.GONE); rv.setViewVisibility(R.id.n_body_img, View.VISIBLE)
                        rv.setImageViewBitmap(R.id.n_body_img, bmp)
                        rv.setContentDescription(R.id.n_body_img, b)
                        val tc = userTc
                        if (tc != null) rv.setInt(R.id.n_body_img, "setColorFilter", Col.a(tc, 0.85f))
                        else rv.setColorAttr(R.id.n_body_img, "setColorFilter", android.R.attr.textColorSecondary)
                        rv.setViewLayoutHeight(R.id.n_body_img, bmp.height.toFloat(), TypedValue.COMPLEX_UNIT_PX)
                    }
                }
            }
            if (chrono != null && on("timer") && !(chrono.countDown && chrono.targetWallMs <= System.currentTimeMillis()) && !ChronoPick.live() && chrono.countDown) {
                // v9.2: Persian digits → plain minute text (the shade draws a Chronometer with Latin digits)
                rv.setViewVisibility(R.id.n_count, View.VISIBLE)
                rv.setTextViewText(R.id.n_count, CountdownText.format(chrono.targetWallMs - System.currentTimeMillis()))
                if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(R.id.n_count, "setTextColor", Col.readable(a1, 0xFFFFFFFF.toInt()), Col.readable(a1, 0xFF1F2024.toInt()))
                else rv.setTextColor(R.id.n_count, Col.readable(a1, shadeBg(ctx)))
            } else if (chrono != null && on("timer") && ChronoPick.live() && !(chrono.countDown && chrono.targetWallMs <= System.currentTimeMillis())) {
                val cid = ChronoPick.pick(R.id.n_chrono, R.id.n_chrono_lat)
                rv.setViewVisibility(cid, View.VISIBLE)
                val base = SystemClock.elapsedRealtime() + (chrono.targetWallMs - System.currentTimeMillis())
                rv.setChronometer(cid, base, null, true)
                if (Build.VERSION.SDK_INT >= 24) rv.setChronometerCountDown(cid, chrono.countDown)
                // v7: a verified light / dark pair the shade re-resolves itself when the phone switches mode
                if (Build.VERSION.SDK_INT >= 31) rv.setColorInt(cid, "setTextColor", Col.readable(a1, 0xFFFFFFFF.toInt()), Col.readable(a1, 0xFF1F2024.toInt()))
                else rv.setTextColor(cid, Col.readable(a1, shadeBg(ctx)))
            }
            val r = rich
            if (r != null && r.elapsedMin >= 0 && r.totalMin > 0 && on("progress")) {
                rv.setProgressBar(R.id.n_prog, 1000, (r.elapsedMin * 1000 / r.totalMin).coerceIn(0, 1000), false)
                if (Build.VERSION.SDK_INT >= 31) rv.setColorStateList(R.id.n_prog, "setProgressTintList", android.content.res.ColorStateList.valueOf(a1))
                rv.setTextViewText(R.id.n_prog_txt, RLM + "${Fa.duration(r.elapsedMin)} گذشته · ${Fa.duration((r.totalMin - r.elapsedMin).coerceAtLeast(0))} مانده")
            } else rv.setViewVisibility(R.id.n_prog_row, View.GONE)
        }
        val small = RemoteViews(pkg, ir.konkur.planner.widget.W4Res.NSMALL[f]); fill(small, false)
        // heads-up: the same small layout with a two-line body (nothing cut with «…»)
        headsUp = RemoteViews(pkg, ir.konkur.planner.widget.W4Res.NSMALL[f]).also { fill(it, false, 1) }
        val big = RemoteViews(pkg, ir.konkur.planner.widget.W4Res.NBIG[f]); fill(big, true)
        val facts = rich?.facts.orEmpty()
        if (facts.isNotBlank() && on("facts")) {
            big.setViewVisibility(R.id.n_facts, View.VISIBLE); big.setTextViewText(R.id.n_facts, rtl(facts)); big.setInt(R.id.n_facts, "setGravity", g)
        }
        // v7: ONE button style for every notification — max 3 pills in one row, labels drawn in the app font (bitmap
        // alpha mask) and tinted with a verified light / dark pair that the shade re-resolves when the phone switches mode.
        // No system action row (it used the phone's own font next to app-font pills: two styles, six buttons).
        fun addButtons(container: Int, list: List<Btn>) {
            big.removeAllViews(container)
            if (list.isEmpty()) { big.setViewVisibility(container, View.GONE); return }
            big.setViewVisibility(container, View.VISIBLE)
            val n = list.size.coerceAtMost(3)
            val cell = (wPx / n - ir.konkur.planner.widget.W4Text.dpPx(ctx, 18f)).coerceAtLeast(60)
            val tf = ir.konkur.planner.widget.W4Text.typeface(ctx, if (family == "custom") "vazirmatn" else family, 1, true)
            list.take(3).forEach { b ->
                val v = RemoteViews(pkg, ir.konkur.planner.widget.W4Res.BTN[f])
                val (bgDay, bgNight) = NotifTokens.buttonBg(a1)
                val (fgDay, fgNight) = NotifTokens.buttonFg(bgDay, bgNight)
                if (Build.VERSION.SDK_INT >= 31) v.setColorInt(R.id.n_bg, "setColorFilter", bgDay, bgNight)
                else v.setInt(R.id.n_bg, "setColorFilter", if (shadeDark(ctx)) bgNight else bgDay)
                val label = rtl(ShortText.clean(b.label))
                val bmp = if (Build.VERSION.SDK_INT >= 31) runCatching {
                    ir.konkur.planner.widget.W4Text.draw(ctx, label, ir.konkur.planner.widget.W4Text.px(ctx, 13.5f), tf, ir.konkur.planner.widget.W4Text.Mode.FIT, cell, 1, Gravity.CENTER_HORIZONTAL)
                }.getOrNull() else null
                if (bmp != null) {
                    v.setViewVisibility(R.id.n_text, View.GONE); v.setViewVisibility(R.id.n_text_img, View.VISIBLE)
                    v.setImageViewBitmap(R.id.n_text_img, bmp); v.setContentDescription(R.id.n_text_img, label)
                    v.setColorInt(R.id.n_text_img, "setColorFilter", fgDay, fgNight)
                } else {
                    v.setTextViewText(R.id.n_text, label)
                    v.setTextColor(R.id.n_text, if (shadeDark(ctx)) fgNight else fgDay)
                }
                v.setOnClickPendingIntent(R.id.n_root, b.intent)
                big.addView(container, v)
            }
        }
        big.removeAllViews(R.id.n_buttons2); big.setViewVisibility(R.id.n_buttons2, View.GONE)
        if (on("buttons")) addButtons(R.id.n_buttons, buttons) else big.setViewVisibility(R.id.n_buttons, View.GONE)
        return small to big
    }

    /** v7: posts nothing when the same content is already on screen (tap-safety — see [PostGate]) */
    val gate = PostGate()
    const val EXTRA_SIG = "ir.konkur.sig"
    const val EXTRA_ORIGIN = "ir.konkur.origin"

    private fun shownSignature(ctx: Context, id: Int): String? = runCatching {
        ctx.getSystemService(NotificationManager::class.java).activeNotifications.firstOrNull { it.id == id }?.notification?.extras?.getString(EXTRA_SIG)
    }.getOrNull()
    fun shownType(ctx: Context, id: Int): String? = runCatching {
        ctx.getSystemService(NotificationManager::class.java).activeNotifications.firstOrNull { it.id == id }?.notification?.extras?.getString(EXTRA_TYPE)
    }.getOrNull()

    const val GROUP = "ir.konkur.planner.all"
    /** v7 status-bar icons (white on transparent, filled): book = study, cup = break, arrow+book = review, sun, moon, shield */
    /** MyAppCfu 2026-12-22 (the user: «آیکون‌ها بی‌ربطه», a cup on a study session): the status-bar icon is always the app's mark;
     *  what the card is about is the large icon (the subject's own glyph, or a clear break / review / test glyph) */
    @Suppress("UNUSED_PARAMETER")
    fun statusIcon(c: NotifCard): Int = R.drawable.ic_stat_app
    fun statusIcon(k: NotifCard.Kind): Int = when (k) {
        NotifCard.Kind.BREAK -> R.drawable.ic_stat_break
        NotifCard.Kind.INFO -> R.drawable.ic_stat_review
        NotifCard.Kind.WAKE -> R.drawable.ic_stat_wake
        NotifCard.Kind.BED, NotifCard.Kind.LIGHTS_OUT -> R.drawable.ic_stat_bed
        NotifCard.Kind.FOCUS -> R.drawable.ic_stat_shield
        else -> R.drawable.ic_stat_study
    }
    /** the font notifications are drawn in: «مثل برنامه» = the app's own Persian font; else the font chosen in «تنظیمات اعلان» */
    fun familyFor(ctx: Context, a: AppPrefs, np: NotifPrefs): String? = when (np.font) {
        "app", "" -> ir.konkur.planner.bridge.PlannerSync.hostFontId(ctx) ?: ir.konkur.planner.art.TypoResolve.notifFa(a.typo, FontPick.family(a))
        else -> np.font
    }

    /** the app's own launcher icon as a bitmap (large icon «آیکون برنامه») */
    fun appIcon(ctx: Context): Bitmap? {
        val d = ctx.packageManager.getApplicationIcon(ctx.applicationInfo)
        val px = (48 * ctx.resources.displayMetrics.density).toInt()
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        d.setBounds(0, 0, px, px); d.draw(android.graphics.Canvas(bmp))
        return bmp
    }

    /** MyAppCfu 2026-12-22: «بالا آمدن روی صفحه» off → the same alert on the quiet channel (the app's own tone still plays) */
    fun channelFor(ctx: Context, channel: String): String =
        if (!NotifPrefsStore.get(ctx).headsUp && channel in setOf(CH_STUDY, CH_BREAK, CH_END, CH_INFO)) CH_QUIET else channel

    fun styleFor(a: AppPrefs, type: String): String = a.v7.notifStyleByType[type] ?: a.v7.notifStyle

    /** builds the notification for one card (custom graphical views, or the plain fallback) */
    fun build(ctx: Context, card: NotifCard, channel: String, route: String?, resolve: (NotifCard.Act) -> PendingIntent?,
              ongoing: Boolean, fullScreen: PendingIntent?, deleteIntent: PendingIntent?, timeoutAfterMs: Long?, custom: Boolean,
              quiet: Boolean = false): Notification {
        val a = FocusState.app(ctx)
        // v13: the notification accent is the SUBJECT colour (same as the widget dot, the focus ring and the Today list)
        ir.konkur.planner.ui.theme.SubjectColors.overrides = a.subjectColors
        val np = NotifPrefsStore.get(ctx)
        val appAccent = ir.konkur.planner.ui.theme.accentArgb(ctx, a).first
        val accent = if (np.color == "app") appAccent else card.subject?.takeIf { it != "break" }?.let { ir.konkur.planner.ui.theme.subjectArgb(it) } ?: appAccent
        val type = card.kind.type
        val b = NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(statusIcon(card))
            // v7: every app notification is in ONE group and the study chain uses ONE id → one icon in the status bar
            .setGroup(GROUP).setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
            .setContentTitle(rtl(ShortText.clean(card.headline)))
            .setContentIntent(openAppIntent(ctx, route))
            .setAutoCancel(!ongoing).setOngoing(ongoing)
            // v7: alert (sound / heads-up) once per state; a re-post of the same chain never peeks again
            .setOnlyAlertOnce(ongoing || quiet)
            .setColor(accent)
            .setCategory(if (channel == CH_ALARM) NotificationCompat.CATEGORY_ALARM else if (ongoing) NotificationCompat.CATEGORY_PROGRESS else NotificationCompat.CATEGORY_REMINDER)
            .setPriority(if (ongoing) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setDefaults(0)
        // v12: ONE builder for every notification type (start, running, end, next / idle, break, info, wake / bed,
        // reminders): title = the action, line 1 = subject + short task (ellipsized) with the clock range kept whole,
        // details only in the expanded view, standard addAction buttons (never clipped).
        //  - «فونت اعلان و ویجت» = a font (default: like the app): DecoratedCustomViewStyle with bitmap lines in that
        //    font ([NotifFace]; collapsed ≤ 48dp, no buttons inside);
        //  - «فونت گوشی»: the plain standard template (BigTextStyle) in the system font.
        // v15.1 (H widened): every notification = a short title + ONE line + the time line ([NotifTidy]); no stats, no sleep maths
        val tidy = NotifTidy.card(card.copy(meta = ShortText.clean(card.meta)))
        // MyAppCfu 2026-12-22: the body is kept WHOLE (it was split at its first «،» / «از صفحه…» and the rest dropped —
        // «متن دو تیکه میشه»); it wraps in the expanded card instead
        val lines0 = NotifLines.Lines(tidy.headline, tidy.meta.ifBlank { card.next.orEmpty() }, null, emptyList())
        // v13: session start = an action title «وقت … — درس …» and ONE body line (clock range · pages · questions)
        val cfg = ctx.resources.configuration
        // MyAppCfu 2026-12-11: a session card ([SessionCard]) is always what / when · status (+ the live countdown), whatever its state
        val session = card.what != null
        val lines = if (session) SessionCard.lines(card) else
            (if (card.kind == NotifCard.Kind.START) SessionText.start(lines0, SessionText.narrow(cfg.screenWidthDp, cfg.fontScale)) else lines0).copy(details = emptyList())
        // MyAppCfu (the user 16:37 «۱۳ دقیقه مانده» at 8 minutes left; 16:42 «۵ دقیقه مانده» at 3): no minute number written into
        // the text any more — it froze between re-posts. The countdown is the system's own Chronometer (exact, counts by
        // itself), named by the status words before it («تا پایان» / «تا شروع»).
        val countdown = card.countdownTo?.takeIf { it > System.currentTimeMillis() + 1_000L }
        val left: String? = null
        b.setContentTitle(rtl(ShortText.clean(lines.title)))
        // v15.1 (D): the name alone (the range is the sub text / its own big-text line), kind words dropped
        b.setContentText(rtl(NotifStd.shortName(ShortText.clean(lines.name))))
        val sub = listOfNotNull(lines.range, left).joinToString("، ")
        // v14: the notification's own Persian / Arabic font and colours («مثل ویجت» when not set) — [ir.konkur.planner.art.TypoResolve]
        // one look: inside the app the app's own font (FontPick.family returns it first), not the planner's «فونت و رنگ متن»
        val family = familyFor(ctx, a, np)
        NotifFace.typo = NotifFace.TypoNow(ir.konkur.planner.art.TypoResolve.notifFaColor(a.typo),
            runCatching { ir.konkur.planner.art.Fonts.get(ctx, ir.konkur.planner.art.TypoResolve.notifAr(a.typo, FontPick.verse(a)), 0) }.getOrNull(),
            ir.konkur.planner.art.TypoResolve.notifArColor(a.typo).takeIf { a.typo.nArColor != null || a.typo.wArColor != null })
        // MyAppCfu 2026-12-22: [custom] false = the plain system template (the retry after a failed custom post was the same
        // custom card before); a session card is drawn as its separate parts ([NotifLayoutViews]) in the chosen layout
        // MyAppCfu 2026-12-22: the default layout is the user's chosen mock ([NotifCardViews]) for EVERY card type — header with
        // the icon, title, lesson, three cells, «بعدی», coloured buttons inside the card. Below Android 12 it fills the whole
        // notification (no system header / buttons); from 12 the system frames it. The other presets keep [NotifLayoutViews].
        val cardLayout = np.layout == NotifPrefs.Layout.FOUR_PART
        var ownButtons = false
        val faced = custom && family != null && runCatching {
            if (cardLayout) {
                val v = NotifCardViews.views(ctx, card.copy(meta = tidy.meta.ifBlank { card.meta }), family, FontPick.weight(a), np, accent, resolve)
                if (Build.VERSION.SDK_INT >= 31) b.setStyle(NotificationCompat.DecoratedCustomViewStyle())
                b.setCustomContentView(v.small).setCustomBigContentView(v.big).setCustomHeadsUpContentView(v.headsUp)
                ownButtons = true
            } else {
            val (small, big) = if (session) NotifLayoutViews.views(ctx, card, family, FontPick.weight(a), np, accent)
                else NotifFace.views(ctx, tidy, family, FontPick.scale(a) * np.scale(), FontPick.weight(a), listOfNotNull(left), lines, countdown?.takeIf { np.countdown })
            b.setStyle(NotificationCompat.DecoratedCustomViewStyle())
            b.setCustomContentView(small).setCustomBigContentView(big).setCustomHeadsUpContentView(small)
            }
        }.onFailure { e -> android.util.Log.e("Notif", "custom view failed", e); lastError = "view:" + e.javaClass.simpleName }.isSuccess
        if (!faced && session) {
            // the phone-font fallback: the same parts, each on its own line — title = what; start · length · end; status; next
            b.setContentText(rtl(lines.name))
            val big = (listOf(lines.name) + lines.details).filter { it.isNotBlank() }.joinToString("\n") { rtl(ShortText.clean(it)) }
            b.setStyle(NotificationCompat.BigTextStyle().setBigContentTitle(rtl(ShortText.clean(lines.title))).bigText(big))
        } else if (!faced) {
            if (sub.isNotBlank()) b.setSubText(rtl(sub))
            val big = (listOfNotNull(lines.name.takeIf { it.isNotBlank() }, lines.range) + lines.details).joinToString("\n") { rtl(ShortText.clean(it)) }
            b.setStyle(NotificationCompat.BigTextStyle().setBigContentTitle(rtl(ShortText.clean(lines.title))).bigText(big))
            card.progress?.let { b.setProgress(1000, (it * 1000).toInt().coerceIn(0, 1000), false) }
        }
        // standard action buttons: the system lays them out (never clipped); no icon (Android 7+ draws text-only buttons)
        // v13: [primary | neutral | stop] from RIGHT to left whatever the system direction; green «شروع», red «توقف»
        val sysRtl = android.content.res.Resources.getSystem().configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
        val acts = when (np.buttons) { "none" -> emptyList(); "primary" -> card.actions.filter { it.primary }.take(1); else -> card.actions.take(3) }
        // the card layout draws its own buttons; below Android 12 the system never shows these (the custom views replace the
        // template) but watches / car screens still get them; from 12 they would be drawn twice → none
        if (!(ownButtons && Build.VERSION.SDK_INT >= 31)) ActionOrder.addOrder(acts, sysRtl).forEach { act ->
            resolve(act)?.let { pi ->
                val t = android.text.SpannableString(rtl(ActionOrder.label(act)))
                ActionOrder.color(act)?.let { c -> t.setSpan(android.text.style.ForegroundColorSpan(c), 0, t.length, android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE) }
                b.addAction(0, t, pi)
            }
        }
        // the ongoing session is a foreground-service notification: colourize it with the subject colour where allowed
        // MyAppCfu 2026-12-22: no colorized background — the custom text is tinted for the normal shade and must stay readable
        // v9 row 57: colored large icon (static — the shade cannot animate it); the small status-bar icon above stays a
        // one-colour silhouette (Android draws it as a mask)
        if (!ownButtons) when (np.icon) {
            "none" -> {}
            "app" -> runCatching { appIcon(ctx) }.getOrNull()?.let { b.setLargeIcon(it) }
            else -> runCatching { NotifRender.largeIcon(ctx, card, accent = if (np.color == "app") appAccent else null) }.getOrNull()?.let { b.setLargeIcon(it) }
        }
        // lock screen: «نام درس پنهان» → the public version says only that a study session is on, with its times
        if (np.lockScreen == "hide" && session) {
            b.setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            b.setPublicVersion(NotificationCompat.Builder(ctx, channel).setSmallIcon(R.drawable.ic_stat_app).setColor(accent)
                .setContentTitle(rtl("جلسه‌ی مطالعه")).setContentText(rtl(lines.name)).build())
        }
        // v9.2: the header's time / Chronometer is formatted by the system with the phone's (Latin) digits → only
        // «اعداد انگلیسی» shows it; «اعداد فارسی» hides the header time entirely (the minute countdown is in the card)
        // MyAppCfu: the custom view carries its own Chronometer beside the status; the header one only for the phone-font card
        if (countdown != null && !faced && np.countdown) { b.setWhen(countdown); b.setShowWhen(true); b.setUsesChronometer(true); b.setChronometerCountDown(true) }
        else { b.setShowWhen(false); b.setUsesChronometer(false) }
        b.addExtras(android.os.Bundle().apply { putString(EXTRA_TYPE, type); putString(EXTRA_SIG, card.signature())
            card.blockId?.let { putLong(EXTRA_BLOCK, it) }; card.whenRange?.let { putString(EXTRA_WHEN, it) } })
        if (fullScreen != null && !quiet) b.setFullScreenIntent(fullScreen, true)
        if (deleteIntent != null) b.setDeleteIntent(deleteIntent)
        if (timeoutAfterMs != null && timeoutAfterMs > 0 && !ongoing) b.setTimeoutAfter(timeoutAfterMs)
        return b.build()
    }

    /** v7: the one way to post — one card, at most 3 actions, re-posted only when what the user sees changes */
    @Suppress("MissingPermission")
    fun postCard(ctx: Context, id: Int, card: NotifCard, channel: String, route: String?, resolve: (NotifCard.Act) -> PendingIntent?,
                 ongoing: Boolean = false, fullScreen: PendingIntent? = null, deleteIntent: PendingIntent? = null,
                 timeoutAfterMs: Long? = null, force: Boolean = false): Boolean {
        if (!canPost(ctx)) { lastError = "اجازه‌ی اعلان خاموش است"; return false }
        val a = FocusState.app(ctx)
        if (!typeEnabled(a, card.kind.type)) return false
        // v7 ONE notification: every post goes to the chain id; a day summary / quote / report never covers a block alert
        val origin = id
        val id = BlockNotifs.CHAIN_ID
        if (!OnePolicy.mayReplace(origin, id, shownType(ctx, id), card.kind)) return true
        val sig = card.signature()
        // v13.1 (the user: «فقط تکراری و بی‌فایده»): a summary / info card with the same text as one already posted today is
        // not posted again; session alerts (before / start / end / break), wake / bed and the ongoing card are never deduped
        if (!force && fullScreen == null && !NotifStore.mayPost(ctx, card)) return true
        if (!force && fullScreen == null && !gate.shouldPost(id, sig, shownSignature(ctx, id) == sig)) return true
        gate.forget(id); gate.shouldPost(id, sig, false)
        val nm = NotificationManagerCompat.from(ctx)
        val ch = if (fullScreen != null) channel else channelFor(ctx, channel)
        fun mk(custom: Boolean) = build(ctx, card, ch, route, resolve, ongoing, fullScreen, deleteIntent, timeoutAfterMs, custom).also { it.extras.putInt(EXTRA_ORIGIN, origin) }
        val ok = runCatching { nm.notify(id, mk(true)); true }.getOrElse { e ->
            android.util.Log.e("Notif", "custom post failed", e); false
        } || runCatching { nm.notify(id, mk(false)); true }.getOrElse { e -> lastError = e.javaClass.simpleName; false }
        if (ok) {
            lastError = null; ir.konkur.planner.widget.Widgets.scope.launch { KonkurApp.repo.event(Ev.NOTIF_SHOWN, null, id, "system", card.kind.type) }
            track(ctx, card, channel, route, resolve, ongoing, deleteIntent, timeoutAfterMs, origin)
        }
        return ok
    }

    /** v9.2: what the chain notification shows now, so the minute tick / a digit-setting change can re-post it */
    private class Shown(val card: NotifCard, val channel: String, val route: String?, val resolve: (NotifCard.Act) -> PendingIntent?,
                        val ongoing: Boolean, val deleteIntent: PendingIntent?, val timeoutAt: Long?, val origin: Int)
    @Volatile private var shown: Shown? = null
    /** true while a card is recorded for [repostShown] (this process posted what is on screen) */
    fun tracking(): Boolean = shown != null

    /** records the card now on screen and starts / stops the Persian-digit minute tick for it */
    fun track(ctx: Context, card: NotifCard, channel: String, route: String?, resolve: (NotifCard.Act) -> PendingIntent?, ongoing: Boolean,
              deleteIntent: PendingIntent?, timeoutAfterMs: Long?, origin: Int = BlockNotifs.CHAIN_ID) {
        shown = Shown(card, channel, route, resolve, ongoing, deleteIntent, timeoutAfterMs?.takeIf { it > 0 }?.let { System.currentTimeMillis() + it }, origin)
        // MyAppCfu 2026-12-22: the countdown is drawn in Persian digits ([NotifCardViews.leftValue], whole minutes) → re-drawn at
        // each minute boundary while it runs; «اعداد انگلیسی» keeps the live Chronometer and needs no tick
        val np = NotifPrefsStore.get(ctx)
        val target = NotifLayoutViews.countdown(card, np)
        if (target != null && !ChronoPick.live()) CountdownTick.arm(ctx, target) else CountdownTick.stop()
    }

    /**
     * v9.2: re-builds the card that is on screen now (silently: no sound, no heads-up, no full-screen) — the minute
     * countdown and a change of «اعداد». False when the chain shows something else (or nothing).
     */
    @Suppress("MissingPermission")
    fun repostShown(ctx: Context): Boolean {
        val s = shown ?: return false
        val id = BlockNotifs.CHAIN_ID
        if (shownSignature(ctx, id) != s.card.signature()) return false
        val left = s.timeoutAt?.let { it - System.currentTimeMillis() }
        if (left != null && left <= 0) return false
        val nm = NotificationManagerCompat.from(ctx)
        fun mk(custom: Boolean) = build(ctx, s.card, s.channel, s.route, s.resolve, s.ongoing, null, s.deleteIntent, left, custom, quiet = true).also { it.extras.putInt(EXTRA_ORIGIN, s.origin) }
        return runCatching { nm.notify(id, mk(true)); true }.getOrElse { runCatching { nm.notify(id, mk(false)); true }.getOrDefault(false) }
    }

    /**
     * v9.2: «اعداد فارسی / اعداد انگلیسی» changed → the notification follows at once: the card on screen is re-posted
     * (minute text ⇄ live Chronometer, header time hidden ⇄ shown), else the ongoing card is rebuilt.
     */
    suspend fun onDigitsChanged(ctx: Context) {
        CountdownTick.stop()
        if (repostShown(ctx)) return
        runCatching { Ongoing.update(ctx, force = true) }
    }

    private fun kindOf(type: String) = NotifCard.Kind.entries.firstOrNull { it.type == type } ?: NotifCard.Kind.INFO

    /** legacy entry point (day summaries, reports, quotes, pause …): converted to a card */
    fun post(ctx: Context, id: Int, type: String, channel: String, title: String, body: String, route: String?,
             buttons: List<Btn> = emptyList(), chrono: Chrono? = null, ongoing: Boolean = false,
             fullScreen: PendingIntent? = null, deleteIntent: PendingIntent? = null, plainText: String = body, rich: Rich? = null,
             icon: String? = null, subject: String? = null): Boolean {
        val acts = buttons.take(3).mapIndexed { i, b -> NotifCard.Act(b.label, "legacy$i", i == 0, b.icon) }
        val card = NotifCard(kindOf(type), NotifWork.words(ShortText.clean(title).lines().first()), NotifWork.words(ShortText.clean(body).lines().firstOrNull().orEmpty()),
            progress = rich?.takeIf { it.elapsedMin >= 0 && it.totalMin > 0 }?.let { it.elapsedMin.toFloat() / it.totalMin },
            countdownTo = chrono?.takeIf { it.countDown }?.targetWallMs, actions = acts, icon = icon, subject = subject)
        return postCard(ctx, id, card, channel, route, { act -> buttons.getOrNull(act.what.removePrefix("legacy").toIntOrNull() ?: -1)?.intent },
            ongoing, fullScreen, deleteIntent)
    }

    const val EXTRA_TYPE = "ir.konkur.type"
    /** MyAppCfu: the session a chain card is about, and the range it showed — to drop / refresh it when the plan changes */
    const val EXTRA_BLOCK = "ir.konkur.block"
    const val EXTRA_WHEN = "ir.konkur.when"

    /**
     * MyAppCfu: after every re-arm (a re-plan, an edit, a log in the app, a time change): the session card on screen is
     * removed when its session was deleted or already logged, and rebuilt when its time moved — never a stale card of a
     * session that no longer exists or shows another time.
     */
    suspend fun reconcileShown(ctx: Context) {
        val sbn = runCatching { ctx.getSystemService(NotificationManager::class.java).activeNotifications.firstOrNull { it.id == BlockNotifs.CHAIN_ID } }.getOrNull() ?: return
        val ex = sbn.notification.extras
        val bid = ex.getLong(EXTRA_BLOCK, -1L).takeIf { it >= 0 } ?: return
        val shownWhen = ex.getString(EXTRA_WHEN) ?: return   // a break / next card (no range of its own) is refreshed by its own flow
        val b = KonkurApp.repo.db.blocks().byId(bid)
        val stale = b == null || b.status != ir.konkur.planner.data.BlockStatus.PENDING ||
            BlockNotifs.sessionCard(bid)?.whenRange?.let { it != shownWhen } == true
        if (!stale) return
        cancel(ctx, BlockNotifs.CHAIN_ID)
        runCatching { Ongoing.update(ctx, force = true) }
    }
    @Volatile var lastError: String? = null

    /** v7: U+200F RIGHT-TO-LEFT MARK — makes the system text layout resolve every line RTL (right-aligned) even when
     *  the phone language is English; applied to every title / body / big text / action label of every notification. */
    const val RLM = "\u200F"
    /** v7: « · » right next to a Persian digit reads as a zero (۰) — only there it becomes a Persian comma;
     *  elsewhere the dot stays, so the end-of-block line is exactly «وقت این جلسه تموم شد · خوندی؟» */
    private val DOT_BY_DIGIT = Regex("(?<=[0-9۰-۹]) · | · (?=[0-9۰-۹])")
    /** v9 (the user 2026-12-03): in Vazirmatn the middle dot looks like a Persian zero «۰» everywhere, not only next to a
     *  digit → every « · » / « • » separator of a notification becomes a Persian comma */
    private val ANY_DOT = Regex("\\s*[·•]\\s*")
    fun sep(s: String) = s.replace(DOT_BY_DIGIT, "، ").replace(ANY_DOT, "، ").replace("،،", "،")
    fun rtl(s: CharSequence?): String { val t = sep(Fa.digits((s ?: "").toString())); return if (t.isEmpty() || t.startsWith(RLM)) t else RLM + t.replace("\n", "\n" + RLM) }

    /** each notification type can be switched off in «شخصی‌سازی اعلان‌ها» */
    fun typeEnabled(a: AppPrefs, type: String): Boolean = "n:off:$type" !in a.flags

    /** v2-compatible simple notification (now styled). */
    fun show(ctx: Context, id: Int, title: String, text: String, channel: String = CH_INFO, route: String? = null,
             actions: List<NotificationCompat.Action> = emptyList(), fullScreen: PendingIntent? = null) {
        post(ctx, id, "review", if (channel == CH_GENERAL || channel == CH_NUDGE) channel else CH_INFO, title, text, route, fullScreen = fullScreen)
        Sounds.alert(ctx, "other")
    }
}

/**
 * v7 «one notification at a time»: the app owns exactly one notification id (the study chain). A secondary post (day
 * summary, quote, report, backlog, focus summary) never covers a block alert that is waiting for a tap or the running
 * block; wake / bedtime may (no block runs then). Pure, unit-tested in OneChainTest.
 */
object OnePolicy {
    val BLOCK_TYPES = setOf("before", "study", "ongoing", "end", "pause")
    fun mayReplace(originId: Int, chainId: Int, shownType: String?, kind: NotifCard.Kind): Boolean {
        if (originId == chainId) return true
        if (kind == NotifCard.Kind.WAKE || kind == NotifCard.Kind.BED || kind == NotifCard.Kind.LIGHTS_OUT) return shownType == null || shownType !in setOf("study", "end", "ongoing")
        return shownType == null || shownType !in BLOCK_TYPES
    }
}

/** v7 design tokens for notification buttons: a light / dark pair each, text ≥ 4.5:1 on its pill */
object NotifTokens {
    fun buttonBg(accent: Int): Pair<Int, Int> {
        val day = Col.mix(accent or (0xFF shl 24), 0xFF000000.toInt(), 0.12f)
        val night = Col.mix(accent or (0xFF shl 24), 0xFFFFFFFF.toInt(), 0.35f)
        return day to night
    }
    fun buttonFg(bgDay: Int, bgNight: Int): Pair<Int, Int> =
        Col.readable(0xFFFFFFFF.toInt(), bgDay) to Col.readable(0xFF15171F.toInt(), bgNight)
}

/** Soft tones and vibration, each with its own volume; respects silent / vibrate ringer modes. */
object Sounds {
    private var player: MediaPlayer? = null

    val TONES = listOf("tone_study" to "ماریمبای بالارونده", "tone_break" to "شیشه‌ی آرام", "tone_end" to "ناقوس نرم", "tone_soft" to "دو نت کوتاه",
        // v13: new short generated tones (ffmpeg, OGG Vorbis); the four v12 tones stay selectable
        "chime_bell" to "زنگوله‌ی نرم", "chime_rise" to "سه نت شاد", "chime_drop" to "قطره", "chime_crystal" to "کریستال", "none" to "بی‌صدا")
    val VIBRATIONS = listOf("none" to "بدون لرزش", "short" to "کوتاه", "double" to "دوتایی", "wave" to "موجی", "heartbeat" to "ضربان", "long" to "بلند")

    fun pattern(id: String): LongArray? = when (id) {
        "short" -> longArrayOf(0, 120); "double" -> longArrayOf(0, 110, 110, 110); "wave" -> longArrayOf(0, 60, 80, 120, 80, 180)
        "heartbeat" -> longArrayOf(0, 90, 120, 160, 500, 90, 120, 160); "long" -> longArrayOf(0, 500, 200, 500); else -> null
    }

    private fun res(ctx: Context, name: String): Int = when (name) {
        "tone_study" -> R.raw.tone_study; "tone_break" -> R.raw.tone_break; "tone_end" -> R.raw.tone_end; "tone_soft" -> R.raw.tone_soft
        "chime_bell" -> R.raw.chime_bell; "chime_rise" -> R.raw.chime_rise; "chime_drop" -> R.raw.chime_drop; "chime_crystal" -> R.raw.chime_crystal; else -> 0
    }

    /** kind: study | break | end | other */
    fun alert(ctx: Context, kind: String, a: AppPrefs = FocusState.app(ctx)) {
        // MyAppCfu 2026-12-22: per type «صدا / فقط لرزش / بی‌صدا» from «تنظیمات اعلان»
        val mode = runCatching { NotifPrefsStore.get(ctx).alertMode(kind) }.getOrDefault("sound")
        if (mode == "silent") return
        if (mode == "vibrate") { vibrate(ctx, a.vibration.takeIf { it != "none" } ?: "double"); return }
        val (tone, vol) = when (kind) {
            "study" -> a.soundStudy to a.volStudy; "break" -> a.soundBreak to a.volBreak; "end" -> a.soundEnd to a.volEnd
            else -> a.soundOther to a.volOther
        }
        val am = ctx.getSystemService(AudioManager::class.java)
        val ringer = am.ringerMode
        val alarmStream = a.soundStream == "alarm"
        if (a.softSound && (ringer == AudioManager.RINGER_MODE_NORMAL || alarmStream)) play(ctx, tone, vol, alarmStream)
        if (a.softVibrate && ringer != AudioManager.RINGER_MODE_SILENT) vibrate(ctx, a.vibration)
    }

    fun play(ctx: Context, tone: String, volume: Int, alarmStream: Boolean = false) {
        val r = res(ctx, tone); if (r == 0 || volume <= 0) return
        runCatching {
            player?.release()
            val attrs = AudioAttributes.Builder()
                .setUsage(if (alarmStream) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            val afd = ctx.resources.openRawResourceFd(r)
            player = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length); afd.close()
                val v = (volume / 100f).let { it * it }      // perceptual curve
                setVolume(v, v)
                setOnCompletionListener { it.release(); if (player === it) player = null }
                prepare(); start()
            }
        }
    }

    fun vibrate(ctx: Context, id: String) {
        val p = pattern(id) ?: return
        val v = ctx.getSystemService(Vibrator::class.java) ?: return
        runCatching { v.vibrate(VibrationEffect.createWaveform(p, -1)) }
    }
}

/** v13.1: one copy per day of each summary / info text (content hash per day, [NotifDedupe]) */
object NotifStore {
    fun mayPost(ctx: Context, card: NotifCard, day: Long = java.time.LocalDate.now().toEpochDay()): Boolean = runCatching {
        if (card.kind !in NotifDedupe.DEDUPED) return true
        val sp = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp("notif_dedupe"), Context.MODE_PRIVATE)
        val k = "d$day"
        val seen = sp.getStringSet(k, emptySet()).orEmpty()
        if (!NotifDedupe.decide(card, seen)) return false
        val e = sp.edit(); sp.all.keys.filter { it != k }.forEach { e.remove(it) }
        e.putStringSet(k, seen + NotifDedupe.key(card)).apply()
        true
    }.getOrDefault(true)
}
