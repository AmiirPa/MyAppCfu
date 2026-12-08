# v7 status (worker app-v7d, started 2026-12-01 17:00 Tehran)
Audit in progress. Previous worker (app-v7c) crashed; its edits on disk are being audited.
| # | item | status | proving test |
|---|------|--------|--------------|
| 1-14 | all | in progress | – |

## Audit 17:10
- Engine (KC_OUT=/tmp/kc7): 115 tests, 8 FAIL: Flexibility.customWindowsAndCancelledDay, Flexibility.oneHourDayStillGetsAPlan,
  PlannerV2.breaksAreNeverTiny, PlannerV2.everySubjectEveryWeek (10/34!), PlannerV2.reviewDaysAreExact, V3.consolidationSessionsExist,
  V3.nightlyHomework, V7Review.eachReadLessonReviewedManyTimes (20/331 <8). → v7c's review rewrite in Planner.kt (13:25) regressed the planner.
- App: Robolectric 4.18.1 in cache; V7Shots renders but TextViews come out BLANK (no text in PNGs) → fix.
- Found praise/«تمام شد» before خواندم: focus/Focus.kt:96 «جلسه تمام شد» posted when focus stops at block end; WakePlan.kt:79 «امروز هم تموم شد؛ آفرین» at bedtime regardless of logs.
- No settings UI for v7 prefs (style picker, alignment, tone, review level, blocker list, hard lock).
## 17:45 engine progress
- Planner.reviewContent now packs several subjects per review block (grouped per subject) → fewer stretched 15′ blocks.
- V7Day.polishDay: mode 1 = minimal 5′ breaks + shorten light blocks; homework at window end belongs to the window (fixes 0′ drill→homework gap).
- DailyPractice respects a day's totalMinutes override; short days (B<100) keep a ≥40′ main block.
- Now 3 engine failures: everySubjectEveryWeek sampleUser 18/34, reviewDaysAreExact 72%, eachReadLessonReviewedManyTimes 21/343.
## 18:10 engine
- + review «merge oldest intervals»: long-interval reviews of a day are shortened (≥5′) to fit instead of being pushed; review cap 15 % on days < 240′ (day+1/+2 still always placed).
- + daily تشریحی prefers a نهایی subject not yet touched this week; finished Konkur subjects rejoin late in the week when untouched.
- Targeted runs: PlannerV2Test + V7ReviewTest + FlexibilityTest + V3Test + V7Test all green (sampleUser 26/34). Full kc.sh all running.
- 18:25 FULL ENGINE: KC_OUT=/tmp/kc7 kc.sh all → OK (115 tests, 0 failures).
## 18:40 app edits (not yet compiled)
- NotifStyles.palette: final ≥4.6 pass (fixes catalogueHas25PlusStylesAllReadable). Sky palettes + nv_bg_sunrise/nv_bg_moon (+night) for wake/bed.
- ONE notification: Notifications.postCard routes every id to CHAIN_ID; OnePolicy (secondary never covers a block alert); cancel() by origin.
- FocusService: startForeground once per service life, reuses the shown chain notification (no 2nd post after a tap). T_START: alert first, then focus.
- Focus.kt «جلسه تمام شد» removed; WakePlan bed line «امروز هم تموم شد؛ آفرین» replaced.
- New status icons: ic_stat_study (outline open book + spine + page block, was solid silhouette = «‖»), ic_stat_exam (sheet + stopwatch).
- New screens: V7Settings.kt (style picker w/ live RemoteViews preview, alignment, tone, review level, blocker list, hard lock), AllLessonsScreen (همه‌ی درس‌ها, مرورهای امروز); routes v7settings / all_lessons; permissions: accessibility + device admin + Samsung guidance.
- Review start notification «مرور درس X · ۱۵ دقیقه». GuardRules.setEnabled (off waits 24 h in قفل سخت).
- Tests added: OneChainTest (policy, stable signature), NotifRulesTest (wake/bed pools no praise, review wording, sky contrast), LessonIndexTest, V7GuardTest (setEnabled), V7Shots (heads-up views, text-fit check, launcher, settings, all-lessons, 24px x4 zoom).

## Root cause of «buttons need several taps» (from code reading of v6 vs v7; NOT verified on a device)
v6 kept several app notifications for one study block and re-posted them around every tap and boundary:
per-block ids for start/end, a separate status notification (id 4242, Ongoing.update) and the focus foreground
notification (id 21). Every tap ran ActionReceiver → new block card → AlarmScheduler.rescheduleAll → Ongoing.update
(unconditional re-post of 4242) → FocusController.start → startForeground (re-post of 21). One UI re-inflates a custom
RemoteViews notification on every post, so 2–4 re-inflations landed within ~100 ms of the tap and the next tap often hit a
view that was being replaced (lost). Fix: one id (CHAIN_ID 4300) for everything; PostGate skips identical content
(signature, progress in 5 % steps); countdown is a Chronometer (no per-second posts); FocusService posts once per life and
reuses the shown notification; unique request codes per (chain, action, block), FLAG_IMMUTABLE|FLAG_UPDATE_CURRENT;
screen-opening actions are direct activity PendingIntents (no trampolines); the visible update is posted first, slow work after.
Tests: NotifRulesTest.distinctPendingIntentCodesPerAction, .postGateSkipsIdenticalContent, OneChainTest.*.
