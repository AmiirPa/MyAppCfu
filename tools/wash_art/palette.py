SUBJ={'fonoon':0xC8902A,'math':0x6366F1,'arabic':0x1F9D6B,'philosophy':0x7C5CBF,'sociology':0xE0663C,'history':0xC8693F,
'geography':0x2B8FC7,'psychology':0xD64F8A,'economics':0x3F9C3A,'farsi':0xD4A21C,'dini':0x13858F,'english':0xE0453F,
'social_identity':0x5B7FD9,'general_humanities':0xE65A6E,'farhangian':0x3C6E9E,'social_studies':0x8A9A2B,'hedyeh':0xE58A2B,
'payam':0x2EA3A3,'quran':0x1E7F5C,'science':0x2F9FCB,'tafakkor':0xF2A51B,'negaresh':0x8B6DD6,'media_environment':0x4BA35E,
'karfan':0x6B7A8F,'defa':0x6F7F3A,'honar':0xD8487F,'study_methods':0x8E7CF0,'unknown':0x6B7280}
SECT={'today':0x1F9D6B,'onboard_start':0x2E9E8F,'onboard_summit':0x5161D6,'onboard_check':0xE0663C,'empty':0x8E7CF0,'complete':0x6366F1,
'planner':0x8B7FE8,'exams':0xE2574C,'flashcards':0xD9A21F,'memorize':0xE88B5A,'settings':0x5E7A99,'progress':0x5161D6,'streak':0xE0663C,
'tools':0x1F9E95,'profile':0xB0679E,'library':0x2B8FC7,'saved':0xD8487F,'review':0x2E9E8F,'daily':0xE58A2B,'practice':0xE2574C,'menu':0x6B7A8F}
def rgb(h): return ((h>>16)&255,(h>>8)&255,h&255)
def lerp(a,b,t): return tuple(round(a[i]+(b[i]-a[i])*t) for i in range(3))
def hexs(c): return '#%02X%02X%02X'%c
def accent_for(mid):
    # warm gold unless the mid itself is warm/yellow -> use deep teal accent
    r,g,b=mid
    return (0x2E,0x8C,0x9E) if (r>180 and g>120 and b<90) else (0xF2,0xB1,0x34)
def pal(h, dark=False):
    m=rgb(h)
    return {'I':hexs((0x17,0x1A,0x1F)),'M':hexs(m),'P':hexs(lerp((255,255,255),m,0.30)),'D':hexs(lerp(m,(0,0,0),0.38)),
            'W':hexs((0xFF,0xFD,0xF8)),'A':hexs(accent_for(m))}
