package com.example.data.figures

/**
 * دو شکل نمونه برای نشان‌دادن قالب (docs/v7-figures.md). محتوای آموزشی عمومی و درست است
 * (نمودار ون و دنبالهٔ حسابی) و به کتاب خاصی ارجاع نمی‌دهد.
 */
object SampleFigures1406 : LessonFigureSet {
    override val figures: List<LessonFigure> = listOf(
        LessonFigure(
            id = "sample-venn-intersection",
            lessonId = "math1-r4-moadele1-mokhtasat-majmooe",
            afterStep = 1,
            title = "نمودار ون: اشتراک دو مجموعه",
            caption = "ناحیهٔ مشترک دو دایره، A ∩ B است: عضوهایی که هم در A هستند و هم در B.",
            svg = """
<svg viewBox="0 0 320 180">
  <rect x="4" y="4" width="312" height="172" rx="14" fill="none" stroke="muted" stroke-width="1.5"/>
  <text x="18" y="26" font-size="14" fill="muted">U</text>
  <circle cx="125" cy="92" r="62" fill="info" fill-opacity="0.18" stroke="info" stroke-width="2"/>
  <circle cx="195" cy="92" r="62" fill="good" fill-opacity="0.18" stroke="good" stroke-width="2"/>
  <path d="M160 41 A62 62 0 0 1 160 143 A62 62 0 0 1 160 41 Z" fill="accent" fill-opacity="0.45">
    <animate attributeName="fill-opacity" values="0.15;0.6;0.15" dur="2.4s" repeatCount="indefinite"/>
  </path>
  <text x="95" y="97" font-size="18" font-weight="bold" fill="info" text-anchor="middle">A</text>
  <text x="225" y="97" font-size="18" font-weight="bold" fill="good" text-anchor="middle">B</text>
  <text x="160" y="97" font-size="13" font-weight="bold" fill="ink" text-anchor="middle">A∩B</text>
</svg>
""".trimIndent()
        ),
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
