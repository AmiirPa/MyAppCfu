import json
from common import explain_terms
import index_de
def retrofit(lessons, terms, subj):
    T={int(k):v for k,v in json.load(open('paye_titles.json'))[subj].items()}
    st=index_de.load(); st.setdefault('prereq',{})
    n_terms=0
    for L in lessons:
        need=explain_terms(L,terms,T,None)
        n_terms+=L['steps'][0]['b'].count('\n• ')
        if need:
            st['prereq'][L['id']]=[[T[n][0],f'«{T[n][1]}»: واژه‌های پایهٔ این درس آنجا از صفر توضیح داده شده‌اند.'] for n in need[:3]]
    index_de.save(st)
    return n_terms
