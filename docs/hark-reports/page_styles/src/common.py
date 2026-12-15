ZWJ = "\u200d"
FONTS = """
@font-face{font-family:Vaz;src:url(Vazirmatn-Regular.ttf);font-weight:400}
@font-face{font-family:Vaz;src:url(Vazirmatn-Bold.ttf);font-weight:700}
@font-face{font-family:Vaz;src:url(Vazirmatn-Black.ttf);font-weight:900}
@font-face{font-family:Naskh;src:url(NotoNaskhArabic-VF.ttf);font-weight:400 700}
*{box-sizing:border-box;margin:0;padding:0}
html,body{width:360px;height:780px;overflow:hidden}
body{font-family:Vaz;direction:rtl;-webkit-font-smoothing:antialiased;position:relative}
.ar{font-family:Naskh;font-feature-settings:"kern"}
.status{height:26px;display:flex;justify-content:space-between;align-items:center;padding:0 18px;font-size:12px;font-weight:700;direction:ltr}
.status .r{display:flex;gap:5px;align-items:center}
.navpill{position:absolute;bottom:6px;left:50%;transform:translateX(-50%);width:110px;height:4px;border-radius:2px}
svg.i{width:22px;height:22px;fill:none;stroke:currentColor;stroke-width:1.9;stroke-linecap:round;stroke-linejoin:round;flex:none}
"""

# simple stroke icons (24 grid)
ICON = {
 "close": '<path d="M6 6l12 12M18 6L6 18"/>',
 "bookmark": '<path d="M7 4h10v16l-5-4-5 4z"/>',
 "bulb": '<path d="M9 18h6M10 21h4M12 3a6 6 0 0 0-3.5 10.9c.6.5 1 1.2 1 2V16h5v-.1c0-.8.4-1.5 1-2A6 6 0 0 0 12 3z"/>',
 "style": '<rect x="4" y="4" width="7" height="7" rx="1.5"/><rect x="13" y="4" width="7" height="7" rx="1.5"/><rect x="4" y="13" width="7" height="7" rx="1.5"/><rect x="13" y="13" width="7" height="7" rx="1.5"/>',
 "back": '<path d="M9 6l6 6-6 6"/>',   # RTL: points right = previous
 "next": '<path d="M15 6l-6 6 6 6"/>',
 "check": '<path d="M5 12.5l4.5 4.5L19 7.5"/>',
 "warn": '<path d="M12 4l9 16H3z"/><path d="M12 10v4.5M12 17.2v.1"/>',
 "eye": '<path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12z"/><circle cx="12" cy="12" r="2.8"/>',
 "text": '<path d="M5 6h14M12 6v13M9 19h6"/>',
 "pen": '<path d="M4 20l1-4L16 5l3 3L8 19z"/><path d="M14 7l3 3"/>',
 "list": '<path d="M9 6h11M9 12h11M9 18h11"/><circle cx="4.5" cy="6" r="1"/><circle cx="4.5" cy="12" r="1"/><circle cx="4.5" cy="18" r="1"/>',
 "grid": '<rect x="3.5" y="4" width="17" height="16" rx="2"/><path d="M3.5 9.5h17M3.5 15h17M12 4v16"/>',
 "card": '<rect x="5" y="3.5" width="14" height="17" rx="2.5"/><path d="M9 9h6M9 13h4"/>',
 "moon": '<path d="M19 14.5A7.5 7.5 0 0 1 9.5 5a7.5 7.5 0 1 0 9.5 9.5z"/>',
 "book": '<path d="M12 6.5C10 5 7 4.5 3.5 5v13c3.5-.5 6.5 0 8.5 1.5 2-1.5 5-2 8.5-1.5V5C17 4.5 14 5 12 6.5zM12 6.5v13"/>',
 "rows": '<rect x="4" y="4" width="16" height="7" rx="2"/><rect x="4" y="13" width="16" height="7" rx="2"/>',
 "swipe": '<rect x="7" y="4" width="10" height="16" rx="2"/><path d="M3 8v8M21 8v8"/>',
 "pages": '<path d="M4 5h7v14H4zM13 5h7v14h-7z"/>',
 "compact": '<path d="M8 9l4-4 4 4M8 15l4 4 4-4"/>',
 "focus": '<path d="M4 9V5h4M20 9V5h-4M4 15v4h4M20 15v4h-4"/><circle cx="12" cy="12" r="3"/>',
 "qa": '<path d="M4 5h11v8H8l-4 3z"/><path d="M15 9h5v8l-3-2h-6v-2"/>',
 "spark": '<path d="M12 3v4M12 17v4M3 12h4M17 12h4M6 6l2.5 2.5M15.5 15.5L18 18M6 18l2.5-2.5M15.5 8.5L18 6"/>',
 "vswipe": '<rect x="5" y="7" width="14" height="10" rx="2"/><path d="M8 3h8M8 21h8"/>',
 "twocol": '<rect x="3.5" y="4.5" width="17" height="15" rx="2"/><path d="M12 4.5v15M6 8.5h3.5M6 11.5h3.5M14.5 8.5H18M14.5 11.5H18"/>',
 "note": '<path d="M5 4h14v11l-5 5H5z"/><path d="M14 20v-5h5"/>',
}
def icon(name, cls="i", style=""):
    return f'<svg class="{cls}" viewBox="0 0 24 24" style="{style}">{ICON[name]}</svg>'

MAN_C = "#2F6FC0"
WOMAN_C = "#D6457E"
def man(h=28, c=MAN_C):
    return (f'<svg viewBox="0 0 20 30" height="{h}" style="flex:none">'
            f'<circle cx="10" cy="6" r="4.6" fill="{c}"/>'
            f'<rect x="3.5" y="12" width="13" height="17" rx="5.5" fill="{c}"/></svg>')
def woman(h=28, c=WOMAN_C):
    # headscarf: hood around the face flowing to the shoulders, face visible, then dress
    return (f'<svg viewBox="0 0 20 30" height="{h}" style="flex:none">'
            f'<path d="M10 0.8c3.6 0 6 2.6 6 6.2 0 2.2-.8 3.8-1.8 5l2.6 3.2H3.2l2.6-3.2C4.8 10.8 4 9.2 4 7 4 3.4 6.4.8 10 .8z" fill="{c}"/>'
            f'<ellipse cx="10" cy="7" rx="3.1" ry="3.6" fill="#FBE3D3"/>'
            f'<path d="M5 14h10l3.2 15H1.8z" fill="{c}"/></svg>')

# Lesson data (from app lesson arabic0-00-paye-08-mozare, step 3, verbatim)
# (pronoun, prefix, stem, ending, meaning, gender m/f/b, person, number)
FORMS = [
 ("أَنا",   "أَ", "ذْهَبُ", "",    "می‌روم",            "b","متکلم","مفرد"),
 ("نَحْنُ", "نَ", "ذْهَبُ", "",    "می‌رویم",           "b","متکلم","جمع"),
 ("أَنْتَ", "تَ", "ذْهَبُ", "",    "می‌روی (مرد)",      "m","مخاطب","مفرد"),
 ("أَنْتِ", "تَ", "ذْهَب", "ینَ",  "می‌روی (زن)",       "f","مخاطب","مفرد"),
 ("أَنْتُما","تَ","ذْهَب", "انِ",  "می‌روید (دو نفر)",  "b","مخاطب","مثنی"),
 ("أَنْتُمْ","تَ","ذْهَب", "ونَ",  "می‌روید (مردان)",   "m","مخاطب","جمع"),
 ("أَنْتُنَّ","تَ","ذْهَبْ","نَ",  "می‌روید (زنان)",    "f","مخاطب","جمع"),
 ("هُوَ",   "یَ", "ذْهَبُ", "",    "می‌رود",            "m","غائب","مفرد"),
 ("هِیَ",   "تَ", "ذْهَبُ", "",    "می‌رود (زن)",       "f","غائب","مفرد"),
 ("هُما",   "یَ", "ذْهَب", "انِ",  "می‌روند (دو مرد)",  "m","غائب","مثنی"),
 ("هُما",   "تَ", "ذْهَب", "انِ",  "می‌روند (دو زن)",   "f","غائب","مثنی"),
 ("هُمْ",   "یَ", "ذْهَب", "ونَ",  "می‌روند (مردان)",   "m","غائب","جمع"),
 ("هُنَّ",  "یَ", "ذْهَبْ","نَ",   "می‌روند (زنان)",    "f","غائب","جمع"),
]

NONJOIN = set("اأإآدذرزوؤژة")
HARAKAT = set("\u064b\u064c\u064d\u064e\u064f\u0650\u0651\u0652")
def _lastbase(t):
    for ch in reversed(t):
        if ch not in HARAKAT: return ch
    return ""
def verb(pre, stem, end, pc=None, ec=None, cls="ar"):
    """Arabic verb; prefix/ending may be coloured. ZWJ keeps joining across spans (only after dual-joining letters)."""
    segs=[(t,c) for t,c in ((pre,pc),(stem,None),(end,ec)) if t]
    if not pc and not ec:
        return f'<span class="{cls}">{"".join(t for t,_ in segs)}</span>'
    out=[]
    for i,(t,c) in enumerate(segs):
        a = ZWJ if i>0 and _lastbase(segs[i-1][0]) not in NONJOIN else ""
        b = ZWJ if i<len(segs)-1 and _lastbase(t) not in NONJOIN else ""
        st = f' style="color:{c}"' if c else ""
        out.append(f'<span{st}>{a}{t}{b}</span>')
    return f'<span class="{cls}">{"".join(out)}</span>'

def plain(pre, stem, end):
    return pre + stem + end

def page(css, body, bg):
    return f'<!doctype html><html lang="fa" dir="rtl"><head><meta charset="utf-8"><style>{FONTS}body{{background:{bg}}}{css}</style></head><body>{body}</body></html>'

def status(color):
    return (f'<div class="status" style="color:{color}"><span>19:27</span>'
            f'<span class="r"><svg width="16" height="11" viewBox="0 0 16 11"><path d="M1 10h2V7H1zM5 10h2V5H5zM9 10h2V3H9zM13 10h2V1h-2z" fill="{color}"/></svg>'
            f'<svg width="22" height="11" viewBox="0 0 22 11"><rect x=".5" y=".5" width="18" height="10" rx="2.5" fill="none" stroke="{color}"/><rect x="2" y="2" width="9" height="7" rx="1.2" fill="{color}"/><rect x="19.5" y="3.5" width="1.6" height="4" rx=".6" fill="{color}"/></svg></span></div>')
