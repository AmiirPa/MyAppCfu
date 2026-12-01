"""«پایه از صفر مطلق» انگلیسی — پیش از Vision 1. همه‌چیز به فارسی ساده؛ هر اصطلاح در اولین کاربرد تعریف می‌شود. «پایه — تألیفی»."""
from common import fa
from figs import tree, chain, compare
BOOKE='پایه از صفر مطلق — انگلیسی (پیش از Vision 1)'
CHE='🔰 پایه از صفر مطلق (پیش از Vision 1)'
def basee(num,slug,title,sub,why):
    return dict(id=f'en1406-00-paye-{num:02d}-{slug}',subject='english',order=900+num,num=0,grade='G10',book=BOOKE,
        badge=f'🔰 پایه — تألیفی · انگلیسی {fa(num)}',title=f'پایه از صفر انگلیسی {fa(num)} (پیش از Vision 1 دهم): {title}',sub=sub,why=why,
        chapter=0,chapterTitle=CHE,min=30,found=True)
def box(pre,terms):
    return dict(t='اول این‌ها رو بلد باش',b='🟢 پیش‌نیاز: '+pre+'\n'+'\n'.join(f'🔤 «{a}» {b}' for a,b in terms)+'\n\nℹ️ این درس «پایه — تألیفی» است: دانش پایهٔ عمومی برای شروع از صفر، نه متن کتاب درسی.',d='',m='')
lessons=[]; figures=[]

# ───────── ۱. الفبا ─────────
L=basee(1,'alphabet','الفبای انگلیسی: ۲۶ حرف، بزرگ و کوچک، نام و صدا',
 'هر ۲۶ حرف را با شکل بزرگ و کوچک، نام حرف و صدایی که معمولاً می‌دهد، با یک کلمهٔ ساده یاد می‌گیری.',
 'انگلیسی از چپ به راست نوشته می‌شود و هر حرف «نام» و «صدا»ی جدا دارد؛ قاطی کردن این دو اولین مشکل است.')
L['steps']=[
box('هیچ! فقط الفبای فارسی را بلد باش.',[('حرف','یعنی کوچک‌ترین علامت نوشتن؛ مثل «ب» در فارسی و b در انگلیسی.'),('حرف بزرگ (capital)','یعنی شکل بزرگ حرف که اول اسم‌ها و اول جمله می‌آید؛ مثال: A، B.'),('حرف کوچک (small)','یعنی شکل معمولی حرف وسط کلمه‌ها؛ مثال: a، b.'),('کلمه (word)','یعنی چند حرف کنار هم که یک معنی دارند؛ مثال: cat = گربه.')]),
dict(t='جهت نوشتن و ۲۶ حرف',b='''انگلیسی از «چپ به راست» نوشته می‌شود (برعکس فارسی).
حروف، به ترتیب (بزرگ/کوچک — نام حرف به فارسی — صدای معمول — مثال):
A a — «اِی» — صدای «اَ» یا «اِی» — apple (سیب)
B b — «بی» — «ب» — book (کتاب)
C c — «سی» — «ک» یا «س» — cat (گربه)، city (شهر)
D d — «دی» — «د» — dog (سگ)
E e — «ای» — «اِ» یا «ای» — egg (تخم‌مرغ)
F f — «اِف» — «ف» — fish (ماهی)
G g — «جی» — «گ» یا «ج» — go (رفتن)، giraffe (زرافه)
H h — «اِیچ» — «ه» — hat (کلاه)
I i — «آی» — «ای» یا «آی» — ink (جوهر)، ice (یخ)
J j — «جِی» — «ج» — jam (مربا)
K k — «کِی» — «ک» — kite (بادبادک)
L l — «اِل» — «ل» — lion (شیر)
M m — «اِم» — «م» — milk (شیر خوراکی)
N n — «اِن» — «ن» — nose (بینی)
O o — «اُو» — «آ» یا «اُو» — orange (پرتقال)، old (پیر)
P p — «پی» — «پ» — pen (خودکار)
Q q — «کیو» — «کو» (تقریباً همیشه با u: qu) — queen (ملکه)
R r — «آر» — «ر» — red (قرمز)
S s — «اِس» — «س» یا «ز» — sun (خورشید)
T t — «تی» — «ت» — tea (چای)
U u — «یو» — «اَ» یا «یو» — up (بالا)، use (استفاده کردن)
V v — «وی» — «و» (لب پایین زیر دندان) — van (ون)
W w — «دابِل یو» — «و» (با گرد کردن لب) — water (آب)
X x — «اِکس» — «کس» — box (جعبه)
Y y — «وای» — «ی» — yes (بله)
Z z — «زِد» (بریتانیایی) / «زی» (آمریکایی) — «ز» — zoo (باغ‌وحش)''',
 d='A B C D E F G H I J K L M N O P Q R S T U V W X Y Z\na b c d e f g h i j k l m n o p q r s t u v w x y z',m='آهنگ ABC را بخوان تا ترتیب در ذهنت بماند.'),
dict(t='نام حرف ≠ صدای حرف؛ حروف صدادار و بی‌صدا',b='''🔤 «نام حرف» یعنی وقتی حرف را تنها می‌خوانی؛ «صدای حرف» یعنی وقتی داخل کلمه است.
مثال: نام b «بی» است ولی در book فقط «ب» صدا می‌دهد.
🔤 «حرف صدادار» (vowel) یعنی حرفی که صدای «اَ، اِ، اُ، ای، او» می‌سازد: a, e, i, o, u (و گاهی y).
🔤 «حرف بی‌صدا» (consonant) یعنی بقیهٔ حرف‌ها: b, c, d, f, ...
مثال: در cat، حرف a صدادار است و c و t بی‌صدا.
✍️ حرف بزرگ کجا؟ ۱) اول جمله: My name is Ali. ۲) اول اسم آدم و شهر: Ali, Tehran. ۳) کلمهٔ I (من) همیشه بزرگ است.''',
 d='صدادار: a e i o u | بی‌صدا: بقیه',m='a e i o u = «پنج صدادار».'),
]
L['gold']=['۲۶ حرف، از چپ به راست.','۵ صدادار: a e i o u.','حرف بزرگ: اول جمله، اول اسم خاص، و I.']
L['ex']=[
('شکل کوچکِ B، D، G را بنویس.','b، d، g.','b و d را قاطی نکن: شکم b به راست، شکم d به چپ.'),
('نام حرف «h» و صدایش در hat چیست؟','نام: «اِیچ»؛ صدا در hat: «ه».','—'),
('در کلمهٔ dog کدام حرف صدادار است؟','o.','—'),
('کدام نوشتن درست است: «ali is my friend» یا «Ali is my friend»؟','Ali is my friend؛ اول جمله و اسم آدم بزرگ است.','—'),
('حرف c در cat و city چه صدایی دارد؟','در cat «ک»، در city «س».','c قبل از e و i اغلب «س» است.'),
('حرف g در go و giraffe؟','go = «گ»؛ giraffe = «ج».','—'),
('کدام حرف تقریباً همیشه با u می‌آید؟','q، مثل queen.','—'),
('کلمهٔ «من» در انگلیسی چیست و چطور نوشته می‌شود؟','I؛ همیشه با حرف بزرگ.','i کوچک ننویس.'),
('حرف‌های صدادار کلمهٔ apple را جدا کن.','a و e.','—'),
('۵ حرف بعد از M را به ترتیب بنویس.','N O P Q R.','—'),
]
L['mini']=('کدام گروه همه «حرف صدادار» است؟',['b, c, d','a, e, o','m, n, p','s, t, z'],1,'حروف صدادار a, e, i, o, u هستند؛ گروه دوم همه صدادارند.')
L['keys']=['۲۶ حرف با شکل بزرگ و کوچک.','نام حرف و صدای حرف.','صدادار و بی‌صدا.','قواعد حرف بزرگ.']
L['traps']=['b/d و p/q را از هم جدا کن.']
L['gloss']=[('letter','حرف'),('word','کلمه'),('vowel','حرف صدادار'),('consonant','حرف بی‌صدا'),('capital','حرف بزرگ')]
lessons.append(L)
figures.append(dict(id='en0-p1-fig1',lesson=L['id'],after=2,title='صدادارها و بی‌صداها',caption='',source='پایه — تألیفی',
 svg=compare('بی‌صدا (consonant)','صدادار (vowel)',['b c d f g h','j k l m n p','q r s t v w x z'],['a  e  i  o  u','(و گاهی y)'])))

# ───────── ۲. صدای حروف و خواندن کلمهٔ ساده (phonics) ─────────
L=basee(2,'phonics','خواندن کلمه‌های ساده: صداهای کوتاه و بلند، ترکیب‌های sh, ch, th',
 'یاد می‌گیری کلمه‌های سه‌حرفی (cat، pen، sit) را صدا به صدا بخوانی، e آخر کلمه، و ترکیب‌های پرکاربرد.',
 'در انگلیسی هر حرف همیشه یک صدا نمی‌دهد؛ ولی چند قاعدهٔ ساده بیشتر کلمه‌های پایه را پوشش می‌دهد.')
L['steps']=[
box('پایه از صفر انگلیسی ۱ (الفبا).',[('تلفظ (pronunciation)','یعنی طرز درست گفتن یک کلمه؛ مثال: book را «بوک» می‌گوییم.'),('هجا (syllable)','یعنی تکه‌ای از کلمه که یک صدای صدادار دارد؛ مثال: ap-ple دو هجا دارد.'),('ترکیب (digraph)','یعنی دو حرف که با هم یک صدا می‌سازند؛ مثال: sh = «ش».')]),
dict(t='صداهای کوتاه: کلمه‌های سه‌حرفی',b='''وقتی یک حرف صدادار بین دو بی‌صدا باشد، معمولاً صدای «کوتاه» دارد:
a = «اَ» ⟸ cat (کَت، گربه)، bag (بَگ، کیف)، hat (هَت)
e = «اِ» ⟸ pen (پِن)، bed (بِد، تخت)، red (رِد، قرمز)
i = «ای کوتاه» ⟸ sit (سیت، نشستن)، big (بیگ، بزرگ)، six (سیکس، شش)
o = «آ» ⟸ hot (هات، داغ)، dog (داگ)، box (باکس)
u = «اَ» ⟸ sun (سَن)، cup (کَپ، فنجان)، bus (بَس)
روش خواندن: صدا به صدا بگو و به هم بچسبان: c-a-t ⟸ «ک» + «اَ» + «ت» = «کَت».''',
 d='بی‌صدا + صدادار + بی‌صدا ⟸ صدای کوتاه: cat, pen, sit, hot, sun',m='«کت، پن، سیت، هات، سن»'),
dict(t='e آخر کلمه و صداهای بلند',b='''🔤 «e ساکت» (silent e) یعنی e آخر کلمه که خودش خوانده نمی‌شود ولی صدادارِ قبلی را «بلند» می‌کند (همان نام حرف):
cap (کَپ، کلاه لبه‌دار) ⟸ cape (کِیپ، شنل)
kit (کیت) ⟸ kite (کایت، بادبادک)
hop (هاپ، پریدن) ⟸ hope (هُوپ، امید)
cut (کَت، بریدن) ⟸ cute (کیوت، بامزه)
دو صدادار کنار هم هم اغلب صدای بلند دارند: ee = «ای» ⟸ see (سی، دیدن)، tree (تری، درخت)؛ oo = «او» ⟸ moon (مون، ماه)، book (بوک).''',
 d='kit ⟸ kite | hop ⟸ hope | ee = ای | oo = او',m='e آخر «ساکت ولی جادوگر» است.'),
dict(t='ترکیب‌های مهم و حرف‌های ساکت',b='''sh = «ش» ⟸ ship (کشتی)، fish (ماهی)
ch = «چ» ⟸ chair (صندلی)، lunch (ناهار)
th = صدایی بین «ث/ذ»: نوک زبان بین دندان‌ها ⟸ three (سه)، this (این)، mother (مادر)
ph = «ف» ⟸ phone (تلفن)
ng = «نگ» نرم ⟸ sing (آواز خواندن)، long (بلند)
wh = «و» ⟸ what (چه)، where (کجا)
حرف‌های ساکت (نوشته می‌شوند ولی خوانده نمی‌شوند): k در know (نُو، دانستن)، w در write (رایت، نوشتن)، b در climb (کلایم، بالا رفتن)، gh در night (نایت، شب).
پایانهٔ s: «س» بعد از p,t,k (cats) و «ز» بعد از بقیه (dogs).''',
 d='sh ش | ch چ | th ث/ذ | ph ف | wh و',m='know و write: «k و w خوابند».'),
]
L['gold']=['صدادار بین دو بی‌صدا ⟸ صدای کوتاه.','e آخر ⟸ صدادار قبلی بلند.','sh=ش، ch=چ، th=ث/ذ، ph=ف.']
L['ex']=[
('bag را صدا به صدا بخوان.','b-a-g ⟸ «ب» + «اَ» + «گ» = «بَگ» (کیف).','—'),
('فرق kit و kite در خواندن؟','kit = «کیت»؛ kite = «کایت»؛ e آخر i را بلند کرد.','—'),
('fish و chair را بخوان.','«فیش»، «چِر»؛ sh = ش، ch = چ.','—'),
('در know کدام حرف خوانده نمی‌شود؟','k؛ تلفظ «نُو».','با no هم‌صداست.'),
('three را چطور می‌گوییم؟','نوک زبان بین دندان‌ها: «ثری».','«تری» نگو (tree = درخت).'),
('phone را بخوان.','«فُون»؛ ph = ف و e آخر o را بلند کرده.','—'),
('moon و book: oo در هر کدام؟','moon «مون» (او بلند)؛ book «بوک» (او کوتاه‌تر).','—'),
('s آخر cats و dogs چه صدایی دارد؟','cats «کتس»؛ dogs «داگز».','—'),
('hop و hope را معنی کن.','hop = پریدن؛ hope = امید.','—'),
('کلمهٔ apple چند هجا دارد؟','دو: ap-ple.','—'),
]
L['mini']=('کلمهٔ kite چطور خوانده می‌شود؟',['کیت','کایت','کیتی','کِت'],1,'e آخر صدادار i را بلند (نام حرف = «آی») می‌کند: «کایت».')
L['keys']=['صداهای کوتاه.','e ساکت.','ترکیب‌ها و حرف‌های ساکت.']
L['traps']=['tree و three را قاطی نکن.']
L['gloss']=[('pronunciation','تلفظ'),('syllable','هجا'),('silent','ساکت')]
lessons.append(L)

# ───────── ۳. اصطلاحات دستور زبان از صفر ─────────
L=basee(3,'grammar-terms','کلمه‌های دستور زبان از صفر: اسم، فعل، فاعل، مفعول، صفت، قید، جمله، زمان',
 'قبل از هر قاعده‌ای باید بدانی «فعل» و «فاعل» یعنی چه. همه با مثال فارسی و انگلیسی کنار هم.',
 'کتاب Vision می‌گوید «فعل را به گذشته ببر» یا «فاعل جمع است»؛ اگر این کلمه‌ها را ندانی، هیچ قاعده‌ای را نمی‌فهمی.')
L['steps']=[
box('پایه از صفر انگلیسی ۱ و ۲.',[('دستور زبان (grammar)','یعنی قانون‌های ساختن جمله؛ مثل قانون بازی.'),('جمله (sentence)','یعنی چند کلمه که با هم یک پیام کامل می‌سازند؛ مثال: «علی آمد.» / Ali came.')]),
dict(t='اسم، ضمیر، صفت',b='''🔤 اسم (noun) = کلمه‌ای که نام آدم، حیوان، چیز، جا یا مفهوم است. ⟸ Ali، cat (گربه)، book (کتاب)، Tehran، love (عشق).
🔤 ضمیر (pronoun) = کلمه‌ای که جای اسم می‌نشیند تا تکرار نشود. ⟸ «علی آمد. او خسته بود.» / Ali came. He was tired. (He = او)
🔤 صفت (adjective) = کلمه‌ای که حالت و ویژگی اسم را می‌گوید. ⟸ big (بزرگ)، red (قرمز)، happy (خوشحال): a big cat = یک گربهٔ بزرگ.
⚠️ در انگلیسی صفت «قبل» از اسم می‌آید: a red car (یک ماشینِ قرمز)، نه a car red.''',d='اسم = نام | ضمیر = جانشین اسم | صفت = ویژگی اسم (قبل از اسم)',m='صفت انگلیسی «جلوتر» می‌ایستد.'),
dict(t='فعل، فاعل، مفعول',b='''🔤 فعل (verb) = کلمه‌ای که «کار» یا «حالت» را نشان می‌دهد. ⟸ eat (خوردن)، go (رفتن)، read (خواندن)، be (بودن).
🔤 فاعل (subject) = کسی یا چیزی که کار را انجام می‌دهد؛ معمولاً اول جمله. ⟸ «مریم کتاب می‌خواند» ⟸ فاعل: مریم. / Maryam reads a book. ⟸ subject: Maryam.
🔤 مفعول (object) = چیزی یا کسی که کار روی آن انجام می‌شود. ⟸ در همان جمله: «کتاب» / a book.
سؤال جادویی برای پیدا کردن: «چه کسی ...؟» ⟸ فاعل؛ «چه چیزی را ...؟» ⟸ مفعول.''',d='فاعل (کننده) ⟸ فعل (کار) ⟸ مفعول (کار روی آن)',m='«کی؟» = فاعل؛ «چی را؟» = مفعول.'),
dict(t='ترتیب کلمه‌ها: فارسی SOV، انگلیسی SVO',b='''فارسی: فاعل + مفعول + فعل ⟸ «من سیب می‌خورم.» (فعل آخر)
انگلیسی: فاعل + فعل + مفعول ⟸ I eat an apple. (فعل وسط)
🔤 S = subject (فاعل)، V = verb (فعل)، O = object (مفعول).
مثال‌ها:
• She likes music. ⟸ او موسیقی دوست دارد.
• We play football. ⟸ ما فوتبال بازی می‌کنیم.
• Reza reads the book. ⟸ رضا کتاب را می‌خواند.
جای «کجا» و «کی» معمولاً آخر جمله است: I study English at home every day. (من هر روز در خانه انگلیسی می‌خوانم.)''',d='فارسی: S O V | انگلیسی: S V O (+ جا + زمان)',m='انگلیسی: «کی + کار + چی».'),
dict(t='قید و زمان (tense)',b='''🔤 قید (adverb) = کلمه‌ای که چگونگی، زمان یا مکانِ کار را می‌گوید. ⟸ quickly (سریع)، today (امروز)، here (اینجا): He runs quickly.
🔤 زمان فعل (tense) = شکلی از فعل که نشان می‌دهد کار کی انجام شده: گذشته، حال، آینده.
 • حال: I play. (بازی می‌کنم)
 • گذشته: I played. (بازی کردم)
 • آینده: I will play. (بازی خواهم کرد)
🔤 حرف اضافه (preposition) = کلمهٔ کوچکی که رابطهٔ جا یا زمان را می‌گوید: in (در)، on (روی)، at (در/سرِ)، under (زیر).
🔤 حرف تعریف (article) = a/an (یک) و the (آن/همان) که قبل از اسم می‌آیند (درس ۵).''',d='گذشته ⟵ حال ⟵ آینده: played / play / will play',m=''),
]
L['gold']=['اسم، ضمیر، صفت، فعل، قید، حرف اضافه.','فاعل = کننده؛ مفعول = کار روی آن.','انگلیسی: S + V + O؛ فارسی: S + O + V.','زمان فعل: گذشته، حال، آینده.']
L['ex']=[
('در Sara drinks milk فاعل، فعل و مفعول کدام است؟','فاعل Sara، فعل drinks، مفعول milk.','—'),
('«ما غذا می‌خوریم» را با ترتیب انگلیسی بنویس.','We eat food. (فاعل + فعل + مفعول)','We food eat غلط است.'),
('در a happy boy کدام صفت است؟','happy.','—'),
('کدام کلمه فعل است: book, run, blue؟','run (دویدن).','—'),
('ضمیرِ جانشینِ «Ali» و «Maryam» چیست؟','Ali ⟸ he؛ Maryam ⟸ she.','—'),
('در He speaks slowly قید کدام است؟','slowly (آهسته).','—'),
('زمان I played را بگو.','گذشته.','—'),
('کدام درست است: a car red یا a red car؟','a red car؛ صفت قبل از اسم.','—'),
('در The cat is under the table حرف اضافه؟','under (زیر).','—'),
('«رضا هر روز در مدرسه فوتبال بازی می‌کند» را مرتب کن.','Reza plays football at school every day.','جا قبل از زمان.'),
]
L['mini']=('در جملهٔ «Ali reads a book» مفعول کدام است؟',['Ali','reads','a book','هیچ‌کدام'],2,'مفعول چیزی است که کار روی آن انجام می‌شود: a book. Ali فاعل و reads فعل است.')
L['keys']=['اجزای کلام.','فاعل، فعل، مفعول.','SVO.','زمان‌ها.']
L['traps']=['فعل انگلیسی وسط جمله است، نه آخر.']
L['gloss']=[('noun','اسم'),('verb','فعل'),('subject','فاعل'),('object','مفعول'),('adjective','صفت'),('adverb','قید'),('tense','زمان فعل')]
lessons.append(L)
figures.append(dict(id='en0-p3-fig1',lesson=L['id'],after=3,title='ترتیب جمله: فارسی و انگلیسی',caption='جای فعل فرق دارد',source='پایه — تألیفی',
 svg=compare('English (S V O)','فارسی (S O V)',['I','eat','an apple'],['من','سیب','می‌خورم'])))

# ───────── ۴. ضمایر و to be ─────────
L=basee(4,'pronouns-be','ضمیرها و فعل to be (am / is / are، was / were)',
 'هفت ضمیر فاعلی، صفت‌های ملکی (my, your, ...) و فعل «بودن» در حال و گذشته؛ با منفی و سؤالی.',
 'to be پرکاربردترین فعل انگلیسی است و شکلش با فاعل عوض می‌شود؛ بدون آن هیچ جملهٔ ساده‌ای نمی‌سازی.')
L['steps']=[
box('پایه از صفر انگلیسی ۳ (فاعل، فعل، ضمیر، صفت).',[('مفرد (singular)','یعنی یکی؛ مثال: a cat.'),('جمع (plural)','یعنی بیش از یکی؛ مثال: cats.'),('شخص','یعنی گوینده (من/ما)، شنونده (تو/شما) یا غایب (او/آن‌ها).')]),
dict(t='ضمیرهای فاعلی و ملکی',b='''ضمیر فاعلی (جای فاعل) ⟸ صفت ملکی (مالِ ...، قبل از اسم):
I (من) ⟸ my (ـَم): my book = کتابم
you (تو/شما) ⟸ your: your bag
he (او، مرد) ⟸ his: his car
she (او، زن) ⟸ her: her name
it (آن، چیز/حیوان) ⟸ its: its color
we (ما) ⟸ our: our school
they (آن‌ها) ⟸ their: their house
ضمیر مفعولی (بعد از فعل): me, you, him, her, it, us, them ⟸ He helps me. (او به من کمک می‌کند.)''',d='I/my/me | you/your/you | he/his/him | she/her/her | it/its/it | we/our/us | they/their/them',m='فارسی یک «او» دارد؛ انگلیسی دو تا: he و she.'),
dict(t='to be در حال: am / is / are',b='''🔤 to be = فعل «بودن/هستن» (مثل «ـَم، ـه، ـند» آخر جملهٔ فارسی).
I am (هستم) ⟸ I am a student. (من دانش‌آموزم.)
he / she / it is ⟸ She is happy. (او خوشحال است.)
you / we / they are ⟸ We are friends. (ما دوستیم.)
شکل کوتاه: I'm, he's, she's, it's, you're, we're, they're.
➖ منفی: بعد از be یک not ⟸ I am not tired. / He isn't here. / They aren't at home.
❓ سؤالی: be را اول جمله بیاور ⟸ Are you a student? — Yes, I am. / No, I'm not. ⟸ Is she your sister?''',d='I ⟸ am | he/she/it ⟸ is | you/we/they ⟸ are',m='«اَم، ایز، آر»: من، تک‌نفر، چندنفر.'),
dict(t='to be در گذشته: was / were',b='''I / he / she / it ⟸ was ⟸ I was at school yesterday. (دیروز در مدرسه بودم.)
you / we / they ⟸ were ⟸ They were happy. (آن‌ها خوشحال بودند.)
➖ منفی: wasn't / weren't ⟸ It wasn't cold.
❓ سؤالی: Was he sick? — Yes, he was. / Were you at home? — No, we weren't.
there is / there are (هست / هستند، وجود دارد): There is a book on the desk. / There are two cats in the garden. ⟸ گذشته: there was / there were.''',d='am/is ⟸ was | are ⟸ were',m='«واز» برای تکی، «وِر» برای جمعی و you.'),
]
L['gold']=['I am / he-she-it is / you-we-they are.','was (I, he, she, it) / were (you, we, they).','منفی: + not؛ سؤالی: be اول جمله.']
L['ex']=[
('جای خالی: She ___ a teacher.','is.','—'),
('جای خالی: They ___ at the park yesterday.','were (گذشته، جمع).','—'),
('منفی کن: I am hungry.','I am not hungry. / I\'m not hungry.','I amn\'t نداریم.'),
('سؤالی کن: He is your brother.','Is he your brother?','—'),
('جای خالی: This is ___ book. (کتاب من)','my.','I book غلط است.'),
('جای خالی: ___ name is Sara. (اسم او – زن)','Her.','—'),
('جای خالی: There ___ three apples.','are (سه تا = جمع).','—'),
('جواب کوتاه: Were you at home? (بله)','Yes, I was.','—'),
('مفعول درست: Help ___. (به ما)','us.','we غلط است.'),
('جای خالی: It ___ cold last night.','was.','—'),
]
L['mini']=('کدام درست است؟',['They is students.','I are happy.','We are friends.','She are tired.'],2,'we با are می‌آید؛ they با are، I با am و she با is.')
L['keys']=['ضمیرهای فاعلی/ملکی/مفعولی.','am/is/are.','was/were.','there is/are.']
L['traps']=['his مال مرد، her مال زن.','it\'s (it is) با its (مالِ آن) فرق دارد.']
L['gloss']=[('pronoun','ضمیر'),('singular','مفرد'),('plural','جمع')]
lessons.append(L)
figures.append(dict(id='en0-p4-fig1',lesson=L['id'],after=2,title='to be با هر فاعل',caption='حال و گذشته',source='پایه — تألیفی',
 svg=tree('to be = بودن',['I ⟸ am / was','he, she, it ⟸ is / was','you ⟸ are / were','we, they ⟸ are / were'],cols=2)))

# ───────── ۵. have، a/an/the، جمع ─────────
L=basee(5,'have-articles-plural','have / has، a / an / the، و جمع بستن اسم',
 'داشتن (have/has)، حرف‌های تعریف و ساختن جمع (s, es, ies و جمع‌های بی‌قاعده).',
 'a و an و the در فارسی معادل دقیق ندارند و جمع‌های بی‌قاعده (child ⟸ children) را باید جدا یاد گرفت.')
L['steps']=[
box('پایه از صفر انگلیسی ۳ و ۴.',[('حرف تعریف (article)','یعنی کلمهٔ کوچک قبل از اسم: a/an (یک) و the (آن/همان).'),('قاعده‌مند','یعنی طبق قانون همیشگی ساخته می‌شود؛ بی‌قاعده = باید جدا حفظ کرد.')]),
dict(t='have / has (داشتن)',b='''I / you / we / they ⟸ have ⟸ I have a brother. (یک برادر دارم.)
he / she / it ⟸ has ⟸ She has a cat.
گذشته برای همه: had ⟸ We had a test yesterday.
➖ منفی: don't have / doesn't have ⟸ He doesn't have a car.
❓ سؤالی: Do you have a pen? / Does she have a phone?''',d='I/you/we/they ⟸ have | he/she/it ⟸ has | گذشته ⟸ had',m='has برای «تک‌نفرِ سوم» (he, she, it).'),
dict(t='a / an / the',b='''🔤 a = «یک» قبل از کلمه‌ای که با «صدای» بی‌صدا شروع می‌شود ⟸ a book, a car, a university (یونیورسیتی؛ صدای «ی»).
🔤 an = «یک» قبل از «صدای» صدادار ⟸ an apple, an egg, an hour (h ساکت: «آوِر»).
🔤 the = «آن/همان»؛ برای چیزی که شنونده می‌داند کدام است یا قبلاً گفته شده ⟸ I have a dog. The dog is black.
the برای چیزهای یکتا: the sun, the moon.
بدون حرف تعریف: اسم جمع یا غیرقابل‌شمارش به معنی کلی ⟸ Cats like milk.''',d='a + صدای بی‌صدا | an + صدای صدادار | the = همان مشخص',m='«اَن» قبل از «آ، اِ، ای، او».'),
dict(t='جمع بستن اسم',b='''قاعده‌مند:
۱. بیشتر اسم‌ها + s ⟸ book ⟸ books، cat ⟸ cats
۲. بعد از s, x, sh, ch, o ⟸ + es ⟸ box ⟸ boxes، bus ⟸ buses، watch ⟸ watches، tomato ⟸ tomatoes
۳. بی‌صدا + y ⟸ y را ies کن ⟸ baby ⟸ babies، city ⟸ cities (ولی boy ⟸ boys)
۴. f/fe ⟸ ves ⟸ knife ⟸ knives، leaf ⟸ leaves
بی‌قاعده (حفظی): man ⟸ men، woman ⟸ women، child ⟸ children، person ⟸ people، tooth ⟸ teeth، foot ⟸ feet، mouse ⟸ mice.
🔤 قابل‌شمارش = می‌شود شمرد (one apple, two apples)؛ غیرقابل‌شمارش = نمی‌شود شمرد و جمع نمی‌گیرد (water, milk, money, information).''',d='+s | +es | y⟸ies | f⟸ves | بی‌قاعده: men, children, people, teeth',m='child ⟸ children: «چیلدرِن» حفظی.'),
]
L['gold']=['have / has / had.','a قبل از صدای بی‌صدا، an قبل از صدای صدادار، the برای مشخص.','جمع: s, es, ies, ves + بی‌قاعده‌ها.']
L['ex']=[
('جای خالی: He ___ two sisters.','has.','—'),
('جای خالی: ___ egg, ___ book.','an egg, a book.','—'),
('جای خالی: ___ hour.','an (h ساکت: آوِر).','—'),
('جای خالی: ___ university.','a (صدای «یو»).','—'),
('جمع کن: box, baby, knife.','boxes, babies, knives.','—'),
('جمع کن: child, man, person.','children, men, people.','childs غلط است.'),
('منفی کن: She has a bike.','She doesn\'t have a bike.','She doesn\'t has غلط است.'),
('سؤالی کن: They have a car.','Do they have a car?','—'),
('کدام غیرقابل‌شمارش است: apple, water, pen؟','water.','waters نمی‌گوییم (در معنای عادی).'),
('I saw a cat. ___ cat was white.','The (همان گربهٔ گفته‌شده).','—'),
]
L['mini']=('کدام درست است؟',['a apple','an book','an orange','a hour'],2,'orange با صدای صدادار شروع می‌شود ⟸ an orange؛ apple و hour هم an می‌گیرند و book با a.')
L['keys']=['have/has.','a/an/the.','جمع‌ها.','قابل‌شمارش و غیرقابل‌شمارش.']
L['traps']=['a یا an را «صدا» تعیین می‌کند، نه حرف.']
L['gloss']=[('article','حرف تعریف'),('countable','قابل‌شمارش'),('uncountable','غیرقابل‌شمارش')]
lessons.append(L)

# ───────── ۶. حال ساده ─────────
L=basee(6,'simple-present','زمان حال ساده (Simple Present): کارهای همیشگی، do/does، منفی و سؤالی',
 'برای عادت‌ها و حقیقت‌ها؛ s سوم شخص، don\'t/doesn\'t، Do/Does و قیدهای تکرار (always, usually, never).',
 'فراموش کردن s برای he/she/it و آوردن s بعد از does پرتکرارترین خطاهاست.')
L['steps']=[
box('پایه از صفر انگلیسی ۳ تا ۵.',[('سوم شخص مفرد','یعنی he, she, it یا یک اسم تکی مثل Ali.'),('مصدر/شکل ساده (base form)','یعنی شکل اصلی فعل بدون هیچ تغییر؛ مثال: play, go.'),('فعل کمکی (helping verb)','یعنی فعلی که برای منفی یا سؤالی کردن به فعل اصلی کمک می‌کند؛ مثال: do, does.')]),
dict(t='ساخت و کاربرد',b='''کاربرد: ۱) عادت و کار تکراری: I get up at 6 every day. ۲) حقیقت همیشگی: Water boils at 100°C.
ساخت: فاعل + شکل ساده فعل ⟸ I / you / we / they play.
⚠️ he / she / it ⟸ فعل + s ⟸ He plays. She reads. It works.
قواعد s: go ⟸ goes، watch ⟸ watches، study ⟸ studies، have ⟸ has.''',d='I/you/we/they + play | he/she/it + plays',m='«او» که آمد، s هم می‌آید.'),
dict(t='منفی و سؤالی با do / does',b='''➖ منفی: don't (I, you, we, they) / doesn't (he, she, it) + شکل ساده
I don't like tea. / She doesn't like tea. (نه doesn't likes!)
❓ سؤالی: Do / Does + فاعل + شکل ساده؟
Do you speak English? — Yes, I do. / No, I don't.
Does he play football? — Yes, he does. / No, he doesn't.
سؤال با کلمهٔ پرسشی: Where do you live? (کجا زندگی می‌کنی؟) / What does she want?''',d='don\'t/doesn\'t + base | Do/Does + S + base ?',m='s یا روی فعل است یا روی does، هرگز هر دو.'),
dict(t='قیدهای تکرار و کلمه‌های زمان',b='''always (همیشه) ۱۰۰٪ ⟸ usually (معمولاً) ⟸ often (اغلب) ⟸ sometimes (گاهی) ⟸ never (هرگز) ۰٪
جای آن‌ها: قبل از فعل اصلی، بعد از be ⟸ I usually walk to school. / He is always late.
نشانه‌های زمان: every day, every week, on Mondays, in the morning.''',d='always ⟸ usually ⟸ often ⟸ sometimes ⟸ never',m=''),
]
L['gold']=['he/she/it ⟸ فعل + s.','منفی: don\'t/doesn\'t + شکل ساده.','سؤال: Do/Does + فاعل + شکل ساده.']
L['ex']=[
('جای خالی: She ___ (watch) TV every night.','watches.','—'),
('جای خالی: They ___ (live) in Tabriz.','live.','—'),
('منفی کن: He drinks coffee.','He doesn\'t drink coffee.','doesn\'t drinks غلط است.'),
('سؤالی کن: You like pizza.','Do you like pizza?','—'),
('جواب کوتاه: Does Ali study English? (بله)','Yes, he does.','—'),
('جای قید: I / always / breakfast / eat.','I always eat breakfast.','—'),
('He is late / never ⟸ بنویس.','He is never late. (بعد از be)','—'),
('جای خالی: My father ___ (go) to work by bus.','goes.','—'),
('بپرس کجا زندگی می‌کند (او – مرد).','Where does he live?','Where he lives? غلط است.'),
('جای خالی: The sun ___ (rise) in the east.','rises (حقیقت همیشگی).','—'),
]
L['mini']=('کدام درست است؟',['She don\'t like milk.','She doesn\'t likes milk.','She doesn\'t like milk.','She not like milk.'],2,'برای she از doesn\'t + شکل سادهٔ فعل (like) استفاده می‌کنیم.')
L['keys']=['کاربرد حال ساده.','s سوم شخص.','do/does.','قیدهای تکرار.']
L['traps']=['بعد از does فعل s نمی‌گیرد.']
L['gloss']=[('simple present','حال ساده'),('base form','شکل ساده'),('helping verb','فعل کمکی')]
lessons.append(L)
figures.append(dict(id='en0-p6-fig1',lesson=L['id'],after=3,title='قیدهای تکرار',caption='از همیشه تا هرگز',source='پایه — تألیفی',svg=chain(['always ۱۰۰٪ (همیشه)','usually (معمولاً)','often (اغلب)','sometimes (گاهی)','never ۰٪ (هرگز)'])))

# ───────── ۷. گذشتهٔ ساده ─────────
L=basee(7,'simple-past','زمان گذشتهٔ ساده (Simple Past): ed، فعل‌های بی‌قاعده، did',
 'کار تمام‌شده در گذشته؛ فعل‌های باقاعده (ed) و ۲۰ فعل بی‌قاعدهٔ پرکاربرد؛ منفی و سؤالی با did.',
 'بعد از did فعل به شکل ساده برمی‌گردد (did go، نه did went).')
L['steps']=[
box('پایه از صفر انگلیسی ۶ (حال ساده، فعل کمکی).',[('باقاعده (regular)','یعنی گذشته‌اش با ed ساخته می‌شود؛ مثال: play ⟸ played.'),('بی‌قاعده (irregular)','یعنی گذشته‌اش شکل جدا دارد و حفظی است؛ مثال: go ⟸ went.')]),
dict(t='ساخت و ed',b='''کاربرد: کاری که در گذشته شروع شد و تمام شد: I played football yesterday.
برای همهٔ فاعل‌ها یک شکل: I / he / they played.
قواعد ed: work ⟸ worked، live ⟸ lived (فقط d)، study ⟸ studied (y ⟸ ied)، stop ⟸ stopped (حرف آخر دو تا).
تلفظ ed: «ت» (worked)، «د» (played)، «اید» بعد از t/d (wanted، needed).
نشانه‌ها: yesterday, last week, ago (two days ago), in 2020.''',d='فعل + ed ⟸ گذشته (برای همه یکی)',m=''),
dict(t='۲۰ فعل بی‌قاعدهٔ پرکاربرد',b='''go ⟸ went (رفت) | come ⟸ came (آمد) | see ⟸ saw (دید) | eat ⟸ ate (خورد)
have ⟸ had | do ⟸ did | make ⟸ made (ساخت) | take ⟸ took (برد/گرفت)
get ⟸ got | give ⟸ gave | write ⟸ wrote | read ⟸ read («رِد») 
buy ⟸ bought | think ⟸ thought | find ⟸ found | say ⟸ said
tell ⟸ told | know ⟸ knew | run ⟸ ran | drink ⟸ drank''',d='go-went | see-saw | eat-ate | buy-bought | write-wrote',m='هر روز ۵ تا را بلند بخوان.'),
dict(t='منفی و سؤالی با did',b='''➖ منفی: didn't + شکل ساده (برای همه) ⟸ I didn't go. / She didn't eat lunch.
❓ سؤالی: Did + فاعل + شکل ساده؟ ⟸ Did you see the film? — Yes, I did. / No, I didn't.
با کلمهٔ پرسشی: What did you buy? / Where did they go?
⚠️ گذشتهٔ to be با did ساخته نمی‌شود: Was he there? (نه Did he was).''',d='didn\'t + base | Did + S + base ?',m='did که آمد، فعل «ساده» می‌شود.'),
]
L['gold']=['گذشته: فعل + ed یا شکل بی‌قاعده.','منفی: didn\'t + شکل ساده.','سؤال: Did + فاعل + شکل ساده.']
L['ex']=[
('گذشته کن: I play tennis.','I played tennis.','—'),
('گذشتهٔ study و stop؟','studied، stopped.','—'),
('جای خالی: We ___ (go) to Shiraz last year.','went.','goed نداریم.'),
('منفی کن: He bought a car.','He didn\'t buy a car.','didn\'t bought غلط است.'),
('سؤالی کن: They saw the movie.','Did they see the movie?','—'),
('جواب کوتاه: Did you eat breakfast? (نه)','No, I didn\'t.','—'),
('بپرس دیروز چه نوشتی.','What did you write yesterday?','—'),
('جای خالی: She ___ (be) sick last week.','was.','did be نداریم.'),
('تلفظ ed در wanted؟','«اید»: وانتید.','—'),
('گذشتهٔ think و tell؟','thought، told.','—'),
]
L['mini']=('کدام درست است؟',['Did you went home?','Did you go home?','Do you went home?','You did went home?'],1,'سؤال گذشته: Did + فاعل + شکل سادهٔ فعل (go).')
L['keys']=['ed.','بی‌قاعده‌ها.','did.']
L['traps']=['بعد از did و didn\'t فعل ساده.']
L['gloss']=[('simple past','گذشتهٔ ساده'),('regular','باقاعده'),('irregular','بی‌قاعده')]
lessons.append(L)

# ───────── ۸. سؤال و منفی؛ کلمه‌های پرسشی ─────────
L=basee(8,'questions','ساختن سؤال و جواب: کلمه‌های پرسشی (wh-) و جواب کوتاه',
 'what, where, when, who, why, how و how many/much؛ ترتیب سؤال با be و با do/does/did؛ یک جدول برای همه.',
 'ترتیب کلمه‌ها در سؤال انگلیسی با جملهٔ خبری فرق دارد؛ فارسی فقط لحن را عوض می‌کند.')
L['steps']=[
box('پایه از صفر انگلیسی ۴، ۶ و ۷.',[('جملهٔ خبری','یعنی جمله‌ای که خبر می‌دهد: You are a student.'),('جملهٔ پرسشی','یعنی سؤال: Are you a student?'),('کلمهٔ پرسشی','یعنی کلمه‌ای که با آن سؤال باز می‌پرسیم: where (کجا).')]),
dict(t='کلمه‌های پرسشی',b='''what = چه/چی ⟸ What is your name?
where = کجا ⟸ Where do you live?
when = کی (چه زمانی) ⟸ When did you come?
who = چه کسی ⟸ Who is that man?
why = چرا ⟸ Why are you sad? — Because ... (چون ...)
how = چطور ⟸ How are you? / How do you go to school?
how many = چند تا (قابل‌شمارش) ⟸ How many books do you have?
how much = چقدر (غیرقابل‌شمارش/قیمت) ⟸ How much water? / How much is it?
how old = چند سال ⟸ How old are you? — I'm 17.
which = کدام ⟸ Which color do you like?''',d='what چه | where کجا | when کی | who چه کسی | why چرا | how چطور',m=''),
dict(t='فرمول همه‌کارهٔ سؤال',b='''کلمهٔ پرسشی + فعل کمکی (am/is/are/was/were یا do/does/did یا will/can) + فاعل + بقیه؟
• Where + are + you + from? (اهل کجایی؟)
• What + does + she + do? (شغلش چیست؟)
• When + did + they + arrive?
• What + can + you + see?
سؤال بله/خیر: همان فرمول بدون کلمهٔ پرسشی ⟸ Can you swim? — Yes, I can.
جواب کوتاه: Yes/No + فاعل + همان فعل کمکی ⟸ Is it cold? — Yes, it is.''',d='Wh + فعل کمکی + فاعل + ... ?',m='«و-ک-ف»: واژهٔ پرسشی، کمکی، فاعل.'),
]
L['gold']=['Wh + فعل کمکی + فاعل + بقیه؟','how many (شمارش‌پذیر) / how much (ناشمارش‌پذیر).','جواب کوتاه با همان فعل کمکی.']
L['ex']=[
('سؤال بساز: او کجا کار می‌کند؟ (مرد)','Where does he work?','—'),
('سؤال بساز: چند تا برادر داری؟','How many brothers do you have?','—'),
('سؤال بساز: این چقدر است (قیمت)؟','How much is this?','—'),
('جای خالی: ___ is your teacher? — Mr. Karimi.','Who.','—'),
('جای خالی: ___ did you go to bed? — At 10.','When (یا What time).','—'),
('جای خالی: ___ are you late? — Because the bus was late.','Why.','—'),
('جواب کوتاه: Can she drive? (بله)','Yes, she can.','—'),
('اشتباه را پیدا کن: Where you live?','Where do you live? (فعل کمکی جا افتاده)','—'),
('سؤال بساز: چند سالته؟','How old are you?','How many years غلط است.'),
]
L['mini']=('کدام سؤال درست است؟',['What you want?','What do you want?','What want you?','What does you want?'],1,'Wh + do + فاعل (you) + فعل ساده.')
L['keys']=['کلمه‌های پرسشی.','فرمول سؤال.','جواب کوتاه.']
L['traps']=['How many + جمع؛ How much + ناشمارش یا قیمت.']
L['gloss']=[('question word','کلمهٔ پرسشی'),('short answer','جواب کوتاه')]
lessons.append(L)
figures.append(dict(id='en0-p8-fig1',lesson=L['id'],after=2,title='فرمول سؤال',caption='',source='پایه — تألیفی',svg=chain(['کلمهٔ پرسشی (Where / What / ...)','فعل کمکی (do / does / did / is / can ...)','فاعل (you / he / they)','بقیهٔ جمله + ؟'])))

# ───────── ۹. واژگان پایه ─────────
L=basee(9,'basic-vocab','واژگان پایه: عدد، رنگ، روز و ماه، خانواده، بدن، فعل‌های روزمره، جمله‌های کلاس',
 'حدود ۱۵۰ کلمهٔ پایه که Vision 1 فرض می‌کند بلدی؛ دسته‌بندی‌شده با معنی.',
 'Vision 1 با متن‌های واقعی شروع می‌شود؛ اگر این کلمه‌های پایه را ندانی، هر جمله پر از کلمهٔ ناآشناست.')
L['steps']=[
box('پایه از صفر انگلیسی ۱ و ۲ (برای خواندن کلمه‌ها).',[('واژگان (vocabulary)','یعنی مجموعهٔ کلمه‌هایی که بلدی.')]),
dict(t='عدد و رنگ',b='''۱ one، ۲ two، ۳ three، ۴ four، ۵ five، ۶ six، ۷ seven، ۸ eight، ۹ nine، ۱۰ ten
۱۱ eleven، ۱۲ twelve، ۱۳ thirteen، ۱۵ fifteen، ۲۰ twenty، ۳۰ thirty، ۱۰۰ a hundred، ۱۰۰۰ a thousand
ترتیبی: first (اول)، second (دوم)، third (سوم)، fourth (چهارم)، fifth (پنجم)
رنگ‌ها: red قرمز، blue آبی، green سبز، yellow زرد، black سیاه، white سفید، brown قهوه‌ای، orange نارنجی، pink صورتی، gray خاکستری''',d='',m='thirteen (۱۳) با thirty (۳۰) فرق دارد: «تین» = ۱۳ تا ۱۹.'),
dict(t='روز، ماه، فصل، زمان',b='''روزها (همیشه با حرف بزرگ): Saturday شنبه، Sunday یکشنبه، Monday دوشنبه، Tuesday سه‌شنبه، Wednesday چهارشنبه، Thursday پنجشنبه، Friday جمعه
ماه‌ها: January، February، March، April، May، June، July، August، September، October، November، December
فصل‌ها: spring بهار، summer تابستان، fall/autumn پاییز، winter زمستان
زمان: today امروز، yesterday دیروز، tomorrow فردا، morning صبح، afternoon بعدازظهر، evening عصر، night شب، week هفته، month ماه، year سال''',d='',m=''),
dict(t='خانواده، بدن، خانه و مدرسه',b='''خانواده: father پدر، mother مادر، parents والدین، brother برادر، sister خواهر، son پسر (فرزند)، daughter دختر (فرزند)، grandfather پدربزرگ، grandmother مادربزرگ، uncle عمو/دایی، aunt عمه/خاله، cousin دخترعمو/پسرخاله و...
بدن: head سر، face صورت، eye چشم، ear گوش، nose بینی، mouth دهان، hand دست، arm بازو، leg پا، foot پا (کف پا)، heart قلب
خانه: house خانه، room اتاق، kitchen آشپزخانه، door در، window پنجره، table میز، chair صندلی، bed تخت
مدرسه: school مدرسه، class کلاس، teacher معلم، student دانش‌آموز، book کتاب، notebook دفتر، pen خودکار، pencil مداد، lesson درس''',d='',m=''),
dict(t='۳۰ فعل روزمره و جمله‌های کلاس',b='''be بودن، have داشتن، do انجام دادن، go رفتن، come آمدن، see دیدن، look نگاه کردن، hear شنیدن، listen گوش دادن، say گفتن، speak صحبت کردن، tell گفتن (به کسی)، ask پرسیدن، answer جواب دادن، read خواندن، write نوشتن، eat خوردن، drink نوشیدن، sleep خوابیدن، get up بیدار شدن، work کار کردن، study درس خواندن، play بازی کردن، like دوست داشتن، want خواستن، need نیاز داشتن، know دانستن، think فکر کردن، help کمک کردن، live زندگی کردن
جمله‌های کلاس: Hello / Hi (سلام)، Good morning (صبح بخیر)، Goodbye (خداحافظ)، Thank you (ممنون)، Please (لطفاً)، Sorry (ببخشید)، Excuse me (ببخشید، برای جلب توجه)، I don't understand (نمی‌فهمم)، Can you repeat, please? (لطفاً تکرار کنید)، What does ... mean? (... یعنی چه؟)، How do you spell it? (چطور هجی می‌شود؟)''',d='',m='هر روز ۱۰ کلمه + یک جمله با هر کدام.'),
]
L['gold']=['اعداد ۱ تا ۱۰۰ و ترتیبی‌ها.','روزها و ماه‌ها با حرف بزرگ.','۳۰ فعل روزمره.']
L['ex']=[
('۱۴ و ۴۰ را بنویس.','fourteen، forty.','fourty غلط است.'),
('«سومین» به انگلیسی؟','third.','—'),
('روزهای آخر هفتهٔ ایران (پنجشنبه و جمعه)؟','Thursday، Friday.','حرف بزرگ.'),
('«پدربزرگ» و «مادربزرگ»؟','grandfather، grandmother.','—'),
('جمله بساز: من هر روز صبح ساعت ۷ بیدار می‌شوم.','I get up at seven every morning.','—'),
('«نمی‌فهمم» در کلاس چه می‌گویی؟','I don\'t understand.','—'),
('معنی kitchen و window؟','آشپزخانه، پنجره.','—'),
('فرق say و tell؟','say = گفتن (چیزی)؛ tell = گفتن به کسی: tell me.','—'),
('رنگ آسمان و چمن به انگلیسی؟','blue، green.','—'),
('فصل پاییز به دو شکل؟','fall (آمریکایی)، autumn (بریتانیایی).','—'),
]
L['mini']=('کدام عدد «سیزده» است؟',['thirty','thirteen','three','third'],1,'thirteen = ۱۳؛ thirty = ۳۰، three = ۳، third = سوم.')
L['keys']=['عدد و رنگ.','زمان.','خانواده، بدن، خانه، مدرسه.','فعل‌های روزمره.']
L['traps']=['-teen (۱۳–۱۹) و -ty (۲۰، ۳۰...) را قاطی نکن.']
L['gloss']=[('vocabulary','واژگان')]
lessons.append(L)
