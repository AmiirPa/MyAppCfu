#!/usr/bin/env python3
"""
«صفر تا فرهنگیان» (MyAppCfu) icon set — a port of the «معلم ۲۸» generator (MyAppCfu tools/icons/gen_icons_cfu.py, v2.6 graphics):
same helpers, nav / tile / tab icons, plus icons for this app's subjects (کنکور انسانی + فرهنگیان) and a «۱۴۰۶» launcher.
Usage: python3 tools/icons/gen_icons_cfu.py app/src/main/res
«معلم ۲۸» icon set generator (v2.6 graphics).
Writes rounded duotone 24dp vector drawables (res/drawable/ic_m_*.xml) and the adaptive launcher icon,
plus SVG previews in ./preview.  Duotone: primary paths at alpha 1, secondary at alpha SEC; the app tints
the whole icon with one colour (SrcIn keeps per-path alpha), so the icon takes the subject hue.
Usage: python3 gen_icons.py <res dir>
"""
import math, os, sys

SEC = 0.34
W = 1.9  # stroke width on a 24 grid

def circ(cx, cy, r):
    return f"M{cx-r:.2f},{cy:.2f}a{r},{r} 0 1,0 {2*r:.2f},0a{r},{r} 0 1,0 {-2*r:.2f},0Z"

def rr(x, y, w, h, r):
    return (f"M{x+r:.2f},{y:.2f}H{x+w-r:.2f}a{r},{r} 0 0 1 {r},{r}V{y+h-r:.2f}a{r},{r} 0 0 1 {-r},{r}"
            f"H{x+r:.2f}a{r},{r} 0 0 1 {-r},{-r}V{y+r:.2f}a{r},{r} 0 0 1 {r},{-r}Z")

def star(cx, cy, R, r, n=5, rot=-90):
    pts = []
    for i in range(2 * n):
        a = math.radians(rot + i * 180 / n)
        rad = R if i % 2 == 0 else r
        pts.append(f"{cx + rad*math.cos(a):.2f},{cy + rad*math.sin(a):.2f}")
    return "M" + "L".join(pts) + "Z"

def F(d, a=1.0):           # fill
    return ("f", d, a, 0)
def S(d, a=1.0, w=W):      # round stroke
    return ("s", d, a, w)
def B(d, w=W):             # secondary fill + primary outline of the same shape
    return [F(d, SEC), S(d, 1.0, w)]

def flat(layers):
    out = []
    for l in layers:
        if isinstance(l, list): out.extend(l)
        else: out.append(l)
    return out

HEART = "M12,20.5C6,16.5 3,13.3 3,9.4A4.6,4.6 0 0 1 12,6.9A4.6,4.6 0 0 1 21,9.4C21,13.3 18,16.5 12,20.5Z"
BUBBLE = "M5,4h14a2,2 0 0 1 2,2v9a2,2 0 0 1 -2,2h-6l-4,3.5V17H5a2,2 0 0 1 -2,-2V6a2,2 0 0 1 2,-2Z"
SHIELD = "M12,2.8L19.5,5.8V11C19.5,15.8 16.4,19.5 12,21.2C7.6,19.5 4.5,15.8 4.5,11V5.8Z"

ICONS = {
    # ── bottom navigation ──
    "nav_home": [F("M5,10.6L12,4.6L19,10.6V18.5a2,2 0 0 1 -2,2H7a2,2 0 0 1 -2,-2Z", SEC),
                 S("M4.6,10.4V18.5a2,2 0 0 0 2,2H17.4a2,2 0 0 0 2,-2V10.4"), S("M2.8,11.6L12,3.6L21.2,11.6"),
                 F("M9.8,20.5V15.8a2.2,2.2 0 0 1 4.4,0V20.5Z")],
    "nav_lessons": [F("M12,6.6C14,5 17,4.5 20.5,5V18.4C17,18 14,18.5 12,20Z", SEC),
                    S("M12,6.6C10,5 7,4.5 3.5,5V18.4C7,18 10,18.5 12,20C14,18.5 17,18 20.5,18.4V5C17,4.5 14,5 12,6.6Z"),
                    S("M12,6.6V20"), S("M6.2,9.2c1.3,-0.2 2.6,0 3.6,0.5M6.2,12.6c1.3,-0.2 2.6,0 3.6,0.5", 1.0, 1.6)],
    "nav_quiz": flat([B(rr(4.5, 4.5, 15, 16.5, 2.6)), F(rr(8.3, 2.4, 7.4, 4.2, 1.6)),
                      S("M8.6,13.4l2.4,2.4l4.6,-4.8")]),
    "nav_more": [F(rr(3.8, 3.8, 7.2, 7.2, 2.2)), F(rr(13, 3.8, 7.2, 7.2, 2.2), SEC),
                 F(rr(3.8, 13, 7.2, 7.2, 2.2), SEC), F(circ(16.6, 16.6, 3.7))],
    # ── home tiles ──
    "tile_notes": flat([B(rr(4.8, 3, 14.4, 18, 2.6)), F("M12.6,3V10.4l2.1,-1.5l2.1,1.5V3Z"),
                        S("M8.3,14H15.7M8.3,17.3H13", 1.0, 1.7)]),
    "tile_test": flat([B(rr(4, 3, 16, 18, 2.6)), F(circ(9, 8, 1.7)), S(circ(9, 12, 1.4), 1.0, 1.4),
                       S(circ(9, 16, 1.4), 1.0, 1.4), S("M12.4,8H16.2M12.4,12H16.2M12.4,16H15", 1.0, 1.7)]),
    "tile_past": [F(circ(12.6, 12, 7.6), SEC), S("M4.6,9.2A8.2,8.2 0 1 1 4.6,15"), S("M3.8,5.6V9.6H7.8"),
                  S("M12.6,7.8V12.3L15.4,14.1")],
    "tile_timer": flat([B(circ(12, 13.6, 7.4)), F(rr(9.6, 2.3, 4.8, 2.6, 1.2)), S("M12,4.9V6.2", 1.0, 1.6),
                        S("M12,13.6L15,10.6"), F(circ(12, 13.6, 1.4)), S("M18.4,6.6l1.3,-1.3", 1.0, 1.8)]),
    "tile_plan": [F("M3.6,10.2V7.6a2.5,2.5 0 0 1 2.5,-2.5H17.9a2.5,2.5 0 0 1 2.5,2.5V10.2Z", SEC),
                  S(rr(3.6, 5.1, 16.8, 15.4, 2.5)), S("M8,3V6.8M16,3V6.8"), S("M8.8,15.2l2.2,2.2l4.2,-4.4")],
    "tile_subjects": [F(rr(3.6, 4, 4.4, 16.5, 1.4)), F(rr(9.4, 6.2, 4.4, 14.3, 1.4), SEC), S(rr(9.4, 6.2, 4.4, 14.3, 1.4), 1.0, 1.6),
                      F("M15.1,7.6l3.6,-1l3.4,13.3l-3.6,1Z"), S("M3,20.8H21", 1.0, 1.6)],
    "tile_books": [F(rr(3.6, 15.2, 16.8, 5.3, 1.6)), F(rr(5.2, 9.6, 13.6, 5, 1.6), SEC), S(rr(5.2, 9.6, 13.6, 5, 1.6), 1.0, 1.6),
                   F(rr(6.8, 3.6, 11.2, 5.2, 1.6)), S("M15.5,17.9H18M14,12.1H16.5", 1.0, 1.4)],
    "tile_theme": flat([B("M12,3.5a8.5,8.5 0 0 0 0,17c1.3,0 2,-0.9 2,-1.9c0,-1.2 -1,-1.6 -1,-2.6c0,-0.9 0.7,-1.5 1.6,-1.5H17a3.5,3.5 0 0 0 3.5,-3.5C20.5,6.8 16.7,3.5 12,3.5Z"),
                        F(circ(7.6, 11.4, 1.5)), F(circ(9.4, 7.5, 1.5)), F(circ(13.9, 7, 1.5)), F(circ(16.8, 10.2, 1.4))]),
    "tile_qabul": [F("M6.6,11.6V15.4c0,1.7 2.4,3.1 5.4,3.1s5.4,-1.4 5.4,-3.1V11.6", SEC),
                   S("M6.6,11.6V15.4c0,1.7 2.4,3.1 5.4,3.1s5.4,-1.4 5.4,-3.1V11.6"),
                   F("M1.8,9.4L12,4.6L22.2,9.4L12,14.2Z"), S("M19.8,10.4V15.6", 1.0, 1.6), F(circ(19.8, 16.8, 1.4))],
    "advice": flat([B(BUBBLE), F("M12,14.2c-2.8,-1.8 -4,-3.1 -4,-4.6a2,2 0 0 1 4,-0.6a2,2 0 0 1 4,0.6c0,1.5 -1.2,2.8 -4,4.6Z")]),
    # ── lesson tabs / study sections ──
    "tab_text": flat([B("M6,3h8.2l4.6,4.6V19a2,2 0 0 1 -2,2H6a2,2 0 0 1 -2,-2V5a2,2 0 0 1 2,-2Z"),
                      F("M14,3V7.8H18.8Z"), S("M7.6,12.2H15.2M7.6,15.8H12.8", 1.0, 1.7)]),
    "tab_codes": flat([B(circ(8, 12, 4.8)), F(circ(8, 12, 1.6)), S("M12.8,12H21M17.6,12V15.2M20.2,12V14.2")]),
    "tab_map": [S("M9.7,9.7L6.8,7.1M14.3,9.7L17.2,7.1M9.7,14.3L6.8,16.9M14.3,14.3L17.2,16.9", 1.0, 1.6),
                F(circ(5.2, 5.6, 2.4), SEC), F(circ(18.8, 5.6, 2.4), SEC), F(circ(5.2, 18.4, 2.4), SEC), F(circ(18.8, 18.4, 2.4), SEC),
                S(circ(5.2, 5.6, 2.4), 1.0, 1.5), S(circ(18.8, 5.6, 2.4), 1.0, 1.5), S(circ(5.2, 18.4, 2.4), 1.0, 1.5), S(circ(18.8, 18.4, 2.4), 1.0, 1.5),
                F(circ(12, 12, 3.4))],
    "tab_tips": flat([B("M12,2.8a6.2,6.2 0 0 0 -3.6,11.2c0.6,0.5 1,1.2 1,2V17.2h5.2V16c0,-0.8 0.4,-1.5 1,-2A6.2,6.2 0 0 0 12,2.8Z"),
                      S("M9.6,20.4H14.4"), S("M12.6,6.8l-1.8,3.2h2.6l-1.8,3.2", 1.0, 1.6)]),
    "tab_cloze": [S("M3.5,6.5H20.5"), S("M3.5,12H7.2"), F(rr(9.4, 9.6, 11.1, 4.8, 1.6), SEC), S(rr(9.4, 9.6, 11.1, 4.8, 1.6), 1.0, 1.6),
                  S("M14.9,10.9V13.1", 1.0, 1.6), S("M3.5,17.5H14.5")],
    "tab_freq": [F("M12,21c-3.9,0 -6.5,-2.6 -6.5,-6.2c0,-3 2,-5 3.3,-6.8c0.4,1.6 1.2,2.6 2.3,3.1C11,7.6 12.6,4.6 15,3c-0.3,2.6 0.9,4.4 2.2,6.1c0.9,1.3 1.3,2.7 1.3,4.2C18.5,17.9 15.9,21 12,21Z", SEC),
                 S("M12,21c-3.9,0 -6.5,-2.6 -6.5,-6.2c0,-3 2,-5 3.3,-6.8c0.4,1.6 1.2,2.6 2.3,3.1C11,7.6 12.6,4.6 15,3c-0.3,2.6 0.9,4.4 2.2,6.1c0.9,1.3 1.3,2.7 1.3,4.2C18.5,17.9 15.9,21 12,21Z", 1.0, 1.7),
                 F("M12,19.2c-1.6,0 -2.7,-1 -2.7,-2.5c0,-1.5 1.3,-2.4 2.3,-3.9c0.9,1.4 3.1,2.4 3.1,4.1C14.7,18.2 13.6,19.2 12,19.2Z")],
    # ── subjects: عمومی ──
    "s_g_maaref": flat([B("M14.2,3.4A8.6,8.6 0 1 0 20.6,16.2A7,7 0 0 1 14.2,3.4Z"), F(star(17.2, 8.6, 3, 1.3))]),
    "s_g_info": [F(circ(12, 12, 8.6), SEC), S(circ(12, 12, 8.6)),
                 S("M12,3.6c-2.5,2.4 -3.7,5.2 -3.7,8.4s1.2,6 3.7,8.4c2.5,-2.4 3.7,-5.2 3.7,-8.4S14.5,6 12,3.6Z", 1.0, 1.6),
                 S("M3.6,12H20.4", 1.0, 1.6)],
    "s_g_law": [S("M12,4.2V19.6M7.6,20.6H16.4"), S("M4.8,7H19.2"),
                S("M6,7.2L3.3,13.2M6,7.2L8.7,13.2M18,7.2L15.3,13.2M18,7.2L20.7,13.2", 1.0, 1.3),
                F("M2.6,13.4a3.4,3.4 0 0 0 6.8,0Z", SEC), S("M2.6,13.4a3.4,3.4 0 0 0 6.8,0Z", 1.0, 1.6),
                F("M14.6,13.4a3.4,3.4 0 0 0 6.8,0Z"), F(circ(12, 4.2, 1.7))],
    "s_g_iq": [F("M4.5,7h3.6a2.1,2.1 0 1 1 4.2,0H16v3.7a2.1,2.1 0 1 1 0,4.2V19H12.3a2.1,2.1 0 1 0 -4.2,0H4.5Z", SEC),
               S("M4.5,7h3.6a2.1,2.1 0 1 1 4.2,0H16v3.7a2.1,2.1 0 1 1 0,4.2V19H12.3a2.1,2.1 0 1 0 -4.2,0H4.5Z", 1.0, 1.7),
               F(star(10.2, 13, 2.8, 1.1, 4, -90))],
    "s_g_ict": flat([B(rr(4.6, 4.8, 14.8, 10.6, 2)), S("M2.4,19H21.6", 1.0, 2.2),
                     S("M9.8,8.4l-2,1.7l2,1.7M14.2,8.4l2,1.7l-2,1.7", 1.0, 1.6)]),
    "s_g_eng": flat([B(BUBBLE), S("M8.9,14.2L12,6.9L15.1,14.2M10.1,11.6H13.9", 1.0, 1.7)]),
    "s_g_fa": [F("M20.2,3.4C13,4 8,9 6.4,16.6L8,17.1C10,12.6 13,9.6 17,8.1C15,10 13,12.1 11.6,14.6C15.6,14.1 19.2,10.1 20.2,3.4Z", SEC),
               S("M20.2,3.4C13,4 8,9 6.4,16.6L8,17.1C10,12.6 13,9.6 17,8.1C15,10 13,12.1 11.6,14.6C15.6,14.1 19.2,10.1 20.2,3.4Z", 1.0, 1.6),
               S("M7.4,16.8L3.6,20.6", 1.0, 2.1), F(circ(17.5, 20, 1.5))],
    "s_g_math": flat([B(rr(4.8, 2.8, 14.4, 18.4, 2.6)), F(rr(7.8, 5.8, 8.4, 3.8, 1.1)),
                      [F(circ(x, y, 1.15)) for y in (13.2, 17) for x in (9, 12, 15)]]),
    # ── subjects: تخصصی مشترک ──
    "s_s_asnad": flat([B(rr(4.2, 2.8, 12.4, 16.4, 2.2)), S("M7.6,7.4H13.2M7.6,10.8H11.4", 1.0, 1.6),
                       F("M14.2,17.6L13.2,21.6L15.9,20.3L18.6,21.6L17.6,17.6Z"), F(circ(15.9, 15.2, 3.5))]),
    "s_s_teach": flat([B(rr(3, 3.8, 18, 11.8, 2.2)), S("M8,15.6L6.4,20.6M16,15.6L17.6,20.6"),
                       S("M6.6,12.2L9.9,8.8L12.4,10.8L17.2,6.8", 1.0, 1.7)]),
    "s_s_edpsy": flat([B("M14.2,21V18h2.1a1.8,1.8 0 0 0 1.8,-1.8V13.5l1.6,-0.6c0.4,-0.2 0.5,-0.6 0.3,-1L18.2,9.3C17.6,5.6 14.8,3 11,3C6.7,3 3.6,6.3 3.6,10.4c0,2.3 1,4.2 2.7,5.5V21"),
                       F(star(11, 10, 3.6, 1.2, 4, -90))]),
    "s_s_measure": [S("M3.8,3.8V20.2H20.2"), F(rr(7, 12.4, 3.2, 5.8, 1)), F(rr(11.6, 8.4, 3.2, 9.8, 1), SEC),
                    S(rr(11.6, 8.4, 3.2, 9.8, 1), 1.0, 1.3), F(rr(16.2, 4.8, 3.2, 13.4, 1))],
    "s_s_dev": [S("M12,20.6V11"), F("M12,13.2C12,9.2 9.5,6.6 5,6.6C5,10.6 7.5,13.2 12,13.2Z", SEC),
                S("M12,13.2C12,9.2 9.5,6.6 5,6.6C5,10.6 7.5,13.2 12,13.2Z", 1.0, 1.6),
                F("M12,11C12,7 14.5,3.8 19.2,3.8C19.2,8 16.6,11 12,11Z"), S("M7,20.6H17")],
    "s_s_tech": flat([B(rr(4.6, 2.8, 14.8, 18.4, 2.6)), F("M10.2,8.6v6.6l5.4,-3.3Z"), S("M10.8,18.4H13.2", 1.0, 1.4)]),
    # ── subjects: آموزگار ابتدایی ──
    "s_p_quran": [F("M12,9.6C9.8,8 7,7.5 3.6,8V13.2C7,12.7 9.8,13.2 12,14.8C14.2,13.2 17,12.7 20.4,13.2V8C17,7.5 14.2,8 12,9.6Z", SEC),
                  S("M12,9.6C9.8,8 7,7.5 3.6,8V13.2C7,12.7 9.8,13.2 12,14.8C14.2,13.2 17,12.7 20.4,13.2V8C17,7.5 14.2,8 12,9.6Z", 1.0, 1.7),
                  S("M6.4,14.6L16.6,21M17.6,14.6L7.4,21"), F("M12,2.3l1.7,2.1l-1.7,2.1l-1.7,-2.1Z")],
    "s_p_math": [F("M7,3.2L11.4,10.8H2.6Z"), F(circ(16.6, 7.4, 3.8), SEC), S(circ(16.6, 7.4, 3.8), 1.0, 1.7),
                 F(rr(3.4, 13.6, 7, 7, 1.6), SEC), S(rr(3.4, 13.6, 7, 7, 1.6), 1.0, 1.7), S("M16.6,13.6V20.6M13.1,17.1H20.1", 1.0, 2.1)],
    "s_p_science": [F("M7.2,14.8H16.8L19,18.3A1.8,1.8 0 0 1 17.5,21H6.5A1.8,1.8 0 0 1 5,18.3Z", SEC),
                    S("M10.4,3.4V9L5,18.3A1.8,1.8 0 0 0 6.5,21H17.5A1.8,1.8 0 0 0 19,18.3L13.6,9V3.4M9,3.4H15"),
                    F(circ(10.6, 17.8, 1.15)), F(circ(13.8, 16.6, 0.9))],
    "s_p_farsi": [F("M15.6,3.8l4.6,4.6L9,19.6l-5.4,0.8l0.8,-5.4Z", SEC), S("M15.6,3.8l4.6,4.6L9,19.6l-5.4,0.8l0.8,-5.4Z", 1.0, 1.7),
                  F("M4.4,15L3.6,20.4L9,19.6Z"), S("M13.3,6.1l4.6,4.6", 1.0, 1.6)],
    "s_p_social": [F("M9,4.2L15,6.2V19.8L9,17.8Z", SEC), S("M3.5,6.2L9,4.2L15,6.2L20.5,4.2V17.8L15,19.8L9,17.8L3.5,19.8Z", 1.0, 1.7),
                   S("M9,4.2V17.8M15,6.2V19.8", 1.0, 1.4)],
    # ── subjects: مشاور ──
    "s_c_psychopath": flat([B(HEART, 1.7), S("M4.6,12H8.4L9.9,9.1L12.4,15L13.9,12H19.4", 1.0, 1.7)]),
    "s_c_principles": [F("M3,5.4a2,2 0 0 1 2,-2h9a2,2 0 0 1 2,2v5.8a2,2 0 0 1 -2,2H8.4L5,15.8V13.2a2,2 0 0 1 -2,-2Z", SEC),
                       S("M3,5.4a2,2 0 0 1 2,-2h9a2,2 0 0 1 2,2v5.8a2,2 0 0 1 -2,2H8.4L5,15.8V13.2a2,2 0 0 1 -2,-2Z", 1.0, 1.7),
                       F("M9.6,12.6a2,2 0 0 1 2,-2h7.4a2,2 0 0 1 2,2v4.6a2,2 0 0 1 -2,2v2l-2.8,-2H11.6a2,2 0 0 1 -2,-2Z")],
    "s_c_theory": [F(circ(8.8, 12, 5.6), SEC), S(circ(8.8, 12, 5.6), 1.0, 1.7), S(circ(15.2, 12, 5.6), 1.0, 1.7),
                   F("M12,7.18A5.6,5.6 0 0 1 12,16.82A5.6,5.6 0 0 1 12,7.18Z")],
    "s_c_psychometric": [F("M3.4,16.2A8.6,8.6 0 0 1 20.6,16.2Z", SEC), S("M3.4,16.2A8.6,8.6 0 0 1 20.6,16.2"),
                         S("M12,16.2L16.4,10.2", 1.0, 2.2), F(circ(12, 16.2, 2.2)), S("M3.4,19.6H20.6", 1.0, 1.6)],
    # ── subjects: مربی تربیتی ──
    "s_t_goals": [F(circ(11, 13, 8), SEC), S(circ(11, 13, 8), 1.0, 1.7), S(circ(11, 13, 4.2), 1.0, 1.6), F(circ(11, 13, 1.7)),
                  S("M11,13L19.4,4.6M16.2,4.2H19.8V7.8", 1.0, 1.8)],
    "s_t_role": [F(circ(8.4, 6.6, 3)), F("M3,20.6V17.4a5.4,5.4 0 0 1 10.8,0V20.6Z", SEC), S("M3,20.6V17.4a5.4,5.4 0 0 1 10.8,0V20.6", 1.0, 1.7),
                 F(circ(17.4, 10.4, 2.3)), F("M14,20.6V18.6a3.4,3.4 0 0 1 6.8,0V20.6Z")],
    "s_t_care": [F(circ(13, 7.2, 5), SEC),
                 F("M13,10.6c-2.6,-1.7 -3.8,-2.9 -3.8,-4.3a1.9,1.9 0 0 1 3.8,-0.6a1.9,1.9 0 0 1 3.8,0.6c0,1.4 -1.2,2.6 -3.8,4.3Z"),
                 S("M2.8,13.4H5.8L10.6,15.6H13.6A1.5,1.5 0 0 1 13.6,18.6H10.2", 1.0, 1.7),
                 S("M5.8,20.6H14.6L20.4,16.6A1.6,1.6 0 0 0 18.3,14.2L15.4,16", 1.0, 1.7)],
    "s_t_religion": [F("M5,13C5,8.6 8.5,6.8 12,4.8C15.5,6.8 19,8.6 19,13Z", SEC), S("M5,13C5,8.6 8.5,6.8 12,4.8C15.5,6.8 19,8.6 19,13Z", 1.0, 1.7),
                     S("M4,13H20V20.6H4Z", 1.0, 1.7), F("M10,20.6V17.4a2,2 0 0 1 4,0V20.6Z"), S("M12,4.8V2.4", 1.0, 1.5)],
    # ── subjects: علوم دفاعی ──
    "s_d_defa_1": [F("M6.4,2.6H10.4L13,9H9Z", SEC), F("M17.6,2.6H13.6L11,9H15Z"),
                   F(circ(12, 15.2, 5.6), SEC), S(circ(12, 15.2, 5.6), 1.0, 1.7), F(star(12, 15.4, 3.2, 1.35))],
    "s_d_defa_2": flat([B(SHIELD, 1.7), F(star(12, 11.6, 4.2, 1.8))]),
    "s_d_defa_3": [F("M6.4,5.8L9.3,8.3L12,4.4L14.7,8.3L17.6,5.8V10.4A5.6,5.6 0 0 1 6.4,10.4Z", SEC),
                   S("M6.4,5.8L9.3,8.3L12,4.4L14.7,8.3L17.6,5.8V10.4A5.6,5.6 0 0 1 6.4,10.4Z", 1.0, 1.7),
                   S("M12,16V21", 1.0, 1.8), F("M12,19.8C12,17.2 10,15.6 6.8,15.6C6.8,18.2 8.8,19.8 12,19.8Z"),
                   F("M12,18.6C12,16.6 13.6,15.2 16.6,15.2C16.6,17.2 15,18.6 12,18.6Z", SEC)],
    "s_d_defa_4": [S("M5,21V3.4"), F("M5,4.5C8,3 10.5,6 13.5,4.8C16,3.8 17.5,4 19.6,4.8V12.6C17.5,11.8 16,11.6 13.5,12.6C10.5,13.8 8,10.8 5,12.3Z", SEC),
                   S("M5,4.5C8,3 10.5,6 13.5,4.8C16,3.8 17.5,4 19.6,4.8V12.6C17.5,11.8 16,11.6 13.5,12.6C10.5,13.8 8,10.8 5,12.3", 1.0, 1.7),
                   F(star(12.3, 8.6, 2.2, 0.95))],
    # ══════════ MyAppCfu (کنکور انسانی + فرهنگیان ۱۴۰۶) ══════════
    "nav_plan": [F("M3.6,10.2V7.6a2.5,2.5 0 0 1 2.5,-2.5H17.9a2.5,2.5 0 0 1 2.5,2.5V10.2Z", SEC),
                 S(rr(3.6, 5.1, 16.8, 15.4, 2.5)), S("M8,3V6.8M16,3V6.8"), F(circ(8.6, 14.4, 1.3)), F(circ(12, 14.4, 1.3)), F(circ(15.4, 14.4, 1.3), SEC)],
    "nav_me": [F(circ(12, 8, 3.9)), F("M4,20.6V19a6,6 0 0 1 6,-6H14a6,6 0 0 1 6,6V20.6Z", SEC), S("M4,20.6V19a6,6 0 0 1 6,-6H14a6,6 0 0 1 6,6V20.6", 1.0, 1.7)],
    "tile_memo": flat([B(rr(4.2, 5.6, 13.4, 15.4, 2.4)), F(rr(7.2, 3, 13.4, 15.4, 2.4), SEC), S(rr(7.2, 3, 13.4, 15.4, 2.4), 1.0, 1.5),
                       F(star(13.9, 10.7, 3.3, 1.4))]),
    "tile_review": [F(circ(12, 12, 8.2), SEC), S("M19.6,10.4A8,8 0 1 0 18.4,16.4"), S("M20.2,5.8V10.6H15.4"), S("M8.6,12.2l2.2,2.2l4.2,-4.4")],
    "tile_flash": flat([B(rr(3.2, 6.2, 13.6, 10.4, 2.2)), F(rr(7.2, 3.2, 13.6, 10.4, 2.2), SEC), S(rr(7.2, 3.2, 13.6, 10.4, 2.2), 1.0, 1.5),
                        S("M6.6,11.4H13.4", 1.0, 1.6), S("M6.6,14H11", 1.0, 1.6)]),
    "tile_saved": flat([B("M6.4,3.4H17.6a1.6,1.6 0 0 1 1.6,1.6V20.6L12,16.4L4.8,20.6V5a1.6,1.6 0 0 1 1.6,-1.6Z")]),
    "tile_settings": [F(circ(12, 12, 7.2), SEC),
                      S("M12,3V5.2M12,18.8V21M3,12H5.2M18.8,12H21M5.6,5.6L7.2,7.2M16.8,16.8L18.4,18.4M5.6,18.4L7.2,16.8M16.8,7.2L18.4,5.6"),
                      S(circ(12, 12, 6.2), 1.0, 1.7), F(circ(12, 12, 2.4))],
    "tile_ai": flat([B(BUBBLE), F(star(12, 10.4, 3.6, 1.3, 4, -90))]),
    "tile_roadmap": [S("M5,19.5C5,14 19,15 19,9.5S11,5 11,4", 1.0, 1.8), F(circ(5, 19.5, 2.2)), F(circ(19, 9.5, 2.2), SEC), S(circ(19, 9.5, 2.2), 1.0, 1.5),
                     F("M11,2.2V7.6M11,2.6H16.2L14.8,4.2L16.2,5.8H11Z")],
    # subjects (ids from the curriculum: farsi, math, fonoon, sociology, history, arabic, philosophy, dini, geography, …)
    "s_farsi": [F("M20.2,3.4C13,4 8,9 6.4,16.6L8,17.1C10,12.6 13,9.6 17,8.1C15,10 13,12.1 11.6,14.6C15.6,14.1 19.2,10.1 20.2,3.4Z", SEC),
                S("M20.2,3.4C13,4 8,9 6.4,16.6L8,17.1C10,12.6 13,9.6 17,8.1C15,10 13,12.1 11.6,14.6C15.6,14.1 19.2,10.1 20.2,3.4Z", 1.0, 1.6),
                S("M7.4,16.8L3.6,20.6", 1.0, 2.1), F(circ(17.5, 20, 1.5))],
    "s_fonoon": flat([B(rr(3.6, 3.2, 16.8, 17.6, 2.6)), S("M7,8H11.2M12.8,8H17", 1.0, 1.7), S("M7,12.2H11.2M12.8,12.2H17", 1.0, 1.7),
                      F("M12,14.8l1.8,2.2l-1.8,2.2l-1.8,-2.2Z")]),
    "s_arooz": [S("M3.2,6.4H20.8", 1.0, 1.5), S("M4.2,11.2a2.4,2.4 0 0 0 4.8,0", 1.0, 1.8), S("M11,11.6H15", 1.0, 2.2), S("M17,11.2a2.4,2.4 0 0 0 4.8,0", 1.0, 1.8),
                F(rr(3.2, 15.4, 17.6, 5.2, 1.8), SEC), S("M6.6,18H9.6M14.4,18H17.4", 1.0, 1.6)],
    "s_arabic": flat([B(BUBBLE), S("M15.6,7.6C14,6.8 12.2,7.2 12.2,8.8C12.2,10.2 14,10.6 15.6,10.4C13,10.6 9.8,11.2 8.4,13", 1.0, 1.7), F(circ(9.4, 8.2, 1.2))]),
    "s_dini": [F("M5,13C5,8.6 8.5,6.8 12,4.8C15.5,6.8 19,8.6 19,13Z", SEC), S("M5,13C5,8.6 8.5,6.8 12,4.8C15.5,6.8 19,8.6 19,13Z", 1.0, 1.7),
               S("M4,13H20V20.6H4Z", 1.0, 1.7), F("M10,20.6V17.4a2,2 0 0 1 4,0V20.6Z"), S("M12,4.8V2.4", 1.0, 1.5)],
    "s_quran": [F("M12,9.6C9.8,8 7,7.5 3.6,8V13.2C7,12.7 9.8,13.2 12,14.8C14.2,13.2 17,12.7 20.4,13.2V8C17,7.5 14.2,8 12,9.6Z", SEC),
                S("M12,9.6C9.8,8 7,7.5 3.6,8V13.2C7,12.7 9.8,13.2 12,14.8C14.2,13.2 17,12.7 20.4,13.2V8C17,7.5 14.2,8 12,9.6Z", 1.0, 1.7),
                S("M6.4,14.6L16.6,21M17.6,14.6L7.4,21"), F("M12,2.3l1.7,2.1l-1.7,2.1l-1.7,-2.1Z")],
    "s_hedyeh": flat([B("M14.2,3.4A8.6,8.6 0 1 0 20.6,16.2A7,7 0 0 1 14.2,3.4Z"), F(star(17.2, 8.6, 3, 1.3))]),
    "s_english": flat([B(BUBBLE), S("M8.9,14.2L12,6.9L15.1,14.2M10.1,11.6H13.9", 1.0, 1.7)]),
    "s_math": [S("M3.8,3.8V20.2H20.2"), F(rr(7, 12.4, 3.2, 5.8, 1)), F(rr(11.6, 8.4, 3.2, 9.8, 1), SEC),
               S(rr(11.6, 8.4, 3.2, 9.8, 1), 1.0, 1.3), F(rr(16.2, 4.8, 3.2, 13.4, 1)), S("M6.4,9.6L10.4,6.2L13.4,7.4L18.4,3.6", 1.0, 1.4)],
    "s_history": [F("M7,4.2H17L12,12Z", SEC), S("M6.4,3.2H17.6M6.4,20.8H17.6"), S("M7.4,3.4C7.4,8 12,9.6 12,12C12,14.4 7.4,16 7.4,20.6M16.6,3.4C16.6,8 12,9.6 12,12C12,14.4 16.6,16 16.6,20.6", 1.0, 1.7),
                  F("M8.6,20.6C9.4,17.6 11,16.6 12,16.4C13,16.6 14.6,17.6 15.4,20.6Z")],
    "s_geography": [F(circ(11, 12.4, 7.8), SEC), S(circ(11, 12.4, 7.8), 1.0, 1.7),
                    S("M5.6,8.8c2,0.6 3,2 2.6,3.8c-0.3,1.4 1,2.2 2.2,2.6M13.6,5.2c-0.6,1.6 0.2,3 1.8,3.4c1.4,0.4 2,1.6 1.6,3", 1.0, 1.4),
                    F("M18.6,2.2a3.4,3.4 0 0 1 3.4,3.4c0,2.4 -3.4,5.6 -3.4,5.6s-3.4,-3.2 -3.4,-5.6a3.4,3.4 0 0 1 3.4,-3.4Z"), ]
                   ,
    "s_sociology": [F(circ(12, 6.4, 2.8)), F(circ(5.6, 9.4, 2.2), SEC), F(circ(18.4, 9.4, 2.2), SEC),
                    F("M7.4,20.4V17.4a4.6,4.6 0 0 1 9.2,0V20.4Z"), S("M2.4,19.4V17.6a3.2,3.2 0 0 1 4.6,-2.9M21.6,19.4V17.6a3.2,3.2 0 0 0 -4.6,-2.9", 1.0, 1.6)],
    "s_philosophy": flat([B("M4.4,7.2L12,3.2L19.6,7.2Z", 1.6), S("M6.8,9.6V17.4M10.2,9.6V17.4M13.8,9.6V17.4M17.2,9.6V17.4", 1.0, 1.8),
                          F(rr(3.6, 18, 16.8, 3, 1.2))]),
    "s_logic": [F(circ(8.8, 12, 5.6), SEC), S(circ(8.8, 12, 5.6), 1.0, 1.7), S(circ(15.2, 12, 5.6), 1.0, 1.7),
                F("M12,7.18A5.6,5.6 0 0 1 12,16.82A5.6,5.6 0 0 1 12,7.18Z")],
    "s_psychology": flat([B("M14.2,21V18h2.1a1.8,1.8 0 0 0 1.8,-1.8V13.5l1.6,-0.6c0.4,-0.2 0.5,-0.6 0.3,-1L18.2,9.3C17.6,5.6 14.8,3 11,3C6.7,3 3.6,6.3 3.6,10.4c0,2.3 1,4.2 2.7,5.5V21"),
                          F(star(11, 10, 3.6, 1.2, 4, -90))]),
    "s_economics": [F(rr(3, 15.6, 10, 3.6, 1.6), SEC), S(rr(3, 15.6, 10, 3.6, 1.6), 1.0, 1.5), F(rr(4, 11.4, 10, 3.6, 1.6)),
                    F(rr(3, 7.2, 10, 3.6, 1.6), SEC), S(rr(3, 7.2, 10, 3.6, 1.6), 1.0, 1.5),
                    S("M15.4,19.6L21,11.4M21,11.4V15.2M21,11.4H17.4", 1.0, 1.8)],
    "s_negaresh": [F("M15.6,3.8l4.6,4.6L9,19.6l-5.4,0.8l0.8,-5.4Z", SEC), S("M15.6,3.8l4.6,4.6L9,19.6l-5.4,0.8l0.8,-5.4Z", 1.0, 1.7),
                   F("M4.4,15L3.6,20.4L9,19.6Z"), S("M13.3,6.1l4.6,4.6", 1.0, 1.6)],
    "s_social": [F("M9,4.2L15,6.2V19.8L9,17.8Z", SEC), S("M3.5,6.2L9,4.2L15,6.2L20.5,4.2V17.8L15,19.8L9,17.8L3.5,19.8Z", 1.0, 1.7),
                 S("M9,4.2V17.8M15,6.2V19.8", 1.0, 1.4)],
    "s_identity": flat([B(rr(2.8, 5, 18.4, 14, 2.4)), F(circ(8.4, 10.6, 2.2)), F("M5,16.6a3.4,3.4 0 0 1 6.8,0Z"), S("M14,10H18M14,13.6H17", 1.0, 1.6)]),
    "s_science": [F("M7.2,14.8H16.8L19,18.3A1.8,1.8 0 0 1 17.5,21H6.5A1.8,1.8 0 0 1 5,18.3Z", SEC),
                  S("M10.4,3.4V9L5,18.3A1.8,1.8 0 0 0 6.5,21H17.5A1.8,1.8 0 0 0 19,18.3L13.6,9V3.4M9,3.4H15"),
                  F(circ(10.6, 17.8, 1.15)), F(circ(13.8, 16.6, 0.9))],
    "s_media": flat([B(rr(4.6, 2.8, 14.8, 18.4, 2.6)), F("M10.2,8.6v6.6l5.4,-3.3Z"), S("M10.8,18.4H13.2", 1.0, 1.4)]),
    "s_honar": flat([B("M12,3.5a8.5,8.5 0 0 0 0,17c1.3,0 2,-0.9 2,-1.9c0,-1.2 -1,-1.6 -1,-2.6c0,-0.9 0.7,-1.5 1.6,-1.5H17a3.5,3.5 0 0 0 3.5,-3.5C20.5,6.8 16.7,3.5 12,3.5Z"),
                     F(circ(7.6, 11.4, 1.5)), F(circ(9.4, 7.5, 1.5)), F(circ(13.9, 7, 1.5)), F(circ(16.8, 10.2, 1.4))]),
    "s_tafakkor": flat([B("M12,2.8a6.2,6.2 0 0 0 -3.6,11.2c0.6,0.5 1,1.2 1,2V17.2h5.2V16c0,-0.8 0.4,-1.5 1,-2A6.2,6.2 0 0 0 12,2.8Z"),
                        S("M9.6,20.4H14.4"), F(circ(12, 9, 1.6))]),
    "s_payam": flat([B(BUBBLE), F("M12,14.2c-2.8,-1.8 -4,-3.1 -4,-4.6a2,2 0 0 1 4,-0.6a2,2 0 0 1 4,0.6c0,1.5 -1.2,2.8 -4,4.6Z")]),
    "s_karfan": [F("M14.6,3.4a5,5 0 0 0 -4.6,6.8L3.8,16.4a2,2 0 0 0 2.8,2.8l6.2,-6.2a5,5 0 0 0 6.8,-4.6l-2.8,2.8l-2.8,-0.8l-0.8,-2.8Z", SEC),
                 S("M14.6,3.4a5,5 0 0 0 -4.6,6.8L3.8,16.4a2,2 0 0 0 2.8,2.8l6.2,-6.2a5,5 0 0 0 6.8,-4.6l-2.8,2.8l-2.8,-0.8l-0.8,-2.8Z", 1.0, 1.7),
                 F(circ(5.2, 17.8, 1))],
    "s_study": [F(circ(11, 13, 8), SEC), S(circ(11, 13, 8), 1.0, 1.7), S(circ(11, 13, 4.2), 1.0, 1.6), F(circ(11, 13, 1.7)),
                S("M11,13L19.4,4.6M16.2,4.2H19.8V7.8", 1.0, 1.8)],
    "s_defa": flat([B(SHIELD, 1.7), F(star(12, 11.6, 4.2, 1.8))]),
    "s_general": [F(rr(3.6, 15.2, 16.8, 5.3, 1.6)), F(rr(5.2, 9.6, 13.6, 5, 1.6), SEC), S(rr(5.2, 9.6, 13.6, 5, 1.6), 1.0, 1.6),
                  F(rr(6.8, 3.6, 11.2, 5.2, 1.6)), S("M15.5,17.9H18M14,12.1H16.5", 1.0, 1.4)],
    "s_farhangian": [F("M6.6,11.6V15.4c0,1.7 2.4,3.1 5.4,3.1s5.4,-1.4 5.4,-3.1V11.6", SEC),
                     S("M6.6,11.6V15.4c0,1.7 2.4,3.1 5.4,3.1s5.4,-1.4 5.4,-3.1V11.6"),
                     F("M1.8,9.4L12,4.6L22.2,9.4L12,14.2Z"), S("M19.8,10.4V15.6", 1.0, 1.6), F(circ(19.8, 16.8, 1.4))],
    # فرهنگیان sections
    "f_interview": [F("M3,5.4a2,2 0 0 1 2,-2h9a2,2 0 0 1 2,2v5.8a2,2 0 0 1 -2,2H8.4L5,15.8V13.2a2,2 0 0 1 -2,-2Z", SEC),
                    S("M3,5.4a2,2 0 0 1 2,-2h9a2,2 0 0 1 2,2v5.8a2,2 0 0 1 -2,2H8.4L5,15.8V13.2a2,2 0 0 1 -2,-2Z", 1.0, 1.7),
                    F("M9.6,12.6a2,2 0 0 1 2,-2h7.4a2,2 0 0 1 2,2v4.6a2,2 0 0 1 -2,2v2l-2.8,-2H11.6a2,2 0 0 1 -2,-2Z")],
    "f_iq": [F("M4.5,7h3.6a2.1,2.1 0 1 1 4.2,0H16v3.7a2.1,2.1 0 1 1 0,4.2V19H12.3a2.1,2.1 0 1 0 -4.2,0H4.5Z", SEC),
             S("M4.5,7h3.6a2.1,2.1 0 1 1 4.2,0H16v3.7a2.1,2.1 0 1 1 0,4.2V19H12.3a2.1,2.1 0 1 0 -4.2,0H4.5Z", 1.0, 1.7),
             F(star(10.2, 13, 2.8, 1.1, 4, -90))],
    "f_personality": flat([B(HEART, 1.7), S("M4.6,12H8.4L9.9,9.1L12.4,15L13.9,12H19.4", 1.0, 1.7)]),
    "f_teacher": flat([B(rr(3, 3.8, 18, 11.8, 2.2)), S("M8,15.6L6.4,20.6M16,15.6L17.6,20.6"), S("M6.6,12.2L9.9,8.8L12.4,10.8L17.2,6.8", 1.0, 1.7)]),
    "f_selection": flat([B(rr(4.2, 2.8, 12.4, 16.4, 2.2)), S("M7.6,7.4H13.2M7.6,10.8H11.4", 1.0, 1.6),
                         F("M14.2,17.6L13.2,21.6L15.9,20.3L18.6,21.6L17.6,17.6Z"), F(circ(15.9, 15.2, 3.5))]),
    # ── small UI glyphs ──
}

# MyAppCfu ships only its own subject icons (the «معلم ۲۸» subject drawings stay in that app's generator).
for _k in [k for k in ICONS if k[:4] in ("s_g_", "s_s_", "s_p_", "s_c_", "s_t_", "s_d_")]:
    del ICONS[_k]

def a2(x):
    return f"{int(round(x*255)):02X}"

def vector_xml(layers):
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<!-- Generated by MyAppCfu tools/icons/gen_icons_cfu.py (rounded duotone; tint the whole icon). -->',
           '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
           '    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">']
    for k, d, a, w in layers:
        if k == "f":
            out.append(f'    <path android:fillColor="#FF000000" android:fillAlpha="{a}" android:pathData="{d}"/>')
        else:
            out.append(f'    <path android:strokeColor="#FF000000" android:strokeAlpha="{a}" android:strokeWidth="{w}" '
                       f'android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="{d}"/>')
    out.append('</vector>')
    return "\n".join(out) + "\n"

def svg(layers, color="#0F6B62", size=24):
    parts = []
    for k, d, a, w in layers:
        if k == "f": parts.append(f'<path d="{d}" fill="{color}" fill-opacity="{a}"/>')
        else: parts.append(f'<path d="{d}" fill="none" stroke="{color}" stroke-opacity="{a}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"/>')
    return "".join(parts)

# ───────────────────────── launcher ─────────────────────────
# 108 grid; safe zone circle r=33 around (54,54).  Background: deep teal gradient + faint 8-point girih star.
def girih(cx, cy, R):
    # 8-point star (two overlapping squares) as a single path
    def sq(rot):
        pts = []
        for i in range(4):
            a = math.radians(rot + i * 90)
            pts.append(f"{cx + R*math.cos(a):.2f},{cy + R*math.sin(a):.2f}")
        return "M" + "L".join(pts) + "Z"
    return sq(0) + sq(45)

BOOK_L = "M53,60.5C47.6,56.6 40.8,55.1 33.6,56.2Q31.8,56.5 31.8,58.4V75.4Q31.8,77.2 33.6,77C40.8,76.1 47.6,77.4 53,81Z"
BOOK_R = "M55,60.5C60.4,56.6 67.2,55.1 74.4,56.2Q76.2,56.5 76.2,58.4V75.4Q76.2,77.2 74.4,77C67.2,76.1 60.4,77.4 55,81Z"
# «۲۸»: ۲ = a hook with two little teeth, ۸ = an inverted V; drawn as thick round strokes.
# MyAppCfu: «۱۴۰۶» (the exam year) instead of «۲۸»; ۱ ۴ ۰ ۶ as thick round strokes, ۰ a small diamond.
ONE = "M37.6,35.2Q39.2,42.6 38.4,50.4"
FOUR = "M44,35.4Q44.8,43 44.2,50.4M50.6,35.8Q46.6,34.2 45.6,37.4Q45.6,39.8 49,39.8Q45.4,40.4 45.6,43.2Q46.6,45.6 50.8,44.4"   # Persian ۴ (as in Vazirmatn): a stem on the left + an «ε» on its upper right (not the Arabic ٤)
SIX = "M61,36.2Q63.6,39.6 68,35.8M67.6,36Q66.6,44 61.6,50.4"
ZERO = "M56,42.6L58.4,45.6L56,48.6L53.6,45.6Z"
DIGITS = (ONE, FOUR, SIX)
DIGIT_W = 3.4   # stroke width of the digits (the ۴ needs open counters)
CAP = "M64.6,25.6L74,29.8L64.6,34L55.2,29.8Z"   # mortarboard resting on the ۶
TASSEL = "M71.8,31V36.6"
PEN = "M74.6,50.4L80.2,44.8L82.6,47.2L77,52.8L73.6,53.8Z"

def launcher(res):
    os.makedirs(f"{res}/drawable", exist_ok=True); os.makedirs(f"{res}/drawable-night", exist_ok=True)
    def bg(c1, c2, starA):
        return f'''<?xml version="1.0" encoding="utf-8"?>
<!-- Generated by MyAppCfu tools/icons/gen_icons_cfu.py: teal gradient + a faint girih star. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android" xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient android:type="linear" android:startX="0" android:startY="0" android:endX="108" android:endY="108">
                <item android:offset="0" android:color="{c1}"/>
                <item android:offset="1" android:color="{c2}"/>
            </gradient>
        </aapt:attr>
    </path>
    <path android:fillColor="#FFFFFFFF" android:fillAlpha="{starA}" android:pathData="{girih(54, 54, 46)}"/>
    <path android:fillColor="#FFFFFFFF" android:fillAlpha="{starA}" android:pathData="{circ(54, 54, 30)}"/>
</vector>
'''
    def fg(pageL, pageR, edge, gold, ink, mono=False):
        c = (lambda x: "#FF000000") if mono else (lambda x: x)
        layers = [
            (BOOK_L, c(pageL), None), (BOOK_R, c(pageR), None),
        ]
        out = ['<?xml version="1.0" encoding="utf-8"?>',
               '<!-- Generated by MyAppCfu tools/icons/gen_icons_cfu.py: open book, «۱۴۰۶» with a mortarboard, a pen. Inside the 66dp safe zone. -->',
               '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
               '    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">']
        # book shadow / cover edge
        if not mono:
            out.append(f'    <path android:fillColor="{edge}" android:pathData="M29.6,59.4V78.6Q29.6,80.2 31.4,80.1C40.6,79.4 48,80.6 54,84C60,80.6 67.4,79.4 76.6,80.1Q78.4,80.2 78.4,78.6V59.4Z"/>')
        for d, col, _ in layers:
            out.append(f'    <path android:fillColor="{col}" android:pathData="{d}"/>')
        # page lines
        lines = "M36.6,63.2C40.4,62.8 44.2,63.4 48,65M36.6,68.2C40.4,67.8 44.2,68.4 48,70M60,65C63.8,63.4 67.6,62.8 71.4,63.2M60,70C63.8,68.4 67.6,67.8 71.4,68.2"
        out.append(f'    <path android:strokeColor="{c(ink)}" android:strokeAlpha="{0.55 if not mono else 1}" android:strokeWidth="1.6" android:strokeLineCap="round" android:pathData="{lines}"/>')
        for d in DIGITS:
            out.append(f'    <path android:strokeColor="{c(gold)}" android:strokeWidth="{DIGIT_W}" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="{d}"/>')
        out.append(f'    <path android:fillColor="{c(gold)}" android:pathData="{ZERO}"/>')
        out.append(f'    <path android:fillColor="{c(gold)}" android:pathData="{CAP}"/>')
        out.append(f'    <path android:strokeColor="{c(gold)}" android:strokeWidth="1.6" android:strokeLineCap="round" android:pathData="{TASSEL}"/>')
        out.append(f'    <path android:fillColor="{c(gold)}" android:pathData="{circ(71.8, 37.8, 1.5)}"/>')
        out.append('</vector>')
        return "\n".join(out) + "\n"
    open(f"{res}/drawable/ic_launcher_background.xml", "w").write(bg("#FF0E7469", "#FF0A4A44", 0.07))
    open(f"{res}/drawable-night/ic_launcher_background.xml", "w").write(bg("#FF103B37", "#FF071C1A", 0.06))
    open(f"{res}/drawable/ic_launcher_foreground.xml", "w").write(fg("#FFFFFBF2", "#FFF1E8D4", "#FF063A35", "#FFF2BE4A", "#FF0E7469"))
    open(f"{res}/drawable-night/ic_launcher_foreground.xml", "w").write(fg("#FFE9F5F2", "#FFCFE6E1", "#FF041715", "#FFF2C14E", "#FF0E7469"))
    open(f"{res}/drawable/ic_launcher_monochrome.xml", "w").write(fg("", "", "", "", "", mono=True))

def launcher_svg(night=False):
    c1, c2 = ("#103B37", "#071C1A") if night else ("#0E7469", "#0A4A44")
    pl, pr, edge, gold, ink = ("#E9F5F2", "#CFE6E1", "#041715", "#F2C14E", "#0E7469") if night else ("#FFFBF2", "#F1E8D4", "#063A35", "#F2BE4A", "#0E7469")
    lines = "M36.6,63.2C40.4,62.8 44.2,63.4 48,65M36.6,68.2C40.4,67.8 44.2,68.4 48,70M60,65C63.8,63.4 67.6,62.8 71.4,63.2M60,70C63.8,68.4 67.6,67.8 71.4,68.2"
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 108 108" width="432" height="432">'
            f'<defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="{c1}"/><stop offset="1" stop-color="{c2}"/></linearGradient>'
            f'<clipPath id="c"><circle cx="54" cy="54" r="54"/></clipPath></defs><g clip-path="url(#c)">'
            f'<rect width="108" height="108" fill="url(#g)"/><path d="{girih(54,54,46)}" fill="#fff" fill-opacity="0.07"/><path d="{circ(54,54,30)}" fill="#fff" fill-opacity="0.07"/>'
            f'<path d="M29.6,59.4V78.6Q29.6,80.2 31.4,80.1C40.6,79.4 48,80.6 54,84C60,80.6 67.4,79.4 76.6,80.1Q78.4,80.2 78.4,78.6V59.4Z" fill="{edge}"/>'
            f'<path d="{BOOK_L}" fill="{pl}"/><path d="{BOOK_R}" fill="{pr}"/>'
            f'<path d="{lines}" stroke="{ink}" stroke-opacity="0.55" stroke-width="1.6" stroke-linecap="round" fill="none"/>'
            + "".join(f'<path d="{d}" stroke="{gold}" stroke-width="{DIGIT_W}" stroke-linecap="round" stroke-linejoin="round" fill="none"/>' for d in DIGITS)
            + f'<path d="{ZERO}" fill="{gold}"/>'
            f'<path d="{CAP}" fill="{gold}"/><path d="{TASSEL}" stroke="{gold}" stroke-width="1.6" stroke-linecap="round"/><path d="{circ(71.8,37.8,1.5)}" fill="{gold}"/>'
            f'<circle cx="54" cy="54" r="33" fill="none" stroke="#f00" stroke-opacity="0.0"/></g></svg>')

if __name__ == "__main__":
    res = sys.argv[1]
    os.makedirs(f"{res}/drawable", exist_ok=True)
    for name, layers in ICONS.items():
        open(f"{res}/drawable/ic_m_{name}.xml", "w").write(vector_xml(flat(layers)))
    launcher(res)
    # previews
    here = os.path.dirname(os.path.abspath(__file__)); pv = os.environ.get("ICON_PREVIEW", os.path.join(here, "preview")); os.makedirs(pv, exist_ok=True)
    names = list(ICONS); cols = 8; cell = 72
    rows = (len(names) + cols - 1) // cols
    body = []
    for i, n in enumerate(names):
        x, y = (i % cols) * cell, (i // cols) * cell
        body.append(f'<g transform="translate({x+12},{y+6}) scale(2)">{svg(flat(ICONS[n]))}</g>')
        body.append(f'<text x="{x+36}" y="{y+68}" font-size="8" text-anchor="middle" font-family="sans-serif">{n}</text>')
    open(f"{pv}/icons.svg", "w").write(f'<svg xmlns="http://www.w3.org/2000/svg" width="{cols*cell}" height="{rows*cell}"><rect width="100%" height="100%" fill="#fff"/>{"".join(body)}</svg>')
    # white-on-band emblems + small size (Hanofer 18px)
    body = []
    for i, n in enumerate(names):
        x, y = (i % cols) * 44, (i // cols) * 44
        body.append(f'<rect x="{x+2}" y="{y+2}" width="40" height="40" rx="12" fill="#0E7469"/><g transform="translate({x+10},{y+10})">{svg(flat(ICONS[n]), "#fff")}</g>')
    open(f"{pv}/emblems.svg", "w").write(f'<svg xmlns="http://www.w3.org/2000/svg" width="{cols*44}" height="{rows*44}"><rect width="100%" height="100%" fill="#fff"/>{"".join(body)}</svg>')
    open(f"{pv}/launcher.svg", "w").write(launcher_svg(False))
    open(f"{pv}/launcher_night.svg", "w").write(launcher_svg(True))
    print(len(names), "icons")
