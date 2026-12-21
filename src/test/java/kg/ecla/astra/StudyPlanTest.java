package kg.ecla.astra;

import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import kg.ecla.astra.model.*;
import static org.junit.jupiter.api.Assertions.*;

class StudyPlanTest {
    private final LocalDate date=LocalDate.of(2026,12,21);
    @Test void routesAndGoals(){
        for(int c=0;c<5;c++)for(int l=0;l<3;l++)for(int days:StudyPlan.DURATIONS){
            var plan=new StudyPlan(c,l,days,date);
            var history=new HashMap<Integer,Progress>();
            assertEquals(new int[]{32,24,8}[l],plan.length());
            assertEquals(plan.length(),plan.remaining(history));
            assertEquals(days,plan.daysLeft(date));
            assertEquals(1,plan.daysLeft(plan.deadline()));
            int goal=plan.target(history,date);
            history.put(Lesson.key((c+1)%5,25),new Progress(1,1,date.toString(),false,false));
            assertEquals(0,plan.today(history,date));
            history.put(plan.next(history),new Progress(1,1,date.toString(),false,false));
            assertEquals(goal,plan.target(history,date));
            assertEquals(plan.first()+1,new Lesson(plan.next(history),true).position());
            assertEquals(plan.length()-1,plan.target(history,plan.deadline()));
            assertEquals(1,plan.target(history,plan.deadline().plusDays(1)));
        }
    }
    @Test void reviewDaysAndDeadlines(){
        var p=new StudyPlan(1,2,30,date);
        var history=Map.of(p.next(Map.of()),new Progress(1,1,date.toString(),false,false));
        assertEquals(0,p.target(history,date.plusDays(1)));
        assertEquals(1,p.target(history,date.plusDays(3)));
        assertNull(p.chapterDate(0,history));
        assertFalse(p.chapterDate(7,history).isAfter(p.deadline()));
    }
    @Test void recommendations(){
        assertEquals(0,StudyPlan.recommend(0));assertEquals(0,StudyPlan.recommend(1));
        assertEquals(1,StudyPlan.recommend(2));assertEquals(2,StudyPlan.recommend(3));
    }
}
