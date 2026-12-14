"""Build suppw_<kind>_layer.py from suppw_src/<kind>.txt: the WRITTEN «خیلی ساده» layer for the grade 10–12
supplementary pages that the extractive builder (supp_build.py) had to skip because their own text could not fill the card.

These layers are written by hand in very plain Persian (user-approved 2026-12-14): every line restates a fact of the same
page (or the textbook meaning of a term the page uses) and explains each term for a total beginner. They are marked
'written': True and live in their own groups (suppw_method / suppw_workshop / suppw_extra), so they are never mixed up
with the cut-only groups. Checked by suppw_verify.py (numbers, Latin words, long quotes and harakat words must come from
the page itself; no verse text or harakat on دین و زندگی pages; no emoji; arithmetic) and gen.py.

Source format (one block per lesson, blank lines ignored):
  @ <lesson id>
  I: intro line                      (2–3)
  D<n>: idea text || example         (<n> = the page's step number, 0 = whole page)
  WT: worked-example title
  W: worked line                     (2–4)
  R: «یادت باشه» line                (2–4)
  M: common mistake
  GT: diagram title     [GF: 0 for a non-flow diagram]
  G: box label || box text           (3–6)
  Q: recall question || answer       (≥3, answerable from the page)
Source rule (user, 2026-12-14 19:23, «چک کن با کتاب، از خودت هیچ چیزی رو ننویس»): every clause must come from one
sentence of the page's own app text (suppw_sourcemap.check). Unsourced lines are dropped here, never shipped; a page that
then cannot fill the card (intro, one idea, 2 «یادت باشه», 3 diagram boxes, 3 recall cards) gets no layer and is listed in
suppw_src/skipped.tsv. The full line -> source sentence map is written to suppw_src/sourcemap_<kind>.tsv.
Usage: python3 suppw_build.py <lessons.jsonl> [kind ...]
"""
import os, pprint, sys

HERE = os.path.dirname(os.path.abspath(__file__))
KINDS = ('suppw_method', 'suppw_workshop', 'suppw_extra')


def parse(path):
    out = []; d = None
    for raw in open(path, encoding='utf-8'):
        line = raw.strip()
        if not line or line.startswith('#'): continue
        if line.startswith('@'):
            d = {'id': line[1:].strip(), 'supp': True, 'written': True, 'intro': [], 'ideas': [], 'worked': ['', []],
                 'remember': [], 'mistake': '', 'diagram': ['', [], True], 'recall': [], 'chk': []}
            out.append(d); continue
        tag, _, val = line.partition(':'); val = val.strip()
        two = [p.strip() for p in val.split('||')]
        if tag == 'I': d['intro'].append(val)
        elif tag.startswith('D') and tag[1:].isdigit(): d['ideas'].append((int(tag[1:]), two[0], two[1]))
        elif tag == 'WT': d['worked'][0] = val
        elif tag == 'W': d['worked'][1].append(val)
        elif tag == 'R': d['remember'].append(val)
        elif tag == 'M': d['mistake'] = val
        elif tag == 'GT': d['diagram'][0] = val
        elif tag == 'GF': d['diagram'][2] = val != '0'
        elif tag == 'G': d['diagram'][1].append((two[0], two[1]))
        elif tag == 'Q': d['recall'].append((two[0], '', two[1], []))
        elif tag == 'CHK': d['chk'].append(tuple(p.strip() for p in val.split('==')))
        else: raise SystemExit(f'bad tag {tag!r} in {d and d["id"]}: {line[:60]}')
    for d in out:
        d['worked'] = tuple(d['worked']); d['diagram'] = tuple(d['diagram'])
        for k, t, e in d['ideas']:
            if not e: raise SystemExit(f'{d["id"]}: idea without example: {t[:40]}')
    return out


def main(dump, kinds):
    import json
    import suppw_sourcemap as SM
    L = {json.loads(l)['id']: json.loads(l) for l in open(dump)}
    skipped = []
    for k in kinds:
        src = os.path.join(HERE, 'suppw_src', k + '.txt')
        lessons = []; rows = ['lesson\tpart\tlayer clause\tscore\tstatus\tsource sentence (page text in the app)']
        for d in (parse(src) if os.path.exists(src) else []):
            e, why, r = SM.sourced_layer(d, L[d['id']])
            rows += ['\t'.join(c.replace('\t', ' ').replace('\n', ' ') for c in row) for row in r]
            if e is None: skipped.append(f'{k}\t{d["id"]}\t' + '; '.join(why)); continue
            lessons.append(e)
        open(os.path.join(HERE, 'suppw_src', f'sourcemap_{k}.tsv'), 'w', encoding='utf-8').write('\n'.join(rows) + '\n')
        with open(os.path.join(HERE, k + '_layer.py'), 'w', encoding='utf-8') as f:
            f.write(f'# لایهٔ «خیلی ساده»ِ نوشته‌شده (written) برای صفحه‌های تکمیلی پایهٔ ۱۰ تا ۱۲ — {k}. تولیدشده از suppw_src/{k}.txt با suppw_build.py؛ دستی ویرایش نکن.\n')
            f.write('LESSONS = ' + pprint.pformat(lessons, width=160, sort_dicts=False) + '\n')
        print(k, len(lessons))
    open(os.path.join(HERE, 'suppw_src', 'skipped.tsv'), 'w', encoding='utf-8').write('kind\tlesson\treason\n' + '\n'.join(skipped) + '\n')
    print('skipped', len(skipped))


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2:] or KINDS)
