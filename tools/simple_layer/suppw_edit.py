"""Apply source-map edits to suppw_src/<kind>.txt: lines of 'OLD ==> NEW' in an edits file.
NEW empty -> drop the clause (and the whole line if nothing is left). DROPLINE: OLD -> drop the whole line containing OLD."""
import re, sys
src, edits = sys.argv[1], sys.argv[2]
t = open(src, encoding='utf-8').read()
miss = 0
for raw in open(edits, encoding='utf-8'):
    raw = raw.rstrip('\n')
    if not raw.strip() or raw.startswith('#'): continue
    if raw.startswith('DROPLINE: '):
        old = raw[10:]
        lines = t.split('\n'); hit = [i for i, l in enumerate(lines) if old in l]
        if len(hit) != 1: print('DROPLINE match', len(hit), old[:60]); miss += 1; continue
        del lines[hit[0]]; t = '\n'.join(lines); continue
    old, _, new = raw.partition(' ==> ')
    n = t.count(old)
    if n != 1: print('match', n, old[:70]); miss += 1; continue
    t = t.replace(old, new)
# tidy dropped clauses
t = re.sub(r'؛\s*؛', '؛', t); t = re.sub(r'(:\s*)؛\s*', r'\1', t); t = re.sub(r'؛\s*(\|\||$)', r' \1', t, flags=re.M)
t = re.sub(r'^(\w+\d*):\s*(\|\|)?\s*$\n', '', t, flags=re.M)
open(src, 'w', encoding='utf-8').write(t)
print('edits done; misses', miss)
