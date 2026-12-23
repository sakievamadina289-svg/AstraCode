package kg.ecla.astra;

import javafx.scene.Node;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.animation.AnimationTimer;
import javax.imageio.*;
import javax.imageio.metadata.IIOMetadataNode;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.ArrayList;

/** Optional local demonstration captured from the JavaFX test account. */
final class MotionPreview extends AnimationTimer {
    private final ArrayList<WritableImage> frames=new ArrayList<>();
    private final Node view;
    private long last;
    private final javafx.scene.SnapshotParameters capture=new javafx.scene.SnapshotParameters();
    private final long interval;
    MotionPreview(Node view){this(view,1);}
    MotionPreview(Node view,double scale){
        this.view=view;
        interval=scale==1?20_000_000L:50_000_000L;
        capture.setTransform(javafx.scene.transform.Transform.scale(scale,scale));
        if("planSetup".equals(view.getId())){
            capture.setViewport(new javafx.geometry.Rectangle2D(view.getLayoutX()*scale,view.getLayoutY()*scale,820*scale,595*scale));
            capture.setFill(javafx.scene.paint.Color.web("#f6f7fb"));
        }
    }
    @Override public void handle(long now){
        if(now-last<interval)return;
        last=now;
        if(frames.size()<110)frames.add(view.snapshot(capture,null));
    }
    void save(){save("answer.gif");}
    void save(String filename){
        stop();
        if(frames.isEmpty())throw new AssertionError("No motion frames");
        var writer=ImageIO.getImageWritersByFormatName("gif").next();
        try(var out=ImageIO.createImageOutputStream(Path.of("target",filename).toFile())){
            writer.setOutput(out);writer.prepareWriteSequence(null);
            for(int i=0;i<frames.size();i++){
                var f=frames.get(i);
                int w=(int)f.getWidth(),h=(int)f.getHeight();
                int[] pixels=new int[w*h];
                f.getPixelReader().getPixels(0,0,w,h,PixelFormat.getIntArgbInstance(),pixels,0,w);
                var img=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
                img.setRGB(0,0,w,h,pixels,0,w);
                var metadata=writer.getDefaultImageMetadata(ImageTypeSpecifier.createFromRenderedImage(img),null);
                var format=metadata.getNativeMetadataFormatName();
                var root=(IIOMetadataNode)metadata.getAsTree(format);
                var control=(IIOMetadataNode)root.getElementsByTagName("GraphicControlExtension").item(0);
                control.setAttribute("delayTime",i==frames.size()-1?"135":""+Math.max(2,(filename.equals("navi-hop.gif")?170:filename.equals("routine.gif")?320:filename.equals("walkthrough.gif")?330:filename.equals("reward.gif")?275:filename.equals("tabs.gif")?200:95)/frames.size()));
                if(i==0){
                    var apps=new IIOMetadataNode("ApplicationExtensions");
                    var loop=new IIOMetadataNode("ApplicationExtension");
                    loop.setAttribute("applicationID","NETSCAPE");loop.setAttribute("authenticationCode","2.0");
                    loop.setUserObject(new byte[]{1,0,0});
                    apps.appendChild(loop);root.appendChild(apps);
                }
                metadata.setFromTree(format,root);
                writer.writeToSequence(new IIOImage(img,null,metadata),null);
            }
            writer.endWriteSequence();
        }catch(Exception e){throw new AssertionError(e);}
        finally{writer.dispose();}
    }
}
