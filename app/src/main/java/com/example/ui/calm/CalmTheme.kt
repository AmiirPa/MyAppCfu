package com.example.ui.calm

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.calm.ds.CalmPalette
import com.example.ui.calm.ds.amoledBlack
import com.example.ui.calm.ds.toMinimalModern
import com.example.ui.theme.LocalAppThemeController

/*
 * تم مینیمال و خوانای برنامه:
 * پله‌های تُنال واضح، خط مویی تمیز، تایپوگرافی استاندارد فارسی و بدون لایه‌های گرافیکی سنگین.
 */

val CalmSuccess: Color @Composable get() =
    if (MaterialTheme.colorScheme.background.red < 0.5f) Color(0xFF34D399) else Color(0xFF0D7A56)

val CalmShapes = calmShapes(1f)

/** m28: the «معلم ۲۸» corner scale (8 / 12 / 16 / 20, cards 18), scaled by the «گوشه‌ها» setting. */
fun calmShapes(factor: Float): Shapes = Shapes(
    extraSmall = RoundedCornerShape((8 * factor).dp),
    small = RoundedCornerShape((12 * factor).dp),
    medium = RoundedCornerShape((16 * factor).dp),
    large = RoundedCornerShape((20 * factor).dp),
    extraLarge = RoundedCornerShape((28 * factor).dp)
)

val minimalShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private val PersianLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

internal fun calmTypography(
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    fontScale: Float,
    lineSpacingScale: Float,
    fontWeightLevel: Int,
    textDirection: TextDirection = TextDirection.Rtl
): Typography {
    val uiScale = fontScale.coerceIn(0.90f, 1.06f)
    val bodyScale = fontScale.coerceIn(0.88f, 1.18f)
    val lineScale = lineSpacingScale.coerceIn(0.92f, 1.15f)
    fun s(size: Int, line: Int, w: FontWeight = FontWeight.Normal, isUiChrome: Boolean = false): TextStyle {
        val scale = if (isUiChrome) uiScale else bodyScale
        val weight = when (fontWeightLevel) {
            1 -> when (w) {
                FontWeight.Normal -> FontWeight.Medium
                else -> w
            }
            // «پررنگ» در تنظیمات: متن بدنه هم واقعاً پررنگ می‌شود تا تغییر دیده شود
            2 -> FontWeight.Bold
            else -> w
        }
        return TextStyle(
            fontFamily = fontFamily,
            fontSize = (size * scale).sp,
            lineHeight = (line * scale * lineScale).sp,
            fontWeight = weight,
            letterSpacing = 0.sp,
            lineHeightStyle = PersianLineHeightStyle,
            textDirection = textDirection
        )
    }
    return Typography(
        // m28 (restyle «عین معلم ۲۸»): the «معلم ۲۸» type scale (ui/m28/M28Theme.kt typography()); the user's font,
        // size, line spacing and weight settings still apply on top of it.
        displayLarge = s(52, 64, FontWeight.Bold, isUiChrome = true),
        displayMedium = s(44, 56, FontWeight.Bold, isUiChrome = true),
        displaySmall = s(34, 46, FontWeight.Bold, isUiChrome = true),
        headlineLarge = s(28, 40, FontWeight.Bold, isUiChrome = true),
        headlineMedium = s(25, 36, FontWeight.Bold, isUiChrome = true),
        headlineSmall = s(22, 34, FontWeight.Bold, isUiChrome = true),
        titleLarge = s(19, 30, FontWeight.Bold, isUiChrome = true),
        titleMedium = s(16, 27, FontWeight.Bold, isUiChrome = true),
        titleSmall = s(15, 24, FontWeight.Medium, isUiChrome = true),
        bodyLarge = s(16, 30),
        bodyMedium = s(14, 25),
        bodySmall = s(13, 22, isUiChrome = true),
        labelLarge = s(14, 20, FontWeight.Medium, isUiChrome = true),
        labelMedium = s(12, 18, FontWeight.Medium, isUiChrome = true),
        labelSmall = s(11, 16, FontWeight.Medium, isUiChrome = true)
    )
}

@Stable
class CalmPrefs(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE)

    var readingScale by mutableFloatStateOf(prefs.getFloat(KEY_READING_SCALE, 1f))
        private set

    var startStage by mutableStateOf(
        PathStage.entries.firstOrNull {
            it.name == (prefs.getString(KEY_START_STAGE, null)
                ?: com.example.data.local.LearningPathPreference.loadSectionName(appContext))
        } ?: PathStage.HIGH
    )
        private set

    var palette by mutableStateOf(CalmPalette.fromName(prefs.getString(KEY_PALETTE, null)))
        private set

    var startLevel by mutableStateOf(StartLevel.entries.firstOrNull { it.name == prefs.getString(KEY_START_LEVEL, null) })
        private set

    val fromZero: Boolean get() = startLevel != StartLevel.KNOWS_BASICS

    var minimalModern by mutableStateOf(prefs.getBoolean(KEY_MINIMAL_MODERN, true))
        private set

    var subjectSort by mutableStateOf(SubjectSort.fromName(prefs.getString(KEY_SUBJECT_SORT, null)))
        private set

    fun updateSubjectSort(value: SubjectSort) {
        subjectSort = value
        prefs.edit().putString(KEY_SUBJECT_SORT, value.name).apply()
    }

    fun updateMinimalModern(value: Boolean) {
        minimalModern = value
        prefs.edit().putBoolean(KEY_MINIMAL_MODERN, value).apply()
    }

    fun updatePalette(value: CalmPalette) {
        palette = value
        prefs.edit().putString(KEY_PALETTE, value.name).apply()
    }

    fun updateStartLevel(value: StartLevel) {
        startLevel = value
        prefs.edit().putString(KEY_START_LEVEL, value.name).apply()
    }

    fun updateReadingScale(value: Float) {
        readingScale = value.coerceIn(0.85f, 1.3f)
        prefs.edit().putFloat(KEY_READING_SCALE, readingScale).apply()
    }

    fun updateStartStage(stage: PathStage) {
        startStage = stage
        prefs.edit().putString(KEY_START_STAGE, stage.name).apply()
        com.example.data.local.LearningPathPreference.saveSectionName(appContext, stage.name)
    }

    private companion object {
        const val KEY_READING_SCALE = "reading_scale"
        const val KEY_START_STAGE = "start_stage"
        const val KEY_PALETTE = "calm_palette_v7"
        const val KEY_START_LEVEL = "start_level_v7"
        const val KEY_MINIMAL_MODERN = "minimal_modern_v1"
        const val KEY_SUBJECT_SORT = "subject_sort_v1"
    }
}

/**
 * the saved calm palette, read without a [CalmPrefs] (Konkur planner bridge: widgets and notification cards take the app's
 * colours). Same prefs file and key as [CalmPrefs.palette].
 */
fun storedCalmPalette(context: Context): com.example.ui.calm.ds.CalmPalette =
    com.example.ui.calm.ds.CalmPalette.fromName(
        context.applicationContext.getSharedPreferences("calm_ui_prefs", Context.MODE_PRIVATE).getString("calm_palette_v7", null)
    )

enum class StartLevel(val title: String, val subtitle: String) {
    FROM_ZERO("از صفر شروع می‌کنم", "اول پایه‌های لازم هر درس، بعد درس‌های کتاب"),
    KNOWS_BASICS("پایه‌ها را بلدم", "مستقیم از درس‌های کتاب؛ پایه‌ها هر وقت لازم شد")
}

enum class PathStage(val label: String) {
    HIGH("از دهم تا دوازدهم و کنکور")
}

val LocalCalmPrefs = staticCompositionLocalOf<CalmPrefs> { error("CalmPrefs not provided") }

@Composable
fun CalmTheme(content: @Composable () -> Unit) {
    val controller = LocalAppThemeController.current
    val dark = controller.resolveIsDarkTheme(isSystemInDarkTheme())
    val context = LocalContext.current
    val prefs = remember { CalmPrefs(context) }

    val dynamicEnabled = controller.useDynamicColor && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    val ui = com.example.ui.theme.rememberUiPrefs()
    val amoled = dark && ui.amoledBlack
    val calmPalette = prefs.palette
    // «ظاهر و چیدمان»: مدل ظاهر کل برنامه (پیش‌فرض «آرام» = همان ظاهر قبلی)
    AppLookState.init(context)
    val appLook = AppLookState.look
    val lookSkin = appLook.skin
    val colorScheme = remember(dark, dynamicEnabled, calmPalette, context, amoled, lookSkin) {
        // visual-redesign: ظاهرهای تازه رنگ‌های خودشان را دارند (انتخاب «رنگ» برای ظاهرهای قبلی می‌ماند)
        if (lookSkin != null) return@remember lookSkin.scheme(dark).let { if (amoled) it.amoledBlack() else it }
        if (dynamicEnabled) {
            val base = (if (dark) androidx.compose.material3.dynamicDarkColorScheme(context)
            else androidx.compose.material3.dynamicLightColorScheme(context)).copy(surfaceTint = Color.Transparent)
            return@remember if (amoled) base.amoledBlack() else base.toMinimalModern(dark, true)
        }
        // m28 (restyle «عین معلم ۲۸»): the «معلم ۲۸» scheme (warm neutrals tinted by one accent, contrast-checked
        // primary / secondary / tertiary). Default «مریمی» = the «معلم ۲۸» turquoise; another chosen colour becomes the accent.
        val base = com.example.ui.m28.m28ColorScheme(dark, if (calmPalette == com.example.ui.calm.ds.CalmPalette.SAGE) null else calmPalette.swatch)
        if (amoled) base.amoledBlack() else base
    }

    val layoutDirection = if (controller.appLanguage == "en") LayoutDirection.Ltr else LayoutDirection.Rtl
    val textDirection = if (layoutDirection == LayoutDirection.Ltr) TextDirection.Ltr else TextDirection.Rtl
    val fontFamily = remember(controller.customFontFamily, controller.selectedFontPreset, controller.fontRevision) {
        controller.customFontFamily ?: controller.selectedFontPreset.toFontFamily()
    }
    val typography = remember(
        fontFamily, controller.fontScale, controller.lineSpacingScale,
        controller.fontWeightLevel, textDirection
    ) {
        calmTypography(
            fontFamily = fontFamily,
            fontScale = controller.fontScale,
            lineSpacingScale = controller.lineSpacingScale,
            fontWeightLevel = controller.fontWeightLevel,
            textDirection = textDirection
        )
    }
    val baseDensity = LocalDensity.current
    val screenWidthDp = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.toFloat()
    val responsiveDensity = remember(baseDensity, appLook, screenWidthDp) {
        lookDensity(
            Density(
                density = baseDensity.density,
                fontScale = baseDensity.fontScale.coerceIn(0.85f, 1.6f)
            ),
            appLook,
            screenWidthDp
        )
    }
    val arabicFontStore = com.example.ui.calm.reading.rememberArabicFontStore()
    val arabicFontConfig = arabicFontStore.config
    // «همان فونت برنامه» (پیش‌فرض): عبارت‌های عربی همان قلم برنامه را می‌گیرند، مگر کاربر فونت عربی جدا انتخاب کند
    val arabicFontSpec = remember(arabicFontConfig, fontFamily) { arabicFontStore.spec(arabicFontConfig, fontFamily) }
    val reduceMotion = com.example.ui.calm.art.computeReduceMotion()
    val transitionsOn = ui.transitionMotion && !reduceMotion
    val densityFactorVal = if (appLook == AppLook.CALM || appLook == AppLook.TEXT_ONLY) ui.density.factor else appLook.cardPadding
    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalCalmPrefs provides prefs,
        LocalAppLook provides appLook,
        LocalLookSkin provides lookSkin,
        com.example.ui.calm.art.LocalReduceMotionOverride provides reduceMotion,
        LocalTransitionsEnabled provides transitionsOn,
        LocalHapticsEnabled provides ui.hapticsEnabled,
        LocalDensityFactor provides densityFactorVal,
        // looks-10 «شب کم‌نور»: همیشه تیره، پس متن درس رنگ‌های حالت تیره را می‌گیرد
        com.example.ui.calm.LocalReaderDark provides (if (lookSkin?.alwaysDark == true) true else com.example.ui.calm.LocalReaderDark.current),
        com.example.ui.calm.ds.LocalMinimalModern provides true,
        com.example.ui.calm.reading.LocalArabicFont provides arabicFontSpec,
        LocalDensity provides responsiveDensity,
        com.example.ui.calm.art.backgrounds.LocalAppBackground provides com.example.ui.calm.art.backgrounds.BackgroundKind.NONE
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = remember(ui.cornerStyle) { calmShapes(ui.cornerStyle.factor.coerceIn(0.85f, 1.15f)) }
        ) {
            // m28: icon set + colour harmony for the «معلم ۲۸» components (ui/m28)
            com.example.ui.m28.M28Bind(colorScheme, dark || lookSkin?.alwaysDark == true)
            ProvideTextStyle(typography.bodyMedium) { content() }
        }
    }
}
