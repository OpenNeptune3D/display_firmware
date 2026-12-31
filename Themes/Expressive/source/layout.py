"""Lays out the stock Elegoo pages anew: positions, sizes, colours and fonts only. Names, ids and events stay as they are."""
import re,sys,os,glob
sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from dump import parse
c565=lambda h:(h>>19&31)<<11|(h>>10&63)<<5|(h>>3&31)
ONPRI=c565(0x05305C);PRI=c565(0xA2CAFF);SEC=c565(0x3C5075);ON=c565(0xE4EBF8);LINE=c565(0x6B7F9F);C1=c565(0x18233A);WARN=c565(0xF8CE7C)
TITLE,HERO=3,4          # fonts: 21 px bold for titles and values, 40 px bold for the one number a page is about
L={};BIG=set()          # BIG: labels whose events reset the font; they get TITLE instead (Chinese and Japanese keep font 1)
def s(page,**k):
    for n,v in k.items(): L.setdefault(page,{}).setdefault(n,{}).update(dict(zip('xywh',v)) if isinstance(v,tuple) else v)
def dark(page,*n):
    for x in n: s(page,**{x:{'pco':ONPRI}})
def left(page,names,wrap=None):
    for n in names.split(): s(page,**{n:{'xcen':0}|({} if wrap is None else {'isbr':wrap})})
def font(page,f,names):
    for n in names.split(): s(page,**{n:{'font':f}})
def big(page,names):
    for n in names.split(): BIG.add((page,n));s(page,**{n:{'font':TITLE}})
def title(page,n,w=212): s(page,**{n:(52,4,w,36)});left(page,n);big(page,n)
def drop(page,names):
    """Statistics without a place in the new layout: parked right of the screen, where the stock pages park theirs."""
    for i,n in enumerate(names.split()): s(page,**{n:(316,20+30*i,60,24)})
def nav(page,q=None,t='t0 t1 t2',m=None):
    X=[(0,90),(90,91),(181,91)]
    for i,n in enumerate(t.split()): s(page,**{n:(X[i][0]+1,448,X[i][1]-2,24)})
    for i,n in enumerate((q or '').split()):
        if n!='-': s(page,**{n:(X[i][0],421,X[i][1],59)})
    for i,n in enumerate((m or '').split()):
        if n!='-': s(page,**{n:(X[i][0],421,X[i][1],59)})
SW=(48,28)              # switch pictures 76 and 77
def pairs(y,h,n,gap=6): return [(8+131*(i%2),y+(h+gap)*(i//2),125,h) for i in range(n)]
def tile(page,r,label,b=None,sw=None,top=None):
    """Tile with an icon in the corner, the label below it and optionally a switch opposite the icon."""
    x,y,w,h=r;top=top or (40 if h<87 else 46);s(page,**{label:(x+12,y+top,w-16,h-top-4)});left(page,label,1)
    for n in (b or '').split(): s(page,**{n:r})
    if sw: s(page,**{sw:(x+w-SW[0]-9,y+(7 if h<87 else 11))+SW})

# 1 home: temperatures as the hero, one big print button, three shapes for the rest
s(1,q0=(8,248,256,100),m0=(8,248,256,100),p2=(38,274,48,48),t0=(116,274,142,48));left(1,'t0');big(1,'t0');dark(1,'t0')
for x,q,m,p,t in ((8,'q1','m1','p4','t1'),(95,'q3','m3','p3','t3'),(182,'q2','m2','p1','t2')):
    s(1,**{q:(x,354,82,118),m:(x,354,82,118),p:(x+17,366,48,48),t:(x-2,420,86,42)});s(1,**{t:{'isbr':1}})
s(1,nozzletemp=(88,76,170,50),bedtemp=(49,160,82,30),out_bedtemp=(181,160,82,30),q5=(131,146,133,58),x_pos=(38,217,58,24),y_pos=(126,217,58,24),z_pos=(212,217,54,24))
font(1,HERO,'nozzletemp');font(1,TITLE,'bedtemp out_bedtemp')
# 2, 3 files and levelling menu: separate pills, pager in a floating toolbar
for pg in (2,3):
    title(pg,'t25')
    for i in range(5):
        y=48+68*i;s(pg,**{f'q1{i}':(8,y,256,62),f't1{i}':(60,y+5,192,52),f'p1{i}':(25,y+18,26,26)});left(pg,f't1{i}',1)
    s(pg,q15=(66,394,68,66),m1=(66,394,68,66),q16=(138,394,68,66),m2=(138,394,68,66))
# 95 preheat: a thermostat card per heater
P4=lambda y,h:[(8+65*i,y,61,h) for i in range(4)]
title(95,'t3')
for i,(cur,t,q,b) in enumerate((('nozzletemp','nozzle','q4','b0'),('bedtemp','bed','q5','b1'))):
    y=48+126*i;s(95,**{cur:(74,y+8,184,50),t:(48,y+66,92,44),q:(182,y+66,74,44),b:(182,y+66,74,44)});left(95,cur);font(95,HERO,cur);font(95,TITLE,t)
for i,r in enumerate(P4(302,112)): s(95,**{f'q{i}':r,f'b{2+i}':r})
nav(95,'q6 - q8',m='m1 - m2')
# 6 preheat Pro: three heaters
title(6,'t3')
for i,(cur,t,q,m) in enumerate((('nozzletemp','nozzle','q4','m8'),('bedtemp','bed','q5','m9'),('out_bedtemp','hot_bed',None,'b0'))):
    y=48+85*i;s(6,**{cur:(62,y+10,86,30),cur+'_t':(80,y+44,66,22),t:(152,y+19,54,44),m:(212,y+18,46,46)});left(6,cur+' '+cur+'_t');font(6,TITLE,cur+' '+t);font(6,0,cur+'_t')
    s(6,**{cur+'_t':{'ycen':1},cur:{'ycen':1}})
    if q: s(6,**{q:(212,y+18,46,46)})
drop(6,'t12 t13 t14')
for i,r in enumerate(P4(306,108)): s(6,**{f'q{i}':r,f'm{4+i}':r})
nav(6,'q6 - q8',m='m1 - m2')
# 8 move: jog dial, Z rocker, step size and homing below
title(8,'t3')
for q,m,r in (('q1','m4',(54,52,88,44)),('q4','m7',(54,196,88,44)),('q5','m6',(4,102,44,88)),('q2','m5',(148,102,44,88)),('q12','m13',(58,106,80,80)),('q3','m8',(200,52,64,92)),('q0','m0',(200,148,64,92)),
              ('q6','m11',(8,312,82,48)),('q7','m12',(95,312,82,48)),('q8','m9',(182,312,82,48)),('q9','m10',(8,366,256,48))): s(8,**{q:r,m:r})
s(8,p0=(0,246,272,60),m19=(8,250,84,52),m14=(94,250,84,52),m18=(180,250,84,52));nav(8,'q10 q11 q13',m='- m1 m2')
# 9 extruder
title(9,'t5');s(9,nozzletemp=(50,54,82,36),bedtemp=(181,54,82,36),q0=(16,146,109,50),filamentlength=(18,152,105,38),q1=(147,146,109,50),filamentspeed=(149,152,105,38),
  q5=(8,214,256,98),m2=(8,214,256,98),t3=(106,238,150,50),q6=(8,318,256,94),m4=(8,318,256,94),t4=(106,340,150,50))
font(9,TITLE,'nozzletemp bedtemp filamentlength filamentspeed');left(9,'nozzletemp bedtemp t3 t4');big(9,'t3 t4');dark(9,'t3');nav(9,'q2 q3 q4',m='m0 m1 -')
# 126, 11 settings: switches as big tiles, shortcuts as pills, deeper pages as a list
def settings(pg,ttl,fan,fil,pills,rows):
    title(pg,ttl)
    for r,(b,t,sw) in zip(pairs(48,88,2),((fan[0],fan[1],'fanstatue'),(fil[0],fil[1],'filamentdec'))): tile(pg,r,t,b,sw)
    for (x,y,w,h),(b,t) in zip(pairs(142,58,4),pills): s(pg,**{t:(x+48,y+2,w-52,h-4)});left(pg,t,1);[s(pg,**{n:(x,y,w,h)}) for n in b.split()]
    for i,(b,t) in enumerate(rows): s(pg,**{t:(68,272+65*i,162,62)});left(pg,t,1);[s(pg,**{n:(8,272+65*i,256,62)}) for n in b.split()]
settings(126,'t8',('b4','t3'),('b6','t5'),(('b0','t0'),('b1','t10'),('b2','t2'),('b5','t4')),(('b7','t6'),('b8','t7'),('b9','t9')))
settings(11,'t8',('q3','t3'),('q5','t5'),(('q0 m0','t0'),('q6 m6','t6'),('q2','t2'),('q4 m4','t4')),(('q1 m1','t1'),('q7 m7','t7'),('q8 m9','t9')))
# 12, 31 language
title(12,'t0');title(31,'t0')
for i,r in enumerate(pairs(48,99,8)): s(12,**{f'q{i}':r,f'm{i+1}':r});s(31,**{f'p{i}':(r[0]+87,r[1]+8,30,30),f'm{i+1}':r})
# 13 homing, 16 heating
s(13,p0=(0,48,272,250),t1=(12,306,248,62))
s(16,level_heating=(12,306,248,62),q0={'y':44})
for pg in (13,16): s(pg,nozzletemp=(50,386,82,36),bedtemp=(181,386,82,36));font(pg,TITLE,'nozzletemp bedtemp');left(pg,'nozzletemp bedtemp')
for pg in (102,104,138,139): s(pg,nozzletemp=(110,373,96,30),bedtemp=(110,407,96,30))
# 19 printing: model and progress as the hero, media-player controls at the bottom
title(19,'t4');s(19,t4=(14,4,206,36))
s(19,b0=(226,1,43,43),cp0=(12,52,160,160),nozzletemp=(200,63,62,30),bedtemp=(200,118,62,30),zvalue=(200,173,62,30),t0=(14,216,244,38),printvalue=(13,267,122,48),t7=(160,264,102,28),printtime=(160,291,102,22),
  printprocess=(12,317,248,18))
s(19,printprocess={'sta':1,'bpic':189,'ppic':191},printvalue={'xcen':0},t7={'xcen':0},printtime={'isbr':0});font(19,HERO,'printvalue');font(19,TITLE,'t7')
for i,(v,m) in enumerate((('printspeed','m1'),('fanspeed','m2'),('flow_speed','m0'))): s(19,**{v:(40+89*i,350,50,40),m:(4+89*i,346,86,46)})
for q,m,x,w in (('q3','led',4,52),('q0','set',60,52),('q1','pause',116,96),('q2','stop',216,52)): s(19,**{q:(x,398,w,76),m:(x,398,w,76)})
s(19,led2=(18,424,24,24),p0=(148,406,32,32),t2=(118,440,92,28),q5=(178,170,20,36),q7=(178,115,20,36),q9=(96,351,34,36));dark(19,'t2');drop(19,'t5 t1 t3 t6 x_pos y_pos pressure_val')
# 28 filament while printing
title(28,'t8')
# The red heater-off bar must be centred on (235,215): display_connector copies the home page's power button from there
s(28,p0=(0,44,272,60),t1=(12,50,120,48),m8=(8,48,127,52),t2=(140,50,120,48),m9=(137,48,127,52),p1=(10,108,252,50),m10=(12,110,82,46),m11=(95,110,82,46),m12=(178,110,82,46),
  targettemp=(16,161,150,50),q0=(16,214,92,50),m1=(16,214,92,50),q1=(112,214,92,50),m2=(112,214,92,50),q2=(212,166,46,98),m3=(212,166,46,98),nozzletemp=(48,281,84,40),bedtemp=(179,281,84,40),
  q3=(8,330,150,84),m4=(8,330,150,84),t3=(12,378,142,32),q4=(164,330,100,84),m5=(164,330,100,84),t4=(166,378,96,32))
font(28,HERO,'targettemp');font(28,TITLE,'nozzletemp bedtemp');left(28,'nozzletemp bedtemp');dark(28,'t3');nav(28,'q5 q6 q7','t5 t6 t7','- m6 m7')
# 27 the same for the Pro
title(27,'t8')
s(27,b0=(8,50,84,42),b1=(94,50,84,42),b2=(180,50,84,42),t1=(8,92,84,34),t2=(94,92,84,34),t0=(180,92,84,34),p1=(10,132,252,50),m10=(12,134,82,46),m11=(95,134,82,46),m12=(178,134,82,46),
  targettemp=(16,183,150,48),q0=(16,234,92,48),m1=(16,234,92,48),q1=(112,234,92,48),m2=(112,234,92,48),q2=(212,188,46,94),m3=(212,188,46,94),q3=(8,352,125,62),m4=(8,352,125,62),t3=(52,352,78,62),q4=(139,352,125,62),m5=(139,352,125,62),t4=(183,352,78,62))
for i,n in enumerate(('nozzletemp','bedtemp','out_bedtemp')): s(27,**{n:(10+87*i,296,78,24),n+'_t':(10+87*i,320,78,22)});s(27,**{n:{'ycen':1},n+'_t':{'ycen':1}})
drop(27,'t12 t13 t14');font(27,HERO,'targettemp');dark(27,'t3');nav(27,'q5 q6 q7','t5 t6 t7','- m6 m7')
# 29, 105, 135 speed. b0-b5 must stay below y=50: the host deselects them with the 50 px high picture 58
for pg in (29,105,135):
    title(pg,'t8');s(pg,b0=(8,52,84,46),b1=(94,52,84,46),b2=(180,52,84,46),targetspeed=(46,108,150,52),b6=(16,166,90,52),b8=(110,166,52,52),b7=(166,166,90,52),b3=(14,226,81,48),b4=(95,226,82,48),b5=(177,226,81,48));font(pg,HERO,'targetspeed');nav(pg,None,'t5 t6 t7','m2 - m3')
    if pg!=29:
        for i in range(3): s(pg,**{f'b{9+i}':(8+87*i,290,82,124),f't{1+i}':(10+87*i,362,78,44)})
# 30, 96, 127 adjust while printing. b2-b4 of 127 must stay below y=43 for the same reason (picture 65)
for pg in (30,96,127): title(pg,'t1');s(pg,t8=(20,50,232,22),z_offset=(46,70,150,50));left(pg,'t8');font(pg,HERO,'z_offset')
for pg in (30,96): s(pg,q0=(16,124,118,50),m1=(16,124,118,50),q1=(138,124,118,50),m2=(138,124,118,50),p0=(10,180,251,43),m7=(12,180,82,43),m8=(95,180,82,43),m9=(178,180,82,43));nav(pg,'q5 q6 q7','t5 t6 t7','m3 m4 -')
s(127,b1=(16,124,118,50),b0=(138,124,118,50),b2=(13,178,82,46),b3=(95,178,82,46),b4=(177,178,82,46));nav(127,'q5 q6','t5 t6 t7','m3 m4')
A=pairs(238,85,4);tile(127,A[0],'t10',None,'filamentdec');tile(127,A[1],'t0',None,'p1');tile(127,A[2],'t2','b5');tile(127,A[3],'t9')
s(30,hot_bed=(62,243,118,44),b0=(204,239,52,52));font(30,TITLE,'hot_bed');A=pairs(298,112,2);tile(30,A[0],'t10',None,'filamentdec');tile(30,A[1],'t2')
A=pairs(238,112,2);tile(96,A[0],'t10',None,'filamentdec');tile(96,A[1],'t2')
# 32, 33 temperature presets
title(32,'t5')
for i,r in enumerate(pairs(48,112,4)+[(8,284,256,76)]):
    x,y,w,h=r;s(32,**{f'q{i}':r,f't{i}':(x+12,y+64,w-20,36) if i<4 else (70,y+10,160,56)});left(32,f't{i}');big(32,f't{i}')
title(33,'t5');s(33,p1=(10,48,252,50),m10=(12,50,82,46),m11=(95,50,82,46),m12=(178,50,82,46))
for i,(v,q,a,ma,b,mb) in enumerate((('nozzletemp','q4','q0','m1','q1','m2'),('bedtemp','q5','q2','m3','q3','m4'))):
    y=106+164*i;s(33,**{v:(66,y+14,140,52),q:(62,y+10,148,60),a:(16,y+92,118,58),ma:(16,y+92,118,58),b:(138,y+92,118,58),mb:(138,y+92,118,58)})
font(33,HERO,'nozzletemp bedtemp')
# 35 information: the host paints y 400-460
title(35,'t10');s(35,t0=(20,54,236,20),machine=(20,76,236,38));font(35,TITLE,'machine')
for (x,y,w,h),t,v in zip(pairs(128,82,6),('t1','t8','t2','t3','t4','t5'),('size','t9','sversion','lversion','t6','t7')): s(35,**{t:(x+8,y+4,w-12,40),v:(x+8,y+48,w-10,28)});left(35,t,1);left(35,v)
font(35,2,'t7');left(35,'t0 machine');s(35,b0=(48,408,176,42));s(35,b0={'pco':ONPRI,'pco2':ONPRI})
# 41 numeric keypad
s(41,q0=(8,435,187,43),b0=(8,435,187,43),show=(16,262,240,30),b10=(220,223,50,32),q12=(197,300,67,43),b200=(197,300,67,43),q11=(197,345,67,43),b251=(197,345,67,43),q13=(197,345,67,43),q10=(197,390,67,88),b210=(197,390,67,88))
for n,(cx,ry) in {1:(0,2),2:(1,2),3:(2,2),4:(0,1),5:(1,1),6:(2,1),7:(0,0),8:(1,0),9:(2,0)}.items():
    r=(8+63*cx,300+45*ry,61,43);s(41,**{f'q{n}':r,f'b{n}':r})
s(132,b210={'pco':ONPRI,'pco2':ONPRI})
# 42, 111 advanced: thick brightness slider with a bar as handle
for pg in (42,111):
    title(pg,'t0');s(pg,q4=(18,56,28,28),t2=(54,56,200,28),h0=(18,90,236,36));left(pg,'t2');s(pg,h0={'bco':SEC,'bco1':PRI,'pco':ON,'wid':8,'hig':36})
    A=pairs(142,82,2);tile(pg,A[0],'t1',None,'keysound');tile(pg,A[1],'t3',None,'p0')
A=pairs(230,82,2);tile(42,A[0],'t4','b0');tile(42,A[1],'t5','b1')
A=pairs(230,82,4)
for r,b,t in zip(A,('b0','b1','b2','b3'),('t5','t6','t7','t8')): tile(111,r,t,b)
s(111,b4=(8,406,256,62),t4=(68,406,162,62));left(111,'t4',1)
# 54, 55 motor pages
title(54,'t0');s(54,motorvalue=(56,64,160,56),q0=(16,136,118,60),m4=(16,136,118,60),q1=(138,136,118,60),m5=(138,136,118,60),p1=(10,208,252,50),m10=(12,210,82,46),m11=(95,210,82,46),m12=(178,210,82,46));font(54,HERO,'motorvalue')
title(55,'t4')
for i,(q,m,k,m2,n,t) in enumerate((('q0','m4','q1','m5','xaxis','t0'),('q2','m1','q3','m2','yaxis','t1'),('q4','m3','q5','m6','zaxis','t2'),('q6','m7','q7','m8','eaxis','t3'))):
    cy=156+68*i;s(55,**{q:(64,cy-20,42,40),m:(64,cy-20,42,40),k:(215,cy-20,42,40),m2:(215,cy-20,42,40),n:(118,cy-15,86,30),t:(3,cy-15,62,30)})
# dialogs: bottom sheets with stacked buttons
YES,NO,ONE=(16,356,240,54),(16,416,240,48),(16,400,240,58)
def sheet(pg,q,yes,no=None,texts='',r=(0,168,272,312)):
    s(pg,**{q:r});s(pg,**{yes:YES if no else ONE});dark(pg,yes);big(pg,yes)
    if no: s(pg,**{no:NO})
    for t in texts.split(): s(pg,**{t:(18,240,236,108)});left(pg,t,1)
for pg,t in ((10,'t1'),(15,'t1'),(25,'t1'),(26,'t1'),(36,'t1'),(37,'t1'),(39,'t1'),(17,'t1')): sheet(pg,'p0','t2','t3',t)
drop(17,'p1');sheet(38,'p0','t1','t2','t0');s(38,nozzletemp=(84,198,170,36));left(38,'nozzletemp');font(38,TITLE,'nozzletemp')
sheet(23,'p0','t2','t3','t1');s(23,t0=(82,192,176,44));left(23,'t0',1);drop(23,'t4')
sheet(73,'p0','t2','t3','t1');s(73,t0=(82,192,176,40),t1=(18,240,236,38),t4=(18,280,236,20),t5=(18,300,236,54));left(73,'t0 t4 t5',1)
sheet(69,'p0','t4','t5','t3',(0,60,272,420));s(69,p1=(78,92,116,108),t3=(18,210,236,138))
for pg in (81,83,90,91,100,106,108,145): sheet(pg,'q0','b0','b1','t0');s(pg,b0={'pco2':ONPRI})
for pg,t in ((101,'t1'),(107,'t1'),(40,'t1'),(89,'t0'),(142,'t0'),(144,'t0')): sheet(pg,'q0','t2' if pg==40 else 'b0',None,t);s(pg,**({'b0':{'pco2':ONPRI}} if pg!=40 else {}))
s(142,t1=(82,192,176,44));left(142,'t1',1)
for pg in (82,92,98,99,140): s(pg,q0=(0,262,272,218),t0=(18,336,236,64));left(pg,'t0',1)
s(98,printprocess=(18,414,236,16),t1=(18,436,200,30))
sheet(18,'q0','t2','t3','',(0,40,272,440));s(18,cp0=(56,64,160,160),t0=(16,236,240,40),t1=(16,280,240,66))
sheet(20,'q0','t2','t3','',(0,40,272,440));s(20,t1=(18,250,236,96));left(20,'t1',1)
sheet(93,'q0','b0','b1','',(0,40,272,440));s(93,t0=(18,206,236,146),b0={'pco2':ONPRI});left(93,'t0',1)
sheet(57,'q0','t4',None,'',(0,40,272,440));s(57,t3=(18,76,236,110),t5=(18,190,236,44));left(57,'t3 t5',1)
for pg in (106,108): s(pg,b0={'picc':307},b1={'picc':307})
# 24 print finished
s(24,m1=(8,344,256,64),t3=(8,344,256,64),m0=(8,414,256,56),t2=(8,414,256,56),t1=(12,206,248,30),t0=(12,238,248,36),t4=(12,276,248,54));dark(24,'t3');big(24,'t0 t1 t3')
# 22 filament resume
s(22,t1=(12,146,248,56),nozzletemp=(110,209,100,34),b0=(8,254,125,56),t5=(52,254,78,56),b1=(139,254,125,56),t6=(183,254,78,56),b2=(8,316,256,40),t7=(60,318,152,36),b3=(8,362,256,56),t2=(90,364,150,52),b4=(8,424,256,48),t3=(90,426,150,44));dark(22,'t2');left(22,'t2 t3 nozzletemp');font(22,TITLE,'nozzletemp');big(22,'t2')
# 80, 110, 143 restart, 88, 97, 141 waiting
for pg in (80,110,143): s(pg,t0=(10,214,122,40),t1=(140,214,122,40),t2=(16,268,240,140 if pg==110 else 120))
for pg in (80,143): s(pg,q0=(8,402,126,44),m0=(8,402,126,44),q1=(138,402,126,44),m1=(138,402,126,44),t3=(9,180,130,8),t4=(139,180,124,8))
s(110,b1=(8,424,256,48));s(80,nozzletemp=(56,449,80,30),bedtemp=(188,449,80,30));s(143,nozzletemp=(30,449,66,30),bedtemp=(124,449,66,30),out_bedtemp=(213,449,58,30))
s(141,t0=(20,284,232,150))
for pg in (88,97): s(pg,t0={'isbr':1});s(pg,t0=(20,284,232,110),printprocess=(20,408,232,20),t1=(20,434,200,30))
for pg in (88,97,98): s(pg,printprocess={'bco':C1,'pco':PRI,'dis':100})
# 103, 137 levelling values. The host paints over y 50-130 and everything below 250 on 137
for pg in (103,137):
    title(pg,'t10000',112);h=pg==137;y=132 if h else 90
    s(pg,level_nozzel=(50,59 if h else 50,82,34),level_bed=(181,59 if h else 50,82,34),p0=(10,y,251,43),m1=(12,y,82,44),m2=(95,y,82,44),m3=(177,y,82,44));font(pg,0,'level_nozzel level_bed')
s(137,q0=(10,180,64,66),m4=(10,180,64,66),q1=(198,180,64,66),m5=(198,180,64,66),z_offset=(76,184,120,58),b0=(8,254,125,62),t1000=(52,254,78,62),b1=(139,254,125,62),t1001=(183,254,78,62));font(137,HERO,'z_offset')
s(103,q0=(16,138,58,48),m4=(16,138,58,48),q1=(198,138,58,48),m5=(198,138,58,48),z_offset=(84,144,104,38),b0=(8,192,125,64),t1000=(52,192,78,64),b1=(139,192,125,64),t1001=(183,192,78,64));font(103,TITLE,'z_offset')
for pg in (103,137): dark(pg,'t1001');left(pg,'t1000 t1001');s(pg,t1000={'ycen':1},t1001={'ycen':1})
for pg in (68,94): title(pg,'t1' if pg==68 else 't0')
s(94,b5={'w':50})
# 85, 86, 87, 133 quick sheets opened from the printing page
for pg in (85,86):
    s(pg,q0=(0,250,272,230),t0=(20,272,232,34),n0=(40,310,110,52),t1=(154,310,60,52),h0=(18,376,236,64),);s(pg,h0={'bco':C1,'bco1':PRI,'pco':ON,'wid':10,'hig':64},n0={'xcen':2},t1={'xcen':0});font(pg,HERO,'n0 t1');big(pg,'t0')
for pg in (87,133):
    s(pg,q0=(0,250,272,230),t0=(20,272,232,34));big(pg,'t0')
    for i in range(3): r=(12+84*i,316,80,140 if pg==87 else 84);s(pg,**{f'b{i}':r,f't{i+1}':(14+84*i,402,76,46)}|({f'm{i}':r} if pg==87 else {}))
# 84 lights, 134 print mode, 136 level mode
title(84,'t10')
for r,t,l in zip(pairs(48,200,2),('t0','t1'),('led1','led2')): tile(84,r,t,None,l,146)
title(134,'t0');title(136,'t0',148)
for i in range(3): s(134,**{f'b{i}':(8,48+92*i,256,86),f't{i+1}':(72,48+92*i,146,86)});left(134,f't{i+1}')
for i in range(2): s(136,**{f'b{i}':(8,48+92*i,256,86),f't{i+1}':(30,48+92*i,188,86)});left(136,f't{i+1}')
# calibration. The host reads the button of 121 at x 25-252, y 260-309
for pg in range(112,126): title(pg,'t0')
s(112,t1=(20,48,232,80),b0=(8,136,256,130),t2=(140,176,118,50),b1=(8,272,256,130),t3=(140,312,118,50));left(112,'t1 t2 t3');big(112,'t2 t3')
for pg in (113,114,115,116,119,120,121,122,125): s(pg,t1=(14,200,244,54),b0=(16,259,240,52));s(pg,b0={'pco':ONPRI,'pco2':ONPRI})
for pg in (117,118,124): s(pg,t1=(18,254,236,112))
s(123,t1=(20,48,232,84),t2=(76,146,120,54),b1=(16,208,118,56),b2=(138,208,118,56),t3=(122,284,104,34),b0=(16,336,240,62));font(123,HERO,'t2');s(123,b0={'pco':ONPRI,'pco2':ONPRI});left(123,'t1')
title(128,'t1',148);title(129,'t1')
for i,(q,t) in enumerate((('q0','t0'),('q1','t2'),('q2','t3'))): s(128,**{q:(14,55+47*i,30,35),t:(76,50+47*i,180,45)});s(129,**{q:(11,281+46*i,58,38),t:(74,278+46*i,184,44)})
s(128,b2=(16,206,240,58));s(128,b2={'pco':ONPRI,'pco2':ONPRI});s(129,b2=(8,420,256,48),t4=(12,238,248,38),gm0=(16,291,18,18),gm1=(16,337,18,18),gm2=(16,383,18,18))
# 131 WLAN
title(131,'t10',146)
for i in range(8):
    y=78+43*i;s(131,**{f'b{i}':(8,y,256,43),f't{i}':(24,y+8,168,27),f'q{i}':(227,y+5,30,32),f'q{i+8}':(197,y+5,30,32)})
s(131,t8=(16,48,96,26),t9=(108,48,150,26),b8=(8,424,84,52),b9=(94,424,84,52),b10=(180,424,84,52),q16=(202,6,54,32))

LANG={1:'en',2:'es',3:'fr',4:'it',5:'ru',6:'de'};over=[]
W={}
def width(s,f=0):
    if f not in W:
        b=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'fonts',{0:'2.zi',3:'3.zi'}[f]),'rb').read();t=0x2c+b[0x11]
        W[f]={b[t+10*i]|b[t+10*i+1]<<8:b[t+10*i+2] for i in range(0x470)}
    return sum(W[f].get(ord(c),9) for c in s)
def wrap(s,w,f=0):
    """Break at words: the display itself breaks anywhere. A break replaces a space, so the text never grows."""
    ls=[x.strip() for x in re.split(r'\\r\\n|\\r|\\n',s)];par=[]
    for l in ls:
        if par and par[-1] and l and not re.search(r'[.!?:]$',par[-1]) and not l[0].isupper(): par[-1]+=' '+l
        else: par.append(l)
    out=[]
    for q in par:
        cur=''
        for word in q.split(' '):
            if cur and width(cur+' '+word,f)>w-4: out.append(cur);cur=word
            else: cur=(cur+' '+word).strip() if cur else word
        out.append(cur)
    return '\\r'.join(out)
FIX={(142,'t1'):'Leveling failed',(19,'t1','de'):'Optionen',(19,'t1','it'):'Opzioni',(123,'t0','ru'):'Калибровка PID',(124,'t0','ru'):'Калибровка PID',(125,'t0','ru'):'Калибровка PID',
 (145,'t0','fr'):"Échec de la mise à jour. Le retour à une version antérieure n'est pas pris en charge.",(145,'t0','it'):'Aggiornamento non riuscito. Il ritorno a una versione precedente non è supportato.',
 (93,'t0','es'):'Ajuste la distancia entre la boquilla y la cama girando la tuerca manual bajo la cama (grosor de un papel A4)',
 (93,'t0','ru'):'Отрегулируйте зазор между соплом и столом, вращая гайки под столом (толщина листа A4)',
 (93,'t0','de'):'Stellen Sie den Abstand zwischen Düse und Bett mit den Handmuttern unter dem Bett ein (Dicke eines A4-Blatts)',
 (73,'t5','ru'):'Очистить данные предыдущего выравнивания',(42,'t3','ru'):'Возобновление печати',(111,'t3','ru'):'Возобновление печати',(111,'t6','ru'):'Калибровка PID',(136,'t0','es'):'Modo de nivelación',(136,'t0','it'):'Livellamento',
 (27,'t0','es'):'Cama exterior',(27,'t2','es'):'Cama interior',(27,'t0','it'):'Piatto esterno',(27,'t2','it'):'Piatto interno',(27,'t0','ru'):'Внешний стол',(27,'t2','ru'):'Внутр. стол',(27,'t0','de'):'Außenbett',(27,'t2','de'):'Innenbett'}
def fix(pages,name,**texts):
    for p in pages:
        for g,t in texts.items(): FIX[p,name,g]=t
fix([1],'t1',es='Preparar',ru='Движение');fix([1],'t2',it='Opzioni',de='Optionen')
fix([6,8,9,95],'t0',ru='Движение')
fix([11,126],'t2',en='Light',es='Luces',fr='Lumières',it='Luci',ru='Свет',de='Licht');fix([11,126],'t4',ru='Моторы\\rвыкл.',de='Motoren\\raus')
fix([11],'t6',es='Reset de\\rfábrica',fr='Réglages\\rd\'usine',it='Reset di\\rfabbrica',ru='Сброс',de='Werks-\\rreset')
for p,n in ((11,'t1'),(32,'t5'),(33,'t5'),(111,'t7')): fix([p],n,es='Temperaturas',fr='Températures',it='Temperature',ru='Температуры',de='Temperaturen')
fix([35],'t10',fr='À propos',it='Informazioni');fix([35],'t4',ru='Марка')
fix([42,111],'t0',ru='Расширенные',de='Erweitert')
fix([42,111],'t3',es='Reanudar tras\\rapagón',fr='Reprise après\\rcoupure',it='Ripresa dopo\\rblackout',ru='Возобнов.\\rпечати',de='Nach Strom-\\rausfall')
fix([111],'t5',fr='Input shaper',ru='Input shaper',de='Input Shaper',es='Input shaper');fix([111],'t6',es='PID boquilla',fr='PID buse',de='Düsen-PID')
fix([68],'t1',fr='Nivellement',de='Nivellierhilfe');fix([94],'t0',ru='Выравнивание')
fix([73],'t0',ru='Выравнивание\\rзавершено');fix([73],'t1',fr='Continuer lance un retour à zéro.');fix([73],'t4',de='Bei Abbrechen')
fix([84],'t0',de='Frontlicht');fix([86],'t0',es='Velocidad',ru='Скорость',de='Geschwindigkeit')
fix([103,137],'t1001',es='Auto',fr='Auto',it='Auto',de='Auto')
fix(range(112,123),'t0',es='Input shaper',ru='Input shaper')
fix([123,124,125],'t0',es='PID boquilla',fr='PID de la buse',it='PID ugello',de='Düsen-PID')
fix([127],'t0',en='Adaptive speed',es='Velocidad adaptativa',fr='Vitesse adaptative',it='Velocità adattiva',ru='Адаптивная скорость')
fix([30,96,127],'t2',es='LED',fr='LED',it='LED',ru='LED',de='LED')
fix([128],'t1',en='Self-test');fix([128,129],'t2',es='PID boquilla',fr='PID de la buse',it='PID ugello',ru='PID сопла');fix([128,129],'t0',es='Input shaper')
fix([128,129],'t3',fr='Nivellement auto',ru='Автовыравнивание',de='Auto-Nivellierung')
fix([136],'t0',es='Nivelación',fr='Nivellement',it='Livellamento',ru='Уровень');fix([136],'t2',ru='Проф. режим')
fix([24],'t1',fr='Impression terminée !')
fix([21],'t2',es='Seguir',fr='Reprise',de='Weiter');fix([21],'t3',es='Parar')
fix([22],'t6',ru='Выгрузка');fix([27,28],'t4',ru='Выгрузка')
# Stock labels that are too long for their button, or wrong (fan as "admirer", filament as "lamp wire")
WORDS={'ru':{'Подтверждать':'Принять','Останавливаться':'Стоп','Вспомогательный':'Ручное','Автоматический':'Авто','Регулировать':'Настройка','Нить накала':'Филамент','Нить накала Обнаружить':'Датчик филамента','Температура':'Нагрев','Продолжить':'Далее','Продолжать':'Далее','Возвращаться':'Назад','Распечатать':'Печать','Распечатать снова':'Повторить','Поклонник':'Обдув','Бешенство':'Спорт','Нормально.':'Обычный','Тепловая платформа':'Стол','Выбрать все':'Все'},
 'de':{'Geschwindigkeit':'Tempo','Drucken Sie erneut':'Neu drucken','randalieren':'Sport','Hintergrundbeleuchtung':'Displayhelligkeit','Geschwindigkeitsanpassungsmodus':'Adaptives Tempo','Wählen Sie Alle':'Alle'},
 'es':{'Temperatura':'Temp.','Volver a imprimir':'Reimprimir','Comienzan las pruebas':'Iniciar prueba','Seleccionar todo':'Todo'},
 'fr':{'Température':'Temp.','Imprimer à nouveau':'Réimprimer','Commencer la détection':'Lancer le test','Tout sélectionner':'Tout'},
 'it':{'Temperatura':'Temp.','Stampa di nuovo':'Ristampa','luminosità dello schermo':'Luminosità','Seleziona tutto':'Tutto'}}
def reflow(k,lines):
    """Rewrites the texts of languages 1-6 on pages where the text box wraps."""
    box={};name=typ=None;a={}
    for l in lines:
        m=re.match(r'(\S.*?)\s+(\S+)\s*//\s*id (\d+)',l)
        if m: name=m[2];box[name]={'t':m[1]}
        else:
            m=re.match(r'        (x|w|h|isbr|font|sta)\s*:\s*(\d+)',l)
            if m and name and m[1] not in box[name]: box[name][m[1]]=int(m[2])
    lang=None;out=[]
    for l in lines:
        m=re.search(r'langue==(\d)',l)
        if m: lang=int(m[1])
        m=re.match(r'(\s+)(\w+)\.txt="((?:[^"\\]|\\.)*)"(.*)$',l,re.S)
        if m and lang in LANG and m[2] in box and 'w' in box[m[2]]:
            b=box[m[2]];g=LANG[lang];m3=m[3].replace('\xa0',' ');s=FIX.get((k,m[2],g),FIX.get((k,m[2]),WORDS.get(g,{}).get(m3.strip(),m3)))
            f=TITLE if (k,m[2]) in BIG else 0;lh=26 if f else 18
            if b.get('isbr')==1: s=wrap(s,b['w'],f)
            l=f'{m[1]}{m[2]}.txt="{s}"{m[4]}'
            n=s.split('\\r');mw=max(width(x,f) for x in n)
            if b.get('x',0)<272 and (mw>b['w'] or len(n)*lh>b['h']+2): over.append((k,m[2],LANG[lang],s,mw,b['w'],len(n)*lh,b['h']))
        out.append(l)
    return out
HOT='''            strlen nozzletemp.txt,sys1
            if(sys1>6)
            {
              if(nozzletemp.pco!=%d)
              {
                nozzletemp.pco=%d
              }
            }else if(nozzletemp.pco!=65535)
            {
              nozzletemp.pco=65535
            }'''%(WARN,WARN)
def hot(lines):
    """Home page: the nozzle temperature turns amber from 100 °C, when "100.0°C" is longer than 6 characters."""
    i=next(i for i,l in enumerate(lines) if l.startswith('Timer tm1 '));i=next(j for j in range(i,len(lines)) if 'tm1_count.val++' in lines[j]);e='\r' if lines[i].endswith('\r') else ''
    return lines[:i]+[l+e for l in HOT.split('\n')]+lines[i:]
def apply(src,dst):
    os.makedirs(dst,exist_ok=True);miss=[]
    for p in sorted(glob.glob(src+'/*.txt')):
        k=int(os.path.basename(p)[:3]);want=L.get(k,{});seen=set();name=None;out=[];sect=None
        for l in open(p,encoding='utf-8',newline='').read().split('\n'):
            m=re.match(r'(\S.*?)\s+(\S+)\s*//\s*id (\d+)',l)
            if m: name=m[2];sect=None
            elif re.match(r'    \S',l): sect=l.strip()
            elif sect and sect.startswith('Attr') and name in want:
                a=re.match(r'(\s+)(\w+)(\s*:\s*)(.*)',l)
                if a and a[2] in want[name]:
                    l=f"{a[1]}{a[2]}{a[3]}{want[name][a[2]]}"+('\r' if l.endswith('\r') else '');seen.add((name,a[2]))
            if sect and sect.startswith('Event'): l=re.sub(r'pco=65504',f'pco={PRI}',l);l=re.sub(r'\b(\w+)\.font=0\b',lambda m:f'{m[1]}.font={TITLE}' if (k,m[1]) in BIG else m[0],l)
            out.append(l)
        out=reflow(k,out)
        if k==1: out=hot(out)
        for n in want:
            for a in want[n]:
                if (n,a) not in seen: miss.append((k,n,a))
        open(os.path.join(dst,os.path.basename(p)),'w',encoding='utf-8',newline='').write('\n'.join(out))
    return miss
def english(c0):
    r={}
    for e,ls in c0['ev'].items():
        t='\n'.join(ls)
        for b in re.findall(r'langue==1\)\s*\{(.*?)\n\s*\}\s*else',t,re.S):
            for n,v in re.findall(r'(\w+)\.txt="([^"]*)"',b): r[n]=v
    return r
def tsv(pages,out):
    with open(out,'w',encoding='utf-8',newline='\n') as f:
        for p in sorted(glob.glob(pages+'/*.txt')):
            cs=parse(p);k=int(os.path.basename(p)[:3]);en=english(cs[0])
            for c in cs:
                a=c['a'];g=lambda n,d='':a.get(n,d)
                txt=en.get(c['n'],g('txt','""').strip('"'))
                f.write('\t'.join(str(x) for x in (k,c['id'],c['n'],c['t'],g('x','0'),g('y','0'),g('w','0'),g('h','0'),g('font'),g('sta'),g('pic','65535'),g('picc','65535'),txt.replace('\t',' '),g('pco'),g('xcen'),g('ycen'),g('val'),g('bco'),g('isbr'),g('maxval'),g('minval'),g('bco1'),g('dis')))+'\n')
if __name__=='__main__':
    print('unmatched:',apply(sys.argv[1],sys.argv[2]));[print(*x) for x in over];tsv(sys.argv[2],sys.argv[3])
