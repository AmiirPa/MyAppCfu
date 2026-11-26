package com.example.data.curriculum

/**
 * دفترچه‌های شبیه‌ساز جامع و زمان‌دار برای بستن کامل گام ۹۹ و گام ۱۰۰ مسیر ۱۴۰۶:
 * ۱) شبیه‌ساز جامع امتحانات نهایی دوازدهم انسانی ۱۴۰۵ (پوشش همهٔ دروس غیرفارسی)
 * ۲) شبیه‌ساز کامل کنکور سراسری انسانی و فرهنگیان ۱۴۰۶ (دفترچه ۱ + دفترچه ۲ + فرهنگیان)
 */
object Konkoor1406FullSimulatorPaper {

    val papers: List<PastKonkoorExamPaper> = listOf(
        PastKonkoorExamPaper(
            id = "sim_nahaee_1405_all_non_farsi",
            year = 1405,
            title = "شبیه‌ساز جامع امتحان نهایی دوازدهم ۱۴۰۵ — همهٔ دروس غیرفارسی (۲۰ سؤال استاندارد)",
            sessionTitle = "نهایی خرداد ۱۴۰۵ (جامع)",
            badge = "نهایی جامع ۱۴۰۵",
            bookletNumber = 1,
            startTime = "۰۸:۰۰ صبح",
            endTime = "۱۰:۰۰ صبح",
            isFarhangianSpecial = false,
            totalTimeMinutes = 90,
            description = "ارزیابی جامع استاندارد امتحان نهایی پایه دوازدهم انسانی شامل عربی ۳، دین و زندگی ۳، ریاضی و آمار ۳، علوم و فنون ۳، زبان انگلیسی ۳، فلسفه ۲، جامعه‌شناسی ۳، تاریخ ۳، جغرافیا ۳، سلامت و هویت اجتماعی.",
            subjectTimings = listOf(
                SubjectTimingInfo("عربی ۳ و دینی ۳", 5, 20, 240, "دقت بر ترجمه، قواعد دوازدهم و پیام آیات"),
                SubjectTimingInfo("ریاضی ۳، فنون ۳ و زبان ۳", 6, 30, 300, "تقطیع، آرایه‌ها، احتمال، دنباله و گرامر Vision 3"),
                SubjectTimingInfo("فلسفه ۲، جامعه ۳، تاریخ ۳، جغرافیا ۳، سلامت و هویت", 9, 40, 265, "تحلیل مفهومی و تطبیق دقیق با کتاب درسی")
            ),
            questions = listOf(
                QuizQuestionItem(
                    id = "sim_nah_01", subjectId = "arabic", difficultyTag = "نهایی دوازدهم • عربی ۳",
                    questionText = "در آیهٔ «وَمَا أَرْسَلْنَاکَ إِلَّا رَحْمَةً لِلْعَالَمِینَ» کدام اسلوب به کار رفته است؟",
                    options = listOf("لای نفی جنس", "مفعول مطلق نوعی", "استثنای تام مثبت", "اسلوب حصر (استثنای مفرغ)"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "چون جمله منفی است و مستثنی‌منه حذف شده، اسلوب حصر (فقط / جز ... نیست) است.",
                    shortcutTechnique = "نفی + إِلّا بدون مستثنی‌منه = اسلوب حصر (ترجمه با «فقط»)"
                ),
                QuizQuestionItem(
                    id = "sim_nah_02", subjectId = "arabic", difficultyTag = "نهایی دوازدهم • عربی ۳",
                    questionText = "نقش واژهٔ «مُبْتَسِماً» در جملهٔ «دَخَلَ المُعَلِّمُ الصَّفَّ مُبْتَسِماً» چیست؟",
                    options = listOf("تمییز", "حال مفرده", "مفعول به", "صفت"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "«مُبْتَسِماً» اسم مشتق نکرهٔ منصوب است که حالت صاحب‌حال معرفه («المُعَلِّمُ») را هنگام وقوع فعل بیان می‌کند.",
                    shortcutTechnique = "پاسخ پرسش «چگونه؟» + اسم مشتق منصوب برای فاعل معرفه = حال"
                ),
                QuizQuestionItem(
                    id = "sim_nah_03", subjectId = "arabic", difficultyTag = "نهایی دوازدهم • عربی ۳",
                    questionText = "کدام گزینه «تمییز» دارد؟",
                    options = listOf("ذَهَبْنا صَباحاً", "اشتَرَیْتُ کِتاباً جَدیداً", "أَنا أَکْثَرُ مِنْکَ مالاً", "جَلَسَ الوَلَدُ هادِئاً"),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "اسم نکرهٔ منصوبِ جامد پس از اسم تفضیل («أَکْثَرُ ... مالاً») تمییز است و ابهام جمله را برطرف می‌کند.",
                    shortcutTechnique = "أَفْعَل (اسم تفضیل) + اسم نکرهٔ منصوب = تمییز!"
                ),
                QuizQuestionItem(
                    id = "sim_nah_04", subjectId = "dini", difficultyTag = "نهایی دوازدهم • دینی ۳",
                    questionText = "طبق کتاب دین و زندگی ۳، «توحید در ربوبیت» به چه معناست؟",
                    options = listOf(
                        "تدبیر، مدیریت و پرورش سراسر جهان هستی تنها به دست خداوند است",
                        "انسان در برابر سرنوشت هیچ اختیاری ندارد",
                        "پرستش صرفاً در عبادات فردی خلاصه می‌شود",
                        "خداوند تنها آفرینندهٔ جهان است و پس از خلقت کاری به ادارهٔ آن ندارد"
                    ),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "ربوبیت به معنای مالکیت، تدبیر و پرورش مستمر جهان است و توحید ربوبی یعنی تنها مدبر عالم خداست.",
                    shortcutTechnique = "خالقیّت = آفریدن | ربوبیّت = تدبیر و پرورش دادن"
                ),
                QuizQuestionItem(
                    id = "sim_nah_05", subjectId = "dini", difficultyTag = "نهایی دوازدهم • دینی ۳",
                    questionText = "کدام سنت الهی بیانگر آن است که خداوند پس از مهلت دادن به گنهکاران، نعمت‌ها را به شکل فریبنده به آن‌ها می‌دهد تا در غفلت فرو روند؟",
                    options = listOf("سنت املا و استدراج", "سنت توفیق", "سنت امداد عام", "سنت ابتلا و آزمایش"),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "سنت املا و استدراج یعنی مهلت دادن و کشاندن تدریجی ستمگران به سوی عذاب هنگام غفلت در ناز و نعمت.",
                    shortcutTechnique = "املا = مهلت دادن | استدراج = پله‌پله به سوی عذاب بردن"
                ),
                QuizQuestionItem(
                    id = "sim_nah_06", subjectId = "math", difficultyTag = "نهایی دوازدهم • ریاضی ۳",
                    questionText = "در دنبالهٔ حسابی با جملهٔ اول `a₁ = 4` و قدر نسبت `d = 3`، جملهٔ دهم (`a₁₀`) کدام است؟",
                    options = listOf("27", "30", "31", "34"),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "فرمول جملهٔ عمومی: `a_n = a₁ + (n - 1)d => a₁₀ = 4 + 9(3) = 4 + 27 = 31`.",
                    shortcutTechnique = "از جمله اول تا دهم ۹ گام داریم: 4 + 9×3 = 31"
                ),
                QuizQuestionItem(
                    id = "sim_nah_07", subjectId = "math", difficultyTag = "نهایی دوازدهم • ریاضی ۳",
                    questionText = "در پرتاب یک تاس سالم، اگر بدانیم عدد روآمده زوج است، احتمال آنکه عدد روآمده اول باشد چقدر است؟",
                    options = listOf("1/6", "1/3", "1/2", "2/3"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "فضای شرط (اعداد زوج) برابر `{2, 4, 6}` (۳ عضو) است. تنها عدد اول این مجموعه `2` است؛ پس احتمال برابر `1/3` است.",
                    shortcutTechnique = "احتمال شرطی: فضای نمونه را به شرطِ معلوم `{2,4,6}` محدود کن ← ۱ از ۳"
                ),
                QuizQuestionItem(
                    id = "sim_nah_08", subjectId = "fonoon", difficultyTag = "نهایی دوازدهم • فنون ۳",
                    questionText = "در بیت «دود اگر بالا نشیند کسر شأن شعله نیست / جای چشم ابرو نگیرد گرچه او بالاتر است» کدام آرایهٔ برجستهٔ دوازدهم وجود دارد؟",
                    options = listOf("لف و نشر مشوش", "پارادوکس", "حسن تعلیل", "اسلوب معادله"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "مصراع دوم مصداق و مثلِ مصراع اول است و می‌توان بین دو مصراع «همان طور که» گذاشت ← اسلوب معادله.",
                    shortcutTechnique = "دو مصراع مستقل + امکان قرار دادن «همان طور که» = اسلوب معادله"
                ),
                QuizQuestionItem(
                    id = "sim_nah_09", subjectId = "fonoon", difficultyTag = "نهایی دوازدهم • فنون ۳",
                    questionText = "پایه‌گذار شعر نو (نیمایی) که تساوی طول مصراع‌ها را شکست ولی وزن عروضی را حفظ کرد، کیست؟",
                    options = listOf("ایرج میرزا", "محمدتقی بهار", "نیما یوشیج", "پروین اعتصامی"),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "نیما یوشیج با شعر «افسانه» و «ققنوس» وزن عروضی را حفظ کرد اما کوتاهی و بلندی مصراع‌ها را تابع معنا قرار داد.",
                    shortcutTechnique = "شعر نیمایی = وزن دارد، تساوی مصراع ندارد!"
                ),
                QuizQuestionItem(
                    id = "sim_nah_10", subjectId = "english", difficultyTag = "نهایی دوازدهم • زبان ۳",
                    questionText = "Choose the grammatically correct sentence (Vision 3):",
                    options = listOf(
                        "The book which I bought yesterday is very useful.",
                        "The book whom I bought yesterday is very useful.",
                        "The book where I bought yesterday is very useful.",
                        "The book who I bought yesterday is very useful."
                    ),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "مرجع ضمیر موصولی `The book` غیرانسان است، پس باید از `which` استفاده شود.",
                    shortcutTechnique = "غیرانسان = which | انسان فاعل = who | انسان مفعول = whom"
                ),
                QuizQuestionItem(
                    id = "sim_nah_11", subjectId = "english", difficultyTag = "نهایی دوازدهم • زبان ۳",
                    questionText = "Complete the sentence: `Before the guests arrived, my mother ___ dinner.`",
                    options = listOf("will cook", "cooks", "has cooked", "had cooked"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "پختن شام پیش از رسیدن مهمان‌ها (کار قدیمی‌تر در گذشته) انجام شده، پس باید گذشتهٔ کامل (`had cooked`) بیاید.",
                    shortcutTechnique = "Before + گذشتهٔ ساده ⇐ طرف دیگر گذشتهٔ کامل (had + P.P.)"
                ),
                QuizQuestionItem(
                    id = "sim_nah_12", subjectId = "philosophy", difficultyTag = "نهایی دوازدهم • فلسفه ۲",
                    questionText = "از دیدگاه ملاصدرا، اصالت از آنِ چیست و چه نسبتی با ماهیت دارد؟",
                    options = listOf(
                        "ماهیت اصیل است و وجود امری اعتباری است",
                        "وجود اصیل است و ماهیت حد و قالبِ اعتباریِ وجود است",
                        "هر دو به یک اندازه اصیل و واقعی‌اند",
                        "هیچ‌یک از وجود و ماهیت واقعیت ندارند"
                    ),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "در حکمت متعالیهٔ ملاصدرا، «وجود» اصیل و دارای مراتب تشکیکی است و «ماهیت» امری انتزاعی و اعتباری است.",
                    shortcutTechnique = "ملاصدرا = اصالت وجود + تشکیک وجود + حرکت جوهری"
                ),
                QuizQuestionItem(
                    id = "sim_nah_13", subjectId = "philosophy", difficultyTag = "نهایی دوازدهم • فلسفه ۲",
                    questionText = "کدام اصل فلسفی بیان می‌کند که هر معلولی صرفاً از علتِ متناسب با خود پدید می‌آید؟",
                    options = listOf("اصل عدم تناقض", "اصل سنخیت میان علت و معلول", "اصل اصالت ماهیت", "اصل شک دستوری"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "اصل سنخیت بیان می‌کند بین علت و معلول تناسب وجودی برقرار است و هر چیزی از هر چیزی صادر نمی‌شود.",
                    shortcutTechnique = "تناسب میان علت و معلول = اصل سنخیت"
                ),
                QuizQuestionItem(
                    id = "sim_nah_14", subjectId = "sociology", difficultyTag = "نهایی دوازدهم • جامعه‌شناسی ۳",
                    questionText = "کدام رویکرد علوم اجتماعی، خود را صرفاً به توصیف واقعیت محدود نمی‌کند بلکه به نقد و اصلاح ساختارهای ناعادلانه می‌پردازد؟",
                    options = listOf("رویکرد تجربی محض", "رویکرد تبیینی", "رویکرد تفسیری", "رویکرد انتقادی"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "رویکرد انتقادی به داوری ارزشی و رهایی‌بخش دربارهٔ ساختارهای قدرت و نابرابری اجتماعی می‌پردازد.",
                    shortcutTechnique = "تبیینی = قانون علمی | تفسیری = فهم معنا | انتقادی = نقد و اصلاح"
                ),
                QuizQuestionItem(
                    id = "sim_nah_15", subjectId = "sociology", difficultyTag = "نهایی دوازدهم • جامعه‌شناسی ۳",
                    questionText = "جامعه‌شناسی اثباتی (پوزیتیویستی) به کدام روش پژوهشی تکیهٔ اصلی دارد؟",
                    options = listOf("روش کمی، آماری و الگوگرفته از علوم طبیعی", "تفسیر متون ادبی", "شهود عرفانی", "نقد تاریخی بدون آمار"),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "رویکرد تبیینی (پوزیتیویستی) معتقد است علوم اجتماعی نیز باید با روش تجربی و کمیِ علوم طبیعی پیش بروند.",
                    shortcutTechnique = "پوزیتیویسم = الگوبرداری از فیزیک و روش کمی/آماری"
                ),
                QuizQuestionItem(
                    id = "sim_nah_16", subjectId = "history", difficultyTag = "نهایی دوازدهم • تاریخ ۳",
                    questionText = "نخستین حرکت فراگیر مردمی ایران در عصر قاجار که با فتوای میرزای شیرازی به لغو یک امتیاز انحصاری انجامید کدام بود؟",
                    options = listOf("ملی شدن صنعت نفت", "نهضت مشروطه", "نهضت تحریم تنباکو", "قیام جنگل"),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "در پی واگذاری امتیاز رژی (تنباکو) به تالبوت انگلیسی در دورهٔ ناصرالدین‌شاه، فتوای میرزای شیرازی باعث لغو آن شد.",
                    shortcutTechnique = "میرزای شیرازی + امتیاز رژی = نهضت تنباکو (۱۲۷۰ ش)"
                ),
                QuizQuestionItem(
                    id = "sim_nah_17", subjectId = "history", difficultyTag = "نهایی دوازدهم • تاریخ ۳",
                    questionText = "قانون ملی شدن صنعت نفت ایران در چه تاریخی در مجلس تصویب شد؟",
                    options = listOf("۲۸ مرداد ۱۳۳۲", "۱۵ خرداد ۱۳۴۲", "۱۴ مرداد ۱۲۸۵", "۲۹ اسفند ۱۳۲۹"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "طرح ملی شدن صنعت نفت در سراسر کشور در ۲۹ اسفند ۱۳۲۹ تصویب شد.",
                    shortcutTechnique = "مشروطه = ۱۴ مرداد ۱۲۸۵ | ملی‌شدن نفت = ۲۹ اسفند ۱۳۲۹"
                ),
                QuizQuestionItem(
                    id = "sim_nah_18", subjectId = "geography", difficultyTag = "نهایی دوازدهم • جغرافیا ۳",
                    questionText = "در چرخهٔ مدیریت بحران (جغرافیای کاربردی)، اقداماتی مانند مقاوم‌سازی ساختمان‌ها پیش از وقوع زلزله در کدام مرحله قرار می‌گیرد؟",
                    options = listOf("ارزیابی خسارت", "پیشگیری و کاهش اثرات", "پاسخ و امدادرسانی", "بازسازی"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "مقاوم‌سازی و رعایت استانداردهای ساخت‌وساز پیش از حادثه در مرحلهٔ پیشگیری و کاهش خطر قرار دارد.",
                    shortcutTechnique = "قبل از حادثه = پیشگیری و آمادگی | حین حادثه = پاسخ | بعد = بازسازی"
                ),
                QuizQuestionItem(
                    id = "sim_nah_19", subjectId = "general_humanities", difficultyTag = "نهایی دوازدهم • سلامت و بهداشت",
                    questionText = "واکسیناسیون در کدام سطح از سطوح پیشگیری (سلامت و بهداشت ۱۲) قرار می‌گیرد؟",
                    options = listOf("پیشگیری سطح سوم", "توان‌بخشی", "پیشگیری سطح اول", "پیشگیری سطح دوم"),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "واکسیناسیون، تغذیهٔ سالم و بهداشت فردی پیش از بروز بیماری انجام می‌شوند و جزو پیشگیری سطح اول هستند.",
                    shortcutTechnique = "سطح ۱ = پیش از بیماری (واکسن) | سطح ۲ = غربالگری | سطح ۳ = توان‌بخشی"
                ),
                QuizQuestionItem(
                    id = "sim_nah_20", subjectId = "social_identity", difficultyTag = "نهایی دوازدهم • هویت اجتماعی",
                    questionText = "کدام مورد جزو «هویت اکتسابی» انسان محسوب می‌شود؟",
                    options = listOf("شغل و مهارت تخصصی", "محل تولد", "جنسیت", "نژاد"),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "هویت اکتسابی با انتخاب، تلاش و ارادهٔ فرد به دست می‌آید (مانند شغل، تحصیلات و باورهای انتخابی).",
                    shortcutTechnique = "انتصابی = بدون انتخاب ما (نژاد/محل تولد) | اکتسابی = با تلاش و انتخاب ما"
                )
            )
        ),
        PastKonkoorExamPaper(
            id = "sim_konkoor_1406_full_humanities_farhangian",
            year = 1405,
            title = "شبیه‌ساز کامل کنکور انسانی و فرهنگیان ۱۴۰۶ — دفترچه ۱ + ۲ + فرهنگیان (۲۵ سؤال جامع)",
            sessionTitle = "شبیه‌ساز جامع ۱۴۰۶",
            badge = "شبیه‌ساز جامع ۱۴۰۶",
            bookletNumber = 1,
            startTime = "۰۸:۰۰ صبح",
            endTime = "۱۱:۴۵ صبح",
            isFarhangianSpecial = true,
            totalTimeMinutes = 120,
            description = "شبیه‌ساز جامع زمان‌دار شامل هر ۸ درس تخصصی کنکور انسانی (ریاضی، فنون، جامعه، روان‌شناسی، عربی، تاریخ و جغرافیا، فلسفه و منطق، اقتصاد) + دفترچه اختصاصی فرهنگیان (قرائتی و هوش معلمی).",
            subjectTimings = KonkoorPastExamsArchive.defaultBooklet1Timings +
                KonkoorPastExamsArchive.defaultBooklet2Timings +
                KonkoorPastExamsArchive.defaultFarhangianBookletTimings,
            questions = listOf(
                // دفترچه ۱: ریاضی، فنون، جامعه، روان‌شناسی
                QuizQuestionItem(
                    id = "sim1406_01", subjectId = "math", difficultyTag = "دفترچه ۱ • ریاضی و آمار",
                    questionText = "مجموع ریشه‌های معادلهٔ `2x² - 10x + 7 = 0` چقدر است؟",
                    options = listOf("5", "7/2", "-7/2", "-5"),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "مجموع ریشه‌ها برابر `S = -b / a = -(-10) / 2 = 5` است.",
                    shortcutTechnique = "S = -b/a ⇒ 10/2 = 5 (بدون نیاز به حل دلتا!)"
                ),
                QuizQuestionItem(
                    id = "sim1406_02", subjectId = "math", difficultyTag = "دفترچه ۱ • ریاضی و آمار",
                    questionText = "اگر واریانس ۵ داده برابر `9` باشد و به همهٔ داده‌ها `4` واحد اضافه کنیم، انحراف معیار جدید چقدر است؟",
                    options = listOf("9", "13", "3", "7"),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "افزودن یک عدد ثابت به همهٔ داده‌ها، واریانس و انحراف معیار را تغییر نمی‌دهد؛ پس انحراف معیار همان `√9 = 3` است.",
                    shortcutTechnique = "جمع و تفریق روی همه داده‌ها ⇐ پراکندگی ثابت می‌ماند!"
                ),
                QuizQuestionItem(
                    id = "sim1406_03", subjectId = "math", difficultyTag = "دفترچه ۱ • ریاضی و آمار",
                    questionText = "به ازای کدام ارزش‌های `p` و `q`، گزارهٔ `p ⟹ ~q` «نادرست (F)» است؟",
                    options = listOf("p = F و q = F", "p = T و q = T", "p = T و q = F", "p = F و q = T"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "شرطی فقط وقتی `T ⟹ F` باشد نادرست است؛ یعنی `p = T` و `~q = F` (که یعنی `q = T`).",
                    shortcutTechnique = "شرطی غلط ⇐ مقدم T و تالی F ⇐ p=T و q=T"
                ),
                QuizQuestionItem(
                    id = "sim1406_04", subjectId = "fonoon", difficultyTag = "دفترچه ۱ • علوم و فنون",
                    questionText = "تقطیع هجایی واژهٔ «آسمان» در عروض فارسی کدام است؟",
                    options = listOf("- - -", "- U - U", "U - -", "- U -"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "آ (بلند: -) + سِ (کوتاه: U) + مان (بلند: -). طبق قاعدهٔ عروض کتاب علوم و فنون، «مصوت بلند + نون ساکن» (مان) یک هجای بلند (-) محسوب می‌شود نه کشیده (- U) ← تقطیع دقیقِ «آسمان» برابر «- U -» است.",
                    shortcutTechnique = "«آ» بلند (-) + «سِ» کوتاه (U) + «مان» بلند (-) [مصوت بلند + ن = بلند!] ← - U -"
                ),
                QuizQuestionItem(
                    id = "sim1406_05", subjectId = "fonoon", difficultyTag = "دفترچه ۱ • علوم و فنون",
                    questionText = "کدام ویژگی، شاخصهٔ بارز «سبک عراقی» در مقایسه با سبک خراسانی است؟",
                    options = listOf(
                        "گرایش شدید به مسائل سیاسی مشروطه",
                        "غلبه‌داشتن قالب قصیده و لحن حماسی",
                        "اوج گرفتن قالب غزل و گسترش مضامین عرفانی و عاشقانه",
                        "کاربرد فراوان واژه‌های عامیانه و مضمون‌سازی‌های پیچیدهٔ هندی"
                    ),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "در سبک عراقی (قرن ۷ و ۸، دورهٔ سعدی، مولوی و حافظ)، قالب غزل و مضامین عرفانی و عاشقانه به اوج رسید.",
                    shortcutTechnique = "خراسانی = قصیده/حماسه | عراقی = غزل/عرفان | هندی = تک‌بیت/مضمون‌سازی"
                ),
                QuizQuestionItem(
                    id = "sim1406_06", subjectId = "fonoon", difficultyTag = "دفترچه ۱ • علوم و فنون",
                    questionText = "در عبارت «سپر انداختن» کدام آرایهٔ ادبی به کار رفته است؟",
                    options = listOf("کنایه (از تسلیم شدن)", "جناس تام", "تلمیح", "تضاد"),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "سپر انداختن دو معنای نزدیک (رها کردن سپر) و دور (تسلیم شدن) دارد و مقصود معنای دور است ← کنایه.",
                    shortcutTechnique = "عبارت با معنای ظاهری ممکن + معنای واقعی پنهان = کنایه"
                ),
                QuizQuestionItem(
                    id = "sim1406_07", subjectId = "sociology", difficultyTag = "دفترچه ۱ • جامعه‌شناسی",
                    questionText = "کدام مورد نمونهٔ «کنش اجتماعی» است؟",
                    options = listOf("خواب دیدن در شب", "پلک زدن غیرارادی در برابر نور شدید", "ضربان قلب هنگام دویدن", "سلام کردن به همسایه هنگام ورود به ساختمان"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "کنش اجتماعی رفتاری آگاهانه، ارادی و معنادار است که با توجه به دیگران انجام می‌شود.",
                    shortcutTechnique = "کنش اجتماعی = آگاهانه + ارادی + ناظر به دیگران"
                ),
                QuizQuestionItem(
                    id = "sim1406_08", subjectId = "sociology", difficultyTag = "دفترچه ۱ • جامعه‌شناسی",
                    questionText = "وقتی فردی به دلیل تغییر شغل و افزایش تحصیلات به طبقهٔ اجتماعی بالاتری می‌رود، چه نوع تحرکی رخ داده است؟",
                    options = listOf("تحرک افقی", "تحرک عمودی صعودی", "تحرک عمودی نزولی", "تحرک مکانی"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "جابه‌جایی از یک قشر اجتماعی به قشر بالاتر، تحرک عمودی صعودی نامیده می‌شود.",
                    shortcutTechnique = "تغییر منزلت به بالا = عمودی صعودی | هم‌سطح = افقی"
                ),
                QuizQuestionItem(
                    id = "sim1406_09", subjectId = "psychology", difficultyTag = "دفترچه ۱ • روان‌شناسی",
                    questionText = "ظرفیت حافظهٔ کوتاه‌مدت (کاری) طبق نظریهٔ جورج میلر چقدر است؟",
                    options = listOf("۱ تا ۳ واحد", "۷ ± ۲ واحد (۵ تا ۹ واحد)", "۲۰ تا ۳۰ واحد", "نامحدود"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "حافظهٔ کوتاه‌مدت محدود است و به طور میانگین بین ۵ تا ۹ واحد اطلاعاتی (۷ ± ۲) را نگه می‌دارد.",
                    shortcutTechnique = "حافظه کوتاه‌مدت = ۷±۲ واحد (شماره تلفن!) | بلندمدت = نامحدود"
                ),
                QuizQuestionItem(
                    id = "sim1406_10", subjectId = "psychology", difficultyTag = "دفترچه ۱ • روان‌شناسی",
                    questionText = "اگر یادگیری زبان آلمانی باعث شود لغات زبان انگلیسی را که قبلاً یاد گرفته بودی فراموش کنی، کدام نوع تداخل رخ داده است؟",
                    options = listOf("سرکوب حافظه", "فراموشی حسی", "تداخل پیش‌گستر", "تداخل پس‌گستر"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "وقتی آموختهٔ جدید (آلمانی) مزاحم یادآوری آموختهٔ قدیم (انگلیسی) شود، به آن تداخل «پس‌گستر» می‌گویند.",
                    shortcutTechnique = "جدید ← قدیم را خراب کند = پس‌گستر | قدیم ← جدید را خراب کند = پیش‌گستر"
                ),
                // دفترچه ۲: عربی، تاریخ و جغرافیا، فلسفه و منطق، اقتصاد
                QuizQuestionItem(
                    id = "sim1406_11", subjectId = "arabic", difficultyTag = "دفترچه ۲ • عربی تخصصی",
                    questionText = "ترجمهٔ دقیق عبارت «کانَ الفَلّاحونَ یَزْرَعونَ القَمْحَ» کدام است؟",
                    options = listOf(
                        "کشاورزان گندم می‌کاشتند.",
                        "کشاورزان گندم کاشته بودند.",
                        "کشاورزان گندم خواهند کاشت.",
                        "کشاورزان گندم کاشتند."
                    ),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "ترکیب «کانَ + فعل مضارع» همیشه ماضی استمراری («می‌کاشتند») ترجمه می‌شود.",
                    shortcutTechnique = "کانَ + مضارع = می‌... (ماضی استمراری)"
                ),
                QuizQuestionItem(
                    id = "sim1406_12", subjectId = "arabic", difficultyTag = "دفترچه ۲ • عربی تخصصی",
                    questionText = "در کدام گزینه «جملهٔ وصفیه» وجود دارد؟",
                    options = listOf(
                        "یَقْرَأُ الطّالِبُ الکِتابَ",
                        "رَأَیْتُ الطّالِبَ یَقْرَأُ الکِتابَ",
                        "رَأَیْتُ طالِباً یَقْرَأُ الکِتابَ",
                        "الطّالِبُ یَقْرَأُ الکِتابَ"
                    ),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "جملهٔ پس از اسم نکره («طالِباً یَقْرَأُ») جملهٔ وصفیه است؛ اما پس از اسم معرفه («الطّالِبَ یَقْرَأُ») جملهٔ حالیه است.",
                    shortcutTechnique = "نکره + جمله = وصفیه | معرفه + جمله = حالیه"
                ),
                QuizQuestionItem(
                    id = "sim1406_13", subjectId = "history", difficultyTag = "دفترچه ۲ • تاریخ",
                    questionText = "کدام سلسله پس از ورود اسلام، نخستین حکومت کاملاً مستقل ایرانی را از سیستان پایه‌گذاری کرد و شعر فارسی را در دربار ترویج داد؟",
                    options = listOf("سلجوقیان", "ایلخانان", "افشاریان", "صفاریان"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "یعقوب لیث صفاری از سیستان برخاست و نخستین حاکم کاملاً مستقل ایرانی پس از اسلام بود که گفت «چیزی که من اندر نیابم چرا باید گفت؟» و شعر فارسی را در دربار ترویج کرد.",
                    shortcutTechnique = "یعقوب لیث صفاری (سیستان) = نخستین حکومت کاملاً مستقل ایرانی و حامی رسمی شعر فارسی!"
                ),
                QuizQuestionItem(
                    id = "sim1406_14", subjectId = "history", difficultyTag = "دفترچه ۲ • تاریخ",
                    questionText = "پیمان ترکمنچای که موجب جدایی بخش‌های دیگری از قفقاز و برقراری حق کاپیتولاسیون شد در زمان کدام پادشاه قاجار امضا گردید؟",
                    options = listOf("آقامحمدخان قاجار", "فتحعلی‌شاه قاجار", "ناصرالدین‌شاه قاجار", "مظفرالدین‌شاه قاجار"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "هر دو عهدنامهٔ گلستان و ترکمنچای در پی جنگ‌های ایران و روسیه در زمان فتحعلی‌شاه قاجار منعقد شدند.",
                    shortcutTechnique = "گلستان و ترکمنچای = هر دو در دورهٔ فتحعلی‌شاه قاجار"
                ),
                QuizQuestionItem(
                    id = "sim1406_15", subjectId = "geography", difficultyTag = "دفترچه ۲ • جغرافیا",
                    questionText = "اگر ساعت در شهر A روی نصف‌النهار ۴۵ درجهٔ شرقی، ۱۲ ظهر باشد، ساعت در شهر B روی نصف‌النهار ۶۰ درجهٔ شرقی چند است؟",
                    options = listOf("۱۰ صبح", "۱۱ صبح", "۱۳ (۱ بعدازظهر)", "۱۴ (۲ بعدازظهر)"),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "اختلاف طول جغرافیایی ۱۵ درجه است (معادل ۱ ساعت). چون شهر B شرقی‌تر است، ۱ ساعت جلوتر یعنی ۱۳ است.",
                    shortcutTechnique = "هر ۱۵ درجه = ۱ ساعت | حرکت به شرق = جمع (+) | حرکت به غرب = منها (-)"
                ),
                QuizQuestionItem(
                    id = "sim1406_16", subjectId = "geography", difficultyTag = "دفترچه ۲ • جغرافیا",
                    questionText = "مهم‌ترین عامل بارش‌های زمستانی غرب و شمال‌غرب ایران کدام تودهٔ هواست؟",
                    options = listOf("تودهٔ هوای مدیترانه‌ای", "تودهٔ هوای موسمی هند", "پرفشار جنب‌حاره", "تودهٔ هوای استوایی"),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "تودهٔ هوای مرطوب مدیترانه‌ای از سمت غرب وارد ایران شده و با برخورد به رشته‌کوه زاگرس عامل اصلی بارش زمستانی ایران است.",
                    shortcutTechnique = "بارش زمستانی ایران = تودهٔ هوای مدیترانه‌ای"
                ),
                QuizQuestionItem(
                    id = "sim1406_17", subjectId = "philosophy", difficultyTag = "دفترچه ۲ • منطق دهم",
                    questionText = "نسبت میان دو مفهوم «انسان» و «نویسنده» در منطق کدام است؟",
                    options = listOf("عموم و خصوص مطلق", "عموم و خصوص من‌وجه", "تباین", "تساوی"),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "هر نویسنده‌ای انسان است، اما برخی انسان‌ها نویسنده نیستند ← عموم و خصوص مطلق.",
                    shortcutTechnique = "یکی کاملاً داخل دیگری = عموم و خصوص مطلق"
                ),
                QuizQuestionItem(
                    id = "sim1406_18", subjectId = "philosophy", difficultyTag = "دفترچه ۲ • فلسفه",
                    questionText = "کدام قضیه، نقیض قضیهٔ «همهٔ فلزها جامدند» (موجبهٔ کلیه) است؟",
                    options = listOf(
                        "هیچ فلزی جامد نیست",
                        "برخی فلزها جامدند",
                        "برخی فلزها جامد نیستند",
                        "همهٔ جامدها فلزند"
                    ),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "نقیض موجبهٔ کلیه (همهٔ الف ب است)، سالبهٔ جزئیه (برخی الف ب نیست) است.",
                    shortcutTechnique = "در نقیض، هم کمیت (کلی↔جزئی) و هم کیفیت (مثبت↔منفی) برعکس می‌شود!"
                ),
                QuizQuestionItem(
                    id = "sim1406_19", subjectId = "economics", difficultyTag = "دفترچه ۲ • اقتصاد",
                    questionText = "اگر تولید ناخالص داخلی کشوری ۱۰۰۰ میلیارد تومان، استهلاک ۱۰۰ میلیارد و جمعیت ۱۰ میلیون نفر باشد، تولید خالص داخلی سرانه چقدر است؟",
                    options = listOf("۸۰ هزار تومان", "۹۰ هزار تومان", "۱۰۰ هزار تومان", "۱۱۰ هزار تومان"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "تولید خالص = `1000 - 100 = 900` میلیارد تومان. سرانه = `900,000,000,000 ÷ 10,000,000 = 90,000` تومان.",
                    shortcutTechnique = "خالص = ناخالص − استهلاک | سرانه = تقسیم بر جمعیت"
                ),
                QuizQuestionItem(
                    id = "sim1406_20", subjectId = "economics", difficultyTag = "دفترچه ۲ • اقتصاد",
                    questionText = "در یک بازار رقابتی، اگر قیمت تعیین‌شده «بالاتر از قیمت تعادلی» باشد چه وضعیتی رخ می‌دهد؟",
                    options = listOf("تعادل پایدار بازار", "کاهش تولیدکنندگان", "مازاد تقاضا (کمبود کالا)", "مازاد عرضه (فزونی کالا)"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "در قیمت بالاتر از تعادل، تولیدکنندگان کالای بیشتری عرضه می‌کنند ولی خریداران کمتر می‌خرند ← مازاد عرضه.",
                    shortcutTechnique = "قیمت بالا = مازاد عرضه | قیمت پایین = کمبود (مازاد تقاضا)"
                ),
                // دفترچه ۳: اختصاصی فرهنگیان (تعلیم و تربیت اسلامی + هوش و استعداد معلمی)
                QuizQuestionItem(
                    id = "sim1406_21", subjectId = "farhangian", difficultyTag = "دفترچه فرهنگیان • قرائتی",
                    questionText = "در کتاب «مهارت‌های معلمی» استاد قرائتی، تفاوت اصلی فصل دوم و فصل سوم کتاب چیست؟",
                    options = listOf(
                        "فصل دوم دربارهٔ نمره‌دهی و فصل سوم دربارهٔ اردوهای مدرسه است",
                        "فصل دوم دربارهٔ اولیا و فصل سوم دربارهٔ مدیران است",
                        "فصل دوم دربارهٔ ویژگی‌ها (صفات) معلم و فصل سوم دربارهٔ وظایف (کارهای عملی) معلم است",
                        "هر دو فصل دربارهٔ ارزش علم و دانش‌آموز است"
                    ),
                    correctOptionIndex = 2,
                    zeroLevelSolution = "فصل ۱: ارزش کار معلم (۱۲ مورد) | فصل ۲: ویژگی‌ها و صفات معلم (۳۳ صفت) | فصل ۳: وظایف معلم (۳۴ وظیفه).",
                    shortcutTechnique = "فصل ۱ = ارزش | فصل ۲ = صفت (چطور باشد) | فصل ۳ = وظیفه (چکار کند)"
                ),
                QuizQuestionItem(
                    id = "sim1406_22", subjectId = "farhangian", difficultyTag = "دفترچه فرهنگیان • تعلیم و تربیت",
                    questionText = "طبق کتاب مهارت‌های معلمی، کدام مورد از «صفات معلم» (فصل دوم) است و نه وظیفهٔ او؟",
                    options = listOf("صبر و حوصله در برابر پرسش‌های مکرر", "مشورت با همکاران", "جبران کمبودهای درسی شاگرد", "پاسخ به شبهات شاگردان"),
                    correctOptionIndex = 0,
                    zeroLevelSolution = "صبر و حوصله یک ویژگی شخصیتی (صفت — فصل دوم) است، در حالی که پاسخ به شبهات، مشورت و جبران کمبودها کار و تکلیف (وظیفه — فصل سوم) هستند.",
                    shortcutTechnique = "صفت = ویژگی درونی | وظیفه = کار و اقدام عملی"
                ),
                QuizQuestionItem(
                    id = "sim1406_23", subjectId = "farhangian", difficultyTag = "دفترچه فرهنگیان • هوش معلمی",
                    questionText = "در الگوی عددی `3, 7, 15, 31, ___` عدد بعدی کدام است؟",
                    options = listOf("65", "47", "55", "63"),
                    correctOptionIndex = 3,
                    zeroLevelSolution = "هر عدد برابر «۲ برابر عدد قبلی به اضافهٔ ۱» است: `31 × 2 + 1 = 63` (همچنین اختلاف‌ها 4، 8، 16، 32 هستند).",
                    shortcutTechnique = "اختلاف‌ها دو برابر می‌شوند: +4, +8, +16, +32 ⇒ 31 + 32 = 63"
                ),
                QuizQuestionItem(
                    id = "sim1406_24", subjectId = "farhangian", difficultyTag = "دفترچه فرهنگیان • هوش معلمی",
                    questionText = "علی از رضا قدبلندتر است، اما از سارا کوتاه‌تر است. مریم از رضا کوتاه‌تر است. کوتاه‌ترین فرد کیست؟",
                    options = listOf("سارا", "مریم", "علی", "رضا"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "ترتیب از بلند به کوتاه: سارا > علی > رضا > مریم. پس کوتاه‌ترین فرد «مریم» است.",
                    shortcutTechnique = "سریع زنجیره بکش: سارا > علی > رضا > مریم"
                ),
                QuizQuestionItem(
                    id = "sim1406_25", subjectId = "farhangian", difficultyTag = "دفترچه فرهنگیان • هوش معلمی",
                    questionText = "اگر ساعت در آینهٔ تخت، `۰۳:۲۰` را نشان دهد، ساعت واقعی چند است؟",
                    options = listOf("۰۹:۲۰", "۰۸:۴۰", "۰۹:۴۰", "۰۸:۲۰"),
                    correctOptionIndex = 1,
                    zeroLevelSolution = "برای یافتن ساعت واقعی از روی تصویر آینه، عدد را از `۱۱:۶۰` کم می‌کنیم: `11:60 - 03:20 = 08:40`.",
                    shortcutTechnique = "فرمول طلایی ساعت آینه‌ای: همیشه از ۱۱:۶۰ کم کن!"
                )
            )
        )
    )
}
