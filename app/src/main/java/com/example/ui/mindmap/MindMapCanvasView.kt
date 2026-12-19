package com.example.ui.mindmap

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.mindmap.MindMapBranch
import com.example.data.mindmap.SubjectMindMap
import com.example.ui.calm.CalmCard
import com.example.ui.calm.StatusPill
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text

/**
 * نقشهٔ ذهنی تعاملی با اتصالات منحنی Bezier روی Canvas و گره‌های قابل لمس (حداقل ۴۸dp).
 */
@Composable
fun MindMapInteractiveGraph(
    map: SubjectMindMap,
    selectedBranchId: String,
    onSelectBranch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val mapAccent = readableAccent(Color(map.colorHex))
    val branches = map.branches
    if (branches.isEmpty()) return

    val selectedBranch = branches.firstOrNull { it.id == selectedBranchId } ?: branches.first()
    val mid = (branches.size + 1) / 2
    val startBranches = remember(branches) { branches.subList(0, mid) }
    val endBranches = remember(branches) { branches.subList(mid, branches.size) }

    // ذخیرهٔ مختصات مرکز هر گره برای ترسیم دقیق منحنی‌های Bezier روی Canvas
    val nodeCenters = remember(map.id) { mutableStateMapOf<String, Offset>() }
    val rootCoordsRef = remember(map.id) { arrayOfNulls<LayoutCoordinates>(1) }
    val reusablePath = remember(map.id) { Path() }
    val branchColors = branches.associate { it.id to readableAccent(Color(it.colorHex)) }

    val motionActive = com.example.ui.calm.art.LocalArtMotionActive.current &&
        !com.example.ui.calm.art.reduceMotion()
    val pulseState: androidx.compose.runtime.State<Float> = if (motionActive) {
        val pulseTransition = rememberInfiniteTransition(label = "hub_pulse")
        pulseTransition.animateFloat(
            initialValue = 0.2f,
            targetValue = 0.55f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.32f) }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ردیف نقشهٔ شعاعی با خطوط منحنی Bezier
        CalmCard(
            accentBorder = mapAccent.copy(alpha = 0.30f),
            contentPadding = PaddingValues(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mind_map_canvas_card")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { rootCoordsRef[0] = it }
            ) {
                val isCompact = maxWidth < 340.dp
                // لایهٔ اتصالات منحنی در پس‌زمینه (کاملاً بر اساس size و مختصات واقعی)
                Canvas(modifier = Modifier.matchParentSize()) {
                    val hubCenter = nodeCenters["__hub__"] ?: Offset(size.width / 2f, size.height / 2f)
                    val pulse = pulseState.value
                    val glowRadius = minOf(size.width, size.height) * 0.36f

                    // هالهٔ ملایم دور هستهٔ مرکزی (بدون ساخت Shader/Brush در هر فریم)
                    drawCircle(
                        color = mapAccent.copy(alpha = pulse * 0.14f),
                        radius = glowRadius,
                        center = hubCenter
                    )
                    drawCircle(
                        color = mapAccent.copy(alpha = pulse * 0.18f),
                        radius = glowRadius * 0.62f,
                        center = hubCenter
                    )

                    branches.forEach { branch ->
                        val target = nodeCenters[branch.id] ?: return@forEach
                        val isSelected = branch.id == selectedBranch.id
                        val branchColor = branchColors[branch.id] ?: mapAccent
                        val dx = target.x - hubCenter.x
                        val c1 = Offset(hubCenter.x + dx * 0.50f, hubCenter.y)
                        val c2 = Offset(hubCenter.x + dx * 0.50f, target.y)
                        reusablePath.reset()
                        reusablePath.moveTo(hubCenter.x, hubCenter.y)
                        reusablePath.cubicTo(c1.x, c1.y, c2.x, c2.y, target.x, target.y)
                        drawPath(
                            path = reusablePath,
                            color = if (isSelected) branchColor else branchColor.copy(alpha = 0.28f),
                            style = Stroke(
                                width = if (isSelected) 3.5.dp.toPx() else 1.8.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        )
                        if (isSelected) {
                            drawCircle(
                                color = branchColor.copy(alpha = 0.24f),
                                radius = 7.dp.toPx(),
                                center = target
                            )
                        }
                        drawCircle(
                            color = if (isSelected) branchColor else branchColor.copy(alpha = 0.55f),
                            radius = if (isSelected) 4.dp.toPx() else 2.8.dp.toPx(),
                            center = target
                        )
                    }
                }

                // چیدمان متقارن دو ستون شاخه‌ها حول گرهٔ مرکزی
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 12.dp)
                ) {
                    // ستون راست (در چیدمان RTL)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        startBranches.forEach { branch ->
                            MindMapBranchNode(
                                branch = branch,
                                selected = branch.id == selectedBranch.id,
                                onClick = { onSelectBranch(branch.id) },
                                onPositionedCenter = { coords ->
                                    val root = rootCoordsRef[0]
                                    val pos = if (root != null && coords.isAttached && root.isAttached) {
                                        root.localPositionOf(coords, Offset(coords.size.width / 2f, coords.size.height / 2f))
                                    } else {
                                        coords.positionInParent()
                                    }
                                    if (nodeCenters[branch.id] != pos) nodeCenters[branch.id] = pos
                                }
                            )
                        }
                    }

                    // هستهٔ مرکزی نقشهٔ ذهنی
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = mapAccent,
                        shadowElevation = 4.dp,
                        border = BorderStroke(2.dp, colors.surface),
                        modifier = Modifier
                            .width(if (isCompact) 86.dp else 104.dp)
                            .heightIn(min = 76.dp)
                            .onGloballyPositioned { coords ->
                                val root = rootCoordsRef[0]
                                if (root != null && coords.isAttached && root.isAttached) {
                                    val pos = root.localPositionOf(
                                        coords,
                                        Offset(coords.size.width / 2f, coords.size.height / 2f)
                                    )
                                    if (nodeCenters["__hub__"] != pos) nodeCenters["__hub__"] = pos
                                }
                            }
                            .testTag("mind_map_center_hub")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Hub,
                                contentDescription = "مرکز نقشهٔ ذهنی",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = map.centerLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = map.centerSubLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // ستون چپ (در چیدمان RTL)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        endBranches.forEach { branch ->
                            MindMapBranchNode(
                                branch = branch,
                                selected = branch.id == selectedBranch.id,
                                onClick = { onSelectBranch(branch.id) },
                                onPositionedCenter = { coords ->
                                    val root = rootCoordsRef[0]
                                    val pos = if (root != null && coords.isAttached && root.isAttached) {
                                        root.localPositionOf(coords, Offset(coords.size.width / 2f, coords.size.height / 2f))
                                    } else {
                                        coords.positionInParent()
                                    }
                                    if (nodeCenters[branch.id] != pos) nodeCenters[branch.id] = pos
                                }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "روی هر شاخه بزن تا زیرشاخه‌ها و خلاصهٔ کلیدی همان بخش باز شود.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // نوار سریع جابه‌جایی بین شاخه‌ها
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            branches.forEachIndexed { idx, branch ->
                val bColor = readableAccent(Color(branch.colorHex))
                val isSelected = branch.id == selectedBranch.id
                Surface(
                    onClick = { onSelectBranch(branch.id) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) bColor else colors.surfaceContainerLow,
                    border = BorderStroke(hairline(), if (isSelected) bColor else bColor.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("mind_map_chip_${branch.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = faDigits(idx + 1),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else bColor
                        )
                        Text(
                            text = branch.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else colors.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // جزئیات شاخهٔ انتخاب‌شده
        AnimatedContent(
            targetState = selectedBranch,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "branch_detail_transition"
        ) { branch ->
            val branchColor = readableAccent(Color(branch.colorHex))
            val branchIndex = branches.indexOfFirst { it.id == branch.id }.coerceAtLeast(0)
            CalmCard(
                accentBorder = branchColor.copy(alpha = 0.55f),
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mind_map_selected_branch_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(branchColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = faDigits(branchIndex + 1),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = branch.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Text(
                                text = listOfNotNull(
                                    branch.bookTag.takeIf { it.isNotBlank() },
                                    "${faDigits(branch.leaves.size)} نکتهٔ کلیدی"
                                ).joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall,
                                color = branchColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // خلاصهٔ طلایی شاخه
                    Surface(
                        color = branchColor.copy(alpha = 0.10f),
                        border = BorderStroke(hairline(), branchColor.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = branch.keySummary,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    // برگ‌ها (زیرشاخه‌ها)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        branch.leaves.forEachIndexed { leafIdx, leaf ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.surfaceContainerLow)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(branchColor.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = faDigits(leafIdx + 1),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = branchColor
                                    )
                                }
                                Text(
                                    text = leaf,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface,
                                    modifier = Modifier.weight(1f)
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
private fun MindMapBranchNode(
    branch: MindMapBranch,
    selected: Boolean,
    onClick: () -> Unit,
    onPositionedCenter: (LayoutCoordinates) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val bColor = readableAccent(Color(branch.colorHex))
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) bColor.copy(alpha = 0.16f) else colors.surface,
        border = BorderStroke(if (selected) 1.8.dp else hairline(), if (selected) bColor else bColor.copy(alpha = 0.42f)),
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .onGloballyPositioned(onPositionedCenter)
            .testTag("mind_map_node_${branch.id}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = branch.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = if (selected) bColor else colors.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${faDigits(branch.leaves.size)} نکته",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) bColor else colors.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

/**
 * نمای درختی کامل: همهٔ شاخه‌ها و زیرشاخه‌های درس در یک نگاه برای مرور سریع شب امتحان.
 */
@Composable
fun FullOutlineMindMapView(
    map: SubjectMindMap,
    onOpenBranchInGraph: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val mapAccent = readableAccent(Color(map.colorHex))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // سرگروه ریشه
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = mapAccent.copy(alpha = 0.14f),
            border = BorderStroke(hairline(), mapAccent.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountTree,
                    contentDescription = "نمای درختی کامل",
                    tint = mapAccent,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${map.centerLabel} — ${map.centerSubLabel}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Text(
                        text = "${faDigits(map.branches.size)} شاخه اصلی · ${faDigits(map.branches.sumOf { it.leaves.size })} زیرشاخه در یک نگاه",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        // همهٔ شاخه‌ها با خط راهنمای عمودی
        map.branches.forEachIndexed { idx, branch ->
            val bColor = readableAccent(Color(branch.colorHex))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Column(
                    modifier = Modifier
                        .width(28.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(bColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = faDigits(idx + 1),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    if (idx < map.branches.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .weight(1f)
                                .padding(top = 4.dp)
                                .background(bColor.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                CalmCard(
                    accentBorder = bColor.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenBranchInGraph(branch.id) }
                        .testTag("outline_branch_${branch.id}")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = branch.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onSurface
                                )
                                if (branch.bookTag.isNotBlank()) {
                                    Text(
                                        text = branch.bookTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                            StatusPill(text = "${faDigits(branch.leaves.size)} نکته", color = bColor)
                        }
                        Text(
                            text = branch.keySummary,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = bColor
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            branch.leaves.forEach { leaf ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = bColor.copy(alpha = 0.78f),
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(15.dp)
                                    )
                                    Text(
                                        text = leaf,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun subjectMindMapsFor(subjectId: String): List<com.example.data.mindmap.SubjectMindMap> = when (subjectId) {
    "philosophy" -> listOfNotNull(
        com.example.data.mindmap.MindMapCatalog.mapById("logic"),
        com.example.data.mindmap.MindMapCatalog.mapById("philosophy")
    )
    "fonoon" -> listOfNotNull(
        com.example.data.mindmap.MindMapCatalog.mapById("fonoon"),
        com.example.data.mindmap.MindMapCatalog.mapById("arooz")
    )
    else -> listOfNotNull(com.example.data.mindmap.MindMapCatalog.mapById(subjectId))
}

@Composable
fun SubjectMindMapGroupRows(
    subjectId: String,
    maps: List<com.example.data.mindmap.SubjectMindMap>,
    onOpenMap: (String) -> Unit,
    showLeadingDivider: Boolean = false
) {
    Column(modifier = Modifier.testTag("subject_mind_map_shortcut_$subjectId")) {
        maps.forEachIndexed { idx, map ->
            if (idx > 0 || showLeadingDivider) com.example.ui.calm.GroupDivider()
            val mColor = readableAccent(Color(map.colorHex))
            com.example.ui.calm.GroupRow(
                title = "مایند مپ و کدینگ ${map.shortTitle}",
                subtitle = "نقشهٔ ذهنی و ضرب‌المثل‌های یادگیری",
                icon = Icons.Outlined.Hub,
                tint = mColor,
                trailingText = "${faDigits(map.memoryCodes.size)} کدینگ",
                onClick = { onOpenMap(map.id) },
                modifier = Modifier.testTag("open_subject_mindmap_${map.id}")
            )
        }
    }
}

/**
 * میان‌بر آرام درون صفحهٔ هر درس برای بازکردن فوری مایند مپ و کدینگ‌های ضرب‌المثلی همان درس.
 * برای «فلسفه و منطق» هر دو نقشه (منطق و فلسفه) و برای «فنون» هر دو نقشه (فنون و عروض) نمایش داده می‌شود.
 */
@Composable
fun SubjectMindMapShortcutCard(
    subjectId: String,
    onOpenMap: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val maps = remember(subjectId) { subjectMindMapsFor(subjectId) }
    if (maps.isEmpty()) return
    com.example.ui.calm.GroupCard(modifier = modifier.padding(vertical = 4.dp)) {
        SubjectMindMapGroupRows(subjectId = subjectId, maps = maps, onOpenMap = onOpenMap)
    }
}
