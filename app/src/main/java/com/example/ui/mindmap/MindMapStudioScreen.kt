package com.example.ui.mindmap

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.mindmap.MemoryCodeCard
import com.example.data.mindmap.MindMapCatalog
import com.example.data.mindmap.MindMapGroup
import com.example.data.mindmap.SubjectMindMap
import com.example.R
import com.example.ui.calm.AsyncBannerImage
import com.example.ui.calm.BackHeader
import com.example.ui.calm.CalmCard
import com.example.ui.calm.CalmSuccess
import com.example.ui.calm.ModernSearchField
import com.example.ui.calm.ScreenPadding
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ThinProgress
import com.example.ui.calm.art.CodeLetter
import com.example.ui.calm.art.HeroRing
import com.example.ui.calm.art.MnemonicCodeTiles
import com.example.ui.calm.art.Vivid
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

private const val MINDMAP_PREFS = "mindmap_coding_prefs"
private const val KEY_MEMORIZED_CODES = "memorized_codes"

/**
 * ردیف آرام ورود به استودیو «مایند مپ و کدینگ معنادار» برای استفاده درون GroupCard.
 */
@Composable
fun MindMapGroupRow(
    onOpen: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext
    val memorizedCount by androidx.compose.runtime.produceState(0, context) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                context.getSharedPreferences(MINDMAP_PREFS, 0)
                    .getStringSet(KEY_MEMORIZED_CODES, emptySet()).orEmpty().size
            }.getOrDefault(0)
        }
    }
    val totalCodes = remember { MindMapCatalog.totalMemoryCodesCount }
    val totalSubjects = remember { MindMapCatalog.maps.size }
    val primaryAccent = readableAccent(MaterialTheme.colorScheme.primary)

    com.example.ui.calm.GroupRow(
        title = "مایند مپ و کدینگ معنادار",
        subtitle = "${faDigits(totalSubjects)} درس · ${faDigits(totalCodes)} کدینگ کوتاه و ضرب‌المثلی",
        icon = Icons.Outlined.Hub,
        tint = primaryAccent,
        trailingText = "${faDigits(memorizedCount)}/${faDigits(totalCodes)}",
        onClick = { onOpen(null) },
        modifier = modifier.testTag("mind_map_promo_banner")
    )
}

/**
 * کارت آرام و یکپارچهٔ ورود به استودیو «مایند مپ و کدینگ معنادار».
 */
@Composable
fun MindMapPromoBanner(
    onOpen: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    com.example.ui.calm.GroupCard(modifier = modifier) {
        MindMapGroupRow(onOpen = onOpen)
    }
}

/**
 * استودیوی کامل مایند مپ و کدینگ معنادار برای همهٔ ۱۷ درس.
 */
@Composable
fun MindMapStudioScreen(
    initialMapId: String? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences(MINDMAP_PREFS, 0) }
    var memorizedIds by remember {
        mutableStateOf(prefs.getStringSet(KEY_MEMORIZED_CODES, emptySet()).orEmpty().toSet())
    }
    var selectedMapId by rememberSaveable(initialMapId) { mutableStateOf(initialMapId) }
    var activeQuizTitle by remember { mutableStateOf<String?>(null) }
    var activeQuizMaps by remember { mutableStateOf<List<SubjectMindMap>>(emptyList()) }
    var activeQuizOnlyUnmemorized by remember { mutableStateOf(false) }

    fun toggleMemorized(codeId: String) {
        val next = memorizedIds.toMutableSet().apply {
            if (!add(codeId)) remove(codeId)
        }
        memorizedIds = next
        prefs.edit().putStringSet(KEY_MEMORIZED_CODES, next).apply()
    }

    fun markMemorized(codeId: String) {
        if (codeId in memorizedIds) return
        val next = memorizedIds + codeId
        memorizedIds = next
        prefs.edit().putStringSet(KEY_MEMORIZED_CODES, next).apply()
    }

    if (activeQuizTitle != null && activeQuizMaps.isNotEmpty()) {
        BackHandler { activeQuizTitle = null }
        MindMapCodingQuizScreen(
            title = activeQuizTitle.orEmpty(),
            targetMaps = activeQuizMaps,
            onlyUnmemorized = activeQuizOnlyUnmemorized,
            memorizedIds = memorizedIds,
            onMarkMemorized = ::markMemorized,
            onBack = { activeQuizTitle = null }
        )
        return
    }

    val activeMap = selectedMapId?.let { MindMapCatalog.mapById(it) }
    if (activeMap != null) {
        BackHandler {
            if (initialMapId != null && selectedMapId == initialMapId) onBack()
            else selectedMapId = null
        }
        MindMapDetailView(
            map = activeMap,
            singleMapOnly = initialMapId != null,
            memorizedIds = memorizedIds,
            onToggleMemorized = ::toggleMemorized,
            onStartQuiz = { onlyUnmem ->
                activeQuizMaps = listOf(activeMap)
                activeQuizOnlyUnmemorized = onlyUnmem
                activeQuizTitle = "آزمون حافظه: ${activeMap.shortTitle}"
            },
            onSelectMap = { selectedMapId = it },
            onBack = {
                if (initialMapId != null && selectedMapId == initialMapId) onBack()
                else selectedMapId = null
            }
        )
    } else {
        BackHandler { onBack() }
        MindMapOverviewView(
            memorizedIds = memorizedIds,
            onOpenMap = { selectedMapId = it },
            onStartGlobalQuiz = { onlyUnmem ->
                activeQuizMaps = MindMapCatalog.maps
                activeQuizOnlyUnmemorized = onlyUnmem
                activeQuizTitle = if (onlyUnmem) "آزمون کدینگ‌های حفظ‌نشده" else "آزمون جامع کدینگ ${faDigits(MindMapCatalog.maps.size)} درس"
            },
            onBack = onBack
        )
    }
}

@Composable
private fun MindMapOverviewView(
    memorizedIds: Set<String>,
    onOpenMap: (String) -> Unit,
    onStartGlobalQuiz: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedGroup by rememberSaveable { mutableStateOf<String?>(null) }

    val filteredMaps = remember(searchQuery, selectedGroup) {
        val searched = MindMapCatalog.search(searchQuery)
        if (selectedGroup == null) searched
        else searched.filter { it.group.name == selectedGroup }
    }
    val totalCodes = MindMapCatalog.totalMemoryCodesCount
    val doneCodes = memorizedIds.size
    val overallFraction = if (totalCodes == 0) 0f else (doneCodes.toFloat() / totalCodes).coerceIn(0f, 1f)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 680.dp) 2 else 1
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("mind_map_studio_overview"),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item(key = "header") {
                BackHeader(
                    title = "مایند مپ و کدینگ معنادار",
                    subtitle = "${faDigits(MindMapCatalog.maps.size)} درس · ${faDigits(MindMapCatalog.totalBranchesCount)} شاخه · ${faDigits(totalCodes)} کدینگ فارسی",
                    onBack = onBack
                )
            }

            item(key = "summary_card") {
                val isDark = colors.background.red < 0.5f
                val groupColors = remember {
                    listOf(com.example.ui.m28look.M28Hue.Blue, com.example.ui.m28look.M28Hue.Teal, com.example.ui.m28look.M28Hue.Purple, com.example.ui.m28look.M28Hue.Orange)
                }
                val pct = (overallFraction * 100).toInt()
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.34f)),
                    shadowElevation = if (isDark) 0.dp else 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 6.dp)
                ) {
                    Box(Modifier.fillMaxWidth()) {
                        // تصویر هنری اختصاصی مایند مپ با اسکریم گرادیانی نرم برای خوانایی کامل
                        AsyncBannerImage(
                            resId = R.drawable.img_mindmap_hero,
                            contentDescription = "تصویر گرافیکی شبکهٔ مایند مپ",
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to colors.surface.copy(alpha = if (isDark) 0.72f else 0.78f),
                                        0.45f to colors.surface.copy(alpha = if (isDark) 0.88f else 0.92f),
                                        1f to colors.surface.copy(alpha = if (isDark) 0.95f else 0.97f)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(colors.primary.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Psychology,
                                                contentDescription = "پیشرفت حفظ کدینگ‌ها",
                                                tint = colors.primary,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                        Text(
                                            text = "داشبورد حافظهٔ کدینگ‌ها",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = colors.onSurface
                                        )
                                    }
                                    Text(
                                        text = "${faDigits(doneCodes)} از ${faDigits(totalCodes)} کدینگ در ذهن تو قفل شده",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurfaceVariant
                                    )
                                    StatusPill(
                                        text = "${faDigits(MindMapCatalog.maps.size)} نقشه · ${faDigits(MindMapCatalog.totalBranchesCount)} شاخه",
                                        color = if (doneCodes > 0) CalmSuccess else colors.primary
                                    )
                                }
                                HeroRing(
                                    fraction = overallFraction,
                                    size = 70.dp,
                                    stroke = 6.dp,
                                    label = "${faDigits(pct)}٪"
                                )
                            }

                            // تفکیک رنگی زندهٔ پیشرفت در هر ۴ گروه درسی
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.surfaceContainerLow.copy(alpha = 0.88f),
                                border = BorderStroke(hairline(), colors.outlineVariant.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    MindMapGroup.entries.forEachIndexed { idx, grp ->
                                        val grpMaps = MindMapCatalog.mapsByGroup(grp)
                                        val grpTotal = grpMaps.sumOf { it.memoryCodes.size }
                                        val grpDone = grpMaps.sumOf { m -> m.memoryCodes.count { it.id in memorizedIds } }
                                        val grpColor = readableAccent(groupColors[idx % groupColors.size])
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(grpColor)
                                            )
                                            Text(
                                                text = grp.shortLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.onSurface,
                                                modifier = Modifier.width(88.dp),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            ThinProgress(
                                                fraction = if (grpTotal == 0) 0f else grpDone.toFloat() / grpTotal,
                                                height = 6.dp,
                                                barColor = if (grpDone == grpTotal && grpTotal > 0) CalmSuccess else grpColor,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${faDigits(grpDone)}/${faDigits(grpTotal)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = grpColor
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onStartGlobalQuiz(false) },
                                    shape = androidx.compose.foundation.shape.CircleShape,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("mind_map_global_quiz_btn")
                                ) {
                                    Icon(Icons.Outlined.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("آزمون ${faDigits(MindMapCatalog.maps.size)} درس", maxLines = 1, softWrap = false)
                                }
                                if (doneCodes in 1 until totalCodes) {
                                    OutlinedButton(
                                        onClick = { onStartGlobalQuiz(true) },
                                        shape = androidx.compose.foundation.shape.CircleShape,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("mind_map_unmemorized_quiz_btn")
                                    ) {
                                        Text("مرور حفظ‌نشده‌ها", maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "search") {
                ModernSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "جستجو در درس، شاخه، کدینگ یا عبارت کلیدی…",
                    modifier = Modifier
                        .padding(horizontal = ScreenPadding, vertical = 6.dp)
                        .testTag("mind_map_search_input")
                )
            }

            item(key = "group_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = ScreenPadding, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPill(
                        label = "همه (${faDigits(MindMapCatalog.maps.size)})",
                        selected = selectedGroup == null,
                        accent = colors.primary,
                        onClick = { selectedGroup = null },
                        tag = "mind_map_filter_all"
                    )
                    MindMapGroup.entries.forEach { grp ->
                        val count = MindMapCatalog.mapsByGroup(grp).size
                        FilterPill(
                            label = "${grp.shortLabel} (${faDigits(count)})",
                            selected = selectedGroup == grp.name,
                            accent = colors.primary,
                            onClick = { selectedGroup = grp.name },
                            tag = "mind_map_filter_${grp.name}"
                        )
                    }
                }
            }

            if (filteredMaps.isEmpty()) {
                item(key = "empty") {
                    CalmCard(
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 14.dp)
                    ) {
                        Text(
                            text = "درسی یا کدینگی با این عبارت پیدا نشد. عبارت کوتاه‌تری جستجو کن.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            } else if (columns == 1) {
                items(filteredMaps, key = { it.id }) { map ->
                    SubjectMindMapRowCard(
                        map = map,
                        memorizedIds = memorizedIds,
                        onClick = { onOpenMap(map.id) },
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 5.dp)
                    )
                }
            } else {
                val rows = filteredMaps.chunked(2)
                items(rows, key = { r -> r.joinToString("+") { it.id } }) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ScreenPadding, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { map ->
                            SubjectMindMapRowCard(
                                map = map,
                                memorizedIds = memorizedIds,
                                onClick = { onOpenMap(map.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectMindMapRowCard(
    map: SubjectMindMap,
    memorizedIds: Set<String>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent = com.example.ui.m28.subjectColor(map.id)
    val done = remember(map.id, memorizedIds) { map.memoryCodes.count { it.id in memorizedIds } }
    val total = map.memoryCodes.size
    val frac = if (total == 0) 0f else (done.toFloat() / total).coerceIn(0f, 1f)
    val leafCount = remember(map.id) { map.branches.sumOf { it.leaves.size } }
    val isAllDone = done == total && total > 0
    val ringColor = if (isAllDone) CalmSuccess else accent

    CalmCard(
        onClick = onClick,
        accentBorder = ringColor.copy(alpha = if (isAllDone) 0.58f else 0.30f),
        contentPadding = PaddingValues(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("mind_map_subject_card_${map.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // نشان درس به سبک «معلم ۲۸» (آیکن دوتون درس روی رنگ هویت آن)
                com.example.ui.m28.SubjectEmblem(map.id, size = 48.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = map.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = map.booksCovered.ifBlank { "${map.group.shortLabel} · ${map.centerSubLabel}" },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // حلقهٔ گرافیکی درصد حفظ‌شده روی هر کارت درس
                Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val sw = 3.6.dp.toPx()
                        val d = size.minDimension - sw
                        val tl = Offset(sw / 2f, sw / 2f)
                        drawArc(colors.surfaceContainerHigh, 0f, 360f, false, tl, androidx.compose.ui.geometry.Size(d, d), style = Stroke(sw))
                        if (frac > 0.005f) {
                            drawArc(
                                brush = Brush.linearGradient(listOf(ringColor, com.example.ui.m28.band2Of(ringColor))),
                                startAngle = -90f,
                                sweepAngle = 360f * frac,
                                useCenter = false,
                                topLeft = tl,
                                size = androidx.compose.ui.geometry.Size(d, d),
                                style = Stroke(sw, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Text(
                        text = "${faDigits((frac * 100).toInt())}٪",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ringColor
                    )
                }
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusPill(text = "${faDigits(map.branches.size)} شاخه", color = accent)
                StatusPill(text = "${faDigits(leafCount)} نکته", color = colors.secondary)
                StatusPill(
                    text = "${faDigits(done)}/${faDigits(total)} کدینگ",
                    color = ringColor
                )
            }
            ThinProgress(
                fraction = frac,
                height = 6.dp,
                barColor = ringColor
            )
        }
    }
}

@Composable
private fun MindMapDetailView(
    map: SubjectMindMap,
    singleMapOnly: Boolean,
    memorizedIds: Set<String>,
    onToggleMemorized: (String) -> Unit,
    onStartQuiz: (Boolean) -> Unit,
    onSelectMap: (String) -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    // «معلم ۲۸»: صفحهٔ هر درس به رنگ هویت همان درس (هم‌رنگ سربرگ)
    val accent = com.example.ui.m28.subjectColor(map.id)
    var activeTab by rememberSaveable(map.id) { mutableIntStateOf(0) } // 0 = مایند مپ, 1 = کدینگ‌ها
    var showFullOutline by rememberSaveable(map.id) { mutableStateOf(false) }
    var selectedBranchId by rememberSaveable(map.id) {
        mutableStateOf(map.branches.firstOrNull()?.id.orEmpty())
    }
    var expandedCodeId by rememberSaveable(map.id) {
        mutableStateOf(map.memoryCodes.firstOrNull()?.id.orEmpty())
    }
    var selectedBookFilter by rememberSaveable(map.id) { mutableStateOf<String?>(null) }
    var onlyUnmemorized by rememberSaveable(map.id) { mutableStateOf(false) }
    val nextMap = remember(map.id) { MindMapCatalog.nextMapAfter(map.id) }
    val doneInMap = remember(map.id, memorizedIds) { map.memoryCodes.count { it.id in memorizedIds } }
    val bookTags = remember(map.id) {
        map.memoryCodes.map { it.bookTag }.filter { it.isNotBlank() }.distinct()
    }
    val visibleCodes = remember(map.id, selectedBookFilter, onlyUnmemorized, memorizedIds) {
        map.memoryCodes.filter { card ->
            val matchesBook = selectedBookFilter == null || card.bookTag == selectedBookFilter
            val matchesDone = !onlyUnmemorized || card.id !in memorizedIds
            matchesBook && matchesDone
        }
    }

    val m28 = com.example.ui.calm.m28Look()
    var codesPager by rememberSaveable(map.id) { mutableStateOf(false) }
    var codesReveal by rememberSaveable(map.id) { mutableStateOf(false) }
    val m28Root = remember(map.id) { m28MindRoot(map) }
    val m28Codes = remember(map.id) { map.memoryCodes.map { it to m28Mnemonic(it) } }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mind_map_detail_${map.id}"),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        if (m28) item(key = "header") {
            // v77: Moalem28 LessonScreen header block for the map / codes host: HeroHeader in the subject colour, emblem ring
            // (memorised share), bar, «حفظ‌شده …» line and SlidingTabs «مایند مپ / کدینگ» (no separate tab pill).
            val share = if (map.memoryCodes.isEmpty()) 0f else doneInMap.toFloat() / map.memoryCodes.size
            com.example.ui.m28.M28LessonHeader(
                subjectId = map.id,
                title = map.title,
                subtitle = map.booksCovered.takeIf { it.isNotBlank() } ?: map.group.label,
                progress = share,
                emblemProgress = share,
                progressLine = "حفظ‌شده: ${faDigits(doneInMap)} از ${faDigits(map.memoryCodes.size)} کدینگ • ${faDigits(map.branches.size)} شاخه",
                onBack = onBack,
                tabs = listOf("مایند مپ" to com.example.ui.m28.AppIcons.TabMap, "کدینگ" to com.example.ui.m28.AppIcons.TabCodes),
                selectedTab = activeTab,
                onTab = { activeTab = it },
            )
        }
        if (!m28) item(key = "header") {
            com.example.ui.m28look.M28SubjectHeader(
                subjectId = map.id,
                title = map.title,
                subtitle = listOfNotNull(
                    map.booksCovered.takeIf { it.isNotBlank() } ?: map.group.label,
                    "${faDigits(doneInMap)}/${faDigits(map.memoryCodes.size)} کدینگ حفظ‌شده"
                ).joinToString(" · "),
                onBack = onBack
            )
        }

        // سوییچر تب اصلی: مایند مپ | کدینگ‌ها (m28: the SlidingTabs live in the header)
        if (!m28) item(key = "tabs") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ScreenPadding, vertical = 6.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(accent.copy(alpha = 0.10f))
                    .border(1.dp, accent.copy(alpha = 0.25f), androidx.compose.foundation.shape.CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StudioTabButton(
                    label = "مایند مپ (${faDigits(map.branches.size)})",
                    icon = com.example.ui.m28.AppIcons.TabMap,
                    selected = activeTab == 0,
                    accent = accent,
                    onClick = { activeTab = 0 },
                    modifier = Modifier.weight(1f).testTag("mind_map_tab_graph")
                )
                StudioTabButton(
                    label = "کدینگ‌ها (${faDigits(map.memoryCodes.size)})",
                    icon = com.example.ui.m28.AppIcons.TabCodes,
                    selected = activeTab == 1,
                    accent = accent,
                    onClick = { activeTab = 1 },
                    modifier = Modifier.weight(1f).testTag("mind_map_tab_codes")
                )
            }
        }

        if (m28 && activeTab == 0) {
            // v75: Moalem28 lesson «نقشه ذهنی» = components/MindMap.MindMapView (درختی / شعاعی / نمای فهرستی).
            item(key = "m28_map") {
                Box(Modifier.fillParentMaxHeight(0.86f).fillMaxWidth()) {
                    com.example.ui.m28.MindMapView(m28Root, accent, Modifier.fillMaxSize(), icon = com.example.ui.m28.subjectIcon(map.id))
                }
            }
        } else if (m28) {
            // v75: Moalem28 lesson «کدها» tab = CodeCards (CodesModeBar, CodesPager or RichCodeCard list).
            item(key = "m28_codes_intro") { Text("کدهای حفظی این درس؛ اول از خودت بپرس «یادت هست؟»، بعد کارت را برگردان.", Modifier.padding(horizontal = 20.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            item(key = "m28_codes_bar") { com.example.ui.m28.CodesModeBar(codesPager, { codesPager = it }, codesReveal, { codesReveal = it }, accent) }
            if (codesPager) item(key = "m28_codes_pager") { com.example.ui.m28.CodesPager(m28Codes.map { (c, m) -> c.bookTag to m }, accent, "mm_${map.id}") }
            else itemsIndexed(m28Codes, key = { _, it -> "m28c_${it.first.id}" }) { i, (_, m) ->
                com.example.ui.m28.RichCodeCard(m, com.example.ui.m28.lerpColor(accent, com.example.ui.m28.Vivid[i % com.example.ui.m28.Vivid.size], 0.22f), stateKey = "mm_${map.id}_$i", startRevealed = codesReveal)
            }
        } else if (activeTab == 0) {
            item(key = "view_mode_toggle") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPill(
                        label = "نقشهٔ گرافیکی",
                        selected = !showFullOutline,
                        accent = accent,
                        onClick = { showFullOutline = false },
                        tag = "mind_map_mode_canvas"
                    )
                    FilterPill(
                        label = "نمای درختی کامل",
                        selected = showFullOutline,
                        accent = accent,
                        onClick = { showFullOutline = true },
                        tag = "mind_map_mode_outline"
                    )
                }
            }

            item(key = "map_body") {
                AnimatedContent(
                    targetState = showFullOutline,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "mind_map_view_mode",
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 4.dp)
                ) { outline ->
                    if (outline) {
                        FullOutlineMindMapView(
                            map = map,
                            onOpenBranchInGraph = { branchId ->
                                selectedBranchId = branchId
                                showFullOutline = false
                            }
                        )
                    } else {
                        MindMapInteractiveGraph(
                            map = map,
                            selectedBranchId = selectedBranchId,
                            onSelectBranch = { selectedBranchId = it }
                        )
                    }
                }
            }

            item(key = "jump_to_codes") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { activeTab = 1 },
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        shape = androidx.compose.foundation.shape.CircleShape,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("mind_map_jump_to_codes_btn")
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${faDigits(map.memoryCodes.size)} کدینگ", maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = { onStartQuiz(false) },
                        shape = androidx.compose.foundation.shape.CircleShape,
                        border = BorderStroke(hairline(), accent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("mind_map_subject_quiz_btn")
                    ) {
                        Icon(Icons.Outlined.Quiz, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("آزمون این درس", color = colors.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        } else {
            item(key = "codes_intro") {
                CalmCard(
                    accentBorder = accent.copy(alpha = 0.3f),
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.School, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Text(
                            text = "هر کدینگ کوتاه و معنادار است و با ضرب‌المثل یا شعرک شیرین فارسی گره خورده تا یک‌باره در ذهنت بنشیند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }

            if (bookTags.size > 1 || doneInMap > 0) {
                item(key = "codes_filters") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = ScreenPadding, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPill(
                            label = "همه (${faDigits(map.memoryCodes.size)})",
                            selected = selectedBookFilter == null && !onlyUnmemorized,
                            accent = accent,
                            onClick = {
                                selectedBookFilter = null
                                onlyUnmemorized = false
                            },
                            tag = "codes_filter_all"
                        )
                        if (doneInMap > 0) {
                            FilterPill(
                                label = "حفظ‌نشده‌ها (${faDigits(map.memoryCodes.size - doneInMap)})",
                                selected = onlyUnmemorized,
                                accent = readableAccent(colors.tertiary),
                                onClick = { onlyUnmemorized = !onlyUnmemorized },
                                tag = "codes_filter_unmemorized"
                            )
                        }
                        bookTags.forEach { tagLabel ->
                            FilterPill(
                                label = tagLabel,
                                selected = selectedBookFilter == tagLabel,
                                accent = accent,
                                onClick = {
                                    selectedBookFilter = if (selectedBookFilter == tagLabel) null else tagLabel
                                },
                                tag = "codes_filter_book_${tagLabel.hashCode()}"
                            )
                        }
                    }
                }
            }

            if (visibleCodes.isEmpty()) {
                item(key = "codes_empty") {
                    CalmCard(
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 10.dp)
                    ) {
                        Text(
                            text = "آفرین! در این فیلتر همهٔ کدینگ‌ها حفظ شده‌اند یا موردی باقی نمانده.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CalmSuccess,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                items(visibleCodes, key = { it.id }) { card ->
                    MemoryCodeItemCard(
                        card = card,
                        accent = accent,
                        isMemorized = card.id in memorizedIds,
                        isExpanded = expandedCodeId == card.id,
                        onToggleExpand = {
                            expandedCodeId = if (expandedCodeId == card.id) "" else card.id
                        },
                        onToggleMemorized = { onToggleMemorized(card.id) },
                        modifier = Modifier.padding(horizontal = ScreenPadding, vertical = 6.dp)
                    )
                }
            }
        }

        // دکمهٔ رفتن به درس بعدی فقط در حالت نمای کلی همهٔ نقشه‌ها نمایش داده می‌شود
        if (!singleMapOnly && nextMap != null) {
            item(key = "next_subject") {
                OutlinedButton(
                    onClick = { onSelectMap(nextMap.id) },
                    shape = androidx.compose.foundation.shape.CircleShape,
                    border = BorderStroke(hairline(), accent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ScreenPadding, vertical = 14.dp)
                        .heightIn(min = 48.dp)
                        .testTag("mind_map_next_subject_btn")
                ) {
                    Icon(Icons.Outlined.AccountTree, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "درس بعدی: ${nextMap.title}",
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemoryCodeItemCard(
    card: MemoryCodeCard,
    accent: Color,
    isMemorized: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleMemorized: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val accent2 = remember(accent) { Vivid.hueShift(accent, 26f) }
    val borderColor by animateColorAsState(
        targetValue = when {
            isMemorized -> CalmSuccess.copy(alpha = 0.65f)
            isExpanded -> accent.copy(alpha = 0.62f)
            else -> colors.outlineVariant.copy(alpha = 0.48f)
        },
        animationSpec = tween(220),
        label = "memory_code_border"
    )

    CalmCard(
        accentBorder = borderColor,
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("memory_code_card_${card.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // سرکارت همیشه نمایش داده می‌شود تا کاربر کل کدینگ‌ها را سریع مرور کند
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isMemorized) CalmSuccess else accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMemorized) Icons.Filled.CheckCircle else Icons.Outlined.AutoAwesome,
                        contentDescription = if (isMemorized) "حفظ‌شده" else "کدینگ حافظه",
                        tint = if (isMemorized) contrastOn(CalmSuccess) else accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = card.topicTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (card.bookTag.isNotBlank()) {
                            Surface(
                                color = accent.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = card.bookTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "رمز: «${card.codeWord}»",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isMemorized) CalmSuccess else accent,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!isExpanded && card.proverbOrRhyme.isNotBlank()) {
                        val quoteAccent = readableAccent(colors.tertiary)
                        Surface(
                            color = quoteAccent.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FormatQuote,
                                    contentDescription = null,
                                    tint = quoteAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = card.proverbOrRhyme,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                        }
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (isExpanded) "بستن کدینگ" else "باز کردن کدینگ",
                    tint = colors.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // بنر گرادیانی برجستهٔ عبارت کدینگ معنادار
                    Surface(
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.48f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(accent.copy(alpha = 0.20f), accent2.copy(alpha = 0.10f))
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoAwesome,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "عبارت کدینگ معنادار",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                            }
                            Text(
                                text = card.codeWord,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.onSurface
                            )
                        }
                    }

                    // نمایش جواهری و انیمیشنی جفت‌های کلید ← معنی با کاشی‌های گرافیکی
                    val codeLetters = remember(card.id, card.decodedPairs) {
                        card.decodedPairs.map { (k, v) -> CodeLetter(letter = k, meaning = v) }
                    }
                    MnemonicCodeTiles(
                        letters = codeLetters,
                        base = accent,
                        tag = "memory_code_tiles_${card.id}"
                    )

                    // ضرب‌المثل، مصرع معروف یا جملهٔ ماندگار
                    if (card.proverbOrRhyme.isNotBlank()) {
                        val quoteAccent = readableAccent(colors.tertiary)
                        Surface(
                            color = quoteAccent.copy(alpha = 0.11f),
                            border = BorderStroke(hairline(), quoteAccent.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Outlined.FormatQuote, contentDescription = null, tint = quoteAccent, modifier = Modifier.size(19.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("ضرب‌المثل و جملهٔ ماندگار", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = quoteAccent)
                                    Text(card.proverbOrRhyme, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
                                }
                            }
                        }
                    }

                    // داستان / قلاب ذهنی
                    Surface(
                        color = colors.surfaceContainerHighest.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Outlined.Psychology, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(18.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("تصویرسازی و دلیل ماندگاری", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.secondary)
                                Text(card.storyHook, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                            }
                        }
                    }

                    // نکتهٔ امتحانی / کنکوری
                    Surface(
                        color = CalmSuccess.copy(alpha = 0.10f),
                        border = BorderStroke(hairline(), CalmSuccess.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = CalmSuccess, modifier = Modifier.size(18.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("نکتهٔ کنکوری و امتحانی", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = CalmSuccess)
                                Text(card.examHint, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                            }
                        }
                    }

                    // دکمهٔ حفظ شدم (ذخیره‌شده در SharedPreferences)
                    if (isMemorized) {
                        OutlinedButton(
                            onClick = onToggleMemorized,
                            shape = androidx.compose.foundation.shape.CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("memory_code_toggle_${card.id}")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CalmSuccess, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("حفظ شده‌ام · لغو نشان")
                        }
                    } else {
                        Button(
                            onClick = onToggleMemorized,
                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                            shape = androidx.compose.foundation.shape.CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("memory_code_toggle_${card.id}")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("حفظ شدم! ثبت در حافظه")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val onAccent = contrastOn(accent)
    Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.CircleShape,
        color = if (selected) accent else Color.Transparent,
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) onAccent else accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) onAccent else colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    val colors = MaterialTheme.colorScheme
    val onAccent = contrastOn(accent)
    Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.CircleShape,
        color = if (selected) accent else accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, if (selected) accent else accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) onAccent else colors.onSurface,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}


/** v75: MyAppCfu subject mind map → Moalem28 MindNode tree (centre → branches → leaves). */
internal fun m28MindRoot(map: SubjectMindMap): com.example.ui.m28.MindNode = com.example.ui.m28.MindNode(
    t = map.centerLabel, e = map.centerSubLabel,
    c = map.branches.map { b -> com.example.ui.m28.MindNode(t = b.title, e = b.keySummary, c = b.leaves.map { com.example.ui.m28.MindNode(t = it) }) },
)

/** v75: MyAppCfu memory code → Moalem28 Mnemonic (code, cue → term keys, story, exam hint). */
internal fun m28Mnemonic(c: com.example.data.mindmap.MemoryCodeCard): com.example.ui.m28.Mnemonic = com.example.ui.m28.Mnemonic(
    title = c.topicTitle, code = c.codeWord,
    explain = listOf(c.examHint, c.proverbOrRhyme).filter { it.isNotBlank() }.joinToString("\n"),
    kind = if (c.proverbOrRhyme.isNotBlank()) "قافیه" else "",
    keys = c.decodedPairs.map { (a, b) -> com.example.ui.m28.CodeKey(a, b) },
    story = c.storyHook,
)
