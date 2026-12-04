package com.example.data.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * رمزهای حفظی: تعداد حرف‌های هر رمز = تعداد مواردی که رمز می‌کند، یک رمز واحد برای هر فهرست،
 * و اتصال «رمز سرعتی تست» به درس مرتبط (نه با تطبیق عددی مثل "01" یا "10" در شناسه).
 */
class MnemonicConsistencyTest {

    private fun lesson(id: String, subjectId: String, title: String = id, grade: Grade = Grade.SUB_ZERO) = ZeroLesson(
        id = id, subjectId = subjectId, orderIndex = 0, levelBadge = "", title = title, subtitle = "",
        estimatedMinutes = 1, whyStudentsStruggle = "", steps = emptyList(), goldenFormulas = emptyList(),
        workedExamples = emptyList(), miniCheck = MiniCheckQuestion("", listOf("a", "b", "c", "d"), 0, ""), grade = grade
    )

    private val codes = BismillahAndMnemonicsCurriculum.allMnemonicCodes.associateBy { it.id }

    @Test
    fun literaryStyles_eachCodeLetterMapsToOnePoet() {
        val fon = codes.getValue("mn_fon_1")
        assertTrue(fon.decodedMeaning.contains("«سَمَحَع»): سعدی، مولوی، حافظ، عطار"))
        // ۴ حرف «س م ح ع» → ۴ شاعر؛ نظامی جزو رمز نیست
        assertFalse(fon.decodedMeaning.contains("عطار و نظامی"))
    }

    @Test
    fun islamicPhilosophyCodes_matchTheirItems() {
        val phil = codes.getValue("mn_phil_2")
        assertTrue(phil.acronymCode.contains("کَفان (مشاء) / سَق (اشراق) / قَبَع (صدرا)"))
        assertTrue(phil.decodedMeaning.contains("کَفان (مشاء - فقط برهان عقلی): کندی، فارابی، ابن‌سینا، نصیرالدین طوسی"))
        assertTrue(phil.decodedMeaning.contains("سَق (اشراق - عقل + شهود): سهروردی (شیخ اشراق)، قطب‌الدین شیرازی"))
        listOf("مَفا", "سَشَن", "صَقَبَع").forEach { old ->
            assertFalse("old code $old still present", phil.acronymCode.contains(old) || phil.decodedMeaning.contains(old))
        }
    }

    @Test
    fun sixDomainsAndAncientDynasties_useOneCodeEverywhere() {
        assertTrue(codes.getValue("mn_far_1").acronymCode.contains("«اعـاجـز زیـاعـ»"))
        assertTrue(codes.getValue("mn_hist_geo_1").acronymCode.contains("«مـ هـ سـ ا سـ»"))
        val ancient = AdvancedMnemonicEngine.getMethodForLesson(lesson("hist1-10", "history"))
        assertTrue(ancient.methodTitle.contains("«رمز مـ هـ سـ ا سـ»"))
        assertTrue(ancient.mnemonicCode.contains("سلوکی"))
    }

    @Test
    fun speedMethods_areLinkedByTopic_notByDigitsInTheId() {
        // روان‌شناسی
        assertEquals(AdvancedMnemonicEngine.PsyTopic.SCHOOLS_DEVELOPMENT, AdvancedMnemonicEngine.psychologyTopic("psych11-book-02"))
        assertEquals(AdvancedMnemonicEngine.PsyTopic.GENERAL, AdvancedMnemonicEngine.psychologyTopic("psy1406-02-emotion-needs"))
        assertEquals(AdvancedMnemonicEngine.PsyTopic.HEALTH_LEARNING, AdvancedMnemonicEngine.psychologyTopic("psy1406-04-mental-health"))
        assertEquals(AdvancedMnemonicEngine.PsyTopic.GENERAL, AdvancedMnemonicEngine.psychologyTopic("psych-tip-01"))
        // اقتصاد
        assertEquals(AdvancedMnemonicEngine.EconTopic.GENERAL, AdvancedMnemonicEngine.economicsTopic("eco-new-04-marz-emkanat-tolid"))
        assertEquals(AdvancedMnemonicEngine.EconTopic.MONEY_INFLATION, AdvancedMnemonicEngine.economicsTopic("eco-quick-02"))
        assertEquals(AdvancedMnemonicEngine.EconTopic.MONEY_INFLATION, AdvancedMnemonicEngine.economicsTopic("eco1406-04-banking-inflation-unemployment"))
        assertEquals(AdvancedMnemonicEngine.EconTopic.MARKET, AdvancedMnemonicEngine.economicsTopic("eco-new-05-bazar"))
        // تاریخ
        assertEquals(AdvancedMnemonicEngine.HistTopic.GENERAL, AdvancedMnemonicEngine.historyTopic(lesson("hist2-10", "history")))
        assertEquals(AdvancedMnemonicEngine.HistTopic.PAHLAVI_REVOLUTION, AdvancedMnemonicEngine.historyTopic(lesson("hist3-10", "history")))
        assertEquals(AdvancedMnemonicEngine.HistTopic.ANCIENT_IRAN, AdvancedMnemonicEngine.historyTopic(lesson("hist1-12", "history")))
        assertEquals(AdvancedMnemonicEngine.HistTopic.GENERAL, AdvancedMnemonicEngine.historyTopic(lesson("hist2-12", "history")))
        assertEquals(AdvancedMnemonicEngine.HistTopic.GENERAL, AdvancedMnemonicEngine.historyTopic(lesson("hist1-03", "history", "باستان‌شناسی")))
        // جغرافیا
        assertEquals(2, AdvancedMnemonicEngine.geographyBook(lesson("geo2-10-keshvar-yek-nahiye-siyasi", "geography")))
        assertEquals(2, AdvancedMnemonicEngine.geographyBook(lesson("geo-practice-10-geo2-l1-6", "geography")))
        assertEquals(1, AdvancedMnemonicEngine.geographyBook(lesson("geo1-10-tavanhaye-eqtesadi-iran", "geography")))
    }

    @Test
    fun boilerplateMemoryTrick_isGone() {
        val boilerplate = "فرمول ۲۰ نهایی و تست: اول شکار کلیدواژه، دوم حذف گزینهٔ معکوس، سوم تطبیق دقیق با حکم کتاب!"
        val hits = FlashcardAndQuizBank.allLessons.filter { l -> l.steps.any { it.memoryTrick.trim() == boilerplate } }
        assertTrue("boilerplate trick in ${hits.size} lessons: ${hits.take(5).map { it.id }}", hits.isEmpty())
    }
}
