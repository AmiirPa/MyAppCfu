# HANDOFF v7 — Konkur Planner (written 2026-12-01 ~15:50 Tehran)

**v7 is NOT shipped.** The user said: one complete update, no partial v7 in dist. `make_dist.sh v7` was NOT run,
`app_v7_done.flag` NOT touched. Do not ship /workspace/work/v7safe/a.apk.

Tree state: `bash build_app.sh :app:compileReleaseKotlin --offline` → BUILD SUCCESSFUL (last run before the final
notification-id edit; the final `:app:testReleaseUnitTest` run result is at the bottom of this file).
Engine: `KC_OUT=/tmp/kc7 bash kc.sh all` → 94 tests, 1 failure (see Engine).

Note on kc.sh: it used a shared /tmp/kc output dir; two agents running it at once wiped each other's classes
(39 NoClassDefFoundError "failures"). It now honours `KC_OUT=/tmp/<own dir>`.

## Done in this run (file by file)

### Engine (app/engine/src/main/kotlin/ir/konkur/engine/)
- Planner.kt — allocation path now puts `weekMissing` (subjects untouched this week) before stale/ranked; late-week extra
  slot when any subject is still missing (`wdx >= 5 && mainBudget >= 90`). medium profile 34/34 weeks; userSoldier 25/34.
- Planner.kt — nightly 5-minute recall block renamed «یادآوری ۵ دقیقه‌ای» → «نوشتن تیترهای امروز از حفظ» (plain words).
- test V3Test.kt — teacher/publisher name check uses word-start match (publisher «ماز» was matching inside «نماز»).

### Notifications (app/app/src/main/java/ir/konkur/planner/notify/)
- Notifications.kt — `ID_ONGOING = 4300` = `BlockNotifs.CHAIN_ID`: the status notification and every block
  notification (before/start/running/end/snooze) share ONE id → one app notification for the study chain.
  Every post carries extra `ir.konkur.type`; real right-aligned TextViews by default (`bitmapText ?: false`).
- Ongoing.kt — never overwrites a waiting start/end alert (checks the active notification's type), and only cancels
  its own «ongoing» type.
- Alarms.kt (BlockNotifs) — end/break: line 1 «استراحت · ۱۰ دقیقه» / «برنامه‌ی امروز تموم شد · آفرین»,
  line 2 «بعدی: <title> · <clock>»; lesson not repeated. Buttons fit the event, first = rightmost:
  break → «شروع استراحت» «ناقص» «۵ دقیقه بیشتر» (new `ext5` action); last block → «خواندم» «ناقص» «نخواندم».
  Start → «شروع» «۵′ بعد» «توقف» (opens the pause sheet). Running body = current engine SubStep line
  (`Split.current(repo.split(b), now)`), fallback «تا HH:MM». Time line «۲۵ دقیقه · تا ۱۶:۳۰» (no ′).
  `UiMode.check` compile fix (Ongoing.update launched in a coroutine).
- WakePlan.kt (NEW, pure) — wake / bedtime rules, آرام/شدید modes (snooze 2 vs 1, hold 3 s, gradual vs full volume,
  vibration patterns, repeat-until-dismissed in شدید), sleep-after-midnight handling, no-repeat line pools.
- WakeBed.kt (NEW) — `WakeBed.schedule` (setAlarmClock for wake; exact alarms for prep / lights-out), receiver,
  `WakeActivity` (sunrise gradient, big clock, alarm stream, gradual volume, vibration, snooze, «بیدار شدم» with
  hold-to-dismiss in شدید), bedtime notifications (one id 7701; شدید = sound + second reminder at sleep time),
  tomorrow's first block in one line. Hooked into `AlarmScheduler.rescheduleAll` (boot / time change / worker).
- AndroidManifest.xml — WakeActivity + WakeBedReceiver registered.

### UI (app/app/src/main/java/ir/konkur/planner/ui/)
- screens/MethodGuide.kt (NEW) — «روش خوندن» screen (chapter start / each part / chapter end, example line, «غلط زدن
  تست اولش کاملاً عادیه», نهایی-only subjects line), «این یعنی چی؟» per step, skippable 3-card first-run walkthrough
  (flag `guide:walkthrough_seen` in AppPrefs.flags). Route `method_guide`, entry in «بیشتر».
- screens/WakeBedScreen.kt (NEW) — toggles, آرام/شدید chips, snooze minutes, bedtime offset. Route `wake_bed`.
- screens/Shared.kt — BlockCard shows engine sub-steps (`repo.split(b)`) one line each with «این یعنی چی؟».
- MainActivity.kt — tabs are a HorizontalPager again (RTL), taps use scrollToPage, only the settled page feeds the
  selected tab (fixes the v5 «two tabs half on screen» bug). testTag `tabs_pager`.

### Tests added (app/app/src/test/java/ir/konkur/planner/notify/)
- WakePlanTest.kt — 6 tests (calm evening order, strong lights-out, after-midnight sleep, wake rollover, modes, no-repeat pools).
- OneChainTest.kt — every block notification id == CHAIN_ID == ID_ONGOING.

## Screenshot findings (on-device, installed v6)
- Duplicate notifications: v6 used per-block ids + a separate status id 4242 → fixed by one id.
- Body line on the LEFT: v6 drew body lines as bitmaps at text width inside a match_parent ImageView → now TextViews
  with gravity right (alignment setting `st.align` still applies).
- Ghost «15:31 Clock»: most likely the Samsung home-screen Clock widget seen through One UI's translucent heads-up
  background (it sits exactly where a clock widget would). Not drawn by the app as far as the code shows; NOT verified.

## NOT done (remaining, in suggested order)
1. Screenshot PNGs (/workspace/konkur/dist/v7-screens/): no Robolectric/Paparazzi in the Gradle cache; host is aarch64
   (Robolectric native graphics / layoutlib native support on linux-arm64 unverified). Network via localproxy works,
   so try `testImplementation("org.robolectric:robolectric:4.13")` + `@GraphicsMode(NATIVE)`; render `Notifications.views()`
   small/big for each type light/dark, the three alignments, wake/bed modes, and a right-edge text-bounds check.
2. Strongly graphical notifications + 25-style catalogue (layout × accent × progress × scheme) with live preview and
   contact sheet; per-alignment layout variants (راست/وسط/چپ) — only the existing `st.align` gravity path exists.
3. Full-screen bedtime screen with moon gradient (MoonGradient is defined in WakeBed.kt, unused); Android 14
   full-screen-intent permission step in the permissions wizard.
4. Permissions wizard with Samsung guidance, searchable settings, Home layouts/themes/verse bar, «همه‌ی درس‌ها»,
   detailed report screen (engine DetailedReport exists), drag-to-reorder, strict 30 s focus exit, ladder/pools/reflow
   wiring in app, Glance widgets (Glance not in cache), Room migration + Robolectric tests, subject icons,
   curriculum audit PDF, section-map entry in «کتاب‌های من» (engine HelperSection/defaultSections exist; «تقریبی» shown
   in SubStep.line).
5. Swipe UI test (needs androidx.compose.ui:ui-test-junit4 + Robolectric).
6. Engine: PlannerV2Test.everySubjectEveryWeek userSoldier 25/34 vs needed 26 (0.75). Missing weeks are single subjects
   (geography / talim_tarbiat / dini…). Try raising weekMissing priority inside allocScore on wdx ≥ 5 for the user's home
   days (Thu/Fri), without breaking ramp caps (rampRow.maxSubjects).
7. Then: `bash build_app.sh assembleRelease`, `make_dist.sh v7`, apksigner cert check
   (expect 72884bd1fe0b30b569da09715743c4ada3ce8f786552ab22f26592e7d23d7ed2), touch app_v7_done.flag.

## Final verification of this run
- `bash build_app.sh :app:testReleaseUnitTest --offline` → BUILD SUCCESSFUL (app main code compiles with every change above).
  App unit tests: WidgetSpecTest + OneChainTest + WakePlanTest, all passing (counts in app/app/build/test-results/testReleaseUnitTest/*.xml).
- Engine: 94 tests, 1 failure (PlannerV2Test.everySubjectEveryWeek, userSoldier 25/34 < 26).
- No APK assembled in this run; no device testing.
