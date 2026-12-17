package com.example.ui.calm

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Density

/*
 * «ظاهر و چیدمان» (app_look_prefs_v1)
 * ----------------------------------
 * مدل ظاهر کل برنامه، رنگ (همان CalmPalette قبلی، چند رنگ تازه افزوده شد) و چیدمان (تب‌های پایین یا یک فهرست خانه).
 * فقط شیوهٔ نمایش عوض می‌شود: هیچ صفحه، در، متن، شکل یا عددی حذف یا پنهان نمی‌شود و هر در از هر مدل در دسترس است
 * (DeclutterReachabilityTest زیر همهٔ مدل‌ها اجرا می‌شود). پیش‌فرض «آرام» = دقیقاً همان ظاهر قبلی.
 * مثل «سبک خواندن» (ReadingStyleState) یک وضعیت سراسری است که با هر تغییر بی‌درنگ همه‌جا اعمال و در SharedPreferences
 * نگه داشته می‌شود (پس از بستن و باز کردن برنامه می‌ماند).
 *
 * چطور: «فشرده» و «کارت بزرگ» مقیاس dp را عوض می‌کنند (فاصله‌ها، آیکون‌ها، ارتفاع ردیف‌ها و کاشی‌ها) ولی اندازهٔ متن را
 * جبران می‌کنند، پس متن هیچ‌وقت از اندازهٔ «آرام» کوچک‌تر نمی‌شود (۱۴sp همان ۱۴sp می‌ماند). «فقط متن» کارت‌ها را بی‌زمینه
 * و بی‌قاب می‌کشد (فقط یک خط جداکنندهٔ نازک)؛ شکل‌های درس دست نمی‌خورند.
 */
enum class AppLook(val title: String, val subtitle: String) {
    CALM("آرام", "همین ظاهر فعلی؛ کارت‌های نرم با فاصلهٔ راحت"),
    COMPACT("فشرده", "فاصله‌ها کمتر، فهرست‌ها جمع‌وجورتر؛ متن همان اندازه"),
    LARGE("کارت بزرگ", "کاشی‌ها و دکمه‌های بزرگ‌تر و متن درشت‌تر برای لمس راحت"),
    TEXT_ONLY("فقط متن", "بی کارت تزئینی؛ فقط متن و خط‌های جداکنندهٔ نازک"),
    // visual-redesign: سه ظاهر تازه با رنگ‌ها، سرتیترها و هویت بخش‌های خودشان (LookSkins.kt)
    PAGE("صفحهٔ کتاب", "کاغذ کرم، تیتر درشت و خط‌های نازک؛ هر نوع بخش رنگ و نشانهٔ خودش؛ رنگ‌های خودش را دارد"),
    TILES("کاشی نرم", "کاشی‌های گرد با رنگ ملایم؛ متن درس روی برگهٔ سفید؛ رنگ‌های خودش را دارد"),
    BOLD("پررنگ و خوانا", "زمینهٔ سفید، قاب و نوار پررنگ، کنتراست بالا؛ مناسب گوشی دکمه‌ای؛ رنگ‌های خودش را دارد"),
    // looks-10: ده ظاهر مطالعه‌محور (هر کدام به یک شیوهٔ درس خواندن کمک می‌کند؛ رنگ‌های خودشان را دارند)
    PRINT("کتاب چاپی", "سیاه روی سفید مثل کتاب چاپی؛ بی رنگ، فقط کلمه‌های کلیدی رنگی"),
    SEPIA("سپیا کم‌خیره", "کاغذ کرم گرم و متن قهوه‌ای تیره؛ برای خواندن طولانی، چشم کمتر خسته می‌شود"),
    NIGHT_DIM("شب کم‌نور", "زمینهٔ خاکستری تیره (نه سیاه) و متن سفید ملایم؛ برای درس خواندن در شب"),
    LARGE_READ("درشت‌خوان", "متن درس درشت با فاصلهٔ سطر باز؛ خواندن بی‌زحمت"),
    NARROW("ستون باریک", "سطرهای کوتاه (حداکثر حدود ۶۰ حرف) در وسط؛ چشم سریع‌تر سطر را تمام می‌کند"),
    FOCUS("تمرکز", "فقط یک تکه پررنگ، بقیه کم‌رنگ؛ با لمس یا «قبلی / بعدی» جلو برو"),
    REVIEW("مرور سریع", "عنوان‌ها، کلمه‌های کلیدی و «راه حل» برجسته؛ متن عادی کم‌رنگ‌تر"),
    QUIZ("تست‌زنی", "کارت «تمرینی» و دکمهٔ «دیدن پاسخ» برجسته؛ متن جمع‌وجورتر"),
    PLAIN("بی‌حواس‌پرتی", "بی آیکون، بی رنگ، بی کارت؛ فقط متن و خط‌های نازک"),
    HIGH_CONTRAST("کنتراست بالا AAA", "سیاه و سفید با کنتراست دست‌کم ۷ به ۱؛ قاب‌های پررنگ");

    /** ضریب dp نسبت به «آرام» (پیش از سقف صفحه‌های باریک؛ [lookDensity]). */
    val dpScale: Float
        get() = when (this) {
            COMPACT -> 0.88f
            LARGE -> 1.15f
            else -> 1f
        }

    /** ضریب اندازهٔ متن نسبت به «آرام» (هیچ مدلی کمتر از ۱ نیست). */
    val textScale: Float
        get() = when (this) {
            LARGE -> 1.12f
            else -> 1f
        }

    /** ضریب فاصلهٔ درونی کارت‌ها (همان densityFactor قبلی، که تا امروز تنظیمی برایش نبود). */
    val cardPadding: Float
        get() = when (this) {
            COMPACT -> 0.8f
            LARGE -> 1.15f
            else -> 1f
        }

    companion object {
        fun fromName(name: String?): AppLook = entries.firstOrNull { it.name == name } ?: CALM
    }
}

enum class AppNavMode(val title: String, val subtitle: String) {
    TABS("تب‌های پایین", "پنج تب امروز، برنامه‌ریز، درس‌ها، تمرین و من پایین صفحه"),
    HOME_LIST("یک فهرست خانه", "بی نوار پایین؛ «امروز» فهرست بخش‌ها را دارد و هر بخش دکمهٔ «خانه»");

    companion object {
        fun fromName(name: String?): AppNavMode = entries.firstOrNull { it.name == name } ?: TABS
    }
}

object AppLookState {
    internal const val PREFS = "app_look_prefs_v1"
    internal const val KEY_LOOK = "look"
    internal const val KEY_NAV = "nav_mode"
    @Volatile private var loaded = false

    var look by mutableStateOf(AppLook.CALM)
        private set
    var navMode by mutableStateOf(AppNavMode.TABS)
        private set

    fun init(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            runCatching {
                val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                look = AppLook.fromName(p.getString(KEY_LOOK, null))
                navMode = AppNavMode.fromName(p.getString(KEY_NAV, null))
            }
            loaded = true
        }
    }

    fun updateLook(context: Context, value: AppLook) {
        init(context)
        look = value
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LOOK, value.name).apply()
        }
    }

    fun updateNavMode(context: Context, value: AppNavMode) {
        init(context)
        navMode = value
        runCatching {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_NAV, value.name).apply()
        }
    }

    /** برای تست‌ها: بار بعد دوباره از پرونده خوانده شود (مثل باز شدن دوبارهٔ برنامه). */
    internal fun resetForTest() {
        synchronized(this) {
            loaded = false
            look = AppLook.CALM
            navMode = AppNavMode.TABS
        }
    }
}

/** مدل ظاهر فعلی؛ CalmTheme فراهمش می‌کند. */
val LocalAppLook = staticCompositionLocalOf { AppLook.CALM }

/** چیدمان «یک فهرست خانه»: CalmApp تابع رفتن به هر بخش را می‌دهد تا «امروز» فهرست بخش‌ها را بکشد. */
val LocalHomeSections = staticCompositionLocalOf<((CalmTab) -> Unit)?> { null }

@Composable
@ReadOnlyComposable
fun flatLook(): Boolean = LocalAppLook.current == AppLook.TEXT_ONLY || LocalLookSkin.current?.flat == true

/** کمترین پهنای منطقی که چیدمان‌ها برایش آزموده شده‌اند (هانوفر ۵۳۰۰: ۲۴۰×۳۲۰ پیکسل ≈ ۳۲۰dp). */
const val MIN_LAYOUT_WIDTH_DP = 320f

/**
 * چگالی هر مدل. [screenWidthDp] پهنای صفحه با چگالی پایه است.
 *  • dp: ضریب مدل، ولی بزرگ‌نمایی هرگز پهنای منطقی را زیر ۳۲۰dp نمی‌برد (روی صفحهٔ ۳۲۰dp «کارت بزرگ» فقط متن را درشت می‌کند).
 *  • متن: اندازهٔ واقعی متن = (اندازهٔ «آرام») × textScale؛ کوچک شدن dp با بزرگ شدن fontScale جبران می‌شود.
 */
fun lookDensity(base: Density, look: AppLook, screenWidthDp: Float): Density {
    if (look == AppLook.CALM || look == AppLook.TEXT_ONLY) return base
    val maxUp = (screenWidthDp / MIN_LAYOUT_WIDTH_DP).coerceAtLeast(1f)
    val dp = if (look.dpScale > 1f) look.dpScale.coerceAtMost(maxUp) else look.dpScale
    val font = base.fontScale * look.textScale / dp
    return Density(density = base.density * dp, fontScale = font)
}
