import java.awt.*;import java.awt.font.*;import java.awt.geom.*;import java.awt.image.*;import java.io.*;
/** Rasterises Roboto into fixed-height cells: java FontDump.java ttf size cell baseline embolden codes.txt out.bin */
public class FontDump{
 public static void main(String[] a)throws Exception{
  Font f=Font.createFont(Font.TRUETYPE_FONT,new File(a[0])).deriveFont(Float.parseFloat(a[1]));
  int H=Integer.parseInt(a[2]);float base=Float.parseFloat(a[3]),em=Float.parseFloat(a[4]);
  int S=8;FontRenderContext frc=new FontRenderContext(null,true,true);
  try(BufferedReader r=new BufferedReader(new FileReader(a[5]));DataOutputStream o=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(a[6])))){
   String l;while((l=r.readLine())!=null){int c=Integer.parseInt(l.trim());if(!f.canDisplay(c))continue;
    GlyphVector g=f.createGlyphVector(frc,new String(Character.toChars(c)));
    int w=Math.max(1,Math.round(g.getGlyphMetrics(0).getAdvanceX()));
    double sh=(w-g.getGlyphMetrics(0).getAdvanceX())/2;
    BufferedImage b=new BufferedImage(w*S,H*S,BufferedImage.TYPE_BYTE_GRAY);Graphics2D q=b.createGraphics();
    q.scale(S,S);q.translate(sh,base);q.setColor(Color.WHITE);Shape s=g.getOutline();q.fill(s);
    if(em>0){q.setStroke(new BasicStroke(em,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));q.draw(s);}
    o.writeInt(c);o.writeInt(w);byte[] d=((DataBufferByte)b.getRaster().getDataBuffer()).getData();
    for(int x=0;x<w;x++)for(int y=H-1;y>=0;y--){int t=0;for(int j=0;j<S;j++)for(int i=0;i<S;i++)t+=d[(y*S+j)*w*S+x*S+i]&255;
     double v=t/(255.0*S*S);o.writeByte((int)Math.round(Math.pow(v,0.85)*7));}
   }}}
}
