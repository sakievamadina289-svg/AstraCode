package kg.ecla.astra;

import kg.ecla.astra.model.*;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MilestonesTest {
    @Test void countsFirstSolvesAndPrioritizesUnresolvedMistakes(){
        var day=LocalDate.of(2026,12,20);
        var history=Map.of(
            Lesson.key(0,4),new Progress(4,3,day.toString(),false,false),
            0,new Progress(3,1,day.toString(),true,true),
            1,new Progress(1,1,day.minusDays(1).toString(),false,false),
            2,new Progress(4,0,null,false,true));
        var m=Milestones.from(history,day);
        assertEquals(30,m.xp());
        assertEquals(1,m.projects());
        assertEquals(List.of(2,0),m.review());
        assertEquals(2,m.streak());
        assertEquals(2,Milestones.from(history,day.plusDays(1)).streak());
        assertEquals(0,Milestones.from(history,day.plusDays(2)).streak());
    }
}
