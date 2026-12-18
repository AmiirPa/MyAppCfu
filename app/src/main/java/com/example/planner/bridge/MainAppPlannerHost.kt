package com.example.planner.bridge

import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.toArgb
import com.example.MainActivity
import com.example.data.adaptive.AdaptiveEngine
import com.example.data.adaptive.ReviewScheduler
import com.example.data.curriculum.ArabicBookIndex1406
import com.example.data.curriculum.BookIndex1406
import com.example.data.curriculum.DiniEnglishBookIndex1406
import com.example.data.curriculum.FarhangianBookIndex1406
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.Grade
import com.example.data.curriculum.PhiloMathBookIndex1406
import com.example.data.curriculum.SocialBookIndex1406
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.local.ActiveAccount
import com.example.data.local.LocalKonkoorStore
import com.example.ui.calm.skin
import ir.konkur.planner.bridge.HostCompletedLesson
import ir.konkur.planner.bridge.HostLesson
import ir.konkur.planner.bridge.HostReview
import ir.konkur.planner.bridge.HostWeakLesson
import ir.konkur.planner.bridge.PlannerHost
import ir.konkur.planner.bridge.TextbookLessonRef

/**
 * The main app's side of the planner bridge (see ir.konkur.planner.bridge.PlannerHost). Named in the app manifest as
 * meta-data «ir.konkur.planner.HOST» and created by reflection, so the planner library never depends on app classes.
 * It reads the lesson catalog, the lesson progress (LocalKonkoorStore) and the review cards (AdaptiveEngine); every write
 * back from the planner (lesson done / partial reading, test result, a review moving a review box) goes through
 * [PlannerProgressHub]. Called off the main thread.
 */
class MainAppPlannerHost : PlannerHost {
    private companion object {
        /** the five first-run sample tasks of LocalKonkoorStore.seedDefaultTasks: never moved into the planner */
        val SAMPLE_TASK_IDS = setOf("local_task_1", "local_task_2", "local_task_3", "local_task_4", "local_task_5")
    }

    override fun findLesson(context: Context, ref: TextbookLessonRef): HostLesson? = runCatching {
        val lesson = PlannerLessonNumbers.match(ref.grade, ref.hostSubjectId, ref.lessonNo, ref.title)
        lesson?.let { HostLesson(it.id, it.normalizedSubjectId(), it.title) }
    }.getOrNull()

    /** one source of subject names: the planner shows the same short names as the «دروس» tab */
    override fun subjectName(context: Context, hostSubjectId: String): String? =
        runCatching { SubjectCatalog.subjects.firstOrNull { it.id == hostSubjectId }?.shortTitle }.getOrNull()

    // v58.1: a failed read throws (the planner guards it): «could not read» must never look like «nothing complete»,
    // since lessons that left the completed list take back the planner progress the sync added for them
    override fun completedLessons(context: Context): List<HostCompletedLesson> {
        val ids = completedLessonIds(context)
        if (ids.isEmpty()) return emptyList()
        val byId = FlashcardAndQuizBank.lessonsById
        return ids.mapNotNull { id ->
            val l = byId[id] ?: return@mapNotNull null
            HostCompletedLesson(l.id, l.normalizedSubjectId(), l.grade.number.takeIf { it in 10..12 }, PlannerLessonNumbers.bookLessonNo(l))
        }
    }

    /**
     * The lessons the app itself shows as complete. Was: the raw local store only, so (1) progress saved under an OLD lesson
     * id (LessonIdAliases — the app remaps it on load, the planner did not) and (2) a signed-in student's progress that
     * lives only in the cloud copy (another phone, a reinstall) never reached the planner: «تمام شد» in «دروس», still open
     * in the planner. Now: the local store remapped exactly like the app, plus — while the app's screen is alive — the
     * ViewModel's own map (cloud included). A union, so a not-yet-loaded ViewModel can never hide a local completion.
     */
    private fun completedLessonIds(context: Context): Set<String> {
        val store = PlannerProgressHub.readStore(context)
        val local = com.example.data.LessonIdAliases.remapProgress(store.lessonProgress.value)
            .values.filter { it.isCompleted }.map { it.lessonId }
        return (local + PlannerProgressHub.appCompletedLessonIds()).toSet()
    }

    override fun accountKey(context: Context): String = currentAccount() ?: ""

    override fun dueReviews(context: Context, epochDay: Long): List<HostReview> = runCatching {
        val cards0 = PlannerProgressHub.readEngine(context).reviewCards.value
        // one review system: textbook lessons the planner's chain reviews are not listed here a second time
        val cards = PlannerReviewOwner.withoutPlannerLessons(context, cards0)
        val due = ReviewScheduler.buildReviewQueue(cards, epochDay, 40)
        if (due.isEmpty()) return emptyList()
        // was: an empty map until the app's screen had warmed the catalog up, so in a process started by an alarm / widget
        // every review lost its lesson (generic «مرور …» title, no link, and no de-duplication against the planner's own
        // review of the same lesson). This runs off the main thread, so the catalog may load here.
        val byId = FlashcardAndQuizBank.lessonsById
        due.map { c ->
            val lesson = byId[com.example.data.LessonIdAliases.resolve(c.topicId)]
            val title = lesson?.title ?: "مرور ${SubjectCatalog.getSubjectById(c.subjectId).shortTitle}"
            HostReview(c.itemId, lesson?.id, lesson?.normalizedSubjectId() ?: c.subjectId, title, c.nextReviewEpochDay)
        }
    }.getOrDefault(emptyList())

    override fun openLesson(context: Context, lessonId: String): Boolean = runCatching {
        context.startActivity(Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(PlannerLaunch.EXTRA_OPEN_LESSON, lessonId)
        })
        true
    }.getOrDefault(false)

    override fun plannerIntent(context: Context): Intent =
        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

    override fun onPlannerLessonStudied(context: Context, lesson: HostLesson, fraction: Double) =
        PlannerProgressHub.lessonStudied(context, lesson.id, fraction)

    override fun onPlannerTestResult(context: Context, hostSubjectId: String, title: String, correct: Int, wrong: Int, blank: Int) =
        PlannerProgressHub.testResult(context, hostSubjectId, title, correct, correct + wrong + blank)

    override fun onPlannerReviewDone(context: Context, lesson: HostLesson) = PlannerProgressHub.reviewDone(context, lesson.id)

    override fun reviewedToday(context: Context): List<String> = runCatching { PlannerProgressHub.reviewedToday(context) }.getOrDefault(emptyList())

    /**
     * Weak lessons from this app's own evidence (AdaptiveEngine): question attempts per lesson (topicId = lesson id) with at
     * least 3 real answers and under 60% right, plus review cards sent back to box 1 after a mistake. Weakest first.
     */
    override fun weakLessons(context: Context): List<HostWeakLesson> = runCatching {
        val engine = PlannerProgressHub.readEngine(context)
        val byTopic = engine.examAttempts.value.flatMap { it.questions }.filterNot { it.wasSkipped }.groupBy { it.topicId }
        val scored = HashMap<String, Pair<Double, Int>>()
        for ((topic, qs) in byTopic) {
            if (qs.size < 3) continue
            val acc = qs.count { it.isCorrect }.toDouble() / qs.size
            if (acc < 0.6) scored[topic] = acc to qs.size
        }
        for (c in engine.reviewCards.value) {
            if (c.leitnerBox == 1 && c.errorCount > 0 && c.topicId !in scored) {
                val acc = if (c.totalReviews > 0) 1.0 - c.errorCount.toDouble() / c.totalReviews else 0.0
                scored[c.topicId] = acc.coerceIn(0.0, 0.59) to c.totalReviews
            }
        }
        if (scored.isEmpty()) return emptyList()
        val byId = FlashcardAndQuizBank.lessonsById
        scored.entries.sortedBy { it.value.first }.mapNotNull { (id, v) ->
            val l = byId[com.example.data.LessonIdAliases.resolve(id)] ?: return@mapNotNull null
            HostWeakLesson(l.id, l.normalizedSubjectId(), l.title, l.grade.number.takeIf { it in 10..12 }, PlannerLessonNumbers.bookLessonNo(l), v.first, v.second)
        }
    }.getOrDefault(emptyList())

    /* ---- one system of each (Android 8+) ---- */

    /** the app's unfinished to-do tasks («کارهای روزانه»), without the five first-run sample tasks */
    override fun manualTasks(context: Context): List<ir.konkur.planner.bridge.HostManualTask> = runCatching {
        val store = PlannerProgressHub.readStore(context)
        store.studyTasks.value.filter { !it.isCompleted && it.id !in SAMPLE_TASK_IDS && it.title.isNotBlank() }.map { t ->
            ir.konkur.planner.bridge.HostManualTask(t.id, t.title, t.durationMinutes, t.subjectId, t.stageTag.takeIf { it.isNotBlank() })
        }
    }.getOrDefault(emptyList())

    /** per textbook lesson: good reviews in a row (lowest review box among its question cards − 1) and the last review day */
    override fun reviewHistory(context: Context): List<ir.konkur.planner.bridge.HostReviewHistory> = runCatching {
        val cards = PlannerProgressHub.readEngine(context).reviewCards.value.filter { it.totalReviews > 0 }
        if (cards.isEmpty()) return emptyList()
        val byId = FlashcardAndQuizBank.lessonsById
        cards.groupBy { it.topicId }.mapNotNull { (lessonId, cs) ->
            val l = byId[com.example.data.LessonIdAliases.resolve(lessonId)] ?: return@mapNotNull null
            val good = (cs.minOf { it.leitnerBox } - 1).coerceAtLeast(0)
            ir.konkur.planner.bridge.HostReviewHistory(l.id, l.normalizedSubjectId(), l.grade.number.takeIf { it in 10..12 },
                PlannerLessonNumbers.bookLessonNo(l), good, cs.maxOf { it.lastReviewEpochDay })
        }
    }.getOrDefault(emptyList())

    /**
     * The app's part of the one report: completed lessons, questions answered inside lessons (the app's own tests, not the
     * planner's), how much of the reviewed material stayed, repeated mistakes and achievements. Only real evidence; a line
     * without enough data is left out.
     */
    override fun reportLines(context: Context): List<ir.konkur.planner.bridge.HostReportLine> = runCatching {
        val app = context.applicationContext
        val store = PlannerProgressHub.readStore(app)
        val engine = PlannerProgressHub.readEngine(app)
        val out = ArrayList<ir.konkur.planner.bridge.HostReportLine>()
        val done = store.lessonProgress.value.filter { it.isCompleted && !com.example.data.catalog.OptionalLibrary1406.isOptional(it.lessonId) }
        out += ir.konkur.planner.bridge.HostReportLine("درس‌های کامل‌شده", fa(done.size))
        val attempts = engine.examAttempts.value.mapNotNull { a ->
            val answered = a.questions.filterNot { it.wasSkipped }
            if (answered.isEmpty()) null else answered.count { it.isCorrect } * 100 / answered.size
        }
        if (attempts.isNotEmpty()) {
            val last = attempts.takeLast(5)
            out += ir.konkur.planner.bridge.HostReportLine("آزمون‌های داخل درس‌ها", fa(attempts.size),
                "درصد درست در ${fa(last.size)} آزمون آخر: " + last.joinToString(" ← ") { "${fa(it)}٪" })
        }
        // tests written back from the planner («برنامه: …») are already in the planner's own numbers above
        val results = store.examResults.value.filterNot { it.subjectTitle.startsWith("برنامه:") }
        if (results.isNotEmpty()) out += ir.konkur.planner.bridge.HostReportLine("آزمون‌های ثبت‌شده در اپ", fa(results.size),
            "میانگین درصد: ${fa(results.sumOf { it.scorePercent } / results.size)}٪")
        val cards = engine.reviewCards.value
        val reviews = cards.sumOf { it.totalReviews }
        if (reviews >= ReviewScheduler.MIN_REVIEWS_FOR_RETENTION) {
            val kept = 100 - cards.sumOf { it.errorCount }.coerceAtMost(reviews) * 100 / reviews
            out += ir.konkur.planner.bridge.HostReportLine("مرور سؤال‌ها: یادت ماند", "${fa(kept)}٪", "از ${fa(reviews)} بار مرور")
        }
        val byId = FlashcardAndQuizBank.lessonsById
        val repeated = cards.filter { it.errorCount >= 2 }.sortedByDescending { it.errorCount }.mapNotNull { byId[it.topicId]?.title }.distinct()
        if (repeated.isNotEmpty()) out += ir.konkur.planner.bridge.HostReportLine("درس‌هایی که چند بار اشتباه شد", fa(repeated.size),
            repeated.take(3).joinToString("، "))
        val ach = com.example.data.achievements.AchievementEvaluator.evaluate(com.example.data.achievements.AchievementEvidence(
            completedLessonIds = done.map { it.lessonId }.toSet(), completedStudyDays = store.completedDays.value,
            examAttempts = engine.examAttempts.value, reviewCards = cards))
        out += ir.konkur.planner.bridge.HostReportLine("دستاوردها", "${fa(ach.earned.size)} از ${fa(com.example.data.achievements.AchievementEvaluator.ALL.size)}",
            ach.nearestUnearned?.let { "بعدی: ${it.definition.title}" })
        out
    }.getOrDefault(emptyList())

    /** notes written on the app's old home-screen widget (other than the built-in default line) */
    override fun oldWidgetNotes(context: Context): List<String> = runCatching {
        val sp = context.applicationContext.getSharedPreferences("study_widget_prefs", Context.MODE_PRIVATE)
        sp.all.filterKeys { it.startsWith("note_") }.values.mapNotNull { (it as? String)?.trim() }.filter { it.isNotEmpty() }.distinct()
    }.getOrDefault(emptyList())

    override fun hadOldWidget(context: Context): Boolean = runCatching {
        context.applicationContext.getSharedPreferences("study_widget_prefs", Context.MODE_PRIVATE).all.keys.any { it.startsWith("mode_") }
    }.getOrDefault(false)

    /**
     * the app's «ظاهر» settings for the planner (one look across the app): light / dark, the Persian font (the planner's own
     * copy of Vazirmatn / Estedad / Shabnam; «نون» and an imported font as a font FILE the planner's widgets and
     * notification cards draw with), the colour palette or wallpaper colours, «اعداد فارسی» and «شروع هفته».
     */
    override fun appearance(context: Context): ir.konkur.planner.bridge.HostAppearance? = runCatching {
        val app = context.applicationContext
        // an always-dark look («شب کم‌نور») is dark whatever the light / dark setting says, like the app itself
        val alwaysDark = runCatching {
            com.example.ui.calm.AppLookState.init(app)
            com.example.ui.calm.AppLookState.look.skin?.alwaysDark == true
        }.getOrDefault(false)
        val dark = if (alwaysDark) true else when (com.example.ui.theme.AppThemeController.storedThemeMode(app)) {
            com.example.ui.theme.AppThemeMode.LIGHT -> false
            com.example.ui.theme.AppThemeMode.DARK -> true
            com.example.ui.theme.AppThemeMode.SYSTEM -> null
        }
        val font = when (com.example.ui.theme.AppThemeController.storedFontPreset(app)) {
            com.example.ui.theme.BuiltInFontPreset.SYSTEM -> "system"   // v58.3: the phone font (the app's default)
            com.example.ui.theme.BuiltInFontPreset.VAZIRMATN -> "vazirmatn"
            com.example.ui.theme.BuiltInFontPreset.ESTEDAD -> "estedad"
            com.example.ui.theme.BuiltInFontPreset.SHABNAM -> "shabnam"
            com.example.ui.theme.BuiltInFontPreset.NOON -> PlannerHostFonts.noonFile(app)?.let { "file:$it" }
            // an imported font: its file (app-private storage, readable by the widget provider in this process)
            null -> com.example.ui.theme.AppThemeController.storedCustomFontPath(app)
                ?.takeIf { java.io.File(it).exists() }?.let { "file:$it" }
        }
        val palette = com.example.ui.calm.storedCalmPalette(app)
        val scheme = palette.scheme(false)
        val darkScheme = palette.scheme(true)
        ir.konkur.planner.bridge.HostAppearance(
            dark = dark, font = font,
            accent = scheme.primary.toArgbInt(), accent2 = scheme.tertiary.toArgbInt(),
            dynamicColor = com.example.ui.theme.AppThemeController.storedDynamicColor(app),
            weekStart = com.example.ui.theme.AppThemeController.storedWeekStartDay(app),
            persianDigits = com.example.ui.theme.AppThemeController.storedPersianDigits(app),
            accentDark = darkScheme.primary.toArgbInt(), accent2Dark = darkScheme.tertiary.toArgbInt()
        )
    }.getOrNull()

    /** the colour the app's lesson lists give subject [hostSubjectId] (SubjectCatalog), so one subject has one colour */
    override fun subjectColor(context: Context, hostSubjectId: String): Int? = runCatching {
        SubjectCatalog.subjects.firstOrNull { it.id == hostSubjectId }?.color?.toArgbInt()
    }.getOrNull()

    private fun androidx.compose.ui.graphics.Color.toArgbInt(): Int = toArgb()

    private fun fa(n: Int): String = n.toString().map { c -> if (c in '0'..'9') '۰' + (c - '0') else c }.joinToString("")

    private fun currentAccount(): String? =
        ActiveAccount.uid ?: runCatching { com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
}

/** official textbook lesson numbers of the app's lessons, from its own book indexes (null for supplementary / zero lessons) */
internal object PlannerLessonNumbers {
    private val LEADING = Regex("^\\s*درس\\s*([0-9۰-۹]+)")

    fun bookLessonNo(l: ZeroLesson): Int? {
        BookIndex1406.slot(l.id)?.let { s -> return if (s.isBookLesson) s.lesson else null }
        val n = PhiloMathBookIndex1406.bookLessonNum(l.id) ?: SocialBookIndex1406.bookLessonNum(l.id)
            ?: DiniEnglishBookIndex1406.bookLessonNum(l.id) ?: ArabicBookIndex1406.bookLessonNum(l.id)
            ?: FarhangianBookIndex1406.bookLessonNum(l.id)
        if (n != null) return n.takeIf { it in 1..98 }
        return LEADING.find(l.title)?.groupValues?.get(1)?.let(::digits)
    }

    /**
     * The app lesson that teaches textbook lesson [lessonNo] of [hostSubjectId] in [grade] (10..12): first by the official
     * lesson number from the app's book indexes, then by title. Used by [MainAppPlannerHost.findLesson] and by the
     * lesson-map report test (PlannerLessonMapReportTest).
     */
    fun match(grade: Int, hostSubjectId: String, lessonNo: Int, title: String): ZeroLesson? {
        val g = Grade.entries.getOrNull(grade) ?: return null
        val candidates = FlashcardAndQuizBank.allLessons.filter { it.grade == g && it.normalizedSubjectId() == hostSubjectId }
        return candidates.filter { bookLessonNo(it) == lessonNo }.minByOrNull { it.sortKey } ?: byTitle(candidates, title)
    }

    /** how [match] found the lesson: "number", "title" or null (no match) — for the lesson-map report */
    fun matchKind(grade: Int, hostSubjectId: String, lessonNo: Int, title: String): String? {
        val g = Grade.entries.getOrNull(grade) ?: return null
        val candidates = FlashcardAndQuizBank.allLessons.filter { it.grade == g && it.normalizedSubjectId() == hostSubjectId }
        if (candidates.any { bookLessonNo(it) == lessonNo }) return "number"
        return if (byTitle(candidates, title) != null) "title" else null
    }

    fun byTitle(candidates: List<ZeroLesson>, title: String): ZeroLesson? {
        val t = norm(title)
        if (t.length < 3) return null
        return candidates.filter { norm(it.title).contains(t) }.minByOrNull { it.sortKey }
    }

    private fun norm(s: String) = s.replace('ي', 'ی').replace('ك', 'ک').replace("\u200c", " ").replace(Regex("\\s+"), " ").trim()

    private fun digits(s: String): Int? = s.map { c -> if (c in '۰'..'۹') '0' + (c - '۰') else c }.joinToString("").toIntOrNull()
}

/** the app's «نون» font as a file the planner's bitmap renderers (widgets, notification cards) can load */
internal object PlannerHostFonts {
    @Volatile private var noon: String? = null

    /** copies res/font/noon.ttf once into app-private storage; null when it cannot */
    fun noonFile(context: Context): String? {
        noon?.let { if (java.io.File(it).exists()) return it }
        return runCatching {
            val dir = java.io.File(context.filesDir, "planner_host_fonts").apply { mkdirs() }
            val f = java.io.File(dir, "noon.ttf")
            if (!f.exists() || f.length() == 0L) {
                val tmp = java.io.File(dir, "noon.ttf.tmp")
                context.resources.openRawResource(com.example.R.font.noon).use { input -> tmp.outputStream().use { input.copyTo(it) } }
                if (!tmp.renameTo(f)) { tmp.copyTo(f, overwrite = true); tmp.delete() }
            }
            f.absolutePath.also { noon = it }
        }.getOrNull()
    }
}
