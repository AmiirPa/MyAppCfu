package ir.konkur.planner.notify

import android.app.AlarmManager
import android.app.KeyguardManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.konkur.engine.Fa
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.Soldier
import ir.konkur.planner.ui.theme.KonkurTheme
import ir.konkur.planner.widget.Widgets
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.random.Random

/** v7: wake alarm (setAlarmClock, full-screen over the lock screen) and bedtime notifications. Settings in SharedPreferences. */
object WakeBed {
    private const val SP = "wakebed"
    const val ID_WAKE = NotifIds.WAKE
    const val ID_BED = NotifIds.BED          // one notification for the bedtime chain (prep → lights-out replaces it)
    private const val RC_WAKE = 470_000_001
    private const val RC_PREP = 470_000_002
    private const val RC_OUT = 470_000_003
    private const val RC_REPEAT = 470_000_004

    fun settings(ctx: Context): WakePlan.Settings {
        val sp = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(SP), Context.MODE_PRIVATE)
        return WakePlan.Settings(sp.getBoolean("wakeOn", true), sp.getString("wakeMode", WakePlan.CALM)!!,
            sp.getBoolean("bedOn", true), sp.getString("bedMode", WakePlan.CALM)!!, sp.getInt("bedOffset", 30), sp.getInt("snooze", 5))
    }
    fun save(ctx: Context, s: WakePlan.Settings) {
        ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(SP), Context.MODE_PRIVATE).edit().putBoolean("wakeOn", s.wakeOn).putString("wakeMode", s.wakeMode)
            .putBoolean("bedOn", s.bedOn).putString("bedMode", s.bedMode).putInt("bedOffset", s.bedOffset).putInt("snooze", s.snoozeMinutes).apply()
        schedule(ctx)
    }

    private fun idx(d: LocalDate) = Fa.WEEK.indexOf(d.dayOfWeek) + 1
    fun wakeMinute(ctx: Context, d: LocalDate): Int {
        val a = ir.konkur.planner.data.FocusState.app(ctx)
        return if (a.soldier.enabled) Soldier.day(a.soldier, idx(d)).wake else 7 * 60
    }
    fun sleepMinute(ctx: Context, d: LocalDate): Int {
        val a = ir.konkur.planner.data.FocusState.app(ctx)
        return if (a.soldier.enabled) Soldier.day(a.soldier, idx(d)).sleep else 23 * 60
    }

    private fun pi(ctx: Context, rc: Int, kind: String): PendingIntent =
        PendingIntent.getBroadcast(ctx, rc, Intent(ctx, WakeBedReceiver::class.java).setAction("ir.konkur.planner.WAKEBED_$kind").putExtra("kind", kind),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    private fun ms(t: LocalDateTime) = t.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    /** re-arms the next wake / bedtime fires; called from rescheduleAll (boot, time change, plan change, 15-min worker) */
    fun schedule(ctx: Context) {
        val am = ctx.getSystemService(AlarmManager::class.java) ?: return
        listOf(RC_WAKE to "wake", RC_PREP to "prep", RC_OUT to "out").forEach { (rc, k) -> am.cancel(pi(ctx, rc, k)) }
        val s = settings(ctx)
        for (f in WakePlan.next(LocalDateTime.now(), s, { wakeMinute(ctx, it) }, { sleepMinute(ctx, it) })) {
            val (rc, k) = when (f.kind) { WakePlan.Kind.WAKE -> RC_WAKE to "wake"; WakePlan.Kind.BED_PREP -> RC_PREP to "prep"; WakePlan.Kind.LIGHTS_OUT -> RC_OUT to "out" }
            val p = pi(ctx, rc, k)
            runCatching {
                // the wake alarm is a real alarm clock: never deferred by Doze, shown in the status bar
                if (f.kind == WakePlan.Kind.WAKE && AlarmScheduler.canExact(ctx)) am.setAlarmClock(AlarmManager.AlarmClockInfo(ms(f.at), WakeActivity.pending(ctx)), p)
                else if (AlarmScheduler.canExact(ctx)) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms(f.at), p)
                else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms(f.at), p)
            }.onFailure { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms(f.at), p) }
        }
    }

    fun snooze(ctx: Context, minutes: Int) {
        val am = ctx.getSystemService(AlarmManager::class.java) ?: return
        val at = System.currentTimeMillis() + minutes * 60_000L
        // integration fix: without the exact-alarm permission (Android 12+, SCHEDULE_EXACT_ALARM not granted) setAlarmClock
        // throws and the snooze was silently lost; fall back to a 1-minute window
        val p = pi(ctx, RC_REPEAT, "wake")
        runCatching {
            if (AlarmScheduler.canExact(ctx)) am.setAlarmClock(AlarmManager.AlarmClockInfo(at, WakeActivity.pending(ctx)), p)
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        }.onFailure { runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p) } }
    }

    fun line(ctx: Context, key: String, pool: List<String>): String {
        val sp = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(SP), Context.MODE_PRIVATE)
        val used = sp.getStringSet("used_$key", emptySet())!!.mapNotNull { it.toIntOrNull() }.toSet()
        val (i, nu) = WakePlan.pick(pool.size, used) { Random.nextInt(it) }
        sp.edit().putStringSet("used_$key", nu.map { it.toString() }.toSet()).apply()
        return pool[i]
    }

    /** posts the wake notification with the full-screen intent (Android 14: only when the full-screen permission is granted) */
    fun ringWake(ctx: Context) {
        val full = WakeActivity.pending(ctx)
        // v10: the wake card also says what the day starts with, and when
        val first = runCatching { kotlinx.coroutines.runBlocking {
            val repo = KonkurApp.repo; val today = repo.today()
            repo.db.blocks().range(today, today).filter { it.status == ir.konkur.planner.data.BlockStatus.PENDING }.minByOrNull { it.start }
                ?.let { ir.konkur.planner.data.Titles.block(repo, it).let { t -> NotifTexts.firstSession("اولین جلسه", t, Fa.clockIso(it.start), Fa.clockIso(it.end), BlockNotifs.phraseOf(it, t)) } } } }.getOrNull()
        // v15.1 (H widened): «وقت بیداری» + ONE line: the first lesson and its time (the motivational line stays on the wake screen)
        Notifications.post(ctx, ID_WAKE, "wake", Notifications.CH_ALARM, "وقت بیداری",
            first ?: line(ctx, "wake", WakePlan.wakeLines), "home", fullScreen = full)
        if (!Notifications.canUseFullScreen(ctx)) runCatching { ctx.startActivity(Intent(ctx, WakeActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    suspend fun bed(ctx: Context, lightsOut: Boolean) {
        val s = settings(ctx)
        val repo = KonkurApp.repo
        val tomorrow = repo.today() + (if (LocalDateTime.now().hour < 4) 0 else 1)
        val first = runCatching { FirstReal.day(tomorrow) }.getOrNull()
        // v10: the first session of tomorrow with its task and clock range
        val firstLine = first?.let { ir.konkur.planner.data.Titles.block(repo, it).let { t -> "فردا: ${NextUp.plainName(BlockNotifs.phraseOf(it, t))} · ${Fa.clock(it.start)} تا ${Fa.clock(it.end)}" } } ?: "فردا: برنامه آماده است"
        val strong = s.bedMode == WakePlan.STRONG
        // v15.1 (H widened): a short title and one line (tomorrow's first lesson and its time); no minute maths
        val title = if (lightsOut) WakeBed.line(ctx, "out", WakePlan.lightsOutLines) else "وقت آماده شدن برای خواب"
        val body = firstLine
        Notifications.post(ctx, ID_BED, if (lightsOut) "lights_out" else "bed", if (strong) Notifications.CH_END else Notifications.CH_INFO, title, body, "home")
        if (strong) Sounds.alert(ctx, "end", repo.prefs.appNow())
    }
}

class WakeBedReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val pr = goAsync()
        Widgets.scope.launch {
            try {
                when (intent.getStringExtra("kind")) {
                    "wake" -> WakeBed.ringWake(ctx)
                    "prep" -> WakeBed.bed(ctx, false)
                    "out" -> WakeBed.bed(ctx, true)
                }
                WakeBed.schedule(ctx)
            } finally { pr.finish() }
        }
    }
}

/** full-screen wake alarm: sunrise gradient, large clock, alarm stream with gradual volume, snooze, «بیدار شدم» */
class WakeActivity : ComponentActivity() {
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var dismissed = false
    private val h = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true); getSystemService(KeyguardManager::class.java)?.requestDismissKeyguard(this, null) }
        else @Suppress("DEPRECATION") window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val s = WakeBed.settings(this)
        val sp = getSharedPreferences(ir.konkur.planner.PlannerNs.sp("wakebed"), MODE_PRIVATE)
        val used = sp.getInt("snoozed", 0)
        ring(s)
        val text = WakeBed.line(this, "wake_screen", WakePlan.wakeLines)
        setContent {
            KonkurTheme {
                WakeContent(text, s, WakePlan.canSnooze(s, used),
                    onSnooze = { sp.edit().putInt("snoozed", used + 1).apply(); stop(); dismissed = true; WakeBed.snooze(this, s.snoozeMinutes); Notifications.cancel(this, WakeBed.ID_WAKE); finish() },
                    onAwake = { sp.edit().putInt("snoozed", 0).apply(); stop(); dismissed = true; Notifications.cancel(this, WakeBed.ID_WAKE); finish() })
            }
        }
    }

    private fun ring(s: WakePlan.Settings) {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            player = MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                setDataSource(this@WakeActivity, uri); isLooping = true; prepare(); setVolume(s.startVolume, s.startVolume); start()
            }
            if (s.rampSeconds > 0) {
                var v = s.startVolume
                val step = (1f - s.startVolume) / s.rampSeconds
                val tick = object : Runnable { override fun run() { v = (v + step).coerceAtMost(1f); runCatching { player?.setVolume(v, v) }; if (v < 1f && player != null) h.postDelayed(this, 1000) } }
                h.postDelayed(tick, 1000)
            }
        }
        vibrator = if (Build.VERSION.SDK_INT >= 31) getSystemService(VibratorManager::class.java)?.defaultVibrator
            else @Suppress("DEPRECATION") (getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)
        runCatching { vibrator?.vibrate(VibrationEffect.createWaveform(s.vibration, 0)) }
    }

    private fun stop() { h.removeCallbacksAndMessages(null); runCatching { player?.stop(); player?.release() }; player = null; vibrator?.cancel() }

    override fun onDestroy() {
        stop()
        // شدید: closing the screen without «بیدار شدم» rings again in a minute
        if (!dismissed && WakeBed.settings(this).repeatsUntilDismissed) WakeBed.snooze(this, 1)
        super.onDestroy()
    }

    companion object {
        fun pending(ctx: Context): PendingIntent = PendingIntent.getActivity(ctx, 471_000_000,
            Intent(ctx, WakeActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}

val SunriseGradient = listOf(Color(0xFF1B2A5C), Color(0xFF7B4B94), Color(0xFFF08A5D), Color(0xFFFFD58A))
val MoonGradient = listOf(Color(0xFF0B1026), Color(0xFF1C2453), Color(0xFF2E3A78))

@Composable
fun WakeContent(text: String, s: WakePlan.Settings, snoozeAllowed: Boolean, onSnooze: () -> Unit, onAwake: () -> Unit) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) { while (true) { delay(1000); now = LocalDateTime.now() } }
    var held by remember { mutableStateOf(0f) }
    var holding by remember { mutableStateOf(false) }
    LaunchedEffect(holding) {
        if (holding && s.holdSeconds > 0) { while (holding && held < 1f) { delay(50); held += 50f / (s.holdSeconds * 1000f) }; if (held >= 1f) onAwake() } else held = 0f
    }
    // Pixel / Material 3 Expressive: tonal surface (no sunrise gradient), a round tertiaryContainer sun, a large clock,
    // the hold-to-wake pill fills with primary
    val cs = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(cs.surface), contentAlignment = Alignment.Center) {
        Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(84.dp).clip(CircleShape).background(cs.tertiaryContainer))
            Spacer(Modifier.height(24.dp))
            Text(Fa.clockIso(now.hour * 60 + now.minute), color = cs.onSurface, fontSize = 76.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(text, color = cs.onSurfaceVariant, fontSize = 18.sp, maxLines = 1)
            Spacer(Modifier.height(40.dp))
            val label = if (s.holdSeconds > 0) "بیدار شدم · ${Fa.digits(s.holdSeconds)} ثانیه نگه دار" else "بیدار شدم"
            Box(Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(32.dp)).background(cs.primaryContainer)
                .pointerInput(s.holdSeconds) {
                    detectTapGestures(onPress = {
                        if (s.holdSeconds == 0) { onAwake(); return@detectTapGestures }
                        holding = true; tryAwaitRelease(); holding = false
                    })
                }, contentAlignment = Alignment.Center) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(held.coerceIn(0f, 1f)).align(Alignment.CenterStart).background(cs.primary))
                Text(label, color = if (held > 0.5f) cs.onPrimary else cs.onPrimaryContainer, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            if (snoozeAllowed) {
                Spacer(Modifier.height(12.dp))
                androidx.compose.material3.FilledTonalButton(onSnooze, Modifier.fillMaxWidth().height(52.dp)) {
                    Text("${Fa.digits(s.snoozeMinutes)} دقیقه دیگه", fontSize = 16.sp)
                }
            }
        }
    }
}
