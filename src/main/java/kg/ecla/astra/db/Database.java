package kg.ecla.astra.db;

import java.nio.file.*;
import java.sql.*;
import kg.ecla.astra.model.Lesson;
import java.io.IOException;
import static java.nio.file.StandardCopyOption.*;

public final class Database {
    private final Path file;
    public Database(Path file) throws Exception {
        this.file=file.toAbsolutePath().normalize();
        Files.createDirectories(this.file.getParent());
        try(var c=open()) {
            c.setAutoCommit(false);
            for(String sql : SCHEMA) try(var p=c.prepareStatement(sql)){p.execute();}
            seed(c);
            c.commit();
        }
    }
    private static void seed(Connection c)throws SQLException{
        try(var p=c.prepareStatement("INSERT OR IGNORE INTO lessons VALUES(?,?,?)")){
            for(int id=0;id<Lesson.TOTAL;id++){
                var lesson=new Lesson(id,true);
                p.setInt(1,id);p.setString(2,lesson.language());p.setInt(3,lesson.topic());
                p.addBatch();
            }
            p.executeBatch();
        }
    }
    private static void validateCatalog(Connection c)throws Exception{
        int count=0;
        try(var p=c.prepareStatement("SELECT id,language,topic FROM lessons ORDER BY id");var rows=p.executeQuery()){
            while(rows.next()){
                if(count>=Lesson.TOTAL||rows.getInt(1)!=count)throw new IOException();
                var lesson=new Lesson(count++,true);
                if(!lesson.language().equals(rows.getString(2))||lesson.topic()!=rows.getInt(3))throw new IOException();
            }
        }
        if(count!=Lesson.LEGACY&&count!=Lesson.ORIGINAL&&count!=Lesson.TOTAL)throw new IOException();
        if(count<Lesson.TOTAL)seed(c);
    }
    private static final String EXT="CREATE TABLE IF NOT EXISTS extended_work(course INTEGER,unit INTEGER,misses INTEGER,solved TEXT,last_day TEXT,due TEXT,level INTEGER,PRIMARY KEY(course,unit))";
    private static final String INDEPENDENT="CREATE TABLE IF NOT EXISTS independent_work(lesson_id INTEGER PRIMARY KEY REFERENCES lessons(id))";
    private static final String STEPS="CREATE TABLE IF NOT EXISTS daily_steps(course INTEGER NOT NULL,day TEXT NOT NULL,lesson INTEGER NOT NULL,PRIMARY KEY(course,day))";
    private static final String DAYS="CREATE TABLE IF NOT EXISTS study_days(course INTEGER NOT NULL,day TEXT NOT NULL,PRIMARY KEY(course,day))";
    private static final String ADAPTIVE="CREATE TABLE IF NOT EXISTS adaptive_practice(lesson_id INTEGER PRIMARY KEY REFERENCES lessons(id),concept INTEGER NOT NULL,misses INTEGER NOT NULL CHECK(misses>=0))";
    private static final String MEMORY="CREATE TABLE IF NOT EXISTS navi_memory(lesson_id INTEGER REFERENCES lessons(id),activity TEXT NOT NULL,kind TEXT NOT NULL,part INTEGER NOT NULL,repeats INTEGER NOT NULL,resolved INTEGER NOT NULL,PRIMARY KEY(lesson_id,activity))";
    private static final String PROFILE="CREATE TABLE IF NOT EXISTS learner_profile(user_id INTEGER PRIMARY KEY REFERENCES users(id),nickname TEXT NOT NULL CHECK(length(nickname) BETWEEN 1 AND 32),avatar BLOB CHECK(length(avatar)<=300000))";
    private static final String TIME_GOAL="CREATE TABLE IF NOT EXISTS daily_minutes(user_id INTEGER PRIMARY KEY REFERENCES users(id),minutes INTEGER NOT NULL CHECK(minutes IN (0,5,10,15)))";
    private static final String PLAN="CREATE TABLE IF NOT EXISTS study_plan(user_id INTEGER PRIMARY KEY REFERENCES users(id),course INTEGER NOT NULL,level INTEGER NOT NULL,days INTEGER NOT NULL,started TEXT NOT NULL)";
    private static final String REVIEW="CREATE TABLE IF NOT EXISTS reviews(lesson_id INTEGER PRIMARY KEY REFERENCES lessons(id),due TEXT NOT NULL,level INTEGER NOT NULL)";
    private static final String[] SCHEMA={
        REVIEW,PLAN,TIME_GOAL,PROFILE,MEMORY,ADAPTIVE,DAYS,STEPS,INDEPENDENT,EXT,
        "CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY CHECK(id=1),name TEXT NOT NULL,verifier TEXT NOT NULL,key_salt TEXT NOT NULL, failures INTEGER DEFAULT 0, locked_until INTEGER DEFAULT 0,goal INTEGER DEFAULT 3,dark INTEGER DEFAULT 0,english INTEGER DEFAULT 0)",
        "CREATE TABLE IF NOT EXISTS lessons(id INTEGER PRIMARY KEY,language TEXT NOT NULL,topic INTEGER NOT NULL)",
        "CREATE TABLE IF NOT EXISTS notes(id INTEGER PRIMARY KEY,user_id INTEGER REFERENCES users(id),lesson_id INTEGER REFERENCES lessons(id),title TEXT NOT NULL,body TEXT NOT NULL,updated TEXT NOT NULL)",
        "CREATE TABLE IF NOT EXISTS progress(user_id INTEGER REFERENCES users(id),lesson_id INTEGER REFERENCES lessons(id),attempts INTEGER DEFAULT 0,hits INTEGER DEFAULT 0,solved TEXT,bookmark INTEGER DEFAULT 0,last_wrong INTEGER DEFAULT 0,last_seen INTEGER DEFAULT 0,PRIMARY KEY(user_id,lesson_id))"
    };
    Connection open() throws SQLException {
        var c=DriverManager.getConnection("jdbc:sqlite:"+file);
        try(var p=c.prepareStatement("PRAGMA foreign_keys=ON")) {p.execute();}
        catch(SQLException e){c.close();throw e;}
        return c;
    }

    // All DAO operations close their connection. VACUUM INTO takes a consistent snapshot.
    public void backup(Path target) throws Exception {
        if(Files.exists(target)&&Files.isSameFile(target,file)) throw new IOException();
        Path temp=Files.createTempFile(target.toAbsolutePath().getParent(),"astra-", ".tmp");
        try {
            try(var c=open();var p=c.prepareStatement("VACUUM INTO ?")){
                p.setString(1,temp.toString());p.execute();
            }
            Files.move(temp,target,REPLACE_EXISTING,ATOMIC_MOVE);
        } finally {Files.deleteIfExists(temp);}
    }

    // Validate a private copy before replacing the current file. Never overwrite on failure.
    public void restore(Path source) throws Exception {
        if(Files.isSameFile(file,source))throw new IOException();
        Path temp=Files.createTempFile(file.getParent(),"restore-", ".tmp");
        try{
            Files.copy(source,temp,REPLACE_EXISTING);
            try(var c=DriverManager.getConnection("jdbc:sqlite:"+temp)){
                try(var p=c.prepareStatement("PRAGMA integrity_check");var r=p.executeQuery()){
                    if(!r.next()||!"ok".equals(r.getString(1))) throw new IOException();
                }
                try(var p=c.prepareStatement("SELECT sql FROM sqlite_master WHERE name NOT LIKE 'sqlite_%'");var r=p.executeQuery()){
                    var required=new java.util.HashSet<String>();
                    for(String sql:SCHEMA) required.add(sql.replace(" IF NOT EXISTS",""));
                    while(r.next())if(!required.remove(r.getString(1)))throw new IOException();
                    // Older backups predate the review schedule. All original tables remain required.
                    required.remove(EXT.replace(" IF NOT EXISTS",""));
                    required.remove(INDEPENDENT.replace(" IF NOT EXISTS",""));
                    required.remove(STEPS.replace(" IF NOT EXISTS",""));
                    required.remove(DAYS.replace(" IF NOT EXISTS",""));
                    required.remove(ADAPTIVE.replace(" IF NOT EXISTS",""));
                    required.remove(MEMORY.replace(" IF NOT EXISTS",""));
                    required.remove(PROFILE.replace(" IF NOT EXISTS",""));
                    required.remove(TIME_GOAL.replace(" IF NOT EXISTS",""));
                    required.remove(PLAN.replace(" IF NOT EXISTS",""));
                    required.remove(REVIEW.replace(" IF NOT EXISTS",""));
                    if(!required.isEmpty())throw new IOException();
                }
                try(var p=c.prepareStatement("SELECT id FROM users WHERE id=1 ");var r=p.executeQuery()){
                    if(!r.next()) throw new IOException();
                }
                try(var p=c.prepareStatement(REVIEW)){p.execute();}
                try(var p=c.prepareStatement(PLAN)){p.execute();}
                try(var p=c.prepareStatement(EXT)){p.execute();}
                try(var p=c.prepareStatement(INDEPENDENT)){p.execute();}
                try(var p=c.prepareStatement(STEPS)){p.execute();}
                try(var p=c.prepareStatement(DAYS)){p.execute();}
                try(var p=c.prepareStatement(ADAPTIVE)){p.execute();}
                try(var p=c.prepareStatement(MEMORY)){p.execute();}
                try(var p=c.prepareStatement(PROFILE)){p.execute();}
                try(var p=c.prepareStatement(TIME_GOAL)){p.execute();}
                try(var p=c.prepareStatement("SELECT course,level,days,started FROM study_plan");var rows=p.executeQuery()){
                    while(rows.next())new kg.ecla.astra.model.StudyPlan(rows.getInt(1),rows.getInt(2),rows.getInt(3),java.time.LocalDate.parse(rows.getString(4)));
                }catch(RuntimeException badPlan){throw new IOException(badPlan);}
                validateCatalog(c);
                try(var p=c.prepareStatement("PRAGMA foreign_key_check");var r=p.executeQuery()){
                    if(r.next())throw new IOException();
                }
            }
            Files.move(temp,file,REPLACE_EXISTING,ATOMIC_MOVE);
        }finally{Files.deleteIfExists(temp);}
    }
}
