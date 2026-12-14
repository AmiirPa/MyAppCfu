"""Verify the WRITTEN layers suppw_<kind>_layer.py (grade 10–12 supplementary pages skipped by the extractive builder).

Usage: python3 suppw_verify.py <lessons.jsonl> [suppw_method suppw_workshop suppw_extra]
Written lines are not cut from the page, so the substring check of supp_verify.py does not apply. Instead:
  1. scope: Konkoor subject, grades 10–12, same kind as supp_build.kind_of, 'supp' and 'written' set, and NOT already
     layered by the extractive groups (supp_*), the textbook or «پایه از صفر» groups;
  2. facts: every number (Persian or Latin digits), every Latin word, and every «…» quote of 4+ words must occur in the
     same page's own app text (no invented numbers, dates, English words/pronunciations or quotations);
  3. Arabic: every word with harakat must occur verbatim in the page (check_arabic rule); دین و زندگی pages carry no
     harakat at all and no ﴿ ﴾ (verses are named only, never quoted);
  4. no emoji; arithmetic chains (gen.arith_lint and mid_verify.arith) must hold;
  5. each recall answer shares at least one content word with the page (answers come from the page).
"""
import importlib, json, re, sys, unicodedata
import mid_build as M
import mid_verify as V
import supp_build as S
import gen as G

KINDS = ('suppw_method', 'suppw_workshop', 'suppw_extra')
HAR = re.compile('[\u064B-\u0652\u0670]')
WORDRE = r'[\u0621-\u064A\u0671-\u06D3\u200c]{3,}'  # letters only (no digits or ، ؛ ؟)
STOP = set('این آن که را با از به در برای است هست یعنی یک هر چه چرا کدام چطور می‌شود نمی‌شود است. و یا اما ولی هم تا بعد اول دوم سوم'.split())


def N(t):
    t = unicodedata.normalize('NFD', t).replace('ي', 'ی').replace('ك', 'ک').replace('\u0640', '')
    return t


def flat(t):  # for quote comparison: no harakat, no ZWNJ/space differences
    t = HAR.sub('', N(t)).replace('\u200c', ' ')
    return re.sub(r'[\s.،,:؛]+', ' ', t).strip()


def nums(t):
    t = t.translate(str.maketrans('۰۱۲۳۴۵۶۷۸۹٫', '0123456789.'))
    t = re.sub(r'گام\s*\d+', '', t)
    return set(re.findall(r'\d+(?:\.\d+)?', t))


def main(dump, mods):
    L = {json.loads(l)['id']: json.loads(l) for l in open(dump)}
    taken = set()
    for g in list(G.GROUPS):
        if g in KINDS: continue
        try: taken |= {d['id'] for d in importlib.import_module(g + '_layer').LESSONS}
        except ModuleNotFoundError: pass
    bad = 0; seen = set(); low = []
    for mod in mods:
        lessons = importlib.import_module(mod + '_layer').LESSONS
        for d in lessons:
            i = d['id']; x = L.get(i)
            if x is None: bad += 1; print('UNKNOWN', i); continue
            if i in seen or i in taken: bad += 1; print('ALREADY LAYERED', i)
            seen.add(i)
            if (x['subject'] not in S.KONKOOR or x['grade'] not in ('G10', 'G11', 'G12') or 'supp' + S.kind_of(x)[4:] != mod.replace('suppw', 'supp')
                    or not d.get('supp') or not d.get('written')):
                bad += 1; print('OUT OF SCOPE', i, S.kind_of(x))
            raw = json.dumps(x, ensure_ascii=False)
            src_n = nums(raw); src_flat = flat(raw); src_N = N(raw)
            src_words = set(re.findall(WORDRE, HAR.sub('', N(raw))))
            dini = x['subject'] in S.NO_VERSE
            for t in V.texts(d):
                if any(M.is_emoji(c) for c in t): bad += 1; print('EMOJI', i, t[:40])
                if not t.strip() and t is not d['recall']: pass
                for n in nums(t) - src_n: bad += 1; print('NUMBER NOT IN PAGE', i, n, '|', t[:70])
                for w in set(re.findall(r'[A-Za-z][A-Za-z\'\-]*', t)):
                    if len(w) > 1 and w.lower() not in raw.lower(): bad += 1; print('LATIN NOT IN PAGE', i, w)
                for qt in re.findall(r'«([^»]+)»', t):
                    if len(qt.split()) >= 4 and flat(qt) not in src_flat: bad += 1; print('QUOTE NOT IN PAGE', i, qt[:70])
                if dini and (HAR.search(t) or '﴿' in t or '﴾' in t): bad += 1; print('VERSE/HARAKAT', i, t[:60])
                for w in set(re.findall(r'[\u0621-\u063A\u0641-\u064A\u064B-\u0652\u0670\u06A9\u06CC\u0640]+', t)):
                    if not HAR.search(re.sub('[\u064B\u0650]$', '', w)): continue  # Persian «مثلاً» / ezafe «راهِ»
                    if HAR.search(w) and len(N(w)) >= 3 and N(w) not in src_N: bad += 1; print('HARAKAT WORD NOT IN PAGE', i, w)
                for e in V.arith(t): bad += 1; print('ARITH', i, e)
                errs = []; G.arith_lint(t, i, errs)
                for e in errs: bad += 1; print('ARITH', e)
            for r in d['recall']:
                ws = [w for w in re.findall(WORDRE, HAR.sub('', N(r[2]))) if w not in STOP]
                hit = [w for w in ws if w in src_words]
                if ws and not hit: bad += 1; print('RECALL ANSWER NOT FROM PAGE', i, r[2][:60])
                elif ws and len(hit) / len(ws) < 0.5: low.append((i, r[2][:60]))
        print(mod, 'lessons', len(lessons))
    for i, a in low: print('note: recall answer mostly in new words (review):', i, '|', a)
    print('suppw verify done; problems:', bad)
    return 1 if bad else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1], sys.argv[2:] or list(KINDS)))
