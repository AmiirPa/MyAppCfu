package com.example.ui.keypad

import android.content.Context
import android.content.res.Configuration
import android.view.KeyEvent
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.FocusInteraction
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
import androidx.compose.material3.ColorScheme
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
import androidx.compose.ui.graphics.luminance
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
 * «حالت هانوفر / گوشی دکمه‌ای»
 * ----------------------------
 * خودکار: روشن وقتی عرض صفحه < ۳۶۰dp است یا گوشی صفحه‌کلید ۱۲ کلیدی / D-pad دارد.
 * وقتی روشن است (فقط ظاهر و کلیدها؛ هیچ منطق، عدد یا دادهٔ برنامه عوض نمی‌شود):
 *  • میان‌برهای کلیدی به همان مقصدهای فعلی برنامه (تب‌های پایین، بخش‌های درس)، نه وقتی در حال تایپ است؛
 *  • حلقهٔ فوکوس فقط در حالت ورودی کلیدی؛ هدف‌های لمسی دست‌کم ۴۸dp؛ حروف کمی درشت‌تر؛ حرکت کمتر؛
 *  • رنگ پرکنتراست (بدون جوهر کم‌رنگ و خط‌های خیلی روشن) فقط تا وقتی حالت روشن است.
 * پوستهٔ تازه‌ای اضافه نشده؛ همه‌چیز با تم فعلی برنامه.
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
fun hasHardwareKeypad(config: Configuration): Boolean {
    val keypad = config.keyboard == Configuration.KEYBOARD_12KEY
    val dpad = (config.navigation == Configuration.NAVIGATION_DPAD || config.navigation == Configuration.NAVIGATION_TRACKBALL) &&
        config.navigationHidden != Configuration.NAVIGATIONHIDDEN_YES
    return keypad || dpad
}

/** «خودکار» روشن می‌شود؟ (صفحهٔ باریک‌تر از ۳۶۰dp یا کلید سخت‌افزاری) */
fun autoKeypadWanted(config: Configuration): Boolean = config.screenWidthDp in 1 until 360 || hasHardwareKeypad(config)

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
    return when (mode) {
        KeypadMode.ON -> true
        KeypadMode.OFF -> false
        KeypadMode.AUTO -> autoKeypadWanted(config)
    }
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

/** پالت پرکنتراست: جوهر کم‌رنگ = جوهر اصلی، خط‌ها پررنگ. سطح‌ها و رنگ اصلی همان تم. */
fun ColorScheme.keypadHighContrast(): ColorScheme {
    val dark = background.luminance() < 0.5f
    val ink = if (dark) Color(0xFFF5F5F5) else Color(0xFF111111)
    return copy(
        onBackground = ink,
        onSurface = ink,
        onSurfaceVariant = ink,
        outline = if (dark) Color(0xFFE0E0E0) else Color(0xFF2E2E2E),
        outlineVariant = if (dark) Color(0xFFB0B0B0) else Color(0xFF5C5C5C)
    )
}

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
    override fun onAttach() {
        coroutineScope.launch {
            var count = 0
            source.interactions.collect { i ->
                when (i) {
                    is FocusInteraction.Focus -> count++
                    is FocusInteraction.Unfocus -> count = (count - 1).coerceAtLeast(0)
                }
                val f = count > 0
                if (f != focused) { focused = f; invalidateDraw() }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (focused) {
            val w = width.toPx()
            drawRoundRect(
                color = color,
                topLeft = androidx.compose.ui.geometry.Offset(w / 2f, w / 2f),
                size = androidx.compose.ui.geometry.Size(size.width - w, size.height - w),
                cornerRadius = CornerRadius(corner.toPx(), corner.toPx()),
                style = Stroke(w)
            )
        }
    }
}

/**
 * ظاهر «حالت هانوفر» روی کل برنامه: پالت پرکنتراست، حروف ۱۲٪ درشت‌تر، هدف لمسی ۴۸dp، حلقهٔ فوکوس
 * (فقط در حالت ورودی کلیدی). خاموش = بی‌هیچ تغییری.
 */
@Composable
fun KeypadModeScope(content: @Composable () -> Unit) {
    val active = keypadModeActive()
    val navFocus = remember { FocusRequester() }
    if (!active) {
        CompositionLocalProvider(LocalKeypadActive provides false, LocalKeypadNavFocus provides navFocus, content = content)
        return
    }
    val scheme = MaterialTheme.colorScheme
    val hc = remember(scheme) { scheme.keypadHighContrast() }
    val density = LocalDensity.current
    val keyMode = LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val ring = remember(hc.primary) { FocusRingIndication(hc.primary, 3.dp, 12.dp) }
    MaterialTheme(colorScheme = hc, typography = MaterialTheme.typography, shapes = MaterialTheme.shapes) {
        CompositionLocalProvider(
            LocalKeypadActive provides true,
            LocalKeypadNavFocus provides navFocus,
            LocalDensity provides Density(density.density, density.fontScale * 1.12f),
            LocalMinimumInteractiveComponentSize provides 48.dp,
            LocalIndication provides (if (keyMode) ring else LocalIndication.current),
            content = content
        )
    }
}

/** حلقهٔ فوکوس برای اجزایی که indication ندارند (مثل تب‌های نوار پایین)؛ فقط در حالت روشن و ورودی کلیدی. */
fun Modifier.keypadFocusRing(shape: Shape = RoundedCornerShape(12.dp)): Modifier = composed {
    if (!LocalKeypadActive.current) return@composed Modifier
    var focused by remember { mutableStateOf(false) }
    val keyMode = LocalInputModeManager.current.inputMode == InputMode.Keyboard
    val color = MaterialTheme.colorScheme.primary
    Modifier
        .onFocusChanged { focused = it.hasFocus }
        .then(if (focused && keyMode) Modifier.border(3.dp, color, shape) else Modifier)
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
            Text("حالت هانوفر / گوشی دکمه‌ای", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
            Text(
                "برای صفحهٔ کوچک (مثل هانوفر ۵۳۰۰) و گوشی‌های دکمه‌ای: حروف درشت‌تر، رنگ پرکنتراست، حلقهٔ فوکوس، حرکت کمتر و میان‌برهای کلیدی. " +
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
                        Text(k, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.primary, modifier = Modifier.widthIn(min = 96.dp, max = 160.dp))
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
                "«حالت هانوفر» برنامه را برای صفحهٔ کوچک و کلیدهای گوشی آماده می‌کند: حروف درشت‌تر، رنگ پرکنتراست، " +
                    "حلقهٔ فوکوس و میان‌برها (۱ امروز، ۲ برنامه‌ی امروز، ۳ دروس، ۴ ابزارها، ۵ من، ۰ نوار پایین). " +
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
