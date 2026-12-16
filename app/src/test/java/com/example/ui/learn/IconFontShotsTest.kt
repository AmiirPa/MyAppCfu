package com.example.ui.learn

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.example.data.figures.ArabicFigures1406
import com.example.ui.calm.CalmTheme
import com.example.ui.components.LessonFigureCard
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * همان صفحهٔ گزارش کاربر: «پایه از صفر ۸ — فعل مضارع»، گام ۳ (کارت‌های ۱۴ صیغهٔ «تَذْهَبُ»)، و آدمک‌ها در همهٔ اندازه‌ها.
 * خروجی: app/build/math-shots/iconfont_*.png (artifact math-shots). فقط تست؛ چیزی در برنامه عوض نمی‌کند.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconFontShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun shoot(name: String, content: @Composable () -> Unit) {
        rule.setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize().testTag("shot_root")) { content() } } } }
        }
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(2000)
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

    private val mozare get() = ArabicFigures1406.figures.first { it.id == "arabic0-00-paye-08-mozare-fig1" }

    @Test @Config(qualifiers = "w411dp-h3200dp-night-xxhdpi")
    fun mozare_cards_dark_411() = shoot("iconfont_mozare_cards_dark_411") { Box(Modifier.padding(16.dp)) { LessonFigureCard(mozare) } }

    @Test @Config(qualifiers = "w411dp-h3200dp-xxhdpi")
    fun mozare_cards_light_411() = shoot("iconfont_mozare_cards_light_411") { Box(Modifier.padding(16.dp)) { LessonFigureCard(mozare) } }

    @Test @Config(qualifiers = "w320dp-h4200dp-xhdpi")
    fun mozare_cards_light_320() = shoot("iconfont_mozare_cards_light_320") { Box(Modifier.padding(8.dp)) { LessonFigureCard(mozare) } }

    @Test @Config(qualifiers = "w411dp-h1600dp-xxhdpi")
    fun pictograms_all_sizes() = shoot("iconfont_pictograms_xxhdpi") {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (u in listOf(12, 14, 22, 26, 34)) {
                Text("unit ${u}dp", style = MaterialTheme.typography.labelLarge)
                for (g in 0..2) Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (g < 2) for (n in 1..3) GenderPictogram(n, g, unit = u.dp)
                    else { GenderPictogram(1, 2, unit = u.dp); GenderPictogram(2, 2, unit = u.dp) }
                }
            }
        }
    }
}
