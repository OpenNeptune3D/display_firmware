"""Nextion/TJC .zi v6 font reader/writer (column-major, bottom-up, run-length glyphs)."""
import struct
def records(b):
    """Slots in the glyph table: Unicode fonts have one per 16-bit code; 0x24 only counts the ones in use."""
    return 65536 if struct.unpack_from('<I',b,0x0c)[0]==65536 else struct.unpack_from('<I',b,0x24)[0]
def load(n):
    b=open(n,'rb').read(); t=0x2c+b[0x11]; R={}
    for k in range(records(b)):
        o=t+10*k; code,w,kl,kr=struct.unpack_from('<HBbb',b,o)
        if k==0 or code: R[code]=(w,kl,kr,int.from_bytes(b[o+5:o+8],'little'),struct.unpack_from('<H',b,o+8)[0])
    return b,t,R
def pixels(d,A=0):
    out=[]
    for x in d[1:]:
        if d[0]==1:
            m=x>>5;n=x&31
            if m==0: out+=[0]*n
            elif m==1: out+=[7]*n
            else: out+=[0]*n+[7]*(m-1)
        else:
            m=x>>6
            if m==0: out+=[7 if x&32 else 0]*(x&31)
            elif m==1: out+=[0]*(x&31)+[7]*((x>>5&1)+1) if A==0 else [0]*(x>>3&7)+[7]*(x&7)
            elif m==2: out+=[0]*(x>>3&7)+[x&7]
            else: out+=[x>>3&7,x&7]
    return out
def grid(p,w,h):
    g=[[0]*w for _ in range(h)]
    for i,v in enumerate(p[:w*h]): g[h-1-i%h][i//h]=v
    return g
