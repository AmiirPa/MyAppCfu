package com.example.ui.calm.reading

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BuiltInFontPreset
import java.io.File

/*
 * «فونت شکل‌ها و نمودارها»: قلم کارت‌های شکل درس (SVG)، «نمودار این گام» و نمودارهای متحرک.
 * ProvideFigureFont همهٔ سبک‌های تایپوگرافی را با این قلم عوض می‌کند و [LocalFigureFontFamily] را می‌گذارد
 * تا BiDiText (که قلمش را از کنترلر تم می‌خواند) هم همین قلم را بگیرد. تکه‌های عربی همچنان قلم
 * «فونت عبارات عربی» را می‌گیرند تا حرکات روی حرف بمانند.
 */

/** قلم شکل‌ها داخل یک کارت شکل/نمودار؛ بیرون از آن null. */
val LocalFigureFontFamily = staticCompositionLocalOf<FontFamily?> { null }

@Stable
class FigureFontStore internal constructor(private val appContext: Context, private val kv: KeyValueStore) {
    var config by mutableStateOf(FigureFontConfig.load(kv))
        private set

    private fun update(next: FigureFontConfig) {
        config = next
        FigureFontConfig.save(kv, next)
    }

    fun select(choice: FigureFontChoice) = update(config.select(choice))

    private fun customFile(c: FigureFontConfig = config): File? =
        c.customPath?.let { File(it) }?.takeIf { it.isFile && it.length() > 0 }

    private var cachedPath: String? = null
    private var cachedFamily: FontFamily? = null

    /** خانوادهٔ فونت دلخواهِ واردشده (اگر هنوز خواندنی است). */
    fun customFamily(c: FigureFontConfig = config): FontFamily? {
        val f = customFile(c) ?: return null
        synchronized(this) {
            if (cachedPath == f.path) return cachedFamily
            val fam = runCatching {
                FontFamily(androidx.compose.ui.text.font.Typeface(requireNotNull(android.graphics.Typeface.createFromFile(f))))
            }.getOrNull()
            cachedPath = f.path
            cachedFamily = fam
            return fam
        }
    }

    /**
     * قلم شکل‌ها.
     * @param appFamily قلم فعلی برنامه (پیش‌فرض «فونت گوشی») برای «همان فونت برنامه».
     */
    fun family(c: FigureFontConfig = config, appFamily: FontFamily = FontFamily.Default): FontFamily {
        val choice = c.effectiveChoice(customFile(c) != null)
        return when (choice) {
            FigureFontChoice.FOLLOW_APP -> appFamily
            FigureFontChoice.SYSTEM -> FontFamily.Default
            FigureFontChoice.VAZIRMATN -> BuiltInFontPreset.VAZIRMATN.toFontFamily()
            FigureFontChoice.ESTEDAD -> BuiltInFontPreset.ESTEDAD.toFontFamily()
            FigureFontChoice.SHABNAM -> BuiltInFontPreset.SHABNAM.toFontFamily()
            FigureFontChoice.NOON -> BuiltInFontPreset.NOON.toFontFamily()
            FigureFontChoice.CUSTOM -> customFamily(c) ?: appFamily
            else -> choice.arabicChoice?.let { ArabicFontStore.builtInFamily(it) } ?: appFamily
        }
    }

    /** پیش‌نمایش ردیف هر انتخاب. */
    fun previewFamily(choice: FigureFontChoice, appFamily: FontFamily): FontFamily =
        family(config.copy(choice = choice), appFamily)

    /**
     * افزودن فونت دلخواه از انتخابگر سیستم: بررسی سرآیند و حروف فارسی/عربی → کپی در حافظهٔ برنامه →
     * بارگذاری آزمایشی → انتخاب. فونت دلخواه قبلیِ شکل‌ها جایگزین می‌شود.
     * @return پیام خطا/هشدار به فارسی؛ null یعنی بی‌مشکل.
     */
    fun importCustom(uri: Uri): String? {
        val resolver = appContext.contentResolver
        val name = runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cur ->
                if (cur.moveToFirst()) cur.getString(0) else null
            }
        }.getOrNull() ?: uri.lastPathSegment ?: "font"
        val bytes = runCatching {
            resolver.openInputStream(uri)?.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buf = ByteArray(16 * 1024)
                var total = 0
                while (true) {
                    val r = input.read(buf)
                    if (r < 0) break
                    total += r
                    if (total > FontImportRules.MAX_FONT_BYTES) return "فایل بزرگ‌تر از ۳۰ مگابایت است"
                    out.write(buf, 0, r)
                }
                out.toByteArray()
            }
        }.getOrNull() ?: return "فایل خوانده نشد"
        val report = FontFileInspector.inspect(bytes)
        if (!report.usable) return report.reason.ifBlank { "این فایل فونت فارسی/عربی قابل استفاده نیست" }
        val dir = File(appContext.filesDir, "fonts").apply { mkdirs() }
        val id = FontImportRules.contentId(bytes)
        val ext = FontImportRules.extensionFor(name, bytes)
        val tmp = File(dir, "figure_custom.tmp")
        val dest = File(dir, "figure_custom_$id.$ext")
        val old = config.customPath
        return runCatching {
            tmp.writeBytes(bytes)
            requireNotNull(android.graphics.Typeface.createFromFile(tmp))
            if (dest.exists()) dest.delete()
            check(tmp.renameTo(dest))
            update(config.withCustom(dest.path, CustomArabicFont.displayName(name)))
            requireNotNull(customFamily())
            if (old != null && old != dest.path) deleteOwnFile(old)
            null
        }.getOrElse {
            tmp.delete()
            dest.delete()
            if (config.customPath == dest.path) update(config.withoutCustom())
            "اندروید نتوانست این فونت را بخواند"
        }
    }

    /** حذف فونت دلخواه شکل‌ها (فقط فایل کپی خود برنامه). */
    fun removeCustom() {
        val path = config.customPath ?: return
        update(config.withoutCustom())
        deleteOwnFile(path)
    }

    private fun deleteOwnFile(path: String) {
        val f = File(path)
        if (f.parentFile?.name == "fonts" && f.name.startsWith("figure_custom")) runCatching { f.delete() }
    }

    companion object {
        @Volatile private var instance: FigureFontStore? = null

        fun get(context: Context): FigureFontStore = instance ?: synchronized(this) {
            instance ?: FigureFontStore(
                context.applicationContext,
                SharedPrefsKeyValueStore(context.applicationContext.getSharedPreferences(FigureFontConfig.PREFS, Context.MODE_PRIVATE))
            ).also { instance = it }
        }
    }
}

@Composable
fun rememberFigureFontStore(): FigureFontStore {
    val ctx = LocalContext.current
    return remember { FigureFontStore.get(ctx) }
}

/** همهٔ سبک‌های تایپوگرافی با قلم [f]. */
fun Typography.withFontFamily(f: FontFamily): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = f),
    displayMedium = displayMedium.copy(fontFamily = f),
    displaySmall = displaySmall.copy(fontFamily = f),
    headlineLarge = headlineLarge.copy(fontFamily = f),
    headlineMedium = headlineMedium.copy(fontFamily = f),
    headlineSmall = headlineSmall.copy(fontFamily = f),
    titleLarge = titleLarge.copy(fontFamily = f),
    titleMedium = titleMedium.copy(fontFamily = f),
    titleSmall = titleSmall.copy(fontFamily = f),
    bodyLarge = bodyLarge.copy(fontFamily = f),
    bodyMedium = bodyMedium.copy(fontFamily = f),
    bodySmall = bodySmall.copy(fontFamily = f),
    labelLarge = labelLarge.copy(fontFamily = f),
    labelMedium = labelMedium.copy(fontFamily = f),
    labelSmall = labelSmall.copy(fontFamily = f)
)

/** کف اندازهٔ نوشته‌های شکل‌ها، جدول‌ها و نمودارها (خوانا روی گوشی؛ ریزتر از این بی‌فایده است). */
val FigureMinTextSize = 14.sp

private fun TextStyle.atLeast(min: TextUnit): TextStyle {
    if (!fontSize.isSp || fontSize.value >= min.value) return this
    val k = min.value / fontSize.value
    val lh = if (lineHeight.isSp) (lineHeight.value * k).sp else lineHeight
    return copy(fontSize = min, lineHeight = lh)
}

/** همهٔ سبک‌های ریزتر از [FigureMinTextSize] (labelSmall/Medium/Large، bodySmall، titleSmall) تا آن اندازه بزرگ می‌شوند. */
fun Typography.withFigureMinSize(min: TextUnit = FigureMinTextSize): Typography = copy(
    titleSmall = titleSmall.atLeast(min),
    titleMedium = titleMedium.atLeast(min),
    bodyMedium = bodyMedium.atLeast(min),
    bodySmall = bodySmall.atLeast(min),
    labelLarge = labelLarge.atLeast(min),
    labelMedium = labelMedium.atLeast(min),
    labelSmall = labelSmall.atLeast(min)
)

/**
 * محتوای یک کارت شکل/نمودار را با «فونت شکل‌ها و نمودارها» می‌کشد. تودرتو فقط یک بار اعمال می‌شود.
 */
@Composable
fun ProvideFigureFont(content: @Composable () -> Unit) {
    if (LocalFigureFontFamily.current != null) { content(); return }
    val store = rememberFigureFontStore()
    val cfg = store.config
    val typography = MaterialTheme.typography
    val appFamily = typography.bodyLarge.fontFamily ?: FontFamily.Default
    // «حالت هانوفر»: فقط قلم گوشی (هیچ فایل قلمی بار نمی‌شود)
    val keypad = com.example.ui.keypad.LocalKeypadActive.current
    val family = remember(cfg, appFamily, keypad) { if (keypad) FontFamily.Default else store.family(cfg, appFamily) }
    val figTypography = remember(typography, family) { typography.withFontFamily(family).withFigureMinSize() }
    CompositionLocalProvider(LocalFigureFontFamily provides family) {
        MaterialTheme(colorScheme = MaterialTheme.colorScheme, typography = figTypography, shapes = MaterialTheme.shapes, content = content)
    }
}
