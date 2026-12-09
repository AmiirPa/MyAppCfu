# عمق گام‌های «پایه از صفر انگلیسی» (en1406-00-paye-01 … 09 در English0Paye1406.kt).
# این درس‌ها پیش‌نیاز Vision 1 (دهم) هستند و از کتاب درسی نیامده‌اند؛ هر عمق می‌گوید گام در کدام درس Vision 1
# به کار می‌آید (Lesson 1: will / be going to و Nouns؛ Lesson 2: Adjectives و مقایسه؛ Lesson 3: Past Progressive،
# Self Pronouns و Verbs؛ Lesson 4: Modals، Prepositions of Time and Place و Adverbs of manner — همان عنوان‌های
# درس‌های en10-01 … en10-04 اپ). پرسش‌ها «تمرینی» و تألیفی‌اند.
D = []
SRC = 'English0Paye1406.kt'
def add(lid, prefix, explain, steps, tip, q, a):
    D.append(dict(lid=lid, prefix=prefix, explain=explain, steps=steps, tip=tip, q=q, a=a, src=SRC))

PRE = "اول این‌ها رو بلد باش"

# ───────────── ۱: الفبا
L = "en1406-00-paye-01-alphabet"
add(L, PRE,
    "حرف بزرگ و کوچک دو شکل یک حرف‌اند و معنا را عوض نمی‌کنند؛ ولی جای حرف بزرگ قاعده دارد و در Writing کتاب Vision 1 نمره دارد (اول جمله، اسم خاص، I). اگر شکل کوچک و بزرگ چند حرف را با هم اشتباه می‌کنی (b/d، p/q، m/n)، پیش از خواندن کلمه‌ها آن‌ها را جدا تمرین کن.",
    ["۲۶ حرف را یک بار به شکل بزرگ و یک بار به شکل کوچک بنویس.",
     "حرف‌های قرینه را کنار هم بگذار: b d، p q.",
     "یک کلمهٔ کوتاه را با هر دو شکل بنویس: CAT / cat."],
    "اشتباه رایج: قاطی کردن b و d یا p و q در شکل کوچک. ترفند: در b شکم حرف سمت راست است، در d سمت چپ. کاربرد: املای درست واژه‌های Vision 1.",
    "این کلمه‌ها را با حرف کوچک بنویس: BED، DOG، PIG.",
    "bed، dog، pig.")
add(L, "جهت نوشتن و ۲۶ حرف",
    "ترتیب الفبا را حفظ کن، چون واژه‌نامهٔ آخر کتاب و هر فرهنگ لغتی بر پایهٔ آن مرتب شده است: اول حرف اول را مقایسه می‌کنی، اگر یکی بود حرف دوم را، و همین‌طور. این مهارت را در Vision 1 برای پیدا کردن معنی واژه‌های جدید هر درس لازم داری.",
    ["الفبا را بلند و به ترتیب بخوان.",
     "برای مرتب کردن کلمه‌ها، حرف اولشان را مقایسه کن.",
     "اگر حرف اول یکی بود، حرف دوم را مقایسه کن."],
    "اشتباه رایج: نوشتن از راست به چپ یا شروع جمله از سمت راست صفحه. کاربرد: پیدا کردن واژه در Word List کتاب.",
    "این کلمه‌ها را به ترتیب الفبا مرتب کن: nose، milk، lion، mother.",
    "lion، milk، mother، nose (milk پیش از mother است چون i پیش از o می‌آید).")
add(L, "نام حرف ≠ صدای حرف",
    "صدادارها (a, e, i, o, u) هر کدام دست‌کم دو صدای رایج دارند: «کوتاه» (مثل a در cat) و «بلند» که همان نام حرف است (مثل a در cake). y در آخر کلمه معمولاً صدادار است (happy، my). این تمایز پایهٔ خواندن در درس بعد (phonics) و انتخاب a یا an (پایه از صفر ۵) است.",
    ["حرف‌های کلمه را جدا کن.",
     "صدادارها را علامت بزن.",
     "برای هر حرف، صدایش را بگو نه نامش.",
     "صداها را پشت هم بگو تا کلمه ساخته شود."],
    "اشتباه رایج: خواندن کلمه با نام حرف‌ها (dog را «دی‌اُو‌جی»). کاربرد: خواندن واژه‌های تازهٔ Vision 1.",
    "در کلمه‌های sun، happy و bed صدادارها را نام ببر.",
    "sun: u؛ happy: a و y (y آخر کلمه صدادار است)؛ bed: e.")

# ───────────── ۲: phonics
L = "en1406-00-paye-02-phonics"
add(L, PRE,
    "هجا در انگلیسی برای تلفظ و تکیه (stress) مهم است: بخش Pronunciation درس‌های Vision 1 دربارهٔ صداها و تکیهٔ کلمه است. هر هجا یک صدای صدادار دارد؛ پس شمردن صدادارهای «شنیده‌شده» (نه نوشته‌شده) شمار هجاها را می‌دهد.",
    ["کلمه را آهسته بگو.",
     "با هر صدای صدادار یک ضربه به میز بزن.",
     "تعداد ضربه‌ها = تعداد هجاها."],
    "اشتباه رایج: شمردن e ساکت آخر کلمه به عنوان هجا (cake یک هجاست، نه دو). کاربرد: Pronunciation در Vision 1.",
    "هجاهای apple، banana و cake را بشمار.",
    "apple دو هجا (ap-ple)، banana سه هجا (ba-na-na)، cake یک هجا (e آخر خوانده نمی‌شود).")
add(L, "صداهای کوتاه",
    "الگوی «بی‌صدا + صدادار + بی‌صدا» (CVC) کلید خواندن هزاران کلمهٔ کوتاه است و در کلمه‌های بلندتر هم تکرار می‌شود: هر هجای بسته (هجایی که با بی‌صدا تمام شود) معمولاً صدادار کوتاه دارد: rab-bit، bas-ket. در Vision 1 واژه‌های زیادی مثل animal، plant، planet همین الگو را دارند.",
    ["کلمه را به هجا بشکن.",
     "اگر هجا با بی‌صدا تمام شده، صدادارش را کوتاه بخوان.",
     "صداها را به هم بچسبان."],
    "اشتباه رایج: خواندن o کوتاه به صورت «او» (hot را «هوت»). کاربرد: خواندن واژه‌های Reading.",
    "این کلمه‌ها را بخوان و صدای صدادارشان را بنویس: map، red، fox، bus.",
    "map «مَپ» (اَ)، red «رِد» (اِ)، fox «فاکس» (آ)، bus «بَس» (اَ).")
add(L, "e آخر کلمه و صداهای بلند",
    "قاعدهٔ e ساکت در صفت‌ها و فعل‌های پرکاربرد Vision 1 بسیار دیده می‌شود: nice، safe، close، hope، make، use. وقتی ing یا ed به این فعل‌ها اضافه می‌شود، e ساکت می‌افتد ولی صدای بلند می‌ماند: make → making، hope → hoped. این همان قاعدهٔ املای ing و ed در درس‌های گرامر است.",
    ["ببین کلمه با «صدادار + بی‌صدا + e» تمام شده یا نه.",
     "اگر بله، صدادار را با نام حرفش بخوان و e را نخوان.",
     "هنگام افزودن ing، e را بردار."],
    "اشتباه رایج: نوشتن makeing یا hopeed. درست: making، hoped. کاربرد: Past Progressive در Lesson 3 (was making).",
    "این‌ها را بخوان و ing بگیر: write، ride، use.",
    "write «رایت» ← writing؛ ride «راید» ← riding؛ use «یوز» ← using.")
add(L, "ترکیب‌های مهم و حرف‌های ساکت",
    "دو حرفِ th دو صدا دارند: «بی‌واک» مثل three و think، و «واک‌دار» مثل this، the و mother. در Pronunciation و Listening کتاب، تشخیص این صداها و حرف‌های ساکت اهمیت دارد. حرف‌های ساکت رایج را با خانواده‌شان حفظ کن: kn (know، knife)، wr (write، wrong)، mb (climb، bomb)، igh (night، light).",
    ["دنبال ترکیب‌های دوحرفی بگرد (sh, ch, th, ph, ng, wh).",
     "هر ترکیب را یک صدا بخوان.",
     "حرف‌های ساکت آشنا (k در kn، w در wr، b در mb، gh در igh) را نخوان."],
    "اشتباه رایج: خواندن k در know یا knife. کاربرد: تلفظ واژه‌های کتاب و Listening.",
    "این‌ها را بخوان: knife، phone، thank، light.",
    "knife «نایف»، phone «فُون»، thank «ثَنک» (th بی‌واک)، light «لایت».")

# ───────────── ۳: اصطلاحات دستوری
L = "en1406-00-paye-03-grammar-terms"
add(L, PRE,
    "توضیحات گرامر کتاب و کلاس با همین اصطلاح‌ها (noun، verb، subject، object…) گفته می‌شود و بخش Writing هر درس Vision 1 یکی از آن‌ها را آموزش می‌دهد (Lesson 1: Nouns، Lesson 2: Adjectives، Lesson 3: Verbs، Lesson 4: Adverbs). پس معنای فارسی هر اصطلاح را محکم یاد بگیر.",
    ["هر اصطلاح را با یک مثال فارسی و یک مثال انگلیسی بنویس.",
     "در یک جملهٔ ساده، نقش هر کلمه را نام ببر.",
     "با جملهٔ دیگری تکرار کن."],
    "اشتباه رایج: یکی گرفتن «جمله» و «کلمه». کاربرد: فهمیدن توضیحات Grammar و Writing کتاب.",
    "در جملهٔ Ali reads books.، فاعل، فعل و مفعول را بگو.",
    "فاعل Ali، فعل reads، مفعول books.")
add(L, "اسم، ضمیر، صفت",
    "دو جای ممکن صفت: پیش از اسم (a happy child) یا پس از فعل‌هایی مثل be (The child is happy). در هر دو حالت صفت هیچ‌وقت s جمع نمی‌گیرد: happy children، نه happies children. Lesson 2 Vision 1 (Adjectives، as … as، مقایسه) و Writing همان درس روی همین بنا شده‌اند.",
    ["اسم را پیدا کن (نام چیز یا کس).",
     "ببین کلمه‌ای حالت آن را می‌گوید (صفت).",
     "ضمیرها را با اسمی که جانشینش شده‌اند وصل کن."],
    "اشتباه رایج: جمع بستن صفت (bigs houses) یا آوردن صفت پس از اسم (a house big). کاربرد: Lesson 2 Vision 1.",
    "در جملهٔ The old man has two black cats. اسم‌ها و صفت‌ها را جدا کن.",
    "اسم‌ها: man، cats؛ صفت‌ها: old، black (two عدد است).")
add(L, "فعل، فاعل، مفعول",
    "هر جملهٔ کامل انگلیسی دست‌کم یک فاعل و یک فعل لازم دارد؛ حتی وقتی فارسی فاعل را حذف می‌کند (رفتم)، انگلیسی آن را می‌آورد (I went). وقتی فاعل معنای مشخصی ندارد، It می‌گذاریم: It is cold. (هوا سرد است). این قاعده در همهٔ تمرین‌های جمله‌سازی Vision 1 لازم است.",
    ["فعل را پیدا کن (کار یا حالت).",
     "بپرس «چه کسی؟» تا فاعل پیدا شود.",
     "بپرس «چه چیزی را؟» تا مفعول پیدا شود.",
     "اگر فاعل نیست، آن را اضافه کن (I، It، …)."],
    "اشتباه رایج: جملهٔ بی‌فاعل مثل Is cold. یا Went to school. کاربرد: Writing و ترجمهٔ جمله در Vision 1.",
    "«دیروز به پارک رفتیم» و «هوا گرم است» را به انگلیسی بنویس.",
    "We went to the park yesterday. / It is hot (It's warm).")
add(L, "ترتیب کلمه‌ها",
    "صفت‌ها و قیدها هم جای ثابت دارند: صفت پیش از اسم، و در آخر جمله ترتیب «مکان، سپس زمان» رایج است: I play football in the park on Fridays. در Lesson 4 Vision 1 (Prepositions of Time and Place) دقیقاً همین گروه‌های مکان و زمان را می‌سازی.",
    ["فاعل را اول بنویس.",
     "فعل را بلافاصله بعد از فاعل بگذار.",
     "مفعول را بعد از فعل بیاور.",
     "در آخر، اول مکان و بعد زمان را بیاور."],
    "اشتباه رایج: گذاشتن فعل در آخر جمله مثل فارسی: I football play. کاربرد: جمله‌سازی و Writing.",
    "این‌ها را مرتب کن: every evening / reads / my sister / books / at home.",
    "My sister reads books at home every evening.")
add(L, "قید و زمان",
    "قید حالت (adverb of manner) بیشتر از صفت + ly ساخته می‌شود: quick → quickly، careful → carefully، و چند استثنای مهم دارد: good → well، fast → fast، hard → hard. این همان موضوع Writing درس ۴ Vision 1 است. زمان فعل هم با کلمه‌های زمانی جمله هماهنگ است: yesterday با گذشته، tomorrow با آینده.",
    ["ببین کلمه دربارهٔ اسم است (صفت) یا دربارهٔ فعل (قید).",
     "برای قید حالت، به صفت ly بده.",
     "کلمهٔ زمانی جمله را پیدا کن و زمان فعل را با آن هماهنگ کن."],
    "اشتباه رایج: He drives careful. یا She speaks English good. درست: carefully، well. کاربرد: Adverbs of manner در Lesson 4 Vision 1.",
    "جای خالی را با شکل درست پر کن: She sings (beautiful). / He is a (good) student and plays football (good).",
    "She sings beautifully. / He is a good student and plays football well.")

# ───────────── ۴: ضمیرها و to be
L = "en1406-00-paye-04-pronouns-be"
add(L, PRE,
    "انتخاب am، is یا are فقط به «شخص» و «مفرد یا جمع» بودن فاعل بستگی دارد؛ پس پیش از to be باید این دو را بی‌درنگ تشخیص دهی. یک اسم جمع (the students) مثل they رفتار می‌کند و یک اسم مفرد (my brother) مثل he یا she.",
    ["فاعل را پیدا کن.",
     "بگو مفرد است یا جمع.",
     "بگو با کدام ضمیر جایگزین می‌شود (he, she, it, they …)."],
    "اشتباه رایج: مفرد گرفتن فاعل‌های دوتایی مثل Ali and Reza (جمع‌اند، they). کاربرد: انتخاب is / are.",
    "این فاعل‌ها را با ضمیر جایگزین کن: my parents، the book، Sara، Ali and I.",
    "my parents → they؛ the book → it؛ Sara → she؛ Ali and I → we.")
add(L, "ضمیرهای فاعلی و ملکی",
    "سه دسته را از هم جدا کن: فاعلی (I, he …) پیش از فعل؛ مفعولی (me, him …) پس از فعل یا حرف اضافه؛ صفت ملکی (my, his …) پیش از اسم. دستهٔ چهارم را Lesson 3 Vision 1 اضافه می‌کند: ضمیرهای انعکاسی (myself, himself …). its (مال آن) را با it's (= it is) اشتباه نگیر.",
    ["جای ضمیر را ببین: پیش از فعل؟ پس از فعل؟ پیش از اسم؟",
     "پیش از فعل ← فاعلی؛ پس از فعل یا حرف اضافه ← مفعولی؛ پیش از اسم ← ملکی.",
     "ضمیر درست را بنویس."],
    "اشتباه رایج: Me and my friend went… یا This is him book. درست: My friend and I went…؛ This is his book. کاربرد: ضمیرها در Lesson 3 Vision 1 (self pronouns بر پایهٔ همین‌ها ساخته می‌شوند: my → myself).",
    "جای خالی را پر کن: ___ (she) brother helps ___ (we) every day.",
    "Her brother helps us every day.")
add(L, "to be در حال",
    "to be پایهٔ چند ساخت مهم کتاب است: be going to برای آینده (Lesson 1 Vision 1: I am going to visit…)، صفت پس از be (Lesson 2: The sun is bigger than the moon.) و استمراری‌ها (Lesson 3: was/were + ing). پس am/is/are را باید بی‌مکث و درست انتخاب کنی.",
    ["فاعل را پیدا کن.",
     "I ← am؛ he/she/it یا اسم مفرد ← is؛ you/we/they یا اسم جمع ← are.",
     "برای منفی not را پس از be بگذار؛ برای سؤال، be را اول جمله بیاور."],
    "اشتباه رایج: I is / They is / She are. کاربرد: be going to در Lesson 1 Vision 1.",
    "کامل کن: My brothers ___ at home. / I ___ not hungry. / ___ your teacher kind?",
    "are / am / Is.")
add(L, "to be در گذشته",
    "was/were پایهٔ گذشتهٔ استمراری Lesson 3 Vision 1 است: I was reading when the phone rang. اگر was و were را با فاعل درست جفت کنی، نیمی از آن گرامر حل شده است. نکته: you همیشه با were می‌آید، حتی اگر یک نفر باشد.",
    ["فاعل را پیدا کن.",
     "I/he/she/it یا اسم مفرد ← was؛ you/we/they یا اسم جمع ← were.",
     "منفی: wasn't / weren't؛ سؤال: Was / Were را اول جمله بیاور."],
    "اشتباه رایج: You was… یا The children was… کاربرد: Past Progressive در Lesson 3 Vision 1.",
    "کامل کن: Where ___ you yesterday? — I ___ at my grandmother's house. There ___ many people there.",
    "were / was / were.")

# ───────────── ۵: have، حرف تعریف، جمع
L = "en1406-00-paye-05-have-articles-plural"
add(L, PRE,
    "حرف تعریف و جمع هر دو به «اسم» برمی‌گردند و انتخاب درستشان به شمارش‌پذیری و شخص فاعل (برای have/has) وابسته است. Writing درس ۱ Vision 1 دربارهٔ Nouns است و همین مفاهیم را می‌خواهد.",
    ["یک اسم مفرد و یک اسم جمع بنویس.",
     "بگو کدام فاعل‌ها مثل he رفتار می‌کنند.",
     "یک اسم غیرقابل‌شمارش نام ببر."],
    "اشتباه رایج: گذاشتن a پیش از اسم جمع (a books). کاربرد: Nouns در Writing درس ۱ Vision 1.",
    "کدام درست است: a apples، an apple، a apple؟",
    "an apple (اسم مفرد که با صدای صدادار شروع می‌شود).")
add(L, "have / has",
    "have دو کاربرد دارد: «داشتن» (I have a car) و «انجام دادن» در ترکیب‌هایی مثل have breakfast (صبحانه خوردن)، have a good time (خوش گذراندن). در Conversation و Reading کتاب هر دو می‌آیند. در منفی و سؤال، has به have برمی‌گردد چون does خودش s را گرفته است.",
    ["فاعل را ببین: he/she/it یا اسم مفرد ← has؛ بقیه ← have.",
     "برای منفی: don't/doesn't + have.",
     "برای سؤال: Do/Does + فاعل + have؟"],
    "اشتباه رایج: She doesn't has… یا Does he has…؟ درست: doesn't have، Does he have. کاربرد: جمله‌سازی Vision 1.",
    "منفی و سؤالی کن: My uncle has a big farm.",
    "My uncle doesn't have a big farm. / Does your uncle have a big farm?")
add(L, "a / an / the",
    "معیار a یا an «صدای» اول کلمه است نه حرف اول آن: an hour (h ساکت)، a university (صدای «یو»)، an umbrella (صدای «اَ»). در Lesson 1 Vision 1 (Reading دربارهٔ حیوانات در خطر انقراض) و Writing همان درس (Nouns) این انتخاب پرتکرار است. the را وقتی بگذار که شنونده بداند منظور کدام است.",
    ["ببین اسم مفرد و شمارش‌پذیر است یا نه (اگر نه، a/an نمی‌گیرد).",
     "صدای اول کلمه را بگو: صدادار ← an؛ بی‌صدا ← a.",
     "اگر چیز مشخص یا یکتاست یا قبلاً گفته شده ← the."],
    "اشتباه رایج: a hour یا an university. کاربرد: Lesson 1 Vision 1.",
    "جای خالی را پر کن: I saw ___ elephant and ___ eagle in ___ zoo near our house.",
    "an elephant، an eagle، the zoo.")
add(L, "جمع بستن اسم",
    "شمارش‌پذیری کلمه‌های بعدی جمله را هم تعیین می‌کند: many با جمع شمارش‌پذیر (many books) و much با غیرقابل‌شمارش (much water)؛ همین را در پایه از صفر ۸ با how many / how much می‌بینی. Writing درس ۱ Vision 1 (Nouns) جمع بستن و شمارش‌پذیری را تمرین می‌دهد.",
    ["ببین اسم شمارش‌پذیر است یا نه.",
     "اگر هست، با قاعده (s، es، ies، ves) یا از فهرست بی‌قاعده‌ها جمعش را بساز.",
     "اگر نیست، جمع نبند و با some/much/a lot of بیاور."],
    "اشتباه رایج: informations، waters، childs، mans. کاربرد: Nouns در Lesson 1 Vision 1.",
    "جمع این‌ها را بنویس: family، wife، tooth، bus. کدام جمع نمی‌گیرد: water یا glass؟",
    "families، wives، teeth، buses. water جمع نمی‌گیرد (glass ← glasses).")

# ───────────── ۶: حال ساده
L = "en1406-00-paye-06-simple-present"
add(L, PRE,
    "حال ساده روی سه چیز بنا شده: تشخیص سوم شخص مفرد (برای s فعل)، شکل ساده (base form) فعل و فعل کمکی do/does برای منفی و سؤال. همین سه در will (Lesson 1 Vision 1) و modals (Lesson 4) هم تکرار می‌شوند: پس از will و can همیشه شکل ساده می‌آید.",
    ["فاعل‌ها را دو دسته کن: he/she/it و بقیه.",
     "شکل ساده چند فعل را بنویس (go، play، eat).",
     "do و does را با فاعل‌ها جفت کن."],
    "اشتباه رایج: گذاشتن s روی فعل پس از will یا can (He will goes / She can swims). کاربرد: Lesson 1 و Lesson 4 Vision 1.",
    "کدام فاعل‌ها does می‌گیرند: my father، we، the dog، you؟",
    "my father و the dog (سوم شخص مفرد).")
add(L, "ساخت و کاربرد",
    "تلفظ s سوم شخص هم مثل s جمع سه حالت دارد: «س» پس از صداهای بی‌واک (works)، «ز» پس از بقیه (plays)، و «ایز» پس از s, sh, ch, x (watches). در Listening و Pronunciation کتاب این صداها دیده می‌شوند.",
    ["ببین کار عادت یا حقیقت همیشگی است.",
     "فاعل سوم شخص مفرد است؟ به فعل s یا es بده.",
     "فعل‌هایی که به y پس از بی‌صدا ختم می‌شوند: ies؛ go و do: es."],
    "اشتباه رایج: She go to school. یا He studys. کاربرد: جمله‌سازی و Reading.",
    "کامل کن: My mother (teach) English and my father (fix) cars. The baby (cry) at night.",
    "teaches، fixes، cries.")
add(L, "منفی و سؤالی با do / does",
    "قاعدهٔ «فقط یک s»: وقتی does یا doesn't آمد، s سوم شخص روی does نشسته و فعل اصلی به شکل ساده برمی‌گردد. همین منطق برای did (گذشته) و will (آینده، Lesson 1 Vision 1) هم برقرار است: فعل کمکی زمان و شخص را می‌گیرد و فعل اصلی ساده می‌ماند.",
    ["فعل کمکی مناسب را انتخاب کن: do یا does.",
     "منفی: فاعل + don't/doesn't + شکل ساده.",
     "سؤال: Do/Does + فاعل + شکل ساده؟",
     "s فعل اصلی را حذف کن."],
    "اشتباه رایج: Does she likes…؟ یا He don't know. کاربرد: سؤال و منفی در همهٔ درس‌های Vision 1.",
    "سؤالی و منفی کن: Reza watches TV after dinner.",
    "Does Reza watch TV after dinner? / Reza doesn't watch TV after dinner.")
add(L, "قیدهای تکرار",
    "جای قید تکرار با to be فرق می‌کند: پیش از فعل اصلی (She often reads) ولی پس از be (She is often late). در سؤال، پس از فاعل می‌آید: Do you usually walk? این جایگاه در Lesson 4 Vision 1 (Adverbs) و در گزینه‌های «ترتیب درست کلمه‌ها» زیاد سؤال می‌شود.",
    ["قید تکرار را پیدا کن.",
     "اگر جمله be دارد، قید را بعد از be بگذار.",
     "وگرنه پیش از فعل اصلی بگذار.",
     "never خودش منفی است؛ با not نیاور."],
    "اشتباه رایج: I go always to school. یا He doesn't never eat meat. کاربرد: ترتیب کلمه‌ها در جمله‌سازی.",
    "مرتب کن: late / is / never / my friend. — and — tea / drinks / usually / he / in the morning.",
    "My friend is never late. / He usually drinks tea in the morning.")

# ───────────── ۷: گذشتهٔ ساده
L = "en1406-00-paye-07-simple-past"
add(L, PRE,
    "گذشتهٔ ساده همان الگوی حال ساده را دارد: جملهٔ مثبت با شکل گذشتهٔ فعل، ولی منفی و سؤالی با فعل کمکی (did) و شکل ساده. در Lesson 3 Vision 1 گذشتهٔ ساده در کنار گذشتهٔ استمراری می‌آید: I was studying when he called.",
    ["یک جملهٔ حال ساده بنویس.",
     "فعل کمکی آن را پیدا کن (do/does).",
     "بگو گذشتهٔ این فعل کمکی چیست (did)."],
    "اشتباه رایج: فکر کردن اینکه همهٔ فعل‌ها با ed گذشته می‌شوند. کاربرد: گذشتهٔ ساده و استمراری در Lesson 3.",
    "گذشتهٔ play و go را بنویس و بگو کدام باقاعده است.",
    "played (باقاعده)، went (بی‌قاعده).")
add(L, "ساخت و ed",
    "قاعدهٔ دو برابر شدن حرف آخر فقط برای کلمه‌های تک‌هجایی «بی‌صدا + صدادار + بی‌صدا» است: stop → stopped، plan → planned؛ ولی rain → rained (دو صدادار)، help → helped (دو بی‌صدا). همین قاعده برای ing هم کار می‌کند: stop → stopping، که در گذشتهٔ استمراری Lesson 3 Vision 1 لازم است.",
    ["آخر فعل را ببین: e؟ فقط d بگذار.",
     "بی‌صدا + y؟ y را ied کن.",
     "تک‌هجا با «بی‌صدا + صدادار + بی‌صدا»؟ حرف آخر را دو تا کن و ed بگذار.",
     "بقیه: ed."],
    "اشتباه رایج: plaied، stoped، studyed. کاربرد: املای ed و ing در Vision 1.",
    "گذشته و ing این فعل‌ها را بنویس: plan، carry، rain.",
    "planned / planning؛ carried / carrying؛ rained / raining.")
add(L, "۲۰ فعل بی‌قاعدهٔ پرکاربرد",
    "بی‌قاعده‌ها را در گروه‌های هم‌الگو حفظ کن تا آسان‌تر بمانند: ought-گروه (buy → bought، think → thought، bring → brought)، تغییر i به a (drink → drank، sing → sang، swim → swam)، و بی‌تغییر (read → read با تلفظ «رِد»، put → put، cut → cut). در Reading همهٔ درس‌های Vision 1 گذشتهٔ بی‌قاعده زیاد است.",
    ["فعل را بخوان و ببین در فهرست بی‌قاعده‌ها هست یا نه.",
     "اگر هست، شکل گذشته‌اش را از گروه هم‌الگو یادآوری کن.",
     "اگر نیست، با ed بساز."],
    "اشتباه رایج: goed، buyed، eated. کاربرد: Reading و جمله‌سازی گذشته.",
    "گذشتهٔ این‌ها را بنویس: bring، swim، put، teach.",
    "brought، swam، put، taught.")
add(L, "منفی و سؤالی با did",
    "did برای همهٔ فاعل‌ها یکی است، پس گذشتهٔ ساده از حال ساده آسان‌تر است. ولی be و can گذشتهٔ خودشان را دارند (was/were و could) و did نمی‌گیرند: Could you swim? نه Did you can swim. modals در Lesson 4 Vision 1 همین رفتار را دارند.",
    ["فعل جمله را ببین: be است؟ با was/were منفی و سؤالی کن.",
     "وگرنه did را بیاور.",
     "فعل اصلی را به شکل ساده برگردان."],
    "اشتباه رایج: Did you went…؟ یا She didn't came. کاربرد: سؤال و منفی گذشته در Vision 1.",
    "سؤالی و منفی کن: They bought a new car last month.",
    "Did they buy a new car last month? / They didn't buy a new car last month.")

# ───────────── ۸: سؤال
L = "en1406-00-paye-08-questions"
add(L, PRE,
    "ساختن سؤال یعنی پیدا کردن فعل کمکی مناسب جمله: am/is/are/was/were برای جمله‌های be، do/does/did برای فعل‌های معمولی، و will/can برای آینده و توانایی. هر سه را در درس‌های پایهٔ ۴، ۶ و ۷ دیدی؛ Conversation هر درس Vision 1 پر از همین سؤال‌هاست.",
    ["جملهٔ خبری را بنویس.",
     "فعل کمکی‌اش را پیدا کن (اگر ندارد، do/does/did بساز).",
     "فعل کمکی را پیش از فاعل ببر."],
    "اشتباه رایج: You are a student? با لحن سؤالی ولی بدون جابه‌جایی؛ در نوشتار کتاب، درست: Are you a student? کاربرد: Conversation در Vision 1.",
    "سؤالی کن: She can speak French. / They went home.",
    "Can she speak French? / Did they go home?")
add(L, "کلمه‌های پرسشی",
    "وقتی who یا what خودش فاعل است، فعل کمکی لازم نیست و ترتیب جملهٔ خبری می‌ماند: Who called you? (چه کسی به تو زنگ زد؟)؛ ولی Who did you call? (به چه کسی زنگ زدی؟). این تفاوت در گزینه‌های سؤال‌سازی آزمون‌ها رایج است. how many با اسم جمع و how much با غیرقابل‌شمارش.",
    ["بپرس: جواب سؤال چه نوع اطلاعاتی است؟ (مکان، زمان، کس، دلیل، تعداد…)",
     "کلمهٔ پرسشی متناسب را انتخاب کن.",
     "اگر who/what فاعل است، فعل کمکی نیاور؛ وگرنه فرمول کامل را به کار ببر."],
    "اشتباه رایج: Who did call you? یا How much books…؟ کاربرد: Conversation و سؤال‌سازی.",
    "برای بخش پررنگ سؤال بساز: Maryam broke the window. (Maryam) / I have three brothers. (three)",
    "Who broke the window? / How many brothers do you have?")
add(L, "فرمول همه‌کارهٔ سؤال",
    "be going to و will هم در همین فرمول جا می‌گیرند: What are you going to do? / Where will you go? (Lesson 1 Vision 1). در گذشتهٔ استمراری: What were you doing? (Lesson 3). پس فرمول «کلمهٔ پرسشی + فعل کمکی + فاعل + بقیه» برای همهٔ زمان‌های Vision 1 کار می‌کند.",
    ["کلمهٔ پرسشی را اول بگذار.",
     "فعل کمکی جمله را بیاور.",
     "فاعل را بگذار.",
     "بقیهٔ فعل و جمله را با شکل درست بیاور."],
    "اشتباه رایج: Where you are going? درست: Where are you going? کاربرد: Conversation همهٔ درس‌ها.",
    "برای جواب داده‌شده سؤال بساز: I'm going to visit my aunt. (who) / They were playing football. (what)",
    "Who are you going to visit? / What were they doing?")

# ───────────── ۹: واژگان پایه
L = "en1406-00-paye-09-basic-vocab"
add(L, PRE,
    "واژه را با «صدا + معنی + یک جمله» یاد بگیر، نه فقط معنی؛ Vision 1 در هر درس بخش Vocabulary و Pronunciation دارد و کلمه را در جمله می‌پرسد. مرور فاصله‌دار (امروز، فردا، سه روز بعد، یک هفته بعد) از یک بار حفظ کردن طولانی بهتر می‌ماند.",
    ["کلمه را بلند بخوان.",
     "معنی‌اش را بگو.",
     "یک جملهٔ کوتاه با آن بساز.",
     "فردا و چند روز بعد مرورش کن."],
    "اشتباه رایج: حفظ کردن فهرست بلند بدون جمله. کاربرد: Vocabulary همهٔ درس‌های Vision 1.",
    "با کلمهٔ kitchen یک جملهٔ ساده بساز.",
    "My mother is in the kitchen. (نمونه؛ هر جملهٔ درستی پذیرفته است.)")
add(L, "عدد و رنگ",
    "عدد ترتیبی را با «the» و اغلب با حرف‌های پایانی کوتاه می‌نویسند: 1st، 2nd، 3rd، 4th. تاریخ‌ها در انگلیسی با عدد ترتیبی خوانده می‌شوند: May 5th = May the fifth. ۱۳ تا ۱۹ با teen تمام می‌شوند و ده‌ها با ty؛ این دو را در Listening اشتباه نگیر (thirteen ↔ thirty).",
    ["عدد را بخوان و ببین اصلی است یا ترتیبی.",
     "برای ترتیبی، پایان th (یا st، nd، rd برای ۱، ۲، ۳) را به کار ببر.",
     "teen (۱۳ تا ۱۹) و ty (۲۰، ۳۰، …) را با تکیه از هم جدا کن."],
    "اشتباه رایج: fiveth، twoth. درست: fifth، second. کاربرد: تاریخ و عدد در Reading و Listening.",
    "به انگلیسی بنویس: ۱۵، ۵۰، سومین، بیستمین.",
    "fifteen، fifty، third، twentieth.")
add(L, "روز، ماه، فصل، زمان",
    "حرف اضافهٔ زمان با این واژه‌ها قاعده دارد و موضوع Grammar 2 درس ۴ Vision 1 است: on با روز و تاریخ (on Monday، on May 5th)، in با ماه، فصل، سال و بخش‌های روز (in July، in winter، in 2020، in the morning)، at با ساعت و night (at 7 o'clock، at night).",
    ["واژهٔ زمانی را پیدا کن.",
     "روز یا تاریخ ← on؛ ماه، فصل، سال، صبح/عصر ← in؛ ساعت و night ← at.",
     "نام روز و ماه را با حرف بزرگ بنویس."],
    "اشتباه رایج: in Monday، on the morning، in night. کاربرد: Prepositions of Time در Lesson 4 Vision 1.",
    "جای خالی را پر کن: My birthday is ___ March. We have English ___ Sundays ___ 10 o'clock.",
    "in March؛ on Sundays؛ at 10 o'clock.")
add(L, "خانواده، بدن، خانه و مدرسه",
    "حرف اضافهٔ مکان هم با این واژه‌ها می‌آید (Lesson 4 Vision 1): in برای درون فضا (in the kitchen، in the classroom)، on برای روی سطح (on the table، on the wall)، at برای یک نقطه یا مکان عمومی (at home، at school، at the door). «پا» در انگلیسی دو واژه است: leg (کل پا) و foot (کف پا)، با جمع بی‌قاعدهٔ feet.",
    ["واژهٔ مکان را پیدا کن.",
     "درون فضا ← in؛ روی سطح ← on؛ نقطه یا مکان عمومی ← at.",
     "home را بی‌the با at بیاور: at home."],
    "اشتباه رایج: in home یا at the kitchen برای «داخل آشپزخانه». کاربرد: Prepositions of Place در Lesson 4 Vision 1.",
    "جای خالی را پر کن: My father is ___ home. The picture is ___ the wall. The children are ___ the garden.",
    "at home؛ on the wall؛ in the garden.")
add(L, "۳۰ فعل روزمره و جمله‌های کلاس",
    "بیشتر فعل‌های روزمره بی‌قاعده‌اند (go، come، eat، drink، sleep، write…)؛ پس هر فعل را با گذشته‌اش حفظ کن (go – went). جمله‌های کلاس امری‌اند و با شکل سادهٔ فعل شروع می‌شوند (Open your books.)؛ منفی‌شان با Don't است (Don't talk.). در Vision 1، دستورالعمل تمرین‌ها (Read، Listen and repeat، Work in pairs) همین جمله‌ها هستند.",
    ["فعل را با معنی و گذشته‌اش بنویس.",
     "برای دستور، با شکل ساده شروع کن.",
     "برای دستور منفی، Don't + شکل ساده."],
    "اشتباه رایج: Opens your book. یا Not talk. درست: Open your book. / Don't talk. کاربرد: فهم دستورالعمل تمرین‌های کتاب.",
    "معنی و گذشتهٔ sleep و write را بنویس و جملهٔ «کتاب‌هایتان را نبندید» را بساز.",
    "sleep (خوابیدن) – slept؛ write (نوشتن) – wrote. Don't close your books.")
