package com.example.data.mindmap

import androidx.compose.runtime.Immutable

enum class MindMapGroup(val label: String, val shortLabel: String) {
    CORE_SKILLS("مهارتی و ضریب‌بالا", "مهارتی"),
    HUMANITIES_MAIN("تخصصی‌های انسانی", "تخصصی انسانی"),
    GENERAL_FINAL("عمومی، نهایی و فرهنگیان", "عمومی و فرهنگیان"),
    FOUNDATIONS_ELECTIVES("پایه (۱ تا ۹) و دروس عمومی مدرسه", "پایه و مدرسه")
}

@Immutable
data class MindMapBranch(
    val id: String,
    val title: String,
    val colorHex: Long,
    val keySummary: String,
    val leaves: List<String>,
    val bookTag: String = ""
)

@Immutable
data class MemoryCodeCard(
    val id: String,
    val topicTitle: String,
    val codeWord: String,
    val decodedPairs: List<Pair<String, String>>,
    val storyHook: String,
    val examHint: String,
    val proverbOrRhyme: String = "",
    val bookTag: String = ""
)

@Immutable
data class SubjectMindMap(
    val id: String,
    val title: String,
    val shortTitle: String,
    val group: MindMapGroup,
    val colorHex: Long,
    val centerLabel: String,
    val centerSubLabel: String,
    val branches: List<MindMapBranch>,
    val memoryCodes: List<MemoryCodeCard>,
    val booksCovered: String = ""
)
