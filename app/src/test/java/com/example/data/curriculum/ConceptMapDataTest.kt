package com.example.data.curriculum

import com.example.data.curriculum.conceptmap.ConceptMapData1406
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * نقشه‌های مفهومیِ دست‌نویس (tools/conceptmap): هر نقشه به درسِ موجود وصل است، ۳ تا ۶ شاخه و در هر شاخه ۲ تا ۴ برگ دارد،
 * هر برگ و ایدهٔ مرکزی یک جملهٔ کامل فارسی است (بی «…»، با ی/ک فارسی، پرانتز و گیومهٔ جفت)،
 * و ConceptMindMap1406.build همان نقشه را بی‌بُرش نشان می‌دهد.
 */
class ConceptMapDataTest {

    private val sentenceEnd = charArrayOf('.', '؟', '!')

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

    private fun textErrors(where: String, s: String, max: Int, sentence: Boolean): List<String> {
        val e = ArrayList<String>()
        if (s.isBlank()) e += "$where: blank"
        if (s != s.trim()) e += "$where: untrimmed '$s'"
        if (s.length > max) e += "$where: ${s.length} > $max '$s'"
        if (s.contains('…') || s.contains("...")) e += "$where: ellipsis '$s'"
        if (s.contains('ي') || s.contains('ك')) e += "$where: Arabic yeh/kaf '$s'"
        if (s.contains('ـ')) e += "$where: tatweel '$s'"
        if (!balanced(s)) e += "$where: unbalanced '$s'"
        val last = s.trimEnd().lastOrNull()
        if (sentence && (last == null || last !in sentenceEnd)) e += "$where: not a complete sentence '$s'"
        return e
    }

    @Test
    fun every_hand_map_is_well_formed_and_targets_an_existing_lesson() {
        val ids = FlashcardAndQuizBank.allLessons.mapTo(HashSet()) { it.id }
        val errors = ArrayList<String>()
        assertTrue("no hand-authored maps", ConceptMapData1406.maps.isNotEmpty())
        assertEquals(ConceptMapData1406.MAP_COUNT, ConceptMapData1406.maps.size)
        for ((id, m) in ConceptMapData1406.maps) {
            if (id !in ids) errors += "$id: lesson not in the main path"
            if (m.source.isBlank()) errors += "$id: no source"
            errors += textErrors("$id central", m.central, ConceptMindMap1406.HAND_ROOT_MAX, sentence = true)
            if (m.branches.size !in 3..6) errors += "$id: ${m.branches.size} branches"
            if (m.branches.map { it.title }.toSet().size != m.branches.size) errors += "$id: duplicate branch titles"
            m.branches.forEach { b ->
                errors += textErrors("$id branch", b.title, ConceptMindMap1406.HAND_BRANCH_MAX, sentence = false)
                if (b.leaves.size !in 2..4) errors += "$id «${b.title}»: ${b.leaves.size} leaves"
                b.leaves.forEach { l -> errors += textErrors("$id «${b.title}» leaf", l, ConceptMindMap1406.HAND_LEAF_MAX, sentence = true) }
            }
        }
        println("HAND_CONCEPT_MAPS maps=${ConceptMapData1406.maps.size} branches=${ConceptMapData1406.maps.values.sumOf { it.branches.size }} leaves=${ConceptMapData1406.maps.values.sumOf { m -> m.branches.sumOf { it.leaves.size } }}")
        assertTrue("hand concept map errors (${errors.size}):\n" + errors.take(30).joinToString("\n"), errors.isEmpty())
    }

    @Test
    fun build_prefers_the_hand_map_and_never_truncates_it() {
        val byId = FlashcardAndQuizBank.allLessons.associateBy { it.id }
        for ((id, h) in ConceptMapData1406.maps) {
            val lesson = FlashcardAndQuizBank.getEnrichedLesson(byId.getValue(id))
            val map = ConceptMindMap1406.build(lesson)
            assertTrue("$id: hand map not used", map.handAuthored)
            assertEquals("$id root", h.central, map.rootLabel)
            assertEquals("$id branch count", h.branches.size, map.branches.size)
            h.branches.zip(map.branches).forEach { (hb, b) ->
                assertEquals("$id branch label", hb.title, b.label)
                assertEquals("$id «${hb.title}» leaves shown whole", hb.leaves, b.leaves.map { it.label })
                b.leaves.forEach { assertTrue("$id: leaf without tap text", it.detail.isNotBlank()) }
            }
        }
    }

    /** گزارش پوشش برای دسته‌های بعدی: در هر درس (subject) به ترتیب مسیر اصلی، چند درس نقشهٔ دستی دارند و ۱۵ درسِ بعدیِ بی‌نقشه. */
    @Test
    fun print_coverage_and_next_batch_in_curriculum_order() {
        val bySubject = LinkedHashMap<String, MutableList<ZeroLesson>>()
        FlashcardAndQuizBank.allLessons.forEach { bySubject.getOrPut(it.normalizedSubjectId()) { ArrayList() }.add(it) }
        val codes = MeaningfulMnemonicsData1406.codes.keys
        bySubject.forEach { (subject, lessons) ->
            val maps = lessons.count { ConceptMapData1406.forLesson(it.id) != null }
            val coded = lessons.count { it.id in codes }
            val next = lessons.filter { ConceptMapData1406.forLesson(it.id) == null }.take(15).joinToString(",") { it.id }
            println("HAND_MAP_COVERAGE $subject lessons=${lessons.size} maps=$maps codedLessons=$coded next=$next")
        }
        println("HAND_MAP_FONOON_ALL=" + bySubject["fonoon"].orEmpty().filter { ConceptMapData1406.forLesson(it.id) == null }.joinToString(",") { it.id })
        println("HAND_MAP_ORDER farsi first20=" + bySubject["farsi"].orEmpty().take(20).joinToString(",") { it.id })
    }

    @Test
    fun lessons_without_a_hand_map_keep_the_automatic_map() {
        val lesson = WrittenContent.allWrittenLessons.first { ConceptMapData1406.forLesson(it.id) == null }
        val map = ConceptMindMap1406.build(FlashcardAndQuizBank.getEnrichedLesson(lesson))
        assertTrue(!map.handAuthored)
        map.branches.forEach { b -> b.leaves.forEach { assertTrue(it.label.length <= ConceptMindMap1406.LEAF_LABEL_MAX + 2) } }
    }
}
