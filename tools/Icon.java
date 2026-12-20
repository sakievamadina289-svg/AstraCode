import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.*;
import java.nio.file.*;
import java.io.*;
import javax.imageio.ImageIO;

/** Draw the AstraCode monogram and wrap its PNG in a Windows ICO container. */
class Icon {
    public static void main(String[] args)throws Exception{
        var image=new BufferedImage(256,256,BufferedImage.TYPE_INT_ARGB);
        var g=image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x101c32));g.fillRoundRect(0,0,256,256,62,62);
        g.setColor(Color.WHITE);g.setStroke(new BasicStroke(25,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.drawPolyline(new int[]{54,128,202},new int[]{193,53,193},3);
        g.setColor(new Color(0x89b8ff));g.drawLine(112,170,171,144);g.dispose();
        var png=new ByteArrayOutputStream();ImageIO.write(image,"png",png);
        var icon=ByteBuffer.allocate(22+png.size()).order(ByteOrder.LITTLE_ENDIAN);
        icon.putShort((short)0).putShort((short)1).putShort((short)1).putInt(0);
        icon.putShort((short)1).putShort((short)32).putInt(png.size()).putInt(22).put(png.toByteArray());
        Files.write(Path.of("target/astracode.ico"),icon.array());
    }
}
