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
    private int jumpFrom=-1;
    @FXML private ScrollPane scroll;
    private App app;
    private Studio studio;
    private PracticePath advanced;
    private NavigationBar navigation;
    private Database db;
    private StudyDao dao;
    private List<NaviMemory> memories=List.of();
    private NaviMemory memory(int key,NaviMemory.Activity activity){
        return memories.stream().filter(m->m.lesson()==key&&m.activity()==activity).findFirst().orElse(null);
    }
    private void lineAttempt(boolean ok,int part)throws Exception{
        var prior=memory(id,NaviMemory.Activity.GUIDED);
        if(ok)stepDone();
        if(ok&&(prior==null||prior.resolved()||prior.part()!=part))return;
        dao.record(id,null,NaviMemory.Activity.GUIDED,ok?null:NaviMemory.Kind.STATEMENT,part);
        memories=dao.memories();
    }
    private NaviMemory feedback(NaviMemory.Kind kind,int part){
        try{
            recordResult(NaviMemory.Activity.PRACTICE,kind,part);
            return memory(id,NaviMemory.Activity.PRACTICE);
        }catch(Exception ex){
            app.error(t("Не удалось сохранить попытку.","Could not save this attempt."));
            return null;
        }
    }
    private String name;
    private StudyDao.Profile identity;
    private Button profileButton;
    private Map<Integer,Progress> progress;
    private Map<Integer,AdaptivePractice> pending;
    private boolean reviewingTheory;
    private boolean inPractice(){return pending.containsKey(id)&&!reviewingTheory;}
    private int page,id,tab,parameter,choice=-1;
    private boolean checked;
    private boolean retryConcept;
    private final int[] guideSteps=new int[Lesson.TOTAL];
    private final WritingPanel writing=new WritingPanel(this::stepDone,this::flagReview);
    private final WorkshopPanel lab=new WorkshopPanel(this::stepDone);
    private void studied(){attempt(()->dao.studyDay(plan.course(),LocalDate.now()));}
    private String t(String ru,String en){return app.text(ru,en);}
    private Lesson lesson(){return new Lesson(id,app.english);}
    private Progress at(int key){return progress.getOrDefault(key,Progress.EMPTY);}
    private long count(int c){return progress.entrySet().stream().filter(e->new Lesson(e.getKey(),true).course()==c&&e.getValue().complete()).count();}
    private Map<Integer,Progress> courseProgress(){
        var active=new HashMap<Integer,Progress>();
        progress.forEach((key,value)->{
            if(new Lesson(key,true).course()==plan.course())active.put(key,value);
        });
        return active;
    }
    private Set<Integer> independent;
    private StudyPlan plan;
    private int today()throws Exception{return completedKey(LocalDate.now())<0?0:1;}
    private int completedKey(LocalDate day)throws Exception{
        int key=dao.completedStep(plan.course(),day);
        if(key>=Lesson.TOTAL&&key<Lesson.TOTAL+PathLab.SIZE)return key;
        if(key>=0&&key<Lesson.TOTAL&&new Lesson(key,true).course()==plan.course())return key;
        return courseProgress().entrySet().stream().filter(e->day.toString().equals(e.getValue().solved()))
            .mapToInt(Map.Entry::getKey).min().orElse(-1);
    }
    private void flagReview(){
        attempt(()->{
            var review=new CoursePath.Review(LocalDate.now(),0);
            dao.review(id,review);reviews.put(id,review);
        });
    }
    private void stepDone(){attempt(()->dao.completeStep(id,LocalDate.now()));}

    private void setup(){
        reward.dismiss();
        header.setManaged(false);header.setVisible(false);
        var flow=new PlanSetup(app,plan,progress,selected->attempt(()->{
            dao.savePlan(selected);
            plan=selected;
            focusCourse();
            leaveSetup();

        }),plan==null||plan.minutes()==0?null:()->attempt(this::leaveSetup));
        content.getChildren().setAll(flow);
        scroll.setVvalue(0);
    }
    private void leaveSetup()throws Exception{
        header.setManaged(true);header.setVisible(true);
        render();scroll.setVvalue(0);
    }
    private void focusCourse(){
        reviewingTheory=false;
        jumpFrom=-1;
        id=plan.next(progress);
        parameter=lesson().parameter();
        studio.selectCourse(plan.course());
        lab.reset();tab=0;reset();
        page=plan.remaining(progress)==0?8:1;
    }
    private String planStatus(){
        return plan.language()+"   ·   "+plan.minutes()+t(" мин в день"," min a day");
    }

    public void init(App app,Database db,StudyDao dao,String name)throws Exception{
        reward=new LessonCelebration(celebration);
        this.app=app;this.db=db;this.dao=dao;this.name=name;identity=dao.profile();memories=dao.memories();
        advanced=new PracticePath(app,dao,()->attempt(()->go(9)),()->attempt(()->go(0)));
        studio=new Studio(app,()->attempt(this::render));
        app.window().setOnCloseRequest(e->{
            if((studio.unsaved()||writing.unsaved()||advanced.unsaved())&&!confirm(app,t("Закрыть приложение и потерять несохранённый код?","Close and discard unsaved code?"))){e.consume();return;}
            advanced.clear();writing.clear();studio.clear();
        });
        independent=dao.independentWork();progress=dao.progress();pending=dao.pendingPractice();reviews=dao.reviews();
        plan=dao.plan();
        // Scene-level shortcuts are removed when the user signs out.
        app.window().getScene().setOnKeyPressed(event->{
            if(page!=1||inPractice()||tab!=2||lesson().workshop()||event.isControlDown()||event.isAltDown())return;
            int n=switch(event.getCode()){
                case DIGIT1,NUMPAD1 -> 0;case DIGIT2,NUMPAD2 -> 1;case DIGIT3,NUMPAD3 -> 2;default -> -1;
            };
            if(n>=0){event.consume();attempt(()->pick(n));}
            if(event.getCode()==KeyCode.ENTER&&choice>=0&&!checked){event.consume();attempt(this::check);}
        });
        if(plan==null||plan.minutes()==0)setup();else {focusCourse();render();}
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
    private Button languageButton,themeButton;
    private final Motion.Pages pages=new Motion.Pages();

    private void updateHeader(){
        if(navigation==null){
            navigation=new NavigationBar(index->{
                var nav=button("","plain",()->{if(page!=index)go(index);});
                nav.setGraphic(navigationIcon(index));nav.setGraphicTextGap(6);
                if(index==5)nav.setId("openEditor");
                return nav;
            });
            languageButton=button("","plain",()->{app.english=!app.english;app.preferences();render();});
            themeButton=button("","plain",()->{app.dark=!app.dark;app.preferences();render();});
            profileButton=button("","plain",()->go(4));
            profileButton.setId("openProfile");
            profileButton.setGraphic(ProfilePhoto.avatar(identity.nickname(),identity.avatar(),32));
            header.getChildren().setAll(navigation,gap(),languageButton,themeButton,profileButton);
        }
        profileButton.setAccessibleText(t("Профиль","Profile"));
        profileButton.setTooltip(new Tooltip(identity.nickname()));
        languageButton.setText(app.english?"RU":"EN");
        themeIcon(themeButton,app);
        navigation.select(page,app.motion,t("Главная","Home"),t("Уроки","Lessons"),
            t("Редактор","Editor"),t("Заметки","Notes"),t("Статистика","Progress"));
    }
    private void render()throws Exception{render(0);}
    private void render(int direction)throws Exception{
        advanced.cancel();writing.cancel();
        updateHeader();
        Node panel=switch(page){case 9->advanced.view(plan.course());case 1->inPractice()?adaptiveView():study();case 2->notebook();case 3->stats();case 4->profile();case 5->studio.view();case 7->path();case 8->writing.finalView(app,lesson(),()->attempt(()->go(7)));
            case 6->writing.view(app,lesson(),()->attempt(()->go(6)),()->attempt(()->go(1)),
                ()->attempt(()->advance(lesson())),ok->attempt(()->recordResult(NaviMemory.Activity.WRITING,ok?null:NaviMemory.Kind.OUTPUT,0)),
                ()->memories.stream().filter(m->m.lesson()==id&&(m.activity()==NaviMemory.Activity.GUIDED||m.activity()==NaviMemory.Activity.WRITING)).findFirst().orElse(null),
                (ok,part)->attempt(()->lineAttempt(ok,part)));
            default->home();};
        double offset=scroll.getVvalue()*Math.max(0,content.getHeight()-scroll.getViewportBounds().getHeight());
        pages.show(content,panel,app.motion?direction:0,offset);
    }
    private void update(Progress p)throws Exception{
        dao.record(id,p);progress.put(id,p);
    }
    private void open(int key)throws Exception{
        int direction=page==1?Integer.compare(new Lesson(key,true).position(),lesson().position()):0;
        reviewingTheory=false;lab.reset();id=key;tab=0;parameter=lesson().parameter();reset();update(at(id));go(1);
        Motion.page(content.lookup(".workspace"),direction,app.motion);
    }
    private void reset(){choice=-1;checked=false;}
    private void mode(int m)throws Exception{
        if(m==2)reviewingTheory=false;
        reward.dismiss();
        int direction=m-tab;tab=m;reset();render();scroll.setVvalue(0);
        if(app.motion && direction!=0 && content.lookup("#lessonBody") instanceof HBox body){
            Motion.lesson(body,direction);
        }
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
        var confirm=button(t("Проверить","Check"),"primary",()->{});
        confirm.setDisable(true);panel.getChildren().add(expand(confirm));
        for(String answer:items){
            var option=button(answer,"outline",()->{});
            option.setOnAction(e->{
                for(Node other:choices.getChildren())other.getStyleClass().remove("selected");
                option.getStyleClass().add("selected");
                confirm.setDisable(false);
                confirm.setOnAction(event->attempt(()->{
                boolean ok=answer.equals(question.answer());
                dao.record(key,null,NaviMemory.Activity.RECALL,ok?null:NaviMemory.Kind.CONCEPT,0);
                memories=dao.memories();
                if(!ok){
                    result.setText(t("Попробуй ещё раз. ","Try again. ")+memory(key,NaviMemory.Activity.RECALL).question(app.english));
                    result.setManaged(true);confirm.setDisable(true);
                    choices.getChildren().forEach(b->b.getStyleClass().remove("selected"));
                    Motion.withNavi(result,false,app.motion);
                    if(scheduled){
                        var tomorrow=new CoursePath.Review(LocalDate.now().plusDays(1),0);
                        dao.review(key,tomorrow);reviews.put(key,tomorrow);
                    }
                    return;
                }
                dao.completeStep(key,LocalDate.now());
                String message=t("Верно. ","Correct. ")+question.reason();
                if(scheduled){
                    var review=reviews.getOrDefault(key,new CoursePath.Review(LocalDate.now(),0)).answer(ok,LocalDate.now());
                    dao.review(key,review);reviews.put(key,review);
                    message+="\n"+t("Следующее повторение  ","Next review  ")+review.due();
                }
                choices.getChildren().clear();panel.getChildren().remove(confirm);
                result.setText(message);result.setManaged(true);
                Motion.withNavi(result,ok,app.motion);
                if(scheduled){
                    panel.getChildren().add(row(button(t("Открыть урок","Open lesson"),"outline",()->open(key)),gap(),
                        button(due().isEmpty()?t("К плану","Back to path"):t("Далее →","Next →"),"primary",()->go(7))));
                }else panel.getChildren().add(button(t("К практике →","Practice →"),"selected",()->mode(2)));
                }));
            });
            option.setWrapText(true);option.setMinWidth(0);
            choices.getChildren().add(expand(option));
        }
        return panel;
    }
    private String stepTitle(int key){
        return key>=Lesson.TOTAL?new PathLab(plan.course(),key-Lesson.TOTAL,app.english).title:new Lesson(key,app.english).title();
    }
    private void finishDay(int completed)throws Exception{
        if(completed<Lesson.TOTAL)scheduleTomorrow(completed);
        var topic=stepTitle(completed);
        var summary=box("card",label(t("На сегодня всё","Done for today"),"heading"),
            label(t("Завтра повторим тему «","Tomorrow we’ll revisit “")+topic+t("».","”."),"body"),
            row(button(t("На главную","Home"),"outline",()->go(0)),
                button(t("Напоминать по Gmail","Set up Gmail reminders"),"plain",()->new MailSettings(app).show())));
        content.getChildren().setAll(frame(summary));scroll.setVvalue(0);
    }
    private Node path(){
        int target=plan.next(progress);
        boolean finished=plan.remaining(progress)==0;
        var launch=button(t("Финальное испытание","Final challenge"),"selected",()->go(8));
        launch.setId("finalChallenge");
        var queue=due();
        var rail=new VBox(10);
        rail.getChildren().add(expand(button(t("Уроки 33–80","Lessons 33–80"),"selected",()->{advanced.select(-1);go(9);})));
        if(at(id).complete()&&!independent.contains(id)){
            int key=id;
            rail.getChildren().addAll(label(t("Урок пройден. Получится ли написать программу самостоятельно?","Prediction complete. Can you write the program yourself?"),"body"),
                expand(button(t("Напиши · ","Write · ")+lesson().title(),"outline",()->{
                    open(key);writing.retry(key,false);go(6);
                })));
        }
        if(!queue.isEmpty())rail.getChildren().add(recall(queue.getFirst(),true));
        attempt(()->{
            int step=completedKey(LocalDate.now());
            if(step>=0)rail.getChildren().addAll(
                label(t("Цель дня выполнена. Завтра повторим тему «","Goal reached. Tomorrow we’ll revisit “")+stepTitle(step)+t("».","”."),"muted"),
                expand(button(t("Закончить","Finish"),"selected",()->finishDay(step))));
        });
        var trail=new CourseTrail(app,plan,courseProgress(),launch,
            rail,key->attempt(()->open(key)),jumpFrom);
        jumpFrom=-1;
        trail.prefHeightProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
            ()->Math.max(1,scroll.getViewportBounds().getHeight()-1),scroll.viewportBoundsProperty()));
        return trail;
    }
    private void retry(NaviMemory item)throws Exception{
        if(item.activity()==NaviMemory.Activity.RECALL){
            retryConcept=true;
            try{open(item.lesson());}finally{retryConcept=false;}
            return;
        }
        open(item.lesson());
        switch(item.activity()){
            case PRACTICE -> {mode(2);coach(lesson());}
            case WRITING,GUIDED -> {writing.retry(item.lesson(),item.activity()==NaviMemory.Activity.GUIDED);go(6);}
        }
    }
    private boolean scheduledReview;
    private void follow(DailyFocus focus)throws Exception{
        switch(focus.action()){
            case FINISH -> open(focus.key());
            case CHALLENGE -> go(8);
            case NEXT -> {
                if(focus.key()==id&&progress.containsKey(id))go(1);else open(focus.key());
            }
            case REPAIR -> {
                if(focus.mistake()!=null)retry(focus.mistake());
                else {open(focus.key());mode(2);}
            }
            case REVIEW -> {
                scheduledReview=true;retryConcept=true;
                try{open(focus.key());}finally{scheduledReview=false;retryConcept=false;}
            }
        }
    }
    private String advice(DailyFocus focus,Lesson unit,int done,int goal){
        return switch(focus.action()){
            case FINISH -> t("Основное задание уже решено. Давай проверим, получится ли применить правило на новых данных.",
                "You solved the main task. Let’s try the same rule with different inputs.");
            case REPAIR -> focus.mistake()==null?t("Вернёмся к последней ошибке. Попробуй пройти код по одной строке.",
                "Let’s revisit your last mistake and trace the code one line at a time."):focus.mistake().question(app.english);
            case REVIEW -> t("Пора освежить эту тему. Попробуй ответить на один вопрос без подсказки.",
                "Time to revisit this lesson. Try one question without a hint.");
            case CHALLENGE -> t("Все уроки твоего плана пройдены. Проверь себя на самостоятельном проекте.",
                "Your plan is complete. Put your skills to work in the final challenge.");
            case NEXT -> {
                if(goal>0&&done>=goal)yield t("Цель на сегодня выполнена. Если есть силы, можно начать следующую тему.",
                    "Daily goal reached. If you feel like it, start the next topic.");
                if(goal==0)yield t("Сегодня можно отдохнуть. Если хочется продолжить, этот урок следующий по плану.",
                    "You can take a break today. Here’s the next lesson if you want to keep going.");
                if(guideSteps[unit.id()]>0)yield t("Продолжим разбор с шага ","Let’s continue from step ")+(guideSteps[unit.id()]+1)+
                    t(". Попробуй предсказать, что изменится после этой строки.",". Predict what will change after this line.");
                if(unit.position()==0)yield t("Начнём с одной команды. Научимся выводить текст на экран в ",
                    "Start with one statement. Learn to display text in ")+plan.language()+".";
                yield (done>0?t("Хороший темп! ","Nice progress! "):"")+unit.question();
            }
        };
    }
    private HBox dailySummary(LocalDate now,Set<LocalDate> days,int done,int goal){
        boolean complete=plan.remaining(progress)==0;
        var count=label(goal==0?"✓":Math.min(100,Math.round(100f*done/goal))+"%","dailyPercent");
        var dial=new StackPane(new GoalRing(goal==0?1:done,Math.max(1,goal),app.motion,80),count);
        var daily=button("","goalDetails",()->go(3));
        daily.setId("dailyGoal");
        String caption=complete?t("План выполнен","Plan complete"):goal==0?t("День повторения","Review day"):
            t("Шаг дня","Daily step");
        String value=goal==0?t("Без новых уроков","No new lessons due"):done+t(" из "," of ")+goal;
        String note=goal==0?t("Можно повторить пройденное","Revisit an earlier lesson"):
            done>=goal?t("Цель достигнута","Goal reached"):t("До цели осталось  ","To go  ")+(goal-done);
        var text=box("dailyText",label(caption,"sub"),label(value,"dailyValue"),label(note,"muted"));
        daily.setGraphic(row(dial,text));daily.setAccessibleText(caption+" "+value+". "+note);
        daily.setMaxWidth(Double.MAX_VALUE);daily.setAlignment(Pos.CENTER_LEFT);
        int streak=DailyFocus.streak(days,now);
        var title=label(t("Серия занятий","Study streak"),"sub");
        var total=label(streak+" "+dayWord(streak),"streakTotal");total.setId("streakCount");
        var week=row();week.setSpacing(4);
        for(int i=6;i>=0;i--){
            var date=now.minusDays(i);
            String day=date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT,
                app.english?Locale.ENGLISH:Locale.forLanguageTag("ru"));
            var mark=label(days.contains(date)?"✓":Integer.toString(date.getDayOfMonth()),"studyMark");
            mark.setAlignment(Pos.CENTER);
            if(days.contains(date))mark.getStyleClass().add("activeDay");
            if(i==0)mark.getStyleClass().add("currentDay");
            var slot=box("studySlot",label(day,"dayName"),mark);
            slot.setAlignment(Pos.CENTER);slot.setSpacing(4);slot.setPrefWidth(44);
            Tooltip.install(slot,new Tooltip(date+"  ·  "+(days.contains(date)?t("Занятие есть","Studied"):t("Нет занятий","No activity"))));
            week.getChildren().add(expand(slot));
        }
        var series=box("homeSeries",row(title,gap(),total),week);
        series.setSpacing(10);series.setAlignment(Pos.CENTER_LEFT);
        daily.setPrefWidth(410);series.setPrefWidth(500);
        var pair=row(expand(daily),expand(series));pair.setSpacing(16);
        return pair;
    }
    private String dayWord(int n){
        if(app.english)return n==1?"day":"days";
        if(n%100>=11&&n%100<=14)return "дней";
        return switch(n%10){case 1->"день";case 2,3,4->"дня";default->"дней";};
    }
    private VBox home()throws Exception{
        var now=LocalDate.now();
        int completed=completedKey(now);
        int done=completed<0?0:1,goal=1;
        var days=dao.studyDays(plan.course());
        var focus=DailyFocus.choose(plan,progress,pending,memories,reviews,now);
        var recommended=new Lesson(focus.key(),app.english);
        int key=plan.next(progress);
        var current=new Lesson(key,app.english);
        var milestones=Milestones.from(courseProgress(),now);
        var intro=label(t("Привет, ","Hi, ")+identity.nickname(),"heading");intro.setMinWidth(0);
        var browse=button(t("Уроки 33–80  →","Lessons 33–80  →"),"outline",()->{advanced.select(-1);go(9);});
        var hello=row(intro,gap(),browse);
        String action=switch(focus.action()){
            case FINISH -> t("Закрепить тему","Finish practice");
            case REPAIR -> t("Разобрать ошибку","Review mistake");
            case REVIEW -> t("Повторить","Review");
            case CHALLENGE -> t("Начать испытание","Start challenge");
            case NEXT -> courseProgress().isEmpty()?t("Начать урок","Start lesson"):t("Продолжить","Continue");
        };
        var start=button(action,"primary",()->follow(focus));start.setId("naviToday");
        start.setGraphic(glyph("M1 8H17M11 2L17 8L11 14"));
        start.setContentDisplay(ContentDisplay.RIGHT);start.setGraphicTextGap(16);
        var pathButton=button(t("План курса","Course path"),"outline",()->go(7));
        pathButton.setId("coursePath");
        boolean last=focus.action()==DailyFocus.Action.CHALLENGE;
        var subject=label(last?t("Финальное испытание","Final challenge"):recommended.title(),"heroTitle");
        subject.setId("recommendedLesson");
        var suggestion=label(advice(focus,recommended,done,goal),"description");
        var copy=box("heroCopy",row(languageIcon(plan.course(),24),label(last?plan.language().toUpperCase(Locale.ROOT):tag(recommended),"tag")),
            subject,suggestion,row(start));
        copy.setAlignment(Pos.CENTER_LEFT);copy.setPrefWidth(600);copy.setMinWidth(430);
        var cat=new Navi(app.motion);cat.setPrefSize(280,200);cat.setMaxSize(280,200);
        var caption=label(t("Совет Navi","Navi’s pick"),"naviCaption");
        var hero=row(expand(copy),box("homeMentor",caption,cat));hero.getStyleClass().addAll("hero","homeHero");
        var corners=new javafx.scene.shape.Rectangle();
        corners.widthProperty().bind(hero.widthProperty());
        corners.heightProperty().bind(hero.heightProperty());
        corners.setArcHeight(40);corners.setArcWidth(40);
        hero.setClip(corners);
        int course=plan.course(),stage=current.stage();
        var chapter=box("card",row(label(CoursePath.stage(course,stage,app.english),"sub"),gap(),
            label(plan.language()+"   ·   "+count(course)+" / "+Lesson.SIZE,"muted")),
            label(CoursePath.purpose(course,stage,app.english),"muted"));
        chapter.setSpacing(6);
        for(int pos=Lesson.start(stage);pos<Lesson.start(stage+1);pos++){
            int unitKey=Lesson.key(course,pos);
            var unit=new Lesson(unitKey,app.english);
            String mark=at(unitKey).complete()?"✓":String.format("%02d",pos+1);
            var link=button(mark+"     "+unit.title()+(unit.project()?t("    ·    Проект","    ·    Project"):""),
                unitKey==key?"selected":"plain",()->open(unitKey));
            link.setAlignment(Pos.CENTER_LEFT);
            chapter.getChildren().add(expand(link));
        }
        var v=frame(hello,hero,dailySummary(now,days,done,goal));v.setSpacing(16);
        if(done>0){
            var topic=stepTitle(completed);
            var end=button(t("Закончить","Finish"),"primary",()->finishDay(completed));
            end.setId("finishDay");
            v.getChildren().add(1,box("card",row(expand(label(t("На сегодня всё. Завтра повторим тему «","Done for today. Tomorrow we’ll revisit “")+topic+t("».","”."),"sub")),end)));
        }
        var review=reviewLinks();
        if(review!=null)v.getChildren().add(review);
        var beyond=advanced.summary(plan.course());
        chapter.getChildren().add(0,row(pathButton,gap()));
        if(done==0)v.getChildren().add(dailyExercise(now,focus));
        if(!dao.extended(plan.course()).isEmpty()||plan.remaining(progress)==0)v.getChildren().add(beyond);
        else chapter.getChildren().add(beyond);
        v.getChildren().add(chapter);
        var bookmarks=new FlowPane(10,10);
        for(int i=0;i<Lesson.TOTAL;i++)if(at(i).bookmark()&&new Lesson(i,true).course()==plan.course()){
            int saved=i;var item=new Lesson(i,app.english);
            bookmarks.getChildren().add(button(item.language()+" · "+item.title(),"outline",()->open(saved)));
        }
        if(!bookmarks.getChildren().isEmpty())v.getChildren().addAll(label(t("Закладки","Bookmarks"),"sub"),bookmarks);
        return v;
    }
    private VBox dailyExercise(LocalDate date,DailyFocus focus){
        var pool=courseProgress().entrySet().stream().filter(e->e.getValue().complete()).map(Map.Entry::getKey).sorted().toList();
        int key=pool.isEmpty()||focus.action()==DailyFocus.Action.REPAIR||focus.action()==DailyFocus.Action.REVIEW?
            focus.key():pool.get(Math.floorMod(date.toEpochDay(),pool.size()));
        var l=new Lesson(key,app.english);
        var block=box("card");
        var open=button(t("Попробовать","Try it"),"selected",()->{});
        var title=label(t("Задание дня   ·   ","Daily challenge   ·   ")+l.title(),"sub");
        block.getChildren().add(row(title,gap(),open));
        open.setOnAction(e->{
            int i=Math.floorMod(date.toEpochDay()+key,3);
            int start=3+Math.floorMod(date.getDayOfYear()+key,12);
            String code=l.workshop()?l.lab(i).example():l.codeFrom(start,2+i);
            String answer=l.workshop()?l.lab(i).output():""+l.resultFrom(start,2+i);
            var field=new TextField();field.setPromptText(t("Что появится на экране?","Predict the output"));field.setId("dayAnswer");
            var feedback=label("","body");
            var check=button(t("Сверить","Check"),"primary",()->{});
            check.setDisable(true);field.textProperty().addListener((o,a,b)->check.setDisable(b.isBlank()));
            check.setOnAction(event->attempt(()->{
                boolean ok=answer.equals(field.getText().strip());
                dao.record(key,null,NaviMemory.Activity.RECALL,ok?null:NaviMemory.Kind.CONCEPT,0);
                memories=dao.memories();
                if(ok){
                    dao.completeStep(key,LocalDate.now());
                    var previous=reviews.get(key);
                    var r=previous==null?new CoursePath.Review(LocalDate.now().plusDays(1),0):
                        previous.due().isAfter(LocalDate.now())?previous:previous.answer(true,LocalDate.now());
                    dao.review(key,r);reviews.put(key,r);go(0);
                }else{
                    feedback.setText(AdaptivePractice.hint(l));Motion.withNavi(feedback,false,app.motion);
                    field.selectAll();field.requestFocus();
                }
            }));
            field.setOnAction(event->check.fire());
            block.getChildren().setAll(title,box("editor",label(code,"codeHead")),row(expand(field),check),feedback);
            Motion.reveal(block,app.motion);field.requestFocus();
        });
        return block;
    }
    private void scheduleTomorrow(int key)throws Exception{
        var tomorrow=LocalDate.now().plusDays(1);
        var current=reviews.get(key);
        if(current==null||current.due().isAfter(tomorrow)){
            var review=new CoursePath.Review(tomorrow,0);
            dao.review(key,review);reviews.put(key,review);
        }
    }
    private VBox reviewLinks(){
        var keys=new LinkedHashSet<Integer>();
        keys.addAll(due());
        for(var item:memories)if(!item.resolved()&&new Lesson(item.lesson(),true).course()==plan.course())keys.add(item.lesson());
        if(keys.isEmpty())return null;
        var links=new FlowPane(8,8);
        keys.stream().limit(4).forEach(k->links.getChildren().add(button(new Lesson(k,app.english).title(),"outline",()->{
            if(due().contains(k)){scheduledReview=true;retryConcept=true;try{open(k);}finally{scheduledReview=false;retryConcept=false;}}
            else open(k);
        })));
        return box("card",label(t("Темы для повторения","Topics to review"),"sub"),links);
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
        side.getChildren().addAll(new Separator(),module);
        int start=Lesson.start(l.stage());
        var completed=java.util.stream.IntStream.range(start,Lesson.start(l.stage()+1))
            .filter(pos->at(Lesson.key(l.course(),pos)).complete()).count();
        var progressBar=expand(new ProgressBar(completed/(double)(Lesson.start(l.stage()+1)-start)));
        side.getChildren().addAll(progressBar,new Separator());
        for(int j=start;j<Lesson.start(l.stage()+1);j++){
            int key=Lesson.key(l.course(),j);
            var unit=new Lesson(key,app.english);
            var b=button((at(key).complete()?"✓  ":String.format("%02d  ",j+1))+unit.title(),id==key?"selected":"plain",()->open(key));
            b.setId("unit"+(j+1));
            b.setMinWidth(0);b.setWrapText(true);
            b.setAlignment(Pos.CENTER_LEFT);side.getChildren().add(expand(b));
        }
        side.getChildren().addAll(new Separator(),expand(button(t("Уроки 33–80 →","Lessons 33–80 →"),"plain",()->{advanced.select(-1);go(9);})));
        var previous=button("","plain",()->open(Lesson.key(l.course(),l.position()-1)));
        previous.setDisable(l.position()==0);
        previous.setGraphic(glyph("M12 2L5 9L12 16"));
        previous.setAccessibleText(t("Предыдущий урок","Previous lesson"));
        var next=button("","plain",()->advance(l));
        next.setGraphic(glyph("M5 2L12 9L5 16"));
        next.setAccessibleText(l.position()==Lesson.SIZE-1?t("Испытание","Challenge"):t("Следующий урок","Next lesson"));
        var bookmark=button("",at(id).bookmark()?"selected":"plain",()->{
            var p=at(id);update(new Progress(p.attempts(),p.hits(),p.solved(),!p.bookmark(),p.wrong()));render();
        });
        bookmark.setGraphic(glyph("M3 2H16V19L9.5 14L3 19Z"));
        bookmark.setAccessibleText(at(id).bookmark()?t("Убрать закладку","Remove bookmark"):t("В закладки","Bookmark"));
        for(var control:List.of(previous,next,bookmark))control.setTooltip(new Tooltip(control.getAccessibleText()));
        var top=row(previous,label(t("Основы · ","Basics · ")+(l.position()+1)+" / "+Lesson.SIZE,"muted"),next,
            gap(),button("+ "+t("Заметка","Note"),"outline",()->edit(null)),bookmark);
        top.setSpacing(4);
        var tabs=row();tabs.setSpacing(6);
        String[] titles={t("Разбери","Explore"),t("Измени","Change"),t("Предскажи","Predict")};
        for(int i=0;i<3;i++){
            int m=i;
            var b=button(titles[i],tab==i?"selected":"plain",()->{if(tab!=m)mode(m);});
            b.setGraphic(label(""+(i+1),"stepDot"));b.setGraphicTextGap(8);
            b.getStyleClass().add("lessonTab");tabs.getChildren().add(b);
        }
        var mentor=button(t("Спросить Navi","Ask Navi"),"outline",()->coach(l));
        mentor.setId("lessonCoach");
        var write=button(t("Напиши","Write"),"plain",()->{
            if(pending.containsKey(id)){reviewingTheory=false;render();}else go(6);
        });
        write.setId("writeLesson");
        write.getStyleClass().add("lessonTab");write.setGraphic(label("4","stepDot"));write.setGraphicTextGap(8);
        tabs.getChildren().addAll(write,gap(),mentor);
        var launch=button(t("В редактор","Edit code"),"outline",()->{
            String program=l.workshop()?(tab==2?l.lab(0).runnable():lab.runnable()):
                Workshop.wrap(l,l.code(tab==2,tab==1?parameter:l.parameter()));
            if(studio.example(l.course(),program))go(5);
        });
        launch.setId("lessonEditor");
        VBox right;
        if(tab==0){
            if(l.workshop())lab.load(l,0);
            right=box("card");
        }else if(l.workshop()){
            right=lab.panel(l,tab,app.motion,reward.visible(),()->attempt(this::render),m->attempt(()->mode(m)),
                this::feedback,()->attempt(()->advance(l)),()->coach(l),()->attempt(()->go(6)));
        }else right=tab==1?experiment(l):practice(l);
        var editor=l.workshop()?lab.editor(l,tab):code(l);
        if(tab==0){
            var quiz=recall(id,scheduledReview);
            quiz.getStyleClass().remove("card");
            int key=id;
            var guide=new LessonGuide(walkthrough(l),editor,right,quiz,()->attempt(()->mode(1)),step->guideSteps[key]=step);
            if(retryConcept)right.getChildren().setAll(quiz);
            else guide.show(guideSteps[key]);
        }
        editor.setPrefWidth(480);editor.setMinWidth(295);right.setPrefWidth(440);right.setMinWidth(295);
        var traceButton=button(tab==2?t("▶  Разобрать решение","▶  Trace solution"):t("▶  По строкам","▶  Trace code"),
            "step",()->new TracePlayer(app,walkthrough(l)).show());
        traceButton.setId("openTrace");
        var tools=(HBox)editor.getChildren().getFirst();
        tools.getChildren().removeLast();
        launch.getStyleClass().remove("outline");launch.getStyleClass().add("step");
        launch.setGraphic(glyph("M4 3H1V18H16V14 M9 1H18V10 M7 12L18 1"));
        launch.setTooltip(new Tooltip(launch.getText()));
        launch.contentDisplayProperty().bind(javafx.beans.binding.Bindings.when(editor.widthProperty().lessThan(450))
            .then(ContentDisplay.GRAPHIC_ONLY).otherwise(ContentDisplay.LEFT));
        if((tab!=2||attempted())&&!(tab==1&&l.topic()==0))tools.getChildren().addAll(traceButton,launch);
        else if(tab==2&&l.workshop())lab.onAttempt(()->{
            if(!tools.getChildren().contains(traceButton))tools.getChildren().addAll(traceButton,launch);
        });
        var split=row(expand(editor),expand(right));split.setId("lessonBody");split.setFillHeight(false);split.setAlignment(Pos.TOP_LEFT);split.setSpacing(18);
        var v=box("workspace",top,label(l.title(),"title"),label(l.workshop()?lab.goal():l.question(),"muted"),tabs,split);
        if(pending.containsKey(id))v.getChildren().add(1,button(t("Вернуться к закреплению","Resume practice"),"selected",()->{
            reviewingTheory=false;render();
        }));
        v.setMinWidth(0);
        var layout=new HBox(side,expand(v));layout.setAlignment(Pos.TOP_LEFT);layout.setMaxWidth(1450);
        side.minHeightProperty().bind(scroll.heightProperty().subtract(3));return layout;
    }
    private VBox experiment(Lesson l){
        var minus=button("−","stepper",()->{});
        var plus=button("+","stepper",()->{});
        minus.setDisable(parameter==0);plus.setDisable(parameter==8);
        minus.setId("decrease");plus.setId("increase");
        String field=switch(l.topic()){case 0->t("Бонус","Bonus");case 1->t("Порог","Threshold");default->t("Шаги","Steps");};
        var value=label(""+parameter,"heading");value.setId("experimentValue");
        var counter=row(minus,value,plus);counter.getStyleClass().add("counter");
        var panel=box("card",label(l.challenge(),"sub"),row(label(field,"body"),gap(),counter));
        var check=button(t("Проверить","Check"),"primary",()->{});
        var prediction=new VBox();
        Runnable resetPrediction=()->{
            var predict=Reasoning.form(app,t("Что хранится в score после каждой строки? Почему?","What does score hold after each line? Why?"),
                new String[]{"score = 3","score += "+parameter},new int[]{3,3+parameter},
                t("Сначала берём старое значение, прибавляем бонус и сохраняем сумму в score.","Read the old value, add the bonus and store the sum in score."),
                this::flagReview,()->check.fire());
            prediction.getChildren().setAll(predict);
        };
        if(l.topic()==0){panel.getChildren().add(prediction);resetPrediction.run();}
        check.setId("checkExperiment");
        check.setOnAction(e->{
            studied();
            boolean ok=l.reached(parameter);
            if(ok)stepDone();
            String hint=ok?t("Верно!","Correct!"):
                l.topic()==1&&parameter>5?t("Цена не изменилась. Попробуй меньший порог.","The price stayed the same. Try a lower threshold."):
                l.topic()==1?t("Скидка сработала. Увеличь порог.","The discount applied. Raise the threshold."):
                l.result(false,parameter)<(l.topic()==0?10:11)?t("Пока меньше цели. Увеличь значение.","Below the target. Try a larger value."):
                t("Получилось больше цели. Уменьши значение.","Above the target. Try a smaller value.");
            var result=label(hint,"body");result.setId("experimentResult");
            panel.getChildren().add(result);
            Motion.withNavi(result,ok,app.motion);
            var calculation=label(l.calculation(false,parameter),"trace");
            calculation.setId("experimentOutput");
            ((VBox)content.lookup("#exampleCode")).getChildren().add(calculation);
            Motion.reveal(calculation,app.motion);
            if(ok){
                check.setText(t("Предскажи  →","Predict  →"));
                check.setOnAction(event->attempt(()->mode(2)));
            }else check.setDisable(true);
        });
        var verify=check.getOnAction();
        java.util.function.IntConsumer adjust=n->{
            parameter=Math.clamp(n,0,8);
            value.setText(Integer.toString(parameter));
            minus.setDisable(parameter==0);plus.setDisable(parameter==8);
            var code=(VBox)content.lookup("#exampleCode");
            var line=(HBox)code.lookup("#sourceRow1");
            fillCode((TextFlow)line.getChildren().getLast(),l.code(false,parameter).lines().skip(1).findFirst().orElseThrow());
            panel.getChildren().removeIf(node->"experimentResult".equals(node.getId()));
            code.getChildren().removeIf(node->"experimentOutput".equals(node.getId()));
            if(l.topic()==0){check.setVisible(false);check.setManaged(false);resetPrediction.run();}
            check.setDisable(false);check.setText(t("Проверить","Check"));check.setOnAction(verify);
        };
        if(l.topic()==0){
            check.setVisible(false);check.setManaged(false);
            check.addEventHandler(javafx.event.ActionEvent.ACTION,e->{
                if(l.reached(parameter)){check.setManaged(true);check.setVisible(true);}
            });
            panel.getChildren().add(check);
        }
        minus.setOnAction(e->adjust.accept(parameter-1));
        plus.setOnAction(e->adjust.accept(parameter+1));
        if(l.topic()==0)return panel;
        panel.getChildren().add(row(expand(check),button(t("Сбросить","Reset"),"plain",()->adjust.accept(l.parameter()))));
        return panel;
    }
    private boolean correct(){return choice>=0&&lesson().choices().get(choice)==lesson().answer();}
    private void pick(int n)throws Exception{if(checked&&correct())return;choice=n;checked=false;render();}
    private void check()throws Exception{
        if(choice<0||checked)return;
        recordResult(NaviMemory.Activity.PRACTICE,correct()?null:
            NaviMemory.prediction(lesson(),lesson().choices().get(choice)),0);
        checked=true;render();
    }
    private void advance(Lesson l)throws Exception{
        if(l.position()<Lesson.SIZE-1)open(Lesson.key(l.course(),l.position()+1));
        else go(8);
    }
    private void recordResult(NaviMemory.Activity activity,NaviMemory.Kind kind,int part)throws Exception{
        boolean ok=kind==null;
        var old=at(id);
        boolean advances=ok&&!old.complete()&&plan.next(progress)==id;
        if(!ok&&old.complete()){
            var tomorrow=new CoursePath.Review(LocalDate.now().plusDays(1),0);
            dao.review(id,tomorrow);reviews.put(id,tomorrow);
        }
        var extra=ok?AdaptivePractice.afterCorrection(id,old,memories):null;
        var result=new Progress(old.attempts()+1,old.hits()+(ok?1:0),
            ok&&extra==null&&!old.complete()?LocalDate.now().toString():old.solved(),old.bookmark(),!ok);
        dao.record(id,result,activity,kind,part,extra);
        if(ok&&activity==NaviMemory.Activity.WRITING)independent.add(id);
        if(ok)stepDone();
        progress.put(id,result);memories=dao.memories();
        if(extra!=null){
            pending.put(id,extra);reviewingTheory=false;
            if(page==6)go(1);
            else scroll.setVvalue(0);
        }else if(ok&&!old.complete())celebrate(advances);
        else reward.dismiss();
    }
    private void celebrate(boolean advances){
        var unit=lesson();
        if(unit.topic()==0&&!independent.contains(id))flagReview();
        jumpFrom=advances?unit.position():-1;
        reward.show(app,unit,count(unit.course()),()->attempt(()->go(7)));
    }
    private void answerExtra(AdaptivePractice current,boolean ok)throws Exception{
        if(current!=pending.get(id)||reward.visible())return;
        var old=at(id);
        var next=current.next(ok);
        boolean advances=plan.next(progress)==id;
        // Guided concept checks are formative. Only independent predictions affect accuracy.
        var result=current.concept()?old:new Progress(old.attempts()+1,old.hits()+(ok?1:0),
            next==null?LocalDate.now().toString():null,old.bookmark(),!ok);
        dao.record(id,result,null,null,0,next);
        if(ok)stepDone();
        progress.put(id,result);
        if(next==null){
            pending.remove(id);
            celebrate(advances);
        }else{
            pending.put(id,next);
            render();scroll.setVvalue(0);
        }
    }
    private VBox adaptiveView(){
        var l=lesson();
        var state=pending.get(id);
        var cat=new Navi(app.motion);cat.setPrefSize(84,72);cat.setMaxSize(84,72);
        String reason=state.concept()?(state.misses()==0?
            t("Задание решено. Сначала проверим правило, затем применим его на другом примере.",
              "Task solved. Check the rule first, then try it on a different example."):
            t("Вывод пока не совпал. Давай разберём один шаг и попробуем с другими данными.",
              "The output didn’t match. Let’s review one step and try different data.")):
            t("Теперь проверь себя на другом примере. Предскажи вывод без запуска программы.",
              "Try a different example. Predict the output without running the program.");
        var back=button(t("К теории","Review theory"),"outline",()->{
            reviewingTheory=true;tab=0;reset();render();scroll.setVvalue(0);
        });
        var head=row(label(l.title(),"title"),gap(),back);
        var panel=frame(head,row(cat,expand(box("profileCopy",label("Navi","sub"),label(reason,"body")))));
        panel.setMaxWidth(980);panel.setId("adaptivePractice");
        var feedback=label("","body");feedback.setId("extraFeedback");
        feedback.managedProperty().bind(feedback.textProperty().isNotEmpty());
        var check=button(t("Проверить","Check"),"primary",()->{});
        check.setId("extraCheck");
        if(state.concept()){
            var quiz=Recall.forUnit(l);
            var group=new ToggleGroup();
            var items=new ArrayList<>(List.of(quiz.answer(),quiz.other()));
            Collections.shuffle(items);
            var block=box("card",label(t("Шаг 1 из 2  ·  Правило","Step 1 of 2  ·  The rule"),"tag"),label(quiz.question(),"sub"));
            for(String answer:items){
                var option=new RadioButton(answer);option.setWrapText(true);
                option.setToggleGroup(group);option.setUserData(answer);
                block.getChildren().add(option);
            }
            check.disableProperty().bind(group.selectedToggleProperty().isNull());
            check.setOnAction(e->attempt(()->{
                if(pending.get(id)!=state)return;
                studied();
                boolean correct=quiz.answer().equals(group.getSelectedToggle().getUserData());
                if(!correct){
                    group.selectToggle(null);cat.react(false);
                    feedback.setText(AdaptivePractice.hint(l));
                    Motion.reveal(feedback,app.motion);return;
                }
                stepDone();cat.react(true);group.getToggles().forEach(o->((RadioButton)o).setDisable(true));
                feedback.setText(quiz.reason());Motion.reveal(feedback,app.motion);
                check.setText(t("К новому примеру","Try the example"));
                check.setOnAction(ev->attempt(()->answerExtra(state,true)));
            }));
            block.getChildren().addAll(feedback,expand(check));
            panel.getChildren().add(block);
        }else{
            var sample=state.example(l);
            var editor=box("editor",label(l.language(),"codeHead"));
            editor.setMinWidth(0);editor.setSpacing(5);
            int index=0;
            for(String text:sample.code().split("\\n")){
                var flow=new TextFlow();fillCode(flow,text);flow.setMinWidth(0);
                var line=row(label(""+(++index),"codeHead"),expand(flow));
                line.getStyleClass().add("codeLine");editor.getChildren().add(line);
            }
            var answer=new TextField();answer.setId("extraAnswer");
            answer.setPromptText(t("Введи результат без кавычек","Output without quotes"));
            answer.setAccessibleText(t("Что выведет программа?","What will it print?"));
            check.disableProperty().bind(answer.textProperty().map(String::isBlank));
            check.setOnAction(e->attempt(()->answerExtra(state,sample.accepts(answer.getText()))));
            answer.setOnAction(e->check.fire());
            var hint=button(t("С чего начать?","Where do I start?"),"plain",()->{
                feedback.setText(AdaptivePractice.hint(l));
                Motion.reveal(feedback,app.motion);
            });
            var form=box("card",label(t("Что выведет программа?","What will it print?"),"sub"),
                answer,expand(check),hint,feedback);
            form.setPrefWidth(350);form.setMinWidth(310);
            var pair=row(expand(editor),form);pair.setAlignment(Pos.TOP_LEFT);pair.setFillHeight(false);
            panel.getChildren().add(pair);
        }
        Motion.reveal(panel,app.motion);
        return panel;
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
                else Motion.withNavi(result,true,app.motion);
            }
            else{
                var memory=memory(id,NaviMemory.Activity.PRACTICE);
                var feedback=label(memory.repeats()>1?memory.summary(app.english)+" "+memory.checkpoint(l).question():
                    memory.question(app.english),"inset");
                feedback.setId("feedback");Motion.withNavi(feedback,false,app.motion);
                v.getChildren().addAll(feedback,button(t("Разобрать с Navi","Think with Navi"),"selected",()->coach(l)));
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
    private boolean attempted(){return lesson().workshop()?lab.attempted():checked;}
    private void coach(Lesson l){
        var memory=memories.stream().filter(m->m.lesson()==l.id()&&m.activity()!=NaviMemory.Activity.WRITING&&m.activity()!=NaviMemory.Activity.GUIDED)
            .findFirst().orElse(null);
        if(l.workshop()){
            var unit=lab.current();
            Coach.lesson(app,l,unit.goal(),tab==2?lab.draft():unit.example(),unit.example(),unit.frames(),memory,tab==0||tab==2&&attempted());
        }else{
            int value=tab==1?parameter:l.parameter();
            var program=l.code(tab==2,value);
            Coach.lesson(app,l,l.question(),program,program,walkthrough(l).steps(),memory,tab==0||tab==2&&attempted());
        }
    }
    private Walkthrough walkthrough(Lesson l){
        return l.workshop()?Walkthrough.workshop(l,lab.current()):
            Walkthrough.basic(l,tab==2,tab==1?parameter:l.parameter());
    }
    private void fillCode(TextFlow flow,String source){
        flow.getChildren().clear();
        for(String part:source.split("(?=\\b)|(?<=\\b)")){
            Text text=new Text(part);
            text.getStyleClass().add(part.matches("[0-9]+")?"literal":part.matches("if|for|int|let|range|in")?"keyword":"normal");
            flow.getChildren().add(text);
        }
    }
    private VBox code(Lesson l){
        boolean practice=tab==2;
        int value=tab==1?parameter:l.parameter();
        String[] lines=l.code(practice,value).split("\n");
        var box=box("editor",row(label("Main."+List.of("java","py","js","cpp","cs").get(l.course()),"codeHead"),gap(),label(l.language(),"codeHead")));
        for(int i=0;i<lines.length;i++){
            boolean active=tab==1&&i==1;
            var flow=new TextFlow();
            fillCode(flow,lines[i]);
            flow.setMinWidth(0);
            var line=row(label(" "+(i+1),"codeHead"),expand(flow));line.setId("sourceRow"+i);
            line.getStyleClass().add(active?"activeLine":"codeLine");box.getChildren().add(line);
        }
        box.setId("exampleCode");
        return box;
    }
    private TableColumn<Note,String> column(String title,Function<Note,String> f){
        var col=new TableColumn<Note,String>(title);col.setCellValueFactory(cell->new ReadOnlyStringWrapper(f.apply(cell.getValue())));return col;
    }
    private final String[] noteQueries={"","","","",""};
    private final int[] noteSelection=new int[Lesson.LANGUAGES.size()];
    private VBox notebook()throws Exception{
        var notes=dao.notes().stream().filter(n->n.language().equals(plan.language())).toList();
        var table=new TableView<Note>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().add(column(t("Заголовок","Title"),Note::title));
        table.getColumns().add(column(t("Курс","Course"),Note::language));
        table.getColumns().add(column(t("Тема","Topic"),n->new Lesson(n.lesson(),app.english).title()));
        table.getColumns().add(column(t("Дата","Date"),Note::updated));
        table.setPrefHeight(265);
        int course=plan.course();
        var search=new TextField();
        search.setPromptText(t("Поиск по теме урока, заголовку или тексту","Search by lesson, title or text"));
        search.setId("noteSearch");
        var clear=button(t("Сбросить","Clear"),"plain",search::clear);
        clear.disableProperty().bind(search.textProperty().isEmpty());
        var selected=table.getSelectionModel().selectedItemProperty();
        var preview=label("","body");
        selected.addListener((o,old,n)->{
            preview.setText(n==null?"":n.body());
            if(n!=null)noteSelection[course]=n.id();
        });
        var total=label("","muted");
        Runnable filter=()->{
            String query=search.getText().strip().toLowerCase(Locale.ROOT);
            noteQueries[course]=search.getText();
            int previous=noteSelection[course];
            table.getItems().setAll(notes.stream().filter(n->
                (n.title()+" "+n.body()+" "+n.language()+" "+new Lesson(n.lesson(),app.english).title())
                    .toLowerCase(Locale.ROOT).contains(query)).toList());
            table.sort();
            total.setText(table.getItems().size()+" / "+notes.size());
            table.setPlaceholder(label(notes.isEmpty()?t("Здесь появятся твои заметки к урокам.","Your lesson notes will appear here."):
                t("Совпадений нет. Попробуй другое слово.","No matches. Try a different word."),"muted"));
            if(!table.getItems().isEmpty()){
                var match=table.getItems().stream().filter(n->n.id()==previous).findFirst().orElse(table.getItems().getFirst());
                table.getSelectionModel().select(match);
                table.scrollTo(match);
            }
        };
        search.setText(noteQueries[course]);
        filter.run();
        search.textProperty().addListener((o,a,b)->filter.run());
        var edit=button(t("Изменить","Edit"),"outline",()->edit(selected.get()));
        var remove=button(t("Удалить","Delete"),"danger",()->{
            if(confirm(app,t("Удалить заметку?","Delete this note?"))){dao.delete(selected.get().id());render();}
        });
        var jump=button(t("Открыть урок","Open lesson"),"plain",()->open(selected.get().lesson()));
        for(var b:List.of(edit,remove,jump))b.disableProperty().bind(selected.isNull());
        return frame(row(label(t("Заметки","Notebook"),"title"),gap(),button(t("+ Создать","+ New note"),"primary",()->edit(null))),
            row(expand(search),clear,total),table,row(edit,jump,gap(),remove),preview);
    }
    private void edit(Note note){
        var title=new TextField(note==null?"":note.title());
        var body=new TextArea(note==null?"":note.body());body.setWrapText(true);body.setPrefRowCount(8);
        var lesson=new ComboBox<String>();
        for(int i=0;i<Lesson.SIZE;i++){
            var item=new Lesson(Lesson.key(plan.course(),i),app.english);lesson.getItems().add(item.language()+" · "+item.title());
        }
        var selected=new Lesson(note==null?id:note.lesson(),app.english);
        lesson.getSelectionModel().select(selected.position());
        var error=label("","error");
        var dialog=new Dialog<Void>();dialog.initOwner(app.window());dialog.setTitle(t("Заметка","Note"));
        Action save=()->{
            if(title.getText().isBlank()||title.getLength()>100||body.getText().isBlank()||body.getLength()>10000){
                error.setText(t("Заполни заголовок (до 100 символов) и текст (до 10 000).","Enter a title (max 100) and text (max 10,000)."));return;
            }
            dao.save(note==null?0:note.id(),Lesson.key(plan.course(),lesson.getSelectionModel().getSelectedIndex()),title.getText().strip(),body.getText());
            noteQueries[plan.course()]="";go(2);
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
    private VBox stats()throws Exception{
        var progress=courseProgress();
        int tries=progress.values().stream().mapToInt(Progress::attempts).sum(),hits=progress.values().stream().mapToInt(Progress::hits).sum();
        var metrics=row();
        for(String[] pair:List.of(
                new String[]{t("Решено","Solved"),count(plan.course())+" / "+Lesson.SIZE},new String[]{t("Попытки","Attempts"),""+tries},
                new String[]{t("Точность","Accuracy"),tries==0?"—":Math.round(100.0*hits/tries)+"%"})){
            metrics.getChildren().add(expand(box("card",label(pair[0],"muted"),label(pair[1],"heading"))));
        }
        var m=Milestones.from(progress,LocalDate.now());
        var rewards=row(label(m.xp()+" XP","sub"),label(t("+10 за первый успех в уроке","+10 per first solve"),"muted"),gap(),
            label(t("Серия занятий","Study streak")+"  "+DailyFocus.streak(dao.studyDays(plan.course()),LocalDate.now()),"body"),gap(),
            label(t("Проекты","Projects")+"  "+m.projects()+" / "+Lesson.STAGES,"body"));
        var v=frame(label(t("Статистика","Progress"),"title"));
        long written=independent.stream().filter(k->new Lesson(k,true).course()==plan.course()).count();
        var practice=box("card",row(label(t("Самостоятельный код","Independent coding"),"sub"),gap(),label(written+" / "+Lesson.SIZE,"sub")),
            expand(new ProgressBar((double)written/Lesson.SIZE)),
            label(t("Здесь учитываются программы, для которых ты прошёл проверки, сделал прогноз и сверил объяснение.",
                "Counts programs with passing runs, correct predictions and a self-reviewed explanation."),"muted"));
        for(int pos=0;pos<Lesson.SIZE;pos++){
            int key=Lesson.key(plan.course(),pos);
            if(at(key).complete()&&!independent.contains(key)){
                practice.getChildren().add(button(t("Написать код · ","Write code · ")+new Lesson(key,app.english).title(),"selected",()->{
                    open(key);writing.retry(key,false);go(6);
                }));
                break;
            }
        }
        v.getChildren().add(practice);
        var topics=reviewLinks();
        if(topics!=null)v.getChildren().add(topics);
        var details=new TitledPane(t("Попытки, точность и опыт","Attempts, accuracy and XP"),new VBox(12,metrics,rewards));
        details.setExpanded(false);
        v.getChildren().add(label(t("Шаг дня   ","Daily step   ")+today()+" / 1","sub"));
        v.getStyleClass().add("statistics");
        var focus=memories.stream().filter(x->!x.resolved()&&new Lesson(x.lesson(),true).course()==plan.course()).findFirst();
        var unfinished=pending.keySet().stream().map(k->new Lesson(k,app.english))
            .filter(l->l.course()==plan.course()).min(Comparator.comparingInt(Lesson::position));
        if(unfinished.isPresent()){
            var unit=unfinished.get();
            v.getChildren().add(box("card",row(label("Navi  ·  "+unit.title(),"sub"),gap(),
                button(t("Закрепить тему","Finish practice"),"selected",()->open(unit.id()))),
                label(t("Основное задание решено. Осталось применить правило на другом примере.",
                    "Main task solved. Apply the same rule to a different example."),"body")));
        }else if(focus.isPresent()){
            var item=focus.get();
            var unit=new Lesson(item.lesson(),app.english);
            var retry=button(t("Потренироваться","Try again"),"selected",()->retry(item));
            retry.setId("naviRetry");
            v.getChildren().add(box("card",row(label("Navi  ·  "+unit.title(),"sub"),gap(),retry),
                label(item.summary(app.english),"body")));
        }else if(!m.review().isEmpty()){
            var review=row(label(t("Повтори с Navi","Review with Navi"),"sub"));
            for(int key:m.review().stream().limit(3).toList()){
                var l=new Lesson(key,app.english);
                var b=button(l.title(),"selected",()->{open(key);mode(2);coach(l);});
                b.setGraphic(languageIcon(l.course(),18));b.setWrapText(true);
                review.getChildren().add(b);
            }
            v.getChildren().add(review);
        }
        int course=plan.course();
        v.getChildren().add(row(languageIcon(course,25),label(plan.language(),"sub"),
            expand(new ProgressBar(count(course)/(double)Lesson.SIZE)),label(count(course)+" / "+Lesson.SIZE,"muted")));
        var now=LocalDate.now();
        var days=now.minusDays(6).datesUntil(now.plusDays(1)).toList();
        var work=dao.extended(course);
        var solved=days.stream().mapToLong(day->progress.values().stream()
            .filter(p->day.toString().equals(p.solved())).count()+work.values().stream().filter(p->day.equals(p.solved())).count()).toArray();
        long peak=Math.max(1,Arrays.stream(solved).max().orElse(0));
        var week=row();
        week.setId("weekChart");
        var locale=app.english?Locale.ENGLISH:Locale.forLanguageTag("ru");
        for(int j=0;j<days.size();j++){
            var day=days.get(j);
            var bar=new Region();
            bar.getStyleClass().add(solved[j]==0?"weekEmpty":day.equals(now)?"weekToday":"weekBar");
            bar.setMaxWidth(40);
            double height=solved[j]==0?3:Math.max(8,82.0*solved[j]/peak);
            bar.setMinHeight(height);bar.setMaxHeight(height);
            var plot=new StackPane(bar);plot.setAlignment(Pos.BOTTOM_CENTER);plot.setPrefHeight(84);
            String weekday=day.equals(now)?t("Сегодня","Today"):day.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT,locale);
            var col=box("weekDay",label(""+solved[j],"sub"),plot,label(weekday,"muted"));
            col.setAlignment(Pos.CENTER);col.setSpacing(6);col.setPrefWidth(0);col.setMinWidth(0);
            Tooltip.install(col,new Tooltip(day.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM",locale))+" · "+solved[j]));
            week.getChildren().add(expand(col));
        }
        var summary=row(label(t("За последние 7 дней","Last 7 days"),"heading"),gap(),
            label(t("Решено  ","Solved  ")+Arrays.stream(solved).sum(),"sub"));
        var dates=dao.studyDays(course);
        long active=days.stream().filter(dates::contains).count();
        long lastWeek=days.stream().filter(d->dates.contains(d.minusWeeks(1))).count();
        var report=box("card",summary,week,label(t("Дней с практикой за неделю  ","Practice days this week  ")+active+" / 7   ·   "+
            t("Неделей раньше  ","Previous week  ")+lastWeek+" / 7","muted"));
        var weeklyFocus=DailyFocus.choose(plan,this.progress,pending,memories,reviews,now);
        var suggested=new Lesson(weeklyFocus.key(),app.english);
        var weeklyAction=button(weeklyFocus.action()==DailyFocus.Action.CHALLENGE?t("Испытание","Challenge"):suggested.title(),"selected",()->follow(weeklyFocus));
        report.getChildren().add(row(expand(label(active==0?t("Начни с одного короткого задания.","Start with one short exercise."):
            active>lastWeek?t("На этой неделе ты занимаешься чаще. Попробуй объяснить следующий пример без подсказок.","More active days this week. Try explaining the next example without hints."):
            t("Для следующего занятия Navi предлагает вернуться к практике.","Navi recommends this for your next session."),"body")),weeklyAction));
        var calendar=new GridPane();calendar.setHgap(5);calendar.setVgap(5);
        var beginning=now.minusDays(now.getDayOfWeek().getValue()-1).minusWeeks(4);
        for(int i=0;i<35;i++){
            var date=beginning.plusDays(i);
            var cell=label(""+date.getDayOfMonth(),"studyMark");cell.setAlignment(Pos.CENTER);
            if(dates.contains(date))cell.getStyleClass().add("activeDay");
            if(date.equals(now))cell.getStyleClass().add("currentDay");
            if(date.isAfter(now))cell.setOpacity(.35);
            var caption=date.toString()+(dates.contains(date)?t(" · занятие"," · active"):"");
            cell.setAccessibleText(caption);Tooltip.install(cell,new Tooltip(caption));
            if(i<7)calendar.add(label(date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT,locale),"dayName"),i,0);
            calendar.add(cell,i%7,1+i/7);
        }
        var medals=box("card",label(t("Достижения","Milestones"),"heading"));
        int combined=(int)count(course)+(int)work.values().stream().filter(StudyDao.Work::done).count();
        medals.getChildren().add(label(t("Пройдено  ","Completed  ")+combined+" / 80","sub"));
        int longest=0,length=0;LocalDate previous=null;
        for(var d:new TreeSet<>(dates)){length=d.minusDays(1).equals(previous)?length+1:1;longest=Math.max(longest,length);previous=d;}
        boolean project=work.entrySet().stream().anyMatch(e->e.getKey()%4==3&&e.getValue().done());
        var names=List.of(t("Первый урок","First lesson"),t("Свой код","Own code"),t("Три дня подряд","Three-day streak"),t("Самостоятельный проект","Independent project"));
        var unlocked=List.of(combined>0,written>0,longest>=3,project);
        for(int i=0;i<names.size();i++)medals.getChildren().add(label((unlocked.get(i)?"✓   ":"○   ")+names.get(i),unlocked.get(i)?"good":"muted"));
        var calendarCard=box("card",label(t("Календарь занятий","Activity calendar"),"heading"),calendar);
        v.getChildren().addAll(report,row(expand(calendarCard),expand(medals)),advanced.summary(course),details);
        return v;
    }
    private VBox profile(){
        var status=label("","good");
        status.setManaged(false);
        var revise=button(t("Сменить язык программирования","Change programming language"),"outline",this::setup);
        revise.setId("editPlan");
        var reminders=button(t("Настроить Gmail","Set up Gmail"),"outline",()->new MailSettings(app).show());
        reminders.setId("openMail");
        var course=box("profileCopy",label(plan.language(),"sub"),
            label(plan.levelName(app.english)+"   ·   "+plan.minutes()+t(" мин в день"," min a day"),"muted"));
        var bar=expand(new ProgressBar((plan.length()-plan.remaining(progress))/(double)plan.length()));
        var mail=glyph("M1 3H21V18H1ZM1 4L11 12L21 4");
        var settings=box("card",row(languageIcon(plan.course(),36),course,gap(),revise),
            row(bar,label((plan.length()-plan.remaining(progress))+" / "+plan.length()+t(" уроков"," lessons"),"muted")),
            new Separator(),row(mail,label(t("Напоминания об уроках","Lesson reminders"),"body"),gap(),reminders));
        settings.setSpacing(19);
        var backup=button(t("Создать копию","Back up"),"outline",()->{
            var picker=chooser();picker.setInitialFileName("AstraCode-"+LocalDate.now()+".db");
            var file=picker.showSaveDialog(app.window());
            if(file!=null){db.backup(file.toPath());status.setManaged(true);status.setText(t("Копия сохранена","Backup saved"));}
        });
        var restore=button(t("Восстановить","Restore"),"outline",()->{
            if((studio.unsaved()||writing.unsaved()||advanced.unsaved())&&!confirm(app,t(
                "После восстановления несохранённый код исчезнет. Продолжить?",
                "Restoring will discard unsaved code. Continue?")))return;
            if(Ui.restore(app))logout();
        });
        var data=new MenuButton(t("Данные","Data"));
        data.getStyleClass().add("dataMenu");
        for(var control:List.of(backup,restore)){
            var item=new MenuItem(control.getText());
            item.setOnAction(e->control.fire());data.getItems().add(item);
        }
        var exit=button(t("Выйти","Sign out"),"plain",()->{
            if(!(studio.unsaved()||writing.unsaved()||advanced.unsaved())||confirm(app,t("Выйти и потерять несохранённый код?","Sign out and discard unsaved code?")))logout();
        });
        var identityBox=box("identityCard");
        if(profileDraft==null)showIdentity(identityBox);else editIdentity(identityBox);
        var view=frame(row(label(t("Профиль","Profile"),"title"),gap(),data,exit),
            identityBox,label(t("Мой курс","My course"),"sub"),settings,status);
        view.setMaxWidth(920);view.setSpacing(16);
        return view;
    }

    private static final class ProfileDraft {
        String nickname;
        byte[] photo;
        ProfileDraft(StudyDao.Profile saved){nickname=saved.nickname();photo=saved.avatar();}
    }
    private ProfileDraft profileDraft;
    private void showIdentity(VBox card){
        profileDraft=null;
        var heading=label(identity.nickname(),"heading");heading.setId("profileName");
        var info=box("profileCopy",heading,label(t("Логин · ","Login · ")+name,"muted"));
        info.setMinWidth(0);
        var edit=button(t("Редактировать","Edit profile"),"outline",()->editIdentity(card));
        edit.setId("editIdentity");
        var line=row(ProfilePhoto.avatar(identity.nickname(),identity.avatar(),88),expand(info),edit);
        line.setSpacing(20);
        card.getChildren().setAll(line);
    }

    private void editIdentity(VBox card){
        if(profileDraft==null)profileDraft=new ProfileDraft(identity);
        var pending=profileDraft;
        var draft=new javafx.beans.property.SimpleObjectProperty<byte[]>(pending.photo);
        draft.addListener((o,old,value)->pending.photo=value);
        var photo=new StackPane(ProfilePhoto.avatar(identity.nickname(),draft.get(),88));
        var input=new TextField(pending.nickname);input.setId("nickname");
        input.textProperty().addListener((o,old,value)->pending.nickname=value);
        var title=label(t("Ник","Display name"),"sub");title.setLabelFor(input);
        var error=label("","error");error.managedProperty().bind(error.textProperty().isNotEmpty());
        var save=button(t("Сохранить","Save"),"primary",()->{
            StudyDao.Profile updated;
            try{updated=new StudyDao.Profile(input.getText(),draft.get());}
            catch(IllegalArgumentException invalid){
                error.setText(t("Введи ник от 1 до 32 символов.","Use 1 to 32 characters."));return;
            }
            dao.saveProfile(updated);identity=updated;
            profileButton.setGraphic(ProfilePhoto.avatar(updated.nickname(),updated.avatar(),32));
            profileButton.setTooltip(new Tooltip(updated.nickname()));
            showIdentity(card);Motion.reveal(card,true);
        });
        save.setId("saveIdentity");input.setOnAction(e->save.fire());
        var choose=button(t("Выбрать фото","Choose photo"),"outline",()->{
            var picker=new javafx.stage.FileChooser();
            picker.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("PNG / JPEG","*.png","*.jpg","*.jpeg"));
            var file=picker.showOpenDialog(app.window());if(file==null)return;
            var task=new javafx.concurrent.Task<byte[]>(){
                @Override protected byte[] call()throws Exception{return ProfilePhoto.thumbnail(file);}
            };
            error.setText("");save.setDisable(true);photo.setOpacity(.55);
            task.setOnSucceeded(e->{draft.set(task.getValue());save.setDisable(false);photo.setOpacity(1);});
            task.setOnFailed(e->{error.setText(t("Выбери фото PNG или JPEG до 15 МБ.","Choose a PNG or JPEG up to 15 MB."));save.setDisable(false);photo.setOpacity(1);});
            Thread.startVirtualThread(task);
        });
        choose.setId("chooseAvatar");choose.disableProperty().bind(save.disabledProperty());
        var remove=button(t("Убрать фото","Remove photo"),"plain",()->draft.set(null));
        remove.disableProperty().bind(draft.isNull().or(save.disabledProperty()));
        draft.addListener((o,old,value)->photo.getChildren().setAll(ProfilePhoto.avatar(identity.nickname(),value,88)));
        var fields=box("profileCopy",title,input,row(choose,remove));
        var top=row(photo,expand(fields));top.setSpacing(20);
        card.getChildren().setAll(top,error,row(gap(),
            button(t("Отмена","Cancel"),"plain",()->showIdentity(card)),save));
        input.requestFocus();input.selectAll();
    }
    private void logout()throws Exception{
        advanced.clear();writing.clear();studio.clear();
        app.window().setOnCloseRequest(null);
        app.window().getScene().setOnKeyPressed(null);
        content.getChildren().clear();header.getChildren().clear();progress.clear();reviews.clear();name=null;dao=null;
        app.logout();
    }
}
