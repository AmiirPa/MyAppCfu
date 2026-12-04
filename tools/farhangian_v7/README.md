# tools/farhangian_v7

محتوای بخش «منابع فرهنگیان» (v7) به‌صورت داده در فایل‌های `c_*.py` (درس‌ها) و `f_*.py` (شکل‌های SVG) نوشته می‌شود و `gen.py` آن را به Kotlin تبدیل می‌کند:

```
python3 tools/farhangian_v7/gen.py . admission qaraati housh assessment   # FARH_FLAGS=merge برای فعال‌کردن ادغام شناسه‌ها
```

خروجی: `app/src/main/java/com/example/data/curriculum/v7/Farhangian*.kt` و `app/src/main/java/com/example/data/figures/FarhangianFigures1406.kt`. پوشه‌ها، ترتیب، ادغام شناسه‌های قدیمی و پیش‌نیازها در `layout.py` است. توضیح کامل: `docs/v7-farhangian.md`.
