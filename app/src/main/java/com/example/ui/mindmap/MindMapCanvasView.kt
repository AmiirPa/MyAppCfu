package com.example.ui.mindmap

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.mindmap.MindMapBranch
import com.example.data.mindmap.SubjectMindMap
import com.example.ui.calm.CalmCard
import com.example.ui.calm.StatusPill
import com.example.ui.calm.art.Vivid
import com.example.ui.calm.ds.contrastOn
import com.example.ui.calm.ds.hairline
import com.example.ui.calm.faDigits
import com.example.ui.calm.readableAccent
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * نقشهٔ ذهنی گرافیکی تعاملی با بوم شطرنجی نقطه‌ای، اتصالات دقیق از لبهٔ گره به لبهٔ گره،
 * نمایش زندهٔ زیرشاخه‌های شاخهٔ انتخاب‌شده روی بوم، و قابلیت بزرگ‌نمایی / جابه‌جایی روان.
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
    val branchColors = branches.associate { it.id to readableAccent(Color(it.colorHex)) }

    var targetZoom by remember(map.id) { mutableFloatStateOf(0.86f) }
    val zoom by animateFloatAsState(
        targetValue = targetZoom,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "mindmap_zoom"
    )

    val hScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // ابعاد بوم وسیع تا هیچ گره‌ای در صفحهٔ گوشی فشرده یا بریده نشود
    val maxSideBranches = maxOf(startBranches.size, endBranches.size).coerceAtLeast(2)
    val baseBranchWidth = 152.dp
    val baseHubWidth = 132.dp
    val baseColGap = 54.dp
    val baseLeafWidth = 148.dp
    val baseLeafGap = 34.dp
    val previewLeaves = remember(selectedBranch) { selectedBranch.leaves.take(3) }
    val selectedOnStart = startBranches.any { it.id == selectedBranch.id }

    val virtualWidthDp = remember(baseBranchWidth, baseHubWidth, baseColGap, baseLeafWidth, baseLeafGap, zoom) {
        // فضای کافی برای دو ستون شاخه + هستهٔ مرکزی + یک ستون پیش‌نمایش برگ در اطراف
        val core = 24.dp + baseBranchWidth + baseColGap + baseHubWidth + baseColGap + baseBranchWidth + 24.dp
        val withLeafWing = core + baseLeafGap + baseLeafWidth
        (withLeafWing * zoom).coerceAtLeast(320.dp)
    }
    val nodeRects = remember(map.id, selectedBranch.id) { mutableStateMapOf<String, Rect>() }
    val rootCoordsRef = remember(map.id) { arrayOfNulls<LayoutCoordinates>(1) }
    val reusablePath = remember(map.id) { Path() }

    // perf-emulator: static tonal halo keeps the idle mind map canvas at zero continuous redraws.

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CalmCard(
            accentBorder = mapAccent.copy(alpha = 0.34f),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("mind_map_canvas_card")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // نوار کنترل بالای بوم: عنوان + دکمه‌های بزرگ‌نمایی و بازنشانی (همه ≥ 48dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceContainerLow)
                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(mapAccent)
                        )
                        Text(
                            text = "${faDigits(branches.size)} شاخه · ${faDigits(branches.sumOf { it.leaves.size })} زیرشاخه",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = CircleShape,
                            color = mapAccent.copy(alpha = 0.14f),
                            border = BorderStroke(hairline(), mapAccent.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "${faDigits((zoom * 100).roundToInt())}٪",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = mapAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        CanvasControlButton(
                            icon = Icons.Outlined.Remove,
                            description = "کوچک‌نمایی نقشه",
                            tint = colors.onSurfaceVariant,
                            enabled = targetZoom > 0.62f,
                            tag = "mind_map_zoom_out",
                            onClick = { targetZoom = (targetZoom - 0.14f).coerceAtLeast(0.60f) }
                        )
                        CanvasControlButton(
                            icon = Icons.Outlined.CenterFocusStrong,
                            description = "بازنشانی و مرکز کردن نقشه",
                            tint = mapAccent,
                            enabled = true,
                            tag = "mind_map_zoom_reset",
                            onClick = {
                                targetZoom = 0.86f
                                scope.launch {
                                    val targetScroll = (hScroll.maxValue / 2).coerceAtLeast(0)
                                    hScroll.animateScrollTo(targetScroll)
                                }
                            }
                        )
                        CanvasControlButton(
                            icon = Icons.Outlined.Add,
                            description = "بزرگ‌نمایی نقشه",
                            tint = colors.onSurfaceVariant,
                            enabled = targetZoom < 1.24f,
                            tag = "mind_map_zoom_in",
                            onClick = { targetZoom = (targetZoom + 0.14f).coerceAtMost(1.25f) }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(colors.outlineVariant.copy(alpha = 0.45f))
                )

                // بوم قابل پیمایش افقی با پس‌زمینهٔ نقطه‌ای مهندسی
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface)
                        .clipToBounds()
                ) {
                    val viewportWidthPx = with(density) { maxWidth.toPx() }
                    val boardWidthDp = maxOf(maxWidth, virtualWidthDp)
                    val dotColor = colors.outlineVariant.copy(alpha = 0.36f)
                    val trackColor = colors.outlineVariant.copy(alpha = 0.22f)

                    // مرکز کردن خودکار بوم روی هستهٔ نقشه هنگام باز شدن
                    LaunchedEffect(map.id, maxWidth) {
                        val maxScroll = (with(density) { boardWidthDp.toPx() } - viewportWidthPx).coerceAtLeast(0f)
                        if (maxScroll > 0f) {
                            hScroll.scrollTo((maxScroll / 2f).roundToInt())
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(hScroll)
                    ) {
                        val minBoardHeight = (maxSideBranches * 78 + 44).dp * zoom.coerceAtLeast(0.8f)

                        Box(
                            modifier = Modifier
                                .width(boardWidthDp)
                                .heightIn(min = minBoardHeight)
                                .onGloballyPositioned { rootCoordsRef[0] = it }
                        ) {
                            // لایهٔ پس‌زمینهٔ مهندسی + هالهٔ شعاعی + خطوط منحنی گرادیانی از لبه به لبه
                            val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }
                            val leafDashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f) }
                            val hubAccent2 = remember(mapAccent) { Vivid.hueShift(mapAccent, 28f) }
                            Canvas(modifier = Modifier.matchParentSize()) {
                                // الگوی نقطه‌ای + تقاطع‌های ریز شبیه تختهٔ طراحی حرفه‌ای
                                val step = 28.dp.toPx()
                                val dotRadius = 1.25.dp.toPx()
                                var gx = step * 0.5f
                                while (gx < size.width) {
                                    var gy = step * 0.5f
                                    while (gy < size.height) {
                                        drawCircle(dotColor, dotRadius, Offset(gx, gy))
                                        gy += step
                                    }
                                    gx += step
                                }

                                val hubRect = nodeRects["__hub__"]
                                    ?: Rect(
                                        left = size.width / 2f - 56.dp.toPx(),
                                        top = size.height / 2f - 38.dp.toPx(),
                                        right = size.width / 2f + 56.dp.toPx(),
                                        bottom = size.height / 2f + 38.dp.toPx()
                                    )
                                val hubCenter = hubRect.center
                                val haloBase = maxOf(hubRect.width, hubRect.height) * 0.65f

                                // هالهٔ شعاعی چندلایه و مدارهای ظریف دور هستهٔ مرکزی
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(mapAccent.copy(alpha = 0.22f), hubAccent2.copy(alpha = 0.08f), Color.Transparent),
                                        center = hubCenter,
                                        radius = haloBase * 2.15f
                                    ),
                                    radius = haloBase * 2.15f,
                                    center = hubCenter
                                )
                                drawCircle(
                                    color = mapAccent.copy(alpha = 0.14f),
                                    radius = haloBase * 1.48f,
                                    center = hubCenter,
                                    style = Stroke(width = 1.dp.toPx(), pathEffect = dashEffect)
                                )
                                drawCircle(
                                    color = mapAccent.copy(alpha = 0.24f),
                                    radius = haloBase * 1.12f,
                                    center = hubCenter,
                                    style = Stroke(width = 1.4.dp.toPx())
                                )
                                drawCircle(
                                    color = mapAccent.copy(alpha = 0.12f),
                                    radius = haloBase * 0.90f,
                                    center = hubCenter
                                )

                                // اتصالات منحنی از لبهٔ بیرونی هسته به لبهٔ درونی هر شاخه
                                branches.forEach { branch ->
                                    val bRect = nodeRects[branch.id] ?: return@forEach
                                    val isSelected = branch.id == selectedBranch.id
                                    val branchColor = branchColors[branch.id] ?: mapAccent
                                    val isOnRight = bRect.center.x >= hubCenter.x

                                    val start = Offset(
                                        x = if (isOnRight) hubRect.right else hubRect.left,
                                        y = hubCenter.y + ((bRect.center.y - hubCenter.y) * 0.12f).coerceIn(
                                            -hubRect.height * 0.32f,
                                            hubRect.height * 0.32f
                                        )
                                    )
                                    val end = Offset(
                                        x = if (isOnRight) bRect.left else bRect.right,
                                        y = bRect.center.y
                                    )

                                    val dx = end.x - start.x
                                    val c1 = Offset(start.x + dx * 0.52f, start.y)
                                    val c2 = Offset(end.x - dx * 0.42f, end.y)

                                    reusablePath.reset()
                                    reusablePath.moveTo(start.x, start.y)
                                    reusablePath.cubicTo(c1.x, c1.y, c2.x, c2.y, end.x, end.y)

                                    val strokeBrush = Brush.linearGradient(
                                        colors = listOf(mapAccent, branchColor),
                                        start = start,
                                        end = end
                                    )

                                    if (isSelected) {
                                        drawPath(
                                            path = reusablePath,
                                            color = branchColor.copy(alpha = 0.24f),
                                            style = Stroke(
                                                width = 10.dp.toPx(),
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round
                                            )
                                        )
                                        drawPath(
                                            path = reusablePath,
                                            brush = strokeBrush,
                                            style = Stroke(
                                                width = 3.6.dp.toPx(),
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round
                                            )
                                        )
                                    } else {
                                        drawPath(
                                            path = reusablePath,
                                            color = branchColor.copy(alpha = 0.42f),
                                            style = Stroke(
                                                width = 2.0.dp.toPx(),
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round,
                                                pathEffect = dashEffect
                                            )
                                        )
                                    }

                                    // نقطه‌های اتصال دوحلقه‌ای تمیز
                                    drawCircle(
                                        color = colors.surface,
                                        radius = if (isSelected) 5.5.dp.toPx() else 3.8.dp.toPx(),
                                        center = start
                                    )
                                    drawCircle(
                                        color = if (isSelected) mapAccent else branchColor.copy(alpha = 0.65f),
                                        radius = if (isSelected) 3.6.dp.toPx() else 2.2.dp.toPx(),
                                        center = start
                                    )
                                    drawCircle(
                                        color = colors.surface,
                                        radius = if (isSelected) 6.dp.toPx() else 4.2.dp.toPx(),
                                        center = end
                                    )
                                    drawCircle(
                                        color = if (isSelected) branchColor else branchColor.copy(alpha = 0.72f),
                                        radius = if (isSelected) 3.8.dp.toPx() else 2.4.dp.toPx(),
                                        center = end
                                    )
                                }

                                // شاخک‌های ریز منحنی خط‌چین از شاخهٔ انتخاب‌شده به کارتک‌های برگ روی بوم
                                val selRect = nodeRects[selectedBranch.id]
                                if (selRect != null) {
                                    val selColor = branchColors[selectedBranch.id] ?: mapAccent
                                    val selOnRight = selRect.center.x >= hubCenter.x
                                    val outX = if (selOnRight) selRect.right else selRect.left
                                    val leafStart = Offset(outX, selRect.center.y)

                                    previewLeaves.indices.forEach { lIdx ->
                                        val lRect = nodeRects["__leaf_$lIdx"] ?: return@forEach
                                        val leafEnd = Offset(
                                            x = if (selOnRight) lRect.left else lRect.right,
                                            y = lRect.center.y
                                        )
                                        val ldx = leafEnd.x - leafStart.x
                                        reusablePath.reset()
                                        reusablePath.moveTo(leafStart.x, leafStart.y)
                                        reusablePath.cubicTo(
                                            leafStart.x + ldx * 0.48f,
                                            leafStart.y,
                                            leafEnd.x - ldx * 0.48f,
                                            leafEnd.y,
                                            leafEnd.x,
                                            leafEnd.y
                                        )
                                        drawPath(
                                            path = reusablePath,
                                            color = selColor.copy(alpha = 0.22f),
                                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        drawPath(
                                            path = reusablePath,
                                            color = selColor.copy(alpha = 0.85f),
                                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, pathEffect = leafDashEffect)
                                        )
                                        drawCircle(colors.surface, 4.5.dp.toPx(), leafEnd)
                                        drawCircle(selColor, 3.dp.toPx(), leafEnd)
                                    }
                                    drawCircle(trackColor, 1.dp.toPx(), hubCenter)
                                }
                            }

                            // چیدمان سه‌ستونهٔ متوازن + بال‌های برگ برای شاخهٔ انتخاب‌شده
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 22.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                // بال برگ‌ها در سمت راست (در RTL: سمت شروع)
                                if (selectedOnStart && previewLeaves.isNotEmpty()) {
                                    LeafPreviewColumn(
                                        leaves = previewLeaves,
                                        color = branchColors[selectedBranch.id] ?: mapAccent,
                                        width = baseLeafWidth * zoom,
                                        onPositioned = { idx, coords ->
                                            recordRect(rootCoordsRef[0], coords, "__leaf_$idx", nodeRects)
                                        }
                                    )
                                    Spacer(Modifier.width(baseLeafGap * zoom))
                                }

                                // ستون راست (شروع در RTL)
                                Column(
                                    modifier = Modifier.width(baseBranchWidth * zoom),
                                    verticalArrangement = Arrangement.spacedBy(12.dp * zoom)
                                ) {
                                    startBranches.forEachIndexed { idx, branch ->
                                        MindMapBranchNode(
                                            branch = branch,
                                            index = idx,
                                            selected = branch.id == selectedBranch.id,
                                            onClick = { onSelectBranch(branch.id) },
                                            onPositioned = { coords ->
                                                recordRect(rootCoordsRef[0], coords, branch.id, nodeRects)
                                            }
                                        )
                                    }
                                }

                                Spacer(Modifier.width(baseColGap * zoom))

                                // هستهٔ مرکزی نقشهٔ ذهنی با گرادیان جواهری و قاب دوحلقه‌ای
                                val onHub = contrastOn(mapAccent)
                                val hubEnd = remember(mapAccent) { Vivid.hueShift(mapAccent, 26f) }
                                val hubShape = RoundedCornerShape(24.dp)
                                Surface(
                                    shape = hubShape,
                                    color = Color.Transparent,
                                    shadowElevation = 10.dp,
                                    border = BorderStroke(2.5.dp, colors.surface),
                                    modifier = Modifier
                                        .width(baseHubWidth * zoom)
                                        .heightIn(min = 102.dp * zoom)
                                        .onGloballyPositioned { coords ->
                                            recordRect(rootCoordsRef[0], coords, "__hub__", nodeRects)
                                        }
                                        .testTag("mind_map_center_hub")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .background(Brush.linearGradient(listOf(mapAccent, lerp(hubEnd, Color.Black, 0.14f))))
                                            .padding(horizontal = 12.dp, vertical = 14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(onHub.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Hub,
                                                contentDescription = "مرکز نقشهٔ ذهنی",
                                                tint = onHub,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = map.centerLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = onHub,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = map.centerSubLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = onHub.copy(alpha = 0.88f),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(Modifier.width(baseColGap * zoom))

                                // ستون چپ (پایان در RTL)
                                Column(
                                    modifier = Modifier.width(baseBranchWidth * zoom),
                                    verticalArrangement = Arrangement.spacedBy(12.dp * zoom)
                                ) {
                                    endBranches.forEachIndexed { idx, branch ->
                                        MindMapBranchNode(
                                            branch = branch,
                                            index = mid + idx,
                                            selected = branch.id == selectedBranch.id,
                                            onClick = { onSelectBranch(branch.id) },
                                            onPositioned = { coords ->
                                                recordRect(rootCoordsRef[0], coords, branch.id, nodeRects)
                                            }
                                        )
                                    }
                                }

                                // بال برگ‌ها در سمت چپ (در RTL: سمت پایان)
                                if (!selectedOnStart && previewLeaves.isNotEmpty()) {
                                    Spacer(Modifier.width(baseLeafGap * zoom))
                                    LeafPreviewColumn(
                                        leaves = previewLeaves,
                                        color = branchColors[selectedBranch.id] ?: mapAccent,
                                        width = baseLeafWidth * zoom,
                                        onPositioned = { idx, coords ->
                                            recordRect(rootCoordsRef[0], coords, "__leaf_$idx", nodeRects)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // راهنمای جمع‌وجور پایین بوم
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceContainerLow.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "برای جابه‌جایی، بوم را به چپ و راست بکش؛ روی هر شاخه بزن تا زیرشاخه‌هایش باز شوند.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // نوار سریع انتخاب شاخه‌ها
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            branches.forEachIndexed { idx, branch ->
                val bColor = readableAccent(Color(branch.colorHex))
                val isSelected = branch.id == selectedBranch.id
                val onChip = contrastOn(bColor)
                Surface(
                    onClick = { onSelectBranch(branch.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) bColor else colors.surfaceContainerLow,
                    border = BorderStroke(if (isSelected) 1.dp else hairline(), if (isSelected) bColor else bColor.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("mind_map_chip_${branch.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) onChip.copy(alpha = 0.22f) else bColor.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = faDigits(idx + 1),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) onChip else bColor
                            )
                        }
                        Text(
                            text = branch.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) onChip else colors.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // کارت جزئیات شاخهٔ انتخاب‌شده با انیمیشن لغزش و محوشدن نرم
        AnimatedContent(
            targetState = selectedBranch,
            transitionSpec = {
                (fadeIn(tween(240)) + slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 10 }) togetherWith
                    (fadeOut(tween(150)) + slideOutVertically(tween(160)) { -it / 12 })
            },
            label = "branch_detail_transition"
        ) { branch ->
            val branchColor = readableAccent(Color(branch.colorHex))
            val onBadge = contrastOn(branchColor)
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
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(branchColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = faDigits(branchIndex + 1),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = onBadge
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

private fun recordRect(
    root: LayoutCoordinates?,
    coords: LayoutCoordinates,
    key: String,
    target: MutableMap<String, Rect>
) {
    if (root == null || !coords.isAttached || !root.isAttached) return
    val topLeft = root.localPositionOf(coords, Offset.Zero)
    val rect = Rect(
        left = topLeft.x,
        top = topLeft.y,
        right = topLeft.x + coords.size.width,
        bottom = topLeft.y + coords.size.height
    )
    if (target[key] != rect) target[key] = rect
}

@Composable
private fun CanvasControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color,
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = description }
            .testTag(tag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) tint else tint.copy(alpha = 0.32f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun LeafPreviewColumn(
    leaves: List<String>,
    color: Color,
    width: androidx.compose.ui.unit.Dp,
    onPositioned: (Int, LayoutCoordinates) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.width(width),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        leaves.forEachIndexed { idx, leaf ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = color.copy(alpha = 0.08f),
                border = BorderStroke(hairline(), color.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { onPositioned(idx, it) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 5.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Text(
                        text = leaf,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MindMapBranchNode(
    branch: MindMapBranch,
    index: Int,
    selected: Boolean,
    onClick: () -> Unit,
    onPositioned: (LayoutCoordinates) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val bColor = readableAccent(Color(branch.colorHex))
    val bColor2 = remember(bColor) { Vivid.hueShift(bColor, 22f) }
    val onBranch = contrastOn(bColor)
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.045f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "branch_node_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) bColor else colors.surface,
        animationSpec = tween(220),
        label = "branch_node_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) bColor2 else bColor.copy(alpha = 0.48f),
        animationSpec = tween(220),
        label = "branch_node_border"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = borderColor
        ),
        shadowElevation = if (selected) 8.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .onGloballyPositioned(onPositioned)
            .testTag("mind_map_node_${branch.id}")
    ) {
        Row(
            modifier = Modifier
                .then(
                    if (selected) Modifier.background(Brush.linearGradient(listOf(bColor, lerp(bColor2, Color.Black, 0.12f))))
                    else Modifier.background(Brush.horizontalGradient(listOf(bColor.copy(alpha = 0.08f), colors.surface)))
                )
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) onBranch.copy(alpha = 0.22f) else bColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = faDigits(index + 1),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) onBranch else bColor
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = branch.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) onBranch else colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${faDigits(branch.leaves.size)} زیرشاخه",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) onBranch.copy(alpha = 0.85f) else colors.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * نمای درختی کامل با شاخه‌های زانویی منحنی رسم‌شده روی Canvas از ریشه تا هر شاخه و برگ.
 */
@Composable
fun FullOutlineMindMapView(
    map: SubjectMindMap,
    onOpenBranchInGraph: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val mapAccent = readableAccent(Color(map.colorHex))
    val onRoot = contrastOn(mapAccent)
    val trunkColor = mapAccent.copy(alpha = 0.35f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // کارت ریشه با گرادیان عمیق و نوار درخشان
        val rootEnd = remember(mapAccent) { Vivid.hueShift(mapAccent, 28f) }
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(mapAccent, lerp(rootEnd, Color.Black, 0.14f))))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(onRoot.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountTree,
                        contentDescription = "نمای درختی کامل",
                        tint = onRoot,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${map.centerLabel} — ${map.centerSubLabel}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = onRoot
                    )
                    Text(
                        text = "${faDigits(map.branches.size)} شاخه اصلی · ${faDigits(map.branches.sumOf { it.leaves.size })} زیرشاخه در یک نگاه",
                        style = MaterialTheme.typography.labelSmall,
                        color = onRoot.copy(alpha = 0.88f)
                    )
                }
            }
        }

        // شاخه‌ها با تنه و زانویی‌های منحنی واقعی
        map.branches.forEachIndexed { idx, branch ->
            val bColor = readableAccent(Color(branch.colorHex))
            val onBadge = contrastOn(bColor)
            val isLast = idx == map.branches.lastIndex
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                Canvas(
                    modifier = Modifier
                        .width(34.dp)
                        .fillMaxHeight()
                ) {
                    val railX = size.width * 0.62f
                    val branchY = 30.dp.toPx().coerceAtMost(size.height * 0.5f)
                    val endX = 0f
                    val strokeW = 2.4.dp.toPx()

                    // تنهٔ عمودی درخت
                    drawLine(
                        color = trunkColor,
                        start = Offset(railX, 0f),
                        end = Offset(railX, if (isLast) branchY else size.height),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )

                    // زانویی نرم از تنه به کارت شاخه
                    val turn = 12.dp.toPx()
                    val elbow = Path().apply {
                        moveTo(railX, (branchY - turn).coerceAtLeast(0f))
                        quadraticTo(railX, branchY, (railX - turn).coerceAtLeast(0f), branchY)
                        lineTo(endX, branchY)
                    }
                    drawPath(
                        path = elbow,
                        color = bColor.copy(alpha = 0.72f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawCircle(color = colors.surface, radius = 5.dp.toPx(), center = Offset(railX, branchY))
                    drawCircle(color = bColor, radius = 3.2.dp.toPx(), center = Offset(railX, branchY))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 12.dp)
                ) {
                    CalmCard(
                        accentBorder = bColor.copy(alpha = 0.42f),
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenBranchInGraph(branch.id) }
                            .testTag("outline_branch_${branch.id}")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = faDigits(idx + 1),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = onBadge
                                    )
                                }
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
                            Surface(
                                color = bColor.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = branch.keySummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = bColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                branch.leaves.forEach { leaf ->
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = bColor.copy(alpha = 0.80f),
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
                subtitle = "نقشهٔ ذهنی گرافیکی و ضرب‌المثل‌های ماندگار",
                icon = Icons.Outlined.Hub,
                tint = mColor,
                trailingText = "${faDigits(map.memoryCodes.size)} کدینگ",
                onClick = { onOpenMap(map.id) },
                modifier = Modifier.testTag("open_subject_mindmap_${map.id}")
            )
        }
    }
}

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
