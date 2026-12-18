package ir.konkur.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.konkur.engine.Fa
import ir.konkur.engine.TaskKind
import ir.konkur.planner.data.*
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import androidx.compose.ui.graphics.lerp
import ir.konkur.planner.ui.theme.ink
import ir.konkur.planner.ui.theme.inkOnTint
import ir.konkur.planner.ui.theme.fill
import ir.konkur.planner.ui.theme.subjectColor

/** High-yield highlight: the engine's book priority or a heavy Konkur coefficient → a warm marker. */
private fun highYield(vm: MainViewModel, b: BlockEntity): Boolean {
    val sid = b.subjectId ?: return false
    val s = vm.data.subjects.firstOrNull { it.id == sid } ?: return false
    return s.coefficient >= 3.0 || vm.data.books.any { it.subjectId == sid && (it.priorityV3 ?: 0.0) >= 0.75 }
}

@Composable
private fun TimeBar(b: BlockEntity, minute: Int, isToday: Boolean, color: Color) {
    if (!isToday) return
    val el = (minute - b.start).coerceIn(0, b.minutes)
    if (el <= 0 || b.logged) return
    Column(Modifier.padding(top = 6.dp)) {
        SplitBar(el.toFloat() / b.minutes.coerceAtLeast(1), color)
        Text("${Fa.durationShort(el)} گذشته، ${Fa.durationShort(b.minutes - el)} مانده", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
    }
}

/** one line per block; long titles auto-shrink only here */
@Composable
fun CompactList(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, isToday: Boolean, onLog: (BlockEntity) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 100.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(blocks, key = { it.id }) { b ->
            val c = subjectColor(b.subjectId)
            Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(14.dp)).background(c.copy(alpha = 0.10f)).tap { onLog(b) }.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (b.logged) Box(Modifier.size(10.dp).clip(CircleShape).background(statusColor(b))) else SubjectBadge(b.subjectId, 26.dp)
                Spacer(Modifier.width(10.dp))
                AutoText(Fa.range(b.start, b.end), Modifier.width(96.dp), style = MaterialTheme.typography.labelLarge, color = c.ink(), singleLine = true, minScale = 0.6f)
                AutoText(blockName(vm, b), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                if (highYield(vm, b)) Icon(Icons.Filled.Star, "پرامتیاز", Modifier.size(16.dp), tint = ir.konkur.planner.ui.theme.LocalK.current.warning)
            }
        }
    }
}

/** colourful 2-column cards */
@Composable
fun CardsGrid(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, isToday: Boolean, onLog: (BlockEntity) -> Unit) {
    LazyVerticalGrid(GridCells.Adaptive(160.dp), contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 100.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(blocks, key = { it.id }) { b ->
            val c = subjectColor(b.subjectId)
            val f = remember(b.id, b.portionsJson) { BlockFacts.of(vm.repo, b) }
            // calm: a light subject wash with dark text (was the full colour run into black, white text)
            Column(Modifier.clip(RoundedCornerShape(16.dp)).background(calmTint(c))
                .tap(RoundedCornerShape(16.dp)) { onLog(b) }.padding(16.dp).heightIn(min = 150.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(c)); Spacer(Modifier.width(8.dp))
                    Text(Fa.range(b.start, b.end), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    if (highYield(vm, b)) Icon(Icons.Filled.Star, "پرامتیاز", Modifier.size(18.dp), tint = ir.konkur.planner.ui.theme.LocalK.current.warning)
                }
                Spacer(Modifier.height(8.dp))
                Text(blockName(vm, b), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f, fill = false))
                if (f.line().isNotBlank()) Text(f.line(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
                if (b.logged) Text(statusText(b), style = MaterialTheme.typography.labelMedium, color = statusColor(b), modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

/** full-screen, one lesson at a time; swipe up / down between lessons */
@Composable
fun LessonPager(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, isToday: Boolean, onStart: (BlockEntity) -> Unit, onLog: (BlockEntity) -> Unit) {
    val first = remember(blocks) { blocks.indexOfFirst { it.end > minute && !it.logged }.coerceAtLeast(0) }
    val pager = rememberPagerState(initialPage = if (isToday) first else 0) { blocks.size }
    val k = LocalK.current
    VerticalPager(pager, Modifier.fillMaxSize(), contentPadding = PaddingValues(vertical = 8.dp), pageSpacing = 10.dp) { i ->
        val b = blocks[i]
        val c = subjectColor(b.subjectId)
        val ps = remember(b.id, b.portionsJson) { vm.portions(b) }
        val f = remember(b.id, b.portionsJson) { BlockFacts.of(vm.repo, b) }
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow).verticalScroll(rememberScrollState())) {
            // calm: the head of the «تکی» card is a light subject wash with dark text (was a dark gradient, white text)
            Column(Modifier.fillMaxWidth().background(calmTint(c)).padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(c)); Spacer(Modifier.width(8.dp))
                    Text("${Fa.digits(i + 1)} از ${Fa.digits(blocks.size)}، ${Fa.range(b.start, b.end)}، ${Fa.duration(b.minutes)}",
                        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
                Text(blockName(vm, b), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                if (highYield(vm, b)) Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Icon(Icons.Filled.Star, null, Modifier.size(16.dp), tint = ir.konkur.planner.ui.theme.LocalK.current.warning); Spacer(Modifier.width(4.dp))
                    Text("درس پرامتیاز", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (f.line().isNotBlank()) Text(f.line(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            }
            Column(Modifier.padding(16.dp)) {
                TimeBar(b, minute, isToday, c)
                SectionTitle("گام‌ها")
                ps.forEachIndexed { n, p ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(28.dp).clip(CircleShape).background(c.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                            Text(Fa.digits(n + 1), style = MaterialTheme.typography.labelLarge, color = c.ink())
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) { PortionRow(vm, p, true) }
                    }
                }
                val analysis = ps.filter { it.kind == TaskKind.ANALYSIS }.sumOf { it.minutes }
                if (analysis > 0 || f.tests > 0) KCard(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    if (f.tests > 0) Text("${Fa.digits(f.tests)} تست", style = MaterialTheme.typography.titleSmall)
                    if (analysis > 0) Text("تحلیل تست‌ها: ${Fa.duration(analysis)}", style = MaterialTheme.typography.bodyMedium)
                    Text("روش: اول بدون نگاه به پاسخ بزن، بعد غلط‌ها و نزده‌ها را با پاسخ تشریحی تحلیل کن و نکته‌اش را در دفتر بنویس",
                        style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                }
                Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isToday && b.status == BlockStatus.PENDING && b.actualStart == null)
                        Button({ onStart(b) }, Modifier.weight(1f).height(52.dp)) { Icon(Icons.Filled.PlayArrow, null); Spacer(Modifier.width(4.dp)); AutoText("شروع") }
                    FilledTonalButton({ onLog(b) }, Modifier.weight(1f).height(52.dp)) { Icon(Icons.Filled.EditNote, null); Spacer(Modifier.width(4.dp)); AutoText(if (b.logged) "ویرایش ثبت" else "ثبت") }
                }
                if (b.logged) Text(statusText(b), style = MaterialTheme.typography.labelLarge, color = statusColor(b), modifier = Modifier.padding(top = 8.dp))
                Spacer(Modifier.height(30.dp))
            }
        }
    }
}

/** clean, well-spaced مرورها list: one row per review, subject on its own line */
@Composable
fun ReviewsSection(vm: MainViewModel, blocks: List<BlockEntity>) {
    val rows = remember(blocks) { blocks.flatMap { b -> vm.portions(b).filter { it.kind.isReview }.map { b to it } } }
    if (rows.isEmpty()) return
    Spacer(Modifier.height(10.dp))
    SectionCard(title = "مرورهای امروز", icon = Icons.Filled.Replay) {
        rows.forEachIndexed { i, (b, p) ->
            if (i > 0) HorizontalDivider(Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Row(verticalAlignment = Alignment.Top) {
                Box(Modifier.padding(top = 6.dp).size(8.dp).clip(CircleShape).background(subjectColor(b.subjectId)))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(Titles.portion(p), style = MaterialTheme.typography.bodyLarge)
                    Text("${Fa.range(b.start, b.end)}، ${Fa.duration(p.minutes)}", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}
