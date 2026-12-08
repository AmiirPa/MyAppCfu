package ir.konkur.planner.shots

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.*
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.ui.MainViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * v10 «after» screenshots: Home, the four plan modes, «بیشتر», «ظاهر برنامه» (theme tiles) and the stats view in the
 * light, dark and colourful («رنگارنگ», «شفق») themes, plus Home / روز / بیشتر at font scale 1.3.
 * PNGs: dist/v9-screens/screen_after_<screen>_<theme>[_large].png
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = KonkurApp::class, qualifiers = "fa-w360dp-h780dp-xxhdpi", shadows = [FixVirtualDeviceManager::class])
class V10Shots {
    private val app: KonkurApp get() = ApplicationProvider.getApplicationContext()
    private val out = File(System.getProperty("konkur.v9screens") ?: "/workspace/konkur/dist/v9-screens").also { it.mkdirs() }
    private fun dp(v: Float) = (v * app.resources.displayMetrics.density).toInt()

    /** one Compose frame per round (paused looper); AutoText needs up to ~10 frames to shrink a long line to fit */
    private fun settle(n: Int = 6) = repeat(n) {
        Thread.sleep(40)
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(34))
        val lp = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        var k = 0
        while (!lp.isIdle && k++ < 4000) lp.runOneTask()
    }

    private fun vm(): MainViewModel {
        runBlocking {
            val base = UserProfile.applyPreset(UserProfile(target = ir.konkur.engine.Target.BOTH, onboardingDone = true), Preset.SOLDIER_TEACHER)
            app.repo.prefs.setProfile(base)
            app.repo.replan()
        }
        settle(5)
        return MainViewModel(app)
    }

    private fun shot(name: String, theme: String, hDp: Float = 780f, scale: Float = 1f, content: @androidx.compose.runtime.Composable () -> Unit) {
        val dark = theme == "dark" || theme == "aurora"
        RuntimeEnvironment.setQualifiers(if (dark) "+night" else "+notnight")
        val ctl = org.robolectric.Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        val act = ctl.get()
        val cv = androidx.compose.ui.platform.ComposeView(act)
        act.setContentView(cv)
        cv.setContent { ir.konkur.planner.ui.theme.KonkurTheme(theme = theme, fontScale = scale) { content() } }
        settle(45)
        val v = act.window.decorView
        val w = dp(360f); val h = dp(hDp)
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)); v.layout(0, 0, w, h)
        settle(20)
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b); v.draw(c)
        File(out, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        b.recycle()
        cv.disposeComposition()
        runCatching { ctl.pause().stop().destroy() }
    }

    private fun mode(id: String) { runBlocking { app.repo.prefs.updateApp { it.copy(planView = id) } }; settle(2) }

    @Test fun afterScreens() {
        val vm = vm()
        for (theme in listOf("light", "dark", "vivid", "aurora")) {
            val t = when (theme) { "vivid" -> "colorful"; "aurora" -> "colorful_dark"; else -> theme }
            shot("screen_after_home_$t", theme) { ir.konkur.planner.ui.screens.HomeScreen(vm) {} }
            for (m in listOf("list", "day", "week", "month")) {
                mode(m)
                shot("screen_after_plan_${m}_$t", theme) { ir.konkur.planner.ui.screens.PlanScreen(vm) {} }
            }
            shot("screen_after_settings_$t", theme, 1100f) { ir.konkur.planner.ui.screens.MoreScreen(vm) {} }
            shot("screen_after_appearance_$t", theme, 1100f) { ir.konkur.planner.ui.screens.AppearanceScreen(vm) {} }
            shot("screen_after_stats_$t", theme, 1300f) { ir.konkur.planner.ui.screens.StatsScreen(vm) {} }
        }
        // large font (1.3×): nothing may clip
        mode("day")
        shot("screen_after_home_light_large", "light", scale = 1.3f) { ir.konkur.planner.ui.screens.HomeScreen(vm) {} }
        shot("screen_after_plan_day_light_large", "light", scale = 1.3f) { ir.konkur.planner.ui.screens.PlanScreen(vm) {} }
        mode("list")
        shot("screen_after_plan_list_light_large", "light", scale = 1.3f) { ir.konkur.planner.ui.screens.PlanScreen(vm) {} }
        shot("screen_after_settings_light_large", "light", 1100f, 1.3f) { ir.konkur.planner.ui.screens.MoreScreen(vm) {} }
        shot("screen_after_stats_light_large", "light", 1300f, 1.3f) { ir.konkur.planner.ui.screens.StatsScreen(vm) {} }
        assertTrue(File(out, "screen_after_plan_month_light.png").length() > 10_000)
    }
}
