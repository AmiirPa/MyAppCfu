# v9 engine constants — source / derivation (engine3, 2026-12-03 ~20:45 Tehran)

Rule (user, 20:25): no hand-tuned constant without a written derivation. Below: every number the pass / per-day / % math uses,
where it lives, and where it comes from. «ASSUMPTION» = no research source on disk; it is an engine choice and is flagged as
such (not yet derived — open item).

| constant | value | where | source / derivation |
|---|---|---|---|
| pass multipliers (reading min/page of pass k vs pass 1) | 0.5, 0.3 (passes 2, 3) | Standards.passMultipliers (standards.json «passes») | research standards file (data/standards.json) |
| pass 4 / pass ≥ 5 multiplier | 0.22 / 0.20 | Standards default list / Planner.buildCatalog `?: 0.2` | ASSUMPTION (row 51 worker; continues the 0.5 → 0.3 decay) |
| min/page floor of a later pass | 0.8′ | Planner.buildCatalog `max(0.8, mpp × mult)` | ASSUMPTION (a page cannot be re-read in < 0.8′) |
| pass capacity share of a day | 0.70 of budget (+ in-class) | Planner.passCapOf | ASSUMPTION documented in code: «reviews, weekly reviews, drills take the rest»; measured on the plan: spaced reviews ≈ 18 % of placed minutes at 480′ (notes/v9_hours_table.md, «where the minutes go») |
| test-share correction | × (1 − max(0, testShareTarget − 0.6)) | Planner.passCapOf | user rule «50–70 % tests during the year, 80–90 % after نوروز» (Planner.testShareTarget comment) |
| ′/day for k full passes | (Σ pass 1..k need + نهایی need) / 0.70 / study days ≤ end of main passes | Planner.makeBreakdown → PlanStats.perDayForPasses = onePass/threePassPerDay (single source, V9NoParenTest) | inverse of the capacity rule above (same 0.70) |
| passes that fit | count of k with Σ pass 1..k need + نهایی need ≤ pass capacity | Planner.makeBreakdown | same capacity rule |
| pass-1 room before «خواندن سریع» deferral | 0.92 × pass capacity | Planner.run | ASSUMPTION (8 % slack for rounding / prerequisite waits) |
| «خواندن سریع» saving | 0.4 of a lesson's need (fast pass keeps 60 %) | Planner.run deferral loop | v3 assumption (code comment «a fast pass keeps ~60 % of the time») |
| lesson test window | 1–3 days after the reading (TEST_GAP_MIN/MAX) | Planner consts | user rule, checklist row 9 |
| review offsets | 0, 1, 3, 7, 14, 30, 60 («عادی»); «زیاد» 0,1,2,4,7,12,20,35,60,90,+45 | REVIEW_OFFSETS / ReviewLevels | row 7 (one schedule = standards.json reviewIntervals); «زیاد» ladder v7 |
| review duration | offset ≤ 2: 10 % of lesson minutes clamped 10–15′; later: 12 % clamped 15–20′ | ReviewLevels.minutes | v7 research (short active recall «۳ نکته بدون کتاب», later with ۱۰ تست) |
| block length after the ramp | ≥ 40′, ≤ 90′ | PlannerV2Test / Planner MB | v2 user feedback «standard block lengths» |
| نهایی exam day | nothing before 11:00, ≤ 120′ | EXAM_DAY_FIRST / EXAM_DAY_MAX | v8 audit |
| catch-up share | ≤ 15 % of a day | CATCHUP_SHARE | v6 audit 26 |
| short day (< 100′) carried analyses | leave 55′ = one 40′ main block + 15′ day-after review | Planner step 2 (engine3) | derived from the two rules it protects (40′ block, 15′ review minimum) |
| «آشنایی» skim per lesson | ~12′ (1–4 lessons in one slot) | CoverageGuard (engine3) | ASSUMPTION (titles, key points, end questions of one lesson); A/B: 0 lessons without a session on the V5 profile |
| lesson-test top-up | to 40′ with «tests_prev» tests | Planner.prevTests (engine3) | derived: 40′ block rule + v4 consolidation (tests of the previous lessons) |
| pass-1 share shown | Σ min(need, placed + done) / Σ need over pass-1 reading items (textbook, helper, video, foundation) before the Konkur | PassCover.of / passShare | definition; recomputed independently in V9InvariantsTest I3 |

Open: the ASSUMPTION rows need a research source or a measured derivation before they can be called rigorous.

## engine4 (2026-12-03 ~21:40 Tehran): researched rates applied (main 21:14) — ONE data table

All rates below live in **data/standards.json → «reading_rates_v9»** (read by Standards.parse → Standards.readingRatesZero /
testMinutesZero / passMultipliers). Every other reading/capacity constant lives in **ReadingConstants** (app/engine/.../V9Constants.kt).
Swapping a benchmark = one value in one of those two places. NOTE: app/app/data/standards.json (the APK asset copy) was NOT touched
(rule: don't touch app/app) — it must be synced from data/standards.json before the next APK.

| constant | value | where | source |
|---|---|---|---|
| pass-1 textbook ′/page, «از صفر»: math | 14 (range 10–18) | reading_rates_v9.min_per_page_first_pass.math | notes/v9_benchmarks.md §3 (standards medium 13 + «از صفر» uplift; no page-level Persian source) |
| economy | 6 (4–8) | …economy | v9_benchmarks §3 (Dourkhiz net 1.2–2.4′/p × 2–2.5; Nazemi beginner ≈15′/p all-in) |
| فنون (literature_fonoon) | 13 (10–16) | …literature_fonoon | v9_benchmarks §3 (Dourkhiz فنون ≈11.7′/p all-in) |
| arabic | 12 (9–15) | …arabic | v9_benchmarks §3 (standards medium 11 + uplift) |
| history | 6 (4.5–8) | …history | v9_benchmarks §3 (Dourkhiz-derived; 5 h/week norm check) |
| geography | 4.5 (3.5–6) | …geography | v9_benchmarks §3 |
| sociology | 6 (4.5–8) | …sociology | v9_benchmarks §3 |
| philosophy + logic | 9.5 (7–12) | …philosophy, …logic | v9_benchmarks §3 (one rate for both, main 21:14) |
| psychology | 5 (4–7) | …psychology | v9_benchmarks §3 |
| other levels | rate × old table (reading_time_per_page) level ÷ old «از صفر» | Standards.mpp | ENGINE CHOICE: keeps the old level ratios |
| subjects not in the table (dini, farsi, english, negaresh, salamat) | old table | reading_time_per_page | unchanged (research did not re-price نهایی-only subjects, v9_benchmarks §3) |
| learning test, memorization subjects | 2.0′ solve + 1.5′ analysis = 3.5′ | reading_rates_v9.learning_test_min_per_question.default | v9_benchmarks §2e/§4 (Kanoon «پیمانه» 3′ all-in; harfeakhar ceiling 5–6′); main 21:14 |
| learning test, math | 3.0′ + 2.0′ = 5′ | …math | same; main 21:14 |
| learning test, arabic / فنون | 3.0′ + 2.0′ = 5′ | …arabic, …literature | ENGINE CHOICE, NOT stated by main: skill subjects kept at the math value (≈ the engine's old 5′). Confirm. |
| test time at other levels | solve × learningSolveFactor[lv]/[«از صفر»]; analysis ratio × analysisLearning[lv]/[«از صفر»] | Planner.learnPerTest / anRatio | ENGINE CHOICE: old level ratios |
| pass multipliers 2..5 | 0.5, 0.3, 0.15, 0.10 (pass ≥ 6 = 0.10) | reading_rates_v9.pass_multipliers | passes 2/3 standards (virgool ×0.5); 4/5 main 21:14 («تورق» level, v9_benchmarks §4) |
| 0.8′/page floor | kept | ReadingConstants.PAGE_FLOOR_MIN | main 21:14 keep; v9_benchmarks §4 |
| 0.70 pass capacity | kept | ReadingConstants.PASS_CAPACITY_SHARE | main 21:14 keep; v9_benchmarks §4 |
| 0.92 pass-1 room, 0.6 fast keep, 0.8 video, 0.08 difficulty step, 1.15 weak lesson, 50′ unknown lesson, 12′ skim/lesson | unchanged | ReadingConstants | ASSUMPTION (no source yet) |
| «خواندن سریع» deferral | OFF when PassFirst is active (own hours / passFirst) | Planner.run | main 21:08 «pass 1 must fit the whole syllabus» (a 60 % reading is not the whole syllabus) |

## fix-C (2026-12-04 evening Tehran): merge A+B, weekly touch, lesson-test room — new values

| constant | value | where | source |
|---|---|---|---|
| block standard after the ramp (refill give-up, week-touch block, pull-back «no new short block») | 40′ (≤ 90′) | ReadingConstants.MAIN_BLOCK_MIN (fix-A) | v2 user feedback «standard block lengths»; PlannerV2Test.blockLengthsAreStandard (≥ 40′ after day 35, ≤ 90′) |
| WeekTouch break around an inserted block | 10′ | WeekTouch.BREAK | same 10′ padding as LessonTests.fromFree / PrereqOrder.tailPlace (engine convention); polishDay lays the real breaks |
| WeekTouch minimum gap / pull-back clearance / run reach | 5′ | WeekTouch.MIN_GAP, LessonTests.pullBack, LessonTests.fromRead | research v5 min_break_min = 5 (V7Day.MIN_BREAK, PlannerV2Test.breaksAreNeverTiny) |
| WeekTouch window fit: 15′ per block for breaks | 15′ | WeekTouch.tryMove | OWN, UNSOURCED (estimate of the break table's typical break so polishDay mode 0 fits) |
| WeekTouch later blocks tried per (week, subject) | 8 | WeekTouch.MAX_TRIES | OWN, UNSOURCED (search bound only, no effect on content) |
| fromRead destination horizon for displaced readings | ≤ 14 days later, ≤ 7 days earlier, 6 tries | LessonTests.fromRead | OWN, UNSOURCED (search bound; every move is validated by PrereqOrder.violations, the lesson-test windows and the day budgets) |
| test sitting minimum in a swapped run | minTest (40′ after the ramp) + min(analysis, 10′) | LessonTests.minLen (existing) | unchanged engine rule |

## Source status of the disclosed constants (fix-C, 2026-12-04; values UNCHANGED — labels only)

VERIFIED = traced to a research note / user decision in this file; HEURISTIC = engine choice without a source; PENDING = needs the
user's confirmation or a benchmark. One home per value: ReadingConstants (V9Constants.kt) or data/standards.json «reading_rates_v9».

| constant | value | home | status |
|---|---|---|---|
| pass capacity share | 0.70 | ReadingConstants.PASS_CAPACITY_SHARE | PENDING — «main 21:14 keep» (user kept it), no benchmark |
| later-pass factors | 0.22 / 0.20 | planner later-pass sizing (HANDOFF_v9 «0.22/0.20 later-pass factor») | HEURISTIC/PENDING |
| page floor | 0.8′/page | ReadingConstants.PAGE_FLOOR_MIN | PENDING — kept by main 21:14, no benchmark |
| pass-1 room | 0.92 | ReadingConstants.PASS1_ROOM_SHARE | HEURISTIC (ASSUMPTION in code) |
| fast-pass saving | 0.4 (= 1 − FAST_PASS_KEEP 0.6) | ReadingConstants.FAST_PASS_KEEP | HEURISTIC (v3 assumption) |
| «آشنایی» skim | 12′/lesson | ReadingConstants.SKIM_MIN_PER_LESSON | HEURISTIC (ASSUMPTION in code) |
| lesson test Arabic / فنون | 5′/question (3.0 + 2.0) | reading_rates_v9.learning_test_min_per_question | PENDING — ENGINE CHOICE, not stated by main |
| lesson test memorisation subjects | 3.5′/question (2.0 + 1.5) | same, .default | VERIFIED (v9_benchmarks §2e/§4; main 21:14) |
| lesson test math | 5′/question (3.0 + 2.0) | same, .math | VERIFIED (v9_benchmarks; main 21:14) |
| refill pieces per slot | 3, up to 6 while the block is under 40′ | PrereqOrder.apply (fix-A/B merge) | HEURISTIC (3 = original engine; 6 = fix-A, own) |
| block growth cap | 90′ (pull-back / week-touch / run swap never make a block > 90′) | LessonTests.pullBack, fromRead, WeekTouch | VERIFIED as an existing rule (blockLengthsAreStandard «≤ 90», v2 feedback «≤ 90′» row above). The user's 2026-12-04 plan mentions a 90′ cap on block GROWTH — that use as a growth limit is HEURISTIC/PENDING (no separate source) |

## v9 release (2026-12-05 Tehran): new values

| constant | value | where | source |
|---|---|---|---|
| LT_SPLIT_REMAINDER_MIN — smallest remainder piece when a too-long lesson-test sitting is split (placed remainder is topped up to the 40′ standard) | 15′ | Planner.kt `const val LT_SPLIT_REMAINDER_MIN` | HEURISTIC, UNSOURCED (engine choice, no benchmark) |
| AUTO_TEXT_FLOOR — smallest font scale AutoText may shrink a one-line text to | 0.35 | app/app/src/main/java/ir/konkur/planner/ui/components/Components.kt `private const val AUTO_TEXT_FLOOR` | UI CHOICE (layout, not a study number) |
