package com.example.ui.calm

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.activity.compose.setContent
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Restyle screenshot harness (like «معلم ۲۸»'s ScreenHarness): renders the real screens of the app (tab pages with the
 * bottom bar, a subject, a lesson, a quiz, the practice / me tabs, the daily planner tool) inside the real themes
 * (MyApplicationTheme → CalmTheme → keypad scope) on a 411×891dp phone, light and dark, and saves PNGs to
 * -DscreensDir (tools/screens.sh passes /workspace/work/MyAppCfu-shots/<ts>/), else app/build/screens/.
 * The Konkur planner tab (:planner, MainViewModel) needs the real Application and cannot start under Robolectric;
 * «برنامهٔ روزانه» (ToolId.DAILY_PLAN, StudyPlannerAndFarhangianScreen) stands in for it.
 * Each shot waits up to 30 s for its testTag (when given) and then draws whatever is on screen.
 */
abstract class ShotCore(private val suffix: String) {

    // No ActivityScenario: release unit tests have no ui-test-manifest (it is debugImplementation only), so the
    // ComponentActivity is built directly by Robolectric and the main looper is pumped by hand.
    protected fun outDir(): File {
        val d = System.getProperty("screensDir")?.takeIf { it.isNotBlank() }?.let(::File)
            ?: File(System.getProperty("user.dir") ?: ".", "build/screens")
        return d.also { it.mkdirs() }
    }

    /** Pumps frames for [realMs] of wall time (background loads keep running), advancing the fake clock 2x. */
    private fun pump(realMs: Long) {
        val looper = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        val end = System.currentTimeMillis() + realMs
        while (System.currentTimeMillis() < end) {
            Thread.sleep(40)
            looper.idleFor(java.time.Duration.ofMillis(80))
            androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
        }
    }

    protected fun shoot(name: String, @Suppress("UNUSED_PARAMETER") waitFor: String? = null, settleMs: Long = 10_000, keypad: Boolean = false, ready: (() -> Boolean)? = null, maxWaitMs: Long = 120_000, content: @Composable (KonkoorViewModel, KonkoorUiState, CalmNavigator) -> Unit) {
        // Only for tools/screens.sh (-PscreensDir=…): skipped in CI's testDebugUnitTest (slow; NATIVE graphics renders only).
        org.junit.Assume.assumeTrue(!System.getProperty("screensDir").isNullOrBlank())
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        com.example.ui.keypad.KeypadModeState.update(ctx, if (keypad) com.example.ui.keypad.KeypadMode.ON else com.example.ui.keypad.KeypadMode.OFF)
        ctx.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE).edit().putString("start_level_v7", "FROM_ZERO").commit()
        val vm = KonkoorViewModel(null, null)
        val state = KonkoorUiState(
            allLessons = FlashcardAndQuizBank.allLessons,
            allFlashcards = FlashcardAndQuizBank.flashcards,
            allQuizQuestions = FlashcardAndQuizBank.quizQuestions
        )
        val nav = CalmNavigator()
        // v76: under Robolectric a composition does not recompose after its first frame once an effect suspends
        // (produceState / offMain results never land: M28LoadersTest.compositionCoroutineProbe prints a..e = 0). The
        // screens draw their caches at once, so the harness fills the caches the async pages read (jobs, Moalem28 extras,
        // the planner's lesson list) and composes the screen a second time after the settle (ViewModels keep their data).
        com.example.ui.calm.M28JobsStore.load(ctx)
        com.example.ui.calm.M28ExtrasStore.load(ctx)
        runCatching { com.example.ui.m28.planner.PlanContentCache.put(state.allLessons.size to state.allQuizQuestions.size, com.example.ui.m28.planner.Content.build(state)) }
            .onFailure { println("PLAN-CONTENT failed: $it") }
        val controller = org.robolectric.Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val activity = controller.get()
        val screen: @Composable () -> Unit = {
            MyApplicationTheme {
                CalmTheme {
                    com.example.ui.keypad.KeypadModeScope {
                        // v68: a Surface like the app's Scaffold, so LocalContentColor is onBackground (dark text on dark otherwise)
                        androidx.compose.material3.Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { content(vm, state, nav) }
                    }
                }
            }
        }
        activity.setContent(content = screen)
        val root = activity.window.decorView
        fun snap(): Bitmap = Bitmap.createBitmap(root.width.coerceAtLeast(1), root.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888).also { root.draw(Canvas(it)) }
        fun sig(b: Bitmap): Long {
            // coarse pixel signature (every 7th pixel): equal twice in a row = nothing is loading or animating any more
            val px = IntArray(b.width * b.height); b.getPixels(px, 0, b.width, 0, 0, b.width, b.height)
            var h = 1125899906842597L; var i = 0
            while (i < px.size) { h = 31 * h + px[i]; i += 7 }
            return h
        }
        // Wait for real data: first the minimum settle, then until [ready] holds (curriculum / lesson prep finished on
        // the background dispatchers) and the frame stops changing (loading bars and skeleton shimmer animate), max [maxWaitMs].
        pump(settleMs)
        // a new ComposeView = a new composition (setContent on the old view would only ask for a recomposition)
        activity.findViewById<android.view.ViewGroup>(android.R.id.content).removeAllViews()
        activity.setContent(content = screen)
        pump(1500)
        val t0 = System.currentTimeMillis()
        var last = 0L; var stable = 0
        while (System.currentTimeMillis() - t0 < maxWaitMs) {
            pump(1500)
            if (ready != null && !runCatching { ready() }.getOrDefault(false)) { stable = 0; continue }
            val h = sig(snap())
            if (h == last) { if (++stable >= 2) break } else { stable = 0; last = h }
        }
        val waited = System.currentTimeMillis() - t0
        pump(800)
        val bmp = snap()
        println("SCREEN-WAIT $name ${waited}ms ready=${ready?.let { r -> runCatching { r() }.getOrDefault(false) } ?: "n/a"}")
        val f = File(outDir(), "${name}_$suffix.png")
        f.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("SCREEN ${f.absolutePath}")
        runCatching { controller.pause().stop().destroy() }
    }

    @Composable
    protected fun TabWithBar(tab: CalmTab, vm: KonkoorViewModel, st: KonkoorUiState, nav: CalmNavigator) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            Box(Modifier.weight(1f).fillMaxWidth()) { CalmTabPage(tab, vm, st, nav, null) }
            // v73: in the Moalem28 shell the planner is a page without the bottom bar (like the app)
            if (tab != CalmTab.PLANNER) CalmBottomBar(selected = tab) {}
        }
    }

    @Composable
    protected fun RouteWith(route: Route, vm: KonkoorViewModel, st: KonkoorUiState, nav: CalmNavigator) {
        RouteContent(route, vm, st, nav, null, null, onSelectTab = {}, onMessage = {})
    }


    companion object {
        const val LESSON = "ar12-01-lesson1-la-nafy-jins"
        /** The lesson reader shows its loading header until LessonReaderPrep is ready (Dispatchers.Default). */
        val lessonReady: () -> Boolean = { readyFor(LESSON)() }
        /** v71: prep ready AND the «معلم ۲۸» block list built (or the reader not in the m28 list mode). */
        fun readyFor(id: String): () -> Boolean = { LessonReaderPrepCache.ifReady(id, FlashcardAndQuizBank.allLessons) != null && m28LessonDocReady(id) }

        /** v71: a lesson whose steps carry a real `|` table and worked examples (headings, table rows, tip boxes in one shot). */
        val TABLE_LESSON: String by lazy {
            FlashcardAndQuizBank.allLessons.firstOrNull { l ->
                l.workedExamples.isNotEmpty() && l.steps.any { st -> st.simpleExplanation.lines().count { it.trim().startsWith("|") } >= 3 }
            }?.id ?: LESSON
        }

        /** Prepares the lesson off the UI before the shot (the reader then opens on its ready content); logs any failure. */
        fun prepLesson(id: String = LESSON) {
            if (System.getProperty("screensDir").isNullOrBlank()) return
            val t0 = System.currentTimeMillis()
            val r = runCatching {
                val all = FlashcardAndQuizBank.allLessons
                val raw = all.first { it.id == id }
                val prep = kotlinx.coroutines.runBlocking {
                    kotlinx.coroutines.withTimeout(180_000) {
                        LessonReaderPrepCache.load(raw, all, emptyMap(), ApplicationProvider.getApplicationContext(), null)
                    }
                }
                // v71: the «معلم ۲۸» block list on this thread too (a Robolectric background thread can stay parked
                // on an earlier test's looper); every digit / mnemonic setting, titles = null like the bare reader
                for (d in listOf(true, false)) for (m in listOf(true, false)) buildM28LessonDoc(prep.lesson, prep.sections, d, null, m)
            }
            println("PREP-LESSON ${System.currentTimeMillis() - t0}ms ok=${r.isSuccess} ${r.exceptionOrNull()?.let { it::class.java.name + ": " + it.message } ?: ""}")
            r.exceptionOrNull()?.printStackTrace(System.out)
        }
    }
}

/** The phone shots (411×891dp). */
abstract class ScreenHarnessBase(suffix: String) : ShotCore(suffix) {
    @Test fun s01_home() = shoot("01_home", "today_next_lesson_card", settleMs = 30_000) { vm, st, nav -> TabWithBar(CalmTab.TODAY, vm, st, nav) }
    @Test fun s02_subjects() = shoot("02_subjects", "subjects_quick_links") { vm, st, nav -> TabWithBar(CalmTab.SUBJECTS, vm, st, nav) }
    @Test fun s03_subject_farsi() = shoot("03_subject_farsi", ready = { SubjectDetailCache.ifReady("farsi", FlashcardAndQuizBank.allLessons) != null }) { vm, st, nav -> RouteWith(Route.Subject("farsi"), vm, st, nav) }
    @Test fun s03b_book_farsi() = shoot("03b_book_farsi", ready = { FlashcardAndQuizBank.allLessons.size > 1000 }) { vm, st, nav -> RouteWith(Route.Book("farsi", "G10"), vm, st, nav) }
    @Test fun s04_lesson() = prepLesson().let { shoot("04_lesson", "lesson_outline_btn", ready = lessonReady) { vm, st, nav -> LessonReaderScreen(LESSON, vm, st, nav) } }
    @Test fun s05_quiz() = shoot("05_quiz") { vm, st, nav -> RouteWith(Route.Quiz("arabic"), vm, st, nav) }
    @Test fun s06_practice() = shoot("06_practice", "practice_hero") { vm, st, nav -> TabWithBar(CalmTab.PRACTICE, vm, st, nav) }
    @Test fun s07_me() = shoot("07_me", "calm_profile_screen") { vm, st, nav -> TabWithBar(CalmTab.ME, vm, st, nav) }
    @Test fun s08_planner_daily() = ir.konkur.planner.KonkurApp.attach(ApplicationProvider.getApplicationContext()).let { _ -> shoot("08_planner_daily", settleMs = 20_000) { vm, st, nav -> TabWithBar(CalmTab.PLANNER, vm, st, nav) } }
    @Test fun s09_flashcards() = shoot("09_flashcards") { vm, st, nav -> RouteWith(Route.Flashcards("history"), vm, st, nav) }
    @Test fun s10_exam_hub() = shoot("10_exam_hub") { vm, st, nav -> RouteWith(Route.Tool(ToolId.EXAM_ARCHIVE), vm, st, nav) }
    @Test fun s11_farhangian() = shoot("11_farhangian") { _, _, _ -> com.example.ui.farhangian.FarhangianPowerScreen(onBack = {}) }
    // v76: Moalem28 ports added in v74–v76
    @Test fun s13_psych() = shoot("14_psych", settleMs = 8_000) { vm, st, nav -> RouteWith(Route.Tool(ToolId.COUNSELING, "m28psych"), vm, st, nav) }
    @Test fun s14_timer() = shoot("15_timer", settleMs = 8_000) { vm, st, nav -> RouteWith(Route.Tool(ToolId.FOCUS_TIMER), vm, st, nav) }
    @Test fun s15_advice() = shoot("16_advice", settleMs = 8_000) { vm, st, nav -> RouteWith(Route.Tool(ToolId.COUNSELING, "m28advice"), vm, st, nav) }
    @Test fun s16_books() = shoot("17_books", settleMs = 10_000) { vm, st, nav -> RouteWith(Route.Resources, vm, st, nav) }
    @Test fun s17_domains() = shoot("18_domains", settleMs = 10_000) { vm, st, nav -> RouteWith(Route.Tool(ToolId.ALL_LESSONS), vm, st, nav) }
    @Test fun s18_settings() = shoot("19_settings", settleMs = 8_000) { vm, st, nav -> RouteWith(Route.Tool(ToolId.ADVANCED_SETTINGS), vm, st, nav) }
    @Test fun s19_exam_intro() = shoot("20_exam_intro", settleMs = 8_000) { _, _, _ ->
        com.example.ui.exam.ExamHubScreen(onBack = {}, onOpenLesson = {}, onOpenLegacyArchive = {}, onRecordSubject = { _, _, _, _ -> },
            initialScreen = "intro:" + com.example.data.exam.ExamCatalog1406.sets.first().id)
    }
    @Test fun s20_settings_extras() = shoot("21_settings_extras", settleMs = 6_000) { _, _, _ ->
        androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.fillMaxSize().padding(16.dp)) {
            com.example.ui.m28.SectionTitle("رنگ هایلایت")
            M28HighlightPicker()
            com.example.ui.m28.SectionTitle("اطلاعات من")
            com.example.ui.m28.FancyCard { M28NameAndTargetFields() }
        }
    }
    @Test fun s12_memorize() = shoot("12_memorize", settleMs = 45_000) { vm, st, nav -> RouteWith(Route.Memorize(null), vm, st, nav) }
    // v77: past booklets in the Moalem28 quiz runner, the past home with «آزمون ترکیبی ۳۰ سؤالی», the lesson «حفظی‌ها» tab
    @Test fun s21_past_mixed() = shoot("22_past_mixed", "quiz_run", settleMs = 10_000) { vm, st, nav -> RouteWith(Route.Quiz(null, 30, source = M28PastQuiz.ALL), vm, st, nav) }
    @Test fun s22_past_section() = shoot("22b_past_section", "quiz_run", settleMs = 10_000) { vm, st, nav ->
        RouteWith(Route.Quiz(null, 0, ordered = true, source = "pastsec:" + com.example.data.exam.ExamCatalog1406.sets.first().id + "|" + com.example.data.exam.ExamCatalog1406.sets.first().booklets.first().booklet.number + "|0"), vm, st, nav)
    }
    @Test fun s23_lesson_memo() = prepLesson().let { shoot("23_lesson_memo", "memorize_lesson_screen", ready = lessonReady, settleMs = 10_000) { vm, st, nav -> RouteWith(Route.LessonMemorize(LESSON), vm, st, nav) } }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class ScreenHarnessLightTest : ScreenHarnessBase("light")

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-night-xhdpi")
class ScreenHarnessDarkTest : ScreenHarnessBase("dark")

/** Home on a very tall window, so the whole page (week card, subject rings, «بیشتر» fold) is in one shot. */
abstract class ScreenHarnessTallBase(suffix: String) : ShotCore(suffix) {
    @Test fun t01_home_full() = shoot("01b_home_full", settleMs = 30_000) { vm, st, nav -> CalmTabPage(CalmTab.TODAY, vm, st, nav, null) }
    // v69: the lesson body (Moalem28 renderer) on a tall page, so headers / lists / tip boxes / tables are in the shot
    @Test fun t03_subject_full() = shoot("03c_subject_full", ready = { SubjectDetailCache.ifReady("farsi", FlashcardAndQuizBank.allLessons) != null }, settleMs = 20_000) { vm, st, nav -> RouteWith(Route.Subject("farsi"), vm, st, nav) }
    @Test fun t04_lesson_full() = prepLesson().let { shoot("04b_lesson_full", ready = lessonReady, settleMs = 30_000) { vm, st, nav -> LessonReaderScreen(LESSON, vm, st, nav) } }
    // v71: a lesson with headings + a real table + examples, on the tall page
    @Test fun t04c_lesson_tables() = TABLE_LESSON.let { id -> println("TABLE_LESSON=$id"); prepLesson(id); shoot("04c_lesson_tables", ready = readyFor(id), settleMs = 30_000) { vm, st, nav -> LessonReaderScreen(id, vm, st, nav) } }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h2600dp-xhdpi")
class ScreenHarnessTallLightTest : ScreenHarnessTallBase("light")

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h2600dp-night-xhdpi")
class ScreenHarnessTallDarkTest : ScreenHarnessTallBase("dark")

/** Responsive check: the main screens at another window size (and font scale). */
abstract class ScreenHarnessSizeBase(suffix: String) : ShotCore(suffix) {
    @Test fun w01_home() = shoot("01_home", settleMs = 30_000) { vm, st, nav -> TabWithBar(CalmTab.TODAY, vm, st, nav) }
    @Test fun w02_subjects() = shoot("02_subjects") { vm, st, nav -> TabWithBar(CalmTab.SUBJECTS, vm, st, nav) }
    @Test fun w03_subject() = shoot("03_subject_farsi", ready = { SubjectDetailCache.ifReady("farsi", FlashcardAndQuizBank.allLessons) != null }) { vm, st, nav -> RouteWith(Route.Subject("farsi"), vm, st, nav) }
    @Test fun w04_lesson() = prepLesson().let { shoot("04_lesson", ready = lessonReady) { vm, st, nav -> LessonReaderScreen(LESSON, vm, st, nav) } }
    @Test fun w06_practice() = shoot("06_practice") { vm, st, nav -> TabWithBar(CalmTab.PRACTICE, vm, st, nav) }
    @Test fun w07_me() = shoot("07_me") { vm, st, nav -> TabWithBar(CalmTab.ME, vm, st, nav) }
    @Test fun w08_planner() = ir.konkur.planner.KonkurApp.attach(ApplicationProvider.getApplicationContext()).let { _ -> shoot("08_planner_daily", settleMs = 20_000) { vm, st, nav -> TabWithBar(CalmTab.PLANNER, vm, st, nav) } }
}

/** Small phone 360×640dp at font scale 1.3. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi", fontScale = 1.3f)
class ScreenHarnessSmallLightTest : ScreenHarnessSizeBase("small360_fs13")

/** Tablet / landscape 800×1280dp. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h1280dp-mdpi")
class ScreenHarnessTabletLightTest : ScreenHarnessSizeBase("tablet800")

/** Small keypad phone (Hanofer-like 240×320dp) with «حالت هانوفر» (CompactUi) on. */
abstract class ScreenHarnessCompactBase(suffix: String) : ShotCore(suffix) {
    @Test fun k01_home() = shoot("k01_home_keypad", keypad = true, settleMs = 20_000) { vm, st, nav -> TabWithBar(CalmTab.TODAY, vm, st, nav) }
    @Test fun k02_subjects() = shoot("k02_subjects_keypad", keypad = true) { vm, st, nav -> CalmTabPage(CalmTab.SUBJECTS, vm, st, nav, null) }
    @Test fun k03_subject() = shoot("k03_subject_keypad", keypad = true, ready = { SubjectDetailCache.ifReady("farsi", FlashcardAndQuizBank.allLessons) != null }) { vm, st, nav -> RouteContent(Route.Subject("farsi"), vm, st, nav, null, null, onSelectTab = {}, onMessage = {}) }
    @Test fun k04_practice() = shoot("k04_practice_keypad", keypad = true) { vm, st, nav -> TabWithBar(CalmTab.PRACTICE, vm, st, nav) }
    @Test fun k06_planner() = ir.konkur.planner.KonkurApp.attach(ApplicationProvider.getApplicationContext()).let { _ -> shoot("k06_planner_keypad", keypad = true, settleMs = 20_000) { vm, st, nav -> TabWithBar(CalmTab.PLANNER, vm, st, nav) } }
    @Test fun k07_more() = shoot("k07_more_keypad", keypad = true) { vm, st, nav -> TabWithBar(CalmTab.ME, vm, st, nav) }
    @Test fun k05_lesson() = prepLesson().let { shoot("k05_lesson_keypad", keypad = true, ready = lessonReady) { vm, st, nav -> LessonReaderScreen(LESSON, vm, st, nav) } }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w240dp-h320dp-mdpi")
class ScreenHarnessCompactLightTest : ScreenHarnessCompactBase("light")

/**
 * Renders the adaptive launcher icon (res/drawable/ic_launcher_background + ic_launcher_foreground, «۱۴۰۶» book) into
 * legacy PNGs (square with rounded corners and round) for mipmap-*dpi (API 24/25 launchers), plus a preview strip.
 * Output: <screensDir>/launcher/mipmap-<d>/ic_launcher(.png|_round.png); copy them into app/src/main/res by hand.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "xxxhdpi")
class LauncherIconExportTest {
    @Test fun export() {
        org.junit.Assume.assumeTrue(!System.getProperty("screensDir").isNullOrBlank())
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val base = (System.getProperty("screensDir")?.takeIf { it.isNotBlank() }?.let(::File) ?: File(System.getProperty("user.dir") ?: ".", "build/screens"))
        val out = File(base, "launcher").also { it.mkdirs() }
        val sizes = linkedMapOf("mdpi" to 48, "hdpi" to 72, "xhdpi" to 96, "xxhdpi" to 144, "xxxhdpi" to 192)
        fun render(px: Int, round: Boolean): Bitmap {
            val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
            val c = Canvas(bmp)
            // adaptive layers are 108 units with the visible 72 in the middle: draw at 1.5x and crop the centre
            val full = (px * 1.5f).toInt(); val off = -(full - px) / 2
            val path = android.graphics.Path().apply {
                if (round) addCircle(px / 2f, px / 2f, px / 2f, android.graphics.Path.Direction.CW)
                else addRoundRect(android.graphics.RectF(0f, 0f, px.toFloat(), px.toFloat()), px * 0.22f, px * 0.22f, android.graphics.Path.Direction.CW)
            }
            c.clipPath(path)
            for (id in intArrayOf(com.example.R.drawable.ic_launcher_background, com.example.R.drawable.ic_launcher_foreground)) {
                val d = androidx.core.content.ContextCompat.getDrawable(ctx, id)!!
                d.setBounds(off, off, off + full, off + full); d.draw(c)
            }
            return bmp
        }
        sizes.forEach { (dpi, px) ->
            val dir = File(out, "mipmap-$dpi").also { it.mkdirs() }
            File(dir, "ic_launcher.png").outputStream().use { render(px, false).compress(Bitmap.CompressFormat.PNG, 100, it) }
            File(dir, "ic_launcher_round.png").outputStream().use { render(px, true).compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
        File(out, "preview_512.png").outputStream().use { render(512, false).compress(Bitmap.CompressFormat.PNG, 100, it) }
        println("SCREEN ${out.absolutePath}")
    }
}

/**
 * v68: the Konkur planner tab with a set-up planner (onboarding done, a plan generated), so its inner screens render
 * under Robolectric (before, the planner had no profile and drew only the host's switcher). today = the real tab with
 * its header and the bottom bar; lessons / tests / settings = the planner section alone with the app's PlannerUiKit.
 */
abstract class ScreenHarnessPlannerBase(suffix: String) : ShotCore(suffix) {
    private fun setUpPlanner() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        ir.konkur.planner.KonkurApp.attach(app)
        if (System.getProperty("screensDir").isNullOrBlank()) return
        val t0 = System.currentTimeMillis()
        val r = runCatching {
            kotlinx.coroutines.runBlocking {
                kotlinx.coroutines.withTimeout(240_000) {
                    val repo = ir.konkur.planner.KonkurApp.repo
                    if (!repo.prefs.profileNow().onboardingDone) {
                        repo.prefs.setSettings(ir.konkur.engine.PlanSettings())
                        repo.prefs.setProfile(ir.konkur.engine.UserProfile().copy(onboardingDone = true))
                        repo.regenerate()
                    }
                }
            }
        }
        println("PREP-PLANNER ${System.currentTimeMillis() - t0}ms ok=${r.isSuccess} ${r.exceptionOrNull()?.let { it::class.java.name + ": " + it.message } ?: ""}")
    }

    @Composable
    private fun Section(tab: String) {
        Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            ir.konkur.planner.ui.KonkurPlannerSection(Modifier.weight(1f).fillMaxWidth(), tab = tab, ui = com.example.planner.bridge.CalmPlannerUiKit)
        }
    }

    @Test fun p1_today() = setUpPlanner().let { shoot("13_planner_today", settleMs = 45_000) { vm, st, nav -> TabWithBar(CalmTab.PLANNER, vm, st, nav) } }
    @Test fun p2_lessons() = setUpPlanner().let { shoot("13b_planner_lessons", settleMs = 20_000) { _, _, _ -> Section("lessons") } }
    @Test fun p3_tests() = setUpPlanner().let { shoot("13c_planner_tests", settleMs = 20_000) { _, _, _ -> Section("tests") } }
    @Test fun p4_settings() = setUpPlanner().let { shoot("13d_planner_settings", settleMs = 20_000) { _, _, _ -> Section("settings") } }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class ScreenHarnessPlannerLightTest : ScreenHarnessPlannerBase("light")

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-night-xhdpi")
class ScreenHarnessPlannerDarkTest : ScreenHarnessPlannerBase("dark")
