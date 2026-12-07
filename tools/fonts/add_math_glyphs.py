#!/usr/bin/env python3
"""
Adds the math glyphs the app font lacks to the bundled Vazirmatn files, so every formula (inline linear islands in
prose, the native display renderer, MCQ options) is drawn in ONE font instead of per-glyph system fallback
(on Samsung phones the fallback is the user's system font, so formulas looked like a different font, with
superscripts/subscripts at another size and height than the text around them).

  * superscript / subscript digits, signs and letters (⁰…⁹ ⁺⁻⁼⁽⁾ ⁿⁱ ₀…₉ ₊₋₌₍₎ ₐₑₒₓ… ᵃᵇ… ˣʸ) are synthesized from
    the SAME weight's own Vazirmatn glyphs (scaled like the font's own ¹²³), so they match the text exactly;
  * operators, relations, arrows, Greek, letterlike ℕℤℚℝℂ, floor/ceiling and angle brackets come from
    Noto Sans Math (SIL OFL 1.1, docs/fonts/NotoSansMath-OFL.txt), scaled to Vazirmatn's 2048 upm;
  * existing Vazirmatn glyphs are never replaced (only code points the font does not map are added).

Usage: python3 tools/fonts/add_math_glyphs.py NotoSansMath-Regular.ttf <original vazirmatn_bold.ttf> app/src/main/res/font/vazirmatn*.ttf
The script is idempotent (a second run adds nothing). Requires fontTools >= 4.40.
"""
import sys
from fontTools.ttLib import TTFont
from fontTools.ttLib.scaleUpem import scale_upem
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.recordingPen import DecomposingRecordingPen
from fontTools.pens.boundsPen import BoundsPen

SUP = dict(zip("⁰⁴⁵⁶⁷⁸⁹⁺⁻⁼⁽⁾ⁿⁱᵃᵇᶜᵈᵉᶠᵍʰʲᵏˡᵐᵒᵖʳˢᵗᵘᵛʷˣʸᶻ", "0456789+−=()niabcdefghjklmoprstuvwxyz"))
SUB = dict(zip("₀₁₂₃₄₅₆₇₈₉₊₋₌₍₎ₐₑₒₓₕₖₗₘₙₚₛₜᵢⱼᵣ", "0123456789+−=()aeoxhklmnpstijr"))
NOTO_RANGES = [(0x0300, 0x036F), (0x0370, 0x03FF), (0x2010, 0x205E), (0x20D0, 0x20F0), (0x2100, 0x214F),
               (0x2190, 0x21FF), (0x2200, 0x22FF), (0x2308, 0x230B), (0x2320, 0x2321), (0x25A1, 0x25A1), (0x25B3, 0x25B3),
               (0x25CB, 0x25CB), (0x27C0, 0x27FF)]
SCRIPT_SCALE = 0.542   # Vazirmatn's own ¹²³: digit height 1476 → 800
SUP_SHIFT = 667        # baseline of Vazirmatn's ¹²³
SUB_SHIFT = -300
MARK_CENTER = -540     # centre of a combining mark, relative to the pen (Vazirmatn x/a advance ≈ 1016…1114)
SIDE = 63              # side bearing added to each side (as in Vazirmatn's ²)


def is_mark(cp):
    return 0x0300 <= cp <= 0x036F or 0x20D0 <= cp <= 0x20F0


def add_glyph(font, name, glyph, advance, lsb, cp, mark=False):
    order = font.getGlyphOrder()
    order.append(name)
    font.setGlyphOrder(order)
    font['glyf'].glyphs[name] = glyph
    if hasattr(font['glyf'], 'glyphOrder'):
        font['glyf'].glyphOrder = order
    font['hmtx'].metrics[name] = (advance, lsb)
    for t in font['cmap'].tables:
        if t.isUnicode() and (t.format in (4, 12) or t.format == 0 and cp < 256):
            t.cmap[cp] = name
    if mark and 'GDEF' in font and font['GDEF'].table.GlyphClassDef is not None:
        font['GDEF'].table.GlyphClassDef.classDefs[name] = 3


def build(target_path, noto, script_src):
    font = TTFont(target_path)
    cmap = font.getBestCmap()
    # superscripts/subscripts are drawn from the BOLD cut: scaled to 54 % its strokes match the weight of the font's
    # own designed ¹²³ (a scaled regular digit looks visibly thinner than ² next to it)
    gs = script_src.getGlyphSet()
    scmap = script_src.getBestCmap()
    ngs = noto.getGlyphSet()
    ncmap = noto.getBestCmap()
    added = 0

    def from_own(cp, src, shift):
        g = scmap.get(ord(src))
        if g is None:
            return False
        pen = TTGlyphPen(None)
        rec = DecomposingRecordingPen(gs)
        gs[g].draw(rec)
        rec.replay(TransformPen(pen, (SCRIPT_SCALE, 0, 0, SCRIPT_SCALE, SIDE, shift)))
        glyph = pen.glyph()
        adv = int(round(script_src['hmtx'][g][0] * SCRIPT_SCALE)) + 2 * SIDE
        glyph.recalcBounds(font['glyf'])
        add_glyph(font, "uni%04X" % cp, glyph, adv, getattr(glyph, 'xMin', 0), cp)
        return True

    for table, shift in ((SUP, SUP_SHIFT), (SUB, SUB_SHIFT)):
        for ch, src in table.items():
            cp = ord(ch)
            if cp in cmap:
                continue
            if from_own(cp, src, shift):
                added += 1
    cmap = font.getBestCmap()
    for a, b in NOTO_RANGES:
        for cp in range(a, b + 1):
            if cp in cmap or cp not in ncmap:
                continue
            src = ncmap[cp]
            pen = TTGlyphPen(None)
            rec = DecomposingRecordingPen(ngs)
            ngs[src].draw(rec)
            if is_mark(cp):
                # no GPOS anchors are added, so a combining mark (x̄, v⃗) is drawn back over the previous letter:
                # zero advance, centred 0.26 em left of the pen (the middle of a lowercase Latin letter)
                bp = BoundsPen(ngs)
                ngs[src].draw(bp)
                dx = MARK_CENTER - (bp.bounds[0] + bp.bounds[2]) / 2 if bp.bounds else 0
                rec.replay(TransformPen(pen, (1, 0, 0, 1, int(round(dx)), 0)))
            else:
                rec.replay(pen)
            glyph = pen.glyph()
            glyph.recalcBounds(font['glyf'])
            adv = noto['hmtx'][src][0]
            add_glyph(font, "uni%04X" % cp, glyph, 0 if is_mark(cp) else adv, getattr(glyph, 'xMin', 0), cp, mark=is_mark(cp))
            added += 1
    cmap = font.getBestCmap()
    if 0x203E not in cmap:  # ‾ overline: a bar at the top of the digits
        pen = TTGlyphPen(None)
        pen.moveTo((0, 1560)); pen.lineTo((0, 1660)); pen.lineTo((1000, 1660)); pen.lineTo((1000, 1560)); pen.closePath()
        glyph = pen.glyph(); glyph.recalcBounds(font['glyf'])
        add_glyph(font, "uni203E", glyph, 1000, 0, 0x203E); added += 1
    if added:
        for rec in font['name'].names:
            if rec.nameID == 5 and "math glyphs" not in rec.toUnicode():
                rec.string = rec.toUnicode() + "; math glyphs added for MyAppCfu (Noto Sans Math, OFL)"
        font.save(target_path)
    print(f"{target_path}: +{added} glyphs")


def main():
    noto = TTFont(sys.argv[1])
    if noto['head'].unitsPerEm != 2048:
        scale_upem(noto, 2048)
    script_src = TTFont(sys.argv[2])
    for p in sys.argv[3:]:
        build(p, noto, script_src)


if __name__ == "__main__":
    main()
