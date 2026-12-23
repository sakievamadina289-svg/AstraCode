package kg.ecla.astra.controller;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import static javafx.util.Duration.millis;

/** Shared takeoff, arc and landing for the small reward and the full course map.
 * The cat's resting layout is always the destination, even during a resize. */
final class TrailJump {
    private static final Interpolator SOFT=Interpolator.EASE_BOTH;
    private static final Interpolator RISE=Interpolator.SPLINE(.2,.65,.45,1);
    private static final Interpolator FALL=Interpolator.SPLINE(.55,0,.8,.35);
    private TrailJump(){}

    static void hop(Timeline time,Navi cat,double dx,double dy,double lift){
        double tilt=dx>0?-1:1;
        pose(time,0,cat,dx,dy,0,1,1,SOFT);
        pose(time,425,cat,dx,dy,0,1,1,SOFT);
        pose(time,560,cat,dx,dy+5,-4*tilt,1.07,.89,SOFT);
        pose(time,835,cat,dx*.58,Math.min(dy,0)-lift,7*tilt,.97,1.04,RISE);
        pose(time,1190,cat,0,4,0,1.09,.9,FALL);
        pose(time,1310,cat,0,-3,0,.98,1.04,SOFT);
        pose(time,1480,cat,0,0,0,1,1,SOFT);
        time.getKeyFrames().add(new KeyFrame(millis(1180),e->cat.celebrate()));
    }
    private static void pose(Timeline time,int ms,Node n,double x,double y,double angle,double sx,double sy,Interpolator ease){
        time.getKeyFrames().add(new KeyFrame(millis(ms),
            new KeyValue(n.translateXProperty(),x,Interpolator.LINEAR),
            new KeyValue(n.translateYProperty(),y,ease),
            new KeyValue(n.rotateProperty(),angle,SOFT),
            new KeyValue(n.scaleXProperty(),sx,SOFT),new KeyValue(n.scaleYProperty(),sy,SOFT)));
    }

    static void light(Timeline time,StackPane coin,StackPane disc,double radius){
        var check=disc.getChildren().getLast();
        var ring=new Circle(radius,Color.TRANSPARENT);
        ring.setStroke(Color.web("#36dbab"));ring.setStrokeWidth(2);
        ring.setMouseTransparent(true);
        coin.getChildren().addFirst(ring);
        var glow=new DropShadow(0,Color.web("#31e9af",.85));
        disc.setEffect(glow);
        var cover=new Circle(radius,Color.web("#506cf3"));
        cover.setTranslateY(-1);
        cover.setMouseTransparent(true);
        coin.getChildren().add(cover);
        var tick=new Polyline(-12,0,-4,8,13,-9);
        tick.setStroke(Color.WHITE);tick.setStrokeWidth(5);
        tick.setStrokeLineCap(StrokeLineCap.ROUND);tick.setStrokeLineJoin(StrokeLineJoin.ROUND);
        tick.setFill(null);tick.getStrokeDashArray().setAll(40d,40d);tick.setStrokeDashOffset(40);
        tick.setTranslateY(-2);tick.setScaleX(radius/31);tick.setScaleY(radius/31);
        tick.setOpacity(0);tick.setMouseTransparent(true);coin.getChildren().add(tick);
        check.setOpacity(0);
        time.getKeyFrames().addAll(
            new KeyFrame(millis(255),new KeyValue(tick.opacityProperty(),0),new KeyValue(cover.opacityProperty(),1),new KeyValue(ring.opacityProperty(),0),
                new KeyValue(glow.radiusProperty(),0),new KeyValue(disc.scaleXProperty(),.9),new KeyValue(disc.scaleYProperty(),.9)),
            new KeyFrame(millis(480),new KeyValue(cover.opacityProperty(),0),new KeyValue(ring.opacityProperty(),.94),
                new KeyValue(ring.radiusProperty(),radius),new KeyValue(glow.radiusProperty(),28),
                new KeyValue(disc.scaleXProperty(),1.13),new KeyValue(disc.scaleYProperty(),1.13),
                new KeyValue(tick.strokeDashOffsetProperty(),40),new KeyValue(tick.opacityProperty(),1)),
            new KeyFrame(millis(780),new KeyValue(tick.strokeDashOffsetProperty(),0,SOFT),
                new KeyValue(disc.scaleXProperty(),1,SOFT),new KeyValue(disc.scaleYProperty(),1,SOFT)),
            new KeyFrame(millis(840),new KeyValue(check.opacityProperty(),0),new KeyValue(tick.opacityProperty(),1)),
            new KeyFrame(millis(980),new KeyValue(check.opacityProperty(),1),new KeyValue(tick.opacityProperty(),0)),
            new KeyFrame(millis(1130),new KeyValue(ring.radiusProperty(),radius*1.53,RISE),
                new KeyValue(ring.opacityProperty(),0),new KeyValue(glow.radiusProperty(),0)));
        time.getKeyFrames().add(new KeyFrame(millis(1140),e->{
            coin.getChildren().removeAll(cover,tick,ring);disc.setEffect(null);
        }));
    }
}
