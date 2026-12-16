package com.example.data.curriculum

/**
 * writing-declutter (کاربر ۱۴۰۵/۰۹/۲۵: «سبک نوشتاری خیلی تکراری شده… همه چی تکراری و یکنواخت و در هم بر هم»).
 *
 * فقط نمایش: متن هر گام همان رشتهٔ دادهٔ درس است و هیچ کلمه‌ای از آن پاک یا عوض نمی‌شود.
 * این شیء متن گام را به چهار بخش با ترتیب ثابت تقسیم می‌کند:
 *   ۱) core     = متن اصلی گام (همیشه پیدا)
 *   ۲) example  = بند «راه حل» (همیشه پیدا، بعد از متن)
 *   ۳) practice = بند «تمرینی» (همیشه پیدا، بعد از مثال)
 *   ۴) more     = داربست تکراری برنامه (چهار کانال، مرور، توضیح بیشتر، نکته کنکوری، «چطور قفلش کنیم»…)
 *                 پشت یک «بیشتر» یک‌لمسی، با همان کلمه‌ها.
 * جمله‌های کلیشه‌ای که در صدها درس عیناً تکرار شده‌اند (StockDropped) از گام برداشته و یک بار در
 * «راهنمای خواندن درس» نشان داده می‌شوند. پیوند پیش‌نیازِ تکراری آخر خط‌ها در یک درس فقط بار اول پیداست.
 * متن کتاب (آیه، عربی، جمله‌های درس) هرگز جابه‌جا نمی‌شود مگر داخل همان بندِ داربستی که بوده.
 */
object LessonDeclutter1406 {

    /** خاموش = رفتار پیشین (برای تصویرهای قبل/بعد در یک اجرای CI). */
    @Volatile
    var enabled: Boolean = true

    data class MorePart(val heading: String, val body: String)

    data class StepView(
        val core: String,
        val example: String,
        val practice: String,
        val more: List<MorePart>
    ) {
        val isEmpty: Boolean get() = core.isBlank() && example.isBlank() && practice.isBlank() && more.isEmpty()
    }

    /** سرتیترهای داربستی که کل بندشان پشت «بیشتر» می‌رود (بدون شکلک و ستاره و دونقطه). */
    val FoldHeads: List<String> = listOf(
        "کانال‌های یادگیری این درس",
        "چهار کانال یادگیری این درس",
        "مرور و نکات کلیدی این گام",
        "توضیح بیشتر",
        "نکته کنکوری (الگوی پرتکرار)"
    )
    const val ExampleHead = "راه حل"
    const val PracticeHead = "تمرینی"

    /** سرتیتر کلیشه‌ای که برداشته می‌شود و متن زیرش در متن اصلی گام می‌ماند. */
    val DropHeads: List<String> = listOf("توضیح و یاد دادن به زبان خودمانی")

    /** خط‌های گلوله‌دار انگیزشی/حفظی که پشت «بیشتر» می‌روند (کل خط، با همان کلمه‌ها). */
    val FoldLinePrefixes: List<String> = listOf(
        "• چطور توی ذهنمون قفلش کنیم؟",
        "• چطور توی ذهنت قفلش کنی؟",
        "• چرا این درس لازم است؟",
        "• چرا لازم است؟"
    )

    /** جمله‌های کلیشه‌ای تکراری در صدها درس؛ از گام برداشته و یک بار در «راهنمای خواندن درس» آمده‌اند. */
    const val TailSentence = "حالا با این دید، نکات کامل و خط‌به‌خط زیر رو بخون تا ۱۰۰٪ ملکه ذهنت بشه:"
    val StockLines: List<String> = listOf(
        "این درس این واژه‌ها را به کار می‌برد. هر کدام را در یک جملهٔ ساده ببین؛ اگر هنوز گنگ است، اول درس پایه‌اش را بخوان.",
        "این درس از این واژه‌ها استفاده می‌کند. هر کدام را در یک جملهٔ ساده با یک مثال کوچک ببین؛ اگر یکی را نمی‌دانی، اول درس «پایه از صفر مطلق» کنارش را بخوان.",
        "اگر هر کدام از این اصطلاح‌ها را نمی‌دانی، اول درس «پایه از صفر» همان را بخوان (پیوندش در «پایه‌های لازم» همین درس است):"
    )

    /** متن «راهنمای خواندن درس»: هر کلیشهٔ برداشته‌شده یک بار، با همان کلمه‌ها. */
    val StockDropped: List<String> get() = StockLines + TailSentence

    const val VocabStepTitle = "اول این‌ها رو بلد باش"

    /** عنوان گام: «اول این‌ها رو بلد باش» همان عنوان کادر بالای درس است؛ در گام تکرار نمی‌شود. */
    fun stepTitle(raw: String): String {
        if (!enabled) return raw
        val t = raw.trim()
        if (t == VocabStepTitle) return "واژه‌های این درس"
        if (t.startsWith("$VocabStepTitle + ")) return t.removePrefix("$VocabStepTitle + ").trim()
        return raw
    }

    private val GenericWhy = Regex("خیلی‌ها|خیلی ها|بیشتر کسانی|بیشتر دانش|بسیاری از|بعضی|ترس|نگران|استرس")

    /** «چرا این درس برای خیلی‌ها سخت است؟»: متن عمومی/انگیزشی ← پشت «بیشتر»؛ متن خاص درس ← پیدا با عنوان کوتاه. */
    fun whyIsGeneric(why: String): Boolean = GenericWhy.containsMatchIn(why)

    private val ParaSplit = Regex("\\n\\s*\\n")

    /** پیوند پیش‌نیاز آخر خط («← پایه از صفر …»، «(اگر نیاز داری: «…»)»). */
    private val LinkTail = Regex("\\s*(←\\s*(اگر بلد نیستی:\\s*)?«?پایه از صفر[^\\n]*|\\(اگر نیاز داری:\\s*«[^»\\n]+»\\))\\s*$")

    fun headOf(line: String): String {
        var t = line.trim().trim('*').trim()
        var i = 0
        while (i < t.length && !Character.isLetter(t[i])) i++
        t = t.substring(i).trim()
        t = t.trimEnd(':', '：', ' ').trim('*').trim().trimEnd(':', '：').trim()
        return t
    }

    /** یک گام (بی‌حالت؛ برای دیدن کل درس با حذف پیوندهای تکراری، [forLesson]). */
    fun step(raw: String): StepView = split(raw, null)

    /** همهٔ گام‌های یک درس؛ پیوند پیش‌نیازِ تکراری آخر خط فقط بار اول در درس پیداست. */
    fun forLesson(rawSteps: List<String>): List<StepView> {
        val seen = HashSet<String>()
        return rawSteps.map { split(it, seen) }
    }

    private fun split(raw: String, seenLinks: MutableSet<String>?): StepView {
        if (!enabled || raw.isBlank()) return StepView(raw, "", "", emptyList())
        val core = ArrayList<String>()
        val ex = ArrayList<String>()
        val pr = ArrayList<String>()
        val more = ArrayList<MorePart>()
        val loose = ArrayList<String>()
        for (p in raw.split(ParaSplit)) {
            var lines = p.split('\n')
            val h = if (lines.isNotEmpty()) headOf(lines[0]) else ""
            val rest = lines.drop(1).joinToString("\n").trim()
            when {
                h in FoldHeads && rest.isNotBlank() -> { more += MorePart(h, rest); continue }
                h == ExampleHead && rest.isNotBlank() -> { ex += rest; continue }
                h == PracticeHead && rest.isNotBlank() -> { pr += rest; continue }
                h in DropHeads -> lines = lines.drop(1)
            }
            val keep = ArrayList<String>()
            // سرتیتر داربستی وسط بند (نه خط اول): همان خط و گلوله‌های بعدش (تا «• منبع» یا خط بی‌گلوله) پشت «بیشتر»
            var foldHead: String? = null
            var foldLine = ""
            var foldBuf = ArrayList<String>()
            fun flushFold() {
                val fh = foldHead ?: return
                if (foldBuf.isNotEmpty()) more += MorePart(fh, foldBuf.joinToString("\n")) else keep += foldLine
                foldHead = null; foldLine = ""; foldBuf = ArrayList()
            }
            for (ln0 in lines) {
                var ln = ln0
                val s = ln.trim()
                if (foldHead != null) {
                    if (s.startsWith("•") && !s.startsWith("• منبع")) { foldBuf += s; continue }
                    flushFold()
                }
                val lh = headOf(s)
                if (lh in FoldHeads && s.trimEnd().let { it.endsWith(":") || it.endsWith("：") || it.endsWith("**") }) {
                    foldHead = lh; foldLine = ln; continue
                }
                if (FoldHeads.any { h -> lh.startsWith("$h:") }) {
                    more += MorePart("", s); continue
                }
                if (s in StockLines) continue
                if (FoldLinePrefixes.any { s.startsWith(it) }) {
                    loose += s.replace(TailSentence, "").trimEnd()
                    continue
                }
                if (ln.contains(TailSentence)) {
                    ln = ln.replace(TailSentence, "").trimEnd()
                    if (ln.isBlank()) continue
                }
                if (seenLinks != null) {
                    val m = LinkTail.find(ln)
                    if (m != null) {
                        val key = m.value.trim()
                        if (!seenLinks.add(key)) {
                            ln = ln.substring(0, m.range.first).trimEnd()
                            if (ln.isBlank()) continue
                        }
                    }
                }
                keep += ln
            }
            flushFold()
            val t = keep.joinToString("\n").trim()
            if (t.isNotEmpty()) core += t
        }
        if (loose.isNotEmpty()) more.add(0, MorePart("", loose.joinToString("\n")))
        return StepView(core.joinToString("\n\n"), ex.joinToString("\n\n"), pr.joinToString("\n\n"), more)
    }

    private val cache = object : LinkedHashMap<String, List<StepView>>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<StepView>>?) = size > 24
    }

    /** نمای گام‌های درس با کش (کلید = شناسهٔ درس + روشن/خاموش). متن ورودی همان متن اصلی گام پس از جدا شدن «📖». */
    fun cachedForLesson(lessonId: String, rawSteps: List<String>): List<StepView> {
        val key = "$lessonId|$enabled|${rawSteps.hashCode()}"
        synchronized(cache) { cache[key]?.let { return it } }
        val v = forLesson(rawSteps)
        synchronized(cache) { cache[key] = v }
        return v
    }
}
