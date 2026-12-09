# UI clarity audit — Minimal style (branch `ui-clarity`, from `minimal-ui` b2b8854)

Scope: every screen reachable from the four tabs (امروز / دروس / ابزارها / من), the lesson reader, practice/memorize,
exam hall, planner, resources and profile. **Minimal only.** Classic is unchanged: every `*Classic` body is identical to
`minimal-ui` (scripted function compare, `clarity_tools/cmp.py`); the only shared functions touched
(`CalmAppRoot`, `ToolHost`, `MemoBookEntryCard`) branch on `isMinimalUi()` and take the old path in Classic.
Nothing was removed: every feature, text, hint, lesson, resource and entry point is still reachable (at most one tap away).

## 1. What confused users (findings)

### 1.1 Same feature, different names (biggest source of confusion)
| Feature | Names seen on screen (before) |
|---|---|
| Memorization lists | حفظ‌کردنی‌ها · قسمت‌های حفظی · دفترچهٔ حفظی کتاب‌ها · دفترچهٔ کتاب‌محور · جمع‌بندی نکات حفظی و رمزها · رمزهای طلایی · رمزهای حفظ · فلش‌کارت‌های حفظی |
| "Memorized" action | حفظ شد · حفظ شد ✓ · حفظم ✓ · حفظ شد؟ تیک بزن |
| Planning | برنامه‌ریز هوشمند · برنامه‌ریز هوشمند و نقشهٔ راه · برنامهٔ امروز (two different things: Today's adaptive list AND the planner's timed schedule) · کارهای روزانه و تقویم · برنامه (Me tab section that actually holds *Settings*) |
| Roadmap / path | نقشهٔ راه ۱۴۰۶ (20-step tool) **and** نقشهٔ راه ۱۴۰۶ (planner's 5-phase tab — a different screen with the same name) · نقشهٔ راه ۵ فازی · تکمیل نقشه راه · مسیر ۱ تا ۱۰۰ · مسیر مرحله‌ای کنکور ۱۴۰۶ |
| All lessons | همهٔ درس‌ها · آرشیو همهٔ درس‌ها · فهرست همه درس‌ها |
| Textbooks | کتاب‌های درسی · کتاب‌های درسی (PDF) |
| Exams | کنکور و نهایی · آزمون‌های کنکور و نهایی |

### 1.2 Duplicate titles / inconsistent headers & back
- Three different back styles in Minimal: arrow icon row (`BackHeader`), a back button floating inside a tinted hero card
  (`IllustratedHero(onBack=…)`: subject, memorize hub, optional library, foundations…), and a text link «بازگشت» (exam hall).
- Title shown twice on tool screens: tool top bar + the screen's own title — برنامه‌ریز (+ «برنامه‌ریز هوشمند و نقشهٔ راه»),
  مشاوره و روش مطالعه (×2), گزارش پیشرفت (×2), همهٔ درس‌ها (+ «فهرست همه درس‌ها»), آزمایشگاه یادگیری (+ a second big title).
- Section headers in 5 different styles (SectionHeader onBackground, SectionLabel / Today label / Today plan muted,
  category headers bold onBackground).

### 1.3 More than one primary (filled) button per screen
- Planner › امروز: **every** time block had a filled «شروع درسنامه/مرور/آزمون» button, plus a filled focus-timer button.
- Planner › فازها: every unfinished phase had a filled «ادامه مطالعه از همین فاز».
- (Checked and fine: Today = one «شروع/ادامه»; Practice = one «شروع مرور»; lesson reader = «متوجه شدم» (the
  finished page has its own single primary); flashcard/quiz/exam-intro primaries are mutually exclusive states.)

### 1.4 Long explanatory paragraphs shown permanently
- Optional library note (≈260 chars), Today › «پیشرفت دروس کنکور ۱۴۰۶» badge legend (≈250 chars),
  progress report intro, roadmap «قانون طلایی زنجیره», trouble-radar intro, top-ranker intro, tree hint,
  and every other `QuietNote` box (rendered as a heavy grey block).

### 1.5 Nested cards / stacked chips
- Card-inside-card wherever a `CalmCard`/`GroupCard` sits inside another card (lesson more-card contents, memo cards,
  profile, progress dashboard, planner sections).
- Planner header: 3 metric chips in a row (تا نهایی / تا کنکور / تکمیل نقشه راه).

### 1.6 Duplicate entry points (same destination from 3+ places on one screen)
- Lesson reader › prerequisites: «پیش‌نیاز این درس» box (main), «مسیر پیش‌نیاز تا این درس» (already inside «بیشتر دربارهٔ این درس»),
  and the header «مشکل دارم / پیش‌نیازها» sheet (a different tool — resolver). Main area shows it once → left as is.
- Today: «درس بعدی» card + plan rows + header ring all open lessons/path, but each points to a different target; no 3× duplicate after the previous declutter pass.
- Tools/Resources: each destination listed once (verified); Practice grid ↔ Tools list overlap only across screens, not within one.

### 1.7 Lost graphic (reported from screenshots)
- Me tab (Minimal) had lost Classic's avatar with the initial «ف».

## 2. What changed (Minimal only), per screen

**Global (shared Minimal components)**
- `CalmCard` (Minimal): a card inside another card is drawn **flat** (no border, shadow or fill; same padding, same tap) — via `LocalMinimalCardDepth`. Applies to `GroupCard` too.
- `QuietNote` (Minimal) → `MinimalHint`: short notes show in full as plain text; long ones show **one short line + an «i» icon**; one tap shows the full original text (nothing removed).
- New `MinimalHint` composable for other long permanent hints.
- One section-header style everywhere: `titleSmall` SemiBold, muted colour (`minimalSectionTitleStyle/Color`) — SectionHeader, SectionLabel, Today labels, «قدم‌های امروز», category headers.
- Consistent top bar on every sub-screen: `IllustratedHero(onBack=…)` in Minimal now renders the standard `BackHeader` (arrow + title) and the tinted card below without repeating the title; exam hall `ExamTopBar` uses the same arrow + title layout.
- Tool host: Minimal shows the unified tool name in the top bar and tells the inner screen (`LocalMinimalHostTitle`) so it does not repeat it.
- `testTagsAsResourceId` enabled on the Minimal root (no visual effect) so the screenshot script can open «بیشتر» expanders by tag.

**امروز** — «برنامهٔ امروز» card renamed «قدم‌های امروز» (distinct from the planner's schedule); badge legend under «پیشرفت دروس کنکور ۱۴۰۶» → one line + «i».

**من** — small avatar circle with «ف» (soft primary tint, no ring) next to «داوطلب فرهنگیان ۱۴۰۶»; section «برنامه» → «تنظیمات و حساب».

**ابزارها** — entry names/subtitles unified (see map); «نقشهٔ راه ۱۴۰۶» subtitle now says «۲۰ گام…» and «مسیر ۱ تا ۱۰۰» says «همهٔ درس‌ها به ترتیب» so the three planning tools are distinguishable.

**منابع و ابزارهای درسی** — names unified (رمزهای حفظ / همهٔ درس‌ها / کتاب‌های درسی (PDF) / مسیر مرحله‌ای ۵ درس کلیدی); old wording kept in subtitles.

**تمرین و آزمون** — grid card «کنکور و نهایی» → «آزمون‌های کنکور و نهایی» (same as the screen it opens).

**برنامه‌ریز** — top bar «برنامه‌ریز» only (inner duplicate title hidden inside the host); 3 chips → 2 chips + one text line «پیشرفت ۵ فاز: ٪»; tabs «امروز / ۵ فاز تا ۱۴۰۶ / هفتگی و ضرایب»; only the **current** time block has a filled start button (others outlined); focus-timer button tonal; on the phases tab only the **current** phase's «ادامه…» is filled; banner «نقشهٔ راه ۵ فازی…» → «۵ فاز تا قبولی ۱۴۰۶».

**نقشهٔ راه ۱۴۰۶ (20-step)** — «قانون طلایی زنجیره», trouble-radar intro, top-ranker intro and tree hint → one line + «i» (the four top-ranker secrets themselves stay fully visible: they are the content).

**مشاوره / گزارش پیشرفت / همهٔ درس‌ها / آزمایشگاه** — no duplicate title under the top bar (labs' second title becomes a subtitle line; progress intro → one line + «i»).

**حفظ‌کردنی‌ها** — «دفترچهٔ کتاب‌محور» / «دفترچهٔ حفظی کتاب‌ها» → «حفظ‌کردنی‌ها · نمای کتاب»; «فلش‌کارت‌های حفظی» → «فلش‌کارت»; flip deck «حفظم ✓» → «حفظ شد».

**درس / فصل / حفظ‌کردنی‌ها هاب / کتابخانهٔ اختیاری / پایه‌ها** — via the shared hero change: standard top bar + flat tinted info card; optional-library note → one line + «i».

**آزمون‌ها (سالن آزمون)** — top bar = arrow + title like every other sub-screen.

## 3. Naming map (display labels in Minimal only; data/content strings untouched)
| Old (Minimal display) | New |
|---|---|
| برنامه‌ریز هوشمند (tool title, Tools row) | برنامه‌ریز |
| برنامه‌ریز هوشمند و نقشهٔ راه (planner inner title) | (shown once as top bar «برنامه‌ریز»; original kept when not hosted) |
| برنامهٔ امروز (planner tab) | امروز |
| نقشهٔ راه ۱۴۰۶ (planner tab) | ۵ فاز تا ۱۴۰۶ |
| نقشهٔ راه ۵ فازی تا قبولی ۱۴۰۶ | ۵ فاز تا قبولی ۱۴۰۶ |
| تکمیل نقشه راه (chip) | پیشرفت ۵ فاز (text line) |
| برنامهٔ امروز (Today card) | قدم‌های امروز |
| کارهای روزانه و تقویم | کارها و تقویم |
| نقشهٔ راه ۱۴۰۶ (20-step tool) | نقشهٔ راه ۱۴۰۶ (kept — now the only thing with this name) |
| مسیر ۱ تا ۱۰۰ | مسیر ۱ تا ۱۰۰ (kept) |
| مسیر مرحله‌ای کنکور ۱۴۰۶ | مسیر مرحله‌ای ۵ درس کلیدی |
| جمع‌بندی نکات حفظی و رمزها | رمزهای حفظ |
| رمزها و واژه‌نامه (section) | رمزهای حفظ و واژه‌نامه |
| دفترچهٔ کتاب‌محور / دفترچهٔ حفظی کتاب‌ها | حفظ‌کردنی‌ها · نمای کتاب |
| دفترچهٔ حفظی کتاب‌ها (جدول و شکل) | حفظ‌کردنی‌ها · نمای کتاب (جدول و شکل) |
| فلش‌کارت‌های حفظی | فلش‌کارت |
| حفظم ✓ | حفظ شد |
| آرشیو همهٔ درس‌ها / فهرست همه درس‌ها | همهٔ درس‌ها |
| کتاب‌های درسی | کتاب‌های درسی (PDF) |
| کنکور و نهایی (practice card) | آزمون‌های کنکور و نهایی |
| برنامه (Me section) | تنظیمات و حساب |

Canonical words now: **برنامه‌ریز** = timed schedule; **نقشهٔ راه** = the 20-step chain tool only; **۵ فاز** = planner's phase view;
**مسیر** = ordered lessons (۱ تا ۱۰۰, مرحله‌ای); **حفظ‌کردنی‌ها** = memorization lists; **رمزهای حفظ** = mnemonic codes.

## 4. Screenshot script
`.github/scripts/capture-screens.sh` + `tap.py`: new `on_tag` / `tap_tag` (Compose testTag via resource-id) and `tap.py --id`.
- K2 settings: opens `settings_more_reading` («بیشتر» of «متن و خواندن») before looking for «خط زیر نکته‌های مهم».
- 14_marks lessons: opens `lesson_more_card_toggle` («بیشتر دربارهٔ این درس», new stable tag on the expander header) and shoots `14_marks_<k>_legend`.
- Exam review: taps «آزمون‌های کنکور و نهایی» (falls back to the old label).
The emulator workflow was **not** run.

## 5. Not changed / left for later
- Lesson prerequisites appear in the main box + inside «بیشتر» + the «مشکل دارم» sheet (different tool) — main area shows them once.
- Exam hall, legacy archive and labs inner screens still use their own card styles (PaperCard etc.); only headers were unified.
- Chip limit enforced where stacking was found (planner header); no global chip budget.
