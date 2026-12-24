package kg.ecla.astra.model;

import java.util.List;
import java.util.ArrayList;

/** Keep legacy IDs stable even when a new lesson precedes an existing one. */
public record Lesson(int id,boolean en) {
    public static final List<String> LANGUAGES=List.of("Java","Python","JavaScript","C++","C#");
    private static final List<Integer> ORDER=List.of(
        3,0,4,6,5,  1,7,8,  2,9,10,11,  12,14,15,  13,16,17,18,19,
        20,21,22,23,  24,25,26,27,  28,29,30,31);
    private static final int[] BOUNDS={0,5,8,12,15,20,24,28,32};
    public static final int STAGES=BOUNDS.length-1;
    public static int start(int stage){return BOUNDS[stage];}
    public int stage(){
        int index=0;
        while(position()>=start(index+1))index++;
        return index;
    }
    public static final int SIZE=32, TOTAL=SIZE*LANGUAGES.size(), LEGACY=15, ORIGINAL=80;
    public boolean advanced(){return id>=ORIGINAL;}
    public Lesson {if(id<0||id>=TOTAL)throw new IllegalArgumentException("Unknown lesson");}
    public int course(){return advanced()?(id-ORIGINAL)/16:id<LEGACY?id/3:(id-LEGACY)/13;}
    public int topic(){return advanced()?16+(id-ORIGINAL)%16:id<LEGACY?id%3:3+(id-LEGACY)%13;}
    public int position(){return ORDER.indexOf(topic());}
    public boolean workshop(){return id>=LEGACY;}
    public boolean project(){return position()+1==start(stage()+1);}
    public static int key(int course,int position){
        if(course<0||course>=LANGUAGES.size()||position<0||position>=SIZE)throw new IllegalArgumentException();
        int topic=ORDER.get(position);
        if(topic>=16)return ORIGINAL+course*16+topic-16;
        return topic<3?course*3+topic:LEGACY+course*13+topic-3;
    }
    public static int ordered(int index){return key(index/SIZE,index%SIZE);}
    public Workshop lab(int variant){return new Workshop(this,variant);}
    public String language(){return LANGUAGES.get(course());}
    private String t(String ru,String english){return en?english:ru;}
    public String title(){if(workshop())return lab(0).title();return switch(topic()){
        case 0 -> t("Переменные","Variables");
        case 1 -> t("Условия","Conditions");
        default -> t("Циклы","Loops");
    };}
    public String question(){if(workshop())return lab(0).goal();return switch(topic()){
        case 0 -> t("Как обновить счёт игрока и сохранить новое значение?","How do you update a player’s score?");
        case 1 -> t("Когда заказ получит скидку?","When does an order qualify for a discount?");
        default -> t("Как повторить действие, записав его один раз?","How can one line run several times?");
    };}
    public String theory(){return switch(topic()){
        case 0 -> t("Переменная — это имя для значения. В начале score хранит 3. Запись score += 2 означает score = score + 2. Сначала считаем сумму, потом заменяем прежнее значение. На экране появится 5.",
            "A variable names a value. At first score holds 3. Writing score += 2 means score = score + 2. Calculate the sum, then replace the old value. The program prints 5.");
        case 1 -> t("Условие if решает, выполнять ли команду. Цена 5 больше порога 3, поэтому мы вычитаем 1. При равенстве строгое сравнение > ложно, и цена останется прежней.",
            "An if statement decides whether a command runs. The price 5 exceeds 3, so we subtract 1. Equal values fail the strict > comparison and the price stays unchanged.");
        default -> t("Цикл for повторяет команду. Счётчик i принимает значения 0, 1 и 2. На каждом шаге заряд растёт на 2. Начинаем с 1 и получаем 3, 5, затем 7. При i = 3 повторения заканчиваются.",
            "A for loop repeats a command. The counter i takes the values 0, 1 and 2. Charge increases by 2 each time. Starting at 1, we get 3, 5 and 7. The loop ends before a fourth step.");
    };}
    public String syntax(){return switch(course()){
        case 0 -> t("int хранит целые числа. System.out.println выводит значение и переводит строку.","int stores whole numbers. System.out.println prints a value and ends the line.");
        case 1 -> t("В Python не пишут int перед именем. Отступы показывают, какие команды входят в блок.","Python infers the type. Indentation determines which statements belong to a block.");
        case 2 -> t("let позволяет присваивать новое значение. console.log выводит его в консоль.","let allows reassignment. console.log prints to the console.");
        case 3 -> t("В C++ оператор << передаёт значение в поток вывода std::cout.","In C++, << sends the value to the std::cout output stream.");
        default -> t("В C# важен регистр букв. Console.WriteLine начинается с заглавной C.","C# is case sensitive. Console.WriteLine starts with an uppercase C.");
    };}
    public String name(){return List.of("score","price","charge").get(topic());}
    public int initial(boolean practice){
        if(!practice)return new int[]{3,5,1}[topic()];
        return new int[][]{{6,8,2},{10,3,4},{4,9,3},{7,6,5},{5,2,8}}[course()][topic()];
    }
    public int parameter(){return topic()==0?2:3;}
    public int result(boolean practice,int value){return resultFrom(initial(practice),value);}
    public int resultFrom(int x,int value){
        return switch(topic()){case 0 -> x+value;case 1 -> x>value?x-1:x;default -> x+2*value;};
    }
    public int answer(){return result(true,parameter());}
    public List<Integer> choices(){
        int x=initial(true);
        var options=new ArrayList<>(switch(topic()){
            case 0 -> List.of(x,x+4);
            case 1 -> List.of(x==answer()?x-1:x,x+1);
            default -> List.of(x+4,x+8);
        });
        options.add((course()+topic()+1)%3,answer());
        return options;
    }
    public String code(boolean practice,int value){return codeFrom(initial(practice),value);}
    public String codeFrom(int start,int value){
        String n=name();
        boolean py=course()==1;
        String first=(py?"":course()==2?"let ":"int ")+n+" = "+start+(py?"":";");
        String middle=switch(topic()){
            case 0 -> n+" += "+value+(py?"":";");
            case 1 -> py?"if price > "+value+":\n    price -= 1":"if (price > "+value+") {\n    price -= 1;\n}";
            default -> py?"for i in range("+value+"):\n    charge += 2":"for ("+(course()==2?"let":"int")+" i = 0; i < "+value+"; i++) {\n    charge += 2;\n}";
        };
        String out=switch(course()){
            case 0 -> "System.out.println("+n+");"; case 1 -> "print("+n+")";
            case 2 -> "console.log("+n+");"; case 3 -> "std::cout << "+n+";"; default -> "Console.WriteLine("+n+");";
        };
        return first+"\n"+middle+"\n"+out;
    }
    public String challenge(){return switch(topic()){
        case 0 -> t("У игрока 3 очка. Подбери бонус, чтобы получить 10.","Choose a bonus that takes the score from 3 to 10.");
        case 1 -> t("Найди минимальный порог, при котором цена останется равна 5.","Find the smallest threshold that keeps the price at 5.");
        default -> t("Сколько повторений нужно для заряда 11?","How many iterations bring the charge to 11?");
    };}
    public boolean reached(int v){return v==(topic()==0?7:5);}
    /** Explain the selected distractor using the same starting value as the code. */
    public String feedback(int selected){
        if(selected==answer())return calculation(true,parameter());
        int start=initial(true);
        return switch(topic()){
            case 0 -> selected==start
                ?t("Это начальный счёт. Вторая строка прибавляет бонус, а вывод идёт после неё.",
                   "That is the starting score. The second line adds the bonus before the score is printed.")
                :t("Так получилось бы за два бонуса. Команда score += 2 выполняется только один раз.",
                   "That would require two bonuses. The program runs score += 2 only once.");
            case 1 -> {
                if(selected>start)yield t("Команда price -= 1 уменьшает цену. Даже если условие выполнено, цена не вырастет.",
                    "The statement price -= 1 reduces the price. Even when the condition is true, the price cannot increase.");
                if(start==parameter())yield t("Здесь проверяется 3 > 3. Знак > исключает равенство, поэтому строка со скидкой пропускается.",
                    "Here the test is 3 > 3. Strict comparison excludes equality, so the discount line is skipped.");
                if(start<parameter())yield t("Цена ниже порога. Строка со скидкой выполняется только при цене выше 3.",
                    "The price is below the threshold. The discount line runs only for a price above 3.");
                yield t("Это цена до скидки. Условие "+start+" > 3 верно. Проследи, как меняется price внутри if.",
                    "That is the original price. The test "+start+" > 3 is true. Trace how price changes inside the if block.");
            }
            default -> selected<answer()
                ?t("Такой заряд будет после двух повторений. Счётчик начинается с 0, и при i = 2 команда ещё выполняется.",
                   "That is the charge after two iterations. Counting starts at 0, and the command still runs at i = 2.")
                :t("Для такого заряда нужно четыре повторения. "+(course()==1?"В range(3) число 3 не входит.":"При i = 3 проверка i < 3 уже ложна."),
                   "That would take four iterations. "+(course()==1?"The range(3) sequence excludes 3.":"At i = 3 the test i < 3 is false."));
        };
    }
    public String hint(){return switch(topic()){
        case 0 -> t("Прибавь 2 к начальному значению один раз.","Add 2 to the starting value once.");
        case 1 -> t("Сравни цену с 3. При равенстве скидки нет.","Compare the price with 3. Equal values do not trigger a discount.");
        default -> t("Учти повторение с i = 0. Всего их три.","Count the iteration at i = 0. There are three iterations.");
    };}
    public String calculation(boolean practice,int v){
        int x=initial(practice);
        return switch(topic()){
            case 0 -> x+" + "+v+" = "+(x+v);
            case 1 -> x+" > "+v+" → "+(x>v)+"   ·   price = "+result(practice,v);
            default -> x+" + 2 × "+v+" = "+(x+2*v);
        };
    }
}
