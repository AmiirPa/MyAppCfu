package com.example.probe

import com.example.data.curriculum.FlashcardAndQuizBank
import com.example.data.curriculum.normalizedSubjectId
import com.example.ui.calm.fromZeroLessonsOf
import com.example.ui.calm.isFromZeroFoundation
import org.junit.Test

class ZeroProbeDumpTest {
    @Test
    fun dump() {
        val all = FlashcardAndQuizBank.allLessons
        val sb = StringBuilder()
        for (sid in listOf("math", "fonoon", "arabic", "english")) {
            val zs = fromZeroLessonsOf(sid, all)
            sb.append("ZPROBE SUBJECT $sid n=${zs.size}\n")
            zs.forEach { l ->
                val opt = com.example.data.catalog.OptionalLibrary1406.isOptional(l.id)
                sb.append("ZPROBE L ${l.id} | ${l.grade} | opt=$opt | ${l.title} | ex=${l.workedExamples.size} gf=${l.goldenFormulas.size} traps=${l.examTraps.size}\n")
                l.steps.forEach { s -> sb.append("ZPROBE   S ${s.stepNumber} ${s.title}\n") }
            }
        }
        val pat = Regex("^(math1-[zr]|arozero-|arooz_0|fonoon_0|arabic0-|ar-zero-|en1406-00|found1406-(en|ar|math))")
        all.filter { pat.containsMatchIn(it.id) }.forEach { l ->
            sb.append("ZPROBE ANY ${l.id} subj=${l.normalizedSubjectId()} zero=${l.isFromZeroFoundation()} grade=${l.grade} | ${l.title}\n")
        }
        println(sb.toString())
        java.io.File("build/zprobe.txt").apply { parentFile?.mkdirs() }.writeText(sb.toString())
    }
}
