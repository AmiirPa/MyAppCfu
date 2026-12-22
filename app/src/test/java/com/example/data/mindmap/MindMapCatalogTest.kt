package com.example.data.mindmap

import com.example.data.curriculum.SubjectCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MindMapCatalogTest {

    @Test
    fun catalogCoversAll29SubjectsIncludingEveryAppSubject() {
        val maps = MindMapCatalog.maps
        assertEquals("Should contain all 29 subject mind maps", 29, maps.size)
        assertEquals("Map IDs must be unique", maps.size, maps.map { it.id }.toSet().size)

        MindMapGroup.entries.forEach { group ->
            assertTrue(
                "Group $group must contain at least one subject",
                MindMapCatalog.mapsByGroup(group).isNotEmpty()
            )
        }

        // Verify every single subject in SubjectCatalog has a corresponding MindMap
        SubjectCatalog.subjects.map { it.id }.forEach { subjectId ->
            assertNotNull(
                "Missing MindMap for SubjectCatalog subject: $subjectId",
                MindMapCatalog.mapById(subjectId)
            )
        }
        assertNotNull(MindMapCatalog.mapById("logic"))
        assertNotNull(MindMapCatalog.mapById("arooz"))
    }

    @Test
    fun everySubjectHasBooksCoveredBranchesLeavesAndProverbBackedCodings() {
        val allBranchIds = mutableSetOf<String>()
        val allCodeIds = mutableSetOf<String>()

        MindMapCatalog.maps.forEach { map ->
            assertTrue("${map.id}: centerLabel must not be blank", map.centerLabel.isNotBlank())
            assertTrue("${map.id}: centerSubLabel must not be blank", map.centerSubLabel.isNotBlank())
            assertTrue("${map.id}: booksCovered must not be blank", map.booksCovered.isNotBlank())
            assertTrue("${map.id}: expected at least 4 branches", map.branches.size >= 4)
            assertTrue("${map.id}: expected at least 4 memory codes", map.memoryCodes.size >= 4)

            map.branches.forEach { branch ->
                assertTrue("Duplicate branch id: ${branch.id}", allBranchIds.add(branch.id))
                assertTrue("${branch.id}: title blank", branch.title.isNotBlank())
                assertTrue("${branch.id}: summary blank", branch.keySummary.isNotBlank())
                assertTrue("${branch.id}: expected at least 3 leaves", branch.leaves.size >= 3)
                branch.leaves.forEach { leaf ->
                    assertTrue("${branch.id}: leaf blank", leaf.isNotBlank())
                    assertFalse("${branch.id}: raw markdown ** found", leaf.contains("**"))
                }
            }

            map.memoryCodes.forEach { card ->
                assertTrue("Duplicate code id: ${card.id}", allCodeIds.add(card.id))
                assertTrue("${card.id}: topicTitle blank", card.topicTitle.isNotBlank())
                assertTrue("${card.id}: codeWord blank", card.codeWord.isNotBlank())
                assertTrue("${card.id}: proverbOrRhyme blank", card.proverbOrRhyme.isNotBlank())
                assertTrue("${card.id}: bookTag blank", card.bookTag.isNotBlank())
                assertTrue("${card.id}: expected at least 2 decodedPairs", card.decodedPairs.size >= 2)
                card.decodedPairs.forEach { (k, v) ->
                    assertTrue("${card.id}: decoded key blank", k.isNotBlank())
                    assertTrue("${card.id}: decoded value blank", v.isNotBlank())
                    assertFalse("${card.id}: raw markdown ** in decoded pair", k.contains("**") || v.contains("**"))
                }
                assertTrue("${card.id}: storyHook blank", card.storyHook.isNotBlank())
                assertTrue("${card.id}: examHint blank", card.examHint.isNotBlank())
                assertFalse("${card.id}: raw markdown ** in codeWord", card.codeWord.contains("**"))
                assertFalse("${card.id}: raw markdown ** in proverbOrRhyme", card.proverbOrRhyme.contains("**"))
                assertFalse("${card.id}: raw markdown ** in storyHook", card.storyHook.contains("**"))
                assertFalse("${card.id}: raw markdown ** in examHint", card.examHint.contains("**"))
            }
        }

        assertEquals(allBranchIds.size, MindMapCatalog.totalBranchesCount)
        assertEquals(allCodeIds.size, MindMapCatalog.totalMemoryCodesCount)
        assertEquals(allCodeIds.size, MindMapCatalog.totalProverbsCount)
        assertTrue("Expected rich coding volume across all books", MindMapCatalog.totalMemoryCodesCount >= 210)
        assertTrue("Expected rich leaf count across all books", MindMapCatalog.totalLeavesCount >= 400)
    }

    @Test
    fun navigationAndSearchHelpersWorkCorrectly() {
        val first = MindMapCatalog.maps.first()
        val last = MindMapCatalog.maps.last()
        assertNotNull(MindMapCatalog.nextMapAfter(first.id))
        assertNull(MindMapCatalog.nextMapAfter(last.id))
        assertNull(MindMapCatalog.mapById("does_not_exist"))

        assertEquals(MindMapCatalog.maps.size, MindMapCatalog.search("").size)
        val proverbMatches = MindMapCatalog.search("مشت نمونه")
        assertTrue("Should find fonoon coding via proverb search", proverbMatches.any { it.id == "fonoon" })
        val elemMatches = MindMapCatalog.search("پدافند غیرعامل")
        assertTrue("Should find defa mind map via search", elemMatches.any { it.id == "defa" })
    }

    @Test
    fun quizGeneratorProducesValidFourOptionQuestions() {
        val mathMap = MindMapCatalog.mapById("math")!!
        val qs = com.example.ui.mindmap.MindMapQuizGenerator.generate(
            targetMaps = listOf(mathMap),
            onlyUnmemorized = false,
            memorizedIds = emptySet(),
            maxQuestions = 8,
            seed = 42
        )
        assertEquals(8, qs.size)
        qs.forEach { q ->
            assertEquals("Each question must have 4 options", 4, q.options.size)
            assertEquals("Options must be distinct", 4, q.options.toSet().size)
            assertTrue("correctIndex must be valid", q.correctIndex in 0..3)
            assertTrue("prompt must not be blank", q.promptText.isNotBlank())
        }
    }
}
