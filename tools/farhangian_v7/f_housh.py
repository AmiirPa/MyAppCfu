"""Figures for the five هوش lessons (authored diagrams)."""

def _method():
    st = [("۱", "خواندن سؤال", "۱۰ ثانیه"), ("۲", "متن و ربط‌ها", "۶۰ ثانیه"), ("۳", "جواب ذهنی", "۱۰ ثانیه"), ("۴", "حذف با شاهد", "۴۰ ثانیه")]
    p = ['<svg viewBox="0 0 340 150">', '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">درک متن در حدود ۲ دقیقه</text>']
    for i, (n, a, t) in enumerate(st):
        x = 258 - i * 82
        p.append(f'<g opacity="0"><animate attributeName="opacity" values="0;1" dur="0.4s" begin="{0.4*i:.1f}s" fill="freeze"/>')
        p.append(f'<rect x="{x}" y="34" width="74" height="70" rx="10" fill="{"accent" if i == 3 else "soft"}"/>')
        p.append(f'<text x="{x+37}" y="56" text-anchor="middle" font-size="16" font-weight="bold" fill="{"on-accent" if i == 3 else "accent"}">{n}</text>')
        p.append(f'<text x="{x+37}" y="78" text-anchor="middle" font-size="10.5" fill="{"on-accent" if i == 3 else "ink"}">{a}</text>')
        p.append(f'<text x="{x+37}" y="96" text-anchor="middle" font-size="9.5" fill="{"on-accent" if i == 3 else "muted"}">{t}</text></g>')
    p.append('<text x="170" y="130" text-anchor="middle" font-size="10.5" fill="muted">تله‌ها: بیرون از متن • کلی/جزئی • قید مطلق • وارونگی</text>')
    p.append('</svg>')
    return '\n'.join(p)

def _cond():
    rows = [("الف رخ داد", "← ب رخ می‌دهد", "good", "✔"), ("ب رخ نداد", "← الف رخ نداده", "good", "✔"), ("ب رخ داد", "← دربارهٔ الف؟ هیچ", "bad", "✘"), ("الف رخ نداد", "← دربارهٔ ب؟ هیچ", "bad", "✘")]
    p = ['<svg viewBox="0 0 340 200">', '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">«اگر الف آنگاه ب»: چهار حالت</text>']
    for i, (a, b, c, m) in enumerate(rows):
        y = 32 + i * 38
        p.append(f'<rect x="200" y="{y}" width="130" height="30" rx="8" fill="soft"/>')
        p.append(f'<text x="265" y="{y+20}" text-anchor="middle" font-size="11" fill="ink">{a}</text>')
        p.append(f'<rect x="45" y="{y}" width="150" height="30" rx="8" fill="soft"/>')
        p.append(f'<text x="120" y="{y+20}" text-anchor="middle" font-size="11" fill="ink">{b}</text>')
        p.append(f'<circle cx="22" cy="{y+15}" r="13" fill="{c}"/>')
        p.append(f'<text x="22" y="{y+20}" text-anchor="middle" font-size="13" font-weight="bold" fill="on-accent">{m}</text>')
    p.append('<text x="170" y="192" text-anchor="middle" font-size="10.5" fill="muted">✔ وضع مقدم و رفع تالی • ✘ وضع تالی و رفع مقدم (مغالطه)</text>')
    p.append('</svg>')
    return '\n'.join(p)

def _euler():
    return '''<svg viewBox="0 0 340 170">
<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">همه • هیچ • بعضی</text>
<circle cx="285" cy="85" r="42" fill="soft" stroke="accent" stroke-width="2"/>
<circle cx="285" cy="95" r="20" fill="accent"/>
<text x="285" y="99" text-anchor="middle" font-size="11" fill="on-accent">الف</text>
<text x="285" y="62" text-anchor="middle" font-size="11" fill="ink">ب</text>
<text x="285" y="148" text-anchor="middle" font-size="11" fill="muted">همهٔ الف ب‌اند</text>
<circle cx="200" cy="85" r="24" fill="accent"/>
<text x="200" y="89" text-anchor="middle" font-size="11" fill="on-accent">الف</text>
<circle cx="150" cy="85" r="24" fill="soft" stroke="accent" stroke-width="2"/>
<text x="150" y="89" text-anchor="middle" font-size="11" fill="ink">ب</text>
<text x="175" y="148" text-anchor="middle" font-size="11" fill="muted">هیچ الف ب نیست</text>
<circle cx="72" cy="85" r="28" fill="accent" fill-opacity="0.7"><animate attributeName="cx" values="60;72" dur="1.2s" fill="freeze"/></circle>
<circle cx="42" cy="85" r="28" fill="soft" fill-opacity="0.8" stroke="accent" stroke-width="2"/>
<text x="84" y="89" text-anchor="middle" font-size="11" fill="on-accent">الف</text>
<text x="30" y="89" text-anchor="middle" font-size="11" fill="ink">ب</text>
<text x="57" y="148" text-anchor="middle" font-size="11" fill="muted">بعضی الف ب‌اند</text>
</svg>'''

def _grid():
    sols = [["عربی", "دین", "زبان", "تاریخ", "منطق", "فارسی"], ["عربی", "دین", "زبان", "فارسی", "تاریخ", "منطق"],
            ["تاریخ", "منطق", "زبان", "دین", "فارسی", "عربی"], ["دین", "فارسی", "زبان", "تاریخ", "منطق", "عربی"]]
    p = ['<svg viewBox="0 0 340 200">', '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">موقعیت الف: فهرست همهٔ حالت‌ها</text>']
    for j in range(6):
        x = 290 - j * 50
        p.append(f'<text x="{x+20}" y="40" text-anchor="middle" font-size="10" fill="muted">زنگ {"۱۲۳۴۵۶"[j]}</text>')
    for i, row in enumerate(sols):
        y = 48 + i * 32
        p.append(f'<text x="335" y="{y+19}" text-anchor="end" font-size="10" fill="muted">({"۱۲۳۴"[i]})</text>')
        for j, s in enumerate(row):
            x = 290 - j * 50
            hi = s == "زبان"
            blk = s in ("تاریخ", "منطق")
            p.append(f'<rect x="{x}" y="{y}" width="46" height="26" rx="6" fill="{"accent" if blk else ("muted" if hi else "soft")}"/>')
            p.append(f'<text x="{x+23}" y="{y+17}" text-anchor="middle" font-size="10" fill="{"on-accent" if (blk or hi) else "ink"}">{s}</text>')
    p.append('<text x="170" y="192" text-anchor="middle" font-size="10" fill="muted">بلوک تاریخ‌ـ‌منطق پررنگ • دین هرگز زنگ ۵ نیست</text>')
    p.append('</svg>')
    return '\n'.join(p)

def _quant():
    return '''<svg viewBox="0 0 340 190">
<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">مقایسهٔ کمّی با متغیر: دست‌کم دو عدد</text>
<rect x="110" y="30" width="120" height="30" rx="8" fill="accent"/>
<text x="170" y="50" text-anchor="middle" font-size="11" fill="on-accent">ساده‌سازی هم‌زمان</text>
<line x1="170" y1="60" x2="170" y2="74" stroke="muted" stroke-width="1.5"/>
<rect x="90" y="74" width="160" height="30" rx="8" fill="soft"/>
<text x="170" y="94" text-anchor="middle" font-size="11" fill="ink">امتحان ۰، ۱، ۱−، ½، ۱۰</text>
<line x1="150" y1="104" x2="80" y2="124" stroke="muted" stroke-width="1.5"/>
<line x1="190" y1="104" x2="260" y2="124" stroke="muted" stroke-width="1.5"/>
<rect x="190" y="124" width="140" height="44" rx="8" fill="good"/>
<text x="260" y="142" text-anchor="middle" font-size="11" fill="on-accent">جهت همیشه یکی</text>
<text x="260" y="160" text-anchor="middle" font-size="10" fill="on-accent">الف یا ب یا برابر</text>
<rect x="10" y="124" width="140" height="44" rx="8" fill="warn"/>
<text x="80" y="142" text-anchor="middle" font-size="11" fill="on-accent">جهت عوض شد</text>
<text x="80" y="160" text-anchor="middle" font-size="10" fill="on-accent">نمی‌توان تعیین کرد</text>
<text x="170" y="184" text-anchor="middle" font-size="10" fill="muted">به شرط بالای ستون‌ها (مثبت، صحیح، …) دقت کن</text>
</svg>'''

def _seq():
    nums = ["۴", "۷", "۱۲", "۱۹", "۲۸", "؟"]
    diffs = ["۳", "۵", "۷", "۹", "۱۱"]
    p = ['<svg viewBox="0 0 340 160">', '<text x="170" y="18" text-anchor="middle" font-size="13" font-weight="bold" fill="ink">تفاضل‌ها را بگیر: ۴، ۷، ۱۲، ۱۹، ۲۸، ؟</text>']
    for i, n in enumerate(nums):
        x = 300 - i * 54
        last = i == 5
        p.append(f'<circle cx="{x}" cy="58" r="20" fill="{"accent" if last else "soft"}"/>')
        p.append(f'<text x="{x}" y="63" text-anchor="middle" font-size="13" font-weight="bold" fill="{"on-accent" if last else "ink"}">{n}</text>')
    for i, d in enumerate(diffs):
        x = 273 - i * 54
        p.append(f'<g opacity="0"><animate attributeName="opacity" values="0;1" dur="0.4s" begin="{0.4*i:.1f}s" fill="freeze"/>')
        p.append(f'<text x="{x}" y="104" text-anchor="middle" font-size="12" fill="{"bad" if i == 4 else "accent"}">+{d}</text></g>')
    p.append('<text x="170" y="140" text-anchor="middle" font-size="11" fill="muted">تفاضل‌ها ۲تا۲تا زیاد می‌شوند ← ۲۸ + ۱۱ = ۳۹</text>')
    p.append('</svg>')
    return '\n'.join(p)

S = "تألیفی (بدون منبع رسمی؛ دفترچهٔ ۱۴۰۵، ص ۲۲)"
figures = [
    dict(id="farh7-iq-01-fig1", lessonId="farh7-iq-01-text", afterStep=3, title="روش چهارمرحله‌ای درک متن", caption="سؤال، متن، جواب ذهنی، حذف.", svg=_method(), source=S),
    dict(id="farh7-iq-02-fig1", lessonId="farh7-iq-02-logic", afterStep=2, title="چهار حالت گزارهٔ شرطی", caption="دو حالت معتبر و دو مغالطه.", svg=_cond(), source=S),
    dict(id="farh7-iq-02-fig2", lessonId="farh7-iq-02-logic", afterStep=4, title="نمودار دایره‌ای همه، هیچ، بعضی", caption="سه رابطهٔ پایه میان دو مجموعه.", svg=_euler(), source=S),
    dict(id="farh-src-07-fig1", lessonId="farh-src-07-housh-classification", afterStep=3, title="جدول همهٔ حالت‌های موقعیت الف", caption="با فهرست کامل حالت‌ها، هر سؤال در چند ثانیه حل می‌شود.", svg=_grid(), source=S),
    dict(id="farh-src-06-fig1", lessonId="farh-src-06-housh-quantitative", afterStep=3, title="روش مقایسهٔ کمّی با متغیر", caption="اگر با دو عدد جهت عوض شد، جواب «نمی‌توان تعیین کرد» است.", svg=_quant(), source=S),
    dict(id="farh7-iq-05-fig1", lessonId="farh7-iq-05-numeric", afterStep=2, title="تفاضل مرتبهٔ اول", caption="الگوی دنباله از تفاضل‌ها پیدا می‌شود.", svg=_seq(), source=S),
]
