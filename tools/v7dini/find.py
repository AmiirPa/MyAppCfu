import json,re,sys
d=json.load(open('quran-simple.json'))['data']['surahs']
H=re.compile(r'[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]')
def n(s):
    s=H.sub('',s); s=s.replace('ي','ی').replace('ى','ی').replace('ك','ک').replace('أ','ا').replace('إ','ا').replace('آ','ا').replace('ٱ','ا').replace('ة','ه').replace('ؤ','و').replace('ئ','ی')
    return re.sub(r'\s+',' ',s)
IDX=[(s['number'],a['numberInSurah'],n(a['text'])) for s in d for a in s['ayahs']]
for q in sys.argv[1:]:
    qq=n(q); hits=[(s,a) for s,a,t in IDX if qq in t]
    print(q,'->',hits[:8])
