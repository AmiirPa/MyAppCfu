package com.example.data.curriculum

/**
 * بستهٔ ۶۰ سؤال چهارگزینه‌ای عمیق (تألیفی، به سبک امتحان نهایی و کنکور ۱۴۰۶)
 * برای پرکردن عمیق‌ترین خلأهای بانک تست:
 * سلامت و بهداشت ۱۲ (+۱۲)، روان‌شناسی ۱۱ (+۱۲)، هویت اجتماعی ۱۲ (+۱۲)،
 * اقتصاد ۱۰ (+۱۲)، زبان انگلیسی Vision 1–3 (+۱۲).
 *
 * توزیع کلید پاسخ در هر درس دقیقاً متوازن است (۳ تا گزینهٔ ۰، ۳ تا ۱، ۳ تا ۲، ۳ تا ۳).
 */
object Konkoor1406DeepMasteryQuizzes {

    private const val TAG_PREFIX = "تست تکمیلی ۱۴۰۶"

    val quizQuestions: List<QuizQuestionItem> = listOf(
        // ── ۱. سلامت و بهداشت ۱۲ (۱۲ سؤال: ۳+۳+۳+۳) ──
        QuizQuestionItem(
            id = "q_deep_sal_01", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "فردی با وزن ۷۲ کیلوگرم و قد ۱۶۰ سانتی‌متر، دارای چه نمایهٔ تودهٔ بدنی (BMI) و در کدام گروه وزنی است؟",
            options = listOf("BMI ≈ ۲۸/۱ — اضافه‌وزن", "BMI = ۲۲/۵ — طبیعی", "BMI = ۳۲ — چاقی", "BMI = ۱۸ — کمبود وزن"),
            correctOptionIndex = 0,
            zeroLevelSolution = "ابتدا قد را به متر تبدیل می‌کنیم: ۱/۶ متر. مجذور قد = ۱/۶ × ۱/۶ = ۲/۵۶. سپس ۷۲ ÷ ۲/۵۶ = ۲۸/۱۲۵ که در بازهٔ ۲۵ تا ۲۹/۹ (اضافه‌وزن) قرار می‌گیرد.",
            shortcutTechnique = "۱/۶² = ۲/۵۶ | ۷۲ ÷ ۲/۵۶ ≈ ۲۸/۱ (اضافه‌وزن)."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_02", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "اگر یک وعدهٔ غذایی شامل ۳۰ گرم کربوهیدرات، ۱۰ گرم پروتئین و ۱۰ گرم چربی باشد، انرژی کل آن چند کیلوکالری است؟",
            options = listOf("۲۰۰ کیلوکالری", "۲۵۰ کیلوکالری", "۱۹۰ کیلوکالری", "۳۱۰ کیلوکالری"),
            correctOptionIndex = 1,
            zeroLevelSolution = "کربوهیدرات: ۳۰ × ۴ = ۱۲۰؛ پروتئین: ۱۰ × ۴ = ۴۰؛ چربی: ۱۰ × ۹ = ۹۰. مجموع = ۱۲۰ + ۴۰ + ۹۰ = ۲۵۰ کیلوکالری.",
            shortcutTechnique = "کربوهیدرات ۴، پروتئین ۴، چربی ۹ کیلوکالری بر گرم."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_03", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "مصرف کدام نوشیدنی بلافاصله پس از غذای حاوی عدس، جذب آهن گیاهی آن را به‌شدت کاهش می‌دهد و کدام ویتامین جذب آن را افزایش می‌دهد؟",
            options = listOf("شیر و ویتامین A", "آب و ویتامین K", "چای پررنگ و ویتامین C", "قهوه و ویتامین D"),
            correctOptionIndex = 2,
            zeroLevelSolution = "ترکیبات تانن موجود در چای و قهوه مانع جذب آهن گیاهی (غیرهم) می‌شوند؛ در حالی که ویتامین C (مثل آب‌لیمو و پرتقال) جذب آن را به‌طور چشمگیری بالا می‌برد.",
            shortcutTechnique = "چای = کاهش جذب آهن | ویتامین C = افزایش جذب آهن."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_04", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "در کمک‌های اولیه برای سوختگی سطحی دست با آب جوش، کدام اقدام کاملاً درست و استاندارد است؟",
            options = listOf("مالیدن خمیردندان روی پوست", "قرار دادن یخ مستقیم روی محل", "ترکاندن تاول برای تخلیه مایع", "قرار دادن محل زیر آب خنک جاری به مدت ۱۰ تا ۲۰ دقیقه"),
            correctOptionIndex = 3,
            zeroLevelSolution = "آب خنک جاری گرمای نهفته را از بافت می‌گیرد. یخ، خمیردندان، روغن و ترکاندن تاول باعث آسیب بیشتر و عفونت می‌شوند.",
            shortcutTechnique = "سوختگی = فقط آب خنک جاری + پانسمان استریل."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_05", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "کدام گزینه در هنگام «خونریزی بینی» در کمک‌های اولیه صحیح است؟",
            options = listOf("نشستن، خم کردن سر به جلو و فشردن بخش نرم بینی به مدت ۱۰ دقیقه", "دراز کشیدن و خم کردن سر به عقب", "پر کردن کامل بینی با پنبهٔ خشک و دویدن", "شستن بینی با آب بسیار داغ"),
            correctOptionIndex = 0,
            zeroLevelSolution = "خم کردن سر به جلو از ورود خون به حلق، راه‌های هوایی و معده جلوگیری می‌کند و فشار روی بخش نرم بینی به لخته شدن خون کمک می‌کند.",
            shortcutTechnique = "خونریزی بینی = سر به جلو + فشار ۱۰ دقیقه‌ای."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_06", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "فاصلهٔ زمانی میان «ورود میکروب به بدن» تا «آغاز نخستین نشانه‌های بیماری» در بیماری‌های واگیر چه نام دارد؟",
            options = listOf("دورهٔ نقاهت", "دورهٔ نهفتگی (کمون)", "دورهٔ ایمنی", "دورهٔ مزمن"),
            correctOptionIndex = 1,
            zeroLevelSolution = "دورهٔ نهفتگی فاصلهٔ ورود عامل بیماری‌زا تا ظهور نخستین علائم بالینی است. دورهٔ نقاهت مربوط به بهبودی پس از بیماری است.",
            shortcutTechnique = "ورود تا علائم = نهفتگی | پس از بیماری = نقاهت."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_07", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "کدام بیماری در زمرهٔ چهار گروه اصلی «بیماری‌های غیرواگیر» دارای بیشترین ارتباط با کم‌تحرکی و اضافه‌وزن است؟",
            options = listOf("آنفلوانزا", "سل ریوی", "دیابت نوع ۲", "سرخک"),
            correctOptionIndex = 2,
            zeroLevelSolution = "چهار گروه اصلی بیماری‌های غیرواگیر شامل قلبی-عروقی، سرطان، تنفسی مزمن و دیابت هستند. دیابت نوع ۲ به‌شدت با اضافه‌وزن و کم‌تحرکی مرتبط است.",
            shortcutTechnique = "غیرواگیرها: قلب، سرطان، تنفس مزمن و دیابت."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_08", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "بر اساس اصول بهداشت چشم (قانون ۲۰-۲۰-۲۰)، هنگام کار طولانی با نمایشگر چه کاری باید انجام داد؟",
            options = listOf("هر یک ساعت فقط ۵ ثانیه پلک زدن", "کم کردن روشنایی صفحه تا صفر", "نزدیک کردن صورت به نمایشگر", "هر ۲۰ دقیقه، ۲۰ ثانیه به فاصلهٔ ۲۰ فوتی (حدود ۶ متری) نگاه کردن"),
            correctOptionIndex = 3,
            zeroLevelSolution = "نگاه کوتاه به دوردست در هر ۲۰ دقیقه به استراحت عضلات تطابق چشم کمک کرده و از خستگی و خشکی چشم پیشگیری می‌کند.",
            shortcutTechnique = "۲۰ دقیقه ← ۲۰ ثانیه ← فاصلهٔ ۶ متری."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_09", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "کدام نوبت مسواک زدن برای جلوگیری از پوسیدگی دندان‌ها بیشترین اهمیت را دارد؟",
            options = listOf("شب پیش از خواب", "بلافاصله پس از بیدار شدن", "فقط پس از ناهار", "یک‌بار در هفته"),
            correctOptionIndex = 0,
            zeroLevelSolution = "در طول شب ترشح بزاق (که خاصیت شوینده و ضداسیدی دارد) کاهش می‌یابد؛ پس پاک نکردن پلاک و باقی‌مانده غذا قبل از خواب خطر پوسیدگی را بسیار بالا می‌برد.",
            shortcutTechnique = "کاهش بزاق در خواب ← مهم‌ترین مسواک: شب."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_10", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "میانگین ساعت خواب توصیه‌شده برای نوجوانان برای حفظ حافظه، تمرکز و سلامت روان چقدر است؟",
            options = listOf("۴ تا ۵ ساعت", "۸ تا ۱۰ ساعت", "۱۲ تا ۱۴ ساعت", "۵ تا ۶ ساعت"),
            correctOptionIndex = 1,
            zeroLevelSolution = "نوجوانان در سن رشد به ۸ تا ۱۰ ساعت خواب شبانهٔ باکیفیت نیاز دارند؛ کم‌خوابی تمرکز، حافظه و سیستم ایمنی را تضعیف می‌کند.",
            shortcutTechnique = "نوجوانان: ۸ تا ۱۰ ساعت خواب منظم."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_11", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "نخستین و مؤثرترین مهارت فردی در برابر تعارف همسالان به مصرف دخانیات یا مواد اعتیادآور کدام است؟",
            options = listOf("پاسخ دادن با تردید", "سکوت و تغییر موضوع", "مهارت «نه گفتن» قاطعانه و محترمانه", "آزمایش یک‌باره برای آشنایی"),
            correctOptionIndex = 2,
            zeroLevelSolution = "جرئتمندی و نه گفتن روشن، همراه با ترک موقعیت پرخطر، مؤثرترین سپر پیشگیری از گرایش به مواد است.",
            shortcutTechnique = "تردید باعث اصرار بیشتر می‌شود؛ نه گفتن قاطع راهکار اصلی است."
        ),
        QuizQuestionItem(
            id = "q_deep_sal_12", subjectId = "general_humanities", difficultyTag = "$TAG_PREFIX — سلامت و بهداشت ۱۲",
            questionText = "درک معنا و هدف در زندگی و احساس پیوند با خداوند به کدام بُعد سلامت مربوط می‌شود؟",
            options = listOf("سلامت جسمانی", "سلامت اجتماعی", "سلامت تغذیه", "سلامت معنوی"),
            correctOptionIndex = 3,
            zeroLevelSolution = "سلامت چهار بُعد دارد: جسمانی، روانی، اجتماعی و معنوی. هدفمندی، آرامش ایمانی و ارتباط با پروردگار در حیطهٔ سلامت معنوی است.",
            shortcutTechnique = "معنا و ارتباط با خدا = سلامت معنوی."
        ),

        // ── ۲. روان‌شناسی یازدهم (۱۲ سؤال: ۳+۳+۳+۳) ──
        QuizQuestionItem(
            id = "q_deep_psych_01", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "پژوهشگری می‌خواهد ثابت کند که «خواب کافی» باعث «افزایش نمرهٔ امتحان» می‌شود. کدام روش پژوهش توانایی اثبات رابطهٔ علت و معلولی را دارد؟",
            options = listOf("روش آزمایشی", "روش همبستگی", "مطالعهٔ موردی", "پرسش‌نامهٔ توصیفی"),
            correctOptionIndex = 0,
            zeroLevelSolution = "فقط روش آزمایشی با دست‌کاری متغیر مستقل (خواب)، تخصیص تصادفی و کنترل متغیرهای مزاحم می‌تواند رابطهٔ علت و معلولی را اثبات کند.",
            shortcutTechnique = "اثبات علیت = فقط روش آزمایشی."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_02", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "اگر کودکی در آزمایش ریختن آب از لیوان پهن به لیوان باریک و بلند بفهمد که «مقدار آب تغییر نکرده است»، او در کدام مرحلهٔ رشد شناختی پیاژه قرار دارد؟",
            options = listOf("حسی-حرکتی", "عملیات عینی (۷ تا ۱۱ سال)", "پیش‌عملیاتی", "تقلید محض"),
            correctOptionIndex = 1,
            zeroLevelSolution = "درک «نگهداری ذهنی» (حجم، عدد، وزن) یکی از دستاوردهای اصلی مرحلهٔ عملیات عینی است؛ کودک پیش‌عملیاتی فریب ظاهر را می‌خورد.",
            shortcutTechnique = "درک نگهداری ذهنی = عملیات عینی."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_03", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "هنگامی که مغز یک دایرهٔ ناقصِ دارای چند خط بریده را به‌صورت یک «دایرهٔ کامل» می‌بیند، کدام قانون ادراک گشتالت عمل کرده است؟",
            options = listOf("قانون مجاورت", "قانون شباهت", "قانون بسته‌بودن (تکمیل)", "قانون اندازه"),
            correctOptionIndex = 2,
            zeroLevelSolution = "ذهن در قانون تکمیل یا بسته‌بودن، فاصله‌های خالی یک شکل آشنای ناقص را پر می‌کند تا آن را یک کل کامل ادراک کند.",
            shortcutTechnique = "پر کردن جای خالی شکل = بسته‌بودن/تکمیل."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_04", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "دانش‌آموزی شماره تلفن ۱۰ رقمی را به شکل سه بخش (مثلاً ۰۹۱۲ - ۳۴۵ - ۶۷۸۹) به خاطر می‌سپارد. او از کدام راهبرد حافظهٔ کوتاه‌مدت استفاده کرده است؟",
            options = listOf("تداخل پس‌گستر", "فراموشی انتخابی", "آمایهٔ ذهنی", "تکه‌تکه کردن (Chunking)"),
            correctOptionIndex = 3,
            zeroLevelSolution = "ظرفیت حافظهٔ کوتاه‌مدت حدود ۷±۲ واحد است؛ با دسته‌بندی کردن اطلاعات در تکه‌های معنادار (Chunking)، حجم بیشتری حفظ می‌شود.",
            shortcutTechnique = "دسته‌بندی عددها = تکه‌تکه کردن (Chunking)."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_05", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "اگر پس از حفظ کردن لغات زبان فرانسه، یادآوری لغات «انگلیسی» که هفتهٔ قبل خوانده بودید دچار مشکل شود، چه نوع تداخلی رخ داده است؟",
            options = listOf("تداخل پس‌گستر", "تداخل پیش‌گستر", "تثبیت کارکردی", "سرکوب هیجانی"),
            correctOptionIndex = 0,
            zeroLevelSolution = "چون یادگیری جدید (فرانسه) مانع یادآوری یادگیری قبلی (انگلیسی) شده است، جهت آسیب به عقب است و به آن «تداخل پس‌گستر» می‌گویند.",
            shortcutTechnique = "قدیمی فراموش شد = پس‌گستر | جدید فراموش شد = پیش‌گستر."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_06", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "تفاوت کلیدی «الگوریتم» با «مکاشفه» در حل مسئله کدام است؟",
            options = listOf("الگوریتم سریع‌تر است و همیشه خطا دارد", "الگوریتم رسیدن به پاسخ درست را تضمین می‌کند اما مکاشفه سریع‌تر است ولی تضمینی نیست", "مکاشفه فقط در ریاضی کاربرد دارد", "هر دو دقیقاً یک معنا دارند"),
            correctOptionIndex = 1,
            zeroLevelSolution = "الگوریتم مجموعهٔ دقیق و کامل مراحل است که پاسخ را تضمین می‌کند؛ مکاشفه میان‌بر تجربی و سریع است.",
            shortcutTechnique = "الگوریتم = تضمین‌شده | مکاشفه = میان‌بر."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_07", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "وقتی خریدار یک محصول با شنیدن «۹۰ درصد بدون چربی» تمایل به خرید دارد، اما با شنیدن «۱۰ درصد چربی دارد» منصرف می‌شود، کدام پدیده رخ داده است؟",
            options = listOf("سوگیری تأییدی", "تثبیت کارکردی", "اثر قاب‌بندی", "مقایسهٔ اجتماعی"),
            correctOptionIndex = 2,
            zeroLevelSolution = "تغییر تصمیم در برابر اطلاعات کاملاً یکسان، صرفاً بر اساس شیوهٔ بیان مثبت یا منفی، «اثر قاب‌بندی» نام دارد.",
            shortcutTechnique = "تغییر انتخاب با تغییر لحن بیان آمار = قاب‌بندی."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_08", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "در هرم نیازهای مازلو، ترتیب صحیح نیازها از پایین (اساسی‌ترین) به بالا کدام است؟",
            options = listOf("ایمنی ← زیستی ← احترام ← تعلق ← خودشکوفایی", "خودشکوفایی ← احترام ← تعلق ← ایمنی ← زیستی", "تعلق ← زیستی ← ایمنی ← خودشکوفایی ← احترام", "زیستی ← ایمنی ← تعلق و محبت ← احترام ← خودشکوفایی"),
            correctOptionIndex = 3,
            zeroLevelSolution = "مازلو نیازها را از نیازهای بقایی و جسمی (زیستی) آغاز کرد و به ایمنی، تعلق، احترام و در نهایت خودشکوفایی رساند.",
            shortcutTechnique = "زیستی → ایمنی → تعلق → احترام → خودشکوفایی."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_09", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "فردی که به‌تازگی در آزمون مهمی نتیجهٔ دلخواه نگرفته، به‌جای نشستن و غصه خوردن، برنامهٔ درسی‌اش را اصلاح و نقاط ضعفش را تمرین می‌کند. این چه نوع مقابله‌ای است؟",
            options = listOf("مقابلهٔ مسئله‌مدار", "مقابلهٔ هیجان‌مدار", "اجتناب کامل", "مکانیسم فرافکنی"),
            correctOptionIndex = 0,
            zeroLevelSolution = "اقدام عملی و مستقیم برای رفع یا بهبود عامل استرس‌زا، مقابلهٔ مسئله‌مدار نام دارد.",
            shortcutTechnique = "حل مستقیم مشکل = مسئله‌مدار."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_10", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "در جملهٔ «من باور دارم ورزش برای قلب مفید است» کدام مؤلفهٔ نگرش نشان داده شده است؟",
            options = listOf("مؤلفهٔ رفتاری", "مؤلفهٔ شناختی", "مؤلفهٔ هیجانی", "مؤلفهٔ انگیزشی"),
            correctOptionIndex = 1,
            zeroLevelSolution = "باور، دانش و ارزیابی ذهنی فرد مؤلفهٔ «شناختی» نگرش است. دوست داشتن = عاطفی؛ ثبت‌نام در باشگاه = رفتاری.",
            shortcutTechnique = "باور = شناختی | احساس = عاطفی | عمل = رفتاری."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_11", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "تفاوت «ترس» و «اضطراب» از دیدگاه روان‌شناسی سلامت چیست؟",
            options = listOf("ترس همیشگی و اضطراب لحظه‌ای است", "هر دو تنها علت جسمانی دارند", "ترس واکنش به خطر واقعی و مشخص حاضر است، اما اضطراب واکنش به تهدید مبهم یا آینده است", "اضطراب هیچ اثر بدنی ندارد"),
            correctOptionIndex = 2,
            zeroLevelSolution = "ترس پاسخ طبیعی به تهدید آشکار در لحظه (مثلاً نزدیک شدن خودرو) است؛ اضطراب نگرانی نسبت به خطرات احتمالی یا مبهم آینده است.",
            shortcutTechnique = "خطر واقعی حاضر = ترس | نگرانی مبهم آینده = اضطراب."
        ),
        QuizQuestionItem(
            id = "q_deep_psych_12", subjectId = "psychology", difficultyTag = "$TAG_PREFIX — روان‌شناسی ۱۱",
            questionText = "در کدام وضعیت «آستانهٔ مطلق» تعریف شده است؟",
            options = listOf("کمترین تفاوت وزنی میان دو بستهٔ برنج", "بیشترین صدای قابل تحمل برای گوش", "مدت زمان تمرکز روی یک صفحه", "کمترین شدت محرکی که در ۵۰ درصد مواقع تشخیص داده شود"),
            correctOptionIndex = 3,
            zeroLevelSolution = "آستانهٔ مطلق حداقل شدت یک محرک است که در نیمی از دفعات (۵۰٪) توسط اندام حسی کشف می‌شود.",
            shortcutTechnique = "آستانهٔ مطلق = حداقل شدت کشف در ۵۰٪ مواقع."
        ),

        // ── ۳. هویت اجتماعی ۱۲ (۱۲ سؤال: ۳+۳+۳+۳) ──
        QuizQuestionItem(
            id = "q_deep_id_01", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "عمیق‌ترین لایهٔ فرهنگ که جهت‌دهندهٔ ارزش‌ها، هنجارها و نمادهای یک جامعه است کدام مورد است؟",
            options = listOf("عقاید و باورهای بنیادین (جهان‌بینی)", "نمادهای مادی", "آداب ظاهری لباس", "هنجارهای روزمره"),
            correctOptionIndex = 0,
            zeroLevelSolution = "لایه‌های فرهنگ از سطح به عمق: نمادها ← هنجارها ← ارزش‌ها ← عقاید و باورهای بنیادین.",
            shortcutTechnique = "عمیق‌ترین لایه = عقاید و باورها."
        ),
        QuizQuestionItem(
            id = "q_deep_id_02", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "کدام مورد نمونه‌ای از «واکنش غیرارادی/زیستی» است و کنش اجتماعی محسوب نمی‌شود؟",
            options = listOf("سلام کردن به معلم", "عطسه کردن در اثر گردوغبار", "کمک به همسایه هنگام اسباب‌کشی", "شرکت در کارگاه گروهی مدرسه"),
            correctOptionIndex = 1,
            zeroLevelSolution = "کنش اجتماعی باید آگاهانه، ارادی، هدفمند و معطوف به دیگران باشد. عطسه بازتابی زیستی و غیرارادی است.",
            shortcutTechnique = "غیرارادی و غریزی = رفتار زیستی، نه کنش اجتماعی."
        ),
        QuizQuestionItem(
            id = "q_deep_id_03", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "تفاوت «جهانی‌شدن» با «جهانی‌سازی» در تحلیل کتاب هویت اجتماعی دوازدهم چیست؟",
            options = listOf("هر دو یکسان و کاملاً منفی‌اند", "جهانی‌سازی فرایندی طبیعی و غیرهدفمند است", "جهانی‌شدن گسترش طبیعی ارتباطات است، اما جهانی‌سازی تلاش سلطه‌گرانه برای یکسان‌سازی فرهنگی است", "جهانی‌شدن فقط به اقتصاد محدود است"),
            correctOptionIndex = 2,
            zeroLevelSolution = "جهانی‌شدن برآمده از فناوری و ارتباطات و دارای فرصت‌های تعاملی است؛ جهانی‌سازی پروژهٔ تحمیل یک فرهنگ خاص بر دیگران است.",
            shortcutTechnique = "ارتباط طبیعی = جهانی‌شدن | یکسان‌سازی تحمیلی = جهانی‌سازی."
        ),
        QuizQuestionItem(
            id = "q_deep_id_04", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "نهاد «خانواده» و «مدرسه» در انتقال ارزش‌ها و هنجارها به نسل جدید، مجری کدام فرایند اجتماعی هستند؟",
            options = listOf("استحالهٔ فرهنگی", "ازخودبیگانگی", "کج‌روی اجتماعی", "جامعه‌پذیری"),
            correctOptionIndex = 3,
            zeroLevelSolution = "فرایند یادگیری و درونی‌کردن ارزش‌ها، هنجارها و نقش‌های اجتماعی توسط فرد، جامعه‌پذیری نام دارد.",
            shortcutTechnique = "درونی‌کردن هنجارها = جامعه‌پذیری."
        ),
        QuizQuestionItem(
            id = "q_deep_id_05", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "اگر یک جامعه عقاید و ارزش‌های بنیادین خود را از دست بدهد و به جای آن، فرهنگ بیگانه را بپذیرد، چه رخدادی اتفاق افتاده است؟",
            options = listOf("استحالهٔ فرهنگی", "بالندگی درونی", "جامعه‌پذیری سالم", "سرمایهٔ اجتماعی"),
            correctOptionIndex = 0,
            zeroLevelSolution = "جایگزین شدن لایه‌های عمیق یک فرهنگ (عقاید و ارزش‌ها) با فرهنگ دیگر را «استحالهٔ فرهنگی» می‌نامند.",
            shortcutTechnique = "عوض شدن لایهٔ عمیق = استحالهٔ فرهنگی."
        ),
        QuizQuestionItem(
            id = "q_deep_id_06", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "کدام مورد جزء «سرمایهٔ اجتماعی» یک جامعه محسوب می‌شود؟",
            options = listOf("تعداد خودروهای شخصی", "میزان اعتماد متقابل، همدلی و همکاری داوطلبانه میان مردم", "مساحت معادن زیرزمینی", "تعداد تبلیغات تجاری"),
            correctOptionIndex = 1,
            zeroLevelSolution = "سرمایهٔ اجتماعی به پیوندهای مبتنی بر اعتماد، احترام، مشارکت و همبستگی در میان شهروندان اشاره دارد.",
            shortcutTechnique = "اعتماد + همکاری = سرمایهٔ اجتماعی."
        ),
        QuizQuestionItem(
            id = "q_deep_id_07", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "دو رکن اصلی و مکمل هویت تاریخی ملت ایران در عصر اسلامی کدام‌اند؟",
            options = listOf("زبان خارجی و صنعت", "اقتصاد و جغرافیا", "هویت اسلامی (دینی) و هویت ایرانی (ملی و زبان فارسی)", "تجارت و ورزش"),
            correctOptionIndex = 2,
            zeroLevelSolution = "هویت ایرانی و هویت اسلامی در طول تاریخ در هم تنیده و پایه‌گذار تمدن اسلامی-ایرانی بوده‌اند.",
            shortcutTechnique = "دو رکن هویت ما: ایرانی و اسلامی."
        ),
        QuizQuestionItem(
            id = "q_deep_id_08", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "سازوکار «تشویق رفتارهای هنجاری و برخورد با تخلف‌ها» برای حفظ تداوم فرهنگ چه نام دارد؟",
            options = listOf("انحلال هویت", "تبادل فرهنگی", "نسبی‌گرایی مطلق", "کنترل اجتماعی"),
            correctOptionIndex = 3,
            zeroLevelSolution = "جامعه با پاداش و مجازات (کنترل اجتماعی رسمی و غیررسمی) انحراف از هنجارها را کاهش می‌دهد.",
            shortcutTechnique = "حفظ هنجار با تشویق و تنبیه = کنترل اجتماعی."
        ),
        QuizQuestionItem(
            id = "q_deep_id_09", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "بی‌اعتمادی به توانایی‌های بومی و تقلید کورکورانه از سبک زندگی بیگانه نشانهٔ چیست؟",
            options = listOf("ازخودبیگانگی فرهنگی (خودباختگی)", "تحول علمی اصیل", "خودآگاهی تاریخی", "عدالت اجتماعی"),
            correctOptionIndex = 0,
            zeroLevelSolution = "فراموشی هویت خودی و گرایش بی‌چون‌وچرا به الگوهای بیگانه از بارزترین نشانه‌های ازخودبیگانگی فرهنگی است.",
            shortcutTechnique = "تقلید کورکورانه از بیگانه = ازخودبیگانگی."
        ),
        QuizQuestionItem(
            id = "q_deep_id_10", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "کدام گزینه دربارهٔ «بخش ثابت» و «بخش متغیر» هویت درست است؟",
            options = listOf("هیچ بخشی از هویت قابل تغییر نیست", "گذشتهٔ زیستی و خانوادهٔ مبدأ از ابعاد ثابت‌تر و نقش‌های شغلی و علایق از ابعاد متغیرترند", "تمام هویت فرد فقط ژنتیکی است", "هویت اجتماعی هیچ ارتباطی با زمان ندارد"),
            correctOptionIndex = 1,
            zeroLevelSolution = "بخشی از هویت فرد (مثل زمان تولد و ملیت اولیه) ثابت است، ولی بخش بزرگی از هویت اجتماعی با رشد، آموزش و انتخاب دگرگون می‌شود.",
            shortcutTechnique = "پیشینه ثابت‌تر است؛ نقش‌ها و مهارت‌ها متغیرند."
        ),
        QuizQuestionItem(
            id = "q_deep_id_11", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "چه زمانی میان عناصر یک فرهنگ و «حقیقت هستی» هماهنگی کامل برقرار است؟",
            options = listOf("در فرهنگ‌های صرفاً مادی", "هنگامی که خرافه رواج یابد", "در فرهنگ حق (مبتنی بر معرفت واقعی دربارهٔ خدا و انسان)", "هنگام بی‌توجهی به ارزش‌ها"),
            correctOptionIndex = 2,
            zeroLevelSolution = "فرهنگ حق بر شناخت درست و حقیقی هستی، توحید و کرامت انسان بنا می‌شود.",
            shortcutTechnique = "معرفت واقعی + سعادت جامع = فرهنگ حق."
        ),
        QuizQuestionItem(
            id = "q_deep_id_12", subjectId = "social_identity", difficultyTag = "$TAG_PREFIX — هویت اجتماعی ۱۲",
            questionText = "کدام جمله در مورد «پیامدهای کنش اجتماعی» صحیح است؟",
            options = listOf("هر کنش فقط یک پیامد مثبت دارد", "پیامدهای کنش هیچ ارتباطی با رفتار دیگران ندارند", "کنش‌های فردی هرگز پیامد غیرارادی ندارند", "هر کنش می‌تواند پیامدهای ارادی و غیرارادی داشته باشد که زمینهٔ کنش‌های بعدی می‌شوند"),
            correctOptionIndex = 3,
            zeroLevelSolution = "در نظم اجتماعی، کنش افراد هم نتایج مورد انتظار (ارادی) و هم آثار پیش‌بینی‌نشده (غیرارادی) دارد.",
            shortcutTechnique = "پیامد کنش = ارادی + غیرارادی."
        ),

        // ── ۴. اقتصاد دهم (۱۲ سؤال: ۳+۳+۳+۳) ──
        QuizQuestionItem(
            id = "q_deep_econ_01", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "کشوری دارای تولید کارخانهٔ داخلی (ایرانی) ۴۰۰ میلیارد، کارخانهٔ خارجی مستقر در داخل خاک کشور ۱۰۰ میلیارد، و کارخانهٔ شهروندانش در خارج کشور ۱۵۰ میلیارد است. GDP و GNP آن به ترتیب چقدرند؟",
            options = listOf("GDP = ۵۰۰ و GNP = ۵۵۰", "GDP = ۵۵۰ و GNP = ۵۰۰", "GDP = ۶۵۰ و GNP = ۴۰۰", "GDP = ۴۰۰ و GNP = ۲۵۰"),
            correctOptionIndex = 0,
            zeroLevelSolution = "GDP = داخل مرزهای جغرافیایی = ۴۰۰ + ۱۰۰ = ۵۰۰. GNP = تولید شهروندان کشور = ۴۰۰ + ۱۵۰ = ۵۵۰.",
            shortcutTechnique = "GDP = مرز | GNP = تابعیت."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_02", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "در یک کشور جمعیت کل ۸۰ میلیون، جمعیت در سن کار ۵۰ میلیون، شاغلان ۲۷ میلیون و بیکاران جویای کار ۳ میلیون نفر است. «نرخ بیکاری» چقدر است؟",
            options = listOf("۶ درصد", "۱۰ درصد", "۳/۷۵ درصد", "۱۵ درصد"),
            correctOptionIndex = 1,
            zeroLevelSolution = "جمعیت فعال = ۲۷ + ۳ = ۳۰ میلیون. نرخ بیکاری = (۳ ÷ ۳۰) × ۱۰۰ = ۱۰ درصد.",
            shortcutTechnique = "مخرج نرخ بیکاری جمعیت فعال (شاغل + بیکار) است."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_03", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "اگر شاخص قیمت‌ها از ۲۰۰ در سال قبل به ۲۵۰ در سال جاری برسد، نرخ تورم چند درصد است؟",
            options = listOf("۲۰ درصد", "۵۰ درصد", "۲۵ درصد", "۳۰ درصد"),
            correctOptionIndex = 2,
            zeroLevelSolution = "نرخ تورم = [(۲۵۰ − ۲۰۰) ÷ ۲۰۰] × ۱۰۰ = (۵۰ ÷ ۲۰۰) × ۱۰۰ = ۲۵ درصد.",
            shortcutTechnique = "تغییر تقسیم بر عدد «سال قبل»."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_04", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "اگر در بازار یک کالا، قیمت مصوب «کمتر از قیمت تعادلی» تعیین شود، چه پدیده‌ای ایجاد می‌شود؟",
            options = listOf("مازاد عرضه", "کاهش شدید تقاضا", "تعادل پایدار", "مازاد تقاضا (کمبود کالا و صف خرید)"),
            correctOptionIndex = 3,
            zeroLevelSolution = "در قیمت پایین‌تر از تعادل، خریداران بیشتر می‌خواهند ولی فروشندگان کمتر عرضه می‌کنند؛ پس مازاد تقاضا (کمبود) رخ می‌دهد.",
            shortcutTechnique = "زیر قیمت تعادل = کمبود و مازاد تقاضا."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_05", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "کدام گزینه نمونه‌ای از «مالیات غیرمستقیم» است؟",
            options = listOf("مالیات بر ارزش افزوده و عوارض گمرکی", "مالیات بر درآمد کارمندان", "مالیات بر ارث", "مالیات بر سود شرکت‌ها"),
            correctOptionIndex = 0,
            zeroLevelSolution = "مالیات غیرمستقیم به کالا و خدمات بسته می‌شود و معمولاً فروشنده آن را از مصرف‌کننده دریافت می‌کند.",
            shortcutTechnique = "روی کالا و خدمات = غیرمستقیم."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_06", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "کشاورزی گندم را ۲۰ میلیون به آسیاب می‌فروشد، آسیاب آرد را ۳۵ میلیون به نانوایی می‌دهد و نانوا نان را ۶۰ میلیون می‌فروشد. مجموع «ارزش افزوده» کل چقدر است؟",
            options = listOf("۱۱۵ میلیون", "۶۰ میلیون", "۵۵ میلیون", "۱۵ میلیون"),
            correctOptionIndex = 1,
            zeroLevelSolution = "ارزش افزوده: کشاورز ۲۰ + آسیاب (۳۵−۲۰=۱۵) + نانوا (۶۰−۳۵=۲۵) = ۶۰ میلیون؛ دقیقاً برابر ارزش کالای نهایی.",
            shortcutTechnique = "مجموع ارزش افزوده = ارزش فروش کالای نهایی (۶۰)."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_07", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "در نظام مالیات تصاعدی طبقه‌ای: تا ۵۰ میلیون معاف، ۵۰ تا ۱۰۰ میلیون ۱۰٪، و بیش از ۱۰۰ میلیون ۲۰٪. مالیات فردی با درآمد ۱۴۰ میلیون چقدر است؟",
            options = listOf("۲۸ میلیون", "۱۴ میلیون", "۱۳ میلیون", "۱۹ میلیون"),
            correctOptionIndex = 2,
            zeroLevelSolution = "پلهٔ ۱ (۰ تا ۵۰): ۰. پلهٔ ۲ (۵۰ تا ۱۰۰ = ۵۰ میلیون): ۱۰٪ = ۵ میلیون. پلهٔ ۳ (۱۰۰ تا ۱۴۰ = ۴۰ میلیون): ۲۰٪ = ۸ میلیون. جمع = ۱۳ میلیون.",
            shortcutTechnique = "هر پله جدا محاسبه می‌شود: ۰ + ۵ + ۸ = ۱۳."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_08", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "تورم شدید بیشترین ضربه را به کدام کارکرد اصلی پول وارد می‌کند؟",
            options = listOf("اندازه‌گیری طول", "واسطهٔ موقت کالا", "اعتبار صادراتی", "ذخیرهٔ ارزش"),
            correctOptionIndex = 3,
            zeroLevelSolution = "وقتی قیمت‌ها به‌سرعت بالا می‌روند، قدرت خرید پول نقد نگه‌داشته‌شده کاهش می‌یابد و کارکرد «ذخیرهٔ ارزش» از بین می‌رود.",
            shortcutTechnique = "کاهش قدرت خرید در زمان = آسیب به ذخیرهٔ ارزش."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_09", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "در مقایسهٔ توزیع درآمد دو کشور، نسبت سهم دهک دهم به دهک اول در کشور الف برابر ۱۲ و در کشور ب برابر ۶ است. نتیجه کدام است؟",
            options = listOf("توزیع درآمد در کشور ب عادلانه‌تر است", "توزیع درآمد در کشور الف عادلانه‌تر است", "درآمد کل دو کشور برابر است", "نرخ تورم کشور ب بیشتر است"),
            correctOptionIndex = 0,
            zeroLevelSolution = "هرچه نسبت سهم پردرآمدترین دهک (۱۰) به کم‌درآمدترین دهک (۱) کوچک‌تر باشد، فاصلهٔ طبقاتی کمتر و توزیع عادلانه‌تر است.",
            shortcutTechnique = "نسبت دهک ۱۰ به ۱ کمتر = عدالت بیشتر."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_10", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "درآمد یک کسب‌وکار ۱۰۰ میلیون، هزینهٔ آشکار ۶۰ میلیون و هزینهٔ فرصت ۲۵ میلیون است. سود حسابداری و سود اقتصادی به ترتیب کدام‌اند؟",
            options = listOf("۱۵ و ۴۰ میلیون", "۴۰ و ۱۵ میلیون", "۶۰ و ۲۵ میلیون", "۴۰ و ۶۵ میلیون"),
            correctOptionIndex = 1,
            zeroLevelSolution = "سود حسابداری = ۱۰۰ − ۶۰ = ۴۰ میلیون. سود اقتصادی = ۴۰ − ۲۵ = ۱۵ میلیون.",
            shortcutTechnique = "اقتصادی = حسابداری − هزینهٔ فرصت."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_11", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "اگر درآمد اسمی یک کارمند در سال جاری ۲۰ درصد زیاد شود و نرخ تورم همان سال ۳۵ درصد باشد، قدرت خرید واقعی او چه تغییری کرده است؟",
            options = listOf("۱۵ درصد افزایش", "۵۵ درصد افزایش", "کاهش یافته است", "بدون تغییر مانده است"),
            correctOptionIndex = 2,
            zeroLevelSolution = "چون نرخ رشد قیمت‌ها (۳۵٪) از نرخ رشد درآمد اسمی (۲۰٪) بیشتر بوده است، درآمد واقعی و قدرت خرید کاهش می‌یابد.",
            shortcutTechnique = "رشد درآمد < نرخ تورم ← کاهش قدرت خرید."
        ),
        QuizQuestionItem(
            id = "q_deep_econ_12", subjectId = "economics", difficultyTag = "$TAG_PREFIX — اقتصاد ۱۰",
            questionText = "کدام عامل باعث «حرکت روی منحنی تقاضا» (و نه جابه‌جایی کل منحنی) می‌شود؟",
            options = listOf("افزایش درآمد مصرف‌کننده", "تغییر سلیقه و مد", "تغییر قیمت کالای جانشین", "تغییر قیمت خود کالا"),
            correctOptionIndex = 3,
            zeroLevelSolution = "تنها تغییر قیمت خود کالا موجب حرکت روی همان منحنی تقاضا می‌شود؛ سایر عوامل کل منحنی را به چپ یا راست منتقل می‌کنند.",
            shortcutTechnique = "قیمت خود کالا = حرکت روی منحنی."
        ),

        // ── ۵. زبان انگلیسی Vision 1–3 (۱۲ سؤال: ۳+۳+۳+۳) ──
        QuizQuestionItem(
            id = "q_deep_eng_01", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۰ (Vision 1)",
            questionText = "Look at those dark clouds! It ______ soon.",
            options = listOf("is going to rain", "was raining", "rained", "rains"),
            correctOptionIndex = 0,
            zeroLevelSolution = "وقتی برای پیش‌بینی آینده شاهد عینی و آشکار در حال حاضر وجود دارد (ابرهای تیره)، از ساختار be going to + V1 استفاده می‌کنیم.",
            shortcutTechnique = "شاهد عینی در حال = be going to."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_02", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۰ (Vision 1)",
            questionText = "While I ______ to school yesterday, I saw my old friend.",
            options = listOf("walk", "was walking", "am walking", "have walked"),
            correctOptionIndex = 1,
            zeroLevelSolution = "پس از while برای عملی که در گذشته در حال جریان بوده از گذشتهٔ استمراری (was/were + V-ing) استفاده می‌شود.",
            shortcutTechnique = "while + گذشتهٔ استمراری."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_03", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۰ (Vision 1)",
            questionText = "Damavand is ______ mountain in Iran.",
            options = listOf("high", "higher than", "the highest", "most high"),
            correctOptionIndex = 2,
            zeroLevelSolution = "وجود حرف تعریف the و اشاره به کل ایران (in Iran) نشانهٔ صفت عالی (superlative) است: the + highest.",
            shortcutTechnique = "the + ... + in/of = صفت عالی."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_04", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۱ (Vision 2)",
            questionText = "We have lived in this city ______ 2018.",
            options = listOf("for", "during", "ago", "since"),
            correctOptionIndex = 3,
            zeroLevelSolution = "در زمان حال کامل (have lived)، برای نقطهٔ آغاز مشخص (سال ۲۰۱۸) از since و برای مدت زمان از for استفاده می‌کنیم.",
            shortcutTechnique = "نقطهٔ شروع (2018) = since."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_05", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۱ (Vision 2)",
            questionText = "She enjoys ______ historical books in her free time.",
            options = listOf("reading", "to read", "read", "reads"),
            correctOptionIndex = 0,
            zeroLevelSolution = "فعل enjoy همواره پس از خود اسم مصدر (V-ing) می‌گیرد.",
            shortcutTechnique = "enjoy / finish / avoid + V-ing."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_06", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۱ (Vision 2)",
            questionText = "If you ______ more water every day, you will feel healthier.",
            options = listOf("will drink", "drink", "drank", "drunk"),
            correctOptionIndex = 1,
            zeroLevelSolution = "در جملهٔ شرطی نوع ۱، پس از if باید حال ساده بیاید: If + Present Simple , will + V1.",
            shortcutTechnique = "شرطی نوع ۱: هرگز will بعد از if نمی‌آید."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_07", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۱ (Vision 2)",
            questionText = "There is only ______ sugar left in the jar, so please buy some.",
            options = listOf("a few", "many", "a little", "few"),
            correctOptionIndex = 2,
            zeroLevelSolution = "sugar اسم غیرقابل‌شمارش است و فقط با little / a little به کار می‌رود (few و many برای قابل‌شمارش جمع است).",
            shortcutTechnique = "غیرقابل‌شمارش (sugar) = a little."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_08", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۲ (Vision 3)",
            questionText = "Ali never forgets his homework, ______?",
            options = listOf("doesn't he", "isn't he", "did he", "does he"),
            correctOptionIndex = 3,
            zeroLevelSolution = "واژهٔ never جمله را منفی می‌کند؛ پس question tag باید مثبت باشد و با فعل کمکی حال سادهٔ سوم‌شخص مفرد (does he) ساخته شود.",
            shortcutTechnique = "never = جملهٔ منفی ← tag مثبت."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_09", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۲ (Vision 3)",
            questionText = "Many trees ______ in this park last year.",
            options = listOf("were planted", "planted", "are planting", "have planted"),
            correctOptionIndex = 0,
            zeroLevelSolution = "فعل مجهول است (درختان کاشته شدند) و قید last year نشانهٔ گذشتهٔ ساده است؛ چون trees جمع است: were planted.",
            shortcutTechnique = "جمع + گذشته + مجهول = were + P.P."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_10", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۲ (Vision 3)",
            questionText = "The scientist ______ discovered this medicine won a prize.",
            options = listOf("which", "who", "whom", "where"),
            correctOptionIndex = 1,
            zeroLevelSolution = "مرجع ضمیر انسان است (scientist) و بلافاصله بعد از جای خالی فعل آمده است (discovered)؛ پس ضمیر فاعلی who درست است.",
            shortcutTechnique = "انسان + فعل = who."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_11", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۲ (Vision 3)",
            questionText = "If I ______ enough money right now, I would buy a laptop.",
            options = listOf("have", "will have", "had", "has"),
            correctOptionIndex = 2,
            zeroLevelSolution = "در جملهٔ شرطی نوع ۲ (خیالی در حال)، ساختار عبارت است از If + گذشتهٔ ساده , would + V1.",
            shortcutTechnique = "جواب شرط would + V1 ← شرط گذشتهٔ ساده (had)."
        ),
        QuizQuestionItem(
            id = "q_deep_eng_12", subjectId = "english", difficultyTag = "$TAG_PREFIX — زبان ۱۲ (Vision 3)",
            questionText = "By the time we arrived at the station, the train ______.",
            options = listOf("leaves", "will leave", "has left", "had left"),
            correctOptionIndex = 3,
            zeroLevelSolution = "برای عملی که پیش از یک عمل گذشتهٔ دیگر (arrived) تمام شده باشد، از گذشتهٔ کامل (had + P.P) استفاده می‌کنیم.",
            shortcutTechnique = "اتفاق اول در گذشته = had + P.P."
        )
    )
}
