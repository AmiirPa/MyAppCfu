package com.example.ui.components.mindmap

import com.example.data.curriculum.LessonMindMapAndCodingBlueprint
import com.example.data.curriculum.MindMapBranchNode

/*
 * تبدیل داده‌های موتور مایندمپ (UniversalLessonMindMapAndCodingEngine) و درخت‌های موضوعی
 * به گره‌های MindNode. متن هرگز کوتاه نمی‌شود؛ فقط فاصله‌های اضافه حذف می‌شوند.
 */

private fun clean(s: String): String = s.replace('\u00A0', ' ').lines().joinToString(" ") { it.trim() }.replace(Regex(" {2,}"), " ").trim()

fun branchIcon(b: MindMapBranchNode): MindNodeIcon = when {
    b.id.contains("_branch_step_") -> MindNodeIcon.STEP
    b.id.endsWith("_branch_formulas") -> MindNodeIcon.KEY
    b.id.endsWith("_branch_coding") -> MindNodeIcon.CODE
    b.id.endsWith("_branch_traps") -> MindNodeIcon.WARN
    b.id.endsWith("_branch_glossary") -> MindNodeIcon.BOOK
    else -> MindNodeIcon.STAR
}

fun leafIcon(label: String, tag: String): MindNodeIcon {
    val t = "$label $tag"
    return when {
        t.contains("قاعده") || t.contains("حکم") -> MindNodeIcon.RULE
        t.contains("کد") || t.contains("رمز") -> MindNodeIcon.CODE
        t.contains("الگو") || t.contains("شماتیک") -> MindNodeIcon.SHAPE
        t.contains("کلید") -> MindNodeIcon.KEY
        t.contains("دام") || t.contains("تله") || t.contains("هشدار") -> MindNodeIcon.WARN
        t.contains("تعریف") || t.contains("واژه") -> MindNodeIcon.BOOK
        t.contains("مفهوم") -> MindNodeIcon.TARGET
        t.contains("تکنیک") || t.contains("مثال") -> MindNodeIcon.STAR
        else -> MindNodeIcon.LEAF
    }
}

/** درخت کامل یک درس: ریشه = عنوان درس، شاخه‌ها = گام‌ها/کلیدها/کدینگ/دام/واژه‌نامه. */
fun LessonMindMapAndCodingBlueprint.toMindNode(rootColor: Long): MindNode = MindNode(
    title = clean(rootTitle),
    // مسیر «پایه • کتاب • …» روی ریشه رسم نمی‌شود (شلوغی)؛ با لمس در note در دسترس است
    note = clean(rootSubtitle),
    colorArgb = rootColor,
    icon = MindNodeIcon.TARGET,
    children = branches.map { b ->
        MindNode(
            title = clean(b.title),
            detail = clean(b.badge),
            colorArgb = b.colorHex,
            icon = branchIcon(b),
            children = b.leaves.map { l ->
                MindNode(title = clean(l.label), detail = clean(l.detail), colorArgb = b.colorHex, icon = leafIcon(l.label, l.tag))
            }
        )
    }
)

/** درخت ساده از عنوان‌ها (برای درخت‌های موضوعی AnimatedLessonDiagrams). */
fun simpleMindTree(rootTitle: String, rootSubtitle: String, rootColor: Long, branches: List<Triple<String, Long, List<String>>>): MindNode =
    MindNode(
        title = clean(rootTitle),
        detail = clean(rootSubtitle),
        colorArgb = rootColor,
        icon = MindNodeIcon.TARGET,
        children = branches.map { (title, color, leaves) ->
            MindNode(
                title = clean(title),
                colorArgb = color,
                icon = MindNodeIcon.STAR,
                children = leaves.map { MindNode(title = clean(it), colorArgb = color, icon = MindNodeIcon.LEAF) }
            )
        }
    )
