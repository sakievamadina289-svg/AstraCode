package kg.ecla.astra;

import kg.ecla.astra.db.*;
import kg.ecla.astra.model.*;
import kg.ecla.astra.security.Vault;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.time.*;
import java.sql.*;

class StorageTest {
    @TempDir Path dir;
    private final Clock clock=Clock.fixed(Instant.parse("2026-01-02T00:00:00Z"),ZoneOffset.UTC);
    private char[] sample(){return "test-only-secret".toCharArray();}

    @Test void persistentLock()throws Exception{
        var db=new Database(dir.resolve("test.db"));
        var auth=new UserDao(db,clock);
        assertFalse(auth.exists());
        var password=sample();
        auth.register("M",password,false,false).vault().close();
        assertEquals(0,password[0]);
        for(int i=0;i<4;i++)assertNull(auth.login("M","wrong".toCharArray()));
        assertThrows(UserDao.Locked.class,()->auth.login("X",sample()));
        assertThrows(UserDao.Locked.class,()->new UserDao(db,clock).login("M",sample()));
        var later=new UserDao(db,Clock.offset(clock,Duration.ofSeconds(30)));
        later.login("M",sample()).vault().close();
    }
    @Test void crudAndRestore()throws Exception{
        Path file=dir.resolve("local.db"),backup=dir.resolve("учёба ' snapshot.db");
        var db=new Database(file);var auth=new UserDao(db,clock);
        var vault=auth.register("M",sample(),true,false).vault();
        var dao=new StudyDao(db,vault);
        dao.save(0,4,"my private title","secret body ' OR 1=1");
        var n=dao.notes().getFirst();
        assertEquals("Python",n.language());
        try(var c=DriverManager.getConnection("jdbc:sqlite:"+file);var p=c.prepareStatement("SELECT title,body FROM notes");var r=p.executeQuery()){
            assertTrue(r.next());assertFalse(r.getString(1).contains("private"));assertFalse(r.getString(2).contains("secret"));
        }
        dao.save(n.id(),7,"edited","new text");assertEquals("edited",dao.notes().getFirst().title());
        dao.record(7,new Progress(2,1,"2026-01-01",true,false));
        db.backup(backup);dao.delete(n.id());assertTrue(dao.notes().isEmpty());
        vault.close();assertThrows(IllegalStateException.class,()->vault.seal("test","title"));
        db.restore(backup);
        try(var key=auth.login("M",sample()).vault()){
            var restored=new StudyDao(db,key);
            assertEquals("new text",restored.notes().getFirst().body());
            assertTrue(restored.progress().get(7).bookmark());
            Path corrupt=Files.writeString(dir.resolve("bad.db"),"unrelated");
            assertThrows(Exception.class,()->db.restore(corrupt));
            assertEquals(1,restored.notes().size());
            assertThrows(Exception.class,()->db.backup(file));
        }
    }
    @Test void uniqueCiphertextAndFieldBinding()throws Exception{
        try(var v=new Vault(sample(),Vault.salt())){
            String a=v.seal("same","title");assertNotEquals(a,v.seal("same","title"));
            assertThrows(java.security.GeneralSecurityException.class,()->v.open(a,"body"));
        }
    }
    @Test void feedbackCoversBothWrongChoices(){
        for(boolean english:new boolean[]{true,false})for(int id=0;id<15;id++){
            var lesson=new Lesson(id,english);
            var messages=lesson.choices().stream().map(lesson::feedback).toList();
            assertEquals(3,messages.stream().distinct().count());
            assertTrue(messages.stream().noneMatch(String::isBlank));
            assertEquals(lesson.calculation(true,lesson.parameter()),lesson.feedback(lesson.answer()));
        }
        assertTrue(new Lesson(4,true).feedback(2).contains("3 > 3"));
        assertTrue(new Lesson(5,true).feedback(12).contains("range(3)"));
    }
    @Test void curriculum(){
        for(int i=0;i<15;i++){
            var l=new Lesson(i,true);
            assertEquals(3,l.choices().stream().distinct().count());
            assertTrue(l.choices().contains(l.answer()));
            assertEquals(new int[]{5,4,7}[l.topic()],l.result(false,l.parameter()));
        }
    }
}
