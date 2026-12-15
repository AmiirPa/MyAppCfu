# MyAppCfu — Settings merge (Minimal only), branch `ui-settings-merge` @ c882459

Before (minimal-ui 4e74af0): 7 separate cards: سبک رابط کاربری · ظاهر · متن و خواندن · درس و مطالعه · فونت عبارات عربی · حرکت و لمس · حساب و داده · گزارش آخرین خطا · version footer.
After (Minimal): 5 compact cards (SVG icon header, 16dp corners, hairline, no shadow), secondary items in a collapsed «بیشتر».

| Old section › item | New group › place |
|---|---|
| سبک رابط کاربری › مینیمال/کلاسیک + hint | ظاهر › top |
| سبک رابط کاربری › رنگ‌بندی متن‌ها + hint | ظاهر › بیشتر |
| ظاهر › حالت نمایش (خودکار/روشن/تیره/مشکی) + OLED hint | ظاهر › top |
| ظاهر › رنگ‌ها (palette) | ظاهر › top |
| ظاهر › رنگ پویا (Material You) — was hidden in Minimal | ظاهر › بیشتر › «مخصوص سبک کلاسیک» (now reachable) |
| ظاهر › پس‌زمینه picker + hint — was hidden in Minimal | ظاهر › بیشتر › «مخصوص سبک کلاسیک» (now reachable) |
| حرکت و لمس › کاهش حرکت | ظاهر › بیشتر › حرکت و لمس |
| حرکت و لمس › لرزش لمسی | ظاهر › بیشتر › حرکت و لمس |
| متن و خواندن › اندازهٔ متن درس | متن و خواندن › top |
| متن و خواندن › اندازهٔ متن برنامه | متن و خواندن › بیشتر |
| متن و خواندن › فاصلهٔ خطوط | متن و خواندن › بیشتر |
| متن و خواندن › اعداد فارسی | متن و خواندن › بیشتر |
| فونت عبارات عربی (whole card: preview, built-in fonts, custom fonts add/select/remove, اندازهٔ متن عربی, قلم قرآنی) | متن و خواندن › row → sub-page (same ArabicFontSettingsCard) |
| درس و مطالعه › اعراب رنگی | متن و خواندن › بیشتر › نشانه‌گذاری متن درس |
| درس و مطالعه › هایلایت نکته‌های مهم | متن و خواندن › بیشتر › نشانه‌گذاری متن درس |
| درس و مطالعه › خط زیر نکته‌های مهم | متن و خواندن › بیشتر › نشانه‌گذاری متن درس |
| درس و مطالعه › نقطهٔ شروع + hint | مطالعه و هدف › top |
| درس و مطالعه › هدف مطالعهٔ روزانه | مطالعه و هدف › top |
| درس و مطالعه › «اول این‌ها رو بلد باش» | مطالعه و هدف › بیشتر |
| درس و مطالعه › رمزهای حفظ | مطالعه و هدف › بیشتر |
| درس و مطالعه › hint «نکته‌های من» | مطالعه و هدف › بیشتر |
| حساب و داده › حساب و همگام‌سازی (→ legacy ACCOUNT page: Google sign-in/out) | حساب و داده › row (same route) |
| حساب و داده › داده، پشتیبان و عیب‌یابی (→ legacy DATA page: cache, APK export, bug logger/diagnostics, reset look, reset all) | حساب و داده › row (same route) |
| گزارش آخرین خطا (copy/clear) | درباره › row → sub-page «عیب‌یابی» (same CrashReportSection) |
| Version footer «صفر تا فرهنگیان • نسخهٔ …» | درباره › top |
