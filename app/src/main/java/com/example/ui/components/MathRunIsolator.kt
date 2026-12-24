package com.example.ui.components

/**
 * جداسازی دوجهتی فرمول‌ها و عبارت‌های لاتین داخل متن فارسی (فقط برای نمایش؛ دادهٔ درس تغییر نمی‌کند).
 *
 * هر «دنبالهٔ ریاضی/لاتین» در یک خط راست‌به‌چپ (مثل x² + 2x = 0، (a+b)، C(n, 2)، N ⊂ W، f(x)، |x − 3|)
 * پیدا می‌شود و بین LRI (U+2066) و PDI (U+2069) قرار می‌گیرد تا ترتیب چپ‌به‌راست خودش را حفظ کند
 * و با متن فارسی اطرافش قاطی نشود. متن و اعداد فارسی بیرون از این جزیره‌ها راست‌به‌چپ می‌مانند.
 *
 * قواعد:
 *  - دنباله با حرف لاتین/یونانی، رقم، عملگر ریاضی یا پرانتز شروع می‌شود و با رسیدن به حرف فارسی/عربی،
 *    گیومه، ویرگول/نقطه‌ویرگول فارسی، علامت سؤال فارسی یا دونقطه تمام می‌شود.
 *  - پرانتزهای بازِ بی‌جفت (مثل «(اگر x ≥ 3)») از دنباله بیرون می‌مانند؛ بستهٔ بی‌جفت دنباله را می‌بُرد.
 *  - عملگرها و فاصله‌ها و نقطه‌گذاری آویزان در دو سر دنباله حذف می‌شوند (مثل «= k² ×» ← «k²»)،
 *    جز منفی/مثبت/رادیکال چسبیده به عدد (−۱، √۱۶) و قدرمطلق جفت‌شده.
 *  - فقط دنباله‌ای جدا می‌شود که حرف لاتین، عملگر ریاضی یا مختصات/مجموعه داشته باشد؛ عدد تنها دست نمی‌خورد.
 */
object MathRunIsolator {
    const val LRI = '\u2066'
    const val PDI = '\u2069'

    private const val OPERATORS = "=+−-–×÷*/^√∛≤≥<>≠≈≅≡±∓∈∉∋⊂⊆⊃⊇⊄∪∩∖∅∞⟹⟺⇔⇒→↔∑∏∫∂∆Δ∇%٪‰|_'′″°·∘•⋅…~¬∧∨∀∃!"
    private const val STRONG_MATH_OPS = "=+−×÷*/^√∛≤≥<>≠≈≅≡±∓∈∉∋⊂⊆⊃⊇⊄∪∩∖∅∞⟹⟺⇔⇒∑∏∫|_'′"
    private const val SUPER_SUB = "⁰¹²³⁴⁵⁶⁷⁸⁹⁺⁻⁼⁽⁾ⁿⁱᵃᵇᶜᵈᵉᶠᵍʰʲᵏˡᵐᵒᵖʳˢᵗᵘᵛʷˣʸᶻ₀₁₂₃₄₅₆₇₈₉₊₋₌₍₎ₐₑₒₓₕₖₗₘₙₚₛₜ"
    private const val OPEN = "([{"
    private const val CLOSE = ")]}"

    private fun isPersianLetter(c: Char): Boolean {
        if (c in '\u06F0'..'\u06F9' || c in '\u0660'..'\u0669') return false
        return c in '\u0600'..'\u06FF' || c in '\u0750'..'\u077F' || c in '\u08A0'..'\u08FF' ||
            c in '\uFB50'..'\uFDFF' || c in '\uFE70'..'\uFEFF' || c == '\u200C'
    }

    private fun isDigit(c: Char) = c in '0'..'9' || c in '۰'..'۹' || c in '٠'..'٩'

    private fun isLatinLike(c: Char): Boolean =
        c in 'a'..'z' || c in 'A'..'Z' ||
            c in '\u0370'..'\u03FF' || // یونانی: π، α، Δ
            c in "ℕℤℚℝℂℙ" || c in SUPER_SUB

    private fun isOperator(c: Char) = c in OPERATORS

    /** کاراکترهایی که می‌توانند داخل دنباله بیایند. */
    private fun isRunChar(c: Char): Boolean =
        isLatinLike(c) || isDigit(c) || isOperator(c) || c in OPEN || c in CLOSE ||
            c == ' ' || c == '\u00A0' || c == '\u2060' || c == ',' || c == '.' || c == '٫' || c == ';' || c == '?'

    /** کاراکترهای شروع‌کننده (فاصله و نقطه‌گذاری دنباله را شروع نمی‌کنند). */
    private fun isRunStart(c: Char): Boolean = isLatinLike(c) || isDigit(c) || isOperator(c) || c in OPEN

    /**
     * [normalizeMinus]: also writes every unary/binary minus inside a detected formula as U+2212 (from the token roles
     * of [com.example.ui.math.ProseMathTokenizer]); hyphens, ranges and prose dashes are never touched. Off by default,
     * because the full prose pipeline (BidiFormatter) does its own minus pass.
     */
    fun isolate(line: String, normalizeMinus: Boolean = false): String {
        if (line.isEmpty()) return line
        if (line.none { isLatinLike(it) || it in STRONG_MATH_OPS || it == '-' || it == '–' }) return line
        // اگر خط از قبل جزیره دارد، دست نمی‌زنیم.
        if (line.any { it == LRI || it == PDI || it == '\u202D' || it == '\u202E' }) return line
        val sb = StringBuilder(line.length + 16)
        var i = 0
        val n = line.length
        while (i < n) {
            val c = line[i]
            if (!isRunStart(c)) {
                sb.append(c); i++; continue
            }
            // ۱) گسترش خام تا اولین کاراکتر غیرمجاز
            var j = i
            while (j < n && isRunChar(line[j])) j++
            // ۲) برش با توازن پرانتزها
            val (s, e) = trimRun(line, i, j)
            if (s >= e || !qualifies(line, s, e)) {
                // این دنباله ریاضی نیست؛ تا انتهای بخش بررسی‌شده بنویس و ادامه بده
                val stop = maxOf(e, i + 1).coerceAtMost(n)
                sb.append(line, i, stop)
                i = stop
                continue
            }
            sb.append(line, i, s)
            val kind = com.example.ui.math.ProseMathTokenizer.analyze(line, s, e)
            val run = if (normalizeMinus && kind == com.example.ui.math.ProseMathTokenizer.Kind.FORMULA)
                com.example.ui.math.ProseMathTokenizer.normalizeMinus(line, s, e) else line.substring(s, e)
            sb.append(LRI).append(if (isFormula(run, kind)) com.example.ui.math.MathEngine.glue(run) else run).append(PDI)
            i = e
        }
        return sb.toString()
    }

    /**
     * یک فرمول (نه عبارت انگلیسی) در پاراگراف راست‌به‌چپ نباید بین دو خط بشکند؛ وگرنه نیمهٔ اولش انتهای چپ یک خط
     * و نیمهٔ دومش ابتدای راست خط بعد می‌افتد. A formula run (has a math operator or a super/subscript, or is a short
     * coordinate pair) is glued into one unbreakable unit; English words and phrases keep their normal wrapping.
     */
    private fun isFormula(run: String, kind: com.example.ui.math.ProseMathTokenizer.Kind): Boolean = when (kind) {
        com.example.ui.math.ProseMathTokenizer.Kind.FORMULA -> run.length <= 60
        com.example.ui.math.ProseMathTokenizer.Kind.COORDINATES -> run.length <= 24
        else -> false
    }

    /** دو سر دنبالهٔ [start, end) را مرتب می‌کند و بازهٔ نهایی را برمی‌گرداند. */
    private fun trimRun(line: String, start: Int, endExclusive: Int): Pair<Int, Int> {
        var s = start
        var e = endExclusive
        // بستهٔ بی‌جفت در میانه: دنباله همان‌جا تمام می‌شود
        run {
            val stack = ArrayList<Int>()
            var k = s
            while (k < e) {
                val ch = line[k]
                if (ch in OPEN) stack.add(k)
                else if (ch in CLOSE) {
                    val expected = OPEN[CLOSE.indexOf(ch)]
                    if (stack.isNotEmpty() && line[stack.last()] == expected) stack.removeAt(stack.lastIndex)
                    else { e = k; break }
                }
                k++
            }
            // بازِ بی‌جفت (مثل «(اگر …») : دنباله پیش از اولین باز بی‌جفت تمام می‌شود
            val unmatchedOpen = stack.firstOrNull { it < e }
            if (unmatchedOpen != null) e = unmatchedOpen
        }
        var changed = true
        while (changed && s < e) {
            changed = false
            // سرِ آغاز
            val a = line[s]
            val next = if (s + 1 < e) line[s + 1] else ' '
            val keepLead = when {
                a in OPEN || isLatinLike(a) || isDigit(a) -> true
                a in "−-+±√∛∑∫∂∆Δ∇¬~" && (isDigit(next) || isLatinLike(next) || next in OPEN || next in "√") -> true
                a == '|' && countChar(line, s, e, '|') >= 2 -> true
                else -> false
            }
            if (!keepLead) { s++; changed = true; continue }
            // سرِ پایان
            val z = line[e - 1]
            val prev = if (e - 2 >= s) line[e - 2] else ' '
            val keepTail = when {
                z in CLOSE || isLatinLike(z) || isDigit(z) -> true
                z == '|' && countChar(line, s, e, '|') % 2 == 0 -> true
                z in "′″'°%٪∞∅" -> true
                z == '!' && (isDigit(prev) || isLatinLike(prev)) && countChar(line, s, e - 1, '!') >= 1 -> true // فاکتوریل: ۸!/۶! (نه «!» پایان جمله)
                // «?» انگلیسی پایان جملهٔ پرسشی انگلیسی است (سؤال فارسی «؟» دارد): داخل جزیره می‌ماند تا روی صفحه
                // «What is your name?» بیاید، نه «?What is your name» (عکس‌های هانوفر، found1406-en-02 و en-13).
                z == '?' && (isLatinLike(prev) || prev == '\'' || prev in CLOSE) -> true
                z == '.' && e - 3 >= s && line[e - 2] == '.' && line[e - 3] == '.' && e < line.length && line[e] in CLOSE -> true
                else -> false
            }
            if (!keepTail) { e--; changed = true; continue }
            // بعد از برش دوباره توازن را بسنج
            val (s2, e2) = rebalance(line, s, e)
            if (s2 != s || e2 != e) { s = s2; e = e2; changed = true }
        }
        return s to e
    }

    private fun rebalance(line: String, s: Int, e: Int): Pair<Int, Int> {
        val stack = ArrayList<Int>()
        var end = e
        var k = s
        while (k < end) {
            val ch = line[k]
            if (ch in OPEN) stack.add(k)
            else if (ch in CLOSE) {
                val expected = OPEN[CLOSE.indexOf(ch)]
                if (stack.isNotEmpty() && line[stack.last()] == expected) stack.removeAt(stack.lastIndex)
                else { end = k; break }
            }
            k++
        }
        val unmatched = stack.firstOrNull { it < end }
        if (unmatched != null) {
            // اگر باز بی‌جفت اولِ دنباله است، از آن بگذر؛ وگرنه دنباله پیش از آن تمام می‌شود
            return if (unmatched == s) (s + 1) to end else s to unmatched
        }
        return s to end
    }

    private fun countChar(line: String, s: Int, e: Int, c: Char): Int {
        var n = 0
        for (k in s until e) if (line[k] == c) n++
        return n
    }

    /**
     * آیا این دنباله ارزش جداسازی چپ‌به‌راست دارد؟ تصمیم با توکن‌ساز موتور ریاضی است: فرمول، واژهٔ لاتین یا مختصات بله؛
     * عدد تنها، سال، بازهٔ صفحه/سؤال، تاریخ و شناسه نه.
     */
    private fun qualifies(line: String, s: Int, e: Int): Boolean =
        com.example.ui.math.ProseMathTokenizer.analyze(line, s, e) != com.example.ui.math.ProseMathTokenizer.Kind.PLAIN
}
