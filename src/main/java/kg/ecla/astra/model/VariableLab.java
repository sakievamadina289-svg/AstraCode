package kg.ecla.astra.model;

import java.util.List;

/** The starting line belongs to the exercise. Only the learner's body is editable. */
public record VariableLab(Lesson lesson,boolean battery) {
    public List<Integer> inputs(){return List.of(battery?40:6,0,20);}
    public int expected(int start){return start+(battery?35:5);}
    public String first(int start){
        return lesson.code(false,2).lines().findFirst().orElseThrow()
            .replace("score",battery?"charge":"score").replace("3",Integer.toString(start));
    }
    public String program(int start,String body){return Workshop.wrap(lesson,first(start)+"\n"+body);}
    public boolean accepts(int start,String output){return output.strip().equals(""+expected(start));}
    public String goal(){
        if(battery)return lesson.en()?"Charge increases by 15, then by 20. Update charge twice and print the total.":
            "Заряд телефона вырос на 15, затем ещё на 20. Дважды обнови charge и выведи итог.";
        return lesson.en()?"Add 5 to the initial score and print the result.":"Прибавь 5 к начальному счёту score и выведи результат.";
    }
    public String coins(){
        String decl=lesson.course()==1?"":lesson.course()==2?"let ":"int ";
        String end=lesson.course()==1?"":";";
        String print=lesson.code(false,2).lines().toList().getLast();
        return decl+"coins = 4"+end+"\n"+decl+"before = coins"+end+"\ncoins += 6"+end+
            "\n"+print.replace("score","before")+"\n"+print.replace("score","coins");
    }
}
