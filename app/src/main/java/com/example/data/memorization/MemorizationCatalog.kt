package com.example.data.memorization

import com.example.data.curriculum.SubjectCatalog

/*
 * «حفظ‌کردنی‌ها»
 * --------------
 * هرچیزی که دانش‌آموز قطعا برای کنکور انسانی ۱۴۰۶، امتحانات نهایی و فرهنگیان
 * باید حفظ کند؛ تفکیک‌شده برای هر درس در بخش اختصاصی خودش:
 * فرمول‌ها، تعریف‌ها، فهرست‌ها، قاعده‌ها، تاریخ‌ها، وزن‌های عروضی، آیه و پیام‌ها و واژگان.
 */

enum class MemoKind(val label: String) {
    FORMULA("فرمول"),
    DEFINITION("تعریف"),
    LIST("فهرست"),
    RULE("قاعده"),
    DATE("تاریخ"),
    WORDS("واژه"),
    METER("وزن"),
    VERSE("آیه و پیام")
}

data class MemoItem(val title: String, val detail: String)

data class MemoGroup(
    val title: String,
    val kind: MemoKind,
    val items: List<MemoItem>
)

object MemorizationCatalog {

    private val allBanks: Map<String, List<MemoGroup>> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val merged = LinkedHashMap<String, List<MemoGroup>>()
        val sources = listOf(
            MemorizationSpecializedPart1.groups,
            MemorizationSpecializedPart2.groups,
            MemorizationGeneralAndFinal.groups,
            MemorizationFoundationAndElectives.groups
        )
        for (source in sources) {
            for ((subjectId, groups) in source) {
                val existing = merged[subjectId]
                merged[subjectId] = if (existing == null) groups else existing + groups
            }
        }
        merged
    }

    fun subjectEssentials(subjectId: String): List<MemoGroup> = allBanks[subjectId].orEmpty()

    fun subjectEssentialCount(subjectId: String): Int = subjectEssentials(subjectId).sumOf { it.items.size }

    /** تمام دروسی که در SubjectCatalog تعریف شده‌اند و بانک حفظ‌کردنی دارند. */
    val subjectsWithEssentials: Set<String>
        get() = allBanks.keys.filterTo(LinkedHashSet()) {
            SubjectCatalog.getSubjectById(it).id == it
        }
}
