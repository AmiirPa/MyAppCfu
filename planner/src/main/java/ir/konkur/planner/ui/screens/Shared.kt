package ir.konkur.planner.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.konkur.engine.*
import ir.konkur.planner.data.BlockEntity
import ir.konkur.planner.data.BlockStatus
import ir.konkur.planner.data.ReadStatus
import ir.konkur.planner.data.TestStatus
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import androidx.compose.ui.graphics.lerp
import ir.konkur.planner.ui.theme.ink
import ir.konkur.planner.ui.theme.inkOnTint
import ir.konkur.planner.ui.theme.fill
import ir.konkur.planner.ui.theme.subjectColor

fun kindIcon(k: TaskKind): ImageVector = when (k) {
    TaskKind.READ_TEXTBOOK -> Icons.AutoMirrored.Filled.MenuBook
    TaskKind.READ_HELPER -> Icons.Filled.LibraryBooks
    TaskKind.TEST_TALIFI, TaskKind.TEST_KONKUR, TaskKind.MINI_TEST -> ir.konkur.planner.ui.components.StateIcons.of("test")
    TaskKind.TASHRIHI -> Icons.Filled.EditNote
    TaskKind.REVIEW, TaskKind.WEEKLY_REVIEW, TaskKind.MONTHLY_REVIEW -> ir.konkur.planner.ui.components.StateIcons.of("review")
    TaskKind.VIDEO -> Icons.Filled.PlayCircle
    TaskKind.FINAL_PREP -> Icons.Filled.School
    TaskKind.MOCK_EXAM, TaskKind.INSTITUTE_EXAM -> ir.konkur.planner.ui.components.StateIcons.of("mock")
    TaskKind.PREREQ -> Icons.Filled.Foundation
    TaskKind.ANALYSIS -> Icons.Filled.Insights
    TaskKind.SKIM -> Icons.Filled.AutoStories
    else -> Icons.Filled.Task
}

/** subject + grade + lesson, never parentheses («علوم و فنون ادبی ۲ — درس ۱») */
/** v9: « · » in a block title reads as «۰» in Vazirmatn → every on-screen block name goes through SubjectFa.sep */
fun blockName(vm: MainViewModel, b: BlockEntity): String = ir.konkur.planner.data.SubjectFa.sep(ir.konkur.planner.data.Titles.block(vm.repo, b))

@Composable
fun statusColor(b: BlockEntity): Color {
    val k = LocalK.current
    return when (b.status) {
        BlockStatus.DONE -> k.success; BlockStatus.PARTIAL -> k.warning; BlockStatus.MISSED -> k.danger
        else -> MaterialTheme.colorScheme.primary
    }
}

/** v9 checklist 11: the short status pill; an unreported block says «گزارش ندادی», never «نخواندم» */
fun pillText(b: BlockEntity): String = ir.konkur.planner.notify.Unreported.label(b.status, b.logMode)
    ?: when (b.status) { BlockStatus.DONE -> "✓ کامل"; BlockStatus.PARTIAL -> "ناقص"; else -> "نخواندم" }

fun statusText(b: BlockEntity): String = buildString {
    ir.konkur.planner.notify.Unreported.label(b.status, b.logMode)?.let { append(it); return@buildString }
    append(when (b.readStatus ?: b.status) {
        ReadStatus.FULL, BlockStatus.DONE -> "کامل خواندم"
        ReadStatus.PARTIAL, BlockStatus.PARTIAL -> "ناقص خواندم (${ir.konkur.planner.ui.components.Pct.ofInt(b.donePct)})"
        ReadStatus.NONE, BlockStatus.MISSED -> "نخواندم"
        else -> "ثبت نشده"
    })
    when (b.testStatus) { TestStatus.DONE -> append(" · تست زدم"); TestStatus.NOT -> append(" · تست نزدم") }
    val t = listOfNotNull(b.testsCorrect, b.testsWrong, b.testsBlank)
    if (t.isNotEmpty()) append(" · ${Fa.digits(b.testsCorrect ?: 0)}✓ ${Fa.digits(b.testsWrong ?: 0)}✗ ${Fa.digits(b.testsBlank ?: 0)}○")
}

/** Book + lesson an item belongs to (item ids look like "...:bookId:lessonN..."). */
fun bookLessonOf(data: StudyData, itemId: String): Pair<Book, Int?>? {
    val parts = itemId.split(':')
    for (i in parts.indices) {
        val b = data.bookById[parts[i]] ?: continue
        return b to parts.getOrNull(i + 1)?.toIntOrNull()
    }
    return null
}

@Composable
fun PortionRow(vm: MainViewModel, p: Portion, expanded: Boolean) = PortionRowData(vm.data, p, expanded)

/** v9: the portion row from the study data only (focus-screen screenshot renders it with the real books.json) */
@Composable
fun PortionRowData(data: StudyData, p: Portion, expanded: Boolean) {
    val uri = LocalUriHandler.current
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
        Icon(kindIcon(p.kind), null, Modifier.size(20.dp).padding(top = 2.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            // v13 (the user: «کارهای این جلسه» was one dense run-on): the task card — the same description notifications and
            // widgets use ([ir.konkur.planner.notify.TaskCard]) — as a title and labelled lines (صفحه‌ها / سؤال‌ها / زمان / منبع)
            val card = remember(p) { ir.konkur.planner.notify.TaskCard.of(p, bookLessonOf(data, p.itemId)?.first?.let { b -> ir.konkur.planner.data.Titles.unparen(b.title) }) }
            Text(ir.konkur.planner.data.SubjectFa.sep(Fa.text(card.title)), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            ir.konkur.planner.notify.TaskCard.lines(card).forEach { (k, v) ->
                Row(Modifier.padding(top = 2.dp)) {
                    Text("$k:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(64.dp))
                    Text(ir.konkur.planner.data.SubjectFa.sep(Fa.text(v.replace("PDF", "پی‌دی‌اف"))), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                }
            }
            if (p.videoFrom != null) Text(ir.konkur.planner.notify.NotifWork.video(p.videoFrom!!, p.videoTo), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (expanded && p.detail.isNotBlank()) Text(ir.konkur.planner.data.SubjectFa.sep(Fa.text(ir.konkur.planner.data.Titles.unparen(p.detail).replace("PDF", "پی‌دی‌اف"))),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
            if (expanded) {
                val bl = bookLessonOf(data, p.itemId)
                if (bl != null) {
                    val (book, lesson) = bl
                    val lessonObj = book.lessons.firstOrNull { it.n == lesson }
                    Text("${ir.konkur.planner.data.Titles.unparen(book.title)} — پایه‌ی ${Fa.digits(book.grade)}" + (book.editionYear?.let { "، چاپ ${Fa.text(it)}" } ?: "") +
                            (lessonObj?.let { " · درس ${Fa.digits(it.n)}: صفحه ${Fa.digits(it.startPage)} تا ${Fa.digits(it.endPage)}" } ?: ""),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    val ex = book.exclusions.filter { it.lessonN == null || it.lessonN == lesson }
                    val lessonEx = lessonObj?.exclusionNotes.orEmpty()
                    if (ex.isNotEmpty() || lessonEx.isNotEmpty() || lessonObj?.excludedWhole == true) {
                        Column(Modifier.padding(top = 6.dp).clip(RoundedCornerShape(12.dp)).background(LocalK.current.danger.copy(alpha = 0.08f)).padding(8.dp)) {
                            Text("حذفیات کنکور این بخش", style = MaterialTheme.typography.labelMedium, color = LocalK.current.danger)
                            if (lessonObj?.excludedWhole == true) Text("· کل این درس از کنکور حذف است (فقط برای نهایی بخوان).", style = MaterialTheme.typography.bodySmall)
                            (lessonEx + ex.map { e -> (if (e.pageFrom != null) "صفحه ${Fa.digits(e.pageFrom!!)}" + (if (e.pageTo != null && e.pageTo != e.pageFrom) " تا ${Fa.digits(e.pageTo!!)}" else "") + ": " else "") + e.note })
                                .distinct().take(6).forEach { Text("· ${Fa.text(it)}", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
                p.url?.let { u -> TextButton({ runCatching { uri.openUri(u) } }) { AutoText("باز کردن منبع") } }
            }
        }
    }
}

/**
 * calm (the user «دلگیر»): a subject tile is the surface lightly washed with the subject colour — never the full colour run
 * into black with white text. Text on it is the normal on-surface colour; the subject shows as a thin strip / dot.
 */
@Composable
fun calmTint(c: Color, strength: Float = 0.16f): Color =
    lerp(MaterialTheme.colorScheme.surface, c, if (LocalK.current.dark) strength * 1.6f else strength)

/** Card of one study block used by every plan view. */
@Composable
fun BlockCard(
    vm: MainViewModel, b: BlockEntity, now: Int, isToday: Boolean, modifier: Modifier = Modifier, compact: Boolean = false,
    onStart: (BlockEntity) -> Unit, onLog: (BlockEntity) -> Unit
) {
    val ps = remember(b.id, b.portionsJson) { vm.portions(b) }
    val steps = remember(b.id, b.splitJson) { vm.repo.split(b) }
    BlockCardContent(b, blockName(vm, b), ps, steps, now, isToday, vm.today(), modifier, compact, { vm.setNotify(b.id, !b.notify) },
        { m -> Fa.clockIso(vm.repo.minuteOf(m)) }, { p, e -> PortionRow(vm, p, e) }, onStart, onLog,
        suspect = ir.konkur.planner.data.SuspectStore.open(androidx.compose.ui.platform.LocalContext.current, b.id) != null)
}

/** v9: the block card without the view model (screenshots render it with real rows) */
@Composable
fun BlockCardContent(
    b: BlockEntity, name: String, ps: List<Portion>, steps: List<ir.konkur.engine.SubStep>, now: Int, isToday: Boolean, today: Long,
    modifier: Modifier = Modifier, compact: Boolean = false, onToggleNotify: () -> Unit, clockOf: (Long) -> String,
    portionRow: @Composable (Portion, Boolean) -> Unit, onStart: (BlockEntity) -> Unit, onLog: (BlockEntity) -> Unit,
    /** v9 row 43: an open «ثبت مشکوک» mark (not counted until the real minutes are given) */
    suspect: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    val color = subjectColor(b.subjectId)
    val k = LocalK.current
    val running = isToday && b.status == BlockStatus.PENDING && (b.actualStart != null || (b.start <= now && b.end > now))
    KCard(modifier.fillMaxWidth().animateContentSize(), onClick = { expanded = !expanded }, padding = 0.dp) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            // calm: the subject is one thin solid strip (no gradient, no second badge beside it)
            Box(Modifier.width(4.dp).fillMaxHeight().background(color))
            Column(Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(Fa.range(b.start, b.end), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(8.dp))
                    Text(Fa.duration(b.minutes), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.weight(1f))
                    if (b.compensation) { StatusPill("جبرانی", k.warning); Spacer(Modifier.width(4.dp)) }
                    if (suspect && !b.logged) StatusPill(ir.konkur.planner.data.ReportGate.LABEL, k.warning)
                    else if (running) StatusPill("در حال اجرا", k.grad1)
                    else if (b.logged) { if (ir.konkur.planner.notify.Unreported.label(b.status, b.logMode) == null) { StatusGlyph(b.status, 20.dp); Spacer(Modifier.width(4.dp)) }; StatusPill(pillText(b), statusColor(b)) }
                    IconButton(onToggleNotify, Modifier.size(48.dp)) {
                        Icon(if (b.notify) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsOff,
                            if (b.notify) "اعلان روشن" else "اعلان خاموش", Modifier.size(19.dp),
                            tint = if (b.notify) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline)
                    }
                }
                Text(name, style = MaterialTheme.typography.titleMedium)
                b.planNote?.let { Text(Fa.text(it), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
                if (b.pass > 1) Text("دور ${Fa.digits(b.pass)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // v10 (the user 2026-12-04 «شلوغه»): the steps and parts fold under one line; a tap on the card opens them
                // (nothing removed). The running block keeps its steps open.
                val open = expanded || running
                if (steps.isNotEmpty() && open) steps.forEach { SubStepRow(it) }
                if (open) ps.forEach { portionRow(it, expanded) }
                else Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    val n = if (steps.isNotEmpty()) steps.size else ps.size
                    AutoText(if (n > 1) "${Fa.digits(n)} گام، بزن تا ببینی" else ps.joinToString("، ") { ir.konkur.planner.data.ShortText.portion(it) },
                        Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(Icons.Filled.ExpandMore, "باز کردن گام‌ها", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                // v9 row 54: «چطور بنویسم» for this kind of block
                if (expanded) NoteGuideCard(ps, Modifier.padding(top = 8.dp))
                if (b.actualStart != null) Text("شروع واقعی: ${clockOf(b.actualStart)}" +
                        (b.actualEnd?.let { " · پایان: ${clockOf(it)}" } ?: ""),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (b.logged) Text(statusText(b), style = MaterialTheme.typography.labelMedium, color = statusColor(b))
                if (isToday || b.epochDay < today) {
                    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // calm: every card of the day had a filled «شروع» — now a tonal one and a plain «ثبت», so no row shouts
                        if (isToday && b.status == BlockStatus.PENDING && b.actualStart == null)
                            FilledTonalButton({ onStart(b) }, contentPadding = PaddingValues(horizontal = 18.dp)) { Icon(Icons.Filled.PlayArrow, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text("شروع") }
                        TextButton({ onLog(b) }) { Text(if (b.logged) "ویرایش ثبت" else "ثبت") }
                    }
                }
            }
        }
    }
}

@Composable
fun BreakChip(minutes: Int, from: Int? = null) {
    if (minutes <= 0) return
    // MyAppCfu «ردیفی»: with [from] the break is its own row with its exact time («استراحت ۱۰ دقیقه · ۱۶:۴۵ تا ۱۶:۵۵»)
    val row = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    // calm: a quiet line between two cards, not one more filled box
    Row(if (from == null) row else row.padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = if (from == null) Arrangement.Center else Arrangement.Start, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Coffee, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(6.dp))
        Text("استراحت ${Fa.duration(minutes)}" + (if (from != null) " · ${Fa.range(from, from + minutes)}" else ""),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun DiffDialog(d: PlanDiff, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, icon = { Icon(Icons.Filled.Autorenew, null) },
        title = { AutoText("برنامه به‌روز شد") },
        text = { Column { d.summaryFa().forEach { Text("· ${Fa.text(it)}", Modifier.padding(vertical = 2.dp)) } } },
        confirmButton = { TextButton(onDismiss) { AutoText("باشه") } })
}

/** Small quick-action menu for "today": lost time, extra time, cancel day. */
@Composable
fun DayAdjustDialog(vm: MainViewModel, onDismiss: () -> Unit) {
    var minutes by remember { mutableIntStateOf(30) }
    AlertDialog(onDismissRequest = onDismiss, title = { AutoText("تغییر وقت امروز") },
        text = {
            Column {
                Text("برنامه‌ی امروز و روزهای بعد خودکار جبران می‌شود؛ هیچ کاری حذف نمی‌شود.", style = MaterialTheme.typography.bodySmall)
                Stepper("چند دقیقه؟", minutes, 10..480, 10, { Fa.duration(it) }) { minutes = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton({ vm.lostTime(minutes); onDismiss() }, Modifier.weight(1f)) { AutoText("وقت کم دارم") }
                    FilledTonalButton({ vm.extraTime(minutes); onDismiss() }, Modifier.weight(1f)) { AutoText("وقت اضافه دارم") }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton({ vm.cantStudyToday(); onDismiss() }, Modifier.fillMaxWidth()) { AutoText("امروز اصلاً نمی‌توانم") }
                TextButton({ vm.resetToday(); onDismiss() }, Modifier.fillMaxWidth()) { AutoText("برگرداندن امروز به حالت عادی") }
            }
        }, confirmButton = { TextButton(onDismiss) { AutoText("بستن") } })
}


@Composable
fun SubStepRow(st: ir.konkur.engine.SubStep) {
    var open by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // v12: the line wraps (never cut, never shrunk); the «?» is a fixed 48dp icon at the row end
            Text(st.line, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            IconButton({ open = !open }, Modifier.size(48.dp)) {
                Icon(Icons.Outlined.HelpOutline, "این یعنی چی؟", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }
        androidx.compose.animation.AnimatedVisibility(open) { Text(st.note ?: MethodGuide.meaningOf(st.line), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}
