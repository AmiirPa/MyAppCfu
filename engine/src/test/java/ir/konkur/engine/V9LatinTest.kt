package ir.konkur.engine

import org.junit.Assert.assertTrue
import org.junit.Test

/** v9: no UI string from the data / plan contains Latin letters (book names like «Prospect» and «PDF» are the only exceptions) */
class V9LatinTest {
    companion object {
        /** allowed Latin words: the official English book series and the file type the student opens */
        val ALLOWED = setOf("Prospect", "Vision", "PDF", "GIS")
        private val latin = Regex("[A-Za-z]+")
        fun bad(s: String): List<String> = latin.findAll(s).map { it.value }.filter { it !in ALLOWED }.toList()
    }

    private fun texts(r: PlanResult): List<String> = r.blocks.flatMap { b ->
        listOf(b.title, b.shortTitle, b.note.orEmpty()) + b.portions.flatMap { listOf(it.title, it.detail) } } + r.warnings + r.messages + r.tips

    @Test fun planStringsHaveNoLatinLetters() {
        val plans = listOf("default" to V5.plan, "hours 120" to V9Hours.plan(120).first, "hours 600" to V9Hours.plan(600).first)
        val found = plans.flatMap { (n, r) -> texts(r).filter { bad(it).isNotEmpty() }.distinct().map { "$n: $it" } }
        println("LATIN in plan strings: ${found.size} ${found.take(10)}")
        assertTrue("Latin letters in UI strings: ${found.take(10)}", found.isEmpty())
    }

    @Test fun subjectAndBookNamesHaveNoLatinLetters() {
        val found = V5.d.subjects.map { it.title } .plus(V5.d.books.flatMap { b -> listOf(b.title) + b.lessons.map { it.title } }).filter { bad(it).isNotEmpty() }
        println("LATIN in data names: ${found.size} ${found.take(10)}")
        assertTrue("Latin letters in subject / book / lesson names: ${found.take(10)}", found.isEmpty())
    }
}
