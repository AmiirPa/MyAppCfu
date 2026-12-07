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

/** سبک گرافیکی تصاویر کتاب‌ها، درس‌ها و قاب‌ها. پیش‌فرض: «گرافیکی با جزییات». */
enum class ArtStyle(val label: String) {
    DETAILED("گرافیکی با جزییات"),
    MINIMAL("مینیمال")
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
    var cornerStyle by mutableStateOf(enumOr(K_CORNER, CardCornerStyle.SOFT)); private set
    var density by mutableStateOf(enumOr(K_DENSITY, UiDensity.COMFORTABLE)); private set
    var backgroundStyle by mutableStateOf(enumOr(K_BG, BackgroundStyle.DAWN)); private set
    var navLabelMode by mutableStateOf(enumOr(K_NAV_LABEL, NavLabelMode.ALWAYS)); private set
    var hapticsEnabled by mutableStateOf(prefs.getBoolean(K_HAPTICS, true)); private set
    var showIllustrations by mutableStateOf(prefs.getBoolean(K_ART, true)); private set
    var artStyle by mutableStateOf(enumOr(K_ART_STYLE, ArtStyle.DETAILED)); private set
    var gradientAccents by mutableStateOf(prefs.getBoolean(K_GRADIENT, true)); private set
    var floatingNavBar by mutableStateOf(prefs.getBoolean(K_FLOAT_NAV, true)); private set

    private inline fun <reified T : Enum<T>> enumOr(key: String, def: T): T {
        val raw = prefs.getString(key, null) ?: return def
        return enumValues<T>().firstOrNull { it.name == raw } ?: def
    }

    /** نمایش انیمیشن‌های تزئینی بی‌پایان (شناوری، چرخش، درخشش). */
    val decorativeMotion: Boolean get() = animationLevel == AnimationLevel.FULL

    /** نمایش انیمیشن‌های گذار و ورود (خاموش فقط در سطح «خاموش»). */
    val transitionMotion: Boolean get() = animationLevel != AnimationLevel.OFF

    fun updateAmoled(v: Boolean) {
        amoledBlack = v
        prefs.edit().putBoolean(K_AMOLED, v).apply()
        runCatching { com.example.widget.StudyWidgetProvider.updateAllWidgets(appContext) }
    }
    fun updateAnimationLevel(v: AnimationLevel) { animationLevel = v; prefs.edit().putString(K_ANIM, v.name).apply() }
    fun updateCornerStyle(v: CardCornerStyle) { cornerStyle = v; prefs.edit().putString(K_CORNER, v.name).apply() }
    fun updateDensity(v: UiDensity) { density = v; prefs.edit().putString(K_DENSITY, v.name).apply() }
    fun updateBackgroundStyle(v: BackgroundStyle) { backgroundStyle = v; prefs.edit().putString(K_BG, v.name).apply() }
    fun updateNavLabelMode(v: NavLabelMode) { navLabelMode = v; prefs.edit().putString(K_NAV_LABEL, v.name).apply() }
    fun updateHaptics(v: Boolean) { hapticsEnabled = v; prefs.edit().putBoolean(K_HAPTICS, v).apply() }
    fun updateShowIllustrations(v: Boolean) { showIllustrations = v; prefs.edit().putBoolean(K_ART, v).apply() }
    fun updateArtStyle(v: ArtStyle) { artStyle = v; prefs.edit().putString(K_ART_STYLE, v.name).apply() }
    fun updateGradientAccents(v: Boolean) { gradientAccents = v; prefs.edit().putBoolean(K_GRADIENT, v).apply() }
    fun updateFloatingNavBar(v: Boolean) { floatingNavBar = v; prefs.edit().putBoolean(K_FLOAT_NAV, v).apply() }

    fun resetAll() {
        prefs.edit().clear().apply()
        amoledBlack = false
        animationLevel = AnimationLevel.FULL
        cornerStyle = CardCornerStyle.SOFT
        density = UiDensity.COMFORTABLE
        backgroundStyle = BackgroundStyle.DAWN
        navLabelMode = NavLabelMode.ALWAYS
        hapticsEnabled = true
        showIllustrations = true
        artStyle = ArtStyle.DETAILED
        gradientAccents = true
        floatingNavBar = true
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
        private const val K_ART_STYLE = "art_style"
        private const val K_GRADIENT = "gradient_accents"
        private const val K_FLOAT_NAV = "floating_nav"

        @Volatile private var instance: UiPersonalization? = null

        fun get(context: Context): UiPersonalization =
            instance ?: synchronized(this) {
                instance ?: UiPersonalization(context.applicationContext).also { instance = it }
            }
    }
}

/** دسترسی ساده به تنظیمات شخصی‌سازی از هر Composable. */
@Composable
fun rememberUiPrefs(): UiPersonalization = UiPersonalization.get(LocalContext.current)
