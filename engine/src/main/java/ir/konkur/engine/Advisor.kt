package ir.konkur.engine

import kotlin.math.roundToInt

enum class AdviceKind { TIP, WARNING, PREREQUISITE, TEST_ADJUST, MOTIVATION, PLAN }

sealed class AdviceAction {
    data class AdjustTests(val subjectId: String, val multiplier: Double) : AdviceAction()
    data class AddExtraTime(val minutes: Int) : AdviceAction()
    object Regenerate : AdviceAction()
}

data class Advice(
    val kind: AdviceKind,
    val title: String,
    val text: String,
    val subjectId: String? = null,
    val action: AdviceAction? = null,
    val actionLabel: String? = null
)

/** Snapshot of the student's situation handed to any advisor implementation (rule based or LLM). */
data class AdvisorContext(
    val profile: UserProfile,
    val settings: PlanSettings,
    val today: Long,
    val konkurDay: Long,
    val subjectTitles: Map<String, String>,
    val subjectProgress: List<ProgressCalc.SubjectProgress>,
    /** planned minutes per day up to yesterday vs done minutes */
    val plannedUntilYesterday: Int,
    val doneUntilYesterday: Int,
    val missedBlocksLast7: Int,
    val streak: Int,
    /** subjectId -> (correct, total) over the last 14 days */
    val testAccuracy: Map<String, Pair<Int, Int>>,
    val warnings: List<String>,
    val methodology: Methodology
)

/** Plug point: the app ships [RuleBasedAdvisor]; an online LLM advisor can implement the same interface. */
interface Advisor {
    val id: String
    suspend fun advise(ctx: AdvisorContext): List<Advice>
}

class RuleBasedAdvisor : Advisor {
    override val id = "rules"

    override suspend fun advise(ctx: AdvisorContext): List<Advice> = adviseSync(ctx)

    fun adviseSync(ctx: AdvisorContext): List<Advice> {
        val out = mutableListOf<Advice>()
        val daysLeft = (ctx.konkurDay - ctx.today).toInt()
        val title = { sid: String -> ctx.subjectTitles[sid] ?: sid }

        // 1) Falling behind
        if (ctx.plannedUntilYesterday > 0) {
            val ratio = ctx.doneUntilYesterday.toDouble() / ctx.plannedUntilYesterday
            if (ratio < 0.8) {
                val lag = ctx.plannedUntilYesterday - ctx.doneUntilYesterday
                out += Advice(AdviceKind.PLAN, "برنامه تازه چیده شد",
                    "تا دیروز ${Fa.percent(ratio)} برنامه انجام شد و کارهای جابه‌جاشده خودکار در روزهای بعد چیده شد. " +
                            "هر ۳۰ دقیقهٔ اضافه، ${Fa.digits((lag / 30).coerceAtLeast(1))} روز زودتر برنامه را هم‌گام می‌کند.",
                    action = AdviceAction.AddExtraTime(30), actionLabel = "۳۰ دقیقه به امروز اضافه کن")
            } else if (ratio >= 1.0) {
                out += Advice(AdviceKind.MOTIVATION, "عالی پیش می‌ری!", "تمام برنامه تا دیروز انجام شده. همین ریتم را نگه دار و خواب کافی را فدای درس نکن.")
            }
        }
        if (ctx.missedBlocksLast7 >= 5) {
            out += Advice(AdviceKind.PLAN, "برنامه را با تو تنظیم کنیم",
                "این هفته ${Fa.digits(ctx.missedBlocksLast7)} جلسه جابه‌جا شد. با کف روزانهٔ کوچک‌تر شروع کنیم؛ برنامه با تو تنظیم می‌شود، نه تو با برنامه.",
                action = AdviceAction.Regenerate, actionLabel = "بازسازی برنامه")
        }

        // 2) Prerequisites for weak subjects
        for (pr in ctx.methodology.prerequisites) {
            val lv = ctx.profile.levelOf(pr.subjectId)
            if (lv !in pr.levels) continue
            val sp = ctx.subjectProgress.firstOrNull { it.subjectId == pr.subjectId }
            if (sp != null && sp.percent > 0.25) continue
            out += Advice(AdviceKind.PREREQUISITE, "پیش‌نیاز ${title(pr.subjectId)}",
                (pr.tip ?: "چون سطحت در ${title(pr.subjectId)} «${lv.fa}» است، اول ${pr.title} را مرور کن.") +
                        " این مرور در ابتدای دور اول برنامه‌ات گذاشته شده.", pr.subjectId)
        }
        // built-in prerequisite advice when methodology has none for a weak subject
        val withRule = ctx.methodology.prerequisites.map { it.subjectId }.toSet()
        for ((sid, lv) in ctx.profile.levels) {
            if (sid in withRule || (lv != Level.VERY_WEAK && lv != Level.WEAK)) continue
            val generic = BUILTIN_PREREQ[sid] ?: continue
            out += Advice(AdviceKind.PREREQUISITE, "پایه‌ی ${title(sid)} را محکم کن", generic, sid)
        }

        // 3) Test accuracy -> adjust test counts
        for ((sid, ct) in ctx.testAccuracy) {
            val (correct, total) = ct
            if (total < 20) continue
            val acc = correct.toDouble() / total
            val cur = ctx.settings.testAdjust[sid] ?: 1.0
            if (acc < 0.4 && cur > 0.75) {
                out += Advice(AdviceKind.TEST_ADJUST, "تست ${title(sid)} با تحلیل بیشتر",
                    "درصد پاسخ درست ${Fa.percent(acc)} است. پیشنهاد: تعداد تست کمتر، تحلیل عمیق‌تر هر تست و برگشت به درسنامه.",
                    sid, AdviceAction.AdjustTests(sid, (cur * 0.8).coerceAtLeast(0.5)), "کاهش ۲۰٪ تست‌ها")
            } else if (acc > 0.75 && cur < 1.6) {
                out += Advice(AdviceKind.TEST_ADJUST, "${title(sid)} را خوب بلدی",
                    "دقتت ${Fa.percent(acc)} است. وقت آن است که تست کنکور بیشتری بزنی و زمان‌دار تمرین کنی.",
                    sid, AdviceAction.AdjustTests(sid, (cur * 1.25).coerceAtMost(2.0)), "افزایش ۲۵٪ تست‌ها")
            }
        }

        // 4) subject balance: a subject far behind others
        val avg = ctx.subjectProgress.map { it.percent }.average().takeIf { !it.isNaN() } ?: 0.0
        ctx.subjectProgress.filter { avg > 0.05 && it.percent < avg * 0.6 }.take(2).forEach {
            out += Advice(AdviceKind.PLAN, "${title(it.subjectId)} سهم بیشتری گرفت",
                "پیشرفت ${title(it.subjectId)} ${Fa.percent(it.percent)} و میانگین درس‌ها ${Fa.percent(avg)} است؛ روزهای بعد کمی بیشتر به این درس وقت داده شد.", it.subjectId)
        }

        // 5) phase specific + countdown
        when {
            daysLeft in 1..30 -> out += Advice(AdviceKind.TIP, "${Fa.digits(daysLeft)} روز تا کنکور",
                "در این روزها مطلب جدید نخوان؛ آزمون‌های جامع زمان‌دار، مرور دفتر اشتباهات و خواب منظم (هم‌ساعت با روز کنکور) مهم‌ترین کارهاست.")
            daysLeft in 31..120 -> out += Advice(AdviceKind.TIP, "دوران جمع‌بندی",
                "هر هفته حداقل یک آزمون جامع زمان‌دار بزن و تحلیلش را جدی بگیر؛ تحلیل آزمون از خود آزمون مهم‌تر است.")
            else -> {}
        }
        if (ctx.streak >= 3) out += Advice(AdviceKind.MOTIVATION, "${Fa.digits(ctx.streak)} روز پشت سر هم!", "زنجیره‌ات را نشکن؛ حتی در روز شلوغ، یک جلسه‌ی کوتاه مرور هم زنجیره را نگه می‌دارد.")

        // 6) daily tip (rotates by day)
        val tips = ctx.methodology.tips.ifEmpty { DEFAULT_TIPS }
        out += Advice(AdviceKind.TIP, "نکته‌ی امروز", tips[(ctx.today % tips.size).toInt().let { if (it < 0) it + tips.size else it }])

        ctx.warnings.take(2).forEach { out += Advice(AdviceKind.TIP, "برنامه", it) }
        return out.map { a -> a.copy(title = Tone.unparen(a.title), text = Tone.unparen(a.text)) }.filter { Tone.isEncouraging(it.title + it.text) }
    }

    companion object {
        val BUILTIN_PREREQ = mapOf(
            "arabic" to "پیش از عربی دوازدهم، قواعد پایه‌ی دهم (اسم و فعل، ماضی و مضارع، اعداد و ترجمه‌ی ساده) را مرور کن؛ بیشتر تست‌های ترجمه و قواعد بر همین‌ها بنا شده‌اند.",
            "math" to "برای ریاضی و آمار، اول معادله و تابع پایه‌ی دهم و یازدهم را مرور کن؛ بدون آن آمار و احتمال دوازدهم سخت می‌شود.",
            "literature" to "در ادبیات اختصاصی، آرایه‌های ادبی و دستور زبان پایه‌ی دهم پیش‌نیاز تست‌های قرابت و آرایه است.",
            "philosophy_logic" to "منطق را از مفهوم و مصداق و تعریف (فصل‌های اول کتاب) شروع کن و هر فصل را با تست همان فصل ببند.",
            "economy" to "اقتصاد را با مفاهیم پایه (تولید، بازار، تورم) شروع کن و فرمول‌های محاسباتی را با مثال تمرین کن."
        )
        val DEFAULT_TIPS = listOf(
            "قبل از شروع هر جلسه، ۲ دقیقه هدف جلسه را بنویس؛ تمرکزت بیشتر می‌شود.",
            "تست‌هایی که غلط زدی یا شک داشتی را علامت بزن تا در دور بعد دوباره بزنی.",
            "مرور چندروز بعد (۱، ۳، ۷، ۱۴ و ۳۰ روز بعد) جلوی فراموشی را می‌گیرد؛ مرورها را جا نینداز.",
            "در استراحت بین جلسه‌ها از گوشی دور باش؛ کمی راه برو یا آب بنوش.",
            "برای درس‌های حفظی، خلاصه‌ی یک‌صفحه‌ای هر درس را بنویس و در مرورها از همان استفاده کن.",
            "در کتاب درسی انسانی، متن کتاب منبع اصلی تست‌هاست؛ پاورقی‌ها و جدول‌ها را هم بخوان.",
            "خواب کافی (۷ تا ۸ ساعت) بخشی از برنامه است، نه وقت تلف‌شده."
        )
    }
}

/** Builds the same context as a compact Persian prompt for an LLM advisor (no keys shipped). */
object AdvisorPrompt {
    fun build(ctx: AdvisorContext): String = buildString {
        appendLine("تو یک مشاور تحصیلی کنکور انسانی هستی. کوتاه، دقیق و فارسی پاسخ بده و حداکثر ۵ توصیه‌ی عملی بده.")
        appendLine("نقش: ${ctx.profile.role.fa}، هدف: ${ctx.profile.target.fa}، روز تا کنکور: ${ctx.konkurDay - ctx.today}")
        appendLine("سطح درس‌ها: " + ctx.profile.levels.entries.joinToString { "${ctx.subjectTitles[it.key] ?: it.key}=${it.value.fa}" })
        appendLine("پیشرفت درس‌ها: " + ctx.subjectProgress.joinToString { "${ctx.subjectTitles[it.subjectId] ?: it.subjectId}=${(it.percent * 100).roundToInt()}% دور${it.currentPass}" })
        appendLine("انجام‌شده تا دیروز: ${ctx.doneUntilYesterday} از ${ctx.plannedUntilYesterday} دقیقه؛ جلسات ازدست‌رفته ۷ روز اخیر: ${ctx.missedBlocksLast7}؛ زنجیره: ${ctx.streak}")
        appendLine("دقت تست: " + ctx.testAccuracy.entries.joinToString { "${ctx.subjectTitles[it.key] ?: it.key}=${it.value.first}/${it.value.second}" })
        appendLine("هر توصیه را در یک خط با قالب «عنوان: متن» بنویس.")
    }
}
