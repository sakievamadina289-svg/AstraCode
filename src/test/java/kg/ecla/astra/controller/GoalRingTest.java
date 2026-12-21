package kg.ecla.astra.controller;

import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GoalRingTest {
    @Test void emptyGoalHasNoRoundCap(){
        assertEquals(1,new GoalRing(0,3,false).getChildren().size());
    }

    @Test void strokesRemainConcentricAtEveryGoalSetting(){
        for(int goal:new int[]{1,3,5,10})for(int done=1;done<=goal+1;done++){
            var ring=new GoalRing(done,goal,false);
            ring.resize(20,20);ring.layout();
            var track=(Circle)ring.getChildren().getFirst();
            var arc=(Arc)ring.getChildren().getLast();
            assertEquals(track.localToParent(track.getCenterX(),track.getCenterY()),
                arc.localToParent(arc.getCenterX(),arc.getCenterY()));
            assertEquals(track.getRadius(),arc.getRadiusX());
            assertEquals(track.getRadius(),arc.getRadiusY());
            assertEquals(-360d*Math.min(done,goal)/goal,arc.getLength(),1e-6);
        }
    }
}
