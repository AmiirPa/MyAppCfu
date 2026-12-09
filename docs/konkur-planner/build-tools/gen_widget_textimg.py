#!/usr/bin/env python3
"""v6: adds an ImageView twin «<id>_img» after every TextView of the widget child layouts.

Why: launchers inflate RemoteViews with a *restricted* context, and TextView ignores android:fontFamily="@font/…" there
(TextView only loads font resources when !context.isRestricted()). So widgets fell back to the system font.
v6 draws each widget text into a bitmap with the chosen Typeface (W4Text.kt) and shows it in this twin ImageView;
the TextView stays as the fallback (Android < 12, or the setting «متن ویجت با فونت سیستم»).

Idempotent: a layout that already has the twins is left alone. Run after gen_widgets.py:
    python3 /workspace/konkur/app/tools/gen_widget_textimg.py
"""
import os, re, glob

RES = "/workspace/konkur/app/app/src/main/res/layout"
KINDS = ["head", "line", "lineb", "para", "big", "row", "stat", "ring", "bar", "col", "cell", "btn"]
# ids whose text is start-aligned in a weighted / wrap slot → fitEnd (right side, RTL start); others fitCenter
START = {"h_title", "r_title", "a_label", "h_sub", "r_tail", "a_value", "n_title", "n_body"}

TV = re.compile(r'<TextView\b(.*?)/>', re.S)

def attr(body, name):
    m = re.search(r'android:%s="([^"]*)"' % name, body)
    return m.group(1) if m else None

def twin(body):
    vid = attr(body, "id")
    if not vid or not vid.startswith("@+id/"):
        return None
    name = vid[5:]
    w = attr(body, "layout_width") or "wrap_content"
    h = attr(body, "layout_height") or "wrap_content"
    extra = []
    for a in ("layout_weight", "layout_marginStart", "layout_marginEnd", "layout_marginTop", "layout_marginBottom", "paddingStart", "paddingEnd"):
        v = attr(body, a)
        if v is not None:
            extra.append(f'android:{a}="{v}"')
    scale = "fitEnd" if name in START else "fitCenter"
    return (f'<ImageView android:id="@+id/{name}_img" android:layout_width="{w}" android:layout_height="{h}" {" ".join(extra)} '
            f'android:visibility="gone" android:adjustViewBounds="false" android:scaleType="{scale}" android:importantForAccessibility="no" />')

def process(path, only=None):
    s = open(path, encoding="utf-8").read()
    if only is None and "_img\"" in s:
        return False
    root_tv = s.lstrip().startswith('<?xml') and re.match(r'\s*(<\?xml[^>]*>\s*)?<TextView', s)
    out, pos = [], 0
    for m in TV.finditer(s):
        t = twin(m.group(1))
        nm = (attr(m.group(1), "id") or "")[5:]
        if only is not None and nm not in only:
            t = None
        if t and f'id/{nm}_img"' in s:
            t = None
        out.append(s[pos:m.end()])
        if t:
            out.append("\n    " + t)
        pos = m.end()
    out.append(s[pos:])
    s2 = "".join(out)
    if root_tv:
        # a TextView root cannot have a sibling: wrap both in a FrameLayout that takes the TextView's layout params
        body = re.sub(r'^\s*(<\?xml[^>]*>\s*)', '', s2)
        m = TV.search(body)
        b = m.group(1)
        w = attr(b, "layout_width") or "match_parent"; h = attr(b, "layout_height") or "wrap_content"
        wt = attr(b, "layout_weight")
        A = 'xmlns:android="http://schemas.android.com/apk/res/android"'
        body = body.replace(A, "", 1)
        body = body.replace('android:layout_width="%s"' % w, 'android:layout_width="match_parent"', 1)
        body = body.replace('android:layout_height="%s"' % h, 'android:layout_height="%s"' % ("match_parent" if h == "0dp" else h), 1)
        if wt:
            body = body.replace('android:layout_weight="%s"' % wt, "", 1)
        # the twin keeps the same size
        body = body.replace('_img" android:layout_width="%s" android:layout_height="%s"' % (w, h),
                            '_img" android:layout_width="match_parent" android:layout_height="%s"' % ("match_parent" if h == "0dp" else h))
        if wt:
            body = re.sub(r'(_img"[^/]*?)android:layout_weight="%s"' % re.escape(wt), r'\1', body)
        s2 = ('<?xml version="1.0" encoding="utf-8"?>\n'
              f'<FrameLayout {A} android:layout_width="{w}" android:layout_height="{h}"' + (f' android:layout_weight="{wt}"' if wt else "") + '>\n    '
              + body.strip() + "\n</FrameLayout>\n")
    open(path, "w", encoding="utf-8").write(s2)
    return True

def main():
    n = 0
    for k in KINDS:
        for p in glob.glob(f"{RES}/w4_{k}_*.xml"):
            if process(p):
                n += 1
    # notifications: only the title gets a twin (the body stays real text; v4 broke with full-bitmap notifications)
    for k in ("nbig", "nsmall"):
        for p in glob.glob(f"{RES}/w4_{k}_*.xml"):
            if process(p, only={"n_title", "n_body"}):
                n += 1
    print("layouts updated:", n)

if __name__ == "__main__":
    main()
