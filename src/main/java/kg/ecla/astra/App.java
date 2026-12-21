package kg.ecla.astra;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.stage.Stage;
import java.nio.file.*;
import java.nio.channels.*;
import javafx.scene.control.Alert;
import kg.ecla.astra.controller.*;
import kg.ecla.astra.db.*;
import java.time.Clock;

public class App extends Application {
    private Stage window;
    private Database db;
    private UserDao users;
    private UserDao.Session session;
    private FileChannel lockFile;
    private FileLock lock;
    private final Path folder;
    public App(){this(Path.of(System.getProperty("user.home"),".astracode"));}
    App(Path folder){this.folder=folder;}
    public boolean english,dark=true,motion=true;
    public static final java.util.List<String> MARKS=java.util.List.of("Navi","Fold","Orbit","Byte","Spark","Script","Navi Terminal","A / Run","Pointer");
    public int goal=3;
    private int mark=6;
    public void setMotion(boolean on)throws java.io.IOException{
        Files.writeString(folder.resolve("motion.txt"),Boolean.toString(on));
        motion=on;
    }
    public int mark(){return mark;}
    public void setMark(int value) throws java.io.IOException{
        if(value<0||value>=MARKS.size())throw new IllegalArgumentException();
        Files.writeString(folder.resolve("navi-symbol.txt"), Integer.toString(value));
        mark=value;
        applyIcon();
    }
    private void applyIcon(){
        window.getIcons().clear();
        if(mark!=6){
            window.getIcons().add(new javafx.scene.image.Image(getClass().getResource("/icons/concept-"+mark+".png").toExternalForm()));
            return;
        }
        for(int size:new int[]{16,24,32,48,64,128,256}){
            var url=getClass().getResource("/icons/brand-"+size+".png");
            window.getIcons().add(new javafx.scene.image.Image(url.toExternalForm()));
        }
    }
    public String text(String ru,String en){return english?en:ru;}
    public static void main(String[] args){launch(args);}

    @Override public void start(Stage stage) {
        window=stage;
        try{
            Files.createDirectories(folder);
            lockFile=FileChannel.open(folder.resolve("app.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);
            lock=lockFile.tryLock();
            if(lock==null){error("AstraCode is already open.");return;}
            db=new Database(folder.resolve("study.db"));
            users=new UserDao(db,Clock.systemUTC());
            stage.setTitle("AstraCode");
            Path motionFile=folder.resolve("motion.txt");
            if(Files.isRegularFile(motionFile))motion=!"false".equals(Files.readString(motionFile).strip());
            Path appearance=folder.resolve("navi-symbol.txt");
            if(Files.isRegularFile(appearance)){
                try{int saved=Integer.parseInt(Files.readString(appearance).strip());
                    if(saved>=0&&saved<MARKS.size())mark=saved;}
                catch(java.io.IOException|NumberFormatException ignored){mark=6;}
            }
            applyIcon();
            stage.setMinWidth(940);stage.setMinHeight(660);
            var bounds=javafx.stage.Screen.getPrimary().getVisualBounds();
            stage.setScene(new Scene(new javafx.scene.layout.StackPane(),Math.min(1300,bounds.getWidth()-40),Math.min(820,bounds.getHeight()-80)));
            stage.getScene().getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
            auth();
            stage.show();
        }catch(Exception e){error("AstraCode could not start. Check your home folder and app files.");}
    }
    private FXMLLoader load(String name)throws Exception{
        var loader=new FXMLLoader(getClass().getResource("/"+name+".fxml"));
        Parent root=loader.load();
        window.getScene().setRoot(root);
        theme();
        return loader;
    }
    public void auth()throws Exception{
        boolean signUp=!users.exists();
        AuthController control=load("auth").getController();
        control.init(this,users,signUp);
    }
    public void enter(UserDao.Session s)throws Exception{
        session=s;english=s.english();dark=s.dark();goal=s.goal();
        MainController control=load("main").getController();
        control.init(this,db,new StudyDao(db,s.vault()),s.name());
    }
    public void theme(){
        window.getScene().getRoot().getStyleClass().remove("dark");
        if(dark)window.getScene().getRoot().getStyleClass().add("dark");
    }
    public void preferences()throws Exception{users.preferences(goal,dark,english);theme();}
    private void clear(){
        if(session!=null)session.vault().close();
        session=null;goal=3;
    }
    public void logout()throws Exception{
        clear();
        window.getScene().setRoot(new javafx.scene.layout.StackPane());
        auth();
    }
    public GmailReminder reminders(){return new GmailReminder(folder);}
    public Database database(){return db;}
    public Stage window(){return window;}
    public void error(String text){var a=new Alert(Alert.AlertType.ERROR,text);a.setHeaderText(null);a.showAndWait();}
    @Override public void stop()throws Exception{
        clear();if(lock!=null)lock.close();if(lockFile!=null)lockFile.close();
    }
}

