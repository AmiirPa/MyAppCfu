package ir.konkur.planner.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.data.BlockEntity
import ir.konkur.engine.Portion
import ir.konkur.engine.StudyData
import ir.konkur.planner.data.FocusState
import ir.konkur.planner.focus.FocusController
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.pinScreen
import ir.konkur.planner.ui.unpinScreen
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import androidx.compose.ui.graphics.lerp
import ir.konkur.planner.ui.theme.ink
import ir.konkur.planner.ui.theme.inkOnTint
import ir.konkur.planner.ui.theme.fill
import ir.konkur.planner.ui.theme.subjectColor
import java.time.Instant
import java.time.ZoneId

@Composable
fun FocusScreen(vm: MainViewModel, id: Long, onLog: (Long) -> Unit, onBlocked: () -> Unit, go: (String) -> Unit = {}, onBack: () -> Unit) {
    // an old / replaced id opens today's running, current or next session; a free timer started here is shown in place
    var askedId by remember(id) { mutableStateOf(id) }
    val pick by remember(askedId) { vm.focusBlock(askedId) }.collectAsStateWithLifecycle(ir.konkur.planner.data.FocusPick.Loading)
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    val unseen by vm.unseen.collectAsStateWithLifecycle()
    val now by rememberNow()
    val ctx = LocalContext.current
    val k = LocalK.current
    var pinned by remember { mutableStateOf(false) }
    val bb = (pick as? ir.konkur.planner.data.FocusPick.Found)?.block
    LaunchedEffect(bb?.actualStart, app?.pinDuringFocus) {
        if (app?.pinDuringFocus == true && bb?.actualStart != null && bb.status == BlockStatus.PENDING && !pinned) { ctx.pinScreen(); pinned = true }
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("حالت تمرکز", onBack = onBack)
        if (pick is ir.konkur.planner.data.FocusPick.Loading) return@Column
        if (bb == null) {
            EmptyState(Icons.Outlined.CenterFocusStrong, "الان جلسه‌ای در برنامه‌ی امروز نیست", "می‌توانی همین حالا یک تمرکز ۲۵ دقیقه‌ای شروع کنی.")
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                V14Button("۲۵ دقیقه تمرکز از همین حالا", Modifier.fillMaxWidth(), singleLine = true) { vm.quickFocus { newId -> askedId = newId } }
                V14Button("برگشت به برنامه‌ی امروز", Modifier.fillMaxWidth(), secondary = true, singleLine = true) { onBack() }
            }
            return@Column
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = if (ir.konkur.planner.bridge.plannerCompact()) 10.dp else 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val nowMs = now.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val startMs = bb.actualStart ?: vm.repo.millis(bb.epochDay, bb.start)
            FocusContent(bb, blockName(vm, bb), vm.portions(bb), vm.data, nowMs, startMs, unseen, pinned, app?.focusEnabled != true || app?.notifFilterMode == "off",
                { Fa.clockIso(vm.repo.minuteOf(it)) }, onStart = { vm.start(bb.id) }, onLog = { onLog(bb.id) },
                onPin = { if (!pinned) { ctx.pinScreen(); pinned = true } else { ctx.unpinScreen(); pinned = false } }, onBlocked = onBlocked)
            // integration (MyAppCfu): open the host lesson this session is about (bridge a)
            HostLessonButton(remember(bb.id, bb.portionsJson) { vm.portions(bb) }, Modifier.padding(top = 12.dp))
            // v14: doubt with photo, voice summary, low-energy swap (offered, never forced)
            V14SessionTools(vm, bb, go)
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun BlockedLogScreen(vm: MainViewModel, onBack: () -> Unit) {
    val list by vm.blockedNotifications.collectAsStateWithLifecycle(emptyList())
    val calls by vm.blockedCalls.collectAsStateWithLifecycle(emptyList())
    val ctx = LocalContext.current
    DisposableEffect(Unit) { onDispose { vm.markNotificationsSeen() } }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("اعلان‌های نگه‌داشته", "در زمان مطالعه رسیدند و نمایش داده نشدند", onBack) {
            TextButton({ vm.clearNotificationLog() }) { Icon(Icons.Outlined.DeleteSweep, null); Spacer(Modifier.width(4.dp)); AutoText("پاک کردن همه", singleLine = true) }
        }
        if (list.isEmpty() && calls.isEmpty()) { EmptyState(Icons.Outlined.NotificationsNone, "چیزی نگه داشته نشده", "اعلان‌هایی که در زمان تمرکز رسیده باشند اینجا جمع می‌شوند."); return@Column }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val groups = list.groupBy { it.appName }
            items(groups.entries.toList(), key = { it.key }) { (app, ns) ->
                KCard(Modifier.fillMaxWidth(), onClick = {
                    ctx.packageManager.getLaunchIntentForPackage(ns.first().pkg)?.let { ctx.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(app, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        val un = ns.count { !it.seen }
                        if (un > 0) StatusPill("${Fa.digits(un)} جدید", LocalK.current.grad1)
                        Spacer(Modifier.width(6.dp))
                        StatusPill(Fa.digits(ns.size), MaterialTheme.colorScheme.outline)
                    }
                    var all by remember { mutableStateOf(false) }
                    (if (all) ns else ns.take(5)).forEach { n ->
                        val t = Instant.ofEpochMilli(n.time).atZone(ZoneId.systemDefault()).toLocalTime()
                        Column(Modifier.padding(top = 8.dp)) {
                            Text("${Fa.clockIso(t.hour * 60 + t.minute)} · ${Fa.date(Instant.ofEpochMilli(n.time).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay(), false)}",
                                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            n.title?.let { Text(it, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold) }
                            n.text?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                    if (ns.size > 5) TextButton({ all = !all }) { AutoText(if (all) "کمتر" else "نمایش همه (${Fa.digits(ns.size)})") }
                }
            }
            if (calls.isNotEmpty()) item {
                KCard(Modifier.fillMaxWidth()) {
                    Text("تماس‌های ردشده", style = MaterialTheme.typography.titleMedium)
                    calls.take(20).forEach { c ->
                        val t = Instant.ofEpochMilli(c.time).atZone(ZoneId.systemDefault()).toLocalTime()
                        Text("${Fa.clockIso(t.hour * 60 + t.minute)} — ${Fa.digits(c.number)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}


private fun plannedStartMs(bb: BlockEntity, startMs: Long): Long {
    val day = java.time.LocalDate.ofEpochDay(bb.epochDay).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    return day + bb.start * 60_000L
}
private fun lateText(m: Int): String = if (m >= 60) (if (m % 60 == 0) "${Fa.digits(m / 60)} ساعت" else "${Fa.digits(m / 60)} ساعت و ${Fa.digits(m % 60)} دقیقه") else "${Fa.digits(m)} دقیقه"

/** v9 row 41: the focus screen body without the view model (screenshot renders a real test block) */
@Composable
fun ColumnScope.FocusContent(bb: BlockEntity, name: String, portions: List<Portion>, data: StudyData, nowMs: Long, startMs: Long, unseen: Int, pinned: Boolean,
                 showFilterTip: Boolean, clockOf: (Long) -> String, onStart: () -> Unit, onLog: () -> Unit, onPin: () -> Unit, onBlocked: () -> Unit) {
    val c = subjectColor(bb.subjectId)
    Text(name, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
    Text(Fa.range(bb.start, bb.end), style = MaterialTheme.typography.titleSmall, color = c.ink())
    Spacer(Modifier.height(18.dp))
    val total = bb.minutes * 60L
    val elapsed = ((nowMs - startMs) / 1000).coerceIn(0, total)
    val started = bb.actualStart != null
    // v13: the elapsed arc in the subject colour (from the top, clockwise), on a visible track
    // host «حالت هانوفر» (۲۴۰dp، بی ساعت ثانیه‌ای): حلقهٔ کوچک‌تر که در صفحه جا شود، و دقیقه به‌جای ثانیه‌شمار
    val compact = ir.konkur.planner.bridge.plannerCompact()
    val left = if (started) total - elapsed else total
    ir.konkur.planner.ui.components.BigRing(if (started) elapsed.toFloat() / total else 0f, size = if (compact) 150.dp else 250.dp, stroke = if (compact) 12.dp else 18.dp, color = c) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(if (compact) minutesLeftText(left) else Fa.clockSeconds(left).trim('\u2066', '\u2068', '\u2069'), fontSize = if (compact) 34.sp else 46.sp, fontWeight = FontWeight.Black)
            }
            Text(if (started) (if (compact) (if (left >= 3600) "ساعت مانده" else "دقیقه مانده") else "مانده") else "آماده‌ی شروع", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Spacer(Modifier.height(20.dp))
    if (!started && bb.status == BlockStatus.PENDING) {
        GradientButton("شروع", Modifier.fillMaxWidth(), Icons.Filled.PlayArrow, 64.dp) { onStart() }
    } else if (bb.status == BlockStatus.PENDING) {
        // v13: a late / early start says so, and the session now ends «تا …» from the real start
        val lateMin = bb.actualStart?.let { ((it - plannedStartMs(bb, startMs)) / 60_000L).toInt() } ?: 0
        val endMs = startMs + total * 1000
        Text("شروع واقعی: ${clockOf(startMs)}، تا ${clockOf(endMs)}", style = MaterialTheme.typography.bodyMedium)
        if (kotlin.math.abs(lateMin) >= 5) Text(if (lateMin > 0) "با ${lateText(lateMin)} تأخیر شروع شد" else "${lateText(-lateMin)} زودتر شروع شد",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        GradientButton(if (elapsed >= total) "تمام شد — ثبت کن" else "پایان و ثبت", Modifier.fillMaxWidth(), Icons.Filled.Check, 60.dp) { onLog() }
    } else {
        StatusPill(statusText(bb), statusColor(bb))
        TextButton({ onLog() }) { AutoText("ویرایش ثبت") }
    }
    Spacer(Modifier.height(16.dp))
    // v13 (the user: «اعلان‌های نگه‌داشته» wrapped to two lines, badge inside the bell): two equal one-line buttons; the count is a
    // Material badge on the icon's corner, hidden at 0
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.height(IntrinsicSize.Min)) {
        FilledTonalButton(onPin, Modifier.weight(1f).fillMaxHeight().heightIn(min = 52.dp)) {
            Icon(if (pinned) Icons.Filled.LockOpen else Icons.Filled.PushPin, null); Spacer(Modifier.width(6.dp))
            AutoText(if (pinned) "آزاد کردن" else "قفل صفحه", singleLine = true)
        }
        FilledTonalButton(onBlocked, Modifier.weight(1f).fillMaxHeight().heightIn(min = 52.dp)) {
            BadgedBox(badge = { if (unseen > 0) Badge { Text(Fa.digits(unseen.coerceAtMost(99))) } }) { Icon(Icons.Outlined.Notifications, null) }
            Spacer(Modifier.width(10.dp))
            AutoText("اعلان‌ها", singleLine = true)
        }
    }
    if (showFilterTip) {
        Spacer(Modifier.height(12.dp))
        KCard(Modifier.fillMaxWidth()) {
            Text("پیشنهاد: «فیلتر اعلان‌ها» را روشن کن تا در طول جلسه فقط پیامک و تماس‌های مهم نمایش داده شوند و بقیه برای بعد نگه داشته شوند.",
                style = MaterialTheme.typography.bodySmall)
        }
    }
    SectionTitle("کارهای این جلسه")
    portions.forEach { PortionRowData(data, it, true) }
    // v9 row 54: what to write in the notebook for this kind of block
    Spacer(Modifier.height(12.dp))
    NoteGuideCard(portions, startOpen = true)
}
