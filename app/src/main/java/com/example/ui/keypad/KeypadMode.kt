package com.example.ui.keypad

import android.content.Context
import android.content.res.Configuration
import android.view.KeyEvent
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.calm.PrimaryAction
import com.example.ui.calm.SecondaryAction
import com.example.ui.calm.ds.CompactUi
import com.example.ui.calm.ds.Radius
import com.example.ui.calm.ds.Space
import kotlinx.coroutines.launch

/*
 * «حالت هانوفر / گوشی دکمه‌ای» — برای هانوفر ۵۳۰۰ 4G (لمسی + دکمه‌ای، ۲٫۸ اینچ ۲۴۰×۳۲۰، MT6737، Mali-T720، ۲ گیگ رم،
 * اندروید ۸٫۱، بدون خدمات گوگل‌پلی) و هر گوشی کوچک یا دکمه‌دار.
 * ----------------------------
 * روشن/خاموش: یک کلید در تنظیمات (بالای صفحه). فقط در اولین اجرا، اگر صفحه خیلی کوچک است (کوچک‌ترین عرض ≤ ۲۸۰dp یا
 * ضلع کوتاه ≤ ۳۲۰ پیکسل) یا گوشی صفحه‌کلید ۱۲ کلیدی / D-pad دارد، خودکار روشن می‌شود و همین تصمیم ذخیره می‌شود؛
 * از آن به بعد همیشه انتخاب کاربر حاکم است و تشخیص خودکار دیگر چیزی را عوض نمی‌کند.
 * وقتی روشن است (فقط ظاهر، حرکت و کلیدها؛ هیچ منطق، عدد یا دادهٔ برنامه عوض نمی‌شود):
 *  • لمس مثل همیشه کار می‌کند؛ کلیدها هم: D-pad + OK بین همهٔ دکمه‌ها با حلقهٔ رنگی پررنگ، میان‌برهای ۰ تا ۹، * و #،
 *    کلید نرم چپ = منو (نوار پایین)، کلید نرم راست = بازگشت؛
 *  • فاصله‌های جمع‌وجور برای ۲۴۰dp ([CompactUi])، تیترهای بزرگ کوچک‌تر، مقیاس قلم سیستم حداکثر ۱٫۱۵؛
 *  • فقط قلم خود گوشی (هیچ خانوادهٔ قلم اضافه‌ای بار نمی‌شود؛ تکهٔ عربیِ حرکت‌دار با همان یک قلم نسخ)؛
 *  • بدون انیمیشن تزئینی/بی‌پایان، گذار صفحه، سایه، و پیش‌ساختن تب‌های کناری؛ ساعت‌های ثانیه‌ای دقیقه‌ای می‌شوند.
 * خاموش کردن بی‌راه‌اندازی دوباره همه‌چیز را به حالت عادی برمی‌گرداند (درخت صفحه همان می‌ماند).
 */
enum class KeypadMode(val label: String) {
    /** هنوز تصمیمی گرفته نشده (اولین اجرا / نسخهٔ قبلی): یک بار با تشخیص خودکار به روشن/خاموش تبدیل می‌شود. */
    AUTO("خودکار"),
    ON("روشن"),
    OFF("خاموش")
}

object KeypadModeState {
    private const val PREFS = "keypad_mode_prefs_v1"
    private const val KEY = "keypad_mode"
    private const val KEY_OFFERED = "keypad_offered"
    private const val KEY_AUTO_ON = "keypad_auto_on"
    @Volatile private var loadedFor: Context? = null

    var mode by mutableStateOf(KeypadMode.AUTO)
        private set

    /** آیا پیام یک‌بارهٔ اولین اجرا قبلاً دیده شده است؟ */
    var offered by mutableStateOf(false)
        private set

    /** حالت را تشخیص خودکار (نه کاربر) در اولین اجرا روشن کرد؟ */
    var autoTurnedOn by mutableStateOf(false)
        private set

    fun init(context: Context) {
        val app = context.applicationContext ?: context
        if (loadedFor === app) return
        synchronized(this) {
            if (loadedFor === app) return
            runCatching {
                val p = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                mode = KeypadMode.entries.firstOrNull { it.name == p.getString(KEY, null) } ?: KeypadMode.AUTO
                offered = p.getBoolean(KEY_OFFERED, false)
                autoTurnedOn = p.getBoolean(KEY_AUTO_ON, false)
            }
            loadedFor = app
        }
    }

    /** انتخاب کاربر (کلید تنظیمات / دکمهٔ پیام اولین اجرا). AUTO = بازگشت به «تصمیم‌نگرفته» (فقط آزمون‌ها). */
    fun update(context: Context, value: KeypadMode) {
        init(context)
        mode = value
        offered = true
        autoTurnedOn = false
        runCatching {
            val e = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            if (value == KeypadMode.AUTO) e.remove(KEY) else e.putString(KEY, value.name)
            e.putBoolean(KEY_OFFERED, true).putBoolean(KEY_AUTO_ON, false).apply()
        }
    }

    /** اولین اجرا: تصمیم تشخیص خودکار ذخیره می‌شود (فقط وقتی هنوز تصمیمی نیست). */
    fun resolveFirstRun(context: Context, wanted: Boolean) {
        init(context)
        if (mode != KeypadMode.AUTO) return
        mode = if (wanted) KeypadMode.ON else KeypadMode.OFF
        autoTurnedOn = wanted
        // خاموش ماند: حرفی برای گفتن نیست
        if (!wanted) offered = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY, mode.name).putBoolean(KEY_AUTO_ON, wanted).putBoolean(KEY_OFFERED, offered).apply()
        }
    }

    fun markOffered(context: Context) {
        offered = true
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_OFFERED, true).apply()
        }
    }
}

/* ───────────── تشخیص (فقط برای اولین اجرا) ───────────── */

/** مرز «صفحهٔ خیلی کوچک» (کوچک‌ترین عرض به dp). */
const val KEYPAD_AUTO_MAX_WIDTH_DP = 280

/** مرز ضلع کوتاه صفحه به پیکسل (۲۴۰×۳۲۰ و ۳۲۰×۴۸۰؛ هانوفر ۵۳۰۰ هر چگالی‌ای گزارش کند). */
const val KEYPAD_AUTO_MAX_SHORT_SIDE_PX = 320

/** صفحه‌کلید ۱۲ کلیدی یا D-pad (پیدا، نه پنهان). خالص؛ آزمون واحد. */
fun hasHardwareKeypad(keyboard: Int, navigation: Int, navigationHidden: Int = Configuration.NAVIGATIONHIDDEN_UNDEFINED): Boolean =
    keyboard == Configuration.KEYBOARD_12KEY ||
        (navigation == Configuration.NAVIGATION_DPAD && navigationHidden != Configuration.NAVIGATIONHIDDEN_YES)

fun hasHardwareKeypad(config: Configuration): Boolean = hasHardwareKeypad(config.keyboard, config.navigation, config.navigationHidden)

/**
 * منطق خالص تشخیص خودکار (آزمون: KeypadAutoDetectTest): کوچک‌ترین عرض ≤ ۲۸۰dp، یا ضلع کوتاه ≤ ۳۲۰ پیکسل، یا کلید سخت‌افزاری.
 * اگر smallestWidthDp معلوم نیست (۰)، عرض فعلی؛ ۰ = نامعلوم.
 */
fun autoKeypadWanted(
    smallestWidthDp: Int,
    screenWidthDp: Int,
    shortSidePx: Int,
    keyboard: Int,
    navigation: Int,
    navigationHidden: Int = Configuration.NAVIGATIONHIDDEN_UNDEFINED
): Boolean {
    val w = if (smallestWidthDp > 0) smallestWidthDp else screenWidthDp
    return w in 1..KEYPAD_AUTO_MAX_WIDTH_DP ||
        shortSidePx in 1..KEYPAD_AUTO_MAX_SHORT_SIDE_PX ||
        hasHardwareKeypad(keyboard, navigation, navigationHidden)
}

fun autoKeypadWanted(config: Configuration, shortSidePx: Int = 0): Boolean =
    autoKeypadWanted(config.smallestScreenWidthDp, config.screenWidthDp, shortSidePx, config.keyboard, config.navigation, config.navigationHidden)

/** ضلع کوتاه صفحه به پیکسل (۰ = نامعلوم). */
fun shortSidePx(context: Context): Int = runCatching {
    val m = context.resources.displayMetrics
    minOf(m.widthPixels, m.heightPixels)
}.getOrDefault(0)

/** حالت ذخیره‌شده + پیکربندی ← روشن؟ (خالص) — AUTO فقط تا وقتی تصمیم اولین اجرا ذخیره نشده معنا دارد. */
fun keypadActiveFor(mode: KeypadMode, autoWanted: Boolean): Boolean = when (mode) {
    KeypadMode.ON -> true
    KeypadMode.OFF -> false
    KeypadMode.AUTO -> autoWanted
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
    if (mode != KeypadMode.AUTO) return mode == KeypadMode.ON
    val ctx = LocalContext.current
    return autoKeypadWanted(LocalConfiguration.current, shortSidePx(ctx))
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
        // صفحهٔ تمام‌صفحه / پنجره / برگهٔ باز: میان‌برهای سراسری (تب‌ها، ۶ تا ۹، ۰ / منو، * / #) کاری نمی‌کنند و کلید
        // دست‌نخورده به خود صفحه (فوکوس Compose) می‌رسد. بازگشت / کلید نرم راست جدا و همیشگی است (MainActivity).
        if (!KeypadShortcutGuard.allowed) return false
        return r(k)
    }
}

/**
 * نگهبان یگانهٔ میان‌برهای سراسری «حالت هانوفر» (۱ تا ۵ تب‌ها، ۶ حفظی‌ها، ۷ نشان‌شده‌ها، ۸ تنظیمات، ۹ جلسهٔ برنامه‌ریز،
 * ۰ / منو نوار پایین، * / # تب قبلی/بعدی).
 *
 * هر صفحه یا لایه‌ای که تمام‌صفحه است (درس، آزمون کوتاه، فلش‌کارت، شبیه‌ساز آزمون، دفترچهٔ کنکور باز، آزمون نقشهٔ ذهنی،
 * خوانندهٔ آکادمی صفر، هر خواننده‌ای که [RegisterReaderKeys] دارد) و هر پنجره / برگهٔ پایین، تا وقتی در صفحه است با
 * [BlockKeypadShortcuts] یک «قفل» ثبت می‌کند. تا یک قفل هست میان‌برها اجرا نمی‌شوند و کلید به خود صفحه می‌رسد
 * (کلیدهای خواننده مثل ۲ / ۸ پیمایش، ۴ / ۶ بخش، ۵ «متوجه شدم» مثل قبل کار می‌کنند). تایپ جدا در [KeypadKeys.typing] است.
 * فقط از نخ اصلی (ترکیب و رویداد کلید) خوانده و نوشته می‌شود.
 */
object KeypadShortcutGuard {
    private val blockers = LinkedHashSet<Any>()

    /** تعداد قفل‌های فعلی (صفحه / لایه‌های بازِ تمام‌صفحه). */
    val blockerCount: Int get() = synchronized(blockers) { blockers.size }

    /** آیا میان‌برهای سراسری اکنون مجازند؟ */
    val allowed: Boolean get() = keypadShortcutsAllowed(blockerCount)

    fun block(token: Any) { synchronized(blockers) { blockers.add(token) } }
    fun release(token: Any) { synchronized(blockers) { blockers.remove(token) } }

    /** فقط برای آزمون‌ها. */
    fun reset() { synchronized(blockers) { blockers.clear() } }
}

/** خالص (آزمون واحد): میان‌برها فقط وقتی هیچ صفحه / لایهٔ تمام‌صفحه‌ای قفل نگذاشته است. */
fun keypadShortcutsAllowed(blockers: Int): Boolean = blockers <= 0

/**
 * تا وقتی این در ترکیب است و [active]، میان‌برهای سراسری کلیدی خاموش‌اند (نگاه کن: [KeypadShortcutGuard]).
 * در حالت عادی (هانوفر خاموش) هم بی‌ضرر است: کلیدی گرفته نمی‌شود.
 */
@Composable
fun BlockKeypadShortcuts(active: Boolean = true) {
    DisposableEffect(active) {
        if (!active) {
            onDispose { }
        } else {
            val token = Any()
            KeypadShortcutGuard.block(token)
            onDispose { KeypadShortcutGuard.release(token) }
        }
    }
}

/** ثبت کلیدهای خوانندهٔ درس (تا وقتی خواننده در صفحه است). خواننده همیشه تمام‌صفحه است: میان‌برهای سراسری هم قفل می‌شوند. */
@Composable
fun RegisterReaderKeys(handler: (ReaderKey) -> Boolean) {
    BlockKeypadShortcuts()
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

/** میان‌برهای ساخته‌شده (برای تنظیمات و پیام اولین اجرا). */
val keypadShortcutHelp: List<Pair<String, String>> = listOf(
    "۱" to "امروز",
    "۲" to "درس‌ها",
    "۳" to "تمرین",
    "۴" to "من",
    "۵" to "امروز › برنامه",
    "۶" to "حفظ‌کردنی‌ها",
    "۷" to "نشان‌شده‌ها",
    "۸" to "تنظیمات",
    "۹" to "جلسهٔ مطالعهٔ الان (شروع / پایان و ثبت)",
    "جهت‌ها و OK" to "حرکت بین دکمه‌ها و باز کردن (حلقهٔ رنگی جای فوکوس را نشان می‌دهد)",
    "۰ / منو / کلید نرم چپ" to "رفتن به نوار پایین (فوکوس روی تب فعلی)",
    "کلید نرم راست / بازگشت" to "بازگشت",
    "* / #" to "تب قبلی / بعدی",
    "داخل درس: ۴ / ۶ یا * / #" to "بخش قبلی / بعدی",
    "داخل درس: ← / →" to "بخش بعدی / قبلی (راست‌به‌چپ)",
    "داخل درس: ۲ / ۸ یا ↑ / ↓" to "پیمایش بالا / پایین",
    "داخل درس: ۵" to "«متوجه شدم» (بخش بعد یا تمام)",
    "سبک کشویی / صفحه‌به‌صفحه / فهرست: ۴ / ۶ یا * / #" to "کارت یا صفحهٔ قبلی / بعدی (درس، فلش‌کارت، آزمون کوتاه)",
    "فلش‌کارت (همان سبک‌ها): ۵" to "نمایش پاسخ",
    "آزمون کوتاه (همان سبک‌ها): ۵" to "دکمهٔ پایین (رد شو / سؤال بعدی)",
    "وسط درس، آزمون، فلش‌کارت، پنجره یا برگهٔ باز" to "میان‌برهای ۰ تا ۹ و * / # برنامه کار نمی‌کنند؛ کلیدها مال همان صفحه‌اند (بازگشت مثل همیشه)"
)

/* ───────────── ظاهر ───────────── */

/**
 * «حالت هانوفر»: تیترهای بزرگ کوچک‌تر برای صفحهٔ ۲۴۰dp (متن بدنه همان اندازهٔ خوانا) و فقط قلم خود گوشی
 * (FontFamily.Default؛ هیچ فایل قلمی بار نمی‌شود).
 */
internal fun Typography.compactForKeypad(): Typography {
    fun TextStyle.k(f: Float): TextStyle = copy(
        fontFamily = FontFamily.Default,
        fontSize = if (fontSize.isSp) fontSize * f else fontSize,
        lineHeight = if (lineHeight.isSp) lineHeight * f else lineHeight
    )
    return Typography(
        displayLarge = displayLarge.k(0.62f),
        displayMedium = displayMedium.k(0.66f),
        displaySmall = displaySmall.k(0.72f),
        headlineLarge = headlineLarge.k(0.78f),
        headlineMedium = headlineMedium.k(0.82f),
        headlineSmall = headlineSmall.k(0.88f),
        titleLarge = titleLarge.k(0.92f),
        titleMedium = titleMedium.k(0.96f),
        titleSmall = titleSmall.k(1f),
        bodyLarge = bodyLarge.k(1f),
        bodyMedium = bodyMedium.k(1f),
        bodySmall = bodySmall.k(1f),
        labelLarge = labelLarge.k(1f),
        labelMedium = labelMedium.k(1f),
        labelSmall = labelSmall.k(1f)
    )
}

/** حلقهٔ فوکوس رنگی: زمینهٔ کم‌رنگ + خط دور پررنگ به رنگ اصلی برنامه؛ فشار (لمس / OK) = لایهٔ تخت، بی موج. */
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
        if (pressed) drawRect(color = color.copy(alpha = 0.16f))
        if (focused) drawKeypadFocus(color, width.toPx(), corner.toPx())
    }
}

/** رسم مشترک فوکوس: زمینهٔ رنگی ملایم + خط دور پررنگ (۳dp). */
internal fun DrawScope.drawKeypadFocus(color: Color, w: Float, r: Float) {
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
 * «حالت هانوفر» روی کل برنامه. درخت فرزندان در هر دو حالت یکی است، پس روشن/خاموش کردن بی‌راه‌اندازی دوباره و بی‌از‌دست‌رفتن
 * ناوبری اعمال می‌شود. روشن: همان رنگ‌ها؛ فاصله‌های جمع‌وجور ([CompactUi])؛ تیترهای بزرگ کوچک‌تر؛ فقط قلم گوشی (فارسی و
 * عربی)؛ مقیاس قلم سیستم حداکثر ۱٫۱۵ (تا متن روی ۲۴۰dp بیرون نزند)؛ هدف لمسی ۴۴dp؛ فوکوس رنگی پررنگ. خاموش = بی‌هیچ تغییری.
 * اولین اجرا: تصمیم تشخیص خودکار یک بار ذخیره می‌شود ([KeypadModeState.resolveFirstRun]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeypadModeScope(content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val mode = rememberKeypadMode()
    val active = keypadModeActive()
    if (mode == KeypadMode.AUTO) {
        LaunchedEffect(Unit) { KeypadModeState.resolveFirstRun(ctx, active) }
    }
    val navFocus = remember { FocusRequester() }
    // پیش از ساختن فرزندان (State است؛ هر جا خوانده شده با عوض شدن حالت دوباره ساخته می‌شود)
    CompactUi.on = active

    val scheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val shapes = MaterialTheme.shapes
    val outerText = LocalTextStyle.current
    val density = LocalDensity.current
    val arabic = com.example.ui.calm.reading.LocalArabicFont.current

    val compactType = remember(typography, active) { if (active) typography.compactForKeypad() else typography }
    val textStyle = remember(outerText, active) { if (active) outerText.copy(fontFamily = FontFamily.Default) else outerText }
    val keypadDensity = remember(density, active) {
        if (active) Density(density.density, density.fontScale.coerceAtMost(1.15f)) else density
    }
    val arabicStore = com.example.ui.calm.reading.rememberArabicFontStore()
    val arabicConfig = arabicStore.config
    // تکه‌های عربی: فقط قلم نسخ اندروید (همان یک قلم؛ حرف و حرکت با هم)، نه قلم‌های عربی انتخابی یا قلم آیه
    val keypadArabic = remember(arabicConfig, active, arabic) {
        if (!active) arabic else runCatching {
            arabicStore.spec(
                arabicConfig.copy(choice = com.example.ui.calm.reading.ArabicFontChoice.FOLLOW_APP, selectedCustomId = null, quranFontForVerses = false),
                FontFamily.Default
            )
        }.getOrDefault(arabic)
    }
    val ring = remember(scheme.primary) { FocusRingIndication(scheme.primary, 3.dp, 12.dp) }
    val ripple = remember(scheme.primary) {
        RippleConfiguration(
            color = scheme.primary,
            rippleAlpha = RippleAlpha(draggedAlpha = 0.16f, focusedAlpha = 0.28f, hoveredAlpha = 0.08f, pressedAlpha = 0.20f)
        )
    }
    val indication = LocalIndication.current
    val minTouch = LocalMinimumInteractiveComponentSize.current
    val rippleConfig = LocalRippleConfiguration.current

    MaterialTheme(colorScheme = scheme, typography = compactType, shapes = shapes) {
        CompositionLocalProvider(
            LocalKeypadActive provides active,
            LocalKeypadNavFocus provides navFocus,
            LocalDensity provides keypadDensity,
            LocalMinimumInteractiveComponentSize provides (if (active) 44.dp else minTouch),
            // فوکوس و فشار به رنگ اصلی برنامه؛ اجزای Material (دکمه، سوییچ) هم لایهٔ فوکوس پررنگ همان رنگ را می‌گیرند
            LocalRippleConfiguration provides (if (active) ripple else rippleConfig),
            LocalIndication provides (if (active) ring else indication),
            com.example.ui.calm.reading.LocalArabicFont provides keypadArabic
        ) {
            ProvideTextStyle(textStyle, content = content)
        }
    }
}

/** حلقهٔ فوکوس برای اجزایی که indication ندارند (مثل تب‌های نوار پایین)؛ فقط در حالت روشن (فوکوس فقط با کلیدها پیش می‌آید). */
fun Modifier.keypadFocusRing(shape: Shape = RoundedCornerShape(12.dp)): Modifier = composed {
    if (!LocalKeypadActive.current) return@composed Modifier
    var focused by remember { mutableStateOf(false) }
    val color = MaterialTheme.colorScheme.primary
    Modifier
        .onFocusChanged { focused = it.hasFocus }
        .drawWithContent {
            drawContent()
            if (focused) drawKeypadFocus(color, 3.dp.toPx(), 12.dp.toPx())
        }
}

/** همان [keypadFocusRing] برای فراخوانی بدون import افزونه (دکمه‌های اصلی برنامه). */
fun keypadRing(shape: Shape): Modifier = Modifier.keypadFocusRing(shape)

/* ───────────── تنظیمات و پیام اولین اجرا ───────────── */

/** تنظیمات › «حالت هانوفر / گوشی دکمه‌ای»: یک کلید روشن/خاموش (با لمس یا OK) + فهرست میان‌برها (تاشو). */
@Composable
fun KeypadSettingsCard(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val active = keypadModeActive()
    val c = MaterialTheme.colorScheme
    var open by rememberSaveable { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(Radius.l),
        color = c.surfaceContainerLow,
        modifier = modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.s).testTag("settings_keypad_mode")
    ) {
        Column(Modifier.padding(Space.l)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(value = active, role = Role.Switch) { on ->
                        KeypadModeState.update(ctx, if (on) KeypadMode.ON else KeypadMode.OFF)
                    }
                    .testTag("keypad_mode_switch"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("حالت هانوفر / گوشی دکمه‌ای", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = c.onSurface)
                    Text(if (active) "روشن" else "خاموش", style = MaterialTheme.typography.labelLarge, color = if (active) c.primary else c.onSurfaceVariant)
                }
                Spacer(Modifier.width(Space.s))
                // کلیک روی کل ردیف است؛ خود سوییچ فقط نشان می‌دهد (یک جای فوکوس، نه دو)
                Switch(checked = active, onCheckedChange = null)
            }
            Text(
                "برای صفحهٔ کوچک و گوشی‌های دکمه‌ای (مثل هانوفر ۵۳۰۰): لمس و کلیدها هر دو کار می‌کنند، فاصله‌ها جمع‌وجور، " +
                    "حلقهٔ رنگی فوکوس، میان‌برهای عددی، بدون انیمیشن و سایه و فقط قلم گوشی تا روی گوشی ساده روان بماند. " +
                    "با خاموش کردن، برنامه همان‌جا به حالت عادی برمی‌گردد.",
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(top = Space.xs, bottom = Space.s)
            )
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) { open = !open }
                    .semantics { contentDescription = "میان‌برهای کلیدی" }
                    .testTag("keypad_shortcuts_toggle"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("میان‌برهای کلیدی", style = MaterialTheme.typography.titleSmall, color = c.onSurface, modifier = Modifier.weight(1f))
                Icon(if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null, tint = c.onSurfaceVariant)
            }
            if (open) {
                // یک ستون: کلید بالا، کار زیرش (در ۲۴۰dp دو ستون متن را می‌بُرد)
                keypadShortcutHelp.forEach { (k, v) ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        Text(k, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = c.primary)
                        Text(v, style = MaterialTheme.typography.bodySmall, color = c.onSurface, modifier = Modifier.padding(start = Space.s))
                    }
                }
                Text(
                    "میان‌برها وقتی در حال تایپ هستی، یا وسط درس و آزمون و پنجره‌ها، کار نمی‌کنند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                    modifier = Modifier.padding(top = Space.xs)
                )
            }
        }
    }
}

/**
 * پیام یک‌بارهٔ اولین اجرا، وقتی تشخیص خودکار حالت را روشن کرد: «باشد» یا «خاموش کن». از آن به بعد فقط انتخاب کاربر.
 */
@Composable
fun KeypadFirstLaunchOffer(ready: Boolean) {
    val ctx = LocalContext.current
    KeypadModeState.init(ctx)
    if (!ready || KeypadModeState.offered || !KeypadModeState.autoTurnedOn || KeypadModeState.mode != KeypadMode.ON) return
    BlockKeypadShortcuts()
    AlertDialog(
        onDismissRequest = { KeypadModeState.markOffered(ctx) },
        modifier = Modifier.testTag("keypad_offer"),
        title = { Text("حالت هانوفر روشن شد") },
        text = {
            Text(
                "این گوشی صفحهٔ کوچک یا کلید دارد، برای همین «حالت هانوفر» روشن شد: لمس و کلیدها هر دو کار می‌کنند، " +
                    "حلقهٔ رنگی نشان می‌دهد کجا هستی و میان‌برها: ۱ امروز، ۲ درس‌ها، ۳ تمرین، ۴ من، ۵ برنامه، ۹ جلسهٔ الان، ۰ نوار پایین. " +
                    "هر وقت خواستی در «من › تنظیمات» (کلید ۸) خاموشش کن.",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            PrimaryAction("باشد", modifier = Modifier.testTag("keypad_offer_on")) { KeypadModeState.markOffered(ctx) }
        },
        dismissButton = {
            SecondaryAction("خاموش کن", modifier = Modifier.testTag("keypad_offer_off")) { KeypadModeState.update(ctx, KeypadMode.OFF) }
        }
    )
}
