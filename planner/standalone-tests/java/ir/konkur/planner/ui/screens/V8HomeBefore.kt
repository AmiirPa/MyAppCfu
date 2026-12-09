// TEST-ONLY copy of the v8 Home (HomeScreenBeforeV9, /workspace/work/bak_ui/HomeScreen.kt 14:20) for the row-50 «before» screenshots; not shipped.
package ir.konkur.planner.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.R
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.data.Quotes
import ir.konkur.planner.data.ShortText
import ir.konkur.planner.notify.CheckIn
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import androidx.compose.ui.graphics.lerp
import ir.konkur.planner.ui.theme.ink
import ir.konkur.planner.ui.theme.inkOnTint
import ir.konkur.planner.ui.theme.fill
import ir.konkur.planner.ui.theme.subjectColor
import kotlinx.coroutines.delay
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

@Composable
private fun rememberNowV8(periodMs: Long = 1000): State<LocalDateTime> {
    val s = remember { mutableStateOf(LocalDateTime.now()) }
    // battery: ticks only while the screen is visible (STARTED), never in the background
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    LaunchedEffect(periodMs, owner) {
        owner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
            while (true) { s.value = LocalDateTime.now(); delay(periodMs - System.currentTimeMillis() % periodMs) }
        }
    }
    return s
}

@Composable
private fun DayModeBarV8(vm: MainViewModel, day: Long, @Suppress("UNUSED_PARAMETER") showLayoutMode: Boolean = false) {
    var from by remember(day, vm.planVersion) { mutableStateOf<Int?>(null) }
    LaunchedEffect(day, vm.planVersion) { from = vm.dayStartMinute(day) }
    var pick by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Segmented(listOf("start", "now", "at"), if (from == null) "start" else if (pick) "at" else "now",
            { when (it) { "start" -> "از اول روز"; "now" -> "از الان"; else -> from?.let { m -> "از ${Fa.clock(m)}" } ?: "از یه ساعت دیگه" } },
            icon = { when (it) { "start" -> Icons.Filled.WbTwilight; "now" -> Icons.Filled.Bolt; else -> Icons.Filled.Schedule } }) { m ->
            when (m) { "start" -> vm.startDayAt(null); "now" -> vm.startDayAt(-1); else -> pick = true }
        }
    }
    if (pick) TimePickerDialog("شروع برنامه از ساعت", from ?: (java.time.LocalTime.now().let { it.hour * 60 + it.minute }), onDismiss = { pick = false }) {
        pick = false; vm.startDayAt(it)
    }
}

/** tiny one-tap questions; hidden when nothing needs asking. */
@Composable
private fun CheckInCardsV8(vm: MainViewModel, a: ir.konkur.planner.data.AppPrefs, today: Long) {
    val qs = remember(a.checkinAnswers, today, a.checkins) {
        listOfNotNull(CheckIn.question(a, today)?.let { today to it }, CheckIn.question(a, today + 1)?.let { today + 1 to it },
            CheckIn.hoursQuestion(a, today)?.let { today to it })
    }
    var hidden by remember { mutableStateOf(setOf<String>()) }
    qs.filter { "${it.second.key}:${it.first}" !in hidden }.take(1).forEach { (day, q) ->
        Spacer(Modifier.height(10.dp))
        KCard(Modifier.fillMaxWidth(), padding = 14.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AutoText(q.text, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                IconButton({ hidden = hidden + "${q.key}:$day" }, Modifier.size(32.dp)) { Icon(Icons.Filled.Close, "بعداً", Modifier.size(18.dp)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                q.options.forEach { (label, value) ->
                    FilledTonalButton({ vm.checkIn(q.key, day, value) }, Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { AutoText(label) }
                }
            }
        }
    }
}

@Composable
private fun QuoteCardV8(vm: MainViewModel, go: (String) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    var q by remember { mutableStateOf(Quotes.current(ctx, "home")) }
    LaunchedEffect(Unit) { if (q == null) q = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { Quotes.next(ctx, app?.quoteFilter ?: "random", true, "home") } }
    val cur = q ?: return
    val scope = rememberCoroutineScope()
    KCard(Modifier.fillMaxWidth(), onClick = { go("quotes") }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill(cur.typeFa, MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            IconButton({ scope.launch(kotlinx.coroutines.Dispatchers.Default) { q = Quotes.next(ctx, app?.quoteFilter ?: "random", true, "home") } }, Modifier.size(34.dp)) {
                Icon(Icons.Filled.Refresh, "بعدی", Modifier.size(20.dp))
            }
        }
        AnimatedContent(cur, transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) }, label = "q") { qq ->
            Column {
                if (app?.quoteArabic != false && !qq.ar.isNullOrBlank())
                    Text(qq.ar!!, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
                if (qq.isPoem) qq.misras.forEach { m -> AutoText(m, Modifier.fillMaxWidth().padding(top = 4.dp), style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, minScale = 0.7f) }
                else Text(qq.fa, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 4.dp))
                Quotes.sourceLine(qq).takeIf { it.isNotBlank() }?.let {
                    AutoText("— $it", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}


@Composable
private fun CountdownCardV8(vm: MainViewModel, nowState: State<LocalDateTime>, examMinute: Int) {
    val now = nowState.value
    val kd = vm.konkurDay()
    val target = LocalDate.ofEpochDay(kd).atStartOfDay().plusMinutes(examMinute.toLong())
    val secs = java.time.Duration.between(now, target).seconds.coerceAtLeast(0)
    val days = secs / 86400; val hours = (secs % 86400) / 3600; val mins = (secs % 3600) / 60
    KCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Filled.Flag, LocalK.current.grad2)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                AutoText("تا کنکور", style = MaterialTheme.typography.titleMedium)
                AutoText(Fa.date(kd), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(days to "روز", hours to "ساعت", mins to "دقیقه").forEach { (v, l) ->
                Column(Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(LocalK.current.softGradient).padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedContent(v, transitionSpec = { slideInVertically { -it } + fadeIn() togetherWith slideOutVertically { it } + fadeOut() }, label = "cd") {
                        AutoText(Fa.digits(it), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    AutoText(l, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun NowNextCardV8(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, secState: State<LocalDateTime>, onStart: (BlockEntity) -> Unit, onLog: (BlockEntity) -> Unit, onFocus: (Long) -> Unit,
                        onFromNow: () -> Unit = {}) {
    val k = LocalK.current
    val running = blocks.firstOrNull { it.status == BlockStatus.PENDING && it.actualStart != null }
    val next = running ?: blocks.firstOrNull { it.status == BlockStatus.PENDING && it.end > minute }
    // v6: «تمام شد» only when every session of today is logged; sessions whose time passed unlogged are offered for
    // a one-tap log (خواندم / ناقص موند / نخواندم) or a fresh lay-out from now — never «done» while work remains.
    val unlogged = blocks.filter { it.status == BlockStatus.PENDING && it.end <= minute && it.actualStart == null }
    KCard(Modifier.fillMaxWidth(), padding = 18.dp) {
        if (next == null) {
            if (blocks.isEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.WbSunny, k.grad1); Spacer(Modifier.width(10.dp))
                    Column { AutoText("امروز روز استراحت است", style = MaterialTheme.typography.titleMedium); AutoText("اگر وقت داری از «بیشتر» زمان اضافه کن.", style = MaterialTheme.typography.bodySmall) }
                }
            } else if (unlogged.isNotEmpty()) {
                val b = unlogged.first()
                AutoText("${Fa.digits(unlogged.size)} جلسه هنوز ثبت نشده", style = MaterialTheme.typography.labelLarge, color = k.warning)
                Text(blockName(vm, b), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 4.dp))
                AutoText(Fa.range(b.start, b.end), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                QuickLogRowV8(vm, b, onLog)
                if (minute < 23 * 60) TextButton(onFromNow, Modifier.fillMaxWidth()) { AutoText("بقیه را از همین الان بچین") }
            } else {
                // v6: «کارهای اصلی امروز انجام شد» while the evening still has time: light optional extras
                val prof = vm.profile.value
                val limit = prof?.let { ir.konkur.engine.SleepRules.bedLimit(it) } ?: (22 * 60)
                val timeLeft = limit - minute
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Celebration, k.success); Spacer(Modifier.width(10.dp))
                    Column {
                        AutoText(if (timeLeft >= 30) "کارهای اصلی امروز انجام شد" else "کارهای امروز تمام شد", style = MaterialTheme.typography.titleMedium)
                        AutoText(if (timeLeft >= 30) "آفرین! اگر حوصله داری یکی از این‌ها، وگرنه استراحت." else "آفرین! استراحت کن و برای فردا آماده شو.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (timeLeft >= 30) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton({ vm.extraTime(15) }, Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { AutoText("مرور سبک ۱۵ دقیقه") }
                        OutlinedButton({ vm.extraTime(20) }, Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { AutoText("تست کوتاه ۲۰ دقیقه") }
                    }
                }
                val tomorrow by vm.blocksOf(vm.today() + 1).collectAsStateWithLifecycle(emptyList())
                tomorrow.firstOrNull()?.let { t ->
                    AutoText("فردا از ساعت ${Fa.clock(t.start)}: ${blockName(vm, t)}", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 10.dp))
                }
            }
            return@KCard
        }
        val color = subjectColor(next.subjectId)
        val ps = remember(next.id) { vm.portions(next) }
        val short = remember(next.id) { next.shortDetail ?: ShortText.block(ps) }
        if (running != null) {
            secState.value // tick every second
            val elapsed = ((System.currentTimeMillis() - running.actualStart!!) / 1000).coerceAtLeast(0)
            val total = running.minutes * 60L
            val left = (total - elapsed).coerceAtLeast(0)
            AutoText("در حال مطالعه", style = MaterialTheme.typography.labelLarge, color = k.running)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(blockName(vm, running), style = MaterialTheme.typography.headlineSmall)
                    Text(short, style = MaterialTheme.typography.bodySmall, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    AutoText("${Fa.duration((elapsed / 60).toInt())} از ${Fa.duration(running.minutes)}", style = MaterialTheme.typography.titleSmall, color = color)
                }
                Spacer(Modifier.width(12.dp))
                BoxWithConstraints(Modifier.widthIn(max = 116.dp)) {
                    val ring = 104.dp
                    ProgressRing((elapsed.toFloat() / total).coerceIn(0f, 1f), ring, 9.dp) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                AutoText(if (left >= 3600) Fa.clockSeconds(left) else Fa.digits("%02d:%02d".format(left / 60, left % 60)),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), textAlign = TextAlign.Center)
                            }
                            AutoText("مانده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GradientButton("پایان و ثبت", Modifier.weight(1f), Icons.Filled.Check) { onLog(running) }
                FilledTonalButton({ onFocus(running.id) }, Modifier.height(56.dp)) { Icon(Icons.Filled.CenterFocusStrong, null); Spacer(Modifier.width(4.dp)); AutoText("تمرکز") }
            }
        } else {
            val startsIn = next.start - minute
            val firstOfDay = blocks.none { it.logged || it.actualStart != null } && next.id == blocks.first().id
            AutoText(when {
                startsIn <= 0 -> "الان وقت این جلسه است"
                firstOfDay && startsIn > 60 -> "برنامه‌ی امروز از ساعت ${Fa.clock(next.start)} شروع می‌شود"
                else -> "جلسه‌ی بعدی، ${Fa.duration(startsIn)} دیگر"
            }, style = MaterialTheme.typography.labelLarge, color = color.ink())
            Text(blockName(vm, next), style = MaterialTheme.typography.headlineSmall)
            AutoText("${Fa.range(next.start, next.end)}، ${Fa.duration(next.minutes)}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(short, style = MaterialTheme.typography.bodySmall, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(14.dp))
            val pulse = rememberInfiniteTransition(label = "p").animateFloat(1f, if (startsIn <= 0) 1.03f else 1f,
                infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "s")
            GradientButton(if (startsIn > 15) "همین حالا شروع کن" else "شروع", Modifier.fillMaxWidth().scale(pulse.value), Icons.Filled.PlayArrow, height = 60.dp) { onStart(next) }
            if (unlogged.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                AutoText("ثبت جلسه‌ی قبل: ${blockName(vm, unlogged.last())}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                QuickLogRowV8(vm, unlogged.last(), onLog)
            }
        }
    }
}

/** v6: one-tap log — «ناقص موند» opens the sheet for how much was read */
@Composable
private fun QuickLogRowV8(vm: MainViewModel, b: BlockEntity, onLog: (BlockEntity) -> Unit) {
    val k = LocalK.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilledTonalButton({ vm.log(b.id, ir.konkur.planner.data.LogInput(ir.konkur.planner.data.ReadStatus.FULL)) }, Modifier.weight(1f),
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = k.success.copy(alpha = 0.18f)), contentPadding = PaddingValues(horizontal = 4.dp)) { AutoText("خواندم") }
        FilledTonalButton({ onLog(b) }, Modifier.weight(1f),
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = k.warning.copy(alpha = 0.18f)), contentPadding = PaddingValues(horizontal = 4.dp)) { AutoText("ناقص موند") }
        FilledTonalButton({ vm.log(b.id, ir.konkur.planner.data.LogInput(ir.konkur.planner.data.ReadStatus.NONE)) }, Modifier.weight(1f),
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = k.danger.copy(alpha = 0.15f)), contentPadding = PaddingValues(horizontal = 4.dp)) { AutoText("نخواندم") }
    }
}

/** v6: one calm row per session — time, subject, what to do */
@Composable
private fun TodayRowV8(vm: MainViewModel, b: BlockEntity, minute: Int, onTap: (BlockEntity) -> Unit) {
    val c = subjectColor(b.subjectId)
    val now = b.start <= minute && b.end > minute && !b.logged
    val past = b.end <= minute || b.logged
    val what = remember(b.id, b.shortDetail) { b.shortDetail ?: ShortText.block(vm.portions(b)) }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
        .background(if (now) c.copy(alpha = 0.10f) else Color.Transparent)
        .tap { onTap(b) }.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(64.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            AutoText(Fa.clockIso(b.start), style = MaterialTheme.typography.titleSmall, color = if (past) MaterialTheme.colorScheme.onSurfaceVariant else c)
            AutoText(Fa.duration(b.minutes), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(Modifier.padding(horizontal = 10.dp).size(width = 4.dp, height = 36.dp).clip(RoundedCornerShape(2.dp)).background(if (b.logged) statusColor(b) else c))
        Column(Modifier.weight(1f)) {
            Text(blockName(vm, b), style = MaterialTheme.typography.titleSmall, maxLines = 2, color = if (past && !now) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
            if (what.isNotBlank()) Text(what, style = MaterialTheme.typography.bodySmall, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (b.logged) {
            Spacer(Modifier.width(6.dp))
            Icon(when (b.status) { BlockStatus.DONE -> Icons.Filled.CheckCircle; BlockStatus.PARTIAL -> Icons.Filled.Timelapse; else -> Icons.Filled.RemoveCircleOutline }, statusText(b), tint = statusColor(b))
        }
    }
}

/** v6: compact date + clock (the big hero took half the screen) */
@Composable
private fun CompactClockV8(vm: MainViewModel, nowState: State<LocalDateTime>) {
    val now = nowState.value
    val today = now.toLocalDate().toEpochDay()
    KCard(Modifier.fillMaxWidth(), gradient = true, padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                AutoText(Fa.dateWithWeekday(today), style = MaterialTheme.typography.titleSmall, color = Color.White)
                vm.holidays()[today]?.let { AutoText(Fa.text(it), style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.9f)) }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(Fa.digits("%02d:%02d".format(now.hour, now.minute)), fontSize = 38.sp, fontWeight = FontWeight.Black, color = Color.White, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun TodayProgressV8(vm: MainViewModel, blocks: List<BlockEntity>, streak: Int) {
    val planned = blocks.sumOf { it.minutes }
    val done = blocks.sumOf { it.minutes * it.donePct / 100 }
    val tests = blocks.sumOf { b -> vm.portions(b).filter { it.kind.isTest }.sumOf { it.tests ?: 0 } }
    val k = LocalK.current
    KCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(if (planned == 0) 0f else done.toFloat() / planned, 100.dp, 10.dp) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    AutoText(Fa.percent(if (planned == 0) 0.0 else done.toDouble() / planned), style = MaterialTheme.typography.titleLarge)
                    AutoText("امروز", style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("برنامه", Fa.duration(planned), null, k.grad1, Modifier.weight(1f))
                    StatTile("انجام", Fa.duration(done), null, k.success, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("تست", Fa.digits(tests), null, k.warning, Modifier.weight(1f))
                    StatTile("زنجیره", Fa.digits(streak), null, k.grad2, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun QuickActionsV8(go: (String) -> Unit, onAdjust: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(
            Triple("وقت امروز", Icons.Filled.MoreTime, onAdjust),
            Triple("خروجی PDF", Icons.Filled.PictureAsPdf, { go("pdf") }),
            Triple("کتاب‌ها", Icons.Filled.MenuBook, { go("books") })
        ).forEach { (t, ic, f) ->
            KCard(Modifier.weight(1f), onClick = f, padding = 12.dp) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    IconBadge(ic); Spacer(Modifier.height(6.dp))
                    AutoText(t, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                }
            }
        }
    }
}


/** v9 checklist 6: «وقت تا کنکور» — the engine's own lines, unchanged (pass-1 %, lessons fully read, hours/day). */
@Composable
private fun HonestCardV8(lines: List<String>) {
    KCard(Modifier.fillMaxWidth(), padding = 14.dp) {
        AutoText("وقت تا کنکور، بدون تعارف", style = MaterialTheme.typography.titleSmall)
        lines.forEach { Text(Fa.text(it), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp)) }
    }
}

/** v9 row 50: the block after the current one, one line (Home shows «الان» and «بعدی», nothing else) */
@Composable
private fun NextAfterCardV8(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int) {
    val cur = blocks.firstOrNull { it.status == BlockStatus.PENDING && it.actualStart != null } ?: blocks.firstOrNull { it.status == BlockStatus.PENDING && it.end > minute } ?: return
    val nx = blocks.filter { it.status == BlockStatus.PENDING && it.id != cur.id && it.start >= cur.start }.minByOrNull { it.start } ?: return
    Spacer(Modifier.height(10.dp))
    KCard(Modifier.fillMaxWidth(), padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(subjectColor(nx.subjectId)))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                AutoText("بعدی، ساعت ${Fa.clock(nx.start)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                AutoText(blockName(vm, nx), style = MaterialTheme.typography.titleSmall)
            }
            AutoText(Fa.duration(nx.minutes), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * v9 rows 44 + 42 + 45: «امروز X ساعت و Y دقیقه تا وقت خواب» from the bedtime setting, the planned time still left vs that
 * time, the «وقت این جلسه داره تموم میشه / گذشته» warnings, and the one big «از الان شروع کردم» button.
 */
@Composable
private fun TimeLeftCardV8(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, profile: ir.konkur.engine.UserProfile?, onStartedNow: () -> Unit) {
    val bed = profile?.let { ir.konkur.engine.SleepRules.bedtime(it) } ?: return
    val items = blocks.map { ir.konkur.planner.data.DayTime.Item(it.start, it.end, it.status == BlockStatus.PENDING, it.actualStart != null, blockName(vm, it)) }
    TimeLeftContentV8(items, minute, bed, onStartedNow)
}

/** stateless (screenshots / tests) */
@Composable
private fun TimeLeftContentV8(items: List<ir.konkur.planner.data.DayTime.Item>, minute: Int, bed: Int, onStartedNow: () -> Unit) {
    val k = LocalK.current
    val dt = ir.konkur.planner.data.DayTime
    val warn = dt.warnings(items, minute, bed)
    val short = warn.any { it.kind == "day" }
    KCard(Modifier.fillMaxWidth(), padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Bedtime, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            AutoText(dt.bedLine(minute, bed), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        }
        dt.dayLine(items, minute, bed)?.let {
            Text(it, Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodyMedium,
                color = if (short) k.warning.ink() else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        warn.filter { it.kind != "day" }.take(2).forEach { w ->
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(if (w.kind == "ending") Icons.Filled.HourglassBottom else Icons.Filled.Schedule, null, Modifier.size(18.dp), tint = k.warning.ink())
                Spacer(Modifier.width(6.dp))
                Text(listOfNotNull(w.title, w.text).joinToString("، "), style = MaterialTheme.typography.bodySmall, color = k.warning.ink())
            }
        }
        if (dt.untilBed(minute, bed) > 0 && items.any { it.pending }) {
            Spacer(Modifier.height(12.dp))
            GradientButton("از الان شروع کردم", Modifier.fillMaxWidth(), Icons.Filled.PlayArrow, height = 54.dp) { onStartedNow() }
            AutoText("بقیه‌ی امروز از همین الان تا وقت خواب چیده می‌شه", Modifier.fillMaxWidth().padding(top = 6.dp), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

/** TEMPORARY (v9 row 50 before/after screenshots only): the v8 Home as it was; removed after the shot */
@Composable
fun HomeScreenV8Before(vm: MainViewModel, go: (String) -> Unit) {
    val today = remember { mutableLongStateOf(vm.today()) }
    val secState = rememberNowV8()
    val now by rememberNowV8(30_000)
    LaunchedEffect(now.toLocalDate()) { today.longValue = now.toLocalDate().toEpochDay() }
    val blocks by vm.blocksOf(today.longValue).collectAsStateWithLifecycle(emptyList())
    val profile by vm.profile.collectAsStateWithLifecycle()
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    val unseen by vm.unseen.collectAsStateWithLifecycle()
    val d = vm.dashboard
    var logFor by remember { mutableStateOf<BlockEntity?>(null) }
    var adjust by remember { mutableStateOf(false) }
    val minute = now.hour * 60 + now.minute
    val wide = LocalConfiguration.current.screenWidthDp >= 720

    LaunchedEffect(vm.planVersion) { vm.refreshDashboard() }

    // v6: calm Today — one clear «now / next» card, then a simple list of today's sessions; everything else is
    // folded under «بیشتر» so a student opening the app sees only what to do next.
    var more by rememberSaveable { mutableStateOf(false) }
    val kd = vm.konkurDay()
    val daysLeft = (kd - today.longValue).coerceAtLeast(0)
    val main: @Composable ColumnScope.() -> Unit = {
        CompactClockV8(vm, secState)
        Spacer(Modifier.height(12.dp))
        NowNextCardV8(vm, blocks, minute, secState, onStart = { b -> vm.start(b.id) { go("focus/${b.id}") } }, onLog = { logFor = it }, onFocus = { go("focus/$it") },
            onFromNow = { vm.startDayAt(-1) })
        // v6: calm sleep guard — a change / overrun pushed a session into sleep time
        val limit = profile?.let { ir.konkur.engine.SleepRules.bedLimit(it) }
        val wake = profile?.wakeMinute ?: 0
        if (limit != null && blocks.any { it.status == BlockStatus.PENDING && (it.end > limit || it.start < wake) }) {
            Spacer(Modifier.height(10.dp))
            KCard(Modifier.fillMaxWidth(), padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Bedtime, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(8.dp))
                    Text(ir.konkur.engine.SleepRules.WARNING, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
                FilledTonalButton({ vm.moveSleepOverflow() }, Modifier.fillMaxWidth().padding(top = 8.dp)) { AutoText("آره، بره فردا") }
            }
        }
        app?.let { a -> CheckInCardsV8(vm, a, today.longValue) }
        // v9 checklist 6: the plan's honest shortfall lines, always visible (not folded under «بیشتر»)
        val honest = remember(vm.planVersion) { runCatching { ir.konkur.planner.data.HonestLines.of(vm.repo.meta().warnings) }.getOrDefault(emptyList()) }
        if (honest.isNotEmpty()) { Spacer(Modifier.height(10.dp)); HonestCardV8(honest) }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            AutoText("برنامه‌ی امروز", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            if (blocks.isNotEmpty()) AutoText("${Fa.digits(blocks.size)} جلسه، ${Fa.duration(blocks.sumOf { it.minutes })}", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (blocks.isNotEmpty()) {
            // v6: «امروز X٪ از برنامه» by minutes and by sessions
            val planned = blocks.sumOf { it.minutes }
            val done = blocks.sumOf { it.minutes * it.donePct / 100 }
            val doneN = blocks.count { it.status == BlockStatus.DONE }
            AutoText("امروز ${Fa.percent(if (planned == 0) 0.0 else done.toDouble() / planned)} از برنامه، ${Fa.duration(done)} از ${Fa.duration(planned)}، ${Fa.digits(doneN)} از ${Fa.digits(blocks.size)} جلسه",
                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 2.dp))
        }
        Spacer(Modifier.height(8.dp))
        if (blocks.isEmpty()) EmptyState(Icons.Outlined.EventAvailable, "امروز جلسه‌ای نداری", vm.holidays()[today.longValue]?.let { "تعطیل: ${Fa.text(it)}" } ?: "روز استراحت است.")
        else KCard(Modifier.fillMaxWidth(), padding = 6.dp) {
            blocks.forEachIndexed { i, b ->
                TodayRowV8(vm, b, minute) { logFor = it }
                if (i < blocks.lastIndex) {
                    // v6: every gap is named — the planned break, or the time between windows (meal, rest, commute)
                    val gap = blocks[i + 1].start - b.end
                    val label = when {
                        gap <= 0 -> null
                        gap <= maxOf(b.breakAfter, 15) -> "استراحت ${Fa.duration(gap)}"
                        else -> "${Fa.clock(b.end)} تا ${Fa.clock(blocks[i + 1].start)} · شام، استراحت یا کارهای روزانه"
                    }
                    if (label != null) AutoText(label, Modifier.fillMaxWidth().padding(vertical = 4.dp), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                    else HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedButton({ more = !more }, Modifier.fillMaxWidth()) {
            Icon(if (more) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null); Spacer(Modifier.width(6.dp))
            AutoText(if (more) "بستن" else "بیشتر: توقف، پیشرفت امروز، جمله‌ی روز")
        }
        AnimatedVisibility(more) {
            Column {
                Spacer(Modifier.height(12.dp))
                DayModeBarV8(vm, today.longValue)
                Spacer(Modifier.height(6.dp))
                PauseRow(go)
                BacklogCards(go)
                Spacer(Modifier.height(12.dp))
                TodayProgressV8(vm, blocks, d?.streak ?: 0)
                d?.warnings?.takeIf { it.isNotEmpty() }?.let { ws ->
                    Spacer(Modifier.height(12.dp))
                    KCard(Modifier.fillMaxWidth()) {
                        AutoText("قدم بعدی", style = MaterialTheme.typography.titleSmall)
                        ws.take(2).forEach { Text(Fa.text(it), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp)) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                QuoteCardV8(vm, go)
                Spacer(Modifier.height(12.dp))
                QuickActionsV8(go, onAdjust = { adjust = true })
                Spacer(Modifier.height(12.dp))
                CountdownCardV8(vm, secState, profile?.examStartMinute ?: 480)
            }
        }
        Spacer(Modifier.height(90.dp))
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            AppLogo(40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                val h = now.hour
                AutoText((if (h < 5) "شب بخیر" else if (h < 12) "صبح بخیر" else if (h < 17) "روز بخیر" else "عصر بخیر") + (profile?.name?.takeIf { it.isNotBlank() }?.let { "، $it" } ?: ""),
                    style = MaterialTheme.typography.titleLarge)
                AutoText("${Fa.digits(daysLeft.toInt())} روز تا کنکور", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            var ring by remember { mutableStateOf(false) }
            LaunchedEffect(unseen) { ring = false; delay(300); ring = unseen > 0 }
            BadgedBox(badge = { if (unseen > 0) Badge { Text(Fa.digits(unseen.coerceAtMost(99))) } }) {
                FilledTonalIconButton({ go("blocked") }) { AvdIcon(R.drawable.avd_bell, ring, contentDescription = "اعلان‌های نگه‌داشته") }
            }
        }
        if (wide) Column(Modifier.widthIn(max = 640.dp).align(Alignment.CenterHorizontally), content = main) else main()
    }
    logFor?.let { b -> LogSheet(vm, b) { logFor = null } }
    if (adjust) DayAdjustDialog(vm) { adjust = false }
}
