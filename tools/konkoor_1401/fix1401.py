"""کنکور سراسری انسانی تیر ۱۴۰۱: مقابلهٔ پاسخ‌های موجود با کلید اولیهٔ رسمی سنجش.

کلید: key1401.json = «مشاهده کلید اولیه سؤالات آزمون سراسری ۱۴۰۱»، علوم انسانی، دفترچه‌های 311A/321A/322A
(چاپ صفحهٔ https://result2.sanjesh.org/Keys/Sarasari1401/NOET/Questionskey.aspx، ۶ تیر ۱۴۰۱). شمارهٔ سؤال‌ها
شمارهٔ دفترچهٔ اختصاصی است (۱۰۱ به بعد). ۱۲۲ و ۱۳۰ در کلید «حذف» شده‌اند.
اجرا یک بار: python3 tools/konkoor_1401/fix1401.py
"""
import json, os, re
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
F = os.path.join(ROOT, 'app/src/main/java/com/example/data/curriculum/KonkoorRealQuestions1406.kt')
URL = 'https://result2.sanjesh.org/Keys/Sarasari1401/NOET/Questionskey.aspx'

FIX = {
 'q_real_1401_math_04': dict(ans=2,
   stem=('یک جامعه ۲ برابر شود', 'یک جامعه ۴ برابر شود'),
   sol='پاسخ: گزینهٔ ۲ (کلید اولیهٔ رسمی سنجش — ' + URL + ').\nصورت دفترچه: درآمد افراد «۴ برابر» می‌شود (در نسخهٔ پیشین اپ به‌اشتباه «۲ برابر» آمده بود). خط فقر با میانگین = نصف میانگین و خط فقر با میانه = نصف میانه؛ اگر همهٔ درآمدها ۴ برابر شوند، میانگین و میانه هر دو ۴ برابر می‌شوند، پس a و b هر دو ۴ برابر می‌شوند.\nمنبع: دفترچه کنکور سراسری انسانی ۱۴۰۱ (321A)، سؤال ۱۱۲ — کلید اولیهٔ رسمی سازمان سنجش',
   short='ضرب همهٔ داده‌ها در k، میانگین و میانه را هم در k ضرب می‌کند.'),
 'q_real_1401_fonoon_26': dict(ans=3, stem=None,
   sol='پاسخ: گزینهٔ ۳ (کلید اولیهٔ رسمی سنجش — ' + URL + ').\nمفهوم مشترک «ب» و «د»: عاشق با وجود ملامت و سختی، از کوی معشوق نمی‌رود («من از این‌جا به ملامت نروم» / «نیستم باد که از کوی تو برخیزم زود»). بیت «الف» خشنودی به هر رفتار معشوق است و «ج» لازم بودن تحمل رنج (خار) برای رسیدن به گل.\nمنبع: دفترچه کنکور سراسری انسانی ۱۴۰۱، سؤال ۱۶۵ — کلید اولیهٔ رسمی سازمان سنجش',
   short='ب و د: از کوی معشوق نرفتن با وجود ملامت.'),
 'q_real_1401_economics_09': dict(ans=None, stem=None,
   sol_prefix='توجه: این سؤال در کلید اولیهٔ رسمی سنجش «حذف» شده است (' + URL + ')؛ پاسخ زیر حلِ محاسباتی است و رسمی نیست (تأیید نشده).\n',
   short=None),
}

def k(x):
    return x.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n')

s = open(F).read()
for qid, d in FIX.items():
    i = s.index(f'id = "{qid}"'); j = s.index('shortcutTechnique', i); j = s.index('\n', j)
    b = s[i:j]
    if d.get('stem'):
        assert d['stem'][0] in b; b = b.replace(d['stem'][0], d['stem'][1])
    if d['ans']:
        b = re.sub(r'correctOptionIndex = \d', f'correctOptionIndex = {d["ans"] - 1}', b)
        b = re.sub(r'zeroLevelSolution = "(?:[^"\\]|\\.)*"', lambda _: f'zeroLevelSolution = "{k(d["sol"])}"', b)
        b = re.sub(r'shortcutTechnique = "(?:[^"\\]|\\.)*"', lambda _: f'shortcutTechnique = "{k(d["short"])}"', b)
    else:
        b = b.replace('zeroLevelSolution = "', 'zeroLevelSolution = "' + k(d['sol_prefix']), 1)
    s = s[:i] + b + s[j:]
open(F, 'w').write(s)
print('ok')
