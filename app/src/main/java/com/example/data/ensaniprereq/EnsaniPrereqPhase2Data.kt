package com.example.data.ensaniprereq

internal object EnsaniPrereqPhase2Data {
    val stages: List<EnsaniPrereqStage> = listOf(
        // ──────────────────────────────────────────────────────────────────
        // گام ۴ · زبان انگلیسی هفتم تا نهم (ورود مستقیم به Vision 1)
        // ──────────────────────────────────────────────────────────────────
        EnsaniPrereqStage(
            id = "ep_04_english_789",
            order = 4,
            phase = PrereqPhase.MIDDLE_SCHOOL,
            title = "زبان انگلیسی پایهٔ هفتم تا نهم (پل ورود به Vision 1)",
            shortTitle = "زبان ۷ تا ۹",
            targetSubjects = listOf("زبان انگلیسی دهم (Vision 1)", "عمومی کنکور و نهایی"),
            konkoorImpact = "نمرهٔ ۲۰ نهایی دوازدهم و تسلط بر درک متن",
            estimatedDaysLabel = "۲ روز",
            whyMandatory = "کتاب Vision 1 دهم از همان صفحهٔ اول فرض می‌کند شما ضمایر، افعال to be، حال ساده، حال استمراری، گذشتهٔ ساده و ترتیب جمله انگلیسی را در راهنمایی یاد گرفته‌اید.",
            colorHex = 0xFF2563EB,
            relatedZeroTrackId = "english",
            topics = listOf(
                PrereqTopic(
                    id = "ep4_t1",
                    code = "۴.۱",
                    title = "الفبا، صداخوانی ترکیبی (Phonics) و ترتیب جمله S+V+O",
                    sourceGrade = "هفتم",
                    feedsIntoGrade10 = "Vision 1 · Reading & Writing",
                    simpleExplanation = "برعکس فارسی که فعل تهِ جمله می‌آید، در انگلیسی فعل همیشه نفر دوم است! ترتیب طلایی: [فاعل] + [فعل] + [مفعول] + [مکان] + [زمان]. همچنین ترکیب‌های دوحرفی ثابت مثل sh (ش)، ch (چ)، th (ذ/ث)، ph (ف)، oo (او) خواندن کلمات را کاملاً ساده می‌کنند.",
                    goldenFormula = "Subject (کی) + Verb (چکار) + Object (چی) + Place (کجا) + Time (کی)",
                    workedExampleTitle = "جملهٔ «ما هر روز در مدرسه انگلیسی می‌خوانیم» را بساز:",
                    workedExampleSteps = listOf(
                        "فاعل: We | فعل: study | مفعول: English.",
                        "مکان: at school | زمان: every day.",
                        "جملهٔ نهایی: We study English at school every day."
                    ),
                    commonTrap = "در انگلیسی صفت همیشه قبل از اسم می‌آید! می‌گوییم «a big red car» نه «a car big red»!",
                    checkQuestion = "کدام جمله ترتیب صحیح انگلیسی دارد؟",
                    checkOptions = listOf("I football play today.", "I play football at school today.", "Today I at school play football.", "Play I football today."),
                    checkCorrectIndex = 1,
                    checkWhy = "فاعل (I) + فعل (play) + مفعول (football) + مکان (at school) + زمان (today)."
                ),
                PrereqTopic(
                    id = "ep4_t2",
                    code = "۴.۲",
                    title = "ضمایر فاعلی/ملکی و افعال to be (am, is, are / was, were)",
                    sourceGrade = "هفتم و هشتم",
                    feedsIntoGrade10 = "Vision 1 · Lesson 1–4",
                    simpleExplanation = "برای جمله‌هایی که کارِ حرکتی ندارند (مثل «او معلم است»)، از فعل بودن (to be) استفاده می‌کنیم: I am | He/She/It is | You/We/They are. در زمان گذشته، am/is می‌شوند was و are می‌شود were! برای منفی فقط not اضافه کن و برای سؤالی فعل را بیار اول جمله.",
                    goldenFormula = "I→am/was  |  He,She,It→is/was  |  You,We,They→are/were",
                    workedExampleTitle = "جملهٔ «او دیروز در خانه بود» را منفی و سؤالی کن:",
                    workedExampleSteps = listOf(
                        "مثبت: She was at home yesterday.",
                        "منفی: She wasn't at home yesterday.",
                        "سؤالی: Was she at home yesterday?"
                    ),
                    commonTrap = "هرگز از do/does/did همراه با am/is/are/was/were استفاده نکن! (Do you are a student? کاملاً غلط است).",
                    checkQuestion = "برای جای خالی «My parents ___ happy yesterday.» کدام درست است؟",
                    checkOptions = listOf("was", "is", "were", "are"),
                    checkCorrectIndex = 2,
                    checkWhy = "My parents جمع است (= they) و کلمهٔ yesterday نشانهٔ گذشته است، پس were درست است."
                ),
                PrereqTopic(
                    id = "ep4_t3",
                    code = "۴.۳",
                    title = "حال ساده (do/does + s) در برابر حال استمراری (ing)",
                    sourceGrade = "هشتم",
                    feedsIntoGrade10 = "Vision 1 · Lesson 2 & 4",
                    simpleExplanation = "حال ساده برای عادت‌ها و حقیقت‌های همیشگی است (every day, always, usually)؛ اگر فاعل He/She/It باشد فعل یک «s» می‌گیرد و برای سؤال/منفی از does/doesn't (و حذف s از فعل اصلی!) استفاده می‌کنیم. حال استمراری برای کاری است که دقیقاً همین الان انجام می‌شود (now, at the moment): am/is/are + V-ing.",
                    goldenFormula = "عادت = حال ساده (He plays / Does he play?)  |  همین لحظه = am/is/are + ing",
                    workedExampleTitle = "دو جمله را مقایسه کن: «هر روز می‌دود» و «الان دارد می‌دود»:",
                    workedExampleSteps = listOf(
                        "عادت هر روز: He runs every day.",
                        "همین لحظه: Look! He is running now."
                    ),
                    commonTrap = "بعد از does یا doesn't دیگر «s» را روی فعل اصلی نگذار! (Does he works? غلط؛ Does he work? درست!).",
                    checkQuestion = "کدام گزینه کاملاً درست است؟",
                    checkOptions = listOf("She don't like tea.", "She doesn't likes tea.", "She doesn't like tea.", "She isn't like tea."),
                    checkCorrectIndex = 2,
                    checkWhy = "برای She منفی‌ساز حال ساده doesn't است و فعل اصلی ساده (like) می‌آید."
                ),
                PrereqTopic(
                    id = "ep4_t4",
                    code = "۴.۴",
                    title = "گذشتهٔ ساده (ed و بی‌قاعده + did) و آینده (will / going to)",
                    sourceGrade = "نهم",
                    feedsIntoGrade10 = "Vision 1 · Lesson 1 (آینده!) و Vision 2",
                    simpleExplanation = "درس ۱ انگلیسی دهم مستقیماً دربارهٔ «آینده با will و be going to» است! برای گذشته (yesterday, last week, ago) فعل‌های باقاعده ed می‌گیرند (played) و بی‌قاعده‌ها عوض می‌شوند (go→went, buy→bought). در سؤال و منفی گذشته حتماً did/didn't + فعل ساده می‌آید! در آینده: تصمیم لحظه‌ای = will + فعل ساده؛ برنامهٔ قبلی = am/is/are going to + فعل ساده.",
                    goldenFormula = "Did + S + V(ساده)?  |  برنامهٔ قبلی = be going to + V  |  تصمیم آنی = will + V",
                    workedExampleTitle = "تفاوت «I will visit Shiraz» و «I am going to visit Shiraz»:",
                    workedExampleSteps = listOf(
                        "اگر همین الان یکهو تصمیم گرفتی یا قول دادی: will.",
                        "اگر از قبل بلیط خریدی و برنامه‌ریزی کرده‌ای: be going to."
                    ),
                    commonTrap = "نوشتن «Did you went?» یا «will going» از پرتکرارترین خطاهاست؛ بعد از will و did همیشه فقط فعل ساده (بی‌هیچ اضافه‌ای) می‌آید!",
                    checkQuestion = "«Look at those black clouds! It ___ rain.» کدام درست است؟",
                    checkOptions = listOf("is going to", "rained", "was", "did"),
                    checkCorrectIndex = 0,
                    checkWhy = "وقتی نشانهٔ عینی و قطعی را می‌بینیم (ابرهای سیاه)، از be going to استفاده می‌کنیم."
                ),
                PrereqTopic(
                    id = "ep4_t5",
                    code = "۴.۵",
                    title = "کلمه‌های پرسشی WH و حروف اضافهٔ زمان/مکان (in, on, at)",
                    sourceGrade = "هفتم تا نهم",
                    feedsIntoGrade10 = "Vision 1 · درک متن و کلوزتست",
                    simpleExplanation = "۶ کلید درک متن: Who (کی؟ شخص)، What (چی؟)، Where (کجا؟ مکان)، When (چه زمانی؟)، Why (چرا؟ دلیل با because) و How (چطور؟). قانون مثلثی حروف اضافهٔ زمان هم ابدی است: in (بزرگ: سال، ماه، فصل) ← on (متوسط: روز و تاریخ دقیق) ← at (دقیق: ساعت و لحظه!).",
                    goldenFormula = "in (2026, May, summer)  |  on (Monday, May 5)  |  at (7:30, night, noon)",
                    workedExampleTitle = "حروف اضافه را پر کن: «___ Monday ___ 8:00 ___ 2026»",
                    workedExampleSteps = listOf(
                        "Monday (روز هفته) ⟶ on Monday.",
                        "8:00 (ساعت دقیق) ⟶ at 8:00.",
                        "2026 (سال) ⟶ in 2026."
                    ),
                    commonTrap = "برای روز هفته و تاریخ (مثل Friday و May 10) همیشه on می‌آید، نه in!",
                    checkQuestion = "کدام گزینه صحیح است؟",
                    checkOptions = listOf("in Monday", "at summer", "on Friday", "on 7 o'clock"),
                    checkCorrectIndex = 2,
                    checkWhy = "روزهای هفته همیشه حرف اضافهٔ on می‌گیرند."
                )
            ),
            quickCheatSheet = listOf(
                "am/is/are → گذشته" to "was / were",
                "do/does/did" to "فعل اصلی همیشه ساده برمی‌گردد!",
                "in / on / at" to "سال‌وماه‌وفصل / روز / ساعت دقیق",
                "will vs going to" to "تصمیم آنی / برنامه قبلی یا مدرک عینی",
                "صفت در انگلیسی" to "همیشه قبل از اسم (a tall tree)"
            ),
            readinessChecklist = listOf(
                "ضمایر فاعلی و افعال to be را در حال و گذشته بلدم",
                "حال ساده و استمراری را قاطی نمی‌کنم",
                "با did/didn't فعل را ساده می‌آورم",
                "قانون مثلثی in/on/at را در ذهنم دارم"
            )
        ),

        // ──────────────────────────────────────────────────────────────────
        // گام ۵ · ریاضی هفتم تا نهم (دقیقاً آنچه ریاضی و آمار دهم می‌خواهد!)
        // ──────────────────────────────────────────────────────────────────
        EnsaniPrereqStage(
            id = "ep_05_math_789",
            order = 5,
            phase = PrereqPhase.MIDDLE_SCHOOL,
            title = "ریاضی هفتم تا نهم (فقط مباحثی که دهم انسانی می‌خواهد!)",
            shortTitle = "ریاضی ۷ تا ۹",
            targetSubjects = listOf("ریاضی و آمار دهم", "ریاضی کنکور انسانی"),
            konkoorImpact = "تضمین ۶۰ تا ۱۰۰٪ تسلط بر ریاضی دهم انسانی",
            estimatedDaysLabel = "۳ روز",
            whyMandatory = "کتاب ریاضی و آمار دهم ۴ فصل دارد: ۱) معادلهٔ درجه دو ۲) تابع ۳) کار با داده‌های آماری ۴) نمایش داده‌ها. اگر عددهای منفی، معادلهٔ خطی، اتحادها، دستگاه مختصات و احتمال ساده را از راهنمایی نبندی، فصل ۱ و ۲ برایت سخت می‌شود.",
            colorHex = 0xFF0284C7,
            relatedZeroTrackId = "math",
            topics = listOf(
                PrereqTopic(
                    id = "ep5_t1",
                    code = "۵.۱",
                    title = "عددهای صحیح (منفی/مثبت)، توان و جذر",
                    sourceGrade = "هفتم و هشتم",
                    feedsIntoGrade10 = "ریاضی و آمار دهم · فصل ۱ (معادله و دلتا!)",
                    simpleExplanation = "جمع عددهای صحیح مثل بدهی و دارایی است: منفی = بدهی، مثبت = پول. در ضرب و تقسیم علامت‌ها: هم‌علامت = مثبت (− × − = +) و ناهم‌علامت = منفی (+ × − = −). توان یعنی ضرب تکراری یک عدد در خودش (مثلاً ۲³ = ۲×۲×۲ = ۸، نه ۲×۳!). جذر هم عکس توان ۲ است (√۴۹ = ۷).",
                    goldenFormula = "هم‌علامت = +  |  ناهم‌علامت = −  |  aᵐ × aⁿ = aᵐ⁺ⁿ  |  (−۳)² = +۹ ولی −۳² = −۹",
                    workedExampleTitle = "حاصل (−۲)² + (−۵) × (+۳) را حساب کن:",
                    workedExampleSteps = listOf(
                        "(−۲)² = (−۲) × (−۲) = +۴.",
                        "(−۵) × (+۳) = −۱۵.",
                        "+۴ − ۱۵ = −۱۱ (۴ تا داری، ۱۵ تا بدهکاری ⟶ ۱۱ تا بدهکاری)."
                    ),
                    commonTrap = "تفاوت (−۳)² (= +۹) با −۳² (= −۹) را هرگز فراموش نکن! در معادلهٔ درجه دو و فرمول دلتا (b² − 4ac)، همیشه b را داخل پرانتز به توان ۲ برسان.",
                    checkQuestion = "حاصل (−۴)² − (−۳) × ۲ چیست؟",
                    checkOptions = listOf("۱۰", "۲۲", "−۱۰", "−۲۲"),
                    checkCorrectIndex = 1,
                    checkWhy = "(−۴)² = ۱۶ و (−۳) × ۲ = −۶. پس ۱۶ − (−۶) = ۱۶ + ۶ = ۲۲."
                ),
                PrereqTopic(
                    id = "ep5_t2",
                    code = "۵.۲",
                    title = "عبارت‌های جبری و حل معادلهٔ خطی یک‌مجهولی",
                    sourceGrade = "هفتم و هشتم",
                    feedsIntoGrade10 = "ریاضی و آمار دهم · فصل ۱ و اقتصاد (نقطه تعادل!)",
                    simpleExplanation = "در جبر، فقط جمله‌های هم‌متغیر (مثل 3x و 5x) با هم جمع می‌شوند؛ 3x + 2y ساده‌تر نمی‌شود! برای حل معادله: همهٔ xها را ببر یک طرف، عددهای خالی را ببر طرف دیگر (هر چیزی از مساوی رد شود، علامتش برعکس می‌شود!) و آخر سر دو طرف را به ضریب x تقسیم کن.",
                    goldenFormula = "پُل مساوی: + ↔ −  |  × ↔ ÷  |  3x + 2 = 14 ⟶ 3x = 12 ⟶ x = 4",
                    workedExampleTitle = "معادلهٔ 4x − 5 = 2x + 7 را حل کن:",
                    workedExampleSteps = listOf(
                        "2x را می‌بریم چپ (−2x) و −5 را می‌بریم راست (+5).",
                        "4x − 2x = 7 + 5  ⟶  2x = 12.",
                        "تقسیم بر ۲: x = 6."
                    ),
                    commonTrap = "وقتی ضریب x منفی است (مثل −2x = 8)، تقسیم بر −2 می‌شود x = −4، نه +4!",
                    checkQuestion = "جواب معادلهٔ 5x − 3 = 2x + 9 کدام است؟",
                    checkOptions = listOf("۲", "۴", "۶", "۱۲"),
                    checkCorrectIndex = 1,
                    checkWhy = "5x − 2x = 9 + 3 ⟶ 3x = 12 ⟶ x = 4."
                ),
                PrereqTopic(
                    id = "ep5_t3",
                    code = "۵.۳",
                    title = "۳ اتحادِ طلایی و تجزیه (کلید معادلهٔ درجه دو دهم!)",
                    sourceGrade = "نهم",
                    feedsIntoGrade10 = "ریاضی و آمار دهم · فصل ۱ (روش تجزیه و ریشه‌یابی)",
                    simpleExplanation = "این ۳ اتحاد در کل ریاضی دهم تا دوازدهم انسانی مثل نفس کشیدن تکرار می‌شوند: ۱) مربع مجموع/تفاضل: (a ± b)² = a² ± 2ab + b²  ۲) مزدوج: a² − b² = (a − b)(a + b)  ۳) جمله‌مشترک: (x + p)(x + q) = x² + (p+q)x + pq. به یاد داشته باش تجزیه دقیقاً برعکس باز کردن پرانتز است!",
                    goldenFormula = "(a−b)(a+b) = a² − b²  |  x² + Sx + P = (x+p)(x+q) که p+q=S و p×q=P",
                    workedExampleTitle = "عبارت x² − 5x + 6 را تجزیه کن:",
                    workedExampleSteps = listOf(
                        "دنبال دو عدد بگرد که جمعشان −۵ و ضربشان +۶ باشد.",
                        "آن دو عدد −۲ و −۳ هستند (−۲ + −۳ = −۵ و (−۲)×(−۳) = +۶).",
                        "نتیجه: (x − 2)(x − 3) ⟶ ریشه‌های معادله: x = 2 و x = 3!"
                    ),
                    commonTrap = "هرگز (a + b)² را مساوی a² + b² ننویس! جملهٔ وسط (2ab) را نباید حذف کرد.",
                    checkQuestion = "تجزیهٔ x² − 25 کدام است؟",
                    checkOptions = listOf("(x − 5)²", "(x − 5)(x + 5)", "(x + 5)²", "(x − 25)(x + 1)"),
                    checkCorrectIndex = 1,
                    checkWhy = "طبق اتحاد مزدوج: a² − b² = (a − b)(a + b) پس x² − 5² = (x − 5)(x + 5)."
                ),
                PrereqTopic(
                    id = "ep5_t4",
                    code = "۵.۴",
                    title = "مجموعه‌ها، اشتراک/اجتماع/تفاضل و نمودار ون",
                    sourceGrade = "نهم",
                    feedsIntoGrade10 = "ریاضی و آمار دهم · فصل ۲ (دامنه و برد!) و منطق دهم",
                    simpleExplanation = "اشتراک (A ∩ B): عضوهایی که در هر دو مجموعه هستند (بخش وسط ون!). اجتماع (A ∪ B): تمام عضوهای هر دو بدون تکرار. تفاضل (A − B): عضوهایی که در A هستند ولی در B نیستند! این مفهوم دقیقاً همان «نسبت‌های چهارگانه» در منطق دهم هم هست!",
                    goldenFormula = "n(A ∪ B) = n(A) + n(B) − n(A ∩ B)",
                    workedExampleTitle = "اگر A = {1,2,3,4} و B = {3,4,5} باشد، اشتراک و تفاضل را بیاب:",
                    workedExampleSteps = listOf(
                        "A ∩ B = {3, 4} (مشترک‌ها).",
                        "A ∪ B = {1, 2, 3, 4, 5} (همه بدون تکرار).",
                        "A − B = {1, 2} (فقط در A)."
                    ),
                    commonTrap = "برای پیدا کردن تعداد کل در اجتماع دو مجموعه، اعضای مشترک را دوبار نشمار؛ یک بار n(A ∩ B) را کم کن!",
                    checkQuestion = "اگر A={2,4,6} و B={4,6,8} باشد، A − B کدام است؟",
                    checkOptions = listOf("{4, 6}", "{2}", "{8}", "{2, 8}"),
                    checkCorrectIndex = 1,
                    checkWhy = "عضوی که در A هست ولی در B نیست فقط عدد ۲ است."
                ),
                PrereqTopic(
                    id = "ep5_t5",
                    code = "۵.۵",
                    title = "دستگاه مختصات، خط، شیب و مقدمهٔ تابع",
                    sourceGrade = "هشتم و نهم",
                    feedsIntoGrade10 = "ریاضی و آمار دهم · فصل ۲ (تابع خطی و سهمی)",
                    simpleExplanation = "هر نقطه روی صفحه با جفت (x, y) نشان داده می‌شود: عدد اول چپ‌وراست (محور طول‌ها = x)، عدد دوم بالاوپایین (محور عرض‌ها = y). معادلهٔ هر خط راست به شکل y = mx + b است که m شیب خط (تغییر y تقسیم بر تغییر x) و b عرض از مبدأ (محل برخورد خط با محور y) است!",
                    goldenFormula = "y = mx + b  |  شیب خط: m = (y₂ − y₁) ÷ (x₂ − x₁)  |  در تابع، هر x فقط یک y دارد!",
                    workedExampleTitle = "شیب خط گذرنده از دو نقطهٔ (1, 2) و (3, 8) چیست؟",
                    workedExampleSteps = listOf(
                        "اختلاف عرض‌ها (بالا): 8 − 2 = 6.",
                        "اختلاف طول‌ها (پایین): 3 − 1 = 2.",
                        "شیب: m = 6 ÷ 2 = 3."
                    ),
                    commonTrap = "در زوج مرتب (x, y) جای دو عدد را عوض نکن! نقطهٔ (2, 5) با (5, 2) کاملاً فرق دارد.",
                    checkQuestion = "عرض از مبدأ (مقدار b) در خط y = 3x − 4 چیست؟",
                    checkOptions = listOf("۳", "۴", "−۴", "−۳"),
                    checkCorrectIndex = 2,
                    checkWhy = "وقتی x = 0 بگذاریم، y = −4 می‌شود پس عرض از مبدأ −۴ است."
                ),
                PrereqTopic(
                    id = "ep5_t6",
                    code = "۵.۶",
                    title = "آمار توصیفی (مد، میانه، میانگین) و احتمال ساده",
                    sourceGrade = "هفتم تا نهم",
                    feedsIntoGrade10 = "ریاضی و آمار دهم · فصل ۳ و ۴",
                    simpleExplanation = "«مُد» (نما): عددی که بیشترین تکرار را دارد. «میانه»: عددی که دقیقاً وسط قرار می‌گیرد (اول باید داده‌ها را از کوچک به بزرگ مرتب کنی!). احتمال هم همیشه کسری بین ۰ تا ۱ است: تعداد حالت‌های مطلوب تقسیم بر کل حالت‌های ممکن!",
                    goldenFormula = "احتمال = حالت‌های مطلوب ÷ کل حالت‌های ممکن (۰ ≤ P ≤ ۱)",
                    workedExampleTitle = "احتمال آمدن عدد زوج در پرتاب یک تاس سالم و میانهٔ {7, 2, 9, 4, 5} چیست؟",
                    workedExampleSteps = listOf(
                        "حالت‌های زوج تاس: {2, 4, 6} = ۳ حالت از ۶ حالت ⟶ ۳/۶ = ۱/۲ (۵۰٪).",
                        "مرتب‌سازی برای میانه: ۲, ۴, ۵, ۷, ۹ ⟶ عدد وسط = ۵!"
                    ),
                    commonTrap = "بدون مرتب کردن داده‌ها از کوچک به بزرگ، هرگز میانه را پیدا نکن!",
                    checkQuestion = "میانهٔ داده‌های مرتب‌شدهٔ {3, 5, 8, 12, 20} کدام است؟",
                    checkOptions = listOf("۵", "۸", "۹٫۶", "۱۲"),
                    checkCorrectIndex = 1,
                    checkWhy = "۵ داده داریم و عدد دقیقاً وسط (نفر سوم) عدد ۸ است."
                )
            ),
            quickCheatSheet = listOf(
                "مربع دو جمله‌ای" to "(a ± b)² = a² ± 2ab + b²",
                "مزدوج" to "(a − b)(a + b) = a² − b²",
                "شیب خط" to "m = (y₂ − y₁) ÷ (x₂ − x₁)",
                "مُد / میانه" to "پرتکرارترین / عدد وسطِ مرتب‌شده",
                "احتمال" to "مطلوب ÷ کل (همیشه بین ۰ و ۱)"
            ),
            readinessChecklist = listOf(
                "ضرب و تقسیم و جمع عددهای منفی را بدون خطا انجام می‌دهم",
                "معادلهٔ خطی را سریع حل می‌کنم",
                "هر ۳ اتحاد اصلی را از حفظ می‌نویسم و تجزیه می‌کنم",
                "مفهوم اشتراک، اجتماع، میانه، مد و شیب خط را کامل بلدم"
            )
        ),

        // ──────────────────────────────────────────────────────────────────
        // گام ۶ · پیش‌نیاز اقتصاد دهم (محاسبات سریع و مفاهیم مادر)
        // ──────────────────────────────────────────────────────────────────
        EnsaniPrereqStage(
            id = "ep_06_econ_prep",
            order = 6,
            phase = PrereqPhase.BRIDGE_TO_10TH,
            title = "پیش‌نیاز اقتصاد دهم (محاسبات سریع بدون ماشین‌حساب!)",
            shortTitle = "اقتصاد دهم",
            targetSubjects = listOf("اقتصاد دهم (تخصصی انسانی)"),
            konkoorImpact = "سریع‌ترین درس درصدآور انسانی در کنکور",
            estimatedDaysLabel = "۱ تا ۲ روز",
            whyMandatory = "اقتصاد فقط در پایه دهم تدریس می‌شود اما یکی از پرسودترین درس‌های کنکور انسانی است! تمام تست‌های محاسباتی‌اش با درصد، سود/زیان، مالیات پلکانی و شاخص تورم حل می‌شوند.",
            colorHex = 0xFFB45309,
            relatedZeroTrackId = "economics",
            topics = listOf(
                PrereqTopic(
                    id = "ep6_t1",
                    code = "۶.۱",
                    title = "۴ مفهوم پایه اقتصاد: نیاز، خواسته، کمیابی و هزینه فرصت",
                    sourceGrade = "مطالعات اجتماعی + پل ورود به دهم",
                    feedsIntoGrade10 = "اقتصاد دهم · درس ۱ و ۲",
                    simpleExplanation = "انسان نیازهای نامحدود دارد، اما منابع (پول، زمان، زمین) محدود و کمیاب‌اند! پس مجبور به «انتخاب» هستیم. هزینهٔ فرصتِ انتخاب یک گزینه، ارزش «بهترین گزینهٔ رهاشده» است (نه جمع تمام گزینه‌های دیگر!).",
                    goldenFormula = "هزینه فرصت = فقط ارزش بهترین گزینهٔ دوم که رها کردی!",
                    workedExampleTitle = "سارا می‌تواند کار کند (۸ میلیون)، یا درس بخواند (ارزش ذهنی ۶ میلیون)، یا بخوابد (۲ میلیون). اگر درس بخواند، هزینه فرصت چیست؟",
                    workedExampleSteps = listOf(
                        "گزینه‌های رهاشده: کار کردن (۸ میلیون) و خوابیدن (۲ میلیون).",
                        "بهترین گزینهٔ رهاشده = ۸ میلیون تومان (جمعشان نمی‌زنیم!)."
                    ),
                    commonTrap = "هرگز همهٔ گزینه‌های رهاشده را با هم جمع نکن! فقط گران‌ترین/بهترینِ رهاشده هزینه فرصت است.",
                    checkQuestion = "اگر به جای ۱۰ میلیون کار کردن یا ۴ میلیون کلاس رفتن، استراحت کنی، هزینه فرصت تو چیست؟",
                    checkOptions = listOf("۱۴ میلیون", "۱۰ میلیون", "۴ میلیون", "۶ میلیون"),
                    checkCorrectIndex = 1,
                    checkWhy = "بهترین گزینهٔ رهاشده ۱۰ میلیون تومان است."
                ),
                PrereqTopic(
                    id = "ep6_t2",
                    code = "۶.۲",
                    title = "مالیات پلکانی (تصاعدی) و محاسبهٔ بی‌غلط درآمد خالص",
                    sourceGrade = "پل مستقیم دهم انسانی",
                    feedsIntoGrade10 = "اقتصاد دهم · محاسبات مالیات",
                    simpleExplanation = "در مالیات پلکانی، درصد پلهٔ بالاتر فقط به «مبلغ اضافهٔ داخل همان پله» می‌خورد، نه کل حقوق! مثل نردبان: تا سقف پلهٔ اول معاف یا درصد کم است؛ فقط مازادش وارد پلهٔ بعدی می‌شود.",
                    goldenFormula = "مالیات کل = (مبلغ پله ۱ × نرخ ۱) + (مازاد در پله ۲ × نرخ ۲) + ...",
                    workedExampleTitle = "اگر تا ۱۰ میلیون معاف، ۱۰ تا ۲۰ میلیون مشمول ۱۰٪ و بالای ۲۰ میلیون مشمول ۲۰٪ باشد، مالیات حقوق ۲۵ میلیونی چیست؟",
                    workedExampleSteps = listOf(
                        "پله ۱ (۰ تا ۱۰ م): معاف = ۰ تومان.",
                        "پله ۲ (۱۰ تا ۲۰ م = ۱۰ م): ۱۰٪ × ۱۰ = ۱ میلیون تومان.",
                        "پله ۳ (۲۰ تا ۲۵ م = ۵ م): ۲۰٪ × ۵ = ۱ میلیون تومان.",
                        "جمع مالیات = ۲ میلیون تومان (حقوق خالص: ۲۳ میلیون!)."
                    ),
                    commonTrap = "بزرگ‌ترین دام کنکور: زدن نرخ ۲۰٪ به کل ۲۵ میلیون (= ۵ میلیون غلط!).",
                    checkQuestion = "در مثال بالا، مالیات حقوق ۱۵ میلیونی چقدر است؟",
                    checkOptions = listOf("۱٫۵ میلیون", "۰٫۵ میلیون (۵۰۰ هزار)", "۱ میلیون", "۳ میلیون"),
                    checkCorrectIndex = 1,
                    checkWhy = "۱۰ م اول معاف، فقط ۵ م مازاد × ۱۰٪ = ۵۰۰ هزار تومان."
                ),
                PrereqTopic(
                    id = "ep6_t3",
                    code = "۶.۳",
                    title = "شاخص قیمت، نرخ تورم و ترفند ۳۰ثانیه‌ای بدون ماشین‌حساب",
                    sourceGrade = "پل مستقیم دهم انسانی",
                    feedsIntoGrade10 = "اقتصاد دهم · محاسبه تورم و قدرت خرید",
                    simpleExplanation = "نرخ تورم یعنی «هزینهٔ یک سبد کالای ثابت در سال جدید چند درصد نسبت به سال پایه (قدیمی‌تر) افزایش یافته است؟». برای سرعت در کنکور، صفرهای مشترک صورت و مخرج را همین اول خط بزن تا عددها ریز شوند!",
                    goldenFormula = "نرخ تورم = [(قیمت جدید − قیمت قدیم) ÷ قیمت قدیم] × ۱۰۰",
                    workedExampleTitle = "سبد کالا از ۴۰٬۰۰۰٬۰۰۰ به ۴۸٬۰۰۰٬۰۰۰ رسیده. نرخ تورم چند درصد است؟",
                    workedExampleSteps = listOf(
                        "۶ صفر مشترک را خط بزن: ۴۰ ⟶ ۴۸!",
                        "مقدار رشد: ۴۸ − ۴۰ = ۸.",
                        "تقسیم بر سال پایه: ۸ ÷ ۴۰ = ۱/۵ = ۲۰٪ تورم!"
                    ),
                    commonTrap = "در محاسبات اقتصاد، همیشه قبل از تقسیم صفرهای مشترک دو طرف را بزن تا هیچ صفر اضافه‌ای اشتباهی تولید نشود.",
                    checkQuestion = "اگر قیمت نان از ۵۰۰ به ۶۵۰ تومان برسد، درصد افزایش چند است؟",
                    checkOptions = listOf("۱۵٪", "۲۰٪", "۳۰٪", "۳۵٪"),
                    checkCorrectIndex = 2,
                    checkWhy = "افزایش: ۱۵۰. تقسیم بر پایه: ۱۵۰ ÷ ۵۰۰ = ۳/۱۰ = ۳۰٪."
                )
            ),
            quickCheatSheet = listOf(
                "ضرب در ۵" to "عدد را نصف کن و یک صفر بگذار (یا ممیز ببر راست)",
                "ضرب در ۲۵" to "تقسیم بر ۴ و دو صفر بگذار!",
                "ضرب در ۹" to "(عدد × ۱۰) منهای خودش",
                "هزینه فرصت" to "فقط بهترین گزینهٔ رهاشده",
                "تورم و رشد" to "مخرج همیشه سال قدیمی‌تر (پایه)"
            ),
            readinessChecklist = listOf(
                "هزینه فرصت را با جمع همه گزینه‌ها اشتباه نمی‌گیرم",
                "مالیات پلکانی را پله‌به‌پله حساب می‌کنم",
                "در تست تورم، صفرهای مشترک را سریع خط می‌زنم"
            )
        )
    )
}
