package com.example.ui.learn

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.ui.calm.CalmTheme
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * «شگرد حفظ فعل مضارع» (شش بخش + تمرین تسلط) و «همهٔ صیغه‌ها»: روشن/تیره ۴۱۱ و روشن ۳۲۰ (گوشی هانوفر).
 * خروجی: app/build/math-shots/mozare_*.png (artifact math-shots). فقط تست.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MozareTrickShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun set(content: @Composable () -> Unit) {
        rule.setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize().testTag("shot_root")) { content() } } } }
        }
        rule.waitForIdle()
    }

    private fun save(name: String) {
        rule.mainClock.advanceTimeBy(1500)
        rule.waitForIdle()
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun resetDrill() {
        val ctx = rule.activity
        MozareDrillStore.init(ctx)
        MozareDrillStore.cancelSession(ctx)
        MozareDrillStore.justFinished = false
    }

    private fun trick(name: String, pad: Int) {
        resetDrill()
        set { Column(Modifier.padding(pad.dp)) { MozareTrickCard(MozareTrick.HOME_LESSON, initiallyOpen = true) } }
        save(name)
    }

    @Test @Config(qualifiers = "w411dp-h6400dp-xhdpi")
    fun trick_light_411() = trick("mozare_trick_light_411", 16)

    @Test @Config(qualifiers = "w411dp-h6400dp-night-xhdpi")
    fun trick_dark_411() = trick("mozare_trick_dark_411", 16)

    @Test @Config(qualifiers = "w320dp-h8000dp-xhdpi")
    fun trick_light_320() = trick("mozare_trick_light_320", 8)

    /** تمرین: یک جواب غلط (هُوَ با «تـُ») ← کد درست + «دوباره می‌آید». */
    private fun drillMiss(name: String, pad: Int) {
        resetDrill()
        MozareDrillStore.startSession(rule.activity, MozareDrillData.items.indices.toList())
        set { Column(Modifier.padding(pad.dp)) { MozareDrillSection() } }
        rule.onNodeWithTag("mozare_drill_prefix_ت").performClick()
        rule.onNodeWithTag("mozare_drill_ending_0").performClick()
        save(name + "_question")
        rule.onNodeWithTag("mozare_drill_check").performClick()
        rule.waitForIdle()
        rule.onNodeWithTag("mozare_drill_wrong").assertExists()
        save(name + "_wrong")
    }

    @Test @Config(qualifiers = "w411dp-h1400dp-xhdpi")
    fun drill_light_411() = drillMiss("mozare_drill_light_411", 16)

    @Test @Config(qualifiers = "w411dp-h1400dp-night-xhdpi")
    fun drill_dark_411() = drillMiss("mozare_drill_dark_411", 16)

    @Test @Config(qualifiers = "w320dp-h1600dp-xhdpi")
    fun drill_light_320() = drillMiss("mozare_drill_light_320", 8)

    /** همهٔ ۱۴ صیغه درست ← پیام پایان و مرور بعدی. */
    @Test @Config(qualifiers = "w320dp-h1200dp-xhdpi")
    fun drill_finish_light_320() {
        resetDrill()
        MozareDrillStore.startSession(rule.activity, MozareDrillData.items.indices.toList())
        set { Column(Modifier.padding(8.dp)) { MozareDrillSection() } }
        repeat(14) {
            val item = MozareDrillData.items[MozareDrillStore.session!!.current!!]
            rule.onNodeWithTag("mozare_drill_prefix_${item.prefix}").performClick()
            rule.onNodeWithTag("mozare_drill_ending_${MozareDrillData.endings.indexOf(item.ending)}").performClick()
            rule.onNodeWithTag("mozare_drill_check").performClick()
            rule.waitForIdle()
            if (MozareDrillStore.session != null) rule.onNodeWithTag("mozare_drill_next_item").performClick()
            rule.waitForIdle()
        }
        rule.onNodeWithTag("mozare_drill_done").assertExists()
        save("mozare_drill_finish_light_320")
    }

    private fun overview(name: String, pad: Int, tense: SighaTense) {
        set { Column(Modifier.padding(pad.dp)) { SighaOverviewCard("ar1406-01-word-types-sigha", initiallyOpen = true) } }
        if (tense != SighaTense.MAZI) rule.onNodeWithTag("sigha_tense_${tense.name.lowercase()}").performClick()
        rule.waitForIdle()
        save(name)
    }

    @Test @Config(qualifiers = "w411dp-h2800dp-xhdpi")
    fun overview_mazi_light_411() = overview("mozare_sigha_mazi_light_411", 16, SighaTense.MAZI)

    @Test @Config(qualifiers = "w411dp-h2800dp-night-xhdpi")
    fun overview_mozare_dark_411() = overview("mozare_sigha_mozare_dark_411", 16, SighaTense.MOZARE)

    @Test @Config(qualifiers = "w320dp-h3200dp-xhdpi")
    fun overview_mozare_light_320() = overview("mozare_sigha_mozare_light_320", 8, SighaTense.MOZARE)

    @Test @Config(qualifiers = "w320dp-h1800dp-xhdpi")
    fun overview_amr_light_320() = overview("mozare_sigha_amr_light_320", 8, SighaTense.AMR)

    @Test @Config(qualifiers = "w320dp-h1800dp-xhdpi")
    fun overview_nahy_light_320() = overview("mozare_sigha_nahy_light_320", 8, SighaTense.NAHY)
}
