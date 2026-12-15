# MyAppCfu — نقشهٔ ادغام صفحه‌ها (Merge Plan)

Branch analysed: `visuals-on-main` @ `d2579195` (v58.3). Read-only analysis; nothing committed or pushed.
Hard rules respected: **nothing is removed** (every feature/setting/content stays reachable — moving into a tab/segment/menu is fine); **no logic or number changes**; UI only.

Paths below are relative to `app/src/main/java/com/example/` (app) or `planner/src/main/java/ir/konkur/planner/` (planner module).

---

## Part 1 — Full inventory

### 1.1 Bottom tabs (`ui/calm/CalmApp.kt` → `enum CalmTab`, pager in `CalmApp`)
| # | Label (user sees) | Composable / file | Notes |
|---|---|---|---|
| T1 | امروز | `TodayScreen` — `ui/calm/TodayScreen.kt` | Cards: header ring (→ مسیر ۱ تا ۱۰۰), برنامهٔ امروز card (`KonkurTodayCard` when planner active → jumps to tab T2; else `TodayPlanCard`), درس بعدی (`NextLessonCard`; when finished → تمرین و آزمون), پایهٔ لازم hint (→ پایه‌های لازم), WeekCard (streak/minutes/goal), KonkoorSubjectsProgress (→ subject / دروس), `MemorizablesQuickCard` (→ حفظ‌کردنی‌ها / حفظ‌کردنی‌های این درس), StudyInsightsCard, «سطح شروع» chip |
| T2 | برنامه‌ی امروز | `SmartPlannerAndRoadmapScreen(initialSection=0)` — `ui/calm/SmartPlannerAndRoadmapScreen.kt` | Has its OWN 6-segment switcher (`PlannerSectionSwitcher`) when planner module available (Android 8+): **امروز · درس‌ها و پیشرفت · آزمون و ابزار · نقشهٔ راه ۱۴۰۶ · هفتگی و ضرایب · تنظیمات برنامه**. Segments 1/3/4/6 render `ir.konkur.planner.ui.KonkurPlannerSection` (planner NavHost, ~50 routes). Below Android 8: 3 segments برنامهٔ امروز / نقشهٔ راه ۱۴۰۶ / هفتگی و ضرایب (+ LiveFocusTimerStripCard, personal tasks, configurator). |
| T3 | دروس | `SubjectsScreen` — `ui/calm/SubjectsScreens.kt` | Search box + results; Farhangian hero card; «پایه‌های لازم» card; subject groups (نهایی ویژه، دارای نهایی، groups, اختیاری); «کتابخانهٔ اختیاری» row |
| T4 | ابزارها | `ToolsHubScreen(asTab=true)` — `ui/calm/ToolsHub.kt` | 2 big tiles + 2 sections (see 1.2) |
| T5 | من | `ProfileScreen` — `ui/calm/ProfileScreens.kt` | نشان‌شده‌ها · گزارش پیشرفت · تنظیمات |

Keypad «حالت هانوفر» numeric shortcuts map to these 5 tabs (`ui/keypad/KeypadMode.kt`) — any tab merge must remap them.

### 1.2 «ابزارها» tab contents (`ToolsHub.kt`)
| Label | Route → Composable | Reached also from |
|---|---|---|
| تمرین و آزمون (tile) | `Route.Practice` → `PracticeScreen(asPage)` `ui/calm/PracticeScreens.kt` | Today «تمام شد» card; `AppTab.PRACTICE` from old roadmap |
| حفظ‌کردنی‌ها (tile) | `Route.Memorize(null)` → `MemorizeHubScreen` `ui/calm/MemorizeScreens.kt` | Today memo quick card |
| کارهای روزانه و تقویم | `ToolId.DAILY_PLAN` → `StudyPlannerAndFarhangianScreen` (`ui/screens/PracticeAndPlannerScreen.kt`, tabs «برنامه امروز و کارها» / «تقویم هوشمند») | **shown only below Android 8**; on 8+ redirects to tab T2. Also from planner fallback «تقویم» buttons |
| نقشهٔ راه ۱۴۰۶ | `ToolId.ROADMAP` → `MasterKonkoorRoadmapScreen` (20-step tool) `ui/screens/MasterKonkoorRoadmapScreen.kt` | T2 fallback «نقشهٔ راه» segment → «درخت قدیمی» link |
| مسیر ۱ تا ۱۰۰ | `ToolId.PATH_100` → `LearningPathScreen` `ui/screens/LearningPathScreen.kt` | Today header ring; T2 roadmap segment |
| منابع و ابزارهای درسی | `Route.Resources` → `StudyResourcesScreen` (ToolsHub.kt) | (comment says «زیر دروس» but the only door is here) |
| مشاوره و روش مطالعه | `ToolId.COUNSELING` → `CounselingAndMentorshipScreen` `ui/screens/CounselingAndMentorshipScreen.kt` (contains `AiTutorCard` + `ComprehensiveStudyResourcesHubCard` book list + articles) | old roadmap `AppTab.COUNSELING` |
| (hidden) برنامه‌ریز هوشمند | `ToolId.PLANNER` | `.takeIf{false}`; redirects to T2 |

### 1.3 «منابع و ابزارهای درسی» (`StudyResourcesScreen`)
| Label | Route → Composable |
|---|---|
| جمع‌بندی نکات حفظی و رمزها | `Tool(LABS,"0")` → `InteractiveLabsScreen` lab #1 |
| واژه‌نامهٔ ساده | `Tool(JARGON,"all")` → `SimpleJargonDictionaryCard` |
| کتاب‌های درسی (PDF) | `Tool(LIBRARY)` → `LibraryAndResourcesCatalogView` (`ui/components/TextbookPdfCatalogAndViewer.kt`) |
| آرشیو همهٔ درس‌ها | `Tool(ALL_LESSONS)` → `AddedLessonsScreen` (search all lessons) |
| مسیر مرحله‌ای کنکور ۱۴۰۶ | `Tool(STAGED_PATH)` → `StagedLearningPathScreen` `ui/calm/StagedPathScreen.kt` |
| آزمایشگاه یادگیری | `Tool(LABS)` → `InteractiveLabsScreen` — 4 modes: کارگاه‌ها (8 labs: ۱ نکات حفظی، ۲ عروض، ۳ ریاضی، ۴ صرف عربی، ۵ گرامر انگلیسی، ۶ مربع تقابل، ۷ فرمول اقتصاد، ۸ تخمین تراز فرهنگیان) · نمودارها · نکات رتبه‌ها · لغت و اشعار |
| واژگان و شعر | `Tool(LEXICON)` → `ComprehensiveLexiconAndPoetryHubCard` — **identical to labs mode «لغت و اشعار»** |
| سلسله‌های تاریخ | `Tool(HISTORY_VAULT)` → `HistoryDynastyMemoryVault` |

### 1.4 Practice / review / quiz / exam screens
| Label | Composable / file | Reached from |
|---|---|---|
| تمرین و آزمون (hub) | `PracticeScreen` PracticeScreens.kt | ابزارها tile; Today |
| مرور هوشمند امروز (spaced review) | `Route.Review` → `ReviewScreen` | Practice hero button; T2 fallback SPACED_REVIEW slot |
| آزمون کوتاه | `PickSubject(forQuiz=true)` → `PickSubjectScreen` (SubjectsScreens.kt) → `QuizScreen` | Practice; T2 fallback slots |
| فلش‌کارت | `PickSubject(false)` → `FlashcardScreen` | Practice |
| کنکور و نهایی → «سالن آزمون» | `Tool(EXAM_ARCHIVE)` → `ui/exam/ExamHubScreen` (+`ExamSessionScreen`, `ExamResultScreen`, `ExamReviewScreen`, `NahaeeHubScreen`/`NahaeePaperScreen`) | Practice; T2 fallback mock slots; PATH_100; weekly segment |
| آرشیو قدیمی (button in سالن آزمون) | `Tool(EXAM_ARCHIVE,"legacy")` → `PracticeLeitnerAndQuizScreen` (PracticeAndPlannerScreen.kt) — 6 tabs: آزمون‌های کنکور · سوالات تمرینی · امتحانات نهایی · تعیین سطح از صفر · جدول پوشش منابع · فلش‌کارت‌ها (لایتنر ۵ خانه) | only that button |
| سنجش سطح | `Tool(DIAGNOSTIC)` → `DiagnosticFlowScreen` | Practice; first-run onboarding «سنجش سطح» |
| گیر کرده‌ام (stuck) | `StuckOnTopicSheet` (StuckOnTopic.kt) | inside LessonReader and PracticeScreen |
| حفظ کن / recall + mini-check | `FinishedSection` / recall cards in `LessonReader.kt` | end of each lesson |
| Planner: کارنامه‌ی آزمون‌ها | planner `report_cards` (V14Report.kt) | T2 › آزمون و ابزار |
| Planner: تست زمان‌دار (پاسخ‌برگ) | `answer_sheet` → `AnswerSheetScreen` | same |
| Planner: دفتر غلط‌ها | `wrongs`/`wrong_add` (V14Notebook.kt) | same |
| Planner: کارت‌های حفظی | `flash`/`flash_review` (V14Flash.kt) | same + TestsHub Leitner card |
| Planner: چقدر بلدم | `mastery` → `MasteryEditScreen` | same |
| Planner: تست بعدی / آزمون جامع / لایتنر cards | `TestsHub` (V13Hubs.kt) → `focus/{id}` | same |

### 1.5 Memorize family (حفظی‌ها)
| Label | Composable | Reached from |
|---|---|---|
| حفظ‌کردنی‌ها (all subjects, search) | `MemorizeHubScreen` | ابزارها tile; Today quick card |
| حفظ‌کردنی‌های {درس} | `SubjectMemorizeScreen` | hub rows; `SubjectMemorizablesCard` on subject page |
| فلش‌کارت‌های {درس} (memo) | `LessonMemorizeScreen(SCOPE_FLASH+id)` | subject memorize |
| حفظ‌کردنی‌های این درس | `LessonMemorizeScreen` | LessonReader top icon; hub «پیش از درس بعدی‌ات»; Today card; `MemorizeBeforeCard` |
| دفترچهٔ حفظی کتاب‌ها (جدول و شکل) | `Route.MemoBook` → `MemoBookScreen` (MemoBookScreens.kt) incl. `MemoFlipDeck` self-test | `MemoBookEntryCard` inside hub and lesson memorize |
| جمع‌بندی نکات حفظی و رمزها | labs lab #1 | منابع |

### 1.6 Lessons / lists
| Label | Composable | Reached from |
|---|---|---|
| درس (subject) › کتاب › فصل › درس | `SubjectDetailScreen` › `BookScreen` › `ChapterScreen` › `LessonReaderScreen` (+ `GlossarySheet` in-lesson glossary, «با شکل ببین», bookmark, sections list) | دروس, Today, many |
| پایه‌های لازم | `FoundationsScreen` | دروس card; Today hint «همه» |
| کتابخانهٔ اختیاری | `OptionalLibraryHubScreen` / `OptionalLibrarySectionScreen` (SupplementaryScreens.kt) | دروس bottom row |
| نشان‌شده‌ها | `SavedLessonsScreen` | من |
| آرشیو همهٔ درس‌ها | `AddedLessonsScreen` | منابع (duplicates دروس search) |
| همهٔ دروس با هم (ترکیبی) | `PickSubjectScreen` | آزمون کوتاه / فلش‌کارت |
| Planner: همه‌ی درس‌ها | planner `all_lessons` → `AllLessonsScreen` | T2 › درس‌ها و پیشرفت; Leitner card |
| Planner: کتاب‌ها و صفحه‌ها | `books` → `BooksScreen` | T2 › درس‌ها و پیشرفت; planner home quick action «کتاب‌ها» |

### 1.7 Progress / stats / reports
| Label | Composable | Reached from |
|---|---|---|
| Week card, insights, subject progress | TodayScreen cards | T1 |
| گزارش پیشرفت | `Tool(PROGRESS_REPORT)` → Android 8+: **jumps to tab T2 and opens planner `report_week`**; <8: `ProgressDashboardScreen` | من |
| Planner: آمار و نمودار | `stats` → `StatsScreen` (+ `usage`) | T2 › درس‌ها و پیشرفت; depth card; TestsHub |
| Planner: گزارش امروز / گزارش هفته | `report_day` / `report_week` → `ReportScreen` (V5Screens.kt, incl. «از درس‌ها و تمرین‌های داخل اپ») | T2 › درس‌ها و پیشرفت |
| Planner: کارنامه‌ی آزمون‌ها | `report_cards` | T2 › آزمون و ابزار |
| جدول پوشش منابع | legacy archive tab | سالن آزمون › آرشیو قدیمی |

### 1.8 Plan / roadmap / path / time
| Label | Composable | Reached from |
|---|---|---|
| Planner امروز (now/next, ۲۵ دقیقه تمرکز, وقت امروز) | planner `HomeScreen` + `MethodWalkthrough`; `focus/{id}`, `log/{id}` | T2 seg 1 |
| Planner: برنامه‌ی روزها / تقویم | `plan`, `calendar` (PushedTab) | T2 › درس‌ها و پیشرفت |
| نقشهٔ راه ۱۴۰۶ (segment) = **5-phase smart roadmap** | `smartRoadmapSectionItems` (SmartRoadmapAndWeeklyViews.kt) | T2 segment |
| نقشهٔ راه ۱۴۰۶ (tool) = **20-step tool** | `MasterKonkoorRoadmapScreen` | ابزارها; link from segment — **same name, different screens** |
| مسیر ۱ تا ۱۰۰ | `LearningPathScreen` | ابزارها; Today ring; roadmap segment |
| مسیر مرحله‌ای کنکور ۱۴۰۶ | `StagedLearningPathScreen` | منابع |
| هفتگی و ضرایب (7-day table + تخمین تراز + ضرایب) | `weeklyAndCoefficientsSectionItems` (+ SmartTarazAndFocusWidgets.kt) | T2 segment |
| Planner روش خوندن / بخش‌های حذفی | `method_guide`, `exclusions` | T2 › درس‌ها و پیشرفت |
| Planner امتحان نهایی / تاریخ امتحان‌ها | `nahaei` (NahaeiCalc.kt), `exam_dates` | T2 › درس‌ها و پیشرفت |
| Planner اشکال‌ها | `doubts`, `doubt_add` | T2 › درس‌ها و پیشرفت |
| Planner وقتم کافیه؟ / محاسبات / چند دقیقه وقت دارم / وقت کم و دورها / ضریب درس‌ها | `feasibility`, `calc`, `minutes`, `capacity`, `coefficients` | T2 › تنظیمات برنامه |
| تخمین تراز فرهنگیان ۱۴۰۶ | labs lab #8 | منابع › آزمایشگاه |
| SmartProfileConfigurator (هدف، سطح، ساعت…) | SmartPlannerAndRoadmapScreen (fallback <8) | T2 hero |

### 1.9 Settings — app (`ui/calm/CalmSettingsScreen.kt`, من › تنظیمات)
Groups: **ظاهر** (حالت نمایش، رنگ‌ها، رنگ پویا) · **متن و خواندن** (فونت فارسی/فونت از گوشی، اندازهٔ متن درس، اندازهٔ متن برنامه، فاصلهٔ خطوط، اعداد فارسی) · card **فونت عبارات عربی** (`reading/ArabicFontSettings.kt`) · card **فونت شکل‌ها** (`reading/FigureFontSettings.kt`) · card **حالت هانوفر** (`keypad/KeypadMode.kt`) · **درس و مطالعه** (نقطهٔ شروع، هدف مطالعهٔ روزانه، اعراب رنگی، هایلایت، خط زیر نکته، پیش‌نیازها، رمزهای حفظ) · **حرکت و لمس** · **حساب و داده** → legacy `ui/screens/SettingsScreen.kt` pages ACCOUNT «حساب و همگام‌سازی», DATA «داده، پشتیبان و عیب‌یابی» (→ DIAGNOSTICS «ثبت خطا و عیب‌یاب») · `CrashReportSection`.

### 1.10 Settings — planner (T2 › تنظیمات برنامه → `SettingsHub`, `V13Menu.SETTINGS` in V13Hubs.kt)
- برنامه‌ی درس: پروفایل من · ساعت‌های درس · طول جلسه و استراحت · تاریخ کنکور و جابه‌جایی · ضریب درس‌ها · یه مدت دست نگه دار · خواندن داخل مدرسه · سرباز معلم
- وقت تا کنکور: وقتم کافیه؟ · محاسبات · چند دقیقه وقت دارم · وقت کم و دورها
- اعلان و خواب: اعلان‌ها · خواب و بیداری · تمرکز · اعلان‌های نگه‌داشته
- ظاهر: شکل برنامه (note: theme/font = host app; رنگ وضعیت‌ها, نمای برنامه) · فونت و رنگ متن (`TypoScreen`, Persian+Arabic for widgets/notifs, import font) · شکل ویجت‌ها · شکل اعلان‌ها
- پشتیبان و درباره: پشتیبان · درباره
- پیشرفته (collapsed): اعلان، مرور و قفل گوشی (`V7SettingsScreen`: ظاهر اعلان‌ها، لحن پیام‌ها، تعداد مرور، قفل تمرکز، بیداری و خواب) · خواب و کیف کتاب (`v6tools`) · اجازه‌ها · راهنمای ویجت‌ها · استفاده از گوشی · آیه، حدیث و انگیزه · مشاور (`advisor_hub`) · هوش مصنوعی (`llm`)
- Routes with no menu entry but reachable by link: `blocked`, `quotes` (home card), `usage` (stats), `report_new`, `wrong_add`, `doubt_add`, `pause`, `permissions`, `focus/{id}`, `log/{id}`, onboarding.

### 1.11 Guidance / advice
مشاوره و روش مطالعه (+ AI tutor card + resource book list) · planner مشاور · planner روش خوندن · labs نکات رتبه‌ها · planner آیه، حدیث و انگیزه · planner هوش مصنوعی (setting).

### 1.12 First-run / level
`StartLevelOnboarding` (از صفر / بلدم / سنجش سطح) · Today «سطح شروع» chip · Settings «نقطهٔ شروع» · سنجش سطح (Diagnostic) · legacy «تعیین سطح از صفر» · planner «چقدر بلدم» · `KeypadFirstLaunchOffer`.

---

## Part 2 — Duplicates & near-duplicates found

1. **Two «today» tabs**: «امروز» (T1) and «برنامه‌ی امروز» (T2). T1 already shows the planner's sessions (`KonkurTodayCard`) whose button jumps to T2; T2's first segment is also called «امروز».
2. **Planner has a 6-segment app-inside-the-app** in T2 with its own درس‌ها، آزمون، تنظیمات — parallel to tabs دروس، ابزارها›تمرین، من›تنظیمات.
3. **Two practice hubs**: ابزارها›تمرین و آزمون vs T2›آزمون و ابزار; plus a third hidden one (legacy archive, 6 tabs).
4. **Five flashcard/Leitner systems**: Practice فلش‌کارت · planner کارت‌های حفظی · legacy لایتنر · memo «فلش‌کارت‌های {درس}» · memo book flip deck.
5. **Two «نقشهٔ راه ۱۴۰۶»** with different content (5-phase segment vs 20-step tool), plus مسیر ۱ تا ۱۰۰, مسیر مرحله‌ای, پایه‌های لازم, روش خوندن — 6 "path" screens.
6. **Progress in 4 places**: Today cards, من›گزارش پیشرفت (silently switches tab!), planner آمار/گزارش امروز/هفته, کارنامه, legacy جدول پوشش.
7. **Two settings centres** (من›تنظیمات and T2›تنظیمات برنامه), with fonts in ~6 spots (متن و خواندن، فونت عربی، فونت شکل‌ها، فونت و رنگ متن، شکل ویجت‌ها، شکل اعلان‌ها) and «شکل برنامه» whose theme part just says "go to the host app".
8. **Notifications/sleep/focus split across 8 entries**: اعلان‌ها، خواب و بیداری، تمرکز، اعلان‌های نگه‌داشته، اعلان مرور و قفل گوشی (has its own «بیداری و خواب» and «قفل تمرکز»)، خواب و کیف کتاب، اجازه‌ها، شکل اعلان‌ها.
9. **Time/capacity math in 7 places**: وقتم کافیه، محاسبات، چند دقیقه، وقت کم و دورها، ضریب درس‌ها، هفتگی و ضرایب (تراز)، lab ۸ تخمین تراز.
10. **Lexicon twice**: «واژگان و شعر» tool == labs mode «لغت و اشعار»; glossary also as «واژه‌نامهٔ ساده» and in-lesson `GlossarySheet`.
11. **Lesson search twice**: دروس search vs «آرشیو همهٔ درس‌ها»; planner «همه‌ی درس‌ها» is a third list (status/next review).
12. **Memorize in 6 doors**: hub, subject, lesson, memo book, Today card, labs «جمع‌بندی نکات حفظی».
13. **Final exam (نهایی) in 4 places**: planner امتحان نهایی + تاریخ امتحان‌ها, سالن آزمون «بارم‌بندی رسمی و برگهٔ نهایی», legacy «امتحانات نهایی».
14. **Advice in 5 places**: مشاوره، مشاور، روش خوندن، نکات رتبه‌ها، آیه و حدیث (+ AI tutor inside مشاوره, AI setting elsewhere).
15. **Level/starting point in 6 places**: onboarding, Today chip, Settings «نقطهٔ شروع», سنجش سطح, «تعیین سطح از صفر», «چقدر بلدم».
16. «منابع و ابزارهای درسی» is documented as "under دروس" but only reachable from ابزارها.
17. Me›«حساب و داده» and planner «پشتیبان» are two backup areas (different data — app progress vs planner DB).

---

## Part 3 — Proposed merged structure

### Bottom bar: 5 → 4 tabs
**امروز · درس‌ها · تمرین · من**
- «ابزارها» disappears as a tab; each of its items moves to the tab it belongs to (nothing removed).
- «برنامه‌ی امروز» merges into «امروز» as a segment.
- Keypad shortcuts remap to 1–4 (+ keep a key for «برنامه» segment, e.g. 5 → امروز›برنامه).

```
امروز   [ امروز من | برنامه | مسیر | وقت ]
درس‌ها  [ همه | نشان‌شده | پایه‌ها | اختیاری | کتابخانه ]   + search (includes «آرشیو همهٔ درس‌ها»)
تمرین   [ مرور | تست و آزمون | حفظی‌ها | کارت‌ها | نهایی ]
من      پیشرفت · راهنما و مشاور · سطح من · تنظیمات (one page, groups)
```

### Merge items (ranked by confusion removed)

| # | What merges | New name | Where it lives | Effort | Risk |
|---|---|---|---|---|---|
| 1 | Tabs «امروز» + «برنامه‌ی امروز»; T1 cards + planner HomeScreen; KonkurTodayCard stops jumping tabs | **امروز** (segments «امروز من» / «برنامه») | Tab 1 | L | Med-High: pager + `selectTab(PLAN)` callers (ToolHost, TodayScreen, PlannerLaunch pendingRoute from widgets/notifications/quick tile) must point to the segment; keypad map; Android <8 fallback keeps old 3-segment view |
| 2 | Tab «ابزارها» dissolved; its items re-homed (practice/memo → تمرین; roadmap/path → امروز›مسیر; منابع → درس‌ها›کتابخانه; مشاوره → من›راهنما) | — (4 tabs) | — | M | Low-Med: all `Route.Tool` routes stay; only the doors move; update `ToolsHubScreen` callers and keypad |
| 3 | Practice hub + planner «آزمون و ابزار» (TestsHub cards + کارنامه/تست زمان‌دار/دفتر غلط‌ها/چقدر بلدم) + سالن آزمون + legacy archive door | **تمرین** (segments مرور · تست و آزمون · حفظی‌ها · کارت‌ها · نهایی) | Tab 3 | M-L | Med: planner screens open through `PlannerLaunch.openRoute(...)`; legacy archive kept as a row «آرشیو قدیمی» inside «تست و آزمون» |
| 4 | 4 settings centres: من›تنظیمات + planner تنظیمات برنامه + legacy حساب/داده + crash report | **تنظیمات** — groups: ظاهر · فونت و متن · درس و مطالعه · برنامه‌ی درس · اعلان، خواب و تمرکز · گوشی هانوفر · حساب و پشتیبان · پیشرفته | من › تنظیمات (planner segment «تنظیمات برنامه» becomes a link into the same page) | M-L | Med: planner settings screens remain planner composables, opened via route; two backup systems stay separate rows (different data) |
| 5 | Six «path» screens: نقشهٔ راه ۵ فازی (segment), نقشهٔ راه ۲۰ قدمی (tool), مسیر ۱ تا ۱۰۰, مسیر مرحله‌ای, پایه‌های لازم (also stays in درس‌ها), روش خوندن + بخش‌های حذفی | **مسیر** (tabs: ۵ فاز · ۲۰ قدم · ۱ تا ۱۰۰ · ایستگاه‌ها · روش خواندن) — fixes the two-«نقشهٔ راه ۱۴۰۶» name clash per the agreed naming (نقشهٔ راه ۱۴۰۶ = only the 20-step tool; «۵ فاز» = phase view) | امروز › مسیر; Today ring opens tab «۱ تا ۱۰۰» | M | Low: screens unchanged, wrapped in a tab host |
| 6 | Progress: Today summary cards (stay, as summary + «همه» link), من›گزارش پیشرفت (no more tab jump), planner آمار و نمودار، گزارش امروز، گزارش هفته، کارنامه‌ی آزمون‌ها، همه‌ی درس‌ها (planner)، کتاب‌ها و صفحه‌ها، استفاده از گوشی; legacy جدول پوشش منابع | **پیشرفت** (tabs: امروز · هفته · درس‌ها · آزمون‌ها · کتاب‌ها) | من › پیشرفت | M | Low-Med: `ProgressDashboardScreen` stays as the <8 fallback tab |
| 7 | All font/reading settings: متن و خواندن, فونت عبارات عربی, فونت شکل‌ها, planner فونت و رنگ متن, شکل ویجت‌ها, شکل اعلان‌ها, شکل برنامه (رنگ وضعیت‌ها، نمای برنامه), اعراب رنگی/هایلایت/خط زیر | **فونت و متن** (tabs: برنامه · درس · عربی · شکل‌ها · ویجت و اعلان · رنگ وضعیت‌ها) | تنظیمات › فونت و متن | S-M | Low: cards already self-contained (`ArabicFontSettingsCard`, `FigureFontSettingsCard`, `TypoScreen`) |
| 8 | Flashcard systems: Practice فلش‌کارت, planner کارت‌های حفظی + flash_review, legacy لایتنر, memo «فلش‌کارت‌های {درس}», memo book flip deck | **کارت‌ها** (one door, chooser: کارت‌های درس · کارت‌های برنامه · لایتنر · دفترچه) | تمرین › کارت‌ها | M | Med: **separate stores/progress — must not merge data or counts**, only the entry |
| 9 | Memorize: حفظ‌کردنی‌ها hub, per-subject, per-lesson, دفترچهٔ حفظی کتاب‌ها, جمع‌بندی نکات حفظی و رمزها (lab ۱), Today quick card | **حفظی‌ها** (tabs: همه · دفترچهٔ کتاب‌ها · رمزها) | تمرین › حفظی‌ها; lesson icon & subject card still deep-link | S-M | Low |
| 10 | Notifications/sleep/focus: اعلان‌ها, خواب و بیداری, تمرکز, اعلان‌های نگه‌داشته, اعلان مرور و قفل گوشی (V7), خواب و کیف کتاب (V6), اجازه‌ها, راهنمای ویجت‌ها | **اعلان، خواب و تمرکز** (tabs: اعلان · خواب · تمرکز · اجازه و ویجت) | تنظیمات | M | Med: V7Settings duplicates (its «بیداری و خواب», «قفل تمرکز» cards) shown once, both writers keep same prefs — verify by diff that no value changes |
| 11 | Time & weights: وقتم کافیه؟, محاسبات, چند دقیقه وقت دارم, وقت کم و دورها, ضریب درس‌ها, segment هفتگی و ضرایب (تراز), lab ۸ تخمین تراز, configurator | **وقت و ضرایب** (tabs: هفته · وقت تا کنکور · ضرایب و تراز · ۵ دقیقه) | امروز › وقت | M | Low-Med: keep v15.1 read-only rule (no "add hours" buttons); two taraz estimators are different engines — show both, labelled |
| 12 | Resources & glossary: منابع و ابزارهای درسی, کتاب‌های درسی PDF, واژه‌نامهٔ ساده, واژگان و شعر **(= labs «لغت و اشعار», keep one door)**, سلسله‌های تاریخ, آزمایشگاه (کارگاه‌ها/نمودارها), مشاوره book list | **کتابخانه** (tabs: کتاب‌ها · واژه‌نامه · لغت و شعر · تاریخ · کارگاه‌ها) | درس‌ها › کتابخانه (as the code comment always intended) | S | Low |
| 13 | Lesson lists: دروس search + آرشیو همهٔ درس‌ها; نشان‌شده‌ها (from من); پایه‌های لازم; کتابخانهٔ اختیاری | **درس‌ها** with chip row (همه · نشان‌شده · پایه‌ها · اختیاری · کتابخانه) | Tab 2 | S-M | Low: `AddedLessonsScreen` becomes the "full search" view |
| 14 | Final exams: planner امتحان نهایی + تاریخ امتحان‌ها, سالن آزمون «بارم‌بندی و برگهٔ نهایی», legacy «امتحانات نهایی» | **نهایی** (tabs: روزشمار و وزن · تاریخ‌ها · برگه‌ها · آرشیو) | تمرین › نهایی | M | Low-Med |
| 15 | Advice + level: مشاوره و روش مطالعه (+AI tutor), planner مشاور, نکات رتبه‌ها (labs), آیه، حدیث و انگیزه; and level: Today «سطح شروع» chip, Settings «نقطهٔ شروع», سنجش سطح, تعیین سطح از صفر, چقدر بلدم | **راهنما و مشاور** and **سطح من** (two rows) | من | S | Low: onboarding sheet and Today chip still exist, they just point to «سطح من» |

### Not touched (already single, keep as is)
Lesson reader and its in-lesson tools (glossary sheet, stuck sheet, «با شکل ببین», recall «حفظ کن», bookmark), subject › book › chapter hierarchy, Farhangian hero, exam session/result/review flow, planner focus/log screens, onboarding.

### Implementation notes (for whoever builds it)
- Every existing `Route`, `ToolId`, planner route and `Route.encode/decode` string must keep working (saved back-stacks, widgets, notifications, quick tile deep links) — new hubs wrap old screens, they do not replace routes.
- No change to ViewModel, stores, engines, numbers; diff-audit `data/`, `engine/`, planner `data/` = 0 lines.
- Android <8 (no planner module): every hub must fall back to the current non-planner screen (DAILY_PLAN, ProgressDashboard, 3-segment planner).
- Hanofer 240×320: segments as a horizontally scrollable chip row with D-pad focus; ≤5 chips per row.
- Suggested order: 12 → 13 → 9 → 7 → 15 (all S, low risk, quick wins) → 5 → 6 → 11 → 14 → 8 → 10 → 4 → 3 → 2 → 1.
