package kg.ecla.astra.controller;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import kg.ecla.astra.App;
import kg.ecla.astra.model.*;
import kg.ecla.astra.runner.LocalCoach;
import java.util.*;
import static kg.ecla.astra.controller.Ui.*;

final class Coach {
    private final App app;
    private final Stage stage=new Stage();
    private final VBox content=new VBox(12);
    private final VBox messages=new VBox(10);
    private final ScrollPane scroll=new ScrollPane(content);
    private final TextField input=new TextField();
    private final Navi cat;
    private final String context;
    private String previous="";
    private LocalCoach active;
    private Runnable reset;
    private final Button send;
    private String t(String ru,String en){return app.text(ru,en);}
    private Button action(String text,String style,Runnable fn){
        var b=new Button(text);
        b.getStyleClass().add(style);
        b.setOnAction(e->fn.run());
        return b;
    }
    private Coach(App app,String title,String context){
        this.app=app;this.context=context;
        cat=new Navi(app.motion);cat.setPrefSize(100,80);cat.setMaxSize(100,80);
        stage.initOwner(app.window());stage.initModality(Modality.WINDOW_MODAL);
        stage.getIcons().setAll(app.window().getIcons());stage.setTitle("Navi  ·  AstraCode");
        stage.setOnHidden(e->cancel());
        var head=row(cat,box("intro",label("Navi","heading"),label(title,"muted")),gap(),
            action(t("Закрыть","Close"),"plain",stage::close));
        scroll.setFitToWidth(true);scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        var root=new BorderPane(scroll,head,null,null,null);
        root.getStyleClass().add("coach");
        if(app.dark)root.getStyleClass().add("dark");
        var scene=new Scene(root,660,Math.min(700,app.window().getHeight()-60));
        scene.getStylesheets().setAll(app.window().getScene().getStylesheets());
        scene.setOnKeyPressed(e->{if(e.getCode()==javafx.scene.input.KeyCode.ESCAPE)stage.close();});
        stage.setScene(scene);stage.setMinWidth(550);stage.setMinHeight(420);
        send=action(t("Спросить","Ask"),"primary",()->{if(active==null)ask();else cancel();});
        send.setId("askNavi");
        input.setId("naviQuestion");input.setPromptText(t("Задай свой вопрос о коде…","Ask about your code…"));
        input.setTextFormatter(new TextFormatter<String>(c->c.getControlNewText().length()<=500?c:null));
        input.setOnAction(e->{if(active==null)ask();});
    }
    static void editor(App app,int language,String code,String diagnostic){
        String name=Lesson.LANGUAGES.get(language);
        var c=new Coach(app,name,name+"\n"+diagnostic+"\n"+code);
        c.content.getChildren().add(box("inset",label(diagnostic,"body"),
            label(c.t("Какая строка вызывает сомнения? Что ты ожидаешь увидеть после её выполнения?",
                "Which line is confusing? What do you expect after it runs?"),"body")));
        c.chat();
        c.stage.show();Motion.reveal(c.content,app.motion);c.input.requestFocus();
    }
    private void chat(){
        content.getChildren().add(messages);
        var info=label(LocalCoach.ready()?t("Локальный ИИ  ·  Вижу начало кода и прошлую реплику. Могу ошибаться.",
            "Local AI  ·  I see the start of the code and the last exchange. I can make mistakes."):
            t("Для чата установи локальную модель Navi.","Install the local Navi model to chat."),"muted");
        input.setDisable(!LocalCoach.ready());send.setDisable(!LocalCoach.ready());
        ((BorderPane)stage.getScene().getRoot()).setBottom(box("coachFoot",row(expand(input),send),info));
    }
    private void cancel(){
        if(active!=null){active.cancel();active=null;reset.run();}
    }
    private void ask(){
        String q=input.getText().strip();
        if(q.isEmpty())return;
        input.clear();input.setDisable(true);send.setText(t("Стоп","Stop"));
        var response=label(t("Navi думает…","Navi is thinking…"),"body");
        response.setId("coachReply");
        messages.getChildren().addAll(label(q,"inset"),response);
        scroll.setVvalue(1);
        Platform.runLater(()->scroll.setVvalue(1));
        var job=new LocalCoach();active=job;
        reset=()->{
            input.setDisable(false);send.setText(t("Спросить","Ask"));input.requestFocus();
            if(active==null)response.setText(t("Ответ остановлен.","Reply stopped."));
        };
        String history=previous;
        Thread.startVirtualThread(()->{
            try{
                String reply=job.answer(app.english,context,history,q,partial->Platform.runLater(()->{
                    if(active==job){response.setText(partial);scroll.setVvalue(1);}
                }));
                Platform.runLater(()->{
                    if(active!=job)return;
                    previous=q+"\n"+reply;
                    response.setText(reply);reset.run();active=null;
                });
            }catch(Exception ex){
                Platform.runLater(()->{
                    if(active!=job)return;
                    response.setText(t("Не удалось получить ответ. Попробуй ещё раз с коротким вопросом.",
                        "Could not generate a reply. Try a shorter question."));reset.run();active=null;
                });
            }
        });
    }
    static void lesson(App app,Lesson lesson,String goal,String draft,String example,List<Workshop.Step> frames,NaviMemory memory,boolean allowSolution){
        var c=new Coach(app,lesson.language()+"  /  "+lesson.title(),lesson.language()+"\n"+(memory==null?"":memory.summary(app.english)+" "+memory.question(app.english)+"\n")+goal+"\n"+draft);
        var area=new VBox(12);
        var controls=row();
        var help=new VBox(12);
        var trace=new VBox(10);
        var drill=new VBox(10);
        var panes=List.of(help,trace,drill);
        String[] names={c.t("Намёк","Hint"),c.t("Разбор","Walkthrough"),c.t("Тренировка","Drill")};
        for(int i=0;i<3;i++){
            int index=i;
            var b=c.action(names[i],"plain",()->{
                int previous=area.getChildren().isEmpty()?index:panes.indexOf(area.getChildren().getFirst());
                area.getChildren().setAll(panes.get(index));
                Motion.page(panes.get(index),index-previous,app.motion);
                controls.getChildren().forEach(node->node.getStyleClass().remove("selected"));
                controls.getChildren().get(index).getStyleClass().add("selected");
            });
            b.setId("coachTab"+index);controls.getChildren().add(expand(b));
        }
        ((Button)controls.getChildren().getFirst()).fire();
        if(memory!=null){
            var recall=label(memory.summary(app.english),"inset");
            recall.setId("naviMemory");help.getChildren().add(recall);
        }
        var prompt=label(memory==null||memory.resolved()?c.question(lesson.topic()):memory.question(app.english),"sub");
        help.getChildren().addAll(prompt,c.code(draft,-1));
        var clue=c.action(c.t("Дай подсказку","Give me a hint"),"selected",()->{});
        clue.setOnAction(e->{
            help.getChildren().remove(clue);
            c.checkpoint(help,lesson,memory);
            var more=c.action(c.t("Похожий пример","Similar example"),"outline",()->{});
            more.setOnAction(ev->{
                help.getChildren().remove(more);
                var demo=new VBox(10);
                c.trace(demo,lesson.workshop()?lesson.lab(0).example():lesson.code(false,lesson.parameter()),
                    lesson.workshop()?lesson.lab(0).frames():Walkthrough.basic(lesson,false,lesson.parameter()).steps(),-1);
                help.getChildren().add(demo);
            });
            help.getChildren().add(more);
            Platform.runLater(()->c.scroll.setVvalue(1));
        });
        help.getChildren().add(clue);
        var similar=lesson.workshop()?lesson.lab(0).example():lesson.code(false,lesson.parameter());
        if(allowSolution)c.trace(trace,example,frames,-1);
        else trace.getChildren().add(label(c.t("Сначала проверь свой ответ. Пока можно разобрать похожий пример во вкладке «Намёк».",
            "Check your answer first. For now, use a similar example in Hint."),"inset"));
        c.drill(drill,allowSolution?example:similar);
        help.getChildren().add(0,label(c.t("Начни с вопроса. Если трудно, попроси подсказку.","Start with a question, then ask for a clue."),"muted"));
        drill.getChildren().add(0,label(c.t("Потренируйся исправлять и собирать код.","Practise fixing and arranging code."),"muted"));
        c.content.getChildren().addAll(controls,area);
        c.chat();c.stage.show();Motion.reveal(c.content,app.motion);
    }
    private void checkpoint(VBox help,Lesson lesson,NaviMemory memory){
        var quiz=memory==null?Recall.forUnit(lesson):memory.checkpoint(lesson);
        var options=new ToggleGroup();
        var check=action(t("Проверить мысль","Check reasoning"),"primary",()->{});
        check.setId("checkReasoning");check.setDisable(true);
        var status=label("","body");
        var block=box("inset",label(quiz.question(),"sub"));
        var answers=new ArrayList<>(List.of(quiz.answer(),quiz.other()));
        Collections.shuffle(answers);
        for(String text:answers){
            var item=new RadioButton(text);item.setWrapText(true);
            item.setToggleGroup(options);item.setUserData(text);
            block.getChildren().add(item);
        }
        options.selectedToggleProperty().addListener((o,a,b)->check.setDisable(b==null));
        check.setOnAction(e->{
            boolean ok=quiz.answer().equals(options.getSelectedToggle().getUserData());
            cat.react(ok);
            if(ok){
                block.getChildren().setAll(label(quiz.reason(),"good"),
                    label(t("Теперь вернись к своему коду. Какая строка использует это правило?",
                        "Back to your code. Which line uses this rule?"),"body"),
                    action(t("Вернуться к заданию","Try again"),"selected",stage::close));
            }else{
                options.selectToggle(null);
                status.setText(t("Пока не сходится. ","Not quite. ")+question(lesson.topic()));
            }
            Motion.reveal(block,app.motion);
            Platform.runLater(()->scroll.setVvalue(1));
        });
        block.getChildren().addAll(status,check);
        help.getChildren().add(block);Motion.reveal(block,app.motion);
    }
    private VBox code(String source,int current){
        var result=box("editor");result.setSpacing(1);
        int i=0;
        for(String line:source.split("\n")){
            var view=row(label(""+(i+1),"codeHead"),expand(label(line,"codeHead")));
            view.getStyleClass().add(current==i++?"activeLine":"codeLine");
            result.getChildren().add(view);
        }
        return result;
    }
    private void trace(VBox area,String example,List<Workshop.Step> frames,int index){
        if(index<0){
            area.getChildren().setAll(label(t("Разберём готовый пример. Попробуй заранее угадать вывод.",
                "Walk through the solved example. Predict the output before you start."),"body"),
                action(t("Открыть разбор","Show walkthrough"),"primary",()->trace(area,example,frames,0)));
            return;
        }
        var frame=frames.get(index);
        boolean last=index==frames.size()-1;
        var back=action("‹","outline",()->trace(area,example,frames,index-1));back.setDisable(index==0);
        var next=action(last?t("Сначала","Restart"):t("Далее  →","Next  →"),"primary",()->trace(area,example,frames,last?0:index+1));
        next.setId("coachNext");
        area.getChildren().setAll(row(label((index+1)+" / "+frames.size(),"tag"),gap(),back,next),
            label(frame.detail(),"inset"),code(example,frame.line()));
        Motion.reveal(area.getChildren().get(1),app.motion);
        Motion.reveal(area.getChildren().getLast().lookup(".activeLine"),app.motion);
    }

    private void drill(VBox pane,String program){
        var lines=program.lines().toList();
        var last=lines.getLast();
        var broken=last.replaceFirst("[a-zA-Z]+(?=\\(| <<)","showw");
        var repair=new TextField(broken);
        var feedback=label("","body");
        var check=action(t("Проверить","Check"),"primary",()->{
            if(!repair.getText().strip().equals(last)){
                Motion.shake(repair,app.motion);Motion.answer(feedback,false,app.motion);
                feedback.setText(t("Как в этом языке называется команда вывода? Сохрани всё остальное.",
                    "What is the output command in this language? Keep the rest unchanged."));return;
            }
            cat.celebrate();
            pane.getChildren().setAll(label(t("Верно! Теперь команда вывода записана правильно.",
                "Correct! The output statement is fixed."),"good"));
            Motion.answer((Label)pane.getChildren().getFirst(),true,app.motion);
            if(lines.size()>1)order(pane,lines);
        });
        pane.getChildren().setAll(label(t("Исправь опечатку в команде вывода. Остальную строку сохрани как есть.",
            "Fix the typo in the output command. Keep the rest of the line as it is."),"body"),repair,check,feedback);
    }
    private void order(VBox pane,List<String> lines){
        var picked=new ArrayList<String>();
        var list=new ArrayList<>(lines);
        Collections.shuffle(list);if(list.equals(lines))Collections.rotate(list,1);
        var pool=new VBox(3);
        var built=new VBox(3);
        var message=label("","body");
        pane.getChildren().addAll(label(t("Восстанови порядок строк исходного примера. Нажимай по очереди.",
            "Rebuild the original example. Pick each line in order."),"body"),built,pool,message);
        for(var s:list){
            var b=action(s,"outline",()->{});
            b.setOnAction(e->{
                if(!s.equals(lines.get(picked.size()))){
                    Motion.shake(b,app.motion);
                    message.setText(t("В примере здесь другая строка. Какие данные нужны для этого шага?",
                        "The example has a different line here. Which values do you need first?"));return;
                }
                picked.add(s);pool.getChildren().remove(b);built.getChildren().add(label(s,"body"));Motion.reveal(built.getChildren().getLast(),app.motion);message.setText("");
                if(picked.size()==lines.size()){cat.celebrate();message.setText(t("Код собран!","Program complete!"));}
            });
            pool.getChildren().add(b);
        }
    }
    private String question(int topic){
        if(topic>=16)return t("Какие данные получает первая команда? Какое значение понадобится в последней строке?",
            "What does the first statement receive? Which value does the last line need?");
        return (app.english?List.of(
            "Which value is stored before the addition?","What if the price equals the threshold?","Which value of i starts the loop?",
            "Do the quotes appear on screen?","Which operation comes first?","What do you pay for all items together?",
            "How many candies are left after making groups of three?","What if only one condition is true?",
            "When does the ticket price change?","Why set the total before the loop?","What is the index of the first item?",
            "Does i stand for a day or a number of minutes?","Which value does n receive?","Does a space take up a position?",
            "Do we count scores or add their values?","What changes when one item meets the condition?"
        ):List.of(
            "Какое число хранится в переменной до прибавления?","Что произойдёт, если цена равна порогу?","С какого значения i начнётся цикл?",
            "Попадут ли кавычки на экран?","Какое действие выполняется первым?","Сколько стоят все товары вместе?",
            "Сколько конфет останется, если разложить их по три?","Что случится, если верно только одно условие?",
            "В каком случае изменится цена билета?","Зачем задавать сумму до начала цикла?","Какой индекс у первого элемента?",
            "Что обозначает i — номер дня или минуты?","Какое значение получит n?","Занимает ли пробел место в строке?",
            "Мы считаем оценки или складываем их значения?","Что меняется, когда элемент подходит под условие?"
        )).get(topic);
    }
}
