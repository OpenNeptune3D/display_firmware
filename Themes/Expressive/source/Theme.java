import java.awt.*;import java.awt.geom.*;import java.awt.image.*;import java.io.*;import java.util.*;import javax.imageio.*;

/** Draws every picture of the theme: java -cp out Theme <font dir> <component tsv> <output dir> [ids...] */
public class Theme extends M3 {
  Theme(int w,int h){super(w,h);}
  static Theme P(Color bg){Theme m=new Theme(272,480);if(bg!=null)m.rect(0,0,272,480,bg);return m;}
  static Theme page(){Theme t=P(SURF);t.back();return t;}
  static Map<Integer,java.util.List<String[]>> comps=new HashMap<>();
  static double[] R(int page,String name){for(String[] r:comps.get(page))if(r[2].equals(name))return new double[]{d(r[4]),d(r[5]),d(r[6]),d(r[7])};throw new RuntimeException(page+"."+name);}
  static double d(String s){return Double.parseDouble(s);}
  // A heater keeps its colour on every page
  static final String[] HI={"nozzle","bed","bed2"};
  static final Color[] HC={PC,TERC,SEC},HB={PRI,TER,ONPC},HO={ONPRI,TERC,SEC};

  // ===== Home: temperatures first, one big button, three shapes
  static final Color[] TC={PRI,SEC,C2,TERC},TS={ONPRI,ONPC,PRI,TER},TG={PRI,SEC,ONPRI,TERC};
  static final int[] LOBES={9,4,8,6};
  static final double[][] TR={{50,50,50,50},{41,41,16,16},{16,41,41,16},{16,16,41,41}};
  static double[] tileBox(int i){return R(1,new String[]{"q0","q1","q2","q3"}[i]);}
  static double[] tileIco(int i){return R(1,new String[]{"p2","p4","p1","p3"}[i]);}
  void tile(int i,boolean p,int frame){double[] b=tileBox(i),c=tileIco(i);morph(b[0],b[1],b[2],b[3],TR[i],TC[i],p);double cx=c[0]+24,cy=c[1]+24;cookie(cx,cy,i==0?39:27,LOBES[i],TS[i]);Color k=TG[i];double z=i==0?1:.82;
    AffineTransform o0=g.getTransform();g.translate(cx,cy);g.scale(z,z);g.translate(-cx,-cy);
    switch(i){
      case 0:{double dx=new double[]{-6,0,6}[frame%3];AffineTransform o=g.getTransform();g.translate(cx-23,cy-23);g.scale(46/24.,46/24.);
        stroke(rr(3,3,18,18,4,4,4,4),2.1,k);ln(1.8,k,6,8,18,8);Path2D q=new Path2D.Double();double n=12+dx*.45;q.moveTo(n-2,8);q.lineTo(n+2,8);q.lineTo(n+2,10.6);q.lineTo(n,12.8);q.lineTo(n-2,10.6);q.closePath();fill(q,k);
        rr(6.8,15.6,10.4,2.2,1.1,k);g.setTransform(o);break;}
      case 1:{double[][] v={{.7,.3,.55},{.45,.55,.3},{.25,.75,.65}};for(int j=0;j<3;j++){double yy=cy-12+12*j,xx=cx-15+30*v[frame%3][j];rr(cx-16,yy-1.6,32,3.2,1.6,k);circle(xx,yy,5.4,TS[i]);circle(xx,yy,4,k);}break;}
      case 2:icon("gear",cx,cy,40,k,frame*Math.PI/12);break;
      case 3:{double a=new double[]{-5,5,0}[frame%3];AffineTransform o=g.getTransform();g.rotate(Math.toRadians(a),cx,cy+4);rr(cx-18,cy+2,36,5,2.5,k);circle(cx,cy-5,4.5,k);g.setTransform(o);Path2D q=new Path2D.Double();q.moveTo(cx,cy+10);q.lineTo(cx+7,cy+17);q.lineTo(cx-7,cy+17);q.closePath();fill(q,k);stroke(q,1.5,k);break;}
    }g.setTransform(o0);}
  static Theme home(String name,int bars,boolean p,boolean pro){Theme t=P(SURF);
    t.rr4(0,0,272,212,0,0,38,38,C2);
    if(name!=null){double x=14;String[] w=name.split(" ",2);t.text(w[0],x,25,19,true,ON,0);if(w.length>1)t.text(w[1],x+textW(w[0]+" ",19,true),25,19,true,PRI,0);t.rr(15,43,24,4,2,BRAND);}
    if(bars==0){t.wifi(251,21,24,0,ON,SEC);t.ln(2.4,ERR,243,12,259,31);}else if(bars>0)t.wifi(251,21,24,bars-1,ON,LINE);
    t.rr(8,62,256,78,39,PC);t.badge("nozzle",48,101,31,9,PRI,ONPRI);
    if(!pro)t.rr(8,146,256,58,29,TERC);else{t.rr4(8,146,129,58,29,6,6,29,TERC);t.rr4(141,146,123,58,6,29,29,6,SEC);t.badge("bed2",162,175,17,4,ONPC,SEC);}t.badge("bed",30,175,17,6,TER,TERC);
    String[] ax={"X","Y","Z"},an={"x_pos","y_pos","z_pos"};for(int i=0;i<3;i++){double[] r=R(1,an[i]);double cx=r[0]-13;t.circle(cx,r[1]+r[3]/2,10.5,C2);t.text(ax[i],cx,r[1]+r[3]/2,13,true,PRI,1);}
    for(int i=0;i<4;i++)t.tile(i,p,i==0?1:i==1?0:0);
    return t;}
  static BufferedImage tileIcon(int i,int f){Theme t=P(SURF);t.tile(i,false,f);double[] c=tileIco(i);return t.im.getSubimage((int)c[0],(int)c[1],48,48);}

  // ===== Files and levelling menu
  static Theme files(boolean p){Theme t=page();for(int i=0;i<5;i++){double[] r=R(2,"q1"+i);t.btn(r[0],r[1],r[2],r[3],C2,p);}
    t.rr(62,390,148,74,37,C2);for(int i=0;i<2;i++){double[] r=R(2,"q1"+(5+i));t.iconBtn(r[0],r[1],r[2],r[3],i==0?"back":"fwd",SEC,ONPC,28,p);}return t;}

  // ===== Settings
  void pill(double[] r,String i,boolean p){btn(r[0],r[1],r[2],r[3],SEC,p);icon(i,r[0]+27,r[1]+r[3]/2,24,p?Color.WHITE:PRI);}
  void toggleTile(double[] r,String i,int lobes){rr(r[0],r[1],r[2],r[3],26,C2);boolean s=r[3]<87;badge(i,r[0]+(s?26:30),r[1]+(s?21:26),s?16:18,lobes,PC,ONPC);}
  void linkTile(double[] r,String i,int lobes,boolean p){rr(r[0],r[1],r[2],r[3],p?14:26,p?press(SEC):C2);boolean s=r[3]<87;badge(i,r[0]+(s?26:30),r[1]+(s?21:26),s?16:18,lobes,PRI,ONPRI);icon("next",r[0]+r[2]-20,r[1]+(s?21:26),20,p?Color.WHITE:ONV);}
  void row(double[] r,String i,boolean accent,boolean p){Color c=accent?PC:C2;btn(r[0],r[1],r[2],r[3],c,p);badge(i,r[0]+31,r[1]+r[3]/2,20,accent?8:0,accent?PRI:SEC,accent?ONPRI:ONPC);icon("next",r[0]+r[2]-24,r[1]+r[3]/2,22,p||accent?Color.WHITE:ONV);}
  static Theme settings(int pg,boolean p){Theme t=page();boolean m=pg==126;
    t.toggleTile(R(pg,m?"b4":"q3"),"fan",8);t.toggleTile(R(pg,m?"b6":"q5"),"spool",6);
    String[] b=m?new String[]{"b0","b1","b2","b5"}:new String[]{"q0","q6","q2","q4"},ic=m?new String[]{"globe","lan","bulb","motor"}:new String[]{"globe","restore","bulb","motor"};
    for(int i=0;i<4;i++){double[] r=R(pg,b[i]);if(i==3){t.danger(r[0],r[1],r[2],r[3],null,0,p);t.icon("motor",r[0]+27,r[1]+r[3]/2,24,ONERRC);}else t.pill(r,ic[i],p);}
    String[] l=m?new String[]{"b7","b8","b9"}:new String[]{"q1","q7","q8"},li=m?new String[]{"restore","info","tune"}:new String[]{"thermo","info","tune"};
    for(int i=0;i<3;i++)t.row(R(pg,l[i]),li[i],i==2,p);return t;}
  static Theme lang(boolean p){Theme t=page();String[] n={"简体中文","English","Español","Français","Italiano","Русский","Deutsch","日本語"},k={"中","En","Es","Fr","It","Ru","De","日"};
    for(int i=0;i<8;i++){double[] r=R(12,"q"+i);t.rr(r[0],r[1],r[2],r[3],p?r[3]/2:24,p?PC:C2);t.cookie(r[0]+32,r[1]+34,21,p?8:4,p?PRI:SEC);t.text(k[i],r[0]+32,r[1]+34,15,true,p?ONPRI:ONPC,1);t.text(n[i],r[0]+16,r[1]+75,17,true,p?Color.WHITE:ON,0);if(p)t.icon("check",r[0]+102,r[1]+34,24,Color.WHITE);}return t;}
  static Theme temps5(boolean p){Theme t=page();int[] lb={9,4,6,8};for(int i=0;i<5;i++){double[] r=R(32,"q"+i);if(i==4){t.row(r,"level",true,p);continue;}t.rr(r[0],r[1],r[2],r[3],p?16:30,p?press(SEC):C2);t.badge("spool",r[0]+36,r[1]+36,23,lb[i],i%3==0?PRI:TER,i%3==0?ONPRI:TERC);t.icon("next",r[0]+r[2]-22,r[1]+36,22,p?Color.WHITE:ONV);}return t;}

  // ===== Step selectors (strips the host swaps)
  static BufferedImage strip(int w,int h,double x,double y,double sw,double sh,String[] l,int sel,Color bg){Theme t=new Theme(w,h);t.rect(0,0,w,h,bg);t.group(x,y,sw,sh,l,sel,SEC);return t.im;}
  /** Strip that forms the top of a card, with the card's round corners. */
  static BufferedImage cap(String[] l,int sel){Theme t=new Theme(252,50);t.rect(0,0,252,50,SURF);t.rr4(-2,0,256,60,28,28,0,0,C2);t.group(3,4,246,44,l,sel,SEC);return t.im;}
  static final String[] MM={"0.1 mm","1 mm","10 mm"},FINE={"0.01","0.1","1 mm"},DEG={"1 °C","5 °C","10 °C"},NUM={"1","5","10"};

  // ===== Prepare
  static final String[] PREP={"move","thermo","extrude"};
  static Theme move(boolean p){Theme t=page();double cx=98,cy=146;t.circle(cx,cy,96,C2);
    String[] n={"X+","Y+","X−","Y−"};for(int i=0;i<4;i++){t.arc(cx,cy,73,90*i-20,40,33,p?press(SEC):SEC);double a=Math.PI/2*i,x=cx+72*Math.cos(a),y=cy-72*Math.sin(a);t.text(n[i],x,y,18,true,p?Color.WHITE:ONPC,1);}
    t.fill(cookie(cx,cy,39,8,p?.02:.06,0),p?press(PRI):PRI);t.icon("home",cx,cy-1,38,ONPRI);
    double[] a=R(8,"q3"),b=R(8,"q0");t.rr4(a[0],a[1],a[2],a[3],p?16:32,p?16:32,8,8,p?press(TERC):TERC);t.rr4(b[0],b[1],b[2],b[3],8,8,p?16:32,p?16:32,p?press(TERC):TERC);
    double zx=a[0]+a[2]/2;t.icon("less",zx,a[1]+28,34,TER);t.text("Z+",zx,a[1]+62,20,true,Color.WHITE,1);t.text("Z−",zx,b[1]+30,20,true,Color.WHITE,1);t.icon("expand",zx,b[1]+64,34,TER);
    String[] q={"q6","q7","q8"},l={"X","Y","Z"};for(int i=0;i<3;i++){double[] r=R(8,q[i]);t.btn(r[0],r[1],r[2],r[3],C2,p);double c=r[0]+r[2]/2,y=r[1]+r[3]/2;t.icon("home",c-15,y-1,26,PRI);t.text(l[i],c+15,y,20,true,ON,1);}
    double[] r=R(8,"q9");t.danger(r[0],r[1],r[2],r[3],null,0,p);t.icon("motor",118,r[1]+r[3]/2,28,ONERRC);t.icon("power",154,r[1]+r[3]/2,26,ONERRC);
    t.nav(PREP,0,p);return t;}
  static final String[] MAT={"PLA","ABS","PETG","TPU"};
  void presets(int pg,String pre,boolean p){int[] lb={9,4,6,8};for(int i=0;i<4;i++){double[] r=R(pg,pre+i);btn(r[0],r[1],r[2],r[3],SEC,p);double cx=r[0]+r[2]/2;badge("spool",cx,r[1]+33,22,lb[i],p?ONPC:PRI,ONPRI);text(MAT[i],cx,r[1]+r[3]-29,16.5,true,p?Color.WHITE:ONPC,1);}}
  void target(double x,double y,double w,double h){rr(x,y,w,h,h/2,SURF);}
  static Theme preheat(boolean pro,boolean p,boolean nav){Theme t=page();
    if(pro)for(int i=0;i<3;i++){double y=48+85*i;t.rr(8,y,256,80,30,i==2?C2:HC[i]);t.badge(HI[i],35,y+40,21,i==0?9:i==1?6:4,i==2?SEC:HB[i],i==2?ONPC:HO[i]);t.icon("fwd",70,y+55,14,ONV);t.target(146,y+17,64,48);t.danger(212+4,y+18,42,46,"power",24,p);}
    else for(int i=0;i<2;i++){double y=48+126*i;t.rr(8,y,256,120,34,HC[i]);t.badge(HI[i],43,y+34,25,i==0?9:6,HB[i],HO[i]);t.target(18,y+66,158,44);t.icon("thermo",36,y+88,22,HB[i]);t.text("°C",154,y+88,16,false,ONV,1);t.danger(182,y+66,68,44,"power",26,p);}
    t.presets(pro?6:95,"q",p);t.nav(PREP,1,nav);return t;}
  static Theme extrude(boolean p){Theme t=page();for(int i=0;i<2;i++)t.temp(HI[i],8+131*i,50,125,44,HC[i],HB[i],HO[i]);
    String[] ic={"ruler","speed"},u={"mm","mm/min"},q={"q0","q1"};for(int i=0;i<2;i++){double x=8+131*i;t.rr(x,100,125,106,26,C2);t.icon(ic[i],x+26,122,25,PRI);t.text(u[i],x+112,122,14,false,ONV,2);double[] r=R(9,q[i]);t.rr(r[0],r[1],r[2],r[3],18,p?SEC:SURF);}
    t.wide(R(9,"q5"),"load",PRI,ONPRI,ONPRI,PRI,9,p);t.wide(R(9,"q6"),"unload",SEC,ONPC,PC,ONPC,4,p);t.nav(PREP,2,p);return t;}
  /** Wide pill: large badge left, device text right. */
  void wide(double[] r,String i,Color c,Color on,Color b,Color bi,int lobes,boolean p){double h=r[3];rr(r[0],r[1],r[2],h,p?18:h/2,p?press(c):c);badge(i,r[0]+h/2+4,r[1]+h/2,h/2-12,lobes,b,bi);}
  /** Tall button: icon above the device text. */
  void bigBtn(double[] r,String i,Color c,Color on,boolean p){rr(r[0],r[1],r[2],r[3],p?16:34,p?press(c):c);icon(i,r[0]+r[2]/2,r[1]+30,34,p&&c!=PRI?Color.WHITE:on);}
  void sideBtn(double[] r,String i,Color c,Color on,boolean p){btn(r[0],r[1],r[2],r[3],c,p);icon(i,r[0]+27,r[1]+r[3]/2,27,p&&c!=PRI?Color.WHITE:on);}
  void temps2(double y){for(int i=0;i<2;i++)temp(HI[i],8+131*i,y,125,44,HC[i],HB[i],HO[i]);}
  static Theme homing(){Theme t=P(SURF);t.temps2(382);return t;}
  void printerArt(double cx,double cy,double s,double nx,double ny,Color a,Color b){printerArt(cx,cy,s,nx,ny,a,b,PRI);}
  void printerArt(double cx,double cy,double s,double nx,double ny,Color a,Color b,Color line){AffineTransform o=g.getTransform();g.translate(cx,cy);g.scale(s,s);
    rr(-52,38,104,10,5,a);rr(-44,-50,8,90,4,a);rr(36,-50,8,90,4,a);rr(-44,-54,88,8,4,a);double y=-36+ny*48;rr(-40,y,80,6,3,b);double x=-26+nx*52;rr(x-10,y-7,20,20,6,b);Path2D q=new Path2D.Double();q.moveTo(x-4,y+13);q.lineTo(x+4,y+13);q.lineTo(x,y+19);q.closePath();fill(q,b);stroke(q,1.5,b);rr(-30,30,60,5,2.5,line);g.setTransform(o);}
  static BufferedImage homingFrame(int f){Theme t=new Theme(272,250);t.rect(0,0,272,250,SURF);double[] nx={.8,.55,.3,.05,.05,.05,.05,.05,.3},ny={.1,.1,.1,.1,.35,.6,.85,.95,.5};
    t.fill(cookie(136,125,122,12,.045,f*Math.PI/54),C2);t.printerArt(136,128,1.36,nx[f],ny[f],LINE,ONPC);return t.im;}
  static Theme heating(){Theme t=P(SURF);t.fill(cookie(136,172,122,12,.045,0),TERC);t.icon("bed",136,162,140,TER);t.temps2(382);return t;}

  // ===== Printing: the model and its progress, readings beside it, a media-player row below
  static Theme printing(boolean p,int beat,boolean emergency){Theme t=P(SURF);
    double[] r=R(19,"b0");double k=12.5,x=r[0]+.5,y=r[1]+.5,w=42;Path2D o=new Path2D.Double();double[][] v={{k,0},{w-k,0},{w,k},{w,w-k},{w-k,w},{k,w},{0,w-k},{0,k}};for(int i=0;i<8;i++)if(i==0)o.moveTo(x+v[i][0],y+v[i][1]);else o.lineTo(x+v[i][0],y+v[i][1]);o.closePath();t.fill(o,p||emergency?press(ERRC):ERRC);t.icon("excl",x+w/2,y+w/2,27,Color.WHITE);
    t.rr(4,44,264,298,32,C2);t.fill(cookie(92,132,66,12,.045,0),SURF);t.model(92,132,34);
    for(int i=0;i<3;i++){double yy=52+55*i;t.rr(176,yy,87,51,i==0?25.5:i==1?25.5:25.5,i==2?C1:HC[i]);if(i==0)t.icon("nozzle",189,yy+25,18,PRI);else if(i==1)t.icon("bed",189,yy+25-beat*.8,18,beat==0?TER:beat==1?WARN:PRI);else t.text("Z",189,yy+25,18,true,PRI,1);}
    t.icon("clock",147,302,16,ONV);t.hourglass(147,278,PRI);
    String[] ic={"speed","fan","flow"};for(int i=0;i<3;i++){double[] c=R(19,new String[]{"m1","m2","m0"}[i]);t.rr(c[0],c[1],c[2],c[3],c[3]/2,SEC);t.icon(ic[i],c[0]+20,c[1]+c[3]/2,23,ONPC,i==1?beat*2*Math.PI/9:0);}
    double[] a=R(19,"q3");t.morph(a[0],a[1],a[2],a[3],new double[]{26,26,26,26},SEC,p);a=R(19,"q0");t.btn(a[0],a[1],a[2],a[3],SEC,p);t.icon("tune",a[0]+a[2]/2,a[1]+a[3]/2,28,p?Color.WHITE:ONPC);
    a=R(19,"q1");t.morph(a[0],a[1],a[2],a[3],new double[]{38,38,38,38},PRI,p);a=R(19,"q2");t.danger(a[0],a[1],a[2],a[3],"stop",38,p);
    return t;}
  void hourglass(double cx,double cy,Color c){Path2D q=new Path2D.Double();q.moveTo(cx-5,cy-7);q.lineTo(cx+5,cy-7);q.lineTo(cx-5,cy+7);q.lineTo(cx+5,cy+7);q.closePath();fill(q,c);stroke(q,2,c);}
  static BufferedImage wave(int w,int h,boolean on){Theme t=new Theme(w,h);t.rect(0,0,w,h,C2);double m=h/2.;if(on){Path2D q=new Path2D.Double();for(double x=3;x<=w-3;x+=.5){double y=m+Math.sin((x-3)/w*Math.round(w/22.)*2*Math.PI)*(h*.24);if(x==3)q.moveTo(x,y);else q.lineTo(x,y);}t.stroke(q,h*.3,PRI);}else t.rr(1,m-h*.15,w-2,h*.3,h,SEC);return t.im;}

  // ===== Adjust while printing
  static final String[] ADJ={"spool","speed","tune"};
  void stepper(int pg,String minus,String plus,boolean p,String a,String b){double[] r=R(pg,minus);iconBtn(r[0],r[1],r[2],r[3],a,SEC,ONPC,32,p);r=R(pg,plus);iconBtn(r[0],r[1],r[2],r[3],b,SEC,ONPC,32,p);}
  static Theme filament(boolean p){Theme t=page();if(p){t.rect(0,44,272,60,SURF);t.group(8,48,256,52,new String[]{null,null},1,PC);t.seg(8,48,126.5,52,null,true,false,true,SEC,PC);}
    t.rr(8,108,256,164,28,C2);double[] r=R(28,"targettemp");t.text("°C",r[0]+r[2]+18,r[1]+r[3]/2+6,18,false,ONV,1);t.stepper(28,"q0","q1",p,"remove","add");r=R(28,"q2");t.danger(r[0],r[1],r[2],r[3],"power",24,p);
    t.temps2(279);t.bigBtn(R(28,"q3"),"load",PRI,ONPRI,p);t.bigBtn(R(28,"q4"),"unload",SEC,ONPC,p);t.nav(ADJ,0,p);return t;}
  static BufferedImage tabs2(int sel){Theme t=new Theme(272,60);t.rect(0,0,272,60,SURF);for(int i=0;i<2;i++)t.seg(8+i*129.5,4,126.5,52,null,i==0,i==1,i==sel,SEC,i==0?PC:TERC);return t.im;}
  static Theme filamentPro(boolean p){Theme t=page();for(int i=0;i<3;i++){double[] r=R(27,"b"+i);t.seg(r[0],r[1],r[2],r[3],null,i==0,i==2,p,SEC,PC);t.icon(HI[i],r[0]+r[2]/2,r[1]+r[3]/2,27,p?Color.WHITE:ONPC);}
    t.rr(8,132,256,156,28,C2);double[] r=R(27,"targettemp");t.text("°C",r[0]+r[2]+18,r[1]+r[3]/2+6,18,false,ONV,1);t.stepper(27,"q0","q1",p,"remove","add");r=R(27,"q2");t.danger(r[0],r[1],r[2],r[3],"power",24,p);
    for(int i=0;i<3;i++)t.rr(8+87*i,293,82,53,22,HC[i]);t.sideBtn(R(27,"q3"),"load",PRI,ONPRI,p);t.sideBtn(R(27,"q4"),"unload",SEC,ONPC,p);t.nav(ADJ,0,p);return t;}
  static Theme speed(boolean p,int mode){Theme t=page();for(int i=0;i<3;i++){double[] r=R(135,"b"+i);t.seg(r[0],r[1],r[2],r[3],null,i==0,i==2,p,SEC,PC);}
    t.rr(8,103,256,179,30,C2);double[] r=R(135,"targetspeed");t.text("%",r[0]+r[2]+20,r[1]+r[3]/2+5,24,true,ONV,1);
    for(int i=0;i<3;i++){r=R(135,"b"+(3+i));t.seg(r[0],r[1],r[2]-1,r[3],NUM[i]+" %",i==0,i==2,p,SEC,PRI);}
    t.stepper(135,"b6","b7",p,"remove","add");r=R(135,"b8");t.iconBtn(r[0],r[1],r[2],r[3],"refresh",OKC,OK,30,p);
    for(int i=0;i<3&&mode>0;i++){r=R(135,"b"+(9+i));t.rr(r[0],r[1],r[2],r[3],p?16:30,p?press(SEC):C2);t.badge((mode==1?"wind":"g")+(i+1),r[0]+r[2]/2,r[1]+39,27,new int[]{0,4,8}[i],p?ONPC:PRI,ONPRI);}
    t.nav(ADJ,1,p);return t;}
  /** kind 0: page 30, 1: page 96, 2: page 127 */
  static Theme adjust(boolean p,int kind,int active){Theme t=page();t.rr4(8,46,256,182,30,30,10,10,C2);
    for(int i=0;i<3;i++){double[] r=R(127,"b"+(2+i));t.seg(r[0],r[1],r[2]-1,r[3]-2,FINE[i],i==0,i==2,p,SEC,PRI);}
    t.text("mm",222,99,18,false,ONV,1);t.stepper(127,"b1","b0",p,"aup","adown");
    double y=kind==0?298:238,h=kind==2?85:112;double[][] b={{8,y,125,h},{139,y,125,h},{8,y+91,125,h},{139,y+91,125,h}};
    if(kind==0){t.rr(8,234,256,60,30,TERC);t.badge("bed2",38,264,21,6,TER,TERC);t.target(66,240,112,48);t.text("°C",192,264,16,false,ONV,1);t.danger(208,241,46,46,"power",25,p);}
    t.toggleTile(b[0],"spool",6);if(kind==2){t.toggleTile(b[1],"speed",8);t.linkTile(b[2],"bulb",9,p);t.rr(139,y+91,125,h,26,C2);t.badge("lan",165,y+112,16,4,SEC,ONPC);}else t.linkTile(b[1],"bulb",9,p);
    t.nav(ADJ,active,p);return t;}

  // ===== Dialogs: bottom sheets, transparent above
  static final double[] YES={16,356,240,54},NO={16,416,240,48},ONE={16,400,240,58};
  void sheet(double y){rr4(0,y,272,480-y,36,36,0,0,C3);rr(118,y+9,36,4,2,LINE);}
  void two(boolean danger){if(danger)rr(YES[0],YES[1],YES[2],YES[3],3,ERR);else rr(YES[0],YES[1],YES[2],YES[3],27,PRI);rr(NO[0],NO[1],NO[2],NO[3],24,C2);}
  void one(){rr(ONE[0],ONE[1],ONE[2],ONE[3],29,PRI);}
  /** buttons: 0 none, 1 one, 2 two, 3 two with a sharp red first */
  static Theme dialog(double y,String i,int lobes,Color c,Color on,int buttons){Theme t=P(null);t.sheet(y);if(i!=null)t.badge(i,48,y+47,28,lobes,c,on);if(buttons==1)t.one();else if(buttons>1)t.two(buttons==3);return t;}
  static BufferedImage below(Theme t,int y){BufferedImage o=new BufferedImage(272,480-y,2);o.createGraphics().drawImage(t.im,0,-y,null);return o;}
  static Theme modes(boolean p,String pre){Theme t=dialog(250,null,0,null,null,0);for(int i=0;i<3;i++){double x=12+84*i;boolean part=p&&pre.equals("g");t.rr(x,316,80,140,p&&!part?40:26,p&&!part?PC:C2);if(part)t.rr(x+4,320,72,76,30,PC);t.badge(pre+(i+1),x+40,358,29,new int[]{0,4,8}[i],PRI,ONPRI);}return t;}
  void filamentArt(double cx,double cy){AffineTransform o=g.getTransform();g.translate(cx,cy);circle(-34,-6,30,ONPC);circle(-34,-6,23,PC);circle(-34,-6,17,ONPC);circle(-34,-6,7,C3);Path2D q=new Path2D.Double();q.moveTo(-34,-34);q.curveTo(4,-44,40,-34,40,-8);stroke(q,4,TER);
    rr(22,-8,36,26,8,ONPC);Path2D n=new Path2D.Double();n.moveTo(30,18);n.lineTo(50,18);n.lineTo(43,30);n.lineTo(37,30);n.closePath();fill(n,PRI);ln(3,TER,40,33,40,40);g.setTransform(o);}
  static BufferedImage knob(int f,Color bg){Theme t=new Theme(116,108);if(bg!=null)t.rect(0,0,116,108,bg);t.knobArt(58,54,f);return t.im;}
  void knobArt(double cx,double cy,int f){AffineTransform o=g.getTransform();g.translate(cx,cy);rr(-46,-14,92,9,4.5,ONPC);Path2D n=new Path2D.Double();n.moveTo(-10,-48);n.lineTo(10,-48);n.lineTo(10,-34);n.lineTo(3,-24);n.lineTo(-3,-24);n.lineTo(-10,-34);n.closePath();fill(n,PRI);stroke(n,2,PRI);
    rr(-3,-5,6,16,3,LINE);fill(cookie(0,24,20,10,.07,f*Math.PI/10),SEC);circle(0,24,7,PRI);arc(0,24,28,f==0?200:220,70,3,TER);arc(0,24,28,f==0?-90:-70,70,3,TER);g.setTransform(o);}
  void nozzleGap(double cx,double y,int k){Color c=k==2?OK:ERR;double up=k==0?4:k==1?-13:-3;Path2D n=new Path2D.Double();n.moveTo(cx-18,y-44+up);n.lineTo(cx+18,y-44+up);n.lineTo(cx+18,y-22+up);n.lineTo(cx+5,y-6+up);n.lineTo(cx-5,y-6+up);n.lineTo(cx-18,y-22+up);n.closePath();fill(n,ONPC);stroke(n,3,ONPC);
    if(k==0)rr(cx-20,y-3,40,4,2,PRI);else if(k==1){Path2D q=new Path2D.Double();q.moveTo(cx-20,y-2);q.curveTo(cx-10,y-14,cx-6,y+4,cx+2,y-6);q.curveTo(cx+8,y-12,cx+14,y,cx+20,y-4);stroke(q,3.5,PRI);}else rr(cx-14,y-7,28,7,3.5,PRI);circle(cx,y-62,10,k==2?OKC:ERRC);icon(k==2?"check":"close",cx,y-62,15,c);}

  // ===== Levelling
  static Theme meshPage(boolean fine,boolean p){int pg=fine?103:137;Theme t=P(C2);String[] top={"back","swap","save"};double[] tx={26,198,246};for(int i=0;i<3;i++){t.circle(tx[i],22,18,C1);t.icon(top[i],tx[i],22,21,ON);}
    double y=fine?48:54,h=fine?38:44;for(int i=0;i<2;i++)t.temp(HI[i],8+131*i,y,125,h,HC[i],HB[i],HO[i]);
    double[] a=R(pg,"q0"),b=R(pg,"q1"),z=R(pg,"z_offset");t.iconBtn(a[0],a[1],a[2],a[3],"aup",SEC,ONPC,32,p);t.iconBtn(b[0],b[1],b[2],b[3],"adown",SEC,ONPC,32,p);if(fine)t.rr(80,a[1],112,a[3],20,C1);
    String[] ic={"knob","probe"};for(int i=0;i<2;i++)t.sideBtn(R(pg,"b"+i),ic[i],i==0?SEC:PRI,i==0?ONPC:ONPRI,p);
    double gy=fine?266:322;t.rr(4,gy,264,fine?212:152,18,C1);for(String[] r:comps.get(pg))if(r[3].equals("Text")&&r[8].equals("2")){double x=d(r[4]),yy=d(r[5]);boolean alt=((int)((x+10)/40))%2==1;t.rr(x,yy-.5,d(r[6]),d(r[7]),6,alt?SEC:C2);}
    return t;}
  static Theme cells(int pg,boolean done,int n,boolean fine){Theme t=P(C2);for(int i=0;i<n;i++){double[] r=R(pg,"q"+i);double m=fine?1:2;double cx=r[0]+r[2]/2,cy=r[1]+r[3]/2;
      if(done){if(fine)t.circle(cx,cy,9.6,PRI);else t.cookie(cx,cy,19,8,PRI);}else t.rr(r[0]+m,r[1]+m,r[2]-2*m,r[3]-2*m,fine?6:12,C1);t.text(""+(i+1),cx,cy,fine?(i>98?8.6:10):16,true,done?ONPRI:LINE,1);}
    for(int i=0;i<2;i++)t.temp(HI[i],62,371+37*i,148,34,HC[i],HB[i],HO[i]);return t;}
  static Theme screws(boolean seven,boolean p){Theme t=P(C2);t.circle(26,22,18,p?press(SEC):C1);t.icon("back",26,22,22,ON);String[] b=seven?new String[]{"q1","q2","q3","q4","q5","q6","q7"}:new String[]{"b0","b1","b2","b3","b4"};
    t.rr(8,seven?118:114,256,seven?250:252,36,C1);for(int i=0;i<b.length;i++){double[] r=R(seven?68:94,b[i]);double cx=r[0]+r[2]/2,cy=r[1]+r[3]/2;boolean home=i==b.length-1;t.fill(cookie(cx,cy,34,home?8:10,p?.0:home?.075:.05,-Math.PI/2),home?(p?press(PRI):PRI):p?press(SEC):SEC);
      if(home)t.icon("home",cx,cy-1,34,ONPRI);else t.text(""+(i+1),cx,cy,26,true,p?Color.WHITE:ONPC,1);}return t;}

  // ===== Advanced
  static Theme advanced(int pg,boolean autoDim,boolean p){Theme t=page();t.rr(8,48,256,88,28,C2);t.badge("sun",32,70,14,autoDim?8:0,autoDim?PRI:SEC,autoDim?ONPRI:ONPC);
    double[] a={8,142,125,82},b={139,142,125,82};t.toggleTile(a,"bell",4);t.toggleTile(b,"restore",9);
    if(pg==42){t.linkTile(R(42,"b0"),"printer",8,p);t.linkTile(R(42,"b1"),"level",6,p);}
    else{String[] ic={"wave","nozzle","thermo","printer"};int[] lb={4,9,6,8};for(int i=0;i<4;i++)t.linkTile(R(111,"b"+i),ic[i],lb[i],p);t.row(R(111,"b4"),"level",true,p);}return t;}
  static Theme tempEdit(boolean p){Theme t=page();t.rr4(8,48,256,54,28,28,10,10,C2);
    for(int i=0;i<2;i++){double y=106+164*i;t.rr(8,y,256,158,34,HC[i]);t.badge(HI[i],38,y+40,23,i==0?9:6,HB[i],HO[i]);double[] r=R(33,i==0?"q4":"q5");t.rr(r[0]+4,r[1],r[2]-4,r[3],30,p?press(HC[i]):HC[i]);t.text("°C",232,y+44,18,false,ON,1);
      for(int j=0;j<2;j++){r=R(33,"q"+(2*i+j));t.btn(r[0],r[1],r[2],r[3],HB[i],p);t.icon(j==0?"remove":"add",r[0]+r[2]/2,r[1]+r[3]/2,36,HO[i]);}}return t;}
  static Theme stepper1(boolean p){Theme t=page();t.rr(8,50,256,212,34,C2);t.stepper(54,"q0","q1",p,"remove","add");return t;}
  static Theme stepper4(boolean p){Theme t=page();for(int i=0;i<4;i++){double cy=156+68*i;t.rr(4,cy-31,264,62,31,C2);double[] a=R(55,"q"+(2*i)),b=R(55,"q"+(2*i+1));t.iconBtn(a[0],a[1],a[2],a[3],"remove",SEC,ONPC,24,p);t.iconBtn(b[0],b[1],b[2],b[3],"add",SEC,ONPC,24,p);}return t;}
  static Theme info(){Theme t=page();t.rr(8,48,256,74,30,PC);for(int i=0;i<6;i++)t.rr(8+131*(i%2),128+88*(i/2),125,82,24,C2);t.rr4(0,394,272,86,30,30,0,0,C2);t.rr(48,408,176,42,21,PRI);return t;}
  static Theme choose(int pg,String[] ic,boolean p){Theme t=page();if(ic[0]==null)t.action("save",238,true);int n=ic.length;for(int i=0;i<n;i++){double[] r=R(pg,"b"+i);double cy=r[1]+r[3]/2;t.rr(r[0],r[1],r[2],r[3],p?r[3]/2:26,p?PC:C2);
      if(ic[i]!=null)t.badge(ic[i],42,cy,25,new int[]{0,4,8}[i],p?PRI:SEC,p?ONPRI:ONPC);if(p){t.circle(232,cy,14,ONPC);t.icon("check",232,cy,21,PC);}else t.ring(218,cy-14,28,28,14,2.5,LINE);}return t;}
  static Theme lights(){Theme t=page();for(int i=0;i<2;i++){double x=8+131*i;t.rr(x,48,125,200,36,C2);t.badge("bulb",x+62.5,143,42,i==0?9:6,i==0?PRI:WARN,ONPRI);}return t;}
  static Theme restart(int kind,boolean p){Theme t=P(SURF);t.action("logout",245,false);t.fill(cookie(136,98,76,12,.045,0),C2);t.printerArt(136,102,.86,.5,.35,LINE,ONPC);
    t.text("Klippy",70,194,15,true,ONV,1);t.text("Printer",202,194,15,true,ONV,1);t.rr(8,212,126,44,22,C2);t.rr(138,212,126,44,22,C2);t.rr(8,262,256,kind==0?152:132,28,C2);
    if(kind==0)t.btn(8,424,256,48,PC,p);else{String[][] l={{"Restart","firmware"},{"Restart","Klipper"}};for(int i=0;i<2;i++){double x=8+130*i;t.btn(x,402,126,44,PC,p);t.text(l[i][0],x+63,416,13.5,true,Color.WHITE,1);t.text(l[i][1],x+63,432,13.5,true,Color.WHITE,1);}
      if(kind==1){t.icon("nozzle",40,464,20,PRI);t.icon("bed",172,464,20,TER);}else{t.icon("nozzle",18,464,18,PRI);t.icon("bed",112,464,18,TER);t.icon("bed2",201,464,18,ONPC);}}
    return t;}
  static Theme resume(boolean p){Theme t=P(SURF);t.cookie(136,76,68,12,C2);t.filamentArt(136,80);t.temp("nozzle",66,204,148,44,PC,PRI,ONPRI);t.sideBtn(R(22,"b0"),"load",SEC,ONPC,p);t.sideBtn(R(22,"b1"),"unload",SEC,ONPC,p);double[] r=R(22,"b2");t.btn(r[0],r[1],r[2],r[3],C2,p);
    r=R(22,"b3");t.btn(r[0],r[1],r[2],r[3],PRI,p);t.icon("play",62,r[1]+r[3]/2,32,ONPRI);r=R(22,"b4");t.danger(r[0],r[1],r[2],r[3],null,0,p);t.icon("stop",62,r[1]+r[3]/2,28,ONERRC);return t;}
  static Theme finished(){Theme t=P(SURF);t.cookie(136,108,88,9,OKC);t.icon("check",136,108,104,OK);double[][] k={{28,60,8,4},{36,168,5,0},{246,48,7,6},{242,160,9,4},{60,26,5,0},{208,22,5,5}};Color[] q={PRI,TER,WARN,PRI,WARN,TER};for(int i=0;i<k.length;i++)if(k[i][3]==0)t.circle(k[i][0],k[i][1],k[i][2],q[i]);else t.cookie(k[i][0],k[i][1],k[i][2]+2,(int)k[i][3],q[i]);t.rr(8,344,256,64,32,PRI);t.rr(8,414,256,56,28,SEC);return t;}

  // ===== Calibration
  static Theme shaper(boolean p){Theme t=page();for(int i=0;i<2;i++){double[] r=R(112,"b"+i);t.rr(r[0],r[1],r[2],r[3],p?20:i==0?65:40,p?press(SEC):C2);t.badge(i==0?"xr":"yr",r[0]+66,r[1]+r[3]/2,46,i==0?9:4,i==0?PRI:TER,i==0?ONPRI:TERC);}return t;}
  static Theme result(boolean ok,boolean p){Theme t=page();t.cookie(136,122,72,ok?9:8,ok?OKC:ERRC);t.icon(ok?"check":"close",136,122,84,ok?OK:ONERRC);t.btn(16,259,240,52,PRI,p);return t;}
  static Theme testingPage(){Theme t=page();t.fill(cookie(141,146,86,12,.045,0),C2);t.circle(141,194,30,C2);t.badge("block",141,122,30,8,ERRC,ONERRC);t.rr(8,246,256,128,30,C2);return t;}
  static Theme pid(boolean p){Theme t=page();t.rr(8,138,256,190,34,PC);t.badge("nozzle",44,173,24,9,PRI,ONPRI);t.text("°C",222,178,18,false,ON,1);String[] q={"b1","b2"};for(int i=0;i<2;i++){double[] r=R(123,q[i]);t.btn(r[0],r[1],r[2],r[3],PRI,p);t.icon(i==0?"remove":"add",r[0]+r[2]/2,r[1]+r[3]/2,36,ONPRI);}
    t.icon("nozzle",104,301,24,PRI);double[] r=R(123,"b0");t.btn(r[0],r[1],r[2],r[3],PRI,p);return t;}
  static final String[] TEST={"wave","nozzle","level"};
  static Theme tests(boolean p){Theme t=page();for(int i=0;i<3;i++){double y=50+47*i,cy=y+22.5;t.rr(8,y,256,44,22,C2);if(p){t.rr(18,cy-11,22,22,7,PRI);t.icon("check",29,cy,17,ONPRI);}else t.ring(18,cy-11,22,22,7,2,LINE);t.icon(TEST[i],56,cy,20,PRI);}double[] r=R(128,"b2");t.btn(r[0],r[1],r[2],r[3],PRI,p);return t;}
  /** state 0 waiting, 1 running, 2 done, 3 failed */
  static Theme testing(int s,boolean p){Theme t=page();t.fill(cookie(136,142,94,12,.045,0),C2);t.printerArt(136,144,1.05,.5,.4,LINE,ONPC);t.badge("block",216,76,22,8,ERRC,ONERRC);
    for(int i=0;i<3;i++){double y=278+46*i,cy=y+22;t.rr(8,y,256,43,21.5,C2);Color k=s==0?LINE:PRI;if(s>=2){t.circle(25,cy,10,s==2?OK:ERR);t.icon(s==2?"check":"close",25,cy,15,s==2?OKC:ERRC);}else if(s==0)t.ring(15,cy-10,20,20,10,2,LINE);t.icon(TEST[i],54,cy,20,k);}
    t.btn(8,420,256,48,PC,p);return t;}

  // ===== WLAN
  static Theme wlan(boolean on){Theme t=page();t.g.drawImage(toggle(on,SURF),205,8,null);t.rr(8,46,256,29,14.5,C1);
    for(int i=0;i<8;i++){double[] r=R(131,"b"+i);t.rr(r[0],r[1]+1.5,r[2],r[3]-3,on?14:20,on?SEC:C2);}String[] ic={"refresh","prev","next"};for(int i=0;i<3;i++){double[] r=R(131,"b"+(8+i));t.iconBtn(r[0],r[1],r[2],r[3],ic[i],i==0?PC:SEC,ONPC,30,on);}return t;}
  /** left: 0 none, 1 lock, 2 check, 3 connecting, 4 failed; bars 0 = no signal icon */
  static Theme wifiMarks(int left,int bars){Theme t=P(null);for(int i=0;i<8;i++){double[] a=R(131,"q"+(8+i)),b=R(131,"q"+i);double x=a[0]+15,y=a[1]+16;Color c=left==2?PRI:ON;
      if(left==1)t.icon("lock",x,y,16,ONV);if(left==2)t.icon("check",x,y,20,PRI);if(left==3){t.arc(x,y,7,40,280,2.6,PRI);}if(left==4)t.icon("close",x,y,20,ERR);if(bars>0)t.wifi(b[0]+15,b[1]+16,20,bars-1,c,LINE);}return t;}

  // ===== Keyboards
  static Theme keypad(boolean p,int off){Theme t=P(off==0?SURF:null);t.g.translate(0,-off);if(off==0)t.rr4(0,0,272,60,0,0,0,0,C2);t.rr4(0,222,272,300,32,32,0,0,C1);t.rr(118,229,36,4,2,LINE);t.circle(247,239,14,C2);t.icon("expand",247,239,20,ON);t.rr(8,258,256,38,19,C2);
    for(int i=0;i<10;i++){double[] r=R(41,"b"+i);t.rr(r[0]+1.5,r[1]+1.5,r[2]-3,r[3]-3,p?10:20,p?press(SEC):C2);}
    String[] k={"b200","b251"},ic={"bksp","ret"};for(int i=0;i<2;i++){double[] r=R(41,k[i]);t.rr(r[0]+1.5,r[1]+1.5,r[2]-3,r[3]-3,p?10:20,p?press(SEC):SEC);t.icon(ic[i],r[0]+r[2]/2-1,r[1]+r[3]/2,23,ONPC);}
    double[] r=R(41,"b210");t.rr(r[0]+1.5,r[1]+1.5,r[2]-3,r[3]-3,p?14:30,p?press(PRI):PRI);t.text("OK",r[0]+r[2]/2,r[1]+r[3]/2,21,true,ONPRI,1);return t;}
  static Theme keyboard(boolean p){Theme t=P(SURF);t.rr4(0,211,272,269,24,24,0,0,C1);t.circle(247,229,14,C2);t.icon("expand",247,229,20,ON);t.rr(6,246,260,32,16,C2);
    for(String[] r:comps.get(132))if(r[3].equals("Button")){double x=d(r[4]),y=d(r[5]),w=d(r[6]),h=d(r[7]);String n=r[2];boolean ok=n.equals("b210"),fn=n.equals("b200")||n.equals("b220")||n.equals("b240");Color c=ok?PRI:fn?SEC:C2;t.rr(x+1,y+2,w-2,h-4,ok?(p?10:18):p?5:n.equals("b242")?18:9,p?press(ok?PRI:SEC):c);
      if(n.equals("b200"))t.icon("bksp",x+w/2-1,y+h/2,21,ONPC);if(n.equals("b220"))t.icon("shift",x+w/2,y+h/2,20,p?Color.WHITE:ONPC);}return t;}

  static BufferedImage toggle(boolean on,Color bg){Theme t=new Theme(48,28);if(bg!=null)t.rect(0,0,48,28,bg);if(on){t.rr(0,0,48,28,14,PRI);t.circle(34,14,11,ONPRI);t.icon("check",34,14,16,PRI);}else{t.rr(0,0,48,28,14,C1);t.ring(0,0,48,28,14,2,LINE);t.circle(14.5,14,7.5,LINE);}return t.im;}
  static BufferedImage small(int w,int h,String i,double s,Color c,Color bg){Theme t=new Theme(w,h);if(bg!=null)t.rect(0,0,w,h,bg);if(i!=null)t.icon(i,w/2.,h/2.,s,c);return t.im;}

  // ===== Boot: the shape springs open, then the printer in it lays down lines while the shape breathes
  static double ease(double t){t=Math.max(0,Math.min(1,t));return 1-Math.pow(1-t,3);}
  static double spring(double t){t=Math.max(0,Math.min(1,t));return t==1?1:1-Math.exp(-6*t)*Math.cos(7*t);}
  static BufferedImage boot(int f){Theme t=new Theme(272,200);t.rect(0,0,272,200,SURF);double cx=136,cy=100;boolean in=f<45;double a=in?0:(f-45)/35.*2*Math.PI,s=in?spring(f/26.):1;
    t.fill(in?cookie(cx,cy,88*s,12,.045,(1-ease(f/34.))*-1.2):cookie(cx,cy,88+1.6*Math.sin(a),12,.045+.012*Math.sin(a),(f-45)/35.*Math.PI/6),C2);
    double w=in?ease((f-12)/16.):1;if(w>0)t.printerArt(cx,cy+4,.98*(.8+.2*w),.5+.42*Math.sin(in?(f-45)/35.*2*Math.PI*w:a),.45,mix(C2,LINE,w),mix(C2,ONPC,w),mix(C2,PRI,w));
    return t.im;}
  /** Stands in for a missing thumbnail: a plain cube. */
  void model(double cx,double cy,double r){double w=r*.87;double[][] c={{0,-r,w,-r/2,0,0,-w,-r/2},{-w,-r/2,0,0,0,r,-w,r/2},{w,-r/2,0,0,0,r,w,r/2}};Color[] k={PRI,PC,SEC};for(int i=0;i<3;i++){Path2D q=new Path2D.Double();for(int j=0;j<8;j+=2)if(j==0)q.moveTo(cx+c[i][j],cy+c[i][j+1]);else q.lineTo(cx+c[i][j],cy+c[i][j+1]);q.closePath();fill(q,k[i]);}}
  /** Expressive loading indicator: a shape that turns and morphs. */
  static BufferedImage loader(int size,int f,int n,Color bg,Color holder){Theme t=new Theme(size,size);t.rect(0,0,size,size,bg);double c=size/2.;if(holder!=null)t.circle(c,c,c-.5,holder);int[] lobes={5,9,4,8,6,12,5};double u=f*6./n;int k=(int)u;double v=u-k;v=v<.5?4*v*v*v:1-Math.pow(-2*v+2,3)/2;
    double r=c*(holder!=null?.62:.94),rot=f*4*Math.PI/n;Path2D p=new Path2D.Double();for(int i=0;i<=360;i++){double th=Math.toRadians(i);double a=amp(lobes[k]),b=amp(lobes[k+1]);double q=r*(1-a+a*Math.cos(lobes[k]*th))*(1-v)+r*(1-b+b*Math.cos(lobes[k+1]*th))*v;double x=c+q*Math.cos(th+rot),y=c+q*Math.sin(th+rot);if(i==0)p.moveTo(x,y);else p.lineTo(x,y);}t.fill(p,PRI);return t.im;}
  static double amp(int n){return n<=5?.11:n<=6?.09:n<=9?.07:.05;}

  static BufferedImage make(int id){
    if(id>=217&&id<=296)return boot(id-217);
    if(id>=18&&id<=26)return homingFrame(id-18);
    switch(id){
      case 0:return home("NEPTUNE 4",-1,false,false).im;case 29:return home("NEPTUNE 4",-1,true,false).im;case 163:return home("NEPTUNE 4 PRO",-1,false,true).im;
      case 213:return home("NEPTUNE 4",-1,false,false).im;case 214:return home("NEPTUNE 4 PRO",-1,false,true).im;
      case 313:return home("NEPTUNE 4 PLUS",0,false,false).im;case 314:return home("NEPTUNE 4 MAX",1,false,false).im;case 315:return home("NEPTUNE 4 MAX",2,true,false).im;case 316:return home("NEPTUNE 4 MAX",3,false,false).im;case 317:return home("NEPTUNE 4 MAX",4,true,false).im;case 356:return home("NEPTUNE 4 SE",-1,false,false).im;
      case 175:return tileIcon(0,0);case 176:return tileIcon(0,1);case 152:return tileIcon(0,2);case 155:return tileIcon(2,0);case 156:return tileIcon(2,1);case 157:return tileIcon(2,2);
      case 153:return tileIcon(3,0);case 154:return tileIcon(3,1);case 158:return tileIcon(3,2);case 183:return tileIcon(1,0);case 184:return tileIcon(1,1);case 185:return tileIcon(1,2);
      case 1:return files(false).im;case 30:return files(true).im;case 193:return small(26,26,"file",26,PRI,C2);case 194:return small(26,26,"folder",26,WARN,C2);case 195:return small(26,26,null,0,null,C2);
      case 2:case 73:case 75:case 78:case 79:{Theme t=P(SURF);if(id==78)t.back();return t.im;}
      case 3:return preheat(true,false,false).im;case 33:return preheat(true,true,true).im;case 159:return preheat(true,false,false).im;case 160:return preheat(true,true,false).im;case 209:return preheat(false,false,false).im;case 210:return preheat(false,true,false).im;
      case 5:return move(false).im;case 32:return move(true).im;case 6:return extrude(false).im;case 34:return extrude(true).im;
      case 10:case 11:case 12:return strip(272,60,8,4,256,52,MM,id-10,SURF);case 7:case 8:case 9:return strip(251,43,2,0,247,43,FINE,id-7,C2);case 65:case 66:case 67:return strip(251,43,2,0,247,43,FINE,id-65,C2);
      case 56:case 57:case 58:return cap(DEG,id-56);case 62:case 63:case 64:return strip(252,50,2,2,248,46,NUM,id-62,C2);case 54:case 55:return tabs2(id-54);
      case 60:case 61:{Theme t=new Theme(272,60);t.rect(0,0,272,60,SURF);for(int i=0;i<3;i++)t.seg(8+i*86.3,4,83.4,52,null,i==0,i==2,i==id-59,SEC,PC);return t.im;}
      case 13:return settings(11,false).im;case 31:return settings(11,true).im;
      case 328:return settings(126,false).im;case 329:return settings(126,true).im;
      case 14:case 70:return lang(false).im;case 133:return lang(true).im;case 15:case 71:return small(30,30,null,0,null,C2);case 16:case 72:case 27:case 162:case 172:case 174:return small(30,30,"check",26,PRI,C2);
      case 146:return temps5(false).im;case 134:return temps5(true).im;case 74:return tempEdit(false).im;case 135:return tempEdit(true).im;case 130:return stepper1(false).im;case 142:return stepper1(true).im;case 131:return stepper4(false).im;case 143:return stepper4(true).im;
      case 17:return homing().im;case 86:return heating().im;
      case 44:return printing(false,0,false).im;case 43:return printing(true,0,false).im;case 186:return printing(false,1,false).im;case 187:return printing(false,2,false).im;case 311:return printing(false,0,true).im;
      case 68:return small(32,32,"pause",36,ONPRI,PRI);case 69:return small(32,32,"play",36,ONPRI,PRI);case 164:return small(24,24,"bulb",26,WARN,SEC);case 165:return small(24,24,"bulb",26,ONPC,SEC);
      case 51:return filament(false).im;case 37:return filament(true).im;case 89:return filamentPro(false).im;case 90:return filamentPro(true).im;
      case 52:case 4:return speed(false,0).im;case 59:case 38:return speed(true,0).im;case 305:case 309:return speed(false,1).im;case 306:return speed(true,1).im;case 361:return speed(false,2).im;case 362:return speed(true,2).im;
      case 53:return adjust(false,0,2).im;case 36:return adjust(true,0,2).im;case 211:return adjust(false,1,2).im;case 212:return adjust(true,1,2).im;case 330:return adjust(false,2,2).im;case 331:return adjust(true,2,2).im;
      case 48:return finished().im;
      case 49:return below(dialog(168,"i",6,PC,ONPC,2),168);case 180:return below(dialog(168,"i",6,PC,ONPC,1),168);case 149:return below(dialog(60,null,0,null,null,2),60);
      case 132:{Theme t=dialog(40,null,0,null,null,1);t.rr(16,244,240,146,28,C2);for(int k=0;k<3;k++)t.nozzleGap(60+76*k,366,k);t.rr(28,368,216,6,3,LINE);return t.im;}
      case 197:return dialog(168,"i",6,PC,ONPC,2).im;case 198:return dialog(262,"clock",9,PC,ONPC,0).im;case 199:return dialog(168,"excl",8,ERRC,ONERRC,2).im;case 307:return dialog(168,"excl",8,ERRC,ONERRC,3).im;
      case 204:return dialog(168,"i",6,PC,ONPC,1).im;case 215:case 308:case 369:return dialog(168,"excl",8,ERRC,ONERRC,1).im;
      case 205:{Theme t=dialog(40,null,0,null,null,2);t.rr(46,58,180,174,30,C2);t.model(136,145,50);return t.im;}
      case 206:{Theme t=dialog(40,null,0,null,null,2);t.knobArt(136,140,0);return t.im;}
      case 310:{Theme t=dialog(40,null,0,null,null,2);t.cookie(136,152,88,12,C2);t.filamentArt(136,154);return t.im;}
      case 203:{Theme t=P(SURF);t.fill(cookie(136,140,104,12,.045,0),C2);t.printerArt(136,144,1.16,.5,.35,LINE,ONPC);t.rr(8,270,256,196,32,C2);return t.im;}
      case 50:case 202:{Theme t=P(Color.BLACK);return t.im;}
      case 201:return dialog(250,null,0,null,null,0).im;case 298:case 299:return modes(false,"wind").im;case 297:case 300:return modes(true,"wind").im;case 357:return modes(false,"g").im;case 358:return modes(true,"g").im;
      case 312:{Theme t=P(null);t.rr(28,211,214,56,28,C3);return t.im;}
      case 76:return toggle(false,C2);case 77:return toggle(true,C2);
      case 85:return keypad(false,223).im.getSubimage(0,0,272,259).getWidth()==272?crop(keypad(false,223).im,272,259):null;case 137:return keypad(false,0).im;case 136:return keypad(true,0).im;case 349:return keyboard(false).im;case 350:return keyboard(true).im;
      case 88:return advanced(42,false,false).im;case 150:return advanced(42,true,false).im;case 151:return advanced(42,true,true).im;case 318:return advanced(111,true,false).im;case 319:return advanced(111,true,true).im;
      case 91:return resume(false).im;case 92:return resume(true).im;
      case 94:case 95:return restart(0,id==95).im;case 192:case 216:return restart(1,id==216).im;case 370:case 371:return restart(2,id==371).im;
      case 128:{Theme t=new Theme(102,43);t.rr(0,0,102,43,21,PC);return t.im;}case 129:return small(47,35,"next",24,ON,C2);
      case 144:{Theme t=P(SURF);t.back();return t.im;}
      case 177:return knob(0,C3);case 178:return knob(1,C3);case 179:return screws(true,false).im;case 35:return screws(true,true).im;case 207:return screws(false,false).im;case 208:return screws(false,true).im;
      case 196:return info().im;case 200:return lights().im;
      case 301:return cells(104,false,121,true).im;case 302:return cells(104,true,121,true).im;case 367:return cells(139,false,36,false).im;case 368:return cells(139,true,36,false).im;
      case 303:return meshPage(true,false).im;case 304:return meshPage(true,true).im;case 365:return meshPage(false,false).im;case 366:return meshPage(false,true).im;
      case 320:return shaper(false).im;case 321:return shaper(true).im;case 322:return result(true,false).im;case 323:return result(true,true).im;case 324:return result(false,false).im;case 352:return result(false,true).im;
      case 325:return testingPage().im;
      case 326:return pid(false).im;case 327:return pid(true).im;case 332:return tests(false).im;case 333:return tests(true).im;case 334:return testing(0,false).im;case 335:return testing(1,false).im;case 336:return testing(2,false).im;case 337:return testing(2,true).im;case 351:return testing(3,false).im;
      case 338:{Theme t=page();t.text("WLAN",52,22,20,true,ON,0);t.fill(cookie(133,212,92,12,.045,0),C2);return t.im;}
      case 339:return wlan(false).im;case 348:return wlan(true).im;case 340:return P(null).im;case 341:return wifiMarks(1,1).im;case 342:return wifiMarks(0,2).im;case 343:return wifiMarks(0,3).im;case 344:return wifiMarks(0,4).im;case 345:return wifiMarks(3,0).im;case 346:return wifiMarks(2,4).im;case 347:return wifiMarks(4,0).im;case 353:return wifiMarks(2,1).im;case 354:return wifiMarks(2,2).im;case 355:return wifiMarks(2,3).im;
      case 359:return choose(134,new String[]{"g1","g2","g3"},false).im;case 360:return choose(134,new String[]{"g1","g2","g3"},true).im;case 363:return choose(136,new String[]{null,null},false).im;case 364:return choose(136,new String[]{null,null},true).im;
      case 39:case 40:case 41:case 42:return loader(18,(id-39)*20,80,C2,null);
    }return null;}
  static BufferedImage crop(BufferedImage b,int w,int h){BufferedImage o=new BufferedImage(w,h,2);o.createGraphics().drawImage(b,0,0,null);return o;}

  public static void main(String[] a)throws Exception{System.setProperty("java.awt.headless","true");fonts(a[0]);
    try(BufferedReader r=new BufferedReader(new InputStreamReader(new FileInputStream(a[1]),"UTF-8"))){String l;while((l=r.readLine())!=null){String[] f=l.split("\t",-1);comps.computeIfAbsent(Integer.parseInt(f[0]),k->new ArrayList<>()).add(f);}}
    File out=new File(a[2]);out.mkdirs();java.util.List<Integer> ids=new ArrayList<>();if(a.length>3)for(int i=3;i<a.length;i++)ids.add(Integer.parseInt(a[i]));else for(int i=0;i<372;i++)ids.add(i);
    int n=0;for(int id:ids){BufferedImage b=make(id);if(b==null)continue;ImageIO.write(b,"png",new File(out,"picture_"+id+".png"));n++;}
    if(a.length<=3){String[][] w={{"picture_189"},{"picture_191"}};for(int i=0;i<2;i++)ImageIO.write(wave(248,18,i==1),"png",new File(out,w[i][0]+".png"));}
    System.out.println(n+" pictures");}
}
