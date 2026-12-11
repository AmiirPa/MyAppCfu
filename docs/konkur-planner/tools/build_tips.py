#!/usr/bin/env python3
"""Build advisory tips dataset (tips.json) and reading-methods dataset (methods.json)
for the Konkur ensani planner.

Inputs (read-only): data/books.json, data/exclusions.json, data/standards.json,
data/strategy.json (weekly_syllabus), data/strategy_v4.json, data/strategy_v5.json,
tools/tips_content/*.txt (hand-written tips), tools/methods_content.py (subject methods).
Outputs: data/tips.json(.gz), data/methods.json, data/tips_report.md, tips_done.flag
"""
import json, gzip, re, os, sys, glob, math, datetime, collections, hashlib
ROOT = '/workspace/konkur'
D = ROOT + '/data'
sys.path.insert(0, ROOT + '/tools')
from jalali import jstr_to_date, date_to_jstr
import methods_content as MC

books = json.load(open(D + '/books.json'))
excl = json.load(open(D + '/exclusions.json'))
std = json.load(open(D + '/standards.json'))
strat = json.load(open(D + '/strategy.json'))
s4 = json.load(open(D + '/strategy_v4.json'))
s5 = json.load(open(D + '/strategy_v5.json'))

LEVELS = ['very_weak', 'weak', 'medium', 'good', 'excellent']
LV_FA = {'very_weak': 'خیلی ضعیف', 'weak': 'ضعیف', 'medium': 'متوسط', 'good': 'خوب', 'excellent': 'عالی'}
FA_DIG = str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹')
MONTHS = ['فروردین', 'اردیبهشت', 'خرداد', 'تیر', 'مرداد', 'شهریور', 'مهر', 'آبان', 'آذر', 'دی', 'بهمن', 'اسفند']

def fa(x):
    s = str(x)
    s = re.sub(r'(\d)\.(\d)', r'\1٫\2', s)
    return s.translate(FA_DIG)

def jdate_fa(js):
    y, m, d = map(int, js.split('/'))
    return f'{fa(d)} {MONTHS[m-1]}'

SOURCES = {
 'dunlosky': 'https://journals.sagepub.com/doi/10.1177/1529100612453266',
 'adesope': 'https://journals.sagepub.com/doi/10.3102/0034654316689306',
 'cepeda': 'https://laplab.ucsd.edu/articles/Cepeda%20et%20al%202008_psychsci.pdf',
 'rohrer': 'http://uweb.cas.usf.edu/~drohrer/pdfs/Rohrer_et_al_2020JEdPsych.pdf',
 'brunmair': 'https://doi.org/10.1037/bul0000209',
 'biwer': 'https://pubmed.ncbi.nlm.nih.gov/36859717',
 'albulescu': 'https://journals.plos.org/plosone/article?id=10.1371%2Fjournal.pone.0272460',
 'aasm': 'https://aasm.org/advocacy/position-statements/teen-sleep-duration-health-advisory',
 'brooks': 'https://doi.org/10.1093/sleep/29.6.831',
 'sleeplearn': 'https://academic.oup.com/sleep/article/44/3/zsaa210/5920204',
 'gollwitzer': 'https://kops.uni-konstanz.de/server/api/core/bitstreams/d4f710b4-a505-49ef-a831-5b8d7675100b/content',
 'wohl': 'https://www.sciencedirect.com/science/article/abs/pii/S0191886910000474',
 'sirois': 'https://self-compassion.org/wp-content/uploads/publications/Procrastination.pdf',
 'aoa': 'https://www.aoa.org/AOA/Documents/Healthy%20Eyes/Digital_eyestrain.pdf',
 'guo': 'https://dl.acm.org/doi/10.1145/2556325.2566239',
 'brame': 'https://pmc.ncbi.nlm.nih.gov/articles/PMC5132380',
 'valdez': 'https://pmc.ncbi.nlm.nih.gov/articles/PMC6430172/',
 'vazifeh': 'https://www.vazifehmoshaver.ir/%d8%b3%d8%b1%d8%a8%d8%a7%d8%b2%db%8c-%d9%88-%da%a9%d9%86%da%a9%d9%88%d8%b1/',
 'rabin_emp': 'https://rabinedu.com/planning/planning-employed-people/',
 'rabin_plan': 'https://rabinedu.com/planning/ensani-planning',
 'moshaver_shaghel': 'https://moshaverekonkur.ir/articles/barname-konkur-baraye-davtalab-shaghel',
 'konkurirani_shaghel': 'https://konkurirani.ir/moshavereh/barname-konkur-davtalab-shaghel/',
 'sesathi': 'https://konkurirani.ir/moshavereh/barname-motalehe-se-sathi-konkur/',
 'beitote': 'https://jcdr.cfu.ac.ir/article_4942_1ff8d9b1a9cae94062cd634da922975f.pdf',
 'sarbaz_study': 'https://www.jcstpicsa.ir/article_192037_2164259aa94e0ac837cb266613ca6c2d.pdf',
 'konkoorsalam_farh': 'https://konkoorsalam.ir/farhangian-exam-counseling/',
 'tarmim_medical': 'https://medicalstus.ir/news/tarmim_moadel_konkur',
 'darsema_tarmim': 'https://darsema.com/academic-guidance/gpa-remediation-complete-guide-konkur/',
 'zolfi': 'https://konkur.in/91536/',
 'avije': 'https://avije.org/the-method-of-studying-arabic-for-the-top-ranks-of-the-entrance-examination/',
 'homay_farsi': 'https://homay.academy/%D8%B1%D9%88%D8%B4-%D9%85%D8%B7%D8%A7%D9%84%D8%B9%D9%87-%D8%A7%D8%AF%D8%A8%DB%8C%D8%A7%D8%AA-%D8%A7%D9%86%D8%B3%D8%A7%D9%86%DB%8C-%D8%A8%D8%B1%D8%A7%DB%8C-%D8%A7%D9%85%D8%AA%D8%AD%D8%A7%D9%86',
 'rabin_soc': 'https://rabinedu.com/ensani-counseling/ensani-study-method/sociology/',
 'rabin_phil': 'https://rabinedu.com/ensani-counseling/ensani-study-method/philosophy/',
 'rabin_hist': 'https://rabinedu.com/ensani-counseling/ensani-study-method/history/',
 'rabin_geo': 'https://rabinedu.com/ensani-counseling/ensani-study-method/geography/',
 'rabin_lit': 'https://rabinedu.com/general-study-method/persian-literature-study-method/',
 'rabin_qarabat': 'https://rabinedu.com/general-study-method/the-method-of-semantic-affinity/',
 'bahareman_econ': 'https://bahareman.com/method-study-economics-konkur/',
 'moshaver_psych': 'https://moshaverekonkur.ir/articles/ravesh-motalee-ravanshenasi-konkur',
 'jafari_qarabat': 'https://www.jafarisaeed.ir/%D9%82%D8%B1%D8%A7%D8%A8%D8%AA-%D9%85%D8%B9%D9%86%D8%A7%DB%8C%DB%8C/',
 'hoseinbanaei': 'https://hoseinbanaei.ir/study-method-semantic-proximity/',
 'notruphil_qarabat': 'https://notruphil.com/konkur-semantic-similarity-course/',
 'kanoon_qarabat': 'https://www.kanoon.ir/Article/250119',
 'yadovin': 'https://yadovin.com/the-method-of-studying-semantic-affinity/',
 'tamland': 'https://tamland.ir/1402/09/12/%D8%B1%D9%88%D8%B4-%D9%85%D8%B7%D8%A7%D9%84%D8%B9%D9%87-%D8%AF%D8%B1%D8%B3-%D9%81%D8%A7%D8%B1%D8%B3%DB%8C',
 'moshaveran_fonoon': 'https://moshaveranpub.ir/%D8%B1%D9%88%D8%B4-%D9%85%D8%B7%D8%A7%D9%84%D8%B9%DB%80-%D8%B9%D9%84%D9%88%D9%85-%D9%88-%D9%81%D9%86%D9%88%D9%86-%D8%A7%D8%AF%D8%A8%DB%8C/',
 'moshaveran_logic': 'https://moshaveranpub.ir/%D8%B1%D9%88%D8%B4-%D9%85%D8%B7%D8%A7%D9%84%D8%B9%D9%87-%D9%85%D9%86%D8%B7%D9%82/',
 'notruphil_logic': 'https://notruphil.com/%d8%b1%d9%88%d8%b4-%d9%85%d8%b7%d8%a7%d9%84%d8%b9%d9%87-%d9%81%d9%84%d8%b3%d9%81%d9%87-%d9%88-%d9%85%d9%86%d8%b7%d9%82-%d8%a8%d8%b1%d8%a7%db%8c-%da%a9%d9%86%da%a9%d9%88%d8%b1/',
 '3gaam': 'https://3gaam.com/field/content/1722/',
 'ghalamchi_soc': 'https://ghalamchi.co/articles/ravesh-motale-jameeh-shenasi-ensani-konkur-nahaei',
 'ghalamchi_hg': 'https://ghalamchi.co/articles/ravesh-motale-tarikh-joghrafia-ensani-konkur-nahaei',
 'daneshchi': 'https://www.daneshchi.ir/%D8%A8%D9%87%D8%AA%D8%B1%DB%8C%D9%86-%D8%B1%D9%88%D8%B4-%D8%AF%D8%B1%D8%B3-%D8%AE%D9%88%D8%A7%D9%86%D8%AF%D9%86-%D8%A8%D8%B1%D8%A7%DB%8C-%DA%A9%D9%86%DA%A9%D9%88%D8%B1',
 'darsbama_dini': 'https://darsbama.com/best-way-to-study-for-general-lesson/',
 'kanoon_eng': 'https://www.kanoon.ir/Article/304490',
 'bps_anxiety': 'https://cms.bps.org.uk/sites/default/files/2025-04/Teachers%20Toolkit%20-%20Effective%20Coping%20With%20Exam%20Pressure.pdf',
 'iran_anx_review': 'https://qrbs.birjand.ac.ir/article_2976.html',
 'mesbah': 'https://mesbah.school/blog/academic-pressures-1/students-exam-anxiety-1',
 'ramirez': 'https://doi.org/10.1126/science.1199427',
 'ward': 'https://doi.org/10.1086/691462',
 'drake': 'https://doi.org/10.5664/jcsm.3170',
 'harfeakhar': 'https://harfeakhar.com/%D8%AA%D8%AD%D9%84%DB%8C%D9%84-%D8%AA%D8%B3%D8%AA%D8%9B-%DA%86%D8%B7%D9%88%D8%B1-%D8%AF%D8%B1%D8%B3%D8%AA-%D8%AA%D8%AD%D9%84%DB%8C%D9%84-%DA%A9%D9%86%DB%8C%D9%85-%D8%A8%D8%AF%D9%88%D9%86-%D8%A7%DB%8C/',
 'bahadori': 'https://ebrahimbahadori.com/daily-test-count-for-entrance-exam/',
 'ostadline': 'https://ostadline.ir/testing/',
 'kanoon_bahman': 'https://www.kanoon.ir/Article/355781',
 'v3top': 'https://www.kanoon.ir/Article/302156',
 'kanoon351355': 'https://www.kanoon.ir/Article/351355',
 'konkurin845': 'https://konkur.in/59423/',
 'soroush': 'https://soroushjabbari.com/bi-angizegi-sale-konkur/',
 'notesmakr': 'https://notesmakr.com/blog/how-to-study-when-tired',
 # internal data (no URL): keep as data reference
 'v3': None, 'v4': None, 'v5': None, 'standards': None, 'books': None,
}
INTERNAL_REF = {'v3': 'research_v3.md', 'v4': 'research_v4.md', 'v5': 'research_v5.md',
                'standards': 'standards.json', 'books': 'books.json'}
VERIFY = {  # how each web source was seen (honest)
 'fetched_this_run': ['rabin_soc', 'rabin_phil', 'rabin_hist', 'rabin_geo', 'bahareman_econ', 'moshaver_psych'],
 'fetched_in_research_files': ['vazifeh', 'rabin_emp', 'moshaver_shaghel', 'konkurirani_shaghel', 'sesathi', 'beitote',
     'sarbaz_study', 'konkoorsalam_farh', 'tarmim_medical', 'darsema_tarmim', 'zolfi', 'homay_farsi', 'v3top', 'kanoon_bahman',
     'harfeakhar', 'bahadori', 'biwer', 'aoa'],
 'knowledge_not_fetched': ['ramirez', 'ward', 'drake'],
}

BANNED = ['نمی‌رسی', 'نمیرسی', 'کافی نیست', 'جا نمی‌شود', 'نمی‌شه رسوند', 'عقب افتادی', 'وقت کم است', 'از دست دادی', 'شکست']
NAMES = ['آلاء', 'قلم‌چی', 'قلمچی', 'کانون', 'گاج', 'خیلی سبز', 'مهروماه', 'ماز', 'گزینه دو', 'لیموناد', 'مکتب‌خونه',
         'رابین', 'بهارمن', 'نوتروفیل', 'همای', 'استاد ']

def clean(t):
    t = t.strip()
    t = re.sub(r'\s+', ' ', t)
    t = fa(t)
    return t

def violations(t, maxlen):
    v = []
    if len(t) > maxlen: v.append('len')
    if re.search(r'[()\[\]（）]', t): v.append('paren')
    for b in BANNED:
        if b in t: v.append('banned:' + b)
    for n in NAMES:
        if re.search(r'(?<![\u0600-\u06FF\w])' + re.escape(n.strip()) + r'(?![\u0600-\u06FF\w])', t): v.append('name:' + n.strip())
    if re.search(r'[0-9]', t): v.append('latin_digit')
    return v

def cut(s, n):
    s = s.strip()
    if len(s) <= n: return s
    c = s[:n]
    for sep in ('، ', ' '):
        if sep in c:
            c = c.rsplit(sep, 1)[0]; break
    return c.rstrip('،؛ /') 

def deparen(s):
    s = re.sub(r'\s*\(([^)]*)\)', lambda m: ' ' + m.group(1), s)
    s = s.replace('/', ' یا ').replace('—', '؛').replace(' + ', ' و ')
    return re.sub(r'\s+', ' ', s).strip()

# ---------------------------------------------------------------- items store
items = []
rejected = collections.Counter()
opening_count = collections.Counter()
reject_examples = collections.defaultdict(list)

LESSON_REF = re.compile(r'^[^،]{2,30} (دهم|یازدهم|دوازدهم)، درس')  # lesson references are exempt from the opening cap

def opening(t):
    toks = re.sub(r'[«»،:؛.!؟]', ' ', t).split()
    return ' '.join(toks[:3])

def add(category, subcategory, text, tone='practical', detail=None, subject=None, book_id=None, lesson_id=None,
        level=None, phase=None, src=None, origin='hand', allow_latin=False):
    t = clean(text)
    if allow_latin:
        vv = [x for x in violations(t, 160) if x != 'latin_digit']
    else:
        vv = violations(t, 160)
    if detail:
        detail = clean(detail)
        vd = [x for x in violations(detail, 400) if not (allow_latin and x == 'latin_digit')]
        if vd: detail = None
    if vv:
        rejected[vv[0].split(':')[0]] += 1
        if len(reject_examples[vv[0]]) < 3: reject_examples[vv[0]].append(t)
        return False
    op = opening(t)
    if origin == 'hand' and not LESSON_REF.match(t) and opening_count[op] >= 5:
        rejected['opening>5'] += 1
        return False
    it = {'category': category, 'subcategory': subcategory, 'text': t, 'tone': tone}
    if subject: it['subject'] = subject
    if book_id: it['book_id'] = book_id
    if lesson_id: it['lesson_id'] = lesson_id
    if level: it['level'] = level
    if phase: it['phase'] = phase
    if detail: it['detail'] = detail
    if src:
        url = SOURCES.get(src)
        if url: it['source_url'] = url
        elif src in INTERNAL_REF: it['source_ref'] = INTERNAL_REF[src]
    it['_origin'] = origin
    items.append(it)
    opening_count[op] += 1
    return True

def add_first(category, subcategory, variants, **kw):
    """Try phrasing variants in order; keep the first whose opening is still under the cap."""
    for v in variants:
        t = clean(v)
        if (kw.get('origin') == 'lesson' or opening_count[opening(t)] < 5) and not violations(t, 160):
            return add(category, subcategory, v, **kw)
    # report the reason of the first variant
    return add(category, subcategory, variants[0], **kw)

# ---------------------------------------------------------------- (a) hand-written
SUBJ_KEY = {'ادبیات': 'literature', 'عربی': 'arabic', 'تاریخ': 'history', 'جغرافیا': 'geography',
            'جامعه‌شناسی': 'sociology', 'فلسفه': 'philosophy', 'منطق': 'logic', 'روان‌شناسی': 'psychology',
            'اقتصاد': 'economy', 'ریاضی و آمار': 'math'}
hand_files = sorted(glob.glob(ROOT + '/tools/tips_content/*.txt'))
for fpath in hand_files:
    cat = sub = subj = None
    for raw in open(fpath, encoding='utf-8'):
        line = raw.rstrip('\n')
        if not line.strip(): continue
        if line.startswith('# '):
            h = line[2:].strip()
            if '|' in h:
                cat, s = [x.strip() for x in h.split('|', 1)]
                subj = SUBJ_KEY.get(s, s)
            else:
                cat, subj = h, None
            sub = None
            continue
        if line.startswith('## '):
            sub = line[3:].strip(); continue
        tone = 'practical'
        if line.startswith('[e]'):
            tone = 'encouraging'; line = line[3:]
        src = None
        m = re.search(r'\s@(\S+)\s*$', line)
        if m:
            src = m.group(1); line = line[:m.start()]
        detail = None
        if '||' in line:
            line, detail = line.split('||', 1)
        add(cat, sub or cat, line, tone=tone, detail=detail, subject=subj, src=src, origin='hand',
            allow_latin=bool(re.search(r'[A-Za-z]', line)))
n_hand = len(items)

# ---------------------------------------------------------------- shared lesson data
BOOK_SHORT = {
 'farsi10': 'فارسی ۱', 'farsi11': 'فارسی ۲', 'farsi12': 'فارسی ۳', 'negaresh11': 'نگارش ۲', 'negaresh12': 'نگارش ۳',
 'fonoon10': 'فنون ۱', 'fonoon11': 'فنون ۲', 'fonoon12': 'فنون ۳', 'dini10': 'دینی ۱', 'dini11': 'دینی ۲', 'dini12': 'دینی ۳',
 'arabi10': 'عربی ۱', 'arabi11': 'عربی ۲', 'arabi12': 'عربی ۳', 'riazi10': 'ریاضی ۱', 'riazi11': 'ریاضی ۲', 'riazi12': 'ریاضی ۳',
 'joghrafi10': 'جغرافیای دهم', 'joghrafi11': 'جغرافیای یازدهم', 'joghrafi12': 'جغرافیای دوازدهم',
 'tarikh10': 'تاریخ ۱', 'tarikh11': 'تاریخ ۲', 'tarikh12': 'تاریخ ۳', 'jameeh10': 'جامعه‌شناسی ۱', 'jameeh11': 'جامعه‌شناسی ۲',
 'jameeh12': 'جامعه‌شناسی ۳', 'eqtesad10': 'اقتصاد', 'mantegh10': 'منطق', 'english10': 'انگلیسی ۱', 'english11': 'انگلیسی ۲',
 'english12': 'انگلیسی ۳', 'ravan11': 'روان‌شناسی', 'falsafe11': 'فلسفه ۱', 'falsafe12': 'فلسفه ۲'}

def kind_of(book_id, lesson):
    p = re.sub(r'\d+', '', book_id)
    t = lesson['title_fa']
    if p == 'fonoon':
        if any(k in t for k in ['وزن', 'قافیه', 'پایه‌های آوایی', 'اختیارات']): return 'aruz'
        if 'سبک' in t: return 'sabk'
        if 'تاریخ ادبیات' in t or 'زبان و ادبیات فارسی در سده' in t: return 'tarikh_adab'
        if 'مبانی تحلیل' in t or 'سازه‌ها' in t: return 'tahlil_matn'
        return 'arayeh'
    return {'farsi': 'farsi', 'negaresh': 'negaresh', 'dini': 'dini', 'arabi': 'arabic', 'riazi': 'math',
            'joghrafi': 'geography', 'tarikh': 'history', 'jameeh': 'sociology', 'eqtesad': 'economy',
            'mantegh': 'logic', 'english': 'english', 'ravan': 'psychology', 'falsafe': 'philosophy'}[p]

SUBJECT_OF_KIND = {'aruz': 'literature', 'sabk': 'literature', 'tarikh_adab': 'literature', 'tahlil_matn': 'literature',
                   'arayeh': 'literature', 'farsi': 'farsi', 'negaresh': 'negaresh', 'dini': 'dini', 'arabic': 'arabic',
                   'math': 'math', 'geography': 'geography', 'history': 'history', 'sociology': 'sociology',
                   'economy': 'economy', 'logic': 'logic', 'english': 'english', 'psychology': 'psychology',
                   'philosophy': 'philosophy'}
# test-table subject keys in standards
TEST_SUBJ = {'literature': 'literature', 'arabic': 'arabic', 'math': 'math', 'logic': 'philosophy_logic',
             'philosophy': 'philosophy_logic', 'sociology': 'sociology', 'psychology': 'psychology',
             'economy': 'economy', 'history': 'history', 'geography': 'geography'}
PACE = std['pacing_sec_per_test']
PACE_OF = {'literature': PACE['literature'], 'arabic': PACE['arabic'], 'math': PACE['math'], 'logic': PACE['philosophy_logic'],
           'philosophy': PACE['philosophy_logic'], 'sociology': PACE['sociology_psychology'],
           'psychology': PACE['sociology_psychology'], 'economy': PACE['economy'], 'history': PACE['history_geography'],
           'geography': PACE['history_geography']}
# consolidation session new-test counts per level (strategy_v4 consolidation_session)
NEW_TESTS = {'very_weak': 8, 'weak': 10, 'medium': 15, 'good': 20, 'excellent': 25}
TASHRIHI_PER30 = {'very_weak': 5, 'weak': 6, 'medium': 8, 'good': 10, 'excellent': 12}
ANALYSIS = std['analysis_ratio_of_solve_time']['learning']
SKILL_KINDS = {'aruz', 'math', 'arabic', 'logic'}

def tests_for_lesson(kind, level):
    """Derived: v4 consolidation_session — new-lesson tests per session; حفظی = 2 lessons/session,
    psychology & philosophy = 1 lesson/session, skill subjects = half lesson/session with test factor 0.65."""
    subj = SUBJECT_OF_KIND[kind]
    if subj not in TEST_SUBJ: return None
    t = NEW_TESTS[level]
    if kind in SKILL_KINDS: return int(round(t * 2 * 0.65))
    if subj in ('psychology', 'philosophy'): return t
    return int(math.ceil(t / 2))

def tashrihi_q(minutes, level):
    tm = max(10, round(minutes * 0.25 / 5) * 5)
    return tm, max(2, int(round(TASHRIHI_PER30[level] * tm / 30)))

week_start = {w['week_n']: w['start_jalali'] for w in strat['weekly_syllabus']['weeks']}

def ranges_fmt(rs):
    out = []
    for a, b in rs:
        out.append(f'ص {fa(a)}' if a == b else f'ص {fa(a)} تا {fa(b)}')
    return '، '.join(out)

def merge_ranges(secs):
    rs = []
    for s in secs:
        a, b = s['start_page'], s['end_page']
        if rs and a <= rs[-1][1] + 1: rs[-1][1] = max(rs[-1][1], b)
        else: rs.append([a, b])
    return rs

def skip_sections(lesson, scope):
    out = []
    for s in lesson['sections']:
        if scope == 'konkur':
            if s['must_read_konkur'] is False or (s['must_read_konkur'] is None and s['must_read'] is False): out.append(s)
        else:
            if s['must_read_nahaei'] is False or (s['must_read_nahaei'] is None and s['must_read'] is False): out.append(s)
    return out

def book_excl(book_id, scope):
    return [e for e in excl['books'].get(book_id, []) if e['scope'] in (scope, 'both')]

# per-kind method sentences (grounded in methods_content subject methods)
KIND_TASTI = MC.KIND_TASTI
KIND_TASHRIHI = MC.KIND_TASHRIHI
TOPIC = {}
for bid, tm in s5['topic_maps'].items():
    if 'lessons' in tm:
        for k, v in tm['lessons'].items(): TOPIC[(bid, int(k))] = v

# ---------------------------------------------------------------- (b) lesson-specific tips
# Every lesson tip names subject + grade + lesson number (LABEL + «درس n»); facts only from books.json,
# exclusions.json, strategy*.json and standards.json.
GRADE_FA = {10: 'دهم', 11: 'یازدهم', 12: 'دوازدهم'}
SUBJ_BOOK_FA = {'farsi': 'فارسی', 'negaresh': 'نگارش', 'fonoon': 'علوم و فنون', 'dini': 'دینی', 'arabi': 'عربی',
                'riazi': 'ریاضی و آمار', 'joghrafi': 'جغرافیای', 'tarikh': 'تاریخ', 'jameeh': 'جامعه‌شناسی',
                'eqtesad': 'اقتصاد', 'mantegh': 'منطق', 'english': 'انگلیسی', 'ravan': 'روان‌شناسی', 'falsafe': 'فلسفهٔ'}
def label_of(bk):
    p = re.sub(r'\d+', '', bk['id'])
    return f"{SUBJ_BOOK_FA[p]} {GRADE_FA[bk['grade']]}"
NOTE_SHORT = {'بیشتر بدانیم/برای مطالعه': 'بیشتر بدانیم و برای مطالعه', 'خودارزیابی/پرسش‌های پایان درس': 'پرسش‌های پایان درس'}
def note_short(n):
    if n.startswith('آیات ابتدای درس'): return 'آیات ابتدای درس'
    return deparen(NOTE_SHORT.get(n, n))

def fit(builder, title, maxlen=160):
    """builder(ref) -> text; ref always has label + lesson number; title shortened, then dropped, to fit."""
    for tl in (len(title), 30, 20, 0):
        tt = title if tl >= len(title) else (cut(title, tl) + '…' if tl else '')
        txt = builder(tt)
        if len(clean(txt)) <= maxlen: return txt
    return builder('')

n_before_lessons = len(items)
methods_lessons = []
for bk in books:
    bid = bk['id']; LAB = label_of(bk)
    in_konkur = bk.get('in_konkur')
    nahaei = bk.get('is_final_exam')
    cat_lesson = 'تستی خواندن' if in_konkur else 'تشریحی خواندن (نهایی)'
    for L in bk['lessons']:
        n = L['n']; title = deparen(L['title_fa']); lid = f'{bid}_{n}'
        kind = kind_of(bid, L); subj = SUBJECT_OF_KIND[kind]
        p1, p2, pages = L['start_page'], L['end_page'], L['pages']
        mins = L['minutes_by_level']
        common = dict(subject=subj, book_id=bid, lesson_id=lid, origin='lesson')
        allow_latin = bid.startswith('english')
        def R(tt):  # lesson reference
            return f'{LAB}، درس {fa(n)}' + (f' «{tt}»' if tt else '')
        # 1. page budget + tests by level
        for lv in LEVELS:
            m = mins[lv]
            tc = tests_for_lesson(kind, lv) if in_konkur else None
            per_page = m / max(1, pages)
            if tc:
                tail = f'{fa(tc)} تست آموزشی همان روز'
            else:
                tm, q = tashrihi_q(m, lv)
                tail = f'{fa(q)} سؤال تشریحی در {fa(tm)} دقیقه'
            blocks = std['blocks']['app_default_by_level'][lv]['block']
            nblk = max(1, math.ceil(m / blocks))
            per_blk = int(5 * round(m / nblk / 5))
            split = f'در {fa(nblk)} بلوک حدود {fa(per_blk)} دقیقه‌ای' if nblk > 1 else 'در یک بلوک'
            add(cat_lesson, 'بودجهٔ صفحه و تست',
                fit(lambda tt: f'{R(tt)}، سطح {LV_FA[lv]}: {fa(pages)} صفحه حدود {fa(m)} دقیقه {split}، بعد {tail}.', title),
                level=lv, detail=f'زمان از minutes_by_level کتاب؛ حدود {fa(round(per_page,1))} دقیقه برای هر صفحه. تعداد تست مشتق از الگوی جلسهٔ تثبیت.',
                src='books', allow_latin=allow_latin, **common)
        # 2. skip ranges (konkur)
        if in_konkur:
            sk = skip_sections(L, 'konkur')
            if sk:
                names = '، '.join(sorted(set(note_short(s['note_fa']) for s in sk)))
                rs = cut(ranges_fmt(merge_ranges(sk)), 60)
                add('تستی خواندن', 'بخش‌های حذفی کنکور',
                    fit(lambda tt: f'{R(tt)}: برای کنکور {cut(names, 45)} یعنی {rs} را رد شو.', title),
                    src='books', allow_latin=allow_latin, **common)
            else:
                add('تستی خواندن', 'بخش‌های حذفی کنکور',
                    fit(lambda tt: f'{R(tt)} برای کنکور بخش حذفی ندارد؛ ص {fa(p1)} تا {fa(p2)} را کامل بخوان.', title),
                    src='books', allow_latin=allow_latin, **common)
        # 3. skip ranges (nahaei)
        if nahaei:
            sk = skip_sections(L, 'nahaei')
            if sk:
                names = '، '.join(sorted(set(note_short(s['note_fa']) for s in sk)))
                rs = cut(ranges_fmt(merge_ranges(sk)), 55)
                add('تشریحی خواندن (نهایی)', 'بخش‌های حذفی نهایی',
                    fit(lambda tt: f'{R(tt)}: برای نهایی {cut(names, 40)} یعنی {rs} لازم نیست.', title),
                    src='books', allow_latin=allow_latin, **common)
            fa_sec = [s for s in L['sections'] if s['must_read_nahaei'] is True and s['must_read_konkur'] is False]
            if fa_sec and in_konkur:
                names = '، '.join(sorted(set(note_short(s['note_fa']) for s in fa_sec)))
                rs = cut(ranges_fmt(merge_ranges(fa_sec)), 50)
                add('تشریحی خواندن (نهایی)', 'فقط برای نهایی',
                    fit(lambda tt: f'{R(tt)}: {cut(names, 35)} یعنی {rs} فقط برای نهایی است؛ در دور تشریحی بخوانش.', title),
                    src='books', allow_latin=allow_latin, **common)
        # 4. method tasti / tashrihi by kind
        if in_konkur and kind in KIND_TASTI:
            for i, sent in enumerate(KIND_TASTI[kind][:2]):
                add('تستی خواندن', 'روش این درس', fit(lambda tt: f'{R(tt)}: {sent}', title),
                    src=MC.KIND_SRC.get(kind), allow_latin=allow_latin, **common)
        if nahaei and kind in KIND_TASHRIHI:
            sent = KIND_TASHRIHI[kind][n % len(KIND_TASHRIHI[kind])]
            add('تشریحی خواندن (نهایی)', 'روش این درس', fit(lambda tt: f'تشریحی {R(tt)}: {sent}', title),
                src=MC.KIND_SRC.get(kind), allow_latin=allow_latin, **common)
        # 5. grammar topic (Arabic / English)
        tp = TOPIC.get((bid, n))
        if tp:
            tpc = deparen(tp)
            if bid.startswith('arabi'):
                add('کنکور انسانی', 'عربی',
                    fit(lambda tt: f'{R(tt)} قاعدهٔ {cut(tpc, 50)} دارد؛ هر نکته را با ترجمهٔ جمله‌های متن و پنج تست ترکیبی تثبیت کن.', title),
                    src='v5', **common)
            else:
                add('تشریحی خواندن (نهایی)', 'انگلیسی',
                    f'گرامر {LAB}، درس {fa(n)}: {cut(tpc, 70)}. هر ساختار را با سه جملهٔ خودت بنویس و با متن کتاب بسنج.',
                    src='v5', allow_latin=True, **common)
        # 6. review schedule dates
        wk = L.get('syllabus_week_v3')
        if wk and wk in week_start:
            d0 = jstr_to_date(week_start[wk])
            dts = [date_to_jstr(d0 + datetime.timedelta(days=k)) for k in (1, 3, 7, 14, 30)]
            add('مرور و فراموشی', 'زمان مرور هر درس',
                fit(lambda tt: f'{R(tt)} در هفتهٔ {fa(wk)} برنامه است؛ مرورها حدود {jdate_fa(dts[0])}، {jdate_fa(dts[1])}، {jdate_fa(dts[2])}، {jdate_fa(dts[3])} و {jdate_fa(dts[4])}.', title),
                detail='تاریخ‌ها از شروع هفتهٔ همان درس در برنامهٔ هفتگی اپ با فاصله‌های ۱، ۳، ۷، ۱۴ و ۳۰ روز حساب شده؛ اگر درس را روز دیگری خواندی، از همان روز بشمار.',
                src='cepeda', allow_latin=allow_latin, **common)
        # 7. weight / priority
        q = L['est_konkur_questions']
        if in_konkur and q and q > 0:
            add('کنکور انسانی', 'وزن درس‌ها',
                fit(lambda tt: f'{R(tt)} به تخمین اپ حدود {fa(round(q,1))} سؤال کنکور دارد و سختی‌اش {fa(L["difficulty"])} از ۵ است.', title),
                detail='برآورد اپ از تقسیم سؤال‌های کتاب بین درس‌ها به نسبت صفحه و وزن؛ عدد قطعی سنجش نیست.',
                src='books', allow_latin=allow_latin, **common)
        elif not in_konkur:
            if nahaei:
                txt = fit(lambda tt: f'{R(tt)} در دفترچهٔ تستی کنکور ۱۴۰۶ سؤال ندارد؛ آن را تشریحی و برای نهایی بخوان.', title)
            else:
                txt = fit(lambda tt: f'{R(tt)} نه در کنکور تستی است نه نهایی مؤثر دارد؛ اولویتش بعد از درس‌های اصلی است.', title)
            add('تشریحی خواندن (نهایی)', 'جایگاه درس', txt, src='books', allow_latin=allow_latin, **common)
        # 8. difficulty-driven
        if L['difficulty'] >= 5:
            add('تستی خواندن' if in_konkur else 'تشریحی خواندن (نهایی)', 'درس‌های سخت',
                fit(lambda tt: f'{R(tt)} سختی ۵ از ۵ دارد؛ در دو جلسه بخوانش و جلسهٔ اول را در پرانرژی‌ترین ساعت روز بگذار.', title),
                src='v4', allow_latin=allow_latin, **common)
        if L.get('notes_fa') and 'درس آزاد' in (L['notes_fa'] or ''):
            add('تشریحی خواندن (نهایی)', 'جایگاه درس', f'{LAB}، درس {fa(n)} درس آزاد ادبیات بومی است و محتوایش استانی است؛ از دبیر درس بپرس چه بخشی امتحان می‌شود.', src='books', **common)
        methods_lessons.append(MC.lesson_method(bk, L, kind, subj, lid, tests_for_lesson, PACE_OF, ANALYSIS,
                                                skip_sections, merge_ranges, book_excl, week_start, TOPIC.get((bid, n)), std))
    # book-level exclusion tips
    for scope, catn in (('konkur', 'تستی خواندن'), ('nahaei', 'تشریحی خواندن (نهایی)')):
        for e in book_excl(bid, scope):
            if e.get('lesson_n') is None and e.get('pages') is None:
                sec = deparen(e['section_fa']).replace('«', '').replace('»', '')
                sec = re.sub(r'^کل کتاب:\s*', 'کل کتاب ', sec)
                sec = cut(sec, 110)
                ok = add(catn, 'حذفیات کتاب', f'{LAB}، همهٔ درس‌ها، {"کنکور" if scope=="konkur" else "نهایی"}: {sec}',
                         subject=SUBJECT_OF_KIND[kind_of(bid, bk['lessons'][0])], book_id=bid, origin='lesson', src=None)
                if ok and 'source_url' not in items[-1]:
                    m = re.search(r'https?://\S+', e.get('source_url') or '')
                    if m: items[-1]['source_url'] = m.group(0)
n_lessons = len(items) - n_before_lessons

# tag hand-written tips that name a book + lesson (subject + grade + «درس n»)
FA2EN = str.maketrans('۰۱۲۳۴۵۶۷۸۹', '0123456789')
LABEL2BID = {label_of(bk): bk['id'] for bk in books}
lab_re = re.compile('(' + '|'.join(sorted(map(re.escape, LABEL2BID), key=len, reverse=True)) + r')، درس(?:‌های)? ([۰-۹]+)')
n_hand_tagged = 0
for it in items:
    if it.get('_origin') != 'hand': continue
    ms = lab_re.findall(it['text'])
    if not ms: continue
    bids = {LABEL2BID[m[0]] for m in ms}
    if len(bids) == 1:
        bid = bids.pop(); it['book_id'] = bid
        multi = ('درس‌های' in it['text']) or len({m[1] for m in ms}) > 1 or re.search(r'درس [۰-۹]+،? و ', it['text'])
        if not multi:
            it['lesson_id'] = f"{bid}_{ms[0][1].translate(FA2EN)}"
        n_hand_tagged += 1

# ---------------------------------------------------------------- (c) level x phase variants (only where numbers differ)
n_before_var = len(items)
PH = {'learning': ('پایه', 'یادگیری'), 'consolidation': ('پایه', 'تثبیت'), 'review_jambandi': ('جمع‌بندی', 'جمع‌بندی'),
      'mock_period': ('آخر', 'دورهٔ آزمون')}
SUBJ_FA = {'literature': 'ادبیات', 'math': 'ریاضی', 'arabic': 'عربی', 'philosophy_logic': 'فلسفه و منطق', 'sociology': 'جامعه‌شناسی',
           'psychology': 'روان‌شناسی', 'economy': 'اقتصاد', 'history': 'تاریخ', 'geography': 'جغرافیا'}
SUBJ_KEY2 = {'literature': 'literature', 'math': 'math', 'arabic': 'arabic', 'philosophy_logic': 'philosophy',
             'sociology': 'sociology', 'psychology': 'psychology', 'economy': 'economy', 'history': 'history', 'geography': 'geography'}
tbl = std['tests']['per_subject_daily_derived']['table']
for ph, (phase, phname) in PH.items():
    for sk, row in tbl[ph].items():
        for lv in LEVELS:
            add_first('تست‌زنی و تحلیل', 'تعداد تست روزانه', [
                f'{SUBJ_FA[sk]} در دورهٔ {phname}، سطح {LV_FA[lv]}: روزی حدود {fa(row[lv])} تست در روزهایی که این درس در برنامه است.',
                f'دورهٔ {phname} برای سطح {LV_FA[lv]}: {SUBJ_FA[sk]} روزی حدود {fa(row[lv])} تست.',
                f'سطح {LV_FA[lv]} در {phname}، {SUBJ_FA[sk]}: حدود {fa(row[lv])} تست در روز درس.',
                f'حدود {fa(row[lv])} تست {SUBJ_FA[sk]} در روز، برای سطح {LV_FA[lv]} در دورهٔ {phname}.',
                f'روزهای {SUBJ_FA[sk]} در {phname}: سطح {LV_FA[lv]} حدود {fa(row[lv])} تست بزند.'],
                level=lv, phase=phase, subject=SUBJ_KEY2[sk], origin='variant', src='standards',
                detail='عدد از جدول derived standards.json: میانهٔ تست روزانهٔ هر دوره × سهم سؤال درس × ضریب سطح؛ سقف ۴۰ تست در یک نوبت.')
RTP = std['reading_time_per_page']['app_min_per_page_first_pass']
RTP_FA = {'math': 'ریاضی', 'arabic': 'عربی', 'literature_fonoon': 'فنون', 'philosophy': 'فلسفه', 'logic': 'منطق', 'economy': 'اقتصاد',
          'sociology': 'جامعه‌شناسی', 'psychology': 'روان‌شناسی', 'history': 'تاریخ', 'geography': 'جغرافیا', 'farsi_general': 'فارسی عمومی',
          'dini': 'دینی', 'english': 'انگلیسی', 'negaresh': 'نگارش'}
for k, nm in RTP_FA.items():
    for i, lv in enumerate(LEVELS):
        v = RTP[k][i]
        p2 = RTP['review_pass_multiplier']['pass2']
        add_first('مدیریت زمان', 'زمان هر صفحه', [
            f'{nm} برای سطح {LV_FA[lv]}: دور اول حدود {fa(v)} دقیقه برای هر صفحه و دور دوم حدود {fa(round(v*p2,1))} دقیقه.',
            f'سطح {LV_FA[lv]} در {nm}: هر صفحه حدود {fa(v)} دقیقه در دور اول.',
            f'هر صفحهٔ {nm}، سطح {LV_FA[lv]}: حدود {fa(v)} دقیقه بار اول و حدود {fa(round(v*p2,1))} دقیقه بار دوم.'],
            level=lv, subject=k, origin='variant', src='standards')
cons = {'very_weak': (90, 10, 6, 40, 8, 10), 'weak': (100, 10, 10, 40, 10, 10), 'medium': (105, 10, 12, 35, 15, 10),
        'good': (110, 8, 15, 30, 20, 8), 'excellent': (110, 8, 20, 25, 25, 8)}
for lv, (tot, rv, rt, rd, nt, ts) in cons.items():
    add('تستی خواندن', 'جلسهٔ تثبیت', f'جلسهٔ {fa(tot)} دقیقه‌ای سطح {LV_FA[lv]}: {fa(rv)} دقیقه مرور، {fa(rt)} تست مرور، {fa(rd)} دقیقه درس تازه، {fa(nt)} تست تازه، {fa(ts)} دقیقه تشریحی.',
        level=lv, origin='variant', src='v4')
tash = {'very_weak': (40, 75, 5), 'weak': (40, 75, 6), 'medium': (30, 60, 8), 'good': (25, 45, 10), 'excellent': (20, 40, 12)}
for lv, (a, b, c) in tash.items():
    add('تشریحی خواندن (نهایی)', 'تشریحی روزانه', f'تشریحی روزانهٔ سطح {LV_FA[lv]}: روز مدرسه {fa(a)} دقیقه، روز خانه {fa(b)} دقیقه، حدود {fa(c)} سؤال در هر ۳۰ دقیقه.', level=lv, origin='variant', src='v4')
vocab = {'very_weak': (8, 8, 40, '۱۵'), 'weak': (12, 10, 50, '۱۵ تا ۲۰'), 'medium': (15, 12, 60, '۲۰'), 'good': (20, 15, 80, '۲۰ تا ۲۵')}
for lv, (e_, a_, cap, mn) in vocab.items():
    add('لغت عربی و انگلیسی', 'لغت روزانه بر اساس سطح', f'لغت روزانهٔ سطح {LV_FA[lv]}: {fa(e_)} واژهٔ انگلیسی و {fa(a_)} واژهٔ عربی تازه، سقف مرور {fa(cap)} کارت، حدود {mn} دقیقه.', level=lv, origin='variant', src='v5')
blk = std['blocks']['app_default_by_level']
for lv in LEVELS:
    b = blk[lv]
    add('مدیریت زمان', 'طول بلوک بر اساس سطح', f'بلوک پیش‌فرض سطح {LV_FA[lv]}: {fa(b["block"])} دقیقه کار و {fa(b["break"])} دقیقه استراحت؛ بعد از {fa(b["long_break_after_blocks"])} بلوک {fa(b["long_break"])} دقیقه استراحت بلند.', level=lv, origin='variant', src='standards')
mult = std['tests']['level_multiplier']
ana_t = std['analysis_ratio_of_solve_time']['timed']
for lv in LEVELS:
    add('تست‌زنی و تحلیل', 'زمان تحلیل بر اساس سطح', f'سطح {LV_FA[lv]}: تحلیل تست آموزشی حدود {fa(ANALYSIS[lv])} برابر و تحلیل آزمون زمان‌دار حدود {fa(ana_t[lv])} برابر زمان حل.', level=lv, origin='variant', src='standards')
passes = std['passes']['realistic_for_266_days']
for lv in LEVELS:
    add('مرور و فراموشی', 'تعداد دور', f'برای سطح {LV_FA[lv]} برنامهٔ اپ {fa(passes[lv])} دور کامل کتاب‌ها را می‌چیند؛ دور دوم حدود نصف و دور سوم حدود یک‌سوم وقت دور اول.', level=lv, origin='variant', src='standards')
weak_plans = [('عربی', 12, 8), ('ریاضی و آمار', 10, 7), ('انگلیسی نهایی', 10, 6)]
for nm, vw, w in weak_plans:
    add('کنکور انسانی', 'برنامهٔ از صفر', f'{nm} از صفر برای سطح خیلی ضعیف حدود {fa(vw)} هفته برنامهٔ پیوسته دارد؛ آرام و پیوسته جلو برو.', level='very_weak', tone='encouraging', origin='variant', src='v3')
    add('کنکور انسانی', 'برنامهٔ از صفر', f'سطح ضعیف در {nm} حدود {fa(w)} هفته کار منظم لازم دارد تا پایه بسته شود.', level='weak', origin='variant', src='v3')
add('خواب و تغذیه', 'نوروز', 'در نوروز برنامهٔ اپ برای داوطلب ضعیف ۱۰ تا ۱۲ ساعت مطالعه در روز می‌گذارد، با چند روز استراحت محدود مثل ۲۹ اسفند و ۱ و ۷ فروردین.', phase='نوروز', origin='variant', src='standards')
add('مدیریت زمان', 'نوروز', 'نوروز فرصت جمع‌بندی پایه‌ها و رفع ضعف است؛ روزهای خانه بیشتر است، پس بلوک‌های سنگین را آن‌جا بگذار.', phase='نوروز', origin='variant', src='standards')
add('مدیریت زمان', 'آخر', 'در ۱۴ روز آخر ۲ تا ۳ آزمون کامل ساعت ۸ صبح بده، همان روز تحلیل کن و منبع تازه باز نکن.', phase='آخر', origin='variant', src='standards')
add('خواب و تغذیه', 'آخر', 'از ۷ تا ۱۴ روز مانده به کنکور، ساعت خواب را هر بار ۱۵ تا ۳۰ دقیقه جلو بکش تا به بیداری ۶ برسی.', phase='آخر', origin='variant', src='standards')
n_var = len(items) - n_before_var

# ---------------------------------------------------------------- dedupe (normalize + char 4-gram Jaccard > 0.8)
def norm(t):
    t = re.sub(r'[\u064B-\u0652\u200c]', '', t)
    t = t.replace('ي', 'ی').replace('ك', 'ک')
    t = re.sub(r'[^\w\s]', ' ', t)
    return re.sub(r'\s+', ' ', t).strip()

def shingles(t, k=4):
    t = norm(t)
    return {t[i:i+k] for i in range(max(1, len(t) - k + 1))}

groups = collections.defaultdict(list)
for i, it in enumerate(items):
    # lesson tips are compared only within their own lesson (different lessons are different facts)
    g = ('lesson', it.get('lesson_id') or it.get('book_id'), it.get('level')) if it.get('_origin') == 'lesson' else ((it.get('level'), it.get('phase'), it.get('subject')) if it.get('_origin') == 'variant' else (it.get('level'), it.get('phase')))
    groups[g].append(i)
drop = set(); dup_pairs = 0
exact = {}
for i, it in enumerate(items):
    key = (norm(it['text']), it.get('level'), it.get('phase'))
    if key in exact: drop.add(i)
    else: exact[key] = i
for g, idxs in groups.items():
    sh = {i: shingles(items[i]['text']) for i in idxs if i not in drop}
    inv = collections.defaultdict(list)
    for i, s in sh.items():
        for x in s: inv[x].append(i)
    kept = []
    for i in idxs:
        if i in drop: continue
        si = sh[i]
        cand = collections.Counter()
        for x in si:
            lst = inv[x]
            if len(lst) > 400: continue
            for j in lst:
                if j < i: cand[j] += 1
        is_dup = False
        for j, c in cand.items():
            if j in drop: continue
            sj = sh[j]
            if c / (len(si) + len(sj) - c) > 0.8:
                is_dup = True; break
        if is_dup:
            drop.add(i); dup_pairs += 1
dropped_by_origin = collections.Counter(items[i]['_origin'] for i in drop)
dropped_examples = [items[i]['text'] for i in sorted(drop)][:8]
final = [it for i, it in enumerate(items) if i not in drop]

# ids
cat_code = {}
for it in final:
    c = it['category']
    if c not in cat_code: cat_code[c] = f'c{len(cat_code)+1:02d}'
seq = collections.Counter()
for it in final:
    seq[it['category']] += 1
    it['id'] = f'{cat_code[it["category"]]}-{seq[it["category"]]:05d}'
origin_counts = collections.Counter(it.pop('_origin') for it in final)
ORDER = ['id', 'category', 'subcategory', 'subject', 'book_id', 'lesson_id', 'level', 'phase', 'text', 'detail', 'tone', 'source_url', 'source_ref']
final = [{k: it[k] for k in ORDER if k in it} for it in final]

REQ = ['تشریحی خواندن (نهایی)', 'تستی خواندن', 'تست‌زنی و تحلیل', 'کنکور انسانی', 'فرهنگیان', 'سرباز معلم', 'ترمیم معدل',
       'استرس و اضطراب امتحان', 'مدیریت زمان', 'وقت تلف نکردن و گوشی', 'اهمال‌کاری', 'کمال‌گرایی', 'انگیزه و پیوستگی',
       'مرور و فراموشی', 'لغت عربی و انگلیسی', 'خواب و تغذیه', 'فیلم آموزشی', 'شب امتحان و روز کنکور',
       'برای کسی که از صفر شروع می‌کند']
cat_counts = collections.Counter(it['category'] for it in final)
missing = [c for c in REQ if cat_counts[c] == 0]

meta = {'schema': 'tips v1', 'generated_jalali': '1405/09/09', 'generator': 'tools/build_tips.py', 'count': len(final),
        'target_note_fa': 'هدف اولیهٔ ۱۰ هزار عمداً پر نشده؛ فقط نکته‌های واقعی و غیرتکراری نگه داشته شده‌اند.',
        'counts_by_origin': {'hand_written': origin_counts['hand'], 'lesson_specific': origin_counts['lesson'], 'level_phase_variants': origin_counts['variant']},
        'categories': {c: cat_counts[c] for c in REQ}, 'missing_categories': missing,
        'levels': LEVELS, 'phases': ['پایه', 'جمع‌بندی', 'نوروز', 'آخر'],
        'rules_fa': 'متن حداکثر ۱۶۰ نویسه، بی‌پرانتز، رقم فارسی جز متن انگلیسی، بی‌نام استاد و مؤسسه و محصول، بی‌عبارت دلسردکننده؛ در نکته‌های دست‌نویس هر سه‌واژهٔ آغازین حداکثر ۵ بار، جز نکته‌هایی که با نام درس و پایه و شمارهٔ درس شروع می‌شوند؛ تکراری‌ها با شباهت ۴-گرم نویسه‌ای بیش از ۰٫۸ حذف شده‌اند: نکته‌های درسی فقط درون همان درس و سطح، نکته‌های سطحی درون همان سطح و دوره و درس. نکته‌های درسی همیشه نام درس، پایه و شمارهٔ درس را دارند.',
        'level_note_fa': 'آیتم‌های دارای level فقط برای همان سطح نمایش داده شوند؛ آیتم بی‌level برای همه است.',
        'source_ref_note_fa': 'source_ref یعنی داده از فایل‌های پژوهشی خود اپ آمده است.'}
out = {'meta': meta, 'items': final}
json.dump(out, open(D + '/tips.json', 'w', encoding='utf-8'), ensure_ascii=False, indent=0)
with gzip.open(D + '/tips.json.gz', 'wt', encoding='utf-8') as g:
    json.dump(out, g, ensure_ascii=False, separators=(',', ':'))

# ---------------------------------------------------------------- methods.json
def _fa_methods(o):
    if isinstance(o, dict):
        return {k: (_fa_methods(v) if k not in ('source', 'sources', 'lesson_id', 'book_id', 'content_type', 'subject', 'kind', 'scope', 'title_fa') else v) for k, v in o.items()}
    if isinstance(o, list): return [_fa_methods(x) for x in o]
    if isinstance(o, str) and not re.search(r'[A-Za-z]', o): return deparen(fa(o)) if re.search(r'[()]', o) else fa(o)
    return o
methods_lessons = _fa_methods(methods_lessons)
methods = {'schema': 'methods v1', 'generated_jalali': '1405/09/09', 'generator': 'tools/build_tips.py + tools/methods_content.py',
           'legend_fa': MC.LEGEND, 'levels': LEVELS, 'subjects': MC.subject_methods(std, s5), 'lessons': methods_lessons}
json.dump(methods, open(D + '/methods.json', 'w', encoding='utf-8'), ensure_ascii=False, indent=1)

stats = {'n_items_before_dedupe': len(items), 'dedup_removed': len(drop), 'rejected': dict(rejected),
         'reject_examples': dict(reject_examples), 'origin': dict(origin_counts), 'cat_counts': dict(cat_counts),
         'missing': missing, 'methods_subjects': len(methods['subjects']), 'n_hand_tagged_lesson_or_book': n_hand_tagged, 'dropped_by_origin': dict(dropped_by_origin), 'dropped_examples': dropped_examples, 'methods_lessons': len(methods_lessons),
         'n_with_source_url': sum(1 for x in final if 'source_url' in x), 'n_with_source_ref': sum(1 for x in final if 'source_ref' in x),
         'sub_counts': collections.Counter((x['category'], x['subcategory']) for x in final).most_common()}
json.dump(stats, open(ROOT + '/tools/tips_build_stats.json', 'w', encoding='utf-8'), ensure_ascii=False, indent=1, default=str)
print(json.dumps({k: v for k, v in stats.items() if k not in ('sub_counts', 'reject_examples')}, ensure_ascii=False, indent=1))
