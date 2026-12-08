package com.example.justplanner.data

import com.example.justplanner.model.QuizQuestion
import com.example.justplanner.model.WalkFlashcard

object QuizAndFlashcardBank {

    val allQuestions: List<QuizQuestion> = listOf(
        // Arabic from Zero
        QuizQuestion(
            id = "q_ar_1",
            subjectId = "arabic_zero",
            topicTitle = "۱۴ صیغه عربی",
            prompt = "کدام گزینه ترجمه دقیق فعل «ذَهَبْتُ» است؟",
            options = listOf("رفتی", "رفتم", "رفتند", "می‌روم"),
            correctIndex = 1,
            explanation = "نشانه «تُ» در آخر فعل ماضی همیشه مخصوص متکلم وحده (من) است؛ پس ذَهَبْتُ یعنی «من رفتم».",
            nahayiDescriptiveAnswer = "ذَهَبْتُ: فعل ماضی، صیغه ۱۳ (متکلم وحده)، ترجمه: رفتم."
        ),
        QuizQuestion(
            id = "q_ar_2",
            subjectId = "arabic_zero",
            topicTitle = "فعل مضارع و آینده",
            prompt = "ترجمه صحیح «سَنَکتُبُ الدَّرسَ» کدام است؟",
            options = listOf("درس را نوشتیم", "درس را می‌نویسم", "درس را خواهیم نوشت", "درس را بنویسید"),
            correctIndex = 2,
            explanation = "حرف «سَـ» بر سر مضارع نشانه آینده است و «نَـ» اول مضارع نشانه صیغه «ما» است -> خواهیم نوشت.",
            nahayiDescriptiveAnswer = "سَنَکتُبُ: مستقبل (آینده)، متکلم مع‌الغیر -> خواهیم نوشت."
        ),
        QuizQuestion(
            id = "q_ar_3",
            subjectId = "arabic_zero",
            topicTitle = "باب‌های ثلاثی مزید",
            prompt = "کلمه «اِستِغفار» مصدر کدام باب ثلاثی مزید است؟",
            options = listOf("إفعال", "تفعیل", "اِستِفعال", "مفاعلة"),
            correctIndex = 2,
            explanation = "کلماتی که با «استـ» شروع می‌شوند و بر وزن «استفعال» هستند از باب استفعال‌اند (ریشه: غ-ف-ر).",
            nahayiDescriptiveAnswer = "وزن استفعال از ریشه غَفَرَ به معنای آمرزش خواستن."
        ),
        QuizQuestion(
            id = "q_ar_4",
            subjectId = "arabic_zero",
            topicTitle = "قواعد پایه و حصر",
            prompt = "در جمله «إنَّما المُؤمِنونَ إخوَةٌ»، واژه «إنَّما» چه معنایی دارد؟",
            options = listOf("شاید", "فقط / جز این نیست که", "هرگز", "زیرا"),
            correctIndex = 1,
            explanation = "«إنَّما» ادات حصر است و همیشه با معنای «فقط / تنها / جز این نیست که» ترجمه می‌شود.",
            nahayiDescriptiveAnswer = "فقط مؤمنان برادران یکدیگرند (اسلوب حصر)."
        ),

        // Math from Zero
        QuizQuestion(
            id = "q_math_1",
            subjectId = "math_zero",
            topicTitle = "اعداد علامت‌دار و اولویت عملیات",
            prompt = "حاصل عبارت «2 + 3 × (-4)» کدام است؟",
            options = listOf("-20", "-10", "14", "-14"),
            correctIndex = 1,
            explanation = "اول ضرب انجام می‌شود: 3 × (-4) = -12. حالا ۲ تومن پول و ۱۲ تومن بدهی داریم: 2 - 12 = -10!",
            nahayiDescriptiveAnswer = "ابتدا ضرب 3×(-4)=-12 سپس جمع با 2 که برابر -10 می‌شود."
        ),
        QuizQuestion(
            id = "q_math_2",
            subjectId = "math_zero",
            topicTitle = "معادله درجه ۱",
            prompt = "اگر «3x - 5 = 10» باشد، مقدار x کدام است؟",
            options = listOf("3", "5", "15", "2"),
            correctIndex = 1,
            explanation = "-5 به طرف دیگر می‌رود و +5 می‌شود: 3x = 15 -> سپس تقسیم بر 3 -> x = 5.",
            nahayiDescriptiveAnswer = "3x = 10 + 5 = 15 => x = 15/3 = 5."
        ),
        QuizQuestion(
            id = "q_math_3",
            subjectId = "math_zero",
            topicTitle = "آمار و میانه",
            prompt = "میانه داده‌های «12، 4، 9، 15، 7» کدام عدد است؟",
            options = listOf("9", "12", "7", "15"),
            correctIndex = 0,
            explanation = "اول حتماً مرتب می‌کنیم: 4، 7، 9، 12، 15. عدد وسطی یعنی ۹ میانه است!",
            nahayiDescriptiveAnswer = "پس از مرتب‌سازی صعودی (4,7,9,12,15)، داده میانی برابر 9 است."
        ),
        QuizQuestion(
            id = "q_math_4",
            subjectId = "math_zero",
            topicTitle = "معادله درجه ۲",
            prompt = "مقدار دلتا (Δ) در معادله «x² - 4x + 4 = 0» چقدر است و چند جواب دارد؟",
            options = listOf("0 و یک جواب", "16 و دو جواب", "-16 و بدون جواب", "8 و دو جواب"),
            correctIndex = 0,
            explanation = "a=1, b=-4, c=4 -> Δ = (-4)² - 4(1)(4) = 16 - 16 = 0. چون دلتا صفر است دقیقاً ۱ جواب (ریشه مضاعف) دارد.",
            nahayiDescriptiveAnswer = "Δ = b² - 4ac = 16 - 16 = 0؛ بنابراین معادله یک ریشه مضاعف دارد."
        ),

        // Fonoon (Arooz, Ghafieh, Arayeh)
        QuizQuestion(
            id = "q_fon_1",
            subjectId = "fonoon_zero",
            topicTitle = "عروض و هجاشناسی",
            prompt = "کدام کلمه دارای «هجای کشیده (- U)» است؟",
            options = listOf("دَر", "با", "دوست", "سَر"),
            correctIndex = 2,
            explanation = "کلمه «دوست» یک مصوت بلند (او) + دو صامت ساکن (س، ت) دارد، پس هجای کشیده (- U) است.",
            nahayiDescriptiveAnswer = "«دوست» در خط عروضی به صورت دو + سْت (- U) تقطیع می‌شود."
        ),
        QuizQuestion(
            id = "q_fon_2",
            subjectId = "fonoon_zero",
            topicTitle = "آرایه‌های ادبی",
            prompt = "در مصراع «خورشید به ما لبخند زد»، بارزترین آرایه ادبی کدام است؟",
            options = listOf("جناس", "تشخیص (جان‌بخشی)", "تلمیح", "تضمین"),
            correctIndex = 1,
            explanation = "«لبخند زدن» ویژگی انسان است که به خورشید نسبت داده شده؛ این دقیقاً آرایه تشخیص (استعاره مکنیه) است.",
            nahayiDescriptiveAnswer = "تشخیص: نسبت دادن رفتار انسانی (لبخند زدن) به پدیده غیرانسانی (خورشید)."
        ),
        QuizQuestion(
            id = "q_fon_3",
            subjectId = "fonoon_zero",
            topicTitle = "تشبیه و استعاره",
            prompt = "در عبارت «درختِ دوستی بنشان»، چه نوع آرایه‌ای وجود دارد؟",
            options = listOf("اضافه تشبیهی", "مجاز", "تضاد", "مراعات نظیر"),
            correctIndex = 0,
            explanation = "«دوستی» به «درخت» تشبیه شده و هر دو رکن (مشبه و مشبه به) حضور دارند -> اضافه تشبیهی.",
            nahayiDescriptiveAnswer = "تشبیه بلیغ اضافی (اضافه تشبیهی): دوستی همچون درختی است."
        ),

        // English Zero
        QuizQuestion(
            id = "q_eng_1",
            subjectId = "english_zero",
            topicTitle = "مجهول (Passive)",
            prompt = "جای خالی را کامل کنید: This school _____ in 1390.",
            options = listOf("built", "was built", "builds", "is building"),
            correctIndex = 1,
            explanation = "فاعل جمله «مدرسه» (شیء غیرجاندار) است و زمان «1390» گذشته است، پس مجهول گذشته (was + p.p) می‌خواهد: was built.",
            nahayiDescriptiveAnswer = "was built (ساختار مجهول گذشته ساده برای اسم مفرد)."
        ),
        QuizQuestion(
            id = "q_eng_2",
            subjectId = "english_zero",
            topicTitle = "پرسشی کوتاه (Tag Question)",
            prompt = "تگ صحیح جمله «Ali never comes late, _____?» کدام است؟",
            options = listOf("doesn't he", "does he", "isn't he", "did he"),
            correctIndex = 1,
            explanation = "کلمه never جمله را منفی می‌کند، پس تگ باید مثبت باشد! چون فعل زمان حال ساده با s است از does استفاده می‌کنیم: does he.",
            nahayiDescriptiveAnswer = "does he (به دلیل وجود قید منفی‌ساز never، پرسش کوتاه مثبت می‌آید)."
        ),

        // Farhangian Hoosh & Tarbiat
        QuizQuestion(
            id = "q_far_1",
            subjectId = "farhangian_hoosh",
            topicTitle = "مدیریت کلاس درس",
            prompt = "دانش‌آموزی در کلاس مدام هنگام تدریس صحبت می‌کند و نظم را به هم می‌زند. حرفه‌ای‌ترین واکنش اول معلم کدام است؟",
            options = listOf(
                "او را جلوی جمع سرزنش کند تا بقیه حساب ببرند",
                "با تماس چشمی آرام و نزدیک‌شدن به میز او، تذکر غیرکلامی دهد و بعد از کلاس علت را جویا شود",
                "او را تا پایان زنگ از کلاس بیرون کند",
                "نمره انضباط کل کلاس را کم کند"
            ),
            correctIndex = 1,
            explanation = "در مدیریت کلاس حرفه‌ای، ابتدا مداخله کم‌تنش و حفظ کرامت دانش‌آموز، سپس گفت‌وگوی خصوصی برای ریشه‌یابی رفتار بهترین راهکار است."
        ),
        QuizQuestion(
            id = "q_far_2",
            subjectId = "farhangian_hoosh",
            topicTitle = "استدلال منطقی",
            prompt = "اگر «قد رضا از امیر بلندتر» و «قد سعید از رضا کوتاه‌تر ولی از امیر بلندتر» باشد، ترتیب از بلند به کوتاه کدام است؟",
            options = listOf("رضا، سعید، امیر", "سعید، رضا، امیر", "رضا، امیر، سعید", "امیر، سعید، رضا"),
            correctIndex = 0,
            explanation = "رضا > سعید > امیر. کشیدن یک خط ساده ۳ ثانیه‌ای، پاسخ را بدون خطا نشان می‌دهد."
        ),
        QuizQuestion(
            id = "q_tar_1",
            subjectId = "farhangian_tarbiat",
            topicTitle = "تعلیم و تربیت اسلامی",
            prompt = "در تربیت اسلامی، مؤثرترین عامل در شکل‌گیری رفتار اخلاقی دانش‌آموزان توسط معلم چیست؟",
            options = listOf(
                "تکرار مداوم نصیحت‌های طولانی",
                "الگوبودن عملی و هماهنگی گفتار و رفتار معلم",
                "امتحان گرفتن هفتگی از نکات اخلاقی",
                "سخت‌گیری و ایجاد ترس"
            ),
            correctIndex = 1,
            explanation = "در منابع مهارت معلمی و تربیت اسلامی، «اسوه و الگوی عملی بودن معلم» اثرگذارتر از هر سخنرانی است."
        ),

        // Psychology (Strength)
        QuizQuestion(
            id = "q_psy_1",
            subjectId = "psychology",
            topicTitle = "حافظه و یادگیری",
            prompt = "انتقال اطلاعات از حافظه کوتاه‌مدت به حافظه بلندمدت عمدتاً از طریق کدام فرایند بهتر انجام می‌شود؟",
            options = listOf("حافظه حسی", "بسط معنایی و سازمان‌دهی مطالب", "فراموشی سریع", "بازداری پس‌گستر"),
            correctIndex = 1,
            explanation = "بسط معنایی (وصل کردن مطلب جدید به دانسته‌های قبلی و مثال زدن) قوی‌ترین پل به حافظه بلندمدت است."
        ),

        // Economics
        QuizQuestion(
            id = "q_eco_1",
            subjectId = "economics",
            topicTitle = "مسائل سود و زیان",
            prompt = "کارگاهی ۵۰ کالا را به قیمت هر عدد ۲۰ هزار تومان می‌فروشد و کل هزینه‌هایش ۷۰۰ هزار تومان است. سود آن چقدر است؟",
            options = listOf("۳۰۰ هزار تومان", "۱ میلیون تومان", "۲۰۰ هزار تومان", "۵۰۰ هزار تومان"),
            correctIndex = 0,
            explanation = "درآمد کل = ۵۰ × ۲۰ = ۱۰۰۰ هزار تومان. سود = ۱۰۰۰ - ۷۰۰ = ۳۰۰ هزار تومان!"
        ),

        // Philosophy & Logic
        QuizQuestion(
            id = "q_phi_1",
            subjectId = "philosophy_logic",
            topicTitle = "نسبت‌های چهارگانه منطق",
            prompt = "نسبت میان دو مفهوم «معلم» و «نویسنده» کدام است؟",
            options = listOf("تساوی", "تباین", "عموم و خصوص مطلق", "عموم و خصوص من وجه"),
            correctIndex = 3,
            explanation = "بعضی معلم‌ها نویسنده‌اند، بعضی معلم‌ها نویسنده نیستند و بعضی نویسنده‌ها معلم نیستند -> عموم و خصوص من وجه."
        ),

        // Sociology & Nahayi
        QuizQuestion(
            id = "q_soc_1",
            subjectId = "sociology",
            topicTitle = "کنش و فرهنگ",
            prompt = "کدام مورد نمونه‌ای از «هنجار اجتماعی» است؟",
            options = listOf("احترام به بزرگ‌ترها به عنوان یک اصل کلی", "ایستادن پشت چراغ قرمز و نوبت گرفتن در صف", "صداقت", "عدالت"),
            correctIndex = 1,
            explanation = "صداقت و عدالت «ارزش» هستند؛ اما قوانین و رفتارهای عملی مشخص مثل ایستادن پشت چراغ قرمز «هنجار» هستند."
        ),
        QuizQuestion(
            id = "q_nah_1",
            subjectId = "nahayi_general",
            topicTitle = "فارسی ۳ نهایی",
            prompt = "در عبارت «سعدیِ شاعر»، کلمه «شاعر» چه نقشی دارد؟",
            options = listOf("مفعول", "بدل / صفت تبعی", "مسند", "قید"),
            correctIndex = 1,
            explanation = "در دستور فارسی دوازدهم، توضیحی که بعد از اسم می‌آید و شغل یا لقب را بیان می‌کند نقش تبعی دارد.",
            nahayiDescriptiveAnswer = "نقش تبعی (بدل یا صفت) برای توضیح بیشتر هسته «سعدی»."
        )
    )

    val walkFlashcards: List<WalkFlashcard> = listOf(
        // Pack 1: Arabic 14 Sighas
        WalkFlashcard(
            id = "fc_ar_1",
            packId = "arabic_sigha",
            packTitle = "۱۴ صیغه عربی",
            front = "ذَهَبْتُ / أَذْهَبُ",
            back = "من رفتم (ماضی) / من می‌روم (مضارع)",
            memoryHook = "«تُ» آخر ماضی و «أَ» اول مضارع همیشه یعنی «من»!"
        ),
        WalkFlashcard(
            id = "fc_ar_2",
            packId = "arabic_sigha",
            packTitle = "۱۴ صیغه عربی",
            front = "ذَهَبْنا / نَذْهَبُ",
            back = "ما رفتیم (ماضی) / ما می‌رویم (مضارع)",
            memoryHook = "«نا» آخر ماضی و «نَـ» اول مضارع همیشه یعنی «ما»!"
        ),
        WalkFlashcard(
            id = "fc_ar_3",
            packId = "arabic_sigha",
            packTitle = "۱۴ صیغه عربی",
            front = "ذَهَبْتَ / ذَهَبْتِ / ذَهَبْتُم",
            back = "تو (مرد) رفتی / تو (زن) رفتی / شما (مردان) رفتید",
            memoryHook = "تَ (آقا)، تِ (خانم)، تُم (شماها)!"
        ),
        WalkFlashcard(
            id = "fc_ar_4",
            packId = "arabic_sigha",
            packTitle = "۱۴ صیغه عربی",
            front = "سَـ / سَوفَ + فعل مضارع",
            back = "نشانه زمان آینده (خواهد ...)",
            memoryHook = "مثال: سَیَنجَحُ = موفق خواهد شد (مثل تو در ۱۴۰۶!)"
        ),
        WalkFlashcard(
            id = "fc_ar_5",
            packId = "arabic_sigha",
            packTitle = "۱۴ صیغه عربی",
            front = "کانَ + فعل مضارع",
            back = "ماضی استمراری (می‌رفت / انجام می‌داد)",
            memoryHook = "کانَ یَدرُسُ = درس می‌خواند (در گذشته مداوم)."
        ),

        // Pack 2: Math Foundation
        WalkFlashcard(
            id = "fc_ma_1",
            packId = "math_basics",
            packTitle = "ریاضی از صفر",
            front = "قانون ضرب علامت‌ها",
            back = "هم‌علامت (+) | غیرهم‌علامت (-)",
            memoryHook = "دوستِ دوست (+×+=+)، دشمنِ دشمن (-×-=+)!"
        ),
        WalkFlashcard(
            id = "fc_ma_2",
            packId = "math_basics",
            packTitle = "ریاضی از صفر",
            front = "فرمول دلتا (Δ) در معادله ax² + bx + c = 0",
            back = "Δ = b² - 4ac",
            memoryHook = "مثبت: ۲ جواب | صفر: ۱ جواب | منفی: بی‌جواب!"
        ),
        WalkFlashcard(
            id = "fc_ma_3",
            packId = "math_basics",
            packTitle = "ریاضی از صفر",
            front = "تفاوت میانگین، میانه و مد",
            back = "میانگین: جمع÷تعداد | میانه: وسطیِ مرتب‌شده | مد: پرتکرارترین",
            memoryHook = "برای «میانه» اول حتماً داده‌ها را به صف (مرتب) کن!"
        ),

        // Pack 3: Arooz & Arayeh
        WalkFlashcard(
            id = "fc_fo_1",
            packId = "fonoon_tricks",
            packTitle = "عروض و آرایه",
            front = "۳ نوع هجا در عروض",
            back = "کوتاه (U): بِـ | بلند (-): با، دَر | کشیده (- U): دوست، یارْ",
            memoryHook = "آخر هر مصراع همیشه بلند (-) است!"
        ),
        WalkFlashcard(
            id = "fc_fo_2",
            packId = "fonoon_tricks",
            packTitle = "عروض و آرایه",
            front = "فرق تشبیه و استعاره",
            back = "تشبیه: هر دو طرف هستند (دلِ دریا) | استعاره: یک طرف حذف شده (نرگس به جای چشم)",
            memoryHook = "اگه هر دو هستن -> تشبیه! اگه یکی قایم شده -> استعاره!"
        ),
        WalkFlashcard(
            id = "fc_fo_3",
            packId = "fonoon_tricks",
            packTitle = "عروض و آرایه",
            front = "آرایه تشخیص (جان‌بخشی)",
            back = "نسبت دادن کار یا احساس انسان به غیرانسان",
            memoryHook = "ابر گریست، گل خندید، باد نجوا کرد!"
        ),

        // Pack 4: English & Farhangian
        WalkFlashcard(
            id = "fc_en_1",
            packId = "english_farhangian",
            packTitle = "زبان و فرهنگیان",
            front = "فرمول مجهول انگلیسی (Passive)",
            back = "am / is / are / was / were + شکل سوم فعل (p.p)",
            memoryHook = "فاعل شیء یا غیرجاندار بود؟ دنبال be + p.p بگرد!"
        ),
        WalkFlashcard(
            id = "fc_en_2",
            packId = "english_farhangian",
            packTitle = "زبان و فرهنگیان",
            front = "قانون Tag Question",
            back = "جمله مثبت -> تگ منفی | جمله منفی -> تگ مثبت",
            memoryHook = "کلمات never / hardly / seldom جمله را منفی می‌کنند!"
        ),
        WalkFlashcard(
            id = "fc_en_3",
            packId = "english_farhangian",
            packTitle = "زبان و فرهنگیان",
            front = "اصل طلایی سؤالات موقعیت‌سنجی فرهنگیان",
            back = "حفظ کرامت + ریشه‌یابی خصوصی + مشارکت فعال دانش‌آموز",
            memoryHook = "تنبیه، تحقیر در جمع و اخراج از کلاس همیشه غلط است!"
        )
    )

    fun questionsForSubject(subjectId: String): List<QuizQuestion> {
        val direct = allQuestions.filter { it.subjectId == subjectId }
        return if (direct.isNotEmpty()) direct else allQuestions.take(5)
    }

    fun calculateKonkoorPercentage(
        correct: Int,
        wrong: Int,
        total: Int,
        withNegativeScoring: Boolean = true
    ): Double {
        if (total <= 0) return 0.0
        val raw = if (withNegativeScoring) {
            ((3.0 * correct - wrong) / (3.0 * total)) * 100.0
        } else {
            (correct.toDouble() / total.toDouble()) * 100.0
        }
        return (kotlin.math.round(raw * 10.0) / 10.0).coerceIn(-33.3, 100.0)
    }
}
