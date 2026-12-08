# Konkur Ensani Planner (کنکور انسانی ۱۴۰۶ + فرهنگیان) — shared spec

User: the user (Persian speaker). Wants a native Android app (Kotlin) + full source + APK. No web app.
Target: humanities (علوم انسانی) Konkur 1406 candidates + Farhangian University (دانشگاه فرهنگیان) applicants.
Books: grade 12 = 1405-1406 edition, grade 11 = 1404-1405 edition, grade 10 = 1403-1404 edition (as user stated; if a newer edition exists note it). Source of truth: chap.sch.ir.

## Data files (written by research agents, consumed by app as assets)
/workspace/konkur/data/books.json  — list of books:
 {id, title_fa, grade(10|11|12), code, edition_year("1405-1406"), chap_url (book page on chap.sch.ir), pdf_url,
  pdf_pages (int, counted from PDF), content_pages(int), konkur_subject (one of subject ids), is_final_exam (bool, امتحان نهایی),
  lessons:[{n, title_fa, start_page, end_page, pages, difficulty(1-5), sections:[{type: "darsname"|"kar_dar_kelas"|"tamrin"|"fa'aliat"|"khodarzyabi"|"motale_azad"|"other", start_page,end_page, must_read(bool), note_fa}], minutes_by_level:{"very_weak":m,"weak":m,"medium":m,"good":m,"excellent":m}, konkur_weight(1-5), notes_fa}]}
/workspace/konkur/data/exam.json — {konkur_date_estimate_jalali, konkur_date_estimate_gregorian, source_urls[], subjects:[{id,title_fa, books:[book ids], konkur_questions, konkur_minutes, coefficient_ensani, coefficient_farhangian_or_null, final_exam_weight_note_fa}], farhangian:{booklet_subjects:[...], notes_fa, sources[]}, final_exams:{dates_estimate, sabeghe_weight_note_fa}, past_konkur_booklets:[{year, label, ...}] }
/workspace/konkur/data/holidays.json — Iranian official holidays 1404-07-01 .. 1406-06-31: [{jalali "1405/01/01", gregorian "2026-03-21", title_fa}]
/workspace/konkur/data/methodology.json — review intervals (spaced repetition), daily test counts by level & phase (تالیفی vs کنکوری), phases (پایه، جمع‌بندی، نوروز طلایی، ...), break rules (pomodoro by level), with sources.

## Toolchain (sandbox is aarch64!)
JDK17: /workspace/konkur/toolchain/jdk-17.0.21.1+2 ; ANDROID SDK: /workspace/konkur/toolchain/sdk (platforms;android-34, build-tools 34.0.0 with ARM aapt2 swapped in at sdk/build-tools/34.0.0/aapt2).
Network for Java/Gradle: run `python3 /workspace/konkur/toolchain/localproxy.py &` inside the same shell command (it is an unauthenticated local proxy on 127.0.0.1:3128 that chains to the sandbox proxy), and set in gradle.properties: systemProp.http(s).proxyHost=127.0.0.1, proxyPort=3128. Kill it at end of command.
Gradle: set android.aapt2FromMavenOverride=/workspace/konkur/toolchain/sdk/build-tools/34.0.0/aapt2 in gradle.properties.
Long builds: use shell background=true.
