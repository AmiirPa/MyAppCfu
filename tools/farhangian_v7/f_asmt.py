"""Figures for the ارزیابی شایستگی and plan lessons."""

ISF = "گزارش رسمی دانشگاه فرهنگیان اصفهان، ۶ آبان ۱۴۰۵: https://cfu.ac.ir/esfahan/fa/news/282208"
S = "تألیفی (قالب پاسخ پیشنهادی؛ بدون منبع رسمی)"
P = "دفترچهٔ فرهنگیان ۱۴۰۵، ص ۲۳ (وزن‌ها)؛ برنامهٔ زمانی تألیفی"


def _stations():
    st = [("۱", "امانات", "admin"), ("۲", "پذیرش", "admin"), ("۳", "مدارک", "admin"), ("۴", "پزشک", "admin"),
          ("۵", "بیان نوشتاری", "score"), ("۶", "روان‌شناختی", "score"), ("۷", "مصاحبه و موقعیت", "score")]
    p = ['<svg viewBox="0 0 340 230">',
         '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">هفت ایستگاه روز ارزیابی (۱۴۰۵)</text>']
    # row 1: stations 1-4 right to left; row 2: stations 5-7 right to left
    pos = []
    for i in range(4):
        pos.append((262 - i * 80, 40))
    for i in range(3):
        pos.append((222 - i * 80, 120))
    for i, ((n, name, kind), (x, y)) in enumerate(zip(st, pos)):
        fill = "accent" if kind == "score" else "soft"
        tc = "on-accent" if kind == "score" else "ink"
        p.append(f'<g opacity="0"><animate attributeName="opacity" values="0;1" dur="0.4s" begin="{0.35*i:.2f}s" fill="freeze"/>')
        p.append(f'<rect x="{x}" y="{y}" width="70" height="56" rx="10" fill="{fill}"/>')
        p.append(f'<text x="{x+35}" y="{y+22}" text-anchor="middle" font-size="15" font-weight="bold" fill="{tc}">{n}</text>')
        p.append(f'<text x="{x+35}" y="{y+42}" text-anchor="middle" font-size="{9.5 if len(name) > 9 else 10.5}" fill="{tc}">{name}</text>')
        p.append('</g>')
    # arrows within row 1
    for i in range(3):
        x = 262 - i * 80
        p.append(f'<line x1="{x}" y1="68" x2="{x-8}" y2="68" stroke="muted" stroke-width="2"/>')
    # turn from 4 to 5
    p.append('<polyline points="22,96 22,108 292,108 292,118" fill="none" stroke="muted" stroke-width="2"/>')
    for i in range(2):
        x = 222 - i * 80
        p.append(f'<line x1="{x}" y1="148" x2="{x-8}" y2="148" stroke="muted" stroke-width="2"/>')
    p.append('<rect x="250" y="190" width="14" height="14" rx="3" fill="soft"/>')
    p.append('<text x="244" y="201" text-anchor="end" font-size="10.5" fill="ink">ایستگاه اجرایی (بدون نمرهٔ شایستگی)</text>')
    p.append('<rect x="250" y="210" width="14" height="14" rx="3" fill="accent"/>')
    p.append('<text x="244" y="221" text-anchor="end" font-size="10.5" fill="ink">ایستگاه سنجش شایستگی</text>')
    p.append('</svg>')
    return '\n'.join(p)


def _baki():
    st = [("ب", "برداشت", "موقعیت در یک جمله"), ("ا", "اولویت", "امنیت و کرامت"), ("ک", "کار", "۲–۳ اقدام مرتب"), ("ی", "یادگیری", "پیگیری بعدی")]
    p = ['<svg viewBox="0 0 340 140">',
         '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">قالب پاسخ موقعیت‌محور «ب‌ا‌ک‌ی»</text>']
    for i, (h, a, t) in enumerate(st):
        x = 258 - i * 82
        p.append(f'<g opacity="0"><animate attributeName="opacity" values="0;1" dur="0.4s" begin="{0.4*i:.1f}s" fill="freeze"/>')
        p.append(f'<rect x="{x}" y="32" width="74" height="78" rx="10" fill="{"accent" if i == 1 else "soft"}"/>')
        p.append(f'<text x="{x+37}" y="56" text-anchor="middle" font-size="18" font-weight="bold" fill="{"on-accent" if i == 1 else "accent"}">{h}</text>')
        p.append(f'<text x="{x+37}" y="78" text-anchor="middle" font-size="11" fill="{"on-accent" if i == 1 else "ink"}">{a}</text>')
        p.append(f'<text x="{x+37}" y="98" text-anchor="middle" font-size="9" fill="{"on-accent" if i == 1 else "muted"}">{t}</text></g>')
    p.append('<text x="170" y="130" text-anchor="middle" font-size="10.5" fill="muted">پاسخ ۶۰ تا ۹۰ ثانیه • با یک مثال واقعی</text>')
    p.append('</svg>')
    return '\n'.join(p)


def _weights():
    parts = [("سوابق تحصیلی", 50), ("ارزیابی شایستگی", 25), ("کنکور سراسری", 15), ("آزمون تربیت معلم", 10)]
    fa = str.maketrans('0123456789', '۰۱۲۳۴۵۶۷۸۹')
    p = ['<svg viewBox="0 0 340 170">',
         '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">وزن بخش‌ها در نمرهٔ نهایی (انسانی، ۱۴۰۵)</text>']
    for i, (n, w) in enumerate(parts):
        y = 34 + i * 32
        wid = w * 3.6
        p.append(f'<text x="330" y="{y+15}" text-anchor="end" font-size="11" fill="ink">{n}</text>')
        p.append(f'<rect x="{220-wid:.0f}" y="{y}" width="{wid:.0f}" height="22" rx="5" fill="{"accent" if i == 0 else "soft"}">'
                 f'<animate attributeName="width" values="0;{wid:.0f}" dur="0.8s" fill="freeze"/></rect>')
        p.append(f'<text x="{214-wid:.0f}" y="{y+15}" text-anchor="end" font-size="11" font-weight="bold" fill="accent">{str(w).translate(fa)}٪</text>')
    p.append('<text x="170" y="164" text-anchor="middle" font-size="10" fill="muted">شرط: تراز ۵۰۰۰ در هر دو آزمون و حداقل ۵۰٪ ارزیابی</text>')
    p.append('</svg>')
    return '\n'.join(p)


figures = [
    dict(id="farh7-asmt-01-fig1", lessonId="farh7-asmt-01-stations", afterStep=2, title="جریان هفت ایستگاه روز ارزیابی",
         caption="چهار ایستگاه اجرایی و سه ایستگاه سنجش، به ترتیب گزارش رسمی اصفهان.", svg=_stations(), source=ISF),
    dict(id="farh7-asmt-01-fig2", lessonId="farh7-asmt-01-stations", afterStep=7, title="قالب «ب‌ا‌ک‌ی» برای موقعیت‌ها",
         caption="برداشت، اولویت، کار، یادگیری.", svg=_baki(), source=S),
    dict(id="farh7-plan-01-fig1", lessonId="farh7-plan-01", afterStep=1, title="وزن چهار بخش نمرهٔ نهایی",
         caption="سوابق تحصیلی نیمی از نمره است.", svg=_weights(), source=P),
]
