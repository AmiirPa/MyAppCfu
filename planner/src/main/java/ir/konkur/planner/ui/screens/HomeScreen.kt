package ir.konkur.planner.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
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
import ir.konkur.planner.ui.theme.ink
import ir.konkur.planner.ui.theme.subjectColor
import kotlinx.coroutines.delay
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

/*
 * v15 «امروز» — redesigned from scratch on the user's design kit design system (advanced-modern-ui, condensed Android skill), after
 * «قبلا خیلی بهتر بود، واضح بود همه چی». The screen is now three calm layers, top to bottom:
 *   1. header (greeting, date · days to Konkur, bell) and ONE now/next hero card — the only primary action on the screen;
 *   2. the line to bedtime and «برنامه‌ی امروز» as a clean timeline (time · rail · session) with one progress bar;
 *   3. everything else folded under «بیشتر» (two segments «یادآوری» / «ابزار»), nothing removed.
 * Neutrals + ONE accent (the theme primary), subject colours only as small dots, semantic colours only for meaning.
 * Cards radius 12 (hero 16), true 1px hairlines, spring press feedback, numbers by tween, skeleton while the day loads.
 */

@Composable
fun rememberNow(periodMs: Long = 1000): State<LocalDateTime> {
    val s = remember { mutableStateOf(LocalDateTime.now()) }
    // host «حالت هانوفر» (گوشی ساده): هیچ ساعت ثانیه‌ای؛ کارت‌ها دقیقه نشان می‌دهند و هر دقیقه تازه می‌شوند
    @Suppress("NAME_SHADOWING") val periodMs = if (ir.konkur.planner.bridge.plannerCompact()) maxOf(periodMs, 60_000L) else periodMs
    // battery: ticks only while the screen is visible (STARTED), never in the background
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    LaunchedEffect(periodMs, owner) {
        owner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
            while (true) { s.value = LocalDateTime.now(); delay(periodMs - System.currentTimeMillis() % periodMs) }
        }
    }
    return s
}

/** host «حالت هانوفر»: «۲۴ دقیقه» به‌جای ساعت ثانیه‌شمار (رو به بالا گرد، تا صفر نشان ندهد وقتی هنوز ثانیه‌ای مانده) */
internal fun minutesLeftText(leftSeconds: Long): String {
    val m = (leftSeconds.coerceAtLeast(0) + 59) / 60
    return if (m >= 60) Fa.digits("%d:%02d".format(m / 60, m % 60)) else Fa.digits(m.toString())
}

/* ------------------------------------------------------------------ local tokens (all from the theme, no ad-hoc hex) */

private val R_HERO = 16.dp
@Composable private fun text2(): Color = v14Text2()
@Composable private fun t1Style() = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp)
@Composable private fun titleStyle() = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
@Composable private fun bodyStyle() = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 22.sp)
@Composable private fun captionStyle() = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium)

@Composable
fun HomeScreen(vm: MainViewModel, go: (String) -> Unit) {
    val today = remember { mutableLongStateOf(vm.today()) }
    val secState = rememberNow()
    val now by rememberNow(30_000)
    LaunchedEffect(now.toLocalDate()) { today.longValue = now.toLocalDate().toEpochDay() }
    val day = today.longValue
    // v15: one Room flow per day (not a fresh one on every recomposition); null until the first emission = loading state
    val blocksFlow: kotlinx.coroutines.flow.Flow<List<BlockEntity>?> = remember(day) { vm.blocksOf(day) }
    val blocksOrNull by blocksFlow.collectAsStateWithLifecycle(null)
    val loading = blocksOrNull == null
    // v15.1 (A): a pending copy sitting on the slot of a session already started with the same title is not shown twice
    val blocks = remember(blocksOrNull) { blocksOrNull.orEmpty().let { bs ->
        val dup = ir.konkur.planner.data.TodayRows.duplicates(bs.map { ir.konkur.planner.data.TodayRows.Stored(it.id, it.start, it.end, it.title,
            it.actualStart != null, it.status == BlockStatus.PENDING) })
        if (dup.isEmpty()) bs else bs.filter { it.id !in dup } } }
    val profile by vm.profile.collectAsStateWithLifecycle()
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    val unseen by vm.unseen.collectAsStateWithLifecycle()
    val d = vm.dashboard
    var logFor by remember { mutableStateOf<BlockEntity?>(null) }
    var adjust by remember { mutableStateOf(false) }
    val minute = now.hour * 60 + now.minute
    val wide = LocalConfiguration.current.screenWidthDp >= 720

    LaunchedEffect(vm.planVersion) { vm.refreshDashboard() }

    var more by rememberSaveable { mutableStateOf(false) }
    var options by rememberSaveable { mutableStateOf(false) }
    var lightAsk by remember { mutableStateOf(false) }
    var customAsk by remember { mutableStateOf(false) }
    val kd = vm.konkurDay()
    val daysLeft = (kd - day).coerceAtLeast(0)
    // the sleep guard waits inside «بیشتر › یادآوری»; the fold row shows a small dot while it does
    val limit = profile?.let { ir.konkur.engine.SleepRules.bedLimit(it) }
    val wake = profile?.wakeMinute ?: 0
    val sleepGuard = limit != null && blocks.any { it.status == BlockStatus.PENDING && (it.end > limit || it.start < wake) }

    val main: @Composable ColumnScope.() -> Unit = {
        // planner repair: whatever stops the session alerts (notifications, exact alarms, background limits), one button
        PermissionCard()
        // 1 · the one clear «now / next» card
        if (loading) HeroSkeleton()
        else NowNextCard(vm, blocks, minute, secState, onStart = { b -> vm.start(b.id) { go("focus/${b.id}") } }, onLog = { logFor = it },
            onFocus = { go("focus/$it") }, onFromNow = { vm.startedNow() })
        // v14.1: «از الان» at sleep time while today still has sessions → the two equal choices (never a dead tap)
        val ss = vm.sleepSuggest
        if (!loading && ss != null && blocks.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            SleepChoiceCard(vm, ss)
        }
        // v15.1 (E, the user): the low-energy swap card «امروز انرژی‌ات کم است» is no longer shown (code kept)
        // 2 · time to bed (one line; tap → the full card with «از الان شروع کردم»)
        Spacer(Modifier.height(12.dp))
        TimeLeftFold(vm, blocks, minute, profile) { vm.startedNow() }
        // calm (the user «دلگیر، شلوغ، در هم برهم»): «روز سبک»، «جلسه‌ی دستی»، «۲۵ دقیقه تمرکز»، «از کِی»، نمای فشرده و
        // «مدل برنامه» moved off the screen into ONE sheet («تنظیمات برنامه», the header's tune button) — nothing removed

        // «برنامه‌ی امروز» — the day as a timeline; v15.1: compact (one line per session, default) or the full rows
        val compact = app?.compactToday ?: true
        // v15.1 (B): the day's routine (مدرسه / تدریس، کلاس شاد، ناهار …) as non-study rows; gaps named from what is really left
        val routine by produceState(emptyList<ir.konkur.planner.data.TodayRows.Busy>(), day, vm.planVersion, app?.onlineSchool) { value = vm.repo.routineItems(day) }
        val rows = remember(blocks, routine) { ir.konkur.planner.data.TodayRows.build(
            blocks.map { ir.konkur.planner.data.TodayRows.Sess(it.id, it.start, it.end, it.breakAfter) }, routine) }
        val planned = PlanTotals.dayMinutes(blocks)
        val doneN = blocks.count { it.status == BlockStatus.DONE }
        Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("برنامه‌ی امروز", style = titleStyle(), maxLines = 1, softWrap = false)
            Spacer(Modifier.width(8.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                // one line: how far along and how long the day is (the session count is not repeated elsewhere)
                if (blocks.isNotEmpty()) AutoText("${Fa.digits(doneN)} از ${Fa.digits(blocks.size)} جلسه · ${Fa.duration(planned)}",
                    style = captionStyle(), color = text2(), singleLine = true)
            }
        }
        if (blocks.isNotEmpty()) {
            val done = blocks.sumOf { it.minutes * it.donePct / 100 }
            V14Progress(if (planned == 0) 0f else done.toFloat() / planned, Modifier.fillMaxWidth().padding(bottom = 12.dp), height = 4.dp)
        }
        when {
            loading -> TimelineSkeleton()
            blocks.isEmpty() -> DayEmpty(vm.holidays()[day])
            else -> AnimatedContent(compact, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) using SizeTransform(clip = false) },
                label = "todayDensity") { c ->
                if (c) TodayCompact(vm, blocks, rows, minute) { logFor = it } else TodayTimeline(vm, blocks, rows, minute) { logFor = it }
            }
        }
        // integration (MyAppCfu): the host app's due spaced reviews for today, without duplicates (bridge c)
        HostReviewsCard(day, vm.planVersion, Modifier.padding(top = 16.dp))

        // 3 · everything secondary, folded
        Spacer(Modifier.height(24.dp))
        MoreRow(more, attention = sleepGuard) { more = !more }
        AnimatedVisibility(more, enter = fadeIn(tween(200)) + expandVertically(spring(dampingRatio = 0.85f, stiffness = 350f)),
            exit = fadeOut(tween(180)) + shrinkVertically(tween(180))) {
            Column {
                Spacer(Modifier.height(12.dp))
                var tab by rememberSaveable { mutableStateOf("notes") }
                V14Segmented(listOf("notes", "tools"), tab, { when (it) { "notes" -> "یادآوری"; else -> "ابزار" } },
                    icon = { when (it) { "notes" -> Icons.Outlined.NotificationsActive; else -> Icons.Outlined.Widgets } }) { tab = it }
                AnimatedContent(tab, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) }, label = "homeTab") { t ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
                        when (t) {
                            "notes" -> {
                                // v6: calm sleep guard — a change / overrun pushed a session into sleep time
                                if (sleepGuard) V14Card(Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Bedtime, null, Modifier.size(22.dp), tint = LocalK.current.warning.ink())
                                        Spacer(Modifier.width(12.dp))
                                        Text(ir.konkur.engine.SleepRules.WARNING, style = bodyStyle(), modifier = Modifier.weight(1f))
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    V14Button("آره، بره فردا", Modifier.fillMaxWidth(), secondary = true) { vm.moveSleepOverflow() }
                                }
                                app?.let { a -> CheckInCards(vm, a, day) }
                                // v9 checklist 6: the plan's honest shortfall lines; v12: meta decoded off the main thread
                                val metaS by vm.meta.collectAsStateWithLifecycle()
                                LaunchedEffect(vm.planVersion) { vm.loadMeta() }
                                val honest = remember(metaS) { metaS?.let { m -> runCatching { ir.konkur.planner.data.HonestLines.of(m.warnings) }.getOrNull() }.orEmpty() }
                                if (honest.isNotEmpty()) HonestCard(honest)
                                d?.warnings?.let { ir.konkur.planner.data.NoHoursPush.clean(it) }?.takeIf { it.isNotEmpty() }?.let { ws ->
                                    V14Card(Modifier.fillMaxWidth()) {
                                        Text("قدم بعدی", style = titleStyle())
                                        ws.take(2).forEach { Text(Fa.text(it), style = bodyStyle(), modifier = Modifier.padding(top = 8.dp)) }
                                    }
                                }
                                PauseRow(go)
                                BacklogCards(go)
                            }
                            else -> {
                                var doubt by remember { mutableStateOf(false) }
                                // v15.1 (E): «چند دقیقه وقت دارم» lives once, in Settings › «زمان و ظرفیت»
                                V14Button("ثبت اشکال", Modifier.fillMaxWidth(), Icons.AutoMirrored.Outlined.HelpOutline, secondary = true, singleLine = true) { doubt = true }
                                if (doubt) DoubtSheet(null) { doubt = false }
                                TodayProgress(vm, blocks, d?.streak ?: 0)
                                QuoteCard(vm, go)
                                CountdownCard(vm, secState, profile?.examStartMinute ?: 480)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(96.dp))
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 16.dp)) {
        val inner: @Composable ColumnScope.() -> Unit = {
            Header(now, profile?.name, daysLeft, day, unseen, vm.holidays()[day], onOptions = { options = true }) { go("blocked") }
            // v10 «پنجره‌های بازشو» off: the «ثبت مشکوک» question waits as a card here instead of opening a sheet by itself
            vm.suspectPending?.let { id ->
                V14Card(Modifier.fillMaxWidth().padding(bottom = 12.dp), onClick = { vm.suspectFor = id }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(LocalK.current.warning))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            AutoText("${ir.konkur.planner.data.ReportGate.LABEL}؛ چند دقیقه خوندی؟", style = titleStyle().copy(fontSize = 15.sp))
                            AutoText("برای ثبت دقیقه‌ی واقعی بزن", style = captionStyle(), color = text2())
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(20.dp), tint = text2())
                    }
                }
            }
            main()
        }
        if (wide) Column(Modifier.widthIn(max = 640.dp).align(Alignment.CenterHorizontally), content = inner) else inner()
    }
    logFor?.let { b -> LogSheet(vm, b) { logFor = null } }
    if (adjust) DayAdjustDialog(vm) { adjust = false }
    if (lightAsk) AlertDialog(
        onDismissRequest = { lightAsk = false },
        title = { Text("روز سبک") },
        text = { Text("باقی امروز فقط حدود دو جلسه‌ی کوتاه می‌ماند و بقیه به روزهای بعد می‌رود. چیزی پاک نمی‌شود و هر وقت خواستی با «تغییر وقت امروز ← برگرداندن امروز به حالت عادی» برمی‌گردد.") },
        confirmButton = { TextButton({ lightAsk = false; vm.lightDay() }) { Text("سبک کن") } },
        dismissButton = { TextButton({ lightAsk = false }) { Text("نه") } }
    )
    if (customAsk) CustomSessionDialog(onDismiss = { customAsk = false }) { t, m -> customAsk = false; vm.addCustomSession(t, m) }
    if (options) PlanOptionsSheet(vm, day, app?.compactToday ?: true, onDismiss = { options = false },
        onLight = { options = false; lightAsk = true }, onCustom = { options = false; customAsk = true },
        onQuickFocus = { options = false; vm.quickFocus { id -> go("focus/$id") } }, onAdjust = { options = false; adjust = true },
        go = { r -> options = false; go(r) })
}

/** «جلسه‌ی دستی»: title + minutes; placed after today's last session (or tomorrow when today is full). */
@Composable
private fun CustomSessionDialog(onDismiss: () -> Unit, onAdd: (String, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var minutes by remember { mutableIntStateOf(30) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("جلسه‌ی دستی") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title, { title = it.take(160) }, Modifier.fillMaxWidth(), label = { Text("چه کاری؟") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton({ minutes = (minutes - 5).coerceAtLeast(10) }, Modifier.size(48.dp)) { Icon(Icons.Filled.Remove, "کمتر") }
                    Text(Fa.duration(minutes), Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    IconButton({ minutes = (minutes + 5).coerceAtMost(240) }, Modifier.size(48.dp)) { Icon(Icons.Filled.Add, "بیشتر") }
                }
            }
        },
        confirmButton = { TextButton({ if (title.isNotBlank()) onAdd(title, minutes) }, enabled = title.isNotBlank()) { Text("اضافه کن") } },
        dismissButton = { TextButton(onDismiss) { Text("انصراف") } }
    )
}

/* ------------------------------------------------------------------ header */

@Composable
private fun Header(now: LocalDateTime, name: String?, daysLeft: Long, day: Long, unseen: Int, holiday: String? = null, onOptions: () -> Unit = {}, onBell: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            // calm: the greeting is a quiet title; the hero below is the one large thing on the screen
            AutoText(ir.konkur.planner.data.Greeting.of(now.hour * 60 + now.minute) + (name?.takeIf { it.isNotBlank() }?.let { "، $it" } ?: ""), style = titleStyle(), singleLine = true)
            Spacer(Modifier.height(2.dp))
            AutoText("${Fa.dateWithWeekday(day, withYear = false)}  ·  ${Fa.digits(daysLeft.toInt())} روز تا کنکور" +
                (holiday?.let { "  ·  تعطیل" } ?: ""), style = captionStyle(), color = text2(), singleLine = true)
        }
        Spacer(Modifier.width(4.dp))
        V14IconButton(Icons.Outlined.Tune, "تنظیمات برنامه", tint = text2(), onClick = onOptions)
        var ring by remember { mutableStateOf(false) }
        LaunchedEffect(unseen) { ring = false; delay(300); ring = unseen > 0 }
        val shape = RoundedCornerShape(V14.R_BTN)
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(44.dp).clip(shape).border(BorderStroke(hairline(), v14Border()), shape).clickable(role = Role.Button, onClick = onBell),
                contentAlignment = Alignment.Center) {
                AvdIcon(R.drawable.avd_bell, ring, size = 22.dp, contentDescription = "اعلان‌های نگه‌داشته")
            }
            if (unseen > 0) Box(Modifier.align(Alignment.TopEnd).heightIn(min = 18.dp).widthIn(min = 18.dp).clip(RoundedCornerShape(50))
                .background(v14Accent()).padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
                Text(Fa.digits(unseen.coerceAtMost(99)), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

/* ------------------------------------------------------------------ the hero */

/** v15: the one hero surface — radius 16, surface + 1px hairline, padding 20 (the screen's single primary action lives here) */
@Composable
private fun HeroCard(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(R_HERO)
    // calm: the only tinted surface on the screen (a light wash of the accent, no border), so the eye lands here first
    val wash = androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primary, if (LocalK.current.dark) 0.10f else 0.06f)
    Column(Modifier.fillMaxWidth().clip(shape).background(wash).padding(20.dp), content = content)
}

/** small status line at the top of the hero: a dot + a caption (state is in the words, never in the colour alone) */
@Composable
private fun HeroLabel(text: String, dot: Color, color: Color = text2()) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
        Spacer(Modifier.width(8.dp))
        AutoText(text, style = captionStyle().copy(fontSize = 13.5.sp), color = color, singleLine = true)
    }
}

/** a 40dp soft-tinted icon tile (radius 10) for the hero's quiet states */
@Composable
private fun TileIcon(icon: ImageVector, color: Color) {
    Box(Modifier.size(40.dp).clip(RoundedCornerShape(V14.R_INPUT)).background(color.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(22.dp), tint = color.ink())
    }
}

@Composable
private fun HeroSkeleton() = HeroCard {
    V14Skeleton(Modifier.width(120.dp).height(12.dp))
    Spacer(Modifier.height(16.dp))
    V14Skeleton(Modifier.fillMaxWidth(0.7f).height(24.dp))
    Spacer(Modifier.height(10.dp))
    V14Skeleton(Modifier.fillMaxWidth(0.5f).height(14.dp))
    Spacer(Modifier.height(20.dp))
    V14Skeleton(Modifier.fillMaxWidth().height(50.dp), radius = V14.R_BTN)
}

@Composable
private fun NowNextCard(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, secState: State<LocalDateTime>, onStart: (BlockEntity) -> Unit, onLog: (BlockEntity) -> Unit, onFocus: (Long) -> Unit,
                        onFromNow: () -> Unit = {}) {
    val k = LocalK.current
    val running = blocks.firstOrNull { it.status == BlockStatus.PENDING && it.actualStart != null }
    val next = running ?: blocks.firstOrNull { it.status == BlockStatus.PENDING && it.end > minute }
    // v6: «تمام شد» only when every session of today is logged; sessions whose time passed unlogged are offered for
    // a one-tap log (خواندم / ناقص موند / نخواندم) or a fresh lay-out from now — never «done» while work remains.
    val unlogged = blocks.filter { it.status == BlockStatus.PENDING && it.end <= minute && it.actualStart == null }
    HeroCard {
        if (next == null) {
            if (blocks.isEmpty()) {
                // v13.1 (the user: «هیچ روز استراحتی ندارم»): never «روز استراحت» — sleep time → a suggestion with two EQUAL choices;
                // otherwise «چیدن برنامه از الآن», which always shows a result
                val prof0 = vm.profile.value
                val bed0 = prof0?.let { ir.konkur.engine.SleepRules.bedtime(it) } ?: (23 * 60)
                val wake0 = prof0?.wakeMinute ?: (6 * 60)
                val sleepy = ir.konkur.planner.data.FromNow.inSleep(minute, bed0, wake0)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TileIcon(if (sleepy) Icons.Outlined.Bedtime else Icons.Outlined.WbSunny, v14Accent())
                    Spacer(Modifier.width(12.dp))
                    Text(vm.sleepSuggest ?: ir.konkur.planner.data.FromNow.emptyTodayTitle(minute, bed0, wake0), Modifier.weight(1f), style = titleStyle())
                }
                Spacer(Modifier.height(16.dp))
                if (sleepy || vm.sleepSuggest != null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    V14Button("چیدن برای فردا", Modifier.weight(1f), secondary = true, singleLine = true) { vm.planTomorrow() }
                    V14Button("نه، همین الان بچین", Modifier.weight(1f), secondary = true, singleLine = true) { vm.buildNowAnyway() }
                } else V14Button("چیدن برنامه از الآن", Modifier.fillMaxWidth(), Icons.Outlined.Bolt) { vm.fromNowTapped() }
            } else if (unlogged.isNotEmpty()) {
                val b = unlogged.first()
                HeroLabel("${Fa.digits(unlogged.size)} جلسه هنوز ثبت نشده", k.warning, k.warning.ink())
                Spacer(Modifier.height(12.dp))
                AutoText(blockName(vm, b), style = t1Style(), singleLine = true, minScale = 0.5f)
                Text(Fa.range(b.start, b.end), style = bodyStyle(), color = text2())
                Spacer(Modifier.height(16.dp))
                QuickLogRow(vm, b, onLog)
                if (minute < 23 * 60) V14Ghost("بقیه را از همین الان بچین", Modifier.fillMaxWidth().padding(top = 8.dp), onClick = onFromNow)
            } else {
                // v13 (the user 22:09, «آفرین» on a day with nothing studied): the state comes from completed vs planned
                // ([ir.konkur.planner.data.DaySummary]); praise only when every planned session is DONE
                val prof = vm.profile.value
                val limit = prof?.let { ir.konkur.engine.SleepRules.bedLimit(it) } ?: (22 * 60)
                val timeLeft = limit - minute
                val sessions = blocks.map { ir.konkur.planner.data.DaySummary.Session(it.start, it.end, it.status, it.actualStart != null, it.minutes, it.donePct, it.optional) }
                val counts = ir.konkur.planner.data.DaySummary.counts(sessions, minute)
                val st = ir.konkur.planner.data.DaySummary.state(counts)
                val tomorrowFlow = remember(vm.today()) { vm.blocksOf(vm.today() + 1) }
                val tomorrow by tomorrowFlow.collectAsStateWithLifecycle(emptyList())
                val t1 = tomorrow.firstOrNull()
                val txt = ir.konkur.planner.data.DaySummary.text(st, counts, t1?.let { Fa.clock(it.start) }, t1?.let { blockName(vm, it) }, timeLeft)
                val praise = txt.praise
                Row(verticalAlignment = Alignment.Top) {
                    TileIcon(if (praise) Icons.Outlined.Celebration else if (st == ir.konkur.planner.data.DaySummary.State.DAY_OVER_NONE) Icons.Outlined.WbTwilight else Icons.Outlined.TaskAlt,
                        if (praise) k.success else v14Accent())
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(txt.title, style = titleStyle())
                        Text(txt.body, style = bodyStyle(), color = text2(), modifier = Modifier.padding(top = 4.dp))
                    }
                }
                // unchanged from v13: offered only after every planned session is DONE (never on an unfinished day)
                if (praise && timeLeft >= 30) {
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        V14Button("مرور سبک ۱۵ دقیقه", Modifier.weight(1f), secondary = true, singleLine = true) { vm.extraTime(15) }
                        V14Button("تست کوتاه ۲۰ دقیقه", Modifier.weight(1f), secondary = true, singleLine = true) { vm.extraTime(20) }
                    }
                }
                if (st == ir.konkur.planner.data.DaySummary.State.DAY_OVER_NONE || st == ir.konkur.planner.data.DaySummary.State.DAY_OVER_SOME) {
                    // (b)/(c): log a session after the fact (the log sheet changes «نخواندم» too) or send what is left to the next days
                    val missed = blocks.firstOrNull { it.status == BlockStatus.MISSED } ?: blocks.firstOrNull { it.status != BlockStatus.DONE }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (missed != null) V14Button("خوانده بودم، ثبت کن", Modifier.weight(1f), secondary = true, singleLine = true) { onLog(missed) }
                        V14Button("مانده‌ها به روزهای بعد", Modifier.weight(1f), secondary = true, singleLine = true) { vm.regenerate() }
                    }
                }
                t1?.let { t ->
                    Spacer(Modifier.height(16.dp)); V14Hairline(); Spacer(Modifier.height(12.dp))
                    AutoText(ir.konkur.planner.data.DaySummary.tomorrowLine(Fa.clock(t.start), blockName(vm, t)), style = captionStyle(), color = text2())
                }
            }
            return@HeroCard
        }
        val color = subjectColor(next.subjectId)
        val ps = remember(next.id) { vm.portions(next) }
        val short = remember(next.id) { ir.konkur.planner.data.SubjectFa.sep(next.shortDetail ?: ShortText.block(ps)) }
        if (running != null) {
            secState.value // tick every second (only this card reads it)
            val elapsed = ((System.currentTimeMillis() - running.actualStart!!) / 1000).coerceAtLeast(0)
            val total = (running.minutes * 60L).coerceAtLeast(1)
            val left = (total - elapsed).coerceAtLeast(0)
            HeroLabel("در حال مطالعه", k.running, k.running.ink())
            Spacer(Modifier.height(12.dp))
            AutoText(blockName(vm, running), style = t1Style(), singleLine = true, minScale = 0.5f)
            if (short.isNotBlank()) Text(short, style = bodyStyle(), maxLines = 2, color = text2())
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(if (ir.konkur.planner.bridge.plannerCompact()) minutesLeftText(left) else if (left >= 3600) Fa.clockSeconds(left) else Fa.digits("%02d:%02d".format(left / 60, left % 60)),
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp, fontWeight = FontWeight.Bold, lineHeight = 44.sp), maxLines = 1, softWrap = false)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f).padding(bottom = 4.dp)) {
                    AutoText(if (ir.konkur.planner.bridge.plannerCompact()) (if (left >= 3600) "ساعت مانده" else "دقیقه مانده") else "مانده", style = captionStyle(), color = text2(), singleLine = true)
                    AutoText("${Fa.duration((elapsed / 60).toInt())} از ${Fa.duration(running.minutes)}", style = captionStyle(), color = text2(), singleLine = true)
                }
            }
            Spacer(Modifier.height(12.dp))
            V14Progress(elapsed.toFloat() / total, color = color)
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                V14Button("پایان و ثبت", Modifier.weight(1f), Icons.Outlined.Check, singleLine = true) { onLog(running) }
                V14Button("تمرکز", icon = Icons.Outlined.CenterFocusStrong, secondary = true, singleLine = true) { onFocus(running.id) }
            }
        } else {
            val startsIn = next.start - minute
            val firstOfDay = blocks.none { it.logged || it.actualStart != null } && next.id == blocks.first().id
            HeroLabel(when {
                startsIn <= 0 -> "الان وقت این جلسه است"
                firstOfDay && startsIn > 60 -> "امروز از ساعت ${Fa.clock(next.start)}"
                else -> "جلسه‌ی بعدی، ${Fa.duration(startsIn)} دیگر"
            }, color, if (startsIn <= 0) color.ink() else text2())
            Spacer(Modifier.height(12.dp))
            // one line (the user: never two lines): shrinks to fit instead of wrapping
            AutoText(blockName(vm, next), style = t1Style(), singleLine = true, minScale = 0.5f)
            if (short.isNotBlank()) Text(short, style = bodyStyle(), maxLines = 2, color = text2(), modifier = Modifier.padding(top = 2.dp))
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, null, Modifier.size(16.dp), tint = text2())
                Spacer(Modifier.width(6.dp))
                AutoText("${Fa.range(next.start, next.end)}  ·  ${Fa.duration(next.minutes)}", style = captionStyle(), color = text2(), singleLine = true)
            }
            Spacer(Modifier.height(20.dp))
            V14Button(if (startsIn > 15) "همین حالا شروع کن" else "شروع", Modifier.fillMaxWidth(), Icons.Outlined.PlayArrow) { onStart(next) }
            if (unlogged.isNotEmpty()) {
                Spacer(Modifier.height(16.dp)); V14Hairline(); Spacer(Modifier.height(12.dp))
                AutoText("ثبت جلسه‌ی قبل: ${blockName(vm, unlogged.last())}", style = captionStyle(), color = text2())
                Spacer(Modifier.height(8.dp))
                QuickLogRow(vm, unlogged.last(), onLog)
            } else NextAfterCard(vm, blocks, minute)
        }
    }
}

/** v9 row 50 → v15: the session after the current one, as the hero's quiet footer line (the full list is right below) */
@Composable
private fun NextAfterCard(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int) {
    val cur = blocks.firstOrNull { it.status == BlockStatus.PENDING && it.actualStart != null } ?: blocks.firstOrNull { it.status == BlockStatus.PENDING && it.end > minute } ?: return
    val nx = blocks.filter { it.status == BlockStatus.PENDING && it.id != cur.id && it.start >= cur.start }.minByOrNull { it.start } ?: return
    Spacer(Modifier.height(16.dp)); V14Hairline(); Spacer(Modifier.height(12.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(subjectColor(nx.subjectId)))
        Spacer(Modifier.width(8.dp))
        AutoText("بعدی ${Fa.clockIso(nx.start)}", style = captionStyle(), color = text2(), singleLine = true)
        Spacer(Modifier.width(8.dp))
        AutoText(blockName(vm, nx), Modifier.weight(1f), style = captionStyle().copy(color = MaterialTheme.colorScheme.onSurface), singleLine = true)
        Spacer(Modifier.width(8.dp))
        AutoText(Fa.duration(nx.minutes), style = captionStyle(), color = text2(), singleLine = true)
    }
}

/** v6: one-tap log — «ناقص موند» opens the sheet for how much was read */
@Composable
private fun QuickLogRow(vm: MainViewModel, b: BlockEntity, onLog: (BlockEntity) -> Unit) {
    val k = LocalK.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        V14SoftButton("خواندم", k.success, Modifier.weight(1f)) { vm.log(b.id, ir.konkur.planner.data.LogInput(ir.konkur.planner.data.ReadStatus.FULL)) }
        V14SoftButton("ناقص موند", k.warning, Modifier.weight(1f)) { onLog(b) }
        V14SoftButton("نخواندم", k.danger, Modifier.weight(1f)) { vm.log(b.id, ir.konkur.planner.data.LogInput(ir.konkur.planner.data.ReadStatus.NONE)) }
    }
}

/** sleep time while today still has sessions: the suggestion and the two EQUAL choices (the user's rule: never punish rest) */
@Composable
private fun SleepChoiceCard(vm: MainViewModel, text: String) {
    V14Card(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TileIcon(Icons.Outlined.Bedtime, v14Accent())
            Spacer(Modifier.width(12.dp))
            Text(text, Modifier.weight(1f), style = titleStyle().copy(fontSize = 15.5.sp))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            V14Button("چیدن برای فردا", Modifier.weight(1f), secondary = true, singleLine = true) { vm.planTomorrow() }
            V14Button("نه، همین الان بچین", Modifier.weight(1f), secondary = true, singleLine = true) { vm.buildNowAnyway() }
        }
    }
}

/** v14 low-energy swap offer for the current / next session (renders nothing unless energy is low and the session is heavy) */
@Composable
private fun EnergyOffer(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, go: (String) -> Unit) {
    val target = blocks.firstOrNull { it.status == BlockStatus.PENDING && it.actualStart != null && it.actualEnd == null }
        ?: blocks.filter { it.status == BlockStatus.PENDING && it.end > minute }.minByOrNull { it.start }
    if (target != null) EnergySwapCard(vm, target, go)
}

/* ------------------------------------------------------------------ the day as a timeline */

private val TIME_COL = 52.dp
private val RAIL_COL = 24.dp
private val ROW_PAD = 8.dp
private val NODE_Y = 22.dp

private enum class Node { DONE, PARTIAL, MISSED, NOW, RUNNING, LATE, NEXT }

@Composable
private fun TodayTimeline(vm: MainViewModel, blocks: List<BlockEntity>, rows: List<ir.konkur.planner.data.TodayRows.Row>, minute: Int, onTap: (BlockEntity) -> Unit) {
    val byId = remember(blocks) { blocks.associateBy { it.id } }
    V14Card(Modifier.fillMaxWidth(), padding = 4.dp) {
        rows.forEachIndexed { i, r ->
            when (r) {
                is ir.konkur.planner.data.TodayRows.Row.Session -> byId[r.key]?.let { b -> TodayRow(vm, b, minute, first = i == 0, last = i == rows.lastIndex) { onTap(it) } }
                is ir.konkur.planner.data.TodayRows.Row.Routine -> RoutineRow(r, first = i == 0, last = i == rows.lastIndex)
                // v6: every gap is named — v15.1: from the routine (school, meals …), «شام» only in the evening
                is ir.konkur.planner.data.TodayRows.Row.Gap -> GapRow(r.label)
            }
        }
    }
}

/** v15.1 (B): a non-study routine block (مدرسه / تدریس، کلاس شاد، رفت‌وآمد، ناهار …) on the rail — a small square marker, muted words */
@Composable
private fun RoutineRow(r: ir.konkur.planner.data.TodayRows.Row.Routine, first: Boolean, last: Boolean) {
    val mark = text2().copy(alpha = 0.55f)
    val hole = MaterialTheme.colorScheme.surface
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp)
        .rail(v14Border(), top = !first, bottom = !last, node = null, nodeColor = Color.Transparent, halo = Color.Transparent, surface = MaterialTheme.colorScheme.surface)
        .drawBehind {
            val rtl = layoutDirection == LayoutDirection.Rtl
            val cx0 = (ROW_PAD + TIME_COL + RAIL_COL / 2).toPx(); val cx = if (rtl) size.width - cx0 else cx0
            val h = 4.dp.toPx(); val cy = NODE_Y.toPx()
            drawRect(hole, Offset(cx - h - 1, cy - h - 1), androidx.compose.ui.geometry.Size(2 * h + 2, 2 * h + 2))
            drawRect(mark, Offset(cx - h, cy - h), androidx.compose.ui.geometry.Size(2 * h, 2 * h))
        }
        .padding(horizontal = ROW_PAD, vertical = 12.dp)) {
        Column(Modifier.width(TIME_COL)) {
            AutoText(Fa.clockIso(r.start), style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium), color = text2(), singleLine = true)
            AutoText(Fa.duration(r.end - r.start), style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, lineHeight = 17.sp), color = text2(), minScale = 0.8f)
        }
        Spacer(Modifier.width(RAIL_COL))
        Column(Modifier.weight(1f).padding(end = 4.dp)) {
            Text(r.label, style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium, lineHeight = 22.sp), maxLines = 2, color = text2())
            Text("${Fa.clockIso(r.start)} تا ${Fa.clockIso(r.end)}", style = bodyStyle().copy(fontSize = 13.sp, lineHeight = 20.sp), maxLines = 1, color = text2(),
                modifier = Modifier.padding(top = 2.dp))
        }
    }
}

/* ------------------------------------------------------------------ v15.1 compact mode («نمای فشرده‌ی برنامه‌ی امروز») */

/**
 * the header's density switch: 40dp visual / 48dp touch, hairline + radius 10 like the bell, Iconify lucide fold / unfold.
 * Shows what a tap DOES (fold → compact, unfold → full rows); the state is also in the words of its description.
 */
@Composable
private fun CompactToggle(compact: Boolean, onClick: () -> Unit) {
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.94f else 1f, V14.PRESS, label = "densityPress")
    val shape = RoundedCornerShape(V14.R_INPUT)
    val desc = "نمای فشرده‌ی برنامه‌ی امروز"
    Box(Modifier.size(48.dp).toggleable(compact, src, null, role = Role.Switch) { onClick() }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(40.dp).graphicsLayer { scaleX = sc; scaleY = sc }.clip(shape).border(BorderStroke(hairline(), v14Border()), shape),
            contentAlignment = Alignment.Center) {
            Icon(androidx.compose.ui.res.painterResource(if (compact) R.drawable.ic_today_unfold else R.drawable.ic_today_fold), desc,
                Modifier.size(20.dp), tint = text2())
        }
    }
}

/** state of one session for both densities (the same words and colours as the full rows) */
private fun nodeOf(b: BlockEntity, minute: Int): Node {
    val running = b.status == BlockStatus.PENDING && b.actualStart != null
    val now = !running && b.start <= minute && b.end > minute && !b.logged
    val late = !b.logged && !running && b.end <= minute && b.status == BlockStatus.PENDING
    return when {
        running -> Node.RUNNING
        b.status == BlockStatus.DONE -> Node.DONE
        b.status == BlockStatus.PARTIAL -> Node.PARTIAL
        b.status == BlockStatus.MISSED -> Node.MISSED
        now -> Node.NOW
        late -> Node.LATE
        else -> Node.NEXT
    }
}

/** v15.1: the day as one short line per session; routine blocks one muted line; gaps one thin caption line; the «الان» / running row stays tinted */
@Composable
private fun TodayCompact(vm: MainViewModel, blocks: List<BlockEntity>, rows: List<ir.konkur.planner.data.TodayRows.Row>, minute: Int, onTap: (BlockEntity) -> Unit) {
    val byId = remember(blocks) { blocks.associateBy { it.id } }
    V14Card(Modifier.fillMaxWidth(), padding = 4.dp) {
        rows.forEach { r ->
            when (r) {
                is ir.konkur.planner.data.TodayRows.Row.Session -> byId[r.key]?.let { b -> TodayCompactRow(vm, b, minute) { onTap(it) } }
                is ir.konkur.planner.data.TodayRows.Row.Routine -> CompactRoutine(r)
                is ir.konkur.planner.data.TodayRows.Row.Gap -> CompactGap(compactGap(r.label))
            }
        }
    }
}

/** the long gap words shortened for one thin line («… · آزاد», «… · شام و استراحت»); «استراحت ۱۰ دقیقه» stays */
private fun compactGap(label: String): String = label.replace(" · شام، استراحت یا کارهای روزانه", " · شام و استراحت").replace(" · استراحت یا کارهای روزانه", " · آزاد")

/** v15.1 (B): a routine block in compact mode — time · small square · label · «تا ۱۴:۰۰», all muted, not a session */
@Composable
private fun CompactRoutine(r: ir.konkur.planner.data.TodayRows.Row.Routine) {
    Row(Modifier.fillMaxWidth().heightIn(min = 40.dp).padding(horizontal = ROW_PAD, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(C_TIME)) {
            AutoText(Fa.clockIso(r.start), style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium), color = text2(), singleLine = true)
        }
        Box(Modifier.width(20.dp), contentAlignment = Alignment.Center) { Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(text2().copy(alpha = 0.45f))) }
        Spacer(Modifier.width(8.dp))
        Text(r.label, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp),
            maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, color = text2())
        Spacer(Modifier.width(8.dp))
        AutoText("تا ${Fa.clockIso(r.end)}", Modifier.widthIn(max = 104.dp), style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp), color = text2(), singleLine = true)
    }
}

private val C_TIME = 44.dp

@Composable
private fun TodayCompactRow(vm: MainViewModel, b: BlockEntity, minute: Int, onTap: (BlockEntity) -> Unit) {
    val k = LocalK.current
    val acc = v14Accent()
    val node = nodeOf(b, minute)
    val past = b.end <= minute || b.logged
    val current = node == Node.NOW || node == Node.RUNNING
    val dot = when (node) {
        Node.DONE -> k.success; Node.PARTIAL -> k.warning; Node.MISSED -> k.danger; Node.LATE -> k.warning
        Node.RUNNING -> k.running; Node.NOW -> acc; Node.NEXT -> text2().copy(alpha = 0.6f)
    }
    // the state in WORDS at the end of the line (never colour alone); an upcoming session shows its length instead
    val (word, wordColor) = when (node) {
        Node.RUNNING -> "در حال مطالعه" to k.running.ink()
        Node.NOW -> "الان" to acc.ink()
        Node.LATE -> "ثبت نشده" to k.warning.ink()
        Node.DONE -> "کامل" to k.success.ink()
        Node.PARTIAL -> "ناقص ${Pct.ofInt(b.donePct)}" to k.warning.ink()
        Node.MISSED -> "نخواندم" to k.danger.ink()
        Node.NEXT -> Fa.durationShort(b.minutes) to text2()
    }
    val shape = RoundedCornerShape(V14.R_INPUT)
    val tint = if (current) acc.copy(alpha = 0.06f) else Color.Transparent
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).background(tint, shape).tap(shape) { onTap(b) }
        .padding(horizontal = ROW_PAD, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(C_TIME)) {
            AutoText(Fa.clockIso(b.start), style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                color = if (past) text2() else MaterialTheme.colorScheme.onSurface, singleLine = true)
        }
        Box(Modifier.width(20.dp), contentAlignment = Alignment.Center) {
            if (current) Box(Modifier.size(14.dp).clip(CircleShape).background(dot.copy(alpha = 0.18f)))
            if (node == Node.NEXT || node == Node.LATE || node == Node.MISSED)
                Box(Modifier.size(8.dp).clip(CircleShape).border(BorderStroke(1.5.dp, dot), CircleShape))
            else Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(blockName(vm, b), style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
                maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                color = if (past && node != Node.LATE) text2() else MaterialTheme.colorScheme.onSurface)
            if (current) {
                val what = remember(b.id, b.shortDetail) { b.shortDetail ?: ShortText.block(vm.portions(b)) }
                if (what.isNotBlank()) Text(what, style = bodyStyle().copy(fontSize = 12.5.sp, lineHeight = 18.sp), maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, color = text2())
            }
        }
        Spacer(Modifier.width(8.dp))
        AutoText(word, Modifier.widthIn(max = 104.dp), style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp,
            fontWeight = if (node == Node.NEXT) FontWeight.Medium else FontWeight.SemiBold), color = wordColor, singleLine = true)
    }
}

/** a gap between two sessions in compact mode: one thin caption line under the title column (no rail) */
@Composable
private fun CompactGap(label: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 22.dp).padding(horizontal = ROW_PAD), verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.width(C_TIME + 20.dp + 8.dp))
        Box(Modifier.weight(1f).height(hairline()).background(v14Border()))
        Spacer(Modifier.width(8.dp))
        AutoText(label, Modifier.widthIn(max = 220.dp), style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp), color = text2(), singleLine = true)
    }
}

/** draws the 1px rail and (optionally) a node at the rail column; RTL-aware */
private fun Modifier.rail(line: Color, top: Boolean, bottom: Boolean, node: Node?, nodeColor: Color, halo: Color, surface: Color): Modifier = drawBehind {
    val rtl = layoutDirection == LayoutDirection.Rtl
    val cx0 = (ROW_PAD + TIME_COL + RAIL_COL / 2).toPx()
    val cx = kotlin.math.round(if (rtl) size.width - cx0 else cx0) + 0.5f
    val ny = NODE_Y.toPx()
    val w = 1f // one physical pixel
    if (top) drawLine(line, Offset(cx, 0f), Offset(cx, if (node != null) ny else size.height), w)
    if (bottom || node == null) drawLine(line, Offset(cx, if (node != null) ny else 0f), Offset(cx, size.height), w)
    if (node == null) return@drawBehind
    val r = 5.dp.toPx()
    val c = Offset(cx, ny)
    when (node) {
        Node.DONE, Node.PARTIAL -> drawCircle(nodeColor, r, c)
        Node.NOW, Node.RUNNING -> { drawCircle(halo, r * 2f, c); drawCircle(nodeColor, r, c) }
        Node.MISSED, Node.LATE, Node.NEXT -> { drawCircle(surface, r, c); drawCircle(nodeColor, r - 0.75.dp.toPx(), c, style = Stroke(1.5.dp.toPx())) }
    }
}

/** v6 → v15: one calm timeline row — time · rail node · session (title, what to do, state in words) */
@Composable
private fun TodayRow(vm: MainViewModel, b: BlockEntity, minute: Int, first: Boolean = true, last: Boolean = true, onTap: (BlockEntity) -> Unit) {
    val k = LocalK.current
    val acc = v14Accent()
    val running = b.status == BlockStatus.PENDING && b.actualStart != null
    val now = !running && b.start <= minute && b.end > minute && !b.logged
    val past = b.end <= minute || b.logged
    val late = !b.logged && !running && b.end <= minute && b.status == BlockStatus.PENDING
    val node = when {
        running -> Node.RUNNING
        b.status == BlockStatus.DONE -> Node.DONE
        b.status == BlockStatus.PARTIAL -> Node.PARTIAL
        b.status == BlockStatus.MISSED -> Node.MISSED
        now -> Node.NOW
        late -> Node.LATE
        else -> Node.NEXT
    }
    val nodeColor = when (node) {
        Node.DONE -> k.success; Node.PARTIAL -> k.warning; Node.MISSED -> k.danger; Node.LATE -> k.warning
        Node.RUNNING -> k.running; Node.NOW -> acc; Node.NEXT -> text2().copy(alpha = 0.6f)
    }
    val (badge, badgeColor) = when (node) {
        Node.RUNNING -> "در حال مطالعه" to k.running
        Node.NOW -> "الان" to acc
        Node.LATE -> "ثبت نشده" to k.warning
        Node.DONE -> "کامل" to k.success
        Node.PARTIAL -> "ناقص، ${Pct.ofInt(b.donePct)}" to k.warning
        Node.MISSED -> "نخواندم" to k.danger
        Node.NEXT -> null to Color.Unspecified
    }
    val what = remember(b.id, b.shortDetail) { b.shortDetail ?: ShortText.block(vm.portions(b)) }
    val highlight = if (node == Node.NOW || node == Node.RUNNING) acc.copy(alpha = 0.06f) else Color.Transparent
    val shape = RoundedCornerShape(V14.R_INPUT)
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).clip(shape).background(highlight)
        .rail(v14Border(), top = !first, bottom = !last, node = node, nodeColor = nodeColor, halo = nodeColor.copy(alpha = 0.18f), surface = MaterialTheme.colorScheme.surface)
        .tap(shape) { onTap(b) }.padding(horizontal = ROW_PAD, vertical = 12.dp)) {
        Column(Modifier.width(TIME_COL)) {
            AutoText(Fa.clockIso(b.start), style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                color = if (past) text2() else MaterialTheme.colorScheme.onSurface, singleLine = true)
            // «۱ ساعت و ۳۰ دقیقه» takes two short lines here instead of shrinking
            AutoText(Fa.duration(b.minutes), style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, lineHeight = 17.sp), color = text2(), minScale = 0.8f)
        }
        Spacer(Modifier.width(RAIL_COL))
        Column(Modifier.weight(1f).padding(end = 4.dp)) {
            Text(blockName(vm, b), style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp), maxLines = 2,
                color = if (past && node != Node.LATE) text2() else MaterialTheme.colorScheme.onSurface)
            if (what.isNotBlank()) Text(what, style = bodyStyle().copy(fontSize = 13.sp, lineHeight = 20.sp), maxLines = 2, color = text2(), modifier = Modifier.padding(top = 2.dp))
            if (badge != null) { Spacer(Modifier.height(6.dp)); V14Badge(badge, badgeColor.ink()) }
        }
    }
}

@Composable
private fun GapRow(label: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 32.dp).rail(v14Border(), top = true, bottom = true, node = null, nodeColor = Color.Transparent, halo = Color.Transparent,
        surface = MaterialTheme.colorScheme.surface).padding(horizontal = ROW_PAD, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.width(TIME_COL + RAIL_COL))
        AutoText(label, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp), color = text2())
    }
}

@Composable
private fun TimelineSkeleton() {
    V14Card(Modifier.fillMaxWidth(), padding = 12.dp) {
        repeat(4) { i ->
            if (i > 0) Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                V14Skeleton(Modifier.width(44.dp).height(14.dp))
                Spacer(Modifier.width(32.dp))
                Column(Modifier.weight(1f)) {
                    V14Skeleton(Modifier.fillMaxWidth(0.75f).height(14.dp))
                    Spacer(Modifier.height(8.dp))
                    V14Skeleton(Modifier.fillMaxWidth(0.5f).height(10.dp))
                }
            }
        }
    }
}

/** empty day: icon 40 (secondary) + one line + the hint; the one action is the hero's «چیدن برنامه از الآن» right above */
@Composable
private fun DayEmpty(holiday: String?) {
    V14Card(Modifier.fillMaxWidth(), padding = 24.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Outlined.EventAvailable, null, Modifier.size(40.dp), tint = text2())
            Spacer(Modifier.height(12.dp))
            Text("امروز جلسه‌ای چیده نشده", style = titleStyle().copy(fontSize = 15.5.sp), textAlign = TextAlign.Center)
            Text(holiday?.let { "تعطیل: ${Fa.text(it)}؛ درس سر جایش است." } ?: "از «چیدن برنامه از الآن» بچین.", style = bodyStyle(), color = text2(),
                textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

/** «از اول روز» / «از الان» / «شروع از ساعت…». v9 row 50: the «خودکار / دستی / منعطف» choice is gone — late or early,
 *  the rest of today always shifts itself ([showLayoutMode] kept for old callers, ignored). v15: design kit segmented. */
@Composable
fun DayModeBar(vm: MainViewModel, day: Long, @Suppress("UNUSED_PARAMETER") showLayoutMode: Boolean = false) {
    var from by remember(day, vm.planVersion) { mutableStateOf<Int?>(null) }
    LaunchedEffect(day, vm.planVersion) { from = vm.dayStartMinute(day) }
    var pick by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Text("برنامه‌ی امروز از کِی", style = captionStyle(), color = text2(), modifier = Modifier.padding(bottom = 8.dp))
        V14Segmented(listOf("start", "now", "at"), if (from == null) "start" else if (pick) "at" else "now",
            { when (it) { "start" -> "از اول روز"; "now" -> "از الان"; else -> from?.let { m -> "از ${Fa.clock(m)}" } ?: "از یه ساعت دیگه" } }) { m ->
            when (m) { "start" -> vm.startDayAt(null); "now" -> vm.fromNowTapped(); else -> pick = true }
        }
    }
    if (pick) TimePickerDialog("شروع برنامه از ساعت", from ?: (java.time.LocalTime.now().let { it.hour * 60 + it.minute }), onDismiss = { pick = false }) {
        pick = false; vm.startDayAt(it)
    }
}

/** the «بیشتر» fold row: 52dp, hairline card, chevron turns with the tab spring; a dot when something inside needs a look */
@Composable
private fun MoreRow(open: Boolean, attention: Boolean, onClick: () -> Unit) {
    val rot by animateFloatAsState(if (open) 180f else 0f, spring(dampingRatio = 0.72f, stiffness = 480f), label = "moreRot")
    val shape = RoundedCornerShape(V14.R_CARD)
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape)
        .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(if (open) "بستن" else "بیشتر", style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold))
        Spacer(Modifier.width(8.dp))
        AutoText("یادآوری‌ها و ابزار", Modifier.weight(1f), style = captionStyle(), color = text2())
        if (attention && !open) { Box(Modifier.size(8.dp).clip(CircleShape).background(LocalK.current.warning)); Spacer(Modifier.width(8.dp)) }
        Icon(Icons.Outlined.ExpandMore, if (open) "بستن" else "بیشتر", Modifier.size(22.dp).graphicsLayer { rotationZ = rot }, tint = text2())
    }
}

/* ------------------------------------------------------------------ «بیشتر › یادآوری» */

/** tiny one-tap questions; hidden when nothing needs asking. */
@Composable
private fun CheckInCards(vm: MainViewModel, a: ir.konkur.planner.data.AppPrefs, today: Long) {
    val qs = remember(a.checkinAnswers, today, a.checkins) {
        listOfNotNull(CheckIn.question(a, today)?.let { today to it }, CheckIn.question(a, today + 1)?.let { today + 1 to it },
            CheckIn.hoursQuestion(a, today)?.let { today to it })
    }
    var hidden by remember { mutableStateOf(setOf<String>()) }
    qs.filter { "${it.second.key}:${it.first}" !in hidden }.take(1).forEach { (day, q) ->
        V14Card(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(q.text, style = titleStyle().copy(fontSize = 15.5.sp), modifier = Modifier.weight(1f))
                V14IconButton(Icons.Outlined.Close, "بعداً", tint = text2()) { hidden = hidden + "${q.key}:$day" }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                q.options.forEach { (label, value) -> V14Button(label, Modifier.weight(1f), secondary = true, singleLine = true) { vm.checkIn(q.key, day, value) } }
            }
        }
    }
}

/** v9 checklist 6: «وقت تا کنکور» — the engine's own lines, unchanged (pass-1 %, lessons fully read, hours/day). */
@Composable
fun HonestCard(lines: List<String>) {
    V14Card(Modifier.fillMaxWidth()) {
        Text("وقت تا کنکور، بدون تعارف", style = titleStyle())
        lines.forEach { Text(Fa.text(it), style = bodyStyle(), modifier = Modifier.padding(top = 8.dp)) }
    }
}

/* ------------------------------------------------------------------ «بیشتر › ابزار» */

@Composable
private fun QuickActions(go: (String) -> Unit, onAdjust: () -> Unit) {
    val rows = listOf(
        Triple("وقت امروز", Icons.Outlined.MoreTime, onAdjust),
        Triple("کتاب‌ها", Icons.AutoMirrored.Outlined.MenuBook, { go("books") }))
    V14Card(Modifier.fillMaxWidth(), padding = 0.dp) {
        rows.forEachIndexed { i, (t, ic, f) ->
            Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button, onClick = f).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(ic, null, Modifier.size(22.dp), tint = v14Accent())
                Spacer(Modifier.width(12.dp))
                Text(t, Modifier.weight(1f), style = bodyStyle().copy(fontSize = 15.sp))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(20.dp), tint = text2())
            }
            if (i < rows.lastIndex) V14Hairline(inset = 50.dp)
        }
    }
}

@Composable
private fun TodayProgress(vm: MainViewModel, blocks: List<BlockEntity>, streak: Int) {
    val planned = blocks.sumOf { it.minutes }
    val done = blocks.sumOf { it.minutes * it.donePct / 100 }
    val tests = remember(blocks) { blocks.sumOf { b -> vm.portions(b).filter { it.kind.isTest }.sumOf { it.tests ?: 0 } } }
    val frac = if (planned == 0) 0.0 else done.toDouble() / planned
    V14Card(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("امروز", Modifier.weight(1f), style = titleStyle())
            Text(Pct.of(frac), style = titleStyle(), color = v14Accent())
        }
        Spacer(Modifier.height(10.dp))
        V14Progress(frac.toFloat())
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth()) {
            listOf("برنامه" to Fa.duration(planned), "انجام" to Fa.duration(done), "تست" to Fa.digits(tests), "زنجیره" to Fa.digits(streak)).forEachIndexed { i, (l, v) ->
                if (i > 0) Box(Modifier.width(hairline()).height(40.dp).background(v14Border()))
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    AutoText(v, style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold), singleLine = true)
                    AutoText(l, style = captionStyle().copy(fontSize = 12.sp), color = text2(), singleLine = true)
                }
            }
        }
    }
}

/** v6: compact date + clock */
@Composable
private fun CompactClock(vm: MainViewModel, nowState: State<LocalDateTime>) {
    val now = nowState.value
    val today = now.toLocalDate().toEpochDay()
    V14Card(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                AutoText(Fa.dateWithWeekday(today), style = titleStyle().copy(fontSize = 15.5.sp))
                vm.holidays()[today]?.let { AutoText(Fa.text(it), style = captionStyle(), color = text2()) }
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(Fa.digits("%02d:%02d".format(now.hour, now.minute)), style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun QuoteCard(vm: MainViewModel, go: (String) -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    var q by remember { mutableStateOf(Quotes.current(ctx, "home")) }
    LaunchedEffect(Unit) { if (q == null) q = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) { Quotes.next(ctx, app?.quoteFilter ?: "random", true, "home") } }
    val cur = q ?: return
    val scope = rememberCoroutineScope()
    V14Card(Modifier.fillMaxWidth(), onClick = { go("quotes") }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            V14Badge(cur.typeFa, v14Accent())
            Spacer(Modifier.weight(1f))
            V14IconButton(Icons.Outlined.Refresh, "بعدی", tint = text2()) {
                scope.launch(kotlinx.coroutines.Dispatchers.Default) { q = Quotes.next(ctx, app?.quoteFilter ?: "random", true, "home") }
            }
        }
        AnimatedContent(cur, transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) }, label = "q") { qq ->
            Column {
                if (app?.quoteArabic != false && !qq.ar.isNullOrBlank()) {
                    // v12: the verse in its own font and size (same setting as the verse widget); the translation keeps the app font
                    val vf = app?.let { ir.konkur.planner.notify.FontPick.verse(it) } ?: "amiriquran"
                    val vs = app?.let { ir.konkur.planner.notify.FontPick.verseScale(it) } ?: 1f
                    val ownFam = remember(vf) { androidx.compose.ui.text.font.FontFamily(androidx.compose.ui.text.font.Typeface(ir.konkur.planner.art.Fonts.get(ctx, vf, 0))) }
                    // integration: inside the host app the verse uses the app's own Arabic font setting (one look everywhere)
                    val fam = ir.konkur.planner.ui.LocalHostVerseFont.current ?: ownFam
                    val base = MaterialTheme.typography.titleMedium
                    HarakatText(qq.ar!!, style = base.copy(fontFamily = fam, fontSize = base.fontSize * vs, lineHeight = base.lineHeight * vs * 1.35f, localeList = androidx.compose.ui.text.intl.LocaleList("ar")), modifier = Modifier.padding(top = 4.dp))
                }
                if (qq.isPoem) qq.misras.forEach { m -> AutoText(m, Modifier.fillMaxWidth().padding(top = 4.dp), style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, minScale = 0.7f) }
                else Text(qq.fa, style = bodyStyle().copy(fontSize = 15.sp, lineHeight = 24.sp), modifier = Modifier.padding(top = 4.dp))
                Quotes.sourceLine(qq).takeIf { it.isNotBlank() }?.let {
                    AutoText("— $it", style = captionStyle(), color = text2(), modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun CountdownCard(vm: MainViewModel, nowState: State<LocalDateTime>, examMinute: Int) {
    val now = nowState.value
    val kd = vm.konkurDay()
    val target = LocalDate.ofEpochDay(kd).atStartOfDay().plusMinutes(examMinute.toLong())
    val secs = java.time.Duration.between(now, target).seconds.coerceAtLeast(0)
    val days = secs / 86400; val hours = (secs % 86400) / 3600; val mins = (secs % 3600) / 60
    V14Card(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Flag, null, Modifier.size(22.dp), tint = v14Accent())
            Spacer(Modifier.width(12.dp))
            Text("تا کنکور", Modifier.weight(1f), style = titleStyle())
            AutoText(Fa.date(kd), style = captionStyle(), color = text2(), singleLine = true)
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            listOf(days to "روز", hours to "ساعت", mins to "دقیقه").forEachIndexed { i, (v, l) ->
                if (i > 0) Box(Modifier.width(hairline()).height(40.dp).background(v14Border()))
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    AutoText(Fa.digits(v), style = MaterialTheme.typography.headlineSmall.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold), singleLine = true)
                    AutoText(l, style = captionStyle().copy(fontSize = 12.sp), color = text2(), singleLine = true)
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ time to bed */

/**
 * v9 rows 44 + 42 + 45: «امروز X ساعت و Y دقیقه تا وقت خواب» from the bedtime setting, the planned time still left vs that
 * time, the «وقت این جلسه داره تموم میشه / گذشته» warnings, and the one big «از الان شروع کردم» button.
 */
@Composable
fun TimeLeftCard(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, profile: ir.konkur.engine.UserProfile?, onStartedNow: () -> Unit) {
    val bed = profile?.let { ir.konkur.engine.SleepRules.bedtime(it) } ?: return
    val items = blocks.map { ir.konkur.planner.data.DayTime.Item(it.start, it.end, it.status == BlockStatus.PENDING, it.actualStart != null, blockName(vm, it)) }
    TimeLeftContent(items, minute, bed, onStartedNow)
}

/** v10: the time-left card folded to one line (tap opens the whole v9 card, nothing removed) */
@Composable
fun TimeLeftFold(vm: MainViewModel, blocks: List<BlockEntity>, minute: Int, profile: ir.konkur.engine.UserProfile?, onStartedNow: () -> Unit) {
    val bed = profile?.let { ir.konkur.engine.SleepRules.bedtime(it) } ?: return
    val items = blocks.map { ir.konkur.planner.data.DayTime.Item(it.start, it.end, it.status == BlockStatus.PENDING, it.actualStart != null, blockName(vm, it)) }
    TimeLeftFoldContent(items, minute, bed, onStartedNow)
}

@Composable
fun TimeLeftFoldContent(items: List<ir.konkur.planner.data.DayTime.Item>, minute: Int, bed: Int, onStartedNow: () -> Unit, startOpen: Boolean = false) {
    var open by rememberSaveable { mutableStateOf(startOpen) }
    val k = LocalK.current
    val dt = ir.konkur.planner.data.DayTime
    val short = dt.warnings(items, minute, bed).any { it.kind == "day" }
    AnimatedContent(open, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) }, label = "timeLeft") { o ->
        if (o) Column {
            TimeLeftContent(items, minute, bed, onStartedNow)
            V14Ghost("بستن", Modifier.fillMaxWidth(), color = text2()) { open = false }
        } else {
            val shape = RoundedCornerShape(V14.R_CARD)
            // calm: one quiet line (no card) — tinted only when the day really is too short
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape)
                .background(if (short) k.warning.copy(alpha = 0.10f) else Color.Transparent)
                .clickable(role = Role.Button) { open = true }.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Bedtime, null, Modifier.size(18.dp), tint = if (short) k.warning.ink() else text2())
                Spacer(Modifier.width(8.dp))
                AutoText(dt.bedLine(minute, bed), Modifier.weight(1f), style = captionStyle().copy(fontSize = 14.sp), color = if (short) k.warning.ink() else text2())
                Icon(Icons.Outlined.ExpandMore, "بیشتر", Modifier.size(22.dp), tint = text2())
            }
        }
    }
}

/** stateless (screenshots / tests) */
@Composable
fun TimeLeftContent(items: List<ir.konkur.planner.data.DayTime.Item>, minute: Int, bed: Int, onStartedNow: () -> Unit) {
    val k = LocalK.current
    val dt = ir.konkur.planner.data.DayTime
    val warn = dt.warnings(items, minute, bed)
    val short = warn.any { it.kind == "day" }
    V14Card(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Bedtime, null, Modifier.size(22.dp), tint = v14Accent())
            Spacer(Modifier.width(12.dp))
            AutoText(dt.bedLine(minute, bed), Modifier.weight(1f), style = titleStyle())
        }
        dt.dayLine(items, minute, bed)?.let {
            Text(it, Modifier.padding(top = 8.dp), style = bodyStyle(), color = if (short) k.warning.ink() else text2())
        }
        warn.filter { it.kind != "day" }.take(2).forEach { w ->
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(if (w.kind == "ending") Icons.Outlined.HourglassBottom else Icons.Outlined.Schedule, null, Modifier.size(18.dp), tint = k.warning.ink())
                Spacer(Modifier.width(8.dp))
                Text(listOfNotNull(w.title, w.text).joinToString("، "), style = bodyStyle().copy(fontSize = 13.sp), color = k.warning.ink())
            }
        }
        if (dt.untilBed(minute, bed) > 0 && items.any { it.pending }) {
            Spacer(Modifier.height(16.dp))
            V14Button("از الان شروع کردم", Modifier.fillMaxWidth(), Icons.Outlined.PlayArrow, secondary = true) { onStartedNow() }
            AutoText("بقیه‌ی امروز از همین الان تا وقت خواب چیده می‌شه", Modifier.fillMaxWidth().padding(top = 8.dp), style = captionStyle().copy(fontSize = 12.sp),
                color = text2(), textAlign = TextAlign.Center)
        }
    }
}

/* ------------------------------------------------------------------ «تنظیمات برنامه» (calm: one sheet for the rare controls) */

/**
 * calm (the user «دلگیر، شلوغ، در هم برهم»): what used to sit on «امروز» all the time — «روز سبک»، «جلسه‌ی دستی»، «۲۵ دقیقه
 * تمرکز»، «برنامه‌ی امروز از کِی»، the compact / full density switch — plus «مدل برنامه», «تغییر وقت امروز», «کتاب‌ها»,
 * the day views (ردیفی / تکی / هفتگی / ماهانه) and the full settings, in ONE sheet behind the header's tune button.
 * Same actions, same callbacks; nothing removed.
 */
@Composable
private fun PlanOptionsSheet(
    vm: MainViewModel, day: Long, compact: Boolean, onDismiss: () -> Unit,
    onLight: () -> Unit, onCustom: () -> Unit, onQuickFocus: () -> Unit, onAdjust: () -> Unit, go: (String) -> Unit
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val current = ir.konkur.engine.PlanStyle.of(settings.planStyle)
    var styles by rememberSaveable { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).navigationBarsPadding()) {
            Text("تنظیمات برنامه", style = titleStyle(), modifier = Modifier.padding(bottom = 8.dp))

            OptionsLabel("امروز")
            OptionRow("روز سبک", "فقط دو جلسه‌ی کوتاه؛ بقیه به روزهای بعد", onLight)
            OptionRow("جلسه‌ی دستی", "یک کار با مدتش، بعد از آخرین جلسه", onCustom)
            OptionRow("۲۵ دقیقه تمرکز از همین حالا", null, onQuickFocus)
            OptionRow("تغییر وقت امروز", "وقت کم یا اضافه، یا امروز نمی‌توانم", onAdjust)

            Spacer(Modifier.height(16.dp))
            DayModeBar(vm, day)   // carries its own «برنامه‌ی امروز از کِی» label

            OptionsLabel("نمای برنامه‌ی امروز")
            V14Segmented(listOf(true, false), compact, { if (it) "فشرده" else "کامل" }) { c ->
                if (c != compact) vm.updateApp { it.copy(compactToday = c) }
            }

            OptionsLabel("مدل برنامه")
            // the chosen style in one row; the six styles open under it (a change re-plans, as before)
            OptionRow(current.fa, current.line, { styles = !styles }, trailing = if (styles) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore)
            AnimatedVisibility(styles) {
                Column {
                    ir.konkur.engine.PlanStyle.entries.forEach { st ->
                        OptionRow(st.fa, st.line, {
                            styles = false
                            if (st != current) vm.saveSettings(settings.copy(planStyle = st.id))
                        }, trailing = if (st == current) Icons.Outlined.Check else null, inset = true)
                    }
                }
            }

            OptionsLabel("بیشتر")
            OptionRow("برنامه‌ی روزها", "ردیفی، تکی، هفتگی، ماهانه", { go("plan") })
            OptionRow("کتاب‌ها", null, { go("books") })
            OptionRow("همه‌ی تنظیمات", null, { go("settings") })
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun OptionsLabel(text: String) {
    Text(text, style = captionStyle(), color = text2(), modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
}

/** one sheet row: title, an optional muted line, an optional trailing mark; ≥ 52dp, no card, no icon tile */
@Composable
private fun OptionRow(title: String, sub: String?, onClick: () -> Unit, trailing: ImageVector? = null, inset: Boolean = false) {
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(V14.R_INPUT)).clickable(role = Role.Button, onClick = onClick)
        .padding(start = if (inset) 16.dp else 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = bodyStyle().copy(fontSize = 15.sp, fontWeight = FontWeight.Medium))
            if (!sub.isNullOrBlank()) Text(sub, style = captionStyle().copy(fontSize = 12.5.sp), color = text2(), modifier = Modifier.padding(top = 2.dp))
        }
        if (trailing != null) { Spacer(Modifier.width(8.dp)); Icon(trailing, null, Modifier.size(20.dp), tint = if (trailing == Icons.Outlined.Check) v14Accent() else text2()) }
    }
}
