package kg.ecla.astra.controller;

import java.time.LocalTime;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import kg.ecla.astra.*;
import static kg.ecla.astra.controller.Ui.*;

final class MailSettings {
    private final App app;
    private final GmailReminder service;
    private final Stage stage=new Stage();
    private final TextField email=new TextField();
    private final PasswordField secret=new PasswordField();
    private final Button enable=new Button(),remove=new Button(),close=new Button();
    private final Label status=label("","muted");
    private final ComboBox<String> hour=clock(24),minute=clock(60);
    private final VBox form=new VBox(13);
    private String t(String ru,String en){return app.text(ru,en);}
    private ComboBox<String> clock(int max){
        var box=new ComboBox<String>();
        for(int i=0;i<max;i++)box.getItems().add(String.format(java.util.Locale.ROOT,"%02d",i));
        return box;
    }
    MailSettings(App app){
        this.app=app;service=app.reminders();
        stage.initOwner(app.window());stage.initModality(Modality.WINDOW_MODAL);
        stage.getIcons().setAll(app.window().getIcons());stage.setTitle("Navi · Gmail");
        var cat=new Navi(app.mark(),app.motion);cat.setMinSize(90,72);cat.setMaxSize(90,72);
        email.setPromptText("name@gmail.com");email.setId("reminderEmail");
        secret.setId("reminderPassword");
        var help=new Hyperlink(t("Создать пароль приложения в Google","Create a Google app password"));
        help.setOnAction(e->app.getHostServices().showDocument("https://myaccount.google.com/apppasswords"));
        close.setText(t("Закрыть","Close"));close.setId("closeMail");close.setOnAction(e->stage.close());
        enable.setId("saveMail");enable.getStyleClass().add("primary");
        remove.setText(t("Отключить","Disable"));remove.getStyleClass().add("danger");
        enable.setOnAction(e->apply(false));remove.setOnAction(e->apply(true));
        form.setPadding(new Insets(18,24,24,24));
        form.getChildren().addAll(row(cat,label(t("Напоминания Gmail","Gmail reminders"),"heading"),gap(),close),
            label(t("Navi отправит письмо с твоего Gmail на этот же адрес, если за день не пройден урок по плану.",
                "Navi emails your own Gmail address from that same account on study days without a completed lesson."),"body"),
            email,secret,help,row(label(t("Каждый день в","Daily at"),"sub"),hour,label(":","sub"),minute),
            label(t("Можно закрыть AstraCode. Для отправки нужны интернет и активный сеанс Windows. Пароль приложения хранится на этом ноутбуке под защитой Windows.",
                "Windows Task Scheduler runs while you’re signed in, even with AstraCode closed. Internet required. Windows protects the app password on this device."),"muted"),
            status,row(remove,gap(),enable));
        var pane=new ScrollPane(form);pane.setFitToWidth(true);
        if(app.dark)pane.getStyleClass().add("dark");
        var scene=new Scene(pane,575,Math.min(625,app.window().getHeight()-55));
        scene.getStylesheets().setAll(app.window().getScene().getStylesheets());
        stage.setScene(scene);
        stage.setOnCloseRequest(e->{if(form.isDisabled())e.consume();});
        stage.setOnHidden(e->secret.clear());
    }
    void show(){refresh();stage.show();}
    private void refresh(){
        boolean active=service.configured();
        remove.setVisible(active);remove.setManaged(active);
        enable.setText(active?t("Сохранить время","Save reminder"):t("Включить письма","Enable email"));
        secret.setPromptText(active?t("Оставь пустым, чтобы сохранить пароль","Blank keeps your saved app password"):
            t("Пароль приложения Google · 16 символов","Google app password · 16 characters"));
        try{
            var saved=service.settings();
            LocalTime at=saved==null?LocalTime.of(19,0):saved.time();
            hour.getSelectionModel().select(at.getHour());minute.getSelectionModel().select(at.getMinute());
            email.setText(saved==null?"":saved.address());
            status.setText(active?t("Напоминание настроено на ","Reminder set for ")+at:
                t("Используй пароль приложения, а не пароль от почты.","Use an app password, not your regular password."));
        }catch(Exception e){status.setText(t("Отключи старое подключение и настрой заново.","Disable the old connection and connect again."));}
    }
    private void apply(boolean disable){
        String address=email.getText().strip();
        String password=secret.getText().replace(" ","");
        if(!disable&&(!GmailReminder.validAddress(address)||(!password.matches("[a-zA-Z0-9]{16}")&&
            !(password.isEmpty()&&service.configured())))){
            status.setText(t("Проверь адрес Gmail и пароль приложения из 16 символов.","Check your Gmail address and 16-character app password."));return;
        }
        var at=disable?LocalTime.MIDNIGHT:LocalTime.of(hour.getSelectionModel().getSelectedIndex(),minute.getSelectionModel().getSelectedIndex());
        secret.clear();form.setDisable(true);status.setText(t("Проверяю настройки…","Checking settings…"));
        var job=new Task<Void>(){
            @Override protected Void call()throws Exception{
                if(disable)service.disable();else service.enable(new GmailReminder.Settings(address,at),password);
                return null;
            }
        };
        job.setOnSucceeded(e->{form.setDisable(false);refresh();if(disable)status.setText(t("Письма отключены.","Email disabled."));});
        job.setOnFailed(e->{
            form.setDisable(false);
            if(disable)refresh();
            status.setText(job.getException() instanceof java.io.IOException?
                t("Не удалось обновить расписание Windows. Проверь доступ к планировщику.","Could not update the Windows task. Check Task Scheduler permissions."):
                t("Проверь интернет, адрес и пароль приложения Google.","Check your connection, email and Google app password."));
        });
        Thread.startVirtualThread(job);
    }
}
