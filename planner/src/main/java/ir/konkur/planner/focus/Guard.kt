package ir.konkur.planner.focus

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import ir.konkur.engine.GuardRules
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * v7 distraction blocker — state on the phone (SharedPreferences, read synchronously by the accessibility service).
 * Decisions are [GuardRules] (engine, unit-tested). Windows = today's / tomorrow's study blocks, written by
 * AlarmScheduler.rescheduleAll (boot, time change, plan change, every boundary) so the lock survives reboots.
 */
object GuardStore {
    private const val SP = "guard"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    @Serializable data class W(val s: Long, val e: Long, val id: Long, val t: String)

    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(SP), Context.MODE_PRIVATE)

    @Volatile private var cache: GuardRules.State? = null
    fun state(ctx: Context): GuardRules.State = cache ?: (runCatching { json.decodeFromString(GuardRules.State.serializer(), sp(ctx).getString("state", null)!!) }
        .getOrDefault(GuardRules.State())).also { cache = it }
    fun save(ctx: Context, s: GuardRules.State) { cache = s; sp(ctx).edit().putString("state", json.encodeToString(GuardRules.State.serializer(), s)).apply() }

    fun setWindows(ctx: Context, w: List<GuardRules.Window>) {
        sp(ctx).edit().putString("windows", json.encodeToString(ListSerializer(W.serializer()), w.map { W(it.start, it.end, it.blockId, it.title) })).apply()
        // a relaxation that became due is applied only outside a block
        val s = state(ctx); val r = GuardRules.applyDue(s, System.currentTimeMillis(), w)
        if (r != s) save(ctx, r)
    }
    fun windows(ctx: Context): List<GuardRules.Window> = runCatching {
        json.decodeFromString(ListSerializer(W.serializer()), sp(ctx).getString("windows", "[]")!!).map { GuardRules.Window(it.s, it.e, it.id, it.t) }
    }.getOrDefault(emptyList())

    /* ---- daily stats (attempts / returns) ---- */
    private val statSer = MapSerializer(Long.serializer(), GuardRules.DayStat.serializer())
    fun stats(ctx: Context): Map<Long, GuardRules.DayStat> = runCatching { json.decodeFromString(statSer, sp(ctx).getString("stats", "{}")!!) }.getOrDefault(emptyMap())
    fun stat(ctx: Context, day: Long) = stats(ctx)[day] ?: GuardRules.DayStat()
    private fun putStat(ctx: Context, day: Long, d: GuardRules.DayStat) {
        val m = (stats(ctx) + (day to d)).filterKeys { it >= day - 60 }
        sp(ctx).edit().putString("stats", json.encodeToString(statSer, m)).apply()
    }
    fun today() = java.time.LocalDate.now().toEpochDay()
    fun countAttempt(ctx: Context, what: String) { val d = today(); putStat(ctx, d, GuardRules.countAttempt(stat(ctx, d), what)) }
    fun countReturn(ctx: Context) { val d = today(); putStat(ctx, d, GuardRules.countReturn(stat(ctx, d))) }

    /* ---- permissions ---- */
    fun accessibilityOn(ctx: Context): Boolean {
        val enabled = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return enabled.split(':').any { it.startsWith(ctx.packageName + "/") }
    }
    fun adminComponent(ctx: Context) = ComponentName(ctx, GuardAdmin::class.java)
    fun adminOn(ctx: Context) = ctx.getSystemService(DevicePolicyManager::class.java).isAdminActive(adminComponent(ctx))
    fun adminIntent(ctx: Context) = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
        putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent(ctx))
        putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "با «قفل سخت»، برنامه بدون خاموش کردن این گزینه حذف نمی‌شه.")
    }
    fun labels(ctx: Context): List<String> = listOfNotNull(
        runCatching { ctx.packageManager.getApplicationLabel(ctx.applicationInfo).toString() }.getOrNull(),
        "برنامه‌ریز کنکور انسانی", "برنامه‌ریز کنکور", "Konkur Planner")
    fun serviceLabel(ctx: Context) = runCatching { ctx.getString(ir.konkur.planner.R.string.focus_access_label) }.getOrDefault("قفل تمرکز کنکور")
}

/** «قفل سخت» device admin: no policies; while active the app cannot be uninstalled without first turning it off */
class GuardAdmin : DeviceAdminReceiver() {
    override fun onDisableRequested(context: Context, intent: Intent): CharSequence =
        "«قفل سخت» با این کار ضعیف می‌شه. اگه وسط جلسه‌ای، بعد از جلسه دوباره فکر کن."
}
