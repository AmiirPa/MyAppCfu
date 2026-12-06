"""کنکور ۱۴۰۲ (دی ۱۴۰۱ و تیر ۱۴۰۲): تکمیل سؤال‌های جاافتاده و اصلاح پاسخ‌های ناسازگار با کلید رسمی.

داده‌ها: d1402.py / t1402.py (کنار همین فایل) — Q[n] = (صورت, [۴ گزینه]) برای سؤال جاافتاده،
FIX[n] = (صورت یا None, گزینه‌ها یا None, حل) برای اصلاح سؤال موجود، SOL[n] = حل،
MAP[n] = (lessonId, book, lessonNumber, confidence).
کلید: key_dey.json / key_tir.json = کلید اولیهٔ رسمی سنجش (PACKAGES/31/558/3.pdf و 559/3.pdf).
اجرا: python3 tools/konkoor_1402/gen.py dey|tir  (یک بار؛ پاراگراف تکمیلی را به آخر فایل اضافه می‌کند)
"""
import json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
F = os.path.join(ROOT, 'app/src/main/java/com/example/data/curriculum/KonkoorReal1402Sessions1406.kt')
MP = os.path.join(ROOT, 'app/src/main/java/com/example/data/curriculum/KonkoorQuestionLessonMap1406.kt')
FA = str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹')

SESS = {
    'dey': dict(title='دی ۱۴۰۱ (نوبت اول ۱۴۰۲)', pkg='558', start='۰۸:۰۰ صبح', end='۱۰:۴۰ صبح'),
    'tir': dict(title='تیر ۱۴۰۲ (نوبت دوم)', pkg='559', start='۰۸:۰۰ صبح', end='۱۰:۴۰ صبح'),
}
SUB = [(1, 20, 'math', 'ریاضی و آمار'), (21, 50, 'fonoon', 'زبان و ادبیات فارسی'), (51, 65, 'sociology', 'علوم اجتماعی'),
       (66, 80, 'psychology', 'روان‌شناسی'), (81, 100, 'arabic', 'زبان عربی'), (101, 113, 'history', 'تاریخ'),
       (114, 125, 'geography', 'جغرافیا'), (126, 131, 'logic', 'فلسفه و منطق'), (132, 145, 'philosophy', 'فلسفه و منطق'),
       (146, 160, 'economics', 'اقتصاد')]


def subj(n):
    for a, b, x, f in SUB:
        if a <= n <= b:
            return x, f


def k(x):
    return x.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n')


def persian(t):
    # ی/ک فارسی بیرون از متن عربی؛ متن عربی (سؤال‌های ۸۱ تا ۱۰۰) همان‌طور که در دفترچه آمده می‌ماند
    return t.replace('ي', 'ی').replace('ك', 'ک')


def main(sess):
    ns = {}
    exec(open(os.path.join(HERE, f'{"d" if sess == "dey" else "t"}1402.py')).read(), ns)
    Q, SOL, FIX, MAP = ns['Q'], ns['SOL'], ns.get('FIX', {}), ns.get('MAP', {})
    MAP = {**ns.get('FIXMAP', {}), **MAP}
    KEY = {int(a): b for a, b in json.load(open(os.path.join(HERE, f'key_{sess}.json'))).items()}
    # KEYFIX: سؤال‌هایی که کلید اولیه آشکارا ناممکن است و پاسخ تشریحی منتشرشده گزینهٔ دیگری را درست می‌داند (در حل توضیح داده شده)
    KEY.update(ns.get('KEYFIX', {}))
    S = SESS[sess]
    keyurl = f'https://dl.aligebra.com/PACKAGES/31/{S["pkg"]}/3.pdf'
    s = open(F).read()
    pid = f'exam_real_1402_{sess}'
    i = s.index(f'id = "{pid}"')
    j = s.find('PastKonkoorExamPaper(', i + 10)
    j = len(s) if j < 0 else j
    seg = s[i:j]
    # --- اصلاح در جا (شناسه حفظ می‌شود تا پیشرفت کاربر از دست نرود) ---
    for n, (st, op, sol) in sorted(FIX.items()):
        m = re.search(r'QuizQuestionItem\((?:(?!QuizQuestionItem\().)*?سؤال %d",.*?shortcutTechnique = "[^"\n]*"' % n, seg, re.S)
        assert m, n
        block = m.group(0)
        a = KEY[n]
        nb = block
        if st is not None:
            nb = re.sub(r'questionText = ".*?(?<!\\)",', lambda _: f'questionText = "{k(persian(st) if n < 81 or n > 100 else st)}",', nb, count=1, flags=re.S)
        if op is not None:
            assert len(op) == 4
            opts = ',\n                        '.join('"' + k(o) + '"' for o in op)
            nb = re.sub(r'options = listOf\(.*?\n\s*\),', lambda _: 'options = listOf(\n                        ' + opts + '\n                    ),', nb, count=1, flags=re.S)
        nb = re.sub(r'correctOptionIndex = \d', f'correctOptionIndex = {a - 1}', nb)
        sol_txt = f'پاسخ: گزینهٔ {str(a).translate(FA)} (کلید اولیهٔ رسمی سنجش — {keyurl}).\n{sol}\nمنبع: کنکور سراسری انسانی {S["title"]}، سؤال {str(n).translate(FA)}'
        nb = re.sub(r'zeroLevelSolution = ".*?(?<!\\)",', lambda _: f'zeroLevelSolution = "{k(sol_txt)}",', nb, count=1, flags=re.S)
        nb = re.sub(r'shortcutTechnique = "[^"\n]*"', f'shortcutTechnique = "کلید رسمی: گزینهٔ {str(a).translate(FA)}"', nb)
        seg = seg.replace(block, nb)
    s = s[:i] + seg + s[j:]

    # --- سؤال‌های جاافتاده: یک دفترچهٔ تکمیلی در همان فایل ---
    def item(n):
        st, op = Q[n]
        assert len(op) == 4, n
        if not (81 <= n <= 100):
            st = persian(st); op = [persian(o) for o in op]
        x, f = subj(n)
        a = KEY[n]
        nf, af = str(n).translate(FA), str(a).translate(FA)
        bk = 1 if n <= 80 else 2
        src = f'دفترچهٔ {str(bk).translate(FA)} — https://dl.aligebra.com/PACKAGES/31/{S["pkg"]}/{bk}.pdf'
        opts = ',\n                        '.join('"' + k(o) + '"' for o in op)
        return f'''                QuizQuestionItem(
                    id = "q_real_1402_{sess}_fill_{x}_{n:03d}",
                    subjectId = "{x}",
                    difficultyTag = "کنکور سراسری انسانی ۱۴۰۲ — {f}، سؤال {nf}",
                    questionText = "{k(st)}",
                    options = listOf(
                        {opts}
                    ),
                    correctOptionIndex = {a - 1},
                    zeroLevelSolution = "پاسخ: گزینهٔ {af} (کلید اولیهٔ رسمی سنجش — {keyurl}).\\n{k(SOL[n])}\\nمنبع: کنکور سراسری انسانی {S["title"]}، {src}، سؤال {nf}",
                    shortcutTechnique = "کلید رسمی: گزینهٔ {af}"
                )'''

    nums = sorted(Q)
    if nums:
        paper = f'''        PastKonkoorExamPaper(
            id = "{pid}_fill",
            year = 1402,
            title = "دفترچه کنکور سراسری انسانی — {S["title"]} (تکمیل)",
            sessionTitle = "{S["title"]}",
            badge = "سراسری {S["title"]}",
            bookletNumber = 1,
            startTime = "{S["start"]}",
            endTime = "{S["end"]}",
            isFarhangianSpecial = false,
            totalTimeMinutes = 160,
            description = "{len(nums)} سؤال جاافتادهٔ کنکور انسانی {S["title"]} از تصویر صفحه‌های دفترچه‌های رسمی، با کلید اولیهٔ رسمی سنجش؛ سؤال‌های شکل‌دار با توصیف متنی شکل.",
            subjectTimings = listOf(SubjectTimingInfo("تکمیل", {len(nums)}, {len(nums)}, 60, "هر سؤال حدود یک دقیقه")),
            questions = listOf(
{(','+chr(10)).join(item(n) for n in nums)}
            )
        )'''
        assert f'id = "{pid}_fill"' not in s, 'already generated'
        e = s.rindex('\n    )\n}')
        s = s[:e] + ',\n' + paper + s[e:]
    open(F, 'w').write(s)

    # --- اتصال به درس ---
    m = open(MP).read()
    rows = []
    for n in sorted(FIX):
        if n in MAP:
            l, b, num, c = MAP[n]
            qid = re.search(r'id = "(q_real_1402_%s_[a-z]+_%d)"' % (sess, n), open(F).read()).group(1)
            m = re.sub(r'^%s\|.*\n' % re.escape(qid), '', m, flags=re.M)
            rows.append(f'{qid}|{l}|{b}|{num}|{c}')
    for n in nums:
        if n in MAP:
            l, b, num, c = MAP[n]
            rows.append(f'q_real_1402_{sess}_fill_{subj(n)[0]}_{n:03d}|{l}|{b}|{num}|{c}')
    if rows:
        anchor = m.index('q_real_1404_tir_fill_')
        line_start = m.rindex('\n', 0, anchor) + 1
        m = m[:line_start] + '\n'.join(rows) + '\n' + m[line_start:]
        open(MP, 'w').write(m)
    print(sess, 'fixed', sorted(FIX), 'added', nums, 'mapped', len(rows))


if __name__ == '__main__':
    main(sys.argv[1])
