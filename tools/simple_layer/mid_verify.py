"""Verify mid_<subject>_layer.py: every line comes from the same lesson's own app text, and word/symbol arithmetic holds.

Usage: python3 mid_verify.py <middle-lessons.jsonl> mid_math [mid_arabic ...]
Checks:
  1. extractive: each text (frame words removed) is a substring of the lesson's own cleaned text
     (for payam/quran the «آیه «…»» → «آیه» substitution is applied to the source as well);
  2. arithmetic written in words or symbols with Persian digits («۳ ضرب در ۱۲۰۰ می‌شود ۳۶۰۰», «۵ + ۳ = ۸»);
  3. no harakat at all in payam layers (verses are named only); quran layers pass mid_quran_build.quran_ok
     (only single quoted example words found verbatim in the lesson, never a verse or a two-word Arabic phrase); no emoji.
"""
import importlib, json, re, sys
from fractions import Fraction as F
import mid_build as M
import mid_quran_build as QB  # آموزش قرآن: متن مبدأ و نگهبان آیه از سازندهٔ همان گروه

FA = str.maketrans('۰۱۲۳۴۵۶۷۸۹٫', '0123456789.')
NUM = r'(-?[0-9]+(?:\.[0-9]+)?)'
OPS = {'ضرب در': lambda a, b: a * b, 'برابر': None, 'به‌علاوه': lambda a, b: a + b, 'به علاوه': lambda a, b: a + b,
       'منهای': lambda a, b: a - b, 'تقسیم بر': lambda a, b: a / b if b else None}
OPR = r'(?:ضرب در|به‌علاوه|به علاوه|منهای|تقسیم بر)'
WORD = re.compile(r'(?<![0-9.])(?<!ضرب در )(?<!به‌علاوه )(?<!منهای )(?<!تقسیم بر )' + NUM + r'((?:\s*' + OPR + r'\s*-?[0-9]+(?:\.[0-9]+)?)+)\s*(?:می‌شود|برابر است با|که برابر|برابر|=)\s*،?\s*(?:یعنی\s*)?' + NUM + r'(?![0-9./])(?!\s*' + OPR + r')(?!\s*و\s)(?!\s*(?:با|و) باقی)')


def src_text(x, subj):
    parts = [x['title'], x['subtitle'], x['why']] + [s['t'] + '\n' + s['x'] for s in x['steps']] + x['formulas']
    parts += [e['q'] + '\n' + e['s'] + '\n' + e['t'] for e in x['examples']]
    m = x['mini']; parts += [m['q'], m['e']] + m['o']
    t = M.clean(' '.join(M.clean(l) for p in parts for l in p.split('\n')))
    if subj in M.NO_VERSE:
        t = re.sub(r'آیه(ٔ)?\s*«[^»]*[\u064B-\u0652\u0670][^»]*»', 'آیه', t)
    return re.sub(r'\s+', ' ', t)


def strip_frame(s):
    for p in ('مثال گام‌به‌گام: ', 'جواب: '):
        if s.startswith(p): s = s[len(p):]
    s = re.sub(r'^گام [۰-۹]+( — )?', '', s)
    m = re.fullmatch(r'«(.+)» یعنی چه؟', s)
    if m: s = m.group(1)
    return s.rstrip('.…').strip()


def texts(d):
    out = list(d['intro']) + [a for _, t, e in d['ideas'] for a in (t, e)]
    out += [d['worked'][0]] + d['worked'][1] + d['remember'] + [d['mistake']]
    out += [a for b in d['diagram'][1] for a in b]
    out += [a for r in d['recall'] for a in (r[0], r[2])] + [o for r in d['recall'] for o in r[3]]
    return out


def arith(t):
    errs = []
    u = re.sub(r'منفی\s*(?=[0-9])', '-', t.translate(FA))
    for m in WORD.finditer(u):
        toks = re.findall(OPR + r'|-?[0-9]+(?:\.[0-9]+)?', m.group(2))
        expr = m.group(1) + ''.join({'ضرب در': '*', 'به‌علاوه': '+', 'به علاوه': '+', 'منهای': '-', 'تقسیم بر': '/'}.get(t, f'F("{t}")' if t[0] != '-' else f'(F("{t}"))') for t in toks)
        expr = re.sub(r'^(-?[0-9.]+)', r'F("\1")', expr)
        try: v = eval(expr, {'F': F})
        except ZeroDivisionError: continue
        if v != F(m.group(3)): errs.append(m.group(0) + ' -> ' + str(v))
    return errs


def main(dump, mods):
    L = {json.loads(l)['id']: json.loads(l) for l in open(dump)}
    bad = 0; nchk = 0
    for mod in mods:
        lessons = importlib.import_module(mod + '_layer').LESSONS
        for d in lessons:
            x = L[d['id']]; subj = x['subject']
            src = QB.src_text(x) if subj == 'quran' else src_text(x, subj)
            for t in texts(d):
                if any(M.is_emoji(c) for c in t): bad += 1; print('EMOJI', d['id'], t[:40])
                core = strip_frame(t)
                if subj == 'quran':
                    # قرآن: فقط واژهٔ تکِ مثالیِ داخل «…» که عیناً در درس هست؛ هیچ عبارت دوواژه‌ای، هیچ آیه، هیچ حروف مقطعه
                    if core and not QB.quran_ok(core, src): bad += 1; print('VERSE', d['id'], t[:60])  # پس از برداشتن واژه‌های قاب («جواب: »)
                elif subj in M.NO_VERSE and M.HAR.search(t): bad += 1; print('HARAKAT', d['id'], t[:60])
                # clauses may be joined from one sentence; check each ;-piece
                for piece in re.split(r'؛\s*', core):
                    piece = piece.strip().rstrip('.').strip()
                    if len(piece) < 4: continue
                    if piece not in src: bad += 1; print('NOT IN LESSON', d['id'], '|', piece[:90])
                for e in arith(t): bad += 1; print('ARITH', d['id'], e)
                nchk += len(WORD.findall(re.sub(r'منفی\s*(?=[0-9])', '-', t.translate(FA))))
            for r in d['recall']:
                q2 = re.sub(r'منفی\s*(?=[0-9])', '-', r[0].translate(FA)); a2 = re.sub(r'منفی\s*(?=[0-9])', '-', r[2].translate(FA)).strip()
                mq = re.fullmatch(r'\s*' + NUM + r'((?:\s*' + OPR + r'\s*-?[0-9]+(?:\.[0-9]+)?)+)\s*چند(?: است| می‌شود)?؟', q2)
                if mq and re.fullmatch(r'(?:مثبت\s*)?-?[0-9]+(?:\.[0-9]+)?', a2):
                    nchk += 1
                    if arith(mq.group(1) + mq.group(2) + ' می‌شود ' + a2.replace('مثبت', '').strip()): bad += 1; print('RECALL ARITH', d['id'], r[0], r[2])
        print(mod, 'lessons', len(lessons))
    print('verify done; problems:', bad, '; word-arithmetic statements checked:', nchk)
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1], sys.argv[2:]))
