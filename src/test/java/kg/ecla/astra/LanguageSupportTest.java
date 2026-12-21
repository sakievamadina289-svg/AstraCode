package kg.ecla.astra;

import kg.ecla.astra.editor.LanguageSupport;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class LanguageSupportTest {
    private List<String> options(int lang,String text){
        return new LanguageSupport(lang).suggest(text,text.length(),false).items().stream()
            .map(LanguageSupport.Item::template).toList();
    }
    @Test void completesStandardCalls(){
        assertTrue(options(0,"System.out.pr").contains("println(|)"));
        assertTrue(options(1,"pri").contains("print(|)"));
        assertTrue(options(2,"console.l").contains("log(|)"));
        assertTrue(options(3,"std::co").contains("cout"));
        assertTrue(options(4,"Console.Wr").contains("WriteLine(|)"));
        assertTrue(options(0,"Console.Wr").isEmpty());
        assertTrue(options(1,"values = [3, 4]\nvalues.ap").contains("append(|)"));
        assertTrue(options(0,"String course = \"Java\";\ncourse.sub").contains("substring(|)"));
        assertTrue(options(3,"std::vector<int> scores;\nscores.p").contains("push_back(|)"));
    }
    @Test void localNamesAndBoundaries(){
        for(int lang=0;lang<5;lang++){
            assertTrue(options(lang,"playerScore = 3\npla").contains("playerScore"));
            assertTrue(options(lang,"баллы = 1\nбал").contains("баллы"));
            assertTrue(options(lang,"\"pri").isEmpty());
            assertTrue(options(lang,(lang==1?"#":"//")+" pri").isEmpty());
            assertTrue(options(lang,"for").stream().anyMatch(v->v.contains("\n")));
        }
        assertTrue(options(1,"'''hello\npri").isEmpty());
        assertTrue(options(2,"/* foo\nconsole.l").isEmpty());
        assertTrue(options(2,"// foo\nconsole.l").contains("log(|)"));
        var x=new LanguageSupport(1).suggest("print",3,false);
        assertEquals(0,x.start());assertEquals(5,x.end());
    }
    @Test void stringsDoNotCreateFalseComments(){
        for(int lang=0;lang<5;lang++){
            var tokens=new LanguageSupport(lang).scan("if (x == 123) call(\"a\\\" // #\"); "+(lang==1?"#":"//")+" note");
            assertTrue(tokens.stream().map(LanguageSupport.Token::style).toList().containsAll(
                List.of("keyword","variable","number","function","string","comment")));
        }
    }
}
