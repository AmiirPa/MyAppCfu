package com.example.data.curriculum

import com.example.ui.components.mindmap.toMindNode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** نقشهٔ مفهومی جمع‌وجور: ≤۶ شاخه، برچسب کوتاه، متن کامل در detail؛ نمودار کامل قبلی دست‌نخورده. */
class ConceptMindMapTest {

    private fun balanced(s: String): Boolean {
        val stack = ArrayList<Char>()
        for (c in s) {
            when (c) {
                '«', '(' -> stack.add(c)
                '»' -> if (stack.lastOrNull() == '«') stack.removeAt(stack.size - 1) else return false
                ')' -> if (stack.lastOrNull() == '(') stack.removeAt(stack.size - 1) else return false
            }
        }
        return stack.isEmpty()
    }

    @Test
    fun every_lesson_gets_a_small_concept_map_with_short_labels() {
        val lessons = WrittenContent.allWrittenLessons
        val errors = ArrayList<String>()
        var totalBranches = 0
        var totalLeaves = 0
        var oldBranches = 0
        var oldLeaves = 0
        lessons.forEach { raw ->
            val lesson = FlashcardAndQuizBank.getEnrichedLesson(raw)
            val map = ConceptMindMap1406.build(lesson)
            if (lesson.steps.isNotEmpty() && map.branches.isEmpty()) errors += "${lesson.id}: no branches"
            if (map.branches.size > ConceptMindMap1406.MAX_BRANCHES) errors += "${lesson.id}: ${map.branches.size} branches"
            // نقشهٔ دست‌نویس جملهٔ کامل دارد و سقف‌های HAND_* را می‌گیرد؛ نقشهٔ خودکار برچسب کوتاه.
            val rootMax = if (map.handAuthored) ConceptMindMap1406.HAND_ROOT_MAX else ConceptMindMap1406.ROOT_LABEL_MAX + 2
            val branchMax = if (map.handAuthored) ConceptMindMap1406.HAND_BRANCH_MAX else ConceptMindMap1406.BRANCH_LABEL_MAX + 2
            val leafMax = if (map.handAuthored) ConceptMindMap1406.HAND_LEAF_MAX else ConceptMindMap1406.LEAF_LABEL_MAX + 2
            if (map.rootLabel.length > rootMax) errors += "${lesson.id}: long root '${map.rootLabel}'"
            map.branches.forEach { b ->
                if (b.label.isBlank() || b.label.length > branchMax) errors += "${lesson.id}: branch label '${b.label}'"
                if (b.leaves.size > ConceptMindMap1406.MAX_LEAVES) errors += "${lesson.id}: ${b.leaves.size} leaves in '${b.label}'"
                if (!balanced(b.label)) errors += "${lesson.id}: unbalanced branch '${b.label}'"
                b.leaves.forEach { l ->
                    if (l.label.isBlank() || l.label.length > leafMax) errors += "${lesson.id}: leaf label '${l.label}'"
                    if (l.detail.isBlank()) errors += "${lesson.id}: leaf '${l.label}' without detail"
                    if (!balanced(l.label)) errors += "${lesson.id}: unbalanced leaf '${l.label}'"
                }
            }
            totalBranches += map.branches.size
            totalLeaves += map.leafCount
            val bp = UniversalLessonMindMapAndCodingEngine.getBlueprintForLesson(lesson)
            oldBranches += bp.branches.size
            oldLeaves += bp.branches.sumOf { it.leaves.size }
        }
        println(
            "CONCEPT_MAP lessons=${lessons.size} branches=$totalBranches leaves=$totalLeaves " +
                "avgBranches=${"%.1f".format(totalBranches.toDouble() / lessons.size)} avgLeaves=${"%.1f".format(totalLeaves.toDouble() / lessons.size)} " +
                "| fullDetail branches=$oldBranches leaves=$oldLeaves"
        )
        assertTrue("concept map errors (${errors.size}):\n" + errors.take(25).joinToString("\n"), errors.isEmpty())
        // «جزئیات کامل» همان نمودار قبلی است و کوچک نشده
        assertTrue(oldBranches >= totalBranches)
    }

    @Test
    fun concept_tree_draws_only_short_labels_and_keeps_full_text_for_tap() {
        val lesson = FlashcardAndQuizBank.getEnrichedLesson(WrittenContent.allWrittenLessons.first { it.id == "psych11-book-02" })
        val map = ConceptMindMap1406.build(lesson)
        // پس از پاک‌سازی، شاخهٔ «رمز حفظ» فقط وقتی هست که درس رمز گزیدهٔ معنادار دارد (پیاژه = جملهٔ رمز ← پنهان)
        assertEquals(MnemonicPurge1406.visibleCurated(lesson).isNotEmpty(), map.branches.any { it.isMnemonic })
        val root = map.toMindNode(0xFF2563EBL)
        assertEquals(map.branches.size, root.children.size)
        root.children.forEach { b ->
            assertTrue("branch draws no detail text", b.detail.isBlank())
            b.children.forEach { leaf ->
                assertTrue(leaf.detail.isBlank())
                assertTrue("tap shows the full text", leaf.note.isNotBlank())
            }
        }
    }

    @Test
    fun short_label_trims_prefix_and_cuts_on_word_boundary() {
        val a = ConceptMindMap1406.shortLabel("درس ۱: ذخیرهٔ دانشی", 30)
        assertTrue("prefix «درس ۱:» trimmed: $a", a.contains("ذخیرهٔ دانشی") && !a.startsWith("درس"))
        val b = ConceptMindMap1406.shortLabel("روش‌های مطالعه: مشاهده، مصاحبه، پرسشنامه، آزمون و آزمایش؛ و تعریف عملیاتی", 26)
        assertTrue("label is the head before «:»: $b", b.startsWith("روش‌های مطالعه") && b.length <= 26)
        val cut = ConceptMindMap1406.shortLabel("یک جملهٔ خیلی طولانی که هیچ دونقطه‌ای ندارد و باید بریده شود", 20)
        assertTrue(cut.endsWith("…"))
        assertTrue(cut.length <= 20)
        assertTrue(balanced(ConceptMindMap1406.shortLabel("«پیامبران» و «امامان» در تاریخ اسلام و نقش آنان", 18)))
    }

    @Test
    fun auto_letter_acronyms_are_shown_as_ordered_lists() {
        val lessons = WrittenContent.allWrittenLessons.take(400)
        var auto = 0
        lessons.forEach { raw ->
            val bp = UniversalLessonMindMapAndCodingEngine.getBlueprintForLesson(FlashcardAndQuizBank.getEnrichedLesson(raw))
            bp.acronyms.filter { it.isAutoLetters }.forEach { ac ->
                auto++
                assertTrue(ac.orderedText.startsWith("ترتیب: ۱) "))
                assertTrue(ac.displayText == ac.orderedText)
                bp.branches.forEach { b ->
                    b.leaves.forEach { l -> assertTrue("${raw.id}: letter-code shown in leaf '${l.label}'", !l.label.contains("«${ac.acronym}»")) }
                    assertTrue("${raw.id}: letter-code in summary", !b.summaryCode.contains("«${ac.acronym}»"))
                }
            }
        }
        println("AUTO_LETTER_ACRONYMS shownAsOrder=$auto")
    }
}
