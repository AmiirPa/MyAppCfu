"""«کلمه‌های تازه»: واژه‌نامهٔ مبتدی برای لایهٔ «خیلی ساده» (افزوده؛ هیچ متن درس یا لایه‌ای تغییر نمی‌کند).

منبع: tools/simple_layer/glossary/<dict>.py — هر فایل TERMS = [T(...), ...]
خروجی: app/src/main/java/com/example/data/curriculum/SimpleGlossaryData1406_<Dict>.kt و SimpleGlossaryIndex1406.kt
تطبیق در زمان اجرا (SimpleGlossary1406.kt) با همین قاعده‌ها انجام می‌شود، پس برای هر لایهٔ تازه (مثلاً شاخهٔ sl-supp) هم کار می‌کند.

Usage: python3 glossary_gen.py <lessons.jsonl> <middle-lessons.jsonl> <simple-layer.jsonl> [report.tsv]
  - قاعدهٔ کاربر (۱۴۰۵/۰۹/۲۳): «چک کن با کتاب، از خودت هیچ چیزی رو ننویس». فقط کلمه‌های sourced=True نمایش داده می‌شوند و
    هر متن نمایشی‌شان باید عیناً در متن درسِ منبع پیدا شود (ردیابی‌پذیر):
      «یعنی چه؟» ⊂ quote ⊂ متن درس src؛ «کجا به کارش می‌بری؟» = «در درس «عنوان درس src» آمده است.»؛
      جملهٔ مثال ⊂ متن درس ex_src و واژهٔ مثال ⊂ جملهٔ مثال؛ «با این قاطی نکن» ⊂ متن درس c_src.
    (مقایسه پس از حذف ایموجی/«**»/فاصله‌های اضافه و یکسان‌سازی ی/ک و حرکه‌ها.)
  - lint: هر مثال یک واژه است و عیناً در متن برنامه (درس یا لایه) هست؛ متن توضیح‌ها بی‌حرکه‌گذاری عربی (جز یک حرف/نشانه)؛ بی‌ایموجی
  - شبیه‌سازی همان تطبیق Kotlin روی همهٔ لایه‌ها و گزارش پوشش
"""
import importlib, json, os, re, sys, unicodedata, collections

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '../../app/src/main/java/com/example/data/curriculum')
sys.path.insert(0, HERE)

# فرهنگ‌ها به ترتیب نمایش (کلمه‌های پایه‌تر اول)؛ نام فایل -> نام شیء Kotlin
DICTS = collections.OrderedDict([
    ('quran', 'Quran'), ('arabic', 'Arabic'), ('dini', 'Dini'), ('math', 'Math'), ('farsi', 'Farsi'), ('english', 'English'),
    ('philosophy', 'Philosophy'), ('sociology', 'Sociology'), ('economics', 'Economics'), ('history', 'History'),
    ('geography', 'Geography'), ('psychology', 'Psychology'), ('science', 'Science'), ('tafakkor', 'Tafakkor'),
    ('karfan', 'Karfan'), ('honar', 'Honar'), ('defa', 'Defa'), ('general', 'General'),
])
# موضوع درس (normalizedSubjectId برای پایهٔ ۱۰–۱۲ و پایه از صفر، subjectId برای ۷–۹) -> فرهنگ‌ها
SUBJECT_DICTS = {
    'quran': ['quran', 'arabic'], 'arabic': ['arabic'], 'dini': ['dini'], 'payam': ['dini'],
    'math': ['math'], 'farsi': ['farsi'], 'fonoon': ['farsi'], 'negaresh': ['farsi'], 'english': ['english'],
    'philosophy': ['philosophy'], 'sociology': ['sociology'], 'economics': ['economics'], 'history': ['history'],
    'geography': ['geography'], 'psychology': ['psychology'], 'social_studies': ['history', 'geography', 'sociology', 'economics'],
    'science': ['science'], 'tafakkor': ['tafakkor'], 'karfan': ['karfan'], 'honar': ['honar'], 'defa': ['defa'],
    'farhangian': ['psychology', 'sociology'],
    # صفحه‌های تکمیلی پایهٔ ۱۰–۱۲ (sl-supp)
    'social_identity': ['sociology', 'history'], 'media_environment': ['sociology', 'science'], 'general_humanities': ['psychology', 'science'],
    'study_methods': [],
}
# اگر شناسهٔ درس این تکه را داشت، این فرهنگ‌ها هم (قرآنِ درس دینی یا تمرین ترکیبی)
ID_DICTS = [('quran', ['quran']), ('arabic', ['arabic']), ('english', ['english']), ('math', ['math']), ('farsi', ['farsi']),
            ('science', ['science']), ('honar', ['honar']), ('karfan', ['karfan']), ('tafakkor', ['tafakkor']), ('payam', ['dini'])]
ALWAYS = ['general']
SUFFIX = '(?:[\\s\u200c]?(?:ها|های|ی|ای|ات))?'
LET = 'A-Za-z\u0621-\u064A\u0671-\u06D3\u06FA-\u06FF\u200c'  # نیم‌فاصله هم جزو کلمه است: «جمع‌بندی» ≠ «جمع»
HAR = re.compile('[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]')


def norm(s):
    s = s.replace('ي', 'ی').replace('ك', 'ک').replace('ى', 'ی').replace('ۀ', 'ه').replace('\u200f', '').replace('\u200e', '')
    return HAR.sub('', s).lower()


def pattern(alts):
    a = sorted({norm(x) for x in alts}, key=len, reverse=True)
    return '(?<![' + LET + '])(?:' + '|'.join(re.escape(x).replace('\\ ', ' ') for x in a) + ')' + SUFFIX + '(?![' + LET + '])'


def dicts_for(subject, lid):
    out = list(SUBJECT_DICTS.get(subject, []))
    for frag, ds in ID_DICTS:
        if frag in lid: out += ds
    out += ALWAYS
    seen = []
    for d in DICTS:  # ترتیب ثابت
        if d in out and d not in seen: seen.append(d)
    return seen


def layer_text(s):
    t = s['intro'] + [i['t'] for i in s['ideas']] + [i['e'] for i in s['ideas']] + [s['workedTitle']] + s['worked'] + s['remember']
    t += [s['mistake'], s['diagramTitle']] + [a for b in s['diagram'] for a in b] + [a for r in s['recall'] for a in r[:3]] + [o for r in s['recall'] for o in r[3]]
    return '\n'.join(t)


def lesson_text(x):
    p = [x['title'], x['subtitle'], x['why']] + [st['t'] + '\n' + st['x'] + '\n' + st.get('d', '') + '\n' + st.get('m', '') for st in x['steps']] + x['formulas']
    p += [e['q'] + '\n' + e['s'] + '\n' + e['t'] for e in x['examples']]
    m = x['mini']; p += [m['q'], m['e']] + m['o']
    return '\n'.join(p)


def full_text(x):
    """همهٔ متن نمایشی یک درس (همان بخش‌هایی که منبع «کلمه‌های تازه» از آن‌ها برداشته می‌شود)."""
    p = [x['title'], x['subtitle'], x['why']] + [st[k] for st in x['steps'] for k in ('t', 'x', 'd', 'm') if st.get(k)] + x['formulas']
    p += [e[k] for e in x['examples'] for k in ('q', 's', 't')] + [x['mini']['e']] + (x.get('keyPoints') or []) + (x.get('traps') or [])
    p += [f'{a}: {b}' for a, b in (x.get('glossary') or [])]
    return '\n'.join(p)


def strip_emoji(s):
    return re.sub(r'\s+', ' ', ''.join(c for c in s if not is_emoji(c))).strip()


def canon(s):
    return re.sub(r'\s+', ' ', norm(strip_emoji(s).replace('**', ''))).strip()


def _hw(w):
    w = w.replace('\u0654', '').rstrip('\u0650')
    w = re.sub('\u064B$', '', w)
    return bool(HAR.search(w)) and len(HAR.sub('', w).strip('،,.:()«»')) > 1


def safe_title(x):
    """عنوان درس برای «کجا به کارش می‌بری؟»؛ تکه‌ای از عنوان که دو واژهٔ حرکه‌دار (عبارت عربی/آیه) دارد کنار گذاشته می‌شود."""
    t = strip_emoji(x['title'])
    parts = []
    for i, p in enumerate(re.split(r'\s+—\s+', t)):
        if sum(_hw(w) for w in p.split()) < 2: parts.append(p.strip())
        elif i == 0 and ':' in p and sum(_hw(w) for w in p.split(':')[0].split()) < 2: parts.append(p.split(':')[0].strip())
    return ' — '.join(parts).strip(' «»') or strip_emoji(x.get('bookTitle') or '')


def why_of(x):
    return f'این کلمه در این درس آمده است: {safe_title(x)}'


def esc(s): return s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$').replace('\n', '\\n')
def q(s): return '"' + esc(s) + '"'


def is_emoji(ch):
    o = ord(ch)
    return (0x1F000 <= o <= 0x1FAFF) or (0x2600 <= o <= 0x27BF) or o in (0xFE0F, 0x200D, 0x20E3) or (0x2B00 <= o <= 0x2BFF)


def N(t): return unicodedata.normalize('NFD', t).replace('ي', 'ی').replace('ك', 'ک').replace('\u0640', '')


AR_WORD = re.compile(r'[\u0621-\u063A\u0641-\u064A\u064B-\u0652\u0670\u06A9\u06CC\u0640]+')


def trace(t, where, L, errs):
    """ردیابی: هر متن نمایشی یک کلمهٔ sourced باید عیناً از متن درس منبع آمده باشد."""
    x = L.get(t['src'])
    if not t['src'] or x is None: errs.append(f'{where}: sourced but src lesson missing «{t["src"]}»'); return
    if not t['quote'].strip() or not t['src_label'].strip(): errs.append(f'{where}: empty quote/src_label'); return
    ft = canon(full_text(x))
    if canon(t['quote']) not in ft: errs.append(f'{where}: quote not in lesson {t["src"]}')
    if canon(t['m']) not in canon(t['quote']): errs.append(f'{where}: meaning not taken from quote')
    if t['w'] != why_of(x): errs.append(f'{where}: why is not the source lesson line')
    for w, note in t['ex']:
        y = L.get(t['ex_src'])
        if y is None or canon(note) not in canon(full_text(y)): errs.append(f'{where}: example sentence not in lesson {t["ex_src"]}')
        if canon(w) not in canon(note): errs.append(f'{where}: example word not in its sentence')
    if t['c']:
        y = L.get(t['c_src'])
        if y is None or canon(t['c']) not in canon(full_text(y)): errs.append(f'{where}: confuse line not in lesson {t["c_src"]}')


def shown(terms):
    """فقط کلمه‌هایی که منبع درسی دارند نمایش داده می‌شوند."""
    return [t for t in terms if t['sourced']]


def load():
    D = collections.OrderedDict()
    for d in DICTS:
        p = os.path.join(HERE, 'glossary', d + '.py')
        D[d] = importlib.import_module('glossary.' + d).TERMS if os.path.exists(p) else []
    return D


def main(les_path, mid_path, layer_path, report=None):
    L = {}
    for f in (les_path, mid_path):
        for line in open(f):
            x = json.loads(line); L[x['id']] = x
    S = [json.loads(l) for l in open(layer_path)]
    app_all = N('\n'.join(lesson_text(x) + '\n' + full_text(x) for x in L.values()) + '\n' + '\n'.join(layer_text(s) for s in S))
    TOK = set(re.findall('[\\w\u064B-\u065F\u0670\u200c\u0640٫/.]+', app_all)) | set(re.findall('[\\w\u064B-\u065F\u0670\u0640]+', app_all))  # مثال باید یک واژهٔ کامل در متن برنامه باشد
    D = load(); errs = []
    seen_terms = {}
    for d, terms in D.items():
        names = set()
        for t in terms:
            where = f'{d}:{t["t"]}'
            if t['t'] in names: errs.append(f'dup term {where}')
            names.add(t['t'])
            for k in ('m', 'w'):
                if not t[k].strip(): errs.append(f'{where}: empty {k}')
            if t['sourced']:
                trace(t, where, L, errs)
            elif not t['ex']: errs.append(f'{where}: no example')
            for w, note in t['ex']:
                if ' ' in w.strip() or not w.strip(): errs.append(f'{where}: example not one word «{w}»')
                if N(w) not in TOK: errs.append(f'{where}: example «{w}» not a whole word in app text')
            texts = [t['t'], t['m'], t['w'], t.get('c', ''), t.get('src_label', '')] + [n for _, n in t['ex']]
            for x in texts:
                if any(is_emoji(c) for c in x): errs.append(f'{where}: emoji')
                for aw in AR_WORD.findall(x):
                    aw2 = re.sub('\u064B$', '', aw.rstrip('\u0650'))  # «مثلاً»، «حرفِ»: تنوین قید فارسی و کسرهٔ اضافه
                    if HAR.search(aw2) and len(HAR.sub('', aw2)) > 1 and N(aw2) not in app_all:
                        errs.append(f'{where}: harakat word not in app text «{aw}»')
                for qt in re.findall(r'«([^»]*)»', x):  # نگهبان آیه: هیچ نقل‌قول دو واژه‌ایِ حرکه‌دار
                    if sum(1 for w in qt.split() if HAR.search(re.sub('\u064B$', '', w.rstrip('\u0650'))) and len(HAR.sub('', w).strip('،,.')) > 1) >= 2:
                        errs.append(f'{where}: multi-word harakat quote «{qt}»')
            try: re.compile(pattern(t['alts']))
            except re.error as e: errs.append(f'{where}: bad pattern {e}')
            for a in t['alts']:
                if len(norm(a).strip('«»')) < 2: errs.append(f'{where}: alt too short «{a}»')
    # Kotlin
    for d, kt in DICTS.items():
        body = []
        for t in shown(D[d]):
            ex = ', '.join(f'SimpleTermExample({q(w)}, {q(n)})' for w, n in t['ex'])
            body.append(f'        SimpleTerm({q(t["t"])}, listOf({", ".join(q(a) for a in t["alts"])}), {q(t["m"])}, {q(t["w"])}, listOf({ex}), {q(t.get("c", ""))}, {q(t["src_label"])}, {q(t["src"])})')
        src = ['package com.example.data.curriculum', '', f'// تولیدشده از tools/simple_layer/glossary/{d}.py با glossary_gen.py — دستی ویرایش نکن.',
               f'object SimpleGlossaryData1406_{kt} {{', '    val terms: List<SimpleTerm> by lazy { build() }', '',
               '    private fun build(): List<SimpleTerm> = listOf(', ',\n'.join(body), '    )', '}', '']
        open(os.path.join(OUT, f'SimpleGlossaryData1406_{kt}.kt'), 'w').write('\n'.join(src))
    idx = ['package com.example.data.curriculum', '', '// تولیدشده با tools/simple_layer/glossary_gen.py — دستی ویرایش نکن.', 'object SimpleGlossaryIndex1406 {',
           '    /** فرهنگ‌ها به ترتیب نمایش. */',
           '    val dicts: List<Pair<String, () -> List<SimpleTerm>>> = listOf(' + ', '.join(f'{q(d)} to {{ SimpleGlossaryData1406_{kt}.terms }}' for d, kt in DICTS.items()) + ')',
           '    val subjectDicts: Map<String, List<String>> = mapOf(' + ', '.join(f'{q(k)} to listOf({", ".join(q(x) for x in v)})' for k, v in SUBJECT_DICTS.items()) + ')',
           '    val idDicts: List<Pair<String, List<String>>> = listOf(' + ', '.join(f'{q(k)} to listOf({", ".join(q(x) for x in v)})' for k, v in ID_DICTS) + ')',
           '    val always: List<String> = listOf(' + ', '.join(q(x) for x in ALWAYS) + ')', '}', '']
    open(os.path.join(OUT, 'SimpleGlossaryIndex1406.kt'), 'w').write('\n'.join(idx))
    # شبیه‌سازی تطبیق
    pats = {d: [(t, re.compile(pattern(t['alts']))) for t in shown(D[d])] for d in D}
    rows = []; per = collections.Counter(); has = collections.Counter(); out = {}
    for s in S:
        x = L.get(s['id']); subj = x['subject'] if x else '?'
        txt = norm(layer_text(s)); own = N(layer_text(s) + '\n' + (lesson_text(x) if x else ''))
        ds = dicts_for(subj, s['id']); fnd = []; text = txt
        main = (SUBJECT_DICTS.get(subj) or [None])[0]
        for rnd in range(4):  # همان SimpleGlossary1406.find: کلمهٔ موضوعیِ داخل «یعنی چه؟» کلمه‌های پیداشده هم
            added = []
            for d in ds:
                if rnd > 0 and d != main: continue
                for t, p in pats[d]:
                    if t['t'] in fnd: continue
                    if p.search(text): fnd.append(t['t']); added.append(t)
            if not added: break
            text = norm('\n'.join(t['m'] for t in added))
        allt = []; names = set()
        for d in ds:
            for t, p in pats[d]:
                if t['t'] in fnd and t['t'] not in names: names.add(t['t']); allt.append((d, t, p))
        def pos(p):
            m = p.search(txt); return m.start() if m else 10 ** 9
        allt.sort(key=lambda x: (2 if x[0] in ALWAYS else (1 if pos(x[2]) == 10 ** 9 else 0), pos(x[2])))  # stable، مثل sortedWith در Kotlin
        found = [(t['t'], next((w for w, _ in t['ex'] if N(w) in own), t['ex'][0][0] if t['ex'] else '')) for d, t, p in allt]
        out[s['id']] = found
        per[subj] += 1; has[subj] += bool(found)
        rows.append((s['id'], subj, len(found), '، '.join(a for a, _ in found)))
    if report:
        with open(report, 'w') as f:
            for r in rows: f.write('\t'.join(map(str, r)) + '\n')
        json.dump(out, open(report + '.json', 'w'), ensure_ascii=False)
    for e in errs: print('ERROR', e)
    print('terms', {d: len(v) for d, v in D.items()}, 'total', sum(len(v) for v in D.values()))
    print('shown (sourced)', {d: len(shown(v)) for d, v in D.items()}, 'total', sum(len(shown(v)) for v in D.values()))
    print('lessons with section per subject:', {k: f'{has[k]}/{per[k]}' for k in sorted(per)})
    return 1 if errs else 0


if __name__ == '__main__':
    sys.exit(main(*sys.argv[1:5]))
