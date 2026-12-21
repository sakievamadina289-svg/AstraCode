package kg.ecla.astra.runner;

import kg.ecla.astra.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Explicit integration run on Windows with all five toolchains. */
class WritingCheck {
    @Test void executeAllIndependentExamples(){
        for(int i=0;i<Lesson.TOTAL;i++){
            var l=new Lesson(Lesson.ordered(i),false);
            var task=new WritingLesson(l,2);
            var result=new LocalRunner().run(l.course(),task.source(),"");
            String info=l.language()+" / "+l.title()+" "+result;
            assertEquals(LocalRunner.State.OK,result.state(),info);
            assertTrue(task.accepts(result.text()),info);
        }
    }
}
