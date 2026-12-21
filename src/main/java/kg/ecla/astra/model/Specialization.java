package kg.ecla.astra.model;

import java.util.*;

/** Authored examples. Each annotated line is shared by reading, practice and the writing lab. */
public final class Specialization {
    record Line(String code,String why){}
    final List<Line> lines=new ArrayList<>();
    String title,goal,theory,hint,output,trace;
    private final int lang,v;
    private final boolean en;
    private String t(String ru,String eng){return en?eng:ru;}
    private String by(String... choices){return choices[lang];}
    private String pick(String... cases){return cases[v];}
    final List<Map<String,String>> writes=new ArrayList<>();
    private static String q(String text){return "\""+text+"\"";}
    private static Map<String,String> state(String name,Object value){
        return Map.of(name,String.valueOf(value));
    }
    private static Map<String,String> state(String name,Object value,String other,String next){
        return Map.of(name,String.valueOf(value),other,next);
    }
    private void line(Map<String,String> changes,String code,String ru,String eng){
        writes.add(changes);
        lines.add(new Line(code,t(ru,eng)));
    }
    private void start(String ru,String eng,String task,String taskEn,String tip,String tipEn){
        title=t(ru,eng);goal=t(task,taskEn);hint=t(tip,tipEn);
    }
    private void finish(String expr,Object answer,String path){
        output=String.valueOf(answer);
        trace=path+" → "+output;
        theory=String.join("\n\n",lines.stream().map(Line::why).toList());
        line(Map.of(),by("System.out.println("+expr+");","print("+expr+")","console.log("+expr+");","std::cout << "+expr+";","Console.WriteLine("+expr+");"),
            "Выведи "+expr.replace("~","")+". Как изменится ответ при других исходных данных?",
            "Print "+expr.replace("~","")+". How would different inputs change the result?");
    }
    private String assign(String type,String name,String expr){
        return by(type+" ","","const ",type+" ",type+" ")+name+" = "+expr+(lang==1?"":";");
    }
    private String text(String name,String expr){return assign(by("String","","","std::string","string"),name,expr);}
    private String number(String name,String expr){return assign("int",name,expr);}
    Specialization(Lesson lesson,int variant){
        lang=lesson.course();en=lesson.en();v=variant;
        int unit=lesson.topic()-16;
        if(unit<4)strings(unit);
        else if(unit<8)collections(unit);
        else switch(lang){
            case 0->javaTrack(unit);
            case 1->pythonTrack(unit);
            case 2->jsTrack(unit);
            case 3->cppTrack(unit);
            default->csTrack(unit);
        }
    }
    private void strings(int u){
        String word=pick("navi","sun","code");
        String raw=word+"@lab";
        switch(u){
            case 0->{
                start("Часть строки","Substring","Из имени "+word+" возьми первые две буквы.","Extract the first two letters of "+word+".",
                    "Начни с индекса 0. Нужны позиции 0 и 1.","Start at index 0. Take positions 0 and 1.");
                line(state("name",q(word)),text("name","\""+word+"\""),"Сохрани имя. Нумерация букв начинается с нуля.","Store the name. Letters are indexed from zero.");
                line(state("tag",q(word.substring(0,2))),text("tag",by("name.~substring~(0, 2)","name[:~2~]","name.~slice~(0, 2)","name.~substr~(0, 2)","name.~Substring~(0, 2)")),
                    lang>=3?"Укажи начальную позицию и количество букв. Длина 2 означает ровно две буквы.":"Правая граница 2 не входит в срез. Останутся буквы с индексами 0 и 1.",
                    lang>=3?"Give the starting position and a length of two characters.":"The end index 2 is excluded. Only indices 0 and 1 remain.");
                finish("tag",word.substring(0,2),word+" [0, 1]");
            }
            case 1->{
                start("Поиск разделителя","Find a separator","Найди индекс @ в "+raw+".","Find the index of @ in "+raw+".",
                    "Сколько букв стоит перед @?","How many letters precede @?");
                line(state("address",q(raw)),text("address","\""+raw+"\""),"Адрес состоит из имени, разделителя и домена.","The address consists of a name, a separator and a domain.");
                line(state("at",word.length()),number("at","address."+by("~indexOf~","~find~","~indexOf~","~find~","~IndexOf~")+"(\"@\")"),
                    "Поиск даёт позицию первого совпадения. Перед @ ровно столько букв, сколько показывает индекс.",
                    "Search returns the first matching position. The index equals the number of letters before @.");
                finish("at",word.length(),word+" | @lab");
            }
            case 2->{
                String n=pick("12","0","35");
                start("Число из текста","Parse a number","Получено «"+n+"». Преврати текст в число и добавь 5.","Convert the text “"+n+"” to a number and add 5.",
                    "Кавычки означают текст. Сначала преобразуй его.","Quotes mark text. Convert it before adding.");
                line(state("raw",q(n)),text("raw","\""+n+"\""),"Пока это последовательность символов, как текст из формы.","This is a sequence of characters, like text from a form.");
                line(state("amount",n),number("amount",by("Integer.~parseInt~","~int~","~Number~","std::~stoi~","int.~Parse~")+"(raw)"),
                    "Прочитай цифры как целое число. В примере ввод уже проверен.","Read the digits as a whole number. This input is already valid.");
                finish("amount ~+~ 5",Integer.parseInt(n)+5,"\""+n+"\" → "+n+" + 5");
            }
            default->{
                start("Бейдж участника","Name badge","Из "+raw+" сделай бейдж вида #имя, без домена.","Turn "+raw+" into a #name badge without the domain.",
                    "Сначала найди @. Её индекс подскажет, сколько букв оставить.","Find @ first. Its index tells you how many letters to keep.");
                line(state("mail",q(raw)),text("mail","\""+raw+"\""),"Адреса бывают разной длины. Фиксированное число букв здесь не подойдёт.","Names vary in length. A fixed slice would lose some letters.");
                line(state("at",word.length()),number("at","mail."+by("~indexOf~","~find~","~indexOf~","~find~","~IndexOf~")+"(\"@\")"),
                    "Найди границу имени. Во всех трёх примерах есть @.","Locate the end of the name. All three examples contain @.");
                line(state("name",q(word)),text("name",by("mail.~substring~(0, at)","mail[:~at~]","mail.~slice~(0, at)","mail.~substr~(0, at)","mail.~Substring~(0, at)")),
                    "Прочитай только буквы перед разделителем.","Keep just the letters before the separator.");
                line(state("badge",q("#"+word)),text("badge","\"#\" ~+~ name"),"Склей символ # и имя. Порядок важен.","Join # and the name in that order.");
                finish("badge","#"+word,raw+" → "+word);
            }
        }
    }
    private void collection(String items){
        line(state("a","["+items+"]"),by("var a = new ArrayList<>(List.of("+items+"));","a = ["+items+"]","const a = ["+items+"];",
            "std::vector<int> a = {"+items+"};","var a = new List<int> {"+items+"};"),
            "Запиши значения по порядку. "+by("ArrayList позволяет менять размер списка.","Список можно менять после создания.","const закрепляет имя за массивом, его содержимое можно менять.","vector хранит целые числа и может расти.","List<int> хранит только целые числа."),
            "Store the values in order. "+by("An ArrayList can grow.","A list is mutable.","const keeps the array reference fixed but its contents can change.","A vector of integers can grow.","List<int> stores integers."));
    }
    private void collections(int u){
        int x=new int[]{7,2,10}[v];
        String items="5, 2, "+x;
        String first=by("a.get(0)","a[0]","a[0]","a[0]","a[0]");
        String last=by("a.get(a.size() - 1)","a[-1]","a.at(-1)","a.back()","a[a.Count - 1]");
        switch(u){
            case 4->{
                start("Последний заказ","Latest order","К списку [5, 2] добавь "+x+" и выведи последний заказ.","Append "+x+" to [5, 2] and print the last order.",
                    "После добавления старый последний элемент становится предпоследним.","Appending moves the old last item to second last.");
                collection("5, 2");
                line(state("a","["+items+"]"),"a."+by("~add~","~append~","~push~","~push_back~","~Add~")+"("+x+")"+(lang==1?"":";"),
                    "Добавь заказ в конец. Список теперь содержит три элемента.","Append an order. The list now holds three items.");
                line(state("latest",x),number("latest",last),"Прочитай последний элемент, не удаляя его.","Read the last item without removing it.");
                finish("latest",x,"[5, 2] → ["+items+"]");
            }
            case 5->{
                start("Порядок цен","Sort prices","Отсортируй ["+items+"] и выведи самое маленькое число.","Sort ["+items+"] and print the smallest value.",
                    "После сортировки по возрастанию минимум идёт первым.","The minimum comes first in ascending order.");
                collection(items);
                sort(x);
                finish(first,2,"["+items+"] → [2, "+Math.min(5,x)+", "+Math.max(5,x)+"]");
            }
            case 6->{
                start("Уникальные гости","Unique guests","Номера гостей ["+items+"]. Сколько разных людей пришло?","Guest IDs are ["+items+"]. How many different people came?",
                    "Повтор одного номера не добавляет человека.","A repeated ID does not add another person.");
                collection(items);
                line(state("ids",x==2?"{2, 5}":"{2, 5, "+x+"}"),by("var ids = new ~HashSet~<>(a);","ids = ~set~(a)","const ids = new ~Set~(a);","std::~set~<int> ids(a.begin(), a.end());","var ids = new ~HashSet~<int>(a);"),
                    "Множество хранит одно вхождение каждого номера. Совпадения исчезнут.","A set keeps a single copy of each ID. Duplicates disappear.");
                finish(by("ids.size()","len(ids)","ids.size","ids.size()","ids.Count"),x==2?2:3,"["+items+"] → "+(x==2?"{2, 5}":"{2, 5, "+x+"}"));
            }
            default->{
                start("Разброс времени","Time spread","Три результата забега ["+items+"]. Найди разницу между самым медленным и быстрым.","Race times are ["+items+"]. Find the slowest time minus the fastest.",
                    "Упорядочь результаты и сравни края списка.","Order the times and compare the ends.");
                collection(items);
                sort(x);
                line(state("fast",2),number("fast",first.replace("0","~0~")),"Первое время теперь наименьшее.","The first time is now the smallest.");
                line(state("slow",Math.max(5,x)),number("slow",last),"Последнее время самое большое. Сравнивай значения, а не позиции.","The last time is the largest. Compare values, not indices.");
                line(state("gap",Math.max(5,x)-2),number("gap","slow ~-~ fast"),"Вычти быстрое время из медленного.","Subtract the fastest time from the slowest.");
                finish("gap",Math.max(5,x)-2,Math.max(5,x)+" − 2");
            }
        }
    }
    private void sort(int x){
        line(state("a","[2, "+Math.min(5,x)+", "+Math.max(5,x)+"]"),by("Collections.~sort~(a);","a.~sort~()","a.~sort~((x, y) => x - y);","std::~sort~(a.begin(), a.end());","a.~Sort~();"),
            "Отсортируй сам список по возрастанию. "+by("Collections меняет порядок элементов внутри a.","Метод sort меняет a на месте, результат присваивать не нужно.","Разность x − y задаёт числовой порядок, иначе 10 могло бы идти до 2.","Диапазон начинается с begin и заканчивается перед end.","Метод Sort меняет a на месте."),
            "Sort the list in place. "+by("Collections reorders the elements of a.","Do not assign the result of sort.","Subtracting compares numbers. Otherwise 10 could come before 2.","The range starts at begin and stops before end.","Sort reorders the original list."));
    }

    private void javaTrack(int u){
        int x=new int[]{4,0,9}[v];
        String key=pick("tea","cake","milk");
        switch(u){
            case 8->{
                start("Ключ и цена","Map lookup","Свяжи товар tea с ценой "+x+". Выведи цену по ключу.","Map tea to "+x+" and retrieve its price.",
                    "Ключ здесь строка. Какую пару нужно сохранить?","The key is a string. What pair should you store?");
                line(state("prices","{}"),"var prices = new ~HashMap~<String, Integer>();","HashMap связывает строковый ключ и целое число. В угловых скобках нужен объектный тип Integer.","HashMap associates a string key with an integer. Generic types require the wrapper Integer.");
                line(state("prices","{tea: "+x+"}"),"prices.~put~(\"tea\", "+x+");","put запоминает пару. Повторный put с тем же ключом заменяет цену.","put stores a pair. Reusing a key replaces the value.");
                finish("prices.get(\"tea\")",x,"tea");
            }
            case 9->{
                start("Нет в меню","Missing key","В меню только tea за 4. Выведи цену "+key+" или −1.","Only tea costs 4. Look up "+key+" or print −1 if missing.",
                    "Отличи отсутствующую цену от нулевой.","Distinguish a missing price from zero.");
                menu();
                line(state("cost",v==0?4:-1),"int cost = prices.~getOrDefault~(\""+key+"\", -1);","Запасное значение используется только при отсутствии ключа. Сама таблица не меняется.","Use the fallback only for absent keys. This leaves the map unchanged.");
                finish("cost",v==0?4:-1,key);
            }
            case 10->{
                start("Обновление цены","Update a price","Цена tea равна 4. Добавь "+x+" и выведи новую цену.","Tea costs 4. Add "+x+" and print its updated price.",
                    "Прочитай старую цену перед заменой.","Read the old price before replacing it.");
                menu();
                line(state("old",4),"int old = prices.~get~(\"tea\");","По этому ключу уже есть цена. Сохрани её перед записью.","The price exists. Read it before writing.");
                line(state("prices","{tea: "+(4+x)+"}"),"prices.put(\"tea\", old ~+~ "+x+");","Тот же ключ обновляет запись, число товаров остаётся прежним.","The same key updates the entry. The item count stays the same.");
                finish("prices.get(\"tea\")",4+x,"4 + "+x);
            }
            case 11->{
                start("Чек кафе","Café receipt","Чай стоит 4, молоко 2. Посчитай стоимость трёх порций "+key+". Для неизвестного товара выведи 0.","Tea costs 4 and milk 2. Price three servings of "+key+". Print 0 for an unknown item.",
                    "Сначала найди цену одной порции. Что будет, если нет ключа?","Look up one serving first. What happens for a missing key?");
                menu();
                line(state("prices","{tea: 4, milk: 2}"),"prices.~put~(\"milk\", 2);","Добавь второй товар под другим ключом.","Store a different key for milk.");
                line(state("unit",new int[]{4,0,2}[v]),"int unit = prices.~getOrDefault~(\""+key+"\", 0);","В этой задаче отсутствующий товар не добавляет стоимость.","For this task a missing item adds no cost.");
                finish("unit ~*~ 3",new int[]{12,0,6}[v],key+" × 3");
            }
            default->pipeline(u);
        }
    }
    private void menu(){
        line(state("prices","{tea: 4}"),"var prices = new HashMap<>(Map.of(\"tea\", 4));","Map.of задаёт начальную пару. Копия в HashMap позволит менять цены.","Map.of supplies the initial pair. The HashMap copy lets you edit prices.");
    }
    private void pythonTrack(int u){
        String word=pick("cat","sun","navi");
        int n=word.length();
        switch(u){
            case 8->{
                start("Пары значений","Unpacking","Распакуй пару ('"+word+"', 3) и выведи имя.","Unpack ('"+word+"', 3) and print the name.",
                    "Слева нужны два имени в порядке элементов.","Put two names on the left in item order.");
                line(state("player","("+q(word)+", 3)"),"player = (\""+word+"\", 3)","Кортеж хранит связанные значения в заданном порядке.","A tuple keeps related values in order.");
                line(state("name",q(word),"level","3"),"name, level = ~player~","Распаковка даёт первому значению имя name, второму level.","Unpacking binds the first item to name and the second to level.");
                finish("name",word,"("+word+", 3)");
            }
            case 9->{
                start("Карточка игрока","Player card","Создай словарь с именем "+word+" по ключу name и прочитай его.","Store "+word+" under name in a dictionary and read it.",
                    "Ключ и значение соединяет двоеточие.","A colon separates a key from its value.");
                line(state("user","{name: "+q(word)+"}"),"user = {\"name\": \""+word+"\"}","В словаре данные ищут по ключу. Здесь name обозначает поле.","A dictionary uses keys for lookup. Here name identifies a field.");
                line(state("name",q(word)),"name = user[~\"name\"~]","Кавычки важны. Без них Python будет искать переменную name.","Without quotes Python would look for a variable called name.");
                finish("name",word,"user → name");
            }
            case 10->{
                start("Подпись","Formatted text","Собери подпись "+word+"-"+n+" из имени и его длины.","Build "+word+"-"+n+" from the name and its length.",
                    "Буква f перед кавычками включает подстановку.","Prefix a quoted string with f for interpolation.");
                line(state("name",q(word)),"name = \""+word+"\"","Храни исходное имя отдельно, чтобы подставлять разные имена.","Keep the original name separate so it can change.");
                line(state("tag",q(word+"-"+n)),"tag = f\"{name}-{~len~(name)}\"","В фигурных скобках Python вычисляет выражение и вставляет его как текст.","Python evaluates expressions inside braces and inserts them as text.");
                finish("tag",word+"-"+n,word+" + '-' + "+n);
            }
            case 11->{
                int score=new int[]{2,0,5}[v];
                start("Табло игры","Scoreboard","У "+word+" уже "+score+" очков. Добавь 3 и выведи имя и счёт через дефис.","Give "+word+" three more points starting at "+score+". Print name-score.",
                    "Получи прежний счёт по имени и запиши сумму обратно.","Look up the previous score by name and write the sum back.");
                line(state("name",q(word)),"name = \""+word+"\"","Имя переменной станет ключом через её значение.","The value stored in name will be the key.");
                line(state("scores","{"+word+": "+score+"}"),"scores = {~name~: "+score+"}","Здесь name без кавычек, ключом станет настоящее имя игрока.","Without quotes, name evaluates to the actual player name.");
                line(state("scores","{"+word+": "+(score+3)+"}"),"scores[name] ~+=~ 3","Обнови только запись выбранного игрока.","Update only this player's entry.");
                line(state("label",q(word+"-"+(score+3))),"label = f\"{name}-{~scores~[name]}\"","Подставь новый счёт после изменения словаря.","Insert the score after updating the dictionary.");
                finish("label",word+"-"+(score+3),word+" → "+score+" + 3");
            }
            default->pipeline(u);
        }
    }
    private void jsTrack(int u){
        int x=new int[]{3,0,8}[v];
        switch(u){
            case 8->{
                start("Свойства","Object fields","Создай объект с полем likes = "+x+" и выведи число реакций.","Create an object with likes = "+x+" and read its value.",
                    "Точка открывает доступ к свойству по имени.","Use a dot before the property name.");
                line(state("post","{likes: "+x+"}"),"const post = { likes: "+x+" };","Объект группирует данные одной записи. Слева от двоеточия стоит имя поля.","An object groups one record's data. The field name goes before the colon.");
                finish("post.~likes~",x,"post → likes");
            }
            case 9->{
                String value=pick("undefined","0","8");
                start("Пустое поле","Fallbacks","Дано "+value+". Подставь 10 только при null или undefined.","Given "+value+", use 10 only for null or undefined.",
                    "Ноль здесь допустим. Обычное ИЛИ его заменит.","Zero is valid. Logical OR would replace it.");
                line(state("likes",value),"const likes = "+value+";","Поле может отсутствовать. Ноль обозначает известное число реакций.","A field may be missing. Zero means the count is known.");
                line(state("count",v==0?10:x),"const count = likes ~??~ 10;","Оператор ?? сохраняет 0, но заменяет null и undefined.","The ?? operator keeps 0 but replaces null and undefined.");
                finish("count",v==0?10:x,value);
            }
            case 10->{
                start("Стрелочные функции","Arrow functions","Опиши функцию double и удвой "+x+".","Define double and double "+x+".",
                    "Одно выражение после стрелки возвращается автоматически.","A single expression after the arrow returns automatically.");
                line(state("double","n → n × 2"),"const double = n ~=>~ n * 2;","Слева от стрелки параметр. Справа правило, которое сработает при вызове.","A parameter goes before the arrow. The expression runs on each call.");
                finish("double("+x+")",x*2,x+" × 2");
            }
            case 11->{
                start("Карточка поста","Post preview","У поста "+x+" реакций. Прибавь одну и выведи Likes: число.","A post has "+x+" likes. Add one and print Likes: number.",
                    "Измени поле до сборки строки. Для шаблона нужны обратные кавычки.","Update the field before formatting. Use backticks for a template.");
                line(state("post","{likes: "+x+"}"),"const post = { ~likes~: "+x+" };","Объект хранит число реакций.","An object stores the reaction count.");
                line(state("post","{likes: "+(x+1)+"}"),"post.likes ~+=~ 1;","Меняется поле объекта. Само имя post остаётся связано с тем же объектом.","Change a field while post still points to the same object.");
                line(state("label",q("Likes: "+(x+1))),"const label = `Likes: $"+ "{post.~likes~}`;","Шаблон вставляет значение выражения в текст.","The template inserts the expression's value into the string.");
                finish("label","Likes: "+(x+1),x+" + 1");
            }
            default->pipeline(u);
        }
    }

    private void cppTrack(int u){
        int x=new int[]{3,0,8}[v];
        switch(u){
            case 8->{
                start("Копия","Value copy","Скопируй "+x+" из a в b. Прибавь 2 к b и выведи a.","Copy "+x+" from a into b. Add 2 to b and print a.",
                    "Какая из двух переменных изменилась?","Which variable changed?");
                line(state("a",x),"int a = "+x+";","Создай исходное число.","Create the original number.");
                line(state("b",x),"int b = ~a~;","b получает отдельную копию числа.","b receives a separate copy.");
                line(state("b",x+2),"b += 2;","Меняется только копия. Переменная a остаётся прежней.","Only the copy changes. The original a stays the same.");
                finish("a",x,"b → "+(x+2)+", a");
            }
            case 9->{
                start("Ссылка","Reference","Создай ссылку b на a = "+x+". Увеличь b на 2 и выведи a.","Bind b to a = "+x+" by reference. Add 2 to b and print a.",
                    "Ссылка даёт второе имя тому же числу.","A reference gives the same number another name.");
                line(state("a",x),"int a = "+x+";","Создай переменную a.","Declare a.");
                line(state("b",x),"int~&~ b = a;","Знак & в объявлении связывает b с той же переменной.","The & in a declaration binds b to the same variable.");
                line(state("b",x+2,"a",""+(x+2)),"b += 2;","Изменение через b видно и через a.","Changes through b are visible through a.");
                finish("a",x+2,x+" + 2");
            }
            case 10->{
                start("Границы вектора","Vector bounds","Из ["+x+", 5] прочитай элемент по индексу 1 с проверкой границ.","Read index 1 of ["+x+", 5] using a bounds-checked method.",
                    "Метод at сообщит об ошибке для индекса вне вектора.","at reports an out-of-range index.");
                collection(x+", 5");
                line(state("item",5),"int item = a.~at~(1);","at проверяет индекс перед чтением. Индекс 1 указывает на второй элемент.","at checks the index before reading. Index 1 names the second item.");
                finish("item",5,"["+x+", 5] → a[1]");
            }
            case 11->{
                start("Ремонт робота","Robot repair","У робота заряды ["+x+", 5]. Через ссылку прибавь 2 к первому и выведи сумму.","Robot charges are ["+x+", 5]. Add 2 to the first via a reference and print the sum.",
                    "Свяжи ссылку с первым элементом. Сложи после ремонта.","Bind to the first item. Sum after the repair.");
                collection(x+", 5");
                line(state("cell",x),"int~&~ cell = a.~at~(0);","Ссылка ведёт прямо к первой ячейке. Не меняй размер вектора, пока используешь эту ссылку.","Bind to the first cell. Keep the vector size fixed while using this reference.");
                line(state("cell",x+2,"a","["+(x+2)+", 5]"),"cell ~+=~ 2;","Обнови значение внутри вектора.","Update the value in the vector.");
                finish("a[0] + a[1]",x+7,x+" + 2 + 5");
            }
            default->pipeline(u);
        }
    }
    private void csTrack(int u){
        int x=new int[]{3,0,8}[v];
        switch(u){
            case 8->{
                start("Именованные поля","Named fields","Собери объект с полем Score = "+x+" и выведи счёт.","Create an object with Score = "+x+" and print the score.",
                    "Регистр имени свойства важен.","Property names are case sensitive.");
                line(state("player","{Score: "+x+"}"),"var player = new { Score = "+x+" };","Компилятор выводит тип объекта. Доступ к его свойствам только для чтения.","The compiler infers an anonymous type with read-only properties.");
                finish("player.~Score~",x,"player → Score");
            }
            case 9->{
                String val=pick("null","0","8");
                start("Неизвестный счёт","Nullable values","Счёт "+val+". Для неизвестного счёта подставь 5, сохрани ноль.","The score is "+val+". Replace a missing score with 5 and keep zero.",
                    "int? допускает и целое число, и null.","int? accepts an integer or null.");
                line(state("score",val),"int? score = "+val+";","Вопросительный знак разрешает отсутствие значения.","The question mark allows a missing value.");
                line(state("shown",v==0?5:x),"int shown = score ~??~ 5;","Если слева null, возьми правое число. Ноль остаётся нулём.","Use the right value only for null. Zero remains zero.");
                finish("shown",v==0?5:x,val);
            }
            case 10->{
                start("Словарь","Dictionary","Запиши "+x+" очков игроку Navi и выведи их по ключу.","Store "+x+" points for Navi and retrieve them by key.",
                    "Имя игрока служит ключом.","The player name serves as the key.");
                line(state("scores","{}"),"var scores = new ~Dictionary~<string, int>();","Тип ключа стоит первым, тип значения вторым.","The key type comes first, followed by the value type.");
                line(state("scores","{Navi: "+x+"}"),"scores[\"Navi\"] = "+x+";","Запиши значение по строковому ключу. Теперь ключ существует.","Assign a value using a string key. The key now exists.");
                finish("scores[\"Navi\"]",x,"Navi");
            }
            case 11->{
                String name=pick("Navi","Mia","Fox");
                start("Поиск игрока","Player lookup","У Navi "+x+" очков. Найди "+name+", для неизвестного игрока выведи −1.","Navi has "+x+" points. Look up "+name+" and print −1 if missing.",
                    "Проверь наличие ключа до чтения.","Check for the key before reading.");
                line(state("scores","{}"),"var scores = new ~Dictionary~<string, int>();","Подготовь хранилище результатов.","Create a score dictionary.");
                line(state("scores","{Navi: "+x+"}"),"scores[\"Navi\"] = "+x+";","Запиши единственный известный результат.","Store the one known score.");
                line(state("name",q(name)),"string name = \""+name+"\";","Отдели имя для поиска от таблицы.","Keep the lookup name separate from the table.");
                line(state("value",v==0?x:-1),"int value = scores.~ContainsKey~(name) ? scores[name] : ~-1~;","Если ключ есть, выбери выражение после ?. Иначе возьми запасное значение после двоеточия.","When the key exists, select the expression after ?. Otherwise use the fallback after the colon.");
                finish("value",v==0?x:-1,name);
            }
            default->pipeline(u);
        }
    }

    private void pipeline(int u){
        int[] data=new int[][]{{3,6,9},{5,2,5},{1,2,3}}[v];
        String items=data[0]+", "+data[1]+", "+data[2];
        String list="["+items+"]";
        String tool=by("Stream","sum","Array","STL","LINQ");
        String sum=by("a.stream().mapToInt(n -> n).~sum~()","~sum~(a)","a.~reduce~((s, n) => s + n, 0)",
            "std::~accumulate~(a.begin(), a.end(), 0)","a.~Sum~()");
        String count=by("a.stream().~filter~(n -> n >= 5).count()","len([n for n in a ~if~ n >= 5])","a.~filter~(n => n >= 5).length",
            "std::~count_if~(a.begin(), a.end(), [](int n){ return n >= 5; })","a.~Count~(n => n >= 5)");
        String transform=by("a.stream().~map~(n -> n * 2).toList()","[n ~*~ 2 for n in a]","a.~map~(n => n * 2)",
            "std::~transform~(a.begin(), a.end(), a.begin(), [](int n){ return n * 2; })","a.~Select~(n => n * 2).ToList()");
        int total=Arrays.stream(data).sum();
        int matches=(int)Arrays.stream(data).filter(n->n>=5).count();
        String filtered=Arrays.toString(Arrays.stream(data).filter(n->n>=5).toArray());
        String doubled=Arrays.toString(Arrays.stream(data).filter(n->n>=5).map(n->n*2).toArray());
        int qualified=Arrays.stream(data).filter(n->n>=5).sum();
        String reason=by("stream() передаёт элементы по очереди. n — текущий элемент.","Запись for n in a перебирает список. n — текущее число.",
            "Стрелочная функция вызывается для каждого числа n.","Лямбда [](int n) задаёт маленькую функцию для одного числа. begin и end задают диапазон.",
            "LINQ применяет правило к последовательности. n обозначает один элемент.");
        String reasonEn=by("stream() passes one element at a time. n names the current element.","for n in a visits each item. n is the current number.",
            "The arrow function runs for each number n.","The lambda [](int n) defines a small function on each number. begin and end delimit the range.",
            "LINQ applies a rule to a sequence. n represents one item.");
        if(u==12){
            start("Сумма · "+tool,"Sum · "+tool,"Сложи время трёх занятий "+list+" в минутах.","Sum the minutes of three sessions "+list+".",
                "Запусти накопление с нуля. Добавь каждый элемент один раз.","Start with zero and include every item once.");
            collection(items);
            line(state("minutes",total),number("minutes",sum),by("mapToInt превращает поток объектов Integer в поток чисел. sum складывает их.",
                "Встроенная sum складывает все числа списка. Сравни с ручным накоплением в цикле.",
                "reduce получает прежнюю сумму s и очередное n. Начальное значение 0 передано последним аргументом.",
                "accumulate добавляет каждый элемент диапазона к последнему аргументу, здесь к нулю.",
                "Метод расширения Sum из System.Linq складывает все элементы списка."),
                by("mapToInt converts boxed values to an integer stream. sum adds them.",
                "The built-in sum adds every number. Compare with a running total in a loop.",
                "reduce combines running sum s and current n. The last argument sets the starting value to zero.",
                "accumulate adds each item in the range to the last argument, initially zero.",
                "The Sum extension method from System.Linq adds all list items."));
            finish("minutes",total,items.replace(", "," + "));
        }else if(u==13){
            start("Отбор · "+tool,"Filter · "+tool,"Посчитай дни с занятиями от 5 минут включительно. Дано "+list+".","Count sessions of at least 5 minutes in "+list+".",
                "Для каждого числа реши, проходит ли оно порог. Равенство подходит.","Test every number against the inclusive threshold.");
            collection(items);
            line(state("days",matches),assign(lang==0?"long":"int","days",count),reason+" Оставь только n >= 5 и посчитай совпадения.",reasonEn+" Count only matches where n >= 5.");
            finish("days",matches,list+" → "+Arrays.toString(Arrays.stream(data).filter(n->n>=5).toArray()));
        }else if(u==14){
            start("Преобразование","Transform","Удвой все значения "+list+" и выведи второе.","Double every value in "+list+" and print the second.",
                "Число элементов сохранится. У второго элемента индекс 1.","The number of items stays the same. The second index is 1.");
            collection(items);
            line(state(lang==3?"a":"bonus",Arrays.toString(Arrays.stream(data).map(n->n*2).toArray())),lang==3?transform+";":assign("var","bonus",transform),reason+(lang==3?" Результаты пишутся с начала того же вектора.":" Запиши удвоенные значения в новый список."),
                reasonEn+(lang==3?" Write results back from the start of the vector.":" Collect the doubled values in a new list."));
            finish(by("bonus.get(1)","bonus[1]","bonus[1]","a[1]","bonus[1]"),data[1]*2,list+" → "+Arrays.toString(Arrays.stream(data).map(n->n*2).toArray()));
        }else{
            String brand=by("Бонусы курса","Копилка минут","Награды читателя","Итоги турнира","Отчёт команды");
            String brandEn=by("Course rewards","Minute bank","Reader rewards","Tournament recap","Team report");
            String unit=by("уроки","занятия","книги","раунды","задачи");
            start(brand,brandEn,"Баллы за "+unit+" "+list+". Удвой только результаты от 5 и выведи сумму удвоенных баллов. Остальные пропусти.",
                "Scores "+list+". Double each qualifying score of 5 or more. Print the sum of those doubles. Ignore all other scores.",
                "Сначала отбор, затем удвоение, затем сумма. Если никто не прошёл порог, начальная сумма останется нулевой.",
                "Filter, double and sum in that order. With no matches the starting total stays zero.");
            collection(items);
            line(state("good",lang==3?"[]":filtered),by("var good = a.stream().~filter~(n -> n >= 5);","good = [n for n in a ~if~ n >= 5]","const good = a.~filter~(n => n >= 5);",
                "std::vector<int> good;","var good = a.~Where~(n => n >= 5);"),
                lang==3?"Подготовь пустой вектор для подходящих результатов.":"Сравнивай с 5 до удвоения, иначе пройдут и некоторые маленькие числа.",
                lang==3?"Create an empty vector for matching scores.":"Compare before doubling, or some low scores will slip through.");
            if(lang==3)line(state("good",filtered),"for (int n : a) if (n ~>=~ 5) good.push_back(n);","Перебери числа и добавь только подходящие.","Visit each number and append only matches.");
            line(state(lang==3?"good":"bonus",doubled),by("var bonus = good.~mapToInt~(n -> n * 2);","bonus = [n ~*~ 2 for n in good]","const bonus = good.~map~(n => n * 2);",
                "std::~transform~(good.begin(), good.end(), good.begin(), [](int n){ return n * 2; });","var bonus = good.~Select~(n => n * 2);"),
                "Удвой каждое прошедшее число ровно один раз.","Double each qualifying score exactly once.");
            line(state("points",qualified*2),number("points",by("bonus.~sum~()","~sum~(bonus)","bonus.~reduce~((s, n) => s + n, 0)",
                "std::~accumulate~(good.begin(), good.end(), 0)","bonus.~Sum~()")),
                "Сложи удвоенные значения. Для пустой последовательности итог равен нулю.","Sum the doubled values. An empty sequence contributes zero.");
            finish("points",qualified*2,list+" → "+Arrays.toString(Arrays.stream(data).filter(n->n>=5).map(n->n*2).toArray()));
        }
    }
}
