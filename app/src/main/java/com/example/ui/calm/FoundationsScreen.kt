package com.example.ui.calm

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Foundation
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.Grade
import com.example.data.curriculum.LessonPrerequisites
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.normalizedSubjectId
import com.example.data.firebase.CloudLessonProgress
import androidx.activity.compose.BackHandler
import com.example.data.ensaniprereq.PrereqPhase
import com.example.data.rootschool.RootSubject
import com.example.data.zeroacademy.ZeroAcademyCatalog
import com.example.ui.ensaniprereq.EnsaniPrereqGroupRow
import com.example.ui.ensaniprereq.EnsaniPrereqScreen
import com.example.ui.rootschool.RootSchoolGroupRow
import com.example.ui.rootschool.RootSchoolScreen
import com.example.ui.zeroacademy.ZeroAcademyGroupRow
import com.example.ui.zeroacademy.ZeroConceptBasicsGroupRow
import com.example.ui.zeroacademy.ZeroConceptBasicsScreen
import com.example.ui.zeroacademy.ZeroFivePillarPlanGroupRow
import com.example.ui.zeroacademy.ZeroFivePillarPlanScreen
import com.example.ui.zeroacademy.labs.MasteryLabGroupRow
import com.example.ui.zeroacademy.labs.MasteryLabScreen
import com.example.ui.zeroacademy.labs.MasteryLabTab
import com.example.ui.KonkoorUiState
import com.example.ui.calm.art.HeroBar
import com.example.ui.calm.art.HeroStats
import com.example.ui.calm.art.IllustratedHero
import com.example.ui.calm.ds.Minimal
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.reading.ArabicAwareText as Text

private enum class FoundationTab(val label: String) {
    ALL("همه"),
    FROM_ZERO("۱. از صفر تا دهم"),
    GRADES_1_TO_9("۲. پایهٔ مدرسه (۱ تا ۹)"),
    TENTH_PREREQ("۳. پیش‌نیاز و تمرین")
}

private data class ZeroTrackGroup(
    val subjectId: String,
    val lessons: List<ZeroLesson>
)

private data class BaseGradeTrackGroup(
    val subjectId: String,
    val gradeGroups: List<Pair<Grade, List<ZeroLesson>>>,
    val allLessons: List<ZeroLesson>
)

private fun buildZeroTracks(allLessons: List<ZeroLesson>): List<ZeroTrackGroup> {
    if (allLessons.isEmpty()) return emptyList()
    val grouped = allLessons.asSequence()
        .filter { it.isFromZeroFoundation() }
        .groupBy { it.normalizedSubjectId() }
    val orderedIds = (LessonPrerequisites.SUBJECT_ORDER + SubjectCatalog.subjects.map { it.id }).distinct()
    return orderedIds.mapNotNull { sid ->
        val raw = grouped[sid].orEmpty()
        if (raw.isEmpty()) null
        else ZeroTrackGroup(sid, raw.sortedWith(lessonTeachingOrder))
    }
}

private fun buildBaseGradeTracks(allLessons: List<ZeroLesson>): List<BaseGradeTrackGroup> {
    if (allLessons.isEmpty()) return emptyList()
    val grouped = allLessons.asSequence()
        .filter { it.grade.number in 1..9 && !it.isFromZeroFoundation() }
        .groupBy { it.normalizedSubjectId() }
    val orderedIds = (SubjectCatalog.subjects.map { it.id } + grouped.keys).distinct()
    return orderedIds.mapNotNull { sid ->
        val raw = grouped[sid].orEmpty()
        if (raw.isEmpty()) null
        else {
            val sorted = raw.sortedWith(lessonTeachingOrder)
            val byGrade = sorted.groupBy { it.grade }
                .entries
                .sortedBy { it.key.number }
                .map { it.key to it.value }
            BaseGradeTrackGroup(sid, byGrade, sorted)
        }
    }
}

/** همهٔ اندازه‌های متن این صفحه دست‌کم ۱۴sp (کف خوانایی برنامه). */
private fun Typography.atLeast14(): Typography = copy(
    displayLarge = displayLarge.atLeast14(), displayMedium = displayMedium.atLeast14(), displaySmall = displaySmall.atLeast14(),
    headlineLarge = headlineLarge.atLeast14(), headlineMedium = headlineMedium.atLeast14(), headlineSmall = headlineSmall.atLeast14(),
    titleLarge = titleLarge.atLeast14(), titleMedium = titleMedium.atLeast14(), titleSmall = titleSmall.atLeast14(),
    bodyLarge = bodyLarge.atLeast14(), bodyMedium = bodyMedium.atLeast14(), bodySmall = bodySmall.atLeast14(),
    labelLarge = labelLarge.atLeast14(), labelMedium = labelMedium.atLeast14(), labelSmall = labelSmall.atLeast14()
)

/** داده‌های این صفحه فقط به فهرست درس‌ها (کاتالوگ) بسته‌اند، نه به پیشرفت؛ یک بار بیرون از ترد UI ساخته و برای همان فهرست نگه داشته می‌شوند. */
private class FoundationsData(
    val zeroTracks: List<ZeroTrackGroup>,
    val baseTracks: List<BaseGradeTrackGroup>,
    val tenthSubjects: List<com.example.data.curriculum.FoundationSubject>,
    /** شناسهٔ همهٔ درس‌های این صفحه (برای شمارندهٔ کارت ورود). */
    val allIds: Set<String>
)

private object FoundationsCache {
    @Volatile private var key: List<ZeroLesson>? = null
    @Volatile private var value: FoundationsData? = null

    fun peek(all: List<ZeroLesson>): FoundationsData? = if (key === all) value else null

    fun build(all: List<ZeroLesson>): FoundationsData {
        peek(all)?.let { return it }
        val zero = buildZeroTracks(all)
        val base = buildBaseGradeTracks(all)
        val tenth = LessonPrerequisites.build(all)
        val ids = HashSet<String>(512)
        for (l in all) if (l.isFromZeroFoundation() || l.grade.number in 1..9) ids += l.id
        for (sub in tenth) for (item in sub.items) ids += item.lesson.id
        val d = FoundationsData(zero, base, tenth, ids)
        synchronized(this) { key = all; value = d }
        return d
    }
}

@Composable
private fun rememberFoundationsData(all: List<ZeroLesson>): FoundationsData? {
    val data by produceState(FoundationsCache.peek(all), all) {
        if (value == null || FoundationsCache.peek(all) == null) {
            value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { FoundationsCache.build(all) }
        }
    }
    return data
}

@Composable
fun FoundationsScreen(uiState: KonkoorUiState, nav: CalmNavigator) {
    MaterialTheme(colorScheme = MaterialTheme.colorScheme, shapes = MaterialTheme.shapes, typography = MaterialTheme.typography.atLeast14()) {
        FoundationsScreenContent(uiState, nav)
    }
}

@Composable
private fun FoundationsScreenContent(uiState: KonkoorUiState, nav: CalmNavigator) {
    val all = uiState.allLessons
    val progressMap = uiState.lessonProgressMap

    // perf: ساخت مسیرها و گراف پیش‌نیاز روی ترد پس‌زمینه و فقط با تغییر فهرست درس‌ها (نه با هر تغییر پیشرفت)
    val data = rememberFoundationsData(all)
    val zeroTracks = data?.zeroTracks.orEmpty()
    val baseTracks = data?.baseTracks.orEmpty()
    val tenthSubjects = data?.tenthSubjects.orEmpty()

    val zeroTotal = remember(zeroTracks) { zeroTracks.sumOf { it.lessons.size } }
    val zeroDone = remember(zeroTracks, progressMap) {
        zeroTracks.sumOf { t -> t.lessons.count { progressMap[it.id]?.isCompleted == true } }
    }
    val baseTotal = remember(baseTracks) { baseTracks.sumOf { it.allLessons.size } }
    val baseDone = remember(baseTracks, progressMap) {
        baseTracks.sumOf { t -> t.allLessons.count { progressMap[it.id]?.isCompleted == true } }
    }
    val tenthProgress = remember(tenthSubjects, progressMap) {
        LessonPrerequisites.progress(tenthSubjects, progressMap)
    }

    var selectedTab by rememberSaveable { mutableStateOf(FoundationTab.FROM_ZERO) }
    var showFivePillarPlan by remember { mutableStateOf(false) }
    var showConceptBasics by remember { mutableStateOf(false) }
    var showEnsaniPrereq by remember { mutableStateOf(false) }
    var ensaniPrereqPhase by remember { mutableStateOf<PrereqPhase?>(null) }
    var activeRootSubject by remember { mutableStateOf<RootSubject?>(null) }
    var activeLabTab by remember { mutableStateOf<MasteryLabTab?>(null) }
    val colors = MaterialTheme.colorScheme

    if (showFivePillarPlan) {
        BackHandler { showFivePillarPlan = false }
        ZeroFivePillarPlanScreen(
            onBack = { showFivePillarPlan = false },
            onOpenModule = { moduleId ->
                val trackId = ZeroAcademyCatalog.moduleById(moduleId)?.track?.id
                showFivePillarPlan = false
                nav.push(Route.ZeroAcademy(trackId))
            }
        )
        return
    }
    if (showConceptBasics) {
        BackHandler { showConceptBasics = false }
        ZeroConceptBasicsScreen(
            onBack = { showConceptBasics = false },
            onOpenModule = { moduleId ->
                val trackId = ZeroAcademyCatalog.moduleById(moduleId)?.track?.id
                showConceptBasics = false
                nav.push(Route.ZeroAcademy(trackId))
            }
        )
        return
    }
    if (activeRootSubject != null) {
        BackHandler { activeRootSubject = null }
        RootSchoolScreen(
            initialSubject = activeRootSubject ?: RootSubject.MATH,
            onBack = { activeRootSubject = null }
        )
        return
    }
    if (activeLabTab != null) {
        BackHandler { activeLabTab = null }
        MasteryLabScreen(
            initialTab = activeLabTab ?: MasteryLabTab.ARABIC_SIGHA,
            onBack = { activeLabTab = null }
        )
        return
    }
    if (showEnsaniPrereq) {
        BackHandler { showEnsaniPrereq = false }
        EnsaniPrereqScreen(
            initialPhase = ensaniPrereqPhase,
            onOpenZeroTrack = { trackId ->
                showEnsaniPrereq = false
                nav.push(Route.ZeroAcademy(trackId))
            },
            onBack = { showEnsaniPrereq = false }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("foundations_screen"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item(key = "hdr") {
            IllustratedHero(
                title = "شروع از صفر",
                subtitle = "هر درس سر جای خودش: اول از صفر، بعد پایه ۱ تا ۹، بعد پیش‌نیاز دهم",
                accent = colors.tertiary,
                onBack = { nav.pop() },
                tag = "foundations_hero",
                modifier = Modifier.padding(start = ScreenPadding, end = ScreenPadding, top = 12.dp, bottom = 4.dp),
                footer = {
                    HeroStats(
                        listOf(
                            "${faDigits(zeroDone)}/${faDigits(zeroTotal)}" to "درس از صفر",
                            "${faDigits(baseDone)}/${faDigits(baseTotal)}" to "درس پایه ۱ تا ۹",
                            "${faDigits(tenthProgress.keyDone)}/${faDigits(tenthProgress.keyTotal)}" to "پیش‌نیاز کلیدی دهم"
                        )
                    )
                }
            )
            Breadcrumbs(listOf(Crumb("درس‌ها") { nav.goToSubjectsRoot() }, Crumb("شروع از صفر", null)))
        }

        item(key = "filter_tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FoundationTab.entries.forEach { tab ->
                    val selected = selectedTab == tab
                    FilterChip(
                        selected = selected,
                        onClick = { selectedTab = tab },
                        shape = RoundedCornerShape(14.dp),
                        label = { Text(tab.label, maxLines = 1, softWrap = false) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.tertiary,
                            selectedLabelColor = contrastOn(colors.tertiary)
                        )
                    )
                }
            }
        }

        // ── مرحله ۱: از صفر تا دهم (آکادمی منفی صفر + درسنامه‌های مفهومی + درس‌های از صفر) ──
        if (selectedTab == FoundationTab.ALL || selectedTab == FoundationTab.FROM_ZERO) {
            item(key = "sec_zero_hdr") {
                SectionHeader("۱) از صفر تا دهم (${faDigits(zeroTotal)} گام)")
                QuietNote("برای شروع بدون هیچ پیش‌زمینه‌ای: آکادمی منفی صفر، درسنامه‌های مفهومی و درس‌های از صفرِ هر کتاب.")
            }
            item(key = "stage1_modules") {
                GroupCard {
                    ZeroAcademyGroupRow(
                        onOpenAcademy = { trackId -> nav.push(Route.ZeroAcademy(trackId)) }
                    )
                    GroupDivider()
                    ZeroConceptBasicsGroupRow(onOpen = { showConceptBasics = true })
                }
            }
            if (zeroTracks.isEmpty()) {
                item(key = "sec_zero_empty") { QuietNote(if (data == null) "در حال آماده کردن فهرست…" else "درس «پایه از صفر» در حال آماده شدن است.") }
            } else {
                zeroTracks.forEach { track ->
                    item(key = "zero_track_${track.subjectId}") {
                        ZeroTrackCard(track = track, progressMap = progressMap, nav = nav)
                    }
                }
            }
        }

        // ── مرحله ۲: پایهٔ مدرسه (مدرسهٔ ریشه‌ای + دروس پایهٔ دبستان تا نهم) ──
        if (selectedTab == FoundationTab.ALL || selectedTab == FoundationTab.GRADES_1_TO_9) {
            item(key = "sec_base_hdr") {
                SectionHeader("۲) پایهٔ مدرسه — دبستان تا نهم (${faDigits(baseTotal)} درس)")
                QuietNote("مفاهیم ریشه‌ای دبستان و راهنمایی همراه با فهرست کامل درس‌های پایهٔ ۱ تا ۹.")
            }
            item(key = "stage2_modules") {
                GroupCard {
                    RootSchoolGroupRow(onOpen = { subj -> activeRootSubject = subj })
                }
            }
            if (baseTracks.isEmpty()) {
                item(key = "sec_base_empty") { QuietNote(if (data == null) "در حال آماده کردن فهرست…" else "هنوز درس دبستان تا نهم بارگذاری نشده است.") }
            } else {
                baseTracks.forEach { track ->
                    item(key = "base_track_${track.subjectId}") {
                        BaseGradeTrackCard(track = track, progressMap = progressMap, nav = nav)
                    }
                }
            }
        }

        // ── مرحله ۳: پیش‌نیاز دهم و ابزار تمرین (برنامه‌های استارت + آزمایشگاه شگردها + پیش‌نیازهای دهم) ──
        if (selectedTab == FoundationTab.ALL || selectedTab == FoundationTab.TENTH_PREREQ) {
            item(key = "sec_tenth_hdr") {
                SectionHeader("۳) پیش‌نیاز و ابزار تمرین (${faDigits(tenthProgress.total)} درس)")
                QuietNote("برنامه‌های شروع، آزمایشگاه تعاملی شگردها و درس‌های دهمِ پیش‌نیاز یازدهم و دوازدهم.")
            }
            item(key = "stage3_modules") {
                GroupCard {
                    EnsaniPrereqGroupRow(
                        onOpen = { phase ->
                            ensaniPrereqPhase = phase
                            showEnsaniPrereq = true
                        }
                    )
                    GroupDivider()
                    ZeroFivePillarPlanGroupRow(onOpen = { showFivePillarPlan = true })
                    GroupDivider()
                    MasteryLabGroupRow(onOpenTab = { tab -> activeLabTab = tab })
                }
            }
            if (tenthSubjects.isEmpty()) {
                item(key = "sec_tenth_empty") { QuietNote(if (data == null) "در حال آماده کردن فهرست…" else "هنوز درس پایهٔ دهمی در برنامه نیست.") }
            }
            tenthSubjects.forEach { s ->
                val meta = SubjectCatalog.getSubjectById(s.subjectId)
                val done = s.doneCount(progressMap)
                item(key = "h_${s.subjectId}") {
                    Row(
                        Modifier.fillMaxWidth().padding(start = ScreenPadding, end = ScreenPadding, top = 16.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SubjectSvgBadge(subjectId = s.subjectId, size = 36.dp, iconSize = 18.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("${meta.shortTitle} دهم", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        ProgressRing(
                            fraction = if (s.items.isEmpty()) 0f else done.toFloat() / s.items.size,
                            size = 34.dp, stroke = 3.5.dp,
                            label = null,
                            barColor = readableAccent(meta.color)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("${faDigits(done)}/${faDigits(s.items.size)}", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                    }
                }
                item(key = "g_${s.subjectId}") {
                    GroupCard {
                        s.items.forEachIndexed { i, item ->
                            val read = progressMap[item.lesson.id]?.isCompleted == true
                            FoundationRow(
                                title = cleanLessonTitle(item.lesson.title),
                                subtitle = if (item.isKey) "کلیدی · لازم برای ${faDigits(item.neededBy.size)} درس یازدهم/دوازدهم" else null,
                                read = read,
                                accent = readableAccent(meta.color),
                                onClick = { nav.openLesson(item.lesson.id) }
                            )
                            if (i < s.items.lastIndex) GroupDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZeroTrackCard(
    track: ZeroTrackGroup,
    progressMap: Map<String, CloudLessonProgress>,
    nav: CalmNavigator
) {
    val c = MaterialTheme.colorScheme
    val meta = remember(track.subjectId) { SubjectCatalog.getSubjectById(track.subjectId) }
    val accent = readableAccent(meta.color)
    val done = remember(track.lessons, progressMap) {
        track.lessons.count { progressMap[it.id]?.isCompleted == true }
    }
    val nextLesson = remember(track.lessons, progressMap) {
        track.lessons.firstOrNull { progressMap[it.id]?.isCompleted != true } ?: track.lessons.first()
    }
    var expanded by rememberSaveable(track.subjectId) { mutableStateOf(false) }

    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding, vertical = 5.dp)
            .testTag("zero_track_${track.subjectId}"),
        onClick = { nav.openLesson(nextLesson.id) },
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubjectSvgBadge(subjectId = track.subjectId, size = 40.dp, iconSize = 20.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${meta.shortTitle} · از صفر مطلق",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "گام بعدی: ${cleanLessonTitle(nextLesson.title)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            StatusPill("${faDigits(done)}/${faDigits(track.lessons.size)}", color = accent)
            IconButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "بستن فهرست درس‌ها" else "نمایش همهٔ درس‌های از صفر",
                    tint = c.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        ThinProgress(
            fraction = if (track.lessons.isEmpty()) 0f else done.toFloat() / track.lessons.size,
            height = 4.dp,
            barColor = accent
        )
        AnimatedVisibility(visible = expanded) {
            Column(Modifier.padding(top = 10.dp)) {
                track.lessons.forEachIndexed { idx, lesson ->
                    val read = progressMap[lesson.id]?.isCompleted == true
                    FoundationRow(
                        title = "${faDigits(idx + 1)}. ${cleanLessonTitle(lesson.title)}",
                        subtitle = "${faDigits(lesson.estimatedMinutes.coerceAtLeast(5))} دقیقه" +
                            if (com.example.data.curriculum.NotInBook1406.isLesson(lesson.id)) " · ${com.example.data.curriculum.NotInBook1406.LABEL}" else "",
                        read = read,
                        accent = accent,
                        onClick = { nav.openLesson(lesson.id) }
                    )
                    if (idx < track.lessons.lastIndex) GroupDivider()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BaseGradeTrackCard(
    track: BaseGradeTrackGroup,
    progressMap: Map<String, CloudLessonProgress>,
    nav: CalmNavigator
) {
    val c = MaterialTheme.colorScheme
    val meta = remember(track.subjectId) { SubjectCatalog.getSubjectById(track.subjectId) }
    val accent = readableAccent(meta.color)
    val done = remember(track.allLessons, progressMap) {
        track.allLessons.count { progressMap[it.id]?.isCompleted == true }
    }
    val gradeRangeLabel = remember(track.gradeGroups) {
        val first = track.gradeGroups.first().first.label
        val last = track.gradeGroups.last().first.label
        if (first == last) "پایهٔ $first" else "پایهٔ $first تا $last"
    }

    CalmCard(
        modifier = Modifier
            .padding(horizontal = ScreenPadding, vertical = 5.dp)
            .testTag("base_track_${track.subjectId}"),
        onClick = { nav.push(Route.Subject(track.subjectId)) },
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SubjectSvgBadge(subjectId = track.subjectId, size = 40.dp, iconSize = 20.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = meta.shortTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = c.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$gradeRangeLabel · ${faDigits(track.allLessons.size)} درس پایه",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            StatusPill("${faDigits(done)}/${faDigits(track.allLessons.size)}", color = accent)
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            track.gradeGroups.forEach { (grade, gradeLessons) ->
                val gDone = gradeLessons.count { progressMap[it.id]?.isCompleted == true }
                val finished = gDone == gradeLessons.size && gradeLessons.isNotEmpty()
                Surface(
                    onClick = { nav.push(Route.Book(track.subjectId, grade.name)) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (finished) CalmSuccess.copy(alpha = 0.14f) else c.surfaceContainerHigh,
                    border = BorderStroke(hairline(), c.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = grade.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (finished) CalmSuccess else c.onSurface
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${faDigits(gDone)}/${faDigits(gradeLessons.size)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FoundationRow(title: String, subtitle: String?, read: Boolean, accent: Color, onClick: () -> Unit) {
    GroupRow(
        title = title,
        subtitle = subtitle,
        leading = {
            Icon(
                if (read) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                contentDescription = if (read) "خوانده شد" else "نخوانده",
                tint = if (read) CalmSuccess else accent.copy(alpha = 0.55f)
            )
        },
        onClick = onClick
    )
}

@Composable
fun FoundationsGroupRow(uiState: KonkoorUiState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val all = uiState.allLessons
    val progressMap = uiState.lessonProgressMap
    val data = rememberFoundationsData(all)
    val counts = remember(data, progressMap) {
        val ids = data?.allIds.orEmpty()
        ids.count { progressMap[it]?.isCompleted == true } to ids.size
    }
    GroupRow(
        title = "شروع از صفر",
        subtitle = "۳ مرحله منظم: از صفر تا دهم، پایهٔ مدرسه (۱ تا ۹)، پیش‌نیاز و ابزار تمرین",
        icon = Icons.Outlined.Foundation,
        tint = MaterialTheme.colorScheme.tertiary,
        trailingText = "${faDigits(counts.first)}/${faDigits(counts.second)}",
        onClick = onClick,
        modifier = modifier.testTag("foundations_entry")
    )
}

@Composable
fun FoundationsEntryCard(uiState: KonkoorUiState, onClick: () -> Unit) {
    GroupCard(modifier = Modifier.padding(vertical = 4.dp)) {
        FoundationsGroupRow(uiState = uiState, onClick = onClick)
    }
}

@Composable
fun FarhangianGroupRow(summary: SubjectSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    GroupRow(
        title = "دروس دانشگاه فرهنگیان ۱۴۰۶",
        subtitle = "قرائتی، هوش و استعداد معلمی، مصاحبه و دینی فرهنگیان",
        icon = CalmSvgIcons.forSubject("farhangian"),
        tint = readableAccent(summary.meta.color),
        trailingText = "${faDigits(summary.done)}/${faDigits(summary.total)} درس",
        onClick = onClick,
        modifier = modifier.testTag("farhangian_hero")
    )
}

@Composable
fun FarhangianHeroCard(summary: SubjectSummary, onClick: () -> Unit) {
    GroupCard(modifier = Modifier.padding(vertical = 4.dp)) {
        FarhangianGroupRow(summary = summary, onClick = onClick)
    }
}
