package kg.ecla.astra.runner;

import kg.ecla.astra.model.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class AdaptiveCheck {
    @Test void runBothExamplesForEveryLesson(){
        for(int c=0;c<5;c++){
            var suite=new StringBuilder();
            var expected=new ArrayList<String>();
            for(int pos=0;pos<Lesson.SIZE;pos++)for(int variant=0;variant<2;variant++){
                var lesson=new Lesson(Lesson.key(c,pos),true);
                var example=new AdaptivePractice(false,variant).example(lesson);
                if(lesson.topic()==12){
                    var result=new LocalRunner(30).run(c,Workshop.wrap(lesson,example.code()),"");
                    assertEquals(LocalRunner.State.OK,result.state(),result.text());
                    assertTrue(example.accepts(result.text()),lesson.language());
                    continue;
                }
                if(c!=1)suite.append("{\n");
                suite.append(example.code()).append("\n");
                if(c==3)suite.append("std::cout << '\\n';\n");
                if(c!=1)suite.append("}\n");
                expected.add(example.output());
            }
            var l=new Lesson(Lesson.key(c,16),true);
            var run=new LocalRunner(30).run(c,Workshop.wrap(l,suite.toString()),"");
            assertEquals(LocalRunner.State.OK,run.state(),run.text());
            assertEquals(expected,run.text().lines().toList(),l.language());
        }
    }
}
