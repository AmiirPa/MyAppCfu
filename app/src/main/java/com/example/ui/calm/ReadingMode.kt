package com.example.ui.calm

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.calm.reading.ArabicAwareText as Text
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/*
 * «حالت خواندن» (reading_mode_prefs_v1) — جدا از «سبک خواندن» و با هر سبکی ترکیب می‌شود.
 * ------------------------------------------------------------------------------------
 *  • پیمایش: «پیمایشی» (همان رفتار قبلی) یا «صفحه‌به‌صفحه» (بخش در صفحه‌های هم‌اندازهٔ صفحه‌نمایش؛ ورق با دکمه).
 *  • تمرکز (جمله‌به‌جمله): در هر بخش و هر سبک فقط یک تکه پررنگ است و بقیه کم‌رنگ؛ لمس تکه یا «بعدی» = تکهٔ بعد.
 *  • خط‌کش خواندن: نوار روشن روی متن و بقیه کمی تیره؛ با کشیدن یا لمس لبهٔ صفحه جابه‌جا می‌شود.
 *  • کاغذ: خودکار (همان رنگ برنامه)، روشن، تیره، کاغذی کرم.
 *  • فاصلهٔ سطرها؛ اندازهٔ متن همان «اندازهٔ متن درس» تنظیمات است (هیچ متنی زیر ۱۴sp نمی‌رود).
 * فقط چند مقدار کوچک ذخیره می‌شود (بی حالت سنگین). جای تکهٔ تمرکز ذخیره نمی‌شود.
 * حرکت: فقط جابه‌جایی کوتاه یک‌باره؛ بی‌حلقه؛ با «کاهش حرکت» بی‌حرکت.
 */
enum class ReadingFlow(val label: String) { SCROLL("پیمایشی"), PAGED("صفحه‌به‌صفحه") }

enum class ReadingPaper(val label: String) { AUTO("خودکار"), LIGHT("روشن"), DARK("تیره"), CREAM("کاغذی کرم") }

object ReadingModeState {
    private const val PREFS = "reading_mode_prefs_v1"
    const val MIN_SPACING = 1.0f
    const val MAX_SPACING = 1.6f
    @Volatile private var loaded = false

    var flow by mutableStateOf(ReadingFlow.SCROLL)
        private set
    var focus by mutableStateOf(false)
        private set
    var ruler by mutableStateOf(false)
        private set
    var paper by mutableStateOf(ReadingPaper.AUTO)
        private set
    var lineSpacing by mutableFloatStateOf(1f)
        private set

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                flow = ReadingFlow.entries.firstOrNull { it.name == p.getString("flow", null) } ?: ReadingFlow.SCROLL
                focus = p.getBoolean("focus", false)
                ruler = p.getBoolean("ruler", false)
                paper = ReadingPaper.entries.firstOrNull { it.name == p.getString("paper", null) } ?: ReadingPaper.AUTO
                lineSpacing = p.getFloat("line_spacing", 1f).coerceIn(MIN_SPACING, MAX_SPACING)
            }
            loaded = true
        }
    }

    private fun save(context: Context, block: android.content.SharedPreferences.Editor.() -> Unit) {
        loaded = true
        runCatching { context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().apply(block).apply() }
    }

    fun updateFlow(context: Context, v: ReadingFlow) { flow = v; save(context) { putString("flow", v.name) } }
    fun updateFocus(context: Context, v: Boolean) { focus = v; save(context) { putBoolean("focus", v) } }
    fun updateRuler(context: Context, v: Boolean) { ruler = v; save(context) { putBoolean("ruler", v) } }
    fun updatePaper(context: Context, v: ReadingPaper) { paper = v; save(context) { putString("paper", v.name) } }
    fun updateLineSpacing(context: Context, v: Float) {
        val c = ((v * 10f).roundToInt() / 10f).coerceIn(MIN_SPACING, MAX_SPACING)
        lineSpacing = c
        save(context) { putFloat("line_spacing", c) }
    }

    /** فقط برای تست‌ها: برگشت به پیش‌فرض. */
    fun resetForTest(context: Context) {
        flow = ReadingFlow.SCROLL; focus = false; ruler = false; paper = ReadingPaper.AUTO; lineSpacing = 1f
        save(context) { clear() }
    }
}

@Composable
fun rememberReadingModes(): ReadingModeState {
    ReadingModeState.init(LocalContext.current)
    return ReadingModeState
}

/** «کاغذ» تیره/روشن خواننده، اگر کاربر جدا از رنگ برنامه انتخاب کرده باشد (null: همان برنامه). */
val LocalReaderDark = compositionLocalOf<Boolean?> { null }

/* ───────────── تمرکز (جمله‌به‌جمله) ───────────── */

/** وضعیت تمرکز کل خواننده: روشن/خاموش + جای تکهٔ فعلی هر بخش (فقط در حافظه). */
@Stable
class ReaderFocus {
    var enabled by mutableStateOf(false)
    internal val cursor = mutableStateMapOf<Int, Int>()
    internal val scopes = mutableStateMapOf<Int, FocusSection>()
    fun section(index: Int): FocusSection? = scopes[index]
}

/**
 * تکه‌های یک بخش. هر تکه (پاراگراف، سطر، ردیف جدول، کارت) با [focusUnit] ثبت می‌شود؛ ترتیب از جای تکه روی صفحه
 * (بالا به پایین، در یک سطر راست به چپ) گرفته می‌شود، پس برای همهٔ سبک‌ها و همهٔ نوع بخش‌ها یکسان کار می‌کند.
 */
@Stable
class FocusSection(val index: Int, private val owner: ReaderFocus) {
    private var nextId = 0
    private val coords = HashMap<Int, LayoutCoordinates>()
    private val keys = mutableStateMapOf<Int, Long>()
    internal var container: LayoutCoordinates? = null
    /** فقط پس از جابه‌جایی کاربر، تکهٔ فعلی به دید آورده می‌شود (نه در بار اول). */
    internal var moved = false

    internal fun newId(): Int = nextId++

    val enabled: Boolean get() = owner.enabled

    val order: List<Int> by derivedStateOf {
        keys.entries.sortedWith(compareBy<Map.Entry<Int, Long>>({ it.value }, { it.key })).map { it.key }
    }

    val count: Int get() = order.size

    val position: Int get() = (owner.cursor[index] ?: 0).coerceIn(0, (count - 1).coerceAtLeast(0))

    fun isCurrent(id: Int): Boolean {
        val o = order
        if (o.isEmpty()) return true
        return o.getOrNull(position) == id
    }

    fun select(id: Int) {
        val i = order.indexOf(id)
        if (i >= 0) { moved = true; owner.cursor[index] = i }
    }

    fun next(): Boolean {
        if (position < count - 1) { moved = true; owner.cursor[index] = position + 1; return true }
        return false
    }

    fun prev(): Boolean {
        if (position > 0) { moved = true; owner.cursor[index] = position - 1; return true }
        return false
    }

    val atEnd: Boolean get() = count == 0 || position >= count - 1
    val atStart: Boolean get() = position <= 0

    internal fun attach(id: Int, c: LayoutCoordinates) {
        coords[id] = c
        measure(id)
    }

    internal fun detach(id: Int) {
        coords.remove(id)
        keys.remove(id)
    }

    internal fun measureAll() {
        coords.keys.toList().forEach { measure(it) }
    }

    private fun measure(id: Int) {
        val cont = container ?: return
        val c = coords[id] ?: return
        if (!cont.isAttached || !c.isAttached) return
        val p = runCatching { cont.localPositionOf(c, Offset.Zero) }.getOrNull() ?: return
        val y = p.y.roundToInt().coerceIn(-1_000_000, 50_000_000).toLong()
        val x = p.x.roundToInt().coerceIn(0, 99_999).toLong()
        // بالا به پایین؛ در یک ارتفاع، راست به چپ (x بزرگ‌تر اول)
        val k = y * 100_000L + (99_999L - x)
        if (keys[id] != k) keys[id] = k
    }
}

val LocalFocusSection = staticCompositionLocalOf<FocusSection?> { null }

/** کم‌رنگی تکه‌های غیرفعال. */
const val FOCUS_DIM_ALPHA = 0.38f

/**
 * یک تکهٔ تمرکز. بیرون از خوانندهٔ درس یا با تمرکز خاموش هیچ اثری ندارد.
 * لمس تکهٔ کم‌رنگ = همان تکه؛ لمس تکهٔ فعلی = تکهٔ بعد (لمس واژه‌نامه و نشان‌گذاری سر جایشان می‌مانند).
 */
fun Modifier.focusUnit(): Modifier = composed {
    val sec = LocalFocusSection.current
    if (sec == null) Modifier else focusUnitModifier(sec)
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun focusUnitModifier(sec: FocusSection): Modifier {
    val id = remember(sec) { sec.newId() }
    DisposableEffect(sec, id) { onDispose { sec.detach(id) } }
    val enabled = sec.enabled
    if (!enabled) return Modifier
    val requester = remember { BringIntoViewRequester() }
    val current by remember(sec, id) { derivedStateOf { sec.isCurrent(id) } }
    LaunchedEffect(current) {
        if (current && sec.moved) runCatching { requester.bringIntoView() }
    }
    return Modifier
        .bringIntoViewRequester(requester)
        .onGloballyPositioned { sec.attach(id, it) }
        .graphicsLayer { alpha = if (sec.isCurrent(id)) 1f else FOCUS_DIM_ALPHA }
        .pointerInput(sec, id) { detectFocusTap { if (sec.isCurrent(id)) sec.next() else sec.select(id) } }
}

/** لمس کوتاه بی‌مصرف کردن رویداد (بعد از بچه‌ها): پیمایش، کشیدن و لمس طولانی لمس حساب نمی‌شوند. */
private suspend fun PointerInputScope.detectFocusTap(onTap: () -> Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
        var valid = true
        while (true) {
            val ev = awaitPointerEvent(PointerEventPass.Final)
            val ch = ev.changes.firstOrNull { it.id == down.id }
            if (ch == null) { valid = false; break }
            if (!ch.pressed) {
                if (ch.uptimeMillis - down.uptimeMillis > viewConfiguration.longPressTimeoutMillis) valid = false
                break
            }
            if (ch.isConsumed && ch.positionChanged()) valid = false
            if ((ch.position - down.position).getDistance() > viewConfiguration.touchSlop) valid = false
        }
        if (valid) onTap()
    }
}

/** میزبان تکه‌های تمرکز یک بخش (هر سبکی که بخش را بکشد). */
@Composable
fun FocusSectionHost(focus: ReaderFocus, index: Int, content: @Composable () -> Unit) {
    val sec = remember(focus, index) { FocusSection(index, focus) }
    DisposableEffect(focus, index, sec) {
        focus.scopes[index] = sec
        onDispose { if (focus.scopes[index] === sec) focus.scopes.remove(index) }
    }
    CompositionLocalProvider(LocalFocusSection provides sec) {
        Column(
            Modifier
                .fillMaxWidth()
                .then(
                    if (focus.enabled) Modifier.onGloballyPositioned { sec.container = it; sec.measureAll() }.testTag("focus_section_on")
                    else Modifier
                )
        ) { content() }
    }
}

/** نوار تمرکز: تکهٔ قبلی / «۳ از ۱۲» / تکهٔ بعدی. */
@Composable
fun FocusBar(sec: FocusSection?, accent: Color, modifier: Modifier = Modifier, onPastEnd: () -> Unit = {}, onBeforeStart: () -> Unit = {}) {
    val count = sec?.count ?: 0
    if (sec == null || count == 0) return
    val pos = sec.position
    Row(
        modifier.fillMaxWidth().testTag("focus_bar"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RmRoundNav(Icons.AutoMirrored.Filled.KeyboardArrowRight, "تکهٔ قبلی", accent, Modifier.testTag("focus_prev_unit")) { if (!sec.prev()) onBeforeStart() }
        Text(
            "تکهٔ ${faDigits(pos + 1)} از ${faDigits(count)}",
            style = MaterialTheme.typography.titleSmall.atLeast14(),
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        RmRoundNav(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "تکهٔ بعدی", accent, Modifier.testTag("focus_next_unit")) { if (!sec.next()) onPastEnd() }
    }
}

@Composable
private fun RmRoundNav(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = accent.copy(alpha = 0.10f),
        border = BorderStroke(2.dp, accent.copy(alpha = 0.6f)),
        modifier = modifier.size(52.dp).semantics { contentDescription = label }
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp)) }
    }
}

/* ───────────── صفحه‌به‌صفحه ───────────── */

/** گام ورق: ۹۰٪ ارتفاع صفحه، تا یک سطر بین دو صفحه گم نشود. */
private fun pageStep(viewport: Int): Float = (viewport * 0.9f).coerceAtLeast(1f)

fun flowPageCount(state: ScrollState, viewport: Int): Int =
    if (viewport <= 0 || state.maxValue <= 0) 1 else 1 + kotlin.math.ceil(state.maxValue / pageStep(viewport)).toInt()

fun flowPageIndex(state: ScrollState, viewport: Int): Int {
    if (viewport <= 0 || state.maxValue <= 0) return 0
    if (state.value >= state.maxValue) return flowPageCount(state, viewport) - 1
    return (state.value / pageStep(viewport)).roundToInt().coerceIn(0, flowPageCount(state, viewport) - 1)
}

fun flowTargetFor(state: ScrollState, viewport: Int, page: Int): Int =
    (page * pageStep(viewport)).roundToInt().coerceIn(0, state.maxValue.coerceAtLeast(0))

/** نوار «صفحه‌به‌صفحه»: صفحهٔ قبل / «صفحهٔ ۲ از ۴» / صفحهٔ بعد. */
@Composable
fun PageFlowBar(
    state: ScrollState?,
    viewport: Int,
    accent: Color,
    modifier: Modifier = Modifier,
    onPastEnd: () -> Unit,
    onBeforeStart: () -> Unit
) {
    if (state == null) return
    val reduce = com.example.ui.calm.art.reduceMotion()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val count = flowPageCount(state, viewport)
    val page = flowPageIndex(state, viewport)
    fun go(p: Int) {
        val target = flowTargetFor(state, viewport, p)
        scope.launch { if (reduce) state.scrollTo(target) else state.animateScrollTo(target, androidx.compose.animation.core.tween(220)) }
    }
    Row(
        modifier.fillMaxWidth().testTag("page_flow_bar"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RmRoundNav(Icons.AutoMirrored.Filled.KeyboardArrowRight, "صفحهٔ قبل", accent, Modifier.testTag("flow_prev_page")) { if (page > 0) go(page - 1) else onBeforeStart() }
        Text(
            "صفحهٔ ${faDigits(page + 1)} از ${faDigits(count)}",
            style = MaterialTheme.typography.titleSmall.atLeast14(),
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        RmRoundNav(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "صفحهٔ بعد", accent, Modifier.testTag("flow_next_page")) { if (page < count - 1) go(page + 1) else onPastEnd() }
    }
}

/* ───────────── خط‌کش خواندن ───────────── */

/**
 * نوار روشن به ارتفاع دو سطر روی متن؛ بیرون نوار کمی تیره. خود نوار لمس را نمی‌گیرد (پیمایش و لمس متن کار می‌کند)؛
 * لبهٔ کناری (سمت چپ در راست‌به‌چپ) = دستگیره: کشیدن یا لمس آن نوار را جابه‌جا می‌کند. بی‌حرکت.
 */
@Composable
fun ReadingRuler(modifier: Modifier, bandHeight: Dp, dark: Boolean, accent: Color) {
    var center by remember { mutableFloatStateOf(-1f) }
    BoxWithConstraints(modifier.testTag("reading_ruler")) {
        val hPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val band = with(LocalDensity.current) { bandHeight.toPx() }.coerceAtMost(hPx)
        val c = if (center < 0f) hPx * 0.35f else center
        val top = (c - band / 2f).coerceIn(0f, (hPx - band).coerceAtLeast(0f))
        Canvas(Modifier.fillMaxSize()) {
            val dim = Color.Black.copy(alpha = if (dark) 0.50f else 0.34f)
            drawRect(dim, Offset.Zero, Size(size.width, top))
            drawRect(dim, Offset(0f, top + band), Size(size.width, (size.height - top - band).coerceAtLeast(0f)))
            drawRect(accent, Offset(0f, top), Size(size.width, band), style = Stroke(2.dp.toPx()))
        }
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(36.dp)
                .pointerInput(hPx, band) {
                    detectTapGestures { p -> center = p.y.coerceIn(band / 2f, hPx - band / 2f) }
                }
                .pointerInput(hPx, band) {
                    detectVerticalDragGestures { change, d ->
                        change.consume()
                        val cur = if (center < 0f) hPx * 0.35f else center
                        center = (cur + d).coerceIn(band / 2f, hPx - band / 2f)
                    }
                }
                .semantics { contentDescription = "خط‌کش خواندن؛ برای جابه‌جایی لبه را بکش یا لمس کن" }
                .testTag("reading_ruler_handle")
        ) {
            Box(
                Modifier
                    .offset { IntOffset(0, top.roundToInt()) }
                    .width(22.dp)
                    .height(bandHeight)
                    .background(accent.copy(alpha = 0.85f), RoundedCornerShape(topEnd = 0.dp, bottomEnd = 0.dp, topStart = 10.dp, bottomStart = 10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.DragIndicator, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/* ───────────── کاغذ ───────────── */

private fun creamScheme(base: ColorScheme): ColorScheme {
    val bg = Color(0xFFF6EEDC)
    val card = Color(0xFFFBF5E8)
    return base.copy(
        background = bg, surface = bg, onBackground = Color(0xFF2B2418), onSurface = Color(0xFF2B2418),
        onSurfaceVariant = Color(0xFF5E5444), surfaceVariant = Color(0xFFE9DEC6),
        surfaceContainerLowest = card, surfaceContainerLow = card, surfaceContainer = Color(0xFFF1E7D1),
        surfaceContainerHigh = Color(0xFFECE1C9), surfaceContainerHighest = Color(0xFFE6DAC0),
        outline = Color(0xFFB9A989), outlineVariant = Color(0xFFDCCDB0)
    )
}

/** رنگ کاغذ خواننده؛ «خودکار» = بی‌تغییر. */
@Composable
fun ReaderPaperTheme(paper: ReadingPaper, content: @Composable () -> Unit) {
    if (paper == ReadingPaper.AUTO) { content(); return }
    val calm = LocalCalmPrefs.current
    val pal = calm.palette
    val scheme = remember(paper, pal) {
        when (paper) {
            ReadingPaper.DARK -> pal.scheme(true)
            ReadingPaper.CREAM -> creamScheme(pal.scheme(false))
            else -> pal.scheme(false)
        }
    }
    CompositionLocalProvider(LocalReaderDark provides (paper == ReadingPaper.DARK)) {
        MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography, shapes = MaterialTheme.shapes) {
            Surface(color = scheme.background, contentColor = scheme.onBackground, modifier = Modifier.testTag("reader_paper_${paper.name.lowercase()}")) { content() }
        }
    }
}

/** آیا خواننده الان تیره است (کاغذ تیره، یا «خودکار» در برنامهٔ تیره)؟ */
@Composable
fun readerIsDark(): Boolean {
    LocalReaderDark.current?.let { return it }
    val controller = com.example.ui.theme.LocalAppThemeController.current
    return controller.resolveIsDarkTheme(androidx.compose.foundation.isSystemInDarkTheme())
}

/* ───────────── تنظیمات حالت خواندن (برگهٔ سبک و صفحهٔ تنظیمات) ───────────── */

@Composable
fun ReadingModeControls(modifier: Modifier = Modifier, showTextScaleControls: Boolean = true) {
    val ctx = LocalContext.current
    val m = rememberReadingModes()
    val calm = LocalCalmPrefs.current
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxWidth().testTag("reading_mode_controls"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("حالت خواندن", style = MaterialTheme.typography.titleMedium.atLeast14(), fontWeight = FontWeight.Bold, color = c.onSurface)
        Text("با هر سبکی ترکیب می‌شود.", style = MaterialTheme.typography.bodyMedium.atLeast14(), color = c.onSurfaceVariant)
        RmModeLabel("پیمایش")
        RmSegmented(ReadingFlow.entries.map { it.label }, ReadingFlow.entries.indexOf(m.flow), "mode_flow") { ReadingModeState.updateFlow(ctx, ReadingFlow.entries[it]) }
        RmModeSwitch("تمرکز: جمله‌به‌جمله", "یک تکه پررنگ، بقیه کم‌رنگ؛ لمس یا «بعدی» = تکهٔ بعد", m.focus, "mode_focus") { ReadingModeState.updateFocus(ctx, it) }
        RmModeSwitch("خط‌کش خواندن", "نوار روشن روی متن؛ لبهٔ صفحه را بکش یا لمس کن", m.ruler, "mode_ruler") { ReadingModeState.updateRuler(ctx, it) }
        RmModeLabel("کاغذ")
        RmSegmented(ReadingPaper.entries.map { it.label }, ReadingPaper.entries.indexOf(m.paper), "mode_paper") { ReadingModeState.updatePaper(ctx, ReadingPaper.entries[it]) }
        if (showTextScaleControls) {
            RmStepper(
                "اندازهٔ متن", "${faDigits((calm.readingScale * 100).roundToInt())}٪", "mode_text_size",
                canDec = calm.readingScale > 0.86f, canInc = calm.readingScale < 1.29f,
                onDec = { calm.updateReadingScale(((calm.readingScale - 0.05f) * 100).roundToInt() / 100f) },
                onInc = { calm.updateReadingScale(((calm.readingScale + 0.05f) * 100).roundToInt() / 100f) }
            )
            RmStepper(
                "فاصلهٔ سطرها", "${faDigits((m.lineSpacing * 100).roundToInt())}٪", "mode_line_spacing",
                canDec = m.lineSpacing > ReadingModeState.MIN_SPACING + 0.01f, canInc = m.lineSpacing < ReadingModeState.MAX_SPACING - 0.01f,
                onDec = { ReadingModeState.updateLineSpacing(ctx, m.lineSpacing - 0.1f) },
                onInc = { ReadingModeState.updateLineSpacing(ctx, m.lineSpacing + 0.1f) }
            )
        }
    }
}

@Composable
private fun RmModeLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall.atLeast14(), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
}

@Composable
private fun RmSegmented(labels: List<String>, selected: Int, tag: String, onPick: (Int) -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().testTag(tag), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        labels.forEachIndexed { i, l ->
            val on = i == selected
            Surface(
                onClick = { onPick(i) },
                shape = RoundedCornerShape(12.dp),
                color = if (on) c.primary.copy(alpha = 0.14f) else c.surfaceContainer,
                border = BorderStroke(if (on) 2.dp else 1.dp, if (on) c.primary else c.outlineVariant),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).semantics { contentDescription = l + if (on) "، انتخاب‌شده" else "" }.testTag("${tag}_$i")
            ) {
                Box(Modifier.padding(horizontal = 4.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Text(
                        l,
                        style = MaterialTheme.typography.labelLarge.atLeast14(),
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                        color = if (on) c.primary else c.onSurface,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
private fun RmModeSwitch(title: String, subtitle: String, value: Boolean, tag: String, onChange: (Boolean) -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Switch) { onChange(!value) }
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.atLeast14(), fontWeight = FontWeight.SemiBold, color = c.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium.atLeast14(), color = c.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = value, onCheckedChange = onChange)
    }
}

@Composable
private fun RmStepper(title: String, value: String, tag: String, canDec: Boolean, canInc: Boolean, onDec: () -> Unit, onInc: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag(tag), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleSmall.atLeast14(), fontWeight = FontWeight.SemiBold, color = c.onSurface, modifier = Modifier.weight(1f))
        RmStepBtn(Icons.Filled.Remove, "کمتر", canDec, Modifier.testTag("${tag}_dec"), onDec)
        Text(
            value,
            style = MaterialTheme.typography.titleSmall.atLeast14(),
            fontWeight = FontWeight.Bold,
            color = c.primary,
            modifier = Modifier.widthIn(min = 64.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        RmStepBtn(Icons.Filled.Add, "بیشتر", canInc, Modifier.testTag("${tag}_inc"), onInc)
    }
}

@Composable
private fun RmStepBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = if (enabled) c.primary.copy(alpha = 0.12f) else c.surfaceContainer,
        modifier = modifier.size(48.dp).semantics { contentDescription = label }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = if (enabled) c.primary else c.onSurfaceVariant.copy(alpha = 0.5f), modifier = Modifier.size(24.dp))
        }
    }
}
