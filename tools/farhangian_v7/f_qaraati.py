"""Figures for the Qaraati chapters (folder 2)."""

def _ch1_groups():
    groups = [
        ("الف — جایگاه الهی", ["۱ عبادت", "۲ انتخاب صحیح", "۳ نگاه معصومین", "۴ تربیت کار خدا"]),
        ("ب — بزرگی و اثر", ["۵ پنج مهندس", "۶ گران‌ترین گوهر", "۷ ماندگاری", "۸ کلاس‌داری"]),
        ("ج — قداست و حیات", ["۹ ربانی، هادی، ناجی", "۱۰ مقدس دانستن", "۱۱ حیات معنوی", "۱۲ ارزش علم"]),
    ]
    p = ['<svg viewBox="0 0 340 236">',
         '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">فصل اول: ۱۲ مورد در سه گروه چهارتایی</text>']
    for gi, (gt, items) in enumerate(groups):
        x = 230 - gi * 110
        p.append(f'<g opacity="0"><animate attributeName="opacity" values="0;1" dur="0.5s" begin="{0.4*gi:.1f}s" fill="freeze"/>')
        p.append(f'<rect x="{x}" y="30" width="104" height="30" rx="8" fill="accent"/>')
        p.append(f'<text x="{x+52}" y="50" text-anchor="middle" font-size="11" font-weight="bold" fill="on-accent">{gt}</text>')
        for i, it in enumerate(items):
            y = 68 + i * 38
            p.append(f'<rect x="{x}" y="{y}" width="104" height="32" rx="8" fill="soft"/>')
            p.append(f'<text x="{x+52}" y="{y+20}" text-anchor="middle" font-size="10.5" fill="ink">{it}</text>')
        p.append('</g>')
    p.append('<text x="170" y="228" text-anchor="middle" font-size="10" fill="muted">گروه‌بندی کمک‌حافظه است؛ ترتیب و عنوان‌ها از کتاب</text>')
    p.append('</svg>')
    return '\n'.join(p)

def _engineers():
    rows = [("کشف معدن", "کشف استعدادها"), ("استخراج مواد", "رهایی از انحراف"), ("ذوب مواد", "علاقه‌مند کردن با محبت"),
            ("قطعه‌سازی و طراحی", "ساختن با تدریس و تربیت"), ("مونتاژ و نظارت", "اتصال و ساختن جامعه")]
    p = ['<svg viewBox="0 0 340 240">',
         '<text x="300" y="18" text-anchor="middle" font-size="12" font-weight="bold" fill="ink">پنج گروه مهندس</text>',
         '<text x="80" y="18" text-anchor="middle" font-size="12" font-weight="bold" fill="accent">کار معلم روی انسان</text>']
    for i, (a, b) in enumerate(rows):
        y = 30 + i * 40
        p.append(f'<rect x="240" y="{y}" width="95" height="30" rx="8" fill="soft"/>')
        p.append(f'<text x="287" y="{y+19}" text-anchor="middle" font-size="10.5" fill="ink">{"۱۲۳۴۵"[i]}) {a}</text>')
        p.append(f'<line x1="238" y1="{y+15}" x2="162" y2="{y+15}" stroke="accent" stroke-width="2" stroke-dasharray="76" stroke-dashoffset="76">'
                 f'<animate attributeName="stroke-dashoffset" values="76;0" dur="0.6s" begin="{0.5*i:.1f}s" fill="freeze"/></line>')
        p.append(f'<rect x="5" y="{y}" width="155" height="30" rx="8" fill="accent"/>')
        p.append(f'<text x="82" y="{y+19}" text-anchor="middle" font-size="10.5" fill="on-accent">{b}</text>')
    p.append('<text x="170" y="232" text-anchor="middle" font-size="10" fill="muted">فصل اول، مورد ۵ — ترتیب از متن کتاب</text>')
    p.append('</svg>')
    return '\n'.join(p)

def _limits():
    rows = [("زمانی", "از گهواره تا گور"), ("مکانی", "اگر در ثریا باشد"), ("جغرافیایی", "ولو بالصین"), ("مقداری", "توبه ۱۲۲: نفر من کل فرقة"), ("جانی", "با خون جان‌ها و امواج دریا")]
    p = ['<svg viewBox="0 0 340 220">',
         '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">آموزش در اسلام: پنج «بی‌محدودیتی» (مورد ۱۰)</text>']
    for i, (a, b) in enumerate(rows):
        y = 32 + i * 36
        p.append(f'<rect x="230" y="{y}" width="100" height="28" rx="8" fill="accent"/>')
        p.append(f'<text x="280" y="{y+18}" text-anchor="middle" font-size="11" font-weight="bold" fill="on-accent">نه {a}</text>')
        p.append(f'<rect x="10" y="{y}" width="214" height="28" rx="8" fill="soft"/>')
        p.append(f'<text x="117" y="{y+18}" text-anchor="middle" font-size="11" fill="ink">{b}</text>')
    p.append('<text x="170" y="212" text-anchor="middle" font-size="10" fill="muted">تله: ثریا = مکانی، چین = جغرافیایی</text>')
    p.append('</svg>')
    return '\n'.join(p)

SRC = "کتاب «مهارت معلمی»، محسن قرائتی (بازطراحی)"
figures = [
    dict(id="farh-q1-fig1", lessonId="farh-src-02-qaraati-ch1-value", afterStep=1, title="نقشهٔ فصل اول", caption="۱۲ مورد فصل اول در سه گروه کمک‌حافظه.", svg=_ch1_groups(), source=SRC + "، فصل اول"),
    dict(id="farh-q1-fig2", lessonId="farh-src-02-qaraati-ch1-value", afterStep=6, title="تمثیل پنج گروه مهندس", caption="هر کار مهندسی با یک کار معلم روی انسان جفت می‌شود.", svg=_engineers(), source=SRC + "، فصل اول، مورد ۵"),
    dict(id="farh-q1-fig3", lessonId="farh-src-02-qaraati-ch1-value", afterStep=11, title="پنج بی‌محدودیتی آموزش", caption="هر حدیث یا آیه یک نوع محدودیت را نفی می‌کند.", svg=_limits(), source=SRC + "، فصل اول، مورد ۱۰"),
]
try:
    from f_q23 import figures as _more
    figures += _more
except ModuleNotFoundError as e:
    if e.name != 'f_q23':
        raise
