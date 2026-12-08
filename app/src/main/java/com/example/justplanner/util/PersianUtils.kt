package com.example.justplanner.util

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.ui.text.font.FontFamily
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object PersianUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toPersianDigits(number: Int): String = toPersianDigits(number.toString())
    fun toPersianDigits(number: Long): String = toPersianDigits(number.toString())

    fun formatHourMinute(hour: Int, minute: Int): String {
        val h = hour.coerceIn(0, 23).toString().padStart(2, '0')
        val m = minute.coerceIn(0, 59).toString().padStart(2, '0')
        return "\u200E${toPersianDigits("$h:$m")}\u200E"
    }

    fun formatDurationPersian(minutes: Int): String {
        val safe = minutes.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return when {
            h > 0 && m > 0 -> "${toPersianDigits(h)} ساعت و ${toPersianDigits(m)} دقیقه"
            h > 0 -> "${toPersianDigits(h)} ساعت"
            else -> "${toPersianDigits(m)} دقیقه"
        }
    }

    fun formatShortDuration(minutes: Int): String {
        val safe = minutes.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return when {
            h > 0 && m > 0 -> "${toPersianDigits(h)}س ${toPersianDigits(m)}د"
            h > 0 -> "${toPersianDigits(h)} ساعت"
            else -> "${toPersianDigits(m)} دقیقه"
        }
    }

    fun currentTimePersian(): String {
        val cal = Calendar.getInstance()
        return formatHourMinute(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }

    fun currentMinutesOfDay(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun minutesToClock(totalMinutes: Int): String {
        val normalized = ((totalMinutes % 1440) + 1440) % 1440
        return formatHourMinute(normalized / 60, normalized % 60)
    }

    fun formatTimeRange(startMinutes: Int, endMinutes: Int): String {
        return "از ${minutesToClock(startMinutes)} تا ${minutesToClock(endMinutes)}"
    }

    fun parseTimeSlotRangeMinutes(timeSlot: String): Pair<Int, Int>? {
        val ascii = buildString(timeSlot.length) {
            for (ch in timeSlot) {
                when (ch) {
                    in '۰'..'۹' -> append(('0' + (ch - '۰')))
                    in '٠'..'٩' -> append(('0' + (ch - '٠')))
                    else -> append(ch)
                }
            }
        }
        val matches = Regex("(\\d{1,2}):(\\d{2})").findAll(ascii).toList()
        if (matches.size < 2) return null
        val sH = matches[0].groupValues[1].toIntOrNull() ?: return null
        val sM = matches[0].groupValues[2].toIntOrNull() ?: return null
        val eH = matches[1].groupValues[1].toIntOrNull() ?: return null
        val eM = matches[1].groupValues[2].toIntOrNull() ?: return null
        return (sH * 60 + sM) to (eH * 60 + eM)
    }

    fun formatDateKey(date: Date = Date()): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date)
    }
}

enum class AppFontChoice(val key: String, val persianTitle: String) {
    VAZIRMATN("vazirmatn", "وزیرمتن (مدرن و خوانا)"),
    NASTALIQ("nastaliq", "نستعلیق گلزار (خوشنویسی)"),
    AMIRI("amiri", "امیری (نسخ قرآنی و ادبی)"),
    LALEZAR("lalezar", "لاله‌زار (پرانرژی و تیتر)"),
    CUSTOM_FILE("custom", "فونت دلخواه از گوشی")
}

object FontRegistry {
    private val typefaceCache = ConcurrentHashMap<String, Typeface>()
    private val composeFontCache = ConcurrentHashMap<String, FontFamily>()

    fun copyPickedFontToInternal(context: Context, uri: Uri): String? {
        return try {
            val dir = File(context.filesDir, "custom_fonts")
            if (!dir.exists()) dir.mkdirs()
            val outFile = File(dir, "user_custom_font_${System.currentTimeMillis()}.ttf")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            val tf = Typeface.createFromFile(outFile)
            if (tf != null) {
                typefaceCache["custom:${outFile.absolutePath}"] = tf
                composeFontCache["custom:${outFile.absolutePath}"] = FontFamily(tf)
                outFile.absolutePath
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun getTypeface(context: Context, choice: AppFontChoice, customPath: String?): Typeface {
        val cacheKey = "${choice.key}:${customPath.orEmpty()}"
        typefaceCache[cacheKey]?.let { return it }

        val resolved = when (choice) {
            AppFontChoice.CUSTOM_FILE -> {
                if (!customPath.isNullOrBlank() && File(customPath).exists()) {
                    runCatching { Typeface.createFromFile(customPath) }.getOrNull()
                } else null
            }
            AppFontChoice.NASTALIQ -> ResourcesCompat.getFont(context, R.font.jp_gulzar)
            AppFontChoice.AMIRI -> ResourcesCompat.getFont(context, R.font.amiri)
            AppFontChoice.LALEZAR -> ResourcesCompat.getFont(context, R.font.jp_lalezar)
            AppFontChoice.VAZIRMATN -> ResourcesCompat.getFont(context, R.font.vazirmatn)
        } ?: ResourcesCompat.getFont(context, R.font.vazirmatn) ?: Typeface.DEFAULT

        typefaceCache[cacheKey] = resolved
        return resolved
    }

    fun getComposeFontFamily(context: Context, choice: AppFontChoice, customPath: String?): FontFamily {
        val cacheKey = "${choice.key}:${customPath.orEmpty()}"
        composeFontCache[cacheKey]?.let { return it }

        val ff = when (choice) {
            AppFontChoice.CUSTOM_FILE -> {
                if (!customPath.isNullOrBlank() && File(customPath).exists()) {
                    val tf = getTypeface(context, choice, customPath)
                    FontFamily(tf)
                } else {
                    buildResourceFontFamily(R.font.vazirmatn)
                }
            }
            AppFontChoice.NASTALIQ -> buildResourceFontFamily(R.font.jp_gulzar)
            AppFontChoice.AMIRI -> buildResourceFontFamily(R.font.amiri)
            AppFontChoice.LALEZAR -> buildResourceFontFamily(R.font.jp_lalezar)
            AppFontChoice.VAZIRMATN -> buildResourceFontFamily(R.font.vazirmatn)
        }

        composeFontCache[cacheKey] = ff
        return ff
    }

    private fun buildResourceFontFamily(resId: Int): FontFamily = FontFamily(
        androidx.compose.ui.text.font.Font(resId, androidx.compose.ui.text.font.FontWeight.Light),
        androidx.compose.ui.text.font.Font(resId, androidx.compose.ui.text.font.FontWeight.Normal),
        androidx.compose.ui.text.font.Font(resId, androidx.compose.ui.text.font.FontWeight.Medium),
        androidx.compose.ui.text.font.Font(resId, androidx.compose.ui.text.font.FontWeight.SemiBold),
        androidx.compose.ui.text.font.Font(resId, androidx.compose.ui.text.font.FontWeight.Bold),
        androidx.compose.ui.text.font.Font(resId, androidx.compose.ui.text.font.FontWeight.ExtraBold)
    )
}
