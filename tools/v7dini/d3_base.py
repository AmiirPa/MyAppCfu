from common import *
from figs import tree, chain, compare
BOOK3='دین و زندگی ۳ (دوازدهم انسانی، چاپ ۱۴۰۵)'
IDS3=['hasti-bakhsh','yegane-bi-hamta','towhid-va-sabk-zendegi','faghat-baraye-to','qodrat-parvaz','sonnathaye-khodavand-dar-zendegi',
 'dar-gero-kar-khish','bazgasht','zendegi-dar-donyaye-emruz-va-amal-be-ahkam-elahi','payehaye-ostovar','asr-shokoufai','negahi-be-tamadon-jadid','masouliyat-bozorg-ma']
def base3(num,title,sub,why,prereq,reading):
    return dict(id=f'dini3-{num:02d}-{IDS3[num-1]}',subject='dini',order=3000+num,num=num,grade='G12',book=BOOK3,
        badge=f'دین و زندگی ۳ (دوازدهم) — درس {fa(num)}',title=f'درس {fa(num)} دین ۳ (دوازدهم): {title}',sub=sub,why=why,
        prereq=prereq,reading=reading)
def intro3(L,sections,extra=''):
    pre='\n'.join('• '+p for p in L['prereq'])
    return dict(t='نقشهٔ درس، پیش‌نیاز و قرائت',
        b=f'🧩 پیش‌نیاز:\n{pre}\n\n🗺️ بخش‌های این درس به ترتیب کتاب:\n'+'\n'.join(f'{fa(i)}. {x}' for i,x in enumerate(sections,1))
          +(f'\n\n🎧 صفحهٔ قرائت این درس (پایان درس در کتاب): سورهٔ {ref(*L["reading"])}.' if L['reading'] else '\n\n🎧 این درس در PDF کتاب صفحهٔ قرائت جداگانه ندارد (تأیید نشده).')+' طبق «سخنی با دبیران» کتاب، از متن عربی و ترجمهٔ آیات صفحهٔ قرائت در امتحان کتبی و کنکور سؤال طرح نمی‌شود؛ '
          'اما آیات و احادیث داخل متن درس، محتوای آموزشی‌اند (از برداشت و مفهومشان سؤال می‌آید، حفظ عین متن لازم نیست). «دانش تکمیلی»، «بیشتر بدانیم»، پاورقی‌ها و «پیشنهاد» سؤال ندارند؛ «پاسخ به یک پرسش» و «نمونه» جزء متن آموزشی‌اند.'
          +(('\n\n'+extra) if extra else ''), d='', m='')
