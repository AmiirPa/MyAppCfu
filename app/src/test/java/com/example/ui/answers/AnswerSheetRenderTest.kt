package com.example.ui.answers

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.dp
import com.example.data.exam.ExamCatalog1406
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
 * پاسخ‌نامهٔ تمیز روی پشتهٔ واقعی اپ (سؤال ۱ ریاضی دی ۱۴۰۱ که کاربر عکسش را فرستاد): شکل ون هاشوری،
 * گزینهٔ درست سبز و انتخاب غلط قرمز، تراشهٔ «پاسخ درست»، گام‌های راه حل و منبع بدون پیوند.
 * تصویرها در app/build/math-shots/answer_sheet_*.png (آرتیفکت math-shots در CI).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AnswerSheetRenderTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val ids = listOf("q_real_1402_dey_fill_math_001", "q_real_1404_tir_math_01", "q_real_1404_ord_math_02")

    private fun render(name: String) {
        val items = ExamCatalog1406.allRealPapers.flatMap { it.questions }.filter { it.id in ids }.distinctBy { it.id }
        assertTrue("questions found: ${items.map { it.id }}", items.size == ids.size)
        rule.setContent {
            MyApplicationTheme {
                CalmTheme {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        Column(
                            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items.forEach { q ->
                                QuestionStem(q.id, q.questionText, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                                val mine = (q.correctOptionIndex + 1) % 4
                                q.options.forEachIndexed { i, o ->
                                    ReviewOptionRow(i + 1, o, isCorrect = i == q.correctOptionIndex, isMine = i == mine)
                                }
                                HorizontalDivider()
                                AnswerSheetBlock(q.zeroLevelSolution, q.shortcutTechnique, q.correctOptionIndex)
                                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                            }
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
        // هیچ متن نمایشی پیوند خام ندارد و «نکتهٔ سریع: کلید رسمی» تکراری نیست
        assertTrue(rule.onAllNodesWithText("http", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(rule.onAllNodesWithText("نکتهٔ سریع", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(rule.onAllNodesWithText("پاسخ درست: گزینهٔ", substring = true).fetchSemanticsNodes().size == ids.size)
        // شکل ون رسم شده و توصیف متنی فقط برای TalkBack است
        assertTrue(rule.onAllNodesWithContentDescription("شکل سؤال", substring = true).fetchSemanticsNodes().size == ids.size)
        assertTrue(rule.onAllNodesWithText("توصیف شکل", substring = true).fetchSemanticsNodes().isEmpty())
    }

    @Test @Config(qualifiers = "w411dp-h3200dp-xhdpi")
    fun light() = render("answer_sheet_light_411")

    @Test @Config(qualifiers = "w411dp-h3200dp-night-xhdpi")
    fun dark() = render("answer_sheet_dark_411")
}
