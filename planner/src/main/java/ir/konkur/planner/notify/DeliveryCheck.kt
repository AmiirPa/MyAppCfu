package ir.konkur.planner.notify

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * MyAppCfu 2026-12-11 (Amir: «اعلان‌ها سر وقت نمی‌آیند», Samsung SM-A566B): what stops the session notifications from
 * arriving on time, and a ONE-time in-app note that leads to the fix — exact alarms («هشدارها و یادآورها») when they are
 * not granted, and the battery exemption (Samsung: «برنامه‌های همیشه بیدار» / «Never sleeping apps»). The rule is pure
 * ([needs]); the note is shown once per missing item set and can be opened again from settings.
 */
object DeliveryCheck {
    data class State(val notifications: Boolean, val exact: Boolean, val battery: Boolean, val samsung: Boolean)

    /** the items to ask about (empty = nothing blocks on-time delivery) */
    fun needs(s: State): List<String> = listOfNotNull(
        if (!s.exact) "exact" else null,
        if (!s.battery) "battery" else null
    )

    /** shown once per set of missing items: a newly missing item asks again, the same set never twice */
    fun shouldPrompt(missing: List<String>, alreadyShown: String?): Boolean = missing.isNotEmpty() && missing.sorted().joinToString(",") != alreadyShown

    fun state(ctx: Context): State {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val pm = ctx.getSystemService(PowerManager::class.java)
        return State(
            notifications = Notifications.canPost(ctx),
            exact = Build.VERSION.SDK_INT < 31 || runCatching { am.canScheduleExactAlarms() }.getOrDefault(false),
            battery = runCatching { pm.isIgnoringBatteryOptimizations(ctx.packageName) }.getOrDefault(true),
            samsung = Build.MANUFACTURER.equals("samsung", ignoreCase = true)
        )
    }

    private const val SP = "delivery_check"
    fun shown(ctx: Context): String? = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(SP), Context.MODE_PRIVATE).getString("shown", null)
    fun markShown(ctx: Context, missing: List<String>) =
        ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(SP), Context.MODE_PRIVATE).edit().putString("shown", missing.sorted().joinToString(",")).apply()

    fun exactIntent(ctx: Context): Intent =
        if (Build.VERSION.SDK_INT >= 31) Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
        else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}"))

    /** the app's own page (Samsung: «باتری» → «نامحدود»); the system list as a second way */
    fun batteryIntents(ctx: Context): List<Intent> = listOf(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${ctx.packageName}")),
        Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))

    fun batteryHelp(samsung: Boolean): String =
        if (samsung) "در صفحه‌ای که باز می‌شود «باتری» را بزن و «نامحدود» را انتخاب کن. بعد در تنظیمات گوشی: «مراقبت از دستگاه و باتری» ← «باتری» ← «محدودیت‌های استفاده در پس‌زمینه» ← «برنامه‌های همیشه بیدار» و این برنامه را اضافه کن."
        else "در صفحه‌ای که باز می‌شود «باتری» را بزن و «بدون محدودیت» را انتخاب کن."
}

/** the one-time note (called from the planner section); nothing is drawn when delivery is fine or the note was seen */
@Composable
fun DeliveryPrompt() {
    val ctx = LocalContext.current
    var missing by remember { mutableStateOf<List<String>>(emptyList()) }
    var samsung by remember { mutableStateOf(false) }
    var asked by remember { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(Unit) {
        val s = DeliveryCheck.state(ctx)
        val m = DeliveryCheck.needs(s)
        samsung = s.samsung
        if (DeliveryCheck.shouldPrompt(m, DeliveryCheck.shown(ctx))) { missing = m; asked = m }
    }
    if (missing.isEmpty()) return
    fun close() { DeliveryCheck.markShown(ctx, asked); missing = emptyList() }
    AlertDialog(
        onDismissRequest = { close() },
        title = { Text("تا اعلان جلسه‌ها سر وقت بیاید") },
        text = {
            Column(Modifier.fillMaxWidth()) {
                if ("exact" in missing) Text("• «زنگ دقیق» خاموش است؛ بدون آن اندروید اعلان شروع و پایان جلسه را چند دقیقه دیرتر می‌دهد. دکمه‌ی «زنگ دقیق» را بزن و «اجازه دادن» را روشن کن.",
                    Modifier.padding(bottom = 8.dp))
                if ("battery" in missing) Text("• گوشی برنامه را برای صرفه‌جویی باتری می‌خواباند. ${DeliveryCheck.batteryHelp(samsung)}")
            }
        },
        confirmButton = {
            if ("exact" in missing) TextButton({ runCatching { ctx.startActivity(DeliveryCheck.exactIntent(ctx).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }; if (missing == listOf("exact")) close() else missing = missing - "exact" }) { Text("زنگ دقیق") }
            else TextButton({
                DeliveryCheck.batteryIntents(ctx).firstOrNull { runCatching { ctx.startActivity(Intent(it).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess }
                close()
            }) { Text("باتری") }
        },
        dismissButton = { TextButton({ close() }) { Text("بعداً") } }
    )
}
