package kg.ecla.astra;

import com.sun.jna.platform.win32.Crypt32Util;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.io.*;
import java.nio.file.*;
import java.sql.DriverManager;
import java.time.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import kg.ecla.astra.model.*;
import static java.nio.file.StandardCopyOption.*;

/** Device-only settings. The Windows task runs without opening a study session. */
public final class GmailReminder {
    public record Settings(String address,LocalTime time){}
    private record Account(Settings settings,String password,String owner){}
    private final Path folder,file;
    public GmailReminder(Path folder){this.folder=folder;file=folder.resolve("navi-mail.dat");}
    public boolean configured(){return Files.isRegularFile(file);}
    public Settings settings()throws Exception{
        if(!configured())return null;
        var account=read();
        if(!account.owner.equals(state().owner))throw new IOException("Different study profile");
        return account.settings;
    }
    private Account read()throws Exception{
        byte[] plain=Crypt32Util.cryptUnprotectData(Files.readAllBytes(file));
        try(var in=new DataInputStream(new ByteArrayInputStream(plain))){
            return new Account(new Settings(in.readUTF(),LocalTime.parse(in.readUTF())),in.readUTF(),in.readUTF());
        }finally{Arrays.fill(plain,(byte)0);}
    }
    private void save(Account account)throws IOException{
        var bytes=new ByteArrayOutputStream();
        try(var out=new DataOutputStream(bytes)){
            out.writeUTF(account.settings.address);out.writeUTF(account.settings.time.toString());
            out.writeUTF(account.password);out.writeUTF(account.owner);
        }
        byte[] plain=bytes.toByteArray();
        Path temp=Files.createTempFile(folder,"navi-mail-",".tmp");
        try{
            Files.write(temp,Crypt32Util.cryptProtectData(plain));
            Files.move(temp,file,ATOMIC_MOVE,REPLACE_EXISTING);
        }finally{Arrays.fill(plain,(byte)0);Files.deleteIfExists(temp);}
    }
    public static boolean validAddress(String address){
        return address.matches("(?i)[a-z0-9][a-z0-9.]{0,63}@gmail[.]com")&&!address.contains("..")&&!address.contains(".@");
    }
    public void enable(Settings settings,String password)throws Exception{
        if(!validAddress(settings.address))throw new IllegalArgumentException();
        var state=state();
        if(password.isEmpty()&&configured()){
            var old=read();
            if(old.owner.equals(state.owner)&&old.settings.address.equalsIgnoreCase(settings.address))password=old.password;
        }
        if(!password.matches("[a-zA-Z0-9]{16}"))throw new IllegalArgumentException();
        var account=new Account(settings,password,state.owner);
        // Verify credentials before changing anything. No test message is sent.
        deliver(account,null);
        byte[] old=configured()?Files.readAllBytes(file):null;
        save(account);
        try{schedule(settings.time);}
        catch(Exception ex){
            if(old==null)Files.deleteIfExists(file);else Files.write(file,old);
            throw ex;
        }
    }
    public void disable()throws Exception{
        Files.deleteIfExists(file);
        schedule(null);
    }
    private void schedule(LocalTime time)throws Exception{
        String exe=System.getProperty("jpackage.app-path");
        if(time!=null&&(exe==null||!Files.isRegularFile(Path.of(exe))))throw new IOException("Packaged app required");
        String command="""
            $ErrorActionPreference='Stop'
            $user=[System.Security.Principal.WindowsIdentity]::GetCurrent()
            $name='AstraCode-Navi-'+$user.User.Value
            if(!$env:ASTRA_CLOCK){
              if(Get-ScheduledTask -TaskName $name -ErrorAction SilentlyContinue){
                Unregister-ScheduledTask -TaskName $name -Confirm:$false
              }
              exit 0
            }
            $action=New-ScheduledTaskAction -Execute $env:ASTRA_EXE -Argument '--lesson-reminder'
            $at=[DateTime]::ParseExact($env:ASTRA_CLOCK,'HH:mm',[Globalization.CultureInfo]::InvariantCulture)
            $trigger=New-ScheduledTaskTrigger -Daily -At $at
            $who=New-ScheduledTaskPrincipal -UserId $user.Name -LogonType Interactive -RunLevel Limited
            $prefs=New-ScheduledTaskSettingsSet -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries -StartWhenAvailable -ExecutionTimeLimit (New-TimeSpan -Minutes 3)
            Register-ScheduledTask -TaskName $name -Action $action -Principal $who -Trigger $trigger -Settings $prefs -Force | Out-Null
            """;
        var shell=Path.of(System.getenv("SystemRoot"),"System32","WindowsPowerShell","v1.0","powershell.exe");
        var builder=new ProcessBuilder(shell.toString(),"-NoProfile","-NonInteractive","-WindowStyle","Hidden","-Command",command);
        builder.environment().put("ASTRA_EXE",exe==null?"":exe);
        builder.environment().put("ASTRA_CLOCK",time==null?"":time.toString());
        var p=builder.redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD).start();
        if(!p.waitFor(30,TimeUnit.SECONDS)){p.destroyForcibly();throw new IOException();}
        if(p.exitValue()!=0)throw new IOException("Task Scheduler");
    }
    private record State(String owner,boolean english,StudyPlan plan,Map<Integer,Progress> progress,boolean done){}
    private State state()throws Exception{
        Path db=folder.resolve("study.db");
        if(!Files.isRegularFile(db))throw new IOException();
        var config=new org.sqlite.SQLiteConfig();config.setReadOnly(true);
        try(var c=DriverManager.getConnection("jdbc:sqlite:"+db,config.toProperties());
            var p=c.prepareStatement("SELECT key_salt,english,course,level,days,started,minutes FROM users u JOIN study_plan s ON s.user_id=u.id JOIN daily_minutes m ON m.user_id=u.id WHERE u.id=1");
            var row=p.executeQuery()){
            if(!row.next())throw new IOException();
            var plan=new StudyPlan(row.getInt(3),row.getInt(4),row.getInt(5),LocalDate.parse(row.getString(6)),row.getInt(7));
            var history=new HashMap<Integer,Progress>();
            try(var q=c.prepareStatement("SELECT lesson_id,solved FROM progress WHERE user_id=1 AND solved IS NOT NULL");var r=q.executeQuery()){
                while(r.next())history.put(r.getInt(1),new Progress(1,1,r.getString(2),false,false));
            }
            try(var q=c.prepareStatement("SELECT 1 FROM daily_steps WHERE course=? AND day=?")){
                q.setInt(1,plan.course());q.setString(2,LocalDate.now().toString());
                try(var r=q.executeQuery()){return new State(row.getString(1),row.getBoolean(2),plan,history,r.next());}
            }
        }
    }
    static boolean due(StudyPlan plan,Map<Integer,Progress> history,LocalDateTime now,LocalTime time,String sent){
        var day=now.toLocalDate();
        return !day.toString().equals(sent)&&!now.toLocalTime().isBefore(time)&&!day.isBefore(plan.start())
            &&plan.remaining(history)>0&&plan.today(history,day)==0&&plan.target(history,day)>0;
    }
    void runDue()throws Exception{
        if(!configured())return;
        try(var lockFile=java.nio.channels.FileChannel.open(folder.resolve("mail.lock"),
                StandardOpenOption.CREATE,StandardOpenOption.WRITE);var lock=lockFile.tryLock()){
            if(lock!=null)sendIfDue();
        }
    }
    private void sendIfDue()throws Exception{
        var account=read();
        var state=state();
        if(!state.owner.equals(account.owner)||state.plan.minutes()==0)return;
        var now=LocalDateTime.now();
        Path marker=folder.resolve("navi-sent.txt");
        String last=Files.exists(marker)?Files.readString(marker).strip():"";
        if(state.done||!due(state.plan,state.progress,now,account.settings.time,last))return;
        var lesson=new Lesson(state.plan.next(state.progress),state.english);
        int minutes=state.plan.minutes();
        String text=state.english?"Hi! It’s Navi. Can you spare "+minutes+" minutes for "+lesson.language()+" today?\n\nOpen AstraCode and try “"+lesson.title()+"”. Start with one line and predict what it does.\n\nManage reminders in Profile → Gmail.":
            "Привет! Это Navi. Найдётся "+minutes+" минут на "+lesson.language()+"?\n\nОткрой AstraCode и попробуй урок «"+lesson.title()+"». Начни с одной строки и угадай, что она делает.\n\nНастроить или отключить письма можно в профиле AstraCode → Gmail.";
        deliver(account,new String[]{state.english?"Navi · Time for a lesson":"Navi · Время для урока",text});
        Files.writeString(marker,now.toLocalDate().toString());
    }
    private static void deliver(Account account,String[] content)throws Exception{
        String email=account.settings.address;
        if(!validAddress(email))throw new IllegalArgumentException();
        var props=new Properties();
        props.setProperty("mail.smtps.ssl.checkserveridentity","true");
        for(String name:List.of("connectiontimeout","timeout","writetimeout"))props.setProperty("mail.smtps."+name,"12000");
        var session=Session.getInstance(props);
        try(var smtp=session.getTransport("smtps")){
            smtp.connect("smtp.gmail.com",465,email,account.password);
            if(content==null)return;
            var message=new MimeMessage(session);
            message.setFrom(new InternetAddress(email,"Navi · AstraCode","UTF-8"));
            message.setRecipient(Message.RecipientType.TO,new InternetAddress(email,true));
            message.setSubject(content[0],"UTF-8");message.setText(content[1],"UTF-8");message.saveChanges();
            smtp.sendMessage(message,message.getAllRecipients());
        }
    }
}
