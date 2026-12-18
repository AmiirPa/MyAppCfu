package com.example.util

import android.content.ComponentCallbacks2

/**
 * «حالت گوشی دکمه‌ای (هانوفر)» / گوشی‌های کم‌حافظه (۲ گیگ): وقتی اندروید حافظه می‌خواهد، کش‌های قابل‌بازسازی
 * (متن آمادهٔ خواننده، متن عربی رنگی، آماده‌سازی درس، مسیرهای هنر کتاب) خالی می‌شوند. هیچ دادهٔ کاربر پاک نمی‌شود.
 */
object MemoryTrim {
    /** آیا این سطح onTrimMemory باید کش‌ها را خالی کند؟ (خالص؛ آزمون واحد) */
    @Suppress("DEPRECATION")
    fun shouldTrim(level: Int, lowRamOrKeypad: Boolean): Boolean = when {
        level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> true
        level == ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> lowRamOrKeypad
        level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> true
        level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_MODERATE -> lowRamOrKeypad
        else -> false
    }

    fun trimAll() {
        runCatching { com.example.ui.calm.trimLessonReaderCaches() }
        runCatching { com.example.ui.calm.LessonReaderPrepCache.clear() }
        runCatching { com.example.ui.calm.reading.trimArabicStyledCache() }
        runCatching { com.example.ui.calm.art.trimBuiltArtCache() }
    }
}
