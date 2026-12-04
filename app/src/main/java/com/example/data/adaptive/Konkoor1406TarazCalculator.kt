package com.example.data.adaptive

import com.example.data.firebase.CloudExamResult
import kotlin.math.roundToInt

/**
 * محاسبه‌گر شفاف و علمی تراز تقریبی کنکور انسانی و فرهنگیان ۱۴۰۶
 * بر اساس ضرایب رسمی مصوب سنجش:
 * - ۶۰٪ نمره کل سوابق تحصیلی (۱۲ درس نهایی پایه دوازدهم انسانی)
 * - ۴۰٪ نمره کل آزمون سراسری (ضرایب زیرگروه انسانی)
 * - شاخص آمادگی اختصاصی دانشگاه فرهنگیان (هوش و استعداد معلمی + مهارت معلمی قرائتی)
 *
 * نکته علمی: تراز واقعی هر سال وابسته به میانگین و انحراف معیار کل شرکت‌کنندگان همان سال است؛
 * خروجی این ماشین‌حساب یک «برآورد کالیبره‌شده بر اساس ضرایب رسمی» برای هدف‌گذاری و
 * پیدا کردن بیشترین اهرم افزایش تراز است.
 */
object Konkoor1406TarazCalculator {

    data class NahaeeSubjectSpec(
        val id: String,
        val title: String,
        val coefficient: Double,
        val defaultScore: Double
    )

    data class KonkoorSubjectSpec(
        val id: String,
        val title: String,
        val coefficient: Double,
        val defaultPercent: Double
    )

    val NAHAEE_SPECS: List<NahaeeSubjectSpec> = listOf(
        NahaeeSubjectSpec("farsi", "فارسی ۳ نهایی", 18.64, 17.5),
        NahaeeSubjectSpec("dini", "دینی ۳ نهایی", 14.23, 18.0),
        NahaeeSubjectSpec("fonoon", "علوم و فنون ۳ نهایی", 10.43, 16.5),
        NahaeeSubjectSpec("english", "زبان انگلیسی ۳ نهایی", 10.17, 16.0),
        NahaeeSubjectSpec("arabic", "عربی ۳ نهایی", 7.80, 16.5),
        NahaeeSubjectSpec("philosophy", "فلسفه ۲ نهایی", 5.62, 16.0),
        NahaeeSubjectSpec("sociology", "جامعه‌شناسی ۳ نهایی", 5.52, 17.5),
        NahaeeSubjectSpec("history", "تاریخ ۳ نهایی", 5.40, 17.0),
        NahaeeSubjectSpec("math", "ریاضی و آمار ۳ نهایی", 5.16, 15.0),
        NahaeeSubjectSpec("geography", "جغرافیا ۳ نهایی", 4.85, 17.5),
        NahaeeSubjectSpec("general_humanities", "سلامت و بهداشت", 3.64, 18.5),
        NahaeeSubjectSpec("social_identity", "هویت اجتماعی", 3.64, 18.5)
    )

    val KONKOOR_SPECS: List<KonkoorSubjectSpec> = listOf(
        KonkoorSubjectSpec("fonoon", "علوم و فنون ادبی", 8.0, 55.0),
        KonkoorSubjectSpec("math", "ریاضی و آمار", 6.0, 35.0),
        KonkoorSubjectSpec("arabic", "عربی اختصاصی", 5.0, 55.0),
        KonkoorSubjectSpec("philosophy", "فلسفه و منطق", 5.0, 45.0),
        KonkoorSubjectSpec("sociology", "جامعه‌شناسی", 5.0, 65.0),
        KonkoorSubjectSpec("history", "تاریخ و جغرافیا", 5.0, 60.0),
        KonkoorSubjectSpec("economics", "اقتصاد", 2.0, 70.0),
        KonkoorSubjectSpec("psychology", "روان‌شناسی", 2.0, 70.0)
    )

    data class SimulationResult(
        val weightedNahaeeGpa: Double,
        val weightedKonkoorPercent: Double,
        val estimatedNahaeeTaraz: Int,
        val estimatedKonkoorTaraz: Int,
        val estimatedTotalTaraz: Int,
        val farhangianReadinessLabel: String,
        val topNahaeeLeverageSubject: String,
        val topNahaeeLeverageGain: Int,
        val topKonkoorLeverageSubject: String,
        val topKonkoorLeverageGain: Int
    )

    /**
     * میانگین درصد واقعی آزمون‌های ثبت‌شدهٔ کاربر را برای پیش‌تنظیم ماشین‌حساب استخراج می‌کند.
     */
    fun seedKonkoorPercentsFromHistory(examResults: List<CloudExamResult>): Map<String, Double> {
        val avgBySub = examResults
            .filter { it.subjectId != "all" }
            .groupBy { it.subjectId }
            .mapValues { (_, list) -> list.map { it.scorePercent.toDouble() }.average().coerceIn(0.0, 100.0) }

        return KONKOOR_SPECS.associate { spec ->
            spec.id to (avgBySub[spec.id] ?: spec.defaultPercent)
        }
    }

    fun defaultNahaeeScores(): Map<String, Double> =
        NAHAEE_SPECS.associate { it.id to it.defaultScore }

    fun estimate(
        nahaeeScores: Map<String, Double>,
        konkoorPercents: Map<String, Double>,
        farhangianSpecialPercent: Double
    ): SimulationResult {
        val totalNahaeeCoeff = NAHAEE_SPECS.sumOf { it.coefficient }
        val weightedGpa = NAHAEE_SPECS.sumOf { spec ->
            val score = (nahaeeScores[spec.id] ?: spec.defaultScore).coerceIn(0.0, 20.0)
            score * spec.coefficient
        } / totalNahaeeCoeff

        val totalKonkoorCoeff = KONKOOR_SPECS.sumOf { it.coefficient }
        val weightedKonkoor = KONKOOR_SPECS.sumOf { spec ->
            val pct = (konkoorPercents[spec.id] ?: spec.defaultPercent).coerceIn(-33.3, 100.0)
            pct * spec.coefficient
        } / totalKonkoorCoeff

        // کالیبراسیون تقریبی تراز بر اساس توزیع معمول سال‌های ۱۴۰۲ تا ۱۴۰۴ انسانی
        val nahaeeTaraz = (4400.0 + (weightedGpa / 20.0) * 6200.0).roundToInt().coerceIn(4200, 10800)
        val konkoorTaraz = (4600.0 + ((weightedKonkoor.coerceAtLeast(0.0)) / 100.0) * 6400.0).roundToInt().coerceIn(4000, 11200)
        val baseTotalTaraz = (nahaeeTaraz * 0.60 + konkoorTaraz * 0.40).roundToInt()

        val farhangianPct = farhangianSpecialPercent.coerceIn(0.0, 100.0)
        val farhangianBonus = ((farhangianPct - 50.0) * 14.0).roundToInt()
        val farhangianComposite = (baseTotalTaraz + farhangianBonus).coerceIn(4000, 11200)

        val readiness = when {
            farhangianComposite >= 9300 && farhangianPct >= 65.0 ->
                "شانس بسیار بالا برای قبولی فرهنگیان و رشته‌های برتر دولتی (حقوق/روان‌شناسی)"
            farhangianComposite >= 8300 && farhangianPct >= 55.0 ->
                "در محدودهٔ قبولی مطمئن فرهنگیان و دعوت به مصاحبه"
            farhangianComposite >= 7400 ->
                "در مرز دعوت به مصاحبه — با تقویت ۲ درس کلیدی به حاشیه امن می‌رسی"
            else ->
                "نیازمند جهش در سوابق نهایی و اختصاصی‌های ضریب بالا (فارسی، فنون، عربی)"
        }

        // محاسبه بیشترین اهرم رشد تراز (+۲ نمره نهایی در یک درس)
        var bestNahaeeName = NAHAEE_SPECS.first().title
        var bestNahaeeGain = 0
        for (spec in NAHAEE_SPECS) {
            val cur = (nahaeeScores[spec.id] ?: spec.defaultScore).coerceIn(0.0, 20.0)
            val delta = (20.0 - cur).coerceAtMost(2.0)
            if (delta <= 0.1) continue
            val newGpa = weightedGpa + (delta * spec.coefficient / totalNahaeeCoeff)
            val newNTaraz = (4400.0 + (newGpa / 20.0) * 6200.0).roundToInt().coerceIn(4200, 10800)
            val newTotal = (newNTaraz * 0.60 + konkoorTaraz * 0.40).roundToInt()
            val gain = (newTotal - baseTotalTaraz).coerceAtLeast(0)
            if (gain > bestNahaeeGain) {
                bestNahaeeGain = gain
                bestNahaeeName = spec.title
            }
        }

        // محاسبه بیشترین اهرم رشد تراز (+۱۵٪ کنکور در یک درس)
        var bestKonkoorName = KONKOOR_SPECS.first().title
        var bestKonkoorGain = 0
        for (spec in KONKOOR_SPECS) {
            val cur = (konkoorPercents[spec.id] ?: spec.defaultPercent).coerceIn(0.0, 100.0)
            val delta = (100.0 - cur).coerceAtMost(15.0)
            if (delta <= 1.0) continue
            val newPct = weightedKonkoor + (delta * spec.coefficient / totalKonkoorCoeff)
            val newKTaraz = (4600.0 + ((newPct.coerceAtLeast(0.0)) / 100.0) * 6400.0).roundToInt().coerceIn(4000, 11200)
            val newTotal = (nahaeeTaraz * 0.60 + newKTaraz * 0.40).roundToInt()
            val gain = (newTotal - baseTotalTaraz).coerceAtLeast(0)
            if (gain > bestKonkoorGain) {
                bestKonkoorGain = gain
                bestKonkoorName = spec.title
            }
        }

        return SimulationResult(
            weightedNahaeeGpa = (weightedGpa * 100.0).roundToInt() / 100.0,
            weightedKonkoorPercent = (weightedKonkoor * 10.0).roundToInt() / 10.0,
            estimatedNahaeeTaraz = nahaeeTaraz,
            estimatedKonkoorTaraz = konkoorTaraz,
            estimatedTotalTaraz = baseTotalTaraz,
            farhangianReadinessLabel = readiness,
            topNahaeeLeverageSubject = bestNahaeeName,
            topNahaeeLeverageGain = bestNahaeeGain,
            topKonkoorLeverageSubject = bestKonkoorName,
            topKonkoorLeverageGain = bestKonkoorGain
        )
    }
}
