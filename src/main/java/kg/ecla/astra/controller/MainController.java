package kg.ecla.astra.controller;

import javafx.fxml.FXML;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.*;
import javafx.scene.text.*;
import javafx.scene.input.*;
import javafx.beans.property.ReadOnlyStringWrapper;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import kg.ecla.astra.App;
import kg.ecla.astra.db.*;
import kg.ecla.astra.model.*;
import static kg.ecla.astra.controller.Ui.*;

public class MainController {
    @FXML private HBox header;
    @FXML private VBox content;
    @FXML private StackPane celebration;
    private LessonCelebration reward;
    @FXML private ScrollPane scroll;
    private App app;
    private Studio studio;
    private NavigationBar navigation;
    private Database db;
    private StudyDao dao;
    private String name;
    private Map<Integer,Progress> progress;
    private int page,id,tab,parameter,choice=-1;
    private boolean checked;
    private final WritingPanel writing=new WritingPanel();
    private final WorkshopPanel lab=new WorkshopPanel();
    private String t(String ru,String en){return app.text(ru,en);}
    private Lesson lesson(){return new Lesson(id,app.english);}
    private Progress at(int key){return progress.getOrDefault(key,Progress.EMPTY);}
    private long count(int c){return progress.entrySet().stream().filter(e->new Lesson(e.getKey(),true).course()==c&&e.getValue().complete()).count();}
    private long solved(){return progress.values().stream().filter(Progress::complete).count();}
    private StudyPlan plan;
    private long today(){return plan.today(progress,LocalDate.now());}
    private int target(){return plan.target(progress,LocalDate.now());}
    private void setup(){
        reward.dismiss();
        header.setManaged(false);header.setVisible(false);
        var flow=new PlanSetup(app,plan,progress,(selected,connectMail)->attempt(()->{
            dao.savePlan(selected);
            plan=selected;id=plan.next(progress);parameter=lesson().parameter();
            lab.reset();tab=0;reset();page=0;
            leaveSetup();
            if(connectMail)new MailSettings(app).show();
        }),plan==null||plan.minutes()==0?null:()->attempt(this::leaveSetup));
        content.getChildren().setAll(flow);
        scroll.setVvalue(0);
    }
    private void leaveSetup()throws Exception{
        header.setManaged(true);header.setVisible(true);
        render();scroll.setVvalue(0);
    }
    private int resume(){
        return lesson().course()==plan.course()?plan.next(progress):CoursePath.resume(id,progress);
    }
    private String planStatus(){
        String dates=plan.deadline().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        String tempo=plan.remaining(progress)==0?t("План выполнен","Plan complete"):
            plan.daysLeft(LocalDate.now())==0?t("Срок прошёл. Выбери новый темп","Choose a new deadline"):
            t("До ","Through ")+dates;
        return plan.language()+"   ·   "+(plan.minutes()==0?plan.levelName(app.english):plan.minutes()+t(" мин/день"," min/day"))+"   ·   "+tempo;
    }

    public void init(App app,Database db,StudyDao dao,String name)throws Exception{
        reward=new LessonCelebration(celebration);
        scroll.getScene().getRoot().addEventFilter(MouseEvent.MOUSE_PRESSED,e->reward.dismiss());
        this.app=app;this.db=db;this.dao=dao;this.name=name;
        studio=new Studio(app,()->attempt(this::render));
        app.window().setOnCloseRequest(e->{
            if((studio.unsaved()||writing.unsaved())&&!confirm(app,t("Закрыть приложение и потерять несохранённый код?","Close and discard unsaved code?"))){e.consume();return;}
            writing.clear();studio.clear();
        });
        progress=dao.progress();reviews=dao.reviews();
        plan=dao.plan();
        id=plan==null?Lesson.key(0,0):plan.next(progress);
        parameter=lesson().parameter();
        // Scene-level shortcuts are removed when the user signs out.
        app.window().getScene().setOnKeyPressed(event->{
            if(page!=1||tab!=2||lesson().workshop()||event.isControlDown()||event.isAltDown())return;
            int n=switch(event.getCode()){
                case DIGIT1,NUMPAD1 -> 0;case DIGIT2,NUMPAD2 -> 1;case DIGIT3,NUMPAD3 -> 2;default -> -1;
            };
            if(n>=0){event.consume();attempt(()->pick(n));}
            if(event.getCode()==KeyCode.ENTER&&choice>=0&&!checked){event.consume();attempt(this::check);}
        });
        if(plan==null||plan.minutes()==0)setup();else render();
    }
    @FunctionalInterface private interface Action {void run()throws Exception;}
    private void attempt(Action a){
        try{a.run();}catch(Exception e){app.error(t("Не удалось выполнить действие. Проверь файл и доступ к папке.","Action failed. Check the file and folder permissions."));}
    }
    private Button button(String title,String style,Action action){
        var b=new Button(title);b.getStyleClass().add(style);b.setMinWidth(Region.USE_PREF_SIZE);
        b.setOnAction(e->attempt(action));return b;
    }
    private void go(int page)throws Exception{
        reward.dismiss();
        int old=this.page;
        if(old==5&&page!=5)studio.cancel();
        int direction=Integer.compare(NavigationBar.position(page),NavigationBar.position(old));
        this.page=page;
        render(old==page?0:direction==0?Integer.compare(page,old):direction);
        scroll.setVvalue(0);
    }
    private Button brand,languageButton,themeButton;
    private int shownMark=-1;
    private final Motion.Pages pages=new Motion.Pages();

    private void updateHeader(){
        if(navigation==null){
            brand=button("AstraCode","brand",()->go(0));
            brand.setGraphicTextGap(10);
            navigation=new NavigationBar(index->{
                var nav=button("","plain",()->{if(page!=index)go(index);});
                nav.setGraphic(navigationIcon(index));nav.setGraphicTextGap(6);
                if(index==5)nav.setId("openEditor");
                return nav;
            });
            languageButton=button("","plain",()->{app.english=!app.english;app.preferences();render();});
            themeButton=button("","plain",()->{app.dark=!app.dark;app.preferences();render();});
            header.getChildren().setAll(brand,gap(),navigation,gap(),languageButton,themeButton,
                button(name.substring(0,name.offsetByCodePoints(0,1)).toUpperCase(Locale.ROOT),"avatar",()->go(4)));
        }
        if(shownMark!=app.mark()){
            shownMark=app.mark();
            brand.setGraphic(picture("concept-"+shownMark,35));
        }
        languageButton.setText(app.english?"RU":"EN");
        themeButton.setText(app.dark?"☀":"☾");
        navigation.select(page,app.motion,t("Главная","Home"),t("Уроки","Lessons"),
            t("Редактор","Editor"),t("Заметки","Notes"),t("Статистика","Progress"));
    }
    private void render()throws Exception{render(0);}
    private void render(int direction)throws Exception{
        writing.cancel();
        updateHeader();
        Node panel=switch(page){case 1->study();case 2->notebook();case 3->stats();case 4->profile();case 5->studio.view();case 7->path();case 8->writing.finalView(app,lesson(),()->attempt(()->go(7)));
            case 6->writing.view(app,lesson(),()->attempt(()->go(6)),()->attempt(()->go(1)),
                ()->attempt(()->advance(lesson())),ok->attempt(()->recordResult(ok)));
            default->home();};
        double offset=scroll.getVvalue()*Math.max(0,content.getHeight()-scroll.getViewportBounds().getHeight());
        pages.show(content,panel,app.motion?direction:0,offset);
    }
    private void update(Progress p)throws Exception{
        dao.record(id,p);progress.put(id,p);
    }
    private void open(int key)throws Exception{
        int direction=page==1?Integer.compare(new Lesson(key,true).position(),lesson().position()):0;
        lab.reset();id=key;tab=0;parameter=lesson().parameter();reset();update(at(id));go(1);
        Motion.page(content.lookup(".workspace"),direction,app.motion);
    }
    private void reset(){choice=-1;checked=false;}
    private void mode(int m)throws Exception{
        reward.dismiss();
        int direction=m-tab;tab=m;reset();render();scroll.setVvalue(0);
        if(app.motion && direction!=0 && content.lookup("#lessonBody") instanceof HBox body){
            Motion.lesson(body,direction);
        }
    }
    private int next(int course){
        if(course==plan.course())return plan.next(progress);
        for(int j=0;j<Lesson.SIZE;j++){
            int key=Lesson.key(course,j);
            if(!at(key).complete())return key;
        }
        return Lesson.key(course,0);
    }
    private VBox frame(Node... nodes){
        var frame=box("frame",nodes);frame.setMaxWidth(1160);frame.setSpacing(20);return frame;
    }
    private Map<Integer,CoursePath.Review> reviews;
    private List<Integer> due(){
        return CoursePath.due(lesson().course(),progress,reviews,LocalDate.now());
    }
    private VBox recall(int key,boolean scheduled){
        var unit=new Lesson(key,app.english);
        var question=Recall.forUnit(unit);
        var result=label("","body");
        result.setManaged(false);
        var choices=new VBox(6);
        var panel=box("card",label(scheduled?t("ПОВТОРЕНИЕ   /   ","REVIEW   /   ")+unit.title():t("ПРОВЕРЬ СЕБЯ","QUICK CHECK"),"tag"),
            label(question.question(),"sub"),choices,result);
        panel.setSpacing(10);
        var items=new ArrayList<>(List.of(question.answer(),question.other()));
        Collections.shuffle(items);
        for(String answer:items){
            var option=button(answer,"outline",()->{
                boolean ok=answer.equals(question.answer());
                String message=(ok?t("Верно. ","Correct. "):t("Ответ — ","Answer — ")+question.answer()+". ")+question.reason();
                if(scheduled){
                    var review=reviews.getOrDefault(key,new CoursePath.Review(LocalDate.now(),0)).answer(ok,LocalDate.now());
                    dao.review(key,review);reviews.put(key,review);
                    message+="\n"+t("Следующее повторение  ","Next review  ")+review.due();
                }
                choices.getChildren().clear();
                result.setText(message);result.setManaged(true);
                Motion.withNavi(result,ok,app.motion,app.mark());
                if(scheduled){
                    panel.getChildren().add(row(button(t("Открыть урок","Open lesson"),"outline",()->open(key)),gap(),
                        button(due().isEmpty()?t("К плану","Back to path"):t("Далее →","Next →"),"primary",()->go(7))));
                }else panel.getChildren().add(button(t("К практике →","Practice →"),"selected",()->mode(2)));
            });
            option.setWrapText(true);option.setMinWidth(0);
            choices.getChildren().add(expand(option));
        }
        return panel;
    }
    private VBox path(){
        int course=lesson().course();
        int target=resume();
        var resume=button(at(target).wrong()?t("Исправить ошибку","Review mistake"):t("Продолжить →","Continue →"),
            "primary",()->{open(target);if(at(target).wrong())mode(2);});
        var title=row(languageIcon(course,36),label(lesson().language(),"title"),gap(),
            label(count(course)+" / "+Lesson.SIZE+"  "+t("уроков","lessons"),"muted"),resume);
        var choose=row();
        for(int c=0;c<5;c++){
            int selected=c;
            var lang=button(Lesson.LANGUAGES.get(c),c==course?"selected":"plain",()->{
                int key=progress.keySet().stream().filter(k->new Lesson(k,true).course()==selected)
                    .max(Comparator.comparingInt(k->new Lesson(k,true).position())).orElse(Lesson.key(selected,0));
                if(selected!=course){id=selected==plan.course()?plan.next(progress):CoursePath.resume(key,progress);lab.reset();tab=0;reset();parameter=lesson().parameter();update(at(id));}
                go(7);
            });
            lang.setId("pathLang"+c);lang.setGraphic(languageIcon(c,20));choose.getChildren().add(expand(lang));
        }
        var projects=java.util.stream.IntStream.range(0,Lesson.SIZE).filter(i->new Lesson(Lesson.key(course,i),true).project()&&at(Lesson.key(course,i)).complete()).count();
        var detail=row(label(t("Этап ","Stage ")+(new Lesson(target,true).stage()+1)+" / 8","muted"),gap(),
                label(t("Проекты  ","Projects  ")+projects+" / 8","muted"));
        var view=frame(choose,title,expand(new ProgressBar(count(course)/(double)Lesson.SIZE)),detail);
        var queue=due();
        if(!queue.isEmpty())view.getChildren().add(recall(queue.getFirst(),true));
        int active=new Lesson(target,true).stage();
        var grid=new GridPane();grid.setHgap(16);grid.setVgap(16);
        for(int col=0;col<2;col++){
            var width=new ColumnConstraints();width.setPercentWidth(50);grid.getColumnConstraints().add(width);
        }
        for(int i=0;i<Lesson.STAGES;i++){
            var stage=box("card",row(label(CoursePath.stage(course,i,app.english),"sub"),gap(),
                label(i==active&&count(course)<Lesson.SIZE?t("СЕЙЧАС","CURRENT"):"","tag")));
            stage.setSpacing(4);
            if(plan.course()==course){
                LocalDate date=plan.chapterDate(i,progress);
                stage.getChildren().add(label(i<plan.chapter()?t("Для повторения","Optional review"):
                    date==null?t("Уже пройдено","Already complete"):
                    t("По плану до ","Target date ")+date.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")),"muted"));
            }
            if(i==active)stage.getStyleClass().add("currentStage");
            for(int index=Lesson.start(i);index<Lesson.start(i+1);index++){
                int key=Lesson.key(course,index);
                var unit=new Lesson(key,app.english);
                var p=at(key);
                String prefix=p.wrong()?"↻":p.complete()?"✓":String.format("%02d",index+1);
                var b=button(prefix+"     "+unit.title()+(unit.project()?t("    ·    Проект","    ·    Project"):""),
                    key==target?"selected":"plain",()->open(key));
                b.setId("pathUnit"+index);b.setMinWidth(0);b.setWrapText(true);b.setAlignment(Pos.CENTER_LEFT);
                stage.getChildren().add(expand(b));
            }
            grid.add(stage,i%2,i/2);
        }
        var challenge=new FinalLab(course,app.english);
        var launch=button(t("Финальное испытание","Final challenge"),"selected",()->go(8));
        launch.setId("finalChallenge");
        view.getChildren().addAll(grid,row(label(challenge.title(),"sub"),gap(),launch));
        return view;
    }
    private VBox home(){
        int key=resume();
        var milestones=Milestones.from(progress,LocalDate.now());
        var current=new Lesson(key,app.english);
        var date=LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern(
            app.english?"EEEE, MMMM d":"EEEE, d MMMM",app.english?Locale.ENGLISH:Locale.forLanguageTag("ru")));
        var intro=box("intro",label(date.toUpperCase(Locale.ROOT),"date"),label(t("Привет, ","Hi, ")+name,"heading"));
        var daily=button(t("Цель на день    ","Daily goal    ")+today()+" / "+target(),"outline",()->go(3));
        daily.setId("dailyGoal");
        daily.setGraphic(new GoalRing(today(),Math.max(1,target()),app.motion));
        daily.setGraphicTextGap(10);
        if(plan.remaining(progress)==0)daily.setText(t("План выполнен","Plan complete"));
        else if(target()==0)daily.setText(t("День повторения","Review day"));
        daily.setTooltip(new Tooltip(planStatus()));
        var change=button(planStatus(),"plain",this::setup);
        change.setId("changePlan");
        var hello=row(intro,gap(),change,label(milestones.xp()+" XP","muted"),daily);
        boolean finished=plan.course()==current.course()&&plan.remaining(progress)==0;
        var start=button(finished?t("Финальное испытание","Final challenge"):at(key).wrong()?t("Разобрать ошибку","Review mistake"):
            progress.isEmpty()?t("Начать урок","Start lesson"):t("Продолжить","Continue"),"primary",()->{
                if(finished){go(8);return;}
                if(at(key).wrong()){open(key);mode(2);}else if(key==id&&progress.containsKey(key))go(1);else open(key);
            });
        start.setGraphic(glyph("M1 8H17M11 2L17 8L11 14"));
        start.setContentDisplay(ContentDisplay.RIGHT);start.setGraphicTextGap(19);
        var pathButton=button(t("План курса","Course path")+(due().isEmpty()?"":"   ·   "+due().size()+" ↻"),"outline",()->go(7));
        pathButton.setId("coursePath");
        var copy=box("heroCopy",row(languageIcon(current.course(),25),label(tag(current),"tag")),
                label(current.title(),"heroTitle"),label(current.question(),"description"),row(start,pathButton));
        copy.setAlignment(Pos.CENTER_LEFT);copy.setPrefWidth(480);copy.setMinWidth(335);
        var hero=row(copy,gap(),new Navi(app.mark(),app.motion));hero.getStyleClass().add("hero");
        var corners=new javafx.scene.shape.Rectangle();
        corners.widthProperty().bind(hero.widthProperty());
        corners.heightProperty().bind(hero.heightProperty());
        corners.setArcHeight(40);corners.setArcWidth(40);
        hero.setClip(corners);
        var cards=row();cards.setSpacing(14);
        for(int i=0;i<5;i++){
            int c=i;
            var arrow=glyph("M3 14L15 2M4 2H15V13");
            var mark=new StackPane(languageIcon(c,45));mark.setMinSize(48,48);
            var title=label(Lesson.LANGUAGES.get(i),"courseName");
            var detail=label((i==plan.course()&&plan.remaining(progress)==0)?t("План выполнен","Plan complete"):count(i)==Lesson.SIZE?t("Завершён","Completed"):new Lesson(next(c),app.english).title(),"courseNext");
            var counter=label(count(i)+"/"+Lesson.SIZE,"courseCount");
            var state=new boolean[Lesson.SIZE];
            for(int k=0;k<state.length;k++)state[k]=at(Lesson.key(c,k)).complete();
            var tile=box("tile",row(mark,gap(),arrow),title,row(detail,gap(),counter),segments(c,state));
            tile.setPrefSize(130,126);tile.setMinHeight(126);tile.setMaxHeight(126);
            var b=button("","course",()->open(next(c))); 
            b.getStyleClass().add("course"+i);
            b.setGraphic(tile);b.setMinWidth(0);b.setPrefWidth(150);b.setMaxWidth(500);
            b.setMinHeight(164);b.setPrefHeight(164);b.setMaxHeight(164);
            tile.prefWidthProperty().bind(b.widthProperty().subtract(34));
            b.setAccessibleText(Lesson.LANGUAGES.get(i)+" "+count(i)+"/"+Lesson.SIZE);
            if(current.course()==i)b.getStyleClass().add("current");
            cards.getChildren().add(expand(b));
        }
        var v=frame(hello,hero,row(label(t("Курсы","Courses"),"heading"),gap(),label(current.language()+"   ·   "+count(current.course())+" / "+Lesson.SIZE,"muted")),cards);
        var bookmarks=new FlowPane(10,10);
        for(int i=0;i<Lesson.TOTAL;i++)if(at(i).bookmark()){
            int saved=i;var item=new Lesson(i,app.english);
            bookmarks.getChildren().add(button(item.language()+" · "+item.title(),"outline",()->open(saved)));
        }
        if(!bookmarks.getChildren().isEmpty())v.getChildren().addAll(label(t("Закладки","Bookmarks"),"sub"),bookmarks);
        return v;
    }
    private String tag(Lesson l){return l.language().toUpperCase(Locale.ROOT)+"    /    "+t("УРОК ","LESSON ")+String.format("%02d",l.position()+1)+(l.project()?t("  ·  ПРОЕКТ","  ·  PROJECT"):"");}
    private HBox study(){
        var l=lesson();
        var side=box("sidebar",expand(button(t("‹  План курса","‹  Course path"),"plain",()->go(7))),
            row(languageIcon(l.course(),26),label(l.language(),"sub")));
        side.setPrefWidth(226);side.setMinWidth(193);side.setSpacing(10);
        var module=new ComboBox<String>();
        module.setId("module");
        for(int stage=0;stage<Lesson.STAGES;stage++)module.getItems().add(CoursePath.stage(l.course(),stage,app.english));
        module.getSelectionModel().select(l.stage());
        module.setMaxWidth(Double.MAX_VALUE);module.setTooltip(new Tooltip(module.getValue()));module.setVisibleRowCount(8);
        module.setOnAction(e->attempt(()->open(Lesson.key(l.course(),Lesson.start(module.getSelectionModel().getSelectedIndex())))));
        side.getChildren().addAll(new Separator(),label(t("ЭТАП","STAGE"),"tag"),module);
        int start=Lesson.start(l.stage());
        var completed=java.util.stream.IntStream.range(start,Lesson.start(l.stage()+1))
            .filter(pos->at(Lesson.key(l.course(),pos)).complete()).count();
        var progressBar=expand(new ProgressBar(completed/(double)(Lesson.start(l.stage()+1)-start)));
        side.getChildren().addAll(progressBar,label(CoursePath.purpose(l.course(),l.stage(),app.english),"muted"),
            new Separator(),label(t("В ЭТОЙ ГЛАВЕ","IN THIS CHAPTER"),"tag"));
        for(int j=start;j<Lesson.start(l.stage()+1);j++){
            int key=Lesson.key(l.course(),j);
            var unit=new Lesson(key,app.english);
            var b=button((at(key).complete()?"✓  ":String.format("%02d  ",j+1))+unit.title(),id==key?"selected":"plain",()->open(key));
            b.setId("unit"+(j+1));
            b.setMinWidth(0);b.setWrapText(true);
            b.setAlignment(Pos.CENTER_LEFT);side.getChildren().add(expand(b));
        }
        var top=row(label(t("ГЛАВА ","CHAPTER ")+(l.stage()+1)+"   /   "+t("УРОК ","LESSON ")+(l.position()-start+1)+" "+t("ИЗ ","OF ")+(Lesson.start(l.stage()+1)-start),"tag"),gap(),button("+ "+t("Заметка","Note"),"outline",()->edit(null)),
                button(at(id).bookmark()?"★":"☆","selected",()->{
                    var p=at(id);update(new Progress(p.attempts(),p.hits(),p.solved(),!p.bookmark(),p.wrong()));render();
                }));
        var tabs=row();tabs.setSpacing(6);
        String[] titles={t("Теория","Theory"),t("Эксперимент","Experiment"),l.project()?t("Проект","Project"):t("Практика","Practice")};
        for(int i=0;i<3;i++){
            int m=i;
            var b=button(titles[i],tab==i?"selected":"plain",()->mode(m));
            b.setGraphic(label(""+(i+1),"stepDot"));b.setGraphicTextGap(8);
            b.getStyleClass().add("lessonTab");tabs.getChildren().add(b);
        }
        var mentor=button(t("Спросить Navi","Ask Navi"),"outline",()->coach(l));
        mentor.setId("lessonCoach");
        var write=button(t("С нуля","From scratch"),"plain",()->go(6));
        write.setId("writeLesson");
        write.getStyleClass().add("lessonTab");write.setGraphic(label("4","stepDot"));write.setGraphicTextGap(8);
        tabs.getChildren().addAll(write,gap(),mentor);
        var launch=button(t("В редактор","Edit code"),"outline",()->{
            String program=l.workshop()?(tab==2?l.lab(0).runnable():lab.runnable()):
                Workshop.wrap(l,l.code(tab==2,tab==1?parameter:l.parameter()));
            if(studio.example(l.course(),program))go(5);
        });
        launch.setId("lessonEditor");
        var right=l.workshop()?lab.panel(l,tab,app.motion,app.mark(),reward.visible(),()->attempt(this::render),m->attempt(()->mode(m)),
            ok->attempt(()->recordResult(ok)),()->attempt(()->advance(l)),()->coach(l),()->attempt(()->go(6))):switch(tab){case 0->theory(l);case 1->experiment(l);default->practice(l);};
        if(tab==0){
            var quiz=recall(id,false);
            quiz.getStyleClass().remove("card");
            var expandQuiz=button(t("Проверить понимание","Quick check"),"outline",()->{});
            expandQuiz.setOnAction(e->{
                right.getChildren().set(right.getChildren().indexOf(expandQuiz),quiz);
                Motion.reveal(quiz,app.motion);
            });
            right.getChildren().add(expand(expandQuiz));
        }
        var editor=l.workshop()?lab.editor(l,tab):code(l);editor.setPrefWidth(480);editor.setMinWidth(300);right.setPrefWidth(440);right.setMinWidth(300);
        var traceButton=button(tab==2?t("▶  Разобрать решение","▶  Trace solution"):t("▶  По строкам","▶  Trace code"),
            "step",()->new TracePlayer(app,walkthrough(l)).show());
        traceButton.setId("openTrace");
        ((HBox)editor.getChildren().getFirst()).getChildren().add(traceButton);
        var split=row(expand(editor),expand(right));split.setId("lessonBody");split.setFillHeight(false);split.setAlignment(Pos.TOP_LEFT);split.setSpacing(18);
        var v=box("workspace",top,label(l.title(),"title"),label(l.workshop()?lab.goal():l.question(),"muted"),tabs,split,
            row(button(l.position()==0?t("‹  План курса","‹  Course path"):t("‹  Предыдущий урок","‹  Previous lesson"),"plain",()->{
                if(l.position()==0)go(7);else open(Lesson.key(l.course(),l.position()-1));
            }),gap(),launch,gap(),
            button(l.position()==Lesson.SIZE-1?t("Испытание  →","Challenge  →"):l.project()?t("Следующая глава  →","Next chapter  →"):t("Следующий урок  →","Next lesson  →"),"plain",()->advance(l))));
        v.setMinWidth(0);
        var layout=new HBox(side,expand(v));layout.setAlignment(Pos.TOP_LEFT);layout.setMaxWidth(1450);
        side.minHeightProperty().bind(scroll.heightProperty().subtract(3));return layout;
    }
    private VBox theory(Lesson l){
        return box("card",label(t("Как это работает","How it works"),"sub"),label(l.theory(),"body"),
            label(l.language()+"  ·  "+l.syntax(),"inset"),
            row(button(t("Попробовать  →","Try it  →"),"primary",()->mode(1)),button(t("К практике","Practice"),"plain",()->mode(2))));
    }
    private VBox experiment(Lesson l){
        var minus=button("−","selected",()->{parameter--;render();Motion.reveal(content.lookup(".trace"),app.motion);});minus.setDisable(parameter==0);
        var plus=button("+","selected",()->{parameter++;render();Motion.reveal(content.lookup(".trace"),app.motion);});plus.setDisable(parameter==8);
        String field=switch(l.topic()){case 0->t("Бонус","Bonus");case 1->t("Порог","Threshold");default->t("Шаги","Steps");};
        var text=l.reached(parameter)?t("Верно! Цель достигнута.","Correct! Target reached."):
            l.topic()==1&&parameter>5?t("А можно уменьшить порог?","Can you lower the threshold?"):t("Поменяй значение и проверь вывод.","Change the value and check the output.");
        return box("card",label(t("Эксперимент","Experiment"),"sub"),label(l.challenge(),"body"),
            row(label(field,"body"),gap(),minus,label(""+parameter,"sub"),plus),
            expand(new ProgressBar(l.result(false,parameter)/(double)new int[]{11,5,17}[l.topic()])),
            label(text,l.reached(parameter)?"good":"muted"),row(button(t("К практике","Practice"),"primary",()->mode(2)),
            button(t("Сбросить","Reset"),"plain",()->{parameter=l.parameter();render();})));
    }
    private boolean correct(){return choice>=0&&lesson().choices().get(choice)==lesson().answer();}
    private void pick(int n)throws Exception{if(checked&&correct())return;choice=n;checked=false;render();}
    private void check()throws Exception{
        if(choice<0||checked)return;
        recordResult(correct());
        checked=true;render();
    }
    private void advance(Lesson l)throws Exception{
        if(l.position()<Lesson.SIZE-1)open(Lesson.key(l.course(),l.position()+1));
        else go(8);
    }
    private void recordResult(boolean ok)throws Exception{
        var old=at(id);
        if(!ok&&old.complete()){
            var tomorrow=new CoursePath.Review(LocalDate.now().plusDays(1),0);
            dao.review(id,tomorrow);reviews.put(id,tomorrow);
        }
        update(new Progress(old.attempts()+1,old.hits()+(ok?1:0),ok&&!old.complete()?LocalDate.now().toString():old.solved(),old.bookmark(),!ok));
        if(ok&&!old.complete()){
            var unit=lesson();
            reward.show(app,unit,count(unit.course()));
        }else reward.dismiss();
    }
    private VBox practice(Lesson l){
        var options=row();
        for(int i=0;i<3;i++){
            int n=i;
            var b=button(""+l.choices().get(i),choice==i?"selected":"outline",()->pick(n));
            b.setDisable(checked&&correct());options.getChildren().add(expand(b));
        }
        var prompt=row(label(t("Что выведет код?","What will it print?"),"sub"),gap());
        if(!checked)prompt.getChildren().add(button("Navi","selected",()->coach(l)));
        var v=box("card",prompt,options);

        if(checked){
            String explanation=l.feedback(l.choices().get(choice));
            if(correct()){
                var result=label(t("Верно! ","Correct! ")+explanation,"good");
                v.getChildren().add(result);
                if(reward.visible())Motion.answer(result,true,app.motion);
                else Motion.withNavi(result,true,app.motion,app.mark());
            }
            else{
                var feedback=label(explanation,"inset");
                feedback.setId("feedback");Motion.withNavi(feedback,false,app.motion,app.mark());
                v.getChildren().addAll(feedback,button(t("Разобрать с Navi","Trace with Navi"),"selected",()->{
                    new TracePlayer(app,walkthrough(l)).show();
                }));
            }
        }
        if(checked&&correct())v.getChildren().add(expand(button(t("Написать самостоятельно","Write it myself"),"outline",()->go(6))));
        if(checked&&correct())v.getChildren().add(button(t("Далее  →","Next  →"),"primary",()->{
            advance(l);
        }));
        else{
            var b=button(t("Проверить","Check"),"primary",this::check);b.setDisable(choice<0||checked);
            v.getChildren().addAll(expand(b),label(t("1–3  выбор ответа   ·   Enter  проверка","1–3  select   ·   Enter  check"),"muted"));
        }
        return v;
    }
    private void coach(Lesson l){
        if(l.workshop()){
            var unit=lab.current();
            Coach.lesson(app,l,unit.goal(),tab==2?lab.draft():unit.example(),unit.example(),unit.hint(),unit.frames());
        }else{
            int value=tab==1?parameter:l.parameter();
            var program=l.code(tab==2,value);
            Coach.lesson(app,l,l.question(),program,program,tab==1?l.theory():l.hint(),walkthrough(l).steps());
        }
    }
    private Walkthrough walkthrough(Lesson l){
        return l.workshop()?Walkthrough.workshop(l,lab.current()):
            Walkthrough.basic(l,tab==2,tab==1?parameter:l.parameter());
    }
    private VBox code(Lesson l){
        boolean practice=tab==2;
        int value=tab==1?parameter:l.parameter();
        String[] lines=l.code(practice,value).split("\n");
        var box=box("editor",row(label("Main."+List.of("java","py","js","cpp","cs").get(l.course()),"codeHead"),gap(),label(l.language(),"codeHead")));
        for(int i=0;i<lines.length;i++){
            boolean active=tab==1&&i==1;
            var flow=new TextFlow();
            for(String part:lines[i].split("(?=\\b)|(?<=\\b)")){
                Text text=new Text(part);
                text.getStyleClass().add(part.matches("[0-9]+")?"literal":part.matches("if|for|int|let|range|in")?"keyword":"normal");
                flow.getChildren().add(text);
            }
            flow.setMinWidth(0);
            var line=row(label(" "+(i+1),"codeHead"),expand(flow));
            line.getStyleClass().add(active?"activeLine":"codeLine");box.getChildren().add(line);
        }
        if(tab==1)box.getChildren().add(label(l.calculation(false,value),"trace"));
        return box;
    }
    private TableColumn<Note,String> column(String title,Function<Note,String> f){
        var col=new TableColumn<Note,String>(title);col.setCellValueFactory(cell->new ReadOnlyStringWrapper(f.apply(cell.getValue())));return col;
    }
    private VBox notebook()throws Exception{
        var notes=dao.notes();
        var table=new TableView<Note>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().add(column(t("Заголовок","Title"),Note::title));
        table.getColumns().add(column(t("Курс","Course"),Note::language));
        table.getColumns().add(column(t("Тема","Topic"),n->new Lesson(n.lesson(),app.english).title()));
        table.getColumns().add(column(t("Дата","Date"),Note::updated));
        table.setPlaceholder(label(t("Нет заметок. Создай запись или измени поиск.","No notes. Add one or change the search."),"muted"));
        table.setPrefHeight(265);table.getItems().setAll(notes);
        var search=new TextField();search.setPromptText(t("Поиск по заголовку, тексту или языку","Search titles, text or languages"));
        search.textProperty().addListener((o,a,b)->table.getItems().setAll(notes.stream().filter(n->
            (n.title()+" "+n.body()+" "+n.language()).toLowerCase(Locale.ROOT).contains(b.strip().toLowerCase(Locale.ROOT))).toList()));
        var selected=table.getSelectionModel().selectedItemProperty();
        var preview=label("","body");
        selected.addListener((o,old,n)->preview.setText(n==null?"":n.body()));
        var edit=button(t("Изменить","Edit"),"outline",()->edit(selected.get()));
        var remove=button(t("Удалить","Delete"),"danger",()->{
            if(confirm(app,t("Удалить заметку?","Delete this note?"))){dao.delete(selected.get().id());render();}
        });
        var jump=button(t("Открыть урок","Open lesson"),"plain",()->open(selected.get().lesson()));
        for(var b:List.of(edit,remove,jump))b.disableProperty().bind(selected.isNull());
        return frame(row(label(t("Заметки","Notebook"),"title"),gap(),button(t("+ Создать","+ New note"),"primary",()->edit(null))),
            search,table,row(edit,jump,gap(),remove),preview);
    }
    private void edit(Note note){
        var title=new TextField(note==null?"":note.title());
        var body=new TextArea(note==null?"":note.body());body.setWrapText(true);body.setPrefRowCount(8);
        var lesson=new ComboBox<String>();
        for(int i=0;i<Lesson.TOTAL;i++){
            var item=new Lesson(Lesson.ordered(i),app.english);lesson.getItems().add(item.language()+" · "+item.title());
        }
        var selected=new Lesson(note==null?id:note.lesson(),app.english);
        lesson.getSelectionModel().select(selected.course()*Lesson.SIZE+selected.position());
        var error=label("","error");
        var dialog=new Dialog<Void>();dialog.initOwner(app.window());dialog.setTitle(t("Заметка","Note"));
        Action save=()->{
            if(title.getText().isBlank()||title.getLength()>100||body.getText().isBlank()||body.getLength()>10000){
                error.setText(t("Заполни заголовок (до 100 символов) и текст (до 10 000).","Enter a title (max 100) and text (max 10,000)."));return;
            }
            dao.save(note==null?0:note.id(),Lesson.ordered(lesson.getSelectionModel().getSelectedIndex()),title.getText().strip(),body.getText());go(2);
            dialog.close();
        };
        var cancel=new ButtonType(t("Отмена","Cancel"),ButtonBar.ButtonData.CANCEL_CLOSE);
        var accept=new ButtonType(t("Сохранить","Save"),ButtonBar.ButtonData.OK_DONE);
        var pane=dialog.getDialogPane();pane.getButtonTypes().addAll(cancel,accept);
        pane.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        if(app.dark)pane.getStyleClass().add("dark");
        pane.setContent(box("card",lesson,label(t("Заголовок","Title"),"sub"),title,label(t("Текст","Text"),"sub"),body,error));
        pane.lookupButton(accept).addEventFilter(javafx.event.ActionEvent.ACTION,e->{
            e.consume();error.setText("");attempt(save);
        });
        dialog.showAndWait();
    }
    private VBox stats(){
        int tries=progress.values().stream().mapToInt(Progress::attempts).sum(),hits=progress.values().stream().mapToInt(Progress::hits).sum();
        var metrics=row();
        for(String[] pair:List.of(new String[]{t("Сегодня","Today"),target()==0?"✓":today()+" / "+target()},
                new String[]{t("Решено","Solved"),solved()+" / "+Lesson.TOTAL},new String[]{t("Попытки","Attempts"),""+tries},
                new String[]{t("Точность","Accuracy"),tries==0?"—":Math.round(100.0*hits/tries)+"%"})){
            metrics.getChildren().add(expand(box("card",label(pair[0],"muted"),label(pair[1],"heading"))));
        }
        var m=Milestones.from(progress,LocalDate.now());
        var rewards=row(label(m.xp()+" XP","sub"),label(t("+10 за первый успех в уроке","+10 per first solve"),"muted"),gap(),
            label(t("Дней подряд с новыми решениями","Days in a row with new solves")+"  "+m.streak(),"body"),gap(),
            label(t("Проекты","Projects")+"  "+m.projects()+" / "+Lesson.STAGES*Lesson.LANGUAGES.size(),"body"));
        var v=frame(label(t("Статистика","Progress"),"title"),metrics,rewards);
        if(!m.review().isEmpty()){
            var review=row(label(t("Повтори с Navi","Review with Navi"),"sub"));
            for(int key:m.review().stream().limit(3).toList()){
                var l=new Lesson(key,app.english);
                var b=button(l.title(),"selected",()->{open(key);mode(2);coach(l);});
                b.setGraphic(languageIcon(l.course(),18));b.setWrapText(true);
                review.getChildren().add(b);
            }
            v.getChildren().add(review);
        }
        v.getChildren().add(label(t("Курсы","Courses"),"heading"));
        for(int i=0;i<5;i++){
            int c=i;var b=button(Lesson.LANGUAGES.get(i),"plain",()->open(next(c)));b.setGraphic(languageIcon(i,23));b.setGraphicTextGap(10);b.setAlignment(Pos.CENTER_LEFT);b.setPrefWidth(168);
            v.getChildren().add(row(b,expand(new ProgressBar(count(i)/(double)Lesson.SIZE)),label(count(i)+" / "+Lesson.SIZE,"muted")));
        }
        var week=row();
        for(int j=6;j>=0;j--){
            LocalDate date=LocalDate.now().minusDays(j);
            long n=progress.values().stream().filter(p->date.toString().equals(p.solved())).count();
            week.getChildren().add(expand(box("card",label(date.getDayOfMonth()+"."+date.getMonthValue(),"muted"),label(""+n,"sub"))));
        }
        v.getChildren().addAll(label(t("Решено за неделю","Solved in the last seven days"),"heading"),week);
        return v;
    }
    private VBox profile(){
        var status=label("","good");
        var revise=button(t("Изменить план","Edit plan"),"outline",this::setup);
        revise.setId("editPlan");
        var settings=box("card",label(name,"heading"),
            row(languageIcon(plan.course(),30),label(planStatus(),"sub"),gap(),revise),
            label(plan.levelName(app.english)+"   ·   "+t("Уроков по плану: ","Plan progress: ")+(plan.length()-plan.remaining(progress))+" / "+plan.length()
                +t("   ·   Дней по плану: ","   ·   Planned days: ")+plan.days(),"muted"));
        var motion=new CheckBox(t("Анимации и переходы","Animations and transitions"));
        motion.setSelected(app.motion);motion.setId("motionPreference");
        motion.setOnAction(e->attempt(()->app.setMotion(motion.isSelected())));
        var reminders=button(t("Настроить Gmail","Set up Gmail"),"outline",()->new MailSettings(app).show());
        reminders.setId("openMail");
        settings.getChildren().addAll(row(label(t("Напоминания об уроках","Lesson reminders"),"body"),gap(),reminders),motion);
        var marks=new FlowPane(8,8);
        for(int i=0;i<App.MARKS.size();i++){
            int variant=i;
            var option=button(App.MARKS.get(i),app.mark()==i?"selected":"outline",()->{
                app.setMark(variant);
                render();
            });
            option.setGraphic(picture("concept-"+i,36));
            option.setGraphicTextGap(10);
            marks.getChildren().add(option);
        }
        settings.getChildren().addAll(new Separator(),label(t("Знак в приложении","App symbol"),"sub"),marks);
        var backup=button(t("Создать копию","Back up"),"outline",()->{
            var picker=chooser();picker.setInitialFileName("AstraCode-"+LocalDate.now()+".db");
            var file=picker.showSaveDialog(app.window());
            if(file!=null){db.backup(file.toPath());status.setText(t("Копия сохранена","Backup saved"));}
        });
        var restore=button(t("Восстановить","Restore"),"outline",()->{if(Ui.restore(app))logout();});
        return frame(row(label(t("Профиль","Profile"),"title"),gap(),button(t("Выйти","Sign out"), "outline",()->{
                if(!(studio.unsaved()||writing.unsaved())||confirm(app,t("Выйти и потерять несохранённый код?","Sign out and discard unsaved code?")))logout();
            })),
            settings,box("card",label(t("Резервные копии","Backups"),"heading"),
            label(t("Копия содержит все данные. Для доступа к заметкам нужен исходный пароль. Его нельзя восстановить.",
            "The backup includes all data. You need the original password to read notes. It cannot be recovered."),"muted"),row(backup,restore)),status);
    }
    private void logout()throws Exception{
        writing.clear();studio.clear();
        app.window().setOnCloseRequest(null);
        app.window().getScene().setOnKeyPressed(null);
        content.getChildren().clear();header.getChildren().clear();progress.clear();reviews.clear();name=null;dao=null;
        app.logout();
    }
}
