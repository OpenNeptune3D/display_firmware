"""Recolours the spinner animations. .gmov is the display's copy (palette + runs), .gmovs the editor's (PNG frames)."""
import struct,sys
from hmi_patcher.picture import read_png,write_png
R=struct.Struct('<IIIHHIIII')
def frames(b): return [list(R.unpack_from(b,0x4c+40*i)) for i in range(struct.unpack_from('<I',b,0x0c)[0])]
PRI,TER,BRAND=(0xA2,0xCA,0xFF),(0x86,0xDC,0xEB),(0x5F,0xA8,0xF5)
def recolour(r,g,b):
    """White spinner -> primary; the violet and cyan boot spinner -> brand blue and tertiary."""
    if min(r,g,b)>=0xF0: return PRI
    a,z=(0x6E,0x5D,0xF7),(0x17,0xDB,0xFF);d=[z[i]-a[i] for i in range(3)]
    k=max(0,min(1,sum((v-a[i])*d[i] for i,v in enumerate((r,g,b)))/sum(x*x for x in d)))
    return tuple(round(BRAND[i]+(TER[i]-BRAND[i])*k) for i in range(3))
def source(b):
    fr=frames(b);base=min(f[2] for f in fr);out=bytearray(b[:0x4c+base]);pos=base
    for i,f in enumerate(fr):
        d=b[0x4c+f[2]:0x4c+f[2]+f[5]];p=d.index(b'\x89PNG');n=struct.unpack_from('<I',d,p-5)[0]
        w,h,px=read_png(d[p:p+n]);px=bytearray(px)
        for k in range(0,len(px),4):
            if px[k+3]: px[k:k+3]=bytes(recolour(*px[k:k+3]))
        png=write_png(w,h,bytes(px));e=d[:p-5]+struct.pack('<I',len(png))+d[p-1:p]+png+d[p+n:]
        struct.pack_into('<I',out,0x4c+40*i+8,pos);struct.pack_into('<I',out,0x4c+40*i+16,len(e));out+=e;pos+=len(e)
    for o in (0x18,0x28): struct.pack_into('<I',out,o,struct.unpack_from('<I',out,o)[0]+len(out)-len(b))
    return bytes(out)
def device(b):
    out=bytearray(b)
    for f in frames(b):
        s=0x4c+f[2];n=struct.unpack_from('<H',out,s+22)[0];assert out[s+24] in (5,6) and struct.unpack_from('<H',out,s+25)[0]==0 and 25+2*n<=f[5]
        for k in range(1,n):
            c=struct.unpack_from('<H',out,s+25+2*k)[0];r,g,bl=recolour((c>>11)*255//31,(c>>5&63)*255//63,(c&31)*255//31);struct.pack_into('<H',out,s+25+2*k,(r>>3)<<11|(g>>2)<<5|bl>>3)
    return bytes(out)
