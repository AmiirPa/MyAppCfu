package com.example.data

import com.example.data.curriculum.PhiloMathBookIndex1406
import com.example.data.curriculum.PersianBookIndex1406

/**
 * شناسهٔ قدیمی درس → شناسهٔ درس کتاب‌محور v7.
 * وقتی درسی تکراری یا نادرست حذف و در درس کتاب‌محور ادغام می‌شود، شناسهٔ قدیمی‌اش این‌جا ثبت می‌شود
 * تا نشانک‌ها، پیشرفت ذخیره‌شده و پیوندهای قدیمی به درس جدید برسند.
 * هر بخش محتوا نقشهٔ خودش را در یک خط به [sources] اضافه می‌کند (برای ادغام بی‌تداخل شاخه‌ها).
 */
object LessonIdAliases {
    private val sources: List<Map<String, String>> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        listOf(
            PhiloMathBookIndex1406.aliases, // منطق، فلسفه، روان‌شناسی، اقتصاد، ریاضی و آمار (tools/v7books/retired.py)
            PersianBookIndex1406.aliases, // فارسی و علوم و فنون ادبی (tools/persian_ketab1406)
        )
    }

    /** همهٔ نگاشت‌ها در یک نقشه (اولین منبع برنده است). */
    val all: Map<String, String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val out = HashMap<String, String>()
        for (m in sources) for ((k, v) in m) out.putIfAbsent(k, v)
        out
    }

    /** شناسهٔ نهایی؛ زنجیرهٔ نگاشت را دنبال می‌کند (حداکثر ۵ گام، بدون حلقه). */
    fun resolve(id: String): String {
        var cur = id
        repeat(5) { cur = all[cur] ?: return cur }
        return cur
    }
}
