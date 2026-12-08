#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Build Persian motivational dataset for «برنامه‌ریز کنکور».
Sources (raw copies in /workspace/konkur/data/src/quotes/):
  - Quran Arabic: tanzil.net quran-simple (txt-2)  + Persian: tanzil.net fa.makarem
  - Nahj al-Balagha: nahjulbalagha.app reader DB (Arabic + Persian Mohammad Dashti)
  - Ghurar al-Hikam: alhassanain.org Persian book id 33/34 (ترجمه سید هاشم رسولی محلاتی)
  - Motivational sentences: tools/quotes/motivation_fa.py + motivation_fa_v2.py (original, hand-written)
  - Poetry: Ganjoor per-poet SQLite (.gdb) files from https://i.ganjoor.net/android/androidgdbs.xml
v2 (strict motivational): hadith/ayat filtered by tools/quotes/motiv_filter.py + ayat_keep.py; proverbs removed;
poems are a separate type selected by tools/quotes/poem_filter.py + manual review (poems_selected.json).
v3 (uplifting only, user: «فقط انگیزشی و امید بخش و خیلی روحیه بخش»): tools/quotes/uplift_filter.py drops warning/fear/ikhlas-taqwa framed
texts; extra Ghurar via GR.is_cand + manual REJECT list; opening phrase (first 3 words) of quote lines capped at 3 uses.
Outputs: data/quotes.json, data/quotes.json.gz, data/quotes_report.md
"""
import json, re, gzip, random, sys, os, collections, unicodedata
BASE = '/workspace/konkur'
SRC = BASE + '/data/src/quotes/'
OUT = BASE + '/data/'
sys.path.insert(0, BASE + '/tools/quotes')
import motivation_fa as M
import motivation_fa_v2 as M2
import motiv_filter as MF
import motivation_fa_v3 as M3
import uplift_filter as UF
import ghurar_uplift_review as GR
from ayat_keep import KEEP as AYAT_KEEP
from parse_ghurar import parse as parse_ghurar

FA_DIG = '۰۱۲۳۴۵۶۷۸۹'
def fa_digits(s):
    return s.translate(str.maketrans('0123456789٠١٢٣٤٥٦٧٨٩', FA_DIG * 2))

def fa_clean(s):
    """Character-level normalization of Persian display text (no wording change)."""
    s = s.replace('ي', 'ی').replace('ك', 'ک').replace('ى', 'ی')
    s = s.replace('\u200f', '\u200c').replace('\u200e', '')
    s = re.sub(r'\u200c+', '\u200c', s)
    s = re.sub(r'\s*\u200c\s*', lambda m: '\u200c' if m.group(0) == '\u200c' else ' ', s)
    s = re.sub(r'[ \t\r\n]+', ' ', s).strip()
    s = re.sub(r'\s+([،.؛:!؟)])', r'\1', s)
    return fa_digits(s)

def ar_clean(s):
    s = s.replace('\u200f', '\u200c').replace('\u200e', '')
    s = re.sub(r'\s+', ' ', s).strip()
    return fa_digits(s)

DIAC = re.compile(r'[\u064B-\u065F\u0670\u06D6-\u06ED\u0640]')
def norm_key(s):
    s = DIAC.sub('', s)
    tr = {'ي': 'ی', 'ى': 'ی', 'ئ': 'ی', 'ك': 'ک', 'ة': 'ه', 'ۀ': 'ه', 'أ': 'ا', 'إ': 'ا', 'آ': 'ا',
          'ٱ': 'ا', 'ؤ': 'و'}
    s = ''.join(tr.get(c, c) for c in s)
    s = re.sub(r'[\u200c\u200d\u200e\u200f]', '', s)
    s = re.sub(r'[^\w]', '', s)          # punctuation, spaces
    s = re.sub(r'[0-9٠-٩۰-۹_]', '', s)
    return s

# ---------------- tags ----------------
TAGS = [
 ('صبر', ['صبر', 'شکیب', 'بردبار', 'استقامت', 'پایدار', 'تحمل', 'جزع', 'بی‌تاب', 'بیتاب', 'صابر']),
 ('تلاش', ['تلاش', 'کوشش', 'کوشا', 'جدیت', 'جدّیت', 'سعی', 'اجتهاد', 'همت', 'کار کن', 'عمل', 'زحمت', 'رنج', 'پشتکار', 'کوش']),
 ('امید', ['امید', 'نومید', 'ناامید', 'مأیوس', 'گشایش', 'فرج', 'آسانی', 'رحمت', 'غم مخور', 'اندوه']),
 ('علم', ['علم', 'دانش', 'دانا', 'عالم', 'بیاموز', 'آموز', 'یاد بگیر', 'یادگیری', 'یاد گرفت', 'فهم', 'بفهم', 'کتاب', 'درس', 'مطالعه', 'مرور', 'حکمت', 'فقه']),
 ('خرد', ['عقل', 'خرد', 'عاقل', 'اندیش', 'تفکر', 'فکر', 'تدبیر', 'زیرک', 'هوشمند']),
 ('نظم', ['نظم', 'برنامه', 'وقت', 'زمان', 'فرصت', 'ساعت', 'روزها', 'امروز', 'فردا', 'شتاب', 'سستی', 'تنبل', 'کاهل', 'تأخیر', 'میانه']),
 ('توکل', ['توکل', 'خدا', 'پروردگار', 'اللّه', 'الله', 'دعا', 'یاد خدا']),
 ('هدف', ['هدف', 'آرمان', 'آرزو', 'اراده', 'عزم', 'تصمیم', 'پیروز', 'موفق', 'رستگار', 'قبولی', 'رسید', 'دانشگاه']),
 ('خودسازی', ['نفس', 'خویشتن', 'هوس', 'هوا', 'تقوا', 'پرهیز', 'خودشناس', 'محاسبه']),
 ('اخلاق', ['ادب', 'نیکی', 'احسان', 'راست', 'دروغ', 'مهربان', 'دوست', 'انصاف', 'عدل', 'حلم', 'کرم', 'تواضع', 'فروتن', 'خشم', 'غیبت', 'حسد']),
 ('آرامش', ['آرام', 'آرامش', 'استراحت', 'خواب', 'نفس عمیق', 'نگران', 'ترس', 'اطمینان']),
 ('اعتمادبه‌نفس', ['می‌توانی', 'می‌توانم', 'اعتماد', 'باور', 'قوی', 'شجاع', 'توانا', 'آماده‌تر']),
 ('شکرگزاری', ['شکر', 'سپاس', 'نعمت', 'آفرین', 'افتخار', 'تشکر']),
 ('معلمی', ['معلم', 'شاگرد', 'کلاس', 'فرهنگیان', 'تدریس']),
]
def tag_of(*texts):
    t = ' '.join(texts)
    tags = [name for name, kws in TAGS if any(k in t for k in kws)]
    return tags

# ---------------- Quran ----------------
SURAH = ["فاتحه","بقره","آل‌عمران","نساء","مائده","انعام","اعراف","انفال","توبه","یونس","هود","یوسف","رعد","ابراهیم","حجر","نحل","اسراء","کهف","مریم","طه","انبیاء","حج","مؤمنون","نور","فرقان","شعراء","نمل","قصص","عنکبوت","روم","لقمان","سجده","احزاب","سبأ","فاطر","یس","صافات","ص","زمر","غافر","فصلت","شوری","زخرف","دخان","جاثیه","احقاف","محمد","فتح","حجرات","ق","ذاریات","طور","نجم","قمر","الرحمن","واقعه","حدید","مجادله","حشر","ممتحنه","صف","جمعه","منافقون","تغابن","طلاق","تحریم","ملک","قلم","حاقه","معارج","نوح","جن","مزمل","مدثر","قیامت","انسان","مرسلات","نبأ","نازعات","عبس","تکویر","انفطار","مطففین","انشقاق","بروج","طارق","اعلی","غاشیه","فجر","بلد","شمس","لیل","ضحی","شرح","تین","علق","قدر","بینه","زلزله","عادیات","قارعه","تکاثر","عصر","همزه","فیل","قریش","ماعون","کوثر","کافرون","نصر","مسد","اخلاص","فلق","ناس"]
assert len(SURAH) == 114

# Hand-picked ayat (themes: patience, effort, hope, knowledge, tawakkul, ease after hardship)
PICK = """2:45 2:153 2:155 2:156 2:157 2:186 2:201 2:214 2:216 2:250 2:269 2:286 3:8 3:139 3:146 3:159 3:160 3:173 3:190 3:191
3:200 5:2 6:162 8:2 8:46 9:51 9:105 11:6 11:88 11:115 12:18 12:86 12:87 12:90 13:11 13:28 14:7 14:12 15:99
16:96 16:97 16:127 16:128 17:36 17:80 17:84 18:10 18:30 18:46 20:25 20:26 20:27 20:28 20:46 20:114 21:87 21:88 25:58 26:62
29:2 29:69 30:60 31:17 33:3 35:28 38:29 39:9 39:10 39:36 39:53 40:44 40:55 40:60 41:30 46:35 47:7 47:24 49:13 52:48
53:39 53:40 53:41 55:60 57:23 58:11 64:11 65:2 65:3 65:7 67:2 70:5 73:10 74:38 93:3 93:4 93:5 94:5 94:6 94:7
94:8 96:1 96:2 96:3 96:4 96:5 99:7 99:8 103:1 103:2 103:3 2:148 3:133 3:92 12:21 3:26 2:255 1:5 1:6 13:22
2:152 2:197 3:134 3:142 7:199 9:129 10:57 10:62 11:90 12:64 12:76 12:111 13:24 14:24 14:25 16:18 16:90 16:125
17:9 17:70 18:69 18:109 20:2 20:112 20:132 21:35 21:105 22:78 23:1 23:2 23:3 25:63 25:74 27:19 27:62 28:24 28:77 28:83
30:21 31:18 31:19 33:41 33:42 33:70 33:71 35:2 35:10 35:15 41:34 42:38 46:13 47:31 48:4 49:10 50:16 51:56 54:17 57:4
57:21 59:18 61:2 61:10 61:11 61:13 62:10 64:16 65:4 66:8 67:15 71:10 71:11 71:12 73:8 73:9 76:9 79:40 79:41 87:14
87:15 89:27 89:28 89:29 89:30 91:9 93:6 93:7 93:8 93:11 95:4 108:1 110:1 110:2 110:3 112:1 112:2 112:3 112:4
2:242 3:17 3:135 3:148 7:56 10:67 10:109 11:11 11:56 11:112 12:2 13:19 16:42 17:19 17:79 18:24 19:65 20:130
21:94 23:111 24:37 26:82 26:83 28:54 28:60 28:67 28:73 29:45 30:23 32:16 32:24 33:21 38:17 39:18 41:35 42:28
42:43 57:17 64:13 72:16 73:6 73:7 74:7 76:22 84:6 90:17 92:7
""".split()
PICK += "11:114 13:29 16:53 17:82 27:40 40:51 3:186 2:238 3:104".split()
DROP = set("2:197 5:2 12:18 12:21 22:78 25:74 30:21 57:4 65:2 65:4 61:11 76:9 110:2".split())  # manual review: off-theme
PICK = [r for r in PICK if r not in DROP]
PICK = list(dict.fromkeys(AYAT_KEEP))   # v2: strict motivational subset (manual review)
KW_AUTO = 0   # keyword auto-selection disabled after manual review (quality over count)
POS_KW = ['صبر', 'شکیبا', 'استقامت', 'مأیوس', 'نومید', 'امید', 'توکل', 'آسانی', 'علم', 'دانش', 'بیندیش', 'تفکر', 'اندیشه',
          'خردمند', 'یاد خدا', 'مرا بخوانید', 'سعی', 'تلاش', 'کوشش', 'گشایش', 'غمگین مشوید', 'سست نشوید', 'آرامش دل',
          'تقوا پیشه کند', 'نیکوکاران را دوست']
NEG_KW = ['عذاب', 'کافر', 'دوزخ', 'جهنم', 'آتش', 'منافق', 'مشرک', 'بکشید', 'قتل', 'جنگ', 'ربا', 'زنا', 'لعنت', 'هلاک',
          'یهود', 'نصار', 'مجازات', 'کیفر', 'گمراه', 'ستمگر', 'ظالم', 'دروغ', 'فرعون', 'شیطان', 'طلاق', 'ارث', 'میراث',
          'قصاص', 'غنیمت', 'زنان', 'همسر', 'تکذیب', 'خشم', 'سرکش', 'بت', 'مجرم', 'فاسق', 'قوم لوط', 'کشتن',
          'دشمن', 'فرشتگان', 'قوم', 'بنی اسرائیل', 'گفت:', 'گفتند', 'زیانکار', 'مدین', 'کشتی', 'باغهایی', 'نهرها',
          'شتر', 'غارت', 'اسیر', 'جهاد']

def load_tanzil(path):
    d = {}
    for line in open(path, encoding='utf-8'):
        if not line.strip() or line.startswith('#'):
            continue
        s, a, t = line.rstrip('\n').split('|', 2)
        d[(int(s), int(a))] = t
    return d

def build_ayat():
    ar = load_tanzil(SRC + 'quran-simple.txt')
    fa = load_tanzil(SRC + 'fa.makarem.txt')
    bas = ar[(1, 1)]
    picked = []
    seen = set()
    for r in PICK:
        s, a = map(int, r.split(':'))
        if (s, a) not in seen:
            seen.add((s, a)); picked.append((s, a, 'hand'))
    cands = []
    for k, t in fa.items():
        if k in seen:
            continue
        if len(t) > 230 or len(t) < 25:
            continue
        if any(n in t for n in NEG_KW):
            continue
        if not t.rstrip().endswith(('.', '!', '؛', '»', '؟', '!)', '.)')) or t.startswith('('):
            continue
        score = sum(1 for p in POS_KW if p in t)
        if score >= 1:
            cands.append((score, -len(t), k))
    cands.sort(reverse=True)
    for sc, nl, k in cands[:KW_AUTO]:
        picked.append((k[0], k[1], 'kw'))
    items = []
    for s, a, how in picked:
        t_ar = ar[(s, a)]
        if a == 1 and s not in (1, 9) and t_ar.startswith(bas):
            t_ar = t_ar[len(bas):].strip()
        t_fa = fa[(s, a)]
        items.append(dict(id=f'ayah-{s:03d}-{a:03d}', type='ayah', text_fa=fa_clean(t_fa), text_ar=ar_clean(t_ar),
                          source=fa_digits(f'سوره {SURAH[s-1]}، آیه {a}'), translator='ناصر مکارم شیرازی',
                          origin='tanzil.net', selection=how, _sort=(s, a)))
    items.sort(key=lambda x: x['_sort'])
    return items

# ---------------- v2 motivational filter ----------------
DESPAIR_OF_PEOPLE = re.compile(r'(نومید|ناامید|یأس|مأیوس)[^.]{0,40}(مردم|دیگران|دارایی|آنچه در دست)|(مردم|دیگران)[^.]{0,30}(نومید|ناامید)')
# manual review additions (texts that the strict scorer missed but are clearly motivating for a student)
NAHJ_EXTRA = {5, 48, 92, 98, 153, 249, 278, 351, 366, 403}
NAHJ_DROP = {86}
NAHJ_V3 = {5, 47, 48, 81, 91, 153, 205, 249, 274, 278, 351, 418, 460}
GH_EXTRA = ['انسان پر صبر پیروزی را', 'پیروزی نیست برای کسی که صبر ندارد', 'کلید پیروزی ملازمت با صبر',
            'تلاش خود را برای اصلاح خویش وامگذار', 'کار اندک با تدبیر', 'عقل برترین امیدواری']
def keep_motiv(fa, bab=''):
    if any(g in fa for g in GH_EXTRA):
        return True
    if DESPAIR_OF_PEOPLE.search(fa):
        return False
    return MF.keep_hadith(fa, bab)

# ---------------- Nahj al-Balagha ----------------
NAHJ_POS = ['صبر', 'شکیب', 'استقامت', 'تلاش', 'کوشش', 'عمل', 'علم', 'دانش', 'عقل', 'خرد', 'اندیش', 'فرصت', 'وقت',
            'امید', 'توکل', 'ادب', 'حکمت', 'پند', 'نفس', 'تقوا', 'آرزو', 'همت']
NAHJ_NEG = ['معاویه', 'طلحه', 'زبیر', 'خوارج', 'لشکر', 'جنگ', 'شمشیر', 'سپاه', 'کوفه', 'بصره', 'شام', 'عثمان', 'عمر',
            'دوزخ', 'جهنم', 'آتش', 'کشته', 'قتل', 'زنان', 'زن ', 'منافق', 'خراج', 'مالیات', 'فرماندار', 'کارگزار']
def strip_nahj_ar(t):
    t = re.sub(r'^[٠-٩0-9]+\s*[.\-]\s*', '', t.strip())
    t = re.sub(r'^و?\s*قَ?ا?لَ?\s*\(عليه\s*\u200f?\s*السلام\)\s*:\s*', '', t)
    t = re.sub(r'^وَقَالَ\s*\(عليه\s*\u200f?\s*السلام\)\s*:\s*', '', t)
    return t.strip()
def strip_nahj_fa(t):
    t = re.sub(r'^[٠-٩۰-۹0-9]+\s*\.\s*', '', t.strip())
    t = re.sub(r'^و?\s*درود خدا بر او،?\s*فرمود\s*:\s*', '', t)
    return t.strip()
def strip_bracket_title(t):
    return re.sub(r'^\[[^\]]{1,60}\]\s*', '', t.strip())

NAHJ_SAY_NEG = ['زنا', 'زنان', 'زن ', 'معاویه', 'طلحه', 'زبیر', 'خوارج', 'عثمان', 'لشکر', 'شمشیر', 'کشته', 'ربا', 'عمر بن', 'عمر،']
def build_nahj():
    s = open(SRC + 'nahjulbalagha_app_db.js', encoding='utf-8').read()
    d = json.loads(s[s.index('{'):s.rstrip().rstrip(';').rindex('}') + 1])
    items = []
    for w in d['saying']:
        n = w['num']
        if n > 480:          # فصل غریب کلام (۹ مورد زیر حکمت ۲۶۰) — skipped
            continue
        ar = strip_nahj_ar(w['paraAlign']['ar'][0]); fa = strip_nahj_fa(w['paraAlign']['l16'][0])
        if not ar or not fa or len(fa) > 420 or any(x in fa for x in NAHJ_SAY_NEG):
            continue
        if n not in NAHJ_V3:   # v3: manual review of all 480 sayings for clearly uplifting ones
            continue
        items.append(dict(id=f'nahj-h-{n:03d}', type='hadith', text_fa=fa_clean(fa), text_ar=ar_clean(ar),
                          source=fa_digits(f'نهج‌البلاغه، حکمت {n}'), translator='محمد دشتی',
                          origin='nahjulbalagha.app', speaker='امام علی (ع)'))
    for cat, label, pre in (('sermon', 'خطبه', 's'), ('letter', 'نامه', 'l')):
        for w in d[cat]:
            n = w['num']; p = w['paraAlign']
            if not (cat == 'letter' and n == 31):   # only the counsel letter 31 (sermon/other-letter excerpts are context-bound)
                continue
            for i, (ar, fa) in enumerate(zip(p['ar'], p['l16'])):
                ar = strip_bracket_title(ar); fa = strip_bracket_title(fa)
                if not (40 <= len(fa) <= 220) or not ar:
                    continue
                if any(x in fa for x in NAHJ_NEG) or sum(1 for x in NAHJ_POS if x in fa) < 1:
                    continue
                if not fa.rstrip().endswith(('.', '!', '؟')):
                    continue
                if not UF.uplifting(fa_clean(fa)):
                    continue
                if 'رضی' in fa[:20] or 'السيد' in ar or 'الرضي' in ar or '«' in fa[:3]:
                    continue
                if re.match(r'^[٠-٩0-9]', ar) or 'ومن' in ar[:6]:
                    continue
                items.append(dict(id=f'nahj-{pre}{n:03d}-p{i+1:02d}', type='hadith', text_fa=fa_clean(fa), text_ar=ar_clean(ar),
                                  source=fa_digits(f'نهج‌البلاغه، {label} {n}') + ' (بخشی از متن)', translator='محمد دشتی',
                                  origin='nahjulbalagha.app', speaker='امام علی (ع)'))
    return items

# ---------------- Ghurar ----------------
GH_EXCL = ['بنى اميه', 'بني أمية', 'فنون الحرب', 'الجند', 'الزنا', 'النساء', 'الفجور', 'جهنم', 'القبور', 'الفرار',
           'القتل', 'الجهاد (جنگ', 'الوزارة', 'العتق', 'الغصب', 'الموت', 'اللبن', 'الدماء', 'متفرقات', 'العورة',
           'سبب جنگها', 'الولاية', 'الملك (فرشته', 'اليمين (سوگند']
PERS_ONLY = re.compile('[پچژگ]')
def build_ghurar():
    raw = parse_ghurar(SRC + 'ah_33/gorar_al_hakam_1.htm', 1) + parse_ghurar(SRC + 'ah_34/gorar_al_hakam_2.htm', 2)
    items = []; dropped = collections.Counter()
    for gi, x in enumerate(raw):
        bab = x['bab']
        if any(e in bab for e in GH_EXCL):
            dropped['bab_excluded'] += 1; continue
        ar, fa = x['ar'].strip(), x['fa'].strip()
        if len(ar) < 4 or len(fa) < 4:
            dropped['empty'] += 1; continue
        if 'زنا' in fa or 'زنان' in fa:
            dropped['bab_excluded'] += 1; continue
        if PERS_ONLY.search(ar) or len(fa) > 350 or len(ar) > 300 or re.search(r'[٠-٩]{2,}', fa + ar):
            dropped['parse_suspect'] += 1; continue
        if not re.search('[ی ي ى ک ك]', fa):
            dropped['parse_suspect'] += 1; continue
        fa = re.sub(r'\s*باب\s+ال.*$', '', fa).strip()
        v2_ok = keep_motiv(fa_clean(fa), fa_clean(bab)) and UF.uplifting(fa_clean(fa))
        v3_ok = GR.is_cand(fa) and gi not in GR.REJECT
        if not (v2_ok or v3_ok):
            dropped['not_uplifting'] += 1; continue
        babn = re.sub(r'^باب\s*', '', bab)
        items.append(dict(id=f"ghurar-{x['serial']:05d}-{x['vol']}{x['n']:03d}", type='hadith',
                          text_fa=fa_clean(fa), text_ar=ar_clean(ar),
                          source=fa_digits(f"غررالحکم، ح {x['serial']}"),
                          source_detail=fa_digits(f"ترجمه رسولی محلاتی، {fa_clean(bab)}، ش {x['n']}؛ شرح خوانساری ج {x['kh_vol']} ص {x['kh_page']}"),
                          translator='سید هاشم رسولی محلاتی', origin='alhassanain.org', speaker='امام علی (ع)',
                          selection='v2-strict+uplift' if v2_ok else 'v3-uplift+review', _bab=fa_clean(babn)))
    return items, dropped, len(raw)

# ---------------- Motivational sentences ----------------
def build_quotes():
    rnd = random.Random(1406)
    out = []
    def add(text, kind, attr=None):
        text = fa_clean(text)
        if len(text) > 140:
            return
        src = attr if attr else ('ضرب‌المثل فارسی' if kind == 'proverb' else 'جمله‌ی انگیزشی (نوشته‌ی اختصاصی برنامه)')
        out.append(dict(type='quote', text_fa=text, source=src, kind=kind))
    for t in M.SINGLES: add(t, 'original')
    for subj, tips in M.SUBJECT_TIPS.items():
        for t in tips:
            add(t, 'original'); out[-1]['subject'] = subj
    for t in M2.SINGLES_V2: add(t, 'original')
    for t in M3.SINGLES_V3: add(t, 'original')
    # v2: M.POEMS moved to type 'poem' (build_poems); M.PROVERBS removed (not wanted)
    pairs = [(a, b) for a in M.A_PARTS for b in M.B_PARTS]
    rnd.shuffle(pairs)
    # cap per A and per B so the set stays varied
    ca = collections.Counter(); cb = collections.Counter(); n = 0
    for a, b in pairs:
        if ca[a] >= 22 or cb[b] >= 32: continue
        t = a + ' ' + b
        if len(t) > 140: continue
        add(t, 'composed'); ca[a] += 1; cb[b] += 1; n += 1
        if n >= 1250: break
    subj_pairs = [(a, s, t) for a in M.A_PARTS for s, ts in M.SUBJECT_TIPS.items() for t in ts]
    rnd.shuffle(subj_pairs); ca = collections.Counter(); n = 0
    for a, s, t in subj_pairs:
        if ca[a] >= 7: continue
        x = a + ' ' + t
        if len(x) > 140: continue
        add(x, 'composed'); out[-1]['subject'] = s; ca[a] += 1; n += 1
        if n >= 400: break
    # v3: no repetitive openings: each opening phrase (first 3 words) at most 3 times; hand-written lines take priority
    oc = collections.Counter(); kept = []
    for q in out:
        k = ' '.join(q['text_fa'].split()[:3])
        if oc[k] >= 3: continue
        oc[k] += 1; kept.append(q)
    out = kept
    for i, q in enumerate(out, 1):
        q['id'] = f'quote-{i:05d}'
    return out

# ---------------- Poems (Ganjoor) ----------------
POEM_SEL = BASE + '/tools/quotes/poems_selected.json'
def build_poems():
    import pickle
    from ganjoor_beyts import beyts
    cache = '/workspace/work/beyts.pkl'
    B = pickle.load(open(cache, 'rb')) if os.path.exists(cache) else beyts()
    idx = {(b['file'], b['poem_id'], b['vorder']): b for b in B}
    bykey = {}
    for b in B:
        bykey.setdefault(norm_key(b['m1']), []).append(b)
    def item(b, how):
        m1, m2 = fa_clean(b['m1']).rstrip('.'), fa_clean(b['m2']).rstrip('.')
        title = fa_clean(b['title']).split(' - ')[0]   # drop long section headings, keep the number
        src = '، '.join([b['poet']] + [fa_clean(c).split(' - ')[0] for c in b['cat_path']] + [title, f"بیت {b['beyt_no']}"])
        src = re.sub(r'\s+', ' ', src)
        return dict(id=f"poem-{b['file'][:-4]}-{b['poem_id']}-{b['beyt_no']:03d}", type='poem', text_fa=f'{m1} / {m2}',
                    source=fa_digits(src), poet=b['poet'], ganjoor_url=f"{b['url']}#bn{b['beyt_no']}",
                    origin='ganjoor.net', selection=how)
    out = []
    # the 7 hand-attributed beyts from v1 (M.POEMS): verified against Ganjoor text
    unmatched = []
    for t, a in M.POEMS:
        m1 = t.split(' / ')[0]
        cands = bykey.get(norm_key(m1), [])
        if not cands:   # tolerate a one-word variant (e.g. پیغمبر/پیغامبر): match on the second misra
            m2 = t.split(' / ')[1]
            cands = [b for b in B if norm_key(b['m2']) == norm_key(m2)]
        if cands:
            # several Ganjoor books can quote the same beyt; prefer the poet v1 named, else the first
            pref = [b for b in cands if b['poet'][:3] in a or a.split('،')[0].strip()[:3] in b['poet']]
            out.append(item((pref or cands)[0], 'v1-hand'))
        else:
            unmatched.append((t, a))
    for t, a in unmatched:   # keep, with v1 attribution, if not found verbatim on Ganjoor
        out.append(dict(id=f'poem-v1-{len(out)+1:03d}', type='poem', text_fa=fa_clean(t), source=a, poet=a.split('،')[0],
                        ganjoor_url=None, origin=None, selection='v1-hand'))
    for k in json.load(open(POEM_SEL)):
        b = idx.get((k['file'], k['poem_id'], k['vorder']))
        if b: out.append(item(b, 'keyword+review'))
    for k in json.load(open(BASE + '/tools/quotes/poems_selected_v3.json')):
        b = idx.get((k['file'], k['poem_id'], k['vorder']))
        if b: out.append(item(b, 'v3-review'))
    return out, unmatched

# ---------------- main ----------------
def main():
    ayat = build_ayat()
    nahj = build_nahj()
    ghurar, gh_drop, gh_raw = build_ghurar()
    quotes = build_quotes()
    poems, poem_unmatched = build_poems()
    final = []; seen_ar = set(); seen_fa = set(); dup = collections.Counter()
    for group in (ayat, nahj, ghurar, poems, quotes):
        for it in group:
            kfa = norm_key(it['text_fa'])
            kar = norm_key(it.get('text_ar', '')) if it.get('text_ar') else None
            if kfa in seen_fa or (kar and kar in seen_ar) or len(kfa) < 6:
                dup[it['id'].split('-')[0]] += 1; continue
            seen_fa.add(kfa)
            if kar: seen_ar.add(kar)
            extra = it.pop('_bab', '')
            it.pop('_sort', None)
            tags = tag_of(it['text_fa'], extra)
            if it['type'] == 'ayah' and 'توکل' not in tags and ('خدا' in it['text_fa'] or 'پروردگار' in it['text_fa']):
                tags.append('توکل')
            if not tags:
                tags = {'quote': ['انگیزه'], 'poem': ['انگیزه']}.get(it['type'], ['حکمت'])
            it['tags'] = tags
            it['length'] = len(it['text_fa'])
            it['short'] = it['length'] <= 120 and '(' not in it['text_fa']
            order = ['id', 'type', 'text_fa', 'text_ar', 'source', 'source_detail', 'poet', 'ganjoor_url', 'tags', 'length', 'short']
            final.append({k: it[k] for k in order if k in it} | {k: v for k, v in it.items() if k not in order})
    seen_id = collections.Counter()
    for x in final:
        seen_id[x['id']] += 1
        if seen_id[x['id']] > 1:
            x['id'] = f"{x['id']}-{seen_id[x['id']]}"
    ids = [x['id'] for x in final]; assert len(ids) == len(set(ids)), 'dup ids'
    meta = dict(name='quotes', app='برنامه‌ریز کنکور', version=3, count=len(final),
                counts=dict(collections.Counter(x['type'] for x in final)))
    doc = dict(meta=meta, items=final)
    js = json.dumps(doc, ensure_ascii=False, separators=(',', ':'))
    open(OUT + 'quotes.json', 'w', encoding='utf-8').write(js)
    with gzip.open(OUT + 'quotes.json.gz', 'wb', compresslevel=9) as f:
        f.write(js.encode('utf-8'))
    stats = dict(ayat=len(ayat), nahj=len(nahj), ghurar=len(ghurar), gh_raw=gh_raw, gh_drop=dict(gh_drop),
                 quotes=len(quotes), poems=len(poems), poem_unmatched=poem_unmatched, dup=dict(dup), final=len(final), meta=meta,
                 by_origin=dict(collections.Counter(x['id'].split('-')[0] + ('' if not x['id'].startswith('nahj') else '-' + x['id'].split('-')[1][0]) for x in final)),
                 tags=dict(collections.Counter(t for x in final for t in x['tags']).most_common()),
                 quote_kinds=dict(collections.Counter(x.get('kind') for x in final if x['type'] == 'quote')),
                 short=sum(1 for x in final if x['short']),
                 len_stats={t: (min(x['length'] for x in final if x['type'] == t), max(x['length'] for x in final if x['type'] == t),
                                round(sum(x['length'] for x in final if x['type'] == t) / max(1, meta['counts'][t])))
                            for t in meta['counts']},
                 sel=dict(collections.Counter(x.get('selection') for x in final if x['type'] == 'ayah')))
    stats['poets'] = dict(collections.Counter(x['poet'] for x in final if x['type'] == 'poem').most_common())
    json.dump(stats, open(OUT + 'src/quotes/build_stats.json', 'w'), ensure_ascii=False, indent=1)
    print(json.dumps(stats, ensure_ascii=False, indent=1))

if __name__ == '__main__':
    main()
