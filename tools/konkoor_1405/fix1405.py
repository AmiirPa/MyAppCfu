"""کنکور سراسری انسانی مرداد ۱۴۰۵: هم‌سان‌سازی پاسخ‌ها با کلید اولیهٔ رسمی سنجش و افزودن سؤال ۹ و ۱۹ ریاضی.

کلید: key1405.json (کنار همین فایل) = کلید اولیهٔ رسمی سازمان سنجش «کلید آزمون اختصاصی سراسری و پذیرش
دانشجو-معلم سال ۱۴۰۵، علوم انسانی، دفترچه‌های 321A/322A/603A» (فایل KeyEnsani-Teach.pdf). اصل فایل روی
www8.sanjesh.org از بیرون ایران مسدود است (403)؛ نسخهٔ موجود رونوشت همان PDF است با اثر انگشت فایل‌های کلید سنجش
(عنوان «192.168.110.2_81_output»، نویسنده Makbari، Nitro Pro — همان مشخصات کلید رسمی تیر ۱۴۰۴) و با جدول «کلید
سنجش (رسمی)» konkurplus.com در هر ۱۶۰ سؤال یکی است.
داده: data1405.py. اجرا: python3 tools/konkoor_1405/fix1405.py (idempotent نیست؛ یک بار).
"""
import json, os, re

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
F = os.path.join(ROOT, 'app/src/main/java/com/example/data/curriculum/KonkoorReal1405Sessions1406.kt')
MP = os.path.join(ROOT, 'app/src/main/java/com/example/data/curriculum/KonkoorQuestionLessonMap1406.kt')
FA = str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹')
TR = str.maketrans('۰۱۲۳۴۵۶۷۸۹', '0123456789')
KEYURL = 'https://www8.sanjesh.org/download/1405/sar/keys/KeyEnsani-Teach.pdf'


def k(x):
    return x.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n')


def fa(n):
    return str(n).translate(FA)


def blocks(s):
    out = {}
    for m in re.finditer(r'QuizQuestionItem\((?:(?!QuizQuestionItem\().)*?shortcutTechnique = "(?:[^"\\]|\\.)*"\s*\)', s, re.S):
        t = re.search(r'سؤال ([۰-۹]+)"', m.group(0))
        if t:
            out[int(t.group(1).translate(TR))] = m
    return out


def sol_text(n, a, body):
    return (f'پاسخ: گزینهٔ {fa(a)} (کلید اولیهٔ رسمی سازمان سنجش — {KEYURL}).\n{body}\n'
            f'منبع: دفترچه کنکور سراسری انسانی ۱۴۰۵، سؤال {fa(n)} — کلید اولیهٔ رسمی سازمان سنجش')


def main():
    ns = {}
    exec(open(os.path.join(HERE, 'data1405.py')).read(), ns)
    SOL, SHORT, QTEXT, NEW = ns['SOL'], ns['SHORT'], ns['QTEXT'], ns['NEW']
    KEY = {int(a): b for a, b in json.load(open(os.path.join(HERE, 'key1405.json'))).items()}
    s = open(F).read()
    B = blocks(s)
    # ۱) پاسخ‌های ناسازگار با کلید رسمی
    bad = sorted(n for n, m in B.items() if int(re.search(r'correctOptionIndex = (\d)', m.group(0)).group(1)) + 1 != KEY[n])
    assert bad == sorted(SOL), (bad, sorted(SOL))
    for n in sorted(SOL, key=lambda x: B[x].start(), reverse=True):
        m = B[n]
        b = m.group(0)
        a = KEY[n]
        b = re.sub(r'correctOptionIndex = \d', f'correctOptionIndex = {a - 1}', b)
        b = re.sub(r'zeroLevelSolution = "(?:[^"\\]|\\.)*"', lambda _: f'zeroLevelSolution = "{k(sol_text(n, a, SOL[n]))}"', b, count=1)
        b = re.sub(r'shortcutTechnique = "(?:[^"\\]|\\.)*"', lambda _: f'shortcutTechnique = "{k(SHORT[n])}"', b, count=1)
        if n in QTEXT:
            b = re.sub(r'questionText = "(?:[^"\\]|\\.)*"', lambda _: f'questionText = "{k(QTEXT[n])}"', b, count=1)
        s = s[:m.start()] + b + s[m.end():]
    # ۲) سؤال‌های جاافتاده
    B = blocks(s)
    for n in sorted(NEW, key=lambda x: B[x + 1].start(), reverse=True):
        d = NEW[n]
        assert n not in B
        a = KEY[n]
        opts = ',\n                        '.join('"' + k(o) + '"' for o in d['o'])
        item = (f'''QuizQuestionItem(
                    id = "{d['id']}",
                    subjectId = "math",
                    difficultyTag = "کنکور سراسری انسانی ۱۴۰۵ — ریاضی و آمار، سؤال {fa(n)}",
                    questionText = "{k(d['q'])}",
                    options = listOf(
                        {opts}
                    ),
                    correctOptionIndex = {a - 1},
                    zeroLevelSolution = "{k(sol_text(n, a, d['sol']))}",
                    shortcutTechnique = "{k(d['short'])}"
                ),
                ''')
        nxt = B[n + 1]
        s = s[:nxt.start()] + item + s[nxt.start():]
    # ۳) توضیح سرفایل
    old_hdr = s[s.index('/**'):s.index('*/') + 2]
    new_hdr = '''/**
 * بانک سؤال‌های واقعی کنکور سراسری انسانی ۱۴۰۵ — دفترچه‌های رسمی سازمان سنجش
 * (آزمون سراسری ۱۴۰۵ فقط در یک نوبت برگزار شد: پنجشنبه و جمعه ۲۹ و ۳۰ مرداد ۱۴۰۵؛
 * دفترچه اول 321A و دفترچه دوم 322A، در مجموع ۱۶۰ سؤال — هر ۱۶۰ سؤال موجود است)
 *
 * هر سؤال: صورت و هر ۴ گزینه از دفترچهٔ رسمی (سؤال ۹ ریاضی: گزینه‌ها نمودارند و با توصیف متنی آمده‌اند)،
 * گزینهٔ درست برابر کلید اولیهٔ رسمی سازمان سنجش (KeyEnsani-Teach.pdf، ۱ شهریور ۱۴۰۵)، و حل کوتاه با «منبع:».
 * دربارهٔ کلید: فایل اصلی روی www8.sanjesh.org از بیرون ایران مسدود است (403)؛ رونوشت همان PDF
 * (tools/konkoor_1405/key1405.json) اثر انگشت فایل‌های کلید سنجش را دارد (عنوان 192.168.110.2_81_output،
 * نویسنده Makbari، مانند کلید رسمی تیر ۱۴۰۴) و با جدول «کلید سنجش (رسمی)» konkurplus.com در هر ۱۶۰ سؤال یکی است.
 * v7 (آذر ۱۴۰۵): ۲۰ سؤال که پیش‌تر از جدول یک پاسخ‌نامهٔ تشریحی غیررسمی کلید گرفته بودند
 * (۲۳، ۲۸، ۳۴، ۴۵، ۴۶، ۴۸، ۵۹، ۸۶، ۱۰۱، ۱۰۶، ۱۱۳، ۱۱۹، ۱۲۶، ۱۳۱، ۱۳۶، ۱۴۲، ۱۴۳، ۱۴۹، ۱۵۰، ۱۵۱)
 * با کلید رسمی هم‌سان شد و حلشان از نو نوشته شد؛ بخش‌هایی از تحلیل که با کتاب سنجیده نشده «تأیید نشده» دارند.
 * سؤال ۱۹ ریاضی: صورت دفترچه درست است و پاسخ ۸/۹ (گزینهٔ ۲) از آن به دست می‌آید.
 * کلید نهایی سنجش (پس از اعتراض‌ها) هنوز بررسی نشده است.
 */'''
    s = s.replace(old_hdr, new_hdr, 1)
    open(F, 'w').write(s)
    # ۴) نگاشت درس
    mp = open(MP).read()
    for n in sorted(NEW):
        d = NEW[n]
        prev = f'q_real_1405_math_{d["after"]:02d}|'
        i = mp.index(prev)
        j = mp.index('\n', i) + 1
        mp = mp[:j] + d['map'] + '\n' + mp[j:]
    open(MP, 'w').write(mp)
    print('fixed', sorted(SOL), 'added', sorted(NEW))


if __name__ == '__main__':
    main()
