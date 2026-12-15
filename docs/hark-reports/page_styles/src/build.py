from common import *
from render import render
import os
OUT = "/workspace/work/page_styles"
os.chdir(os.path.dirname(os.path.abspath(__file__)))

TITLE = "فعل مضارع"
STEP = "گام ۳ از ۵"

# ---------------------------------------------------------------- 1 textbook
def m1():
    ink, mute, acc, trap = "#22201C", "#6B655C", "#1E6B66", "#A9471F"
    css = f"""
    .top{{display:flex;align-items:center;gap:6px;padding:6px 14px 0;color:{ink}}}
    .top .t{{flex:1;text-align:center;font-size:14px;font-weight:700}}
    .top .ib{{width:40px;height:40px;display:grid;place-items:center;color:{mute}}}
    .bar{{margin:6px 28px 0;height:4px;border-radius:2px;background:#E9E3D8}}
    .bar i{{display:block;height:4px;width:60%;border-radius:2px;background:{acc};margin-right:0}}
    .pagec{{padding:14px 28px 0;color:{ink}}}
    .kick{{font-size:14px;color:{acc};font-weight:700;letter-spacing:0}}
    h1{{font-size:23px;font-weight:900;margin:0;line-height:1.45}}
    h1 small{{font-size:15px;color:{mute};font-weight:400}}
    .lead{{font-size:15px;color:{mute};margin-bottom:2px}}
    .lead .ar{{font-size:19px;color:{ink}}}
    .grp{{font-size:14px;font-weight:700;color:{acc};margin:6px 0 0}}
    .row{{display:grid;grid-template-columns:58px 118px 1fr;align-items:baseline;height:29px;font-size:14px}}
    .row .p{{font-family:Naskh;font-size:18px;color:{mute}}}
    .row .v{{font-family:Naskh;font-size:21px;font-weight:600}}
    .row .m{{color:{mute};font-size:14px}}
    .para{{font-size:15px;line-height:1.95;margin-top:10px}}
    .para b{{color:{acc}}}
    .para .ar{{font-size:18px;color:{trap}}}
    .trap{{margin-top:14px;border-right:3px solid {trap};padding:4px 12px 4px 0}}
    .trap h3{{font-size:15px;color:{trap}}}
    .bottom{{position:absolute;left:0;right:0;bottom:0;height:84px;background:#FBF9F4;box-shadow:0 -10px 24px rgba(60,40,10,.07);display:flex;gap:10px;padding:12px 18px 26px}}
    .btn{{flex:1;border-radius:16px;display:grid;place-items:center;font-size:15px;font-weight:700}}
    .b1{{flex:.55;border:1.5px solid #D9D1C3;color:{ink}}}
    .b2{{background:{acc};color:#fff}}
    """
    groups = [("متکلم", [0,1]), ("مخاطب", [2,3,4,5,6]), ("غائب", [7,8,9,10,11,12])]
    rows = ""
    for g, idx in groups:
        rows += f'<div class="grp">{g}</div>'
        for i in idx:
            p, pre, st, en, mn, *_ = FORMS[i]
            v = plain(pre, st, en)
            rows += f'<div class="row"><span class="p">{p}</span><span class="v">{v}</span><span class="m">{mn}</span></div>'
    body = status(ink) + f"""
    <div class="top"><div class="ib">{icon('close')}</div><div class="t">{TITLE}</div><div class="ib">{icon('style')}</div><div class="ib">{icon('bookmark')}</div></div>
    <div class="bar"><i></i></div>
    <div class="pagec">
      <div class="kick">{STEP}</div>
      <h1>جدول کامل مضارع <small>(۱۴ صیغه)</small></h1>
      <div class="lead">با «<span class="ar">یَذْهَبُ</span>» (می‌رود):</div>
      {rows}
      <div class="para"><b>پایان‌ها هم کمک می‌کنند:</b> «<span class="ar">ـونَ</span>» جمع مذکر، «<span class="ar">ـینَ</span>» مخاطبِ زن، «<span class="ar">ـانِ</span>» مثنی، «<span class="ar">ـْنَ</span>» جمع مؤنث.</div>
      <div class="trap"><h3>دام‌ها</h3></div>
    </div>
    <div class="bottom"><div class="btn b1">قبلی</div><div class="btn b2">متوجه شدم</div></div>
    <div class="navpill" style="background:#BDB5A8"></div>"""
    return page(css, body, "#FBF9F4")

# ---------------------------------------------------------------- 2 one-idea card
def m2():
    ink, mute, pre_c, end_c = "#23262B", "#6A6F78", "#1D7A70", "#C4532A"
    css = f"""
    .top{{display:flex;align-items:center;gap:6px;padding:6px 14px 0;color:{ink}}}
    .top .t{{flex:1;text-align:center;font-size:14px;font-weight:700}}
    .top .ib{{width:40px;height:40px;display:grid;place-items:center;color:{mute}}}
    .cnt{{text-align:center;font-size:14px;color:{mute};margin-top:10px}}
    .dots{{display:flex;justify-content:center;gap:5px;margin-top:8px}}
    .dots i{{width:7px;height:7px;border-radius:4px;background:#D8D2C7}}
    .dots i.on{{width:22px;background:{pre_c}}}
    .dots i.done{{background:#9FC7C1}}
    .card{{margin:18px 20px 0;background:#fff;border-radius:28px;box-shadow:0 12px 36px rgba(50,40,20,.10);padding:26px 22px 22px;text-align:center;color:{ink}}}
    .who{{display:inline-flex;align-items:center;gap:8px;background:#FCEAF1;color:#B2306A;border-radius:20px;padding:5px 14px 5px 12px;font-size:14px;font-weight:700}}
    .pr{{font-family:Naskh;font-size:30px;color:{mute};margin-top:16px;line-height:1.5}}
    .vb{{font-family:Naskh;font-size:66px;font-weight:600;line-height:1.55;margin-top:2px}}
    .mn{{font-size:20px;font-weight:700;margin-top:2px}}
    .parts{{display:flex;gap:8px;margin-top:22px;direction:rtl}}
    .pt{{flex:1;border-radius:16px;padding:10px 4px 9px;background:#F5F3EF}}
    .pt .a{{font-family:Naskh;font-size:28px;font-weight:600;line-height:1.5}}
    .pt .l{{font-size:14px;color:{mute};line-height:1.5}}
    .plus{{align-self:center;color:#B9B2A6;font-size:20px}}
    .tip{{margin:16px 20px 0;display:flex;gap:10px;align-items:flex-start;color:{ink};font-size:15px;line-height:1.9;padding:12px 14px;border-radius:18px;background:#FFF6E8}}
    .tip svg{{color:#B9772A;margin-top:4px}}
    .tip .ar{{font-size:18px;color:{end_c}}}
    .nav{{position:absolute;bottom:22px;left:20px;right:20px;display:flex;gap:12px;align-items:center}}
    .nb{{width:56px;height:56px;border-radius:28px;border:1.5px solid #D5CEC2;display:grid;place-items:center;color:{ink}}}
    .nn{{flex:1;height:56px;border-radius:28px;background:{ink};color:#fff;display:flex;align-items:center;justify-content:center;gap:8px;font-size:16px;font-weight:700}}
    """
    dots = "".join(f'<i class="{"done" if k<3 else ("on" if k==3 else "")}"></i>' for k in range(14))
    p, pre, st, en, mn, *_ = FORMS[3]
    body = status(ink) + f"""
    <div class="top"><div class="ib">{icon('close')}</div><div class="t">{TITLE} · {STEP}</div><div class="ib">{icon('style')}</div><div class="ib">{icon('bookmark')}</div></div>
    <div class="cnt">صیغهٔ ۴ از ۱۴</div>
    <div class="dots">{dots}</div>
    <div class="card">
      <div class="who">{woman(22)}مخاطب · مفرد · زن</div>
      <div class="pr">{p}</div>
      <div class="vb">{verb(pre, st, en, pre_c, end_c)}</div>
      <div class="mn">{mn}</div>
      <div class="parts">
        <div class="pt"><div class="a" style="color:{pre_c}">تَـ</div><div class="l">حرف اول<br>شخص</div></div>
        <div class="plus">+</div>
        <div class="pt"><div class="a">ذْهَب</div><div class="l">ریشه<br>ذ ه ب</div></div>
        <div class="plus">+</div>
        <div class="pt"><div class="a" style="color:{end_c}">ـینَ</div><div class="l">پایان<br>عدد و جنس</div></div>
      </div>
    </div>
    <div class="tip">{icon('bulb')}<div>اشتباه رایج: یکی گرفتن «<span class="ar">تَکْتُبینَ</span>» (تو زن می‌نویسی) با جمع. «<span class="ar">ـینَ</span>» در مضارع یعنی مخاطب مؤنث مفرد.</div></div>
    <div class="nav"><div class="nb">{icon('back')}</div><div class="nn">صیغهٔ بعد {icon('next')}</div></div>
    <div class="navpill" style="background:#B8B1A5"></div>"""
    return page(css, body, "#F3EFE8")

# ---------------------------------------------------------------- 3 table
def m3():
    ink, mute, pre_c, end_c, line = "#1F2430", "#687080", "#1C6FB0", "#C4532A", "#E3E7EE"
    css = f"""
    .top{{display:flex;align-items:center;gap:6px;padding:6px 14px 0;color:{ink}}}
    .top .t{{flex:1;text-align:center;font-size:14px;font-weight:700}}
    .top .ib{{width:40px;height:40px;display:grid;place-items:center;color:{mute}}}
    .hd{{padding:8px 20px 4px;color:{ink};display:flex;align-items:baseline;justify-content:space-between}}
    .hd h1{{font-size:19px;font-weight:900}}
    .hd span{{font-size:14px;color:{mute}}}
    .leg{{display:grid;grid-template-columns:1fr 1fr;gap:4px 8px;padding:4px 18px 2px}}
    .leg div{{font-size:14px;color:{ink};line-height:24px}}
    .leg .ar{{color:{end_c};font-size:16px}}
    .sec{{margin:10px 16px 0;background:#fff;border-radius:18px;border:1.5px solid {line};overflow:hidden}}
    .sh{{display:grid;grid-template-columns:86px 1fr 1fr;align-items:center;height:34px;background:#F6F8FB;font-size:14px;font-weight:700;color:{mute}}}
    .sh .n{{color:{ink};font-size:14px;padding-right:12px}}
    .sh .g{{display:flex;align-items:center;justify-content:center;gap:5px}}
    .r{{display:grid;grid-template-columns:86px 1fr 1fr;align-items:center;height:46px;border-top:1.5px solid {line}}}
    .r .k{{font-size:14px;color:{mute};padding-right:12px;white-space:nowrap}}
    .c{{text-align:center;line-height:1.3;border-right:1.5px solid {line};height:100%;display:flex;flex-direction:column;justify-content:center;align-items:center}}
    .c .one{{display:flex;align-items:baseline;gap:7px;justify-content:center}}
    .c .mn{{font-size:14px;color:{end_c};font-weight:700;line-height:1.2;margin-top:-2px}}
    .c .p{{font-family:Naskh;font-size:16px;color:{mute}}}
    .c .v{{font-family:Naskh;font-size:21px;font-weight:600;color:{ink}}}
    .c.span{{grid-column:2 / span 2}}
    .c.sel{{background:#FFF1EA;box-shadow:inset 0 0 0 2px {end_c};border-radius:4px}}
    .tipbar{{position:absolute;left:16px;right:16px;bottom:96px;background:{ink};color:#fff;border-radius:16px;padding:10px 14px;display:flex;align-items:center;gap:10px;font-size:15px}}
    .tipbar .ar{{font-size:20px}}
    .tipbar .x{{margin-right:auto;font-size:14px;color:#AEB6C4}}
    .bottom{{position:absolute;left:0;right:0;bottom:0;height:84px;background:#F4F6F9;display:flex;gap:10px;padding:12px 18px 26px}}
    .btn{{flex:1;border-radius:16px;display:grid;place-items:center;font-size:15px;font-weight:700}}
    .b1{{flex:.55;background:#fff;border:1.5px solid #D6DCE5;color:{ink}}}
    .b2{{background:{pre_c};color:#fff}}
    """
    F = FORMS
    def cell(i, extra=""):
        p, pre, st, en, *_ = F[i]
        mn = f'<span class="mn">{F[i][4]}</span>' if "sel" in extra else ""
        return f'<div class="c {extra}"><span class="one"><span class="p">{p}</span><span class="v">{verb(pre, st, en, pre_c, end_c, "")}</span></span>{mn}</div>'
    gh = f'<div class="g">{man(18)}مذکر</div><div class="g">{woman(18)}مؤنث</div>'
    body = status(ink) + f"""
    <div class="top"><div class="ib">{icon('close')}</div><div class="t">{TITLE} · {STEP}</div><div class="ib">{icon('style')}</div><div class="ib">{icon('bookmark')}</div></div>
    <div class="hd"><h1>جدول کامل مضارع</h1><span>۱۴ صیغه با «یَذْهَبُ»</span></div>
    <div class="leg"><div><span class="ar">ـونَ</span> جمع مذکر</div><div><span class="ar">ـینَ</span> مخاطبِ زن</div><div><span class="ar">ـانِ</span> مثنی</div><div><span class="ar">ـْنَ</span> جمع مؤنث</div></div>
    <div class="sec"><div class="sh"><span class="n">متکلم</span><span class="g" style="grid-column:2/span 2">{man(18)}{woman(18)}زن یا مرد</span></div>
      <div class="r"><span class="k">مفرد</span>{cell(0,'span')}</div>
      <div class="r"><span class="k">مثنی و جمع</span>{cell(1,'span')}</div></div>
    <div class="sec"><div class="sh"><span class="n">مخاطب</span>{gh}</div>
      <div class="r" style="height:60px"><span class="k">مفرد</span>{cell(2)}{cell(3,'sel')}</div>
      <div class="r"><span class="k">مثنی</span>{cell(4,'span')}</div>
      <div class="r"><span class="k">جمع</span>{cell(5)}{cell(6)}</div></div>
    <div class="sec"><div class="sh"><span class="n">غائب</span>{gh}</div>
      <div class="r"><span class="k">مفرد</span>{cell(7)}{cell(8)}</div>
      <div class="r"><span class="k">مثنی</span>{cell(9)}{cell(10)}</div>
      <div class="r"><span class="k">جمع</span>{cell(11)}{cell(12)}</div></div>
    <div class="bottom"><div class="btn b1">قبلی</div><div class="btn b2">متوجه شدم</div></div>
    <div class="navpill" style="background:#B9C0CC"></div>"""
    return page(css, body, "#F4F6F9")

# ---------------------------------------------------------------- 4 dark focus
def m4():
    ink, mute, amb = "#EDE7DB", "#8C877E", "#E9B567"
    css = f"""
    .top{{display:flex;align-items:center;padding:8px 16px 0;color:{mute};font-size:14px}}
    .top .ib{{width:40px;height:40px;display:grid;place-items:center}}
    .top .s{{margin-right:auto;padding-left:6px}}
    .bar{{margin:4px 24px 0;height:3px;border-radius:2px;background:#2A2D33}}
    .bar i{{display:block;height:3px;width:60%;border-radius:2px;background:{amb}}}
    .fade{{color:{ink};font-size:16px;line-height:2.1;padding:0 30px}}
    .up{{margin-top:18px;opacity:.36;line-height:1.9}}
    .up .ar,.dn .ar{{font-size:19px}}
    .main{{padding:22px 30px 0;color:{ink}}}
    .lab{{display:flex;align-items:center;gap:8px;color:{amb};font-size:15px;font-weight:700}}
    .tr{{display:flex;gap:14px;margin-top:18px;font-size:18px;line-height:1.95}}
    .tr .n{{flex:none;width:28px;height:28px;border-radius:14px;border:1.5px solid #4A4C52;color:{amb};font-size:14px;display:grid;place-items:center;margin-top:6px}}
    .tr .ar{{font-size:23px;color:{amb}}}
    .dn{{margin-top:24px;opacity:.32}}
    .shade{{position:absolute;left:0;right:0;bottom:0;height:150px;background:linear-gradient(to bottom, rgba(19,21,24,0), #131518 45%)}}
    .bottom{{position:absolute;left:24px;right:24px;bottom:26px;display:flex;gap:12px;align-items:center}}
    .bk{{width:54px;height:54px;border-radius:27px;display:grid;place-items:center;color:{mute};border:1.5px solid #34373D}}
    .go{{flex:1;height:54px;border-radius:27px;background:{amb};color:#1A1A1A;display:grid;place-items:center;font-size:16px;font-weight:700}}
    """
    body = status(mute) + f"""
    <div class="top"><div class="ib">{icon('close')}</div><span style="color:{ink};font-weight:700">{TITLE}</span><span class="s">۳ / ۵</span></div>
    <div class="bar"><i></i></div>
    <div class="fade up">پایان‌ها هم کمک می‌کنند: «<span class="ar">ـونَ</span>» جمع مذکر، «<span class="ar">ـینَ</span>» مخاطبِ زن، «<span class="ar">ـانِ</span>» مثنی، «<span class="ar">ـْنَ</span>» جمع مؤنث.</div>
    <div class="main">
      <div class="lab">{icon('warn','i','width:20px;height:20px')}دام‌ها</div>
      <div class="tr"><span class="n">۱</span><div>«<span class="ar">تَذْهَبُ</span>» دو صیغه دارد: <span class="ar">أَنْتَ</span> (تو می‌روی) و <span class="ar">هِیَ</span> (او زن می‌رود). از فاعل یا ضمیر بفهم.</div></div>
      <div class="tr"><span class="n">۲</span><div>«<span class="ar">تَذْهَبانِ</span>» هم برای «<span class="ar">أَنْتُما</span>» و هم برای «<span class="ar">هُما</span> (مؤنث)» است.</div></div>
      <div class="tr"><span class="n">۳</span><div>«<span class="ar">تَذْهَبْنَ</span>» (شما زنان) با «<span class="ar">یَذْهَبْنَ</span>» (آن زنان) فقط در حرف اول فرق دارد.</div></div>
    </div>
    <div class="fade dn">توضیح بیشتر<br>ساختار جدول مضارع: حرف اول شخص را می‌گوید و پایان، عدد و جنس را.</div>
    <div class="shade"></div><div class="bottom"><div class="bk">{icon('back')}</div><div class="go">ادامه</div></div>
    <div class="navpill" style="background:#4A4C52"></div>"""
    return page(css, body, "#131518")

# ---------------------------------------------------------------- 5 notebook
def m5():
    ink, mute, red = "#26303F", "#6C7584", "#D98C8C"
    HL = {"ونَ": "#FFE36E", "ینَ": "#FFB9D2", "انِ": "#AEE6C2", "نَ": "#B9DBFF"}
    L = 32
    css = f"""
    .paper{{position:absolute;top:76px;left:0;right:0;bottom:0;background:
      repeating-linear-gradient(to bottom, transparent 0 {L-2}px, #C7D7E8 {L-2}px {L}px);}}
    .margin{{position:absolute;top:76px;bottom:0;right:44px;width:2px;background:{red}}}
    .top{{position:relative;display:flex;align-items:center;gap:6px;padding:6px 14px 0;color:{ink};height:50px}}
    .top .t{{flex:1;text-align:center;font-size:14px;font-weight:700}}
    .top .ib{{width:40px;height:40px;display:grid;place-items:center;color:{mute}}}
    .txt{{position:absolute;top:{76+3}px;right:56px;left:22px;color:{ink}}}
    .ln{{height:{L}px;line-height:{L}px;font-size:15px;white-space:nowrap;display:flex;align-items:center;gap:8px}}
    .ttl{{font-size:20px;font-weight:900}}
    .hl{{background:linear-gradient(to top, transparent 8%, #FFE36E 8%, #FFE36E 62%, transparent 62%);padding:0 4px}}
    .key span.k{{font-family:Naskh;font-size:19px;padding:0 4px}}
    .f{{display:grid;grid-template-columns:58px 108px 1fr;align-items:center}}
    .f .p{{font-family:Naskh;font-size:17px;color:{mute}}}
    .f .v{{font-family:Naskh;font-size:20px;font-weight:600}}
    .f .m{{font-size:14px;color:{mute}}}
    .num{{position:absolute;right:12px;width:24px;text-align:center;font-size:14px;color:{red};font-weight:700}}
    .sticky{{position:absolute;left:30px;right:64px;top:632px;background:#FFE98C;transform:rotate(-1.6deg);box-shadow:0 8px 18px rgba(60,50,0,.18);padding:12px 14px 30px;color:#3B3410;font-size:15px;line-height:1.9}}
    .sticky b{{display:flex;align-items:center;gap:6px;font-size:15px;color:#8A5A00}}
    .sticky .ar{{font-size:19px}}
    .bottom{{position:absolute;left:0;right:0;bottom:0;height:84px;background:#FBF6E9;box-shadow:0 -8px 20px rgba(60,40,0,.08);display:flex;gap:10px;padding:12px 18px 26px}}
    .btn{{flex:1;border-radius:16px;display:grid;place-items:center;font-size:15px;font-weight:700}}
    .b1{{flex:.55;border:1.5px solid #D8CFB8;color:{ink}}}
    .b2{{background:{ink};color:#FBF6E9}}
    """
    def ending_hl(pre, st, en):
        if not en:
            return f'<span class="ar">{pre+st}</span>'
        c = HL[en]
        seg = verb(pre, st, en, None, "inherit", "ar")
        # put highlight behind the ending span
        return seg.replace('style="color:inherit"', f'style="background:linear-gradient(to top, transparent 12%, {c} 12%, {c} 66%, transparent 66%)"')
    lines = []
    lines.append(f'<div class="ln"><span class="ttl hl">جدول کامل مضارع</span><span style="color:{mute}">(۱۴ صیغه)</span></div>')
    labs = {"ونَ":"جمع مذکر","ینَ":"مخاطبِ زن","انِ":"مثنی","نَ":"جمع مؤنث"}
    def kk(e):
        t = "ـ" + (e if e != "نَ" else "ْنَ")
        return f'<span class="k" style="background:linear-gradient(to top, transparent 10%, {HL[e]} 10%, {HL[e]} 70%, transparent 70%)">{t}</span><span style="margin-left:14px">{labs[e]}</span>'
    lines.append('<div class="ln key">' + kk("ونَ") + kk("ینَ") + '</div>')
    lines.append('<div class="ln key">' + kk("انِ") + kk("نَ") + '</div>')
    lines.append('<div class="ln"><span>با «<span class="ar" style="font-size:19px">یَذْهَبُ</span>» (می‌رود):</span></div>')
    nums = []
    for k, i in enumerate([0,1,2,3,4,5,6,7,8,9,10,11,12]):
        p, pre, st, en, mn, *_ = FORMS[i]
        lines.append(f'<div class="ln f"><span class="p">{p}</span><span class="v">{ending_hl(pre, st, en)}</span><span class="m">{mn}</span></div>')
    body = f"""
    <div class="paper"></div><div class="margin"></div>
    {status(ink)}
    <div class="top"><div class="ib">{icon('close')}</div><div class="t">{TITLE} · {STEP}</div><div class="ib">{icon('style')}</div><div class="ib">{icon('pen')}</div></div>
    <div class="txt">{''.join(lines)}</div>
    <div class="sticky"><b>{icon('note','i','width:18px;height:18px')}دام‌ها</b>«<span class="ar">تَذْهَبُ</span>» دو صیغه دارد: <span class="ar">أَنْتَ</span> (تو می‌روی) و <span class="ar">هِیَ</span> (او زن می‌رود). از فاعل یا ضمیر بفهم.</div>
    <div class="bottom"><div class="btn b1">قبلی</div><div class="btn b2">متوجه شدم</div></div>
    <div class="navpill" style="background:#BDB39C"></div>"""
    return page(css, body, "#FBF6E9")

NAMES = [("۱_کتاب_سفید", m1), ("۲_کارت_یک_ایده", m2), ("۳_جدول_صرف", m3), ("۴_تمرکز_تیره", m4), ("۵_دفتر_ماژیک", m5)]

# ---------------------------------------------------------------- 6 chooser
def m6():
    ink, mute, acc = "#1F2328", "#6A6F78", "#1E6B66"
    new = [("کتاب سفید", NAMES[0][0]), ("کارت یک‌ایده", NAMES[1][0]), ("جدول صرف", NAMES[2][0]), ("تمرکز تیره", NAMES[3][0]), ("دفتر ماژیک", NAMES[4][0])]
    old = [("اسکرول عمودی","rows"),("کارت‌های کشویی","swipe"),("صفحه‌به‌صفحه","pages"),("فهرست جمع‌وجور","compact"),("تمرکز","focus"),("پرسش و پاسخ","qa"),("فقط نکته‌ها","spark"),("کشویی عمودی","vswipe"),("دو ستونه / کتابی","twocol")]
    css = f"""
    .bgimg{{position:absolute;inset:0;width:360px;height:780px}}
    .dim{{position:absolute;inset:0;background:rgba(12,14,18,.58)}}
    .sheet{{position:absolute;left:0;right:0;bottom:0;background:#fff;border-radius:26px 26px 0 0;padding:10px 16px 30px;color:{ink}}}
    .handle{{width:40px;height:4px;border-radius:2px;background:#D5D8DD;margin:0 auto 10px}}
    .hr{{display:flex;align-items:center}}
    .hr h2{{font-size:18px;font-weight:900;flex:1}}
    .hr .ib{{width:36px;height:36px;display:grid;place-items:center;color:{mute}}}
    .sub{{font-size:14px;color:{mute};margin-top:2px}}
    .lab{{font-size:14px;font-weight:700;color:{acc};margin:14px 2px 8px}}
    .grid{{display:grid;grid-template-columns:repeat(3,1fr);gap:12px 10px}}
    .th{{text-align:center;font-size:14px;font-weight:700}}
    .th .im{{position:relative;height:116px;border-radius:14px;overflow:hidden;border:1.5px solid #E2E5EA;margin-bottom:6px;background:#eee}}
    .th img{{width:100%;height:100%;object-fit:cover;object-position:50% 22%}}
    .th.on .im{{border:2.5px solid {acc};box-shadow:0 0 0 3px #D3E9E6}}
    .th.on{{color:{acc}}}
    .badge{{position:absolute;top:6px;left:6px;width:24px;height:24px;border-radius:12px;background:{acc};color:#fff;display:grid;place-items:center}}
    .chips{{display:flex;flex-wrap:nowrap;gap:8px;margin-left:-16px;overflow:hidden}}
    .chip{{display:flex;align-items:center;gap:6px;height:38px;padding:0 12px;border-radius:19px;background:#F2F4F6;font-size:14px;color:{ink};white-space:nowrap;flex:none}}
    .chip svg{{width:18px;height:18px;color:{mute}}}
    .all{{display:flex;align-items:center;justify-content:space-between;margin-top:16px;font-size:14px}}
    .sw{{width:44px;height:26px;border-radius:13px;background:{acc};position:relative}}
    .sw i{{position:absolute;top:3px;left:3px;width:20px;height:20px;border-radius:10px;background:#fff}}
    """
    thumbs = "".join(
        f'<div class="th {"on" if k==2 else ""}"><div class="im"><img src="{OUT}/{f}.png">' + (f'<span class="badge">{icon("check","i","width:16px;height:16px;stroke-width:2.6")}</span>' if k==2 else "") + f'</div>{n}</div>'
        for k,(n,f) in enumerate(new))
    chips = "".join(f'<div class="chip">{icon(ic)}{n}</div>' for n,ic in old)
    body = f"""
    <img class="bgimg" src="{OUT}/{NAMES[0][0]}.png"><div class="dim"></div>
    <div class="sheet"><div class="handle"></div>
      <div class="hr"><h2>سبک خواندن</h2><div class="ib">{icon('close')}</div></div>
      <div class="sub">فقط شکل نمایش عوض می‌شود؛ متن درس همان است.</div>
      <div class="lab">سبک‌های تازه</div>
      <div class="grid">{thumbs}</div>
      <div class="lab" style="display:flex;justify-content:space-between"><span>سبک‌های قبلی</span><span style="color:#6A6F78;font-weight:400">۹ سبک · بکش</span></div>
      <div class="chips">{chips}</div>
      <div class="all"><span>برای همهٔ درس‌ها</span><span class="sw"><i></i></span></div>
    </div>"""
    return page(css, body, "#000")

if __name__ == "__main__":
    import sys
    which = sys.argv[1:] or ["1","2","3","4","5","6"]
    pairs = []
    allm = NAMES + [("۶_انتخاب_سبک", m6)]
    for k in which:
        n, fn = allm[int(k)-1]
        h = f"{n}.html"; open(h, "w").write(fn())
        pairs.append((h, f"{OUT}/{n}.png"))
    render(pairs)
    print("done", which)
