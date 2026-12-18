package ir.konkur.planner.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.engine.PlanStyle
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import androidx.compose.ui.graphics.lerp
import ir.konkur.planner.ui.theme.ink
import ir.konkur.planner.ui.theme.inkOnTint
import ir.konkur.planner.ui.theme.fill
import ir.konkur.planner.ui.theme.subjectColor
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun PlanScreen(vm: MainViewModel, go: (String) -> Unit) {
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    val first by vm.firstDay.collectAsStateWithLifecycle()
    val last by vm.lastDay.collectAsStateWithLifecycle()
    val today = vm.today()
    val start = minOf(first ?: today, today)
    val end = maxOf(last ?: today, vm.konkurDay(), today)
    val count = (end - start + 1).toInt().coerceAtLeast(1)
    val pager = rememberPagerState(initialPage = ((vm.planTarget ?: today) - start).toInt().coerceIn(0, count - 1)) { count }
    // v13.1: the pager's first page was chosen before the plan's days were loaded (count 1 → page 0 = an old, empty day); once the
    // days are known it goes to the deep-link day (tomorrow from «برنامه‌ی فردا آماده‌ست») or today
    LaunchedEffect(first, last, vm.planTarget) {
        if (first == null) return@LaunchedEffect
        val target = vm.planTarget ?: today
        val page = (target - start).toInt()
        if (page in 0 until count) runCatching { pager.scrollToPage(page) }
        vm.planTarget = null
    }
    val scope = rememberCoroutineScope()
    var picker by remember { mutableStateOf(false) }
    var logFor by remember { mutableStateOf<BlockEntity?>(null) }
    var arrange by remember { mutableStateOf(false) }
    val mode = app?.planView ?: "list"
    // v12: recompose the header only when the page index really changes (not on every scroll frame)
    val page by remember { derivedStateOf { pager.currentPage } }
    val day = start + page
    val natural = app?.swipeNatural != false

    val main = PlanModes.main(mode)
    var planStyleMenu by remember { mutableStateOf(false) }
    val settings by vm.settings.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable { picker = true }.padding(4.dp)) {
                // v6: short title (weekday + day + month), the subtitle carries the rest — nothing cut with «…»
                AutoText(if (day == today) "امروز" else Fa.dateWithWeekday(day, false), style = MaterialTheme.typography.titleLarge, singleLine = true)
                AutoText((if (day == today) Fa.dateWithWeekday(day) + "، " else "") + remember(day) { ir.konkur.planner.data.ShortText.clean(vm.phaseTitle(day)) }, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (day != today && (main == "list" || main == "pager")) IconButton({ scope.launch { pager.animateScrollToPage((today - start).toInt()) } }, Modifier.size(48.dp)) { Icon(Icons.Filled.Today, "برو به امروز") }
            // calm (the user «شلوغ»): «مدل برنامه» and the row styles were two icon menus side by side — now ONE menu
            // (the tune button): «مدل برنامه» first (a change re-plans, as before), then «سبک ردیفی» while ردیفی is shown
            Box {
                IconButton({ planStyleMenu = true }, Modifier.size(48.dp)) { Icon(Icons.Filled.Tune, "مدل برنامه و سبک نما", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                DropdownMenu(planStyleMenu, { planStyleMenu = false }) {
                    val current = PlanStyle.of(settings.planStyle)
                    Text("مدل برنامه", Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    PlanStyle.entries.forEach { st ->
                        DropdownMenuItem({
                            Column(Modifier.widthIn(max = 280.dp).padding(vertical = 4.dp)) {
                                Text(st.fa, style = MaterialTheme.typography.titleSmall)
                                Text(st.line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }, {
                            planStyleMenu = false
                            if (st != current) vm.saveSettings(settings.copy(planStyle = st.id))
                        }, trailingIcon = { if (st == current) Icon(Icons.Filled.Check, null) }, modifier = Modifier.heightIn(min = 56.dp))
                    }
                    if (main == "list") {
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        Text("سبک ردیفی", Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        PlanModes.LIST_STYLES.forEach { m ->
                            DropdownMenuItem({ Text(m.title, maxLines = 2) }, { vm.updateApp { it.copy(planView = m.id) }; planStyleMenu = false },
                                trailingIcon = { if (mode == m.id) Icon(Icons.Filled.Check, null) },
                                modifier = Modifier.heightIn(min = 48.dp))
                        }
                    }
                }
            }
            // v15.1 (E, the user): «خروجی پی‌دی‌اف» removed (code kept, no entry point)
            IconButton({ picker = true }, Modifier.size(48.dp)) { Icon(Icons.Filled.EditCalendar, "برو به تاریخ", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        // v10: ONE switcher, one mode at a time (ردیفی keeps its older styles in the menu above)
        ModeSwitcher(main, Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) { id ->
            if (id != main) vm.updateApp { it.copy(planView = id) }
        }
        AnimatedContent(main, Modifier.fillMaxSize(), transitionSpec = {
            (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.97f)) togetherWith fadeOut(tween(150))
        }, label = "planMode") { m ->
            when (m) {
                "week" -> WeekModeView(vm, day, onDay = { d -> scope.launch { pager.scrollToPage((d - start).toInt().coerceIn(0, count - 1)) }; vm.updateApp { it.copy(planView = "list") } }) { logFor = it }
                "month" -> MonthModeView(vm, day, onDay = { d -> scope.launch { pager.scrollToPage((d - start).toInt().coerceIn(0, count - 1)) }; vm.updateApp { it.copy(planView = "list") } })
                else -> Column(Modifier.fillMaxSize()) {
                    // v12: the strip follows the SETTLED page (it no longer slides against the pager mid-swipe) and runs in the
                    // pager's own order: next day to the left (or mirrored together with the pager)
                    DayStrip(vm, start, count, pager.settledPage, page, !natural) { i ->
                        scope.launch { if (kotlin.math.abs(i - pager.currentPage) > 1) pager.scrollToPage(i + if (i > pager.currentPage) -1 else 1); pager.animateScrollToPage(i) }
                    }
                    ir.konkur.planner.ui.components.DaysPager(pager, natural, true, Modifier.fillMaxSize()) { page ->
                        DayPage(vm, start + page, if (m == "pager") "pager" else mode, onStart = { b -> vm.start(b.id) { go("focus/${b.id}") } }, onLog = { logFor = it })
                    }
                }
            }
        }
    }
    if (picker) JalaliDatePickerDialog(day, start, end, vm.holidays(), onDismiss = { picker = false }) {
        picker = false; scope.launch { pager.scrollToPage((it - start).toInt().coerceIn(0, count - 1)) }
    }
    logFor?.let { b -> LogSheet(vm, b) { logFor = null } }
    if (arrange) ArrangeDaySheet(vm, day) { arrange = false }
}

/** «دستی»: long-press and drag a session to reorder it, −/+ to change its length; saved back to back with their breaks. */
@Composable
private fun ArrangeDaySheet(vm: MainViewModel, day: Long, onDone: () -> Unit) {
    val blocks by vm.blocksOf(day).collectAsStateWithLifecycle(emptyList())
    val pending = blocks.filter { it.status == BlockStatus.PENDING }
    var order by remember(pending.map { it.id }) { mutableStateOf(pending.map { it.id }) }
    var mins by remember(pending.map { it.id }) { mutableStateOf(pending.associate { it.id to it.minutes }) }
    var dragId by remember { mutableStateOf<Long?>(null) }
    var dragY by remember { mutableFloatStateOf(0f) }
    val rowH = 68.dp
    val density = androidx.compose.ui.platform.LocalDensity.current
    val rowPx = with(density) { rowH.toPx() }
    ModalBottomSheet(onDismissRequest = onDone) {
        Column(Modifier.padding(horizontal = 16.dp).navigationBarsPadding()) {
            AutoText("چیدن دستی", style = MaterialTheme.typography.titleLarge)
            AutoText("جلسه را نگه دار و بکش؛ با − و + مدتش را عوض کن.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(rowH * order.size.coerceAtLeast(1))) {
                order.forEachIndexed { i, id ->
                    val b = pending.firstOrNull { it.id == id } ?: return@forEachIndexed
                    val dragging = dragId == id
                    val y = if (dragging) i * rowPx + dragY else i * rowPx
                    Row(Modifier.fillMaxWidth().height(rowH).offset { androidx.compose.ui.unit.IntOffset(0, y.toInt()) }
                        .zIndex(if (dragging) 1f else 0f).padding(vertical = 4.dp).clip(RoundedCornerShape(16.dp))
                        .background(if (dragging) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                        .pointerInput(id) {
                            detectDragGesturesAfterLongPress(onDragStart = { dragId = id; dragY = 0f },
                                onDragEnd = { dragId = null; dragY = 0f }, onDragCancel = { dragId = null; dragY = 0f }) { change, amount ->
                                change.consume()
                                dragY += amount.y
                                val cur = order.indexOf(id)
                                val target = (cur + (dragY / rowPx).let { if (it > 0.5f) 1 else if (it < -0.5f) -1 else 0 }).coerceIn(0, order.size - 1)
                                if (target != cur) {
                                    order = order.toMutableList().apply { removeAt(cur); add(target, id) }
                                    dragY -= (target - cur) * rowPx
                                }
                            }
                        }.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.DragIndicator, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Box(Modifier.padding(horizontal = 8.dp).size(10.dp).clip(CircleShape).background(subjectColor(b.subjectId)))
                        AutoText(blockName(vm, b), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                        IconButton({ mins = mins + (id to ((mins[id] ?: b.minutes) - 5).coerceAtLeast(15)) }, Modifier.size(48.dp)) { Icon(Icons.Filled.Remove, "کمتر") }
                        AutoText(Fa.duration(mins[id] ?: b.minutes), Modifier.width(78.dp), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                        IconButton({ mins = mins + (id to ((mins[id] ?: b.minutes) + 5).coerceAtMost(240)) }, Modifier.size(48.dp)) { Icon(Icons.Filled.Add, "بیشتر") }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            GradientButton("ذخیره‌ی چیدمان", Modifier.fillMaxWidth(), Icons.Filled.Check) { vm.arrangeDay(day, order, mins); onDone() }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DayStrip(vm: MainViewModel, start: Long, count: Int, settled: Int, page: Int, reverse: Boolean, onPick: (Int) -> Unit) {
    val st = rememberLazyListState(initialFirstVisibleItemIndex = (settled - 3).coerceAtLeast(0))
    LaunchedEffect(settled) { st.animateScrollToItem((settled - 3).coerceAtLeast(0)) }
    val k = LocalK.current
    val hol = remember { vm.holidays() }
    val today = vm.today()
    LazyRow(state = st, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), reverseLayout = reverse) {
        items(count, key = { it }) { i ->
            val d = start + i
            val ld = LocalDate.ofEpochDay(d)
            val sel = i == page
            val red = hol.containsKey(d) || ld.dayOfWeek == java.time.DayOfWeek.FRIDAY
            // calm: no filled box per day — only the chosen day is filled (one accent), today is accent text
            val acc = MaterialTheme.colorScheme.primary
            Column(Modifier.width(48.dp).clip(RoundedCornerShape(12.dp))
                .background(if (sel) acc else Color.Transparent)
                .clickable { onPick(i) }.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val on = MaterialTheme.colorScheme.onPrimary
                Text(Fa.weekdayShort(ld.dayOfWeek), style = MaterialTheme.typography.labelMedium,
                    color = if (sel) on else if (red) k.danger else if (d == today) acc else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(Fa.digits(ir.konkur.engine.JalaliDate.ofEpochDay(d).day), style = MaterialTheme.typography.titleMedium,
                    color = if (sel) on else if (red) k.danger else if (d == today) acc else MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun DayPage(vm: MainViewModel, day: Long, mode: String, onStart: (BlockEntity) -> Unit, onLog: (BlockEntity) -> Unit) {
    val blocks by vm.blocksOf(day).collectAsStateWithLifecycle(emptyList())
    val now by rememberNow(30_000)
    val minute = now.hour * 60 + now.minute
    val isToday = day == vm.today()
    val holiday = vm.holidays()[day]
    Column(Modifier.fillMaxSize()) {
        if (holiday != null) Text("تعطیل رسمی: ${Fa.text(holiday)}", Modifier.padding(horizontal = 18.dp), color = LocalK.current.danger, style = MaterialTheme.typography.labelLarge)
        val style = PlanStyle.of(vm.settings.collectAsStateWithLifecycle().value.planStyle)
        if (blocks.isNotEmpty() && mode != "day") AutoText("${PlanTotals.dayLine(blocks)}، ${Fa.digits(blocks.mapNotNull { it.subjectId }.distinct().size)} درس" +
            (if (style != PlanStyle.AUTO) " · ${style.fa}" else ""),
            Modifier.padding(horizontal = 18.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, singleLine = true)
        if (blocks.isEmpty()) { EmptyState(Icons.Outlined.EventBusy, "برای این روز جلسه‌ای نیست", "هنوز چیده نشده یا بعد از کنکور است."); return@Column }
        when (mode) {
            "day" -> DayTimeline(vm, blocks, minute, isToday, onLog)
            "table" -> TableView(vm, blocks, minute, isToday, onLog)
            "vtimeline" -> VerticalTimeline(vm, blocks, minute, isToday, onStart, onLog)
            "htimeline" -> HorizontalTimeline(vm, blocks, minute, isToday, onLog)
            "compact" -> CompactList(vm, blocks, minute, isToday, onLog)
            "cards" -> CardsGrid(vm, blocks, minute, isToday, onLog)
            "pager" -> Column(Modifier.fillMaxSize()) {
                if (isToday) NowNextLine(vm, blocks, minute)
                LessonPager(vm, blocks, minute, isToday, onStart, onLog)
            }
            else -> LazyColumn(contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 100.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(blocks, key = { it.id }) { b ->
                    BlockCard(vm, b, minute, isToday, onStart = onStart, onLog = onLog)
                    // the break as its own row with its exact time (only where the next session really starts after it)
                    val next = blocks.getOrNull(blocks.indexOf(b) + 1)
                    if (next != null && next.start - b.end >= b.breakAfter) BreakChip(b.breakAfter, b.end)
                }
                item { ReviewsSection(vm, blocks) }
            }
        }
    }
}

/** «تکی»: one line over the big card — the session running now, or the break and the session after it */
@Composable
private fun NowNextLine(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int) {
    val sorted = remember(blocks) { blocks.sortedBy { it.start } }
    val cur = sorted.firstOrNull { minute >= it.start && minute < it.end }
    val next = sorted.firstOrNull { it.start >= minute && it !== cur }
    val prev = sorted.lastOrNull { it.end <= minute }
    val (icon, text) = when {
        cur != null -> Icons.Filled.PlayCircle to "الان: ${blockName(vm, cur)} · ${Fa.range(cur.start, cur.end)}"
        next != null && prev != null && next.start - prev.end in 1..30 -> Icons.Outlined.Coffee to "استراحت تا ${Fa.clockIso(next.start)} · بعدی: ${blockName(vm, next)}"
        next != null -> Icons.Filled.Schedule to "بعدی: ${blockName(vm, next)} · ${Fa.range(next.start, next.end)}"
        else -> Icons.Filled.TaskAlt to "برنامه‌ی امروز تمام شد"
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, Modifier.size(18.dp), tint = (cur ?: next)?.let { subjectColor(it.subjectId) } ?: MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(6.dp))
        AutoText(text, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, singleLine = true, minScale = 0.7f)
    }
}

@Composable
private fun TableView(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, isToday: Boolean, onLog: (BlockEntity) -> Unit) {
    val wide = LocalConfiguration.current.screenWidthDp >= 600
    LazyColumn(contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 100.dp)) {
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(10.dp)) {
                listOf("ساعت" to 1.1f, "درس" to 1.3f, "محتوا" to 2.2f, "وضعیت" to 0.9f).forEach { (t, w) ->
                    Text(t, Modifier.weight(w), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        items(blocks, key = { it.id }) { b ->
            val ps = remember(b.id) { vm.portions(b) }
            val running = isToday && b.start <= minute && b.end > minute
            Row(Modifier.fillMaxWidth().background(if (running) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainer)
                .clickable { onLog(b) }.padding(10.dp), verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1.1f)) {
                    Text(Fa.clockIso(b.start), style = MaterialTheme.typography.labelLarge)
                    Text("تا ${Fa.clockIso(b.end)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(Modifier.weight(1.3f), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(subjectColor(b.subjectId))); Spacer(Modifier.width(4.dp))
                    Text(blockName(vm, b), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 2)
                }
                Text(ps.joinToString("\n") { Fa.text(it.title) + (it.pageFrom?.let { p -> " (ص ${Fa.digits(p)}–${Fa.digits(it.pageTo ?: p)})" } ?: "") },
                    Modifier.weight(2.2f), style = MaterialTheme.typography.bodySmall, maxLines = if (wide) 6 else 4, overflow = TextOverflow.Clip)
                Text(when (b.status) { BlockStatus.DONE -> "✓"; BlockStatus.PARTIAL -> "◐ ${ir.konkur.planner.ui.components.Pct.ofInt(b.donePct)}"; BlockStatus.MISSED -> "✗"; else -> if (b.notify) "" else "بی‌صدا" },
                    Modifier.weight(0.9f), color = statusColor(b), textAlign = TextAlign.Center)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            if (b.breakAfter > 0) Text("استراحت ${Fa.duration(b.breakAfter)}", Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow).padding(4.dp),
                textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun VerticalTimeline(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, isToday: Boolean, onStart: (BlockEntity) -> Unit, onLog: (BlockEntity) -> Unit) {
    val k = LocalK.current
    LazyColumn(contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 100.dp)) {
        items(blocks, key = { it.id }) { b ->
            val c = subjectColor(b.subjectId)
            val past = isToday && b.end <= minute
            Row(Modifier.height(IntrinsicSize.Min)) {
                Column(Modifier.width(56.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(Fa.clockIso(b.start), style = MaterialTheme.typography.labelLarge, color = c.ink())
                    Box(Modifier.padding(vertical = 4.dp).size(14.dp).clip(CircleShape).background(if (b.logged) statusColor(b) else c))
                    Box(Modifier.width(2.dp).weight(1f).clip(RoundedCornerShape(2.dp)).background(c.copy(alpha = 0.35f)))
                    Text(Fa.clockIso(b.end), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f).padding(bottom = 10.dp).let { if (past && !b.logged) it else it }) {
                    BlockCard(vm, b, minute, isToday, compact = true, onStart = onStart, onLog = onLog)
                }
            }
            if (b.breakAfter > 0) Row(Modifier.padding(start = 0.dp, bottom = 8.dp)) {
                Spacer(Modifier.width(64.dp)); Text("استراحت ${Fa.duration(b.breakAfter)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun HorizontalTimeline(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, isToday: Boolean, onLog: (BlockEntity) -> Unit) {
    val startH = (blocks.minOf { it.start } / 60).coerceAtMost(23)
    val endH = ((blocks.maxOf { it.end } + 59) / 60).coerceAtMost(24)
    val pxPerMin = 2.2f
    val k = LocalK.current
    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize().padding(top = 12.dp)) {
        Text("به چپ و راست بکش؛ هر خانه یک ساعت است.", Modifier.padding(horizontal = 18.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(Modifier.fillMaxWidth().horizontalScroll(scroll).padding(16.dp)) {
            val totalW = ((endH - startH) * 60 * pxPerMin).dp
            Column(Modifier.width(totalW)) {
                Box(Modifier.fillMaxWidth().height(24.dp)) {
                    for (h in startH..endH) Text(Fa.digits("%02d".format(h)), Modifier.offset(x = ((h - startH) * 60 * pxPerMin).dp), style = MaterialTheme.typography.labelSmall)
                }
                Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceContainerLow)) {
                    for (h in startH..endH) Box(Modifier.offset(x = ((h - startH) * 60 * pxPerMin).dp).width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
                    blocks.forEach { b ->
                        val c = subjectColor(b.subjectId)
                        Column(Modifier.offset(x = ((b.start - startH * 60) * pxPerMin).dp).padding(vertical = 14.dp).width((b.minutes * pxPerMin).dp).fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp)).background(calmTint(c)).clickable { onLog(b) }.padding(8.dp)) {
                            val on = MaterialTheme.colorScheme.onSurface
                            Text(blockName(vm, b), color = on, style = MaterialTheme.typography.labelLarge, maxLines = 2)
                            Text(Fa.range(b.start, b.end), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            if (b.logged) Text(pillText(b), color = on, style = MaterialTheme.typography.labelSmall)
                            else if (ir.konkur.planner.data.SuspectStore.open(androidx.compose.ui.platform.LocalContext.current, b.id) != null)
                                Text(ir.konkur.planner.data.ReportGate.LABEL, color = on, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    if (isToday && minute in startH * 60..endH * 60) Box(Modifier.offset(x = ((minute - startH * 60) * pxPerMin).dp).width(2.dp).fillMaxHeight().background(k.danger))
                }
            }
        }
        LaunchedEffect(Unit) { if (isToday) scroll.scrollTo(((minute - startH * 60 - 60).coerceAtLeast(0) * pxPerMin * 2.5f).toInt()) }
    }
}

/** 7-day grid: columns are days (Saturday on the right), rows are hours. */
@Composable
private fun WeekGrid(vm: MainViewModel, anyDay: Long, onDay: (Long) -> Unit, onLog: (BlockEntity) -> Unit) {
    val ld = LocalDate.ofEpochDay(anyDay)
    val sat = ir.konkur.planner.data.WeekStart.startOf(anyDay)   // the host's «شروع هفته»
    var weekStart by remember(sat) { mutableLongStateOf(sat) }
    val blocks by vm.blocksRange(weekStart, weekStart + 6).collectAsStateWithLifecycle(emptyList())
    val byDay = blocks.groupBy { it.epochDay }
    val startH = (blocks.minOfOrNull { it.start } ?: 8 * 60) / 60
    val endH = (((blocks.maxOfOrNull { it.end } ?: 22 * 60) + 59) / 60).coerceAtMost(24)
    val hourH = 54.dp
    val k = LocalK.current
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ weekStart -= 7 }) { Icon(Icons.Filled.ChevronRight, "هفته‌ی قبل") }
            Text("${Fa.date(weekStart, false)} تا ${Fa.date(weekStart + 6)}", Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleSmall)
            IconButton({ weekStart += 7 }) { Icon(Icons.Filled.ChevronLeft, "هفته‌ی بعد") }
        }
        Row(Modifier.fillMaxWidth().padding(start = 40.dp, end = 8.dp)) {
            for (i in 0..6) {
                val d = weekStart + i
                Column(Modifier.weight(1f).clickable { onDay(d) }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(Fa.weekdayShort(LocalDate.ofEpochDay(d).dayOfWeek), style = MaterialTheme.typography.labelMedium, color = if (d == vm.today()) k.grad1 else MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Fa.digits(ir.konkur.engine.JalaliDate.ofEpochDay(d).day), style = MaterialTheme.typography.titleSmall, color = if (d == vm.today()) k.grad1 else MaterialTheme.colorScheme.onSurface)
                    Text(Fa.durationShort(byDay[d].orEmpty().sumOf { it.minutes }), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Row(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 90.dp)) {
            // hours axis lives on the right (start) in RTL
            Column(Modifier.width(40.dp)) { for (h in startH until endH) Box(Modifier.height(hourH)) { Text(Fa.digits("%02d".format(h)), style = MaterialTheme.typography.labelSmall) } }
            Row(Modifier.weight(1f).padding(end = 8.dp)) {
                for (i in 0..6) {
                    val d = weekStart + i
                    Box(Modifier.weight(1f).height(hourH * (endH - startH)).padding(horizontal = 1.dp)
                        .clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceContainer)) {
                        byDay[d].orEmpty().forEach { b ->
                            val c = subjectColor(b.subjectId)
                            Box(Modifier.offset(y = hourH * ((b.start - startH * 60) / 60f)).fillMaxWidth().height(hourH * (b.minutes / 60f))
                                .padding(1.dp).clip(RoundedCornerShape(8.dp)).background(if (b.logged) statusColor(b).fill() else c)
                                .clickable { onLog(b) }.padding(2.dp)) {
                                Text(blockName(vm, b), color = Color.White, style = MaterialTheme.typography.labelSmall, maxLines = 3, overflow = TextOverflow.Clip)
                            }
                        }
                    }
                }
            }
        }
    }
}
