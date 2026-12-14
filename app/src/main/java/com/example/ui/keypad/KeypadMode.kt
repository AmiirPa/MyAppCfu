package com.example.ui.keypad

import android.content.Context
import android.content.res.Configuration
import android.view.KeyEvent
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.draw.drawWithContent
import com.example.ui.calm.ds.CompactUi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.calm.PrimaryAction
import com.example.ui.calm.SecondaryAction
import com.example.ui.calm.Segmented
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import kotlinx.coroutines.launch

/*
 * «حالت گوشی دکمه‌ای (هانوفر)» — برای هانوفر ۵۳۰۰ و گوشی‌های دکمه‌ای / صفحهٔ کوچک (۲۴۰×۳۲۰)
 * ----------------------------
 * خودکار: روشن وقتی کوچک‌ترین عرض صفحه < ۳۶۰dp است یا گوشی صفحه‌کلید ۱۲ کلیدی / D-pad دارد.
 * وقتی روشن است (فقط اندازه‌ها، حرکت و کلیدها؛ هیچ منطق، عدد یا دادهٔ برنامه عوض نمی‌شود):
 *  • همان رنگ‌ها، قلم‌ها، آیکون‌ها، تصویرها و متن‌های گرم برنامه — بی‌هیچ پالت تازه؛
 *  • فاصله‌ها و حاشیه‌های جمع‌وجور ([CompactUi])، تیترهای بزرگ کمی کوچک‌تر، متن بدنه همان اندازهٔ خوانا؛
 *  • حلقه و زمینهٔ فوکوس رنگی به رنگ اصلی (accent) برنامه، نه خاکستری؛ میان‌برهای کلیدی ۰ تا ۹، * و #؛
 *  • حرکت‌های کوتاه و سبک می‌مانند؛ حرکت‌های سنگین (هنر متحرک، سایه، نمودار متحرک) خاموش‌اند؛
 *  • بدون سایهٔ elevation گران؛ کش‌های متن و هنر با درخواست حافظهٔ اندروید خالی می‌شوند (۲ گیگ / Mali-T720).
 */
enum class KeypadMode(val label: String) { AUTO("خودکار"), ON("روشن"), OFF("خاموش") }

object KeypadModeState {
    private const val PREFS = "keypad_mode_prefs_v1"
    private const val KEY = "keypad_mode"
    private const val KEY_OFFERED = "keypad_offered"
    @Volatile private var loaded = false

    var mode by mutableStateOf(KeypadMode.AUTO)
        private set

    /** آیا پیشنهاد اولین اجرا قبلاً نشان داده شده است؟ */
    var offered by mutableStateOf(false)
        private set

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                mode = KeypadMode.entries.firstOrNull { it.name == p.getString(KEY, null) } ?: KeypadMode.AUTO
                offered = p.getBoolean(KEY_OFFERED, false)
            }
            loaded = true
        }
    }

    fun update(context: Context, value: KeypadMode) {
        mode = value
        offered = true
        loaded = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY, value.name).putBoolean(KEY_OFFERED, true).apply()
        }
    }

    fun markOffered(context: Context) {
        offered = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_OFFERED, true).apply()
        }
    }
}

/** آیا سخت‌افزار گوشی صفحه‌کلید ۱۲ کلیدی یا D-pad دارد؟ */
fun hasHardwareKeypad(config: Configuration): Boolean = hasHardwareKeypad(config.keyboard, config.navigation)

/** نسخهٔ خالص (برای آزمون واحد): KEYBOARD_12KEY یا NAVIGATION_DPAD. */
fun hasHardwareKeypad(keyboard: Int, navigation: Int): Boolean =
    keyboard == Configuration.KEYBOARD_12KEY || navigation == Configuration.NAVIGATION_DPAD

/** مرز «صفحهٔ کوچک» برای حالت خودکار (کوچک‌ترین عرض به dp). */
const val KEYPAD_AUTO_MAX_WIDTH_DP = 360

/**
 * منطق خالص «خودکار» (بدون Android؛ آزمون واحد: KeypadAutoDetectTest):
 * روشن وقتی کوچک‌ترین عرض صفحه < ۳۶۰dp یا صفحه‌کلید ۱۲ کلیدی / D-pad. اگر smallestWidthDp معلوم نیست (۰)، عرض فعلی.
 */
fun autoKeypadWanted(smallestWidthDp: Int, screenWidthDp: Int, keyboard: Int, navigation: Int): Boolean {
    val w = if (smallestWidthDp > 0) smallestWidthDp else screenWidthDp
    return w in 1 until KEYPAD_AUTO_MAX_WIDTH_DP || hasHardwareKeypad(keyboard, navigation)
}

/** «خودکار» روشن می‌شود؟ (کوچک‌ترین عرض < ۳۶۰dp یا کلید سخت‌افزاری) */
fun autoKeypadWanted(config: Configuration): Boolean =
    autoKeypadWanted(config.smallestScreenWidthDp, config.screenWidthDp, config.keyboard, config.navigation)

/** حالت انتخاب‌شده + پیکربندی ← روشن؟ (خالص، برای آزمون) */
fun keypadActiveFor(mode: KeypadMode, smallestWidthDp: Int, screenWidthDp: Int, keyboard: Int, navigation: Int): Boolean = when (mode) {
    KeypadMode.ON -> true
    KeypadMode.OFF -> false
    KeypadMode.AUTO -> autoKeypadWanted(smallestWidthDp, screenWidthDp, keyboard, navigation)
}

@Composable
fun rememberKeypadMode(): KeypadMode {
    KeypadModeState.init(LocalContext.current)
    return KeypadModeState.mode
}

/** آیا «حالت هانوفر» اکنون فعال است؟ */
@Composable
fun keypadModeActive(): Boolean {
    val mode = rememberKeypadMode()
    val config = LocalConfiguration.current
    return keypadActiveFor(mode, config.smallestScreenWidthDp, config.screenWidthDp, config.keyboard, config.navigation)
}

/** داخل [KeypadModeScope]: آیا حالت روشن است؟ */
val LocalKeypadActive = staticCompositionLocalOf { false }

/** فوکوس نوار پایین (کلید ۰ / منو / کلید نرم چپ). */
val LocalKeypadNavFocus = staticCompositionLocalOf { FocusRequester() }

/* ───────────── کلیدها ───────────── */

enum class KeypadKey { D0, D1, D2, D3, D4, D5, D6, D7, D8, D9, STAR, POUND, MENU, LEFT, RIGHT }
enum class ReaderKey { PREV, NEXT, CONFIRM, SCROLL_UP, SCROLL_DOWN }

/**
 * پخش کلیدهای سخت‌افزاری از MainActivity.dispatchKeyEvent. فقط وقتی «حالت هانوفر» روشن است [root] ثبت شده است؛
 * وقتی کاربر در حال تایپ است هیچ کلیدی گرفته نمی‌شود.
 */
object KeypadKeys {
    @Volatile var root: ((KeypadKey) -> Boolean)? = null
    @Volatile var reader: ((ReaderKey) -> Boolean)? = null
    @Volatile var typing: () -> Boolean = { false }
    @Volatile var rtl: Boolean = true
    private val consumed = HashSet<Int>()

    private fun keyOf(code: Int): KeypadKey? = when (code) {
        KeyEvent.KEYCODE_0 -> KeypadKey.D0
        KeyEvent.KEYCODE_1 -> KeypadKey.D1
        KeyEvent.KEYCODE_2 -> KeypadKey.D2
        KeyEvent.KEYCODE_3 -> KeypadKey.D3
        KeyEvent.KEYCODE_4 -> KeypadKey.D4
        KeyEvent.KEYCODE_5 -> KeypadKey.D5
        KeyEvent.KEYCODE_6 -> KeypadKey.D6
        KeyEvent.KEYCODE_7 -> KeypadKey.D7
        KeyEvent.KEYCODE_8 -> KeypadKey.D8
        KeyEvent.KEYCODE_9 -> KeypadKey.D9
        KeyEvent.KEYCODE_STAR -> KeypadKey.STAR
        KeyEvent.KEYCODE_POUND -> KeypadKey.POUND
        KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SOFT_LEFT -> KeypadKey.MENU
        KeyEvent.KEYCODE_DPAD_LEFT -> KeypadKey.LEFT
        KeyEvent.KEYCODE_DPAD_RIGHT -> KeypadKey.RIGHT
        else -> null
    }

    /** کلید داخل درس: ۴/۶ و * / # = بخش قبلی/بعدی؛ ← → به ترتیب راست‌به‌چپ؛ ۲/۸ پیمایش؛ ۵ = «متوجه شدم». */
    private fun readerKeyOf(k: KeypadKey): ReaderKey? = when (k) {
        KeypadKey.D4, KeypadKey.STAR -> ReaderKey.PREV
        KeypadKey.D6, KeypadKey.POUND -> ReaderKey.NEXT
        KeypadKey.LEFT -> if (rtl) ReaderKey.NEXT else ReaderKey.PREV
        KeypadKey.RIGHT -> if (rtl) ReaderKey.PREV else ReaderKey.NEXT
        KeypadKey.D2 -> ReaderKey.SCROLL_UP
        KeypadKey.D8 -> ReaderKey.SCROLL_DOWN
        KeypadKey.D5 -> ReaderKey.CONFIRM
        else -> null
    }

    /** @return true اگر کلید مصرف شد. */
    fun dispatch(e: KeyEvent): Boolean {
        val k = keyOf(e.keyCode) ?: return false
        val r = root ?: run { consumed.clear(); return false }
        if (runCatching { typing() }.getOrDefault(false)) return false
        return when (e.action) {
            KeyEvent.ACTION_DOWN -> {
                if (e.repeatCount > 0) {
                    // نگه‌داشتن کلید: فقط پیمایش تکرار می‌شود؛ بقیه فقط مصرف می‌شوند اگر بار اول مصرف شده بودند.
                    if (e.keyCode !in consumed) return false
                    val rk = if (reader != null) readerKeyOf(k) else null
                    if (rk == ReaderKey.SCROLL_UP || rk == ReaderKey.SCROLL_DOWN) runCatching { reader?.invoke(rk) }
                    return true
                }
                val handled = runCatching { handle(k, r) }.getOrDefault(false)
                if (handled) consumed.add(e.keyCode) else consumed.remove(e.keyCode)
                handled
            }
            KeyEvent.ACTION_UP -> consumed.remove(e.keyCode)
            else -> false
        }
    }

    /** حالت روشن است؟ (ریشهٔ کلیدها ثبت شده) */
    val enabled: Boolean get() = root != null

    /**
     * پس از اینکه فوکوس Compose کلید را مصرف نکرد (MainActivity): داخل درس ↑/↓ متن را پیمایش می‌کند
     * (متن بلند درس چیزی برای فوکوس ندارد و بدون این، D-pad آنجا بی‌اثر بود).
     */
    fun dispatchFallback(e: KeyEvent): Boolean {
        if (root == null || e.action != KeyEvent.ACTION_DOWN) return false
        val rd = reader ?: return false
        if (runCatching { typing() }.getOrDefault(false)) return false
        val rk = when (e.keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> ReaderKey.SCROLL_UP
            KeyEvent.KEYCODE_DPAD_DOWN -> ReaderKey.SCROLL_DOWN
            else -> return false
        }
        return runCatching { rd(rk) }.getOrDefault(false)
    }

    private fun handle(k: KeypadKey, r: (KeypadKey) -> Boolean): Boolean {
        val rd = reader
        if (rd != null) {
            val rk = readerKeyOf(k)
            if (rk != null) return rd(rk)
        }
        return r(k)
    }
}

/** ثبت کلیدهای خوانندهٔ درس (تا وقتی خواننده در صفحه است). */
@Composable
fun RegisterReaderKeys(handler: (ReaderKey) -> Boolean) {
    val h by rememberUpdatedState(handler)
    DisposableEffect(Unit) {
        val f: (ReaderKey) -> Boolean = { h(it) }
        KeypadKeys.reader = f
        onDispose { if (KeypadKeys.reader === f) KeypadKeys.reader = null }
    }
}

/** ثبت کلیدهای ریشهٔ برنامه، فقط وقتی [enabled] (حالت روشن). */
@Composable
fun RegisterRootKeys(enabled: Boolean, rtl: Boolean, typing: () -> Boolean, handler: (KeypadKey) -> Boolean) {
    val h by rememberUpdatedState(handler)
    val t by rememberUpdatedState(typing)
    DisposableEffect(enabled, rtl) {
        if (!enabled) {
            KeypadKeys.root = null
            onDispose { }
        } else {
            val f: (KeypadKey) -> Boolean = { h(it) }
            KeypadKeys.root = f
            KeypadKeys.typing = { t() }
            KeypadKeys.rtl = rtl
            onDispose { if (KeypadKeys.root === f) KeypadKeys.root = null }
        }
    }
}

/** میان‌برهای ساخته‌شده (برای تنظیمات و پیشنهاد اولین اجرا). */
val keypadShortcutHelp: List<Pair<String, String>> = listOf(
    "۱" to "امروز",
    "۲" to "برنامه‌ی امروز",
    "۳" to "دروس",
    "۴" to "ابزارها",
    "۵" to "من",
    "۶" to "تمرین و آزمون",
    "۷" to "حفظ‌کردنی‌ها",
    "۸" to "تنظیمات",
    "۹" to "نشان‌شده‌ها",
    "← → ↑ ↓ و OK" to "حرکت بین دکمه‌ها و باز کردن (حلقهٔ رنگی نشان می‌دهد کجا هستی)",
    "۰ / منو / کلید نرم چپ" to "رفتن به نوار پایین (فوکوس روی تب فعلی)",
    "* / #" to "تب قبلی / بعدی",
    "داخل درس: ۴ / ۶ یا * / #" to "بخش قبلی / بعدی",
    "داخل درس: ← / →" to "بخش بعدی / قبلی (راست‌به‌چپ)",
    "داخل درس: ۲ / ۸" to "پیمایش بالا / پایین",
    "داخل درس: ۵" to "«متوجه شدم» (بخش بعد یا تمام)",
    "سبک کشویی / صفحه‌به‌صفحه / فهرست: ۴ / ۶ یا * / #" to "کارت یا صفحهٔ قبلی / بعدی (درس، فلش‌کارت، آزمون کوتاه)",
    "فلش‌کارت (همان سبک‌ها): ۵" to "نمایش پاسخ",
    "آزمون کوتاه (همان سبک‌ها): ۵" to "دکمهٔ پایین (رد شو / سؤال بعدی)",
    "بازگشت" to "بازگشت (مثل همیشه)"
)

/* ───────────── ظاهر ───────────── */

/** تیترهای بزرگ کمی کوچک‌تر برای صفحهٔ ۲۴۰dp؛ متن بدنه و برچسب‌ها همان اندازهٔ خوانا. */
internal fun Typography.compactForKeypad(): Typography {
    fun TextStyle.k(f: Float): TextStyle = copy(
        fontSize = if (fontSize.isSp) fontSize * f else fontSize,
        lineHeight = if (lineHeight.isSp) lineHeight * f else lineHeight
    )
    return copy(
        displayLarge = displayLarge.k(0.7f),
        displayMedium = displayMedium.k(0.72f),
        displaySmall = displaySmall.k(0.76f),
        headlineLarge = headlineLarge.k(0.8f),
        headlineMedium = headlineMedium.k(0.84f),
        headlineSmall = headlineSmall.k(0.88f),
        titleLarge = titleLarge.k(0.92f),
        titleMedium = titleMedium.k(0.96f)
    )
}

/** حلقهٔ فوکوس رنگی: زمینهٔ کم‌رنگ + خط دور به رنگ اصلی برنامه (نه خاکستری). */
private class FocusRingIndication(private val color: Color, private val width: Dp, private val corner: Dp) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = FocusRingNode(interactionSource, color, width, corner)
    override fun equals(other: Any?): Boolean = other is FocusRingIndication && other.color == color && other.width == width && other.corner == corner
    override fun hashCode(): Int = (color.hashCode() * 31 + width.hashCode()) * 31 + corner.hashCode()
}

private class FocusRingNode(
    private val source: InteractionSource,
    private val color: Color,
    private val width: Dp,
    private val corner: Dp
) : Modifier.Node(), DrawModifierNode {
    private var focused = false
    private var pressed = false
    override fun onAttach() {
        coroutineScope.launch {
            var count = 0
            var presses = 0
            source.interactions.collect { i ->
                when (i) {
                    is FocusInteraction.Focus -> count++
                    is FocusInteraction.Unfocus -> count = (count - 1).coerceAtLeast(0)
                    is PressInteraction.Press -> presses++
                    is PressInteraction.Release, is PressInteraction.Cancel -> presses = (presses - 1).coerceAtLeast(0)
                }
                val f = count > 0
                val p = presses > 0
                if (f != focused || p != pressed) { focused = f; pressed = p; invalidateDraw() }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (pressed) {
            // بازخورد لمس/OK: یک لایهٔ تخت کم‌رنگ (ارزان‌تر از موج ripple روی Mali-T720)
            drawRect(color = color.copy(alpha = 0.16f))
        }
        if (focused) {
            drawKeypadFocus(color, width.toPx(), corner.toPx())
        }
    }
}

/** رسم مشترک فوکوس: زمینهٔ رنگی ملایم + خط دور پررنگ. */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawKeypadFocus(color: Color, w: Float, r: Float) {
    val cr = CornerRadius(r, r)
    drawRoundRect(color = color.copy(alpha = 0.14f), cornerRadius = cr)
    drawRoundRect(
        color = color,
        topLeft = androidx.compose.ui.geometry.Offset(w / 2f, w / 2f),
        size = androidx.compose.ui.geometry.Size(size.width - w, size.height - w),
        cornerRadius = cr,
        style = Stroke(w)
    )
}

/**
 * ظاهر «حالت گوشی دکمه‌ای (هانوفر)» روی کل برنامه: همان رنگ‌ها و قلم‌ها؛ فاصله‌های جمع‌وجور؛ تیترهای بزرگ کمی کوچک‌تر؛
 * مقیاس قلم سیستم حداکثر ۱٫۱۵ (تا متن روی ۲۴۰dp بیرون نزند)؛ هدف لمسی ۴۴dp؛ فوکوس رنگی؛ لمس تخت (بدون موج).
 * خاموش = بی‌هیچ تغییری.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeypadModeScope(content: @Composable () -> Unit) {
    val active = keypadModeActive()
    val navFocus = remember { FocusRequester() }
    // فاصله‌های [Space]/[Gap]/ScreenPadding پیش از ساخت فرزندان خوانده می‌شوند؛ دو شاخهٔ if زیر دو گروه جدای Compose‌اند،
    // پس با عوض شدن حالت کل درخت دوباره ساخته می‌شود و همه فاصلهٔ تازه را می‌خوانند.
    CompactUi.on = active
    if (!active) {
        CompositionLocalProvider(LocalKeypadActive provides false, LocalKeypadNavFocus provides navFocus, content = content)
        return
    }
    val scheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val compactType = remember(typography) { typography.compactForKeypad() }
    val density = LocalDensity.current
    val ring = remember(scheme.primary) { FocusRingIndication(scheme.primary, 2.5.dp, 12.dp) }
    val ripple = remember(scheme.primary) {
        RippleConfiguration(
            color = scheme.primary,
            rippleAlpha = RippleAlpha(draggedAlpha = 0.16f, focusedAlpha = 0.24f, hoveredAlpha = 0.08f, pressedAlpha = 0.20f)
        )
    }
    MaterialTheme(colorScheme = scheme, typography = compactType, shapes = MaterialTheme.shapes) {
        CompositionLocalProvider(
            LocalKeypadActive provides true,
            LocalKeypadNavFocus provides navFocus,
            LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(1.15f)),
            LocalMinimumInteractiveComponentSize provides 44.dp,
            // فوکوس و فشار رنگ اصلی برنامه؛ اجزای Material (دکمه، کارت، سوییچ) هم state layer همان رنگ را می‌گیرند
            LocalRippleConfiguration provides ripple,
            LocalIndication provides ring,
            content = content
        )
    }
}

/** حلقهٔ فوکوس برای اجزایی که indication ندارند (مثل تب‌های نوار پایین)؛ فقط در حالت روشن و ورودی کلیدی. */
fun Modifier.keypadFocusRing(shape: Shape = RoundedCornerShape(12.dp)): Modifier = composed {
    if (!LocalKeypadActive.current) return@composed Modifier
    var focused by remember { mutableStateOf(false) }
    val color = MaterialTheme.colorScheme.primary
    Modifier
        .onFocusChanged { focused = it.hasFocus }
        .drawWithContent {
            drawContent()
            if (focused) drawKeypadFocus(color, 2.5.dp.toPx(), 12.dp.toPx())
        }
}

/** همان [keypadFocusRing] برای فراخوانی بدون import افزونه (دکمه‌های اصلی برنامه). */
fun keypadRing(shape: Shape): Modifier = Modifier.keypadFocusRing(shape)

/* ───────────── تنظیمات و پیشنهاد اولین اجرا ───────────── */

/** تنظیمات › «حالت هانوفر / گوشی دکمه‌ای»: خودکار / روشن / خاموش + فهرست میان‌برها (تاشو). */
@Composable
fun KeypadSettingsCard(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val mode = rememberKeypadMode()
    val active = keypadModeActive()
    val c = MaterialTheme.colorScheme
    var open by rememberSaveable { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(Radius.l),
        color = c.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.s).testTag("settings_keypad_mode")
    ) {
        Column(Modifier.padding(Space.l)) {
            Text("حالت گوشی دکمه‌ای (هانوفر)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
            Text(
                "برای صفحهٔ کوچک (مثل هانوفر ۵۳۰۰) و گوشی‌های دکمه‌ای: همان رنگ‌ها و حال‌وهوای برنامه، با فاصله‌های جمع‌وجور، " +
                    "حلقهٔ رنگی فوکوس برای کلیدهای جهت‌نما، میان‌برهای عددی و حرکت‌های سبک‌تر. " +
                    "«خودکار» یعنی وقتی صفحه باریک است یا گوشی کلید دارد. اکنون: " + (if (active) "روشن" else "خاموش"),
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(top = Space.xs, bottom = Space.s)
            )
            val options = KeypadMode.entries
            Segmented(options.map { it.label }, options.indexOf(mode), "keypad_mode") { i -> KeypadModeState.update(ctx, options[i]) }
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(top = Space.s).clickable(role = Role.Button) { open = !open }
                    .semantics { contentDescription = "میان‌برهای کلیدی" },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("میان‌برهای کلیدی", style = MaterialTheme.typography.titleSmall, color = c.onSurface, modifier = Modifier.weight(1f))
                Icon(if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null, tint = c.onSurfaceVariant)
            }
            if (open) {
                keypadShortcutHelp.forEach { (k, v) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                        Text(k, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.primary, modifier = Modifier.widthIn(min = 56.dp, max = 112.dp))
                        Spacer(Modifier.padding(start = Space.s))
                        Text(v, style = MaterialTheme.typography.bodySmall, color = c.onSurface, modifier = Modifier.weight(1f))
                    }
                }
                Text(
                    "میان‌برها وقتی در حال تایپ هستی کار نمی‌کنند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    modifier = Modifier.padding(top = Space.xs)
                )
            }
        }
    }
}

/** پیشنهاد یک‌بارهٔ اولین اجرا روی گوشی دکمه‌ای / صفحهٔ کوچک (وقتی تنظیم هنوز «خودکار» است). */
@Composable
fun KeypadFirstLaunchOffer(ready: Boolean) {
    val ctx = LocalContext.current
    val config = LocalConfiguration.current
    val mode = rememberKeypadMode()
    if (!ready || KeypadModeState.offered || mode != KeypadMode.AUTO || !autoKeypadWanted(config)) return
    AlertDialog(
        onDismissRequest = { KeypadModeState.markOffered(ctx) },
        modifier = Modifier.testTag("keypad_offer"),
        title = { Text("گوشی دکمه‌ای یا صفحهٔ کوچک؟") },
        text = {
            Text(
                "«حالت گوشی دکمه‌ای (هانوفر)» برنامه را با همان رنگ‌ها برای صفحهٔ کوچک و کلیدهای گوشی آماده می‌کند: فاصله‌های جمع‌وجور، " +
                    "حلقهٔ رنگی فوکوس و میان‌برها (۱ امروز، ۲ برنامه‌ی امروز، ۳ دروس، ۴ ابزارها، ۵ من، ۶ تمرین، ۷ حفظی‌ها، ۸ تنظیمات، ۹ نشان‌شده‌ها، ۰ نوار پایین). " +
                    "هر وقت خواستی در تنظیمات عوضش کن.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            PrimaryAction("روشن کن", modifier = Modifier.testTag("keypad_offer_on")) { KeypadModeState.update(ctx, KeypadMode.ON) }
        },
        dismissButton = {
            SecondaryAction("خودکار بماند", modifier = Modifier.testTag("keypad_offer_auto")) { KeypadModeState.markOffered(ctx) }
        }
    )
}
