# engine-fix-01 (user patch) — evaluated on a copy of wD (/workspace/work/par/wE), 2026-12-05

Patch: /workspace/files/uploads/engine-fix-01-419d341e353a.patch (made against an older V9Prereq.kt, 2026-12-04 09:56).
`patch` is not installed; applied with `git apply -p1 --reject`:
- Planner.kt place() hunk: applied cleanly (offset +34).
- V9Prereq.kt: hunk 1 (import floor) OK; hunk 3 (floor not round) OK (offset +18);
  hunk 2 REJECTED — already present in wD in equivalent form (`p.minutes <= room + 0.5` in the `own` filter, fix-B);
  hunk 4 REJECTED (context changed by fix-C give-up block) — ported by hand: bridge only if room >= 5; `others` by identity;
  trim refilled block to its slot. Port differences: trims only the refilled portions (j >= keep.size, never kept own content);
  bridge reviews give no minutes back (never taken from the queue); un-marks keyDone for a lesson no longer fully read.
  Ported diffs: fix01_ported_V9Prereq.diff, fix01_ported_Planner.diff.

Result: full engine suite OK (191 tests), EXIT=0 (logsE_fix01.log). ROW9 on/before reading 0 at all rows; PREREQ violations 0
at 120–720; INV I1 (day within budget) pass 4599 fail 0 and INV I7 (minute-exact/no overlap) pass 2628 fail 0 — identical
before and after (both already 0 failures), so no measurable over-budget/overlap effect on these profiles.

Pass-1 coverage LOWER in some hours rows (vs baseline gradle run of the same wD engine, rel_base/v9_hours_table.md):
- 240 +120: 68.1 % → 68.0 %
- 360 +60: 72.7 % → 72.6 % (lesson tests 1–3 d 133/140 (1) → 136/140 (0), better)
- 480 +0: 81.7 % → 81.6 %
- 480 +60: lesson tests 1–3 d 179/181 → 177/181 (coverage 83.9 % both)
- 720 +0: lessons fully read 329 → 328 (coverage 90.1 % both)
- INV I6 60′ p1 0.236 → 0.235; 480′ 0.817 → 0.816
- ROW9 600′ gaps {1=146,2=39} → {1=147,2=38} (in-gap 190/192 both)
Decision per rule («not lower at any hours row»): NOT included in the release. /workspace/konkur engine = wD engine.
