# فهرست انتقال تک‌تک فایل‌های برنامه‌ریز کنکور (kp4/app) به MyAppCfu

منبع: `/workspace/work/kp4/app` (درخت کاری v15.2 ساعت ۲۲:۱۰). پوشه‌های build و .gradle حساب نشده‌اند.

| وضعیت | تعداد |
|---|---|
| یکسان | 660 |
| منتقل شد (برای ادغام تطبیق داده شد) | 93 |
| ادغام شد در | 21 |
| منتقل شد (نام با پیشوند kp_) | 16 |
| منتقل نشد: فایل محرمانه یا مخصوص همین دستگاه | 2 |

**فایل‌هایی که منتقل نشدند:** `keystore.properties` و `local.properties` (رمز کلید امضا و مسیرهای همین دستگاه؛ هرگز نباید در مخزن باشند). همه‌ی فایل‌های دیگر منتقل شده‌اند.

**بیرون از kp4/app** (در `docs/konkur-planner/`): SPEC، ENGINE_API، HANDOFF‌ها، notes، experiments، data (پژوهش و گزارش‌ها)، tools. در مخزن عمومی گذاشته نشدند: REQUIREMENTS_ALL.md و feedback/ و notes/user_screens و notes/audit_user_pasted_* و notes/pending_delivery.md (جزئیات زندگی شخصی، عکس‌ها و متن‌های چسبانده‌ی خودت)، data/src (متن‌های خام شخص ثالث) و quotes.v1.json (نسخه‌ی قدیمی و جایگزین‌شده).

**تست‌ها:** تست‌های موتور (`engine/src/test`) در CI اجرا می‌شوند، به‌جز ۱۴ تستی که از قبل شکست می‌خوردند و ۳ تستی که فقط گزارش می‌نویسند (فهرست در `engine/build.gradle.kts`). تست‌های اپ جداگانه (`planner/standalone-tests`) کامل در مخزن هستند ولی کامپایل نمی‌شوند، چون به MainActivity و Robolectric و اسکرین‌شات‌گیری اپ جداگانه وابسته‌اند.

| فایل kp4/app | مسیر در MyAppCfu | وضعیت |
|---|---|---|
| `BUILD.md` | `docs/konkur-planner/STANDALONE_BUILD.md` | ادغام شد در |
| `README.md` | `docs/konkur-planner/STANDALONE_README.md` | ادغام شد در |
| `app/build.gradle.kts` | planner/build.gradle.kts + engine/build.gradle.kts (deps in gradle/libs.versions.toml) | ادغام شد در |
| `app/data/books.json` | `planner/src/main/assets/data/books.json` | یکسان |
| `app/data/diagnostic.json` | `planner/src/main/assets/data/diagnostic.json` | یکسان |
| `app/data/exam.json` | `planner/src/main/assets/data/exam.json` | یکسان |
| `app/data/exclusions.json` | `planner/src/main/assets/data/exclusions.json` | یکسان |
| `app/data/feedback_lines.json` | `planner/src/main/assets/data/feedback_lines.json` | یکسان |
| `app/data/holidays.json` | `planner/src/main/assets/data/holidays.json` | یکسان |
| `app/data/levels.json` | `planner/src/main/assets/data/levels.json` | یکسان |
| `app/data/methodology.json` | `planner/src/main/assets/data/methodology.json` | یکسان |
| `app/data/methods.json` | `planner/src/main/assets/data/methods.json` | یکسان |
| `app/data/prereqs.json` | `planner/src/main/assets/data/prereqs.json` | یکسان |
| `app/data/prereqs_audit.json` | `planner/src/main/assets/data/prereqs_audit.json` | یکسان |
| `app/data/quotes.json.gz` | `planner/src/main/assets/data/quotes.json.gz` | یکسان |
| `app/data/rampup.json` | `planner/src/main/assets/data/rampup.json` | یکسان |
| `app/data/retake_rules.json` | `planner/src/main/assets/data/retake_rules.json` | یکسان |
| `app/data/standards.json` | `planner/src/main/assets/data/standards.json` | یکسان |
| `app/data/strategy.json` | `planner/src/main/assets/data/strategy.json` | یکسان |
| `app/data/strategy_v4.json` | `planner/src/main/assets/data/strategy_v4.json` | یکسان |
| `app/data/strategy_v5.json` | `planner/src/main/assets/data/strategy_v5.json` | یکسان |
| `app/data/tips.json.gz` | `planner/src/main/assets/data/tips.json.gz` | یکسان |
| `app/proguard-rules.pro` | planner/consumer-rules.pro + engine/consumer-rules.pro | ادغام شد در |
| `app/schemas/ir.konkur.planner.data.AppDatabase/1.json` | `planner/schemas/ir.konkur.planner.data.AppDatabase/1.json` | یکسان |
| `app/schemas/ir.konkur.planner.data.AppDatabase/2.json` | `planner/schemas/ir.konkur.planner.data.AppDatabase/2.json` | یکسان |
| `app/schemas/ir.konkur.planner.data.AppDatabase/3.json` | `planner/schemas/ir.konkur.planner.data.AppDatabase/3.json` | یکسان |
| `app/schemas/ir.konkur.planner.data.AppDatabase/4.json` | `planner/schemas/ir.konkur.planner.data.AppDatabase/4.json` | یکسان |
| `app/schemas/ir.konkur.planner.data.AppDatabase/5.json` | `planner/schemas/ir.konkur.planner.data.AppDatabase/5.json` | یکسان |
| `app/schemas/ir.konkur.planner.data.AppDatabase/6.json` | `planner/schemas/ir.konkur.planner.data.AppDatabase/6.json` | یکسان |
| `app/src/main/AndroidManifest.xml` | planner/src/main/AndroidManifest.xml (library manifest, merged into the app) | ادغام شد در |
| `app/src/main/assets/fonts/AmiriQuran-OFL.txt` | `planner/src/main/assets/fonts/AmiriQuran-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/Estedad-OFL.txt` | `planner/src/main/assets/fonts/Estedad-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/Lalezar-OFL.txt` | `planner/src/main/assets/fonts/Lalezar-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/NotoNaskhArabic-OFL.txt` | `planner/src/main/assets/fonts/NotoNaskhArabic-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/NotoNastaliqUrdu-OFL.txt` | `planner/src/main/assets/fonts/NotoNastaliqUrdu-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/Rastikerdar-fonts-OFL.txt` | `planner/src/main/assets/fonts/Rastikerdar-fonts-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/ScheherazadeNew-OFL.txt` | `planner/src/main/assets/fonts/ScheherazadeNew-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/Vazirmatn-OFL.txt` | `planner/src/main/assets/fonts/Vazirmatn-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/alexandria-OFL.txt` | `planner/src/main/assets/fonts/licenses/alexandria-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/arefruqaa-OFL.txt` | `planner/src/main/assets/fonts/licenses/arefruqaa-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/ibmplexsansarabic-OFL.txt` | `planner/src/main/assets/fonts/licenses/ibmplexsansarabic-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/katibeh-OFL.txt` | `planner/src/main/assets/fonts/licenses/katibeh-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/lateef-OFL.txt` | `planner/src/main/assets/fonts/licenses/lateef-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/marhey-OFL.txt` | `planner/src/main/assets/fonts/licenses/marhey-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/markazitext-OFL.txt` | `planner/src/main/assets/fonts/licenses/markazitext-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/mirza-OFL.txt` | `planner/src/main/assets/fonts/licenses/mirza-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/notokufiarabic-OFL.txt` | `planner/src/main/assets/fonts/licenses/notokufiarabic-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/notosansarabic-OFL.txt` | `planner/src/main/assets/fonts/licenses/notosansarabic-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/rubik-OFL.txt` | `planner/src/main/assets/fonts/licenses/rubik-OFL.txt` | یکسان |
| `app/src/main/assets/fonts/licenses/scheherazadenew-OFL.txt` | `planner/src/main/assets/fonts/licenses/scheherazadenew-OFL.txt` | یکسان |
| `app/src/main/baseline-prof.txt` | `planner/src/main/baseline-prof.txt` | ادغام شد در |
| `app/src/main/java/ir/konkur/planner/KonkurApp.kt` | `planner/src/main/java/ir/konkur/planner/KonkurApp.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/advisor/LlmAdvisor.kt` | `planner/src/main/java/ir/konkur/planner/advisor/LlmAdvisor.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/advisor/Providers.kt` | `planner/src/main/java/ir/konkur/planner/advisor/Providers.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/art/AndroidGfx.kt` | `planner/src/main/java/ir/konkur/planner/art/AndroidGfx.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/art/FontNorm.kt` | `planner/src/main/java/ir/konkur/planner/art/FontNorm.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/art/Gfx.kt` | `planner/src/main/java/ir/konkur/planner/art/Gfx.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/art/Harakat.kt` | `planner/src/main/java/ir/konkur/planner/art/Harakat.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/art/NotifArt.kt` | `planner/src/main/java/ir/konkur/planner/art/NotifArt.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/art/Style.kt` | `planner/src/main/java/ir/konkur/planner/art/Style.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/art/Typo.kt` | `planner/src/main/java/ir/konkur/planner/art/Typo.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/art/WidgetFamilies.kt` | `planner/src/main/java/ir/konkur/planner/art/WidgetFamilies.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/art/WidgetFill.kt` | `planner/src/main/java/ir/konkur/planner/art/WidgetFill.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/art/WidgetLayoutFitter.kt` | `planner/src/main/java/ir/konkur/planner/art/WidgetLayoutFitter.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/art/WidgetSpec.kt` | `planner/src/main/java/ir/konkur/planner/art/WidgetSpec.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/art/WidgetText.kt` | `planner/src/main/java/ir/konkur/planner/art/WidgetText.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/Assessment.kt` | `planner/src/main/java/ir/konkur/planner/data/Assessment.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/AutoPopups.kt` | `planner/src/main/java/ir/konkur/planner/data/AutoPopups.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/Backlog.kt` | `planner/src/main/java/ir/konkur/planner/data/Backlog.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/data/BackupCodec.kt` | `planner/src/main/java/ir/konkur/planner/data/BackupCodec.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/CapacitySummary.kt` | `planner/src/main/java/ir/konkur/planner/data/CapacitySummary.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/CoverageText.kt` | `planner/src/main/java/ir/konkur/planner/data/CoverageText.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/data/DaySummary.kt` | `planner/src/main/java/ir/konkur/planner/data/DaySummary.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/Db.kt` | `planner/src/main/java/ir/konkur/planner/data/Db.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/data/EngineBridge.kt` | `planner/src/main/java/ir/konkur/planner/data/EngineBridge.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/FeedbackTone.kt` | `planner/src/main/java/ir/konkur/planner/data/FeedbackTone.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/FromNow.kt` | `planner/src/main/java/ir/konkur/planner/data/FromNow.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/HonestLines.kt` | `planner/src/main/java/ir/konkur/planner/data/HonestLines.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/LessonIndex.kt` | `planner/src/main/java/ir/konkur/planner/data/LessonIndex.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/NoHoursPush.kt` | `planner/src/main/java/ir/konkur/planner/data/NoHoursPush.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/NoteGuide.kt` | `planner/src/main/java/ir/konkur/planner/data/NoteGuide.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/Pause.kt` | `planner/src/main/java/ir/konkur/planner/data/Pause.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/data/PdfExport.kt` | `planner/src/main/java/ir/konkur/planner/data/PdfExport.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/data/Positive.kt` | `planner/src/main/java/ir/konkur/planner/data/Positive.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/Prefs.kt` | `planner/src/main/java/ir/konkur/planner/data/Prefs.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/data/QuoteCycle.kt` | `planner/src/main/java/ir/konkur/planner/data/QuoteCycle.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/Quotes.kt` | `planner/src/main/java/ir/konkur/planner/data/Quotes.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/data/ReplanDebounce.kt` | `planner/src/main/java/ir/konkur/planner/data/ReplanDebounce.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/Repository.kt` | `planner/src/main/java/ir/konkur/planner/data/Repository.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/data/SafBackup.kt` | `planner/src/main/java/ir/konkur/planner/data/SafBackup.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/ShortText.kt` | `planner/src/main/java/ir/konkur/planner/data/ShortText.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/Soldier.kt` | `planner/src/main/java/ir/konkur/planner/data/Soldier.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/SubjectFa.kt` | `planner/src/main/java/ir/konkur/planner/data/SubjectFa.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/TodayRows.kt` | `planner/src/main/java/ir/konkur/planner/data/TodayRows.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/Usage.kt` | `planner/src/main/java/ir/konkur/planner/data/Usage.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/UsedMinutes.kt` | `planner/src/main/java/ir/konkur/planner/data/UsedMinutes.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/V14Backup.kt` | `planner/src/main/java/ir/konkur/planner/data/V14Backup.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/V14Db.kt` | `planner/src/main/java/ir/konkur/planner/data/V14Db.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/V14Migration.kt` | `planner/src/main/java/ir/konkur/planner/data/V14Migration.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/V14Schema.kt` | `planner/src/main/java/ir/konkur/planner/data/V14Schema.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/V5Summary.kt` | `planner/src/main/java/ir/konkur/planner/data/V5Summary.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/data/V9Day.kt` | `planner/src/main/java/ir/konkur/planner/data/V9Day.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/data/W4Data.kt` | `planner/src/main/java/ir/konkur/planner/data/W4Data.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/focus/BlockScreen.kt` | `planner/src/main/java/ir/konkur/planner/focus/BlockScreen.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/focus/Focus.kt` | `planner/src/main/java/ir/konkur/planner/focus/Focus.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/focus/FocusAccessibility.kt` | `planner/src/main/java/ir/konkur/planner/focus/FocusAccessibility.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/focus/Guard.kt` | `planner/src/main/java/ir/konkur/planner/focus/Guard.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/island/IslandModel.kt` | `planner/src/main/java/ir/konkur/planner/island/IslandModel.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/island/IslandView.kt` | `planner/src/main/java/ir/konkur/planner/island/IslandView.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/island/IslandWindow.kt` | `planner/src/main/java/ir/konkur/planner/island/IslandWindow.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/notify/ActionOrder.kt` | `planner/src/main/java/ir/konkur/planner/notify/ActionOrder.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/AlarmActivity.kt` | `planner/src/main/java/ir/konkur/planner/notify/AlarmActivity.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/notify/Alarms.kt` | `planner/src/main/java/ir/konkur/planner/notify/Alarms.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/notify/Chrono.kt` | `planner/src/main/java/ir/konkur/planner/notify/Chrono.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/Evening.kt` | `planner/src/main/java/ir/konkur/planner/notify/Evening.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/notify/EveningLine.kt` | `planner/src/main/java/ir/konkur/planner/notify/EveningLine.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/LiveSpec.kt` | `planner/src/main/java/ir/konkur/planner/notify/LiveSpec.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/LiveStyle.kt` | `planner/src/main/java/ir/konkur/planner/notify/LiveStyle.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/notify/NextUp.kt` | `planner/src/main/java/ir/konkur/planner/notify/NextUp.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/NotifCard.kt` | `planner/src/main/java/ir/konkur/planner/notify/NotifCard.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/NotifFace.kt` | `planner/src/main/java/ir/konkur/planner/notify/NotifFace.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/NotifRender.kt` | `planner/src/main/java/ir/konkur/planner/notify/NotifRender.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/NotifText.kt` | `planner/src/main/java/ir/konkur/planner/notify/NotifText.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/NotifWork.kt` | `planner/src/main/java/ir/konkur/planner/notify/NotifWork.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/Notifications.kt` | `planner/src/main/java/ir/konkur/planner/notify/Notifications.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/notify/NvIds.kt` | `planner/src/main/java/ir/konkur/planner/notify/NvIds.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/Ongoing.kt` | `planner/src/main/java/ir/konkur/planner/notify/Ongoing.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/SessionLines.kt` | `planner/src/main/java/ir/konkur/planner/notify/SessionLines.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/TaskCard.kt` | `planner/src/main/java/ir/konkur/planner/notify/TaskCard.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/ToneCenter.kt` | `planner/src/main/java/ir/konkur/planner/notify/ToneCenter.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/notify/V131Rules.kt` | `planner/src/main/java/ir/konkur/planner/notify/V131Rules.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/V9Notify.kt` | `planner/src/main/java/ir/konkur/planner/notify/V9Notify.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/notify/WakeBed.kt` | `planner/src/main/java/ir/konkur/planner/notify/WakeBed.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/notify/WakePlan.kt` | `planner/src/main/java/ir/konkur/planner/notify/WakePlan.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/MainActivity.kt` | planner/src/main/java/ir/konkur/planner/ui/KonkurPlannerSection.kt + app MainActivity / PlannerLaunch (one launcher activity) | ادغام شد در |
| `app/src/main/java/ir/konkur/planner/ui/MainViewModel.kt` | `planner/src/main/java/ir/konkur/planner/ui/MainViewModel.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/WindowSizes.kt` | `planner/src/main/java/ir/konkur/planner/ui/WindowSizes.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/components/Charts.kt` | `planner/src/main/java/ir/konkur/planner/ui/components/Charts.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/components/Components.kt` | `planner/src/main/java/ir/konkur/planner/ui/components/Components.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/components/Graphics.kt` | `planner/src/main/java/ir/konkur/planner/ui/components/Graphics.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/components/Inputs.kt` | `planner/src/main/java/ir/konkur/planner/ui/components/Inputs.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/components/LogoPaths.kt` | `planner/src/main/java/ir/konkur/planner/ui/components/LogoPaths.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/components/Swipe.kt` | `planner/src/main/java/ir/konkur/planner/ui/components/Swipe.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/components/V14Kit.kt` | `planner/src/main/java/ir/konkur/planner/ui/components/V14Kit.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/components/V9Icons.kt` | `planner/src/main/java/ir/konkur/planner/ui/components/V9Icons.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/CalendarScreen.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/CalendarScreen.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/FocusScreen.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/FocusScreen.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/FontSettings.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/FontSettings.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/HomeScreen.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/HomeScreen.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/LogScreen.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/LogScreen.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/MethodGuide.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/MethodGuide.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/NahaeiCalc.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/NahaeiCalc.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/OnboardingScreen.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/OnboardingScreen.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/PdfScreen.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/PdfScreen.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/PlanLayouts.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/PlanLayouts.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/PlanModes.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/PlanModes.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/PlanScreen.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/PlanScreen.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/QuotesScreen.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/QuotesScreen.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/SettingsScreens.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/SettingsScreens.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/SettingsV3.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/SettingsV3.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/Shared.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/Shared.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/StatsScreen.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/StatsScreen.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/StyleScreens.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/StyleScreens.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V13Fonts.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V13Fonts.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V13Hubs.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V13Hubs.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V14Capacity.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V14Capacity.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/V14Flash.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V14Flash.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V14Notebook.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V14Notebook.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/V14Report.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V14Report.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V14Tools.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V14Tools.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V14Typo.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V14Typo.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/V14Voice.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V14Voice.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V152Coverage.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V152Coverage.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/ui/screens/V5Screens.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V5Screens.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V6Screens.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V6Screens.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V7Settings.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V7Settings.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V8Feasibility.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V8Feasibility.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V9Calc.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V9Calc.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V9NoteGuide.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V9NoteGuide.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V9School.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V9School.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/V9Suspect.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/V9Suspect.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/screens/WakeBedScreen.kt` | `planner/src/main/java/ir/konkur/planner/ui/screens/WakeBedScreen.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/ui/theme/Theme.kt` | `planner/src/main/java/ir/konkur/planner/ui/theme/Theme.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/v14/AnswerSheet.kt` | `planner/src/main/java/ir/konkur/planner/v14/AnswerSheet.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/v14/EnergySwap.kt` | `planner/src/main/java/ir/konkur/planner/v14/EnergySwap.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/v14/Fsrs.kt` | `planner/src/main/java/ir/konkur/planner/v14/Fsrs.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/v14/KonkurSubjects.kt` | `planner/src/main/java/ir/konkur/planner/v14/KonkurSubjects.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/v14/QuickTile.kt` | `planner/src/main/java/ir/konkur/planner/v14/QuickTile.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/v14/ReportCard.kt` | `planner/src/main/java/ir/konkur/planner/v14/ReportCard.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/v14/TimePacks.kt` | `planner/src/main/java/ir/konkur/planner/v14/TimePacks.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/v14/V14Repo.kt` | `planner/src/main/java/ir/konkur/planner/v14/V14Repo.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/v14/WrongReturn.kt` | `planner/src/main/java/ir/konkur/planner/v14/WrongReturn.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/widget/QuoteFit.kt` | `planner/src/main/java/ir/konkur/planner/widget/QuoteFit.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/widget/W4.kt` | `planner/src/main/java/ir/konkur/planner/widget/W4.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/java/ir/konkur/planner/widget/W4Res.kt` | `planner/src/main/java/ir/konkur/planner/widget/W4Res.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/widget/W4Text.kt` | `planner/src/main/java/ir/konkur/planner/widget/W4Text.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/widget/WidgetConfigActivity.kt` | `planner/src/main/java/ir/konkur/planner/widget/WidgetConfigActivity.kt` | یکسان |
| `app/src/main/java/ir/konkur/planner/widget/Widgets.kt` | `planner/src/main/java/ir/konkur/planner/widget/Widgets.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/drawable-night/ic_launcher_background.xml` | `planner/src/main/res/drawable-night/kp_ic_launcher_background.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/drawable-night/ic_launcher_foreground.xml` | `planner/src/main/res/drawable-night/kp_ic_launcher_foreground.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/drawable-night/nv_bg_moon.xml` | `planner/src/main/res/drawable-night/nv_bg_moon.xml` | یکسان |
| `app/src/main/res/drawable-night/nv_bg_sunrise.xml` | `planner/src/main/res/drawable-night/nv_bg_sunrise.xml` | یکسان |
| `app/src/main/res/drawable-night/st_done.xml` | `planner/src/main/res/drawable-night/st_done.xml` | یکسان |
| `app/src/main/res/drawable-night/st_done_sm.xml` | `planner/src/main/res/drawable-night/st_done_sm.xml` | یکسان |
| `app/src/main/res/drawable-night/st_missed.xml` | `planner/src/main/res/drawable-night/st_missed.xml` | یکسان |
| `app/src/main/res/drawable-night/st_missed_sm.xml` | `planner/src/main/res/drawable-night/st_missed_sm.xml` | یکسان |
| `app/src/main/res/drawable-night/st_partial.xml` | `planner/src/main/res/drawable-night/st_partial.xml` | یکسان |
| `app/src/main/res/drawable-night/st_partial_sm.xml` | `planner/src/main/res/drawable-night/st_partial_sm.xml` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_bars.png` | `planner/src/main/res/drawable-nodpi/w4prev_bars.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_book.png` | `planner/src/main/res/drawable-nodpi/w4prev_book.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_clock.png` | `planner/src/main/res/drawable-nodpi/w4prev_clock.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_date.png` | `planner/src/main/res/drawable-nodpi/w4prev_date.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_dayprog.png` | `planner/src/main/res/drawable-nodpi/w4prev_dayprog.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_feedback.png` | `planner/src/main/res/drawable-nodpi/w4prev_feedback.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_heat.png` | `planner/src/main/res/drawable-nodpi/w4prev_heat.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_konkur.png` | `planner/src/main/res/drawable-nodpi/w4prev_konkur.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_month.png` | `planner/src/main/res/drawable-nodpi/w4prev_month.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_nahaei.png` | `planner/src/main/res/drawable-nodpi/w4prev_nahaei.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_next.png` | `planner/src/main/res/drawable-nodpi/w4prev_next.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_next3.png` | `planner/src/main/res/drawable-nodpi/w4prev_next3.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_overall.png` | `planner/src/main/res/drawable-nodpi/w4prev_overall.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_pass.png` | `planner/src/main/res/drawable-nodpi/w4prev_pass.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_quick.png` | `planner/src/main/res/drawable-nodpi/w4prev_quick.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_quote.png` | `planner/src/main/res/drawable-nodpi/w4prev_quote.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_report.png` | `planner/src/main/res/drawable-nodpi/w4prev_report.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_reviews.png` | `planner/src/main/res/drawable-nodpi/w4prev_reviews.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_ring.png` | `planner/src/main/res/drawable-nodpi/w4prev_ring.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_sarbaz.png` | `planner/src/main/res/drawable-nodpi/w4prev_sarbaz.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_sarbaz_quick.png` | `planner/src/main/res/drawable-nodpi/w4prev_sarbaz_quick.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_streak.png` | `planner/src/main/res/drawable-nodpi/w4prev_streak.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_subjects.png` | `planner/src/main/res/drawable-nodpi/w4prev_subjects.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_tests.png` | `planner/src/main/res/drawable-nodpi/w4prev_tests.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_timeline.png` | `planner/src/main/res/drawable-nodpi/w4prev_timeline.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_timer.png` | `planner/src/main/res/drawable-nodpi/w4prev_timer.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_tip.png` | `planner/src/main/res/drawable-nodpi/w4prev_tip.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_today.png` | `planner/src/main/res/drawable-nodpi/w4prev_today.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_tomorrow.png` | `planner/src/main/res/drawable-nodpi/w4prev_tomorrow.png` | یکسان |
| `app/src/main/res/drawable-nodpi/w4prev_week.png` | `planner/src/main/res/drawable-nodpi/w4prev_week.png` | یکسان |
| `app/src/main/res/drawable/avd_bell.xml` | `planner/src/main/res/drawable/avd_bell.xml` | یکسان |
| `app/src/main/res/drawable/avd_check.xml` | `planner/src/main/res/drawable/avd_check.xml` | یکسان |
| `app/src/main/res/drawable/avd_play_pause.xml` | `planner/src/main/res/drawable/avd_play_pause.xml` | یکسان |
| `app/src/main/res/drawable/ic_launcher_background.xml` | `planner/src/main/res/drawable/kp_ic_launcher_background.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/drawable/ic_launcher_background_dark.xml` | `planner/src/main/res/drawable/kp_ic_launcher_background_dark.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/drawable/ic_launcher_background_light.xml` | `planner/src/main/res/drawable/kp_ic_launcher_background_light.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/drawable/ic_launcher_foreground.xml` | `planner/src/main/res/drawable/kp_ic_launcher_foreground.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/drawable/ic_launcher_foreground_dark.xml` | `planner/src/main/res/drawable/kp_ic_launcher_foreground_dark.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/drawable/ic_launcher_foreground_light.xml` | `planner/src/main/res/drawable/kp_ic_launcher_foreground_light.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/drawable/ic_launcher_monochrome.xml` | `planner/src/main/res/drawable/kp_ic_launcher_monochrome.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/drawable/ic_sc_cards.xml` | `planner/src/main/res/drawable/ic_sc_cards.xml` | یکسان |
| `app/src/main/res/drawable/ic_sc_doubt.xml` | `planner/src/main/res/drawable/ic_sc_doubt.xml` | یکسان |
| `app/src/main/res/drawable/ic_sc_play.xml` | `planner/src/main/res/drawable/ic_sc_play.xml` | یکسان |
| `app/src/main/res/drawable/ic_sc_wrong.xml` | `planner/src/main/res/drawable/ic_sc_wrong.xml` | یکسان |
| `app/src/main/res/drawable/ic_stat_bed.xml` | `planner/src/main/res/drawable/ic_stat_bed.xml` | یکسان |
| `app/src/main/res/drawable/ic_stat_book.xml` | `planner/src/main/res/drawable/ic_stat_book.xml` | یکسان |
| `app/src/main/res/drawable/ic_stat_break.xml` | `planner/src/main/res/drawable/ic_stat_break.xml` | یکسان |
| `app/src/main/res/drawable/ic_stat_exam.xml` | `planner/src/main/res/drawable/ic_stat_exam.xml` | یکسان |
| `app/src/main/res/drawable/ic_stat_review.xml` | `planner/src/main/res/drawable/ic_stat_review.xml` | یکسان |
| `app/src/main/res/drawable/ic_stat_shield.xml` | `planner/src/main/res/drawable/ic_stat_shield.xml` | یکسان |
| `app/src/main/res/drawable/ic_stat_study.xml` | `planner/src/main/res/drawable/ic_stat_study.xml` | یکسان |
| `app/src/main/res/drawable/ic_stat_test.xml` | `planner/src/main/res/drawable/ic_stat_test.xml` | یکسان |
| `app/src/main/res/drawable/ic_stat_wake.xml` | `planner/src/main/res/drawable/ic_stat_wake.xml` | یکسان |
| `app/src/main/res/drawable/ic_tile_session.xml` | `planner/src/main/res/drawable/ic_tile_session.xml` | یکسان |
| `app/src/main/res/drawable/ic_today_fold.xml` | `planner/src/main/res/drawable/ic_today_fold.xml` | یکسان |
| `app/src/main/res/drawable/ic_today_unfold.xml` | `planner/src/main/res/drawable/ic_today_unfold.xml` | یکسان |
| `app/src/main/res/drawable/nv_bar.xml` | `planner/src/main/res/drawable/nv_bar.xml` | یکسان |
| `app/src/main/res/drawable/nv_bg_moon.xml` | `planner/src/main/res/drawable/nv_bg_moon.xml` | یکسان |
| `app/src/main/res/drawable/nv_bg_sunrise.xml` | `planner/src/main/res/drawable/nv_bg_sunrise.xml` | یکسان |
| `app/src/main/res/drawable/nv_circle.xml` | `planner/src/main/res/drawable/nv_circle.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_abc.xml` | `planner/src/main/res/drawable/nv_ic_abc.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_arabic.xml` | `planner/src/main/res/drawable/nv_ic_arabic.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_book.xml` | `planner/src/main/res/drawable/nv_ic_book.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_brain.xml` | `planner/src/main/res/drawable/nv_ic_brain.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_bulb.xml` | `planner/src/main/res/drawable/nv_ic_bulb.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_coins.xml` | `planner/src/main/res/drawable/nv_ic_coins.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_column.xml` | `planner/src/main/res/drawable/nv_ic_column.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_crescent.xml` | `planner/src/main/res/drawable/nv_ic_crescent.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_cup.xml` | `planner/src/main/res/drawable/nv_ic_cup.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_exam.xml` | `planner/src/main/res/drawable/nv_ic_exam.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_globe.xml` | `planner/src/main/res/drawable/nv_ic_globe.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_heart.xml` | `planner/src/main/res/drawable/nv_ic_heart.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_moon.xml` | `planner/src/main/res/drawable/nv_ic_moon.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_pause.xml` | `planner/src/main/res/drawable/nv_ic_pause.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_people.xml` | `planner/src/main/res/drawable/nv_ic_people.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_quill.xml` | `planner/src/main/res/drawable/nv_ic_quill.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_school.xml` | `planner/src/main/res/drawable/nv_ic_school.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_shield.xml` | `planner/src/main/res/drawable/nv_ic_shield.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_sigma.xml` | `planner/src/main/res/drawable/nv_ic_sigma.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_sun.xml` | `planner/src/main/res/drawable/nv_ic_sun.xml` | یکسان |
| `app/src/main/res/drawable/nv_ic_test.xml` | `planner/src/main/res/drawable/nv_ic_test.xml` | یکسان |
| `app/src/main/res/drawable/nv_k_analysis.xml` | `planner/src/main/res/drawable/nv_k_analysis.xml` | یکسان |
| `app/src/main/res/drawable/nv_k_break.xml` | `planner/src/main/res/drawable/nv_k_break.xml` | یکسان |
| `app/src/main/res/drawable/nv_k_exam.xml` | `planner/src/main/res/drawable/nv_k_exam.xml` | یکسان |
| `app/src/main/res/drawable/nv_k_moon.xml` | `planner/src/main/res/drawable/nv_k_moon.xml` | یکسان |
| `app/src/main/res/drawable/nv_k_read.xml` | `planner/src/main/res/drawable/nv_k_read.xml` | یکسان |
| `app/src/main/res/drawable/nv_k_review.xml` | `planner/src/main/res/drawable/nv_k_review.xml` | یکسان |
| `app/src/main/res/drawable/nv_k_sun.xml` | `planner/src/main/res/drawable/nv_k_sun.xml` | یکسان |
| `app/src/main/res/drawable/nv_k_test.xml` | `planner/src/main/res/drawable/nv_k_test.xml` | یکسان |
| `app/src/main/res/drawable/nv_k_video.xml` | `planner/src/main/res/drawable/nv_k_video.xml` | یکسان |
| `app/src/main/res/drawable/nv_pill.xml` | `planner/src/main/res/drawable/nv_pill.xml` | یکسان |
| `app/src/main/res/drawable/nv_prog_thick.xml` | `planner/src/main/res/drawable/nv_prog_thick.xml` | یکسان |
| `app/src/main/res/drawable/nv_prog_thin.xml` | `planner/src/main/res/drawable/nv_prog_thin.xml` | یکسان |
| `app/src/main/res/drawable/nv_round.xml` | `planner/src/main/res/drawable/nv_round.xml` | یکسان |
| `app/src/main/res/drawable/nv_sq.xml` | `planner/src/main/res/drawable/nv_sq.xml` | یکسان |
| `app/src/main/res/drawable/st_done.xml` | `planner/src/main/res/drawable/st_done.xml` | یکسان |
| `app/src/main/res/drawable/st_done_sm.xml` | `planner/src/main/res/drawable/st_done_sm.xml` | یکسان |
| `app/src/main/res/drawable/st_missed.xml` | `planner/src/main/res/drawable/st_missed.xml` | یکسان |
| `app/src/main/res/drawable/st_missed_sm.xml` | `planner/src/main/res/drawable/st_missed_sm.xml` | یکسان |
| `app/src/main/res/drawable/st_partial.xml` | `planner/src/main/res/drawable/st_partial.xml` | یکسان |
| `app/src/main/res/drawable/st_partial_sm.xml` | `planner/src/main/res/drawable/st_partial_sm.xml` | یکسان |
| `app/src/main/res/drawable/w4_bar_clip.xml` | `planner/src/main/res/drawable/w4_bar_clip.xml` | یکسان |
| `app/src/main/res/drawable/w4_bar_fill.xml` | `planner/src/main/res/drawable/w4_bar_fill.xml` | یکسان |
| `app/src/main/res/drawable/w4_bar_track.xml` | `planner/src/main/res/drawable/w4_bar_track.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_preview.xml` | `planner/src/main/res/drawable/w4_bg_preview.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_r0.xml` | `planner/src/main/res/drawable/w4_bg_r0.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_r12.xml` | `planner/src/main/res/drawable/w4_bg_r12.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_r16.xml` | `planner/src/main/res/drawable/w4_bg_r16.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_r20.xml` | `planner/src/main/res/drawable/w4_bg_r20.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_r24.xml` | `planner/src/main/res/drawable/w4_bg_r24.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_r28.xml` | `planner/src/main/res/drawable/w4_bg_r28.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_r32.xml` | `planner/src/main/res/drawable/w4_bg_r32.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_r40.xml` | `planner/src/main/res/drawable/w4_bg_r40.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_r8.xml` | `planner/src/main/res/drawable/w4_bg_r8.xml` | یکسان |
| `app/src/main/res/drawable/w4_bg_sys.xml` | `planner/src/main/res/drawable/w4_bg_sys.xml` | یکسان |
| `app/src/main/res/drawable/w4_btn.xml` | `planner/src/main/res/drawable/w4_btn.xml` | یکسان |
| `app/src/main/res/drawable/w4_cell.xml` | `planner/src/main/res/drawable/w4_cell.xml` | یکسان |
| `app/src/main/res/drawable/w4_col_clip.xml` | `planner/src/main/res/drawable/w4_col_clip.xml` | یکسان |
| `app/src/main/res/drawable/w4_col_fill.xml` | `planner/src/main/res/drawable/w4_col_fill.xml` | یکسان |
| `app/src/main/res/drawable/w4_col_track.xml` | `planner/src/main/res/drawable/w4_col_track.xml` | یکسان |
| `app/src/main/res/drawable/w4_dot.xml` | `planner/src/main/res/drawable/w4_dot.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_book.xml` | `planner/src/main/res/drawable/w4_ic_book.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_bulb.xml` | `planner/src/main/res/drawable/w4_ic_bulb.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_cal.xml` | `planner/src/main/res/drawable/w4_ic_cal.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_chart.xml` | `planner/src/main/res/drawable/w4_ic_chart.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_check.xml` | `planner/src/main/res/drawable/w4_ic_check.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_clock.xml` | `planner/src/main/res/drawable/w4_ic_clock.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_flame.xml` | `planner/src/main/res/drawable/w4_ic_flame.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_moon.xml` | `planner/src/main/res/drawable/w4_ic_moon.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_play.xml` | `planner/src/main/res/drawable/w4_ic_play.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_quote.xml` | `planner/src/main/res/drawable/w4_ic_quote.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_refresh.xml` | `planner/src/main/res/drawable/w4_ic_refresh.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_review.xml` | `planner/src/main/res/drawable/w4_ic_review.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_school.xml` | `planner/src/main/res/drawable/w4_ic_school.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_spark.xml` | `planner/src/main/res/drawable/w4_ic_spark.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_star.xml` | `planner/src/main/res/drawable/w4_ic_star.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_target.xml` | `planner/src/main/res/drawable/w4_ic_target.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_test.xml` | `planner/src/main/res/drawable/w4_ic_test.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_timer.xml` | `planner/src/main/res/drawable/w4_ic_timer.xml` | یکسان |
| `app/src/main/res/drawable/w4_ic_word.xml` | `planner/src/main/res/drawable/w4_ic_word.xml` | یکسان |
| `app/src/main/res/drawable/w4_ring_prog.xml` | `planner/src/main/res/drawable/w4_ring_prog.xml` | یکسان |
| `app/src/main/res/drawable/w4_ring_track.xml` | `planner/src/main/res/drawable/w4_ring_track.xml` | یکسان |
| `app/src/main/res/drawable/w4_touch.xml` | `planner/src/main/res/drawable/w4_touch.xml` | یکسان |
| `app/src/main/res/drawable/widget_loading.xml` | `planner/src/main/res/drawable/widget_loading.xml` | یکسان |
| `app/src/main/res/font/amiriquran_regular.ttf` | `planner/src/main/res/font/amiriquran_regular.ttf` | یکسان |
| `app/src/main/res/font/estedad_bold.ttf` | `planner/src/main/res/font/estedad_bold.ttf` | یکسان |
| `app/src/main/res/font/estedad_regular.ttf` | `planner/src/main/res/font/estedad_regular.ttf` | یکسان |
| `app/src/main/res/font/gf_alexandria.ttf` | `planner/src/main/res/font/gf_alexandria.ttf` | یکسان |
| `app/src/main/res/font/gf_katibeh.ttf` | `planner/src/main/res/font/gf_katibeh.ttf` | یکسان |
| `app/src/main/res/font/gf_lateef.ttf` | `planner/src/main/res/font/gf_lateef.ttf` | یکسان |
| `app/src/main/res/font/gf_marhey.ttf` | `planner/src/main/res/font/gf_marhey.ttf` | یکسان |
| `app/src/main/res/font/gf_markazi.ttf` | `planner/src/main/res/font/gf_markazi.ttf` | یکسان |
| `app/src/main/res/font/gf_mirza.ttf` | `planner/src/main/res/font/gf_mirza.ttf` | یکسان |
| `app/src/main/res/font/gf_mirza_bold.ttf` | `planner/src/main/res/font/gf_mirza_bold.ttf` | یکسان |
| `app/src/main/res/font/gf_notokufi.ttf` | `planner/src/main/res/font/gf_notokufi.ttf` | یکسان |
| `app/src/main/res/font/gf_notosans.ttf` | `planner/src/main/res/font/gf_notosans.ttf` | یکسان |
| `app/src/main/res/font/gf_plex.ttf` | `planner/src/main/res/font/gf_plex.ttf` | یکسان |
| `app/src/main/res/font/gf_plex_bold.ttf` | `planner/src/main/res/font/gf_plex_bold.ttf` | یکسان |
| `app/src/main/res/font/gf_rubik.ttf` | `planner/src/main/res/font/gf_rubik.ttf` | یکسان |
| `app/src/main/res/font/gf_ruqaa.ttf` | `planner/src/main/res/font/gf_ruqaa.ttf` | یکسان |
| `app/src/main/res/font/gf_schnew.ttf` | `planner/src/main/res/font/gf_schnew.ttf` | یکسان |
| `app/src/main/res/font/lalezar_regular.ttf` | `planner/src/main/res/font/lalezar_regular.ttf` | یکسان |
| `app/src/main/res/font/notonaskh_regular.ttf` | `planner/src/main/res/font/notonaskh_regular.ttf` | یکسان |
| `app/src/main/res/font/notonastaliq_regular.ttf` | `planner/src/main/res/font/notonastaliq_regular.ttf` | یکسان |
| `app/src/main/res/font/sahel_black.ttf` | `planner/src/main/res/font/sahel_black.ttf` | یکسان |
| `app/src/main/res/font/sahel_bold.ttf` | `planner/src/main/res/font/sahel_bold.ttf` | یکسان |
| `app/src/main/res/font/sahel_fd_bold.ttf` | `planner/src/main/res/font/sahel_fd_bold.ttf` | یکسان |
| `app/src/main/res/font/sahel_ld_black.ttf` | `planner/src/main/res/font/sahel_ld_black.ttf` | یکسان |
| `app/src/main/res/font/sahel_ld_bold.ttf` | `planner/src/main/res/font/sahel_ld_bold.ttf` | یکسان |
| `app/src/main/res/font/sahel_ld_regular.ttf` | `planner/src/main/res/font/sahel_ld_regular.ttf` | یکسان |
| `app/src/main/res/font/sahel_regular.ttf` | `planner/src/main/res/font/sahel_regular.ttf` | یکسان |
| `app/src/main/res/font/samim_bold.ttf` | `planner/src/main/res/font/samim_bold.ttf` | یکسان |
| `app/src/main/res/font/samim_fd_bold.ttf` | `planner/src/main/res/font/samim_fd_bold.ttf` | یکسان |
| `app/src/main/res/font/samim_ld_bold.ttf` | `planner/src/main/res/font/samim_ld_bold.ttf` | یکسان |
| `app/src/main/res/font/samim_ld_regular.ttf` | `planner/src/main/res/font/samim_ld_regular.ttf` | یکسان |
| `app/src/main/res/font/samim_regular.ttf` | `planner/src/main/res/font/samim_regular.ttf` | یکسان |
| `app/src/main/res/font/scheherazade_bold.ttf` | `planner/src/main/res/font/kp_scheherazade_bold.ttf` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/font/scheherazade_regular.ttf` | `planner/src/main/res/font/scheherazade_regular.ttf` | یکسان |
| `app/src/main/res/font/shabnam_bold.ttf` | `planner/src/main/res/font/shabnam_bold.ttf` | یکسان |
| `app/src/main/res/font/shabnam_fd_bold.ttf` | `planner/src/main/res/font/shabnam_fd_bold.ttf` | یکسان |
| `app/src/main/res/font/shabnam_ld_bold.ttf` | `planner/src/main/res/font/shabnam_ld_bold.ttf` | یکسان |
| `app/src/main/res/font/shabnam_ld_regular.ttf` | `planner/src/main/res/font/shabnam_ld_regular.ttf` | یکسان |
| `app/src/main/res/font/shabnam_regular.ttf` | `planner/src/main/res/font/shabnam_regular.ttf` | یکسان |
| `app/src/main/res/font/vazirmatn_black.ttf` | `planner/src/main/res/font/vazirmatn_black.ttf` | یکسان |
| `app/src/main/res/font/vazirmatn_bold.ttf` | `planner/src/main/res/font/kp_vazirmatn_bold.ttf` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/font/vazirmatn_fd_bold.ttf` | `planner/src/main/res/font/vazirmatn_fd_bold.ttf` | یکسان |
| `app/src/main/res/font/vazirmatn_fd_regular.ttf` | `planner/src/main/res/font/vazirmatn_fd_regular.ttf` | یکسان |
| `app/src/main/res/font/vazirmatn_ld_black.ttf` | `planner/src/main/res/font/vazirmatn_ld_black.ttf` | یکسان |
| `app/src/main/res/font/vazirmatn_ld_bold.ttf` | `planner/src/main/res/font/vazirmatn_ld_bold.ttf` | یکسان |
| `app/src/main/res/font/vazirmatn_ld_medium.ttf` | `planner/src/main/res/font/vazirmatn_ld_medium.ttf` | یکسان |
| `app/src/main/res/font/vazirmatn_ld_regular.ttf` | `planner/src/main/res/font/vazirmatn_ld_regular.ttf` | یکسان |
| `app/src/main/res/font/vazirmatn_medium.ttf` | `planner/src/main/res/font/kp_vazirmatn_medium.ttf` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/font/vazirmatn_regular.ttf` | `planner/src/main/res/font/vazirmatn_regular.ttf` | یکسان |
| `app/src/main/res/layout/nf_big.xml` | `planner/src/main/res/layout/nf_big.xml` | یکسان |
| `app/src/main/res/layout/nf_small.xml` | `planner/src/main/res/layout/nf_small.xml` | یکسان |
| `app/src/main/res/layout/notif_big.xml` | `planner/src/main/res/layout/notif_big.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/notif_small.xml` | `planner/src/main/res/layout/notif_small.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_band_c.xml` | `planner/src/main/res/layout/nv_band_c.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_band_l.xml` | `planner/src/main/res/layout/nv_band_l.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_band_r.xml` | `planner/src/main/res/layout/nv_band_r.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_card_c.xml` | `planner/src/main/res/layout/nv_card_c.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_card_l.xml` | `planner/src/main/res/layout/nv_card_l.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_card_r.xml` | `planner/src/main/res/layout/nv_card_r.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_compact_c.xml` | `planner/src/main/res/layout/nv_compact_c.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_compact_l.xml` | `planner/src/main/res/layout/nv_compact_l.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_compact_r.xml` | `planner/src/main/res/layout/nv_compact_r.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_hero_c.xml` | `planner/src/main/res/layout/nv_hero_c.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_hero_l.xml` | `planner/src/main/res/layout/nv_hero_l.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_hero_r.xml` | `planner/src/main/res/layout/nv_hero_r.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_hu_c.xml` | `planner/src/main/res/layout/nv_hu_c.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_hu_l.xml` | `planner/src/main/res/layout/nv_hu_l.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_hu_r.xml` | `planner/src/main/res/layout/nv_hu_r.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_small_c.xml` | `planner/src/main/res/layout/nv_small_c.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_small_l.xml` | `planner/src/main/res/layout/nv_small_l.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_small_r.xml` | `planner/src/main/res/layout/nv_small_r.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_split_c.xml` | `planner/src/main/res/layout/nv_split_c.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_split_l.xml` | `planner/src/main/res/layout/nv_split_l.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/nv_split_r.xml` | `planner/src/main/res/layout/nv_split_r.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_bar_sah.xml` | `planner/src/main/res/layout/w4_bar_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_bar_sam.xml` | `planner/src/main/res/layout/w4_bar_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_bar_sha.xml` | `planner/src/main/res/layout/w4_bar_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_bar_vaz.xml` | `planner/src/main/res/layout/w4_bar_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_big_sah.xml` | `planner/src/main/res/layout/w4_big_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_big_sam.xml` | `planner/src/main/res/layout/w4_big_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_big_sha.xml` | `planner/src/main/res/layout/w4_big_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_big_vaz.xml` | `planner/src/main/res/layout/w4_big_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_btn_sah.xml` | `planner/src/main/res/layout/w4_btn_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_btn_sam.xml` | `planner/src/main/res/layout/w4_btn_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_btn_sha.xml` | `planner/src/main/res/layout/w4_btn_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_btn_vaz.xml` | `planner/src/main/res/layout/w4_btn_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_cell_sah.xml` | `planner/src/main/res/layout/w4_cell_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_cell_sam.xml` | `planner/src/main/res/layout/w4_cell_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_cell_sha.xml` | `planner/src/main/res/layout/w4_cell_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_cell_vaz.xml` | `planner/src/main/res/layout/w4_cell_vaz.xml` | یکسان |
| `app/src/main/res/layout/w4_col_sah.xml` | `planner/src/main/res/layout/w4_col_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_col_sam.xml` | `planner/src/main/res/layout/w4_col_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_col_sha.xml` | `planner/src/main/res/layout/w4_col_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_col_vaz.xml` | `planner/src/main/res/layout/w4_col_vaz.xml` | یکسان |
| `app/src/main/res/layout/w4_gap.xml` | `planner/src/main/res/layout/w4_gap.xml` | یکسان |
| `app/src/main/res/layout/w4_hbox.xml` | `planner/src/main/res/layout/w4_hbox.xml` | یکسان |
| `app/src/main/res/layout/w4_hboxl.xml` | `planner/src/main/res/layout/w4_hboxl.xml` | یکسان |
| `app/src/main/res/layout/w4_hboxw.xml` | `planner/src/main/res/layout/w4_hboxw.xml` | یکسان |
| `app/src/main/res/layout/w4_head_sah.xml` | `planner/src/main/res/layout/w4_head_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_head_sam.xml` | `planner/src/main/res/layout/w4_head_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_head_sha.xml` | `planner/src/main/res/layout/w4_head_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_head_vaz.xml` | `planner/src/main/res/layout/w4_head_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_img.xml` | `planner/src/main/res/layout/w4_img.xml` | یکسان |
| `app/src/main/res/layout/w4_line_sah.xml` | `planner/src/main/res/layout/w4_line_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_line_sam.xml` | `planner/src/main/res/layout/w4_line_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_line_sha.xml` | `planner/src/main/res/layout/w4_line_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_line_vaz.xml` | `planner/src/main/res/layout/w4_line_vaz.xml` | یکسان |
| `app/src/main/res/layout/w4_lineb_sah.xml` | `planner/src/main/res/layout/w4_lineb_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_lineb_sam.xml` | `planner/src/main/res/layout/w4_lineb_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_lineb_sha.xml` | `planner/src/main/res/layout/w4_lineb_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_lineb_vaz.xml` | `planner/src/main/res/layout/w4_lineb_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_loading.xml` | `planner/src/main/res/layout/w4_loading.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_nbig_sah.xml` | `planner/src/main/res/layout/w4_nbig_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_nbig_sam.xml` | `planner/src/main/res/layout/w4_nbig_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_nbig_sha.xml` | `planner/src/main/res/layout/w4_nbig_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_nbig_vaz.xml` | `planner/src/main/res/layout/w4_nbig_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_nsmall_sah.xml` | `planner/src/main/res/layout/w4_nsmall_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_nsmall_sam.xml` | `planner/src/main/res/layout/w4_nsmall_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_nsmall_sha.xml` | `planner/src/main/res/layout/w4_nsmall_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_nsmall_vaz.xml` | `planner/src/main/res/layout/w4_nsmall_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_para_sah.xml` | `planner/src/main/res/layout/w4_para_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_para_sam.xml` | `planner/src/main/res/layout/w4_para_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_para_sha.xml` | `planner/src/main/res/layout/w4_para_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_para_vaz.xml` | `planner/src/main/res/layout/w4_para_vaz.xml` | یکسان |
| `app/src/main/res/layout/w4_ring_sah.xml` | `planner/src/main/res/layout/w4_ring_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_ring_sam.xml` | `planner/src/main/res/layout/w4_ring_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_ring_sha.xml` | `planner/src/main/res/layout/w4_ring_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_ring_vaz.xml` | `planner/src/main/res/layout/w4_ring_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_root.xml` | `planner/src/main/res/layout/w4_root.xml` | یکسان |
| `app/src/main/res/layout/w4_row_sah.xml` | `planner/src/main/res/layout/w4_row_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_row_sam.xml` | `planner/src/main/res/layout/w4_row_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_row_sha.xml` | `planner/src/main/res/layout/w4_row_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_row_vaz.xml` | `planner/src/main/res/layout/w4_row_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_slot.xml` | `planner/src/main/res/layout/w4_slot.xml` | یکسان |
| `app/src/main/res/layout/w4_space.xml` | `planner/src/main/res/layout/w4_space.xml` | یکسان |
| `app/src/main/res/layout/w4_stat_sah.xml` | `planner/src/main/res/layout/w4_stat_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_stat_sam.xml` | `planner/src/main/res/layout/w4_stat_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_stat_sha.xml` | `planner/src/main/res/layout/w4_stat_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_stat_vaz.xml` | `planner/src/main/res/layout/w4_stat_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_tclock_sah.xml` | `planner/src/main/res/layout/w4_tclock_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_tclock_sam.xml` | `planner/src/main/res/layout/w4_tclock_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_tclock_sha.xml` | `planner/src/main/res/layout/w4_tclock_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_tclock_vaz.xml` | `planner/src/main/res/layout/w4_tclock_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_timer_sah.xml` | `planner/src/main/res/layout/w4_timer_sah.xml` | یکسان |
| `app/src/main/res/layout/w4_timer_sam.xml` | `planner/src/main/res/layout/w4_timer_sam.xml` | یکسان |
| `app/src/main/res/layout/w4_timer_sha.xml` | `planner/src/main/res/layout/w4_timer_sha.xml` | یکسان |
| `app/src/main/res/layout/w4_timer_vaz.xml` | `planner/src/main/res/layout/w4_timer_vaz.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/layout/w4_vbox.xml` | `planner/src/main/res/layout/w4_vbox.xml` | یکسان |
| `app/src/main/res/layout/w4_vboxw.xml` | `planner/src/main/res/layout/w4_vboxw.xml` | یکسان |
| `app/src/main/res/layout/w4p_bars.xml` | `planner/src/main/res/layout/w4p_bars.xml` | یکسان |
| `app/src/main/res/layout/w4p_book.xml` | `planner/src/main/res/layout/w4p_book.xml` | یکسان |
| `app/src/main/res/layout/w4p_clock.xml` | `planner/src/main/res/layout/w4p_clock.xml` | یکسان |
| `app/src/main/res/layout/w4p_date.xml` | `planner/src/main/res/layout/w4p_date.xml` | یکسان |
| `app/src/main/res/layout/w4p_dayprog.xml` | `planner/src/main/res/layout/w4p_dayprog.xml` | یکسان |
| `app/src/main/res/layout/w4p_feedback.xml` | `planner/src/main/res/layout/w4p_feedback.xml` | یکسان |
| `app/src/main/res/layout/w4p_heat.xml` | `planner/src/main/res/layout/w4p_heat.xml` | یکسان |
| `app/src/main/res/layout/w4p_konkur.xml` | `planner/src/main/res/layout/w4p_konkur.xml` | یکسان |
| `app/src/main/res/layout/w4p_month.xml` | `planner/src/main/res/layout/w4p_month.xml` | یکسان |
| `app/src/main/res/layout/w4p_nahaei.xml` | `planner/src/main/res/layout/w4p_nahaei.xml` | یکسان |
| `app/src/main/res/layout/w4p_next.xml` | `planner/src/main/res/layout/w4p_next.xml` | یکسان |
| `app/src/main/res/layout/w4p_next3.xml` | `planner/src/main/res/layout/w4p_next3.xml` | یکسان |
| `app/src/main/res/layout/w4p_overall.xml` | `planner/src/main/res/layout/w4p_overall.xml` | یکسان |
| `app/src/main/res/layout/w4p_pass.xml` | `planner/src/main/res/layout/w4p_pass.xml` | یکسان |
| `app/src/main/res/layout/w4p_quick.xml` | `planner/src/main/res/layout/w4p_quick.xml` | یکسان |
| `app/src/main/res/layout/w4p_quote.xml` | `planner/src/main/res/layout/w4p_quote.xml` | یکسان |
| `app/src/main/res/layout/w4p_report.xml` | `planner/src/main/res/layout/w4p_report.xml` | یکسان |
| `app/src/main/res/layout/w4p_reviews.xml` | `planner/src/main/res/layout/w4p_reviews.xml` | یکسان |
| `app/src/main/res/layout/w4p_ring.xml` | `planner/src/main/res/layout/w4p_ring.xml` | یکسان |
| `app/src/main/res/layout/w4p_sarbaz.xml` | `planner/src/main/res/layout/w4p_sarbaz.xml` | یکسان |
| `app/src/main/res/layout/w4p_sarbaz_quick.xml` | `planner/src/main/res/layout/w4p_sarbaz_quick.xml` | یکسان |
| `app/src/main/res/layout/w4p_streak.xml` | `planner/src/main/res/layout/w4p_streak.xml` | یکسان |
| `app/src/main/res/layout/w4p_subjects.xml` | `planner/src/main/res/layout/w4p_subjects.xml` | یکسان |
| `app/src/main/res/layout/w4p_tests.xml` | `planner/src/main/res/layout/w4p_tests.xml` | یکسان |
| `app/src/main/res/layout/w4p_timeline.xml` | `planner/src/main/res/layout/w4p_timeline.xml` | یکسان |
| `app/src/main/res/layout/w4p_timer.xml` | `planner/src/main/res/layout/w4p_timer.xml` | یکسان |
| `app/src/main/res/layout/w4p_tip.xml` | `planner/src/main/res/layout/w4p_tip.xml` | یکسان |
| `app/src/main/res/layout/w4p_today.xml` | `planner/src/main/res/layout/w4p_today.xml` | یکسان |
| `app/src/main/res/layout/w4p_tomorrow.xml` | `planner/src/main/res/layout/w4p_tomorrow.xml` | یکسان |
| `app/src/main/res/layout/w4p_week.xml` | `planner/src/main/res/layout/w4p_week.xml` | یکسان |
| `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` | `planner/src/main/res/mipmap-anydpi-v26/kp_ic_launcher.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/mipmap-anydpi-v26/ic_launcher_dark.xml` | `planner/src/main/res/mipmap-anydpi-v26/kp_ic_launcher_dark.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/mipmap-anydpi-v26/ic_launcher_light.xml` | `planner/src/main/res/mipmap-anydpi-v26/kp_ic_launcher_light.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/mipmap-night-anydpi-v26/ic_launcher.xml` | `planner/src/main/res/mipmap-night-anydpi-v26/kp_ic_launcher.xml` | منتقل شد (نام با پیشوند kp_) |
| `app/src/main/res/raw/chime_bell.ogg` | `planner/src/main/res/raw/chime_bell.ogg` | یکسان |
| `app/src/main/res/raw/chime_crystal.ogg` | `planner/src/main/res/raw/chime_crystal.ogg` | یکسان |
| `app/src/main/res/raw/chime_drop.ogg` | `planner/src/main/res/raw/chime_drop.ogg` | یکسان |
| `app/src/main/res/raw/chime_rise.ogg` | `planner/src/main/res/raw/chime_rise.ogg` | یکسان |
| `app/src/main/res/raw/soft_end.wav` | `planner/src/main/res/raw/soft_end.wav` | یکسان |
| `app/src/main/res/raw/soft_start.wav` | `planner/src/main/res/raw/soft_start.wav` | یکسان |
| `app/src/main/res/raw/tone_break.ogg` | `planner/src/main/res/raw/tone_break.ogg` | یکسان |
| `app/src/main/res/raw/tone_end.ogg` | `planner/src/main/res/raw/tone_end.ogg` | یکسان |
| `app/src/main/res/raw/tone_soft.ogg` | `planner/src/main/res/raw/tone_soft.ogg` | یکسان |
| `app/src/main/res/raw/tone_study.ogg` | `planner/src/main/res/raw/tone_study.ogg` | یکسان |
| `app/src/main/res/values-fa-rIR/strings.xml` | `planner/src/main/res/values-fa-rIR/strings.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/values-fa/strings.xml` | `planner/src/main/res/values-fa/strings.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/values-night-v31/themes.xml` | `planner/src/main/res/values-night-v31/themes.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/values-night/colors.xml` | `planner/src/main/res/values-night/colors.xml` | یکسان |
| `app/src/main/res/values-night/themes.xml` | `planner/src/main/res/values-night/themes.xml` | یکسان |
| `app/src/main/res/values-night/w4_colors.xml` | `planner/src/main/res/values-night/w4_colors.xml` | یکسان |
| `app/src/main/res/values-v31/themes.xml` | `planner/src/main/res/values-v31/themes.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/values-v31/w4_dimens.xml` | `planner/src/main/res/values-v31/w4_dimens.xml` | یکسان |
| `app/src/main/res/values/colors.xml` | `planner/src/main/res/values/colors.xml` | یکسان |
| `app/src/main/res/values/strings.xml` | `planner/src/main/res/values/strings.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/values/themes.xml` | `planner/src/main/res/values/themes.xml` | یکسان |
| `app/src/main/res/values/w4_dimens.xml` | `planner/src/main/res/values/w4_dimens.xml` | یکسان |
| `app/src/main/res/xml/backup_rules.xml` | app/src/main/res/xml/backup_rules.xml of MyAppCfu (already excludes database, prefs and files: planner data included) | ادغام شد در |
| `app/src/main/res/xml/data_extraction_rules.xml` | app/src/main/res/xml/data_extraction_rules.xml (+ planner files excluded from device transfer) | ادغام شد در |
| `app/src/main/res/xml/device_admin.xml` | `planner/src/main/res/xml/device_admin.xml` | یکسان |
| `app/src/main/res/xml/file_paths.xml` | `planner/src/main/res/xml/file_paths.xml` | منتقل شد (برای ادغام تطبیق داده شد) |
| `app/src/main/res/xml/focus_accessibility.xml` | `planner/src/main/res/xml/focus_accessibility.xml` | یکسان |
| `app/src/main/res/xml/locales_config.xml` | app/src/main/res/xml/locales_config.xml of MyAppCfu (fa, en, fa-IR) | ادغام شد در |
| `app/src/main/res/xml/network_security_config.xml` | app/src/main/res/xml/network_security_config.xml (+ planner local-model hosts) | ادغام شد در |
| `app/src/main/res/xml/shortcuts.xml` | planner/src/main/java/ir/konkur/planner/PlannerShortcuts.kt (dynamic shortcuts on the app icon) | ادغام شد در |
| `app/src/main/res/xml/w4_bars.xml` | `planner/src/main/res/xml/w4_bars.xml` | یکسان |
| `app/src/main/res/xml/w4_book.xml` | `planner/src/main/res/xml/w4_book.xml` | یکسان |
| `app/src/main/res/xml/w4_clock.xml` | `planner/src/main/res/xml/w4_clock.xml` | یکسان |
| `app/src/main/res/xml/w4_date.xml` | `planner/src/main/res/xml/w4_date.xml` | یکسان |
| `app/src/main/res/xml/w4_dayprog.xml` | `planner/src/main/res/xml/w4_dayprog.xml` | یکسان |
| `app/src/main/res/xml/w4_feedback.xml` | `planner/src/main/res/xml/w4_feedback.xml` | یکسان |
| `app/src/main/res/xml/w4_heat.xml` | `planner/src/main/res/xml/w4_heat.xml` | یکسان |
| `app/src/main/res/xml/w4_konkur.xml` | `planner/src/main/res/xml/w4_konkur.xml` | یکسان |
| `app/src/main/res/xml/w4_month.xml` | `planner/src/main/res/xml/w4_month.xml` | یکسان |
| `app/src/main/res/xml/w4_nahaei.xml` | `planner/src/main/res/xml/w4_nahaei.xml` | یکسان |
| `app/src/main/res/xml/w4_next.xml` | `planner/src/main/res/xml/w4_next.xml` | یکسان |
| `app/src/main/res/xml/w4_next3.xml` | `planner/src/main/res/xml/w4_next3.xml` | یکسان |
| `app/src/main/res/xml/w4_overall.xml` | `planner/src/main/res/xml/w4_overall.xml` | یکسان |
| `app/src/main/res/xml/w4_pass.xml` | `planner/src/main/res/xml/w4_pass.xml` | یکسان |
| `app/src/main/res/xml/w4_quick.xml` | `planner/src/main/res/xml/w4_quick.xml` | یکسان |
| `app/src/main/res/xml/w4_quote.xml` | `planner/src/main/res/xml/w4_quote.xml` | یکسان |
| `app/src/main/res/xml/w4_report.xml` | `planner/src/main/res/xml/w4_report.xml` | یکسان |
| `app/src/main/res/xml/w4_reviews.xml` | `planner/src/main/res/xml/w4_reviews.xml` | یکسان |
| `app/src/main/res/xml/w4_ring.xml` | `planner/src/main/res/xml/w4_ring.xml` | یکسان |
| `app/src/main/res/xml/w4_sarbaz.xml` | `planner/src/main/res/xml/w4_sarbaz.xml` | یکسان |
| `app/src/main/res/xml/w4_sarbaz_quick.xml` | `planner/src/main/res/xml/w4_sarbaz_quick.xml` | یکسان |
| `app/src/main/res/xml/w4_streak.xml` | `planner/src/main/res/xml/w4_streak.xml` | یکسان |
| `app/src/main/res/xml/w4_subjects.xml` | `planner/src/main/res/xml/w4_subjects.xml` | یکسان |
| `app/src/main/res/xml/w4_tests.xml` | `planner/src/main/res/xml/w4_tests.xml` | یکسان |
| `app/src/main/res/xml/w4_timeline.xml` | `planner/src/main/res/xml/w4_timeline.xml` | یکسان |
| `app/src/main/res/xml/w4_timer.xml` | `planner/src/main/res/xml/w4_timer.xml` | یکسان |
| `app/src/main/res/xml/w4_tip.xml` | `planner/src/main/res/xml/w4_tip.xml` | یکسان |
| `app/src/main/res/xml/w4_today.xml` | `planner/src/main/res/xml/w4_today.xml` | یکسان |
| `app/src/main/res/xml/w4_tomorrow.xml` | `planner/src/main/res/xml/w4_tomorrow.xml` | یکسان |
| `app/src/main/res/xml/w4_week.xml` | `planner/src/main/res/xml/w4_week.xml` | یکسان |
| `app/src/test/java/ir/konkur/planner/art/WidgetSpecTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/art/WidgetSpecTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/data/LessonIndexTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/data/LessonIndexTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/notify/NotifRulesTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/notify/NotifRulesTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/notify/NotifStdTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/notify/NotifStdTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/notify/OneChainTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/notify/OneChainTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/notify/V12FontPathTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/notify/V12FontPathTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/notify/V92NotifTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/notify/V92NotifTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/notify/WakePlanTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/notify/WakePlanTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/shots/FixVirtualDeviceManager.kt` | `planner/standalone-tests/java/ir/konkur/planner/shots/FixVirtualDeviceManager.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/shots/NotifUiTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/shots/NotifUiTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/shots/V10Shots.kt` | `planner/standalone-tests/java/ir/konkur/planner/shots/V10Shots.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/shots/V7Shots.kt` | `planner/standalone-tests/java/ir/konkur/planner/shots/V7Shots.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/shots/V9BeforeShots.kt` | `planner/standalone-tests/java/ir/konkur/planner/shots/V9BeforeShots.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/shots/V9NotifFitTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/shots/V9NotifFitTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/shots/V9ScreensTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/shots/V9ScreensTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/shots/V9Shots.kt` | `planner/standalone-tests/java/ir/konkur/planner/shots/V9Shots.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/shots/V9WidgetShots.kt` | `planner/standalone-tests/java/ir/konkur/planner/shots/V9WidgetShots.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/ui/screens/V8HomeBefore.kt` | `planner/standalone-tests/java/ir/konkur/planner/ui/screens/V8HomeBefore.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v10/V10ContrastTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v10/V10ContrastTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v10/V10GraphicsTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v10/V10GraphicsTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v10/V10ReachabilityTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v10/V10ReachabilityTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v13/ActionOrderTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v13/ActionOrderTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v13/CapacitySummaryTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v13/CapacitySummaryTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v13/TaskCardTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v13/TaskCardTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v13/V13DaySummaryTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v13/V13DaySummaryTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v13/V13LiveIslandTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v13/V13LiveIslandTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v13/V13PickerPreviewTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v13/V13PickerPreviewTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v13/V13ReachabilityTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v13/V13ReachabilityTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v13/V13RendersTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v13/V13RendersTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v13/V13WidgetFitTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v13/V13WidgetFitTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v131/V131CapacityEngineTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v131/V131CapacityEngineTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v131/V131FontAndTextTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v131/V131FontAndTextTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v131/V131FromNowTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v131/V131FromNowTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v131/V131IslandContrastTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v131/V131IslandContrastTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v131/V131RulesTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v131/V131RulesTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v131/V131SessionLinesTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v131/V131SessionLinesTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v131r/V131AlarmsRobolectricTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v131r/V131AlarmsRobolectricTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/FsrsTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/FsrsTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V14BackupTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V14BackupTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V14ExtraResetPlanTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V14ExtraResetPlanTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V14ExtraResetTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V14ExtraResetTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V14FontRendersTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V14FontRendersTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V14LogicTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V14LogicTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V14MigrationTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V14MigrationTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V14QuoteCycleTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V14QuoteCycleTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V14TypoTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V14TypoTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V14VerseWidgetTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V14VerseWidgetTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V14WidgetRendersTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V14WidgetRendersTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V151Test.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V151Test.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V152TextTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V152TextTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v14/V152WidgetSimTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v14/V152WidgetSimTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v8/DataSyncTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v8/DataSyncTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v8/ExamDatesSaveTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v8/ExamDatesSaveTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v8/MediumFixesTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v8/MediumFixesTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v8/PrivacyTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v8/PrivacyTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v8/SwapBlocksTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v8/SwapBlocksTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v8/UsageIntentTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v8/UsageIntentTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v9/AutoPopupsTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v9/AutoPopupsTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v9/ContrastTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v9/ContrastTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v9/SwipeTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v9/SwipeTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v9/V9DayTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v9/V9DayTest.kt` | یکسان |
| `app/src/test/java/ir/konkur/planner/v9/V9RowsTest.kt` | `planner/standalone-tests/java/ir/konkur/planner/v9/V9RowsTest.kt` | یکسان |
| `build.gradle.kts` | build.gradle.kts (plugins added) | ادغام شد در |
| `engine/build.gradle.kts` | `engine/build.gradle.kts` | ادغام شد در |
| `engine/src/main/kotlin/ir/konkur/engine/Advisor.kt` | `engine/src/main/java/ir/konkur/engine/Advisor.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/AdvisorReport.kt` | `engine/src/main/java/ir/konkur/engine/AdvisorReport.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Allocation.kt` | `engine/src/main/java/ir/konkur/engine/Allocation.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Analytics.kt` | `engine/src/main/java/ir/konkur/engine/Analytics.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Assessment.kt` | `engine/src/main/java/ir/konkur/engine/Assessment.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Breaks.kt` | `engine/src/main/java/ir/konkur/engine/Breaks.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/CapacityFirst.kt` | `engine/src/main/java/ir/konkur/engine/CapacityFirst.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/CapacityPlan.kt` | `engine/src/main/java/ir/konkur/engine/CapacityPlan.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Catalog.kt` | `engine/src/main/java/ir/konkur/engine/Catalog.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Coverage.kt` | `engine/src/main/java/ir/konkur/engine/Coverage.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/DayFlow.kt` | `engine/src/main/java/ir/konkur/engine/DayFlow.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/DayTools.kt` | `engine/src/main/java/ir/konkur/engine/DayTools.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Exclusions.kt` | `engine/src/main/java/ir/konkur/engine/Exclusions.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Fa.kt` | `engine/src/main/java/ir/konkur/engine/Fa.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Feasibility.kt` | `engine/src/main/java/ir/konkur/engine/Feasibility.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Finals.kt` | `engine/src/main/java/ir/konkur/engine/Finals.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/FitAll.kt` | `engine/src/main/java/ir/konkur/engine/FitAll.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Guide.kt` | `engine/src/main/java/ir/konkur/engine/Guide.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Jalali.kt` | `engine/src/main/java/ir/konkur/engine/Jalali.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Levels.kt` | `engine/src/main/java/ir/konkur/engine/Levels.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/LoadCurve.kt` | `engine/src/main/java/ir/konkur/engine/LoadCurve.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Monitor.kt` | `engine/src/main/java/ir/konkur/engine/Monitor.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/PlainWords.kt` | `engine/src/main/java/ir/konkur/engine/PlainWords.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/PlanModels.kt` | `engine/src/main/java/ir/konkur/engine/PlanModels.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Planner.kt` | `engine/src/main/java/ir/konkur/engine/Planner.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/PrayerTimes.kt` | `engine/src/main/java/ir/konkur/engine/PrayerTimes.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Prereqs.kt` | `engine/src/main/java/ir/konkur/engine/Prereqs.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Presenter.kt` | `engine/src/main/java/ir/konkur/engine/Presenter.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Profile.kt` | `engine/src/main/java/ir/konkur/engine/Profile.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Progress.kt` | `engine/src/main/java/ir/konkur/engine/Progress.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/ProgressCredit.kt` | `engine/src/main/java/ir/konkur/engine/ProgressCredit.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/ProgressTree.kt` | `engine/src/main/java/ir/konkur/engine/ProgressTree.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Rebalance.kt` | `engine/src/main/java/ir/konkur/engine/Rebalance.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Routine.kt` | `engine/src/main/java/ir/konkur/engine/Routine.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/SessionOrder.kt` | `engine/src/main/java/ir/konkur/engine/SessionOrder.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Standards.kt` | `engine/src/main/java/ir/konkur/engine/Standards.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Steps.kt` | `engine/src/main/java/ir/konkur/engine/Steps.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Strategy.kt` | `engine/src/main/java/ir/konkur/engine/Strategy.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/StrategyV4.kt` | `engine/src/main/java/ir/konkur/engine/StrategyV4.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/StrategyV5.kt` | `engine/src/main/java/ir/konkur/engine/StrategyV5.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/StudyData.kt` | `engine/src/main/java/ir/konkur/engine/StudyData.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/Tone.kt` | `engine/src/main/java/ir/konkur/engine/Tone.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V6.kt` | `engine/src/main/java/ir/konkur/engine/V6.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V6Sleep.kt` | `engine/src/main/java/ir/konkur/engine/V6Sleep.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V7Day.kt` | `engine/src/main/java/ir/konkur/engine/V7Day.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V7Discipline.kt` | `engine/src/main/java/ir/konkur/engine/V7Discipline.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V7Guard.kt` | `engine/src/main/java/ir/konkur/engine/V7Guard.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V7Home.kt` | `engine/src/main/java/ir/konkur/engine/V7Home.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V7Messages.kt` | `engine/src/main/java/ir/konkur/engine/V7Messages.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V7MessagesCheer.kt` | `engine/src/main/java/ir/konkur/engine/V7MessagesCheer.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V7MessagesWarn.kt` | `engine/src/main/java/ir/konkur/engine/V7MessagesWarn.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V7Smart.kt` | `engine/src/main/java/ir/konkur/engine/V7Smart.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V7Tone.kt` | `engine/src/main/java/ir/konkur/engine/V7Tone.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V9Breakdown.kt` | `engine/src/main/java/ir/konkur/engine/V9Breakdown.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V9Constants.kt` | `engine/src/main/java/ir/konkur/engine/V9Constants.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V9DayTime.kt` | `engine/src/main/java/ir/konkur/engine/V9DayTime.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V9LessonTests.kt` | `engine/src/main/java/ir/konkur/engine/V9LessonTests.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V9PassFirst.kt` | `engine/src/main/java/ir/konkur/engine/V9PassFirst.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V9PassPull.kt` | `engine/src/main/java/ir/konkur/engine/V9PassPull.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V9Prereq.kt` | `engine/src/main/java/ir/konkur/engine/V9Prereq.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V9TestGap.kt` | `engine/src/main/java/ir/konkur/engine/V9TestGap.kt` | یکسان |
| `engine/src/main/kotlin/ir/konkur/engine/V9WeekTouch.kt` | `engine/src/main/java/ir/konkur/engine/V9WeekTouch.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/DataAndAnalyticsTest.kt` | `engine/src/test/java/ir/konkur/engine/DataAndAnalyticsTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/DumpTest.kt` | `engine/src/test/java/ir/konkur/engine/DumpTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/FlexibilityTest.kt` | `engine/src/test/java/ir/konkur/engine/FlexibilityTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/JalaliTest.kt` | `engine/src/test/java/ir/konkur/engine/JalaliTest.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `engine/src/test/kotlin/ir/konkur/engine/PlannerV2Test.kt` | `engine/src/test/java/ir/konkur/engine/PlannerV2Test.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/SmokeTest.kt` | `engine/src/test/java/ir/konkur/engine/SmokeTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/TestData.kt` | `engine/src/test/java/ir/konkur/engine/TestData.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `engine/src/test/kotlin/ir/konkur/engine/V11AppLogicTest.kt` | `engine/src/test/java/ir/konkur/engine/V11AppLogicTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V131NoPlanTest.kt` | `engine/src/test/java/ir/konkur/engine/V131NoPlanTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V132CapacityFirstTest.kt` | `engine/src/test/java/ir/konkur/engine/V132CapacityFirstTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V13FitAllTest.kt` | `engine/src/test/java/ir/konkur/engine/V13FitAllTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V14UserTestsTest.kt` | `engine/src/test/java/ir/konkur/engine/V14UserTestsTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V151OnlineSchoolTest.kt` | `engine/src/test/java/ir/konkur/engine/V151OnlineSchoolTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V152CoverageTest.kt` | `engine/src/test/java/ir/konkur/engine/V152CoverageTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V3Test.kt` | `engine/src/test/java/ir/konkur/engine/V3Test.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V51Test.kt` | `engine/src/test/java/ir/konkur/engine/V51Test.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `engine/src/test/kotlin/ir/konkur/engine/V5Test.kt` | `engine/src/test/java/ir/konkur/engine/V5Test.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `engine/src/test/kotlin/ir/konkur/engine/V6AuditTest.kt` | `engine/src/test/java/ir/konkur/engine/V6AuditTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V6SleepTest.kt` | `engine/src/test/java/ir/konkur/engine/V6SleepTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V6Test.kt` | `engine/src/test/java/ir/konkur/engine/V6Test.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V7GuardTest.kt` | `engine/src/test/java/ir/konkur/engine/V7GuardTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V7ReviewTest.kt` | `engine/src/test/java/ir/konkur/engine/V7ReviewTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V7SmartTest.kt` | `engine/src/test/java/ir/konkur/engine/V7SmartTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V7Test.kt` | `engine/src/test/java/ir/konkur/engine/V7Test.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `engine/src/test/kotlin/ir/konkur/engine/V7ToneTest.kt` | `engine/src/test/java/ir/konkur/engine/V7ToneTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V8AuditTest.kt` | `engine/src/test/java/ir/konkur/engine/V8AuditTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V8BudgetTest.kt` | `engine/src/test/java/ir/konkur/engine/V8BudgetTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V8DataTest.kt` | `engine/src/test/java/ir/konkur/engine/V8DataTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V8bTest.kt` | `engine/src/test/java/ir/konkur/engine/V8bTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9ChecklistTest.kt` | `engine/src/test/java/ir/konkur/engine/V9ChecklistTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9DayTimeTest.kt` | `engine/src/test/java/ir/konkur/engine/V9DayTimeTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9EngineRowsTest.kt` | `engine/src/test/java/ir/konkur/engine/V9EngineRowsTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9Honest.kt` | `engine/src/test/java/ir/konkur/engine/V9Honest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9HonestTest.kt` | `engine/src/test/java/ir/konkur/engine/V9HonestTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9HoursTest.kt` | `engine/src/test/java/ir/konkur/engine/V9HoursTest.kt` | منتقل شد (برای ادغام تطبیق داده شد) |
| `engine/src/test/kotlin/ir/konkur/engine/V9InvariantsTest.kt` | `engine/src/test/java/ir/konkur/engine/V9InvariantsTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9LatinTest.kt` | `engine/src/test/java/ir/konkur/engine/V9LatinTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9MeasureTest.kt` | `engine/src/test/java/ir/konkur/engine/V9MeasureTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9NoParenTest.kt` | `engine/src/test/java/ir/konkur/engine/V9NoParenTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9PassBudgetTest.kt` | `engine/src/test/java/ir/konkur/engine/V9PassBudgetTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9PrereqTest.kt` | `engine/src/test/java/ir/konkur/engine/V9PrereqTest.kt` | یکسان |
| `engine/src/test/kotlin/ir/konkur/engine/V9Row41Test.kt` | `engine/src/test/java/ir/konkur/engine/V9Row41Test.kt` | یکسان |
| `gradle.properties` | gradle.properties of MyAppCfu (sandbox-only memory settings not needed) | ادغام شد در |
| `gradle/wrapper/gradle-wrapper.jar` | gradle/wrapper (MyAppCfu Gradle 9.3.1) | ادغام شد در |
| `gradle/wrapper/gradle-wrapper.properties` | gradle/wrapper (MyAppCfu Gradle 9.3.1) | ادغام شد در |
| `gradlew` | gradlew of MyAppCfu | ادغام شد در |
| `gradlew.bat` | gradlew.bat of MyAppCfu | ادغام شد در |
| `keystore.properties` | — | منتقل نشد: فایل محرمانه یا مخصوص همین دستگاه |
| `keystore.properties.example` | `docs/konkur-planner/keystore.properties.example` | ادغام شد در |
| `local.properties` | — | منتقل نشد: فایل محرمانه یا مخصوص همین دستگاه |
| `settings.gradle.kts` | settings.gradle.kts (:engine, :planner) | ادغام شد در |
| `tools/README.md` | `docs/konkur-planner/build-tools/README.md` | یکسان |
| `tools/build.py` | `docs/konkur-planner/build-tools/build.py` | یکسان |
| `tools/curated.py` | `docs/konkur-planner/build-tools/curated.py` | یکسان |
| `tools/gen_notif_layouts.py` | `docs/konkur-planner/build-tools/gen_notif_layouts.py` | یکسان |
| `tools/gen_status_icons.py` | `docs/konkur-planner/build-tools/gen_status_icons.py` | یکسان |
| `tools/gen_widget_icons.py` | `docs/konkur-planner/build-tools/gen_widget_icons.py` | یکسان |
| `tools/gen_widget_textimg.py` | `docs/konkur-planner/build-tools/gen_widget_textimg.py` | یکسان |
| `tools/gen_widgets.py` | `docs/konkur-planner/build-tools/gen_widgets.py` | یکسان |
| `tools/logo-preview.svg` | `docs/konkur-planner/build-tools/logo-preview.svg` | یکسان |
| `tools/logo.py` | `docs/konkur-planner/build-tools/logo.py` | یکسان |
| `tools/meta.json` | `docs/konkur-planner/build-tools/meta.json` | یکسان |
| `tools/preview/Java2DGfx.kt` | `docs/konkur-planner/build-tools/preview/Java2DGfx.kt` | یکسان |
| `tools/preview/Main.kt` | `docs/konkur-planner/build-tools/preview/Main.kt` | یکسان |
| `tools/preview/NotifPreview.kt` | `docs/konkur-planner/build-tools/preview/NotifPreview.kt` | یکسان |
| `tools/preview/run.sh` | `docs/konkur-planner/build-tools/preview/run.sh` | یکسان |
| `tools/render_widget_previews.py` | `docs/konkur-planner/build-tools/render_widget_previews.py` | یکسان |
| `tools/report.py` | `docs/konkur-planner/build-tools/report.py` | یکسان |
| `tools/row_audit.py` | `docs/konkur-planner/build-tools/row_audit.py` | یکسان |
| `tools/w4_kinds.json` | `docs/konkur-planner/build-tools/w4_kinds.json` | یکسان |
| `tools/w4_manifest_fragment.xml` | `docs/konkur-planner/build-tools/w4_manifest_fragment.xml` | یکسان |
