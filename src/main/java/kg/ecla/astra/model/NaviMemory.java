package kg.ecla.astra.model;

/** One summary per lesson and activity. No typed answers, source or chat. */
public record NaviMemory(int lesson,Activity activity,Kind kind,int part,int repeats,boolean resolved) {
    public enum Activity { PRACTICE, WRITING, RECALL, GUIDED }
    public enum Kind { START, TWICE, CONDITION, LOOP_SHORT, LOOP_LONG, BLANK, OUTPUT, CONCEPT, STATEMENT }
    public static Kind prediction(Lesson l,int selected){
        return switch(l.topic()){
            case 0 -> selected==l.initial(true)?Kind.START:Kind.TWICE;
            case 1 -> Kind.CONDITION;
            case 2 -> selected<l.answer()?Kind.LOOP_SHORT:Kind.LOOP_LONG;
            default -> throw new IllegalArgumentException();
        };
    }
    private String text(boolean en,String ru,String english){return en?english:ru;}
    public String focus(boolean en){
        return switch(kind){
            case START -> text(en,"начальный счёт и его изменение","starting score and update");
            case TWICE -> text(en,"сколько раз прибавляется бонус","number of bonus updates");
            case CONDITION -> text(en,"условие скидки","discount condition");
            case LOOP_SHORT,LOOP_LONG -> text(en,"границы цикла","loop boundaries");
            case STATEMENT -> text(en,"команда №","statement #")+part;
            case BLANK -> text(en,"пропуск №","blank #")+part;
            case OUTPUT -> text(en,"вывод программы","program output");
            case CONCEPT -> text(en,"проверка понимания","concept check");
        };
    }
    public String question(boolean en){
        return switch(kind){
            case START -> text(en,"Это начальный счёт. Какая строка меняет score до вывода?","That is the starting score. Which line changes score before printing?");
            case TWICE -> text(en,"Сколько раз программа доходит до += перед выводом?","How many times does execution reach += before printing?");
            case CONDITION -> text(en,"Подставь цену вместо price. Условие истинно? Какая строка тогда выполнится?","Substitute the starting value for price. Is the condition true? Which line runs next?");
            case LOOP_SHORT -> text(en,"Выпиши значения i с нуля. Сколько раз ты проходишь через строку с +=?","List i starting at zero. How many times do you reach +=?");
            case LOOP_LONG -> text(en,"Проверь верхнюю границу. При каком i цикл уже остановится?","Check the upper bound. At which i does the loop stop?");
            case STATEMENT -> text(en,"Какую задачу решает команда №"+part+"? Назови действие словами, затем запиши его кодом.","What should statement #"+part+" do? Say it in words before writing code.");
            case BLANK -> text(en,"Посмотри на пропуск №"+part+". Что уже известно к этой строке? Какое действие здесь нужно?",
                "Look at blank #"+part+". What do you know at this point? What operation do you need?");
            case OUTPUT -> text(en,"Найди команду вывода. Что хранится в переменных прямо перед ней?",
                "Find the output statement. What do the variables hold just before it?");
            case CONCEPT -> text(en,"Какая команда определяет результат? Что изменится, если поменять входные данные?",
                "Which statement determines the result? What would change with different input?");
        };
    }
    public Recall checkpoint(Lesson unit){
        boolean en=unit.en();
        return switch(kind){
            case START,TWICE -> en
                ?new Recall("A jar holds 12 coins. You add 3 once. How many coins are there now?","15","12","Adding coins changes the amount already in the jar. Reading the amount changes nothing.")
                :new Recall("В копилке 12 монет. Добавили ещё 3 один раз. Сколько монет теперь в копилке?","15","12","Добавление меняет сумму в копилке. Когда мы просто смотрим на сумму, она не меняется.");
            case CONDITION -> en
                ?new Recall("A door opens for height > 120. Will it open at 120?","No","Yes","Greater than excludes equality. Check the comparison before changing the value.")
                :new Recall("Дверь открывается при росте > 120. Откроется ли она при росте 120?","Нет","Да","Знак > исключает равенство. Сначала проверь условие, затем реши, выполнять ли действие.");
            case LOOP_SHORT,LOOP_LONG -> en
                ?new Recall("Start at 0. Take one step while i < 2, increasing i by 1. Which values start a step?","0, 1","1, 2","Zero passes the test. At 2 the test fails before the next step.")
                :new Recall("Начни с i = 0. Пока i < 2, делай шаг и увеличивай i на 1. При каких i начнётся шаг?","0, 1","1, 2","Ноль проходит проверку. Когда i становится равным 2, проверка останавливает цикл до следующего шага.");
            default -> Recall.forUnit(unit);
        };
    }
    public String summary(boolean en){
        if(resolved)return text(en,"Уже получилось! Для закрепления вспомни, как работает этот шаг — ","You worked this out! Revisit this step — ")+focus(en)+".";
        if(repeats>1)return text(en,"Здесь уже было несколько попыток. Возьмём один шаг — ","After a few attempts, focus on one step — ")+focus(en)+".";
        return text(en,"В прошлый раз трудность вызвал этот шаг — ","Last time the tricky step was ")+focus(en)+".";
    }
}
