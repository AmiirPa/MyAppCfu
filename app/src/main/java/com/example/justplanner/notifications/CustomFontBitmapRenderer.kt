package com.example.justplanner.notifications

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import com.example.justplanner.data.AppPreferencesState
import com.example.justplanner.data.MotivationLibrary
import com.example.justplanner.data.TextAlignPref
import com.example.justplanner.data.WidgetPresetStyle
import com.example.justplanner.data.WidgetPresetsCatalog
import com.example.justplanner.util.FontRegistry
import com.example.justplanner.util.JalaliCalendar
import com.example.justplanner.util.PersianUtils
import kotlin.math.roundToInt

/**
 * Renders 100% custom-font (Vazirmatn / Nastaliq Gulzar / Amiri / Lalezar / user .ttf) Persian RTL
 * cards to crisp high-DPI Bitmaps for BOTH Android Notifications and Samsung One UI 9 / Android 17 Widgets.
 * Uses TextDirectionHeuristics.RTL so Right/Center/Left alignment is 100% exact for Persian text!
 */
object CustomFontBitmapRenderer {

    private fun toRtlLayoutAlignment(pref: TextAlignPref): Layout.Alignment = when (pref) {
        // Under TextDirectionHeuristics.RTL: ALIGN_NORMAL = Right (paragraph start), ALIGN_OPPOSITE = Left (paragraph end)
        TextAlignPref.RIGHT -> Layout.Alignment.ALIGN_NORMAL
        TextAlignPref.CENTER -> Layout.Alignment.ALIGN_CENTER
        TextAlignPref.LEFT -> Layout.Alignment.ALIGN_OPPOSITE
    }

    private fun toPaintAlign(pref: TextAlignPref): Paint.Align = when (pref) {
        TextAlignPref.RIGHT -> Paint.Align.RIGHT
        TextAlignPref.CENTER -> Paint.Align.CENTER
        TextAlignPref.LEFT -> Paint.Align.LEFT
    }

    private fun alignX(pref: TextAlignPref, width: Float, pad: Float): Float = when (pref) {
        TextAlignPref.RIGHT -> width - pad
        TextAlignPref.CENTER -> width / 2f
        TextAlignPref.LEFT -> pad
    }

    private fun buildRtlStaticLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        align: Layout.Alignment,
        maxLines: Int
    ): StaticLayout {
        val clean = PersianUtils.toPersianDigits(text)
        return StaticLayout.Builder.obtain(clean, 0, clean.length, paint, width.coerceAtLeast(60))
            .setAlignment(align)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setEllipsize(TextUtils.TruncateAt.END)
            .setMaxLines(maxLines)
            .setIncludePad(false)
            .build()
    }

    fun renderPillButton(
        context: Context,
        label: String,
        bgColor: Int,
        textColor: Int,
        prefs: AppPreferencesState,
        widthPx: Int = 280,
        heightPx: Int = 82
    ): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val tf = FontRegistry.getTypeface(context, prefs.widgetFont, prefs.customFontPath)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(2f, 4f, widthPx - 2f, heightPx - 4f), heightPx / 2f, heightPx / 2f, bgPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            color = textColor
            textSize = (heightPx * 0.34f) * prefs.widgetFontScale.coerceIn(0.85f, 1.15f)
            textAlign = Paint.Align.CENTER
        }
        val y = (heightPx / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText(PersianUtils.toPersianDigits(label), widthPx / 2f, y, textPaint)
        return bmp
    }

    fun renderNotificationActionButton(
        context: Context,
        label: String,
        bgColor: Int,
        textColor: Int,
        prefs: AppPreferencesState,
        widthPx: Int = 290,
        heightPx: Int = 86
    ): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val tf = FontRegistry.getTypeface(context, prefs.appFont, prefs.customFontPath)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = bgColor
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(RectF(2f, 4f, widthPx - 2f, heightPx - 4f), 26f, 26f, bgPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            color = textColor
            textSize = heightPx * 0.34f
            textAlign = Paint.Align.CENTER
        }
        val y = (heightPx / 2f) - ((textPaint.descent() + textPaint.ascent()) / 2f)
        canvas.drawText(PersianUtils.toPersianDigits(label), widthPx / 2f, y, textPaint)
        return bmp
    }

    fun renderNotificationBitmap(
        context: Context,
        header: String,
        title: String,
        subtitle: String,
        statusLabel: String,
        statusColorInt: Int,
        prefs: AppPreferencesState
    ): Bitmap {
        val width = 920
        val pad = 26
        val tf = FontRegistry.getTypeface(context, prefs.appFont, prefs.customFontPath)
        val align = toRtlLayoutAlignment(prefs.notifAlignment)

        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = 26f
            color = Color.parseColor("#0B8A78")
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = 34f
            color = Color.parseColor("#0F172A")
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textSize = 26f
            color = Color.parseColor("#334155")
        }

        val textW = width - pad * 2 - 14
        val headerLayout = buildRtlStaticLayout(header, headerPaint, textW, align, 1)
        val titleLayout = buildRtlStaticLayout(title, titlePaint, textW, align, 2)
        val subLayout = buildRtlStaticLayout(subtitle, subPaint, textW, align, 2)

        val totalHeight = (pad + headerLayout.height + 10 + titleLayout.height + 10 + subLayout.height + pad)
            .coerceIn(155, 340)

        val bmp = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
        }
        canvas.drawRoundRect(RectF(4f, 4f, width - 4f, totalHeight - 4f), 26f, 26f, cardPaint)

        // Right accent strip
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = statusColorInt }
        canvas.drawRoundRect(RectF(width - 14f, 18f, width - 4f, totalHeight - 18f), 6f, 6f, accentPaint)

        var y = pad.toFloat()
        canvas.save(); canvas.translate(pad.toFloat(), y); headerLayout.draw(canvas); canvas.restore()
        y += headerLayout.height + 10f
        canvas.save(); canvas.translate(pad.toFloat(), y); titleLayout.draw(canvas); canvas.restore()
        y += titleLayout.height + 8f
        canvas.save(); canvas.translate(pad.toFloat(), y); subLayout.draw(canvas); canvas.restore()

        return bmp
    }

    private fun drawWidgetCardBackground(
        canvas: Canvas,
        w: Int,
        h: Int,
        preset: WidgetPresetStyle,
        density: Float
    ) {
        val corner = preset.cornerDp * density
        val rect = RectF(2f, 2f, w - 2f, h - 2f)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                preset.bgStartHex.toInt(),
                preset.bgEndHex.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, corner, corner, bgPaint)

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f * density
            color = Color.argb(54, 255, 255, 255)
        }
        canvas.drawRoundRect(rect, corner, corner, strokePaint)
    }

    fun renderTodayScheduleWidget(
        context: Context,
        prefs: AppPreferencesState,
        widthDp: Int,
        heightDp: Int
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 3.0f)
        val safeW = widthDp.coerceIn(190, 560)
        val safeH = heightDp.coerceIn(105, 420)
        val w = (safeW * density).roundToInt()
        val h = (safeH * density).roundToInt()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val preset = WidgetPresetsCatalog.byId(prefs.widgetPresetId)
        drawWidgetCardBackground(canvas, w, h, preset, density)

        val tf = FontRegistry.getTypeface(context, prefs.widgetFont, prefs.customFontPath)
        val fitScale = minOf(safeW / 310f, safeH / 168f).coerceIn(0.76f, 1.32f)
        val scale = prefs.widgetFontScale * fitScale
        val pad = (14f * density * fitScale.coerceAtMost(1.15f))
        val refreshReserve = 34f * density
        val headerW = (w - pad * 2 - refreshReserve).roundToInt().coerceAtLeast(80)
        val fullTextW = (w - pad * 2).roundToInt().coerceAtLeast(100)
        val align = toRtlLayoutAlignment(prefs.widgetAlignment)
        val textColor = preset.textColorHex.toInt()
        val accent = preset.accentHex.toInt()
        val todayJalali = JalaliCalendar.today()

        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = 11.5f * density * scale
            color = accent
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = 14.8f * density * scale
            color = textColor
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textSize = 11f * density * scale
            color = Color.argb(220, Color.red(textColor), Color.green(textColor), Color.blue(textColor))
        }

        val headerText = "${todayJalali.formattedShort} • ${prefs.currentLocation.shortLabel} • ${PersianUtils.currentTimePersian()}"
        val headerLayout = buildRtlStaticLayout(headerText, headerPaint, headerW, align, 1)
        val titleLayout = buildRtlStaticLayout(prefs.widgetCurrentTaskTitle, titlePaint, fullTextW, align, if (safeH >= 150) 2 else 1)
        val metaText = "${prefs.widgetCurrentTaskSlot}  •  ${prefs.widgetCurrentTaskMeta}"
        val metaLayout = buildRtlStaticLayout(metaText, metaPaint, fullTextW, align, 1)

        var y = pad
        val headerOffsetX = if (prefs.widgetAlignment == TextAlignPref.LEFT) pad + refreshReserve else pad + refreshReserve
        canvas.save(); canvas.translate(headerOffsetX, y); headerLayout.draw(canvas); canvas.restore()
        y += headerLayout.height + 6f * density
        canvas.save(); canvas.translate(pad, y); titleLayout.draw(canvas); canvas.restore()
        y += titleLayout.height + 5f * density
        if (prefs.widgetShowTests && y + metaLayout.height < h - 42f * density) {
            canvas.save(); canvas.translate(pad, y); metaLayout.draw(canvas); canvas.restore()
            y += metaLayout.height + 7f * density
        }

        val bottomReserve = if (prefs.widgetShowActionButtons && safeH >= 120) 46f * density else 12f * density
        if (prefs.widgetShowProgressBar && y + 22f * density < h - bottomReserve) {
            val pct = if (prefs.widgetTodayGoalMinutes > 0) {
                (prefs.widgetTodayLoggedMinutes.toFloat() / prefs.widgetTodayGoalMinutes).coerceIn(0f, 1f)
            } else 0f
            val barBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(55, 255, 255, 255) }
            val barFg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
            val barH = 7f * density
            canvas.drawRoundRect(RectF(pad, y, w - pad, y + barH), barH / 2, barH / 2, barBg)
            val fillW = ((w - pad * 2) * pct).coerceAtLeast(10f * density)
            canvas.drawRoundRect(RectF(w - pad - fillW, y, w - pad, y + barH), barH / 2, barH / 2, barFg)
            y += barH + 4f * density
            val statLine = "امروز: ${PersianUtils.toPersianDigits(prefs.widgetTodayLoggedMinutes)} از ${PersianUtils.toPersianDigits(prefs.widgetTodayGoalMinutes)} دقیقه  •  ${PersianUtils.toPersianDigits((pct * 100).roundToInt())}٪"
            val statPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = tf
                textSize = 10f * density * scale
                color = textColor
                textAlign = toPaintAlign(prefs.widgetAlignment)
            }
            canvas.drawText(statLine, alignX(prefs.widgetAlignment, w.toFloat(), pad), y + 11f * density, statPaint)
        }

        return bmp
    }

    fun renderCountdownWidget(
        context: Context,
        prefs: AppPreferencesState,
        widthDp: Int,
        heightDp: Int
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 3.0f)
        val safeW = widthDp.coerceIn(155, 520)
        val safeH = heightDp.coerceIn(100, 360)
        val w = (safeW * density).roundToInt()
        val h = (safeH * density).roundToInt()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val preset = WidgetPresetsCatalog.byId(prefs.widgetPresetId)
        drawWidgetCardBackground(canvas, w, h, preset, density)

        val tf = FontRegistry.getTypeface(context, prefs.widgetFont, prefs.customFontPath)
        val fitScale = minOf(safeW / 240f, safeH / 145f).coerceIn(0.76f, 1.35f)
        val scale = prefs.widgetFontScale * fitScale
        val pad = 14f * density
        val textColor = preset.textColorHex.toInt()
        val accent = preset.accentHex.toInt()
        val daysKonkoor = JalaliCalendar.daysToKonkoor1406()
        val daysNahayi = JalaliCalendar.daysToNahayiKhordad1406()
        val paintAlign = toPaintAlign(prefs.widgetAlignment)
        val xPos = alignX(prefs.widgetAlignment, w.toFloat(), pad)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = 11.5f * density * scale
            color = accent
            textAlign = paintAlign
        }
        val bigNumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = 24f * density * scale
            color = textColor
            textAlign = paintAlign
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textSize = 11f * density * scale
            color = Color.argb(230, Color.red(textColor), Color.green(textColor), Color.blue(textColor))
            textAlign = paintAlign
        }

        canvas.drawText("شمارش معکوس فرهنگیان ۱۴۰۶", xPos, pad + 18f * density, titlePaint)
        canvas.drawText("${PersianUtils.toPersianDigits(daysKonkoor)} روز تا کنکور", xPos, h * 0.48f, bigNumPaint)
        canvas.drawText(
            "نهایی خرداد: ${PersianUtils.toPersianDigits(daysNahayi)} روز  •  امروز ${PersianUtils.toPersianDigits(prefs.widgetTodayLoggedMinutes)}د",
            xPos,
            h * 0.66f,
            subPaint
        )
        return bmp
    }

    fun renderStatsWidget(
        context: Context,
        prefs: AppPreferencesState,
        widthDp: Int,
        heightDp: Int
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 3.0f)
        val safeW = widthDp.coerceIn(190, 560)
        val safeH = heightDp.coerceIn(110, 380)
        val w = (safeW * density).roundToInt()
        val h = (safeH * density).roundToInt()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val preset = WidgetPresetsCatalog.byId(prefs.widgetPresetId)
        drawWidgetCardBackground(canvas, w, h, preset, density)

        val tf = FontRegistry.getTypeface(context, prefs.widgetFont, prefs.customFontPath)
        val fitScale = minOf(safeW / 300f, safeH / 160f).coerceIn(0.76f, 1.32f)
        val scale = prefs.widgetFontScale * fitScale
        val pad = 15f * density
        val textColor = preset.textColorHex.toInt()
        val accent = preset.accentHex.toInt()
        val paintAlign = toPaintAlign(prefs.widgetAlignment)
        val xPos = alignX(prefs.widgetAlignment, w.toFloat(), pad)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = 12f * density * scale
            color = accent
            textAlign = paintAlign
        }
        val mainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(tf, Typeface.BOLD)
            textSize = 16.5f * density * scale
            color = textColor
            textAlign = paintAlign
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textSize = 11f * density * scale
            color = Color.argb(230, Color.red(textColor), Color.green(textColor), Color.blue(textColor))
            textAlign = paintAlign
        }

        canvas.drawText("آمار پیشرفت و مرور کنکور ۱۴۰۶", xPos, pad + 17f * density, headerPaint)
        canvas.drawText(
            "امروز: ${PersianUtils.formatShortDuration(prefs.widgetTodayLoggedMinutes)}  •  تست: ${PersianUtils.toPersianDigits(prefs.widgetTodayTestsDone)}",
            xPos,
            pad + 44f * density,
            mainPaint
        )
        canvas.drawText(
            "کل کتاب‌ها: ${PersianUtils.toPersianDigits(prefs.widgetOverallPercent)}٪  •  دور ${PersianUtils.toPersianDigits(prefs.widgetCurrentRound)} از ۵  •  پارت: ${PersianUtils.toPersianDigits(prefs.widgetTodayCompletedTasks)}/${PersianUtils.toPersianDigits(prefs.widgetTodayTotalTasks)}",
            xPos,
            pad + 66f * density,
            subPaint
        )

        val barY = pad + 78f * density
        if (barY + 12f * density < h - 46f * density) {
            val pct = (prefs.widgetOverallPercent / 100f).coerceIn(0.03f, 1f)
            val barBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(60, 255, 255, 255) }
            val barFg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
            canvas.drawRoundRect(RectF(pad, barY, w - pad, barY + 8f * density), 4f * density, 4f * density, barBg)
            canvas.drawRoundRect(RectF(w - pad - (w - pad * 2) * pct, barY, w - pad, barY + 8f * density), 4f * density, 4f * density, barFg)
        }
        return bmp
    }

    fun renderMotivationWidget(
        context: Context,
        prefs: AppPreferencesState,
        widthDp: Int,
        heightDp: Int
    ): Bitmap {
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 3.0f)
        val safeW = widthDp.coerceIn(190, 560)
        val safeH = heightDp.coerceIn(110, 380)
        val w = (safeW * density).roundToInt()
        val h = (safeH * density).roundToInt()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val preset = WidgetPresetsCatalog.byId(prefs.widgetPresetId)
        drawWidgetCardBackground(canvas, w, h, preset, density)

        val item = MotivationLibrary.getItem(prefs.motivationFilter, prefs.motivationIndex)
        val arabicTf = FontRegistry.getTypeface(context, prefs.arabicFont, prefs.customFontPath)
        val motivTf = FontRegistry.getTypeface(context, prefs.motivationFont, prefs.customFontPath)
        val uiTf = FontRegistry.getTypeface(context, prefs.widgetFont, prefs.customFontPath)
        val isArabicOrQuran = item.kind == com.example.justplanner.data.MotivationKind.QURAN || item.kind == com.example.justplanner.data.MotivationKind.HADITH
        val primaryTf = if (isArabicOrQuran) arabicTf else motivTf
        val fitScale = minOf(safeW / 300f, safeH / 155f).coerceIn(0.76f, 1.32f)
        val scale = prefs.widgetFontScale * prefs.motivationFontScale.coerceIn(0.85f, 1.25f) * fitScale
        val pad = 15f * density
        val textW = (w - pad * 2).roundToInt().coerceAtLeast(100)
        val textColor = preset.textColorHex.toInt()
        val accent = preset.accentHex.toInt()
        val align = toRtlLayoutAlignment(prefs.widgetAlignment)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(uiTf, Typeface.BOLD)
            textSize = 11f * density * prefs.widgetFontScale * fitScale
            color = accent
            textAlign = toPaintAlign(prefs.widgetAlignment)
        }
        val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(primaryTf, Typeface.BOLD)
            textSize = 14.5f * density * scale
            color = textColor
        }
        val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = uiTf
            textSize = 10.8f * density * prefs.widgetFontScale * fitScale
            color = Color.argb(225, Color.red(textColor), Color.green(textColor), Color.blue(textColor))
        }

        canvas.drawText("${item.kind.persianLabel} • ${item.source}", alignX(prefs.widgetAlignment, w.toFloat(), pad), pad + 16f * density, badgePaint)
        val maxQuoteLines = when {
            safeH >= 240 -> 6
            safeH >= 170 -> 4
            else -> 2
        }
        val maxTransLines = when {
            safeH >= 240 -> 5
            safeH >= 170 -> 3
            else -> 2
        }
        val primaryLayout = buildRtlStaticLayout(item.primaryText, quotePaint, textW, align, maxQuoteLines)
        var y = pad + 26f * density
        canvas.save(); canvas.translate(pad, y); primaryLayout.draw(canvas); canvas.restore()
        y += primaryLayout.height + 6f * density
        if (y + 16f * density < h - 42f * density) {
            val transLayout = buildRtlStaticLayout(item.translationOrNote, transPaint, textW, align, maxTransLines)
            canvas.save(); canvas.translate(pad, y); transLayout.draw(canvas); canvas.restore()
        }
        return bmp
    }
}
