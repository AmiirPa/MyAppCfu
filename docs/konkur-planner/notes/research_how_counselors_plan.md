# How real Konkur humanities plans are built (research 2026-12-05)

Sources fetched:
- tahsilbama 120-day ensani 1406 plan: https://tahsilbama.com/برنامه-رایگان-۱۲۰-روزه-کنکور-انسانی/
- Kanoon 12 ensani 1405-06 budget (via konkurstudy, from kanoon.ir/Barname/63): https://konkurstudy.ir/school/news/ghalamchi-exams-12-ensani
Search-only leads: notruphil (آموزشی test right after learning, تثبیتی/timed days after), motaleayar (read→test→analyse→review per small topic), kanoon interviews (week 1 read budget, week 2 test+review), forum (test 24h after).

## Findings
1. Each cell is «مطالعه و تست»: read the topic then do its tests in the same session. Later days add «تست درس X» and cumulative «تست درس ۱ تا ۳», «تست فصل», «تست سال دهم».
2. Every subject runs on its own track, in parallel: 4–7 subjects per day; each subject's grade 10 → 11 → 12 in order; a long topic is split into numbered sessions (جلسه ۱..۴) on consecutive days. Arabic/math appear almost daily, so no subject's chain is left to the end.
3. Deadline-driven content calendar (Kanoon): 21 exams 13 Azar 1405 – 4 Tir 1406. جمع‌بندی 10+11: 2 Bahman and 7 Farvardin 1406; 12 first half: 25 Dey, 20 Farvardin; 12 second half: 31 Ordibehesht; نهایی-like full 12: 7 and 14 Khordad; Konkur-like (160 q): 21, 28 Khordad, 4 Tir 1406.
4. End phase: tahsilbama last 10 of 120 days only comprehensive tests; comprehensive tests start from day 20, mixed in.
5. Falling behind: move the day forward, keep session order, compress the final comprehensive-test days.

## Gap vs our engine (v9)
- Engine places the per-lesson test as a separate block 1–3 days later and protects that window; moving reading earlier (CP, pull) breaks it. Real plans test in the same session and add follow-up tests later on the same subject track.
- Engine picks the next block by a global subject score; long prereq chains (arabi11:7) get starved. Real plans give each subject a steady track.
- Engine is greedy forward; real plans fix deadlines first and fit sessions backward.

## Proposal
Per-subject tracks with deadlines: each subject's pass-1 sessions spread evenly up to a pass-1 deadline (aligned to the Kanoon budget dates). Weekly sessions per subject ∝ its remaining minutes. Every reading session ends with its آموزشی test; the follow-up تثبیتی test goes on the same track 1–3 days later. If hours are short, the engine shows the exact extra minutes per day needed instead of dropping lessons.
