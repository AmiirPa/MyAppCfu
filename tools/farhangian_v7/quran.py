"""Quran text with full harakat from Tanzil «quran-simple» (alquran.cloud JSON), used for the Dini review lessons.
Set QURAN_JSON to the file; default is the shared workspace copy."""
import json, os

PATH = os.environ.get('QURAN_JSON', '/workspace/work/v7de-src/quran-simple.json')
_d = json.load(open(PATH))['data']['surahs']
Q = {(s['number'], a['numberInSurah']): a['text'].replace('\ufeff', '') for s in _d for a in s['ayahs']}
NAMES = {3: 'آل‌عمران', 2: 'بقره', 17: 'اسراء', 24: 'نور', 29: 'عنکبوت', 30: 'روم', 31: 'لقمان', 33: 'احزاب', 35: 'فاطر',
         39: 'زمر', 48: 'فتح', 63: 'منافقون', 65: 'طلاق'}
FA = str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹')


def clean(t):
    for m in (' ۖ', ' ۗ', ' ۚ', ' ۛ', ' ۙ', ' ۘ', '۞ ', ' ۩'):
        t = t.replace(m, '')
    return t


def frag(s, a, w0=None, w1=None):
    """Exact fragment of an ayah by word positions [w0, w1) of the Tanzil text (no retyping of Arabic)."""
    w = clean(Q[(s, a)]).split(' ')
    return ' '.join(w[w0 or 0: w1 if w1 is not None else len(w)])


def ref(s, a):
    return f'{NAMES[s]}، {str(a).translate(FA)}'


def A(s, a, start=None, end=None):
    return f'﴿{frag(s, a, start, end)}﴾ ({ref(s, a)})'
