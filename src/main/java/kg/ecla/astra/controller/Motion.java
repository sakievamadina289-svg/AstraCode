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
    private static final Interpolator GLIDE=Interpolator.SPLINE(.22,.55,.18,1);
    private static final Interpolator OUT=Interpolator.SPLINE(.17,.86,.25,1);
    private Motion(){}
    private static void play(Node node,Timeline next){
        if(node.getProperties().put(EFFECT,next) instanceof Timeline previous){previous.jumpTo(previous.getTotalDuration());previous.stop();}
        next.setOnFinished(e->node.getProperties().remove(EFFECT,next));
        next.playFromStart();
    }
    /** Keep the outgoing view at its laid-out size until the new one takes over.
     * No snapshots or CSS/layout work on every frame. Only the new view accepts input. */
    static final class Pages extends AnimationTimer {
        private Pane host;
        private Node outgoing,incoming;
        private long last;
        private double elapsed,startX,startOpacity,distance;
        void show(Pane host,Node next,int direction,double scrollOffset){
            stop();
            if(outgoing!=null){
                // If another click arrives before the new page is visible, keep the
                // dominant layer instead of fading from a nearly empty viewport.
                if(direction!=0 && incoming.getOpacity()<outgoing.getOpacity()){
                    host.getChildren().remove(incoming);
                    scrollOffset=0;
                }else host.getChildren().remove(outgoing);
            }
            outgoing=null;incoming=null;
            if(direction==0 || host.getChildren().isEmpty() || host.getScene()==null){
                host.getChildren().setAll(next);
                return;
            }
            this.host=host;
            outgoing=host.getChildren().getFirst();
            incoming=next;
            startX=outgoing.getTranslateX();
            startOpacity=outgoing.getOpacity();
            outgoing.setManaged(false);
            outgoing.setMouseTransparent(true);
            outgoing.setDisable(true);
            outgoing.setCache(true);
            outgoing.setCacheHint(javafx.scene.CacheHint.SPEED);
            if(scrollOffset>0)outgoing.setTranslateY(-scrollOffset);
            distance=direction*Math.clamp(host.getWidth()*.065,40,96);
            incoming.setTranslateX(distance);
            incoming.setOpacity(0);
            host.getChildren().add(0,incoming);
            elapsed=0;last=0;
            start();
        }
        @Override public void handle(long now){
            if(host.getScene()==null || incoming.getParent()!=host){finish();return;}
            if(last==0){last=now;return;}
            elapsed+=Math.min(32,(now-last)*1e-6);
            last=now;
            double travel=GLIDE.interpolate(0d,1d,Math.min(1,elapsed/390));
            double fade=Interpolator.EASE_BOTH.interpolate(0d,1d,Math.min(1,elapsed/205));
            outgoing.setOpacity(startOpacity*(1-fade));
            outgoing.setTranslateX(startX-distance*.55*travel);
            incoming.setTranslateX(distance*(1-travel));
            incoming.setOpacity(Interpolator.EASE_BOTH.interpolate(0d,1d,Math.min(1,elapsed/245)));
            if(elapsed>=390)finish();
        }
        private void finish(){
            stop();
            host.getChildren().remove(outgoing);
            incoming.setTranslateX(0);incoming.setOpacity(1);
            incoming=null;outgoing=null;
        }
    }
    static void page(Node node,int direction,boolean enabled){
        if(node==null||!enabled||direction==0)return;
        node.setTranslateX(Math.signum(direction)*58);
        node.setOpacity(.08);
        play(node,new Timeline(
            new KeyFrame(millis(255),new KeyValue(node.opacityProperty(),1,Interpolator.EASE_BOTH)),
            new KeyFrame(millis(380),new KeyValue(node.translateXProperty(),0,GLIDE))));
    }
    static void lesson(Pane body,int direction){
        var panels=body.getChildren();
        for(int i=0;i<panels.size();i++){
            Node panel=panels.get(i);
            int order=direction>0?i:panels.size()-1-i;
            panel.setTranslateX(Math.signum(direction)*42);
            panel.setTranslateY(6);
            panel.setOpacity(.08);
            var slide=new Timeline(
                new KeyFrame(millis(235),new KeyValue(panel.opacityProperty(),1,Interpolator.EASE_BOTH)),
                new KeyFrame(millis(365),new KeyValue(panel.translateXProperty(),0,GLIDE),
                    new KeyValue(panel.translateYProperty(),0,GLIDE)));
            slide.setDelay(millis(55*order));
            play(panel,slide);
        }
    }
    static void number(Node node,int direction){
        if(node==null)return;
        double step=Math.signum(direction);
        play(node,new Timeline(
            new KeyFrame(millis(0),new KeyValue(node.translateYProperty(),9*step),new KeyValue(node.opacityProperty(),.3)),
            new KeyFrame(millis(140),new KeyValue(node.translateYProperty(),-1.4*step,OUT),new KeyValue(node.opacityProperty(),1,OUT)),
            new KeyFrame(millis(250),new KeyValue(node.translateYProperty(),0,Interpolator.EASE_BOTH))));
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
    static void withNavi(Label message,boolean ok,boolean enabled){
        answer(message,ok,enabled);
        var badge=message.getGraphic();
        message.setGraphic(null);
        badge.setScaleX(.62);badge.setScaleY(.62);
        badge.setTranslateX(10);badge.setTranslateY(5);
        var mascot=new Navi(enabled);
        mascot.setPrefSize(91,74);
        mascot.react(ok);
        var portrait=new javafx.scene.layout.StackPane(mascot,badge);
        portrait.setMinSize(91,74);portrait.setMaxSize(91,74);
        portrait.setMouseTransparent(true);
        javafx.scene.layout.StackPane.setAlignment(badge,javafx.geometry.Pos.BOTTOM_RIGHT);
        message.setGraphic(portrait);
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
            spark.setFill(Color.web(new String[]{"#43dca6","#508dcc","#a2d2ff"}[i%3]));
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
