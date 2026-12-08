# برنامه‌ریز کنکور انسانی (Konkur Ensani Planner)

Native Android app (Kotlin, Jetpack Compose Material3, fully RTL Persian) that builds a page-by-page study plan
from today to Konkur 1406 (humanities) and/or Farhangian University, and keeps it up to date as the student goes.

* `engine/` — pure Kotlin scheduling engine + Jalali calendar (own implementation) + rule-based advisor, unit tested.
* `app/` — Android UI, Room database, DataStore prefs, WorkManager + exact AlarmManager notifications, focus mode.
* `app/data/` — research data (books, exam, holidays, methodology) bundled as assets.
* `tools/` — research scripts used to build/validate books.json.

See `BUILD.md` for building and signing.

## v9
* Plan engine: full first pass before anything else, prerequisite order 10→11→12 (hard), one spaced-review schedule
  0·1·3·7·14·30·60, each first-pass lesson test in a reserved slot 1–3 days after its reading, honest shortfall lines
  (hours/day for one and three passes, pass-1 %, lessons fully read, deferred lessons) shown unchanged.
* Own daily hours per day type, «کل هفته خونه‌ام» and «کتاب‌ها پیشم نیست» modes, conservative Konkur date 1406/04/11.
* Reports: a block nobody reported is «گزارش ندادی» (re-planned like «نخواندم»), a reminder at the end of every lesson
  block plus one re-remind, and a day-end summary of every unreported block.
* UI: Persian digits by default (setting for English digits) also in the notification timer, app font in notifications,
  subject names always in Persian (no internal keys such as «sociology»), single-line chips, dark-mode contrast ≥ 4.5:1,
  swipe between days and tabs, widgets with the real percentage.
