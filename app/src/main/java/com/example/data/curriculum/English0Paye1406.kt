package com.example.data.curriculum

/**
 * پایه از صفر مطلق — انگلیسی (پیش از Vision 1): ۹ درس «پایه — تألیفی».
 * دانش پایهٔ عمومی، نه متن کتاب درسی.
 *
 * این فایل با اسکریپت تولید شده است (متن آیات از متن استاندارد Tanzil «quran-simple» با اعراب کامل؛
 * ترجمهٔ آیات و ساختار درس‌ها مطابق کتاب درسی رسمی). برای اصلاح، دادهٔ منبع را ویرایش و دوباره تولید کنید.
 */
object English0Paye1406 {
    val lessons: List<ZeroLesson> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        listOf(p01(), p02(), p03(), p04(), p05(), p06(), p07(), p08(), p09())
    }

    private fun p01(): ZeroLesson = ZeroLesson(
        id = "en1406-00-paye-01-alphabet",
        subjectId = "english",
        orderIndex = 901,
        levelBadge = "🔰 پایه — تألیفی · انگلیسی ۱",
        title = "پایه از صفر انگلیسی ۱ (پیش از Vision 1 دهم): الفبای انگلیسی: ۲۶ حرف، بزرگ و کوچک، نام و صدا",
        subtitle = "یک پله پیش از انگلیسی هفتم: اول ۱۳ حرف (پنج صدادار و هشت بی‌صدای پرکاربرد) و خواندن ده کلمهٔ سه‌حرفی، بعد ۱۳ حرف دیگر؛ هر حرف با شکل بزرگ و کوچک، نام و صدا.",
        estimatedMinutes = 30,
        whyStudentsStruggle = "انگلیسی از چپ به راست نوشته می‌شود و هر حرف «نام» و «صدا»ی جدا دارد؛ قاطی کردن این دو اولین مشکل است.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش",
            simpleExplanation = "🟢 پیش‌نیاز: هیچ! فقط الفبای فارسی را بلد باش.\n🔤 «حرف» یعنی کوچک‌ترین علامت نوشتن؛ مثل «ب» در فارسی و b در انگلیسی.\n🔤 «حرف بزرگ (capital)» یعنی شکل بزرگ حرف که اول اسم‌ها و اول جمله می‌آید؛ مثال: A، B.\n🔤 «حرف کوچک (small)» یعنی شکل معمولی حرف وسط کلمه‌ها؛ مثال: a، b.\n🔤 «کلمه (word)» یعنی چند حرف کنار هم که یک معنی دارند؛ مثال: cat = گربه.\n\nℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از صفر، نه متن کتاب درسی.",
            visualDiagramText = "جهت چپ به راست ⟶ ۲۶ حرف (A–Z) ⟶ بزرگ (اول جمله/اسم) + کوچک",
            memoryTrick = "نام حرف وقتی تنهاست؛ صدا وقتی در کلمه می‌آید."
        ),
            ZeroStep(
            stepNumber = 2,
            title = "جهت نوشتن و ۲۶ حرف",
            simpleExplanation = "انگلیسی از «چپ به راست» نوشته می‌شود (برعکس فارسی) و حرف‌ها در نوشتهٔ چاپی به هم نمی‌چسبند.\n۲۶ حرف را دو گروه کن و اول گروه ۱ را یاد بگیر؛ با همین ۱۳ حرف اولین کلمه‌ها را می‌خوانی (گام ۴).\n(بزرگ/کوچک — نام حرف به فارسی — صدای معمول — مثال)\n\nگروه ۱: پنج صدادار و هشت بی‌صدای پرکاربرد\nA a — «اِی» — صدای «اَ» یا «اِی» — apple (سیب)\nE e — «ای» — «اِ» یا «ای» — egg (تخم‌مرغ)\nI i — «آی» — «ای» یا «آی» — ink (جوهر)، ice (یخ)\nO o — «اُو» — «آ» یا «اُو» — orange (پرتقال)، old (پیر)\nU u — «یو» — «اَ» یا «یو» — up (بالا)، use (استفاده کردن)\nB b — «بی» — «ب» — book (کتاب)\nC c — «سی» — «ک» یا «س» — cat (گربه)، city (شهر)\nD d — «دی» — «د» — dog (سگ)\nH h — «اِیچ» — «ه» — hat (کلاه)\nM m — «اِم» — «م» — milk (شیر خوراکی)\nP p — «پی» — «پ» — pen (خودکار)\nS s — «اِس» — «س» یا «ز» — sun (خورشید)\nT t — «تی» — «ت» — tea (چای)\n\nگروه ۲: بعد از گروه ۱\nF f — «اِف» — «ف» — fish (ماهی)\nG g — «جی» — «گ» یا «ج» — go (رفتن)، giraffe (زرافه)\nJ j — «جِی» — «ج» — jam (مربا)\nK k — «کِی» — «ک» — kite (بادبادک)\nL l — «اِل» — «ل» — lion (شیر)\nN n — «اِن» — «ن» — nose (بینی)\nQ q — «کیو» — «کو» (تقریباً همیشه با u: qu) — queen (ملکه)\nR r — «آر» — «ر» — red (قرمز)\nV v — «وی» — «و» (لب پایین زیر دندان) — van (ون)\nW w — «دابِل یو» — «و» (با گرد کردن لب) — water (آب)\nX x — «اِکس» — «کس» — box (جعبه)\nY y — «وای» — «ی» — yes (بله)\nZ z — «زِد» (بریتانیایی) / «زی» (آمریکایی) — «ز» — zoo (باغ‌وحش)\n\nترتیب الفبا همان A تا Z است؛ این گروه‌بندی فقط برای آسان‌تر یاد گرفتن است.",
            visualDiagramText = "گروه ۱: Aa Ee Ii Oo Uu | Bb Cc Dd Hh Mm Pp Ss Tt\nگروه ۲: Ff Gg Jj Kk Ll Nn Qq Rr Vv Ww Xx Yy Zz\nترتیب الفبا: A B C D E F G H I J K L M N O P Q R S T U V W X Y Z",
            memoryTrick = "آهنگ ABC را بخوان تا ترتیب در ذهنت بماند."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "نام حرف ≠ صدای حرف؛ حروف صدادار و بی‌صدا",
            simpleExplanation = "🔤 «نام حرف» یعنی وقتی حرف را تنها می‌خوانی؛ «صدای حرف» یعنی وقتی داخل کلمه است.\nمثال: نام b «بی» است ولی در book فقط «ب» صدا می‌دهد.\n🔤 «حرف صدادار» (vowel) یعنی حرفی که صدای «اَ، اِ، اُ، ای، او» می‌سازد: a, e, i, o, u (و گاهی y).\n🔤 «حرف بی‌صدا» (consonant) یعنی بقیهٔ حرف‌ها: b, c, d, f, ...\nمثال: در cat، حرف a صدادار است و c و t بی‌صدا.\n✍️ حرف بزرگ کجا؟ ۱) اول جمله: My name is Ali. ۲) اول اسم آدم و شهر: Ali, Tehran. ۳) کلمهٔ I (من) همیشه بزرگ است.\n\n🔤 صدادارها = «حرکت‌های پنهان» انگلیسی: در عربی صدای کوتاه را با فتحه، کسره و ضمه روی یا زیر حرف می‌نویسند. انگلیسی چنین علامتی ندارد؛ به‌جایش یکی از پنج حرف a, e, i, o, u میان بی‌صداها می‌نشیند و کار حرکت را می‌کند. در cat حرف a صدای «ک» و «ت» را به هم می‌رساند، همان‌طور که حرکت‌ها در «کَتَبَ» حرف‌ها را به هم می‌رسانند. بقیهٔ ۲۱ حرف بی‌صدا هستند.\nصدای کوتاه هر صدادار در کلمهٔ سه‌حرفی (فقط راهنمای شروع):\na ⟸ صدایی باز بین «آ» و «اَ»: cat، map\ne ⟸ «اِ» کوتاه: pet، bed\ni ⟸ کوتاه‌تر و بسته‌تر از e، نزدیک «ای»ِ خیلی کوتاه: sit\no ⟸ کوتاه و گرد؛ در لهجهٔ آمریکایی نزدیک «آ» و در بریتانیایی نزدیک «اُ»: hot\nu ⟸ کوتاه، نزدیک «آ»ی خیلی کوتاه: cup، bus\n⚠️ این صداها با حرکت‌های فارسی صددرصد یکی نیستند و فرق e و i اول کار ظریف است؛ هر کلمه را از یک فایل صوتی استاندارد بشنو و بلند تکرار کن.",
            visualDiagramText = "صدادار: a e i o u | بی‌صدا: بقیه\nحرکت عربی ـَ ـِ ـُ ≈ صدادار انگلیسی a e i o u",
            memoryTrick = "a e i o u = «پنج صدادار»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "اولین خواندن: کلمه‌های سه‌حرفی با ۱۳ حرف گروه ۱",
            simpleExplanation = "وقتی یک صدادار بین دو بی‌صدا بیاید، درست مثل حرکت عربی میان دو حرف عمل می‌کند: صدا به صدا بگو و به هم بچسبان.\nاین ده کلمه فقط با ۱۳ حرف گروه ۱ ساخته شده‌اند:\ncat ⟸ c «ک» + a + t «ت» = کَت (گربه)\ncap ⟸ c «ک» + a + p «پ» = کَپ (کلاه لبه‌دار)\nmat ⟸ m «م» + a + t «ت» = مَت (پادری)\nmap ⟸ m «م» + a + p «پ» = مَپ (نقشه)\npet ⟸ p «پ» + e + t «ت» = پِت (حیوان خانگی)\nbed ⟸ b «ب» + e + d «د» = بِد (تخت‌خواب)\nsit ⟸ s «س» + i + t «ت» = سیت با «ای»ِ خیلی کوتاه (نشستن)\nhot ⟸ h «ه» + o + t «ت» = هات (داغ)\ncup ⟸ c «ک» + u + p «پ» = کاپ با «آ»ی خیلی کوتاه (فنجان)\nbus ⟸ b «ب» + u + s «س» = باس با «آ»ی خیلی کوتاه (اتوبوس)\n\nقاعدهٔ حرف c: اگر بعد از c یکی از a, o, u بیاید، c صدای «ک» می‌دهد: cat، cap، cup. اگر بعد از آن e یا i بیاید، معمولاً «س» است: city (شهر).",
            visualDiagramText = "بی‌صدا + صدادار + بی‌صدا ⟸ صدای کوتاه: cat, bed, sit, hot, cup\nc + a/o/u ⟸ «ک» (cat, cup) | c + e/i ⟸ «س» (city)",
            memoryTrick = "صدادارِ وسط = «حرکت» کلمه."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "مرور کوتاه امشب: سه قدم",
            simpleExplanation = "پیش از خواب، بی‌نگاه به درس، این سه قدم کوتاه را انجام بده:\n۱) پنج صدادار a, e, i, o, u را با صدای کوتاهشان بلند بگو.\n۲) ده کلمهٔ گام ۴ را بلند بخوان: cat, cap, mat, map, pet, bed, sit, hot, cup, bus.\n۳) قاعدهٔ c را برای خودت توضیح بده: چرا cat با «ک» و city با «س» شروع می‌شود؟\n\nهر جا گیر کردی، همان گام را دوباره بخوان و کلمه را از فایل صوتی بشنو.",
            visualDiagramText = "۱) صدادارها ۲) ده کلمه ۳) قاعدهٔ c",
            memoryTrick = "سه دقیقه پیش از خواب: ۵ صدادار + ۱۰ کلمه + قاعدهٔ c."
        )
        ),
        goldenFormulas = listOf(
            "۲۶ حرف، از چپ به راست.",
            "۵ صدادار: a e i o u.",
            "حرف بزرگ: اول جمله، اول اسم خاص، و I."
        ),
        workedExamples = listOf(
            WorkedExample(
            question = "شکل کوچکِ B، D، G را بنویس.",
            stepByStepSolution = "b، d، g.",
            commonTrapAlert = "b و d را قاطی نکن: شکم b به راست، شکم d به چپ."
        ),
            WorkedExample(
            question = "نام حرف «h» و صدایش در hat چیست؟",
            stepByStepSolution = "نام: «اِیچ»؛ صدا در hat: «ه».",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "در کلمهٔ dog کدام حرف صدادار است؟",
            stepByStepSolution = "o.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کدام نوشتن درست است: «ali is my friend» یا «Ali is my friend»؟",
            stepByStepSolution = "Ali is my friend؛ اول جمله و اسم آدم بزرگ است.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "حرف c در cat و city چه صدایی دارد؟",
            stepByStepSolution = "در cat «ک» (بعد از c حرف a آمده) و در city «س» (بعد از c حرف i آمده). cap و cup هم با «ک» شروع می‌شوند.",
            commonTrapAlert = "c قبل از e و i اغلب «س» است."
        ),
            WorkedExample(
            question = "حرف g در go و giraffe؟",
            stepByStepSolution = "go = «گ»؛ giraffe = «ج».",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کدام حرف تقریباً همیشه با u می‌آید؟",
            stepByStepSolution = "q، مثل queen.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کلمهٔ «من» در انگلیسی چیست و چطور نوشته می‌شود؟",
            stepByStepSolution = "I؛ همیشه با حرف بزرگ.",
            commonTrapAlert = "i کوچک ننویس."
        ),
            WorkedExample(
            question = "حرف‌های صدادار کلمهٔ apple را جدا کن.",
            stepByStepSolution = "a و e.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "۵ حرف بعد از M را به ترتیب بنویس.",
            stepByStepSolution = "N O P Q R.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "این حروف را صدادار و بی‌صدا جدا کن: A, b, E, c, I, m, O, t, U, p",
            stepByStepSolution = "صدادار: A, E, I, O, U. بی‌صدا: b, c, m, t, p.",
            commonTrapAlert = "بزرگ یا کوچک بودن حرف، صدادار بودنش را عوض نمی‌کند."
        ),
            WorkedExample(
            question = "بی‌کمک بخوان: hat، bat، pot.",
            stepByStepSolution = "hat = هَت (کلاه)، bat = بَت (خفاش)، pot = پات (قابلمه).",
            commonTrapAlert = "اول صداها را جدا بگو، بعد به هم بچسبان: h-a-t."
        ),
            WorkedExample(
            question = "۱۳ حرف گروه ۱ را جفت بزرگ و کوچک بنویس.",
            stepByStepSolution = "Aa, Bb, Cc, Dd, Ee, Hh, Ii, Mm, Oo, Pp, Ss, Tt, Uu.",
            commonTrapAlert = "هنگام نوشتن، به‌جای نام حرف، صدایش را بلند بگو."
        ),
            WorkedExample(
            question = "در bed و pet صدادار کدام است و چه صدایی دارد؟",
            stepByStepSolution = "e؛ صدای «اِ» کوتاه: بِد، پِت.",
            commonTrapAlert = "e را در این کلمه‌ها «ای» نخوان."
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام گروه همه «حرف صدادار» است؟",
            options = listOf(
                "a, e, o",
                "b, c, d",
                "m, n, p",
                "s, t, z"
            ),
            correctIndex = 0,
            explanation = "حروف صدادار a, e, i, o, u هستند؛ گروه دوم همه صدادارند."
        ),
        grade = Grade.G10,
        bookTitle = "پایه از صفر مطلق — انگلیسی (پیش از Vision 1)",
        chapterNumber = 0,
        chapterTitle = "🔰 پایه از صفر مطلق (پیش از Vision 1)",
        sectionNumber = 0,
        keyPoints = listOf(
            "۲۶ حرف با شکل بزرگ و کوچک.",
            "نام حرف و صدای حرف.",
            "صدادار و بی‌صدا.",
            "قواعد حرف بزرگ.",
            "۱۳ حرف اول: a e i o u و b c d h m p s t.",
            "صدادارِ میان دو بی‌صدا کار حرکت را می‌کند: cat.",
            "c پیش از a, o, u «ک» است و پیش از e, i معمولاً «س»."
        ),
        examTraps = listOf(
            "b/d و p/q را از هم جدا کن.",
            "🔰 پایه — تألیفی: این درس پیش‌نیاز است و جزء متن کتاب درسی نیست؛ برای کنکور مستقیم سؤال ندارد، ولی بدون آن درس‌های کتاب فهمیده نمی‌شود."
        ),
        glossary = listOf(
            GlossaryItem("letter", "حرف"),
            GlossaryItem("word", "کلمه"),
            GlossaryItem("vowel", "حرف صدادار"),
            GlossaryItem("consonant", "حرف بی‌صدا"),
            GlossaryItem("capital", "حرف بزرگ"),
            GlossaryItem("short vowel", "صدای کوتاهِ صدادار؛ مثل a در cat")
        )
    )

    private fun p02(): ZeroLesson = ZeroLesson(
        id = "en1406-00-paye-02-phonics",
        subjectId = "english",
        orderIndex = 902,
        levelBadge = "🔰 پایه — تألیفی · انگلیسی ۲",
        title = "پایه از صفر انگلیسی ۲ (پیش از Vision 1 دهم): خواندن کلمه‌های ساده: صداهای کوتاه و بلند، ترکیب‌های sh, ch, th",
        subtitle = "یاد می‌گیری کلمه‌های سه‌حرفی (cat، pen، sit) را صدا به صدا بخوانی، e آخر کلمه، و ترکیب‌های پرکاربرد.",
        estimatedMinutes = 30,
        whyStudentsStruggle = "در انگلیسی هر حرف همیشه یک صدا نمی‌دهد؛ ولی چند قاعدهٔ ساده بیشتر کلمه‌های پایه را پوشش می‌دهد.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش",
            simpleExplanation = "🟢 پیش‌نیاز: پایه از صفر انگلیسی ۱ (الفبا).\n🔤 «تلفظ (pronunciation)» یعنی طرز درست گفتن یک کلمه؛ مثال: book را «بوک» می‌گوییم.\n🔤 «هجا (syllable)» یعنی تکه‌ای از کلمه که یک صدای صدادار دارد؛ مثال: ap-ple دو هجا دارد.\n🔤 «ترکیب (digraph)» یعنی دو حرف که با هم یک صدا می‌سازند؛ مثال: sh = «ش».\n\nℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از صفر، نه متن کتاب درسی.",
            visualDiagramText = "صداهای کوتاه + e ساکت ⟵ ترکیب‌ها (sh, ch, th) ⟵ خواندن روان",
            memoryTrick = "در انگلیسی حرف‌ها را تکی نمی‌خوانیم؛ بخش‌بخش و با صدا به هم می‌چسبانیم."
        ),
            ZeroStep(
            stepNumber = 2,
            title = "صداهای کوتاه: کلمه‌های سه‌حرفی",
            simpleExplanation = "وقتی یک حرف صدادار بین دو بی‌صدا باشد، معمولاً صدای «کوتاه» دارد:\na = «اَ» ⟸ cat (کَت، گربه)، bag (بَگ، کیف)، hat (هَت)\ne = «اِ» ⟸ pen (پِن)، bed (بِد، تخت)، red (رِد، قرمز)\ni = «ای کوتاه» ⟸ sit (سیت، نشستن)، big (بیگ، بزرگ)، six (سیکس، شش)\no = «آ» ⟸ hot (هات، داغ)، dog (داگ)، box (باکس)\nu = «اَ» ⟸ sun (سَن)، cup (کَپ، فنجان)، bus (بَس)\nروش خواندن: صدا به صدا بگو و به هم بچسبان: c-a-t ⟸ «ک» + «اَ» + «ت» = «کَت».",
            visualDiagramText = "بی‌صدا + صدادار + بی‌صدا ⟸ صدای کوتاه: cat, pen, sit, hot, sun",
            memoryTrick = "«کت، پن، سیت، هات، سن»"
        ),
            ZeroStep(
            stepNumber = 3,
            title = "e آخر کلمه و صداهای بلند",
            simpleExplanation = "🔤 «e ساکت» (silent e) یعنی e آخر کلمه که خودش خوانده نمی‌شود ولی صدادارِ قبلی را «بلند» می‌کند (همان نام حرف):\ncap (کَپ، کلاه لبه‌دار) ⟸ cape (کِیپ، شنل)\nkit (کیت) ⟸ kite (کایت، بادبادک)\nhop (هاپ، پریدن) ⟸ hope (هُوپ، امید)\ncut (کَت، بریدن) ⟸ cute (کیوت، بامزه)\nدو صدادار کنار هم هم اغلب صدای بلند دارند: ee = «ای» ⟸ see (سی، دیدن)، tree (تری، درخت)؛ oo = «او» ⟸ moon (مون، ماه)، book (بوک).",
            visualDiagramText = "kit ⟸ kite | hop ⟸ hope | ee = ای | oo = او",
            memoryTrick = "e آخر «ساکت ولی جادوگر» است."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "ترکیب‌های مهم و حرف‌های ساکت",
            simpleExplanation = "sh = «ش» ⟸ ship (کشتی)، fish (ماهی)\nch = «چ» ⟸ chair (صندلی)، lunch (ناهار)\nth = صدایی بین «ث/ذ»: نوک زبان بین دندان‌ها ⟸ three (سه)، this (این)، mother (مادر)\nph = «ف» ⟸ phone (تلفن)\nng = «نگ» نرم ⟸ sing (آواز خواندن)، long (بلند)\nwh = «و» ⟸ what (چه)، where (کجا)\nحرف‌های ساکت (نوشته می‌شوند ولی خوانده نمی‌شوند): k در know (نُو، دانستن)، w در write (رایت، نوشتن)، b در climb (کلایم، بالا رفتن)، gh در night (نایت، شب).\nپایانهٔ s: «س» بعد از p,t,k (cats) و «ز» بعد از بقیه (dogs).",
            visualDiagramText = "sh ش | ch چ | th ث/ذ | ph ف | wh و",
            memoryTrick = "know و write: «k و w خوابند»."
        )
        ),
        goldenFormulas = listOf(
            "صدادار بین دو بی‌صدا ⟸ صدای کوتاه.",
            "e آخر ⟸ صدادار قبلی بلند.",
            "sh=ش، ch=چ، th=ث/ذ، ph=ف."
        ),
        workedExamples = listOf(
            WorkedExample(
            question = "bag را صدا به صدا بخوان.",
            stepByStepSolution = "b-a-g ⟸ «ب» + «اَ» + «گ» = «بَگ» (کیف).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "فرق kit و kite در خواندن؟",
            stepByStepSolution = "kit = «کیت»؛ kite = «کایت»؛ e آخر i را بلند کرد.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "fish و chair را بخوان.",
            stepByStepSolution = "«فیش»، «چِر»؛ sh = ش، ch = چ.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "در know کدام حرف خوانده نمی‌شود؟",
            stepByStepSolution = "k؛ تلفظ «نُو».",
            commonTrapAlert = "با no هم‌صداست."
        ),
            WorkedExample(
            question = "three را چطور می‌گوییم؟",
            stepByStepSolution = "نوک زبان بین دندان‌ها: «ثری».",
            commonTrapAlert = "«تری» نگو (tree = درخت)."
        ),
            WorkedExample(
            question = "phone را بخوان.",
            stepByStepSolution = "«فُون»؛ ph = ف و e آخر o را بلند کرده.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "moon و book: oo در هر کدام؟",
            stepByStepSolution = "moon «مون» (او بلند)؛ book «بوک» (او کوتاه‌تر).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "s آخر cats و dogs چه صدایی دارد؟",
            stepByStepSolution = "cats «کتس»؛ dogs «داگز».",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "hop و hope را معنی کن.",
            stepByStepSolution = "hop = پریدن؛ hope = امید.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کلمهٔ apple چند هجا دارد؟",
            stepByStepSolution = "دو: ap-ple.",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کلمهٔ kite چطور خوانده می‌شود؟",
            options = listOf(
                "کیت",
                "کایت",
                "کیتی",
                "کِت"
            ),
            correctIndex = 1,
            explanation = "e آخر صدادار i را بلند (نام حرف = «آی») می‌کند: «کایت»."
        ),
        grade = Grade.G10,
        bookTitle = "پایه از صفر مطلق — انگلیسی (پیش از Vision 1)",
        chapterNumber = 0,
        chapterTitle = "🔰 پایه از صفر مطلق (پیش از Vision 1)",
        sectionNumber = 0,
        keyPoints = listOf(
            "صداهای کوتاه.",
            "e ساکت.",
            "ترکیب‌ها و حرف‌های ساکت."
        ),
        examTraps = listOf(
            "tree و three را قاطی نکن.",
            "🔰 پایه — تألیفی: این درس پیش‌نیاز است و جزء متن کتاب درسی نیست؛ برای کنکور مستقیم سؤال ندارد، ولی بدون آن درس‌های کتاب فهمیده نمی‌شود."
        ),
        glossary = listOf(
            GlossaryItem("pronunciation", "تلفظ"),
            GlossaryItem("syllable", "هجا"),
            GlossaryItem("silent", "ساکت")
        )
    )

    private fun p03(): ZeroLesson = ZeroLesson(
        id = "en1406-00-paye-03-grammar-terms",
        subjectId = "english",
        orderIndex = 903,
        levelBadge = "🔰 پایه — تألیفی · انگلیسی ۳",
        title = "پایه از صفر انگلیسی ۳ (پیش از Vision 1 دهم): کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان",
        subtitle = "قبل از هر قاعده‌ای باید بدانی «فعل» و «فاعل» یعنی چه. همه با مثال فارسی و انگلیسی کنار هم.",
        estimatedMinutes = 30,
        whyStudentsStruggle = "کتاب Vision می‌گوید «فعل را به گذشته ببر» یا «فاعل جمع است»؛ اگر این کلمه‌ها را ندانی، هیچ قاعده‌ای را نمی‌فهمی.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش",
            simpleExplanation = "🟢 پیش‌نیاز: پایه از صفر انگلیسی ۱ و ۲.\n🔤 «دستور زبان (grammar)» یعنی قانون‌های ساختن جمله؛ مثل قانون بازی.\n🔤 «جمله (sentence)» یعنی چند کلمه که با هم یک پیام کامل می‌سازند؛ مثال: «علی آمد.» / Ali came.\n\nℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از صفر، نه متن کتاب درسی.",
            visualDiagramText = "اجزای جمله: اسم، ضمیر، صفت، فعل، قید ⟵ الگوی S + V + O",
            memoryTrick = "اول نقش کلمه را بشناس، بعد سراغ زمان و گرامر برو."
        ),
            ZeroStep(
            stepNumber = 2,
            title = "اسم، ضمیر، صفت",
            simpleExplanation = "🔤 اسم (noun) = کلمه‌ای که نام آدم، حیوان، چیز، جا یا مفهوم است. ⟸ Ali، cat (گربه)، book (کتاب)، Tehran، love (عشق).\n🔤 ضمیر (pronoun) = کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود. ⟸ «علی آمد. او خسته بود.» / Ali came. He was tired. (He = او)\n🔤 صفت (adjective) = کلمه‌ای که حالت و ویژگی اسم را می‌گوید. ⟸ big (بزرگ)، red (قرمز)، happy (خوشحال): a big cat = یک گربهٔ بزرگ.\n⚠️ در انگلیسی صفت «قبل» از اسم می‌آید: a red car (یک ماشینِ قرمز)، نه a car red.",
            visualDiagramText = "اسم = نام | ضمیر = جانشین اسم | صفت = ویژگی اسم (قبل از اسم)",
            memoryTrick = "صفت انگلیسی «جلوتر» می‌ایستد."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "فعل، فاعل، مفعول",
            simpleExplanation = "🔤 فعل (verb) = کلمه‌ای که «کار» یا «حالت» را نشان می‌دهد. ⟸ eat (خوردن)، go (رفتن)، read (خواندن)، be (بودن).\n🔤 فاعل (subject) = کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. ⟸ «مریم کتاب می‌خواند» ⟸ فاعل: مریم. / Maryam reads a book. ⟸ subject: Maryam.\n🔤 مفعول (object) = چیزی یا کسی که کار روی آن انجام می‌شود. ⟸ در همان جمله: «کتاب» / a book.\nسؤال جادویی برای پیدا کردن: «چه کسی ...؟» ⟸ فاعل؛ «چه چیزی را ...؟» ⟸ مفعول.",
            visualDiagramText = "فاعل (کننده) ⟸ فعل (کار) ⟸ مفعول (کار روی آن)",
            memoryTrick = "«کی؟» = فاعل؛ «چی را؟» = مفعول."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "ترتیب کلمه‌ها: فارسی SOV، انگلیسی SVO",
            simpleExplanation = "فارسی: فاعل + مفعول + فعل ⟸ «من سیب می‌خورم.» (فعل آخر)\nانگلیسی: فاعل + فعل + مفعول ⟸ I eat an apple. (فعل وسط)\n🔤 S = subject (فاعل)، V = verb (فعل)، O = object (مفعول).\nمثال‌ها:\n• She likes music. ⟸ او موسیقی دوست دارد.\n• We play football. ⟸ ما فوتبال بازی می‌کنیم.\n• Reza reads the book. ⟸ رضا کتاب را می‌خواند.\nجای «کجا» و «کی» معمولاً آخر جمله است: I study English at home every day. (من هر روز در خانه انگلیسی می‌خوانم.)",
            visualDiagramText = "فارسی: S O V | انگلیسی: S V O (+ جا + زمان)",
            memoryTrick = "انگلیسی: «کی + کار + چی»."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "قید و زمان (tense)",
            simpleExplanation = "🔤 قید (adverb) = کلمه‌ای که چگونگی، زمان یا مکانِ کار را می‌گوید. ⟸ quickly (سریع)، today (امروز)، here (اینجا): He runs quickly.\n🔤 زمان فعل (tense) = شکلی از فعل که نشان می‌دهد کار کی انجام شده: گذشته، حال، آینده.\n • حال: I play. (بازی می‌کنم)\n • گذشته: I played. (بازی کردم)\n • آینده: I will play. (بازی خواهم کرد)\n🔤 حرف اضافه (preposition) = کلمهٔ کوچکی که رابطهٔ جا یا زمان را می‌گوید: in (در)، on (روی)، at (در/سرِ)، under (زیر).\n🔤 حرف تعریف (article) = a/an (یک) و the (آن/همان) که قبل از اسم می‌آیند (درس ۵).",
            visualDiagramText = "گذشته ⟵ حال ⟵ آینده: played / play / will play",
            memoryTrick = "قید کار را توضیح می‌دهد؛ زمان (tense) یعنی گذشته، حال یا آینده."
        )
        ),
        goldenFormulas = listOf(
            "اسم، ضمیر، صفت، فعل، قید، حرف اضافه.",
            "فاعل = کننده؛ مفعول = کار روی آن.",
            "انگلیسی: S + V + O؛ فارسی: S + O + V.",
            "زمان فعل: گذشته، حال، آینده."
        ),
        workedExamples = listOf(
            WorkedExample(
            question = "در Sara drinks milk فاعل، فعل و مفعول کدام است؟",
            stepByStepSolution = "فاعل Sara، فعل drinks، مفعول milk.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "«ما غذا می‌خوریم» را با ترتیب انگلیسی بنویس.",
            stepByStepSolution = "We eat food. (فاعل + فعل + مفعول)",
            commonTrapAlert = "We food eat غلط است."
        ),
            WorkedExample(
            question = "در a happy boy کدام صفت است؟",
            stepByStepSolution = "happy.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کدام کلمه فعل است: book, run, blue؟",
            stepByStepSolution = "run (دویدن).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "ضمیرِ جانشینِ «Ali» و «Maryam» چیست؟",
            stepByStepSolution = "Ali ⟸ he؛ Maryam ⟸ she.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "در He speaks slowly قید کدام است؟",
            stepByStepSolution = "slowly (آهسته).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "زمان I played را بگو.",
            stepByStepSolution = "گذشته.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کدام درست است: a car red یا a red car؟",
            stepByStepSolution = "a red car؛ صفت قبل از اسم.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "در The cat is under the table حرف اضافه؟",
            stepByStepSolution = "under (زیر).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "«رضا هر روز در مدرسه فوتبال بازی می‌کند» را مرتب کن.",
            stepByStepSolution = "Reza plays football at school every day.",
            commonTrapAlert = "جا قبل از زمان."
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "در جملهٔ «Ali reads a book» مفعول کدام است؟",
            options = listOf(
                "Ali",
                "reads",
                "a book",
                "هیچ‌کدام"
            ),
            correctIndex = 2,
            explanation = "مفعول چیزی است که کار روی آن انجام می‌شود: a book. Ali فاعل و reads فعل است."
        ),
        grade = Grade.G10,
        bookTitle = "پایه از صفر مطلق — انگلیسی (پیش از Vision 1)",
        chapterNumber = 0,
        chapterTitle = "🔰 پایه از صفر مطلق (پیش از Vision 1)",
        sectionNumber = 0,
        keyPoints = listOf(
            "اجزای کلام.",
            "فاعل، فعل، مفعول.",
            "SVO.",
            "زمان‌ها."
        ),
        examTraps = listOf(
            "فعل انگلیسی وسط جمله است، نه آخر.",
            "🔰 پایه — تألیفی: این درس پیش‌نیاز است و جزء متن کتاب درسی نیست؛ برای کنکور مستقیم سؤال ندارد، ولی بدون آن درس‌های کتاب فهمیده نمی‌شود."
        ),
        glossary = listOf(
            GlossaryItem("noun", "اسم"),
            GlossaryItem("verb", "فعل"),
            GlossaryItem("subject", "فاعل"),
            GlossaryItem("object", "مفعول"),
            GlossaryItem("adjective", "صفت"),
            GlossaryItem("adverb", "قید"),
            GlossaryItem("tense", "زمان فعل")
        )
    )

    private fun p04(): ZeroLesson = ZeroLesson(
        id = "en1406-00-paye-04-pronouns-be",
        subjectId = "english",
        orderIndex = 904,
        levelBadge = "🔰 پایه — تألیفی · انگلیسی ۴",
        title = "پایه از صفر انگلیسی ۴ (پیش از Vision 1 دهم): ضمیرها و فعل to be (am / is / are، was / were)",
        subtitle = "هفت ضمیر فاعلی، صفت‌های ملکی (my, your, ...) و فعل «بودن» در حال و گذشته؛ با منفی و سؤالی.",
        estimatedMinutes = 30,
        whyStudentsStruggle = "to be پرکاربردترین فعل انگلیسی است و شکلش با فاعل عوض می‌شود؛ بدون آن هیچ جملهٔ ساده‌ای نمی‌سازی.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش",
            simpleExplanation = "🟢 پیش‌نیاز: پایه از صفر انگلیسی ۳ (فاعل، فعل، ضمیر، صفت).\n🔤 «مفرد (singular)» یعنی یکی؛ مثال: a cat.\n🔤 «جمع (plural)» یعنی بیش از یکی؛ مثال: cats.\n🔤 «شخص» یعنی گوینده (من/ما)، شنونده (تو/شما) یا غایب (او/آن‌ها).\n\nℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از صفر، نه متن کتاب درسی.",
            visualDiagramText = "۷ ضمیر فاعلی + صفت ملکی ⟵ فعل بودن (am/is/are و was/were)",
            memoryTrick = "همیشه اول بپرس فاعل کیست (تکی یا جمع؟)، بعد شکل درست to be را بگذار."
        ),
            ZeroStep(
            stepNumber = 2,
            title = "ضمیرهای فاعلی و ملکی",
            simpleExplanation = "ضمیر فاعلی (جای فاعل) ⟸ صفت ملکی (مالِ ...، قبل از اسم):\nI (من) ⟸ my (ـَم): my book = کتابم\nyou (تو/شما) ⟸ your: your bag\nhe (او، مرد) ⟸ his: his car\nshe (او، زن) ⟸ her: her name\nit (آن، چیز/حیوان) ⟸ its: its color\nwe (ما) ⟸ our: our school\nthey (آن‌ها) ⟸ their: their house\nضمیر مفعولی (بعد از فعل): me, you, him, her, it, us, them ⟸ He helps me. (او به من کمک می‌کند.)\n📘 درس ۱ انگلیسی هفتم (Prospect 1) با همین ضمیرها و to be شروع می‌شود: I am Ali. / My name is Ali. بعد از این درس، آمادهٔ آن هستی.",
            visualDiagramText = "I/my/me | you/your/you | he/his/him | she/her/her | it/its/it | we/our/us | they/their/them",
            memoryTrick = "فارسی یک «او» دارد؛ انگلیسی دو تا: he و she."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "to be در حال: am / is / are",
            simpleExplanation = "🔤 to be = فعل «بودن/هستن» (مثل «ـَم، ـه، ـند» آخر جملهٔ فارسی).\nI am (هستم) ⟸ I am a student. (من دانش‌آموزم.)\nhe / she / it is ⟸ She is happy. (او خوشحال است.)\nyou / we / they are ⟸ We are friends. (ما دوستیم.)\nشکل کوتاه: I'm, he's, she's, it's, you're, we're, they're.\n➖ منفی: بعد از be یک not ⟸ I am not tired. / He isn't here. / They aren't at home.\n❓ سؤالی: be را اول جمله بیاور ⟸ Are you a student? — Yes, I am. / No, I'm not. ⟸ Is she your sister?",
            visualDiagramText = "I ⟸ am | he/she/it ⟸ is | you/we/they ⟸ are",
            memoryTrick = "«اَم، ایز، آر»: من، تک‌نفر، چندنفر."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "to be در گذشته: was / were",
            simpleExplanation = "I / he / she / it ⟸ was ⟸ I was at school yesterday. (دیروز در مدرسه بودم.)\nyou / we / they ⟸ were ⟸ They were happy. (آن‌ها خوشحال بودند.)\n➖ منفی: wasn't / weren't ⟸ It wasn't cold.\n❓ سؤالی: Was he sick? — Yes, he was. / Were you at home? — No, we weren't.\nthere is / there are (هست / هستند، وجود دارد): There is a book on the desk. / There are two cats in the garden. ⟸ گذشته: there was / there were.",
            visualDiagramText = "am/is ⟸ was | are ⟸ were",
            memoryTrick = "«واز» برای تکی، «وِر» برای جمعی و you."
        )
        ),
        goldenFormulas = listOf(
            "I am / he-she-it is / you-we-they are.",
            "was (I, he, she, it) / were (you, we, they).",
            "منفی: + not؛ سؤالی: be اول جمله."
        ),
        workedExamples = listOf(
            WorkedExample(
            question = "جای خالی: She ___ a teacher.",
            stepByStepSolution = "is.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: They ___ at the park yesterday.",
            stepByStepSolution = "were (گذشته، جمع).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "منفی کن: I am hungry.",
            stepByStepSolution = "I am not hungry. / I'm not hungry.",
            commonTrapAlert = "I amn't نداریم."
        ),
            WorkedExample(
            question = "سؤالی کن: He is your brother.",
            stepByStepSolution = "Is he your brother?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: This is ___ book. (کتاب من)",
            stepByStepSolution = "my.",
            commonTrapAlert = "I book غلط است."
        ),
            WorkedExample(
            question = "جای خالی: ___ name is Sara. (اسم او – زن)",
            stepByStepSolution = "Her.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: There ___ three apples.",
            stepByStepSolution = "are (سه تا = جمع).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جواب کوتاه: Were you at home? (بله)",
            stepByStepSolution = "Yes, I was.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "مفعول درست: Help ___. (به ما)",
            stepByStepSolution = "us.",
            commonTrapAlert = "we غلط است."
        ),
            WorkedExample(
            question = "جای خالی: It ___ cold last night.",
            stepByStepSolution = "was.",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام درست است؟",
            options = listOf(
                "They is students.",
                "I are happy.",
                "She are tired.",
                "We are friends."
            ),
            correctIndex = 3,
            explanation = "we با are می‌آید؛ they با are، I با am و she با is."
        ),
        grade = Grade.G10,
        bookTitle = "پایه از صفر مطلق — انگلیسی (پیش از Vision 1)",
        chapterNumber = 0,
        chapterTitle = "🔰 پایه از صفر مطلق (پیش از Vision 1)",
        sectionNumber = 0,
        keyPoints = listOf(
            "ضمیرهای فاعلی/ملکی/مفعولی.",
            "am/is/are.",
            "was/were.",
            "there is/are."
        ),
        examTraps = listOf(
            "his مال مرد، her مال زن.",
            "it's (it is) با its (مالِ آن) فرق دارد.",
            "🔰 پایه — تألیفی: این درس پیش‌نیاز است و جزء متن کتاب درسی نیست؛ برای کنکور مستقیم سؤال ندارد، ولی بدون آن درس‌های کتاب فهمیده نمی‌شود."
        ),
        glossary = listOf(
            GlossaryItem("pronoun", "ضمیر"),
            GlossaryItem("singular", "مفرد"),
            GlossaryItem("plural", "جمع")
        )
    )

    private fun p05(): ZeroLesson = ZeroLesson(
        id = "en1406-00-paye-05-have-articles-plural",
        subjectId = "english",
        orderIndex = 905,
        levelBadge = "🔰 پایه — تألیفی · انگلیسی ۵",
        title = "پایه از صفر انگلیسی ۵ (پیش از Vision 1 دهم): have / has، a / an / the، و جمع بستن اسم",
        subtitle = "داشتن (have/has)، حرف‌های تعریف و ساختن جمع (s, es, ies و جمع‌های بی‌قاعده).",
        estimatedMinutes = 30,
        whyStudentsStruggle = "a و an و the در فارسی معادل دقیق ندارند و جمع‌های بی‌قاعده (child ⟸ children) را باید جدا یاد گرفت.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش",
            simpleExplanation = "🟢 پیش‌نیاز: پایه از صفر انگلیسی ۳ و ۴.\n🔤 «حرف تعریف (article)» یعنی کلمهٔ کوچک قبل از اسم: a/an (یک) و the (آن/همان).\n🔤 «قاعده‌مند» یعنی طبق قانون همیشگی ساخته می‌شود؛ بی‌قاعده = باید جدا حفظ کرد.\n\nℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از صفر، نه متن کتاب درسی.",
            visualDiagramText = "have/has (داشتن) + a/an/the (حرف تعریف) + جمع‌سازی اسم",
            memoryTrick = "به صدای اول کلمه گوش بده نه فقط املا: an برای صدای صدادار است."
        ),
            ZeroStep(
            stepNumber = 2,
            title = "have / has (داشتن)",
            simpleExplanation = "I / you / we / they ⟸ have ⟸ I have a brother. (یک برادر دارم.)\nhe / she / it ⟸ has ⟸ She has a cat.\nگذشته برای همه: had ⟸ We had a test yesterday.\n➖ منفی: don't have / doesn't have ⟸ He doesn't have a car.\n❓ سؤالی: Do you have a pen? / Does she have a phone?",
            visualDiagramText = "I/you/we/they ⟸ have | he/she/it ⟸ has | گذشته ⟸ had",
            memoryTrick = "has برای «تک‌نفرِ سوم» (he, she, it)."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "a / an / the",
            simpleExplanation = "🔤 a = «یک» قبل از کلمه‌ای که با «صدای» بی‌صدا شروع می‌شود ⟸ a book, a car, a university (یونیورسیتی؛ صدای «ی»).\n🔤 an = «یک» قبل از «صدای» صدادار ⟸ an apple, an egg, an hour (h ساکت: «آوِر»).\n🔤 the = «آن/همان»؛ برای چیزی که شنونده می‌داند کدام است یا قبلاً گفته شده ⟸ I have a dog. The dog is black.\nthe برای چیزهای یکتا: the sun, the moon.\nبدون حرف تعریف: اسم جمع یا غیرقابل‌شمارش به معنی کلی ⟸ Cats like milk.",
            visualDiagramText = "a + صدای بی‌صدا | an + صدای صدادار | the = همان مشخص",
            memoryTrick = "«اَن» قبل از «آ، اِ، ای، او»."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "جمع بستن اسم",
            simpleExplanation = "قاعده‌مند:\n۱. بیشتر اسم‌ها + s ⟸ book ⟸ books، cat ⟸ cats\n۲. بعد از s, x, sh, ch, o ⟸ + es ⟸ box ⟸ boxes، bus ⟸ buses، watch ⟸ watches، tomato ⟸ tomatoes\n۳. بی‌صدا + y ⟸ y را ies کن ⟸ baby ⟸ babies، city ⟸ cities (ولی boy ⟸ boys)\n۴. f/fe ⟸ ves ⟸ knife ⟸ knives، leaf ⟸ leaves\nبی‌قاعده (حفظی): man ⟸ men، woman ⟸ women، child ⟸ children، person ⟸ people، tooth ⟸ teeth، foot ⟸ feet، mouse ⟸ mice.\n🔤 قابل‌شمارش = می‌شود شمرد (one apple, two apples)؛ غیرقابل‌شمارش = نمی‌شود شمرد و جمع نمی‌گیرد (water, milk, money, information).",
            visualDiagramText = "+s | +es | y⟸ies | f⟸ves | بی‌قاعده: men, children, people, teeth",
            memoryTrick = "child ⟸ children: «چیلدرِن» حفظی."
        )
        ),
        goldenFormulas = listOf(
            "have / has / had.",
            "a قبل از صدای بی‌صدا، an قبل از صدای صدادار، the برای مشخص.",
            "جمع: s, es, ies, ves + بی‌قاعده‌ها."
        ),
        workedExamples = listOf(
            WorkedExample(
            question = "جای خالی: He ___ two sisters.",
            stepByStepSolution = "has.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: ___ egg, ___ book.",
            stepByStepSolution = "an egg, a book.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: ___ hour.",
            stepByStepSolution = "an (h ساکت: آوِر).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: ___ university.",
            stepByStepSolution = "a (صدای «یو»).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جمع کن: box, baby, knife.",
            stepByStepSolution = "boxes, babies, knives.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جمع کن: child, man, person.",
            stepByStepSolution = "children, men, people.",
            commonTrapAlert = "childs غلط است."
        ),
            WorkedExample(
            question = "منفی کن: She has a bike.",
            stepByStepSolution = "She doesn't have a bike.",
            commonTrapAlert = "She doesn't has غلط است."
        ),
            WorkedExample(
            question = "سؤالی کن: They have a car.",
            stepByStepSolution = "Do they have a car?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "کدام غیرقابل‌شمارش است: apple, water, pen؟",
            stepByStepSolution = "water.",
            commonTrapAlert = "waters نمی‌گوییم (در معنای عادی)."
        ),
            WorkedExample(
            question = "I saw a cat. ___ cat was white.",
            stepByStepSolution = "The (همان گربهٔ گفته‌شده).",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام درست است؟",
            options = listOf(
                "an orange",
                "a apple",
                "an book",
                "a hour"
            ),
            correctIndex = 0,
            explanation = "orange با صدای صدادار شروع می‌شود ⟸ an orange؛ apple و hour هم an می‌گیرند و book با a."
        ),
        grade = Grade.G10,
        bookTitle = "پایه از صفر مطلق — انگلیسی (پیش از Vision 1)",
        chapterNumber = 0,
        chapterTitle = "🔰 پایه از صفر مطلق (پیش از Vision 1)",
        sectionNumber = 0,
        keyPoints = listOf(
            "have/has.",
            "a/an/the.",
            "جمع‌ها.",
            "قابل‌شمارش و غیرقابل‌شمارش."
        ),
        examTraps = listOf(
            "a یا an را «صدا» تعیین می‌کند، نه حرف.",
            "🔰 پایه — تألیفی: این درس پیش‌نیاز است و جزء متن کتاب درسی نیست؛ برای کنکور مستقیم سؤال ندارد، ولی بدون آن درس‌های کتاب فهمیده نمی‌شود."
        ),
        glossary = listOf(
            GlossaryItem("article", "حرف تعریف"),
            GlossaryItem("countable", "قابل‌شمارش"),
            GlossaryItem("uncountable", "غیرقابل‌شمارش")
        )
    )

    private fun p06(): ZeroLesson = ZeroLesson(
        id = "en1406-00-paye-06-simple-present",
        subjectId = "english",
        orderIndex = 906,
        levelBadge = "🔰 پایه — تألیفی · انگلیسی ۶",
        title = "پایه از صفر انگلیسی ۶ (پیش از Vision 1 دهم): زمان حال ساده (Simple Present): کارهای همیشگی، do/does، منفی و سؤالی",
        subtitle = "برای عادت‌ها و حقیقت‌ها؛ s سوم شخص، don't/doesn't، Do/Does و قیدهای تکرار (always, usually, never).",
        estimatedMinutes = 30,
        whyStudentsStruggle = "فراموش کردن s برای he/she/it و آوردن s بعد از does پرتکرارترین خطاهاست.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش",
            simpleExplanation = "🟢 پیش‌نیاز: پایه از صفر انگلیسی ۳ تا ۵.\n🔤 «سوم شخص مفرد» یعنی he, she, it یا یک اسم تکی مثل Ali.\n🔤 «مصدر/شکل ساده (base form)» یعنی شکل اصلی فعل بدون هیچ تغییر؛ مثال: play, go.\n🔤 «فعل کمکی (helping verb)» یعنی فعلی که برای منفی یا سؤالی کردن به فعل اصلی کمک می‌کند؛ مثال: do, does.\n\nℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از صفر، نه متن کتاب درسی.",
            visualDiagramText = "عادت‌ها و حقیقت‌ها ⟵ حال ساده + s سوم شخص + do/does",
            memoryTrick = "s سوم شخص و کمکی does هیچ‌وقت در یک جمله با هم نمی‌نشینند."
        ),
            ZeroStep(
            stepNumber = 2,
            title = "ساخت و کاربرد",
            simpleExplanation = "کاربرد: ۱) عادت و کار تکراری: I get up at 6 every day. ۲) حقیقت همیشگی: Water boils at 100°C.\nساخت: فاعل + شکل ساده فعل ⟸ I / you / we / they play.\n⚠️ he / she / it ⟸ فعل + s ⟸ He plays. She reads. It works.\nقواعد s: go ⟸ goes، watch ⟸ watches، study ⟸ studies، have ⟸ has.",
            visualDiagramText = "I/you/we/they + play | he/she/it + plays",
            memoryTrick = "«او» که آمد، s هم می‌آید."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "منفی و سؤالی با do / does",
            simpleExplanation = "➖ منفی: don't (I, you, we, they) / doesn't (he, she, it) + شکل ساده\nI don't like tea. / She doesn't like tea. (نه doesn't likes!)\n❓ سؤالی: Do / Does + فاعل + شکل ساده؟\nDo you speak English? — Yes, I do. / No, I don't.\nDoes he play football? — Yes, he does. / No, he doesn't.\nسؤال با کلمهٔ پرسشی: Where do you live? (کجا زندگی می‌کنی؟) / What does she want?",
            visualDiagramText = "don't/doesn't + base | Do/Does + S + base ?",
            memoryTrick = "s یا روی فعل است یا روی does، هرگز هر دو."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "قیدهای تکرار و کلمه‌های زمان",
            simpleExplanation = "always (همیشه) ۱۰۰٪ ⟸ usually (معمولاً) ⟸ often (اغلب) ⟸ sometimes (گاهی) ⟸ never (هرگز) ۰٪\nجای آن‌ها: قبل از فعل اصلی، بعد از be ⟸ I usually walk to school. / He is always late.\nنشانه‌های زمان: every day, every week, on Mondays, in the morning.",
            visualDiagramText = "always ⟸ usually ⟸ often ⟸ sometimes ⟸ never",
            memoryTrick = "قید تکرار مثل «چسب پیش از فعل» است، ولی بعد از am/is/are می‌آید."
        )
        ),
        goldenFormulas = listOf(
            "he/she/it ⟸ فعل + s.",
            "منفی: don't/doesn't + شکل ساده.",
            "سؤال: Do/Does + فاعل + شکل ساده."
        ),
        workedExamples = listOf(
            WorkedExample(
            question = "جای خالی: She ___ (watch) TV every night.",
            stepByStepSolution = "watches.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: They ___ (live) in Tabriz.",
            stepByStepSolution = "live.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "منفی کن: He drinks coffee.",
            stepByStepSolution = "He doesn't drink coffee.",
            commonTrapAlert = "doesn't drinks غلط است."
        ),
            WorkedExample(
            question = "سؤالی کن: You like pizza.",
            stepByStepSolution = "Do you like pizza?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جواب کوتاه: Does Ali study English? (بله)",
            stepByStepSolution = "Yes, he does.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای قید: I / always / breakfast / eat.",
            stepByStepSolution = "I always eat breakfast.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "He is late / never ⟸ بنویس.",
            stepByStepSolution = "He is never late. (بعد از be)",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: My father ___ (go) to work by bus.",
            stepByStepSolution = "goes.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "بپرس کجا زندگی می‌کند (او – مرد).",
            stepByStepSolution = "Where does he live?",
            commonTrapAlert = "Where he lives? غلط است."
        ),
            WorkedExample(
            question = "جای خالی: The sun ___ (rise) in the east.",
            stepByStepSolution = "rises (حقیقت همیشگی).",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام درست است؟",
            options = listOf(
                "She don't like milk.",
                "She doesn't like milk.",
                "She doesn't likes milk.",
                "She not like milk."
            ),
            correctIndex = 1,
            explanation = "برای she از doesn't + شکل سادهٔ فعل (like) استفاده می‌کنیم."
        ),
        grade = Grade.G10,
        bookTitle = "پایه از صفر مطلق — انگلیسی (پیش از Vision 1)",
        chapterNumber = 0,
        chapterTitle = "🔰 پایه از صفر مطلق (پیش از Vision 1)",
        sectionNumber = 0,
        keyPoints = listOf(
            "کاربرد حال ساده.",
            "s سوم شخص.",
            "do/does.",
            "قیدهای تکرار."
        ),
        examTraps = listOf(
            "بعد از does فعل s نمی‌گیرد.",
            "🔰 پایه — تألیفی: این درس پیش‌نیاز است و جزء متن کتاب درسی نیست؛ برای کنکور مستقیم سؤال ندارد، ولی بدون آن درس‌های کتاب فهمیده نمی‌شود."
        ),
        glossary = listOf(
            GlossaryItem("simple present", "حال ساده"),
            GlossaryItem("base form", "شکل ساده"),
            GlossaryItem("helping verb", "فعل کمکی")
        )
    )

    private fun p07(): ZeroLesson = ZeroLesson(
        id = "en1406-00-paye-07-simple-past",
        subjectId = "english",
        orderIndex = 907,
        levelBadge = "🔰 پایه — تألیفی · انگلیسی ۷",
        title = "پایه از صفر انگلیسی ۷ (پیش از Vision 1 دهم): زمان گذشتهٔ ساده (Simple Past): ed، فعل‌های بی‌قاعده، did",
        subtitle = "کار تمام‌شده در گذشته؛ فعل‌های باقاعده (ed) و ۲۰ فعل بی‌قاعدهٔ پرکاربرد؛ منفی و سؤالی با did.",
        estimatedMinutes = 30,
        whyStudentsStruggle = "بعد از did فعل به شکل ساده برمی‌گردد (did go، نه did went).",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش",
            simpleExplanation = "🟢 پیش‌نیاز: پایه از صفر انگلیسی ۶ (حال ساده، فعل کمکی).\n🔤 «باقاعده (regular)» یعنی گذشته‌اش با ed ساخته می‌شود؛ مثال: play ⟸ played.\n🔤 «بی‌قاعده (irregular)» یعنی گذشته‌اش شکل جدا دارد و حفظی است؛ مثال: go ⟸ went.\n\nℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از صفر، نه متن کتاب درسی.",
            visualDiagramText = "کار تمام‌شده در گذشته ⟵ +ed یا بی‌قاعده + منفی و سؤالی با did",
            memoryTrick = "هر وقت did وارد جمله شد، فعل دیگر ed یا شکل گذشته نمی‌گیرد."
        ),
            ZeroStep(
            stepNumber = 2,
            title = "ساخت و ed",
            simpleExplanation = "کاربرد: کاری که در گذشته شروع شد و تمام شد: I played football yesterday.\nبرای همهٔ فاعل‌ها یک شکل: I / he / they played.\nقواعد ed: work ⟸ worked، live ⟸ lived (فقط d)، study ⟸ studied (y ⟸ ied)، stop ⟸ stopped (حرف آخر دو تا).\nتلفظ ed: «ت» (worked)، «د» (played)، «اید» بعد از t/d (wanted، needed).\nنشانه‌ها: yesterday, last week, ago (two days ago), in 2020.",
            visualDiagramText = "فعل + ed ⟸ گذشته (برای همه یکی)",
            memoryTrick = "بعد از t و d تلفظِ ed می‌شود «اید» (wanted)؛ بقیه «ت» یا «د»."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "۲۰ فعل بی‌قاعدهٔ پرکاربرد",
            simpleExplanation = "go ⟸ went (رفت) | come ⟸ came (آمد) | see ⟸ saw (دید) | eat ⟸ ate (خورد)\nhave ⟸ had | do ⟸ did | make ⟸ made (ساخت) | take ⟸ took (برد/گرفت)\nget ⟸ got | give ⟸ gave | write ⟸ wrote | read ⟸ read («رِد») \nbuy ⟸ bought | think ⟸ thought | find ⟸ found | say ⟸ said\ntell ⟸ told | know ⟸ knew | run ⟸ ran | drink ⟸ drank",
            visualDiagramText = "go-went | see-saw | eat-ate | buy-bought | write-wrote",
            memoryTrick = "هر روز ۵ تا را بلند بخوان."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "منفی و سؤالی با did",
            simpleExplanation = "➖ منفی: didn't + شکل ساده (برای همه) ⟸ I didn't go. / She didn't eat lunch.\n❓ سؤالی: Did + فاعل + شکل ساده؟ ⟸ Did you see the film? — Yes, I did. / No, I didn't.\nبا کلمهٔ پرسشی: What did you buy? / Where did they go?\n⚠️ گذشتهٔ to be با did ساخته نمی‌شود: Was he there? (نه Did he was).",
            visualDiagramText = "didn't + base | Did + S + base ?",
            memoryTrick = "did که آمد، فعل «ساده» می‌شود."
        )
        ),
        goldenFormulas = listOf(
            "گذشته: فعل + ed یا شکل بی‌قاعده.",
            "منفی: didn't + شکل ساده.",
            "سؤال: Did + فاعل + شکل ساده."
        ),
        workedExamples = listOf(
            WorkedExample(
            question = "گذشته کن: I play tennis.",
            stepByStepSolution = "I played tennis.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "گذشتهٔ study و stop؟",
            stepByStepSolution = "studied، stopped.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: We ___ (go) to Shiraz last year.",
            stepByStepSolution = "went.",
            commonTrapAlert = "goed نداریم."
        ),
            WorkedExample(
            question = "منفی کن: He bought a car.",
            stepByStepSolution = "He didn't buy a car.",
            commonTrapAlert = "didn't bought غلط است."
        ),
            WorkedExample(
            question = "سؤالی کن: They saw the movie.",
            stepByStepSolution = "Did they see the movie?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جواب کوتاه: Did you eat breakfast? (نه)",
            stepByStepSolution = "No, I didn't.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "بپرس دیروز چه نوشتی.",
            stepByStepSolution = "What did you write yesterday?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: She ___ (be) sick last week.",
            stepByStepSolution = "was.",
            commonTrapAlert = "did be نداریم."
        ),
            WorkedExample(
            question = "تلفظ ed در wanted؟",
            stepByStepSolution = "«اید»: وانتید.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "گذشتهٔ think و tell؟",
            stepByStepSolution = "thought، told.",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام درست است؟",
            options = listOf(
                "Did you went home?",
                "Do you went home?",
                "Did you go home?",
                "You did went home?"
            ),
            correctIndex = 2,
            explanation = "سؤال گذشته: Did + فاعل + شکل سادهٔ فعل (go)."
        ),
        grade = Grade.G10,
        bookTitle = "پایه از صفر مطلق — انگلیسی (پیش از Vision 1)",
        chapterNumber = 0,
        chapterTitle = "🔰 پایه از صفر مطلق (پیش از Vision 1)",
        sectionNumber = 0,
        keyPoints = listOf(
            "ed.",
            "بی‌قاعده‌ها.",
            "did."
        ),
        examTraps = listOf(
            "بعد از did و didn't فعل ساده.",
            "🔰 پایه — تألیفی: این درس پیش‌نیاز است و جزء متن کتاب درسی نیست؛ برای کنکور مستقیم سؤال ندارد، ولی بدون آن درس‌های کتاب فهمیده نمی‌شود."
        ),
        glossary = listOf(
            GlossaryItem("simple past", "گذشتهٔ ساده"),
            GlossaryItem("regular", "باقاعده"),
            GlossaryItem("irregular", "بی‌قاعده")
        )
    )

    private fun p08(): ZeroLesson = ZeroLesson(
        id = "en1406-00-paye-08-questions",
        subjectId = "english",
        orderIndex = 908,
        levelBadge = "🔰 پایه — تألیفی · انگلیسی ۸",
        title = "پایه از صفر انگلیسی ۸ (پیش از Vision 1 دهم): ساختن سؤال و جواب: کلمه‌های پرسشی (wh-) و جواب کوتاه",
        subtitle = "what, where, when, who, why, how و how many/much؛ ترتیب سؤال با be و با do/does/did؛ یک جدول برای همه.",
        estimatedMinutes = 30,
        whyStudentsStruggle = "ترتیب کلمه‌ها در سؤال انگلیسی با جملهٔ خبری فرق دارد؛ فارسی فقط لحن را عوض می‌کند.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش",
            simpleExplanation = "🟢 پیش‌نیاز: پایه از صفر انگلیسی ۴، ۶ و ۷.\n🔤 «جملهٔ خبری» یعنی جمله‌ای که خبر می‌دهد: You are a student.\n🔤 «جملهٔ پرسشی» یعنی سؤال: Are you a student?\n🔤 «کلمهٔ پرسشی» یعنی کلمه‌ای که با آن سؤال باز می‌پرسیم: where (کجا).\n\nℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از صفر، نه متن کتاب درسی.",
            visualDiagramText = "Wh + فعل کمکی + فاعل + ... ؟  |  سؤال بله/خیر: کمکی + فاعل",
            memoryTrick = "در سؤال انگلیسی جای فاعل و فعل کمکی برعکس می‌شود."
        ),
            ZeroStep(
            stepNumber = 2,
            title = "کلمه‌های پرسشی",
            simpleExplanation = "what = چه/چی ⟸ What is your name?\nwhere = کجا ⟸ Where do you live?\nwhen = کی (چه زمانی) ⟸ When did you come?\nwho = چه کسی ⟸ Who is that man?\nwhy = چرا ⟸ Why are you sad? — Because ... (چون ...)\nhow = چطور ⟸ How are you? / How do you go to school?\nhow many = چند تا (قابل‌شمارش) ⟸ How many books do you have?\nhow much = چقدر (غیرقابل‌شمارش/قیمت) ⟸ How much water? / How much is it?\nhow old = چند سال ⟸ How old are you? — I'm 17.\nwhich = کدام ⟸ Which color do you like?",
            visualDiagramText = "what چه | where کجا | when کی | who چه کسی | why چرا | how چطور",
            memoryTrick = "who آدم، where جا، when زمان، why دلیل، what چیز."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "فرمول همه‌کارهٔ سؤال",
            simpleExplanation = "کلمهٔ پرسشی + فعل کمکی (am/is/are/was/were یا do/does/did یا will/can) + فاعل + بقیه؟\n• Where + are + you + from? (اهل کجایی؟)\n• What + does + she + do? (شغلش چیست؟)\n• When + did + they + arrive?\n• What + can + you + see?\nسؤال بله/خیر: همان فرمول بدون کلمهٔ پرسشی ⟸ Can you swim? — Yes, I can.\nجواب کوتاه: Yes/No + فاعل + همان فعل کمکی ⟸ Is it cold? — Yes, it is.",
            visualDiagramText = "Wh + فعل کمکی + فاعل + ... ?",
            memoryTrick = "«و-ک-ف»: واژهٔ پرسشی، کمکی، فاعل."
        )
        ),
        goldenFormulas = listOf(
            "Wh + فعل کمکی + فاعل + بقیه؟",
            "how many (شمارش‌پذیر) / how much (ناشمارش‌پذیر).",
            "جواب کوتاه با همان فعل کمکی."
        ),
        workedExamples = listOf(
            WorkedExample(
            question = "سؤال بساز: او کجا کار می‌کند؟ (مرد)",
            stepByStepSolution = "Where does he work?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "سؤال بساز: چند تا برادر داری؟",
            stepByStepSolution = "How many brothers do you have?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "سؤال بساز: این چقدر است (قیمت)؟",
            stepByStepSolution = "How much is this?",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: ___ is your teacher? — Mr. Karimi.",
            stepByStepSolution = "Who.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: ___ did you go to bed? — At 10.",
            stepByStepSolution = "When (یا What time).",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جای خالی: ___ are you late? — Because the bus was late.",
            stepByStepSolution = "Why.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جواب کوتاه: Can she drive? (بله)",
            stepByStepSolution = "Yes, she can.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "اشتباه را پیدا کن: Where you live?",
            stepByStepSolution = "Where do you live? (فعل کمکی جا افتاده)",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "سؤال بساز: چند سالته؟",
            stepByStepSolution = "How old are you?",
            commonTrapAlert = "How many years غلط است."
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام سؤال درست است؟",
            options = listOf(
                "What you want?",
                "What want you?",
                "What does you want?",
                "What do you want?"
            ),
            correctIndex = 3,
            explanation = "Wh + do + فاعل (you) + فعل ساده."
        ),
        grade = Grade.G10,
        bookTitle = "پایه از صفر مطلق — انگلیسی (پیش از Vision 1)",
        chapterNumber = 0,
        chapterTitle = "🔰 پایه از صفر مطلق (پیش از Vision 1)",
        sectionNumber = 0,
        keyPoints = listOf(
            "کلمه‌های پرسشی.",
            "فرمول سؤال.",
            "جواب کوتاه."
        ),
        examTraps = listOf(
            "How many + جمع؛ How much + ناشمارش یا قیمت.",
            "🔰 پایه — تألیفی: این درس پیش‌نیاز است و جزء متن کتاب درسی نیست؛ برای کنکور مستقیم سؤال ندارد، ولی بدون آن درس‌های کتاب فهمیده نمی‌شود."
        ),
        glossary = listOf(
            GlossaryItem("question word", "کلمهٔ پرسشی"),
            GlossaryItem("short answer", "جواب کوتاه")
        )
    )

    private fun p09(): ZeroLesson = ZeroLesson(
        id = "en1406-00-paye-09-basic-vocab",
        subjectId = "english",
        orderIndex = 909,
        levelBadge = "🔰 پایه — تألیفی · انگلیسی ۹",
        title = "پایه از صفر انگلیسی ۹ (پیش از Vision 1 دهم): واژگان پایه: عدد، رنگ، روز و ماه، خانواده، بدن، فعل‌های روزمره، جمله‌های کلاس",
        subtitle = "حدود ۱۵۰ کلمهٔ پایه که Vision 1 فرض می‌کند بلدی؛ دسته‌بندی‌شده با معنی.",
        estimatedMinutes = 30,
        whyStudentsStruggle = "Vision 1 با متن‌های واقعی شروع می‌شود؛ اگر این کلمه‌های پایه را ندانی، هر جمله پر از کلمهٔ ناآشناست.",
        steps = listOf(
            ZeroStep(
            stepNumber = 1,
            title = "اول این‌ها رو بلد باش",
            simpleExplanation = "🟢 پیش‌نیاز: پایه از صفر انگلیسی ۱ و ۲ (برای خواندن کلمه‌ها).\n🔤 «واژگان (vocabulary)» یعنی مجموعهٔ کلمه‌هایی که بلدی.\n\nℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از صفر، نه متن کتاب درسی.",
            visualDiagramText = "عدد و رنگ ⟵ زمان و فصل ⟵ خانواده و خانه ⟵ ۳۰ فعل روزمره",
            memoryTrick = "کلمه را با مثال کوتاه یا تصویر ذهنی حفظ کن، نه فهرست خشک."
        ),
            ZeroStep(
            stepNumber = 2,
            title = "عدد و رنگ",
            simpleExplanation = "۱ one، ۲ two، ۳ three، ۴ four، ۵ five، ۶ six، ۷ seven، ۸ eight، ۹ nine، ۱۰ ten\n۱۱ eleven، ۱۲ twelve، ۱۳ thirteen، ۱۵ fifteen، ۲۰ twenty، ۳۰ thirty، ۱۰۰ a hundred، ۱۰۰۰ a thousand\nترتیبی: first (اول)، second (دوم)، third (سوم)، fourth (چهارم)، fifth (پنجم)\nرنگ‌ها: red قرمز، blue آبی، green سبز، yellow زرد، black سیاه، white سفید، brown قهوه‌ای، orange نارنجی، pink صورتی، gray خاکستری",
            visualDiagramText = "۱–۱۰ اصلی ⟸ first/second/third (ترتیبی) | رنگ‌های پایه",
            memoryTrick = "thirteen (۱۳) با thirty (۳۰) فرق دارد: «تین» = ۱۳ تا ۱۹."
        ),
            ZeroStep(
            stepNumber = 3,
            title = "روز، ماه، فصل، زمان",
            simpleExplanation = "روزها (همیشه با حرف بزرگ): Saturday شنبه، Sunday یکشنبه، Monday دوشنبه، Tuesday سه‌شنبه، Wednesday چهارشنبه، Thursday پنجشنبه، Friday جمعه\nماه‌ها: January، February، March، April، May، June، July، August، September، October، November، December\nفصل‌ها: spring بهار، summer تابستان، fall/autumn پاییز، winter زمستان\nزمان: today امروز، yesterday دیروز، tomorrow فردا، morning صبح، afternoon بعدازظهر، evening عصر، night شب، week هفته، month ماه، year سال",
            visualDiagramText = "۷ روز هفته (با حرف بزرگ) ⟵ ۱۲ ماه ⟵ ۴ فصل ⟵ دیروز/امروز/فردا",
            memoryTrick = "جمعه‌ها و روزهای هفته در انگلیسی همیشه با حرف بزرگ شروع می‌شوند."
        ),
            ZeroStep(
            stepNumber = 4,
            title = "خانواده، بدن، خانه و مدرسه",
            simpleExplanation = "خانواده: father پدر، mother مادر، parents والدین، brother برادر، sister خواهر، son پسر (فرزند)، daughter دختر (فرزند)، grandfather پدربزرگ، grandmother مادربزرگ، uncle عمو/دایی، aunt عمه/خاله، cousin دخترعمو/پسرخاله و...\nبدن: head سر، face صورت، eye چشم، ear گوش، nose بینی، mouth دهان، hand دست، arm بازو، leg پا، foot پا (کف پا)، heart قلب\nخانه: house خانه، room اتاق، kitchen آشپزخانه، door در، window پنجره، table میز، chair صندلی، bed تخت\nمدرسه: school مدرسه، class کلاس، teacher معلم، student دانش‌آموز، book کتاب، notebook دفتر، pen خودکار، pencil مداد، lesson درس",
            visualDiagramText = "خانواده ⟸ اعضای بدن ⟸ اتاق و وسایل خانه ⟸ وسایل مدرسه",
            memoryTrick = "وسایل اطرافت را در خانه و کلاس با نام انگلیسی صدا بزن."
        ),
            ZeroStep(
            stepNumber = 5,
            title = "۳۰ فعل روزمره و جمله‌های کلاس",
            simpleExplanation = "be بودن، have داشتن، do انجام دادن، go رفتن، come آمدن، see دیدن، look نگاه کردن، hear شنیدن، listen گوش دادن، say گفتن، speak صحبت کردن، tell گفتن (به کسی)، ask پرسیدن، answer جواب دادن، read خواندن، write نوشتن، eat خوردن، drink نوشیدن، sleep خوابیدن، get up بیدار شدن، work کار کردن، study درس خواندن، play بازی کردن، like دوست داشتن، want خواستن، need نیاز داشتن، know دانستن، think فکر کردن، help کمک کردن، live زندگی کردن\nجمله‌های کلاس: Hello / Hi (سلام)، Good morning (صبح بخیر)، Goodbye (خداحافظ)، Thank you (ممنون)، Please (لطفاً)، Sorry (ببخشید)، Excuse me (ببخشید، برای جلب توجه)، I don't understand (نمی‌فهمم)، Can you repeat, please? (لطفاً تکرار کنید)، What does ... mean? (... یعنی چه؟)، How do you spell it? (چطور هجی می‌شود؟)",
            visualDiagramText = "کارهای روزانه (go, read, write, study) + جمله‌های آمادهٔ کلاس",
            memoryTrick = "هر روز ۱۰ کلمه + یک جمله با هر کدام."
        )
        ),
        goldenFormulas = listOf(
            "اعداد ۱ تا ۱۰۰ و ترتیبی‌ها.",
            "روزها و ماه‌ها با حرف بزرگ.",
            "۳۰ فعل روزمره."
        ),
        workedExamples = listOf(
            WorkedExample(
            question = "۱۴ و ۴۰ را بنویس.",
            stepByStepSolution = "fourteen، forty.",
            commonTrapAlert = "fourty غلط است."
        ),
            WorkedExample(
            question = "«سومین» به انگلیسی؟",
            stepByStepSolution = "third.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "روزهای آخر هفتهٔ ایران (پنجشنبه و جمعه)؟",
            stepByStepSolution = "Thursday، Friday.",
            commonTrapAlert = "حرف بزرگ."
        ),
            WorkedExample(
            question = "«پدربزرگ» و «مادربزرگ»؟",
            stepByStepSolution = "grandfather، grandmother.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "جمله بساز: من هر روز صبح ساعت ۷ بیدار می‌شوم.",
            stepByStepSolution = "I get up at seven every morning.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "«نمی‌فهمم» در کلاس چه می‌گویی؟",
            stepByStepSolution = "I don't understand.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "معنی kitchen و window؟",
            stepByStepSolution = "آشپزخانه، پنجره.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "فرق say و tell؟",
            stepByStepSolution = "say = گفتن (چیزی)؛ tell = گفتن به کسی: tell me.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "رنگ آسمان و چمن به انگلیسی؟",
            stepByStepSolution = "blue، green.",
            commonTrapAlert = "—"
        ),
            WorkedExample(
            question = "فصل پاییز به دو شکل؟",
            stepByStepSolution = "fall (آمریکایی)، autumn (بریتانیایی).",
            commonTrapAlert = "—"
        )
        ),
        miniCheck = MiniCheckQuestion(
            question = "کدام عدد «سیزده» است؟",
            options = listOf(
                "thirteen",
                "thirty",
                "three",
                "third"
            ),
            correctIndex = 0,
            explanation = "thirteen = ۱۳؛ thirty = ۳۰، three = ۳، third = سوم."
        ),
        grade = Grade.G10,
        bookTitle = "پایه از صفر مطلق — انگلیسی (پیش از Vision 1)",
        chapterNumber = 0,
        chapterTitle = "🔰 پایه از صفر مطلق (پیش از Vision 1)",
        sectionNumber = 0,
        keyPoints = listOf(
            "عدد و رنگ.",
            "زمان.",
            "خانواده، بدن، خانه، مدرسه.",
            "فعل‌های روزمره."
        ),
        examTraps = listOf(
            "-teen (۱۳–۱۹) و -ty (۲۰، ۳۰...) را قاطی نکن.",
            "🔰 پایه — تألیفی: این درس پیش‌نیاز است و جزء متن کتاب درسی نیست؛ برای کنکور مستقیم سؤال ندارد، ولی بدون آن درس‌های کتاب فهمیده نمی‌شود."
        ),
        glossary = listOf(
            GlossaryItem("vocabulary", "واژگان")
        )
    )

}
