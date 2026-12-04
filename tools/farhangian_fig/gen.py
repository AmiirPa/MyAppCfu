"""فرهنگیان ۱۴۰۴ (۱۹۶ تا ۲۰۰) و ۱۴۰۵ (۱۹۶ تا ۱۹۹): سؤال‌های تجسمی (شکلی) با تصویر خودِ دفترچهٔ رسمی 603A.

تصویرها برش مستقیم از دفترچه‌اند (f1405_*.png از PACKAGES/31/567 = k1405/4.pdf ص ۷–۸؛ f1404_*.png از دفترچهٔ
603A اردیبهشت ۱۴۰۴، ص ۸–۹)، به WebP بی‌اتلاف تبدیل و در res/drawable-nodpi گذاشته می‌شوند.
کلید: ۱۴۰۵ = KeyEnsani-Teach.pdf (tools/konkoor_1405/key1405.json)؛ ۱۴۰۴ = کلید اولیهٔ رسمی 321A-322A-603A
(dl.aligebra.com/PACKAGES/31/564/3.pdf، جدول ستون ۱۶۱ تا ۲۰۰).
اجرا: python3 tools/farhangian_fig/gen.py (یک بار).
"""
import os, re
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
F = os.path.join(ROOT, 'app/src/main/java/com/example/data/curriculum/KonkoorRealFarhangian1406.kt')
REG = os.path.join(ROOT, 'app/src/main/java/com/example/data/exam/ExamQuestionFigures1406.kt')
RES = os.path.join(ROOT, 'app/src/main/res/drawable-nodpi')
FA = str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹')
NOTE = ' (این سؤال شکلی است: شکل سؤال {n} دفترچهٔ فرهنگیان {y} و گزینه‌هایش در «جلسهٔ آزمون» نمایش داده می‌شود.)'
OPTS = ['شکل گزینهٔ ۱', 'شکل گزینهٔ ۲', 'شکل گزینهٔ ۳', 'شکل گزینهٔ ۴']
UNV = 'قاعدهٔ شکل در این‌جا تحلیل نشده (تأیید نشده)؛ پاسخ فقط از کلید رسمی است.'

Q = {
 1405: {
  196: ('کدام مورد، شکل زیر را کامل می‌کند؟', 1,
        'در جدول ۲×۲، پاپیون خانهٔ بالا-راست قرینهٔ افقی خانهٔ بالا-چپ است (قطر «\\» به «/» و بخش خاکستری از چپ به راست) و پاپیون پایین-چپ قرینهٔ عمودی آن (بخش خاکستری از بالا به پایین). پس خانهٔ پایین-راست باید هر دو قرینه را داشته باشد: قطر «\\» مانند خانهٔ اول، با بخش خاکستری در پایین-راست؛ یعنی گزینهٔ ۱.',
        'سطر = قرینهٔ چپ‌وراست، ستون = قرینهٔ بالاوپایین؛ گوشهٔ آخر = هر دو.'),
  197: ('در تساوی دوم، همان ارتباطی برقرار است که در تساوی اول برقرار است. به‌جای علامت سؤال، کدام مورد باید قرار گیرد؟', 2, UNV,
        'خانه‌به‌خانه بسنج: دو خانهٔ هم‌جا چه می‌سازند.'),
  198: ('از چپ به راست، الگوها با قاعدهٔ خاصی تغییر می‌کنند. کدام مورد به‌جای علامت سؤال قرار گیرد تا این قاعده حفظ شود؟', 3, UNV,
        'تعداد خط‌های کوتاه و جای خط بلند را جدا دنبال کن.'),
  199: ('از چپ به راست، الگوها با قاعدهٔ مشترکی تغییر می‌کنند. کدام مورد به‌جای علامت سؤال قرار گیرد تا این قاعده حفظ شود؟', 1, UNV,
        'هر جزء (نقطهٔ دایره، پیکان، لوزی، پنج‌ضلعی) را جدا دنبال کن.'),
 },
 1404: {
  196: ('کدام شکل، تقارن‌یافتهٔ شکل روبه‌رو نسبت به نقطهٔ داده‌شده است؟', 3, UNV,
        'قرینه نسبت به نقطه = چرخش ۱۸۰ درجه.'),
  197: ('در تساوی دوم، همان ارتباطی برقرار است که در تساوی اول برقرار است. به‌جای علامت سؤال، کدام مورد باید قرار گیرد؟', 2, UNV,
        'خانه‌به‌خانه بسنج: دو خانهٔ هم‌جا چه می‌سازند.'),
  198: ('از چپ به راست، الگوها با قاعدهٔ خاصی تغییر می‌کنند. کدام مورد به‌جای علامت سؤال قرار گیرد تا این قاعده حفظ شود؟', 4, UNV,
        'هر پاره‌خط را جدا دنبال کن: کدام می‌چرخد، کدام جابه‌جا می‌شود.'),
  199: ('از چپ به راست، الگوها با قاعدهٔ مشترکی تغییر می‌کنند. کدام مورد به‌جای علامت سؤال قرار گیرد تا این قاعده حفظ شود؟', 2, UNV,
        'مثلث‌های گوشه و دایره‌های وسط را جدا دنبال کن.'),
  200: ('کدام الگو باید به‌جای علامت سؤال قرار گیرد؟', 1, UNV,
        'گروه‌های تکرارشونده را از چپ جدا کن.'),
 },
}


def k(x):
    return x.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n')


def item(y, n, idx):
    st, a, sol, short = Q[y][n]
    opts = ',\n                        '.join('"' + o + '"' for o in OPTS)
    full = (f'پاسخ: گزینهٔ {str(a).translate(FA)} (کلید رسمی سازمان سنجش).\n{sol}\n'
            f'منبع: دفترچه آزمون اختصاصی فرهنگیان {str(y).translate(FA)} (603A)، سؤال {str(n).translate(FA)} — کلید رسمی سازمان سنجش')
    return f'''QuizQuestionItem(
                    id = "q_real_far_{y}_hosh_{idx:02d}",
                    subjectId = "farhangian",
                    difficultyTag = "آزمون اختصاصی فرهنگیان {str(y).translate(FA)} — هوش و استعداد معلمی، سؤال {str(n).translate(FA)}",
                    questionText = "{k(st + NOTE.format(n=str(n).translate(FA), y=str(y).translate(FA)))}",
                    options = listOf(
                        {opts}
                    ),
                    correctOptionIndex = {a - 1},
                    zeroLevelSolution = "{k(full)}",
                    shortcutTechnique = "{k(short)}"
                )'''


def main():
    os.makedirs(RES, exist_ok=True)
    s = open(F).read()
    reg = []
    for y in (1405, 1404):
        i = s.index(f'id = "exam_real_farhangian_{y}"')
        j = s.find('PastKonkoorExamPaper(', i + 10)
        j = len(s) if j < 0 else j
        seg = s[i:j]
        used = [int(x) for x in re.findall(rf'q_real_far_{y}_hosh_(\d+)', seg)]
        nxt = max(used) + 1
        new = []
        for n in sorted(Q[y]):
            new.append(item(y, n, nxt))
            name = f'exam_far{y}_q{n}'
            Image.open(os.path.join(HERE, f'f{y}_{n}.png')).convert('L').save(os.path.join(RES, name + '.webp'), 'WEBP', lossless=True, quality=100, method=6)
            reg.append((f'q_real_far_{y}_hosh_{nxt:02d}', name, y, n))
            nxt += 1
        # پیش از بستن فهرست questions این دفترچه
        end = seg.rindex('\n            )\n        )')
        seg = seg[:end] + ',\n                ' + ',\n                '.join(new) + seg[end:]
        s = s[:i] + seg + s[j:]
    s = s.replace(''' * ۳۶ سؤال از ۴۰ سؤال — تعلیم و تربیت اسلامی ۲۰ سؤال (۱۶۱ تا ۱۸۰) +
 * هوش و استعداد معلمی ۱۶ سؤال (۱۸۱ تا ۱۹۵ و ۲۰۰). سؤال‌های ۱۹۶ تا ۱۹۹
 * کاملاً تصویری‌اند (تکمیل شکل، نمادهای دایره‌ای، الگوی میله‌ای) و با متن
 * قابل بازنویسی نیستند؛ کلید رسمی آنها (۱۹۶: گزینه ۱، ۱۹۷: گزینه ۲،
 * ۱۹۸: گزینه ۳، ۱۹۹: گزینه ۱) در جدول کلید دیده شده ولی چون صورت
 * سؤال تصویر است، وارد نشده‌اند.''', ''' * هر ۴۰ سؤال — تعلیم و تربیت اسلامی ۲۰ سؤال (۱۶۱ تا ۱۸۰) + هوش و استعداد معلمی ۲۰ سؤال.
 * سؤال‌های تجسمی ۱۹۶ تا ۱۹۹ (v7): صورت متنی + تصویر خودِ دفترچه (ExamQuestionFigures1406؛
 * فقط در «جلسهٔ آزمون» نمایش داده می‌شود)؛ کلید رسمی ۱/۲/۳/۱.''')
    s = s.replace(''' * ۳۵ سؤال از ۴۰ سؤال — تعلیم و تربیت اسلامی ۲۰ سؤال (۱۶۱ تا ۱۸۰) +
 * هوش و استعداد معلمی ۱۵ سؤال (۱۸۱ تا ۱۹۵). سؤال‌های ۱۹۶ تا ۲۰۰
 * کاملاً تصویری‌اند و وارد نشده‌اند (کلید رسمی آنها: ۱۹۶: گزینه ۳،
 * ۱۹۷: گزینه ۲، ۱۹۸: گزینه ۴، ۱۹۹: گزینه ۲، ۲۰۰: گزینه ۱).''', ''' * هر ۴۰ سؤال. سؤال‌های تجسمی ۱۹۶ تا ۲۰۰ (v7) با تصویر خودِ دفترچه (ExamQuestionFigures1406)؛
 * کلید رسمی ۳/۲/۴/۲/۱ (dl.aligebra.com/PACKAGES/31/564/3.pdf).''')
    s = s.replace('۳۶ سؤال از ۴۰ سؤال دفترچه', 'هر ۴۰ سؤال دفترچه').replace('۳۵ سؤال از ۴۰ سؤال دفترچه', 'هر ۴۰ سؤال دفترچه')
    open(F, 'w').write(s)
    lines = '\n'.join(f'        "{qid}" to R.drawable.{name}, // فرهنگیان {y}، سؤال {n}' for qid, name, y, n in reg)
    open(REG, 'w').write(f'''package com.example.data.exam

import com.example.R

// GENERATED by tools/farhangian_fig/gen.py
/**
 * تصویر سؤال‌های شکلی (تجسمی) دفترچه‌های رسمی — برش مستقیم از دفترچهٔ سنجش، بدون بازطراحی.
 * فقط برای سؤال‌هایی که صورت/گزینه‌هایشان با متن قابل بیان نیست.
 */
object ExamQuestionFigures1406 {{
    private val byQuestionId: Map<String, Int> = mapOf(
{lines}
    )

    fun drawableFor(questionId: String): Int? = byQuestionId[questionId]

    val all: Map<String, Int> get() = byQuestionId
}}
''')
    print(reg)


if __name__ == '__main__':
    main()
