"""Mirror of MiniSvg validation + lesson checks. Usage: python3 validate.py module..."""
import sys, os, importlib, re, xml.etree.ElementTree as ET
sys.path.insert(0, os.path.dirname(__file__))
TAGS={"svg","g","rect","circle","ellipse","line","polyline","polygon","path","text","tspan","animate","animateTransform","title","desc"}
ANIM={"opacity","fill-opacity","stroke-opacity","r","rx","ry","cx","cy","x","y","width","height","x1","y1","x2","y2","stroke-width","stroke-dashoffset"}
def dur(s):
    if not s: return 0
    s=s.strip()
    try:
        if s.endswith("ms"): return float(s[:-2])/1000
        if s.endswith("s"): return float(s[:-1])
        return float(s)
    except: return 0
def val(e):
    if e.tag not in TAGS: raise ValueError("tag "+e.tag)
    if e.tag=="animate":
        if e.get("attributeName") not in ANIM: raise ValueError("anim attr "+str(e.get("attributeName")))
        if e.get("values") is None and (e.get("from") is None or e.get("to") is None): raise ValueError("no values")
        if dur(e.get("dur"))<=0: raise ValueError("dur")
    if e.tag=="animateTransform":
        if (e.get("type") or "translate") not in ("translate","rotate","scale"): raise ValueError("type")
        if dur(e.get("dur"))<=0: raise ValueError("dur")
    if e.tag=="path" and not e.get("d"): raise ValueError("path d")
    for c in e: val(c)
def check_svg(s):
    r=ET.fromstring(s)
    if r.tag!="svg": raise ValueError("root")
    vb=[float(x) for x in re.split(r"[\s,]+", r.get("viewBox","").strip()) if x]
    if len(vb)!=4 or vb[2]<=0 or vb[3]<=0: raise ValueError("viewBox")
    val(r)
bad=0
for name in sys.argv[1:]:
    m=importlib.import_module(name)
    ids=set()
    for L in m.LESSONS:
        if L["id"] in ids: print("DUP", L["id"]); bad+=1
        ids.add(L["id"])
        if len(L["examples"])<6: print("FEW EX", L["id"], len(L["examples"])); bad+=1
        for j,f in enumerate(L.get("figures",[]),1):
            try: check_svg(f["svg"])
            except Exception as ex: print("SVG", L["id"], j, ex); bad+=1
            if not (0<=f.get("after",1)<=len(L["steps"])): print("AFTER", L["id"], j); bad+=1
    print(name, len(m.LESSONS), "lessons OK" if not bad else f"{bad} problems")
sys.exit(1 if bad else 0)
