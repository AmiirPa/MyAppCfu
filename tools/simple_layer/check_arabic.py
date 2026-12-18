"""Every Arabic word with harakat in the simple layer must appear verbatim in the same lesson's app text (or the app's foundation lessons)."""
import json, re, sys, importlib, unicodedata
def N(t): return unicodedata.normalize('NFD', t).replace('ي', 'ی').replace('ك', 'ک').replace('\u0640', '')
sys.path.insert(0, '.')
dump = sys.argv[1]
L = {json.loads(l)['id']: json.loads(l) for l in open(dump)}
if len(sys.argv) > 2:  # middle-lessons.jsonl (پایهٔ ۷ تا ۹)
    L.update({json.loads(l)['id']: json.loads(l) for l in open(sys.argv[2])})
MODS = ['arabic_layer', 'dini_layer', 'farhangian_layer'] + [m for m in (sys.argv[3].split(',') if len(sys.argv) > 3 else [])]
HAR = re.compile('[\u064B-\u0652\u0670]')
def text(x): return json.dumps(x, ensure_ascii=False)
allzero = N(''.join(text(v) for k, v in L.items() if k.startswith('arabic0')))
bad = 0
for mod in MODS:
    for d in importlib.import_module(mod).LESSONS:
        src = N(text(L[d['id']]))
        own = text({k: v for k, v in d.items() if k not in ('id', 'book', 'mid')})
        for w in set(re.findall(r'[\u0621-\u063A\u0641-\u064A\u064B-\u0652\u0670\u06A9\u06CC\u0640]+', own)):
            if not HAR.search(w): continue
            w2 = N(w)
            if len(w2) < 3: continue
            if w2 not in src and w2 not in allzero:
                bad += 1; print('NOT IN LESSON', d['id'], w)
print('arabic word check done; missing:', bad)
