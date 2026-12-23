package kg.ecla.astra.model;

import java.util.List;

/** Pending mastery check. Only a prediction on a fresh example completes this step. */
public record AdaptivePractice(boolean concept,int misses) {
    public AdaptivePractice {
        if(misses<0)throw new IllegalArgumentException();
    }
    public static AdaptivePractice afterCorrection(int key,Progress previous,List<NaviMemory> memory){
        if(previous.complete())return null;
        int attempts=previous.attempts()-previous.hits();
        int difficulties=memory.stream().filter(m->m.lesson()==key)
            .mapToInt(NaviMemory::repeats).sum();
        int evidence=Math.max(attempts,difficulties);
        return evidence==0?null:new AdaptivePractice(evidence>=2,0);
    }
    public AdaptivePractice next(boolean correct){
        if(correct)return concept?new AdaptivePractice(false,misses):null;
        return new AdaptivePractice(true,concept?misses:misses+1);
    }
    public static String hint(Lesson l){
        boolean en=l.en();
        return switch(l.topic()){
            case 0 -> en?"Write down score before +=. Which value is added, and how many times?":"Запиши score до +=. Какое число прибавляется и сколько раз?";
            case 1 -> en?"Compare the price and threshold. Does the comparison include equality?":"Сравни цену с порогом. Подходит ли равенство под этот знак сравнения?";
            case 2,9,11 -> en?"List the counter values. Beside each one write the updated total.":"Выпиши значения счётчика. Рядом с каждым запиши, как изменилась сумма.";
            case 3 -> en?"Find the opening and closing quotes. Which characters are inside them?":"Найди обе кавычки. Какие символы между ними?";
            case 4,5,8 -> en?"Work out the price or quantity first. Which operation uses it next?":"Сначала посчитай стоимость или количество. В какое действие подставишь результат?";
            case 6 -> en?"Make as many complete groups as possible. What stays outside the groups?":"Собери все полные группы. Что останется за их пределами?";
            case 7,14,15,29,31 -> en?"Mark which values pass the condition. What do you do with each match?":"Отметь значения, которые проходят проверку. Что нужно сделать с каждым из них?";
            case 10,13,16,17,19,20 -> en?"Number the positions from zero. Which positions does the code use?":"Пронумеруй позиции с нуля. К каким из них обращается код?";
            case 12 -> en?"Substitute the argument for the parameter. What does the function return?":"Подставь аргумент вместо параметра. Что вернёт функция?";
            case 18 -> en?"Mark where text becomes a number. When does addition happen?":"Отметь, где текст становится числом. В какой момент выполняется сложение?";
            case 24,25,26,27,28,30 -> new LogicLab(l).question();
            case 21,22,23 -> en?"Write out the collection after each change. Which elements remain?":"Запиши коллекцию после каждого изменения. Какие элементы в ней остались?";
            default -> en?"Locate the output statement. Trace the values it reads, one line at a time.":"Найди команду вывода. Проследи по строкам, как менялись значения, которые она выводит.";
        };
    }
    public record Example(String code,String output){
        public boolean accepts(String input){return output.equals(input.strip());}
    }
    public Example example(Lesson lesson){
        boolean alternate=misses%2==1;
        if(lesson.workshop()){
            var lab=lesson.lab(alternate?0:2);
            return new Example(lab.example(),lab.output());
        }
        int start=switch(lesson.topic()){
            case 0 -> alternate?14:11;
            case 1 -> alternate?12:4;
            default -> alternate?12:9;
        };
        int parameter=switch(lesson.topic()){
            case 0 -> alternate?5:3;
            case 1 -> alternate?9:4;
            default -> alternate?4:2;
        };
        return new Example(lesson.codeFrom(start,parameter),Integer.toString(lesson.resultFrom(start,parameter)));
    }
}
