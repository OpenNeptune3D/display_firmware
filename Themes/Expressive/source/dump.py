import re,sys,glob
A={}
def parse(p):
    comps=[];c=None;sec=None;ev=None
    for l in open(p,encoding='utf-8').read().split('\n'):
        ind=len(l)-len(l.lstrip(' '))
        if not l.strip():
            if sec=='E' and ev and c: c['ev'][ev].append('')
            continue
        if ind==0:
            m=re.match(r'(.+?)\s+(\S+)\s*//\s*id (\d+)',l); c={'t':m[1],'n':m[2],'id':int(m[3]),'a':{},'ev':{}};comps.append(c);sec=None
        elif ind==4: sec=l.strip()[0]
        elif sec=='A':
            m=re.match(r'\s+(\w+)\s*:\s*(.*)',l);v=m[2]
            if v.startswith('"'): v=re.match(r'"((?:[^"\\]|\\.)*)"',v)[0]
            else: v=v.split('//')[0].strip()
            c['a'][m[1]]=v
        elif sec=='E':
            if ind==8 : ev=l.strip();c['ev'][ev]=[]
            else: c['ev'][ev].append(l[12:])
    return comps
if __name__=='__main__':
    full='-f' in sys.argv
    for p in sorted(glob.glob(sys.argv[1]+'/pages/*.txt')):
        k=int(p.replace('\\','/').split('/')[-1][:3])
        if len(sys.argv)>2 and sys.argv[2]!='-f':
            if not any(int(r.split('-')[0])<=k<=int(r.split('-')[-1]) for r in sys.argv[2].split(',')): continue
        cs=parse(p); print('###',k,cs[0]['n'])
        for c in cs:
            a=c['a']; s=f"{c['id']}:{c['n']}[{c['t'][:9]}]"
            if 'w' in a: s+=f" {a.get('x')},{a.get('y')},{a['w']},{a['h']}"
            for q in ('sta','pic','picc','pic1','pic2','picc1','picc2','ppic','bpic','bco','bco1','bco2','pco','pco2','font','txt','val','tim','en','vis','drag','aph','effect','xcen','ycen','isbr','spax','borderw','maxval','minval','dez','wid','hig','cursor','vvs0','vvs1','format','lenth','vid','from'):
                if q in a: s+=f" {q}={a[q]}"
            print(s)
            for e,ls in c['ev'].items():
                ls=[x for x in ls if x.strip()]
                if full: print('   ',e,'|',' ; '.join(x.strip() for x in ls))
                elif ls: print('   ',e[:14],'|',' ; '.join(x.strip() for x in ls)[:160])
