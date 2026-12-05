from e_base import *
lessons=[]; figures=[]

# ───────── Vision 1 — Lesson 2: Wonders of Creation ─────────
L=basee(10,2,'wonders-of-creation','Wonders of Creation','شگفتی‌های آفرینش',
 'گفت‌وگوی رصدخانه (سیاره‌ها)، واژگان بدن و آسمان، متن A Wonderful Liquid (خون)، گرامر صفت و مقایسه: as … as، صفت برتر (-er / more … than) و صفت عالی (the -est / the most)، راهبرد گفت‌وگو «پرسیدن جزئیات»، آهنگ خیزان (rising intonation) و نگارش: صفت (انواع، جایگاه، املای -er/-est).',
 'سه جای اصلی اشتباه: ۱. صفت‌های کوتاه -er/-est می‌گیرند ولی صفت‌های بلند more/most (more beautiful ✓، beautifuller ✗)؛ ۲. صفت عالی همیشه با the می‌آید (the tallest)؛ ۳. شکل‌های بی‌قاعده: good → better → the best، bad → worse → the worst، far → farther → the farthest، many/much → more → the most. املای big → bigger (دو g) و easy → easier (y → i) هم زیاد پرسیده می‌شود.',
 ['پایه از صفر انگلیسی ۳: صفت و اسم چیست.','پایه از صفر انگلیسی ۴: فعل to be (صفت بعد از be می‌آید).'],
 (43,69))
L['steps']=[intro(L,['Get Ready (سیاره‌ها، مورچه، بدن، شتر)','Conversation: Alireza و Ms. Tabesh در رصدخانه','New Words and Expressions','Reading: A Wonderful Liquid','Grammar: Adjectives، as … as، Comparative، Superlative','Listening & Speaking: پرسیدن جزئیات + Pronunciation: rising intonation','Writing: Adjectives (انواع، جایگاه، املا)'],'🌌 آیهٔ آغاز درس (کتاب، ص ۴۳: And of Allah’s Signs of Power is the creation of the heavens and the Earth — Al-Rum 22):\n{{Q:30:22~0-5|¶و از نشانه‌های [قدرت] او آفرینش آسمان‌ها و زمین است}}'),
dict(t='Conversation و واژگان جدید',b='''🗣️ Conversation (کتاب، ص ۴۷): علیرضا در «رصدخانه» با خانم تابش حرف می‌زند:
Ms. Tabesh: Are you interested in the planets?
Alireza: Yes! They are really interesting for me, but I don’t know much about them.
Ms. Tabesh: … they go around the Sun in different orbits … Some are rocky like Mars, some have rings like Saturn and some have moons like Uranus.
… we can see the planets nearer to us without a telescope, such as Mercury, Venus, Mars, Jupiter and Saturn. We can see Uranus and Neptune only with powerful telescopes.
Alireza: And which planet is the largest of all? — Ms. Tabesh: Jupiter is the largest one. It has more than sixty moons.
⟸ نکتهٔ گرامری داخل گفت‌وگو: nearer (صفت برتر)، the largest (صفت عالی)، powerful/rocky/interesting (صفت).
📚 واژگان Conversation: near = نزدیک | rocky = سنگی | orbit = مدار | powerful = قوی، پرقدرت | telescope = تلسکوپ | observatory = رصدخانه | planet = سیاره | ring = حلقه | moon = ماه، قمر
📚 New Words A (کتاب، ص ۴۸–۴۹):
'''+vocab([('liquid','مایع','Water is a type of liquid.'),('drop','قطره','There are some drops of paint on his shirt.'),('cell','سلول، یاخته','Blood cells are red and white.'),('thousand','هزار','About one thousand people live in this village.'),('type','نوع','There are many different types of microbes.'),('useful','مفید','Doing daily exercise is useful for everyone.'),('famous for','مشهور به','Gahar Lake is famous for its clear water.'),('pump','پمپ کردن، تلمبه زدن','The heart pumps blood round the body.')])+'''
📚 New Words B:
'''+vocab([('healthy','۱. سالم ۲. مفید برای بدن','A healthy breakfast can give you more energy.'),('defend','دفاع کردن از','The brave soldiers defended our country.'),('carry','حمل کردن','Monkeys carry their babies all day long.'),('collect','جمع کردن، برداشتن','The school bus collects the children each morning.'),('fact','واقعیت','It’s a fact that Earth goes around the Sun.')]),
 d='planet → orbit → ring / moon\nobservatory + telescope = دیدن آسمان\nheart → pumps → blood (liquid) → cells',
 m='«observatory» را از observe (مشاهده کردن) بشناس.'),
dict(t='Reading: A Wonderful Liquid',b='''📖 خلاصهٔ متن (کتاب، ص ۵۰):
• The human body is a real wonder … One of the most important parts of the body is blood. The heart pumps this red liquid around the body. This keeps us healthy and alive.
• More than half of blood is plasma. This is a clear and yellow liquid. It carries red and white cells.
• گلبول قرمز: There are millions of red blood cells in one small drop of blood. They carry oxygen round the body and collect carbon dioxide from body parts.
• گلبول سفید: There are thousands of white cells in a drop of blood. They are bigger than red cells. They defend our body against microbes.
• This wonderful liquid is a great gift from Allah. We can thank Allah by keeping our body healthy … eating healthy food and doing daily exercises … to donate our blood to those who need it.
✅ درک مطلب کتاب (ص ۵۱): رنگ پلاسما: yellow؛ راه سالم نگه داشتن بدن: By doing daily exercises؛ تعداد گلبول سفید در یک قطره: thousands.
True/False: There are only white cells in plasma ⟸ F (هم قرمز هم سفید). Red cells are smaller than white cells ⟸ T. The number of red cells is more than white cells ⟸ T (میلیون‌ها در برابر هزاران).''',
 d='blood = plasma (بیش از نصف، زرد و شفاف) + cells\nred cells: millions، کوچک‌تر، oxygen ↔ CO₂\nwhite cells: thousands، بزرگ‌تر، defend against microbes',
 m='«قرمز = میلیون و اکسیژن؛ سفید = هزار و سرباز».'),
dict(t='Grammar: Adjectives، as … as، Comparative، Superlative',b='''📐 صفت (Adjective) (کتاب، ص ۵۲–۵۷): کلمه‌ای که اسم را توصیف می‌کند. کتاب: Look at the blue sky! / I just watched an interesting movie. / Robert’s father is a very tall man.
۱. برابری: as + صفت + as ⟸ کتاب: Sara is as kind as Neda. / Our class is as big as your class. / Tigers are as dangerous as lions.
۲. صفت برتر (Comparative) — مقایسهٔ دو چیز + than:
• صفت کوتاه + er + than ⟸ کتاب: Damavand is taller than Dena. / Asia is bigger than Europe. / Mars is smaller than Jupiter.
• more + صفت بلند + than ⟸ کتاب: This problem is more difficult than that one. / Persian zebras are more beautiful than African zebras. / Sharks are more dangerous than whales.
۳. صفت عالی (Superlative) — بیش از دو چیز، «ترین»، همیشه با the:
• the + صفت کوتاه + est ⟸ کتاب: Damavand is the tallest mountain of Iran. / Karoon is the longest river of Iran. / Jupiter is the largest of all.
• the most + صفت بلند ⟸ کتاب: This is the most difficult problem of the book. / Sharks … are the most dangerous animals of the sea.
۴. بی‌قاعده‌ها (Hint کتاب، ص ۵۶): good → better → the best | bad → worse → the worst | far → farther → the farthest | many / much → more → the most
تمرین کتاب (ص ۵۷): Gold is more expensive than silver. Gold is the most expensive metal of the world.''',
 d='as + adj + as (برابر)\nadj-er + than / more + adj + than (برتر)\nthe + adj-est / the most + adj (عالی)\ngood-better-best | bad-worse-worst | far-farther-farthest',
 m='«دو تا = than؛ سه تا و بیشتر = the … est».'),
dict(t='Listening & Speaking + Pronunciation',b='''🗣️ Speaking Strategy: Asking about details (کتاب، ص ۵۸): با صفت دربارهٔ کیفیت، اندازه، سن و رنگ چیزی سؤال کن:
How was the movie? — It was very interesting. I am going to watch it again.
Was it an old film? — Yeah, actually it was black and white.
الگوها: How is (was) …? — It is (was) interesting / beautiful / nice. | What color is it? — It is black / white / yellow. | Was it a modern house? — Yes, it was. (No, it was an old house.)
🎧 Pronunciation: آهنگ خیزان (Rising Intonation) (کتاب، ص ۶۰): «When you check information, use rising intonation». کتاب:
• Is this your new car? ↗
• Was the book interesting? ↗
• Is this problem easier than that one? ↗
• Are they the most expensive houses in this city? ↗
⟸ سؤال بله/نه (وارسی اطلاعات) ↗ ؛ سؤال wh و جملهٔ خبری ↘ (از درس ۱).
تمرین کتاب (ص ۶۱): How was your trip? ↘ / Is it true? ↗''',
 d='Yes/No question ↗ (check information)\nWh-question ↘ | Statement ↘',
 m='«سؤال بله/نه = صدا بالا می‌رود چون منتظر بله یا نه هستی».'),
dict(t='Writing: Adjectives (صفت)',b='''✍️ صفت (کتاب، ص ۶۲–۶۷): «An adjective describes a noun». صفت دربارهٔ این‌ها اطلاعات می‌دهد:
۱. Quality / Opinion (کیفیت/نظر): nice, neat, boring — a beautiful flower
۲. Size (اندازه): small, tall, short — a big cat
۳. Age (سن): young, new, modern — an old tree
۴. Color (رنگ): black, red, dark — a blue sky
۵. Nationality (ملیت): Iranian, German, Chinese — African lions
۶. Material (جنس): wooden, rocky, golden — plastic balls
📍 جایگاه صفت (Place of Adjectives):
• پیش از اسم: an interesting planet / two small moons / red cells
• بعد از فعل be: Human body is amazing. / She was so happy. / Venus is smaller than Earth.
🔡 Spelling Hint (کتاب، ص ۶۶):
• یک‌هجایی با «بی‌صدا + صدادار + بی‌صدا» ⟸ حرف آخر دو تا می‌شود: hot → hotter → the hottest، big → bigger → the biggest، red → redder → the reddest
• صفت مختوم به y ⟸ y → i: easy → easier → the easiest، cloudy → cloudier، happy → happier → the happiest
تمرین کتاب (ص ۶۷): angry → angrier → the angriest | strong → stronger → the strongest | hot → hotter → the hottest | far → farther → the farthest | neat → neater → the neatest | ugly → uglier → the ugliest''',
 d='Opinion · Size · Age · Color · Nationality · Material\nقبل از اسم | بعد از be\nhot→hotter (دو t) | easy→easier (y→i)',
 m='«صفت در انگلیسی پیش از اسم می‌نشیند: a blue sky، نه a sky blue».')]
L['ex']=[
('کتاب: Asia is ……… Europe. (big)','bigger than — مقایسهٔ دو چیز؛ big یک‌هجایی است و g دو تا می‌شود.','biger و more big غلط‌اند.'),
('کتاب: Jupiter is ……… of all. (large)','the largest — مقایسه با همهٔ سیاره‌ها (بیش از دو) و صفت کوتاه: the + est.','largest بدون the غلط است.'),
('کتاب: Sharks are ……… whales. (dangerous)','more dangerous than — صفت بلند (سه‌هجایی) با more.','dangerouser غلط است.'),
('کتاب (ص ۵۷): Gold is ……… metal of the world. (expensive)','the most expensive — صفت عالی بلند.','—'),
('شکل برتر و عالی good، bad و far؟','good → better → the best | bad → worse → the worst | far → farther → the farthest','gooder و baddest وجود ندارند.'),
('معنی جملهٔ کتاب: «Tigers are as dangerous as lions.»','ببرها «به اندازهٔ» شیرها خطرناک‌اند (برابری با as … as).','بین دو as صفت ساده می‌آید، نه برتر: as more dangerous as ✗.'),
('شکل برتر و عالی easy و hot را بنویس.','easier → the easiest؛ hotter → the hottest','easyer و hoter غلط‌اند.'),
('نوع صفت را بگو: wooden، Iranian، modern، tall','wooden = Material (جنس)، Iranian = Nationality، modern = Age، tall = Size','—'),
('در متن Reading، گلبول‌های سفید چه کاری می‌کنند و از گلبول‌های قرمز بزرگ‌ترند یا کوچک‌تر؟','They defend our body against microbes؛ They are bigger than red cells.','—'),
('آهنگ کدام جمله خیزان (↗) است؟ «Was the book interesting?» یا «How was your trip?»','Was the book interesting? ↗ — سؤال بله/نه برای وارسی اطلاعات. How was your trip? ↘ (سؤال wh).','—'),
('جای صفت را درست کن (تألیفی): «She has a dress red.»','She has a red dress. — صفت پیش از اسم می‌آید.','—'),
]
L['mini']=('Vision 1 · Lesson 2 — Damavand is ……… mountain of Iran. (تألیفی)',['taller','the tallest','tallest than','the most tall'],1,'مقایسه با همهٔ کوه‌های ایران است، پس صفت عالی؛ tall کوتاه است ⟸ the tallest. کتاب: Damavand is the tallest mountain of Iran.')
L['keys']=['as + صفت + as (برابری)','صفت کوتاه + er + than / more + صفت بلند + than','the + صفت + est / the most + صفت','بی‌قاعده: better/best، worse/worst، farther/farthest، more/most','Rising intonation برای سؤال بله/نه','انواع صفت (۶ نوع) و جایگاه آن']
L['traps']=['صفت عالی بدون the غلط است.','more و er با هم نمی‌آیند (more bigger ✗).','big → bigger (دو g)، easy → easier (y → i).']
L['gloss']=[('observatory','رصدخانه'),('orbit','مدار'),('liquid','مایع'),('cell','سلول، یاخته'),('defend','دفاع کردن'),('collect','جمع کردن'),('comparative','صفت برتر (-er / more)'),('superlative','صفت عالی (the -est / the most)')]
L['min']=60
lessons.append(L)
figures.append(dict(id='en10-l2-fig1',lesson=L['id'],after=4,title='Comparatives & Superlatives',caption='مقایسهٔ صفت‌ها: برابری، برتر، عالی',source='Vision 1، چاپ ۱۴۰۳، ص ۵۳–۵۷ (بازطراحی)',
 svg=chain(['as tall as — برابر (Sara is as kind as Neda.)','taller than / more beautiful than — برتر، دو چیز','the tallest / the most beautiful — عالی، بیش از دو چیز','good → better → the best | bad → worse → the worst'],'Adjective: tall / beautiful')))
figures.append(dict(id='en10-l2-fig2',lesson=L['id'],after=6,title='Types of Adjectives',caption='شش نوع صفت در کتاب',source='Vision 1، چاپ ۱۴۰۳، ص ۶۲–۶۴ (بازطراحی)',
 svg=tree('Adjective describes a noun',['Quality/Opinion: a beautiful flower','Size: a big cat','Age: an old tree','Color: a blue sky','Nationality: African lions','Material: plastic balls'],2)))

# ───────── Vision 1 — Lesson 3: The Value of Knowledge ─────────
L=basee(10,3,'value-of-knowledge','The Value of Knowledge','ارزش دانش',
 'گفت‌وگوی کتابخانه (دانشمندان ایرانی)، واژگان تلاش و پژوهش، متن No Pain No Gain (ادیسون)، گرامر گذشتهٔ استمراری (was/were + V-ing) با when و while، ضمیرهای انعکاسی/تأکیدی (myself … themselves)، راهبرد «تعریف کردن داستان»، تکیهٔ تأکیدی (emphatic stress) و نگارش: فعل (کنشی و حالتی).',
 'سه جای اصلی اشتباه: ۱. گذشتهٔ استمراری = was/were + فعل ing؛ با I/he/she/it «was» و با you/we/they «were»؛ ۲. در جمله‌های when، کار طولانیِ پس‌زمینه استمراری است و کار کوتاهِ قطع‌کننده گذشتهٔ ساده (Newton was sitting under a tree when an apple hit his head)؛ ۳. فعل‌های حالتی (know، love، like، want، need، believe، remember) معمولاً استمراری نمی‌شوند (I don’t know ✓، I am not knowing ✗).',
 ['پایه از صفر انگلیسی ۷: گذشتهٔ ساده و فعل‌های بی‌قاعده.','پایه از صفر انگلیسی ۴: was / were و ضمیرها.'],
 (71,95))
L['steps']=[intro(L,['Get Ready (اختراع‌ها و دانشمندان)','Conversation: Roya و Mahsa (کتاب «دانشمندان مشهور ایرانی»)','New Words and Expressions','Reading: No Pain No Gain','Grammar: Past Progressive (was/were + V-ing)','Grammar: Self Pronouns (myself … themselves)','Speaking: Narrating a story + Pronunciation: emphatic stress','Writing: Verbs (action / state؛ simple / continuous)'],'📜 سخن آغاز درس (کتاب، ص ۷۱، از پیامبر اکرم(ص)): «Seek knowledge from the cradle to the grave» (معادل رایج فارسی، در کتاب نیامده: «ز گهواره تا گور دانش بجوی»).'),
dict(t='Conversation و واژگان جدید',b='''🗣️ Conversation (کتاب، ص ۷۶): رویا و مهسا از کتابخانه بیرون می‌آیند:
Roya: When I came in, you were reading a book. What was it?
Mahsa: I was reading a book about famous Iranian scientists.
Roya: But such books are not very interesting. — Mahsa: At first I had the same idea, believe me!
Mahsa: … Razi taught medicine to many young people while he was working in Ray Hospital. Or Nasireddin Toosi built Maragheh Observatory when he was studying the planets.
Roya: Cool! What was the name of the book? — Mahsa: Famous Iranian Scientists.
⟸ گرامر داخل گفت‌وگو: you were reading / I was reading / while he was working / when he was studying (گذشتهٔ استمراری).
📚 واژگان Conversation: medicine = پزشکی؛ دارو | famous = مشهور | build (built) = ساختن | Believe me! = باور کن! | Cool! = عالی!
📚 New Words A (کتاب، ص ۷۷–۷۸):
'''+vocab([('try hard','سخت تلاش کردن','Melika tries hard to learn English.'),('energetic','پرانرژی','Babak is an energetic boy.'),('experiment','آزمایش','The students do experiments in the school laboratory.'),('laboratory','آزمایشگاه',''),('grow up','بزرگ شدن','Children grow up rapidly.'),('research','پژوهش','She is doing research on blood cells.'),('weak','ضعیف','He has the flu and feels weak.'),('success','موفقیت','No success is possible without hard work.'),('invent','اختراع کردن','Edison invented the first light bulb.')])+'''
📚 New Words B (ص ۷۹):
'''+vocab([('solve','حل کردن','We can help you solve your problems.'),('develop','رشد دادن، پیشرفت کردن','This book can develop your speaking skill.'),('belief','باور، اعتقاد','Her belief in Allah gave her hope during difficult times.'),('quit / give up','دست کشیدن از، ترک کردن','Fortunately, his father is going to quit smoking.'),('thousands of','هزاران','There are thousands of things I want to do.')]),
 d='try hard → experiment / research → solve → invent → success\nquit = give up (≠ try hard)',
 m='«No pain, no gain»: بدون try hard هیچ success نیست.'),
dict(t='Reading: No Pain No Gain',b='''📖 خلاصهٔ متن (کتاب، ص ۸۰) — معادل فارسی کتاب: «نابرده رنج گنج میسر نمی‌شود»:
• Human knowledge develops with scientists’ hard work … They never felt weak when they were studying. They never gave up when they were doing research.
• Thomas Edison: As a young boy, Edison was very interested in science. He was very energetic and always asked questions. Sadly, young Edison lost his hearing at the age of 12. He did not attend school and learned science by reading books in the library himself.
• Edison was famous for doing thousands of experiments … He said, “I never quit until I get what I’m after”. Edison had more than 1,000 inventions …
• … the key to their success is their hard work and belief in themselves. If you want to get what you want, work hard and never give up.
✅ درک مطلب کتاب (ص ۸۱): Where did Edison learn science? ⟸ In the library | How did Edison find answers to problems? ⟸ By doing many experiments | Which is not true about scientists? ⟸ They feel weak.
True/False: Edison finally lost his interest in inventing things ⟸ F (he never lost his interest in making things). Hard work is the key to scientists’ success ⟸ T.
📖 متن‌های گرامر (ص ۸۲): طاهره صفارزاده (ترجمهٔ قرآن، ۱۳۸۰) و الکساندر فلمینگ (پنی‌سیلین): He found a new medicine when he was working on antibiotics.''',
 d='Edison: energetic → lost hearing at 12 → library himself → thousands of experiments → 1,000+ inventions → success\nkey = hard work + belief in themselves',
 m='«Edison خودش (himself) در کتابخانه علم یاد گرفت».'),
dict(t='Grammar 1: Past Progressive (گذشتهٔ استمراری)',b='''📐 گذشتهٔ استمراری (کتاب، ص ۸۳–۸۵): کاری که در یک لحظهٔ گذشته «در جریان» بود.
ساختار: فاعل + was / were + فعل + ing
• I / he / she / it / Ali ⟸ was | you / we / they ⟸ were
• مثبت ⟸ کتاب: The scientist was doing research in his laboratory during 1370. / Newton was sitting under a tree when an apple hit his head.
• منفی (wasn’t / weren’t) ⟸ کتاب: Tina wasn’t reading a novel when her mother came in. She was studying her English book.
• سؤالی (Was / Were + فاعل + V-ing؟) ⟸ کتاب: Was Mahsa doing her homework when her mother called? / Were they talking when the teacher came in?
🔗 when و while:
• کار طولانی (استمراری) + when + کار کوتاه (گذشتهٔ ساده) ⟸ He was working on a difficult problem at 4 when the power went out.
• while + کار طولانی (استمراری) ⟸ کتاب: Razi taught medicine … while he was working in Ray Hospital.
✍️ تمرین E کتاب (ص ۸۵) — جواب‌ها: It was raining yesterday. I was sitting in the living room. I was watching a movie … Jamshid was very interested in numbers … he invented many interesting things when he was solving math problems … this scientist had a very short life. Someone killed him when he was working in his observatory. He was only 42 years old.''',
 d='S + was/were + V-ing\nlong action (was/were V-ing) ─── when ─── short action (V2)\nwhile + was/were V-ing',
 m='«استمراری = فیلم در حال پخش؛ گذشتهٔ ساده = یک عکس که وسطش گرفته شد».'),
dict(t='Grammar 2: Self Pronouns (ضمیرهای انعکاسی/تأکیدی)',b='''📐 ضمیرهای self (کتاب، ص ۸۶):
I → myself | you → yourself | he → himself | she → herself | it → itself | we → ourselves | you (جمع) → yourselves | they → themselves
کتاب: Zahra did the experiment herself. / Amir … himself. / The computer … itself. / Maryam and I … ourselves. / You and your friends … yourselves. / The scientists … themselves.
دو جایگاه (هر دو در کتاب):
• آخر جمله ⟸ Alexander Graham Bell invented the telephone himself. / Marie Curie found uranium herself.
• درست بعد از فاعل (برای تأکید) ⟸ Alexander Graham Bell himself invented the telephone. / Marie Curie herself found uranium.
⟸ معنی: «خودش/خودم/…» یعنی کار را شخصاً و بدون کمک دیگری انجام داده است.
⚠️ جمع‌ها با selves: ourselves، yourselves، themselves (نه themself).''',
 d='my+self | your+self | him+self | her+self | it+self\nour+selves | your+selves | them+selves',
 m='«یک نفر = self؛ چند نفر = selves».'),
dict(t='Speaking + Pronunciation',b='''🗣️ Speaking Strategy: Narrating a story (کتاب، ص ۸۷): برای تعریف داستان، گذشتهٔ ساده و استمراری را با هم بیاور؛ استمراری «پس‌زمینه» را می‌سازد:
Last night at 8 o’clock we were sitting in the hall. We were talking about our day. Suddenly we heard a noise. My father went out to see what was making the noise. … We saw a kitty in the kitchen. It was eating a cookie.
الگوها: What were you doing (yesterday at 8)? / What was happening (yesterday at 8)?
🎧 Pronunciation: تکیهٔ تأکیدی (Emphatic Stress) (کتاب، ص ۸۹): «When you want to put special emphasis on something, you say it more strongly». کتاب:
• Were you doing the research? — No, ALI was.
• Who broke the window? — It wasn’t ME.
• Is it Jim’s car over there? — No, his car is WHITE.
تمرین کتاب (ص ۹۰): Mina’s dress is white. ⟸ با تکیه روی هر کلمه معنی عوض می‌شود (MINA’s: نه لباس کس دیگر؛ DRESS: نه چیز دیگرش؛ WHITE: نه رنگ دیگر).''',
 d='Background: was/were V-ing\nEvent: V2 (suddenly…)\nEmphatic stress = کلمهٔ مهم را محکم بگو',
 m='«کلمه‌ای که می‌خواهی درستش کنی را بلندتر بگو».'),
dict(t='Writing: Verbs (فعل)',b='''✍️ فعل (کتاب، ص ۹۱–۹۳): «A verb is a word that expresses an action or a state of being».
۱. Action verbs (فعل کنشی): کار و حرکت ⟸ کتاب: He is writing a letter. / The children went to school by bus yesterday. / My brother drinks milk every day.
۲. State verbs (فعل حالتی): احساس، فکر و حس ⟸ کتاب: We believe in Allah. / We love our country. / She feels happy.
ساده یا استمراری؟
• فعل کنشی ⟸ هر دو شکل: I cleaned my room yesterday. / I am cleaning my room now.
• فعل حالتی ⟸ معمولاً فقط ساده: I don’t know the name of the street. / Kids love chocolate.
✍️ تمرین B کتاب (ص ۹۳) — جواب‌ها: I don’t like reading newspapers. | At 3 o’clock yesterday, I needed a taxi. | She is watching television at the moment. | I want to go to the cinema tonight. | Unfortunately, he didn’t remember my name.
⟸ like، need، want، remember حالتی‌اند؛ watch کنشی است و at the moment استمراری می‌خواهد.''',
 d='Action: write, go, drink, clean → simple / continuous\nState: know, love, like, want, need, believe, remember → simple',
 m='«فعل حالتی = چیزی که در ذهن و دل است، نه در دست و پا».')]
L['ex']=[
('کتاب: Newton ……… under a tree when an apple hit his head. (sit)','was sitting — کار طولانیِ پس‌زمینه (استمراری)، و افتادن سیب کار کوتاه (گذشتهٔ ساده).','sat هم از نظر دستوری ممکن است ولی معنی «در حال نشستن بود» را نمی‌دهد.'),
('کتاب: Tina ……… a novel when her mother came in. She was studying her English book. (not / read)','wasn’t reading','weren’t برای Tina (سوم‌شخص مفرد) غلط است.'),
('سؤالی کن (کتاب): They were talking when the teacher came in.','Were they talking when the teacher came in?','—'),
('کتاب (ص ۸۵): Someone (was killing / killed) him when he (worked / was working) in his observatory.','killed — was working؛ کشتن کار کوتاه است و کار کردن در رصدخانه پس‌زمینهٔ طولانی.','—'),
('ضمیر مناسب (کتاب): Marie Curie found uranium ………','herself','himself برای زن و itself برای انسان غلط است.'),
('ضمیر مناسب (کتاب): The scientists did the experiment ………','themselves','themself و theirselves غلط‌اند.'),
('کدام درست است؟ (کتاب، ص ۹۳) I (don’t like / am not liking) reading newspapers.','don’t like — like فعل حالتی است و استمراری نمی‌شود.','—'),
('کدام درست است؟ (کتاب، ص ۹۳) She (watches / is watching) television at the moment.','is watching — at the moment و watch فعل کنشی است.','—'),
('در Reading، ادیسون علم را کجا و چگونه یاد گرفت؟','He learned science by reading books in the library himself (او به مدرسه نرفت).','گزینهٔ «At school» در درک مطلب کتاب غلط است.'),
('تکیهٔ تأکیدی (کتاب): «Were you doing the research? — No, Ali was.» کدام کلمه محکم گفته می‌شود؟','Ali — چون اطلاعات غلط (you) را با Ali اصلاح می‌کند.','—'),
('معنی واژه در جملهٔ کتاب: «Fortunately, his father is going to quit smoking.»','quit = ترک کردن، دست کشیدن (هم‌معنی give up).','—'),
]
L['mini']=('Vision 1 · Lesson 3 — I ……… a book when the phone rang. (تألیفی)',['was reading','read','were reading','am reading'],0,'کار طولانی (کتاب خواندن) در جریان بود و زنگ تلفن کار کوتاه بود؛ با I فعل was ⟸ was reading.')
L['keys']=['was/were + V-ing؛ wasn’t/weren’t؛ Was/Were + S + V-ing؟','کار طولانی (استمراری) + when + کار کوتاه (گذشتهٔ ساده)؛ while + استمراری','myself … themselves: آخر جمله یا بعد از فاعل','Emphatic stress برای اصلاح و تأکید','فعل کنشی/حالتی؛ حالتی‌ها استمراری نمی‌شوند']
L['traps']=['I/he/she/it ⟸ was؛ you/we/they ⟸ were.','know، love، like، want، need، remember معمولاً استمراری نمی‌شوند.','جمع ضمیر انعکاسی: selves.']
L['gloss']=[('experiment','آزمایش'),('research','پژوهش'),('invent','اختراع کردن'),('quit / give up','ترک کردن'),('belief','باور'),('past progressive','گذشتهٔ استمراری'),('self pronoun','ضمیر انعکاسی/تأکیدی'),('state verb','فعل حالتی')]
L['min']=60
lessons.append(L)
figures.append(dict(id='en10-l3-fig1',lesson=L['id'],after=4,title='Past Progressive + when',caption='کار طولانی و کار کوتاه در گذشته',source='Vision 1، چاپ ۱۴۰۳، ص ۸۳–۸۵ (بازطراحی)',
 svg=chain(['Newton was sitting under a tree (کار طولانی: was + V-ing)','when (درست همان لحظه)','an apple hit his head (کار کوتاه: گذشتهٔ ساده)'],'Past Progressive')))
figures.append(dict(id='en10-l3-fig2',lesson=L['id'],after=7,title='Action vs State Verbs',caption='فعل کنشی و حالتی',source='Vision 1، چاپ ۱۴۰۳، ص ۹۱–۹۳ (بازطراحی)',
 svg=compare('State verbs','Action verbs',['know, love, like','want, need, believe','فقط ساده: I don’t know.'],['write, go, drink','clean, watch, read','ساده و استمراری: I am cleaning.'])))

# ───────── Vision 1 — Lesson 4: Traveling the World ─────────
L=basee(10,4,'traveling-the-world','Traveling the World','سفر به دور دنیا',
 'گفت‌وگوی آژانس مسافرتی (Diego و Carlos)، واژگان سفر و گردشگری، متن Iran: A True Paradise، گرامر فعل‌های وجهی can، may، must، should و حرف‌های اضافهٔ زمان و مکان (in / on / at)، راهبرد «پرسیدن دربارهٔ اجبار و امکان»، تکیهٔ تقابلی (contrastive stress) و نگارش: قید حالت (-ly و بی‌قاعده‌ها).',
 'سه جای اصلی اشتباه: ۱. بعد از can/may/must/should فعل ساده بدون to و بدون s می‌آید (She must get ✓، She must to get ✗، She musts ✗)؛ ۲. معنی‌ها: must = باید (اجبار قوی)، should = بهتر است (توصیه)، may = ممکن است/اجازه، can = توانستن؛ must not = نباید (ممنوع)؛ ۳. قید حالت از صفت + ly ساخته می‌شود ولی fast، hard، late بی‌تغییرند و good → well.',
 ['پایه از صفر انگلیسی ۶: فعل کمکی و شکل سادهٔ فعل.','پایه از صفر انگلیسی ۳: صفت و قید.'],
 (97,119))
L['steps']=[intro(L,['Get Ready (پاسپورت، آژانس، مقصدها)','Conversation: Diego و Carlos Sabato (آژانس مسافرتی مادرید)','New Words and Expressions','Reading: Iran: A True Paradise','Grammar: Modals (can, may, must, should)','Grammar: Prepositions of Time and Place','Speaking: obligations/possibilities + Pronunciation: contrastive stress','Writing: Adverbs of manner'],'🧭 آیهٔ آغاز درس (کتاب، ص ۹۷: Travel in the Earth and see how He makes the first creation — Al-Ankabut 20):\n{{Q:29:20~0-8|¶بگو در زمین بگردید و بنگرید که [خدا] چگونه آفرینش را آغاز کرده است}}'),
dict(t='Conversation و واژگان جدید',b='''🗣️ Conversation (کتاب، ص ۱۰۲): دیه‌گو، گردشگر اسپانیایی، با کارلوس سباتو، کارمند آژانس مسافرتی در مادرید:
Diego: … I am planning for my summer vacation … I want to visit Asia, but I am not sure about my destination. Do you have any suggestion?
Carlos: Well, you may have some choices. You can visit China. It is famous for the Great Wall.
Diego: Yes, but I was in Beijing two years ago.
Carlos: What about India? In fact, the Taj Mahal is a popular destination, but it is hot in summer. Probably Iran is the best choice.
Carlos: … Iran is a four-season country. It has many historical sites and amazing nature. Also, its people are very kind and hospitable.
Diego: … how can I get more information about Iran? — Carlos: You can check this booklet or may see our website.
⟸ گرامر داخل گفت‌وگو: may have، can visit، can get، may see (فعل وجهی).
📚 واژگان Conversation: plan = برنامه‌ریزی کردن | agent = نماینده، کارگزار (travel agent) | choice = انتخاب | probably = احتمالاً | hospitable = مهمان‌نواز | suggestion = پیشنهاد | destination = مقصد
📚 Get Ready (ص ۹۹–۱۰۱): passport (Everyone needs this to travel abroad) | travel agency | tourist attractions | pilgrims = زائران | booklet = کتابچه | sites = مکان‌ها (historical sites) | vacation = تعطیلات
📚 New Words A (ص ۱۰۳):
'''+vocab([('international','بین‌المللی','Mehrabad is one of the first international airports of Iran.'),('pyramid','هرم','There are more than 100 pyramids in Egypt.'),('ancient','باستانی','Ancient wind towers of Iran are attractive to tourists.'),('attractive','جذاب',''),('billion','میلیارد','Around one billion people live in India.'),('across','از میان، در سراسر','Camels can travel across hot and dry deserts with little food and water.')])+'''
📚 New Words B (ص ۱۰۴):
'''+vocab([('entertainment','سرگرمی','He plays the piano only for his entertainment.'),('domestic','داخلی','Domestic flights are cheaper than international flights.'),('culture','فرهنگ','Alice is studying Persian language and culture.'),('range','مجموعه، طیف','This shop sells a wide range of garden fruits.')]),
 d='domestic ≠ international\ntourist → destination → attractions / historical sites\npilgrims → holy shrines',
 m='«domestic = داخل خانه (کشور خودت)؛ abroad = بیرون از کشور».'),
dict(t='Reading: Iran: A True Paradise',b='''📖 خلاصهٔ متن (کتاب، ص ۱۰۵):
• Every year, about one billion tourists travel around the world. Tourism is traveling for entertainment, health, sport or learning about the culture of a nation.
• Tourism can be domestic or international. Domestic tourists travel to different parts of their own country. International tourists travel abroad.
• Egypt is one of the oldest countries of Africa. It is famous for its wonderful pyramids. France, Italy and Spain are three beautiful European countries … Brazil, Peru and Chile are in South America. They are famous for their ancient history and amazing nature.
• In Asia, Iran is a great destination … Iran is a four-season country and tourists can find a range of activities from skiing to desert touring … Many Muslims also travel to Iran and go to holy shrines in Mashhad, Qom and Shiraz. Iranian people are hospitable and kind …
✅ درک مطلب کتاب (ص ۱۰۶): Which one is a four-season country? ⟸ Iran | South American countries are famous for ⟸ amazing nature | pyramids ⟸ Africa.
True/False: Holy shrines in Iran are destinations only for domestic tourists ⟸ F (Many Muslims also travel to Iran).''',
 d='Tourism: entertainment | health | sport | culture\nDomestic (داخل کشور) ↔ International (abroad)\nEgypt: pyramids | Europe: France, Italy, Spain | S. America: Brazil, Peru, Chile | Asia: Iran (four seasons, shrines)',
 m='«Iran = چهار فصل در یک کشور: از اسکی تا کویرنوردی».'),
dict(t='Grammar 1: Modals (can, may, must, should)',b='''📐 فعل‌های وجهی (کتاب، ص ۱۰۷–۱۰۹): فاعل + modal + فعل ساده (برای همهٔ فاعل‌ها یکسان، بدون to و بدون s).
• can = توانستن ⟸ کتاب: The translator can speak four languages. / منفی: You cannot (can’t) speak Japanese. / Please help me. I cannot swim.
• may = ممکن است؛ اجازه ⟸ کتاب: The tourists may stay in Iran for two more days. / May I sit down? / منفی: He may not watch TV.
• must = باید (اجبار) ⟸ کتاب: She must get a passport first. / You must drive carefully. / must not = نباید، ممنوع: Children must not eat fast food. It is not good for their health.
• should = بهتر است، باید (توصیه) ⟸ کتاب: Everyone should respect other people’s culture. / We should not (shouldn’t) be careless in a foreign country.
سؤالی: modal + فاعل + فعل ساده؟ ⟸ کتاب: Can you speak Korean? / Must she get a passport first? / Should travelers protect nature?
📖 متن کتاب (ص ۱۰۷): They must get passports and visas … They should go to the embassy … We must not break any rule … We should not write anything on buildings.
✍️ تمرین E کتاب (ص ۱۰۹) — جواب‌ها: When people get the flu, they must visit a doctor. | There are many clouds in the sky. It may rain. | I like to travel to Spain. I should learn Spanish. | He must not do more exercises. His heart is very weak. | You shouldn’t listen to loud music. It hurts your ears.''',
 d='S + can / may / must / should + V\ncan = توانایی | may = احتمال/اجازه | must = اجبار | should = توصیه\nmust not = ممنوع',
 m='«modal مثل will است: بعدش فعل ساده، بی‌s و بی‌to».'),
dict(t='Grammar 2: Prepositions of Time and Place',b='''📐 حرف‌های اضافهٔ زمان (کتاب، ص ۱۱۰):
• in ⟸ the morning / the afternoon / the evening | September / Shahrivar | (the) spring / summer / fall / winter | Norooz | 2016 / 1395
• at ⟸ 8 o’clock | night / noon / midnight / midday | sunrise / sunset
• on ⟸ Wednesday / Friday | Monday morning / Tuesday evening | vacation / holiday
حرف‌های اضافهٔ مکان (کتاب، ص ۱۱۱):
• in ⟸ Tehran / Beirut | Italy / Pakistan | Asia / Europe (شهر، کشور، قاره)
• on ⟸ the table / the desk | page 5
• next to ⟸ the hospital / the post office (کنارِ)
• in front of ⟸ the bank / the station (جلوی)
⚠️ in the morning ولی on Monday morning (وقتی روز هفته بیاید on).''',
 d='TIME: in (ماه، فصل، سال، صبح/عصر) | on (روز، Monday morning) | at (ساعت، night، noon)\nPLACE: in (شهر/کشور/قاره) | on (روی سطح، page 5) | next to | in front of',
 m='«at = نقطه (ساعت)، on = روز، in = بازهٔ بزرگ».'),
dict(t='Speaking + Pronunciation',b='''🗣️ Speaking Strategy: Asking about obligations / possibilities (کتاب، ص ۱۱۲):
May I use your camera for my trip? — Honestly, no. I need it this week. You should buy a camera for yourself.
But I can’t pay for it now … — Well, you may ask Parvin. She can help you.
الگوها (جواب کوتاه با همان modal): May I leave the class? — Yes, you may. | Should they be more careful? — Yes, they should. | Must we drive fast? — No, you must not. | Can he speak French? — No, he can’t.
🎧 Pronunciation: تکیهٔ تقابلی (Contrastive Stress) (کتاب، ص ۱۱۴): «When you want to contrast two things, you say both of them with emphasis». کتاب:
• Were you doing RESEARCH or STUDYING?
• Who broke the window? ALI or AMIR?
• Was Jim’s car WHITE or BLUE?
تمرین کتاب: Do you leave on TUESDAY or THURSDAY? / Is the Taj Mahal in INDIA or CHINA?''',
 d='Q: Modal + S + V ?\nA: Yes, S + modal. / No, S + modal + not.\nA or B? → هر دو با تکیه',
 m='«دو گزینهٔ or = دو کلمهٔ محکم».'),
dict(t='Writing: Adverbs of manner (قید حالت)',b='''✍️ قید (کتاب، ص ۱۱۵–۱۱۷): «An adverb mostly gives more information about the verb». قید حالت می‌گوید کار «چطور» انجام شد و اغلب با ly تمام می‌شود. کتاب:
• It is an easy language. ⟸ We can learn this language easily.
• Bahar is a careful driver. ⟸ She drives carefully.
• The woman was happy. ⟸ She spoke happily.
• Ali is polite. ⟸ He talks politely.
ساختن قید (ص ۱۱۶):
• بیشتر صفت‌ها + ly: slow → slowly، quick → quickly، real → really
• y → ily: angry → angrily، easy → easily
• ble → bly: possible → possibly، probable → probably
بی‌قاعده‌ها (ص ۱۱۷): fast → fast | late → late | hard → hard | good → well
✍️ تمرین کتاب — جواب‌ها: polite → politely، comfortable → comfortably، loud → loudly، wonderful → wonderfully، quiet → quietly، slow → slowly، cruel → cruelly، quick → quickly، suitable → suitably.
تمرین ص ۱۱۷: Hooshang came late to the class yesterday. / The policeman answered the tourists politely. / Can you talk quietly, please? / Behrooz tried hard to answer all questions. / My teacher speaks French well. / The people of the town generously helped poor people.''',
 d='adjective → adverb\ncareful → carefully | easy → easily | possible → possibly\nfast/hard/late → بدون تغییر | good → well',
 m='«صفت کنار اسم، قید کنار فعل».')]
L['ex']=[
('کتاب (ص ۱۰۹): When people get the flu, they (must / can) visit a doctor.','must — اجبار و ضرورت.','—'),
('کتاب: There are many clouds in the sky. It (may / can) rain.','may — احتمال.','can برای توانایی است.'),
('کتاب: He (must not / may not) do more exercises. His heart is very weak.','must not — ممنوعیت به خاطر خطر.','may not یعنی «شاید نکند»، که اینجا معنی را نمی‌رساند.'),
('غلط را پیدا کن (تألیفی): «She musts to get a passport first.»','She must get a passport first. — modal بدون s و بدون to.','—'),
('جواب کوتاه بده (کتاب): Must we drive fast?','No, you must not.','—'),
('حرف اضافه (کتاب): ……… Monday morning / ……… night / ……… September','on Monday morning / at night / in September','in Monday morning غلط است.'),
('حرف اضافه (کتاب): The book is ……… the table. Read the text ……… page 5.','on — on','—'),
('قید بساز (کتاب، ص ۱۱۶): easy، possible، angry','easily، possibly، angrily','easyly و possiblely غلط‌اند.'),
('کتاب (ص ۱۱۷): My teacher speaks French ……… (good)','well — قید بی‌قاعدهٔ good.','goodly وجود ندارد.'),
('کتاب: Behrooz tried ……… to answer all questions. (hard)','hard — قید بی‌قاعده، بدون ly (hardly یعنی «به‌ندرت»).','—'),
('در Reading، دو نوع گردشگری کدام است؟','domestic (داخل کشور خود) و international (سفر به خارج: travel abroad).','—'),
]
L['mini']=('Vision 1 · Lesson 4 — Children ……… eat fast food. It is not good for their health. (تست تألیفی از جملهٔ کتاب)',['may','can','must not','should'],2,'غذای ناسالم برای کودکان ممنوع شده است ⟸ must not (نباید). جملهٔ کتاب، ص ۱۰۸.')
L['keys']=['modal + فعل ساده؛ بدون to و s','can توانایی، may احتمال/اجازه، must اجبار، should توصیه، must not ممنوع','in / on / at برای زمان و مکان','Contrastive stress در سؤال‌های or','قید حالت: ly، ily، bly و بی‌قاعده‌ها (fast, hard, late, well)']
L['traps']=['must not (ممنوع) با don’t have to یکی نیست؛ کتاب فقط must not را آورده است.','on Monday morning ولی in the morning.','hard (سخت) ≠ hardly (به‌ندرت).']
L['gloss']=[('destination','مقصد'),('hospitable','مهمان‌نواز'),('domestic','داخلی'),('international','بین‌المللی'),('entertainment','سرگرمی'),('modal','فعل وجهی (can, may, must, should)'),('preposition','حرف اضافه'),('adverb of manner','قید حالت')]
L['min']=60
lessons.append(L)
figures.append(dict(id='en10-l4-fig1',lesson=L['id'],after=4,title='Modals',caption='چهار فعل وجهی کتاب',source='Vision 1، چاپ ۱۴۰۳، ص ۱۰۷–۱۰۹ (بازطراحی)',
 svg=tree('S + modal + base verb',['can: توانایی — He can speak four languages.','may: احتمال/اجازه — It may rain. / May I sit down?','must: اجبار — She must get a passport.','should: توصیه — We should be careful.','must not: ممنوع — Children must not eat fast food.','Q: Should travelers protect nature?'],2)))
figures.append(dict(id='en10-l4-fig2',lesson=L['id'],after=5,title='in / on / at',caption='حرف اضافهٔ زمان',source='Vision 1، چاپ ۱۴۰۳، ص ۱۱۰ (بازطراحی)',
 svg=chain(['in: the morning، September، summer، 1395 (بازهٔ بزرگ)','on: Friday، Monday morning، vacation (روز)','at: 8 o’clock، night، noon، sunset (نقطه)'],'Prepositions of Time')))
