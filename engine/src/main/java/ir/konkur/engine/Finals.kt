package ir.konkur.engine

import kotlinx.serialization.json.*
import kotlin.math.max
import kotlin.math.roundToInt

/* =====================================================================================================================
 * v5: ترمیم معدل (retake_rules.json), editable final-exam dates, تشریحی schedule, passes per subject, cached session.
 * ===================================================================================================================*/

data class RetakeSubject(val id: String, val bookId: String?, val title: String, val grade: Int, val coefficient: Double,
                         val examMinutes: Int, val examMinutesKnown: Boolean, val format: String)

/** an editable setting the app shows (never a chat question) */
data class OpenSetting(val id: String, val title: String, val value: String?)

class RetakeRules(val subjects: List<RetakeSubject> = emptyList(), val grade12Start: String = "1406/03/02", val grade12End: String = "1406/03/31",
                  val examStart: String = "07:30", val shares: Map<String, Double> = emptyMap(), val unresolved: List<String> = emptyList(),
                  val perSubjectDates: Map<String, String?> = emptyMap(), val loaded: Boolean = false) {
    companion object {
        /** retake ids → books.json ids */
        val BOOK_OF = mapOf("farsi3" to "farsi12", "dini3" to "dini12", "zaban3" to "english12", "salamat" to "salamat12", "riazi_amar3" to "riazi12",
            "fonun3" to "fonoon12", "arabi3" to "arabi12", "tarikh3" to "tarikh12", "joghrafia3" to "joghrafi12", "jameh3" to "jameeh12",
            "falsafe2" to "falsafe12", "farsi2" to "farsi11", "dini2" to "dini11", "zaban2" to "english11", "arabi2" to "arabi11",
            "tarikh2" to "tarikh11", "jameh2" to "jameeh11")

        fun parse(text: String?): RetakeRules {
            val o = text?.let { runCatching { Json.parseToJsonElement(it) as? JsonObject }.getOrNull() } ?: return RetakeRules()
            fun JsonObject.s(k: String) = (this[k] as? JsonPrimitive)?.contentOrNull
            fun JsonObject.d(k: String) = (this[k] as? JsonPrimitive)?.doubleOrNull
            val subs = (o["subjects"] as? JsonObject)?.entries?.flatMap { (k, v) ->
                val g = if (k.contains("12")) 12 else if (k.contains("11")) 11 else 0
                (v as? JsonArray).orEmpty().mapNotNull { e -> (e as? JsonObject)?.let { x ->
                    val id = x.s("id") ?: return@let null
                    RetakeSubject(id, BOOK_OF[id], Tone.clean(x.s("title_fa") ?: id), g, x.d("coef_1406") ?: 1.0,
                        x.d("exam_minutes")?.roundToInt() ?: 90, x.s("exam_minutes_status")?.let { it != "default_estimate_editable" } ?: false, x.s("format") ?: "تشریحی") } }
            }.orEmpty()
            val dates = o["dates"] as? JsonObject
            fun dv(k: String) = ((dates?.get(k) as? JsonObject)?.get("value") as? JsonPrimitive)?.contentOrNull
            val per = (dates?.get("per_subject_exam_dates") as? JsonObject)?.entries?.associate { (k, v) -> k to (v as? JsonPrimitive)?.contentOrNull }.orEmpty()
            val sh = ((o["shares"] as? JsonObject)?.get("konkur_1406") as? JsonObject)?.get("system_salivahedi") as? JsonObject
            val shares = sh?.entries?.mapNotNull { (k, v) -> (v as? JsonPrimitive)?.doubleOrNull?.let { k to it } }?.toMap().orEmpty()
            val unres = (o["unresolved"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.orEmpty()
            return RetakeRules(subs, dv("khordad_1406_grade12_start") ?: "1406/03/02", dv("khordad_1406_grade12_end") ?: "1406/03/31",
                dv("exam_start_time") ?: "07:30", shares, unres, per, subs.isNotEmpty())
        }
    }

    /** weight of a book's final in the record (coefficient share inside its grade × the grade share) */
    fun weightOf(bookId: String): Double = subjects.firstOrNull { it.bookId == bookId }?.coefficient ?: 0.0

    /**
     * Default exam date per book: the per-subject date when known, else an even estimate spread over
     * [grade12Start]..[grade12End] (grade 12 first, heavier subjects later). Editable: user dates in [overrides] win.
     */
    fun examDates(overrides: Map<String, String> = emptyMap()): Map<String, String> {
        val s = JalaliDate.parseOrNull(grade12Start)?.toEpochDay() ?: return overrides
        val e = JalaliDate.parseOrNull(grade12End)?.toEpochDay() ?: (s + 29)
        val list = subjects.filter { it.bookId != null }.sortedWith(compareBy({ -it.grade }, { it.coefficient }))
        val step = if (list.size > 1) (e - s).toDouble() / (list.size - 1) else 0.0
        val out = LinkedHashMap<String, String>()
        list.forEachIndexed { i, r ->
            val known = perSubjectDates[r.id]
            out[r.bookId!!] = known ?: JalaliDate.ofEpochDay(s + (i * step).roundToInt()).let { "%04d/%02d/%02d".format(it.year, it.month, it.day) }
        }
        return out + overrides
    }

    /** settings with the default (or user) exam dates so the planner plans «شب امتحان» and the تشریحی passes */
    fun applyTo(settings: PlanSettings): PlanSettings = settings.copy(finalExamDates = examDates(settings.finalExamDates), includeNahaei = true,
        finalWeights = subjects.filter { it.bookId != null }.associate { it.bookId!! to it.coefficient } + settings.finalWeights)

    /** unresolved points as editable settings (the app shows them in settings, never as chat questions) */
    fun openSettings(): List<OpenSetting> = unresolved.mapIndexed { i, t -> OpenSetting("retake_open_${i + 1}", Tone.clean(t), null) } +
        subjects.filter { it.bookId != null }.map { OpenSetting("exam_date_${it.bookId}", "تاریخ امتحان ${it.title}", perSubjectDates[it.id]) } +
        subjects.filter { !it.examMinutesKnown }.map { OpenSetting("exam_minutes_${it.bookId}", "مدت امتحان ${it.title}", "${it.examMinutes}") }
}

/* ------------------------------------------------- تشریحی schedule ------------------------------------------------- */

data class TashrihiItem(val day: Long, val start: Int, val minutes: Int, val bookId: String?, val lessons: List<Int>, val kind: TaskKind, val title: String,
                        /** true for a timed mock final exam (امتحان کامل) */
                        val mock: Boolean)

data class TashrihiSubject(val bookId: String, val title: String, val examDay: Long?, val weight: Double, val items: List<TashrihiItem>) {
    val minutes: Int get() = items.sumOf { it.minutes }
    val hoursLine: String get() = "${Fa.duration(minutes)} تشریحی · ${Fa.digits(items.count { it.mock })} امتحان کامل"
}

object TashrihiSchedule {
    /** per نهایی book: every dated تشریحی / نهایی block of the plan (lesson, minutes) and the mock final exams */
    fun of(result: PlanResult, data: StudyData, settings: PlanSettings, retake: RetakeRules = RetakeRules()): List<TashrihiSubject> {
        val exam = settings.finalExamDates.mapNotNull { (k, v) -> JalaliDate.parseOrNull(v)?.let { k to it.toEpochDay() } }.toMap()
        val items = result.blocks.flatMap { b -> b.portions.filter { it.kind == TaskKind.TASHRIHI || it.kind == TaskKind.FINAL_PREP }.map { p ->
            TashrihiItem(b.epochDay, b.start, p.minutes, p.bookId, p.lessons.ifEmpty { listOfNotNull(p.lessonN) }, p.kind, p.shortTitle.ifBlank { p.title },
                p.itemId.startsWith("fx:")) } }
        return items.filter { it.bookId != null }.groupBy { it.bookId!! }.map { (bid, its) ->
            val b = data.bookById[bid]
            TashrihiSubject(bid, b?.let { Texts.bookShort(it) } ?: bid, exam[bid], retake.weightOf(bid), its.sortedWith(compareBy({ it.day }, { it.start })))
        }.sortedByDescending { it.weight }
    }
}

/* ------------------------------------------------- passes per subject ------------------------------------------------- */

data class PassRow(val subjectId: String, val title: String,
                   /** passes planned before the end of the نهایی (ترمیم) window: 1.6 = pass 1 done + 60 % of pass 2 */
                   val passesByFinals: Double,
                   /** passes planned before the Konkur */
                   val passesByKonkur: Double,
                   /** share of the first reading planned before the finals */
                   val pass1PercentByFinals: Double,
                   val weight: Double,
                   /** one constructive Persian line */
                   val line: String)

object PassReport {
    /**
     * Per subject, how many passes the plan holds by the finals and by the Konkur under the current load curve.
     * A pass = the reading of every lesson of the subject (one reading serves the تستی and the تشریحی side).
     * Fractions count the share of that pass's lessons planned in time. [finalsEnd] = last نهایی day (1406/03/31).
     */
    fun of(result: PlanResult, data: StudyData, finalsEnd: Long = JalaliDate(1406, 3, 31).toEpochDay(),
           progress: Map<String, ItemProgress> = emptyMap()): List<PassRow> {
        val reads = result.catalog.filter { it.kind == TaskKind.READ_TEXTBOOK && it.id.startsWith("rd:") }
        val lastDay = HashMap<String, Long>()
        val share = HashMap<String, Double>()
        // v8 (audit): work already done counts — before, ticking lessons off made the report drop (18 % → 0 %)
        for ((id, pr) in progress) if (id.startsWith("rd:") && pr.done > 0) { share[id] = pr.done; lastDay[id] = pr.completedDay ?: 0L }
        for (b in result.blocks) for (p in b.portions) if (p.kind == TaskKind.READ_TEXTBOOK && p.itemId.startsWith("rd:")) {
            lastDay[p.itemId] = max(lastDay[p.itemId] ?: 0, b.epochDay); share[p.itemId] = (share[p.itemId] ?: 0.0) + p.fraction }
        return reads.groupBy { it.subjectId }.map { (sid, us) ->
            val byPass = us.groupBy { it.pass }.toSortedMap()
            fun frac(k: Int, limit: Long): Double { val l = byPass[k] ?: return 0.0
                return l.count { (lastDay[it.id] ?: Long.MAX_VALUE) <= limit && (share[it.id] ?: 0.0) >= 0.95 }.toDouble() / l.size }
            fun passes(limit: Long): Double { var t = 0.0; for (k in byPass.keys) { val f = frac(k, limit); t += f; if (f < 0.999) break }; return t }
            val s = data.subjectById[sid]
            // v6: فارسی، دین و زندگی، زبان، سلامت have no Konkur questions since 1403: نهایی passes only, no Konkur passes
            val finalOnly = s != null && Planner(data).isFinalOnly(s, Target.BOTH)
            val pf = passes(finalsEnd); val pk = if (finalOnly) 0.0 else passes(result.konkurDay)
            val p1 = frac(byPass.firstKey() ?: 1, finalsEnd)
            val line = when {
                pf >= 3.95 -> "${Fa.digits(pf.toInt())} دور تا خرداد؛ عالی"
                pf >= 1.0 -> "دور اول کامل و ${Fa.percent(pf - pf.toInt())} دور بعدی تا خرداد؛ با بیشتر شدن ساعت‌ها دورها اضافه می‌شود"
                else -> "تا خرداد ${Fa.percent(p1)} دور اول؛ درس‌های پرامتیاز جلوترند و با بیشتر شدن ساعت‌ها بقیه اضافه می‌شود"
            }
            PassRow(sid, Presenter.subjectShort(sid, data).ifBlank { s?.title ?: sid }, (pf * 100).roundToInt() / 100.0, (pk * 100).roundToInt() / 100.0, p1,
                WeeklyAllocation.coefficientFor(Planner(data), s ?: return@map null, Target.BOTH), Fa.digits(line))
        }.filterNotNull().sortedByDescending { it.weight }
    }
}

/* ------------------------------------------------- cached session ------------------------------------------------- */

/**
 * v5: keeps the last full plan; day-level changes (overrun, unfinished, pause, check-in of today) are answered from the
 * cached plan with [DayFlow] in a few milliseconds; a full re-plan runs only when [replanFull] is called (e.g. at night,
 * on a new day, or when the week's load changes).
 */
class PlanSession(val planner: Planner, val data: StudyData, input: PlanInput) {
    var input: PlanInput = input; private set
    var result: PlanResult = planner.plan(input); private set
    var lastFullMs: Long = 0; private set

    fun replanFull(newInput: PlanInput = input): PlanResult {
        val t0 = System.nanoTime()
        input = newInput; result = planner.plan(newInput)
        lastFullMs = (System.nanoTime() - t0) / 1_000_000
        return result
    }

    private fun swapDay(day: Long, blocks: List<PlannedBlock>) {
        result = result.copy(blocks = (result.blocks.filter { it.epochDay != day } + blocks).sortedWith(compareBy({ it.epochDay }, { it.start })))
    }

    fun extend(day: Long, blockId: String, minutes: Int): DayReflow =
        DayFlow.extendBlock(planner, input, day, result.day(day), blockId, minutes, result).also { swapDay(day, it.blocks) }

    fun unfinished(day: Long, now: Int, blockId: String, fraction: Double): DayReflow =
        DayFlow.markUnfinished(planner, input, day, now, result.day(day), blockId, fraction, input.progress, input.testResults, result).also {
            swapDay(day, it.blocks); it.progress?.let { p -> input = input.copy(progress = p) } }

    fun pause(day: Long, from: Int, minutes: Int, prev: PauseState? = null): DayReflow =
        DayFlow.pausePlan(planner, input, day, result.day(day), from, minutes, result, prev).also { swapDay(day, it.blocks) }

    fun resume(day: Long, now: Int, p: PauseState): DayReflow =
        DayFlow.resumePlan(planner, input, day, result.day(day), now, p, result).also { swapDay(day, it.blocks) }

    /** incremental re-plan of one day: the planner runs for [day] with a short horizon (rest of the plan kept) */
    fun replanDay(day: Long, startMinute: Int = 0): List<PlannedBlock> {
        val r = planner.plan(input.copy(startDay = day, startMinute = startMinute, horizonDays = 1, previous = result.day(day)))
        val nb = r.day(day)
        swapDay(day, nb)
        return nb
    }
}
