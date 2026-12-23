package kg.ecla.astra;

import kg.ecla.astra.model.*;
import kg.ecla.astra.runner.LocalRunner;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VariableLabTest {
    @Test void rejectsConstantAndAcceptsDifferentAlgorithms(){
        for(int lang=0;lang<5;lang++){
            var lesson=new Lesson(Lesson.key(lang,1),false);
            for(boolean battery:new boolean[]{false,true}){
                var lab=new VariableLab(lesson,battery);
                assertFalse(lab.inputs().stream().allMatch(x->lab.accepts(x,battery?"75":"11")));
                assertTrue(lab.coins().contains("before = coins"));
                for(int start:lab.inputs()){
                    assertTrue(lab.first(start).contains("= "+start));
                    assertTrue(lab.accepts(start,""+(battery?start+15+20:start+5)));
                }
            }
        }
    }
    @Test void executeWithInstalledToolchains(){
        org.junit.jupiter.api.Assumptions.assumeTrue(Boolean.getBoolean("lab.execute"));
        for(int lang=0;lang<5;lang++){
            var l=new Lesson(Lesson.key(lang,1),true);
            for(boolean battery:new boolean[]{false,true}){
                var lab=new VariableLab(l,battery);
                var end=lang==1?"":";";
                String body=(battery?"charge += 15"+end+"\ncharge = charge + 20":"score = 5 + score")+end+"\n"+
                    l.code(false,2).lines().toList().getLast().replace("score",battery?"charge":"score");
                for(int start:lab.inputs()){
                    var result=new LocalRunner().run(lang,lab.program(start,body),"");
                    assertEquals(LocalRunner.State.OK,result.state(),l.language()+result.text());
                    assertTrue(lab.accepts(start,result.text()),result.text());
                }
            }
        }
    }
}
