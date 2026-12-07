# v7 — کتابخانهٔ اختیاری (درس‌های بازگردانده‌شده)

شاخهٔ `v7/ketab-1406`. به درخواست کاربر (۱۴۰۵/۰۹/۰۸، brief 2) **همهٔ درس‌های حذف‌شده کامل و بدون تغییر متن بازگردانده شدند**،
ولی جدا از مسیر اصلی: همه در یک جا، «کتابخانهٔ اختیاری»، با نشان دیدنی:

> **اختیاری — خواندنش برای کنکور/نهایی ضروری نیست**

## چه چیزهایی بازگشت

1. **همهٔ فایل‌ها و درس‌های حذف‌شده در `09970ec` و `6d03124`** (هرس ساختاری): دبستان، متوسطهٔ اول، پایه‌ها و مسیر «از صفر»، نگارش، آمادگی دفاعی،
   رسانه/محیط زیست/خانواده/کارآفرینی، هنر، کار و فناوری، روش مطالعه، هویت اجتماعی، قرآن/هدیه‌ها/پیام‌ها، علوم، تفکر، کتابخانهٔ تکمیلی قبلی
   (`SupplementaryLibrary`) و قرآن هفتم تا نهم. فهرست شناسه‌ها: `app/src/main/java/com/example/data/catalog/OptionalLibraryIds1406.kt` (۱۹۶۸ درس) و جدول پایین.
   فایل‌های مسیر دبستان/متوسطهٔ اول (`LearningPathElementary1406.kt`, `LearningPathMiddle1406.kt`) و `ElementaryMiddlePdfCatalog1406.kt` هم برگشتند (به مسیر اصلی وصل نیستند).
2. **درس‌های کنارگذاشتهٔ بخش‌های محتوا** (`*BookIndex1406` — retiredIds/aliases): هر درس ثبت‌شده‌ای که به `allLessons` نمی‌رسد.
3. **نسخه‌های قبلیِ درس‌هایی که با همان شناسه بازنویسی شدند**: فایل‌های حذف‌شدهٔ `Dini1Part1-3Completion1406` (c784979)،
   `History3Part1-3Completion1406` (f5a6358)، `Fonoon1Lesson10Completion1406` و `Fonoon1PerLessonPart1-3Completion1406` (038564b)،
   و نسخهٔ قبلی `farh-src-02-qaraati-ch1-value` (a513087) در `LegacyReplacedLessons1406.kt`.
4. قلم‌ها برنگشتند (Droid Naskh و Readex Pro به خواست کاربر حذف ماندند).

## قاعده‌ها (کد: `data/catalog/OptionalLibrary1406.kt`)

- **یک جا**: مسیر `Route.OptionalLibrary` و یک ورودی پایین تب «دروس». بخش‌ها: دبستان، متوسطهٔ اول، پایه‌ها و مسیر صفر، مطالعات اجتماعی،
  هدیه‌ها، پیام‌ها، قرآن، علوم، تفکر، نگارش، دفاعی، رسانه و محیط زیست، هویت اجتماعی، هنر، کار و فناوری، روش مطالعه، نسخه‌های قبلی.
- **جدا از مسیر اصلی**: در `FlashcardAndQuizBank.allLessons` نیستند (`OptionalLibrary1406.isPrunedFromCore`)، پس در مسیر کتاب، پیشنهادهای «امروز»،
  پایه‌های لازم و درصد پیشرفت (`completedLessonsCount`، گزارش پیشرفت) شمرده نمی‌شوند. قدم‌های `LearningPath1406` شناسه‌ها را با `LessonIdAliases.resolve` به درس v7 می‌رسانند.
- **شناسه‌ها**: اگر شناسهٔ درس بازگردانده با درس زندهٔ v7 یا یک کلید `LessonIdAliases` برخورد کند، پیشوند `opt-` می‌گیرد.
  پس `LessonIdAliases.remapProgress` همچنان پیشرفت قدیمی را به درس کتاب‌محور می‌برد و درس اختیاری پیشرفت جدای خودش را دارد.
- **هویت اجتماعی**: در برنامهٔ نهایی ۱۴۰۵، رشتهٔ انسانی به‌جای هویت اجتماعی جامعه‌شناسی ۳ امتحان می‌دهد
  (https://www.kanoon.ir/Article/458799 ، https://www.heyvagroup.com/shownews/11871/) — پس برای کاربر اختیاری است؛ برگه‌های نهایی‌اش در آرشیو نهایی ماندند.

## سابقهٔ هرس (09970ec) — همان فهرست قبلی

## خلاصه بر اساس دلیل و درس

| دلیل | درس | تعداد |
|---|---|---|
| فایل دبستان/متوسطهٔ اول | فارسی (دبستان/متوسطهٔ اول) (`farsi`) | 250 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | مطالعات اجتماعی (`social_studies`) | 222 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | نگارش (`negaresh`) | 214 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | علوم (`science`) | 199 |
| فایل دبستان/متوسطهٔ اول | ریاضی (دبستان/متوسطهٔ اول و صفر) (`math`) | 153 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | قرآن (دبستان/متوسطهٔ اول) (`quran`) | 143 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | هدیه‌های آسمان (`hedyeh`) | 139 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | فرهنگ و هنر (`honar`) | 105 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | سواد رسانه‌ای/محیط زیست/مدیریت خانواده (`media_environment`) | 102 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | تفکر و پژوهش (`tafakkor`) | 97 |
| فایل دبستان/متوسطهٔ اول | عربی (متوسطهٔ اول و صفر) (`arabic`) | 57 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | پیام‌های آسمان (`payam`) | 48 |
| فایل دبستان/متوسطهٔ اول | انگلیسی (متوسطهٔ اول و صفر) (`english`) | 44 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | کار و فناوری (`karfan`) | 42 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | روش مطالعه (`study_methods`) | 36 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | آمادگی دفاعی (`defa`) | 25 |
| درس خارج از کنکور انسانی ۱۴۰۶/نهایی/فرهنگیان | هویت اجتماعی (`social_identity`) | 20 |
| مسیر «از صفر/زیر صفر» (پایهٔ ۱ تا ۹) | عروض صفر (`fonoon`) | 19 |
| مسیر «از صفر/زیر صفر» (پایهٔ ۱ تا ۹) | عربی (متوسطهٔ اول و صفر) (`arabic`) | 11 |
| مسیر «از صفر/زیر صفر» (پایهٔ ۱ تا ۹) | انگلیسی (متوسطهٔ اول و صفر) (`english`) | 11 |
| فایل دبستان/متوسطهٔ اول | منطق/فلسفهٔ صفر (`philosophy`) | 10 |
| مسیر «از صفر/زیر صفر» (پایهٔ ۱ تا ۹) | ریاضی (دبستان/متوسطهٔ اول و صفر) (`math`) | 5 |
| فایل دبستان/متوسطهٔ اول | جغرافیا صفر (`geography`) | 4 |
| فایل دبستان/متوسطهٔ اول | تاریخ صفر (`history`) | 4 |
| مسیر «از صفر/زیر صفر» (پایهٔ ۱ تا ۹) | جامعه‌شناسی صفر (`sociology`) | 2 |
| فایل دبستان/متوسطهٔ اول | جامعه‌شناسی صفر (`sociology`) | 2 |
| مسیر «از صفر/زیر صفر» (پایهٔ ۱ تا ۹) | روان‌شناسی صفر (`psychology`) | 1 |
| مسیر «از صفر/زیر صفر» (پایهٔ ۱ تا ۹) | جغرافیا صفر (`geography`) | 1 |
| مسیر «از صفر/زیر صفر» (پایهٔ ۱ تا ۹) | تاریخ صفر (`history`) | 1 |
| فایل دبستان/متوسطهٔ اول | اقتصاد صفر (`economics`) | 1 |

## فایل‌های کاملاً حذف‌شده

`ArabicZeroTrackCompletion1406.kt`, `AroozZeroCompletion1406.kt`, `Dini3Completion1406.kt`, `EconomicsCompletion1406.kt`, `ElementaryE10Completion1406.kt`, `ElementaryE11Completion1406.kt`, `ElementaryE12Completion1406.kt`, `ElementaryE13Completion1406.kt`, `ElementaryE14Completion1406.kt`, `ElementaryE15Completion1406.kt`, `ElementaryE16Completion1406.kt`, `ElementaryE17Completion1406.kt`, `ElementaryE18Completion1406.kt`, `ElementaryE19Completion1406.kt`, `ElementaryE1Completion1406.kt`, `ElementaryE20Completion1406.kt`, `ElementaryE21Completion1406.kt`, `ElementaryE22Completion1406.kt`, `ElementaryE23Completion1406.kt`, `ElementaryE24Completion1406.kt`, `ElementaryE25Completion1406.kt`, `ElementaryE26Completion1406.kt`, `ElementaryE27Completion1406.kt`, `ElementaryE28Completion1406.kt`, `ElementaryE29Completion1406.kt`, `ElementaryE2Completion1406.kt`, `ElementaryE30Completion1406.kt`, `ElementaryE31Completion1406.kt`, `ElementaryE32Completion1406.kt`, `ElementaryE33Completion1406.kt`, `ElementaryE34Completion1406.kt`, `ElementaryE35Completion1406.kt`, `ElementaryE36Completion1406.kt`, `ElementaryE37Completion1406.kt`, `ElementaryE38Completion1406.kt`, `ElementaryE39Completion1406.kt`, `ElementaryE3Completion1406.kt`, `ElementaryE40Completion1406.kt`, `ElementaryE41Completion1406.kt`, `ElementaryE42Completion1406.kt`, `ElementaryE43Completion1406.kt`, `ElementaryE44Completion1406.kt`, `ElementaryE45Completion1406.kt`, `ElementaryE46Completion1406.kt`, `ElementaryE47Completion1406.kt`, `ElementaryE48Completion1406.kt`, `ElementaryE49Completion1406.kt`, `ElementaryE4Completion1406.kt`, `ElementaryE50Completion1406.kt`, `ElementaryE51Completion1406.kt`, `ElementaryE52Completion1406.kt`, `ElementaryE53Completion1406.kt`, `ElementaryE54Completion1406.kt`, `ElementaryE55Completion1406.kt`, `ElementaryE56Completion1406.kt`, `ElementaryE57Completion1406.kt`, `ElementaryE58Completion1406.kt`, `ElementaryE5Completion1406.kt`, `ElementaryE6Completion1406.kt`, `ElementaryE7Completion1406.kt`, `ElementaryE8Completion1406.kt`, `ElementaryE9Completion1406.kt`, `ElementaryGrade1PracticeCompletion1406.kt`, `ElementaryGrade2PracticeCompletion1406.kt`, `ElementaryGrade3PracticeCompletion1406.kt`, `ElementaryGrade4PracticeCompletion1406.kt`, `ElementaryGrade5PracticeCompletion1406.kt`, `ElementaryGrade6PracticeCompletion1406.kt`, `ElementaryMiddleMissingPractices1406.kt`, `EnglishZeroFinalCompletion1406.kt`, `FarsiFreeLessonsAndPracticalActivities1406.kt`, `FoundationsArabicEnglish1406.kt`, `FoundationsF1Completion1406.kt`, `FoundationsF2Completion1406.kt`, `FoundationsF3Completion1406.kt`, `FoundationsF4Completion1406.kt`, `FoundationsF5Completion1406.kt`, `FoundationsF6Completion1406.kt`, `FoundationsF7Completion1406.kt`, `FoundationsF8Completion1406.kt`, `FoundationsF9Completion1406.kt`, `FoundationsMathPersian1406.kt`, `GapFamilyBoysPart1Completion1406.kt`, `GapFamilyBoysPart2Completion1406.kt`, `GapFamilyBoysPart3Completion1406.kt`, `GapFamilyGirlsCompletion1406.kt`, `GapKarafariniPart1Completion1406.kt`, `GapKarafariniPart2Completion1406.kt`, `GapKarafariniPart3Completion1406.kt`, `GapKarafariniPart4Completion1406.kt`, `GapResanehPart1Completion1406.kt`, `GapResanehPart2Completion1406.kt`, `GapResanehPart3Completion1406.kt`, `Grade10DefaFull1406.kt`, `MiddleGrade7PracticeCompletion1406.kt`, `MiddleGrade8PracticeCompletion1406.kt`, `MiddleGrade9PracticeCompletion1406.kt`, `MiddleM10Completion1406.kt`, `MiddleM11Completion1406.kt`, `MiddleM12Completion1406.kt`, `MiddleM13Completion1406.kt`, `MiddleM14Completion1406.kt`, `MiddleM15Completion1406.kt`, `MiddleM16Completion1406.kt`, `MiddleM17Completion1406.kt`, `MiddleM18Completion1406.kt`, `MiddleM19Completion1406.kt`, `MiddleM1Completion1406.kt`, `MiddleM20Completion1406.kt`, `MiddleM21Completion1406.kt`, `MiddleM22Completion1406.kt`, `MiddleM23Completion1406.kt`, `MiddleM24Completion1406.kt`, `MiddleM25Completion1406.kt`, `MiddleM26Completion1406.kt`, `MiddleM27Completion1406.kt`, `MiddleM28Completion1406.kt`, `MiddleM29Completion1406.kt`, `MiddleM2Completion1406.kt`, `MiddleM30Completion1406.kt`, `MiddleM31Completion1406.kt`, `MiddleM32Completion1406.kt`, `MiddleM33Completion1406.kt`, `MiddleM33Part2Completion1406.kt`, `MiddleM34Completion1406.kt`, `MiddleM35Completion1406.kt`, `MiddleM36Completion1406.kt`, `MiddleM37Completion1406.kt`, `MiddleM38Completion1406.kt`, `MiddleM39Completion1406.kt`, `MiddleM3Completion1406.kt`, `MiddleM40Completion1406.kt`, `MiddleM41Completion1406.kt`, `MiddleM42Completion1406.kt`, `MiddleM43Completion1406.kt`, `MiddleM44Completion1406.kt`, `MiddleM45Completion1406.kt`, `MiddleM46Completion1406.kt`, `MiddleM46Part2Completion1406.kt`, `MiddleM4Completion1406.kt`, `MiddleM5Completion1406.kt`, `MiddleM6Completion1406.kt`, `MiddleM7Completion1406.kt`, `MiddleM8Completion1406.kt`, `MiddleM9Completion1406.kt`, `Negaresh12Part1Completion1406.kt`, `Negaresh12Part2Completion1406.kt`, `Negaresh3Completion1406.kt`, `NegareshBaseSkillsPart1Completion1406.kt`, `NegareshBaseSkillsPart2Completion1406.kt`, `NegareshCompletion1406.kt`, `NegareshPracticeCompletion1406.kt`, `SiteFreeResourcesCompletion1406.kt`, `SiteGozinehMethodsCompletion1406.kt`, `SiteKanoonMethodsCompletion1406.kt`, `SiteKanoonPathCompletion1406.kt`, `SiteTopperExperienceCompletion1406.kt`, `SocialStudyTipsCompletion1406.kt`, `StudyMethodsCompletion1406.kt`, `StudyMethodsPlanningCompletion1406.kt`

## فهرست کامل شناسه‌ها (برای افزودن نام مستعار)

<details><summary><code>ArabicAndEnglishCurriculum.kt</code> — 4</summary>

- `arabic_0000_absolute_zero_7th_to_12th_khodemoni` — درس زیرِ صفر عربی (به زبان کاملاً خودمونی): مخصوص کسی که از کلاس هفتم تا امروز هیچی از عرب
- `arabic_00_sigha_hand_code` — (پایه هفتم تا نهم): آموزش کامل تشخیص ۱۴ صیغه فعل ماضی، مضارع، امر و نهی
- `english_000_zero_dictionary_grammar_words` — درس زیرِ صفر زبان انگلیسی: معنی تک‌تک کلمات گرامری (Verb، Subject، Object و...) به زبان کا
- `english_00_seventh_grade_train` — انگلیسی: ساختار کامل زمان‌های اصلی انگلیسی (حال، گذشته، آینده و ماضی نقلی)

</details>

<details><summary><code>ArabicZeroTrackCompletion1406.kt</code> — 6</summary>

- `ar-zero-01` — عربی از صفر ۱: الفبا و صداها — هر حرف اول با صدای ترکی
- `ar-zero-02` — عربی از صفر ۲: ضمیرها — من، تو، او با پل ترکی
- `ar-zero-03` — عربی از صفر ۳: جمله اسمیه — مبتدا و خبر با مثال‌های روزمره
- `ar-zero-04` — عربی از صفر ۴: جمله فعلیه — فعل و فاعل با مثال‌های روزمره
- `ar-zero-05` — عربی از صفر ۵: اولین ترجمه‌ها — ۲۰ جمله کوتاه، قدم‌به‌قدم
- `ar-zero-06` — عربی از صفر ۶: قواعد پرتکرار کنکور — معرفه و نکره + ماضی و مضارع

</details>

<details><summary><code>AroozAndLogicMethods1406.kt</code> — 3</summary>

- `aroozm1406-01-rhythm-clap` — عروض سماعی: اول گوش، بعد دست، بعد قلم — ضرب گرفتن با دست
- `aroozm1406-02-taghtee` — تقطیع ۷ مرحله‌ای و دست‌نویس رنگی: از شنیدن وزن تا نام‌گذاری آن
- `aroozm1406-03-poetry-hook` — حفظ شعر: شعر بلند را جزیره‌جزیره حفظ کن — بخش‌بندی و کلمه قلاب

</details>

<details><summary><code>AroozZeroCompletion1406.kt</code> — 15</summary>

- `arozero-01-heja-clap` — هجا چیست؟ با دست زدن حسش کن
- `arozero-02-taghtee` — تقطیع: شعر را تکه‌تکه کن
- `arozero-03-rokn-rhythm` — رکن‌ها: اول آهنگ، بعد اسم
- `arozero-04-hazaj` — آهنگ هزج: اول این آهنگ را با دست بزن، بعد اسمش را بگو
- `arozero-05-rajaz` — آهنگ رجز: اول این آهنگ را با دست بزن، بعد اسمش را بگو
- `arozero-06-ramal` — آهنگ رمل: اول این آهنگ را با دست بزن، بعد اسمش را بگو
- `arozero-07-mozare` — آهنگ مضارع: اول این آهنگ را با دست بزن، بعد اسمش را بگو
- `arozero-08-mojtass` — آهنگ مجتث: اول این آهنگ را با دست بزن، بعد اسمش را بگو
- `arozero-09-motaqareb` — آهنگ متقارب: اول این آهنگ را با دست بزن، بعد اسمش را بگو
- `arozero-10-kamel` — آهنگ کامل: اول این آهنگ را با دست بزن، بعد اسمش را بگو
- `arozero-11-monsareh` — آهنگ منسرح: اول این آهنگ را با دست بزن، بعد اسمش را بگو
- `arozero-12-dowri` — اوزان دوری: اول مکث وسط مصراع را بشنو، بعد اسمش را بگو
- `arozero-13-licenses` — اختیارات شاعری: اول گوش بده که شاعر چه چیزی را عوض کرده است
- `arozero-14-ghafieh` — قافیه از صفر: آخر مصراع‌ها چه صدایی تکرار می‌شود؟
- `arozero-15-ghafieh-defects` — عیب‌های قافیه: وقتی صدای آخر بیت خراب است

</details>

<details><summary><code>BismillahAndMnemonicsCurriculum.kt</code> — 3</summary>

- `arabic_000_bismillah_mastery` — مبانی بنیادین عربی: الفبای حرکات، تشخیص اسم، فعل و حرف از صفر مطلق
- `english_000_bismillah_mastery` — مبانی بنیادین زبان انگلیسی: قانونِ «to + فعل» در برابر «V-ing» و نشانه‌های ماضی نقلی
- `math_000_bismillah_mastery` — مبانی بنیادین ریاضی: خانواده‌های اعداد (N، W، Z، Q، R) و قواعد محاسباتی

</details>

<details><summary><code>CentPercentFullCurriculum1406.kt</code> — 7</summary>

- `family_12_management_lifestyle_complete` — مدیریت خانواده و سبک زندگی (دوازدهم): ازدواج، ارتباط همسران و اقتصاد خانواده
- `hoviyat_04_iranian_islamic_identity_globalization` — فصل ۵ و ۶ هویت اجتماعی (دوازدهم): هویت ایرانی-اسلامی، انقلاب اسلامی و جهانی شدن
- `math_01b_powers_radicals_identities` — توان، رادیکال، اتحادهای جبری (مربع، مزدوج، جمله مشترک) و تجزیه
- `math_02b_sets_venn_intervals` — مجموعه‌ها، نمودار ون، اشتراک و اجتماع، بازه‌های حقیقی و قدرمطلق
- `mohit_11_ch2_biodiversity_energy_pollution` — انسان و محیط زیست (یازدهم): درس ۴ تا ۷ (انرژی، پسماند، تنوع زیستی و گردشگری پایدار)
- `negaresh_10_ch2_proverb_parable_writing` — نگارش ۱ (دهم): مثل‌نویسی، حکایت‌نگاری، نوشتن با فهرست و سنجش و مقایسه
- `resaneh_10_ch2_media_diet_ethics_entrepreneurship` — تفکر و سواد رسانه‌ای (دهم) و کارگاه کارآفرینی: رژیم مصرف، اخلاق رسانه‌ای و بوم کسب‌وکار

</details>

<details><summary><code>CentPercentMasteryCurriculum1406.kt</code> — 2</summary>

- `negaresh_03_grade11_report_dialogue_recreate` — گزارش‌نویسی، گفتگو و مناظره، و بازآفرینی مَثَل
- `resaneh_01_persuasion_techniques` — فنون اقناع در سواد رسانه‌ای (تداعی معانی، طعمه‌گذاری و ترس)

</details>

<details><summary><code>ElementaryE10Completion1406.kt</code> — 10</summary>

- `elem2-math-01-adad-ragham` — ریاضی دوم فصل ۱: عدد و رقم — رقم‌ها آجرهای عدد هستند
- `elem2-math-02-jam-tafrigh-doraghami` — ریاضی دوم فصل ۲: جمع و تفریق اعداد دو رقمی — با انتقال و قرض
- `elem2-math-03-ashkal-handasi` — ریاضی دوم فصل ۳: اشکال هندسی — دایره، مربع، مستطیل و مثلث
- `elem2-math-04-adad-se-raghami` — ریاضی دوم فصل ۴: عددهای سه رقمی — صدتایی هم آمد
- `elem2-math-05-andazegiri` — ریاضی دوم فصل ۵: اندازه‌گیری — طول، جرم، زمان و گنجایش
- `elem2-math-06-jam-tafrigh-se-raghami` — ریاضی دوم فصل ۶: جمع و تفریق اعداد سه رقمی — با انتقال و قرض
- `elem2-negaresh-14-parcham` — نگارش دوم ۱۴: پرچم — یک جمله کامل درباره پرچم ایران بنویس
- `elem2-negaresh-15-norouz` — نگارش دوم ۱۵: نوروز — خاطره عید را به ترتیب بنویس
- `elem2-negaresh-16-parvaz-ghatre` — نگارش دوم ۱۶: پرواز قطره — از زبان یک قطره آب بنویس
- `elem2-negaresh-17-mesl-daneshmandan` — نگارش دوم ۱۷: مثل دانشمندان — مشاهده‌ات را بنویس

</details>

<details><summary><code>ElementaryE11Completion1406.kt</code> — 10</summary>

- `elem2-math-07-kasr-ehtemal` — ریاضی دوم ۷: کسر و احتمال — از صفر
- `elem2-math-08-amar-nemudar` — ریاضی دوم ۸: آمار و نمودار — از صفر
- `elem2-science-01-zang-olum` — علوم دوم ۱: زنگ علوم، گردش در باغ — از صفر
- `elem2-science-02-havay-salem` — علوم دوم ۲: هوای سالم، آب سالم — از صفر
- `elem2-science-03-gardesh-zamin-1` — علوم دوم ۳: زندگی ما و گردش زمین (۱) — از صفر
- `elem2-science-04-gardesh-zamin-2` — علوم دوم ۴: زندگی ما و گردش زمین (۲) — از صفر
- `elem2-science-05-payam-ramz-seda` — علوم دوم ۵: پیام رمز را پیدا کن (۱) — از صفر
- `elem2-science-06-payam-ramz-nur` — علوم دوم ۶: پیام رمز را پیدا کن (۲) — از صفر
- `elem2-science-07-agar-tamam-shavad` — علوم دوم ۷: اگر تمام شود… — از صفر
- `elem2-science-08-besazim-lezzat` — علوم دوم ۸: بسازیم و لذت ببریم — از صفر

</details>

<details><summary><code>ElementaryE12Completion1406.kt</code> — 10</summary>

- `elem2-hedyeh-01-هدیه‌های-خدا` — هدیه دوم ۱: هدیه‌های خدا — همه‌چیز هدیه خداست
- `elem2-hedyeh-02-پرندگان-چه-می‌گویند` — هدیه دوم ۲: پرندگان چه می‌گویند؟ — آواز پرنده‌ها
- `elem2-hedyeh-03-خاطره‌ی-ماه` — هدیه دوم ۳: خاطره‌ی ماه — ماه در آسمان شب
- `elem2-hedyeh-04-مهربان‌تر-از-مادر` — هدیه دوم ۴: مهربان‌تر از مادر — خدا از همه مهربان‌تر است
- `elem2-science-09-سرگذشت-دانه` — علوم دوم ۹: سرگذشت دانه — دانه چطور گیاه می‌شود؟
- `elem2-science-10-درون-آشیانه‌ها` — علوم دوم ۱۰: درون آشیانه‌ها — خانه پرنده‌ها
- `elem2-science-11-من-رشد-می‌کنم` — علوم دوم ۱۱: من رشد می‌کنم — بزرگ شدن من
- `elem2-science-12-برای-جشن-آماده-شویم` — علوم دوم ۱۲: برای جشن آماده شویم — جشن یعنی دور هم شادی
- `elem2-science-13-بعد-از-جشن` — علوم دوم ۱۳: بعد از جشن — تمیز کردن و نگه داشتن
- `elem2-science-14-از-گذشته-تا-آینده` — علوم دوم ۱۴: از گذشته تا آینده — سرگذشت نان

</details>

<details><summary><code>ElementaryE13Completion1406.kt</code> — 10</summary>

- `elem2-hedyeh-05-vozou` — هدیه دوم ۵: می‌خواهم وضو بگیرم — آماده شدن برای حرف زدن با خدا
- `elem2-hedyeh-06-payambaran` — هدیه دوم ۶: پیامبران خدا — راهنماهای مهربان مردم
- `elem2-hedyeh-07-mehman-kochak` — هدیه دوم ۷: مهمان کوچک — مهربانی پیامبر با بچه‌ها
- `elem2-hedyeh-08-jashn-milad` — هدیه دوم ۸: جشن میلاد — تولد پیامبر خدا
- `elem2-hedyeh-09-ahle-beyt` — هدیه دوم ۹: اهل بیت پیامبر — خانواده پیامبر خدا
- `elem2-hedyeh-10-khanevade-bakhshande` — هدیه دوم ۱۰: خانواده‌ی بخشنده — بخشش یعنی دادن با خوشحالی
- `elem2-hedyeh-11-namaz` — هدیه دوم ۱۱: نماز بخوانیم — بهترین راه حرف زدن با خدا
- `elem2-hedyeh-12-pedar-mehraban` — هدیه دوم ۱۲: پدر مهربان — امام علی و کودکان یتیم
- `elem2-hedyeh-13-behtarin-doust` — هدیه دوم ۱۳: بهترین دوست — امام حسن و مرد مسافر
- `elem2-hedyeh-14-doaye-baran` — هدیه دوم ۱۴: دعای باران — دعای امام حسین برای مردم کوفه

</details>

<details><summary><code>ElementaryE14Completion1406.kt</code> — 10</summary>

- `elem2-hedyeh-15-bacheha-salam` — هدیه دوم ۱۵: بچه‌ها سلام! — از صفر
- `elem2-hedyeh-16-kiseye-sanjab` — هدیه دوم ۱۶: کیسه‌ی سنجاب کوچولو — از صفر
- `elem2-hedyeh-17-vaghte-namaz` — هدیه دوم ۱۷: وقت نماز — از صفر
- `elem2-hedyeh-18-khatereye-naneveshte` — هدیه دوم ۱۸: خاطره‌ی نانوشته — از صفر
- `elem2-hedyeh-19-jashne-bozorg` — هدیه دوم ۱۹: جشن بزرگ — از صفر
- `elem2-hedyeh-20-dar-kenare-sofre` — هدیه دوم ۲۰: در کنار سفره — از صفر
- `elem2-quran-01-alef-koochak-sokoon` — قرآن دوم ۱: الف کوچک و سکون — از صفر
- `elem2-quran-02-tashdid-etessalat` — قرآن دوم ۲: تشدید و اتصالات — از صفر
- `elem2-quran-03-sooreye-hamd` — قرآن دوم ۳: سوره حمد و حرف ک — از صفر
- `elem2-quran-04-sooreye-nas` — قرآن دوم ۴: سوره ناس و حرف‌های ـه و ه — از صفر

</details>

<details><summary><code>ElementaryE15Completion1406.kt</code> — 11</summary>

- `elem2-quran-05-falaq-tanvin` — قرآن دوم ۵: سوره فلق و تنوین‌ها — از صفر
- `elem2-quran-06-towhid-he` — قرآن دوم ۶: سوره توحید و «ـه و» و «ـه ی» — از صفر
- `elem2-quran-07-nasr-hamze` — قرآن دوم ۷: سوره نصر، فتح مکه و همزه — از صفر
- `elem2-quran-08-kowsar-hamze-ye` — قرآن دوم ۸: سوره کوثر، «ئـ» و کودک خداپرست — از صفر
- `elem2-quran-09-asr-kar-khub` — قرآن دوم ۹: سوره عصر و کارهای خوب — از صفر
- `elem2-quran-10-fil-maun` — قرآن دوم ۱۰: سوره فیل، اصحاب فیل و سوره ماعون — از صفر
- `elem2-quran-11-kafirun-char-qol` — قرآن دوم ۱۱: سوره کافرون و چهار قل — از صفر
- `elem2-quran-12-sharh-inshirah` — قرآن دوم ۱۲: سوره شرح (انشراح) — پس از هر سختی، آسانی است — از صفر
- `elem2-quran-13-tin-bot-shekan` — قرآن دوم ۱۳: سوره تین و قهرمان بت‌شکن — از صفر
- `elem2-quran-14-qadr-bagh-atash` — قرآن دوم ۱۴: سوره قدر و باغی میان آتش — از صفر
- `elem2-quran-15-tabestan-sokhan-akhar` — قرآن دوم ۱۵: سخن آخر — قرآن در تابستان — از صفر

</details>

<details><summary><code>ElementaryE16Completion1406.kt</code> — 10</summary>

- `elem3-farsi-01-mahalle-ma` — فارسی سوم ۱: محله ما — همسایه‌ها و زندگی در محله
- `elem3-farsi-02-zang-varzesh` — فارسی سوم ۲: زنگ ورزش — بازی، سلامتی و همکاری
- `elem3-farsi-03-aseman-abi` — فارسی سوم ۳: آسمان آبی، طبیعت پاک — هوای پاک و زمین پاک
- `elem3-farsi-04-avaz-gonjeshk` — فارسی سوم ۴: آواز گنجشک — صدای صبح و زیبایی طبیعت
- `elem3-farsi-05-boladorchin` — فارسی سوم ۵: بلدرچین و برزگر — سه پند دانا
- `elem3-farsi-06-fadakaran` — فارسی سوم ۶: فداکاران — کسانی که برای دیگران از خود می‌گذرند
- `elem3-farsi-07-kar-nik` — فارسی سوم ۷: کار نیک — نیکی‌های کوچک، دل‌های بزرگ
- `elem3-farsi-08-pirahan-beheshti` — فارسی سوم ۸: پیراهن بهشتی — پاداش نیکی و مهربانی
- `elem3-farsi-09-bu-narges` — فارسی سوم ۹: بوی نرگس — بوی خوش بهار
- `elem3-farsi-10-yar-mehraban` — فارسی سوم ۱۰: یار مهربان — کتاب، بهترین دوست

</details>

<details><summary><code>ElementaryE17Completion1406.kt</code> — 10</summary>

- `elem3-farsi-11-nevisande-bozorg` — فارسی سوم ۱۱: نویسنده بزرگ — سعدی و حکایت حاتم طایی
- `elem3-farsi-12-iran-aziz` — فارسی سوم ۱۲: ایران عزیز — شعر میهن
- `elem3-farsi-13-dars-azad` — فارسی سوم ۱۳: درس آزاد — روش خواندن و فهم متن آزاد
- `elem3-farsi-14-iran-abad` — فارسی سوم ۱۴: ایران آباد — تلاش برای آبادانی میهن
- `elem3-farsi-15-darya` — فارسی سوم ۱۵: دریا — شعر دریا و تشبیه
- `elem3-farsi-16-agar-jangal-nabashad` — فارسی سوم ۱۶: اگر جنگل نباشد — اهمیت جنگل
- `elem3-farsi-17-cheshmhaye-aseman` — فارسی سوم ۱۷: چشم‌های آسمان — ستاره‌ها و آسمان
- `elem3-negaresh-01-mahalle-ma` — نگارش سوم ۱: محله ما — توصیف محله با حواس پنج‌گانه
- `elem3-negaresh-02-zang-varzesh` — نگارش سوم ۲: زنگ ورزش — نوشتن با ترتیب زمانی
- `elem3-negaresh-03-aseman-abi` — نگارش سوم ۳: آسمان آبی، طبیعت پاک — نوشتن درباره طبیعت

</details>

<details><summary><code>ElementaryE18Completion1406.kt</code> — 10</summary>

- `elem3-negaresh-04-avaz-gonjeshk` — نگارش سوم ۴: آواز گنجشک — توصیف صداها
- `elem3-negaresh-05-boladorchin` — نگارش سوم ۵: بلدرچین و برزگر — بازنویسی حکایت
- `elem3-negaresh-06-fadakaran` — نگارش سوم ۶: فداکاران — نوشتن درباره فداکاری
- `elem3-negaresh-07-kar-nik` — نگارش سوم ۷: کار نیک — نوشتن درباره کار نیک
- `elem3-negaresh-08-pirahan-beheshti` — نگارش سوم ۸: پیراهن بهشتی — نوشتن درباره بخشش
- `elem3-negaresh-09-bu-narges` — نگارش سوم ۹: بوی نرگس — نوشتن با حس بویایی
- `elem3-negaresh-10-yar-mehraban` — نگارش سوم ۱۰: یار مهربان — نوشتن درباره کتاب
- `elem3-negaresh-11-nevisande-bozorg` — نگارش سوم ۱۱: نویسنده بزرگ — نوشتن درباره سعدی
- `elem3-negaresh-12-iran-aziz` — نگارش سوم ۱۲: ایران عزیز — نوشتن درباره وطن
- `elem3-negaresh-13-dars-azad` — نگارش سوم ۱۳: درس آزاد — روش نوشتن درباره متن آزاد

</details>

<details><summary><code>ElementaryE19Completion1406.kt</code> — 10</summary>

- `elem3-math-01-olguha` — ریاضی سوم فصل ۱: الگوها — الگویابی و شمارش چندتا چندتا
- `elem3-math-02-adadhaye-chahar-raghami` — ریاضی سوم فصل ۲: عددهای چهار رقمی — هزار و ارزش مکانی
- `elem3-math-03-adadhaye-kesri` — ریاضی سوم فصل ۳: عددهای کسری — کسر چیست و کسرها با هم برابرند؟
- `elem3-math-04-zarb-taqsim` — ریاضی سوم فصل ۴: ضرب و تقسیم — ضرب عددهای یک رقمی و تقسیم
- `elem3-math-05-mohit-masahat` — ریاضی سوم فصل ۵: محیط و مساحت — دور تا دور و سطح داخل شکل
- `elem3-math-06-jam-tafriq` — ریاضی سوم فصل ۶: جمع و تفریق — جمع و تفریق عددهای چهار رقمی
- `elem3-negaresh-14-iran-abad` — نگارش سوم ۱۴: ایران آباد — نوشتن درباره آبادانی ایران
- `elem3-negaresh-15-darya` — نگارش سوم ۱۵: دریا — توصیف دریا با حواس پنج‌گانه
- `elem3-negaresh-16-agar-jangal-nabashad` — نگارش سوم ۱۶: اگر جنگل نباشد — نوشتن علت و نتیجه
- `elem3-negaresh-17-cheshmhaye-aseman` — نگارش سوم ۱۷: چشم‌های آسمان — توصیف آسمان شب و ستاره‌ها

</details>

<details><summary><code>ElementaryE1Completion1406.kt</code> — 10</summary>

- `elem1-farsi-01-negareh-1` — فارسی اول ۱: نگاره‌ها ۱ — از خانه تا کلاس
- `elem1-farsi-02-negareh-2` — فارسی اول ۲: نگاره‌ها ۲ — بازی، روستا، طبیعت، مسجد و نوروز
- `elem1-farsi-03-neshane-01` — فارسی اول ۳: نشانه ۱ — آ ا و بـ ب
- `elem1-farsi-04-neshane-02` — فارسی اول ۴: نشانه ۲ — اَ و َ و د
- `elem1-farsi-05-neshane-03` — فارسی اول ۵: نشانه ۳ — مـ م و سـ س
- `elem1-farsi-06-neshane-04` — فارسی اول ۶: نشانه ۴ — او و و تـ ت
- `elem1-farsi-07-neshane-05` — فارسی اول ۷: نشانه ۵ — ر و نـ ن
- `elem1-farsi-08-neshane-06` — فارسی اول ۸: نشانه ۶ — ایـ یـ ی ای و ز
- `elem1-farsi-09-neshane-07` — فارسی اول ۹: نشانه ۷ — اِ و ِ و ـه و ه و شـ ش
- `elem1-farsi-10-neshane-08` — فارسی اول ۱۰: نشانه ۸ — یـ ی و اُ و ُ

</details>

<details><summary><code>ElementaryE20Completion1406.kt</code> — 10</summary>

- `elem3-math-07-amar-ehtemal` — ریاضی سوم فصل ۷: آمار و احتمال — از صفر
- `elem3-math-08-zarb-adadha` — ریاضی سوم فصل ۸: ضرب عددها — از صفر
- `elem3-science-01-zang-olum` — علوم سوم درس ۱: زنگ علوم — از صفر
- `elem3-science-02-khorakiha` — علوم سوم درس ۲: خوراکی‌ها — از صفر
- `elem3-science-03-andazegiri-mavad` — علوم سوم درس ۳: اندازه‌گیری مواد — از صفر
- `elem3-science-04-mavad-atraf-ma` — علوم سوم درس ۴: مواد اطراف ما — از صفر
- `elem3-science-05-ab-made-ba-arzesh` — علوم سوم درس ۵: آب ماده با ارزش — از صفر
- `elem3-science-06-zendegi-ma-va-ab` — علوم سوم درس ۶: زندگی ما و آب — از صفر
- `elem3-science-07-nur-va-moshahede` — علوم سوم درس ۷: نور و مشاهده اجسام — از صفر
- `elem3-science-08-jostoju-besazim` — علوم سوم درس ۸: جست‌وجو کنیم و بسازیم — از صفر

</details>

<details><summary><code>ElementaryE21Completion1406.kt</code> — 10</summary>

- `elem3-science-09-niru-1` — علوم سوم درس ۹: نیرو همه جا (۱) — از صفر
- `elem3-science-10-niru-2` — علوم سوم درس ۱۰: نیرو همه جا (۲) — از صفر
- `elem3-science-11-bekarid-bebinid` — علوم سوم درس ۱۱: بکارید و ببینید — از صفر
- `elem3-science-12-har-kodam-jay-khod-1` — علوم سوم درس ۱۲: هر کدام جای خود (۱) — از صفر
- `elem3-science-13-har-kodam-jay-khod-2` — علوم سوم درس ۱۳: هر کدام جای خود (۲) — از صفر
- `elem3-science-14-az-gozashte-ta-ayande` — علوم سوم درس ۱۴: از گذشته تا آینده — از صفر
- `elem3-social-01-man-be-donya-amadam` — مطالعات سوم درس ۱: من به دنیا آمدم — از صفر
- `elem3-social-02-man-bozorgtar-shodeam` — مطالعات سوم درس ۲: من بزرگ‌تر شده‌ام — از صفر
- `elem3-social-03-aya-ma-mesl-ham-hastim` — مطالعات سوم درس ۳: آیا ما مثل هم هستیم؟ — از صفر
- `elem3-social-04-aaza-khanevade` — مطالعات سوم درس ۴: اعضای خانواده — از صفر

</details>

<details><summary><code>ElementaryE22Completion1406.kt</code> — 10</summary>

- `elem3-social-05-khanevade-dust-daram` — مطالعات اجتماعی سوم درس ۵: خانواده‌ام را دوست دارم — از صفر
- `elem3-social-06-taghyir-dar-khanevade` — مطالعات اجتماعی سوم درس ۶: تغییر در خانواده — از صفر
- `elem3-social-07-az-bozorgtarha-ghadrdani` — مطالعات اجتماعی سوم درس ۷: از بزرگ‌ترها قدردانی کنیم — از صفر
- `elem3-social-08-chera-hamkari` — مطالعات اجتماعی سوم درس ۸: چرا با هم همکاری می‌کنیم؟ — از صفر
- `elem3-social-09-moghararat-khane-ma` — مطالعات اجتماعی سوم درس ۹: مقررات خانه ما — از صفر
- `elem3-social-10-niyazhaye-khanevade` — مطالعات اجتماعی سوم درس ۱۰: نیازهای خانواده چگونه تأمین می‌شود؟ — از صفر
- `elem3-social-11-manabe` — مطالعات اجتماعی سوم درس ۱۱: منابع — از صفر
- `elem3-social-12-dorost-masraf-konim` — مطالعات اجتماعی سوم درس ۱۲: درست مصرف کنیم — از صفر
- `elem3-social-13-bazyaft` — مطالعات اجتماعی سوم درس ۱۳: بازیافت — از صفر
- `elem3-social-14-khaneam-dust-daram` — مطالعات اجتماعی سوم درس ۱۴: خانه‌ام را دوست دارم — از صفر

</details>

<details><summary><code>ElementaryE23Completion1406.kt</code> — 10</summary>

- `elem3-hedyeh-01-astinhaye-khali` — هدیه سوم ۱: آستین‌های خالی
- `elem3-social-15-khaneha-tafavot` — مطالعات سوم ۱۵: خانه‌ها با هم تفاوت دارند
- `elem3-social-16-khane-shoma-che-shekli` — مطالعات سوم ۱۶: خانه شما چه شکلی است؟
- `elem3-social-17-az-khane-mohafezat` — مطالعات سوم ۱۷: از خانه محافظت کنیم
- `elem3-social-18-madrese-dustdashtani` — مطالعات سوم ۱۸: مدرسه دوست‌داشتنی ما
- `elem3-social-19-makanhaye-madrese` — مطالعات سوم ۱۹: مکان‌های مدرسه را بشناسیم
- `elem3-social-20-khane-shoma-kojast` — مطالعات سوم ۲۰: خانه شما کجاست؟
- `elem3-social-21-jahathaye-asli` — مطالعات سوم ۲۱: جهت‌های اصلی
- `elem3-social-22-post` — مطالعات سوم ۲۲: پست
- `elem3-social-23-eimeni-kuche-khiaban` — مطالعات سوم ۲۳: ایمنی در کوچه و خیابان

</details>

<details><summary><code>ElementaryE24Completion1406.kt</code> — 10</summary>

- `elem3-hedyeh-02-ghorub-yek-ruz-bahari` — هدیه سوم ۲: غروب یک روز بهاری — دعا و شکرگزاری
- `elem3-hedyeh-03-hamishe-ba-man` — هدیه سوم ۳: همیشه با من — پیامبر امین
- `elem3-hedyeh-04-dar-kakh-namrud` — هدیه سوم ۴: در کاخ نمرود — حضرت ابراهیم
- `elem3-hedyeh-05-ruz-dahom` — هدیه سوم ۵: روز دهم — عاشورا
- `elem3-hedyeh-06-banuy-qahreman` — هدیه سوم ۶: بانوی قهرمان — حضرت زینب
- `elem3-hedyeh-07-bu-behesht` — هدیه سوم ۷: بوی بهشت — اویس قرنی
- `elem3-hedyeh-08-jashn-taklif` — هدیه سوم ۸: جشن تکلیف — بزرگ شدن
- `elem3-hedyeh-09-goftogu-ba-khoda` — هدیه سوم ۹: گفت‌وگو با خدا — دعا و نماز
- `elem3-hedyeh-10-mah-mihmani-khoda` — هدیه سوم ۱۰: ماه میهمانی خدا — ماه رمضان
- `elem3-hedyeh-11-eid-mosalamanan` — هدیه سوم ۱۱: عید مسلمانان — عید فطر

</details>

<details><summary><code>ElementaryE25Completion1406.kt</code> — 38</summary>

- `elem3-hedyeh-12-sokhan-asemani` — هدیه سوم ۱۲: سخن آسمانی — قرآن سخن خداست
- `elem3-hedyeh-13-entekhab-parvane` — هدیه سوم ۱۳: انتخاب پروانه — دوست خوب را انتخاب کن
- `elem3-hedyeh-14-om-abiha` — هدیه سوم ۱۴: ام ابیها — حضرت فاطمه، مادر پدرش
- `elem3-hedyeh-15-hamsafar-nashenas` — هدیه سوم ۱۵: همسفر ناشناس — به همسفر کمک کن
- `elem3-hedyeh-16-danatarin-mardom` — هدیه سوم ۱۶: داناترین مردم — امام باقر، دانای دین
- `elem3-hedyeh-17-khab-shirin` — هدیه سوم ۱۷: خواب شیرین — کمک امام صادق به نیازمند
- `elem3-hedyeh-18-ayene-sokhangu` — هدیه سوم ۱۸: آینه سخنگو — آینه راست می‌گوید
- `elem3-hedyeh-19-gandom-az-gandom` — هدیه سوم ۱۹: گندم از گندم بروید — هرچه بکاری، همان را درو می‌کنی
- `elem3-hedyeh-20-bagh-hamishe-bahar` — هدیه سوم ۲۰: باغ همیشه بهار — بهشت پاداش کار خوب است
- `elem3-quran-01-tarkib-horuf-harakat` — قرآن سوم ۱: ترکیب حروف و حرکات — از صفر روخوانی
- `elem3-quran-02-harf-saken` — قرآن سوم ۲: حرف ساکن — حرفی که حرکت ندارد
- `elem3-quran-03-tanvin` — قرآن سوم ۳: تنوین — دو حرکت روی هم
- `elem3-quran-04-tashdid` — قرآن سوم ۴: تشدید — حرف را دو بار بخوان
- `elem3-quran-05-khandan-hu-hi` — قرآن سوم ۵: خواندن «هو» و «هی» — ه آخر کلمه
- `elem3-quran-06-paye-hamze` — قرآن سوم ۶: پایه‌های همزه — همزه روی چه می‌نشیند؟
- `elem3-quran-07-horuf-nakhana-1` — قرآن سوم ۷: حروف ناخوانا ۱ — الف و واو ناخوانا
- `elem3-quran-08-horuf-nakhana-2` — قرآن سوم ۸: حروف ناخوانا ۲ — الف لام و یا ناخوانا
- `elem3-quran-09-horuf-nakhana-3` — قرآن سوم ۹: حروف ناخوانا ۳ — الف کوچک و یا ناخوانا
- `elem3-quran-10-sure-fil` — قرآن سوم ۱۰: سوره فیل — روخوانی قرآن با قواعد
- `elem3-quran-11-azan-eghame` — قرآن سوم ۱۱: اذان و اقامه — صدای دعوت به نماز
- `elem3-quran-12-sure-hamd` — قرآن سوم ۱۲: سوره حمد — مادر قرآن
- `elem3-quran-13-sure-tohid` — قرآن سوم ۱۳: سوره توحید — خدا یکی است
- `elem3-quran-14-azkar-namaz` — قرآن سوم ۱۴: اذکار نماز — ذکرهای رکوع و سجده
- `elem3-quran-15-aye-salavat` — قرآن سوم ۱۵: آیه صلوات — درود بر پیامبر
- `elem3-quran-16-ons-01-hamd-baghare` — قرآن سوم ۱۶: انس ۱ — سوره حمد و بقره آیه ۱ تا ۵
- `elem3-quran-17-ons-02-ayatalkorsi` — قرآن سوم ۱۷: انس ۲ — آیةالکرسی
- `elem3-quran-18-ons-03-ebrahim-zamzam` — قرآن سوم ۱۸: انس ۳ — ابراهیم آیه ۳۷ و ۳۸ + چشمه زمزم
- `elem3-quran-19-ons-04-esra` — قرآن سوم ۱۹: انس ۴ — اسراء آیه ۲۳ و ۲۴
- `elem3-quran-20-ons-05-ebrahim` — قرآن سوم ۲۰: انس ۵ — ابراهیم آیه ۳۹ تا ۴۱
- `elem3-quran-21-ons-06-balad` — قرآن سوم ۲۱: انس ۶ — سوره بلد
- `elem3-quran-22-ons-07-taha` — قرآن سوم ۲۲: انس ۷ — طه آیه ۱۷ تا ۲۴ + پیامبری موسی
- `elem3-quran-23-ons-08-taha` — قرآن سوم ۲۳: انس ۸ — طه آیه ۴۳ تا ۴۷ + به سوی مبارزه بزرگ
- `elem3-quran-24-ons-09-ghadr-zelzal` — قرآن سوم ۲۴: انس ۹ — سوره‌های قدر و زلزال
- `elem3-quran-25-ons-10-shoara` — قرآن سوم ۲۵: انس ۱۰ — شعراء آیه ۴۱ تا ۴۸
- `elem3-quran-26-ons-11-gharee` — قرآن سوم ۲۶: انس ۱۱ — سوره قارعه
- `elem3-quran-27-ons-12-fajr` — قرآن سوم ۲۷: انس ۱۲ — سوره فجر
- `elem3-quran-28-ons-13-adiyat` — قرآن سوم ۲۸: انس ۱۳ — سوره عادیات + داستان صبح پیروزی
- `elem3-quran-29-ons-14-alagh` — قرآن سوم ۲۹: انس ۱۴ — سوره علق

</details>

<details><summary><code>ElementaryE26Completion1406.kt</code> — 10</summary>

- `elem4-farsi-01-afaridegar-zibayi` — فارسی چهارم ۱: آفریدگار زیبایی — چهار فصل نقاش
- `elem4-farsi-02-kouch-parastouha` — فارسی چهارم ۲: کوچ پرستوها — سفر دور و دراز
- `elem4-farsi-03-raz-neshaneha` — فارسی چهارم ۳: راز نشانه‌ها — پسری که خوب نگاه کرد
- `elem4-farsi-04-arzesh-elm` — فارسی چهارم ۴: ارزش علم — علم بهتر است یا مال؟
- `elem4-farsi-05-rahaee-az-ghafas` — فارسی چهارم ۵: رهایی از قفس — طوطی و بازرگان
- `elem4-farsi-06-arash-kamangir` — فارسی چهارم ۶: آرش کمان‌گیر — تیری برای مرز ایران
- `elem4-farsi-07-mehman-shahr-ma` — فارسی چهارم ۷: مهمان شهر ما — مهمان‌نوازی ایرانی
- `elem4-farsi-08-dars-azad-1` — فارسی چهارم ۸: درس آزاد ۱ — چطور یک متن را انتخاب کنیم و بخوانیم؟
- `elem4-farsi-09-dars-azad-2` — فارسی چهارم ۹: درس آزاد ۲ — فهم عمیق متن و گفت‌وگو درباره آن
- `elem4-farsi-10-baghche-atfal` — فارسی چهارم ۱۰: باغچه اطفال — جبار باغچه‌بان

</details>

<details><summary><code>ElementaryE27Completion1406.kt</code> — 10</summary>

- `elem4-farsi-11-farmande-delha` — فارسی چهارم درس ۱۱: فرمانده دل‌ها — از صفر
- `elem4-farsi-12-ettefagh-sadeh` — فارسی چهارم درس ۱۲: اتفاق ساده — از صفر
- `elem4-farsi-13-lotf-hagh` — فارسی چهارم درس ۱۳: لطف حق — از صفر
- `elem4-farsi-14-adab-az-ke-amoukhti` — فارسی چهارم درس ۱۴: ادب از که آموختی؟ — از صفر
- `elem4-farsi-15-shir-va-moush` — فارسی چهارم درس ۱۵: شیر و موش — از صفر
- `elem4-farsi-16-porseshgari` — فارسی چهارم درس ۱۶: پرسشگری — از صفر
- `elem4-farsi-17-madrese-houshmand` — فارسی چهارم درس ۱۷: مدرسه هوشمند — از صفر
- `elem4-negaresh-01-afaridegar-zibayi` — نگارش چهارم درس ۱: آفریدگار زیبایی — از صفر
- `elem4-negaresh-02-kouch-parastouha` — نگارش چهارم درس ۲: کوچ پرستوها — از صفر
- `elem4-negaresh-03-raz-neshaneha` — نگارش چهارم درس ۳: راز نشانه‌ها — از صفر

</details>

<details><summary><code>ElementaryE28Completion1406.kt</code> — 10</summary>

- `elem4-negaresh-04-arzesh-elm` — نگارش چهارم ۴: ارزش علم — چرا علم ارزش دارد؟
- `elem4-negaresh-05-rahaee-az-ghafas` — نگارش چهارم ۵: رهایی از قفس — از زبان پرنده بنویس
- `elem4-negaresh-06-arash-kamangir` — نگارش چهارم ۶: آرش کمان‌گیر — قصه را به ترتیب بگو
- `elem4-negaresh-07-mehman-shahr-ma` — نگارش چهارم ۷: مهمان شهر ما — دعوت‌نامه و توصیف شهر
- `elem4-negaresh-08-dars-azad-1` — نگارش چهارم ۸: درس آزاد ۱ — موضوع خودت را انتخاب کن
- `elem4-negaresh-09-dars-azad-2` — نگارش چهارم ۹: درس آزاد ۲ — از فرهنگ خودت بنویس
- `elem4-negaresh-10-baghche-atfal` — نگارش چهارم ۱۰: باغچه اطفال — با آهنگ بنویس
- `elem4-negaresh-11-farmande-delha` — نگارش چهارم ۱۱: فرمانده دل‌ها — شرح حال یک الگو
- `elem4-negaresh-12-ettefagh-sadeh` — نگارش چهارم ۱۲: اتفاق ساده — خاطره یک روز معمولی
- `elem4-negaresh-13-lotf-hagh` — نگارش چهارم ۱۳: لطف حق — شکرگزاری با جمله‌های زیبا

</details>

<details><summary><code>ElementaryE29Completion1406.kt</code> — 10</summary>

- `elem4-math-01-adad-olguha` — ریاضی چهارم، فصل ۱: اعداد و الگوها — عددنویسی تا میلیون
- `elem4-math-02-kasr` — ریاضی چهارم، فصل ۲: کسر — شناخت کسر و جمع و تفریق آن
- `elem4-math-03-zarb-taghsim` — ریاضی چهارم، فصل ۳: ضرب و تقسیم — ضرب دو رقمی و تقسیم چند رقمی
- `elem4-math-04-andazegiri` — ریاضی چهارم، فصل ۴: اندازه‌گیری — زاویه، زمان و طول
- `elem4-math-05-adad-makhlout-ashari` — ریاضی چهارم، فصل ۵: عدد مخلوط و عدد اعشاری — از کسر تا اعشار
- `elem4-math-06-shekl-hendesi` — ریاضی چهارم، فصل ۶: شکل‌های هندسی — عمود و موازی، چهارضلعی و مساحت
- `elem4-negaresh-14-adab-az-ke-amoukhti` — نگارش چهارم ۱۴: ادب از که آموختی؟ — حکایت‌نویسی با پیام
- `elem4-negaresh-15-shir-va-moush` — نگارش چهارم ۱۵: شیر و موش — بازنویسی شعر به نثر
- `elem4-negaresh-16-porseshgari` — نگارش چهارم ۱۶: پرسشگری — سؤال خوب بپرسیم و مصاحبه کنیم
- `elem4-negaresh-17-madrese-houshmand` — نگارش چهارم ۱۷: مدرسه هوشمند — توصیف‌نویسی یک جا

</details>

<details><summary><code>ElementaryE2Completion1406.kt</code> — 10</summary>

- `elem1-farsi-11-neshane-09` — فارسی اول ۱۱: نشانه ۹ — «کـ ک» و «و»
- `elem1-farsi-12-neshane-10` — فارسی اول ۱۲: نشانه ۱۰ — «پـ پ» و «گـ گ»
- `elem1-farsi-13-neshane-11` — فارسی اول ۱۳: نشانه ۱۱ — «فـ ف» و «خـ خ»
- `elem1-farsi-14-neshane-12` — فارسی اول ۱۴: نشانه ۱۲ — «قـ ق» و «لـ ل»
- `elem1-farsi-15-neshane-13` — فارسی اول ۱۵: نشانه ۱۳ — «جـ ج» و «ـُ استثنا»
- `elem1-farsi-16-neshane-14` — فارسی اول ۱۶: نشانه ۱۴ — «هـ ـهـ ـه ه» و «چـ چ»
- `elem1-farsi-17-neshane-15` — فارسی اول ۱۷: نشانه ۱۵ — «ژ» و «خوا»
- `elem1-farsi-18-neshane-16` — فارسی اول ۱۸: نشانه ۱۶ — تشدید
- `elem1-farsi-19-neshane-17` — فارسی اول ۱۹: نشانه ۱۷ — «صـ ص» و «ذ»
- `elem1-farsi-20-neshane-18` — فارسی اول ۲۰: نشانه ۱۸ — «عـ ـعـ ـع ع» و «ثـ ث»

</details>

<details><summary><code>ElementaryE30Completion1406.kt</code> — 10</summary>

- `elem4-math-07-amar-ehtemal` — ریاضی چهارم ۷: آمار و احتمال — نمودار و شانس
- `elem4-science-01-zang-oloum` — علوم چهارم ۱: زنگ علوم — مثل یک دانشمند نگاه کن
- `elem4-science-02-makhloutha` — علوم چهارم ۲: مخلوط‌ها در زندگی — با هم ولی جدا
- `elem4-science-03-energy-niaz` — علوم چهارم ۳: انرژی، نیاز هر روز ما — نیروی زندگی
- `elem4-science-04-energy-elektriki` — علوم چهارم ۴: انرژی الکتریکی — مدار بسته، لامپ روشن
- `elem4-science-05-garma-madde` — علوم چهارم ۵: گرما و ماده — از گرم به سرد
- `elem4-science-06-sangha` — علوم چهارم ۶: سنگ‌ها — قصه میلیون‌ها سال زمین
- `elem4-science-07-ahanroba` — علوم چهارم ۷: آهن‌ربا در زندگی — جذب و دفع
- `elem4-science-08-aseman-shab` — علوم چهارم ۸: آسمان در شب — ماه و ستاره‌ها
- `elem4-science-09-badan-1` — علوم چهارم ۹: بدن ما، بخش یکم — استخوان‌ها و ماهیچه‌ها

</details>

<details><summary><code>ElementaryE31Completion1406.kt</code> — 10</summary>

- `elem4-science-10-badan-2` — علوم چهارم ۱۰: بدن ما ۲ — غذا چطور در بدن ما سفر می‌کند؟
- `elem4-science-11-bimohreha` — علوم چهارم ۱۱: بی‌مهره‌ها — جانورانی بدون ستون مهره‌ها
- `elem4-science-12-gounagouni-giyahan` — علوم چهارم ۱۲: گوناگونی گیاهان — گیاهان چقدر با هم فرق می‌کنند؟
- `elem4-science-13-zistgah` — علوم چهارم ۱۳: زیستگاه — خانه جانداران کجاست؟
- `elem4-social_studies-01-hamsaye-ma` — مطالعات چهارم ۱: همسایه ما — همسایه یعنی کی؟
- `elem4-social_studies-02-inja-mahalle-mast` — مطالعات چهارم ۲: اینجا محله ماست — محله ما چه جاهایی دارد؟
- `elem4-social_studies-03-kharid-foroush-mahalle` — مطالعات چهارم ۳: خرید و فروش در محله — چطور خوب خرید کنیم؟
- `elem4-social_studies-04-naghshe-mahalle` — مطالعات چهارم ۴: نقشه محله ما — محله را از بالا ببینیم
- `elem4-social_studies-05-zendegi-shahr-rousta` — مطالعات چهارم ۵: زندگی در شهر و روستا — شهر با روستا چه فرقی دارد؟
- `elem4-social_studies-06-jahat-joghrafiayi` — مطالعات چهارم ۶: جهت‌های جغرافیایی — شمال و جنوب و شرق و غرب کجا هستند؟

</details>

<details><summary><code>ElementaryE32Completion1406.kt</code> — 10</summary>

- `elem4-social_studies-07-joghrafidan-mohit` — مطالعات اجتماعی چهارم ۷: جغرافی‌دانان چگونه محیط‌های زندگی را مطالعه می‌کنند؟
- `elem4-social_studies-08-nakhostin-roustaha` — مطالعات اجتماعی چهارم ۸: نخستین روستاها چگونه به وجود آمدند؟
- `elem4-social_studies-09-nakhostin-shahrha` — مطالعات اجتماعی چهارم ۹: نخستین شهرها چگونه به وجود آمدند؟
- `elem4-social_studies-10-movarekhan-gozashte` — مطالعات اجتماعی چهارم ۱۰: مورخان چگونه گذشته را مطالعه می‌کنند؟
- `elem4-social_studies-11-hamedan-bastani` — مطالعات اجتماعی چهارم ۱۱: سفری به شهر باستانی همدان
- `elem4-social_studies-12-takht-jamshid-1` — مطالعات اجتماعی چهارم ۱۲: سفری به تخت جمشید (۱)
- `elem4-social_studies-13-takht-jamshid-2` — مطالعات اجتماعی چهارم ۱۳: سفری به تخت جمشید (۲)
- `elem4-social_studies-14-kermanshah-bastani` — مطالعات اجتماعی چهارم ۱۴: سفری به شهر باستانی کرمانشاه
- `elem4-social_studies-15-kouh-dasht` — مطالعات اجتماعی چهارم ۱۵: کوه‌ها و دشت‌های زیبا
- `elem4-social_studies-16-ab-hava` — مطالعات اجتماعی چهارم ۱۶: آب و هوا

</details>

<details><summary><code>ElementaryE33Completion1406.kt</code> — 10</summary>

- `elem4-hedyeh-01-danei-nemikhast` — هدیه چهارم ۱: دانه‌ای که نمی‌خواست بروید!
- `elem4-hedyeh-02-koudaki-bar-ab` — هدیه چهارم ۲: کودکی بر آب
- `elem4-hedyeh-03-ma-be-masjed-miravim` — هدیه چهارم ۳: ما به مسجد می‌رویم
- `elem4-hedyeh-04-yek-namaz-dah-rokou` — هدیه چهارم ۴: یک نماز و ده رکوع!
- `elem4-social_studies-17-navahi-ab-havayi` — مطالعات چهارم ۱۷: نواحی آب و هوایی ایران — چهار آب و هوای گوناگون
- `elem4-social_studies-18-poushesh-giyahi-janvari` — مطالعات چهارم ۱۸: پوشش گیاهی و زندگی جانوری در ایران
- `elem4-social_studies-19-mohit-zist-moraghebat` — مطالعات چهارم ۱۹: از محیط زیست مراقبت کنیم
- `elem4-social_studies-20-neshanehaye-melli` — مطالعات چهارم ۲۰: نشانه‌های ملی ما
- `elem4-social_studies-21-taghvim` — مطالعات چهارم ۲۱: تقویم
- `elem4-social_studies-22-rouzhaye-mohem` — مطالعات چهارم ۲۲: روزهای مهم

</details>

<details><summary><code>ElementaryE34Completion1406.kt</code> — 10</summary>

- `elem4-hedyeh-05-sokhani-se-bar` — هدیه چهارم ۵: سخنی که سه بار تکرار شد! — همسایه را آزار ندهیم
- `elem4-hedyeh-06-haram-dou-gonbad` — هدیه چهارم ۶: حرمی با دو گنبد — امام موسی کاظم و امام جواد
- `elem4-hedyeh-07-namaz-kouhestan` — هدیه چهارم ۷: نماز در کوهستان — تیمم یعنی چی؟
- `elem4-hedyeh-08-didar-doust` — هدیه چهارم ۸: دیدار دوست — دعبل و امام رضا
- `elem4-hedyeh-09-koudak-shoja` — هدیه چهارم ۹: کودک شجاع — امام جواد در برابر مأمون
- `elem4-hedyeh-10-roshantarin-shab` — هدیه چهارم ۱۰: روشن‌ترین شب — بعثت پیامبر
- `elem4-hedyeh-11-lesson-11` — هدیه چهارم ۱۱: دو دوست — ابوذر و پیامبر (ص)
- `elem4-hedyeh-12-rouzi-baraye-bacheha` — هدیه چهارم ۱۲: روزی برای تمام بچه‌ها — انتظار مهدی موعود
- `elem4-hedyeh-13-khale-narges` — هدیه چهارم ۱۳: خاله نرگس — صله رحم یعنی چی؟
- `elem4-hedyeh-14-avalin-banou-mosalman` — هدیه چهارم ۱۴: اولین بانوی مسلمان — حضرت خدیجه

</details>

<details><summary><code>ElementaryE35Completion1406.kt</code> — 10</summary>

- `elem4-hedyeh-15-yek-majeraye-ziba` — هدیه چهارم ۱۵: یک ماجرای زیبا — نیکی به دیگران
- `elem4-hedyeh-16-asb-talaee` — هدیه چهارم ۱۶: اسب طلایی — امانت‌داری
- `elem4-hedyeh-17-aghaye-bahari` — هدیه چهارم ۱۷: آقای بهاری، خانم بهاری — احترام به معلم
- `elem4-hedyeh-18-cheshman-hamishe-baz` — هدیه چهارم ۱۸: چشمان همیشه باز — خدا همه‌جا ما را می‌بیند
- `elem4-hedyeh-19-khodajoun-mamnounam` — هدیه چهارم ۱۹: خداجون از تو ممنونم — شکر نعمت‌ها
- `elem4-quran-01-yadavari-naba` — قرآن چهارم ۱: یادآوری قواعد و سوره نبأ
- `elem4-quran-02-taghabon-naba` — قرآن چهارم ۲: سوره تغابن و سوره نبأ
- `elem4-quran-03-ale-emran-abas` — قرآن چهارم ۳: سوره آل عمران و سوره عبس
- `elem4-quran-04-fosselat-abas` — قرآن چهارم ۴: سوره فصلت و سوره عبس
- `elem4-quran-05-ale-emran-takvir` — قرآن چهارم ۵: سوره آل عمران و سوره تکویر

</details>

<details><summary><code>ElementaryE36Completion1406.kt</code> — 10</summary>

- `elem4-quran-06` — قرآن چهارم ۶: سوره اسراء و تکویر — علامت مد
- `elem4-quran-07` — قرآن چهارم ۷: سوره نحل و سوره محمد
- `elem4-quran-08` — قرآن چهارم ۸: داستان حضرت زکریا و مریم
- `elem4-quran-09` — قرآن چهارم ۹: انفاق در راه خدا و راست‌گویی
- `elem4-quran-10` — قرآن چهارم ۱۰: پایداری در راه خدا
- `elem4-quran-11` — قرآن چهارم ۱۱: سوره ملک — وقف بر ی
- `elem4-quran-12` — قرآن چهارم ۱۲: داستان حضرت زکریا و یحیی
- `elem4-quran-13` — قرآن چهارم ۱۳: سوره نمل — خدای یاری‌رسان
- `elem4-quran-14` — قرآن چهارم ۱۴: احترام و درود بر پیامبر
- `elem4-quran-15-quran-dar-tabestan` — قرآن چهارم — درس آخر: قرآن در تابستان

</details>

<details><summary><code>ElementaryE37Completion1406.kt</code> — 10</summary>

- `elem5-farsi-01-tamashakhaneh` — فارسی پنجم ۱: تماشاخانه — طبیعت، تماشاخانه خداست
- `elem5-farsi-02-fazl-khoda` — فارسی پنجم ۲: فضل خدا — نعمت‌های خدا را نمی‌توان شمرد
- `elem5-farsi-03-razi-bimarestan` — فارسی پنجم ۳: رازی و ساخت بیمارستان — دانشمند چطور جای بیمارستان را پیدا کرد؟
- `elem5-farsi-04-bazargan-pesaran` — فارسی پنجم ۴: بازرگان و پسران — گنج واقعی چیست؟
- `elem5-farsi-05-chenar-kadoban` — فارسی پنجم ۵: چنار و کدوبن — رشد سریع و بی‌ریشه ماندگار نیست
- `elem5-farsi-06-sorud-melli` — فارسی پنجم ۶: سرود ملی — معنی سرود ملی ایران
- `elem5-farsi-07-dars-azad-farhang-bumi` — فارسی پنجم ۷: درس آزاد، فرهنگ بومی ۱ — چطور یک متن آزاد را بخوانیم و بفهمیم؟
- `elem5-farsi-08-defa-az-mihan` — فارسی پنجم ۸: دفاع از میهن — وطن یعنی چی و چرا از آن دفاع می‌کنیم؟
- `elem5-farsi-09-namavaran-dirouz-emrouz-farda` — فارسی پنجم ۹: نام‌آوران دیروز، امروز، فردا — نام‌آور شدن یعنی چی؟
- `elem5-farsi-10-nam-niku` — فارسی پنجم ۱۰: نام نیکو — نام نیک با کار نیک ساخته می‌شود

</details>

<details><summary><code>ElementaryE38Completion1406.kt</code> — 10</summary>

- `elem5-farsi-11-naghshe-kheradmandan` — فارسی پنجم ۱۱: نقش خردمندان — قلم از شمشیر کارسازتر است
- `elem5-farsi-12-darse-azad-farhange-bumi-2` — فارسی پنجم ۱۲: درس آزاد، فرهنگ بومی ۲ — روش خواندن متن آزاد
- `elem5-farsi-13-roozi-ke-baran-mibarid` — فارسی پنجم ۱۳: روزی که باران می‌بارید — زیبایی با یاد معنوی کامل می‌شود
- `elem5-farsi-14-shojaat` — فارسی پنجم ۱۴: شجاعت — نترسیدن نیست؛ ایستادگی با تدبیر است
- `elem5-farsi-15-kajestan` — فارسی پنجم ۱۵: کاجستان — همدلی، ده را به کاجستان تبدیل کرد
- `elem5-farsi-16-vaghti-booali-koodak-bood` — فارسی پنجم ۱۶: وقتی بوعلی، کودک بود — کنجکاوی و پشتکار، راه دانایی است
- `elem5-farsi-17-kar-va-talash` — فارسی پنجم ۱۷: کار و تلاش — مورچه با پای ملخ، بار گران می‌کشد
- `elem5-negaresh-01-tamashakhaneh` — نگارش پنجم ۱: تماشاخانه — تصویرنویسی؛ از روی تصویر، دو بند بنویس
- `elem5-negaresh-02-fazle-khoda` — نگارش پنجم ۲: فضل خدا — درباره یک نعمت بنویس و دلیل بیاور
- `elem5-negaresh-03-razi-va-sakhte-bimarestan` — نگارش پنجم ۳: رازی و ساخت بیمارستان — شرح حال بنویس؛ با ترتیب زمانی

</details>

<details><summary><code>ElementaryE39Completion1406.kt</code> — 10</summary>

- `elem5-negaresh-04-bazargan` — نگارش پنجم ۴: بازرگان و پسران — نوشتن با نشانه‌های ربط
- `elem5-negaresh-05-chenar` — نگارش پنجم ۵: چنار و کدوبن — نوشتن مقایسه و تفاوت‌ها
- `elem5-negaresh-06-sorud` — نگارش پنجم ۶: سرود ملی — نوشتن درباره احساس و میهن
- `elem5-negaresh-07-azad1` — نگارش پنجم ۷: درس آزاد، فرهنگ بومی ۱ — نوشتن درباره آداب و رسوم خودمان
- `elem5-negaresh-08-defa` — نگارش پنجم ۸: دفاع از میهن — نوشتن با شروع و پایان درست
- `elem5-negaresh-09-namavaran` — نگارش پنجم ۹: نام‌آوران دیروز، امروز، فردا — شرح حال‌نویسی
- `elem5-negaresh-10-namniko` — نگارش پنجم ۱۰: نام نیکو — نوشتن درباره معنای نام‌ها
- `elem5-negaresh-11-kheradmandan` — نگارش پنجم ۱۱: نقش خردمندان — نوشتن با دلیل و مثال
- `elem5-negaresh-12-azad2` — نگارش پنجم ۱۲: درس آزاد، فرهنگ بومی ۲ — نوشتن درباره یک آدم یا یک جای محلی
- `elem5-negaresh-13-baran` — نگارش پنجم ۱۳: روزی که باران می‌بارید — توصیف یک روز بارانی

</details>

<details><summary><code>ElementaryE3Completion1406.kt</code> — 9</summary>

- `elem1-farsi-21-neshane-19` — فارسی اول ۱۹: حلزون — نشانه ح
- `elem1-farsi-22-neshane-20` — فارسی اول ۲۰: رضا و خاطرات انقلاب — نشانه ض و ط
- `elem1-farsi-23-neshane-21` — فارسی اول ۲۱: لاک‌پشت و مرغابی‌ها — نشانه غ
- `elem1-farsi-24-neshane-22` — فارسی اول ۲۲: پیامبر مهربان — نشانه ظ
- `elem1-farsi-25-ravan-khani` — فارسی اول ۲۵: روان‌خوانی — متن را روان و با معنا بخوانیم
- `elem1-math-01-ch1-numbers` — ریاضی اول فصل ۱: آشنایی با اعداد
- `elem1-math-02-ch2-patterns` — ریاضی اول فصل ۲: الگوها
- `elem1-math-03-ch3-add-subtract` — ریاضی اول فصل ۳: جمع و تفریق
- `elem1-math-04-ch4-measurement` — ریاضی اول فصل ۴: اندازه‌گیری

</details>

<details><summary><code>ElementaryE40Completion1406.kt</code> — 10</summary>

- `elem5-math-01-adadnavisi-olgouha` — ریاضی پنجم فصل ۱: عددنویسی و الگوها
- `elem5-math-02-kasr` — ریاضی پنجم فصل ۲: کسر
- `elem5-math-03-nesbat-tanasob-darsad` — ریاضی پنجم فصل ۳: نسبت، تناسب و درصد
- `elem5-math-04-tagharon-chandzaleiha` — ریاضی پنجم فصل ۴: تقارن و چندضلعی‌ها
- `elem5-math-05-aadad-ashari` — ریاضی پنجم فصل ۵: اعداد اعشاری
- `elem5-math-06-andazegiri` — ریاضی پنجم فصل ۶: اندازه‌گیری
- `elem5-negaresh-14-shojaat` — نگارش پنجم ۱۴: شجاعت — نوشتن درباره شجاعت
- `elem5-negaresh-15-kajestan` — نگارش پنجم ۱۵: کاجستان — نوشتن توصیفی از طبیعت
- `elem5-negaresh-16-bouali-koudak` — نگارش پنجم ۱۶: وقتی بوعلی، کودک بود — نوشتن روایت و زندگی‌نامه کوتاه
- `elem5-negaresh-17-kar-talaash` — نگارش پنجم ۱۷: کار و تلاش — نوشتن درباره کار و تلاش

</details>

<details><summary><code>ElementaryE41Completion1406.kt</code> — 10</summary>

- `elem5-math-07-amar-va-ehtemal` — ریاضی پنجم، فصل ۷: آمار و احتمال
- `elem5-science-01-zang-olum` — علوم پنجم، درس ۱: زنگ علوم
- `elem5-science-02-madeh-taghieer-mikonad` — علوم پنجم، درس ۲: ماده تغییر می‌کند
- `elem5-science-03-rangin-kaman` — علوم پنجم، درس ۳: رنگین‌کمان
- `elem5-science-04-bargi-az-tarikh-zamin` — علوم پنجم، درس ۴: برگی از تاریخ زمین
- `elem5-science-05-harekat-badan` — علوم پنجم، درس ۵: حرکت بدن
- `elem5-science-06-che-khabar-1` — علوم پنجم، درس ۶: چه خبر؟ (۱)
- `elem5-science-07-che-khabar-2` — علوم پنجم، درس ۷: چه خبر؟ (۲)
- `elem5-science-08-karha-asan-mishavad-1` — علوم پنجم، درس ۸: کارها آسان می‌شود (۱)
- `elem5-science-09-karha-asan-mishavad-2` — علوم پنجم، درس ۹: کارها آسان می‌شود (۲)

</details>

<details><summary><code>ElementaryE42Completion1406.kt</code> — 10</summary>

- `elem5-science-10-khak-ba-arzesh` — علوم پنجم ۱۰: خاک با ارزش — خاک چیست و چرا باارزش است؟
- `elem5-science-11-bekarid-va-bokhorid` — علوم پنجم ۱۱: بکارید و بخورید — گیاهان چه چیزهایی لازم دارند؟
- `elem5-science-12-az-rishe-ta-barg` — علوم پنجم ۱۲: از ریشه تا برگ — هر بخش گیاه چه کاری می‌کند؟
- `elem5-social-01-ertebat-ba-digaran` — مطالعات اجتماعی پنجم ۱: من با دیگران ارتباط برقرار می‌کنم
- `elem5-social-02-ehsasat-ma` — مطالعات اجتماعی پنجم ۲: احساسات ما
- `elem5-social-03-hamdeli-ba-digaran` — مطالعات اجتماعی پنجم ۳: همدلی با دیگران
- `elem5-social-04-ozv-goruh` — مطالعات اجتماعی پنجم ۴: من عضو گروه هستم
- `elem5-social-05-jamiat-iran` — مطالعات اجتماعی پنجم ۵: جمعیت ایران
- `elem5-social-06-manabe-ab-iran` — مطالعات اجتماعی پنجم ۶: منابع آب ایران
- `elem5-social-07-navahi-sanati-iran` — مطالعات اجتماعی پنجم ۷: نواحی صنعتی مهم ایران

</details>

<details><summary><code>ElementaryE43Completion1406.kt</code> — 10</summary>

- `elem5-social-08-rahha-va-hamlonaghl-1` — مطالعات اجتماعی پنجم ۸: راه‌ها و حمل و نقل (۱) — از صفر
- `elem5-social-09-rahha-va-hamlonaghl-2` — مطالعات اجتماعی پنجم ۹: راه‌ها و حمل و نقل (۲) — از صفر
- `elem5-social-10-keshvar-ma-chegone-edare-mishavad` — مطالعات اجتماعی پنجم ۱۰: کشور ما چگونه اداره می‌شود؟ — از صفر
- `elem5-social-11-keshvarhaye-hamsaye-1` — مطالعات اجتماعی پنجم ۱۱: کشورهای همسایه (۱) — از صفر
- `elem5-social-12-keshvarhaye-hamsaye-2` — مطالعات اجتماعی پنجم ۱۲: کشورهای همسایه (۲) — از صفر
- `elem5-social-13-harekathaye-zamin` — مطالعات اجتماعی پنجم ۱۳: حرکت‌های زمین — از صفر
- `elem5-social-14-zendegi-dar-navahi-mokhtalef-jahan` — مطالعات اجتماعی پنجم ۱۴: زندگی در نواحی مختلف جهان — از صفر
- `elem5-social-15-bazgasht-az-safar-hajj` — مطالعات اجتماعی پنجم ۱۵: بازگشت از سفر حج — از صفر
- `elem5-social-16-madine-shahr-payambar` — مطالعات اجتماعی پنجم ۱۶: مدینه، شهر پیامبر (ص) — از صفر
- `elem5-social-17-safar-be-karbala-1` — مطالعات اجتماعی پنجم ۱۷: سفر به کربلا (۱) — از صفر

</details>

<details><summary><code>ElementaryE44Completion1406.kt</code> — 10</summary>

- `elem5-hedyeh-01-daste-gol-aseman` — هدیه‌های آسمانی پنجم ۱: دسته گلی از آسمان
- `elem5-hedyeh-02-tanha-ou` — هدیه‌های آسمانی پنجم ۲: تنها او
- `elem5-hedyeh-03-banou-sore` — هدیه‌های آسمانی پنجم ۳: بانویی که یک سوره به نام اوست
- `elem5-hedyeh-04-az-nozad-beporsid` — هدیه‌های آسمانی پنجم ۴: از نوزاد بپرسید!
- `elem5-hedyeh-05-gol-sad-barg` — هدیه‌های آسمانی پنجم ۵: گل صد برگ
- `elem5-social-18-safar-karbala-2` — مطالعات اجتماعی پنجم ۱۸: سفر به کربلا (۲) — زیارت حرم امام حسین
- `elem5-social-19-hokoomat-iranian` — مطالعات اجتماعی پنجم ۱۹: ایرانیان مسلمان حکومت تشکیل می‌دهند
- `elem5-social-20-vaziran-kardan` — مطالعات اجتماعی پنجم ۲۰: وزیران کاردان، شهرهای آباد
- `elem5-social-21-keshvargoshayan` — مطالعات اجتماعی پنجم ۲۱: کشورگشایان بی‌رحم
- `elem5-social-22-bazsazi` — مطالعات اجتماعی پنجم ۲۲: بازسازی ویرانه‌ها

</details>

<details><summary><code>ElementaryE45Completion1406.kt</code> — 10</summary>

- `elem5-hedyeh-06-mal-mardom` — هدیه پنجم ۶: مال مردم — مال دیگران را بدون اجازه برنداریم
- `elem5-hedyeh-07-ranginkaman-jome` — هدیه پنجم ۷: رنگین‌کمان جمعه — روز جمعه، روز شادی و نماز جمعه
- `elem5-hedyeh-08-do-name` — هدیه پنجم ۸: دو نامه — مراقب زبانت باش
- `elem5-hedyeh-09-yek-jahan-jashn` — هدیه پنجم ۹: یک جهان جشن! — روز غدیر خم
- `elem5-hedyeh-10-dar-sahel-dajle` — هدیه پنجم ۱۰: در ساحل دجله — امام هادی، امام دهم
- `elem5-hedyeh-11-sarv-sarboland-samara` — هدیه پنجم ۱۱: سروِ سربلند سامرا — امام حسن عسکری، امام یازدهم
- `elem5-hedyeh-12-khorshid-posht-abr` — هدیه پنجم ۱۲: خورشید پشت ابر — امام مهدی و غیبت
- `elem5-hedyeh-13-koochakha-ye-bozorg` — هدیه پنجم ۱۳: کوچک‌های بزرگ! — پرهیز از اسراف
- `elem5-hedyeh-14-namayesh-vaghei` — هدیه پنجم ۱۴: نمایش واقعی — قهرمان واقعی کیست؟
- `elem5-hedyeh-15-in-dastan-ra-do-bar-bayad-khand` — هدیه پنجم ۱۵: این داستان را دو بار باید خواند — مردم آریاشهر

</details>

<details><summary><code>ElementaryE46Completion1406.kt</code> — 10</summary>

- `elem5-hedyeh-16-rooznamehaye-divari` — هدیه‌های پنجم ۱۶: روزنامه‌های دیواری — کارنامه زندگی ما
- `elem5-hedyeh-17-inha-va-anha` — هدیه‌های پنجم ۱۷: اینها و آنها — دو گروه در روز قیامت
- `elem5-quran-01-yadavari` — قرآن پنجم ۱: یادآوری — نماز در قرآن
- `elem5-quran-02-loghman-16-19` — قرآن پنجم ۲: لقمان ۱۶ تا ۱۹ — سفارش‌های لقمان به پسرش
- `elem5-quran-03-araf-142-143` — قرآن پنجم ۳: اعراف ۱۴۲ و ۱۴۳ — موسی و دیدار با خدا
- `elem5-quran-04-baqareh-285-286` — قرآن پنجم ۴: بقره ۲۸۵ و ۲۸۶ — خدا هیچ‌کس را بیش از توانش تکلیف نمی‌کند
- `elem5-quran-05-esra-34-38` — قرآن پنجم ۵: اسراء ۳۴ تا ۳۸ — به عهد خود وفا کن
- `elem5-quran-06-yusuf-1-5` — قرآن پنجم ۶: یوسف ۱ تا ۵ — خواب یوسف
- `elem5-quran-07-baqareh-259` — قرآن پنجم ۷: بقره ۲۵۹ — خواب صد ساله
- `elem5-quran-08-ebrahim-24-27` — قرآن پنجم ۸: ابراهیم ۲۴ تا ۲۷ — سخن پاک مثل درخت پاک است

</details>

<details><summary><code>ElementaryE47Completion1406.kt</code> — 4</summary>

- `elem5-quran-09-nahal-90-92` — قرآن پنجم ۹: سوره نحل، آیه‌های ۹۰ تا ۹۲ — عدالت، نیکی و وفای به عهد
- `elem5-quran-10-hajr-1-9` — قرآن پنجم ۱۰: سوره حجر، آیه‌های ۱ تا ۹ — قرآن روشنگر و نگهبانی خدا از قرآن
- `elem5-quran-11-zomar-73-75` — قرآن پنجم ۱۱: سوره زمر، آیه‌های ۷۳ تا ۷۵ — ورود پرهیزکاران به بهشت
- `elem5-quran-12-forqan-63-67` — قرآن پنجم ۱۲: سوره فرقان، آیه‌های ۶۳ تا ۶۷ — بندگان خدای بخشنده

</details>

<details><summary><code>ElementaryE48Completion1406.kt</code> — 10</summary>

- `elem6-farsi-01-marifat-afaridgar` — فارسی ششم ۱: معرفت آفریدگار — خدا را از روی آفریده‌هایش بشناس
- `elem6-farsi-02-panjerehaye-shenakht` — فارسی ششم ۲: پنجره‌های شناخت — پنج پنجره برای دیدن آفرینش
- `elem6-farsi-03-houshyari` — فارسی ششم ۳: هوشیاری — اول فکر کن، بعد عمل کن
- `elem6-farsi-04-dastan-man-va-shoma` — فارسی ششم ۴: داستان من و شما — زبان فارسی، موجودی زنده
- `elem6-farsi-05-haft-khan-rostam` — فارسی ششم ۵: هفت خان رستم — هفت مرحله سخت تا پیروزی
- `elem6-farsi-06-ey-vatan` — فارسی ششم ۶: ای وطن — سرودی برای ایران
- `elem6-farsi-07-dars-azad-1` — فارسی ششم ۷: درس آزاد، فرهنگ بومی ۱ — خودت متن انتخاب کن و بخوان
- `elem6-farsi-08-daryagholi` — فارسی ششم ۸: دریاقلی — یک دوچرخه، یک شهر
- `elem6-farsi-09-ranjhaei-keshideam` — فارسی ششم ۹: رنج‌هایی کشیده‌ام که مپرس — زندگی دهخدا
- `elem6-farsi-10-attar-va-jalaleddin` — فارسی ششم ۱۰: عطار و جلال‌الدین محمد — دیداری که آینده را خبر داد

</details>

<details><summary><code>ElementaryE49Completion1406.kt</code> — 10</summary>

- `elem6-farsi-11-shohada-khorshidand` — فارسی ششم ۱۱: شهدا خورشیدند — شعر کلاس انشا
- `elem6-farsi-12-dousti-va-mashverat` — فارسی ششم ۱۲: دوستی و مشاوره — دو متن کهن درباره دوست و مشورت
- `elem6-farsi-13-dars-azad-2` — فارسی ششم ۱۳: درس آزاد، فرهنگ بومی ۲ — روش خواندن و فهم متن آزاد
- `elem6-farsi-14-raz-zendegi` — فارسی ششم ۱۴: راز زندگی — مناظره گل و غنچه
- `elem6-farsi-15-miveh-honar` — فارسی ششم ۱۵: میوه هنر — مناظره سپیدار و تبر
- `elem6-farsi-16-adab-motalee` — فارسی ششم ۱۶: آداب مطالعه — فایده قصه خواندن و آداب آن
- `elem6-farsi-17-setareh-roshan` — فارسی ششم ۱۷: ستاره روشن — وصیت بزرگمهر حکیم
- `elem6-negaresh-01-marifat-afaridgar` — نگارش ششم ۱: معرفت آفریدگار — نوشتن درباره بهار و آفرینش
- `elem6-negaresh-02-panjerehaye-shenakht` — نگارش ششم ۲: پنجره‌های شناخت — توصیف با پنج حس
- `elem6-negaresh-03-houshyari` — نگارش ششم ۳: هوشیاری — داستان‌گویی، گفت‌وگو و زندگی‌نامه

</details>

<details><summary><code>ElementaryE4Completion1406.kt</code> — 10</summary>

- `elem1-math-05-ch5-geometry` — ریاضی اول ۵: فصل ۵ — هندسه؛ شکل‌ها دور و بر ما
- `elem1-math-06-ch6-numbers-20` — ریاضی اول ۶: فصل ۶ — اعداد تا ۲۰؛ یک دسته ده‌تایی و چند تا یکی
- `elem1-math-07-ch7-add-subtract-20` — ریاضی اول ۷: فصل ۷ — جمع و تفریق تا ۲۰
- `elem1-math-08-ch8-problem-solving` — ریاضی اول ۸: فصل ۸ — حل مسئله؛ قصه را بفهم، شکل بکش، حل کن
- `elem1-math-09-ch9-geometry-2` — ریاضی اول ۹: فصل ۹ — هندسه؛ تقارن و ساختن شکل
- `elem1-math-10-ch10-numbers-100` — ریاضی اول ۱۰: فصل ۱۰ — اعداد تا ۱۰۰؛ ده‌تایی‌ها
- `elem1-math-11-ch11-add-subtract-100` — ریاضی اول ۱۱: فصل ۱۱ — جمع و تفریق تا ۱۰۰
- `elem1-science-01-zang-olum` — علوم اول ۱: درس ۱ — زنگ علوم؛ نگاه کن و بپرس
- `elem1-science-02-salam-be-man` — علوم اول ۲: درس ۲ — سلام به من نگاه کن؛ بدن من و پنج حس
- `elem1-science-03-salem-bash` — علوم اول ۳: درس ۳ — سالم باش شاداب باش؛ غذای مفید و بدن سالم

</details>

<details><summary><code>ElementaryE50Completion1406.kt</code> — 10</summary>

- `elem6-negaresh-04-dastan-man-va-shoma` — نگارش ششم درس ۴: داستان من و شما — از زبان فارسی بنویس
- `elem6-negaresh-05-haft-khan-rostam` — نگارش ششم درس ۵: هفت خان رستم — داستان حماسی با هفت مرحله بنویس
- `elem6-negaresh-06-ey-vatan` — نگارش ششم درس ۶: ای وطن — درباره وطن با احساس بنویس
- `elem6-negaresh-07-dars-azad-1` — نگارش ششم درس ۷: درس آزاد، فرهنگ بومی ۱ — درباره فرهنگ محل خودمان بنویس
- `elem6-negaresh-08-daryagholi` — نگارش ششم درس ۸: دریاقلی — روایت یک فداکاری واقعی بنویس
- `elem6-negaresh-09-ranjhaei-keshideam` — نگارش ششم درس ۹: رنج‌هایی کشیده‌ام که مپرس — درباره دهخدا و تلاش برای زبان فارسی بنویس
- `elem6-negaresh-10-attar-va-jalaleddin` — نگارش ششم درس ۱۰: عطار و جلال‌الدین محمد — درباره دو بزرگ و حکایت درخت علم بنویس
- `elem6-negaresh-11-shohada-khorshidand` — نگارش ششم درس ۱۱: شهدا خورشیدند — با تشبیه بنویس
- `elem6-negaresh-12-dousti-va-mashverat` — نگارش ششم درس ۱۲: دوستی و مشاوره — از دو متن کهن بنویس
- `elem6-negaresh-13-dars-azad-2` — نگارش ششم درس ۱۳: درس آزاد، فرهنگ بومی ۲ — گام دوم نوشتن درباره فرهنگ محل خودمان

</details>

<details><summary><code>ElementaryE51Completion1406.kt</code> — 10</summary>

- `elem6-math-01-adad-va-olgou` — ریاضی ششم ۱: عدد و الگوهای عددی
- `elem6-math-02-kasr` — ریاضی ششم ۲: کسر — جمع و تفریق و ضرب و تقسیم
- `elem6-math-03-adad-ashari` — ریاضی ششم ۳: اعداد اعشاری — ضرب و تقسیم
- `elem6-math-04-tagharin-va-mokhtasat` — ریاضی ششم ۴: تقارن و مختصات
- `elem6-math-05-andazehgiri` — ریاضی ششم ۵: اندازه‌گیری — طول و سطح و حجم و مساحت دایره
- `elem6-math-06-tanasob-va-darsad` — ریاضی ششم ۶: تناسب و درصد
- `elem6-negaresh-14-raz-zendegi` — نگارش ششم ۱۴: راز زندگی — گفت‌وگوی غنچه و گل
- `elem6-negaresh-15-miveh-honar` — نگارش ششم ۱۵: میوه هنر — شعر پروین اعتصامی
- `elem6-negaresh-16-adab-motalee` — نگارش ششم ۱۶: آداب مطالعه — چطور درست بخوانیم و بشنویم؟
- `elem6-negaresh-17-setareh-roshan` — نگارش ششم ۱۷: ستاره روشن — سفارش‌های نیک

</details>

<details><summary><code>ElementaryE52Completion1406.kt</code> — 10</summary>

- `elem6-math-07-amar-va-ehtemal` — ریاضی ششم، فصل ۷: آمار و احتمال — داده، میانگین و شانس
- `elem6-science-01-zang-oloum` — علوم ششم، درس ۱: زنگ علوم — روش علمی از مشاهده تا نتیجه
- `elem6-science-02-sargozasht-daftar-man` — علوم ششم، درس ۲: سرگذشت دفتر من — از درخت تا کاغذ
- `elem6-science-03-karkhaneh-kaghazsazi` — علوم ششم، درس ۳: کارخانه کاغذسازی — آهن، اسید و فلزها
- `elem6-science-04-safar-be-amagh-zamin` — علوم ششم، درس ۴: سفر به اعماق زمین — لایه‌های زمین
- `elem6-science-05-zamin-pouya` — علوم ششم، درس ۵: زمین پویا — زمین‌لرزه و آتشفشان
- `elem6-science-06-varzesh-va-niro-1` — علوم ششم، درس ۶: ورزش و نیرو (۱) — نیرو چیست و چه می‌کند؟
- `elem6-science-07-varzesh-va-niro-2` — علوم ششم، درس ۷: ورزش و نیرو (۲) — گرانش، اصطکاک و انواع نیرو
- `elem6-science-08-tarrahi-konim-va-besazim` — علوم ششم، درس ۸: طراحی کنیم و بسازیم — خودروی خودت را بساز
- `elem6-science-09-safar-energy` — علوم ششم، درس ۹: سفر انرژی — انرژی از کجا می‌آید و به کجا می‌رود؟

</details>

<details><summary><code>ElementaryE53Completion1406.kt</code> — 10</summary>

- `elem6-science-10-kheili-kouchak-kheili-bozorg` — علوم ششم درس ۱۰: خیلی کوچک، خیلی بزرگ — سلول و میکروسکوپ
- `elem6-science-11-shegeftihaye-barg` — علوم ششم درس ۱۱: شگفتی‌های برگ — غذاسازی گیاه
- `elem6-science-12-jangal-baraye-kist` — علوم ششم درس ۱۲: جنگل برای کیست؟ — زیستگاه و پاسداری از طبیعت
- `elem6-science-13-salem-bemanim` — علوم ششم درس ۱۳: سالم بمانیم — میکروب و دفاع بدن
- `elem6-science-14-az-gozashteh-ta-ayandeh` — علوم ششم درس ۱۴: از گذشته تا آینده — وسایل ارتباطی
- `elem6-social_studies-01-dousti` — مطالعات اجتماعی ششم درس ۱: دوستی — دوست خوب کیست؟
- `elem6-social_studies-02-adab-dousti` — مطالعات اجتماعی ششم درس ۲: آداب دوستی — با دوست چطور رفتار کنیم؟
- `elem6-social_studies-03-tasmimgiri-chist` — مطالعات اجتماعی ششم درس ۳: تصمیم‌گیری چیست؟ — انتخاب میان راه‌ها
- `elem6-social_studies-04-chegouneh-tasmim-begirim` — مطالعات اجتماعی ششم درس ۴: چگونه تصمیم بگیریم؟ — مراحل تصمیم خوب
- `elem6-social_studies-05-avamel-keshavarzi` — مطالعات اجتماعی ششم درس ۵: عوامل مؤثر در کشاورزی — چه چیزی محصول را زیاد می‌کند؟

</details>

<details><summary><code>ElementaryE54Completion1406.kt</code> — 10</summary>

- `elem6-social_studies-06-mahsoolat-keshavarzi` — مطالعات ششم ۶: محصولات کشاورزی از تولید تا مصرف
- `elem6-social_studies-07-talay-siah` — مطالعات ششم ۷: طلای سیاه
- `elem6-social_studies-08-energy-behtar` — مطالعات ششم ۸: انرژی را بهتر مصرف کنیم
- `elem6-social_studies-09-pishraft-elmi-mosalamanan` — مطالعات ششم ۹: پیشرفت‌های علمی مسلمانان
- `elem6-social_studies-10-avamel-gostaresh-oloum` — مطالعات ششم ۱۰: چه عواملی موجب گسترش علوم و فنون در دوره اسلامی شد؟
- `elem6-social_studies-11-esfahan-nesf-jahan` — مطالعات ششم ۱۱: اصفهان؛ نصف جهان
- `elem6-social_studies-12-farhang-honar-safavieh` — مطالعات ششم ۱۲: چرا فرهنگ و هنر در دوره صفویه شکوفا شد؟
- `elem6-social_studies-13-barnameh-rouzaneh` — مطالعات ششم ۱۳: برنامه روزانه متعادل
- `elem6-social_studies-14-barnamehrizi-oghat-faraghat` — مطالعات ششم ۱۴: برنامه‌ریزی برای اوقات فراغت
- `elem6-social_studies-15-anva-lebas` — مطالعات ششم ۱۵: انواع لباس

</details>

<details><summary><code>ElementaryE55Completion1406.kt</code> — 10</summary>

- `elem6-hedyeh-01-yekta` — هدیه‌های آسمانی ششم ۱: یکتا — از صفر
- `elem6-social_studies-16-lebas-az-tolid-ta-masraf` — مطالعات اجتماعی ششم ۱۶: لباس از تولید تا مصرف — از صفر
- `elem6-social_studies-17-vizhegihaye-daryahaye-iran` — مطالعات اجتماعی ششم ۱۷: ویژگی‌های دریاهای ایران — از صفر
- `elem6-social_studies-18-darya-nemat-khodavandi` — مطالعات اجتماعی ششم ۱۸: دریا، نعمت خداوندی — از صفر
- `elem6-social_studies-19-hamsayegan-ma` — مطالعات اجتماعی ششم ۱۹: همسایگان ما — از صفر
- `elem6-social_studies-20-motalee-moredi` — مطالعات اجتماعی ششم ۲۰: مطالعه موردی — از صفر
- `elem6-social_studies-21-esteamar-chist` — مطالعات اجتماعی ششم ۲۱: استعمار چیست؟ — از صفر
- `elem6-social_studies-22-mobarezeh-mardom-ba-esteamar` — مطالعات اجتماعی ششم ۲۲: مبارزه مردم ایران با استعمار — از صفر
- `elem6-social_studies-23-khorramshahr-dar-chang-doshman` — مطالعات اجتماعی ششم ۲۳: خرمشهر در چنگال دشمن — از صفر
- `elem6-social_studies-24-khorramshahr-dar-daman-mihan` — مطالعات اجتماعی ششم ۲۴: خرمشهر در دامان میهن — از صفر

</details>

<details><summary><code>ElementaryE56Completion1406.kt</code> — 10</summary>

- `elem6-hedyeh-02-behtarin-rahnamayan` — هدیه ششم درس ۲: بهترین راهنمایان — پیامبران و امامان
- `elem6-hedyeh-03-sarvar-azadegan` — هدیه ششم درس ۳: سرور آزادگان — امام حسین و قیام عاشورا
- `elem6-hedyeh-04-bagh-serri` — هدیه ششم درس ۴: باغ سری — امر به معروف و نهی از منکر
- `elem6-hedyeh-05-shotarban-ba-iman` — هدیه ششم درس ۵: شتربان با ایمان — تولی و تبری
- `elem6-hedyeh-06-mesl-forat-va-karun` — هدیه ششم درس ۶: مثل فرات و کارون — پیاده‌روی اربعین
- `elem6-hedyeh-07-simaye-khouban` — هدیه ششم درس ۷: سیمای خوبان — اهل بیت، الگوی ما
- `elem6-hedyeh-08-dast-dar-dast-doust` — هدیه ششم درس ۸: دست در دست دوست — دیدار علامه حلی با امام زمان
- `elem6-hedyeh-09-douran-gheibat` — هدیه ششم درس ۹: دوران غیبت — امام مهدی و غیبت صغری و کبری
- `elem6-hedyeh-10-jahan-digar` — هدیه ششم درس ۱۰: جهان دیگر — معاد و زندگی پس از مرگ
- `elem6-hedyeh-11-adab-zendegi` — هدیه ششم درس ۱۱: آداب زندگی — آداب معاشرت و گفت‌وگو

</details>

<details><summary><code>ElementaryE57Completion1406.kt</code> — 10</summary>

- `elem6-hedyeh-12-danesh-amouz-nemouneh` — هدیه ششم درس ۱۲: زنگ میناب — از صفر
- `elem6-hedyeh-13-safarhaye-ba-barakat` — هدیه ششم درس ۱۳: سفرهای با برکت — از صفر
- `elem6-hedyeh-14-eid-mosalamanan` — هدیه ششم درس ۱۴: عید مسلمانان — از صفر
- `elem6-hedyeh-15-raz-movafaghiat` — هدیه ششم درس ۱۵: راز موفقیت — از صفر
- `elem6-hedyeh-16-hamaseh-afarinan-javdan` — هدیه ششم درس ۱۶: حماسه‌آفرینان جاودان — از صفر
- `elem6-hedyeh-17-ziyarat` — هدیه ششم درس ۱۷: زیارت — از صفر
- `elem6-quran-01-namaz-dar-quran` — قرآن ششم درس ۱: نماز در قرآن — از صفر
- `elem6-quran-02-sureh-fath` — قرآن ششم درس ۲: سوره فتح — از صفر
- `elem6-quran-03-sureh-hojorat-1` — قرآن ششم درس ۳: سوره حجرات ۱ — از صفر
- `elem6-quran-04-sureh-hojorat-2` — قرآن ششم درس ۴: سوره حجرات ۲ و سوره ق — از صفر

</details>

<details><summary><code>ElementaryE58Completion1406.kt</code> — 37</summary>

- `elem6-quran-05-sureh-qaf-zariyat-1` — قرآن ششم ۵: سوره ق ۳۶ تا ۴۵ و سوره ذاریات ۱ تا ۲۳ — گسترش آسمان
- `elem6-quran-06-sureh-zariyat-tour` — قرآن ششم ۶: سوره ذاریات ۴۷ تا ۶۰ و سوره طور ۱ تا ۲۱
- `elem6-quran-07-sureh-qamar-shaqq-al-qamar` — قرآن ششم ۷: سوره قمر ۱ تا ۳۲ — شق‌القمر و نظم در آفرینش
- `elem6-quran-08-sureh-rahman-mardan-parsi` — قرآن ششم ۸: سوره الرحمن ۱۷ تا ۶۵ — مردان پارسی
- `elem6-quran-09-sureh-vaqeah-ab-va-abadani` — قرآن ششم ۹: سوره واقعه ۱ تا ۲۶ و ۵۷ تا ۷۴ — آب و آبادانی
- `elem6-quran-10-sureh-hadid-tavallodi-dobareh` — قرآن ششم ۱۰: سوره حدید ۱ تا ۱۷ — تولدی دوباره
- `elem6-quran-11-sureh-hadid-mojadeleh-madar-felezat` — قرآن ششم ۱۱: سوره حدید ۲۵ تا ۲۹ و سوره مجادله ۱ تا ۵ — مادر فلزات
- `elem6-quran-12-sureh-mojadeleh-hezbollah-pirouz-ast` — قرآن ششم ۱۲: سوره مجادله ۱۱ تا ۲۲ — حزب‌الله پیروز است
- `elem6-quran-13-sureh-hashr-momtaheneh-khodaya-tasvirgar` — قرآن ششم ۱۳: سوره حشر ۱۸ تا ۲۴ و سوره ممتحنه ۱ تا ۴ — خدای تصویرگر
- `elem6-quran-14-sureh-saff-hame-tasbih-gouye-ou` — قرآن ششم ۱۴: سوره صف ۱ تا ۱۴ — همه تسبیح‌گوی او
- `elem6-quran-15-quran-dar-tabestan` — قرآن ششم ۱۵: قرآن در تابستان — سوره‌های جمعه تا قلم و آیه‌الکرسی
- `elem6-tafakkor-00-vajehaye-tasadifi` — تفکر و پژوهش ششم ۰: واژه‌های تصادفی — پیشگفتار کتاب
- `elem6-tafakkor-01-didani-haye-sarzamin-man` — تفکر و پژوهش ششم ۱: دیدنی‌های سرزمین من — فصل اول: انتخاب و تصمیم‌گیری
- `elem6-tafakkor-02-margir-va-azhdaha` — تفکر و پژوهش ششم ۲: مارگیر و اژدها — فصل اول: انتخاب و تصمیم‌گیری
- `elem6-tafakkor-03-booye-khosh-madine` — تفکر و پژوهش ششم ۳: بوی خوش مدینه — فصل اول: انتخاب و تصمیم‌گیری
- `elem6-tafakkor-04-aghakand` — تفکر و پژوهش ششم ۴: آقکند — فصل اول: انتخاب و تصمیم‌گیری
- `elem6-tafakkor-05-mah-boud-va-roubah` — تفکر و پژوهش ششم ۵: ماه بود و روباه! — فصل اول: انتخاب و تصمیم‌گیری
- `elem6-tafakkor-06-narenji-poosh-amanatdar` — تفکر و پژوهش ششم ۶: نارنجی‌پوش امانتدار — فصل اول: انتخاب و تصمیم‌گیری (انتخابی)
- `elem6-tafakkor-07-ravesh-gardavari-ettelaat` — تفکر و پژوهش ششم ۷: روش گردآوری اطلاعات — فصل دوم: پروژه پژوهشی
- `elem6-tafakkor-08-tarh-porsesh-pazhuheshi` — تفکر و پژوهش ششم ۸: طرح پرسش پژوهشی — فصل دوم: پروژه پژوهشی
- `elem6-tafakkor-09-mardom-pasandha` — تفکر و پژوهش ششم ۹: مردم‌پسندها — فصل دوم: پروژه پژوهشی
- `elem6-tafakkor-10-zir-zarreh-bin` — تفکر و پژوهش ششم ۱۰: زیر ذره‌بین — فصل دوم: پروژه پژوهشی (انتخابی)
- `elem6-tafakkor-11-az-koja-bedanam` — تفکر و پژوهش ششم ۱۱: از کجا بدانم؟ — فصل دوم: پروژه پژوهشی (انتخابی)
- `elem6-tafakkor-12-erae-ye-yafte-haye-pazhuheshi` — تفکر و پژوهش ششم ۱۲: ارائه یافته‌های پژوهشی — فصل دوم: پروژه پژوهشی
- `elem6-tafakkor-13-lili-hozak` — تفکر و پژوهش ششم ۱۳: لی‌لی حوضک — فصل سوم: نظام‌مندی
- `elem6-tafakkor-14-akhar-khat` — تفکر و پژوهش ششم ۱۴: آخر خط — فصل سوم: نظام‌مندی
- `elem6-tafakkor-15-ma-koja-hastim` — تفکر و پژوهش ششم ۱۵: ما کجا هستیم؟ — فصل سوم: نظام‌مندی
- `elem6-tafakkor-16-yek-ettefagh-ajib` — تفکر و پژوهش ششم ۱۶: یک اتفاق عجیب — فصل سوم: نظام‌مندی (انتخابی)
- `elem6-tafakkor-17-peyvastegi` — تفکر و پژوهش ششم ۱۷: پیوستگی — فصل سوم: نظام‌مندی (انتخابی)
- `elem6-tafakkor-18-palangha-va-gavaznha` — تفکر و پژوهش ششم ۱۸: پلنگ‌ها و گوزن‌ها — فصل سوم: نظام‌مندی (انتخابی)
- `elem6-tafakkor-19-tappe-ye-kochak` — تفکر و پژوهش ششم ۱۹: تپه کوچک — فصل چهارم: هویت و ارزش
- `elem6-tafakkor-20-meymun-haye-geran-baha` — تفکر و پژوهش ششم ۲۰: میمون‌های گران‌بها — فصل چهارم: هویت و ارزش
- `elem6-tafakkor-21-shekli-digar` — تفکر و پژوهش ششم ۲۱: شکلی دیگر — فصل چهارم: هویت و ارزش
- `elem6-tafakkor-22-khersi-ke-mikhast-khers-baghi-bemanad` — تفکر و پژوهش ششم ۲۲: خرسی که می‌خواست خرس باقی بماند — فصل چهارم: هویت و ارزش (انتخابی)
- `elem6-tafakkor-23-parvaz-kon-parvaz` — تفکر و پژوهش ششم ۲۳: پرواز کن! پرواز! — فصل چهارم: هویت و ارزش (انتخابی)
- `elem6-tafakkor-24-man-aghebat-az-in-pol-khaham-gozasht` — تفکر و پژوهش ششم ۲۴: من عاقبت از این پل خواهم گذشت — فصل چهارم: هویت و ارزش (انتخابی)
- `elem6-tafakkor-25-kimiyagar` — تفکر و پژوهش ششم ۲۵: کیمیاگر — فصل چهارم: هویت و ارزش (انتخابی)

</details>

<details><summary><code>ElementaryE5Completion1406.kt</code> — 10</summary>

- `elem1-science-04-donyay-janevaran` — علوم اول ۴: دنیای جانوران — از صفر
- `elem1-science-05-donyay-giyahan` — علوم اول ۵: دنیای گیاهان — از صفر
- `elem1-science-06-zamin-khane-por-ab` — علوم اول ۶: زمین خانه پر آب ما — از صفر
- `elem1-science-07-zamin-khane-sangi` — علوم اول ۷: زمین خانه سنگی ما — از صفر
- `elem1-science-08-che-mikhaham-besazam` — علوم اول ۸: چه می‌خواهم بسازم — از صفر
- `elem1-science-09-zamin-khane-khaki` — علوم اول ۹: زمین خانه خاکی ما — از صفر
- `elem1-science-10-hava` — علوم اول ۱۰: در اطراف ما هوا وجود دارد — از صفر
- `elem1-science-11-donyay-sard-garm` — علوم اول ۱۱: دنیای سرد و گرم — از صفر
- `elem1-science-12-az-khane-ta-madrese` — علوم اول ۱۲: از خانه تا مدرسه — از صفر
- `elem1-science-13-ahanroba` — علوم اول ۱۳: آهن‌ربای من — از صفر

</details>

<details><summary><code>ElementaryE6Completion1406.kt</code> — 9</summary>

- `elem1-quran-01-be-nam-khoda` — قرآن اول ۱: به نام خدا، بسم الله (سوره توحید) — از صفر
- `elem1-quran-02-nemathaye-khoda` — قرآن اول ۲: نعمت‌های خدا (سوره کوثر، داستان نان) — از صفر
- `elem1-quran-03-khane-ma` — قرآن اول ۳: خانه ما (سوره عصر، هدیه پدر بزرگ) — از صفر
- `elem1-quran-04-quran-bekhanim` — قرآن اول ۴: قرآن بخوانیم (سوره ناس، مهربان‌ترین معلم، هدیه با ارزش) — از صفر
- `elem1-quran-05-kudak-mosalman` — قرآن اول ۵: کودک مسلمان (سوره حمد) — از صفر
- `elem1-quran-06-madrese-ma` — قرآن اول ۶: مدرسه ما (سوره فلق، کلاس قرآن) — از صفر
- `elem1-quran-07-payambaran-khoda` — قرآن اول ۷: پیامبران خدا (سوره نصر، کودکی حضرت موسی) — از صفر
- `elem1-quran-08-dars-akhar` — قرآن اول ۸: درس آخر — سوره‌های فیل، ماعون، کافرون، شرح، قدر و تین — از صفر
- `elem1-science-14-az-gozashte-ta-ayande` — علوم اول ۱۴: از گذشته تا آینده — از صفر

</details>

<details><summary><code>ElementaryE7Completion1406.kt</code> — 10</summary>

- `elem2-farsi-01-ketabkhaneh-kelas` — فارسی دوم، درس ۱: کتابخانه کلاس ما
- `elem2-farsi-02-masjed-mahalleh` — فارسی دوم، درس ۲: مسجد محله ما
- `elem2-farsi-03-khers-koochooloo` — فارسی دوم، درس ۳: خرس کوچولو
- `elem2-farsi-04-madrese-khargooshha` — فارسی دوم، درس ۴: مدرسه خرگوش‌ها
- `elem2-farsi-05-choopan-dorostkar` — فارسی دوم، درس ۵: چوپان درستکار
- `elem2-farsi-06-koosha-va-noosha` — فارسی دوم، درس ۶: کوشا و نوشا
- `elem2-farsi-07-doostan-ma` — فارسی دوم، درس ۷: دوستان ما
- `elem2-farsi-08-az-hame-mehraban-tar` — فارسی دوم، درس ۸: از همه مهربان‌تر
- `elem2-farsi-09-ziyarat` — فارسی دوم، درس ۹: زیارت
- `elem2-farsi-10-honarmand` — فارسی دوم، درس ۱۰: هنرمند

</details>

<details><summary><code>ElementaryE8Completion1406.kt</code> — 10</summary>

- `elem2-farsi-11-dars-azad` — فارسی دوم ۱۱: درس آزاد — خودمان متن را انتخاب می‌کنیم
- `elem2-farsi-12-ferdowsi` — فارسی دوم ۱۲: فردوسی — شاعری که زبان فارسی را نجات داد
- `elem2-farsi-13-iran-ziba` — فارسی دوم ۱۳: ایران زیبا — کشور ما چه جاهای زیبایی دارد؟
- `elem2-farsi-14-parcham` — فارسی دوم ۱۴: پرچم — سه رنگ زیبای ایران
- `elem2-farsi-15-nowruz` — فارسی دوم ۱۵: نوروز — جشن بهار و سال نو
- `elem2-farsi-16-parvaz-ghatreh` — فارسی دوم ۱۶: پرواز قطره — سفر یک قطره آب
- `elem2-farsi-17-mesl-daneshmandan` — فارسی دوم ۱۷: مثل دانشمندان — مثل یک دانشمند فکر کن
- `elem2-negaresh-01-ketabkhaneh-kelas-ma` — نگارش دوم ۱: کتابخانه کلاس ما — نوشتن درباره کتابخانه
- `elem2-negaresh-02-masjed-mahalleh-ma` — نگارش دوم ۲: مسجد محله ما — نوشتن درباره مسجد
- `elem2-negaresh-03-khers-koochooloo` — نگارش دوم ۳: خرس کوچولو — نوشتن درباره خرس کوچولو

</details>

<details><summary><code>ElementaryE9Completion1406.kt</code> — 10</summary>

- `elem2-negaresh-04-madrese-khargooshha` — نگارش دوم ۴: مدرسه خرگوش‌ها — جمله کامل بسازیم
- `elem2-negaresh-05-choopan-dorostkar` — نگارش دوم ۵: چوپان درستکار — جمله درست و راست بنویس
- `elem2-negaresh-06-koosha-va-noosha` — نگارش دوم ۶: کوشا و نوشا — جمله‌ها را مرتب کن
- `elem2-negaresh-07-doustan-ma` — نگارش دوم ۷: دوستان ما — درباره دوستم بنویس
- `elem2-negaresh-08-az-hame-mehraban-tar` — نگارش دوم ۸: از همه مهربان‌تر — مهربانی را بنویس
- `elem2-negaresh-09-ziyarat` — نگارش دوم ۹: زیارت — خاطره‌ات را بنویس
- `elem2-negaresh-10-honarmand` — نگارش دوم ۱۰: هنرمند — با حواست توصیف کن
- `elem2-negaresh-11-dars-azad` — نگارش دوم ۱۱: درس آزاد — موضوع دلخواهت را بنویس
- `elem2-negaresh-12-ferdowsi` — نگارش دوم ۱۲: فردوسی — درباره یک شخص بزرگ بنویس
- `elem2-negaresh-13-iran-ziba` — نگارش دوم ۱۳: ایران زیبا — کشورم را توصیف کن

</details>

<details><summary><code>ElementaryGrade1PracticeCompletion1406.kt</code> — 41</summary>

- `elem1-practice-01-farsi-negareh1` — نگاره‌ها ۱ تمرین — خانه، راه مدرسه و کلاس ما را ببین و بگو
- `elem1-practice-02-farsi-negareh2` — نگاره‌ها ۲ تمرین — بازی، روستا، طبیعت، مسجد و نوروز را ببین و بگو
- `elem1-practice-03-farsi-neshane01` — نشانه ۱ تمرین — آ ا و بـ ب: آب، بابا و باد را بخوان و بنویس
- `elem1-practice-04-farsi-neshane02` — نشانه ۲ تمرین — اَ و َ و د: داد، باد و اَدب را بخوان و بنویس
- `elem1-practice-05-farsi-neshane03` — نشانه ۳ تمرین — مـ م و سـ س: مادر، سام و سبد را بخوان و بنویس
- `elem1-practice-06-farsi-neshane04` — نشانه ۴ تمرین — او و و تـ ت: دوست، توت و تاب را بخوان و بنویس
- `elem1-practice-07-farsi-neshane05` — نشانه ۵ تمرین — ر و نـ ن: برادر، نان و نادر را بخوان و بنویس
- `elem1-practice-08-farsi-ravankhani` — روان‌خوانی تمرین — متن را روان و با معنا بخوانیم
- `elem1-practice-09-math-ch1` — ریاضی اول فصل ۱ تمرین — آشنایی با اعداد: بشمار، وصل کن، یکی بیشتر و یکی کمتر
- `elem1-practice-10-math-ch2` — ریاضی اول فصل ۲ تمرین — الگوها: الگو را پیدا کن و ادامه بده
- `elem1-practice-11-math-ch3` — ریاضی اول فصل ۳ تمرین — جمع و تفریق: با شکل و چوب‌خط حساب کن
- `elem1-practice-12-math-ch4` — ریاضی اول فصل ۴ تمرین — اندازه‌گیری: بلندتر، کوتاه‌تر و با گام اندازه بگیر
- `elem1-practice-13-math-ch5` — ریاضی اول فصل ۵ تمرین — هندسه: دایره، مربع، مستطیل و مثلث را بشناس و بکش
- `elem1-practice-14-math-ch6` — ریاضی اول فصل ۶ تمرین — اعداد تا ۲۰: یک دسته ده‌تایی و چند تا یکی
- `elem1-practice-15-math-ch7` — ریاضی اول فصل ۷ تمرین — جمع و تفریق تا ۲۰: با ده‌تایی و یکی حساب کن
- `elem1-practice-16-math-ch8` — ریاضی اول فصل ۸ تمرین — حل مسئله: قصه را بفهم، شکل بکش، حل کن
- `elem1-practice-17-math-ch9` — ریاضی اول فصل ۹ تمرین — هندسه (۲): تقارن و ساختن شکل‌های تازه
- `elem1-practice-18-math-ch10` — ریاضی اول فصل ۱۰ تمرین — اعداد تا ۱۰۰: ده‌تایی‌ها را بشمار
- `elem1-practice-19-math-ch11` — ریاضی اول فصل ۱۱ تمرین — جمع و تفریق تا ۱۰۰: با دسته‌های ده‌تایی حساب کن
- `elem1-practice-20-science-l1` — علوم اول درس ۱ تمرین — زنگ علوم: خوب نگاه کن و بپرس
- `elem1-practice-21-science-l2` — علوم اول درس ۲ تمرین — سلام به من نگاه کن: بدن من و پنج حس
- `elem1-practice-22-science-l3` — علوم اول درس ۳ تمرین — سالم باش شاداب باش: غذای خوب، ورزش و بهداشت
- `elem1-practice-23-science-l4` — علوم اول درس ۴ تمرین — دنیای جانوران: جانورها کجا زندگی می‌کنند و چه می‌خورند؟
- `elem1-practice-24-science-l5` — علوم اول درس ۵ تمرین — دنیای گیاهان: دانه بکار و ببین چه می‌شود
- `elem1-practice-25-science-l6` — علوم اول درس ۶ تمرین — زمین خانه پر آب ما: آب کجاست و از کجا می‌آید؟
- `elem1-practice-26-science-l7` — علوم اول درس ۷ تمرین — زمین خانه سنگی ما: سنگ‌ها چه شکلی‌اند و به چه درد می‌خورند؟
- `elem1-practice-27-science-l8` — علوم اول درس ۸ تمرین — چه می‌خواهم بسازم: با کاغذ و مقوا و چوب بساز
- `elem1-practice-28-science-l9` — علوم اول درس ۹ تمرین — زمین خانه خاکی ما: خاک چیست و به چه درد می‌خورد؟
- `elem1-practice-29-science-l10` — علوم اول درس ۱۰ تمرین — در اطراف ما هوا وجود دارد: هوا را ببین و حس کن
- `elem1-practice-30-science-l11` — علوم اول درس ۱۱ تمرین — دنیای سرد و گرم: سردی و گرمی را حس کن
- `elem1-practice-31-science-l12` — علوم اول درس ۱۲ تمرین — از خانه تا مدرسه: راه را بشناس و با احتیاط برو
- `elem1-practice-32-science-l13` — علوم اول درس ۱۳ تمرین — آهن‌ربای من: آهن‌ربا چه چیزی را جذب می‌کند؟
- `elem1-practice-33-science-l14` — علوم اول درس ۱۴ تمرین — از گذشته تا آینده: وسایل قدیم و جدید را مقایسه کن
- `elem1-practice-34-quran-l1` — قرآن اول درس ۱ تمرین — به نام خدا، بسم الله: سوره توحید را بخوان
- `elem1-practice-35-quran-l2` — قرآن اول درس ۲ تمرین — نعمت‌های خدا: سوره کوثر و داستان نان را بخوان
- `elem1-practice-36-quran-l3` — قرآن اول درس ۳ تمرین — خانه ما: سوره عصر و هدیه پدر بزرگ را بخوان
- `elem1-practice-37-quran-l4` — قرآن اول درس ۴ تمرین — قرآن بخوانیم: سوره ناس و مهربان‌ترین معلم را بخوان
- `elem1-practice-38-quran-l5` — قرآن اول درس ۵ تمرین — کودک مسلمان: سوره حمد را بخوان
- `elem1-practice-39-quran-l6` — قرآن اول درس ۶ تمرین — مدرسه ما: سوره فلق و کلاس قرآن را بخوان
- `elem1-practice-40-quran-l7` — قرآن اول درس ۷ تمرین — پیامبران خدا: سوره نصر و کودکی حضرت موسی را بخوان
- `elem1-practice-41-quran-l8` — قرآن اول درس آخر تمرین — سوره‌های فیل، ماعون، کافرون، شرح، قدر و تین را بخوان

</details>

<details><summary><code>ElementaryGrade2PracticeCompletion1406.kt</code> — 24</summary>

- `elem2-practice-01-farsi-01-ketabkhaneh` — تمرین درس ۱ فارسی دوم: کتابخانه کلاس ما
- `elem2-practice-02-farsi-03-khers-koochooloo` — تمرین درس ۳ فارسی دوم: خرس کوچولو
- `elem2-practice-03-farsi-05-choopan` — تمرین درس ۵ فارسی دوم: چوپان درستکار
- `elem2-practice-04-farsi-06-koosha-noosha` — تمرین درس ۶ فارسی دوم: کوشا و نوشا
- `elem2-practice-05-farsi-12-ferdowsi` — تمرین درس ۱۲ فارسی دوم: فردوسی
- `elem2-practice-06-negaresh-01-ketabkhaneh` — تمرین درس ۱ نگارش دوم: کتابخانه کلاس ما
- `elem2-practice-07-negaresh-03-khers` — تمرین درس ۳ نگارش دوم: خرس کوچولو
- `elem2-practice-08-negaresh-06-koosha-noosha` — تمرین درس ۶ نگارش دوم: کوشا و نوشا
- `elem2-practice-09-negaresh-12-ferdowsi` — تمرین درس ۱۲ نگارش دوم: فردوسی
- `elem2-practice-10-math-02-morour-fasl` — تمرین فصل ۲ ریاضی دوم: جمع و تفریق اعداد دو رقمی
- `elem2-practice-11-math-04-morour-fasl` — تمرین فصل ۴ ریاضی دوم: عددهای سه رقمی
- `elem2-practice-12-math-06-morour-fasl` — تمرین فصل ۶ ریاضی دوم: جمع و تفریق اعداد سه رقمی
- `elem2-practice-13-math-07-morour-fasl` — تمرین فصل ۷ ریاضی دوم: کسر و احتمال
- `elem2-practice-14-science-02-havay-salem` — تمرین درس ۲ علوم دوم: هوای سالم، آب سالم
- `elem2-practice-15-science-05-payam-ramz-seda` — تمرین درس ۵ علوم دوم: پیام رمز را پیدا کن (۱)
- `elem2-practice-16-science-09-sargozasht-daneh` — تمرین درس ۹ علوم دوم: سرگذشت دانه
- `elem2-practice-17-science-11-man-roshd-mikonam` — تمرین درس ۱۱ علوم دوم: من رشد می‌کنم
- `elem2-practice-18-hedyeh-01-hedyehaye-khoda` — تمرین درس ۱ هدیه‌های آسمانی دوم: هدیه‌های خدا
- `elem2-practice-19-hedyeh-05-vozou` — تمرین درس ۵ هدیه‌های آسمانی دوم: وضو می‌گیریم
- `elem2-practice-20-hedyeh-11-namaz` — تمرین درس ۱۱ هدیه‌های آسمانی دوم: نماز بخوانیم
- `elem2-practice-21-hedyeh-20-dar-kenare-sofre` — تمرین درس ۲۰ هدیه‌های آسمانی دوم: در کنار سفره
- `elem2-practice-22-quran-03-hamd` — تمرین درس ۳ قرآن دوم: سوره حمد
- `elem2-practice-23-quran-11-kafirun` — تمرین درس ۱۱ قرآن دوم: سوره کافرون
- `elem2-practice-24-quran-12-sharh` — تمرین درس ۱۲ قرآن دوم: سوره شرح (انشراح)

</details>

<details><summary><code>ElementaryGrade3PracticeCompletion1406.kt</code> — 39</summary>

- `elem3-practice-01-farsi-01-mahalle-ma` — تمرین درس ۱ فارسی سوم: محله ما — درست و نادرست و درک مطلب
- `elem3-practice-02-farsi-02-zang-varzesh` — تمرین درس ۲ فارسی سوم: زنگ ورزش — درست و نادرست و درک مطلب
- `elem3-practice-03-farsi-03-aseman-abi` — تمرین درس ۳ فارسی سوم: آسمان آبی، طبیعت پاک — درست و نادرست و واژه‌آموزی
- `elem3-practice-04-farsi-04-avaz-gonjeshk` — تمرین درس ۴ فارسی سوم: آواز گنجشک — درست و نادرست و درک مطلب
- `elem3-practice-05-farsi-05-boladorchin` — تمرین درس ۵ فارسی سوم: بلدرچین و برزگر — سه پند دانا
- `elem3-practice-06-farsi-06-fadakaran` — تمرین درس ۶ فارسی سوم: فداکاران — درست و نادرست و درک مطلب
- `elem3-practice-07-farsi-07-kar-nik` — تمرین درس ۷ فارسی سوم: کار نیک — درست و نادرست و درک مطلب
- `elem3-practice-08-farsi-08-pirahan-beheshti` — تمرین درس ۸ فارسی سوم: پیراهن بهشتی — درست و نادرست و درک مطلب
- `elem3-practice-09-farsi-09-bu-narges` — تمرین درس ۹ فارسی سوم: بوی نرگس — درست و نادرست و درک مطلب
- `elem3-practice-10-farsi-10-yar-mehraban` — تمرین درس ۱۰ فارسی سوم: یار مهربان — درست و نادرست و درک مطلب
- `elem3-practice-11-farsi-11-nevisande-bozorg` — تمرین درس ۱۱ فارسی سوم: نویسنده بزرگ — سعدی و حاتم طایی
- `elem3-practice-12-farsi-12-iran-aziz` — تمرین درس ۱۲ فارسی سوم: ایران عزیز — شعر میهن و پسوند «دان»
- `elem3-practice-13-farsi-13-dars-azad` — تمرین درس ۱۳ فارسی سوم: درس آزاد — خلیج تا ابد فارس
- `elem3-practice-14-farsi-14-iran-abad` — تمرین درس ۱۴ فارسی سوم: ایران آباد — شعر میهن و پسوند «ی»
- `elem3-practice-15-farsi-15-darya` — تمرین درس ۱۵ فارسی سوم: دریا — شعر دریا و تشبیه
- `elem3-practice-16-farsi-16-agar-jangal-nabashad` — تمرین درس ۱۶ فارسی سوم: اگر جنگل نباشد — جمله موضوع و پسوند «ناک»
- `elem3-practice-17-farsi-17-cheshmhaye-aseman` — تمرین درس ۱۷ فارسی سوم: چشم‌های آسمان — فعل و مفعول و پسوند «انه»
- `elem3-practice-18-math-01-olguha` — تمرین فصل ۱ ریاضی سوم: الگوها — الگویابی و ماشین ورودی و خروجی
- `elem3-practice-19-math-02-adadhaye-chahar-raghami` — تمرین فصل ۲ ریاضی سوم: عددهای چهار رقمی — هزار و ارزش مکانی
- `elem3-practice-20-math-03-adadhaye-kesri` — تمرین فصل ۳ ریاضی سوم: عددهای کسری — کسر چیست و کسرهای برابر
- `elem3-practice-21-math-04-zarb-taqsim` — تمرین فصل ۴ ریاضی سوم: ضرب و تقسیم — ضرب یک‌رقمی و تقسیم
- `elem3-practice-22-math-05-mohit-masahat` — تمرین فصل ۵ ریاضی سوم: محیط و مساحت — دور تا دور و سطح داخل شکل
- `elem3-practice-23-math-06-jam-tafriq` — تمرین فصل ۶ ریاضی سوم: جمع و تفریق — جمع و تفریق عددهای چهار رقمی
- `elem3-practice-24-math-07-amar-ehtemal` — تمرین فصل ۷ ریاضی سوم: آمار و احتمال — جدول، نمودار و شانس
- `elem3-practice-25-math-08-zarb-adadha` — تمرین فصل ۸ ریاضی سوم: ضرب عددها — ضرب یک‌رقمی در دو و سه‌رقمی
- `elem3-practice-26-science-01-zang-olum` — تمرین درس ۱ علوم سوم: زنگ علوم — مشاهده، پرسش و آزمایش
- `elem3-practice-27-science-02-khorakiha` — تمرین درس ۲ علوم سوم: خوراکی‌ها — گروه‌های غذایی و بشقاب غذا
- `elem3-practice-28-science-03-andazegiri-mavad` — تمرین درس ۳ علوم سوم: اندازه‌گیری مواد — جرم، حجم و طول
- `elem3-practice-29-science-04-mavad-atraf-ma` — تمرین درس ۴ علوم سوم: مواد اطراف ما — جامد، مایع و گاز
- `elem3-practice-30-science-05-ab-made-ba-arzesh` — تمرین درس ۵ علوم سوم: آب ماده با ارزش — چرخه آب و صرفه‌جویی
- `elem3-practice-31-science-06-zendegi-ma-va-ab` — تمرین درس ۶ علوم سوم: زندگی ما و آب — آب آشامیدنی و آلودگی آب
- `elem3-practice-32-science-07-nur-va-moshahede` — تمرین درس ۷ علوم سوم: نور و مشاهده اجسام — سایه و آینه
- `elem3-practice-33-science-08-jostoju-besazim` — تمرین درس ۸ علوم سوم: جست‌وجو کنیم و بسازیم — مسئله، نقشه و ساختن
- `elem3-practice-34-science-09-niru-1` — تمرین درس ۹ علوم سوم: نیرو همه جا (۱) — هل دادن و کشیدن
- `elem3-practice-35-science-10-niru-2` — تمرین درس ۱۰ علوم سوم: نیرو همه جا (۲) — آهنربا، کشش زمین و اهرم
- `elem3-practice-36-science-11-bekarid-bebinid` — تمرین درس ۱۱ علوم سوم: بکارید و ببینید — دانه، گیاه و چرخه زندگی
- `elem3-practice-37-science-12-har-kodam-jay-khod-1` — تمرین درس ۱۲ علوم سوم: هر کدام جای خود (۱) — طبقه‌بندی جانوران
- `elem3-practice-38-science-13-har-kodam-jay-khod-2` — تمرین درس ۱۳ علوم سوم: هر کدام جای خود (۲) — پنج گروه مهره‌داران
- `elem3-practice-39-science-14-az-gozashte-ta-ayande` — تمرین درس ۱۴ علوم سوم: از گذشته تا آینده — نگه‌داری غذا

</details>

<details><summary><code>ElementaryGrade4PracticeCompletion1406.kt</code> — 108</summary>

- `elem4-practice-01-farsi01` — تمرین فارسی چهارم درس 1: آفریدگار زیبایی — تمرین
- `elem4-practice-02-farsi02` — تمرین فارسی چهارم درس 2: کوچ پرستوها — تمرین
- `elem4-practice-03-farsi03` — تمرین فارسی چهارم درس 3: راز نشانه‌ها — تمرین
- `elem4-practice-04-farsi04` — تمرین فارسی چهارم درس 4: ارزش علم — تمرین
- `elem4-practice-05-farsi05` — تمرین فارسی چهارم درس 5: رهایی از قفس — تمرین
- `elem4-practice-06-farsi06` — تمرین فارسی چهارم درس 6: آرش کمان‌گیر — تمرین
- `elem4-practice-07-farsi07` — تمرین فارسی چهارم درس 7: مهمان شهر ما — تمرین
- `elem4-practice-08-farsi10` — تمرین فارسی چهارم درس 10: باغچه اطفال — تمرین
- `elem4-practice-09-farsi11` — تمرین فارسی چهارم درس 11: فرمانده دل‌ها — تمرین
- `elem4-practice-10-farsi12` — تمرین فارسی چهارم درس 12: اتفاق ساده — تمرین
- `elem4-practice-100-quran07` — تمرین قرآن چهارم درس 7: سوره نحل و محمد — تمرین
- `elem4-practice-101-quran08` — تمرین قرآن چهارم درس 8: داستان حضرت زکریا و مریم — تمرین
- `elem4-practice-102-quran09` — تمرین قرآن چهارم درس 9: سوره بقره و احزاب — تمرین
- `elem4-practice-103-quran10` — تمرین قرآن چهارم درس 10: سوره هود و سبأ — تمرین
- `elem4-practice-104-quran11` — تمرین قرآن چهارم درس 11: سوره ملک — تمرین
- `elem4-practice-105-quran12` — تمرین قرآن چهارم درس 12: داستان حضرت زکریا و یحیی — تمرین
- `elem4-practice-106-quran13` — تمرین قرآن چهارم درس 13: سوره نمل — تمرین
- `elem4-practice-107-quran14` — تمرین قرآن چهارم درس 14: سوره احزاب — تمرین
- `elem4-practice-108-quran15` — تمرین قرآن چهارم درس 15: قرآن در تابستان — تمرین
- `elem4-practice-11-farsi13` — تمرین فارسی چهارم درس 13: لطف حق — تمرین
- `elem4-practice-12-farsi14` — تمرین فارسی چهارم درس 14: ادب از که آموختی؟ — تمرین
- `elem4-practice-13-farsi15` — تمرین فارسی چهارم درس 15: شیر و موش — تمرین
- `elem4-practice-14-farsi16` — تمرین فارسی چهارم درس 16: پرسشگری — تمرین
- `elem4-practice-15-farsi17` — تمرین فارسی چهارم درس 17: مدرسه هوشمند — تمرین
- `elem4-practice-16-neg01` — تمرین نگارش چهارم درس 1: آفریدگار زیبایی — تمرین
- `elem4-practice-17-neg02` — تمرین نگارش چهارم درس 2: کوچ پرستوها — تمرین
- `elem4-practice-18-neg03` — تمرین نگارش چهارم درس 3: راز نشانه‌ها — تمرین
- `elem4-practice-19-neg04` — تمرین نگارش چهارم درس 4: ارزش علم — تمرین
- `elem4-practice-20-neg05` — تمرین نگارش چهارم درس 5: رهایی از قفس — تمرین
- `elem4-practice-21-neg06` — تمرین نگارش چهارم درس 6: آرش کمان‌گیر — تمرین
- `elem4-practice-22-neg07` — تمرین نگارش چهارم درس 7: مهمان شهر ما — تمرین
- `elem4-practice-23-neg08` — تمرین نگارش چهارم درس 8: درس آزاد ۱ — تمرین
- `elem4-practice-24-neg09` — تمرین نگارش چهارم درس 9: درس آزاد ۲ — تمرین
- `elem4-practice-25-neg10` — تمرین نگارش چهارم درس 10: باغچه اطفال — تمرین
- `elem4-practice-26-neg11` — تمرین نگارش چهارم درس 11: فرمانده دل‌ها — تمرین
- `elem4-practice-27-neg12` — تمرین نگارش چهارم درس 12: اتفاق ساده — تمرین
- `elem4-practice-28-neg13` — تمرین نگارش چهارم درس 13: لطف حق — تمرین
- `elem4-practice-29-neg14` — تمرین نگارش چهارم درس 14: ادب از که آموختی؟ — تمرین
- `elem4-practice-30-neg15` — تمرین نگارش چهارم درس 15: شیر و موش — تمرین
- `elem4-practice-31-neg16` — تمرین نگارش چهارم درس 16: پرسشگری — تمرین
- `elem4-practice-32-neg17` — تمرین نگارش چهارم درس 17: مدرسه هوشمند — تمرین
- `elem4-practice-33-math01` — تمرین ریاضی چهارم فصل 1: اعداد و الگوها — تمرین
- `elem4-practice-34-math02` — تمرین ریاضی چهارم فصل 2: کسر — تمرین
- `elem4-practice-35-math03` — تمرین ریاضی چهارم فصل 3: ضرب و تقسیم — تمرین
- `elem4-practice-36-math04` — تمرین ریاضی چهارم فصل 4: اندازه‌گیری — تمرین
- `elem4-practice-37-math05` — تمرین ریاضی چهارم فصل 5: عدد مخلوط و عدد اعشاری — تمرین
- `elem4-practice-38-math06` — تمرین ریاضی چهارم فصل 6: شکل‌های هندسی — تمرین
- `elem4-practice-39-math07` — تمرین ریاضی چهارم فصل 7: آمار و احتمال — تمرین
- `elem4-practice-40-sci01` — تمرین علوم چهارم درس 1: زنگ علوم — تمرین
- `elem4-practice-41-sci02` — تمرین علوم چهارم درس 2: مخلوط‌ها در زندگی — تمرین
- `elem4-practice-42-sci03` — تمرین علوم چهارم درس 3: انرژی، نیاز هر روز ما — تمرین
- `elem4-practice-43-sci04` — تمرین علوم چهارم درس 4: انرژی الکتریکی — تمرین
- `elem4-practice-44-sci05` — تمرین علوم چهارم درس 5: گرما و ماده — تمرین
- `elem4-practice-45-sci06` — تمرین علوم چهارم درس 6: سنگ‌ها — تمرین
- `elem4-practice-46-sci07` — تمرین علوم چهارم درس 7: آهن‌ربا در زندگی — تمرین
- `elem4-practice-47-sci08` — تمرین علوم چهارم درس 8: آسمان در شب — تمرین
- `elem4-practice-48-sci09` — تمرین علوم چهارم درس 9: بدن ما (۱) — تمرین
- `elem4-practice-49-sci10` — تمرین علوم چهارم درس 10: بدن ما (۲) — تمرین
- `elem4-practice-50-sci11` — تمرین علوم چهارم درس 11: بی‌مهره‌ها — تمرین
- `elem4-practice-51-sci12` — تمرین علوم چهارم درس 12: گوناگونی گیاهان — تمرین
- `elem4-practice-52-sci13` — تمرین علوم چهارم درس 13: زیستگاه — تمرین
- `elem4-practice-53-soc01` — تمرین مطالعات اجتماعی چهارم درس 1: همسایه ما — تمرین
- `elem4-practice-54-soc02` — تمرین مطالعات اجتماعی چهارم درس 2: اینجا محله ماست — تمرین
- `elem4-practice-55-soc03` — تمرین مطالعات اجتماعی چهارم درس 3: خرید و فروش در محله — تمرین
- `elem4-practice-56-soc04` — تمرین مطالعات اجتماعی چهارم درس 4: نقشه محله ما — تمرین
- `elem4-practice-57-soc05` — تمرین مطالعات اجتماعی چهارم درس 5: زندگی در شهر و روستا — تمرین
- `elem4-practice-58-soc06` — تمرین مطالعات اجتماعی چهارم درس 6: جهت‌های جغرافیایی — تمرین
- `elem4-practice-59-soc07` — تمرین مطالعات اجتماعی چهارم درس 7: جغرافی‌دانان چگونه محیط‌های زندگی را مطالعه می‌کنند؟ — 
- `elem4-practice-60-soc08` — تمرین مطالعات اجتماعی چهارم درس 8: نخستین روستاها چگونه به وجود آمده‌اند؟ — تمرین
- `elem4-practice-61-soc09` — تمرین مطالعات اجتماعی چهارم درس 9: نخستین شهرها چگونه به وجود آمدند؟ — تمرین
- `elem4-practice-62-soc10` — تمرین مطالعات اجتماعی چهارم درس 10: مورخان چگونه گذشته را مطالعه می‌کنند؟ — تمرین
- `elem4-practice-63-soc11` — تمرین مطالعات اجتماعی چهارم درس 11: سفری به شهر باستانی همدان — تمرین
- `elem4-practice-64-soc12` — تمرین مطالعات اجتماعی چهارم درس 12: سفری به تخت جمشید (۱) — تمرین
- `elem4-practice-65-soc13` — تمرین مطالعات اجتماعی چهارم درس 13: سفری به تخت جمشید (۲) — تمرین
- `elem4-practice-66-soc14` — تمرین مطالعات اجتماعی چهارم درس 14: سفری به شهر باستانی کرمانشاه — تمرین
- `elem4-practice-67-soc15` — تمرین مطالعات اجتماعی چهارم درس 15: کوه‌ها و دشت‌های زیبا — تمرین
- `elem4-practice-68-soc16` — تمرین مطالعات اجتماعی چهارم درس 16: آب و هوا — تمرین
- `elem4-practice-69-soc17` — تمرین مطالعات اجتماعی چهارم درس 17: نواحی آب و هوایی ایران — تمرین
- `elem4-practice-70-soc18` — تمرین مطالعات اجتماعی چهارم درس 18: پوشش گیاهی و زندگی جانوری در ایران — تمرین
- `elem4-practice-71-soc19` — تمرین مطالعات اجتماعی چهارم درس 19: از محیط زیست مراقبت کنیم — تمرین
- `elem4-practice-72-soc20` — تمرین مطالعات اجتماعی چهارم درس 20: نشانه‌های ملی ما — تمرین
- `elem4-practice-73-soc21` — تمرین مطالعات اجتماعی چهارم درس 21: تقویم — تمرین
- `elem4-practice-74-soc22` — تمرین مطالعات اجتماعی چهارم درس 22: روزهای مهم — تمرین
- `elem4-practice-75-hedyeh01` — تمرین هدیه‌های آسمانی چهارم درس 1: دانه‌ای که نمی‌خواست بروید! — تمرین
- `elem4-practice-76-hedyeh02` — تمرین هدیه‌های آسمانی چهارم درس 2: کودکی بر آب — تمرین
- `elem4-practice-77-hedyeh03` — تمرین هدیه‌های آسمانی چهارم درس 3: ما به مسجد می‌رویم — تمرین
- `elem4-practice-78-hedyeh04` — تمرین هدیه‌های آسمانی چهارم درس 4: یک نماز و ده رکوع! — تمرین
- `elem4-practice-79-hedyeh05` — تمرین هدیه‌های آسمانی چهارم درس 5: سخنی که سه‌بار تکرار شد! — تمرین
- `elem4-practice-80-hedyeh06` — تمرین هدیه‌های آسمانی چهارم درس 6: حرمی با دو گنبد — تمرین
- `elem4-practice-81-hedyeh07` — تمرین هدیه‌های آسمانی چهارم درس 7: نماز در کوهستان — تمرین
- `elem4-practice-82-hedyeh08` — تمرین هدیه‌های آسمانی چهارم درس 8: دیدار دوست — تمرین
- `elem4-practice-83-hedyeh09` — تمرین هدیه‌های آسمانی چهارم درس 9: کودک شجاع — تمرین
- `elem4-practice-84-hedyeh10` — تمرین هدیه‌های آسمانی چهارم درس 10: روشن‌ترین شب — تمرین
- `elem4-practice-85-hedyeh11` — تمرین هدیه‌های آسمانی چهارم درس 11: بدون عنوان رسمی — دانش‌آموزان نام درس را تعیین می‌کنند
- `elem4-practice-86-hedyeh12` — تمرین هدیه‌های آسمانی چهارم درس 12: روزی برای تمام بچه‌ها — تمرین
- `elem4-practice-87-hedyeh13` — تمرین هدیه‌های آسمانی چهارم درس 13: خاله نرگس — تمرین
- `elem4-practice-88-hedyeh14` — تمرین هدیه‌های آسمانی چهارم درس 14: اولین بانوی مسلمان — تمرین
- `elem4-practice-89-hedyeh15` — تمرین هدیه‌های آسمانی چهارم درس 15: یک ماجرای زیبا — تمرین
- `elem4-practice-90-hedyeh16` — تمرین هدیه‌های آسمانی چهارم درس 16: اسب طلایی — تمرین
- `elem4-practice-91-hedyeh17` — تمرین هدیه‌های آسمانی چهارم درس 17: آقای بهاری، خانم بهاری — تمرین
- `elem4-practice-92-hedyeh18` — تمرین هدیه‌های آسمانی چهارم درس 18: چشمان همیشه باز — تمرین
- `elem4-practice-93-hedyeh19` — تمرین هدیه‌های آسمانی چهارم درس 19: خداجون از تو ممنونم — تمرین
- `elem4-practice-94-quran01` — تمرین قرآن چهارم درس 1: یادآوری قواعد و خط قرآن — تمرین
- `elem4-practice-95-quran02` — تمرین قرآن چهارم درس 2: سوره تغابن و نبأ — تمرین
- `elem4-practice-96-quran03` — تمرین قرآن چهارم درس 3: سوره آل عمران و عبس — تمرین
- `elem4-practice-97-quran04` — تمرین قرآن چهارم درس 4: سوره فصلت و عبس — تمرین
- `elem4-practice-98-quran05` — تمرین قرآن چهارم درس 5: سوره آل عمران و تکویر — تمرین
- `elem4-practice-99-quran06` — تمرین قرآن چهارم درس 6: سوره اسراء و تکویر — تمرین

</details>

<details><summary><code>ElementaryGrade5PracticeCompletion1406.kt</code> — 104</summary>

- `elem5-practice-01-math-ch1` — تمرین فصل ۱ ریاضی پنجم: عددنویسی و الگوها
- `elem5-practice-02-math-ch2` — تمرین فصل ۲ ریاضی پنجم: کسر
- `elem5-practice-03-math-ch3` — تمرین فصل ۳ ریاضی پنجم: نسبت، تناسب و درصد
- `elem5-practice-04-math-ch4` — تمرین فصل ۴ ریاضی پنجم: تقارن و چندضلعی‌ها
- `elem5-practice-05-math-ch5` — تمرین فصل ۵ ریاضی پنجم: اعداد اعشاری
- `elem5-practice-06-math-ch6` — تمرین فصل ۶ ریاضی پنجم: اندازه‌گیری
- `elem5-practice-07-math-ch7` — تمرین فصل ۷ ریاضی پنجم: آمار و احتمال
- `elem5-practice-08-science-01` — تمرین علوم پنجم درس ۱: زنگ علوم
- `elem5-practice-09-science-02` — تمرین علوم پنجم درس ۲: ماده تغییر می‌کند
- `elem5-practice-10-science-03` — تمرین علوم پنجم درس ۳: رنگین‌کمان
- `elem5-practice-100-negaresh-13` — تمرین نگارش پنجم درس ۱۳: روزی که باران می‌بارید
- `elem5-practice-101-negaresh-14` — تمرین نگارش پنجم درس ۱۴: شجاعت
- `elem5-practice-102-negaresh-15` — تمرین نگارش پنجم درس ۱۵: کاجستان
- `elem5-practice-103-negaresh-16` — تمرین نگارش پنجم درس ۱۶: وقتی بوعلی، کودک بود
- `elem5-practice-104-negaresh-17` — تمرین نگارش پنجم درس ۱۷: کار و تلاش
- `elem5-practice-11-science-04` — تمرین علوم پنجم درس ۴: برگی از تاریخ زمین
- `elem5-practice-12-science-05` — تمرین علوم پنجم درس ۵: حرکت بدن
- `elem5-practice-13-science-06` — تمرین علوم پنجم درس ۶: چه خبر؟ (۱)
- `elem5-practice-14-science-07` — تمرین علوم پنجم درس ۷: چه خبر؟ (۲)
- `elem5-practice-15-science-08` — تمرین علوم پنجم درس ۸: کارها آسان می‌شود (۱)
- `elem5-practice-16-science-09` — تمرین علوم پنجم درس ۹: کارها آسان می‌شود (۲)
- `elem5-practice-17-science-10` — تمرین علوم پنجم درس ۱۰: خاک با ارزش
- `elem5-practice-18-science-11` — تمرین علوم پنجم درس ۱۱: بکارید و بخورید
- `elem5-practice-19-science-12` — تمرین علوم پنجم درس ۱۲: از ریشه تا برگ
- `elem5-practice-20-farsi-01` — تمرین فارسی پنجم درس ۱: تماشاخانه
- `elem5-practice-21-farsi-02` — تمرین فارسی پنجم درس ۲: فضل خدا
- `elem5-practice-22-farsi-03` — تمرین فارسی پنجم درس ۳: رازی و ساخت بیمارستان
- `elem5-practice-23-farsi-04` — تمرین فارسی پنجم درس ۴: بازرگان و پسران
- `elem5-practice-24-farsi-05` — تمرین فارسی پنجم درس ۵: چنار و کدوبن
- `elem5-practice-25-farsi-06` — تمرین فارسی پنجم درس ۶: سرود ملی
- `elem5-practice-26-farsi-07` — تمرین فارسی پنجم درس ۷: درس آزاد، فرهنگ بومی ۱
- `elem5-practice-27-farsi-08` — تمرین فارسی پنجم درس ۸: دفاع از میهن
- `elem5-practice-28-farsi-09` — تمرین فارسی پنجم درس ۹: نام‌آوران دیروز، امروز، فردا
- `elem5-practice-29-farsi-10` — تمرین فارسی پنجم درس ۱۰: نام نیکو
- `elem5-practice-30-farsi-11` — تمرین فارسی پنجم درس ۱۱: نقش خردمندان
- `elem5-practice-31-farsi-12` — تمرین فارسی پنجم درس ۱۲: درس آزاد، فرهنگ بومی ۲
- `elem5-practice-32-farsi-13` — تمرین فارسی پنجم درس ۱۳: روزی که باران می‌بارید
- `elem5-practice-33-farsi-14` — تمرین فارسی پنجم درس ۱۴: شجاعت
- `elem5-practice-34-farsi-15` — تمرین فارسی پنجم درس ۱۵: کاجستان
- `elem5-practice-35-farsi-16` — تمرین فارسی پنجم درس ۱۶: وقتی بوعلی، کودک بود
- `elem5-practice-36-farsi-17` — تمرین فارسی پنجم درس ۱۷: کار و تلاش
- `elem5-practice-37-social-01` — تمرین مطالعات پنجم درس ۱: من با دیگران ارتباط برقرار می‌کنم
- `elem5-practice-38-social-02` — تمرین مطالعات پنجم درس ۲: احساسات ما
- `elem5-practice-39-social-03` — تمرین مطالعات پنجم درس ۳: همدلی با دیگران
- `elem5-practice-40-social-04` — تمرین مطالعات پنجم درس ۴: من عضو گروه هستم
- `elem5-practice-41-social-05` — تمرین مطالعات پنجم درس ۵: جمعیت ایران
- `elem5-practice-42-social-06` — تمرین مطالعات پنجم درس ۶: منابع آب ایران
- `elem5-practice-43-social-07` — تمرین مطالعات پنجم درس ۷: نواحی صنعتی مهم ایران
- `elem5-practice-44-social-08` — تمرین مطالعات پنجم درس ۸: راه‌ها و حمل و نقل (۱)
- `elem5-practice-45-social-09` — تمرین مطالعات پنجم درس ۹: راه‌ها و حمل و نقل (۲)
- `elem5-practice-46-social-10` — تمرین مطالعات پنجم درس ۱۰: کشور ما چگونه اداره می‌شود؟
- `elem5-practice-47-social-11` — تمرین مطالعات پنجم درس ۱۱: کشورهای همسایه (۱)
- `elem5-practice-48-social-12` — تمرین مطالعات پنجم درس ۱۲: کشورهای همسایه (۲)
- `elem5-practice-49-social-13` — تمرین مطالعات پنجم درس ۱۳: حرکت‌های زمین
- `elem5-practice-50-social-14` — تمرین مطالعات پنجم درس ۱۴: زندگی در نواحی مختلف جهان
- `elem5-practice-51-social-15` — تمرین مطالعات پنجم درس ۱۵: بازگشت از سفر حج
- `elem5-practice-52-social-16` — تمرین مطالعات پنجم درس ۱۶: مدینه، شهر پیامبر (ص)
- `elem5-practice-53-social-17` — تمرین مطالعات پنجم درس ۱۷: سفر به کربلا (۱)
- `elem5-practice-54-social-18` — تمرین مطالعات پنجم درس ۱۸: سفر به کربلا (۲)
- `elem5-practice-55-social-19` — تمرین مطالعات پنجم درس ۱۹: ایرانیان مسلمان حکومت تشکیل می‌دهند
- `elem5-practice-56-social-20` — تمرین مطالعات پنجم درس ۲۰: وزیران کاردان، شهرهای آباد
- `elem5-practice-57-social-21` — تمرین مطالعات پنجم درس ۲۱: کشورگشایان بی‌رحم
- `elem5-practice-58-social-22` — تمرین مطالعات پنجم درس ۲۲: بازسازی ویرانه‌ها
- `elem5-practice-59-hedyeh-01` — تمرین هدیه‌های آسمانی پنجم درس ۱: دسته گلی از آسمان
- `elem5-practice-60-hedyeh-02` — تمرین هدیه‌های آسمانی پنجم درس ۲: تنها او
- `elem5-practice-61-hedyeh-03` — تمرین هدیه‌های آسمانی پنجم درس ۳: بانویی که یک سوره به نام اوست
- `elem5-practice-62-hedyeh-04` — تمرین هدیه‌های آسمانی پنجم درس ۴: از نوزاد بپرسید!
- `elem5-practice-63-hedyeh-05` — تمرین هدیه‌های آسمانی پنجم درس ۵: گل صد برگ
- `elem5-practice-64-hedyeh-06` — تمرین هدیه‌های آسمانی پنجم درس ۶: مال مردم
- `elem5-practice-65-hedyeh-07` — تمرین هدیه‌های آسمانی پنجم درس ۷: رنگین‌کمان جمعه
- `elem5-practice-66-hedyeh-08` — تمرین هدیه‌های آسمانی پنجم درس ۸: دو نامه
- `elem5-practice-67-hedyeh-09` — تمرین هدیه‌های آسمانی پنجم درس ۹: یک جهان جشن!
- `elem5-practice-68-hedyeh-10` — تمرین هدیه‌های آسمانی پنجم درس ۱۰: در ساحل دجله
- `elem5-practice-69-hedyeh-11` — تمرین هدیه‌های آسمانی پنجم درس ۱۱: سروِ سربلند سامرا
- `elem5-practice-70-hedyeh-12` — تمرین هدیه‌های آسمانی پنجم درس ۱۲: خورشید پشت ابر
- `elem5-practice-71-hedyeh-13` — تمرین هدیه‌های آسمانی پنجم درس ۱۳: کوچک‌های بزرگ!
- `elem5-practice-72-hedyeh-14` — تمرین هدیه‌های آسمانی پنجم درس ۱۴: نمایش واقعی
- `elem5-practice-73-hedyeh-15` — تمرین هدیه‌های آسمانی پنجم درس ۱۵: این داستان را دو بار باید خواند
- `elem5-practice-74-hedyeh-16` — تمرین هدیه‌های آسمانی پنجم درس ۱۶: روزنامه‌های دیواری
- `elem5-practice-75-hedyeh-17` — تمرین هدیه‌های آسمانی پنجم درس ۱۷: اینها و آنها
- `elem5-practice-76-quran-01` — تمرین قرآن پنجم درس ۱: یادآوری — نماز در قرآن
- `elem5-practice-77-quran-02` — تمرین قرآن پنجم درس ۲: لقمان ۱۶ تا ۱۹
- `elem5-practice-78-quran-03` — تمرین قرآن پنجم درس ۳: اعراف ۱۴۲ و ۱۴۳
- `elem5-practice-79-quran-04` — تمرین قرآن پنجم درس ۴: بقره ۲۸۵ و ۲۸۶
- `elem5-practice-80-quran-05` — تمرین قرآن پنجم درس ۵: اسراء ۳۴ تا ۳۸
- `elem5-practice-81-quran-06` — تمرین قرآن پنجم درس ۶: یوسف ۱ تا ۵
- `elem5-practice-82-quran-07` — تمرین قرآن پنجم درس ۷: بقره ۲۵۹
- `elem5-practice-83-quran-08` — تمرین قرآن پنجم درس ۸: ابراهیم ۲۴ تا ۲۷
- `elem5-practice-84-quran-09` — تمرین قرآن پنجم درس ۹: نحل ۹۰ تا ۹۲
- `elem5-practice-85-quran-10` — تمرین قرآن پنجم درس ۱۰: حجر ۱ تا ۹
- `elem5-practice-86-quran-11` — تمرین قرآن پنجم درس ۱۱: زمر ۷۳ تا ۷۵
- `elem5-practice-87-quran-12` — تمرین قرآن پنجم درس ۱۲: فرقان ۶۳ تا ۶۷
- `elem5-practice-88-negaresh-01` — تمرین نگارش پنجم درس ۱: تماشاخانه
- `elem5-practice-89-negaresh-02` — تمرین نگارش پنجم درس ۲: فضل خدا
- `elem5-practice-90-negaresh-03` — تمرین نگارش پنجم درس ۳: رازی و ساخت بیمارستان
- `elem5-practice-91-negaresh-04` — تمرین نگارش پنجم درس ۴: بازرگان و پسران
- `elem5-practice-92-negaresh-05` — تمرین نگارش پنجم درس ۵: چنار و کدوبن
- `elem5-practice-93-negaresh-06` — تمرین نگارش پنجم درس ۶: سرود ملی
- `elem5-practice-94-negaresh-07` — تمرین نگارش پنجم درس ۷: درس آزاد (فرهنگ بومی ۱)
- `elem5-practice-95-negaresh-08` — تمرین نگارش پنجم درس ۸: دفاع از میهن
- `elem5-practice-96-negaresh-09` — تمرین نگارش پنجم درس ۹: نام‌آوران دیروز، امروز، فردا
- `elem5-practice-97-negaresh-10` — تمرین نگارش پنجم درس ۱۰: نام نیکو
- `elem5-practice-98-negaresh-11` — تمرین نگارش پنجم درس ۱۱: نقش خردمندان
- `elem5-practice-99-negaresh-12` — تمرین نگارش پنجم درس ۱۲: درس آزاد (فرهنگ بومی ۲)

</details>

<details><summary><code>ElementaryGrade6PracticeCompletion1406.kt</code> — 41</summary>

- `elem6-practice-01-farsi-01-marifat` — تمرین درس ۱ فارسی ششم: معرفت آفریدگار
- `elem6-practice-02-farsi-03-houshyari` — تمرین درس ۳ فارسی ششم: هوشیاری
- `elem6-practice-03-farsi-05-haft-khan` — تمرین درس ۵ فارسی ششم: هفت خان رستم
- `elem6-practice-04-farsi-06-ey-vatan` — تمرین درس ۶ فارسی ششم: ای وطن
- `elem6-practice-05-farsi-10-attar` — تمرین درس ۱۰ فارسی ششم: عطار و جلال‌الدین محمد
- `elem6-practice-06-farsi-12-dousti` — تمرین درس ۱۲ فارسی ششم: دوستی و مشاوره
- `elem6-practice-07-farsi-16-adab-motalee` — تمرین درس ۱۶ فارسی ششم: آداب مطالعه
- `elem6-practice-08-negaresh-01-band-bahar` — تمرین درس ۱ نگارش ششم: معرفت آفریدگار
- `elem6-practice-09-negaresh-14-janbakhshi` — تمرین درس ۱۴ نگارش ششم: راز زندگی
- `elem6-practice-10-negaresh-15-nasr-sher` — تمرین درس ۱۵ نگارش ششم: میوه هنر
- `elem6-practice-11-negaresh-16-edameh-band` — تمرین درس ۱۶ نگارش ششم: آداب مطالعه
- `elem6-practice-12-negaresh-17-motazad` — تمرین درس ۱۷ نگارش ششم: ستاره روشن
- `elem6-practice-13-math-01-adad-olgou` — تمرین فصل ۱ ریاضی ششم: عدد و الگوهای عددی
- `elem6-practice-14-math-02-kasr` — تمرین فصل ۲ ریاضی ششم: کسر
- `elem6-practice-15-math-03-ashari` — تمرین فصل ۳ ریاضی ششم: اعداد اعشاری
- `elem6-practice-16-math-04-tagharin` — تمرین فصل ۴ ریاضی ششم: تقارن و مختصات
- `elem6-practice-17-math-05-andazehgiri` — تمرین فصل ۵ ریاضی ششم: اندازه‌گیری
- `elem6-practice-18-math-06-tanasob-darsad` — تمرین فصل ۶ ریاضی ششم: تناسب و درصد
- `elem6-practice-19-math-07-amar-ehtemal` — تمرین فصل ۷ ریاضی ششم: آمار و احتمال
- `elem6-practice-20-science-01-ravesh-elmi` — تمرین درس ۱ علوم ششم: زنگ علوم
- `elem6-practice-21-science-02-kaghaz` — تمرین درس ۲ علوم ششم: سرگذشت دفتر من
- `elem6-practice-22-science-04-zamin` — تمرین درس ۴ علوم ششم: سفر به اعماق زمین
- `elem6-practice-23-science-05-zamin-pouya` — تمرین درس ۵ علوم ششم: زمین پویا
- `elem6-practice-24-science-09-energy` — تمرین درس ۹ علوم ششم: سفر انرژی
- `elem6-practice-25-science-11-barg` — تمرین درس ۱۱ علوم ششم: شگفتی‌های برگ
- `elem6-practice-26-social-01-dousti` — تمرین درس ۱ مطالعات اجتماعی ششم: دوستی
- `elem6-practice-27-social-03-tasmimgiri` — تمرین درس ۳ مطالعات اجتماعی ششم: تصمیم‌گیری چیست؟
- `elem6-practice-28-social-05-keshavarzi` — تمرین درس ۵ مطالعات اجتماعی ششم: عوامل مؤثر در کشاورزی
- `elem6-practice-29-social-07-talay-siah` — تمرین درس ۷ مطالعات اجتماعی ششم: طلای سیاه
- `elem6-practice-30-social-11-esfahan` — تمرین درس ۱۱ مطالعات اجتماعی ششم: اصفهان؛ نصف جهان
- `elem6-practice-31-hedyeh-01-yekta` — تمرین درس ۱ هدیه‌های آسمانی ششم: یکتا
- `elem6-practice-32-hedyeh-02-rahnamayan` — تمرین درس ۲ هدیه‌های آسمانی ششم: بهترین راهنمایان
- `elem6-practice-33-hedyeh-04-bagh-serri` — تمرین درس ۴ هدیه‌های آسمانی ششم: باغ سری
- `elem6-practice-34-hedyeh-06-forat-karun` — تمرین درس ۶ هدیه‌های آسمانی ششم: مثل فرات و کارون
- `elem6-practice-35-hedyeh-11-adab-zendegi` — تمرین درس ۱۱ هدیه‌های آسمانی ششم: آداب زندگی
- `elem6-practice-36-quran-01-namaz` — تمرین درس ۱ قرآن ششم: نماز در قرآن
- `elem6-practice-37-quran-02-fath` — تمرین درس ۲ قرآن ششم: سوره فتح
- `elem6-practice-38-quran-08-rahman` — تمرین درس ۸ قرآن ششم: سوره الرحمن
- `elem6-practice-39-quran-15-tabestan` — تمرین درس ۱۵ قرآن ششم: قرآن در تابستان
- `elem6-practice-40-tafakkor-01-entekhab` — تمرین فعالیت ۱ تفکر و پژوهش ششم: دیدنی‌های سرزمین من
- `elem6-practice-41-tafakkor-08-porsesh` — تمرین فعالیت ۸ تفکر و پژوهش ششم: طرح پرسش پژوهشی

</details>

<details><summary><code>ElementaryMiddleMissingPractices1406.kt</code> — 7</summary>

- `elem3-practice-40-negaresh-full` — تمرین‌های کتاب درسی — نگارش سوم دبستان (جمع‌بندی املا، واژه‌سازی و بندنویسی)
- `elem3-practice-41-hedyeh-full` — تمرین‌های کتاب درسی — هدیه‌های آسمانی سوم دبستان (وضو، نماز، داستان پیامبران و اخلاق)
- `elem3-practice-42-social-full` — تمرین‌های کتاب درسی — مطالعات اجتماعی سوم دبستان (خانواده، جهت‌ها، منابع و قوانین)
- `elem3-practice-43-quran-full` — تمرین‌های کتاب درسی — قرآن سوم دبستان (روان‌خوانی، علامت مد، تشدید و پیام قرآنی)
- `mid7-practice-24-quran7-full` — تمرین‌های کتاب درسی — قرآن هفتم (روان‌خوانی، وقف و ترجمه کلمات و عبارات)
- `mid8-practice-24-quran8-full` — تمرین‌های کتاب درسی — قرآن هشتم (مدّ، اشباع هاء ضمیر و ترجمه آیات)
- `mid9-practice-31-quran9-full` — تمرین‌های کتاب درسی — قرآن نهم (تجوید: تفخیم و ترقیق، احکام نون ساکنه و ترجمه)

</details>

<details><summary><code>EnglishZeroFinalCompletion1406.kt</code> — 6</summary>

- `eng-zero-01` — الفبای انگلیسی و صداها از صفر
- `eng-zero-02` — اولین ۱۰۰ کلمه پرتکرار با ترجمه فارسی
- `eng-zero-03` — جمله ساده از صفر
- `eng-zero-04` — گرامر نهایی از راه مثال و ترجمه: زمان‌های حال و گذشته و آینده
- `eng-zero-05` — گرامر نهایی از راه مثال و ترجمه: مجهول و شرطی و حروف ربط
- `eng-zero-06` — تکنیک پاسخ به درک مطلب و کلوز تست نهایی

</details>

<details><summary><code>ExpandedHumanitiesCurriculum.kt</code> — 6</summary>

- `farsi_03_negaresh_final_exam_20` — نگارش ۱، ۲ و ۳ (فرمول ۲۰ گرفتن در امتحان نهایی نگارش دوازدهم)
- `gen_02_hoviyat_family_grade12_1405` — هویت اجتماعی ۱۲ + مدیریت خانواده و سبک زندگی ۱۲ (صفحه ۰ تا آخر به زبان ساده)
- `gen_03_mohit_zist_grade11_1404` — انسان و محیط زیست یازدهم (فصل ۱ تا ۷ کامل): آب مجازی، ردپای محیط‌زیستی و انرژی پاک
- `gen_04_savad_resaneh_karafarini_grade10_1403` — تفکر و سواد رسانه‌ای دهم + کارگاه کارآفرینی و تولید دهم (صفحه ۰ تا آخر)
- `geo_00_zero_maps_coordinates` — جغرافیا از زیر صفر: حل چشمی مسائل ساعت، نصف‌النهار، مقیاس نقشه و ناهمواری‌ها
- `psych_00_zero_khodemoni` — روان‌شناسی از زیر صفر: ترجمه تمام کلمات قلمبه‌سلمبه روان‌شناسی به زبان خودمونی

</details>

<details><summary><code>FarhangianAndGeneralCurriculum.kt</code> — 3</summary>

- `hist_00_elementary_to_9th_zero` — الفبای تاریخ از کلاس اول ابتدایی تا نهم (محاسبه قرن‌ها، گاه‌شماری و منابع تاریخ)
- `soc_000_khodemoni_zero_to_100` — جامعه‌شناسی ۱، ۲ و ۳ به زبان کاملاً خودمونی (ترجمه تمام کلمات سخت کتاب به زبان ساده + شگرد
- `soc_00_elementary_to_9th_zero` — الفبای جامعه‌شناسی از کلاس اول تا نهم (کنش، هنجار، گروه، نقش، نهاد و حق و تکلیف)

</details>

<details><summary><code>FoundationsArabicEnglish1406.kt</code> — 4</summary>

- `found1406-ar-01-alphabet-reading` — عربی پایه ۱ (دبستان): الفبا و خواندن عربی — از صفر مطلق
- `found1406-ar-02-sigha-what-is` — عربی پایه ۲ (دبستان): صیغه یعنی چی؟ — از صفر مطلق
- `found1406-en-01-alphabet-sounds` — انگلیسی پایه ۱ (دبستان): الفبای انگلیسی — از صفر مطلق
- `found1406-en-02-first-words` — انگلیسی پایه ۲ (دبستان): اولین کلمات — اعداد، رنگ‌ها، روزها و سلام — از صفر مطلق

</details>

<details><summary><code>FoundationsF1Completion1406.kt</code> — 10</summary>

- `found1406-farsi-03-reading-signs` — فارسی بنیادین ۳: خواندن روان و نشانه‌گذاری — از صفر
- `found1406-farsi-04-spelling-1` — فارسی بنیادین ۴: املا ۱ — حروف هم‌آوا و هم‌صدا
- `found1406-farsi-05-spelling-2` — فارسی بنیادین ۵: املا ۲ — تشدید، تنوین، همزه، «ه» و «ة»، نیم‌فاصله
- `found1406-farsi-06-adjective-ezafe` — فارسی بنیادین ۶: دستور ۱ — صفت و موصوف، مضاف و مضاف‌الیه
- `found1406-farsi-07-pronoun-adverb` — فارسی بنیادین ۷: دستور ۲ — ضمیر، قید، حرف اضافه و حرف ربط
- `found1406-farsi-08-sentence-types` — فارسی بنیادین ۸: دستور ۳ — جمله ساده و مرکب؛ نهاد و گزاره به زبان ساده
- `found1406-farsi-09-comprehension-1` — فارسی بنیادین ۹: درک مطلب ۱ — یافتن پیام اصلی متن
- `found1406-farsi-10-comprehension-2` — فارسی بنیادین ۱۰: درک مطلب ۲ — خلاصه‌نویسی متن
- `found1406-farsi-11-descriptive-essay` — فارسی بنیادین ۱۱: انشا ۱ — نوشتن متن کوتاه توصیفی
- `methods1406-05-active-study` — چطور مطالعه کنیم؟ اصول مطالعه فعال، نه منفعل

</details>

<details><summary><code>FoundationsF2Completion1406.kt</code> — 10</summary>

- `found1406-math-03-division` — ریاضی پایه ۳ (دبستان): تقسیم — با و بدون باقی‌مانده
- `found1406-math-04-negative-numbers` — ریاضی پایه ۴ (دبستان): اعداد منفی — از صفر مطلق با خط اعداد
- `found1406-math-05-fractions-1` — ریاضی پایه ۵ (دبستان): کسر ۱ — مقایسه و ساده‌کردن، عدد مخلوط
- `found1406-math-06-fractions-2` — ریاضی پایه ۶ (دبستان): کسر ۲ — جمع و تفریق کسرها با مخرج نابرابر
- `found1406-math-07-fractions-3` — ریاضی پایه ۷ (دبستان): کسر ۳ — ضرب و تقسیم کسرها
- `found1406-math-08-decimals-1` — ریاضی پایه ۸ (دبستان): اعشار ۱ — خواندن و تبدیل کسر به اعشار
- `found1406-math-09-decimals-2` — ریاضی پایه ۹ (دبستان): اعشار ۲ — چهار عمل با اعشار
- `found1406-math-10-ratio-proportion` — ریاضی پایه ۱۰ (دبستان): نسبت و تناسب
- `found1406-math-11-percent-1` — ریاضی پایه ۱۱ (دبستان): درصد ۱ — درصد یعنی چی
- `found1406-math-12-percent-2` — ریاضی پایه ۱۲ (دبستان): درصد ۲ — کاربرد درصد (تخفیف، سود، مالیات ساده)

</details>

<details><summary><code>FoundationsF3Completion1406.kt</code> — 11</summary>

- `found1406-ar-03-pronouns` — عربی بنیادین ۱: ضمایر منفصل و متصل — من، تو، او به عربی
- `found1406-ar-04-demonstratives` — عربی بنیادین ۲: اسم اشاره — این و آن به عربی
- `found1406-ar-05-gender-number` — عربی بنیادین ۳: مذکر و مؤنث؛ مفرد، مثنی، جمع
- `found1406-ar-06-numbers` — عربی بنیادین ۴: اعداد ۱ تا ۱۲ — شمردن به عربی
- `found1406-ar-07-past-tense` — عربی بنیادین ۵: فعل ماضی — صرف کامل ۱۴ صیغه
- `found1406-ar-08-present-tense` — عربی بنیادین ۶: فعل مضارع — صرف کامل + نشانه‌ها
- `found1406-ar-09-imperative` — عربی بنیادین ۷: فعل امر و نهی — بنویس! ننویس!
- `found1406-ar-10-nominal-sentence` — عربی بنیادین ۸: ترجمه جمله ۱ — جمله اسمیه ساده
- `found1406-ar-11-verbal-sentence` — عربی بنیادین ۹: ترجمه جمله ۲ — جمله فعلیه ساده
- `found1406-ar-12-translation` — عربی بنیادین ۱۰: ترجمه جمله ۳ — حروف جر و اضافه
- `found1406-ar-13-reading-text` — عربی بنیادین ۱۱: خواندن متن عربی ۱ — متن کوتاه با ترجمه کلمه‌به‌کلمه

</details>

<details><summary><code>FoundationsF4Completion1406.kt</code> — 9</summary>

- `found1406-math-13-powers-roots` — ریاضی بنیادین ۱: توان و جذر مقدماتی — از صفر
- `found1406-math-14-algebra-1` — ریاضی بنیادین ۲: جبر ۱ — عبارت جبری و ساده‌کردن
- `found1406-math-15-equations-1` — ریاضی بنیادین ۳: جبر ۲ — معادله درجه یک با یک مجهول
- `found1406-math-16-geometry-1` — ریاضی بنیادین ۴: هندسه ۱ — زاویه، خط و مثلث
- `found1406-math-17-geometry-2` — ریاضی بنیادین ۵: هندسه ۲ — محیط و مساحت شکل‌های اصلی
- `found1406-math-18-geometry-3` — ریاضی بنیادین ۶: هندسه ۳ — حجم شکل‌های اصلی به زبان ساده
- `found1406-math-19-coordinates` — ریاضی بنیادین ۷: مختصات و نمودار نقطه‌ای
- `found1406-math-20-rational-irrational` — ریاضی بنیادین ۸: عددهای گویا و گنگ به زبان ساده
- `found1406-math-24-sets` — ریاضی بنیادین ۹: مجموعه‌ها مقدماتی — برای احتمال

</details>

<details><summary><code>FoundationsF5Completion1406.kt</code> — 10</summary>

- `found1406-logic-01-think` — منطق پایه (بنیادین) درس ۱: تصور و تصدیق به زبان ساده
- `found1406-logic-02-word-meaning` — منطق پایه (بنیادین) درس ۲: لفظ و معنا — کلمه‌ها چطور معنا می‌دهند؟
- `found1406-logic-03-concept` — منطق پایه (بنیادین) درس ۳: مفهوم و مصداق به زبان ساده
- `found1406-logic-04-definition` — منطق پایه (بنیادین) درس ۴: تعریف درست چیست؟ با مثال روزمره
- `found1406-logic-05-proposition` — منطق پایه (بنیادین) درس ۵: قضیه چیست؟ جمله خبری و حکم
- `found1406-logic-06-reasoning` — منطق پایه (بنیادین) درس ۶: استدلال چیست؟ چرا؟ پس…
- `found1406-logic-07-syllogism` — منطق پایه (بنیادین) درس ۷: قیاس به زبان ساده (هر… پس…)
- `found1406-logic-08-induction-analogy` — منطق پایه (بنیادین) درس ۸: استقرا و تمثیل به زبان ساده
- `found1406-logic-09-fallacies` — منطق پایه (بنیادین) درس ۹: مغالطه‌های رایج به زبان ساده (چطور گول نخوریم)
- `found1406-logic-10-workshop` — منطق پایه (بنیادین) درس ۱۰: استدلال در زندگی روزمره و کنکور (کارگاه)

</details>

<details><summary><code>FoundationsF6Completion1406.kt</code> — 10</summary>

- `found1406-en-03-vocab-1` — انگلیسی بنیادین ۱: واژگان ۱ — نام، هم‌کلاسی، سن و خانواده
- `found1406-en-04-vocab-2` — انگلیسی بنیادین ۲: واژگان ۲ — ظاهر، خانه، آدرس و غذای موردعلاقه
- `found1406-en-05-tobe` — انگلیسی بنیادین ۳: دستور ۱ — فعل to be یعنی بودن (am و is و are)
- `found1406-en-06-have` — انگلیسی بنیادین ۴: دستور ۲ — فعل have و has یعنی داشتن
- `found1406-en-07-vocab-3` — انگلیسی بنیادین ۵: واژگان ۳ — ملیت و کشورها؛ هفته و فعالیت روزانه
- `found1406-en-08-vocab-4` — انگلیسی بنیادین ۶: واژگان ۴ — توانایی‌ها و سلامت
- `found1406-en-09-vocab-5` — انگلیسی بنیادین ۷: واژگان ۵ — شهر، روستا و سرگرمی
- `found1406-en-10-present-simple` — انگلیسی بنیادین ۸: دستور ۳ — زمان حال ساده
- `found1406-en-11-vocab-6` — انگلیسی بنیادین ۹: واژگان ۶ — شخصیت و سفر
- `found1406-en-12-vocab-7` — انگلیسی بنیادین ۱۰: واژگان ۷ — جشن‌ها و رسانه

</details>

<details><summary><code>FoundationsF7Completion1406.kt</code> — 8</summary>

- `found1406-en-13-past-simple` — انگلیسی بنیادین: زمان گذشته ساده — دیروز چه کار کردی؟
- `found1406-en-14-reading` — انگلیسی بنیادین: خواندن متن کوتاه انگلیسی با ترجمه
- `found1406-en-15-intonation` — انگلیسی بنیادین: تلفظ و آهنگ جمله — صدای جمله بالا می‌رود یا پایین؟
- `found1406-en-16-vocab-8` — انگلیسی بنیادین: واژگان ۸ — خدمات و سلامت و آسیب‌ها
- `found1406-en-17-future-compare` — انگلیسی بنیادین: آینده ساده و مقایسه صفت‌ها — خواهم رفت، بلندتر است
- `found1406-math-21-statistics-1` — ریاضی بنیادین: آمار ۱ — خواندن جدول و نمودار
- `found1406-math-22-statistics-2` — ریاضی بنیادین: آمار ۲ — میانگین، میانه، مد به زبان ساده
- `found1406-math-23-probability-1` — ریاضی بنیادین: احتمال مقدماتی — شانس چقدر است؟

</details>

<details><summary><code>FoundationsF8Completion1406.kt</code> — 8</summary>

- `found1406-soc-01-maps` — بنیادین جغرافیا: نقشه‌خوانی و جهت‌یابی — شمال کجاست؟
- `found1406-soc-02-earth-motions` — بنیادین جغرافیا: کره زمین — حرکات زمین و فصل‌ها
- `found1406-soc-03-climate` — بنیادین جغرافیا: آب‌وهوا و اقلیم ایران به زبان ساده
- `found1406-soc-04-population` — بنیادین جغرافیا: جمعیت و منابع آب و خاک
- `found1406-soc-05-timeline` — بنیادین تاریخ: خط زمانی تاریخ — چطور تاریخ را بخوانیم؟
- `found1406-soc-06-ancient-iran` — بنیادین تاریخ: ایران باستان به زبان ساده — از هخامنشی تا ساسانی
- `found1406-soc-07-islam-iran` — بنیادین تاریخ: اسلام و ایران — از حرا تا صفویه به زبان ساده
- `found1406-soc-11-economy-basics` — بنیادین اقتصاد: اقتصاد پایه — تولید، مصرف، بهره‌وری

</details>

<details><summary><code>FoundationsF9Completion1406.kt</code> — 6</summary>

- `found1406-soc-08-modern-iran` — بنیادین تاریخ ۸: ایران معاصر به زبان ساده — از مشروطه تا انقلاب
- `found1406-soc-09-rights-law` — بنیادین جامعه‌شناسی ۹: حق، قانون و دولت به زبان ساده
- `found1406-soc-10-culture-identity` — بنیادین جامعه‌شناسی ۱۰: فرهنگ، هویت و خانواده به زبان ساده
- `methods1406-08-pomodoro` — بنیادین روش مطالعه ۸: پومودورو و تمرکز — از صفر
- `methods1406-09-summary-mindmap` — بنیادین روش مطالعه ۹: خلاصه‌نویسی و نقشه ذهنی — از صفر
- `methods1406-10-sleep-energy` — بنیادین روش مطالعه ۱۰: خواب، انرژی و برنامه روزانه — از صفر

</details>

<details><summary><code>FoundationsMathPersian1406.kt</code> — 4</summary>

- `found1406-farsi-01-alphabet-reading` — فارسی پایه ۱ (دبستان): الفبا و خواندن — از صفر مطلق
- `found1406-farsi-02-sentence-grammar` — فارسی پایه ۲ (دبستان): جمله، اسم و فعل — از صفر مطلق
- `found1406-math-01-add-subtract` — ریاضی پایه ۱ (دبستان): جمع و تفریق — از صفر مطلق
- `found1406-math-02-multiplication-fractions` — ریاضی پایه ۲ (دبستان): جدول ضرب و کسرهای ساده — از صفر مطلق

</details>

<details><summary><code>Full100PercentCoverage1406.kt</code> — 12</summary>

- `elem1-negaresh-01-loh-dastvarzi` — نگارش پایه اول دبستان — بخش ۱: لوحه‌نگاری، مدادگیری درست و خطوط پایه
- `elem1-negaresh-02-neshaneh-1` — نگارش پایه اول دبستان — بخش ۲: نگارش نشانه‌های آغازین (آ ا تا ن)
- `elem1-negaresh-03-neshaneh-2` — نگارش پایه اول دبستان — بخش ۳: نگارش نشانه‌های میانی (ای تا ل)
- `elem1-negaresh-04-neshaneh-3` — نگارش پایه اول دبستان — بخش ۴: نشانه‌های پایانی و حروف هم‌آوا (ج تا ظ)
- `elem1-negaresh-05-sentence-copy` — نگارش پایه اول دبستان — بخش ۵: ترکیب‌سازی، جمله‌نویسی ساده و رونویسی خوانا
- `elem1-negaresh-06-dictation-review` — نگارش پایه اول دبستان — بخش ۶: املا، نشانه‌گذاری پایه و تمرین‌های جمع‌بندی
- `elem6-karfan-01-computer-typing` — کار و فناوری پایه ششم — پودمان ۱: کار با رایانه، واژه‌پرداز و ایمنی دیجیتال
- `elem6-karfan-02-algorithm-scratch` — کار و فناوری پایه ششم — پودمان ۲: الگوریتم، فلوچارت و برنامه‌نویسی اسکرچ
- `elem6-karfan-03-tools-safety-craft` — کار و فناوری پایه ششم — پودمان ۳: کار با ابزار، ایمنی کارگاه و ساخت سازه
- `elem6-karfan-04-plants-nutrition` — کار و فناوری پایه ششم — پودمان ۴: پرورش گیاهان و تغذیهٔ سالم
- `elem6-karfan-05-sewing-home-skills` — کار و فناوری پایه ششم — پودمان ۵: دوخت ساده، نگهداری پوشاک و مهارت‌های خانه
- `elem6-karfan-06-project-budget` — کار و فناوری پایه ششم — پودمان ۶: پروژهٔ گروهی، کارآفرینی ساده و مدیریت بودجه

</details>

<details><summary><code>GapFamilyBoysPart1Completion1406.kt</code> — 8</summary>

- `gap-fam-01` — مدیریت خانواده درس ۱: هویت و آرمان
- `gap-fam-02` — مدیریت خانواده درس ۲: آزادی و میل
- `gap-fam-03` — مدیریت خانواده درس ۳: دوستی‌های مختلط
- `gap-fam-04` — مدیریت خانواده درس ۴: عقل و آزادی
- `gap-fam-05` — مدیریت خانواده درس ۵: حیا و بی‌اعتنایی
- `gap-fam-06` — مدیریت خانواده درس ۶: خویشتن‌داری
- `gap-fam-07` — مدیریت خانواده درس ۷: احساس گناه
- `gap-fam-08` — مدیریت خانواده درس ۸: قطع رابطه

</details>

<details><summary><code>GapFamilyBoysPart2Completion1406.kt</code> — 7</summary>

- `gap-fam-09` — مدیریت خانواده درس 9: اصول تعامل دو جنس
- `gap-fam-10` — مدیریت خانواده درس 10: رابطهٔ عمیق و صمیمی زن و مرد
- `gap-fam-11` — مدیریت خانواده درس 11: نامزدی
- `gap-fam-12` — مدیریت خانواده درس 12: پختگی عقلی
- `gap-fam-13` — مدیریت خانواده درس 13: پختگی اجتماعی 1
- `gap-fam-14` — مدیریت خانواده درس 14: پختگی اجتماعی 2
- `gap-fam-15` — مدیریت خانواده درس 15: پختگی اقتصادی

</details>

<details><summary><code>GapFamilyBoysPart3Completion1406.kt</code> — 7</summary>

- `gap-fam-16` — مدیریت خانواده درس 16: پختگی عاطفی
- `gap-fam-17` — مدیریت خانواده درس 17: انعطاف و مثبت‌نگری
- `gap-fam-18` — مدیریت خانواده درس 18: مهارت حل اختلاف
- `gap-fam-19` — مدیریت خانواده درس 19: انگیزه‌ها و معیارهای انتخاب همسر
- `gap-fam-20` — مدیریت خانواده درس 20: زن زندگی
- `gap-fam-21` — مدیریت خانواده درس 21: همتایی
- `gap-fam-22` — مدیریت خانواده درس 22: شیوه‌های آشنایی برای ازدواج

</details>

<details><summary><code>GapFamilyGirlsCompletion1406.kt</code> — 10</summary>

- `gap-famg-01` — مدیریت خانواده دختران صحنه ۱: زندگی با طعم دخترانه
- `gap-famg-02` — مدیریت خانواده دختران صحنه ۲: زندگی با طعم رضایت
- `gap-famg-03` — مدیریت خانواده دختران صحنه ۳: زندگی با طعم تردید
- `gap-famg-04` — مدیریت خانواده دختران صحنه ۴: زندگی با طعم پختگی
- `gap-famg-05` — مدیریت خانواده دختران صحنه ۵: زندگی با طعم پشیمانی
- `gap-famg-06` — مدیریت خانواده دختران صحنه ۶: زندگی با طعم آرامش
- `gap-famg-07` — مدیریت خانواده دختران صحنه ۷: زندگی با طعم انتخاب
- `gap-famg-08` — مدیریت خانواده دختران صحنه ۸: زندگی با چاشنی اختلاف
- `gap-famg-09` — مدیریت خانواده دختران صحنه ۹: زندگی با طعم مهربانی
- `gap-famg-10` — مدیریت خانواده دختران صحنه ۱۰: زندگی با طعم مسئولیت

</details>

<details><summary><code>GapKarafariniPart1Completion1406.kt</code> — 8</summary>

- `gap-kar-01` — کارگاه کارآفرینی بخش ۱: تیم‌سازی
- `gap-kar-02` — کارگاه کارآفرینی بخش ۲: کار تیمی موفق
- `gap-kar-03` — کارگاه کارآفرینی بخش ۳: تقویت کار تیمی
- `gap-kar-04` — کارگاه کارآفرینی بخش ۴: حل مسئله
- `gap-kar-05` — کارگاه کارآفرینی بخش ۵: هدف‌گذاری و تصمیم‌گیری
- `gap-kar-06` — کارگاه کارآفرینی بخش ۶: خودشناسی
- `gap-kar-07` — کارگاه کارآفرینی بخش ۷: طراحی مسیر شغلی (قسمت اول): کارگاه توسعهٔ شخصی
- `gap-kar-08` — کارگاه کارآفرینی بخش ۸: طراحی مسیر شغلی (قسمت دوم): شناسایی ارزش‌ها و نیازها

</details>

<details><summary><code>GapKarafariniPart2Completion1406.kt</code> — 8</summary>

- `gap-kar-09` — کارگاه کارآفرینی بخش 9: طراحی مسیر شغلی (قسمت سوم) — مهارت‌ها، استعدادها، علایق و جمع‌بندی
- `gap-kar-10` — کارگاه کارآفرینی بخش 10: تفکر — فکر کردن یعنی چه و چطور درست فکر کنیم
- `gap-kar-11` — کارگاه کارآفرینی بخش 11: تفکر خلاق (واگرا) — از یک نقطه به چند راه رفتن
- `gap-kar-12` — کارگاه کارآفرینی بخش 12: توسعهٔ خلاقیت فردی — خلاقیت را می‌شود تمرین داد
- `gap-kar-13` — کارگاه کارآفرینی بخش 13: توسعهٔ خلاقیت تیمی — فکرها روی هم سوار می‌شوند
- `gap-kar-14` — کارگاه کارآفرینی بخش 14: تشخیص فرصت، ایده‌پردازی و ارزیابی ایده — اول فرصت را ببین، بعد ای
- `gap-kar-15` — کارگاه کارآفرینی بخش 15: ایده‌یابی، ساختن ایده و الگوبرداری — ایده را پیدا کن، بساز، از نم
- `gap-kar-16` — کارگاه کارآفرینی بخش 16: نوآوری و تریز — ایده را به کار واقعی برسان، با روش حل مسئله

</details>

<details><summary><code>GapKarafariniPart3Completion1406.kt</code> — 8</summary>

- `gap-kar-17` — کارگاه کارآفرینی بخش ۱۷: سنجش کارآفرینی
- `gap-kar-18` — کارگاه کارآفرینی بخش ۱۸: تعیین نوع کسب‌وکار
- `gap-kar-19` — کارگاه کارآفرینی بخش ۱۹: مدل کسب‌وکار (قسمت یکم): مشتری‌شناسی
- `gap-kar-20` — کارگاه کارآفرینی بخش ۲۰: مدل کسب‌وکار (قسمت دوم): طراحی ارزش پیشنهادی
- `gap-kar-21` — کارگاه کارآفرینی بخش ۲۱: مدل کسب‌وکار (قسمت سوم): تعیین کانال توزیع
- `gap-kar-22` — کارگاه کارآفرینی بخش ۲۲: مدل کسب‌وکار (قسمت چهارم): ارتباط با مشتریان
- `gap-kar-23` — کارگاه کارآفرینی بخش ۲۳: مدل کسب‌وکار (قسمت پنجم): درآمدزایی
- `gap-kar-24` — کارگاه کارآفرینی بخش ۲۴: مدل کسب‌وکار (قسمت ششم): منبع‌یابی

</details>

<details><summary><code>GapKarafariniPart4Completion1406.kt</code> — 8</summary>

- `gap-kar-25` — کارگاه کارآفرینی بخش ۲۵: مدل کسب‌وکار (قسمت هفتم): فعالیت‌های کلیدی
- `gap-kar-26` — کارگاه کارآفرینی بخش ۲۶: مدل کسب‌وکار (قسمت هشتم): شریک‌یابی
- `gap-kar-27` — کارگاه کارآفرینی بخش ۲۷: مدل کسب‌وکار (قسمت نهم): برآورد هزینه
- `gap-kar-28` — کارگاه کارآفرینی بخش ۲۸: طرح کسب‌وکار
- `gap-kar-29` — کارگاه کارآفرینی بخش ۲۹: نگارش طرح (قسمت یکم): معرفی کسب‌وکار، تهیهٔ برنامهٔ سر و سامان دا
- `gap-kar-30` — کارگاه کارآفرینی بخش ۳۰: نگارش طرح (قسمت دوم): تهیهٔ برنامهٔ بازار و بازاریابی
- `gap-kar-31` — کارگاه کارآفرینی بخش ۳۱: نگارش طرح (قسمت سوم): تهیهٔ برنامهٔ تولید (ساخت کالا یا ارائهٔ خد
- `gap-kar-32` — کارگاه کارآفرینی بخش ۳۲: نگارش طرح (قسمت چهارم): تهیهٔ برنامهٔ مالی و زمان‌بندی

</details>

<details><summary><code>GapResanehPart1Completion1406.kt</code> — 7</summary>

- `gap-res-01` — سواد رسانه‌ای درس ۱: مسابقهٔ رسانه‌ها با زمان
- `gap-res-02` — سواد رسانه‌ای درس ۲: پیام همبرگری
- `gap-res-03` — سواد رسانه‌ای درس ۳: پنجگانهٔ سواد رسانه‌ای
- `gap-res-04` — سواد رسانه‌ای درس ۴: تصاویر بی‌طرف نیستند!
- `gap-res-05` — سواد رسانه‌ای درس ۵: از بازنمایی تا کلیشه
- `gap-res-06` — سواد رسانه‌ای درس ۶: فنون اقناع (۱)
- `gap-res-07` — سواد رسانه‌ای درس ۷: فنون اقناع (۲)

</details>

<details><summary><code>GapResanehPart2Completion1406.kt</code> — 7</summary>

- `gap-res-08` — سواد رسانه‌ای درس ۸: مهندسان پیام — پیام رسانه‌ای ساخته می‌شود، خودبه‌خود نیست
- `gap-res-09` — سواد رسانه‌ای درس ۹: بازی‌گردانان بزرگ — چه کسانی پشت رسانه‌ها هستند؟
- `gap-res-10` — سواد رسانه‌ای درس ۱۰: دروازه‌بانی خبر — هر خبری از دروازه رد نمی‌شود
- `gap-res-11` — سواد رسانه‌ای درس ۱۱: مخاطب خاص! — هر پیام برای یک مخاطب مشخص ساخته می‌شود
- `gap-res-12` — سواد رسانه‌ای درس ۱۲: مخاطب فعال یا منفعل! — تو پیام را می‌بلعی یا می‌جویی؟
- `gap-res-13` — سواد رسانه‌ای درس ۱۳: مخاطب، بی‌مخاطب! — پیام بدون مخاطب، پیام نیست
- `gap-res-14` — سواد رسانه‌ای درس ۱۴: هر چیز که در جستن آنی، آنی — رسانه و سبک زندگی

</details>

<details><summary><code>GapResanehPart3Completion1406.kt</code> — 7</summary>

- `gap-res-15` — سواد رسانه‌ای درس ۱۵: کلیشهٔ بدن
- `gap-res-16` — سواد رسانه‌ای درس ۱۶: بازی زندگی است
- `gap-res-17` — سواد رسانه‌ای درس ۱۷: زندگی دوم
- `gap-res-18` — سواد رسانه‌ای درس ۱۸: علیه اخبار جعلی
- `gap-res-19` — سواد رسانه‌ای درس ۱۹: مراقب اضافه بار باشید!
- `gap-res-20` — سواد رسانه‌ای درس ۲۰: من از رسانه‌ها هوشمندانه استفاده می‌کنم
- `gap-res-21` — سواد رسانه‌ای درس ۲۱: اخلاق رسانه‌ای

</details>

<details><summary><code>Grade10DefaFull1406.kt</code> — 14</summary>

- `defa10-l01-amniyat-va-tahdid` — آمادگی دفاعی دهم، درس ۱: امنیت و تهدیدها
- `defa10-l02-defa-va-arzeshha` — آمادگی دفاعی دهم، درس ۲: دفاع و بازدارندگی
- `defa10-l03-enghelab-va-doshmanan` — آمادگی دفاعی دهم، درس ۳: انقلاب اسلامی و دشمنان آن
- `defa10-l04-defa-moghaddas-1` — آمادگی دفاعی دهم، درس ۴: دفاع مقدس (۱) — آغاز تجاوز و مقاومت
- `defa10-l05-defa-moghaddas-2` — آمادگی دفاعی دهم، درس ۵: دفاع مقدس (۲) — عملیات‌های بزرگ و پایان جنگ
- `defa10-l06-eghtedar-defaee` — آمادگی دفاعی دهم، درس ۶: اقتدار دفاعی و خودکفایی علمی
- `defa10-l07-padafand-gheire-amel` — آمادگی دفاعی دهم، درس ۷: پدافند غیرعامل
- `defa10-l08-jang-narm` — آمادگی دفاعی دهم، درس ۸: جنگ نرم و سواد رسانه‌ای
- `defa10-l09-basij-va-javanan` — آمادگی دفاعی دهم، درس ۹: بسیج و نقش جوانان در سازندگی
- `defa10-l10-hefazat-sayberi` — آمادگی دفاعی دهم، درس ۱۰: حفاظت از اطلاعات و امنیت سایبری
- `defa10-l11-modiriyat-bohran` — آمادگی دفاعی دهم، درس ۱۱: مدیریت بحران و حوادث غیرمترقبه
- `defa10-l12-komak-avaliye-aslahe` — آمادگی دفاعی دهم، درس ۱۲: کمک‌های اولیه و ایمنی اسلحه‌شناسی
- `defa10-practice-01-l01-06` — تمرین‌های کتاب درسی — آمادگی دفاعی دهم (درس ۱ تا ۶: امنیت، انقلاب و دفاع مقدس)
- `defa10-practice-02-l07-12` — تمرین‌های کتاب درسی — آمادگی دفاعی دهم (درس ۷ تا ۱۲: پدافند، سایبری، بحران و امداد)

</details>

<details><summary><code>Grade12HealthAndIdentityFull1406.kt</code> — 11</summary>

- `hoviyat12-final20-comparative-bank` — جمع‌بندی طلایی نمره ۲۰ نهایی هویت اجتماعی (دوازدهم): مقایسهٔ کلیدی همهٔ ۱۰ درس
- `hoviyat12-l01-what-is-identity` — درس ۱ هویت اجتماعی (دوازدهم): چیستی هویت و نسبت هویت فردی با هویت اجتماعی
- `hoviyat12-l02-ascribed-achieved-dimensions` — درس ۲ هویت اجتماعی (دوازدهم): ابعاد هویت (انتسابی/اکتسابی و ثابت/متغیر)
- `hoviyat12-l03-social-mobility` — درس ۳ هویت اجتماعی (دوازدهم): تحول هویت و تحرک اجتماعی (افقی، عمودی، باز و بسته)
- `hoviyat12-l04-identity-reproduction` — درس ۴ هویت اجتماعی (دوازدهم): بازتولید هویت و نهادهای جامعه‌پذیری
- `hoviyat12-l05-iranian-identity-layers` — درس ۵ هویت اجتماعی (دوازدهم): هویت ایرانی و لایه‌های تاریخی و فرهنگی آن
- `hoviyat12-l06-islamic-iranian-synthesis` — درس ۶ هویت اجتماعی (دوازدهم): پیوند ایران و اسلام و نقد رویکردهای یک‌سویه
- `hoviyat12-l07-colonialism-identity-crisis` — درس ۷ هویت اجتماعی (دوازدهم): مواجهه با غرب، استعمار و بحران هویت (خودباختگی و تحجر)
- `hoviyat12-l08-islamic-awakening-revolution` — درس ۸ هویت اجتماعی (دوازدهم): بیداری اسلامی، بازگشت به خویشتن و انقلاب اسلامی
- `hoviyat12-l09-globalization-vs-globalism` — درس ۹ هویت اجتماعی (دوازدهم): جهانی شدن، جهانی‌سازی و چالش‌های هویتی
- `hoviyat12-l10-media-and-protecting-identity` — درس ۱۰ هویت اجتماعی (دوازدهم): رسانه‌ها، فضای مجازی و راهبردهای حفظ و تقویت هویت

</details>

<details><summary><code>GrandComprehensiveCurriculum1405.kt</code> — 6</summary>

- `hoviyat_01_action_phenomena` — کنش اجتماعی و پدیده‌های اجتماعی (فصل ۱ دوازدهم)
- `hoviyat_02_society_culture` — جامعه و فرهنگ، هویت فردی و اجتماعی (فصل ۲ دوازدهم)
- `hoviyat_03_reproduction_changes` — تحولات هویتی و هویت ایرانی-اسلامی (فصل ۳ و ۴ دوازدهم)
- `negaresh_01_grade10_objective_subjective` — نوشته‌های عینی و ذهنی و شیوه‌های سنجش و مقایسه (نگارش دهم)
- `negaresh_02_grade12_final_20_templates` — قالب‌های آماده برای نمره ۲۰ امتحان نهایی نگارش ۳ (دوازدهم)
- `study_04_feynman_technique_deep_mastery` — تکنیک فاینمن و بازیابی فعال برای تثبیت ۱۰۰٪ دروس انسانی

</details>

<details><summary><code>HealthEnvironmentPracticeCompletion1406.kt</code> — 3</summary>

- `moh-practice-01-water` — انسان و محیط زیست — درس ۱: آب، سرچشمه زندگی — تمرین‌های کتاب
- `moh-practice-02-soil-air` — انسان و محیط زیست — درس ۲ و ۳: خاک، بستر زندگی و هوا، نفس زندگی — تمرین‌های کتاب
- `moh-practice-03-energy-waste-biodiversity-tourism` — انسان و محیط زیست — درس ۴ تا ۷: انرژی، زباله، تنوع زیستی و گردشگری — تمرین‌های کتاب

</details>

<details><summary><code>HealthMediaEnvironmentCompletion1406.kt</code> — 3</summary>

- `moh1406-01-water-air` — درس ۱ و ۳ محیط زیست (یازدهم): آب و هوا — دو نعمت در خطر
- `moh1406-02-soil` — درس ۲ محیط زیست (یازدهم): خاک — هزار سال برای یک وجب خاک
- `res1406-01-media-message` — فصل ۳ سواد رسانه‌ای (دهم): پیام، بازنمایی و رمزگان — رسانه واقعیت را چطور نشان می‌دهد؟

</details>

<details><summary><code>HighSchoolCoreCompletion1406.kt</code> — 6</summary>

- `neg1-01-tosif-moshahdeh` — نگارش دهم، درس ۱: توصیف و مشاهدهٔ دقیق (جاندار و بی‌جان)
- `neg1-02-masal-nevisi` — نگارش دهم، درس ۲: مثل‌نویسی و بسط ضرب‌المثل
- `neg1-03-fehrest-nevisi` — نگارش دهم، درس ۳: نوشتن با فهرست و پرورش موضوع
- `neg1-04-sanjesh-moghayeseh` — نگارش دهم، درس ۴: سنجش و مقایسه
- `neg1-05-hekayat-negari` — نگارش دهم، درس ۵: حکایت‌نگاری و بازآفرینی حکایت
- `neg1-06-khatereh-bazgardani` — نگارش دهم، درس ۶: خاطره‌نویسی و بازگردانی شعر به نثر

</details>

<details><summary><code>HighSchoolFinalAndMiddleQuranCompletion1406.kt</code> — 5</summary>

- `mid7-quran-01-tajvid-vaqf` — قرآن هفتم متوسطه اول: قواعد روخوانی، وقف و ابتدا و پیام‌های سوره بقره و آل‌عمران
- `mid8-quran-01-qalqalah-mad` — قرآن هشتم متوسطه اول: قواعد حروف ناخوانا، مد و قلقله + مفاهیم سوره انعام و اعراف
- `mid9-quran-01-noon-saken-rules` — قرآن نهم متوسطه اول: احکام نون ساکنه و تنوین (اظهار، ادغام، اقلاب، اخفا)
- `mohit11-01-water-soil-air` — انسان و محیط زیست یازدهم، فصل‌های ۱ تا ۳: آب، خاک و هوای پاک
- `mohit11-02-biodiversity-waste-tourism` — انسان و محیط زیست یازدهم، فصل‌های ۴ تا ۷: تنوع زیستی، انرژی پاک، پسماند و گردشگری پایدار

</details>

<details><summary><code>HighSchoolFinalStandalone100Percent1406.kt</code> — 2</summary>

- `neg1-07-gozaresh-va-nameh` — نگارش دهم، درس ۷: گزارش‌نویسی دقیق و آیین نامه‌نگاری (رسمی و دوستانه)
- `neg1-08-vireshe-va-monazereh` — نگارش دهم، درس ۸: ویرایش متن، نشانه‌گذاری و نگارش گفت‌وگو و مناظره

</details>

<details><summary><code>HighSchoolMissingPracticesPart1_1406.kt</code> — 2</summary>

- `hoviyat-practice-01-l01-05` — تمرین‌های کتاب درسی — هویت اجتماعی دوازدهم (درس ۱ تا ۵: چیستی هویت، ابعاد و لایه‌های ایران
- `hoviyat-practice-02-l06-10` — تمرین‌های کتاب درسی — هویت اجتماعی دوازدهم (درس ۶ تا ۱۰: ایران-اسلام، استعمار، جهانی‌شدن و

</details>

<details><summary><code>HighSchoolMissingPracticesPart2_1406.kt</code> — 3</summary>

- `media-practice-04-resaneh10` — تمرین‌های کتاب درسی — تفکر و سواد رسانه‌ای دهم: رژیم مصرف، بازنمایی و پیام رسانه‌ای
- `media-practice-05-karafarini10` — تمرین‌های کتاب درسی — کارگاه کارآفرینی و تولید دهم: ایده‌پردازی، تیم‌سازی و طرح کسب‌وکار
- `media-practice-06-family12` — تمرین‌های کتاب درسی — مدیریت خانواده و سبک زندگی دوازدهم: ارتباط مؤثر، انتخاب همسر و اقتصا

</details>

<details><summary><code>MasteryEncyclopedia1405.kt</code> — 5</summary>

- `hoviyat_master_grade12_final20` — بانک جامع سوالات قطعی و جداول مقایسه‌ای هویت اجتماعی دوازدهم (فصل ۱ تا ۶ کامل)
- `negaresh_master_10_11_12_complete` — آموزش گام‌به‌گام نگارش ۱، ۲ و ۳: مثل‌نویسی، حکایت‌نگاری، بازآفرینی، زندگینامه و انشای استد
- `study_01_feynman_active_recall_leitner` — روش‌های علمی یادگیری جهانی: تکنیک فاینمن، بازیابی فعال (Active Recall) و مرور فاصله‌دار
- `study_02_cornell_mindmap_speed_reading` — خلاصه‌نویسی به روش کرنل (Cornell)، نقشه ذهنی (Mind Map)، رمزگردانی دوگانه و تندخوانی
- `study_03_konkoor_test_strategy_final20` — مهندسی جلسه کنکور و امتحان نهایی: تکنیک ضربدر و منها، زمان‌های نقصانی، رد گزینه و فرمول ۲۰

</details>

<details><summary><code>MathAndStatsCurriculum.kt</code> — 2</summary>

- `math_00_elementary_school` — (پایه صفر): جدول ضرب، ساده‌سازی کسرها و اولویت عملیات
- `math_01_signs_fractions` — قانون علامت‌ها و عملیات کسرها (پیش‌نیاز دهم تا دوازدهم)

</details>

<details><summary><code>MiddleGrade7PracticeCompletion1406.kt</code> — 23</summary>

- `mid7-practice-01-farsi01-zang-afarinesh` — تمرین درس ۱ فارسی هفتم: زنگ آفرینش
- `mid7-practice-02-farsi07-elm-zendegani` — تمرین درس ۷ فارسی هفتم: علم زندگانی
- `mid7-practice-03-farsi-ravankhani` — تمرین روان‌خوانی فارسی هفتم: چرا زبان فارسی را دوست دارم؟
- `mid7-practice-04-negaresh03-tabaghebandi` — تمرین درس ۳ نگارش هفتم: طبقه‌بندی موضوع
- `mid7-practice-05-negaresh05-body-paragraphs` — تمرین درس ۵ نگارش هفتم: بندهای بخش میانی (بدنه)
- `mid7-practice-06-math02-integers` — تمرین فصل ۲ ریاضی هفتم: عددهای صحیح
- `mid7-practice-07-math03-algebra-equation` — تمرین فصل ۳ ریاضی هفتم: جبر و معادله
- `mid7-practice-08-math07-power-root` — تمرین فصل ۷ ریاضی هفتم: توان و جذر
- `mid7-practice-09-science02-measurement` — تمرین فصل ۲ علوم هفتم: اندازه‌گیری در علوم و ابزارهای آن
- `mid7-practice-10-science03-atoms` — تمرین فصل ۳ علوم هفتم: اتم‌ها الفبای مواد
- `mid7-practice-11-science08-energy` — تمرین فصل ۸ علوم هفتم: انرژی و تبدیل‌های آن
- `mid7-practice-12-arabic01-alphabet` — تمرین درس ۱ عربی هفتم: الحروف العربیة
- `mid7-practice-13-arabic11-kam-numbers` — تمرین درس ۱۱ عربی هفتم: کَم و عددهای اصلی ۱ تا ۱۲
- `mid7-practice-14-english01-my-name` — تمرین درس ۱ انگلیسی هفتم: My Name (نام من)
- `mid7-practice-15-english04-my-family` — تمرین درس ۴ انگلیسی هفتم: My Family (خانواده من)
- `mid7-practice-16-social03-why-rules` — تمرین درس ۳ مطالعات هفتم: چرا به مقررات و قوانین نیاز داریم؟
- `mid7-practice-17-social11-climate` — تمرین درس ۱۱ مطالعات هفتم: تنوع آب و هوای ایران
- `mid7-practice-18-social19-aryaiha` — تمرین درس ۱۹ مطالعات هفتم: آریایی‌ها و تشکیل حکومت قدرتمند در ایران
- `mid7-practice-19-payam02-esteanat` — تمرین درس ۲ پیام‌های آسمان هفتم: استعانت از خداوند
- `mid7-practice-20-payam10-sotoun-din` — تمرین درس ۱۰ پیام‌های آسمان هفتم: ستون دین
- `mid7-practice-21-karfan06-programming` — تمرین پودمان ۶ کار و فناوری هفتم: برنامه‌نویسی (پایتون)
- `mid7-practice-22-tafakkor02-sekke-tala` — تمرین فعالیت سکه طلا: تفکر و سبک زندگی هفتم
- `mid7-practice-23-honar15-naghsh-hendesi` — تمرین فرهنگ و هنر هفتم: نقش هندسی و طراحی سنتی

</details>

<details><summary><code>MiddleGrade8PracticeCompletion1406.kt</code> — 23</summary>

- `mid8-practice-01-farsi-01-03` — تمرین فارسی هشتم فصل ۱: «پیش از این‌ها»، «صورتگر ماهر»، «ارمغان ایران»
- `mid8-practice-02-farsi-07-08` — تمرین فارسی هشتم درس ۷ و ۸: «آداب نیکان» و «آزادگی»
- `mid8-practice-03-farsi-09-10` — تمرین فارسی هشتم درس ۹ و ۱۰: «نوجوان باهوش» و «قلم سحرآمیز»
- `mid8-practice-04-negaresh-01-03` — تمرین نگارش هشتم درس ۱ تا ۳: نقشه ذهنی، افکار و گفتار، ببینیم و بنویسیم
- `mid8-practice-05-math-01` — تمرین ریاضی هشتم فصل ۱: عددهای صحیح و گویا
- `mid8-practice-06-math-02` — تمرین ریاضی هشتم فصل ۲: عددهای اول
- `mid8-practice-07-math-04` — تمرین ریاضی هشتم فصل ۴: جبر و معادله
- `mid8-practice-08-math-07` — تمرین ریاضی هشتم فصل ۷: توان و جذر
- `mid8-practice-09-science-01` — تمرین علوم هشتم فصل ۱: مخلوط و جداسازی مواد
- `mid8-practice-10-science-03` — تمرین علوم هشتم فصل ۳: از درون اتم چه خبر
- `mid8-practice-11-science-09-10` — تمرین علوم هشتم فصل ۹ و ۱۰: الکتریسیته و مغناطیس
- `mid8-practice-12-arabic-02-03` — تمرین عربی هشتم درس ۲ و ۳: اهمیت زبان عربی و شغل تو در آینده
- `mid8-practice-13-arabic-04-05` — تمرین عربی هشتم درس ۴ و ۵: تجربه تازه و دوستی
- `mid8-practice-14-english-01-02` — تمرین انگلیسی هشتم درس ۱ و ۲: ملیت من (My Nationality) و هفته من (My Week)
- `mid8-practice-15-english-03-04` — تمرین انگلیسی هشتم درس ۳ و ۴: توانایی‌های من (My Abilities) و سلامت من (My Health)
- `mid8-practice-16-social-01-04` — تمرین مطالعات هشتم درس ۱ تا ۴: تعاون و دولت
- `mid8-practice-17-social-09-12` — تمرین مطالعات هشتم درس ۹ تا ۱۲: ظهور اسلام و عصر طلایی
- `mid8-practice-18-social-17-20` — تمرین مطالعات هشتم درس ۱۷ تا ۲۰: آسیا و جنوب‌غربی آسیا
- `mid8-practice-19-payam-01-03` — تمرین پیام‌های آسمان هشتم درس ۱ تا ۳: آفرینش، عفو و همه چیز در دست تو
- `mid8-practice-20-payam-08-10` — تمرین پیام‌های آسمان هشتم درس ۸ تا ۱۰: نشان ارزشمندی، تدبیر زندگانی، دو سرمایه گرانبها
- `mid8-practice-21-karfan-01-02` — تمرین کار و فناوری هشتم پودمان ۱ و ۲: شهروند الکترونیکی ۱ و ۲
- `mid8-practice-22-tafakkor-01-05` — تمرین تفکر هشتم فعالیت‌های ۱ تا ۵: زیبایی، نقاشی شاهزاده خانم، پروژه، راه رهایی، طرح سؤال 
- `mid8-practice-23-honar-01-04` — تمرین فرهنگ و هنر هشتم درس ۱ تا ۴: طراحی دوبعدی و سه‌بعدی، طراحی ذهنی از پرندگان، بناها، ت

</details>

<details><summary><code>MiddleGrade9PracticeCompletion1406.kt</code> — 30</summary>

- `mid9-practice-01-farsi-01-afarinesh` — تمرین درس ۱ فارسی نهم: آفرینش همه تنبیه خداوند دل است — تمرین
- `mid9-practice-02-farsi-07-partow-omid` — تمرین درس ۷ فارسی نهم: پرتو امید — تمرین
- `mid9-practice-03-farsi-12-payamavar-rahmat` — تمرین درس ۱۲ فارسی نهم: پیام‌آور رحمت — تمرین
- `mid9-practice-04-negaresh-02-vazheha` — تمرین درس ۲ نگارش نهم: واژه‌ها را بشناسیم، گزینش کنیم و به کار بگیریم — تمرین
- `mid9-practice-05-negaresh-08-editing` — تمرین درس ۸ نگارش نهم: نوشته را ویرایش کنیم — تمرین
- `mid9-practice-06-math-01-sets` — تمرین فصل ۱ ریاضی نهم: مجموعه‌ها — تمرین
- `mid9-practice-07-math-02-real-numbers` — تمرین فصل ۲ ریاضی نهم: عددهای حقیقی — تمرین
- `mid9-practice-08-math-04-powers-roots` — تمرین فصل ۴ ریاضی نهم: توان و ریشه — تمرین
- `mid9-practice-09-math-06-linear-equations` — تمرین فصل ۶ ریاضی نهم: خط و معادله‌های خطی — تمرین
- `mid9-practice-10-science-02-atoms-behavior` — تمرین فصل ۲ علوم نهم: رفتار اتم‌ها با یکدیگر — تمرین
- `mid9-practice-11-science-04-motion` — تمرین فصل ۴ علوم نهم: حرکت چیست؟ — تمرین
- `mid9-practice-12-science-08-pressure` — تمرین فصل ۸ علوم نهم: فشار و آثار آن — تمرین
- `mid9-practice-13-science-15-living-together` — تمرین فصل ۱۵ علوم نهم: با هم زیستن — تمرین
- `mid9-practice-14-arabic-03-friendship-bridge` — تمرین درس ۳ عربی نهم: جسر الصداقة (پل دوستی) — تمرین
- `mid9-practice-15-arabic-05-hope` — تمرین درس ۵ عربی نهم: الرجاء (امید) — تمرین
- `mid9-practice-16-arabic-08-taxi-dialogue` — تمرین درس ۸ عربی نهم: حوار بین الزائر و سائق سیارة الأجرة — تمرین
- `mid9-practice-17-english-01-personality` — تمرین درس ۱ انگلیسی نهم: Personality (شخصیت) — تمرین
- `mid9-practice-18-english-06-health` — تمرین درس ۶ انگلیسی نهم: Health and Injuries (سلامتی و آسیب‌ها) — تمرین
- `mid9-practice-19-social-02-earth-movements` — تمرین درس ۲ مطالعات نهم: حرکات زمین — تمرین
- `mid9-practice-20-social-10-safavid-society` — تمرین درس ۱۰ مطالعات نهم: اوضاع اجتماعی، اقتصادی، علمی و فرهنگی ایران در عصر صفوی — تمرین
- `mid9-practice-21-social-23-productivity` — تمرین درس ۲۳ مطالعات نهم: بهره‌وری چیست؟ — تمرین
- `mid9-practice-22-payam-06-vozu-ghosl-tayammom` — تمرین درس ۶ پیام‌های آسمان نهم: وضو، غسل و تیمم — تمرین
- `mid9-practice-23-payam-10-masouliat-hamegani` — تمرین درس ۱۰ پیام‌های آسمان نهم: مسئولیت همگانی — تمرین
- `mid9-practice-24-karfan-01-algoritm` — تمرین پودمان ۱ کار و فناوری نهم: الگوریتم — تمرین
- `mid9-practice-25-karfan-04-python-3` — تمرین پودمان ۴ کار و فناوری نهم: برنامه‌نویسی پایتون (۳) — تمرین
- `mid9-practice-26-defa-07-padafand` — تمرین درس ۷ آمادگی دفاعی نهم: پدافند غیرعامل — تمرین
- `mid9-practice-27-defa-09-emdad` — تمرین درس ۹ آمادگی دفاعی نهم: امداد و نجات — تمرین
- `mid9-practice-28-honar-02-tarahi-ashya` — تمرین درس ۲ فرهنگ و هنر نهم: طراحی از اشیا — تمرین
- `mid9-practice-29-honar-04-negashtar` — تمرین درس ۴ تا ۶ فرهنگ و هنر نهم: نگاشتار و تبلیغات — تمرین
- `mid9-practice-30-honar-10-chahar-lengeh` — تمرین درس ۱۰ فرهنگ و هنر نهم: چهارلنگه — تمرین

</details>

<details><summary><code>MiddleM10Completion1406.kt</code> — 10</summary>

- `mid7-payam-01-binay-mehraban` — پیام هفتم ۱: بینای مهربان — از صفر
- `mid7-payam-02-esteanat` — پیام هفتم ۲: استعانت از خداوند — از صفر
- `mid7-social_studies-17-miras-farhangi` — مطالعات هفتم ۱۷: میراث فرهنگی و تاریخ — از صفر
- `mid7-social_studies-18-qadimi-tarin-sokonatgah` — مطالعات هفتم ۱۸: قدیمی‌ترین سکونتگاه‌های ایران — از صفر
- `mid7-social_studies-19-aryaiha` — مطالعات هفتم ۱۹: آریایی‌ها و تشکیل حکومت‌های قدرتمند در ایران — از صفر
- `mid7-social_studies-20-empire-admin` — مطالعات هفتم ۲۰: امپراتوری‌های ایران باستان چگونه کشور را اداره می‌کردند؟ — از صفر
- `mid7-social_studies-21-owzae-ejtemaei` — مطالعات هفتم ۲۱: اوضاع اجتماعی ایران باستان — از صفر
- `mid7-social_studies-22-owzae-eqtesadi` — مطالعات هفتم ۲۲: اوضاع اقتصادی در ایران باستان — از صفر
- `mid7-social_studies-23-aqaed-sabk-zendegi` — مطالعات هفتم ۲۳: عقاید و سبک زندگی مردم در ایران باستان — از صفر
- `mid7-social_studies-24-danesh-honar` — مطالعات هفتم ۲۴: دانش و هنر در ایران باستان — از صفر

</details>

<details><summary><code>MiddleM11Completion1406.kt</code> — 10</summary>

- `mid7-payam-03-talkh-ya-shirin` — پیام هفتم ۳: تلخ یا شیرین — از صفر
- `mid7-payam-04-obour-asan` — پیام هفتم ۴: عبور آسان — از صفر
- `mid7-payam-05-payambar-rahmat` — پیام هفتم ۵: پیامبر رحمت — از صفر
- `mid7-payam-06-osveh-fedakari-adalat` — پیام هفتم ۶: اسوه فداکاری و عدالت — از صفر
- `mid7-payam-07-bartarin-banu` — پیام هفتم ۷: برترین بانو — از صفر
- `mid7-payam-08-eftekhar-bandegi` — پیام هفتم ۸: افتخار بندگی — از صفر
- `mid7-payam-09-be-suye-paki` — پیام هفتم ۹: به سوی پاکی — از صفر
- `mid7-payam-10-sotoun-din` — پیام هفتم ۱۰: ستون دین — از صفر
- `mid7-payam-11-namaz-jamaat` — پیام هفتم ۱۱: نماز جماعت — از صفر
- `mid7-payam-12-neshan-ezzat` — پیام هفتم ۱۲: نشان عزت — از صفر

</details>

<details><summary><code>MiddleM12Completion1406.kt</code> — 10</summary>

- `mid7-karfan-01-noavari-fanavari` — کار و فناوری هفتم ۱: نوآوری و فناوری — از صفر
- `mid7-karfan-02-karbord-fanavari-ettelaat` — کار و فناوری هفتم ۲: کاربرد فناوری اطلاعات و ارتباطات — از صفر
- `mid7-karfan-03-jostoju-jamavari` — کار و فناوری هفتم ۳: جستجو و جمع‌آوری اطلاعات — از صفر
- `mid7-karfan-04-mostanadsazi` — کار و فناوری هفتم ۴: مستندسازی — از صفر
- `mid7-karfan-05-eshterakgozari-ettelaat` — کار و فناوری هفتم ۵: اشتراک‌گذاری اطلاعات — از صفر
- `mid7-karfan-06-barnamenevisi` — کار و فناوری هفتم ۶: برنامه‌نویسی — از صفر
- `mid7-karfan-07-kasb-kar` — کار و فناوری هفتم ۷: کسب و کار — از صفر
- `mid7-payam-13-bar-bal-fereshtegan` — پیام‌های آسمان هفتم ۱۳: بر بال فرشتگان — ارزش علم‌آموزی
- `mid7-payam-14-kamal-hamneshin` — پیام‌های آسمان هفتم ۱۴: کمال همنشین — دوست خوب کیست؟
- `mid7-payam-15-mazdoran-sheytan` — پیام‌های آسمان هفتم ۱۵: مزدوران شیطان — عجله و تنبلی

</details>

<details><summary><code>MiddleM13Completion1406.kt</code> — 12</summary>

- `mid7-karfan-08-naghshekeshi` — کار و فناوری هفتم ۸: نقشه‌کشی — از صفر
- `mid7-karfan-09-kar-ba-choob` — کار و فناوری هفتم ۹: کار با چوب — از صفر
- `mid7-karfan-10-parvaresh-giyahan` — کار و فناوری هفتم ۱۰: پرورش و نگهداری گیاهان — از صفر
- `mid7-karfan-11-pooshak` — کار و فناوری هفتم ۱۱: پوشاک — از صفر
- `mid7-karfan-12-khorak` — کار و فناوری هفتم ۱۲: خوراک — از صفر
- `mid7-tafakkor-01-tafakkor-darbare-tafakkor` — تفکر هفتم ۱: تفکر درباره تفکر — از صفر
- `mid7-tafakkor-02-sekke-tala` — تفکر هفتم ۲: سکه طلا — از صفر
- `mid7-tafakkor-03-boz-ya-sag` — تفکر هفتم ۳: بز یا سگ؟ — از صفر
- `mid7-tafakkor-04-prozhe-pazhooheshi` — تفکر هفتم ۴: پروژه پژوهشی — از صفر
- `mid7-tafakkor-05-tarh-soal-pazhoohesh` — تفکر هفتم ۵: طرح سؤال پژوهش — از صفر
- `mid7-tafakkor-06-tahiye-tarh-pazhoohesh` — تفکر هفتم ۶: تهیه طرح پژوهش — از صفر
- `mid7-tafakkor-07-barnamerizi-baraye-ejra` — تفکر هفتم ۷: برنامه‌ریزی برای اجرا — از صفر

</details>

<details><summary><code>MiddleM14Completion1406.kt</code> — 10</summary>

- `mid7-tafakkor-08-man-kistam` — تفکر هفتم ۸: من کیستم؟ — شناخت خود از صفر
- `mid7-tafakkor-09-khodagahi` — تفکر هفتم ۹: خودآگاهی چیست؟ — احساس و فکرم را بشناسم
- `mid7-tafakkor-10-motalee-va-yadgiri` — تفکر هفتم ۱۰: مطالعه و یادگیری — چطور بخوانم که یاد بگیرم؟
- `mid7-tafakkor-11-modiriyat-zaman` — تفکر هفتم ۱۱: زمان را چگونه مدیریت کنیم؟ — وقت من، سرمایه من
- `mid7-tafakkor-12-tabavari` — تفکر هفتم ۱۲: مهارت تاب‌آوری و تحمل سختی — وقتی سخت می‌شود چه کنم؟
- `mid7-tafakkor-13-resanei` — تفکر هفتم ۱۳: آداب و مهارت‌های زندگی رسانه‌ای — در دنیای رسانه‌ها چطور زندگی کنم؟
- `mid7-tafakkor-14-hekayat-tarbiyat` — تفکر هفتم ۱۴: حکایت تربیت — تربیت یعنی چی و چطور اتفاق می‌افتد؟
- `mid7-tafakkor-15-raz-tadol` — تفکر هفتم ۱۵: راز تعادل — نه افراط، نه تفریط؛ راه میانه
- `mid7-tafakkor-16-sarab` — تفکر هفتم ۱۶: سراب — چیزی که می‌بینم، همیشه درست نیست
- `mid7-tafakkor-17-gozaresh-pazhuhesh` — تفکر هفتم ۱۷: ارائه گزارش پژوهش — پژوهشم را چطور بنویسم و بگویم؟

</details>

<details><summary><code>MiddleM15Completion1406.kt</code> — 12</summary>

- `mid7-tafakkor-18-communication-styles` — تفکر هفتم ۱۸: سبک‌های ارتباطی ما با دیگران چگونه است؟
- `mid7-tafakkor-19-communication-skills` — تفکر هفتم ۱۹: مهارت‌های ارتباطی و آداب معاشرت
- `mid7-tafakkor-20-family-neighbors-teachers` — تفکر هفتم ۲۰: ارتباط با خانواده، همسایگان و معلمان چگونه است؟
- `mid7-tafakkor-21-choosing-friend` — تفکر هفتم ۲۱: معیار من در انتخاب دوست چیست؟
- `mid7-tafakkor-22-managing-disagreement` — تفکر هفتم ۲۲: تضاد و اختلاف نظرهای خود را چگونه مدیریت کنیم؟
- `mid7-tafakkor-23-anger-management` — تفکر هفتم ۲۳: مهار عصبانیت
- `mid7-tafakkor-24-truth-story` — تفکر هفتم ۲۴: حکایت راستی
- `mid7-tafakkor-25-little-great-men` — تفکر هفتم ۲۵: بزرگ‌مردان کوچک
- `mid7-tafakkor-26-why-phone-not-ringing` — تفکر هفتم ۲۶: چرا این تلفن زنگ نمی‌زند؟
- `mid7-tafakkor-27-glass-wall` — تفکر هفتم ۲۷: دیوار شیشه‌ای
- `mid7-tafakkor-28-poisoning-source` — تفکر هفتم ۲۸: مسموم کردن سرچشمه
- `mid7-tafakkor-29-nazem-manzum` — تفکر هفتم ۲۹: ناظم و منظوم

</details>

<details><summary><code>MiddleM16Completion1406.kt</code> — 12</summary>

- `mid7-honar-01-moshahede` — فرهنگ و هنر هفتم ۱: طراحی — مشاهده — از صفر
- `mid7-honar-02-tanavoe-tarhha` — فرهنگ و هنر هفتم ۲: طراحی — تنوع طرح‌ها — از صفر
- `mid7-honar-03-alefbaye-tasvir` — فرهنگ و هنر هفتم ۳: طراحی — الفبای تصویر — از صفر
- `mid7-honar-04-nazm` — فرهنگ و هنر هفتم ۴: طراحی — نظم — از صفر
- `mid7-honar-05-tabiat` — فرهنگ و هنر هفتم ۵: نقاشی — نقاشی از پدیده‌های طبیعت — از صفر
- `mid7-honar-06-naghshe-golha` — فرهنگ و هنر هفتم ۶: نقاشی — نقش گل‌ها — از صفر
- `mid7-honar-07-baft` — فرهنگ و هنر هفتم ۷: نقاشی — بافت در نقاشی — از صفر
- `mid7-honar-08-naghashi-irani` — فرهنگ و هنر هفتم ۸: نقاشی — نقاشی ایرانی — از صفر
- `mid7-tafakkor-30-qateiat` — تفکر هفتم ۳۰: مهارت قاطعیت و جرئت‌ورزی — از صفر
- `mid7-tafakkor-31-sabk-zendegi` — تفکر هفتم ۳۱: سبک زندگی و عوامل مؤثر بر آن — از صفر
- `mid7-tafakkor-32-shad-zistan` — تفکر هفتم ۳۲: شاد زیستن — از صفر
- `mid7-tafakkor-33-ekhtiari-khodarzyabi` — تفکر هفتم ۳۳: فعالیت‌های اختیاری و خودارزیابی نوبت اول و دوم — از صفر

</details>

<details><summary><code>MiddleM17Completion1406.kt</code> — 27</summary>

- `mid7-honar-09-tarahi-sonnati` — فرهنگ و هنر هفتم ۹: طراحی سنتی چیست؟ — از صفر
- `mid7-honar-10-vazn` — فرهنگ و هنر هفتم ۱۰: وزن در موسیقی — از صفر
- `mid7-honar-11-melodi` — فرهنگ و هنر هفتم ۱۱: ملودی یعنی نوا — از صفر
- `mid7-honar-12-rang-souti` — فرهنگ و هنر هفتم ۱۲: رنگ صوتی — از صفر
- `mid7-honar-13-shekl-form` — فرهنگ و هنر هفتم ۱۳: شکل یعنی فرم در موسیقی — از صفر
- `mid7-honar-14-baft` — فرهنگ و هنر هفتم ۱۴: بافت در موسیقی — از صفر
- `mid7-honar-15-naghsh-hendesi` — فرهنگ و هنر هفتم ۱۵: آشنایی با نقش‌های هندسی — از صفر
- `mid7-honar-16-tarahi-gereh` — فرهنگ و هنر هفتم ۱۶: طراحی گره — از صفر
- `mid7-honar-17-zirandazha` — فرهنگ و هنر هفتم ۱۷: زیراندازها — از صفر
- `mid7-honar-18-abzar-gelim` — فرهنگ و هنر هفتم ۱۸: ابزار، وسایل و مواد گلیم‌بافی — از صفر
- `mid7-honar-19-baft-gelim` — فرهنگ و هنر هفتم ۱۹: بافت گلیم نقش‌دار — از صفر
- `mid7-honar-20-sofal` — فرهنگ و هنر هفتم ۲۰: آشنایی با سفالگری — از صفر
- `mid7-honar-21-hajm-feshari` — فرهنگ و هنر هفتم ۲۱: ساختن حجم‌های گلی با روش فشاری — از صفر
- `mid7-honar-22-hajm-fatilei` — فرهنگ و هنر هفتم ۲۲: ساختن حجم‌های سفالی با روش فتیله‌ای — از صفر
- `mid7-honar-23-manzarehyab` — فرهنگ و هنر هفتم ۲۳: منظره‌یاب — از صفر
- `mid7-honar-24-durbin-khodkar` — فرهنگ و هنر هفتم ۲۴: دوربین‌های تمام خودکار — از صفر
- `mid7-honar-25-noghte-takid` — فرهنگ و هنر هفتم ۲۵: نقطه تأکید — از صفر
- `mid7-honar-26-nur` — فرهنگ و هنر هفتم ۲۶: نور در عکاسی — از صفر
- `mid7-honar-27-khoshnevisi-abzar` — فرهنگ و هنر هفتم ۲۷: آشنایی با اصطلاحات و ابزارهای خوشنویسی — از صفر
- `mid7-honar-28-khat-kufi` — فرهنگ و هنر هفتم ۲۸: معرفی خط کوفی — از صفر
- `mid7-honar-29-khat-naskh` — فرهنگ و هنر هفتم ۲۹: معرفی خط نسخ — از صفر
- `mid7-honar-30-khat-sols` — فرهنگ و هنر هفتم ۳۰: معرفی خط ثلث — از صفر
- `mid7-honar-31-khat-mohaghagh` — فرهنگ و هنر هفتم ۳۱: معرفی خط محقق — از صفر
- `mid7-honar-32-goftegoo-konid` — فرهنگ و هنر هفتم ۳۲: گفت‌وگو کنید — از صفر
- `mid7-honar-33-goftegoo-namayeshi` — فرهنگ و هنر هفتم ۳۳: گفت‌وگوی نمایشی — از صفر
- `mid7-honar-34-shakhsiyat-mogheiyat` — فرهنگ و هنر هفتم ۳۴: شخصیت و موقعیت در نمایش — از صفر
- `mid7-honar-35-majraha-namayeshi` — فرهنگ و هنر هفتم ۳۵: ماجراهای نمایشی — از صفر

</details>

<details><summary><code>MiddleM18Completion1406.kt</code> — 10</summary>

- `mid8-farsi-01-pish-az-inha` — فارسی هشتم ۱: پیش از این‌ها — خدا نزدیک است، نه دور
- `mid8-farsi-02-khub-jahan-ra-bebin` — فارسی هشتم ۲: خوب جهان را ببین! صورتگر ماهر
- `mid8-farsi-03-armaghan-iran` — فارسی هشتم ۳: ارمغان ایران
- `mid8-farsi-04-safar-shekoftan` — فارسی هشتم ۴: سفر شکفتن
- `mid8-farsi-05-dars-azad` — فارسی هشتم ۵: درس آزاد — ادبیات بومی ۱
- `mid8-farsi-06-rah-nikbakhti` — فارسی هشتم ۶: راه نیک‌بختی
- `mid8-farsi-07-adab-nikan` — فارسی هشتم ۷: آداب نیکان
- `mid8-farsi-08-azadegi` — فارسی هشتم ۸: آزادگی
- `mid8-farsi-09-nojavan-bahush` — فارسی هشتم ۹: نوجوان باهوش، آشپززاده وزیر، گریه امیر
- `mid8-farsi-10-qalam-sehramiz` — فارسی هشتم ۱۰: قلم سحرآمیز، دو نامه

</details>

<details><summary><code>MiddleM19Completion1406.kt</code> — 10</summary>

- `mid8-farsi-11-parchamdaran` — فارسی هشتم ۱۱: پرچم‌داران — از صفر
- `mid8-farsi-12-shir-hagh` — فارسی هشتم ۱۲: شیر حق — از صفر
- `mid8-farsi-13-adabiat-enghelab` — فارسی هشتم ۱۳: ادبیات انقلاب — از صفر
- `mid8-farsi-14-yad-hossein` — فارسی هشتم ۱۴: یاد حسین (ع) — از صفر
- `mid8-farsi-15-dars-azad` — فارسی هشتم ۱۵: درس آزاد، ادبیات بومی ۲ — از صفر
- `mid8-farsi-16-parande-azadi` — فارسی هشتم ۱۶: پرنده آزادی، کودکان سنگ — از صفر
- `mid8-farsi-17-rah-khoshbakhti` — فارسی هشتم ۱۷: راه خوشبختی — از صفر
- `mid8-negaresh-01-naghshe-zehni` — نگارش هشتم ۱: پس از تفکر و طراحی نقشه ذهنی، بنویسیم — از صفر
- `mid8-negaresh-02-afkar-ghoftar` — نگارش هشتم ۲: افکار و گفتارمان را بنویسیم — از صفر
- `mid8-negaresh-03-bebinim-benevisim` — نگارش هشتم ۳: ببینیم و بنویسیم — از صفر

</details>

<details><summary><code>MiddleM1Completion1406.kt</code> — 10</summary>

- `mid7-farsi-01-zang-afarinesh` — فارسی هفتم ۱: زنگ آفرینش — شعر قیصر امین‌پور
- `mid7-farsi-02-cheshme-marefat` — فارسی هفتم ۲: چشمه معرفت — شناخت و آگاهی
- `mid7-farsi-03-nasl-ayande-saz` — فارسی هفتم ۳: نسل آینده‌ساز — نوجوانان، آینده ایران
- `mid7-farsi-04-bahar-mi-resad` — فارسی هفتم ۴: با بهاری که می‌رسد از راه — زیبایی شکفتن
- `mid7-farsi-05-dars-azad` — فارسی هفتم ۵: درس آزاد — روش خواندن و فهم متن آزاد
- `mid7-farsi-06-ghalb-kochak` — فارسی هفتم ۶: قلب کوچکم را به چه کسی بدهم؟ — نادر ابراهیمی
- `mid7-farsi-07-elm-zendegani` — فارسی هفتم ۷: علم زندگانی — دانش، راه زندگی است
- `mid7-farsi-08-zendegi-lahzeha` — فارسی هفتم ۸: زندگی همین لحظه‌هاست — قدر اکنون را بدان
- `mid7-farsi-09-nasihat-emam` — فارسی هفتم ۹: نصیحت امام — شوق خواندن
- `mid7-farsi-10-kelas-adabiyat` — فارسی هفتم ۱۰: کلاس ادبیات — مرواریدی در صدف، زندگی حسابی، فرزند صالح انقلاب

</details>

<details><summary><code>MiddleM20Completion1406.kt</code> — 10</summary>

- `mid8-math-01-integers-rationals` — ریاضی هشتم ۱: عددهای صحیح و گویا — از صفر
- `mid8-math-02-prime-numbers` — ریاضی هشتم ۲: عددهای اول — از صفر
- `mid8-math-03-polygons` — ریاضی هشتم ۳: چندضلعی‌ها — از صفر
- `mid8-math-04-algebra-equation` — ریاضی هشتم ۴: جبر و معادله — از صفر
- `mid8-math-05-vector-coordinate` — ریاضی هشتم ۵: بردار و مختصات — از صفر
- `mid8-negaresh-04-listen-write` — نگارش هشتم ۴: گوش بدهیم و بنویسیم — از صفر
- `mid8-negaresh-05-senses-write` — نگارش هشتم ۵: لمس کنیم، ببوییم، بچشیم و بنویسیم — از صفر
- `mid8-negaresh-06-compare-write` — نگارش هشتم ۶: با سنجش و مقایسه، آسان‌تر بنویسیم — از صفر
- `mid8-negaresh-07-substitute-write` — نگارش هشتم ۷: با جانشین‌سازی، راحت‌تر بنویسیم — از صفر
- `mid8-negaresh-08-different-write` — نگارش هشتم ۸: دگرگونه ببینیم و گونه‌گون بنویسیم — از صفر

</details>

<details><summary><code>MiddleM21Completion1406.kt</code> — 10</summary>

- `mid8-math-06-triangle` — ریاضی هشتم فصل ۶: مثلث — از صفر
- `mid8-math-07-power-root` — ریاضی هشتم فصل ۷: توان و جذر — از صفر
- `mid8-math-08-stats-probability` — ریاضی هشتم فصل ۸: آمار و احتمال — از صفر
- `mid8-math-09-circle` — ریاضی هشتم فصل ۹: دایره — از صفر
- `mid8-science-01-mixture-separation` — علوم هشتم فصل ۱: مخلوط و جداسازی مواد — از صفر
- `mid8-science-02-chemical-changes` — علوم هشتم فصل ۲: تغییرهای شیمیایی در خدمت زندگی — از صفر
- `mid8-science-03-inside-atom` — علوم هشتم فصل ۳: از درون اتم چه خبر — از صفر
- `mid8-science-04-nervous-system` — علوم هشتم فصل ۴: تنظیم عصبی — از صفر
- `mid8-science-05-sense-movement` — علوم هشتم فصل ۵: حس و حرکت — از صفر
- `mid8-science-06-hormonal-regulation` — علوم هشتم فصل ۶: تنظیم هورمونی — از صفر

</details>

<details><summary><code>MiddleM22Completion1406.kt</code> — 10</summary>

- `mid8-arabic-01-review-7` — عربی هشتم درس ۱: مُراجَعَةُ دُروسِ الصَّفِّ السّابِعِ — مرور درس‌های کلاس هفتم
- `mid8-science-07-biotech` — علوم هشتم فصل ۷: الفبای زیست‌فناوری — از صفر
- `mid8-science-08-reproduction` — علوم هشتم فصل ۸: تولید مثل در جانداران — از صفر
- `mid8-science-09-electricity` — علوم هشتم فصل ۹: الکتریسیته — از صفر
- `mid8-science-10-magnetism` — علوم هشتم فصل ۱۰: مغناطیس — از صفر
- `mid8-science-11-minerals` — علوم هشتم فصل ۱۱: کانی‌ها — از صفر
- `mid8-science-12-rocks` — علوم هشتم فصل ۱۲: سنگ‌ها — از صفر
- `mid8-science-13-weathering` — علوم هشتم فصل ۱۳: هوازدگی — از صفر
- `mid8-science-14-light` — علوم هشتم فصل ۱۴: نور و ویژگی‌های آن — از صفر
- `mid8-science-15-refraction` — علوم هشتم فصل ۱۵: شکست نور — از صفر

</details>

<details><summary><code>MiddleM23Completion1406.kt</code> — 10</summary>

- `mid8-arabic-02-importance-arabic` — عربی هشتم درس ۲: اهمیت زبان عربی — اسم اشاره
- `mid8-arabic-03-future-job` — عربی هشتم درس ۳: شغل تو در آینده — عددها و ساعت
- `mid8-arabic-04-new-experience` — عربی هشتم درس ۴: تجربه تازه — فعل مضارع
- `mid8-arabic-05-friendship` — عربی هشتم درس ۵: دوستی — ضمیرها و حرف «ما»
- `mid8-arabic-06-travel` — عربی هشتم درس ۶: در سفر — مضارع دوم شخص جمع
- `mid8-arabic-07-earth-wide` — عربی هشتم درس ۷: زمین خدا پهناور است — «متی»
- `mid8-arabic-08-self-reliance` — عربی هشتم درس ۸: تکیه بر خود — مضارع سوم شخص جمع
- `mid8-arabic-09-science-trip` — عربی هشتم درس ۹: سفر علمی — «کیف»
- `mid8-arabic-10-wisdoms` — عربی هشتم درس ۱۰: حکمت‌ها — عددهای ترتیبی
- `mid8-english-01-nationality` — انگلیسی هشتم درس ۱: ملیت من — My Nationality (ملیت من)

</details>

<details><summary><code>MiddleM24Completion1406.kt</code> — 10</summary>

- `mid8-english-02-my-week` — انگلیسی هشتم ۲: My Week یعنی هفته من — روزهای هفته و کارهای هر روز
- `mid8-english-03-my-abilities` — انگلیسی هشتم ۳: My Abilities یعنی توانایی‌های من — can و cannot
- `mid8-english-04-my-health` — انگلیسی هشتم ۴: My Health یعنی سلامت من — وقتی مریض می‌شوی چه بگویی؟
- `mid8-english-05-my-city` — انگلیسی هشتم ۵: My City یعنی شهر من — جاهای شهر و آدرس دادن
- `mid8-english-06-my-village` — انگلیسی هشتم ۶: My Village یعنی روستای من — زندگی روستا و There is و There are
- `mid8-english-07-my-hobbies` — انگلیسی هشتم ۷: My Hobbies یعنی سرگرمی‌های من — دوست داشتن با like و ing
- `mid8-social-01-taavon-1` — مطالعات هشتم ۱: تعاون یک — همکاری و یاری رساندن به یکدیگر
- `mid8-social-02-taavon-2` — مطالعات هشتم ۲: تعاون دو — انفاق، وقف و شرکت‌های تعاونی
- `mid8-social-03-government-structure` — مطالعات هشتم ۳: ساختار و تشکیلات دولت — دولت چگونه اداره می‌شود؟
- `mid8-social-04-government-duties` — مطالعات هشتم ۴: وظایف دولت — دولت برای مردم چه کارهایی می‌کند؟

</details>

<details><summary><code>MiddleM25Completion1406.kt</code> — 10</summary>

- `mid8-social-05-asib-haye-ejtemaei` — مطالعات هشتم ۵: آسیب‌های اجتماعی و پیشگیری از آن‌ها — از صفر
- `mid8-social-06-ghovveh-ghazaeih` — مطالعات هشتم ۶: قوه قضائیه — از صفر
- `mid8-social-07-ertebat-va-resaneh` — مطالعات هشتم ۷: ارتباط و رسانه — از صفر
- `mid8-social-08-resaneh-ha-dar-zendegi` — مطالعات هشتم ۸: رسانه‌ها در زندگی ما — از صفر
- `mid8-social-09-zohour-eslam` — مطالعات هشتم ۹: ظهور اسلام در شبه جزیره عربستان — از صفر
- `mid8-social-10-az-rehlat-ta-karbala` — مطالعات هشتم ۱۰: از رحلت پیامبر تا قیام کربلا — از صفر
- `mid8-social-11-voroud-eslam-be-iran` — مطالعات هشتم ۱۱: ورود اسلام به ایران — از صفر
- `mid8-social-12-asr-talaei` — مطالعات هشتم ۱۲: عصر طلایی فرهنگ و تمدن ایرانی‌اسلامی — از صفر
- `mid8-social-13-ghaznavian-seljoughian-kharazmshahian` — مطالعات هشتم ۱۳: غزنویان، سلجوقیان و خوارزمشاهیان — از صفر
- `mid8-social-14-miras-farhangi-seljoughi` — مطالعات هشتم ۱۴: میراث فرهنگی ایران در عصر سلجوقی — از صفر

</details>

<details><summary><code>MiddleM26Completion1406.kt</code> — 10</summary>

- `mid8-social-15-changiz-timur-attack` — مطالعات هشتم ۱۵: حمله چنگیز و تیمور به ایران — از صفر
- `mid8-social-16-culture-over-sword` — مطالعات هشتم ۱۶: پیروزی فرهنگ بر شمشیر — از صفر
- `mid8-social-17-asia-natural` — مطالعات هشتم ۱۷: ویژگی‌های طبیعی آسیا — از صفر
- `mid8-social-18-asia-human-economic` — مطالعات هشتم ۱۸: ویژگی‌های انسانی و اقتصادی آسیا — از صفر
- `mid8-social-19-southwest-asia` — مطالعات هشتم ۱۹: ویژگی‌های منطقه جنوب‌غربی آسیا — از صفر
- `mid8-social-20-iran-southwest-asia` — مطالعات هشتم ۲۰: ایران و منطقه جنوب‌غربی آسیا — از صفر
- `mid8-social-21-europe-natural-human` — مطالعات هشتم ۲۱: ویژگی‌های طبیعی و انسانی اروپا — از صفر
- `mid8-social-22-africa-natural-human` — مطالعات هشتم ۲۲: ویژگی‌های طبیعی و انسانی افریقا — از صفر
- `mid8-social-23-america` — مطالعات هشتم ۲۳: قاره آمریکا — از صفر
- `mid8-social-24-australia-oceania` — مطالعات هشتم ۲۴: قاره استرالیا و اقیانوسیه — از صفر

</details>

<details><summary><code>MiddleM27Completion1406.kt</code> — 10</summary>

- `mid8-payam-01-afarinesh` — پیام هشتم ۱: آفرینش شگفت‌انگیز — از صفر
- `mid8-payam-02-afv` — پیام هشتم ۲: عفو و گذشت — از صفر
- `mid8-payam-03-hame-chiz` — پیام هشتم ۳: همه چیز در دست تو — از صفر
- `mid8-payam-04-peyvand` — پیام هشتم ۴: پیوند جاودان — از صفر
- `mid8-payam-05-rooz-eslam` — پیام هشتم ۵: روزی که اسلام کامل شد — از صفر
- `mid8-payam-06-nardeban` — پیام هشتم ۶: نردبان آسمان — از صفر
- `mid8-payam-07-forsat` — پیام هشتم ۷: یک فرصت طلایی — از صفر
- `mid8-payam-08-neshan` — پیام هشتم ۸: نشان ارزشمندی — از صفر
- `mid8-payam-09-tadbir` — پیام هشتم ۹: تدبیر زندگانی — از صفر
- `mid8-payam-10-do-sarmaye` — پیام هشتم ۱۰: دو سرمایه گرانبها — از صفر

</details>

<details><summary><code>MiddleM28Completion1406.kt</code> — 9</summary>

- `mid8-karfan-01-shahrvand-1` — کار و فناوری هشتم پودمان ۱: شهروند الکترونیکی ۱ — از صفر
- `mid8-karfan-02-shahrvand-2` — کار و فناوری هشتم پودمان ۲: شهروند الکترونیکی ۲ — از صفر
- `mid8-karfan-03-python-2` — کار و فناوری هشتم پودمان ۳: برنامه‌نویسی پایتون ۲ — از صفر
- `mid8-karfan-04-electronic` — کار و فناوری هشتم پودمان ۴: الکترونیک — از صفر
- `mid8-payam-11-afat-zaban` — پیام هشتم درس ۱۱: آفت‌های زبان — از صفر
- `mid8-payam-12-arzesh-kar` — پیام هشتم درس ۱۲: ارزش کار — از صفر
- `mid8-payam-13-kelid-ganjha` — پیام هشتم درس ۱۳: کلید گنج‌ها — از صفر
- `mid8-payam-14-ma-mosalamanan` — پیام هشتم درس ۱۴: ما مسلمانان — از صفر
- `mid8-payam-15-haq-alnas` — پیام هشتم درس ۱۵: حق‌الناس — از صفر

</details>

<details><summary><code>MiddleM29Completion1406.kt</code> — 8</summary>

- `mid8-karfan-05-metal` — کار و فناوری هشتم ۵: کار با فلز — از صفر
- `mid8-karfan-06-handicraft` — کار و فناوری هشتم ۶: صنایع دستی — بافت — از صفر
- `mid8-karfan-07-animals` — کار و فناوری هشتم ۷: پرورش و نگهداری از حیوانات — از صفر
- `mid8-karfan-08-admin-finance` — کار و فناوری هشتم ۸: امور اداری و مالی — از صفر
- `mid8-karfan-09-architecture` — کار و فناوری هشتم ۹: معماری و سازه — ماکت‌سازی — از صفر
- `mid8-tafakkor-01-beauty` — تفکر هشتم ۱: زیبایی — از صفر
- `mid8-tafakkor-02-princess-painting` — تفکر هشتم ۲: نقاشی شاهزاده خانم — از صفر
- `mid8-tafakkor-03-project` — تفکر هشتم ۳: پروژه — از صفر

</details>

<details><summary><code>MiddleM2Completion1406.kt</code> — 10</summary>

- `mid7-farsi-11-ahd-peyman` — فارسی هفتم ۱۱: عهد و پیمان — قول یعنی قول
- `mid7-farsi-12-khadamat-moteghabel` — فارسی هفتم ۱۲: خدمات متقابل اسلام و ایران — دوستی دوطرفه
- `mid7-farsi-13-osveh-nikou` — فارسی هفتم ۱۳: اسوه نیکو — پیامبر، بهترین الگو
- `mid7-farsi-14-imam-khomeini` — فارسی هفتم ۱۴: امام خمینی — زندگی رهبر انقلاب
- `mid7-farsi-15-dars-azad` — فارسی هفتم ۱۵: درس آزاد — چطور هر متن آزادی را بخوانیم و بفهمیم؟
- `mid7-farsi-16-adam-ahani-shaparak` — فارسی هفتم ۱۶: آدم آهنی و شاپرک — وقتی یک ربات احساس پیدا می‌کند
- `mid7-farsi-17-ma-mitavanim` — فارسی هفتم ۱۷: ما می‌توانیم — خاکسپاری نمی‌توانم
- `mid7-negaresh-01-naghshe-neveshtan` — نگارش هفتم ۱: نقشه نوشتن — پیش از نوشتن، نقشه بکش
- `mid7-negaresh-02-bakhsh-haye-neveshte` — نگارش هفتم ۲: بخش‌های نوشته — مقدمه، بدنه، پایان
- `mid7-negaresh-03-tabaghebandi-mozoo` — نگارش هفتم ۳: طبقه‌بندی موضوع — ایده‌ها را دسته‌بندی کن

</details>

<details><summary><code>MiddleM30Completion1406.kt</code> — 9</summary>

- `mid8-tafakkor-04-rah-rahaee` — تفکر هشتم ۴: راه رهایی — وقتی گیر کرده‌ای، راه بیرون را پیدا کن
- `mid8-tafakkor-05-tarhe-soal-pajouheshi` — تفکر هشتم ۵: طرح سؤال پژوهشی — سؤال خوب، نصف پژوهش است
- `mid8-tafakkor-06-tahiye-tarhe-pajouhesh` — تفکر هشتم ۶: تهیه طرح پژوهش — نقشه کارت را قبل از راه افتادن بکش
- `mid8-tafakkor-07-barname-rizi-baraye-ejra` — تفکر هشتم ۷: برنامه‌ریزی برای اجرا — از نقشه تا عمل
- `mid8-tafakkor-08-adab-moasherat-goftegoo` — تفکر هشتم ۸: آداب معاشرت و گفت‌وگو — چطور با دیگران خوب حرف بزنیم
- `mid8-tafakkor-09-moasherat-majazi` — تفکر هشتم ۹: معاشرت مجازی — در فضای مجازی هم آداب داریم
- `mid8-tafakkor-10-maharat-tasmim-giri` — تفکر هشتم ۱۰: مهارت‌های تصمیم‌گیری — تصمیم خوب را قدم‌به‌قدم بگیر
- `mid8-tafakkor-11-khishtandari` — تفکر هشتم ۱۱: خویشتنداری — اول مکث کن، بعد واکنش نشان بده
- `mid8-tafakkor-12-raftar-porkhatar` — تفکر هشتم ۱۲: رفتار پرخطر — خطر را بشناس، «نه» بگو، راه امن را بردار

</details>

<details><summary><code>MiddleM31Completion1406.kt</code> — 11</summary>

- `mid8-tafakkor-13-div-o-keyk` — تفکر هشتم ۱۳: دیو و کیک — از روی ظاهر قضاوت نکن
- `mid8-tafakkor-14-khat-keshi` — تفکر هشتم ۱۴: خط‌کشی — کار کوچک، ارزش بزرگ
- `mid8-tafakkor-15-niki-dajle` — تفکر هشتم ۱۵: تو نیکی می‌کن و در دجله انداز — قانون عمل و عکس‌العمل
- `mid8-tafakkor-16-gozaresh-pazhuhesh` — تفکر هشتم ۱۶: گزارش پژوهش — یافته‌هایت را مرتب بنویس
- `mid8-tafakkor-17-erae-gozaresh` — تفکر هشتم ۱۷: ارائه گزارش پژوهش — حرفت را خوب بگو
- `mid8-tafakkor-18-vagheiyat` — تفکر هشتم ۱۸: واقعیت — آنچه هست، با آنچه فکر می‌کنیم فرق دارد
- `mid8-tafakkor-19-adatha` — تفکر هشتم ۱۹: عادت‌ها — زنجیرهایی که خودمان می‌سازیم
- `mid8-tafakkor-20-pedar-pesar` — تفکر هشتم ۲۰: پدر و پسر — عادت به روش قدیمی یا راه حل تازه؟
- `mid8-tafakkor-21-takhayyol` — تفکر هشتم ۲۱: تخیل یا...؟ — خیال بافی با فکر کردن فرق دارد
- `mid8-tafakkor-22-asar` — تفکر هشتم ۲۲: اثر... — هر کاری ردی از خودش می‌گذارد
- `mid8-tafakkor-23-pesarak-anar` — تفکر هشتم ۲۳: آن پسرک انار ندارد — اول فکر کن، بعد قضاوت کن

</details>

<details><summary><code>MiddleM32Completion1406.kt</code> — 10</summary>

- `mid8-honar-01-design-2d-3d` — فرهنگ و هنر هشتم ۱: طراحی دوبعدی (سطح)، نقش برجسته و طراحی سه‌بعدنما — از صفر
- `mid8-honar-02-birds` — فرهنگ و هنر هشتم ۲: طراحی از پرندگان — از صفر
- `mid8-honar-03-architecture` — فرهنگ و هنر هشتم ۳: طراحی از بناها و فضاهای معماری — از صفر
- `mid8-honar-04-ornaments` — فرهنگ و هنر هشتم ۴: تزیینات در معماری — از صفر
- `mid8-tafakkor-24-depression` — تفکر هشتم ۲۴: مهار افسردگی — از صفر
- `mid8-tafakkor-25-care-elderly` — تفکر هشتم ۲۵: چگونه از افراد بزرگسال، پیر و ناتوان مراقبت کنیم؟ — از صفر
- `mid8-tafakkor-26-respect` — تفکر هشتم ۲۶: چرا باید به همدیگر احترام بگذاریم؟ — از صفر
- `mid8-tafakkor-27-values` — تفکر هشتم ۲۷: ارزش‌ها و معیارها — از صفر
- `mid8-tafakkor-28-travel` — تفکر هشتم ۲۸: آداب و مهارت‌های سفر کردن — از صفر
- `mid8-tafakkor-29-self-assessment` — تفکر هشتم ۲۹: فعالیت‌های اختیاری و خودارزیابی — از صفر

</details>

<details><summary><code>MiddleM33Completion1406.kt</code> — 8</summary>

- `mid8-honar-05-tasvirsazi-khat` — فرهنگ و هنر هشتم ۵: انواع خط در تصویرسازی — از صفر
- `mid8-honar-06-tasvirsazi-sath` — فرهنگ و هنر هشتم ۶: کیفیت سطوح در تصویرسازی — از صفر
- `mid8-honar-07-tasvirsazi-vizhegi` — فرهنگ و هنر هشتم ۷: ویژگی‌های تصویرسازی — از صفر
- `mid8-honar-08-tasvirsazi-ravand` — فرهنگ و هنر هشتم ۸: روند تصویرسازی — از صفر
- `mid8-honar-09-akkasi-baft` — فرهنگ و هنر هشتم ۹: عناصر بصری در عکاسی — بافت — از صفر
- `mid8-honar-10-akkasi-qabbandi` — فرهنگ و هنر هشتم ۱۰: ترکیب‌بندی در عکاسی — قاب‌بندی — از صفر
- `mid8-honar-11-akkasi-zaviyeh` — فرهنگ و هنر هشتم ۱۱: ترکیب‌بندی در عکاسی — زاویه دید — از صفر
- `mid8-honar-12-akkasi-rang` — فرهنگ و هنر هشتم ۱۲: عناصر بصری در عکاسی — رنگ — از صفر

</details>

<details><summary><code>MiddleM33Part2Completion1406.kt</code> — 28</summary>

- `mid8-honar-13-abzar-khoshnevisi` — هنر هشتم ۱۳: آشنایی با ابزار خوشنویسی — از صفر
- `mid8-honar-14-khat-reyhan` — هنر هشتم ۱۴: معرفی خط ریحان و مشق سطرنویسی (۱) — از صفر
- `mid8-honar-15-khat-towqi` — هنر هشتم ۱۵: معرفی خط توقیع و مشق سطرنویسی (۲) — از صفر
- `mid8-honar-16-khat-reqa` — هنر هشتم ۱۶: معرفی خط رقاع و مشق سطرنویسی (۳) — از صفر
- `mid8-honar-17-khat-taliq` — هنر هشتم ۱۷: معرفی خط تعلیق و مشق دوسطرنویسی — از صفر
- `mid8-honar-18-noghoosh-hendesi` — هنر هشتم ۱۸: رسم نقوش هندسی در شبکه‌ها — از صفر
- `mid8-honar-19-tabl-dar-tabl` — هنر هشتم ۱۹: طبل در طبل — از صفر
- `mid8-honar-20-naghshe-mowj` — هنر هشتم ۲۰: نقش موج — از صفر
- `mid8-honar-21-bafte-parche` — هنر هشتم ۲۱: آشنایی با پارچه و انواع روش‌های بافت؛ بافت ساده یا تافته — از صفر
- `mid8-honar-22-taropoodi` — هنر هشتم ۲۲: طراحی و بافت پارچه‌های تاری‌ـ‌پودی — از صفر
- `mid8-honar-23-bafte-morakkab` — هنر هشتم ۲۳: بافت مرکب — از صفر
- `mid8-honar-24-chap-tabi` — هنر هشتم ۲۴: چاپ با مواد طبیعی و در دسترس — از صفر
- `mid8-honar-25-pichman` — هنر هشتم ۲۵: پیچمان (گره و رنگ) — از صفر
- `mid8-honar-26-chap-stensil` — هنر هشتم ۲۶: چاپ استنسیل — از صفر
- `mid8-honar-27-vazn-ritm` — هنر هشتم ۲۷: وزن (ریتم) — از صفر
- `mid8-honar-28-melodi` — هنر هشتم ۲۸: ملودی یا لحن — از صفر
- `mid8-honar-29-rang-avayi` — هنر هشتم ۲۹: رنگ (در هنرهای آوایی) — از صفر
- `mid8-honar-30-baft-avayi` — هنر هشتم ۳۰: بافت (در هنرهای آوایی) — از صفر
- `mid8-honar-31-form-avayi` — هنر هشتم ۳۱: فرم — از صفر
- `mid8-honar-32-bazi-bazigari` — هنر هشتم ۳۲: بازی و بازیگری — از صفر
- `mid8-honar-33-anasor-bazigari` — هنر هشتم ۳۳: عناصر بازیگری — از صفر
- `mid8-honar-34-badan-harekat` — هنر هشتم ۳۴: بدن و حرکت — از صفر
- `mid8-honar-35-ehsas-takhayyol` — هنر هشتم ۳۵: احساس و تخیل — از صفر
- `mid8-tafakkor-30-maharat-zendegi-movaffaq` — تفکر هشتم ۳۰: مهارت‌های زندگی موفق — موفقیت یعنی چه و چطور به آن برسیم
- `mid8-tafakkor-31-ezzat-nafs` — تفکر هشتم ۳۱: مهارت افزایش عزت نفس — خودت را گرامی بدار
- `mid8-tafakkor-32-khodpendare` — تفکر هشتم ۳۲: مهارت بهبود خودپنداره و افزایش اعتماد به نفس — خودت را بشناس، به خودت اعتماد
- `mid8-tafakkor-33-mahar-feshar-ravani` — تفکر هشتم ۳۳: مهار فشار روانی و اضطراب — وقتی دلهره داری، چه کار کنی؟
- `mid8-tafakkor-34-maharat-eqtesadi` — تفکر هشتم ۳۴: مهارت‌های اقتصادی — مصرف‌کننده عاقل چه کسی است؟

</details>

<details><summary><code>MiddleM34Completion1406.kt</code> — 10</summary>

- `mid9-farsi-01-afarinesh` — فارسی نهم ۱: آفرینش همه تنبیه خداوند دل است — قصیده ستایشی سعدی
- `mid9-farsi-02-ajayeb` — فارسی نهم ۲: عجایب صنع حق تعالی — نثر غزالی از کیمیای سعادت
- `mid9-farsi-03-ayeneh` — فارسی نهم ۳: مثل آیینه، کار و شایستگی — پروین اعتصامی
- `mid9-farsi-04-hamneshin` — فارسی نهم ۴: هم‌نشین — اثر دوست خوب و بد
- `mid9-farsi-05-dars-azad` — فارسی نهم ۵: درس آزاد — ادبیات بومی ۱
- `mid9-farsi-06-adab` — فارسی نهم ۶: آداب زندگانی — قابوس‌نامه و اخلاق ناصری
- `mid9-farsi-07-partow-omid` — فارسی نهم ۷: پرتو امید — غزل حافظ، یوسف گم‌گشته باز آید به کنعان
- `mid9-farsi-08-mam-mihan` — فارسی نهم ۸: هم‌زیستی با مام میهن — وحدت ملی و همدلی اقوام
- `mid9-farsi-09-raz-movaffaghiat` — فارسی نهم ۹: راز موفقیت — خواجه نصیرالدین طوسی و ابوریحان بیرونی
- `mid9-farsi-10-arash` — فارسی نهم ۱۰: آرشی دیگر — شعر نیمایی محمد گودرزی دهریزی

</details>

<details><summary><code>MiddleM35Completion1406.kt</code> — 10</summary>

- `mid9-farsi-11-zan-parsa` — فارسی نهم ۱۱: زن پارسا — رابعه عدویه، زنی که با فقر و ایمان بزرگ شد
- `mid9-farsi-12-payamavar-rahmat` — فارسی نهم ۱۲: پیام‌آور رحمت — پیام پیامبر، گنجینه‌ای برای همه انسان‌ها
- `mid9-farsi-13-ashna-ghariban-milad-gol` — فارسی نهم ۱۳: آشنای غریبان، میلاد گل — غزل قیصر امین‌پور و میلاد امام زمان
- `mid9-farsi-14-peyda-penhan` — فارسی نهم ۱۴: پیدای پنهان — خدا آن‌قدر پیداست که پنهان به نظر می‌رسد
- `mid9-farsi-15-dars-azad-adabiyat-bumi-2` — فارسی نهم ۱۵: درس آزاد — ادبیات بومی ۲؛ قصه‌های سرزمین خودمان را بخوانیم
- `mid9-farsi-16-arezoo` — فارسی نهم ۱۶: آرزو — آرزوهای عجیب ویکتور هوگو برای فرزندش
- `mid9-farsi-17-shazde-koochooloo` — فارسی نهم ۱۷: شازده کوچولو — شازده‌ای از سیاره‌ای کوچک و گلی که دوستش دارد
- `mid9-negaresh-01-zehn-nezammand` — نگارش نهم ۱: با ذهنی نظام‌مند و پرورده بنویسیم — اول نقشه، بعد نوشتن
- `mid9-negaresh-02-vazheha` — نگارش نهم ۲: واژه‌ها را بشناسیم، گزینش کنیم و به کار بگیریم — مواد و مصالح نوشته
- `mid9-negaresh-03-noe-zaban` — نگارش نهم ۳: نوع زبان نوشته را انتخاب کنیم — زبان درست برای هر نوشته

</details>

<details><summary><code>MiddleM36Completion1406.kt</code> — 10</summary>

- `mid9-math-01-sets` — ریاضی نهم فصل ۱: مجموعه‌ها
- `mid9-math-02-real-numbers` — ریاضی نهم فصل ۲: عددهای حقیقی
- `mid9-math-03-reasoning-proof-geometry` — ریاضی نهم فصل ۳: استدلال و اثبات در هندسه
- `mid9-math-04-powers-roots` — ریاضی نهم فصل ۴: توان و ریشه
- `mid9-math-05-algebraic-expressions` — ریاضی نهم فصل ۵: عبارت‌های جبری
- `mid9-negaresh-04-space-color` — نگارش نهم درس ۴: فضا و رنگ نوشته را تغییر دهیم
- `mid9-negaresh-05-beginning-ending-title` — نگارش نهم درس ۵: نوشته را خوش آغاز کنیم؛ زیبا به پایان ببریم و نیکو نام‌گذاری کنیم
- `mid9-negaresh-06-choose-template` — نگارش نهم درس ۶: قالبی برای نوشتن، برگزینیم
- `mid9-negaresh-07-expand-depth` — نگارش نهم درس ۷: وسعت و عمق نوشته را بیشتر کنیم
- `mid9-negaresh-08-editing` — نگارش نهم درس ۸: نوشته را ویرایش کنیم

</details>

<details><summary><code>MiddleM37Completion1406.kt</code> — 10</summary>

- `mid9-math-06-linear-equations` — ریاضی نهم ۶: خط و معادله‌های خطی — از صفر
- `mid9-math-07-rational-expressions` — ریاضی نهم ۷: عبارت‌های گویا — از صفر
- `mid9-math-08-volume-area` — ریاضی نهم ۸: حجم و مساحت — از صفر
- `mid9-science-01-materials-life` — علوم نهم ۱: مواد و نقش آن‌ها در زندگی — از صفر
- `mid9-science-02-atoms-behavior` — علوم نهم ۲: رفتار اتم‌ها با یکدیگر — از صفر
- `mid9-science-03-better-environment` — علوم نهم ۳: به دنبال محیطی بهتر برای زندگی — از صفر
- `mid9-science-04-motion` — علوم نهم ۴: حرکت چیست؟ — از صفر
- `mid9-science-05-force` — علوم نهم ۵: نیرو — از صفر
- `mid9-science-06-plate-tectonics` — علوم نهم ۶: زمین‌ساخت ورقه‌ای — از صفر
- `mid9-science-07-earth-past` — علوم نهم ۷: آثاری از گذشته زمین — از صفر

</details>

<details><summary><code>MiddleM38Completion1406.kt</code> — 10</summary>

- `mid9-arabic-01-review` — عربی نهم، درس ۱: مراجعة دروس الصف السابع و الثامن — مرور درس‌های هفتم و هشتم
- `mid9-arabic-02-safe-crossing` — عربی نهم، درس ۲: العبور الآمن — عبور امن
- `mid9-science-08-pressure` — علوم نهم، فصل ۸: فشار و آثار آن — از صفر
- `mid9-science-09-machines` — علوم نهم، فصل ۹: ماشین‌ها — از صفر
- `mid9-science-10-space` — علوم نهم، فصل ۱۰: نگاهی به فضا — از صفر
- `mid9-science-11-biodiversity` — علوم نهم، فصل ۱۱: گوناگونی جانداران — از صفر
- `mid9-science-12-plants` — علوم نهم، فصل ۱۲: دنیای گیاهان — از صفر
- `mid9-science-13-invertebrates` — علوم نهم، فصل ۱۳: جانوران بی‌مهره — از صفر
- `mid9-science-14-vertebrates` — علوم نهم، فصل ۱۴: جانوران مهره‌دار — از صفر
- `mid9-science-15-living-together` — علوم نهم، فصل ۱۵: با هم زیستن — از صفر

</details>

<details><summary><code>MiddleM39Completion1406.kt</code> — 10</summary>

- `mid9-arabic-03-friendship-bridge` — عربی نهم درس ۳: جسر الصداقة (پل دوستی) + فعل امر — از صفر
- `mid9-arabic-04-patience-key` — عربی نهم درس ۴: الصبر مفتاح الفرج (صبر کلید گشایش است) + فعل امر — از صفر
- `mid9-arabic-05-hope` — عربی نهم درس ۵: الرجاء (امید) + نون تاکید — از صفر
- `mid9-arabic-06-life-change` — عربی نهم درس ۶: تغییر الحیاة (تغییر زندگی) — از صفر
- `mid9-arabic-07-fruit-of-effort` — عربی نهم درس ۷: ثمرة الجد (میوه تلاش) + نون تاکید — از صفر
- `mid9-arabic-08-taxi-dialogue` — عربی نهم درس ۸: حوار بین الزائر و سائق سیارة الأجرة (گفت‌وگو میان زائر و راننده تاکسی) — ا
- `mid9-arabic-09-health-texts` — عربی نهم درس ۹: نصوص حول الصحة (متن‌هایی درباره سلامتی) — از صفر
- `mid9-arabic-10-soleimani-letter` — عربی نهم درس ۱۰: رسالة الشهید سلیمانی (نامه شهید سلیمانی) — از صفر
- `mid9-english-01-personality` — انگلیسی نهم درس ۱: Personality (شخصیت) — از صفر
- `mid9-english-02-travel` — انگلیسی نهم درس ۲: Travel (سفر) — از صفر

</details>

<details><summary><code>MiddleM3Completion1406.kt</code> — 10</summary>

- `mid7-math-01-problem-strategies` — ریاضی هفتم فصل ۱: راهبردهای حل مسئله
- `mid7-math-02-integers` — ریاضی هفتم فصل ۲: عددهای صحیح
- `mid7-math-03-algebra-equation` — ریاضی هفتم فصل ۳: جبر و معادله
- `mid7-math-04-geometry-reasoning` — ریاضی هفتم فصل ۴: هندسه و استدلال
- `mid7-math-05-divisors-primes` — ریاضی هفتم فصل ۵: شمارنده‌ها و اعداد اول
- `mid7-negaresh-04-narrow-topic` — نگارش هفتم درس ۴: کوچک‌تر کردن موضوع
- `mid7-negaresh-05-body-paragraphs` — نگارش هفتم درس ۵: بندهای بخش میانی (بدنه)
- `mid7-negaresh-06-topic-sentence` — نگارش هفتم درس ۶: جمله موضوع
- `mid7-negaresh-07-organize-mind` — نگارش هفتم درس ۷: راهی برای نظم دادن به ذهن و نوشته
- `mid7-negaresh-08-mental-topics` — نگارش هفتم درس ۸: روشی برای نوشتن درباره موضوع‌های ذهنی

</details>

<details><summary><code>MiddleM40Completion1406.kt</code> — 10</summary>

- `mid9-english-03-festivals` — انگلیسی نهم ۳: جشن‌ها و مراسم‌ها — Festivals and Ceremonies
- `mid9-english-04-services` — انگلیسی نهم ۴: خدمت‌ها — Services
- `mid9-english-05-media` — انگلیسی نهم ۵: رسانه‌ها — Media
- `mid9-english-06-health` — انگلیسی نهم ۶: سلامتی و آسیب‌ها — Health and Injuries
- `mid9-social-01-earth-home` — مطالعات نهم ۱: زمین، مهد زیبای انسان‌ها
- `mid9-social-02-earth-movements` — مطالعات نهم ۲: حرکات زمین
- `mid9-social-03-earth-face` — مطالعات نهم ۳: چهره زمین
- `mid9-social-04-water-air` — مطالعات نهم ۴: آب فراوان، هوای پاک
- `mid9-social-05-biomes` — مطالعات نهم ۵: پراکندگی زیست‌بوم‌های جهان
- `mid9-social-06-biomes-danger` — مطالعات نهم ۶: زیست‌بوم‌ها در خطرند

</details>

<details><summary><code>MiddleM41Completion1406.kt</code> — 10</summary>

- `mid9-social-07-population` — مطالعات اجتماعی نهم ۷: جمعیت جهان — چرا جمعیت زیاد و کم می‌شود؟
- `mid9-social-08-inequality` — مطالعات اجتماعی نهم ۸: بی‌عدالتی و نابرابری در جهان — چرا بعضی کشورها ثروتمندند و بعضی فقی
- `mid9-social-09-united-iran` — مطالعات اجتماعی نهم ۹: ایرانی متحد و یکپارچه — صفویان چطور ایران را یکی کردند؟
- `mid9-social-10-safavid-society` — مطالعات اجتماعی نهم ۱۰: اوضاع اجتماعی، اقتصادی، علمی و فرهنگی ایران در عصر صفوی
- `mid9-social-11-independence` — مطالعات اجتماعی نهم ۱۱: تلاش برای حفظ استقلال و اتحاد سیاسی ایران
- `mid9-social-12-progress` — مطالعات اجتماعی نهم ۱۲: در جستجوی پیشرفت و رهایی از سلطه خارجی
- `mid9-social-13-constitutional` — مطالعات اجتماعی نهم ۱۳: نهضت مشروطه — مردم چطور شاه را محدود کردند؟
- `mid9-social-14-pahlavi` — مطالعات اجتماعی نهم ۱۴: ایران در دوران حکومت پهلوی
- `mid9-social-15-revolution` — مطالعات اجتماعی نهم ۱۵: انقلاب اسلامی ایران — از ۱۵ خرداد تا ۲۲ بهمن
- `mid9-social-16-after-revolution` — مطالعات اجتماعی نهم ۱۶: ایران در دوران پس از انقلاب اسلامی

</details>

<details><summary><code>MiddleM42Completion1406.kt</code> — 10</summary>

- `mid9-payam-01-know-god` — پیام نهم ۱: تو را چگونه بشناسم؟ — از صفر
- `mid9-payam-02-faith-shelter` — پیام نهم ۲: در پناه ایمان — از صفر
- `mid9-social-17-culture` — مطالعات نهم ۱۷: فرهنگ یعنی چی؟ — از صفر
- `mid9-social-18-identity` — مطالعات نهم ۱۸: هویت یعنی چی؟ — از صفر
- `mid9-social-19-family-values` — مطالعات نهم ۱۹: ارزش‌ها و کارکردهای خانواده — از صفر
- `mid9-social-20-family-calm` — مطالعات نهم ۲۰: آرامش در خانواده — از صفر
- `mid9-social-21-government` — مطالعات نهم ۲۱: نهاد حکومت یعنی چی؟ — از صفر
- `mid9-social-22-citizen-rights` — مطالعات نهم ۲۲: حقوق و تکالیف شهروندی — از صفر
- `mid9-social-23-productivity` — مطالعات نهم ۲۳: بهره‌وری چیست؟ — از صفر
- `mid9-social-24-economy-productivity` — مطالعات نهم ۲۴: اقتصاد و بهره‌وری — از صفر

</details>

<details><summary><code>MiddleM43Completion1406.kt</code> — 10</summary>

- `mid9-payam-03-rahnamayan-elahi` — پیام‌های آسمان نهم درس ۳: راهنمایان الهی — پیامبران، سرمشق زندگی
- `mid9-payam-04-khorshid-penhan` — پیام‌های آسمان نهم درس ۴: خورشید پنهان — امام زمان و دوران ظهور
- `mid9-payam-05-rahbari-gheybat` — پیام‌های آسمان نهم درس ۵: رهبری در دوران غیبت — به چه کسی مراجعه کنیم؟
- `mid9-payam-06-vozu-ghosl-tayammom` — پیام‌های آسمان نهم درس ۶: وضو، غسل و تیمم — طهارت برای نماز
- `mid9-payam-07-ahkam-namaz` — پیام‌های آسمان نهم درس ۷: احکام نماز — نمازهای واجب، وقت و مبطلات
- `mid9-payam-08-hamdeli-hamrahi` — پیام‌های آسمان نهم درس ۸: همدلی و همراهی — برادری دینی در عمل
- `mid9-payam-09-enghelab-islami` — پیام‌های آسمان نهم درس ۹: انقلاب اسلامی ایران — چرا و چگونه پیروز شد؟
- `mid9-payam-10-masouliat-hamegani` — پیام‌های آسمان نهم درس ۱۰: مسئولیت همگانی — امر به معروف و نهی از منکر
- `mid9-payam-11-enfagh` — پیام‌های آسمان نهم درس ۱۱: انفاق — بخشیدن در راه خدا
- `mid9-payam-12-jahad` — پیام‌های آسمان نهم درس ۱۲: جهاد — جهاد اکبر و جهاد اصغر

</details>

<details><summary><code>MiddleM44Completion1406.kt</code> — 10</summary>

- `mid9-defa-01-tahdid-doshman` — آمادگی دفاعی نهم ۱: تهدید چیست؟ دشمن کیست؟ — از صفر
- `mid9-defa-02-mogheiyat-iran` — آمادگی دفاعی نهم ۲: موقعیت ایران و تهدیدهای آن — از صفر
- `mid9-defa-03-revayat-fath` — آمادگی دفاعی نهم ۳: روایت فتح — از صفر
- `mid9-defa-04-bayad-barkhast` — آمادگی دفاعی نهم ۴: باید برخاست — از صفر
- `mid9-defa-05-royaruyi-ghodratha` — آمادگی دفاعی نهم ۵: رویارویی قدرت‌ها — از صفر
- `mid9-karfan-01-algoritm` — کار و فناوری نهم ۱: الگوریتم — از صفر
- `mid9-karfan-02-tarsim-rayaneh` — کار و فناوری نهم ۲: ترسیم با رایانه — از صفر
- `mid9-karfan-03-sazokar-harekati` — کار و فناوری نهم ۳: ساز و کارهای حرکتی — از صفر
- `mid9-karfan-04-python-3` — کار و فناوری نهم ۴: برنامه‌نویسی پایتون (۳) — از صفر
- `mid9-karfan-05-hedayat-tahsili` — کار و فناوری نهم ۵: هدایت تحصیلی–حرفه‌ای — از صفر

</details>

<details><summary><code>MiddleM45Completion1406.kt</code> — 10</summary>

- `mid9-defa-06-nezam-jam` — آمادگی دفاعی نهم ۶: نظام جمع و مهارت‌های رزم — از صفر
- `mid9-defa-07-padafand` — آمادگی دفاعی نهم ۷: پدافند غیرعامل — از صفر
- `mid9-defa-08-jang-penhan` — آمادگی دفاعی نهم ۸: جنگ پنهان — از صفر
- `mid9-defa-09-emdad` — آمادگی دفاعی نهم ۹: امداد و نجات — از صفر
- `mid9-karfan-06-bargh` — کار و فناوری نهم ۶: برق — از صفر
- `mid9-karfan-07-tasisat` — کار و فناوری نهم ۷: تأسیسات مکانیکی — از صفر
- `mid9-karfan-08-omran` — کار و فناوری نهم ۸: عمران — از صفر
- `mid9-karfan-09-khodro` — کار و فناوری نهم ۹: خودرو — از صفر
- `mid9-karfan-10-koodak` — کار و فناوری نهم ۱۰: پایش رشد و تکامل کودک — از صفر
- `mid9-karfan-11-mes` — کار و فناوری نهم ۱۱: صنایع دستی — برجسته‌کاری روی فلز مس — از صفر

</details>

<details><summary><code>MiddleM46Completion1406.kt</code> — 10</summary>

- `mid9-honar-01-tarahi-karbord` — فرهنگ و هنر نهم ۱: اهمیت و کاربرد طراحی در زندگی
- `mid9-honar-02-tarahi-ashya` — فرهنگ و هنر نهم ۲: طراحی از اشیا
- `mid9-honar-03-tarkibbandi` — فرهنگ و هنر نهم ۳: ترکیب‌بندی
- `mid9-honar-04-negashtar-chist` — فرهنگ و هنر نهم ۴: نگاشتار و تبلیغات ۱ — نگاشتار چیست
- `mid9-honar-05-payam-mokhatab` — فرهنگ و هنر نهم ۵: نگاشتار و تبلیغات ۲ — پیام و مخاطب در تبلیغات
- `mid9-honar-06-tarahi-negashtar` — فرهنگ و هنر نهم ۶: نگاشتار و تبلیغات ۳ — طراحی یک نگاشتار تبلیغاتی
- `mid9-honar-07-aks-tarkibi` — فرهنگ و هنر نهم ۷: عکس‌های ترکیبی
- `mid9-honar-08-aks-ravayi` — فرهنگ و هنر نهم ۸: عکس‌های روایی
- `mid9-honar-09-gerayesh-aks` — فرهنگ و هنر نهم ۹: گرایش‌های عکاسی
- `mid9-honar-10-chahar-lengeh` — فرهنگ و هنر نهم ۱۰: چهار لنگه

</details>

<details><summary><code>MiddleM46Part2Completion1406.kt</code> — 20</summary>

- `mid9-honar-11-qalam-tarashidan` — فرهنگ و هنر نهم ۱۱: نحوه تراشیدن قلم و قالب‌های اجرایی خوشنویسی
- `mid9-honar-12-nastaliq-satr` — فرهنگ و هنر نهم ۱۲: معرفی خط نستعلیق و مشق سطرنویسی
- `mid9-honar-13-shekaste-dostri` — فرهنگ و هنر نهم ۱۳: معرفی خط شکسته نستعلیق و مشق دوسطری‌نویسی
- `mid9-honar-14-gerayesh-daftari` — فرهنگ و هنر نهم ۱۴: گرایش‌های هنری با بنیان خوشنویسی و مشق دفتری‌نویسی
- `mid9-honar-15-gereh-hasht` — فرهنگ و هنر نهم ۱۵: گره هشت و چهارلنگه
- `mid9-honar-16-boteh` — فرهنگ و هنر نهم ۱۶: بته / بته‌جقه
- `mid9-honar-17-jeldsazi` — فرهنگ و هنر نهم ۱۷: جلدسازی سنتی (زیرلاکی با روش لایه‌های کاغذ)
- `mid9-honar-18-jabeh-roghani` — فرهنگ و هنر نهم ۱۸: جعبه‌های روغنی (زیرلاکی با روش نوار کاغذ)
- `mid9-honar-19-ashya-roghani` — فرهنگ و هنر نهم ۱۹: اشیای روغنی (زیرلاکی روی چوب)
- `mid9-honar-20-darvishduzi` — فرهنگ و هنر نهم ۲۰: درویش‌دوزی
- `mid9-honar-21-zartoshtiduzi` — فرهنگ و هنر نهم ۲۱: زرتشتی‌دوزی
- `mid9-honar-22-patehduzi` — فرهنگ و هنر نهم ۲۲: پته‌دوزی
- `mid9-honar-23-avaha-qowmi` — فرهنگ و هنر نهم ۲۳: آواهای قومی (مردمی)
- `mid9-honar-24-radif-dastgahi` — فرهنگ و هنر نهم ۲۴: ردیف دستگاهی ایران
- `mid9-honar-25-avaha-dini` — فرهنگ و هنر نهم ۲۵: آواهای دینی ایران
- `mid9-honar-26-vazn-ritm` — فرهنگ و هنر نهم ۲۶: وزن و ریتم در آواهای ایرانی
- `mid9-honar-27-shekl-guneh` — فرهنگ و هنر نهم ۲۷: شکل (فرم) و گونه (ژانر)‌های آوایی
- `mid9-honar-28-kargardani` — فرهنگ و هنر نهم ۲۸: کارگردانی و انتخاب نمایشنامه
- `mid9-honar-29-bazigar-khanesh` — فرهنگ و هنر نهم ۲۹: انتخاب بازیگر و خواندن متن
- `mid9-honar-30-harekat-chideman` — فرهنگ و هنر نهم ۳۰: حرکت و چیدمان روی صحنه

</details>

<details><summary><code>MiddleM4Completion1406.kt</code> — 10</summary>

- `mid7-math-06-surface-volume` — ریاضی هفتم فصل ۶: سطح و حجم — از صفر
- `mid7-math-07-power-root` — ریاضی هفتم فصل ۷: توان و جذر — از صفر
- `mid7-math-08-vector-coordinate` — ریاضی هفتم فصل ۸: بردار و مختصات — از صفر
- `mid7-math-09-stats-probability` — ریاضی هفتم فصل ۹: آمار و احتمال — از صفر
- `mid7-science-01-experience-thinking` — علوم هفتم فصل ۱: تجربه و تفکر — از صفر
- `mid7-science-02-measurement-tools` — علوم هفتم فصل ۲: اندازه‌گیری در علوم و ابزارهای آن — از صفر
- `mid7-science-03-atoms-alphabet` — علوم هفتم فصل ۳: اتم‌ها الفبای مواد — از صفر
- `mid7-science-04-materials-around` — علوم هفتم فصل ۴: مواد پیرامون ما — از صفر
- `mid7-science-05-mine-to-home` — علوم هفتم فصل ۵: از معدن تا خانه — از صفر
- `mid7-science-06-water-cycle-land` — علوم هفتم فصل ۶: سفر آب روی زمین — از صفر

</details>

<details><summary><code>MiddleM5Completion1406.kt</code> — 10</summary>

- `mid7-arabic-01-alphabet` — عربی هفتم درس ۱: الحروف العربیة — حروف الفبا و تلفظ — از صفر
- `mid7-science-07-groundwater` — علوم هفتم فصل ۷: سفر آب درون زمین — از صفر
- `mid7-science-08-energy-conversion` — علوم هفتم فصل ۸: انرژی و تبدیل‌های آن — از صفر
- `mid7-science-09-energy-sources` — علوم هفتم فصل ۹: منابع انرژی — از صفر
- `mid7-science-10-heat-saving` — علوم هفتم فصل ۱۰: گرما و بهینه‌سازی مصرف انرژی — از صفر
- `mid7-science-11-cell` — علوم هفتم فصل ۱۱: یاخته و سازمان‌بندی آن — از صفر
- `mid7-science-12-health-table` — علوم هفتم فصل ۱۲: سفره سلامت — از صفر
- `mid7-science-13-food-journey` — علوم هفتم فصل ۱۳: سفر غذا — از صفر
- `mid7-science-14-material-circulation` — علوم هفتم فصل ۱۴: گردش مواد — از صفر
- `mid7-science-15-exchange-environment` — علوم هفتم فصل ۱۵: تبادل با محیط — از صفر

</details>

<details><summary><code>MiddleM6Completion1406.kt</code> — 10</summary>

- `mid7-arabic-02-greetings` — عربی هفتم ۲: در کلاس (فِی الصَّفِّ) — سلام و احوال‌پرسی، این و آن
- `mid7-arabic-03-language` — عربی هفتم ۳: زبان زیبا (اللُّغَةُ الجَمیلَةُ) — چرا عربی یاد می‌گیریم؟
- `mid7-arabic-04-gender` — عربی هفتم ۴: ارزش دانش (قیمَةُ العِلْمِ) — اسم مذکر و مؤنث
- `mid7-arabic-05-dual` — عربی هفتم ۵: نور سخن (نورُ الکَلامِ) — اسم مثنی و اسم اشاره مثنی
- `mid7-arabic-06-plural-demonstrative` — عربی هفتم ۶: تفکر (التَّفَکُّرُ) — اسم اشاره جمع
- `mid7-arabic-07-hal-hamza` — عربی هفتم ۷: بهترین سخن (خَیْرُ الکَلامِ) — «هَلْ» و «أَ»
- `mid7-arabic-08-man` — عربی هفتم ۸: گنج‌های حکمت (کُنوزُ الحِکْمَةِ) — «مَنْ»
- `mid7-arabic-09-ma` — عربی هفتم ۹: گنج نصیحت (کَنْزُ النَّصیحَةِ) — «ما»
- `mid7-arabic-10-ayna` — عربی هفتم ۱۰: حکمت‌های سودمند (الحِکَمُ النّافِعَةُ) — «أَیْنَ»
- `mid7-arabic-11-kam-numbers` — عربی هفتم ۱۱: موعظه‌های عددی (المَواعِظُ العَدَدِیَّةُ) — «کَمْ» و عددهای اصلی یک تا دوازد

</details>

<details><summary><code>MiddleM7Completion1406.kt</code> — 10</summary>

- `mid7-arabic-12-daily-conversation` — عربی هفتم ۱۲: اصطلاحات گفت‌وگوی روزانه — سلام و احوال‌پرسی
- `mid7-arabic-13-past-first-second-singular` — عربی هفتم ۱۳: فعل ماضی اول و دوم شخص مفرد — در بازار
- `mid7-arabic-14-mother-son-third-singular` — عربی هفتم ۱۴: فعل ماضی سوم شخص مفرد — گفت‌وگوی مادر و پسر
- `mid7-arabic-15-first-person-plural-phone` — عربی هفتم ۱۵: فعل ماضی اول شخص جمع و ماضی منفی — گفت‌وگوی تلفنی مادربزرگ و نوه
- `mid7-arabic-16-second-person-plural-village` — عربی هفتم ۱۶: فعل ماضی دوم شخص جمع — خانواده روستایی موفق
- `mid7-arabic-17-arbaeen-story-third-plural` — عربی هفتم ۱۷: فعل ماضی سوم شخص جمع و مرور ضمیر و فعل ماضی — داستان و راهپیمایی اربعین
- `mid7-english-01-my-name` — انگلیسی هفتم ۱: My Name (نام من) — معرفی خود
- `mid7-english-02-my-classmates` — انگلیسی هفتم ۲: My Classmates (هم‌کلاسی‌های من) — معرفی دیگران
- `mid7-english-03-my-age` — انگلیسی هفتم ۳: My Age (سن من) — چند ساله هستی؟
- `mid7-english-04-my-family` — انگلیسی هفتم ۴: My Family (خانواده من) — پدر و مادر و برادر و خواهر

</details>

<details><summary><code>MiddleM8Completion1406.kt</code> — 10</summary>

- `mid7-english-05-appearance` — انگلیسی هفتم ۵: ظاهر من — My Appearance
- `mid7-english-06-house` — انگلیسی هفتم ۶: خانه من — My House
- `mid7-english-07-address` — انگلیسی هفتم ۷: آدرس من — My Address
- `mid7-english-08-favorite-food` — انگلیسی هفتم ۸: غذای موردعلاقه من — My Favorite Food
- `mid7-social_studies-01-rights` — مطالعات هفتم ۱: من حق دارم
- `mid7-social_studies-02-responsibility` — مطالعات هفتم ۲: من مسئول هستم
- `mid7-social_studies-03-why-rules` — مطالعات هفتم ۳: چرا به مقررات و قوانین نیاز داریم؟
- `mid7-social_studies-04-legislation` — مطالعات هفتم ۴: قانون‌گذاری
- `mid7-social_studies-05-empathy-disasters` — مطالعات هفتم ۵: همدلی و همیاری در حوادث
- `mid7-social_studies-06-insurance-disasters` — مطالعات هفتم ۶: بیمه و مقابله با حوادث

</details>

<details><summary><code>MiddleM9Completion1406.kt</code> — 10</summary>

- `mid7-social_studies-07-production-distribution` — مطالعات هفتم ۷: تولید و توزیع — از صفر
- `mid7-social_studies-08-consumption` — مطالعات هفتم ۸: مصرف — از صفر
- `mid7-social_studies-09-where-live` — مطالعات هفتم ۹: من کجا زندگی می‌کنم؟ — از صفر
- `mid7-social_studies-10-iran-home` — مطالعات هفتم ۱۰: ایران، خانه ما — از صفر
- `mid7-social_studies-11-climate-diversity` — مطالعات هفتم ۱۱: تنوع آب و هوای ایران — از صفر
- `mid7-social_studies-12-habitat-protection` — مطالعات هفتم ۱۲: حفاظت از زیستگاه‌های ایران — از صفر
- `mid7-social_studies-13-population` — مطالعات هفتم ۱۳: جمعیت ایران — از صفر
- `mid7-social_studies-14-water-soil` — مطالعات هفتم ۱۴: منابع آب و خاک — از صفر
- `mid7-social_studies-15-what-is-tourism` — مطالعات هفتم ۱۵: گردشگری چیست؟ — از صفر
- `mid7-social_studies-16-tourism-attractions` — مطالعات هفتم ۱۶: جاذبه‌های گردشگری ایران — از صفر

</details>

<details><summary><code>Negaresh12Part1Completion1406.kt</code> — 4</summary>

- `neg2-01-hekayat` — حکایت‌نگاری: حکایت قدیمی را به زبان امروز بنویس
- `neg2-02-masal` — مثل‌نویسی: با یک مثل، یک داستان تازه بساز
- `neg2-03-gozaresh` — گزارش‌نویسی: دیده‌ها را دقیق و منظم بنویس
- `neg2-04-dastan` — نوشته‌های داستان‌گونه: یک داستان کوتاه کامل بساز

</details>

<details><summary><code>Negaresh12Part2Completion1406.kt</code> — 4</summary>

- `neg2-05-janeshin` — جانشین‌سازی: خودت را جای یک چیز دیگر بگذار و بنویس
- `neg2-06-sanjesh` — سنجش و مقایسه: دو چیز را کنار هم بگذار و بسنج
- `neg2-07-nasazi` — ناسازی معنایی: دو معنای ناسازگار را کنار هم بگذار
- `neg2-08-kholaseh` — خلاصه‌نویسی: متن بلند را کوتاه کن، پیام بماند

</details>

<details><summary><code>Negaresh3Completion1406.kt</code> — 6</summary>

- `neg3-01` — خاطره‌نگاری: یک روز از زندگی‌ات را مثل قصه بنویس
- `neg3-02` — نثر ادبی: متن ساده را با زبان ادبی و زیبا بنویس
- `neg3-03` — قطعه ادبی: یک متن کوتاه، با خیال و احساس
- `neg3-04` — نامه‌نگاری: نامه اداری و نامه شخصی را درست بنویس
- `neg3-05` — مقاله‌نویسی (۱): ساختار مقاله تحقیقی را یاد بگیر
- `neg3-06` — مقاله‌نویسی (۲): مقاله کامل بنویس، ارجاع بده، ویرایش کن

</details>

<details><summary><code>NegareshBaseSkillsPart1Completion1406.kt</code> — 4</summary>

- `neg2b-01` — پرورش موضوع: موضوع معمولی را با پرسش‌سازی جذاب کن
- `neg2b-02` — عینک نوشتن: زاویه نگاه تو، رنگ نوشته‌ات است
- `neg2b-03` — نوشته‌های عینی: با پنج حس، واقعیت را گزارش کن
- `neg2b-04` — اجزای نوشته: ساختار و محتوا، دو بال هر نوشته

</details>

<details><summary><code>NegareshBaseSkillsPart2Completion1406.kt</code> — 4</summary>

- `neg2b-05` — گسترش محتوا (۱): زمان و مکان، صحنه نوشته‌ات را بساز
- `neg2b-06` — گسترش محتوا (۲): شخصیت، آدم‌های نوشته‌ات را زنده کن
- `neg2b-07` — گسترش محتوا (۳): گفت‌وگو، به شخصیت‌هایت زبان بده
- `neg2b-08` — انشای استدلالی و تحلیلی: ادعا کن، دلیل بیاور، نتیجه بگیر

</details>

<details><summary><code>NegareshCompletion1406.kt</code> — 4</summary>

- `neg1406-01-khatereh` — خاطره‌نویسی: خاطره‌ات را مثل قصه بنویس
- `neg1406-02-safarnameh` — سفرنامه‌نویسی: سفرت را طوری بنویس که خواننده هم سفر کند
- `neg1406-03-tosif` — توصیف‌نویسی: چیزی را طوری توصیف کن که خواننده آن را ببیند
- `neg1406-04-zendeginameh` — زندگینامه‌نویسی: زندگی یک نفر را مثل قصه، ولی مستند بنویس

</details>

<details><summary><code>NegareshPracticeCompletion1406.kt</code> — 10</summary>

- `neg-practice-01-neg1-l1-l2` — تمرین کارگاه نگارش ۱: درس ۱ پرورش موضوع و درس ۲ عینک نوشتن
- `neg-practice-02-neg1-l3-l4` — تمرین کارگاه نگارش ۱: درس ۳ نوشته‌های عینی و درس ۴ نوشته‌های گزارش‌گونه
- `neg-practice-03-neg1-l5-l6` — تمرین کارگاه نگارش ۱: درس ۵ نوشته ذهنی (۱): جانشین‌سازی و درس ۶ نوشته ذهنی (۲): سنجش و مقا
- `neg-practice-04-neg1-l7-l8` — تمرین کارگاه نگارش ۱: درس ۷ نوشته ذهنی (۳): ناسازی معنایی یا تضاد مفاهیم و درس ۸ نوشته‌های
- `neg-practice-05-neg2-l1-l2` — تمرین کارگاه نگارش ۲: درس ۱ اجزای نوشته: ساختار و محتوا و درس ۲ گسترش محتوا (۱): زمان و مک
- `neg-practice-06-neg2-l3-l4` — تمرین کارگاه نگارش ۲: درس ۳ گسترش محتوا (۲): شخصیت و درس ۴ گسترش محتوا (۳): گفت‌وگو
- `neg-practice-07-neg2-l5-l6` — تمرین کارگاه نگارش ۲: درس ۵ سفرنامه و درس ۶ کاهش محتوا: خلاصه‌نویسی
- `neg-practice-08-neg3-l1-l2` — تمرین کارگاه نگارش ۳: درس ۱ خاطره‌نگاری و درس ۲ نگارش ادبی (۱): نثر ادبی
- `neg-practice-09-neg3-l3-l4` — تمرین کارگاه نگارش ۳: درس ۳ نگارش ادبی (۲): قطعه ادبی و درس ۴ نامه‌نگاری
- `neg-practice-10-neg3-l5-l6` — تمرین کارگاه نگارش ۳: درس ۵ نگارش علمی: مقاله‌نویسی (۱) و درس ۶ نگارش علمی: مقاله‌نویسی (۲

</details>

<details><summary><code>SiteFreeResourcesCompletion1406.kt</code> — 3</summary>

- `site-res-01` — چطور از فیلم‌های رایگان آلاء استفاده کنی: ببین، مکث کن، حل کن، تست بزن
- `site-res-02` — چطور از کتاب تست استفاده کنی: درسنامه فعال، تست پایه تا دشوار، مرور نکات
- `site-res-03` — منابع رایگان اینترنتی که باید بشناسی: سنجش، رشد، آلاء، فرادرس

</details>

<details><summary><code>SiteGozinehMethodsCompletion1406.kt</code> — 4</summary>

- `site-goz-01` — تکنیک بسط دادن (تفصیل): با اضافه کردن جزئیات، مطلب را ماندگار کن
- `site-goz-02` — تکنیک یادگاری: رمز و نشانه بساز تا مطلب یادت بماند
- `site-goz-03` — یادگیری چندحسی: چشم، گوش و دست را با هم به کار بگیر
- `site-goz-04` — نقشه ذهنی و جعبه لایتنر: بهترین ابزار حفظ طولانی‌مدت

</details>

<details><summary><code>SiteKanoonMethodsCompletion1406.kt</code> — 4</summary>

- `site-kan-01` — برنامه راهبردی و برنامه شخصی: دو برنامه‌ای که هر داوطلب کانون دارد
- `site-kan-02` — دفتر برنامه‌ریزی و رقابت با خود: هر روز یک دقیقه بنویس، هر هفته بهتر شو
- `site-kan-03` — روش سه روز یک بار: اول آزمون بده، بعد دو روز و نیم همه درس‌ها را بخوان
- `site-kan-04` — منطق دوران جمع‌بندی: اول امتحان، بعد مطالعه

</details>

<details><summary><code>SiteKanoonPathCompletion1406.kt</code> — 4</summary>

- `site-kan-05` — مسیر پنج‌مرحله‌ای مطالعه: از کتاب درسی تا جمع‌بندی
- `site-kan-06` — تحلیل آزمون: سوال‌ها را به چهار دسته تقسیم کن و نقشه مطالعه بساز
- `site-tst-01` — دفتر خطا و جزوه شخصی هوشمند: فقط سوال‌های اشتباهت را مرور کن
- `site-tst-02` — تعادل‌های مطالعه: نه افراط در یک درس، نه تفریط در درس دیگر

</details>

<details><summary><code>SiteTopperExperienceCompletion1406.kt</code> — 2</summary>

- `site-top-01` — سبک مطالعه رتبه‌های برتر: قبل، حین و بعد از مطالعه چه می‌کنند؟
- `site-top-02` — مدیریت گوشی و زمان به روش رتبه‌های برتر: پومودورو و کیفیت مهم‌تر از کمیت

</details>

<details><summary><code>SocialHumanitiesTipsCompletion1406.kt</code> — 1</summary>

- `hum-tip-01` — پنج شاخه انسانی و ویژگی هر کدام و ساختار دفترچه کنکور

</details>

<details><summary><code>SocialStudyTipsCompletion1406.kt</code> — 5</summary>

- `sm-tip-01` — چهار روش خلاصه‌نویسی: کدام روش برای کدام درس؟
- `sm-tip-02` — مقابله با مطالعه نوسانی: شش راه برای اینکه هر روز بخوانی
- `sm-tip-03` — خودت سوال طرح کن: مثل طراح فکر کن
- `sm-tip-04` — مدیریت گوشی و اسکرول بی‌پایان: نه گفتن آگاهانه یعنی احترام به خود
- `sm-tip-05` — فاکتورهای مهم درس خواندن: هشت فاکتور که مطالعه را می‌سازد

</details>

<details><summary><code>StudyMethodsCompletion1406.kt</code> — 4</summary>

- `methods1406-01-sq3r` — روش خواندن پنج‌مرحله‌ای (SQ3R): متن‌های بلند انسانی و عربی را چطور بخوانیم؟
- `methods1406-02-memory-palace` — قصر حافظه: فهرست‌ها، شعر و تعریف‌ها را در خانه خودت جا بده
- `methods1406-03-interleaving` — درهم‌آمیزی: مبحث‌های شبیه به هم را قاطی بخوان تا سر جلسه قاطی نکنی
- `methods1406-04-arabic-study` — روش مطالعه عربی: ترجمه اول، قواعد دوم — از «صیغه یعنی چی» تا ۲۰ دقیقه روزانه

</details>

<details><summary><code>StudyMethodsPlanningCompletion1406.kt</code> — 2</summary>

- `study_05_daily_weekly_planning` — برنامه‌ریزی مطالعه روزانه و هفتگی برای کنکور
- `study_06_sleep_focus_phone` — خواب، تمرکز و مدیریت گوشی و حواس‌پرتی

</details>

<details><summary><code>ZeroToHundredMasterCurriculum1405.kt</code> — 5</summary>

- `arabic_step01_alphabet_diacritics_nouns` — پله ۱ عربی (از منفی صفر): جدول کامل حرکات (ـَ ـِ ـُ)، اسم، فعل، حرف، مثنی و جمع با اعراب ر
- `arabic_step03_complete_14_sigha_tables` — پله ۳ عربی: جدول فوق‌منظم ۱۴ صیغه ماضی، مضارع، امر و نهی + ضمایر با اعراب دقیق
- `english_step01_pronouns_tobe_sentence_table` — پله ۱ زبان انگلیسی (از منفی صفر): جدول کامل ضمایر، am/is/are/was/were و فرمول جمله‌سازی به
- `english_step03_all_tenses_step_by_step_table` — پله ۳ زبان انگلیسی: جدول فوق‌منظم تمام ۸ زمان انگلیسی به ترتیب پیش‌نیاز با توضیح ۱۰۰٪ فارس
- `fonoon_00_zero_to_100_all_24_arrayeh_step_by_step` — پله ۱ علوم و فنون (از منفی صفر): آموزش پله‌به‌پله تمام ۲۴ آرایه ادبی از ساده‌ترین تا پیشرف

</details>


## پاک‌سازی تکراری‌ها (hark/dedupe-clutter)

۵۳ درس که همان موضوع یا همان درس کتاب را دوباره درس می‌دادند در `LessonIdAliases.DEDUPE` (شناسهٔ قدیمی → درس نگه‌داشته) آمده‌اند:
از مسیر اصلی کنار رفته‌اند، متنشان دست‌نخورده در «کتابخانهٔ اختیاری ← نسخه‌های قبلی» است و پیشرفت/نشانک با `remapProgress` منتقل می‌شود.
`BookIndex1406.ownedByV7Index` هم این کلیدها را می‌شناسد تا جایگاه‌های «تکمیلی» نمایهٔ کتاب برایشان ساخته نشود.
سه پوشهٔ تک/دودرسی ادغام شدند (`computeSubcategoryFolder`): هویت اجتماعی ۵ ← ۴، سلامت ۵ ← ۴، روش مطالعه ۲ ← ۱.
برگرداندن هر مورد = حذف یک خط. هیچ شناسهٔ `found1406-` بازنشسته نشده است.
