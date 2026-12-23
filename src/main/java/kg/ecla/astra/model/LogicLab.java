package kg.ecla.astra.model;

import java.util.*;

/** Three executable probes and two unseen prediction cases. No solution source is shipped. */
public final class LogicLab {
    private final Lesson lesson;
    private final int lang;
    private String names,goal,question,reason;
    private String[] cases,answers;
    private String t(String ru,String en){return lesson.en()?en:ru;}
    private String by(String... values){return values[lang];}
    private void task(String names,String inputs,String results,String goal,String question,String reason){
        this.names=names;cases=inputs.split(";");answers=results.split(";");
        this.goal=goal;this.question=question;this.reason=reason;
    }
    public LogicLab(Lesson l){
        lesson=l;lang=l.course();
        switch(l.topic()){
            case 1->task("price","8;5;3;6;4","7;5;3;5;4",
                t("Если цена выше 5, снизь её на 1. Выведи итоговую цену.","Reduce prices above 5 by one. Print the final price."),
                t("Цена ровно 5. Выполняется ли условие скидки?","Does a price of exactly 5 qualify?"),
                t("При равенстве скидки нет. Меняются только цены выше порога.","Equality earns no discount. Only higher prices change."));
            case 2->task("rounds","3;0;5;1;4","7;1;11;3;9",
                t("Заряд в начале равен 1. В цикле добавляй по 2 в течение rounds шагов. Выведи заряд.","Start at 1. In a loop add 2 for each of rounds steps. Print the charge."),
                t("Если шагов нет, что останется от начального заряда?","What remains of the starting charge after zero steps?"),
                t("Начальный заряд учитывается один раз. Каждый проход меняет его на два.","The initial charge counts once. Each pass adds two."));
            case 3->task("word","Hi;A B;007;Sun;Go!","Hi;A B;007;Sun;Go!",
                t("Выведи текст из word без изменений. Первая строка даёт тексту имя word.","Print the text in word unchanged. The supplied line names the text word."),
                t("Чем имя без кавычек отличается от текста в кавычках?","How is a name different from quoted text?"),
                t("Имя обращается к значению. У текста сохраняются пробелы и начальные нули.","A name reads its value. Spaces and leading zeros in text are preserved."));
            case 4->task("pack","4;0;9;1;7","9;1;19;3;15",
                t("В двух пачках по pack наклеек. Выведи их общее число с одной запасной.","Two packs hold pack stickers each. Print the total including one spare."),
                t("Запасная наклейка одна на каждую пачку или на всю покупку?","Is the spare per pack or per purchase?"),
                t("Удваивается размер пачки. Запасная учитывается один раз.","Only the pack size doubles. The spare counts once."));
            case 5->task("price qty","8 4;10 5;8 0;3 6;12 2","18;0;50;32;26",
                t("За qty тетрадей по price платят 50. Выведи сдачу.","Pay 50 for qty notebooks at price each. Print the change."),
                t("Если сложить стоимость всей покупки и сдачу, что должно получиться?","What should the purchase cost and change add up to?"),
                t("Сначала считаем стоимость всех тетрадей. Сдача дополняет её до 50.","The whole order and the change together account for 50."));
            case 6->task("candy","8;9;1;13;12","2;0;1;1;0",
                t("Раздай candy конфет поровну троим. Выведи число оставшихся конфет.","Share candy among three people. Print how many pieces are left."),
                t("Может ли остаться целая тройка?","Could a whole group of three remain?"),
                t("Каждую полную тройку можно раздать. Остаётся меньше трёх.","All full groups can be shared. Fewer than three remain."));
            case 7->task("age card","16 1;17 0;15 1;18 1;16 0","1;0;0;1;0",
                t("Вход с 16 лет при наличии пропуска (card равен 1). Выведи 1 при допуске, иначе 0.","Entry requires age 16 or above and a pass (card equals 1). Print 1 for entry, otherwise 0."),
                t("Что меняется, если возраст подходит, а пропуска нет?","What if the age qualifies but the pass is missing?"),
                t("Нужны оба условия. Возраст 16 подходит, но не заменяет пропуск.","Both conditions matter. Age 16 qualifies but cannot replace the pass."));
            case 8->task("age tickets","11 2;12 2;15 0;7 3;18 1","12;20;0;18;10",
                t("До 12 лет билет стоит 6, иначе 10. Выведи стоимость tickets билетов.","Tickets cost 6 under age 12 and 10 otherwise. Print the total for the quantity in tickets."),
                t("Какая цена действует в день двенадцатилетия?","Which fare applies on the twelfth birthday?"),
                t("Сначала возраст определяет цену одного билета, затем количество определяет итог.","Age selects the unit fare, then quantity determines the total."));
            case 9->task("days","3;0;5;2;4","6;0;15;3;10",
                t("В первый день читаем 1 страницу, во второй 2 и так далее. В цикле посчитай и выведи итог за days дней.","Read one page on day one, two on day two and so on. Use a loop and print the total for the given number of days."),
                t("Какие номера дней попадают в сумму? Входит ли последний день?","Which day numbers contribute? Is the last day included?"),
                t("Сумма начинается с нуля и включает каждый день от первого до последнего.","Start at zero and include each day from the first through the last."));
            case 10->task("index","1;0;2;2;0","5;8;9;9;8",
                t("Создай список [8, 5, 9] и выведи элемент по индексу index.","Create [8, 5, 9] and print the element at index."),
                t("С какого номера начинается отсчёт позиций?","Where does indexing begin?"),
                t("Первый элемент находится на позиции ноль, последний из трёх на позиции два.","The first position is zero. The last of three is two."));
            case 11->task("data","5,7,4;0,0,0;8,2,8;1,2,3;7,0,2","16;0;18;6;9",
                t("Выведи общее время трёх занятий из data. Используй цикл.","Use a loop to total the three session lengths in data and print the result."),
                t("Где обнуляется счётчик, до цикла или внутри него?","Is the total reset before the loop or inside it?"),
                t("При каждом проходе к прежнему итогу добавляется время одного занятия.","Each pass adds one session to the previous total."));
            case 12->task("n","6;0;-3;1;14","12;0;-6;2;28",
                t("Допиши тело функции twice. Верни удвоенное n через return. Вызов и вывод уже готовы.","Complete the body of twice. Return double n using return. Calling and printing are supplied."),
                t("Что получает вызывающая строка, если функция только печатает число?","What does the caller receive if the function only prints?"),
                t("Возврат передаёт результат вызывающей строке. Печать только показывает текст.","Returning supplies a value to the caller. Printing only displays text."));
            case 13->task("word","Navi;A B;X;Hi;Go now","4;3;1;2;6",
                t("Выведи длину word, включая пробелы.","Print the length of word, including spaces."),
                t("Есть ли у пробела собственная позиция?","Does a space occupy a position?"),
                t("Каждый символ внутри кавычек занимает позицию, сами кавычки не входят в строку.","Each character inside the quotes occupies a position. The quotes are delimiters."));
            case 14->task("data","4,5,7;5,5,5;1,2,3;2,6,2;5,8,1","2;3;0;1;2",
                t("Выведи количество оценок от 5 включительно в data.","Print the number of grades in data that are at least 5."),
                t("При совпадении важна величина оценки или сам факт совпадения?","Does a match contribute its value or one occurrence?"),
                t("Каждая подходящая оценка увеличивает счётчик один раз. Пятёрки тоже подходят.","Each qualifying grade counts once. Fives qualify too."));
            case 15->project();
            case 16->task("name","Navi;Jo;Amy;Tea;Rose","Na;Jo;Am;Te;Ro",
                t("Выведи первые две буквы name.","Print the first two letters of name."),
                t("Какой индекс у второй буквы?","What is the index of the second letter?"),
                t("Две буквы занимают позиции 0 и 1.","Two letters occupy positions 0 and 1."));
            case 17->task("address","amy@lab;x@lab;madina@a;jo@lab;code@b","3;1;6;2;4",
                t("Выведи индекс @ в address.","Print the index of @ in address."),
                t("Сколько символов идёт перед разделителем?","How many characters precede the separator?"),
                t("Индекс равен числу символов перед разделителем.","An index counts the characters before that position."));
            case 18->task("text","12;0;-3;7;20","17;5;2;12;25",
                t("Преврати строку text в целое число, прибавь 5 и выведи итог.","Convert text to an integer, add 5 and print the result."),
                t("Какой тип у значения в момент сложения?","What is the type at the moment of addition?"),
                t("Числа складываются по величине. Текст сначала нужно прочитать как число.","Numeric addition works on values. First interpret the text as a number."));
            case 19->task("address","mia@lab;x@org;astr@a;jo@lab;navi@b","#mia;#x;#astr;#jo;#navi",
                t("Сделай из address бейдж. Выведи # и имя перед @ без пробела.","Print a badge with # followed by the part of address before @, without spaces."),
                t("Какая часть останется, если домен станет длиннее?","Which part stays the same if the domain grows?"),
                t("Границу задаёт разделитель. Длина имени может меняться.","The separator marks the boundary. Names vary in length."));
            case 20->task("x","4;0;7;9;1","4;0;7;9;1",
                t("Добавь x в конец списка [5, 2] и выведи последний элемент.","Append x to [5, 2] and print the last element."),
                t("Как меняется последняя позиция при добавлении?","What happens to the last position after appending?"),
                t("При добавлении в конец новый элемент становится последним.","An appended item becomes the last element."));
            case 21->task("a","5,2,7;9,6,2;4,4,4;0,9,1;8,3,7","2;2;4;0;3",
                t("Отсортируй a по возрастанию и выведи первое число.","Sort a in ascending order and print the first number."),
                t("Где после сортировки окажется самое маленькое число?","Where will the smallest item move after sorting?"),
                t("При возрастании первый элемент минимален, даже при повторах.","In ascending order the first value is minimal, including ties."));
            case 22->task("a","5,2,5;1,1,1;3,4,5;0,1,1;8,9,7","2;1;3;2;3",
                t("В a записаны номера гостей. Выведи число разных гостей.","Print the number of distinct guest IDs in a."),
                t("Появился ли новый человек, когда тот же номер встретился снова?","Does a repeated ID introduce another guest?"),
                t("Каждый номер учитывается только при первом появлении.","Only the first occurrence of an ID counts."));
            case 23->task("a","5,2,7;9,9,9;10,2,4;7,1,3;4,4,6","5;0;8;6;2",
                t("Выведи разницу между самым долгим и самым быстрым временем в a.","Print the difference between the slowest and fastest times in a."),
                t("Что произойдёт, если все финишируют одновременно?","What if everyone finishes together?"),
                t("Важны обе крайние величины, независимо от их исходных позиций.","Only the two extremes matter, regardless of position."));
            case 24,25,26,27->special();
            case 28->task("a","3,6,9;0,0,0;5,2,5;3,1,4;7,7,0","18;0;12;8;14",
                t("Сложи все минуты из a средствами коллекций. Выведи сумму.","Use collection operations to total all minutes in a. Print the sum."),
                t("Куда попадает накопленный результат после очередного элемента?","Where does the running total go after each item?"),
                t("Суммирование учитывает каждый элемент, в том числе повторы.","Summation includes every occurrence, even duplicates."));
            case 29->task("a","5,4,8;0,1,4;5,5,7;4,5,4;6,2,7","2;0;3;1;2",
                t("Отфильтруй a и выведи число значений не меньше 5.","Filter a and print the count of values at least 5."),
                t("Как отбор обрабатывает значение на самой границе?","Does the boundary value survive the filter?"),
                t("Граница включена. Считаем оставшиеся элементы, а не их сумму.","The boundary is included. Count the retained items."));
            case 30->task("a","3,6,9;5,0,1;2,5,2;8,1,4;1,7,2","12;0;10;2;14",
                t("Удвой каждый элемент a. Выведи второй элемент результата.","Double every item in a. Print the second transformed value."),
                t("Меняет ли преобразование порядок позиций?","Does the transformation change the order?"),
                t("Во второй позиции остаётся преобразованное значение из той же позиции.","The second position holds the transformed second value."));
            case 31->task("a","3,6,9;5,2,5;1,2,3;5,8,4;4,4,6","30;20;0;26;12",
                t("Для a отбери баллы от 5, удвой каждый отобранный балл и выведи их сумму.","Select scores of at least 5 from a. Double each selected score and print their sum."),
                t("Пройдёт ли исходная четвёрка, если удвоить её до отбора?","Would an original four slip through if doubled before filtering?"),
                t("Отбор проверяет исходные баллы. Удваиваются только прошедшие.","The filter sees original scores. Only survivors are doubled."));
            default->throw new IllegalArgumentException("Use VariableLab for variables");
        }
    }
    private void project(){
        task("data","5,2,9,6;1,2,3,4;5,5,5,5;4,8,2,4;9,3,5,6",
            by("6;0;8;2;6","20;0;20;8;20","3;0;4;1;3","1;4;0;3;1","9;0;12;3;9"),
            lesson.en()?by("Print two bonus points per purchase of at least 5 in data, as one total.","Print the sum of sales of at least 5 in data.","Print how many posts in data have at least 5 likes.","Print how many days in data fall below 5 thousand steps.","Print total coins for data. Each level with at least 5 stars earns three coins."):
            by("Выведи общий бонус за покупки из data. За каждую покупку от 5 дают два балла.","Выведи сумму продаж из data на сумму от 5 каждая.","Выведи число постов из data с 5 лайками или больше.","Выведи число дней из data с результатом меньше 5 тысяч шагов.","Выведи сумму монет за уровни из data. За каждый результат от 5 звёзд дают три монеты."),
            t("Какой вклад вносит один подходящий элемент? А неподходящий?","What does a qualifying item contribute? What about a rejected one?"),
            t("Сначала проверяем каждый элемент. Вклад зависит от правила награды или учёта.","Test each item before applying the contribution rule."));
    }
    private void special(){
        switch(lang*4+lesson.topic()-24){
            case 0->task("x","4;0;9;2;11","4;0;9;2;11",t("Создай Map с ценой x по ключу tea. Выведи цену по ключу.","Map tea to x. Look up and print its price."),t("Что здесь ключ, а что цена?","Which part is the key?"),t("Ключ находит связанную с ним цену.","The key identifies its stored price."));
            case 1->task("key","tea;milk;juice;tea;ice","4;-1;-1;4;-1",t("В Map только tea за 4. Выведи цену для key или −1, если товара нет.","Only tea costs 4 in the map. Print the price for key or −1 if missing."),t("Где проверяется отсутствие товара?","How do you detect an absent item?"),t("Запасной результат нужен только для отсутствующего ключа.","The fallback applies only to missing keys."));
            case 2->task("x","3;0;-2;4;1","7;4;2;8;5",t("В Map цена tea равна 4. Прибавь к ней x и выведи обновлённую цену.","Start tea at 4 in a map. Add x to its price and print the stored price."),t("Какая цена хранится до изменения?","Which price is stored before the change?"),t("Обновление учитывает старую цену и изменение.","An update combines the old price and the change."));
            case 3->task("key","tea;juice;milk;ice;milk","12;0;6;0;6",t("Создай Map с ценами tea 4 и milk 2. Выведи стоимость трёх порций key. Для неизвестного товара выведи 0.","Map tea to 4 and milk to 2. Print the cost of three servings of key, or 0 if missing."),t("Цена в меню дана за одну порцию или за весь заказ?","Does the menu price cover the whole order?"),t("Цена одной порции применяется три раза.","The unit price applies three times."));
            case 4->task("pair","Mia;Li;Navi;Jo;Sky","Mia;Li;Navi;Jo;Sky",t("Распакуй пару pair из имени и очков. Выведи имя.","Unpack pair into name and score. Print the name."),t("Что определяет порядок присваивания?","What determines assignment order?"),t("Имена слева получают значения в порядке элементов пары.","Unpacking follows the order of the pair."));
            case 5->task("name","Ada;Bo;Navi;Tim;Li","Ada;Bo;Navi;Tim;Li",t("Создай словарь игрока с ключом name и значением из переменной name. Выведи имя по ключу.","Store name under the key 'name' in a dictionary. Look up and print it."),t("Что меняется от игрока к игроку, ключ или значение?","What changes between players, the key or the value?"),t("Один ключ может указывать на разные имена в разных карточках.","The same field can hold different names."));
            case 6->task("name","Navi;Al;A B;Leo;Aria","Navi-4;Al-2;A B-3;Leo-3;Aria-4",t("Выведи имя name, дефис и длину имени подряд.","Print name, a hyphen and the name length together."),t("Считаешь длину имени или всей подписи?","Whose length matters, the name or the whole label?"),t("Длину измеряем до добавления суффикса.","Measure the name before adding the suffix."));
            case 7->task("name score","Navi 5;Mia 0;Bo 7;Al 9;Jo 4","Navi-8;Mia-3;Bo-10;Al-12;Jo-7",t("В словаре запиши игроку name очки score. Добавь 3 и выведи имя и новый счёт через дефис.","Store score under name in a dictionary. Add 3 and print the name and new score separated by a hyphen."),t("В подпись попали старые или обновлённые очки?","Which score is in the label?"),t("Сначала меняем счёт в словаре, затем строим подпись.","Update the dictionary before building the label."));
            case 8->task("x","7;0;1;9;2","7;0;1;9;2",t("Создай объект с полем likes равным x. Выведи значение поля.","Create an object with likes set to x. Print that property."),t("Где заканчивается имя объекта и начинается имя поля?","Which name belongs to the field?"),t("Свойство объекта хранит число реакций.","The property holds the reaction count."));
            case 9->task("value","null;0;7;undefined;2","10;0;7;10;2",t("Выведи value. Только для null или undefined подставь 10.","Print value. Substitute 10 only for null or undefined."),t("Ноль означает отсутствие данных или известное число?","Is zero missing or a known number?"),t("Ноль сохраняется. Замена применяется только к отсутствующему значению.","Zero is present and must be preserved."));
            case 10->task("x","7;0;-3;9;1","14;0;-6;18;2",t("Напиши стрелочную функцию double и выведи результат её вызова для x.","Define an arrow function double and print its result for x."),t("Какое значение возвращает тело функции?","What does the function body return?"),t("Аргумент передаётся при вызове. Возвращаемое число попадает в вывод.","The call passes the argument and returns the value for printing."));
            case 11->task("x","9;0;2;3;7","Likes: 10;Likes: 1;Likes: 3;Likes: 4;Likes: 8",t("Создай пост с likes равным x. Добавь одну реакцию и выведи Likes: и число через пробел.","Create a post with likes set to x. Add one and print Likes: followed by a space and the count."),t("В какой момент число стало текстом?","When did the number become text?"),t("Сначала меняется число, затем строится подпись.","Increment the numeric field before formatting."));
            case 12,13->{
                boolean copy=lesson.topic()==24;
                task("a","4;0;-2;9;1",copy?"4;0;-2;9;1":"6;2;0;11;3",
                    (copy?t("Скопируй a в b.","Copy a to b."):t("Создай ссылку b на a.","Bind reference b to a."))+t(" Увеличь b на 2 и выведи a."," Increase b by 2 and print a."),
                    t("Сколько независимых мест хранения у этих имён?","How many independent storage locations are there?"),
                    copy?t("Изменение копии не меняет оригинал.","Changing a copy leaves the original intact."):t("Ссылка и оригинал обозначают одно место хранения.","The reference and original share storage."));
            }
            case 14->task("a","3,5;8,0;2,9;6,3;0,7","5;0;9;3;7",t("Выведи второй элемент вектора a с проверкой границ.","Print the second element of vector a with bounds checking."),t("Какая позиция идёт сразу после нулевой?","Which position follows zero?"),t("Второй элемент имеет индекс 1.","The second item has index 1."));
            case 15->task("a","3,5;0,0;2,9;6,3;1,7","10;2;13;11;10",t("Через ссылку увеличь первый элемент a на 2. Выведи сумму обоих элементов.","Increase the first item of a by 2 through a reference. Print the sum of both items."),t("Изменился сам элемент или его копия?","Did the original item change or only its copy?"),t("Ссылка меняет элемент внутри вектора до сложения.","The reference updates the vector before summation."));
            case 16->task("x","8;0;2;3;10","8;0;2;3;10",t("Создай объект с полем Score равным x и выведи Score.","Create an object with Score set to x. Print Score."),t("Совпадает ли регистр имени поля?","Does the property name match in case?"),t("Имя свойства выбирает нужное значение объекта.","The property name selects its value."));
            case 17->task("value","null;0;7;2;null","5;0;7;2;5",t("Если value неизвестно, выведи 5. Иначе выведи само значение.","Print 5 when value is missing, otherwise print value."),t("Чем нулевой счёт отличается от неизвестного?","How is zero different from an unknown score?"),t("Замена нужна при null. Ноль уже является числом.","Null needs a fallback. Zero is already a value."));
            case 18->task("x","4;0;8;9;2","4;0;8;9;2",t("Запиши x очков по ключу Navi в словарь. Выведи счёт из словаря.","Store x under Navi in a dictionary and print the stored score."),t("Какой тип нужен ключу, а какой очкам?","What are the types of the key and score?"),t("Строковый ключ связывает имя с целым числом.","A string key associates a name with an integer."));
            case 19->task("name x","Navi 4;Jo 3;Navi 0;Al 2;Navi 9","4;-1;0;-1;9",t("В словаре только Navi с x очками. Выведи очки игрока name или −1, если его нет.","Only Navi has x points in the dictionary. Print the score for name or −1 if missing."),t("Как отличить отсутствующего игрока от игрока с нулём?","How can you distinguish missing players from zero scores?"),t("Наличие ключа проверяется отдельно от величины счёта.","Key membership is independent of the score."));
        }
    }
    public String goal(){return goal;}
    public String question(){return question;}
    public String reason(){return reason;}
    public String answer(int i){return answers[i];}
    public String input(int i){return lesson.topic()==12?"twice("+cases[i]+")":cases[i].replace(",",", ");}
    public String prediction(int i){return names+"  ·  "+input(i);}
    public boolean accepts(int i,String text){return text.strip().equals(answers[i]);}
    public String header(int i){
        if(lesson.topic()==12)return by("static int twice(int n) {","def twice(n):","function twice(n) {","int twice(int n) {","static int twice(int n) {");
        var fields=names.split(" ");
        var values=fields.length==1?new String[]{cases[i]}:cases[i].split(" ");
        var result=new StringJoiner("\n");
        for(int j=0;j<fields.length;j++){
            String field=fields[j],value=values[j];
            String type="int";
            if(field.equals("pair"))value="(\""+value+"\", 3)";
            else if(value.contains(",")){
                type=by(lesson.advanced()?"List<Integer>":"int[]","","","std::vector<int>",lesson.advanced()?"List<int>":"int[]");
                value=by(lesson.advanced()?"new ArrayList<>(List.of("+value+"))":"{"+value+"}",
                    "["+value+"]","["+value+"]","{"+value+"}",lesson.advanced()?"new List<int>{"+value+"}":"{"+value+"}");
            }else if(Set.of("word","name","address","key","text").contains(field)){
                type=by("String","","","std::string","string");value="\""+value+"\"";
            }else if(field.equals("value"))type="int?";
            result.add(by(type+" ","","let ",type+" ",type+" ")+field+" = "+value+(lang==1?"":";"));
        }
        return result.toString();
    }
    public int prefixLines(){
        var marker="__BODY__";
        var source=program(0,marker);
        return (int)source.substring(0,source.indexOf(marker)).chars().filter(ch->ch=='\n').count();
    }
    public String program(int i,String body){
        if(lesson.topic()==12){
            String method=header(i)+"\n"+body.indent(4)+(lang==1?"":"}\n");
            String call=input(i);
            return switch(lang){
                case 0->"class Main {\n"+method+"public static void main(String[] args){System.out.println("+call+");}}";
                case 1->method+"print("+call+")";
                case 2->method+"console.log("+call+");";
                case 3->"#include <iostream>\n"+method+"int main(){std::cout << "+call+";}";
                default->"using System;\nclass Program {\n"+method+"static void Main(){Console.WriteLine("+call+");}}";
            };
        }
        String program=Workshop.wrap(lesson,header(i)+"\n"+body);
        if(lang==3&&!lesson.advanced())program="#include <vector>\n"+program;
        return program;
    }
    /** Only require constructs explicitly requested by the task. Execution remains the primary check. */
    public String technique(String code){
        String s=code.replaceAll("(?s)\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'"," ")
            .replaceAll(lang==1?"(?m)#.*":"(?s)/\\*.*?\\*/|(?m)//.*"," ");
        int topic=lesson.topic();
        if((topic==2||topic==9||topic==11)&&!s.matches("(?s).*\\b(for|while|do|forEach)\\b.*"))
            return t("Вывод совпал. Где в программе один и тот же шаг повторяется в цикле?","Output matches. Where does your loop repeat the same step?");
        if(topic==20&&!s.matches("(?s).*\\b(add|Add|append|push|insert|push_back|emplace_back|extend|Append|concat)\\b.*")&&!s.contains("+="))
            return t("Вывод совпал. Как показать добавление заказа к списку и чтение последнего элемента?","Output matches. Where is the item appended to the list?");
        if(topic==21&&!s.toLowerCase(Locale.ROOT).matches("(?s).*\\b(sort|sorted|orderby|stable_sort|for|while)\\b.*"))
            return t("Результат совпал. Какая операция меняет порядок элементов?","Output matches. Which step sorts the items?");
        if(lang==3&&topic==24&&!s.matches("(?s).*\\bb\\b.*"))
            return t("Где создаётся отдельная копия b?","Where is the separate copy b created?");
        if(lang==3&&(topic==25||topic==27)&&!s.contains("&")&&!s.contains("ref("))
            return t("Как показать в коде, что два имени относятся к одному месту хранения?","How does your code make two names share one storage location?");
        if(lang==3&&topic==26&&!s.contains(".at")&&!s.contains("size")&&!s.contains("ssize"))
            return t("Что защитит от выхода за границы при более коротком векторе?","What guards against an index beyond a shorter vector?");
        if(lang==2&&topic==26&&!s.contains("=>"))
            return t("Результат совпал. Как записать это действие в виде стрелочной функции?","Output matches. How can you express this as an arrow function?");
        if(topic>=24&&topic<=27){
            boolean missing=switch(lang){
                case 0->!s.contains("Map")&&!s.contains("Dictionary")&&!s.contains("Properties");
                case 1->topic==24?!s.contains(","):topic!=26&&!s.contains("{")&&!s.contains("dict");
                case 2->(topic==24||topic==27)&&!code.contains("likes");
                case 4->topic==24?!s.contains("Score"):topic>=26&&!s.contains("Dictionary")&&!s.contains("Hashtable");
                default->false;
            };
            if(missing)return t("Значения совпали. Где в коде используется структура данных из задания?","The values match. Where is the requested data structure used?");
        }
        return "";
    }
    public String feedback(String[] output){
        int bad=0;
        while(bad<3&&accepts(bad,output[bad]))bad++;
        if(bad==3)return "";
        if(output[bad].isBlank())return lesson.topic()==12?t("По какому пути функция дошла до возврата?","Which path reaches the return?"):
            t("Программа ничего не показала. Где она должна вывести результат?","Nothing was printed. Where should the result be displayed?");
        if(output[bad].strip().lines().count()>1)return t("Вижу несколько строк. В какой момент должен появиться единственный итог?","I see multiple lines. When should the single result appear?");
        if(Arrays.stream(output).map(String::strip).distinct().count()==1)
            return t("Вход меняется, а вывод остаётся тем же. Где код использует ","Different inputs produced identical output. Where do you use ")+names+"?";
        return t("Посмотри на запуск №","Look at run #")+(bad+1)+". "+question;
    }
}
