package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED;

    companion object {
        /** آستانه‌های رسمی Material 3 WindowSizeClass: <600 فشرده، 600..839 متوسط، ≥840 گسترده. */
        fun fromWidth(widthDp: Int): WindowWidthClass = when {
            widthDp < 600 -> COMPACT
            widthDp < 840 -> MEDIUM
            else -> EXPANDED
        }
    }
}

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class ResponsiveDimens(
    val screenWidthDp: Int = 392,
    val screenHeightDp: Int = 800,
    val widthClass: WindowWidthClass = WindowWidthClass.COMPACT,
    val isCompactPhone: Boolean = false,
    val isExpandedScreen: Boolean = false,
    val horizontalScreenPadding: Dp = 14.dp,
    val cardInnerPadding: Dp = 14.dp,
    val cardCornerRadius: Dp = 22.dp,
    val itemVerticalSpacing: Dp = 10.dp,
    val subjectGridColumns: Int = 2
) {
    val horizontalPadding: Dp get() = horizontalScreenPadding
    val verticalSpacing: Dp get() = itemVerticalSpacing
    val gridColumns: Int get() = subjectGridColumns
    val useNavigationRail: Boolean get() = widthClass != WindowWidthClass.COMPACT
}

val LocalResponsiveDimens = staticCompositionLocalOf { ResponsiveDimens() }

/**
 * رنگ لهجهٔ پویا برای سطوح بزرگ و پررنگ برنامه (سربرگ درس، کارت مسیر،
 * کارت «ادامه مطالعه»، قاب نمودارها): وقتی داینامیک کالر روشن است، رنگ
 * لهجه از رنگ‌های سیستم (تصویر زمینهٔ گوشی) می‌آید؛ وقتی خاموش است، رنگ
 * ثابت موضوع برمی‌گردد. علت اینکه تا حالا داینامیک کالر «کار نمی‌کرد» همین
 * بود: خود colorScheme پویا بود، ولی همهٔ این سطوح بزرگ رنگ ثابت موضوع
 * یا نارنجیِ ثابت داشتند و هیچ‌وقت scheme را نمی‌خواندند.
 */
@Composable
fun resolveDynamicAccent(fallback: Color): Color {
    val controller = LocalAppThemeController.current
    return if (controller.useDynamicColor) MaterialTheme.colorScheme.primary else fallback
}

@Composable
fun MyApplicationTheme(
    themeController: AppThemeController? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val controller = themeController ?: remember { AppThemeController(context) }

    val resolvedDarkTheme = if (themeController != null) {
        controller.resolveIsDarkTheme(darkTheme)
    } else {
        darkTheme
    }

    val resolvedDynamicColor = dynamicColor || controller.useDynamicColor
    val selectedPalette = controller.selectedColorPalette

    val colorScheme = remember(resolvedDarkTheme, resolvedDynamicColor, selectedPalette, context) {
        when {
            resolvedDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (resolvedDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            // m28 (restyle «عین معلم ۲۸»): the «معلم ۲۸» scheme; the default palette is its turquoise, another palette
            // lends its primary as the accent. (CalmTheme, inside this theme, does the same for the calm palettes.)
            else -> com.example.ui.m28.m28ColorScheme(
                resolvedDarkTheme,
                if (selectedPalette == AppColorPalette.EMERALD_PERSIAN_ROYAL) null else selectedPalette.previewPrimary
            )
        }
    }

    val revision = controller.fontRevision
    val isBold = controller.isBoldTextEnabled
    val weightLevel = controller.fontWeightLevel
    val activeFontFamily = remember(controller.customFontFamily, controller.selectedFontPreset, isBold, weightLevel, revision) {
        controller.customFontFamily ?: controller.selectedFontPreset.toFontFamily(forceBold = false)
    }

    // Android 16 / 17: prefer WindowManager.currentWindowMetrics (API 30+) for exact
    // multi-window, foldable, and desktop windowing bounds, keyed on Configuration changes.
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val (screenWidth, screenHeight) = remember(configuration, density, context) {
        val bounds = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                context.getSystemService(android.view.WindowManager::class.java)?.currentWindowMetrics?.bounds
            }.getOrNull()
        } else {
            null
        }
        if (bounds != null && bounds.width() > 0 && bounds.height() > 0) {
            with(density) {
                bounds.width().toDp().value.toInt() to bounds.height().toDp().value.toInt()
            }
        } else {
            configuration.screenWidthDp to configuration.screenHeightDp
        }
    }

    val responsiveDimens = remember(screenWidth, screenHeight) {
        when {
            screenWidth < 360 -> ResponsiveDimens(
                screenWidthDp = screenWidth,
                screenHeightDp = screenHeight,
                widthClass = WindowWidthClass.COMPACT,
                isCompactPhone = true,
                isExpandedScreen = false,
                horizontalScreenPadding = 12.dp,
                cardInnerPadding = 12.dp,
                cardCornerRadius = 18.dp,
                itemVerticalSpacing = 8.dp,
                subjectGridColumns = 2
            )
            screenWidth >= 840 -> ResponsiveDimens(
                screenWidthDp = screenWidth,
                screenHeightDp = screenHeight,
                widthClass = WindowWidthClass.EXPANDED,
                isCompactPhone = false,
                isExpandedScreen = true,
                horizontalScreenPadding = 24.dp,
                cardInnerPadding = 18.dp,
                cardCornerRadius = 24.dp,
                itemVerticalSpacing = 12.dp,
                subjectGridColumns = 4
            )
            screenWidth >= 600 -> ResponsiveDimens(
                screenWidthDp = screenWidth,
                screenHeightDp = screenHeight,
                widthClass = WindowWidthClass.MEDIUM,
                isCompactPhone = false,
                isExpandedScreen = true,
                horizontalScreenPadding = 20.dp,
                cardInnerPadding = 16.dp,
                cardCornerRadius = 24.dp,
                itemVerticalSpacing = 12.dp,
                subjectGridColumns = 3
            )
            else -> ResponsiveDimens(
                screenWidthDp = screenWidth,
                screenHeightDp = screenHeight,
                widthClass = WindowWidthClass.COMPACT,
                isCompactPhone = false,
                isExpandedScreen = false,
                horizontalScreenPadding = 14.dp,
                cardInnerPadding = 14.dp,
                cardCornerRadius = 22.dp,
                itemVerticalSpacing = 10.dp,
                subjectGridColumns = 2
            )
        }
    }

    val isEnglishLang = controller.appLanguage == "en"
    val activeTextDirection = if (isEnglishLang) {
        androidx.compose.ui.text.style.TextDirection.Ltr
    } else {
        androidx.compose.ui.text.style.TextDirection.Rtl
    }

    val activeTypography = remember(
        activeFontFamily,
        controller.selectedFontPreset,
        controller.customFontPath,
        controller.fontScale,
        controller.lineSpacingScale,
        isBold,
        weightLevel,
        revision,
        activeTextDirection
    ) {
        buildAppTypography(
            bodyFontFamily = activeFontFamily,
            headlineFontFamily = activeFontFamily,
            scale = controller.fontScale,
            isBoldText = isBold,
            fontWeightLevel = weightLevel,
            lineSpacingScale = controller.lineSpacingScale,
            textDirection = activeTextDirection
        )
    }

    val layoutDir = if (isEnglishLang) {
        androidx.compose.ui.unit.LayoutDirection.Ltr
    } else {
        androidx.compose.ui.unit.LayoutDirection.Rtl
    }

    val defaultBodyWeight = when (weightLevel) {
        2 -> FontWeight.Bold
        1 -> FontWeight.Medium
        else -> FontWeight.Normal
    }

    CompositionLocalProvider(
        LocalAppThemeController provides controller,
        LocalResponsiveDimens provides responsiveDimens,
        androidx.compose.ui.platform.LocalLayoutDirection provides layoutDir
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = activeTypography,
            shapes = com.example.ui.m28.M28Shapes
        ) {
            // v78: icons only; CalmTheme (always inside in the app) publishes the colour harmony — two publishers fought for ever
            com.example.ui.m28.M28Bind(colorScheme, resolvedDarkTheme, publishHarmony = false)
            ProvideTextStyle(
                value = activeTypography.bodyMedium.copy(
                    fontFamily = activeFontFamily,
                    fontWeight = defaultBodyWeight,
                    fontSynthesis = androidx.compose.ui.text.font.FontSynthesis.None
                )
            ) {
                content()
            }
        }
    }
}
