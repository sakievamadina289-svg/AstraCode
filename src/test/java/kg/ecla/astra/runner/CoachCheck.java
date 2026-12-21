package kg.ecla.astra.runner;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CoachCheck {
    @Test void localAnswer() throws Exception {
        assertTrue(LocalCoach.ready());
        var reply=new LocalCoach().answer(false,"Python\nscore = 3\nprint(scor)","","Почему возникает NameError?",s->{});
        System.out.println(reply);
        assertTrue(reply.contains("scor"));
        assertTrue(reply.matches("(?s).*[а-яА-Я].*"));
        assertFalse(reply.contains("[end of text]"));
        assertFalse(reply.contains("<|im_start|>"));
    }
}
