package com.example.data.curriculum

/**
 * درس‌های تکمیلی تألیفی که پیش‌تر با نگاشت (aliases/retiredIds) به درس کتاب‌محور برگردانده شده بودند و به تأیید کاربر
 * (۱۴۰۵/۰۹/۱۷) دوباره در مسیر اصلی نمایش داده می‌شوند تا گام‌هایشان عمق بگیرند (LessonStepDepth1406).
 *
 * - هیچ داده‌ای حذف نمی‌شود: متن درس‌ها همان است و نگاشت‌های قدیمی در فایل‌های نمایه دست نخورده‌اند؛
 *   فقط [isRestored] پیش از بررسی «بازنشسته» در [FlashcardAndQuizBank] و در [com.example.data.LessonIdAliases.all] دیده می‌شود.
 * - نشان [BADGE] روی درس می‌نشیند تا روشن باشد این درس تألیفی است و ادعای «درس کتاب» ندارد.
 * - پیشرفت ذخیره‌شده با شناسهٔ همین درس‌ها دیگر به درس کتاب منتقل نمی‌شود و روی خود درس می‌ماند.
 */
object RestoredSupplementary1406 {
    const val BADGE = "درس تکمیلی تألیفی"

    val ids: Set<String> = hashSetOf(
        // جامعه‌شناسی (SocialBookIndex1406.aliases)
        "soc-gap-soc1-06-weber-iron-cage",
        "soc-gap-soc1-11-cultural-transformation-chain",
        "soc-gap-soc1-15-aristotle-six-systems",
        "soc-gap-soc1-thinkers-chapter-openings",
        "soc-gap-soc2-06-jean-calvin",
        "soc-gap-soc2-10-cuban-crisis-iran-famine",
        "soc-gap-soc2-14-social-revolution-jihad-treatises",
        "soc-gap-soc2-15-cultural-geography-palestine",
        "soc-gap-soc3-06-personality-persuasive-power",
        "soc-practice-01-soc1",
        "soc-practice-02-soc2",
        "soc-practice-03-soc3",
        "soc_01b_grade10_identity_mobility_control",
        "soc_02b_grade11_west_islam_modernity",
        // روان‌شناسی (PhiloMathBookIndex1406.retiredIds)
        "psych_03_perception_attention_gestalt",
        "psych_04_memory_forgetting_strategies",
        "psych11-ch01-definition-methods",
        "psych11-ch02-developmental",
        "psych11-ch05-thinking-problem-solving",
        "psych11-ch06-decision-cognitive-biases",
        "psych-practice-01-ch1-4",
        "psych-practice-02-ch5-8",
        "psych1406-07-negaresh",
        // عروض از صفر (LessonIdAliases.STRUCTURE)
        "arozero-01-heja-clap",
        "arozero-02-taghtee",
    )

    fun isRestored(id: String): Boolean = id in ids

    /**
     * درس کتابی که این درس تکمیلی قبلاً به آن نگاشت شده بود (فقط نمایهٔ علوم اجتماعی)؛ در فهرست، درس تکمیلی
     * با همان شمارهٔ بخش (sectionNumber) درست پس از آن درس کتاب می‌نشیند و از پیش‌نیازهایش جلو نمی‌افتد.
     */
    fun anchorTarget(id: String): String? = if (id !in ids) null else SocialBookIndex1406.aliases[id]
}
