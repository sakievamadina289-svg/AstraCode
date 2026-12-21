package kg.ecla.astra;

import kg.ecla.astra.model.Lesson;
import kg.ecla.astra.model.Walkthrough;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TraceTest {
    @Test void snapshotsAndNarrationCoverAllCourses(){
        for(boolean en:new boolean[]{true,false})for(int id=0;id<Lesson.TOTAL;id++){
            var lesson=new Lesson(id,en);
            if(lesson.workshop()){
                for(int variant=0;variant<3;variant++)check(Walkthrough.workshop(lesson,lesson.lab(variant)));
            }else for(int value=0;value<=8;value++){
                for(boolean practice:new boolean[]{false,true}){
                    var trace=Walkthrough.basic(lesson,practice,value);
                    check(trace);
                    assertEquals(trace.output(),trace.steps().getLast().values().get(lesson.name()));
                    assertEquals(""+lesson.initial(practice),trace.steps().getFirst().values().get(lesson.name()));
                }
            }
        }
    }
    private void check(Walkthrough trace){
        for(int i=0;i<trace.steps().size();i++){
            var frame=trace.steps().get(i);
            assertFalse(trace.explain(i).isBlank());
            assertNotEquals("}",trace.code().get(frame.line()).strip());
            if(trace.lesson().topic()!=3 && trace.lesson().topic()!=12)
                assertFalse(frame.values().isEmpty(),trace.lesson()+" "+frame);
        }
        assertTrue(trace.steps().getLast().detail().endsWith("→ "+trace.output()));
    }
    @Test void loopSnapshotsDoNotMutateAndRespectCounterScope(){
        for(int lang=0;lang<5;lang++){
            var l=new Lesson(Lesson.key(lang,8),false);
            var trace=Walkthrough.basic(l,false,3);
            assertEquals("1",trace.steps().getFirst().values().get("charge"));
            assertEquals("3",trace.steps().get(2).values().get("charge"));
            assertEquals("5",trace.steps().get(4).values().get("charge"));
            assertEquals("7",trace.output());
            assertEquals(lang==1?"2":null,trace.steps().getLast().values().get("i"));
            assertThrows(UnsupportedOperationException.class,()->trace.steps().get(1).values().clear());
            var skip=Walkthrough.basic(new Lesson(Lesson.key(lang,5),true),false,5);
            assertEquals(3,skip.steps().size());
            assertEquals("5",skip.output());
        }
    }
    @Test void copiesAndReferencesAreDifferent(){
        var copy=new Lesson(Lesson.key(3,24),false).lab(0).frames().getLast().values();
        var alias=new Lesson(Lesson.key(3,25),false).lab(0).frames().getLast().values();
        assertEquals("3",copy.get("a"));assertEquals("5",copy.get("b"));
        assertEquals("5",alias.get("a"));assertEquals("5",alias.get("b"));
    }
    @Test void stepsMatchEveryWorkshop(){
        for(boolean en:new boolean[]{true,false})for(int id=Lesson.LEGACY;id<Lesson.TOTAL;id++){
            for(int variant=0;variant<3;variant++){
                var w=new Lesson(id,en).lab(variant);
                var lines=w.example().lines().toList();
                for(var frame:w.frames()){
                    assertFalse(frame.detail().isBlank());
                    assertNotEquals("}",lines.get(frame.line()).strip());
                }
                assertEquals(lines.size()-1,w.frames().getLast().line());
                assertTrue(w.frames().getLast().detail().endsWith("→ "+w.output()));
            }
        }
    }
}
