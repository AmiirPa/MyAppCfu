package com.example.data.curriculum

// تولیدشده از tools/simple_layer/english.py با gen.py — دستی ویرایش نکن.
object SimpleLayerData1406_English {
    val ids: List<String> = listOf("en1406-00-paye-01-alphabet", "en1406-00-paye-02-phonics", "en1406-00-paye-03-grammar-terms", "en1406-00-paye-04-pronouns-be", "en1406-00-paye-05-have-articles-plural", "en1406-00-paye-06-simple-present", "en1406-00-paye-07-simple-past", "en1406-00-paye-08-questions", "en1406-00-paye-09-basic-vocab")

    fun get(id: String): SimpleLessonLayer? = when (id) {
        "en1406-00-paye-01-alphabet" -> l0()
        "en1406-00-paye-02-phonics" -> l1()
        "en1406-00-paye-03-grammar-terms" -> l2()
        "en1406-00-paye-04-pronouns-be" -> l3()
        "en1406-00-paye-05-have-articles-plural" -> l4()
        "en1406-00-paye-06-simple-present" -> l5()
        "en1406-00-paye-07-simple-past" -> l6()
        "en1406-00-paye-08-questions" -> l7()
        "en1406-00-paye-09-basic-vocab" -> l8()
        else -> null
    }

    private fun l0() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-01-alphabet",
        intro = listOf("انگلیسی ۲۶ حرف دارد.", "انگلیسی از چپ به راست نوشته می‌شود؛ برعکس فارسی.", "هر حرف یک شکل بزرگ و یک شکل کوچک دارد.", "«حرف صدادار» (vowel) یعنی حرفی که صدای «اَ، اِ، اُ، ای، او» می‌سازد."),
        ideas = listOf(SimpleIdea("حرف‌ها در نوشتهٔ چاپی به هم نمی‌چسبند.", "نوشتن انگلیسی را از سمت چپ کاغذ شروع کن؛ برعکس دفتر فارسی.", 1), SimpleIdea("«نام حرف» با «صدای حرف» فرق دارد.", "نام b «بی» است، ولی در book فقط «ب» صدا می‌دهد.", 2), SimpleIdea("وقتی یک صدادار بین دو بی‌صدا بیاید، مثل حرکت در فارسی کار می‌کند.", "cat = c «ک» + a + t «ت» = کَت (گربه).", 3), SimpleIdea("پنج حرف صدادار: a, e, i, o, u.", "شب پیش از خواب این پنج حرف را بلند بگو.", 4)),
        workedTitle = "مثال گام‌به‌گام: cat را بخوان",
        worked = listOf("از چپ شروع کن: c صدای «ک».", "a وسط است و صدای «اَ» کوتاه دارد.", "t صدای «ت».", "به هم بچسبان: کَت، یعنی گربه."),
        remember = listOf("از چپ به راست.", "صدادارها: a, e, i, o, u.", "حرف بزرگ اول جمله و اول اسم‌ها."),
        mistake = "نام حرف را جای صدایش نخوان: در book حرف b «ب» است، نه «بی».",
        diagramTitle = "خواندن cat",
        diagram = listOf(SimpleBox("c", "صدای «ک»"), SimpleBox("a", "صدادار؛ صدای کوتاه «اَ»"), SimpleBox("t", "صدای «ت»"), SimpleBox("cat", "کَت = گربه")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("انگلیسی چند حرف دارد؟", "", "۲۶ حرف", listOf()), SimpleRecall("صدادارها کدام‌اند؟", "", "a, e, i, o, u", listOf()), SimpleRecall("cat یعنی؟", "cat", "گربه", listOf("گربه", "کلاه", "تخت")))
    )
    private fun l1() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-02-phonics",
        intro = listOf("«تلفظ» (pronunciation) یعنی طرز درست گفتن کلمه.", "صدادار بین دو بی‌صدا معمولاً صدای کوتاه دارد.", "«e ساکت» آخر کلمه خوانده نمی‌شود ولی صدادار قبلی را بلند می‌کند."),
        ideas = listOf(SimpleIdea("در cat و bed و sit، صدادار وسط کوتاه است.", "bag یعنی کیف؛ bed یعنی تخت.", 1), SimpleIdea("e آخر کلمه، صدادار قبلی را بلند می‌کند؛ یعنی همان نام حرف.", "kit (کیت) ← kite (کایت، بادبادک).", 2), SimpleIdea("دو حرف کنار هم گاهی یک صدا می‌سازند: sh «ش»، ch «چ»، ph «ف».", "fish یعنی ماهی؛ chair یعنی صندلی؛ phone یعنی تلفن.", 3)),
        workedTitle = "مثال گام‌به‌گام: cap و cape",
        worked = listOf("cap: a بین دو بی‌صداست؛ کوتاه: کَپ.", "cape: آخرش e آمده.", "e خوانده نمی‌شود، ولی a را بلند می‌کند.", "cape = کِیپ (شنل)."),
        remember = listOf("صدادار بین دو بی‌صدا ← کوتاه.", "e آخر ← صدادار قبلی بلند.", "sh = ش، ch = چ، ph = ف."),
        mistake = "e آخر kite را نخوان؛ ساکت است.",
        diagramTitle = "e ساکت",
        diagram = listOf(SimpleBox("kit", "صدای کوتاه"), SimpleBox("+ e", "e خوانده نمی‌شود"), SimpleBox("kite", "i بلند می‌شود: کایت")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("sh چه صدایی دارد؟", "sh", "ش", listOf("ش", "چ", "ف")), SimpleRecall("ph چه صدایی دارد؟", "ph", "ف", listOf("پ", "ف", "ه")), SimpleRecall("e آخر کلمه چه می‌کند؟", "", "صدادار قبلی را بلند می‌کند", listOf()))
    )
    private fun l2() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-03-grammar-terms",
        intro = listOf("«دستور زبان» (grammar) یعنی قانون‌های ساختن جمله؛ مثل قانون بازی.", "«اسم» نام است؛ «فعل» کار یا حالت.", "«فاعل» کننده است؛ «مفعول» چیزی که کار روی آن انجام می‌شود."),
        ideas = listOf(SimpleIdea("اسم: Ali، cat، book. ضمیر جای اسم می‌نشیند. صفت اسم را توصیف می‌کند.", "book یعنی کتاب؛ اسم است.", 1), SimpleIdea("فعل کار را می‌گوید: eat، go، read.", "در «مریم کتاب می‌خواند»، مریم فاعل و کتاب مفعول است.", 2), SimpleIdea("در فارسی فعل آخر جمله است؛ در انگلیسی فعل وسط می‌آید.", "من سیب می‌خورم = I eat an apple.", 3), SimpleIdea("«قید» چگونگی یا زمان کار را می‌گوید. «زمان فعل» (tense) می‌گوید کار کی انجام شده.", "today یعنی امروز؛ قید است.", 4)),
        workedTitle = "مثال گام‌به‌گام: I eat an apple",
        worked = listOf("فاعل: I (من).", "فعل: eat (می‌خورم)؛ وسط جمله.", "مفعول: an apple (یک سیب).", "ترجمه با فعل آخر: من یک سیب می‌خورم."),
        remember = listOf("انگلیسی: فاعل + فعل + مفعول.", "فارسی: فاعل + مفعول + فعل.", "noun اسم؛ verb فعل؛ adjective صفت."),
        mistake = "فعل انگلیسی را آخر جمله نگذار؛ جایش بعد از فاعل است.",
        diagramTitle = "ترتیب جملهٔ انگلیسی",
        diagram = listOf(SimpleBox("S: فاعل", "I"), SimpleBox("V: فعل", "eat"), SimpleBox("O: مفعول", "an apple")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("verb یعنی؟", "verb", "فعل", listOf("اسم", "فعل", "صفت")), SimpleRecall("noun یعنی؟", "noun", "اسم", listOf("اسم", "فعل", "قید")), SimpleRecall("در انگلیسی فعل کجای جمله است؟", "", "بعد از فاعل، وسط جمله", listOf()))
    )
    private fun l3() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-04-pronouns-be",
        intro = listOf("«ضمیر» جای اسم می‌نشیند: I من، you تو یا شما، he او (مرد)، she او (زن).", "«to be» یعنی بودن؛ مثل «ـَم، ـه، ـند» آخر جملهٔ فارسی.", "در حال: am، is، are. در گذشته: was، were."),
        ideas = listOf(SimpleIdea("هر ضمیر یک شکل ملکی هم دارد: I ← my، he ← his، she ← her.", "my book یعنی کتابم.", 1), SimpleIdea("I با am؛ he و she و it با is؛ you و we و they با are.", "I am a student = من دانش‌آموزم.", 2), SimpleIdea("گذشته: I، he، she، it با was؛ you، we، they با were.", "They were happy = آن‌ها خوشحال بودند.", 3)),
        workedTitle = "مثال گام‌به‌گام: «او (زن) خوشحال است»",
        worked = listOf("او (زن) = she.", "she با is می‌آید.", "خوشحال = happy.", "جمله: She is happy."),
        remember = listOf("I am.", "he / she / it is.", "you / we / they are."),
        mistake = "I is غلط است؛ درست: I am.",
        diagramTitle = "to be در حال",
        diagram = listOf(SimpleBox("I", "am"), SimpleBox("he / she / it", "is"), SimpleBox("you / we / they", "are")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("I ___ a student.", "I ___", "am", listOf("am", "is", "are")), SimpleRecall("They ___ happy.", "They ___", "are", listOf("am", "is", "are")), SimpleRecall("گذشتهٔ is؟", "is", "was", listOf("was", "were", "be")))
    )
    private fun l4() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-05-have-articles-plural",
        intro = listOf("have و has یعنی داشتن.", "a و an یعنی «یک»؛ the یعنی «آن» یا «همان».", "جمع اسم معمولاً با s ساخته می‌شود."),
        ideas = listOf(SimpleIdea("I، you، we، they با have؛ he، she، it با has. گذشتهٔ هر دو had است.", "She has a cat = او یک گربه دارد.", 1), SimpleIdea("a پیش از صدای بی‌صدا؛ an پیش از صدای صدادار.", "a book؛ an apple.", 2), SimpleIdea("بیشتر اسم‌ها + s. بعد از s، x، sh، ch، o ← es.", "book ← books؛ box ← boxes.", 3)),
        workedTitle = "مثال گام‌به‌گام: a یا an؟ apple",
        worked = listOf("اول کلمه را بشنو: apple با صدای صدادار شروع می‌شود.", "پیش از صدای صدادار an می‌آید.", "جواب: an apple.", "ولی book با صدای بی‌صدا: a book."),
        remember = listOf("he / she / it has.", "a پیش از صدای بی‌صدا؛ an پیش از صدای صدادار.", "the = همان چیز مشخص."),
        mistake = "She have غلط است؛ درست: She has.",
        diagramTitle = "جمع بستن",
        diagram = listOf(SimpleBox("بیشتر اسم‌ها", "+ s: book ← books"), SimpleBox("s، x، sh، ch، o", "+ es: box ← boxes"), SimpleBox("بی‌صدا + y", "ies: baby ← babies")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("___ apple", "___ apple", "an", listOf("a", "an")), SimpleRecall("He ___ a car.", "He ___", "has", listOf("have", "has")), SimpleRecall("جمع box؟", "box", "boxes", listOf("boxs", "boxes")))
    )
    private fun l5() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-06-simple-present",
        intro = listOf("«حال ساده» برای کارهای همیشگی و عادت‌هاست.", "با he، she و it، آخر فعل s می‌گیرد.", "برای منفی و سؤال از do و does کمک می‌گیریم. به این‌ها «فعل کمکی» می‌گویند."),
        ideas = listOf(SimpleIdea("عادت و حقیقت همیشگی: I get up at 6 every day.", "«هر روز ساعت ۶ بیدار می‌شوم»؛ مثل عادت صبحانه خوردن.", 1), SimpleIdea("منفی: don't یا doesn't + شکل سادهٔ فعل. سؤال: Do یا Does + فاعل + شکل ساده.", "She doesn't like tea (نه doesn't likes).", 2), SimpleIdea("قیدهای تکرار: always همیشه، usually معمولاً، sometimes گاهی، never هرگز.", "I usually walk to school.", 3)),
        workedTitle = "مثال گام‌به‌گام: «او (مرد) فوتبال بازی می‌کند»",
        worked = listOf("او (مرد) = he.", "فعل: play.", "با he، آخر فعل s می‌آید: plays.", "جمله: He plays football."),
        remember = listOf("he / she / it ← فعل + s.", "منفی: don't / doesn't + شکل ساده.", "سؤال: Do / Does + فاعل + شکل ساده؟"),
        mistake = "بعد از doesn't دوباره s نگذار: She doesn't like، نه likes.",
        diagramTitle = "سه شکل حال ساده",
        diagram = listOf(SimpleBox("مثبت", "She reads."), SimpleBox("منفی", "She doesn't read."), SimpleBox("سؤال", "Does she read?")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("He ___ (play) football.", "He ___", "plays", listOf("play", "plays")), SimpleRecall("___ you speak English?", "___ you", "Do", listOf("Do", "Does")), SimpleRecall("never یعنی؟", "never", "هرگز", listOf("همیشه", "گاهی", "هرگز")))
    )
    private fun l6() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-07-simple-past",
        intro = listOf("«گذشتهٔ ساده» برای کاری است که در گذشته تمام شده.", "فعل «باقاعده» با ed گذشته می‌شود.", "فعل «بی‌قاعده» شکل جدا دارد و باید حفظ شود."),
        ideas = listOf(SimpleIdea("برای همهٔ فاعل‌ها یک شکل است.", "I played football yesterday = دیروز فوتبال بازی کردم.", 1), SimpleIdea("بعضی فعل‌ها بی‌قاعده‌اند.", "go ← went (رفت). see ← saw (دید). eat ← ate (خورد).", 2), SimpleIdea("منفی: didn't + شکل ساده. سؤال: Did + فاعل + شکل ساده.", "I didn't go. Did you see the film?", 3)),
        workedTitle = "مثال گام‌به‌گام: «دیروز به مدرسه رفتم»",
        worked = listOf("فاعل: I.", "رفتن = go؛ بی‌قاعده است.", "گذشته‌اش went است.", "جمله: I went to school yesterday."),
        remember = listOf("باقاعده: + ed.", "بی‌قاعده: حفظی (go ← went).", "بعد از didn't شکل سادهٔ فعل."),
        mistake = "I didn't went غلط است؛ درست: I didn't go.",
        diagramTitle = "دو راه ساختن گذشته",
        diagram = listOf(SimpleBox("باقاعده", "work ← worked"), SimpleBox("بی‌قاعده", "go ← went"), SimpleBox("منفی", "didn't + شکل ساده")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("گذشتهٔ go؟", "go", "went", listOf("goed", "went", "gone")), SimpleRecall("گذشتهٔ play؟", "play", "played", listOf("played", "plaied")), SimpleRecall("I didn't ___ (eat).", "didn't ___", "eat", listOf("eat", "ate")))
    )
    private fun l7() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-08-questions",
        intro = listOf("«کلمهٔ پرسشی» کلمه‌ای است که سؤال را باز می‌کند.", "what چه، where کجا، when کی، who چه کسی، why چرا، how چطور.", "سؤال یک فرمول ساده دارد."),
        ideas = listOf(SimpleIdea("هر کلمهٔ پرسشی یک معنی دارد.", "Where do you live? = کجا زندگی می‌کنی؟", 1), SimpleIdea("فرمول: کلمهٔ پرسشی + فعل کمکی + فاعل + بقیه؟", "What + does + she + do? = شغلش چیست؟", 2)),
        workedTitle = "مثال گام‌به‌گام: «کی آمدند؟»",
        worked = listOf("کی = when.", "زمان گذشته است؛ فعل کمکی did.", "فاعل: they؛ فعل به شکل ساده: arrive.", "سؤال: When did they arrive?"),
        remember = listOf("Wh + فعل کمکی + فاعل + بقیه؟", "how many برای شمردنی‌ها؛ how much برای ناشمردنی‌ها.", "جواب کوتاه با همان فعل کمکی: Yes, I do."),
        mistake = "Where you live? ناقص است؛ فعل کمکی را جا نینداز: Where do you live?",
        diagramTitle = "فرمول سؤال",
        diagram = listOf(SimpleBox("کلمهٔ پرسشی", "Where"), SimpleBox("فعل کمکی", "do"), SimpleBox("فاعل", "you"), SimpleBox("بقیه", "live?")),
        diagramFlow = true,
        recall = listOf(SimpleRecall("where یعنی؟", "where", "کجا", listOf("کجا", "کی", "چرا")), SimpleRecall("why یعنی؟", "why", "چرا", listOf("چطور", "چرا", "چه")), SimpleRecall("who یعنی؟", "who", "چه کسی", listOf("چه کسی", "چه چیزی")))
    )
    private fun l8() = SimpleLessonLayer(
        lessonId = "en1406-00-paye-09-basic-vocab",
        intro = listOf("«واژگان» (vocabulary) یعنی کلمه‌هایی که بلدی.", "این درس کلمه‌های روزمره را یاد می‌دهد: عدد، رنگ، روز، خانواده، بدن، فعل‌ها.", "روزها و ماه‌ها همیشه با حرف بزرگ نوشته می‌شوند."),
        ideas = listOf(SimpleIdea("عدد ۱ تا ۱۰: one تا ten.", "three یعنی سه؛ مثل سه نان روی سفره.", 1), SimpleIdea("روزهای هفته با حرف بزرگ.", "Friday یعنی جمعه؛ Saturday یعنی شنبه.", 2), SimpleIdea("خانواده: father پدر، mother مادر، brother برادر، sister خواهر.", "عکس خانوادگی را ببین و اسم هر نفر را به انگلیسی بگو.", 3), SimpleIdea("فعل‌های روزمره: go رفتن، come آمدن، eat، read خواندن.", "صبح که به مدرسه می‌روی: go.", 4)),
        workedTitle = "مثال گام‌به‌گام: کلمه‌های خانواده را تمرین کن",
        worked = listOf("عکس خانواده را بیاور.", "به پدر اشاره کن: father.", "به مادر: mother.", "به خواهر و برادر: sister و brother."),
        remember = listOf("روزها و ماه‌ها با حرف بزرگ.", "first = اول.", "هر روز چند کلمه، نه همه با هم."),
        mistake = "روزها را با حرف کوچک ننویس: Friday، نه friday.",
        diagramTitle = "دسته‌های واژگان",
        diagram = listOf(SimpleBox("عدد", "one، two، three"), SimpleBox("خانواده", "father، mother"), SimpleBox("روز", "Saturday، Sunday"), SimpleBox("فعل", "go، come، eat")),
        diagramFlow = false,
        recall = listOf(SimpleRecall("mother یعنی؟", "mother", "مادر", listOf("مادر", "پدر", "خواهر")), SimpleRecall("Friday یعنی؟", "Friday", "جمعه", listOf("شنبه", "جمعه", "یکشنبه")), SimpleRecall("three یعنی؟", "three", "سه", listOf("دو", "سه", "ده")))
    )
}
