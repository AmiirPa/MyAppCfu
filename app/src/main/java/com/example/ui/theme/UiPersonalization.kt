package com.example.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/*
 * شخصی‌سازی رابط کاربری نسخهٔ ۵ (فقط ظاهر؛ هیچ دادهٔ درسی یا پیشرفتی را تغییر نمی‌دهد).
 * همهٔ مقادیر در SharedPreferences جداگانهٔ «ui_v5_personalization» ذخیره می‌شوند و چون
 * حالت‌ها mutableState هستند، هر تغییر بی‌درنگ در سراسر برنامه اعمال می‌شود.
 */

enum class AnimationLevel(val label: String) {
    FULL("کامل"),
    REDUCED("ملایم"),
    OFF("خاموش")
}

enum class CardCornerStyle(val label: String, val factor: Float) {
    SHARP("تیز", 0.45f),
    SOFT("نرم", 1f),
    ROUND("گرد", 1.4f)
}

enum class UiDensity(val label: String, val factor: Float) {
    COMPACT("فشرده", 0.78f),
    COMFORTABLE("راحت", 1f),
    SPACIOUS("جادار", 1.2f)
}

enum class BackgroundStyle(val label: String) {
    NONE("ساده"),
    DAWN("سپیده‌دم"),
    AURORA("شفق نرم"),
    BOKEH("نورهای نرم"),
    WAVES("موج‌ها"),
    GIRIH("گره ایرانی"),
    PARTICLES("ذرات شناور")
}

enum class NavLabelMode(val label: String) {
    ALWAYS("همیشه"),
    SELECTED("فقط تب فعال"),
    NEVER("بدون برچسب")
}

@Stable
class UiPersonalization private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext
        .getSharedPreferences("ui_v5_personalization", Context.MODE_PRIVATE)

    var amoledBlack by mutableStateOf(prefs.getBoolean(K_AMOLED, false)); private set
    var animationLevel by mutableStateOf(enumOr(K_ANIM, AnimationLevel.FULL)); private set
    /** مقدار ذخیره‌شدهٔ کاربر (در سبک کلاسیک همین اعمال می‌شود). */
    var cornerStyleStored by mutableStateOf(enumOr(K_CORNER, CardCornerStyle.SOFT)); private set
    /** مقدار مؤثر: در سبک مینیمال ثابت (CardCornerStyle.SOFT)، در کلاسیک همان مقدار کاربر. */
    val cornerStyle: CardCornerStyle get() = if (UiStyleState.minimal) CardCornerStyle.SOFT else cornerStyleStored
    /** مقدار ذخیره‌شدهٔ کاربر (در سبک کلاسیک همین اعمال می‌شود). */
    var densityStored by mutableStateOf(enumOr(K_DENSITY, UiDensity.COMFORTABLE)); private set
    /** مقدار مؤثر: در سبک مینیمال ثابت (UiDensity.COMFORTABLE)، در کلاسیک همان مقدار کاربر. */
    val density: UiDensity get() = if (UiStyleState.minimal) UiDensity.COMFORTABLE else densityStored
    /** مقدار ذخیره‌شدهٔ کاربر (در سبک کلاسیک همین اعمال می‌شود). */
    var backgroundStyleStored by mutableStateOf(enumOr(K_BG, BackgroundStyle.DAWN)); private set
    /** مقدار مؤثر: در سبک مینیمال ثابت (BackgroundStyle.NONE)، در کلاسیک همان مقدار کاربر. */
    val backgroundStyle: BackgroundStyle get() = if (UiStyleState.minimal) BackgroundStyle.NONE else backgroundStyleStored
    /** مقدار ذخیره‌شدهٔ کاربر (در سبک کلاسیک همین اعمال می‌شود). */
    var navLabelModeStored by mutableStateOf(enumOr(K_NAV_LABEL, NavLabelMode.ALWAYS)); private set
    /** مقدار مؤثر: در سبک مینیمال ثابت (NavLabelMode.ALWAYS)، در کلاسیک همان مقدار کاربر. */
    val navLabelMode: NavLabelMode get() = if (UiStyleState.minimal) NavLabelMode.ALWAYS else navLabelModeStored
    var hapticsEnabled by mutableStateOf(prefs.getBoolean(K_HAPTICS, true)); private set
    /** مقدار ذخیره‌شدهٔ کاربر (در سبک کلاسیک همین اعمال می‌شود). */
    var showIllustrationsStored by mutableStateOf(prefs.getBoolean(K_ART, true)); private set
    /** مقدار مؤثر: در سبک مینیمال ثابت (false)، در کلاسیک همان مقدار کاربر. */
    val showIllustrations: Boolean get() = if (UiStyleState.minimal) false else showIllustrationsStored
    /** مقدار ذخیره‌شدهٔ کاربر (در سبک کلاسیک همین اعمال می‌شود). */
    var gradientAccentsStored by mutableStateOf(prefs.getBoolean(K_GRADIENT, true)); private set
    /** مقدار مؤثر: در سبک مینیمال ثابت (false)، در کلاسیک همان مقدار کاربر. */
    val gradientAccents: Boolean get() = if (UiStyleState.minimal) false else gradientAccentsStored
    /** مقدار ذخیره‌شدهٔ کاربر (در سبک کلاسیک همین اعمال می‌شود). */
    var floatingNavBarStored by mutableStateOf(prefs.getBoolean(K_FLOAT_NAV, true)); private set
    /** مقدار مؤثر: در سبک مینیمال ثابت (false)، در کلاسیک همان مقدار کاربر. */
    val floatingNavBar: Boolean get() = if (UiStyleState.minimal) false else floatingNavBarStored

    private inline fun <reified T : Enum<T>> enumOr(key: String, def: T): T {
        val raw = prefs.getString(key, null) ?: return def
        return enumValues<T>().firstOrNull { it.name == raw } ?: def
    }

    /** نمایش انیمیشن‌های تزئینی بی‌پایان (شناوری، چرخش، درخشش). */
    val decorativeMotion: Boolean get() = !UiStyleState.minimal && animationLevel == AnimationLevel.FULL

    /** نمایش انیمیشن‌های گذار و ورود (خاموش فقط در سطح «خاموش»). */
    val transitionMotion: Boolean get() = animationLevel != AnimationLevel.OFF

    fun updateAmoled(v: Boolean) {
        amoledBlack = v
        prefs.edit().putBoolean(K_AMOLED, v).apply()
        runCatching { com.example.widget.StudyWidgetProvider.updateAllWidgets(appContext) }
    }
    fun updateAnimationLevel(v: AnimationLevel) { animationLevel = v; prefs.edit().putString(K_ANIM, v.name).apply() }
    fun updateCornerStyle(v: CardCornerStyle) { cornerStyleStored = v; prefs.edit().putString(K_CORNER, v.name).apply() }
    fun updateDensity(v: UiDensity) { densityStored = v; prefs.edit().putString(K_DENSITY, v.name).apply() }
    fun updateBackgroundStyle(v: BackgroundStyle) { backgroundStyleStored = v; prefs.edit().putString(K_BG, v.name).apply() }
    fun updateNavLabelMode(v: NavLabelMode) { navLabelModeStored = v; prefs.edit().putString(K_NAV_LABEL, v.name).apply() }
    fun updateHaptics(v: Boolean) { hapticsEnabled = v; prefs.edit().putBoolean(K_HAPTICS, v).apply() }
    fun updateShowIllustrations(v: Boolean) { showIllustrationsStored = v; prefs.edit().putBoolean(K_ART, v).apply() }
    fun updateGradientAccents(v: Boolean) { gradientAccentsStored = v; prefs.edit().putBoolean(K_GRADIENT, v).apply() }
    fun updateFloatingNavBar(v: Boolean) { floatingNavBarStored = v; prefs.edit().putBoolean(K_FLOAT_NAV, v).apply() }

    fun resetAll() {
        prefs.edit().clear().apply()
        amoledBlack = false
        animationLevel = AnimationLevel.FULL
        cornerStyleStored = CardCornerStyle.SOFT
        densityStored = UiDensity.COMFORTABLE
        backgroundStyleStored = BackgroundStyle.DAWN
        navLabelModeStored = NavLabelMode.ALWAYS
        hapticsEnabled = true
        showIllustrationsStored = true
        gradientAccentsStored = true
        floatingNavBarStored = true
    }

    companion object {
        private const val K_AMOLED = "amoled"
        private const val K_ANIM = "animation_level"
        private const val K_CORNER = "corner_style"
        private const val K_DENSITY = "density"
        private const val K_BG = "background_style"
        private const val K_NAV_LABEL = "nav_label_mode"
        private const val K_HAPTICS = "haptics"
        private const val K_ART = "illustrations"
        private const val K_GRADIENT = "gradient_accents"
        private const val K_FLOAT_NAV = "floating_nav"

        @Volatile private var instance: UiPersonalization? = null

        fun get(context: Context): UiPersonalization =
            instance ?: synchronized(this) {
                UiStyleState.init(context)
                instance ?: UiPersonalization(context.applicationContext).also { instance = it }
            }
    }
}

/** دسترسی ساده به تنظیمات شخصی‌سازی از هر Composable. */
@Composable
fun rememberUiPrefs(): UiPersonalization = UiPersonalization.get(LocalContext.current)
