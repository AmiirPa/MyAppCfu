package ir.konkur.planner.ui.screens

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ir.konkur.planner.notify.PermissionGate
import ir.konkur.planner.ui.components.V14Button
import ir.konkur.planner.ui.components.V14Card
import ir.konkur.planner.ui.components.v14Text2
import ir.konkur.planner.ui.findActivity

/**
 * Planner repair: a visible state on the Today screen whenever something stops the session alerts (notifications off,
 * exact alarms not allowed, background limited by the phone), with ONE button that fixes the next missing item. Re-read
 * on every resume (the student comes back from the system screen), and every alarm is re-armed once something changed.
 * Shown only while something is missing; it never blocks the plan.
 */
object PermissionReader {
    private const val SP = "perm"

    fun state(ctx: Context): PermissionGate.State {
        val pkg = ctx.packageName
        val nm = androidx.core.app.NotificationManagerCompat.from(ctx)
        val perm = Build.VERSION.SDK_INT < 33 ||
            androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        val exact = ir.konkur.planner.notify.AlarmScheduler.canExact(ctx)
        val battery = runCatching { ctx.getSystemService(android.os.PowerManager::class.java).isIgnoringBatteryOptimizations(pkg) }.getOrDefault(true)
        return PermissionGate.State(Build.VERSION.SDK_INT, perm, nm.areNotificationsEnabled(), exact, battery)
    }

    fun askedBefore(ctx: Context) = sp(ctx).getBoolean("notifAsked", false)
    fun markAsked(ctx: Context) = sp(ctx).edit().putBoolean("notifAsked", true).apply()
    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(SP), Context.MODE_PRIVATE)

    fun notificationSettings(ctx: Context): Intent =
        if (Build.VERSION.SDK_INT >= 26) Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, ctx.packageName)
        else appDetails(ctx)

    fun exactAlarmSettings(ctx: Context): Intent =
        if (Build.VERSION.SDK_INT >= 31) Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
        else appDetails(ctx)

    /** the direct «allow» dialog (needs REQUEST_IGNORE_BATTERY_OPTIMIZATIONS); the list of apps if a phone refuses it */
    fun batteryIntents(ctx: Context): List<Intent> = listOf(
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}")),
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
        appDetails(ctx))

    fun appDetails(ctx: Context) = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))

    /** opens the first intent a phone accepts */
    fun open(ctx: Context, intents: List<Intent>) {
        for (i in intents) if (runCatching { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess) return
    }
}

@Composable
fun PermissionCard() {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    val lifecycle = androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val obs = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) tick++ }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs) }
    }
    val st = remember(tick) { PermissionReader.state(ctx) }
    val needs = remember(st) { PermissionGate.missing(st) }
    // something changed since the last look (e.g. the student allowed it in the system screen) → channels + every alarm again
    val lastNeeds = remember { mutableListOf<PermissionGate.Need>() }
    androidx.compose.runtime.LaunchedEffect(needs) {
        if (lastNeeds != needs) {
            lastNeeds.clear(); lastNeeds.addAll(needs)
            runCatching { ir.konkur.planner.notify.Notifications.createChannels(ctx.applicationContext) }
            runCatching { ir.konkur.planner.notify.AlarmScheduler.rescheduleAll(ctx.applicationContext) }
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { PermissionReader.markAsked(ctx); tick++ }
    if (needs.isEmpty()) return
    V14Card(Modifier.fillMaxWidth()) {
        Text("اعلان‌های برنامه نمی‌رسد", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(PermissionGate.line(needs), style = MaterialTheme.typography.bodyMedium, color = v14Text2())
        Spacer(Modifier.height(12.dp))
        V14Button("اجازه بده", Modifier.fillMaxWidth(), secondary = true) {   // calm: the hero keeps the one filled button
            when (needs.first()) {
                PermissionGate.Need.NOTIFY -> {
                    val act = ctx.findActivity()
                    val canAsk = Build.VERSION.SDK_INT >= 33 && act != null &&
                        act.shouldShowRequestPermissionRationale(android.Manifest.permission.POST_NOTIFICATIONS)
                    when (PermissionGate.notifyStep(st, PermissionReader.askedBefore(ctx), canAsk)) {
                        PermissionGate.NotifyStep.REQUEST -> runCatching { launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS) }
                            .onFailure { PermissionReader.open(ctx, listOf(PermissionReader.notificationSettings(ctx), PermissionReader.appDetails(ctx))) }
                        PermissionGate.NotifyStep.SETTINGS -> PermissionReader.open(ctx, listOf(PermissionReader.notificationSettings(ctx), PermissionReader.appDetails(ctx)))
                    }
                }
                PermissionGate.Need.EXACT -> PermissionReader.open(ctx, listOf(PermissionReader.exactAlarmSettings(ctx), PermissionReader.appDetails(ctx)))
                PermissionGate.Need.BATTERY -> PermissionReader.open(ctx, PermissionReader.batteryIntents(ctx))
            }
        }
    }
    Spacer(Modifier.height(12.dp))
}
