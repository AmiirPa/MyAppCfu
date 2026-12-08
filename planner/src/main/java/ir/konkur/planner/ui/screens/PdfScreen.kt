package ir.konkur.planner.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AColor
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import ir.konkur.engine.Fa
import ir.konkur.planner.data.PdfExport
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** PDF of today / the week / the month: in-app preview, share, save anywhere (SAF). */
@Composable
fun PdfScreen(vm: MainViewModel, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var kind by remember { mutableStateOf("day") }
    var day by remember { mutableLongStateOf(vm.today()) }
    var file by remember { mutableStateOf<File?>(null) }
    var pages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var pick by remember { mutableStateOf(false) }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val f = file ?: return@rememberLauncherForActivityResult
        if (uri != null) scope.launch(Dispatchers.IO) {
            runCatching { ctx.contentResolver.openOutputStream(uri)?.use { out -> f.inputStream().use { it.copyTo(out) } } }
            withContext(Dispatchers.Main) { vm.message = "PDF ذخیره شد." }
        }
    }
    LaunchedEffect(kind, day) {
        busy = true
        val f = withContext(Dispatchers.Default) { runCatching { PdfExport.export(ctx, vm.repo, kind, day) }.getOrNull() }
        file = f
        pages = if (f == null) emptyList() else withContext(Dispatchers.IO) {
            runCatching {
                PdfRenderer(ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY)).use { r ->
                    (0 until r.pageCount.coerceAtMost(6)).map { i ->
                        r.openPage(i).use { p ->
                            val scale = 1400f / maxOf(p.width, p.height)
                            val b = Bitmap.createBitmap((p.width * scale).toInt(), (p.height * scale).toInt(), Bitmap.Config.ARGB_8888)
                            b.eraseColor(AColor.WHITE); p.render(b, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY); b
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }
        busy = false
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("خروجی PDF", "برنامه‌ی روز، هفته یا ماه در یک فایل", onBack, icon = Icons.Filled.PictureAsPdf)
        Column(Modifier.padding(horizontal = 16.dp)) {
            Segmented(listOf("day", "week", "month"), kind, { when (it) { "day" -> "امروز"; "week" -> "کل هفته"; else -> "کل ماه" } },
                icon = { when (it) { "day" -> Icons.Filled.Today; "week" -> Icons.Filled.DateRange; else -> Icons.Filled.CalendarMonth } }) { kind = it }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                AssistChip({ pick = true }, { AutoText(Fa.dateWithWeekday(day), singleLine = true) }, leadingIcon = { Icon(Icons.Filled.EditCalendar, null) })
                Spacer(Modifier.weight(1f))
                FilledTonalIconButton({ file?.let { f ->
                    val uri = FileProvider.getUriForFile(ctx, ir.konkur.planner.PlannerNs.fileAuthority(ctx), f)
                    ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }, "ارسال PDF"))
                } }, enabled = file != null) { Icon(Icons.Filled.Share, "ارسال") }
                FilledTonalIconButton({ file?.let { saver.launch(it.name) } }, enabled = file != null) { Icon(Icons.Filled.SaveAlt, "ذخیره") }
            }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(16.dp))
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(pages) { b ->
                Image(b.asImageBitmap(), "صفحه", Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(androidx.compose.ui.graphics.Color.White), contentScale = ContentScale.FillWidth)
            }
        }
    }
    if (pick) JalaliDatePickerDialog(day, vm.today() - 60, vm.konkurDay(), vm.holidays(), onDismiss = { pick = false }) { pick = false; day = it }
}
