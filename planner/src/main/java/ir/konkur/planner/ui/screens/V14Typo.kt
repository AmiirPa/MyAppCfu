package ir.konkur.planner.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.planner.art.*
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.ui.theme.LocalK
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * v14 «فونت و رنگ متن» (the user: «فونت ویجت عوض نمی‌شه … فونت دستی هم نمی‌شه گذاشت»): widgets and notifications, each with a
 * Persian font, an Arabic font, a Persian colour and an Arabic colour; the notification fields can be «مثل ویجت»; every one
 * has «پیش‌فرض». Live previews on a light and a dark card. «افزودن فونت» (SAF) copies a .ttf / .otf into the app, checks it
 * loads and reports Persian / Arabic glyphs; imported fonts are listed with the bundled ones and can be deleted.
 */
@Composable
fun TypoScreen(vm: MainViewModel, onBack: () -> Unit) {
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    val a = app ?: return
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var target by rememberSaveable { mutableStateOf("w") }
    var importMsg by remember { mutableStateOf<String?>(null) }
    val t = a.typo
    fun set(f: (Typo) -> Typo) = vm.updateApp { it.copy(typo = f(it.typo)) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) scope.launch { importMsg = FontImport.import(ctx, uri, vm) }
    }
    val customs = a.customFonts.ifEmpty { a.customFontPath?.let { mapOf(it to (a.customFontName ?: "فونت من")) } ?: emptyMap() }
    val imported = customs.map { (p, n) -> FontIds.ofPath(p) to n }
    val faList = BUNDLED_FONTS + imported
    val arList = VERSE_FONTS + BUNDLED_FONTS.filter { it.first !in VERSE_FONTS.map { v -> v.first } } + imported
    val w = target == "w"
    val faSel = if (w) t.wFa else t.nFa
    val arSel = if (w) t.wAr else t.nAr
    val faCol = if (w) t.wFaColor else t.nFaColor
    val arCol = if (w) t.wArColor else t.nArColor
    val pick = ir.konkur.planner.notify.FontPick.family(a)
    val appFont = if (a.customFontPath != null) "custom" else a.appFont
    val effFa = if (w) (t.wFa ?: pick ?: appFont) else (TypoResolve.notifFa(t, pick) ?: "system")
    val effAr = if (w) (t.wAr ?: ir.konkur.planner.notify.FontPick.verse(a)) else TypoResolve.notifAr(t, ir.konkur.planner.notify.FontPick.verse(a))
    val effFaCol = if (w) t.wFaColor else TypoResolve.notifFaColor(t)
    val effArCol = if (w) (t.wArColor ?: t.wFaColor) else TypoResolve.notifArColor(t)
    Column(Modifier.fillMaxSize()) {
        V14Header("فونت و رنگ متن", "فارسی و عربی، جدا برای ویجت و اعلان", onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                V14Chip("ویجت‌ها", w, Modifier.weight(1f)) { target = "w" }
                V14Chip("اعلان‌ها", !w, Modifier.weight(1f)) { target = "n" }
            }
            Spacer(Modifier.height(12.dp))
            TypoPreview(effFa, effAr, effFaCol, effArCol)
            V14Section("فونت فارسی")
            FontList(faList, faSel, if (w) "پیش‌فرض (فونت برنامه)" else "مثل ویجت") { id -> set { if (w) it.copy(wFa = id) else it.copy(nFa = id) } }
            V14Section("فونت عربی (آیه و متن اعراب‌دار)")
            FontList(arList, arSel, if (w) "پیش‌فرض (فونت آیه‌ها)" else "مثل ویجت") { id -> set { if (w) it.copy(wAr = id) else it.copy(nAr = id) } }
            V14Section("رنگ متن فارسی")
            ColorPick(faCol, if (w) "خودکار" else "مثل ویجت") { c -> set { if (w) it.copy(wFaColor = c) else it.copy(nFaColor = c) } }
            V14Section("رنگ متن عربی")
            ColorPick(arCol, if (w) "مثل متن فارسی" else "مثل ویجت") { c -> set { if (w) it.copy(wArColor = c) else it.copy(nArColor = c) } }
            Spacer(Modifier.height(12.dp))
            V14Button(if (w) "برگرداندن همه‌ی تنظیم‌های ویجت" else "برگرداندن همه‌ی تنظیم‌های اعلان", Modifier.fillMaxWidth(), secondary = true) {
                set { if (w) it.copy(wFa = null, wAr = null, wFaColor = null, wArColor = null) else it.copy(nFa = null, nAr = null, nFaColor = null, nArColor = null) }
            }
            V14Section("افزودن فونت")
            V14Card(Modifier.fillMaxWidth()) {
                Text("یک فایل ‎.ttf‎ یا ‎.otf‎ انتخاب کن؛ داخل برنامه کپی می‌شود و در همه‌ی فهرست‌های بالا می‌آید.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                V14Button("افزودن فونت", Modifier.fillMaxWidth(), Icons.Outlined.UploadFile) {
                    picker.launch(arrayOf("font/ttf", "font/otf", "font/sfnt", "application/x-font-ttf", "application/x-font-otf", "application/font-sfnt", "application/octet-stream"))
                }
                importMsg?.let { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp)) }
                customs.forEach { (path, name) ->
                    V14Hairline(Modifier.padding(top = 8.dp))
                    val ff = rememberFamily(FontIds.ofPath(path))
                    V14Row(name, FontImport.glyphLine(path), trailing = { V14IconButton(Icons.Outlined.DeleteOutline, "پاک کردن فونت") {
                        // a deleted font is removed from every setting that used it
                        val id = FontIds.ofPath(path)
                        set { ty -> ty.copy(wFa = ty.wFa.takeIf { it != id }, wAr = ty.wAr.takeIf { it != id }, nFa = ty.nFa.takeIf { it != id }, nAr = ty.nAr.takeIf { it != id }) }
                        vm.deleteCustomFont(path)
                    } })
                    Text("نمونه: کنکور ۱۴۰۶ — إِنَّ مَعَ الْعُسْرِ يُسْرًا", fontFamily = ff, fontSize = 16.sp)
                }
            }
            Spacer(Modifier.height(48.dp))
        }
    }
}

@Composable
private fun rememberFamily(id: String?): FontFamily? {
    val ctx = LocalContext.current
    return remember(id) { id?.let { runCatching { FontFamily(androidx.compose.ui.text.font.Typeface(Fonts.get(ctx, it, 0))) }.getOrNull() } }
}

/** a light and a dark card: «جلسه‌ی بعد» in the Persian font / colour and a verse in the Arabic font / colour */
@Composable
private fun TypoPreview(fa: String, ar: String, faCol: Int?, arCol: Int?) {
    val fFa = rememberFamily(fa.takeIf { it != "system" }); val fAr = rememberFamily(ar)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(false, true).forEach { dark ->
            val bg = if (dark) Color(0xFF16171D) else Color.White
            val auto = if (dark) Color(0xFFF2F3F8) else Color(0xFF15171F)
            Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(bg).border(hairline(), v14Border(), RoundedCornerShape(12.dp)).padding(12.dp)) {
                Text("جلسه‌ی بعد: عربی ۱۲، ۱۷:۰۶ تا ۱۷:۴۰", fontFamily = fFa, fontSize = 14.sp, color = faCol?.let { Color(it) } ?: auto)
                Spacer(Modifier.height(6.dp))
                Text("إِنَّ مَعَ الْعُسْرِ يُسْرًا", fontFamily = fAr, fontSize = 18.sp, color = (arCol ?: faCol)?.let { Color(it) } ?: auto,
                    style = MaterialTheme.typography.bodyLarge.copy(localeList = LocaleList("ar")))
            }
        }
    }
}

/** fonts as chips, each drawn in its own font; [none] = the «default / like widget» chip (null) */
@Composable
private fun FontList(list: List<Pair<String, String>>, sel: String?, none: String, onPick: (String?) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        V14Chip(none, sel == null) { onPick(null) }
        list.forEach { (id, label) ->
            val ff = rememberFamily(id)
            val acc = v14Accent(); val selected = sel == id
            Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.heightIn(min = 36.dp).clip(RoundedCornerShape(8.dp)).background(if (selected) acc.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface)
                    .border(if (selected) 1.5.dp else hairline(), if (selected) acc else v14Border(), RoundedCornerShape(8.dp)).clickable { onPick(id) }
                    .padding(horizontal = 12.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
                    Text(label, fontFamily = ff, fontSize = 14.sp, color = if (selected) acc else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

/** preset palette + hex field + HSV sliders, with a contrast warning on light / dark backgrounds; null = [none] */
@Composable
private fun ColorPick(cur: Int?, none: String, onPick: (Int?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        V14Chip(none, cur == null) { onPick(null) }
        TypoColor.PRESETS.forEach { c ->
            Box(Modifier.size(48.dp).clickable { onPick(c) }, contentAlignment = Alignment.Center) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(Color(c)).border(if (cur == c) 2.dp else hairline(), if (cur == c) v14Accent() else v14Border(), CircleShape))
            }
        }
        V14Chip("رنگ دلخواه", open) { open = !open }
    }
    if (cur != null) TypoColor.warning(cur)?.let { Text(it, color = LocalK.current.warning, style = MaterialTheme.typography.bodySmall) }
    if (open) {
        var hex by remember(cur) { mutableStateOf(cur?.let { TypoColor.hex(it) } ?: "#") }
        val hsv = remember(cur) { FloatArray(3).also { android.graphics.Color.colorToHSV(cur ?: 0xFF1D4ED8.toInt(), it) } }
        var h by remember(cur) { mutableFloatStateOf(hsv[0]) }; var s by remember(cur) { mutableFloatStateOf(hsv[1]) }; var v by remember(cur) { mutableFloatStateOf(hsv[2]) }
        V14Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            V14Input("کد رنگ (مثل ‎#1D4ED8‎)", hex, { hex = it; TypoColor.parse(it)?.let(onPick) }, error = if (hex.length >= 7 && TypoColor.parse(hex) == null) "کد رنگ درست نیست" else null)
            Text("رنگ", style = MaterialTheme.typography.labelMedium, color = v14Text2(), modifier = Modifier.padding(top = 8.dp))
            Slider(h, { h = it }, Modifier.dpadSlider(h, 0f..359f, onFinished = { onPick(TypoColor.hsv(h, s, v)) }) { h = it }, valueRange = 0f..359f, onValueChangeFinished = { onPick(TypoColor.hsv(h, s, v)) })
            Text("پررنگی", style = MaterialTheme.typography.labelMedium, color = v14Text2())
            Slider(s, { s = it }, Modifier.dpadSlider(s, onFinished = { onPick(TypoColor.hsv(h, s, v)) }) { s = it }, onValueChangeFinished = { onPick(TypoColor.hsv(h, s, v)) })
            Text("روشنی", style = MaterialTheme.typography.labelMedium, color = v14Text2())
            Slider(v, { v = it }, Modifier.dpadSlider(v, onFinished = { onPick(TypoColor.hsv(h, s, v)) }) { v = it }, onValueChangeFinished = { onPick(TypoColor.hsv(h, s, v)) })
            Box(Modifier.fillMaxWidth().height(24.dp).clip(RoundedCornerShape(8.dp)).background(Color(TypoColor.hsv(h, s, v))))
        }
    }
}

/** «افزودن فونت»: copy → validate (loads, not the default face, > 1 KB) → Persian / Arabic glyph check → listed */
object FontImport {
    fun glyphs(path: String): Pair<Boolean, Boolean> = runCatching {
        val tf = android.graphics.Typeface.createFromFile(path)
        val p = android.graphics.Paint().apply { typeface = tf }
        (p.hasGlyph("پ") && p.hasGlyph("گ") && p.hasGlyph("ی")) to (p.hasGlyph("ة") && p.hasGlyph("\u064E") && p.hasGlyph("ب"))
    }.getOrDefault(false to false)
    fun glyphLine(path: String): String { val (fa, ar) = glyphs(path)
        return listOf(if (fa) "حروف فارسی دارد" else "حروف فارسی ندارد", if (ar) "حروف و اعراب عربی دارد" else "اعراب عربی ندارد").joinToString("، ") }

    suspend fun import(ctx: android.content.Context, uri: Uri, vm: MainViewModel): String = withContext(Dispatchers.IO) {
        val name = runCatching { ctx.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null } }.getOrNull()
            ?: uri.lastPathSegment?.substringAfterLast('/') ?: "font.ttf"
        val ext = if (name.lowercase().endsWith(".otf")) "otf" else "ttf"
        val dir = File(ir.konkur.planner.PlannerNs.files(ctx), "fonts").apply { mkdirs() }
        val f = File(dir, "custom_${System.currentTimeMillis()}.$ext")
        val copied = runCatching { ctx.contentResolver.openInputStream(uri)!!.use { inp -> f.outputStream().use { inp.copyTo(it) } }; true }.getOrDefault(false)
        if (!copied) return@withContext "فایل خوانده نشد."
        val tf = runCatching { android.graphics.Typeface.createFromFile(f) }.getOrNull()
        if (tf == null || tf == android.graphics.Typeface.DEFAULT || f.length() < 1000) { f.delete(); return@withContext "این فایل فونت سالم نیست؛ یک فایل ‎ttf‎ یا ‎otf‎ دیگر انتخاب کن." }
        val label = name.substringBeforeLast('.')
        vm.repo.prefs.updateApp { it.copy(customFonts = it.customFonts + (f.absolutePath to label)) }
        Fonts.clear()
        "فونت «$label» اضافه شد؛ " + glyphLine(f.absolutePath) + ". حالا از فهرست بالا انتخابش کن."
    }
}
