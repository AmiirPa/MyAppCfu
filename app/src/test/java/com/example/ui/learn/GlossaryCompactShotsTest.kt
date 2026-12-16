package com.example.ui.learn

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.calm.CalmTheme
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * «کلمه‌های تازه» در کارت «خیلی ساده» درس ریاضی و آمار ۱ (math1-r1-adad-kasr-darsad)، روشن/تاریک، ۴۱۱dp و ۳۲۰dp.
 * تصویرها: app/build/math-shots/glossary_*.png (آرتیفکت math-shots). نسخهٔ «open» اولین کلمه را با لمس باز می‌کند.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GlossaryCompactShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val lessonId = "math1-r1-adad-kasr-darsad"

    private fun shoot(name: String, openFirst: Boolean = false) {
        org.junit.Assume.assumeTrue(com.example.data.curriculum.SimpleLayer1406.forLesson(lessonId) != null)
        val l = FlashcardAndQuizBank.getEnrichedLesson(FlashcardAndQuizBank.allLessons.first { it.id == lessonId })
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
                            SimpleLayerCard(l)
                        }
                    }
                }
            }
        }
        rule.waitUntil(60_000) { rule.onAllNodesWithTag("simple_glossary_term", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        if (openFirst) {
            rule.onAllNodesWithTag("simple_glossary_term", useUnmergedTree = true)[0].performClick()
        }
        rule.mainClock.advanceTimeBy(1000)
        rule.waitForIdle()
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "glossary_$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        assertTrue(rule.onAllNodesWithTag("simple_glossary", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
    }

    @Test @Config(qualifiers = "w411dp-h2200dp-xhdpi")
    fun light_411() = shoot("math1_light_411")

    @Test @Config(qualifiers = "w411dp-h2200dp-night-xhdpi")
    fun dark_411() = shoot("math1_dark_411")

    @Test @Config(qualifiers = "w320dp-h2600dp-xhdpi")
    fun light_320() = shoot("math1_light_320")

    @Test @Config(qualifiers = "w320dp-h2600dp-night-xhdpi")
    fun dark_320() = shoot("math1_dark_320")

    @Test @Config(qualifiers = "w411dp-h2200dp-xhdpi")
    fun open_light_411() = shoot("math1_open_light_411", openFirst = true)

    @Test @Config(qualifiers = "w320dp-h2600dp-night-xhdpi")
    fun open_dark_320() = shoot("math1_open_dark_320", openFirst = true)
}
