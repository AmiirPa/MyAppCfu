package com.example.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.os.Build
import androidx.core.content.res.ResourcesCompat
import java.io.File

/**
 * قلم انتخابی برنامه به‌صورت Typeface اندرویدی، برای جاهایی که Compose نیست (ویجت، فایل PDF کتاب).
 * پیش‌فرض وزیرمتن (مثل «معلم ۲۸»)؛ «فونت گوشی» = Typeface.DEFAULT؛ فونت واردشدهٔ کاربر اگر هست برنده است.
 */
object AppFontTypeface {
    enum class Weight { REGULAR, MEDIUM, BOLD }

    fun get(context: Context, weight: Weight): Typeface {
        val (preset, customPath) = AppThemeController.readFontSelection(context)
        if (customPath != null) {
            runCatching { Typeface.createFromFile(File(customPath)) }.getOrNull()?.let { base ->
                return if (weight == Weight.BOLD) Typeface.create(base, Typeface.BOLD) else base
            }
        }
        return forPreset(context, preset, weight)
    }

    fun forPreset(context: Context, preset: BuiltInFontPreset, weight: Weight): Typeface {
        if (preset.isSystem) return system(weight)
        val res = when (weight) {
            Weight.REGULAR -> preset.regularRes
            Weight.MEDIUM -> preset.mediumRes
            Weight.BOLD -> preset.boldRes
        }
        val tf = runCatching { ResourcesCompat.getFont(context, res) }.getOrNull() ?: return system(weight)
        // قلم تک‌وزنی (مثل «نون»): پررنگ ساختگی
        return if (weight == Weight.BOLD && res == preset.regularRes) Typeface.create(tf, Typeface.BOLD) else tf
    }

    /** قلم خود گوشی در سه وزن. */
    fun system(weight: Weight): Typeface = when (weight) {
        Weight.REGULAR -> Typeface.DEFAULT
        Weight.MEDIUM -> if (Build.VERSION.SDK_INT >= 28) Typeface.create(Typeface.DEFAULT, 500, false) else Typeface.DEFAULT
        Weight.BOLD -> Typeface.DEFAULT_BOLD
    }

    /** شناسهٔ کوتاه قلم فعلی (برای نام فایل‌های ساخته‌شده با قلم، مثل PDF کتاب). */
    fun key(context: Context): String {
        val (preset, customPath) = AppThemeController.readFontSelection(context)
        return if (customPath != null) "custom" + Integer.toHexString(customPath.hashCode()) else preset.name.lowercase()
    }
}
