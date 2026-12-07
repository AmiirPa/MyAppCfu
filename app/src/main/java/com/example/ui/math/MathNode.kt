package com.example.ui.math

/**
 * درخت نحوی (AST) یک فرمول LaTeX. منبع حقیقت همیشه رشتهٔ LaTeX است؛ این درخت فقط برای نمایش ساخته می‌شود.
 *
 * Abstract syntax tree of one LaTeX formula. The LaTeX source string stays the source of truth;
 * this tree is built only for display (native Compose layout, linear Unicode fallback, accessibility).
 * Pure Kotlin: no Android/Compose imports, so it is unit-testable on the JVM.
 */
sealed class MathNode {

    /** Kind of an atom; decides spacing in the linear form and styling in the native renderer. */
    enum class AtomKind { NUMBER, VARIABLE, OPERATOR, RELATION, PUNCT, OPEN, CLOSE, FUNCTION, SYMBOL }

    /** A horizontal sequence (a group `{…}` or a whole formula). */
    data class Row(val children: List<MathNode>) : MathNode()

    /** One atom: a number (`12.5`), a variable (`x`), an operator (`+`, `−`, `×`), a relation (`=`, `≤`) … */
    data class Atom(val text: String, val kind: AtomKind) : MathNode()

    /** `\frac{num}{den}` */
    data class Fraction(val numerator: MathNode, val denominator: MathNode) : MathNode()

    /** `base^{sup}_{sub}` (either script may be null). */
    data class Scripts(val base: MathNode, val sup: MathNode?, val sub: MathNode?) : MathNode()

    /** `\sqrt{x}` or `\sqrt[n]{x}`. */
    data class Root(val radicand: MathNode, val index: MathNode?) : MathNode()

    /** `\left( … \right)` and every pair of stretchy delimiters; "" means an invisible `.` delimiter. */
    data class Fenced(val open: String, val close: String, val body: MathNode) : MathNode()

    /** Large operator `\sum`, `\prod`, `\int`, `\lim`, `\max`… with optional lower/upper limits. */
    data class BigOperator(
        val symbol: String,
        val lower: MathNode?,
        val upper: MathNode?,
        /** true: limits are drawn below/above (sum, prod, lim); false: as scripts to the right (int). */
        val limitsUnderOver: Boolean
    ) : MathNode()

    /** `matrix`, `pmatrix`, `bmatrix`, `vmatrix`, `Bmatrix`, `aligned`, `array` environments. */
    data class Matrix(val rows: List<List<MathNode>>, val open: String, val close: String) : MathNode()

    /** `cases` environment: each row is value & condition. */
    data class Cases(val rows: List<Pair<MathNode, MathNode?>>) : MathNode()

    /** `\overline`, `\bar`, `\vec`, `\hat`, `\dot`, `\underline`. */
    data class Accent(val base: MathNode, val accent: String, val under: Boolean = false) : MathNode()

    /** `\text{…}`, `\mathrm{…}`: literal text (may be Persian; it gets its own RTL isolate inside the LTR formula). */
    data class Text(val text: String) : MathNode()

    /** `\,` `\;` `\quad` … width in em. */
    data class Space(val em: Float) : MathNode()
}

/** A formula that could not be parsed; carries the position for logs. */
class LatexParseException(val position: Int, message: String) : IllegalArgumentException(message)
