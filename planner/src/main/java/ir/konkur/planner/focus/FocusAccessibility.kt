package ir.konkur.planner.focus

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import ir.konkur.engine.GuardRules
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.notify.ToneCenter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * v7 distraction blocker. During a study block (GuardStore windows, written at every reschedule — survives reboot)
 * an app on the block list, a blocked site in a browser, or (with «قفل سخت») a settings screen that could defeat the
 * lock is covered by the full-screen [BlockScreen]. Breaks are free. Phone, SMS and the clock are always allowed.
 * What is read: the package of the front window; in browsers only the address-bar text (by view id); in settings /
 * installer / wellbeing only the visible text of that screen to recognise this app's own pages. Nothing is stored or sent.
 */
class FocusAccessibility : AccessibilityService() {
    private var overlay: View? = null
    private var overlayFor: String? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var lastPkg: String? = null
    private var lastCheck = 0L

    companion object {
        @Volatile var running = false
        /** kept for older callers */
        fun blocked(ctx: android.content.Context, pkg: String): Boolean =
            GuardRules.decide(System.currentTimeMillis(), pkg, ctx.packageName, GuardStore.windows(ctx), GuardStore.state(ctx)) is GuardRules.Decision.Block
    }

    override fun onServiceConnected() { running = true }
    override fun onDestroy() { running = false; remove(); super.onDestroy() }
    override fun onInterrupt() {}

    private fun url(root: AccessibilityNodeInfo?, pkg: String): String? {
        root ?: return null
        for (id in GuardRules.BROWSERS[pkg].orEmpty()) {
            val n = runCatching { root.findAccessibilityNodeInfosByViewId("$pkg:id/$id") }.getOrNull()?.firstOrNull() ?: continue
            val t = n.text?.toString(); if (!t.isNullOrBlank()) return t
        }
        return null
    }

    private fun texts(root: AccessibilityNodeInfo?, max: Int = 80): List<String> {
        val out = ArrayList<String>(); root ?: return out
        val q = ArrayDeque<AccessibilityNodeInfo>(); q.add(root)
        while (q.isNotEmpty() && out.size < max) {
            val n = q.removeFirst()
            n.text?.toString()?.takeIf { it.isNotBlank() }?.let { out += it }
            n.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let { out += it }
            for (i in 0 until n.childCount) n.getChild(i)?.let { q.add(it) }
        }
        return out
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        e ?: return
        val pkg = e.packageName?.toString() ?: return
        if (pkg == packageName) { if (overlay == null) return; return }
        val now = System.currentTimeMillis()
        val isState = e.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        val watchContent = pkg in GuardRules.BROWSERS || pkg in GuardRules.SETTINGS_PKGS
        if (!isState && !(watchContent && now - lastCheck > 600)) return
        lastCheck = now
        val windows = GuardStore.windows(this)
        val st = GuardStore.state(this)
        if (GuardRules.current(now, windows) == null) { remove(); return }       // breaks are free
        val root = if (watchContent) runCatching { rootInActiveWindow }.getOrNull() else null
        val u = if (pkg in GuardRules.BROWSERS) url(root, pkg) else null
        val kind = if (st.hard && pkg in GuardRules.SETTINGS_PKGS)
            GuardRules.classifySettings(pkg, texts(root), GuardStore.labels(this), GuardStore.serviceLabel(this)) else GuardRules.SettingsKind.NONE
        when (val d = GuardRules.decide(now, pkg, packageName, windows, st, u, kind)) {
            is GuardRules.Decision.Allow -> { if (isState && pkg != lastPkg && pkg !in GuardRules.ALWAYS) remove(); lastPkg = pkg }
            is GuardRules.Decision.Block -> {
                lastPkg = pkg
                if (overlay != null && overlayFor == d.what) return
                performGlobalAction(GLOBAL_ACTION_HOME)
                GuardStore.countAttempt(this, d.what)
                val label = when {
                    d.reason == "web" -> d.what
                    d.reason.startsWith("settings") -> "این صفحه‌ی تنظیمات"
                    else -> runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
                }
                scope.launch {
                    val line = runCatching { ToneCenter.onBlockedApp(this@FocusAccessibility, d.window.blockId) }.getOrDefault("برگرد سر درس؛ این چند دقیقه می‌گذره")
                    runCatching { KonkurApp.repo.event("focus_block", d.window.blockId, extra = d.what) }
                    withContext(Dispatchers.Main) { show(d, label, line) }
                }
            }
        }
    }

    private fun show(d: GuardRules.Decision.Block, label: String, line: String) {
        remove()
        val wm = getSystemService(WindowManager::class.java)
        val dark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val st = GuardStore.state(this)
        val v = BlockScreen(this, dark, d.window.title, label, d.window.end, line, GuardRules.exits(st, GuardStore.today()),
            onBack = {
                GuardStore.countReturn(this); remove()
                startActivity(ir.konkur.planner.PlannerEntry.intent(this).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK; putExtra("route", "focus/${d.window.blockId}") })
            },
            onFreePass = {
                GuardRules.useFreePass(GuardStore.state(this), System.currentTimeMillis(), GuardStore.today())?.let { GuardStore.save(this, it) }
                remove()
            },
            onExit = { remove() })
        val lp = WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.OPAQUE)
        runCatching { wm.addView(v, lp); overlay = v; overlayFor = d.what }
    }

    private fun remove() {
        overlay?.let { v -> runCatching { getSystemService(WindowManager::class.java).removeView(v) } }
        overlay = null; overlayFor = null
    }
}
