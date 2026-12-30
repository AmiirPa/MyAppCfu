# Restyle guide: «صفر تا فرهنگیان» → the «معلم ۲۸» look

Goal (user): MyAppCfu must look **exactly like «معلم ۲۸»** (Moalem28) while keeping all of its own content and
features. Nothing is deleted; only how things look changes. Reference app (read-only):
`/workspace/work/m251/Moalem28` — screenshots: `/workspace/work/moalem2/reports/screens/20261230-124022/*.png`.

## 1. What phase 1 ported

| Piece | Where | Notes |
|---|---|---|
| Colour system | `ui/m28/M28Theme.kt` (`m28ColorScheme`, `M28Shapes`, `m28Typography`, `M28Bind`), `ui/m28/M28Colorful.kt`, `ui/m28/M28SubjectStyle.kt` | Warm neutrals tinted by one accent, contrast-fixed primary/secondary/tertiary, 8-slot harmony, 10 identity bands per subject (`IdentityBands`, `subjectTones(id)`, `tonesOf(color)`), highlight colours. |
| Theme wiring | `ui/calm/CalmTheme.kt`, `ui/theme/Theme.kt` | Both themes now build their scheme with `m28ColorScheme()` (default calm palette «مریمی» / app palette «زمردی» = Moalem28 turquoise; any other palette lends its colour as accent; dynamic colour and the special LookSkins are unchanged). Type scale = Moalem28's (titleLarge 19/30 bold … bodyMedium 14/25), user font / size / weight settings still apply. Shapes 8/12/16/20. `M28Bind` binds the icon set and publishes the harmony. |
| Components | `ui/m28/M28Components.kt` | `HeroHeader`, `ScreenList` (gradient header + lazy body, centred/capped width), `FancyCard` (accent wash + side bar), `Pill`, `IconBadge`, `ProgressRing`, `SmoothBar`, `SectionTitle`, `Bullet`, `Collapsible`, `AppChip`, `WrapRow`, `AdaptiveGrid`, `adaptiveGridItems`, `cardGrid`, `pressable`, `String.fa()` (digit style). |
| Visual helpers | `ui/m28/M28SubjectVisuals.kt`, `M28Art.kt`, `M28Motion.kt`, `M28Compact.kt` | `SubjectEmblem`, `ColorEmblem`, `SubjectRingCard`, `WeekBars`, `StatChip`, `bandBackground`, callout header/body (`calloutOf`), `BookArt`, `TrophyArt`, `SeedlingArt`, `EmptyState`, `AppMark` (launcher icon as an image), `AnimatedBackdrop`, `RainbowLine`, `SlidingTabs`, `staggerIn`, `animatedInt`, `shimmer`. `Compact.on` is the Moalem28 small-screen switch (kept `false`; MyAppCfu's own `CompactUi.on` / keypad mode are untouched). |
| Shell pieces | `ui/m28/M28Shell.kt` | `M28HomeHeader`, `M28CountdownCard`, `M28QuickTiles`/`M28Tile`, `M28SubjectRings`, `M28LessonHeader` (+ `M28Chip`), `M28PageHeader`, `jalaliToday()`. |
| Icons | `res/drawable/ic_m_*.xml` (generator `tools/icons/gen_icons_cfu.py`), `ui/m28/M28AppIcons.kt` (`AppIcons.*`, `AppIcons.subject(id)`) | Same rounded duotone style (tint the whole icon; secondary paths at 34 % alpha). Nav (home/plan/lessons/quiz/more/me), tiles (notes/test/past/timer/plan/subjects/books/theme/qabul/memo/review/flash/saved/settings/ai/roadmap), lesson tabs (text/codes/map/tips/cloze/freq), every subject id of this app (farsi, fonoon, arooz, arabic, dini, quran, hedyeh, english, math, history, geography, sociology, philosophy, logic, psychology, economics, negaresh, social_studies, social_identity, science, media_environment, honar, tafakkor, payam, karfan, study_methods, defa, general_humanities, farhangian) and Farhangian sections (`f_interview`, `f_iq`, `f_personality`, `f_teacher`, `f_selection`). |
| Launcher icon | `res/drawable(-night)/ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`, legacy `mipmap-*/ic_launcher*.png` | Moalem28's teal girih tile + open book, with «۱۴۰۶» in gold and a mortarboard on the ۶. |
| Bottom bar | `ui/calm/CalmNavBar.kt` | For the default look (no LookSkin): Moalem28 bar (surfaceContainerLow, no divider, 80dp, 64×32 primaryContainer pill, duotone icons that pop). The five tabs and their labels are unchanged (tests pin them). |
| Home | `ui/calm/TodayScreen.kt` | On top (default look): «سلام…» hero header with date + app mark, countdown card (days to the konkur, ring = path progress, book art), 8 coloured quick tiles (درس‌ها، تست، فلش‌کارت، حفظی‌ها، برنامه، مرور، منابع، ظاهر), then the existing next-lesson / plan cards, then «پیشرفت درس‌های من» subject rings, then the existing «بیشتر» fold (nothing removed). |
| Lesson reader header | `ui/calm/LessonReader.kt` | Default look: `M28LessonHeader` (subject gradient + watermark, back, title, breadcrumb, progress bar + emblem ring, tabs «درسنامه / حفظی‌ها», chips «بخش‌ها N / پیش‌نیازها / حفظی»). Page styles / LookSkins keep the old header. The step body, outline sheet, keypad keys, focus/QA modes are untouched. |

### Phase 1 follow-ups (done)
* **Font = Vazirmatn by default** (user decision: exactly like Moalem28). `BuiltInFontPreset.DEFAULT = VAZIRMATN`
  (`ui/theme/Type.kt`, Black weight = `vazirmatn_black`). One-time step in `SystemFontMigration` (flag
  `vazirmatn_default_m28`): a saved «فونت گوشی» (or empty/unknown) preset becomes Vazirmatn; Estedad/Shabnam/Noon and
  imported fonts stay; «فونت گوشی» is still selectable. Arabic text, figures, widgets and the planner follow the app font.
  `SystemFontMigrationTest` pins it.
* **Splash** (`drawable(-night)/ic_splash_icon.xml`) = launcher background + foreground layers (new teal tile + book «۱۴۰۶»);
  icon background colour in `values(-night)-v31/v35/themes.xml` = the tile teal.
* **Launcher «۴»** is the Persian ۴ as drawn by Vazirmatn (stem on the left + «ε» on its upper right), not the Arabic ٤; digit stroke `DIGIT_W` in the generator.
  Legacy PNGs: `tools/screens.sh bg icon` → copy `<shots>/launcher/mipmap-*/` into `app/src/main/res/mipmap-*/`.
* Lesson reader: the loading state (before `LessonReaderPrep` is ready) also shows `M28LessonHeader` in the default look.
  The JVM harness (04_lesson) only ever captures this loading state — prep never finishes under Robolectric.

## 2. How to restyle a screen (rules for the later batches)

1. Prefer the m28 components: page = `ScreenList(title, subtitle, onBack, tint, icon = AppIcons.subject(id), tint2 = subjectTones(id).band2) { item { … } }`
   or, for screens that keep their own scroll/layout, put `HeroHeader(...)` (or `M28PageHeader`) on top.
   Cards = `FancyCard(accent = …)`; section labels = `SectionTitle`; chips = `AppChip` / `Pill`; small icon tiles =
   `IconBadge` / `ColorEmblem`; progress = `ProgressRing` / `SmoothBar`; tabs = `SlidingTabs`; empty = `EmptyState`.
2. Colours: never hard-code hex colours for UI chrome. Use `MaterialTheme.colorScheme.*`; per subject `subjectTones(id)`
   (`band`, `band2`, `text`, `onBand`) or `subjectColor(id)`; for a non-subject hue `tonesOf(IdentityBands[i])`.
   Replace `SubjectDesignSystem.getToken(id)` colours / `SubjectSvgBadge` with `subjectTones(id)` + `SubjectEmblem(id)`.
3. Icons: replace Material icons used as feature/subject glyphs with `AppIcons.*` (duotone). Material icons stay fine for
   small UI actions (back, close, check, more). New icons: add to `tools/icons/gen_icons_cfu.py`, run
   `python3 tools/icons/gen_icons_cfu.py app/src/main/res`, add a getter in `M28AppIcons.kt`.
4. Typography comes from the theme; do not set font sizes by hand except for big numbers (use `headlineMedium` + `FontWeight.Black` like Moalem28).
5. Keep every `testTag`, every route and every action. Many tests in `app/src/test` find nodes by tag/label.
6. LookSkins (`ui/calm/LookSkins.kt`, «ظاهر و چیدمان») are user-selectable alternative looks — leave them working;
   apply the m28 look when `LocalLookSkin.current == null` (the default «آرام» look), as TodayScreen/LessonReader/CalmNavBar do.
7. `com.example.ui.calm.reading.ArabicAwareText` is aliased as `Text` in calm screens — keep it for lesson/Arabic content.
8. Do not edit `ui/m28/*` or `ui/theme/*` from more than one batch at a time: batch 1 owns them; others ask/append only new files.

## 3. Remaining screens, in 3 parallel batches (no file overlap)

**Batch 1 — `ui/calm/*.kt` (top level, 56 files, ~29k lines) + owner of `ui/m28/*` and `ui/theme/*`**
Already done here: CalmTheme, CalmNavBar, TodayScreen (top), LessonReader (header). Still to do:
SubjectsScreens.kt (subjects tab → Moalem «درسنامه» list: subject cards with emblem + ring, then a subject page with
`ScreenList` + chapter cards), LessonHierarchy.kt / NavBreadcrumbs.kt (chapter/book pages), DeclutterScreens.kt,
PracticeScreens.kt (practice tab → Moalem «آزمون» tab look), ProfileScreens.kt + CalmSettingsScreen.kt (من → «بیشتر» look:
list of FancyCard rows with IconBadge), MemorizeScreens.kt / MemoBookScreens.kt / MemoComponents.kt, ToolsHub.kt / ToolHost.kt,
FoundationsScreen.kt, SupplementaryScreens.kt, StagedPathScreen.kt, SmartPlannerAndRoadmapScreen.kt,
SmartRoadmapAndWeeklyViews.kt, SmartTarazAndFocusWidgets.kt, PlannerWeekViews.kt, KonkurTodayCard.kt, HomeHeroPro.kt,
HomeStudyGuide.kt, StudyMethodMatrix*.kt, StudyScope1406.kt, StartLevelOnboarding.kt, StuckOnTopic.kt, AppZeroGuideScreen.kt,
LessonKonkoorQuestions.kt, LessonVisuals.kt, ReadingDecorations.kt, ReaderGlossary.kt, CalmComponents.kt (re-skin `CalmCard`,
`GroupCard`, `LinkRow`, `SectionHeader`, `BackHeader` onto FancyCard/SectionTitle/HeroHeader — the biggest single win: most
calm screens use these), LookSkins.kt/AppLook.kt (only make the default «آرام» look = m28), the rest of TodayScreen (fold cards).

**Batch 2 — design helpers and shared components (~43k lines)**
`ui/calm/art/*` (20 files: GlyphBadge, SubjectArt, HeroBanners, NavIcons, CodeLetters … → map onto AppIcons / SubjectEmblem / tones),
`ui/calm/ds/CalmDesign.kt` (Space/Tone tokens → m28 colours), `ui/calm/pagestyles/*`, `ui/calm/reading/*` (lesson text styling:
callouts like Moalem28 `CalloutHeader/CalloutBody`, highlight colours `currentHighlight()`), `ui/components/*` (incl. `gestures/`,
`mindmap/`: LessonColorMindMapAndCodingCard → Moalem28 coding cards/mind map look, GoldenKeyPointCalloutCard, VisualMemoryTree…,
TextbookPdfCatalogAndViewer, ComprehensiveStudyResourcesHub …), `ui/math/*`, `ui/keypad/*` (focus ring colours only),
`ui/answers/*`, `ui/ai/*`, `ui/design/AppDesign.kt`.

**Batch 3 — feature screens + planner module + widgets (~63k lines)**
`ui/screens/*` (PracticeAndPlannerScreen, MasterKonkoorRoadmapScreen, InteractiveLabsScreen, SettingsScreen, Diagnostic…,
LearningPath…, ProgressDashboard…, Counseling…, AddedLessons…), `ui/learn/*`, `ui/zeroacademy/*`, `ui/mindmap/*`,
`ui/exam/*` (quiz/exam → Moalem28 QuizScreens look), `ui/farhangian/*` (use `AppIcons.F*`), `ui/ensaniprereq/*`,
`ui/rootschool/*`, `widget/*` (colours only), and the `:planner` module UI (`planner/src/main/java/ir/konkur/planner/ui/**`,
own theme in `ui/theme`; it cannot import `com.example.ui.m28` — copy the needed colours into its theme or move m28 to a
shared module first; coordinate with batch 1).

## 4. Build and screenshots (sandbox)

Toolchain (aarch64, 2 cores, ~7 GB; `/tmp` is RAM, so caches live on `/workspace`): JDK 21 + Gradle 9.3.1 + SDK 36 +
static aarch64 aapt2 in `/workspace/work/.tc-cfu` — recreate with `tools/setup_toolchain_cfu.sh`. Env: `tools/cfu_env.sh`.
Only ONE Gradle build at a time on the machine (the scripts wait for any other Gradle).

* APK: `tools/build_apk.sh bg` → log `/workspace/work/.tc-cfu/build.log` (last line `EXIT=<rc>`), output
  `app/build/outputs/apk/release/app-release.apk`, signed with `./debug.keystore` (git-ignored fallback, as in CI).
  First full build ~1 h (the curriculum is ~100 MB of Kotlin); incremental builds after UI edits are much faster.
* Screenshots: `tools/screens.sh bg [light|dark|all|icon]` → `/workspace/work/MyAppCfu-shots/<Tehran ts>/` (`run.log`,
  PNGs `NN_name_light|dark.png`, `test-report/`). Harness: `app/src/test/java/com/example/ui/calm/ScreenHarness.kt`
  (add a `@Test fun sNN_x() = shoot("NN_x", "<testTag to wait for>") { vm, st, nav -> … }` per new screen).
  `icon` re-renders the legacy launcher PNGs into `<shots>/launcher/` (copy into `app/src/main/res/mipmap-*`).
  The Konkur planner tab (`:planner`) cannot start under Robolectric; the harness shows «برنامهٔ روزانه» instead.
* `app/build.gradle.kts` accepts `-PtestHeap=2g -PscreensDir=… -ProbolectricM2=…` (CI unaffected).
