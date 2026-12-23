package kg.ecla.astra;

import kg.ecla.astra.model.*;
import static kg.ecla.astra.model.DailyFocus.Action.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.*;

class DailyFocusTest {
    private final LocalDate now=LocalDate.of(2026,12,24);
    private final StudyPlan plan=new StudyPlan(0,0,14,now,10);
    private final int first=Lesson.key(0,0),next=Lesson.key(0,1);
    private final Progress solved=new Progress(1,1,now.minusDays(1).toString(),false,false);
    @Test void streakCountsPracticeAndAllowsTodayToBeUnfinished(){
        assertEquals(0,DailyFocus.streak(Set.of(),now));
        assertEquals(0,DailyFocus.streak(Set.of(now.minusDays(2)),now));
        assertEquals(2,DailyFocus.streak(Set.of(now.minusDays(1),now.minusDays(2)),now));
        assertEquals(2,DailyFocus.streak(Set.of(now,now.minusDays(1),now.minusDays(3)),now));
    }
    @Test void pendingThenMistakesThenDueThenNext(){
        var log=Map.of(first,solved);
        var practice=Map.of(next,new AdaptivePractice(false,0));
        var errors=List.of(new NaviMemory(next,NaviMemory.Activity.PRACTICE,NaviMemory.Kind.START,0,1,false));
        assertEquals(FINISH,DailyFocus.choose(plan,log,practice,errors,Map.of(),now).action());
        assertEquals(REPAIR,DailyFocus.choose(plan,log,Map.of(),errors,Map.of(),now).action());
        assertEquals(REVIEW,DailyFocus.choose(plan,log,Map.of(),List.of(),Map.of(),now).action());
        var reviewed=Map.of(first,new CoursePath.Review(now,0).answer(true,now));
        var suggestion=DailyFocus.choose(plan,log,Map.of(),List.of(),reviewed,now);
        assertEquals(NEXT,suggestion.action());assertEquals(next,suggestion.key());
    }
    @Test void ignoresOtherCoursesAndResolvedMistakes(){
        var other=Lesson.key(1,0);
        var errors=List.of(new NaviMemory(other,NaviMemory.Activity.RECALL,NaviMemory.Kind.CONCEPT,0,8,false),
            new NaviMemory(first,NaviMemory.Activity.WRITING,NaviMemory.Kind.OUTPUT,0,2,true));
        var suggestion=DailyFocus.choose(plan,Map.of(other,solved),Map.of(other,new AdaptivePractice(true,0)),errors,Map.of(),now);
        assertEquals(NEXT,suggestion.action());assertEquals(first,suggestion.key());
    }
    @Test void courseCompletionOffersFinalChallenge(){
        var log=new HashMap<Integer,Progress>();
        for(int i=0;i<Lesson.SIZE;i++)log.put(Lesson.key(0,i),new Progress(1,1,now.toString(),false,false));
        assertEquals(CHALLENGE,DailyFocus.choose(plan,log,Map.of(),List.of(),Map.of(),now).action());
    }
}
