package ir.konkur.planner.shots

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import ir.konkur.engine.*
import ir.konkur.planner.KonkurApp
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.data.DayTime
import ir.konkur.planner.ui.MainViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * v9 row 50 «before»: the v8 Home (test-only copy, ui/screens/V8HomeBefore.kt) rendered with the same real app,
 * database and default plan as the «after» shots → dist/v9-screens/screen_before_home_<light|dark>.png
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = KonkurApp::class, qualifiers = "fa-w360dp-h780dp-xxhdpi", shadows = [FixVirtualDeviceManager::class])
class V9BeforeShots {
    private val app: KonkurApp get() = ApplicationProvider.getApplicationContext()
    private val out = File(System.getProperty("konkur.v9screens") ?: "/workspace/konkur/dist/v9-screens").also { it.mkdirs() }
    private fun dp(v: Float) = (v * app.resources.displayMetrics.density).toInt()

    /** bounded: a screen that keeps re-composing (ticking clock, endless animation) can't hang the run — at most
     *  [V9ScreensTest.MAX_TASKS] main-looper tasks per step (the unbounded idleMainLooper hung 25 min on the old Home, 2026-12-03) */
    private fun settle(n: Int = 6) = repeat(n) {
        Thread.sleep(120)
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(50))
        val lp = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        var k = 0
        while (!lp.isIdle && k++ < V9ScreensTest.MAX_TASKS) lp.runOneTask()
        if (k >= V9ScreensTest.MAX_TASKS) println("SETTLE cap reached (screen keeps scheduling work)")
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

    private fun shot(name: String, dark: Boolean, hDp: Float = 780f, content: @androidx.compose.runtime.Composable () -> Unit) {
        RuntimeEnvironment.setQualifiers(if (dark) "+night" else "+notnight")
        val ctl = org.robolectric.Robolectric.buildActivity(androidx.activity.ComponentActivity::class.java).setup()
        val act = ctl.get()
        val cv = androidx.compose.ui.platform.ComposeView(act)
        act.setContentView(cv)
        cv.setContent {
            ir.konkur.planner.ui.theme.KonkurTheme(theme = if (dark) "dark" else "light") {
                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
                    androidx.compose.material3.Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) { content() }
                }
            }
        }
        settle(7)
        val v = act.window.decorView
        val w = dp(360f); val h = dp(hDp)
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY)); v.layout(0, 0, w, h)
        settle(1)
        val b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); val c = Canvas(b); c.drawColor(if (dark) 0xFF101114.toInt() else Color.WHITE); v.draw(c)
        File(out, "$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        // a screen with an endless animation keeps scheduling frames: stop its composition BEFORE the next activity's
        // setup() idles the main looper (that idle hung 2026-12-03), then tear the activity down
        cv.disposeComposition()
        runCatching { ctl.pause().stop().destroy() }
    }

    @Test fun beforeHome() {
        val vm = vm()
        for (dark in listOf(false, true)) shot("screen_before_home_${if (dark) "dark" else "light"}", dark) { ir.konkur.planner.ui.screens.HomeScreenV8Before(vm) {} }
        assertTrue(File(out, "screen_before_home_light.png").length() > 10_000)
    }
}
