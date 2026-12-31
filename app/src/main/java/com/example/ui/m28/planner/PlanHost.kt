package com.example.ui.m28.planner

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.Route
import com.example.ui.calm.ToolId
import com.example.ui.calm.SubjectGroup
import com.example.ui.calm.subjectGroupOf
import ir.konkur.planner.m28.A28Subject
import ir.konkur.planner.m28.UnitInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * v76: host adapters for the literal Moalem28 planner port (PlannerScreen / PlannerUi / PlannerWizard / PlannerViewModel).
 * Moalem28 reads its Content / UserState / AppViewModel / NavHostController; these small classes give the copied code the
 * same names on top of MyAppCfu's lessons, progress and navigator, so the copied screens stay line-for-line Moalem28's.
 */

class PlanJob(val id: String, val title: String)
class PlanSubj(val id: String, val title: String, val questions: Int)
class PlanDomain(val id: String, val title: String, val share: String, val subjects: List<PlanSubj>)

/** The part of Moalem28's Content the planner reads, built off the main thread from MyAppCfu's lessons. */
class Content(
    val units: List<UnitInfo>,
    val subjects: List<A28Subject>,
    private val domains: List<PlanDomain>,
    private val lessonIds: Map<Pair<String, Int>, String>,
) {
    fun job(@Suppress("UNUSED_PARAMETER") id: String): PlanJob = PlanJob(JOB_ID, "کنکور انسانی و فرهنگیان")
    fun domainsFor(@Suppress("UNUSED_PARAMETER") id: String): List<PlanDomain> = domains
    fun notesFor(subjectId: String): Any? = if (units.any { it.subjectId == subjectId }) subjectId else null
    fun lessonIdAt(subjectId: String, index: Int): String? = lessonIds[subjectId to index]

    companion object {
        const val JOB_ID = "konkur_ensani"

        /** Konkur subjects of the plan: the specialised and general subjects (main path lessons only). */
        fun build(state: KonkoorUiState): Content {
            val metas = state.subjects.associateBy { it.id }
            val groups = listOf(SubjectGroup.SPECIALIZED, SubjectGroup.GENERAL)
            val bySubject = state.allLessons
                .filter { subjectGroupOf(it.subjectId) in groups && !com.example.data.catalog.OptionalLibrary1406.isOptional(it.id) }
                .groupBy { it.subjectId }
            val units = ArrayList<UnitInfo>()
            val ids = HashMap<Pair<String, Int>, String>()
            val qCount = HashMap<String, Int>()
            state.allQuizQuestions.forEach { q -> qCount[q.subjectId] = (qCount[q.subjectId] ?: 0) + 1 }
            val domains = groups.map { g ->
                val subs = state.subjects.filter { subjectGroupOf(it.id) == g && bySubject[it.id].orEmpty().isNotEmpty() }
                PlanDomain(g.name.lowercase(), g.title, "", subs.map { s -> PlanSubj(s.id, s.shortTitle.ifBlank { s.title }, coefficientOf(s.konkoorCoefficient)) })
            }
            bySubject.forEach { (sid, list) ->
                val title = metas[sid]?.shortTitle?.ifBlank { metas[sid]?.title } ?: sid
                val hasQs = (qCount[sid] ?: 0) > 0
                list.sortedBy { it.orderIndex }.forEachIndexed { i, l ->
                    val idx = i + 1
                    units += UnitInfo(l.id, sid, title, idx, l.title, l.estimatedMinutes.coerceIn(15, 180), hasQs, l.keyPoints.isNotEmpty())
                    ids[sid to idx] = l.id
                }
            }
            val subjects = domains.flatMap { d -> d.subjects.map { s -> A28Subject(s.id, s.title, d.id, s.questions.toDouble().coerceAtLeast(1.0)) } }
            return Content(units, subjects, domains, ids)
        }

        /** «ضریب ۸ کنکور انسانی …» → 8; subjects with no Konkur coefficient count 2 */
        private fun coefficientOf(text: String): Int {
            val t = buildString { for (ch in text) append(if (ch in '۰'..'۹') '0' + (ch - '۰') else ch) }
            return Regex("ضریب\\s*(\\d+)").find(t)?.groupValues?.get(1)?.toIntOrNull() ?: 2
        }
    }
}

/** The part of Moalem28's UserState the planner reads. */
class UserState(
    val jobId: String,
    val planDone: Map<String, Long>,
    val planRev: Set<String>,
    val thursdaySchool: Boolean = true,
    val subjectMinutes: Map<String, Int> = emptyMap(),
    val target: String = "",
)

/** Moalem28 AppViewModel.markLesson → MyAppCfu lesson progress. */
class AppViewModel(private val vm: KonkoorViewModel, private val state: () -> KonkoorUiState) {
    fun markLesson(lessonId: String, done: Boolean) {
        val s = state()
        val lesson = s.allLessons.firstOrNull { it.id == lessonId } ?: return
        val prev = s.lessonProgressMap[lessonId]
        vm.saveLessonState(
            lesson = lesson, isCompleted = done, isBookmarked = prev?.isBookmarked ?: false,
            userNote = prev?.userNote ?: "",
            masteryPercent = if (done) maxOf(prev?.masteryPercent ?: 0, 80) else (prev?.masteryPercent ?: 0),
        )
    }
}

/** Moalem28 NavHostController.go(route) → MyAppCfu routes. */
class NavHostController(private val nav: CalmNavigator, private val content: () -> Content?) {
    fun go(route: String) {
        val p = route.split('/')
        when (p.firstOrNull()) {
            "lesson", "lessonm" -> {
                val sid = p.getOrNull(1) ?: return
                val idx = p.getOrNull(2)?.toIntOrNull() ?: return
                content()?.lessonIdAt(sid, idx)?.let { nav.push(Route.Lesson(it)) } ?: nav.push(Route.Subject(sid))
            }
            "quiz" -> {
                val key = p.getOrNull(1).orEmpty(); val n = p.getOrNull(2)?.toIntOrNull() ?: 10
                if (key.startsWith("all")) nav.push(Route.Quiz(null, n)) else nav.push(Route.Quiz(key, n))
            }
            "notes" -> p.getOrNull(1)?.let { nav.push(Route.Subject(it)) }
            "flash" -> nav.push(Route.Flashcards(p.getOrNull(1)))
            "past" -> nav.push(Route.Tool(ToolId.EXAM_ARCHIVE))
            "timer" -> nav.push(Route.Tool(ToolId.FOCUS_TIMER))
        }
    }

    fun popBackStack() { nav.pop() }
}

fun quizRoute(key: String, n: Int): String = "quiz/$key/$n"

/**
 * The planner tab in the Moalem28 look: Moalem28 PlannerScreen (امروز / هفته / پیشرفت / تنظیمات / راهنما, the 6-step
 * wizard and its dialogs) on MyAppCfu data.
 */
@Composable
fun M28PlannerTab(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val ctx = LocalContext.current
    val lessonsKey = uiState.allLessons.size to uiState.allQuizQuestions.size
    val content by produceState<Content?>(null, lessonsKey) {
        value = withContext(Dispatchers.Default) { runCatching { Content.build(uiState) }.getOrNull() }
    }
    val c = content
    if (c == null) {
        com.example.ui.m28.ScreenList(title = "برنامه‌ریز مطالعه", subtitle = "در حال بارگذاری…") {}
        return
    }
    val planDone = remember(uiState.lessonProgressMap) {
        val zone = java.time.ZoneId.systemDefault()
        uiState.lessonProgressMap.values.filter { it.isCompleted }.associate { p ->
            p.lessonId to runCatching { java.time.Instant.ofEpochMilli((p.updatedAt?.seconds ?: 0L) * 1000L).atZone(zone).toLocalDate().toEpochDay() }.getOrDefault(0L)
        }
    }
    val st = remember(planDone) { UserState(Content.JOB_ID, planDone, emptySet()) }
    var stateRef by remember { mutableStateOf(uiState) }
    stateRef = uiState
    val avm = remember(viewModel) { AppViewModel(viewModel) { stateRef } }
    val hnav = remember(nav) { NavHostController(nav) { content } }
    @Suppress("UNUSED_VARIABLE") val unused = ctx
    PlannerScreen(c, st, avm, hnav)
}
