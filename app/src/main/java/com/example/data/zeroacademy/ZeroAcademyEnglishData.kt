package com.example.data.zeroacademy

internal object ZeroAcademyEnglishData {
    val modules: List<ZeroAcademyModule> = listOf(
        ZeroAcademyModule(
            id = "za_eng_01_sounds_svo",
            track = ZeroTrack.ENGLISH,
            order = 1,
            badge = "گام ۱ · انگلیسی از صفرِ مطلق",
            title = "آواها، حروف صدادار و تفاوتِ ترتیب جمله با فارسی (S + V + O)",
            oneLinePromise = "بدون لهجهٔ عجیب و بدون ترس از جمله‌سازی، از روز اول بفهم چطور کلمهٔ انگلیسی خوانده و چیده می‌شود.",
            everydayAnalogy = "در فارسی فعل همیشه می‌رود آخرِ قطار: «من یک کتاب می‌خرم». در انگلیسی فعل بلافاصله می‌آید بغلِ فاعل تا مخاطب منتظر نماند: I buy a book («من می‌خرم یک کتاب»).",
            goldenRule = "ستون فقراتِ ۹۵٪ جمله‌های انگلیسی همیشه یکسان است: اول فاعل (S) ← دوم فعل (V) ← سوم مفعول/بقیه (O). و هیچ جمله‌ای در انگلیسی بدونِ «فعل» معنی ندارد!",
            conceptSteps = listOf(
                ZeroConceptStep(1, "۵ حرف صدادار (A, E, I, O, U) = قلب هر کلمه", "مثل مصوت‌های (اَ اِ اُ آ ای او) در فارسی، این ۵ حرف صدای کلمه را می‌سازند: A (اَ/اِی)، E (اِ/ای)، I (اِ/آی)، O (آ/اُ)، U (اَ/یو). بقیهٔ ۲۱ حرف الفبا صامت‌اند.", "Vowels: A · E · I · O · U   |   بقیه: ۲۱ Consonant"),
                ZeroConceptStep(2, "ترکیب‌های دوحرفیِ پرکاربرد در خواندن (Phonics ساده)", "• sh = ش (she, bookshop)  • ch = چ (chair, teacher)\n• th = ز/ثِ نوک‌زبانی (this, think)  • ph = ف (phone, photo)\n• oo = او (book, moon)  • ee / ea = ایِ کشیده (see, read).", "sh=ش | ch=چ | ph=ف | ee/ea=ای کشیده"),
                ZeroConceptStep(3, "چینشِ طلایی S + V + O (تفاوت با فارسی)", "فارسی: من (۱) فوتبال (۳) بازی می‌کنم (۲).\nانگلیسی: I (۱) play (۲) football (۳).\nاگر محل و زمان هم داشتی، می‌روند آخرِ خط (اول مکان، بعد زمان): I play football at school every day.", "Subject (کی؟)  +  Verb (چکار؟)  +  Object (چی؟)  +  مکان + زمان"),
                ZeroConceptStep(4, "حرف تعریف a / an / the (یکِ نکره و آنِ شناخته)", "• «a» برای یک چیزِ نامشخص قبل از صدای صامت: a book، a university.\n• «an» فقط قبل از صدای صدادار (a, e, i, o, u): an apple، an hour (چون h خوانده نمی‌شود!).\n• «the» برای چیزِ خاص یا تکی: the sun، the teacher.", "a + صدای صامت (a pen)  |  an + صدای مصوت (an egg)  |  the = مشخص")
            ),
            examples = listOf(
                ZeroWorkedExample("za_e1_ex1", "خیلی ساده", "جملهٔ فارسی «علی هر روز چای می‌نوشد» چطور به انگلیسی چیده می‌شود؟", listOf("فاعل (S): علی ⟶ Ali.", "فعل (V) را فوراً بیاور کنار فاعل: می‌نوشد ⟶ drinks.", "مفعول (O): چای ⟶ tea. زمان می‌رود آخر: every day.", "نتیجه: Ali drinks tea every day."), "هر وقت خواستی انگلیسی بسازی، جایِ «فعل» و «مفعول» فارسی را با هم عوض کن!"),
                ZeroWorkedExample("za_e1_ex2", "روزمره", "چرا قبل از umbrella و hour از «an» استفاده می‌کنیم ولی قبل از university از «a»؟", listOf("قانون بر پایهٔ «صدا» است، نه فقط شکلِ نوشتن حرف اول!", "umbrella با صدای «اَمـ» شروع می‌شود (مصوت) ⟶ an umbrella.", "hour حرف h بی‌صدا دارد و «آوِر» تلفظ می‌شود (مصوت) ⟶ an hour.", "university با صدای «یـ» شروع می‌شود (صامت) ⟶ a university."), "گوش بده اولین صدای کلمه چیست: اگر با اَ/اِ/اُ/آ شروع شد ← an، وگرنه ← a."),
                ZeroWorkedExample("za_e1_ex3", "تک‌تک گام‌ها", "چطور کلمهٔ «teacher» و «phone» و «school» را بخش‌به‌بخش بخوانیم؟", listOf("teacher: t + ea (ای) + ch (چ) + er (ـِر) ⟶ تیچِر (معلم).", "phone: ph (ف) + o (اُ) + ne (ن؛ e آخر بی‌صداست) ⟶ فُون (تلفن).", "school: sc (اسکـ) + oo (او) + l ⟶ اِسکول (مدرسه)."), "در انگلیسی حرفِ «e» وقتی آخرِ کلمه می‌آید معمولاً خوانده نمی‌شود (مثل name, phone, cake)."),
                ZeroWorkedExample("za_e1_ex4", "کاربردی", "ترتیب درستِ این تکه‌ها را بچین: (yesterday / a movie / watched / we / at home)", listOf("۱) فاعل: We (ما).", "۲) فعل: watched (تماشا کردیم).", "۳) مفعول: a movie (یک فیلم).", "۴) اول مکان (at home)، بعد زمان (yesterday): We watched a movie at home yesterday."), "نظم استاندارد انتهای جمله: اول «کجا؟» (مکان)، آخر از همه «کی؟» (زمان)."),
                ZeroWorkedExample("za_e1_ex5", "امتحانی", "فرقِ جملهٔ «I want a pen» و «I want the pen on the desk» چیست؟", listOf("در جملهٔ اول «a pen» یعنی «هر خودکاری» (یک خودکار فرقی ندارد کدام).", "در جملهٔ دوم، شنونده دقیقاً می‌داند کدام خودکار منظور است ⟶ پس «the pen»."), "چیزِ جدید و نامشخص = a/an | چیزِ تکراری یا اشاره‌شده = the.")
            ),
            commonMistake = "خیلی از فارسی‌زبان‌ها با ترجمهٔ کلمه‌به‌کلمه می‌نویسند: «Ali book reads» یا بدون فعل می‌نویسند «Ali happy»! در انگلیسی هم فعل باید بلافاصله بعد از فاعل بیاید و هم جملهٔ بدون فعل وجود ندارد (Ali IS happy).",
            checks = listOf(
                ZeroQuickCheck("کدام گزینه از نظر ترتیب S + V + O درست است؟", listOf("She every morning coffee drinks.", "She drinks coffee every morning.", "Drinks she coffee every morning.", "She coffee drinks every morning."), 1, "فاعل (She) + فعل (drinks) + مفعول (coffee) + قید زمان (every morning)."),
                ZeroQuickCheck("قبل از کلمهٔ «honest» (صادق، که h خوانده نمی‌شود) کدام حرف تعریف می‌آید؟", listOf("a", "an", "هیچ‌کدام", "هر دو درست است"), 1, "چون حرف h خوانده نمی‌شود و صدا با «آ» (آنِست) شروع می‌شود، حتماً «an honest man» می‌گوییم.")
            ),
            minusZeroStart = "توی فارسی فعل میره آخر جمله («من کتاب می‌خوانم»)، ولی توی انگلیسی فعل همیشه می‌چسبه بغل فاعل («I read a book»)! همین ۱ قانون نیمی از ترس زبانت رو می‌ریزه.",
            cheatSheet = listOf(
                "ترتیب جمله‌های انگلیسی" to "اول فاعل + فوراً فعل + آخر مفعول (S + V + O)",
                "a یا an؟" to "بر اساس «صدا» نه حرف! (an hour / an apple)",
                "ترکیب‌های صوتی طلایی" to "sh = ش · ch = چ · ph = ف · th = ث/ذ"
            ),
            estimatedMinutes = 8
        ),
        ZeroAcademyModule(
            id = "za_eng_02_to_be",
            track = ZeroTrack.ENGLISH,
            order = 2,
            badge = "گام ۲ · فعل بودن (To Be)",
            title = "افعالِ am / is / are و was / were (ساخت جمله‌های اسمی)",
            oneLinePromise = "یاد بگیر چطور بگویی «من خوشحال هستم»، «او دانش‌آموز بود»، «آیا او خسته است؟» و منفی‌شان کنی.",
            everydayAnalogy = "در فارسی به آخر جمله یک «هستم / هستی / هست» اضافه می‌کنیم؛ در انگلیسی به جای آن چسب، سه کلمهٔ جادویی داریم: am (برای من)، is (برای تکی‌ها)، are (برای تو و جمع‌ها)!",
            goldenRule = "در جمله‌هایی که کار و حرکت ندارند (مثل شغل، حال، مکان، سن و صفت)، حتماً باید یک to be بگذاری: من = am | او/یک چیز = is | تو/ما/آن‌ها = are. برای منفی کردن بعدش «not» بگذار، برای سؤال جایش را با فاعل عوض کن!",
            conceptSteps = listOf(
                ZeroConceptStep(1, "سه شکلِ حال (هستم، هست، هستند)", "• I am (I'm) = من هستم\n• He / She / It / Ali is = او / آن هست\n• You / We / They are = تو / شما / ما / آن‌ها هستیم/هستند.", "I → am  |  مفرد (He/She/It) → is  |  جمع و You → are"),
                ZeroConceptStep(2, "دو شکلِ گذشته (بودم، بود، بودند)", "• برای I, He, She, It از «was» استفاده کن (بودم / بود).\n• برای You, We, They (و اسم جمع) از «were» استفاده کن (بودی / بودیم / بودند).", "am / is ⟶ was (گذشته)   |   are ⟶ were (گذشته)"),
                ZeroConceptStep(3, "منفی و سؤالی در یک چشم به‌هم زدن (بدون do/did!)", "وقتی در جمله am/is/are/was/were هست، اصلاً نیازی به do/does/did نداری!\n• منفی: بعدش «not» بگذار (isn't / aren't / wasn't).\n• سؤالی: بیارش اول جمله! (She is tired ⟶ Is she tired?)", "منفی: + not   |   سؤالی: بیاور اول جمله!"),
                ZeroConceptStep(4, "ساختارِ وجود دارد: There is / There are", "وقتی می‌خواهی بگویی «در اتاق یک میز هست» یا «دو کتاب هست»، با There شروع کن: There is a table / There are two books.", "There is + مفرد   |   There are + جمع")
            ),
            examples = listOf(
                ZeroWorkedExample("za_e2_ex1", "خیلی ساده", "جمله‌های «من معلم هستم» و «ما دانش‌آموز نیستیم» را بنویس.", listOf("فاعلِ «من» = I ⟶ فعلش «am» ⟶ شغل با a: I am a teacher.", "فاعلِ «ما» = We ⟶ فعلش «are» + not ⟶ We are not students."), "در انگلیسی قبل از شغلِ مفرد همیشه a/an می‌آید (a teacher، an engineer)."),
                ZeroWorkedExample("za_e2_ex2", "روزمره", "جملهٔ «He is at home today» را سؤالی و گذشته کن.", listOf("سؤالیِ حال: جایِ is و He را عوض کن ⟶ Is he at home today?", "گذشته (دیشب): «is» تبدیل می‌شود به «was» ⟶ He was at home last night.", "منفی گذشته: He was not (wasn't) at home."), "جمله‌های دارای to be خودشان سؤالی و منفی می‌شوند و به دوپینگ do نیازی ندارند."),
                ZeroWorkedExample("za_e2_ex3", "تک‌تک گام‌ها", "جای خالی را پُر کن: «My friends and I ____ happy yesterday.» (was / were)", listOf("فاعل کیست؟ «My friends and I» = دوستانم و من = «ما» (We، جمع است!).", "زمان کیست؟ «yesterday» = دیروز (گذشته).", "برای We در گذشته از «were» استفاده می‌کنیم ⟶ were."), "فریبِ دیدنِ «I» قبل از جای خالی را نخور؛ کلِ فاعل را جمع بزن (دو نفر = جمع)!"),
                ZeroWorkedExample("za_e2_ex4", "کاربردی", "تفاوتِ «It is cold» و «There is a pen on the desk» چیست؟", listOf("برای هوا، ساعت و صفتِ کلی از «It is» استفاده می‌کنیم: It is cold.", "برای گزارشِ وجودِ یک چیز در جایی از «There is / There are» استفاده می‌کنیم."), "هوا و ساعت = It is ...  |  وجود داشتن چیزی = There is / are ..."),
                ZeroWorkedExample("za_e2_ex5", "امتحانی", "ایراد این دو جمله چیست؟ (۱) «Is you a student?» (۲) «Does she is ready?»", listOf("جمله (۱): برای «you» همیشه «Are» می‌آید نه Is ⟶ Are you a student?", "جمله (۲): «does» و «is» هرگز در یک جمله با هم نمی‌آیند! ⟶ Is she ready?"), "یا فعلِ کار با do/does، یا فعلِ بودن (am/is/are) به تنهایی — هر دو با هم ممنوع!")
            ),
            commonMistake = "رایج‌ترین خطا گفتن «I am agree» یا «Are you work here?» است! وقتی خودِ جمله فعلِ کار دارد (مثل agree، work)، دیگر از am/is/are استفاده نکن (بگو I agree / Do you work here?).",
            checks = listOf(
                ZeroQuickCheck("کدام گزینه درست است؟ «____ any apples in the basket?»", listOf("Is there", "Are there", "Does there", "There are"), 1, "چون «apples» جمع است باید از «are» استفاده کنیم، و چون سؤال است می‌آید اول جمله: Are there ...?"),
                ZeroQuickCheck("پاسخ درست به سؤالِ «Where were you last Friday?» کدام است؟", listOf("I were in Shiraz.", "I am in Shiraz.", "I was in Shiraz.", "I did in Shiraz."), 2, "سؤال با «were» در گذشته پرسیده شده؛ برای پاسخ با فاعل «I» باید از «was» استفاده کنیم.")
            ),
            minusZeroStart = "انگلیسی جمله‌ای بدون فعل نداره! اگه تو فارسی گفتی «من خوشحالم»، تو انگلیسی باید «هستم» (am/is/are) رو حتماً بیاری: I am happy.",
            cheatSheet = listOf(
                "زمان حال (am / is / are)" to "I am · he/she/it is · you/we/they are",
                "زمان گذشته (was / were)" to "I/he/she/it was · you/we/they were",
                "سؤال ساختن" to "فقط am/is/are/was/were را بیار اول جمله!"
            ),
            estimatedMinutes = 8
        ),
        ZeroAcademyModule(
            id = "za_eng_03_present_tenses",
            track = ZeroTrack.ENGLISH,
            order = 3,
            badge = "گام ۳ · زمان‌های حال",
            title = "حال ساده (عادت‌ها) در برابر حال استمراری (الان و در حالِ...)",
            oneLinePromise = "یاد بگیر کجا s سوم‌شخص بگذاری، چطور با do/does سؤال بپرسی و فرقش با +ing چیست.",
            everydayAnalogy = "حال ساده مثل برنامهٔ روزانه و عادت‌های همیشگی است («من هر روز ساعت ۷ بیدار می‌شوم»). حال استمراری مثل دوربینِ زنده است که همین الان دارد فیلم می‌گیرد («من الان دارم درس می‌خوانم»).",
            goldenRule = "حال ساده = فعل ساده (برای He/She/It آخر فعل s می‌چسبد!)؛ سؤال و منفی با do/does.\nحال استمراری = am/is/are + فعلِ ingدار؛ سؤال و منفی با خودِ am/is/are.",
            conceptSteps = listOf(
                ZeroConceptStep(1, "حال ساده (Simple Present): حقیقت علمی و عادت روزمره", "• با I, You, We, They فعل دست‌نخورده می‌ماند: I work, They go.\n• با He, She, It (تکی‌ها) آخرِ فعل «s / es» می‌گیرد: She works, Ali goes.\nنشانه‌ها: every day, always, usually, often, sometimes.", "I/You/We/They + V   |   He/She/It + V+s"),
                ZeroConceptStep(2, "سؤالی و منفیِ حال ساده با Do و Does (قانونِ دزدیدنِ s)", "• برای I/You/We/They: don't + فعل (یا سؤال با Do ...؟).\n• برای He/She/It: doesn't + فعلِ ساده (یا سؤال با Does ...؟) — وقتی «does / doesn't» آمد، آن «s» را می‌دزدد و فعل ساده می‌شود!", "He works ⟶ Does he work? / He doesn't work."),
                ZeroConceptStep(3, "حال استمراری (Present Continuous): همین الان!", "ساختار ۲ تکه‌ای: am / is / are + فعلِ ingدار.\nمثال: I am reading a book (الان دارم کتاب می‌خوانم).\nنشانه‌ها: now, right now, at the moment, Look!, Listen!", "am / is / are  +  Verb-ing"),
                ZeroConceptStep(4, "تفاوت کلیدیِ مکالمه: دو سؤال معروف", "• What do you do? = شغلت چیست؟ (عادت/حرفه).\n• What are you doing? = الان داری چکار می‌کنی؟ (عملِ همین لحظه).", "do/does = همیشه/عادت   |   am/is/are + ing = همین الان")
            ),
            examples = listOf(
                ZeroWorkedExample("za_e3_ex1", "خیلی ساده", "جمله‌های «او هر روز انگلیسی می‌خواند» و «او الان دارد انگلیسی می‌خواند» را بنویس.", listOf("عادت (هر روز ⟶ حال ساده، سوم‌شخص s می‌خواهد): She studies English every day.", "همین الان (حالا ⟶ حال استمراری، is + ing): She is studying English right now."), "به قیدِ آخر جمله (every day در برابر right now) نگاه کن تا زمان را فوری بفهمی."),
                ZeroWorkedExample("za_e3_ex2", "روزمره", "جملهٔ «He plays chess» را منفی و سؤالی کن.", listOf("فعلِ جمله کار است (play) و s دارد؛ فاعل He است ⟶ پس کمکی ما «does» است.", "منفی: He doesn't play chess. (s از آخر play افتاد و روی doesn't نشست!).", "سؤالی: Does he play chess?"), "در یک جمله فقط یک بار s داریم: یا روی فعل، یا داخل does!"),
                ZeroWorkedExample("za_e3_ex3", "تک‌تک گام‌ها", "ساختنِ صحیحِ ingدار (write / run / sit / study):", listOf("write: e آخر بی‌صدا را حذف کن ⟶ writing.", "run و sit (تک‌هجایی با ترکیب صامت-مصوت-صامت): حرف آخر را دوتا کن ⟶ running, sitting.", "study: هیچ‌وقت y حذف نمی‌شود ⟶ studying."), "حرف y قبل از ing هرگز تغییر نمی‌کند (playing, studying)."),
                ZeroWorkedExample("za_e3_ex4", "کاربردی", "چرا با وجودِ کلمهٔ «now» می‌گوییم «I know the answer now» نه «I am knowing»؟", listOf("برخی فعل‌ها کارِ فیزیکی و دیدنی نیستند بلکه حالتِ ذهن و قلب‌اند (know, like, love, want, need).", "این افعال حتی با وجودِ now هم معمولاً ing نمی‌گیرند و در حال ساده می‌آیند!"), "فعل‌های احساسی و ذهنی (know, love, want, like) معمولاً با ing نمی‌آیند."),
                ZeroWorkedExample("za_e3_ex5", "امتحانی", "گزینهٔ درست چیست؟ «Listen! Someone ____ at the door.» (knocks / is knocking)", listOf("کلمهٔ هشدار «Listen!» نشان می‌دهد اتفاق دقیقاً همین لحظه در حال افتادن است.", "فاعلِ Someone مفرد است ⟶ پس حال استمراری می‌خواهیم: is knocking."), "دیدن «Look!» یا «Listen!» در اول تست یعنی ۱۰۰٪ حال استمراری (is/are + V-ing).")
            ),
            commonMistake = "خیلی از زبان‌آموزها در حال استمراری am/is/are را جا می‌اندازند («She working now») یا s را بعد از doesn't نگه می‌دارند («She doesn't works»). یادت باشد ing بدونِ am/is/are مثل ماشینِ بی‌چرخ است!",
            checks = listOf(
                ZeroQuickCheck("شکل درستِ منفی «Ali lives in Tabriz» کدام است؟", listOf("Ali isn't live in Tabriz.", "Ali doesn't lives in Tabriz.", "Ali don't live in Tabriz.", "Ali doesn't live in Tabriz."), 3, "Ali = He است پس doesn't می‌خواهد، و وقتی doesn't آمد s از آخر live می‌افتد ⟶ Ali doesn't live..."),
                ZeroQuickCheck("کدام جمله معنی «چکار داری می‌کنی (همین الان)؟» می‌دهد؟", listOf("What do you do?", "What are you doing?", "What did you do?", "What you doing?"), 1, "حال استمراریِ سؤالی = What + are + you + doing?")
            ),
            minusZeroStart = "اگه کاری «همیشه یا عادت» باشه = حال ساده (I play). اگه «همین الان وسط انجامش باشی» = حال استمراری (I am playing)!",
            cheatSheet = listOf(
                "he / she / it در حال ساده" to "آخر فعل s اضافه کن (She works)",
                "وقتی doesn't یا does آمد" to "s از آخر فعل می‌افتد! (Does she work?)",
                "نشانه حال استمراری" to "am/is/are + فعل‌ing (بدون am/is/are غلطه!)"
            ),
            estimatedMinutes = 9
        ),
        ZeroAcademyModule(
            id = "za_eng_04_past_future",
            track = ZeroTrack.ENGLISH,
            order = 4,
            badge = "گام ۴ · گذشته و آینده",
            title = "گذشتهٔ ساده (ed و بی‌قاعده) + آینده با will و going to",
            oneLinePromise = "یاد بگیر چطور اتفاق‌های دیروز را تعریف کنی، با did سؤال بپرسی و دربارهٔ فردا و برنامه‌هایت حرف بزنی.",
            everydayAnalogy = "در گذشتهٔ ساده خیلی از فعل‌ها یک «ed» می‌گیرند (worked)، ولی چند فعلِ شیطان شکلشان عوض می‌شود (go ⟶ went). نکتهٔ شیرین: در منفی و سؤال، با آمدنِ did همهٔ این‌ها دوباره می‌شوند مثل روزِ اول!",
            goldenRule = "گذشتهٔ ساده: جملهٔ مثبت = فعلِ گذشته (V+ed یا شکل دوم)؛ منفی/سؤال = did / didn't + شکلِ سادهٔ فعل!\nآینده: تصمیمِ لحظه‌ای و پیش‌بینی = will + فعل ساده؛ برنامه و قصدِ از قبل = am/is/are + going to + فعل ساده.",
            conceptSteps = listOf(
                ZeroConceptStep(1, "گذشتهٔ ساده: افعال باقاعده (ed) و بی‌قاعده‌های طلایی", "• باقاعده: work ⟶ worked، watch ⟶ watched، study ⟶ studied.\n• ۱۰ بی‌قاعدهٔ حیاتی (شکل ۲):\ngo→went | see→saw | eat→ate | drink→drank | buy→bought | come→came | make→made | take→took | have→had | write→wrote.", "مثبت: فاعل + شکلِ دومِ فعل (V2)   |   نشانه: yesterday, last ..., ... ago"),
                ZeroConceptStep(2, "منفی و سؤالیِ گذشته با Did (آسان‌ترین قانون انگلیسی!)", "در گذشته همه با «did» سؤال می‌شوند و همه با «didn't» منفی می‌شوند — و وقتی did/didn't آمد، فعل برمی‌گردد به شکلِ اول (ساده)!", "I went ⟶ Did you go? / I didn't go. (نه didn't went!)"),
                ZeroConceptStep(3, "آیندهٔ ساده با will (تصمیم آنی، قول، پیش‌بینی)", "برای همهٔ فاعل‌ها یکسان است: فاعل + will ('ll) + فعل ساده. منفی: won't. سؤال: Will you come?", "will + شکل سادهٔ فعل (همیشه بدون s و ed و ing)"),
                ZeroConceptStep(4, "آینده با be going to (قصد و برنامهٔ قبلی + نشانهٔ حتمی)", "وقتی از قبل برنامه ریخته‌ای (یا ابرهای سیاه را می‌بینی): am/is/are + going to + فعل ساده.", "am / is / are + going to + فعل ساده")
            ),
            examples = listOf(
                ZeroWorkedExample("za_e4_ex1", "خیلی ساده", "جملهٔ «من دیروز یک کتاب خریدم» را مثبت، منفی و سؤالی بنویس.", listOf("فعلِ خریدن = buy ⟶ گذشتهٔ بی‌قاعدهٔ آن = bought.", "مثبت: I bought a book yesterday.", "منفی (با didn't، پس bought برمی‌گردد به buy): I didn't buy a book yesterday.", "سؤالی: Did you buy a book yesterday?"), "با آمدن did/didn't هرگز فعلِ گذشته (went/bought/worked) به کار نبر!"),
                ZeroWorkedExample("za_e4_ex2", "روزمره", "شکل گذشتهٔ «try» و «stop» و «play» چطور نوشته می‌شود؟", listOf("try: قبل از y حرف صامت (r) هست ⟶ tried.", "play: قبل از y حرف صدادار (a) هست ⟶ played.", "stop: صامت-مصوت-صامت کوتاه ⟶ p دوتا می‌شود ⟶ stopped."), "پشت y اگر صامت بود تبدیل به ied می‌شود؛ اگر مصوت بود فقط ed اضافه کن."),
                ZeroWorkedExample("za_e4_ex3", "تک‌تک گام‌ها", "فرقِ «I will call you» و «I am going to call Reza tonight» چیست؟", listOf("در اولی همین الان قول می‌دهی که زنگ بزنی (تصمیم فوری = will).", "در دومی از قبل برنامه ریخته‌ای (برنامهٔ قبلی = going to)."), "تصمیم همین لحظه = will | نقشه و برنامهٔ قبلی = going to."),
                ZeroWorkedExample("za_e4_ex4", "کاربردی", "چطور بگوییم «پارسال در تهران زندگی می‌کردیم» در برابر «تهران بودم»؟", listOf("«زندگی می‌کردیم» فعلِ کار است (live) ⟶ We lived in Tehran last year.", "«تهران بودم» فعلِ بودن است (to be) ⟶ We were in Tehran last year."), "در گذشته هم was/were با did قاطی نمی‌شوند (Where were you? نه Where did you were?)."),
                ZeroWorkedExample("za_e4_ex5", "امتحانی", "گزینهٔ درست چیست؟ «Look at those dark clouds! It ____ rain.» (will / is going to)", listOf("شاهدِ عینیِ موجود در صحنه («ابرهای سیاه را ببین!») نشان‌دهندهٔ اتفاقِ قطعیِ نزدیک است.", "وقتی مدرک را به چشم می‌بینی از «be going to» استفاده می‌کنیم ⟶ It is going to rain."), "پیش‌بینی با مدرک و نشانهٔ آشکار = is/are going to.")
            ),
            commonMistake = "رایج‌ترین خطای کنکوری نوشتنِ «Did you went?» یا «He didn't saw me» است. به محض اینکه did یا didn't در جمله بود، فعلِ اصلی حتماً باید خام و ساده باشد (Did you go? / He didn't see me).",
            checks = listOf(
                ZeroQuickCheck("کدام جمله از نظر گرامری کاملاً درست است؟", listOf("She didn't went to school yesterday.", "Did she went to school yesterday?", "Did she go to school yesterday?", "She doesn't went to school."), 2, "در سؤال گذشته با Did، فعلِ اصلی باید به شکل ساده (go) بیاید ⟶ Did she go...?"),
                ZeroQuickCheck("می‌گوییم «تلفن دارد زنگ می‌خورد! الان جواب می‌دهم»: کدام درست‌تر است؟", listOf("I'll answer it.", "I answered it.", "I am going to answered it.", "I answering it."), 0, "تصمیم لحظه‌ای و واکنشِ آنی با «will ('ll)» بیان می‌شود.")
            ),
            minusZeroStart = "دیروز = گذشته ساده (ed یا شکل دوم بی‌قاعده). فردا = آینده با will (تصمیم آنی) یا going to (برنامه قبلی)!",
            cheatSheet = listOf(
                "did یا didn't در جمله" to "فعل اصلی برمی‌گردد به شکل خام! (Did you go?)",
                "will + فعل ساده" to "تصمیم لحظه‌ای و پیش‌بینی",
                "am/is/are going to + فعل ساده" to "برنامه‌ریزی از قبل"
            ),
            estimatedMinutes = 9
        ),
        ZeroAcademyModule(
            id = "za_eng_05_pronouns_prep",
            track = ZeroTrack.ENGLISH,
            order = 5,
            badge = "گام ۵ · ضمیر، صفت و حروف اضافه",
            title = "ضمیرها، صفت/قید، مقایسه (er/more) و مثلثِ زمان و مکان (in / on / at)",
            oneLinePromise = "یک بار برای همیشه جایِ صفات، صفت‌های تفضیلی و تفاوتِ در/روی/ساعت (in, on, at) را شفاف یاد بگیر.",
            everydayAnalogy = "در فارسی می‌گوییم «ماشینِ قرمز» (اول اسم، بعد صفت). در انگلیسی کاملاً برعکس است: صفت می‌آید جلو تا اول رنگ و اندازه‌اش را ببینی بعد اسمش را بشنوی: «red car»!",
            goldenRule = "صفت قبل از اسم می‌آید و هرگز s جمع نمی‌گیرد (two good books، نه goods!). قید معمولاً به فعل می‌چسبد و تهش «ly» دارد (carefully). در زمان: ساعت = at، روز = on، ماه/فصل/سال = in.",
            conceptSteps = listOf(
                ZeroConceptStep(1, "نقشهٔ ۴ ضمیر پرکاربرد (فاعلی، مفعولی، صفت ملکی، ضمیر ملکی)", "• I / me / my book / mine   • he / him / his / his\n• she / her / her / hers   • we / us / our / ours   • they / them / their / theirs.\nمفعولی همیشه بعد از فعل یا حرف اضافه می‌آید: Give IT to ME.", "فاعلی قبل از فعل (He helps)  |  مفعولی بعد از فعل (Help him)"),
                ZeroConceptStep(2, "صفت (توضیحِ اسم) در برابر قیدِ lyدار (توضیحِ فعل)", "• صفت حالتِ اسم را می‌گوید: Ali is a careful driver.\n• قید چگونگیِ انجام فعل را می‌گوید (+ly): Ali drives carefully.\nاستثناهای مهم: good (صفت) ⟶ well (قید)؛ fast و hard شکلشان عوض نمی‌شود!", "صفت: fast / good / careful  |  قید: fast / well / carefully"),
                ZeroConceptStep(3, "مقایسه: «...تر از» (-er / more ... than) و «...ترین» (the -est / the most)", "• صفتِ کوتاه (tall, fast, big): می‌گیرد «er + than» (taller than) و برای بهترین «the + est».\n• صفتِ بلند (beautiful, expensive): می‌گیرد «more ... than» و «the most ...».\nبی‌قاعده: good → better → the best | bad → worse → the worst.", "کوتاه: taller than / the tallest  |  بلند: more useful than / the most useful"),
                ZeroConceptStep(4, "هرم طلایی زمان و مکان: AT (نقطه) ⟶ ON (سطح/روز) ⟶ IN (داخل/بازهٔ بزرگ)", "• AT: ساعت دقیق (at 7:30, at noon, at night) و نقطه (at school).\n• ON: روزها و تاریخ‌ها (on Monday, on May 5) و روی سطح (on the table).\n• IN: ماه، فصل، سال، صبح/عصر (in July, in 2026, in the morning) و داخل شهر/اتاق (in Iran).", "at = ساعت/نقطه  |  on = روز/سطح  |  in = ماه و سال / داخل شهر")
            ),
            examples = listOf(
                ZeroWorkedExample("za_e5_ex1", "خیلی ساده", "کدام درست است؟ «We saw ____ yesterday.» (they / them / their)", listOf("کلمه جای خالی بعد از فعلِ «saw» آمده (مفعول).", "ضمیر فاعلی «they» نمی‌شود؛ «their» اسم دنبالش می‌خواهد.", "ضمیرِ مفعولی «them» درست است: We saw them yesterday."), "بعد از فعل و بعد از حروف اضافه (for, to, with) همیشه ستونِ مفعولی می‌آید."),
                ZeroWorkedExample("za_e5_ex2", "روزمره", "جای خالی را با in / on / at پُر کن: «The class starts ____ 8 o'clock ____ Monday ____ the morning.»", listOf("8 o'clock = ساعت دقیق ⟶ at 8 o'clock.", "Monday = روز هفته ⟶ on Monday.", "the morning = بخش بزرگی از روز ⟶ in the morning (برای شب: at night)."), "صبح/عصر/غروب = in the ...  |  شب و نیمه‌شب = at night / at midnight."),
                ZeroWorkedExample("za_e5_ex3", "تک‌تک گام‌ها", "دو صفتِ «big» و «important» را به تفضیلی (ـتر) و عالی (ـترین) ببر.", listOf("big کوتاه است: حرف g دوتا می‌شود ⟶ bigger than / the biggest.", "important چند هجا دارد (بلند است) ⟶ more important than / the most important."), "هرگز نگو «more bigger»! یا er یا more — هر دو با هم ممنوع است."),
                ZeroWorkedExample("za_e5_ex4", "کاربردی", "کدام درست است؟ «Sara speaks English very ____.» (good / well)", listOf("دربارهٔ «چگونه حرف زدنِ» (فعلِ speaks) صحبت می‌کنیم.", "توصیفِ فعل کارِ قید است؛ قیدِ good می‌شود «well».", "پاسخ: Sara speaks English very well."), "بعد از فعلِ کار قید می‌خواهیم (well / quickly)، ولی بعد از is/look/feel صفت (good / happy)."),
                ZeroWorkedExample("za_e5_ex5", "امتحانی", "مقایسهٔ برابری: «این خانه به اندازهٔ آن خانه گران نیست» چطور گفته می‌شود؟", listOf("الگوی برابری: (not) as + صفتِ ساده + as.", "در بینِ as ... as هرگز er یا more نمی‌آید!", "جواب: This house is not as expensive as that house."), "بین «as ... as» همیشه شکلِ خالص و سادهٔ صفت قرار می‌گیرد.")
            ),
            commonMistake = "صفت در انگلیسی هیچ‌وقت s جمع نمی‌گیرد (two new books نه two news books)! و برای «صبحِ دوشنبه» چون روز اول آمده می‌گوییم «on Monday morning»، نه in!",
            checks = listOf(
                ZeroQuickCheck("کدام ترکیب برای «بهترین بازیکن در تیم» درست است؟", listOf("the goodest player in the team", "the better player of the team", "the best player in the team", "most good player in the team"), 2, "شکلِ عالیِ (ـترین) صفتِ good می‌شود «the best»."),
                ZeroQuickCheck("حرف اضافهٔ درست کدام است؟ «My birthday is ____ Tir (July).»", listOf("at", "on", "in", "to"), 2, "برای نامِ ماه‌ها بدون ذکرِ شمارهٔ روز، همیشه از «in» استفاده می‌کنیم.")
            ),
            minusZeroStart = "مثلث طلاییِ زمان (از بزرگ به کوچک): در ماه و سال = in · روی روز و تاریخ = on · راسِ ساعت دقیق = at!",
            cheatSheet = listOf(
                "in / on / at زمان" to "in (سال/ماه/فصل) · on (روز هفته) · at (ساعت)",
                "مقایسه دو چیز" to "صفت کوتاه + er than | more + صفت بلند + than",
                "برترین (ـترین)" to "the + صفت کوتاه + est | the most + صفت بلند"
            ),
            estimatedMinutes = 9
        ),
        ZeroAcademyModule(
            id = "za_eng_06_passive_cond_reading",
            track = ZeroTrack.ENGLISH,
            order = 6,
            badge = "گام ۶ · ساختارهای سطح بالاتر و درک متن",
            title = "جمله‌های مجهول، شرطی نوع ۱ و فنِ سریعِ خواندنِ متن (Reading)",
            oneLinePromise = "با ۳ ترفند ساده جمله‌های مجهول، شرطی‌ها و سؤالاتِ درک مطلبِ امتحان و کنکور را بدون ترجمهٔ کلمه‌به‌کلمه جواب بده.",
            everydayAnalogy = "گاهی نمی‌خواهی بگویی «چه کسی شیشه را شکست؟»، مهم این است که «شیشه شکسته شد!» (مجهول). فرمولش همیشه یک چیز است: یک تکه از «be» + شکلِ سومِ فعل (V3)!",
            goldenRule = "مجهول = (مفعولِ تبدیل‌شده به فاعل) + be (am/is/are/was/were) + قسمتِ سومِ فعل (V3).\nشرطی نوع اول = If + حال ساده , will + فعل ساده.",
            conceptSteps = listOf(
                ZeroConceptStep(1, "مجهولِ ساده در حال و گذشته (Passive Voice)", "• حال مجهول: am/is/are + V3 ⟶ English is spoken here.\n• گذشته مجهول: was/were + V3 ⟶ This bridge was built in 1990.", "مجهول = be (is / are / was / were)  +  قسمت سوم فعل (V3)"),
                ZeroConceptStep(2, "شرطی نوع اول (شرطِ واقعی و ممکن در آینده)", "در بخشِ «If» هرگز «will» نگذار (از حال ساده استفاده کن)، و «will» را در بخشِ نتیجه بگذار!\nمثال: If you study hard, you will succeed.", "If + حال ساده  ,  فاعل + will + فعل ساده"),
                ZeroConceptStep(3, "کلمه‌های ربطِ جمله‌ساز (because / so / although / but)", "• because = چون (دلیل) ≠ so = بنابراین (نتیجه).\n• although = اگرچه (ولی وسطش دیگر but نمی‌آید!) ≠ but = اما.", "دلیل ← because   |   نتیجه ← so   |   تضاد ← although / but"),
                ZeroConceptStep(4, "۴ ترفند درک متن (Reading) بدون دانستن همهٔ لغت‌ها", "۱) اول سؤال‌ها را بخوان و کلمهٔ کلیدی‌اش را نشان کن.\n۲) با چشم متن را اسکن کن.\n۳) لغت سخت را از جملهٔ قبل و بعد حدس بزن.\n۴) برای ضمیرها (it / they) برگرد به اسمِ قبلیِ جمله.", "اول کلیدواژهٔ سؤال ⟶ اسکن خط متن ⟶ حدس از بافت")
            ),
            examples = listOf(
                ZeroWorkedExample("za_e6_ex1", "خیلی ساده", "جملهٔ معلومِ «People grow rice in Gilan» را مجهول کن.", listOf("مفعول: «rice» (مفرد و غیرقابل‌شمارش) می‌آید اول.", "زمان: حال ساده («grow») ⟶ پس برای rice می‌گذاریم «is».", "شکلِ سومِ grow = grown ⟶ Rice is grown in Gilan."), "مفعول بیاور اول + be مناسبِ زمان و عدد + شکل سوم فعل (pp)."),
                ZeroWorkedExample("za_e6_ex2", "روزمره", "جملهٔ «Hafez wrote these poems» را مجهول کن.", listOf("مفعول: «these poems» (جمع!) می‌آید اول.", "زمان: گذشته («wrote») ⟶ برای جمع می‌شود «were».", "قسمتِ سوم write = written ⟶ These poems were written by Hafez."), "اگر مفعولِ جدید جمع بود و زمان گذشته، حتماً «were» بگذار نه was."),
                ZeroWorkedExample("za_e6_ex3", "تک‌تک گام‌ها", "جای خالی شرطی را پُر کن: «If Mina ____ early, she will catch the bus.» (comes / will come / came)", listOf("بخشِ دوم «will catch» دارد ⟶ پس شرطی نوع اول است.", "در تکهٔ کنار «If» حال ساده می‌خواهیم (نه will!).", "فاعل Mina سوم‌شخص مفرد است ⟶ comes."), "توی جملهٔ «If ...» هیچ‌وقت در شرطیِ اول کلمهٔ will نمی‌نشیند!"),
                ZeroWorkedExample("za_e6_ex4", "کاربردی", "فرقِ «because» و «so» چیست؟ «It rained, ____ we stayed home.» / «We stayed home ____ it rained.»", listOf("اول باران بارید، «بنابراین (نتیجه)» خانه ماندیم ⟶ so.", "خانه ماندیم «چون (دلیل)» باران بارید ⟶ because."), "قبل از نتیجه = so | قبل از دلیل و علت = because."),
                ZeroWorkedExample("za_e6_ex5", "امتحانی", "در متن «Smartphones help us find information quickly, but using them too much harms our eyes.»، ضمیر «them» چیست و «What harms eyes?» چه جوابی دارد؟", listOf("ضمیر «them» جمع است؛ اسمِ جمعِ قبلی چیست؟ «Smartphones».", "جواب سؤال: «using them too much» (استفادهٔ بیش‌ازحد از گوشی)."), "در سؤال‌های مرجعِ ضمیر، فقط دنبال آخرین اسمِ هم‌شماره بگرد.")
            ),
            commonMistake = "در فارسی می‌گوییم «اگرچه هوا سرد بود، *اما* رفتیم بیرون»! در انگلیسی اگر اول جمله Although گذاشتیم، وسط جمله فقط ویرگول می‌گذاریم و دیگر but نمی‌آوریم (Although it was cold, we went out).",
            checks = listOf(
                ZeroQuickCheck("شکل مجهول درستِ «این نامه دیروز فرستاده شد» کدام است؟", listOf("This letter sent yesterday.", "This letter was send yesterday.", "This letter was sent yesterday.", "This letter is sent yesterday."), 2, "زمان گذشته (yesterday) + مفرد ⟶ «was» + شکل سوم فعل send یعنی «sent»."),
                ZeroQuickCheck("جای خالی شرطی را پُر کن: «If it doesn't rain tomorrow, we ____ for a picnic.»", listOf("go", "went", "will go", "are gone"), 2, "بخش If حال ساده دارد (doesn't rain)؛ پس بخشِ نتیجه باید «will + فعل ساده» باشد ⟶ will go.")
            ),
            minusZeroStart = "درک مطلب (Reading) یعنی نیازی نیست همه لغت‌ها رو بفهمی! اول سؤال رو بخون، یک کلمهٔ کلیدی پیدا کن و همون خط رو توی متن اسکن کن.",
            cheatSheet = listOf(
                "مجهول (کار انجام شد)" to "am/is/are یا was/were + شکل سوم فعل (p.p)",
                "شرطی نوع ۱ (احتمالی)" to "If + حال ساده  ⟶  will + فعل ساده",
                "Although در اول جمله" to "وسط جمله فقط ویرگول بگذار؛ but نیاور!"
            ),
            estimatedMinutes = 10
        )
    )
}
