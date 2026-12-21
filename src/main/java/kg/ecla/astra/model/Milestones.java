package kg.ecla.astra.model;

import java.time.LocalDate;
import java.util.*;

public record Milestones(int xp,int streak,int projects,List<Integer> review){
    public static Milestones from(Map<Integer,Progress> history,LocalDate today){
        var dates=new HashSet<String>();
        var review=new ArrayList<Integer>();
        int xp=0,projects=0;
        for(var entry:history.entrySet()){
            var p=entry.getValue();
            if(p.wrong())review.add(entry.getKey());
            if(!p.complete())continue;
            dates.add(p.solved());
            xp+=10;
            if(new Lesson(entry.getKey(),true).project())projects++;
        }
        review.sort(Comparator.<Integer>comparingInt(id->history.get(id).attempts()-history.get(id).hits()).reversed());
        int days=0;
        var d=dates.contains(today.toString())?today:today.minusDays(1);
        while(dates.contains(d.toString())){days++;d=d.minusDays(1);}
        return new Milestones(xp,days,projects,List.copyOf(review));
    }
}
