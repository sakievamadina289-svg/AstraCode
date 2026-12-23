package kg.ecla.astra;
import kg.ecla.astra.model.Explanation;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
class ExplanationTest {
    @Test void asksForReasonRatherThanGrading(){
        assertTrue(Explanation.ask("12","",false).contains("шаг"));
        assertTrue(Explanation.ask("I read this value","",true).contains("because"));
        assertTrue(Explanation.ask("Each item changes","each item",true).contains("input"));
    }
}
