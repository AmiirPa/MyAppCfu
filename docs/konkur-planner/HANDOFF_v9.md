# Konkur Planner — handoff (state as of 2026-12-04 17:40 Tehran)

Android app (Kotlin, Jetpack Compose, Room) that builds a minute-exact daily study plan for the Iranian Konkur
(humanities stream, grades 10–12) from the student's free minutes, school timetable and textbook page counts.

## Layout
- `app/engine/` — pure Kotlin planning engine (no Android). All the scheduling logic and its JUnit tests live here.
  Entry points: see `ENGINE_API.md`.
- `app/app/` — Android app (UI in `src/main/java/ir/konkur/planner/ui/`, notifications, widgets, Room DB).
- `data/` — curriculum JSON: `books.json` (lessons, pages), `standards.json` (reading rates, key `reading_rates_v9`),
  `prereqs.json`, `exam.json`, `holidays.json`, etc. `app/app/data/standards.json` must be a copy of `data/standards.json`.
- `data/src/` — raw sources. NOT in the zip: 13 textbook PDFs (106 MB), 42 ganjoor `.gdb` poetry DBs, `quotes/nahjulbalagha_app_db.js` (38 MB). Processed outputs (data/*.json, app assets) ARE included; nothing in the build needs the raw files.
- `notes/` — design notes. Important: `notes/v9_constants.md` (every constant and its source), `notes/v9_benchmarks.md`,
  `notes/v9_status.md` (work log).
- `SPEC.md`, `ENGINE_API.md`, `HANDOFF_v7.md` — older specs and the engine API.

## Build
- JDK 17, Android SDK 34, Gradle wrapper 8.7 (`app/gradlew`). Create `app/local.properties` with `sdk.dir=...`.
- Signing: `app/keystore.properties` + keystore are NOT included (private). For debug builds, none is needed; for release,
  copy `app/keystore.properties.example` and point it at your own keystore.
- Engine tests: `cd app && ./gradlew :engine:test`
- App unit tests (Robolectric): `./gradlew :app:testReleaseUnitTest`
- APK: `./gradlew :app:assembleRelease` (or `assembleDebug`).

## Hard requirements (from the user; tests encode them; do NOT loosen tests)
1. Pass 1 = study the whole syllabus once ("study-first"), 100% coverage, at ≤600 minutes/day.
   Spaced reviews and 1–3-day lesson tests are protected. Free school periods (ورزش, هنر) count toward pass 1.
2. No number without a source (`data/standards.json` reading_rates_v9, `notes/v9_benchmarks.md`, `notes/v9_constants.md`).
3. Minute-exact: no day over its available minutes, no unexplained gaps or overlaps.
4. If 100% is impossible at 600′/day, report the exact minimum minutes/day and the blocker in minutes.

## Current red engine tests (13 of 190)
PlannerV2Test: blockLengthsAreStandard, everySubjectEveryWeek (soldier subject 16/34 weeks, needs 26), passesAndPhases (no تورق skim in the last 14 days)
V7SmartTest: coverageAudit (salamat12 lesson 7 missing)
V8BudgetTest: dailyPracticeStaysInsideTheBudget (15 of 74 days over)
V9ChecklistTest: row9_testGap (41/51, needs ≥90%)
V9EngineRowsTest: row53b_timetableOnlyToggledPeriods
V9PrereqTest: everyHoursRowHasNoViolation, booksAwayAndReplanKeepOrder
V9InvariantsTest: i1_placedWithinAvailable (122′ placed in a 120′ day), i5_prereqAndFinals, i6_monotoneInHours (coverage drops 82.8%→80.6% from 600′ to 720′), i7_minuteExactAndTraceable
(also i2: pass-5 need 3,772′ > pass-4 3,716′; fixed timed Konkur sections should be treated as tests, not reading passes.)
V9FreePeriodTest and V9InClassTest are also red in some runs.

## Known root causes
- Prerequisite chains release only one lesson per subject per day → ~15,420′ of pass-1 work cannot be placed at 360′/day.
- ~7,372′ of daily budget left unused; ~1,849′ of work with no eligible slot.
- نهایی-only textbooks still priced with old reading rates (~9,154′).
- Pass-1 coverage now: 120′ 39.5%, 240′ 63.1%, 360′ 70.8%, 480′ 80.8%, 600′ 89.0%, 720′ 92.0%.

## Constants that need disclosure or the user's confirmation
0.70 share, 0.22/0.20 later-pass factor, 0.8′/page floor, 0.92 room factor, 0.4 fast-pass saving, 12′ skim;
Arabic and فنون lesson tests at 5′; memorisation 3.5′; math 5′.

## UI work in progress
Reduce clutter without removing any feature: one main item per screen, secondary details behind expand/sheets/tabs,
grouped settings, and a checklist mapping every existing feature to its new location.
