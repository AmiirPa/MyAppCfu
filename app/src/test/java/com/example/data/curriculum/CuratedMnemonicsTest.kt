package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * رمزهای حافظهٔ معنادار (CuratedMnemonics1406)، جایگزینی رمزهای قالبی گام‌ها (MnemonicQuality1406)
 * و رمز اصلی موتور سرعت (AdvancedMnemonicEngine) — هیچ رمز قبلی حذف نمی‌شود (legacy…).
 */
class CuratedMnemonicsTest {

    private val arabicYehKaf = charArrayOf('\u064A', '\u0643', '\u0649')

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
    fun curated_mnemonics_are_complete_unique_and_meaningful() {
        val all = CuratedMnemonics1406.all
        println("CURATED_MNEMONICS count=${all.size} bySubject=${all.groupingBy { it.subjectId }.eachCount()}")
        assertTrue("expected at least 55 curated mnemonics, got ${all.size}", all.size >= 55)
        assertEquals("duplicate curated ids", all.size, all.map { it.id }.toSet().size)
        all.forEach { cm ->
            assertTrue("${cm.id}: code blank", cm.code.isNotBlank())
            assertTrue("${cm.id}: howItMaps blank", cm.howItMaps.isNotBlank())
            assertTrue("${cm.id}: needs ≥2 cue→fact items", cm.items.size >= 2)
            assertTrue("${cm.id}: source must name the book and grade", cm.source.contains("(") && cm.source.length >= 8)
            assertTrue("${cm.id}: needs a lesson prefix or title keyword", cm.lessonPrefixes.isNotEmpty() || cm.titleKeywords.isNotEmpty())
            listOf(cm.code, cm.howItMaps, cm.topic).forEach { t ->
                assertFalse("${cm.id}: Arabic ی/ک in Persian text: $t", t.any { it in arabicYehKaf })
                assertTrue("${cm.id}: unbalanced «» or (): $t", balanced(t))
            }
            assertFalse("${cm.id}: tatweel letter-code", cm.code.contains("ـ"))
            if (cm.kind == MnemonicKind.ACROSTIC) {
                // سرواژه فقط وقتی مجاز است که خودِ نشانه‌ها همان حروف یک واژهٔ واقعی باشند
                assertTrue("${cm.id}: acrostic word missing", cm.acrosticWord.isNotBlank())
                assertEquals("${cm.id}: cue letters must spell the word", cm.acrosticWord, cm.items.joinToString("") { it.first.take(1) })
            }
        }
    }

    @Test
    fun curated_prefixes_match_real_lessons() {
        val lessons = WrittenContent.allWrittenLessons
        val unmatched = CuratedMnemonics1406.all.filter { cm ->
            cm.lessonPrefixes.isNotEmpty() && lessons.none { l ->
                cm.lessonPrefixes.any { p -> l.id == p || (l.id.startsWith(p) && !l.id[p.length].isDigit()) }
            }
        }.map { it.id }
        assertTrue("curated mnemonics whose lesson prefix matches no lesson: $unmatched", unmatched.isEmpty())
        val withCurated = lessons.count { CuratedMnemonics1406.forLesson(it).isNotEmpty() }
        println("CURATED_LESSONS lessonsWithCurated=$withCurated of ${lessons.size}")
        assertTrue("expected curated codes on at least 30 lessons, got $withCurated", withCurated >= 30)
    }

    @Test
    fun bank_upgrades_keep_legacy_and_hide_offensive_code() {
        val bank = BismillahAndMnemonicsCurriculum.allMnemonicCodes
        val upgraded = bank.filter { it.id in CuratedMnemonics1406.upgradedBankIds }
        assertEquals(CuratedMnemonics1406.upgradedBankIds.size, upgraded.size)
        upgraded.forEach { item ->
            assertTrue("${item.id}: legacy code must be kept", item.legacyAcronymCode.isNotBlank())
            assertTrue("${item.id}: howItMaps", item.howItMaps.isNotBlank())
            assertFalse("${item.id}: still a tatweel letter-code", item.acronymCode.contains("ـ"))
        }
        bank.forEach { item ->
            assertFalse("${item.id}: offensive code visible", item.acronymCode.contains("قـحـب") || item.decodedMeaning.contains("قـحـب"))
        }
        // «قـحـب» فقط در فیلد پنهانِ legacy می‌ماند
        assertTrue(bank.any { it.legacyAcronymCode.contains("قـحـب") })
        val naqese = bank.first { it.id == "mn_ar_4" }
        assertFalse("ما زالَ is not in the 1405 book (عربی ۲، درس ۷)", naqese.acronymCode.contains("ما زال") || naqese.decodedMeaning.contains("ما زال"))
        val fon = bank.first { it.id == "mn_fon_1" }
        assertFalse("سبک عراقی از قرن ۷ است، نه ۶", fon.decodedMeaning.contains("عراقی (قرن ۶"))
    }

    @Test
    fun fake_letter_codes_are_detected_and_listed_in_order() {
        assertTrue(MnemonicQuality1406.isFakeLetterCode("«ر-ا-ب»: رمزگردانی، اندوزش، بازیابی!"))
        assertTrue(MnemonicQuality1406.isFakeLetterCode("«شَم‌مَتَب»: شکل‌زمینه، مجاورت، مشابهت، تداوم، بستن."))
        assertFalse(MnemonicQuality1406.isFakeLetterCode("«قدَّم» = جلو فرستاد (تمام شد)؛ «أخَّر» = پشت سر گذاشت."))
        assertFalse(MnemonicQuality1406.isFakeLetterCode("«۳-۸-۳»: لبخند ۳ ماهه، غریبه ۸ ماهه، موازی ۳ ساله."))
        assertFalse(MnemonicQuality1406.isFakeLetterCode("رمزگردانی، اندوزش، بازیابی"))
        val ordered = MnemonicQuality1406.orderedList("«ر-ا-ب»: رمزگردانی، اندوزش، بازیابی!")
        assertNotNull(ordered)
        assertTrue(ordered!!.startsWith(MnemonicQuality1406.ORDER_PREFIX))
        val i1 = ordered.indexOf("رمزگردانی"); val i2 = ordered.indexOf("اندوزش"); val i3 = ordered.indexOf("بازیابی")
        assertTrue("items kept in order: $ordered", i1 in 0 until i2 && i2 < i3)
        assertFalse("letter code not shown: $ordered", ordered.contains("ر-ا-ب"))
        val withNote = MnemonicQuality1406.orderedList("«ش‌م‌س» = شخصیت، مالکیت، سازمان؛ امروز «س» برنده است.")
        assertNotNull(withNote)
        assertTrue(withNote!!.startsWith("ترتیب: ۱. شخصیت"))
    }

    @Test
    fun templated_step_codes_are_replaced_with_related_ones_and_legacy_is_kept() {
        val lessons = WrittenContent.allWrittenLessons
        var before = 0
        var after = 0
        val byKind = HashMap<MnemonicQuality1406.TemplateKind, IntArray>() // [before, after]
        var curatedUsed = 0
        var cueUsed = 0
        var orderUsed = 0
        val errors = ArrayList<String>()
        val examples = ArrayList<String>()
        lessons.forEach { raw ->
            val filled = LessonStepFills1406.apply(raw)
            val improved = MnemonicQuality1406.apply(filled)
            filled.steps.zip(improved.steps).forEach { (old, new) ->
                val kind = MnemonicQuality1406.templateKind(old.memoryTrick) ?: return@forEach
                before++
                byKind.getOrPut(kind) { IntArray(2) }[0]++
                if (MnemonicQuality1406.templateKind(new.memoryTrick) != null) {
                    after++
                    byKind.getValue(kind)[1]++
                    return@forEach
                }
                if (new.legacyMemoryTrick != old.memoryTrick) errors += "${raw.id}/${old.title}: legacy not kept"
                if (!balanced(new.memoryTrick)) errors += "${raw.id}/${old.title}: unbalanced: ${new.memoryTrick.take(80)}"
                if (new.memoryTrick.contains("شکار کلیدواژه")) errors += "${raw.id}: still generic"
                when {
                    new.memoryTrick.startsWith(MnemonicQuality1406.CURATED_PREFIX) -> curatedUsed++
                    new.memoryTrick.startsWith(MnemonicQuality1406.CUE_PREFIX) -> cueUsed++
                    new.memoryTrick.startsWith(MnemonicQuality1406.ORDER_PREFIX) -> orderUsed++
                }
                if (examples.size < 12 && before % 37 == 1) examples += "${raw.id} | ${old.memoryTrick.take(50)} ⟹ ${new.memoryTrick.take(160)}"
            }
            // فقط memoryTrick عوض می‌شود؛ تعداد و متن گام‌ها همان است
            assertEquals(filled.steps.size, improved.steps.size)
            filled.steps.zip(improved.steps).forEach { (a, b) ->
                assertEquals(a.title, b.title)
                assertEquals(a.simpleExplanation, b.simpleExplanation)
            }
        }
        println("MNEMONIC_QUALITY templatedBefore=$before templatedAfter=$after curated=$curatedUsed cueFact=$cueUsed ordered=$orderUsed " +
            "byKind=" + byKind.entries.joinToString { "${it.key}:${it.value[0]}→${it.value[1]}" })
        examples.forEach { println("MNEMONIC_QUALITY_EXAMPLE $it") }
        errors.take(30).forEach { println("MNEMONIC_QUALITY_ERROR $it") }
        assertTrue("errors:\n" + errors.take(20).joinToString("\n"), errors.isEmpty())
        assertTrue("expected templated codes to detect before upgrade, got $before", before >= 1)
        assertTrue("at most 20% templated codes may remain (got $after of $before)", after * 100 <= before * 20)
    }

    @Test
    fun enriched_lessons_show_the_improved_code() {
        // درسی که گامِ رمزِ قالبی دارد (soc3-01 اگر هست)؛ بعد از غنی‌سازی رمز قالبی دیده نمی‌شود و متن قبلی در legacy می‌ماند
        val lessons = WrittenContent.allWrittenLessons
        fun firstTemplated(l: ZeroLesson) = LessonStepFills1406.apply(l).steps.firstOrNull { MnemonicQuality1406.templateKind(it.memoryTrick) != null }
        val lesson = lessons.firstOrNull { it.id == "soc3-01" && firstTemplated(it) != null } ?: lessons.first { firstTemplated(it) != null }
        val oldStep = firstTemplated(lesson)!!
        val enriched = FlashcardAndQuizBank.getEnrichedLesson(lesson)
        val step = enriched.steps.first { it.title == oldStep.title }
        println("ENRICHED_EXAMPLE ${lesson.id} | ${oldStep.memoryTrick.take(60)} ⟹ ${step.memoryTrick.take(160)}")
        assertTrue("${lesson.id}: templated code still shown: ${step.memoryTrick}", MnemonicQuality1406.templateKind(step.memoryTrick) == null)
        // پس از پاک‌سازی (MnemonicPurge1406) فقط کد معنادار دیده می‌شود؛ بقیه خالی و در legacy
        assertTrue(step.memoryTrick.isBlank() || MnemonicPurge1406.isMeaningful(step.memoryTrick))
        assertTrue("${lesson.id}: legacy text kept", step.legacyMemoryTrick.isNotBlank())
    }

    @Test
    fun advanced_engine_uses_book_correct_dini_and_psychology_codes_and_keeps_legacy() {
        val lessons = WrittenContent.allWrittenLessons
        val dini3 = lessons.filter { it.id.startsWith("dini3-") }
        assertTrue(dini3.isNotEmpty())
        dini3.forEach { l ->
            val m = AdvancedMnemonicEngine.getMethodForLesson(l)
            assertFalse("${l.id}: old ذاتی/صفاتی/افعالی scheme still primary", m.mnemonicCode.contains("توحید صفاتی"))
            assertFalse("${l.id}: algorithm still says توحید افعالی", m.fiveSecondAlgorithm.contains("توحید افعالی"))
        }
        val tohid = AdvancedMnemonicEngine.getMethodForLesson(dini3.first { it.id.startsWith("dini3-02") })
        listOf("خالقیت", "مالکیت", "ولایت", "ربوبیت").forEach { assertTrue("missing $it", tohid.mnemonicCode.contains(it)) }
        assertTrue(tohid.legacyMnemonicCode.isNotBlank())

        val psych = lessons.filter { it.id.startsWith("psych11-book-") }
        assertTrue(psych.isNotEmpty())
        psych.forEach { l ->
            val m = AdvancedMnemonicEngine.getMethodForLesson(l)
            assertTrue("${l.id}: legacy code kept", m.legacyMnemonicCode.isNotBlank())
            assertFalse("${l.id}: wrong chapter map", m.mnemonicCode.contains("فصل ۷ (ارزیابی)"))
        }
        lessons.forEach { l ->
            val m = AdvancedMnemonicEngine.getMethodForLesson(l)
            assertFalse("${l.id}: offensive code", (m.mnemonicCode + m.fiveSecondAlgorithm).contains("قـحـب"))
        }
    }
}
