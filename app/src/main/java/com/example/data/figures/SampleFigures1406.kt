package com.example.data.figures

/**
 * شکل نمونه برای نشان‌دادن قالب (docs/v7-figures.md): دنبالهٔ حسابی (ریاضی و آمار انسانی).
 * نمونهٔ نمودار ون حذف شد چون درس مجموعه‌ها در مسیر v7 (دهم تا دوازدهم انسانی) وجود ندارد.
 */
object SampleFigures1406 : LessonFigureSet {
    override val figures: List<LessonFigure> = listOf(
        LessonFigure(
            id = "sample-arithmetic-sequence",
            lessonId = "math_05_sequences_arithmetic",
            afterStep = 1,
            title = "دنبالهٔ حسابی: هر جمله، جملهٔ قبلی به‌علاوهٔ d",
            caption = "دنبالهٔ ۲، ۵، ۸، ۱۱، ۱۴: قدر نسبت d = 3 است؛ پس جملهٔ n‌ام: aₙ = 2 + (n − 1)×3",
            svg = """
<svg viewBox="0 0 340 130">
  <line x1="20" y1="80" x2="320" y2="80" stroke="muted" stroke-width="2"/>
  <g font-size="15" text-anchor="middle">
    <circle cx="40" cy="80" r="16" fill="accent"/><text x="40" y="85" fill="on-accent" font-weight="bold">2</text>
    <circle cx="105" cy="80" r="16" fill="accent"/><text x="105" y="85" fill="on-accent" font-weight="bold">5</text>
    <circle cx="170" cy="80" r="16" fill="accent"/><text x="170" y="85" fill="on-accent" font-weight="bold">8</text>
    <circle cx="235" cy="80" r="16" fill="accent"/><text x="235" y="85" fill="on-accent" font-weight="bold">11</text>
    <circle cx="300" cy="80" r="16" fill="accent"/><text x="300" y="85" fill="on-accent" font-weight="bold">14</text>
  </g>
  <g fill="none" stroke="good" stroke-width="2" stroke-linecap="round">
    <path d="M48 58 Q72 28 97 58"/>
    <path d="M113 58 Q137 28 162 58"/>
    <path d="M178 58 Q202 28 227 58"/>
    <path d="M243 58 Q267 28 292 58"/>
  </g>
  <g font-size="13" fill="good" text-anchor="middle" font-weight="bold">
    <text x="72" y="30">+3</text><text x="137" y="30">+3</text><text x="202" y="30">+3</text><text x="267" y="30">+3</text>
  </g>
  <circle cx="40" cy="80" r="22" fill="none" stroke="warn" stroke-width="3">
    <animate attributeName="cx" values="40;105;170;235;300" dur="4s" repeatCount="indefinite"/>
  </circle>
  <g font-size="12" fill="muted" text-anchor="middle">
    <text x="40" y="118">a₁</text><text x="105" y="118">a₂</text><text x="170" y="118">a₃</text><text x="235" y="118">a₄</text><text x="300" y="118">a₅</text>
  </g>
</svg>
""".trimIndent()
        )
    )
}
