package kg.ecla.astra.controller;

import java.time.LocalDate;
import java.util.*;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import kg.ecla.astra.App;
import kg.ecla.astra.db.StudyDao;
import kg.ecla.astra.model.*;
import kg.ecla.astra.runner.*;
import static kg.ecla.astra.controller.Ui.*;

final class PracticePath {
    private final App app;
    private final StudyDao dao;
    private final Runnable refresh,home;
    private int course,index=-1;
    private final Map<Integer,String> drafts=new HashMap<>();
    private final Set<Integer> changed=new HashSet<>();
    private LocalRunner job;
    private boolean trusted;
    private Map<Integer,StudyDao.Work> history;
    private String t(String ru,String en){return app.text(ru,en);}
    PracticePath(App app,StudyDao dao,Runnable refresh,Runnable home){
        this.app=app;this.dao=dao;this.refresh=refresh;this.home=home;
    }
    void cancel(){if(job!=null)job.cancel();job=null;}
    boolean unsaved(){return !changed.isEmpty();}
    void clear(){cancel();drafts.clear();changed.clear();trusted=false;}
    void select(int index){this.index=index;}
    private void show(int i){index=i;refresh.run();}
    private Button action(String title,String style,Runnable click){
        var b=new Button(title);b.getStyleClass().add(style);b.setOnAction(e->click.run());return b;
    }
    private PathLab unit(int i){return new PathLab(course,i,app.english);}
    private boolean solved(int i){return history.containsKey(i)&&history.get(i).done();}
    private int total(){return (int)history.values().stream().filter(StudyDao.Work::done).count();}
    private int recommended(){
        return history.entrySet().stream().filter(e->e.getValue().needsPractice(LocalDate.now()))
            .sorted(Comparator.<Map.Entry<Integer,StudyDao.Work>>comparingInt(e->-e.getValue().misses())
                .thenComparing(e->e.getValue().due()).thenComparingInt(Map.Entry::getKey))
            .map(Map.Entry::getKey).findFirst().orElseGet(()->{
                for(int i=0;i<PathLab.SIZE;i++)if(!solved(i))return i;
                return 47;
            });
    }
    VBox summary(int course)throws Exception{
        this.course=course;history=dao.extended(course);
        int next=recommended();var p=unit(next);
        var open=action(t("Все разделы","Browse units"),"outline",()->show(-1));open.setId("advancedPath");
        var start=action((history.containsKey(next)?t("Повторить","Review"):t("Начать","Start"))+"   →","primary",()->show(next));
        start.setId("advancedStart");
        return box("card",row(label(t("Продолжение курса","Beyond the basics"),"heading"),gap(),label(total()+" / 48","tag")),
            expand(new ProgressBar(total()/48.0)),
            row(expand(label(p.section+"   /   "+p.title,"sub")),open,start));
    }
    VBox view(int course)throws Exception{
        this.course=course;history=dao.extended(course);
        VBox out=index<0?catalogue():lesson(unit(index));
        out.getStyleClass().add("practicePage");out.setMaxWidth(1140);out.setSpacing(16);return out;
    }
    private String format(int i){
        return (app.english?List.of("Predict","Reorder","Debug","Project"):List.of("Прогноз","Сборка","Отладка","Проект")).get(i%4);
    }
    private VBox catalogue(){
        var frame=box("frame",row(languageIcon(course,32),label(Lesson.LANGUAGES.get(course)+"   /   "+t("Продолжение курса","Beyond the basics"),"heading"),gap(),label(total()+" / 48","tag")),
            label(t("Уроки 33–80. В каждом разделе три упражнения и самостоятельный проект. Нажми на тему, чтобы начать.",
                "Lessons 33–80. Each section includes three exercises and a project. Choose any lesson."),"muted"));
        int next=recommended();
        for(int first=0;first<48;first+=4){
            var cards=new GridPane();cards.setHgap(10);cards.setVgap(10);
            for(int j=0;j<2;j++){var col=new ColumnConstraints();col.setPercentWidth(50);cards.getColumnConstraints().add(col);}
            for(int j=0;j<4;j++){
                int k=first+j;var state=history.get(k);
                var b=action("",k==next?"selected":"outline",()->show(k));
                b.getStyleClass().add("practiceTile");b.setPrefHeight(76);b.setMinHeight(76);b.setMaxHeight(76);b.setId("advanced"+k);b.setMaxWidth(Double.MAX_VALUE);b.setAlignment(Pos.CENTER_LEFT);
                String mark=state!=null&&state.needsPractice(LocalDate.now())?t("Повторить","Review"):solved(k)?"✓":""+(33+k);
                var caption=label(format(k),"muted");caption.setWrapText(false);
                var number=label(mark,"tag");number.setWrapText(false);
                var name=label(unit(k).title,"sub");name.setMinWidth(0);
                var content=row(number,expand(name),caption);
                content.prefWidthProperty().bind(b.widthProperty().subtract(38));
                b.setGraphic(content);
                b.setAccessibleText(mark+" "+unit(k).title+" "+format(k));cards.add(b,j%2,j/2);
            }
            frame.getChildren().add(box("card",label((9+first/4)+"   "+unit(first).section,"sub"),cards));
        }
        return frame;
    }
    private boolean save(boolean ok){
        try{dao.practice(course,index,ok,LocalDate.now());history=dao.extended(course);return true;}
        catch(Exception ex){app.error(t("Не удалось сохранить результат. Повтори проверку.","Save failed. Check again."));return false;}
    }
    private VBox lesson(PathLab lab){
        var back=action(t("‹  Все разделы","‹  All units"),"outline",()->show(-1));
        var top=row(back,gap(),label(format(index)+"    /    "+(33+index)+" · 80","tag"),languageIcon(course,26));
        var frame=box("frame",top,label(lab.title,"title"),label(lab.goal,"sub"));
        var cat=new Navi(app.motion);cat.setMinSize(80,62);cat.setMaxSize(80,62);
        var note=label("","body");note.setId("pathNotice");
        var outcome=new VBox(10);
        int misses=history.containsKey(index)?history.get(index).misses():0;
        var mentor=box("card",row(cat,label(lab.project()?t("Самостоятельная работа","Independent work"):"Navi","sub")));
        if(!lab.project()){
            var idea=label(misses>0?t("В прошлый раз здесь было трудно. Попробуй с другим числом.","Try a new input after your earlier difficulty.")+" "+lab.idea:lab.idea,"body");
            mentor.getChildren().add(idea);
        }
        if(!lab.helpers().isEmpty()){
            var helper=new TitledPane(t("Доступный код","Provided code"),box("editor",label(lab.helpers(),"codeHead")));
            helper.setExpanded(index%4==0);frame.getChildren().add(helper);
        }
        var left=box("editor",label(lab.signature(),"codeHead"));left.setMinWidth(365);left.setPrefWidth(560);
        var right=new VBox(12,mentor,note,outcome);right.setPrefWidth(410);right.setMinWidth(320);
        Runnable success=()->{
            if(!save(true))return;
            cat.react(true);note.setText(t("Готово. Вернёмся к теме ","Done. Next review ")+history.get(index).due());
            Motion.answer(note,true,app.motion);
            outcome.getChildren().setAll(action(index==47?t("Все разделы","All units"):t("Следующее занятие →","Next lesson →"),"primary",()->show(index==47?-1:index+1)),
                action(t("Закончить","Finish"),"outline",home));
        };
        Runnable fail=()->{save(false);cat.react(false);Motion.answer(note,false,app.motion);};
        if(index%4==0){
            left.getChildren().add(label(lab.example(),"codeHead"));
            var inputs=lab.probes();
            int round=(misses+Optional.ofNullable(history.get(index)).map(StudyDao.Work::level).orElse(0))*3;
            int a=inputs.get((index+round+4)%inputs.size()),b=inputs.get((index+round+10)%inputs.size());
            while(lab.answer(a)==lab.answer(b))b=inputs.get((inputs.indexOf(b)+1)%inputs.size());
            mentor.getChildren().add(Reasoning.form(app,t("Какое число вернёт функция? Объясни разницу.","What will the function return? Explain the difference."),
                new String[]{"n = "+a,"n = "+b},new int[]{lab.answer(a),lab.answer(b)},lab.idea,()->{note.setText(t("Проследи каждое действие с выбранным n.","Follow each operation with this n."));fail.run();},success));
        }else if(index%4==1){
            var ordered=lab.example().lines().toList();
            var pieces=new ArrayList<>(ordered);Collections.shuffle(pieces);if(pieces.equals(ordered))Collections.rotate(pieces,1);
            var picked=new ArrayList<String>();var body=label("…","codeHead");left.getChildren().add(body);
            var buttons=new VBox(6);
            for(String part:pieces){
                var b=action(part,"outline",()->{});b.setWrapText(true);b.setAlignment(Pos.CENTER_LEFT);b.setMaxWidth(Double.MAX_VALUE);
                b.setOnAction(e->{picked.add(part);b.setDisable(true);body.setText(String.join("\n",picked));Motion.reveal(body,app.motion);});
                buttons.getChildren().add(b);
            }
            var check=action(t("Проверить","Check"),"primary",()->{});check.setId("checkOrder");
            var reset=action(t("Сначала","Reset"),"plain",()->{
                picked.clear();body.setText("…");buttons.getChildren().forEach(n->n.setDisable(false));Motion.reset(note);
            });
            check.setOnAction(e->{
                if(picked.size()!=pieces.size()){note.setText(t("Выбери все строки.","Select all lines."));return;}
                if(picked.equals(ordered)){check.setDisable(true);reset.setDisable(true);success.run();}
                else{int first=0;while(picked.get(first).equals(ordered.get(first)))first++;
                    note.setText(t("Проверь порядок у строки ","Check dependencies at line ")+(first+1)+t(". Все нужные данные уже существуют?",". Are all inputs available?"));fail.run();}
            });
            mentor.getChildren().addAll(label(t("Нажимай строки в порядке выполнения.","Pick statements in execution order."),"muted"),buttons,row(check,reset));
        }else{
            int key=course*48+index;
            String seed=lab.project()?"":lab.broken();
            var editor=new SourceEditor(drafts.getOrDefault(key,seed),course,app.english);
            left.getStyleClass().add("studioEditor");left.getChildren().add(editor);
            var run=action(t("Проверить код","Check code"),"primary",()->{});run.setId("pathRun");
            var stop=action(t("Стоп","Stop"),"outline",this::stop);stop.setDisable(true);
            editor.area.textProperty().addListener((o,a,b)->{
                drafts.put(key,b);if(!b.equals(seed)&&!b.isBlank())changed.add(key);else changed.remove(key);
                outcome.getChildren().clear();Motion.reset(note);
            });
            run.setOnAction(e->{
                String body=editor.area.getText();
                if(body.isBlank()||body.length()>131072){note.setText(t("Введи тело функции до 131072 символов.","Enter up to 131072 characters."));return;}
                if(!trusted)trusted=confirm(app,t("Код работает с правами твоей учётной записи Windows и может менять файлы. Запускай только проверенный код. Продолжить?",
                    "Code runs with your Windows permissions and can change files. Run only trusted code. Continue?"));
                if(!trusted)return;
                var active=new LocalRunner();job=active;
                run.setDisable(true);stop.setDisable(false);editor.area.setEditable(false);outcome.getChildren().clear();
                Motion.reset(note);note.setText(t("Проверяю разные входные данные…","Checking different inputs…"));
                Thread.startVirtualThread(()->{
                    LocalRunner.Result value;
                    try{value=active.run(lab.course,lab.program(body),"");}
                    catch(RuntimeException ex){value=new LocalRunner.Result(LocalRunner.State.IO,"",-1);}
                    var result=value;
                    Platform.runLater(()->{
                        if(job!=active)return;
                        job=null;run.setDisable(false);stop.setDisable(true);editor.area.setEditable(true);
                        if(result.state()!=LocalRunner.State.OK){
                            note.setText(Diagnosis.explain(result,app.english).message());
                            if(result.state()==LocalRunner.State.ERROR)fail.run();
                            return;
                        }
                        int bad=lab.failed(result.text());
                        if(bad!=-1){
                            note.setText(bad==-2?t("Проверь, что функция возвращает число без дополнительной печати.","Return one number without extra printing."):
                                "n = "+bad+"   ·   "+t("Этот случай не прошёл. Проследи значения по строкам.","Trace the values for this failed case."));
                            fail.run();return;
                        }
                        run.setDisable(true);editor.area.setEditable(false);
                        note.setText(t("Все проверки пройдены.","All cases passed."));
                        int n=14+index%2;
                        outcome.getChildren().setAll(Reasoning.form(app,t("Проверь логику на новом примере.","Explain one unseen case."),new String[]{"n = "+n},
                            new int[]{lab.answer(n)},lab.idea,()->{save(false);run.setDisable(false);editor.area.setEditable(true);},success));
                    });
                });
            });
            mentor.getChildren().addAll(label((lab.project()?t("Напиши тело функции без подсказок.","Write the function body without hints."):t("Исправь ошибку в теле функции.","Fix the bug in the function body."))+
                t(" n — целое число от 0 до 30. Верни целое число через return. Оболочка добавится сама."," n is an integer from 0 to 30. Return an integer. The wrapper is supplied."),"body"),row(run,stop));
        }
        if(course!=1)left.getChildren().add(label("}","codeHead"));
        var split=row(expand(left),expand(right));split.setAlignment(Pos.TOP_LEFT);split.setFillHeight(false);
        frame.getChildren().add(split);Motion.page(split,1,app.motion);return frame;
    }
    private void stop(){if(job!=null)job.cancel();}
}
