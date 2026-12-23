package kg.ecla.astra.controller;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import static javafx.util.Duration.millis;

/** Takeoff, arc and landing on the course map.
 * The cat's resting layout is always the destination, even during a resize. */
final class TrailJump {
    private static final Interpolator SOFT=Interpolator.EASE_BOTH;
    private static final Interpolator RISE=Interpolator.SPLINE(.2,.65,.45,1);
    private TrailJump(){}

    static void hop(Timeline time,Navi cat,double dx,double dy,double lift){
        var phase=new javafx.beans.property.SimpleDoubleProperty();
        cat.setTranslateX(dx);cat.setTranslateY(dy);
        phase.addListener((o,a,b)->{
            double t=b.doubleValue(),u=t*t*(3-2*t);
            double arc=4*t*(1-t);
            cat.setTranslateX(dx*(1-u));
            // Peak early so the arc still lifts when a chapter boundary adds distance.
            double rise=Math.max(lift,Math.abs(dy)*.24);
            cat.setTranslateY(dy*(1-u)-rise*arc*arc*(1-t)*2.4);
            cat.setRotate(-Math.signum(dx)*5*arc);
        });
        time.getKeyFrames().addAll(
            new KeyFrame(millis(390),new KeyValue(phase,0)),
            new KeyFrame(millis(1210),new KeyValue(phase,1,Interpolator.LINEAR)));
    }

    static void light(Timeline time,StackPane coin,StackPane disc,double radius){
        var check=disc.getChildren().getLast();
        var ring=new Circle(radius,Color.TRANSPARENT);
        ring.setStroke(Color.web("#36dbab"));ring.setStrokeWidth(2);
        ring.setMouseTransparent(true);
        coin.getChildren().addFirst(ring);
        var glow=new DropShadow(0,Color.web("#31e9af",.85));
        disc.setEffect(glow);
        var cover=new Circle(radius,Color.web("#24578e"));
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
