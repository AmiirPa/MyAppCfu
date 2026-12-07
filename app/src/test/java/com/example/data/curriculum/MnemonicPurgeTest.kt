package com.example.data.curriculum

import com.example.data.memorization.LessonMemo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * پاک‌سازی کدهای حفظی (کاربر ۱۴۰۵/۰۹/۱۶): هیچ کدِ نمایش‌داده‌شده‌ای رشتهٔ حروف/سرواژه یا تشبیه بچگانه نیست،
 * و هیچ کدی از داده حذف نمی‌شود (متن پنهان در legacy می‌ماند).
 */
class MnemonicPurgeTest {

    /** الگوهای ممنوع در هر کدِ نمایش‌داده‌شده. */
    private val bannedSimile = Regex("(?:^|\\s)(?:مثل|مثلِ|انگار|نامرئی|همچون)(?=\\s|$|[،؛])")
    private val bannedQuotedLetters = Regex("«[\\u0621-\\u06D3\\u064B-\\u0652]{2,7}»\\s*[—:=(\\-]")

    private fun assertNotBanned(where: String, text: String) {
        assertFalse("$where: letter string/acrostic shown: $text", MnemonicPurge1406.isLetterString(text))
        assertFalse("$where: quoted letter code shown: $text", bannedQuotedLetters.containsMatchIn(text))
        assertFalse("$where: simile shown: $text", bannedSimile.containsMatchIn(text))
        assertFalse("$where: cue→fact filler shown: $text", text.contains("نشانه ← واقعیت"))
        assertFalse("$where: templated exam formula shown: $text", text.contains("شکار کلیدواژه"))
    }

    @Test
    fun known_bad_codes_are_hidden() {
        listOf(
            "رمز «کذاالل»: کان، ذا، اذا، ال، لا",
            "«صامب» — صارَ، أصبحَ، ما زالَ، باتَ",
            "«پچژگ»: پ، چ، ژ، گ چهار حرف فارسی‌اند",
            "رمز «پـ تـ ضـ ج»",
            "«ر-ا-ب»: رمزگردانی، اندوزش، بازیابی!",
            "فتحه مثل کلاه کج روی حرف است",
            "تنوین = نون نامرئی آخر کلمه",
            "نشانه ← واقعیت: معرفت ← شناخت | وحی ← قرآن",
            "ترتیب: ۱) رمزگردانی  ۲) اندوزش  ۳) بازیابی",
            "فرمول ۲۰ نهایی و تست: اول شکار کلیدواژه، دوم حذف گزینهٔ معکوس، سوم تطبیق دقیق با حکم کتاب!",
            "قلاب حافظه «معادله خط»: اول شیب، بعد نقطه شروع؛ افقی را در شیب ضرب کن، نقطه شروع را اضافه کن.",
            "هر عضو خانه در نگهداری و نظم خانه نقش دارد.",
            "«د ۴۳۱، ب ۴۴۷، م ۴۶۳»: دندانقان، بغداد، ملازگرد."
        ).forEach { code ->
            assertFalse("should be hidden: $code", MnemonicPurge1406.isMeaningful(code))
            assertEquals("", MnemonicPurge1406.display(code))
        }
    }

    @Test
    fun hard_material_codes_are_kept() {
        listOf(
            "جنگ ۳۱ شهریور ۱۳۵۹ شروع شد، خرمشهر ۳ خرداد ۱۳۶۱ آزاد شد.",
            "«کانَ = اولی ضمه، دومی فتحه | إِنَّ = اولی فتحه، دومی ضمه» (دقیقاً برعکس هم).",
            "انتساب = نسبت تولد؛ اکتساب = کسب با تلاش.",
            "«از تالی به مقدم راه نیست، مگر با نقیض»"
        ).forEach { code ->
            assertTrue("should be kept: $code", MnemonicPurge1406.isMeaningful(code))
        }
    }

    @Test
    fun curated_acrostics_are_hidden_and_contrasts_kept() {
        CuratedMnemonics1406.all.forEach { cm ->
            if (cm.kind == MnemonicKind.ACROSTIC) assertFalse("${cm.id}: acrostic visible", MnemonicPurge1406.isCuratedVisible(cm))
            if (cm.kind == MnemonicKind.CONTRAST) assertTrue("${cm.id}: contrast hidden", MnemonicPurge1406.isCuratedVisible(cm))
            if (MnemonicPurge1406.isCuratedVisible(cm)) assertNotBanned("curated ${cm.id}", cm.code)
        }
    }

    @Test
    fun no_displayed_code_matches_letter_string_or_simile_patterns_and_nothing_is_deleted() {
        val lessons = WrittenContent.allWrittenLessons
        var stepCodes = 0
        var stepHidden = 0
        var stepKept = 0
        var lineHidden = 0
        val examples = ArrayList<String>()
        val keptExamples = ArrayList<String>()
        lessons.forEach { raw ->
            val pre = com.example.ui.components.ArabicTextProcessor.enrichLessonContent(
                MnemonicQuality1406.apply(LessonStepFills1406.apply(raw))
            )
            val lesson = MnemonicPurge1406.apply(pre)
            assertEquals("${raw.id}: step count", pre.steps.size, lesson.steps.size)
            lesson.steps.forEachIndexed { i, s ->
                val old = pre.steps[i].memoryTrick
                assertEquals("${raw.id}#$i: explanation untouched", pre.steps[i].simpleExplanation, s.simpleExplanation)
                if (old.isNotBlank()) stepCodes++
                if (s.memoryTrick.isBlank() && old.isNotBlank()) {
                    stepHidden++
                    assertTrue("${raw.id}#$i: hidden code must stay in legacyMemoryTrick", s.legacyMemoryTrick.isNotBlank())
                    if (examples.size < 5 && stepHidden % 211 == 3) examples += "${raw.id} | ${old.take(90)} ⟹ (پنهان)"
                }
                val shown = MnemonicPurge1406.display(s.memoryTrick)
                if (shown.isNotBlank()) {
                    stepKept++
                    assertNotBanned("${raw.id} step ${i + 1}", shown)
                    if (keptExamples.size < 5 && stepKept % 23 == 1) keptExamples += "${raw.id} | ${shown.take(120)}"
                }
            }
            (lesson.keyPoints + lesson.goldenFormulas).forEach { line ->
                if (MnemonicPurge1406.isCodeLine(line)) assertNotBanned("${raw.id} key/golden", line)
            }
            // نکته/فرمولی که پنهان شد در legacyHiddenCodes مانده است
            val removed = (pre.keyPoints.size + pre.goldenFormulas.size) - (lesson.keyPoints.size + lesson.goldenFormulas.size)
            assertEquals("${raw.id}: hidden key/golden lines kept", removed, lesson.legacyHiddenCodes.size - pre.legacyHiddenCodes.size)
            lineHidden += removed
            MnemonicPurge1406.visibleCurated(lesson).forEach { assertNotBanned("${raw.id} curated", it.code) }
        }
        // مسیر واقعی برنامه هم پاک‌سازی را اجرا می‌کند
        lessons.take(300).forEach { raw ->
            FlashcardAndQuizBank.getEnrichedLesson(raw).steps.forEach { s ->
                if (s.memoryTrick.isNotBlank()) assertTrue("${raw.id}: enriched shows hidden code: ${s.memoryTrick.take(80)}", MnemonicPurge1406.isMeaningful(s.memoryTrick))
            }
        }
        var hooks = 0
        var hooksShown = 0
        FlashcardAndQuizBank.flashcardsBySubject.values.flatten().forEach { f ->
            if (f.memoryHook.isNotBlank()) hooks++
            val shown = MnemonicPurge1406.display(f.memoryHook)
            if (shown.isNotBlank()) { hooksShown++; assertNotBanned("flashcard ${f.id}", shown) }
        }
        val bank = BismillahAndMnemonicsCurriculum.allMnemonicCodes
        val bankShown = bank.filter { MnemonicPurge1406.isBankCodeVisible(it) }
        bankShown.forEach { assertNotBanned("bank ${it.id}", it.acronymCode) }
        val curatedShown = CuratedMnemonics1406.all.count { MnemonicPurge1406.isCuratedVisible(it) }
        println(
            "MNEMONIC_PURGE lessons=${lessons.size} stepCodes=$stepCodes stepHidden=$stepHidden stepKept=$stepKept " +
                "keyGoldenHidden=$lineHidden flashcardHooks=$hooks flashcardHooksShown=$hooksShown " +
                "bank=${bank.size} bankShown=${bankShown.size} curated=${CuratedMnemonics1406.all.size} curatedShown=$curatedShown"
        )
        examples.forEach { println("MNEMONIC_PURGE_HIDDEN $it") }
        keptExamples.forEach { println("MNEMONIC_PURGE_KEPT $it") }
        assertTrue("expected most codes hidden", stepHidden * 100 >= stepCodes * 70)
    }

    @Test
    fun memo_groups_show_only_meaningful_codes() {
        val lessons = WrittenContent.allWrittenLessons.take(400)
        lessons.forEach { l ->
            LessonMemo.groupsFor(l, enrich = false).filter { it.title == "رمزهای حفظ" }.forEach { g ->
                g.items.forEach { assertNotBanned("memo ${l.id}", it.detail) }
            }
        }
    }
}
