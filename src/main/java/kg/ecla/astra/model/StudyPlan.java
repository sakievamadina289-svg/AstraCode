package kg.ecla.astra.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** A starting chapter is a recommendation, never a credit for skipped lessons. */
public record StudyPlan(int course,int level,int days,LocalDate start,int minutes){
    public StudyPlan(int course,int level,int days,LocalDate start){
        this(course,level,days,start,0);
    }
    public static final List<Integer> MINUTES=List.of(5,10,15);
    public static final List<Integer> DURATIONS=List.of(7,14,30);
    public StudyPlan{
        if(course<0||course>=Lesson.LANGUAGES.size()||level<0||level>2||
            !DURATIONS.contains(days)||start==null||(minutes!=0&&!MINUTES.contains(minutes)))throw new IllegalArgumentException();
    }
    public int chapter(){return switch(level){case 1->2;case 2->6;default->0;};}
    public int first(){return Lesson.start(chapter());}
    public String language(){return Lesson.LANGUAGES.get(course);}
    public String levelName(boolean en){return (en?List.of("Beginner","Intermediate","Advanced"):
        List.of("Новичок","Любитель","Профи")).get(level);}
    public LocalDate deadline(){return start.plusDays(days-1);}
    public int length(){return Lesson.SIZE-first();}
    public int daysLeft(LocalDate now){return (int)Math.clamp(ChronoUnit.DAYS.between(now,deadline())+1,0,days);}
    public int remaining(Map<Integer,Progress> history){
        int left=0;
        for(int i=first();i<Lesson.SIZE;i++)if(!history.getOrDefault(Lesson.key(course,i),Progress.EMPTY).complete())left++;
        return left;
    }
    public int today(Map<Integer,Progress> history,LocalDate now){
        int done=0;
        for(int i=first();i<Lesson.SIZE;i++)if(now.toString().equals(history.getOrDefault(Lesson.key(course,i),Progress.EMPTY).solved()))done++;
        return done;
    }
    public int target(Map<Integer,Progress> history,LocalDate now){
        int left=remaining(history),done=today(history,now);
        if(left==0)return done;
        if(daysLeft(now)==0)return 1;
        // Spread short tracks across the whole period and reserve gaps for review.
        int total=scheduled(history,Lesson.SIZE);
        int due=Math.ceilDiv(total*(days-daysLeft(now)+1),days);
        int previous=total-left-done;
        if(previous>=due)return done;
        return Math.max(done,Math.min(due-previous,Math.ceilDiv(left+done,daysLeft(now))));
    }
    private int scheduled(Map<Integer,Progress> history,int end){
        int count=0;
        for(int i=first();i<end;i++){
            String date=history.getOrDefault(Lesson.key(course,i),Progress.EMPTY).solved();
            if(date==null||!LocalDate.parse(date).isBefore(start))count++;
        }
        return count;
    }
    public LocalDate chapterDate(int stage,Map<Integer,Progress> history){
        int total=scheduled(history,Lesson.SIZE);
        int units=scheduled(history,Lesson.start(stage+1));
        if(units==0||total==0)return null;
        return start.plusDays((units-1)*days/total);
    }
    public int next(Map<Integer,Progress> history){
        for(int i=first();i<Lesson.SIZE;i++){
            int key=Lesson.key(course,i);
            if(!history.getOrDefault(key,Progress.EMPTY).complete())return key;
        }
        return Lesson.key(course,Lesson.SIZE-1);
    }
    public static int recommend(int score){return score==3?2:score==2?1:0;}
}
