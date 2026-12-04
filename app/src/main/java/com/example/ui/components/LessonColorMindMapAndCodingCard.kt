package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.LessonAcronymCode
import com.example.data.curriculum.LessonContrastCode
import com.example.data.curriculum.LessonExampleCoding
import com.example.data.curriculum.LessonFormulaCoding
import com.example.data.curriculum.LessonMindMapAndCodingBlueprint
import com.example.data.curriculum.LessonStepCodingCard
import com.example.data.curriculum.MindMapBranchNode
import com.example.data.curriculum.ReflexCodingPair
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.UniversalLessonMindMapAndCodingEngine
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.intToPersianDigits
import com.example.data.curriculum.normalizedSubjectId

/**
 * استودیوی جامع «مایندمپ گرافیکی و درختی ۱۰۰٪ + کدینگ و سرواژه‌ها + رادار ۵ ثانیه‌ای دیدن=زدن»
 * اختصاصی برای تک‌تک ۲,۶۱۳ درس‌نامه و هر ۲۷ عنوان درسی برنامه.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonColorMindMapAndCodingSuite(
    lesson: ZeroLesson,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val blueprint = remember(lesson.id) {
        UniversalLessonMindMapAndCodingEngine.getBlueprintForLesson(lesson)
    }
    // 0 = مایندمپ گرافیکی و درختی | 1 = کدینگ، سرواژه و تفکیک | 2 = رادار ۵ ثانیه‌ای دیدن=زدن
    var activeTab by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var selectedBranchIndex by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    var showAllBranchesExpanded by rememberSaveable(lesson.id) { mutableStateOf(true) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .testTag("lesson_color_mindmap_coding_suite"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                1.5.dp,
                Brush.linearGradient(
                    listOf(
                        Color(0xFF2563EB).copy(alpha = 0.65f),
                        Color(0xFF7C3AED).copy(alpha = 0.65f),
                        Color(0xFF059669).copy(alpha = 0.65f),
                        Color(0xFFD97706).copy(alpha = 0.65f)
                    )
                )
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                accentColor.copy(alpha = 0.08f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // ── هدر رنگی استودیو + شمارنده پوشش کامل ۱۰۰٪ ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF2563EB),
                                            Color(0xFF7C3AED),
                                            Color(0xFF059669)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountTree,
                                contentDescription = "آیکون مایندمپ و کدینگ",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = BidiFormatter.formatMixedPersianText("🧠 مایندمپ گرافیکی و کدینگ کامل درس"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = BidiFormatter.formatMixedPersianText(
                                    "${intToPersianDigits(blueprint.completeness.branchCount)} شاخه • ${intToPersianDigits(blueprint.completeness.totalLeaves)} گره و نکته • ${intToPersianDigits(blueprint.stepCodings.size)} کد گام • ${intToPersianDigits(blueprint.reflexPairs.size)} رادار"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        color = Color(0xFF059669).copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF059669).copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = BidiFormatter.formatMixedPersianText(
                                "۱۰۰٪ (${intToPersianDigits(blueprint.completeness.coveredSteps)}/${intToPersianDigits(blueprint.completeness.totalSteps)} گام)"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF047857),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }

                // ── نوار آمار سریع اجزای تولیدشده برای این درس ──
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val statChips = listOfNotNull(
                        Triple("${intToPersianDigits(blueprint.branches.size)} شاخه مایندمپ", Color(0xFF2563EB), 0),
                        Triple("${intToPersianDigits(blueprint.completeness.totalLeaves)} زیرشاخه کامل", Color(0xFF0891B2), 0),
                        if (blueprint.acronyms.isNotEmpty()) Triple("${intToPersianDigits(blueprint.acronyms.size)} سرواژه", Color(0xFF7C3AED), 1) else null,
                        if (blueprint.contrastPairs.isNotEmpty()) Triple("${intToPersianDigits(blueprint.contrastPairs.size)} ترازو تفکیک", Color(0xFFE11D48), 1) else null,
                        if (blueprint.formulaCodings.isNotEmpty()) Triple("${intToPersianDigits(blueprint.formulaCodings.size)} فرمول و کلید", Color(0xFFD97706), 1) else null,
                        if (blueprint.exampleCodings.isNotEmpty()) Triple("${intToPersianDigits(blueprint.exampleCodings.size)} مثال حل‌شده", Color(0xFF059669), 1) else null
                    )
                    statChips.forEach { (label, col, targetTab) ->
                        Surface(
                            color = col.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, col.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { activeTab = targetTab }
                        ) {
                            Text(
                                text = BidiFormatter.formatMixedPersianText(label),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = col,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // ── نوار تب‌های ۳ حالته ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabs = listOf(
                        Triple(0, "مایندمپ گرافیکی", Color(0xFF2563EB)),
                        Triple(1, "کدینگ و سرواژه", Color(0xFF7C3AED)),
                        Triple(2, "دیدن = زدن", Color(0xFF059669))
                    )
                    tabs.forEach { (idx, title, tabColor) ->
                        val selected = activeTab == idx
                        Surface(
                            color = if (selected) tabColor else tabColor.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(11.dp),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) tabColor else tabColor.copy(alpha = 0.32f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .clickable { activeTab = idx }
                                .testTag("mindmap_coding_tab_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when (idx) {
                                        0 -> Icons.Default.AccountTree
                                        1 -> Icons.Default.Key
                                        else -> Icons.Default.Bolt
                                    },
                                    contentDescription = title,
                                    tint = if (selected) Color.White else tabColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) Color.White else tabColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                when (activeTab) {
                    0 -> ColorfulMindMapSection(
                        blueprint = blueprint,
                        selectedBranchIndex = selectedBranchIndex.coerceIn(0, (blueprint.branches.size - 1).coerceAtLeast(0)),
                        showAllBranchesExpanded = showAllBranchesExpanded,
                        onSelectBranch = { selectedBranchIndex = it },
                        onToggleShowAll = { showAllBranchesExpanded = !showAllBranchesExpanded }
                    )
                    1 -> ColorfulCodingVaultSection(
                        blueprint = blueprint
                    )
                    else -> ReflexSeeAndPickRadarSection(
                        blueprint = blueprint
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorfulMindMapSection(
    blueprint: LessonMindMapAndCodingBlueprint,
    selectedBranchIndex: Int,
    showAllBranchesExpanded: Boolean,
    onSelectBranch: (Int) -> Unit,
    onToggleShowAll: () -> Unit
) {
    val branches = blueprint.branches
    if (branches.isEmpty()) return

    var searchQuery by rememberSaveable(blueprint.lessonId) { mutableStateOf("") }
    var showLeavesOnGraph by rememberSaveable(blueprint.lessonId) { mutableStateOf(true) }

    val filteredBranches = remember(branches, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            branches.mapIndexed { idx, b -> idx to b }
        } else {
            branches.mapIndexedNotNull { idx, b ->
                val matchesBranch = b.title.contains(q, ignoreCase = true) ||
                    b.badge.contains(q, ignoreCase = true) ||
                    b.summaryCode.contains(q, ignoreCase = true)
                val matchingLeaves = b.leaves.filter {
                    it.label.contains(q, ignoreCase = true) ||
                        it.detail.contains(q, ignoreCase = true) ||
                        it.tag.contains(q, ignoreCase = true)
                }
                when {
                    matchesBranch -> idx to b
                    matchingLeaves.isNotEmpty() -> idx to b.copy(leaves = matchingLeaves)
                    else -> null
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // ۱. بوم گرافیکی واقعی و برچسب‌دار مایندمپ با اتصال بزیه بین هسته، تمام شاخه‌ها و ریزشاخه‌ها
        InteractiveLabeledMindMapCanvas(
            rootTitle = blueprint.rootTitle,
            rootSubtitle = blueprint.rootSubtitle,
            branches = branches,
            selectedBranchIndex = selectedBranchIndex,
            showLeavesOnGraph = showLeavesOnGraph,
            onToggleLeavesOnGraph = { showLeavesOnGraph = !showLeavesOnGraph },
            onSelectBranch = onSelectBranch
        )

        // ۲. جعبه جست‌وجو در شاخه‌ها و نکات مایندمپ
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "جست‌وجو",
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "پاک کردن جست‌وجو",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            placeholder = {
                Text(
                    text = BidiFormatter.formatMixedPersianText(
                        "جست‌وجو در ${intToPersianDigits(blueprint.completeness.totalLeaves)} نکته، فرمول، واژه و شاخه..."
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mindmap_search_field")
        )

        // ۳. نوار کنترل درخت کامل شاخه‌ها + چیپ‌های پرش سریع
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = BidiFormatter.formatMixedPersianText(
                    "🌳 درخت کامل شاخه‌ها و زیرشاخه‌ها (${intToPersianDigits(filteredBranches.size)} شاخه):"
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(9.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .clickable { onToggleShowAll() }
                    .testTag("toggle_all_mindmap_branches")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (showAllBranchesExpanded) Icons.Default.UnfoldLess else Icons.Default.UnfoldMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (showAllBranchesExpanded) "فقط شاخهٔ انتخابی" else "نمایش همهٔ شاخه‌ها",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // چیپ‌های رنگی تمام شاخه‌ها (بدون بریدن شدید عنوان)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            branches.forEachIndexed { idx, branch ->
                val bColor = Color(branch.colorHex)
                val isSelected = idx == selectedBranchIndex
                Surface(
                    color = if (isSelected) bColor else bColor.copy(alpha = 0.11f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = bColor.copy(alpha = if (isSelected) 1f else 0.45f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectBranch(idx) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color.White else bColor)
                        )
                        Text(
                            text = BidiFormatter.formatMixedPersianText(
                                "${branch.badge}: ${branch.title} (${intToPersianDigits(branch.leaves.size)})"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.White else bColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // ۴. رندر کارت‌های درختی کامل
        val branchesToRender = if (showAllBranchesExpanded || searchQuery.isNotBlank()) {
            filteredBranches
        } else {
            listOf(selectedBranchIndex to branches[selectedBranchIndex])
        }

        if (branchesToRender.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "موردی مطابق جست‌وجوی شما در این درس پیدا نشد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            branchesToRender.forEach { (idx, branch) ->
                MindMapBranchTreeCard(
                    branch = branch,
                    isHighlighted = idx == selectedBranchIndex,
                    onClick = { onSelectBranch(idx) }
                )
            }
        }
    }
}

/**
 * بوم گرافیکی واقعی و برچسب‌دار مایندمپ:
 * - هستهٔ مرکزی درس در مرکز گراف
 * - شاخه‌های رنگی با خطوط منحنی بزیه و نقاط اتصال واقعی در دو سمت چپ و راست
 * - تمامی گره‌ها دارای برچسب متنی خوانا، شماره شاخه، تعداد زیرشاخه و ریزگره‌های متصل هستند (بدون دایره‌های خالی!)
 * - قابلیت زوم (+ / -) و اسکرول افقی بدون هم‌پوشانی متن‌ها
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveLabeledMindMapCanvas(
    rootTitle: String,
    rootSubtitle: String,
    branches: List<MindMapBranchNode>,
    selectedBranchIndex: Int,
    showLeavesOnGraph: Boolean,
    onToggleLeavesOnGraph: () -> Unit,
    onSelectBranch: (Int) -> Unit
) {
    var boardZoom by remember { mutableFloatStateOf(1.0f) }
    var boardCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var hubCenter by remember { mutableStateOf<Offset?>(null) }
    val branchNodeCenters = remember(branches.size) { mutableStateMapOf<Int, Offset>() }

    // تقسیم متوازن شاخه‌ها به راست (۰، ۲، ۴...) و چپ (۱، ۳، ۵...) حول هستهٔ مرکزی
    val rightIndexedBranches = remember(branches) {
        branches.mapIndexed { i, b -> i to b }.filter { it.first % 2 == 0 }
    }
    val leftIndexedBranches = remember(branches) {
        branches.mapIndexed { i, b -> i to b }.filter { it.first % 2 == 1 }
    }

    val selectedBranch = branches.getOrNull(selectedBranchIndex) ?: branches.first()
    val selectedColor = Color(selectedBranch.colorHex)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0F172A),
        border = BorderStroke(
            1.2.dp,
            Brush.linearGradient(
                listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFF34D399))
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("interactive_labeled_mindmap_canvas")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // نوار ابزار گرافیکی بوم (کنترل زوم + نمایش ریزشاخه‌ها روی نقشه)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = BidiFormatter.formatMixedPersianText("🗺️ نقشهٔ ذهنی گرافیکی تمام شاخه‌ها"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF38BDF8),
                    modifier = Modifier.weight(1f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (showLeavesOnGraph) Color(0xFF38BDF8).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (showLeavesOnGraph) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleLeavesOnGraph() }
                    ) {
                        Text(
                            text = if (showLeavesOnGraph) "ریزشاخه: روشن" else "ریزشاخه: خاموش",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { boardZoom = (boardZoom - 0.15f).coerceAtLeast(0.85f) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomOut,
                            contentDescription = "کوچک‌نمایی",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(16.dp)
                        )
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { boardZoom = (boardZoom + 0.15f).coerceAtMost(1.35f) }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = "بزرگ‌نمایی",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(16.dp)
                        )
                    }
                    if (boardZoom != 1.0f) {
                        Surface(
                            color = Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { boardZoom = 1.0f }
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "بازنشانی زوم",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(4.dp)
                                    .size(16.dp)
                            )
                        }
                    }
                }
            }

            // بوم گرافیکی با اسکرول افقی برای خوانایی کامل گره‌ها در هر صفحه
            val canvasWidthDp = (640f * boardZoom).dp
            val nodeWidthDp = (190f * boardZoom).dp
            val hubWidthDp = (176f * boardZoom).dp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0B1120))
                    .horizontalScroll(rememberScrollState())
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(min = canvasWidthDp)
                        .padding(horizontal = 14.dp, vertical = 16.dp)
                        .onGloballyPositioned { coords ->
                            boardCoordinates = coords
                        }
                ) {
                    // ۱. لایه رسم خطوط منحنی بزیه رنگی بین هسته مرکزی و تک‌تک گره‌های برچسب‌دار
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val center = hubCenter ?: Offset(size.width / 2f, size.height / 2f)
                        // شبکه نقطه‌ای ظریف پس‌زمینه نقشه
                        val step = 44f
                        var gx = 20f
                        while (gx < size.width) {
                            var gy = 20f
                            while (gy < size.height) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.05f),
                                    radius = 2f,
                                    center = Offset(gx, gy)
                                )
                                gy += step
                            }
                            gx += step
                        }

                        branches.forEachIndexed { idx, branch ->
                            val target = branchNodeCenters[idx] ?: return@forEachIndexed
                            val bCol = Color(branch.colorHex)
                            val isSel = idx == selectedBranchIndex
                            val ctrl1 = Offset(
                                x = center.x + (target.x - center.x) * 0.45f,
                                y = center.y
                            )
                            val ctrl2 = Offset(
                                x = center.x + (target.x - center.x) * 0.55f,
                                y = target.y
                            )
                            val armPath = Path().apply {
                                moveTo(center.x, center.y)
                                cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, target.x, target.y)
                            }
                            if (isSel) {
                                drawPath(
                                    path = armPath,
                                    color = bCol.copy(alpha = 0.28f),
                                    style = Stroke(width = 16f, cap = StrokeCap.Round)
                                )
                            }
                            drawPath(
                                path = armPath,
                                color = bCol.copy(alpha = if (isSel) 0.98f else 0.58f),
                                style = Stroke(width = if (isSel) 6.5f else 3.5f, cap = StrokeCap.Round)
                            )
                            drawCircle(
                                color = bCol,
                                radius = if (isSel) 8f else 5f,
                                center = target
                            )
                        }
                    }

                    // ۲. لایه چیدمان گره‌های برچسب‌دار (راست - هسته مرکزی - چپ)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // ستون اول: شاخه‌های ۰، ۲، ۴، ...
                        Column(
                            modifier = Modifier.width(nodeWidthDp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            rightIndexedBranches.forEach { (idx, branch) ->
                                GraphBranchPillNode(
                                    branch = branch,
                                    isSelected = idx == selectedBranchIndex,
                                    showMiniLeaves = showLeavesOnGraph,
                                    onPositioned = { nodeCoords ->
                                        val parent = boardCoordinates
                                        if (parent != null && parent.isAttached && nodeCoords.isAttached) {
                                            branchNodeCenters[idx] = parent.localPositionOf(
                                                nodeCoords,
                                                Offset(nodeCoords.size.width / 2f, nodeCoords.size.height / 2f)
                                            )
                                        }
                                    },
                                    onClick = { onSelectBranch(idx) }
                                )
                            }
                        }

                        // ستون وسط: هسته مرکزی درس
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF1E293B),
                            border = BorderStroke(
                                2.dp,
                                Brush.linearGradient(
                                    listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFF34D399))
                                )
                            ),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .width(hubWidthDp)
                                .onGloballyPositioned { nodeCoords ->
                                    val parent = boardCoordinates
                                    if (parent != null && parent.isAttached && nodeCoords.isAttached) {
                                        hubCenter = parent.localPositionOf(
                                            nodeCoords,
                                            Offset(nodeCoords.size.width / 2f, nodeCoords.size.height / 2f)
                                        )
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Surface(
                                    color = Color(0xFF38BDF8).copy(alpha = 0.20f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "🎯 هستهٔ مرکزی درس",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF38BDF8),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(rootTitle),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                if (rootSubtitle.isNotBlank()) {
                                    Text(
                                        text = BidiFormatter.formatMixedPersianText(rootSubtitle),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFCBD5E1),
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    color = Color(0xFF059669).copy(alpha = 0.24f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${intToPersianDigits(branches.size)} شاخه • ${intToPersianDigits(branches.sumOf { it.leaves.size })} گره",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF6EE7B7),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        // ستون سوم: شاخه‌های ۱، ۳، ۵، ...
                        Column(
                            modifier = Modifier.width(nodeWidthDp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            leftIndexedBranches.forEach { (idx, branch) ->
                                GraphBranchPillNode(
                                    branch = branch,
                                    isSelected = idx == selectedBranchIndex,
                                    showMiniLeaves = showLeavesOnGraph,
                                    onPositioned = { nodeCoords ->
                                        val parent = boardCoordinates
                                        if (parent != null && parent.isAttached && nodeCoords.isAttached) {
                                            branchNodeCenters[idx] = parent.localPositionOf(
                                                nodeCoords,
                                                Offset(nodeCoords.size.width / 2f, nodeCoords.size.height / 2f)
                                            )
                                        }
                                    },
                                    onClick = { onSelectBranch(idx) }
                                )
                            }
                        }
                    }
                }
            }

            // ۳. پنل زیرشاخه‌های شاخهٔ انتخاب‌شده مستقیماً زیر نقشه گرافیکی (واضح و قابل‌لمس)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = selectedColor.copy(alpha = 0.16f),
                border = BorderStroke(1.2.dp, selectedColor.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = BidiFormatter.formatMixedPersianText(
                                "✨ گره فعال: ${selectedBranch.badge} — ${selectedBranch.title}"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${intToPersianDigits(selectedBranch.leaves.size)} زیرگره",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBAE6FD)
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedBranch.leaves.forEach { leaf ->
                            Surface(
                                color = Color(0xFF1E293B),
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(1.dp, selectedColor.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText("• ${leaf.label}: ${leaf.detail.take(65)}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF1F5F9),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GraphBranchPillNode(
    branch: MindMapBranchNode,
    isSelected: Boolean,
    showMiniLeaves: Boolean,
    onPositioned: (LayoutCoordinates) -> Unit,
    onClick: () -> Unit
) {
    val bColor = Color(branch.colorHex)
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = if (isSelected) bColor.copy(alpha = 0.30f) else Color(0xFF1E293B),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.2.dp,
            color = if (isSelected) bColor else bColor.copy(alpha = 0.65f)
        ),
        shadowElevation = if (isSelected) 5.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned(onPositioned)
            .clip(RoundedCornerShape(13.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = bColor,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = BidiFormatter.formatMixedPersianText(branch.badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = "${intToPersianDigits(branch.leaves.size)} نکته",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFCBD5E1)
                )
            }
            Text(
                text = BidiFormatter.formatMixedPersianText(branch.title),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (showMiniLeaves && branch.leaves.isNotEmpty()) {
                HorizontalDivider(color = bColor.copy(alpha = 0.35f))
                val previewLeaves = if (isSelected) branch.leaves.take(3) else branch.leaves.take(2)
                previewLeaves.forEach { leaf ->
                    Text(
                        text = BidiFormatter.formatMixedPersianText("↳ ${leaf.label}: ${leaf.detail.take(42)}"),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = Color(0xFFE2E8F0),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MindMapBranchTreeCard(
    branch: MindMapBranchNode,
    isHighlighted: Boolean,
    onClick: () -> Unit
) {
    val branchColor = Color(branch.colorHex)
    val scale by animateFloatAsState(
        targetValue = if (isHighlighted) 1.0f else 0.99f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "branch_scale"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = branchColor.copy(alpha = if (isHighlighted) 0.11f else 0.06f),
        border = BorderStroke(
            width = if (isHighlighted) 1.8.dp else 1.dp,
            color = branchColor.copy(alpha = if (isHighlighted) 0.85f else 0.38f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = branchColor,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = BidiFormatter.formatMixedPersianText(branch.badge),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = BidiFormatter.formatMixedPersianText(branch.title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = branchColor,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "${intToPersianDigits(branch.leaves.size)} زیرشاخه",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = branchColor
                )
            }

            if (branch.summaryCode.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, branchColor.copy(alpha = 0.32f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BiDiText(
                        text = "🔑 کد عصاره شاخه: ${branch.summaryCode}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(9.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                branch.leaves.forEachIndexed { leafIdx, leaf ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(16.dp)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val midX = size.width * 0.35f
                                val midY = size.height * 0.5f
                                val endY = if (leafIdx == branch.leaves.lastIndex) midY else size.height
                                drawLine(
                                    color = branchColor.copy(alpha = 0.65f),
                                    start = Offset(midX, 0f),
                                    end = Offset(midX, endY),
                                    strokeWidth = 4f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = branchColor.copy(alpha = 0.65f),
                                    start = Offset(midX, midY),
                                    end = Offset(size.width, midY),
                                    strokeWidth = 4f,
                                    cap = StrokeCap.Round
                                )
                                drawCircle(
                                    color = branchColor,
                                    radius = 5f,
                                    center = Offset(midX, midY)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(11.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, branchColor.copy(alpha = 0.28f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = BidiFormatter.formatMixedPersianText(leaf.label),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = branchColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        color = branchColor.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = BidiFormatter.formatMixedPersianText(leaf.tag),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = branchColor,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                BiDiText(
                                    text = leaf.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorfulCodingVaultSection(
    blueprint: LessonMindMapAndCodingBlueprint
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // ۱. کارت سرواژه‌های رمزی اختصاصی همین درس (Acronyms)
        if (blueprint.acronyms.isNotEmpty()) {
            Text(
                text = "🔤 کدهای سرواژه‌ای اختصاصی این درس:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF7C3AED)
            )
            blueprint.acronyms.forEach { ac ->
                AcronymCodingCard(acronym = ac)
            }
        }

        // ۲. ترازوهای تفکیک (با هم قاطی نکن!)
        if (blueprint.contrastPairs.isNotEmpty()) {
            Text(
                text = "⚖️ ترازوی تفکیک مفاهیم دوقلو (با هم قاطی نکن!):",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFE11D48)
            )
            blueprint.contrastPairs.forEach { contrast ->
                ContrastCodingCard(contrast = contrast)
            }
        }

        // ۳. زنجیره کدینگ کلیدواژه‌های کل درس
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF7C3AED).copy(alpha = 0.10f),
            border = BorderStroke(1.5.dp, Color(0xFF7C3AED).copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = Color(0xFF7C3AED),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "🔐 زنجیرهٔ ذهنی درس",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = BidiFormatter.formatMixedPersianText(blueprint.masterCodingTitle),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF7C3AED),
                        modifier = Modifier.weight(1f)
                    )
                }
                BiDiText(
                    text = blueprint.keywordChainCode,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // ۴. رمز طلایی مبحث و الگوریتم ۵ ثانیه‌ای + بانک کدینگ کتاب
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFD97706).copy(alpha = 0.10f),
            border = BorderStroke(1.2.dp, Color(0xFFD97706).copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "⚡ کد رمزی و الگوریتم ۵ ثانیه‌ای حل تست و نهایی:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFB45309)
                )
                BiDiText(
                    text = blueprint.masterMnemonicCode,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (blueprint.fiveSecondAlgorithm.isNotEmpty()) {
                    HorizontalDivider(color = Color(0xFFD97706).copy(alpha = 0.25f))
                    blueprint.fiveSecondAlgorithm.forEach { stepLine ->
                        BiDiText(
                            text = stepLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (blueprint.exampleShortcut.isNotBlank()) {
                    Surface(
                        color = Color(0xFF059669).copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BiDiText(
                            text = "🎯 مثال ۳ ثانیه‌ای: ${blueprint.exampleShortcut}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF065F46),
                            modifier = Modifier.padding(9.dp)
                        )
                    }
                }
            }
        }

        if (blueprint.matchedBookMnemonics.isNotEmpty()) {
            Text(
                text = "💎 رمزهای مرجع منطبق با مبحث از بانک کدینگ:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0891B2)
            )
            blueprint.matchedBookMnemonics.forEach { mn ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0891B2).copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color(0xFF0891B2).copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = Color(0xFF0891B2), shape = RoundedCornerShape(7.dp)) {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(mn.acronymCode),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = BidiFormatter.formatMixedPersianText(mn.topicTitle),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0E7490),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        BiDiText(
                            text = mn.decodedMeaning,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        BiDiText(
                            text = "⚡ کاربرد فوری در تست: ${mn.instantTestApplication}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF065F46)
                        )
                    }
                }
            }
        }

        // ۵. کارت‌های کدینگ کامل تک‌تک گام‌های درس
        Text(
            text = BidiFormatter.formatMixedPersianText(
                "🧩 کدینگ کامل تمام گام‌های درس (${intToPersianDigits(blueprint.stepCodings.size)} گام):"
            ),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        blueprint.stepCodings.forEach { card ->
            StepCodingItemCard(card = card)
        }

        // ۶. کدینگ فرمول‌ها و کلیدهای طلایی
        if (blueprint.formulaCodings.isNotEmpty()) {
            Text(
                text = BidiFormatter.formatMixedPersianText(
                    "📐 کدینگ فرمول‌ها و کلیدهای طلایی (${intToPersianDigits(blueprint.formulaCodings.size)} مورد):"
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFD97706)
            )
            blueprint.formulaCodings.forEach { fc ->
                FormulaCodingCard(fc = fc)
            }
        }

        // ۷. کدینگ مثال‌های حل‌شده
        if (blueprint.exampleCodings.isNotEmpty()) {
            Text(
                text = BidiFormatter.formatMixedPersianText(
                    "🧪 کدینگ و میانبر مثال‌های حل‌شده (${intToPersianDigits(blueprint.exampleCodings.size)} مثال):"
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF059669)
            )
            blueprint.exampleCodings.forEach { ex ->
                ExampleCodingCard(ex = ex)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AcronymCodingCard(acronym: LessonAcronymCode) {
    val cColor = Color(acronym.colorHex)
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = cColor.copy(alpha = 0.08f),
        border = BorderStroke(1.3.dp, cColor.copy(alpha = 0.48f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(color = cColor, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = BidiFormatter.formatMixedPersianText(acronym.acronym),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = BidiFormatter.formatMixedPersianText(acronym.badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = cColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = BidiFormatter.formatMixedPersianText(acronym.title),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                acronym.items.forEach { (letter, word) ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, cColor.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Surface(color = cColor.copy(alpha = 0.16f), shape = CircleShape) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = cColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = BidiFormatter.formatMixedPersianText(word),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContrastCodingCard(contrast: LessonContrastCode) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, Color(0xFFE11D48).copy(alpha = 0.42f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Surface(color = Color(0xFFE11D48), shape = RoundedCornerShape(7.dp)) {
                Text(
                    text = BidiFormatter.formatMixedPersianText("⚖️ ${contrast.badge}"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = Color(0xFF2563EB).copy(alpha = 0.10f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF2563EB).copy(alpha = 0.32f)),
                    modifier = Modifier.weight(1f)
                ) {
                    BiDiText(
                        text = contrast.leftConcept,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A),
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Surface(
                    color = Color(0xFFE11D48).copy(alpha = 0.10f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFE11D48).copy(alpha = 0.32f)),
                    modifier = Modifier.weight(1f)
                ) {
                    BiDiText(
                        text = contrast.rightConcept,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF881337),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepCodingItemCard(card: LessonStepCodingCard) {
    val cColor = Color(card.colorHex)
    var showAllStepRules by remember(card.stepIndex, card.stepTitle) { mutableStateOf(card.extraRules.size <= 4) }

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = cColor.copy(alpha = 0.08f),
        border = BorderStroke(1.2.dp, cColor.copy(alpha = 0.42f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = cColor,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = BidiFormatter.formatMixedPersianText(card.codeBadge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = BidiFormatter.formatMixedPersianText(card.stepTitle),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = cColor,
                    modifier = Modifier.weight(1f)
                )
            }

            // رمز حافظه گام
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, cColor.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                BiDiText(
                    text = "🔑 کد حافظه: ${card.memoryCode}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(9.dp)
                )
            }

            // حکم کلیدی گام
            if (card.coreRule.isNotBlank() && card.coreRule != card.memoryCode) {
                BiDiText(
                    text = "📌 حکم کلیدی: ${card.coreRule}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // سرواژه یا ترازوی تفکیک اختصاصی گام
            card.stepAcronym?.let { ac ->
                Surface(
                    color = Color(0xFF7C3AED).copy(alpha = 0.11f),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BiDiText(
                        text = "🔤 سرواژه «${ac.acronym}»: ${ac.items.joinToString(" | ") { "${it.first}=${it.second}" }}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5B21B6),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            card.stepContrast?.let { ct ->
                Surface(
                    color = Color(0xFFE11D48).copy(alpha = 0.10f),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BiDiText(
                        text = "⚖️ تفکیک: ${ct.leftConcept} ⚖️ ${ct.rightConcept}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF9F1239),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            // تمام نکات استخراج‌شده گام + ردیف‌های جدول شماتیک
            if (card.extraRules.size > 1 || card.visualTableHints.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showAllStepRules = !showAllStepRules }
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = BidiFormatter.formatMixedPersianText(
                            "📋 همهٔ قواعد و جدول این گام (${intToPersianDigits(card.extraRules.size + card.visualTableHints.size)} مورد)"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = cColor
                    )
                    Icon(
                        imageVector = if (showAllStepRules) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = cColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(visible = showAllStepRules) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        card.extraRules.forEachIndexed { idx, rule ->
                            BiDiText(
                                text = "• ${intToPersianDigits(idx + 1)}) $rule",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        card.visualTableHints.forEach { hint ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, cColor.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                BiDiText(
                                    text = "🗂️ $hint",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormulaCodingCard(fc: LessonFormulaCoding) {
    val col = Color(fc.colorHex)
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = col.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, col.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(color = col, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = BidiFormatter.formatMixedPersianText(fc.badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = BidiFormatter.formatMixedPersianText(fc.trigger),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = col,
                    modifier = Modifier.weight(1f)
                )
            }
            if (fc.formulaOrKey != fc.trigger) {
                BiDiText(
                    text = fc.formulaOrKey,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ExampleCodingCard(ex: LessonExampleCoding) {
    val col = Color(ex.colorHex)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = col.copy(alpha = 0.07f),
        border = BorderStroke(1.dp, col.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = BidiFormatter.formatMixedPersianText("📝 مثال ${intToPersianDigits(ex.index)}: ${ex.questionClue}"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = col
            )
            BiDiText(
                text = "⚡ میانبر حل: ${ex.solutionShortcut}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (ex.trapAlert.isNotBlank()) {
                BiDiText(
                    text = "⚠️ دام طراح: ${ex.trapAlert}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB91C1C)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReflexSeeAndPickRadarSection(
    blueprint: LessonMindMapAndCodingBlueprint
) {
    var selectedCategory by rememberSaveable(blueprint.lessonId) { mutableStateOf("همه") }
    var selfTestMode by rememberSaveable(blueprint.lessonId) { mutableStateOf(false) }
    val revealedIndices = remember(blueprint.lessonId) { mutableStateMapOf<Int, Boolean>() }

    val categories = remember(blueprint.reflexPairs) {
        listOf("همه") + blueprint.reflexPairs.map { it.category }.distinct()
    }
    val visiblePairs = remember(blueprint.reflexPairs, selectedCategory) {
        if (selectedCategory == "همه") {
            blueprint.reflexPairs
        } else {
            blueprint.reflexPairs.filter { it.category == selectedCategory }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF059669).copy(alpha = 0.12f),
            border = BorderStroke(1.dp, Color(0xFF059669).copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BiDiText(
                    text = "⚡ تکنیک «دیدن = زدن» در ۵ ثانیه (${intToPersianDigits(blueprint.reflexPairs.size)} جفت کلیدواژه و حکم): به محض دیدن نشانگر اول در سؤال، حکم دوم را شلیک کن!",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF065F46)
                )
                Surface(
                    color = if (selfTestMode) Color(0xFF059669) else MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(9.dp),
                    border = BorderStroke(1.dp, Color(0xFF059669).copy(alpha = 0.5f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .clickable {
                            selfTestMode = !selfTestMode
                            revealedIndices.clear()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (selfTestMode) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = if (selfTestMode) Color.White else Color(0xFF065F46),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (selfTestMode) "حالت خودآزمایی فعال است (روی هر کارت بزن تا جواب باز شود)" else "فعالسازی حالت خودآزمایی (مخفی کردن پاسخ‌ها)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selfTestMode) Color.White else Color(0xFF065F46)
                        )
                    }
                }
            }
        }

        // فیلتر دسته‌بندی رادار
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                val isSel = cat == selectedCategory
                val count = if (cat == "همه") blueprint.reflexPairs.size else blueprint.reflexPairs.count { it.category == cat }
                FilterChip(
                    selected = isSel,
                    onClick = { selectedCategory = cat },
                    label = {
                        Text(
                            text = BidiFormatter.formatMixedPersianText("$cat (${intToPersianDigits(count)})"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    shape = RoundedCornerShape(9.dp)
                )
            }
        }

        visiblePairs.forEachIndexed { idx, pair ->
            val pColor = Color(pair.colorHex)
            val isAnswerVisible = !selfTestMode || (revealedIndices[idx] == true)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, pColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = selfTestMode) {
                        revealedIndices[idx] = !(revealedIndices[idx] ?: false)
                    }
            ) {
                Column(
                    modifier = Modifier.padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(color = pColor, shape = RoundedCornerShape(7.dp)) {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(pair.badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = BidiFormatter.formatMixedPersianText(pair.category),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = pColor
                            )
                        }
                        if (selfTestMode) {
                            Text(
                                text = if (isAnswerVisible) "پنهان کردن" else "مشاهده پاسخ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF059669)
                            )
                        }
                    }

                    Surface(
                        color = pColor.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BiDiText(
                            text = "👀 اگر در سؤال دیدی: ${pair.whenYouSee}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    AnimatedVisibility(visible = isAnswerVisible) {
                        Surface(
                            color = Color(0xFF059669).copy(alpha = 0.11f),
                            shape = RoundedCornerShape(9.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            BiDiText(
                                text = "✅ فوراً بزن: ${pair.immediatelyPick}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF065F46),
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * اطلس جامع و جست‌وجوپذیر مایندمپ رنگی و کدینگ تمامی ۲۷ عنوان درسی و تک‌تک ۲,۶۱۳ درس‌نامه
 * با فیلتر کتاب/فصل، جست‌وجو و جابه‌جایی سریع میان درس‌ها.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AllSubjectsMindMapAndCodingExplorerCard(
    modifier: Modifier = Modifier
) {
    val subjects = remember { SubjectCatalog.subjects }
    val allLessons = remember { FlashcardAndQuizBank.allLessons }
    var selectedSubjectId by rememberSaveable { mutableStateOf(subjects.firstOrNull()?.id ?: "fonoon") }
    var selectedChapterFilter by rememberSaveable(selectedSubjectId) { mutableStateOf("همه") }
    var lessonSearchQuery by rememberSaveable(selectedSubjectId) { mutableStateOf("") }

    val subjectLessons = remember(selectedSubjectId, allLessons) {
        allLessons.filter { it.normalizedSubjectId() == selectedSubjectId }
    }

    val chapterBuckets = remember(subjectLessons) {
        val groups = subjectLessons.map { l ->
            l.chapterTitle.ifBlank { l.bookTitle }.ifBlank { "سایر مباحث" }
        }.distinct()
        listOf("همه") + groups
    }

    val filteredLessons = remember(subjectLessons, selectedChapterFilter, lessonSearchQuery) {
        val q = lessonSearchQuery.trim()
        subjectLessons.filter { l ->
            val groupName = l.chapterTitle.ifBlank { l.bookTitle }.ifBlank { "سایر مباحث" }
            val matchesGroup = selectedChapterFilter == "همه" || groupName == selectedChapterFilter
            val matchesQuery = q.isEmpty() ||
                l.title.contains(q, ignoreCase = true) ||
                l.chapterTitle.contains(q, ignoreCase = true) ||
                l.bookTitle.contains(q, ignoreCase = true)
            matchesGroup && matchesQuery
        }
    }

    var selectedLessonIndex by rememberSaveable(selectedSubjectId, selectedChapterFilter, lessonSearchQuery) {
        mutableIntStateOf(0)
    }
    val safeIndex = selectedLessonIndex.coerceIn(0, (filteredLessons.size - 1).coerceAtLeast(0))
    val currentLesson = filteredLessons.getOrNull(safeIndex)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .testTag("all_subjects_mindmap_coding_explorer"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "اطلس مایندمپ و کدینگ",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🌈 اطلس جامع مایندمپ‌های رنگی و کدینگ تک‌تک دروس",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = BidiFormatter.formatMixedPersianText(
                                "پوشش ۱۰۰٪ هر ${intToPersianDigits(subjects.size)} عنوان درسی و تمام ${intToPersianDigits(allLessons.size)} درس‌نامه کتاب"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // ۱. نوار انتخاب از بین تمامی ۲۷ عنوان درسی با تعداد دقیق درس
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjects.forEachIndexed { idx, subj ->
                        val isSel = subj.id == selectedSubjectId
                        val subCount = remember(subj.id, allLessons) {
                            allLessons.count { it.normalizedSubjectId() == subj.id }
                        }
                        val col = Color(
                            UniversalLessonMindMapAndCodingEngine.branchColorPalette[
                                idx % UniversalLessonMindMapAndCodingEngine.branchColorPalette.size
                            ]
                        )
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                selectedSubjectId = subj.id
                                selectedChapterFilter = "همه"
                                lessonSearchQuery = ""
                                selectedLessonIndex = 0
                            },
                            label = {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(
                                        "${subj.shortTitle} (${intToPersianDigits(subCount)})"
                                    ),
                                    fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = col,
                                selectedLabelColor = Color.White,
                                containerColor = col.copy(alpha = 0.08f),
                                labelColor = col
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                // ۲. جست‌وجو + فیلتر فصل/کتاب برای دسترسی سریع حتی در کتاب‌های ۳۰۰ درسی
                if (subjectLessons.size > 6) {
                    OutlinedTextField(
                        value = lessonSearchQuery,
                        onValueChange = {
                            lessonSearchQuery = it
                            selectedLessonIndex = 0
                        },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "جست‌وجوی درس",
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (lessonSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { lessonSearchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "پاک کردن",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = BidiFormatter.formatMixedPersianText(
                                    "جست‌وجو در ${intToPersianDigits(subjectLessons.size)} درسِ این کتاب..."
                                ),
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (chapterBuckets.size > 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        chapterBuckets.forEach { bucket ->
                            val isSel = bucket == selectedChapterFilter
                            Surface(
                                color = if (isSel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable {
                                        selectedChapterFilter = bucket
                                        selectedLessonIndex = 0
                                    }
                            ) {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(bucket),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isSel) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // ۳. ناوبری قبلی/بعدی + نوار انتخاب درس با عنوان کامل
                if (filteredLessons.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = BidiFormatter.formatMixedPersianText(
                                "📚 درس ${intToPersianDigits(safeIndex + 1)} از ${intToPersianDigits(filteredLessons.size)}"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = safeIndex > 0) {
                                        selectedLessonIndex = (safeIndex - 1).coerceAtLeast(0)
                                    }
                            ) {
                                Text(
                                    text = "◀ درس قبل",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (safeIndex > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = safeIndex < filteredLessons.lastIndex) {
                                        selectedLessonIndex = (safeIndex + 1).coerceAtMost(filteredLessons.lastIndex)
                                    }
                            ) {
                                Text(
                                    text = "درس بعد ▶",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (safeIndex < filteredLessons.lastIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredLessons.forEachIndexed { idx, l ->
                            val isSel = idx == safeIndex
                            Surface(
                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(9.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .clickable { selectedLessonIndex = idx }
                            ) {
                                Text(
                                    text = BidiFormatter.formatMixedPersianText(
                                        "${intToPersianDigits(idx + 1)}. ${l.title}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // ۴. نمایش استودیوی کامل مایندمپ و کدینگ درس انتخاب‌شده
                if (currentLesson != null) {
                    LessonColorMindMapAndCodingSuite(
                        lesson = currentLesson,
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
