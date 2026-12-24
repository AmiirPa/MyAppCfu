import re,os
import sys
SRC=sys.argv[1] if len(sys.argv)>1 else 'tools/glyphs/svg'; R=sys.argv[2] if len(sys.argv)>2 else 'planner/src/main'
M=[('sigma','math-function'),('chart','chart-histogram'),('coins','coins'),('feather','feather'),('quill','writing'),('pencil','pencil'),('palette','palette'),
('arabic',None),('scroll','hourglass'),('globe','world'),('people','users-group'),('brain','brain'),('scales','scale'),('bulb','bulb'),('question','zoom-question'),
('crescent','building-mosque'),('quran','book'),('moon_stars','moon-stars'),('star','star'),('abc','language'),('heart','heartbeat'),('flag','flag'),('defense','shield'),
('plant','plant-2'),('tool','tool'),('puzzle','puzzle'),('school','school'),('target','target'),('microscope','microscope'),('atom','atom'),('flask','flask'),('dna','dna-2'),
('triangle','triangle-square-circle'),('book','books'),('test','checklist'),('exam','clipboard-check'),('review_book','cards'),('sun','sun'),('moon','moon'),('cup','coffee'),
('pause','player-pause'),('shield','shield-check'),('bulb_off','bulb-off'),('calendar','calendar-event'),('calendar_time','calendar-time'),('inbox','inbox'),('calendar_x','calendar-x'),
# activity types (engine TaskKind + rest / commute), each its own glyph (MyAppCfu 2026-12-22)
('helper','notebook'),('test_konkur','list-check'),('mini_test','clipboard-list'),('tashrihi','edit'),('weekly_review','refresh'),
('monthly_review','calendar-repeat'),('video','player-play'),('final_prep','certificate'),('institute_exam','building'),('prereq','stairs'),
('analysis','report-analytics'),('skim','eye'),('drill','barbell'),('error_notebook','file-pencil'),('homework','home-edit'),('micro','bolt'),
('commute','bus')]
ARABIC=["M15.8,6.4C14.6,4.4 10.4,4.4 10.4,7.3C10.4,9.6 12.6,10.4 15.4,10.4C11.2,10.6 7,12.6 7,16.1C7,19.6 11.4,20.6 17,19.2"]
def paths(n):
    s=open(f'{SRC}/{n}.svg').read()
    out=[]
    for m in re.finditer(r'<path([^>]*)/?>',s):
        a=m.group(1)
        if 'stroke="none"' in a: continue
        out.append(re.search(r'\sd="([^"]+)"',a).group(1))
    return out
data={}
for k,n in M:
    ps=ARABIC if n is None else paths(n)
    data[k]=ps
    lic='hand-drawn «ع» stroke (MyAppCfu)' if n is None else f'Tabler Icons «{n}» (MIT, © Paweł Kuna, tabler.io/icons)'
    x=['<?xml version="1.0" encoding="utf-8"?>',f'<!-- MyAppCfu glyph «{k}»: {lic}. White stroke; tinted / drawn on the subject circle. -->',
       '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24" android:autoMirrored="false">']
    for d in ps:
        x.append(f'  <path android:strokeColor="#FFFFFFFF" android:strokeWidth="2" android:strokeLineCap="round" android:strokeLineJoin="round" android:fillColor="#00000000" android:pathData="{d}"/>')
    x.append('</vector>')
    open(f'{R}/res/drawable/gl_{k}.xml','w').write('\n'.join(x)+'\n')
# kotlin: drawable map + compose ImageVectors
kt=['package ir.konkur.planner.notify','','import ir.konkur.planner.R','',
'/**',' * MyAppCfu 2026-12-22 (the user: «آیکون svg کامل بزار برای همه چیز، هر درس آیکون خودش رو داشته باشه»): ONE vector glyph set',
' * for every subject and activity — res/drawable/gl_*.xml (notifications, widgets; bitmaps for RemoteViews on 8.1) and the same',
' * paths as Compose ImageVectors ([ir.konkur.planner.ui.components.Glyphs]) for the planner and the app. Generated from Tabler',
' * Icons (MIT, © Paweł Kuna) by tools/glyphs; «arabic» is a hand-drawn «ع» stroke. No letters, emoji or text glyphs.',' */',
'object GlyphRes {','    fun drawable(key: String): Int = when (key) {']
for k,_ in M: kt.append(f'        "{k}" -> R.drawable.gl_{k}')
kt+=['        else -> R.drawable.gl_book','    }','    val KEYS: List<String> = listOf('+', '.join(f'"{k}"' for k,_ in M)+')','}','']
open(f'{R}/java/ir/konkur/planner/notify/GlyphRes.kt','w').write('\n'.join(kt))
c=['package ir.konkur.planner.ui.components','','import androidx.compose.ui.graphics.Color','import androidx.compose.ui.graphics.SolidColor',
'import androidx.compose.ui.graphics.StrokeCap','import androidx.compose.ui.graphics.StrokeJoin','import androidx.compose.ui.graphics.vector.ImageVector',
'import androidx.compose.ui.graphics.vector.addPathNodes','import androidx.compose.ui.unit.dp','',
'/** MyAppCfu 2026-12-22: the same glyphs as res/drawable/gl_*.xml ([ir.konkur.planner.notify.GlyphRes]) as Compose icons (Tabler Icons, MIT). */',
'object Glyphs {','    private val cache = HashMap<String, ImageVector>()','    private val PATHS: Map<String, List<String>> = mapOf(']
for k,_ in M: c.append(f'        "{k}" to listOf('+', '.join('"'+d+'"' for d in data[k])+'),')
c+=['    )','','    /** the glyph of [key] (a [ir.konkur.planner.notify.SubjectIcons] key); the books glyph when unknown */',
'    fun of(key: String): ImageVector = synchronized(cache) { cache.getOrPut(key) { build(key, PATHS[key] ?: PATHS.getValue("book")) } }',
'','    /** the glyph of a subject id (planner or app id) */','    fun forSubject(id: String?): ImageVector = of(ir.konkur.planner.notify.SubjectIcons.key(id))','',
'    private fun build(name: String, ps: List<String>): ImageVector {',
'        val b = ImageVector.Builder(name = "gl_$name", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)',
'        ps.forEach { d -> b.addPath(pathData = addPathNodes(d), fill = null, stroke = SolidColor(Color.White), strokeLineWidth = 2f,',
'            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) }','        return b.build()','    }','}','']
open(f'{R}/java/ir/konkur/planner/ui/components/Glyphs.kt','w').write('\n'.join(c))
print(len(M))
