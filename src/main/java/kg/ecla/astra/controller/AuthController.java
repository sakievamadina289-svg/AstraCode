package kg.ecla.astra.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.concurrent.Task;
import kg.ecla.astra.App;
import kg.ecla.astra.db.*;
import java.nio.file.Path;
import javafx.stage.FileChooser;

public class AuthController {
    @FXML private Label brand,heading,message,caption,sample,userLabel,passLabel,repeatLabel,safety;
    @FXML private TextField username,revealed;
    @FXML private PasswordField password,confirm;
    @FXML private Button submit,language,theme,restore,eye,run,motion;
    @FXML private StackPane stageArt;
    private Navi navi;
    private final javafx.animation.PauseTransition reset=new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2.4));
    @FXML private VBox form;
    
    private App app;
    private UserDao users;
    private boolean create;

    public void init(App app,UserDao users,boolean create){
        this.app=app;this.users=users;this.create=create;
        brand.setGraphic(Ui.picture("concept-"+app.mark(),35));
        navi=new Navi(app.mark(),app.motion);
        stageArt.getChildren().add(navi);
        var root=app.window().getScene().getRoot();
        root.setOnMouseMoved(e->navi.watch(2*e.getSceneX()/root.getLayoutBounds().getWidth()-1,
                2*e.getSceneY()/root.getLayoutBounds().getHeight()-1));
        for(var field:new Control[]{password,revealed,confirm,eye}){
            field.focusedProperty().addListener((o,a,b)->javafx.application.Platform.runLater(()->
                navi.coverEyes(password.isFocused()||revealed.isFocused()||confirm.isFocused()||eye.isFocused())));
        }
        username.textProperty().addListener((o,a,b)->sampleLine());
        reset.setOnFinished(e->sampleLine());
        brand.setGraphicTextGap(10);
        userLabel.setLabelFor(username);passLabel.setLabelFor(password);repeatLabel.setLabelFor(confirm);
        repeatLabel.setVisible(create);repeatLabel.setManaged(create);
        submit.setContentDisplay(ContentDisplay.RIGHT);
        submit.setGraphic(Ui.glyph("M1 8H17M11 2L17 8L11 14"));
        safety.setGraphic(Ui.glyph("M3 8H15V17H3ZM5 8V5A4 4 0 0 1 13 5V8M9 12V14"));
        revealed.textProperty().bindBidirectional(password.textProperty());
        updateEye();
        confirm.setVisible(create);confirm.setManaged(create);
        restore.setVisible(create);restore.setManaged(create);
        submit.setDefaultButton(true);labels();
    }
    private void updateEye(){
        boolean visible=revealed.isVisible();
        eye.setGraphic(Ui.glyph("M1 10Q11 -3 21 10Q11 23 1 10ZM14 10A3 3 0 1 1 8 10A3 3 0 1 1 14 10"+(visible?"M2 2L20 18":"")));
        String help=visible?t("Скрыть пароль","Hide password"):t("Показать пароль","Show password");
        eye.setAccessibleText(help);eye.setTooltip(new Tooltip(help));
    }
    @FXML private void togglePassword(){
        boolean show=!revealed.isVisible();
        revealed.setVisible(show);password.setVisible(!show);
        var active=show?revealed:password;
        passLabel.setLabelFor(active);active.requestFocus();active.end();updateEye();
    }
    private String t(String a,String b){return app.text(a,b);}
    private void labels(){
        heading.setText(create?t("Создать аккаунт","Create account"):t("С возвращением","Welcome back"));
        caption.setText(create?t("Один локальный профиль. Сохрани пароль — его нельзя восстановить.","One local profile. Keep your password safe. It cannot be recovered."):t("Войди, чтобы продолжить обучение.","Sign in to continue learning."));
        sampleLine();
        motion.setText(app.motion?"Ⅱ":"▷");
        motion.setAccessibleText(app.motion?t("Остановить анимацию","Pause motion"):t("Включить анимацию","Resume motion"));
        motion.setTooltip(new Tooltip(motion.getAccessibleText()));
        run.setAccessibleText(t("Показать результат print","Preview print output"));
        safety.setText(t("Данные хранятся на этом компьютере","Your data stays on this computer"));
        userLabel.setText(t("Имя пользователя","Username"));
        passLabel.setText(t("Пароль","Password"));
        repeatLabel.setText(t("Подтверждение пароля","Confirm password"));
        username.setPromptText(t("Введи имя","Enter your username"));
        updateEye();
        password.setPromptText(create?t("От 8 символов","At least 8 characters"):t("Введи пароль","Enter your password"));
        revealed.setPromptText(password.getPromptText());confirm.setPromptText(t("Повтори пароль","Repeat the password"));
        submit.setText(create?t("Создать аккаунт","Create account"):t("Войти","Sign in"));
        restore.setText(t("У меня есть резервная копия","Restore an existing backup"));
        language.setText(app.english?"RU":"EN");theme.setText(app.dark?"☀":"☾");message.setText("");
    }
    private String greeting(){
        String name=username.getText().strip();
        if(name.isEmpty())name=t("мир","World");
        if(name.codePointCount(0,name.length())>14)name=name.substring(0,name.offsetByCodePoints(0,14))+"…";
        return t("Привет, ","Hello, ")+name+"!";
    }
    private void sampleLine(){
        reset.stop();
        sample.setText("print(\""+greeting().replace("\\","\\\\").replace("\"","\\\"")+"\")");
    }
    @FXML private void run(){
        sample.setText(greeting());
        navi.celebrate();reset.playFromStart();
    }
    @FXML private void motion(){
        app.motion=!app.motion;
        navi.setMotion(app.motion);
        labels();
    }
    @FXML private void language(){app.english=!app.english;labels();}
    @FXML private void theme(){app.dark=!app.dark;app.theme();labels();}
    @FXML private void restore(){
        try{if(Ui.restore(app))app.auth();}
        catch(Exception e){message.setText(t("Не удалось открыть копию.","Cannot read this backup."));}
    }
    @FXML private void submit(){
        if(form.isDisabled())return;
        String name=username.getText().strip();
        if(name.isEmpty()||name.length()>32||password.getText().isEmpty()){
            message.setText(t("Введи имя (1–32 символа) и пароль.","Enter a name (1–32 characters) and password."));return;
        }
        if(create&&(password.getText().isBlank()||password.getLength()<8||!password.getText().equals(confirm.getText()))){
            message.setText(t("Минимум 8 символов. Пароли должны совпадать.","Use 8 or more characters. Passwords must match."));return;
        }
        char[] secret=password.getText().toCharArray();
        password.clear();confirm.clear();if(revealed.isVisible())togglePassword();
        form.setDisable(true);language.setDisable(true);theme.setDisable(true);
        message.setText(t("Проверяем…","Checking…"));
        // PBKDF2 is intentionally slow. Keep it off the JavaFX application thread.
        Task<UserDao.Session> task=new Task<>(){
            protected UserDao.Session call()throws Exception{
                return create?users.register(name,secret,app.dark,app.english):users.login(name,secret);
            }
        };
        task.setOnSucceeded(e->{
            ready();
            if(task.getValue()==null){message.setText(t("Неверное имя или пароль","Invalid username or password"));return;}
            try{app.enter(task.getValue());}catch(Exception ex){
                try{app.logout();}catch(Exception ignored){app.window().close();}
                app.error(t("Не удалось открыть профиль.","Unable to open profile."));
            }
        });
        task.setOnFailed(e->{
            ready();
            message.setText(task.getException() instanceof UserDao.Locked lock?
                t("Повтори через ","Try again in ")+lock.seconds+t(" с."," s."):t("Не удалось открыть базу.","Could not open database."));
        });
        Thread.startVirtualThread(task);
    }
    private void ready(){form.setDisable(false);theme.setDisable(false);language.setDisable(false);message.setText("");}
}
