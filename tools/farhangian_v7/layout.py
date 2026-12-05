"""Folder layout, order, aliases and prerequisites for the Farhangian subject (v7)."""

F = {
    1: "📘 ۱. پذیرش در دانشگاه فرهنگیان — مسیر گام‌به‌گام (دفترچهٔ ۱۴۰۵)",
    2: "📗 ۲. تعلیم و تربیت اسلامی — کتاب مهارت معلمی قرائتی (فصل ۱ تا ۳)",
    3: "📙 ۳. تعلیم و تربیت اسلامی — دین و زندگی (محدودهٔ گروه انسانی)",
    4: "📕 ۴. هوش و استعداد معلمی — پنج نوع سؤال",
    5: "🗣️ ۵. ارزیابی شایستگی معلمی — ایستگاه‌ها، نوشتار، موقعیت و مصاحبه",
    6: "🗓️ ۶. برنامهٔ مطالعهٔ فرهنگیان ۱۴۰۶",
    7: "🧰 ۷. جمع‌بندی عمومی کنکور انسانی (تکمیلی، بیرون از منابع فرهنگیان)",
}

# (id, folder, order-in-folder)
ENTRIES = [
    ("farh7-zero-intro", 1, 1),
    ("farh-src-01-roadmap-exam-1405", 1, 2),
    ("farh7-admission-rules", 1, 3),
    ("farh7-zero-talim", 2, 1),               # پایه از صفر — تألیفی
    ("farh-src-02-qaraati-ch1-value", 2, 2),
    ("farh-src-03-qaraati-ch2-attributes", 2, 3),
    ("farh-src-04-qaraati-ch3-duties", 2, 4),
    ("farh-src-05-dini-correct-range", 3, 1),
    ("farh7-dini2-16-18", 3, 2),
    ("farh7-talim-rev-d1", 3, 3),
    ("farh7-talim-rev-d2", 3, 4),
    ("farh7-zero-housh", 4, 1),               # پایه از صفر — تألیفی
    ("farh7-iq-01-text", 4, 2),
    ("farh7-iq-02-logic", 4, 3),
    ("farh-src-07-housh-classification", 4, 4),
    ("farh-src-06-housh-quantitative", 4, 5),
    ("farh7-iq-05-numeric", 4, 6),
    ("farh-auth-visual-iq", 4, 7),          # kept: supplementary (not one of the five named types)
    ("farh7-iq-06-set-a", 4, 8),            # authored practice sets (keys verified by c_iqsets.py)
    ("farh7-iq-07-set-b", 4, 9),
    ("farh7-iq-08-set-c", 4, 10),
    ("farh7-asmt-01-stations", 5, 1),
    ("farh7-asmt-02-questions", 5, 2),
    ("farh-src-08-kanoon-writing", 5, 3),
    ("farh-src-10-classroom-situational-judgment", 5, 4),
    ("farh-src-11-interview-quran-ahkam-panel", 5, 5),
    ("farh-auth-teach-01-classroom", 5, 6),  # kept: supplementary teaching skills
    ("farh-auth-teach-02-design", 5, 7),
    ("farh-auth-teach-03-assessment", 5, 8),
    ("farh1406-01-sanad-tahavol", 5, 9),     # kept: supplementary (سند تحول؛ booklet mentions the six domains)
    ("farh7-plan-01", 6, 1),
    ("farh7-quick-review", 6, 2),
    ("far_07_konkoor_full_package_humanities_tables", 7, 1),
    ("persian_internet_konkoor_gems", 7, 2),
    ("konkoor1406-sim-01-booklet1-strategy", 7, 3),
    ("far_10_remaining_humanities_books_10_11_12", 7, 4),  # جمع‌بندی سلامت/کتاب‌های باقی‌مانده؛ پیش‌تر پوشهٔ ۴ با عنوان قدیمی (پوشهٔ هم‌شماره)
]

# Old overlapping Farhangian lessons merged into the ordered set: old id -> new id.
ALIASES = {
    "far_01_roadmap_1406": "farh-src-01-roadmap-exam-1405",
    "farh-1406-01": "farh-src-01-roadmap-exam-1405",
    "farh-1406-02": "farh-src-01-roadmap-exam-1405",
    "farh-1406-03": "farh-src-01-roadmap-exam-1405",
    "farh-1406-04": "farh-src-01-roadmap-exam-1405",
    "farh-1406-05": "farh-src-01-roadmap-exam-1405",
    "farh-1406-06": "farh-src-01-roadmap-exam-1405",
    "farh-1406-07": "farh-src-01-roadmap-exam-1405",
    "farh-1406-08": "farh7-admission-rules",
    "farh-og-05": "farh-src-05-dini-correct-range",
    "far_02_gharaati_talim": "farh-src-02-qaraati-ch1-value",
    "far_08_qaraati_teacher_methods_complete": "farh-src-04-qaraati-ch3-duties",
    "farh1406-02-talim-tarbiyat-eslami": "farh-src-02-qaraati-ch1-value",
    "farhangian_04_mnemonics_final20": "farh-src-02-qaraati-ch1-value",
    "far_03_teacher_intelligence": "farh7-iq-01-text",
    "far_03a_verbal_logical_math_intelligence_full": "farh7-iq-02-logic",
    "far_09_teacher_aptitude_reasoning": "farh7-iq-02-logic",
    "farh-src-09-spatial-abstract-iq": "farh-auth-visual-iq",
    "far_04_interview_humanities": "farh-src-11-interview-quran-ahkam-panel",
    "far_06_comprehensive_interview_scenarios": "farh-src-10-classroom-situational-judgment",
    "konkoor1406-sim-02-booklet2-farhangian": "farh7-plan-01",
    "far_05_dini_farhangian_ensani": "farh-src-05-dini-correct-range",
}

# Explicit prerequisites shown under «پایه‌های لازم»: target -> [(prereq, why)]
PREREQS = {
    "farh-src-05-dini-correct-range": [("farh7-zero-talim", "پایه از صفر: آیه، نشانی آیه و حرکت‌ها.")] + [("dini1-%02d" % n, "درس کامل دین و زندگی ۱ (چاپ ۱۴۰۳)، درس %s" % t) for n, t in [(9, "نهم: آهنگ سفر"), (10, "دهم: اعتماد بر او"), (11, "یازدهم: دوستی با خدا"), (12, "دوازدهم: یاری از نماز و روزه"), (13, "سیزدهم: فضیلت آراستگی"), (14, "چهاردهم: زیبایی پوشیدگی")]],
    "farh7-dini2-16-18": [(i, "درس کامل دین و زندگی ۲ (چاپ ۱۴۰۴)، " + t) for i, t in [("dini2-16", "درس شانزدهم: عزت نفس"), ("dini2-17", "درس هفدهم: زمینه‌های پیوند"), ("dini2-18", "درس هجدهم: پیوند مقدس"), ("dini2-16-ezzat-nafs", "درس شانزدهم: عزت نفس"), ("dini2-17-zaminehaye-peyvand", "درس هفدهم: زمینه‌های پیوند"), ("dini2-18-peyvand-moqaddas", "درس هجدهم: پیوند مقدس")]],
    "farh-src-01-roadmap-exam-1405": [("farh7-zero-intro", "اول با زبان خیلی ساده بدان فرهنگیان چیست و تراز و ضریب یعنی چه.")],
    "farh7-iq-01-text": [("farh7-zero-housh", "پایه از صفر: سؤال چهارگزینه‌ای، چهار عمل، کسر و درصد، گزاره و پنج نوع سؤال.")],
    "farh-src-02-qaraati-ch1-value": [("farh7-zero-talim", "پایه از صفر: آیه و سوره و حدیث، حرکت‌ها و شکل سؤال‌ها.")],
    "farh7-talim-rev-d1": [("farh-src-05-dini-correct-range", "مرور بعد از خواندن درس کامل دین ۱ (درس ۹ تا ۱۴) مفید است.")],
    "farh7-talim-rev-d2": [("farh7-dini2-16-18", "مرور بعد از خواندن درس کامل دین ۲ (درس ۱۶ تا ۱۸).")],
    "farh7-iq-06-set-a": [("farh7-iq-05-numeric", "اول روش‌های درس مسائل عددی را بخوان.")],
    "farh7-iq-07-set-b": [("farh-src-06-housh-quantitative", "اول چهار گزینهٔ ثابت مقایسهٔ کمّی را یاد بگیر.")],
    "farh7-iq-08-set-c": [("farh-src-07-housh-classification", "اول روش جدول حالت‌ها را یاد بگیر."), ("farh7-iq-02-logic", "برای مسئلهٔ راستگو و دروغگو.")],
    "farh7-admission-rules": [("farh-src-01-roadmap-exam-1405", "اول مسیر شش‌گامی پذیرش را بشناس؛ این درس شرایط و تعهدهای همان مسیر است.")],
    "farh-src-03-qaraati-ch2-attributes": [("farh-src-02-qaraati-ch1-value", "فصل دوم (صفات معلم) بر نگاه فصل اول به ارزش کار معلمی بنا شده است.")],
    "farh-src-04-qaraati-ch3-duties": [("farh-src-03-qaraati-ch2-attributes", "وظایف فصل سوم ادامهٔ صفات فصل دوم‌اند و چند مورد را به آن ارجاع می‌دهد.")],
    "farh7-asmt-01-stations": [("farh-src-01-roadmap-exam-1405", "جایگاه ارزیابی شایستگی (۲۵٪ و حداقل ۵۰٪) را در مسیر پذیرش بدان.")],
    "farh-src-08-kanoon-writing": [("farh7-asmt-01-stations", "اول بدان ایستگاه «آزمون بیان نوشتاری» کجای روز ارزیابی است.")],
    "farh-src-10-classroom-situational-judgment": [("farh-src-04-qaraati-ch3-duties", "پاسخ‌های موقعیت‌محور خوب، وظایف معلم در فصل سوم قرائتی را به کار می‌گیرند.")],
    "farh-src-11-interview-quran-ahkam-panel": [("farh7-asmt-01-stations", "مصاحبهٔ ساختاریافته آخرین ایستگاه روز ارزیابی است.")],
    "farh7-plan-01": [("farh-src-01-roadmap-exam-1405", "برنامه بر پایهٔ وزن‌های ۵۰/۲۵/۱۵/۱۰ ساخته شده است.")],
}
