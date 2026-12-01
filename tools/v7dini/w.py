import sys; from common import ayah
for spec in sys.argv[1:]:
    s,a=map(int,spec.split(':')); ws=ayah(s,a).split(' ')
    print(spec,' '.join(f'{i}:{w}' for i,w in enumerate(ws)))
