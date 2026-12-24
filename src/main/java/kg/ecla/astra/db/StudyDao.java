package kg.ecla.astra.db;

import kg.ecla.astra.model.*;
import kg.ecla.astra.security.Vault;
import java.util.*;
import java.time.LocalDate;

public final class StudyDao {
    private final Database db;
    private final Vault vault;
    public StudyDao(Database db,Vault vault){this.db=db;this.vault=vault;}

    public record Profile(String nickname,byte[] avatar){
        public Profile{
            nickname=nickname.strip();
            if(nickname.isBlank()||nickname.codePointCount(0,nickname.length())>32||
                    nickname.codePoints().anyMatch(Character::isISOControl)||avatar!=null&&avatar.length>300000)
                throw new IllegalArgumentException();
            if(avatar!=null)avatar=avatar.clone();
        }
        @Override public byte[] avatar(){return avatar==null?null:avatar.clone();}
    }
    public Profile profile()throws Exception{
        try(var c=db.open();var p=c.prepareStatement("SELECT coalesce(p.nickname,u.name),p.avatar FROM users u LEFT JOIN learner_profile p ON u.id=p.user_id WHERE u.id=1");var rows=p.executeQuery()){
            if(!rows.next())throw new IllegalStateException();
            return new Profile(rows.getString(1),rows.getBytes(2));
        }
    }
    public void saveProfile(Profile profile)throws Exception{
        try(var c=db.open();var p=c.prepareStatement("INSERT OR REPLACE INTO learner_profile(user_id,nickname,avatar) VALUES(1,?,?)")){
            p.setString(1,profile.nickname());p.setBytes(2,profile.avatar());p.executeUpdate();
        }
    }

    public StudyPlan plan()throws Exception{
        try(var c=db.open();var p=c.prepareStatement("SELECT course,level,days,started,COALESCE(minutes,0) FROM study_plan LEFT JOIN daily_minutes USING(user_id) WHERE user_id=1");var rows=p.executeQuery()){
            if(!rows.next())return null;
            return new StudyPlan(rows.getInt(1),rows.getInt(2),rows.getInt(3),LocalDate.parse(rows.getString(4)),rows.getInt(5));
        }
    }
    public void savePlan(StudyPlan plan)throws Exception{
        try(var c=db.open();var p=c.prepareStatement("INSERT OR REPLACE INTO study_plan(user_id,course,level,days,started) VALUES(1,?,?,?,?)")){
            c.setAutoCommit(false);
            p.setInt(1,plan.course());p.setInt(2,plan.level());p.setInt(3,plan.days());p.setString(4,plan.start().toString());
            p.executeUpdate();
            try(var time=c.prepareStatement("INSERT OR REPLACE INTO daily_minutes(user_id,minutes) VALUES(1,?)")){
                time.setInt(1,plan.minutes());time.executeUpdate();
            }
            c.commit();
        }
    }
    public List<Note> notes()throws Exception{
        var result=new ArrayList<Note>();
        String sql="SELECT n.*,l.language FROM notes n JOIN lessons l ON n.lesson_id=l.id WHERE n.user_id=1 ORDER BY updated DESC,n.id DESC";
        try(var c=db.open();var p=c.prepareStatement(sql);var r=p.executeQuery()){
            while(r.next())result.add(new Note(r.getInt("id"),r.getInt("lesson_id"),r.getString("language"),
                vault.open(r.getString("title"),"title"),vault.open(r.getString("body"),"body"),r.getString("updated")));
        }
        return result;
    }
    public void save(int id,int lesson,String title,String body)throws Exception{
        if(title.isBlank()||body.isBlank()||title.length()>100||body.length()>10000)throw new IllegalArgumentException();
        String sql=id==0?"INSERT INTO notes(lesson_id,title,body,updated,user_id) VALUES(?,?,?,?,1)"
            :"UPDATE notes SET lesson_id=?,title=?,body=?,updated=? WHERE user_id=1 AND id=?";
        try(var c=db.open();var p=c.prepareStatement(sql)){
            p.setInt(1,lesson);p.setString(2,vault.seal(title,"title"));p.setString(3,vault.seal(body,"body"));
            p.setString(4,LocalDate.now().toString());
            if(id!=0)p.setInt(5,id);
            p.executeUpdate();
        }
    }
    public void delete(int id)throws Exception{
        try(var c=db.open();var p=c.prepareStatement("DELETE FROM notes WHERE id=? AND user_id=1")){
            p.setInt(1,id);p.executeUpdate();
        }
    }
    public Map<Integer,Progress> progress()throws Exception{
        var map=new LinkedHashMap<Integer,Progress>();
        try(var c=db.open();var p=c.prepareStatement("SELECT * FROM progress WHERE user_id=1 ORDER BY last_seen DESC");var r=p.executeQuery()){
            while(r.next())map.put(r.getInt("lesson_id"),new Progress(r.getInt("attempts"),r.getInt("hits"),
                r.getString("solved"),r.getBoolean("bookmark"),r.getBoolean("last_wrong")));
        }
        return map;
    }
    public Map<Integer,CoursePath.Review> reviews()throws Exception{
        var result=new HashMap<Integer,CoursePath.Review>();
        try(var c=db.open();var p=c.prepareStatement("SELECT lesson_id,due,level FROM reviews");var rows=p.executeQuery()){
            while(rows.next())result.put(rows.getInt(1),new CoursePath.Review(LocalDate.parse(rows.getString(2)),rows.getInt(3)));
        }
        return result;
    }
    public void review(int lesson,CoursePath.Review review)throws Exception{
        try(var c=db.open();var p=c.prepareStatement("INSERT OR REPLACE INTO reviews VALUES(?,?,?)")){
            p.setInt(1,lesson);p.setString(2,review.due().toString());p.setInt(3,review.level());p.executeUpdate();
        }
    }
    public Set<LocalDate> studyDays(int course)throws Exception{
        var dates=new HashSet<LocalDate>();
        // First solves are the only reliable activity dates in older backups.
        try(var c=db.open();var p=c.prepareStatement("""
            SELECT day FROM study_days WHERE course=?
            UNION SELECT solved FROM progress JOIN lessons ON lesson_id=lessons.id
            WHERE user_id=1 AND language=? AND solved IS NOT NULL
            """)){
            p.setInt(1,course);p.setString(2,Lesson.LANGUAGES.get(course));
            try(var rows=p.executeQuery()){while(rows.next())dates.add(LocalDate.parse(rows.getString(1)));}
        }
        return Set.copyOf(dates);
    }
    public record Work(int misses,LocalDate solved,LocalDate last,LocalDate due,int level){
        public boolean done(){return solved!=null;}
        public boolean needsPractice(LocalDate now){return !due.isAfter(now);}
    }
    public Map<Integer,Work> extended(int course)throws Exception{
        var data=new HashMap<Integer,Work>();
        try(var c=db.open();var p=c.prepareStatement("SELECT unit,misses,solved,last_day,due,level FROM extended_work WHERE course=?")){
            p.setInt(1,course);
            try(var r=p.executeQuery()){
                while(r.next()){
                    int index=Objects.checkIndex(r.getInt(1),PathLab.SIZE);
                    var solved=r.getString(3);
                    data.put(index,new Work(r.getInt(2),solved==null?null:LocalDate.parse(solved),LocalDate.parse(r.getString(4)),LocalDate.parse(r.getString(5)),r.getInt(6)));
                }
            }
        }
        return data;
    }
    public void practice(int course,int unit,boolean ok,LocalDate today)throws Exception{
        Objects.checkIndex(unit,PathLab.SIZE);Objects.checkIndex(course,Lesson.LANGUAGES.size());
        var old=extended(course).get(unit);
        int misses=ok?0:1+(old==null?0:old.misses());
        int level=ok&&old!=null&&old.done()&&old.misses()==0?
            Math.min(3,old.level()+(old.needsPractice(today)?1:0)):0;
        LocalDate due=ok?today.plusDays(new int[]{1,3,7,14}[level]):today;
        if(ok&&old!=null&&!old.needsPractice(today))due=old.due();
        try(var c=db.open();var p=c.prepareStatement("""
            INSERT INTO extended_work(course,unit,misses,solved,last_day,due,level) VALUES(?,?,?,?,?,?,?)
            ON CONFLICT(course,unit) DO UPDATE SET misses=excluded.misses,solved=coalesce(extended_work.solved,excluded.solved),
            last_day=excluded.last_day,due=excluded.due,level=excluded.level""")){
            c.setAutoCommit(false);
            p.setInt(1,course);p.setInt(2,unit);p.setInt(3,misses);p.setString(4,ok?today.toString():null);
            p.setString(5,today.toString());p.setString(6,due.toString());p.setInt(7,level);p.executeUpdate();
            studyDay(c,course,today);
            if(ok)try(var day=c.prepareStatement("INSERT OR IGNORE INTO daily_steps(course,day,lesson) VALUES(?,?,?)")){
                day.setInt(1,course);day.setString(2,today.toString());day.setInt(3,Lesson.TOTAL+unit);day.executeUpdate();
            }
            c.commit();
        }
    }
    public Set<Integer> independentWork()throws Exception{
        var keys=new HashSet<Integer>();
        try(var c=db.open();var p=c.prepareStatement("SELECT lesson_id FROM independent_work");var rows=p.executeQuery()){
            while(rows.next())keys.add(rows.getInt(1));
        }
        return keys;
    }
    public void completeStep(int key,LocalDate day)throws Exception{
        int course=new Lesson(key,true).course();
        try(var c=db.open();var p=c.prepareStatement("INSERT OR IGNORE INTO daily_steps(course,day,lesson) VALUES(?,?,?)")){
            c.setAutoCommit(false);
            studyDay(c,course,day);
            p.setInt(1,course);p.setString(2,day.toString());p.setInt(3,key);p.executeUpdate();
            c.commit();
        }
    }
    public int completedStep(int course,LocalDate day)throws Exception{
        try(var c=db.open();var p=c.prepareStatement("SELECT lesson FROM daily_steps WHERE course=? AND day=?")){
            p.setInt(1,course);p.setString(2,day.toString());
            try(var r=p.executeQuery()){return r.next()?r.getInt(1):-1;}
        }
    }
    public void studyDay(int course,LocalDate day)throws Exception{
        try(var c=db.open()){studyDay(c,course,day);}
    }
    private static void studyDay(java.sql.Connection c,int course,LocalDate day)throws java.sql.SQLException{
        try(var p=c.prepareStatement("INSERT OR IGNORE INTO study_days(course,day) VALUES(?,?)")){
            p.setInt(1,course);p.setString(2,day.toString());p.executeUpdate();
        }
    }
    public Map<Integer,AdaptivePractice> pendingPractice()throws Exception{
        var rows=new HashMap<Integer,AdaptivePractice>();
        try(var c=db.open();var p=c.prepareStatement("SELECT * FROM adaptive_practice");var r=p.executeQuery()){
            while(r.next())rows.put(r.getInt("lesson_id"),new AdaptivePractice(r.getBoolean("concept"),r.getInt("misses")));
        }
        return rows;
    }
    public List<NaviMemory> memories()throws Exception{
        var rows=new ArrayList<NaviMemory>();
        try(var c=db.open();var q=c.prepareStatement("SELECT * FROM navi_memory ORDER BY resolved,repeats DESC,lesson_id,activity");var r=q.executeQuery()){
            while(r.next())rows.add(new NaviMemory(r.getInt("lesson_id"),NaviMemory.Activity.valueOf(r.getString("activity")),
                NaviMemory.Kind.valueOf(r.getString("kind")),r.getInt("part"),r.getInt("repeats"),r.getBoolean("resolved")));
        }
        return rows;
    }
    public void record(int lesson,Progress value)throws Exception{
        record(lesson,value,null,null,0);
    }
    // A null kind means the learner succeeded in this activity.
    public void record(int lesson,Progress value,NaviMemory.Activity activity,NaviMemory.Kind kind,int part)throws Exception{
        record(lesson,value,activity,kind,part,null);
    }
    public void record(int lesson,Progress value,NaviMemory.Activity activity,NaviMemory.Kind kind,int part,AdaptivePractice practice)throws Exception{
        try(var c=db.open()){
            c.setAutoCommit(false);
            try{
                if(value!=null)try(var p=c.prepareStatement("INSERT OR REPLACE INTO progress (user_id,lesson_id,attempts,hits,solved,bookmark,last_wrong,last_seen) VALUES(1,?,?,?,?,?,?,?)")){
                    p.setInt(1,lesson);p.setInt(2,value.attempts());p.setInt(3,value.hits());p.setString(4,value.solved());
                    p.setBoolean(5,value.bookmark());p.setBoolean(6,value.wrong());p.setLong(7,System.currentTimeMillis());p.executeUpdate();
                }
                if(activity==NaviMemory.Activity.WRITING&&kind==null){
                    try(var p=c.prepareStatement("INSERT OR IGNORE INTO independent_work(lesson_id) VALUES(?)")){
                        p.setInt(1,lesson);p.executeUpdate();
                    }
                }
                if(activity!=null||practice!=null)studyDay(c,new Lesson(lesson,true).course(),LocalDate.now());
                if(practice!=null){
                    try(var p=c.prepareStatement("INSERT OR REPLACE INTO adaptive_practice VALUES(?,?,?)")){
                        p.setInt(1,lesson);p.setBoolean(2,practice.concept());p.setInt(3,practice.misses());p.executeUpdate();
                    }
                }else if(value!=null&&value.complete()){
                    try(var p=c.prepareStatement("DELETE FROM adaptive_practice WHERE lesson_id=?")){
                        p.setInt(1,lesson);p.executeUpdate();
                    }
                }
                if(activity!=null)try(var p=c.prepareStatement(kind==null?
                    "UPDATE navi_memory SET resolved=1 WHERE lesson_id=? AND activity=?":
                    """
                    INSERT INTO navi_memory VALUES(?,?,?,?,1,0)
                    ON CONFLICT(lesson_id,activity) DO UPDATE SET
                    repeats=CASE WHEN kind=excluded.kind AND part=excluded.part THEN repeats+1 ELSE 1 END,
                    kind=excluded.kind,part=excluded.part,resolved=0
                    """)){
                    p.setInt(1,lesson);p.setString(2,activity.name());
                    if(kind!=null){p.setString(3,kind.name());p.setInt(4,part);}
                    p.executeUpdate();
                }
                c.commit();
            }catch(Exception ex){c.rollback();throw ex;}
        }
    }
}
