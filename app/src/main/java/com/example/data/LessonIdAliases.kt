package com.example.data

import com.example.data.curriculum.PhiloMathBookIndex1406
import com.example.data.curriculum.PersianBookIndex1406
import com.example.data.curriculum.SocialBookIndex1406
import com.example.data.curriculum.DiniEnglishBookIndex1406
import com.example.data.firebase.CloudLessonProgress
import com.example.data.curriculum.FarhangianBookIndex1406
import com.example.data.curriculum.ArabicBookIndex1406
import com.example.data.curriculum.BookIndex1406

/**
 * شناسهٔ قدیمی درس → شناسهٔ درس کتاب‌محور v7.
 * وقتی درسی تکراری یا نادرست حذف و در درس کتاب‌محور ادغام می‌شود، شناسهٔ قدیمی‌اش این‌جا ثبت می‌شود
 * تا نشانک‌ها، پیشرفت ذخیره‌شده و پیوندهای قدیمی به درس جدید برسند.
 *
 * - هر بخش محتوا نقشهٔ خودش را در یک خط به [sources] اضافه می‌کند (برای ادغام بی‌تداخل شاخه‌ها)،
 *   یا خط‌هایش را به [STRUCTURE] می‌افزاید: `"شناسه-قدیمی" to "شناسه-تازه",`
 * - مقصد باید یک ZeroLesson.id موجود باشد و کلید نباید درس زنده باشد (LessonIdAliasesTest).
 * - پیشرفت هنگام بارگذاری با [remapProgress] منتقل می‌شود (KonkoorViewModel)، و Route.Lesson با [resolve] باز می‌شود.
 * - فهرست کامل درس‌های هرس‌شده در docs/v7-optional.md است.
 */
object LessonIdAliases {

    /** v7 structure: درس‌های «از صفر/زیر صفر» که به درس معادل کتاب دهم تا دوازدهم منتقل شدند. */
    val STRUCTURE: Map<String, String> = emptyMap()
    // (هرس ساختاری v7 برگردانده شد: درس‌های «از صفر» دوباره درس زنده‌اند، پس نگاشتی برایشان لازم نیست.)

    private val sources: List<Map<String, String>> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        listOf(
            PhiloMathBookIndex1406.aliases, // منطق، فلسفه، روان‌شناسی، اقتصاد، ریاضی و آمار (tools/v7books/retired.py)
            PersianBookIndex1406.aliases, // فارسی و علوم و فنون ادبی (tools/persian_ketab1406)
            SocialBookIndex1406.aliases, // تاریخ، جغرافیا، جامعه‌شناسی (tools/social1406/retired.py)
            DiniEnglishBookIndex1406.aliases, // دین و زندگی ۱–۳ و انگلیسی Vision 1–3 (tools/v7dini)
            STRUCTURE, // هرس ساختاری v7 (docs/v7-optional.md)
            FarhangianBookIndex1406.aliases, // فرهنگیان (tools/farhangian_v7)
            ArabicBookIndex1406.aliases, // عربی زبان قرآن ۱ تا ۳ (tools/v7arabic/retired.py)
            BookIndex1406.aliases, // نمایهٔ کتاب رسمی: دین ۳ تکراری و رمزهای فلسفه (BookIndex1406.kt)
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

    /**
     * پیشرفت ذخیره‌شده را با شناسه‌های تازه کلید می‌کند. اگر دو رکورد (قدیمی و تازه) به یک درس
     * برسند ادغام می‌شوند: تکمیل/نشان = یا، تسلط = بیشینه، یادداشت‌ها پشت سر هم.
     */
    fun remapProgress(records: List<CloudLessonProgress>): Map<String, CloudLessonProgress> {
        if (records.isEmpty()) return emptyMap()
        val out = LinkedHashMap<String, CloudLessonProgress>(records.size)
        for (r in records) {
            val target = resolve(r.lessonId)
            val moved = if (target == r.lessonId) r else r.copy(lessonId = target)
            val existing = out[target]
            out[target] = when {
                existing == null -> moved
                // رکوردی که از اول روی شناسهٔ تازه بوده پایه است تا سند ابری درست به‌روز شود.
                target == r.lessonId -> merge(moved, existing)
                else -> merge(existing, moved)
            }
        }
        return out
    }

    private fun merge(base: CloudLessonProgress, other: CloudLessonProgress): CloudLessonProgress {
        val note = listOf(base.userNote, other.userNote).filter { it.isNotBlank() }.distinct().joinToString("\n")
        return base.copy(
            isCompleted = base.isCompleted || other.isCompleted,
            isBookmarked = base.isBookmarked || other.isBookmarked,
            masteryPercent = maxOf(base.masteryPercent, other.masteryPercent),
            userNote = note
        )
    }
}
