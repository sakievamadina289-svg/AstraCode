package kg.ecla.astra.model;

import java.time.LocalDate;
import java.util.*;

public final class CoursePath {
    private CoursePath(){}
    public record Review(LocalDate due,int level){
        public Review{
            if(level<0||level>3)throw new IllegalArgumentException();
        }
        public Review answer(boolean correct,LocalDate now){
            int step=correct?Math.min(3,level+1):0;
            return new Review(now.plusDays(new int[]{1,3,7,14}[step]),step);
        }
    }
    public static List<Integer> due(int course,Map<Integer,Progress> history,Map<Integer,Review> schedule,LocalDate today){
        var dates=new HashMap<Integer,LocalDate>();
        history.forEach((key,p)->{
            if(!p.complete()||new Lesson(key,true).course()!=course)return;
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
    public static String stage(int course,int index,boolean en){
        String[] ru={"Основы","Решения","Коллекции","Функции","Текст и данные","Списки и множества",
            List.of("Карты Java","Словари Python","Объекты JS","Ссылки C++","Типы C#").get(course),
            List.of("Stream API","Генераторы списков","Методы массива","Алгоритмы STL","Запросы LINQ").get(course)};
        String[] eng={"Basics","Decisions","Collections","Functions","Text and data","Lists and sets",
            List.of("Java maps","Python dictionaries","JS objects","C++ references","C# types").get(course),
            List.of("Stream API","Comprehensions","Array methods","STL algorithms","LINQ queries").get(course)};
        return (index+1)+"  "+(en?eng:ru)[index];
    }
}
