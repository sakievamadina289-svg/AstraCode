package kg.ecla.astra.model;

import java.time.LocalDate;
import java.util.*;

/** One actionable recommendation for the selected course, computed locally. */
public record DailyFocus(int key,Action action,NaviMemory mistake) {
    public enum Action { FINISH, REPAIR, REVIEW, NEXT, CHALLENGE }

    public static int streak(Set<LocalDate> days,LocalDate today){
        LocalDate end=days.contains(today)?today:today.minusDays(1);
        int count=0;
        while(days.contains(end.minusDays(count)))count++;
        return count;
    }
    public static DailyFocus choose(StudyPlan plan,Map<Integer,Progress> progress,
            Map<Integer,AdaptivePractice> pending,List<NaviMemory> memory,
            Map<Integer,CoursePath.Review> reviews,LocalDate date){
        int next=plan.next(progress);
        var unfinished=pending.keySet().stream().map(k->new Lesson(k,true))
            .filter(l->l.course()==plan.course()&&!progress.getOrDefault(l.id(),Progress.EMPTY).complete())
            .min(Comparator.comparingInt(l->l.id()==next?-1:l.position()));
        if(unfinished.isPresent())return new DailyFocus(unfinished.get().id(),Action.FINISH,null);
        var fix=memory.stream().filter(m->!m.resolved()&&new Lesson(m.lesson(),true).course()==plan.course())
            .max(Comparator.comparingInt(NaviMemory::repeats).thenComparingInt(m->m.lesson()==next?1:0));
        if(fix.isPresent())return new DailyFocus(fix.get().lesson(),Action.REPAIR,fix.get());
        if(progress.getOrDefault(next,Progress.EMPTY).wrong())return new DailyFocus(next,Action.REPAIR,null);
        var due=CoursePath.due(plan.course(),progress,reviews,date);
        boolean reviewed=reviews.entrySet().stream().anyMatch(e->new Lesson(e.getKey(),true).course()==plan.course()
            &&e.getValue().passedOn(date));
        if(!due.isEmpty()&&!reviewed)return new DailyFocus(due.getFirst(),Action.REVIEW,null);
        return new DailyFocus(next,plan.remaining(progress)==0?Action.CHALLENGE:Action.NEXT,null);
    }
}
