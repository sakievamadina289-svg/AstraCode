package kg.ecla.astra.controller;

import javafx.animation.*;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/** Both strokes use the same local centre, independent of the arc bounds. */
final class GoalRing extends Pane {
    GoalRing(long done,int goal,boolean motion){
        this(done,goal,motion,20);
    }
    GoalRing(long done,long goal,boolean motion,double size){
        setMinSize(size,size);setPrefSize(size,size);setMaxSize(size,size);
        double center=size/2,radius=center-(size>30?5:2);
        var track=new Circle(center,center,radius);
        track.getStyleClass().add("rim");
        getChildren().add(track);
        if(done<=0 || goal<=0)return;
        double angle=-360*Math.min(1,done/(double)goal);
        var arc=new Arc(center,center,radius,radius,90,angle);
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
