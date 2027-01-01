package com.example.ui.calm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.QuizQuestionItem
import com.example.data.exam.ExamCatalog1406
import com.example.ui.m28.danger
import com.example.ui.m28.success
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * v78.2 screenshots of the «دفترچهٔ کنکور» question layout on the real composables (quiz runner block
 * [M28QuestionBlock], exam review [com.example.ui.answers.QuestionStem] + [com.example.ui.answers.ReviewOptions],
 * keypad [HQuestionCard] + [HQuestionOptions]) with real booklet questions: Q28 ادبیات ۱۴۰۴ تیر (verses), an Arabic
 * question with harakat, a math question with LaTeX, and option sets that fall into one row / 2×2 / stacked.
 * Local only (-PscreensDir / -PincludeShots; *ShotsTest is skipped in CI). Each test in its own Robolectric activity.
 */
abstract class QuestionLayoutShotsBase(suffix: String) : ShotCore(suffix) {

    private val real: List<QuizQuestionItem> by lazy { ExamCatalog1406.allRealPapers.flatMap { it.questions } }
    private fun byId(id: String) = real.first { it.id == id }
    private val harakat = Regex("[\u064B-\u0652]")

    protected val q28 by lazy { byId("q_real_1404_tir_fonoon_28") }
    protected val arabic by lazy {
        real.firstOrNull { it.subjectId == "arabic" && harakat.findAll(it.questionText).count() > 12 && it.questionText.length in 60..260 } ?: real.first { it.subjectId == "arabic" }
    }
    protected val math by lazy { real.firstOrNull { it.subjectId == "math" && "\\(" in it.questionText && it.options.all { o -> o.length < 30 } } ?: real.first { it.subjectId == "math" } }
    protected val shortOpts by lazy { real.first { it.options.size == 4 && it.options.all { o -> o.trim().length <= 3 } && it.questionText.length < 200 } }
    protected val mediumOpts by lazy { real.first { it.options.size == 4 && it.options.all { o -> o.trim().length in 7..14 } && it.questionText.length < 200 } }
    protected val longOpts by lazy { real.first { it.options.size == 4 && it.options.all { o -> o.length > 45 } && it.questionText.length < 200 } }

    @Composable
    protected fun Runner(vararg qs: Pair<QuizQuestionItem, Int?>) {
        val g = MaterialTheme.colorScheme.success
        val r = MaterialTheme.colorScheme.danger
        val tint = com.example.ui.m28.subjectTones(qs.first().first.subjectId).text
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            qs.forEach { (q, chosen) -> M28QuestionBlock(q, past = true, chosen = chosen, tint = tint, g = g, r = r) {} }
        }
    }

    @Test fun q01_runner_q28_verses() = shoot("ql01_runner_q28", settleMs = 2_500, maxWaitMs = 20_000) { _, _, _ -> Runner(q28 to null) }
    @Test fun q02_runner_arabic_math() = shoot("ql02_runner_arabic_math", settleMs = 2_500, maxWaitMs = 20_000) { _, _, _ -> Runner(arabic to null, math to null) }
    @Test fun q03_runner_option_grids() = shoot("ql03_runner_options_row_grid_stacked", settleMs = 2_500, maxWaitMs = 20_000) { _, _, _ ->
        Runner(shortOpts to null, mediumOpts to null, longOpts to null)
    }
    @Test fun q04_review_answers() = shoot("ql04_review_q28_answers", settleMs = 2_500, maxWaitMs = 20_000) { _, _, _ ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            com.example.ui.answers.QuestionStem(q28.id, q28.questionText, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            com.example.ui.answers.ReviewOptions(q28.options, q28.correctOptionIndex, mineIndex = 2)
            Spacer(Modifier.height(12.dp))
            M28QuestionBlock(q28, past = true, chosen = 2, tint = MaterialTheme.colorScheme.primary, g = MaterialTheme.colorScheme.success, r = MaterialTheme.colorScheme.danger) {}
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h1400dp-xhdpi")
class QuestionLayoutLightShotsTest : QuestionLayoutShotsBase("light")

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1400dp-night-xhdpi")
class QuestionLayoutNarrowDarkShotsTest : QuestionLayoutShotsBase("narrow_dark")

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h1200dp-mdpi")
class QuestionLayoutTabletShotsTest : QuestionLayoutShotsBase("tablet")

/** Keypad phone width (240dp, «حالت هانوفر»); taller than 320 so the whole question fits in one PNG. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w240dp-h700dp-mdpi")
class QuestionLayoutKeypadShotsTest : QuestionLayoutShotsBase("keypad") {
    @Test fun k01_keypad_q28() = shoot("qlk01_keypad_q28", settleMs = 2_500, maxWaitMs = 20_000, keypad = true) { _, _, _ ->
        HLayer {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                HQuestionCard(q28, H.c.accent)
                HQuestionOptions(q28, null, H.c.accent) {}
                HQuestionCard(shortOpts, H.c.accent)
                HQuestionOptions(shortOpts, 1, H.c.accent) {}
            }
        }
    }
}
