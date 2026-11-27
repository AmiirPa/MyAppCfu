package com.example.data.curriculum

/**
 * بستهٔ تمرین تألیفی آزمون اختصاصی فرهنگیان (کنکور ۱۴۰۶)
 *
 * ⚠️ همهٔ سؤال‌های این فایل «تمرین تألیفی» هستند، نه سؤال رسمی سازمان سنجش.
 * کلید هر سؤال با حل تشریحی همراه است و جایگاه گزینهٔ درست میان ۱ تا ۴ متوازن پخش شده است.
 *
 * ۱) بانک هوش و استعداد معلمی (ضریب ۳) در هفت تیپ: دنبالهٔ عددی/حرفی، استعداد کلامی،
 *    استدلال منطقی، درک مطلب و استنباط، تقویت/تضعیف استدلال، موقعیت‌سنجی کلاس و
 *    الگوهای شکلیِ قابل توصیف با متن (بدون تصویر)، و هوش تصویری/فضایی
 *    (آینه، چرخش، ساعت، شمارش شکل، مکعب رنگ‌شده، گسترده، تا کردن کاغذ) که پاسخ همه با اسکریپت محاسبه شده است.
 * ۱ب) بانک مهارت‌های تدریس، ارزشیابی و مدیریت کلاس (تألیفی، بر پایهٔ مفاهیم رایج علوم تربیتی).
 *    پاسخ سؤال‌های دنباله‌ای با اسکریپت بررسی شده است.
 * ۲) آزمون جداگانهٔ هر سه فصل «مهارت معلمی» قرائتی که در اپ آموزش داده شده‌اند
 *    (فصل ۱ ارزش و امتیاز کار معلمی، فصل ۲ صفات معلم، فصل ۳ وظایف معلم).
 *    سؤال‌ها فقط از محتوای درس‌های farh-src-02/03/04 همین اپ ساخته شده‌اند.
 *
 * سیم‌کشی: KonkoorPastExamsArchive (فهرست دفترچه‌ها، فیلتر «فرهنگیان») و
 * FlashcardAndQuizBank.quizQuestions (بانک تست موضوعی).
 */
object FarhangianAuthoredPracticePack1406 {
    private fun p_housh_seq_1(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_seq_1",
        year = 1406,
        title = "هوش و استعداد معلمی — الگوهای عددی و حرفی (دنباله‌ها) — بخش ۱ (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 30,
        description = "تمرین تألیفی (غیررسمی) — ۱۵ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: الگوهای عددی و حرفی (دنباله‌ها).",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 15, 30, 120, "۳۰ دقیقه برای ۱۵ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۷، ۱۲، ۱۷، ۲۲، ۲۷، ؟",
            options = listOf("۳۲", "۳۱", "۳۳", "۳۷"),
            correctOptionIndex = 0,
            zeroLevelSolution = "هر جمله ۵ واحد از جمله قبل بیشتر است (دنباله حسابی با قدر نسبت ۵): ۲۷ + ۵ = ۳۲.",
            shortcutTechnique = "اول تفاضل جمله‌های پشت‌سرهم را بگیر."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۳، ۶، ۱۲، ۲۴، ۴۸، ؟",
            options = listOf("۷۲", "۹۴", "۹۶", "۱۰۰"),
            correctOptionIndex = 2,
            zeroLevelSolution = "هر جمله دو برابر جمله قبل است: ۴۸ × ۲ = ۹۶.",
            shortcutTechnique = "اگر تفاضل‌ها خودشان دوبرابر می‌شوند، نسبت ثابت را امتحان کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۲، ۳، ۵، ۸، ۱۲، ۱۷، ؟",
            options = listOf("۲۲", "۲۳", "۲۴", "۲۵"),
            correctOptionIndex = 1,
            zeroLevelSolution = "تفاضل‌ها ۱، ۲، ۳، ۴، ۵ هستند؛ تفاضل بعدی ۶ است: ۱۷ + ۶ = ۲۳.",
            shortcutTechnique = "تفاضل‌های مرتبه اول را بنویس؛ اگر خودشان الگو دارند، همان را ادامه بده."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۱، ۴، ۹، ۱۶، ۲۵، ؟",
            options = listOf("۳۰", "۳۵", "۴۹", "۳۶"),
            correctOptionIndex = 3,
            zeroLevelSolution = "مربع اعداد طبیعی: ۱²، ۲²، ۳²، ۴²، ۵² و بعدی ۶² = ۳۶.",
            shortcutTechnique = "اعداد ۱، ۴، ۹، ۱۶ را همیشه با مربع‌ها مقایسه کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۰، ۳، ۸، ۱۵، ۲۴، ؟",
            options = listOf("۳۳", "۳۶", "۳۵", "۳۲"),
            correctOptionIndex = 2,
            zeroLevelSolution = "هر جمله یکی کمتر از مربع کامل است: ۱−۱، ۴−۱، ۹−۱، ... پس ۳۶ − ۱ = ۳۵.",
            shortcutTechnique = "اعداد نزدیک مربع‌های کامل را با n² ± ۱ بسنج."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۱، ۸، ۲۷، ۶۴، ؟",
            options = listOf("۱۲۵", "۱۰۰", "۸۱", "۱۲۸"),
            correctOptionIndex = 0,
            zeroLevelSolution = "مکعب اعداد طبیعی: ۱³، ۲³، ۳³، ۴³ و بعدی ۵³ = ۱۲۵.",
            shortcutTechnique = "۸، ۲۷، ۶۴ نشانه مکعب‌اند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۱، ۱، ۲، ۳، ۵، ۸، ۱۳، ؟",
            options = listOf("۱۸", "۲۰", "۲۶", "۲۱"),
            correctOptionIndex = 3,
            zeroLevelSolution = "هر جمله مجموع دو جمله قبل است (فیبوناچی): ۸ + ۱۳ = ۲۱.",
            shortcutTechnique = "اگر تفاضل‌ها همان جمله‌های قبلی‌اند، جمع دو جمله قبل را امتحان کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۲، ۱۰، ۴، ۲۰، ۶، ۳۰، ؟",
            options = listOf("۴۰", "۸", "۱۰", "۳۶"),
            correctOptionIndex = 1,
            zeroLevelSolution = "دو دنباله یک‌درمیان: جایگاه‌های فرد ۲، ۴، ۶، ۸ و جایگاه‌های زوج ۱۰، ۲۰، ۳۰. جمله هفتم در جایگاه فرد است: ۸.",
            shortcutTechnique = "وقتی دنباله بالا و پایین می‌رود، جمله‌های یک‌درمیان را جدا کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۱، ۳، ۷، ۱۵، ۳۱، ؟",
            options = listOf("۶۳", "۶۲", "۴۷", "۶۴"),
            correctOptionIndex = 0,
            zeroLevelSolution = "هر جمله = دو برابر جمله قبل + ۱: ۳۱ × ۲ + ۱ = ۶۳ (همه ۲ⁿ − ۱ هستند).",
            shortcutTechnique = "ترکیب «ضرب در ۲ و جمع با ۱» بسیار پرتکرار است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۲، ۳، ۵، ۷، ۱۱، ۱۳، ؟",
            options = listOf("۱۵", "۱۹", "۱۷", "۱۶"),
            correctOptionIndex = 2,
            zeroLevelSolution = "اعداد اول به ترتیب: بعد از ۱۳، عدد اول بعدی ۱۷ است (۱۵ و ۱۶ مرکب‌اند).",
            shortcutTechnique = "وقتی تفاضل‌ها نامنظم‌اند (۱، ۲، ۲، ۴، ۲)، اعداد اول را چک کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۹۶، ۴۸، ۲۴، ۱۲، ؟",
            options = listOf("۴", "۶", "۸", "۰"),
            correctOptionIndex = 1,
            zeroLevelSolution = "هر جمله نصف جمله قبل است: ۱۲ ÷ ۲ = ۶.",
            shortcutTechnique = "دنباله نزولی را هم با تقسیم امتحان کن، نه فقط تفریق."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۱، ۱، ۲، ۶، ۲۴، ؟",
            options = listOf("۴۸", "۹۶", "۱۴۴", "۱۲۰"),
            correctOptionIndex = 3,
            zeroLevelSolution = "هر جمله = جمله قبل × شماره مرحله: ۱×۱، ۱×۲، ۲×۳، ۶×۴، ۲۴×۵ = ۱۲۰ (فاکتوریل).",
            shortcutTechnique = "اگر نسبت‌ها ۱، ۲، ۳، ۴ هستند، ضرب در عدد رو به افزایش است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۲، ۵، ۱۰، ۱۳، ۲۶، ۲۹، ؟",
            options = listOf("۳۲", "۵۲", "۵۸", "۶۱"),
            correctOptionIndex = 2,
            zeroLevelSolution = "عملیات یک‌درمیان: +۳، ×۲، +۳، ×۲، +۳ و حالا ×۲: ۲۹ × ۲ = ۵۸.",
            shortcutTechnique = "وقتی تفاضل‌ها پرش دارند، دو عمل متناوب را امتحان کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۱، ۳، ۶، ۱۰، ۱۵، ؟",
            options = listOf("۲۱", "۲۰", "۲۵", "۱۸"),
            correctOptionIndex = 0,
            zeroLevelSolution = "اعداد مثلثی: تفاضل‌ها ۲، ۳، ۴، ۵ و بعدی ۶: ۱۵ + ۶ = ۲۱.",
            shortcutTechnique = "۱، ۳، ۶، ۱۰ همان مجموع ۱ تا n است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_1_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۳، ۴، ۷، ۱۲، ۱۹، ؟",
            options = listOf("۲۶", "۲۷", "۳۰", "۲۸"),
            correctOptionIndex = 3,
            zeroLevelSolution = "تفاضل‌ها ۱، ۳، ۵، ۷ (اعداد فرد) و بعدی ۹: ۱۹ + ۹ = ۲۸.",
            shortcutTechnique = "تفاضل‌های فرد پشت‌سرهم یعنی الگوی مربعی."
        )
        )
    )
    private fun p_housh_seq_2(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_seq_2",
        year = 1406,
        title = "هوش و استعداد معلمی — الگوهای عددی و حرفی (دنباله‌ها) — بخش ۲ (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 30,
        description = "تمرین تألیفی (غیررسمی) — ۱۵ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: الگوهای عددی و حرفی (دنباله‌ها).",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 15, 30, 120, "۳۰ دقیقه برای ۱۵ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۵، −۱۰، ۲۰، −۴۰، ؟",
            options = listOf("۸۰", "−۸۰", "۶۰", "−۶۰"),
            correctOptionIndex = 0,
            zeroLevelSolution = "هر جمله = جمله قبل × (−۲): −۴۰ × (−۲) = ۸۰.",
            shortcutTechnique = "علامت یک‌درمیان عوض می‌شود؟ ضرب در عدد منفی."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۲، ۶، ۱۲، ۲۰، ۳۰، ؟",
            options = listOf("۴۰", "۳۶", "۴۲", "۴۴"),
            correctOptionIndex = 2,
            zeroLevelSolution = "هر جمله n(n+1) است: ۱×۲، ۲×۳، ۳×۴، ۴×۵، ۵×۶ و بعدی ۶×۷ = ۴۲.",
            shortcutTechnique = "حاصل‌ضرب دو عدد متوالی را بشناس."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۲، ۵، ۱۴، ۴۱، ؟",
            options = listOf("۱۲۳", "۱۲۲", "۱۲۱", "۸۲"),
            correctOptionIndex = 1,
            zeroLevelSolution = "هر جمله = سه برابر جمله قبل − ۱: ۴۱ × ۳ − ۱ = ۱۲۲.",
            shortcutTechnique = "نسبت تقریباً ۳ است؟ ضرب در ۳ و یک اصلاح کوچک."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۱، ۲، ۴، ۷، ۱۱، ۱۶، ؟",
            options = listOf("۲۱", "۲۰", "۲۳", "۲۲"),
            correctOptionIndex = 3,
            zeroLevelSolution = "تفاضل‌ها ۱، ۲، ۳، ۴، ۵ و بعدی ۶: ۱۶ + ۶ = ۲۲.",
            shortcutTechnique = "مثل دنباله ۳ است؛ تفاضل‌ها یکی‌یکی زیاد می‌شوند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد بعدی دنباله کدام است؟  ۱، ۳، ۹، ۲۷، ۸۱، ؟",
            options = listOf("۱۶۲", "۲۴۰", "۲۴۳", "۳۲۴"),
            correctOptionIndex = 2,
            zeroLevelSolution = "توان‌های ۳: ۸۱ × ۳ = ۲۴۳.",
            shortcutTechnique = "۹، ۲۷، ۸۱ نشانه توان‌های ۳ است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "با توجه به ترتیب الفبای فارسی (ا، ب، پ، ت، ث، ج، چ، ح، خ، د، ذ، ر، ز، ژ، س، ش، ص، ض، ط، ظ، ع، غ، ف، ق، ک، گ، ل، م، ن، و، ه، ی)، حرف بعدی کدام است؟  ا، پ، ث، چ، ؟",
            options = listOf("خ", "ح", "د", "ذ"),
            correctOptionIndex = 0,
            zeroLevelSolution = "هر بار یک حرف جا می‌افتد: ا (۱)، پ (۳)، ث (۵)، چ (۷)؛ حرف نهم «خ» است.",
            shortcutTechnique = "حروف را به عدد جایگاهشان تبدیل کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "با توجه به ترتیب الفبای فارسی (ا، ب، پ، ت، ث، ج، چ، ح، خ، د، ذ، ر، ز، ژ، س، ش، ص، ض، ط، ظ، ع، غ، ف، ق، ک، گ، ل، م، ن، و، ه، ی)، حرف بعدی کدام است؟  ب، ث، ح، ذ، ؟",
            options = listOf("ز", "س", "ر", "ژ"),
            correctOptionIndex = 3,
            zeroLevelSolution = "فاصله هر حرف تا حرف بعدی سه جایگاه است؛ حرف بعدی ۱۲ جایگاه بعد از «ب» است.",
            shortcutTechnique = "حروف را شماره‌گذاری کن و تفاضل جایگاه‌ها را بگیر."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "با توجه به ترتیب الفبای فارسی (ا، ب، پ، ت، ث، ج، چ، ح، خ، د، ذ، ر، ز، ژ، س، ش، ص، ض، ط، ظ، ع، غ، ف، ق، ک، گ، ل، م، ن، و، ه، ی)، حرف بعدی کدام است؟  ا، ب، ت، چ، ذ، ؟",
            options = listOf("س", "ش", "ص", "ژ"),
            correctOptionIndex = 1,
            zeroLevelSolution = "فاصله‌ها ۱، ۲، ۳، ۴ و فاصله بعدی ۵ است: جایگاه ۱۰ + ۵ = جایگاه ۱۵.",
            shortcutTechnique = "مثل دنباله اعداد، تفاضل جایگاه‌ها را بنویس."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "با توجه به ترتیب الفبای فارسی (ا، ب، پ، ت، ث، ج، چ، ح، خ، د، ذ، ر، ز، ژ، س، ش، ص، ض، ط، ظ، ع، غ، ف، ق، ک، گ، ل، م، ن، و، ه، ی)، حرف بعدی کدام است؟  ی، و، م، گ، ؟",
            options = listOf("ق", "ک", "ف", "غ"),
            correctOptionIndex = 0,
            zeroLevelSolution = "از آخر الفبا یکی‌درمیان به عقب می‌آییم: ی، و، م، گ و بعدی «ق».",
            shortcutTechnique = "دنباله نزولی حروف = شمارش معکوس جایگاه‌ها."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "الگو را کامل کنید:  ۲الف، ۴ب، ۸پ، ۱۶ت، ؟",
            options = listOf("۳۲ج", "۲۴ث", "۳۲ث", "۲۰ث"),
            correctOptionIndex = 2,
            zeroLevelSolution = "عددها هر بار دو برابر می‌شوند (۱۶ × ۲ = ۳۲) و حرف‌ها به ترتیب الفبا جلو می‌روند (الف، ب، پ، ت، ث). پس «۳۲ث».",
            shortcutTechnique = "در الگوهای ترکیبی، بخش عددی و بخش حرفی را جداگانه حل کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "در یک ساعت دیواری، عقربه ساعت‌شمار ساعت ۱۲ را نشان می‌دهد و هر بار ۵ ساعت جلو می‌رود: ۱۲، ۵، ۱۰، ۳، ... جایگاه بعدی کدام عدد ساعت است؟",
            options = listOf("۷", "۸", "۹", "۱۳"),
            correctOptionIndex = 1,
            zeroLevelSolution = "روی صفحه ۱۲ساعته حساب می‌کنیم: ۳ + ۵ = ۸. (۱۰ + ۵ = ۱۵ یعنی ۳ روی ساعت.)",
            shortcutTechnique = "در الگوهای چرخشی (ساعت، روزهای هفته) باقی‌مانده تقسیم بر دوره را بگیر."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "اگر امروز سه‌شنبه باشد، ۱۰۰ روز بعد چه روزی از هفته است؟",
            options = listOf("چهارشنبه", "جمعه", "سه‌شنبه", "پنجشنبه"),
            correctOptionIndex = 3,
            zeroLevelSolution = "هر ۷ روز روز هفته تکرار می‌شود. باقی‌مانده ۱۰۰ بر ۷ برابر ۲ است (۹۸ = ۱۴ × ۷). دو روز بعد از سه‌شنبه، پنجشنبه است.",
            shortcutTechnique = "فقط باقی‌مانده تقسیم بر ۷ مهم است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "در الگوی تکراری «● ▲ ■ ● ▲ ■ ● ...»، شکل بیست‌وپنجم کدام است؟",
            options = listOf("▲", "■", "●", "هر سه شکل به یک اندازه ممکن‌اند"),
            correctOptionIndex = 2,
            zeroLevelSolution = "دوره الگو ۳ شکل است. باقی‌مانده ۲۵ بر ۳ برابر ۱ است، پس شکل بیست‌وپنجم همان شکل اول دوره یعنی ● است.",
            shortcutTechnique = "جایگاه n در الگوی دوره‌ای = باقی‌مانده n بر طول دوره."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "عدد گم‌شده کدام است؟  ۳، ۹، ؟، ۸۱، ۲۴۳",
            options = listOf("۲۷", "۱۸", "۳۶", "۴۵"),
            correctOptionIndex = 0,
            zeroLevelSolution = "هر جمله سه برابر جمله قبل است: ۹ × ۳ = ۲۷ و ۲۷ × ۳ = ۸۱.",
            shortcutTechnique = "برای جای خالی وسط، قاعده را از هر دو طرف امتحان کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_seq_2_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای عددی و حرفی (دنباله‌ها)",
            questionText = "در جدول زیر، در هر سطر عدد سوم از دو عدد اول ساخته شده است: «۲، ۳ → ۱۳»، «۴، ۱ → ۱۷»، «۳، ۵ → ؟». عدد مجهول کدام است؟",
            options = listOf("۱۵", "۲۵", "۸", "۳۴"),
            correctOptionIndex = 3,
            zeroLevelSolution = "قاعده: مجموع مربع‌های دو عدد. ۲² + ۳² = ۱۳ و ۴² + ۱² = ۱۷؛ پس ۳² + ۵² = ۹ + ۲۵ = ۳۴.",
            shortcutTechnique = "ضرب و جمع ساده را امتحان کن؛ اگر جواب نداد، سراغ مربع‌ها برو."
        )
        )
    )
    private fun p_housh_verbal(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_verbal",
        year = 1406,
        title = "هوش و استعداد معلمی — استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 48,
        description = "تمرین تألیفی (غیررسمی) — ۲۴ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز.",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 24, 48, 120, "۴۸ دقیقه برای ۲۴ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «کتاب : کتابخانه» مانند رابطه کدام گزینه است؟",
            options = listOf("دارو : داروخانه", "نان : گندم", "معلم : شاگرد", "قلم : نوشتن"),
            correctOptionIndex = 0,
            zeroLevelSolution = "کتابخانه جایی است که کتاب در آن نگهداری و عرضه می‌شود؛ داروخانه هم جای نگهداری و عرضه دارو است (رابطه «شیء : مکان آن»).",
            shortcutTechnique = "اول رابطه جفت اول را در یک جمله بساز، بعد همان جمله را روی گزینه‌ها امتحان کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «تشنگی : آب» مانند رابطه کدام گزینه است؟",
            options = listOf("باران : ابر", "گرسنگی : معده", "خستگی : استراحت", "سرما : زمستان"),
            correctOptionIndex = 2,
            zeroLevelSolution = "آب نیاز «تشنگی» را برطرف می‌کند؛ استراحت هم خستگی را برطرف می‌کند (رابطه «نیاز : برطرف‌کننده»).",
            shortcutTechnique = "جمله رابطه: «ب، الف را برطرف می‌کند»."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «نقاش : قلم‌مو» مانند رابطه کدام گزینه است؟",
            options = listOf("شاعر : شعر", "جراح : چاقوی جراحی", "نانوا : نان", "باغبان : باغ"),
            correctOptionIndex = 1,
            zeroLevelSolution = "قلم‌مو ابزار کار نقاش است؛ چاقوی جراحی ابزار کار جراح است. «شاعر : شعر» و «نانوا : نان» رابطه «سازنده : محصول» دارند.",
            shortcutTechnique = "ابزار را با محصول اشتباه نگیر."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «جرعه : نوشیدن» مانند رابطه کدام گزینه است؟",
            options = listOf("قطره : باران", "گام : جاده", "ورق : کتاب", "لقمه : خوردن"),
            correctOptionIndex = 3,
            zeroLevelSolution = "جرعه یک واحد از عمل نوشیدن است و لقمه یک واحد از عمل خوردن. در «قطره : باران» و «ورق : کتاب» رابطه «جزء : کل» میان دو اسم است، نه واحدِ یک عمل.",
            shortcutTechnique = "به نوع کلمه دوم دقت کن: اینجا «فعل/عمل» است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "کدام واژه با بقیه هم‌گروه نیست؟",
            options = listOf("مکعب", "کره", "مثلث", "استوانه"),
            correctOptionIndex = 2,
            zeroLevelSolution = "مکعب، کره و استوانه شکل‌های سه‌بعدی (حجم) هستند؛ مثلث یک شکل دوبعدی (مسطح) است.",
            shortcutTechnique = "ویژگی مشترک سه گزینه را پیدا کن؛ گزینه‌ای که آن را ندارد جواب است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "کدام واژه با بقیه هم‌گروه نیست؟",
            options = listOf("خرسند", "اندوهگین", "غمگین", "دل‌تنگ"),
            correctOptionIndex = 0,
            zeroLevelSolution = "اندوهگین، غمگین و دل‌تنگ همه بر ناراحتی دلالت دارند؛ «خرسند» یعنی شاد و راضی.",
            shortcutTechnique = "گروه معنایی را مشخص کن: مثبت یا منفی؟"
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "کدام واژه با بقیه هم‌گروه نیست؟",
            options = listOf("نیما یوشیج", "سهراب سپهری", "مهدی اخوان ثالث", "سعدی"),
            correctOptionIndex = 3,
            zeroLevelSolution = "نیما، سپهری و اخوان شاعران معاصرند؛ سعدی شاعر قرن هفتم است.",
            shortcutTechnique = "دوره زمانی هم یک معیار دسته‌بندی است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "متضاد واژه «اقبال» در جمله «مردم از این کتاب اقبال کردند» کدام است؟",
            options = listOf("استقبال", "ادبار (روی‌گردانی)", "خوشبختی", "پذیرش"),
            correctOptionIndex = 1,
            zeroLevelSolution = "«اقبال» در این جمله یعنی روی آوردن و استقبال؛ متضاد آن «ادبار» یعنی روی برگرداندن است. «خوشبختی» معنای دیگر اقبال است که با این جمله نمی‌خواند.",
            shortcutTechnique = "معنای واژه را از بافت جمله بگیر."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "هم‌معنای واژه «متواضع» کدام است؟",
            options = listOf("فروتن", "متکبر", "زیرک", "پرحرف"),
            correctOptionIndex = 0,
            zeroLevelSolution = "متواضع یعنی کسی که خود را بزرگ نمی‌گیرد؛ یعنی فروتن. متکبر متضاد آن است.",
            shortcutTechnique = "اول متضاد را حذف کن، چون رایج‌ترین دام است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «دانه : درخت» مانند رابطه کدام گزینه است؟",
            options = listOf("برگ : شاخه", "آب : یخ", "کودک : بزرگسال", "میوه : باغ"),
            correctOptionIndex = 2,
            zeroLevelSolution = "دانه مرحله آغازین رشد درخت است و کودک مرحله آغازین رشد انسان بزرگسال (رابطه «مرحله آغاز : مرحله رشدیافته»). «آب : یخ» تغییر حالت است، نه رشد.",
            shortcutTechnique = "رشد طبیعی را با تغییر حالت فیزیکی قاطی نکن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «سکوت : فریاد» مانند رابطه کدام گزینه است؟",
            options = listOf("آرامش : سکون", "تاریکی : روشنایی", "صدا : گوش", "حرف : کلمه"),
            correctOptionIndex = 1,
            zeroLevelSolution = "سکوت و فریاد دو قطب متضادِ صدا هستند؛ تاریکی و روشنایی هم دو قطب متضادِ نور. «آرامش : سکون» تقریباً هم‌معنا هستند.",
            shortcutTechnique = "رابطه تضاد را از رابطه ترادف جدا کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «پزشک : بیمار» مانند رابطه کدام گزینه است؟",
            options = listOf("پرستار : بیمارستان", "مهندس : ساختمان", "داروساز : دارو", "وکیل : موکل"),
            correctOptionIndex = 3,
            zeroLevelSolution = "پزشک به بیمار خدمت حرفه‌ای می‌دهد؛ وکیل به موکل (رابطه «ارائه‌دهنده خدمت : دریافت‌کننده خدمت»).",
            shortcutTechnique = "دو طرف رابطه هر دو انسان‌اند؛ گزینه‌ای را بگیر که دو انسان دارد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "کدام عدد با بقیه هم‌گروه نیست؟  ۲۷، ۶۴، ۱۲۵، ۱۵۰",
            options = listOf("۲۷", "۶۴", "۱۵۰", "۱۲۵"),
            correctOptionIndex = 2,
            zeroLevelSolution = "۲۷ = ۳³، ۶۴ = ۴³ و ۱۲۵ = ۵³ مکعب کامل‌اند؛ ۱۵۰ مکعب کامل نیست.",
            shortcutTechnique = "ویژگی ریاضی مشترک (مربع، مکعب، اول) را چک کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "کدام عدد با بقیه هم‌گروه نیست؟  ۱۳، ۱۷، ۲۱، ۲۳",
            options = listOf("۲۱", "۱۳", "۱۷", "۲۳"),
            correctOptionIndex = 0,
            zeroLevelSolution = "۱۳، ۱۷ و ۲۳ عدد اول‌اند؛ ۲۱ = ۳ × ۷ مرکب است.",
            shortcutTechnique = "عددهای فرد را از نظر اول بودن چک کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "اگر در یک رمز، «کتاب» به صورت «باتک» نوشته شود، «دفتر» چگونه نوشته می‌شود؟",
            options = listOf("دفرت", "رفتد", "تفرد", "رتفد"),
            correctOptionIndex = 3,
            zeroLevelSolution = "رمز، حروف واژه را برعکس می‌نویسد: ک‌ت‌ا‌ب ← ب‌ا‌ت‌ک. پس د‌ف‌ت‌ر ← ر‌ت‌ف‌د.",
            shortcutTechnique = "جایگاه هر حرف را در واژه اصلی و رمزشده مقایسه کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_16",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "در یک رمز، هر عدد دو برابر و سپس یک واحد کم می‌شود: ۳ ← ۵ و ۷ ← ۱۳. رمز عدد ۱۲ کدام است؟",
            options = listOf("۲۴", "۲۳", "۲۵", "۱۳"),
            correctOptionIndex = 1,
            zeroLevelSolution = "۱۲ × ۲ = ۲۴ و ۲۴ − ۱ = ۲۳.",
            shortcutTechnique = "قاعده رمز را روی همه نمونه‌ها چک کن، بعد به کار ببر."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_17",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «پرده : پنجره» مانند رابطه کدام گزینه است؟",
            options = listOf("پلک : چشم", "دیوار : خانه", "سقف : باران", "کلید : در"),
            correctOptionIndex = 0,
            zeroLevelSolution = "پرده جلوی پنجره را می‌پوشاند و باز و بسته می‌شود؛ پلک هم جلوی چشم را می‌پوشاند و باز و بسته می‌شود.",
            shortcutTechnique = "کارکرد را با هم بسنج، نه فقط جزء بودن را."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_18",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "کدام گزینه با بقیه هم‌گروه نیست؟",
            options = listOf("دیدن", "شنیدن", "خواندن", "بوییدن"),
            correctOptionIndex = 2,
            zeroLevelSolution = "دیدن، شنیدن و بوییدن کارکرد مستقیم حواس پنج‌گانه‌اند؛ خواندن یک مهارت آموختنی است.",
            shortcutTechnique = "حس طبیعی را از مهارت آموختنی جدا کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_19",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «خشکسالی : قحطی» مانند رابطه کدام گزینه است؟",
            options = listOf("باران : سیل", "بی‌خوابی : خستگی", "درخت : جنگل", "گرما : تابستان"),
            correctOptionIndex = 1,
            zeroLevelSolution = "خشکسالی علت قحطی است و بی‌خوابی علت خستگی (رابطه علت و معلول منفی). «باران : سیل» هم علّی است ولی باران همیشه به سیل نمی‌انجامد؛ «بی‌خوابی : خستگی» نزدیک‌ترین تناظر است.",
            shortcutTechnique = "رابطه علت و معلول را با رابطه همراهی فصلی (گرما : تابستان) قاطی نکن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_20",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "کدام واژه با بقیه هم‌گروه نیست؟",
            options = listOf("متر", "خط‌کش", "نوار اندازه‌گیری", "ترازو"),
            correctOptionIndex = 3,
            zeroLevelSolution = "متر، خط‌کش و نوار اندازه‌گیری طول را می‌سنجند؛ ترازو جرم (وزن) را می‌سنجد.",
            shortcutTechnique = "کمیتی را که هر ابزار می‌سنجد، بنویس."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_21",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "اگر «همه گل‌ها گیاه‌اند» را بدانیم، رابطه «گل : گیاه» مانند کدام است؟",
            options = listOf("پرنده : گنجشک", "گل : باغ", "گنجشک : پرنده", "برگ : درخت"),
            correctOptionIndex = 2,
            zeroLevelSolution = "رابطه «زیرمجموعه : مجموعه» است؛ گنجشک نوعی پرنده است. «پرنده : گنجشک» ترتیب را برعکس کرده و «برگ : درخت» جزء و کل است، نه نوع و جنس.",
            shortcutTechnique = "به ترتیب دو طرف رابطه حساس باش."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_22",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «هفته : روز» مانند رابطه کدام است؟",
            options = listOf("سال : ماه", "ساعت : روز", "دقیقه : ساعت", "قرن : دهه‌ها و سال‌ها و ماه‌ها"),
            correctOptionIndex = 0,
            zeroLevelSolution = "هفته از چند روز تشکیل شده است و سال از چند ماه (رابطه «کل : جزء سازنده» با واحد زمان). «ساعت : روز» و «دقیقه : ساعت» ترتیب را برعکس کرده‌اند.",
            shortcutTechnique = "ترتیب «کل : جزء» را حفظ کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_23",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "کدام واژه با بقیه هم‌گروه نیست؟",
            options = listOf("نهنگ", "دلفین", "کوسه", "شیر"),
            correctOptionIndex = 3,
            zeroLevelSolution = "نهنگ، دلفین و کوسه جانوران دریایی‌اند؛ شیر جانور خشکی است. (اگر معیار پستاندار بود، کوسه بیرون می‌افتاد؛ ولی فقط معیار زیستگاه یک گزینه را به‌تنهایی جدا می‌کند.)",
            shortcutTechnique = "معیاری را انتخاب کن که دقیقاً یک گزینه را جدا کند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_verbal_24",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استعداد کلامی: تشابه، تضاد، دسته‌بندی و رمز",
            questionText = "رابطه «سؤال : پاسخ» مانند رابطه کدام است؟",
            options = listOf("معلم : کلاس", "مشکل : راه‌حل", "کتاب : خواندن", "دانش : کتاب"),
            correctOptionIndex = 1,
            zeroLevelSolution = "پاسخ به سؤال جواب می‌دهد و راه‌حل مشکل را برطرف می‌کند (رابطه «مسئله : پاسخ به آن»).",
            shortcutTechnique = "جمله «ب، الف را حل/جواب می‌دهد» را بساز."
        )
        )
    )
    private fun p_housh_logic_1(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_logic_1",
        year = 1406,
        title = "هوش و استعداد معلمی — استدلال منطقی و استنتاج — بخش ۱ (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 28,
        description = "تمرین تألیفی (غیررسمی) — ۱۴ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: استدلال منطقی و استنتاج.",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 14, 28, 120, "۲۸ دقیقه برای ۱۴ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "اگر «همه معلمان صبورند» و «علی معلم است»، کدام نتیجه قطعی است؟",
            options = listOf("علی صبور است.", "همه افراد صبور معلم‌اند.", "علی صبور نیست.", "هیچ نتیجه قطعی‌ای نمی‌توان گرفت."),
            correctOptionIndex = 0,
            zeroLevelSolution = "قیاس معتبر: هر معلمی صبور است و علی معلم است، پس علی صبور است. اما «همه صبورها معلم‌اند» از مقدمات برنمی‌آید (عکس کلی نادرست).",
            shortcutTechnique = "در قیاس، از مقدمه کلی به مصداق آن برو؛ عکس کلی را نتیجه نگیر."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "اگر «بعضی دانش‌آموزان ورزشکارند» و «همه ورزشکاران سحرخیزند»، کدام نتیجه قطعی است؟",
            options = listOf("همه دانش‌آموزان سحرخیزند.", "همه سحرخیزان دانش‌آموزند.", "بعضی دانش‌آموزان سحرخیزند.", "هیچ دانش‌آموزی سحرخیز نیست."),
            correctOptionIndex = 2,
            zeroLevelSolution = "آن دانش‌آموزانی که ورزشکارند، چون همه ورزشکاران سحرخیزند، سحرخیزند؛ پس دست‌کم بعضی دانش‌آموزان سحرخیزند. درباره بقیه دانش‌آموزان چیزی نمی‌دانیم.",
            shortcutTechnique = "«بعضی» + «همه» ← نتیجه «بعضی»."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "اگر «هیچ ماهی‌ای پستاندار نیست» و «همه کوسه‌ها ماهی‌اند»، کدام نتیجه درست است؟",
            options = listOf("بعضی کوسه‌ها پستاندارند.", "هیچ کوسه‌ای پستاندار نیست.", "همه پستانداران کوسه‌اند.", "بعضی پستانداران ماهی‌اند."),
            correctOptionIndex = 1,
            zeroLevelSolution = "کوسه‌ها زیرمجموعه ماهی‌ها هستند و هیچ ماهی‌ای پستاندار نیست؛ پس هیچ کوسه‌ای پستاندار نیست.",
            shortcutTechnique = "اگر کل مجموعه از چیزی بیرون است، زیرمجموعه‌اش هم بیرون است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "«اگر باران ببارد، زمین خیس می‌شود.» امروز زمین خیس نیست. کدام نتیجه معتبر است؟",
            options = listOf("امروز باران باریده است.", "زمین فقط با باران خیس می‌شود.", "نمی‌توان هیچ نتیجه‌ای گرفت.", "امروز باران نباریده است."),
            correctOptionIndex = 3,
            zeroLevelSolution = "رفع تالی: اگر «الف ← ب» و «ب» برقرار نیست، پس «الف» هم برقرار نیست. چون زمین خیس نیست، باران نباریده است.",
            shortcutTechnique = "نفی نتیجه ← نفی شرط (معتبر)."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "«اگر باران ببارد، زمین خیس می‌شود.» امروز زمین خیس است. کدام گزاره درست است؟",
            options = listOf("حتماً باران باریده است.", "حتماً باران نباریده است.", "نمی‌توان مطمئن بود که باران باریده است.", "زمین فقط با باران خیس می‌شود."),
            correctOptionIndex = 2,
            zeroLevelSolution = "وضع تالی مغالطه است: خیس بودن زمین ممکن است علت دیگری داشته باشد (مثلاً آب‌پاشی). پس باریدن باران قطعی نیست.",
            shortcutTechnique = "اثبات نتیجه، شرط را ثابت نمی‌کند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "سارا از مریم بلندتر است و مریم از زهرا بلندتر است. کدام جمله قطعاً درست است؟",
            options = listOf("سارا از زهرا بلندتر است.", "زهرا از سارا بلندتر است.", "مریم بلندترین است.", "زهرا از مریم بلندتر است."),
            correctOptionIndex = 0,
            zeroLevelSolution = "رابطه «بلندتر بودن» تراگذر است: سارا > مریم > زهرا، پس سارا > زهرا.",
            shortcutTechnique = "روابط ترتیبی را روی یک خط بچین."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "پنج نفر (الف، ب، پ، ت، ث) در یک صف ایستاده‌اند. «ب» دقیقاً وسط است، «الف» اول صف است و «ث» بلافاصله بعد از «ب» است. «ت» آخر صف نیست. چه کسی آخر صف است؟",
            options = listOf("ت", "ث", "ب", "پ"),
            correctOptionIndex = 3,
            zeroLevelSolution = "جایگاه ۱: الف، جایگاه ۳: ب، جایگاه ۴: ث. دو نفر باقی‌مانده «پ» و «ت» برای جایگاه‌های ۲ و ۵ می‌مانند. چون «ت» آخر نیست، «ت» جایگاه ۲ و «پ» جایگاه ۵ (آخر) است.",
            shortcutTechnique = "اول جایگاه‌های قطعی را بنشان، بعد با حذف کامل کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "در یک کلاس، هر کس ریاضی را دوست دارد، فیزیک را هم دوست دارد. رضا فیزیک را دوست ندارد. کدام نتیجه درست است؟",
            options = listOf("رضا ریاضی را دوست دارد.", "رضا ریاضی را دوست ندارد.", "رضا هیچ درسی را دوست ندارد.", "اطلاعات کافی نیست."),
            correctOptionIndex = 1,
            zeroLevelSolution = "اگر رضا ریاضی را دوست داشت، طبق قاعده باید فیزیک را هم دوست می‌داشت. چون فیزیک را دوست ندارد، ریاضی را هم دوست ندارد (رفع تالی).",
            shortcutTechnique = "قاعده «اگر ... آنگاه ...» را با نفی نتیجه امتحان کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "چهار دوست (علی، حسن، رضا، مهدی) هر کدام یک رنگ (قرمز، آبی، سبز، زرد) را دوست دارند و رنگ‌ها تکراری نیستند. علی آبی یا سبز را دوست دارد. حسن قرمز را دوست دارد. رضا سبز را دوست ندارد و زرد را هم دوست ندارد. مهدی چه رنگی را دوست دارد؟",
            options = listOf("زرد", "سبز", "آبی", "قرمز"),
            correctOptionIndex = 0,
            zeroLevelSolution = "حسن = قرمز. رضا نه سبز، نه زرد، نه قرمز (مال حسن)؛ پس رضا = آبی. علی آبی یا سبز، و آبی مال رضاست، پس علی = سبز. برای مهدی فقط زرد می‌ماند.",
            shortcutTechnique = "جدول بکش و خانه‌های ناممکن را ضربدر بزن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "«همه کسانی که در کتابخانه‌اند، کارت عضویت دارند.» کدام گزاره با این جمله ناسازگار است؟",
            options = listOf("مینا کارت عضویت دارد و در کتابخانه نیست.", "مینا نه در کتابخانه است و نه کارت دارد.", "مینا در کتابخانه است و کارت عضویت ندارد.", "مینا در کتابخانه است و کارت دارد."),
            correctOptionIndex = 2,
            zeroLevelSolution = "جمله کلی فقط می‌گوید داخل کتابخانه بودن ← کارت داشتن. تنها حالت ناقض این است که کسی داخل باشد و کارت نداشته باشد.",
            shortcutTechnique = "ناقض «همه الف‌ها ب‌اند» یعنی «الفی که ب نیست»."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "کدام استدلال معتبر است؟",
            options = listOf("همه پرندگان مهره‌دارند؛ گربه مهره‌دار است؛ پس گربه پرنده است.", "همه پرندگان مهره‌دارند؛ عقاب پرنده است؛ پس عقاب مهره‌دار است.", "بعضی دانش‌آموزان شاعرند؛ بعضی شاعران نقاش‌اند؛ پس بعضی دانش‌آموزان نقاش‌اند.", "اگر برق برود، یخچال خاموش می‌شود؛ یخچال خاموش است؛ پس برق رفته است."),
            correctOptionIndex = 1,
            zeroLevelSolution = "تنها گزینه‌ای که نتیجه‌اش ضرورتاً از مقدمات می‌آید، قیاس عقاب است. گربه: حد وسط تکرار نشده؛ دانش‌آموز/نقاش: دو مقدمه جزئی نتیجه ندارد؛ یخچال: وضع تالی.",
            shortcutTechnique = "دو «بعضی» نتیجه نمی‌دهد؛ «وضع تالی» مغالطه است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "از ۳۰ دانش‌آموز یک کلاس، ۱۸ نفر فوتبال و ۱۵ نفر والیبال بازی می‌کنند و هر دانش‌آموز دست‌کم یکی از این دو را بازی می‌کند. چند نفر هر دو را بازی می‌کنند؟",
            options = listOf("۰", "۱۵", "۱۲", "۳"),
            correctOptionIndex = 3,
            zeroLevelSolution = "اصل شمول و طرد: ۱۸ + ۱۵ − (هر دو) = ۳۰، پس «هر دو» = ۳.",
            shortcutTechnique = "وقتی مجموع دو گروه از کل بیشتر است، مازاد همان اشتراک است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "ساعت ۳ بعدازظهر است. ۵۰ ساعت دیگر ساعت چند است؟",
            options = listOf("۵ صبح", "۳ صبح", "۵ بعدازظهر", "۷ بعدازظهر"),
            correctOptionIndex = 2,
            zeroLevelSolution = "۴۸ ساعت یعنی دو شبانه‌روز کامل و ساعت همان ۳ بعدازظهر می‌شود؛ ۲ ساعت اضافه ← ۵ بعدازظهر.",
            shortcutTechnique = "مضرب ۲۴ را کنار بگذار و فقط باقی‌مانده را جلو ببر."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_1_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "اگر «A بزرگ‌تر از B» و «C کوچک‌تر از B» و «D بزرگ‌تر از A» باشد، کوچک‌ترین کدام است؟",
            options = listOf("C", "A", "B", "D"),
            correctOptionIndex = 0,
            zeroLevelSolution = "ترتیب: D > A > B > C. پس کوچک‌ترین C است.",
            shortcutTechnique = "همه روابط را به یک جهت (بزرگ‌تر) تبدیل کن."
        )
        )
    )
    private fun p_housh_logic_2(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_logic_2",
        year = 1406,
        title = "هوش و استعداد معلمی — استدلال منطقی و استنتاج — بخش ۲ (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 30,
        description = "تمرین تألیفی (غیررسمی) — ۱۵ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: استدلال منطقی و استنتاج.",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 15, 30, 120, "۳۰ دقیقه برای ۱۵ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "در یک مسابقه، علی از رضا جلوتر و از محمد عقب‌تر رسید. حسین بلافاصله پس از رضا رسید. اگر چهار نفر باشند، نفر اول کیست؟",
            options = listOf("محمد", "علی", "رضا", "حسین"),
            correctOptionIndex = 0,
            zeroLevelSolution = "محمد > علی > رضا > حسین؛ نفر اول محمد است.",
            shortcutTechnique = "«عقب‌تر از X» یعنی X جلوتر است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "اگر نیمی از یک عدد ۱۵ باشد، یک‌سوم همان عدد چند است؟",
            options = listOf("۵", "۱۵", "۱۰", "۲۰"),
            correctOptionIndex = 2,
            zeroLevelSolution = "نصف عدد ۱۵ است، پس عدد ۳۰ است و یک‌سوم آن ۱۰.",
            shortcutTechnique = "اول خود عدد را پیدا کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "قیمت کالایی ۲۰٪ افزایش و سپس ۲۰٪ کاهش یافت. قیمت نهایی نسبت به قیمت اول چگونه است؟",
            options = listOf("با قیمت اول برابر است.", "۴٪ کمتر است.", "۴٪ بیشتر است.", "۲٪ کمتر است."),
            correctOptionIndex = 1,
            zeroLevelSolution = "۱۰۰ × ۱٫۲ = ۱۲۰ و ۱۲۰ × ۰٫۸ = ۹۶؛ یعنی ۴٪ کمتر از قیمت اول.",
            shortcutTechnique = "درصدها روی پایه‌های متفاوت اعمال می‌شوند؛ با عدد ۱۰۰ امتحان کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "کارگری کاری را در ۶ روز و کارگر دیگری همان کار را در ۳ روز انجام می‌دهد. با هم چند روزه کار را تمام می‌کنند؟",
            options = listOf("۴٫۵ روز", "۳ روز", "۱٫۵ روز", "۲ روز"),
            correctOptionIndex = 3,
            zeroLevelSolution = "سرعت اولی ۱/۶ و دومی ۱/۳ (= ۲/۶) کار در روز است؛ با هم ۳/۶ = ۱/۲ کار در روز، پس ۲ روز.",
            shortcutTechnique = "سرعت‌ها (کار در روز) را جمع کن، نه زمان‌ها را."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "در جمله «هیچ دانش‌آموز تنبلی موفق نمی‌شود»، کدام گزاره معادل آن است؟",
            options = listOf("هر دانش‌آموز غیرتنبلی موفق می‌شود.", "بعضی دانش‌آموزان تنبل موفق می‌شوند.", "هر دانش‌آموز موفقی تنبل نیست.", "هر دانش‌آموز ناموفقی تنبل است."),
            correctOptionIndex = 2,
            zeroLevelSolution = "«هیچ تنبلی موفق نیست» با «هیچ موفقی تنبل نیست» معادل است (عکس سالبه کلیه، سالبه کلیه است). گزینه‌های غیرتنبل‌ها و ناموفق‌ها چیزی را می‌گویند که جمله اصلی نگفته است.",
            shortcutTechnique = "سالبه کلیه را می‌توان مستقیم عکس کرد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "در خانواده‌ای، «مریم خواهر علی است» و «علی پسر حسن است». حسن چه نسبتی با مریم دارد؟",
            options = listOf("پدر", "برادر", "عمو", "پدربزرگ"),
            correctOptionIndex = 0,
            zeroLevelSolution = "علی پسر حسن است و مریم خواهر (تنی) علی است؛ پس حسن پدر مریم است.",
            shortcutTechnique = "نمودار خانوادگی کوچک بکش."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "اگر همه «زیگ»ها «زاگ» باشند و هیچ «زاگ»ی «زوگ» نباشد، کدام نتیجه قطعی است؟",
            options = listOf("همه زاگ‌ها زیگ‌اند.", "بعضی زیگ‌ها زوگ‌اند.", "بعضی زوگ‌ها زاگ‌اند.", "هیچ زیگی زوگ نیست."),
            correctOptionIndex = 3,
            zeroLevelSolution = "زیگ‌ها درون زاگ‌ها هستند و زاگ‌ها هیچ اشتراکی با زوگ‌ها ندارند؛ پس زیگ‌ها هم با زوگ‌ها اشتراک ندارند. واژه‌های بی‌معنا نشان می‌دهد فقط ساختار استدلال مهم است.",
            shortcutTechnique = "واژه‌های ساختگی را با دایره (نمودار ون) نشان بده."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "در یک ردیف شش صندلی، فاطمه سمت راست زینب و سمت چپ نرگس نشسته است (هر سه کنار هم). اگر از چپ به راست بخوانیم، ترتیب این سه نفر کدام است؟",
            options = listOf("نرگس، فاطمه، زینب", "زینب، فاطمه، نرگس", "فاطمه، زینب، نرگس", "زینب، نرگس، فاطمه"),
            correctOptionIndex = 1,
            zeroLevelSolution = "فاطمه سمت راست زینب است ← زینب در چپِ فاطمه. فاطمه سمت چپ نرگس است ← نرگس در راستِ فاطمه. از چپ به راست: زینب، فاطمه، نرگس.",
            shortcutTechnique = "یک جهت ثابت (چپ به راست) انتخاب کن و همه را با آن بچین."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "«فقط کسانی که ثبت‌نام کرده‌اند می‌توانند در آزمون شرکت کنند.» کدام نتیجه درست است؟",
            options = listOf("هر کس در آزمون شرکت کرده، ثبت‌نام کرده است.", "هر کس ثبت‌نام کرده، در آزمون شرکت کرده است.", "هر کس ثبت‌نام نکرده، می‌تواند شرکت کند.", "ثبت‌نام برای شرکت کافی است."),
            correctOptionIndex = 0,
            zeroLevelSolution = "«فقط الف‌ها می‌توانند ب کنند» یعنی «ب ← الف»: شرکت‌کننده حتماً ثبت‌نام کرده است. ثبت‌نام شرط لازم است، نه کافی.",
            shortcutTechnique = "«فقط» شرط لازم را مشخص می‌کند، نه شرط کافی."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "مجموع سن پدر و پسر ۵۰ سال است و پدر ۳۰ سال از پسر بزرگ‌تر است. سن پسر چند سال است؟",
            options = listOf("۲۰", "۱۵", "۱۰", "۲۵"),
            correctOptionIndex = 2,
            zeroLevelSolution = "اگر سن پسر x باشد: x + (x + ۳۰) = ۵۰ ← ۲x = ۲۰ ← x = ۱۰.",
            shortcutTechnique = "از تفاضل و مجموع: کوچک‌تر = (مجموع − تفاضل) ÷ ۲."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "در یک کیسه ۳ مهره قرمز و ۵ مهره آبی هست. بدون نگاه کردن، دست‌کم چند مهره باید برداریم تا مطمئن شویم دو مهره هم‌رنگ داریم؟",
            options = listOf("۲", "۳", "۴", "۶"),
            correctOptionIndex = 1,
            zeroLevelSolution = "در بدترین حالت دو مهره اول ناهم‌رنگ‌اند (یکی قرمز، یکی آبی). مهره سوم حتماً با یکی از آن‌ها هم‌رنگ است (اصل لانه کبوتری).",
            shortcutTechnique = "بدترین حالت را تصور کن و یکی اضافه کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "اگر جمله «بعضی گل‌ها قرمز نیستند» درست باشد، کدام جمله قطعاً نادرست است؟",
            options = listOf("بعضی گل‌ها قرمزند.", "هیچ گلی قرمز نیست.", "بعضی چیزهای قرمز گل نیستند.", "همه گل‌ها قرمزند."),
            correctOptionIndex = 3,
            zeroLevelSolution = "«بعضی گل‌ها قرمز نیستند» نقیض «همه گل‌ها قرمزند» است؛ اگر یکی درست باشد، دیگری حتماً نادرست است. درباره بقیه گزینه‌ها نمی‌توان قضاوت قطعی کرد.",
            shortcutTechnique = "جزئیه سالبه نقیضِ کلیه موجبه است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "یک قطار ساعت ۸:۴۵ حرکت می‌کند و ۲ ساعت و ۵۰ دقیقه بعد می‌رسد. ساعت رسیدن کدام است؟",
            options = listOf("۱۰:۳۵", "۱۱:۲۵", "۱۱:۳۵", "۱۱:۵۵"),
            correctOptionIndex = 2,
            zeroLevelSolution = "۸:۴۵ + ۲ ساعت = ۱۰:۴۵؛ ۱۰:۴۵ + ۵۰ دقیقه = ۱۱:۳۵.",
            shortcutTechnique = "اول ساعت‌ها، بعد دقیقه‌ها را جمع کن و از ۶۰ عبور را حساب کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "در یک سازمان، «هر مدیر، کارشناس هم هست» و «بعضی کارشناسان مدیر نیستند». اگر سازمان ۱۰ کارشناس داشته باشد، کدام تعداد مدیر ممکن نیست؟",
            options = listOf("۱۰", "۹", "۵", "۱"),
            correctOptionIndex = 0,
            zeroLevelSolution = "مدیران زیرمجموعه کارشناسان‌اند و دست‌کم یک کارشناس مدیر نیست؛ پس تعداد مدیران حداکثر ۹ است و ۱۰ ممکن نیست.",
            shortcutTechnique = "قید «بعضی ... نیستند» یعنی دست‌کم یک نفر بیرون است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_logic_2_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: استدلال منطقی و استنتاج",
            questionText = "علی دو برابر سن خواهرش را دارد. ۵ سال پیش، علی سه برابر سن خواهرش را داشت. خواهر اکنون چند سال دارد؟",
            options = listOf("۵", "۱۵", "۲۰", "۱۰"),
            correctOptionIndex = 3,
            zeroLevelSolution = "اگر سن خواهر x باشد، علی ۲x است. ۵ سال پیش: ۲x − ۵ = ۳(x − ۵) ← ۲x − ۵ = ۳x − ۱۵ ← x = ۱۰. (علی ۲۰، خواهر ۱۰؛ پنج سال پیش ۱۵ و ۵.)",
            shortcutTechnique = "جواب را در شرط دوم جایگذاری و چک کن."
        )
        )
    )
    private fun p_housh_reading(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_reading",
        year = 1406,
        title = "هوش و استعداد معلمی — درک مطلب و استنباط از متن (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 38,
        description = "تمرین تألیفی (غیررسمی) — ۱۹ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: درک مطلب و استنباط از متن.",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 19, 38, 120, "۳۸ دقیقه برای ۱۹ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_reading_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «پژوهش‌ها نشان می‌دهد دانش‌آموزانی که پس از هر جلسه درس، چند دقیقه آموخته‌های خود را بدون نگاه به کتاب به یاد می‌آورند، یک هفته بعد مطالب بیشتری را به خاطر دارند تا دانش‌آموزانی که همان زمان را صرف دوباره‌خوانی کتاب می‌کنند.» کدام نتیجه بیشترین سازگاری را با متن دارد؟",
            options = listOf("یادآوری فعال برای ماندگاری مطالب از دوباره‌خوانی مؤثرتر است.", "دوباره‌خوانی کتاب هیچ فایده‌ای ندارد.", "دانش‌آموزان باید زمان مطالعه را دو برابر کنند.", "یادآوری فعال فقط برای درس‌های حفظی مفید است."),
            correctOptionIndex = 0,
            zeroLevelSolution = "متن دو روش را با زمان برابر مقایسه می‌کند و برتری یادآوری را نشان می‌دهد. «هیچ فایده‌ای ندارد» افراطی است و درباره نوع درس یا افزایش زمان چیزی گفته نشده است.",
            shortcutTechnique = "گزینه‌های افراطی (هیچ، همیشه، فقط) معمولاً از متن فراتر می‌روند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «پژوهش‌ها نشان می‌دهد دانش‌آموزانی که پس از هر جلسه درس، چند دقیقه آموخته‌های خود را بدون نگاه به کتاب به یاد می‌آورند، یک هفته بعد مطالب بیشتری را به خاطر دارند تا دانش‌آموزانی که همان زمان را صرف دوباره‌خوانی کتاب می‌کنند.» کدام گزاره پیش‌فرض این مقایسه است؟",
            options = listOf("هر دو گروه نمره یکسانی در آزمون داشتند.", "دوباره‌خوانی روش رایج همه دانش‌آموزان است.", "زمان صرف‌شده در دو گروه برابر بوده است.", "یادآوری فعال در یک هفته آموزش داده می‌شود."),
            correctOptionIndex = 2,
            zeroLevelSolution = "عبارت «همان زمان را صرف ... می‌کنند» نشان می‌دهد مقایسه با زمان برابر انجام شده و همین آن را منصفانه می‌کند.",
            shortcutTechnique = "پیش‌فرض یعنی چیزی که اگر نباشد، نتیجه‌گیری متن سست می‌شود."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «در مدرسه‌ای که زنگ تفریح از ۱۵ به ۲۵ دقیقه افزایش یافت، تعداد درگیری‌های دانش‌آموزان در ساعت کلاس کاهش یافت. مدیر مدرسه نتیجه گرفت که تفریح طولانی‌تر، تمرکز و آرامش دانش‌آموزان را افزایش می‌دهد.» کدام عبارت بهترین توصیف از نوع شواهد متن است؟",
            options = listOf("آزمایشی کنترل‌شده با گروه گواه.", "یک همبستگی مشاهده‌شده که ممکن است علت‌های دیگری هم داشته باشد.", "اثبات قطعی رابطه علت و معلول.", "نظر شخصی بدون هیچ مشاهده‌ای."),
            correctOptionIndex = 1,
            zeroLevelSolution = "متن یک تغییر و یک پیامد را کنار هم گذاشته است؛ گروه گواه یا کنترل عوامل دیگر ذکر نشده، پس فقط همبستگی است.",
            shortcutTechnique = "همزمانی دو تغییر، به‌تنهایی علیت را ثابت نمی‌کند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «در مدرسه‌ای که زنگ تفریح از ۱۵ به ۲۵ دقیقه افزایش یافت، تعداد درگیری‌های دانش‌آموزان در ساعت کلاس کاهش یافت. مدیر مدرسه نتیجه گرفت که تفریح طولانی‌تر، تمرکز و آرامش دانش‌آموزان را افزایش می‌دهد.» کدام واژه در متن به «نتیجه» اشاره دارد؟",
            options = listOf("«زنگ تفریح افزایش یافت»", "«تعداد درگیری‌ها کاهش یافت»", "«در مدرسه‌ای»", "«تمرکز و آرامش دانش‌آموزان را افزایش می‌دهد»"),
            correctOptionIndex = 3,
            zeroLevelSolution = "دو جمله اول گزارش مشاهده‌اند و بخش پایانی ادعایی است که مدیر از آن مشاهده‌ها نتیجه گرفته است.",
            shortcutTechnique = "دنبال کلیدواژه‌هایی مثل «نتیجه گرفت»، «پس»، «بنابراین» بگرد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «زبان مادری کودک، پلی است میان خانه و مدرسه. معلمی که واژه‌های آشنای کودک را می‌شناسد، می‌تواند مفاهیم تازه را به تجربه‌های پیشین او گره بزند و ترس او از محیط جدید را کم کند.» منظور نویسنده از «پل» چیست؟",
            options = listOf("مانعی میان کودک و یادگیری زبان رسمی", "ساختمانی که خانه را به مدرسه وصل می‌کند", "وسیله‌ای برای پیوند دادن تجربه‌های خانه با آموخته‌های مدرسه", "روشی برای جایگزین کردن زبان مادری"),
            correctOptionIndex = 2,
            zeroLevelSolution = "«پل» استعاره از ارتباط و پیوند است؛ متن می‌گوید معلم با واژه‌های آشنا مفاهیم تازه را به تجربه‌های پیشین گره می‌زند.",
            shortcutTechnique = "معنای مجازی را از جمله‌های بعدی متن بگیر."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «زبان مادری کودک، پلی است میان خانه و مدرسه. معلمی که واژه‌های آشنای کودک را می‌شناسد، می‌تواند مفاهیم تازه را به تجربه‌های پیشین او گره بزند و ترس او از محیط جدید را کم کند.» کدام توصیه با متن سازگارتر است؟",
            options = listOf("معلم پیش از آموزش مفهوم تازه، از تجربه‌ها و واژه‌های آشنای دانش‌آموز شروع کند.", "معلم استفاده از زبان مادری را در کلاس ممنوع کند.", "کودکان پیش از ورود به مدرسه فقط زبان رسمی بیاموزند.", "معلم فقط به دانش‌آموزان هم‌زبان خود درس بدهد."),
            correctOptionIndex = 0,
            zeroLevelSolution = "متن بر پیوند دادن مفاهیم تازه به تجربه‌های پیشین تأکید دارد؛ گزینه‌های دیگر یا خلاف متن‌اند یا افراطی.",
            shortcutTechnique = "توصیه‌ای را انتخاب کن که مستقیماً از استدلال متن بیرون می‌آید."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «کتابخانه شهر اعلام کرد از ماه آینده ساعت کار خود را تا ساعت ۲۲ افزایش می‌دهد؛ زیرا نظرسنجی نشان داده بود بیشتر اعضای شاغل فقط عصرها فرصت مراجعه دارند.» هدف اصلی این تصمیم چیست؟",
            options = listOf("کاهش هزینه‌های کتابخانه", "افزایش تعداد کتاب‌ها", "جذب دانش‌آموزان در ساعات صبح", "دسترسی بیشتر اعضای شاغل به کتابخانه"),
            correctOptionIndex = 3,
            zeroLevelSolution = "علت تصمیم صریحاً آمده است: اعضای شاغل فقط عصرها فرصت دارند؛ پس هدف، دسترسی آنان است.",
            shortcutTechnique = "دلیل تصمیم را بعد از «زیرا» پیدا کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «کتابخانه شهر اعلام کرد از ماه آینده ساعت کار خود را تا ساعت ۲۲ افزایش می‌دهد؛ زیرا نظرسنجی نشان داده بود بیشتر اعضای شاغل فقط عصرها فرصت مراجعه دارند.» کدام اطلاع، درستی تصمیم کتابخانه را بیشتر زیر سؤال می‌برد؟",
            options = listOf("کتابخانه‌های شهرهای دیگر تا ساعت ۲۰ باز هستند.", "بیشتر پاسخ‌دهندگان نظرسنجی بازنشسته بودند و اعضای شاغل در آن کم بودند.", "کتابدارها از کار عصر راضی‌اند.", "تعداد کتاب‌های کتابخانه ثابت مانده است."),
            correctOptionIndex = 1,
            zeroLevelSolution = "اگر نظرسنجی نماینده اعضای شاغل نباشد، پایه تصمیم (نیاز شاغلان) سست می‌شود.",
            shortcutTechnique = "به منبع داده‌ای که تصمیم بر آن بنا شده حمله کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «سعدی در گلستان می‌گوید: دو چیز طیره عقل است: دم فروبستن به وقت گفتن و گفتن به وقت خاموشی.» پیام اصلی عبارت چیست؟",
            options = listOf("سخن گفتن و سکوت باید به‌جا و متناسب با موقعیت باشد.", "سکوت همیشه بهتر از سخن گفتن است.", "عاقل همیشه باید سخن بگوید.", "سخن گفتن نشانه نادانی است."),
            correctOptionIndex = 0,
            zeroLevelSolution = "«طیره عقل» یعنی مایه سبکی و خواری عقل؛ عیب در بی‌جا بودن است: سکوت در وقت گفتن و گفتن در وقت سکوت.",
            shortcutTechnique = "به تقابل «وقت گفتن» و «وقت خاموشی» دقت کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «در یک آزمایش، دو گروه گیاه یکسان در شرایط برابر نگهداری شدند؛ تنها تفاوت این بود که گروه اول روزی ۱۲ ساعت نور می‌گرفت و گروه دوم روزی ۶ ساعت. پس از یک ماه گروه اول به‌طور میانگین بلندتر بود.» متغیری که پژوهشگر عمداً تغییر داده کدام است؟",
            options = listOf("بلندی گیاهان", "نوع گیاه", "مدت نوردهی روزانه", "مدت آزمایش"),
            correctOptionIndex = 2,
            zeroLevelSolution = "تنها تفاوت عمدی دو گروه ساعت نوردهی است (متغیر مستقل)؛ بلندی، پیامدِ اندازه‌گیری‌شده (متغیر وابسته) است.",
            shortcutTechnique = "متغیر مستقل همان چیزی است که آزمایشگر دست‌کاری می‌کند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «در یک آزمایش، دو گروه گیاه یکسان در شرایط برابر نگهداری شدند؛ تنها تفاوت این بود که گروه اول روزی ۱۲ ساعت نور می‌گرفت و گروه دوم روزی ۶ ساعت. پس از یک ماه گروه اول به‌طور میانگین بلندتر بود.» کدام نتیجه دقیق‌تر است؟",
            options = listOf("هر گیاهی با نور بیشتر همیشه بلندتر می‌شود.", "در این شرایط، نوردهی بیشتر با رشد بیشتر این گیاه همراه بوده است.", "آب برای رشد گیاه اهمیتی ندارد.", "۲۴ ساعت نور بهترین حالت برای همه گیاهان است."),
            correctOptionIndex = 1,
            zeroLevelSolution = "نتیجه باید به همان گیاه و همان شرایط محدود شود؛ تعمیم به همه گیاهان یا ۲۴ ساعت نور از داده‌ها بیرون نمی‌آید.",
            shortcutTechnique = "نتیجه‌ای را بگیر که از داده‌ها فراتر نرود."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «فرهنگ کتاب‌خوانی با اجبار شکل نمی‌گیرد. کودکی که کتاب را همراه با لحظه‌های خوش، قصه‌گویی والدین و آزادی انتخاب تجربه کند، کتاب را دوست خود می‌داند.» نویسنده با کدام روش موافق‌تر است؟",
            options = listOf("تعیین تعداد صفحه‌های اجباری روزانه", "تنبیه کودک در صورت نخواندن", "ممنوع کردن کتاب‌های داستانی", "فراهم کردن تجربه‌های خوشایند و حق انتخاب کتاب برای کودک"),
            correctOptionIndex = 3,
            zeroLevelSolution = "متن اجبار را رد می‌کند و بر لحظه‌های خوش و آزادی انتخاب تأکید دارد.",
            shortcutTechnique = "گزینه‌ای را بگیر که با کلیدواژه‌های مثبت متن هم‌خوان است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «جمعیت شهری از ۱۰ هزار نفر در سال ۱۳۹۰ به ۱۵ هزار نفر در سال ۱۴۰۰ رسید.» درصد افزایش جمعیت در این ده سال چقدر است؟",
            options = listOf("۳۳٪", "۱۵٪", "۵۰٪", "۵٪"),
            correctOptionIndex = 2,
            zeroLevelSolution = "افزایش ۵ هزار نفر نسبت به پایه ۱۰ هزار: ۵ ÷ ۱۰ = ۰٫۵ یعنی ۵۰٪.",
            shortcutTechnique = "درصد تغییر همیشه نسبت به مقدار اولیه حساب می‌شود."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «جمعیت شهری از ۱۰ هزار نفر در سال ۱۳۹۰ به ۱۵ هزار نفر در سال ۱۴۰۰ رسید.» اگر همین تعداد افزایش (نه همین درصد) در ده سال بعد تکرار شود، جمعیت ۱۴۱۰ چقدر می‌شود؟",
            options = listOf("۲۰ هزار نفر", "۲۲٫۵ هزار نفر", "۳۰ هزار نفر", "۲۵ هزار نفر"),
            correctOptionIndex = 0,
            zeroLevelSolution = "تعداد افزایش ۵ هزار نفر است؛ ۱۵ + ۵ = ۲۰ هزار. (۲۲٫۵ هزار یعنی تکرار همان درصد.)",
            shortcutTechnique = "«تعداد» را با «درصد» قاطی نکن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «معلمی که اشتباه خود را پیش شاگردان می‌پذیرد، به آنان می‌آموزد که خطا بخشی از یادگیری است و نباید از آن ترسید.» کدام مفهوم به متن نزدیک‌تر است؟",
            options = listOf("پنهان کردن ضعف برای حفظ اقتدار", "کاهش احترام دانش‌آموزان به معلم", "حذف ارزشیابی از کلاس", "الگو بودن معلم در برخورد سالم با خطا"),
            correctOptionIndex = 3,
            zeroLevelSolution = "متن رفتار معلم را درسی برای شاگردان می‌داند: پذیرش خطا آن را عادی و قابل یادگیری می‌کند. این با وظیفه «شهامت در گفتن نمی‌دانم» هم هم‌خوان است.",
            shortcutTechnique = "پیام ضمنی رفتار معلم را پیدا کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_16",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «همه داوطلبانی که در مصاحبه پذیرفته شدند، در آزمون کتبی هم نمره قبولی داشتند؛ ولی بعضی از کسانی که نمره قبولی کتبی داشتند، در مصاحبه پذیرفته نشدند.» کدام نتیجه از متن به‌دست می‌آید؟",
            options = listOf("نمره کتبی هیچ نقشی در پذیرش نداشت.", "نمره قبولی کتبی برای پذیرش لازم بود، اما کافی نبود.", "هر کس نمره قبولی کتبی داشت پذیرفته شد.", "مصاحبه آسان‌تر از آزمون کتبی بود."),
            correctOptionIndex = 1,
            zeroLevelSolution = "همه پذیرفته‌شده‌ها نمره قبولی داشتند (لازم) ولی بعضی با نمره قبولی رد شدند (ناکافی).",
            shortcutTechnique = "شرط لازم = همه موفق‌ها آن را دارند؛ شرط کافی = هر کس آن را دارد موفق است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_17",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «نمودار نشان می‌دهد که میانگین ساعت مطالعه دانش‌آموزان کلاس در فصل امتحانات ۴ ساعت و در سایر فصل‌ها ۱٫۵ ساعت در روز است.» میانگین ساعت مطالعه در فصل امتحانات چند برابر سایر فصل‌هاست؟",
            options = listOf("حدود ۲٫۷ برابر", "۲ برابر", "۴ برابر", "۲٫۵ برابر"),
            correctOptionIndex = 0,
            zeroLevelSolution = "۴ ÷ ۱٫۵ ≈ ۲٫۶۷، یعنی حدود ۲٫۷ برابر.",
            shortcutTechnique = "«چند برابر» یعنی تقسیم، نه تفریق."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_18",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «نمودار نشان می‌دهد که میانگین ساعت مطالعه دانش‌آموزان کلاس در فصل امتحانات ۴ ساعت و در سایر فصل‌ها ۱٫۵ ساعت در روز است.» کدام برداشت از این نمودار نادرست است؟",
            options = listOf("مطالعه در فصل امتحانات بیشتر است.", "میانگین در سایر فصل‌ها کمتر از ۲ ساعت است.", "هر دانش‌آموز کلاس در فصل امتحانات دقیقاً ۴ ساعت مطالعه می‌کند.", "اختلاف دو میانگین ۲٫۵ ساعت است."),
            correctOptionIndex = 2,
            zeroLevelSolution = "میانگین درباره تک‌تک افراد چیزی نمی‌گوید؛ ممکن است کسی ۲ ساعت و کسی ۶ ساعت بخواند.",
            shortcutTechnique = "میانگین را به هر فرد تعمیم نده."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_reading_19",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: درک مطلب و استنباط از متن",
            questionText = "متن: «شاگردی از استادش پرسید: چرا هر روز درس دیروز را مرور می‌کنید؟ استاد گفت: چاهی که آبش را نکشند، می‌گندد و چاهی که آبش را بکشند، آب تازه می‌جوشد.» منظور استاد چیست؟",
            options = listOf("آب چاه باید هر روز کشیده شود.", "دانشی که به کار گرفته و مرور شود، زنده و رو به افزایش می‌ماند.", "مرور درس باعث فراموشی می‌شود.", "دانش قدیمی ارزشی ندارد."),
            correctOptionIndex = 1,
            zeroLevelSolution = "تمثیل چاه برای دانش است: استفاده و مرور، دانش را تازه نگه می‌دارد و رها کردن، آن را فاسد می‌کند.",
            shortcutTechnique = "در تمثیل‌ها، مشبه (دانش) را پیدا کن."
        )
        )
    )
    private fun p_housh_argument(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_argument",
        year = 1406,
        title = "هوش و استعداد معلمی — تقویت و تضعیف استدلال و مغالطه‌ها (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 40,
        description = "تمرین تألیفی (غیررسمی) — ۲۰ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: تقویت و تضعیف استدلال و مغالطه‌ها.",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 20, 40, 120, "۴۰ دقیقه برای ۲۰ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_argument_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "استدلال: «دانش‌آموزانی که صبحانه می‌خورند نمره‌های بهتری دارند؛ پس خوردن صبحانه نمره را بالا می‌برد.» کدام گزینه این استدلال را بیشتر تضعیف می‌کند؟",
            options = listOf("خانواده‌هایی که برای صبحانه وقت می‌گذارند، معمولاً به درس فرزندانشان هم بیشتر رسیدگی می‌کنند.", "صبحانه سرشار از مواد مغذی است.", "بیشتر دانش‌آموزان صبحانه می‌خورند.", "نمره‌ها در پایان سال اعلام می‌شوند."),
            correctOptionIndex = 0,
            zeroLevelSolution = "این گزینه یک عامل سوم (رسیدگی خانواده) معرفی می‌کند که می‌تواند هم صبحانه خوردن و هم نمره بهتر را توضیح دهد؛ پس رابطه علّی ادعاشده سست می‌شود.",
            shortcutTechnique = "برای تضعیف ادعای علّی، دنبال علت مشترک یا علت جایگزین بگرد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "استدلال: «از وقتی کلاس‌های تقویتی شروع شد، نمره ریاضی کلاس بالا رفت؛ پس کلاس تقویتی مؤثر بوده است.» کدام گزینه استدلال را تقویت می‌کند؟",
            options = listOf("کلاس‌های تقویتی بعدازظهرها برگزار می‌شد.", "معلم کلاس تقویتی سابقه زیادی دارد.", "در کلاس موازی که کلاس تقویتی نداشت و شرایط مشابهی داشت، نمره‌ها تغییری نکرد.", "دانش‌آموزان کلاس تقویتی را دوست داشتند."),
            correctOptionIndex = 2,
            zeroLevelSolution = "وجود گروه مقایسه با شرایط مشابه که تغییر نکرده، احتمال اثر واقعی کلاس تقویتی را بالا می‌برد.",
            shortcutTechnique = "گروه گواه بهترین تقویت‌کننده ادعای علّی است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "استدلال: «این روش تدریس جدید است، پس از روش‌های قدیمی بهتر است.» ایراد اصلی این استدلال چیست؟",
            options = listOf("روش‌های قدیمی همیشه بهترند.", "جدید بودن به‌تنهایی دلیل بهتر بودن نیست.", "روش جدید گران‌تر است.", "استدلال هیچ ایرادی ندارد."),
            correctOptionIndex = 1,
            zeroLevelSolution = "این مغالطه «توسل به تازگی» است؛ برای برتری باید شواهد کارایی آورد، نه تاریخ پیدایش.",
            shortcutTechnique = "صفتی که ربطی به ادعا ندارد را شناسایی کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "استدلال: «همه دانش‌آموزان این مدرسه در المپیاد قبول شدند، چون مدرسه‌ای نمونه است.» کدام اطلاع بیشتر آن را تضعیف می‌کند؟",
            options = listOf("مدرسه کتابخانه بزرگی دارد.", "مدرسه در مرکز شهر است.", "معلمان مدرسه دوره‌های ضمن خدمت گذرانده‌اند.", "مدرسه فقط دانش‌آموزانی را می‌پذیرد که پیش‌تر در المپیادهای مقدماتی رتبه آورده‌اند."),
            correctOptionIndex = 3,
            zeroLevelSolution = "اگر مدرسه از ابتدا برگزیدگان را گزینش کند، موفقیت ممکن است به گزینش برگردد نه به آموزش مدرسه (سوگیری انتخاب).",
            shortcutTechnique = "پیش از نسبت دادن نتیجه به آموزش، گزینش ورودی را چک کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "مدیر: «باید تکلیف شب را حذف کنیم، چون یک دانش‌آموز گفته از تکلیف خسته است.» این استدلال چه ضعفی دارد؟",
            options = listOf("استفاده از آمار زیاد", "تکیه بر نظر کارشناسان", "تعمیم از یک نمونه به همه دانش‌آموزان", "توجه به اهداف آموزشی"),
            correctOptionIndex = 2,
            zeroLevelSolution = "نظر یک نفر نماینده همه نیست؛ این تعمیم شتاب‌زده است.",
            shortcutTechnique = "تعداد و نمایندگی نمونه را بسنج."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "استدلال: «اگر به دانش‌آموزان اجازه دهیم یک بار سؤال بپرسند، کل کلاس به هرج‌ومرج کشیده می‌شود و دیگر درسی داده نمی‌شود.» این استدلال نمونه کدام مغالطه است؟",
            options = listOf("سراشیبی لغزنده", "توسل به مرجعیت", "حمله به شخص", "مصادره به مطلوب"),
            correctOptionIndex = 0,
            zeroLevelSolution = "بی‌دلیل یک گام کوچک را به زنجیره‌ای از پیامدهای فاجعه‌بار وصل می‌کند؛ این همان سراشیبی لغزنده است.",
            shortcutTechnique = "زنجیره «اگر این، پس آن، پس فاجعه» بدون دلیل = سراشیبی لغزنده."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "«نظر او درباره روش تدریس ارزشی ندارد، چون خودش در دبیرستان شاگرد ضعیفی بود.» این استدلال کدام مغالطه است؟",
            options = listOf("تعمیم شتاب‌زده", "دوراهی کاذب", "توسل به اکثریت", "حمله به شخص"),
            correctOptionIndex = 3,
            zeroLevelSolution = "به جای بررسی خود نظر، گذشته گوینده را هدف گرفته است.",
            shortcutTechnique = "اگر به گوینده حمله شد نه به حرف، حمله به شخص است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "«یا باید همه دانش‌آموزان را تنبیه کنیم یا کلاس از دست می‌رود.» ایراد این جمله چیست؟",
            options = listOf("هیچ ایرادی ندارد.", "دوراهی کاذب؛ راه‌های دیگری مانند گفت‌وگو و قانون‌گذاری مشترک هم هست.", "حمله به شخص است.", "تکیه بر آمار نادرست است."),
            correctOptionIndex = 1,
            zeroLevelSolution = "فقط دو گزینه را مطرح کرده در حالی که گزینه‌های میانی و دیگری وجود دارد.",
            shortcutTechnique = "«یا این یا آن» را با جست‌وجوی گزینه سوم بسنج."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "استدلال: «این کتاب کمک‌آموزشی پرفروش‌ترین کتاب سال است، پس بهترین کتاب برای کنکور است.» کدام گزینه ضعف آن را نشان می‌دهد؟",
            options = listOf("پرفروش بودن ممکن است نتیجه تبلیغات باشد و لزوماً کیفیت آموزشی را نشان نمی‌دهد.", "کتاب جلد زیبایی دارد.", "نویسنده کتاب مشهور است.", "کتاب در همه شهرها پیدا می‌شود."),
            correctOptionIndex = 0,
            zeroLevelSolution = "استدلال بر محبوبیت (توسل به اکثریت) تکیه دارد؛ محبوبیت معیار مستقیم کیفیت نیست.",
            shortcutTechnique = "معیار ادعا (بهترین) را با معیار دلیل (پرفروش) مقایسه کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "پژوهشگری می‌گوید: «دانش‌آموزانی که بیشتر بازی رایانه‌ای می‌کنند، پرخاشگرترند؛ پس بازی رایانه‌ای پرخاشگری می‌آورد.» کدام گزینه بیشتر استدلال را تضعیف می‌کند؟",
            options = listOf("بازی‌های رایانه‌ای گران‌اند.", "بازی‌ها گرافیک زیبایی دارند.", "کودکانی که از قبل پرخاشگرترند، بیشتر به سراغ بازی‌های رایانه‌ای می‌روند.", "بیشتر بازیکنان نوجوان‌اند."),
            correctOptionIndex = 2,
            zeroLevelSolution = "این گزینه جهت علیت را برعکس می‌کند: شاید پرخاشگری علت بازی باشد، نه نتیجه آن.",
            shortcutTechnique = "علیت معکوس یکی از راه‌های اصلی تضعیف است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "ادعا: «ورزش منظم استرس امتحان را کم می‌کند.» کدام یافته بیشترین تقویت را دارد؟",
            options = listOf("بیشتر ورزشکاران ادعا می‌کنند آرام‌اند.", "در آزمایشی تصادفی، گروهی که شش هفته ورزش کردند، استرس کمتری از گروه بدون ورزش گزارش کردند.", "ورزش برای قلب مفید است.", "یک دانش‌آموز پس از ورزش احساس بهتری داشت."),
            correctOptionIndex = 1,
            zeroLevelSolution = "آزمایش تصادفی با گروه گواه قوی‌ترین شاهد برای ادعای علّی است؛ گزینه‌های دیگر یا بی‌ربط‌اند یا یک نمونه.",
            shortcutTechnique = "قوت شواهد: آزمایش کنترل‌شده > همبستگی > نظر شخصی > یک نمونه."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "«بیشتر معلمان موفق صبح زود بیدار می‌شوند؛ پس اگر من هم صبح زود بیدار شوم، معلم موفقی می‌شوم.» ایراد این استدلال چیست؟",
            options = listOf("معلمان موفق دیر بیدار می‌شوند.", "بیدار شدن صبح زود مضر است.", "استدلال کاملاً درست است.", "ویژگی همراه موفقیت لزوماً علت موفقیت نیست."),
            correctOptionIndex = 3,
            zeroLevelSolution = "همراهی یک عادت با موفقیت، رابطه علّی را ثابت نمی‌کند و شرط کافی هم نیست.",
            shortcutTechnique = "«همراه بودن» ≠ «علت بودن»."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "ادعا: «کتابخانه کلاسی باعث افزایش مطالعه آزاد می‌شود.» کدام گزینه این ادعا را تقویت می‌کند؟",
            options = listOf("کتابخانه کلاسی هزینه کمی دارد.", "دانش‌آموزان کتاب‌های رنگی را دوست دارند.", "پس از راه‌اندازی کتابخانه کلاسی، امانت کتاب در همان کلاس سه برابر شد، در حالی که در کلاس‌های مشابه تغییری نکرد.", "مدرسه کتابخانه مرکزی هم دارد."),
            correctOptionIndex = 2,
            zeroLevelSolution = "تغییر چشمگیر در کلاس دارای کتابخانه و ثبات در کلاس‌های مقایسه، شاهد مستقیم بر ادعاست.",
            shortcutTechnique = "شاهدی را انتخاب کن که هم تغییر را نشان دهد و هم مقایسه داشته باشد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "«چون دانشمندان مشهور گفته‌اند این روش مطالعه بهترین است، پس قطعاً برای همه بهترین است.» کدام نقد درست‌تر است؟",
            options = listOf("نظر متخصص ارزشمند است، اما ادعای «برای همه» باید با شواهد پژوهشی پشتیبانی شود.", "نظر دانشمندان هیچ ارزشی ندارد.", "استدلال کاملاً معتبر است.", "روش مطالعه ربطی به یادگیری ندارد."),
            correctOptionIndex = 0,
            zeroLevelSolution = "توسل به مرجعیت در حوزه تخصص قابل اعتناست ولی قطعیت و تعمیم به همه را تضمین نمی‌کند.",
            shortcutTechnique = "میان «نظر معتبر» و «اثبات قطعی» فرق بگذار."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "استدلال: «امسال قبولی‌های فرهنگیان این شهر کم بود، پس آموزش مدارس این شهر ضعیف است.» کدام اطلاع بیشترین تضعیف را دارد؟",
            options = listOf("مدارس شهر رنگ‌آمیزی شدند.", "برخی دانش‌آموزان رشته انسانی دارند.", "آزمون در تابستان برگزار شد.", "امسال ظرفیت پذیرش فرهنگیان در این استان نسبت به سال قبل نصف شد."),
            correctOptionIndex = 3,
            zeroLevelSolution = "کاهش ظرفیت، تبیین جایگزینی برای کاهش قبولی است که ربطی به کیفیت آموزش ندارد.",
            shortcutTechnique = "علت جایگزین را جست‌وجو کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_16",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "ادعا: «استفاده از تلفن همراه هنگام مطالعه، یادگیری را کاهش می‌دهد.» کدام فرض پنهان در این ادعا لازم است؟",
            options = listOf("همه دانش‌آموزان تلفن همراه دارند.", "توجه دانش‌آموز میان تلفن و مطالعه تقسیم می‌شود و همین کیفیت پردازش را کم می‌کند.", "تلفن همراه گران است.", "مطالعه فقط در کتابخانه انجام می‌شود."),
            correctOptionIndex = 1,
            zeroLevelSolution = "سازوکار پیشنهادی ادعا، تقسیم توجه است؛ اگر این فرض برقرار نباشد، ادعا پایه‌اش را از دست می‌دهد.",
            shortcutTechnique = "فرض پنهان پیوندی است که دلیل را به ادعا وصل می‌کند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_17",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "«در کلاس آقای احمدی همه ساکت‌اند؛ پس دانش‌آموزان او بیشترین یادگیری را دارند.» این استدلال چه پیش‌فرض نادرستی دارد؟",
            options = listOf("سکوت کلاس معادل یادگیری عمیق است.", "کلاس پرسروصدا همیشه بهتر است.", "آقای احمدی معلم ریاضی است.", "یادگیری قابل اندازه‌گیری نیست."),
            correctOptionIndex = 0,
            zeroLevelSolution = "سکوت ممکن است از ترس یا بی‌علاقگی باشد؛ یادگیری را باید جداگانه سنجید.",
            shortcutTechnique = "شاخص ظاهری را با هدف واقعی یکی نگیر."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_18",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "کدام گزینه، نمونه «استدلال دوری (مصادره به مطلوب)» است؟",
            options = listOf("«همه انسان‌ها فانی‌اند؛ سقراط انسان است؛ پس فانی است.»", "«اگر باران ببارد، زمین خیس می‌شود.»", "«این کتاب راست می‌گوید، چون در خود کتاب نوشته است که همه مطالبش درست است.»", "«بیشتر دانش‌آموزان این کلاس ورزشکارند.»"),
            correctOptionIndex = 2,
            zeroLevelSolution = "درستی کتاب را با ادعای خود کتاب ثابت کرده است؛ نتیجه در مقدمه پنهان است.",
            shortcutTechnique = "اگر دلیل همان ادعا با واژه‌های دیگر باشد، مصادره به مطلوب است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_19",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "مدیری می‌گوید: «طرح مطالعه گروهی در کلاس ما موفق بود، پس در همه مدارس کشور موفق می‌شود.» برای ارزیابی این ادعا، کدام پرسش مهم‌تر است؟",
            options = listOf("آیا طرح نام جذابی دارد؟", "آیا ویژگی‌های کلاس ما (تعداد، سطح، امکانات) با مدارس دیگر قابل مقایسه است؟", "آیا مدیر این طرح را دوست دارد؟", "آیا طرح در پاییز اجرا شد؟"),
            correctOptionIndex = 1,
            zeroLevelSolution = "تعمیم نتیجه یک نمونه به جامعه بزرگ، به شباهت نمونه با جامعه بستگی دارد.",
            shortcutTechnique = "پرسش تعمیم‌پذیری را مطرح کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_argument_20",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: تقویت و تضعیف استدلال و مغالطه‌ها",
            questionText = "«اگر دانش‌آموزی نمره خوبی نگرفت، حتماً درس نخوانده است.» کدام گزینه این ادعا را رد می‌کند؟",
            options = listOf("دانش‌آموزی درس نخواند و نمره پایین گرفت.", "دانش‌آموزی درس خواند و نمره بالا گرفت.", "امتحان در صبح برگزار شد.", "دانش‌آموزی که به‌خوبی درس خوانده بود، به علت بیماری روز امتحان نمره پایینی گرفت."),
            correctOptionIndex = 3,
            zeroLevelSolution = "برای رد «اگر نمره پایین ← درس نخوانده»، کافی است نمونه‌ای بیاوریم که نمره پایین داشته ولی درس خوانده باشد.",
            shortcutTechnique = "مثال نقض: شرط برقرار، نتیجه برقرار نیست."
        )
        )
    )
    private fun p_housh_situational(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_situational",
        year = 1406,
        title = "هوش و استعداد معلمی — موقعیت‌سنجی کلاس درس (قضاوت موقعیتی) (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 40,
        description = "تمرین تألیفی (غیررسمی) — ۲۰ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی).",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 20, 40, 120, "۴۰ دقیقه برای ۲۰ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_situational_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "در میانه تدریس، دانش‌آموزی سؤالی می‌پرسد که پاسخ آن را نمی‌دانید. بهترین واکنش کدام است؟",
            options = listOf("صادقانه بگویید نمی‌دانید، قول بررسی بدهید و جلسه بعد پاسخ دقیق را بیاورید.", "پاسخی حدسی با اطمینان بدهید تا اقتدارتان حفظ شود.", "سؤال را بی‌ربط بدانید و از آن بگذرید.", "از دانش‌آموز بخواهید دیگر چنین سؤال‌هایی نپرسد."),
            correctOptionIndex = 0,
            zeroLevelSolution = "صداقت علمی و پیگیری، هم اعتماد را حفظ می‌کند و هم الگوی یادگیری است؛ این همان «شهامت در گفتن نمی‌دانم» در مهارت معلمی است.",
            shortcutTechnique = "در موقعیت‌سنجی، گزینه‌ای را بگیر که هم اخلاقی است و هم یادگیری را پیش می‌برد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "دانش‌آموزی چند جلسه است تکالیفش را انجام نمی‌دهد و ساکت و گوشه‌گیر شده است. اولین اقدام مناسب چیست؟",
            options = listOf("جلوی کلاس او را سرزنش کنید.", "بلافاصله نمره منفی بدهید و پیگیری نکنید.", "در فرصتی خصوصی و با آرامش با او گفت‌وگو کنید تا علت را بفهمید.", "او را به دفتر مدیر بفرستید بدون گفت‌وگو."),
            correctOptionIndex = 2,
            zeroLevelSolution = "تغییر ناگهانی رفتار می‌تواند علت عاطفی یا خانوادگی داشته باشد؛ گفت‌وگوی خصوصی (ارتباط چهره‌به‌چهره) گام نخست است.",
            shortcutTechnique = "پیش از قضاوت و تنبیه، علت را کشف کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "دو دانش‌آموز در کلاس با هم درگیر لفظی شده‌اند. مناسب‌ترین اقدام چیست؟",
            options = listOf("هر دو را جلوی کلاس به شدت تنبیه کنید.", "با آرامش درگیری را متوقف کنید، کلاس را ادامه دهید و بعد از کلاس جداگانه با هر دو گفت‌وگو کنید.", "به درگیری بی‌توجهی کنید تا خودشان حل کنند.", "از بقیه دانش‌آموزان بخواهید داوری کنند."),
            correctOptionIndex = 1,
            zeroLevelSolution = "مدیریت آرام لحظه، حفظ جریان کلاس و رسیدگی خصوصی، هم کرامت دانش‌آموزان را حفظ می‌کند و هم ریشه مشکل را بررسی می‌کند.",
            shortcutTechnique = "اقدام فوری آرام + رسیدگی خصوصی بعدی."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "یکی از دانش‌آموزان پاسخی کاملاً اشتباه می‌دهد و همکلاسی‌ها به او می‌خندند. بهترین واکنش معلم چیست؟",
            options = listOf("خودتان هم بخندید تا فضای کلاس شاد شود.", "بگویید چنین پاسخی از او انتظار می‌رفت.", "بدون توجه، سراغ دانش‌آموز دیگری بروید.", "خنده را با احترام متوقف کنید، از تلاش او قدردانی کنید و بخش درست یا مسیر فکری او را برای اصلاح به کار بگیرید."),
            correctOptionIndex = 3,
            zeroLevelSolution = "حفظ کرامت دانش‌آموز و عادی‌سازی خطا، انگیزه مشارکت را حفظ می‌کند.",
            shortcutTechnique = "گزینه‌ای که عزت نفس و یادگیری را با هم حفظ کند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "در یک کلاس، سطح دانش‌آموزان بسیار متفاوت است. کدام راهبرد مناسب‌تر است؟",
            options = listOf("فقط به دانش‌آموزان قوی توجه کنید.", "درس را فقط برای ضعیف‌ترین سطح ارائه کنید.", "فعالیت‌های چندسطحی و گروه‌بندی منعطف طراحی کنید تا هر دانش‌آموز چالش متناسب با خود داشته باشد.", "دانش‌آموزان ضعیف را به کلاس دیگر بفرستید."),
            correctOptionIndex = 2,
            zeroLevelSolution = "آموزش تفاوت‌محور، هم دانش‌آموز ضعیف را عقب نمی‌گذارد و هم دانش‌آموز قوی را خسته نمی‌کند.",
            shortcutTechnique = "عدالت آموزشی یعنی فرصت متناسب، نه رفتار یکسان."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "ولیِ دانش‌آموزی با عصبانیت به مدرسه آمده و به نمره فرزندش اعتراض دارد. شما چه می‌کنید؟",
            options = listOf("با آرامش گوش می‌دهید، معیارهای ارزشیابی و شواهد کار دانش‌آموز را نشان می‌دهید و برای بهبود، برنامه مشترک پیشنهاد می‌کنید.", "با همان لحن پاسخ می‌دهید.", "بدون بررسی، نمره را تغییر می‌دهید تا ماجرا تمام شود.", "از گفت‌وگو خودداری می‌کنید."),
            correctOptionIndex = 0,
            zeroLevelSolution = "شنیدن فعال، شفافیت معیارها و همکاری با خانواده، هم عادلانه است و هم به نفع دانش‌آموز.",
            shortcutTechnique = "شفافیت + آرامش + راه‌حل مشترک."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "دانش‌آموزی هنگام امتحان در حال تقلب دیده می‌شود. اقدام مناسب کدام است؟",
            options = listOf("جلوی همه با صدای بلند او را رسوا کنید.", "وانمود کنید ندیده‌اید.", "به همه دانش‌آموزان نمره صفر بدهید.", "بی‌سروصدا برگه یا وسیله را بگیرید، طبق آیین‌نامه رفتار کنید و بعداً به‌طور خصوصی درباره علت و پیامد آن گفت‌وگو کنید."),
            correctOptionIndex = 3,
            zeroLevelSolution = "اجرای قانون بدون تحقیر و همراه با گفت‌وگوی تربیتی، هم عدالت را حفظ می‌کند هم فرصت اصلاح می‌دهد.",
            shortcutTechnique = "قاطعیت در قانون + حفظ کرامت."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "دانش‌آموزی با استعداد بالا در کلاس حوصله‌اش سر می‌رود و دیگران را سرگرم می‌کند. چه می‌کنید؟",
            options = listOf("او را از کلاس بیرون می‌کنید.", "برای او تکالیف چالشی‌تر یا نقش کمک‌آموزگار تعریف می‌کنید تا انرژی‌اش جهت درست بگیرد.", "نمره انضباطش را کم می‌کنید و کاری دیگر نمی‌کنید.", "از او می‌خواهید فقط ساکت بنشیند."),
            correctOptionIndex = 1,
            zeroLevelSolution = "ریشه رفتار، کمبود چالش است؛ پاسخ مناسب، غنی‌سازی و مسئولیت‌دهی است (کشف استعداد، مانند نقش «مهندس کاشف» در مهارت معلمی).",
            shortcutTechnique = "به نیاز پشت رفتار پاسخ بده."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "در روز اول سال تحصیلی، برای ایجاد نظم کلاس کدام اقدام مؤثرتر است؟",
            options = listOf("قوانین کلاس را با مشارکت دانش‌آموزان و به شکل روشن و کوتاه تدوین و ثبت کنید.", "فهرستی طولانی از تنبیه‌ها را بخوانید.", "هیچ قانونی تعیین نکنید تا خودجوش شکل بگیرد.", "فقط به قوانین مدرسه بسنده کنید و توضیحی ندهید."),
            correctOptionIndex = 0,
            zeroLevelSolution = "مشارکت در قانون‌گذاری، پذیرش و تعهد دانش‌آموزان را بالا می‌برد و انتظارات را شفاف می‌کند.",
            shortcutTechnique = "مشارکت + شفافیت = پایبندی."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "دانش‌آموزی از خانواده‌ای کم‌درآمد نمی‌تواند وسایل آزمایش را تهیه کند. بهترین اقدام چیست؟",
            options = listOf("او را از آزمایش معاف و بی‌نمره می‌کنید.", "جلوی کلاس از بقیه می‌خواهید برایش پول جمع کنند.", "بی‌آنکه او در جمع شرمنده شود، وسایل را از امکانات مدرسه یا به‌صورت گروهی فراهم می‌کنید.", "به او می‌گویید مشکل خودش است."),
            correctOptionIndex = 2,
            zeroLevelSolution = "حمایت از محرومان همراه با حفظ آبرو؛ این با صفت «حامی محرومان» در مهارت معلمی هماهنگ است.",
            shortcutTechnique = "کمک کن، ولی پنهانی و محترمانه."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "کلاس شما بعد از زنگ ورزش بسیار پرانرژی و ناآرام است. کدام اقدام مناسب‌تر است؟",
            options = listOf("بلافاصله امتحان کتبی سخت بگیرید.", "با یک فعالیت کوتاه آرام‌سازی یا مرور تعاملی شروع کنید و سپس به درس اصلی بروید.", "با فریاد کلاس را ساکت کنید.", "کلاس را تعطیل کنید."),
            correctOptionIndex = 1,
            zeroLevelSolution = "گذار تدریجی از فعالیت بدنی به ذهنی، تمرکز را بازمی‌گرداند بی‌آنکه فضای منفی بسازد.",
            shortcutTechnique = "فعالیت گذار پیش از درس اصلی."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "همکاری از روش تدریس شما در جمع معلمان انتقاد می‌کند. بهترین واکنش کدام است؟",
            options = listOf("متقابلاً از روش او انتقاد می‌کنید.", "از جلسه بیرون می‌روید.", "به مدیر شکایت می‌کنید.", "با آرامش گوش می‌دهید، از او جزئیات و پیشنهاد می‌خواهید و آنچه درست است را به کار می‌گیرید."),
            correctOptionIndex = 3,
            zeroLevelSolution = "انتقادپذیری و احترام به همکاران از وظایف معلم است و به بهبود حرفه‌ای می‌انجامد.",
            shortcutTechnique = "انتقاد را فرصت بهبود ببین."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "دانش‌آموزی به شما اعتماد کرده و گفته در خانه مورد آزار جسمی قرار می‌گیرد. اقدام درست چیست؟",
            options = listOf("قول می‌دهید به هیچ‌کس نگویید و کاری نمی‌کنید.", "خودتان با والدین تماس می‌گیرید و آنان را تهدید می‌کنید.", "با آرامش به او اطمینان می‌دهید، و طبق ضوابط فوراً مشاور و مدیر مدرسه را برای پیگیری حمایتی مطلع می‌کنید.", "موضوع را در کلاس مطرح می‌کنید."),
            correctOptionIndex = 2,
            zeroLevelSolution = "امنیت کودک مقدم است؛ پیگیری از مسیر رسمی و تخصصی (مشاور، مدیر) لازم است و راز داری مطلق در این موارد درست نیست.",
            shortcutTechnique = "در موارد ایمنی کودک، مسیر رسمی حمایتی را فعال کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "پس از تدریس، می‌خواهید بدانید دانش‌آموزان مطلب را فهمیده‌اند یا نه. کدام روش بهتر است؟",
            options = listOf("چند سؤال کوتاه مفهومی یا کارت خروج از کلاس می‌گیرید و نتیجه را برای جلسه بعد تحلیل می‌کنید.", "می‌پرسید «همه فهمیدید؟» و ادامه می‌دهید.", "فقط به چهره دانش‌آموزان نگاه می‌کنید.", "تا امتحان پایان ترم صبر می‌کنید."),
            correctOptionIndex = 0,
            zeroLevelSolution = "ارزشیابی تکوینی سریع، شواهد واقعی یادگیری می‌دهد؛ این با وظیفه «سنجش مقدار تأثیر آموزش‌ها» هم‌خوان است.",
            shortcutTechnique = "شاهد عینی بگیر، نه احساس کلی."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "یکی از دانش‌آموزان لکنت زبان دارد و از خواندن بلند می‌ترسد. چه می‌کنید؟",
            options = listOf("او را مجبور می‌کنید هر جلسه جلوی کلاس بخواند.", "او را برای همیشه از خواندن معاف می‌کنید.", "از دیگران می‌خواهید صبر نکنند و جمله‌اش را تمام کنند.", "بدون اجبار در جمع، فرصت‌های امن و تدریجی (مثلاً خواندن گروهی یا خصوصی) فراهم می‌کنید و تلاشش را تشویق می‌کنید."),
            correctOptionIndex = 3,
            zeroLevelSolution = "مواجهه تدریجی در فضای امن، اعتماد به نفس می‌سازد بی‌آنکه او را منزوی یا تحقیر کند.",
            shortcutTechnique = "پله‌پله و در فضای امن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_16",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "در جلسه اولیا، والدینی می‌خواهند فرزندشان فقط برای کنکور درس بخواند و فعالیت‌های پرورشی را حذف کند. پاسخ مناسب کدام است؟",
            options = listOf("بی‌درنگ با درخواست آنان موافقت می‌کنید.", "اهمیت رشد همه‌جانبه را با دلیل توضیح می‌دهید و برنامه‌ای متعادل پیشنهاد می‌کنید.", "می‌گویید نظرشان بی‌ارزش است.", "به آنان می‌گویید فرزندشان را به مدرسه دیگری ببرند."),
            correctOptionIndex = 1,
            zeroLevelSolution = "توجه به «رشد جامع» از وظایف معلم است؛ گفت‌وگوی مستدل و پیشنهاد تعادل، همراهی خانواده را جلب می‌کند.",
            shortcutTechnique = "توضیح مستدل + راه میانه."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_17",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "دانش‌آموزی در کلاس سؤالی اعتقادی و شبهه‌آمیز مطرح می‌کند. بهترین رفتار معلم چیست؟",
            options = listOf("سؤال را محترمانه می‌پذیرید، با منطق و منابع معتبر پاسخ می‌دهید یا زمان مناسبی برای گفت‌وگوی کامل تعیین می‌کنید.", "او را به بی‌ادبی متهم می‌کنید.", "می‌گویید چنین سؤال‌هایی ممنوع است.", "سؤال را مسخره می‌کنید."),
            correctOptionIndex = 0,
            zeroLevelSolution = "«پاسخ به شبهات» از وظایف معلم است؛ برخورد محترمانه و مستدل، اعتماد و اندیشیدن را تقویت می‌کند.",
            shortcutTechnique = "احترام به پرسش + پاسخ مستدل."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_18",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "وقت کلاس رو به پایان است و بخشی از درس باقی مانده. کدام تصمیم بهتر است؟",
            options = listOf("با سرعت زیاد همه را می‌گویید حتی اگر کسی نفهمد.", "بخش باقی‌مانده را حذف می‌کنید.", "جمع‌بندی کوتاه از نکات اصلی ارائه می‌دهید و بخش باقی‌مانده را با برنامه روشن به جلسه بعد منتقل می‌کنید.", "زنگ تفریح دانش‌آموزان را کامل می‌گیرید."),
            correctOptionIndex = 2,
            zeroLevelSolution = "کیفیت یادگیری بر حجم مطلب مقدم است؛ جمع‌بندی و برنامه‌ریزی، پیوستگی را حفظ می‌کند.",
            shortcutTechnique = "عمق را فدای سرعت نکن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_19",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "دانش‌آموزی تازه از شهر دیگری با گویش متفاوت به کلاس آمده و همکلاسی‌ها لهجه‌اش را مسخره می‌کنند. چه می‌کنید؟",
            options = listOf("از او می‌خواهید لهجه‌اش را کنار بگذارد.", "با کلاس درباره احترام به تنوع فرهنگی گفت‌وگو می‌کنید و فرصتی می‌دهید او از فرهنگ و گویش خود بگوید.", "به موضوع توجه نمی‌کنید.", "او را به ردیف آخر می‌فرستید."),
            correctOptionIndex = 1,
            zeroLevelSolution = "«آشنایی با فرهنگ و گویش مخاطبان» و حفظ کرامت، فرصت یادگیری بین‌فرهنگی می‌سازد.",
            shortcutTechnique = "تفاوت را به فرصت تبدیل کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_situational_20",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: موقعیت‌سنجی کلاس درس (قضاوت موقعیتی)",
            questionText = "در آزمون کلاسی، بیشتر دانش‌آموزان به یک سؤال پاسخ اشتباه داده‌اند. نخستین تحلیل درست چیست؟",
            options = listOf("نتیجه می‌گیرید دانش‌آموزان درس نخوانده‌اند.", "سؤال را بدون بررسی از نمره‌دهی حذف می‌کنید.", "برای کل کلاس تنبیه در نظر می‌گیرید.", "بررسی می‌کنید که آیا ابهام سؤال یا شیوه تدریس آن مبحث مشکل داشته است."),
            correctOptionIndex = 3,
            zeroLevelSolution = "خطای جمعی معمولاً به طراحی سؤال یا آموزش برمی‌گردد؛ خودآزمایی معلم گام اول است.",
            shortcutTechnique = "خطای همگانی = بازبینی آموزش و سنجش."
        )
        )
    )
    private fun p_housh_figural(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_figural",
        year = 1406,
        title = "هوش و استعداد معلمی — الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن) (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 28,
        description = "تمرین تألیفی (غیررسمی) — ۱۴ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن).",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 14, 28, 120, "۲۸ دقیقه برای ۱۴ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_figural_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "در الگوی زیر، در هر مرحله یک ضلع به شکل اضافه می‌شود: مثلث (۳ ضلع)، مربع (۴ ضلع)، پنج‌ضلعی، ... . شکل ششم چند ضلع دارد؟",
            options = listOf("۸", "۶", "۷", "۹"),
            correctOptionIndex = 0,
            zeroLevelSolution = "شکل اول ۳ ضلع دارد و هر مرحله یکی اضافه می‌شود؛ شکل n‌ام n + ۲ ضلع دارد، پس شکل ششم ۸ ضلع.",
            shortcutTechnique = "رابطه شماره شکل و تعداد ضلع را بنویس."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "یک پیکان ابتدا به سمت بالا است و در هر مرحله ۹۰ درجه در جهت حرکت عقربه‌های ساعت می‌چرخد. پس از ۷ مرحله، پیکان به کدام سمت است؟",
            options = listOf("بالا", "راست", "چپ", "پایین"),
            correctOptionIndex = 2,
            zeroLevelSolution = "هر ۴ مرحله یک دور کامل است. ۷ = ۴ + ۳، پس ۳ چرخش ۹۰ درجه‌ای ساعت‌گرد از بالا: راست، پایین، چپ.",
            shortcutTechnique = "چرخش‌ها را به پیمانه ۴ حساب کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "در یک جدول ۳×۳، هر سطر شامل یک دایره، یک مربع و یک مثلث است و هر شکل در هر ستون فقط یک بار می‌آید. سطر اول: دایره، مربع، مثلث. سطر دوم: مربع، مثلث، دایره. سطر سوم کدام است؟",
            options = listOf("دایره، مربع، مثلث", "مثلث، دایره، مربع", "مربع، دایره، مثلث", "مثلث، مربع، دایره"),
            correctOptionIndex = 1,
            zeroLevelSolution = "در ستون اول دایره و مربع آمده‌اند، پس مثلث؛ ستون دوم مربع و مثلث آمده‌اند، پس دایره؛ ستون سوم مثلث و دایره آمده‌اند، پس مربع.",
            shortcutTechnique = "مثل سودوکو: هر ستون را جداگانه کامل کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "مکعبی را که همه وجه‌هایش رنگ شده، به ۲۷ مکعب کوچک مساوی (۳×۳×۳) برش می‌دهیم. چند مکعب کوچک دقیقاً دو وجه رنگی دارند؟",
            options = listOf("۸", "۶", "۱", "۱۲"),
            correctOptionIndex = 3,
            zeroLevelSolution = "مکعب‌های دارای دو وجه رنگی روی یال‌ها (نه گوشه‌ها) هستند؛ مکعب ۱۲ یال دارد و روی هر یال ۱ مکعب میانی هست: ۱۲.",
            shortcutTechnique = "گوشه‌ها ۳ وجه (۸ تا)، یال‌ها ۲ وجه (۱۲ تا)، مرکز وجه‌ها ۱ وجه (۶ تا)، مرکز ۰ وجه (۱ تا)."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "در همان مکعب ۳×۳×۳ رنگ‌شده، چند مکعب کوچک هیچ وجه رنگی ندارند؟",
            options = listOf("۰", "۶", "۱", "۸"),
            correctOptionIndex = 2,
            zeroLevelSolution = "فقط مکعب مرکزی کاملاً درون است و هیچ وجهش بیرون نیست.",
            shortcutTechnique = "مکعب‌های بی‌رنگ = (n − ۲)³ = ۱³ = ۱."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "چند مثلث در شکل زیر هست؟ «یک مثلث بزرگ که از رأس بالایش یک پاره‌خط به وسط ضلع پایین کشیده شده است.»",
            options = listOf("۳", "۲", "۴", "۱"),
            correctOptionIndex = 0,
            zeroLevelSolution = "دو مثلث کوچک (چپ و راست پاره‌خط) و خود مثلث بزرگ: روی‌هم ۳.",
            shortcutTechnique = "مثلث‌های تکی را بشمار، بعد ترکیب‌ها را."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "در الگوی «□ ■ □ □ ■ □ □ □ ■ ...» (هر بار یک مربع سفید بیشتر پیش از مربع سیاه)، پانزدهمین شکل چیست؟",
            options = listOf("مربع سیاه", "دایره", "مثلث", "مربع سفید"),
            correctOptionIndex = 3,
            zeroLevelSolution = "مربع‌های سیاه در جایگاه‌های ۲، ۵، ۹، ۱۴، ۲۰ هستند (فاصله‌ها ۳، ۴، ۵، ۶). جایگاه ۱۵ پس از ۱۴ است، پس سفید.",
            shortcutTechnique = "جایگاه‌های عنصر خاص را فهرست کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "مربعی را یک بار از وسط به‌صورت افقی و یک بار به‌صورت عمودی تا می‌کنیم و سپس در گوشه‌ای که مرکز کاغذ است یک سوراخ می‌زنیم. بعد از باز کردن، چند سوراخ دیده می‌شود و کجا؟",
            options = listOf("۴ سوراخ در چهار گوشه", "۱ سوراخ در مرکز کاغذ", "۲ سوراخ در وسط دو ضلع", "۴ سوراخ نزدیک مرکز"),
            correctOptionIndex = 1,
            zeroLevelSolution = "گوشه‌ای که همه تاها در آن جمع شده‌اند همان نقطه مرکز کاغذ است؛ سوراخ در دقیقاً همان نقطه، پس از باز شدن فقط یک سوراخ در مرکز می‌دهد.",
            shortcutTechnique = "تاها را برعکس باز کن و سوراخ را قرینه کن؛ نقطه روی محور تا قرینه تازه نمی‌سازد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "ساعت دیواری ۳:۰۰ را نشان می‌دهد. زاویه بین دو عقربه چند درجه است؟",
            options = listOf("۹۰", "۶۰", "۱۲۰", "۴۵"),
            correctOptionIndex = 0,
            zeroLevelSolution = "هر ساعت روی صفحه ۳۰ درجه است؛ از ۱۲ تا ۳ سه فاصله یعنی ۹۰ درجه.",
            shortcutTechnique = "زاویه = ۳۰ × فاصله ساعت‌ها (در ساعت‌های کامل)."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "در یک دنباله شکلی، تعداد نقطه‌ها در شکل‌ها ۱، ۴، ۹، ۱۶ است (مربع‌های نقطه‌ای). شکل پنجم چند نقطه دارد؟",
            options = listOf("۲۰", "۲۴", "۲۵", "۳۶"),
            correctOptionIndex = 2,
            zeroLevelSolution = "شکل n‌ام یک مربع n×n از نقطه‌هاست؛ شکل پنجم ۵ × ۵ = ۲۵.",
            shortcutTechnique = "اعداد ۱، ۴، ۹، ۱۶ را با مربع‌ها بسنج."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "کدام شکل با بقیه هم‌گروه نیست؟",
            options = listOf("مربع", "دایره", "مثلث", "شش‌ضلعی"),
            correctOptionIndex = 1,
            zeroLevelSolution = "مربع، مثلث و شش‌ضلعی چندضلعی‌اند (ضلع‌های راست دارند)؛ دایره ضلع راست ندارد.",
            shortcutTechnique = "ویژگی ضلع و زاویه را بررسی کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "یک تاس معمولی را در نظر بگیرید که جمع اعداد روبه‌روی هم همیشه ۷ است. اگر وجه بالایی ۲ باشد، وجه پایینی کدام است؟",
            options = listOf("۲", "۴", "۶", "۵"),
            correctOptionIndex = 3,
            zeroLevelSolution = "وجه‌های روبه‌رو مجموع ۷ دارند: ۷ − ۲ = ۵.",
            shortcutTechnique = "قاعده ۷ تاس را حفظ کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "پیکانی رو به راست است. ابتدا ۱۸۰ درجه می‌چرخد، سپس نسبت به یک آینه افقی (خط افقی) قرینه می‌شود. اکنون پیکان به کدام سمت است؟",
            options = listOf("راست", "بالا", "چپ", "پایین"),
            correctOptionIndex = 2,
            zeroLevelSolution = "چرخش ۱۸۰ درجه پیکان راست را چپ می‌کند. قرینه نسبت به خط افقی، جهت چپ و راست را تغییر نمی‌دهد (فقط بالا و پایین را عوض می‌کند)؛ پس چپ می‌ماند.",
            shortcutTechnique = "آینه افقی فقط مؤلفه بالا/پایین را برعکس می‌کند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_figural_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: الگوهای شکلی قابل توصیف (چرخش، جدول، مکعب، تا کردن)",
            questionText = "در یک جدول ۳×۳ از اعداد، هر سطر و هر ستون جمع ۱۵ دارد. سطر اول: ۸، ۱، ۶ و سطر دوم: ۳، ۵، ۷. سطر سوم کدام است؟",
            options = listOf("۴، ۹، ۲", "۲، ۹، ۴", "۴، ۲، ۹", "۹، ۴، ۲"),
            correctOptionIndex = 0,
            zeroLevelSolution = "ستون اول: ۱۵ − ۸ − ۳ = ۴؛ ستون دوم: ۱۵ − ۱ − ۵ = ۹؛ ستون سوم: ۱۵ − ۶ − ۷ = ۲. پس ۴، ۹، ۲ (که جمع سطرش هم ۱۵ است).",
            shortcutTechnique = "هر خانه خالی = جمع ثابت منهای بقیه همان ستون."
        )
        )
    )
    private fun p_housh_visual_1(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_visual_1",
        year = 1406,
        title = "هوش و استعداد معلمی — هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن) — بخش ۱ (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 42,
        description = "تمرین تألیفی (غیررسمی) — ۲۱ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن).",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 21, 42, 120, "۴۲ دقیقه برای ۲۱ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "تصویر رشتهٔ «◀▲●■» در آینه‌ای که عمودی در سمت راست آن گذاشته شده، کدام است؟",
            options = listOf("■●▲▶", "■●▲◀", "▶▲●■", "◀▲●■"),
            correctOptionIndex = 0,
            zeroLevelSolution = "در آینهٔ عمودی ترتیب چپ و راست برعکس می‌شود و نمادهای جهت‌دار چپ/راست هم برمی‌گردند؛ نمادهای بالا/پایین و متقارن تغییر نمی‌کنند. پاسخ: ■●▲▶",
            shortcutTechnique = "دو کار: ترتیب را وارونه کن + فقط جهت‌های چپ/راست را عوض کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "تصویر رشتهٔ «→●↑▶» در آینه‌ای که عمودی در سمت راست آن گذاشته شده، کدام است؟",
            options = listOf("▶↑●→", "←●↑◀", "◀↑●←", "→●↑▶"),
            correctOptionIndex = 2,
            zeroLevelSolution = "در آینهٔ عمودی ترتیب چپ و راست برعکس می‌شود و نمادهای جهت‌دار چپ/راست هم برمی‌گردند؛ نمادهای بالا/پایین و متقارن تغییر نمی‌کنند. پاسخ: ◀↑●←",
            shortcutTechnique = "دو کار: ترتیب را وارونه کن + فقط جهت‌های چپ/راست را عوض کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "تصویر رشتهٔ «▲◢■←» در آینه‌ای که عمودی در سمت راست آن گذاشته شده، کدام است؟",
            options = listOf("←■◢▲", "→■◣▲", "▲◣■→", "▲◢■←"),
            correctOptionIndex = 1,
            zeroLevelSolution = "در آینهٔ عمودی ترتیب چپ و راست برعکس می‌شود و نمادهای جهت‌دار چپ/راست هم برمی‌گردند؛ نمادهای بالا/پایین و متقارن تغییر نمی‌کنند. پاسخ: →■◣▲",
            shortcutTechnique = "دو کار: ترتیب را وارونه کن + فقط جهت‌های چپ/راست را عوض کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "تصویر رشتهٔ «↗●◀▼» در آینه‌ای که عمودی در سمت راست آن گذاشته شده، کدام است؟",
            options = listOf("▼◀●↗", "↖●▶▼", "↗●◀▼", "▼▶●↖"),
            correctOptionIndex = 3,
            zeroLevelSolution = "در آینهٔ عمودی ترتیب چپ و راست برعکس می‌شود و نمادهای جهت‌دار چپ/راست هم برمی‌گردند؛ نمادهای بالا/پایین و متقارن تغییر نمی‌کنند. پاسخ: ▼▶●↖",
            shortcutTechnique = "دو کار: ترتیب را وارونه کن + فقط جهت‌های چپ/راست را عوض کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "اگر هر پیکان در الگوی «↑→↓» به اندازهٔ ۹۰ درجه ساعتگرد بچرخد، الگوی جدید کدام است؟",
            options = listOf("↓←↑", "←↑→", "→↓←", "↑→↓"),
            correctOptionIndex = 2,
            zeroLevelSolution = "هر پیکان جداگانه می‌چرخد (در هر ۹۰ درجهٔ ساعتگرد: ↑ می‌شود →، → می‌شود ↓، ↓ می‌شود ←، ← می‌شود ↑). ۹۰ درجه ساعتگرد یعنی ۱ بار چرخش ۹۰ درجهٔ ساعتگرد. پاسخ: →↓←",
            shortcutTechnique = "۹۰ پادساعتگرد = ۳ بار ۹۰ ساعتگرد؛ ۱۸۰ = هر پیکان برعکس."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "اگر هر پیکان در الگوی «←↑↑» به اندازهٔ ۱۸۰ درجه بچرخد، الگوی جدید کدام است؟",
            options = listOf("→↓↓", "↓←←", "←↑↑", "↑→→"),
            correctOptionIndex = 0,
            zeroLevelSolution = "هر پیکان جداگانه می‌چرخد (در هر ۹۰ درجهٔ ساعتگرد: ↑ می‌شود →، → می‌شود ↓، ↓ می‌شود ←، ← می‌شود ↑). ۱۸۰ درجه یعنی ۲ بار چرخش ۹۰ درجهٔ ساعتگرد. پاسخ: →↓↓",
            shortcutTechnique = "۹۰ پادساعتگرد = ۳ بار ۹۰ ساعتگرد؛ ۱۸۰ = هر پیکان برعکس."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "اگر هر پیکان در الگوی «→↓←↑» به اندازهٔ ۹۰ درجه پادساعتگرد بچرخد، الگوی جدید کدام است؟",
            options = listOf("→↓←↑", "↓←↑→", "←↑→↓", "↑→↓←"),
            correctOptionIndex = 3,
            zeroLevelSolution = "هر پیکان جداگانه می‌چرخد (در هر ۹۰ درجهٔ ساعتگرد: ↑ می‌شود →، → می‌شود ↓، ↓ می‌شود ←، ← می‌شود ↑). ۹۰ درجه پادساعتگرد یعنی ۳ بار چرخش ۹۰ درجهٔ ساعتگرد. پاسخ: ↑→↓←",
            shortcutTechnique = "۹۰ پادساعتگرد = ۳ بار ۹۰ ساعتگرد؛ ۱۸۰ = هر پیکان برعکس."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "اگر هر پیکان در الگوی «↓↓→» به اندازهٔ ۹۰ درجه ساعتگرد بچرخد، الگوی جدید کدام است؟",
            options = listOf("↑↑←", "←←↓", "→→↑", "↓↓→"),
            correctOptionIndex = 1,
            zeroLevelSolution = "هر پیکان جداگانه می‌چرخد (در هر ۹۰ درجهٔ ساعتگرد: ↑ می‌شود →، → می‌شود ↓، ↓ می‌شود ←، ← می‌شود ↑). ۹۰ درجه ساعتگرد یعنی ۱ بار چرخش ۹۰ درجهٔ ساعتگرد. پاسخ: ←←↓",
            shortcutTechnique = "۹۰ پادساعتگرد = ۳ بار ۹۰ ساعتگرد؛ ۱۸۰ = هر پیکان برعکس."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در ساعت ۳:۰۰ زاویهٔ کوچک‌تر میان عقربهٔ ساعت‌شمار و دقیقه‌شمار چند درجه است؟",
            options = listOf("۹۰ درجه", "۱۰۵ درجه", "۷۵ درجه", "۱۲۰ درجه"),
            correctOptionIndex = 0,
            zeroLevelSolution = "فرمول: |۳۰×ساعت − ۵٫۵×دقیقه| = |۹۰ − ۰| = ۹۰؛ اگر بیش از ۱۸۰ بود از ۳۶۰ کم کن. پاسخ: ۹۰ درجه",
            shortcutTechnique = "عقربهٔ ساعت‌شمار هر دقیقه نیم درجه جلو می‌رود؛ همین ۵٫۵ را می‌سازد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در ساعت ۳:۳۰ زاویهٔ کوچک‌تر میان عقربهٔ ساعت‌شمار و دقیقه‌شمار چند درجه است؟",
            options = listOf("۹۰ درجه", "۶۰ درجه", "۷۵ درجه", "۱۰۵ درجه"),
            correctOptionIndex = 2,
            zeroLevelSolution = "فرمول: |۳۰×ساعت − ۵٫۵×دقیقه| = |۹۰ − ۱۶۵| = ۷۵؛ اگر بیش از ۱۸۰ بود از ۳۶۰ کم کن. پاسخ: ۷۵ درجه",
            shortcutTechnique = "عقربهٔ ساعت‌شمار هر دقیقه نیم درجه جلو می‌رود؛ همین ۵٫۵ را می‌سازد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در ساعت ۹:۱۵ زاویهٔ کوچک‌تر میان عقربهٔ ساعت‌شمار و دقیقه‌شمار چند درجه است؟",
            options = listOf("۱۵۷٫۵ درجه", "۱۷۲٫۵ درجه", "۹۰ درجه", "۱۸۰ درجه"),
            correctOptionIndex = 1,
            zeroLevelSolution = "فرمول: |۳۰×ساعت − ۵٫۵×دقیقه| = |۲۷۰ − ۸۲٫۵| = ۱۸۷٫۵؛ اگر بیش از ۱۸۰ بود از ۳۶۰ کم کن. پاسخ: ۱۷۲٫۵ درجه",
            shortcutTechnique = "عقربهٔ ساعت‌شمار هر دقیقه نیم درجه جلو می‌رود؛ همین ۵٫۵ را می‌سازد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در ساعت ۲:۲۰ زاویهٔ کوچک‌تر میان عقربهٔ ساعت‌شمار و دقیقه‌شمار چند درجه است؟",
            options = listOf("۶۵ درجه", "۳۵ درجه", "۸۰ درجه", "۵۰ درجه"),
            correctOptionIndex = 3,
            zeroLevelSolution = "فرمول: |۳۰×ساعت − ۵٫۵×دقیقه| = |۶۰ − ۱۱۰| = ۵۰؛ اگر بیش از ۱۸۰ بود از ۳۶۰ کم کن. پاسخ: ۵۰ درجه",
            shortcutTechnique = "عقربهٔ ساعت‌شمار هر دقیقه نیم درجه جلو می‌رود؛ همین ۵٫۵ را می‌سازد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در ساعت ۷:۴۰ زاویهٔ کوچک‌تر میان عقربهٔ ساعت‌شمار و دقیقه‌شمار چند درجه است؟",
            options = listOf("۲۵ درجه", "۵ درجه", "۱۰ درجه", "۴۰ درجه"),
            correctOptionIndex = 2,
            zeroLevelSolution = "فرمول: |۳۰×ساعت − ۵٫۵×دقیقه| = |۲۱۰ − ۲۲۰| = ۱۰؛ اگر بیش از ۱۸۰ بود از ۳۶۰ کم کن. پاسخ: ۱۰ درجه",
            shortcutTechnique = "عقربهٔ ساعت‌شمار هر دقیقه نیم درجه جلو می‌رود؛ همین ۵٫۵ را می‌سازد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در ساعت ۱۱:۱۰ زاویهٔ کوچک‌تر میان عقربهٔ ساعت‌شمار و دقیقه‌شمار چند درجه است؟",
            options = listOf("۸۵ درجه", "۱۰۰ درجه", "۷۰ درجه", "۱۱۵ درجه"),
            correctOptionIndex = 0,
            zeroLevelSolution = "فرمول: |۳۰×ساعت − ۵٫۵×دقیقه| = |۳۳۰ − ۵۵| = ۲۷۵؛ اگر بیش از ۱۸۰ بود از ۳۶۰ کم کن. پاسخ: ۸۵ درجه",
            shortcutTechnique = "عقربهٔ ساعت‌شمار هر دقیقه نیم درجه جلو می‌رود؛ همین ۵٫۵ را می‌سازد."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "ساعتی عقربه‌ای در آینه ساعت ۳:۴۰ را نشان می‌دهد. ساعت واقعی چند است؟",
            options = listOf("۳:۲۰", "۹:۴۰", "۸:۴۵", "۸:۲۰"),
            correctOptionIndex = 3,
            zeroLevelSolution = "قاعده: ساعت واقعی = ۱۱:۶۰ منهای ساعت آینه (یعنی ۱۲:۰۰ منهای آن). ۱۲:۰۰ − ۳:۴۰ = ۸:۲۰",
            shortcutTechnique = "۱۱:۶۰ را بنویس و ساعت دیده‌شده را از آن کم کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_16",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "ساعتی عقربه‌ای در آینه ساعت ۸:۱۵ را نشان می‌دهد. ساعت واقعی چند است؟",
            options = listOf("۸:۴۵", "۳:۴۵", "۴:۱۵", "۳:۲۰"),
            correctOptionIndex = 1,
            zeroLevelSolution = "قاعده: ساعت واقعی = ۱۱:۶۰ منهای ساعت آینه (یعنی ۱۲:۰۰ منهای آن). ۱۲:۰۰ − ۸:۱۵ = ۳:۴۵",
            shortcutTechnique = "۱۱:۶۰ را بنویس و ساعت دیده‌شده را از آن کم کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_17",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "ساعتی عقربه‌ای در آینه ساعت ۱۰:۲۵ را نشان می‌دهد. ساعت واقعی چند است؟",
            options = listOf("۱:۳۵", "۱۰:۳۵", "۲:۲۵", "۱:۳۰"),
            correctOptionIndex = 0,
            zeroLevelSolution = "قاعده: ساعت واقعی = ۱۱:۶۰ منهای ساعت آینه (یعنی ۱۲:۰۰ منهای آن). ۱۲:۰۰ − ۱۰:۲۵ = ۱:۳۵",
            shortcutTechnique = "۱۱:۶۰ را بنویس و ساعت دیده‌شده را از آن کم کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_18",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "ساعتی عقربه‌ای در آینه ساعت ۱:۵۰ را نشان می‌دهد. ساعت واقعی چند است؟",
            options = listOf("۱:۱۰", "۱۱:۵۰", "۱۰:۱۰", "۱۰:۵۵"),
            correctOptionIndex = 2,
            zeroLevelSolution = "قاعده: ساعت واقعی = ۱۱:۶۰ منهای ساعت آینه (یعنی ۱۲:۰۰ منهای آن). ۱۲:۰۰ − ۱:۵۰ = ۱۰:۱۰",
            shortcutTechnique = "۱۱:۶۰ را بنویس و ساعت دیده‌شده را از آن کم کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_19",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در یک جدول ۳×۳ از مربع‌های کوچک، روی‌هم‌رفته چند مربع (با همهٔ اندازه‌ها) وجود دارد؟",
            options = listOf("۹", "۱۴", "۱۷", "۱۳"),
            correctOptionIndex = 1,
            zeroLevelSolution = "مربع‌های k×k به تعداد (n−k+۱)² هستند؛ جمع ۱² + ۲² + … + ۳² = ۱۴.",
            shortcutTechnique = "جمع مربع‌ها: ۱+۴+۹+۱۶+…"
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_20",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در یک جدول ۴×۴ از مربع‌های کوچک، روی‌هم‌رفته چند مربع (با همهٔ اندازه‌ها) وجود دارد؟",
            options = listOf("۱۶", "۳۴", "۲۹", "۳۰"),
            correctOptionIndex = 3,
            zeroLevelSolution = "مربع‌های k×k به تعداد (n−k+۱)² هستند؛ جمع ۱² + ۲² + … + ۴² = ۳۰.",
            shortcutTechnique = "جمع مربع‌ها: ۱+۴+۹+۱۶+…"
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_1_21",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در یک جدول ۵×۵ از مربع‌های کوچک، روی‌هم‌رفته چند مربع (با همهٔ اندازه‌ها) وجود دارد؟",
            options = listOf("۲۵", "۶۰", "۵۵", "۵۴"),
            correctOptionIndex = 2,
            zeroLevelSolution = "مربع‌های k×k به تعداد (n−k+۱)² هستند؛ جمع ۱² + ۲² + … + ۵² = ۵۵.",
            shortcutTechnique = "جمع مربع‌ها: ۱+۴+۹+۱۶+…"
        )
        )
    )
    private fun p_housh_visual_2(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_housh_visual_2",
        year = 1406,
        title = "هوش و استعداد معلمی — هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن) — بخش ۲ (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 42,
        description = "تمرین تألیفی (غیررسمی) — ۲۱ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن).",
        subjectTimings = listOf(
            SubjectTimingInfo("هوش و استعداد معلمی", 21, 42, 120, "۴۲ دقیقه برای ۲۱ سؤال — هر سؤال حدود ۱۲۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در یک شبکهٔ ۲×۳ از خانه‌های مربعی، چند مستطیل (مربع‌ها هم مستطیل حساب می‌شوند) وجود دارد؟",
            options = listOf("۱۸", "۶", "۱۲", "۲۱"),
            correctOptionIndex = 0,
            zeroLevelSolution = "باید ۲ خط از ۳ خط افقی و ۲ خط از ۴ خط عمودی انتخاب کرد: C(۳,۲)×C(۴,۲) = ۱۸.",
            shortcutTechnique = "مستطیل = انتخاب دو خط افقی × دو خط عمودی."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در یک شبکهٔ ۳×۳ از خانه‌های مربعی، چند مستطیل (مربع‌ها هم مستطیل حساب می‌شوند) وجود دارد؟",
            options = listOf("۹", "۲۷", "۳۶", "۳۹"),
            correctOptionIndex = 2,
            zeroLevelSolution = "باید ۲ خط از ۴ خط افقی و ۲ خط از ۴ خط عمودی انتخاب کرد: C(۴,۲)×C(۴,۲) = ۳۶.",
            shortcutTechnique = "مستطیل = انتخاب دو خط افقی × دو خط عمودی."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "از رأس بالای یک مثلث، ۲ پاره‌خط به قاعده رسم شده و قاعده را به ۳ بخش تقسیم کرده است. در شکل روی‌هم‌رفته چند مثلث هست؟",
            options = listOf("۳", "۶", "۷", "۴"),
            correctOptionIndex = 1,
            zeroLevelSolution = "هر مثلث با انتخاب ۲ نقطه از ۴ نقطهٔ روی قاعده ساخته می‌شود: C(۴,۲) = ۶.",
            shortcutTechnique = "تعداد = n(n+۱)/۲ که n تعداد بخش‌های قاعده است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "از رأس بالای یک مثلث، ۳ پاره‌خط به قاعده رسم شده و قاعده را به ۴ بخش تقسیم کرده است. در شکل روی‌هم‌رفته چند مثلث هست؟",
            options = listOf("۴", "۱۱", "۸", "۱۰"),
            correctOptionIndex = 3,
            zeroLevelSolution = "هر مثلث با انتخاب ۲ نقطه از ۵ نقطهٔ روی قاعده ساخته می‌شود: C(۵,۲) = ۱۰.",
            shortcutTechnique = "تعداد = n(n+۱)/۲ که n تعداد بخش‌های قاعده است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "از رأس بالای یک مثلث، ۴ پاره‌خط به قاعده رسم شده و قاعده را به ۵ بخش تقسیم کرده است. در شکل روی‌هم‌رفته چند مثلث هست؟",
            options = listOf("۵", "۱۶", "۱۵", "۱۳"),
            correctOptionIndex = 2,
            zeroLevelSolution = "هر مثلث با انتخاب ۲ نقطه از ۶ نقطهٔ روی قاعده ساخته می‌شود: C(۶,۲) = ۱۵.",
            shortcutTechnique = "تعداد = n(n+۱)/۲ که n تعداد بخش‌های قاعده است."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "مکعبی ۳×۳×۳ را کامل رنگ کرده و به مکعب‌های واحد بریده‌ایم. چند مکعب کوچک دقیقاً «دو وجه» رنگی دارند؟",
            options = listOf("۱۲", "۸", "۶", "۱"),
            correctOptionIndex = 0,
            zeroLevelSolution = "قاعده‌ها: سه وجه = ۸ (گوشه‌ها)، دو وجه = ۱۲(n−۲)، یک وجه = ۶(n−۲)²، بدون رنگ = (n−۲)³. با n=۳ پاسخ ۱۲ است.",
            shortcutTechnique = "گوشه، لبه، وسط وجه، درون: ۸، ۱۲(n−۲)، ۶(n−۲)²، (n−۲)³."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "مکعبی ۳×۳×۳ را کامل رنگ کرده و به مکعب‌های واحد بریده‌ایم. چند مکعب کوچک دقیقاً «یک وجه» رنگی دارند؟",
            options = listOf("۸", "۱۲", "۱", "۶"),
            correctOptionIndex = 3,
            zeroLevelSolution = "قاعده‌ها: سه وجه = ۸ (گوشه‌ها)، دو وجه = ۱۲(n−۲)، یک وجه = ۶(n−۲)²، بدون رنگ = (n−۲)³. با n=۳ پاسخ ۶ است.",
            shortcutTechnique = "گوشه، لبه، وسط وجه، درون: ۸، ۱۲(n−۲)، ۶(n−۲)²، (n−۲)³."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "مکعبی ۴×۴×۴ را کامل رنگ کرده و به مکعب‌های واحد بریده‌ایم. چند مکعب کوچک دقیقاً «دو وجه» رنگی دارند؟",
            options = listOf("۸", "۲۴", "۲۸", "۴۸"),
            correctOptionIndex = 1,
            zeroLevelSolution = "قاعده‌ها: سه وجه = ۸ (گوشه‌ها)، دو وجه = ۱۲(n−۲)، یک وجه = ۶(n−۲)²، بدون رنگ = (n−۲)³. با n=۴ پاسخ ۲۴ است.",
            shortcutTechnique = "گوشه، لبه، وسط وجه، درون: ۸، ۱۲(n−۲)، ۶(n−۲)²، (n−۲)³."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "مکعبی ۴×۴×۴ را کامل رنگ کرده و به مکعب‌های واحد بریده‌ایم. چند مکعب کوچک دقیقاً «یک وجه» رنگی دارند؟",
            options = listOf("۲۴", "۸", "۲۸", "۴۸"),
            correctOptionIndex = 0,
            zeroLevelSolution = "قاعده‌ها: سه وجه = ۸ (گوشه‌ها)، دو وجه = ۱۲(n−۲)، یک وجه = ۶(n−۲)²، بدون رنگ = (n−۲)³. با n=۴ پاسخ ۲۴ است.",
            shortcutTechnique = "گوشه، لبه، وسط وجه، درون: ۸، ۱۲(n−۲)، ۶(n−۲)²، (n−۲)³."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "مکعبی ۵×۵×۵ را کامل رنگ کرده و به مکعب‌های واحد بریده‌ایم. چند مکعب کوچک دقیقاً «هیچ وجه» رنگی دارند؟",
            options = listOf("۸", "۳۶", "۲۷", "۵۴"),
            correctOptionIndex = 2,
            zeroLevelSolution = "قاعده‌ها: سه وجه = ۸ (گوشه‌ها)، دو وجه = ۱۲(n−۲)، یک وجه = ۶(n−۲)²، بدون رنگ = (n−۲)³. با n=۵ پاسخ ۲۷ است.",
            shortcutTechnique = "گوشه، لبه، وسط وجه، درون: ۸، ۱۲(n−۲)، ۶(n−۲)²، (n−۲)³."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "کاغذی را ۱ بار از وسط تا می‌کنیم و یک سوراخ از همهٔ لایه‌ها می‌زنیم. پس از باز کردن چند سوراخ دیده می‌شود؟",
            options = listOf("۳", "۲", "۱", "۴"),
            correctOptionIndex = 1,
            zeroLevelSolution = "هر تا تعداد لایه‌ها را دو برابر می‌کند: ۲^۱ = ۲ لایه، پس ۲ سوراخ.",
            shortcutTechnique = "سوراخ‌ها = ۲ به توان تعداد تا."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "کاغذی را ۲ بار از وسط تا می‌کنیم و یک سوراخ از همهٔ لایه‌ها می‌زنیم. پس از باز کردن چند سوراخ دیده می‌شود؟",
            options = listOf("۵", "۲", "۸", "۴"),
            correctOptionIndex = 3,
            zeroLevelSolution = "هر تا تعداد لایه‌ها را دو برابر می‌کند: ۲^۲ = ۴ لایه، پس ۴ سوراخ.",
            shortcutTechnique = "سوراخ‌ها = ۲ به توان تعداد تا."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "کاغذی را ۳ بار از وسط تا می‌کنیم و یک سوراخ از همهٔ لایه‌ها می‌زنیم. پس از باز کردن چند سوراخ دیده می‌شود؟",
            options = listOf("۹", "۴", "۸", "۱۶"),
            correctOptionIndex = 2,
            zeroLevelSolution = "هر تا تعداد لایه‌ها را دو برابر می‌کند: ۲^۳ = ۸ لایه، پس ۸ سوراخ.",
            shortcutTechnique = "سوراخ‌ها = ۲ به توان تعداد تا."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "گستردهٔ یک مکعب این است: چهار مربع در یک ردیف «الف ب پ ت» (از چپ به راست)، مربع «ث» بالای «ب» و مربع «ج» پایین «پ». پس از ساختن مکعب، روبه‌روی «الف» کدام است؟",
            options = listOf("پ", "ب", "ت", "ث"),
            correctOptionIndex = 0,
            zeroLevelSolution = "در ردیف چهارتایی، خانه‌های یکی‌درمیان روبه‌روی هم‌اند (الف↔پ و ب↔ت)؛ دو زبانهٔ بالا و پایین هم روبه‌روی یکدیگرند (ث↔ج).",
            shortcutTechnique = "در ردیف، «یکی در میان» روبه‌رو است؛ دو خانهٔ کنار هم هرگز روبه‌رو نیستند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "گستردهٔ یک مکعب این است: چهار مربع در یک ردیف «۱ ۲ ۳ ۴» (از چپ به راست)، مربع «۵» بالای «۱» و مربع «۶» پایین «۴». پس از ساختن مکعب، روبه‌روی «۱» کدام است؟",
            options = listOf("۲", "۴", "۵", "۳"),
            correctOptionIndex = 3,
            zeroLevelSolution = "در ردیف چهارتایی، خانه‌های یکی‌درمیان روبه‌روی هم‌اند (۱↔۳ و ۲↔۴)؛ دو زبانهٔ بالا و پایین هم روبه‌روی یکدیگرند (۵↔۶).",
            shortcutTechnique = "در ردیف، «یکی در میان» روبه‌رو است؛ دو خانهٔ کنار هم هرگز روبه‌رو نیستند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_16",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "گستردهٔ یک مکعب این است: چهار مربع در یک ردیف «A B C D» (از چپ به راست)، مربع «E» بالای «C» و مربع «F» پایین «B». پس از ساختن مکعب، روبه‌روی «A» کدام است؟",
            options = listOf("B", "C", "D", "E"),
            correctOptionIndex = 1,
            zeroLevelSolution = "در ردیف چهارتایی، خانه‌های یکی‌درمیان روبه‌روی هم‌اند (A↔C و B↔D)؛ دو زبانهٔ بالا و پایین هم روبه‌روی یکدیگرند (E↔F).",
            shortcutTechnique = "در ردیف، «یکی در میان» روبه‌رو است؛ دو خانهٔ کنار هم هرگز روبه‌رو نیستند."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_17",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در جدول ۳×۳ زیر (سطرها با / جدا شده‌اند) هر نماد در هر سطر و ستون فقط یک بار آمده است. به جای «؟» چه می‌آید؟  ● ▲ ■ / ▲ ■ ● / ■ ● ؟",
            options = listOf("▲", "●", "■", "◆"),
            correctOptionIndex = 0,
            zeroLevelSolution = "نمادی که هم در سطر و هم در ستونِ خانهٔ خالی غایب است: ▲.",
            shortcutTechnique = "در جدول‌های لاتین، نماد غایبِ سطر و ستون را پیدا کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_18",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در جدول ۳×۳ زیر (سطرها با / جدا شده‌اند) هر نماد در هر سطر و ستون فقط یک بار آمده است. به جای «؟» چه می‌آید؟  ■ ؟ ▲ / ● ▲ ■ / ▲ ■ ●",
            options = listOf("▲", "■", "●", "◆"),
            correctOptionIndex = 2,
            zeroLevelSolution = "نمادی که هم در سطر و هم در ستونِ خانهٔ خالی غایب است: ●.",
            shortcutTechnique = "در جدول‌های لاتین، نماد غایبِ سطر و ستون را پیدا کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_19",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در جدول ۳×۳ زیر (سطرها با / جدا شده‌اند) هر نماد در هر سطر و ستون فقط یک بار آمده است. به جای «؟» چه می‌آید؟  ▲ ■ ● / ■ ● ؟ / ● ▲ ■",
            options = listOf("●", "▲", "■", "◆"),
            correctOptionIndex = 1,
            zeroLevelSolution = "نمادی که هم در سطر و هم در ستونِ خانهٔ خالی غایب است: ▲.",
            shortcutTechnique = "در جدول‌های لاتین، نماد غایبِ سطر و ستون را پیدا کن."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_20",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در تاس استاندارد، مجموع دو وجه روبه‌رو همیشه ۷ است. اگر وجه بالایی ۲ باشد، وجه زیرین چند است؟",
            options = listOf("۱", "۳", "۴", "۵"),
            correctOptionIndex = 3,
            zeroLevelSolution = "۷ − ۲ = ۵",
            shortcutTechnique = "روبه‌رو = ۷ منهای عدد دیده‌شده."
        ),
        QuizQuestionItem(
            id = "farh_auth_housh_visual_2_21",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — هوش و استعداد معلمی: هوش تصویری و فضایی (آینه، چرخش، ساعت، شمارش شکل، مکعب، تا کردن)",
            questionText = "در تاس استاندارد، مجموع دو وجه روبه‌رو همیشه ۷ است. اگر وجه بالایی ۵ باشد، وجه زیرین چند است؟",
            options = listOf("۱", "۳", "۲", "۴"),
            correctOptionIndex = 2,
            zeroLevelSolution = "۷ − ۵ = ۲",
            shortcutTechnique = "روبه‌رو = ۷ منهای عدد دیده‌شده."
        )
        )
    )
    private fun p_teaching_1(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_teaching_1",
        year = 1406,
        title = "مهارت‌های تدریس، ارزشیابی و مدیریت کلاس — بخش ۱ (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 12,
        description = "تمرین تألیفی (غیررسمی) — ۱۲ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: مهارت‌های تدریس، ارزشیابی و مدیریت کلاس.",
        subjectTimings = listOf(
            SubjectTimingInfo("مهارت‌های معلمی", 12, 12, 60, "۱۲ دقیقه برای ۱۲ سؤال — هر سؤال حدود ۶۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_teaching_1_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "ارزشیابی‌ای که «پیش از شروع آموزش» برای شناخت دانسته‌ها و پیش‌نیازهای دانش‌آموزان انجام می‌شود چه نام دارد؟",
            options = listOf("ارزشیابی تشخیصی", "ارزشیابی پایانی", "ارزشیابی تکوینی", "ارزشیابی هنجاری"),
            correctOptionIndex = 0,
            zeroLevelSolution = "ارزشیابی تشخیصی پیش از آموزش، سطح ورودی و کمبودهای پیش‌نیاز را نشان می‌دهد تا آموزش بر پایهٔ آن طراحی شود.",
            shortcutTechnique = "پیش = تشخیصی، حین = تکوینی، پایان = پایانی."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "هدف اصلی «ارزشیابی تکوینی» (مستمر) چیست؟",
            options = listOf("رتبه‌بندی نهایی دانش‌آموزان", "صدور کارنامهٔ پایان سال", "بازخورد دادن در حین آموزش برای اصلاح یادگیری و تدریس", "انتخاب دانش‌آموزان برای کلاس تیزهوشان"),
            correctOptionIndex = 2,
            zeroLevelSolution = "ارزشیابی تکوینی در جریان آموزش انجام می‌شود و کارکرد اصلی‌اش بازخورد و اصلاح است، نه قضاوت نهایی.",
            shortcutTechnique = "تکوینی = «در حال شکل‌گیری»."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "در طبقه‌بندی بازنگری‌شدهٔ بلوم، کدام سطح شناختی از همه بالاتر است؟",
            options = listOf("ارزشیابی کردن", "آفریدن", "تحلیل کردن", "به کار بستن"),
            correctOptionIndex = 1,
            zeroLevelSolution = "ترتیب سطوح: یادآوری، فهمیدن، به کار بستن، تحلیل، ارزشیابی، آفریدن.",
            shortcutTechnique = "«یاد-فهم-کار-تحلیل-ارزش-آفرین»."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "هدف «دانش‌آموز بتواند دو شعر را از نظر درون‌مایه مقایسه کند و وجوه تفاوتشان را بنویسد» بیشتر در کدام سطح بلوم است؟",
            options = listOf("یادآوری", "آفریدن", "فهمیدن", "تحلیل کردن"),
            correctOptionIndex = 3,
            zeroLevelSolution = "مقایسه و تفکیک اجزا و روابط آن‌ها کار سطح تحلیل است.",
            shortcutTechnique = "فعل‌های مقایسه، تفکیک، دسته‌بندی ← تحلیل."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "کدام هدف آموزشی «رفتاری و قابل سنجش» نوشته شده است؟",
            options = listOf("دانش‌آموز با جنگ جهانی اول آشنا شود.", "دانش‌آموز اهمیت تاریخ را درک کند.", "دانش‌آموز بتواند سه علت جنگ جهانی اول را نام ببرد.", "دانش‌آموز به تاریخ علاقه‌مند شود."),
            correctOptionIndex = 2,
            zeroLevelSolution = "هدف رفتاری فعل قابل مشاهده (نام ببرد) و معیار روشن (سه علت) دارد؛ «آشنا شود» و «درک کند» سنجش‌پذیر نیستند.",
            shortcutTechnique = "فعل دیدنی + معیار عددی = هدف رفتاری."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "از نگاه ویگوتسکی، «منطقهٔ مجاور رشد» یعنی چه؟",
            options = listOf("فاصلهٔ میان آنچه دانش‌آموز به‌تنهایی می‌تواند و آنچه با کمک دیگری می‌تواند", "سنی که رشد شناختی متوقف می‌شود", "مرحلهٔ عملیات صوری پیاژه", "محیط فیزیکی کلاس درس"),
            correctOptionIndex = 0,
            zeroLevelSolution = "منطقهٔ مجاور رشد محدوده‌ای است که آموزش و راهنمایی (داربست‌زنی) در آن بیشترین اثر را دارد.",
            shortcutTechnique = "«تنها» تا «با کمک» = منطقهٔ مجاور رشد."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "«داربست‌زنی» در آموزش به چه معناست؟",
            options = listOf("حل کامل تکلیف به‌جای دانش‌آموز", "تنبیه برای انجام ندادن تکلیف", "تکرار درس به همان شیوهٔ قبلی", "کمک موقت و تدریجی که با پیشرفت دانش‌آموز کم می‌شود"),
            correctOptionIndex = 3,
            zeroLevelSolution = "داربست کمکی موقت است؛ معلم به‌تدریج کنار می‌کشد تا دانش‌آموز مستقل شود.",
            shortcutTechnique = "داربست را پس از ساختن بنا برمی‌دارند."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "در کلاس، دانش‌آموزی برای اولین بار وسط درس شوخی بی‌ربطی می‌کند و چند نفر می‌خندند. مناسب‌ترین واکنش اولیهٔ معلم چیست؟",
            options = listOf("اخراج فوری دانش‌آموز از کلاس", "با نگاه یا نزدیک شدن آرام و برگرداندن توجه کلاس به درس، بی‌آنکه کلاس متوقف شود", "سرزنش دانش‌آموز جلوی همه با صدای بلند", "نادیده گرفتن کامل در همهٔ موارد بعدی"),
            correctOptionIndex = 1,
            zeroLevelSolution = "در مدیریت کلاس، برای رفتار نامطلوب خفیف و نخستین بار، مداخلهٔ کم‌هزینه و غیرکلامی (نگاه، نزدیکی) مقدم است تا جریان آموزش حفظ شود.",
            shortcutTechnique = "پلکان مداخله: اول کم‌هزینه و غیرکلامی، بعد کلامی و خصوصی."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "کدام بازخورد به نوشتهٔ دانش‌آموز «اثربخش‌تر» است؟",
            options = listOf("«مقدمه‌ات روشن است؛ در بند دوم یک مثال بیاور تا ادعایت قوی‌تر شود.»", "«خوب بود.»", "«ضعیف است، دوباره بنویس.»", "«۱۴ از ۲۰.»"),
            correctOptionIndex = 0,
            zeroLevelSolution = "بازخورد اثربخش مشخص، به‌موقع، معطوف به کار (نه شخص) و همراه با راه بهبود است.",
            shortcutTechnique = "بازخورد خوب = نقطهٔ قوت + یک گام بعدی مشخص."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "کدام روش تدریس بیشترین «مشارکت فعال» دانش‌آموزان را در ساختن دانش فراهم می‌کند؟",
            options = listOf("سخنرانی یک‌طرفهٔ معلم", "دیکته کردن خلاصهٔ درس", "حل مسئله و کاوشگری گروهی", "خواندن متن کتاب توسط معلم"),
            correctOptionIndex = 2,
            zeroLevelSolution = "روش‌های فعال (حل مسئله، کاوشگری، بحث گروهی) دانش‌آموز را درگیر پرسیدن، آزمودن و ساختن پاسخ می‌کنند.",
            shortcutTechnique = "هرچه دانش‌آموز بیشتر «بکند»، فعال‌تر است."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "در «یادگیری مشارکتی» کدام ویژگی ضروری است؟",
            options = listOf("انجام کل کار توسط قوی‌ترین عضو گروه", "وابستگی متقابل مثبت و مسئولیت فردی هر عضو", "رقابت اعضا با یکدیگر برای نمرهٔ بیشتر", "نشستن کنار هم بدون تقسیم نقش"),
            correctOptionIndex = 1,
            zeroLevelSolution = "یادگیری مشارکتی فقط «کار گروهی» نیست؛ هر عضو نقش و پاسخ‌گویی فردی دارد و موفقیت گروه به همه وابسته است.",
            shortcutTechnique = "همه با هم + هر کس پاسخ‌گو."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_1_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "معلمی بعد از تدریس می‌پرسد «سؤالی نیست؟» و چون کسی چیزی نمی‌گوید فرض می‌کند همه فهمیده‌اند. مشکل کار او چیست؟",
            options = listOf("هیچ مشکلی ندارد", "باید فوراً امتحان کتبی پایانی بگیرد", "باید درس را از اول با همان روش تکرار کند", "سکوت شاهد فهم نیست؛ باید با پرسش‌های هدفمند یا برگهٔ خروج، فهم را بسنجد"),
            correctOptionIndex = 3,
            zeroLevelSolution = "برای ارزشیابی تکوینی باید شواهد یادگیری گرفت (پرسش باز، نمونه‌حل کوتاه، برگهٔ خروج)، نه تکیه بر سکوت کلاس.",
            shortcutTechnique = "«بپرس که نشان دهند»، نه «بپرس که سؤالی هست؟»."
        )
        )
    )
    private fun p_teaching_2(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_teaching_2",
        year = 1406,
        title = "مهارت‌های تدریس، ارزشیابی و مدیریت کلاس — بخش ۲ (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 12,
        description = "تمرین تألیفی (غیررسمی) — ۱۲ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: مهارت‌های تدریس، ارزشیابی و مدیریت کلاس.",
        subjectTimings = listOf(
            SubjectTimingInfo("مهارت‌های معلمی", 12, 12, 60, "۱۲ دقیقه برای ۱۲ سؤال — هر سؤال حدود ۶۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_teaching_2_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "کدام اقدام با «انضباط مثبت» سازگارتر است؟",
            options = listOf("تعیین قواعد روشن با مشارکت دانش‌آموزان و تشویق رفتار مطلوب", "تهدید مداوم به کم کردن نمره", "تنبیه جمعی کل کلاس برای خطای یک نفر", "تحقیر دانش‌آموز خاطی"),
            correctOptionIndex = 0,
            zeroLevelSolution = "انضباط مثبت بر پیشگیری، قواعد روشن، مشارکت و تقویت رفتار مطلوب تکیه دارد؛ تنبیه جمعی و تحقیر به رابطه آسیب می‌زنند.",
            shortcutTechnique = "قاعدهٔ روشن + تقویت مثبت + پیامد منطقی."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "در طرح درس روزانه، کدام بخش «اول» نوشته می‌شود؟",
            options = listOf("تکلیف خانه", "ارزشیابی پایانی جلسه", "هدف‌های آموزشی جلسه", "فعالیت‌های فوق‌برنامه"),
            correctOptionIndex = 2,
            zeroLevelSolution = "همهٔ اجزای طرح درس (روش، فعالیت، ارزشیابی) از هدف‌ها پیروی می‌کنند؛ پس هدف‌ها نخست مشخص می‌شوند.",
            shortcutTechnique = "اول «به کجا برسیم؟» بعد «چطور برویم؟»."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "دانش‌آموزی در امتحان مستمر نمرهٔ پایینی گرفته و ناامید شده است. بهترین پاسخ معلم کدام است؟",
            options = listOf("جلوی کلاس نمره‌اش را اعلام کند تا انگیزه بگیرد", "با او خصوصی صحبت کند، خطاهای مشخص را نشان دهد و فرصت جبران با برنامهٔ کوتاه بدهد", "او را با دانش‌آموز ممتاز مقایسه کند", "بگوید این درس به استعداد او نمی‌خورد"),
            correctOptionIndex = 1,
            zeroLevelSolution = "اسناد شکست به عوامل قابل تغییر (روش و تلاش) و فرصت جبران، انگیزه را حفظ می‌کند؛ مقایسه و برچسب‌زنی آسیب‌زاست.",
            shortcutTechnique = "خصوصی + مشخص + فرصت جبران."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "«ارزشیابی کیفی-توصیفی» در دورهٔ ابتدایی بیشتر بر چه تکیه دارد؟",
            options = listOf("حذف کامل هر نوع ارزشیابی", "رتبه‌بندی کلاسی دانش‌آموزان", "فقط آزمون پایانی چندگزینه‌ای", "توصیف سطح عملکرد و پیشرفت دانش‌آموز به‌جای نمرهٔ عددی"),
            correctOptionIndex = 3,
            zeroLevelSolution = "در این رویکرد، با ابزارهایی مثل پوشهٔ کار و فهرست وارسی، پیشرفت توصیف و بازخورد داده می‌شود.",
            shortcutTechnique = "توصیف به‌جای عدد."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "«پوشهٔ کار» (کارپوشه) چه ابزاری است؟",
            options = listOf("دفتر حضور و غیاب", "دفتر نمرات معلم", "مجموعهٔ هدفمند کارهای دانش‌آموز در طول زمان برای نشان دادن پیشرفت", "کتاب کار تجاری"),
            correctOptionIndex = 2,
            zeroLevelSolution = "پوشهٔ کار شواهد یادگیری را در طول زمان جمع می‌کند و پایهٔ بازخورد و خودارزیابی است.",
            shortcutTechnique = "پوشهٔ کار = آلبوم پیشرفت."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "کدام پرسش «واگرا» است و تفکر خلاق را برمی‌انگیزد؟",
            options = listOf("«اگر نفت تمام شود، زندگی در شهر ما چه تغییرهایی می‌کند؟»", "«پایتخت ایران کجاست؟»", "«حاصل ۷×۸ چند است؟»", "«سال تأسیس دارالفنون را بنویس.»"),
            correctOptionIndex = 0,
            zeroLevelSolution = "پرسش واگرا پاسخ‌های متعدد و تازه را ممکن می‌کند؛ بقیه پرسش‌های همگرا با یک پاسخ درست‌اند.",
            shortcutTechnique = "پرسش «اگر... چه؟» = واگرا."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "«زمان انتظار» پس از طرح پرسش در کلاس چه اثری دارد؟",
            options = listOf("هیچ اثری ندارد", "کلاس را بی‌نظم می‌کند و باید حذف شود", "فقط برای دانش‌آموزان قوی مفید است", "چند ثانیه صبر کردن، کیفیت و تعداد پاسخ‌ها را بیشتر می‌کند"),
            correctOptionIndex = 3,
            zeroLevelSolution = "مکث چندثانیه‌ای پس از پرسش به همهٔ دانش‌آموزان فرصت فکر کردن می‌دهد و پاسخ‌های عمیق‌تری به دست می‌آید.",
            shortcutTechnique = "بپرس، صبر کن، بعد نام ببر."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "معلمی متوجه می‌شود بخشی از کلاس درس قبلی را یاد نگرفته‌اند. با کدام رویکرد سازگار است که پیش از رفتن به درس جدید، پیش‌نیاز را جبران کند؟",
            options = listOf("آموزش برنامه‌ای خطی بدون بازخورد", "یادگیری در حد تسلط", "سخنرانی سریع‌تر برای رسیدن به بودجه‌بندی", "حذف درس قبلی از ارزشیابی"),
            correctOptionIndex = 1,
            zeroLevelSolution = "در رویکرد یادگیری در حد تسلط، پیش از رفتن به واحد بعد، با ارزشیابی تکوینی و آموزش جبرانی تسلط بر پیش‌نیاز تأمین می‌شود.",
            shortcutTechnique = "پله را محکم کن، بعد بالا برو."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "کدام مورد «تفاوت‌های فردی» دانش‌آموزان را بهتر در نظر می‌گیرد؟",
            options = listOf("ارائهٔ تکلیف در چند سطح دشواری و چند شکل (نوشتاری، دیداری، عملی)", "یک تکلیف یکسان و یک روش برای همه", "گروه‌بندی ثابت دائمی بر پایهٔ نمرهٔ اول سال", "نادیده گرفتن دانش‌آموزان ضعیف برای حفظ سرعت"),
            correctOptionIndex = 0,
            zeroLevelSolution = "آموزش تفکیکی (متمایز) با تنوع در محتوا، روش و محصول، نیازهای متفاوت را پوشش می‌دهد.",
            shortcutTechnique = "یک هدف، چند مسیر."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "در «کلاس معکوس» کدام بخش معمولاً در خانه انجام می‌شود؟",
            options = listOf("حل تمرین‌های دشوار با کمک معلم", "بحث گروهی و پروژه", "دیدن یا خواندن آموزش اولیه (مثلاً ویدئوی کوتاه)", "رفع اشکال فردی"),
            correctOptionIndex = 2,
            zeroLevelSolution = "در کلاس معکوس، آموزش اولیه به خانه می‌رود و وقت کلاس صرف فعالیت، تمرین و رفع اشکال با حضور معلم می‌شود.",
            shortcutTechnique = "خانه: دیدن؛ کلاس: انجام دادن."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "اولیای دانش‌آموزی با عصبانیت به مدرسه آمده‌اند و از نمرهٔ فرزندشان شکایت دارند. مناسب‌ترین شروع گفت‌وگو کدام است؟",
            options = listOf("دفاع فوری از نمره و قطع حرف آنان", "گوش دادن فعال، پذیرفتن نگرانی آنان و سپس نشان دادن شواهد کار دانش‌آموز", "ارجاع بی‌درنگ به مدیر بدون گفت‌وگو", "مقایسهٔ فرزندشان با بهترین دانش‌آموز کلاس"),
            correctOptionIndex = 1,
            zeroLevelSolution = "همدلی و گوش دادن فعال تنش را کم می‌کند؛ سپس شواهد عینی و برنامهٔ بهبود مشترک گفت‌وگو را سازنده می‌کند.",
            shortcutTechnique = "اول بشنو، بعد شواهد، بعد برنامهٔ مشترک."
        ),
        QuizQuestionItem(
            id = "farh_auth_teaching_2_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت‌های تدریس و مدیریت کلاس",
            questionText = "کدام مورد بهترین نمونهٔ «یادگیری معنادار» (پیوند با دانسته‌های قبلی) است؟",
            options = listOf("حفظ کردن تعریف کسر بدون مثال", "رونویسی ده بار از تعریف", "شروع با فرمول بدون توضیح", "شروع درس کسرها با تقسیم یک پیتزا میان دوستان"),
            correctOptionIndex = 3,
            zeroLevelSolution = "پیوند مفهوم تازه با تجربهٔ آشنا، ساختار شناختی موجود را فعال و یادگیری را ماندگار می‌کند.",
            shortcutTechnique = "از آشنا به ناآشنا."
        )
        )
    )
    private fun p_qaraati_ch1(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_qaraati_ch1",
        year = 1406,
        title = "آزمون فصل‌به‌فصل مهارت معلمی قرائتی — فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد) (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 18,
        description = "تمرین تألیفی (غیررسمی) — ۱۸ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد).",
        subjectTimings = listOf(
            SubjectTimingInfo("تعلیم و تربیت اسلامی", 18, 18, 60, "۱۸ دقیقه برای ۱۸ سؤال — هر سؤال حدود ۶۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "عنوان فصل اول کتاب «مهارت معلمی» محسن قرائتی چیست؟",
            options = listOf("ارزش و امتیاز کار معلمی", "صفات معلم", "وظایف معلم", "روش‌های تدریس"),
            correctOptionIndex = 0,
            zeroLevelSolution = "فصل اول درباره ارزش و برتری کار معلمی است؛ صفات و وظایف عنوان فصل‌های دوم و سوم‌اند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "فصل اول کتاب مهارت معلمی چند مورد دارد؟",
            options = listOf("۳۳", "۳۴", "۱۲", "۷"),
            correctOptionIndex = 2,
            zeroLevelSolution = "فصل اول ۱۲ مورد دارد؛ ۳۳ تعداد صفات فصل دوم و ۳۴ تعداد وظایف فصل سوم است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "کدام عبارت از موارد فصل اول است؟",
            options = listOf("سوز و حرص", "معلمی شغل نیست؛ عبادت است.", "آغاز کار با نام خدای متعال", "سعه صدر"),
            correctOptionIndex = 1,
            zeroLevelSolution = "«معلمی شغل نیست؛ عبادت است» مورد ۱ فصل اول است؛ سوز و حرص و سعه صدر صفت‌های فصل دوم و آغاز کار با نام خدا وظیفه فصل سوم است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "مثال «پنج گروه مهندس» در فصل اول برای توضیح کدام مورد آمده است؟",
            options = listOf("تربیت کار خداست.", "کلاس‌داری را ساده ننگریم.", "کار خود را مقدس بدانیم.", "معلم کار پنج گروه از مهندسان را می‌کند."),
            correctOptionIndex = 3,
            zeroLevelSolution = "مورد ۵: معلم به‌تنهایی کار کشف، استخراج، ذوب، قطعه‌سازی و مونتاژ را روی انسان انجام می‌دهد.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "در تمثیل پنج گروه مهندس، کار «مهندسان کاشف معدن» با کدام کار معلم تطبیق دارد؟",
            options = listOf("خارج کردن شاگرد از انحراف", "متصل کردن تربیت‌شدگان و ساختن جامعه", "کشف استعدادهای شاگرد", "علاقه‌مند کردن شاگرد با اخلاق و محبت"),
            correctOptionIndex = 2,
            zeroLevelSolution = "کشف معدن ← کشف استعداد؛ استخراج ← خارج کردن از انحراف؛ ذوب ← علاقه‌مند کردن با محبت؛ مونتاژ ← اتصال تربیت‌شدگان.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "حکایت آیت‌الله مشکینی درباره «کلاس بیست‌نفری بچه‌ها» شاهد کدام مورد است؟",
            options = listOf("کلاس‌داری را ساده ننگریم.", "معلمی یک انتخاب صحیح است.", "ارزش علم بیش از هر چیزی است.", "معلم ربانی، هادی و ناجی بشر است."),
            correctOptionIndex = 0,
            zeroLevelSolution = "مورد ۸ می‌گوید کلاس‌داری، به‌ویژه برای نوجوانان، کار مهمی است؛ مشکینی حاضر بود پاداش تدریس صدها طلبه را با پاداش آن کلاس عوض کند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "بنا بر فصل اول، بعد از نام «الله»، بیشترین نامی که در قرآن برای خدا آمده کدام است و به کدام مورد مربوط است؟",
            options = listOf("«رحمان» ـ معلمی عبادت است", "«علیم» ـ ارزش علم بیش از هر چیزی است", "«هادی» ـ معلم ربانی، هادی بشر است", "«رب» ـ تربیت کار خداست"),
            correctOptionIndex = 3,
            zeroLevelSolution = "مورد ۴: «رب» یعنی پرورش‌دهنده و بیشترین نام پس از الله است؛ پس تربیت کار خداست.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "کدام گزینه از «ابزارهای تربیت خداوند در قرآن» در مورد ۴ فصل اول نیست؟",
            options = listOf("مثال و تشبیه", "تنبیه بدنی", "تاریخ و داستان", "وعده و تهدید"),
            correctOptionIndex = 1,
            zeroLevelSolution = "ابزارهای ذکرشده: منطق و برهان، احساس و عاطفه، مثال و تشبیه، تاریخ و داستان، الگوهای مثبت و منفی، هنر و اخلاق، وعده و تهدید. تنبیه بدنی در این فهرست نیست.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "«پنج بی‌محدودیتی آموزش» (زمانی، مکانی، جغرافیایی، مقداری، جانی) در کدام مورد فصل اول آمده است؟",
            options = listOf("کار خود را مقدس بدانیم.", "کار روی فکر افراد، ماندگار است.", "معلمی در نگاه معصومین جایگاه رفیع دارد.", "معلم با گران‌ترین گوهر هستی سروکار دارد."),
            correctOptionIndex = 0,
            zeroLevelSolution = "مورد ۱۰: خدا به قلم و آنچه نوشته می‌شود قسم خورده و آموزش هیچ محدودیتی ندارد؛ پنج بی‌محدودیتی در همین مورد آمده است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "حدیث «از گهواره تا گور دانش بجویید» نمونه کدام نوع بی‌محدودیتی آموزش است؟",
            options = listOf("مکانی", "مقداری", "زمانی", "جانی"),
            correctOptionIndex = 2,
            zeroLevelSolution = "از گهواره تا گور به گستره زمان (تمام عمر) اشاره دارد.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "دعای حضرت ابراهیم برای «نام نیک در میان آیندگان» شاهد کدام مورد است؟",
            options = listOf("تربیت کار خداست.", "کار روی فکر افراد، ماندگار است.", "معلمی یک انتخاب صحیح است.", "کلاس‌داری را ساده ننگریم."),
            correctOptionIndex = 1,
            zeroLevelSolution = "مورد ۷ درباره ماندگاری اثر است؛ خدا کلمه توحید را در نسل ابراهیم ماندگار کرد.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "هدیه صد دیناری امام حسین (ع) به معلم فرزندش، شاهد کدام مورد است؟",
            options = listOf("معلمی شغل نیست؛ عبادت است.", "ارزش علم بیش از هر چیزی است.", "کار خود را مقدس بدانیم.", "معلمی در نگاه معصومین جایگاه رفیع دارد."),
            correctOptionIndex = 3,
            zeroLevelSolution = "مورد ۳ با احادیث و سیره معصومین، جایگاه بلند معلم را نشان می‌دهد؛ هدیه امام حسین یکی از شواهد آن است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "بنا بر مورد ۹ فصل اول، «مشکل بزرگ امروز جامعه بشری» چیست؟",
            options = listOf("کمبود مدرسه", "کمبود معلم", "جدا شدن علم از دین (اقرأ از باسم ربک و یعلمهم از یزکیهم)", "زیاد بودن کتاب"),
            correctOptionIndex = 2,
            zeroLevelSolution = "در مورد ۹ آمده است مشکل بزرگ، جدا شدن «اقرأ» از «باسم ربک» و «یعلمهم» از «یزکیهم» است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "جمله «جسمم را به خاک، روحم را به خدا و راهم را به شما می‌سپارم» در فصل اول برای توضیح کدام مورد آمده است؟",
            options = listOf("معلم با گران‌ترین گوهر هستی سروکار دارد.", "کار روی فکر افراد، ماندگار است.", "معلم ربانی، هادی و ناجی بشر است.", "معلمی یک انتخاب صحیح است."),
            correctOptionIndex = 0,
            zeroLevelSolution = "مورد ۶: ارزش انسان نامحدود است و این جمله وصیت‌نامه یک شهید هفده‌ساله نشان می‌دهد چنین ارزشی قیمت‌گذاری‌شدنی نیست.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "سخن آیت‌الله گلپایگانی به قرائتی («این راه الان بیشتر مورد نیاز است») شاهد کدام مورد است؟",
            options = listOf("معلمی شغل نیست؛ عبادت است.", "کلاس‌داری را ساده ننگریم.", "تربیت کار خداست.", "معلمی یک انتخاب صحیح است."),
            correctOptionIndex = 3,
            zeroLevelSolution = "مورد ۲ درباره درستی انتخاب راه معلمی است و حکایت گلپایگانی شاهد آن است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_16",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "کدام دو مورد فصل اول را به‌ترتیب «ماهیت کار» و «درستی انتخاب» توضیح می‌دهند؟",
            options = listOf("مورد ۷ و مورد ۱۲", "مورد ۱ و مورد ۲", "مورد ۴ و مورد ۹", "مورد ۸ و مورد ۱۰"),
            correctOptionIndex = 1,
            zeroLevelSolution = "مورد ۱ (معلمی عبادت است) درباره ماهیت کار و مورد ۲ (انتخاب صحیح) درباره درستی انتخاب است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_17",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "موارد ۱۱ و ۱۲ فصل اول کدام‌اند؟",
            options = listOf("تعلیم و تربیت باعث حیات معنوی مخاطب می‌شود ـ ارزش علم بیش از هر چیزی است", "سعه صدر ـ صبور", "هجرت ـ همدردی", "کار خود را مقدس بدانیم ـ کلاس‌داری را ساده ننگریم"),
            correctOptionIndex = 0,
            zeroLevelSolution = "عنوان این دو مورد از فهرست کتاب در درس اپ آمده است؛ گزینه‌های دیگر صفت، وظیفه یا موارد ۸ و ۱۰ هستند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch1_18",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل اول: ارزش و امتیاز کار معلمی (۱۲ مورد)",
            questionText = "کدام گزینه ترکیب نادرستِ «مورد ـ گروه حفظی» را نشان می‌دهد؟ (گروه‌بندی درس: ۱–۴ ارزش معنوی، ۵–۸ بزرگی کار، ۹–۱۲ قداست و ماندگاری)",
            options = listOf("تربیت کار خداست ـ ارزش معنوی", "کلاس‌داری را ساده ننگریم ـ بزرگی کار", "کار خود را مقدس بدانیم ـ بزرگی کار", "ارزش علم بیش از هر چیزی است ـ قداست و ماندگاری"),
            correctOptionIndex = 2,
            zeroLevelSolution = "«کار خود را مقدس بدانیم» مورد ۱۰ است و در گروه قداست و ماندگاری (۹ تا ۱۲) قرار دارد، نه بزرگی کار.",
            shortcutTechnique = "این گروه‌بندی ابزار حفظ کردن در درس اپ است، نه تقسیم‌بندی خود کتاب."
        )
        )
    )
    private fun p_qaraati_ch2(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_qaraati_ch2",
        year = 1406,
        title = "آزمون فصل‌به‌فصل مهارت معلمی قرائتی — فصل دوم: صفات معلم (۳۳ صفت) (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 18,
        description = "تمرین تألیفی (غیررسمی) — ۱۸ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: فصل دوم: صفات معلم (۳۳ صفت).",
        subjectTimings = listOf(
            SubjectTimingInfo("تعلیم و تربیت اسلامی", 18, 18, 60, "۱۸ دقیقه برای ۱۸ سؤال — هر سؤال حدود ۶۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "عنوان فصل دوم کتاب مهارت معلمی چیست؟",
            options = listOf("صفات معلم", "وظایف معلم", "ارزش و امتیاز کار معلمی", "آداب کلاس‌داری"),
            correctOptionIndex = 0,
            zeroLevelSolution = "فصل دوم «صفات معلم» است و ۳۳ صفت دارد.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "فصل دوم کتاب مهارت معلمی چند صفت را برمی‌شمارد؟",
            options = listOf("۱۲", "۳۴", "۳۳", "۲۸"),
            correctOptionIndex = 2,
            zeroLevelSolution = "فصل دوم ۳۳ صفت دارد.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "نخستین صفت معلم در فصل دوم کدام است؟",
            options = listOf("سعه صدر", "سوز و حرص", "مخلص", "صبور"),
            correctOptionIndex = 1,
            zeroLevelSolution = "صفت ۱: سوز و حرص (دل‌سوزی و اشتیاق سوزان برای هدایت مردم)؛ سعه صدر صفت دوم است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "کدام گزینه صفت (فصل دوم) است، نه وظیفه (فصل سوم)؟",
            options = listOf("پاسخ به شبهات", "ایجاد انگیزه", "هجرت", "سعه صدر"),
            correctOptionIndex = 3,
            zeroLevelSolution = "سعه صدر یک ویژگی است؛ پاسخ به شبهات، ایجاد انگیزه و هجرت کارهایی‌اند که معلم انجام می‌دهد (وظایف فصل سوم).",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "معلمی که حرف تند و مخالف شاگرد را بدون از کوره در رفتن تحمل می‌کند، کدام صفت را نشان می‌دهد؟",
            options = listOf("صبور", "باظرفیت", "سعه صدر", "منضبط"),
            correctOptionIndex = 2,
            zeroLevelSolution = "در درس اپ: سعه صدر برای تحمل حرف مخالف، صبور برای کندی یادگیری و باظرفیت برای فشار و سختی.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "معلمی که برای دانش‌آموزی که دیر یاد می‌گیرد بارها با حوصله توضیح می‌دهد، بیشتر کدام صفت را نشان می‌دهد؟",
            options = listOf("صبور", "سعه صدر", "صراحت لهجه", "بی‌تکلف"),
            correctOptionIndex = 0,
            zeroLevelSolution = "صبر در برابر کندی یادگیری شاگرد مصداق صفت «صبور» است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "تفاوت «منصف» و «عادل» در درس اپ چیست؟",
            options = listOf("هر دو دقیقاً یک معنا دارند.", "منصف درباره نظم است و عادل درباره ظاهر.", "عادل وظیفه است و منصف صفت.", "منصف بیشتر درباره قضاوت است و عادل درباره رفتار بی‌تبعیض با همه."),
            correctOptionIndex = 3,
            zeroLevelSolution = "منصف یعنی هنگام داوری حق را به صاحبش بدهد؛ عادل یعنی در رفتار روزمره با همه یکسان و بی‌تبعیض باشد. هر دو صفت فصل دوم‌اند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "«کار را فقط برای رضای خدا انجام دهد، نه برای تعریف و تمجید» تعریف کدام صفت است؟",
            options = listOf("متواضع", "مخلص", "توکل", "مردمی"),
            correctOptionIndex = 1,
            zeroLevelSolution = "مخلص درباره نیت است؛ متواضع درباره رفتار فروتنانه با دیگران.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "صفت «خود را فارغ‌التحصیل نداند» یعنی چه؟",
            options = listOf("همیشه خود را شاگرد بداند و از یادگیری دست نکشد.", "پس از دانش‌آموختگی دیگر درس نخواند.", "مدرک تحصیلی را مهم نداند.", "در مراسم دانش‌آموختگی شرکت نکند."),
            correctOptionIndex = 0,
            zeroLevelSolution = "یعنی هیچ‌وقت نگوید همه‌چیز را یاد گرفته‌ام؛ همیشه خود را شاگرد بداند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "کدام گزینه از صفات فصل دوم نیست؟",
            options = listOf("دردآشنا", "حامی محرومان", "دشمن‌شناسی", "بانشاط"),
            correctOptionIndex = 2,
            zeroLevelSolution = "دشمن‌شناسی وظیفه ۲۷ فصل سوم است؛ دردآشنا، حامی محرومان و بانشاط از صفات فصل دوم‌اند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "«دنبال وظیفه‌اش باشد، نه دنبال نتیجه و پاداش» تعریف کدام صفت است؟",
            options = listOf("عزم قوی", "تکلیف‌گرا", "واقع‌گرا", "منضبط"),
            correctOptionIndex = 1,
            zeroLevelSolution = "تکلیف‌گرا یعنی انجام وظیفه را ملاک بداند، نه نتیجه را.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "تفاوت «باشهامت»، «اعتماد به نفس» و «عزم قوی» در درس اپ کدام است؟",
            options = listOf("هر سه درباره ظاهر آراسته‌اند.", "هر سه وظیفه‌های فصل سوم‌اند.", "شهامت درباره نظم، اعتماد به نفس درباره نشاط و عزم درباره عدالت", "شهامت درباره گفتن حق، اعتماد به نفس درباره باور به توانایی خود و عزم درباره ادامه دادن تصمیم"),
            correctOptionIndex = 3,
            zeroLevelSolution = "درس اپ این سه صفت را با همین سه معیار از هم جدا می‌کند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "«آماده پاسخگویی» و «پاسخ به شبهات» به‌ترتیب مربوط به کدام فصل‌اند؟",
            options = listOf("فصل سوم ـ فصل دوم", "هر دو فصل دوم", "فصل دوم (صفت) ـ فصل سوم (وظیفه)", "هر دو فصل سوم"),
            correctOptionIndex = 2,
            zeroLevelSolution = "آماده پاسخگویی ویژگی معلم است (صفت ۱۹) و پاسخ به شبهات کاری که باید انجام دهد (وظیفه ۷).",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "معلمی که دلش برای شاگردان خودش می‌سوزد و به فکر آن‌هاست، کدام صفت را دارد؟",
            options = listOf("دلسوز شاگردان", "دردآشنا", "حامی محرومان", "مردمی"),
            correctOptionIndex = 0,
            zeroLevelSolution = "دلسوز شاگردان درباره شاگرد است؛ دردآشنا درباره فهم درد جامعه و حامی محرومان درباره کمک عملی به محرومان.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "کدام صفت به معنای «سینه گشاد و تحمل بالا» است؟",
            options = listOf("بی‌تکلف", "بصیرت", "توکل", "سعه صدر"),
            correctOptionIndex = 3,
            zeroLevelSolution = "سعه صدر یعنی گشادگی سینه و تحمل حرف‌ها و رفتارهای ناخوشایند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_16",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "«بی‌تکلف» در فهرست صفات یعنی:",
            options = listOf("هیچ تکلیفی به شاگرد ندهد.", "ساده رفتار کند و خود را نگیرد.", "کلاس را بدون برنامه اداره کند.", "از وسایل آموزشی استفاده نکند."),
            correctOptionIndex = 1,
            zeroLevelSolution = "بی‌تکلف یعنی ساده و بدون تشریفات؛ ربطی به تکلیف درسی ندارد (دام لفظی).",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_17",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "کدام گروه سه‌تایی همه از صفات فصل دوم‌اند؟",
            options = listOf("توکل، بانشاط، عادل", "توکل، هجرت، عادل", "بانشاط، انتقادپذیری، صبور", "عادل، توطئه‌شناسی، منصف"),
            correctOptionIndex = 0,
            zeroLevelSolution = "هجرت، انتقادپذیری و توطئه‌شناسی وظیفه‌های فصل سوم‌اند؛ توکل، بانشاط و عادل صفات ۳۲، ۳۳ و ۳۰ هستند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch2_18",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل دوم: صفات معلم (۳۳ صفت)",
            questionText = "«به پست و مقام دلبسته نباشد» در کدام گروه حفظی درس اپ قرار دارد؟",
            options = listOf("دانش و آمادگی", "ایمان و عدالت و نشاط", "ظاهر و اخلاق (صفات ۱۴ تا ۱۸)", "رابطه با مردم"),
            correctOptionIndex = 2,
            zeroLevelSolution = "این صفت شماره ۱۸ است و در گروه سوم (ظاهر و اخلاق) آمده است.",
            shortcutTechnique = "گروه‌بندی شش‌گانه ابزار حفظی درس اپ است."
        )
        )
    )
    private fun p_qaraati_ch3(): PastKonkoorExamPaper = PastKonkoorExamPaper(
        id = "farh_auth_qaraati_ch3",
        year = 1406,
        title = "آزمون فصل‌به‌فصل مهارت معلمی قرائتی — فصل سوم: وظایف معلم (۳۴ وظیفه) (تمرین تألیفی)",
        sessionTitle = "تمرین تألیفی فرهنگیان",
        badge = "تمرین تألیفی فرهنگیان",
        bookletNumber = 3,
        isFarhangianSpecial = true,
        totalTimeMinutes = 18,
        description = "تمرین تألیفی (غیررسمی) — ۱۸ سؤال با کلید و پاسخ تشریحی؛ سؤال رسمی سازمان سنجش نیست. موضوع: فصل سوم: وظایف معلم (۳۴ وظیفه).",
        subjectTimings = listOf(
            SubjectTimingInfo("تعلیم و تربیت اسلامی", 18, 18, 60, "۱۸ دقیقه برای ۱۸ سؤال — هر سؤال حدود ۶۰ ثانیه (زمان‌بندی آزمون اصلی)")
        ),
        questions = listOf(
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_01",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "عنوان فصل سوم کتاب مهارت معلمی چیست؟",
            options = listOf("وظایف معلم", "صفات معلم", "ارزش و امتیاز کار معلمی", "مدیریت مدرسه"),
            correctOptionIndex = 0,
            zeroLevelSolution = "فصل سوم «وظایف معلم» است و ۳۴ وظیفه دارد.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_02",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "فصل سوم چند وظیفه برای معلم برمی‌شمارد؟",
            options = listOf("۳۳", "۱۲", "۳۴", "۴۰"),
            correctOptionIndex = 2,
            zeroLevelSolution = "فصل سوم ۳۴ وظیفه دارد.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_03",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "نخستین وظیفه معلم در فصل سوم کدام است؟",
            options = listOf("عملی بودن درس‌ها", "آغاز کار با نام خدای متعال", "ایجاد انگیزه", "پاسخ به شبهات"),
            correctOptionIndex = 1,
            zeroLevelSolution = "وظیفه ۱: آغاز کار با نام خدای متعال.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_04",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "معلمی که چیزی را نمی‌داند و صادقانه می‌گوید «نمی‌دانم»، کدام وظیفه را انجام داده است؟",
            options = listOf("انتقادپذیری", "داشتن حکمت", "جبران کمبودها", "شهامت در گفتن «نمی‌دانم»"),
            correctOptionIndex = 3,
            zeroLevelSolution = "وظیفه ۳: شهامت در گفتن نمی‌دانم.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_05",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "«سنت‌پذیر و نوپذیر بودن» یعنی:",
            options = listOf("فقط به سنت‌ها پایبند باشد.", "همه سنت‌ها را کنار بگذارد.", "سنت‌های خوب گذشته را بپذیرد و نوآوری‌های خوب را هم قبول کند.", "هر روش تازه‌ای را بدون سنجش بپذیرد."),
            correctOptionIndex = 2,
            zeroLevelSolution = "وظیفه ۴ تعادل میان سنت خوب و نوآوری خوب است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_06",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "معلمی قبل از تصمیم درباره زمان امتحان، نظر دانش‌آموزان را می‌پرسد. این کدام وظیفه است؟",
            options = listOf("نظرخواهی و مشورت", "دادن فرصت تحقیق به مخالف", "انتقادپذیری", "ارتباط‌های خصوصی و چهره‌به‌چهره"),
            correctOptionIndex = 0,
            zeroLevelSolution = "مشورت پیش از تصمیم است؛ فرصت به مخالف پس از مخالفت؛ انتقادپذیری پذیرفتن انتقاد.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_07",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "دانش‌آموزی با نظر معلم مخالف است و معلم به او فرصت می‌دهد دلیل و منبع بیاورد. این کدام وظیفه است؟",
            options = listOf("نظرخواهی و مشورت", "پاسخ به شبهات", "هجرت", "دادن فرصت تحقیق به مخالف"),
            correctOptionIndex = 3,
            zeroLevelSolution = "وظیفه ۱۸: به مخالف فرصت بدهد تحقیق کند و دلیل بیاورد.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_08",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "کدام وظیفه به «شناختن نقشه‌های پنهان دشمن» اشاره دارد؟",
            options = listOf("دشمن‌شناسی", "توطئه‌شناسی", "جدی گرفتن هشدارها", "داشتن حکمت"),
            correctOptionIndex = 1,
            zeroLevelSolution = "توطئه‌شناسی درباره نقشه است؛ دشمن‌شناسی درباره شخص دشمن؛ جدی گرفتن هشدار درباره واکنش.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_09",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "«قالب‌سازی نه قالب‌پذیر» یعنی:",
            options = listOf("خودش قالب و الگو بسازد و مقلد صرف دیگران نباشد.", "از هیچ قالب و قاعده‌ای پیروی نکند.", "فقط از کتاب‌های قالبی استفاده کند.", "قالب کلاس را هر روز عوض کند."),
            correctOptionIndex = 0,
            zeroLevelSolution = "وظیفه ۳۲ بر نوآوری و تقلید نکردن تأکید دارد.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_10",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "کدام گزینه از وظایف فصل سوم نیست؟",
            options = listOf("هجرت", "همدردی", "صراحت لهجه", "انتقادپذیری"),
            correctOptionIndex = 2,
            zeroLevelSolution = "صراحت لهجه صفت ۱۰ فصل دوم است؛ هجرت، همدردی و انتقادپذیری وظیفه‌های فصل سوم‌اند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_11",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "معلمی که پس از هر فصل با آزمونک می‌سنجد آموزشش چقدر اثر داشته، کدام وظیفه را انجام می‌دهد؟",
            options = listOf("رعایت استاندارد و تعلیم منطقی", "سنجش مقدار تأثیر آموزش‌ها (خودآزمایی)", "استفاده از همه فرصت‌ها و ظرفیت‌ها", "جدی گرفتن هشدارها"),
            correctOptionIndex = 1,
            zeroLevelSolution = "وظیفه ۲۹: سنجش مقدار تأثیر آموزش‌ها.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_12",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "معلمی که به دانش‌آموز در انتخاب رشته دبیرستان کمک می‌کند، کدام وظیفه را انجام می‌دهد؟",
            options = listOf("توجه به رشد جامع", "ایجاد انگیزه", "توجه به راه‌های دعوت", "هدایت در گرایش و انتخاب رشته"),
            correctOptionIndex = 3,
            zeroLevelSolution = "وظیفه ۱۵: هدایت در گرایش و انتخاب رشته.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_13",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "تفاوت «توجه به رشد جامع» و «جبران کمبودها» چیست؟",
            options = listOf("هر دو یکی‌اند.", "رشد جامع صفت است و جبران کمبودها وظیفه.", "رشد جامع درباره رشد همه‌جانبه است؛ جبران کمبودها درباره پر کردن یک کمبود مشخص.", "رشد جامع فقط درباره درس است."),
            correctOptionIndex = 2,
            zeroLevelSolution = "هر دو وظیفه‌اند ولی دامنه یکی همه‌جانبه و دیگری کمبود مشخص است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_14",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "«آموختن از هر شخص یا هر چیزی» در کدام گروه حفظی درس اپ قرار دارد؟",
            options = listOf("یادگیری مداوم معلم (وظایف ۱۰ تا ۱۳)", "شروع کار", "هوشیاری", "سنجش و روش"),
            correctOptionIndex = 0,
            zeroLevelSolution = "این وظیفه شماره ۱۰ و آغاز گروه سوم (یادگیری مداوم معلم) است.",
            shortcutTechnique = "گروه‌بندی هفت‌گانه ابزار حفظی درس اپ است."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_15",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "معلمی که می‌داند یک شوخی کوچکش در کلاس ممکن است اثر بزرگی بر شاگرد بگذارد، به کدام وظیفه توجه دارد؟",
            options = listOf("امیدوار و امیدبخش", "قاطعیت در راه حق", "اهل ذکر باشد", "توجه به آثار جنبی رفتار"),
            correctOptionIndex = 3,
            zeroLevelSolution = "وظیفه ۱۹: توجه به آثار جانبی رفتار معلم.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_16",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "کدام وظیفه یعنی «سخن و کار درست در جای درست»؟",
            options = listOf("رعایت استاندارد و تعلیم منطقی", "داشتن حکمت", "عملی بودن درس‌ها", "جدی گرفتن هشدارها"),
            correctOptionIndex = 1,
            zeroLevelSolution = "حکمت یعنی هر حرفی را در جای خودش زدن (وظیفه ۲۴).",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_17",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "کدام گروه سه‌تایی همه از وظایف فصل سوم‌اند؟",
            options = listOf("هجرت، همدردی، انتقادپذیری", "هجرت، سعه صدر، همدردی", "توکل، دشمن‌شناسی، انتقادپذیری", "صبور، ایجاد انگیزه، هجرت"),
            correctOptionIndex = 0,
            zeroLevelSolution = "سعه صدر، توکل و صبور صفت‌های فصل دوم‌اند.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        ),
        QuizQuestionItem(
            id = "farh_auth_qaraati_ch3_18",
            subjectId = "farhangian",
            difficultyTag = "تمرین تألیفی فرهنگیان — مهارت معلمی قرائتی، فصل سوم: وظایف معلم (۳۴ وظیفه)",
            questionText = "آخرین وظیفه (وظیفه ۳۴) فصل سوم کدام است؟",
            options = listOf("آشنایی با مشکلات دیگران", "قالب‌سازی نه قالب‌پذیر", "آشنایی با فرهنگ و گویش مخاطبان", "آغاز کار با نام خدای متعال"),
            correctOptionIndex = 2,
            zeroLevelSolution = "وظیفه ۳۳ آشنایی با مشکلات دیگران و وظیفه ۳۴ آشنایی با فرهنگ و گویش مخاطبان است.",
            shortcutTechnique = "عنوان فصل‌ها را مرز بگذار: فصل ۱ = ارزش و امتیاز (۱۲ مورد)، فصل ۲ = صفات (۳۳)، فصل ۳ = وظایف (۳۴)."
        )
        )
    )
    val papers: List<PastKonkoorExamPaper> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        listOf(p_housh_seq_1(), p_housh_seq_2(), p_housh_verbal(), p_housh_logic_1(), p_housh_logic_2(), p_housh_reading(), p_housh_argument(), p_housh_situational(), p_housh_figural(), p_housh_visual_1(), p_housh_visual_2(), p_teaching_1(), p_teaching_2(), p_qaraati_ch1(), p_qaraati_ch2(), p_qaraati_ch3())
    }

    /** همهٔ سؤال‌ها برای بانک تست موضوعی فرهنگیان (شناسه‌ها با پیشوند bank_ تا با حالت دفترچه قاطی نشوند). */
    val quizQuestions: List<QuizQuestionItem> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        papers.flatMap { p -> p.questions.map { it.copy(id = "bank_" + it.id) } }
    }
}
