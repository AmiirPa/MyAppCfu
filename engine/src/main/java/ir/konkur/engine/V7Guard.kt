package ir.konkur.engine

import kotlinx.serialization.Serializable

/**
 * v7 distraction blocker — pure decisions (no Android): which app / web page / settings screen is blocked right now,
 * what exits the block screen offers, the «قفل سخت» 24-hour cooldown, and the daily attempt counter.
 * The Android side (FocusAccessibility + UsageStats fallback) only collects the package, the browser URL-bar text and
 * the settings screen's visible text, then asks [GuardRules.decide].
 */
object GuardRules {
    /** prefilled block list (user-editable) */
    val DEFAULT_APPS = listOf(
        "com.instagram.android", "com.instagram.lite", "com.instagram.barcelona",
        "com.twitter.android", "com.twitter.android.lite",
        "org.telegram.messenger", "org.telegram.messenger.web", "org.thunderdog.challegram", "org.telegram.plus", "ir.ilmili.telegraph",
        "org.telegram.mdgram", "nekox.messenger", "tw.nekomimi.nekogram", "com.exteragram.messenger",
        "com.openai.chatgpt", "com.google.android.apps.bard", "com.google.android.apps.gemini",
        "com.anthropic.claude", "ai.perplexity.app.android", "com.microsoft.copilot", "com.deepseek.chat", "ai.x.grok",
        "com.mistral.lechat", "com.poe.android",
        "com.zhiliaoapp.musically", "com.ss.android.ugc.trill", "com.google.android.youtube", "com.whatsapp",
        "com.snapchat.android", "com.facebook.katana", "ir.eitaa.messenger", "app.rbmain.a", "ir.resaneh1.iptv", "com.aparat"
    )
    /** web versions blocked inside browsers in «قفل سخت» (and in normal mode too when the browser shows them) */
    val DEFAULT_DOMAINS = listOf(
        "instagram.com", "x.com", "twitter.com", "web.telegram.org", "t.me", "telegram.org",
        "chatgpt.com", "chat.openai.com", "gemini.google.com", "bard.google.com", "claude.ai", "perplexity.ai",
        "copilot.microsoft.com", "chat.deepseek.com", "grok.com", "poe.com", "chat.mistral.ai",
        "tiktok.com", "youtube.com", "m.youtube.com", "web.whatsapp.com", "facebook.com", "aparat.com", "web.eitaa.com", "web.rubika.ir"
    )
    /** browsers and the id of their address bar (read only in these apps, only the address text) */
    val BROWSERS = mapOf(
        "com.android.chrome" to listOf("url_bar", "search_box_text"),
        "com.chrome.beta" to listOf("url_bar"), "com.chrome.dev" to listOf("url_bar"),
        "com.sec.android.app.sbrowser" to listOf("location_bar_edit_text", "custom_tab_toolbar_url_bar_text"),
        "com.sec.android.app.sbrowser.beta" to listOf("location_bar_edit_text"),
        "org.mozilla.firefox" to listOf("mozac_browser_toolbar_url_view", "url_bar_title"),
        "com.opera.browser" to listOf("url_field"), "com.opera.mini.native" to listOf("url_field"),
        "com.brave.browser" to listOf("url_bar"), "com.microsoft.emmx" to listOf("url_bar"),
        "com.vivaldi.browser" to listOf("url_bar"), "com.duckduckgo.mobile.android" to listOf("omnibarTextInput"),
        "com.kiwibrowser.browser" to listOf("url_bar"), "com.mi.globalbrowser" to listOf("url")
    )
    /** always allowed: phone, SMS, clock, system UI, launchers, this app */
    val ALWAYS = setOf(
        "com.android.dialer", "com.google.android.dialer", "com.samsung.android.dialer", "com.android.phone", "com.android.server.telecom",
        "com.android.incallui", "com.samsung.android.incallui", "com.android.mms", "com.google.android.apps.messaging", "com.samsung.android.messaging",
        "com.android.deskclock", "com.google.android.deskclock", "com.sec.android.app.clockpackage",
        "com.android.systemui", "com.sec.android.app.launcher", "com.google.android.apps.nexuslauncher", "com.android.launcher3",
        "com.android.emergency", "com.samsung.android.emergency", "com.google.android.inputmethod.latin", "com.samsung.android.honeyboard"
    )
    val SETTINGS_PKGS = setOf("com.android.settings", "com.samsung.android.settings", "com.google.android.permissioncontroller",
        "com.android.permissioncontroller", "com.samsung.accessibility", "com.google.android.apps.wellbeing",
        "com.samsung.android.forest", "com.android.packageinstaller", "com.google.android.packageinstaller", "com.samsung.android.lool",
        "com.samsung.android.sm.devicesecurity")
    val WELLBEING_PKGS = setOf("com.google.android.apps.wellbeing", "com.samsung.android.forest")
    val PACKAGE_INSTALLER = setOf("com.android.packageinstaller", "com.google.android.packageinstaller")

    enum class SettingsKind { NONE, APP_INFO_SELF, ACCESSIBILITY_SELF, DEVICE_ADMIN, WELLBEING, UNINSTALL_SELF, OTHER }

    /**
     * Classifies a settings window from its package and visible text. [appLabels] = this app's names (fa + en).
     * Only text of settings / installer / wellbeing windows is ever looked at.
     */
    fun classifySettings(pkg: String, texts: List<String>, appLabels: List<String>, serviceLabel: String): SettingsKind {
        if (pkg !in SETTINGS_PKGS) return SettingsKind.NONE
        if (pkg in WELLBEING_PKGS) return SettingsKind.WELLBEING
        val all = texts.joinToString("\n")
        val mentionsApp = appLabels.any { it.isNotBlank() && all.contains(it) }
        val admin = listOf("Device admin", "device admin", "سرپرست دستگاه", "مدیر دستگاه", "برنامه‌های سرپرست", "Device administrator")
        if (admin.any { all.contains(it) }) return SettingsKind.DEVICE_ADMIN
        if (pkg in PACKAGE_INSTALLER && mentionsApp) return SettingsKind.UNINSTALL_SELF
        if (all.contains(serviceLabel) || (mentionsApp && listOf("Accessibility", "دسترس‌پذیری", "Installed apps", "Installed services", "سرویس‌های نصب‌شده").any { all.contains(it) }))
            return SettingsKind.ACCESSIBILITY_SELF
        val appInfo = listOf("Force stop", "توقف اجباری", "Uninstall", "حذف نصب", "App info", "اطلاعات برنامه", "Clear data", "پاک کردن داده")
        if (mentionsApp && appInfo.any { all.contains(it) }) return SettingsKind.APP_INFO_SELF
        if (listOf("Digital Wellbeing", "سلامت دیجیتال", "Focus mode", "App timers").any { all.contains(it) } && mentionsApp) return SettingsKind.WELLBEING
        return SettingsKind.OTHER
    }

    /** host of a URL-bar text («https://www.instagram.com/x», «instagram.com», «m.x.com»), or null */
    fun host(url: String?): String? {
        val t = url?.trim()?.lowercase() ?: return null
        if (t.isEmpty() || t.contains(' ')) return null
        val noScheme = t.substringAfter("://")
        val h = noScheme.substringBefore('/').substringBefore('?').substringBefore('#').substringBefore(':').removePrefix("www.")
        return h.takeIf { it.contains('.') }
    }
    fun domainBlocked(url: String?, domains: List<String>): Boolean {
        val h = host(url) ?: return false
        return domains.any { d -> h == d || h.endsWith(".$d") }
    }

    /** a study block on the plan (wall-clock ms); breaks are the gaps between blocks */
    data class Window(val start: Long, val end: Long, val blockId: Long, val title: String)

    @Serializable
    data class State(
        val enabled: Boolean = true,
        val apps: List<String> = DEFAULT_APPS,
        val domains: List<String> = DEFAULT_DOMAINS,
        /** strict: «خروج» needs a 30-second hold */
        val strict: Boolean = true,
        /** «قفل سخت»: no exit at all during a block, browsers + settings guarded */
        val hard: Boolean = false,
        val freePassPerDay: Int = 2,
        val freePassMinutes: Int = 5,
        /** epochDay → passes used */
        val freePassUsed: Map<Long, Int> = emptyMap(),
        val freePassUntil: Long = 0L,
        /** pending relaxations (hard off / list removals), applied after 24 h and never during a block */
        val pending: List<Pending> = emptyList()
    )

    @Serializable
    data class Pending(val kind: String, val requestedAt: Long, val effectiveAt: Long, val apps: List<String> = emptyList(), val domains: List<String> = emptyList())

    sealed class Decision {
        data class Allow(val reason: String) : Decision()
        data class Block(val what: String, val window: Window, val reason: String) : Decision()
    }

    fun current(now: Long, windows: List<Window>): Window? = windows.firstOrNull { now >= it.start && now < it.end }
    fun nextBreakAt(now: Long, windows: List<Window>): Long? = current(now, windows)?.end

    /**
     * The one decision. [url] = address-bar text when [pkg] is a browser; [settings] = classified settings screen.
     */
    fun decide(now: Long, pkg: String, ownPkg: String, windows: List<Window>, s: State, url: String? = null,
               settings: SettingsKind = SettingsKind.NONE): Decision {
        if (!s.enabled) return Decision.Allow("off")
        if (pkg == ownPkg) return Decision.Allow("own")
        if (pkg in ALWAYS) return Decision.Allow("always")
        val w = current(now, windows) ?: return Decision.Allow("break")       // breaks and free time are free
        if (!s.hard && now < s.freePassUntil) return Decision.Allow("free_pass")
        if (pkg in s.apps) return Decision.Block(pkg, w, "app")
        if (pkg in BROWSERS && domainBlocked(url, s.domains)) return Decision.Block(host(url) ?: pkg, w, "web")
        if (s.hard) when (settings) {
            SettingsKind.APP_INFO_SELF, SettingsKind.ACCESSIBILITY_SELF, SettingsKind.DEVICE_ADMIN, SettingsKind.WELLBEING, SettingsKind.UNINSTALL_SELF ->
                return Decision.Block(pkg, w, "settings_" + settings.name.lowercase())
            else -> {}
        }
        return Decision.Allow("not_listed")
    }

    /** exits the block screen offers */
    data class Exits(val freePass: Boolean, val freePassLeft: Int, val holdSeconds: Int, val exitButton: Boolean)
    fun exits(s: State, day: Long): Exits {
        if (s.hard) return Exits(false, 0, 0, false)
        val left = (s.freePassPerDay - (s.freePassUsed[day] ?: 0)).coerceAtLeast(0)
        return Exits(left > 0, left, if (s.strict) 30 else 0, true)
    }
    fun useFreePass(s: State, now: Long, day: Long): State? {
        if (!exits(s, day).freePass) return null
        return s.copy(freePassUsed = (s.freePassUsed + (day to (s.freePassUsed[day] ?: 0) + 1)).filterKeys { it >= day - 30 },
            freePassUntil = now + s.freePassMinutes * 60_000L)
    }

    /* ---------------- «قفل سخت» cooldown ---------------- */
    const val COOLDOWN_MS = 24 * 3600_000L

    /** turning hard mode ON, adding apps / sites: stricter → immediate. Turning it OFF, removing items: 24 h later. */
    fun setHard(s: State, on: Boolean, now: Long): State =
        if (on) s.copy(hard = true, pending = s.pending.filter { it.kind != "hard_off" })
        else if (!s.hard) s
        else s.copy(pending = s.pending.filter { it.kind != "hard_off" } + Pending("hard_off", now, now + COOLDOWN_MS))

    /** the blocker switch: on is immediate; off in «قفل سخت» waits 24 h like every other relaxation */
    fun setEnabled(s: State, on: Boolean, now: Long): State =
        if (on) s.copy(enabled = true, pending = s.pending.filter { it.kind != "off" })
        else if (!s.hard) s.copy(enabled = false)
        else s.copy(pending = s.pending.filter { it.kind != "off" } + Pending("off", now, now + COOLDOWN_MS))

    fun editList(s: State, apps: List<String>, domains: List<String>, now: Long): State {
        val addedApps = apps - s.apps.toSet(); val addedDomains = domains - s.domains.toSet()
        val removedApps = s.apps - apps.toSet(); val removedDomains = s.domains - domains.toSet()
        var r = s.copy(apps = s.apps + addedApps, domains = s.domains + addedDomains)
        if (!s.hard) return r.copy(apps = apps.distinct(), domains = domains.distinct())   // not locked: edits apply now
        if (removedApps.isNotEmpty() || removedDomains.isNotEmpty())
            r = r.copy(pending = r.pending + Pending("remove", now, now + COOLDOWN_MS, removedApps, removedDomains))
        return r
    }

    /** applies every pending relaxation that is due, never inside a study block */
    fun applyDue(s: State, now: Long, windows: List<Window>): State {
        if (current(now, windows) != null) return s
        var r = s
        val due = s.pending.filter { now >= it.effectiveAt }
        for (p in due) r = when (p.kind) {
            "hard_off" -> r.copy(hard = false)
            "off" -> r.copy(enabled = false)
            "remove" -> r.copy(apps = r.apps - p.apps.toSet(), domains = r.domains - p.domains.toSet())
            else -> r
        }
        return r.copy(pending = s.pending - due.toSet())
    }
    fun cancelPending(s: State) = s.copy(pending = emptyList())

    /* ---------------- daily stats ---------------- */
    /** minutes each «برگرد سر درس» is counted as (shown as «حدود» in the report) */
    const val MINUTES_PER_RETURN = 5
    @Serializable data class DayStat(val attempts: Int = 0, val returns: Int = 0, val byApp: Map<String, Int> = emptyMap()) {
        val minutesSaved: Int get() = returns * MINUTES_PER_RETURN
    }
    fun countAttempt(d: DayStat, what: String) = d.copy(attempts = d.attempts + 1, byApp = d.byApp + (what to (d.byApp[what] ?: 0) + 1))
    fun countReturn(d: DayStat) = d.copy(returns = d.returns + 1)

    /** report line (never shaming) */
    fun reportLine(d: DayStat): String = when {
        d.attempts == 0 -> "امروز هیچ برنامه‌ای جلوی درس رو نگرفت"
        d.returns == 0 -> "${Fa.digits(d.attempts)} بار جلوی حواس‌پرتی گرفته شد"
        else -> "${Fa.digits(d.attempts)} بار جلوی حواس‌پرتی گرفته شد · حدود ${Fa.digits(d.minutesSaved)} دقیقه برگشتی سر درس"
    }
}
