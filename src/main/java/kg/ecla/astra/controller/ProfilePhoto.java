package kg.ecla.astra.controller;

import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.util.Locale;
import javax.imageio.ImageIO;
import javafx.scene.Node;
import javafx.scene.image.*;
import javafx.scene.shape.Circle;

final class ProfilePhoto {
    private ProfilePhoto(){}

    // Keep a square thumbnail only. No path, original file or camera metadata.
    static byte[] thumbnail(File file)throws IOException{
        if(Files.size(file.toPath())>15*1024*1024)throw new IOException();
        try(var input=ImageIO.createImageInputStream(file)){
            if(input==null)throw new IOException();
            var readers=ImageIO.getImageReaders(input);
            if(!readers.hasNext())throw new IOException();
            var reader=readers.next();
            try{
                if(!java.util.Set.of("jpeg","png").contains(reader.getFormatName().toLowerCase(Locale.ROOT)))
                    throw new IOException();
                reader.setInput(input,true,true);
                int w=reader.getWidth(0),h=reader.getHeight(0),side=Math.min(w,h);
                if(side<1||(long)w*h>65000000)throw new IOException();
                var settings=reader.getDefaultReadParam();
                settings.setSourceRegion(new Rectangle((w-side)/2,(h-side)/2,side,side));
                int sample=Math.max(1,side/512);
                settings.setSourceSubsampling(sample,sample,0,0);
                var image=reader.read(0,settings);
                var small=new BufferedImage(256,256,BufferedImage.TYPE_INT_ARGB);
                var g=small.createGraphics();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g.drawImage(image,0,0,256,256,null);g.dispose();
                var bytes=new ByteArrayOutputStream();
                ImageIO.write(small,"png",bytes);
                return bytes.toByteArray();
            }finally{reader.dispose();}
        }
    }

    static Node avatar(String name,byte[] bytes,int size){
        if(bytes!=null){
            var image=new Image(new ByteArrayInputStream(bytes),256,256,true,true);
            if(!image.isError()){
                var view=new ImageView(image);
                view.setFitWidth(size);view.setFitHeight(size);view.setSmooth(true);
                view.setClip(new Circle(size/2d,size/2d,size/2d));
                return view;
            }
        }
        var initial=Ui.label(name.substring(0,name.offsetByCodePoints(0,1)).toUpperCase(Locale.ROOT),"monogram");
        initial.setStyle("-fx-font-size:"+size*.4+"px;");
        initial.setMinSize(size,size);initial.setMaxSize(size,size);
        initial.setAlignment(javafx.geometry.Pos.CENTER);
        return initial;
    }
}
