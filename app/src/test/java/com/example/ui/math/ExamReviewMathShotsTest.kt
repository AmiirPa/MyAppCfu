package com.example.ui.math

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.example.data.exam.ExamCatalog1406
import com.example.ui.calm.CalmTheme
import com.example.ui.design.AppDesignScope
import com.example.ui.exam.ExamReviewScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * تست تصویری صفحهٔ واقعی «مرور پاسخ‌ها»ی کنکور دی ۱۴۰۱ (همان صفحه‌ای که کاربر عکسش را فرستاد: سؤال ۱ ریاضی با
 * گزینه‌های «A ∩ (B ∪ C)»، «(A − (A − B)) ∪ (A − (A − C))» و پاسخ تشریحی «A − (A − C) = A ∩ C»).
 *
 * Visual regression of the real ExamReviewScreen composable on the real app stack (MyApplicationTheme → CalmTheme →
 * AppDesignScope, app font) in light and dark, on a small (360 dp) and a large (840 dp) screen. The PNGs go to
 * app/build/math-shots/exam_review_*.png (CI artifact «math-shots») for before/after review.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ExamReviewMathShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun render(name: String) {
        val set = ExamCatalog1406.byId("k1402_dey")
        assertNotNull("exam set k1402_dey (دی ۱۴۰۱) must exist", set)
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    AppDesignScope {
                        Surface(color = MaterialTheme.colorScheme.background) {
                            ExamReviewScreen(set!!, answers = emptyMap(), marked = emptySet(), onBack = {}, onOpenLesson = {})
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        val bmp = rule.runOnUiThread {
            val root = rule.activity.window.decorView
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        }
        System.getProperty("user.dir")?.let { File(it, "build/math-shots") }?.let { dir ->
            dir.mkdirs()
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        // raw LaTeX is never part of what the screen shows
        assertTrue(rule.onAllNodesWithText("\\(", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(rule.onAllNodesWithText("\\frac", substring = true).fetchSemanticsNodes().isEmpty())
    }

    @Test @Config(qualifiers = "w360dp-h1400dp-xxhdpi")
    fun light360() = render("exam_review_light_360")

    @Test @Config(qualifiers = "w360dp-h1400dp-night-xxhdpi")
    fun dark360() = render("exam_review_dark_360")

    @Test @Config(qualifiers = "w840dp-h1200dp-xhdpi")
    fun light840() = render("exam_review_light_840")

    @Test @Config(qualifiers = "w840dp-h1200dp-night-xhdpi")
    fun dark840() = render("exam_review_dark_840")
}
