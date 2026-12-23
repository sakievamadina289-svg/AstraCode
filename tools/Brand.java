import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Rebuild the single AstraCode mark at native Windows icon sizes. */
class Brand {
    public static void main(String[] args)throws Exception{
        for(int size:new int[]{16,24,32,48,64,128,256,512}){
            var image=new BufferedImage(size*6,size*6,BufferedImage.TYPE_INT_ARGB);
            var g=image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.scale(size*6/100.0,size*6/100.0);
            g.setPaint(new GradientPaint(16,0,new Color(0x476aff),84,100,new Color(0x1c35bd)));
            g.fill(new RoundRectangle2D.Double(0,0,100,100,44,44));
            var path=new Path2D.Double();
            path.moveTo(10,80);path.lineTo(39,21);path.quadTo(42,15,49,15);
            path.lineTo(59,15);path.lineTo(87,73);path.quadTo(90,80,83,80);
            path.lineTo(72,80);path.lineTo(50,34);path.lineTo(28,80);path.closePath();
            g.setColor(Color.WHITE);g.fill(path);
            g.setColor(new Color(0x80ffe5));
            g.fill(new RoundRectangle2D.Double(39,68,22,12,3,3));
            g.dispose();
            var out=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
            var draw=out.createGraphics();
            draw.drawImage(image.getScaledInstance(size,size,Image.SCALE_AREA_AVERAGING),0,0,null);
            draw.dispose();
            ImageIO.write(out,"png",Path.of("src/main/resources/icons/brand-"+size+".png").toFile());
        }
    }
}
