package com.example.ui.components.mindmap

import com.example.data.curriculum.conceptmap.ConceptMapData1406
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * جهت متن نقشهٔ مفهومی: برچسبی که حرف فارسی دارد باید پاراگراف راست‌به‌چپ بماند حتی اگر با کلمهٔ انگلیسی شروع شود،
 * هر حرف لاتین داخل یک جزیرهٔ ایزوله باشد، و تقطیع عروضی «U U - U -» به همان ترتیب نوشته‌شده در جزیرهٔ RLO بماند.
 */
class ConceptMapLabelDirectionTest {

    private val controls = Regex("[\u2066-\u2069\u202A-\u202E\u200E\u200F\u2060]")

    private fun isRtlLetter(c: Char): Boolean {
        if (!Character.isLetter(c)) return false
        val d = Character.getDirectionality(c)
        return d == Character.DIRECTIONALITY_RIGHT_TO_LEFT || d == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC
    }

    /** نخستین نویسهٔ جهت‌دار بیرون از ایزوله‌ها (قاعدهٔ P2 الگوریتم دوجهتی): 'R'، 'L' یا '?'. */
    private fun firstStrong(s: String): Char {
        var depth = 0
        for (c in s) {
            when (c) {
                '\u2066', '\u2067', '\u2068' -> { depth++; continue }
                '\u2069' -> { if (depth > 0) depth--; continue }
            }
            if (depth > 0) continue
            when (Character.getDirectionality(c)) {
                Character.DIRECTIONALITY_RIGHT_TO_LEFT, Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC -> return 'R'
                Character.DIRECTIONALITY_LEFT_TO_RIGHT -> return 'L'
            }
        }
        return '?'
    }

    /** حرف‌های لاتینی که بیرون از هر ایزوله مانده‌اند (در پاراگراف راست‌به‌چپ ترتیبشان به هم می‌ریزد). */
    private fun latinOutsideIsolates(s: String): String {
        val sb = StringBuilder()
        var depth = 0
        for (c in s) {
            when (c) {
                '\u2066', '\u2067', '\u2068' -> depth++
                '\u2069' -> if (depth > 0) depth--
                else -> if (depth == 0 && (c in 'a'..'z' || c in 'A'..'Z')) sb.append(c)
            }
        }
        return sb.toString()
    }

    private fun assertRtlLabel(raw: String) {
        val out = conceptMapDisplayText(raw, persianDigits = true)
        assertEquals("paragraph must be RTL: '$raw' -> '$out'", 'R', firstStrong(out))
        assertTrue("label must stay one line: '$out'", !out.contains('\n'))
        assertEquals("latin left outside an isolate: '$raw' -> '$out'", "", latinOutsideIsolates(out))
    }

    @Test
    fun english_first_persian_labels_stay_rtl_with_isolated_english() {
        assertRtlLabel("apple red غلط است؛ اول رنگ، بعد اسم.")
        assertRtlLabel("village روستا و farm مزرعه است.")
        assertRtlLabel("What day is it today? یعنی امروز چه روزی است؟")
        assertRtlLabel("جای فعل و فاعل عوض می‌شود: Are you a student?")
        val q = conceptMapDisplayText("What day is it today? یعنی امروز چه روزی است؟", persianDigits = true)
        assertTrue("English words kept in order inside the isolate: $q", q.contains("\u2066What day is it today"))
        // the English «?» stays with its question (else it is drawn as «?What day is it today», Hanofer shots)
        assertTrue("English question mark inside the isolate: $q", q.contains("today?\u2069"))
        val l = com.example.ui.components.BidiFormatter.formatMixedPersianText("مثال: Did you play football? یعنی «آیا فوتبال بازی کردی؟»", true)
        assertTrue("lesson text keeps «?» with the English question: $l", l.contains("football?\u2069"))
        assertTrue("Persian «؟» stays outside: $l", !l.contains("؟\u2069"))
    }

    @Test
    fun prosody_pattern_keeps_its_written_order_in_an_rtl_island() {
        val out = conceptMapDisplayText("اگر «U U - U -» آمد، متفاعلن است و بحر کامل.", persianDigits = true)
        assertEquals('R', firstStrong(out))
        val start = out.indexOf('\u202E')
        val end = out.indexOf('\u202C', start + 1)
        assertTrue("scansion must sit in an RLO island: $out", start >= 0 && end > start)
        val island = out.substring(start + 1, end).filterNot { it == ' ' || it == '\u00A0' }
        assertEquals("UU–U–", island)
        assertTrue("island is isolated (RLI before RLO): $out", start > 0 && out[start - 1] == '\u2067')
    }

    @Test
    fun pure_english_label_is_left_as_ltr_and_digits_follow_the_setting() {
        val en = conceptMapDisplayText("I have a toothache.", persianDigits = true)
        assertEquals('L', firstStrong(en))
        assertEquals("I have a toothache.", en.replace(controls, ""))
        val fa = conceptMapDisplayText("درس 3 را بخوان.", persianDigits = true)
        assertTrue("persian digits in persian mode: $fa", fa.contains('۳'))
    }

    @Test
    fun every_hand_map_label_with_persian_is_rtl_and_one_line() {
        val bad = ArrayList<String>()
        var checked = 0
        for ((id, m) in ConceptMapData1406.maps) {
            val labels = buildList {
                add(m.central)
                m.branches.forEach { b -> add(b.title); addAll(b.leaves) }
            }
            for (raw in labels) {
                if (raw.none { isRtlLetter(it) }) continue
                checked++
                val out = conceptMapDisplayText(raw, persianDigits = true)
                if (firstStrong(out) != 'R') bad += "$id not RTL: '$raw'"
                if (out.contains('\n')) bad += "$id multi-line: '$raw'"
                val stray = latinOutsideIsolates(out)
                if (stray.isNotEmpty()) bad += "$id latin '$stray' outside isolate: '$raw'"
            }
        }
        println("CONCEPT_MAP_LABEL_DIRECTION checked=$checked bad=${bad.size}")
        assertTrue("concept-map label direction errors (${bad.size}):\n" + bad.take(30).joinToString("\n"), bad.isEmpty())
    }
}
