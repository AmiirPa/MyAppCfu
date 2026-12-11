#!/usr/bin/env python3
"""v8 data alignment (audit_final_list_40 items 4, 5, 15, 16, 18, 22, 23, 24, 28).

Run from the repository root:  python3 tools/v8_align_data.py [data_dir]
Idempotent. Every change is a function below; nothing is invented:

* books.json  : adds «سلامت و بهداشت» grade 12 (salamat12) from the engine's built-in table of contents
                (StudyData.kt Salamat object: official book 112268, 14 lessons, start pages from the book's فهرست),
                so the coefficient-bearing subject has a book in the data (item 28).
* methods.json: ONE source of lesson minutes — every lesson's step minutes are rescaled so their sum equals
                books.json minutes_by_level for that lesson and level (largest-remainder rounding; items 5, 1).
                The 5′ «بازیابی پایانی» step is named as the end-of-session recall; the spaced reviews are separate
                blocks of the planner (item 18, `spaced_reviews_fa`). Lessons longer than one study day get
                `parts` (page ranges ≤ PART_MINUTES each; items 15, 16). Dev-machine paths removed (items 22, 23).
* methodology.json: the «۵-۶ دور» claim is replaced by the honest time rule (item 4).
* levels.json : doc path without /workspace (item 22).
* retake_rules.json: personal candidate data (name, birth date, GPA) removed from the bundled file (item 24).
"""
import json, math, os, sys

D = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), '..', 'data')
LEVELS = ["very_weak", "weak", "medium", "good", "excellent"]
PART_MINUTES = 60   # one part of a long lesson fits a school-day evening of the ramp (week-1 days are 40–90′)


def load(n):
    with open(os.path.join(D, n), encoding='utf-8') as f:
        return json.load(f)


def save(n, o):
    with open(os.path.join(D, n), 'w', encoding='utf-8') as f:
        json.dump(o, f, ensure_ascii=False, indent=1)
        f.write('\n')


# ---------------------------------------------------------------- salamat12 (copied from StudyData.kt Salamat)
SAL_TITLES = ["سلامت چیست؟", "سبک زندگی سالم", "برنامهٔ غذایی سالم", "کنترل وزن و تناسب اندام", "بهداشت و ایمنی مواد غذایی",
              "بیماری‌های غیر واگیر", "بیماری‌های واگیردار", "بهداشت فردی", "بهداشت ازدواج و فرزندآوری", "بهداشت روان",
              "مصرف دخانیات و الکل", "اعتیاد و عوارض آن", "پیشگیری از کمر درد و اختلالات اسکلتی عضلانی", "پیشگیری از حوادث خانگی"]
SAL_STARTS = [3, 12, 19, 33, 40, 49, 67, 79, 101, 111, 129, 139, 157, 172]
SAL_NOTE = "از بخش‌های «آیا می‌دانید»، «بیشتر بدانید» و «پاورقی» در امتحان نهایی سؤال طرح نمی‌شود."


def salamat_book():
    lessons = []
    for i, st in enumerate(SAL_STARTS):
        end = (SAL_STARTS[i + 1] if i + 1 < len(SAL_STARTS) else 185) - 1
        pages = end - st + 1
        m = pages * 3
        lessons.append({"n": i + 1, "title_fa": SAL_TITLES[i], "start_page": st, "end_page": end, "pages": pages,
                        "sections": [], "difficulty": 2,
                        "minutes_by_level": {"very_weak": int(m * 1.4), "weak": int(m * 1.2), "medium": m, "good": int(m * 0.8), "excellent": int(m * 0.7)},
                        "konkur_weight": 1, "notes_fa": SAL_NOTE, "excluded": "konkur"})
    return {"id": "salamat12", "title_fa": "سلامت و بهداشت", "grade": 12, "code": "112268", "edition_year": "1405-1406",
            "chap_url": "https://www.chap.sch.ir/books/13334", "pdf_url": None, "pdf_pages": 192, "content_pages": 183,
            "konkur_subject": None, "subject": "salamat", "is_final_exam": True, "in_konkur": False, "pdf_page_offset": 0,
            "first_lesson_page": 3, "last_lesson_page": 184, "newer_edition": None, "exam_exclusions_fa": SAL_NOTE,
            "notes_fa": SAL_NOTE + " فهرست درس‌ها از فهرست خود کتاب (کد ۱۱۲۲۶۸)؛ صفحه‌های بخش‌های داخل درس هنوز نگاشت نشده‌اند.",
            "exclusions_ref": "exclusions.json#salamat12", "lessons": lessons}


def fix_books(books):
    if not any(b['id'] == 'salamat12' for b in books):
        books.append(salamat_book())
    # item 25: chap.sch.ir serves https; the http links are rewritten (same host and path)
    for b in books:
        for k in ('chap_url', 'pdf_url'):
            if isinstance(b.get(k), str) and b[k].startswith('http://'):
                b[k] = 'https://' + b[k][len('http://'):]
        ne = b.get('newer_edition')
        if isinstance(ne, dict):
            for k in ('chap_url', 'pdf_url'):
                if isinstance(ne.get(k), str) and ne[k].startswith('http://'):
                    ne[k] = 'https://' + ne[k][len('http://'):]
    return books


# ---------------------------------------------------------------- methods.json
def rescale(values, target):
    """integers ≥ 0 proportional to values with sum == target (largest remainder)"""
    s = sum(values)
    if target <= 0:
        return [0] * len(values)
    if s <= 0:
        out = [0] * len(values); out[0] = target; return out
    raw = [v * target / s for v in values]
    out = [int(math.floor(r)) for r in raw]
    rest = target - sum(out)
    for i in sorted(range(len(raw)), key=lambda i: -(raw[i] - out[i]))[:rest]:
        out[i] += 1
    return out


def parts_of(lesson_pages, minutes):
    """split [a, b] pages into ceil(minutes / PART_MINUTES) contiguous ranges"""
    a, b = lesson_pages
    n = max(1, math.ceil(minutes / PART_MINUTES))
    pages = list(range(a, b + 1))
    n = min(n, len(pages))
    if n <= 1:
        return []
    out = []
    for k in range(n):
        lo = pages[round(k * len(pages) / n)]
        hi = pages[round((k + 1) * len(pages) / n) - 1]
        out.append({"part": k + 1, "of": n, "pages": [lo, hi],
                    "minutes": {lv: None for lv in LEVELS}})
    return out


def fix_methods(m, books):
    by = {(b['id'], l['n']): l for b in books for l in b['lessons']}
    missing = []
    for les in m['lessons']:
        bl = by.get((les['book_id'], les['n']))
        if bl is None:
            missing.append(les['lesson_id']); continue
        steps = les['steps']
        for lv in LEVELS:
            tgt = bl['minutes_by_level'].get(lv)
            if tgt is None:
                continue
            vals = rescale([s['minutes'].get(lv, 0) for s in steps], int(tgt))
            for s, v in zip(steps, vals):
                s['minutes'][lv] = v
        les['total_minutes'] = {lv: sum(s['minutes'][lv] for s in steps) for lv in LEVELS}
        for s in steps:
            if s.get('kind') == 'review':
                s['name'] = 'بازیابی پایانی جلسه'
                s['what'] = 'کتاب بسته: سه نکته‌ی اصلی جلسه را بنویس؛ مرورهای فاصله‌دار جدا در برنامه می‌آیند.'
        vw = les['total_minutes']['very_weak']
        ps = parts_of(les['pages'], vw)
        for p in ps:
            share = (p['pages'][1] - p['pages'][0] + 1) / max(1, les['pages'][1] - les['pages'][0] + 1)
            p['minutes'] = {lv: int(round(les['total_minutes'][lv] * share)) for lv in LEVELS}
        if ps:
            les['parts'] = ps
        else:
            les.pop('parts', None)
    m['generator'] = 'v8 align (methods minutes = books.json minutes_by_level)'
    m['legend_fa'] = ('minutes برای هر سطح است و جمع گام‌های هر درس دقیقاً برابر books.json → minutes_by_level همان درس است '
                      '(یک منبع واحد؛ موتور برنامه‌ریز همان عدد را می‌خواند). step.kind: read = خواندن فعال، test = تست آموزشی، '
                      'analysis = تحلیل، write = تشریحی، review = بازیابی پایانی همان جلسه. درس‌های بلندتر از یک جلسه parts دارند '
                      '(هر بخش حدود ' + str(PART_MINUTES) + ' دقیقه در سطح خیلی ضعیف، با بازه‌ی صفحه).')
    m['spaced_reviews_fa'] = ('مرورهای فاصله‌دار جدا از دقیقه‌های درس در برنامه می‌آیند. تنظیم «زیاد»: روز ۱، ۲، ۴، ۷، ۱۲، ۲۰، ۳۵، ۶۰، ۹۰ '
                              'و بعد هر ۴۵ روز؛ «عادی»: ۱، ۳، ۷، ۱۴، ۳۰، ۶۰؛ «خیلی زیاد»: ۳ و ۱۵ هم اضافه و بعد هر ۳۰ روز. '
                              'مرورهای روز ۱ و ۲ کوتاه و بدون کتاب‌اند، مرورهای بعدی با چند تست؛ دقیقه‌ی واقعی هر مرور را برنامه نشان می‌دهد.')
    return m, missing


def fix_methodology(mt):
    p = mt.get('passes', {})
    p.pop('user_target_note_fa', None)
    p['time_rule_fa'] = ('تعداد دور از حساب وقت می‌آید، نه از عدد ثابت: یک دور کامل همه‌ی درس‌ها در سطح خیلی ضعیف حدود ۸۰۰ ساعت است؛ '
                         'اپ ساعت‌های برنامه تا کنکور را جمع می‌زند و فقط همان تعداد دوری را که جا می‌شود می‌سازد؛ '
                         'درس‌های پربازده اول و بقیه آشنایی سریع.')
    mt['passes'] = p
    return mt


def fix_levels(lv):
    if isinstance(lv.get('doc'), str) and lv['doc'].startswith('/'):
        lv['doc'] = 'data/' + os.path.basename(lv['doc'])
    return lv


def fix_retake(rr):
    c = rr.get('candidate')
    if isinstance(c, dict):
        # only what the rules need; no name, no birth date, no grades of a real person in the shipped data
        keep = {k: v for k, v in c.items() if k in ('systems', 'system', 'paths', 'note_fa_generic')}
        keep['note_fa'] = 'نمونه‌ی مسیر تحصیلی؛ اطلاعات شخصی از فایل داده حذف شده و در تنظیمات خود کاربر وارد می‌شود.'
        rr['candidate'] = keep
    return rr


# ---------------------------------------------------------------- personal data (audit: data and security)
PLACE_WORDS = [("مدرسهٔ امید، روستای شیخ‌بیگلو، بخش تیکمه‌داش (شهرستان بستان‌آباد)", "مدرسه‌ی روستا"),
               ("مسکن مهر هشترود", "خانه"), ("هشترود-شیخ‌بیگلو", "شهر-روستا"), ("هشترود-بستان‌آباد", "شهر-شهر"),
               ("شیخ‌بیگلو", "روستا"), ("شیخ بیگلو", "روستا"), ("تیکمه‌داش", "بخش"), ("بستان‌آباد", "شهرستان"), ("هشترود", "شهر"),
               ("مدرسهٔ امید", "مدرسه"), ("مدرسه امید", "مدرسه"), ("ائل یولی", "جاده"), ("امیر", "دانش‌آموز")]


def scrub(o, drop_coords=False):
    if isinstance(o, dict):
        return {k: scrub(v, drop_coords) for k, v in o.items() if not (drop_coords and k in ('lat', 'lng', 'lon', 'latitude', 'longitude'))}
    if isinstance(o, list):
        return [scrub(v, drop_coords) for v in o]
    if isinstance(o, str):
        for a, b in PLACE_WORDS:
            o = o.replace(a, b)
        return o
    return o


SCRUB_FILES = ['strategy_v4.json', 'strategy_v5.json', 'strategy.json', 'rampup.json', 'methods.json', 'retake_rules.json']


if __name__ == '__main__':
    books = fix_books(load('books.json')); save('books.json', books)
    m, missing = fix_methods(load('methods.json'), books); save('methods.json', m)
    save('methodology.json', fix_methodology(load('methodology.json')))
    save('levels.json', fix_levels(load('levels.json')))
    save('retake_rules.json', fix_retake(load('retake_rules.json')))
    for f in SCRUB_FILES:
        save(f, scrub(load(f), drop_coords=True))
    tot_b = sum(l['minutes_by_level']['very_weak'] for b in books for l in b['lessons'])
    tot_m = sum(l['total_minutes']['very_weak'] for l in m['lessons'])
    print(f"books {len(books)}  books very_weak {tot_b / 60:.1f} h  methods very_weak {tot_m / 60:.1f} h  "
          f"methods lessons without a book lesson: {len(missing)} {missing[:5]}  lessons with parts: {sum(1 for l in m['lessons'] if 'parts' in l)}")
