package kg.ecla.astra;

import kg.ecla.astra.model.Lesson;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TraceTest {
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
