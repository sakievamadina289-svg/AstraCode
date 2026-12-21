package kg.ecla.astra.model;

import java.util.*;

/** Explains authored programs only, including the language-specific entry point. */
public final class WritingLesson {
    public record Line(String code,String why,boolean exercise) {
        public boolean matches(String typed){
            return tokens(code).equals(tokens(typed));
        }
        private static List<String> tokens(String s){
            var pattern=java.util.regex.Pattern.compile("\"[^\"]*\"|\\w+|>=|==|\\+=|-=|\\+\\+|&&|::|<<|\\S");
            return pattern.matcher(s).results().map(m->m.group()).toList();
        }
    }
    private final Lesson lesson;
    private final String task,source,output;
    private final List<Line> lines=new ArrayList<>();
    private final List<String> values=new ArrayList<>();
    public String values(int index){return values.get(index);}
    public String task(){return task;}
    public String source(){return source;}
    public String output(){return output;}
    public List<Line> lines(){return List.copyOf(lines);}
    public List<Line> exercises(){return lines.stream().filter(Line::exercise).toList();}
    public boolean accepts(String text){return output.equals(text.strip());}
    private String t(String ru,String en){return lesson.en()?en:ru;}

    public WritingLesson(Lesson l,int variant){
        lesson=l;
        if(variant<0||variant>2)throw new IllegalArgumentException();
        String body;
        Specialization deep=null;
        var frames=new ArrayList<Workshop.Step>();
        if(l.workshop()){
            Workshop w=l.lab(variant);
            deep=w.courseUnit();body=w.example();output=w.output();frames.addAll(w.frames());
            task=w.goal()+switch(l.topic()){
                case 7 -> "  age = "+new int[]{15,16,18}[variant]+", card = "+new int[]{1,1,0}[variant]+t(" (1 — есть пропуск)."," (1 means a valid pass).");
                case 8 -> "  age = "+new int[]{11,12,17}[variant]+", tickets = "+new int[]{2,3,1}[variant]+".";
                case 10 -> "  [8, 5, 9]";
                case 11 -> "  [5, 7, "+new int[]{4,0,7}[variant]+"]";
                case 13 -> "  «"+List.of("Navi","Hi","A B").get(variant)+"»";
                case 14 -> "  [4, 5, 7]";
                case 15 -> "  [5, 2, 9, 6]";
                default -> "";
            };
        }else{
            boolean practice=variant!=0;
            int x=l.initial(practice);
            int p=variant!=2?l.parameter():switch(l.topic()){case 0->5;case 1->x;default->4;};
            body=l.code(practice,p);
            output=""+l.result(practice,p);
            frames.add(new Workshop.Step(0,l.name()+" = "+x));
            if(l.topic()==0)frames.add(new Workshop.Step(1,l.calculation(practice,p)));
            if(l.topic()==1){
                frames.add(new Workshop.Step(1,x+" > "+p+" → "+(x>p)));
                if(x>p)frames.add(new Workshop.Step(2,"price    "+x+" → "+(x-1)));
            }
            if(l.topic()==2)for(int i=0;i<p;i++){
                frames.add(new Workshop.Step(1,"i = "+i));
                frames.add(new Workshop.Step(2,"charge    "+(x+2*i)+" → "+(x+2*i+2)));
            }
            frames.add(new Workshop.Step((int)body.lines().count()-1,t("Вывод → ","Output → ")+output));
            task=switch(l.topic()){
                case 0->t("Начни со score = "+x+". Прибавь "+p+" и выведи новый счёт.",
                    "Start with score = "+x+". Add "+p+" and print the new score.");
                case 1->t("Цена равна "+x+". Уменьши её на 1, только если она больше "+p+". Выведи цену.",
                    "The price is "+x+". Subtract 1 only if it exceeds "+p+". Print the price.");
                default->t("Начальный заряд "+x+". Повтори прибавление 2 в цикле "+p+" раз. Выведи заряд после цикла.",
                    "Start at "+x+" units of charge. Use a loop to add 2 each time for "+p+" rounds. Print the final charge.");
            };
        }
        source=Workshop.wrap(l,body);
        var core=new ArrayDeque<>(body.lines().toList());
        var blocks=new ArrayDeque<String>();
        int bodyIndex=0;
        for(String line:source.lines().toList()){
            String s=line.strip();
            boolean inBody=!core.isEmpty()&&s.equals(core.peek().strip());
            if(inBody)core.remove();
            String why;
            if(s.equals("}"))why=blocks.pop();
            else{
                why=inBody?(deep==null?explain(s):deep.lines.get(bodyIndex).why()):wrapper(s);
                if(s.endsWith("{"))blocks.push(end(s));
            }
            boolean exercise=inBody&&!s.equals("}");
            var changes=new StringJoiner("\n");
            if(inBody){
                for(var f:frames)if(f.line()==bodyIndex)changes.add(f.detail());
                if(exercise&&changes.length()==0)changes.add(t("Условие ложно. Эта строка пропущена.",
                    "The condition is false. This line is skipped."));
                bodyIndex++;
            }
            values.add(changes.toString());
            lines.add(new Line(line,why,exercise));
        }
        if(!core.isEmpty()||!blocks.isEmpty())throw new IllegalStateException("Unmatched lesson structure "+l.id());
    }
    private String wrapper(String s){
        if(s.startsWith("import java.util"))return t("Подключи коллекции и другие инструменты java.util. Можно убрать импорт, если они не нужны.","Import collections and other java.util utilities. Omit this if unused.");
        if(s.contains("Collections.Generic"))return t("Здесь объявлены List и Dictionary для хранения данных.","This namespace supplies List and Dictionary for storing data.");
        if(s.contains("System.Linq"))return t("Здесь находятся методы для отбора, сортировки и подсчёта элементов.","This namespace supplies methods for filtering, ordering and counting items.");
        if(s.startsWith("#include")&&!s.contains("iostream")&&!s.contains("<string>")){
            String lib=s.substring(10,s.length()-1);
            return switch(lib){
                case "vector"->t("vector хранит последовательность, размер которой может меняться.","vector stores a sequence whose size can change.");
                case "algorithm"->t("Здесь определены сортировка и поиск по диапазону.","This header defines algorithms for sorting and searching a range.");
                case "numeric"->t("Подключи accumulate для накопления суммы.","Include accumulate for summing values.");
                case "set"->t("set хранит уникальные элементы.","set stores unique items.");
                default->t("map связывает ключи со значениями.","map associates keys with values.");
            };
        }
        if(s.contains("iostream"))return t("Подключаем поток вывода. Благодаря этому C++ знает, что такое std::cout.","Include the output stream so C++ knows what std::cout means.");
        if(s.contains("<string>"))return t("Подключаем тип std::string для текста. Если в примере только числа, эту строку можно убрать.","Include std::string for text. You can omit this line in number-only examples.");
        if(s.startsWith("using "))return t("Подключаем имена из System. Теперь можно писать Console вместо System.Console.","Bring names from System into scope so we can write Console instead of System.Console.");
        if(s.contains("class "))return t("Класс объединяет команды программы. Внутри него будет точка старта и, если нужно, другие методы.","The class groups our program. It will hold the entry point and any helper methods.");
        if(s.startsWith("int main"))return t("C++ начинает выполнение здесь. В конце main программа автоматически сообщит об успехе, если дойдёт до конца.","C++ starts here. Reaching the end of main automatically reports success.");
        if(s.contains("void "))return t("Отсюда начинается выполнение. static позволяет вызвать метод без создания объекта, void означает, что он не возвращает значение.",
            "Execution starts here. static lets the program call the method without creating an object. void means it returns no value.")+
            (lesson.course()==0?t(" args хранит аргументы запуска."," args holds launch arguments."):"");
        throw new IllegalArgumentException(s);
    }
    private String end(String start){
        if(start.startsWith("if"))return t("Здесь заканчивается условие. Следующая команда вне блока выполнится при любом результате проверки.","The conditional block ends. The next statement outside runs either way.");
        if(start.startsWith("for"))return t("Один проход завершён. Увеличиваем i и проверяем, нужен ли ещё один проход.","One pass ends. Increase i and check whether another pass is needed.");
        if(start.contains("twice"))return t("Здесь заканчивается описание twice. Оно сработает при вызове функции.","This closes the definition of twice. It runs when called.");
        if(start.contains("class "))return t("Закрываем класс. Все его методы уже описаны.","Close the class after all its methods.");
        return t("Здесь заканчивается основной метод программы.","The entry point ends here.");
    }
    private String explain(String s){
        boolean py=lesson.course()==1;
        if(s.startsWith("print(")||s.startsWith("System.")||s.startsWith("Console.")||s.startsWith("console.")||s.startsWith("std::cout")){
            String value=s.startsWith("std::")?s.substring(s.indexOf("<<")+2,s.length()-1).strip():s.substring(s.indexOf('(')+1,s.lastIndexOf(')'));
            String command=List.of("System.out.println","print","console.log","std::cout","Console.WriteLine").get(lesson.course());
            return command+t(" выводит данные на экран. "," sends output to the screen. ")+(value.startsWith("\"")?t("Покажи текст "+value+". Кавычки отделяют текст от команд и на экран не попадают.",
                "Display "+value+". Quotes mark the text and stay off the screen."):
                t("Покажи текущее значение "+value+". Без кавычек компьютер ищет, что хранится под этим именем.",
                "Display the current value of "+value+". Without quotes, the computer looks up that name."))+
                (lesson.course()==3?t(" Знак << направляет его в консоль."," << sends it to the console."):"");
        }
        if(s.startsWith("for ")){
            int n=Integer.parseInt(s.replaceFirst(py?".*range\\(" : ".*i < ","").split("\\D")[0]);
            return t("Число повторений — "+n+". Счётчик i пройдёт от 0 до "+(n-1)+". ",
                "Repeat "+n+" times. The counter i runs from 0 to "+(n-1)+". ")+
                (py?t("range исключает верхнюю границу. Отступ показывает, что повторять.","range excludes its upper bound. Indentation marks what repeats."):
                t("После каждого прохода i++ добавит единицу. Проверка i < "+n+" остановит цикл.","After each pass i++ adds one. The test i < "+n+" stops the loop."));
        }
        if(s.startsWith("if ")){
            String test=py?s.substring(3,s.length()-1):s.substring(4,s.lastIndexOf(')'));
            return t("Проверь "+test+". ","Test "+test+". ")+switch(lesson.topic()){
                case 1->t("При равенстве скидки нет. Знак > требует строго большей цены.","Equality gives no discount. > means strictly greater.");
                case 7->t("Для входа нужны и возраст от 16 лет, и пропуск. Двойное == сравнивает значения.","Entry requires both age 16 or above and a pass. Double == compares values.");
                case 8->t("При возрасте ровно 12 лет оставь обычную цену.","At exactly 12 keep the regular price.");
                default->t("Сравни с порогом только текущий элемент. "+(test.contains(">=")?"Равенство подходит.":"Равенство не подходит."),
                    "Compare only the current item with the threshold. "+(test.contains(">=")?"Equality counts.":"Equality does not count."));
            }+(py?t(" Выполни строку с отступом только при верном условии."," Run the indented line only when true."):"");
        }
        if(s.contains("twice(")&&!s.contains("="))return t("Опиши функцию twice с параметром n. Число попадёт в n при вызове. Пока вычисления нет.","Define twice with parameter n. It receives a number when called. No calculation happens yet.");
        if(s.startsWith("return"))return t("Умножь n на 2 и верни число туда, где вызвали twice. Вывод будет отдельно.","Multiply n by 2 and return it to the caller. Printing happens separately.");
        if(s.contains(" += ")||s.contains(" -= ")){
            String name=s.split(" ")[0],amount=s.substring(s.indexOf('=')+1).replace(";","").strip();
            return switch(lesson.topic()){
                case 1->t("Уменьши price на 1. Сохрани новую цену под тем же именем.","Subtract 1 from price and store the result under the same name.");
                case 9->t("Добавь к pages номер дня. Он равен i + 1, ведь первый день имеет индекс 0.","Add the day number to pages. It is i + 1 because the first index is 0.");
                case 11->t("Прибавь к minutes минуты за этот день. data[i] даёт значение, i задаёт позицию.","Add this day’s minutes to minutes. data[i] is the value, i is its position.");
                case 14->t("Прибавь к count единицу за подходящую оценку. Так мы считаем количество оценок.","Add one to count per qualifying grade to count the matches.");
                default->t("Прибавь "+amount+" к прежнему значению "+name+". Оператор += сохраняет новую сумму в "+name+".",
                    "Add "+amount+" to the previous value of "+name+". The += operator stores the sum back in "+name+".");
            };
        }

        String[] parts=s.replace(";","").split(" = ",2);
        String name=parts[0].replace("[]","").strip().replaceFirst("^.* ","");
        String expr=parts[1];
        if(expr.startsWith("[")||expr.startsWith("{"))
            return t("Собери значения "+expr+" под именем "+name+". У первого элемента индекс 0, у второго 1.",
                "Group "+expr+" under the name "+name+". The first index is 0 and the second is 1.");
        if(name.equals("ok"))return expr.equals("0")?
            t("Начни с ok = 0. По умолчанию вход закрыт.","Start with ok = 0. Entry is denied by default."):
            t("Сохрани 1 в ok. Эта строка достигается только при выполнении обоих условий.","Store 1 in ok. This line runs only when both tests pass.");
        if(name.equals("price")&&lesson.topic()==8&&expr.equals("6"))
            return t("Замени обычную цену на детскую, 6. Это цена одного билета.","Change the regular price to 6 for a child. This is the price per ticket.");
        if(expr.equals("0"))return t("Заведи "+name+" со значением 0 до цикла. Внутри цикла начальное значение стирало бы накопленную сумму.",
            "Set "+name+" to 0 before the loop. Inside the loop this would erase earlier contributions.");
        return switch(name){
            case "cost"->t("Умножь цену price на количество qty. Сохрани стоимость всех покупок в cost.","Multiply price by qty. Store the cost of all items in cost.");
            case "change"->t("Вычти cost из 50. Оставшуюся сумму сохрани в change.","Subtract cost from 50. Save the money left in change.");
            case "total"->lesson.topic()==4?t("Удвой pack, затем прибавь одну наклейку. Умножение выполняется первым. Сохрани итог в total.",
                "Double pack, then add one sticker. Multiplication comes first. Store the answer in total."):
                t("Умножь выбранную цену price на количество tickets. Запиши сумму в total.","Multiply the chosen price by tickets. Store the amount in total.");
            case "rest"->t("Раздай candy поровну на троих. Оператор % оставляет в rest только остаток.","Share candy among three people. Use % to store just the remainder in rest.");
            case "item"->t("Возьми элемент "+expr+" и сохрани его в item. В скобках указана позиция при счёте с нуля.",
                "Read "+expr+" into item. The brackets hold a position counted from zero.");
            case "result"->t("Вызови "+expr+". Число перейдёт в n, а возвращённое значение запишется в result.",
                "Call "+expr+". The number goes into n and the returned value is stored in result.");
            case "size"->t("С помощью "+expr+" посчитай символы, включая пробелы. Сохрани длину в size.",
                "Use "+expr+" to count characters including spaces. Store the length in size.");
            default->t("Сохрани "+expr+" под именем "+name+". Когда понадобится это значение, обратись к нему по имени.",
                "Store "+expr+" under the name "+name+". Refer to it later using that name.")+
                (s.startsWith("int ")?t(" int означает целое число."," int means a whole number."):
                s.startsWith("let ")?t(" let объявляет переменную."," let declares a variable."):
                py?t(" В Python имя появляется при первом присваивании."," Python creates the name on first assignment."):"");
        };
    }
}
