package com.example.ui.calm

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.adaptive.PlanItemKind
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.LessonPrerequisites
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.KonkoorUiState
import com.example.ui.KonkoorViewModel
import com.example.ui.calm.art.HeroRing
import com.example.ui.calm.art.StreakFlame
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text
import com.example.ui.PomodoroState
import com.example.ui.sharedPomodoroTimer
import com.example.ui.theme.LocalAppThemeController
import com.example.util.StreakCalculator
import java.util.Calendar

private val EMPTY_TODAY_PATH = PathState(emptyList(), null, null, 0, 0)

/**
 * «امروز» (clean-ui): پیدا = درس بعدی + جلسه‌های امروز برنامه‌ریز («همه‌ی برنامه» → تب «برنامه‌ریز»)؛ اگر کارت برنامه
 * نیست، یک پیوند به تب «برنامه‌ریز». پشت «بیشتر»: شمارش معکوس، مرور مضارع، پایهٔ لازم، هفتهٔ من و پیوندها (هیچ کدام حذف نشده).
 * فهرست پیشرفت هر درس و «نمای پیشرفت» → درس‌ها › پیشرفت (Route.Progress)؛ «حفظ‌کردنی‌ها» → تب «تمرین»؛
 * «سطح شروع» → «من». «همه‌ی برنامه» تب «برنامه‌ریز» را باز می‌کند ([onOpenPlan]).
 */
@Composable
fun TodayScreen(
    viewModel: KonkoorViewModel,
    uiState: KonkoorUiState,
    nav: CalmNavigator,
    onOpenPlan: () -> Unit = { nav.openPlan() }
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
    val today = rememberComputedOffMain("today", startStage, all, progress, fromZero, planNow) {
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
    val path = today?.first ?: EMPTY_TODAY_PATH
    val pick = today?.second
    val foundationHint = today?.third
    val streak = remember(uiState.completedStudyDays) { StreakCalculator.currentStreak(uiState.completedStudyDays) }
    val todayCtx = androidx.compose.ui.platform.LocalContext.current
    val daysLeft = remember(todayCtx) { daysUntilKonkoor1406(todayCtx) }
    val dayIndex = remember {
        val now = System.currentTimeMillis()
        java.util.concurrent.TimeUnit.MILLISECONDS.toDays(now + java.util.TimeZone.getDefault().getOffset(now))
    }
    // perf: کش سبک آخرین «درس امروز» در SharedPreferences تا در قاب اول پس از باز شدن برنامه
    // بلافاصله خودِ کارت واقعی نشان داده شود (نه مستطیل خالی یا نوار بارگذاری).
    val cachedToday = remember(todayCtx, fromZero) {
        readTodayPickSnapshot(todayCtx, fromZero)
    }
    // فقط برای اولین نصب (وقتی هنوز کشی نیست): به‌جای صبر برای کل ۱۸۶ منبع درسی، فقط یک درس
    // (۱ تا ۸ فایل) روی ترد پس‌زمینه بارگذاری می‌شود تا کارت «همین یک قدم امروز» فوراً ظاهر شود.
    val fastPick by androidx.compose.runtime.produceState<TodayPickSnapshot?>(
        initialValue = null,
        key1 = fromZero,
        key2 = all.isEmpty(),
        key3 = cachedToday != null
    ) {
        if (!all.isEmpty() || cachedToday != null) {
            value = null
            return@produceState
        }
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            runCatching {
                val pool = LessonPrerequisites.SUBJECT_ORDER
                if (pool.isEmpty()) return@withContext null
                val startIdx = ((dayIndex % pool.size + pool.size) % pool.size).toInt()
                val tries = if (fromZero) minOf(pool.size, 6) else 1
                var fallbackLesson: com.example.data.curriculum.ZeroLesson? = null
                var chosen: com.example.data.curriculum.ZeroLesson? = null
                for (offset in 0 until tries) {
                    val sid = pool[(startIdx + offset) % pool.size]
                    val subLessons = FlashcardAndQuizBank.loadSubjectLessons(sid)
                    if (subLessons.isEmpty()) continue
                    if (fallbackLesson == null) fallbackLesson = subLessons.firstOrNull { progress[it.id]?.isCompleted != true }
                    val candidate = if (fromZero) {
                        subLessons.firstOrNull { it.isFromZeroFoundation() && progress[it.id]?.isCompleted != true }
                    } else {
                        subLessons.firstOrNull { progress[it.id]?.isCompleted != true }
                    }
                    if (candidate != null) {
                        chosen = candidate
                        break
                    }
                }
                val lesson = chosen ?: fallbackLesson ?: return@withContext null
                val sid = lesson.normalizedSubjectId()
                val isZero = lesson.isFromZeroFoundation()
                TodayPickSnapshot(
                    lessonId = lesson.id,
                    title = displayLessonTitle(lesson),
                    subjectId = sid,
                    caption = if (isZero) "پایه از صفر"
                    else listOfNotNull(bookTitleFor(sid, lesson.grade), bookEditionLabel(lesson.grade)).joinToString(" · "),
                    reason = if (fromZero && isZero) "پایه از صفر: اول این را بخوان تا درس‌های کتاب ساده شوند."
                    else "پیشنهاد امروز برای شروع سریع.",
                    kindName = if (fromZero && isZero) TodayPick.Kind.FROM_ZERO.name else TodayPick.Kind.PATH.name,
                    estimatedMinutes = lesson.estimatedMinutes.coerceAtLeast(5),
                    done = 0,
                    total = 0,
                    fromZero = fromZero
                )
            }.getOrNull()
        }
    }
    // وقتی کارت از کش نمایش داده می‌شود، درس مربوط به آن را پیش‌بارگذاری کن تا لمس کاربر بی‌درنگ باز شود.
    androidx.compose.runtime.LaunchedEffect(cachedToday?.subjectId, all.isEmpty()) {
        val sid = cachedToday?.subjectId
        if (all.isEmpty() && !sid.isNullOrBlank()) {
            FlashcardAndQuizBank.prefetchSubject(sid)
        }
    }
    // ذخیرهٔ آخرین کارت واقعی برای اجراهای بعدی (apply غیرمسدودکننده روی دیسک).
    androidx.compose.runtime.LaunchedEffect(pick?.lesson?.id, path.doneLessons, path.totalLessons, fromZero) {
        val p = pick ?: return@LaunchedEffect
        val sid = p.lesson.normalizedSubjectId()
        val snap = TodayPickSnapshot(
            lessonId = p.lesson.id,
            title = displayLessonTitle(p.lesson),
            subjectId = sid,
            caption = if (p.lesson.isFromZeroFoundation()) "پایه از صفر"
            else listOfNotNull(bookTitleFor(sid, p.lesson.grade), bookEditionLabel(p.lesson.grade)).joinToString(" · "),
            reason = p.reason,
            kindName = p.kind.name,
            estimatedMinutes = p.lesson.estimatedMinutes.coerceAtLeast(5),
            done = path.doneLessons,
            total = path.totalLessons,
            fromZero = fromZero
        )
        saveTodayPickSnapshot(todayCtx, snap)
    }

    val header: @Composable () -> Unit = {
        TodayHeader(daysLeft = daysLeft, fraction = path.fraction, onRing = { nav.push(Route.Tool(ToolId.PATH_100)) })
    }
    val next: @Composable () -> Unit = {
        val instantSnap = cachedToday ?: fastPick
        when {
            (all.isEmpty() || today == null) && instantSnap != null -> NextLessonCardView(
                title = instantSnap.title,
                subjectId = instantSnap.subjectId,
                caption = instantSnap.caption,
                reason = instantSnap.reason,
                kind = runCatching { TodayPick.Kind.valueOf(instantSnap.kindName) }.getOrDefault(TodayPick.Kind.PATH),
                estimatedMinutes = instantSnap.estimatedMinutes,
                done = instantSnap.done,
                total = instantSnap.total,
                focusMinutes = focusMinutes,
                onOpen = { nav.openLesson(instantSnap.lessonId) }
            )
            all.isEmpty() || today == null -> CalmCard(
                modifier = Modifier
                    .padding(horizontal = Space.screen)
                    .testTag("today_loading_card"),
                contentPadding = PaddingValues(horizontal = Space.l, vertical = Space.xl)
            ) {
                Text(
                    text = "در حال آماده کردن درس امروز…",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(Space.m))
                androidx.compose.material3.LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape)
                )
            }
            pick == null -> FinishedCard(onPractice = { nav.push(Route.Practice) })
            else -> NextLessonCard(
                pick = pick,
                done = path.doneLessons,
                total = path.totalLessons,
                focusMinutes = focusMinutes,
                onOpen = { nav.openLesson(pick.lesson.id) }
            )
        }
    }
    val foundation: @Composable () -> Unit = {
        val f = foundationHint
        if (f != null) {
            FoundationHintRow(
                lesson = f.lesson,
                title = displayLessonTitle(f.lesson),
                neededBy = f.neededBy.size,
                onOpen = { nav.openLesson(f.lesson.id) }
            )
        }
    }
    // مرور شگرد مضارع (روز ۱، ۳، ۷، ۳۰ پس از تسلط): فقط کارت داخل برنامه، بی اعلان؛ وقتی مروری نرسیده چیزی نمی‌کشد.
    val mozareReview: @Composable () -> Unit = {
        com.example.ui.learn.MozareReviewTodayCard(onOpen = { nav.openLesson(com.example.ui.learn.MozareTrick.HOME_LESSON) })
    }
    val planItems = remember(plan) { plan?.items.orEmpty() }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val konkurOpened = remember { com.example.planner.bridge.PlannerLaunch.available && ir.konkur.planner.bridge.PlannerToday.isActive(ctx) }
    // only a planner that was SET UP (onboarding done) replaces the older daily card; one that was merely opened would show
    // «امروز جلسه‌ای در برنامه نیست» forever
    val konkurActive = androidx.compose.runtime.produceState(false, konkurOpened) {
        value = konkurOpened && ir.konkur.planner.bridge.PlannerToday.isSetUp(ctx)
    }.value
    // live: re-read whenever the planner's sessions of today change (a log in the planner / notification / widget, a
    // re-plan, a sync after a lesson finished here); was read once per app-progress change and went stale
    val konkurSessionsFlow: kotlinx.coroutines.flow.Flow<List<ir.konkur.planner.bridge.PlannerToday.Session>?> = remember(konkurActive) {
        if (konkurActive) ir.konkur.planner.bridge.PlannerToday.sessionsFlow(ctx)
        else kotlinx.coroutines.flow.flowOf(emptyList())
    }
    val konkurSessions: List<ir.konkur.planner.bridge.PlannerToday.Session>? =
        konkurSessionsFlow.collectAsStateWithLifecycle(initialValue = null).value
    val todayPlan: @Composable () -> Unit = {
        if (konkurActive) KonkurTodayCard(konkurSessions, onOpenLesson = { id -> nav.openLesson(id) }, onOpenPlan = onOpenPlan, maxRows = 3)
        else TodayPlanCard(planItems, lessonById, onOpenLesson = { id -> nav.openLesson(id) })
    }
    val more: @Composable () -> Unit = { TodayMoreLinks(nav) }
    val week: @Composable () -> Unit = {
        WeekCard(
            days = uiState.completedStudyDays,
            streak = streak,
            minutes = focusMinutes,
            goal = controller.dailyStudyGoalMinutes,
            onOpenProgress = { nav.push(Route.Progress) }
        )
    }
    val homeSections = LocalHomeSections.current
    val hasPlanCard = konkurActive || planItems.isNotEmpty()
    // clean-ui: اگر کارت برنامهٔ امروز نیست، فقط یک پیوند به تب «برنامه‌ریز»
    val planLink: @Composable () -> Unit = {
        GroupCard {
            LinkRow(
                title = "برنامه‌ریز",
                icon = CalmTab.PLANNER.icon,
                tint = Tone.primary,
                tag = "today_planner_link",
                onClick = onOpenPlan
            )
        }
    }
    // clean-ui: چیزهای اضافه (شمارش معکوس، مرور مضارع، پایهٔ لازم، هفتهٔ من، پیوندها) پشت یک «بیشتر»؛ هیچ کدام حذف نشده
    var moreOpen by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    val moreRow: @Composable () -> Unit = { MoreFoldRow("today_more_fold", moreOpen, onToggle = { moreOpen = !moreOpen }) }
    val availWidthDp = LocalScreenWidthDp.current ?: androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
    val twoColumns = availWidthDp >= 680
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().testTag("calm_today_screen"),
        verticalArrangement = Arrangement.spacedBy(Space.stack),
        contentPadding = PaddingValues(top = Space.s, bottom = Space.xxxl)
    ) {
        // «ظاهر و چیدمان» › «یک فهرست خانه»: بخش‌های دیگر این‌جا (نوار پایین در این چیدمان نیست)
        homeSections?.let { go -> item(key = "home_sections", contentType = "home_sections") { HomeSectionsList(go) } }
        if (twoColumns) {
            item(key = "cols", contentType = "cols") {
                Row(
                    Modifier.fillMaxWidth().testTag("today_two_columns"),
                    horizontalArrangement = Arrangement.spacedBy(Space.stack),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1.1f), verticalArrangement = Arrangement.spacedBy(Space.stack)) {
                        next()
                        if (hasPlanCard) todayPlan() else planLink()
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.stack)) {
                        moreRow()
                        if (moreOpen) {
                            Column(Modifier.testTag("today_more_fold_content"), verticalArrangement = Arrangement.spacedBy(Space.stack)) {
                                header()
                                mozareReview()
                                foundation()
                                week()
                                more()
                            }
                        }
                    }
                }
            }
        } else {
            item(key = "next", contentType = "next") { next() }
            if (hasPlanCard) item(key = "plan", contentType = "plan") { todayPlan() }
            else item(key = "plan_link", contentType = "plan_link") { planLink() }
            item(key = "more_fold", contentType = "more_fold") { moreRow() }
            if (moreOpen) {
                item(key = "hdr", contentType = "hdr") { Box(Modifier.testTag("today_more_fold_content")) { header() } }
                item(key = "mozare_review", contentType = "mozare_review") { mozareReview() }
                if (foundationHint != null) item(key = "foundation", contentType = "foundation") { foundation() }
                item(key = "week", contentType = "week") { week() }
                item(key = "more", contentType = "more") { more() }
            }
        }
    }
}

private fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "صبح بخیر"
    in 12..16 -> "ظهر بخیر"
    in 17..19 -> "عصر بخیر"
    else -> "شب بخیر"
}

@Composable
private fun TodayHeader(daysLeft: Int, fraction: Float, onRing: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val pct = "${faDigits((fraction * 100).toInt())}٪"
    val ringInteraction = remember { MutableInteractionSource() }
    val headerCtx = androidx.compose.ui.platform.LocalContext.current
    val dateLine = remember(headerCtx) { konkoor1406DateLine(headerCtx) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Space.screen, end = Space.screen, top = Space.l, bottom = Space.xs)
            .testTag("today_hero")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    greetingFor(hour),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = c.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(Modifier.height(Space.xs))
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier
                        .semantics(mergeDescendants = true) { contentDescription = "${faDigits(daysLeft)} روز تا کنکور ۱۴۰۶، تاریخ تخمینی" }
                        .testTag("today_countdown")
                ) {
                    Text(
                        faDigits(daysLeft),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = c.onSurface,
                        maxLines = 1
                    )
                    Spacer(Modifier.width(Space.s))
                    Text(
                        "روز تا کنکور ۱۴۰۶",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurfaceVariant,
                        maxLines = 2,
                        modifier = Modifier.padding(bottom = Space.xs)
                    )
                }
                Text(
                    dateLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(Space.m))
            Surface(
                onClick = onRing,
                interactionSource = ringInteraction,
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .pressScale(ringInteraction, 0.94f)
                    .semantics { contentDescription = "پیشرفت کلی $pct؛ مسیر ۱ تا ۱۰۰" }
                    .testTag("today_header_progress_ring")
            ) {
                HeroRing(fraction = fraction, size = 54.dp, stroke = 3.5.dp, label = pct)
            }
        }
    }
}

@Composable
internal fun StartLevelChip(level: StartLevel?, onChange: (StartLevel) -> Unit) {
    val c = MaterialTheme.colorScheme
    val motion = transitionsEnabled()
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.xs),
        horizontalArrangement = Arrangement.spacedBy(Space.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StartLevel.entries.forEach { l ->
            val selected = l == (level ?: StartLevel.FROM_ZERO)
            val interaction = remember { MutableInteractionSource() }
            val bg by animateColorAsState(
                targetValue = if (selected) c.primaryContainer else c.surfaceContainerHigh,
                animationSpec = if (motion) tween(com.example.ui.calm.ds.Motion.SHORT) else tween(0),
                label = "startLevelBg"
            )
            Surface(
                onClick = { onChange(l) },
                interactionSource = interaction,
                shape = RoundedCornerShape(Radius.s),
                color = bg,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .pressScale(interaction, 0.97f)
                    .testTag("start_level_${l.name.lowercase()}")
            ) {
                Text(
                    text = if (l == StartLevel.FROM_ZERO) "شروع از صفر" else "پایه‌ها را بلدم",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) c.onPrimaryContainer else c.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = Space.m, vertical = Space.m)
                )
            }
        }
    }
}

private data class TodayPickSnapshot(
    val lessonId: String,
    val title: String,
    val subjectId: String,
    val caption: String,
    val reason: String,
    val kindName: String,
    val estimatedMinutes: Int,
    val done: Int,
    val total: Int,
    val fromZero: Boolean
)

private const val TODAY_PREFS = "calm_ui_prefs"
private const val KEY_TODAY_PREFIX = "today_pick_v1_"

private fun readTodayPickSnapshot(ctx: android.content.Context, fromZero: Boolean): TodayPickSnapshot? {
    val sp = ctx.getSharedPreferences(TODAY_PREFS, android.content.Context.MODE_PRIVATE)
    val lessonId = sp.getString("${KEY_TODAY_PREFIX}id", null) ?: return null
    val title = sp.getString("${KEY_TODAY_PREFIX}title", null) ?: return null
    val subjectId = sp.getString("${KEY_TODAY_PREFIX}subject", null) ?: return null
    val savedFromZero = sp.getBoolean("${KEY_TODAY_PREFIX}zero", fromZero)
    if (savedFromZero != fromZero) return null
    return TodayPickSnapshot(
        lessonId = lessonId,
        title = title,
        subjectId = subjectId,
        caption = sp.getString("${KEY_TODAY_PREFIX}caption", "").orEmpty(),
        reason = sp.getString("${KEY_TODAY_PREFIX}reason", "").orEmpty(),
        kindName = sp.getString("${KEY_TODAY_PREFIX}kind", TodayPick.Kind.PATH.name).orEmpty(),
        estimatedMinutes = sp.getInt("${KEY_TODAY_PREFIX}mins", 10).coerceAtLeast(5),
        done = sp.getInt("${KEY_TODAY_PREFIX}done", 0),
        total = sp.getInt("${KEY_TODAY_PREFIX}total", 0),
        fromZero = savedFromZero
    )
}

private fun saveTodayPickSnapshot(ctx: android.content.Context, snap: TodayPickSnapshot) {
    ctx.getSharedPreferences(TODAY_PREFS, android.content.Context.MODE_PRIVATE).edit()
        .putString("${KEY_TODAY_PREFIX}id", snap.lessonId)
        .putString("${KEY_TODAY_PREFIX}title", snap.title)
        .putString("${KEY_TODAY_PREFIX}subject", snap.subjectId)
        .putString("${KEY_TODAY_PREFIX}caption", snap.caption)
        .putString("${KEY_TODAY_PREFIX}reason", snap.reason)
        .putString("${KEY_TODAY_PREFIX}kind", snap.kindName)
        .putInt("${KEY_TODAY_PREFIX}mins", snap.estimatedMinutes)
        .putInt("${KEY_TODAY_PREFIX}done", snap.done)
        .putInt("${KEY_TODAY_PREFIX}total", snap.total)
        .putBoolean("${KEY_TODAY_PREFIX}zero", snap.fromZero)
        .apply()
}

@Composable
private fun NextLessonCard(
    pick: TodayPick,
    done: Int,
    total: Int,
    focusMinutes: Int,
    onOpen: () -> Unit
) {
    val lesson = pick.lesson
    val subjectId = remember(lesson.id) { lesson.normalizedSubjectId() }
    val caption = remember(lesson.id) {
        if (lesson.isFromZeroFoundation()) "پایه از صفر"
        else listOfNotNull(bookTitleFor(subjectId, lesson.grade), bookEditionLabel(lesson.grade)).joinToString(" · ")
    }
    val title = remember(lesson.id) { displayLessonTitle(lesson) }
    NextLessonCardView(
        title = title,
        subjectId = subjectId,
        caption = caption,
        reason = pick.reason,
        kind = pick.kind,
        estimatedMinutes = lesson.estimatedMinutes.coerceAtLeast(5),
        done = done,
        total = total,
        focusMinutes = focusMinutes,
        onOpen = onOpen
    )
}

@Composable
private fun NextLessonCardView(
    title: String,
    subjectId: String,
    caption: String,
    reason: String,
    kind: TodayPick.Kind,
    estimatedMinutes: Int,
    done: Int,
    total: Int,
    focusMinutes: Int,
    onOpen: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    val meta = remember(subjectId) { SubjectCatalog.getSubjectById(subjectId) }
    val accent = readableAccent(meta.color)
    val kindLabel = when (kind) {
        TodayPick.Kind.FROM_ZERO -> "از صفر"
        TodayPick.Kind.FOUNDATION -> "پایهٔ لازم"
        TodayPick.Kind.WEAKNESS -> "برای نقطه‌ضعفت"
        TodayPick.Kind.PATH -> if (done > 0) "ادامهٔ مسیر" else "پیشنهاد امروز"
    }
    Column(Modifier.padding(horizontal = Space.screen, vertical = Space.m)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "همین یک قدم امروز",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = c.onBackground,
                modifier = Modifier.weight(1f)
            )
            Text(
                kindLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = c.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(Space.s))
        CalmCard(
            modifier = Modifier.testTag("today_next_lesson_card"),
            onClick = onOpen,
            contentPadding = PaddingValues(Space.xl)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("today_next_lesson_hero")
            ) {
                Text(
                    meta.shortTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (caption.isNotBlank()) {
                    Text(
                        " · $caption",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false).testTag("today_next_lesson_book")
                    )
                }
            }
            Spacer(Modifier.height(Space.m))
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = c.onSurface
            )
            Spacer(Modifier.height(Space.s))
            Text(
                reason,
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant
            )
            Spacer(Modifier.height(Space.l))
            QuickFocusTimerRow(accent = accent, focusMinutes = focusMinutes)
            Spacer(Modifier.height(Space.l))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "حدود ${faDigits(estimatedMinutes)} دقیقه",
                        style = MaterialTheme.typography.labelMedium,
                        color = c.onSurfaceVariant
                    )
                    if (total > 0) {
                        Spacer(Modifier.height(Space.xs))
                        ThinProgress(done.toFloat() / total, height = 4.dp, barColor = c.primary, modifier = Modifier.widthIn(max = 160.dp))
                    }
                }
                Spacer(Modifier.width(Space.m))
                PrimaryAction(
                    text = if (done > 0) "ادامه" else "شروع",
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    onClick = onOpen,
                    modifier = Modifier.testTag("today_start_button")
                )
            }
        }
    }
}

/**
 * Isolated live Pomodoro quick timer strip bound to [sharedPomodoroTimer].
 * Kept in its own composable scope so the 1-second tick only recomposes this strip,
 * keeping TodayScreen scrolling smooth and jank-free.
 */
@Composable
private fun QuickFocusTimerRow(accent: Color, focusMinutes: Int) {
    val c = MaterialTheme.colorScheme
    val timer by sharedPomodoroTimer.state.collectAsStateWithLifecycle()
    val clockText = remember(timer.secondsLeft) {
        val m = timer.secondsLeft / 60
        val s = timer.secondsLeft % 60
        faDigits("%02d:%02d".format(m, s))
    }
    val totalForPhase = if (timer.isBreak) PomodoroState.BREAK_SECONDS else PomodoroState.FOCUS_SECONDS
    val elapsed = (1f - (timer.secondsLeft.toFloat() / totalForPhase)).coerceIn(0f, 1f)
    val isActive = timer.isRunning || timer.isBreak
    val timerTint = when {
        timer.isBreak -> CalmSuccess
        timer.isRunning -> c.error
        else -> c.onSurfaceVariant
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_quick_timer_strip")
    ) {
        HorizontalDivider(thickness = hairline(), color = c.outlineVariant.copy(alpha = 0.65f))
        Spacer(Modifier.height(Space.s))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.s),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Filled.Timer,
                contentDescription = null,
                tint = timerTint,
                modifier = Modifier.size(18.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = when {
                        timer.isBreak -> "استراحت سریع"
                        timer.isRunning -> "تمرکز در حال اجرا"
                        else -> "تایمر سریع مطالعه"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = if (isActive) c.onSurface else c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "امروز: ${faDigits(focusMinutes)} دقیقه",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Text(
                text = clockText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isActive) timerTint else c.onSurface,
                maxLines = 1
            )
            IconButton(
                onClick = { sharedPomodoroTimer.toggle() },
                modifier = Modifier.testTag("today_quick_timer_toggle")
            ) {
                Icon(
                    imageVector = if (timer.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (timer.isRunning) "مکث تایمر" else "شروع تایمر",
                    tint = if (isActive) timerTint else accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (elapsed > 0f || timer.isRunning) {
                IconButton(
                    onClick = { sharedPomodoroTimer.reset() },
                    modifier = Modifier.testTag("today_quick_timer_reset")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "بازنشانی تایمر",
                        tint = c.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (elapsed > 0f) {
            Spacer(Modifier.height(Space.xs))
            ThinProgress(fraction = elapsed, height = 3.dp, barColor = timerTint)
        }
        Spacer(Modifier.height(Space.s))
        HorizontalDivider(thickness = hairline(), color = c.outlineVariant.copy(alpha = 0.65f))
    }
}

@Composable
private fun FinishedCard(onPractice: () -> Unit) {
    HeroBanner(
        title = "همهٔ درس‌های مسیر خوانده شد",
        subtitle = "حالا وقت تثبیت با آزمون و مرور است.",
        modifier = Modifier.padding(horizontal = Space.screen, vertical = Space.m)
    ) {
        PrimaryAction("تمرین و آزمون", modifier = Modifier.fillMaxWidth(), onClick = onPractice)
    }
}

@Composable
private fun FoundationHintRow(lesson: com.example.data.curriculum.ZeroLesson, title: String, neededBy: Int, onOpen: () -> Unit) {
    val c = MaterialTheme.colorScheme
    SectionHeader("پایهٔ لازم")
    CalmCard(
        modifier = Modifier.padding(horizontal = Space.screen).testTag("today_foundation_card"),
        onClick = onOpen,
        contentPadding = PaddingValues(horizontal = Space.l, vertical = Space.m)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubjectSvgBadge(subjectId = lesson.normalizedSubjectId(), size = 44.dp, iconSize = 22.dp)
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 4, overflow = TextOverflow.Ellipsis)
                Text(
                    "${faDigits(neededBy)} درس یازدهم/دوازدهم به این درس دهم تکیه دارند",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = c.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
        }
    }
}

private val persianWeekInitials = listOf("ی", "د", "س", "چ", "پ", "ج", "ش")
private val persianWeekNames = listOf("یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه")

@Composable
private fun WeekCard(days: Set<Long>, streak: Int, minutes: Int, goal: Int, onOpenProgress: () -> Unit) {
    val today = remember { StreakCalculator.todayEpochDay() }
    val week = remember(today) { (6 downTo 0).map { today - it } }
    val goalFraction = if (goal <= 0) 0f else (minutes.toFloat() / goal).coerceIn(0f, 1f)
    val milestone = streak in streakMilestones
    SectionHeader("هفتهٔ من", action = "پیشرفت و نقاط ضعف", onAction = onOpenProgress)
    WeekCardBody(days, streak, minutes, goal, today, week, goalFraction, milestone, onOpenProgress)
}

private val streakMilestones = setOf(3, 7, 14, 21, 30, 50, 75, 100, 150, 200, 365)

@Composable
private fun WeekCardBody(
    days: Set<Long>, streak: Int, minutes: Int, goal: Int,
    today: Long, week: List<Long>, goalFraction: Float, milestone: Boolean,
    onOpenProgress: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    CalmCard(
        modifier = Modifier.padding(horizontal = Space.screen).testTag("today_week_card"),
        onClick = onOpenProgress
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(contentAlignment = Alignment.Center) {
                ProgressRing(fraction = goalFraction, size = 60.dp, stroke = 6.dp, label = null)
                StreakFlame(Modifier.size(26.dp), lit = streak > 0 || minutes > 0)
            }
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text(
                    "${faDigits(minutes)} از ${faDigits(goal)} دقیقهٔ امروز",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (streak > 0) "${faDigits(streak)} روز پیوسته" else "با کامل کردن یک درس، پیوستگی شروع می‌شود",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
                if (milestone) {
                    Text(
                        "نقطهٔ عطف: ${faDigits(streak)} روز پشت سر هم!",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = c.primary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(Space.l))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            week.forEach { d ->
                val studied = d in days
                val isToday = d == today
                val idx = (((d + 4) % 7 + 7) % 7).toInt()
                val pillBg = when {
                    studied -> c.primary
                    isToday -> c.primaryContainer.copy(alpha = 0.55f)
                    else -> Color.Transparent
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.semantics {
                        contentDescription = persianWeekNames[idx] + (if (studied) "، خوانده شد" else if (isToday) "، امروز" else "")
                    }
                ) {
                    Text(
                        persianWeekInitials[idx],
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isToday) c.primary else c.onSurfaceVariant,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(Space.xs))
                    Box(
                        modifier = Modifier
                            .size(if (studied || isToday) 30.dp else 28.dp)
                            .clip(CircleShape)
                            .background(pillBg)
                            .then(
                                when {
                                    studied -> Modifier
                                    isToday -> Modifier.border(2.dp, c.primary, CircleShape)
                                    else -> Modifier.border(1.dp, c.outlineVariant.copy(alpha = 0.7f), CircleShape)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (studied) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = c.onPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
