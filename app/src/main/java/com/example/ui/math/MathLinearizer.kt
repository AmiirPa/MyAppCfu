package com.example.ui.math

import com.example.ui.math.MathNode.AtomKind

/**
 * تبدیل درخت فرمول به متن خطی یونیکد (برای متن ساده، گزینه‌ها، جستجو، اشتراک‌گذاری و دسترس‌پذیری).
 *
 * Linear Unicode form of a formula: `\frac{a+b}{2}` → `(a + b)/2`, `x^{2}` → `x²`, `\sqrt[3]{8}` → `∛8`.
 * Used wherever a formula must live inside a plain string (MCQ options, list cards, dialogs, search, share)
 * and as the accessibility text of the native renderer. Operand and operator order is exactly the source order.
 */
object MathLinearizer {
    private const val RLI = '\u2067'
    private const val PDI = '\u2069'

    internal val SUP = mapOf(
        '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴', '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
        '+' to '⁺', '−' to '⁻', '-' to '⁻', '=' to '⁼', '(' to '⁽', ')' to '⁾', 'n' to 'ⁿ', 'i' to 'ⁱ', 'x' to 'ˣ', 'y' to 'ʸ',
        '∘' to '°', '°' to '°', '′' to '′', 'm' to 'ᵐ', 'k' to 'ᵏ', 'a' to 'ᵃ', 'b' to 'ᵇ', 'c' to 'ᶜ', 'd' to 'ᵈ', 'e' to 'ᵉ', 't' to 'ᵗ', 'r' to 'ʳ', 'p' to 'ᵖ'
    )
    internal val SUB = mapOf(
        '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄', '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈', '9' to '₉',
        '+' to '₊', '−' to '₋', '-' to '₋', '=' to '₌', '(' to '₍', ')' to '₎', 'n' to 'ₙ', 'i' to 'ᵢ', 'j' to 'ⱼ', 'x' to 'ₓ',
        'm' to 'ₘ', 'k' to 'ₖ', 'a' to 'ₐ', 'e' to 'ₑ', 'o' to 'ₒ', 't' to 'ₜ', 'r' to 'ᵣ', 'p' to 'ₚ', 's' to 'ₛ', 'h' to 'ₕ', 'l' to 'ₗ'
    )

    fun toLinear(node: MathNode, persianDigits: Boolean): String =
        MathNumerals.localize(lin(node).trim().replace(Regex(" {2,}"), " "), persianDigits)

    private fun isUnaryContext(prev: MathNode?): Boolean =
        prev == null || (prev is MathNode.Atom && prev.kind in setOf(AtomKind.OPERATOR, AtomKind.RELATION, AtomKind.OPEN, AtomKind.PUNCT)) ||
            prev is MathNode.BigOperator

    private fun lin(node: MathNode): String = when (node) {
        is MathNode.Row -> buildString {
            var prev: MathNode? = null
            val kids = node.children
            for ((idx, child) in kids.withIndex()) {
                if (child is MathNode.Space) { append(if (child.em >= 0.5f) "  " else if (child.em > 0f) " " else ""); continue }
                // «(1/18)π»: a fraction glued to the next factor is parenthesised so «1/18π» is never read as 1/(18π)
                val next = kids.getOrNull(idx + 1)
                val gluedFraction = child is MathNode.Fraction && next != null && next !is MathNode.Space &&
                    !(next is MathNode.Atom && next.kind in setOf(AtomKind.OPERATOR, AtomKind.RELATION, AtomKind.PUNCT, AtomKind.CLOSE))
                val s = if (gluedFraction) "(" + lin(child) + ")" else lin(child)
                if (child is MathNode.Atom) {
                    when (child.kind) {
                        AtomKind.OPERATOR -> if (isUnaryContext(prev) && child.text in setOf("−", "+", "±", "∓")) append(s) else append(' ').append(s).append(' ')
                        AtomKind.RELATION -> append(' ').append(s).append(' ')
                        AtomKind.PUNCT -> if (s == ",") append(", ") else append(s)
                        AtomKind.FUNCTION -> { append(s); append(' ') }
                        else -> append(s)
                    }
                } else if (child is MathNode.BigOperator) {
                    append(s).append(' ')
                } else append(s)
                prev = child
            }
        }
        is MathNode.Atom -> node.text
        is MathNode.Text -> if (node.text.any { LatexParser.isRtlLetter(it) }) "$RLI${node.text}$PDI" else node.text
        is MathNode.Space -> if (node.em > 0f) " " else ""
        is MathNode.Fraction -> wrapIfCompound(node.numerator) + "/" + wrapIfCompound(node.denominator)
        is MathNode.Scripts -> {
            val base = if (node.base is MathNode.Row && node.base.children.isEmpty()) "" else wrapIfCompound(node.base)
            base + (node.sub?.let { script(it, SUB, "_") } ?: "") + (node.sup?.let { script(it, SUP, "^") } ?: "")
        }
        is MathNode.Root -> {
            val idx = node.index?.let { lin(it).trim() }
            val sign = when (idx) { null, "", "2" -> "√"; "3" -> "∛"; "4" -> "∜"; else -> (script(node.index, SUP, "^")) + "√" }
            sign + wrapIfCompound(node.radicand)
        }
        is MathNode.Fenced -> node.open + lin(node.body).trim() + node.close
        is MathNode.BigOperator -> node.symbol + (node.lower?.let { script(it, SUB, "_") } ?: "") + (node.upper?.let { script(it, SUP, "^") } ?: "")
        is MathNode.Matrix -> {
            val body = node.rows.joinToString(" ; ") { r -> r.joinToString("  ") { lin(it).trim() } }
            if (node.open.isEmpty() && node.close.isEmpty()) (if (node.rows.size > 1) "[$body]" else body) else "${node.open}$body${node.close}"
        }
        is MathNode.Cases -> "{ " + node.rows.joinToString(" ; ") { (v, c) -> lin(v).trim() + (c?.let { ",  " + lin(it).trim() } ?: "") } + " }"
        is MathNode.Accent -> {
            val b = lin(node.base).trim()
            val mark = when (node.accent) { "‾" -> '\u0305'; "→" -> '\u20D7'; "^" -> '\u0302'; "~" -> '\u0303'; "˙" -> '\u0307'; "¨" -> '\u0308'; "_" -> '\u0332'; else -> '\u0305' }
            if (b.length == 1) "$b$mark" else b.map { "$it$mark" }.joinToString("")
        }
    }

    private fun isSimple(node: MathNode): Boolean = when (node) {
        is MathNode.Atom -> true
        is MathNode.Scripts -> isSimple(node.base)
        is MathNode.Fenced, is MathNode.Root, is MathNode.Text -> true
        is MathNode.Row -> node.children.size == 1 && isSimple(node.children[0])
        else -> false
    }

    private fun wrapIfCompound(node: MathNode): String {
        val s = lin(node).trim()
        return if (isSimple(node)) s else "($s)"
    }

    private fun script(node: MathNode, map: Map<Char, Char>, marker: String): String {
        val s = lin(node).replace(" ", "")
        val ascii = MathNumerals.localize(s, persian = false)
        return if (ascii.isNotEmpty() && ascii.all { map.containsKey(it) }) ascii.map { map.getValue(it) }.joinToString("")
        else if (ascii.length == 1) "$marker$ascii" else "$marker($s)"
    }
}

/**
 * توصیف گفتاری فارسی فرمول برای TalkBack (دسترس‌پذیری).
 * Persian spoken description of a formula for screen readers.
 */
object MathSpeech {
    fun describe(node: MathNode): String = MathNumerals.localize(say(node).replace(Regex(" {2,}"), " ").trim(), persian = true)

    private fun say(n: MathNode): String = when (n) {
        is MathNode.Row -> n.children.joinToString(" ") { say(it) }
        is MathNode.Atom -> when (n.text) {
            "−" -> "منها"; "+" -> "به‌علاوه"; "×", "·" -> "ضرب در"; "÷" -> "تقسیم بر"; "=" -> "مساوی"
            "≤" -> "کوچک‌تر یا مساوی"; "≥" -> "بزرگ‌تر یا مساوی"; "<" -> "کوچک‌تر از"; ">" -> "بزرگ‌تر از"
            "≈" -> "تقریباً برابر"; "≠" -> "نامساوی"; "±" -> "مثبت منفی"; "→" -> "میل می‌کند به"; "∞" -> "بی‌نهایت"
            "%", "٪" -> "درصد"; "(" -> "پرانتز باز"; ")" -> "پرانتز بسته"
            else -> n.text
        }
        is MathNode.Text -> n.text
        is MathNode.Space -> ""
        is MathNode.Fraction -> "کسر ${say(n.numerator)} بر ${say(n.denominator)}"
        is MathNode.Scripts -> say(n.base) + (n.sub?.let { " اندیس ${say(it)}" } ?: "") +
            (n.sup?.let { if (it is MathNode.Atom && it.text == "2") " به توان دو" else " به توان ${say(it)}" } ?: "")
        is MathNode.Root -> (n.index?.let { "ریشهٔ ${say(it)}م " } ?: "رادیکال ") + say(n.radicand)
        is MathNode.Fenced -> if (n.open == "|") "قدرمطلق ${say(n.body)}" else "پرانتز ${say(n.body)} بسته"
        is MathNode.BigOperator -> when (n.symbol) { "∑" -> "مجموع"; "∫" -> "انتگرال"; "lim" -> "حد"; "∏" -> "حاصل‌ضرب"; else -> n.symbol } +
            (n.lower?.let { " از ${say(it)}" } ?: "") + (n.upper?.let { " تا ${say(it)}" } ?: "")
        is MathNode.Matrix -> "ماتریس " + n.rows.joinToString("، سطر بعد ") { r -> r.joinToString(" ، ") { say(it) } }
        is MathNode.Cases -> "تابع چندضابطه‌ای: " + n.rows.joinToString("؛ ") { (v, c) -> say(v) + (c?.let { " اگر ${say(it)}" } ?: "") }
        is MathNode.Accent -> say(n.base)
    }
}
