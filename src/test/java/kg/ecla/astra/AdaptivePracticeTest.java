package kg.ecla.astra;

import kg.ecla.astra.model.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AdaptivePracticeTest {
    @Test void firstTryAndPreviouslyCompletedLessonsAreNotDelayed(){
        assertNull(AdaptivePractice.afterCorrection(0,Progress.EMPTY,List.of()));
        assertNull(AdaptivePractice.afterCorrection(0,new Progress(5,2,"2026-12-01",false,true),List.of()));
        var other=new NaviMemory(3,NaviMemory.Activity.GUIDED,NaviMemory.Kind.STATEMENT,1,4,true);
        assertNull(AdaptivePractice.afterCorrection(0,Progress.EMPTY,List.of(other)));
    }
    @Test void difficultyChangesWithEvidence(){
        var once=AdaptivePractice.afterCorrection(0,new Progress(1,0,null,false,true),List.of());
        assertFalse(once.concept());
        assertNull(once.next(true));
        var again=once.next(false);
        assertTrue(again.concept());
        assertFalse(again.next(true).concept());
        assertNotEquals(once.example(new Lesson(0,false)),again.next(true).example(new Lesson(0,false)));
        var guided=new NaviMemory(0,NaviMemory.Activity.GUIDED,NaviMemory.Kind.STATEMENT,1,2,true);
        assertTrue(AdaptivePractice.afterCorrection(0,Progress.EMPTY,List.of(guided)).concept());
        assertTrue(AdaptivePractice.afterCorrection(0,new Progress(2,0,null,false,true),List.of()).concept());
    }
    @Test void examplesInBothLanguagesCoverEveryUnit(){
        for(boolean en:new boolean[]{false,true})for(int i=0;i<Lesson.TOTAL;i++){
            var l=new Lesson(i,en);
            var a=new AdaptivePractice(false,0).example(l);
            var b=new AdaptivePractice(false,1).example(l);
            String label=l.language()+" "+l.title();
            assertNotEquals(a.code(),b.code(),label);
            for(var x:List.of(a,b)){
                assertFalse(x.code().contains("【"),label);
                assertFalse(x.output().isBlank(),label);
                assertFalse(x.output().contains("\n"),label);
                assertTrue(x.accepts(" "+x.output()+" "),label);
                assertFalse(x.accepts(""),label);
                assertNotEquals(l.workshop()?l.lab(1).example():l.code(true,l.parameter()),x.code(),label);
            }
        }
    }
}
