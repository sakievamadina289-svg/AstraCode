package kg.ecla.astra.model;

import java.util.*;

/** Guided programs. A pair of ~ markers delimits one editable token.
 * Only the authored examples are evaluated. No input is executed as code. */
public final class Workshop {
    private final Lesson lesson;
    private Specialization courseUnit;
    public Specialization courseUnit(){return courseUnit;}
    private final int lang,variant;
    private final boolean py;
    private final List<String> answers=new ArrayList<>();
    private String title,goal,theory,hint,source,output,trace;
    public String title(){return title;}
    public String goal(){return goal;}
    public String theory(){
        if(lesson.topic()!=3)return theory;
        String command=by("System.out.println","print","console.log","std::cout <<","Console.WriteLine");
        return theory+"\n\n"+command+t(" — команда вывода в "," writes to the console in ")+lesson.language()+". "+
            (py?t("Круглые скобки окружают то, что нужно вывести. Нажми Enter после каждого ответа.",
                "Parentheses enclose what you want to print. Press Enter after each answer."):
            lang==3?t("Знаки << направляют значение в консоль. Точка с запятой завершает команду.",
                "The << operator sends the value to the console. A semicolon ends the statement."):
            t("В скобках указано, что показать. Точка с запятой отмечает конец команды.",
                "Parentheses hold the value to show. The semicolon marks the end of the statement."));
    }
    public String hint(){return hint;}
    public String output(){return output;}
    public String trace(){return trace;}
    public List<String> answers(){return List.copyOf(answers);}
    private String t(String ru,String en){return lesson.en()?en:ru;}
    private String by(String... options){return options[lang];}
    private String statement(String text){return py?text:text+";";}
    private String number(String name,String value){
        return statement(by("int ","","let ","int ","int ")+name+" = "+value);
    }
    private String print(String text){
        return by("System.out.println("+text+");","print("+text+")","console.log("+text+");",
            "std::cout << "+text+";","Console.WriteLine("+text+");");
    }
    private String block(String test,String body){
        return py?"if "+test+":\n    "+body:"if ("+test+") {\n    "+body+"\n}";
    }
    private String repeat(String end,String body){
        return py?"for i in range("+end+"):\n    "+body:
            "for ("+(lang==2?"let":"int")+" i = 0; i < "+end+"; i++) {\n    "+body+"\n}";
    }
    private String array(String values){
        return by("int[] data = {"+values+"};","data = ["+values+"]","let data = ["+values+"];",
            "int data[] = {"+values+"};","int[] data = {"+values+"};");
    }
    private int pick(int a,int b,int c){return new int[]{a,b,c}[variant];}
    private void intro(String name,String task,String explanation,String tip){
        title=name;goal=task;theory=explanation;hint=tip;
    }
    public record Step(int line,String detail,Map<String,String> values){
        public Step(int line,String detail){this(line,detail,Map.of());}
        public Step{values=Collections.unmodifiableMap(new LinkedHashMap<>(values));}
    }
    private final Map<String,String> memory=new LinkedHashMap<>();
    private final List<Step> frames=new ArrayList<>();
    public List<Step> frames(){return List.copyOf(frames);}
    private void frame(int line,String detail){frames.add(new Step(line,detail,memory));}
    private void frame(int line,String detail,String name,Object value){
        memory.put(name,String.valueOf(value));frame(line,detail);
    }
    private String branch(boolean ok){return ok?t("да, выполняем","yes, enter"):t("нет, пропускаем","no, skip");}
    private void program(Object answer,String steps,String... lines){
        source=String.join("\n",lines);
        output=String.valueOf(answer);trace=steps;
        if(memory.containsKey("i")){
            int limit=Integer.parseInt(memory.get("i"))+1;
            int loop=lesson.topic()==9?1:2;
            if(py)frame(loop,t("Элементы закончились.","No items left."));
            else{
                frame(loop,limit+" < "+limit+" → false","i",limit);
                memory.remove("i");
            }
        }
        frame((int)source.lines().count()-1,t("Вывод → ","Output → ")+output);
        var parts=source.split("~",-1);
        for(int i=1;i<parts.length;i+=2)answers.add(parts[i]);
    }
    public String code(List<String> entries){
        String[] parts=source.split("~",-1);
        for(int i=1;i<parts.length;i+=2){
            int index=i/2;
            String value=index<entries.size()?entries.get(index).strip():"";
            parts[i]=value.isEmpty()?"【"+(index+1)+"】":value;
        }
        return String.join("",parts);
    }
    public String example(){return code(answers);}
    public boolean accepts(int index,String value){
        String text=value.strip();
        if(index==answers.size())return output.equals(text);
        String expected=answers.get(index);
        return expected.equals(text)||expected.startsWith("\"")&&(py||lang==2)&&
            text.equals("'"+expected.substring(1,expected.length()-1)+"'");
    }
    public String clue(int index){
        if(index==answers.size())return t("Результат без кавычек","Output without quotes");
        if(courseUnit!=null)return t("Часть команды ","Part of statement ")+(index+1);
        if(lesson.topic()==10)return t("Индекс элемента","Item index");
        if(lesson.topic()==15&&index==4)return t("Вклад одного совпадения","Amount per match");
        return switch(answers.get(index)){
            case "*" -> t("Знак умножения","Multiply");
            case "-" -> t("Вычесть стоимость","Subtract cost");
            case "+" -> t("Прибавить одну","Add one");
            case "%" -> t("Остаток от деления","Remainder");
            case ">=" -> t("Больше или равно","Greater than or equal");
            case "<" -> t("Строго меньше","Strictly less than");
            case "&&","and" -> t("Оба условия верны","Logical AND");
            case "0" -> t("Начальная сумма","Starting total");
            case "3","4" -> t("Число элементов","Number of items");
            case "i" -> t("Имя счётчика","Loop variable");
            case "6" -> t("Цена для ребёнка","Child price");
            case "+=" -> t("Прибавить к итогу","Add to the total");
            case "return" -> t("Вернуть значение","Return a value");
            case "twice" -> t("Имя функции","Function name");
            case "len","length","length()","Length","size()" -> t("Длина строки","String length");
            case "sales[i]" -> t("Текущий заказ","Current sale");
            case "1" -> t("Сколько добавить?","Amount to add");
            case "2" -> t("Баллы за ответ","Points per answer");
            default -> answers.get(index).startsWith("\"")?t("Текст в кавычках","Quoted text"):
                t("Имя переменной","Variable name");
        };
    }
    public String runnable(){
        return wrap(lesson,example());
    }
    public static String wrap(Lesson lesson,String body){
        int lang=lesson.course();
        if(lang==1||lang==2)return body;
        if(lesson.advanced())return switch(lang){
            case 0 -> "import java.util.*;\npublic class Main {\n    public static void main(String[] args) {\n"+body.indent(8)+"    }\n}";
            case 3 -> "#include <iostream>\n#include <string>\n#include <vector>\n#include <algorithm>\n#include <numeric>\n#include <set>\n#include <map>\nint main() {\n"+body.indent(4)+"}";
            default -> "using System;\nusing System.Collections.Generic;\nusing System.Linq;\nclass Program {\n    static void Main() {\n"+body.indent(8)+"    }\n}";
        };
        String method="";
        if(lesson.topic()==12){
            int end=body.indexOf("}\n")+2;
            method=body.substring(0,end);body=body.substring(end);
        }
        return switch(lang){
            case 0 -> "public class Main {\n"+method.indent(4)+"    public static void main(String[] args) {\n"+body.indent(8)+"    }\n}";
            case 3 -> "#include <iostream>\n#include <string>\n"+method+"int main() {\n"+body.indent(4)+"}";
            default -> "using System;\nclass Program {\n"+method.indent(4)+"    static void Main() {\n"+body.indent(8)+"    }\n}";
        };
    }
    public Workshop(Lesson lesson,int variant){
        if(!lesson.workshop()||variant<0||variant>2)throw new IllegalArgumentException();
        this.lesson=lesson;this.variant=variant;lang=lesson.course();py=lang==1;
        switch(lesson.topic()){
            case 3 -> hello();
            case 16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31 -> {
                courseUnit=new Specialization(lesson,variant);
                intro(courseUnit.title,courseUnit.goal,courseUnit.theory,courseUnit.hint);
                for(int i=0;i<courseUnit.lines.size()-1;i++){
                    memory.putAll(courseUnit.writes.get(i));
                    frame(i,courseUnit.lines.get(i).why());
                }
                program(courseUnit.output,courseUnit.trace,courseUnit.lines.stream().map(Specialization.Line::code).toArray(String[]::new));
            }
            case 4 -> arithmetic();
            case 5 -> checkout();
            case 6 -> pairs();
            case 7 -> both();
            case 8 -> ticket();
            case 9 -> total();
            case 10 -> index();
            case 11 -> tracker();
            case 12 -> functions();
            case 13 -> text();
            case 14 -> filter();
            case 15 -> finalProject();
            default -> throw new IllegalArgumentException();
        }
    }
    private void hello(){
        String word=List.of("Hi","Navi","Code").get(variant);
        intro(t("Первый вывод","First output"),
            t("Покажи слово "+word+" на экране.","Display the word "+word+"."),
            t("Программа — это список команд. Начни с одной. Найди текст в кавычках. Команда вывода показывает сам текст, без кавычек. На вкладке эксперимента смени слово и сравни результат.",
              "A program is a list of instructions. Start with one. Find the text inside the quotes. The output command shows just the text. Change the word in the experiment and compare the result."),
            t("В коде напиши \""+word+"\" вместе с кавычками. В ответе оставь только слово.",
              "Type \""+word+"\" with quotes in the code. Enter only the word as output."));
        frame(0,t("Кавычки отмечают границы текста.","Quotes mark the ends of the text."));
        program(word,"\""+word+"\" → "+word,print("~\""+word+"\"~"));
    }
    private void arithmetic(){
        int x=pick(3,4,6);
        intro(t("Вычисления","Arithmetic"),t("В каждой пачке "+x+" наклеек. Найди количество в двух пачках и добавь одну наклейку.",
            "Each pack has "+x+" stickers. Count two packs and add one loose sticker."),
            t("Компьютер сначала умножает, затем складывает. Звёздочка * означает умножение. Справа от = получается число, слева находится имя, под которым оно хранится.",
              "Multiplication comes before addition. The * sign multiplies. The expression on the right of = gives a value. The name on the left stores it."),
            t("Сначала умножь на 2, затем прибавь 1. В пропусках нужны знаки действий.","Multiply by 2, then add 1. Fill in the two operators."));
        frame(0,"pack = "+x,"pack",x);
        frame(1,"total = "+x+" × 2 + 1 = "+(x*2)+" + 1 = "+(x*2+1),"total",x*2+1);
        program(x*2+1,x+" × 2 → "+x*2+" → "+(x*2+1),number("pack",""+x),number("total","pack ~*~ 2 ~+~ 1"),print("total"));
    }
    private void checkout(){
        int price=pick(12,8,15),qty=pick(2,4,3);
        intro(t("Касса","Checkout"),t("Количество тетрадей — "+qty+", цена одной — "+price+". Рассчитай сдачу с 50.",
            "A customer buys "+qty+" notebooks at "+price+" each and pays 50. Calculate the change."),
            t("Разбей задачу на входные данные, вычисление и вывод. Сначала получи стоимость всей покупки. Вычти её из 50. Проверь себя в обратном порядке. Сдача и стоимость вместе должны дать 50.",
            "Separate input, calculation and output. Find the full cost, then subtract it from 50. Check your result by adding the change and the cost. You should get 50."),
            t("Пропуски по порядку — знак умножения, знак вычитания и имя переменной со сдачей.","Use multiplication, subtraction and the variable holding the change, in that order."));
        frame(0,"price = "+price,"price",price);
        frame(1,"qty = "+qty,"qty",qty);
        frame(2,"cost = "+price+" × "+qty+" = "+price*qty,"cost",price*qty);
        frame(3,"change = 50 − "+price*qty+" = "+(50-price*qty),"change",50-price*qty);
        program(50-price*qty,"cost = "+price+" × "+qty+" = "+price*qty+"\nchange = 50 − "+price*qty+" = "+(50-price*qty),
            number("price",""+price),number("qty",""+qty),number("cost","price ~*~ qty"),number("change","50 ~-~ cost"),print("~change~"));
    }
    private void pairs(){
        int x=pick(7,9,14);
        intro(t("Остаток","Remainder"),t("Раздели "+x+" конфет поровну между тремя друзьями. Сколько останется?",
            "Share "+x+" sweets equally between three friends. How many remain?"),
            t("Знак % находит остаток. Например, из 8 конфет каждому достанется по 2, а 2 останутся. При точном делении остаток равен нулю.",
              "The % operator gives the remainder. With 8 sweets, each friend gets 2 and 2 remain. Exact division leaves zero."),
            t("Нужен знак остатка. Вычти из числа ближайшее меньшее или равное кратное 3.","Use the remainder operator. Subtract the largest multiple of 3 that fits."));
        frame(0,"candy = "+x,"candy",x);
        frame(1,"rest = "+x+" − 3 × "+(x/3)+" = "+x%3,"rest",x%3);
        program(x%3,x+" = 3 × "+x/3+" + "+x%3,number("candy",""+x),number("rest","candy ~%~ 3"),print("rest"));
    }
    private void both(){
        int age=pick(15,16,18),pass=pick(1,1,0);
        String and=py?"and":"&&";
        intro(t("Логическое И","Logical AND"),
            t("Доступ разрешён с 16 лет и только с пропуском. Выведи 1 для входа и 0 для отказа.",
              "Allow entry at age 16 or older with a pass. Print 1 for entry and 0 otherwise."),
            t("Проверь правила отдельно. >= включает равенство, == сравнивает два значения. "+and+" требует, чтобы оба условия выполнялись. Если хотя бы одно ложно, переменная ok остаётся равной 0.",
              "Check the rules separately. >= includes equality, == compares values. Both sides of "+and+" must hold. If either fails, ok stays 0."),
            t("Впиши сравнение «не меньше» и логическое И. Обрати внимание на возраст ровно 16 лет.",
              "Fill in the inclusive lower bound and logical AND. Pay attention to age 16."));
        frame(0,"age = "+age,"age",age);
        frame(1,"card = "+pass,"card",pass);
        frame(2,"ok = 0","ok",0);
        frame(3,age+" >= 16"+(age>=16?"  ·  "+pass+" == 1":"")+" → "+branch(age>=16&&pass==1));
        if(age>=16&&pass==1)frame(4,"ok    0 → 1","ok",1);
        program(age>=16&&pass==1?1:0,age+" >= 16 → "+(age>=16)+"\n"+pass+" == 1 → "+(pass==1),
            number("age",""+age),number("card",""+pass),number("ok","0"),
            block("age ~>=~ 16 ~"+and+"~ card == 1",statement("ok = 1")),print("ok"));
    }
    private void ticket(){
        int age=pick(11,12,17),tickets=pick(2,3,1);
        intro(t("Билеты","Tickets"),
            t("Билет стоит 10. Детям младше 12 лет он стоит 6. Найди цену за все билеты для ровесников.",
              "A ticket costs 10 or 6 for children under 12. Find the total for a group of the same age."),
            t("Сначала задай обычную цену. Измени её внутри if только для ребёнка. Умножение вынеси за пределы условия, чтобы сумма считалась и для взрослых. Проверь возраст 11 и 12.",
              "Start with the regular price. Change it inside if only for children. Multiply outside the condition so adults also get a total. Test ages 11 and 12."),
            t("В 12 лет скидки уже нет. Заполни знак сравнения, детскую цену и знак умножения.",
              "At 12 the discount ends. Supply the comparison, child price and multiplication operator."));
        int price=age<12?6:10;
        frame(0,"age = "+age,"age",age);
        frame(1,"tickets = "+tickets,"tickets",tickets);
        frame(2,"price = 10","price",10);
        frame(3,age+" < 12 → "+branch(age<12));
        if(age<12)frame(4,"price    10 → 6","price",6);
        frame(py?5:6,"total = "+price+" × "+tickets+" = "+price*tickets,"total",price*tickets);
        program(price*tickets,age+" < 12 → "+(age<12)+"\n"+price+" × "+tickets+" = "+price*tickets,
            number("age",""+age),number("tickets",""+tickets),number("price","10"),
            block("age ~<~ 12",statement("price = ~6~")),number("total","price ~*~ tickets"),print("total"));
    }
    private void total(){
        int n=pick(3,4,5);
        intro(t("Накопление","Running sum"),
            t("В первый день прочитай одну страницу, во второй две и так далее. Сколько страниц за "+n+" дн.?",
              "Read one page on day one, two on day two and so on. How many pages in "+n+" days?"),
            t("Заведи общий счёт до цикла. Иначе он обнулится при каждом повторении. Счётчик i начинается с 0, поэтому номер дня равен i + 1. Команда += добавляет страницы к итоговой сумме.",
              "Create the total before the loop so it does not reset on every pass. The index i starts at 0, so the day is i + 1. Use += to add the new pages to the running total."),
            t("Начни с нуля. Внутри цикла нужен оператор, который прибавляет к прежней сумме.",
              "Start at zero. Use the operator that adds to the previous total."));
        int sum=0;StringJoiner steps=new StringJoiner(" → ");steps.add("0");
        frame(0,"pages = 0","pages",0);
        for(int i=1;i<=n;i++){
            frame(1,"i = "+(i-1)+"   ·   i + 1 = "+i,"i",i-1);
            frame(2,"pages    "+sum+" + "+i+" → "+(sum+i),"pages",sum+i);
            sum+=i;steps.add(""+sum);
        }
        program(sum,steps.toString(),number("pages","~0~"),repeat(""+n,statement("pages ~+=~ i + 1")),print("pages"));
    }
    private void index(){
        int i=pick(1,0,2);
        intro(t("Индексы","Indexes"),
            t("Выведи элемент списка под номером "+(i+1)+" при счёте с единицы.",
            "Print item number "+(i+1)+" counting from one."),
            t("Список или массив хранит несколько значений под одним именем. Индекс показывает, сколько позиций нужно пройти от начала. У первого элемента индекс 0. У массива из трёх элементов последний индекс 2.",
            "A list or array holds several values under one name. An index counts how far to move from the start. The first index is 0. In a collection of three items, the last index is 2."),
            t("Запиши номер позиции минус один. В квадратных скобках нужен индекс, а не само значение.",
              "Subtract one from the position. The brackets hold the index, not the value."));
        int result=new int[]{8,5,9}[i];
        frame(0,t("Индексы","Indexes")+"    0 → 8     1 → 5     2 → 9","data","[8, 5, 9]");
        frame(1,"item = data["+i+"] = "+result,"item",result);
        program(result,"0 → 8     1 → 5     2 → 9",array("8, 5, 9"),number("item","data[~"+i+"~]"),print("item"));
    }
    private void tracker(){
        int last=pick(4,0,7);
        intro(t("Трекер","Tracker"),t("В списке записаны минуты занятий за три дня. Выведи общее время.",
            "Three days of study minutes are stored in a list. Print the total time."),
            t("Собери вместе цикл, индексы и накопление. На каждом шаге data[i] означает минуты за один день. Если прибавлять i, получится сумма индексов. Сравни день без занятий и день с семью минутами.",
            "Combine a loop, indexing and a running total. Each data[i] is one day of study. Adding i would sum positions instead. Compare a day off with seven minutes of study."),
            t("Стартуй с 0. Нужно три прохода. Подставь имя счётчика внутрь скобок.",
              "Start at 0, use three iterations and fill the brackets with the loop counter."));
        frame(0,"data = [5, 7, "+last+"]","data","[5, 7, "+last+"]");
        frame(1,"minutes = 0","minutes",0);
        int sum=0,index=0;
        for(int n:new int[]{5,7,last}){
            frame(2,"i = "+index+"   ·   data["+index+"] = "+n,"i",index);
            frame(3,"minutes    "+sum+" + "+n+" → "+(sum+n),"minutes",sum+n);
            sum+=n;index++;
        }
        program(12+last,"0 + 5 → 5\n5 + 7 → 12\n12 + "+last+" → "+(12+last),
            array("5, 7, "+last),number("minutes","~0~"),repeat("~3~",statement("minutes += data[~i~]")),print("minutes"));
    }
    private void functions(){
        int x=pick(4,7,10);
        String declaration=by("static int twice(int n) {","def twice(n):","function twice(n) {","int twice(int n) {","static int twice(int n) {");
        intro(t("Функции","Functions"),
            t("Создай функцию twice, которая удваивает число, и вызови её для "+x+".",
              "Define a function called twice that doubles a number and call it with "+x+"."),
            t("Определение функции описывает правило. Вычисление начинается при вызове. Аргумент попадает в параметр n. Команда return передаёт результат обратно. За показ результата отвечает отдельная команда вывода.",
              "The definition describes a rule. A call runs it. The argument becomes n. The return statement sends the result back to the caller. Printing is a separate operation."),
            t("Первый пропуск возвращает результат, второй вызывает функцию по имени.",
              "First return the result, then call the function by name."));
        frame(py?2:3,t("Вызов ","Call ")+"twice("+x+")");
        frame(0,"n = "+x,"n",x);
        frame(1,"return "+x+" × 2 → "+x*2);
        memory.remove("n");
        frame(py?2:3,"result = "+x*2,"result",x*2);
        program(x*2,"twice("+x+") → n = "+x+" → "+x+" × 2 → "+x*2,
            declaration,"    "+statement("~return~ n * 2")+(py?"":"\n}"),number("result","~twice~("+x+")"),print("result"));
    }
    private void text(){
        String word=List.of("Navi","Hi","A B").get(variant);
        String property=by("length()","len","length","size()","Length");
        String expr=py?"~len~(word)":"word.~"+property+"~";
        intro(t("Строки","Strings"),t("Узнай длину текста в кавычках. Учитывай пробелы.",
            "Find the length of the quoted text, including spaces."),
            t("Строка хранит текст. Кавычки отмечают границы и в длину не входят. Пробел внутри текста считается. В "+lesson.language()+" для этих примеров используй "+expr.replace("~","")+".",
              "A string stores text. Quotes mark its edges and do not count. Spaces inside do count. In "+lesson.language()+" use "+expr.replace("~","")+" for these examples."),
            t("Впиши "+property+" с точным регистром букв. Считай только символы между кавычками.",
              "Enter "+property+" with the exact capitalization. Count only what is inside the quotes."));
        frame(0,"word = "+word.replace(" ","␣"),"word","\""+word+"\"");
        frame(1,t("Считаем символы, включая пробелы","Count characters including spaces")+" → size = "+word.length(),"size",word.length());
        program(word.length(),"\""+word+"\" → "+word.replace(" ","␣")+" → "+word.length(),
            statement(by("String ","","let ","std::string ","string ")+"word = \""+word+"\""),
            number("size",expr),print("size"));
    }
    private void filter(){
        int cut=pick(5,4,8);
        intro(t("Отбор","Filtering"),t("Посчитай оценки не ниже "+cut+".",
            "Count scores of at least "+cut+"."),
            t("Цикл рассматривает все оценки. Условие внутри него решает, какие подходят. При совпадении добавляй к счётчику единицу. Если прибавлять оценку целиком, получится сумма баллов.",
            "The loop visits every score. The condition selects which ones count. Add one for a match. Adding the actual score would give a sum instead."),
            t("Используй сравнение с равенством и увеличивай count на один.",
              "Include the boundary and increment count by one."));
        int sum=0;StringJoiner steps=new StringJoiner(" → ");
        frame(0,"data = [4, 5, 7]","data","[4, 5, 7]");
        frame(1,"count = 0","count",0);
        int index=0;
        for(int score:new int[]{4,5,7}){
            frame(2,"i = "+index+"   ·   data["+index+"] = "+score,"i",index);
            frame(3,score+" >= "+cut+" → "+branch(score>=cut));
            if(score>=cut){frame(4,"count    "+sum+" → "+(sum+1),"count",sum+1);sum++;}
            steps.add(""+sum);index++;
        }
        program(sum,"count: "+steps,array("4, 5, 7"),number("count","0"),
            repeat("3",block("data[i] ~>=~ "+cut,statement("count += ~1~")).replace("\n","\n    ")),print("count"));
    }
    private void finalProject(){
        int target=pick(5,6,10);
        String name=by("points","sales","likes","steps","stars");
        String title=lesson.en()?by("Quiz score","Shop report","Popular posts","Step goal","Game rewards")
            :by("Викторина","Продажи","Публикации","Шагомер","Награды");
        String task=lesson.en()?by(
            "Award 2 points per quiz score of at least "+target+". Print the total bonus.",
            "Add up all sales of at least "+target+". Print the revenue from those orders.",
            "Count posts with at least "+target+" likes. Print how many qualify.",
            "A walker aims for "+target+" thousand steps a day. Count the days below the goal.",
            "Each level with at least "+target+" stars earns 3 coins. Print the coins earned."):
            by("За каждый результат викторины от "+target+" включительно начисли 2 балла. Выведи общий бонус.",
            "Сложи суммы заказов от "+target+" включительно. Выведи выручку от этих заказов.",
            "Посчитай публикации, набравшие хотя бы "+target+" лайков. Выведи их количество.",
            "Цель прогулки — "+target+" тысяч шагов за день. Выведи число дней, когда цель не достигнута.",
            "За каждый уровень с "+target+" звёздами или больше выдают 3 монеты. Выведи число монет.");
        String result=by("bonus","revenue","posts","missed","coins");
        String comparison=lang==3?"<":">=";
        String add=by("2","sales[i]","1","1","3");
        intro(title,task,
            t("Сначала выпиши четыре значения на бумаге. Подчеркни подходящие по условию. Реши, что нужно прибавлять за совпадение. Цикл заменяет ручную проверку. Итог меняется внутри if, а выводится один раз после цикла.",
            "Write down the four values. Underline the ones that qualify. Decide how much to add per match. Replace the manual check with a loop. Update the total inside if and print once after the loop."),
            t("Нужны число элементов, индекс текущего элемента, знак сравнения, оператор накопления, добавляемое значение и имя итоговой переменной.",
              "Use the collection size, current index, comparison, addition assignment, amount to add and the name of the total."));
        int total=0;StringJoiner steps=new StringJoiner("\n");
        frame(0,name+" = [5, 2, 9, 6]",name,"[5, 2, 9, 6]");
        frame(1,result+" = 0",result,0);
        int index=0;
        for(int x:new int[]{5,2,9,6}){
            frame(2,"i = "+index+"   ·   "+name+"["+index+"] = "+x,"i",index);
            frame(3,x+" "+comparison+" "+target+" → "+branch(lang==3?x<target:x>=target));
            int before=total;index++;
            if(lang==3?x<target:x>=target)total+=switch(lang){case 0->2;case 1->x;case 4->3;default->1;};
            if(before!=total)frame(4,result+"    "+before+" + "+(total-before)+" → "+total,result,total);
            steps.add(x+" "+comparison+" "+target+" → "+result+" = "+total);
        }
        program(total,steps.toString(),array("5, 2, 9, 6").replace("data",name),number(result,"0"),
            repeat("~4~",block(name+"[~i~] ~"+comparison+"~ "+target,statement(result+" ~+=~ ~"+add+"~")).replace("\n","\n    ")),print("~"+result+"~"));
    }
}
