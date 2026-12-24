package kg.ecla.astra.model;

import java.util.*;
import java.util.function.IntUnaryOperator;

/** Independent IDs keep the original lesson keys and encrypted notes stable. */
public final class PathLab {
    public static final int SIZE=48;
    public final int course,index;
    private final boolean en;
    public final String section,title,goal,idea;
    private final IntUnaryOperator rule;
    private String t(String ru,String english){return en?english:ru;}
    private String by(String... options){return options[course];}
    public int answer(int n){return rule.applyAsInt(n);}
    public boolean project(){return index%4==3;}
    public PathLab(int course,int index,boolean english){
        Objects.checkIndex(course,5);Objects.checkIndex(index,SIZE);
        this.course=course;this.index=index;en=english;
        section=(en?"Integer arithmetic|Decisions|Arrays|Algorithms|Text|Stacks and queues|Maps|Objects|Inheritance|Files|Validation|Study planner":
            "Целые числа|Решения|Массивы|Алгоритмы|Текст|Стек и очередь|Словари|Объекты|Наследование|Файлы|Проверка данных|Планировщик").split("\\|")[index/4];
        var d=definition();
        title=d.name();goal=d.task();idea=d.explain();rule=d.fn();
    }
    private record Definition(String name,String task,String explain,IntUnaryOperator fn){}
    private Definition unit(String ru,String eng,IntUnaryOperator fn){
        String[] s=t(ru,eng).split("\\|");return new Definition(s[0],s[1],s[2],fn);
    }
    private Definition definition(){
        return switch(index){
            case 0->unit("Полные наборы|Из n фото собери группы по 4. Сколько полных групп?|Целая часть частного считает только заполненные группы. Проверь случай, когда не хватает одной фотографии.","Full groups|How many full groups of four photos fit in n?|Integer division counts complete groups. What if one photo is missing?",n->n/4);
            case 1->unit("Позиция в ряду|Места нумеруются с 0. Найди колонку места n в ряду из 4 мест.|После каждого четвёртого места колонка снова равна нулю. Остаток хранит позицию внутри ряда.","Seat column|Seats start at zero. Find the column of seat n in rows of four.|The column resets every four seats. The remainder tracks the offset.",n->n%4);
            case 2->unit("Округление вверх|Сколько машин по 4 места нужно для n человек?|Если есть хотя бы один лишний пассажир, нужна ещё машина. Что будет при точном делении?","Round up|How many four-seat cars carry n people?|Even one extra passenger needs another car. What if all seats are filled exactly?",n->(n+3)/4);
            case 3->unit("Доставка|Коробка вмещает 4 книги. Отправка каждой коробки стоит 6. Верни цену отправки n книг.|Сначала реши, сколько коробок понадобится. Оплачивается даже неполная коробка.","Shipping|Each box fits four books and costs 6 to send. Return shipping for n books.|Separate packing from pricing. A partially filled box still costs money.",n->6*((n+3)/4));
            case 4->unit("Лимит|Батарея принимает до 10 единиц. Сколько из n она примет?|Ветвление выбирает один из двух путей. Проверь значения рядом с пределом.","Upper limit|A battery accepts up to 10 units. How much of n will it take?|A branch selects one of two paths. Check both sides of the limit.",n->Math.min(n,10));
            case 5->unit("Диапазон|Верни 1, если n от 4 до 10 включительно, иначе 0.|Проверь нижнюю и верхнюю границы отдельно. Для попадания в диапазон нужны обе проверки.","Inside a range|Return 1 if n is between 4 and 10 inclusive, otherwise 0.|Check both ends separately. Both tests must hold.",n->n>=4&&n<=10?1:0);
            case 6->unit("Шкала уровня|До 4 баллов верни уровень 1, с 4 до 9 уровень 2, с 10 уровень 3.|Вложенная проверка нужна только когда первая не подошла. Какой уровень ровно на границе?","Level bands|Below 4 return level 1, from 4 through 9 return 2, from 10 return 3.|Only test the second boundary after the first test fails. What happens at equality?",n->n<4?1:n<10?2:3);
            case 7->unit("Парковка|Первые 2 часа бесплатны, каждый следующий час стоит 3. Дневной предел 24. Верни плату за n часов.|Раздели задачу на бесплатное время, платную часть и ограничение сверху.","Parking meter|First two hours free, then 3 per hour, capped at 24. Return the bill for n hours.|Separate free time, billable time and the upper bound.",n->Math.min(24,Math.max(0,n-2)*3));
            case 8->unit("Соседи|В массиве [n, 4, 9] найди сумму первых двух элементов.|Позиция и значение отличаются. В каком месте массива хранится n?","Neighbours|Sum the first two items of [n, 4, 9].|An index and its value differ. Which position holds n?",n->n+4);
            case 9->unit("Замена элемента|В [3, n, 5] удвой средний элемент и верни его новое значение.|Запись по индексу изменяет одну ячейку. Что остаётся в остальных?","Update an item|Double the middle item in [3, n, 5] and return its new value.|Indexed assignment changes one slot. What stays the same?",n->2*n);
            case 10->unit("Циклический индекс|Маршрут повторяет остановки [2, 5, 9]. Верни остановку после n переходов от позиции 0.|Один круг возвращает в исходную позицию. Как отбросить полные круги?","Wrap around|A route repeats [2, 5, 9]. Return the stop after n moves from position zero.|One full lap returns to the start. How could you ignore complete laps?",n->new int[]{2,5,9}[n%3]);
            case 11->unit("Метеостанция|Даны температуры [n, 8, 13]. Верни целую часть средней температуры.|Сложи измерения до деления. При раннем округлении информация теряется.","Weather station|Return the whole part of the average of [n, 8, 13].|Sum readings before division. Early rounding loses information.",n->(n+21)/3);
            case 12->unit("Линейный поиск|Найди индекс n в [2, 4, 9]. Если его нет, верни −1.|Проверяй элементы последовательно. Когда можно утверждать, что совпадений нет?","Linear search|Find n in [2, 4, 9]. Return its index or −1.|Inspect each item. At what point can you declare no match?",n->List.of(2,4,9).indexOf(n));
            case 13->unit("Минимум за проход|Найди минимум среди [12, n, 7].|Первый элемент задаёт кандидата. Каждый следующий может заменить его только при сравнении.","Running minimum|Find the smallest item of [12, n, 7].|Start with the first candidate. Compare each new item before replacing it.",n->Math.min(n,7));
            case 14->unit("Медиана|Отсортируй [9, n, 4] и верни средний по порядку элемент.|Медиана зависит от порядка, а не от суммы. Проверь совпадающие элементы.","Median|Sort [9, n, 4] and return the middle item.|The median depends on order, not the sum. Check ties.",n->Math.min(9,Math.max(n,4)));
            case 15->unit("Рейтинг|В рейтинге [12, 9, 4] найди место игрока с n очками. Места с 1, при равенстве место одинаковое.|Посчитай, сколько игроков строго впереди. Как это связано с номером места?","Leaderboard|Rank n against [12, 9, 4], starting at 1. Ties share a rank.|Count players strictly ahead. How does that relate to the rank?",n->1+(n<12?1:0)+(n<9?1:0)+(n<4?1:0));
            case 16->unit("Длина номера|Преврати n в текст. Сколько в нём цифр?|У числа и его записи разные свойства. Даже ноль записывается одним знаком.","Number length|Convert n to text. Count its digits.|A number and its representation have different properties. Zero takes one character.",n->String.valueOf(n).length());
            case 17->unit("Позиция разделителя|В строке ID-n:ok замени n его числом. Найди индекс двоеточия.|Префикс фиксирован, длина номера меняется. Считай позиции с нуля.","Delimiter position|Insert n into ID-n:ok and find the colon index.|The prefix is fixed, but the number length varies. Count positions from zero.",n->3+String.valueOf(n).length());
            case 18->unit("Чтение поля|Из строки id=n получи число после знака равенства. Верни следующее число.|Сначала выдели часть строки, затем преврати её в число. Иначе сложение может склеить текст.","Read a field|Extract the number from id=n. Return the next number.|Isolate the numeric text before conversion. Otherwise addition may concatenate text.",n->n+1);
            case 19->unit("Чек из текста|Строка содержит n и 3 через запятую. Прочитай оба поля как числа и верни их произведение.|Разделитель отделяет поля. После разделения они всё ещё текст.","Text receipt|Read n and 3 from a comma-separated line. Return their product.|Splitting separates fields but leaves each as text.",n->n*3);
            case 20->unit("Верх стека|В пустой стек положи 7, затем n. Прочитай верхний элемент.|Стек похож на стопку тарелок. Последнее добавление оказывается сверху.","Stack top|Push 7 then n onto a stack. Read the top.|Like a pile of plates, the newest item sits on top.",n->n);
            case 21->unit("Отмена действия|Сохрани в стеке n, затем 8. Отмени последнюю запись и верни текущую.|Извлечение удаляет верхушку. Какая запись теперь доступна?","Undo|Push n then 8. Undo the latest entry and return the current one.|Removing the top reveals the previous entry.",n->n);
            case 22->unit("Начало очереди|Поставь в очередь n и 4. Верни номер первого ожидающего.|Первым выходит тот, кто раньше пришёл. Сравни этот порядок со стеком.","Queue front|Enqueue n then 4. Return the first waiting number.|The earliest arrival leaves first. Compare that with a stack.",n->n);
            case 23->unit("Очередь заказов|В очереди суммы 4, n и 6. Обслужи первые два заказа и верни их общую стоимость.|Извлечение открывает доступ ко второму заказу. Третий в сумму не входит.","Order queue|Queue order amounts 4, n and 6. Serve the first two and return their total.|Each removal advances the queue. The last order must stay.",n->4+n);
            case 24->unit("Цена по ключу|Запиши цену n по ключу tea и верни стоимость двух порций.|Ключ находит цену. Отдельно учитывается количество.","Key lookup|Store price n under tea and return the cost of two servings.|Use the key to find one price before applying quantity.",n->2*n);
            case 25->unit("Пополнение|В словаре у игрока 3 очка. Обнови запись на n очков вверх и прочитай её.|Новое значение заменяет старое. Какие данные нужны до перезаписи?","Update a record|A player has 3 points in a map. Increase by n and read the record.|Writing replaces the previous value. What must be read first?",n->n+3);
            case 26->unit("Частоты|В списке [n, 4, 4, 2] сколько раз встречается число 4?|Сравни каждое значение с искомым. Совпадение увеличивает счётчик на один.","Frequencies|How many fours appear in [n, 4, 4, 2]?|Each matching item increases the counter once.",n->n==4?3:2);
            case 27->unit("Склад|На складе n книг и 4 ручки. Книга стоит 3, ручка 2. Верни стоимость всех товаров.|Названия связывают два вида данных. Проверь вклад каждой группы товаров.","Inventory|Stock contains n books and 4 pens. Books cost 3 and pens cost 2. Return the inventory value.|Separate item quantities and unit prices. Check each contribution.",n->n*3+8);
            case 28->unit("Поле объекта|Создай Wallet с балансом n. Верни поле balance.|Класс описывает устройство кошелька. Каждый экземпляр хранит свой баланс.","Object fields|Create a Wallet with balance n and return its balance field.|The class describes a wallet. Each instance has its own state.",n->n);
            case 29->unit("Метод|Создай Wallet с балансом n. Вызови add для пополнения на 5 и верни баланс.|Метод работает с данными конкретного объекта. Что изменилось после вызова?","Methods|Create Wallet with n, call add with 5 and return its balance.|A method acts on one object. What changes after the call?",n->n+5);
            case 30->unit("Два экземпляра|В кошельках n и 3. В первый добавь 2, затем верни сумму балансов.|Два вызова конструктора создают независимые объекты. Изменение первого не меняет второй.","Separate instances|Wallets start at n and 3. Add 2 to the first and return both balances together.|Two constructors create separate objects. Changing one leaves the other intact.",n->n+5);
            case 31->unit("Оплата|Кошелёк содержит n. Если хватает средств, спиши 6 вызовом add с отрицательной суммой. Верни остаток.|Перед изменением состояния проверь ограничение. Что происходит при точном балансе?","Payment|Start a Wallet at n. If funds suffice, pay 6 using add with a negative amount. Return the balance.|Check the constraint before changing state. What if the balance is exact?",n->n>=6?n-6:n);
            case 32->unit("Базовый класс|Создай Wallet с n и вызови points. Верни начисленные баллы.|Базовый метод задаёт обычное правило. Позже мы изменим его в наследнике.","Base class|Create a Wallet with n and return points from its method.|The base method supplies the default rule. A subclass can change it.",n->n);
            case 33->unit("Переопределение|Создай Plus с n. Вызови points и верни результат.|Plus наследует баланс, но метод points использует собственное правило.","Overriding|Create Plus with n and return its points.|Plus inherits the balance but changes the points rule.",n->2*n);
            case 34->unit("Наследуемое поведение|Создай Plus с n. Увеличь баланс на 3 через add. Верни points.|Сначала выполняется унаследованный метод. Переопределённый метод видит новое состояние.","Inherited behaviour|Create Plus with n. Call add with 3 and return points.|The inherited method changes state before the override reads it.",n->2*(n+3));
            case 35->unit("Программа лояльности|Создай Wallet и Plus, каждый с n. Верни сумму их points.|Одинаковый вызов на разных объектах может работать по разным правилам.","Loyalty programme|Create Wallet and Plus with n each. Return the sum of their points.|The same method call can apply different rules depending on the object.",n->3*n);
            case 36->unit("Запись|Запиши n в файл через save. Прочитай его через load и верни число.|save перезаписывает файл, load читает текст. В каждом запуске используется временная папка.","Write and read|Write n using save. Read it with load and return a number.|save replaces file contents. load reads text in a temporary run folder.",n->n);
            case 37->unit("Перезапись|Сохрани n, затем n + 1. Верни число из файла.|Перезапись заменяет прежнее содержимое. Как выглядел бы результат при добавлении в конец?","Overwrite|Save n, then n + 1. Return the stored number.|Overwriting replaces previous content. How would appending differ?",n->n+1);
            case 38->unit("Длина записи|Сохрани запись ID-n с числом вместо n. Верни число символов после чтения.|Файл хранит и префикс, и цифры. Разделяй текстовую длину и числовое значение.","Record size|Save ID-n using the number for n. Read back and return the character count.|Both prefix and digits are stored. Distinguish text length from numeric value.",n->3+String.valueOf(n).length());
            case 39->unit("Сохранение игры|Сохрани счёт n. Прочитай его, добавь 7, перезапиши файл и верни новый счёт из файла.|Раздели загрузку, изменение и сохранение. Одно изменение в памяти не меняет файл.","Save game|Save n. Load it, add 7, overwrite the file and return the saved score.|Reading, changing and saving are separate. Changing memory alone does not change a file.",n->n+7);
            case 40->unit("Защита деления|Раздели 24 на n нацело. Если n равен 0, верни −1.|Проверка должна произойти раньше опасной операции.","Guard clause|Return the integer part of 24 divided by n, or −1 when n is zero.|Check the input before attempting the operation.",n->n==0?-1:24/n);
            case 41->unit("Безопасный индекс|Массив [4, 8, 12]. Верни элемент с индексом n, за границами верни −1.|Длина массива на единицу больше последнего допустимого индекса.","Safe indexing|Read index n of [4, 8, 12]. Return −1 outside the array.|Length is one greater than the last valid index.",n->n<3?(n+1)*4:-1);
            case 42->unit("Порог допуска|Заявка с n участниками допустима от 1 до 8 человек. Верни n при успехе и −1 при отказе.|Реши отдельно, пустая ли заявка и есть ли свободные места.","Group validation|Accept groups of 1 to 8. Return n for a valid group or −1 otherwise.|Check an empty request separately from exceeding capacity.",n->n>=1&&n<=8?n:-1);
            case 43->unit("Бронирование|Есть 12 мест. Отклони запрос на 0 или более 12 мест, вернув −1. Иначе верни остаток.|Сначала отсекаются недопустимые запросы. Полностью занятый зал отличается от ошибки.","Booking|There are 12 seats. Return −1 for zero or more than 12 requested seats. Otherwise return remaining seats.|Reject invalid requests first. A full room is different from an error.",n->n<1||n>12?-1:12-n);
            case 44->unit("Учебные сессии|Есть n минут. Верни число полных занятий по 5 минут.|Сначала найди число полных интервалов. Остаток пока не образует занятие.","Study sessions|Return how many full five-minute sessions fit into n minutes.|Count complete intervals. Leftover minutes do not form a session.",n->n/5);
            case 45->unit("Свободное время|После полных занятий по 5 минут сколько минут из n осталось?|После каждого полного занятия остаётся меньше пяти минут.","Spare time|After full five-minute sessions how many of n minutes remain?|The remainder is always shorter than one session.",n->n%5);
            case 46->unit("Дневной бонус|За каждые полные 5 минут начисли 2 балла. При n от 10 добавь ещё 3 один раз.|Раздели повторяющуюся награду и разовый бонус. Проверь начало второго интервала.","Daily reward|Award two per full five minutes and a single bonus of three for n at least 10.|Separate recurring rewards from the one-time bonus. Check the second interval.",n->2*(n/5)+(n>=10?3:0));
            case 47->unit("Итоговый проект|Планировщик получает n минут. За каждые полные 5 минут начисли 2 балла, с 10 минут добавь 3 один раз. Сохрани баллы через save и верни число из load.|Объедини целочисленное деление, условие и сохранение. Проверь ноль, точную границу и неполный интервал.","Final project|Given n minutes, earn two per full five minutes and one bonus of three at 10 or more. Save the points using save and return the number from load.|Combine integer division, a condition and storage. Check zero, equality and partial sessions.",n->2*(n/5)+(n>=10?3:0));
            default->throw new IllegalArgumentException();
        };
    }
    private String decl(String name,String expr){
        return by("int ","","let ","int ","int ")+name+" = "+expr+(course==1?"":";");
    }
    private String ret(String expr){return "return "+expr+(course==1?"":";");}
    private String div(String x,int n){
        return course==1?x+" // "+n:course==2?"Math.floor("+x+" / "+n+")":x+" / "+n;
    }
    private String cond(String test,String a,String b){
        return course==1?a+" if "+test.replace("&&","and").replace("||","or")+" else "+b:
            test+" ? "+a+" : "+b;
    }
    private String array(String items){
        return by("int[] a = {"+items+"};","a = ["+items+"]","let a = ["+items+"];",
            "std::vector<int> a = {"+items+"};","int[] a = {"+items+"};");
    }
    private String str(String x){return by("String.valueOf("+x+")","str("+x+")","String("+x+")","std::to_string("+x+")",x+".ToString()");}
    private String len(String x){return by(x+".length()","len("+x+")",x+".length",x+".size()",x+".Length");}
    private String wallet(String type,String var,String amount){
        return by(type+" "+var+" = new "+type+"("+amount+");",var+" = "+type+"("+amount+")","let "+var+" = new "+type+"("+amount+");",
            type+" "+var+"("+amount+");",type+" "+var+" = new "+type+"("+amount+");");
    }
    private String seq(boolean queue,String a,String b){
        return by("Deque<Integer> q = new ArrayDeque<>();\nq.add("+a+");\nq.add("+b+");",
            "q = []\nq.append("+a+")\nq.append("+b+")","let q = [];\nq.push("+a+");\nq.push("+b+");",
            "std::deque<int> q;\nq.push_back("+a+");\nq.push_back("+b+");",
            queue?"var q = new Queue<int>();\nq.Enqueue("+a+");\nq.Enqueue("+b+");":"var q = new Stack<int>();\nq.Push("+a+");\nq.Push("+b+");");
    }
    private String readNumber(){return by("Integer.parseInt(load())","int(load())","Number(load())","std::stoi(load())","int.Parse(load())");}
    private String lines(String... parts){return String.join("\n",parts);}
    public String example(){
        String end=course==1?"":";";
        String variable=by("String s = ","s = ","let s = ","std::string s = ","string s = ");
        String top=by("q.getLast()","q[-1]","q[q.length-1]","q.back()","q.Peek()");
        String front=by("q.getFirst()","q[0]","q[0]","q.front()","q.Peek()");
        String map=by("Map<String,Integer> d = new HashMap<>();","d = {}","let d = {};","std::map<std::string,int> d;","var d = new Dictionary<string,int>();");
        String key=index==24?"tea":"score";
        String read=course==0?"d.get(\""+key+"\")":"d[\""+key+"\"]";
        String put=course==0?"d.put(\""+key+"\", ":"d[\""+key+"\"] = ";
        String close=course==0?");":end;
        String saved="save("+str("n")+")"+end;
        String bonus=cond("n >= 10","3","0");
        return switch(index){
            case 0->lines(decl("groups",div("n",4)),ret("groups"));
            case 1->lines(decl("seat","n"),decl("column","seat % 4"),ret("column"));
            case 2->lines(decl("cars",div("(n + 3)",4)),ret("cars"));
            case 3->lines(decl("boxes",div("(n + 3)",4)),ret("boxes * 6"));
            case 4->ret(cond("n > 10","10","n"));
            case 5->lines(decl("value","n"),decl("inside",cond("value >= 4 && value <= 10","1","0")),ret("inside"));
            case 6->lines(decl("level",cond("n < 4","1",cond("n < 10","2","3"))),ret("level"));
            case 7->lines(decl("bill",cond("n > 2","(n - 2) * 3","0")),ret(cond("bill > 24","24","bill")));
            case 8->lines(array("n, 4, 9"),ret("a[0] + a[1]"));
            case 9->lines(array("3, n, 5"),"a[1] *= 2"+end,ret("a[1]"));
            case 10->lines(array("2, 5, 9"),decl("pos","n % 3"),ret("a[pos]"));
            case 11->lines(array("n, 8, 13"),ret(div("(a[0] + a[1] + a[2])",3)));
            case 12->lines(array("2, 4, 9"),course==1?"for i in range(3):\n    if a[i] == n:\n        return i":
                "for ("+(course==2?"let":"int")+" i = 0; i < 3; i++) {\n    if (a[i] == n) return i;\n}",ret("-1"));
            case 13->lines(array("12, n, 7"),decl("best","a[0]"),course==1?"for x in a:\n    if x < best:\n        best = x":
                by("for (int x : a)","","for (let x of a)","for (int x : a)","foreach (int x in a)")+" if (x < best) best = x;",ret("best"));
            case 14->lines(array("9, n, 4"),by("Arrays.sort(a);","a.sort()","a.sort((x,y) => x-y);","std::sort(a.begin(),a.end());","Array.Sort(a);"),ret("a[1]"));
            case 15->lines(array("12, 9, 4"),decl("rank","1"),course==1?"for x in a:\n    if x > n:\n        rank += 1":
                by("for (int x : a)","","for (let x of a)","for (int x : a)","foreach (int x in a)")+" if (x > n) rank++;",ret("rank"));
            case 16->lines(variable+str("n")+end,ret(len("s")));
            case 17->lines(variable+"\"ID-\" + "+str("n")+" + \":ok\""+end,decl("pos",by("s.indexOf(':')","s.index(':')","s.indexOf(':')","s.find(':')","s.IndexOf(':')")),ret("pos"));
            case 18->lines(variable+"\"id=\" + "+str("n")+end,decl("value",by("Integer.parseInt(s.substring(3))","int(s[3:])","Number(s.slice(3))","std::stoi(s.substr(3))","int.Parse(s.Substring(3))")),ret("value + 1"));
            case 19->lines(variable+str("n")+" + \",3\""+end,by("String[] p = s.split(\",\");\nreturn Integer.parseInt(p[0])*Integer.parseInt(p[1]);","p = s.split(',')\nreturn int(p[0])*int(p[1])","let p = s.split(',');\nreturn Number(p[0])*Number(p[1]);","int i = s.find(',');\nreturn std::stoi(s.substr(0,i))*std::stoi(s.substr(i+1));","string[] p = s.Split(',');\nreturn int.Parse(p[0])*int.Parse(p[1]);"));
            case 20->lines(seq(false,"7","n"),ret(top));
            case 21->lines(seq(false,"n","8"),by("q.removeLast();","q.pop()","q.pop();","q.pop_back();","q.Pop();"),ret(top));
            case 22->lines(seq(true,"n","4"),ret(front));
            case 23->lines(seq(true,"4","n"),by("q.add(6);","q.append(6)","q.push(6);","q.push_back(6);","q.Enqueue(6);"),decl("first",front),by("q.removeFirst();","q.pop(0)","q.shift();","q.pop_front();","q.Dequeue();"),ret("first + "+front));
            case 24->lines(map,put+"n"+close,ret(read+" * 2"));
            case 25->lines(map,put+"3"+close,put+read+" + n"+close,ret(read));
            case 26->lines(array("n, 4, 4, 2"),decl("hits","0"),course==1?"for x in a:\n    if x == 4:\n        hits += 1":
                by("for (int x : a)","","for (let x of a)","for (int x : a)","foreach (int x in a)")+" if (x == 4) hits++;",ret("hits"));
            case 27->lines(map,put+"n"+close,ret(read+" * 3 + 4 * 2")).replace("score","books");
            case 33->lines(wallet("Plus","w","n"),decl("reward","w.points()"),ret("reward"));
            case 28,32->lines(wallet("Wallet","w","n"),ret(index==28?"w.balance":"w.points()"));
            case 29,34->lines(wallet(index==34?"Plus":"Wallet","w","n"),"w.add("+(index==29?5:3)+")"+end,ret(index==29?"w.balance":"w.points()"));
            case 30,35->lines(wallet("Wallet","a","n"),wallet(index==30?"Wallet":"Plus","b",index==30?"3":"n"),index==30?"a.add(2)"+end+"\n"+ret("a.balance + b.balance"):ret("a.points() + b.points()"));
            case 31->lines(wallet("Wallet","w","n"),course==1?"if w.balance >= 6:\n    w.add(-6)":"if (w.balance >= 6) w.add(-6);",ret("w.balance"));
            case 36->lines(saved,ret(readNumber()));
            case 37->lines(saved,decl("nextValue",readNumber()+" + 1"),"save("+str("nextValue")+")"+end,ret(readNumber()));
            case 38->lines("save(\"ID-\" + "+str("n")+")"+end,ret(len("load()")));
            case 39->lines(saved,decl("score",readNumber()+" + 7"),"save("+str("score")+")"+end,ret(readNumber()));
            case 40->ret(cond("n == 0","-1",by("24 / n","24 // n","Math.floor(24 / n)","24 / n","24 / n")));
            case 41->lines(array("4, 8, 12"),decl("limit",by("a.length","len(a)","a.length","a.size()","a.Length")),ret(cond("n < limit","a[n]","-1")));
            case 42->ret(cond("n >= 1 && n <= 8","n","-1"));
            case 43->ret(cond("n == 0 || n > 12","-1","12 - n"));
            case 44->ret(div("n",5));
            case 45->lines(decl("sessions",div("n",5)),decl("spent","sessions * 5"),ret("n - spent"));
            case 46,47->lines(decl("sessions",div("n",5)),decl("extra",bonus),decl("points","sessions * 2 + extra"),
                index==46?ret("points"):"save("+str("points")+")"+end+"\n"+ret(readNumber()));
            default->throw new IllegalArgumentException();
        };
    }

    public String helpers(){
        if(index>=28&&index<36)return by(
            "static class Wallet {\n    int balance;\n    Wallet(int n){ balance=n; }\n    void add(int n){ balance+=n; }\n    int points(){ return balance; }\n}\nstatic class Plus extends Wallet {\n    Plus(int n){ super(n); }\n    @Override int points(){ return 2*balance; }\n}",
            "class Wallet:\n    def __init__(self,n): self.balance=n\n    def add(self,n): self.balance+=n\n    def points(self): return self.balance\nclass Plus(Wallet):\n    def points(self): return self.balance*2",
            "class Wallet {\n    constructor(n){ this.balance=n; }\n    add(n){ this.balance+=n; }\n    points(){ return this.balance; }\n}\nclass Plus extends Wallet {\n    points(){ return 2*this.balance; }\n}",
            "struct Wallet {\n    int balance;\n    Wallet(int n):balance(n){}\n    void add(int n){ balance+=n; }\n    virtual int points(){ return balance; }\n};\nstruct Plus: Wallet {\n    using Wallet::Wallet;\n    int points() override { return 2*balance; }\n};",
            "class Wallet {\n    public int balance;\n    public Wallet(int n){ balance=n; }\n    public void add(int n){ balance+=n; }\n    public virtual int points(){return balance;}\n}\nclass Plus : Wallet {\n    public Plus(int n):base(n){}\n    public override int points(){return 2*balance;}\n}");
        if(index>=36&&index<40||index==47)return by(
            "static Path file=Path.of(\"score.txt\");\nstatic void save(String s) throws Exception {\n    Files.writeString(file,s);\n}\nstatic String load() throws Exception {\n    return Files.readString(file);\n}",
            "from pathlib import Path\nfile=Path('score.txt')\ndef save(s): file.write_text(s)\ndef load(): return file.read_text()",
            "const fs=require('fs');\nfunction save(s){ fs.writeFileSync('score.txt',s); }\nfunction load(){ return fs.readFileSync('score.txt','utf8'); }",
            "void save(std::string s){ std::ofstream(\"score.txt\") << s; }\nstd::string load(){\n    std::string s;\n    std::getline(std::ifstream(\"score.txt\"),s);\n    return s;\n}",
            "static void save(string s){ File.WriteAllText(\"score.txt\",s); }\nstatic string load(){ return File.ReadAllText(\"score.txt\"); }");
        return "";
    }
    public String signature(){return by("static int solve(int n) throws Exception {","def solve(n):","function solve(n) {","int solve(int n) {","static int solve(int n) {");}
    public String definition(String body,String name){
        return signature().replace("solve",name)+"\n"+body.indent(4)+(course==1?"":"}\n");
    }
    public String wrap(String functions,String calls,String extras){
        return by("import java.util.*;\nimport java.nio.file.*;\nclass Main{\n"+extras+functions+"public static void main(String[] args)throws Exception{\n"+calls+"}}",
            extras+functions+calls,extras+functions+calls,
            "#include <iostream>\n#include <algorithm>\n#include <vector>\n#include <map>\n#include <deque>\n#include <string>\n#include <fstream>\n"+extras+functions+"int main(){\n"+calls+"}",
            "using System;\nusing System.IO;\nusing System.Collections.Generic;\nclass Program{\n"+extras+functions+"static void Main(){\n"+calls+"}}");
    }
    public String call(String name,int n){
        String expr=name+"("+n+")";
        return by("System.out.println("+expr+");","print("+expr+")","console.log("+expr+");","std::cout << "+expr+" << '\\n';","Console.WriteLine("+expr+");")+"\n";
    }
    public List<Integer> probes(){
        var result=new ArrayList<>(List.of(0,1,2,3,4,5,6,7,8,9,10,11,12,13,16,21,27));
        if(index>=44)result.add(30);
        return result;
    }
    public String program(String body){
        var calls=new StringBuilder();
        for(int n:probes())calls.append(call("solve",n));
        return wrap(definition(body,"solve"),calls.toString(),helpers()+"\n");
    }
    public int failed(String output){
        var rows=output.strip().lines().toList();var inputs=probes();
        if(rows.size()!=inputs.size())return -2;
        for(int i=0;i<inputs.size();i++)if(!rows.get(i).trim().equals(""+answer(inputs.get(i))))return inputs.get(i);
        return -1;
    }
    public String broken(){
        String source=example();
        return switch(index){
            case 2->source.replace("+ 3","+ 1");
            case 6->source.replace("< 10","<= 10");
            case 10->source.replace("% 3","% 2");
            case 14->source.replace("a[1]","a[0]");
            case 18->source.replace("+ 1","- 1");
            case 22->source.replaceAll("\\bn\\b","4");
            case 26->source.replace("== 4",">= 4");
            case 30->source.replace("add(2)","add(3)");
            case 34->source.replace("add(3)","add(2)");
            case 38->source.replace("ID-","ID");
            case 42->source.replace("<= 8","< 8");
            case 46->source.replace(">= 10","> 10");
            default->source;
        };
    }
}
