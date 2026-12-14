"""Verify supp_<kind>_layer.py (grade 10–12 supplementary pages): same checks as mid_verify.py.

Usage: python3 supp_verify.py <lessons.jsonl> supp_method [supp_workshop supp_extra]
  1. extractive: each text (fixed frame labels removed) is a substring of the same lesson's own cleaned app text
     (title, subtitle, why, steps, formulas, key points, examples, mini-check); for دین و زندگی the «آیهٔ «…»» → «آیه»
     substitution is applied to the source as well;
  2. arithmetic written in words or symbols with Persian digits (mid_verify.arith) and recall «… چند است؟» answers;
  3. no harakat at all in دین و زندگی layers (verses are named only); no emoji;
  4. only lessons in scope: Konkoor subjects, grades 10–12, not a textbook / «پایه از صفر» lesson already layered.
"""
import importlib, json, re, sys
import mid_build as M
import mid_verify as V
import supp_build as S


def src_text(x):
    parts = [x['title'], x['subtitle'], x['why']] + [s['t'] + '\n' + s['x'] for s in x['steps']] + x['formulas'] + x.get('keyPoints', [])
    parts += [e['q'] + '\n' + e['s'] + '\n' + e['t'] for e in x['examples']]
    m = x['mini']; parts += [m['q'], m['e']] + m['o']
    t = M.clean(' '.join(M.clean(l) for p in parts for l in p.split('\n')))
    if x['subject'] in S.NO_VERSE:
        t = re.sub(r'آیه(ٔ)?\s*«[^»]*[\u064B-\u0652\u0670][^»]*»', 'آیه', t)
    return re.sub(r'\s+', ' ', t)


def main(dump, mods):
    L = {json.loads(l)['id']: json.loads(l) for l in open(dump)}
    bad = 0; nchk = 0; seen = set()
    for mod in mods:
        lessons = importlib.import_module(mod + '_layer').LESSONS
        for d in lessons:
            x = L[d['id']]
            if d['id'] in seen: bad += 1; print('DUP', d['id'])
            seen.add(d['id'])
            if x['subject'] not in S.KONKOOR or x['grade'] not in ('G10', 'G11', 'G12') or S.kind_of(x) != mod or not d.get('supp'):
                bad += 1; print('OUT OF SCOPE', d['id'])
            src = src_text(x)
            for t in V.texts(d):
                if any(M.is_emoji(c) for c in t): bad += 1; print('EMOJI', d['id'], t[:40])
                if x['subject'] in S.NO_VERSE and M.HAR.search(t): bad += 1; print('HARAKAT', d['id'], t[:60])
                core = V.strip_frame(t)
                for piece in re.split(r'؛\s*', core):
                    piece = piece.strip().rstrip('.').strip()
                    if len(piece) < 4: continue
                    if piece not in src: bad += 1; print('NOT IN LESSON', d['id'], '|', piece[:90])
                for e in V.arith(t): bad += 1; print('ARITH', d['id'], e)
                nchk += len(V.WORD.findall(re.sub(r'منفی\s*(?=[0-9])', '-', t.translate(V.FA))))
            for r in d['recall']:
                q2 = re.sub(r'منفی\s*(?=[0-9])', '-', r[0].translate(V.FA)); a2 = re.sub(r'منفی\s*(?=[0-9])', '-', r[2].translate(V.FA)).strip()
                mq = re.fullmatch(r'\s*' + V.NUM + r'((?:\s*' + V.OPR + r'\s*-?[0-9]+(?:\.[0-9]+)?)+)\s*چند(?: است| می‌شود)?؟', q2)
                if mq and re.fullmatch(r'(?:مثبت\s*)?-?[0-9]+(?:\.[0-9]+)?', a2):
                    nchk += 1
                    if V.arith(mq.group(1) + mq.group(2) + ' می‌شود ' + a2.replace('مثبت', '').strip()): bad += 1; print('RECALL ARITH', d['id'], r[0], r[2])
        print(mod, 'lessons', len(lessons))
    print('verify done; problems:', bad, '; word-arithmetic statements checked:', nchk)
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1], sys.argv[2:]))
