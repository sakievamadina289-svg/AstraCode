package kg.ecla.astra.controller;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.util.Duration;
import static javafx.util.Duration.millis;

/** Effects never gate navigation or delay checking an answer. */
final class Motion {
    private static final Object EFFECT=new Object();
    private static final Interpolator OUT=Interpolator.SPLINE(.17,.86,.25,1);
    private Motion(){}
    private static void play(Node node,Timeline next){
        if(node.getProperties().put(EFFECT,next) instanceof Timeline previous){previous.jumpTo(previous.getTotalDuration());previous.stop();}
        next.setOnFinished(e->node.getProperties().remove(EFFECT,next));
        next.playFromStart();
    }
    static void destination(Node node,int direction,boolean enabled){
        if(!enabled)return;
        node.setTranslateX(direction*88);
        node.setOpacity(.08);
        var glide=Interpolator.SPLINE(.21,.62,.22,1);
        play(node,new Timeline(
            new KeyFrame(millis(265),new KeyValue(node.opacityProperty(),1,Interpolator.EASE_OUT)),
            new KeyFrame(millis(395),new KeyValue(node.translateXProperty(),0,glide))));
    }
    static void page(Node node,int direction,boolean enabled){
        if(node==null||!enabled||direction==0)return;
        node.setTranslateX(Math.signum(direction)*36);
        node.setOpacity(.28);
        play(node,new Timeline(
            new KeyFrame(millis(175),new KeyValue(node.opacityProperty(),1,OUT)),
            new KeyFrame(millis(315),new KeyValue(node.translateXProperty(),0,OUT))));
    }
    static void reveal(Node node,boolean enabled){
        if(node==null||!enabled)return;
        node.setOpacity(.12);
        node.setTranslateY(13);
        play(node,new Timeline(
            new KeyFrame(millis(195),new KeyValue(node.opacityProperty(),1,OUT)),
            new KeyFrame(millis(305),new KeyValue(node.translateYProperty(),0,OUT))));
    }
    static void shake(Node node,boolean enabled){
        if(!enabled)return;
        var sequence=new Timeline();
        double[] shake={0,-6,5,-3,2,0};
        for(int i=0;i<shake.length;i++)sequence.getKeyFrames().add(new KeyFrame(millis(i*47),
            new KeyValue(node.translateXProperty(),shake[i],Interpolator.EASE_BOTH)));
        play(node,sequence);
    }
    static void answer(Label message,boolean ok,boolean enabled){
        message.getStyleClass().removeAll("positive","retry");
        message.getStyleClass().add(ok?"positive":"retry");
        var sign=new Pane();sign.setMouseTransparent(true);
        sign.setMinSize(36,36);sign.setPrefSize(36,36);sign.setMaxSize(36,36);
        var tint=Color.web(ok?"#098566":"#bc522a");
        var disc=new Circle(18,18,15,tint);
        var ink=ok?new Polyline(10,18,16,24,26,12):new Polyline(18,10,18,19);
        ink.setStroke(Color.WHITE);ink.setStrokeLineCap(StrokeLineCap.ROUND);ink.setStrokeLineJoin(StrokeLineJoin.ROUND);
        ink.setStrokeWidth(3);ink.setFill(null);
        sign.getChildren().addAll(disc,ink);
        if(!ok)sign.getChildren().add(new Circle(18,25,1.8,Color.WHITE));
        message.setGraphic(sign);message.setGraphicTextGap(13);
        if(!enabled)return;
        reveal(message,true);
        ink.getStrokeDashArray().setAll(30d,30d);
        ink.setStrokeDashOffset(30);
        var anim=new Timeline(
            new KeyFrame(Duration.ZERO,new KeyValue(disc.scaleXProperty(),.45),new KeyValue(disc.scaleYProperty(),.45)),
            new KeyFrame(millis(165),new KeyValue(disc.scaleXProperty(),1.14,OUT),new KeyValue(disc.scaleYProperty(),1.14,OUT)),
            new KeyFrame(millis(310),new KeyValue(disc.scaleXProperty(),1),new KeyValue(disc.scaleYProperty(),1),
                new KeyValue(ink.strokeDashOffsetProperty(),0,Interpolator.EASE_BOTH)));
        if(ok)for(int i=0;i<10;i++){
            double angle=(i+.25)*Math.PI/5;
            var spark=new Rectangle(16,16,4,6);
            spark.setArcWidth(3);spark.setArcHeight(3);spark.setRotate(i*36);
            spark.setFill(Color.web(new String[]{"#43dca6","#6d91ff","#9b85ff"}[i%3]));
            spark.setOpacity(0);sign.getChildren().add(spark);
            int radius=i%2==0?32:26;
            anim.getKeyFrames().addAll(
                new KeyFrame(millis(110),new KeyValue(spark.translateXProperty(),12*Math.cos(angle)),new KeyValue(spark.translateYProperty(),12*Math.sin(angle))),
                new KeyFrame(millis(205),new KeyValue(spark.opacityProperty(),1)),
                new KeyFrame(millis(610+i*10),new KeyValue(spark.translateXProperty(),radius*Math.cos(angle),OUT),
                    new KeyValue(spark.translateYProperty(),radius*Math.sin(angle),OUT),new KeyValue(spark.opacityProperty(),0)));
        }
        if(!ok)shake(sign,true);
        anim.setOnFinished(e->{if(ok)sign.getChildren().remove(2,sign.getChildren().size());});
        anim.play();
    }
    static void reset(Label message){
        message.setGraphic(null);message.getStyleClass().removeAll("positive","retry");message.setText("");
    }
}
