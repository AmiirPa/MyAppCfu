import re,sys
sys.path.insert(0,'/workspace/work/kq/o1404')
from zwfix import fix
exec(open('key.py').read()); ns={};exec(open('b1.py').read(),ns);Q=ns['Q']; exec(open('mapq.py').read())
fa=str.maketrans('0123456789','۰۱۲۳۴۵۶۷۸۹')
def k(s): return s.replace('\\','\\\\').replace('"','\\"').replace('$','\\$').replace('\n','\\n')
SUB=[(1,20,'math','ریاضی و آمار'),(21,50,'fonoon','زبان و ادبیات فارسی'),(51,65,'sociology','علوم اجتماعی'),(66,80,'psychology','روان‌شناسی')]
SOL={9:"داده‌های مرتب: ۱، ۴، ۵، ۹، ۱۰٫۵، ۱۱، ۱۱٫۵، ۱۵، ۱۷ ← میانه ۱۰٫۵؛ مجموع ۸۴ و میانگین ۸۴÷۹ = ۲۸/۳؛ حاصل‌ضرب ۱۰٫۵ × ۲۸/۳ = ۹۸.",
17:"a₂ = ۱ ÷ (۱ + ۲×۳/۴) = ۰٫۴ و a₃ = ۱ ÷ (۱ + ۰٫۸) = ۵/۹؛ نسبت a₂ به a₃ = ۰٫۴ × ۹/۵ = ۰٫۷۲.",
19:"a₇ ÷ a₃ = r⁴ = ۴۹ ÷ ۷ = ۷؛ پس a₁₁ = a₇ × r⁴ = ۴۹ × ۷ = ۳۴۳."}
SRC="دفترچهٔ شمارهٔ ۱ کنکور سراسری انسانی تیر ۱۴۰۳ (نوبت دوم، کد ۳۲۱A) — https://dl.aligebra.com/PACKAGES/31/562/1.pdf"
KN="کلید رسمی سازمان سنجش — https://dl.aligebra.com/PACKAGES/31/562/3.pdf"
def subj(n):
    for a,b,s,f in SUB:
        if a<=n<=b: return s,f
def item(n):
    st,op=Q[n]; st=fix(st); op=[fix(o) for o in op]; s,f=subj(n); a=KEY[n]; nf=str(n).translate(fa); af=str(a).translate(fa)
    extra=(k(SOL[n])+"\\n") if n in SOL else "پاسخ تشریحی رسمی منتشر نشده است؛ برای یادگیری، درس پیوندشده را در اپ مرور کن.\\n"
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
                    zeroLevelSolution = "پاسخ: گزینهٔ {af} ({KN}).\\n{extra}منبع: {SRC}، سؤال {nf}",
                    shortcutTechnique = "کلید رسمی: گزینهٔ {af}"
                )'''
paper=f'''        // کنکور سراسری انسانی تیر ۱۴۰۳ — دفترچهٔ ۱ کامل (۸۰ سؤال)، بازخوانی‌شده از تصویر صفحه‌های دفترچهٔ رسمی (PDF اسکن‌شده)
        PastKonkoorExamPaper(
            id = "exam_real_1403_tir_b1",
            year = 1403,
            title = "دفترچه کنکور سراسری انسانی — تیر ۱۴۰۳ (دفترچه ۱)",
            sessionTitle = "نوبت دوم تیر ۱۴۰۳",
            badge = "سراسری تیر ۱۴۰۳",
            bookletNumber = 1,
            startTime = "۰۸:۰۰ صبح",
            endTime = "۰۹:۲۵ صبح",
            isFarhangianSpecial = false,
            totalTimeMinutes = 85,
            description = "۸۰ سؤال واقعی دفترچهٔ ۱ (۳۲۱A) کنکور انسانی تیر ۱۴۰۳ (۲۱ تیر): ریاضی ۱ تا ۲۰، زبان و ادبیات فارسی ۲۱ تا ۵۰، علوم اجتماعی ۵۱ تا ۶۵ و روان‌شناسی ۶۶ تا ۸۰ با کلید رسمی سنجش. PDF رسمی اسکن است؛ متن از تصویر صفحه خوانده و شکل‌ها به‌صورت توصیف متنی آمده‌اند.",
            subjectTimings = listOf(
                SubjectTimingInfo("ریاضی و آمار", 20, 30, 90, "۳۰ دقیقه برای ۲۰ سؤال"),
                SubjectTimingInfo("زبان و ادبیات فارسی", 30, 30, 60, "۳۰ دقیقه برای ۳۰ سؤال"),
                SubjectTimingInfo("علوم اجتماعی و روان‌شناسی", 30, 25, 50, "۲۵ دقیقه برای ۳۰ سؤال")
            ),
            questions = listOf(
{(","+chr(10)).join(item(n) for n in range(1,81))}
            )
        )'''
F='/workspace/work/v7-exam/app/src/main/java/com/example/data/curriculum/KonkoorReal1403Logic1406.kt'
s=open(F).read()
assert 'exam_real_1403_tir_b1"' not in s
i=s.rindex('\n    )\n}')
s=s[:i]+',\n'+paper+s[i:]
s=s.replace(" * دفترچه دوم تیر ۱۴۰۳ (۸۰ سؤال)"," * دفترچهٔ اول تیر ۱۴۰۳ کامل (۸۰ سؤال، exam_real_1403_tir_b1) از تصویر صفحه‌های PDF رسمی اسکن‌شده\n * https://dl.aligebra.com/PACKAGES/31/562/1.pdf با کلید رسمی https://dl.aligebra.com/PACKAGES/31/562/3.pdf.\n *\n * دفترچه دوم تیر ۱۴۰۳ (۸۰ سؤال)",1)
open(F,'w').write(s)
M2='/workspace/work/v7-exam/app/src/main/java/com/example/data/curriculum/KonkoorQuestionLessonMap1406.kt'
m=open(M2).read()
rows=[f"q_real_1403_tir_{subj(n)[0]}_{n:03d}|{l}|{b}|{num}|{c}" for n,(l,b,num,c) in sorted(M.items())]
i=m.index('"""\n    )\n')+3
m=m[:i]+',\n        """\n'+'\n'.join(rows)+'\n"""'+m[i:]
open(M2,'w').write(m)
C='/workspace/work/v7-exam/app/src/main/java/com/example/data/exam/ExamCatalog1406.kt'
c=open(C).read()
c=c.replace('"تیر ۱۴۰۳ (فقط دفترچهٔ ۲ موجود)"','"تیر ۱۴۰۳"').replace('setOf("exam_real_1403_tir_b2", "exam_real_1403_tir_b2_rest")','setOf("exam_real_1403_tir_b1", "exam_real_1403_tir_b2", "exam_real_1403_tir_b2_rest")').replace('"دفترچهٔ رسمی 322A تیر ۱۴۰۳ و کلید سنجش"','"دفترچه‌های رسمی 321A/322A تیر ۱۴۰۳ (dl.aligebra.com/PACKAGES/31/562) و کلید رسمی سنجش"')
open(C,'w').write(c)
print('ok')
