package kg.ecla.astra.controller;

import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.*;
import javafx.util.Duration;
import kg.ecla.astra.App;
import kg.ecla.astra.model.Walkthrough;
import java.util.*;
import static kg.ecla.astra.controller.Ui.*;

/** The cursor is the only playback state. Seeking never reruns code or changes progress. */
final class TracePlayer {
    private final App app;
    private final Walkthrough trace;
    private final Stage stage=new Stage();
    private final VBox listing=new VBox(2),memory=new VBox(5);
    private final Label counter=label("","tag"),note=label("","body"),output=label("","machineValue"),
        detail=label("","machineValue"),lineNumber=label("","tag");
    private final Button play,back,next;
    private final ProgressBar rail=new ProgressBar();
    private final PauseTransition timer=new PauseTransition();
    private final Navi cat;
    private final Region marker=new Region();
    private final TranslateTransition glide=new TranslateTransition(Duration.millis(315),marker);
    private final ComboBox<String> speed=new ComboBox<>();
    private int cursor;
    private boolean running;
    private String t(String ru,String en){return app.text(ru,en);}
    private Button action(String id,String title,String style,Runnable run){
        var button=new Button(title);
        button.setId(id);button.getStyleClass().add(style);
        button.setOnAction(e->run.run());
        return button;
    }
    TracePlayer(App app,Walkthrough trace){
        this.app=app;this.trace=trace;
        cat=new Navi(app.mark(),app.motion);
        cat.setMinSize(92,74);cat.setPrefSize(92,74);cat.setMaxSize(92,74);
        stage.initOwner(app.window());stage.initModality(Modality.WINDOW_MODAL);
        stage.getIcons().setAll(app.window().getIcons());
        stage.setTitle("AstraCode  ·  "+t("Разбор с Navi","Trace with Navi"));
        var title=row(languageIcon(trace.lesson().course(),32),
            label(trace.lesson().title(),"heading"),gap(),counter,
            action("traceClose",t("Закрыть","Close"),"outline",stage::close));
        rail.setMaxWidth(Double.MAX_VALUE);
        var header=new VBox(14,title,rail);
        header.setPadding(new Insets(18,24,12,24));
        int n=0;
        for(String source:trace.code()){
            var flow=new TextFlow();
            for(String part:source.split("(?=\\b)|(?<=\\b)")){
                var token=new Text(part);
                token.getStyleClass().add(part.matches("[0-9]+")?"literal":
                    part.matches("let|int|if|for|range|in|def|return|function|static|var|const|new|String")?"keyword":"normal");
                flow.getChildren().add(token);
            }
            flow.setMinWidth(0);flow.setMaxHeight(Region.USE_PREF_SIZE);
            var number=label(""+(++n),"codeHead");number.setPrefWidth(26);number.setMinWidth(26);
            var line=row(number,expand(flow));line.getStyleClass().add("walkLine");
            listing.getChildren().add(line);
        }
        listing.setMaxWidth(Double.MAX_VALUE);
        marker.getStyleClass().add("walkMarker");marker.setManaged(false);marker.setMouseTransparent(true);
        var pane=new StackPane(marker,listing);
        listing.layoutBoundsProperty().addListener((o,a,b)->align(false));
        listing.getChildren().forEach(line->line.layoutYProperty().addListener((o,a,b)->align(false)));
        var code=box("editor",row(label(trace.lesson().language(),"codeHead"),gap(),label(t("Пример урока","Lesson example"),"codeHead")),pane);
        code.setMinWidth(320);
        var terminal=box("editor",label(t("Консоль","Console"),"codeHead"),output);
        output.setId("traceOutput");terminal.setSpacing(2);
        var left=new VBox(12,code,terminal);left.setPrefWidth(525);
        var variables=box("card",label(t("Переменные","Variables"),"sub"),memory);
        memory.setId("traceMemory");variables.setSpacing(8);
        note.setId("traceExplanation");detail.setId("traceDetail");
        var mascot=row(cat,label("Navi","sub"),gap(),lineNumber);
        var mentor=box("card",mascot,note,detail);
        mentor.setSpacing(8);
        var right=new VBox(12,variables,mentor);right.setPrefWidth(390);right.setMinWidth(310);
        var body=row(expand(left),expand(right));
        body.setAlignment(Pos.TOP_LEFT);body.setFillHeight(false);
        body.setPadding(new Insets(4,24,12,24));body.setSpacing(16);
        var scroll=new ScrollPane(body);scroll.setFitToWidth(true);
        play=action("tracePlay","","primary",this::toggle);
        play.setPrefWidth(162);
        back=action("traceBack",t("‹  Назад","‹  Back"),"outline",()->seek(cursor-1));
        next=action("traceNext",t("Далее  ›","Next  ›"),"outline",()->seek(cursor+1));
        speed.getItems().addAll("0.5×","1×","2×");speed.getSelectionModel().select(1);
        speed.setId("traceSpeed");speed.setOnAction(e->{if(running)schedule();});
        var foot=row(action("traceReset",t("С начала","Restart"),"plain",()->seek(0)),
            gap(),back,play,next,gap(),label(t("Скорость","Speed"),"muted"),speed);
        foot.setPadding(new Insets(14,24,18,24));
        var root=new BorderPane(scroll,header,null,foot,null);
        root.getStyleClass().add("walkthrough");
        if(app.dark)root.getStyleClass().add("dark");
        var scene=new Scene(root,Math.min(1030,app.window().getWidth()-32),Math.min(600,app.window().getHeight()-70));
        scene.getStylesheets().setAll(app.window().getScene().getStylesheets());
        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED,e->{
            if(speed.isShowing()||speed.isFocused()&&e.getCode()!=KeyCode.ESCAPE)return;
            if(e.getCode()==KeyCode.ESCAPE)stage.close();
            else if(e.getCode()==KeyCode.RIGHT)seek(cursor+1);
            else if(e.getCode()==KeyCode.LEFT)seek(cursor-1);
            else if(e.getCode()==KeyCode.SPACE)toggle();
            else return;
            e.consume();
        });
        timer.setOnFinished(e->{
            if(!running)return;
            showStep(cursor+1);
            if(running)schedule();
        });
        stage.setScene(scene);stage.setMinWidth(810);stage.setMinHeight(510);
        stage.setOnHidden(e->{stop();glide.stop();});
        stage.focusedProperty().addListener((o,had,has)->{if(!has)stop();});
    }
    void show(){
        showStep(0);
        stage.show();
        align(false);
        play.requestFocus();
        Motion.reveal(note,app.motion);
    }
    private boolean last(){return cursor==trace.steps().size()-1;}
    private void controls(){
        play.setText(running?t("Пауза","Pause"):last()?t("Повторить","Replay"):t("▶  Запустить","▶  Play"));
        next.setDisable(last());back.setDisable(cursor==0);
    }
    private void stop(){timer.stop();running=false;controls();}
    private void seek(int index){
        stop();
        if(index>=0&&index<trace.steps().size())showStep(index);
    }
    private void toggle(){
        if(running){stop();return;}
        if(last())showStep(0);
        running=true;controls();schedule();
    }
    private void schedule(){
        timer.stop();
        double factor=switch(speed.getSelectionModel().getSelectedIndex()){case 0->2;case 2->.5;default->1;};
        timer.setDuration(Duration.millis(Math.clamp(note.getText().length()*48,2500,6700)*factor));
        timer.playFromStart();
    }
    private void align(boolean animate){
        var line=listing.getChildren().get(trace.steps().get(cursor).line());
        if(line.getLayoutBounds().getHeight()==0)return;
        double origin=marker.getTranslateY();glide.stop();
        marker.resize(listing.getWidth(),line.getLayoutBounds().getHeight());
        double y=line.getLayoutY();
        if(!animate){marker.setTranslateY(y);return;}
        glide.setFromY(origin);glide.setToY(y);
        glide.setInterpolator(Interpolator.SPLINE(.2,.65,.25,1));glide.playFromStart();
    }
    private void showStep(int index){
        cursor=index;
        if(last())stop();
        var frame=trace.steps().get(index);
        var before=index==0?Map.<String,String>of():trace.steps().get(index-1).values();
        align(app.motion);
        counter.setText(t("Шаг ","Step ")+(index+1)+" / "+trace.steps().size());
        rail.setProgress((index+1d)/trace.steps().size());
        lineNumber.setText(t("Строка ","Line ")+(frame.line()+1));
        memory.getChildren().clear();
        frame.values().forEach((name,value)->{
            String previous=before.get(name);
            boolean changed=!value.equals(previous);
            var cell=label(changed&&previous!=null?previous+"  →  "+value:value,"walkValue");
            var field=row(label(name,"walkName"),gap(),cell);
            field.getStyleClass().add(changed?"walkChange":"walkStable");
            memory.getChildren().add(field);
            if(changed)Motion.reveal(cell,app.motion);
        });
        if(frame.values().isEmpty())memory.getChildren().add(label(trace.lesson().topic()==3?t("Здесь выводим текст напрямую.","This prints text directly."):t("Пока нет значений.","No values yet."),"muted"));
        note.setText(trace.explain(index));
        detail.setText(frame.detail());
        detail.setManaged(!note.getText().equals(frame.detail())&&!last());
        detail.setVisible(detail.isManaged());
        output.setText(last()?trace.output():t("Пока пусто","No output yet"));
        output.setOpacity(last()?1:.55);
        Motion.reveal(note,app.motion);
        if(last()){Motion.reveal(output,app.motion);cat.celebrate();}
        else cat.watch(-.8,-.3);
        controls();
    }
}
