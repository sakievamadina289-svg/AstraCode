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
            g.setColor(new Color(0x0b1b3a));
            g.fillRoundRect(0,0,128,128,64,64);
            g.setColor(new Color(0xf5f9ff));
            var bracket=new Polygon(new int[]{48,24,24,15,15,24,24,48,48,31,31,48},
                                    new int[]{24,24,36,36,80,80,92,92,80,80,38,38},12);
            g.fill(bracket);
            g.fill(new AffineTransform(-1,0,0,1,128,0).createTransformedShape(bracket));
            g.fillRect(43,49,13,18);
            g.fillRect(72,49,13,18);
            g.setColor(new Color(0x82c1ff));
            g.fillRect(52,82,24,12);
            g.dispose();
            var out=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);
            var draw=out.createGraphics();
            draw.drawImage(image.getScaledInstance(size,size,Image.SCALE_AREA_AVERAGING),0,0,null);
            draw.dispose();
            ImageIO.write(out,"png",Path.of("src/main/resources/icons/brand-"+size+".png").toFile());
        }
    }
}
