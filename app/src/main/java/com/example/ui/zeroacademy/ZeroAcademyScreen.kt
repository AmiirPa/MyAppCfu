package com.example.ui.zeroacademy

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.zeroacademy.ZeroAcademyCatalog
import com.example.data.zeroacademy.ZeroAcademyModule
import com.example.data.zeroacademy.ZeroAcademyProgressSnapshot
import com.example.data.zeroacademy.ZeroTrack
import com.example.data.zeroacademy.ZeroTrackGroup
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmNavigator
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.EmptyStateView
import com.example.ui.calm.ModernSearchField
import com.example.ui.calm.PrimaryAction
import com.example.ui.calm.ProgressRing
import com.example.ui.calm.Route
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ThinProgress
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text
import com.example.ui.zeroacademy.labs.MasteryLabPromoCard
import com.example.ui.zeroacademy.labs.MasteryLabScreen
import com.example.ui.zeroacademy.labs.MasteryLabTab
import com.example.data.farhangian.FarhangianPowerTab
import com.example.ui.farhangian.FarhangianPowerBanner
import com.example.ui.farhangian.FarhangianPowerScreen
import com.example.data.rootschool.RootSubject
import com.example.ui.rootschool.RootSchoolHeroBanner
import com.example.ui.rootschool.RootSchoolScreen

@Composable
fun ZeroAcademyScreen(
    initialTrackId: String? = null,
    nav: CalmNavigator,
    vm: ZeroAcademyViewModel = viewModel()
) {
    LaunchedEffect(initialTrackId) {
        vm.applyInitialTrack(initialTrackId)
    }
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val activeModule = uiState.activeModule
    var activeLabTab by remember { mutableStateOf<MasteryLabTab?>(null) }
    var activeFarhangianTab by remember { mutableStateOf<FarhangianPowerTab?>(null) }
    var activeRootSubject by remember { mutableStateOf<RootSubject?>(null) }

    when {
        activeRootSubject != null -> {
            BackHandler { activeRootSubject = null }
            RootSchoolScreen(
                initialSubject = activeRootSubject ?: RootSubject.MATH,
                onBack = { activeRootSubject = null }
            )
        }
        activeFarhangianTab != null -> {
            BackHandler { activeFarhangianTab = null }
            FarhangianPowerScreen(
                initialTab = activeFarhangianTab ?: FarhangianPowerTab.COMMAND,
                onBack = { activeFarhangianTab = null }
            )
        }
        activeLabTab != null -> {
            BackHandler { activeLabTab = null }
            MasteryLabScreen(
                initialTab = activeLabTab ?: MasteryLabTab.ARABIC_SIGHA,
                onBack = { activeLabTab = null }
            )
        }
        activeModule != null -> {
            BackHandler { vm.closeModule() }
            ZeroAcademyModuleStudio(
                mod = activeModule,
                uiState = uiState,
                onBackToTrack = { vm.closeModule() },
                onOpenSubjectCurriculum = { subjectId -> nav.push(Route.Subject(subjectId)) },
                vm = vm
            )
        }
        else -> {
            ZeroAcademyOverview(
                uiState = uiState,
                onBack = { nav.pop() },
                onOpenLab = { tab -> activeLabTab = tab },
                onOpenFarhangian = { tab -> activeFarhangianTab = tab },
                onOpenRootSchool = { subj -> activeRootSubject = subj },
                vm = vm
            )
        }
    }
}

@Composable
private fun ZeroAcademyOverview(
    uiState: ZeroAcademyUiState,
    onBack: () -> Unit,
    onOpenLab: (MasteryLabTab) -> Unit,
    onOpenFarhangian: (FarhangianPowerTab) -> Unit,
    onOpenRootSchool: (RootSubject) -> Unit,
    vm: ZeroAcademyViewModel
) {
    val colors = MaterialTheme.colorScheme
    val track = uiState.selectedTrack
    val trackAccent = readableAccent(track.accentColor)
    val progress = uiState.progress
    val visibleModules = uiState.visibleModules
    val nextSuggested = uiState.trackModules.firstOrNull { !progress.isModuleCompleted(it.id) }
        ?: uiState.trackModules.firstOrNull()
    val lastVisited = progress.lastModuleId?.let { ZeroAcademyCatalog.moduleById(it) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("zero_academy_screen"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item(key = "back_hdr") {
            BackHeader(
                title = "آموزش از صفرِ منفی صفر",
                subtitle = "${faDigits(ZeroAcademyCatalog.tracks.size)} درس · ${faDigits(ZeroAcademyCatalog.modules.size)} مبحث و ${faDigits(ZeroAcademyCatalog.totalExamplesCount)} مثال گام‌به‌گام",
                onBack = onBack
            )
        }

        item(key = "hero") {
            ZeroAcademyHeroCard(
                progress = progress,
                activeTrack = track,
                continueModule = lastVisited ?: nextSuggested,
                onContinue = { mod -> vm.openModule(mod.id) },
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            )
        }

        item(key = "academy_complements") {
            com.example.ui.calm.SectionHeader("ابزارهای تکمیلی پایه")
            com.example.ui.calm.GroupCard {
                com.example.ui.rootschool.RootSchoolGroupRow(onOpen = onOpenRootSchool)
                com.example.ui.calm.GroupDivider()
                com.example.ui.zeroacademy.labs.MasteryLabGroupRow(onOpenTab = onOpenLab)
                com.example.ui.calm.GroupDivider()
                com.example.ui.farhangian.FarhangianPowerGroupRow(onOpenTab = onOpenFarhangian)
            }
        }

        item(key = "search") {
            ModernSearchField(
                value = uiState.searchQuery,
                onValueChange = { vm.updateSearchQuery(it) },
                placeholder = "جستجو در مباحث، قانون طلایی و مثال‌ها…",
                modifier = Modifier
                    .padding(horizontal = ScreenPadding, vertical = 6.dp)
                    .testTag("zero_academy_search_input")
            )
        }

        if (uiState.searchQuery.isBlank()) {
            item(key = "group_switcher") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = ScreenPadding, vertical = 4.dp)
                        .testTag("zero_academy_group_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedGroup == null,
                        onClick = { vm.selectGroup(null) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("zero_group_chip_all"),
                        label = {
                            Text(
                                text = "همهٔ ${faDigits(ZeroAcademyCatalog.tracks.size)} درس",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.primary,
                            selectedLabelColor = colors.onPrimary
                        )
                    )
                    ZeroTrackGroup.entries.forEach { group ->
                        val selected = uiState.selectedGroup == group
                        FilterChip(
                            selected = selected,
                            onClick = { vm.selectGroup(group) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("zero_group_chip_${group.name.lowercase()}"),
                            label = {
                                Text(
                                    text = "${group.shortLabel} (${faDigits(ZeroAcademyCatalog.tracksIn(group).size)})",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                    }
                }
            }

            item(key = "track_switcher") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = ScreenPadding, vertical = 6.dp)
                        .testTag("zero_academy_track_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.visibleTracks.forEach { t ->
                        val selected = t == track
                        val tAccent = readableAccent(t.accentColor)
                        val doneCount = progress.trackCompletedCount(t)
                        val totalCount = progress.trackTotalCount(t)
                        Surface(
                            onClick = { vm.selectTrack(t) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) tAccent else colors.surfaceContainerLow,
                            border = BorderStroke(
                                if (selected) 0.dp else hairline(),
                                if (selected) Color.Transparent else colors.outlineVariant.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("zero_track_chip_${t.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = iconForTrack(t),
                                    contentDescription = null,
                                    tint = if (selected) contrastOn(tAccent) else tAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${t.shortTitle} (${faDigits(doneCount)}/${faDigits(totalCount)})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) contrastOn(tAccent) else colors.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            item(key = "track_promise") {
                TrackPromiseCard(
                    track = track,
                    accent = trackAccent,
                    progress = progress,
                    nextModule = nextSuggested,
                    onStartNext = { mod -> vm.openModule(mod.id) },
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                )
            }
        }

        item(key = "module_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ZeroModuleFilter.entries.forEach { filter ->
                    val selected = uiState.moduleFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { vm.selectModuleFilter(filter) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("zero_filter_${filter.name.lowercase()}"),
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = trackAccent,
                            selectedLabelColor = contrastOn(trackAccent)
                        )
                    )
                }
            }
        }

        if (visibleModules.isEmpty()) {
            item(key = "empty") {
                EmptyStateView(
                    message = if (uiState.moduleFilter == ZeroModuleFilter.SAVED_EXAMPLES) {
                        "هنوز مثالی را نشان نکرده‌اید؛ داخل هر مبحث می‌توانید مثال‌های مهم را نشان کنید."
                    } else {
                        "مبحثی با این عبارت یا فیلتر پیدا نشد."
                    }
                )
            }
        } else {
            items(visibleModules, key = { it.id }) { mod ->
                val completed = progress.isModuleCompleted(mod.id)
                val passedChecks = mod.checks.indices.count { idx -> progress.isCheckPassed(mod.id, idx) }
                val savedExamples = mod.examples.count { ex -> progress.isExampleSaved(ex.id) }
                ZeroModuleStepCard(
                    mod = mod,
                    completed = completed,
                    isNext = nextSuggested?.id == mod.id && !completed,
                    passedChecks = passedChecks,
                    savedExamples = savedExamples,
                    onClick = { vm.openModule(mod.id) },
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun ZeroAcademyHeroCard(
    progress: ZeroAcademyProgressSnapshot,
    activeTrack: ZeroTrack,
    continueModule: ZeroAcademyModule?,
    onContinue: (ZeroAcademyModule) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = readableAccent(activeTrack.accentColor)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(hairline(), accent.copy(alpha = 0.28f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                val path = Path().apply {
                    moveTo(0f, size.height * 0.72f)
                    lineTo(size.width * 0.22f, size.height * 0.72f)
                    lineTo(size.width * 0.22f, size.height * 0.52f)
                    lineTo(size.width * 0.45f, size.height * 0.52f)
                    lineTo(size.width * 0.45f, size.height * 0.34f)
                    lineTo(size.width * 0.70f, size.height * 0.34f)
                    lineTo(size.width * 0.70f, size.height * 0.16f)
                    lineTo(size.width, size.height * 0.16f)
                }
                drawPath(
                    path = path,
                    color = accent.copy(alpha = 0.10f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(
                    color = accent.copy(alpha = 0.08f),
                    radius = size.minDimension * 0.28f,
                    center = Offset(size.width * 0.88f, size.height * 0.22f)
                )
            }
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            text = "شروع بدون پیش‌نیاز · از صفرِ صفر",
                            color = accent
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "پله‌به‌پله از نخستین مفهوم تا حل مثال",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${faDigits(progress.totalCompletedCount)} از ${faDigits(progress.totalModulesCount)} مبحث پایه‌ای کامل شده (${faDigits(progress.passedCheckKeys.size)} تمرین درست)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    ProgressRing(
                        fraction = progress.overallFraction,
                        size = 58.dp,
                        stroke = 5.dp,
                        label = "${faDigits((progress.overallFraction * 100).toInt())}٪",
                        barColor = accent
                    )
                }
                if (continueModule != null) {
                    Spacer(Modifier.height(12.dp))
                    PrimaryAction(
                        text = if (progress.lastModuleId != null) {
                            "ادامه: ${continueModule.title}"
                        } else {
                            "شروع: ${continueModule.title}"
                        },
                        icon = Icons.Filled.PlayArrow,
                        onClick = { onContinue(continueModule) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zero_academy_continue_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackPromiseCard(
    track: ZeroTrack,
    accent: Color,
    progress: ZeroAcademyProgressSnapshot,
    nextModule: ZeroAcademyModule?,
    onStartNext: (ZeroAcademyModule) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val done = progress.trackCompletedCount(track)
    val total = progress.trackTotalCount(track)
    val fraction = progress.trackFraction(track)

    CalmCard(
        modifier = modifier,
        tonal = true,
        accentBorder = accent.copy(alpha = 0.35f),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconForTrack(track),
                    contentDescription = track.title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Text(
                    text = track.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            StatusPill(
                text = "${faDigits(done)}/${faDigits(total)}",
                color = accent
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = track.zeroPromise,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface
        )
        Spacer(Modifier.height(10.dp))
        ThinProgress(fraction = fraction, height = 5.dp, barColor = accent)
        if (nextModule != null && done < total) {
            Spacer(Modifier.height(10.dp))
            Surface(
                onClick = { onStartNext(nextModule) },
                shape = RoundedCornerShape(12.dp),
                color = colors.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("zero_track_next_step_${track.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "گام پیشنهادی بعدی: ${nextModule.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ZeroModuleStepCard(
    mod: ZeroAcademyModule,
    completed: Boolean,
    isNext: Boolean,
    passedChecks: Int,
    savedExamples: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = readableAccent(mod.track.accentColor)
    val success = CalmSuccess

    CalmCard(
        modifier = modifier.testTag("zero_module_${mod.id}"),
        onClick = onClick,
        accentBorder = when {
            completed -> success.copy(alpha = 0.45f)
            isNext -> accent.copy(alpha = 0.5f)
            else -> null
        },
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Surface(
                shape = CircleShape,
                color = when {
                    completed -> success
                    isNext -> accent
                    else -> colors.surfaceContainerHigh
                },
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (completed) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "تکمیل شده",
                            tint = contrastOn(success),
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = faDigits(mod.order),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isNext) contrastOn(accent) else colors.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = mod.badge,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (completed) success else accent,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isNext) {
                        StatusPill(text = "شروع کن", color = accent)
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = mod.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = mod.oneLinePromise,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusPill(
                        text = "${faDigits(mod.examples.size)} مثال",
                        color = accent
                    )
                    StatusPill(
                        text = "${faDigits(passedChecks)}/${faDigits(mod.checks.size)} سنجش",
                        color = if (passedChecks == mod.checks.size) success else colors.onSurfaceVariant
                    )
                    StatusPill(
                        text = "${faDigits(mod.estimatedMinutes)} دقیقه",
                        color = colors.onSurfaceVariant
                    )
                    if (savedExamples > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = "مثال‌های نشان‌شده",
                                tint = accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                text = faDigits(savedExamples),
                                style = MaterialTheme.typography.labelMedium,
                                color = accent
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .size(20.dp)
            )
        }
    }
}

internal fun iconForTrack(track: ZeroTrack): ImageVector = when (track) {
    ZeroTrack.MATH -> Icons.Outlined.Calculate
    ZeroTrack.FONOON -> Icons.AutoMirrored.Outlined.MenuBook
    ZeroTrack.AROOZ -> Icons.Outlined.GraphicEq
    ZeroTrack.ARABIC -> Icons.Outlined.Translate
    ZeroTrack.ENGLISH -> Icons.Outlined.Language
    ZeroTrack.PHILOSOPHY -> Icons.Outlined.Lightbulb
    ZeroTrack.SOCIOLOGY -> Icons.Outlined.Groups
    ZeroTrack.HISTORY -> Icons.Outlined.HistoryEdu
    ZeroTrack.GEOGRAPHY -> Icons.Outlined.Public
    ZeroTrack.PSYCHOLOGY -> Icons.Outlined.Psychology
    ZeroTrack.ECONOMICS -> Icons.Outlined.TrendingUp
    ZeroTrack.FARSI -> Icons.Outlined.AutoStories
    ZeroTrack.DINI -> Icons.Outlined.VolunteerActivism
    ZeroTrack.FARHANGIAN -> Icons.Outlined.School
    ZeroTrack.SOCIAL_IDENTITY -> Icons.Outlined.Badge
    ZeroTrack.HEALTH -> Icons.Outlined.HealthAndSafety
}
