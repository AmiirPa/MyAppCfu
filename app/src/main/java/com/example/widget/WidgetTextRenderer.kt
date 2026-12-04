package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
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

/**
 * رندر تایپوگرافی دقیق فارسی برای ویجت صفحهٔ اصلی با فونت‌های استاندارد داخل برنامه
 * (ایران‌سنس، وزیرمتن، ایران‌یکان، استعداد، شبنم) در نسبت ابعاد ۱:۱ تا متن هرگز کشیده یا دفرمه نشود.
 */
object WidgetTextRenderer {

    enum class Weight { REGULAR, MEDIUM, BOLD }

    fun loadTypeface(context: Context, font: WidgetFontChoice, weight: Weight): Typeface {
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
     * رندر یک بلوک متن چندخطی یا تک‌خطی دقیقاً هم‌عرضِ ویجت، با تراز راست (RTL) یا وسط،
     * به‌صورت Bitmap سبک و شفاف تا با `adjustViewBounds="true"` هیچ کشیدگی عمودی یا افقی رخ ندهد.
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
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_OPPOSITE,
        lineSpacingMultiplier: Float = 1.15f
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 3.5f)
        val safeWidth = maxWidthPx.coerceIn(120, 1200)
        val typeface = loadTypeface(context, font, weight)
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.color = color
            this.typeface = typeface
            this.textSize = textSizeSp * density
        }

        val layout = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder
                .obtain(text, 0, text.length, textPaint, safeWidth)
                .setAlignment(alignment)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(0f, lineSpacingMultiplier)
                .setIncludePad(false)
                .setMaxLines(maxLines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, textPaint, safeWidth, alignment, lineSpacingMultiplier, 0f, false)
        }

        val targetWidth = if (alignment == Layout.Alignment.ALIGN_CENTER) {
            val contentW = (0 until layout.lineCount)
                .maxOfOrNull { layout.getLineWidth(it).toInt() + 8 }
                ?.coerceIn(24, safeWidth)
                ?: safeWidth
            contentW
        } else {
            safeWidth
        }

        val drawLayout = if (targetWidth != safeWidth && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder
                .obtain(text, 0, text.length, textPaint, targetWidth)
                .setAlignment(alignment)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(0f, lineSpacingMultiplier)
                .setIncludePad(false)
                .setMaxLines(maxLines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build()
        } else {
            layout
        }

        val heightPx = (drawLayout.height + 6).coerceIn(16, 420)
        val bitmap = Bitmap.createBitmap(targetWidth, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.translate(0f, 3f)
        drawLayout.draw(canvas)
        return bitmap
    }

    /**
     * پس‌زمینهٔ کارتی نرم با گرادیان، شفافیت قابل تنظیم و حاشیهٔ ظریف.
     */
    fun renderCardBackgroundBitmap(
        widthPx: Int,
        heightPx: Int,
        cornerRadiusPx: Float,
        theme: WidgetThemeStyle,
        opacityPercent: Int
    ): Bitmap {
        val w = widthPx.coerceIn(120, 720)
        val h = heightPx.coerceIn(80, 520)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val alpha = ((opacityPercent.coerceIn(55, 100) / 100f) * 255f).toInt().coerceIn(0, 255)
        val startWithAlpha = applyAlpha(theme.bgStartColor, alpha)
        val endWithAlpha = applyAlpha(theme.bgEndColor, alpha)

        val rect = RectF(1.5f, 1.5f, w - 1.5f, h - 1.5f)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                startWithAlpha, endWithAlpha, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, fillPaint)

        val borderAlpha = ((alpha * 0.72f).toInt()).coerceIn(60, 255)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
            color = applyAlpha(theme.cardBorderColor, borderAlpha)
        }
        canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, strokePaint)
        return bitmap
    }

    /**
     * نوار پیشرفت مدرن با پس‌زمینه و پرشدگی کاملاً گرد (بدون کشیدگی بیضوی).
     */
    fun renderProgressBarBitmap(
        widthPx: Int,
        heightPx: Int,
        fraction: Float,
        @ColorInt trackColor: Int,
        @ColorInt fillColor: Int
    ): Bitmap {
        val w = widthPx.coerceIn(120, 760)
        val h = heightPx.coerceIn(10, 24)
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

    fun renderPillBackgroundBitmap(
        widthPx: Int,
        heightPx: Int,
        @ColorInt fillColor: Int,
        @ColorInt borderColor: Int = Color.TRANSPARENT
    ): Bitmap {
        val w = widthPx.coerceIn(80, 420)
        val h = heightPx.coerceIn(32, 96)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = h / 2f
        val rect = RectF(1f, 1f, w - 1f, h - 1f)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
        canvas.drawRoundRect(rect, radius, radius, fillPaint)
        if (borderColor != Color.TRANSPARENT) {
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
                color = borderColor
            }
            canvas.drawRoundRect(rect, radius, radius, strokePaint)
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
