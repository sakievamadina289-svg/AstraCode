package kg.ecla.astra.controller;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.scene.input.*;
import java.util.*;
import java.util.function.*;
import kg.ecla.astra.model.*;
import static kg.ecla.astra.controller.Ui.*;

/** One editor for authored examples, input experiments and guided builds. */
final class WorkshopPanel {
    private final Runnable studied;
    WorkshopPanel(Runnable studied){this.studied=studied;}
    private int variant,round=1;
    private Runnable reveal=()->{};
    private boolean attempted;
    boolean attempted(){return attempted;}
    void onAttempt(Runnable action){reveal=action;}
    private boolean solved,english,motion;
    private final List<String> entries=new ArrayList<>();
    private final VBox lines=new VBox(6);
    private Workshop unit;
    private String t(String ru,String en){return english?en:ru;}
    void reset(){variant=0;round=1;clear();}
    private void clear(){solved=false;attempted=false;reveal=()->{};entries.clear();}
    private Button action(String text,String style,Runnable run){
        var b=new Button(text);
        b.getStyleClass().add(style);
        b.setOnAction(e->run.run());
        return b;
    }
    void load(Lesson lesson,int index){activeLesson=lesson;unit=lesson.lab(index);english=lesson.en();}
    VBox panel(Lesson lesson,int tab,boolean animate,boolean celebrating,Runnable refresh,IntConsumer mode,BiFunction<NaviMemory.Kind,Integer,NaviMemory> record,Runnable next,Runnable coach,Runnable write){
        english=lesson.en();motion=animate;
        load(lesson,tab==1?variant:round);
        if(tab==1){
            var cases=row();
            for(int i=0;i<3;i++){
                int n=i;
                cases.getChildren().add(expand(action(""+(i+1),i==variant?"selected":"outline",()->{int shift=n-variant;variant=n;refresh.run();Motion.page(lines,shift,motion);})));
            }
            return box("card",label(t("Три примера","Three examples"),"sub"),cases,
                label(t("Сравни исходные данные слева. Как изменится результат?","Compare the inputs on the left. How does the result change?"),"body"),
                predict(),
                expand(action(lesson.project()?t("Собрать проект","Build project"):t("К практике","Practice"),"primary",()->mode.accept(2))));
        }
        if(solved){
            var success=label(lesson.project()?t("Проект собран!","Project complete!"):t("Верно!","Correct!"),"good");
            if(celebrating)Motion.answer(success,true,motion);
            else Motion.withNavi(success,true,motion);
            var copy=action(t("Скопировать программу","Copy program"),"outline",()->{});
            copy.setOnAction(e->{
                var data=new ClipboardContent();data.putString(unit.runnable());
                if(Clipboard.getSystemClipboard().setContent(data))copy.setText(t("Скопировано","Copied"));
            });
            return box("card",success,
                label(unit.trace(),"inset"),label(t("Вывод","Output")+"   →   "+unit.output(),"body"),expand(copy),
                expand(action(t("Написать самостоятельно","Write it myself"),"selected",write)),
                expand(action(t("Другие данные","Try another input"),"outline",()->{round=(round+1)%3;clear();refresh.run();})),
                expand(action(t("Далее  →","Continue  →"),"primary",next)));
        }
        var content=box("card",row(label(t("Заполни пропуски","Complete the code"),"sub"),gap(),
            action("Navi","selected",coach)));
        content.setSpacing(10);

        var feedback=label("","error");feedback.setId("labFeedback");
        var fields=new ArrayList<TextField>();
        int count=unit.answers().size();
        while(entries.size()<=count)entries.add("");
        var check=action(t("Проверить","Check"),"primary",()->{
            for(int i=0;i<=count;i++){
                String value=entries.get(i);
                if(value.isBlank()){
                    feedback.setText(t("Сначала заполни это поле.","Fill in this field first."));
                    Motion.withNavi(feedback,false,motion);
                    Motion.shake(fields.get(i),motion);fields.get(i).requestFocus();return;
                }
            }
            attempted=true;reveal.run();
            for(int i=0;i<=count;i++){
                if(!unit.accepts(i,entries.get(i))){
                    var memory=record.apply(i==count?NaviMemory.Kind.OUTPUT:NaviMemory.Kind.BLANK,i==count?0:i+1);
                    if(memory==null)return;
                    feedback.setText(memory.repeats()==1?memory.question(english):
                        memory.summary(english)+" "+Recall.forUnit(lesson).question());
                    Motion.shake(fields.get(i),motion);Motion.withNavi(feedback,false,motion);
                    fields.get(i).requestFocus();fields.get(i).selectAll();return;
                }
            }
            record.apply(null,0);solved=true;refresh.run();
        });
        check.setId("checkLab");
        for(int i=0;i<=count;i++){
            int index=i;
            var field=new TextField(entries.get(i));
            field.setId("part"+i);
            field.setTextFormatter(new TextFormatter<String>(change->change.getControlNewText().length()<=32?change:null));
            field.setPromptText(i==count?t("Твой прогноз","Your prediction"):t("Фрагмент кода","Code fragment"));
            field.textProperty().addListener((o,old,value)->{
                entries.set(index,value);Motion.reset(feedback);
                if(index<count)draw(unit.code(entries));
            });
            field.setOnAction(e->{if(index<count)fields.get(index+1).requestFocus();else check.fire();});
            var name=label(i==count?t("Вывод","Output"):"【"+(i+1)+"】","body");
            name.setLabelFor(field);name.setMinWidth(58);
            fields.add(field);content.getChildren().add(row(name,expand(field)));
        }
        content.getChildren().addAll(expand(check),feedback);
        return content;
    }
    Workshop current(){return unit;}
    String draft(){return unit.code(entries);}
    private VBox predict(){
        var guess=new TextField();
        guess.setId("predictOutput");guess.setPromptText(t("Какой будет вывод?","Predict the output"));
        var result=label("","body");result.setManaged(false);
        var check=action(t("Проверить","Check"),"selected",()->{
            result.setManaged(true);
            if(guess.getText().isBlank())return;
            boolean ok=unit.accepts(unit.answers().size(),guess.getText());
            if(ok)studied.run();
            Motion.withNavi(result,ok,motion);
            if(!ok)Motion.shake(guess,motion);
            result.setText(ok
                ?t("Верно!  ","Correct!  ")+unit.trace()
                :AdaptivePractice.hint(activeLesson));
        });
        guess.textProperty().addListener((o,b,v)->{Motion.reset(result);result.setManaged(false);});
        guess.setOnAction(e->check.fire());
        var show=action(t("Показать разбор","Show reasoning"),"plain",()->{
            Motion.reset(result);Motion.reveal(result,motion);result.setManaged(true);result.setText(unit.trace()+"  ·  "+t("Вывод ","Output ")+unit.output());
        });
        show.setVisible(false);show.managedProperty().bind(show.visibleProperty());
        check.addEventHandler(javafx.event.ActionEvent.ACTION,e->{if(!guess.getText().isBlank())show.setVisible(true);});
        var panel=box("inset",row(expand(guess),check),result,show);panel.setSpacing(4);
        return panel;
    }
    private Lesson activeLesson;
    String runnable(){return unit.runnable();}
    String goal(){return unit.goal();}
    VBox editor(Lesson lesson,int tab){
        draw(tab==2?unit.code(entries):unit.example());
        return box("editor",row(label("Main."+List.of("java","py","js","cpp","cs").get(lesson.course()),"codeHead"),
            gap(),label(lesson.language(),"codeHead")),lines);
    }
    private void draw(String program){
        lines.getChildren().clear();
        int line=0;
        for(String source:program.split("\n")){
            var flow=new TextFlow();
            for(String token:source.split("(?=\\b)|(?<=\\b)")){
                var text=new Text(token);
                text.getStyleClass().add(token.matches("[0-9]+")?"literal":
                    token.matches("if|for|let|int|range|in|String|def|return|function|static")?"keyword":"normal");
                flow.getChildren().add(text);
            }
            flow.setMinWidth(0);
            var codeLine=row(label(" "+(++line),"codeHead"),expand(flow));
            codeLine.getStyleClass().add(source.contains("【")?"activeLine":"codeLine");
            codeLine.setId("sourceRow"+(line-1));lines.getChildren().add(codeLine);
        }
    }
}
