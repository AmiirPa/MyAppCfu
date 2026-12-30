package com.example.ui.ensaniprereq

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ensaniprereq.EnsaniPrereqCatalog
import com.example.data.ensaniprereq.EnsaniPrereqStage
import com.example.data.ensaniprereq.PrereqPhase
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ThinProgress
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

private enum class PrereqFilterTab(val label: String) {
    ALL("همه (۱ تا ۱۱)"),
    ELEMENTARY("دبستان"),
    MIDDLE("هفتم تا نهم"),
    BRIDGE("پل دهم"),
    PLAN_14("برنامه ۱۴روزه"),
    REMAINING("تکمیل‌نشده")
}

/**
 * صفحهٔ کامل و ترتیبی «پیش‌نیازهای شروع از دهم انسانی برای کنکور انسانی»
 */
@Composable
fun EnsaniPrereqScreen(
    initialPhase: PrereqPhase? = null,
    onOpenZeroTrack: ((String) -> Unit)? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("ensani_prereq_prefs", 0) }
    var doneTopics by remember { mutableStateOf(prefs.getStringSet("done_topics", emptySet()).orEmpty().toSet()) }
    var doneChecks by remember { mutableStateOf(prefs.getStringSet("done_checks", emptySet()).orEmpty().toSet()) }

    var activeFilter by remember(initialPhase) {
        mutableStateOf(
            when (initialPhase) {
                PrereqPhase.ELEMENTARY -> PrereqFilterTab.ELEMENTARY
                PrereqPhase.MIDDLE_SCHOOL -> PrereqFilterTab.MIDDLE
                PrereqPhase.BRIDGE_TO_10TH -> PrereqFilterTab.BRIDGE
                null -> PrereqFilterTab.ALL
            }
        )
    }
    var selectedStageId by remember { mutableStateOf<String?>(null) }

    fun toggleTopic(id: String) {
        val next = doneTopics.toMutableSet()
        if (!next.add(id)) next.remove(id)
        doneTopics = next
        prefs.edit().putStringSet("done_topics", next).apply()
    }

    fun toggleChecklist(key: String) {
        val next = doneChecks.toMutableSet()
        if (!next.add(key)) next.remove(key)
        doneChecks = next
        prefs.edit().putStringSet("done_checks", next).apply()
    }

    val openedStage = selectedStageId?.let { EnsaniPrereqCatalog.stageById(it) }
    if (openedStage != null) {
        BackHandler { selectedStageId = null }
        EnsaniPrereqStageDetailView(
            stage = openedStage,
            doneTopics = doneTopics,
            doneChecks = doneChecks,
            onToggleTopic = ::toggleTopic,
            onToggleCheck = ::toggleChecklist,
            onOpenStage = { selectedStageId = it },
            onOpenZeroTrack = onOpenZeroTrack,
            onBack = { selectedStageId = null }
        )
        return
    }

    val colors = MaterialTheme.colorScheme
    val totalTopics = EnsaniPrereqCatalog.totalTopicsCount
    val doneCount = doneTopics.size.coerceAtMost(totalTopics)
    val readinessPct = if (totalTopics == 0) 0 else ((doneCount * 100f) / totalTopics).toInt()
    val nextRecommendedStage = EnsaniPrereqCatalog.stages.firstOrNull { st ->
        st.topics.any { it.id !in doneTopics }
    } ?: EnsaniPrereqCatalog.stages.first()

    val filteredStages = remember(activeFilter, doneTopics) {
        when (activeFilter) {
            PrereqFilterTab.ALL -> EnsaniPrereqCatalog.stages
            PrereqFilterTab.ELEMENTARY -> EnsaniPrereqCatalog.stages.filter { it.phase == PrereqPhase.ELEMENTARY }
            PrereqFilterTab.MIDDLE -> EnsaniPrereqCatalog.stages.filter { it.phase == PrereqPhase.MIDDLE_SCHOOL }
            PrereqFilterTab.BRIDGE -> EnsaniPrereqCatalog.stages.filter { it.phase == PrereqPhase.BRIDGE_TO_10TH }
            PrereqFilterTab.REMAINING -> EnsaniPrereqCatalog.stages.filter { st -> st.topics.any { it.id !in doneTopics } }
            PrereqFilterTab.PLAN_14 -> emptyList()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ensani_prereq_screen"),
        contentPadding = PaddingValues(bottom = 44.dp)
    ) {
        item(key = "hdr") {
            BackHeader(
                title = "پیش‌نیازهای دهم انسانی",
                subtitle = "مسیر ترتیبی از دبستان و راهنمایی تا آمادگی کنکور ۱۴۰۶",
                onBack = onBack
            )
        }

        item(key = "hero_dashboard") {
            Box(
                modifier = Modifier
                    .padding(horizontal = ScreenPadding, vertical = 4.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                com.example.ui.calm.AsyncBannerImage(
                    resId = R.drawable.img_ensani_bridge_hero,
                    contentDescription = "نقشه ترتیبی پیش‌نیازهای دهم انسانی",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { scaleX = -1f }
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    colors.surface.copy(alpha = 0.08f),
                                    colors.surface.copy(alpha = 0.78f),
                                    colors.surface.copy(alpha = 0.96f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = "آمادگی دهم: ${faDigits(readinessPct)}٪", color = MaterialTheme.colorScheme.primary)
                        StatusPill(text = "${faDigits(doneCount)} از ${faDigits(totalTopics)} مبحث", color = com.example.ui.m28look.M28Hue.Orange)
                    }
                    Text(
                        text = "پیشنهاد بعدی تو: گام ${faDigits(nextRecommendedStage.order)} (${nextRecommendedStage.shortTitle})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        modifier = Modifier.fillMaxWidth(0.84f)
                    )
                    ThinProgress(
                        fraction = if (totalTopics == 0) 0f else doneCount.toFloat() / totalTopics,
                        height = 7.dp,
                        barColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(0.82f)
                    )
                    Button(
                        onClick = { selectedStageId = nextRecommendedStage.id },
                        shape = androidx.compose.foundation.shape.CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ensani_prereq_continue_btn")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (doneCount == 0) "شروع دقیق از گام اول" else "ادامهٔ گام ${faDigits(nextRecommendedStage.order)}",
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        item(key = "filter_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = ScreenPadding, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrereqFilterTab.entries.forEach { tab ->
                    FilterChip(
                        selected = activeFilter == tab,
                        onClick = { activeFilter = tab },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ensani_filter_${tab.name.lowercase()}"),
                        label = { Text(tab.label, maxLines = 1, softWrap = false, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        if (activeFilter == PrereqFilterTab.PLAN_14) {
            item(key = "plan_hdr") {
                Column(
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "برنامهٔ ۱۴روزهٔ ورود قطعی به دهم انسانی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Text(
                        text = "روزی ۶۰ تا ۸۰ دقیقه با ترتیب زیر جلو برو تا تمام خلأهای دبستان و راهنمایی قبل از باز کردن کتاب‌های دهم بسته شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
            items(EnsaniPrereqCatalog.startPlan14Days, key = { "day_${it.day}" }) { day ->
                Box(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp)) {
                    Plan14DayCard(
                        day = day,
                        onJumpToStage = { order ->
                            EnsaniPrereqCatalog.stageByOrder(order)?.let { selectedStageId = it.id }
                        }
                    )
                }
            }
        } else {
            if (filteredStages.isEmpty()) {
                item(key = "all_done") {
                    CalmCard(
                        tonal = true,
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 12.dp),
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            StatusPill(text = "آمادگی ۱۰۰٪!", color = CalmSuccess)
                            Text(
                                text = "فوق‌العاده! تمام پیش‌نیازهای دهم انسانی را کامل کردی.",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Text(
                                text = "حالا با خیال راحت کتاب‌های دهم انسانی و درس‌های کنکور ۱۴۰۶ را شروع کن.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(filteredStages, key = { _, st -> st.id }) { idx, stage ->
                    val doneInStage = stage.topics.count { it.id in doneTopics }
                    Box(modifier = Modifier.padding(horizontal = ScreenPadding)) {
                        TimelineStageCard(
                            stage = stage,
                            doneTopicsInStage = doneInStage,
                            isLast = idx == filteredStages.lastIndex,
                            onOpenStage = { selectedStageId = stage.id }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnsaniPrereqStageDetailView(
    stage: EnsaniPrereqStage,
    doneTopics: Set<String>,
    doneChecks: Set<String>,
    onToggleTopic: (String) -> Unit,
    onToggleCheck: (String) -> Unit,
    onOpenStage: (String) -> Unit,
    onOpenZeroTrack: ((String) -> Unit)?,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val stageColor = readableAccent(Color(stage.colorHex))
    var expandedTopicId by remember(stage.id) { mutableStateOf(stage.topics.firstOrNull()?.id) }
    val checkPicks = remember(stage.id) { mutableStateMapOf<String, Int>() }
    val nextStage = remember(stage.id) { EnsaniPrereqCatalog.nextStageAfter(stage.id) }
    val doneInStage = stage.topics.count { it.id in doneTopics }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ensani_stage_detail_${stage.order}"),
        contentPadding = PaddingValues(bottom = 44.dp)
    ) {
        item(key = "hdr") {
            BackHeader(
                title = "گام ${faDigits(stage.order)}: ${stage.shortTitle}",
                subtitle = "${stage.phase.shortLabel} · ${faDigits(doneInStage)} از ${faDigits(stage.topics.size)} مبحث تکمیل شده",
                onBack = onBack
            )
        }

        item(key = "why_card") {
            CalmCard(
                tonal = true,
                accentBorder = stageColor.copy(alpha = 0.4f),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(text = stage.phase.label, color = stageColor)
                        StatusPill(text = stage.estimatedDaysLabel, color = colors.secondary)
                    }
                    Text(stage.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.onSurface)
                    Text(
                        text = "چرا قبل از دهم واجب است؟ ${stage.whyMandatory}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "تأثیر کنکور: ${stage.konkoorImpact}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = stageColor
                    )
                    ThinProgress(
                        fraction = if (stage.topics.isEmpty()) 0f else doneInStage.toFloat() / stage.topics.size,
                        height = 6.dp,
                        barColor = stageColor
                    )
                    if (onOpenZeroTrack != null && stage.relatedZeroTrackId != null) {
                        OutlinedButton(
                            onClick = { onOpenZeroTrack(stage.relatedZeroTrackId) },
                            shape = androidx.compose.foundation.shape.CircleShape,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("مطالعه عمیق‌تر در آکادمی منفی صفر", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        item(key = "topics_lbl") {
            Text(
                text = "مباحث به ترتیب دقیق یادگیری (${faDigits(stage.topics.size)} مبحث)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 10.dp)
            )
        }

        items(stage.topics, key = { it.id }) { topic ->
            Box(modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp)) {
                PrereqTopicCard(
                    topic = topic,
                    stageColor = stageColor,
                    isDone = topic.id in doneTopics,
                    isExpanded = expandedTopicId == topic.id,
                    pickedOption = checkPicks[topic.id],
                    onToggleExpand = {
                        expandedTopicId = if (expandedTopicId == topic.id) null else topic.id
                    },
                    onToggleDone = { onToggleTopic(topic.id) },
                    onPickOption = { idx -> checkPicks[topic.id] = idx }
                )
            }
        }

        // Quick Cheat Sheet
        if (stage.quickCheatSheet.isNotEmpty()) {
            item(key = "cheat_sheet") {
                CalmCard(
                    accentBorder = colors.tertiary.copy(alpha = 0.4f),
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 8.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "تقلب‌نامهٔ سریع مرور گام ${faDigits(stage.order)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.tertiary
                        )
                        stage.quickCheatSheet.forEachIndexed { idx, (k, v) ->
                            Surface(
                                color = if (idx % 2 == 0) colors.surfaceContainerLow else colors.surface,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(k, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = stageColor)
                                    Text(v, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Readiness Checklist
        item(key = "readiness_checklist") {
            CalmCard(
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "چک‌لیست خودارزیابی آمادگی ورود به دهم",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    stage.readinessChecklist.forEachIndexed { idx, itemText ->
                        val key = "${stage.id}_chk_$idx"
                        val checked = key in doneChecks
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (checked) CalmSuccess.copy(alpha = 0.12f) else colors.surfaceContainerLow,
                            border = BorderStroke(hairline(), if (checked) CalmSuccess else colors.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onToggleCheck(key) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (checked) Icons.Filled.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                                    contentDescription = if (checked) "انجام شده" else "انجام نشده",
                                    tint = if (checked) CalmSuccess else colors.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(itemText, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                            }
                        }
                    }
                }
            }
        }

        // Next Stage Jump Button
        if (nextStage != null) {
            item(key = "next_stage") {
                Button(
                    onClick = { onOpenStage(nextStage.id) },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding, vertical = 10.dp)
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("ensani_next_stage_btn")
                ) {
                    Text(
                        text = "گام بعدی: ${faDigits(nextStage.order)}. ${nextStage.shortTitle}",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
