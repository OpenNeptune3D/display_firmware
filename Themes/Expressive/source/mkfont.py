"""Builds fonts/*.zi: Roboto over the stock fonts. python mkfont.py <folder with the stock 0.zi 1.zi 2.zi>"""
import struct,sys,subprocess
import os
os.chdir(os.path.dirname(os.path.abspath(__file__)))
from zi import load,pixels,records
def enc(p):
    out=[3];i=0;n=len(p)
    while i<n:
        j=i
        while j<n and p[j]==0: j+=1
        w=j-i
        if j==n:
            while w>0: k=min(31,w);out.append(k);w-=k
            break
        k=j
        while k<n and p[k]==7: k+=1
        b=k-j
        if b==0:                      # grey pixel
            while w>7: q=min(31,w);out.append(q);w-=q
            if w==0 and j+1<n and p[j+1]: out.append(0xc0|p[j]<<3|p[j+1]);i=j+2
            else: out.append(0x80|w<<3|p[j]);i=j+1
        else:
            if b<=2:
                while w>31: out.append(31);w-=31
                out.append(0x40|(b-1)<<5|w)
            else:
                while w>0: q=min(31,w);out.append(q);w-=q
                while b>0: q=min(31,b);out.append(0x20|q);b-=q
            i=k
    return bytes(out)
def build(src,dst,name,ttf,size,base,em,codes,cell=0):
    """With a cell height the result is a new, larger font: characters outside codes stay empty."""
    b,t,R=load(src);h=cell or b[7];sh=8 if b[0x21] else 1
    cnt=records(b)
    open('codes.tmp','w').write('\n'.join(str(c) for c in codes if c in R))
    subprocess.run(['java','FontDump.java',ttf,str(size),str(h),str(base),str(em),'codes.tmp','glyphs.tmp'],check=True)
    d=open('glyphs.tmp','rb').read();G={};o=0
    while o<len(d):
        c,w=struct.unpack_from('>ii',d,o);o+=8;p=list(d[o:o+w*h]);o+=w*h;e=enc(p);assert pixels(e)==p,(c);G[c]=(w,e)
    if cell: G[0]=(1,enc([0]*h))
    recs=[]
    for k in range(cnt):
        x=t+10*k;recs.append((struct.unpack_from('<HB2s',b,x),int.from_bytes(b[x+5:x+8],'little')*sh,struct.unpack_from('<H',b,x+8)[0]))
    start=min(r[1] for r in recs if r[1]);nm=name.encode();hd=bytearray(b[:0x2c])
    table=bytearray(b[t:t+start]);data=bytearray();done={}
    for k,((c,w,kk),off,l) in enumerate(recs):
        if off==0: continue
        if cell and c not in G: table[10*k:10*k+10]=bytes(2)+b'\x09'+bytes(7);continue
        if c in G: w,g=G[c];key=('g',c)
        else: g=b[t+off:t+off+l];key=(off,l)
        if key not in done:
            while len(data)%sh: data.append(0)
            done[key]=start+len(data);data+=g
        struct.pack_into('<HB2s',table,10*k,c,w,kk);table[10*k+5:10*k+8]=(done[key]//sh).to_bytes(3,'little');struct.pack_into('<H',table,10*k+8,len(g))
    while sh>1 and len(data)%8: data.append(0)
    if sh>1: data+=bytes(4096)
    enc_=b'utf-8' if sh>1 else b'utf-8'
    n=sum(1 for k in range(cnt) if int.from_bytes(table[10*k+5:10*k+8],'little'))
    struct.pack_into('<I',hd,0x24,n);hd[7]=h;hd[0x11]=len(nm)+len(enc_); hd[0x20]=len(nm)
    body=nm+enc_+bytes(table)+bytes(data)
    struct.pack_into('<I',hd,0x14,len(body))
    open(dst,'wb').write(bytes(hd)+body);print(dst,len(body)+44,len(G),'replaced')
lat=list(range(0x21-1,0x7f))+list(range(0xa0,0x250))+list(range(0x370,0x470))+[0x2013,0x2014,0x2018,0x2019,0x201c,0x201d,0x2022,0x2026,0x20ac,0x2103]
if __name__=='__main__':
    S=sys.argv[1];B='fonts/Roboto-Regular.ttf'
    build(S+'/2.zi','fonts/2.zi','Roboto_18',B,16.5,14,.35,lat)
    build(S+'/1.zi','fonts/1.zi','Roboto_16_ascii',B,14,12,.3,lat)
    build(S+'/0.zi','fonts/0.zi','Roboto_Noto_16',B,15,12,.3,[c for c in lat if c<0x2000])
    H='fonts/Roboto-Bold.ttf'
    build(S+'/2.zi','fonts/3.zi','Roboto_Bold_26',H,20.5,20,0,lat,26)
    build(S+'/2.zi','fonts/4.zi','Roboto_Bold_48',H,40,38,0,[c for c in lat if c<0x100],48)
