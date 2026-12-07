# Math engine — global integration (one engine, every screen)

## What was wrong
The past-exam review («مرور پاسخ‌ها», Tools tab) drew options and explanations with `MathAwareText`, which only
ran the engine when the text had LaTeX delimiters. Plain set/arithmetic math such as `(A ∩ B) ∪ (A ∩ C)` or
`A − (A − C) = A ∩ C` went to a bare `Text` inside an RTL paragraph (the theme forces `TextDirection.Rtl`).
The Unicode bracket-pair rule (UBA N0) then made `) ∪ (` right-to-left, so the two halves of every option traded
places and formulas in explanations jumped to line ends.

## One engine, one API
* `MathEngine` (ui/math) — parse/validate LaTeX (`LatexParser`), linearize, fallback (never raw LaTeX), BiDi islands.
* `ProseMathTokenizer` (ui/math, new) — the plain-text detection stage: tokenizes a candidate run (numbers in any
  digit script, Latin/Greek symbols, operators, dashes, slashes, brackets, bars…) and decides FORMULA / LATIN /
  COORDINATES / PLAIN; decides unary vs binary minus vs hyphen/range/date per dash. `MathRunIsolator` uses it.
* `MathEngine.formatProse(text)` — the one string API (full app prose pipeline + LTR isolation of LTR-only lines).
* `MathEngine.isolateInline(text)` — light variant: only formulas isolated, every other character kept (Arabic, memo).
* `MathAwareText(text, …)` — the one composable. Every educational string, with or without LaTeX. Display LaTeX →
  native `MathFormula`; a line that is only a formula stays on one line and scrolls horizontally in its own box.

## Render paths
| Path | Renderer |
|---|---|
| Lesson reader, flashcards, quiz (calm) | `ReadingText` / `OptionCard` → `BidiFormatter.formatMixedPersianText` → engine |
| Tables / diagrams | `SmartDiagramAndFormulaBlock` → `BiDiText` → engine |
| Exam session, exam review (options, explanation, shortcut), Nahaee, diagnostic, lesson Konkoor questions, answer sheets | `MathAwareText` (now always through the engine) |
| Exam result mistakes list | `MathEngine.formatProse` |
| Memo book cards (body, example, mnemonic, title) | `MathEngine.isolateInline` |
| Memo hub / search rows | `BidiFormatter.formatMixedPersianText`; search uses `MathEngine.matches` |
| Reader glossary meaning, «stuck on topic» notes | `MathAwareText` |

## Tests
`MathEngineGlobalSuiteTest` (spec sections A–I, minus roles, false positives, fallback, idempotency) and
`ExamReviewMathShotsTest` (J: the real review screen, light/dark × 360/840 dp → CI artifact `math-shots`).
