from e_base import *
lessons=[]; figures=[]

# ───────── Vision 2 — Lesson 1: Understanding People ─────────
L=basee(11,1,'understanding-people','Understanding People','درک دیگران (زبان‌های دنیا)',
 'گفت‌وگو با مترجم صداوسیما (چهار زبان)، واژگان زبان و جامعه، متن Languages of the World و مهارت Scanning، مترادف‌ها، گرامر اسم قابل‌شمارش و غیرقابل‌شمارش + کمیت‌نماها (many/much/a few/a little/…) و واحدهای اندازه (a loaf of …)، عددها پیش از اسم، راهبرد «خرید و پرسیدن قیمت»، تکیهٔ عددهای ten و teen، و نگارش: جملهٔ ساده (فاعل، فعل، مفعول، اطلاعات اضافه).',
 'سه جای اصلی اشتباه: ۱. many / a few / few فقط با اسم قابل‌شمارش جمع و much / a little / little فقط با غیرقابل‌شمارش؛ lots of / a lot of / some با هر دو؛ ۲. اسم غیرقابل‌شمارش (information، bread، water، milk، money) جمع بسته نمی‌شود و با واحد شمرده می‌شود (two loaves of bread، loaf → loaves)؛ ۳. hundred / thousand / million / billion بعد از عدد s نمی‌گیرند (two hundred languages).',
 ['پایه از صفر انگلیسی ۵: جمع بستن اسم و a / an.','پایه از صفر انگلیسی ۳: فاعل، فعل، مفعول.','پایه از صفر انگلیسی ۹: عددها.'],
 (15,47))
L['steps']=[intro(L,['Interesting Facts و Get Ready (زبان کشورها، تابلوها)','Conversation: Meysam و Mr. Saberian (مترجم IRIB)','New Words and Expressions','Reading: Languages of the World + Reading Strategy: Scanning','Vocabulary Development: Synonyms','Grammar: Countable / Uncountable Nouns + Quantifiers + Measure words + Numbers','Speaking: Shopping (prices & numbers) + Pronunciation: ten / teen','Writing: Simple Sentences'],'💡 Interesting Facts (کتاب، ص ۱۵): There are about 7000 languages in the world. / One language dies about every fourteen days. / Deaf people use sign language to communicate. / The Holy Quran is available in more than 100 languages.'),
dict(t='Conversation و واژگان جدید',b='''🗣️ Conversation (کتاب، ص ۱۹–۲۰): میثم، دانش‌آموز دبیرستان، برای پروژهٔ مدرسه با آقای بابک صابریان، مترجم صداوسیما (IRIB)، مصاحبه می‌کند:
Meysam: I heard you know three languages. — Mr. Saberian: Well, actually four languages.
Mr. Saberian: Besides my mother tongue, Persian, I know English, French and Russian well.
Mr. Saberian: I began learning English at school when I was thirteen. Then I began learning French in a language institute when I was fifteen. And I learned Russian when I was a university student in Moscow.
Meysam: Can you use all of them fluently? — Mr. Saberian: I know all of them well, but I use English more.
Meysam: Do you think language learning should start as early as possible? — Mr. Saberian: My experience says interest and hard work are really more important than age.
Mr. Saberian: To be honest, I enjoy using them all, but my favorite language is absolutely my mother tongue!
📚 واژگان Conversation: besides = علاوه بر | mother tongue = زبان مادری | experience = تجربه | absolutely = قطعاً، کاملاً | fluently = روان | to be honest = راستش را بخواهی | point = نکته
📚 New Words A (کتاب، ص ۲۱–۲۲):
'''+vocab([('region','منطقه','Mazandaran is one of the best farming regions of Iran.'),('continent','قاره','Asia is the largest continent of the world.'),('exist','وجود داشتن','Does water really exist on Mars?'),('native','بومی، مادری','Spanish is Diego’s native language.'),('range','در محدوده‌ای بودن (from … to)','Dictionary prices range from $5 to $15.'),('popular','محبوب، رایج','Rice is the most popular food in Iran.'),('percent','درصد','Today, less than 40 percent of people live in villages.'),('imagine','تصور کردن','Imagine you are traveling in space.'),('meet the needs','نیازها را برآوردن','… wind power can meet the needs of the world.'),('century','قرن','We are living in the twenty-first century.'),('by means of','به وسیلهٔ','Our teacher tried to explain the new word by means of sign language.')])+'''
📚 New Words B (ص ۲۳):
'''+vocab([('society','جامعه','We live in an Islamic society.'),('ability','توانایی','Human’s ability to talk makes him different from animals.'),('vary','متفاوت بودن','In some cities, prices vary from shop to shop.'),('make up','تشکیل دادن','China makes up 18% of the world’s population.'),('despite','با وجودِ، علی‌رغمِ','I enjoy the weekend, despite the bad weather.')]),
 d='mother tongue = native language\nEnglish (13, school) → French (15, institute) → Russian (university, Moscow)\ninterest + hard work > age',
 m='«mother tongue = زبانی که از مادر یاد گرفتی».'),
dict(t='Reading: Languages of the World + Scanning',b='''📖 خلاصهٔ متن (کتاب، ص ۲۴–۲۵):
• Language is a system of communication. It uses written and spoken forms … People … exchange knowledge, beliefs, wishes, and feelings through it.
• Languages vary greatly from region to region … today about 7000 languages exist in the world.
• There are more than 2000 languages in Africa, 1000 in the Americas, more than 2250 in Asia, about 230 in Europe, and more than 1300 in Oceania.
• The most popular language in the world is Chinese. More than one billion people in the world speak Chinese. Interestingly, English has fewer native speakers than Chinese, but there are about one billion learners of English …
• About fifty percent of the world’s languages have fewer than 5000 speakers … 204 languages had fewer than 10 speakers and 344 languages had between 10 and 99 speakers. The 548 languages with fewer than 99 speakers make up nearly 8 percent of the world’s languages. We call them ‘endangered languages’.
• All languages are really valuable, despite their differences … we should respect all languages …
🔍 Reading Strategy — Scanning (کتاب، ص ۲۵): برای پیدا کردن سریع یک اطلاعات خاص (عدد، اسم، کلمه): ۱. تصویر روشنی از آنچه دنبالش هستی در ذهن بساز ۲. چشم را سریع روی متن حرکت بده، همهٔ کلمه‌ها را نخوان ۳. وقتی پیدا شد، بایست، جمله را بخوان و علامت بزن.
✅ تمرین A کتاب (ص ۲۶) — جواب‌ها: زبان‌های با کمتر از ۱۰ گوینده ⟸ 204 | درصد زبان‌های در خطر ⟸ 8 | زبان‌های با کمتر از ۹۹ گوینده ⟸ 548 | زبان‌های اقیانوسیه ⟸ 1300 (عدد اضافه: 2250).
تمرین B: زبانی با بیش از یک میلیارد زبان‌آموز ⟸ English | قاره با هزار زبان ⟸ the Americas | زبان با بیشترین گویندهٔ بومی ⟸ Chinese.''',
 d='~7000 languages\nAsia 2250+ | Africa 2000+ | Oceania 1300+ | Americas 1000 | Europe ~230\nChinese: 1 billion+ speakers | English: ~1 billion learners\n548 endangered (<99 speakers) ≈ 8%',
 m='«Scanning = مثل پیدا کردن اسمت در فهرست؛ همه را نمی‌خوانی».'),
dict(t='Vocabulary: Synonyms (مترادف‌ها)',b='''🔤 Synonyms (کتاب، ص ۲۷): «Synonyms are words with similar meanings»؛ مثل hard = difficult و begin = start. یاد گرفتن مترادف راه خوبی برای گسترش واژگان است.
تمرین A کتاب: small = tiny | powerful = strong | quick = fast | simple = easy
تمرین B کتاب — جواب‌ها: amazing = wonderful | seek = search for | quit = give up | fortunately = luckily
تمرین C کتاب (از متن): largely ⟸ greatly (Languages vary greatly) | to form ⟸ make up | to think of ⟸ imagine''',
 d='hard = difficult | begin = start\nsmall = tiny | quick = fast | simple = easy\nquit = give up | seek = search for',
 m='«مترادف = دو لباس برای یک معنی».'),
dict(t='Grammar: Countable / Uncountable Nouns + Quantifiers',b='''📐 اسم قابل‌شمارش و غیرقابل‌شمارش (کتاب، ص ۲۸–۳۱):
• قابل‌شمارش مفرد: a car / a book / a bird / a man
• قابل‌شمارش جمع: two cars / some, many books / lots of, a lot of birds / few, a few men
• غیرقابل‌شمارش: traffic / some, much information / lots of, a lot of chicken soup / little, a little bread
سؤال و جواب (کتاب، ص ۲۹):
• How many cars are there in the street? ⟸ There are two / some / many / lots of / a few / few cars.
• How much information does your teacher need? ⟸ She needs some / much / lots of / a little / little information.
📏 واحدهای اندازه با غیرقابل‌شمارش (Hint کتاب، ص ۳۰): a bottle of water | a cup of tea, coffee | a glass of water, juice | a bag of rice, sugar | a piece of cake, paper | a slice of watermelon, banana | a kilo of meat, rice | a loaf of bread (جمع: two loaves of bread)
✍️ تمرین E کتاب (ص ۳۱) — جواب‌ها: The students need to read many books about history. | Please buy a loaf of bread for breakfast. | Children should drink a lot of milk. | We did not have many visitors this week. | Could you please bring me a glass of water?
🔢 عدد پیش از اسم (کتاب، ص ۳۲–۳۳): a / one car، two … ninety-nine (twenty-one، forty-two …)، one hundred، one thousand، one million، one billion + اسم جمع. عدد + صفت + اسم: two hundred … ten billion Canadian dollars / an interesting movie.''',
 d='Countable: How many? → many / a few / few\nUncountable: How much? → much / a little / little\nBoth: some, lots of, a lot of\nUncountable + unit: a loaf of bread, a glass of water',
 m='«many = دانه‌دانه (شمردنی)، much = کپه‌ای (ریختنی)».'),
dict(t='Speaking + Pronunciation',b='''🗣️ Speaking Strategy: Shopping, asking about prices and numbers (کتاب، ص ۳۴): برای قیمت how much و برای تعداد how many:
May I help you? — Yes, please. I’m looking for some birthday candles.
How many candles do you need? — I need 12 birthday candles.
How much are those? — 20 000 Tomans. — What about these? — 10 000 Tomans. — I think I’ll take these.
الگوها: How much do/does … cost? | How much is it? | How much are they? | How many … are there?
🎧 Pronunciation (کتاب، ص ۳۶):
• «Ten numbers» تکیهٔ قوی روی بخش اول: TWENty، THIRty، FORty، FIFty، SIXty، SEVenty، EIGHTy، NINEty
• «teen numbers» تکیهٔ قوی روی teen: She is almost thirTEEN. / Did you say EIGHTy or eighTEEN?''',
 d='price → How much …?\nnumber → How many …?\n-ty: STRESS first | -teen: stress TEEN',
 m='«TEEN آخرش محکم است، ty اولش».'),
dict(t='Writing: Simple Sentences (جملهٔ ساده)',b='''✍️ جملهٔ ساده (کتاب، ص ۳۷–۴۵): «every simple sentence must have at least a subject and a verb».
• فاعل (subject): کسی یا چیزی که جمله دربارهٔ آن است ⟸ بپرس who / what؟ کتاب: Mahan is sleeping. (Mahan) / The bird does not sing. (The bird) / The apple fell down. / The teacher is hard-working.
• فعل (verb): آنچه جمله دربارهٔ فاعل می‌گوید ⟸ is sleeping / does not sing / fell down / is (hard-working).
• Hint: فاعل اسم یا ضمیر (I, we, he, she, it, you, they) است؛ جمله با حرف بزرگ شروع و با نقطه (period) تمام می‌شود.
• مفعول (object): اسمی که کار رویش انجام می‌شود ⟸ کتاب: The students are drinking milk. / The students learn English. / Mahdi visited his doctor.
• اطلاعات اضافه (additional information): قید مکان، زمان و حالت ⟸ کتاب: Ali will have an exam next week. / Zahra studies English at school. / Yesterday, I saw my teacher in the street. / My brother can speak French fluently.
✍️ تمرین A کتاب (ص ۴۰): «she laughed» ⟸ She laughed. ✓ | «the lion died» ⟸ The lion died. ✓ | «the tree will fall down» ⟸ The tree will fall down. ✓ | «it is very good for children» ⟸ It is very good for children. ✓ | «studying in the library» ✗ (فاعل و فعل کامل ندارد) | «a beautiful lake in the forest» ✗ (فعل ندارد).
تمرین D (ص ۴۳): مفعول‌ها ⟸ English (Mina speaks English) | our neighbors | جمله‌های The boy runs fast، Shadi is working at home و Ali is a smart student مفعول ندارند.''',
 d='S + V (+ O) (+ AI: place / time / manner)\nShe studies English at school every week.\n S     V      O     AI(place) AI(time)',
 m='«جمله بدون فعل مثل ماشین بدون موتور است».')]
L['ex']=[
('کتاب (ص ۳۱): The students need to read (many / much) books about history.','many — books قابل‌شمارش جمع است.','—'),
('کتاب: Please buy (a loaf of / a bottle of) bread for breakfast.','a loaf of — واحد نان.','—'),
('کتاب: Could you please bring me (a glass of / a piece of) water?','a glass of','a piece of برای cake و paper است.'),
('سؤال بساز (تألیفی): ……… milk do you drink each day?','How much — milk غیرقابل‌شمارش است. (کتاب: How much milk do you drink each day?)','How many milk غلط است.'),
('جمع درست (کتاب، ص ۳۰): two ……… of bread','two loaves of bread (loaf → loaves)','two breads و two loafs غلط‌اند.'),
('کدام درست است؟ «three hundreds languages» یا «three hundred languages»؟','three hundred languages — hundred بعد از عدد s نمی‌گیرد.','—'),
('Scanning (کتاب): درصد زبان‌های در معرض خطر و تعدادشان؟','548 زبان (کمتر از ۹۹ گوینده) که نزدیک ۸ درصد زبان‌های دنیا را تشکیل می‌دهند (make up nearly 8 percent).','۲۰۴ فقط زبان‌های با کمتر از ۱۰ گوینده است.'),
('مترادف (کتاب، ص ۲۷): quit = ……… ، seek = ………','give up — search for','—'),
('فاعل، فعل، مفعول و اطلاعات اضافه (کتاب، ص ۴۵): «Last night, my mother made cookies.»','Last night = AI (time)، my mother = S، made = V، cookies = O','—'),
('تکیهٔ کلمه (کتاب، ص ۳۶): در «eighty» و «eighteen» تکیه کجاست؟','EIGHTy (بخش اول) — eighTEEN (بخش teen).','—'),
('آقای صابریان زبان فرانسه را کِی و کجا یاد گرفت؟','in a language institute when he was fifteen (در ۱۵ سالگی در آموزشگاه زبان).','انگلیسی در ۱۳ سالگی در مدرسه و روسی در دانشگاه مسکو بود.'),
]
L['mini']=('Vision 2 · Lesson 1 — There isn’t ……… bread in the kitchen. Please buy two ……… . (تألیفی)',['much / loaves of bread','many / loaf of bread','much / breads','many / loaves of breads'],0,'bread غیرقابل‌شمارش است ⟸ much؛ و با واحد loaf شمرده می‌شود که جمعش loaves است.')
L['keys']=['many / a few / few + قابل‌شمارش جمع؛ much / a little / little + غیرقابل‌شمارش','How many? برای تعداد؛ How much? برای مقدار و قیمت','واحدها: a loaf of bread، a glass of water، a piece of cake …','عدد + hundred/thousand/million بدون s','جملهٔ ساده: S + V (+ O) (+ AI)','Scanning: پیدا کردن سریع اطلاعات خاص']
L['traps']=['information، bread، water، money، milk غیرقابل‌شمارش‌اند.','few (کم، منفی) با a few (چند تا، مثبت) فرق دارد؛ همین‌طور little و a little.','loaf → loaves.']
L['gloss']=[('mother tongue','زبان مادری'),('fluently','روان'),('vary','متفاوت بودن'),('make up','تشکیل دادن'),('despite','با وجودِ'),('scanning','جست‌وجوی سریع اطلاعات خاص'),('countable / uncountable','قابل‌شمارش / غیرقابل‌شمارش'),('synonym','مترادف')]
L['min']=60
lessons.append(L)
figures.append(dict(id='en11-l1-fig1',lesson=L['id'],after=5,title='Countable vs Uncountable',caption='کمیت‌نماها',source='Vision 2، چاپ ۱۴۰۴، ص ۲۹–۳۰ (بازطراحی)',
 svg=compare('Uncountable','Countable',['How much …?','much / a little / little','some / a lot of / lots of','a loaf of bread, a glass of water'],['How many …?','many / a few / few','some / a lot of / lots of','two cars, a few men'])))
figures.append(dict(id='en11-l1-fig2',lesson=L['id'],after=7,title='Simple Sentence',caption='اجزای جملهٔ ساده',source='Vision 2، چاپ ۱۴۰۴، ص ۳۷–۴۵ (بازطراحی)',
 svg=chain(['Subject (who/what?): She','Verb (what does it say?): studies','Object (receives the action): English','Additional information: at school (place), every week (time)'],'She studies English at school every week.')))

# ───────── Vision 2 — Lesson 2: A Healthy Lifestyle ─────────
L=basee(11,2,'healthy-lifestyle','A Healthy Lifestyle','سبک زندگی سالم',
 'گفت‌وگوی سینا و بهزاد (couch potato)، واژگان سلامت، متن Having a Healthier and Longer Life و مهارت Skimming، پیشوند و پسوند، گرامر حال کامل (have/has + شکل سوم فعل) با since، for، yet، ever، فعل‌های دوکلمه‌ای (phrasal verbs)، راهبرد «گفتن تجربه‌های گذشته»، تکیه روی همهٔ کلمه‌ها در موقعیت اضطراری، و نگارش: اسم مصدر (gerund).',
 'سه جای اصلی اشتباه: ۱. حال کامل = have/has + شکل سوم فعل (has written، have gone)؛ با he/she/it «has»؛ ۲. since + نقطهٔ شروع (since 2008، since Norooz) ولی for + طول مدت (for 20 years، for three months)؛ ۳. اسم مصدر (V-ing) با حال استمراری فرق دارد: My hobby is writing poems (اسم مصدر) / She is writing an email now (استمراری). بعد از enjoy، finish، give up، quit، keep on، practice، imagine و بعد از حرف اضافه (good at، interested in) فعل ing می‌آید.',
 ['پایه از صفر انگلیسی ۷: گذشتهٔ ساده و فعل‌های بی‌قاعده (شکل سوم فعل).','پایه از صفر انگلیسی ۵: have / has.'],
 (49,79))
L['steps']=[intro(L,['Interesting Facts و Get Ready (عادت‌های سالم، هرم غذایی، قیدهای تکرار)','Conversation: Sina و Behzad','New Words and Expressions','Reading: Having a Healthier and Longer Life + Reading Strategy: Skimming','Vocabulary Development: Prefixes and Suffixes','Grammar: Present Perfect + since / for / yet / ever + Phrasal verbs','Speaking: past experiences + Pronunciation: stress in emergencies','Writing: Gerunds'],'💡 Interesting Facts (کتاب، ص ۴۹): People with higher education usually live longer. / Sitting a lot increases health risks. / Laughter is the best medicine for your health. / Our health improves when we visit our friends and family members.'),
dict(t='Conversation و واژگان جدید',b='''🗣️ Conversation (کتاب، ص ۵۳–۵۴): سینا و بهزاد دوستان قدیمی‌اند و حدود سه ماه همدیگر را ندیده‌اند:
Behzad: … I haven’t seen you since Norooz.
Sina: … I am home most of the time … surfing the net and playing computer games … I rarely go out and hang out with my friends.
Behzad: Reza and I are going to Darband for climbing and walking this Thursday … Will you come with us?
Sina: … I haven’t been there for a long time. I prefer to stay home and watch my movies …
Behzad: Come on! Stop being a couch potato! I guess you haven’t exercised for a long time …
Sina: … I’ve gained five kilos in three months …
Behzad: Working with computers for a long time makes people sick and depressed. I’ve read about this somewhere.
Sina: All right. You won! … When and where should we meet?
⟸ گرامر داخل گفت‌وگو: haven’t seen … since، haven’t been … for، I’ve gained، I’ve read (حال کامل) و Working with computers … makes (اسم مصدر به‌عنوان فاعل).
📚 واژگان Conversation: rarely = به‌ندرت | couch potato = آدم تنبلی که مدام پای تلویزیون است | gain weight = وزن اضافه کردن | depressed = افسرده | You won! = تو بردی! (قبول دارم)
📚 New Words A (کتاب، ص ۵۵–۵۶):
'''+vocab([('diet','رژیم غذایی، تغذیه','Eating vegetables is an important part of a healthy diet.'),('heartbeat','ضربان قلب','The doctor is listening to my grandfather’s heartbeat.'),('blood pressure','فشار خون','My uncle has high blood pressure.'),('measure','اندازه گرفتن','My sister measures herself every month.'),('heart attack','حملهٔ قلبی','Our neighbor had a heart attack yesterday.'),('serving','وعده، پرس (غذا)','One serving of rice is not enough for them.'),('harmful','مضر','Smoking is harmful to everyone.'),('habit','عادت','Arash has a bad eating habit.'),('addiction','اعتیاد','Today, addiction to technology is a big problem.')])+'''
📚 New Words B (ص ۵۷):
'''+vocab([('physical','جسمی','Swimming is a physical sport.'),('calm','آرام','My teacher has a very calm manner.'),('balanced','متعادل','A balanced diet contains lots of fruits and green vegetables.'),('recent','اخیر','The price of bananas has increased in recent weeks.'),('emotional','عاطفی، روحی','Her doctor said the problem was more emotional than physical.'),('prevent','پیشگیری کردن','Daily exercise can prevent diseases.'),('relationship','رابطه','She has a very good relationship with her aunt.')]),
 d='couch potato → gain weight → depressed\nhealthy: balanced diet + exercise + relationships + calm\nharmful: smoking, addiction, junk food',
 m='«couch potato = سیب‌زمینیِ روی مبل!»'),
dict(t='Reading + Skimming',b='''📖 خلاصهٔ متن (کتاب، ص ۵۸–۵۹):
• Most people have a special diet or do lots of exercise; however, without a careful plan they may hurt themselves.
• First they should check their general health. Measuring blood pressure and heartbeat is the most important thing to do. They also need to check their family health history.
• … eating healthy food helps people live longer and prevents diseases. Eating junk food makes people gain weight, and increases the risk of heart attack. Eating balanced servings of bread, vegetables, fruits, protein, and oil is necessary for everyone. Also, daily exercises improve people’s health condition.
• … having healthy relationships with others. Recent research has shown that a good social life decreases the risk of death.
• Bad habits and addiction can be harmful to health. One day of smoking can take around 5 hours away from the smoker’s life. Addiction to technology … is also dangerous.
• Above all, the most important thing to enjoy a good life is having emotional health. Praying decreases stress and gives people a calm and balanced life.
🔍 Reading Strategy — Skimming (کتاب، ص ۵۹): برای فهمیدن موضوع و «ایدهٔ اصلی»: عنوان را بخوان، به عکس‌ها نگاه کن، خط اول و آخر هر پاراگراف را بخوان، سریع بخوان (جزئیات مهم نیست)، ایدهٔ اصلی را بنویس. موضوع ⟸ What is the passage about? 
✅ تمرین B کتاب (ص ۶۰): ایدهٔ اصلی ⟸ Having a healthy and long life needs a careful plan. | تمرین C: خطر حملهٔ قلبی را چه بالا می‌برد؟ ⟸ Eating junk food | سلامت عمومی را چطور بسنجیم؟ ⟸ Measuring blood pressure and heartbeat | مهم‌ترین عامل ⟸ having emotional health.''',
 d='plan → check health (blood pressure, heartbeat, family history)\n→ physical health (food, exercise) → relationships\n→ avoid bad habits/addiction → emotional health (praying) = most important',
 m='«Skimming = سرسری برای ایدهٔ اصلی؛ Scanning = شکار یک اطلاعات».'),
dict(t='Vocabulary: Prefixes and Suffixes',b='''🔤 پیشوند (Prefix) (کتاب، ص ۶۱): re- = again (rewrite) | un- = not (unimportant) | in- = not (incorrect) | im- = not (impossible) | dis- = not / opposite of (dislike) | mid- = middle (midday)
🔤 پسوند (Suffix) (کتاب، ص ۶۲):
• اسم‌ساز: -er / -or (writer، translator) | -ness (happiness) | -ion / -tion / -sion (creation)
• صفت‌ساز: -ful (useful) | -ous (dangerous) | -y (rainy) | -al (natural)
• قیدساز: -ly (slowly)
✍️ تمرین کتاب (ص ۶۳): پیشوندها ⟸ disagree، midterm، unsafe، incomplete، disorder، unfortunately (uncle، read، image، reality پیشوند ندارند). پسوندها ⟸ scanner، powerful، homeless، invitation، cultural، famous.
تمرین D — صفت از متن: care → careful | health → healthy | danger → dangerous | emotion → emotional''',
 d='PREFIX + root: re- un- in- im- dis- mid-\nroot + SUFFIX: -er/-or -ness -ion (noun) | -ful -ous -y -al (adj) | -ly (adv)',
 m='«پیشوند معنی را عوض می‌کند، پسوند نوع کلمه را».'),
dict(t='Grammar: Present Perfect (حال کامل)',b='''📐 حال کامل (کتاب، ص ۶۴–۶۷): کاری که در گذشته شروع شده یا انجام شده و اثر یا ادامه‌اش به حال می‌رسد.
ساختار: فاعل + have / has + شکل سوم فعل (past participle)
• مثبت ⟸ کتاب: Amir has written a letter. / I have watched that movie.
• منفی (haven’t / hasn’t) ⟸ کتاب: My mother has not made a cake. / The students haven’t finished their homework.
• سؤالی (Have / Has + فاعل + p.p.؟) ⟸ کتاب: Have you been to Paris? / Has Mr. Ahmadi produced that movie?
⏱️ قیدهای حال کامل (کتاب، ص ۶۷):
• since + نقطهٔ شروع ⟸ I’ve known them since 2008.
• for + طول مدت ⟸ We’ve lived here for 20 years.
• yet (منفی و سؤالی، آخر جمله) ⟸ He hasn’t got a job yet.
• ever (سؤالی: «تا حالا») ⟸ Have they ever traveled to Madrid?
✍️ تمرین E کتاب (ص ۶۶) — جواب‌ها: I have had a very interesting life | When I was a kid, I wanted to become a firefighter | After university, I joined the Fire Service | I have worked there for 30 years | I worked very hard … | I have been in many missions for the past 25 years | how many lives I have saved and how many people I have made happy | I have enjoyed every minute …
⟸ زمان گذشتهٔ مشخص (When I was a kid، After university) ⟸ گذشتهٔ ساده.
🔗 Phrasal verbs (کتاب، ص ۶۸): call back = دوباره زنگ زدن | check in = پذیرش گرفتن (هتل) | get up / wake up = بیدار شدن | give up = ترک کردن | grow up = بزرگ شدن | hurry up = عجله کردن | look after = مراقبت کردن | turn off = خاموش کردن''',
 d='S + have/has + V3\nsince 2008 (نقطه) | for 20 years (مدت)\nyet: ؟/منفی | ever: ؟\nزمان مشخص گذشته → Simple Past',
 m='«since = از کِی؟ for = چه مدت؟»'),
dict(t='Speaking + Pronunciation',b='''🗣️ Speaking Strategy: Talking about past experiences (کتاب، ص ۶۹): با حال کامل از تجربه‌ها بپرس و بگو:
A: Have you ever played the game ‘Travel to Mars’? — B: Oh, yes. I have learned to play it recently …
B: … I have attended a Spanish class since last Monday … I haven’t thought about that yet.
الگوها: Have you ever …? — Yes, I have … it once, last year, … / No, I haven’t. Maybe I try it later.
🎧 Pronunciation (کتاب، ص ۷۱): «In some situations, emergencies for example, all of the words are important. In that case, all words carry stress.» کتاب: WATCH OUT! / COME BACK! / SIT DOWN! / GO AWAY! / TAKE CARE! — تمرین: GET AWAY! / TURN ROUND! / WAKE UP! / HURRY UP!''',
 d='Have you ever + V3 …?\nYes, I have. / No, I haven’t.\nEmergency: ALL words stressed',
 m='«Watch out! هر دو کلمه فریاد است».'),
dict(t='Writing: Gerunds (اسم مصدر)',b='''✍️ اسم مصدر (کتاب، ص ۷۲–۷۷): «A gerund is a verb + -ing that works like a noun». می‌تواند فاعل یا مفعول باشد.
• فاعل ⟸ کتاب: Cycling is good exercise. / Swimming is useful for everyone. / Reading helps us learn English.
• یک gerund فاعل = فعل مفرد: Walking makes me happy. | دو gerund = فعل جمع: Cycling and jogging are my favorite sports.
• gerund + اسم: Playing football was his fun. / Taking photos is her hobby.
• Hint: در تابلوها NO + ing یعنی ممنوع: NO FISHING، NO SMOKING، NO PARKING.
• مفعول، بعد از فعل‌های enjoy، finish، give up، imagine، keep on، practice، quit، love ⟸ کتاب: I enjoy swimming. / Maryam loves reading.
• go + ing برای سرگرمی‌ها ⟸ Let’s go shopping. / Yesterday, we went biking. (go fishing / skiing / swimming / skating / jogging / sailing / running)
• بعد از حرف اضافه ⟸ کتاب: Parastoo is good at speaking and writing German. / Alice is interested in playing tennis. / What do you think about living in a village? / I am tired of washing the dishes.
⚠️ Hint کتاب (ص ۷۶): gerund ≠ حال استمراری: Maryam’s favorite hobby is writing poems. (gerund) / Maryam is writing an email now. (استمراری)
تمرین D کتاب: gerund ⟸ watching در Farzaneh enjoys watching scientific movies و hiking در My favorite sport is hiking؛ were watching و is cycling استمراری‌اند.''',
 d='V-ing = noun\nSubject: Swimming is useful.\nObject: enjoy / finish / give up / quit + V-ing\ngo + V-ing | preposition + V-ing\n≠ be + V-ing (progressive)',
 m='«اگر بتوانی جایش «این کار» بگذاری، gerund است».')]
L['ex']=[
('کتاب: I’ve known them ……… 2008. / We’ve lived here ……… 20 years.','since — for (since + نقطهٔ شروع، for + طول مدت).','—'),
('کتاب (ص ۶۶): After university, I (join / joined) the Fire Service.','joined — زمان مشخص گذشته (After university) ⟸ گذشتهٔ ساده.','have joined با زمان مشخص گذشته نمی‌آید.'),
('کتاب (ص ۶۶): I (have worked / work) there for 30 years.','have worked — از گذشته تا حال ادامه دارد (for 30 years).','—'),
('منفی کن (کتاب): My mother has made a cake.','My mother has not (hasn’t) made a cake.','—'),
('سؤالی با ever بساز (کتاب): they / travel to Madrid','Have they ever traveled to Madrid?','—'),
('کدام gerund است؟ (کتاب، ص ۷۶) «Saeed is cycling in the park right now.» یا «My favorite sport is hiking.»','hiking — نقش اسم دارد؛ is cycling حال استمراری است.','—'),
('فعل مناسب (کتاب، ص ۷۲): Cycling and jogging (is / are) my favorite sports.','are — دو gerund فاعل جمع می‌سازند.','—'),
('کامل کن (کتاب، ص ۷۳): ……… fast food makes you fat. (eat)','Eating fast food makes you fat.','To eat هم دستوری است ولی کتاب gerund را طبیعی‌تر می‌داند.'),
('پیشوند/پسوند (کتاب، ص ۶۳): صفتِ danger و emotion؟','dangerous — emotional','—'),
('ایدهٔ اصلی Reading (کتاب، Skimming)؟','Having a healthy and long life needs a careful plan.','«Smoking is harmful» فقط جزئیات یک پاراگراف است.'),
('معنی phrasal verb (کتاب): «Sara looked after us very well.»','look after = مراقبت کردن؛ سارا خیلی خوب از ما مراقبت کرد.','—'),
]
L['mini']=('Vision 2 · Lesson 2 — Sina ……… five kilos since Norooz. (تألیفی)',['gained','has gained','is gaining','gains'],1,'since + نقطهٔ شروع ⟸ حال کامل؛ با فاعل سوم‌شخص مفرد has ⟸ has gained.')
L['keys']=['have/has + شکل سوم فعل؛ haven’t/hasn’t؛ Have/Has + S + V3؟','since + نقطهٔ شروع، for + مدت، yet و ever','زمان مشخص گذشته ⟸ گذشتهٔ ساده','Prefix و Suffix (اسم‌ساز، صفت‌ساز، قیدساز)','Gerund: فاعل، مفعول، بعد از enjoy/finish/quit…، go + ing، بعد از حرف اضافه','Skimming برای ایدهٔ اصلی']
L['traps']=['I have seen it yesterday ✗ ⟸ I saw it yesterday ✓.','enjoy to swim ✗ ⟸ enjoy swimming ✓.','gerund (اسم) را با حال استمراری قاطی نکن.']
L['gloss']=[('couch potato','آدم تنبلِ پای تلویزیون'),('gain weight','چاق شدن'),('balanced','متعادل'),('prevent','پیشگیری کردن'),('addiction','اعتیاد'),('present perfect','حال کامل'),('gerund','اسم مصدر (V-ing)'),('skimming','خواندن سریع برای ایدهٔ اصلی')]
L['min']=60
lessons.append(L)
figures.append(dict(id='en11-l2-fig1',lesson=L['id'],after=5,title='Present Perfect',caption='since / for / yet / ever',source='Vision 2، چاپ ۱۴۰۴، ص ۶۵–۶۷ (بازطراحی)',
 svg=tree('S + have / has + past participle',['since + start: since 2008','for + duration: for 20 years','yet: He hasn’t got a job yet.','ever: Have they ever traveled to Madrid?','He/She/It + has','I/You/We/They + have'],2)))
figures.append(dict(id='en11-l2-fig2',lesson=L['id'],after=7,title='Gerunds',caption='جایگاه اسم مصدر',source='Vision 2، چاپ ۱۴۰۴، ص ۷۲–۷۷ (بازطراحی)',
 svg=compare('Progressive (not gerund)','Gerund (noun)',['Maryam is writing an email now.','They were watching a match.','be + V-ing'],['Swimming is useful. (subject)','I enjoy swimming. (object)','good at speaking (after prep.)','go shopping'])))

# ───────── Vision 2 — Lesson 3: Art and Culture ─────────
L=basee(11,3,'art-and-culture','Art and Culture','هنر و فرهنگ',
 'گفت‌وگوی فروشگاه صنایع‌دستی (رضا و گردشگر)، واژگان هنر و صنایع‌دستی، متن Art, Culture and Society و مهارت «پیدا کردن مرجع ضمیر»، متضادها، گرامر جملهٔ شرطی نوع اول (If + حال ساده، will + فعل) و شکل سوم فعل به‌عنوان صفت (bored, interested …)، راهبرد «شرط و نتیجهٔ آینده»، آهنگ خیزان-افتان در جملهٔ شرطی، و نگارش: مصدر با to (infinitive).',
 'سه جای اصلی اشتباه: ۱. در شرطی نوع اول، بعد از if «حال ساده» می‌آید نه will (If it rains ✓، If it will rain ✗) و در جملهٔ اصلی will + فعل ساده؛ ۲. اگر جملهٔ if اول بیاید ویرگول می‌گیرد، اگر دوم بیاید نه؛ ۳. بعد از want، decide، promise، forget، remember، try، agree، learn، choose، expect، wait، attempt مصدر با to می‌آید (decided to learn) ولی بعد از حرف اضافه gerund (after leaving، without making). منفی مصدر: not to + فعل.',
 ['پایه از صفر انگلیسی ۶: حال ساده (برای جملهٔ if).','درس ۲ همین کتاب: gerund (برای مقایسه با infinitive).'],
 (81,107))
L['steps']=[intro(L,['Interesting Facts و Get Ready (فرش، سفال، کاشی، نقاشی، خوشنویسی)','Conversation: Reza و گردشگر در فروشگاه صنایع‌دستی','New Words and Expressions','Reading: Art, Culture and Society + Reading Strategy: Recognizing Reference Words','Vocabulary Development: Antonyms','Grammar: Conditional Sentences (Type I) + Past participles as adjectives','Speaking: conditions & future results + Pronunciation: intonation in conditionals','Writing: Infinitives'],'💡 Interesting Facts (کتاب، ص ۸۱): Art increases brain’s activity. / Art makes people more creative and sociable. / There are at least 12 different meanings for the word ‘art’ in English. / Art helps students learn math and science better.'),
dict(t='Conversation و واژگان جدید',b='''🗣️ Conversation (کتاب، ص ۸۵–۸۶): رضا در فروشگاه و کارگاه خانوادگی، به گردشگری که دنبال صنایع‌دستی ایرانی است کمک می‌کند:
Reza: Here you can find a range of Iranian hand-made products, from carpets to pottery and tilework, but we don’t sell metalwork.
Tourist: I’d like to buy a Persian carpet, but it seems too expensive. — Reza: The price depends on its size. Instead, you can take an Isfahan Termeh or a Qashqai Gabbeh.
Tourist: Wow! How touching this Gabbeh is! How much is it? — Reza: It is 85 dollars. If you buy more than 100 dollars, you’ll get a 20 percent discount. You can take this calligraphic tile for only 30 dollars.
Tourist: Well, I’ll take both. Please pack them for me.
Reza: … it is my father’s workshop and store. I work here after school …
Tourist: … I really appreciate the culture and art of Iran. — Reza: … If you are interested in knowing more about our products, you can check this booklet.
⟸ گرامر داخل گفت‌وگو: If you buy …, you’ll get … (شرطی نوع اول) و interested in knowing (شکل سوم فعل در نقش صفت + gerund).
📚 Get Ready (ص ۸۳): carpet = فرش | pottery = سفال | tilework = کاشی‌کاری | painting = نقاشی | calligraphy = خوشنویسی
📚 واژگان Conversation: depend on = بستگی داشتن به | How touching! = چه تأثیرگذار! | discount = تخفیف | product = محصول | pack = بسته‌بندی کردن
📚 New Words A (کتاب، ص ۸۷–۸۸):
'''+vocab([('decorative','تزئینی','My aunt bought a decorative wall clock.'),('vast','پهناور','Iran is a vast country in Southwest Asia.'),('craftsman / craftswoman','صنعتگر (مرد / زن)','Iranian craftsmen and craftswomen are hard-working people.'),('weave','بافتن','He is weaving a rug.'),('valuable','باارزش','Gold and silver are valuable metals.'),('unique','بی‌نظیر، یکتا','Each person’s fingerprint is unique.'),('diversity','تنوع','The animal diversity of Lorestan is amazing.')])+'''
📚 New Words B (ص ۸۹):
'''+vocab([('custom','رسم، سنت','My uncle is interested in old local customs.'),('identity','هویت','The policeman is searching for the identity of that man.'),('reflect','نشان دادن، بازتاب دادن','This poem reflects the poet’s love of nature.'),('humankind','بشریت','The World Wars have been really bad for humankind.'),('appreciate','قدر دانستن','Each society appreciates its art and culture.')]),
 d='handicrafts: carpet, rug, pottery, tilework, calligraphy, Termeh, Gabbeh\nart → reflects → identity, history, culture',
 m='«appreciate = قدرِ چیزی را دانستن»؛ همین فعل در Vision 3 هم برمی‌گردد.'),
dict(t='Reading + Reference Words',b='''📖 خلاصهٔ متن (کتاب، ص ۹۰–۹۱):
• Art is what people create with imagination and skill. As a part of culture, it shows the way of life and identity of a nation and reflects the history of a society. In fact, the history of humankind is the history of art.
• By handicrafts, we mean making decorative items in a skillful way using our hands. Each country and culture has its own handicrafts.
• Making and selling handicrafts are good ways to help a country’s economy and introduce its culture to other nations.
• Iran has a five-thousand-year-old history of artistic works and handicrafts including pottery, painting, calligraphy, rugs and carpets … souvenirs …
• Persian art is famous in the world for reflecting moral and social values of Iranian people and the natural beauty of this vast country … a young Iranian girl who weaves a beautiful silk carpet in a small village of Azarbaijan or Kordestan.
• When tourists buy Persian rugs or carpets, they take a part of Iranian art and culture to their homelands.
🔍 Reading Strategy — Recognizing Reference Words (کتاب، ص ۹۱): برای تکرار نکردن اسم‌ها از it, they, them, this, those, that استفاده می‌کنیم؛ برای پیدا کردن مرجع، جمله‌های نزدیک، به‌ویژه جمله‌های قبلی، را نگاه کن.
مثال: Art is what people create … As a part of culture, it shows … ⟸ it = art.
✅ تمرین B (ص ۹۲): What does art reflect? ⟸ the history of a society (و way of life and identity) | How can we help the economy? ⟸ making and selling handicrafts | Why is Persian art famous? ⟸ for reflecting moral and social values … and the natural beauty of this vast country.''',
 d='Art = imagination + skill → culture → identity + history\nHandicrafts → economy + introducing culture\nIran: 5000-year history | Persian art: moral & social values + natural beauty',
 m='«مرجع ضمیر را همیشه عقب‌تر پیدا کن».'),
dict(t='Vocabulary: Antonyms (متضادها)',b='''🔤 Antonyms (کتاب، ص ۹۳): «Antonyms are words that have opposite meanings»؛ گاهی کلمه‌های کاملاً متفاوت (true ≠ false، hot ≠ cold) و گاهی با پیشوند/پسوند (like ≠ dislike، careful ≠ careless).
تمرین A: cold ≠ hot | fast ≠ slow | happy ≠ sad (یا unhappy)
تمرین B کتاب — جواب‌ها: start ≠ finish | quickly ≠ slowly | rise ≠ fall | cheap ≠ expensive
تمرین C (از متن): synonym برای reflect ⟸ show | antonym برای buy ⟸ sell | synonym برای well-known ⟸ famous | antonym برای ugly ⟸ beautiful''',
 d='true ≠ false | hot ≠ cold\nlike ≠ dislike | careful ≠ careless\nbuy ≠ sell | cheap ≠ expensive | rise ≠ fall',
 m='«dis- و -less دو کارخانهٔ متضادسازی‌اند».'),
dict(t='Grammar: Conditional Sentences (Type I)',b='''📐 جملهٔ شرطی نوع اول (کتاب، ص ۹۵–۹۷): برای شرطی که ممکن است اتفاق بیفتد و نتیجهٔ آینده‌اش.
ساختار: If + حال ساده, will + فعل ساده  ←→  will + فعل ساده + if + حال ساده
کتاب:
• If you study hard, you will pass the exams.
• If my friends come, I will become happy.
• If Reza goes to Rey, he will visit the bazaar.
• I’ll phone you if I have time.
• You’ll hurt yourself if you jump into the river.
• Maryam will get a prize if she answers the question correctly.
⚠️ وقتی if اول جمله است، بین دو بخش ویرگول؛ وقتی وسط جمله است، ویرگول لازم نیست.
✍️ تمرین E کتاب (ص ۹۷) — جواب‌ها: When I grow up, I will become a teacher … If I teach well, my students will learn many things. If they study hard, they will become successful … If my students become successful, I will feel happy and satisfied.
📐 Past participles در نقش صفت (کتاب، ص ۹۸) — همراه حرف اضافهٔ خودشان: bored with | amused by | confused | depressed about | excited | frightened | interested in | surprised at | tired of ⟸ کتاب: Amir is bored with his present job. / I’ve always been interested in football. / I’m tired of watching television.''',
 d='If + present simple , will + V\nwill + V + if + present simple\nIf-clause first → comma',
 m='«در خانهٔ if، will راه ندارد».'),
dict(t='Speaking + Pronunciation',b='''🗣️ Speaking Strategy: Talking about conditions and future results (کتاب، ص ۹۹): «We use ‘will’ with ‘if’ to talk about what will happen in the future if certain conditions are met at the present time.»
We want to buy a new store … We want to make and sell more pottery work … Yeah, if everything goes well, we will open the new store in June.
الگوها: If everything goes well, I will … | If our plans work, we will … | If all goes well, they will …
🎧 Pronunciation (کتاب، ص ۱۰۱): «Both rising and falling intonations are used in conditional sentences»: بخش اول (if-clause) ↗ و بخش دوم ↘:
• If I get the money, ↗ I will buy a new mobile phone. ↘
• If the kids answer the questions, ↗ the teacher will give them a prize. ↘
• If it snows, ↗ people will drive carefully. ↘''',
 d='If … ↗ , … will … ↘',
 m='«شرط = بالا (هنوز تمام نشده)، نتیجه = پایین (تمام)».'),
dict(t='Writing: Infinitives (مصدر با to)',b='''✍️ مصدر (کتاب، ص ۱۰۲–۱۰۵): «An infinitive is the ‘to’ form of a verb»؛ مثل to study.
• فاعل ⟸ To smoke is very bad for everyone. (ولی gerund طبیعی‌تر است: Smoking is very bad for everyone.)
• مفعول ⟸ کتاب: I like to watch this movie. / She wanted to buy an Iranian handicraft. / Hamed wants to learn a language.
• بعد از این فعل‌ها (کتاب، ص ۱۰۳): choose, decide, want, promise, forget, wait, expect, remember, try, attempt, agree, learn
• منفی: not + to + فعل ⟸ کتاب: I told the children not to make so much noise. / My dad tries not to forget the phone numbers.
• بعد از برخی صفت‌ها ⟸ کتاب: She became happy to see her classmate after ten years. / Ali was really sad to leave us soon. (careful, amazed, certain, ashamed, glad, fortunate, shocked, lucky, sorry, surprised)
✍️ تمرین A کتاب (ص ۱۰۳) — جواب‌ها: I went home after leaving the school. | I have decided to learn Spanish. | We can’t learn English without making mistakes. | Mahboobeh bought some flowers to give to her mother. | Remember to turn off the lights. | I ran fast to catch the bus.
⟸ بعد از حرف اضافه (after، without) gerund؛ بعد از decide و remember مصدر؛ برای «هدف» (برای اینکه) هم مصدر.''',
 d='to + V\nverb + to V: want, decide, promise, forget, remember, try, agree, learn …\nadjective + to V: happy to see\nnot to + V\npreposition + V-ing (after leaving)',
 m='«to = به سوی هدف: decide to، want to، promise to».')]
L['ex']=[
('کتاب (ص ۹۷): If I (teach / will teach) well, my students (learn / will learn) many things.','teach — will learn (if + حال ساده، نتیجه با will).','If I will teach غلط است.'),
('کتاب: You’ll hurt yourself if you ……… into the river. (jump)','jump — بخش if حال ساده است.','—'),
('ویرگول کجاست؟ (کتاب) If Reza goes to Rey he will visit the bazaar.','If Reza goes to Rey, he will visit the bazaar. — if اول جمله ⟸ ویرگول.','در I’ll phone you if I have time ویرگول لازم نیست.'),
('کتاب (ص ۱۰۳): I have decided ……… Spanish. (learn)','to learn — بعد از decide مصدر با to.','—'),
('کتاب: We can’t learn English without ……… mistakes. (make)','making — بعد از حرف اضافه (without) gerund.','without to make غلط است.'),
('منفی مصدر (کتاب): I told the children ……… so much noise.','not to make','to not make در کتاب نیامده؛ شکل کتاب not to است.'),
('حرف اضافهٔ درست (کتاب، ص ۹۸): Amir is bored ……… his present job. / They were surprised ……… the news.','with — at','—'),
('مرجع ضمیر (کتاب، Reading): «Art is what people create … As a part of culture, it shows the way of life …» ⟸ it = ?','art','—'),
('متضاد (کتاب، ص ۹۴): cheap / famous / expensive / interesting','cheap ≠ expensive','—'),
('در Conversation، شرط تخفیف چیست و چقدر است؟','If you buy more than 100 dollars, you’ll get a 20 percent discount.','—'),
('آهنگ جملهٔ شرطی (کتاب): «If it snows, people will drive carefully.»','If it snows ↗ , people will drive carefully ↘','—'),
]
L['mini']=('Vision 2 · Lesson 3 — If you ……… hard, you ……… the exam. (تألیفی)',['will study / pass','study / will pass','studied / will pass','study / passed'],1,'شرطی نوع اول: if + حال ساده، و جملهٔ اصلی will + فعل ساده ⟸ study / will pass. (کتاب: If you study hard, you will pass the exams.)')
L['keys']=['If + حال ساده, will + فعل ساده (شرطی نوع اول)','if اول جمله ⟸ ویرگول','past participle + حرف اضافه: bored with، interested in، tired of، surprised at','Infinitive: بعد از want/decide/promise…، بعد از صفت، not to','Reference words: it/they/them … به جملهٔ قبل برمی‌گردند','Antonyms: کلمهٔ متفاوت یا پیشوند/پسوند']
L['traps']=['If it will rain ✗ ⟸ If it rains ✓.','decide to + V ولی enjoy + V-ing.','بعد از حرف اضافه همیشه gerund (without making).']
L['gloss']=[('handicraft','صنایع‌دستی'),('weave','بافتن'),('appreciate','قدر دانستن'),('reflect','نشان دادن'),('identity','هویت'),('conditional','جملهٔ شرطی'),('infinitive','مصدر با to'),('antonym','متضاد')]
L['min']=60
lessons.append(L)
figures.append(dict(id='en11-l3-fig1',lesson=L['id'],after=5,title='Conditional Type I',caption='شرط ممکن و نتیجهٔ آینده',source='Vision 2، چاپ ۱۴۰۴، ص ۹۵–۹۷ (بازطراحی)',
 svg=chain(['If + present simple (شرط): If you study hard,','will + base verb (نتیجه): you will pass the exams.','یا برعکس، بدون ویرگول: I’ll phone you if I have time.'],'Conditional Type I')))
figures.append(dict(id='en11-l3-fig2',lesson=L['id'],after=7,title='Infinitive or Gerund?',caption='to + V یا V-ing',source='Vision 2، چاپ ۱۴۰۴، ص ۷۴ و ۱۰۳ (بازطراحی)',
 svg=compare('Gerund (V-ing)','Infinitive (to + V)',['enjoy, finish, quit, give up','keep on, practice, imagine','after a preposition: without making'],['want, decide, promise, forget','remember, try, agree, learn','after adjective: happy to see','not to + V'])))
