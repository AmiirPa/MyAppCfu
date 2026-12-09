# v9 benchmarks: are the pass constants inflated? (research, 2026-12-03 ~21:15 Tehran)

Scope: compare the engine's pass-1 reading need and pass constants (notes/v9_constants.md, v9_hours_table.md, v9_pass_budget.md) with published Persian Konkur benchmarks. Page counts come from `app/app/data/books.json` (35 official chap.sch.ir PDFs). This is research only. No code was changed.

Legend: **fetched** = I opened and read the page. **excerpt** = I saw only the search-result text (the page was blocked or not fetched). **derived** = my calculation from the sources, with the reasoning given.

---

## 1. Bottom line

| constant | engine | verdict | proposed | confidence |
|---|---|---|---|---|
| pass-1 reading ′/page (sample «از صفر» profile, Konkur subjects) | 16.4′/p on average (43,775′ for 2,665 p) | **inflated ~2×** | 4.5–14′/p by subject (table §3); 22,925′ ≈ **382 h** for the 9 Konkur subjects on the real 2,767 pages, vs 43,215′ (720 h) in the engine | medium for memorization subjects, low for math/Arabic/فنون |
| lesson-test time (solve + analysis) | 4.0–5.0′/test for humanities, 7.5′/test for math | **slightly inflated** (upper edge) | ~3.5′/test (2 + 1.5) for memorization subjects, ~5′ for math | medium |
| 0.70 pass-capacity share | 0.70 | **not inflated** (it limits capacity; it does not add need). The sources would also support 0.75–0.80 | keep 0.70 (optional 0.75) | low–medium |
| 0.8′/page floor for later passes | 0.8′ | **not inflated**. It is a skim speed (~75 p/h), already faster than plain reading at ~1.5′/p | keep | medium |
| pass 4 / pass ≥5 factor | 0.22 / 0.20 | **no direct source either way**. Not the bottleneck, because passes 2–4 scale with pass 1, so they shrink once pass 1 is fixed | keep (or 0.15 / 0.10 = «تورق» level) | low |

The main fix is the **minutes-per-page table**. Everything downstream (passes 2–4, the ′/day needed for k passes, "passes that fit") is a multiple of it.

---

## 2. Benchmarks found (with sources)

### 2a. Pages per hour and minutes per lesson
- **Dourkhiz sample weekly plan, humanities** (fetched): https://dourkhiz.com/%D9%86%D9%85%D9%88%D9%86%D9%87-%D8%A8%D8%B1%D9%86%D8%A7%D9%85%D9%87-%D8%B1%DB%8C%D8%B2%DB%8C-%DA%A9%D9%86%DA%A9%D9%88%D8%B1 . Each study unit lists pages + tests + duration:
  - روانشناسی ص123–157 (35 p) + 25 tests in 1:45; ص158–185 (28 p) + 30 tests in 1:45; ص186–206 (21 p) + 30 tests in 1:45
  - اقتصاد ص100–144 (45 p) + 25 tests in 1:30; ص81–99 (19 p) + 30 tests in 1:30
  - منطق ص65–75 (11 p) + 20 tests in 1:30; ص76–100 (25 p) + 25 tests; ص101–114 (14 p) + 25 tests (each 1:30)
  - فلسفه ۱۱ ص44–51 (8 p), ص52–69 (18 p), ص70–79 (10 p), each + 20 tests in 1:30
  - علوم و فنون ۱۲: one lesson per 1:45 unit (no tests listed)
  - *Derived net reading rate* (unit minus ~1.5′/test): psychology 1.9–2.9′/p, economy 1.2–2.4′/p, logic 2.1–5.5′/p, philosophy 3.3–7.5′/p, فنون ≈ 105′ ÷ ~9 p/lesson ≈ 11.7′/p all-in. This plan is written for an average student, not one starting from zero.
- **Hadi Nazemi (consultant), konkur.in** (fetched): https://konkur.in/86215 . His example is "one دینی lesson in 1:30", with **6 pages in 1:30 (≈15′/p including tests)** as a starting pace that the student should then push up. It is a beginner pace.
- **Student/forum report** (excerpt only, page behind a bot check): https://forum.konkur.in/thread71222.html . A top-ranked student said they averaged **5–6 pages per hour** (≈10–12′/p, all-in).
- **Plain reading speed** (excerpts): 150–250 words/min ⇒ about **40 pages/hour** for 300–350-word pages (≈1.5′/p). Sources: https://www.karamooz.com/blog/speed-reading-for-konkour/ , https://mag.gozine2.ir/%D8%AE%D9%88%D8%A7%D9%86%D8%AF%D9%86-100-%D8%B5%D9%81%D8%AD%D9%87-%DA%86%D9%82%D8%AF%D8%B1-%D8%B7%D9%88%D9%84-%D9%85%DB%8C%DA%A9%D8%B4%D8%AF%D8%9F/
- **Biology, hours per chapter (تجربی)** (fetched): https://avaye-alborz.ir/?p=45720 . For an average-speed student using the textbook plus one helper book: initial study 4–20 h per chapter and tests 3–15 h per chapter. Light chapters run 7–11 h in total, heavy ones 22–35 h. Summing the mid-points gives ≈235 h of initial study + ≈180 h of tests for all 24 chapters of biology 10–12. Weak students should add 20–30 %. Phase split: initial study 40–50 %, tests 30–40 %, spaced review 10–20 %. *Caveat: this reads like a content-farm article, so weight it low.* books.json holds no تجربی/ریاضی books, so I could not turn these hours into minutes per page.

### 2b. Weekly and daily hours per subject
- **ketabonline** (excerpt): humanities hours per week: فنون 12, ریاضی 10, عربی 5, تاریخ/جغرافیا/فلسفه/جامعه each 5, اقتصاد/روان 1–2. https://ketabonline.ir/mag/روزی-چند-ساعت-باید-برای-کنکور-درس-بخوانیم (the URL now returns 404, so excerpt only)
- **heyvagroup, humanities** (excerpt): 5 h/week each for history, geography and sociology. https://www.heyvagroup.com/shownews/11584/
- **heyvagroup, تجربی** (excerpt): minimum to maximum hours per day: math 1–3, chemistry 1.5–3, physics 1–3, biology 2–4, geology 0.5–1.5. https://www.heyvagroup.com/shownews/11557/
- **rabin** (excerpt): 1.5–3 h per subject per sitting in the Konkur year. https://rabinedu.com/planning/

### 2c. Daily study hours
- **Darsema survey of 860 people** (740 top ranks 1398–1404 + 120 twelfth-graders) (fetched): real average **6.5–7 h/day** over the year, rising to about **8.5 h/day** in the last three months. https://darsema.com/study-planning/best-konkur-curriculum-model/
- Top ranks report 10–13 h/day. Examples: Kanoon 1403 rank 1 تجربی ~13 h (excerpt, https://www.kanoon.ir/Article/340120); 1405 rank 2 تجربی 10–11 h; rank 7 ریاضی 6–7 h on school days and 10–12 h on free days (excerpt, https://konkur.in/126382).
- Generic ranges: 6–8 h (ketabonline excerpt); 5–8 h on school days and 8–10 h on holidays (https://medicalstus.ir/blog/plan-of-tajrobi, excerpt); 5–6 h for school-goers 6–12 months out (blitz, excerpt).
- Busy or employed students: 2–4 h (سرباز) and 4–6 h (شاغل). These are already in data/standards.json, sources vazifeh and alef.

### 2d. How many passes (دور) students finish
- **safiraflak**: 3–5 passes. Pass 1 is deep learning, later passes are quick review. https://safiraflak.ir/?p=42829 (already the standards.json source)
- **Humanities rank 1 (1393)**: history 4 passes, other subjects 5–8 (excerpt). https://www.iranmodares.com/article-index.php?ID=6966
- **Dourkhiz, sociology**: high scorers report 6–8 passes (excerpt).
- **Student reality check** (forum excerpt): even starting in summer at 10–11 h/day, "at most 2 or 3 passes". https://forum.konkur.in/thread6021.html
- **Timing**: under the new نهایی-weighted calendar, learning runs until ~18 اسفند and the review period is under two months (Maz «دوپینگ» PDF, excerpt, https://konkoor.co/wp-content/uploads/2025/06/…دوپینگ-ماز… ). So pass 1 typically ends around Esfand–Nowruz.
- **Later passes are faster**: one worked example shows pass 1 at 75 p/day, then 150 p/day (×0.5), then a hard-parts-only pass (excerpt, https://virgool.io/@ieltsselfstudycampaign/…). No source gives a number for pass 4 or 5.

### 2e. Test time
- **Kanoon «پیمانه»** (excerpt, page redirected): a 20-question module = **30′ + 30′ analysis** for specialized subjects, i.e. **3′ per test all-in**. https://www.kanoon.ir/Article/209250
- **harfeakhar** (fetched earlier, in standards.json): give training tests 3–4× the exam pace; solve + analysis at most 5–6′ per test.

---

## 3. Proposed pass-1 reading minutes per page × real pages (books.json)

These are textbook reading minutes for the sample «از صفر» profile, excluding tests, analysis and videos (the engine counts those separately). Pages are `content_pages` from books.json, summed per subject. "Examinable" pages subtract sections flagged `must_read:false` / `must_read_konkur:false` and are shown for reference only. The proposal is priced on all content pages, as the engine does.

How the rates were derived: start from the Dourkhiz average-student net rates (§2a), then multiply by ~2–2.5 for «از صفر». That factor is the very_weak/medium ratio in standards.json (11/6 ≈ 1.8) plus avaye-alborz's +20–30 % for a weak base. Then cross-check against Nazemi's beginner ≈15′/p all-in and the top-student 10–12′/p all-in. Math, Arabic and فنون have no page-level Persian source. For those I took the standards.json "medium" value (13 / 11 / 9) plus a modest «از صفر» uplift, because the engine adds separate video time for teaching (math 4,450′, Arabic 3,600′, ادبیات 890′).

| subject | real pages (books.json) | examinable pages | engine pages | engine ′/p | engine pass-1 reading | **proposed ′/p (range)** | **proposed pass-1 reading** | range | proposed ÷ engine |
|---|---|---|---|---|---|---|---|---|---|
| math (riazi 10–12) | 273 | 259 | 265 | 24.5 | 6,491′ (108 h) | **14** (10–18) | 3,822′ (**64 h**) | 46–82 h | 0.59 |
| economy (eqtesad 10) | 156 | 111 | 134 | 16.1 | 2,157′ (36 h) | **6** (4–8) | 936′ (**16 h**) | 10–21 h | 0.43 |
| literature (fonoon 10–12) | 292 | 292 | 292 | 19.1 | 5,567′ (93 h) | **13** (10–16) | 3,796′ (**63 h**) | 49–78 h | 0.68 |
| arabic (arabi 10–12) | 302 | 297 | 298 | 19.9 | 5,922′ (99 h) | **12** (9–15) | 3,624′ (**60 h**) | 45–76 h | 0.61 |
| history (tarikh 10–12) | 493 | 169* | 436 | 12.6 | 5,503′ (92 h) | **6** (4.5–8) | 2,958′ (**49 h**) | 37–66 h | 0.54 |
| geography (joghrafi 10–12) | 374 | 347 | 369 | 8.4 | 3,116′ (52 h) | **4.5** (3.5–6) | 1,683′ (**28 h**) | 22–37 h | 0.54 |
| sociology (jameeh 10–12) | 380 | 380 | 380 | 12.7 | 4,820′ (80 h) | **6** (4.5–8) | 2,280′ (**38 h**) | 28–51 h | 0.47 |
| philosophy + logic (mantegh 10, falsafe 11–12) | 298 | 266 | 293 | 24.3 | 7,134′ (119 h) | **9.5** (7–12; logic ~10, philosophy ~9) | 2,831′ (**47 h**) | 35–60 h | 0.40 |
| psychology (ravan 11) | 199 | 194 | 198 | 12.6 | 2,505′ (42 h) | **5** (4–7) | 995′ (**17 h**) | 13–23 h | 0.40 |
| **9 Konkur subjects** | **2,767** | | 2,665 | 16.2 avg | **43,215′ (720 h)** | 8.3 avg | **22,925′ (382 h)** | 285–493 h | **0.53** |
| hoosh_moallemi + talim_tarbiat (no pages; flat) | – | – | – | – | 560′ | unchanged | 560′ | | |
| **Konkur total** | | | | | **43,775′ (730 h)** | | **23,485′ (391 h)** | | 0.54 |
| engine's stated pass-1 reading need | | | | | **46,544′ (776 h)** | | ~26,250′ (~438 h) if the extra ~2,769′ is kept | | ~0.56 |

\* History: books.json flags 324 of 493 pages as non-examinable («بیشتر بدانیم», «بررسی شواهد و مدارک», maps and tables are not asked as recall). Most of those pages are still read once, so the proposal prices all 493. Pricing only the 169 examinable pages would cut history to ~17 h. That is a separate question: whether pass 1 should skim those sections.

Note on 46,544′: the textbook reading column for Konkur subjects in v9_pass_budget.md adds up to 43,775′ (the "۷۲۹ ساعت و ۳۵ دقیقه" line). The remaining ~2,769′ in the 46,544′ figure comes from other pass-1 reading items (helper or foundation reading). I inferred this and did not trace it in code. Videos (10,360′ across all subjects) and tests/analysis are outside both figures.

Final-exam (نهایی) subjects are not part of the 46,544′ and are not re-priced here. For reference: farsi 406 p, dini 544 p (151 non-examinable), english 283, negaresh 203, salamat 183. The engine's dini 7.4′/p is *below* Nazemi's beginner 15′/p all-in, so it does not look inflated.

### Sanity checks (derived)
1. **Weekly-norm check.** At 5 h/week for a coefficient-5 subject (ketabonline/heyva), history in the proposal costs ≈49 h reading + ≈53 h for 1,065 tests at 3′ ≈ 100 h. That is ~20 weeks, which fits the usual "pass 1 by Esfand" window (~24 weeks from Mehr). The engine's history pass 1 is 163 h (9,763′), or ~33 weeks at the same norm. It cannot fit even in a full school year.
2. **Top-down check.** A typical student does 6.5–7 h/day (Darsema). From Mehr to Esfand (~165 days) that is ~1,100 h in total, and pass 1 is roughly half of it (~550 h including tests). The engine's sample pass-1 total is 1,379 h, which is 2.5×. With the proposed reading (391 h) and test time (~3.5′ × 6,045 tests ≈ 353 h), it comes to ~890 h including 149 h of video. That is still heavy, but plausible for an «از صفر» student over 8 months.
3. **Effect on the 360′/day row (inferred, needs a rerun).** The engine placed 23,999′ of pass-1 reading before the Konkur at 360′/day. The proposed need is 23,485′, so on the same placement pass-1 reading would be roughly complete, instead of showing 53 %.

---

## 4. The other constants

- **0.70 pass-capacity share.** Sources put spaced review at 10–20 % of a topic's time (avaye-alborz), 15–20′ of review before each new topic (Darsema) and 20–30′ at the end of the day (bahareman, in standards.json). The engine measures spaced reviews at ≈18 % of placed minutes at 480′. Weekly reviews, mocks, drills and catch-up have to fit in the remaining 30 %, so 0.70 is reasonable. The sources would allow 0.75. It is not an inflator of need, so changing it is low priority.
- **0.8′/page floor.** Plain reading is ≈1.5′/p (40 p/h). A later pass at 0.8′ is about 75 p/h, which is skimming. It only binds when mpp × factor < 0.8 (for example geography at 3.5′ × 0.2 = 0.7). Keep it.
- **0.22 / 0.20 (pass 4 / ≥5).** No source gives a number. The only quantified source is pass 2 ≈ 0.5 (virgool example), matching standards.json. Passes 3–5 are described as "quick" or «تورق», and standards.json has «تورق» at 0.1. 0.22/0.20 is plausible; 0.15/0.10 would also be defensible. Keep it, and mark it as an ASSUMPTION with this note.
- **Test time (not in the brief, but inflated).** The engine uses 2.0–2.5′ solve + an equal amount of analysis for humanities (4–5′ per test) and 3.75 + 3.75′ for math. Kanoon's «پیمانه» rule is 3′ per test all-in, and harfeakhar's ceiling is 5–6′. Proposal: memorization subjects 2′ solve + 1.5′ analysis, math 3′ + 2′.

## 5. Gaps
- I found no published table of minutes per page for each subject. The rates in §3 are derived from unit-level plans (Dourkhiz), one consultant example (Nazemi) and one student report. I could not open the Kanoon «زمان پیشنهادی» booklets (PDFs), and kanoon.ir article 209250 redirected.
- books.json covers humanities books only, so there are no page totals for تجربی/ریاضی. For those, the only per-chapter number is avaye-alborz biology (low weight).
- forum.konkur.in pages were behind a bot check, so those items are search excerpts only.
