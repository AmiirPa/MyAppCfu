package com.example.data.exam

/**
 * مدل امتحان نهایی تشریحی: هر سؤال چند بند دارد؛ هر بند پاسخ نمونه (از راهنمای تصحیح رسمی
 * برای برگه‌های واقعی)، بارم و معیار خودارزیابی دارد.
 */
data class NahaeePart(
    val label: String,
    val prompt: String,
    val options: List<String> = emptyList(),
    val modelAnswer: String,
    val score: Double,
    /** معیار نمره‌دهی (از راهنمای تصحیح یا برای تألیفی‌ها، نوشتهٔ اپ). */
    val rubric: String = ""
)

data class NahaeeQuestion(
    val number: Int,
    val instruction: String,
    val passage: String? = null,
    val parts: List<NahaeePart>,
    /** درس‌های کتاب که این سؤال از آن‌ها آمده است (شناسهٔ درس در اپ). */
    val lessonIds: List<String> = emptyList(),
    /** شمارهٔ صفحهٔ کتاب که راهنمای تصحیح رسمی ذکر کرده است. */
    val bookPages: String = ""
) {
    val score: Double get() = parts.sumOf { it.score }
}

data class NahaeePaper(
    val id: String,
    val subjectKey: String,
    val title: String,
    val session: String,
    val courseCode: String,
    val minutes: Int,
    /** true فقط برای برگهٔ واقعی آزمون نهایی با منبع راستی‌آزمایی‌شده. */
    val isReal: Boolean,
    val sourceUrl: String,
    val sourceNote: String,
    val questions: List<NahaeeQuestion>
) {
    val total: Double get() = questions.sumOf { it.score }
    val label: String get() = if (isReal) "برگهٔ واقعی نهایی" else "تألیفی (سؤال واقعی نیست)"
}
