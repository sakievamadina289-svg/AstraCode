package kg.ecla.astra;

import kg.ecla.astra.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WritingLessonTest {
    @Test void everyLineInBothLanguages(){
        for(int id=0;id<Lesson.TOTAL;id++)for(int variant=0;variant<3;variant++){
            var ru=new WritingLesson(new Lesson(id,false),variant);
            var en=new WritingLesson(new Lesson(id,true),variant);
            assertEquals(ru.source(),en.source());
            assertEquals(ru.source().lines().toList(),ru.lines().stream().map(WritingLesson.Line::code).toList());
            assertFalse(ru.exercises().isEmpty());
            for(int i=0;i<ru.lines().size();i++){
                var line=ru.lines().get(i);
                assertFalse(line.why().isBlank());
                if(line.exercise())assertFalse(ru.values(i).isBlank());
                assertNotEquals(line.why(),en.lines().get(i).why());
                assertTrue(line.matches(line.code().strip()));
                assertFalse(line.matches(""));
            }
            assertTrue(ru.accepts(en.output()+"\r\n"));
            assertFalse(ru.accepts("wrong"));
        }
    }
    @Test void explainRepeatedAndSkippedLines(){
        for(int c=0;c<5;c++){
            var loop=new WritingLesson(new Lesson(Lesson.key(c,8),false),2);
            var price=new WritingLesson(new Lesson(Lesson.key(c,5),false),2);
            for(int i=0;i<loop.lines().size();i++)if(loop.lines().get(i).code().contains("charge +="))
                assertEquals(4,loop.values(i).lines().count());
            for(int i=0;i<price.lines().size();i++)if(price.lines().get(i).code().contains("price -="))
                assertTrue(price.values(i).contains("пропущена"));
        }
    }
    @Test void spacesInTextMatter(){
        var text=new WritingLesson(new Lesson(Lesson.key(1,13),false),2);
        assertFalse(text.exercises().getFirst().matches("word = \"AB\""));
        assertTrue(text.exercises().getFirst().matches("word=\"A B\""));
    }
}
