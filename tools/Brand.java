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
            g.scale(size*6/128.0,size*6/128.0);
            var tile=new RoundRectangle2D.Double(0,0,128,128,64,64);
            g.setPaint(new GradientPaint(16,0,new Color(0x183876),88,124,new Color(0x060e29)));
            g.fill(tile);
            g.clip(tile);
            g.setPaint(new RadialGradientPaint(63,60,67,new float[]{0f,1f},
                new Color[]{new Color(0x374bd4),new Color(0x003545e7,true)}));
            g.fill(tile);
            var brace=new Path2D.Double();
            brace.moveTo(52,21);
            brace.curveTo(21,21,45,57,16,64);
            brace.curveTo(45,71,21,107,52,107);
            g.setStroke(new BasicStroke(13,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            g.setPaint(new GradientPaint(0,22,new Color(0xeaf8ff),0,107,new Color(0x78b5ff)));
            g.draw(brace);
            g.setPaint(new GradientPaint(0,22,new Color(0x93a8ff),0,107,new Color(0xeeeaff)));
            g.draw(new AffineTransform(-1,0,0,1,128,0).createTransformedShape(brace));
            // The elongated star follows the forward slash in a closing tag.
            var star=new Path2D.Double();
            star.moveTo(73,31);
            star.curveTo(70,56,72,59,88,64);
            star.curveTo(70,67,67,72,55,97);
            star.curveTo(58,72,56,69,40,64);
            star.curveTo(58,61,61,56,73,31);
            g.setPaint(new GradientPaint(72,42,new Color(0xbafff6),57,88,new Color(0x36f1ff)));
            g.fill(star);
            g.dispose();
            var out=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
            var draw=out.createGraphics();
            draw.drawImage(image.getScaledInstance(size,size,Image.SCALE_AREA_AVERAGING),0,0,null);
            draw.dispose();
            ImageIO.write(out,"png",Path.of("src/main/resources/icons/brand-"+size+".png").toFile());
        }
    }
}
