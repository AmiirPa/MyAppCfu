package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.LessonMindMapAndCodingBlueprint
import com.example.data.curriculum.LessonStepCodingCard
import com.example.data.curriculum.MindMapBranchNode
import com.example.data.curriculum.ReflexCodingPair
import com.example.data.curriculum.SubjectCatalog
import com.example.data.curriculum.UniversalLessonMindMapAndCodingEngine
import com.example.data.curriculum.ZeroLesson
import com.example.data.curriculum.intToPersianDigits
import com.example.data.curriculum.normalizedSubjectId
import kotlin.math.cos
import kotlin.math.sin

/**
 * کارت جامع «مایندمپ رنگی تعاملی + کدینگ و رمزهای حافظه + رادار ۵ ثانیه‌ای دیدن=زدن»
 * که برای تک‌تک دروس برنامه به‌صورت اختصاصی تولید و نمایش داده می‌شود.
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
    // 0 = مایندمپ رنگی شاخه‌ای | 1 = کدینگ و رمزهای درس | 2 = رادار ۵ ثانیه‌ای دیدن=زدن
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
                        Color(0xFF2563EB).copy(alpha = 0.6f),
                        Color(0xFF7C3AED).copy(alpha = 0.6f),
                        Color(0xFF059669).copy(alpha = 0.6f),
                        Color(0xFFD97706).copy(alpha = 0.6f)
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
                // ── هدر رنگی مایندمپ و کدینگ اختصاصی درس ──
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
                                .size(42.dp)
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
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = BidiFormatter.formatMixedPersianText("🧠 مایندمپ رنگی و کدینگ کامل درس"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = BidiFormatter.formatMixedPersianText(
                                    "${intToPersianDigits(blueprint.branches.size)} شاخه رنگی مایندمپ • ${intToPersianDigits(blueprint.stepCodings.size)} کارت کدینگ • ${intToPersianDigits(blueprint.reflexPairs.size)} رادار تستی"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        color = Color(0xFF7C3AED).copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF7C3AED).copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "۱۰۰٪ اختصاصی",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF7C3AED),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }

                // ── نوار تب‌های ۳ حالته: مایندمپ رنگی | کدینگ و رمزها | رادار دیدن=زدن ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val tabs = listOf(
                        Triple(0, "مایندمپ رنگی", Color(0xFF2563EB)),
                        Triple(1, "کدینگ و رمزها", Color(0xFF7C3AED)),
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
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when (idx) {
                                        0 -> Icons.Default.AccountTree
                                        1 -> Icons.Default.Key
                                        else -> Icons.Default.Bolt
                                    },
                                    contentDescription = null,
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

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // ۱. بوم گرافیکی شعاعی مایندمپ (Radial Multi-Color Mind Map Canvas)
        RadialMindMapCanvasCard(
            rootTitle = blueprint.rootTitle,
            rootSubtitle = blueprint.rootSubtitle,
            branches = branches,
            selectedBranchIndex = selectedBranchIndex,
            onSelectBranch = onSelectBranch
        )

        // ۲. نوار انتخاب شاخه‌ها + دکمه باز کردن همه شاخه‌ها یکجا
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🌳 شاخه‌های رنگی مایندمپ این درس:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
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
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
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
                        text = if (showAllBranchesExpanded) "نمای تک‌شاخه" else "نمایش همهٔ شاخه‌ها یکجا",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // چیپ‌های رنگی انتخاب سریع هر شاخه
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
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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
                            text = BidiFormatter.formatMixedPersianText("${branch.badge}: ${branch.title.take(28)}"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.White else bColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // ۳. نمایش کارت‌های درختی شاخه‌ها (همه یکجا یا شاخه انتخابی)
        val branchesToRender = if (showAllBranchesExpanded) {
            branches.mapIndexed { i, b -> i to b }
        } else {
            listOf(selectedBranchIndex to branches[selectedBranchIndex])
        }

        branchesToRender.forEach { (idx, branch) ->
            MindMapBranchTreeCard(
                branchIndex = idx,
                branch = branch,
                isHighlighted = idx == selectedBranchIndex,
                onClick = { onSelectBranch(idx) }
            )
        }
    }
}

@Composable
private fun RadialMindMapCanvasCard(
    rootTitle: String,
    rootSubtitle: String,
    branches: List<MindMapBranchNode>,
    selectedBranchIndex: Int,
    onSelectBranch: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // هسته مرکزی مایندمپ (Central Hub)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1E293B),
                border = BorderStroke(
                    1.5.dp,
                    Brush.horizontalGradient(
                        listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFF34D399))
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "🎯 هستهٔ مرکزی مایندمپ درس",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF38BDF8)
                    )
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
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // بوم گرافیکی شاخه‌های شعاعی متصل با منحنی‌های رنگی بزیه
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp),
                contentAlignment = Alignment.Center
            ) {
                val visibleBranches = branches.take(8)
                val count = visibleBranches.size.coerceAtLeast(1)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rx = (size.width * 0.37f).coerceAtLeast(60f)
                    val ry = (size.height * 0.36f).coerceAtLeast(45f)

                    visibleBranches.forEachIndexed { i, branch ->
                        val angle = -Math.PI / 2.0 + (2.0 * Math.PI * i / count)
                        val nx = (cx + rx * cos(angle)).toFloat()
                        val ny = (cy + ry * sin(angle)).toFloat()
                        val bColor = Color(branch.colorHex)
                        val isSel = i == selectedBranchIndex

                        val path = Path().apply {
                            moveTo(cx, cy)
                            val ctrlX = (cx + nx) / 2f
                            val ctrlY = cy
                            quadraticTo(ctrlX, ctrlY, nx, ny)
                        }
                        drawPath(
                            path = path,
                            color = bColor.copy(alpha = if (isSel) 0.95f else 0.48f),
                            style = Stroke(width = if (isSel) 7f else 4f, cap = StrokeCap.Round)
                        )

                        // هاله و دایره گره شاخه
                        if (isSel) {
                            drawCircle(
                                color = bColor.copy(alpha = 0.25f),
                                radius = 26f,
                                center = Offset(nx, ny)
                            )
                        }
                        drawCircle(
                            color = bColor,
                            radius = if (isSel) 18f else 14f,
                            center = Offset(nx, ny)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = if (isSel) 7f else 5f,
                            center = Offset(nx, ny)
                        )
                    }

                    // دایره مرکز مایندمپ
                    drawCircle(
                        color = Color(0xFF1E293B),
                        radius = 28f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        brush = Brush.linearGradient(
                            listOf(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFF34D399))
                        ),
                        radius = 28f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4f)
                    )
                }

                // برچسب مرکزی
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${intToPersianDigits(branches.size)}\nشاخه",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            lineHeight = 12.sp
                        )
                    }
                }
            }

            // راهنمای رنگ شاخه‌های رسم‌شده روی بوم (قابل کلیک)
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                branches.take(8).forEachIndexed { idx, b ->
                    val col = Color(b.colorHex)
                    val isSel = idx == selectedBranchIndex
                    Surface(
                        color = if (isSel) col else col.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectBranch(idx) }
                    ) {
                        Text(
                            text = BidiFormatter.formatMixedPersianText("${intToPersianDigits(idx + 1)}. ${b.title.take(22)}"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) Color.White else col,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MindMapBranchTreeCard(
    branchIndex: Int,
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
            // سرشاخه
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

            // کد خلاصه شاخه
            if (branch.summaryCode.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, branchColor.copy(alpha = 0.32f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BiDiText(
                        text = "🔑 عصاره شاخه: ${branch.summaryCode}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(9.dp)
                    )
                }
            }

            // زیرشاخه‌ها (برگ‌های درخت) با خط اتصال درختی رنگی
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
                        // خط عمودی و افقی درختی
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

@Composable
private fun ColorfulCodingVaultSection(
    blueprint: LessonMindMapAndCodingBlueprint
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // ۱. کارت زنجیره کدینگ کلیدواژه‌های درس
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF7C3AED).copy(alpha = 0.11f),
            border = BorderStroke(1.5.dp, Color(0xFF7C3AED).copy(alpha = 0.5f)),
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
                            text = "🔐 زنجیره کدینگ درس",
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

        // ۲. کارت رمز طلایی و الگوریتم ۵ ثانیه‌ای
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

        // ۳. کارت‌های کدینگ رنگی تک‌تک گام‌های درس
        Text(
            text = "🧩 کارت‌های کدینگ گام‌به‌گام این درس:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        blueprint.stepCodings.forEach { card ->
            StepCodingItemCard(card = card)
        }
    }
}

@Composable
private fun StepCodingItemCard(card: LessonStepCodingCard) {
    val cColor = Color(card.colorHex)
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = cColor.copy(alpha = 0.08f),
        border = BorderStroke(1.2.dp, cColor.copy(alpha = 0.42f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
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

            // قاعده کلیدی گام
            if (card.coreRule != card.memoryCode) {
                BiDiText(
                    text = "📌 حکم کلیدی: ${card.coreRule}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReflexSeeAndPickRadarSection(
    blueprint: LessonMindMapAndCodingBlueprint
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF059669).copy(alpha = 0.12f),
            border = BorderStroke(1.dp, Color(0xFF059669).copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            BiDiText(
                text = "⚡ تکنیک «دیدن = زدن» در ۵ ثانیه: به محض دیدن کلیدواژهٔ اول در صورت سؤال، بدون اتلاف وقت حکم دوم را در گزینه‌ها انتخاب کن!",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF065F46),
                modifier = Modifier.padding(10.dp)
            )
        }

        blueprint.reflexPairs.forEach { pair ->
            val pColor = Color(pair.colorHex)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, pColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = pColor,
                            shape = RoundedCornerShape(7.dp)
                        ) {
                            Text(
                                text = BidiFormatter.formatMixedPersianText(pair.badge),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "رادار شکار کلیدواژه",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = pColor
                        )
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

/**
 * مرورگر جامع مایندمپ و کدینگ تمامی ۲۱ درس کاتالوگ و تک‌تک درس‌نامه‌های برنامه
 * (قابل استفاده در کارگاه تعاملی و بخش نمودارهای درختی)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AllSubjectsMindMapAndCodingExplorerCard(
    modifier: Modifier = Modifier
) {
    val subjects = remember { SubjectCatalog.subjects }
    val allLessons = remember { FlashcardAndQuizBank.allLessons }
    var selectedSubjectId by rememberSaveable { mutableStateOf(subjects.firstOrNull()?.id ?: "math") }

    val subjectLessons = remember(selectedSubjectId, allLessons) {
        allLessons.filter { it.normalizedSubjectId() == selectedSubjectId }
    }
    var selectedLessonIndex by rememberSaveable(selectedSubjectId) { mutableIntStateOf(0) }
    val currentLesson = subjectLessons.getOrNull(selectedLessonIndex.coerceIn(0, (subjectLessons.size - 1).coerceAtLeast(0)))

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
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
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
                                "پوشش ۱۰۰٪ هر ${intToPersianDigits(subjects.size)} عنوان درسی و تمام ${intToPersianDigits(allLessons.size)} درس‌نامه"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // ۱. نوار انتخاب درس از بین تمامی دروس کاتالوگ
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    subjects.forEachIndexed { idx, subj ->
                        val isSel = subj.id == selectedSubjectId
                        val col = Color(
                            UniversalLessonMindMapAndCodingEngine.branchColorPalette[
                                idx % UniversalLessonMindMapAndCodingEngine.branchColorPalette.size
                            ]
                        )
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                selectedSubjectId = subj.id
                                selectedLessonIndex = 0
                            },
                            label = {
                                Text(
                                    text = subj.shortTitle,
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

                // ۲. نوار انتخاب تک‌تک درس‌نامه‌های آن درس
                if (subjectLessons.isNotEmpty()) {
                    Text(
                        text = BidiFormatter.formatMixedPersianText(
                            "📚 انتخاب درس‌نامه (${intToPersianDigits(subjectLessons.size)} درس موجود در این عنوان):"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        subjectLessons.forEachIndexed { idx, l ->
                            val isSel = idx == selectedLessonIndex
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
                                        "${intToPersianDigits(idx + 1)}. ${l.title.take(34)}"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // ۳. نمایش مایندمپ رنگی و کدینگ درس انتخاب‌شده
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
