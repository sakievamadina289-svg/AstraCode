package kg.ecla.astra;

import kg.ecla.astra.model.*;
import java.util.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class GmailReminderTest {
    @Test void onlyOnceOnStudyDaysAfterTheSelectedTime(){
        var now=LocalDateTime.of(2026,12,22,18,30);
        var plan=new StudyPlan(1,0,14,now.toLocalDate(),10);
        var time=now.toLocalTime();
        assertFalse(GmailReminder.due(plan,Map.of(),now.minusMinutes(1),time,""));
        assertTrue(GmailReminder.due(plan,Map.of(),now,time,""));
        assertFalse(GmailReminder.due(plan,Map.of(),now,time,"2026-12-22"));
        var progress=Map.of(plan.next(Map.of()),new Progress(1,1,"2026-12-22",false,false));
        assertFalse(GmailReminder.due(plan,progress,now,time,""));
        assertTrue(GmailReminder.due(plan,progress,now.plusDays(1),time,""));
        var light=new StudyPlan(1,2,30,now.toLocalDate(),5);
        assertFalse(GmailReminder.due(light,Map.of(light.next(Map.of()),progress.values().iterator().next()),now.plusDays(1),time,""));
    }
    @Test @org.junit.jupiter.api.condition.EnabledOnOs(org.junit.jupiter.api.condition.OS.WINDOWS)
    void readLocalSettingsWithoutSending(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir)throws Exception{
        var db=new kg.ecla.astra.db.Database(dir.resolve("study.db"));
        var auth=new kg.ecla.astra.db.UserDao(db,Clock.systemUTC());
        var now=LocalDate.now();
        try(var vault=auth.register("M","local-test-only".toCharArray(),false,false).vault()){
            var dao=new kg.ecla.astra.db.StudyDao(db,vault);
            dao.savePlan(new StudyPlan(0,0,30,now,5));
            dao.record(Lesson.key(0,0),new Progress(1,1,now.toString(),false,false));
        }
        var buffer=new java.io.ByteArrayOutputStream();
        try(var c=java.sql.DriverManager.getConnection("jdbc:sqlite:"+dir.resolve("study.db"));
            var p=c.prepareStatement("SELECT key_salt FROM users");var r=p.executeQuery();
            var out=new java.io.DataOutputStream(buffer)){
            assertTrue(r.next());
            out.writeUTF("test@example.invalid");out.writeUTF("00:00");out.writeUTF("");out.writeUTF(r.getString(1));
        }
        java.nio.file.Files.write(dir.resolve("navi-mail.dat"),
            com.sun.jna.platform.win32.Crypt32Util.cryptProtectData(buffer.toByteArray()));
        var service=new GmailReminder(dir);
        assertEquals(LocalTime.MIDNIGHT,service.settings().time());
        service.runDue();
        assertFalse(java.nio.file.Files.exists(dir.resolve("navi-sent.txt")));
    }
    @Test void onePersonalGmailAddressOnly()throws Exception{
        assertTrue(GmailReminder.validAddress("example.user1@gmail.com"));
        assertFalse(GmailReminder.validAddress("test@example.org"));
        assertFalse(GmailReminder.validAddress("a@gmail.com,b@gmail.com"));
        assertFalse(GmailReminder.validAddress("a@gmail.com\nBcc:test@gmail.com"));
        try(var smtp=jakarta.mail.Session.getInstance(new Properties()).getTransport("smtps")){
            assertFalse(smtp.isConnected());
        }
    }
}
