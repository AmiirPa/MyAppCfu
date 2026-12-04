import re
exec(open('key.py').read())
fa=str.maketrans('۰۱۲۳۴۵۶۷۸۹','0123456789'); fo=str.maketrans('0123456789','۰۱۲۳۴۵۶۷۸۹')
F='/workspace/work/v7-exam/app/src/main/java/com/example/data/curriculum/KonkoorReal1404Tir1406.kt'
s=open(F).read()
SOL={10:"از تساوی a−d تقسیم بر a برابر d−c تقسیم بر c باید a و c ناصفر باشند. گام‌های ۱ تا ۴ درست‌اند و به ۲ac = (a+c)d می‌رسیم. اگر a+c صفر بود، c = −a و سمت چپ −۲a² می‌شد که با a ناصفر صفر نیست، پس تناقض است؛ یعنی a+c حتماً ناصفر است و تقسیم در گام پنجم مجاز است. پس استدلال ایرادی ندارد (گزینهٔ ۴)."}
out=[];changed=[]
for m in re.finditer(r'QuizQuestionItem\(.*?\n                \)',s,re.S):
    b=m.group(0)
    t=re.search(r'difficultyTag = "([^"]*)"',b).group(1)
    n=int(re.findall(r'سؤال\s*([0-9۰-۹]+)',t)[-1].translate(fa))
    a=int(re.search(r'correctOptionIndex = (\d)',b).group(1))+1
    if KEY[n]!=a:
        k=KEY[n]; kf=str(k).translate(fo); nf=str(n).translate(fo)
        b2=re.sub(r'correctOptionIndex = \d',f'correctOptionIndex = {k-1}',b)
        expl=SOL.get(n,"پاسخ تشریحی غیررسمی که این سؤال پیش‌تر از آن گرفته شده بود گزینهٔ دیگری را درست می‌دانست؛ ملاک نمره در کنکور کلید رسمی سنجش است و پاسخ این بانک با آن یکی شد. درس پیوندشده را برای دلیل مرور کن.")
        sol=f"پاسخ: گزینهٔ {kf} (کلید اولیهٔ رسمی سازمان سنجش، تیر ۱۴۰۴ — https://dl.aligebra.com/PACKAGES/31/565/3.pdf).\\n{expl}\\nمنبع: دفترچهٔ رسمی کنکور سراسری انسانی تیر ۱۴۰۴، سؤال {nf}"
        b2=re.sub(r'zeroLevelSolution = "(?:[^"\\]|\\.)*"','zeroLevelSolution = "'+sol.replace('\\','\\\\')+'"',b2)
        b2=re.sub(r'shortcutTechnique = "(?:[^"\\]|\\.)*"',f'shortcutTechnique = "کلید رسمی: گزینهٔ {kf}"',b2)
        s=s.replace(b,b2); changed.append(n)
s=s.replace(" * مطابق است). در دو سؤال,"," * مطابق است). در دو سؤال,")
s=s.replace(" * ده سؤال به‌علت ایراد"," * بازبینی ۲۰۲۶-۱۲-۰۱: همهٔ ۱۵۰ پاسخ با تصویر کلید اولیهٔ رسمی سنجش\n * (https://dl.aligebra.com/PACKAGES/31/565/3.pdf) مقابله شد؛ ۱۲ پاسخ که از پاسخنامهٔ تشریحی\n * غیررسمی آمده و با کلید رسمی نمی‌خواند اصلاح شد: "+"، ".join(str(x).translate(fo) for x in changed)+".\n * ده سؤال جاافتادهٔ زیر هم در exam_real_1404_tir_fill از تصویر دفترچهٔ رسمی با کلید رسمی وارد شدند.\n *\n * ده سؤال به‌علت ایراد",1)
open(F,'w').write(s); print(changed)
