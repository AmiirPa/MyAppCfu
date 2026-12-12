package com.example.ui.wash

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.adaptive.PlanItemKind
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.LessonPrerequisites
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.KonkoorSubjectsProgress
import com.example.ui.calm.LocalCalmPrefs
import com.example.ui.calm.MemorizablesQuickCard
import com.example.ui.calm.PathState
import com.example.ui.calm.Route
import com.example.ui.calm.StartLevel
import com.example.ui.calm.StudyInsightsCard
import com.example.ui.calm.TodayPick
import com.example.ui.calm.TodayPlanCard
import com.example.ui.calm.ToolId
import com.example.ui.calm.buildPathState
import com.example.ui.calm.buildSubjectSummaries
import com.example.ui.calm.daysUntilKonkoor1406
import com.example.ui.calm.displayLessonTitle
import com.example.ui.calm.faDigits
import com.example.ui.calm.gradeCaption
import com.example.ui.calm.pickTodayLesson
import com.example.ui.calm.rememberComputedOffMain
import com.example.ui.svgtext.Text
import com.example.ui.theme.LocalAppThemeController
import com.example.util.StreakCalculator
import kotlinx.coroutines.launch

/*
 * «امروز» در «موج رنگ»: برنامه مستقیم با درس بعدی باز می‌شود — تمام صفحه به رنگ همان درس، نام درس درشت،
 * تصویر برداری درس با شناوری آرام و یک دکمهٔ «شروع». با کشیدن افقی (یا کلید چپ/راست) پیشنهادهای بعدی
 * برنامهٔ امروز می‌آیند و رنگ صفحه نرم از یک درس به درس دیگر عوض می‌شود. پایین‌تر (با پیمایش): سطح شروع،
 * شمارش معکوس کنکور، برنامهٔ امروز، حفظی‌های همین درس، «هفتهٔ من» و بخش «بیشتر» (پایهٔ لازم، نمای پیشرفت،
 * پیشرفت دروس کنکور). همه همان داده‌ها و همان ورودی‌های «امروز» مینیمال‌اند.
 */
private val EMPTY_PATH = PathState(emptyList(), null, null, 0, 0)

private data class HeroCandidate(val lesson: ZeroLesson, val reason: String, val label: String)

@Composable
internal fun WashTodayScreen(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    streak: Int,
    scrollTo: String?,
    onScrolled: () -> Unit,
    onTodayKey: (String) -> Unit,
    onMenu: () -> Unit
) {
    val prefs = LocalCalmPrefs.current
    val controller = LocalAppThemeController.current
    val focusMinutes by viewModel.focusMinutesToday.collectAsStateWithLifecycle()
    val plan by viewModel.adaptiveDailyPlan.collectAsStateWithLifecycle()
    val all = uiState.allLessons
    val progress = uiState.lessonProgressMap
    val lessonById = remember(all) {
        if (FlashcardAndQuizBank.isGlobalCatalog(all)) FlashcardAndQuizBank.lessonsById else all.associateBy { it.id }
    }
    val startStage = prefs.startStage
    val fromZero = prefs.fromZero
    val planNow = plan
    val today = rememberComputedOffMain("wash_today", startStage, all, progress, fromZero, planNow) {
        val path = buildPathState(startStage, all, lessonById, progress)
        val planLearn = planNow?.items.orEmpty().filter { it.kind == PlanItemKind.LEARN }.map { it.lessonId to it.reason }
        val weakSubjects = planNow?.items.orEmpty().map { it.subjectId }.distinct()
        val pick = pickTodayLesson(all, progress, fromZero, weakSubjects, planLearn, path.nextLesson)
        val foundationHint = if (fromZero || all.isEmpty()) null
        else runCatching {
            LessonPrerequisites.nextFoundation(LessonPrerequisites.build(all), progress, weakSubjects)
        }.getOrNull()?.takeIf { it.isKey && it.lesson.id != pick?.lesson?.id }
        Triple(path, pick, foundationHint)
    }
    val path = today?.first ?: EMPTY_PATH
    val pick = today?.second
    val foundationHint = today?.third
    val daysLeft = remember { daysUntilKonkoor1406() }
    val planItems = remember(plan) { plan?.items.orEmpty() }

    // پیشنهادهای قهرمان: درس بعدی + تا سه درس دیگر از برنامهٔ امروز (بدون تکرار و بدون درس تمام‌شده)
    val candidates = remember(pick, planItems, lessonById, progress) {
        val list = ArrayList<HeroCandidate>()
        if (pick != null) {
            val label = when (pick.kind) {
                TodayPick.Kind.FROM_ZERO -> "از صفر"
                TodayPick.Kind.FOUNDATION -> "پایهٔ لازم"
                TodayPick.Kind.WEAKNESS -> "برای نقطه‌ضعفت"
                TodayPick.Kind.PATH -> if (path.doneLessons > 0) "ادامهٔ مسیر" else "پیشنهاد امروز"
            }
            list.add(HeroCandidate(pick.lesson, pick.reason, label))
        }
        for (item in planItems) {
            if (list.size >= 4) break
            val l = lessonById[item.lessonId] ?: continue
            if (list.any { it.lesson.id == l.id }) continue
            if (item.kind == PlanItemKind.LEARN && progress[l.id]?.isCompleted == true) continue
            val label = when (item.kind) {
                PlanItemKind.REVIEW -> "مرور"
                PlanItemKind.LEARN -> "یادگیری"
                PlanItemKind.TEST -> "تست"
            }
            list.add(HeroCandidate(l, item.reason, label))
        }
        list
    }
    val dark = LocalWashDark.current
    val keys = remember(candidates) { candidates.map { it.lesson.normalizedSubjectId() } }
    val pagerState = rememberPagerState { candidates.size.coerceAtLeast(1) }
    val heroKey = keys.getOrNull(pagerState.settledPage) ?: "today"
    LaunchedEffect(heroKey) { onTodayKey(heroKey) }
    val palettes = remember(keys, dark) { keys.map { WashPalette.colors(it, dark) } }
    val fallback = remember(dark) { WashPalette.colors("today", dark) }
    val motion = washMotionLevel()

    val subjectSummaries = remember(uiState.subjects, all, progress) { buildSubjectSummaries(uiState.subjects, all, progress) }
    var moreOpen by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LaunchedEffect(scrollTo) {
        if (scrollTo == "week") {
            // سرصفحه (۰)، سطح (۱)، برنامه (۲)، حفظی (۳)، هفته (۴)
            runCatching { listState.animateScrollToItem(4) }
            onScrolled()
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { ev ->
                // «حالت هانوفر»: * و # = پیشنهاد قبلی / بعدی
                if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (ev.key.nativeKeyCode) {
                    AndroidKeyEvent.KEYCODE_POUND -> {
                        if (pagerState.currentPage < candidates.lastIndex) scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        true
                    }
                    AndroidKeyEvent.KEYCODE_STAR -> {
                        if (pagerState.currentPage > 0) scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        true
                    }
                    else -> false
                }
            }
            .drawBehind {
                // گذار رنگ درس: بین رنگ صفحهٔ فعلی و صفحهٔ کناری بر اساس جابه‌جایی صفحه‌گردان (فقط در مرحلهٔ رسم).
                val n = palettes.size
                val (top, bottom) = if (n == 0) fallback.bg to fallback.bgDeep else {
                    val pos = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, (n - 1).toFloat())
                    val i = pos.toInt().coerceIn(0, n - 1)
                    val j = (i + 1).coerceAtMost(n - 1)
                    val f = if (motion == WashMotionLevel.OFF) (if (pos - i >= 0.5f) 1f else 0f) else pos - i
                    lerp(palettes[i].bg, palettes[j].bg, f) to lerp(palettes[i].bgDeep, palettes[j].bgDeep, f)
                }
                drawRect(Brush.verticalGradient(listOf(top, bottom)))
            }
    ) {
        val viewport = maxHeight
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("calm_today_screen"),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item(key = "hero", contentType = "hero") {
                val wc = palettes.getOrNull(pagerState.settledPage) ?: fallback
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = viewport)
                        .washBackground(wc, decorate = true, gradient = false)
                        .statusBarsPadding()
                ) {
                    WashTopBar(streak = streak, onMenu = onMenu)
                    if (all.isEmpty() || today == null) {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            WashIllustration("today", fallback, Modifier.size(140.dp))
                        }
                    } else if (candidates.isEmpty()) {
                        WashAllDoneHero(fallback, Modifier.weight(1f)) { nav.push(Route.Practice) }
                    } else {
                        HorizontalPager(
                            state = pagerState,
                            key = { candidates.getOrNull(it)?.lesson?.id ?: "p$it" },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .onPreviewKeyEvent { ev ->
                                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                    when (ev.key.nativeKeyCode) {
                                        // RTL: «بعدی» به سمت چپ
                                        AndroidKeyEvent.KEYCODE_DPAD_LEFT, AndroidKeyEvent.KEYCODE_6 -> {
                                            if (pagerState.currentPage < candidates.lastIndex) { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }; true } else false
                                        }
                                        AndroidKeyEvent.KEYCODE_DPAD_RIGHT, AndroidKeyEvent.KEYCODE_4 -> {
                                            if (pagerState.currentPage > 0) { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }; true } else false
                                        }
                                        else -> false
                                    }
                                }
                        ) { page ->
                            val cand = candidates[page]
                            val pc = palettes.getOrNull(page) ?: fallback
                            WashHero(
                                cand = cand,
                                colors = pc,
                                subjectDone = remember(cand.lesson.id, subjectSummaries) {
                                    subjectSummaries.firstOrNull { it.meta.id == keys.getOrNull(page) }?.fraction ?: 0f
                                },
                                started = progress[cand.lesson.id]?.isCompleted == true || path.doneLessons > 0,
                                compactHeight = viewport < 460.dp,
                                onOpen = { nav.openLesson(cand.lesson.id) }
                            )
                        }
                        if (candidates.size > 1) {
                            PagerDots(candidates.size, pagerState.currentPage, Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp))
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(20.dp))
                        Text("برنامهٔ امروز و هفتهٔ من", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
            item(key = "level", contentType = "level") {
                Column(Modifier.padding(top = 12.dp)) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WashChip(
                            if (com.example.ui.calm.hasAnyFromZero(all)) "از صفر" else "پایه‌ها اول",
                            selected = prefs.startLevel != StartLevel.KNOWS_BASICS,
                            onClick = { prefs.updateStartLevel(StartLevel.FROM_ZERO) },
                            modifier = Modifier.weight(1f)
                        )
                        WashChip(
                            "پایه‌ها را بلدم",
                            selected = prefs.startLevel == StartLevel.KNOWS_BASICS,
                            onClick = { prefs.updateStartLevel(StartLevel.KNOWS_BASICS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    WashCountdownRow(daysLeft, path.fraction) { nav.push(Route.Tool(ToolId.PATH_100)) }
                }
            }
            item(key = "plan", contentType = "plan") {
                if (planItems.isNotEmpty()) Column(Modifier.padding(top = 4.dp)) {
                    TodayPlanCard(planItems, lessonById, onOpenLesson = { id -> nav.openLesson(id) })
                }
            }
            item(key = "memo_quick", contentType = "memo_quick") {
                Box(Modifier.padding(top = 4.dp)) { MemorizablesQuickCard(nextLesson = pick?.lesson, nav = nav) }
            }
            item(key = "week", contentType = "week") {
                WashWeekCard(
                    days = uiState.completedStudyDays,
                    streak = streak,
                    minutes = focusMinutes,
                    goal = controller.dailyStudyGoalMinutes
                )
            }
            item(key = "more", contentType = "more") {
                WashMoreToggle(
                    expanded = moreOpen,
                    summary = listOfNotNull(if (foundationHint != null) "پایهٔ لازم" else null, "نمای پیشرفت", "پیشرفت دروس کنکور ۱۴۰۶").joinToString("، ")
                ) { moreOpen = !moreOpen }
            }
            if (moreOpen) {
                val f = foundationHint
                if (f != null) item(key = "foundation") {
                    WashCard(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp).testTag("today_foundation_card"),
                        onClick = { nav.openLesson(f.lesson.id) }
                    ) {
                        Text("پایهٔ لازم", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(displayLessonTitle(f.lesson), style = MaterialTheme.typography.titleMedium, maxLines = 4, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${faDigits(f.neededBy.size)} درس یازدهم/دوازدهم به این درس دهم تکیه دارند",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        WashGhostButton("همهٔ پایه‌های لازم", onClick = { nav.push(Route.Foundations) }, compact = true)
                    }
                }
                item(key = "insights") {
                    StudyInsightsCard(summaries = subjectSummaries, studyDays = uiState.completedStudyDays, today = remember { StreakCalculator.todayEpochDay() })
                }
                item(key = "subjects") {
                    KonkoorSubjectsProgress(
                        subjectSummaries,
                        onOpenSubject = { id -> nav.push(Route.Subject(id)) },
                        onAllSubjects = { nav.goToSubjectsRoot() }
                    )
                }
            }
        }
    }
}

@Composable
private fun WashHero(
    cand: HeroCandidate,
    colors: WashColors,
    subjectDone: Float,
    started: Boolean,
    compactHeight: Boolean,
    onOpen: () -> Unit
) {
    val meta = remember(cand.lesson.id) { SubjectCatalog.getSubjectById(cand.lesson.normalizedSubjectId()) }
    val title = remember(cand.lesson.id) { displayLessonTitle(cand.lesson) }
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
        val artSize = (maxHeight * 0.36f).coerceIn(84.dp, 220.dp)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.End) {
            Text(
                "الان · ${cand.label}",
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            Text(
                meta.shortTitle,
                style = if (compactHeight) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displaySmall,
                color = colors.ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().testTag("today_next_lesson_card")
            )
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                maxLines = if (compactHeight) 2 else 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                WashProgressBar(subjectDone, Modifier.weight(1f), height = 8.dp, color = colors.primary)
                Spacer(Modifier.width(8.dp))
                Text("${faDigits((subjectDone * 100).toInt())}٪", style = MaterialTheme.typography.labelMedium, color = colors.inkSoft)
            }
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                WashIllustration(meta.id, colors, Modifier.size(artSize), contentDescription = meta.shortTitle)
            }
            if (!compactHeight) {
                Text(
                    cand.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSoft,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                WashButton(
                    text = if (started) "ادامه" else "شروع",
                    icon = Icons.Filled.PlayArrow,
                    onClick = onOpen,
                    container = colors.primary,
                    content = colors.onPrimary,
                    modifier = Modifier.width(200.dp).testTag("today_start_button")
                )
            }
            Text(
                "حدود ${faDigits(cand.lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه · ${gradeCaption(cand.lesson.grade)}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSoft,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WashAllDoneHero(colors: WashColors, modifier: Modifier, onPractice: () -> Unit) {
    Column(modifier.fillMaxWidth().padding(horizontal = 22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        WashIllustration("complete", colors, Modifier.size(150.dp))
        Text("همهٔ درس‌های مسیر تمام شد!", style = MaterialTheme.typography.headlineSmall, color = colors.ink, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        WashButton("تمرین و تست", onClick = onPractice, container = colors.primary, content = colors.onPrimary)
    }
}

@Composable
private fun PagerDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Row(modifier.semantics { contentDescription = "پیشنهاد ${faDigits(current + 1)} از ${faDigits(count)}" }, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { i ->
            Box(
                Modifier
                    .size(width = if (i == current) 22.dp else 8.dp, height = 8.dp)
                    .clip(WashShapes.pill)
                    .background(if (i == current) c.onBackground else c.onBackground.copy(alpha = 0.35f))
            )
        }
    }
}

/** شمارش معکوس کنکور ۱۴۰۶ + پیشرفت مسیر (همان سرصفحهٔ «امروز» قبلی؛ لمس ← مسیر ۱ تا ۱۰۰). */
@Composable
private fun WashCountdownRow(daysLeft: Int, fraction: Float, onOpen: () -> Unit) {
    val c = MaterialTheme.colorScheme
    WashCard(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        onClick = onOpen,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${faDigits(daysLeft)} روز تا کنکور ۱۴۰۶", style = MaterialTheme.typography.titleMedium, color = c.onSurface)
                Text("تخمینی تا اعلام رسمی سنجش · مسیر ${faDigits((fraction * 100).toInt())}٪", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = c.onSurface, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(8.dp))
        WashProgressBar(fraction)
    }
}

@Composable
private fun WashMoreToggle(expanded: Boolean, summary: String, onToggle: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clip(WashShapes.m)
            .border(2.dp, c.outline, WashShapes.m)
            .clickable { onToggle() }
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("today_more_toggle"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(if (expanded) "کمتر" else "بیشتر", style = MaterialTheme.typography.titleSmall, color = c.onBackground)
            Text(summary, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Icon(
            Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = c.onBackground,
            modifier = Modifier.size(24.dp).then(if (expanded) Modifier.clip(CircleShape) else Modifier)
        )
    }
}

private val persianWeekInitials = listOf("ی", "د", "س", "چ", "پ", "ج", "ش")
private val persianWeekNames = listOf("یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه")
private val streakMilestones = setOf(3, 7, 14, 21, 30, 50, 75, 100, 150, 200, 365)

/** عدد پیوستگی با شعلهٔ برداری؛ عدد با «شمارش بالا رونده» به مقدار واقعی می‌رسد. */
@Composable
internal fun WashStreakBadge(streak: Int, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val wc = LocalWashColors.current ?: WashPalette.colors("streak", false)
    val motion = washMotionLevel()
    var shown by remember { mutableStateOf(if (motion == WashMotionLevel.OFF) streak else 0) }
    LaunchedEffect(streak) { shown = streak }
    val animated by animateIntAsState(shown, animationSpec = tween(if (motion == WashMotionLevel.OFF) 0 else 900), label = "streakTick")
    Row(
        modifier
            .heightIn(min = 44.dp)
            .clip(WashShapes.pill)
            .background(c.surface.copy(alpha = 0.85f))
            .padding(start = 6.dp, end = 12.dp)
            .semantics { contentDescription = "${faDigits(streak)} روز پیوسته" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        WashIllustration("streak", wc, Modifier.size(34.dp), idle = false)
        Text(faDigits(animated), style = MaterialTheme.typography.titleLarge.withNumberFont(), fontWeight = FontWeight.Black, color = c.onSurface)
    }
}

/** «هفتهٔ من» (از main/AI Studio و مینیمال): هدف دقیقه‌ای امروز، پیوستگی با عدد درشت، هفت روز هفته. */
@Composable
private fun WashWeekCard(days: Set<Long>, streak: Int, minutes: Int, goal: Int) {
    val c = MaterialTheme.colorScheme
    val today = remember { StreakCalculator.todayEpochDay() }
    val week = remember(today) { (6 downTo 0).map { today - it } }
    val goalFraction = if (goal <= 0) 0f else (minutes.toFloat() / goal).coerceIn(0f, 1f)
    val milestone = streak in streakMilestones
    val motion = washMotionLevel()
    var target by remember { mutableStateOf(if (motion == WashMotionLevel.OFF) streak else 0) }
    LaunchedEffect(streak) { target = streak }
    val tick by animateIntAsState(target, animationSpec = tween(if (motion == WashMotionLevel.OFF) 0 else 1100), label = "weekStreak")
    val wc = LocalWashColors.current ?: WashPalette.colors("streak", false)
    WashSectionTitle("هفتهٔ من")
    WashCard(modifier = Modifier.padding(horizontal = 20.dp).testTag("today_week_card")) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            WashIllustration("streak", wc, Modifier.size(64.dp))
            Spacer(Modifier.width(10.dp))
            Text(faDigits(tick), style = MaterialTheme.typography.displayMedium.withNumberFont(), color = c.onSurface)
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (streak > 0) "روز پیوسته" else "با کامل کردن یک درس، پیوستگی شروع می‌شود",
                    style = MaterialTheme.typography.titleSmall,
                    color = c.onSurface
                )
                Text("${faDigits(minutes)} از ${faDigits(goal)} دقیقهٔ امروز", style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
            }
        }
        if (milestone) {
            Text(
                "نقطهٔ عطف: ${faDigits(streak)} روز پشت سر هم!",
                style = MaterialTheme.typography.labelLarge,
                color = c.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        WashProgressBar(goalFraction)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            week.forEach { d ->
                val studied = d in days
                val isToday = d == today
                val idx = (((d + 4) % 7 + 7) % 7).toInt()
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.semantics {
                        contentDescription = persianWeekNames[idx] + (if (studied) "، خوانده شد" else if (isToday) "، امروز" else "")
                    }
                ) {
                    Text(
                        persianWeekInitials[idx],
                        style = MaterialTheme.typography.labelMedium,
                        color = c.onSurface,
                        fontWeight = if (isToday) FontWeight.Black else FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (studied) c.primary else Color.Transparent)
                            .border(2.dp, if (studied) c.primary else if (isToday) c.onSurface else c.outline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (studied) Icon(Icons.Filled.Check, contentDescription = null, tint = c.onPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
