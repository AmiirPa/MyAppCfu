from e_base import *
lessons=[]; figures=[]
NOPRON='🎧 Pronunciation: در متن رسمی این درس Vision 3 بخش جداگانهٔ Pronunciation دیده نشد (Vision 3 به‌جای آن روی Speaking Strategy و Writing تمرکز دارد)؛ آهنگ و تکیه را از Vision 1 و 2 مرور کن.'

# ───────── Vision 3 — Lesson 1: Sense of Appreciation ─────────
L=basee(12,1,'sense-of-appreciation','Sense of Appreciation','حس قدردانی',
 'گفت‌وگوی بیمارستان (دکتر محمد قریب)، واژگان خانواده و احترام، متن Respect your Parents و مهارت «سؤال‌سازی»، هم‌آیندها (collocations)، گرامر مجهول (حال ساده، گذشتهٔ ساده، حال کامل) و سؤال‌های ضمیمه (tag questions)، راهبرد «گرفتن تأیید و نشان دادن تردید»، و نگارش: جملهٔ مرکب با and، but، or، so.',
 'سه جای اصلی اشتباه: ۱. مجهول = to be (در زمان جمله) + شکل سوم فعل: is/are made، was/were broken، has/have been fixed؛ کننده با by می‌آید؛ ۲. tag question: جملهٔ مثبت ⟸ دنبالهٔ منفی و برعکس، با همان فعل کمکی و ضمیر فاعل (Mina is happy, isn’t she? / George wasn’t hungry, was he? / His father won’t buy a new car, will he?)؛ ۳. در جملهٔ مرکب پیش از and/but/or/so ویرگول می‌آید و so «نتیجه» است، but «تضاد».',
 ['پایه از صفر انگلیسی ۷: شکل سوم فعل‌های بی‌قاعده.','پایه از صفر انگلیسی ۴: فعل to be در همهٔ زمان‌ها.','پایه از صفر انگلیسی ۸: جواب کوتاه و فعل کمکی.'],
 (15,41))
L['steps']=[intro(L,['Interesting Facts و Get Ready (احترام به والدین و سالمندان، افراد نیکوکار)','Conversation: Sara و پرستار (دکتر محمد قریب)','New Words and Expressions','Reading: Respect your Parents + Reading Strategy: Question generation','Vocabulary Development: Collocations','Grammar: Passive Voice + Tag questions','Speaking: Eliciting agreement & signaling uncertainty','Writing: Compound Sentences'],'💡 Interesting Facts (کتاب، ص ۱۵): Helping others lowers blood pressure. / Kindness boosts energy and strength in elderly people. / Listening to the advice of older people improves our lives. / Teenagers who help others are more successful in life.'),
dict(t='Conversation و واژگان جدید',b='''🗣️ Conversation (کتاب، ص ۱۹–۲۰): سارا یک هفته است با آنفلوانزای شدید در «مرکز طبی کودکان» بستری است؛ پرستار دمای بدنش را می‌گیرد و دربارهٔ عکس روی دیوار حرف می‌زنند:
Nurse: Have you ever heard of Dr. Mohammad Gharib? … Dr. Gharib was a famous physician.
Nurse: Dr. Gharib was born in Tehran in 1288. After receiving his diploma, he went abroad to study medicine. In 1316 he became a physician and then came back to his homeland. In 1347 this center was founded by Dr. Gharib and one of his close friends.
Nurse: Dr. Gharib was also a generous man. He spared no pains to cure sick children … Not surprisingly, he was regarded as a dedicated physician.
Nurse: He was known as a distinguished university professor, too. The first Persian textbook on children’s diseases was written by him …
Nurse: By the way, it might be interesting to know that your physician was one of Dr. Gharib’s students!
⟸ گرامر داخل گفت‌وگو: was born، was founded by، was regarded، was known، was written by him (مجهول گذشته).
📚 واژگان Conversation: take temperature = دما گرفتن | physician = پزشک | regard (as) = در نظر گرفتن، شمردن | dedicated = متعهد، فداکار | spare no pains = از هیچ تلاشی دریغ نکردن | distinguished = برجسته | not surprisingly = جای تعجب نیست که | found = بنیان گذاشتن (founded)
📚 New Words A (کتاب، ص ۲۱–۲۲):
'''+vocab([('feed','غذا دادن','My grandfather feeds the pigeons in the park every morning.'),('shout at','سر کسی داد زدن','Dad really shouted at me when I didn’t do my homework.'),('hard of hearing','کم‌شنوا','We have to speak louder, because my grandmother is hard of hearing.'),('sofa','کاناپه','Hamid sits on the sofa and watches TV all the time.'),('be born','به دنیا آمدن','Ferdowsi was born in a village near Toos.'),('hug','در آغوش گرفتن','My uncle went to his son and hugged him.'),('lap','دامن، روی پا','My little sister sits on my mother’s lap all the time.')])+'''
📚 New Words B (ص ۲۳):
'''+vocab([('burst into tears','زیر گریه زدن','Aida burst into tears when she saw her score.'),('repeatedly','بارها','I’ve told Mohsen repeatedly to talk politely to his teachers.'),('forgive','بخشیدن','Mom forgave me for breaking the vase.'),('calmly','با آرامش','He always speaks slowly and calmly.'),('diary','دفتر خاطرات','I have kept a diary for twelve years.')]),
 d='Dr. Gharib: born 1288 (Tehran) → abroad → physician 1316 → founded the center 1347\ngenerous + dedicated + distinguished professor',
 m='«found (بنیان گذاشتن) ≠ find–found (پیدا کردن)».'),
dict(t='Reading: Respect your Parents + Question generation',b='''📖 خلاصهٔ متن (کتاب، ص ۲۴–۲۵):
• On a spring morning, an old woman was sitting on the sofa … Her young son was reading a newspaper. Suddenly a pigeon sat on the window.
• The mother asked her son quietly, “What is this?” … After a few minutes, she asked … for the second time … for the third time … This time the son shouted at his mother, “Why do you keep asking me the same question again and again? Are you hard of hearing?”
• … she came back with an old diary … “I bought this diary when you were born” … The son … started reading it aloud: روزی که پسر کوچکش روی دامنش نشسته بود، کبوتری روی پنجره نشست و پسر ۱۵ بار پرسید آن چیست؛ مادر هر ۱۵ بار جواب داد و اصلاً عصبانی نشد.
• Suddenly the son burst into tears, hugged his old mother and said repeatedly, “Mom, mom, forgive me …”
• The old woman … said calmly, “We must care for those who once cared for us … Children must love them, respect them, and care for them”.
🔍 Reading Strategy — Question generation (کتاب، ص ۲۵): متن را بخوان، نکته‌ها و ایده‌های اصلی را پیدا کن، برای هر نکته سؤال بساز و جوابش را بده. شروع‌کننده‌ها: Who ⟸ شخص | What ⟸ شیء، توصیف یا فرایند | Where ⟸ مکان | When ⟸ زمان | Why ⟸ دلیل | How ⟸ مقدار، فرایند یا توصیف.
نمونه (تألیفی): Why did the son burst into tears? ⟸ Because he read in the diary that his mother had answered his question 15 times calmly.''',
 d='pigeon → 3 questions → son shouts → diary (15 times, not angry) → son bursts into tears → forgive me\nMain idea: We must care for those who once cared for us.',
 m='«۳ بار حوصله نداشت؛ مادر ۱۵ بار حوصله داشت».'),
dict(t='Vocabulary: Collocations (هم‌آیندها)',b='''🔤 Collocation (کتاب، ص ۲۷): «two or more words that often go together»؛ ترکیب‌هایی که برای اهل زبان «درست» به نظر می‌رسند.
کتاب: fast food ولی quick meal (quick food ✗) | strong wind ولی heavy rain (heavy wind ✗) | make a mistake ولی do exercise (do a mistake ✗)
از Reading: read a newspaper (study a newspaper ✗) | sit on the sofa (sit at the sofa ✗) | hard of hearing (difficult of hearing ✗)
✍️ تمرین A کتاب (ص ۲۸) — از Conversation: feel well | take temperature | go abroad | spare no pains | not surprisingly | by the way | burst into tears''',
 d='fast food | quick meal\nstrong wind | heavy rain\nmake a mistake | do exercise\ntake temperature | go abroad | burst into tears',
 m='«collocation را مثل یک کلمه حفظ کن، نه دو کلمهٔ جدا».'),
dict(t='Grammar 1: Passive Voice (مجهول)',b='''📐 مجهول (کتاب، ص ۲۹–۳۰): وقتی «کار» مهم‌تر از «کننده» است یا کننده معلوم نیست.
ساختار: مفعول جملهٔ معلوم + to be (هم‌زمان با جملهٔ معلوم) + شکل سوم فعل (+ by کننده)
کتاب:
• حال ساده: She makes pancakes every morning. ⟸ Pancakes are made every morning. / Scientists find solutions to problems. ⟸ Solutions to problems are found by scientists.
• گذشتهٔ ساده: Ali broke the window yesterday. ⟸ The window was broken yesterday. / Alexander Fleming discovered penicillin. ⟸ Penicillin was discovered by Alexander Fleming.
• حال کامل: They have fixed the cars. ⟸ The cars have been fixed. / Doctors have made a new medicine to cure cancer. ⟸ A new medicine has been made by doctors to cure cancer.
📖 متن کتاب (ص ۲۹، حافظ): He was born … He is called Hafez because he learned the Holy Quran by heart … The collection of his poems is called Divan. It has been translated into countless languages …
✍️ تمرین E کتاب (ص ۳۰) — جواب‌ها: Many products are developed each year. Light bulb, camera, airplane, and telephone were invented by scientists … Laptops … were made by lots of work. But not all products are developed by hard work. Some inventions were created by accident … Penicillin … was discovered quite accidentally when Alexander Fleming was working on bacteria. Microwave oven also was invented … some tools … are not made by scientists at all. Some like dishwashers and computer games were made by ordinary people …''',
 d='Active: S + V + O\nPassive: O + be + V3 (+ by S)\nam/is/are + V3 | was/were + V3 | has/have been + V3',
 m='«مجهول = مفعول می‌آید جلو، be عوض می‌شود، فعل می‌شود ستون سوم».'),
dict(t='Grammar 2: Tag questions + Speaking',b='''📐 سؤال ضمیمه (Tag questions) (کتاب، ص ۳۱): جملهٔ مثبت ⟸ tag منفی؛ جملهٔ منفی ⟸ tag مثبت؛ با همان فعل کمکی و ضمیر فاعل. کتاب:
• Mina is happy, isn’t she?
• He’s writing an email, isn’t he?
• George wasn’t hungry, was he?
• The girls were weaving a carpet, weren’t they?
• They are going to Hamedan, aren’t they?
• His father won’t buy a new car, will he?
• The boys have broken the window, haven’t they?
• Your sister has passed the exam, hasn’t she?
🗣️ Speaking Strategy: Eliciting Agreement and Signaling Uncertainty (کتاب، ص ۳۲): tag برای دو کار است: ۱. گرفتن تأیید (confirming facts) ۲. نشان دادن تردید. کتاب: I’ve heard he’s sick, isn’t he? / It isn’t something serious, is it? / He’s really generous, isn’t he? / This cannot be true, can it?
'''+NOPRON,
 d='+ sentence , − tag ?  (Mina is happy, isn’t she?)\n− sentence , + tag ?  (George wasn’t hungry, was he?)\nsame auxiliary + subject pronoun',
 m='«tag آینهٔ وارونهٔ جمله است».'),
dict(t='Writing: Compound Sentences (جملهٔ مرکب)',b='''✍️ جملهٔ مرکب (کتاب، ص ۳۴–۳۹): جمله‌ای با بیش از یک فاعل و یک فعل که با کلمهٔ ربط and، but، or یا so به هم وصل شده است.
• and = کارها یا احساس‌های مشابه ⟸ کتاب: I get up early in the morning, and I make an omelet myself.
• but = تضاد یا تفاوت ⟸ کتاب: The book was boring, but Tom had to read it.
• or = دو انتخاب ⟸ کتاب: You should do your homework, or you should wash the dishes.
• so = نتیجهٔ جملهٔ اول ⟸ کتاب: Saeed studied hard for the exam, so he passed it.
Note کتاب (ص ۳۷): ۱. پیش از and، or، but و so ویرگول بگذار. ۲. اسم تکراری را با ضمیر عوض کن (the book ⟸ it).
✍️ تمرین A کتاب — جواب‌ها: We went to the park yesterday, and we had a wonderful time. | Behnam’s family went to the zoo last week, but they did not enjoy it. | Susan has a pink dress, but she never wears it. | Kate saw Sofia, but she didn’t speak to her. | My English class is really enjoyable, but I have a lot of homework.
تمرین B — جواب‌ها: My mother doesn’t like fast food, so she doesn’t eat any. | I go out tonight, or I take a rest. | We can eat our lunch at the restaurant, or we can have it at home. | That dictionary is expensive, so I can’t buy it. | This dress is not comfortable, so she rarely wears it.''',
 d='S + V , and / but / or / so + S + V\nand = مشابه | but = تضاد | or = انتخاب | so = نتیجه',
 m='«FANBOYS نه؛ فقط چهار تا: and، but، or، so».')]
L['ex']=[
('مجهول کن (کتاب): Ali broke the window yesterday.','The window was broken yesterday.','The window broke … معلوم است، نه مجهول.'),
('مجهول کن (کتاب): They have fixed the cars.','The cars have been fixed.','have fixed را have been fixed کن، نه has.'),
('کتاب (ص ۳۰): Light bulb, camera, airplane, and telephone (were invented / invented) by scientists.','were invented — کننده با by آمده و فاعل جمله خودِ اختراع‌هاست ⟸ مجهول گذشته.','—'),
('کتاب (ص ۳۰): Penicillin … (was discovered / were discovered) quite accidentally when Alexander Fleming (was working / was worked) on bacteria.','was discovered — was working','penicillin مفرد است ⟸ was.'),
('tag بگذار (کتاب): His father won’t buy a new car, ………?','will he?','won’t he غلط است؛ جملهٔ منفی ⟸ tag مثبت.'),
('tag بگذار (کتاب): The boys have broken the window, ………?','haven’t they?','—'),
('tag بگذار (کتاب): George wasn’t hungry, ………?','was he?','—'),
('ربط مناسب (کتاب، ص ۳۸): Joseph is very busy today. He cannot watch TV.','Joseph is very busy today, so he cannot watch TV.','—'),
('ربط مناسب (کتاب، ص ۳۸): My brother has a lot of books. He never reads them.','My brother has a lot of books, but he never reads them.','—'),
('هم‌آیند درست (کتاب، ص ۲۷): (make / do) a mistake؛ (strong / heavy) rain','make a mistake — heavy rain','—'),
('در Conversation، مرکز طبی کودکان چه سالی و توسط چه کسی بنیان گذاشته شد؟','In 1347 this center was founded by Dr. Gharib and one of his close friends.','۱۲۸۸ سال تولد اوست، ۱۳۱۶ سالِ پزشک شدن.'),
]
L['mini']=('Vision 3 · Lesson 1 — The first Persian textbook on children’s diseases ……… by Dr. Gharib. (تست تألیفی از جملهٔ کتاب)',['wrote','was written','has written','is writing'],1,'کتاب خودش کار را نکرده، نوشته شده است و by کننده را آورده ⟸ مجهول گذشته: was written. (کتاب: The first Persian textbook on children’s diseases was written by him.)')
L['keys']=['مجهول: be + شکل سوم فعل؛ is/are، was/were، has/have been','کننده با by','Tag: مثبت ⟸ منفی و منفی ⟸ مثبت، با همان فعل کمکی و ضمیر','Tag برای تأیید گرفتن یا تردید','جملهٔ مرکب: , and / , but / , or / , so','Collocation و Question generation']
L['traps']=['The window broken yesterday ✗ ⟸ The window was broken yesterday ✓ (be فراموش نشود).','tag با اسم نمی‌آید: Mina is happy, isn’t Mina ✗ ⟸ isn’t she ✓.','so نتیجه است، but تضاد؛ جابه‌جا نکن.']
L['gloss']=[('physician','پزشک'),('dedicated','فداکار، متعهد'),('spare no pains','از هیچ تلاشی دریغ نکردن'),('burst into tears','زیر گریه زدن'),('forgive','بخشیدن'),('passive voice','مجهول'),('tag question','سؤال ضمیمه'),('collocation','هم‌آیند')]
L['min']=60
lessons.append(L)
figures.append(dict(id='en12-l1-fig1',lesson=L['id'],after=5,title='Active → Passive',caption='سه زمان مجهول در کتاب',source='Vision 3، چاپ ۱۴۰۵، ص ۲۹ (بازطراحی)',
 svg=tree('Object + be + past participle (+ by …)',['Present: Pancakes are made every morning.','Past: The window was broken yesterday.','Present perfect: The cars have been fixed.','by: Penicillin was discovered by Fleming.'],2)))
figures.append(dict(id='en12-l1-fig2',lesson=L['id'],after=7,title='Compound Sentences',caption='چهار کلمهٔ ربط',source='Vision 3، چاپ ۱۴۰۵، ص ۳۴–۳۷ (بازطراحی)',
 svg=tree('Sentence 1 , connector + Sentence 2',[', and = مشابه: I get up early, and I make an omelet.',', but = تضاد: The book was boring, but Tom had to read it.',', or = انتخاب: … homework, or you should wash the dishes.',', so = نتیجه: Saeed studied hard, so he passed it.'],1)))

# ───────── Vision 3 — Lesson 2: Look it Up! ─────────
L=basee(12,2,'look-it-up','Look it Up!','در فرهنگ لغت پیدا کن!',
 'گفت‌وگوی انتخاب فرهنگ لغت (Majid و Mr. Iranmehr)، انواع فرهنگ لغت، واژگان، متن How to Use a Dictionary و مهارت Highlighting، خانوادهٔ واژه (word attack)، گرامر جملهٔ وابستهٔ موصولی (who / whom / which / that) و شرطی نوع دوم (If + گذشته، would/could + فعل)، راهبرد «موقعیت‌های خیالی»، و نگارش: پاراگراف و جملهٔ موضوع (topic sentence).',
 'سه جای اصلی اشتباه: ۱. who برای انسان، which برای حیوان و شیء، that برای هر دو؛ whom وقتی ضمیر نقش مفعول دارد (The woman whom you met …)؛ ضمیر تکراری بعد از موصول حذف می‌شود (The man who he plays ✗)؛ ۲. شرطی نوع دوم برای موقعیت خیالی/غیرواقعی حال است: If + گذشتهٔ ساده, would/could + فعل ساده؛ با be برای همهٔ فاعل‌ها were (If I were you)؛ ۳. جملهٔ موضوع دو بخش دارد: topic + controlling idea.',
 ['پایه از صفر انگلیسی ۷: گذشتهٔ ساده (برای جملهٔ if نوع دوم).','پایه از صفر انگلیسی ۴: ضمیرها (برای فهم who/which).','Vision 2 درس ۳: شرطی نوع اول.'],
 (43,69))
L['steps']=[intro(L,['Interesting Facts و Get Ready (فرهنگ یک‌زبانه و دوزبانه)','Conversation: Majid و Mr. Iranmehr','New Words and Expressions','Reading: How to Use a Dictionary + Reading Strategy: Highlighting','Vocabulary Development: Word Part Families','Grammar: Relative Clauses','Grammar: Conditional Type II + Speaking: imaginary situations','Writing: Paragraph & Topic Sentence'],'💡 Interesting Facts (کتاب، ص ۴۳): The first Persian dictionary was compiled around 1000 years ago. / The largest dictionary in the world took 134 years to complete (from 1864 to 1998). / Around 4,000 new words are added to the English dictionary every year.'),
dict(t='Conversation و واژگان جدید',b='''🗣️ Get Ready (کتاب، ص ۴۵–۴۶): A monolingual dictionary = فرهنگ یک‌زبانه (English–English) | A bilingual dictionary = فرهنگ دوزبانه (مثل English–Persian / Persian–English).
🗣️ Conversation (کتاب، ص ۴۷–۴۸): مجید در زنگ تفریح از معلم زبانش، آقای ایران‌مهر، دربارهٔ فرهنگ لغت مناسب می‌پرسد:
Mr. Iranmehr: Have you ever used a dictionary? — Majid: Actually, I haven’t. But I’ve heard that using a good dictionary can really help me learn English better.
Mr. Iranmehr: First, I recommend a learner’s dictionary … It is designed for foreign students.
Mr. Iranmehr: … dictionaries have different types, levels, and sizes … I suppose a monolingual dictionary is more suitable for you, because you can find word information in English.
Mr. Iranmehr: … there are usually three levels: elementary, intermediate and advanced. For you as a high school student, an elementary one is OK.
Majid: Do I need a small size one? — Mr. Iranmehr: Yes, a pocket dictionary. You can carry it wherever you go … you can use a free online dictionary, too. And also there are some free dictionaries for PCs and apps for smart phones.
Majid: … I’d like to use a pocket dictionary!
📚 واژگان Conversation: recommend = توصیه کردن | suppose = فرض کردن، گمان کردن | elementary = مقدماتی | intermediate = متوسط | advanced = پیشرفته | app = برنامهٔ گوشی | PC = رایانهٔ شخصی | smart phone = گوشی هوشمند
📚 New Words A (کتاب، ص ۴۹–۵۰):
'''+vocab([('avoid','پرهیز کردن، دوری کردن','Try to avoid foods that contain a lot of fat.'),('contain','شامل بودن، داشتن',''),('entry','مدخل (فرهنگ لغت)','I circled the dictionary entry for the word ‘purpose’.'),('symbol','نماد','C is the symbol for carbon.'),('stand for','مخففِ … بودن','I.R. stands for Islamic Republic.'),('figure out','فهمیدن، سر درآوردن','Mehran couldn’t figure out what the teacher was talking about.')])+'''
📚 New Words B (ص ۵۱):
'''+vocab([('combination','ترکیب','From the letters X and Y, we can get two combinations: XY and YX.'),('introduction','مقدمه','This book has only a two-page introduction.'),('effectively','به‌طور مؤثر','If you know how to study more effectively, you’ll be able to learn more.'),('arrange','مرتب کردن','We’ll need to arrange the chairs around the table.'),('jump into','بی‌مقدمه شروع کردن','I did not read the introduction and jumped into the next part.')]),
 d='dictionary: type (learner’s, monolingual/bilingual) | level (elementary, intermediate, advanced) | size (pocket)\nonline / PC / app',
 m='«mono = یک، bi = دو ⟸ monolingual / bilingual».'),
dict(t='Reading: How to Use a Dictionary + Highlighting',b='''📖 خلاصهٔ متن (کتاب، ص ۵۲–۵۳): A good dictionary gives … spellings, pronunciations and definitions … examples … هفت نکته:
۱. Choose the Right Dictionary — learner’s, general, picture … first identify your needs.
۲. Read the Introduction — how entries are arranged, what information is offered, what abbreviations and pronunciation symbols are used.
۳. Learn the Abbreviations — نمی‌دانی مخففِ چیست؟ گیج می‌شوی.
۴. Learn the Guide to Pronunciation — If you immediately jump into using the dictionary without understanding the pronunciation guide, it can be difficult to figure it out.
۵. Read the Guide Words — the two words at the top of each page that show the first and last entries on the page.
۶. Read the Definitions — exact meaning, pronunciation, part of speech, synonyms, antonyms, and probably its origin.
۷. Look for Collocations — learn ‘words in combination’ to expand your vocabulary.
🔍 Reading Strategy — Highlighting (کتاب، ص ۵۳): ایده‌های اصلی را هایلایت کن؛ نکته‌های کلیدی، نه جزئیات کم‌اهمیت؛ عبارت‌ها و بخش‌هایی از جمله، نه کل جمله؛ متن زیادی را هایلایت نکن.
📖 متن گرامر (ص ۵۷): Loghat-e Fors by Asadi Tusi — اولین فرهنگ فارسی که هنوز چاپ می‌شود؛ مدخل‌ها بر اساس حرف آخر کلمه مرتب شده‌اند.''',
 d='1 right dictionary → 2 introduction → 3 abbreviations → 4 pronunciation guide → 5 guide words → 6 definitions → 7 collocations',
 m='«guide words = دو کلمهٔ بالای صفحه: اولین و آخرین مدخل».'),
dict(t='Vocabulary: Word Part Families',b='''🔤 Word Part Families (کتاب، ص ۵۵): برای حدس معنی کلمهٔ ناآشنا، رابطه‌اش را با کلمه‌های هم‌خانواده پیدا کن (word attack). کتاب: effectively ⟸ effect.
با شناختن پیشوند و پسوند (Vision 2 درس ۲) کلمه‌های پیچیده را می‌شکنی:
• increasingly ⟸ increase | communicative ⟸ communicate | accidentally ⟸ accident | endangering ⟸ danger / endanger | unsuccessfully ⟸ success
• کتاب (ص ۵۶): disconnection ⟸ disconnect / connection / connect
• unexpectedly ⟸ un + expect + ed + ly | international ⟸ inter + nation + al | unchangeable ⟸ un + change + able | incomprehensible ⟸ in + comprehend + ible''',
 d='un + success + ful + ly = unsuccessfully\ndis + connect + ion = disconnection',
 m='«کلمه را مثل لگو جدا کن: پیشوند + ریشه + پسوند».'),
dict(t='Grammar 1: Relative Clauses',b='''📐 جملهٔ وابستهٔ موصولی (کتاب، ص ۵۷–۵۹): دو جمله را با who / whom / which / that یکی می‌کنیم؛ جملهٔ موصولی اسم قبلش را توضیح می‌دهد.
کتاب:
• The man plays golf. He lives at No. 10. ⟸ The man who plays golf lives at No. 10.
• The woman is coming to dinner. You met her yesterday. ⟸ The woman who(m) you met yesterday is coming to dinner.
• The cat lives near us. It was drinking milk. ⟸ The cat which lives near us was drinking milk.
• I found the keys. I lost the keys yesterday. ⟸ I found the keys which I lost yesterday.
• that به‌جای همه: The man that plays golf … / The cat that lives near us … / I found the keys that I lost yesterday.
⚠️ ضمیر تکراری (he، her، it، the keys) در جملهٔ موصولی حذف می‌شود.
✍️ تمرین D کتاب (ص ۵۹) — جواب‌ها: Mr. Sanders is a doctor who lives in a city. He works in a village which is near the city … The train which he catches is not very crowded. There are some teachers and workers who also work in the village … He reads books or newspapers which he borrows from the stand … He is the type of guy who likes to spend his time wisely.''',
 d='person → who (subject) / whom (object)\nthing / animal → which\nboth → that\nremove the repeated pronoun',
 m='«who = آدم، which = چیز، that = جوکر».'),
dict(t='Grammar 2: Conditional Type II + Speaking',b='''📐 شرطی نوع دوم (کتاب، ص ۶۰): برای موقعیت خیالی یا غیرواقعی در حال/آینده.
ساختار: If + گذشتهٔ ساده, would / could + فعل ساده
کتاب:
• If the old man had his glasses, he could read the paper. (عینک ندارد)
• They would be healthier if they lived in a village. (در روستا زندگی نمی‌کنند)
• If it got warmer, they would travel to the north.
• John could fix the car if he were home.
• If my mother were here, I would ask her for help.
• I would buy a house if I were you.
⚠️ با فعل be برای همهٔ فاعل‌ها were: If I were you / If he were home.
🗣️ Speaking Strategy: Talking about Imaginary Situations (کتاب، ص ۶۱):
What would you do if it weren’t raining? — Hmm… if it were sunny, I would go to the park.
We could play ‘Smart Kid’ if Sina were home.
الگوها: What would you do if you were me? / What would you do if you had wings? / What would you do if you were a university student?
🆚 نوع اول (Vision 2): If it rains, I will stay home. (ممکن) | نوع دوم: If it rained, I would stay home. (خیالی/بعید)
'''+NOPRON,
 d='If + past simple , would / could + V\nbe → were (all subjects)\nType I: real/possible | Type II: imaginary',
 m='«یک قدم به عقب در زمان = یک قدم دور از واقعیت».'),
dict(t='Writing: Paragraph & Topic Sentence',b='''✍️ پاراگراف (کتاب، ص ۶۳–۶۷): «A paragraph is a group of sentences about one idea». پاراگراف می‌تواند ۱. اطلاعات بدهد ۲. نظری بگوید ۳. چیزی را توضیح دهد ۴. داستان کوتاهی بگوید. برای ایدهٔ تازه، پاراگراف تازه.
📐 شکل پاراگراف: جمله‌ها پشت سر هم می‌آیند (نه هر جمله در یک خط)؛ هر جمله با حرف بزرگ شروع و با نقطه، علامت سؤال یا علامت تعجب تمام می‌شود.
🎯 جملهٔ موضوع (Topic sentence): مهم‌ترین جملهٔ پاراگراف؛ می‌گوید خواننده دربارهٔ چه خواهد خواند. دو بخش دارد:
۱. topic (موضوع) ۲. controlling idea (آنچه نویسنده روی آن تمرکز می‌کند)
کتاب: My sister and I (topic) respect our parents all the time (controlling idea). | A cheetah (topic) is a wild animal from the cat family (controlling idea).
Hint کتاب: جملهٔ موضوع معمولاً جملهٔ اول و گاهی آخر است، ولی ممکن است هر جای پاراگراف باشد.
✍️ تمرین B کتاب (از Vision 2): Language (topic) is a system of communication (controlling idea). | Art (topic) is what people create with imagination and skill (controlling idea). | Bad habits and addiction (topic) can be harmful to health (controlling idea).''',
 d='Paragraph = one idea\nTopic sentence = topic + controlling idea\nusually first (sometimes last)',
 m='«topic = دربارهٔ چه؟ controlling idea = چه چیزِ آن؟»')]
L['ex']=[
('یکی کن (کتاب): The man plays golf. He lives at No. 10.','The man who (that) plays golf lives at No. 10.','The man who he plays golf ✗ (ضمیر تکراری).'),
('یکی کن (کتاب): I found the keys. I lost the keys yesterday.','I found the keys which (that) I lost yesterday.','who برای شیء غلط است.'),
('کتاب (ص ۵۹): The train ……… he catches is not very crowded.','which (یا that)','—'),
('کتاب (ص ۵۹): He is the type of guy ……… likes to spend his time wisely.','who (یا that)','which برای انسان غلط است.'),
('کامل کن (کتاب، ص ۶۰): If my mother ……… here, I would ask her for help. (be)','were — شرطی نوع دوم، با be برای همه were.','If my mother was here در کتاب نیامده؛ شکل کتاب were است.'),
('کامل کن (کتاب): They ……… healthier if they lived in a village. (be)','would be','will be برای نوع دوم غلط است.'),
('معنی (کتاب): «If the old man had his glasses, he could read the paper.» در واقعیت چه خبر است؟','پیرمرد عینکش را ندارد و نمی‌تواند روزنامه بخواند (موقعیت غیرواقعی حال).','had اینجا معنی گذشته نمی‌دهد.'),
('Guide words در فرهنگ لغت چیست؟ (کتاب، Reading)','the two words at the top of each page that show the first and last entries on the page.','—'),
('Topic و controlling idea را جدا کن (کتاب): «A cheetah is a wild animal from the cat family.»','topic: A cheetah — controlling idea: is a wild animal from the cat family','—'),
('Word attack (کتاب، ص ۵۶): disconnection را بشکن.','dis + connect + ion ⟸ disconnect / connection / connect','—'),
('فرهنگ پیشنهادی آقای ایران‌مهر برای مجید چه ویژگی‌هایی دارد؟','a learner’s, monolingual, elementary, pocket dictionary','bilingual را پیشنهاد نکرد.'),
]
L['mini']=('Vision 3 · Lesson 2 — I would buy a house if I ……… you. (تست تألیفی از جملهٔ کتاب)',['am','will be','were','have been'],2,'شرطی نوع دوم: If + گذشته، و با be برای همهٔ فاعل‌ها were ⟸ if I were you. جملهٔ کتاب، ص ۶۰.')
L['keys']=['who انسان، which حیوان/شیء، that هر دو؛ whom مفعولی','ضمیر تکراری در جملهٔ موصولی حذف','If + گذشته, would/could + فعل ساده (خیالی)','were برای همهٔ فاعل‌ها در نوع دوم','Topic sentence = topic + controlling idea','۷ نکتهٔ استفاده از فرهنگ لغت؛ Highlighting؛ word attack']
L['traps']=['If I would have … ✗ در نوع دوم؛ would فقط در جملهٔ اصلی.','The book who … ✗ ⟸ The book which/that … ✓.','monolingual (یک‌زبانه) ≠ bilingual (دوزبانه).']
L['gloss']=[('monolingual','یک‌زبانه'),('bilingual','دوزبانه'),('entry','مدخل'),('stand for','مخففِ … بودن'),('figure out','فهمیدن'),('relative clause','جملهٔ موصولی'),('conditional type II','شرطی نوع دوم'),('topic sentence','جملهٔ موضوع')]
L['min']=60
lessons.append(L)
figures.append(dict(id='en12-l2-fig1',lesson=L['id'],after=5,title='Relative Clauses',caption='who / whom / which / that',source='Vision 3، چاپ ۱۴۰۵، ص ۵۷–۵۸ (بازطراحی)',
 svg=tree('Noun + relative pronoun + clause',['who (person, subject): The man who plays golf …','whom (person, object): The woman whom you met …','which (thing/animal): The cat which lives near us …','that (both): I found the keys that I lost.'],1)))
figures.append(dict(id='en12-l2-fig2',lesson=L['id'],after=6,title='Conditional I vs II',caption='ممکن یا خیالی',source='Vision 2 ص ۹۶ و Vision 3 ص ۶۰ (بازطراحی)',
 svg=compare('Type II (imaginary)','Type I (possible)',['If + past, would/could + V','If I were you, I would buy a house.','If it got warmer, they would travel.'],['If + present, will + V','If you study hard, you will pass.','If it rains, I will stay home.'])))

# ───────── Vision 3 — Lesson 3: Renewable Energy ─────────
L=basee(12,3,'renewable-energy','Renewable Energy','انرژی تجدیدپذیر',
 'گفت‌وگوی منجیل (توربین بادی و بادگیر یزد)، واژگان انرژی، متن Earth for our Children و مهارت یادداشت‌برداری، ضرب‌المثل‌ها، گرامر مجهول با فعل‌های وجهی (modal + be + شکل سوم فعل) و ماضی بعید (had + شکل سوم فعل)، راهبرد «کاری پیش از کار دیگر در گذشته»، و نگارش: جمله‌های پشتیبان و جملهٔ پایانی پاراگراف.',
 'سه جای اصلی اشتباه: ۱. مجهول با modal = modal + be + شکل سوم فعل (can be used، must be paid)؛ be همیشه ساده است (should is done ✗)؛ ۲. ماضی بعید = had + شکل سوم فعل برای کاری که «قبل از» کار دیگری در گذشته تمام شده؛ کار دوم گذشتهٔ ساده است (Joe had studied Chinese before he moved to China)؛ ۳. جملهٔ پشتیبان باید فقط دربارهٔ ایدهٔ جملهٔ موضوع باشد و جملهٔ پایانی همان ایده را تکرار می‌کند.',
 ['پایه از صفر انگلیسی ۷: گذشتهٔ ساده و شکل سوم فعل.','Vision 1 درس ۴: فعل‌های وجهی.','Vision 3 درس ۱: مجهول.'],
 (71,99))
L['steps']=[intro(L,['Interesting Facts و Get Ready (منابع انرژی، صرفه‌جویی)','Conversation: Emad و پدرش در منجیل','New Words and Expressions','Reading: Earth for our Children + Reading Strategy: Note taking','Vocabulary Development: Proverbs','Grammar: Passive with Modals','Grammar: Past Perfect + Speaking','Writing: Supporting & Concluding Sentences'],'💡 Interesting Facts (کتاب، ص ۷۱): The first wind machine was used in ancient Persia around 300 BC. / One wind turbine can produce enough electricity to power 300 homes. / Renewable energy sources create three times more jobs than fossil fuels. / Albert Einstein won the Nobel Prize in 1921 for his experiments with solar power.'),
dict(t='Conversation و واژگان جدید',b='''🗣️ Get Ready (کتاب، ص ۷۳–۷۴): منابع انرژی: wind، water، sunshine، plants | Hydropower ⟸ falling or running water | Solar energy ⟸ the sun | Wind turbines convert the kinetic energy in the wind into mechanical power.
🗣️ Conversation (کتاب، ص ۷۵–۷۶): عماد و پدرش در راه گیلان، در منجیل توربین‌های بادی بزرگ را می‌بینند:
Emad: Daddy, look at those big fans! — Father: They are actually wind turbines … wind turbines are used to produce electricity from wind power.
Emad: I know electricity can be produced from water and sunlight. How might it be generated from wind?
Father: Well, a wind turbine works the opposite of a fan. Instead of using electricity to make wind, a turbine uses wind to make electricity. It is a type of clean energy.
Emad: These wind turbines remind me of what I read about using wind power in Yazd’s buildings. — Father: You mean wind towers?
Emad: Yes, they are natural air cooling systems and can be used instead of electrical air conditioners. This is another source of clean energy, isn’t it? — Father: Yes, it is.
⟸ گرامر داخل گفت‌وگو: are used، can be produced، might it be generated، can be used (مجهول، با و بدون modal) و tag: isn’t it?
📚 واژگان Conversation: generate = تولید کردن | opposite = برعکس | blow = وزیدن | remind = یادآوری کردن | air conditioner = کولر، تهویهٔ مطبوع
📚 New Words A (کتاب، ص ۷۷–۷۸):
'''+vocab([('fossil fuel','سوخت فسیلی','Oil, coal and natural gas are three common fossil fuels.'),('source','منبع','The main sources of renewable energy are wind, water and sun.'),('rich in','غنی از','Iran is rich in oil resources.'),('pollute','آلوده کردن','The factory has polluted the river.'),('consume','مصرف کردن','The new light bulbs consume less electricity.'),('balcony','بالکن','My uncle often sits in the balcony …')])+'''
📚 New Words B (ص ۷۹):
'''+vocab([('variety','تنوع','They do a variety of fitness activities.'),('tide','جزر و مد','Here you can see two high and two low tides each day.'),('replace','جایگزین کردن؛ سر جایش گذاشتن','The factory replaced most of its workers with robots.'),('use up','تمام کردن (مصرف)','Don’t use up all the milk - we need some for breakfast.'),('forever','برای همیشه','No one can live forever.'),('demand','تقاضا','Demand for organic food is increasing.'),('convert','تبدیل کردن','The sofa converts into a bed.'),('absorb','جذب کردن','Plants absorb carbon dioxide.')]),
 d='fan: electricity → wind\nturbine: wind → electricity (opposite)\nwind towers (Yazd) = natural air cooling ≈ clean energy',
 m='«turbine = پنکهٔ برعکس».'),
dict(t='Reading: Earth for our Children + Note taking',b='''📖 خلاصهٔ متن (کتاب، ص ۸۰–۸۱):
• Energy is the ability to do work. It can take a variety of forms: mechanical, electrical, chemical, and nuclear.
• The main resources of the earth are fossil fuels such as natural gas, oil, and coal. We get most of our energy from these fossil fuels, but this is harmful to the environment. Fossil fuels are nonrenewable and cannot be replaced easily. Once we use them up, they’re gone forever. They are not clean as they pollute water or air.
• … clean energy resources … do not pollute the earth. Clean energy is renewable. It is made from resources that can be replaced, like wind, water, sunshine, tides, and plants. When renewable energy resources are used, the demand for fossil fuels is reduced.
• The most common type of clean energy is the solar power … People have used the sun as a heat source for thousands of years …
• … buildings or houses with big shiny panels on the roof. These are solar collectors that collect heat by absorbing sunlight and producing solar power … solar energy can be used in generating electricity … for watches, highway signs, houses and even space stations.
• … fewer fossil fuels are consumed each year and they are saved for the future generations.
🔍 Reading Strategy — Note taking (کتاب، ص ۸۱): همهٔ ایده‌ها و مثال‌های مهم را بیاور؛ فقط کلمه‌های مهم، نه جملهٔ کامل؛ از مخفف و نماد استفاده کن؛ در حاشیه یا برگهٔ جدا بنویس.
نمونه یادداشت (تألیفی): energy = ability to do work → forms: mech./elec./chem./nuclear | fossil fuels (gas, oil, coal): nonrenewable ✗ clean | clean energy: renewable (wind, water, sun, tides, plants) → demand for fossil fuels ↓ | solar = most common.''',
 d='Fossil fuels: nonrenewable, polluting, gone forever\nClean energy: renewable, wind/water/sun/tides/plants\nSolar = most common → solar collectors',
 m='«fossil = فسیل، یک بار مصرف؛ renewable = دوباره پر می‌شود».'),
dict(t='Vocabulary: Proverbs (ضرب‌المثل‌ها)',b='''🔤 Proverb (کتاب، ص ۸۳): «a short well-known sentence that gives practical advice about life». کتاب:
• God helps those who help themselves = از تو حرکت، از خدا برکت
• The early bird catches the worm = سحرخیز باش تا کامروا باشی
✍️ تمرین A کتاب (ص ۸۴) — جفت‌های معنی:
• Birds of a feather flock together ⟸ مردم با هم‌شبیه‌های خودشان معاشرت می‌کنند (معادل رایج: کبوتر با کبوتر، باز با باز)
• Actions speak louder than words ⟸ گفتن آسان است، انجام دادن مهم است (معادل رایج: به عمل کار برآید، به سخندانی نیست)
• Practice makes perfect ⟸ تمرین زیاد مهارت می‌آورد (معادل رایج: کار نیکو کردن از پر کردن است)
• Too many cooks spoil the broth ⟸ رهبر زیاد کار را خراب می‌کند (معادل رایج: آشپز که دو تا شد، آش یا شور می‌شود یا بی‌نمک)
• Easy come, easy go ⟸ پولی که آسان بیاید آسان می‌رود (معادل رایج: باد آورده را باد می‌برد)
• Two heads are better than one ⟸ همکاری فکر بهتر می‌سازد
• Don’t count your chickens before they hatch ⟸ پیش از نتیجه حساب باز نکن (معادل رایج: جوجه را آخر پاییز می‌شمارند)
• Out of sight, out of mind ⟸ از دل برود هر آن که از دیده برفت
ℹ️ معادل‌های فارسی جز دو مورد اول (که در خود کتاب آمده) پیشنهاد ما هستند (تألیفی).''',
 d='God helps those who help themselves = از تو حرکت، از خدا برکت\nThe early bird catches the worm = سحرخیز باش تا کامروا باشی',
 m='«ضرب‌المثل را با معادل فارسی‌اش جفت کن تا یادت بماند».'),
dict(t='Grammar 1: Passive with Modals',b='''📐 مجهول با فعل وجهی (کتاب، ص ۸۶–۸۷): modal + be + شکل سوم فعل (+ by کننده)
کتاب:
• The principal should call the parents. ⟸ The parents should be called (by the principal).
• The cook may make a fish salad for dinner. ⟸ A fish salad may be made for dinner (by the cook).
• People must obey the traffic rules. ⟸ The traffic rules must be obeyed (by everyone).
📖 متن کتاب (ص ۸۶، زباله به انرژی): … garbage can be changed directly into a liquid fuel, it can be used in cars … garbage should be collected and taken to a landfill … People may be paid for voluntary garbage delivery … people should be informed of this danger and warned about the possible harms.
✍️ تمرین E کتاب (ص ۸۷) — جواب‌ها: Something should be done about global warming … | The bill must be paid before leaving the restaurant. | Some dangerous gases may be produced when garbage is burned. | Wind can be changed into electricity.
مثال کتاب برای Speaking: Water can be converted into ice in cold weather.''',
 d='Active: S + modal + V + O\nPassive: O + modal + be + V3 (+ by S)\ncan / may / must / should / might + be + V3',
 m='«بعد از modal همیشه be ساده؛ بعد از be همیشه ستون سوم».'),
dict(t='Grammar 2: Past Perfect + Speaking',b='''📐 ماضی بعید (Past perfect) (کتاب، ص ۸۸): had + شکل سوم فعل؛ برای کاری که «پیش از» کار دیگری در گذشته انجام شده بود. کتاب:
• Joe had studied Chinese before he moved to China.
• She had never seen a bear before she went to the zoo.
• I knew I had seen that man somewhere before.
• Everything in the garden was brown because it hadn’t rained.
• They gave me some money back because I had paid too much.
• When I arrived at the party, my grandparents had already gone home.
• When I sent the book to her, she had already bought it.
⟸ کار اول (قدیمی‌تر): had + V3 | کار دوم: گذشتهٔ ساده | had برای همهٔ فاعل‌ها یکی است.
🗣️ Speaking Strategy: Talking about an Activity before another Activity in the Past (کتاب، ص ۸۹):
Before we played volleyball, we had taken some photographs. / After we had eaten lunch, we flew our kites. / … because we had made the kites ourselves!
الگوها: Before I …, I had … | After I had …, I …
📖 Listening کتاب (ص ۹۹): He had come to our office two or three times before … he was worried because he had lost his documents … he remembered that he had left his suitcase in his car!
'''+NOPRON,
 d='earlier action: had + V3\nlater action: V2\nbefore / after / when … already / never',
 m='«had = گذشتهٔ گذشته؛ دو کار، اولی می‌شود had».'),
dict(t='Writing: Supporting & Concluding Sentences',b='''✍️ جمله‌های پشتیبان (Supporting sentences) (کتاب، ص ۹۱): بعد از جملهٔ موضوع می‌آیند و می‌توانند: ایدهٔ جملهٔ موضوع را توضیح دهند | دلیل بیاورند | مثال بزنند | داستان کوتاهی بگویند.
تمرین A کتاب (حذف جملهٔ نامربوط): در پاراگراف «Ants are strange insects» ⟸ جمله‌های Yesterday, I saw an ant و I can run quickly too به ایدهٔ اصلی ربطی ندارند. در پاراگراف «The new century has brought big changes in communication» ⟸ Students should not use cell phones in schools و But some people do not have such phones نامربوط‌اند.
✍️ جملهٔ پایانی (Concluding sentence) (کتاب، ص ۹۲): معمولاً آخرین جملهٔ پاراگراف است و ایدهٔ جملهٔ موضوع را تکرار می‌کند؛ همهٔ پاراگراف‌ها جملهٔ پایانی ندارند.
تمرین B کتاب: پاراگراف Horses با «They are very useful farm animals» و پاراگراف Energy با «It is thus at the heart of everybody’s life» جملهٔ پایانی دارند؛ پاراگراف Elephant جملهٔ پایانی ندارد.
تمرین D کتاب (ص ۹۴): Trees are very valuable ⟸ T (موضوع) | They also cause rain / They take carbon dioxide … / They supply us with many necessary things ⟸ S (پشتیبان) | In short, the trees are the best friends of man ⟸ C (پایانی).
تمرین C (ترتیب پاراگراف منظومهٔ شمسی) — پیشنهاد ما (تألیفی، کلید کتاب در دسترس نیست): ۲ (The Solar System consists of …) ← ۴ (The Sun is the largest member …) ← ۱ (In order of distance … the planets are …) ← ۳ (… these planets revolve around it).''',
 d='Paragraph = Topic sentence (T) + Supporting sentences (S) + Concluding sentence (C)\nS: explain | reasons | examples | short story\nC: repeats the topic idea',
 m='«همبرگر پاراگراف: نان بالا T، گوشت S، نان پایین C».')]
L['ex']=[
('مجهول کن (کتاب): People must obey the traffic rules.','The traffic rules must be obeyed (by everyone).','must are obeyed ✗؛ بعد از modal فقط be.'),
('کتاب (ص ۸۷): The bill (must / pay) before leaving the restaurant.','The bill must be paid before leaving the restaurant.','—'),
('کتاب: Some dangerous gases (may / produce) when garbage is burned.','may be produced','—'),
('کتاب: Wind (can / change) into electricity.','can be changed','—'),
('کامل کن (کتاب، ص ۸۸): When I arrived at the party, my grandparents ……… already ……… home. (go)','had already gone — رفتن پدربزرگ و مادربزرگ پیش از رسیدن من بود.','went already از نظر معنی ترتیب را نشان نمی‌دهد.'),
('کامل کن (کتاب): Everything in the garden was brown because it ……… (not / rain).','hadn’t rained','didn’t rain ترتیب «پیش‌تر» را نمی‌رساند؛ شکل کتاب hadn’t rained است.'),
('کدام کار اول بوده؟ (کتاب) «Joe had studied Chinese before he moved to China.»','اول چینی خواند (had studied)، بعد به چین رفت (moved).','—'),
('تمرین D کتاب: «In short, the trees are the best friends of man.» چه نوع جمله‌ای است؟','Concluding sentence (C) — ایدهٔ جملهٔ موضوع را تکرار می‌کند.','—'),
('در Reading، سوخت‌های فسیلی چرا «پاک» نیستند و چرا «تجدیدناپذیر»ند؟','They pollute water or air؛ they cannot be replaced easily and once we use them up, they’re gone forever.','—'),
('توربین بادی چطور کار می‌کند؟ (کتاب، Conversation)','It works the opposite of a fan: instead of using electricity to make wind, a turbine uses wind to make electricity.','—'),
('ضرب‌المثل کتاب: «The early bird catches the worm» معادل فارسی؟','سحرخیز باش تا کامروا باشی (کتاب، ص ۸۳).','—'),
]
L['mini']=('Vision 3 · Lesson 3 — Wind ……… into electricity. (تست تألیفی از جملهٔ کتاب، ص ۸۷)',['can change','can be changed','can is changed','can been changed'],1,'مجهول با modal: modal + be + شکل سوم فعل ⟸ can be changed.')
L['keys']=['modal + be + V3 (مجهول با فعل وجهی)','had + V3 برای کار قدیمی‌تر؛ کار بعدی گذشتهٔ ساده','Before I …, I had … / After I had …, I …','پاراگراف: T + S + C','Note taking؛ سوخت فسیلی/انرژی تجدیدپذیر','ضرب‌المثل‌ها و معادل فارسی']
L['traps']=['should is done ✗ ⟸ should be done ✓.','در ماضی بعید had برای همهٔ فاعل‌هاست (has had ✗ در این معنی).','جملهٔ پشتیبانِ نامربوط (مثل I can run quickly too) پاراگراف را خراب می‌کند.']
L['gloss']=[('renewable','تجدیدپذیر'),('fossil fuel','سوخت فسیلی'),('generate','تولید کردن'),('pollute','آلوده کردن'),('convert','تبدیل کردن'),('absorb','جذب کردن'),('past perfect','ماضی بعید'),('concluding sentence','جملهٔ پایانی')]
L['min']=60
lessons.append(L)
figures.append(dict(id='en12-l3-fig1',lesson=L['id'],after=3,title='Energy Sources',caption='تجدیدپذیر و تجدیدناپذیر',source='Vision 3، چاپ ۱۴۰۵، ص ۸۰–۸۱ (بازطراحی)',
 svg=compare('Nonrenewable','Renewable (clean)',['oil, coal, natural gas','pollute water or air','gone forever'],['wind, water, sunshine','tides, plants','solar = most common'])))
figures.append(dict(id='en12-l3-fig2',lesson=L['id'],after=6,title='Past Perfect timeline',caption='دو کار در گذشته',source='Vision 3، چاپ ۱۴۰۵، ص ۸۸–۸۹ (بازطراحی)',
 svg=chain(['Earlier: Joe had studied Chinese (had + V3)','then','Later: he moved to China (past simple)','Now'],'Past Perfect')))
