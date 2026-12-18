package ir.konkur.planner.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.data.DoubtEntity
import ir.konkur.planner.data.LessonIndex
import ir.konkur.planner.data.WrongItemEntity
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import ir.konkur.planner.v14.KonkurSubjects
import ir.konkur.planner.v14.V14Repo
import ir.konkur.planner.v14.WrongReturn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/* ------------------------------------------------------------------ photo helpers */

/** pick from the gallery (Photo Picker, no permission) or take one with the camera app (FileProvider; no CAMERA permission) */
class PhotoActions(val pick: () -> Unit, val take: () -> Unit)

@Composable
fun rememberPhotoActions(onPath: (String) -> Unit): PhotoActions {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<File?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { V14Repo.importPhoto(ctx, uri)?.let(onPath) }
    }
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val f = pending; pending = null
        if (ok && f != null && f.length() > 0) onPath(f.absolutePath) else f?.delete()
    }
    return remember {
        PhotoActions(
            pick = { runCatching { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) } },
            take = {
                runCatching {
                    val f = V14Repo.newPhotoFile(ctx); pending = f
                    camera.launch(FileProvider.getUriForFile(ctx, ir.konkur.planner.PlannerNs.fileAuthority(ctx), f))
                }
            })
    }
}

/** a stored photo, decoded off the main thread at a small size; tap → full screen */
@Composable
fun V14Photo(path: String, modifier: Modifier = Modifier, height: Int = 160) {
    val bmp by produceState<android.graphics.Bitmap?>(null, path) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }; BitmapFactory.decodeFile(path, o)
                var s = 1; while (o.outWidth / (s * 2) >= 1080) s *= 2
                BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = s })
            }.getOrNull()
        }
    }
    var full by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    Box(modifier.fillMaxWidth().height(height.dp).clip(shape).background(MaterialTheme.colorScheme.surfaceVariant).clickable { full = true }, contentAlignment = Alignment.Center) {
        val b = bmp
        if (b != null) Image(b.asImageBitmap(), "عکس", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Text("عکس", color = v14Text2())
    }
    if (full && bmp != null) androidx.compose.ui.window.Dialog({ full = false }, androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black).clickable { full = false }, contentAlignment = Alignment.Center) {
            Image(bmp!!.asImageBitmap(), "عکس", Modifier.fillMaxWidth(), contentScale = ContentScale.Fit)
        }
    }
}

@Composable
private fun PhotoRow(photo: String?, actions: PhotoActions, onClear: () -> Unit) {
    if (photo != null) {
        V14Photo(photo)
        V14Ghost("برداشتن عکس", color = LocalK.current.danger, onClick = onClear)
    } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        V14Button("گرفتن عکس", Modifier.weight(1f), Icons.Outlined.PhotoCamera, secondary = true, onClick = actions.take)
        V14Button("از گالری", Modifier.weight(1f), Icons.Outlined.Image, secondary = true, onClick = actions.pick)
    }
}

/* ------------------------------------------------------------------ دفتر غلط‌ها (feature 2) */

@Composable
fun WrongsScreen(vm: MainViewModel, go: (String) -> Unit, onBack: () -> Unit) {
    val all by vm.repo.db.v14().observeWrongs().collectAsStateWithLifecycle(null)
    val today = V14Repo.today()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    var askDelete by remember { mutableStateOf<WrongItemEntity?>(null) }
    Column(Modifier.fillMaxSize()) {
        V14Header("دفتر غلط‌ها", "برمی‌گردند: ۱، ۳، ۷ و ۲۱ روز بعد", onBack) { V14IconButton(Icons.Outlined.Add, "افزودن") { go("wrong_add") } }
        val list = all ?: run { Text("در حال خواندن…", Modifier.padding(16.dp), color = v14Text2()); return@Column }
        val due = list.filter { WrongReturn.isDue(WrongReturn.State(it.baseDay, it.stage, it.nextDue), today, it.mastered) || (!it.mastered && WrongReturn.readyToMaster(WrongReturn.State(it.baseDay, it.stage, it.nextDue))) }
        val shown = when (tab) { 0 -> due; 1 -> list.filter { !it.mastered }; else -> list.filter { it.mastered } }
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            V14Chip("امروز (${Fa.digits(due.size)})", tab == 0) { tab = 0 }
            V14Chip("همه", tab == 1) { tab = 1 }
            V14Chip("مسلط", tab == 2) { tab = 2 }
        }
        if (shown.isEmpty()) V14Empty(Icons.Outlined.TaskAlt, when (tab) { 0 -> "امروز سؤالی برای دوباره‌حل‌کردن نداری."; 1 -> "هنوز سؤال غلطی ثبت نکرده‌ای."; else -> "هنوز سؤالی را مسلط علامت نزده‌ای." },
            if (tab != 2) "ثبت سؤال غلط" else null) { go("wrong_add") }
        LazyColumn(contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(shown, key = { it.id }) { w ->
                val st = WrongReturn.State(w.baseDay, w.stage, w.nextDue)
                V14Card(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(KonkurSubjects.fa(w.subject) + (w.lesson?.let { "، $it" } ?: ""), style = MaterialTheme.typography.titleMedium)
                            Text("نوع خطا: ${WrongReturn.reasonFa(w.reason)}، بازگشت ${Fa.digits(w.stage)} از ۴" +
                                (w.nextDue?.takeIf { !w.mastered }?.let { if (it <= today) "، امروز" else "، بعدی ${Fa.date(it, withYear = false)}" } ?: ""),
                                style = MaterialTheme.typography.bodySmall, color = v14Text2())
                        }
                        V14IconButton(Icons.Outlined.DeleteOutline, "پاک کردن") { askDelete = w }
                    }
                    w.text?.let { Spacer(Modifier.height(8.dp)); Text(it, style = MaterialTheme.typography.bodyLarge) }
                    w.photoPath?.let { Spacer(Modifier.height(8.dp)); V14Photo(it) }
                    Spacer(Modifier.height(12.dp))
                    when {
                        w.mastered -> V14Button("برگرداندن به مرور", Modifier.fillMaxWidth(), secondary = true) { scope.launch { V14Repo.setMastered(w, false) } }
                        WrongReturn.readyToMaster(st) -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            V14Button("مسلط شدم", Modifier.weight(1f), Icons.Outlined.Verified) { scope.launch { V14Repo.setMastered(w, true) } }
                            V14Button("یک دور دیگر", Modifier.weight(1f), secondary = true) { scope.launch { V14Repo.reviewWrong(w, false) } }
                        }
                        WrongReturn.isDue(st, today, w.mastered) -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            V14Button("بلد بودم", Modifier.weight(1f), Icons.Outlined.Check) { scope.launch { V14Repo.reviewWrong(w, true) } }
                            V14Button("باز هم غلط", Modifier.weight(1f), secondary = true) { scope.launch { V14Repo.reviewWrong(w, false) } }
                        }
                        else -> V14Ghost("الان مسلط شدم", onClick = { scope.launch { V14Repo.setMastered(w, true) } })
                    }
                }
            }
        }
    }
    askDelete?.let { w -> V14Confirm("این سؤال پاک شود؟", "از دفتر غلط‌ها پاک می‌شود.", "پاک کن", { scope.launch { V14Repo.deleteWrong(w) }; askDelete = null }) { askDelete = null } }
}

@Composable
fun WrongAddScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var subject by rememberSaveable { mutableStateOf(KonkurSubjects.KEYS.first()) }
    var lesson by rememberSaveable { mutableStateOf("") }
    var text by rememberSaveable { mutableStateOf("") }
    var photo by rememberSaveable { mutableStateOf<String?>(null) }
    var reason by rememberSaveable { mutableStateOf(WrongReturn.REASON_CONCEPT) }
    val actions = rememberPhotoActions { photo = it }
    Column(Modifier.fillMaxSize()) {
        V14Header("ثبت سؤال غلط", null, onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Text("درس", style = MaterialTheme.typography.bodySmall, color = v14Text2())
            V14ChipRow(KonkurSubjects.ALL, KonkurSubjects.ALL.first { it.key == subject }, { it.fa }) { subject = it.key }
            Spacer(Modifier.height(12.dp))
            V14Input("مبحث یا فصل (اختیاری)", lesson, { lesson = it })
            Spacer(Modifier.height(12.dp))
            V14Input("متن سؤال یا نکته‌اش", text, { text = it }, minLines = 3, helper = "متن یا عکس، یکی کافی است")
            Spacer(Modifier.height(12.dp))
            PhotoRow(photo, actions) { photo?.let { runCatching { File(it).delete() } }; photo = null }
            Spacer(Modifier.height(12.dp))
            Text("چرا غلط شد؟", style = MaterialTheme.typography.bodySmall, color = v14Text2())
            V14ChipRow(WrongReturn.REASONS, WrongReturn.REASONS.first { it.first == reason }, { it.second }) { reason = it.first }
            Spacer(Modifier.height(12.dp))
            val plan = WrongReturn.plan(V14Repo.today())
            Text("دوباره نشانت می‌دهد: " + plan.joinToString("، ") { Fa.date(it, withYear = false) }, style = MaterialTheme.typography.bodySmall, color = v14Text2())
            Spacer(Modifier.height(16.dp))
            V14Button("ذخیره", Modifier.fillMaxWidth(), Icons.Outlined.Check, enabled = text.isNotBlank() || photo != null) {
                scope.launch { V14Repo.addWrong(subject, lesson, text, photo, reason); onBack() }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

/* ------------------------------------------------------------------ اشکال‌ها (feature 4) */

@Composable
fun DoubtsScreen(vm: MainViewModel, openAdd: Boolean, onBack: () -> Unit) {
    val all by vm.repo.db.v14().observeDoubts().collectAsStateWithLifecycle(null)
    var adding by rememberSaveable { mutableStateOf(openAdd) }
    var showResolved by rememberSaveable { mutableStateOf(false) }
    var resolving by remember { mutableStateOf<DoubtEntity?>(null) }
    var linking by remember { mutableStateOf<DoubtEntity?>(null) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        V14Header("اشکال‌ها", "ثبت سریع، بعداً بپرس و حل کن", onBack) { V14IconButton(Icons.Outlined.Add, "اشکال تازه") { adding = true } }
        val list = all ?: return@Column
        val open = list.filter { !it.resolved }; val done = list.filter { it.resolved }
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            V14Chip("باز (${Fa.digits(open.size)})", !showResolved) { showResolved = false }
            V14Chip("حل‌شده (${Fa.digits(done.size)})", showResolved) { showResolved = true }
        }
        val shown = if (showResolved) done else open
        if (shown.isEmpty()) V14Empty(Icons.Outlined.HelpOutline, if (showResolved) "هنوز اشکالی حل نشده." else "اشکال بازی نداری. هر وقت گیر کردی، با یک عکس ثبتش کن.",
            if (!showResolved) "اشکال تازه" else null) { adding = true }
        LazyColumn(contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(shown, key = { it.id }) { d ->
                V14Card(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(d.subject?.let { KonkurSubjects.fa(it) } ?: "بدون درس", style = MaterialTheme.typography.titleMedium)
                            Text(Fa.date(java.time.Instant.ofEpochMilli(d.createdAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay(), withYear = false) +
                                (d.lessonTitle?.let { "، ${Fa.text(it)}" } ?: ""), style = MaterialTheme.typography.bodySmall, color = v14Text2())
                        }
                        V14IconButton(Icons.Outlined.DeleteOutline, "پاک کردن") { scope.launch { V14Repo.deleteDoubt(d) } }
                    }
                    d.text?.let { Spacer(Modifier.height(8.dp)); Text(it, style = MaterialTheme.typography.bodyLarge) }
                    d.photoPath?.let { Spacer(Modifier.height(8.dp)); V14Photo(it) }
                    d.answer?.let { Spacer(Modifier.height(8.dp)); Text("جواب: $it", style = MaterialTheme.typography.bodyMedium, color = LocalK.current.success) }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!d.resolved) V14Button("حل شد", Modifier.weight(1f), Icons.Outlined.Check) { resolving = d }
                        else V14Button("باز کن", Modifier.weight(1f), secondary = true) { scope.launch { V14Repo.resolveDoubt(d, null, false) } }
                        V14Button(if (d.lessonId == null) "وصل به درس" else "تغییر درس", Modifier.weight(1f), secondary = true) { linking = d }
                    }
                }
            }
        }
    }
    if (adding) DoubtSheet(null, onDone = { adding = false })
    resolving?.let { d ->
        var ans by remember { mutableStateOf("") }
        V14BottomSheet({ resolving = null }) {
            Text("جواب یا نکته‌اش (اختیاری)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            V14Input("جواب", ans, { ans = it }, minLines = 2)
            Spacer(Modifier.height(16.dp))
            V14Button("ثبت «حل شد»", Modifier.fillMaxWidth()) { scope.launch { V14Repo.resolveDoubt(d, ans) }; resolving = null }
        }
    }
    linking?.let { d -> LessonPicker(vm, d.subject, onPick = { id, t -> scope.launch { V14Repo.linkDoubt(d, id, t) }; linking = null }) { linking = null } }
}

/** quick doubt capture (Home, a running session, the shortcut): photo first, subject, optional text; saved in one tap */
@Composable
fun DoubtSheet(blockId: Long?, subject0: String? = null, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    var subject by remember { mutableStateOf(subject0) }
    var text by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf<String?>(null) }
    val actions = rememberPhotoActions { photo = it }
    V14BottomSheet(onDone) {
        Text("اشکال تازه", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        PhotoRow(photo, actions) { photo?.let { runCatching { File(it).delete() } }; photo = null }
        Spacer(Modifier.height(12.dp))
        V14Input("چه چیزی را نفهمیدی؟", text, { text = it }, minLines = 2)
        Spacer(Modifier.height(8.dp))
        V14ChipRow(KonkurSubjects.ALL, KonkurSubjects.ALL.firstOrNull { it.key == subject }, { it.fa }) { subject = if (subject == it.key) null else it.key }
        Spacer(Modifier.height(16.dp))
        V14Button("ذخیره", Modifier.fillMaxWidth(), Icons.Outlined.Check, enabled = text.isNotBlank() || photo != null) {
            scope.launch { V14Repo.addDoubt(text, photo, subject, null, null, blockId); onDone() }
        }
    }
}

/** lessons of the plan (LessonIndex) filtered by the Konkur subject, searchable */
@Composable
fun LessonPicker(vm: MainViewModel, subject: String?, onPick: (String?, String?) -> Unit, onDismiss: () -> Unit) {
    val today = V14Repo.today()
    val rows by produceState<List<LessonIndex.Row>?>(null) {
        value = withContext(Dispatchers.Default) {
            val bs = vm.repo.db.blocks().range(today - 400, today + 400).map { LessonIndex.B(it.epochDay, it.status, vm.repo.portions(it)) }
            LessonIndex.build(bs, today)
        }
    }
    var q by remember { mutableStateOf("") }
    V14BottomSheet(onDismiss) {
        Text("وصل به درس", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        V14Input("جست‌وجو", q, { q = it })
        val r = rows
        if (r == null) Text("در حال خواندن…", color = v14Text2(), modifier = Modifier.padding(16.dp))
        else {
            val f = r.filter { (subject == null || KonkurSubjects.ofAppSubject(it.subjectId) == subject) && (q.isBlank() || it.title.contains(q.trim())) }.take(60)
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                V14Row("بدون درس", null, Icons.Outlined.LinkOff, onClick = { onPick(null, null) })
                f.forEach { row -> V14Hairline(); V14Row(Fa.text(row.title), vm.subjectTitle(row.subjectId), onClick = { onPick(row.unitId, row.title) }) }
                if (f.isEmpty()) Text("درسی پیدا نشد.", color = v14Text2(), modifier = Modifier.padding(16.dp))
            }
        }
    }
}

/** bottom sheet: radius 24 top, handle 36×4, scrim 40% (M3 sheet re-skinned; no Material look) */
@Composable
fun V14BottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onDismiss, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp, scrimColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.4f),
        dragHandle = { Box(Modifier.padding(vertical = 12.dp).size(36.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(v14Border())) }) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp).imePadding(), content = content)
    }
}
