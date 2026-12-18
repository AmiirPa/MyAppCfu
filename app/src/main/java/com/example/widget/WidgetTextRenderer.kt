package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import androidx.annotation.ColorInt
import androidx.annotation.FontRes
import androidx.core.content.res.ResourcesCompat
import com.example.ui.components.BidiFormatter
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * رندر تایپوگرافی دقیق فارسی برای ویجت صفحهٔ اصلی با قلم برنامه (پیش‌فرض فونت گوشی) یا قلم انتخابی ویجت
 * در مقیاس دقیق ۱:۱ و تراز واقعی راست‌به‌چپ (RTL)، بدون هیچ کشیدگی افقی یا عمودی.
 */
object WidgetTextRenderer {

    enum class Weight { REGULAR, MEDIUM, BOLD }

    fun loadTypeface(context: Context, font: WidgetFontChoice, weight: Weight): Typeface {
        val w = when (weight) {
            Weight.REGULAR -> com.example.ui.theme.AppFontTypeface.Weight.REGULAR
            Weight.MEDIUM -> com.example.ui.theme.AppFontTypeface.Weight.MEDIUM
            Weight.BOLD -> com.example.ui.theme.AppFontTypeface.Weight.BOLD
        }
        when (font) {
            // همان قلم برنامه (پیش‌فرض: فونت گوشی؛ یا فونت واردشده/آماده‌ای که کاربر برای برنامه انتخاب کرده)
            WidgetFontChoice.FOLLOW_APP -> return runCatching { com.example.ui.theme.AppFontTypeface.get(context, w) }
                .getOrDefault(com.example.ui.theme.AppFontTypeface.system(w))
            WidgetFontChoice.SYSTEM -> return com.example.ui.theme.AppFontTypeface.system(w)
            else -> Unit
        }
        @FontRes val resId = when (weight) {
            Weight.REGULAR -> font.regularRes
            Weight.MEDIUM -> font.mediumRes
            Weight.BOLD -> font.boldRes
        }
        return runCatching {
            ResourcesCompat.getFont(context, resId)
        }.getOrNull() ?: Typeface.DEFAULT
    }

    /**
     * رندر دقیق متن فارسی/انگلیسی با ابعادِ فیت‌شده به محتوا، تراز راست واقعی (ALIGN_NORMAL + RTL)،
     * و نسبت کشیدگی قفل‌شده روی `1.0f` تا حروف فارسی هرگز کشیده یا دفرمه نشوند.
     */
    fun renderTextBitmap(
        context: Context,
        text: String,
        font: WidgetFontChoice,
        weight: Weight,
        textSizeSp: Float,
        @ColorInt color: Int,
        maxWidthPx: Int,
        maxLines: Int = 2,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        lineSpacingMultiplier: Float = 1.16f
    ): Bitmap {
        val dm = context.resources.displayMetrics
        val density = dm.density.coerceIn(1.0f, 4.5f)
        val sysFontScale = context.resources.configuration.fontScale.coerceIn(0.90f, 1.15f)
        val safeWidth = maxWidthPx.coerceIn(80, 1400)
        val typeface = loadTypeface(context, font, weight)

        val textPaint = TextPaint(
            Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.LINEAR_TEXT_FLAG
        ).apply {
            this.color = color
            this.typeface = typeface
            this.textSize = textSizeSp * density * sysFontScale
            this.textScaleX = 1.0f
            this.letterSpacing = 0f
            this.fontFeatureSettings = "liga 1, rlig 1"
        }

        val initialLayout = buildStaticLayout(
            text = text,
            paint = textPaint,
            widthPx = safeWidth,
            alignment = alignment,
            maxLines = maxLines,
            lineSpacingMultiplier = lineSpacingMultiplier
        )

        val measuredContentWidth = (0 until initialLayout.lineCount)
            .maxOfOrNull { ceil(initialLayout.getLineWidth(it).toDouble()).toInt() }
            ?: 0
        val compactWidth = (measuredContentWidth + 12).coerceIn(20, safeWidth)

        val finalLayout = if (compactWidth < safeWidth) {
            val rebuilt = buildStaticLayout(
                text = text,
                paint = textPaint,
                widthPx = compactWidth,
                alignment = alignment,
                maxLines = maxLines,
                lineSpacingMultiplier = lineSpacingMultiplier
            )
            if (rebuilt.lineCount <= initialLayout.lineCount) rebuilt else initialLayout
        } else {
            initialLayout
        }

        val bitmapWidth = finalLayout.width.coerceIn(20, safeWidth)
        val bitmapHeight = (finalLayout.height + 6).coerceIn(14, 520)
        val bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.translate(0f, 3f)
        finalLayout.draw(canvas)
        return bitmap
    }

    private fun buildStaticLayout(
        text: String,
        paint: TextPaint,
        widthPx: Int,
        alignment: Layout.Alignment,
        maxLines: Int,
        lineSpacingMultiplier: Float
    ): StaticLayout {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder
                .obtain(text, 0, text.length, paint, widthPx)
                .setAlignment(alignment)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(0f, lineSpacingMultiplier)
                .setIncludePad(false)
                .setMaxLines(maxLines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, paint, widthPx, alignment, lineSpacingMultiplier, 0f, false)
        }
    }

    /**
     * نوار پیشرفت مدرن با گوشه‌های گرد ۱:۱ بدون نیاز به fitXY.
     */
    fun renderProgressBarBitmap(
        widthPx: Int,
        heightPx: Int,
        fraction: Float,
        @ColorInt trackColor: Int,
        @ColorInt fillColor: Int
    ): Bitmap {
        val w = widthPx.coerceIn(120, 1280)
        val h = heightPx.coerceIn(10, 28)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = h / 2f

        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = trackColor }
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, trackPaint)

        val clamped = fraction.coerceIn(0f, 1f)
        val fillWidth = if (clamped <= 0f) 0f else (w * clamped).coerceAtLeast(h.toFloat())
        if (fillWidth > 0f) {
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
            canvas.drawRoundRect(RectF(0f, 0f, fillWidth, h.toFloat()), radius, radius, fillPaint)
        }
        return bitmap
    }

    fun applyAlpha(@ColorInt color: Int, alpha: Int): Int {
        return Color.argb(
            alpha.coerceIn(0, 255),
            Color.red(color),
            Color.green(color),
            Color.blue(color)
        )
    }

    /**
     * محاسبهٔ نسبت کنتراست WCAG 2.1 به‌صورت Pure Kotlin (قابل تست در JVM).
     */
    fun contrastRatio(foregroundArgb: Int, backgroundArgb: Int): Double {
        val l1 = relativeLuminance(foregroundArgb)
        val l2 = relativeLuminance(backgroundArgb)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(argb: Int): Double {
        fun channel(c: Int): Double {
            val srgb = (c and 0xFF) / 255.0
            return if (srgb <= 0.03928) srgb / 12.92 else ((srgb + 0.055) / 1.055).pow(2.4)
        }
        val r = channel(argb ushr 16)
        val g = channel(argb ushr 8)
        val b = channel(argb)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    /**
     * تبدیل تاریخ امروز سیستم به تاریخ جلالی فارسی و ساعت فعلی با ارقام فارسی.
     */
    fun formatJalaliHeaderDate(calendar: Calendar = Calendar.getInstance()): String {
        val gy = calendar.get(Calendar.YEAR)
        val gm = calendar.get(Calendar.MONTH) + 1
        val gd = calendar.get(Calendar.DAY_OF_MONTH)
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm = if (days < 186) 1 + (days / 31) else 7 + ((days - 186) / 30)
        val jd = 1 + if (days < 186) (days % 31) else ((days - 186) % 30)

        val monthNames = arrayOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )
        val weekday = when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "شنبه"
            Calendar.SUNDAY -> "یکشنبه"
            Calendar.MONDAY -> "دوشنبه"
            Calendar.TUESDAY -> "سه‌شنبه"
            Calendar.WEDNESDAY -> "چهارشنبه"
            Calendar.THURSDAY -> "پنجشنبه"
            else -> "جمعه"
        }
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val min = calendar.get(Calendar.MINUTE)
        val time = BidiFormatter.toPersianDigits(String.format(Locale.US, "%02d:%02d", hour, min))
        val dayStr = BidiFormatter.toPersianDigits(jd.toString())
        val monthName = monthNames.getOrElse(jm - 1) { "" }
        return "$weekday $dayStr $monthName • $time"
    }
}
