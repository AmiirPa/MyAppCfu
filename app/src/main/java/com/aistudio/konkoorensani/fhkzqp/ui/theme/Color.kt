package com.aistudio.konkoorensani.fhkzqp.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Natural Academic & AMOLED-Calibrated Study Design System Tokens
val StudyBackground = Color(0xFFF7F7F5)
val StudySurface = Color(0xFFFFFFFF)
val StudyPrimary = Color(0xFF2B4C6F)
val StudySecondary = Color(0xFF567189)
val StudyText = Color(0xFF1C2430)
val StudyMuted = Color(0xFF6E7A8A)
val StudyBorder = Color(0xFFE4E7EC)
val StudySuccess = Color(0xFF2E6F5E)

// Default Natural Light Tokens
val PrimaryLight = Color(0xFF1F5E55)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFDCECE8)
val OnPrimaryContainerLight = Color(0xFF0D2E29)

val SecondaryLight = Color(0xFF7A5C2E)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFF4E8D1)
val OnSecondaryContainerLight = Color(0xFF2D200B)

val TertiaryLight = Color(0xFF3E5A78)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFDCE7F3)
val OnTertiaryContainerLight = Color(0xFF13263B)

val BackgroundLight = Color(0xFFF8F8F6)
val OnBackgroundLight = Color(0xFF1B2026)
val SurfaceLight = Color(0xFFFFFFFF)
val OnSurfaceLight = Color(0xFF1B2026)
val SurfaceVariantLight = Color(0xFFEDEFF2)
val OnSurfaceVariantLight = Color(0xFF4F5966)

// Default Natural AMOLED Dark Tokens (Zero muddy green/purple cast)
val PrimaryDark = Color(0xFF72B5A8)
val OnPrimaryDark = Color(0xFF072923)
val PrimaryContainerDark = Color(0xFF143832)
val OnPrimaryContainerDark = Color(0xFFD4ECE7)

val SecondaryDark = Color(0xFFD4B27A)
val OnSecondaryDark = Color(0xFF2E2109)
val SecondaryContainerDark = Color(0xFF3A2C14)
val OnSecondaryContainerDark = Color(0xFFF3E4CA)

val TertiaryDark = Color(0xFF8DB0D4)
val OnTertiaryDark = Color(0xFF10253A)
val TertiaryContainerDark = Color(0xFF1D344D)
val OnTertiaryContainerDark = Color(0xFFDCE8F5)

val BackgroundDark = Color(0xFF05070A)
val OnBackgroundDark = Color(0xFFE6EAF0)
val SurfaceDark = Color(0xFF0C1015)
val OnSurfaceDark = Color(0xFFE6EAF0)
val SurfaceVariantDark = Color(0xFF171D26)
val OnSurfaceVariantDark = Color(0xFFA0AAB8)

// Subject Accent Colors (Desaturated, natural mineral tones for eye comfort)
val SubjectMathColor = Color(0xFF3A5A8C)       // Natural Slate Navy
val SubjectFonoonColor = Color(0xFF8C4356)     // Muted Pomegranate Rose
val SubjectAroozColor = Color(0xFF2E6F5E)      // Natural Jade Sage
val SubjectArabicColor = Color(0xFF266867)     // Deep Mineral Teal
val SubjectEnglishColor = Color(0xFF4A6B82)    // Muted Steel Blue
val SubjectPhilosophyColor = Color(0xFF8A6236) // Warm Ochre Bronze
val SubjectFarhangianColor = Color(0xFF2D6A54) // Natural Pine Emerald

/**
 * Helper to build a complete, natural Light ColorScheme with all M3 surface container roles
 * so no default purple/pink tint ever bleeds into cards or dialogs.
 */
private fun naturalLightScheme(
    primary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    secondaryContainer: Color,
    onSecondaryContainer: Color,
    tertiary: Color,
    tertiaryContainer: Color,
    onTertiaryContainer: Color,
    background: Color = Color(0xFFF8F8F6),
    surface: Color = Color(0xFFFFFFFF),
    surfaceContainerLow: Color = Color(0xFFF4F5F7),
    surfaceContainer: Color = Color(0xFFEEF0F3),
    surfaceContainerHigh: Color = Color(0xFFE7EAEE),
    surfaceContainerHighest: Color = Color(0xFFE0E4E9),
    onSurface: Color = Color(0xFF1A2028),
    onSurfaceVariant: Color = Color(0xFF4E5865),
    outline: Color = Color(0xFF7C8694),
    outlineVariant: Color = Color(0xFFD5DAE1)
): ColorScheme = lightColorScheme(
    primary = primary,
    onPrimary = Color.White,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = Color.White,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = Color.White,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    background = background,
    onBackground = onSurface,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceContainerHigh,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    surfaceContainerLowest = surface,
    surfaceContainerLow = surfaceContainerLow,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest
)

/**
 * Helper to build an AMOLED-calibrated Dark ColorScheme.
 * Uses true/deep neutral carbon backgrounds (#040608 / #0A0D12) instead of muddy colored backgrounds,
 * and desaturated pastel-mineral accents that prevent OLED color blooming and eye strain.
 */
private fun amoledNaturalDarkScheme(
    primary: Color,
    onPrimary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    secondary: Color,
    onSecondary: Color,
    secondaryContainer: Color,
    onSecondaryContainer: Color,
    tertiary: Color,
    onTertiary: Color,
    tertiaryContainer: Color,
    onTertiaryContainer: Color,
    background: Color = Color(0xFF040608),
    surface: Color = Color(0xFF0A0D12),
    surfaceContainerLowest: Color = Color(0xFF000000),
    surfaceContainerLow: Color = Color(0xFF090C11),
    surfaceContainer: Color = Color(0xFF0E131A),
    surfaceContainerHigh: Color = Color(0xFF141A23),
    surfaceContainerHighest: Color = Color(0xFF1B222D),
    onSurface: Color = Color(0xFFE8ECF2),
    onSurfaceVariant: Color = Color(0xFFA2ADBD),
    outline: Color = Color(0xFF5D6776),
    outlineVariant: Color = Color(0xFF222A35)
): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    background = background,
    onBackground = onSurface,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceContainerHigh,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    surfaceContainerLowest = surfaceContainerLowest,
    surfaceContainerLow = surfaceContainerLow,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest
)

/**
 * Material 3 Color Palettes calibrated for AMOLED displays and natural human vision.
 */
enum class AppColorPalette(
    val persianTitle: String,
    val englishTitle: String,
    val persianSubtitle: String,
    val previewPrimary: Color,
    val previewSecondary: Color,
    val previewTertiary: Color,
    val isFeatured: Boolean = false
) {
    CALM_TEAL_MODERN(
        persianTitle = "تیل مدرن و بنفش ملایم (طراحی جدید)",
        englishTitle = "Modern Teal & Soft Violet",
        persianSubtitle = "پالت غنی و آرامش‌بخش تیل مدرن با مکمل بنفش ملایم، کارت‌های نرم و خوانایی بالا",
        previewPrimary = Color(0xFF0D9488),
        previewSecondary = Color(0xFF475569),
        previewTertiary = Color(0xFF7C3AED),
        isFeatured = true
    ),
    EMERALD_PERSIAN_ROYAL(
        persianTitle = "یشمی طبیعی و طلایی مات (بهینه AMOLED)",
        englishTitle = "Natural Jade & Matte Gold (AMOLED)",
        persianSubtitle = "پس‌زمینه مشکی خالص بدون هاله رنگی با سبز یشمی ملایم و طلایی طبیعی؛ ضد خستگی چشم",
        previewPrimary = Color(0xFF68B0A0),
        previewSecondary = Color(0xFFD2AF72),
        previewTertiary = Color(0xFF86A8CC),
        isFeatured = true
    ),
    PIXEL_EXPRESSIVE_17(
        persianTitle = "سرمه‌ای آکادمیک و سنگی (استاندارد مطالعه)",
        englishTitle = "Academic Slate & Stone",
        persianSubtitle = "سرمه‌ای مات و خاکستری خنثی مشابه کتاب‌های مرجع دانشگاهی و اسپاتیفای",
        previewPrimary = Color(0xFF345680),
        previewSecondary = Color(0xFF607B96),
        previewTertiary = Color(0xFF3B7A67),
        isFeatured = false
    ),
    TURQUOISE_GOLD(
        persianTitle = "فیروزه‌ای معدنی و کهربای گرم",
        englishTitle = "Mineral Turquoise & Warm Amber",
        persianSubtitle = "فیروزه‌ای اصیل ایرانی با اشباع کنترل‌شده و کنتراست طبیعی روی پنل‌های OLED",
        previewPrimary = Color(0xFF2A6F82),
        previewSecondary = Color(0xFFC28438),
        previewTertiary = Color(0xFF38785B),
        isFeatured = true
    ),
    PSYCHOLOGICAL_SAGE(
        persianTitle = "سبز مریم‌گلی و زیتونی آرامش‌بخش",
        englishTitle = "Organic Sage & Olive",
        persianSubtitle = "طیف سبز برگ زیتون و مریم‌گلی طبیعی برای تمرکز طولانی‌مدت بدون زنندگی رنگ",
        previewPrimary = Color(0xFF3E7058),
        previewSecondary = Color(0xFFA8763E),
        previewTertiary = Color(0xFF3A7873),
        isFeatured = true
    ),
    FARHANGIAN_CRIMSON_GOLD(
        persianTitle = "عنابی مات و بژ کلاسیک فرهنگیان",
        englishTitle = "Muted Crimson & Warm Sand",
        persianSubtitle = "عنابی سنگین و غیرجیغ همراه با طلایی شنی و سطح تاریک خنثی",
        previewPrimary = Color(0xFF8E354A),
        previewSecondary = Color(0xFFC48B3F),
        previewTertiary = Color(0xFF35735C),
        isFeatured = true
    ),
    KETABRAH_FIDIBO_PAPER(
        persianTitle = "کاغذ کاهی طبیعی (سبک کتاب‌خوان)",
        englishTitle = "Natural Warm Paper (Sepia)",
        persianSubtitle = "کرم کاغذی طبیعی در روز و قهوه‌ای زغالی گرم در شب؛ بدون نور آبی مزاحم",
        previewPrimary = Color(0xFF784B2A),
        previewSecondary = Color(0xFFB37B38),
        previewTertiary = Color(0xFF3B6E57),
        isFeatured = false
    ),
    EMERALD_SPRING(
        persianTitle = "سبز سرو و تراکوتای گرم",
        englishTitle = "Cypress Green & Terracotta",
        persianSubtitle = "ترکیب طبیعی سبز سرو و آجری ملایم با پس‌زمینه کاملاً متعادل",
        previewPrimary = Color(0xFF2D7A5E),
        previewSecondary = Color(0xFFC4683B),
        previewTertiary = Color(0xFF36749D),
        isFeatured = false
    ),
    ROYAL_VIOLET(
        persianTitle = "اسطوخودوسی مات و رز خاکی",
        englishTitle = "Muted Lavender & Dusty Rose",
        persianSubtitle = "بنفش اسطوخودوسی ملایم بدون درخشش نئونی روی صفحه‌نمایش AMOLED",
        previewPrimary = Color(0xFF66529E),
        previewSecondary = Color(0xFFA84C70),
        previewTertiary = Color(0xFF347870),
        isFeatured = false
    ),
    CORAL_SUNRISE(
        persianTitle = "اناری مات و طلایی شنی",
        englishTitle = "Pomegranate & Warm Ochre",
        persianSubtitle = "قرمز اناری گرم و کنترل‌شده برای تفکیک آرام تیترها و نکات",
        previewPrimary = Color(0xFFA63A50),
        previewSecondary = Color(0xFFC28232),
        previewTertiary = Color(0xFF3B649E),
        isFeatured = false
    ),
    OCEAN_SAPPHIRE(
        persianTitle = "لاجوردی عمیق و آبی اقیانوسی مات",
        englishTitle = "Deep Sapphire & Nordic Blue",
        persianSubtitle = "آبی نوردیک آرام و خوانا برای مطالعه شبانه بدون خستگی شبکیه",
        previewPrimary = Color(0xFF325D9E),
        previewSecondary = Color(0xFF2D7A8F),
        previewTertiary = Color(0xFF6B539E),
        isFeatured = false
    ),
    NIGHT_CYBERPUNK_NEON(
        persianTitle = "مشکی خالص AMOLED و فیروزه‌ای ملایم",
        englishTitle = "True Pitch AMOLED & Soft Cyan",
        persianSubtitle = "خاموشی کامل پیکسل‌های پس‌زمینه (#000000) برای ذخیره باتری و کنتراست نرم",
        previewPrimary = Color(0xFF4CA6B8),
        previewSecondary = Color(0xFF8C74BA),
        previewTertiary = Color(0xFF489E7A),
        isFeatured = false
    ),
    COFFEE_CARAMEL_WARM(
        persianTitle = "اسپرسو و کارامل طبیعی",
        englishTitle = "Natural Espresso & Caramel",
        persianSubtitle = "طیف قهوه‌ای برشته و کارامل مات برای علاقه‌مندان به رنگ‌های گرم و خاکی",
        previewPrimary = Color(0xFF6E4223),
        previewSecondary = Color(0xFFB57632),
        previewTertiary = Color(0xFF527336),
        isFeatured = false
    ),
    FOREST_PINE_MINT(
        persianTitle = "سبز جنگلی مات و نعنایی طبیعی",
        englishTitle = "Forest Pine & Soft Mint",
        persianSubtitle = "سبز کاج عمیق با کنتراست استاندارد و آرامش‌بخش برای چشم",
        previewPrimary = Color(0xFF2D6E46),
        previewSecondary = Color(0xFF2C7A73),
        previewTertiary = Color(0xFF346E99),
        isFeatured = false
    ),
    SUNSET_PEACH_LAVENDER(
        persianTitle = "رز خاکی و بنفش سنگی",
        englishTitle = "Dusty Rose & Slate Violet",
        persianSubtitle = "ترکیب ملایم و طبیعی رز مات و بنفش خاکستری بدون اشباع مصنوعی",
        previewPrimary = Color(0xFFA33E58),
        previewSecondary = Color(0xFF6A4E9E),
        previewTertiary = Color(0xFFB86339),
        isFeatured = false
    ),
    ROSE_GOLD_VELVET(
        persianTitle = "رزگلد مات و برنز کلاسیک",
        englishTitle = "Matte Rose Gold & Bronze",
        persianSubtitle = "ترکیب شیک رزگلد خاکی و برنز برای محیط مطالعه آرام",
        previewPrimary = Color(0xFF7D3248),
        previewSecondary = Color(0xFFA64B73),
        previewTertiary = Color(0xFF9E6B30),
        isFeatured = false
    );

    companion object {
        val featuredPalettes: List<AppColorPalette>
            get() = entries.filter { it.isFeatured }
    }

    fun toLightColorScheme(): ColorScheme = when (this) {
        CALM_TEAL_MODERN -> naturalLightScheme(
            primary = Color(0xFF0D9488),
            primaryContainer = Color(0xFFCCFBF1),
            onPrimaryContainer = Color(0xFF134E4A),
            secondary = Color(0xFF475569),
            secondaryContainer = Color(0xFFF1F5F9),
            onSecondaryContainer = Color(0xFF0F172A),
            tertiary = Color(0xFF7C3AED),
            tertiaryContainer = Color(0xFFEDE9FE),
            onTertiaryContainer = Color(0xFF4C1D95),
            background = Color(0xFFF8FAFC),
            surface = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF8FAFC),
            surfaceContainer = Color(0xFFF1F5F9),
            surfaceContainerHigh = Color(0xFFE2E8F0),
            surfaceContainerHighest = Color(0xFFCBD5E1),
            onSurface = Color(0xFF0F172A),
            onSurfaceVariant = Color(0xFF64748B),
            outline = Color(0xFFE2E8F0),
            outlineVariant = Color(0xFFE2E8F0)
        )
        EMERALD_PERSIAN_ROYAL -> naturalLightScheme(
            primary = Color(0xFF1F5E55),
            primaryContainer = Color(0xFFDCECE8),
            onPrimaryContainer = Color(0xFF0B2925),
            secondary = Color(0xFF7A5C2E),
            secondaryContainer = Color(0xFFF3E7D3),
            onSecondaryContainer = Color(0xFF2B1E08),
            tertiary = Color(0xFF3D5A78),
            tertiaryContainer = Color(0xFFDDE7F2),
            onTertiaryContainer = Color(0xFF132538),
            background = Color(0xFFF7F7F4),
            surface = Color(0xFFFCFCFA),
            surfaceContainerLow = Color(0xFFF2F2EE),
            surfaceContainer = Color(0xFFECECE7),
            surfaceContainerHigh = Color(0xFFE5E5DF),
            surfaceContainerHighest = Color(0xFFDDDDD6)
        )
        PIXEL_EXPRESSIVE_17 -> naturalLightScheme(
            primary = StudyPrimary,
            primaryContainer = Color(0xFFE1E8F2),
            onPrimaryContainer = Color(0xFF13263B),
            secondary = StudySecondary,
            secondaryContainer = Color(0xFFE6EDF5),
            onSecondaryContainer = Color(0xFF1C2E42),
            tertiary = StudySuccess,
            tertiaryContainer = Color(0xFFDCEEE9),
            onTertiaryContainer = Color(0xFF0E3026),
            background = StudyBackground,
            surface = StudySurface
        )
        PSYCHOLOGICAL_SAGE -> naturalLightScheme(
            primary = Color(0xFF2D5E48),
            primaryContainer = Color(0xFFDCEBE3),
            onPrimaryContainer = Color(0xFF0D2B1E),
            secondary = Color(0xFF8A5E2B),
            secondaryContainer = Color(0xFFF5E9D6),
            onSecondaryContainer = Color(0xFF301E08),
            tertiary = Color(0xFF2B6661),
            tertiaryContainer = Color(0xFFD9ECEA),
            onTertiaryContainer = Color(0xFF0B2927),
            background = Color(0xFFF6F8F6),
            surface = Color(0xFFFFFFFF)
        )
        TURQUOISE_GOLD -> naturalLightScheme(
            primary = Color(0xFF1E5D70),
            primaryContainer = Color(0xFFD9EBF0),
            onPrimaryContainer = Color(0xFF092630),
            secondary = Color(0xFF966424),
            secondaryContainer = Color(0xFFF6E8D5),
            onSecondaryContainer = Color(0xFF332006),
            tertiary = Color(0xFF2B694E),
            tertiaryContainer = Color(0xFFDCEEE5),
            onTertiaryContainer = Color(0xFF0C2B1E)
        )
        EMERALD_SPRING -> naturalLightScheme(
            primary = Color(0xFF23664E),
            primaryContainer = Color(0xFFD9EDE5),
            onPrimaryContainer = Color(0xFF0A291E),
            secondary = Color(0xFF9E4F2A),
            secondaryContainer = Color(0xFFF7E4DA),
            onSecondaryContainer = Color(0xFF361708),
            tertiary = Color(0xFF285F85),
            tertiaryContainer = Color(0xFFDCEAF5),
            onTertiaryContainer = Color(0xFF0B2538)
        )
        ROYAL_VIOLET -> naturalLightScheme(
            primary = Color(0xFF534187),
            primaryContainer = Color(0xFFE7E2F5),
            onPrimaryContainer = Color(0xFF1F143B),
            secondary = Color(0xFF8C3B5B),
            secondaryContainer = Color(0xFFF5E1E9),
            onSecondaryContainer = Color(0xFF361020),
            tertiary = Color(0xFF2B6962),
            tertiaryContainer = Color(0xFFD9ECEA),
            onTertiaryContainer = Color(0xFF0B2926)
        )
        CORAL_SUNRISE -> naturalLightScheme(
            primary = Color(0xFF8C2F43),
            primaryContainer = Color(0xFFF5DFE3),
            onPrimaryContainer = Color(0xFF380C16),
            secondary = Color(0xFF946222),
            secondaryContainer = Color(0xFFF5E8D5),
            onSecondaryContainer = Color(0xFF331F06),
            tertiary = Color(0xFF2F5487),
            tertiaryContainer = Color(0xFFDDE6F5),
            onTertiaryContainer = Color(0xFF10223B)
        )
        OCEAN_SAPPHIRE -> naturalLightScheme(
            primary = Color(0xFF264B82),
            primaryContainer = Color(0xFFDCE6F5),
            onPrimaryContainer = Color(0xFF0E203B),
            secondary = Color(0xFF246475),
            secondaryContainer = Color(0xFFD9ECF0),
            onSecondaryContainer = Color(0xFF0A262E),
            tertiary = Color(0xFF584387),
            tertiaryContainer = Color(0xFFE8E2F5),
            onTertiaryContainer = Color(0xFF21153B)
        )
        FARHANGIAN_CRIMSON_GOLD -> naturalLightScheme(
            primary = Color(0xFF7D283B),
            primaryContainer = Color(0xFFF4E1E5),
            onPrimaryContainer = Color(0xFF330A14),
            secondary = Color(0xFF8F6224),
            secondaryContainer = Color(0xFFF5E8D6),
            onSecondaryContainer = Color(0xFF301F07),
            tertiary = Color(0xFF26634E),
            tertiaryContainer = Color(0xFFDCEEE7),
            onTertiaryContainer = Color(0xFF0A291E)
        )
        NIGHT_CYBERPUNK_NEON -> naturalLightScheme(
            primary = Color(0xFF236675),
            primaryContainer = Color(0xFFD9ECF0),
            onPrimaryContainer = Color(0xFF09272E),
            secondary = Color(0xFF61478A),
            secondaryContainer = Color(0xFFE9E2F5),
            onSecondaryContainer = Color(0xFF23153B),
            tertiary = Color(0xFF286650),
            tertiaryContainer = Color(0xFFDCEEE7),
            onTertiaryContainer = Color(0xFF0A291E)
        )
        COFFEE_CARAMEL_WARM -> naturalLightScheme(
            primary = Color(0xFF633B1E),
            primaryContainer = Color(0xFFF2E4D8),
            onPrimaryContainer = Color(0xFF291507),
            secondary = Color(0xFF8C5A24),
            secondaryContainer = Color(0xFFF5E6D5),
            onSecondaryContainer = Color(0xFF301C06),
            tertiary = Color(0xFF42612B),
            tertiaryContainer = Color(0xFFE2EDD8),
            onTertiaryContainer = Color(0xFF16260B),
            background = Color(0xFFFAF8F5),
            surface = Color(0xFFFFFFFF)
        )
        FOREST_PINE_MINT -> naturalLightScheme(
            primary = Color(0xFF255E3B),
            primaryContainer = Color(0xFFDCECE1),
            onPrimaryContainer = Color(0xFF0B2616),
            secondary = Color(0xFF24635E),
            secondaryContainer = Color(0xFFD9ECEA),
            onSecondaryContainer = Color(0xFF092624),
            tertiary = Color(0xFF295A80),
            tertiaryContainer = Color(0xFFDCE8F2),
            onTertiaryContainer = Color(0xFF0C2336)
        )
        SUNSET_PEACH_LAVENDER -> naturalLightScheme(
            primary = Color(0xFF8A3248),
            primaryContainer = Color(0xFFF5E1E6),
            onPrimaryContainer = Color(0xFF360D18),
            secondary = Color(0xFF594187),
            secondaryContainer = Color(0xFFE8E2F5),
            onSecondaryContainer = Color(0xFF21143B),
            tertiary = Color(0xFF964F2A),
            tertiaryContainer = Color(0xFFF5E3D8),
            onTertiaryContainer = Color(0xFF331809)
        )
        ROSE_GOLD_VELVET -> naturalLightScheme(
            primary = Color(0xFF70293D),
            primaryContainer = Color(0xFFF2DFE5),
            onPrimaryContainer = Color(0xFF2E0B15),
            secondary = Color(0xFF873B5E),
            secondaryContainer = Color(0xFFF5E1EA),
            onSecondaryContainer = Color(0xFF331020),
            tertiary = Color(0xFF875B24),
            tertiaryContainer = Color(0xFFF5E8D6),
            onTertiaryContainer = Color(0xFF2E1D07)
        )
        KETABRAH_FIDIBO_PAPER -> naturalLightScheme(
            primary = Color(0xFF6B3E23),
            primaryContainer = Color(0xFFEDE0CE),
            onPrimaryContainer = Color(0xFF2B1608),
            secondary = Color(0xFF8F6128),
            secondaryContainer = Color(0xFFF0E3CE),
            onSecondaryContainer = Color(0xFF301E08),
            tertiary = Color(0xFF2E5E48),
            tertiaryContainer = Color(0xFFD9E8DF),
            onTertiaryContainer = Color(0xFF0E291C),
            background = Color(0xFFF5EFE4),
            surface = Color(0xFFFAF5EC),
            surfaceContainerLow = Color(0xFFF3ECE0),
            surfaceContainer = Color(0xFFEDE4D5),
            surfaceContainerHigh = Color(0xFFE6DCCB),
            surfaceContainerHighest = Color(0xFFDED3C0),
            onSurface = Color(0xFF26201B),
            onSurfaceVariant = Color(0xFF52473E),
            outline = Color(0xFF85776B),
            outlineVariant = Color(0xFFD6C9B8)
        )
    }

    fun toDarkColorScheme(): ColorScheme = when (this) {
        CALM_TEAL_MODERN -> amoledNaturalDarkScheme(
            primary = Color(0xFF2DD4BF),
            onPrimary = Color(0xFF042F2E),
            primaryContainer = Color(0xFF134E4A),
            onPrimaryContainer = Color(0xFFCCFBF1),
            secondary = Color(0xFF94A3B8),
            onSecondary = Color(0xFF0F172A),
            secondaryContainer = Color(0xFF1E293B),
            onSecondaryContainer = Color(0xFFE2E8F0),
            tertiary = Color(0xFFC4B5FD),
            onTertiary = Color(0xFF2E1065),
            tertiaryContainer = Color(0xFF4C1D95),
            onTertiaryContainer = Color(0xFFEDE9FE),
            background = Color(0xFF0B1120),
            surface = Color(0xFF111827),
            surfaceContainerLowest = Color(0xFF060A14),
            surfaceContainerLow = Color(0xFF0E1525),
            surfaceContainer = Color(0xFF151E30),
            surfaceContainerHigh = Color(0xFF1E293B),
            surfaceContainerHighest = Color(0xFF263348),
            onSurface = Color(0xFFF1F5F9),
            onSurfaceVariant = Color(0xFF94A3B8),
            outline = Color(0xFF334155),
            outlineVariant = Color(0xFF1E293B)
        )
        EMERALD_PERSIAN_ROYAL -> amoledNaturalDarkScheme(
            primary = Color(0xFF72B5A8),
            onPrimary = Color(0xFF072923),
            primaryContainer = Color(0xFF143832),
            onPrimaryContainer = Color(0xFFD4ECE7),
            secondary = Color(0xFFD4B27A),
            onSecondary = Color(0xFF2E2109),
            secondaryContainer = Color(0xFF382B15),
            onSecondaryContainer = Color(0xFFF2E4CC),
            tertiary = Color(0xFF8DB0D4),
            onTertiary = Color(0xFF10253A),
            tertiaryContainer = Color(0xFF1C334B),
            onTertiaryContainer = Color(0xFFDCE8F5),
            background = Color(0xFF030507),
            surface = Color(0xFF0A0D12),
            surfaceContainerLowest = Color(0xFF000000),
            surfaceContainerLow = Color(0xFF080B0F),
            surfaceContainer = Color(0xFF0E1218),
            surfaceContainerHigh = Color(0xFF141921),
            surfaceContainerHighest = Color(0xFF1B212B)
        )
        PIXEL_EXPRESSIVE_17 -> amoledNaturalDarkScheme(
            primary = Color(0xFF8EB2DE),
            onPrimary = Color(0xFF0D2440),
            primaryContainer = Color(0xFF1B3659),
            onPrimaryContainer = Color(0xFFD9E7F7),
            secondary = Color(0xFF88B4CF),
            onSecondary = Color(0xFF0E2636),
            secondaryContainer = Color(0xFF1C394D),
            onSecondaryContainer = Color(0xFFD7EBF7),
            tertiary = Color(0xFF78BA9E),
            onTertiary = Color(0xFF0A291D),
            tertiaryContainer = Color(0xFF173D2E),
            onTertiaryContainer = Color(0xFFD4EFE3),
            background = Color(0xFF040609),
            surface = Color(0xFF0B0E14)
        )
        PSYCHOLOGICAL_SAGE -> amoledNaturalDarkScheme(
            primary = Color(0xFF7BB89E),
            onPrimary = Color(0xFF0A291C),
            primaryContainer = Color(0xFF183D2D),
            onPrimaryContainer = Color(0xFFD6EFE4),
            secondary = Color(0xFFD1AE7E),
            onSecondary = Color(0xFF2B1D0A),
            secondaryContainer = Color(0xFF3B2B16),
            onSecondaryContainer = Color(0xFFF2E3CE),
            tertiary = Color(0xFF7CB8B2),
            onTertiary = Color(0xFF092926),
            tertiaryContainer = Color(0xFF173D39),
            onTertiaryContainer = Color(0xFFD6EFEC)
        )
        TURQUOISE_GOLD -> amoledNaturalDarkScheme(
            primary = Color(0xFF76B6C9),
            onPrimary = Color(0xFF082730),
            primaryContainer = Color(0xFF163B47),
            onPrimaryContainer = Color(0xFFD5EDF5),
            secondary = Color(0xFFD6AC72),
            onSecondary = Color(0xFF2E1E08),
            secondaryContainer = Color(0xFF3D2A12),
            onSecondaryContainer = Color(0xFFF5E3CA),
            tertiary = Color(0xFF7AB89C),
            onTertiary = Color(0xFF0A291C),
            tertiaryContainer = Color(0xFF183D2D),
            onTertiaryContainer = Color(0xFFD6EFE3)
        )
        EMERALD_SPRING -> amoledNaturalDarkScheme(
            primary = Color(0xFF76BA9E),
            onPrimary = Color(0xFF09291C),
            primaryContainer = Color(0xFF163D2E),
            onPrimaryContainer = Color(0xFFD5EFE4),
            secondary = Color(0xFFD99B78),
            onSecondary = Color(0xFF331608),
            secondaryContainer = Color(0xFF472312),
            onSecondaryContainer = Color(0xFFF7DFD2),
            tertiary = Color(0xFF82B2D4),
            onTertiary = Color(0xFF0C2538),
            tertiaryContainer = Color(0xFF1A3852),
            onTertiaryContainer = Color(0xFFD8E9F7)
        )
        ROYAL_VIOLET -> amoledNaturalDarkScheme(
            primary = Color(0xFFAFA2DB),
            onPrimary = Color(0xFF1F163B),
            primaryContainer = Color(0xFF312454),
            onPrimaryContainer = Color(0xFFE8E2F7),
            secondary = Color(0xFFD492AC),
            onSecondary = Color(0xFF331120),
            secondaryContainer = Color(0xFF4A1D30),
            onSecondaryContainer = Color(0xFFF5DCE6),
            tertiary = Color(0xFF78B8B0),
            onTertiary = Color(0xFF092925),
            tertiaryContainer = Color(0xFF173D38),
            onTertiaryContainer = Color(0xFFD6EFEC)
        )
        CORAL_SUNRISE -> amoledNaturalDarkScheme(
            primary = Color(0xFFD991A0),
            onPrimary = Color(0xFF360E17),
            primaryContainer = Color(0xFF4F1B27),
            onPrimaryContainer = Color(0xFFF7DCE2),
            secondary = Color(0xFFD6AE74),
            onSecondary = Color(0xFF2E1E08),
            secondaryContainer = Color(0xFF402C12),
            onSecondaryContainer = Color(0xFFF5E4CC),
            tertiary = Color(0xFF8CAED6),
            onTertiary = Color(0xFF10233B),
            tertiaryContainer = Color(0xFF1E3654),
            onTertiaryContainer = Color(0xFFDCE8F7)
        )
        OCEAN_SAPPHIRE -> amoledNaturalDarkScheme(
            primary = Color(0xFF8AB0DE),
            onPrimary = Color(0xFF0E233D),
            primaryContainer = Color(0xFF1C3759),
            onPrimaryContainer = Color(0xFFD9E7F7),
            secondary = Color(0xFF7AB8C9),
            onSecondary = Color(0xFF092730),
            secondaryContainer = Color(0xFF173B47),
            onSecondaryContainer = Color(0xFFD6EEF5),
            tertiary = Color(0xFFB0A0D9),
            onTertiary = Color(0xFF20163B),
            tertiaryContainer = Color(0xFF322454),
            onTertiaryContainer = Color(0xFFE8E2F7)
        )
        FARHANGIAN_CRIMSON_GOLD -> amoledNaturalDarkScheme(
            primary = Color(0xFFD68D9E),
            onPrimary = Color(0xFF360D17),
            primaryContainer = Color(0xFF4D1A26),
            onPrimaryContainer = Color(0xFFF5DCE2),
            secondary = Color(0xFFD6B076),
            onSecondary = Color(0xFF2E1E08),
            secondaryContainer = Color(0xFF402C12),
            onSecondaryContainer = Color(0xFFF5E5CC),
            tertiary = Color(0xFF78BA9E),
            onTertiary = Color(0xFF0A291C),
            tertiaryContainer = Color(0xFF173D2E),
            onTertiaryContainer = Color(0xFFD6EFE4)
        )
        NIGHT_CYBERPUNK_NEON -> amoledNaturalDarkScheme(
            primary = Color(0xFF76B8C9),
            onPrimary = Color(0xFF082730),
            primaryContainer = Color(0xFF143A45),
            onPrimaryContainer = Color(0xFFD4EEF5),
            secondary = Color(0xFFB29CD9),
            onSecondary = Color(0xFF211538),
            secondaryContainer = Color(0xFF332252),
            onSecondaryContainer = Color(0xFFE9E0F7),
            tertiary = Color(0xFF76BA9E),
            onTertiary = Color(0xFF09291C),
            tertiaryContainer = Color(0xFF163D2D),
            onTertiaryContainer = Color(0xFFD5EFE4),
            background = Color(0xFF000000),
            surface = Color(0xFF070A0E),
            surfaceContainerLowest = Color(0xFF000000),
            surfaceContainerLow = Color(0xFF06090D),
            surfaceContainer = Color(0xFF0B0F16),
            surfaceContainerHigh = Color(0xFF111720),
            surfaceContainerHighest = Color(0xFF18202B)
        )
        COFFEE_CARAMEL_WARM -> amoledNaturalDarkScheme(
            primary = Color(0xFFD4A87A),
            onPrimary = Color(0xFF2B1B0A),
            primaryContainer = Color(0xFF3D2814),
            onPrimaryContainer = Color(0xFFF2E2CE),
            secondary = Color(0xFFD69E72),
            onSecondary = Color(0xFF2E1708),
            secondaryContainer = Color(0xFF422411),
            onSecondaryContainer = Color(0xFFF5DFCE),
            tertiary = Color(0xFF94BA78),
            onTertiary = Color(0xFF16260A),
            tertiaryContainer = Color(0xFF253B15),
            onTertiaryContainer = Color(0xFFDCEFD0),
            background = Color(0xFF060504),
            surface = Color(0xFF0E0C0A),
            surfaceContainerLowest = Color(0xFF000000),
            surfaceContainerLow = Color(0xFF0B0A08),
            surfaceContainer = Color(0xFF12100D),
            surfaceContainerHigh = Color(0xFF1A1713),
            surfaceContainerHighest = Color(0xFF24201A)
        )
        FOREST_PINE_MINT -> amoledNaturalDarkScheme(
            primary = Color(0xFF7ABA92),
            onPrimary = Color(0xFF0A2916),
            primaryContainer = Color(0xFF173D25),
            onPrimaryContainer = Color(0xFFD6EFE0),
            secondary = Color(0xFF76B8B0),
            onSecondary = Color(0xFF092925),
            secondaryContainer = Color(0xFF163D38),
            onSecondaryContainer = Color(0xFFD5EFEC),
            tertiary = Color(0xFF82B0D4),
            onTertiary = Color(0xFF0C2438),
            tertiaryContainer = Color(0xFF1A3752),
            onTertiaryContainer = Color(0xFFD8E9F7)
        )
        SUNSET_PEACH_LAVENDER -> amoledNaturalDarkScheme(
            primary = Color(0xFFD690A2),
            onPrimary = Color(0xFF360E18),
            primaryContainer = Color(0xFF4D1A28),
            onPrimaryContainer = Color(0xFFF5DCE3),
            secondary = Color(0xFFB09CD9),
            onSecondary = Color(0xFF201538),
            secondaryContainer = Color(0xFF322352),
            onSecondaryContainer = Color(0xFFE8E0F7),
            tertiary = Color(0xFFD99E78),
            onTertiary = Color(0xFF331708),
            tertiaryContainer = Color(0xFF472512),
            onTertiaryContainer = Color(0xFFF7E0D2)
        )
        ROSE_GOLD_VELVET -> amoledNaturalDarkScheme(
            primary = Color(0xFFD492A4),
            onPrimary = Color(0xFF330E18),
            primaryContainer = Color(0xFF4A1B28),
            onPrimaryContainer = Color(0xFFF5DCE3),
            secondary = Color(0xFFD190B0),
            onSecondary = Color(0xFF300F20),
            secondaryContainer = Color(0xFF471B31),
            onSecondaryContainer = Color(0xFFF5DCE8),
            tertiary = Color(0xFFD4AE78),
            onTertiary = Color(0xFF2B1D09),
            tertiaryContainer = Color(0xFF3D2B13),
            onTertiaryContainer = Color(0xFFF2E3CE)
        )
        KETABRAH_FIDIBO_PAPER -> amoledNaturalDarkScheme(
            primary = Color(0xFFD1A474),
            onPrimary = Color(0xFF261A0C),
            primaryContainer = Color(0xFF382716),
            onPrimaryContainer = Color(0xFFF0DFC8),
            secondary = Color(0xFFCFA97A),
            onSecondary = Color(0xFF261B0D),
            secondaryContainer = Color(0xFF362919),
            onSecondaryContainer = Color(0xFFEDE0CC),
            tertiary = Color(0xFF82B598),
            onTertiary = Color(0xFF0D2618),
            tertiaryContainer = Color(0xFF1A3828),
            onTertiaryContainer = Color(0xFFD4EBE0),
            background = Color(0xFF080706),
            surface = Color(0xFF100E0C),
            surfaceContainerLowest = Color(0xFF000000),
            surfaceContainerLow = Color(0xFF0C0B09),
            surfaceContainer = Color(0xFF14120F),
            surfaceContainerHigh = Color(0xFF1C1915),
            surfaceContainerHighest = Color(0xFF26221C),
            onSurface = Color(0xFFE6DDD1),
            onSurfaceVariant = Color(0xFFB5AA9B),
            outline = Color(0xFF6E655A),
            outlineVariant = Color(0xFF2B2620)
        )
    }
}
