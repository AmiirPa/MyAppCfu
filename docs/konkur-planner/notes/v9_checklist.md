# v9 master checklist (every row needs evidence: test name / screenshot path / file:line)
Status on disk at 16:58: see notes/v9_status.md (worker crashed after the 16:32 entry; code changes on disk are kept).

## Plan engine
1. Coverage: book pages 4468/4468 mapped (V9DataTest.bookPagesFullyMapped) — keep passing
2. Own daily hours setting per day type; plan re-adapts when hours change, keeps completed work
3. Passes: full pass 1 first, spaced reviews, faster test-focused pass 2, then جمع‌بندی + mock exams; hours table notes/v9_hours_table.md regenerated from final engine
4. Prerequisite order 10→11→12 + sequential lessons, hard, 0 violations (V9PrereqTest)
5. Modes «کل هفته خونه‌ام» and «کتاب‌ها پیشم نیست» (V9HoursTest.homeAllWeekWithoutBooks currently FAILS: 4 book tasks in no-books week)
6. Honest shortfall: no hiding. Positive.kt passes lines unchanged; Home/plan shows hours/day for one pass and 3 passes, planned/day, pass-1 %, lessons fully read, deferred lessons + minutes (V9HonestTest)
7. Unify review schedule (REVIEW_OFFSETS_V6 vs reviewIntervals 0,1,3,7,14,30,60); pass 2+ get spaced reviews; review duration for every interval
8. Conservative Konkur date option 1406/04/11 that re-plans
9. 1–3 day gap between a lesson and its test
10. Reconcile ramp block/break 25/10 with breaks table
11. Unreported block after day cutoff = not read, rescheduled, label «گزارش ندادی» distinct from «نخواندم»
12. Report reminder at end of every lesson block (+ one re-remind); day-end summary notification listing every unreported block of today with buttons

## UI / notifications / widgets
13. Swipe between days/tabs works (SwipeTest must pass; FixVirtualDeviceManager shadow)
14. Font applied in settings and notifications; Persian digits default; setting Persian/English digits
15. Notification timer Persian digits (collapsed Samsung pill showed «11:52»)
16. Notification text full width, no ellipsis at 360dp for longest titles; pencil not in middle; title short «جلسه تموم شد؛ خوندی؟»; stray «'» after minutes removed; collapsed + expanded screenshots
17. No double card, no clipped buttons, no handle bar, no garbled «دقیقه • تا ۱۵، ۳۰ دقیقه»
18. Widgets: ring percent sized correctly, readable labels, real % not ۰٪, standard sizes; screenshots of every size
19. No English keys (sociology, literature) in UI; no two-line chips
20. Dark-mode contrast ≥4.5:1 (ContrastTest)

## Audit fixes (notes/audit_user_pasted_2026-12-02_b.txt)
21. Restore remaps events.blockId; import + replan atomic (withTransaction) — test
22. Backup includes engine_v5 prefs, plan_meta.json, plan_v5.json, custom font
23. Receivers: CoroutineExceptionHandler; rescheduleAll always runs
24. LLM key single SecureStore path, visible save errors, correct Anthropic/Gemini/OpenAI formats, Gemini key in header, current model names
25. notifId dedicated ranges, no collision with fixed ids
26. Ack.isAcked per kind (Alarms.kt:474)
27. Snooze notification cancelled when block is logged
28. AlarmActivity timeout
29. DnD restored on boot after focus ended
30. updateApp atomic; decode error never overwrites with defaults
31. SafBackup create-then-delete; autoBackup comment matches code
32. Widget updateAll debounced
33. applyV3Defaults does not force Target/soldier
34. usesCleartextTraffic for local http endpoints (network security config limited to localhost/LAN)
35. Data copy: app/app/data/books.json identical to ../data; missing json fails the build loudly; questionnaire.json resolved
36. BootReceiver exported only as needed; dead code (check(...||true), no-op copy) removed; passGrowth date not hardcoded; README/BUILD updated

## Ship
37. Engine tests + app tests (build_app.sh :app:testReleaseUnitTest --offline) all green, counts reported
38. assembleRelease; make_dist.sh v9; apksigner verify with signer SHA-256 72884bd1fe0b30b569da09715743c4ada3ce8f786552ab22f26592e7d23d7ed2 (JAVA_HOME=toolchain/jdk-17.0.21.1+2)
39. Source zip without keystore (unzip -l check); APK + zip sizes + sha256
40. Screenshots in dist/v9-screens/

## Added 17:47
41. Test blocks name subject + book + lesson + page/question range (never «درس امروز»); count matches duration via per-subject seconds-per-question; no stray «۰» before «دقیقه»; test: no generic/lesson-less title in default plan; focus-screen screenshot of a test block

## Added 2026-12-03 16:56 (user)
42. Time-passing warning: as a block's time runs out / passes, warn (notification + in-app), and at day level show how much planned time remains vs how much time is left.
43. Anti-cheat «خواندم»: if a block is marked read much sooner than its planned duration has elapsed since its start (e.g. 2-hour lesson marked from the notification at the start), detect it: do NOT count it as read; mark «ثبت مشکوک» and ask in-app for the real minutes / partial; track elapsed time from focus timer, block start, and notification post time; report pattern of suspicious marks in day-end summary. Thresholds based on elapsed ≥ ~70% of planned for full credit; partial credit proportional. Unit tests.
44. «امروز چند ساعت وقت داری»: compute remaining time from now until the user's set bedtime (and wake/bed settings), show it, and plan today with that.
45. Persistent (ongoing) notification with action «از الان شروع کردم»: tapping it replans today starting exactly at that time until bedtime (shift/compress remaining blocks, keep priorities, honest shortfall line). Unit test of replan.
46. Widgets responsive: correct at every resize (2x1 … 5x5 / 4x4+), no broken layout when enlarged; font (Vazirmatn) applied everywhere in widgets incl. RemoteViews/Glance text; Persian digits.
47. More widget settings: config activity (theme light/dark/system, transparency, which info, accent color, corner radius, font size, show/hide parts).
48. Widget design in Samsung One UI 9 / Pixel / Android 17 style (Material You dynamic color, rounded corners, clean layout).
49. Beautiful SVG (vector drawable) icons for widgets.
50. (2026-12-03 16:57 user) Simplicity: user doesn't understand «خودکار / دستی / منعطف» day modes. Remove the 3-mode choice from Home, Plan and Settings; one behavior: plan adjusts itself when late/early (current "flex"), no jargon. Replace every unclear term with plain everyday Persian. Reduce clutter: Home shows only now-block, next block, time left to bed, «از الان شروع کردم»; everything else behind one «بیشتر». Fewer settings on first screen; hide advanced settings in one «تنظیمات بیشتر». Screenshots before/after of Home, Plan, Settings.
52. (user 17:09) Before ANY delivery: independent audit by a separate reviewer agent that did not write the code — checks every row against evidence, plan quality (passes 2–4, reviews, tests, prereqs, realism), honesty of Home numbers; user will hand the app to other AIs for review. Audit report delivered with the APK.
53. (user 17:21) Setting «وقت خواندن داخل کلاس/مدرسه»: on school days user can add e.g. ۱ or ۲ hours of study inside the school window (free periods). Engine places only book-only light work there (textbook reading, review, short tests; no video, no timed long tests needing quiet), counts it in passes; app setting per weekday with 0/30/60/90/120′ and start-end time.
54. (user 17:21) Note-taking guide inside the app: for each block type (reading textbook, video, درسنامه, test, analysis, review, تشریحی) a short plain-Persian «چطور بنویسم» card: what to write in the notebook (e.g. خلاصه‌ی یک‌صفحه‌ای هر درس، دفتر غلط‌ها با علت غلط، سؤال از خود حاشیه‌ی صفحه), plus a daily log format (date, block, minutes, pages, tests correct/wrong/blank, one line of what was hard). Based on research files/known methods (Cornell-style summary, active recall, error log); no invented percentages. Shown on focus screen and block card.
53b. (user 17:22) Row 53 refined: full weekly school timetable. Per weekday, per period (زنگ): start, end, class name (e.g. ورزش، هنر، ...) and toggle «می‌تونم سر این کلاس بخونم». Only toggled periods become in-class study slots, exact minutes. Replaces the simple 0/30/60/90/120′ picker (keep it as quick option).
55. (user 17:22) «محاسبات» screen: show the exact math in plain Persian with Persian digits: minutes available per day/week (home + in-class slots) until Konkur 1406/05/30, minutes needed for pass 1 per subject (pages × min/page, videos, tests), reserved minutes for passes 2-4 and reviews, and resulting passes that fit; updates live when settings change. Numbers come from the engine, same functions as the plan (no separate estimate). Unit test that screen numbers == engine numbers.
56. (user 17:29) Highly graphic SVG/vector icons for block status: کامل، ناقص، نخواندم. Distinct shapes + colors (not color-only), filled/gradient, consistent with row 49 icon set, dark-mode contrast ≥4.5:1, used on block card, day-end, widget. Screenshot.
57. (user 17:30) Colored, animated, graphic vector icons everywhere: every screen, widgets, notifications. Platform limits: status-bar small icon must be single-color silhouette (Android rule); notification large icon / content can be colored but not animated; widgets (RemoteViews) colored static, animation not supported reliably. In-app: AnimatedVectorDrawable / Compose animations, respect system "remove animations" setting.
