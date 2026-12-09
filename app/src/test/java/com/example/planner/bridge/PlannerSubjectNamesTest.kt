package com.example.planner.bridge

import com.example.data.curriculum.SubjectCatalog
import ir.konkur.planner.bridge.PlannerLinkRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/** the planner names its subjects with the «دروس» tab's own names: every planner subject reaches a real app subject */
class PlannerSubjectNamesTest {
    private val plannerSubjects = listOf("math", "economy", "literature", "arabic", "history", "geography", "sociology",
        "philosophy_logic", "psychology", "farsi", "dini", "english")

    @Test fun everyPlannerSubjectHasAnAppSubject() {
        for (p in plannerSubjects) {
            val host = PlannerLinkRules.hostSubjectOfPlannerSubject(p)
            assertNotNull("no app subject for planner subject $p", host)
            assertNotNull("app has no subject $host (planner $p)", SubjectCatalog.subjects.firstOrNull { it.id == host })
        }
    }

    @Test fun namesMatchTheLessonsTab() {
        fun name(p: String) = SubjectCatalog.subjects.first { it.id == PlannerLinkRules.hostSubjectOfPlannerSubject(p) }.shortTitle
        assertEquals("علوم و فنون ادبی", name("literature"))
        assertEquals("عربی", name("arabic"))
        assertEquals("جامعه‌شناسی", name("sociology"))
        assertEquals("فلسفه و منطق", name("philosophy_logic"))
        assertEquals("اقتصاد", name("economy"))
    }
}
