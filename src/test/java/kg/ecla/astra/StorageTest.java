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
import java.util.Set;

class StorageTest {
    @TempDir Path dir;
    private final Clock clock=Clock.fixed(Instant.parse("2026-01-02T00:00:00Z"),ZoneOffset.UTC);
    private char[] sample(){return "test-only-secret".toCharArray();}

    @Test void dayHistoryIncludesOlderSolvesAndChecksButNotLessonViews()throws Exception{
        var path=dir.resolve("days.db");
        var db=new Database(path);
        try(var vault=new UserDao(db,clock).register("Test",sample(),false,false).vault()){
            var dao=new StudyDao(db,vault);
            int key=Lesson.key(0,0);
            dao.record(key,Progress.EMPTY);
            assertTrue(dao.studyDays(0).isEmpty());
            var day=LocalDate.now().minusDays(1);
            dao.record(key,new Progress(1,1,day.toString(),false,false));
            dao.record(key,null,NaviMemory.Activity.RECALL,NaviMemory.Kind.CONCEPT,0);
            dao.studyDay(0,LocalDate.now());
            assertEquals(Set.of(day,LocalDate.now()),dao.studyDays(0));
            assertTrue(dao.studyDays(1).isEmpty());
            assertEquals(-1,dao.completedStep(0,day));
            dao.completeStep(key,day);
            dao.completeStep(Lesson.key(0,1),day);
            assertEquals(-1,dao.completedStep(1,day));
            dao.record(key,null,NaviMemory.Activity.WRITING,NaviMemory.Kind.OUTPUT,0);
            assertTrue(dao.independentWork().isEmpty());
            dao.record(key,null,NaviMemory.Activity.WRITING,null,0);
            dao.practice(1,47,false,day);
            assertEquals(1,dao.extended(1).get(47).misses());
            assertFalse(dao.extended(1).get(47).done());
            dao.practice(1,47,true,day);
            dao.practice(1,47,true,day.plusDays(1));
            assertEquals(day.plusDays(4),dao.extended(1).get(47).due());
            assertTrue(dao.extended(0).isEmpty());
            var backup=dir.resolve("days-backup.db");
            db.backup(backup);dao.studyDay(0,day.minusDays(1));db.restore(backup);
            assertEquals(2,dao.studyDays(0).size());
            assertEquals(Set.of(key),dao.independentWork());
            assertEquals(day,dao.extended(1).get(47).solved());
            assertEquals(key,dao.completedStep(0,day));
        }
    }

    @Test void pendingPracticeSurvivesBackupAndClearsWithCompletion()throws Exception{
        var path=dir.resolve("adaptive.db");
        var backup=dir.resolve("pending.db");
        var db=new Database(path);
        var users=new UserDao(db,clock);
        try(var vault=users.register("Test",sample(),false,false).vault()){
            var dao=new StudyDao(db,vault);
            var state=new AdaptivePractice(true,1);
            var waiting=new Progress(3,1,null,false,true);
            dao.record(0,waiting,null,null,0,state);
            dao.record(0,waiting);
            assertEquals(state,new StudyDao(new Database(path),vault).pendingPractice().get(0));
            db.backup(backup);
            dao.record(0,new Progress(4,2,"2026-12-02",false,false));
            assertTrue(dao.pendingPractice().isEmpty());
            db.restore(backup);
            assertEquals(state,dao.pendingPractice().get(0));
            assertFalse(dao.progress().get(0).complete());
        }
    }

    @Test void naviUsesLessonSpecificQuestionsAcrossCourses(){
        for(boolean english:new boolean[]{false,true})for(int key=0;key<Lesson.TOTAL;key++){
            var l=new Lesson(key,english);
            var quiz=Recall.forUnit(l);
            assertNotEquals(quiz.answer(),quiz.other());
            if(l.workshop())continue;
            for(int pick:l.choices())if(pick!=l.answer()){
                var kind=NaviMemory.prediction(l,pick);
                var memory=new NaviMemory(key,NaviMemory.Activity.PRACTICE,kind,0,1,false);
                assertFalse(memory.question(english).contains(Integer.toString(l.answer())));
                assertNotEquals(quiz.question(),memory.checkpoint(l).question());
            }
        }
    }

    @Test void naviKeepsMistakesAcrossSessionsAndSeparatesActivities()throws Exception{
        Path path=dir.resolve("navi.db"),copy=dir.resolve("copy.db");
        var db=new Database(path);
        var auth=new UserDao(db,clock);
        int key=Lesson.key(0,1);
        var practice=NaviMemory.Activity.PRACTICE;
        try(var vault=auth.register("Test",sample(),false,false).vault()){
            var dao=new StudyDao(db,vault);
            assertTrue(dao.memories().isEmpty());
            dao.record(key,Progress.EMPTY,practice,NaviMemory.Kind.START,0);
            dao.record(key,Progress.EMPTY,practice,NaviMemory.Kind.START,0);
            dao.record(key,Progress.EMPTY);
            assertEquals(2,dao.memories().getFirst().repeats());
            dao.record(key,null,NaviMemory.Activity.WRITING,NaviMemory.Kind.OUTPUT,0);
            db.backup(copy);
            dao.record(key,null,practice,NaviMemory.Kind.TWICE,0);
            assertEquals(1,dao.memories().getFirst().repeats());
            db.restore(copy);
        }
        try(var vault=auth.login("Test",sample()).vault()){
            var dao=new StudyDao(db,vault);
            assertEquals(2,dao.memories().getFirst().repeats());
            dao.record(key,Progress.EMPTY,practice,null,0);
            assertFalse(dao.memories().getFirst().resolved());
            assertTrue(dao.memories().getLast().resolved());
            assertEquals(NaviMemory.Kind.START,dao.memories().getLast().kind());
        }
    }

    @Test void nicknameAndPhotoSurviveRestoreWithoutRenamingLogin()throws Exception{
        Path path=dir.resolve("profile.db"),backup=dir.resolve("profile-copy.db");
        var db=new Database(path);
        var users=new UserDao(db,clock);
        try(var vault=users.register("user",sample(),false,false).vault()){
            var dao=new StudyDao(db,vault);
            assertEquals("user",dao.profile().nickname());
            assertNull(dao.profile().avatar());
            assertThrows(IllegalArgumentException.class,()->new StudyDao.Profile("  ",null));
            byte[] png=getClass().getResourceAsStream("/icons/brand-32.png").readAllBytes();
            dao.saveProfile(new StudyDao.Profile("  Мади  ",png));
            db.backup(backup);
            dao.saveProfile(new StudyDao.Profile("New",null));
            assertNull(dao.profile().avatar());
            db.restore(backup);
            assertArrayEquals(png,dao.profile().avatar());
        }
        var session=users.login("user",sample());
        try(var vault=session.vault()){
            assertEquals("Мади",new StudyDao(db,vault).profile().nickname());
        }
    }

    @Test void planSurvivesRestartAndRestoreWithoutAwardingLessons()throws Exception{
        Path path=dir.resolve("planned.db"),copy=dir.resolve("plan-copy.db");
        var db=new Database(path);
        var auth=new UserDao(db,clock);
        try(var vault=auth.register("M",sample(),false,false).vault()){
            var dao=new StudyDao(db,vault);
            assertNull(dao.plan());
            var plan=new StudyPlan(1,1,14,LocalDate.of(2026,12,21),15);
            dao.savePlan(plan);
            assertEquals(plan,new StudyDao(new Database(path),vault).plan());
            assertTrue(dao.progress().isEmpty());
            db.backup(copy);
            dao.savePlan(new StudyPlan(3,2,7,plan.start()));
            db.restore(copy);
            assertEquals(plan,dao.plan());
        }
    }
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
    @Test void fullCourse(){
        var keys=new java.util.HashSet<Integer>();
        int projects=0;
        for(int i=0;i<Lesson.TOTAL;i++){
            int id=Lesson.ordered(i);
            assertTrue(keys.add(id));
            var unit=new Lesson(id,true);
            assertEquals(i/Lesson.SIZE,unit.course());
            assertEquals(i%Lesson.SIZE,unit.position());
            if(unit.project())projects++;
            if(!unit.workshop())continue;
            for(int n=0;n<3;n++){
                var lab=unit.lab(n);
                var ru=new Lesson(id,false).lab(n);
                assertEquals(lab.runnable(),ru.runnable());
                assertEquals(lab.output(),ru.output());
                assertFalse(lab.runnable().contains("~"));
                assertFalse(lab.runnable().contains("【"));
                assertTrue(lab.answers().size()>=(unit.project()?3:1));
                for(int k=0;k<lab.answers().size();k++){
                    assertTrue(lab.accepts(k,lab.answers().get(k)));
                    assertFalse(lab.accepts(k,"wrong token"));
                }
                assertTrue(lab.accepts(lab.answers().size(),lab.output()));
            }
        }
        assertEquals(40,projects);
    }
    @Test void restoreVersion15AndKeepReviewSchedule()throws Exception{
        var path=dir.resolve("prior.db");
        var db=new Database(path);
        var user=new UserDao(db,clock).register("M",sample(),true,true);
        var dao=new StudyDao(db,user.vault());
        dao.save(0,79,"Last","C#");
        dao.record(79,new Progress(1,1,"2026-12-20",true,false));
        try(var c=DriverManager.getConnection("jdbc:sqlite:"+path);var statement=c.createStatement()){
            statement.executeUpdate("DROP TABLE reviews");
            statement.executeUpdate("DROP TABLE study_plan");
            statement.executeUpdate("DROP TABLE daily_minutes");
            statement.executeUpdate("DELETE FROM lessons WHERE id>=80");
        }
        var backup=dir.resolve("before.db");
        db.backup(backup);
        db=new Database(path);
        db.restore(backup);
        dao=new StudyDao(db,user.vault());
        assertEquals("C#",dao.notes().getFirst().language());
        assertTrue(dao.progress().get(79).bookmark());
        assertEquals(79,Lesson.key(4,14));
        dao.save(0,159,"Last new","Test");
        var review=new CoursePath.Review(LocalDate.now().plusDays(3),1);
        dao.review(79,review);
        var updated=dir.resolve("after.db");
        db.backup(updated);
        db.restore(updated);
        assertEquals(review,dao.reviews().get(79));
        user.vault().close();
    }
    @Test void upgradeAndRestoreOriginalCourse()throws Exception{
        var path=dir.resolve("legacy.db");
        var db=new Database(path);
        var user=new UserDao(db,clock).register("M",sample(),true,true);
        var dao=new StudyDao(db,user.vault());
        dao.save(0,14,"loops","C#");
        dao.record(4,new Progress(1,1,"2026-12-20",true,false));
        try(var c=DriverManager.getConnection("jdbc:sqlite:"+path);var p=c.prepareStatement("DELETE FROM lessons WHERE id>=15")){
            p.executeUpdate();
        }
        var old=dir.resolve("old.db");db.backup(old);
        db=new Database(path);
        dao=new StudyDao(db,user.vault());
        dao.save(0,79,"New","Test");
        db.restore(old);
        assertEquals(1,dao.notes().size());
        assertEquals("C#",dao.notes().getFirst().language());
        assertTrue(dao.progress().get(4).complete());
        dao.save(0,79,"New","Restored");
        user.vault().close();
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
