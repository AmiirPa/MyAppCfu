import re,sys
sys.path.insert(0,'/workspace/work/kq/o1404')
from zwfix import fix
exec(open('key.py').read()); ns={};exec(open('b2.py').read(),ns);Q=ns['Q']; exec(open('mapq2.py').read())
fa=str.maketrans('0123456789','۰۱۲۳۴۵۶۷۸۹')
def k(s): return s.replace('\\','\\\\').replace('"','\\"').replace('$','\\$').replace('\n','\\n')
SUB=[(81,100,'arabic','زبان عربی'),(101,113,'history','تاریخ'),(114,125,'geography','جغرافیا'),(126,131,'logic','منطق'),(132,145,'philosophy','فلسفه'),(146,160,'economics','اقتصاد')]
SRC="دفترچهٔ شمارهٔ ۲ کنکور سراسری انسانی تیر ۱۴۰۳ (نوبت دوم، کد ۳۲۲A) — https://dl.aligebra.com/PACKAGES/31/562/2.pdf"
KN="کلید رسمی سازمان سنجش — https://dl.aligebra.com/PACKAGES/31/562/3.pdf"
def subj(n):
    for a,b,s,f in SUB:
        if a<=n<=b: return s,f
def item(n):
    st,op=Q[n]; st=fix(st); op=[fix(o) for o in op]
    if 81<=n<=100: st=st.replace('ي','ی').replace('ك','ک'); op=[o.replace('ي','ی').replace('ك','ک') for o in op]
    s,f=subj(n); a=KEY[n]; nf=str(n).translate(fa); af=str(a).translate(fa)
    opts=",\n                        ".join('"'+k(o)+'"' for o in op)
    return f'''                QuizQuestionItem(
                    id = "q_real_1403_tir_{s}_{n:03d}",
                    subjectId = "{s}",
                    difficultyTag = "کنکور سراسری انسانی تیر ۱۴۰۳ — {f}، سؤال {nf}",
                    questionText = "{k(st)}",
                    options = listOf(
                        {opts}
                    ),
                    correctOptionIndex = {a-1},
                    zeroLevelSolution = "پاسخ: گزینهٔ {af} ({KN}).\\nملاک پاسخ در این بانک کلید رسمی سنجش است؛ پاسخ تشریحی رسمی منتشر نشده است. برای یادگیری، درس پیوندشده را مرور کن.\\nمنبع: {SRC}، سؤال {nf}",
                    shortcutTechnique = "کلید رسمی: گزینهٔ {af}"
                )'''
nums=sorted(Q)
paper=f'''        // تکمیل دفترچهٔ ۲ تیر ۱۴۰۳ — {len(nums)} سؤالی که پیش‌تر وارد نشده بود، از تصویر صفحه‌های PDF رسمی با کلید رسمی سنجش
        PastKonkoorExamPaper(
            id = "exam_real_1403_tir_b2_fill",
            year = 1403,
            title = "دفترچه کنکور سراسری انسانی — تیر ۱۴۰۳ (دفترچه ۲، تکمیل)",
            sessionTitle = "نوبت دوم تیر ۱۴۰۳",
            badge = "سراسری تیر ۱۴۰۳",
            bookletNumber = 2,
            startTime = "۰۹:۴۰ صبح",
            endTime = "۱۰:۵۵ صبح",
            isFarhangianSpecial = false,
            totalTimeMinutes = 75,
            description = "{len(nums)} سؤال باقی‌ماندهٔ دفترچهٔ ۲ (۳۲۲A) کنکور انسانی تیر ۱۴۰۳ که با این‌ها دفترچه کامل می‌شود؛ از تصویر صفحه‌های دفترچهٔ رسمی خوانده شده و پاسخ برابر کلید رسمی سنجش است.",
            subjectTimings = listOf(
                SubjectTimingInfo("دفترچهٔ ۲", 80, 75, 56, "۷۵ دقیقه برای ۸۰ سؤال")
            ),
            questions = listOf(
{(","+chr(10)).join(item(n) for n in nums)}
            )
        )'''
F='/workspace/work/v7-exam/app/src/main/java/com/example/data/curriculum/KonkoorReal1403Logic1406.kt'
s=open(F).read(); assert 'exam_real_1403_tir_b2_fill' not in s
i=s.rindex('\n    )\n}'); s=s[:i]+',\n'+paper+s[i:]
s=s.replace(" * دفترچه دوم تیر ۱۴۰۳ (۸۰ سؤال)"," * دفترچهٔ دوم تیر ۱۴۰۳ اکنون کامل است: سؤال‌های جاافتادهٔ زیر در exam_real_1403_tir_b2_fill از تصویر صفحه‌های\n * https://dl.aligebra.com/PACKAGES/31/562/2.pdf آمده‌اند و ملاک پاسخ کلید رسمی سنجش است (یادداشت قدیمی زیر تاریخی است).\n *\n * دفترچه دوم تیر ۱۴۰۳ (۸۰ سؤال)",1)
open(F,'w').write(s)
M='/workspace/work/v7-exam/app/src/main/java/com/example/data/curriculum/KonkoorQuestionLessonMap1406.kt'
m=open(M).read()
rows=[f"q_real_1403_tir_{subj(n)[0]}_{n:03d}|{l}|{b}|{num}|{c}" for n,(l,b,num,c) in sorted(M2.items())]
i=m.index('"""\n    )\n')+3; m=m[:i]+',\n        """\n'+'\n'.join(rows)+'\n"""'+m[i:]; open(M,'w').write(m)
C='/workspace/work/v7-exam/app/src/main/java/com/example/data/exam/ExamCatalog1406.kt'
c=open(C).read(); c=c.replace('"exam_real_1403_tir_b2", "exam_real_1403_tir_b2_rest")','"exam_real_1403_tir_b2", "exam_real_1403_tir_b2_rest", "exam_real_1403_tir_b2_fill")'); open(C,'w').write(c)
# q134 official key = 3
G='/workspace/work/v7-exam/app/src/main/java/com/example/data/curriculum/KonkoorRealQuestions1406.kt'
g=open(G).read()
i=g.index('id = "q_real_1403_philosophy_07"'); j=g.index('correctOptionIndex = 0',i)
assert j-i<900
g=g[:j]+'correctOptionIndex = 2'+g[j+len('correctOptionIndex = 0'):]
z=g.index('zeroLevelSolution = "',j); ze=g.index('",\n',z)
g=g[:z]+'zeroLevelSolution = "پاسخ: گزینهٔ ۳ (کلید رسمی سازمان سنجش، https://dl.aligebra.com/PACKAGES/31/562/3.pdf). سقراط در دفاعیه نشان داد ملتوس دربارهٔ تربیت جوانان ادعایی می‌کند که خودش درباره‌اش آگاهی ندارد (درس ۲ فلسفه یازدهم). پاسخ قبلی این بانک (گزینهٔ ۱) با کلید رسمی نمی‌خواند و اصلاح شد.\\nمنبع: دفترچهٔ ۲ کنکور انسانی تیر ۱۴۰۳، سؤال ۱۳۴'+g[ze:]
s2=g.index('shortcutTechnique = "',z); s2e=g.index('"\n',s2+21)
g=g[:s2]+'shortcutTechnique = "کلید رسمی: گزینهٔ ۳ — ملتوس از چیزی که ادعا می‌کند آگاهی ندارد."'+g[s2e+1:]
open(G,'w').write(g)
print(len(nums))
