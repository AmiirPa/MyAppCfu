package ir.konkur.planner.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.konkur.engine.PlanSettings
import ir.konkur.engine.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class V7Prefs(
    /** v7 notification style id (NotifStyles.ALL), one for all notification types unless overridden per type */
    val notifStyle: String = "card_soft",
    val notifStyleByType: Map<String, String> = emptyMap(),
    /** v7 text alignment of notifications and widgets: right (default) | center | left */
    val textAlign: String = "right",
    /** v7 message tone after «نخواندم» / a blocked app: CALM (default) | SERIOUS | HARSH — HARSH is opt-in only */
    val tone: String = "CALM",
    /** his own words for the تند tone: why he wants to get in, and the person he does it for */
    val myWhy: String = "",
    val myWho: String = "",
    /** home layout id (HomeLayouts): now (default) | two | calm3 | full | focus | card | dial | note | dark | steps */
    val homeLayout: String = "now",
    /** home colour theme id (HomeThemes): app | blue | green | sunset | night | paper | mono */
    val homeTheme: String = "app",
    /** verse / quote bar: ticker | line | banner | off */
    val verseStyle: String = "line",
    /** verse | quote | both */
    val verseSource: String = "both",
    /** open | hourly | daily */
    val verseFreq: String = "daily",
    /** font per element: vazirmatn | nastaliq | naskh */
    val verseFont: String = "vazirmatn",
    /** v58.3 (host): verses in the phone font by default ("system"); "amiri" = the former Amiri Quran default */
    val verseArabicFont: String = "system",
    val quoteFont: String = "vazirmatn",
    val verseSize: Float = 1f,
    /** v13 «رنگ اعراب»: "off" (same as the text) | "auto" (accent) | "#AARRGGBB" from the picker */
    val harakatColor: String = "off",
    /** v13: tanween + shadda in their own colour ("off" = same as the other marks) */
    val tanweenColor: String = "off",
    /** ticker speed: 1 = slow (default), 2 = medium, 3 = fast */
    val tickerSpeed: Int = 1,
    val hiddenQuotes: Set<String> = emptySet(),
    val favQuotes: Set<String> = emptySet(),
    val customLines: List<String> = emptyList(),
    /** ملایم | قاطع | خیلی قاطع */
    val strictness: String = "FIRM",
    val auto: ir.konkur.engine.AutoSettings = ir.konkur.engine.AutoSettings(),
    val guideSeen: Boolean = false,
    /** focus: strict exit waits 30 s, block every app of the «بازی» category, pin the screen */
    val strictExit: Boolean = true,
    val blockGames: Boolean = true,
    val pinScreen: Boolean = false,
    /** message picker history (no repeat until the pool is exhausted) */
    val pickHistory: ir.konkur.engine.PickHistory = ir.konkur.engine.PickHistory()
)

/** Answers of the mastery questionnaire for one subject (kept so the user can revisit/edit them). */
@Serializable
data class MasteryAnswers(
    /** self-report level key (zero..excellent) */
    val selfLevel: String? = null,
    /** 0 = never studied, 1 = partly, 2 = studied grade 10/11 well */
    val basics: Int? = null,
    /** 0 = never, 1 = a little, 2 = a lot */
    val testExperience: Int? = null,
    /** last school grade out of 20 (null = unknown) */
    val lastGrade: Int? = null,
    /** 0..1 share of diagnostic questions answered correctly (null = skipped) */
    val diagnosticScore: Double? = null,
    val diagnosticAnswered: Int = 0,
    val needsVideo: Boolean? = null,
    /** typical length of one video lesson in minutes for this subject (0 = auto) */
    val videoMinutesPerLesson: Int = 0,
    /** optional extra answers keyed by question id (engine questionnaire) */
    val extra: Map<String, Int> = emptyMap(),
    /** strategy.json self-report item id -> raw answer (choice index or number) */
    val selfRaw: Map<String, Double> = emptyMap(),
    /** diagnostic question id -> chosen option index (-1 = «نمی‌دانم») */
    val diag: Map<String, Int> = emptyMap()
)

@Serializable
data class AppPrefs(
    /** v7: home layout / theme / verse bar / strictness / automation / guide (all persisted and in the backup) */
    val v7: V7Prefs = V7Prefs(),
    /** v6: day pager — true: swipe the finger to the left for the next day (default), false: to the right */
    val swipeNextLeft: Boolean = true,
    /** v12: ONE direction for every pager (tabs, days, month / week): true = natural RTL — the first page on the right, the
     *  next page to the LEFT, the content follows the finger (so the next page is pulled in from the left); false = the
     *  old mirrored mode (finger to the left = next, the next page enters from the right). Replaces [swipeNextLeft],
     *  which is kept only so older backups still parse. */
    val swipeNatural: Boolean = true,
    /** v12 «فونت اعلان و ویجت»: "app" = like the app font (default) | a bundled font id ("vazirmatn", "shabnam", …) |
     *  "system" = the phone font (standard notification template, TextView widgets) */
    val notifFont: String = "app",
    /** v12: text size of notifications and widgets, 0.85 .. 1.3 */
    val notifFontScale: Float = 1f,
    /** v12: weight 0 regular · 1 medium · 2 bold · 3 black (titles draw one step bolder) */
    val notifFontWeight: Int = 0,
    /** system | light | dark | amoled */
    val theme: String = "system",
    /** accent palette id (see ui.theme.Accents) */
    val accent: String = "indigo",
    /** 0.85 .. 1.35 */
    val fontScale: Float = 1.0f,
    val customFontPath: String? = null,
    val customFontName: String? = null,
    /** v13: every imported font file (absolute path → the name the student gave it); the active one is [customFontPath] */
    val customFonts: Map<String, String> = emptyMap(),
    /** v14: Persian / Arabic fonts and text colours of widgets and notifications ([ir.konkur.planner.art.Typo]) */
    val typo: ir.konkur.planner.art.Typo = ir.konkur.planner.art.Typo(),
    /** v13: subject id → ARGB colour chosen by the student (overrides the default palette everywhere) */
    val subjectColors: Map<String, Int> = emptyMap(),
    /** auto | light | dark — launcher icon variant */
    val iconStyle: String = "auto",
    /** default plan view: table | list | vtimeline | htimeline | week */
    val planView: String = "list",
    /** quick | detailed */
    val logMode: String = "quick",
    /** keypad | keyboard */
    val numberInput: String = "keypad",
    val notificationsEnabled: Boolean = true,
    /** strong | soft */
    val alarmMode: String = "soft",
    val softSound: Boolean = true,
    val softVibrate: Boolean = true,
    val notifyBreaks: Boolean = true,
    val notifyReviews: Boolean = true,
    /** minutes before block start for a heads-up (0 = only at start) */
    val notifyBefore: Int = 0,
    val focusEnabled: Boolean = false,
    val focusDnd: Boolean = true,
    val focusLogNotifications: Boolean = true,
    val focusHideNotifications: Boolean = false,
    /** off | blocks | always — notification filter (NotificationListener) */
    val notifFilterMode: String = "off",
    /** packages whose notifications always show */
    val allowedApps: List<String> = emptyList(),
    val allowSmsApp: Boolean = true,
    val allowDialer: Boolean = true,
    val focusBlockCalls: Boolean = false,
    val allowedNumbers: List<String> = emptyList(),
    val focusUsageNudge: Boolean = false,
    val pinDuringFocus: Boolean = false,
    val distractingApps: List<String> = DEFAULT_DISTRACTING,
    val trackUsage: Boolean = true,
    val autoBackup: Boolean = true,
    val backupTreeUri: String? = null,
    val llmEnabled: Boolean = false,
    val llmEndpoint: String = "https://api.openai.com/v1/chat/completions",
    val llmModel: String = "gpt-4o-mini",
    val llmKey: String = "",
    val autoRebalance: Boolean = true,
    /** subjectId -> questionnaire answers */
    val mastery: Map<String, MasteryAnswers> = emptyMap(),
    /** keys "day:start" of blocks whose notification is switched off (survives re-planning) */
    val mutedBlocks: Set<String> = emptySet(),
    /** «هماهنگ با آزمون‌های قلم‌چی»: show Kanoon exam dates and align reviews/mocks with them */
    val syncQalamchi: Boolean = false,
    /** answers of the general questions of the questionnaire */
    val globalAnswers: Map<String, Double> = emptyMap(),
    /* ---------------- v3 ---------------- */
    /** Material You colours from the wallpaper (Android 12+) instead of the accent palette */
    val dynamicColor: Boolean = true,
    /** app font: system (default since host v58.3: the phone font) | vazirmatn | shabnam | sahel | samim | … (custom file wins when set) */
    val appFont: String = "system",
    /** v9: «اعداد انگلیسی» — false (default) = Persian digits everywhere, true = Latin digits everywhere */
    val englishDigits: Boolean = false,
    /** status colours: done, partial, missed, running, tested (ARGB) */
    val statusColors: Map<String, Int> = DEFAULT_STATUS,
    /** per widget kind / instance / notification type customisation (see art.ArtStyle) */
    val styles: Map<String, ir.konkur.planner.art.ArtStyle> = emptyMap(),
    /** persistent notification with the current / next block */
    val ongoingNotification: Boolean = true,   // v9 row 45: on by default (carries «از الان شروع کردم»)
    /** sounds: raw resource names; "none" = silent */
    val soundStudy: String = "tone_study",
    val soundBreak: String = "tone_break",
    val soundEnd: String = "tone_end",
    val soundOther: String = "tone_soft",
    /** 0..100 */
    val volStudy: Int = 70, val volBreak: Int = 60, val volEnd: Int = 65, val volOther: Int = 50,
    /** notification | alarm (alarm stream rings even in silent mode) */
    val soundStream: String = "notification",
    /** vibration pattern id: none | short | double | wave | heartbeat | long */
    val vibration: String = "double",
    /** keep alerting until acknowledged */
    val insistent: Boolean = false,
    val insistSeconds: Int = 60,
    val insistMax: Int = 5,
    /** morning summary of today / night summary of tomorrow */
    val morningEnabled: Boolean = true,
    /** -1 = automatic (15 min after waking; earlier on travel days) */
    val morningMinute: Int = -1,
    val nightEnabled: Boolean = true,
    val nightMinute: Int = 21 * 60 + 45,
    /** tiny one-tap questions (school tomorrow? hours today?) — only when they change the plan */
    val checkins: Boolean = true,
    /** answered check-ins: "school:<epochDay>" → "yes"/"no", "hours:<epochDay>" → minutes */
    val checkinAnswers: Map<String, String> = emptyMap(),
    /** day layout — v9 row 50: always «flex» (late / early → the rest of today shifts itself); field kept for old backups */
    val dayMode: String = "flex",
    /** quotes */
    val quoteFilter: String = "all",
    val quoteNotify: Boolean = false,
    val quoteEveryMinutes: Int = 240,
    val quoteFrom: Int = 8 * 60,
    val quoteTo: Int = 22 * 60,
    val quoteArabic: Boolean = true,
    val quoteFavorites: Set<String> = emptySet(),
    /** سرباز معلم */
    val soldier: SoldierSettings = SoldierSettings(),
    /** v3 onboarding defaults were applied (goal fixed, the user preset) */
    val v3Defaults: Boolean = false,
    /* ---- v5 ---- */
    /** free switches, e.g. "n:off:quote" turns one notification type off */
    val flags: Set<String> = emptySet(),
    /** custom notification layout (off = plain system notification) */
    val richNotifications: Boolean = true,
    /** «عقب افتادی» alerts: Home card always; notification when on */
    val backlogNotify: Boolean = true,
    /** daily / weekly report notifications */
    val dailyReport: Boolean = true,
    val weeklyReport: Boolean = true,
    /** day plan layout: list | compact | timeline | cards | pager */
    val planLayout: String = "list",
    /** online advisor provider preset id (see advisor/Providers.kt) */
    val llmProvider: String = "openai",
    /** final-exam date + time per book id, «1406-03-05 08:00» (only the ones the student changed) */
    val examDates: Map<String, String> = emptyMap(),
    /** v15.1 «نمای فشرده‌ی برنامه‌ی امروز»: one ~48dp line per session on Today (time · status dot · title · status word);
     *  false = the full v15 timeline rows. Toggled in Settings › ظاهر برنامه and by the icon on the «برنامه‌ی امروز» header.
     *  Part of AppPrefs, so it rides in the backup like every other app pref (old backups without it → true). */
    val compactToday: Boolean = true,
    /** v15.1 «مدرسه غیرحضوری است (شاد)»: the student's own weekly online class ranges + optional end day (open-ended by
     *  default); carried into the engine profile by [EngineBridge.withApp]; in the backup with the rest of AppPrefs */
    val onlineSchool: ir.konkur.engine.OnlineSchool = ir.konkur.engine.OnlineSchool()
) {
    fun status(key: String): Int = statusColors[key] ?: DEFAULT_STATUS[key] ?: 0xFF5B6CF0.toInt()
    val statusArray: IntArray get() = intArrayOf(status("done"), status("partial"), status("missed"), status("running"))

    companion object {
        val DEFAULT_STATUS = mapOf("done" to 0xFF2BB673.toInt(), "partial" to 0xFFF2A93B.toInt(), "missed" to 0xFFE5484D.toInt(),
            "running" to 0xFF5B6CF0.toInt(), "tested" to 0xFF1E88E5.toInt(), "untested" to 0xFF8E8E9A.toInt())
        val DEFAULT_DISTRACTING = listOf(
            "com.instagram.android", "org.telegram.messenger", "org.telegram.plus", "ir.ilmili.telegraph",
            "com.whatsapp", "com.google.android.youtube", "com.zhiliaoapp.musically", "com.ss.android.ugc.trill",
            "com.twitter.android", "com.snapchat.android", "ir.eitaa.messenger", "mobi.mmdt.ottplus",
            "ir.resaneh1.iptv", "com.aparat", "com.supercell.clashofclans", "com.facebook.katana", "app.rbmain.a",
            // v7: browsers and popular games (all apps of the «بازی» category are blocked too)
            "com.android.chrome", "org.mozilla.firefox", "com.sec.android.app.sbrowser", "com.opera.browser", "com.opera.mini.native",
            "com.brave.browser", "com.microsoft.emmx", "com.tencent.ig", "com.pubg.imobile", "com.supercell.brawlstars",
            "com.supercell.clashroyale", "com.king.candycrushsaga", "com.mojang.minecraftpe", "com.activision.callofduty.shooter"
        )
    }
}

val Context.dataStore by preferencesDataStore(name = "kp_konkur_prefs")

class Prefs(private val ctx: Context) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }
    private val kProfile = stringPreferencesKey("profile")
    private val kSettings = stringPreferencesKey("plan_settings")
    private val kApp = stringPreferencesKey("app_prefs")

    val profile: Flow<UserProfile> = ctx.dataStore.data.map { p -> p[kProfile]?.let { decode<UserProfile>(it) } ?: UserProfile() }
    val settings: Flow<PlanSettings> = ctx.dataStore.data.map { p -> p[kSettings]?.let { decode<PlanSettings>(it) } ?: PlanSettings() }
    val app: Flow<AppPrefs> = ctx.dataStore.data.map { p -> (p[kApp]?.let { decode<AppPrefs>(it) } ?: AppPrefs()).let { if (it.dayMode != "flex") it.copy(dayMode = "flex") else it } }

    // I8: a value that does not decode is repaired field by field (only the broken fields take their default), and the
    // raw string is kept once under «<name>_bak» in a small SharedPreferences file, so nothing is silently lost.
    private inline fun <reified T> decode(s: String): T? {
        val r = TolerantJson.decode(json, kotlinx.serialization.serializer<T>(), s)
        if (r.repaired || r.value == null) PrefsBackup.keep(ctx, T::class.java.simpleName, s, r.droppedKeys)
        return r.value
    }

    suspend fun profileNow() = profile.first()
    /** true once a profile was ever saved (the defaults alone are not the student's choice) */
    suspend fun hasProfile(): Boolean = ctx.dataStore.data.first()[kProfile] != null
    suspend fun settingsNow() = settings.first()
    suspend fun appNow() = app.first()

    suspend fun setProfile(p: UserProfile) {
        ctx.dataStore.edit { it[kProfile] = json.encodeToString(p) }
        ir.konkur.planner.bridge.PlannerTargetMirror.mirror(ctx, p)   // the host's exam goal follows the planner's target
    }
    suspend fun setSettings(s: PlanSettings) {
        ctx.dataStore.edit { it[kSettings] = json.encodeToString(s) }
        ir.konkur.planner.bridge.HostExamDates.mirror(ctx, s)   // the app's countdown and roadmap read the same dates
    }
    suspend fun setApp(a0: AppPrefs) {
        // v8b (audit 7/34): the API key never goes into DataStore — it moves to the Keystore-encrypted SecureStore
        val (a, key) = ApiKeyMove.split(a0)
        if (key != null) ir.konkur.planner.advisor.SecureStore.setKeyFor(ctx, a.llmProvider, key)
        ctx.dataStore.edit { it[kApp] = json.encodeToString(a) }
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { FocusState.mirror(ctx, a) }
    }
    /**
     * v9 (audit «updateApp non-atomic RMW, decode error overwrites with defaults»): read-modify-write inside ONE
     * DataStore edit (two quick taps can no longer lose one change), and a stored value that does not decode is never
     * replaced by defaults — the update is refused instead ([SafeUpdate]).
     */
    suspend fun updateApp(f: (AppPrefs) -> AppPrefs) {
        var out: AppPrefs? = null
        ctx.dataStore.edit { p ->
            val (a, key) = ApiKeyMove.split(SafeUpdate.next(p[kApp], { decode<AppPrefs>(it) }, AppPrefs(), f))
            if (key != null) ir.konkur.planner.advisor.SecureStore.setKeyFor(ctx, a.llmProvider, key)
            p[kApp] = json.encodeToString(a); out = a
        }
        out?.let { a -> kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { FocusState.mirror(ctx, a) } }
    }
    /** v8b migration: an older version kept the key in plain text in DataStore → move it to SecureStore and delete the plain copy */
    suspend fun migrateApiKey(): Boolean { val a = appNow(); if (a.llmKey.isBlank()) return false; setApp(a); return true }
    suspend fun updateProfile(f: (UserProfile) -> UserProfile) {
        var out: UserProfile? = null
        ctx.dataStore.edit { p -> SafeUpdate.next(p[kProfile], { decode<UserProfile>(it) }, UserProfile(), f).also { out = it; p[kProfile] = json.encodeToString(it) } }
        out?.let { ir.konkur.planner.bridge.PlannerTargetMirror.mirror(ctx, it) }
    }
    suspend fun updateSettings(f: (PlanSettings) -> PlanSettings) {
        var out: PlanSettings? = null
        ctx.dataStore.edit { p -> SafeUpdate.next(p[kSettings], { decode<PlanSettings>(it) }, PlanSettings(), f).also { out = it; p[kSettings] = json.encodeToString(it) } }
        out?.let { ir.konkur.planner.bridge.HostExamDates.mirror(ctx, it) }
    }

    fun encodeProfile(p: UserProfile) = json.encodeToString(p)
    fun encodeSettings(s: PlanSettings) = json.encodeToString(s)
    fun encodeApp(a: AppPrefs) = json.encodeToString(a)
    fun decodeProfile(s: String) = decode<UserProfile>(s)
    fun decodeSettings(s: String) = decode<PlanSettings>(s)
    fun decodeApp(s: String) = decode<AppPrefs>(s)
}

/**
 * I8: the raw string of a settings value that did not decode cleanly, kept once per distinct value under «<name>_bak»
 * (plus «<name>_bak_keys», the fields that were dropped), and logged. Nothing reads it back automatically; it is there
 * so a later version (or support) can recover the student's choices.
 */
object PrefsBackup {
    private const val NAME = "prefs_backup"
    private const val TAG = "PlannerPrefs"
    private val seen = java.util.Collections.synchronizedSet(HashSet<Int>())

    fun keep(ctx: Context, name: String, raw: String, droppedKeys: List<String>) {
        val h = (name + raw).hashCode()
        if (!seen.add(h)) return   // the DataStore flow re-maps on every emission: back up and log each value once
        runCatching {
            android.util.Log.w(TAG, "settings «$name» did not decode cleanly; dropped=${droppedKeys.joinToString()} (raw kept as ${name}_bak)")
            val sp = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(NAME), Context.MODE_PRIVATE)
            if (sp.getString(name + "_bak", null) != raw) {
                sp.edit().putString(name + "_bak", raw).putString(name + "_bak_keys", droppedKeys.joinToString(","))
                    .putLong(name + "_bak_at", System.currentTimeMillis()).apply()
            }
        }
    }
}

/**
 * Small synchronous mirror (SharedPreferences) used by services that must answer instantly
 * (call screening, notification listener, widgets) and by alarm receivers.
 */
object FocusState {
    private const val NAME = "focus_state"
    private fun sp(ctx: Context) = ctx.getSharedPreferences(ir.konkur.planner.PlannerNs.sp(NAME), Context.MODE_PRIVATE)

    fun mirror(ctx: Context, a: AppPrefs) {
        ir.konkur.engine.Fa.englishDigits = false   // integration: Persian digits like the host app
        sp(ctx).edit()
            .putBoolean("enabled", a.focusEnabled)
            .putBoolean("dnd", a.focusDnd)
            .putBoolean("log", a.focusLogNotifications)
            .putBoolean("hide", a.focusHideNotifications)
            .putString("filterMode", a.notifFilterMode)
            .putStringSet("allowedApps", a.allowedApps.toSet())
            .putBoolean("allowSms", a.allowSmsApp)
            .putBoolean("allowDialer", a.allowDialer)
            .putBoolean("calls", a.focusBlockCalls)
            .putStringSet("allowed", a.allowedNumbers.toSet())
            .putBoolean("nudge", a.focusUsageNudge)
            .putStringSet("distracting", a.distractingApps.toSet())
            .putBoolean("blockGames", a.v7.blockGames)
            .putBoolean("strictExit", a.v7.strictExit)
            .putString("homeLayout", a.v7.homeLayout)
            .putString("alarmMode", a.alarmMode)
            .putBoolean("softSound", a.softSound)
            .putBoolean("softVibrate", a.softVibrate)
            .putBoolean("notify", a.notificationsEnabled)
            .putBoolean("breaks", a.notifyBreaks)
            .putBoolean("reviews", a.notifyReviews)
            .putString("theme", a.theme)
            .putString("accent", a.accent)
            .putString("appJson", Json { encodeDefaults = true }.encodeToString(AppPrefs.serializer(), a.copy(llmKey = "")))
            .commit()
        // v6: the widgets read this copy; keep the just-written value (no stale cache, no re-read race)
        cachedApp = a
    }

    @Volatile private var cachedApp: AppPrefs? = null
    fun invalidate() { cachedApp = null }
    private val lenient = Json { ignoreUnknownKeys = true; encodeDefaults = true; coerceInputValues = true }
    /** synchronous copy of AppPrefs for receivers / widgets (I8: repaired field by field, raw kept, never a silent reset) */
    fun app(ctx: Context): AppPrefs = cachedApp ?: (sp(ctx).getString("appJson", null)?.let { raw ->
        val r = runCatching { TolerantJson.decode(lenient, AppPrefs.serializer(), raw) }.getOrNull()
        if (r == null || r.repaired || r.value == null) PrefsBackup.keep(ctx, "FocusState.appJson", raw, r?.droppedKeys.orEmpty())
        r?.value } ?: AppPrefs()).also { cachedApp = it }

    fun focusUntil(ctx: Context): Long = sp(ctx).getLong("until", 0L)
    fun isActive(ctx: Context): Boolean = System.currentTimeMillis() < focusUntil(ctx)
    fun setActive(ctx: Context, until: Long, blockId: Long) { sp(ctx).edit().putLong("until", until).putLong("block", blockId).apply() }
    fun activeBlock(ctx: Context): Long = sp(ctx).getLong("block", -1L)
    fun clear(ctx: Context) { sp(ctx).edit().putLong("until", 0L).apply() }
    fun bool(ctx: Context, k: String, def: Boolean = false) = sp(ctx).getBoolean(k, def)
    fun set(ctx: Context, k: String): Set<String> = sp(ctx).getStringSet(k, emptySet()) ?: emptySet()
    fun str(ctx: Context, k: String, def: String) = sp(ctx).getString(k, def) ?: def
    fun savePrevFilter(ctx: Context, f: Int) { sp(ctx).edit().putInt("prevFilter", f).apply() }
    fun prevFilter(ctx: Context): Int = sp(ctx).getInt("prevFilter", 1)
    fun setIntValue(ctx: Context, k: String, v: Int) { sp(ctx).edit().putInt(k, v).apply() }
    fun intValue(ctx: Context, k: String, d: Int) = sp(ctx).getInt(k, d)

    /** Study windows of today/tomorrow as "startMillis-endMillis" (for the notification filter in «blocks» mode). */
    fun setStudyWindows(ctx: Context, w: List<Pair<Long, Long>>) {
        sp(ctx).edit().putString("windows", w.joinToString(",") { "${it.first}-${it.second}" }).apply()
    }
    fun inStudyWindow(ctx: Context, now: Long = System.currentTimeMillis()): Boolean =
        (sp(ctx).getString("windows", "") ?: "").split(',').any { s ->
            val a = s.substringBefore('-').toLongOrNull(); val b = s.substringAfter('-').toLongOrNull()
            a != null && b != null && now in a until b
        }
}

/**
 * سرباز معلم: weekly cycle. Defaults are a typical rural posting (v8b: no personal places in source): Saturday leave home 05:30,
 * Sat–Wed at school and cooking there, Wednesday school ends 12:00 then back home, Thu–Fri at home.
 */
@kotlinx.serialization.Serializable
data class SoldierSettings(
    val enabled: Boolean = true,
    /** Iranian weekday index 1=شنبه .. 7=جمعه */
    val schoolDays: Set<Int> = setOf(1, 2, 3, 4, 5),
    val classStart: Int = 7 * 60 + 30,
    val classEnd: Int = 13 * 60 + 30,
    /** last school day (چهارشنبه) ends earlier */
    val lastDayEnd: Int = 12 * 60,
    /** Saturday: leave home */
    val leaveHome: Int = 5 * 60 + 30,
    val commuteMinutes: Int = 50,
    /** usual waiting for a ride (each direction) */
    val waitMinutes: Int = 60,
    /** stays at school Sat–Wed nights and cooks for himself */
    val staysAtSchool: Boolean = true,
    val wakeSchool: Int = 6 * 60,
    val wakeHome: Int = 7 * 60,
    val sleepSchool: Int = 22 * 60 + 30,
    val sleepHome: Int = 23 * 60,
    val breakfastMinutes: Int = 20,
    val lunchCookMinutes: Int = 45,
    val lunchEatMinutes: Int = 30,
    val dinnerStart: Int = 20 * 60,
    val dinnerCookMinutes: Int = 40,
    val napMinutes: Int = 30,
    /** study cap on school days / home days (minutes) */
    val schoolDayStudy: Int = 4 * 60 + 30,
    val homeDayStudy: Int = 9 * 60,
    /** short morning review before class (minutes, 0 = none) */
    val morningReview: Int = 20
)


/** v9: pure read-modify-write rule: no stored value → defaults; a stored value that fails to decode → error (never defaults) */
object SafeUpdate {
    class Corrupt : IllegalStateException("stored settings do not decode; not overwritten")
    fun <T> next(raw: String?, decode: (String) -> T?, defaults: T, f: (T) -> T): T {
        val cur = if (raw == null) defaults else decode(raw) ?: throw Corrupt()
        return f(cur)
    }
}

/** v8b: pure part of the API-key move (testable on the JVM): the AppPrefs to store and the key to encrypt, if any */
object ApiKeyMove {
    fun split(a: AppPrefs): Pair<AppPrefs, String?> = if (a.llmKey.isBlank()) a to null else a.copy(llmKey = "") to a.llmKey
}
