package com.example.ui.calm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.adaptive.PlanItemKind
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.m28.AdaptiveGrid
import com.example.ui.m28.AppChip
import com.example.ui.m28.AppIcons
import com.example.ui.m28.AppMark
import com.example.ui.m28.BookArt
import com.example.ui.m28.Compact
import com.example.ui.m28.EmptyState
import com.example.ui.m28.FancyCard
import com.example.ui.m28.IdentityBands
import com.example.ui.m28.M28QuickTile
import com.example.ui.m28.M28SubjectRings
import com.example.ui.m28.M28SubjectTile
import com.example.ui.m28.M28WeekCard
import com.example.ui.m28.ProgressRing
import com.example.ui.m28.ScreenList
import com.example.ui.m28.SectionTitle
import com.example.ui.m28.WrapRow
import com.example.ui.m28.success
import com.example.ui.m28.danger
import com.example.ui.m28.adaptiveGridItems
import com.example.ui.m28.animatedInt
import com.example.ui.m28.fa
import com.example.util.StreakCalculator

/*
 * v73 «عین معلم ۲۸»: home («خانه») and the quiz tab («آزمون») are literal ports of Moalem28's
 * ui/screens/HomeScreen.kt and QuizScreens.QuizHomeScreen (same ScreenList / HeroHeader with the girih backdrop /
 * FancyCard / AdaptiveGrid / QuickTile / WeekCard / SubjectRingCard / SubjectTile, same order, paddings and texts).
 * Only the data is MyAppCfu's:
 *   countdown «تا آزمون (تخمینی …)»        → «تا کنکور <date from the planner's exam dates>»
 *   tiles درسنامه/تست/ادوار/تایمر/برنامه/دروس/منابع/ظاهر → درس‌ها tab / آزمون tab / exam archive / focus timer /
 *       planner / all lessons / resources / appearance settings (Moalem28 TileHues order kept)
 *   «امروز، <روز>» blocks                  → the Konkur planner's sessions of today (start–end), else today's adaptive plan
 *   quiz «آزمون جامع از همه دروس رشته»     → mixed quiz over all subjects with the chosen 5/10/20/40 count
 *   «سؤال‌های غلط من»                       → the smart-review queue («مرور امروز»)
 *   «اصل سؤالات ادوار (دفترچه کامل)»       → Konkur / نهایی booklet archive
 *   «سابقه آزمون‌ها»                        → the app's own exam attempts
 * Moalem28-only cards with no MyAppCfu data (قبول شو apps, psychology majors, مشاوره ماده ۲۸, common subjects, daily tip)
 * are not drawn. Data is built off the main thread; lists are keyed lazy rows; no infinite animation.
 */

/** Moalem28 TileHues: identity-band slots of the home quick tiles (green, purple, brown, orange, blue, teal, indigo, magenta). */
private val M28TileHues = intArrayOf(1, 3, 8, 5, 0, 4, 7, 6)

@Composable
internal fun M28HomeScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator) {
    val prefs = LocalCalmPrefs.current
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val focusMinutes by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val plan by viewModel.adaptiveDailyPlan.collectAsStateWithLifecycle()
    val examAttempts by viewModel.adaptiveExamAttempts.collectAsStateWithLifecycle()
    val all = uiState.allLessons
    val progressMap = uiState.lessonProgressMap
    val lessonById = remember(all) {
        if (FlashcardAndQuizBank.isGlobalCatalog(all)) FlashcardAndQuizBank.lessonsById else all.associateBy { it.id }
    }
    val path = rememberComputedOffMain("m28_home_path", prefs.startStage, all, progressMap) {
        buildPathState(prefs.startStage, all, lessonById, progressMap)
    }
    val progress = path?.fraction ?: 0f
    val daysLeft = remember(ctx) { daysUntilKonkoor1406(ctx) }
    val examLabel = remember(ctx) { runCatching { ir.konkur.planner.bridge.HostExamDates.konkurLabel(ctx) }.getOrDefault("۱۱ تیر ۱۴۰۶") }
    val streak = remember(uiState.completedStudyDays) { StreakCalculator.currentStreak(uiState.completedStudyDays) }
    val week by androidx.compose.runtime.produceState<M28WeekData?>(null, uiState.completedStudyDays, focusMinutes, progressMap, examAttempts) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching { computeM28Week(ctx, uiState.completedStudyDays, focusMinutes, progressMap, examAttempts) }.getOrNull()
        }
    }
    val avgQuiz: Int? = remember(examAttempts) {
        examAttempts.takeLast(10).filter { it.questions.isNotEmpty() }
            .map { a -> a.questions.count { it.isCorrect } * 100.0 / a.questions.size }
            .takeIf { it.isNotEmpty() }?.average()?.toInt()
    }
    val rings by androidx.compose.runtime.produceState(emptyList<com.example.ui.m28.M28SubjectProgress>(), uiState.subjects, all, progressMap) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val quick = runCatching { m28QuickRings(uiState.subjects, progressMap) }.getOrDefault(emptyList())
            runCatching {
                if (all.isNotEmpty()) buildSubjectSummaries(uiState.subjects, all, progressMap).map { sm ->
                    com.example.ui.m28.M28SubjectProgress(sm.meta.id, sm.meta.shortTitle.ifBlank { sm.meta.title }, sm.fraction, "${faDigits(sm.total)} درس")
                }.ifEmpty { quick } else quick
            }.getOrDefault(quick)
        }
    }
    // today's study blocks: the Konkur planner's sessions when it is set up, else the adaptive daily plan
    val konkurOpened = remember { com.example.planner.bridge.PlannerLaunch.available && ir.konkur.planner.bridge.PlannerToday.isActive(ctx) }
    val konkurActive = androidx.compose.runtime.produceState(false, konkurOpened) {
        value = konkurOpened && ir.konkur.planner.bridge.PlannerToday.isSetUp(ctx)
    }.value
    val sessionsFlow: kotlinx.coroutines.flow.Flow<List<ir.konkur.planner.bridge.PlannerToday.Session>> = remember(konkurActive) {
        if (konkurActive) ir.konkur.planner.bridge.PlannerToday.sessionsFlow(ctx) else kotlinx.coroutines.flow.flowOf(emptyList())
    }
    val sessions = sessionsFlow.collectAsStateWithLifecycle(initialValue = emptyList()).value
    val cs = MaterialTheme.colorScheme
    val blocks: List<M28DayBlock> = remember(sessions, plan, lessonById, cs) {
        if (sessions.isNotEmpty()) sessions.map { s ->
            M28DayBlock("${hhmm(s.start)}–${hhmm(s.end)}", s.title, when (s.status) { "done" -> cs.tertiary; "missed" -> cs.error; else -> cs.primary })
        } else plan?.items.orEmpty().map { it ->
            val title = lessonById[it.lessonId]?.let { l -> displayLessonTitle(l) } ?: it.reason
            M28DayBlock("${faDigits(it.minutes)} دقیقه", title, when (it.kind) { PlanItemKind.LEARN -> cs.primary; PlanItemKind.TEST -> cs.tertiary; PlanItemKind.REVIEW -> cs.secondary })
        }
    }
    val dayName = remember { m28WeekdayName() }
    val extras = rememberM28Extras()
    val psychJobs = rememberM28Jobs()
    val tip = remember(extras) { tipOfToday(extras?.tips.orEmpty()) }
    val tiles = remember(nav) {
        listOf<Triple<String, () -> androidx.compose.ui.graphics.vector.ImageVector, () -> Unit>>(
            Triple("درسنامه", { AppIcons.Notes }) { nav.goToSubjectsRoot() },
            Triple("تست", { AppIcons.Test }) { nav.selectTab(CalmTab.PRACTICE) },
            Triple("ادوار", { AppIcons.Past }) { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) },
            Triple("تایمر", { AppIcons.Timer }) { nav.push(Route.Tool(ToolId.FOCUS_TIMER)) },
            Triple("برنامه", { AppIcons.Plan }) { nav.openPlan() },
            Triple("دروس", { AppIcons.Subjects }) { nav.push(Route.Tool(ToolId.ALL_LESSONS)) },
            Triple("منابع", { AppIcons.Books }) { nav.push(Route.Resources) },
            Triple("ظاهر", { AppIcons.Theme }) { nav.push(Route.Tool(ToolId.ADVANCED_SETTINGS)) },
        )
    }
    val tileTags = listOf("m28_tile_notes", "m28_tile_quiz", "m28_tile_past", "m28_tile_timer", "m28_tile_plan", "m28_tile_subjects", "m28_tile_resources", "m28_tile_look")

    Box(Modifier.fillMaxSize().testTag("calm_today_screen")) {
    // v76: Moalem28 «سلام <نام>» (name from «تنظیمات › اطلاعات من», kept only on this phone)
    M28Profile.ensure(androidx.compose.ui.platform.LocalContext.current)
    ScreenList(
        title = if (M28Profile.name.isBlank()) "سلام" else "سلام ${M28Profile.name}",
        subtitle = remember { com.example.ui.m28.jalaliToday() },
        trailing = if (Compact.on) null else ({ AppMark(Modifier.size(52.dp).shadow(6.dp, RoundedCornerShape(30), ambientColor = cs.primary, spotColor = cs.primary)) }),
    ) {
        item(key = "count", contentType = "count") {
            FancyCard(accent = cs.primary, modifier = Modifier.testTag("m28_countdown_card"), onClick = { nav.push(Route.Tool(ToolId.PATH_100)) }) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val roomy = maxWidth >= 330.dp
                    val ring = if (maxWidth < 260.dp) 64.dp else 76.dp
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (daysLeft >= 0) "${daysLeft.fa()} روز" else "—",
                                style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = cs.primary,
                            )
                            Text("تا کنکور ($examLabel)".fa(), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            val wm = (week?.minutes?.sum() ?: focusMinutes)
                            Text("این هفته ${wm.fa()} دقیقه مطالعه" + (avgQuiz?.let { " • میانگین تست ${it.fa()}٪" } ?: ""), style = MaterialTheme.typography.bodySmall)
                        }
                        if (roomy && !Compact.on) BookArt(76.dp)
                        Spacer(Modifier.width(6.dp))
                        ProgressRing(progress, modifier = Modifier.size(ring), stroke = 7.dp) {
                            Text("${animatedInt((progress * 100).toInt(), 1300).fa()}٪", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }
        item(key = "tiles", contentType = "tiles") {
            val small = Compact.on
            AdaptiveGrid(
                tiles.size, minCell = if (small) 60.dp else 72.dp,
                modifier = Modifier.padding(horizontal = if (small) 6.dp else 12.dp, vertical = if (small) 2.dp else 4.dp).testTag("m28_quick_tiles"),
                spacing = if (small) 4.dp else 6.dp, maxColumns = 8,
            ) { i ->
                val (l, ic, go) = tiles[i]
                M28QuickTile(l, ic(), IdentityBands[M28TileHues[i % M28TileHues.size] % IdentityBands.size], Modifier.fillMaxWidth().testTag(tileTags[i]), go)
            }
        }
        item(key = "week", contentType = "week") {
            val w = week ?: M28WeekData.EMPTY
            M28WeekCard(
                minutes = w.minutes, today = w.today, streak = streak, lessonsWeek = w.lessons, quizzesWeek = w.quizzes,
                studiedDays = w.studied, onClick = { nav.push(Route.Tool(ToolId.FOCUS_TIMER)) },
            )
        }
        if (rings.isNotEmpty()) {
            item(key = "rings_t", contentType = "section") { SectionTitle("پیشرفت درس‌های من") }
            item(key = "rings", contentType = "rings") { M28SubjectRings(rings) { id -> nav.push(Route.Subject(id)) } }
        }
        // v74: Moalem28 «مشاوره: ماده ۲۸ یا فرهنگیان؟» card (data copied from Moalem28 into m28_extras.json)
        // v75: Moalem28 «اپ‌های قبول شو» card → MyAppCfu's exam archive (Qabulsho apps not copied: 43 MB)
        item(key = "qabulsho", contentType = "advice") { M28QabulHomeCard { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) } }
        // v76: Moalem28 «با مدرک روانشناسی در کدام رشته‌ها…» card (jobs copied into m28_jobs.json)
        if (!psychJobs.isNullOrEmpty()) item(key = "psych", contentType = "advice") { M28PsychHomeCard(psychJobs) { nav.push(Route.Tool(ToolId.COUNSELING, "m28psych")) } }
        if (extras?.advice?.isNotEmpty() == true) item(key = "advice", contentType = "advice") { M28AdviceHomeCard { nav.push(Route.Tool(ToolId.COUNSELING, "m28advice")) } }
        // v75: Moalem28 «دروس مشترک همه رشته‌ها» strip (فارسی، عربی، دین و زندگی، انگلیسی)
        m28CommonStrip(M28_COMMON_SUBJECTS.mapNotNull { id -> uiState.subjects.firstOrNull { it.id == id }?.let { id to it.title } }, nav)
        item(key = "today_t", contentType = "section") { SectionTitle("امروز، $dayName") }
        item(key = "today", contentType = "today") {
            FancyCard(onClick = { nav.openPlan() }, accent = cs.secondary, modifier = Modifier.testTag("m28_home_today_card")) {
                if (blocks.isEmpty()) EmptyState(AppIcons.Plan, "امروز برنامه مطالعه‌ای نداری", "برای تنظیم برنامه بزن.")
                blocks.take(8).forEach { b ->
                    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(b.color))
                        Spacer(Modifier.width(8.dp))
                        Text(b.time.fa(), style = MaterialTheme.typography.labelMedium, color = b.color, fontWeight = FontWeight.Bold, modifier = Modifier.width(92.dp))
                        Text(b.title.fa(), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        if (tip.isNotBlank()) item(key = "tip", contentType = "tip") { M28TipCard(tip) }
    }
    }
}

@androidx.compose.runtime.Immutable
internal class M28DayBlock(val time: String, val title: String, val color: Color)

private fun hhmm(min: Int): String = "%02d:%02d".format((min / 60).coerceIn(0, 23), (min % 60).coerceAtLeast(0))

private fun m28WeekdayName(): String = when (java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)) {
    java.util.Calendar.SATURDAY -> "شنبه"; java.util.Calendar.SUNDAY -> "یکشنبه"; java.util.Calendar.MONDAY -> "دوشنبه"
    java.util.Calendar.TUESDAY -> "سه‌شنبه"; java.util.Calendar.WEDNESDAY -> "چهارشنبه"; java.util.Calendar.THURSDAY -> "پنجشنبه"
    else -> "جمعه"
}

/* ───────────────────────────── «آزمون» (Moalem28 QuizHomeScreen) ───────────────────────────── */

@Composable
internal fun M28QuizHomeScreen(viewModel: KonkoorViewModel, uiState: KonkoorUiState, nav: CalmNavigator, asPage: Boolean = false) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensurePracticeBankLoaded() }
    var count by rememberSaveable { mutableIntStateOf(10) }
    val queue by viewModel.adaptiveReviewQueue.collectAsStateWithLifecycle()
    val attempts by viewModel.adaptiveExamAttempts.collectAsStateWithLifecycle()
    val subjects = remember(uiState.subjects) { uiState.subjects.filter { it.id != "farhangian" } }
    // question pool per subject, counted off the main thread (Moalem28 poolSizes)
    val sizes = androidx.compose.runtime.produceState(emptyMap<String, Int>(), uiState.allQuizQuestions) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching {
                if (FlashcardAndQuizBank.isGlobalQuizzes(uiState.allQuizQuestions)) FlashcardAndQuizBank.quizQuestionsBySubject.mapValues { it.value.size }
                else uiState.allQuizQuestions.groupingBy { com.example.data.curriculum.SubjectCatalog.getSubjectById(it.subjectId).id }.eachCount()
            }.getOrDefault(emptyMap())
        }
    }.value
    val lastBySubject = remember(attempts) {
        attempts.filter { it.questions.isNotEmpty() }.groupBy { it.subjectId }.mapValues { (_, l) ->
            val a = l.maxBy { it.startedAtEpochDay }; a.questions.count { q -> q.isCorrect } * 100 / a.questions.size
        }
    }
    val cs = MaterialTheme.colorScheme
    val m28Setup = m28Look()
    Box(Modifier.fillMaxSize().testTag("practice_hero")) {
    ScreenList(
        title = "آزمون",
        subtitle = "تست تألیفی + اصل سؤالات کنکور • نمره با یک‌سوم منفی",
        onBack = if (asPage) ({ nav.pop() }) else null,
        header = {
            Spacer(Modifier.height(10.dp))
            WrapRow {
                listOf(5, 10, 20, 40).forEach { n ->
                    AppChip(selected = count == n, onClick = { count = n }, label = { Text("${n.fa()} سؤال") }, modifier = Modifier.testTag("practice_count_$n"))
                }
            }
            Spacer(Modifier.height(8.dp))
            WrapRow {
                Button(onClick = { nav.push(Route.Quiz(null, count)) }, modifier = Modifier.testTag("practice_m28_quick_quiz")) {
                    Icon(Icons.Rounded.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("آزمون جامع از همه دروس")
                }
                if (queue.isNotEmpty()) OutlinedButton(onClick = { nav.push(Route.Review) }, modifier = Modifier.testTag("practice_review_button")) {
                    Icon(Icons.Rounded.Replay, null, tint = cs.error); Spacer(Modifier.width(6.dp)); Text("مرور امروز (${queue.size.fa()})")
                }
            }
        },
    ) {
        item(key = "past", contentType = "past") {
            FancyCard(onClick = { nav.push(Route.Tool(ToolId.EXAM_ARCHIVE)) }, accent = cs.tertiary, modifier = Modifier.testTag("practice_exam")) {
                Text("اصل سؤالات کنکور و نهایی (دفترچه کامل)", fontWeight = FontWeight.Bold)
                Text("آرشیو دفترچه‌های سال‌های قبل با کلید", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
        }
        item(key = "per_t", contentType = "section") { SectionTitle("تست هر درس (تألیفی + کنکور)") }
        adaptiveGridItems(subjects.size, minCell = 250.dp, keyPrefix = "qg", hPad = if (Compact.on) 6.dp else 16.dp, vPad = if (Compact.on) 2.dp else 4.dp, spacing = if (Compact.on) 4.dp else 10.dp, maxColumns = 3) { i ->
            val s = subjects[i]
            val last = lastBySubject[s.id]
            val n = sizes[s.id] ?: 0
            M28SubjectTile(
                id = s.id, title = s.title,
                line = (if (n > 0) "${n.fa()} سؤال" else "آزمون کوتاه با پاسخ تشریحی") + (last?.let { " • آخرین: ${it.fa()}٪" } ?: ""),
                progress = last?.let { (it / 100f).coerceIn(0f, 1f) },
                // v77: Moalem28 SubjectTile `share` badge — the subjects examined in every Konkur group carry
                // «مشترک در همه رشته‌ها» (ShareBadge, globe); the others have none (Moalem28 shows none for one job)
                share = if (s.id in M28_COMMON_SUBJECTS) "مشترک در همه رشته‌ها" else null,
                modifier = Modifier.testTag("practice_subject_quiz_${s.id}"),
            ) { if (m28Setup) nav.push(Route.QuizSetup(s.id)) else nav.push(Route.Quiz(s.id, count)) }
        }
        if (attempts.isNotEmpty()) {
            item(key = "hist_t", contentType = "section") { SectionTitle("سابقه آزمون‌ها") }
            val recent = attempts.sortedByDescending { it.startedAtEpochDay }.take(15)
            recent.forEachIndexed { idx, r ->
                item(key = "hist_${r.id}_$idx", contentType = "hist") {
                    val total = r.questions.size
                    val correct = r.questions.count { it.isCorrect }
                    val wrong = r.questions.count { !it.isCorrect && !it.wasSkipped }
                    val pct = if (total == 0) 0 else correct * 100 / total
                    // v76: Moalem28 colours (green / red) and the Jalali date first in the line
                    val col = if (pct >= 50) cs.success else cs.danger
                    val date = remember(r.startedAtEpochDay) { runCatching { ir.konkur.planner.m28.Jalali.format(java.time.LocalDate.ofEpochDay(r.startedAtEpochDay)) + " • " }.getOrDefault("") }
                    FancyCard(accent = col) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(r.title.fa(), fontWeight = FontWeight.Bold)
                                Text("${date}درست ${correct}، غلط ${wrong}، از ${total}".fa(), style = MaterialTheme.typography.labelMedium)
                            }
                            Text("${pct.fa()}٪", fontWeight = FontWeight.Black, color = col, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }
    }
    }
}

/* ───────────────────────────── «تایمر» (home tile) ───────────────────────────── */

@Composable
internal fun M28FocusTimerScreen(viewModel: KonkoorViewModel, nav: CalmNavigator, uiState: com.example.ui.KonkoorUiState? = null) {
    // v74/v76: literal port of Moalem28 TimerScreen: header ring (160–260 dp, digits sized from the ring), play/pause
    // FilledIconButton + reset OutlinedIconButton, hint line; «زمان‌بندی» presets, «درس در حال مطالعه» subject chips and
    // «آمار مطالعه هر درس» (M28TimerSubjects, local). No pulse (no infinite animation); the ring glides over each second.
    val ps by com.example.ui.sharedPomodoroTimer.state.collectAsStateWithLifecycle()
    val focusMinutes by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(ps.isRunning) { view.keepScreenOn = ps.isRunning; onDispose { view.keepScreenOn = false } }
    val total = if (ps.isBreak) ps.breakSeconds else ps.focusSeconds
    val cs = MaterialTheme.colorScheme
    // v76: Moalem28 «درس در حال مطالعه» — the Konkur specialised + general subjects; first visit = the first one
    val sctx = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val subjects = remember(uiState?.subjects) {
        uiState?.subjects.orEmpty().filter { subjectGroupOf(it.id) == SubjectGroup.SPECIALIZED || subjectGroupOf(it.id) == SubjectGroup.GENERAL }
            .map { it.id to it.shortTitle.ifBlank { it.title } }
    }
    val storedSubject by M28TimerSubjects.subject(sctx).collectAsStateWithLifecycle()
    val subjectSecs by M28TimerSubjects.seconds(sctx).collectAsStateWithLifecycle()
    val subject = storedSubject?.takeIf { id -> id == "free" || subjects.any { it.first == id } } ?: subjects.firstOrNull()?.first ?: "free"
    androidx.compose.runtime.LaunchedEffect(subject) { if (subject != storedSubject) M28TimerSubjects.setSubject(sctx, subject) }
    val subjectTitle = subjects.firstOrNull { it.first == subject }?.second
    val subjCol = if (subject == "free") cs.primary else com.example.ui.m28.subjectColor(subject)
    val ringCol = if (ps.isBreak) cs.secondary else subjCol
    // v76: Moalem28 TimerScreen — notification permission (Android 13+) asked straight from the system, the first time
    // the timer is started (no explainer dialog, as in Moalem28)
    val tctx = androidx.compose.ui.platform.LocalContext.current
    var askedNotif by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    val notifLauncher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) {
        runCatching { ir.konkur.planner.ui.NotificationAsk.markAsked(tctx) }
    }
    val startOrPause = {
        val wasRunning = ps.isRunning
        com.example.ui.sharedPomodoroTimer.toggle()
        if (!wasRunning && android.os.Build.VERSION.SDK_INT >= 33 && !askedNotif &&
            androidx.core.content.ContextCompat.checkSelfPermission(tctx, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) { askedNotif = true; runCatching { ir.konkur.planner.ui.NotificationAsk.markRequested(tctx) }; notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS) }
    }
    Box(Modifier.fillMaxSize().testTag("m28_timer_screen")) {
    ScreenList(
        title = "تایمر پومودورو",
        subtitle = if (ps.isBreak) "استراحت — بلند شو، آب بخور" else "تمرکز روی: ${subjectTitle ?: "مطالعه آزاد"}".fa(),
        onBack = { nav.pop() },
        header = {
            Spacer(Modifier.height(16.dp))
            BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                val ring = (maxWidth * 0.62f).coerceIn(160.dp, 260.dp).coerceAtMost((androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.48f).dp.coerceAtLeast(140.dp))
                val digitSize = with(androidx.compose.ui.platform.LocalDensity.current) { (ring * 0.22f).toPx().toSp() }
                ProgressRing(ps.secondsLeft.toFloat() / total, modifier = Modifier.size(ring), stroke = ring * 0.07f, color = ringCol, durationMs = if (ps.isRunning) 1000 else 500, linear = ps.isRunning) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            String.format(java.util.Locale.US, "%02d:%02d", ps.secondsLeft / 60, ps.secondsLeft % 60).fa(),
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = digitSize, lineHeight = digitSize * 1.15f),
                            fontWeight = FontWeight.Black, maxLines = 1, softWrap = false, color = ringCol,
                        )
                        Text(if (ps.isBreak) "استراحت" else "تمرکز", maxLines = 1, style = MaterialTheme.typography.labelLarge.copy(fontSize = digitSize * 0.38f))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                androidx.compose.material3.FilledIconButton(
                    onClick = startOrPause,
                    modifier = Modifier.size(64.dp).testTag("m28_timer_toggle"),
                    colors = androidx.compose.material3.IconButtonDefaults.filledIconButtonColors(containerColor = ringCol, contentColor = com.example.ui.m28.readableOn(ringCol)),
                ) {
                    androidx.compose.animation.Crossfade(ps.isRunning, animationSpec = androidx.compose.animation.core.tween(180), label = "pp") { r ->
                        Icon(if (r) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (r) "توقف تایمر" else "شروع تایمر", modifier = Modifier.size(36.dp))
                    }
                }
                Spacer(Modifier.width(16.dp))
                androidx.compose.material3.OutlinedIconButton(onClick = { com.example.ui.sharedPomodoroTimer.reset() }, modifier = Modifier.size(64.dp)) {
                    Icon(Icons.Rounded.Refresh, "شروع دوباره تایمر", tint = cs.primary)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (ps.isBreak) "بعد از استراحت، تایمر برای جلسه بعدی منتظر تو می‌ماند."
                else "می‌توانی بین صفحه‌های برنامه جابه‌جا شوی؛ تایمر ادامه می‌دهد و در پایان جلسه، دقیقه‌ها خودکار ثبت می‌شود.",
                style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            )
        },
    ) {
        item(key = "sched_t") { SectionTitle("زمان‌بندی") }
        item(key = "sched") {
            WrapRow(Modifier.padding(horizontal = 16.dp), spacing = 6.dp) {
                com.example.ui.PomodoroState.PRESETS.forEach { (w, b) ->
                    AppChip(selected = ps.focusSeconds == w * 60 && ps.breakSeconds == b * 60, onClick = { com.example.ui.sharedPomodoroTimer.setPreset(w, b) }, label = { Text("${w.fa()}/${b.fa()} دقیقه") })
                }
            }
        }
        if (subjects.isNotEmpty()) {
            item(key = "subj_t") { SectionTitle("درس در حال مطالعه") }
            item(key = "subj") {
                WrapRow(Modifier.padding(horizontal = 16.dp), spacing = 6.dp) {
                    subjects.forEach { (id, title) ->
                        val sc = com.example.ui.m28.subjectColor(id)
                        AppChip(
                            selected = subject == id, onClick = { M28TimerSubjects.setSubject(sctx, id) }, color = sc,
                            label = { Row(verticalAlignment = Alignment.CenterVertically) { Icon(com.example.ui.m28.subjectIcon(id), null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text(title.fa()) } },
                        )
                    }
                }
            }
        }
        item(key = "stats_t") { SectionTitle("آمار مطالعه هر درس") }
        item(key = "stats") {
            FancyCard {
                // minutes per subject (Moalem28); minutes recorded before v76 (no subject) and today's total come from
                // MyAppCfu's focus log, shown as «مطالعه آزاد» when nothing was counted per subject yet
                val entries = remember(subjects, subjectSecs, focusMinutes) {
                    val mins = subjectSecs.mapValues { it.value / 60 }.filterValues { it > 0 }
                    val known = mins.filterKeys { it == "free" || subjects.any { s -> s.first == it } }
                    val other = mins.filterKeys { it != "free" && subjects.none { s -> s.first == it } }.values.sum()
                    val base = if (known.isEmpty() && other == 0 && focusMinutes > 0) mapOf("free" to focusMinutes) else known
                    (base + if (other > 0) mapOf("\u0000other" to other) else emptyMap()).entries.sortedByDescending { it.value }
                }
                if (entries.isEmpty()) EmptyState(AppIcons.Timer, "هنوز جلسه‌ای ثبت نشده", "اولین پومودورو را شروع کن!")
                val maxV = (entries.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
                entries.forEach { (k, v) ->
                    val sc = if (k == "free" || k.startsWith("\u0000")) cs.primary else com.example.ui.m28.subjectColor(k)
                    Column(Modifier.padding(vertical = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(subjects.firstOrNull { it.first == k }?.second?.fa() ?: if (k == "free") "مطالعه آزاد" else "سایر دروس", Modifier.weight(1f))
                            com.example.ui.m28.Pill("${v.fa()} دقیقه", sc)
                        }
                        com.example.ui.m28.SmoothBar(v.toFloat() / maxV, color = sc, height = 5.dp, modifier = Modifier.padding(top = 3.dp))
                    }
                }
            }
        }
    }
    }
}
