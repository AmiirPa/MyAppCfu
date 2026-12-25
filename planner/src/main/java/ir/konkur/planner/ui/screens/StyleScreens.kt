package ir.konkur.planner.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.konkur.engine.Fa
import ir.konkur.planner.art.*
import ir.konkur.planner.data.AppPrefs
import ir.konkur.planner.notify.Notifications
import ir.konkur.planner.ui.MainViewModel
import ir.konkur.planner.ui.components.*
import ir.konkur.planner.widget.W4Kind
import ir.konkur.planner.widget.W4
import ir.konkur.planner.widget.W4Snap
import ir.konkur.planner.widget.WidgetStyles
import ir.konkur.planner.widget.Widgets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val SWATCHES = listOf(0xFFFFFFFF, 0xFF15171F, 0xFF1E2233, 0xFFF4F1EA, 0xFF5B6CF0, 0xFF8E5CF0, 0xFF1E9E8F, 0xFF2BB673,
    0xFFF2A93B, 0xFFE5484D, 0xFFE0457B, 0xFF1E88E5, 0xFF6D4C41, 0xFF37474F).map { it.toInt() }

/** Settings screen: customise widgets (group "w") or notifications (group "n"). */
@Composable
fun StyleScreen(vm: MainViewModel, group: String, onBack: () -> Unit) {
    val targets: List<Pair<String, String>> = if (group == "w") listOf("all" to "همه‌ی ویجت‌ها") + W4Kind.entries.map { it.name to it.fa }
        else listOf("all" to "همه‌ی اعلان‌ها") + Fields.notifTitles.entries.map { it.key to it.value }
    var target by remember { mutableStateOf("all") }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(if (group == "w") "شخصی‌سازی ویجت‌ها" else "شخصی‌سازی اعلان‌ها", "هر کدام جدا، یا برای همه", onBack)
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(targets) { (k, t) -> FilterChip(target == k, { target = k }, { AutoText(t, singleLine = true) }, shape = RoundedCornerShape(12.dp)) }
        }
        StyleEditor(vm, group, "$group:$target", if (group == "w") W4Kind.entries.firstOrNull { it.name == target } ?: W4Kind.NEXT else null,
            if (group == "n") (if (target == "all") "study" else target) else null, Modifier.weight(1f))
    }
}

/**
 * Live-preview editor of one ArtStyle key ("w:all", "w:SCHEDULE", "wid:42", "n:all", "n:study"…).
 * [onSaved] non-null → explicit save button (widget configuration screen); otherwise every change is saved at once.
 */
@Composable
fun StyleEditor(vm: MainViewModel, group: String, key: String, widget: W4Kind?, notifType: String?, modifier: Modifier = Modifier,
                onSaved: (() -> Unit)? = null) {
    val ctx = LocalContext.current
    val app by vm.appPrefs.collectAsStateWithLifecycle()
    val a = app ?: return
    var st by remember(key) { mutableStateOf(a.styles[key] ?: ArtStyle()) }
    fun upd(n: ArtStyle) { st = n; if (onSaved == null) vm.setStyle(key, n) }
    // effective style for the preview: this level over its parents
    val parentStyle = when {
        key.startsWith("wid:") && widget != null -> WidgetStyles.style4(a, widget, null)
        key.startsWith("w:") && key != "w:all" -> a.styles["w:all"] ?: ArtStyle()
        key.startsWith("n:") && key != "n:all" -> a.styles["n:all"] ?: ArtStyle()
        else -> ArtStyle()
    }
    val eff = st.over(parentStyle)
    // v13 picker families: an instance of a family host shows the variant chosen here («نوع ویجت»)
    val wk: W4Kind? = widget?.let { w -> if (key.startsWith("wid:")) W4Kind.variants(w).firstOrNull { it.name == st.variant } ?: w else w }
    var snap by remember { mutableStateOf<W4Snap?>(null) }
    LaunchedEffect(Unit) { if (widget != null) snap = withContext(Dispatchers.Default) { runCatching { W4Snap.load(ctx) }.getOrNull() ?: W4Snap.EMPTY } }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    var previewSize by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    LaunchedEffect(eff, notifType, a.accent, a.dynamicColor, a.statusColors) {
        if (widget == null) preview = withContext(Dispatchers.Default) { runCatching { notifPreview(ctx, a, notifType ?: "study", eff) }.getOrNull() }
    }
    Column(modifier.fillMaxWidth()) {
        // v6: the preview scrolls with the settings (it used to stay on top and cut the section under it)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp).clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest).padding(16.dp),
                contentAlignment = Alignment.Center) {
                if (widget != null) {
                    val sn = snap
                    if (sn != null) {
                        // v9 row 46/47: preview at the size the widget will have (and other launcher sizes)
                        val wv = wk ?: widget
                        val (wDp, hDp) = previewSize?.let { (cw, ch) -> (70f * cw - 30f + 16f) to (90f * ch - 20f) } ?: (W4.defaultW(widget) to W4.defaultH(widget))
                        // the real RemoteViews the launcher will show, inflated here: what you see is what you get
                        // v13 (the 4-cell previews ran past the card on 320–360dp phones and cut the buttons at the sides):
                        // the real-size widget is scaled down to the card width, never clipped
                        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        val k = minOf(1f, maxWidth.value / wDp)
                        Box(Modifier.width((wDp * k).dp).height((hDp * k).dp), contentAlignment = Alignment.Center) {
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = { c -> android.widget.FrameLayout(c) },
                            modifier = Modifier.requiredSize(wDp.dp, hDp.dp).graphicsLayer { scaleX = k; scaleY = k },
                            update = { fl ->
                                runCatching {
                                    val rv = W4.render(fl.context, wv, -1, sn, W4.look(fl.context, a, wv, null, eff), wDp, hDp)
                                    fl.removeAllViews(); fl.addView(rv.apply(fl.context, fl))
                                }
                            })
                        } }
                    } else Box(Modifier.height(140.dp))
                } else preview?.let { Image(it.asImageBitmap(), "پیش‌نمایش", Modifier.fillMaxWidth().heightIn(max = 260.dp), contentScale = ContentScale.Fit) }
                    ?: Box(Modifier.height(140.dp))
            }
            if (widget != null && key.startsWith("wid:") && W4Kind.variants(widget).size > 1) {
                AutoText("نوع ویجت", style = MaterialTheme.typography.labelLarge)
                ChoiceChips(W4Kind.variants(widget).map { it.name }, (wk ?: widget).name,
                    { ir.konkur.planner.art.WidgetFamilies.VARIANT_FA[it] ?: it }) { k -> upd(st.copy(variant = k)) }
                Spacer(Modifier.height(10.dp))
            }
            if (widget != null) {
                AutoText("اندازه‌ی پیش‌نمایش", style = MaterialTheme.typography.labelLarge)
                ChoiceChips(listOf("default") + PREVIEW_SIZES.map { "${it.first}x${it.second}" }, previewSize?.let { "${it.first}x${it.second}" } ?: "default",
                    { if (it == "default") "اندازه‌ی خودش" else it.split('x').let { p -> "${Fa.digits(p[0])}×${Fa.digits(p[1])}" } }) { k ->
                    previewSize = if (k == "default") null else k.split('x').let { p -> p[0].toInt() to p[1].toInt() }
                }
                Spacer(Modifier.height(10.dp))
            }
            // one look: inside the app every widget and notification uses the app's own font («ظاهر» of the app, «فونت گوشی»
            // included), so the planner's own font pickers are not shown there; size, weight and alignment stay
            val hostedFont = remember { ir.konkur.planner.bridge.PlannerSync.hosted(ctx) }
            SectionCard(title = if (hostedFont) "نوشته" else "فونت", icon = Icons.Filled.FontDownload) {
                if (hostedFont) AutoText("فونت همان فونت برنامه است؛ از «ظاهر» برنامه عوضش کن.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 6.dp))
                else {
                // v13: grouped «ساده / رسمی / تزئینی», each chip in its own font at a normalized size; custom fonts long-press
                val customs = a.customFonts.ifEmpty { a.customFontPath?.let { mapOf(it to (a.customFontName ?: "فونت من")) } ?: emptyMap() }
                // v13.1: an imported font picked HERE is this widget's own («file:<path>»), not the app-wide custom font
                val selFont = st.font ?: "app"
                GroupedFontChips(if (selFont.startsWith(ir.konkur.planner.art.Fonts.FILE)) "custom" else selFont, listOf(FontChoice("app", "مثل برنامه", if (a.customFontPath != null) "custom" else a.appFont)),
                    customs, ir.konkur.planner.art.Fonts.pathOf(selFont) ?: a.customFontPath.takeIf { selFont == "custom" },
                    { upd(st.copy(font = it)) },
                    { path -> if (widget != null) upd(st.copy(font = ir.konkur.planner.art.Fonts.FILE + path)) else { vm.pickCustomFont(path); upd(st.copy(font = "custom")) } },
                    { p2, n -> vm.renameCustomFont(p2, n) }, { p2 -> vm.deleteCustomFont(p2) })
                FontImportChip(vm)
                }
                AutoText("اندازه‌ی نوشته: ${ir.konkur.planner.ui.components.Pct.of((eff.fontScale ?: 1f).toDouble() / 1.0)}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 10.dp))
                Slider(st.fontScale ?: eff.fontScale ?: 1f, { upd(st.copy(fontScale = Math.round(it * 20) / 20f)) }, Modifier.dpadSlider(st.fontScale ?: eff.fontScale ?: 1f, 0.75f..1.5f, 14) { upd(st.copy(fontScale = Math.round(it * 20) / 20f)) }, valueRange = 0.75f..1.5f, steps = 14)
                AutoText("وزن نوشته", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 6.dp))
                Segmented(listOf(0, 1, 2), st.weight ?: eff.weight ?: 0, { when (it) { 0 -> "معمولی"; 1 -> "نیمه‌پررنگ"; else -> "پررنگ" } }) { upd(st.copy(weight = it)) }
                // v12: the old «متن ویجت / تیتر اعلان با همین فونت» switch is gone — every text of every widget and
                // notification is drawn in the chosen font; «فونت گوشی» is a choice under «پیشرفته»
                AutoText("چینش", style = MaterialTheme.typography.labelLarge)
                Segmented(listOf("right", "center", "left"), st.align ?: eff.align ?: "right", { when (it) { "right" -> "راست‌چین"; "center" -> "وسط‌چین"; else -> "چپ‌چین" } },
                    icon = { when (it) { "right" -> Icons.Filled.FormatAlignRight; "center" -> Icons.Filled.FormatAlignCenter; else -> Icons.Filled.FormatAlignLeft } }) { upd(st.copy(align = it)) }
            }
            // v12 «پیشرفته» (collapsed): notification & widget font, verse font, custom font file — in this screen,
            // no new entries
            if (!hostedFont && (key == "w:all" || key == "n:all")) AdvancedFonts(vm, a)
            Spacer(Modifier.height(10.dp))
            SectionCard(title = "رنگ", icon = Icons.Filled.Palette) {
                if (group == "w") {
                    AutoText("تم", style = MaterialTheme.typography.labelLarge)
                    // v9 row 47/48: «رنگ‌های گوشی» = the phone's Material You / One UI palette (Android 12+)
                    ChoiceChips(listOfNotNull("auto", "you".takeIf { android.os.Build.VERSION.SDK_INT >= 31 }, "light", "dark", "amoled", "transparent"), st.theme ?: "auto",
                        { when (it) { "auto" -> "مثل گوشی"; "you" -> "رنگ‌های گوشی"; "light" -> "روشن"; "dark" -> "تیره"; "amoled" -> "مشکی"; else -> "شفاف" } }) { upd(st.copy(theme = it)) }
                    Spacer(Modifier.height(8.dp))
                    AutoText("فاصله‌ها", style = MaterialTheme.typography.labelLarge)
                    Segmented(listOf("compact", "normal", "comfy"), st.density ?: "normal", { when (it) { "compact" -> "فشرده"; "normal" -> "معمولی"; else -> "باز" } }) { upd(st.copy(density = it)) }
                    Spacer(Modifier.height(8.dp))
                    AutoText("رنگ تأکید", style = MaterialTheme.typography.labelLarge)
                    if (android.os.Build.VERSION.SDK_INT >= 31) FilterChip(st.accent == ir.konkur.planner.art.WidgetSpec.ACCENT_DYNAMIC,
                        { upd(st.copy(accent = if (st.accent == ir.konkur.planner.art.WidgetSpec.ACCENT_DYNAMIC) null else ir.konkur.planner.art.WidgetSpec.ACCENT_DYNAMIC)) },
                        { AutoText("رنگ پویای گوشی", singleLine = true) }, leadingIcon = { Icon(Icons.Filled.Palette, null, Modifier.size(18.dp)) })
                    SwatchRow(st.accent?.takeIf { it != ir.konkur.planner.art.WidgetSpec.ACCENT_DYNAMIC }) { upd(st.copy(accent = it)) }
                    Spacer(Modifier.height(8.dp))
                }
                AutoText("رنگ نوشته", style = MaterialTheme.typography.labelLarge)
                SwatchRow(st.textColor) { upd(st.copy(textColor = it)) }
                if (group == "w") {
                    AutoText("رنگ پس‌زمینه", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                    SwatchRow(st.bgColor) { upd(st.copy(bgColor = it)) }
                    AutoText("شفافیت پس‌زمینه: ${ir.konkur.planner.ui.components.Pct.ofInt(100 - (eff.bgOpacity ?: 92))}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                    Slider((st.bgOpacity ?: eff.bgOpacity ?: 92).toFloat(), { upd(st.copy(bgOpacity = it.toInt())) }, Modifier.dpadSlider((st.bgOpacity ?: eff.bgOpacity ?: 92).toFloat(), 0f..100f) { upd(st.copy(bgOpacity = it.toInt())) }, valueRange = 0f..100f)
                    AutoText("گردی گوشه‌ها: ${Fa.digits(eff.corner ?: 24)}", style = MaterialTheme.typography.labelLarge)
                    Slider((st.corner ?: eff.corner ?: 24).toFloat(), { upd(st.copy(corner = it.toInt())) }, Modifier.dpadSlider((st.corner ?: eff.corner ?: 24).toFloat(), 0f..40f) { upd(st.copy(corner = it.toInt())) }, valueRange = 0f..40f)
                }
            }
            Spacer(Modifier.height(10.dp))
            val fields = if (widget != null && key != "w:all") Fields.widget[(wk ?: widget).name].orEmpty()
                else if (notifType != null && key != "n:all") Fields.notif[notifType].orEmpty() else emptyList()
            if (fields.isNotEmpty()) {
                SectionCard(title = "چه چیزهایی نمایش داده شود", icon = Icons.Filled.Checklist) {
                    val hidden = st.hidden ?: emptySet()
                    fields.forEach { (f, label) ->
                        SwitchRow(label, null, f !in hidden) { on -> upd(st.copy(hidden = if (on) hidden - f else hidden + f)) }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            // v13.1 (the user: «فونت آیه را نمی‌شود عوض کرد، فونت خودم را هم نمی‌شود گذاشت»): this widget's verse font and translation
            // font — the bundled verse fonts + EVERY imported font + «افزودن فونت»; each chip drawn in its own font
            if (widget != null && (wk == W4Kind.QUOTE || wk == W4Kind.TIP)) {
                val customs = a.customFonts.ifEmpty { a.customFontPath?.let { mapOf(it to (a.customFontName ?: "فونت من")) } ?: emptyMap() }
                if (wk == W4Kind.QUOTE) SectionCard(title = "فونت آیه", icon = Icons.Filled.FontDownload) {
                    VerseFontChips(st.verseFont, ir.konkur.planner.notify.FontPick.verse(a), customs, vm, sample = "آیه") { upd(st.copy(verseFont = it)) }
                }
                Spacer(Modifier.height(10.dp))
                SectionCard(title = if (wk == W4Kind.QUOTE) "فونت ترجمه" else "فونت متن نکته", icon = Icons.Filled.FontDownload) {
                    TransFontChips(st.transFont, customs, vm) { upd(st.copy(transFont = it)) }
                }
                Spacer(Modifier.height(10.dp))
            }
            if (wk == W4Kind.QUOTE || notifType == "quote" || key.endsWith(":all")) {
                SectionCard(title = "متن عربی", icon = Icons.Filled.Translate) {
                    SwitchRow("نمایش متن عربی آیه و حدیث", "منبع همیشه نمایش داده می‌شود", st.showArabic ?: eff.showArabic ?: true) { upd(st.copy(showArabic = it)) }
                }
                Spacer(Modifier.height(10.dp))
            }
            // v13: side by side only when both labels fit whole (compact window / large font → one under the other)
            val cfgW = androidx.compose.ui.platform.LocalConfiguration.current
            val stack = ir.konkur.planner.ui.WindowSizes.of(cfgW.screenWidthDp, cfgW.fontScale).compactLabels
            val applyAll: @Composable (Modifier) -> Unit = { m -> FilledTonalButton({ vm.applyStyleToAll(group, st) }, m) { AutoText("اعمال برای همه", singleLine = true) } }
            val reset: @Composable (Modifier) -> Unit = { m -> OutlinedButton({ upd(ArtStyle()); if (onSaved == null) vm.setStyle(key, null) }, m) { AutoText("بازنشانی", singleLine = true) } }
            val showAll = !key.endsWith(":all") && !key.startsWith("wid:")
            if (stack) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { if (showAll) applyAll(Modifier.fillMaxWidth()); reset(Modifier.fillMaxWidth()) }
            else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { if (showAll) applyAll(Modifier.weight(1f)); reset(Modifier.weight(1f)) }
            if (onSaved != null) {
                Spacer(Modifier.height(10.dp))
                GradientButton("ذخیره و افزودن", Modifier.fillMaxWidth(), Icons.Filled.Check) { vm.setStyleThen(key, st) { onSaved() } }
            }
            if (group == "w") {
                Spacer(Modifier.height(10.dp))
                OutlinedButton({ vm.reapplyWidgets() }, Modifier.fillMaxWidth()) { AutoText("اعمال دوباره‌ی ویجت‌ها") }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun SwatchRow(selected: Int?, onPick: (Int?) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 6.dp)) {
        item {
            AutoSwatch(selected == null) { onPick(null) }
        }
        items(SWATCHES) { c ->
            Box(Modifier.size(36.dp).clip(CircleShape).background(Color(c))
                .border(if (selected == c) 3.dp else 1.dp, if (selected == c) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.12f), CircleShape)
                .tap(CircleShape) { onPick(c) }, contentAlignment = Alignment.Center) {
                if (selected == c) Icon(Icons.Filled.Check, null, tint = if (Col.lum(c) > 0.6f) Color.Black else Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

fun notifPreview(ctx: android.content.Context, a: AppPrefs, type: String, st: ArtStyle): Bitmap {
    val dark = Widgets.systemDark(ctx)
    val (a1, a2) = ir.konkur.planner.ui.theme.accentArgb(ctx, a)
    Fonts.customPath = a.customFontPath
    val look = Look.resolve(st, dark, if (a.customFontPath != null) "custom" else a.appFont, a1, a2, a.statusArray)
    val hidden = st.hidden ?: emptySet()
    val log = listOf("خواندم" to a.status("done"), "ناقص" to a.status("partial"), "نخواندم" to a.status("missed"))
    val (title, body, btns, timer) = when (type) {
        "before" -> Quad("۵ دقیقه‌ی دیگر: اقتصاد", "مرور درس ۱ و ۲ · خواندن درس ۳", emptyList(), null)
        "end" -> Quad("پایان اقتصاد", "حالا ۱۵ دقیقه استراحت · بعدی عربی", log, null)
        "review" -> Quad("برنامه‌ی فردا: ۵ جلسه، ۴ ساعت", "شروع ۱۵:۴۵ · ریاضی · عربی · اقتصاد · روان‌شناسی", emptyList(), null)
        "ongoing" -> Quad("در حال مطالعه: عربی", if ("next" in hidden) "قواعد درس ۲ · ۱۵ تست" else "قواعد درس ۲ · بعدی: روان‌شناسی ۱۹:۱۰",
            listOf("توقف" to 0xFF6B7280.toInt()) + log, "۳۴:۱۲")
        "quote" -> Quad("حدیث", (if (st.showArabic != false && "arabic" !in hidden) "العِلمُ كَنزٌ\n" else "") + "دانش گنجی است که تمام نمی‌شود" +
            (if ("source" !in hidden) "\n— نهج‌البلاغه" else ""), emptyList(), null)
        else -> Quad("الان شروع اقتصاد", "مرور درس ۱ و ۲ · خواندن درس ۳ · ۵۰ دقیقه",
            // v13: the same three actions, colours and order as the real notification (ActionOrder): شروع right green, توقف left red
            listOf("شروع" to a.status("done"), "۵ دقیقه بعد" to 0xFF6B7280.toInt(), "توقف" to a.status("missed")), null)
    }
    val showBtns = "buttons" !in hidden
    val showTimer = "timer" !in hidden
    val bodyShown = if ("detail" in hidden) "" else body
    val d = ctx.resources.displayMetrics.density
    val bmp = Bitmap.createBitmap((360 * d).toInt(), (NotifArt.mockHeight(bodyShown, showBtns && btns.isNotEmpty(), look.scale) * d).toInt(), Bitmap.Config.ARGB_8888)
    NotifArt.drawMock(AndroidGfx(ctx, bmp, look.family), d, dark, look, st.textColor?.let { Col.readable(it, if (dark) 0xFF1F2024.toInt() else 0xFFFFFFFF.toInt()) }, title, bodyShown, if (showBtns) btns else emptyList(), if (showTimer) timer else null, a1)
    return bmp
}

private data class Quad(val a: String, val b: String, val c: List<Pair<String, Int>>, val d: String?)

/** v9 row 46: launcher sizes (cells) the widget preview can show */
val PREVIEW_SIZES = listOf(2 to 1, 2 to 2, 4 to 1, 4 to 2, 4 to 3, 4 to 4, 5 to 5)


/** v12: font chips, each label drawn in its own font ([fam] maps a chip id to a Fonts family) */
@Composable
fun FontChipRow(ids: List<String>, selected: String, label: (String) -> String, fam: (String) -> String, onPick: (String) -> Unit) {
    val ctx = LocalContext.current
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ids.forEach { id ->
            val ff = remember(id, fam(id)) { runCatching { androidx.compose.ui.text.font.FontFamily(androidx.compose.ui.text.font.Typeface(ir.konkur.planner.art.Fonts.get(ctx, fam(id), 0))) }.getOrNull() }
            FilterChip(selected == id, { onPick(id) }, { Text(label(id), fontFamily = ff, maxLines = 1) }, shape = RoundedCornerShape(12.dp))
        }
    }
}

/** v12 «پیشرفته»: notification + widget font (with live preview), verse font + size (with preview), custom font file */
@Composable
private fun AdvancedFonts(vm: MainViewModel, a: ir.konkur.planner.data.AppPrefs) {
    var open by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { vm.importFont(it, it.lastPathSegment?.substringAfterLast('/')) }
    }
    Spacer(Modifier.height(8.dp))
    TextButton({ open = !open }, Modifier.fillMaxWidth()) { AutoText(if (open) "بستن پیشرفته" else "پیشرفته: فونت اعلان، فونت آیه‌ها، فونت دلخواه") }
    androidx.compose.animation.AnimatedVisibility(open) {
        Column {
            NotifFontSection(vm, a)
            Spacer(Modifier.height(10.dp))
            SectionCard(title = "فونت آیه‌ها", icon = Icons.Filled.FontDownload) {
                val cur = ir.konkur.planner.notify.FontPick.verse(a)
                androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ir.konkur.planner.notify.FontPick.VERSE.forEach { (id, label) ->
                        NormFontChip(label, id, cur == id, { vm.updateApp { it.copy(v7 = it.v7.copy(verseArabicFont = id)) } })
                    }
                }
                AutoText("اندازه‌ی آیه: ${ir.konkur.planner.ui.components.Pct.of(ir.konkur.planner.notify.FontPick.verseScale(a).toDouble())}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
                Slider(ir.konkur.planner.notify.FontPick.verseScale(a), { v -> vm.updateApp { it.copy(v7 = it.v7.copy(verseSize = Math.round(v * 20) / 20f)) } }, Modifier.dpadSlider(ir.konkur.planner.notify.FontPick.verseScale(a), 0.8f..1.6f, 15) { v -> vm.updateApp { it.copy(v7 = it.v7.copy(verseSize = Math.round(v * 20) / 20f)) } }, valueRange = 0.8f..1.6f, steps = 15)
                val ff = remember(cur) { androidx.compose.ui.text.font.FontFamily(androidx.compose.ui.text.font.Typeface(ir.konkur.planner.art.Fonts.get(ctx, cur, 0))) }
                val base = MaterialTheme.typography.titleMedium
                val s = ir.konkur.planner.notify.FontPick.verseScale(a)
                HarakatText("إِنَّ مَعَ الْعُسْرِ يُسْرًا", style = base.copy(fontFamily = ff, fontSize = base.fontSize * s, lineHeight = base.lineHeight * s * 1.4f, localeList = androidx.compose.ui.text.intl.LocaleList("ar")), modifier = Modifier.padding(top = 6.dp))
                HarakatPicker(a.v7.harakatColor, a.v7.tanweenColor, { v -> vm.updateApp { it.copy(v7 = it.v7.copy(harakatColor = v)) } },
                    { v -> vm.updateApp { it.copy(v7 = it.v7.copy(tanweenColor = v)) } })
                AutoText("ترجمه با فونت معمولی می‌ماند.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            SectionCard(title = "افزودن فونت دلخواه", icon = Icons.Filled.FontDownload) {
                AutoText("یک فایل ttf یا otf انتخاب کن؛ برنامه، ویجت‌ها و اعلان‌ها با «مثل برنامه» از آن استفاده می‌کنند.", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton({ picker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream")) }, Modifier.weight(1f)) { AutoText("انتخاب فایل فونت") }
                    if (a.customFontPath != null) TextButton({ vm.resetFont() }) { AutoText("حذف همه") }
                }
                a.customFontName?.let { AutoText("فعلی: $it", style = MaterialTheme.typography.bodySmall) }
                AutoText("هر فایلی که اضافه کنی می‌ماند و در فهرست فونت‌ها یک دکمه می‌گیرد؛ دکمه را نگه دار تا نامش را عوض یا حذفش کنی.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}


/* ------------------------------------------------------------------ v13.1 verse / translation fonts of a widget */

/** «افزودن فونت»: one or more ttf / otf files (each becomes a chip; long-press a chip to rename / delete it) */
@Composable
fun FontImportChip(vm: MainViewModel) {
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { u -> vm.importFont(u, u.lastPathSegment?.substringAfterLast('/'), activate = false) }
    }
    AssistChip({ picker.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-otf", "application/octet-stream")) },
        { AutoText("افزودن فونت", singleLine = true) }, leadingIcon = { Icon(Icons.Filled.Add, null, Modifier.size(18.dp)) }, modifier = Modifier.padding(top = 8.dp))
}

/** the verse fonts (Scheherazade, Amiri Quran, Noto Naskh …) + imported fonts; [cur] null = «مثل همه‌ی آیه‌ها» ([fallback]) */
@Composable
fun VerseFontChips(cur: String?, fallback: String, customs: Map<String, String>, vm: MainViewModel, sample: String, onPick: (String?) -> Unit) {
    var menuFor by remember { mutableStateOf<String?>(null) }
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NormFontChip("$sample · مثل همه", fallback, cur == null, { onPick(null) })
        ir.konkur.planner.art.VERSE_FONTS.forEach { (id, label) -> NormFontChip("$sample · $label", id, cur == id, { onPick(id) }) }
        customs.forEach { (path, name) ->
            val id = ir.konkur.planner.art.Fonts.FILE + path
            Box {
                NormFontChip("$sample · $name", id, cur == id, { onPick(id) }, onLongClick = { menuFor = path })
                CustomFontMenu(menuFor == path, path, name, vm) { menuFor = null }
            }
        }
    }
    FontImportChip(vm)
}

/** the translation / tip font: «مثل ویجت» + every bundled font + imported fonts */
@Composable
fun TransFontChips(cur: String?, customs: Map<String, String>, vm: MainViewModel, onPick: (String?) -> Unit) {
    var menuFor by remember { mutableStateOf<String?>(null) }
    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NormFontChip("مثل ویجت", "vazirmatn", cur == null, { onPick(null) })
        ir.konkur.planner.art.BUNDLED_FONTS.forEach { (id, label) -> NormFontChip(label, id, cur == id, { onPick(id) }) }
        customs.forEach { (path, name) ->
            val id = ir.konkur.planner.art.Fonts.FILE + path
            Box {
                NormFontChip(name, id, cur == id, { onPick(id) }, onLongClick = { menuFor = path })
                CustomFontMenu(menuFor == path, path, name, vm) { menuFor = null }
            }
        }
    }
    FontImportChip(vm)
}

@Composable
private fun CustomFontMenu(open: Boolean, path: String, name: String, vm: MainViewModel, onClose: () -> Unit) {
    var rename by remember { mutableStateOf(false) }
    DropdownMenu(open, onClose) {
        DropdownMenuItem({ Text("تغییر نام") }, { rename = true; onClose() })
        DropdownMenuItem({ Text("حذف") }, { vm.deleteCustomFont(path); onClose() })
    }
    if (rename) {
        var t by remember(path) { mutableStateOf(name) }
        AlertDialog({ rename = false }, title = { AutoText("نام فونت") }, text = { OutlinedTextField(t, { t = it }, singleLine = true) },
            confirmButton = { Button({ vm.renameCustomFont(path, t); rename = false }) { AutoText("ذخیره") } },
            dismissButton = { TextButton({ rename = false }) { AutoText("انصراف") } })
    }
}
