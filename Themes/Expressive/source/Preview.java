import java.awt.*;import java.awt.image.*;import java.io.*;import java.nio.file.*;import java.util.*;import java.util.List;import javax.imageio.*;
/** Composes pages as the display would: java -cp <classes> Preview <component tsv> <picture dir> <font dir> <out.png> <scale> <pages per row> <0|1 outlines> <page[:component.attribute=value;...]>... */
public class Preview{
 static class Z{byte[] b;int t,h,sh;Map<Integer,Integer> r=new HashMap<>();Z(String f)throws Exception{b=Files.readAllBytes(Paths.get(f));h=b[7];t=0x2c+(b[0x11]&255);sh=b[0x21]!=0?8:1;int n=i4(0x0c)==65536?65536:i4(0x24);for(int k=0;k<n;k++){int o=t+10*k;if(k==0||u(o)+u(o+1)>0)r.put(u(o)|u(o+1)<<8,o);}}
  int u(int o){return b[o]&255;}int i4(int o){return u(o)|u(o+1)<<8|u(o+2)<<16|u(o+3)<<24;}
  int w(int c){Integer o=r.get(c);return o==null?0:u(o+2);}
  void draw(BufferedImage im,int c,int x,int y,int col,int[] clip){Integer o=r.get(c);if(o==null)return;int w=u(o+2),off=t+(u(o+5)|u(o+6)<<8|u(o+7)<<16)*sh,l=u(o+8)|u(o+9)<<8;int[] p=new int[w*h+400];int n=0,m=u(off);
   for(int i=1;i<l&&n<w*h;i++){int v=u(off+i);if(m==1){int k=v>>5,q=v&31;if(k==0)n+=q;else if(k==1)while(q-->0)p[n++]=7;else{n+=q;for(int j=1;j<k;j++)p[n++]=7;}}
    else{int k=v>>6;if(k==0){int q=v&31;if((v&32)!=0)while(q-->0)p[n++]=7;else n+=q;}else if(k==1){n+=v&31;p[n++]=7;if((v&32)!=0)p[n++]=7;}else if(k==2){n+=v>>3&7;p[n++]=v&7;}else{p[n++]=v>>3&7;p[n++]=v&7;}}}
   for(int i=0;i<w*h;i++)if(p[i]>0){int px=x+i/h,py=y+h-1-i%h;if(px<clip[0]||py<clip[1]||px>=clip[2]||py>=clip[3]||px<0||py<0||px>=im.getWidth()||py>=im.getHeight())continue;Color a=new Color(im.getRGB(px,py)),d=new Color(col);im.setRGB(px,py,M3.mix(a,d,p[i]/7.).getRGB());}}}
 static Z[] F=new Z[5];static Map<Integer,BufferedImage> PC=new HashMap<>();static String dir;
 static BufferedImage pic(int i)throws Exception{if(!PC.containsKey(i)){File f=new File(dir,"picture_"+i+".png");PC.put(i,f.exists()?ImageIO.read(f):null);}return PC.get(i);}
 static int rgb(int v){return 0xff000000|(v>>11&31)*255/31<<16|(v>>5&63)*255/63<<8|(v&31)*255/31;}
 static void text(BufferedImage im,String s,int x,int y,int w,int h,int f,int col,int xc,int yc,boolean br){Z z=F[Math.min(f,4)];List<String> L=new ArrayList<>();for(String q:s.replace("\\r\\n","\n").replace("\\r","\n").replace("\\n","\n").split("\n")){String c="";int cw=0;if(!br){L.add(q);continue;}for(char ch:q.toCharArray()){int k=z.w(ch);if(cw+k>w-2){L.add(c);c="";cw=0;}c+=ch;cw+=k;}L.add(c);}
  int H=L.size()*z.h,yy=yc==0?y:yc==1?y+(h-H)/2:y+h-H;for(String q:L){int tw=0;for(char ch:q.toCharArray())tw+=z.w(ch);int xx=xc==0?x:xc==1?x+(w-tw)/2:x+w-tw;if(tw>w)over.add("text '"+q+"' "+tw+">"+w);for(char ch:q.toCharArray()){z.draw(im,ch,xx,yy,col,new int[]{x,y,x+w,y+h});xx+=z.w(ch);}yy+=z.h;}
  if(H>h)over.add("text '"+s+"' height "+H+">"+h);}
 static List<String> over=new ArrayList<>();
 static int I(String s,int d){try{return Integer.parseInt(s);}catch(Exception e){return d;}}
 public static void main(String[] a)throws Exception{System.setProperty("java.awt.headless","true");dir=a[1];String[] fn={"2.zi","0.zi","1.zi","3.zi","4.zi"};for(int i=0;i<5;i++)F[i]=new Z(a[2]+"/"+fn[i]);
  Map<Integer,List<String[]>> C=new HashMap<>();for(String l:Files.readAllLines(Paths.get(a[0]))){String[] f=l.split("\t",-1);C.computeIfAbsent(I(f[0],0),k->new ArrayList<>()).add(f);}
  double S=Double.parseDouble(a[4]);int per=I(a[5],6);boolean dbg=a[6].equals("1");List<String> P=new ArrayList<>();for(int i=7;i<a.length;i++)if(a[i].matches("\\d+-\\d+")){int q=I(a[i].split("-")[0],0),e=I(a[i].split("-")[1],0);for(;q<=e;q++)P.add(""+q);}else P.add(a[i]);
  int cw=(int)(272*S)+8,ch=(int)(480*S)+18,rows=(P.size()+per-1)/per;BufferedImage O=new BufferedImage(per*cw,rows*ch,1);Graphics2D G=O.createGraphics();G.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);G.setColor(new Color(0x777777));G.fillRect(0,0,O.getWidth(),O.getHeight());int n=0;
  for(String ps:P){String[] pp=ps.split(":",2);int pg=I(pp[0],0);Map<String,String> set=new HashMap<>();if(pp.length>1)for(String q:pp[1].split(";")){String[] e=q.split("=",2);set.put(e[0],e[1]);}
   BufferedImage im=new BufferedImage(272,480,1);Graphics2D g=im.createGraphics();g.setColor(new Color(0x203040));g.fillRect(0,0,272,480);over.clear();
   for(String[] c:C.get(pg)){String nm=c[2],t=c[3];String[] keys={"x","y","w","h","font","sta","pic","picc","txt","pco"};int[] ix={4,5,6,7,8,9,10,11,12,13};c=c.clone();for(int i=0;i<10;i++)if(set.containsKey(nm+"."+keys[i]))c[ix[i]]=set.get(nm+"."+keys[i]);if("0".equals(set.get(nm+".vis")))continue;
    int x=I(c[4],0),y=I(c[5],0),w=I(c[6],0),h=I(c[7],0),sta=I(c[9],0),pic=I(c[10],65535),picc=I(c[11],65535);
    if(t.startsWith("Page")){if(sta==2&&pic!=65535&&pic(pic)!=null)g.drawImage(pic(pic),0,0,null);else if(sta==0&&pg!=0){BufferedImage u=pic(I(set.getOrDefault("under","330"),330));if(u!=null)g.drawImage(u,0,0,null);}else if(sta==1){g.setColor(new Color(rgb(I(c[17],0))));g.fillRect(0,0,272,480);}}
    else if(t.startsWith("Picture")&&pic!=65535&&pic(pic)!=null){Composite o=g.getComposite();if(pic==202||pic==50)g.setComposite(AlphaComposite.getInstance(3,.4f));g.drawImage(pic(pic),x,y,null);g.setComposite(o);}
    else if((t.startsWith("Crop")||t.startsWith("Button"))&&picc!=65535&&picc!=93&&!(t.startsWith("Button")&&sta!=0)){BufferedImage b=pic(picc);if(b!=null){if(x+w>b.getWidth()||y+h>b.getHeight())over.add("crop "+nm+" outside picture "+picc);Shape cl=g.getClip();g.clipRect(x,y,w,h);g.drawImage(b,0,0,null);g.setClip(cl);}}
    else if(t.startsWith("Progress")&&sta==1){g.drawImage(pic(189),x,y,null);Shape cl=g.getClip();g.clipRect(x,y,w*I(c[16],0)/100,h);g.drawImage(pic(191),x,y,null);g.setClip(cl);}
    else if(t.startsWith("Progress")||t.startsWith("Slider")){boolean sl=t.startsWith("Slider");int v=I(c[16],0),mx=sl?I(c[19],100):100,mn=sl?I(c[20],0):0;int fw=(int)((double)(v-mn)/(mx-mn)*w);g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setColor(new Color(rgb(I(c[17],0))));int rr=Math.min(h,40);g.fillRoundRect(x,y,w,h,rr,rr);g.setColor(new Color(rgb(I(sl?c[21]:c[13],0))));g.fillRoundRect(x,y,fw,h,rr,rr);if(sl){g.setColor(new Color(rgb(I(c[13],0))));g.fillRect(x+fw-5,y,10,h);}}
    else if(t.startsWith("Type70")){g.setColor(M3.C2);g.fillRect(x,y,w,h);g.setColor(new Color(0x86AEDD));g.fillOval(x+w/4,y+h/4,w/2,h/2);}
    else if(t.startsWith("Gmov")){File f=new File(dir,"gmov_"+(w<30?1:w<60?6:3)+"_12.png");if(f.exists())g.drawImage(ImageIO.read(f),x,y,null);}
    if((t.startsWith("Text")||t.startsWith("Button")||t.startsWith("Number"))){if(sta==1&&t.startsWith("Text")){g.setColor(new Color(rgb(I(c[17],0))));if(h<4)g.fillRect(x,y,w,h);continue;}String s=t.startsWith("Number")?c[16]:c[12];if(s.length()>0)text(im,s,x,y,w,h,I(c[8],0),rgb(I(c[13],65535)),t.startsWith("Text")||t.startsWith("Number")?I(c[14],1):1,I(c[15],1),"1".equals(c[18]));}
    if(dbg){g.setColor(t.startsWith("Hotspot")?Color.GREEN:t.startsWith("Crop")||t.startsWith("Button")?Color.ORANGE:Color.MAGENTA);g.drawRect(x,y,w-1,h-1);}
   }
   int X=n%per*cw+4,Y=n/per*ch+14;G.drawImage(im,X,Y,(int)(272*S),(int)(480*S),null);G.setColor(Color.BLACK);G.setFont(new Font("Dialog",1,11));G.drawString(pg+" "+C.get(pg).get(0)[2],X,Y-3);if(a[3].endsWith("_.png"))ImageIO.write(im,"png",new File(a[3].replace("_.png","_"+pg+".png")));n++;
   for(String q:over)System.out.println(pg+": "+q);}
  ImageIO.write(O,"png",new File(a[3]));}
}
