# DiniEnglishBookIndex1406 generator: live book ids + retired aliases
import json,os
R='/workspace/work/v7-dini-english/app/src/main/java/com/example/data/curriculum/DiniEnglishBookIndex1406.kt'
ST=os.path.join(os.path.dirname(__file__),'index_state.json')
def load(): return json.load(open(ST)) if os.path.exists(ST) else {'book':{},'aliases':{}}
def save(st):
    json.dump(st,open(ST,'w'),ensure_ascii=False,indent=1)
    def ks(x): return '"'+x.replace('\\','\\\\').replace('"','\\"')+'"'
    book=',\n'.join(f'        {ks(k)} to {v}' for k,v in st['book'].items())
    al=',\n'.join(f'        {ks(k)} to {ks(v)}' for k,v in st['aliases'].items())
    pr=',\n'.join(f'        {ks(k)} to listOf('+', '.join(f'{ks(a)} to {ks(b)}' for a,b in v)+')' for k,v in st.get('prereq',{}).items())
    open(R,'w').write('''package com.example.data.curriculum

/**
 * v7 «کتاب دقیق ۱۴۰۶» — دین و زندگی ۱–۳ و انگلیسی Vision 1–3.
 * [book]: شناسهٔ درس کتاب‌محور → شمارهٔ درس در کتاب (برای ترتیب و عنوان دست‌نخورده).
 * [aliases]: درس‌های تکراری/نادرستِ حذف‌شده → درس کتاب‌محور جانشین (نشانک و پیشرفت منتقل می‌شود).
 * منبع: tools/v7dini (اسکریپت تولید) و docs/textbook-sources-1406.md
 */
object DiniEnglishBookIndex1406 {
    private val book: Map<String, Int> = mapOf(
@BOOK@
    )

    val aliases: Map<String, String> = mapOf(
@AL@
    )

    /** پیش‌نیازهای صریح (به‌ویژه درس‌های «پایه از صفر») برای درس‌های کتاب‌محور دین و انگلیسی. */
    val prerequisites: Map<String, List<Pair<String, String>>> = mapOf(
@PR@
    )

    fun owns(id: String): Boolean = book.containsKey(id)
    fun isRetired(id: String): Boolean = id in aliases
    fun bookLessonNum(id: String): Int? = book[id]
}
'''.replace('@BOOK@',book).replace('@AL@',al).replace('@PR@',pr))
if __name__=='__main__':
    st=load()
    for i in range(1,15): st['book'][f'dini1-{i:02d}']=i
    old=['hadaf-zendegi','qodrat-parvaz','be-sooye-javedanegi','ayandeye-rowshan','manzelgahe-baad','vagheye-bozorg','farjam-kar','ahang-safar','etemad-bar-oo','yari-az-do-yar-aziz','fazilat-arastegi','payam-pooshidegi']
    tgt=[1,2,4,5,6,7,8,9,10,12,13,14]
    for i,(o,t) in enumerate(zip(old,tgt),1): st['aliases'][f'dini1-{i:02d}-{o}']=f'dini1-{t:02d}'
    st['aliases'].update({
     'dini_10_ch1_purpose_creation_theology':'dini1-01','dini_10_ch2_death_barzakh_hereafter':'dini1-05',
     'dini_10_ch3_friendship_ethics_society':'dini1-07','dini_01_grade10_1403_complete':'dini1-01',
     'dini_01_tawheed_degrees':'dini3-02-yegane-bi-hamta','dini_04_divine_laws_sunan_barzakh':'dini3-06-sonnathaye-khodavand-dar-zendegi',
     'dini_11_ch1_divine_guidance_quran_prophet':'dini2-01-hedayat-elahi','dini_11_ch2_imamate_ghadir_velayat':'dini2-07-emamat-tadavom-resalat',
     'dini_11_ch3_imams_life_ghaybat_velayat':'dini2-11-jahad-dar-rastaye-velayat-zaheri','dini_02_grade11_1404_complete':'dini2-01-hedayat-elahi',
     'dini_03_grade12_1405_complete':'dini3-01-hasti-bakhsh'})
    save(st)
