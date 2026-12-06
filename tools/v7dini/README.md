# tools/v7dini — دین و زندگی ۱–۳ و انگلیسی Vision 1–3 (v7 «کتاب دقیق ۱۴۰۶»)

- `d1_*.py`: داده‌های درس‌های دین ۱ (چاپ ۱۴۰۳، ۱۴ درس). متن تألیفی، ساختار و ترجمهٔ آیات از PDF رسمی.
- `common.py`: متن آیات با اعراب کامل از Tanzil «quran-simple» (فایل `quran-simple.json`، از api.alquran.cloud/v1/quran/quran-simple — در مخزن نیست؛ برای تولید دوباره دانلود کنید و کنار پوشهٔ `gen` بگذارید).
  نشانهٔ `{{Q:سوره:آیه[~ازکلمه-تاکلمه]|ترجمهٔ کتاب}}` در متن درس به آیهٔ کامل‌اعراب + ترجمه + نشانی تبدیل می‌شود.
- `build_d1.py`: تولید `Dini1Book1403.kt` و `figures/Dini1Figures1403.kt`؛ `index_de.py`: تولید `DiniEnglishBookIndex1406.kt` (شناسه‌های زنده و نگاشت شناسه‌های قدیمی).
- `show.py`/`pages.py`: استخراج متن صفحات PDF کتاب برای بازبینی.
- `d2_base.py` + `d2_a..f.py` + `build_d2.py`: دین و زندگی ۲ (یازدهم انسانی، چاپ ۱۴۰۴، کد ۱۱۱۲۰۵، ۱۸ درس) → `Dini2Book1404.kt` و `figures/Dini2Figures1404.kt`. شناسه‌ها همان dini2-* قبلی (Dini2Part1..4Completion1406 به کتابخانهٔ اختیاری رفت).
  نشانهٔ `{{F:سوره:آیه:کلمات بی‌اعراب|ترجمه}}` تکهٔ آیه را خودکار در متن Tanzil پیدا می‌کند و به `{{Q:...~i-j}}` تبدیل می‌کند. build_d2 ی/ک فارسی، «» و پرانتز متوازن و نبودن نشانهٔ بازنشده را بررسی می‌کند.
- `clean_pages.py`: استخراج متن صفحه‌های PDF (pages.json) با علامت ⟪…⟫ برای سطرهای اعراب‌دار.
- `e_base.py` + `e1_a.py`, `e1_b.py` (Vision 1، درس ۱–۴)، `e2_a.py` (Vision 2، درس ۱–۳)، `e3_a.py` (Vision 3، درس ۱–۳) + `build_en.py`: انگلیسی کتاب‌محور → `EnglishVisionBook1406.kt` و `figures/EnglishVisionFigures1406.kt` (شناسه‌های en10-*/en11-*/en12-*).
  `terms_en.py` جعبهٔ «اول این‌ها رو بلد باش» و سطرهای 🔤 را با پیوند به درس‌های «پایه از صفر انگلیسی» (English0Paye1406) می‌سازد (retro.py).
  `build_en.py` درس‌های تکراری قبلی (english_10_vision1_*، eng1406-0*، eng10/11/12-vision*) را در `DiniEnglishBookIndex1406.aliases` به شناسهٔ تازه نگاشت می‌کند؛ آن درس‌ها خودکار در کتابخانهٔ اختیاری (بخش legacy) می‌مانند.
  تمرین‌های تألیفی `tools/practice_bank/english.py` با همین شناسه‌ها کلید شده‌اند.
