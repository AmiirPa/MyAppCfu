package ir.konkur.planner.notify

import android.app.KeyguardManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.konkur.planner.ui.theme.KonkurTheme

/** Full screen "strong" alarm shown at the start of a study block. */
class AlarmActivity : ComponentActivity() {
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    /** v9 (audit «rings forever»): the ring stops by itself after [RING_TIMEOUT_MS]; the screen then closes as a snooze */
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val timeout = Runnable { stopRinging(); runCatching { AlarmScheduler.snooze(this, intent.getLongExtra("block", -1)) }; finish() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true); setTurnScreenOn(true)
            getSystemService(KeyguardManager::class.java)?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD)
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val blockId = intent.getLongExtra("block", -1)
        val title = intent.getStringExtra("title") ?: "وقت مطالعه"
        val text = intent.getStringExtra("text") ?: ""
        val endAt = intent.getLongExtra("endAt", 0)
        startRinging()
        handler.postDelayed(timeout, RING_TIMEOUT_MS)
        setContent {
            KonkurTheme {
                AlarmContent(title, text,
                    onStart = {
                        stopRinging()
                        Notifications.cancel(this, BlockNotifs.CHAIN_ID)
                        startActivity(ir.konkur.planner.PlannerEntry.intent(this).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP; putExtra("route", "focus/$blockId")
                        })
                        finish()
                    },
                    onSnooze = {
                        stopRinging(); AlarmScheduler.snooze(this, blockId)
                        Notifications.cancel(this, BlockNotifs.CHAIN_ID); finish()
                    },
                    onDismiss = { stopRinging(); Notifications.cancel(this, BlockNotifs.CHAIN_ID); finish() })
            }
        }
    }

    private fun startRinging() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            player = MediaPlayer().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                setDataSource(this@AlarmActivity, uri); isLooping = true; prepare(); start()
            }
        } catch (_: Exception) {}
        vibrator = if (Build.VERSION.SDK_INT >= 31) getSystemService(VibratorManager::class.java)?.defaultVibrator
        else @Suppress("DEPRECATION") (getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator)
        vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 700, 400, 700, 400), 0))
    }

    private fun stopRinging() {
        runCatching { player?.stop(); player?.release() }; player = null
        vibrator?.cancel()
    }

    override fun onDestroy() { handler.removeCallbacks(timeout); stopRinging(); super.onDestroy() }

    companion object {
        /** v9: 60 seconds of ringing at most (then one snooze, like the system clock) */
        const val RING_TIMEOUT_MS = 60_000L
        fun pendingIntent(ctx: Context, blockId: Long, title: String, text: String, endAt: Long): PendingIntent {
            val i = Intent(ctx, AlarmActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION
                putExtra("block", blockId); putExtra("title", title); putExtra("text", text); putExtra("endAt", endAt)
            }
            return PendingIntent.getActivity(ctx, ReqCode.of(blockId, 100_000, 1, 900_000), i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
    }
}

@Composable
private fun AlarmContent(title: String, text: String, onStart: () -> Unit, onSnooze: () -> Unit, onDismiss: () -> Unit) {
    val pulse by rememberInfiniteTransition(label = "p").animateFloat(1f, 1.12f,
        infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "s")
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF3D4BA8), Color(0xFF151A45)))), contentAlignment = Alignment.Center) {
        Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(shape = MaterialTheme.shapes.extraLarge, color = Color.White.copy(alpha = 0.15f), modifier = Modifier.size(120.dp).scale(pulse)) {
                Box(contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = Color.White, modifier = Modifier.size(64.dp)) }
            }
            Spacer(Modifier.height(28.dp))
            Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text(text, color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, textAlign = TextAlign.Center, maxLines = 8)
            Spacer(Modifier.height(36.dp))
            Button(onStart, Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF2A541), contentColor = Color(0xFF151A45))) {
                Text("شروع مطالعه", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onSnooze, Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) { Text("۵ دقیقه بعد") }
                OutlinedButton(onDismiss, Modifier.weight(1f), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) { Text("بستن") }
            }
        }
    }
}
