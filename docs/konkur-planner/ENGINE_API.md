# Konkur engine v5 — public API (for app-v5)

> **v5 status: DONE with listed gaps** (engine agent, 2026-11-30). New/changed sections are **§16–§30** (v5) — read them first.
> Flag `/workspace/konkur/engine_v5_done.flag`. Tests: **62 green** with the fast compiler (`/workspace/work/kc2.sh`):
> V5Test 2 + V5FeaturesTest 12 (new, the user's real default: ramp + allocation + parallel grades), and the 48 legacy tests
> (PlannerV2Test 16, V3Test 13, FlexibilityTest 7, DataAndAnalyticsTest 6, JalaliTest 6), which now run with
> `PlanSettings(rampUp = false, weeklyAllocation = false, parallelGrades = false)` = the v3 code path, kept intact.
>
> v5 in one line: the user's week 1 is **≈ 7 hours** (school days 60′, Sat 40′, Wed 50′, Thu 90′, Fri 60′; 20–30′ blocks with
> 10′ breaks) and grows only after green weeks, to ≈ 22.5 h/week by week 14; every title carries subject + grade + lesson;
> grades 10/11/12 run as parallel streams under prereqs; overrun / unfinished / pause reflow; time progress; test detail;
> backlog alerts; reports; advisor report; ترمیم dates and تشریحی schedule; passes per subject.

# (v3 header kept below)

> **v3 status: DONE** (engine agent, 2026-11-29). Sections marked **[v3]** are new/changed (§9–§15). Flag:
> `/workspace/konkur/engine_v3_done.flag`. Tests: 48 green (V3Test 13, PlannerV2Test 16, FlexibilityTest 7,
> DataAndAnalyticsTest 6, JalaliTest 6).
>
> v3 summary: قلم‌چی alignment and institute mocks removed (fields kept as ignored no-ops for source compatibility);
> no discouraging text anywhere (priority plan + positive messages); consolidation session pattern; «تکلیف شب»;
> daily تشریحی; ترمیم معدل passes before خرداد ۱۴۰۶; day modes (از اول روز / از الان / any start minute) ×
> layout modes (خودکار / دستی / منعطف) + «نجات روز»; سرباز معلم weekly routine with dead-time micro tasks;
> time-of-day placement; no teacher/course names; shortTitle/shortDetail/fullDetail; book guide + page progress.


Module `:engine` (`/workspace/konkur/app/engine`), package `ir.konkur.engine`. Pure Kotlin/JVM, no Android deps,
deterministic (same input → same plan). Every user-facing string the engine produces is Persian with Persian digits
(through `Fa`), except English-lesson content (`Fa.text` keeps Latin digits inside Latin runs).

Build/test: `./build.sh ":engine:test"` (Gradle, ~1 min) or the fast path `/workspace/konkur/kc.sh all` (kotlinc + JUnit, same compiler 1.9.24).
Tests: see status line at the top. SmokeTest is a manual dump (env PRESET/DAYS/FROM).

---------------------------------------------------------------------------------------------------------------------

## 1. Loading data

```kotlin
val data: StudyData = StudyDataLoader.load(
    booksJson, examJson, holidaysJson, methodologyJson,
    exclusionsJson = ..., standardsJson = ..., strategyJson = ...   // all three optional, all tolerant
)
```
* `data.books[i].lessons[j].konkurPages / nahaeiPages` — exact page lists to read for each exam (section
  `must_read_konkur` / `must_read_nahaei`, lesson `excluded`, exclusions.json pages applied). `lesson.pagesFor(Scope)`,
  `lesson.skippedSections(scope)` (sections not to read, with notes), `lesson.pdfOffset`, `lesson.syllabusWeek`,
  `lesson.kanoonTargetDay`, `book.priorityV3`, `book.bookNotesKonkur/Nahaei` (whole-book exclusion notes).
* `data.standards: Standards` (standards.json v2): `block(level)` → `BlockRule(block 40..90, brk 10..15, longEvery 2..3, longBreak 20..30)`,
  `mpp(subjectId, bookId, level)` minutes/page, `pacingMinutes(subjectId)`, `reviewIntervals` (0,1,3,7,14,30,60) …
* `data.strategy: Strategy` (strategy.json v3, optional): `weeks` (39 قلم‌چی-aligned weeks), `phases`,
  `institutes["kanoon"|"maz"|"kheilisabz"]` exam calendars, `testShareByPhase`, `videos` (suggested free courses),
  `chains` (weak-student lesson order), `practices` (top-rank practices: title/rule/nSources — show them as tips),
  `dailyOrderRules`, `assessment` (see §6).

## 2. Inputs

`UserProfile` (Profile.kt; all `@Serializable`). Important fields:
* `levels: Map<subjectId, Level>` — `Level.ZERO («از صفر»)`, `VERY_WEAK`, `WEAK`, `MEDIUM`, `GOOD`, `EXCELLENT`.
  Subject ids: `literature, math, arabic, history, geography, sociology, philosophy_logic, economy, psychology,
  farsi, dini, english` (+ `hoosh_moallemi`, `talim_tarbiat` for فرهنگیان).
* `zeroTopics` (`"aroz"` = عروض و قافیه from zero), `weakLessons` (`"riazi10:3"` from the placement test).
* `role`, `target (KONKUR | FARHANGIAN | BOTH)`, `gpaImprovement` (ترمیم معدل: adds grade-11 نهایی books).
* `week: List<DaySchedule>` (Iranian index 1=شنبه..7=جمعه): `busy`, `isOff`, `studyMinutes` (net study minutes),
  `windows` (allowed study windows). Presets: `UserProfile.applyPreset(base, Preset.SOLDIER_TEACHER)` (duty 07–14,
  lunch 14:15–15:30, study from 15:45), `STUDENT`, `UNIVERSITY`, `EMPLOYED`, `GRADUATE`.
* `wakeMinute, sleepMinute, lunch, dinner, holidayStudyMinutes, subjectsPerDay (3..4), blockMinutesBySubject,
  sessionMinutes, breakMinutes, longBreakMinutes, weeklyReviewDay (7=Friday), examStartMinute (480), ownedBooks, videos`.
  `videos: List<VideoItem(id,title,subjectId,bookId,lessonN,minutes,url)>` = the student's real course; overrides footage.

`PlanSettings`:
* `reviewIntervals = [0,1,3,7,14,30,60]` (0 = same night), `passesTarget = 4`, `konkurDateOverrideJalali`
  (default from exam.json = 1406/05/30), `mainPassesEndJalali = "1406/04/11"` (all passes done by the conservative date),
* `alignInstitute = true` («هماهنگ با آزمون‌های قلم‌چی»), `mockInstitute: String?` (`"kanoon"` → its exams on their dates),
* `includeNahaei: Boolean?` (null = student or ترمیم معدل), `finalExamDates: Map<bookId, "1406/03/05">` (day before = «شب امتحان»),
* `testShare = 0.0` (0 = by phase), `weeklyReview`, `monthlyReview`, `weeklyMockExam`, `sameDayReview`, `dailyDrills`,
  `videosRequired`, `foundation`, `miniTestSize`, `testAdjust: Map<subjectId, Double>`, `minBlockMinutes = 40`.

`PlanInput(profile, settings, startDay, startMinute = 0, progress, overrides, excludedSubjects, testResults, usedToday,
previous = emptyList(), planStartDay = null, horizonDays = null)`
* `overrides: Map<epochDay, DayOverride(deltaMinutes, cancelled, totalMinutes, windows, dayOff)>` — "امروز فقط ۱ ساعت دارم",
  custom hours for any day, cancel a day.
* `previous`: the plan before re-planning → unfinished portions that were due earlier become `compensation = true` («جبرانی»).
* `horizonDays`: trims the returned blocks (simulation still runs to the Konkur, so stats stay right).

## 3. Planning

```kotlin
val planner = Planner(data)
val r: PlanResult = planner.plan(input)          // ~0.3–1 s for the whole year on a phone-class CPU (JVM test: <1 s)
planner.dayInfo(day, input): DayInfo(budget, windows, holiday, off, phase)   // calendar cells
planner.phaseOf(day, settings), planner.phases(settings), planner.konkurDay(settings), planner.activeSubjects(profile)
```
`PlanResult`: `blocks: List<PlannedBlock>` (sorted), `day(epochDay)`, `catalog: List<ItemInfo>`, `unscheduled`,
`warnings` (Persian), `stats: PlanStats(passesPlanned, passFactorScale, unscheduledMinutes, plannedMinutes, pass1EndDay, mainEndDay…)`,
`subjectStatus: List<SubjectStatus>` (total/done/expected/behind minutes, percent, currentPass, projectedFinishDay),
`tips` (phase tips), `priorities` (subjectId → score), `konkurDay`, `activeSubjects`.

`PlannedBlock(epochDay, start, end (minute of day), subjectId?, title, portions, breakAfter, phaseId, pass, kind, id, longBreak, note, compensation)`.
`breakAfter` is the real gap to the next block in the same window (10–15 short, 20–30 long; 0 = a test block continues
directly into its «تحلیل تست‌ها» block). Show breaks from it; never invent a 3-minute break.

`Portion` (one task inside a block) — show `title` + `detail`; structured fields for UI/widgets:
* reading: `bookId, lessonN, pages (exact list), pageFrom/pageTo, pdfFrom/pdfTo, lessonPages, scope (KONKUR|NAHAEI)`;
  detail e.g. «صفحهٔ ۱ تا ۸ (PDF ۱۳ تا ۲۰) — متن درس، خودارزیابی — ۸ صفحه، حدود ۲۰ دقیقه برای هر صفحه. نخوان (کنکور): «خوب است بدانیم» ص ۱۸»
* tests: `tests` (exact count), `perTest` (minutes), `qFrom/qTo` + `bookletId` for past-Konkur slices
  («۱۰ تست کنکور نوبت دوم ۱۴۰۳ (تیر)، سؤال ۸۱ تا ۹۰ (عربی تخصصی) — با زمان‌سنج…»). Only 1402+ booklets get numbers.
* analysis: `kind = ANALYSIS`, `analysisOf` (test item), `resized = true` when sized from the logged result.
* video: `videoFrom/videoTo` (minutes of the video itself); wall time = footage × watch factor (ZERO 2.0 … EXCELLENT 1.2).
* review: `reviewInterval` (0 same night, 1, 3, 7, 14, 30, 60), `dueDay` (original due day; `compensation` if late).
* `kind: TaskKind` — READ_TEXTBOOK, VIDEO, PREREQ (پیش‌نیاز), TEST_TALIFI, TEST_KONKUR, ANALYSIS, REVIEW, WEEKLY_REVIEW,
  MONTHLY_REVIEW, MINI_TEST (آزمونک هفتگی), MOCK_EXAM (آزمون جامع: two blocks 85′ + 75′ at 08:00), INSTITUTE_EXAM,
  ERROR_NOTEBOOK (دفتر خطا), DRILL (عروض / لغت عربی / لغت انگلیسی, 15′), TASHRIHI, FINAL_PREP, SKIM (تورق سریع).
  Helpers: `isTest`, `isPractice`, `isShortKind`, `isReview`, `isMainStudy`, `fa`.

### Planning rules implemented (summary)
* Priority = coefficient × Konkur question share × lesson difficulty × √pages × weakness (`priorities`); weekly coverage:
  any subject untouched for 5 days is forced in; 3–4 subjects/day (busy day 2, ≤90′ day 1); heavy/skill subjects first;
  تاریخ/جغرافیا and جامعه/روان not back to back.
* Pass 1: foundation units for ZERO/VERY_WEAK (math 7–9, Arabic 7–9, English Prospect 1–3, عروض پایه) → per lesson:
  video (math, Arabic, English-نهایی mandatory; others if ZERO or user video) → reading (exact pages) → تألیفی tests sized so
  tests + analysis ≈ 50% of the lesson → analysis block. Weak students in math/Arabic follow strategy `chains`.
* `alignInstitute`: lesson order follows the قلم‌چی weekly syllabus; the overloaded first three catch-up weeks are moved
  into the دی weeks by level (ZERO/VW → weeks 4/6/8, WEAK → 3/5/7, MEDIUM → 2/3/5); deadlines stretched ×1.5/1.35/1.15
  for ZERO/VW/WEAK. Inside a book, lessons keep their numeric order.
* Passes 2..4 (× 0.5 / 0.3 / 0.22 of pass-1 time, compressed to 0.85–0.6 when time is short): more تألیفی + past-Konkur
  slices; last pass: timed full subject sections. All passes target `mainPassesEndJalali` (1406/04/11). After that:
  weekly full mocks + timed practice; last 30 days mocks at exam hour on days −28,−24,−21,−17,−14,−10,−7; last 14 days تورق;
  last 2 days no new material.
* Test share: 50–70% of study time before نوروز, 60–70% in نوروز, 80–90% after (for subjects whose first pass is done),
  30–50% in the نهایی window; extra timed/mixed practice blocks are added when a subject falls below.
* Reviews exactly on completion day + interval (same-night block at the end of the day); a review that cannot be placed
  moves to the next day and an older overdue review of the same lesson is superseded by the newer one.
  Friday: weekly review + دفتر خطا + آزمونک (+ analysis); the last Friday of a Jalali month: monthly review.
* Blocks: reading/test 40–90′ (level standard: ZERO/VW 45, WEAK 50, MEDIUM 60, GOOD 75, EXCELLENT 90; videos +15),
  reviews 15–30′, drills 15′, analysis ≥10′. Mock booklets 85′/75′.
* If even pass 1 does not fit, the lowest value-per-hour lessons are moved to the end as «اختیاری» and a warning says
  how many hours/day 3 passes would need.

## 4. Status logging and re-planning (minute-level drift)

```kotlin
val up: StatusUpdate = Replanner.apply(progress, testResults, portion, TaskStatus.PARTIAL, today,
        percent = 60 /* or */, pagesRead = 3, testsDone = 8, result = TestResult(correct, wrong, blank), actualMinutes = 35,
        blockId = block.id, actualStart = 16 * 60 + 12)
// up.progress, up.testResults → store; up.log: StudyLog → store (analytics)
val (u2, logs) = Replanner.applyBlock(progress, testResults, block, TaskStatus.DONE, today)   // quick mode: one tap
val next = planner.plan(Replanner.replanInput(baseInput, today, nowMinute, allLogs, previous = currentBlocks,
        progress = up.progress, testResults = up.testResults))
```
`TaskStatus`: DONE «کامل خواندم», PARTIAL «ناقص خواندم» (percent or pages or tests), NOT_DONE «نخواندم», TESTED «تست زدم»
(optional counts), NOT_TESTED «تست نزدم». `TaskStatus.choicesFor(kind)` gives the buttons for a portion.

Call `plan()` again (a) after every status, (b) when a block starts late or the student stops early (startMinute = now),
(c) on skip, (d) when the day's hours change (`overrides`). The rest of today is re-laid from `nowMinute` with
`budget − usedToday`; unfinished work goes to the next free slot/day and the per-subject deadline curves make the next
days compensate. The app keeps the past part of today (blocks that ended before now) from the old plan and replaces the
rest with `next.day(today)`. Reading progress is a prefix: PARTIAL with `pagesRead = k` makes the next portion start at page k+1.
A logged `TestResult` resizes that test's analysis: (wrong + blank) × 3′ × pace + correct × 0.4′.

## 5. Analytics

```kotlin
Analytics.day(day, blocks, logs); Analytics.week(anyDayOfWeek, blocks, logs, today); Analytics.month(1405, 10, blocks, logs, today)
Analytics.period(from, to, blocks, logs, today): PeriodStats
Analytics.streak(blocks, logs, today): Int
Analytics.warnings(blocks, logs, today, result.subjectStatus, titles): List<PerfWarning(level INFO|WARN|ALERT, subjectId?, message)>
```
`PeriodStats`: planned/done minutes, completion, pages planned/done, tests planned/done, correct/wrong/blank, accuracy,
`bySubject: List<SubjectStats>` (accuracy, `konkurPercent` with negative marking), `daily: List<DayPoint>` (chart series),
`lateStarts`, `averageDelayMinutes`, `reviewsPlanned/Done`. Behind-schedule per subject: `PlanResult.subjectStatus`.
Warnings (Persian): low completion, low accuracy (<40%/55%), many blanks, subject untouched, reviews skipped, late starts,
behind schedule, 3 days without logging.

## 6. Placement questionnaire (strategy.json "assessment")

```kotlin
val spec: AssessmentSpec = Assessment.spec(data)            // strategy.json if present, else built-in self-report version
spec.globalItems          // SelfReportItem(id, text, type "number"|"choice", min, max, choices, scores, optional, map)
spec.perSubjectItems      // asked for every subject in Assessment.selfReportSubjects(data, spec)
spec.subjects             // AssessmentSubject(key: math|arabic|logic|aruz|literature|english, title, konkurSubject, books, questions)
   .questions             // DiagnosticQuestion(id, stem, options, answerIndex, skill, bookId, lessonN, isPrerequisite, difficulty, explanation, seconds)
Assessment.selfReportSubjects(data, spec)   // + history, geography, sociology, psychology, economy, farsi, dini (self-report only)
val res = Assessment.evaluate(data, AssessmentAnswers(global = mapOf("g_hours_school" to "4"),
        selfReport = mapOf("math" to mapOf("sr_coverage" to "0", "sr_grade" to "12")),   // choice index as text, numbers as text
        diagnostic = mapOf("m1" to 0, "m2" to -1 /* نمی‌دانم */)))
val profile2 = Assessment.apply(profile, res)   // levels, zeroTopics ("aroz"), weakLessons, daily minutes, target (فرهنگیان → BOTH)
Assessment.instituteOf(res.mockChoice)          // → settings.mockInstitute
```
Scoring: combined = 0.7 × weighted diagnostic % + 0.3 × self-report %; levels from strategy thresholds; ≥2 wrong
prerequisite questions → at most WEAK + foundation; combined < 15 (or almost all prerequisites wrong) → ZERO;
literature = 0.4 aruz + 0.6 literature; `res.summary` gives Persian lines per subject. Show `explanation` after answering.

## 7. Formatting (`Fa`)
`Fa.digits`, `Fa.text` (Persian digits except Latin runs), `Fa.clock`, `Fa.clockIso`, `Fa.range(start, end)` («۲۱:۲۷ تا ۲۱:۴۷» wrapped
in LTR isolates for RTL text), `Fa.duration`, `Fa.durationShort`, `Fa.date`, `Fa.dateWithWeekday`, `Fa.numericDate`, `Fa.percent`, `Fa.weekday`.

## 8. Known limits
* Subject question ranges inside 1402+ booklets are derived from the booklet order (ریاضی ۱–۲۰، ادبیات ۲۱–۵۰، …) — not from the PDFs.
* Per-subject نهایی exam days for 1406 are not published; use `finalExamDates` when they are.
* Foundation (grades 7–9) units name topics/chapters of the official books, not page numbers.
* Video lengths are estimates from strategy.json course data unless the student enters `profile.videos`.
* Reading progress is treated as a prefix of the lesson's pages.
* Past capacity for behind-schedule maths is estimated from the weekly template (overrides of past days are not stored in the engine).


---------------------------------------------------------------------------------------------------------------------

## 9. [v3] New/changed model fields (app must adopt)

* `TaskKind` gained **`HOMEWORK`** («تکلیف شب», last block of the day, 12–25′, no book) and **`MICRO`** («کار سبک»,
  dead-time tasks, `PlannedBlock.optional = true`). **Every `when (kind)` in the app must handle both.**
  Both are `isShortKind`. MICRO blocks are never counted as planned/missed; never notify them as "missed".
* `PlannedBlock`: `optional`, `shortTitle` (≤ 28 chars), `shortDetail` (≤ 40), `fullDetail`, `weight` ("heavy"|"medium"|"light").
  `Portion`: `shortTitle`, `shortDetail`, `fullDetail`, `session` ("review_prev" | "tests_prev" | "new" | null), `lessons`.
  None of the short/full texts has parentheses, teacher names or course names. Use `shortTitle` in lists, widgets,
  notification titles; `fullDetail` only on the detail screen.
* `DayOverride`: `dayType`, `school` (check-in), `budgetLevel` (FLOOR/TARGET/CEILING), `endAt`.
* `PlanSettings` v3: `nightlyHomework`, `dailyTashrihi`, `consolidation`, `deadTimeTasks`, `farhangianPractice` (all default true),
  `nahaeiStartJalali/EndJalali`. `alignInstitute` / `mockInstitute` are **ignored** (kept so old settings load).
* `PlanResult.priorityPlan: List<SubjectPriority>` (score per hour, tier high/mid/fast, positive `line`), `messages` (positive lines).
  `warnings` are positive too in v3 (same content as `messages`).
* `UserProfile.sarbaz: SarbazSettings` (teachStart 07:00, teachEnd 14:00, wedTeachEnd 12:00, schoolDays 1..5, wakeSchool/Commute/Home,
  rideWaitMax 120, stayAtSchool, lunch/dinner/nap minutes, `targetMinutes[dayKind]`, holidayTarget 600, holidayCeiling 720,
  homeCeiling 600, fridayBuffer, deadTimeTasks). `profile.sarbazActive` = role SOLDIER_TEACHER && sarbaz.enabled.
  `UserProfile.sarbazDefaults(base)` = the user's preset (BOTH + ترمیم معدل).

## 10. [v3] Day types and routine (سرباز معلم week)

```kotlin
planner.dayTypeFor(day, input): DayType     // TRAVEL_TO_SCHOOL, SCHOOL, SCHOOL_THEN_HOME, HOME, HOME_REVIEW, HOLIDAY_FULL, BUSY, OFF
planner.routine(day, input): DayRoutine     // items (wake, micro, teaching, cook_lunch, nap, study, dinner, commute, sleep), studyWindows,
                                            // deadWindows, floor/target/ceiling minutes, holiday, buffer (Friday catch-up)
```
Normal week: شنبه TRAVEL_TO_SCHOOL (wake 05:00, ride wait = MICRO tasks, study after 15:30), یکشنبه–سه‌شنبه SCHOOL
(teach 07–14, cook+lunch 14–15, nap, study 15:30–18:30 and 19:15–21:30), چهارشنبه SCHOOL_THEN_HOME (teach till 12:00,
ride home = dead time, study from 15:30), پنجشنبه HOME (full day, 8 h+), جمعه HOME_REVIEW (weekly review, دفتر خطا,
آزمونک, catch-up buffer). Weekday holidays → HOLIDAY_FULL (target 10 h, ceiling 12 h, long breaks, meals, nap).
Templates come from strategy_v4.json `day_kinds` (built-in defaults identical). Check-ins can switch a day (below).

## 11. [v3] Day start × layout modes, rescue

```kotlin
val dp = DayPlanner(planner, data)
val l: DayLayout = dp.layout(baseInput, currentResult, logs, DayRequest(
    day = today, start = DayStart.FROM_NOW /* FROM_DAY_START | AT_TIME */, nowMinute = now, startAt = 16*60+27, endAt = 23*60+30,
    mode = LayoutMode.AUTO /* FLEXIBLE | MANUAL */, manual = listOf(ManualItem(blockId = "...", minutes = 50), ManualItem(subjectId = "economy", minutes = 30)),
    done = setOf(/* ids of today's blocks already done */)))
// l.blocks (today, sorted; done blocks kept), l.pushed (moved to later days — never deleted), l.messages (positive, one line each),
// l.result (AUTO: the whole new plan, store it; FLEXIBLE/MANUAL: null), l.nextInput (re-plan the following days with it),
// l.todayOverride (store in overrides so later re-plans keep today), l.startMinute / endMinute / plannedMinutes
val r: DayLayout = dp.rescue(baseInput, currentResult, logs, today, nowMinute, lostMinutes = 60, endAt = null)   // «نجات روز»
```
* FROM_NOW starts exactly at `nowMinute` (no rounding); AT_TIME at any minute, incl. late night (a window opens there,
  up to `endAt` or 2 h). FROM_DAY_START re-plans the whole day.
* AUTO: full re-plan from the start minute. FLEXIBLE: keeps today's blocks and order, compresses up to 15% / stretches
  up to 15%, then pushes the least valuable (reviews/تکلیف/analysis/تشریحی are kept first). MANUAL: the student's order
  and minutes; unlisted blocks of today go to `pushed`.
* rescue: keeps due reviews, تکلیف شب, تشریحی and priority lessons; floor = `strategy_v4.minimum_viable_day` (45′) counts as a
  successful day.

## 12. [v3] Check-ins and summaries

```kotlin
CheckIn.questionsFor(planner, day, input, label = "فردا"): List<CheckInQuestion(id "school"|"hours", text, choices, defaultIndex)>
val overrides2 = CheckIn.apply(planner, day, input, mapOf("school" to 1 /* نه */, "hours" to 2 /* زیاد */))
DaySummary.tomorrow(planner, result, input, today, data)   // two lines ≤ 45 chars, e.g. «فردا روز مدرسه · ۴ ساعت» / «اقتصاد، عربی و تشریحی · ۳۵ تست»
DaySummary.today(...); DaySummary.totals(planner, result, input, day): DayTotals
```
Unanswered check-ins = defaults (nothing changes). "no school" turns the day into a home/holiday day with more time.

## 13. [v3] Texts: Presenter and Tone

`Presenter.decorate(block, data)` (already applied to every returned block), `Presenter.notice(block, "start"|"end")` →
`Notice(title ≤ 34, body one line)`, `Presenter.subjectShort(id)`. `Tone.isEncouraging(s)`, `Tone.bannedIn(s)`,
`Tone.clean(s)` (drops parentheses), `Tone.shorten(s, max)`. Banned phrases = strategy_v4 `banned_phrases` + built-ins
(«نمی‌رسی», «عقب افتادی», «وقت کم است», «شکست», …). No teacher/course/institute names anywhere.

## 14. [v3] Plan content

* **Consolidation sessions**: a subject session starts with active-recall review (`session = "review_prev"`) and tests
  (`"tests_prev"`) of the previous lessons, then the new lesson.
* **تکلیف شب** (HOMEWORK) on most study days: per lesson studied today (or, on video/test-only days, the most recent ones)
  5 questions from memory + 5-line summary, plus 3 wrong tests again. On some full home days it is dropped when the last
  window is full (≈65% of days in the 60-day test; known limit).
* **Daily تشریحی** (TASHRIHI) for نهایی books (ترمیم معدل) on ≈85% of days, evening slot.
* Farhangian practice (هوش معلمی / تعلیم و تربیت) on home days with the research ramp.
* MICRO dead-time tasks (لایتنر، کارت تعریف، دفتر خطا …) in mornings and ride waits; optional.

## 15. [v3] Book guide and page progress

`Guide.book(data, bookId, scope?)`/`Guide.books(data)` → `BookGuide(lessons: LessonGuide(mustRead, skip, notes, konkurPages, nahaeiPages…), chapUrl, pdfUrl)`.
`Guide.progress(data, planner, profile, progress, pass = 1)` → `List<SubjectPages(books: BookPages(lessons: LessonPages(pages, read, left, percent, passesDone)))>`.


---------------------------------------------------------------------------------------------------------------------

## 16. [v5] Data files (load them all; every one is optional and tolerant)

```kotlin
StudyDataLoader.load(books, exam, holidays, methodology, exclusions, standards, strategy, strategyV4, strategyV5,
    levelsJson = assets("levels.json"), prereqsJson = assets("prereqs.json"),
    rampupJson = assets("rampup.json"), prereqsAuditJson = assets("prereqs_audit.json"))
val retake = RetakeRules.parse(assets("retake_rules.json"))
val feedback = FeedbackPicker.parse(assets("feedback_lines.json"))
```
* `data.ramp: RampTables` — **daily minutes** (rampup.json, audit v1): per capacity level, 16 weeks × minutes per DayType, block
  minutes, break, subjects/day, same-subject blocks/day, video footage/block, floor. `data.levels: LevelRules` (levels.json):
  ratios learn/review/test, tests-from-week, review offsets (1, 3, 7, 21, 60), memory-subject test delay, Farhangian start week.
  Mapping (judgment call): engine `StudyLevel.VERY_WEAK «شدیداً ضعیف»` = rampup `ZERO_LOW_STAMINA` = levels.json `ABSOLUTE_ZERO`;
  WEAK→rampup VERY_WEAK, MEDIUM→WEAK, GOOD→MEDIUM, EXCELLENT→GOOD; levels.json's own VERY_WEAK row is not used.
* `data.prereqs: Prereqs` — hard/soft lesson prerequisites. prereqs_audit.json (105 links) rules alone on every book it mentions;
  data/prereqs.json (engine's own, assumptions in `assumptions_fa`) only fills books the audit does not mention.
  Keys `bookId:lesson`; foundation units `pre:math:1..11`, `pre:arabic:1..6`, `pre:english:1..4`, `pre:literature:1`
  (audit ids `PREREQ:math7_algebra` … are mapped in `Prereqs.FOUNDATION_IDS`).

## 17. [v5] Inputs

* `UserProfile.studyLevel: StudyLevel?` — `BELOW_ZERO «زیر صفر» | VERY_WEAK «شدیداً ضعیف» | WEAK | MEDIUM | GOOD | EXCELLENT`.
  `UserProfile.sarbazDefaults()` sets **VERY_WEAK** (the user). null → derived from subject levels. Editable setting.
* `PlanSettings.rampUp = true` (load curve), `weeklyAllocation = true`, `parallelGrades = true`. Turning all three off gives the v3 plan.
* `PlanInput.planStartDay` — **must be the day the user started** (weeks of the ramp are 7-day chunks from it).
* `PlanInput.loadHistory: List<WeekLoad(completion, greenDays, days)>` — one per finished week; build it with
  `LoadCurve.history(storedBlocks, logs, planStart, today)`. Missing weeks are projected as green.
* `PlanInput.paceFactors: Map<subjectId, Double>` — personal minutes/page factor (PaceTracker, §24).

## 18. [v5] Load curve — `LoadCurve`, `Load`

```kotlin
val wb: WeekBudget = Load.week(planner, data, input, today)     // this plan-week: days[DayBudget(day, kind, minutes, capMinutes, dayType)]
wb.totalMinutes; wb.line            // «این هفته ۷ ساعت · شدیداً ضعیف»
wb.state: LoadState(week, level, step, factor, shortBlocks, moves, line, ramp: RampWeek?)
Load.cap(data, input, day, dayType, budget)   // what dayInfo() now applies; Load.floor(...) = successful minimum day (20′)
LoadCurve.levelFromMedianMinutes(median)     // capacity level from the real median minutes (settings «سطح» suggestion)
```
Rules: next table week only after a green week (≥ 80 % on ≥ 5 of 7 days); 60–80 % holds; < 60 % one step down (never below week 1);
after the table +5 % per two green weeks up to the caps (school ≤ 180′, Saturday ≤ 90′, Wednesday ≤ 120′ for the weakest levels);
promotion to the next level after two green weeks at the top of the table (`state.moves`). The day type budget (strategy v4/v5
routine target) is never exceeded. «زیاد» check-in or energy 3 allows 1.5 × the ramp day. `DayOverride.totalMinutes` always wins.
Blocks: the ramp week's block ± (e.g. 15–30′ in weeks 1–2, then 30, 35, 40, 45); subjects/day and same-subject blocks from the table.

## 19. [v5] Weekly allocation (balance)

`PlanResult.allocations: List<WeekAllocation(weekStart, budgetMinutes, rows)>` (first 12 weeks); `WeekAllocation.table()` = Persian table.
`AllocationRow(subjectId, title, coefficient, gap, volumeMinutes, rawWeight, share, minutes, minShare, maxShare, pages, difficulty, importance, weight)`.
Formula (`WeeklyAllocation.FORMULA_FA`): **weight = coefficient × weakness gap × √(remaining hours) × difficulty ÷ 3 × (0.7 + 0.15 × importance)**,
share clamped to [max(3 %, ½ equal share), max(18 %, 2 equal shares)]; math/Arabic ≥ 2 blocks/week; every coefficient-≥5 or
high-yield subject ≥ 6 %; سلامت ≤ 3 % (and only from اسفند), Farhangian ≤ 8 % (from week 5 for شدیداً ضعیف). The daily choice
follows the open minutes of the week; from Tuesday an untouched subject goes first. `WeeklyAllocation.compute(...)` is public.

## 20. [v5] Grade labels (every title)

* Long titles: `PlannedBlock.title` = «ریاضی و آمار دهم — درس ۲ · مطالعه + تست»; lesson units «علوم و فنون ادبی یازدهم — درس ۵: …»
  (`Texts.bookShort` now = subject + grade word; `Grades.longLabel/shortLabel`).
* Short titles (≤ 28): «منطق ۱۰ · درس ۲», «تست جامعه‌شناسی ۱۲ · درس ۱», «فیلم پایهٔ عربی هفتم». `Presenter.fit(prefix, label, lessons)`
  drops the dot, then the prefix, then shortens the subject (جامعه، روان…) — grade and lesson numbers are never cut.
* No parentheses anywhere; no «مطالعهٔ سریع» on first passes; multi-subject blocks «مرور هفتگی · ۵ درس», «آزمونک هفته · ۲۲ تست».
* Notifications: `Presenter.notice(b)` → `Notice(title = shortTitle (no «الان»), body = «تا ۱۶:۰۵ · ۸ صفحه», silent)`; `silent = true`
  for MICRO/optional (no sound). End notice: «پایان …» / «۱۰ دقیقه استراحت».

## 21. [v5] Parallel grade streams + prerequisites

The first pass of each subject runs as streams (foundation = 0, grades 10/11/12) inside one track: foundation opens the subject,
every grade stream is touched early, then the started lesson is finished, then the stream furthest behind goes next. A lesson
starts only when its hard prerequisites (reading + its tests) are done; a blocked lesson lets a later free lesson of the same grade go.
Memory subjects (history, geography, sociology, psychology) get their lesson tests the day after the reading. Later passes follow.
`Interleave.order(items, prereqs)` / `Interleave.violations(order, prereqs)` are public. Test: by week 6 every grade of literature,
Arabic, math, history, geography, sociology and philosophy/logic is touched, no hard prerequisite violated.

## 22. [v5] Overrun, unfinished, pause — `DayFlow` / `PlanSession`

```kotlin
val s = PlanSession(planner, data, input)                   // cached full plan (s.result); s.replanFull(newInput) at night/new day
val r: DayReflow = s.extend(today, blockId, 15)             // «هنوز تموم نکردم، ادامه»
val r2 = s.unfinished(today, nowMinute, blockId, 0.6)       // ended with 60 % done (progress updated: r2.progress)
val r3 = s.pause(today, fromMinute, 30)                     // 15 / 30 / 60 / 120 / custom; keep r3.pause (PauseState)
val r4 = s.resume(today, nowMinute, r3.pause!!)
// or the pure functions: DayFlow.extendBlock / markUnfinished / pausePlan / resumePlan(planner, input, today, todaysBlocks, …)
```
`DayReflow(blocks (today, re-timed), moved: List<MovedItem(blockId, title, minutes, toDay, toStart?, portions)>, dropped (MICRO/optional),
messages ≤ 3 positive lines, progress?, pause?)`, `summary`. Rules: later blocks shift with breaks ≥ 5′; MICRO/optional go first;
then the least valuable blocks (drill → دفتر خطا → تشریحی → study → review → analysis → homework) move to the catch-up day
(`DayFlow.catchUpDay`: the coming Friday HOME_REVIEW when it has room, else the next day with ≥ 20′ room). Nothing is deleted;
moved items with `toStart == null` are placed by the next `replanFull` (pass the stored progress; `previous` makes them «جبرانی»).
Never «روز خراب شد». Timing: three day operations ≈ 20–60 ms in the test (< 300 ms asserted); a full year re-plan ≈ 0.45–0.7 s on the
test JVM (not < 300 ms — call it in the background); `PlanSession.replanDay(day)` re-plans with `horizonDays = 1` (same simulation cost).

## 23. [v5] Time progress

`TimeProgressApi.at(blocks, today, nowMinute, planStart)` → `TimeProgress(block: TimeSpan?, day: TimeSpan, week: TimeSpan, currentBlockId, nextBlockId)`;
`TimeSpan(totalMinutes, elapsedMinutes)` + `remainingMinutes`, `percent`, `line` «۲۰ دقیقه مانده · ۶۰٪». By clock, MICRO/optional excluded.

## 24. [v5] Tests detail, adaptive counts, personal pace

* `BlockTests.of(block, testResults)` → `TestDetail(tests, perTestMinutes, analysisMinutes, correct?, wrong?, blank?, suggestedNext, line)`;
  analysis = (wrong + blank) × 3′ (pace-scaled) + correct × 0.4′; next count −20 % under 40 % accuracy, +20 % over 70 %, 5..40.
  `line` ≤ 40 chars for notifications: «۱۰ تست · ۱۵ دقیقه تحلیل · بعدی ۱۲ تست».
* `PaceTracker.compute(logs)` → `SubjectPace(minutesPerPage EMA α 0.3, factor 0.6–2.0 after ≥ 3 reading logs, accuracy, testAdjust)`;
  `PaceTracker.adapt(input, logs)` puts `paceFactors` + `settings.testAdjust` into the input → every later plan uses the real pace.

## 25. [v5] Importance

`Portion.importance` / `PlannedBlock.importance`: 3 = high Konkur yield (est. questions ≥ 1 or konkur weight ≥ 5), 2, 1; 0 = no lesson.
`Importance.ofLesson(book, lesson)`. Show a small star for 3.

## 26. [v5] BacklogMonitor (alerts + auto-actions)

```kotlin
val rep = BacklogMonitor.check(planner, input, storedBlocks, logs, today, pauses = listOf(PauseLog(day, minutes)), current = result)
rep.level  // NONE | MILD | SERIOUS | CRITICAL ; rep.alerts (≤ 2, ≤ 60 chars, firm + constructive + the fix already done)
rep.actions // ShrinkLoad(15) | AddCatchUp(day, minutes) | StepLevelDown(level) | DropOptional
val input2 = BacklogMonitor.applyActions(input, rep.actions)   // overrides + level + a low week in loadHistory → re-plan
```
Thresholds (`BacklogMonitor.Thresholds`): week adherence < 80 % / 60 % / 40 % or 1 / 3 / 6 lessons left (< 50 % done) → mild / serious /
critical; ≥ 5 pauses in 7 days → serious; overrun ≥ 8′/block → mild (pace recalibrates). Also `adherenceDay/3Day/Week`, `backlogMinutes`,
`backlogLessons`, `pauses`, `pauseMinutes`, `overrunTrend`. Example alert: «۳ درس مانده؛ جمعه ۹۰ دقیقه جبرانی گذاشتم».

## 27. [v5] Reports, feedback, check-ins

* `Reports.daily(data, day, blocks, logs, feedbackPicker, usedFeedbackIds)` → `DailyReport(planned, done, completion, dayLabel «روز کامل | روز خوب |
  روز حداقل، موفق | روز شروع دوباره», bySubject, testsDone, accuracy, feedback: FeedbackLine, lines)`. Store `feedback.id` in used ids.
* `Reports.weekly(planner, data, input, weekStart, blocks, logs, prevPriorities)` → `WeeklyReport(…, greenDays, load, nextWeekMinutes,
  priorities ≤ 2 new, lines)`.
* `FeedbackPicker.parse(json).pick(completion, usedIds, seed)` — tier praise ≥ 80 %, nudge ≥ 50 %, firm below (firm but never insulting);
  never repeats until a tier is exhausted (1,246 lines).
* `CheckIns.apply(planner, input, day, CheckInKind.HEAVY_SCHOOL | TIRED | LATE_START | SICK | STUCK)` → `CheckInResult(override, message, tip)`;
  store `override` in `input.overrides[day]` and re-plan the day. One tap, no questions.

## 28. [v5] AdvisorReport (offline مشاور)

`AdvisorReport.build(planner, data, input, result, today, logs)` → `AdvisorReportData(sections, faq (44), scenarios (12))`.
Sections ids: `today` نکتهٔ امروز, `week` وضعیت هفته, `priorities` اولویت‌ها, `methods` روش هر درس انسانی, `tests` تست و تحلیل,
`sarbaz` سرباز معلم, `tarmim` ترمیم و نهایی, `stress` استرس و کمال‌گرایی. Every line passes the banned-phrase filter (tested).

## 29. [v5] ترمیم معدل, exam dates, تشریحی schedule, passes

* `RetakeRules.parse(json)`: 17 subjects (11 grade-12 + 6 grade-11, all in Khordad 1406), coefficients, exam minutes (90 default),
  `examDates(userDates)` (per-subject date or an even estimate 1406/03/02–03/31; user dates win), `applyTo(settings)` →
  `finalExamDates` + `includeNahaei = true` (re-plan when a date is edited), `openSettings()` = unresolved points + every exam
  date/minutes as **editable settings** (never chat questions), `shares` (old system: grade 11 17 %, diploma 32.25 %, pre-uni 10.75 %).
* `TashrihiSchedule.of(result, data, settings, retake)` → per نهایی book `TashrihiSubject(bookId, title, examDay, weight, items:
  TashrihiItem(day, start, minutes, lessons, kind, title, mock))`, `minutes`, `hoursLine`. With the ramp, تشریحی starts in week 3,
  on home days, only for lessons whose first reading is finished (tested).
* `PassReport.of(result, data, finalsEnd)` → `PassRow(subjectId, title, passesByFinals, passesByKonkur (fractional), pass1PercentByFinals,
  weight, line)` — constructive line, e.g. «تا خرداد ۳۸٪ دور اول؛ درس‌های پربازده جلوترند…».

## 30. [v5] Breaking changes for the app

* `PlanInput.loadHistory` is `List<WeekLoad>`; pass `planStartDay`. `Presenter.Notice` has `silent`; titles changed (grade words);
  `PlanResult.messages`/`warnings` ≤ 2 lines. New `when(kind)` cases: none. New fields have defaults (old JSON loads).
* The ramp makes the user's days short on purpose; when he wants more, the «زیاد» check-in (1.5 ×) or an explicit `DayOverride.totalMinutes`.

## 31. [v5] Known gaps (honest)

* The 4-pass target is far away under the ramp: by Khordad the plan holds ≈ 25–50 % of the first pass for the big subjects and
  ≈ 0–10 % for فارسی/دینی/زبان/سلامت (PassReport). The 100/60/40/25/15 % تشریحی pass ladder per final is **not** implemented
  (later passes still use the v3 multipliers 0.5/0.3/0.22); mock تشریحی exams exist only as the v3 «امتحان کامل» units of pass 3. **[v5.1: done for نهایی-only subjects, §32]**
* retake weights are exposed (`RetakeRules.weightOf`) but the daily تشریحی rotation does not use them yet. **[v5.1: done, §32]**
* Video share in weeks 1–4 is ≈ 40 % (audit max 35 %); foundation videos are long (60–80′ footage × 2.0).
* School-day first block at 16:00 «لنگر سبک» (audit 2), same-night 5′ recall, review intervals before each نهایی (−14/−3) not done.
* «tests from week» (levels.json) only gates the weekly آزمونک; lesson tests keep their v3 size.
* Full re-plan is 0.45–0.7 s on the JVM test (target < 300 ms met only for the day operations).

## 32. [v5.1] تشریحی pass ladder, reviews before each final, retake weights (app v5 integration, 2026-11-30)

* `FINAL_LADDER = [1.0, 0.6, 0.4, 0.25, 0.15]` (Planner.kt): نهایی-only subjects (فارسی، دینی، انگلیسی، سلامت) now get 5 passes; pass k
  minutes ≈ ladder[k] × pass 1 (measured ratios 0.75 / 0.50 / 0.31 / 0.19 because pass 1 carries the video/weakness factors).
  The timed mock final `fx:<bookId>` («امتحان کامل …», 90′) now belongs to the **last** pass (pass 5, was pass 3).
* `FINAL_REVIEW_OFFSETS = [14, 3]`: a FINAL_PREP block `rv14:<bookId>` / `rv3:<bookId>` «مرور نهایی …» 25–45′/25–60′ on the day
  14 / 3 days before each date in `settings.finalExamDates`; a day without room hands it to the next day (−13 / −2). Never after the exam.
* `PlanSettings.finalWeights: Map<bookId, Double>` (default empty; `RetakeRules.applyTo` fills it from `coef_1406`): the daily تشریحی
  slot goes to the read نهایی book with the highest weight × min(14, days since its last daily تشریحی), ties → earlier exam.
  Empty map = old rotation.
* Test: `V51Test.finalLadderReviewsAndWeights` (17 / 17 reviews at −14 and −3 in the audit profile). Not done: the ladder for the
  نهایی stream of Konkur subjects (still one `ts:` unit per lesson), and no unit test of the passes actually *fitting* under the ramp.
