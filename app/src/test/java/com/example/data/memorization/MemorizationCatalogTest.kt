package com.example.data.memorization

import com.example.data.curriculum.SubjectCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MemorizationCatalogTest {

    @Test
    fun everyEssentialSubjectExistsInCatalog() {
        for (id in MemorizationCatalog.subjectsWithEssentials) {
            assertEquals("unknown subject id in memorization catalog: $id", id, SubjectCatalog.getSubjectById(id).id)
        }
    }

    @Test
    fun groupsAndItemsAreNeverEmpty() {
        for (id in MemorizationCatalog.subjectsWithEssentials) {
            val groups = MemorizationCatalog.subjectEssentials(id)
            assertTrue("no groups for $id", groups.isNotEmpty())
            for (g in groups) {
                assertTrue("empty group ${g.title} in $id", g.items.isNotEmpty())
                for (item in g.items) {
                    assertTrue("blank title in ${g.title}/$id", item.title.isNotBlank())
                    assertTrue("blank detail for ${item.title} in $id", item.detail.isNotBlank())
                }
            }
        }
    }

    @Test
    fun allSpecializedAndGeneralKonkoorSubjectsHaveEssentials() {
        val required = listOf(
            "fonoon", "math", "arabic", "philosophy", "sociology", "history",
            "geography", "psychology", "economics", "farsi", "dini", "english"
        )
        for (id in required) {
            assertTrue("missing essentials for $id", MemorizationCatalog.subjectEssentialCount(id) > 0)
        }
    }
}
