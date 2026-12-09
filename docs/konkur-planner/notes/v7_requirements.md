# v7 full requirement list (user: ship ONLY when everything is complete — no partial delivery)

Previous worker app-v7c crashed at ~16:57 without a report. Its file edits on disk survived (focus/*, ToneCenter.kt, NotifCard/NotifRender/NvIds, ic_stat_*.xml, nv_* layouts/drawables). Audit them; do not assume they work.

## A. Notifications (top priority)
1. ONE notification at a time, one channel/group; no duplicates stacking.
2. Buttons respond on FIRST tap (root-cause and report): no per-second re-post (Chronometer, notify only on state change); unique PendingIntent requestCodes per chain+action, FLAG_IMMUTABLE|FLAG_UPDATE_CURRENT; no trampolines on Android 12+ (BroadcastReceiver+goAsync or direct activity PI); exact click targets; optimistic update. Unit test: distinct PIs, no per-second notify.
3. NO praise and NO «تمام شد» before user taps «خواندم». End-of-block: neutral «وقت این جلسه تموم شد · خوندی؟» with exactly 3 buttons «خواندم» / «ناقص» / «نخواندم». Praise (non-repeating) only after خواندم as a short update. ناقص → short follow-up. Remove +۱۰/+۱۵/+۳۰ row; extension only in running notification as «۵ دقیقه بیشتر». Test: no praise string reachable without DONE.
4. Layout: right-aligned RTL, shared right edge, one-line body, no ghost clock, alignment setting right/centre/left default right; strongly graphical with sunrise/moon backgrounds; 20–30 selectable styles with live preview. Short text, no parentheses, no teacher/course names.
5. Wake/bed notifications; «آرام»/«شدید» modes.
6. STATUS-BAR SMALL ICON: currently a tiny ‖ pause-looking glyph, same for all types (user screenshot /workspace/files/uploads/1000009278-f3b6e26b1702.jpg). Must be distinct per type: study=open book, break=cup, review=circular arrow over book, wake=sun, bed=moon, test (تست)=answer sheet with checked bubble, mock exam (آزمون)=stopwatch over sheet — clearly distinct at 24dp. Test asserting each type maps to a distinct drawable.
7. ICON QUALITY extremely high: hand-authored VectorDrawable, 24-unit grid, consistent bold strokes (≥2dp), rounded caps, pure white silhouettes for status bar, nothing that collapses at 24px. Adaptive launcher icon with foreground+background+monochrome (themed) layer. Background art vector or ≥xxxhdpi, no banding. Render every icon at 24px, 72px, 1x and 4x into dist/v7-screens/ and LOOK at them.

## B. Distraction blocker + hard lock
8. Editable block list prefilled: com.instagram.android, com.twitter.android (+X variants), org.telegram.messenger (+variants), com.openai.chatgpt, Gemini/bard. Full-screen RTL block screen during study blocks: current block, countdown to break, non-repeating line, «برگرد سر درس». Breaks free. «۵ دقیقه آزاد» per day. 30-second hold. Daily attempts/minutes saved in report, never shaming. Accessibility step in permissions wizard with Samsung guidance.
9. «قفل سخت»: no exit during blocks; block web versions in browsers (instagram.com, x.com, twitter.com, web.telegram.org, chatgpt.com, gemini.google.com); block Settings pages that would disable it (app info, accessibility, Digital Wellbeing); Device Admin against uninstall; disabling/editing only after 24h cooldown, never during a block; calls/SMS/clock always allowed; survives reboot (BOOT_COMPLETED). Tests for cooldown and blocking.

## C. Tone
10. Opt-in tone «آرام / جدی / تند», default آرام. تند = blunt reality checks (days to 1406/05/30, skipped minutes today/week), show user's own written reason back. Pool ≥60 lines, no repeats, escalation on consecutive نخواندم, reset after خواندم; two bad days → calm check-in. NO insults, humiliation, or self-harm content.

## D. Reviews (engine)
11. Day+1 review never dropped; missed review carries to next day; reviews start only after reading is actually done; each lesson shows next review date in «همه‌ی درس‌ها»; «مرورهای امروز» section; review notification «مرور درس X · ۱۵ دقیقه».
12. Setting «تعداد مرور: عادی / زیاد / خیلی زیاد», default زیاد: 0,1,2,4,7,12,20,35,60,90 then every 45 days until konkur. خیلی زیاد adds 3 and 15, repeats every 30. عادی = V6 (0,1,4,10,21,45). Keep −14/−3 before finals. Short active reviews (10–15 min early: write 3 points from memory then check; later 15–20 min with ~10 tests). Group per subject. Cap ~35% of study time; merge oldest intervals, never drop +1/+2.
13. BUG: Planner.kt ~line 735 `u.pass == 2 -> intervals.filter { it == 7 }` gives second-pass lessons zero reviews. Fix. Test: every read lesson gets ≥8 reviews before 1406/05/30 under زیاد.
14. Engine test `everySubjectEveryWeek` currently fails (the user 25/34 weeks, needs 26). Fix so all engine tests pass.

## E. Standing rules
Persian RTL, Persian digits. Konkur 1406/05/30, finals Khordad 1406. General subjects نهایی-only. the user very weak: slow ramp, simple. No invented quotes/verses/percentages. Warnings/encouragement never repeat. Break times to the minute.

## F. Delivery gate
- `bash build_app.sh :app:testReleaseUnitTest --offline` green, `assembleRelease` green, `KC_OUT=/tmp/kc7 bash kc.sh all` 0 failures.
- PNGs (light + dark) of every notification state, block screen, settings, icons in dist/v7-screens/; review them yourself.
- Do NOT run make_dist.sh v7 — the main agent does that after checking. Write a status table to notes/v7_status.md: each item 1–14 = done / partial / not done, with the test name proving it.
