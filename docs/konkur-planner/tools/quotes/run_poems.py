import sys, pickle, os, collections, random
from multiprocessing import Pool
sys.path.insert(0, os.path.dirname(__file__))
import poem_filter as P
QUICK = ['کوش','همت','صبر','شکیب','امید','نومید','دانش','آموز','آموخت','جهد','کاهل','تنبل','تن','سستی','فرصت','پایدار','استوار','استقامت','ثبات','سعی','تلاش','دانا','هنر','علم','رنج','عزم','اراده','پیروز','ظفر','کامیاب','کامران','اُمید']
def f(b):
    t = b['m1'] + ' ' + b['m2']
    if not any(q in t for q in QUICK): return None
    ok, sc, s = P.is_candidate(t, ' '.join(b['cat_path']) + ' ' + b['title'])
    if ok:
        b['score'] = sc; b['themes'] = s; return b
def run():
    cache = '/workspace/work/beyts.pkl'
    if os.path.exists(cache): B = pickle.load(open(cache, 'rb'))
    else:
        from ganjoor_beyts import beyts; B = beyts(); pickle.dump(B, open(cache, 'wb'))
    with Pool(os.cpu_count()) as p:
        good = [x for x in p.map(f, B, chunksize=2000) if x]
    return B, good
if __name__ == '__main__':
    B, good = run()
    pickle.dump(good, open('/workspace/work/poem_cands.pkl', 'wb'))
    print(len(B), len(good))
