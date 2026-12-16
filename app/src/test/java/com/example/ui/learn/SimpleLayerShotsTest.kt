package com.example.ui.learn

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.CalmTheme
import com.example.ui.calm.LessonReaderScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * «خیلی ساده»: تصویر خوانندهٔ درس (بالای درس) و خود کارت (کامل) در ۴۱۱dp روشن.
 * تصویرها در app/build/math-shots/simple_*.png (آرتیفکت math-shots در CI).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SimpleLayerShotsTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun lesson(id: String) = FlashcardAndQuizBank.getEnrichedLesson(
        FlashcardAndQuizBank.allLessons.firstOrNull { it.id == id } ?: com.example.data.catalog.OptionalLibrary1406.byId.getValue(id)
    )

    private fun shoot(name: String, readyTag: String, expandTag: String? = null, content: @Composable () -> Unit) {
        rule.setContent {
            MyApplicationTheme { CalmTheme { Surface(color = MaterialTheme.colorScheme.background) { Box(Modifier.fillMaxSize()) { content() } } } }
        }
        rule.waitUntil(60_000) { rule.onAllNodesWithTag(readyTag).fetchSemanticsNodes().isNotEmpty() }
        if (expandTag != null) {
            rule.onAllNodesWithTag(expandTag).fetchSemanticsNodes().firstOrNull()?.let {
                rule.onNodeWithTag(expandTag).performTouchInput { click(androidx.compose.ui.geometry.Offset(width / 2f, 40f)) }
            }
        }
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

    private fun reader(name: String, id: String) {
        org.junit.Assume.assumeTrue(com.example.data.curriculum.SimpleLayer1406.forLesson(id) != null)
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(allLessons = FlashcardAndQuizBank.allLessons, allFlashcards = FlashcardAndQuizBank.flashcards, allQuizQuestions = FlashcardAndQuizBank.quizQuestions)
        shoot(name, "simple_layer_card") { LessonReaderScreen(id, vm, state, CalmNavigator()) }
    }

    private fun card(name: String, id: String) {
        org.junit.Assume.assumeTrue(com.example.data.curriculum.SimpleLayer1406.forLesson(id) != null)
        val l = lesson(id)
        shoot(name, "simple_layer_card", expandTag = "lesson_diagram_card") {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
                SimpleLayerCard(l)
                LessonDiagramCard(l)
            }
        }
    }

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun math_reader_light_411() = reader("simple_math_reader_light_411", "math1-r1-adad-kasr-darsad")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun math_card_light_411() = card("simple_math_card_light_411", "math1-r1-adad-kasr-darsad")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun arabic_card_light_411() = card("simple_arabic_card_light_411", "arabic0-00-paye-07-mazi")

    @Test @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun arabic_reader_light_411() = reader("simple_arabic_reader_light_411", "arabic0-00-paye-07-mazi")

    // یک تصویر برای هر درس از کتاب درسی هر موضوع (لایهٔ «خیلی ساده»، ۴۱۱dp روشن).
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_math_book_card_light_411() = card("simple_book_math_book_card_light_411", "math1-f1-d1-moadele-masael-tosifi")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_arabic_book_card_light_411() = card("simple_book_arabic_book_card_light_411", "ar1406-01-word-types-sigha")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_logic_card_light_411() = card("simple_book_logic_card_light_411", "logic10-01-manatigh-meaning")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_philosophy_card_light_411() = card("simple_book_philosophy_card_light_411", "phil1-01-ashnayi-ba-falsafeh")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_sociology_card_light_411() = card("simple_book_sociology_card_light_411", "soc1-01")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_economics_card_light_411() = card("simple_book_economics_card_light_411", "eco-new-01-kasbokar-karafarini")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_history_card_light_411() = card("simple_book_history_card_light_411", "hist3-12")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_fonoon_card_light_411() = card("simple_book_fonoon_card_light_411", "fon2-03-tashbih-anvae")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_english_card_light_411() = card("simple_book_english_card_light_411", "en11-02-healthy-lifestyle")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_farsi_card_light_411() = card("simple_book_farsi_card_light_411", "far1-01-cheshmeh")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_dini_card_light_411() = card("simple_book_dini_card_light_411", "dini1-01")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_geography_card_light_411() = card("simple_book_geography_card_light_411", "geo3-04")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun book_psychology_card_light_411() = card("simple_book_psychology_card_light_411", "psych11-book-04")

    // پایهٔ ۷ تا ۹ («کتابخانهٔ اختیاری»): یک تصویر برای هر موضوع (لایهٔ «خیلی ساده»، ۴۱۱dp روشن).
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_math_card_light_411() = card("simple_mid_math_card_light_411", "mid7-math-01-problem-strategies")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_arabic_card_light_411() = card("simple_mid_arabic_card_light_411", "opt-mid7-arabic-17-arbaeen-story-third-plural")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_farsi_card_light_411() = card("simple_mid_farsi_card_light_411", "mid7-farsi-08-zendegi-lahzeha")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_social_card_light_411() = card("simple_mid_social_card_light_411", "mid7-social_studies-11-climate-diversity")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_payam_card_light_411() = card("simple_mid_payam_card_light_411", "mid7-payam-04-obour-asan")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_english_card_light_411() = card("simple_mid_english_card_light_411", "mid7-english-03-my-age")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_science_card_light_411() = card("simple_mid_science_card_light_411", "mid7-science-05-mine-to-home")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_honar_card_light_411() = card("simple_mid_honar_card_light_411", "mid7-honar-21-hajm-feshari")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_quran_card_light_411() = card("simple_mid_quran_card_light_411", "mid9-quran-01-noon-saken-rules")

    // درس قرآن بی‌کارتِ یادآوری (همهٔ پرسش‌هایش متن آیه دارند) و یکی از ۵ درس تمرین ترکیبی
    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_quran_maryam_taha_card_light_411() = card("simple_mid_quran_maryam_taha_card_light_411", "mid9-quran-11-maryam-taha")

    @Test @Config(qualifiers = "w411dp-h2600dp-xhdpi")
    fun mid_practice_card_light_411() = card("simple_mid_practice_card_light_411", "mid9-practice-33-honar-karfan-amali")

    // «کلمه‌های تازه» به‌تنهایی (همهٔ کلمه‌ها در یک تصویر بلند) — درس مریم و طه
    private fun glossary(name: String, id: String) {
        val l = lesson(id)
        // کلمه‌های تجویدی‌ای که منبع درسی دارند (همزهٔ وصل، استعلا) و چند کلمهٔ دیگر کارت، همه باز، تا در یک تصویر دیده شوند.
        // («وصل»، «غنه» و «ادغام» در متن درس‌ها جملهٔ تعریفی ندارند و طبق قاعدهٔ «از خودت ننویس» نمایش داده نمی‌شوند.)
        val want = setOf("همزه وصل", "استعلا", "آیه", "حرکت", "حرف")
        val entries = com.example.data.curriculum.SimpleGlossary1406.forLesson(l).filter { it.term.term in want }
        org.junit.Assume.assumeTrue(entries.isNotEmpty())
        shoot(name, "simple_glossary") {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp)) {
                com.example.ui.calm.reading.ProvideFigureFont { SimpleGlossarySection(entries, initiallyAll = true) }
            }
        }
    }

    @Test @Config(qualifiers = "w411dp-h9000dp-xhdpi")
    fun mid_quran_maryam_taha_glossary_light_411() = glossary("simple_glossary_maryam_taha_light_411", "mid9-quran-11-maryam-taha")
}
