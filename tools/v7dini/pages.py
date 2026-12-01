import subprocess,sys,re,json
def pages(pdf):
    n=int(re.search(r'Pages:\s+(\d+)',subprocess.run(['pdfinfo',pdf],capture_output=True,text=True).stdout).group(1))
    out=subprocess.run(['pdftotext',pdf,'-'],capture_output=True,text=True).stdout
    return out.split('\f')
if __name__=='__main__':
    pdf=sys.argv[1]; P=pages(pdf)
    json.dump(P,open(pdf.replace('.pdf','.pages.json'),'w'),ensure_ascii=False)
    for i,p in enumerate(P):
        if re.search(sys.argv[2],p): print(i+1, re.sub(r'\s+',' ',p[:120]))
