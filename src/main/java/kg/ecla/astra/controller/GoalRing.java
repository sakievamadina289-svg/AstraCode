package kg.ecla.astra.controller;

import javafx.animation.*;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/** Both strokes use the same local centre, independent of the arc bounds. */
final class GoalRing extends Pane {
    GoalRing(long done,int goal,boolean motion){
        setMinSize(20,20);setPrefSize(20,20);setMaxSize(20,20);
        var track=new Circle(10,10,8);
        track.getStyleClass().add("rim");
        getChildren().add(track);
        if(done<=0 || goal<=0)return;
        double angle=-360*Math.min(1,done/(double)goal);
        var arc=new Arc(10,10,8,8,90,angle);
        arc.getStyleClass().add("goalRing");
        getChildren().add(arc);
        if(motion){
            arc.setLength(0);
            var draw=new Timeline(new KeyFrame(Duration.millis(640),
                new KeyValue(arc.lengthProperty(),angle,Interpolator.SPLINE(.3,0,.15,1))));
            sceneProperty().addListener((o,before,after)->{
                if(after==null)draw.stop();else draw.playFromStart();
            });
        }
    }
}
