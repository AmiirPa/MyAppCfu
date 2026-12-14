"""Generate SimpleLayerData1406_*.kt from tools/simple_layer/<group>.py.

Usage: python3 gen.py <dump lessons.jsonl> [<middle-lessons.jsonl>]   (env MID_INCLUDE=mid_math,... limits grade 7-9 groups)
Each group module defines LESSONS = [dict(id=..., intro=[...], ideas=[(stepN|0, text, example)], worked=(title,[lines]),
remember=[...], mistake=str, diagram=(title, [(label,text)], flow:bool), recall=[(q, stem, answer, [options])], chk=[(expr, expected)])].
"""
import importlib, json, os, re, sys, unicodedata
from fractions import Fraction as F

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '../../app/src/main/java/com/example/data/curriculum')
GROUPS = {'math': 'Math', 'arabic': 'Arabic', 'farsi': 'Farsi', 'english': 'English', 'social': 'Social', 'dini': 'Dini', 'farhangian': 'Farhangian'}
# پایهٔ هفتم تا نهم (متوسطهٔ اول؛ درس‌های «کتابخانهٔ اختیاری»): هر موضوع یک فایل mid_<subject>_layer.py
MID_GROUPS = {'mid_math': 'MidMath', 'mid_arabic': 'MidArabic', 'mid_farsi': 'MidFarsi', 'mid_english': 'MidEnglish',
              'mid_social': 'MidSocial', 'mid_payam': 'MidPayam', 'mid_quran': 'MidQuran', 'mid_science': 'MidScience',
              'mid_tafakkor': 'MidTafakkor', 'mid_negaresh': 'MidNegaresh', 'mid_karfan': 'MidKarfan', 'mid_honar': 'MidHonar', 'mid_defa': 'MidDefa'}
GROUPS.update(MID_GROUPS)
# پایهٔ ۱۰ تا ۱۲، صفحه‌های تکمیلی (غیر کتاب درسی) ۱۳ درس کنکور: supp_<نوع>_layer.py ساخته‌شده با supp_build.py
SUPP_GROUPS = {'supp_method': 'SuppMethod', 'supp_workshop': 'SuppWorkshop', 'supp_extra': 'SuppExtra'}
GROUPS.update(SUPP_GROUPS)
# همان صفحه‌ها، لایهٔ نوشته‌شده (written=True) برای صفحه‌هایی که متن خودشان کارت را پر نمی‌کرد: suppw_<نوع>_layer.py از suppw_build.py.
# کف‌ها و بقیهٔ بررسی‌ها (ریاضی، اعراب، ایموجی) همان است؛ فقط بررسیِ «برش از متن درس» به‌جای supp_verify با suppw_verify انجام می‌شود.
SUPPW_GROUPS = {'suppw_method': 'SuppWMethod', 'suppw_workshop': 'SuppWWorkshop', 'suppw_extra': 'SuppWExtra'}
GROUPS.update(SUPPW_GROUPS)

def is_emoji(ch):
    o = ord(ch)
    return (0x1F000 <= o <= 0x1FAFF) or (0x2600 <= o <= 0x27BF) or o in (0xFE0F, 0x200D) or (0x2B00 <= o <= 0x2BFF)

def esc(s):
    return s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n')

def q(s): return '"' + esc(s) + '"'

FA = str.maketrans('۰۱۲۳۴۵۶۷۸۹', '0123456789')

NUM = r'-?\d+(?:\.\d+)?'
EXPR = NUM + r'(?:\s*[+\-×÷]\s*' + NUM + r')*'
CHAIN = re.compile(r'(?<![\d./²³⁰-⁹)(\]^،a-zA-Z])' + EXPR + r'(?:\s*=\s*' + EXPR + r')+(?![\d/²³⁰-⁹(a-zA-Z])')

def ev(e):
    toks = re.findall(r'-?\d+(?:\.\d+)?|[+\-×÷]', e.replace(' ', ''))
    # fix: a leading '-' merged into the number by regex is fine; binary minus split properly
    out = []
    for t in toks:
        if out and re.fullmatch(r'-\d+(?:\.\d+)?', t) and re.fullmatch(r'-?\d+(?:\.\d+)?', str(out[-1])):
            out += ['-', t[1:]]
        else:
            out.append(t)
    py = ''.join(f'F("{t}")' if re.fullmatch(r'-?\d+(?:\.\d+)?', t) else {'×': '*', '÷': '/'}.get(t, t) for t in out)
    return eval(py, {'F': F})

def arith_lint(text, where, errs):
    """Check «a op b … = c = …» chains written with Persian digits (all sides must be equal)."""
    t = text.translate(FA).replace('−', '-').replace('٫', '.').replace('٬', '')
    for m in CHAIN.finditer(t):
        if t[:m.start()].rstrip().endswith((')', 'توان', '+', '-', '×', '÷')): continue  # «(۶ + ۸) ÷ ۲ = …» / «۲ به توان ۵ = …»: left side starts earlier
        parts = m.group(0).split('=')
        if not any(re.search(r'[+\-×÷]', p.strip()[1:]) for p in parts): continue
        try:
            vals = [ev(p) for p in parts]
        except ZeroDivisionError:
            continue
        if len(set(vals)) != 1: errs.append(f'{where}: arithmetic «{m.group(0)}» -> {vals}')

def main(dump, mid_dump=None):
    L = {}
    for line in open(dump):
        x = json.loads(line); L[x['id']] = x
    if mid_dump:  # middle-lessons.jsonl از MiddleLessonsDumpTest
        for line in open(mid_dump):
            x = json.loads(line)
            if x['id'] in L: print('ERROR mid id clashes with core lesson', x['id']); return 1
            x['mid'] = True; L[x['id']] = x
    errs = []; counts = {}; global BOOKC; BOOKC = {}
    for g, kt in GROUPS.items():
        path = os.path.join(HERE, g + '_layer.py')
        inc = os.environ.get('MID_INCLUDE')  # «mid_math,mid_arabic»: فقط این گروه‌های میانی داده می‌گیرند، بقیه شیء خالی
        if g in MID_GROUPS and inc is not None and g not in inc.split(','):
            lessons = []
        elif not os.path.exists(path):
            lessons = []
        else:
            sys.path.insert(0, HERE)
            lessons = importlib.import_module(g + '_layer').LESSONS
        seen = set(); funcs = []; ids = []
        for k, d in enumerate(lessons):
            i = d['id']
            if i in seen: errs.append(f'dup {i}')
            seen.add(i)
            if i not in L: errs.append(f'unknown lesson {i}'); continue
            les = L[i]
            if d.get('mid'):
                if not les.get('mid') or les['grade'] not in ('G7', 'G8', 'G9'): errs.append(f'{i}: mid lesson outside grades 7-9')
            elif 'پایه از صفر' not in les['title'] and not d.get('book') and not d.get('supp'): errs.append(f'{i}: not a «پایه از صفر» lesson')
            if d.get('supp') and (g not in SUPP_GROUPS and g not in SUPPW_GROUPS or les['grade'] not in ('G10', 'G11', 'G12')): errs.append(f'{i}: supp lesson outside grades 10-12')
            if (g in SUPPW_GROUPS) != bool(d.get('written')): errs.append(f'{i}: written flag must be set exactly in the suppw groups')
            if d.get('book') and les['grade'] not in ('G10', 'G11', 'G12'): errs.append(f'{i}: book lesson outside grades 10-12')
            nmap = {s['n']: idx for idx, s in enumerate(les['steps'])}
            ideas = []
            for (n, text, ex) in d['ideas']:
                if n and n not in nmap: errs.append(f'{i}: step {n} not in lesson')
                ideas.append((nmap.get(n, -1) if n else -1, text, ex))
            wt, wl = d['worked']
            dt, boxes, flow = d['diagram']
            rec = d['recall']
            # آموزش قرآن (mid_quran) فقط: متنِ بی‌آیه کم است، پس کف‌ها پایین‌تر: یادت باشه ۱–۴، یادآوری ≥۰ (برنامه بخشِ خالیِ یادآوری را نشان نمی‌دهد)، شکل ۱–۶ جعبه. بقیه بی‌تغییر.
            qr = g == 'mid_quran'
            rmin, remmin, bmin = (0, 1, 1) if qr else (3, 2, 3)
            if not (remmin <= len(d['remember']) <= 4): errs.append(f'{i}: remember count {len(d["remember"])}')
            if len(rec) < rmin: errs.append(f'{i}: recall < {rmin}')
            if not (bmin <= len(boxes) <= 6): errs.append(f'{i}: diagram boxes {len(boxes)}')
            for (qq, stem, ans, opts) in rec:
                if opts and ans not in opts: errs.append(f'{i}: recall answer not in options: {qq}')
                if opts and len(ans) > 12: errs.append(f'{i}: option answer too long for answer box: {ans}')
                if len(stem) > 22: errs.append(f'{i}: recall stem too long: {stem}')
                if opts and any(len(o) > 18 for o in opts): errs.append(f'{i}: option too long {opts}')
            alltext = d['intro'] + [t for _, t, e in d['ideas']] + [e for _, t, e in d['ideas']] + [wt] + wl + d['remember'] + [d['mistake'], dt] + [a for b in boxes for a in b] + [a for r in rec for a in r[:3]] + [o for r in rec for o in r[3]]
            for t in alltext:
                if any(is_emoji(c) for c in t): errs.append(f'{i}: emoji in {t[:30]}')
            for t in d['intro'] + d['remember'] + [x for _, a, b in d['ideas'] for x in (a, b)] + wl + [r[0] for r in rec] + [r[2] for r in rec]:
                if not t.strip(): errs.append(f'{i}: empty text')
            for t in alltext: arith_lint(t, i, errs)
            for (expr, exp) in d.get('chk', []):
                v = eval(expr, {'F': F})
                exp = eval(exp, {'F': F}) if isinstance(exp, str) else exp
                if F(v) != F(exp): errs.append(f'{i}: chk {expr} = {v} != {exp}')
            if d.get('mid'): BOOKC['mid:' + g] = BOOKC.get('mid:' + g, 0) + 1
            if d.get('supp'):
                bk = ('suppw:' if d.get('written') else 'supp:') + g
                BOOKC[bk] = BOOKC.get(bk, 0) + 1
            if d.get('book'): BOOKC[les['subject']] = BOOKC.get(les['subject'], 0) + 1
            fn = f'l{k}'
            ids.append(i)
            body = ['SimpleLessonLayer(', f'        lessonId = {q(i)},',
                    '        intro = listOf(' + ', '.join(q(s) for s in d['intro']) + '),',
                    '        ideas = listOf(' + ', '.join(f'SimpleIdea({q(t)}, {q(e)}, {n})' for n, t, e in ideas) + '),',
                    f'        workedTitle = {q(wt)},',
                    '        worked = listOf(' + ', '.join(q(s) for s in wl) + '),',
                    '        remember = listOf(' + ', '.join(q(s) for s in d['remember']) + '),',
                    f'        mistake = {q(d["mistake"])},',
                    f'        diagramTitle = {q(dt)},',
                    '        diagram = listOf(' + ', '.join(f'SimpleBox({q(a)}, {q(b)})' for a, b in boxes) + '),',
                    f'        diagramFlow = {"true" if flow else "false"},',
                    '        recall = listOf(' + ', '.join(f'SimpleRecall({q(a)}, {q(b)}, {q(c)}, listOf(' + ', '.join(q(o) for o in opts) + '))' for a, b, c, opts in rec) + ')',
                    '    )']
            funcs.append(f'    private fun {fn}() = ' + '\n'.join(body))
        counts[g] = len(ids)
        kt_src = ['package com.example.data.curriculum', '',
                  f'// تولیدشده از tools/simple_layer/{g}.py با gen.py — دستی ویرایش نکن.',
                  f'object SimpleLayerData1406_{kt} {{',
                  '    val ids: List<String> = listOf(' + ', '.join(q(i) for i in ids) + ')', '',
                  '    fun get(id: String): SimpleLessonLayer? = when (id) {']
        kt_src += [f'        {q(i)} -> l{k}()' for k, i in enumerate(ids)]
        kt_src += ['        else -> null', '    }', ''] + funcs + ['}', '']
        open(os.path.join(OUT, f'SimpleLayerData1406_{kt}.kt'), 'w').write('\n'.join(kt_src))
    for e in errs: print('ERROR', e)
    print('counts', counts, 'total', sum(counts.values()))
    print('book lessons', BOOKC)
    return 1 if errs else 0

if __name__ == '__main__':
    sys.exit(main(sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else None))
