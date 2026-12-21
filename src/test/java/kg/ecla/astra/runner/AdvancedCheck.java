package kg.ecla.astra.runner;

import kg.ecla.astra.model.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AdvancedCheck {
    @Test void checkFinalTasks(){
        for(int c=0;c<5;c++){
            var lab=new FinalLab(c,false);
            var source=lab.starter().replace("return 0"+(c==1?"":";"),lab.solution());
            var result=new LocalRunner(20).run(c,lab.tested(source),"");
            assertEquals(LocalRunner.State.OK,result.state(),result.text());
            assertEquals(3,lab.passed(result.text()),result.text());
            assertNotEquals(3,lab.passed("0\\n0\\n0"));
        }
    }
    @Test void allAdvancedExamples(){
        for(int c=0;c<5;c++){
            var suite=new StringBuilder();
            var expected=new ArrayList<String>();
            for(int pos=16;pos<Lesson.SIZE;pos++)for(int v=0;v<3;v++){
                var lab=new Lesson(Lesson.key(c,pos),true).lab(v);
                if(c!=1)suite.append("{\n");
                suite.append(lab.example()).append("\n");
                if(c==3)suite.append("std::cout << '\\n';\n");
                if(c!=1)suite.append("}\n");
                expected.add(lab.output());
            }
            var l=new Lesson(Lesson.key(c,16),true);
            var run=new LocalRunner(30).run(c,Workshop.wrap(l,suite.toString()),"");
            assertEquals(LocalRunner.State.OK,run.state(),run.text());
            assertEquals(expected,run.text().lines().toList(),l.language());
        }
    }
}
