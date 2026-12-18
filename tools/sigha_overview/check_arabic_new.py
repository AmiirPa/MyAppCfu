"""Every harakat Arabic word in the new UI files must occur in the app's lesson text (dump) or in the user-approved text."""
import json, os, re, sys, unicodedata
def N(t): return unicodedata.normalize('NFD', t).replace('ي', 'ی').replace('ك', 'ک').replace('\u0640', '')
dump = os.environ.get('LESSON_DUMP', 'lessons.jsonl')  # lesson-gaps-dump artifact
L = [json.loads(l) for l in open(dump)]
src = N(''.join(json.dumps(x, ensure_ascii=False) for x in L if x.get('subject') == 'arabic' or str(x.get('id','')).startswith(('arabic', 'ar1406'))))
appr = N(open(os.environ.get('APPROVED_TEXT', 'approved_text.md'), encoding='utf-8').read())
HAR = re.compile('[\u064B-\u0652\u0670]')
for f in sys.argv[1:]:
    s = open(f, encoding='utf-8').read()
    s = '\n'.join(l for l in s.split('\n') if not l.strip().startswith(('//', '*', '/*', '/**')))
    miss, appr_only = set(), set()
    for w in set(re.findall(r'[\u0621-\u063A\u0641-\u064A\u064B-\u0652\u0670\u06A9\u06CC\u0640]+', s)):
        if not HAR.search(w): continue
        w2 = N(w)
        if w2 in src: continue
        (appr_only if w2 in appr else miss).add(w)
    print(f.split('/')[-1], 'approved-text-only:', sorted(appr_only), 'MISSING:', sorted(miss))
