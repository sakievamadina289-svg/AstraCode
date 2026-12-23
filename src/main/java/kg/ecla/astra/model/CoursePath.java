package kg.ecla.astra.model;

import java.time.LocalDate;
import java.util.*;

public final class CoursePath {
    private CoursePath(){}
    public record Review(LocalDate due,int level){
        public Review{
            if(level<0||level>3)throw new IllegalArgumentException();
        }
        private static final int[] INTERVALS={1,3,7,14};
        public boolean passedOn(LocalDate date){return level>0&&due.equals(date.plusDays(INTERVALS[level]));}
        public Review answer(boolean correct,LocalDate now){
            int step=correct?Math.min(3,level+1):0;
            return new Review(now.plusDays(INTERVALS[step]),step);
        }
    }
    public static List<Integer> due(int course,Map<Integer,Progress> history,Map<Integer,Review> schedule,LocalDate today){
        var dates=new HashMap<Integer,LocalDate>();
        history.forEach((key,p)->{
            if(new Lesson(key,true).course()!=course||(!p.complete()&&!schedule.containsKey(key)))return;
            var review=schedule.get(key);
            var day=review==null?LocalDate.parse(p.solved()).plusDays(1):review.due();
            if(!today.isBefore(day))dates.put(key,day);
        });
        return dates.keySet().stream().sorted(Comparator.<Integer,LocalDate>comparing(dates::get)
            .thenComparingInt(i->new Lesson(i,true).position())).limit(3).toList();
    }
    public static int resume(int current,Map<Integer,Progress> history){
        var l=new Lesson(current,true);
        var mistakes=Milestones.from(history,LocalDate.now()).review();
        for(int key:mistakes)if(new Lesson(key,true).course()==l.course())return key;
        for(int i=0;i<Lesson.SIZE;i++){
            int key=Lesson.key(l.course(),(l.position()+i)%Lesson.SIZE);
            if(!history.getOrDefault(key,Progress.EMPTY).complete())return key;
        }
        return current;
    }
    public static String purpose(int c,int i,boolean en){
        var ru=List.of("Выведи результат, сохрани числа и рассчитай сдачу.","Сравни значения и выбери цену билета по возрасту.",
            "Повтори действие и сложи минуты занятий за несколько дней.","Разбери вызов функции и отбор значений по условию.",
            "Научись находить границы текста и собери бейдж из адреса.","Собери список, убери повторы и сравни крайние значения.",
            List.of("Найди цены по названию и собери чек.","Сохрани очки игроков в словаре и собери табло.","Обнови свойства объекта и оформи пост.","Различай ссылку и копию при работе с вектором.","Обработай неизвестное значение в словаре.").get(c),
            "Отбери подходящие значения, измени их и вычисли итог.");
        var english=List.of("Print a value, store numbers and calculate change.","Compare values to choose the right ticket price.",
            "Repeat an action and total several days of study.","Call a function and filter values using a condition.",
            "Find text boundaries and make a badge from an address.","Build a list, remove duplicates and compare extremes.",
            List.of("Look up prices by name and print a receipt.","Store player scores in a dictionary and build a scoreboard.","Update object properties and format a post.","Distinguish references from copies in a vector.","Handle missing dictionary values.").get(c),
            "Filter values, transform them and calculate a total.");
        return (en?english:ru).get(i);
    }
    public static String stage(int course,int index,boolean en){
        String[] ru={"Числа и вывод","Условия","Циклы и списки","Функции и отбор","Строки","Списки и множества",
            List.of("Карты Java","Словари Python","Объекты JS","Ссылки C++","Типы C#").get(course),
            List.of("Stream API","Генераторы списков","Методы массива","Алгоритмы STL","Запросы LINQ").get(course)};
        String[] eng={"Numbers and output","Conditions","Loops and lists","Functions and filters","Strings","Lists and sets",
            List.of("Java maps","Python dictionaries","JS objects","C++ references","C# types").get(course),
            List.of("Stream API","Comprehensions","Array methods","STL algorithms","LINQ queries").get(course)};
        return (index+1)+"  "+(en?eng:ru)[index];
    }
}
