package kg.ecla.astra.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class ProfilePhotoTest {
    @Test void importCropsToCentreAndRejectsInvalidInput(@TempDir Path dir)throws Exception{
        var sample=new BufferedImage(600,300,BufferedImage.TYPE_INT_RGB);
        var graphics=sample.createGraphics();
        graphics.setColor(java.awt.Color.GREEN);
        graphics.fillRect(150,0,300,300);
        graphics.dispose();
        for(String format:new String[]{"jpg","png"}){
            var file=dir.resolve("sample."+format).toFile();
            ImageIO.write(sample,format,file);
            var bytes=ProfilePhoto.thumbnail(file);
            var result=ImageIO.read(new ByteArrayInputStream(bytes));
            assertEquals(256,result.getHeight());
            assertEquals(256,result.getWidth());
            assertTrue(new java.awt.Color(result.getRGB(10,10)).getGreen()>240);
            assertTrue(bytes.length<=300000);
        }
        var invalid=Files.writeString(dir.resolve("invalid.png"),"bad image");
        assertThrows(IOException.class,()->ProfilePhoto.thumbnail(invalid.toFile()));
    }
}
