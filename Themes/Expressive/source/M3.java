import java.awt.*;import java.awt.font.*;import java.awt.geom.*;import java.awt.image.*;import java.io.*;import java.util.*;

/** Drawing kit: OpenNeptune-blue Material 3 Expressive tokens, shapes, icons and components. */
class M3 {
  // Colour roles. C2 and C3 equal the colours display_connector paints with (10665 and 17070).
  static final Color SURF=c(0x101829), C1=c(0x18233A), C2=c(0x29354A), C3=c(0x425573), SEC=c(0x3C5075), LINE=c(0x6B7F9F),
    ON=c(0xE4EBF8), ONV=c(0xB4C3DC), PRI=c(0xA2CAFF), ONPRI=c(0x05305C), PC=c(0x1D5FAE), ONPC=c(0xDAE8FF), BRAND=c(0x408FE0),
    TER=c(0x86DCEB), TERC=c(0x0E4F63), ERR=c(0xFFB4AB), ERRC=c(0x93000F), ONERRC=c(0xFFDAD6), OK=c(0x8FDB8F), OKC=c(0x1D5128), WARN=c(0xF8CE7C);
  static Color c(int v){return new Color(v);}
  static Font REG,BOLD;
  static void fonts(String dir)throws Exception{REG=Font.createFont(0,new File(dir+"/Roboto-Regular.ttf"));BOLD=Font.createFont(0,new File(dir+"/Roboto-Bold.ttf"));}

  BufferedImage im;Graphics2D g;int W,H;
  M3(int w,int h){W=w;H=h;im=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);g=im.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,RenderingHints.VALUE_STROKE_PURE);
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);}
  static M3 page(Color bg){M3 m=new M3(272,480);m.rect(0,0,272,480,bg);return m;}

  // ---- shapes
  void rect(double x,double y,double w,double h,Color c){g.setColor(c);g.fill(new Rectangle2D.Double(x,y,w,h));}
  void fill(Shape s,Color c){g.setColor(c);g.fill(s);}
  void stroke(Shape s,double w,Color c){g.setColor(c);g.setStroke(new BasicStroke((float)w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(s);}
  void rr(double x,double y,double w,double h,double r,Color c){fill(rr(x,y,w,h,r,r,r,r),c);}
  void rr4(double x,double y,double w,double h,double a,double b,double d,double e,Color c){fill(rr(x,y,w,h,a,b,d,e),c);}
  static Shape rr(double x,double y,double w,double h,double tl,double tr,double br,double bl){
    double m=Math.min(w,h)/2;tl=Math.min(tl,m);tr=Math.min(tr,m);br=Math.min(br,m);bl=Math.min(bl,m);double k=0.4477;
    Path2D p=new Path2D.Double();p.moveTo(x+tl,y);p.lineTo(x+w-tr,y);p.curveTo(x+w-tr*k,y,x+w,y+tr*k,x+w,y+tr);p.lineTo(x+w,y+h-br);
    p.curveTo(x+w,y+h-br*k,x+w-br*k,y+h,x+w-br,y+h);p.lineTo(x+bl,y+h);p.curveTo(x+bl*k,y+h,x,y+h-bl*k,x,y+h-bl);p.lineTo(x,y+tl);p.curveTo(x,y+tl*k,x+tl*k,y,x+tl,y);p.closePath();return p;}
  void ring(double x,double y,double w,double h,double r,double t,Color c){stroke(rr(x+t/2,y+t/2,w-t,h-t,r-t/2,r-t/2,r-t/2,r-t/2),t,c);}
  void circle(double cx,double cy,double r,Color c){fill(new Ellipse2D.Double(cx-r,cy-r,2*r,2*r),c);}
  /** Expressive shape: n lobes; depth 0 is a circle. */
  static Shape cookie(double cx,double cy,double r,int n,double depth,double rot){
    Path2D p=new Path2D.Double();for(int i=0;i<=360;i++){double t=Math.toRadians(i),q=r*(1-depth+depth*Math.cos(n*t));
      double x=cx+q*Math.cos(t+rot),y=cy+q*Math.sin(t+rot);if(i==0)p.moveTo(x,y);else p.lineTo(x,y);}p.closePath();return p;}
  void cookie(double cx,double cy,double r,int n,Color c){fill(cookie(cx,cy,r,n,n<=5?.09:n<8?.075:.05,-Math.PI/2),c);}

  // ---- text
  static double textW(String s,double size,boolean bold){return font(s,size,bold).getStringBounds(s,new FontRenderContext(null,true,true)).getWidth();}
  static Font font(String s,double size,boolean bold){Font f=(bold?BOLD:REG).deriveFont((float)size);if(f.canDisplayUpTo(s)<0)return f;
    for(String n:new String[]{"Yu Gothic UI","Microsoft YaHei UI","Segoe UI"}){Font k=new Font(n,bold?1:0,1).deriveFont((float)size);if(k.canDisplayUpTo(s)<0)return k;}return f;}
  /** align: 0 left, 1 centre, 2 right; y is the vertical centre of the capitals. */
  void text(String s,double x,double y,double size,boolean bold,Color c,int align){Font f=font(s,size,bold);g.setFont(f);g.setColor(c);double w=textW(s,size,bold);
    g.drawString(s,(float)(x-(align==1?w/2:align==2?w:0)),(float)(y+size*0.356));}

  // ---- icons (24 x 24 grid)
  static final Map<String,String> P=new HashMap<>();static{String[] a={
   "back","M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z","fwd","M12 4l-1.41 1.41L16.17 11H4v2h12.17l-5.58 5.59L12 20l8-8z",
   "next","M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z","prev","M15.41 7.41L14 6l-6 6 6 6 1.41-1.41L10.83 12z",
   "check","M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z","close","M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z",
   "gear","M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z",
   "bulb","M9 21c0 .55.45 1 1 1h4c.55 0 1-.45 1-1v-1H9v1zm3-19C8.14 2 5 5.14 5 9c0 2.38 1.19 4.47 3 5.74V17c0 .55.45 1 1 1h6c.55 0 1-.45 1-1v-2.26c1.81-1.27 3-3.36 3-5.74 0-3.86-3.14-7-7-7z",
   "power","M13 3h-2v10h2V3zm4.83 2.17l-1.42 1.42C17.99 7.86 19 9.81 19 12c0 3.87-3.13 7-7 7s-7-3.13-7-7c0-2.19 1.01-4.14 2.58-5.42L6.17 5.17C4.23 6.82 3 9.26 3 12c0 4.97 4.03 9 9 9s9-4.03 9-9c0-2.74-1.23-5.18-3.17-6.83z",
   "folder","M10 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2h-8l-2-2z",
   "file","M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z",
   "info","M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z",
   "error","M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z","warn","M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z",
   "excl","M10.5 3.5h3v11h-3zM12 17a2 2 0 1 0 0 4 2 2 0 0 0 0-4z","i","M10.6 10h2.8v10h-2.8zM12 4a1.9 1.9 0 1 0 0 3.8 1.9 1.9 0 0 0 0-3.8z",
   "lock","M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z",
   "refresh","M17.65 6.35C16.2 4.9 14.21 4 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08c-.82 2.33-3.04 4-5.65 4-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z",
   "bksp","M22 3H7c-.69 0-1.23.35-1.59.88L0 12l5.41 8.11c.36.53.9.89 1.59.89h15c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-3 12.59L17.59 17 14 13.41 10.41 17 9 15.59 12.59 12 9 8.41 10.41 7 14 10.59 17.59 7 19 8.41 15.41 12 19 15.59z",
   "save","M17 3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V7l-4-4zm-5 16c-1.66 0-3-1.34-3-3s1.34-3 3-3 3 1.34 3 3-1.34 3-3 3zm3-10H5V5h10v4z",
   "tune","M3 17v2h6v-2H3zM3 5v2h10V5H3zm10 16v-2h8v-2h-8v-2h-2v6h2zM7 9v2H3v2h4v2h2V9H7zm14 4v-2H11v2h10zm-6-4h2V7h4V5h-4V3h-2v6z",
   "thermo","M15 13V5c0-1.66-1.34-3-3-3S9 3.34 9 5v8c-1.21.91-2 2.37-2 4 0 2.76 2.24 5 5 5s5-2.24 5-5c0-1.63-.79-3.09-2-4zm-4-8c0-.55.45-1 1-1s1 .45 1 1h-1v1h1v2h-1v1h1v2h-2V5z",
   "speed","M20.38 8.57l-1.23 1.85a8 8 0 0 1-.22 7.58H5.07A8 8 0 0 1 15.58 6.85l1.85-1.23A10 10 0 0 0 3.35 19a2 2 0 0 0 1.72 1h13.85a2 2 0 0 0 1.74-1 10 10 0 0 0-.27-10.44zm-9.79 6.84a2 2 0 0 0 2.83 0l5.66-8.49-8.49 5.66a2 2 0 0 0 0 2.83z",
   "bell","M12 22c1.1 0 2-.9 2-2h-4c0 1.1.89 2 2 2zm6-6v-5c0-3.07-1.64-5.64-4.5-6.32V4c0-.83-.67-1.5-1.5-1.5s-1.5.67-1.5 1.5v.68C7.63 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2z",
   "bolt","M7 2v11h3v9l7-12h-4l4-8z","move","M10 9h4V6h3l-5-5-5 5h3v3zm-1 1H6V7l-5 5 5 5v-3h3v-4zm14 2l-5-5v3h-3v4h3v3l5-5zm-9 3h-4v3H7l5 5 5-5h-3v-3z",
   "clock","M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z",
   "logout","M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z",
   "wrench","M22.7 19l-9.1-9.1c.9-2.3.4-5-1.5-6.9-2-2-5-2.4-7.4-1.3L9 6 6 9 1.6 4.7C.4 7.1.9 10.1 2.9 12.1c1.9 1.9 4.6 2.4 6.9 1.5l9.1 9.1c.4.4 1 .4 1.4 0l2.3-2.3c.5-.4.5-1.1.1-1.4z",
   "restore","M13 3c-4.97 0-9 4.03-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42C8.27 19.99 10.51 21 13 21c4.97 0 9-4.03 9-9s-4.03-9-9-9zM14.2 6.5 9.8 13H13l-1.2 4.5L16.4 11H13z",
   "swap","M6.99 11L3 15l3.99 4v-3H14v-2H6.99v-3zM21 9l-3.99-4v3H10v2h7.01v3L21 9z","up","M9 16h6v-6h4l-7-7-7 7h4zm-4 2h14v2H5z","down","M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z",
   "lan","M20 3H4c-1.1 0-2 .9-2 2v11c0 1.1.9 2 2 2h3l-1 1v2h12v-2l-1-1h3c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm0 13H4V5h16v11z",
   "home","M12 3 2 12h3v7.2c0 .5.4.8.8.8H10v-6h4v6h4.2c.5 0 .8-.4.8-.8V12h3z","expand","M16.59 8.59L12 13.17 7.41 8.59 6 10l6 6 6-6z","less","M12 8l-6 6 1.41 1.41L12 10.83l4.59 4.58L18 14z",
   "shift","M12 3.5 3.5 12.5H8V20h8v-7.5h4.5z","ret","M19 7v4H5.83l3.58-3.59L8 6l-6 6 6 6 1.41-1.41L5.83 13H21V7z",
   "block","M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zM4 12c0-4.42 3.58-8 8-8 1.85 0 3.55.63 4.9 1.69L5.69 16.9C4.63 15.55 4 13.85 4 12zm8 8c-1.85 0-3.55-.63-4.9-1.69L18.31 7.1C19.37 8.45 20 10.15 20 12c0 4.42-3.58 8-8 8z"};
   for(int i=0;i<a.length;i+=2)P.put(a[i],a[i+1]);}
  static Shape path(String d){Path2D p=new Path2D.Double(Path2D.WIND_EVEN_ODD);java.util.regex.Matcher m=java.util.regex.Pattern.compile("[A-Za-z]|-?(?:\\d*\\.\\d+|\\d+)").matcher(d);
    java.util.List<String> t=new ArrayList<>();while(m.find())t.add(m.group());double x=0,y=0,sx=0,sy=0,lx=0,ly=0;char cmd='M';int i=0;
    while(i<t.size()){if(Character.isLetter(t.get(i).charAt(0)))cmd=t.get(i++).charAt(0);boolean r=Character.isLowerCase(cmd);double ox=r?x:0,oy=r?y:0;
      switch(Character.toUpperCase(cmd)){
        case 'Z':p.closePath();x=sx;y=sy;lx=x;ly=y;continue;
        case 'M':x=ox+n(t,i++);y=oy+n(t,i++);p.moveTo(x,y);sx=x;sy=y;lx=x;ly=y;cmd=r?'l':'L';break;
        case 'L':x=ox+n(t,i++);y=oy+n(t,i++);p.lineTo(x,y);lx=x;ly=y;break;
        case 'H':x=ox+n(t,i++);p.lineTo(x,y);lx=x;ly=y;break;case 'V':y=oy+n(t,i++);p.lineTo(x,y);lx=x;ly=y;break;
        case 'C':{double a=ox+n(t,i++),b=oy+n(t,i++);lx=ox+n(t,i++);ly=oy+n(t,i++);x=ox+n(t,i++);y=oy+n(t,i++);p.curveTo(a,b,lx,ly,x,y);break;}
        case 'S':{double a=2*x-lx,b=2*y-ly;lx=ox+n(t,i++);ly=oy+n(t,i++);x=ox+n(t,i++);y=oy+n(t,i++);p.curveTo(a,b,lx,ly,x,y);break;}
        case 'A':{double rx=n(t,i++),ry=n(t,i++);i++;boolean la=n(t,i++)!=0,sw=n(t,i++)!=0;double ex=ox+n(t,i++),ey=oy+n(t,i++);
          double dx=(x-ex)/2,dy=(y-ey)/2,L=dx*dx/(rx*rx)+dy*dy/(ry*ry);if(L>1){rx*=Math.sqrt(L);ry*=Math.sqrt(L);}
          double q=Math.sqrt(Math.max(0,(rx*rx*ry*ry-rx*rx*dy*dy-ry*ry*dx*dx)/(rx*rx*dy*dy+ry*ry*dx*dx)))*(la==sw?-1:1),cx1=q*rx*dy/ry,cy1=-q*ry*dx/rx,cx=cx1+(x+ex)/2,cy=cy1+(y+ey)/2;
          double a0=Math.atan2((dy-cy1)/ry,(dx-cx1)/rx),a1=Math.atan2((-dy-cy1)/ry,(-dx-cx1)/rx),da=a1-a0;if(sw&&da<0)da+=2*Math.PI;if(!sw&&da>0)da-=2*Math.PI;
          for(int k=1;k<=16;k++){double z=a0+da*k/16;p.lineTo(cx+rx*Math.cos(z),cy+ry*Math.sin(z));}x=ex;y=ey;lx=x;ly=y;break;}
        default:throw new RuntimeException("path "+cmd);}}return p;}
  static double n(java.util.List<String> t,int i){return Double.parseDouble(t.get(i));}

  void icon(String n,double cx,double cy,double size,Color c){icon(n,cx,cy,size,c,0);}
  void icon(String n,double cx,double cy,double size,Color c,double rot){
    AffineTransform o=g.getTransform();g.translate(cx,cy);g.rotate(rot);g.scale(size/24,size/24);g.translate(-12,-12);
    if(P.containsKey(n))fill(path(P.get(n)),c);else custom(n,c);g.setTransform(o);}
  void ln(double w,Color c,double... p){Path2D q=new Path2D.Double();q.moveTo(p[0],p[1]);for(int i=2;i<p.length;i+=2)q.lineTo(p[i],p[i+1]);stroke(q,w,c);}
  void arc(double cx,double cy,double r,double a,double d,double w,Color c){stroke(new Arc2D.Double(cx-r,cy-r,2*r,2*r,a,d,Arc2D.OPEN),w,c);}
  void heat(double x,double y,double h,Color c){Path2D q=new Path2D.Double();q.moveTo(x,y);q.curveTo(x-2.2,y-h*.33,x+2.2,y-h*.6,x,y-h);stroke(q,1.9,c);}
  void custom(String n,Color c){switch(n){
    case "add":rr(10.9,4.5,2.2,15,1.1,c);rr(4.5,10.9,15,2.2,1.1,c);break;case "remove":rr(4.5,10.9,15,2.2,1.1,c);break;
    case "pause":rr(6,5,4.4,14,1.6,c);rr(13.6,5,4.4,14,1.6,c);break;case "stop":rr(6,6,12,12,2.6,c);break;
    case "play":{Path2D q=new Path2D.Double();q.moveTo(8.5,6);q.lineTo(17.5,12);q.lineTo(8.5,18);q.closePath();fill(q,c);stroke(q,2,c);break;}
    case "aup":{Path2D q=new Path2D.Double();q.moveTo(12,7.5);q.lineTo(18,15.5);q.lineTo(6,15.5);q.closePath();fill(q,c);stroke(q,2.4,c);break;}
    case "adown":{Path2D q=new Path2D.Double();q.moveTo(12,16.5);q.lineTo(18,8.5);q.lineTo(6,8.5);q.closePath();fill(q,c);stroke(q,2.4,c);break;}
    case "nozzle":{Path2D q=new Path2D.Double();q.moveTo(6.5,4);q.lineTo(17.5,4);q.lineTo(17.5,11.5);q.lineTo(13.8,16.5);q.lineTo(10.2,16.5);q.lineTo(6.5,11.5);q.closePath();fill(q,c);stroke(q,2,c);rr(8.5,19.4,7,2.1,1,c);break;}
    case "bed":rr(2.5,18,19,2.6,1.3,c);heat(7,15.2,10,c);heat(12,15.2,10,c);heat(17,15.2,10,c);break;
    case "bed2":stroke(rr(3,3,18,18,4,4,4,4),2,c);heat(8.3,16.2,8.4,c);heat(12,16.2,8.4,c);heat(15.7,16.2,8.4,c);break;
    case "globe":stroke(new Ellipse2D.Double(3,3,18,18),1.9,c);stroke(new Ellipse2D.Double(8.2,3,7.6,18),1.7,c);ln(1.7,c,4,9,20,9);ln(1.7,c,4,15,20,15);break;
    case "fan":for(int i=0;i<3;i++){AffineTransform o=g.getTransform();g.rotate(i*2*Math.PI/3,12,12);Path2D q=new Path2D.Double();q.moveTo(12,10.6);q.curveTo(7.6,8.6,8.2,2.4,12.4,2.2);q.curveTo(16.8,2.2,16.6,7,13.4,10.6);q.closePath();fill(q,c);g.setTransform(o);}circle(12,12,1.9,c);break;
    case "motor":stroke(rr(4,4,16,16,4,4,4,4),2,c);circle(12,12,3.6,c);for(double[] d:new double[][]{{7,7},{17,7},{7,17},{17,17}})circle(d[0],d[1],1,c);break;
    case "motoroff":custom("motor",c);break;
    case "spool":stroke(new Ellipse2D.Double(3,3,18,18),2.2,c);circle(12,12,3.2,c);arc(12,12,6.1,20,110,1.7,c);arc(12,12,6.1,200,110,1.7,c);break;
    case "extrude":ln(2,c,8,4,8,12);ln(2,c,5,9.2,8,12.4,11,9.2);ln(2,c,16,12.4,16,4);ln(2,c,13,7.2,16,4,19,7.2);rr(3.5,15.6,17,2.1,1,c);rr(3.5,19.4,17,2.1,1,c);break;
    case "load":ln(2.2,c,12,3,12,14.5);ln(2.2,c,7.5,10.2,12,14.8,16.5,10.2);rr(5,18.6,14,2.4,1.2,c);break;
    case "unload":ln(2.2,c,12,15.4,12,4);ln(2.2,c,7.5,8.2,12,3.6,16.5,8.2);rr(5,18.6,14,2.4,1.2,c);break;
    case "ruler":stroke(rr(2,7,20,10,2.5,2.5,2.5,2.5),2,c);for(int i=0;i<4;i++)ln(1.6,c,6+4*i,7.5,6+4*i,i%2==0?11.6:10.4);break;
    case "flow":ln(2.2,c,8.5,3,15.5,3);{Path2D q=new Path2D.Double();q.moveTo(8,6);q.lineTo(16,6);q.lineTo(16,9);q.lineTo(13,13);q.lineTo(11,13);q.lineTo(8,9);q.closePath();fill(q,c);stroke(q,1.4,c);}{Path2D q=new Path2D.Double();q.moveTo(12,14.8);q.curveTo(15.6,19,14.6,21.6,12,21.6);q.curveTo(9.4,21.6,8.4,19,12,14.8);fill(q,c);}break;
    case "pressure":arc(12,13,8.6,-30,240,2.1,c);ln(2.2,c,12,13,15.8,8.8);circle(12,13,2,c);rr(8.4,18.6,7.2,2.2,1.1,c);break;
    case "level":rr(3,16.5,18,2.6,1.3,c);ln(2.2,c,12,3.5,12,13);ln(2.2,c,8.4,9.6,12,13.2,15.6,9.6);ln(2,c,4.6,11.8,4.6,7.6);ln(2,c,19.4,11.8,19.4,7.6);break;
    case "probe":{Path2D q=new Path2D.Double();q.moveTo(8,3);q.lineTo(16,3);q.lineTo(16,8);q.lineTo(13.4,12);q.lineTo(10.6,12);q.lineTo(8,8);q.closePath();fill(q,c);stroke(q,1.6,c);}rr(3,18.6,18,2.4,1.2,c);ln(1.8,c,4.6,14.6,7.4,14.6);ln(1.8,c,16.6,14.6,19.4,14.6);circle(12,15.4,1.3,c);break;
    case "knob":stroke(new Ellipse2D.Double(5,5,14,14),2.1,c);for(int i=0;i<8;i++){double a=i*Math.PI/4;ln(2,c,12+9*Math.cos(a),12+9*Math.sin(a),12+10*Math.cos(a),12+10*Math.sin(a));}ln(2.2,c,12,12,12,7.6);break;
    case "sun":circle(12,12,4.6,c);for(int i=0;i<8;i++){double a=i*Math.PI/4;ln(2,c,12+7.8*Math.cos(a),12+7.8*Math.sin(a),12+9.8*Math.cos(a),12+9.8*Math.sin(a));}break;
    case "wave":ln(2,c,2.5,12,5.5,12,7.5,6,10.5,18,13.5,4.5,16.5,17,18.5,12,21.5,12);break;
    case "eta":custom("wave",c);break;
    case "printer":stroke(rr(3,3,18,18,4,4,4,4),2.1,c);ln(2,c,6.5,8.2,17.5,8.2);{Path2D q=new Path2D.Double();q.moveTo(10,8.4);q.lineTo(14,8.4);q.lineTo(14,10.8);q.lineTo(12,13);q.lineTo(10,10.8);q.closePath();fill(q,c);}rr(6.8,15.6,10.4,2.2,1.1,c);break;
    case "wind1":ln(2.1,c,3,12,13,12);arc(13,9.4,2.6,-90,220,2.1,c);break;
    case "wind2":ln(2.1,c,3,10,13,10);arc(13,7.4,2.6,-90,220,2.1,c);ln(2.1,c,3,14.4,16.5,14.4);arc(16.5,17,2.6,90,-220,2.1,c);break;
    case "wind3":ln(2.1,c,3,8.6,11,8.6);arc(11,6.2,2.4,-90,220,2.1,c);ln(2.1,c,3,12.4,18.6,12.4);arc(18.6,9.9,2.5,-90,220,2.1,c);ln(2.1,c,3,16.2,14,16.2);arc(14,18.6,2.4,90,-220,2.1,c);break;
    case "g1":case "g2":case "g3":{arc(12,14,9,0,180,2.2,c);double a=Math.toRadians(n.equals("g1")?145:n.equals("g2")?90:35);ln(2.4,c,12,14,12+6*Math.cos(a),14-6*Math.sin(a));circle(12,14,2.2,c);break;}
    case "xr":ln(2.2,c,4,4,4,20);ln(2.2,c,20,4,20,20);ln(2,c,7.5,12,16.5,12);ln(2,c,9.6,9.6,7.2,12,9.6,14.4);ln(2,c,14.4,9.6,16.8,12,14.4,14.4);break;
    case "yr":ln(2.2,c,4,4,20,4);ln(2.2,c,4,20,20,20);ln(2,c,12,7.5,12,16.5);ln(2,c,9.6,9.6,12,7.2,14.4,9.6);ln(2,c,9.6,14.4,12,16.8,14.4,14.4);break;
    default:throw new RuntimeException("icon "+n);}}
  void wifi(double cx,double cy,double size,int bars,Color on,Color off){AffineTransform o=g.getTransform();g.translate(cx,cy);g.scale(size/24,size/24);g.translate(-12,-12);
    for(int i=3;i>=1;i--)arc(12,19,i*4.6+.6,45,90,2.5,i<bars?on:off);circle(12,18.6,2,bars>0?on:off);g.setTransform(o);}

  static Color mix(Color a,Color b,double t){t=Math.max(0,Math.min(1,t));return new Color((int)Math.round(a.getRed()+(b.getRed()-a.getRed())*t),(int)Math.round(a.getGreen()+(b.getGreen()-a.getGreen())*t),(int)Math.round(a.getBlue()+(b.getBlue()-a.getBlue())*t));}

  // ---- components
  void back(){circle(26,22,18,C2);icon("back",26,22,22,ON);}
  void action(String i,double cx,boolean on){circle(cx,22,18,on?PC:C2);icon(i,cx,22,21,ON);}
  void card(double x,double y,double w,double h){rr(x,y,w,h,28,C2);}
  static Color press(Color c){return c==PRI?c(0xD3E4FF):c==PC?c(0x3C82D6):c==ERRC?c(0xC4202B):c==ERR?c(0xFFDAD6):c==TERC?c(0x1B738F):c(0x5B7BB0);}
  /** Pill that squares off while pressed. */
  void btn(double x,double y,double w,double h,Color rest,boolean p){rr(x,y,w,h,p?14:Math.min(w,h)/2,p?press(rest):rest);}
  /** The only sharp corners in the theme: stop, emergency stop, heater off, motors off. */
  void danger(double x,double y,double w,double h,String i,double size,boolean p){rr(x,y,w,h,3,p?press(ERRC):ERRC);if(i!=null)icon(i,x+w/2,y+h/2,size,p?Color.WHITE:ONERRC);}
  /** Fill stays, because opaque icons sit on top: the shape morphs and gets an outline instead. */
  void morph(double x,double y,double w,double h,double[] r,Color c,boolean p){if(p){rr(x,y,w,h,18,c);ring(x,y,w,h,18,4,c==PRI?ON:PRI);}else rr4(x,y,w,h,r[0],r[1],r[2],r[3],c);}
  void badge(String i,double cx,double cy,double r,int lobes,Color c,Color on){if(lobes==0)circle(cx,cy,r,c);else cookie(cx,cy,r,lobes,c);icon(i,cx,cy,r*1.15,on);}
  void iconBtn(double x,double y,double w,double h,String i,Color rest,Color on,double size,boolean p){btn(x,y,w,h,rest,p);icon(i,x+w/2,y+h/2,size,p&&rest!=PRI?Color.WHITE:on);}
  /** Connected button group: n segments, selected one becomes a pill. */
  void group(double x,double y,double w,double h,String[] l,int sel,Color off){int n=l.length;double gap=3,s=(w-gap*(n-1))/n;for(int i=0;i<n;i++)seg(x+i*(s+gap),y,s,h,l[i],i==0,i==n-1,i==sel,off,PRI);}
  void seg(double x,double y,double w,double h,String l,boolean first,boolean last,boolean on,Color off,Color sel){double o=h/2,in=8;
    if(on)rr(x,y,w,h,o,sel);else rr4(x,y,w,h,first?o:in,last?o:in,last?o:in,first?o:in,off);
    if(l!=null)text(l,x+w/2,y+h/2,15,on,on?(sel==PRI?ONPRI:Color.WHITE):ON,1);}
  /** Floating toolbar; the current page fills its whole third. */
  void nav(String[] ic,int active,boolean all){rr(6,420,260,58,29,C2);for(int i=0;i<3;i++){double x=new double[]{10,93,182}[i],w=new double[]{78,86,80}[i];boolean a=all||i==active;if(a)rr(x,424,w,50,25,PC);icon(ic[i],x+w/2,437,20,a?Color.WHITE:ONV);}}
  /** Reading in a pill: badge left, value from the device right. */
  void temp(String ic,double x,double y,double w,double h,Color c,Color b,Color on){rr(x,y,w,h,h/2,c);badge(ic,x+h/2,y+h/2,h/2-6,0,b,on);}
}
