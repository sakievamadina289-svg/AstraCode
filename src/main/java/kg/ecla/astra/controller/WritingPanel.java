package kg.ecla.astra.controller;

import java.util.*;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import kg.ecla.astra.App;
import kg.ecla.astra.model.*;
import kg.ecla.astra.runner.*;
import static kg.ecla.astra.controller.Ui.*;

/** Drafts belong to the active account and never overwrite free-editor files. */
final class WritingPanel {
    private static final class Draft {
        int phase,line,completed;
        String typed="",program="";
        boolean passed,edited;
    }
    private final Map<Integer,Draft> drafts=new HashMap<>();
    private boolean trusted;
    private FinalLab challenge;
    private LocalRunner running;
    private App app;
    private Lesson lesson;
    private Draft draft;
    private WritingLesson task;
    private Runnable refresh;
    private int direction;
    private boolean linePassed;
    private Navi cat;
    private String t(String ru,String en){return app.text(ru,en);}
    private Button btn(String title,String style,Runnable onClick){
        var b=new Button(title);b.getStyleClass().add(style);
        b.setOnAction(e->onClick.run());return b;
    }
    void cancel(){var job=running;running=null;if(job!=null)job.cancel();}
    void clear(){cancel();drafts.clear();trusted=false;}
    boolean unsaved(){return drafts.values().stream().anyMatch(d->d.edited&&!d.program.isBlank()||!d.typed.isBlank());}
    private void phase(int index){direction=index-draft.phase;draft.phase=index;refresh.run();}

    void retry(int key,boolean guided){
        var pending=drafts.computeIfAbsent(key,k->new Draft());
        pending.phase=guided?1:2;
    }
    VBox view(App app,Lesson lesson,Runnable refresh,Runnable back,Runnable next,Consumer<Boolean> record,
              java.util.function.Supplier<NaviMemory> recall,java.util.function.BiConsumer<Boolean,Integer> lineResult){
        NaviMemory memory=recall.get();
        challenge=null;
        this.app=app;this.lesson=lesson;this.refresh=refresh;
        draft=drafts.computeIfAbsent(lesson.id(),key->new Draft());
        task=new WritingLesson(lesson,draft.phase);
        var top=row(btn(t("‹  К уроку","‹  Lesson"),"plain",back),gap(),languageIcon(lesson.course(),23),
            label(lesson.language()+"   /   "+lesson.title(),"sub"));
        var tabs=row();
        var names=List.of(t("1   Разбор строк","1   Read each line"),t("2   Вместе с Navi","2   With Navi"),t("3   С чистого листа","3   From scratch"));
        for(int i=0;i<3;i++){
            int n=i;
            var b=btn(names.get(i),i==draft.phase?"selected":"plain",()->phase(n));
            b.setId("writePhase"+i);tabs.getChildren().add(expand(b));
        }
        cat=new Navi(app.motion);cat.setPrefSize(82,66);cat.setMaxSize(82,66);
        var left=box("editor",row(label(LocalRunner.FILES.get(lesson.course()),"codeHead"),gap(),
            label(draft.phase==2?t("Твой код","Your code"):t("Пример","Example"),"codeHead")));
        left.setPrefWidth(550);left.setMinWidth(350);
        var right=box("card",row(cat,label("Navi","sub"),gap(),btn(t("Спросить","Ask"),"selected",()->{
            String context=switch(draft.phase){
                case 0->task.source();
                case 1->String.join("\n",task.exercises().stream().limit(draft.completed).map(WritingLesson.Line::code).toList())+"\n"+draft.typed;
                default->draft.program;
            };
            var latest=recall.get();
            Coach.editor(app,lesson.course(),context,(latest==null?"":latest.summary(app.english)+" "+latest.question(app.english)+"\n")+task.task());
        })));
        right.setPrefWidth(440);right.setMinWidth(315);
        if(memory!=null&&!memory.resolved()&&draft.phase!=0)
            right.getChildren().add(label(memory.question(app.english),"inset"));
        if(draft.phase==0)read(left,right);
        else if(draft.phase==1)write(left,right,lineResult);
        else run(left,right,next,record);
        var split=row(expand(left),expand(right));split.setAlignment(Pos.TOP_LEFT);split.setSpacing(20);
        Motion.page(split,direction,app.motion);direction=0;
        var frame=box("frame",top,tabs,label(task.task(),"sub"),split);
        frame.setMaxWidth(1190);return frame;
    }
    private void read(VBox left,VBox right){
        var lines=task.lines();
        var why=label("","body");
        var count=label("","tag");
        var values=label("","inset");
        values.managedProperty().bind(values.visibleProperty());
        var reveal=btn(t("Показать значения","Show values"),"selected",()->{values.setVisible(!values.isVisible());if(values.isVisible())Motion.reveal(values,app.motion);});
        reveal.managedProperty().bind(reveal.visibleProperty());
        var buttons=new ArrayList<Button>();
        var back=btn("‹","outline",()->{});
        var next=btn("","primary",()->{});
        Runnable select=()->{
            int n=draft.line;
            count.setText(t("СТРОКА  ","LINE  ")+(n+1)+" / "+lines.size());
            why.setText(lines.get(n).why());Motion.reveal(why,app.motion);
            values.setText(task.values(n));values.setVisible(false);
            if(lesson.advanced()&&values.getText().equals(why.getText()))values.setText("");
            reveal.setVisible(!values.getText().isBlank());
            for(int i=0;i<buttons.size();i++){
                var b=buttons.get(i);
                b.getStyleClass().remove("activeLine");
                if(i==n)b.getStyleClass().add("activeLine");
            }
            back.setDisable(n==0);
            next.setText(n==lines.size()-1?t("Написать вместе →","Write together →"):t("Следующая строка →","Next line →"));
        };
        for(int i=0;i<lines.size();i++){
            int index=i;
            var b=btn(String.format("%2d    ",i+1)+lines.get(i).code(),"writingLine",()->{draft.line=index;select.run();});
            b.setId("readLine"+i);b.setAlignment(Pos.CENTER_LEFT);b.setWrapText(true);b.setMinWidth(0);
            buttons.add(b);left.getChildren().add(expand(b));
        }
        select.run();
        back.setOnAction(e->{draft.line--;select.run();});
        next.setOnAction(e->{if(draft.line+1==lines.size())phase(1);else{draft.line++;select.run();}});
        right.getChildren().addAll(count,why,reveal,values,row(back,expand(next)),
            label(t("Выбери любую строку слева. Подумай, что изменится, если её убрать.",
            "Pick any line on the left. What would change if you removed it?"),"muted"));
        var predict=new TextField();predict.setPromptText(t("Какой будет вывод?","Predict the output"));
        var result=label("","body");
        var check=btn(t("Проверить","Check"),"outline",()->{
            Motion.answer(result,task.accepts(predict.getText()),app.motion);
            if(task.accepts(predict.getText())){result.setText(t("Верно! Теперь попробуй записать команды.","Correct! Now try writing the statements."));cat.react(true);}
            else {cat.react(false);result.setText(t("Пройди по значениям ещё раз. Что получает команда вывода?","Follow the values again. What reaches the print statement?"));}
        });
        predict.setOnAction(e->check.fire());
        right.getChildren().addAll(row(expand(predict),check),result);
    }
    private void write(VBox left,VBox right,java.util.function.BiConsumer<Boolean,Integer> lineResult){
        var exercises=task.exercises();
        int n=draft.completed;
        var lines=new VBox(1);
        left.getChildren().add(lines);
        int pos=0;
        for(var line:task.lines()){
            boolean hide=line.exercise()&&pos>=n;
            String code=line.code();
            if(hide)code=" ".repeat(code.length()-code.stripLeading().length())+(pos==n?"▸  …":"···");
            var text=label(code,"codeHead");
            if(hide&&pos==n)text.getStyleClass().add("activeLine");
            lines.getChildren().add(text);
            if(line.exercise())pos++;
        }
        if(linePassed){
            var success=label(t("Строка готова","Line complete"),"good");
            right.getChildren().add(success);Motion.answer(success,true,app.motion);
            cat.react(true);linePassed=false;
        }
        right.getChildren().add(expand(new ProgressBar((double)n/exercises.size())));
        if(n==exercises.size()){
            right.getChildren().addAll(label(t("Все команды на месте. Теперь измени данные и напиши программу целиком.",
                "All statements are in place. Now write the whole program with new data."),"good"),
                btn(t("Начать с нуля →","Start from scratch →"),"primary",()->phase(2)),
                btn(t("Повторить","Repeat"),"plain",()->{draft.completed=0;refresh.run();}));
            cat.react(true);return;
        }
        var line=exercises.get(n);
        var typed=new TextField(draft.typed);typed.setId("writeLine");
        typed.setPromptText(t("Напиши одну строку","Write one line"));
        var feedback=label("","body");
        typed.textProperty().addListener((o,a,b)->{draft.typed=b;Motion.reset(feedback);});
        var check=btn(t("Проверить строку","Check line"),"primary",()->{
            if(typed.getText().isBlank()){typed.requestFocus();return;}
            boolean matches=line.matches(typed.getText());
            lineResult.accept(matches,n+1);
            if(matches){
                draft.completed++;draft.typed="";linePassed=true;refresh.run();
            }else{
                feedback.setText(tip(line.code().strip(),typed.getText().strip()));
                Motion.answer(feedback,false,app.motion);cat.react(false);Motion.shake(typed,app.motion);
            }
        });
        check.setId("lineCheck");
        typed.setOnAction(e->check.fire());
        var help=btn(t("Подсказка","Hint"),"plain",()->{});
        help.setOnAction(e->{
            Motion.reset(feedback);Motion.reveal(feedback,app.motion);
            feedback.setText(t("Начни так  ","Start with  ")+line.code().strip().split("(?=[ (])",2)[0]+" …");
            help.setText(t("Разобрать действие","Think it through"));
            help.setOnAction(ev->{
                Motion.reset(feedback);
                feedback.setText(t("Что должно измениться после этой строки? ","What should change after this line? ")+line.why());
                Motion.reveal(feedback,app.motion);
            });
        });
        right.getChildren().addAll(label(t("КОМАНДА  ","STATEMENT  ")+(n+1)+" / "+exercises.size(),"tag"),
            label(line.why(),"body"),typed,row(check,help),feedback,
            label(t("Здесь повтори запись из примера. Отступы и внешняя структура уже готовы. На следующем этапе можно писать по-своему.",
                "Match the example here. Indentation and outer structure are provided. Use your own approach in the next stage."),"muted"));
        Platform.runLater(typed::requestFocus);
    }
    private String tip(String expected,String got){
        if(got.isEmpty())return t("Начни с имени или команды. Можно открыть подсказку.","Start with a name or command. You can request a hint.");
        if(got.equalsIgnoreCase(expected))return t("Проверь заглавные и строчные буквы.","Check the capitalization.");
        if(expected.contains("==")&&!got.contains("=="))return t("Один = записывает значение. Как проверить равенство?","A single = assigns a value. How do you test equality?");
        if(expected.contains("+=")&&!got.contains("+="))return t("Сохрани старое значение и прибавь новое через +=.","Use += to add to the previous value.");
        for(String end:List.of(";",":","{",")"))
            if(expected.endsWith(end)&&!got.endsWith(end))return t("Проверь конец строки. Нужен знак ","Check the end of the line. Add ")+end;
        if(expected.contains("\"")&&!got.contains("\""))return t("Текст нужно выделить кавычками.","Put quotes around text.");
        int i=0;
        while(i<Math.min(got.length(),expected.length())&&expected.charAt(i)==got.charAt(i))i++;
        return t("Сравни запись с примером, начиная с позиции ","Compare with the example starting at position ")+(i+1)+".";
    }

    VBox finalView(App app,Lesson lesson,Runnable back){
        this.app=app;this.lesson=lesson;
        challenge=new FinalLab(lesson.course(),app.english);
        draft=drafts.computeIfAbsent(-lesson.course()-1,key->{
            var d=new Draft();d.program=challenge.starter();return d;
        });
        var left=box("editor",new Label());left.setMinWidth(370);left.setPrefWidth(540);
        cat=new Navi(app.motion);cat.setPrefSize(82,66);cat.setMaxSize(82,66);
        var right=box("card",row(cat,label("Navi","sub"),gap(),btn(t("Спросить","Ask"),"selected",()->
            Coach.editor(app,lesson.course(),draft.program,challenge.goal()))));
        right.setMinWidth(310);right.setPrefWidth(400);
        run(left,right,back,ok->{});
        var split=row(expand(left),expand(right));split.setAlignment(Pos.TOP_LEFT);
        var frame=box("frame",row(btn(t("‹  План курса","‹  Course path"),"plain",back),gap(),
            languageIcon(lesson.course(),26),label(challenge.title(),"heading")),label(challenge.goal(),"sub"),split);
        frame.setMaxWidth(1190);return frame;
    }
    private void run(VBox left,VBox right,Runnable next,Consumer<Boolean> record){
        left.getStyleClass().add("studioEditor");
        var editor=new SourceEditor(draft.program,lesson.course(),app.english);
        var area=editor.area;
        var feedback=label("","body");
        var status=label("","tag");
        var console=new TextArea();
        console.setEditable(false);console.setPrefRowCount(3);console.setWrapText(true);
        console.setPromptText(t("Здесь появится вывод","Output will appear here"));
        console.setId("writeConsole");
        var check=btn(t("Запустить","Run"),"primary",()->{});
        check.setId("writeRun");
        var stop=btn(t("Стоп","Stop"),"outline",()->{if(running!=null)running.cancel();});
        stop.setDisable(true);
        var advance=btn(challenge!=null?t("К плану курса","Course path"):t("К следующему уроку →","Next lesson →"),"primary",next);
        advance.setVisible(draft.passed);advance.managedProperty().bind(advance.visibleProperty());
        area.textProperty().addListener((o,a,b)->{
            draft.program=b;draft.passed=false;draft.edited=challenge==null||!b.equals(challenge.starter());
            advance.setVisible(false);Motion.reset(feedback);status.setText("");console.clear();
        });
        check.setOnAction(e->{
            if(running!=null)return;
            if(area.getText().isBlank()||area.getLength()>131072){
                feedback.setText(t("Напиши программу длиной до 131072 символов.","Write a program of up to 131072 characters."));return;
            }
            if(!trusted){
                trusted=confirm(app,t("Запускай только проверенный код. Программа получит твои права Windows, включая доступ к файлам и сети. Продолжить?",
                    "Run only trusted code. It will have your Windows permissions, including file and network access. Continue?"));
                if(!trusted)return;
            }
            String code=challenge==null?area.getText():challenge.tested(area.getText());
            int language=lesson.course();
            var job=new LocalRunner();running=job;
            check.setDisable(true);stop.setDisable(false);area.setEditable(false);
            Motion.reset(feedback);status.setText(t("Проверяю…","Running…"));console.clear();
            Thread.startVirtualThread(()->{
                LocalRunner.Result result;
                try{result=job.run(language,code,"");}
                catch(RuntimeException ex){result=new LocalRunner.Result(LocalRunner.State.IO,"",-1);}
                var r=result;
                Platform.runLater(()->{
                    if(running!=job)return;
                    running=null;area.setEditable(true);check.setDisable(false);stop.setDisable(true);
                    console.setText(r.text());console.positionCaret(0);
                    advance.setVisible(false);draft.passed=false;
                    if(r.state()!=LocalRunner.State.OK){
                        var d=Diagnosis.explain(r,app.english);
                        status.setText(d.line()>0?t("Строка ","Line ")+d.line():"");
                        feedback.setText(d.message());Motion.answer(feedback,false,app.motion);cat.react(false);return;
                    }
                    if(challenge!=null){
                        int passed=challenge.passed(r.text());
                        console.setText(challenge.report(r.text()));console.positionCaret(0);
                        status.setText(passed+" / 3");
                        feedback.setText(passed==3?t("Все проверки пройдены. Объясни, что происходит на границе 10.",
                            "All checks passed. Explain what happens at the boundary of 10."):challenge.hint());
                        Motion.answer(feedback,passed==3,app.motion);
                        cat.react(passed==3);
                        if(passed==3){draft.passed=true;advance.setVisible(true);}
                        return;
                    }
                    boolean ok=task.accepts(r.text());
                    status.setText(ok?t("Вывод совпал","Output matched"):t("Проверь вывод","Check output"));
                    feedback.setText(ok?t("Проверь себя. Что изменится, если заменить исходные данные? Сравни свой алгоритм с разбором.",
                        "What changes if you change the initial values? Compare your reasoning with the walkthrough."):
                        r.text().isBlank()?t("Программа завершилась без вывода. Какую команду нужно добавить?","The program printed nothing. Which statement is missing?"):
                        t("Выведи только результат. Сверь начальные данные и пройди по вычислениям ещё раз.","Print only the result. Check your starting values and trace the calculation again."));
                    Motion.answer(feedback,ok,app.motion);
                    cat.react(ok);
                    if(ok){draft.passed=true;advance.setVisible(true);}
                    record.accept(ok);
                });
            });
        });
        left.getChildren().set(0,row(label(LocalRunner.FILES.get(lesson.course()),"codeHead"),gap(),stop,check));
        left.getChildren().add(editor);
        var hint=label("","inset");hint.setVisible(false);hint.managedProperty().bind(hint.visibleProperty());
        var plan=btn(t("Как начать?","How do I start?"),"outline",()->{
            hint.setText(challenge!=null?challenge.hint():Recall.forUnit(lesson).question());
            hint.setVisible(!hint.isVisible());if(hint.isVisible())Motion.reveal(hint,app.motion);
        });
        right.getChildren().addAll(label(challenge!=null?t("Замени return 0 в solve. Список a передаётся автоматически. Верни одно число. Проверим три набора, включая пустой.",
            "Replace return 0 in solve. The list a is supplied automatically. Return one number. Three cases include an empty list."):t("Напиши полную программу. Задай данные прямо в коде и выведи только ответ. Проверяется вывод для этих данных.",
            "Write the full program with the given values in your code. Print only the result. This checks the output for these values."),"body"),
            console,status,feedback,advance,plan,hint,
            label(t("Черновик хранится до выхода из аккаунта.","Your draft lasts until sign-out."),"muted"));
        Platform.runLater(area::requestFocus);
    }
}
