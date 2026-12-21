package kg.ecla.astra.model;

import java.util.*;
import kg.ecla.astra.model.Workshop.Step;

/** The lesson's worked example. Values come from the authoring model, never from parsing the UI. */
public record Walkthrough(Lesson lesson,List<String> code,List<Step> steps,String output){
    public Walkthrough{
        code=List.copyOf(code);
        steps=List.copyOf(steps);
    }
    public static Walkthrough workshop(Lesson lesson,Workshop w){
        return new Walkthrough(lesson,w.example().lines().toList(),w.frames(),w.output());
    }
    public static Walkthrough basic(Lesson l,boolean practice,int value){
        var lines=l.code(practice,value).lines().toList();
        var steps=new ArrayList<Step>();
        var vars=new LinkedHashMap<String,String>();
        String name=l.name();
        int start=l.initial(practice),result=l.result(practice,value);
        vars.put(name,""+start);
        steps.add(new Step(0,name+" = "+start,vars));
        switch(l.topic()){
            case 0 -> {
                vars.put(name,""+result);
                steps.add(new Step(1,l.calculation(practice,value),vars));
            }
            case 1 -> {
                steps.add(new Step(1,start+" > "+value+" → "+(start>value),vars));
                if(start>value){
                    vars.put(name,""+result);
                    steps.add(new Step(2,start+" − 1 = "+result,vars));
                }
            }
            default -> {
                for(int i=0;i<value;i++){
                    vars.put("i",""+i);
                    steps.add(new Step(1,"i = "+i+"    ·    "+i+" < "+value,vars));
                    int before=start+2*i;
                    vars.put(name,""+(before+2));
                    steps.add(new Step(2,before+" + 2 = "+(before+2),vars));
                }
                if(l.course()!=1){
                    vars.put("i",""+value);
                    steps.add(new Step(1,value+" < "+value+" → false",vars));
                    vars.remove("i");
                }else steps.add(new Step(1,"range("+value+")",vars));
            }
        }
        steps.add(new Step(lines.size()-1,(l.en()?"Output → ":"Вывод → ")+result,vars));
        return new Walkthrough(l,lines,steps,""+result);
    }
    private String t(String ru,String en){return lesson.en()?en:ru;}
    public String explain(int index){
        var s=steps.get(index);
        if(index==steps.size()-1)return t("Показываем результат в консоли. На экране появится «"+output+"».",
            "Print the result to the console. You will see “"+output+"”.");
        int line=s.line(),topic=lesson.topic();
        if(topic>=16)return s.detail();
        String source=code.get(line).strip();
        var vars=s.values();
        if(source.startsWith("if ")||source.startsWith("if(")){
            boolean yes=steps.get(index+1).line()==line+1;
            return yes?t("Условие верно. Заходим внутрь if и выполняем следующую команду.",
                "The test is true. Enter the if block and run the next instruction."):
                t("Условие не выполнено. Пропускаем команду внутри if. Значения остаются прежними.",
                  "The test is false. Skip the instruction inside if. The values stay the same.");
        }
        if(source.startsWith("for ")){
            if(steps.get(index+1).line()==code.size()-1)return t("Повторений больше нет. Выходим из цикла.","No iterations remain. Leave the loop.");
            return t("Начинаем повторение №"+(Integer.parseInt(vars.get("i"))+1)+". Счётчик i начинается с нуля.",
                "Start iteration "+(Integer.parseInt(vars.get("i"))+1)+". The counter i starts at zero.");
        }
        if(topic==3)return t("Текст внутри кавычек передаём команде вывода. Сами кавычки на экран не попадут.",
            "Pass the text inside the quotes to the print command. The quotes will not appear.");
        if(topic==12)return switch(line){
            case 0->t("Переданное число внутри функции называется n.","Inside this function the input is called n.");
            case 1->t("Умножаем n на два и возвращаем ответ туда, где вызвали функцию.","Double n and send the result back to the caller.");
            default->vars.containsKey("result")?t("Записываем ответ функции в result. Локальное имя n больше не нужно.","Store the returned value in result. The local name n is now out of scope."):
                t("Передаём число в twice. Сейчас перейдём к телу функции.","Pass the number to twice. Follow the call into the function.");
        };
        if(source.contains("+=")){
            String name=source.split(" ")[0];
            String before=steps.get(index-1).values().get(name);
            String add=source.substring(source.indexOf("+=")+2).replace(";","").strip();
            return t("Берём прежнее значение "+name+" ("+before+"), прибавляем "+add+" и сохраняем "+vars.get(name)+" в той же переменной.",
                "Take the old "+name+" ("+before+"), add "+add+" and store "+vars.get(name)+" back in "+name+".");
        }
        if(source.contains("-="))return t("Скидка действует. Уменьшаем цену на единицу.","Apply the discount. Reduce the price by one.");
        if(source.contains("%"))return t("Делим на тройки. В rest записываем, сколько осталось без группы.","Make groups of three. Store the leftovers in rest.");
        if(topic==10 && line==1)return t("Берём элемент по индексу. Первый элемент имеет индекс 0.","Read the indexed item. The first item has index 0.");
        if(topic==13 && line==1)return t("Считаем все символы текста, включая пробелы.","Count every character, including spaces.");
        if(topic==4 && line==1)return t("Сначала умножаем pack на 2, затем прибавляем 1.","Double pack first, then add one.");
        if(topic==5 && line==3)return t("Из 50 вычитаем стоимость покупки. Остаток — сдача.","Subtract the cost from 50. The rest is your change.");
        if(source.contains("*"))return t("Умножаем цену на количество. Получаем общую стоимость.","Multiply the price by the quantity to find the total.");
        if(topic==7 && line==4)return t("Обе проверки пройдены. Единица означает, что вход разрешён.","Both checks passed. A one means entry is allowed.");
        if(topic==8 && line==4)return t("Действует скидка. Заменяем обычную цену на 6.","The discount applies. Replace the regular price with 6.");
        String name=new ArrayList<>(vars.keySet()).getLast();
        return t("Запоминаем "+vars.get(name)+" под именем "+name+". Дальше по этому имени можно получить значение.",
            "Store "+vars.get(name)+" under the name "+name+". Use this name to read it later.");
    }
}
