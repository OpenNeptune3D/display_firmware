"""Proves that a restyled project behaves like the stock one: python verify.py <stock pages> <new pages>"""
import sys,glob,os,re,collections
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from dump import parse
import layout
LOOK={'x','y','w','h','endx','endy','bco','bco1','bco2','pco','pco1','pco2','sta','bpic','ppic','xcen','ycen','isbr','dis','font','wid','hig'}
def logic(e,big=()):
    """Event code without displayed texts and text colours. Labels in the title font may get font 3 where stock sets font 0."""
    f=lambda m:m[1]+'.font=0' if m[1] in big else m[0]
    return {k:[re.sub(r'\b(\w+)\.font=3\b',f,re.sub(r'\.pco=\d+','.pco=*',re.sub(r'\.txt="(?:[^"\\]|\\.)*"','.txt=*',l))) for l in v] for k,v in e.items()}
# Intended differences, each of them exact:
# the home page colours the nozzle temperature (layout.py, HOT);
HOT=[l.strip() for l in re.sub(r'\.pco=\d+','.pco=*',layout.HOT).split('\n')]
def without_hot(page,name,e):
    if page!=1 or name!='tm1': return e
    k,v=next((k,v) for k,v in e.items() if k.startswith('Timer Event'));n=len(HOT)
    assert [l.strip() for l in v[:n]]==HOT,'the nozzle colour code on the home page is not the expected one'
    return {**e,k:v[n:]}
# statistics parked beside the screen, none of which can be touched, except for a dummy picture that only wakes the
# backlight and the velocity, whose touch event (page 19, id 8) display_connector has no action for;
USELESS_TOUCH={(17,'p1'),(19,'pressure_val')}
PARKED={(p,n) for p,ns in {6:'t12 t13 t14',17:'p1',19:'t5 t1 t3 t6 x_pos y_pos pressure_val',23:'t4',27:'t12 t13 t14'}.items() for n in ns.split()}
# the emergency stop buttons are cut from picture 307 instead of 197.
PICC={(p,n,'picc','197','307') for p in (106,108) for n in ('b0','b1')}
bad=[];n=0;ch=collections.Counter()
A,B=(sorted(glob.glob(d+'/*.txt')) for d in sys.argv[1:3]);assert [os.path.basename(p) for p in A]==[os.path.basename(p) for p in B]
for p,q in zip(A,B):
    a,b=parse(p),parse(q);pg=os.path.basename(p)[:-4]
    if [(c['id'],c['n'],c['t']) for c in a]!=[(c['id'],c['n'],c['t']) for c in b]: bad.append((pg,'components differ'));continue
    k_=int(pg[:3]);big={c['n'] for c in b if c['a'].get('font')=='3'}
    for c,d in zip(a,b):
        n+=1
        if logic(c['ev'])!=without_hot(k_,c['n'],logic(d['ev'],big)): bad.append((pg,c['n'],'event code differs'))
        for k in set(c['a'])|set(d['a']):
            if c['a'].get(k)!=d['a'].get(k):
                ch[k]+=1
                if k not in LOOK and (k_,c['n'],k,c['a'].get(k),d['a'].get(k)) not in PICC: bad.append((pg,c['n'],k,c['a'].get(k),d['a'].get(k)))
        g=d['a'];x,y,w,h=(int(g.get(k,0)) for k in 'xywh')
        if 'w' in g and (x<0 or y<0 or x+w>272 or y+h>480): 
            ox,oy,ow,oh=(int(c['a'].get(k,0)) for k in 'xywh')
            if (k_,c['n']) in PARKED:
                if (k_,c['n']) not in USELESS_TOUCH and any(l.strip() for e in c['ev'].values() for l in e): bad.append((pg,c['n'],'parked although it has events'))
            elif not(ox<0 or oy<0 or ox+ow>272 or oy+oh>480): bad.append((pg,c['n'],'outside screen',x,y,w,h))
    # touch areas must not overlap more than in stock
    def T(cs): return [(c['n'],*[int(c['a'][k]) for k in 'xywh']) for c in cs if 'w' in c['a'] and c['t'].split()[0] in('Button','Hotspot') and any(l.strip() for e in c['ev'].values() for l in e)]
    def ov(ts): return {(s[0],t[0]) for i,s in enumerate(ts) for t in ts[i+1:] if min(s[1]+s[3],t[1]+t[3])-max(s[1],t[1])>2 and min(s[2]+s[4],t[2]+t[4])-max(s[2],t[2])>2}
    for o in ov(T(b))-ov(T(a)): bad.append((pg,'touch areas overlap',*o))
print(n,'components compared; changed attributes:',dict(ch));[print('  ',*x) for x in bad]
if bad: sys.exit(f'{len(bad)} differences from stock behaviour')
print('Behaviour is identical to stock, apart from the listed exceptions')
