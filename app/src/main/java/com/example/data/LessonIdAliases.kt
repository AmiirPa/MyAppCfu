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
    val STRUCTURE: Map<String, String> = mapOf(
        "arabic_0000_absolute_zero_7th_to_12th_khodemoni" to "arabic0-00-paye-01-horoof-harakat",
        "arabic_step03_complete_14_sigha_tables" to "arabic0-00-paye-07-mazi",
        "arabic_00_sigha_hand_code" to "arabic0-00-paye-07-mazi",
        "found1406-ar-03-pronouns" to "arabic0-00-paye-06-zamir",
        "english_00_seventh_grade_train" to "english_10_vision1_lesson1_saving_nature",
        "math_00_elementary_school" to "math1-10-ch1-quadratic-master",
        "hist_00_elementary_to_9th_zero" to "hist_10_ch1_ancient_world_mesopotamia_egypt",
        "aroozm1406-01-rhythm-clap" to "arooz_03_samaei_rhythms",
        "aroozm1406-02-taghtee" to "arooz_02_cutting_u_dash",
        "arozero-01-heja-clap" to "arooz_01_syllables_zero",
        "arozero-02-taghtee" to "arooz_02_cutting_u_dash",
        "math_01b_powers_radicals_identities" to "math12-ch3-nth-root-rational-power",
    )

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
        for (m in sources) for ((k, v) in m) {
            // درس تکمیلی بازگردانده خودش در مسیر اصلی است؛ پیشرفتش نباید به درس کتاب منتقل شود.
            if (com.example.data.curriculum.RestoredSupplementary1406.isRestored(k)) continue
            out.putIfAbsent(k, v)
        }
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
