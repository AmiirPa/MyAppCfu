package ir.konkur.planner.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.MaterialTheme
import ir.konkur.planner.ui.components.PlannerText as Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.data.VoiceNoteEntity
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.v14.AnswerSheet
import ir.konkur.planner.v14.KonkurSubjects
import ir.konkur.planner.v14.V14Repo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/* ------------------------------------------------------------------ خلاصه‌ی صوتی (feature 6) */

@Composable
fun VoiceScreen(vm: MainViewModel, onBack: () -> Unit) {
    val list by vm.repo.db.v14().observeVoice().collectAsStateWithLifecycle(null)
    var rec by remember { mutableStateOf(false) }
    val player = rememberVoicePlayer()
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        V14Header("خلاصه‌های صوتی", "۱ تا ۲ دقیقه خلاصه با صدای خودت", onBack)
        val l = list ?: return@Column
        Column(Modifier.padding(horizontal = 16.dp)) { V14Button("ضبط خلاصه‌ی تازه", Modifier.fillMaxWidth(), Icons.Outlined.Mic) { rec = true } }
        if (l.isEmpty()) V14Empty(Icons.Outlined.GraphicEq, "بعد از هر درس، خلاصه‌اش را بلند بگو و ضبط کن؛ بعداً با هدفون گوش بده.")
        LazyColumn(contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(l, key = { it.id }) { v ->
                V14Card(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        V14IconButton(if (player.playing == v.id) Icons.Outlined.Stop else Icons.Outlined.PlayArrow, if (player.playing == v.id) "توقف" else "پخش") { player.toggle(v) }
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(v.title ?: (v.subject?.let { KonkurSubjects.fa(it) } ?: "خلاصه"), style = MaterialTheme.typography.titleMedium)
                            Text(AnswerSheet.clock((v.durationMs / 1000).toInt()) { Fa.digits(it) } + "، " +
                                Fa.date(java.time.Instant.ofEpochMilli(v.createdAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate().toEpochDay(), withYear = false),
                                style = MaterialTheme.typography.bodySmall, color = v14Text2())
                        }
                        V14IconButton(Icons.Outlined.DeleteOutline, "پاک کردن") { player.stop(); scope.launch { V14Repo.deleteVoice(v) } }
                    }
                }
            }
        }
    }
    if (rec) VoiceRecorderSheet(null, null, null) { rec = false }
}

class VoicePlayer { var playing by mutableStateOf<Long?>(null); var mp: MediaPlayer? = null
    fun stop() { runCatching { mp?.stop() }; runCatching { mp?.release() }; mp = null; playing = null }
    fun toggle(v: VoiceNoteEntity) {
        if (playing == v.id) { stop(); return }
        stop()
        runCatching { mp = MediaPlayer().apply { setDataSource(v.path); setOnCompletionListener { stop() }; prepare(); start() }; playing = v.id }.onFailure { stop() }
    }
}

@Composable
fun rememberVoicePlayer(): VoicePlayer { val p = remember { VoicePlayer() }; DisposableEffect(Unit) { onDispose { p.stop() } }; return p }

/** records with MediaRecorder (AAC in .m4a, app-private); RECORD_AUDIO is asked the first time «ضبط» is pressed, never before */
@Composable
fun VoiceRecorderSheet(blockId: Long?, subject0: String?, title0: String?, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var subject by remember { mutableStateOf(subject0) }
    var title by remember { mutableStateOf(title0 ?: "") }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var file by remember { mutableStateOf<File?>(null) }
    var startAt by remember { mutableLongStateOf(0L) }
    var elapsed by remember { mutableIntStateOf(0) }
    var denied by remember { mutableStateOf(false) }
    fun begin() {
        val f = File(V14Repo.voiceDir(ctx), "v_${System.currentTimeMillis()}.m4a")
        val r = (if (Build.VERSION.SDK_INT >= 31) MediaRecorder(ctx) else @Suppress("DEPRECATION") MediaRecorder())
        runCatching {
            r.setAudioSource(MediaRecorder.AudioSource.MIC); r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC); r.setAudioEncodingBitRate(64000); r.setAudioSamplingRate(44100)
            r.setMaxDuration(5 * 60_000); r.setOutputFile(f.absolutePath); r.prepare(); r.start()
            recorder = r; file = f; startAt = System.currentTimeMillis()
        }.onFailure { runCatching { r.release() }; f.delete() }
    }
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> if (ok) begin() else denied = true }
    LaunchedEffect(recorder) { while (recorder != null) { elapsed = ((System.currentTimeMillis() - startAt) / 1000).toInt(); delay(250) } }
    DisposableEffect(Unit) { onDispose { recorder?.let { runCatching { it.stop() }; runCatching { it.release() }; file?.delete() } } }
    V14BottomSheet({ if (recorder == null) onDone() }) {
        Text("خلاصه‌ی صوتی", fontSize = 17.sp)
        Spacer(Modifier.height(8.dp))
        V14Input("عنوان (اختیاری)", title, { title = it })
        Spacer(Modifier.height(8.dp))
        V14ChipRow(KonkurSubjects.ALL, KonkurSubjects.ALL.firstOrNull { it.key == subject }, { it.fa }) { subject = if (subject == it.key) null else it.key }
        Spacer(Modifier.height(16.dp))
        Text(AnswerSheet.clock(elapsed) { Fa.digits(it) }, Modifier.fillMaxWidth(), fontSize = 30.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        if (recorder == null) V14Button("شروع ضبط", Modifier.fillMaxWidth(), Icons.Outlined.Mic) {
            if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) begin() else perm.launch(Manifest.permission.RECORD_AUDIO)
        } else V14Button("پایان و ذخیره", Modifier.fillMaxWidth(), Icons.Outlined.Stop) {
            val r = recorder!!; val f = file!!; val dur = System.currentTimeMillis() - startAt
            val ok = runCatching { r.stop() }.isSuccess; runCatching { r.release() }; recorder = null
            if (ok && f.length() > 0) scope.launch { V14Repo.addVoice(f.absolutePath, dur, subject, title, blockId); onDone() } else { f.delete(); onDone() }
        }
        if (denied) Text("بدون اجازه‌ی میکروفون ضبط ممکن نیست. می‌توانی از تنظیمات گوشی اجازه بدهی.", style = MaterialTheme.typography.bodySmall,
            color = ir.konkur.planner.ui.theme.LocalK.current.danger, modifier = Modifier.padding(top = 8.dp))
    }
}
