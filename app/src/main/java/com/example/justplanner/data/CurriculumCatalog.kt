package com.example.justplanner.data

import com.example.justplanner.model.CurriculumTopic
import com.example.justplanner.model.LessonSection
import com.example.justplanner.model.NahayiExamSpec
import com.example.justplanner.model.Subject
import com.example.justplanner.model.SubjectCategory
import com.example.justplanner.model.SubjectPriority
import com.example.justplanner.model.SubjectWeight

object CurriculumCatalog {

    val subjects: List<Subject> by lazy {
        listOf(
            Subject(
                id = "fonoon_zero",
                title = "علوم و فنون ادبی ۱، ۲ و ۳",
                shortTitle = "علوم و فنون",
                gradesCovered = "دهم، یازدهم و دوازدهم",
                category = SubjectCategory.KONKOOR_HUMANITIES,
                priority = SubjectPriority.HIGH_COEFFICIENT,
                weight = SubjectWeight.HEAVY,
                konkoorCoefficient = "ضریب ۸ کنکور انسانی (بالاترین ضریب!)",
                isKonkoorTested = true,
                isNahayiExam = true,
                totalPages = 360, // دهم ۱۰۸ + یازدهم ۱۱۸ + دوازدهم ۱۳۴
                chapUrl = "https://chap.sch.ir/books?title=%D8%B9%D9%84%D9%88%D9%85+%D9%88+%D9%81%D9%86%D9%88%D9%86+%D8%A7%D8%AF%D8%A8%DB%8C",
                omissionsKonkoor = "حذفیات رسمی سنجش کنکور: بخش‌های «پژوهش»، «برای مطالعه آزاد»، کارگاه‌های صرفاً کلاسی فاقد نکته جدید و فهرست منابع انتهای کتاب. ⚠️ توجه مهم: تمام متن اصلی تاریخ ادبیات، سبک‌شناسی، قافیه، عروض و آرایه‌های هر سه پایه کاملاً جزو منابع اصلی کنکور است و فصل حذفی ندارد.",
                nahayiExamNote = "در امتحانات نهایی یازدهم (فنون ۲) و دوازدهم (فنون ۳)، کل متن کتاب و کارگاه تحلیل فصل سوال می‌آید؛ حذفیات کنکور شامل امتحان نهایی نیست.",
                defaultBookLocation = BookLocation.SCHOOL,
                accentColorHex = 0xFFD97706,
                description = "بالاترین ضریب کل کنکور انسانی (ضریب ۸). ترکیبی از تاریخ ادبیات، سبک‌شناسی، عروض سماعی، قافیه و آرایه‌ها.",
                mentorNote = "هرگز یکجا نخوان! جداگانه پیش برو: عروض و آرایه روزی ۲۰ دقیقه تمرین عملی، تاریخ ادبیات در مسیر مدرسه.",
                topics = listOf(
                    CurriculumTopic(
                        id = "fonoon_10_qafiye",
                        subjectId = "fonoon_zero",
                        gradeLabel = "پایه دهم",
                        title = "علوم و فنون دهم — قافیه، ردیف و واج‌آرایی",
                        subtitle = "پایه و پیش‌نیاز تمام مباحث عروض و آرایه",
                        estimatedMinutes = 40,
                        pageCount = 108,
                        zeroLevelIntro = "از صفر: اول ردیف (کلمه تکراریِ هم‌معنی آخر مصراع) را خط بزن؛ کلمه قبل از آن قافیه است.",
                        sections = listOf(
                            LessonSection("قانون ۱: پیدا کردن ردیف و قافیه", "در «آب زنید راه را هین که نگار می‌رسد»، «می‌رسد» ردیف است و «نگار / یار» کلمات قافیه هستند.", "قاعده طلایی: اگر کلمه تکراری آخر مصراع‌ها معنی متفاوت داشت، ردیف نیست و خودش قافیه است!"),
                            LessonSection("قانون ۲: تشبیه و استعاره پایه", "تشبیه ۴ رکن دارد (مشبه، مشبه‌به، ادات، وجه شبه). اگر فقط مشبه‌به بیاید و مشبه حذف شود، استعاره است.")
                        ),
                        nahayiKeyPoints = listOf("تشخیص حروف اصلی و الحاقی قافیه", "تعریف دقیق واج‌آرایی و سجع با مثال از کتاب دهم")
                    ),
                    CurriculumTopic(
                        id = "fonoon_11_arooz",
                        subjectId = "fonoon_zero",
                        gradeLabel = "پایه یازدهم",
                        title = "علوم و فنون یازدهم — تقطیع هجایی و اوزان همسان",
                        subtitle = "شروع اصولی عروض بدون حفظ کردن فرمول‌های سخت",
                        estimatedMinutes = 45,
                        pageCount = 118,
                        zeroLevelIntro = "هجای کوتاه (U): صامت + مصوت کوتاه (بَ، کِ، دُ). هجای بلند (–): صامت + مصوت بلند (با، بی، بو) یا ۳ حرفی (در، من).",
                        sections = listOf(
                            LessonSection("گام اول: تبدیل بیت به خط خوانش", "بیت را طوری بنویس که تلفظ می‌کنی؛ تشدید دو حرف است و «و» عطف معمولاً هجای کوتاه (ُ) خوانده می‌شود."),
                            LessonSection("اختیارات شاعری پایه", "بلند خواندن مصوت کوتاه در پایان مصراع و حذف همزه از پرکاربردترین قوانین عروض یازدهم است.")
                        ),
                        nahayiKeyPoints = listOf("رسم خط عروضی دقیق", "تعیین وزن پایه‌های همسان مانند مفاعیلن و فاعلاتن")
                    ),
                    CurriculumTopic(
                        id = "fonoon_12_sabk",
                        subjectId = "fonoon_zero",
                        gradeLabel = "پایه دوازدهم",
                        title = "علوم و فنون دوازدهم — سبک‌شناسی قرن ۱۲ تا معاصر + آرایه ترکیبی",
                        subtitle = "مهم‌ترین فصل امتحان نهایی خرداد ۱۴۰۶ و تست‌های کنکور",
                        estimatedMinutes = 45,
                        pageCount = 134,
                        zeroLevelIntro = "در دوازدهم، ویژگی‌های زبانی، ادبی و فکری دوره بازگشت، بیداری و معاصر را به صورت جدولی یاد بگیر.",
                        sections = listOf(
                            LessonSection("سبک دوره بیداری (مشروطه)", "ساده‌شدن نثر، ورود واژگان سیاسی-اجتماعی (قانون، وطن، آزادی) و تغییر قالب‌های شعری.", "در نهایی خرداد جدول مقایسه سبک‌ها همیشه ۴ تا ۵ نمره قطعی دارد!"),
                            LessonSection("آرایه‌های پرتکرار دوازدهم", "ایهام، ایهام تناسب، حسن تعلیل، اسلوب معادله و متناقض‌نما (پارادوکس) بیشترین سهم تست کنکور را دارند.")
                        ),
                        nahayiKeyPoints = listOf("تفاوت اسلوب معادله و تمثیل", "ویژگی‌های شعر نیمایی و شعر سپید")
                    )
                )
            ),
            Subject(
                id = "math_zero",
                title = "ریاضی و آمار ۱، ۲ و ۳",
                shortTitle = "ریاضی و آمار",
                gradesCovered = "دهم، یازدهم و دوازدهم",
                category = SubjectCategory.ZERO_BOOTCAMP,
                priority = SubjectPriority.WEAKNESS_RESCUE,
                weight = SubjectWeight.HEAVY,
                konkoorCoefficient = "ضریب ۶ کنکور انسانی (ترازساز شدید!)",
                isKonkoorTested = true,
                isNahayiExam = true,
                totalPages = 378, // دهم ۱۱۸ + یازدهم ۱۲۴ + دوازدهم ۱۳۶
                chapUrl = "https://chap.sch.ir/books?title=%D8%B1%DB%8C%D8%A7%D8%B6%DB%8C+%D9%88+%D8%A2%D9%85%D8%A7%D8%B1",
                omissionsKonkoor = "حذفیات رسمی سنجش کنکور: بخش‌های «تاریخ علم / سرگذشت ریاضی‌دانان»، پاورقی‌های خارج از ارزشیابی، محتوای رمزینه‌های QR و اثبات‌های حاشیه‌ای غیرالزامی. ⚠️ تمام فصل‌های معادله، تابع، آمار، احتمال، منطق ریاضی و الگوها ۱۰۰٪ جزو منابع اصلی کنکور هستند.",
                nahayiExamNote = "برای ترمیم معدل ریاضی و آمار ۳ دوازدهم: بیش از ۸۰٪ سوالات امتحان نهایی عیناً از «کار در کلاس» و «تمرین‌های پایان درس» طرح می‌شود.",
                defaultBookLocation = BookLocation.SCHOOL,
                accentColorHex = 0xFFDC2626,
                description = "دومین ضریب بالای انسانی (ضریب ۶). چون بیشتر داوطلبان انسانی ریاضی را سفید می‌گذارند، فقط ۳۰ تا ۴۵٪ زدن ترازت را منفجر می‌کند!",
                mentorNote = "پیش‌نیازها را رعایت کن: اول ۲ هفته پایه (کسر، علامت، معادله درجه ۱ و ۲ دهم)، بعد هم‌زمان آمار دوازدهم (بسیار ساده‌تر و نمره‌آور).",
                topics = listOf(
                    CurriculumTopic(
                        id = "math_10_eq",
                        subjectId = "math_zero",
                        gradeLabel = "پایه دهم",
                        title = "ریاضی و آمار دهم — فصل ۱: معادله درجه دوم و روش دلتا",
                        subtitle = "پیش‌نیاز الزامی تمام پایه‌ها برای شروع از زیر صفر",
                        estimatedMinutes = 45,
                        pageCount = 118,
                        zeroLevelIntro = "معادله ax² + bx + c = 0 را فقط با یک فرمول طلایی می‌شکنیم: Δ = b² - 4ac. اگر Δ > 0 باشد دو ریشه دارد.",
                        sections = listOf(
                            LessonSection("گام صفر: قانون علامت‌ها و اتحاد مربع", "منفی در منفی = مثبت؛ در جمعِ هم‌علامت جمع می‌کنیم، غیرهم‌علامت کم می‌کنیم و علامت بزرگ‌تر را می‌گذاریم."),
                            LessonSection("گام ۱: حل با دلتا (Δ)", "اول ضرایب a, b, c را با علامت جدا بنویس، سپس Δ را حساب کن و در فرمول x = (-b ± √Δ) / 2a بگذار.", "۹۰٪ بی‌دقتی‌ها در فراموش کردن علامت منفی پشت b است!")
                        ),
                        nahayiKeyPoints = listOf("رسم سهمی با راس x = -b/2a", "کاربرد معادله درجه ۲ در مسائل سود و زیان")
                    ),
                    CurriculumTopic(
                        id = "math_11_logic_func",
                        subjectId = "math_zero",
                        gradeLabel = "پایه یازدهم",
                        title = "ریاضی و آمار یازدهم — آشنایی با منطق ریاضی و توابع",
                        subtitle = "فصل بسیار شیرین و سریع‌النتیجه برای داوطلب انسانی",
                        estimatedMinutes = 45,
                        pageCount = 124,
                        zeroLevelIntro = "ارزش گزاره‌ها (درست T / نادرست F) و ترکیب عطفی/فصلی/شرطی هیچ محاسبه سختی ندارد و ۲ تست قطعی کنکور است!",
                        sections = listOf(
                            LessonSection("گزاره شرطی (p ⇒ q)", "گزاره شرطی فقط در یک حالت نادرست است: مقدم درست (T) و تالی نادرست (F)!"),
                            LessonSection("توابع خطی و قدرمطلق", "تشخیص دامنه، برد و مقدار تابع f(x) با جایگذاری مستقیم اعداد ساده.")
                        ),
                        nahayiKeyPoints = listOf("جدول ارزش گزاره‌های مرکب", "محاسبه شاخص قیمت و خط فقر")
                    ),
                    CurriculumTopic(
                        id = "math_12_stat",
                        subjectId = "math_zero",
                        gradeLabel = "پایه دوازدهم",
                        title = "ریاضی و آمار دوازدهم — فصل ۱ و ۲: شمارش، احتمال و الگوهای خطی",
                        subtitle = "مهم‌ترین منبع ترمیم معدل خرداد ۱۴۰۶ (نمره ۱۵+ دست‌یافتنی!)",
                        estimatedMinutes = 50,
                        pageCount = 136,
                        zeroLevelIntro = "اصل ضرب و اصل جمع در شمارش بسیار ملموس است: اگر کارها پشت سر هم انجام شوند ضرب، اگر به جای هم باشند جمع.",
                        sections = listOf(
                            LessonSection("احتمال پایه و پیشامدهای مستقل", "P(A) = تعداد حالات مطلوب تقسیم بر کل حالات فضای نمونه.", "در نهایی خرداد ۱۴۰۶، تمرین‌های فصل آمار و احتمال حداقل ۸ نمره دارند!"),
                            LessonSection("الگوهای خطی و غیرخطی", "یافتن جمله عمومی دنباله حسابی tn = a + (n-1)d.")
                        ),
                        nahayiKeyPoints = listOf("حل تمرین‌های رسم نمودار و رگرسیون خطی", "مسائل ترکیب و جایگشت ساده کتاب دوازدهم")
                    )
                )
            ),
            Subject(
                id = "arabic_zero",
                title = "عربی، زبان قرآن ۱، ۲ و ۳ (تخصصی انسانی)",
                shortTitle = "عربی انسانی",
                gradesCovered = "دهم، یازدهم و دوازدهم",
                category = SubjectCategory.ZERO_BOOTCAMP,
                priority = SubjectPriority.WEAKNESS_RESCUE,
                weight = SubjectWeight.HEAVY,
                konkoorCoefficient = "ضریب ۵ کنکور انسانی",
                isKonkoorTested = true,
                isNahayiExam = true,
                totalPages = 270, // دهم ۹۰ + یازدهم ۹۰ + دوازدهم ۹۰
                chapUrl = "https://chap.sch.ir/books?title=%D8%B9%D8%B1%D8%A8%DB%8C+%D8%A7%D9%86%D8%B3%D8%A7%D9%86%DB%8C",
                omissionsKonkoor = "حذفیات رسمی سنجش کنکور: بخش‌های «البحث العلمی»، برخی بخش‌های «للمطالعة» (مطالعه آزاد پایان درس‌ها) و اصطلاحات پژوهشی حاشیه‌ای. ⚠️ تمام لغات المعجم، متن اصلی دروس، ترجمه و قواعد سه پایه کاملاً جزو منابع اصلی کنکور است.",
                nahayiExamNote = "امتحانات نهایی عربی ۲ (یازدهم) و عربی ۳ (دوازدهم): ترجمه متن، لغت المعجم، حوار و قواعد تمرین‌های کتاب ۱۰۰٪ بارم‌بندی دارند.",
                defaultBookLocation = BookLocation.SCHOOL,
                accentColorHex = 0xFF0B8A78,
                description = "نیمی از سوالات عربی کنکور فقط ترجمه و لغت است! با تسلط بر ۱۴ صیغه و روش رد گزینه، از صفر به ۵۰٪ می‌رسی.",
                mentorNote = "هر جلسه عربی را به ۳ قسمت بشکن: ۱۰ دقیقه لغت + ۲۰ دقیقه ۱۴ صیغه/قواعد + ۱۵ دقیقه ترجمه و تحلیل تست.",
                topics = listOf(
                    CurriculumTopic(
                        id = "arabic_10_14sigha",
                        subjectId = "arabic_zero",
                        gradeLabel = "پایه دهم",
                        title = "عربی دهم — ۱۴ صیغه ماضی، مضارع، امر و باب‌های ثلاثی مزید",
                        subtitle = "ستون فقرات عربی از صفر مطلق",
                        estimatedMinutes = 40,
                        pageCount = 90,
                        zeroLevelIntro = "هر فعل عربی شناسنامه دارد: اگر شناسه آخرش آمد ماضی است (ذَهَبَ، ذَهَبُوا)؛ اگر اولش ی/ت/أ/ن آمد مضارع است (یَذهَبُ).",
                        sections = listOf(
                            LessonSection("کد طلایی تشخیص ۶ صیغه پرکاربرد", "ـوا (آنها)، تَ (تو)، تُ (من)، نا (ما)، تُم (شما) در ماضی؛ یَـ (او)، تَـ (تو)، أَ (من)، نَـ (ما) در مضارع.", "در پیاده‌روی مدرسه هر روز ۱ دور ۱۴ صیغه را بلند تکرار کن!"),
                            LessonSection("باب‌های ۸گانه مزید در ۱ نگاه", "إفعال (أَفعَلَ)، تفعیل (فَعَّلَ)، مفاعلة (فاعَلَ)، تفعّل، تفاعل، افتعال، انفعال، استفعال.")
                        ),
                        nahayiKeyPoints = listOf("تبدیل مضارع به امر و نهی", "تشخیص فعل مجهول در ماضی (ضمه اول، کسره ماقبل آخر)")
                    ),
                    CurriculumTopic(
                        id = "arabic_11_rules",
                        subjectId = "arabic_zero",
                        gradeLabel = "پایه یازدهم",
                        title = "عربی یازدهم — ترجمه، عدد و معدود، اسم تفضیل و اسلوب شرط",
                        subtitle = "نهایی یازدهم + ۳۵٪ قواعد کنکور انسانی",
                        estimatedMinutes = 45,
                        pageCount = 90,
                        zeroLevelIntro = "در عربی یازدهم قواعد بسیار منظم‌اند: اسم تفضیل بر وزن أَفْعَل (بزرگ‌تر/بزرگ‌ترین) و ادوات شرط (مَن، إن، ما) دو فعل را مجزوم می‌کنند.",
                        sections = listOf(
                            LessonSection("قواعد عدد و معدود", "اعداد ۱ و ۲ مطابقت دارند؛ ۳ تا ۱۰ برعکسِ مفرد معدود هستند."),
                            LessonSection("فنون رد گزینه در ترجمه", "اول زمان فعل را چک کن (ماضی نقلی/استمراری/مضارع)، سپس مفرد و جمع و ضمایر متصل را بسنج.")
                        ),
                        nahayiKeyPoints = listOf("ترجمه دقیق عبارت‌های «حوار»", "تحلیل صرفی و محل اعرابی ساده")
                    ),
                    CurriculumTopic(
                        id = "arabic_12_syntax",
                        subjectId = "arabic_zero",
                        gradeLabel = "پایه دوازدهم",
                        title = "عربی دوازدهم — حال، تمییز، استثنا، مفعول مطلق و لای نفی جنس",
                        subtitle = "منبع مستقیم امتحان نهایی خرداد ۱۴۰۶ و تست‌های قواعد کنکور",
                        estimatedMinutes = 45,
                        pageCount = 90,
                        zeroLevelIntro = "مفعول مطلق از جنس خودِ فعل است (نَصَرَ نَصراً). حال حالت فاعل/مفعول را در جواب «چگونه؟» بیان می‌کند.",
                        sections = listOf(
                            LessonSection("حال مفرد و جمله حالیه", "اسم نکره منصوب (ضاحکاً) یا واو حالیه + جمله (و هو یبتسم) -> ترجمه با «در حالی که»."),
                            LessonSection("اسلوب استثنا (إلّا)", "تشخیص مستثنی و مستثنی‌منه و ترجمه دقیق جملات حصر (ما ... إلّا = فقط).")
                        ),
                        nahayiKeyPoints = listOf("حفظ واژگان المعجم دروس ۱ تا ۶ دوازدهم", "پاسخ کامل تمرین‌های التمرین الثانی و الثالث")
                    )
                )
            ),
            Subject(
                id = "philosophy_logic",
                title = "منطق (دهم) و فلسفه ۱ و ۲ (یازدهم و دوازدهم)",
                shortTitle = "فلسفه و منطق",
                gradesCovered = "دهم، یازدهم و دوازدهم",
                category = SubjectCategory.KONKOOR_HUMANITIES,
                priority = SubjectPriority.HIGH_COEFFICIENT,
                weight = SubjectWeight.HEAVY,
                konkoorCoefficient = "ضریب ۵ کنکور انسانی",
                isKonkoorTested = true,
                isNahayiExam = true,
                totalPages = 372, // منطق ۱۲۵ + فلسفه۱ ۱۱۲ + فلسفه۲ ۱۳۵
                chapUrl = "https://chap.sch.ir/books?title=%D9%81%D9%84%D8%B3%D9%81%D9%87",
                omissionsKonkoor = "حذفیات رسمی سنجش کنکور: فعالیت‌های ستاره‌دار (*)، بخش‌های «مطالعه آزاد»، پاورقی‌های تاریخی-فلسفی غیرمتنی و برخی خلاصه‌های توصیفی فرعی. ⚠️ متن اصلی تمام درس‌های منطق دهم، فلسفه یازدهم و فلسفه دوازدهم ۱۰۰٪ جزو منابع آزمون هستند.",
                nahayiExamNote = "فلسفه ۱ (یازدهم) و فلسفه ۲ (دوازدهم) هر دو امتحان نهایی دارند؛ پاسخ «خودآزمایی»ها و کلیدواژه‌های دقیق کتاب نمره ۱۸+ می‌آورد.",
                defaultBookLocation = BookLocation.SCHOOL,
                accentColorHex = 0xFF7C3AED,
                description = "درس مفهومی-تحلیلی با ضریب ۵. اول منطق دهم را ببند تا فلسفه یازدهم و دوازدهم برایت کاملاً شفاف شود.",
                mentorNote = "همیشه با ذهن تازه (پارت اول عصر) بخوان؛ بعد از هر پاراگراف به زبان خودت توضیح بده.",
                topics = listOf(
                    CurriculumTopic(
                        id = "logic_10_core",
                        subjectId = "philosophy_logic",
                        gradeLabel = "پایه دهم",
                        title = "منطق دهم — مفهوم و مصداق، نسبت‌های اربع، قضایا و قیاس",
                        subtitle = "پیش‌نیاز قطعی فلسفه و منبع ۱۰ تست مستقیم کنکور",
                        estimatedMinutes = 40,
                        pageCount = 125,
                        zeroLevelIntro = "منطق مثل پازل است: نسبت‌های چهارگانه (تساوی، عموم و خصوص مطلق، من‌وجه، تباین) را با دایره رسم کن تا هیچ‌وقت غلط نزنی.",
                        sections = listOf(
                            LessonSection("نسبت‌های چهارگانه مفاهیم", "انسان و ناطق: تساوی؛ انسان و ایرانی: عموم و خصوص مطلق؛ انسان و سفید: من‌وجه؛ انسان و سنگ: تباین."),
                            LessonSection("انواع مغالطه", "مغالطه اشتراک لفظ، توسل به اکثریت و مصادره به مطلوب هر سال ۲ تست قطعی دارند.")
                        ),
                        nahayiKeyPoints = listOf("تبدیل جملات روزمره به قضایای حملی و شرطی", "تشخیص شکل اول قیاس اقترانی")
                    ),
                    CurriculumTopic(
                        id = "phil_11_12",
                        subjectId = "philosophy_logic",
                        gradeLabel = "یازدهم و دوازدهم",
                        title = "فلسفه ۱ (یازدهم) و فلسفه ۲ (دوازدهم) — معرفت‌شناسی، وجود و علیت",
                        subtitle = "مهم برای هم‌زمان نهایی یازدهم/دوازدهم و کنکور",
                        estimatedMinutes = 45,
                        pageCount = 247,
                        zeroLevelIntro = "مقایسه دیدگاه سقراط، افلاطون، ارسطو، ابن‌سینا، ملاصدرا، دکارت و کانت را در یک جدول ۲ ستونه بنویس.",
                        sections = listOf(
                            LessonSection("اصالت وجود (ملاصدرا) و تشکیک", "همه موجودات در اصل «وجود» مشترکند و در شدت و ضعف (مثل نور) متفاوتند."),
                            LessonSection("قانون علیت و سنخیت علت و معلول", "هر معلولی نیازمند علت است و بین علت و معلول رابطه تناسب (سنخیت) وجود دارد.")
                        ),
                        nahayiKeyPoints = listOf("پاسخ کامل سوالات خودآزمایی فلسفه ۱ و ۲", "مقایسه عقل‌گرایی دکارت و تجربه‌گرایی هیوم")
                    )
                )
            ),
            Subject(
                id = "farhangian_hoosh",
                title = "دفترچه فرهنگیان (هوش معلمی + تعلیم و تربیت اسلامی)",
                shortTitle = "اختصاصی فرهنگیان",
                gradesCovered = "دفترچه ویژه پذیرش دانشگاه فرهنگیان",
                category = SubjectCategory.FARHANGIAN,
                priority = SubjectPriority.HIGH_COEFFICIENT,
                weight = SubjectWeight.LIGHT,
                konkoorCoefficient = "هوش معلمی (ضریب ۳) + تعلیم و تربیت اسلامی (ضریب ۲) • سهم ۱۰٪ کل پذیرش فرهنگیان",
                isKonkoorTested = true,
                isNahayiExam = false,
                totalPages = 190,
                chapUrl = "https://www.sanjesh.org/",
                omissionsKonkoor = "منبع رسمی تعلیم و تربیت اسلامی طبق دفترچه سنجش: مقدمه و سه فصل اول کتاب «مهارت معلمی» (استاد محسن قرائتی) + ۹ درس مصوب دینی دهم و یازدهم (دهم: آهنگ سفر، اعتماد بر او، دوستی با خدا، یاری از نماز و روزه، فضیلت آراستگی، زیبایی پوشیدگی؛ یازدهم: عزت نفس، زمینه‌های پیوند، پیوند مقدس). بخش هوش معلمی کتاب درسی خاص ندارد و مهارتی است.",
                nahayiExamNote = "فرمول رسمی پذیرش فرهنگیان: ۵۰٪ سوابق نهایی (یازدهم و دوازدهم) + ۲۵٪ مصاحبه ارزیابی شایستگی + ۱۵٪ کنکور اختصاصی انسانی + ۱۰٪ دفترچه ویژه فرهنگیان!",
                defaultBookLocation = BookLocation.HOME,
                accentColorHex = 0xFF059669,
                description = "تجربه‌ی کلاس‌داری (مثلاً سرباز معلمی) هم در دفترچه‌ی فرهنگیان و هم در مصاحبه کمک می‌کند.",
                mentorNote = "هفته‌ای ۳ پارت سبک هوش معلمی و مهارت معلمی قرائتی کار کن تا درصدت به ۸۰٪+ برسد!",
                topics = listOf(
                    CurriculumTopic(
                        id = "farh_hoosh_core",
                        subjectId = "farhangian_hoosh",
                        gradeLabel = "دفترچه فرهنگیان",
                        title = "هوش و استعداد معلمی — موقعیت کلاسی، منطقی، کلامی و فضایی",
                        subtitle = "ضریب ۳ اختصاصی فرهنگیان",
                        estimatedMinutes = 35,
                        pageCount = 95,
                        zeroLevelIntro = "در سوالات مدیریت کلاس، همیشه دنبال گزینه‌ای باش که «احترام به دانش‌آموز + ریشه‌یابی علت + پرهیز از تحقیر» را رعایت کند.",
                        sections = listOf(
                            LessonSection("الگوهای عددی و تصویری", "ابتدا اختلاف جمله‌ها، سپس نسبت، سپس الگوهای یکی‌درمیان را بررسی کن."),
                            LessonSection("اصول اخلاق حرفه‌ای معلمی", "عدالت آموزشی، ارتباط سازنده با اولیا و تقویت انگیزه درونی دانش‌آموز.")
                        )
                    ),
                    CurriculumTopic(
                        id = "farh_tarbiat_core",
                        subjectId = "farhangian_hoosh",
                        gradeLabel = "دفترچه فرهنگیان",
                        title = "تعلیم و تربیت اسلامی — ۳ فصل اول مهارت معلمی + دینی مصوب",
                        subtitle = "ضریب ۲ اختصاصی فرهنگیان — بسیار زودبازده",
                        estimatedMinutes = 35,
                        pageCount = 95,
                        zeroLevelIntro = "حجم منبع کم است؛ با ۴ دور مرور می‌توانی به راحتی درصد ۸۵ تا ۹۵٪ بگیری!",
                        sections = listOf(
                            LessonSection("محورهای کتاب مهارت معلمی", "جایگاه رفیع معلم، محبتِ آگاهانه، الگوسازی عملی و صبر تربیتی."),
                            LessonSection("آیات و روایات کلیدی دینی مصوب دهم و یازدهم", "تمرکز بر ارتباط دقیق آیه با پیام تربیتی و توحیدی آن.")
                        )
                    )
                )
            ),
            Subject(
                id = "psychology",
                title = "روان‌شناسی (پایه یازدهم)",
                shortTitle = "روان‌شناسی",
                gradesCovered = "پایه یازدهم (تک‌جلدی)",
                category = SubjectCategory.KONKOOR_HUMANITIES,
                priority = SubjectPriority.STRENGTH_BOOST,
                weight = SubjectWeight.LIGHT,
                konkoorCoefficient = "ضریب ۲ کنکور انسانی (۲۰ تست — تک‌کتابه نقطه قوت تو!)",
                isKonkoorTested = true,
                isNahayiExam = false,
                totalPages = 155,
                chapUrl = "https://chap.sch.ir/books?title=%D8%B1%D9%88%D8%A7%D9%86+%D8%B4%D9%86%D8%A7%D8%B3%DB%8C",
                omissionsKonkoor = "حذفیات رسمی سنجش کنکور: بخش‌های «پژوهش کنید»، «تفکر کنید»، فعالیت‌های گروهی کلاسی و پاورقی‌های زندگینامه غیرمتنی. تمام ۸ فصل متن اصلی کتاب روان‌شناسی یازدهم جزو منابع آزمون هستند.",
                nahayiExamNote = "تک‌کتاب بسیار شیرین با ضریب رسمی ۲؛ کنار دروس سنگین (ریاضی/عربی) برای شارژ روحیه و تثبیت درصد بالای ۸۵٪ چیده می‌شود.",
                defaultBookLocation = BookLocation.HOME,
                accentColorHex = 0xFF10B981,
                description = "درس کم‌حجم و نمره‌آور؛ هدف واقع‌بینانه در این درس درصد بالاست.",
                mentorNote = "نکته حیاتی: پاسخ تست‌ها را دقیقاً طبق متن کتاب یازدهم بده نه اصطلاحات دانشگاهی!",
                topics = listOf(
                    CurriculumTopic(
                        id = "psych_11_memory",
                        subjectId = "psychology",
                        gradeLabel = "پایه یازدهم",
                        title = "روان‌شناسی یازدهم — حافظه، یادگیری، رشد پیاژه و هوش",
                        subtitle = "پرتکرارترین فصل‌های کنکور انسانی",
                        estimatedMinutes = 35,
                        pageCount = 155,
                        zeroLevelIntro = "چون پایه دانشگاهی داری، با سرعت بالا متن کتاب را با تست‌های کنکور ۱۴۰۰ تا ۱۴۰۵ تطبیق بده.",
                        sections = listOf(
                            LessonSection("مراحل حافظه و فراموشی", "حافظه حسی، کوتاه‌مدت (گنجایش ۷±۲)، بلندمدت؛ تداخل پس‌گستر و پیش‌گستر."),
                            LessonSection("محاسبه بهره هوشی و مراحل رشد", "IQ = (سن عقلی ÷ سن تقویمی) × ۱۰۰ و ۴ مرحله رشد شناختی پیاژه.")
                        )
                    )
                )
            ),
            Subject(
                id = "economics",
                title = "اقتصاد (پایه دهم)",
                shortTitle = "اقتصاد",
                gradesCovered = "پایه دهم (تک‌جلدی)",
                category = SubjectCategory.KONKOOR_HUMANITIES,
                priority = SubjectPriority.STRENGTH_BOOST,
                weight = SubjectWeight.MEDIUM,
                konkoorCoefficient = "ضریب ۲ کنکور انسانی (۱۵ تست — تک‌کتابه ۱۶۲ صفحه‌ای!)",
                isKonkoorTested = true,
                isNahayiExam = false,
                totalPages = 162,
                chapUrl = "https://chap.sch.ir/books?title=%D8%A7%D9%82%D8%AA%D8%B5%D8%A7%D8%AF",
                omissionsKonkoor = "حذفیات رسمی سنجش کنکور: بخش‌های «مطالعه آزاد»، پاورقی‌های آماری تاریخ‌گذشته و جداول فرعی غیرآموزشی. تمام متن اصلی، نمودار عرضه و تقاضا و فرمول‌های مسائل جزو منابع قطعی کنکور است.",
                nahayiExamNote = "یک کتاب ۱۶۲ صفحه‌ای با ضریب رسمی ۲! یکی از سریع‌ترین درس‌ها برای گرفتن درصد ۸۰ تا ۹۵٪.",
                defaultBookLocation = BookLocation.HOME,
                accentColorHex = 0xFF0284C7,
                description = "فقط ۱ کتاب در پایه دهم با ضریب رسمی ۲؛ با یادگیری ۶ الگوی ساده مسئله + متن روان، درصدت بالای ۸۵٪ می‌شود.",
                mentorNote = "روزی ۲ مسئله اقتصاد حل کن تا مسائل مالیات، سود، تورم و تولید ناخالص برایت مثل آب خوردن شود.",
                topics = listOf(
                    CurriculumTopic(
                        id = "econ_10_problems",
                        subjectId = "economics",
                        gradeLabel = "پایه دهم",
                        title = "اقتصاد دهم — تولید، عرضه و تقاضا، مسائل سود، مالیات و تورم",
                        subtitle = "۶ الگوی تکراری مسائل + مفاهیم کلیدی",
                        estimatedMinutes = 40,
                        pageCount = 162,
                        zeroLevelIntro = "در مسائل اقتصاد فقط جمع، تفریق و درصد ساده داریم — اصلاً از ظاهر اعداد نترس!",
                        sections = listOf(
                            LessonSection("مالیات پلکانی و سود خالص", "درآمد کل منهای کل هزینه‌ها = سود؛ در مالیات پلکانی هر بازه درآمدی را جداگانه در نرخ خودش ضرب کن."),
                            LessonSection("قانون عرضه و تقاضا", "افزایش قیمت باعث کاهش تقاضا و افزایش عرضه می‌شود؛ نقطه تقاطع = قیمت تعادلی.")
                        )
                    )
                )
            ),
            Subject(
                id = "sociology",
                title = "جامعه‌شناسی ۱، ۲ و ۳",
                shortTitle = "جامعه‌شناسی",
                gradesCovered = "دهم، یازدهم و دوازدهم",
                category = SubjectCategory.KONKOOR_HUMANITIES,
                priority = SubjectPriority.HIGH_COEFFICIENT,
                weight = SubjectWeight.MEDIUM,
                konkoorCoefficient = "ضریب ۵ کنکور انسانی",
                isKonkoorTested = true,
                isNahayiExam = true,
                totalPages = 333, // دهم ۹۸ + یازدهم ۱۱۰ + دوازدهم ۱۲۵
                chapUrl = "https://chap.sch.ir/books?title=%D8%AC%D8%A7%D9%85%D8%B9%D9%87+%D8%B4%D9%86%D8%A7%D8%B3%DB%8C",
                omissionsKonkoor = "حذفیات رسمی سنجش کنکور: بخش‌های «با هم گفت‌وگو کنید»، «مناظره»، «پیوند با زندگی»، تمرین‌های صرفاً گروهی کلاسی و برخی خلاصه‌فصل‌های تکرارشونده. تمام متن اصلی و جداول مقایسه فرهنگ‌ها ۱۰۰٪ منبع سوال است.",
                nahayiExamNote = "جامعه‌شناسی ۲ (یازدهم) و ۳ (دوازدهم) امتحان نهایی دارند؛ با خط‌کشی کلیدواژه و ۵ دور مرور، نمره ۱۹+ قطعی است!",
                defaultBookLocation = BookLocation.HOME,
                accentColorHex = 0xFF4F46E5,
                description = "ضریب ۵ و بسیار زودبازده! هم برای تراز کنکور عالی است و هم برای جهش معدل نهایی خرداد ۱۴۰۶.",
                mentorNote = "کلیدواژه‌ها و قیدها (همه/برخی/تنها) را با رنگ مشخص کن تا تست‌های ترکیبی را ساده بزنی.",
                topics = listOf(
                    CurriculumTopic(
                        id = "soc_10_core",
                        subjectId = "sociology",
                        gradeLabel = "پایه دهم",
                        title = "جامعه‌شناسی ۱ (دهم) — جهان اجتماعی، فرهنگ و هویت",
                        subtitle = "پایه و پیش‌نیاز تمام مباحث جامعه‌شناسی کنکور",
                        estimatedMinutes = 40,
                        pageCount = 98,
                        zeroLevelIntro = "هر درس جامعه‌شناسی دهم یک داستان ساده درباره فرهنگ واقعی، فرهنگ آرمانی و لایه‌های هویت است.",
                        sections = listOf(
                            LessonSection("جهان اجتماعی و فرهنگ (دهم)", "تفاوت فرهنگ حق و باطل، فرهنگ واقعی و آرمانی، و لایه‌های هویت فردی و اجتماعی.")
                        ),
                        nahayiKeyPoints = listOf("تفاوت فرهنگ حق، باطل، واقعی و آرمانی با مثال")
                    ),
                    CurriculumTopic(
                        id = "soc_11_nahayi",
                        subjectId = "sociology",
                        gradeLabel = "پایه یازدهم",
                        title = "جامعه‌شناسی ۲ (یازدهم) — تحول فرهنگی و تاریخ اجتماعی (نهایی)",
                        subtitle = "منبع مستقیم امتحان نهایی یازدهم و کنکور انسانی",
                        estimatedMinutes = 40,
                        pageCount = 110,
                        zeroLevelIntro = "جدول مقایسه فرهنگ‌های جهان اسلام و غرب در یازدهم، هر سال مستقیم در امتحان نهایی و کنکور می‌آید.",
                        sections = listOf(
                            LessonSection("مقایسه فرهنگ‌ها در جامعه‌شناسی ۲", "مقایسه فرهنگ حسی (غربی) با فرهنگ توحیدی (اسلامی) و پیامدهای جهانی‌شدن.")
                        ),
                        nahayiKeyPoints = listOf("جدول مقایسه هویت فرهنگی در قرون وسطی، رنسانس و معاصر")
                    ),
                    CurriculumTopic(
                        id = "soc_12_nahayi",
                        subjectId = "sociology",
                        gradeLabel = "پایه دوازدهم",
                        title = "جامعه‌شناسی ۳ (دوازدهم) — سه رویکرد جامعه‌شناسی و بیداری اسلامی (نهایی)",
                        subtitle = "بسیار پرتکرار و نمره‌آور در امتحان نهایی خرداد ۱۴۰۶",
                        estimatedMinutes = 45,
                        pageCount = 125,
                        zeroLevelIntro = "با یادگیری تفاوت ۳ رویکرد تبیینی، تفسیری و انتقادی، نیمی از امتحان نهایی دوازدهم در مشت توست!",
                        sections = listOf(
                            LessonSection("تحولات جهانی و بیداری اسلامی (دوازدهم)", "بررسی رویکردهای جامعه‌شناسی تبیینی، تفسیری و انتقادی (پرتکرار در نهایی دوازدهم).")
                        ),
                        nahayiKeyPoints = listOf("تفاوت سه رویکرد جامعه‌شناسی در دوازدهم", "مثال‌های دقیق کتاب برای تحول فرهنگی")
                    )
                )
            ),
            Subject(
                id = "history_geo",
                title = "تاریخ ۱، ۲، ۳ و جغرافیا ۱، ۲، ۳",
                shortTitle = "تاریخ و جغرافیا",
                gradesCovered = "دهم، یازدهم و دوازدهم",
                category = SubjectCategory.KONKOOR_HUMANITIES,
                priority = SubjectPriority.NAHAYI_CORE,
                weight = SubjectWeight.MEDIUM,
                konkoorCoefficient = "ضریب ۵ مشترک کنکور انسانی",
                isKonkoorTested = true,
                isNahayiExam = true,
                totalPages = 620,
                chapUrl = "https://chap.sch.ir/books?title=%D8%AA%D8%A7%D8%B1%DB%8C%D8%AE",
                omissionsKonkoor = "حذفیات رسمی سنجش کنکور: در تاریخ: کادرهای «برای مطالعه»، «پیوند با تاریخ» و تصاویر فاقد زیرنویس آموزشی. در جغرافیا: آمار و ارقام ریز جداول غیرکلیدی، «با هم بیندیشیم» و «پیشنهاد پژوهش». ⚠️ متن اصلی، خط زمانی‌ها و نقشه‌های کلیدی ۱۰۰٪ منبع کنکور هستند.",
                nahayiExamNote = "تاریخ ۲ و ۳ و جغرافیا ۳ امتحان نهایی دارند؛ روزی فقط ۴ تا ۵ صفحه بخوان و در ۵ دور مرور ببند.",
                defaultBookLocation = BookLocation.HOME,
                accentColorHex = 0xFFEA580C,
                description = "حجم بالا اما با تقسیم به لقمه‌های کوچک روزانه (۴ صفحه در هر پارت) و ۵ دور مرور، کاملاً قابل جمع‌بندی است.",
                mentorNote = "هرگز تاریخ را انباشته نکن! لقمه کوچک روزانه + مرور فردایش = فراموشی صفر.",
                topics = listOf(
                    CurriculumTopic(
                        id = "hist_10_11",
                        subjectId = "history_geo",
                        gradeLabel = "پایه دهم و یازدهم",
                        title = "تاریخ ۱ (ایران و جهان باستان) + تاریخ ۲ (یازدهم — نهایی)",
                        subtitle = "خط زمانی کوتاه و ۵ کلیدواژه برای هر سلسله",
                        estimatedMinutes = 40,
                        pageCount = 210,
                        zeroLevelIntro = "برای هر درس تاریخ فقط ۵ کلیدواژه بنویس: کی؟ کجا؟ چرا؟ چه شد؟ نتیجه؟",
                        sections = listOf(
                            LessonSection("تاریخ ۱ و ۲ با روش خط زمانی", "از تاریخ‌نگاری و تمدن‌های باستان تا تاریخ اسلام و ایران پیش از مشروطه.")
                        ),
                        nahayiKeyPoints = listOf("علل و نتایج رویدادهای مهم تاریخ ۲ (نهایی یازدهم)")
                    ),
                    CurriculumTopic(
                        id = "hist_12_nahayi",
                        subjectId = "history_geo",
                        gradeLabel = "پایه دوازدهم",
                        title = "تاریخ ۳ (دوازدهم — ایران معاصر از مشروطه تا انقلاب اسلامی)",
                        subtitle = "منبع مستقیم امتحان نهایی خرداد ۱۴۰۶ و کنکور",
                        estimatedMinutes = 45,
                        pageCount = 140,
                        zeroLevelIntro = "تاریخ دوازدهم کاملاً داستانی است؛ اگر به ترتیب زمانی از مشروطه تا دفاع مقدس بخوانی هرگز قاطی نمی‌کنی.",
                        sections = listOf(
                            LessonSection("تاریخ دوازدهم (ایران معاصر — نهایی)", "از مشروطه تا پیروزی انقلاب اسلامی و دفاع مقدس؛ بسیار پرتکرار در نهایی خرداد.")
                        ),
                        nahayiKeyPoints = listOf("علل و نتایج رویدادهای تاریخ معاصر", "قراردادها و نهضت‌های مهم ایران معاصر")
                    ),
                    CurriculumTopic(
                        id = "geo_10_11",
                        subjectId = "history_geo",
                        gradeLabel = "پایه دهم و یازدهم",
                        title = "جغرافیا ۱ (ایران — دهم) + جغرافیا ۲ (ناحیه‌ای — یازدهم)",
                        subtitle = "آب‌وهوا، ناهمواری‌ها و نقشه‌خوانی کنکور",
                        estimatedMinutes = 35,
                        pageCount = 165,
                        zeroLevelIntro = "جغرافیا را همیشه کنار نقشه ایران بخوان؛ هر جا نام کوه یا رود آمد یک بار روی نقشه پیدایش کن.",
                        sections = listOf(
                            LessonSection("جغرافیای ایران و نواحی جهان", "موقعیت جغرافیایی ایران، آب‌وهوا، ناهمواری‌ها و ویژگی نواحی زیست‌بوم.")
                        ),
                        nahayiKeyPoints = listOf("انواع آب‌وهوا و عوامل مؤثر بر اقلیم ایران")
                    ),
                    CurriculumTopic(
                        id = "geo_12_nahayi",
                        subjectId = "history_geo",
                        gradeLabel = "پایه دوازدهم",
                        title = "جغرافیا ۳ (دوازدهم — کاربردی و مدیریت مخاطرات — نهایی)",
                        subtitle = "نمره ۱۸+ در امتحان نهایی کاملاً دست‌یافتنی",
                        estimatedMinutes = 35,
                        pageCount = 105,
                        zeroLevelIntro = "جغرافیای دوازدهم درباره زلزله، سیل، بیابان‌زایی و مدیریت شهری است و بسیار روان و نمره‌آور است.",
                        sections = listOf(
                            LessonSection("جغرافیا دوازدهم (مدیریت بحران و مخاطرات)", "زلزله، سیل، بیابان‌زایی و مدیریت شهر و روستا — نمره ۱۸+ در نهایی آسان است.")
                        ),
                        nahayiKeyPoints = listOf("تعاریف و راه‌کارهای مدیریت مخاطرات جغرافیا ۳")
                    )
                )
            ),
            Subject(
                id = "nahayi_general",
                title = "دروس عمومی امتحانات نهایی (فارسی، دینی، زبان، سلامت و هویت)",
                shortTitle = "عمومی نهایی",
                gradesCovered = "یازدهم و دوازدهم — فقط امتحان نهایی تشریحی!",
                category = SubjectCategory.NAHAYI_GENERAL,
                priority = SubjectPriority.NAHAYI_CORE,
                weight = SubjectWeight.MEDIUM,
                konkoorCoefficient = "⚠️ تست کنکور ندارند! اما بالاترین ضریب سوابق تحصیلی ۶۰٪ را دارند",
                isKonkoorTested = false,
                isNahayiExam = true,
                totalPages = 690,
                chapUrl = "https://chap.sch.ir/",
                omissionsKonkoor = "⚠️ نکته بسیار مهم و رسمی: دروس عمومی (فارسی، دین و زندگی، زبان انگلیسی، سلامت و هویت) از دفترچه تستی کنکور سراسری حذف شده‌اند و فقط در امتحانات نهایی (ایجاد و ترمیم سابقه تحصیلی خرداد) سنجیده می‌شوند. (بجز بخش محدود تعلیم و تربیت اسلامی در دفترچه فرهنگیان). در امتحان نهایی، تمام متن کتاب درسی جزو منبع سوال است.",
                nahayiExamNote = "کلید ترمیم معدل کتبی! فارسی و دینی به تنهایی بخش عظیمی از تراز سوابق تحصیلی را می‌سازند — با ۵ دور مطالعه تشریحی هدف ما معدل بالای ۱۷.۵ در خرداد ۱۴۰۶ است.",
                defaultBookLocation = BookLocation.BACKPACK,
                accentColorHex = 0xFFDB2777,
                description = "شامل فارسی ۲ و ۳، دین و زندگی ۲ و ۳، زبان انگلیسی ۲ و ۳، هویت اجتماعی و سلامت و بهداشت — صرفاً برای سوابق نهایی خرداد ۱۴۰۶.",
                mentorNote = "روزی فقط ۴۰ تا ۵۰ دقیقه ثابت تشریحی بخوان تا تا خرداد ۱۴۰۶ ۵ بار کامل دوره شده باشند!",
                topics = listOf(
                    CurriculumTopic(
                        id = "nahayi_farsi_dini",
                        subjectId = "nahayi_general",
                        gradeLabel = "یازدهم و دوازدهم",
                        title = "فارسی ۲ و ۳ + دین و زندگی ۲ و ۳ (تشریحی نهایی — ۵ دور)",
                        subtitle = "بالاترین ضریب سوابق تحصیلی (ترمیم معدل)",
                        estimatedMinutes = 45,
                        pageCount = 320,
                        zeroLevelIntro = "دینی نهایی با حفظ دقیق پیام آیات و متن درس نمره ۱۹+ می‌دهد؛ فارسی با تفکیک قلمرو زبانی، ادبی و فکری.",
                        sections = listOf(
                            LessonSection("استراتژی نمره ۱۹ در دینی ۲ و ۳ نهایی", "برای هر درس جدول «آیه ⇐ پیام اصلی آیه ⇐ ارتباط با متن» را مرور کن."),
                            LessonSection("استراتژی نمره ۱۸ در فارسی ۲ و ۳ نهایی", "لغت و املا (۴ نمره)، دستور زبان (۴ نمره)، آرایه (۳ نمره)، معنی شعر و نثر (۹ نمره).")
                        ),
                        nahayiKeyPoints = listOf("حل نمونه سوالات نهایی خرداد ۱۳۹۹ تا ۱۴۰۴ با کلید تصحیح", "۵ دور مرور زمان‌بندی‌شده تا خرداد ۱۴۰۶")
                    ),
                    CurriculumTopic(
                        id = "nahayi_english_zero",
                        subjectId = "nahayi_general",
                        gradeLabel = "یازدهم و دوازدهم",
                        title = "زبان انگلیسی ۲ و ۳ (از صفر — لغت + گرامر + رایتینگ نهایی)",
                        subtitle = "۱۰ دقیقه لغت + ۲۰ دقیقه گرامر + ۱۰ دقیقه نمونه سوال نهایی",
                        estimatedMinutes = 40,
                        pageCount = 225,
                        zeroLevelIntro = "برای زبان از صفر نترس! سوالات نهایی زبان بسیار قالبی و تکراری هستند: لغت کتاب + ۴ گرامر اصلی + پاراگراف‌نویسی ساده.",
                        sections = listOf(
                            LessonSection("گرامرهای قطعی نهایی دوازدهم", "مجهول (Passive)، جملات شرطی (Conditional)، جملات موصولی (who/which/that) و پرسش‌های کوتاه (Tag Questions)."),
                            LessonSection("پاراگراف‌نویسی قالب‌دار", "با حفظ ۵ جمله اتصال ساده (First, Also, In addition, Finally) نمره کامل Writing را می‌گیری!")
                        ),
                        nahayiKeyPoints = listOf("حفظ واژگان جدید هر ۳ درس Vision 3 و Vision 2", "تمرین ۵ نمونه Listening و Reading نهایی")
                    ),
                    CurriculumTopic(
                        id = "nahayi_salamat_hoviat",
                        subjectId = "nahayi_general",
                        gradeLabel = "پایه دوازدهم (نهایی)",
                        title = "سلامت و بهداشت دوازدهم + هویت اجتماعی دوازدهم (نمره ۱۹ تا ۲۰)",
                        subtitle = "دروس سبک و بسیار نمره‌آور برای جهش فوری معدل کتبی",
                        estimatedMinutes = 35,
                        pageCount = 145,
                        zeroLevelIntro = "این دو درس فوق‌العاده شیرین و کوتاه هستند؛ با خواندن دقیق متن و حل ۲ نمونه امتحان نهایی به راحتی نمره ۱۹ تا ۲۰ می‌گیری!",
                        sections = listOf(
                            LessonSection("سلامت و بهداشت دوازدهم", "سبک زندگی سالم، تغذیه، پیشگیری از بیماری‌ها و بهداشت روان — خط‌کشی نکات طلایی."),
                            LessonSection("هویت اجتماعی دوازدهم", "لایه‌های هویت ایرانی-اسلامی و تحولات هویتی — دقیقاً هم‌راستا با جامعه‌شناسی!")
                        ),
                        nahayiKeyPoints = listOf("حل ۳ دوره امتحان نهایی خرداد برای سلامت و هویت", "مرور نکات جدول‌ها و تعاریف کلیدی")
                    )
                )
            )
        )
    }

    // Complete 11th & 12th Khordad 1406 Nahayi Exam Tracker for Old-System (نظام قدیم / پیش‌دانشگاهی) with Official Sanjesh Coefficients!
    val nahayiExams1406: List<NahayiExamSpec> by lazy {
        listOf(
            NahayiExamSpec("nh_12_farsi", "nahayi_general", "فارسی ۳ (دوازدهم) ★ اولویت ۱ برای ۲۰", "پایه دوازدهم • ایجاد سابقه", "ضریب ۱۱.۰۹ (بالاترین ضریب کل سوابق! از همین امروز)", "۱۴۰۶/۰۳/۰۲", 160, true),
            NahayiExamSpec("nh_12_fonoon", "fonoon_zero", "علوم و فنون ادبی ۳ (دوازدهم) ★ اولویت ۱", "پایه دوازدهم • ایجاد سابقه", "ضریب ۸.۶۸ نهایی + ضریب ۸ کنکور (تیرِ دونشان!)", "۱۴۰۶/۰۳/۰۵", 134, false),
            NahayiExamSpec("nh_12_dini", "nahayi_general", "دین و زندگی ۳ (دوازدهم) ★ اولویت ۱ برای ۲۰", "پایه دوازدهم • ایجاد سابقه", "ضریب ۸.۴۷ نهایی — آسان‌ترین ۲۰ ترازساز!", "۱۴۰۶/۰۳/۰۸", 135, true),
            NahayiExamSpec("nh_12_math", "math_zero", "ریاضی و آمار ۳ (دوازدهم) ★ اولویت ۱", "پایه دوازدهم • ایجاد سابقه", "ضریب ۷.۷۱ نهایی + ضریب ۶ کنکور (کار در کلاس + تمرین)", "۱۴۰۶/۰۳/۱۱", 136, false),
            NahayiExamSpec("nh_12_geo", "history_geo", "جغرافیا ۳ (دوازدهم) ★ اولویت ۱ برای ۲۰", "پایه دوازدهم • ایجاد سابقه", "ضریب ۷.۷۱ نهایی! کم‌حجم و بسیار راحت برای ۲۰", "۱۴۰۶/۰۳/۱۴", 105, false),
            NahayiExamSpec("nh_12_english", "nahayi_general", "زبان انگلیسی ۳ (دوازدهم) • اولویت ۲", "پایه دوازدهم • ایجاد سابقه", "ضریب ۶.۰۵ نهایی — از الان هفتگی برای ۱۸ تا ۲۰", "۱۴۰۶/۰۳/۱۶", 110, true),
            NahayiExamSpec("nh_12_phil", "philosophy_logic", "فلسفه ۲ (دوازدهم) • اولویت ۲", "پایه دوازدهم • ایجاد سابقه", "ضریب ۵.۵۵ نهایی + ضریب ۵ کنکور (خودآزمایی‌ها)", "۱۴۰۶/۰۳/۱۸", 135, false),
            NahayiExamSpec("nh_12_hist", "history_geo", "تاریخ ۳ (دوازدهم) • اولویت ۲", "پایه دوازدهم • ایجاد سابقه", "ضریب ۵.۳۸ نهایی — ایران معاصر (لقمه ۴ صفحه‌ای)", "۱۴۰۶/۰۳/۲۰", 140, false),
            NahayiExamSpec("nh_12_soc", "sociology", "جامعه‌شناسی ۳ (دوازدهم) • اولویت ۲ برای ۲۰", "پایه دوازدهم • ایجاد سابقه", "ضریب ۴.۹۶ نهایی — ۲۰ تضمینی با کلیدواژه", "۱۴۰۶/۰۳/۲۲", 125, false),
            NahayiExamSpec("nh_12_arabic", "arabic_zero", "عربی تخصصی ۳ (دوازدهم) • اولویت ۲", "پایه دوازدهم • ایجاد سابقه", "ضریب ۴.۳۰ نهایی + ضریب ۵ کنکور (المعجم و ترجمه)", "۱۴۰۶/۰۳/۲۴", 90, false),
            NahayiExamSpec("nh_12_salamat", "nahayi_general", "سلامت و بهداشت (دوازدهم) • ۲۰ سریع", "پایه دوازدهم • ایجاد سابقه", "ضریب ۱.۷۶ نهایی — سبک و نمره ۱۹.۵ تا ۲۰ قطعی", "۱۴۰۶/۰۳/۲۶", 85, true),
            NahayiExamSpec("nh_12_hoviat", "nahayi_general", "هویت اجتماعی (دوازدهم) • ۲۰ سریع", "پایه دوازدهم • ایجاد سابقه", "ضریب ۱.۳۱ نهایی — ۶۰ صفحه هم‌راستا با جامعه‌شناسی", "۱۴۰۶/۰۳/۲۸", 60, true),
            // 11th Grade Nahayi: 6 Mandatory Old-System Record-Creation Exams + 2 Precautionary 1406 Exams
            NahayiExamSpec("nh_11_farsi", "nahayi_general", "فارسی ۲ (یازدهم) ★ ۶ درس قطعی یازدهم", "پایه یازدهم • ایجاد سابقه", "ضریب ۵.۹۵ (بالاترین ضریب پایه یازدهم!)", "۱۴۰۶/۰۳/۰۳", 155, true),
            NahayiExamSpec("nh_11_hist", "history_geo", "تاریخ ۲ (یازدهم) ★ ۶ درس قطعی یازدهم", "پایه یازدهم • ایجاد سابقه", "ضریب ۵.۲۴ سوابق یازدهم — تمرکز برای ۲۰", "۱۴۰۶/۰۳/۰۶", 130, false),
            NahayiExamSpec("nh_11_soc", "sociology", "جامعه‌شناسی ۲ (یازدهم) ★ ۶ درس قطعی یازدهم", "پایه یازدهم • ایجاد سابقه", "ضریب ۴.۸۲ سوابق یازدهم — ۲۰ آسان", "۱۴۰۶/۰۳/۰۹", 110, false),
            NahayiExamSpec("nh_11_dini", "nahayi_general", "دین و زندگی ۲ (یازدهم) ★ ۶ درس قطعی یازدهم", "پایه یازدهم • ایجاد سابقه", "ضریب ۴.۷۸ سوابق یازدهم + منبع فرهنگیان!", "۱۴۰۶/۰۳/۱۲", 130, true),
            NahayiExamSpec("nh_11_arabic", "arabic_zero", "عربی تخصصی ۲ (یازدهم) ★ ۶ درس قطعی یازدهم", "پایه یازدهم • ایجاد سابقه", "ضریب ۴.۲۳ سوابق یازدهم + کنکور", "۱۴۰۶/۰۳/۱۵", 90, false),
            NahayiExamSpec("nh_11_english", "nahayi_general", "زبان انگلیسی ۲ (یازدهم) ★ ۶ درس قطعی یازدهم", "پایه یازدهم • ایجاد سابقه", "ضریب ۳.۳۲ سوابق یازدهم — شروع از صفر", "۱۴۰۶/۰۳/۱۹", 105, true),
            NahayiExamSpec("nh_11_fonoon", "fonoon_zero", "علوم و فنون ۲ (یازدهم) • پوشش احتیاطی ۱۴۰۶", "پایه یازدهم • احتیاطی + کنکور", "مشترک در صورت نهایی‌شدن کل یازدهم در ۱۴۰۶ + ضریب ۸ کنکور", "۱۴۰۶/۰۳/۲۳", 118, false),
            NahayiExamSpec("nh_11_phil", "philosophy_logic", "فلسفه ۱ (یازدهم) • پوشش احتیاطی ۱۴۰۶", "پایه یازدهم • احتیاطی + کنکور", "مشترک در صورت نهایی‌شدن کل یازدهم در ۱۴۰۶ + ضریب ۵ کنکور", "۱۴۰۶/۰۳/۲۵", 112, false)
        )
    }

    fun allTopics(): List<CurriculumTopic> = subjects.flatMap { it.topics }
    fun findSubject(id: String): Subject? = subjects.firstOrNull { it.id == id }
    fun totalCurriculumPages(): Int = subjects.sumOf { it.totalPages }
}
