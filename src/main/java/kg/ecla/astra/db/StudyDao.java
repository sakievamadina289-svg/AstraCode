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
    public void record(int lesson,Progress value)throws Exception{
        try(var c=db.open();var p=c.prepareStatement("INSERT OR REPLACE INTO progress (user_id,lesson_id,attempts,hits,solved,bookmark,last_wrong,last_seen) VALUES(1,?,?,?,?,?,?,?)")){
            p.setInt(1,lesson);p.setInt(2,value.attempts());p.setInt(3,value.hits());p.setString(4,value.solved());
            p.setBoolean(5,value.bookmark());p.setBoolean(6,value.wrong());p.setLong(7,System.currentTimeMillis());p.executeUpdate();
        }
    }
}
