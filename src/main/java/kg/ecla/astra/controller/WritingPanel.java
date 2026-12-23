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
    private final Runnable studied;
    private final Runnable review;
    WritingPanel(Runnable studied,Runnable review){this.studied=studied;this.review=review;}
    private static final class Draft {
        int phase,line,completed;
        String typed="",program="",scoreCode="";
        boolean passed,edited,battery;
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
    boolean unsaved(){return drafts.values().stream().anyMatch(d->d.edited&&(!d.program.isBlank()||!d.scoreCode.isBlank())||!d.typed.isBlank());}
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
        var names=List.of(t("Пример","Example"),t("С Navi","With Navi"),t("Самостоятельно","On my own"));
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
            if(draft.phase==2){
                review.run();
                if(lesson.topic()!=0)context=new LogicLab(lesson).header(0)+"\n"+context;
            }
            Coach.editor(app,lesson.course(),context,(latest==null?"":latest.summary(app.english)+" "+latest.question(app.english)+"\n")+(goal()));
        })));
        right.setPrefWidth(440);right.setMinWidth(315);
        if(memory!=null&&!memory.resolved()&&draft.phase!=0)
            right.getChildren().add(label(memory.question(app.english),"inset"));
        if(draft.phase==0)read(left,right);
        else if(draft.phase==1)write(left,right,lineResult);
        else run(left,right,next,record);
        var split=row(expand(left),expand(right));split.setAlignment(Pos.TOP_LEFT);split.setSpacing(20);
        Motion.page(split,direction,app.motion);direction=0;
        var goal=goal();
        var frame=box("frame",top,row(label(t("4   Напиши","4   Write"),"sub"),expand(tabs)),label(goal,"sub"),split);
        frame.setMaxWidth(1190);return frame;
    }
    private String goal(){
        if(draft.phase!=2)return task.task();
        return lesson.topic()==0?new VariableLab(lesson,draft.battery).goal():new LogicLab(lesson).goal();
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
            if(task.accepts(predict.getText()))studied.run();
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
            feedback.setText(t("Что известно перед этой командой? Как изменятся данные после неё?","What is known before this statement? What will change afterwards?"));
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
        if(expected.contains("+=")&&!got.contains("+="))return t("Какой знак позволит учесть старое значение при обновлении?","Which operator keeps the previous value in the calculation?");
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
        var variables=challenge==null&&lesson.topic()==0?new VariableLab(lesson,draft.battery):null;
        var lab=challenge==null&&variables==null?new LogicLab(lesson):null;
        var reflections=new VBox(10);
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
            reflections.getChildren().clear();advance.setVisible(false);Motion.reset(feedback);status.setText("");console.clear();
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
            reflections.getChildren().clear();
            String code=challenge==null?area.getText():challenge.tested(area.getText());
            int language=lesson.course();
            var job=new LocalRunner();running=job;
            check.setDisable(true);stop.setDisable(false);area.setEditable(false);
            Motion.reset(feedback);status.setText(t("Проверяю…","Running…"));console.clear();
            Thread.startVirtualThread(()->{
                LocalRunner.Result result;
                var log=new StringBuilder();
                var outputs=new String[3];
                int probe=0;
                var matched=true;
                try{
                    if(lab!=null){
                        result=new LocalRunner.Result(LocalRunner.State.IO,"",-1);
                        for(int i=0;i<outputs.length;i++){
                            probe=i;result=job.run(language,lab.program(i,code),"");
                            if(result.state()!=LocalRunner.State.OK)break;
                            outputs[i]=result.text();
                            boolean ok=lab.accepts(i,result.text());
                            matched&=ok;
                            String shown=result.text().strip().replace("\n"," ↵ ");
                            if(shown.length()>80)shown=shown.substring(0,80)+"…";
                            log.append(ok?"✓  ":"×  ").append(i+1).append("   ").append(lab.input(i))
                                .append(" → ").append(shown.isEmpty()?"∅":shown).append("\n");
                        }
                    }else if(variables==null)result=job.run(language,code,"");
                    else{
                        result=new LocalRunner.Result(LocalRunner.State.IO,"",-1);
                        for(int start:variables.inputs()){
                            result=job.run(language,variables.program(start,code),"");
                            if(result.state()!=LocalRunner.State.OK)break;
                            boolean ok=variables.accepts(start,result.text());
                            matched&=ok;
                            log.append(ok?"✓  ":"×  ").append(start).append(" → ").append(result.text().strip()).append("\n");
                        }
                    }
                }
                catch(RuntimeException ex){result=new LocalRunner.Result(LocalRunner.State.IO,"",-1);}
                var r=result;
                boolean all=matched;
                int failedCase=probe;
                Platform.runLater(()->{
                    if(running!=job)return;
                    running=null;area.setEditable(true);check.setDisable(false);stop.setDisable(true);
                    console.setText(r.text());console.positionCaret(0);
                    advance.setVisible(false);draft.passed=false;
                    if(r.state()!=LocalRunner.State.OK){
                        var d=Diagnosis.explain(r,app.english);
                        int offset=lab==null?0:lab.prefixLines();
                        int line=d.line()-offset;
                        status.setText(line>0&&line<=area.getParagraphs().size()?t("Строка ","Line ")+line:"");
                        if(lab!=null&&r.state()==LocalRunner.State.ERROR){
                            status.setText(t("Запуск ","Run ")+(failedCase+1)+" · "+lab.input(failedCase)+"  "+status.getText());
                            feedback.setText(d.message()+" "+lab.question());
                        }else feedback.setText(d.message());Motion.answer(feedback,false,app.motion);cat.react(false);return;
                    }
                    if(variables!=null){
                        console.setText(log.toString());
                        status.setText(all?"3 / 3":t("Проверь значения","Check values"));
                        feedback.setText(all?t("Все три запуска верны.","All three runs passed."):
                            variables.battery()?t("Что было в charge перед записью 15? Сохранился ли старый заряд?","What was in charge before writing 15? Did the old value survive?"):
                            t("Меняется ли вывод, если score в начале равен нулю?","Does the output change when score starts at zero?"));
                        Motion.answer(feedback,all,app.motion);cat.react(all);
                        if(!all){
                            review.run();
                            if(variables.battery()){
                                var table=btn(t("Проследить заряд","Trace the charge"),"outline",()->{});
                                table.setOnAction(ev->reflections.getChildren().setAll(Reasoning.form(app,
                                    t("Как менялся заряд и где могло потеряться прежнее значение?","Where might the original charge have been lost?"),
                                    new String[]{"charge", "+ 15", "+ 20"},new int[]{40,55,75},
                                    t("Каждая прибавка использует предыдущий заряд. Простая запись нового числа его заменяет.",
                                      "Each increase uses the previous charge. Assigning a number replaces it."),
                                    review,area::requestFocus)));
                                reflections.getChildren().add(table);
                            }
                            record.accept(false);return;
                        }
                        studied.run();
                        if(!variables.battery()){
                            reflections.getChildren().add(btn(t("Новая задача · заряд телефона","New task · battery charge"),"primary",()->{
                                draft.battery=true;draft.scoreCode=draft.program;draft.program="";refresh.run();
                            }));
                        }else{
                            var coins=label(variables.coins(),"codeHead");
                            reflections.getChildren().add(box("editor",coins));
                            reflections.getChildren().add(Reasoning.form(app,t("Что выведут две последние строки и почему?","What do the last two lines print, and why?"),
                                new String[]{"before","coins"},new int[]{4,10},
                                t("before хранит копию числа 4. Прибавление 6 изменило только coins.","before holds a copy of 4. Adding 6 changed only coins."),
                                ()->{review.run();record.accept(false);},()->{draft.passed=true;advance.setVisible(true);record.accept(true);}));
                        }
                        return;
                    }
                    if(challenge!=null){
                        int passed=challenge.passed(r.text());
                        console.setText(challenge.report(r.text()));console.positionCaret(0);
                        status.setText(passed+" / 3");
                        feedback.setText(passed==3?t("Все проверки пройдены. Объясни, что происходит на границе 10.",
                            "All checks passed. Explain what happens at the boundary of 10."):t("Сравни наборы. Какие элементы должны учитываться на границе 10?","Compare the inputs. Which items qualify at the boundary of 10?"));
                        Motion.answer(feedback,passed==3,app.motion);
                        cat.react(passed==3);
                        if(passed==3){
                            studied.run();
                            int[] expected={2,10,1,0,0};
                            reflections.getChildren().add(Reasoning.form(app,t("Если в списке только 10, что вернёт solve и почему?","What does solve return for just 10, and why?"),
                                new String[]{"solve([10])"},new int[]{expected[language]},challenge.hint(),
                                review,()->{draft.passed=true;advance.setVisible(true);}));
                        }
                        return;
                    }
                    console.setText(log.toString());console.positionCaret(0);
                    String concept=lab.technique(code);
                    boolean ready=all&&concept.isEmpty();
                    status.setText(all?"3 / 3":t("Сравни запуски","Compare runs"));
                    feedback.setText(!all?lab.feedback(outputs):!ready?concept:
                        t("Код прошёл три проверки. Теперь попробуй без запуска.","Three checks passed. Now predict without running."));
                    Motion.answer(feedback,ready,app.motion);cat.react(ready);
                    if(!ready){
                        record.accept(false);
                        var prompt=btn(t("Разобрать по шагам","Trace my thinking"),"outline",()->{});
                        prompt.setOnAction(ev->{
                            reflections.getChildren().setAll(label(AdaptivePractice.hint(lesson),"inset"),
                                label(t("Сравни первый неверный запуск с другим. На какой строке значения должны разойтись?",
                                    "Compare the first failed run with another. At which line should values diverge?"),"body"));
                            area.requestFocus();
                        });
                        reflections.getChildren().add(prompt);return;
                    }
                    studied.run();
                    reflections.getChildren().add(Reasoning.form(app,
                        t("Что выведет твой код для этих данных и почему?","What would your code print for these inputs, and why?"),
                        new String[]{lab.prediction(3),lab.prediction(4)},new String[]{lab.answer(3),lab.answer(4)},
                        lab.reason(),lab.question(),()->{review.run();record.accept(false);},()->{
                            draft.passed=true;advance.setVisible(true);record.accept(true);
                        }));
                });
            });
        });
        left.getChildren().set(0,row(label(LocalRunner.FILES.get(lesson.course()),"codeHead"),gap(),stop,check));
        if(variables!=null){
            left.getChildren().add(label(variables.first(variables.inputs().getFirst()),"codeHead"));
            if(variables.battery())left.getChildren().add(btn(t("Посмотреть прошлый код","View previous code"),"step",()->{
                if(left.lookup("#previousCode")==null){
                    var old=label(draft.scoreCode,"codeHead");old.setId("previousCode");left.getChildren().add(old);
                }else left.getChildren().remove(left.lookup("#previousCode"));
            }));
        }
        if(lab!=null){
            left.getChildren().add(label(lab.header(0),"codeHead"));
        }
        left.getChildren().add(editor);
        var hint=label("","inset");hint.setVisible(false);hint.managedProperty().bind(hint.visibleProperty());
        var plan=btn(t("Как начать?","How do I start?"),"outline",()->{
            if(challenge==null)review.run();
            hint.setText(variables!=null?(variables.battery()?t("Запиши заряд после каждой прибавки. Где исчезло прошлое значение?","Track the charge after each addition. Where did the previous value disappear?"):t("Как использовать начальное значение справа от знака =?","How can you use the initial value on the right of =?")):challenge!=null?t("Какие элементы пройдут проверку на границе 10?","Which items qualify at the boundary of 10?"):lab.question());
            hint.setVisible(!hint.isVisible());if(hint.isVisible())Motion.reveal(hint,app.motion);
        });
        right.getChildren().addAll(label(variables!=null?t("Первая строка уже задана. Введи только продолжение программы. Проверим три начальных значения.",
            "The first line is supplied. Write only the remaining statements. We will test three starting values."):challenge!=null?t("Замени return 0 в solve. Список a передаётся автоматически. Верни одно число. Проверим три набора, включая пустой.",
            "Replace return 0 in solve. The list a is supplied automatically. Return one number. Three cases include an empty list."):lesson.topic()==12?
                t("Введи только тело функции. Отступ для тела и закрывающие скобки добавятся сами.","Enter only the function body. Indentation and closing braces are supplied."):
                t("Сверху дан первый пример. Пиши только продолжение. В трёх запусках меняются данные, а твой код остаётся тем же.","The first input is shown above. Write only the remaining lines. Your code runs unchanged on three inputs."),"body"),
            console,status,feedback,reflections,advance,plan,hint,
            label(t("Черновик хранится до выхода из аккаунта.","Your draft lasts until sign-out."),"muted"));
        Platform.runLater(area::requestFocus);
    }
}
