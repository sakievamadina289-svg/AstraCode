package kg.ecla.astra.db;

import java.nio.file.*;
import java.sql.*;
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
            try(var p=c.prepareStatement("INSERT OR IGNORE INTO lessons VALUES(?,?,?)")){
                for(int id=0;id<15;id++){
                    p.setInt(1,id);
                    p.setString(2,kg.ecla.astra.model.Lesson.LANGUAGES.get(id/3));
                    p.setInt(3,id%3);
                    p.executeUpdate();
                }
            }
            c.commit();
        }
    }
    private static final String[] SCHEMA={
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
                    if(!required.isEmpty())throw new IOException();
                }
                try(var p=c.prepareStatement("SELECT id FROM users WHERE id=1 AND (SELECT count(*) FROM lessons)=15");var r=p.executeQuery()){
                    if(!r.next()) throw new IOException();
                }
                try(var p=c.prepareStatement("PRAGMA foreign_key_check");var r=p.executeQuery()){
                    if(r.next())throw new IOException();
                }
            }
            Files.move(temp,file,REPLACE_EXISTING,ATOMIC_MOVE);
        }finally{Files.deleteIfExists(temp);}
    }
}
