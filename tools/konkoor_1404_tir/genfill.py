import re,sys
sys.path.insert(0,'/workspace/work/kq/o1404')
from zwfix import fix
exec(open('key.py').read()); ns={};exec(open('fill.py').read(),ns);Q=ns['Q'];SOL=ns['SOL']
F='/workspace/work/v7-exam/app/src/main/java/com/example/data/curriculum/KonkoorReal1404Tir1406.kt'
s=open(F).read()
m=re.search(r'سؤال ۹۰",\n\s*questionText = "(.*?)عيّن ما لم',s)
passage=m.group(1).replace('متن زیر را بخوانید و به سؤال پاسخ دهید. ','')
Q[91]=("متن (سؤال‌های ۹۰ تا ۹۴): "+passage.replace('\\"','"')+"\n\n"+Q[91][0],Q[91][1])
fa=str.maketrans('0123456789','۰۱۲۳۴۵۶۷۸۹')
def k(x): return x.replace('\\','\\\\').replace('"','\\"').replace('$','\\$').replace('\n','\\n')
SUB=[(1,20,'math','ریاضی و آمار'),(21,50,'fonoon','زبان و ادبیات فارسی'),(51,65,'sociology','علوم اجتماعی'),(66,80,'psychology','روان‌شناسی'),(81,100,'arabic','زبان عربی'),(114,125,'geography','جغرافیا')]
def subj(n):
    for a,b,x,f in SUB:
        if a<=n<=b: return x,f
def item(n):
    st,op=Q[n]; st=fix(st); op=[fix(o) for o in op]
    st=st.replace('ي','ی').replace('ك','ک'); op=[o.replace('ي','ی').replace('ك','ک') for o in op]
    x,f=subj(n); a=KEY[n]; nf=str(n).translate(fa); af=str(a).translate(fa)
    src=("دفترچهٔ ۱ (۳۲۱A) — https://dl.aligebra.com/PACKAGES/31/565/1.pdf" if n<=80 else "دفترچهٔ ۲ (۳۲۲A) — https://dl.aligebra.com/PACKAGES/31/565/2.pdf")
    extra=(k(SOL[n])+"\\n") if n in SOL else "این سؤال قبلاً به‌خاطر ناسازگاری پاسخنامهٔ تشریحی غیررسمی کنار گذاشته شده بود؛ ملاک نمره کلید رسمی سنجش است.\\n"
    opts=",\n                        ".join('"'+k(o)+'"' for o in op)
    return f'''                QuizQuestionItem(
                    id = "q_real_1404_tir_fill_{x}_{n:03d}",
                    subjectId = "{x}",
                    difficultyTag = "کنکور سراسری انسانی ۱۴۰۴ — {f}، سؤال {nf}",
                    questionText = "{k(st)}",
                    options = listOf(
                        {opts}
                    ),
                    correctOptionIndex = {a-1},
                    zeroLevelSolution = "پاسخ: گزینهٔ {af} (کلید اولیهٔ رسمی سنجش، تیر ۱۴۰۴ — https://dl.aligebra.com/PACKAGES/31/565/3.pdf).\\n{extra}منبع: کنکور سراسری انسانی تیر ۱۴۰۴، {src}، سؤال {nf}",
                    shortcutTechnique = "کلید رسمی: گزینهٔ {af}"
                )'''
nums=sorted(Q)
paper=f'''        PastKonkoorExamPaper(
            id = "exam_real_1404_tir_fill",
            year = 1404,
            title = "دفترچه کنکور سراسری انسانی — تیر ۱۴۰۴ (تکمیل)",
            sessionTitle = "نوبت تیر ۱۴۰۴",
            badge = "سراسری تیر ۱۴۰۴",
            bookletNumber = 1,
            startTime = "۰۷:۳۰ صبح",
            endTime = "۱۰:۱۰ صبح",
            isFarhangianSpecial = false,
            totalTimeMinutes = 160,
            description = "{len(nums)} سؤال جاافتادهٔ کنکور انسانی تیر ۱۴۰۴ از تصویر دفترچه‌های رسمی با کلید اولیهٔ رسمی سنجش؛ با این‌ها جلسهٔ تیر ۱۴۰۴ کامل (۱۶۰ سؤال) است.",
            subjectTimings = listOf(SubjectTimingInfo("تکمیل", {len(nums)}, {len(nums)}, 60, "هر سؤال حدود یک دقیقه")),
            questions = listOf(
{(","+chr(10)).join(item(n) for n in nums)}
            )
        )'''
i=s.rindex('\n    )\n}'); s=s[:i]+',\n'+paper+s[i:]
open(F,'w').write(s)
M={2:('math1-10-ch1-quadratic-master','1',0,2),6:('math10-ch2-quadratic-function','1',0,2),7:('math11-ch2-function-operations','2',0,1),12:('math_06_statistics_dispersion','1',0,2),
30:('fonoon_06_advanced_konkoor_arrayeh_traps','0',0,1),32:('fonoon_06_advanced_konkoor_arrayeh_traps','0',0,1),46:('fonoon_07_complete_literary_history_10_11_12','1',0,1),
75:('psych11-ch06-decision-cognitive-biases','2',6,2),91:('arabi2-l4-marefeh-nakereh-mozare','0',0,1),120:('geo2-07-navahi-eqtesadi-keshavarzi-va-sanati','2',7,1)}
MP='/workspace/work/v7-exam/app/src/main/java/com/example/data/curriculum/KonkoorQuestionLessonMap1406.kt'
m=open(MP).read()
rows=[f"q_real_1404_tir_fill_{subj(n)[0]}_{n:03d}|{l}|{b}|{num}|{c}" for n,(l,b,num,c) in sorted(M.items())]
i=m.index('"""\n    )\n')+3; m=m[:i]+',\n        """\n'+'\n'.join(rows)+'\n"""'+m[i:]; open(MP,'w').write(m)
C='/workspace/work/v7-exam/app/src/main/java/com/example/data/exam/ExamCatalog1406.kt'
c=open(C).read(); c=c.replace('setOf("exam_real_1404_tir", "exam_real_1404_tir_b2_logic")','setOf("exam_real_1404_tir", "exam_real_1404_tir_b2_logic", "exam_real_1404_tir_fill")').replace('"دفترچه‌های رسمی 321A/322A تیر ۱۴۰۴ و کلید اولیهٔ سنجش"','"دفترچه‌های رسمی 321A/322A تیر ۱۴۰۴ (dl.aligebra.com/PACKAGES/31/565) و کلید اولیهٔ سنجش"'); open(C,'w').write(c)
print(nums)
