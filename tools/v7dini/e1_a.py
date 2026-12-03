from e_base import *
lessons=[]; figures=[]

# ───────── Vision 1 — Lesson 1: Saving Nature ─────────
L=basee(10,1,'saving-nature','Saving Nature','حفاظت از طبیعت',
 'گفت‌وگوی موزهٔ حیات وحش (یوز ایرانی)، واژگان طبیعت، متن Endangered Animals، گرامر آیندهٔ ساده (will) و be going to، سؤال‌های wh با will، راهبرد گفت‌وگو دربارهٔ برنامه‌ها، آهنگ پایین‌رونده (falling intonation)، و نگارش: اسم (انواع، مفرد/جمع، عام/خاص، نشانه‌های اسم).',
 'دو جای اصلی اشتباه: ۱. بعد از will همیشه «شکل سادهٔ فعل» می‌آید (will goes ✗ → will go ✓)؛ ۲. be going to برای «تصمیم و برنامهٔ از قبل» یا «پیش‌بینی با نشانهٔ فعلی» است (Look at the sky! It\'s going to rain). در نگارش هم جمع بی‌قاعده (man→men، child→children، foot→feet، wolf→wolves، life→lives) زیاد پرسیده می‌شود.',
 ['پایه از صفر انگلیسی ۴ و ۶: فعل to be و حال ساده.','پایه از صفر انگلیسی ۵: a/an/the و جمع بستن اسم.'],
 (15,42))
L['steps']=[intro(L,['Get Ready (طبیعت و حیوانات)','Conversation: Maryam و Mr. Razavi (یوز ایرانی)','New Words and Expressions','Reading: Endangered Animals','Grammar: Simple Future (will) + wh-questions','Grammar: be going to','Listening & Speaking: برنامه‌ها + Pronunciation: falling intonation','Writing: Nouns'],'🌿 آیهٔ آغاز درس (کتاب، ص ۱۵: We made from water every living thing):\n{{Q:21:30~10-16|¶و هر چیز زنده‌ای را از آب پدید آوردیم}}'),
dict(t='Conversation و واژگان جدید',b='''🗣️ Conversation (کتاب، ص ۱۹): مریم در «موزهٔ طبیعت و حیات وحش» با آقای رضوی صحبت می‌کند:
Maryam: Excuse me, what is it? Is it a leopard?
Mr. Razavi: No, it is a cheetah. … an Iranian cheetah. It is an endangered animal.
Maryam: I know. I heard around 70 of them are alive.
Mr. Razavi: Right, but the number will increase. … we are going to protect their homes, to make movies about their life, and to teach people how to take more care of them.
⟸ ترجمه: یوز ایرانی «در معرض انقراض» است؛ حدود ۷۰ تا «زنده» مانده؛ تعدادشان «افزایش خواهد یافت»؛ قرار است از زیستگاهشان «محافظت کنند».
📚 واژگان Conversation: endangered = در معرض انقراض | alive = زنده | increase = افزایش یافتن | hear (heard) = شنیدن | protect = محافظت کردن | for example = برای مثال | take care of = مراقبت کردن از
📚 New Words A (کتاب، ص ۲۰–۲۱):
'''+vocab([('Earth','زمین (سیاره)','We live on Earth.'),('forest','جنگل','I went to Golestan Forest last year.'),('wild','وحشی، حیات وحش','A tiger is a wild animal.'),('destroy','نابود کردن','They are destroying the jungle.'),('die out','منقرض شدن','The Persian lion died out about 75 years ago.'),('pay attention','توجه کردن','Pay attention! Don\'t swim here.'),('natural','طبیعی','Tooran is the natural home of the Persian zebra.'),('plain','دشت','Moghan Plain is a nice place in the north-west of Iran.'),('hope','امیدوار بودن / امید','They hope to save the injured animal.'),('injured','زخمی','')])+'''
📚 New Words B:
'''+vocab([('a few','چند، تعداد کمی (برای اسم قابل‌شمارش)','There are a few Iranian cheetahs.'),('human','انسان','All humans must take care of nature.'),('instead','به جای آن','There\'s no coffee. Would you like a cup of tea instead?'),('future','آینده','Everyone needs to plan for the future.')]),
 d='endangered ↔ alive ↔ die out\nprotect = take care of ≠ destroy / hurt\nincrease ≠ decrease',
 m='«die out» دو کلمه است: یک نسل «بیرون می‌میرد» = منقرض می‌شود.'),
dict(t='Reading: Endangered Animals',b='''📖 خلاصهٔ متن (کتاب، ص ۲۲):
• امروز برخی حیوانات «در معرض انقراض»اند: یعنی فقط تعداد کمی از آن‌ها را می‌توان یافت؛ مثل نهنگ، پاندا، ببر و فیل آسیایی.
• انسان‌ها زیستگاه طبیعی حیوانات را در جنگل‌ها، دریاچه‌ها و دشت‌ها نابود می‌کنند: When the number of people on Earth increases, they need more places for living. They cut down trees and destroy lakes. They make homes and roads instead. Then the animals won't have a place to live. They will die out.
• یوز ایرانی از این حیوانات است: This wild animal lives only in the plains of Iran.
• امید: If people take care of them, there is hope for this beautiful animal to live. … families pay more attention to nature, students learn about saving wildlife, and some hunters don't go hunting anymore. In this way, the number of cheetahs is going to increase in the future.
✅ درک مطلب کتاب (ص ۲۳): حیوانی که در معرض انقراض نیست: horse؛ زیستگاه یوز ایرانی: plain؛ جایی که زیستگاه طبیعی حیوانات وحشی نیست: park.
True/False: In the past, many hunters paid attention to wildlife. ⟸ F (متن می‌گوید «امروز» برخی شکارچیان دیگر شکار نمی‌کنند). Families are interested in protecting nature. ⟸ T. When people take care of cheetahs, the number will increase. ⟸ T.''',
 d='علت انقراض: افزایش جمعیت ← نیاز به جا ← قطع درخت و نابودی دریاچه ← خانه و جاده به‌جایش ← بی‌خانمانی حیوان ← die out',
 m='Plain = دشت؛ زیستگاه یوز ایرانی فقط دشت‌های ایران.'),
dict(t='Grammar 1: Simple Future (will)',b='''📐 آیندهٔ ساده (کتاب، ص ۲۴–۲۷): برای کاری که در آینده انجام می‌شود (پیش‌بینی، تصمیم یا قول).
ساختار:
• مثبت: فاعل + will + فعل ساده ⟸ کتاب: They will save nature. / Ted will fly to Australia next Monday.
• منفی: فاعل + will not (won't) + فعل ساده ⟸ کتاب: I won't be here tomorrow. / The children will not play in the yard.
• سؤالی: Will + فاعل + فعل ساده …؟ ⟸ کتاب: Will Reza have an exam on Monday? / Will our family buy a new car next year?
⚠️ will برای همهٔ فاعل‌ها یکی است (I/you/he/she/it/we/they will) و فعل بعدش «بدون s، ed یا ing» است.
قیدهای زمان آینده: tomorrow, next week/month/year, soon, in the future, tonight.
سؤال‌های wh با will (کتاب، ص ۲۷): The tourists will visit Shiraz next summer.
• Who will visit Shiraz next summer? (فاعل را می‌پرسد: بدون فاعل جدا)
• When will the tourists visit Shiraz?
• Where will the tourists visit next summer?
• What will the tourists do next summer?
⟸ الگو: Wh + will + فاعل + فعل ساده؟ (به‌جز Who وقتی فاعل را می‌پرسد: Who + will + فعل).
تمرین کتاب (ص ۲۶): Alfredo lives in Rome (عادت ← حال ساده). … Next month, he and his wife will travel to Iran (آینده). After two weeks, they will visit some beautiful cities.''',
 d='+ : S + will + V\n− : S + won\'t + V\n? : Will + S + V ?\nWh? : Wh + will + S + V ?  (Who + will + V ?)',
 m='«will مثل یک کلید ثابت است: جنس و تعداد فاعل را نمی‌بیند».'),
dict(t='Grammar 2: be going to',b='''📐 be going to (کتاب، ص ۲۹): برای «برنامه و تصمیمی که از قبل گرفته شده» و «پیش‌بینی بر اساس نشانهٔ فعلی».
ساختار: am / is / are + going to + فعل ساده
کتاب:
• They are going to buy a house soon. They have enough money. (برنامهٔ از قبل + دلیل)
• Look at the sky! It's going to rain. (پیش‌بینی با نشانه)
• Alice is free tonight. She's going to read some poems.
• Reza is not going to watch TV tonight. The program is very boring. (منفی: be + not + going to)
• We are not going to destroy nature. We take care of wildlife.
ضمیر و be: I am / You, We, They are / He, She, It is + going to + V.
سؤالی: Are you going to visit a museum? (Be + فاعل + going to + V؟)
🔍 will یا be going to؟ هر دو آینده‌اند؛ کتاب در Speaking Strategy هر دو را برای پرسیدن و گفتن برنامه به کار می‌برد: What will you do? / What are you going to do? — I will … / I am going to … .''',
 d='be going to + V\nI am | he/she/it is | you/we/they are\nبرنامهٔ از قبل | پیش‌بینی با نشانه (ابر ← باران)',
 m='«going to = از قبل در راهِ انجامش هستم».'),
dict(t='Listening & Speaking + Pronunciation',b='''🗣️ Speaking Strategy (کتاب، ص ۳۰): پرسیدن و گفتن برنامه‌ها:
What are you going to do this weekend? — I am going to go to Golestan Forest.
Are you going to visit a museum? — No, I am going to go out and enjoy wildlife.
الگوها: What will you do? / What are you going to do? — I will … / I am going to … ; Where will you go? / Where are you going to go? — I will go … / I'm going to go … .
🎧 Pronunciation: آهنگ پایین‌رونده (Falling Intonation) (کتاب، ص ۳۲): «وقتی اطلاعات تازه می‌خواهی یا می‌دهی، آهنگ صدا را پایین بیاور»: کتاب:
• Where are you going to go? ↘ I am going to go to Bam. ↘
• What does your brother do? ↘ He works in a zoo. ↘
⟸ سؤال‌های wh و جمله‌های خبری: آهنگ پایین‌رونده.
✍️ تمرین کتاب (ص ۳۳): پیدا کردن پایان جمله‌ها با نقطه و حرف بزرگ: «My name is Jim. I am a zookeeper. There are many animals in our zoo. …»''',
 d='Wh-question ↘ | Statement ↘ (اطلاعات تازه)',
 m='«سؤال wh را مثل جملهٔ خبری پایین ببر».'),
dict(t='Writing: Nouns (اسم)',b='''✍️ اسم (Noun) (کتاب، ص ۳۴–۳۹): «A noun names something»: اسمِ ۱. شخص یا حیوان (farmer, my brother, Maryam, a cow) ۲. مکان (school, cinema, sea, a park) ۳. چیز (computer, apple, car, a book) ۴. مفهوم/ایده (pain, attention, danger, love of country).
مفرد و جمع:
• باقاعده: + s یا es ⟸ book→books، girl→girls، box→boxes، bus→buses، lake→lakes، hen→hens
• بی‌قاعده: man→men، woman→women، child→children، foot→feet، life→lives، wolf→wolves (و mouse→mice در مثال‌های کتاب)
اسم عام و خاص:
• عام (Common): boy, tree, bear — با حرف کوچک
• خاص (Proper): Avicenna, Damavand, Milad Tower, Iran, Mashhad, the Persian Gulf — همیشه با «حرف بزرگ»
نشانه‌های اسم (Noun Markers): کلمه‌هایی که پیش از اسم می‌آیند:
a / an (a hunter, an elephant) | the | this / that (مفرد) | these / those (جمع) | my, your, his, her, its, our, their
تمرین کتاب (ص ۴۱): در «گزارش دربارهٔ زمین» اسم‌ها را پیدا کن، مفرد/جمع و عام/خاص را مشخص کن و فعل‌های آینده را دور بزن.''',
 d='Noun: person/animal | place | thing | idea\nPlural: +s/es | irregular (men, children, feet, lives, wolves)\nCommon (small letter) | Proper (Capital)\nMarkers: a/an, the, this/that, these/those, my/your…',
 m='«اسم خاص = اسم شناسنامه‌دار = حرف بزرگ».')]
L['ex']=[
('کدام درست است؟ Next year, my brother ……… to university. (go / goes / will go / going)','will go — «next year» آینده است و بعد از will فعل ساده می‌آید.','will goes و will going غلط‌اند.'),
('جملهٔ کتاب را منفی کن: The children will play in the yard.','The children will not (won\'t) play in the yard.','not بعد از will می‌آید، نه بعد از فعل.'),
('برای بخش زیرخط‌دار سؤال بساز: The tourists will visit Shiraz <u>next summer</u>.','When will the tourists visit Shiraz?','ترتیب: Wh + will + فاعل + فعل.'),
('سؤال فاعلی بساز: <u>The tourists</u> will visit Shiraz next summer.','Who will visit Shiraz next summer?','در سؤال از فاعل، فاعل حذف می‌شود و will مستقیم بعد از Who می‌آید.'),
('«Look at those dark clouds! It ……… rain.» (تألیفی)','is going to — پیش‌بینی بر اساس نشانهٔ فعلی (ابرهای تیره)؛ کتاب: Look at the sky! It\'s going to rain.','—'),
('درست یا غلط؟ «Reza is not going to watching TV tonight.»','غلط؛ درست: Reza is not going to watch TV tonight. بعد از going to فعل ساده می‌آید.','—'),
('جمع این اسم‌ها؟ child, foot, wolf, bus, life','children, feet, wolves, buses, lives','wolfs و lifes غلط‌اند (f → ves).'),
('در جملهٔ کتاب کدام شکل درست است؟ «(Iran / iran)\'s mountains and plains are the natural (Home / home) of many animals.»','Iran (اسم خاص، حرف بزرگ) — home (اسم عام، حرف کوچک).','—'),
('معنی واژه در جمله: «The Persian lion died out about 75 years ago.»','die out = منقرض شدن؛ شیر ایرانی حدود ۷۵ سال پیش منقرض شد.','die out با «مردن یک حیوان» فرق دارد؛ برای یک نسل است.'),
('در متن Reading، علت از بین رفتن زیستگاه حیوانات چیست؟','افزایش جمعیت انسان و نیاز به جای بیشتر؛ قطع درختان و نابودی دریاچه‌ها و ساختن خانه و جاده به جای آن‌ها.','—'),
]
L['mini']=('Vision 1 · Lesson 1 — Which sentence is correct? (تألیفی)',['She will travels to Africa next week.','She is going to travel to Africa next week.','She going to travel to Africa next week.','She will to travel to Africa next week.'],1,'بعد از will فعل ساده بدون s/to می‌آید و be going to به فعل to be (is) نیاز دارد؛ فقط She is going to travel… درست است.')
L['keys']=['will + فعل ساده؛ won\'t؛ Will + S + V؟','Wh + will + S + V؟ / Who + will + V؟','am/is/are + going to + V: برنامهٔ قبلی و پیش‌بینی با نشانه','Falling intonation برای سؤال wh و جملهٔ خبری','Noun: انواع، جمع بی‌قاعده، عام/خاص، noun markers']
L['traps']=['will برای همهٔ فاعل‌ها یکی است.','going to بدون am/is/are غلط است.','اسم خاص (Iran, Damavand) همیشه با حرف بزرگ.']
L['gloss']=[('endangered','در معرض انقراض'),('die out','منقرض شدن'),('protect','محافظت کردن'),('plain','دشت'),('injured','زخمی'),('instead','به جای آن'),('noun marker','نشانهٔ اسم (a, the, this, my…)')]
L['min']=60
lessons.append(L)
figures.append(dict(id='en10-l1-fig1',lesson=L['id'],after=4,title='Simple Future',caption='will و be going to',source='Vision 1، چاپ ۱۴۰۳، ص ۲۵–۲۹ (بازطراحی)',
 svg=compare('be going to','will',['am/is/are + going to + V','برنامهٔ از قبل','پیش‌بینی با نشانه','It\'s going to rain.'],['will + V (برای همه)','won\'t + V','Will + S + V ?','They will save nature.'])))
figures.append(dict(id='en10-l1-fig2',lesson=L['id'],after=7,title='Nouns',caption='انواع اسم و جمع',source='Vision 1، چاپ ۱۴۰۳، ص ۳۴–۳۹ (بازطراحی)',
 svg=tree('Noun',['person/animal: farmer, a cow','place: school, sea','thing: computer, book','idea: pain, danger','plural: books, buses / men, feet, wolves','common: boy | Proper: Damavand'],2)))
