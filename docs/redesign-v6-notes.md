# صفر تا فرهنگیان — Redesign v6 notes (branch `redesign/v6-minimal`)

## 1. Inventory of the OLD navigation (main @ f89a9d2, v5.0-b50)

### Bottom tabs (5)
| Tab | Screen |
|---|---|
| امروز TODAY | `TodayScreen` (sections HERO, NEXT_LESSON, DAILY_GOAL, WEEK, QUICK, UPCOMING + "شخصی‌سازی این صفحه") |
| دروس SUBJECTS | `SubjectsScreen` → `SubjectDetailScreen` → `ChapterScreen` → `LessonReaderScreen`; jargon row at bottom of subject |
| تمرین PRACTICE | `PracticeScreen` (review hero, quiz, flashcards, exam archive, diagnostic) |
| ابزارها TOOLS | `ToolsHubScreen` (4 groups, 17 rows) |
| من ME | `ProfileScreen` (stats, saved, progress, planner, tools, settings, quick theme/reading-size/start-stage) |

### Routes (`Route`)
Subject, Chapter, Lesson, Review, Flashcards(subj?), Quiz(subj?), PickSubject(quiz|flash), Saved, Tools, Tool(ToolId, arg)

### ToolId destinations (via `ToolHost`)
PLANNER (args: –, weekly, roadmap), DAILY_PLAN, ROADMAP, PATH_100, LABS, LEXICON, LIBRARY, COUNSELING, ALL_LESSONS,
HISTORY_VAULT, PROGRESS_REPORT, DIAGNOSTIC, EXAM_ARCHIVE, ADVANCED_SETTINGS, JARGON(subject)

### Old Tools hub rows
برنامه‌ریز هوشمند · برنامهٔ هفتگی · کارهای روزانه · نقشهٔ راه ۱۴۰۶ · مسیر ۱ تا ۱۰۰ · نقشهٔ راه هوشمند ·
سنجش سطح · آزمون‌های کنکور و نهایی · گزارش پیشرفت · کتاب‌های درسی · همهٔ درس‌ها · واژگان و شعر ·
واژه‌نامهٔ ساده · سلسله‌های تاریخ · آزمایشگاه یادگیری · مشاوره · تنظیمات

### Labs (InteractiveLabsScreen) internals
modes: کارگاه‌ها / نمودارها / نکات رتبه‌ها / لغت و اشعار; labs 0..7: نکات حفظی، عروض، ریاضی، صرف عربی (+ راهنمای عربی از صفر)،
گرامر انگلیسی (+ راهنمای انگلیسی از صفر)، منطق، اقتصاد/علوم انسانی، تراز فرهنگیان

### Old Settings (one long list + sub pages)
MAIN: theme mode(+مشکی), شخصی‌سازی ظاهر›, پالت›, رنگ پویا, زبان, فونت›, اندازهٔ متن, ضخامت, اعداد, جدول‌ها, پیش‌نیازها,
نکات حفظی, کاهش حرکت, حساب گوگل, تنظیمات پیشرفته›, بازنشانی
ADVANCED: فاصلهٔ پاراگراف، فاصلهٔ خطوط، پررنگ کل متون، تراز متن، هایلایت(+رنگ)، خط زیر(+رنگ)، اعراب رنگی(+پالت)، حافظهٔ موقت، APK، عیب‌یاب›
PERSONALIZE: رنگ تأکیدی، همهٔ پالت‌ها›، مشکی خالص، گرادیان، گوشه‌ها، تراکم، برچسب نوار، نوار شناور، فونت و اندازه› (dup)،
اندازهٔ متن (dup)، سطح انیمیشن، تصاویر برداری، پس‌زمینه، لرزش، هدف روزانه، ترتیب/نمایش بخش‌های امروز، بازنشانی چیدمان، بازنشانی همه
PALETTE, FONT, DIAGNOSTICS pages
Duplicates found: اندازهٔ متن ×2، فونت ×2، پالت ×2، مشکی خالص ×2 (segment + switch)، کاهش حرکت ≈ سطح انیمیشن «خاموش»، حالت نمایش ×2 (Settings + من)

## 2. NEW structure (v6)

Bottom nav (4, HorizontalPager, RTL-correct swipe, bar synced): **امروز / دروس / ابزارها / من**

- **امروز**: header (greeting, «امروز», ring→مسیر ۱ تا ۱۰۰, streak + lessons pills) → ادامهٔ مسیر (next lesson) →
  پیش از شروع (memorize-before card → LessonMemorize) → امروز در یک نگاه (goal→کارهای روزانه, review→مرور) → هفتهٔ من →
  دسترسی سریع (برنامه‌ریز, تمرین و آزمون) → در ادامهٔ مسیر (+مسیر ۱ تا ۱۰۰) → «چیدمان این صفحه» (→ Settings/HOME_NAV)
- **دروس**: search, tiles [قسمت‌های حفظی → Memorize hub] [منابع درسی → Resources], subject list by group.
  - Subject detail: progress card, GroupCard [قسمت‌های حفظی این درس → Memorize(subject)] [ابزارها و منابع این درس → SubjectTools(subject)], chapters/lessons.
  - SubjectTools(subject): حفظی، فلش‌کارت درس، آزمون درس، واژه‌نامهٔ درس، کتاب درسی PDF (filtered), + subject lab/vault:
    fonoon→عروض lab + lexicon · farsi→lexicon · arabic→lab 3 · english→lab 4 · math→lab 2 · philosophy→lab 5 ·
    economics/sociology/psychology/geography→lab 6 · history→history vault · farhangian→lab 7 (تراز)
  - Resources: حفظی، نکات حفظی lab 0، واژه‌نامهٔ کل، کتاب‌های درسی، آرشیو همهٔ درس‌ها، آزمایشگاه کامل، واژگان و شعر، سلسله‌های تاریخ
- **ابزارها**: hero «تمرین و آزمون» (→ Route.Practice = old Practice tab), تمرین سریع (مرور، آزمون کوتاه، فلش‌کارت، کنکور و نهایی، سنجش سطح),
  برنامه‌ریزی و مسیر (برنامه‌ریز هوشمند [contains today/weekly/smart-roadmap sections], کارهای روزانه و تقویم, نقشهٔ راه ۱۴۰۶, مسیر ۱ تا ۱۰۰),
  حفظ، منابع و راهنما (قسمت‌های حفظی, منابع درسی, مشاوره)
- **من**: profile + 4 stats, نشان‌شده‌ها, گزارش پیشرفت, تنظیمات, حالت نمایش (→ Settings/APPEARANCE)
- **Settings**: main page = 7 categories → sub-pages
  - ظاهر و نمایش: حالت (خودکار/روشن/تیره/مشکی), رنگ‌ها + همهٔ پالت‌ها›, رنگ پویا, گرادیان, گوشه‌ها, تراکم, تصاویر برداری, پس‌زمینه
  - متن و خواندن: فونت›, اندازهٔ متن برنامه, اندازهٔ متن درس (از «من»), ضخامت, پررنگ کل, فاصلهٔ خطوط, فاصلهٔ پاراگراف, تراز, جدول‌ها, زبان, اعداد
  - درس و مطالعه: نقطهٔ شروع مسیر (از «من»), هدف روزانه, پیش‌نیازها, نکات حفظی, هایلایت(+رنگ), خط زیر(+رنگ), اعراب رنگی(+پالت)
  - صفحهٔ امروز و نوار پایین: ترتیب/نمایش بخش‌ها (+ بخش تازهٔ حفظی), بازنشانی چیدمان, برچسب تب‌ها, نوار شناور
  - حرکت و لمس: سطح انیمیشن (= کاهش حرکت در «خاموش»), لرزش
  - حساب و همگام‌سازی: ورود/خروج گوگل
  - داده، پشتیبان و عیب‌یابی: حافظهٔ موقت, APK, ثبت خطا›, بازنشانی شخصی‌سازی, بازنشانی همه
- **New: قسمت‌های حفظی** (`MemorizeScreens.kt`, data `data/memorization/MemorizationCatalog.kt`)
  - Hub (per subject group) · Subject page (authored essentials + golden codes + flashcards link + per-lesson list by chapter) ·
    Lesson page (goldenFormulas, glossary, keyPoints≤8, step memoryTricks, AdvancedMnemonicEngine code) with «شروع مطالعه»
  - Entry points: دروس tile, subject detail row, SubjectTools, Resources, Tools hub, Today card, lesson header bulb icon

## 3. Reachability checklist (old destination → new path)
| Old destination | New path | ✓ |
|---|---|---|
| Tab امروز | Tab امروز | ✓ |
| Tab دروس / Subject / Chapter / Lesson | Tab دروس → درس → فصل → درس | ✓ |
| Tab تمرین (PracticeScreen) | ابزارها → «تمرین و آزمون» (Route.Practice); امروز → دسترسی سریع | ✓ |
| Tab ابزارها | Tab ابزارها | ✓ |
| Tab من | Tab من | ✓ |
| Review | ابزارها → مرور هوشمند; امروز → مرور امروز; Practice hero | ✓ |
| Flashcards (all / subject) | ابزارها → فلش‌کارت → PickSubject; درس → ابزارها → فلش‌کارت درس; حفظی درس → مرور با فلش‌کارت | ✓ |
| Quiz (all / subject) | ابزارها → آزمون کوتاه; درس → ابزارها → آزمون درس | ✓ |
| PickSubject quiz/flash | ابزارها → آزمون کوتاه / فلش‌کارت | ✓ |
| Saved | من → نشان‌شده‌ها | ✓ |
| Route.Tools (hub as page) | removed as a dead route (nothing pushed it); the same hub is the ابزارها tab | ✓ |
| PLANNER (+weekly, +roadmap sections) | ابزارها → برنامه‌ریز هوشمند (section tabs inside); امروز → برنامه و نقشهٔ راه | ✓ |
| DAILY_PLAN | ابزارها → کارهای روزانه و تقویم; امروز → هدف امروز | ✓ |
| ROADMAP | ابزارها → نقشهٔ راه ۱۴۰۶ | ✓ |
| PATH_100 | ابزارها → مسیر ۱ تا ۱۰۰; امروز → حلقهٔ پیشرفت / «مسیر ۱ تا ۱۰۰» | ✓ |
| LABS (all 8 labs + 4 modes) | دروس → منابع درسی → آزمایشگاه یادگیری; per subject via SubjectTools (lab index) | ✓ |
| LEXICON | دروس → منابع → واژگان و شعر; فنون/فارسی → ابزارهای درس | ✓ |
| LIBRARY | دروس → منابع → کتاب‌های درسی; هر درس → کتاب درسی (فیلتر شده) | ✓ |
| COUNSELING | ابزارها → مشاوره و روش مطالعه | ✓ |
| ALL_LESSONS | دروس → منابع → آرشیو همهٔ درس‌ها | ✓ |
| HISTORY_VAULT | دروس → منابع → سلسله‌های تاریخ; تاریخ → ابزارهای درس | ✓ |
| PROGRESS_REPORT | من → گزارش پیشرفت | ✓ |
| DIAGNOSTIC | ابزارها → سنجش سطح; Practice page | ✓ |
| EXAM_ARCHIVE | ابزارها → کنکور و امتحان نهایی; Practice page | ✓ |
| ADVANCED_SETTINGS | من → تنظیمات; امروز → چیدمان این صفحه | ✓ |
| JARGON (all / subject) | دروس → منابع → واژه‌نامهٔ ساده; درس → ابزارها → واژه‌نامهٔ ساده | ✓ |
| Every old Settings option | see section 2 Settings mapping (all present, duplicates merged into one control) | ✓ |
| من quick: theme / reading size / start stage | Settings → ظاهر / متن و خواندن / درس و مطالعه | ✓ |
| Lesson hierarchy | دروس → درس → کتاب/پایه (Route.Book) → فصل → درس، با breadcrumb «درس › کتاب» در سرصفحه‌ها | ✓ |
| «جامع» lessons of one book | grouped under that book as the first chapter «مرور جامع و جمع‌بندی کتاب» (isOverviewLesson; per book) | ✓ |
| 174 never-wired lessons (548 unique lessons in total with the row below after de-duplicating by id; 29 files: Negaresh*, Gap*, Site*, StudyMethods*, Dini3Completion, EconomicsCompletion, Grade10Defa) | دروس → منابع درسی → کتابخانهٔ تکمیلی → قفسه → پایه → درس (Route.Shelf) | ✓ |
| 407 subject-filtered lessons (نگارش، هنر، کار و فناوری، رسانه/محیط زیست/خانواده، آمادگی دفاعی، روش مطالعه) | same: کتابخانهٔ تکمیلی (kept out of the exam subject list on purpose; regression test still enforces it) | ✓ |
| persian_internet_konkoor_gems | **stays under فرهنگیان** (not moved): its book folder depends on the raw subject id, so it is shown as an overview item in that book's first chapter «مرور جامع و جمع‌بندی کتاب» (OVERVIEW_IDS in CalmCurriculum.kt; SubjectAssignmentFixes leaves it alone) | ✓ |
| Memorization (all subjects) | دروس → قسمت‌های حفظی (hub, subject, lesson, search, «حفظ شد» persisted); entry points listed in §2 | ✓ |
| Lesson content (curriculum .kt) | untouched; `git diff main -- app/src/main/java/com/example/data/curriculum` is empty | ✓ |

## 4. Status log
- baseline screenshots run on first push (workflow only)

- 83f7a94: on-disk v6 work committed; Build Android APK green (run 45904688062), APK 25,255,050 bytes (24.09 MiB) vs 25.30 MB before.
- memo coverage: 18,097 memorization items across 21 subjects; keyword audit 7 suspects, all false positives (0 moved by keyword).
- 2c09aae: supplementary library, overview grouping, (gems were briefly moved to philosophy here; reverted in 842d5c9 — they stay under فرهنگیان in «مرور جامع»), emulator workflow now installs the minified release APK (same key) + tablet/landscape/AMOLED/dynamic.
