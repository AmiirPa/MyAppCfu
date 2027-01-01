package com.example.ui.fullpass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.planner.fullpass.DoneRec
import com.example.planner.fullpass.PassConfig
import com.example.planner.fullpass.PassData
import com.example.planner.fullpass.PassState
import com.example.planner.fullpass.SKind
import com.example.ui.KonkoorUiState
import com.example.ui.calm.ShotCore
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * v78.5 screenshots of the full-pass planner (setup, امروز, هفته, پیشرفت, درس‌ها, تنظیمات) on the real lessons and the
 * Arabic i'rab rendering (lesson reader, question block, keypad). Local only (-PscreensDir); *ShotsTest is skipped in CI.
 * Each test composes in its own Robolectric activity (no Compose test rule).
 */
abstract class PassShotsBase(suffix: String) : ShotCore(suffix) {

    protected fun prepare(setupDone: Boolean, progress: Boolean = false, finals: Boolean = false, exclude: Set<String> = emptySet()) {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        java.io.File(ctx.filesDir, com.example.planner.fullpass.PassFileStore.FILE).delete()
        val state = KonkoorUiState(allLessons = FlashcardAndQuizBank.allLessons, allFlashcards = FlashcardAndQuizBank.flashcards, allQuizQuestions = FlashcardAndQuizBank.quizQuestions)
        val content = PassContent.build(state, PassTable.get(ctx))
        PassContentCache.put(state.allLessons.size to state.allQuizQuestions.size, content)
        val today = todayEpoch()
        val exam = parseJalali(content.table?.konkur?.jalali ?: "1406/04/11") ?: (today + 180)
        var cfg = PassConfig(setupDone = setupDone, examDay = exam, weekdayMinutes = listOf(240, 240, 240, 240, 240, 300, 360), createdDay = today)
        if (exclude.isNotEmpty()) cfg = cfg.copy(excludedSubjects = exclude)
        if (finals) cfg = cfg.copy(finals = finalsFromTable(content.table, "khordad", setOf(12), content.subjects.map { it.id }))
        var st = PassState()
        if (progress) {
            val known = content.lessons.filter { !it.zero }.groupBy { it.subjectId }.values.flatMap { it.take(it.size / 4) }.associate { it.id to today - 3 }
            st = st.copy(known = known, ref = known.mapValues { today - 4 })
        }
        com.example.ui.fullpass.PassController.resetForTest()
        val ctrl = PassController.get(ctx)
        ctrl.bindNow(content, emptyMap(), PassData(cfg, st))
        if (progress) {
            // tick the first two sessions of today
            ctrl.plan?.todayPlan?.sessions?.take(2)?.let { ss ->
                val d = ctrl.data!!
                val done = ss.associate { s -> s.key to DoneRec(today, s.lessonId, s.kind, s.minutes, false, s.finishesLesson) }
                ctrl.bindNow(content, emptyMap(), d.copy(state = d.state.copy(done = d.state.done + done)))
            }
        }
        println("PASS-PLAN lessons=${ctrl.plan?.lessonsTotal} feasible=${ctrl.plan?.feasibility?.feasible} finish=${ctrl.plan?.projectedFinish} today=${ctrl.plan?.todayPlan?.sessions?.size} warn=${ctrl.plan?.warnings?.map { it.text }}")
    }

    @Test fun p01_setup() = prepare(false).let { shoot("pass01_setup", settleMs = 4_000, maxWaitMs = 30_000) { vm, st, nav -> PassPlannerTab(vm, st, nav) } }
    @Test fun p02_today() = prepare(true, progress = true).let { shoot("pass02_today", settleMs = 4_000, maxWaitMs = 30_000) { vm, st, nav -> PassPlannerTab(vm, st, nav, initialTab = 0) } }
    @Test fun p03_week() = prepare(true, progress = true, finals = true).let { shoot("pass03_week", settleMs = 4_000, maxWaitMs = 30_000) { vm, st, nav -> PassPlannerTab(vm, st, nav, initialTab = 1) } }
    @Test fun p04_progress() = prepare(true, progress = true, finals = true).let { shoot("pass04_progress", settleMs = 4_000, maxWaitMs = 30_000) { vm, st, nav -> PassPlannerTab(vm, st, nav, initialTab = 2) } }
    @Test fun p05_lessons() = prepare(true, exclude = setOf("economics", "psychology")).let { shoot("pass05_lessons", settleMs = 4_000, maxWaitMs = 30_000) { vm, st, nav -> PassPlannerTab(vm, st, nav, initialTab = 3) } }
    @Test fun p06_settings() = prepare(true, finals = true).let { shoot("pass06_settings", settleMs = 4_000, maxWaitMs = 30_000) { vm, st, nav -> PassPlannerTab(vm, st, nav, initialTab = 4) } }
    @Test fun p08_info() = prepare(true).let { shoot("pass08_info", settleMs = 3_000, maxWaitMs = 20_000) { _, _, _ -> PassInfoPage(PassContentCache.peek(null)?.table) {} } }
    @Test fun p07_infeasible() = run {
        prepare(true)
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val ctrl = PassController.get(ctx)
        val d = ctrl.data!!
        ctrl.bindNow(PassContentCache.peek(null)!!, emptyMap(), d.copy(config = d.config.copy(weekdayMinutes = List(7) { 45 })))
        shoot("pass07_infeasible", settleMs = 4_000, maxWaitMs = 30_000) { vm, st, nav -> PassPlannerTab(vm, st, nav, initialTab = 0) }
    }

    /** Arabic with i'rab: app font (before v78.5) vs the Naskh the Arabic runs now get, plus the repaired lone / doubled marks. */
    @Test fun a01_arabic_fonts() = shoot("arabic01_irab", settleMs = 2_500, maxWaitMs = 20_000) { _, _, _ ->
        val samples = listOf(
            "إِنَّ اللّٰهَ غَفورٌ رَحیمٌ — لَيْتَ الشَّبابَ يَعودُ",
            "﴿يَا أَيُّهَا الَّذِينَ آمَنُوا أَنْفِقُوا مِمَّا رَزَقْنَاكُمْ﴾",
            "عَلیٰ، مُوسیٰ، الْكُبْریٰ — الطّالِبانِ، الْمُعَلِّماتُ",
            "آخرش «ِ» (کسره) دارد؛ ساکن (ْ) — تنوین «ً»",
            "ذَهَبَ الطُّلّابُ إِلَی الْعَصْرِِ الْجاهِلِیِّ",
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("قبل: قلم برنامه (وزیرمتن) بدون لایهٔ عربی", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
            samples.forEach { s -> Text(s, fontFamily = com.example.ui.theme.VazirmatnFontFamily, fontSize = 17.sp) }
            Text("بعد: لایهٔ عربی (نسخ) + ترمیم حرکت تنها/تکراری", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            samples.forEach { s -> com.example.ui.calm.reading.ArabicAwareText(s, fontSize = 17.sp) }
        }
    }

    @Test fun a02_arabic_lesson() = com.example.ui.calm.ShotCore.prepLesson(com.example.ui.calm.ShotCore.LESSON).let {
        shoot("arabic02_lesson", ready = com.example.ui.calm.ShotCore.readyFor(com.example.ui.calm.ShotCore.LESSON)) { vm, st, nav -> com.example.ui.calm.LessonReaderScreen(com.example.ui.calm.ShotCore.LESSON, vm, st, nav) }
    }

    @Test fun a03_arabic_lesson2() = ARABIC2.let { id ->
        com.example.ui.calm.ShotCore.prepLesson(id)
        shoot("arabic03_lesson_b", ready = com.example.ui.calm.ShotCore.readyFor(id)) { vm, st, nav -> com.example.ui.calm.LessonReaderScreen(id, vm, st, nav) }
    }

    @Test fun a04_arabic_questions() = shoot("arabic04_questions", settleMs = 2_500, maxWaitMs = 20_000) { _, _, _ ->
        val harakat = Regex("[\u064B-\u0652]")
        val qs = com.example.data.exam.ExamCatalog1406.allRealPapers.flatMap { it.questions }.filter { it.subjectId == "arabic" && harakat.findAll(it.questionText).count() > 10 && it.questionText.length in 60..240 }.take(2)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            qs.forEach { q -> com.example.ui.calm.M28QuestionBlock(q, past = true, chosen = null, tint = MaterialTheme.colorScheme.primary, g = MaterialTheme.colorScheme.primary, r = MaterialTheme.colorScheme.error) {} }
        }
    }

    companion object {
        val ARABIC2: String by lazy {
            FlashcardAndQuizBank.allLessons.firstOrNull { it.id.startsWith("ar10-06") }?.id
                ?: FlashcardAndQuizBank.allLessons.first { it.subjectId == "arabic" && it.id != com.example.ui.calm.ShotCore.LESSON }.id
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class PassPhoneShotsTest : PassShotsBase("phone")

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-night-xhdpi")
class PassDarkShotsTest : PassShotsBase("dark")

/** Keypad phone (240×320, «حالت هانوفر»). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w240dp-h320dp-ldpi", sdk = [27])
class PassKeypadShotsTest : PassShotsBase("keypad") {
    @Test fun k01_today_keypad() = prepare(true, progress = true).let { shoot("passk01_today", settleMs = 4_000, maxWaitMs = 30_000, keypad = true) { vm, st, nav -> com.example.ui.m28.Compact.on = true; PassPlannerTab(vm, st, nav, initialTab = 0) } }
    @Test fun k02_arabic_keypad() = shoot("arabick02_question", settleMs = 2_500, maxWaitMs = 20_000, keypad = true) { _, _, _ ->
        val harakat = Regex("[\u064B-\u0652]")
        val q = com.example.data.exam.ExamCatalog1406.allRealPapers.flatMap { it.questions }.first { it.subjectId == "arabic" && harakat.findAll(it.questionText).count() > 10 && it.questionText.length in 60..200 }
        com.example.ui.calm.HLayer {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                com.example.ui.calm.HQuestionCard(q, com.example.ui.calm.H.c.accent)
                com.example.ui.calm.HQuestionOptions(q, null, com.example.ui.calm.H.c.accent) {}
            }
        }
    }
}
