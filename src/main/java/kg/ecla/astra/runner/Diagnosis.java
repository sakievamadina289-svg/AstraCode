package kg.ecla.astra.runner;

import java.util.*;
import java.util.regex.*;
import static kg.ecla.astra.runner.LocalRunner.*;

public record Diagnosis(int line,String message) {
    private static final Pattern LOCATION=Pattern.compile(
        "(?i)(?:[\\w$]+\\.java:|main\\.cpp:|main\\.js:|main\\.py\", line |Program\\.cs\\(|Program\\.cs:line |Program\\.cs:строка )(\\d{1,6})");
    private record Tip(String tokens,String ru,String en){}
    private static final List<Tip> TIPS=List.of(
        new Tip("zerodivisionerror|dividebyzeroexception|/ by zero|division by zero|деление на ноль",
            "Делитель равен нулю. Перед делением проверь число справа от / или %. Если там ноль, обработай этот случай отдельно.",
            "The divisor is zero. Check the value after / or % before dividing and handle zero separately."),
        new Tip("indentationerror|taberror","Python определяет блоки по отступам. После if, for или def добавь четыре пробела в начале следующей строки. Не смешивай табуляцию и пробелы.",
            "Python uses indentation for blocks. Indent the line after if, for or def by four spaces. Avoid mixing tabs and spaces."),
        new Tip("expected ':'|expected ‘:’","После условия или заголовка цикла нужно двоеточие. Например, if score > 0:",
            "Add a colon after the condition or loop header, for example if score > 0:"),
        new Tip("eoferror|nosuchelementexception|endofstreamexception","Программа ждала ещё данные. Заполни поле ввода перед запуском. Для каждого чтения строки используй отдельную строку.",
            "The program expected more input. Fill in the input box before running, one line for each line read."),
        new Tip("indexoutofbounds|indexerror|indexoutofrange|out_of_range","Такого элемента нет. При длине 3 доступны индексы 0, 1 и 2. Проверь границу цикла и размер коллекции.",
            "That item is outside the collection. Three items have indexes 0, 1 and 2. Check the loop bound and size."),
        new Tip("numberformatexception|invalid literal for int|inputmismatchexception|formatexception","Вместо числа пришёл другой текст. Проверь ввод. Для целого числа подойдёт 12 без кавычек.",
            "The input could not be read as a number. For an integer, try 12 without quotes."),
        new Tip("unclosed string|unterminated string|missing terminating|cs1010|unterminated template",
            "Строка текста не закончена. Проверь, что открывающая и закрывающая кавычки совпадают.",
            "A string is unfinished. Match the opening and closing quotation marks."),
        new Tip("';' expected|expected ';'|expected ‘;’|cs1002","Проверь конец команды на этой строке и на предыдущей. После присваивания или вывода обычно нужна точка с запятой.",
            "Check the end of this line and the previous one. Assignments and print statements usually end with a semicolon."),
        new Tip("cannot find symbol|nameerror|referenceerror|not declared|cs0103|does not exist in the current context",
            "Это имя не найдено. Проверь написание и регистр букв. Убедись, что переменная объявлена до использования в этом блоке.",
            "This name is unknown. Check spelling and case, then make sure it is declared in this scope before use."),
        new Tip("typeerror|incompatible types|cannot convert|cs0029|cs0019|invalid operands",
            "Типы значений не подходят для этого действия. Текст «5» и число 5 обрабатываются по-разному. Проверь, что возвращает ввод.",
            "The types do not fit this operation. Text and numbers behave differently. Check what your input returns."),
        new Tip("nullpointerexception|nullreferenceexception|cannot read properties of null",
            "Вместо объекта получено пустое значение. Проверь, где создаётся объект и были ли введены данные.",
            "The object is missing. Check where it is created and whether input was supplied."),
        new Tip("cs5001|main method not found|entry point|winmain|undefined reference to",
            "Проверь точку входа программы. Сравни имя и параметры main или Main с образцом выбранного языка.",
            "Check the entry point. Compare the name and parameters of main or Main with the starter program."),
        new Tip("never closed|expected ')'|expected '}'|cs1513|cs1026|reached end of file|unexpected end of input|expected ‘}’|expected ‘)’",
            "Проверь пары скобок. Начни с ближайшей открывающей скобки перед указанной строкой.",
            "Check matching brackets, starting from the closest opening bracket before this line."),
        new Tip("syntaxerror|unexpected token|illegal start|expected primary-expression|cs1525",
            "Команда записана с ошибкой. Проверь место возле указателя ^, кавычки и скобки на этой и предыдущей строках.",
            "Check the code near the ^ marker, including quotes and brackets on this line and the previous one.")
    );
    public static Diagnosis explain(Result result,boolean english){
        String text=result.text();
        int line=0;
        if(result.state()==State.ERROR){
            var match=LOCATION.matcher(text);
            while(match.find()){
                line=Integer.parseInt(match.group(1));
                if(!match.group().contains(".py"))break;
            }
        }
        String note=switch(result.state()){
            case OK -> text.isBlank()?(english?"The program finished without printing. Add an output statement.":"Программа завершилась без вывода. Добавь команду печати."):
                (english?"Finished. Did the output match your prediction?":"Готово! Результат совпал с твоим прогнозом?");
            case TIMEOUT -> english?"Time is up. Check whether your loop can finish or reduce the workload.":"Время вышло. Проверь, меняется ли условие цикла, или уменьши объём работы.";
            case LIMIT -> english?"Output exceeded 64 KiB. Check what is printed inside loops.":"Вывод превысил 64 КиБ. Проверь, что печатается внутри цикла.";
            case MISSING -> (english?"Install and restart AstraCode to use ":"Установи инструмент и перезапусти AstraCode. Нужен ")+text;
            case IO -> english?"Could not start the tool. Check its installation and temporary folder.":"Не удалось запустить инструмент. Проверь его установку и доступ к временной папке.";
            case STOPPED -> english?"Stopped. You can edit the code and try again.":"Остановлено. Измени код и попробуй снова.";
            case ERROR -> {
                String lower=text.toLowerCase(Locale.ROOT);
                String tip=english?"Read the first diagnostic below. Check the highlighted area and the input.":"Посмотри на первую ошибку в консоли. Проверь код рядом с ней и входные данные.";
                for(Tip rule:TIPS)if(Arrays.stream(rule.tokens().split("\\|")).anyMatch(lower::contains)){
                    tip=english?rule.en():rule.ru();break;
                }
                yield tip;
            }
        };
        return new Diagnosis(line,note);
    }
}
