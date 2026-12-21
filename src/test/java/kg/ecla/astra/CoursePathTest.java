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
