# v10 declutter — every v9 feature / info item and where it lives now

the user 2026-12-04: «من گیج میشم برنامه شلوغ شده، از شلوغی برنامه کم کن، هیچ چیزی حذف نکن».
Checked by `app/app/src/test/java/ir/konkur/planner/v10/V10ReachabilityTest.kt` (routes, Home composables, plan views, stats charts).
Nothing was removed; items were folded, grouped or put behind one tap.

## Home (خانه)
| v9 item | v10 place |
|---|---|
| Current / next block card + «همین حالا شروع کن» / «پایان و ثبت» / «تمرکز» | Hero card (top), now with subject badge and today's ring (the one ring on Home) |
| Block after the current one | One line under the hero (subject badge) |
| «امروز X ساعت تا وقت خواب» card + warnings + «از الان شروع کردم» | One-line fold under it; one tap opens the whole v9 card |
| Clock card | «بیشتر» › ابزار |
| Sleep-overflow guard «آره، بره فردا» | «بیشتر» › یادآوری |
| Check-in cards | «بیشتر» › یادآوری |
| Honest «وقت تا کنکور، بدون تعارف» lines | «بیشتر» › یادآوری (also: Stats › rings, «بیشتر» menu › محاسبات / وقتم کافیه؟) |
| «قدم بعدی» warnings | «بیشتر» › یادآوری |
| Pause row, backlog cards | «بیشتر» › یادآوری |
| Today's list (every block, named gaps) + «امروز X٪ از برنامه» | «بیشتر» › امروز |
| Day-mode bar | «بیشتر» › امروز |
| Today progress tiles (برنامه، انجام، تست، زنجیره) | «بیشتر» › امروز |
| Quote card, quick actions (وقت امروز، PDF، کتاب‌ها), Konkur countdown | «بیشتر» › ابزار |
| Bell (held notifications) | Header, unchanged |

## Plan (برنامه)
| v9 item | v10 place |
|---|---|
| 8 view chips (لیستی، فشرده، کارتی، تک‌درس، جدولی، عمودی، افقی، هفتگی) in a scrolling row | One 4-way switcher فهرست / روز / هفته / ماه; the list styles (معمولی، فشرده، کارتی، تک‌درس، جدولی، عمودی، افقی) in the «سبک فهرست» menu (tune icon) beside the title; هفتگی = «هفته» |
| new | «روز» hour track (blocks sized by minutes, «الان» line), «ماه» heatmap |
| Block card steps + parts (7 lines each) | Folded to «N گام، بزن تا ببینی»; one tap opens all of them (the running block stays open); «این یعنی چی؟» is a «?» button per step |
| Day strip, go-to-date, PDF, «امروز» | Same header (امروز is an icon when another day is shown) |
| Reviews of the day, break chips, log sheet, start, notify toggle | Unchanged (notify toggle now 48dp) |

## Stats (آمار)
| v9 item | v10 place |
|---|---|
| Streak / overall progress / total tiles | Ring card: rings «دور اول تا کنکور» (engine pass1Share) + «برنامه‌ی امروز»; chips زنجیره، مجموع + روز تا کنکور، پیشرفت کل + دور |
| Warnings card | Tab پیشرفت |
| Per-subject progress, per-subject plan done | Tab پیشرفت (+ new: pass-1 % per subject by the finals, engine PassReport) |
| Planned vs done vs real hours, pages | Tab زمان (+ new: minutes per week) |
| Tests stacked, per-subject accuracy | Tab تست‌ها (+ new: weekly accuracy trend) |
| Phone usage | Tab گوشی |

## «بیشتر» (settings)
34 items (v9: 8 tiles + 26 behind «تنظیمات بیشتر») in 7 sections, first open, one tap opens the others:
- درس و برنامه (11): همه‌ی درس‌ها، ساعت‌های درس، خواندن داخل مدرسه، یه مدت دست نگه دار، تاریخ کنکور و جابه‌جایی، طول جلسه و استراحت، کتاب‌ها و صفحه‌ها، روش خوندن، بخش‌های حذفی، چقدر بلدم، سرباز معلم
- گزارش و محاسبه (6): گزارش امروز، گزارش هفته، محاسبات، وقتم کافیه؟، استفاده از گوشی، خروجی PDF
- امتحان نهایی (2): امتحان نهایی، تاریخ امتحان‌های نهایی
- خواب، اعلان و تمرکز (7): ساعت خواب و بیداری، اعلان‌ها، اعلان، مرور و قفل گوشی، اعلان‌های وقت درس، تمرکز، خواب و کیف کتاب، اجازه‌ها
- ظاهر (4): شکل برنامه (now with 6 theme tiles incl. «رنگارنگ» and «شفق»)، شکل اعلان‌ها، شکل ویجت‌ها، راهنمای ویجت‌ها
- انگیزه و مشاور (2): آیه، حدیث و انگیزه، مشاور
- پشتیبان و درباره (2): پشتیبان، درباره
