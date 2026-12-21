package kg.ecla.astra;

import kg.ecla.astra.model.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CoursePathTest {
    @Test void staysWithSelectedLanguage(){
        var date=LocalDate.of(2026,12,18);
        var solved=new Progress(1,1,date.toString(),false,false);
        var miss=new Progress(1,0,null,false,true);
        var history=new HashMap<Integer,Progress>();
        history.put(0,miss);
        for(int i=0;i<32;i++)history.put(Lesson.key(1,i),solved);
        int last=Lesson.key(1,31);
        assertEquals(last,CoursePath.resume(last,history));
        assertTrue(CoursePath.due(1,history,Map.of(),date).isEmpty());
        var due=CoursePath.due(1,history,Map.of(),date.plusDays(1));
        assertEquals(3,due.size());
        assertEquals(Lesson.key(1,0),due.getFirst());
        assertFalse(due.contains(0));
        var r=new CoursePath.Review(date,0);
        for(int n:new int[]{3,7,14,14}){
            r=r.answer(true,date);assertEquals(date.plusDays(n),r.due());
        }
        assertEquals(date.plusDays(1),r.answer(false,date).due());
    }
    @Test void chapterChangesKeepOldIdentities(){
        for(int c=0;c<5;c++){
            assertEquals(15+c*13+2,Lesson.key(c,4));
            assertEquals(c*3+1,Lesson.key(c,5));
            assertEquals(15+c*13+10,Lesson.key(c,15));
            for(int chapter=0;chapter<Lesson.STAGES;chapter++){
                for(int p=Lesson.start(chapter);p<Lesson.start(chapter+1);p++){
                    var lesson=new Lesson(Lesson.key(c,p),false);
                    assertEquals(chapter,lesson.stage());
                    assertEquals(p==Lesson.start(chapter+1)-1,lesson.project());
                }
            }
        }
    }
    @Test void everyLessonHasBothPrompts(){
        for(int i=0;i<Lesson.TOTAL;i++){
            var ru=Recall.forUnit(new Lesson(i,false));
            var en=Recall.forUnit(new Lesson(i,true));
            assertNotEquals(ru.question(),en.question());
            for(var q:List.of(ru,en)){
                assertFalse(q.reason().isEmpty());
                assertNotEquals(q.answer(),q.other());
            }
        }
    }
}
