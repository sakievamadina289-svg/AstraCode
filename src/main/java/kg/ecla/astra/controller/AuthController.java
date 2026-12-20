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
    @FXML private Label brand,heading,message,caption;
    @FXML private TextField username;
    @FXML private PasswordField password,confirm;
    @FXML private Button submit,language,theme,restore;
    @FXML private VBox form;
    @FXML private StackPane illustration;
    private App app;
    private UserDao users;
    private boolean create;

    public void init(App app,UserDao users,boolean create){
        this.app=app;this.users=users;this.create=create;
        brand.setGraphic(Ui.picture("concept-"+app.mark(),35));
        brand.setGraphicTextGap(10);
        illustration.getChildren().add(Ui.art());
        confirm.setVisible(create);confirm.setManaged(create);
        restore.setVisible(create);restore.setManaged(create);
        submit.setDefaultButton(true);labels();
    }
    private String t(String a,String b){return app.text(a,b);}
    private void labels(){
        heading.setText(create?t("Создать аккаунт","Create account"):t("С возвращением","Welcome back"));
        caption.setText(create?t("Один локальный профиль. Сохрани пароль — его нельзя восстановить.","One local profile. Keep your password safe. It cannot be recovered."):t("Войди, чтобы продолжить обучение.","Sign in to continue learning."));
        username.setPromptText(t("Имя пользователя","Username"));
        password.setPromptText(create?t("Пароль • от 8 символов","Password • 8 or more characters"):t("Пароль","Password"));
        confirm.setPromptText(t("Повтори пароль","Confirm password"));
        submit.setText(create?t("Создать аккаунт","Create account"):t("Войти","Sign in"));
        restore.setText(t("У меня есть резервная копия","Restore an existing backup"));
        language.setText(app.english?"RU":"EN");theme.setText(app.dark?"☀":"☾");message.setText("");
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
        password.clear();confirm.clear();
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
