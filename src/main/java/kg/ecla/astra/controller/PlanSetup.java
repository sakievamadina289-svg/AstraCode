package kg.ecla.astra.controller;

import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Consumer;
import kg.ecla.astra.App;
import kg.ecla.astra.model.*;
import static kg.ecla.astra.controller.Ui.*;

/** One local draft. Only the last step persists it, including after a placement check. */
final class PlanSetup extends VBox {
    private final App app;
    private final Map<Integer,Progress> history;
    private final Consumer<StudyPlan> save;
    private final Runnable cancel;
    private final Navi cat;
    private final ProgressBar progress=new ProgressBar(0);
    private final Label number=label("","tag"),headline=label("","title"),hint=label("","muted");
    private final Button back,forward;
    private final VBox choices=new VBox(11);
    private final List<Button> options=new ArrayList<>();
    private int page,course=-1,level=-1,days,question=-1,score;
    private boolean answered,assessed;
    private javafx.animation.Timeline fill;
    private String t(String ru,String en){return app.text(ru,en);}
    private Button button(String id,String text,String style,Runnable click){
        var b=new Button(text);b.setId(id);b.getStyleClass().add(style);
        b.setOnAction(e->click.run());return b;
    }
    PlanSetup(App app,StudyPlan existing,Map<Integer,Progress> history,Consumer<StudyPlan> save,Runnable cancel){
        super(18);
        this.app=app;this.history=history;this.save=save;this.cancel=cancel;
        if(existing!=null){course=existing.course();level=existing.level();days=existing.days();}
        setId("planSetup");setMaxWidth(820);setPadding(new Insets(25,32,25,32));
        cat=new Navi(app.mark(),app.motion);cat.setMinSize(135,114);cat.setMaxSize(135,114);cat.setPrefSize(135,114);
        var brand=row(picture("concept-"+app.mark(),30),label("AstraCode","heading"),gap(),number);
        if(cancel!=null)brand.getChildren().add(button("cancelPlan",t("Отмена","Cancel"),"plain",cancel));
        var copy=new VBox(6,headline,hint);copy.setMinWidth(0);
        var intro=row(cat,expand(copy));intro.setSpacing(20);
        back=button("planBack",t("‹  Назад","‹  Back"),"outline",this::previous);
        forward=button("planNext","","primary",this::next);forward.setMinWidth(180);
        getChildren().addAll(brand,expand(progress),intro,choices,row(back,gap(),forward));
        showPage(1);
    }
    private StudyPlan draft(){return new StudyPlan(course,level,days,LocalDate.now());}
    private void previous(){
        if(question>=0){question=-1;score=0;}
        else if(page>0)page--;
        showPage(-1);
    }
    private void next(){
        if(question>=0){
            if(!answered)return;
            if(++question==3){assessed=true;level=StudyPlan.recommend(score);question=-1;}
            showPage(1);return;
        }
        if(page==3){save.accept(draft());return;}
        page++;showPage(1);
    }
    private void showPage(int direction){
        choices.getChildren().clear();options.clear();
        forward.setDisable(false);forward.setText(page==3?t("Начать обучение","Start learning"):t("Продолжить","Continue"));
        back.setVisible(page>0);
        number.setText(t("Мой план","My plan")+"    "+(page+1)+" / 4");
        double goal=(page+1)/4d;
        if(fill!=null)fill.stop();
        if(app.motion){fill=new javafx.animation.Timeline(new javafx.animation.KeyFrame(javafx.util.Duration.millis(340),
            new javafx.animation.KeyValue(progress.progressProperty(),goal,javafx.animation.Interpolator.EASE_BOTH)));fill.play();}
        else progress.setProgress(goal);
        if(question>=0)quiz();
        else switch(page){
            case 0->languages();
            case 1->levels();
            case 2->duration();
            default->summary();
        }
        Motion.page(choices,direction,app.motion);
    }
    private Button option(int i,String title,String subtitle,Node icon){
        var b=button("planOption"+i,"","outline",()->{
            if(page==0){
                if(course!=i){level=-1;score=0;assessed=false;}
                course=i;
            }else if(page==1)level=i;
            else days=StudyPlan.DURATIONS.get(i);
            select(i);cat.celebrate();
        });
        b.getStyleClass().add("planChoice");
        var names=new VBox(3,label(title,"sub"),label(subtitle,"muted"));
        var check=label("✓","planTick");check.setVisible(false);
        var line=row(icon,expand(names),check);line.setSpacing(18);
        line.prefWidthProperty().bind(b.widthProperty().subtract(44));
        line.setMinHeight(54);line.setPrefHeight(54);line.setMaxHeight(54);
        b.setMinHeight(82);b.setPrefHeight(82);b.setMaxHeight(82);
        b.setGraphic(line);b.setMaxWidth(Double.MAX_VALUE);
        b.setMinWidth(0);b.setAccessibleText(title+" "+subtitle);
        options.add(b);return b;
    }
    private void select(int index){
        for(int i=0;i<options.size();i++){
            var b=options.get(i);
            b.getStyleClass().remove("picked");
            if(i==index)b.getStyleClass().add("picked");
            ((HBox)b.getGraphic()).getChildren().getLast().setVisible(i==index);
        }
        forward.setDisable(index<0);
    }
    private void languages(){
        headline.setText(t("Какой язык хочешь изучать?","Which language would you like to learn?"));
        hint.setText(t("Я Navi. Помогу составить план. Другие курсы тоже будут доступны.",
            "I’m Navi. Let’s build your plan. You can still explore other courses."));
        String[] hints=app.english?new String[]{"Apps and services","First steps and data","Interactive websites","Games and systems","Apps and Unity"}:
            new String[]{"Приложения и сервисы","Первые шаги и данные","Интерактивные сайты","Игры и системы","Приложения и Unity"};
        var grid=new GridPane();grid.setHgap(12);grid.setVgap(10);
        for(int col=0;col<2;col++){var size=new ColumnConstraints();size.setPercentWidth(50);grid.getColumnConstraints().add(size);}
        for(int i=0;i<5;i++){
            var b=option(i,Lesson.LANGUAGES.get(i),hints[i],languageIcon(i,35));
            grid.add(b,i%2,i/2,i==4?2:1,1);
        }
        choices.getChildren().add(grid);select(course);
    }
    private void levels(){
        headline.setText(t("Как ты знаешь ","How well do you know ")+Lesson.LANGUAGES.get(course)+"?");
        hint.setText(assessed?t("Результат: ","Score: ")+score+"/3. "+t("Рекомендую уровень «","Suggested level: “")+new StudyPlan(course,StudyPlan.recommend(score),7,LocalDate.now()).levelName(app.english)+t("». Выбор можно изменить.","”. You can change it."):
            t("Выбери уровень или пройди три задания. Пропущенные уроки останутся открыты.",
              "Pick a level or try three questions. Earlier lessons stay open."));
        String[] descriptions=app.english?new String[]{"I’m new. Start with printing and variables.","I know conditions. Start with loops and lists.","I know functions and collections. Start with language-specific tools."}:
            new String[]{"Начинаю с нуля. Хочу понять вывод и переменные.","Знаю условия. Начну с циклов и списков.","Знаю функции и коллекции. Перейду к особенностям языка."};
        for(int i=0;i<3;i++)choices.getChildren().add(option(i,new StudyPlan(course,i,7,LocalDate.now()).levelName(app.english),descriptions[i],bars(i)));
        select(level);
        choices.getChildren().add(button("planQuiz",t("Подобрать уровень с Navi","Check my level with Navi"),"plain",()->{
            assessed=false;score=0;question=0;showPage(1);
        }));
    }
    private Node bars(int n){
        var bars=new HBox(3);bars.setAlignment(Pos.BOTTOM_LEFT);
        for(int i=0;i<3;i++){
            var bar=new Region();bar.setPrefSize(7,10+i*7);bar.setMaxHeight(10+i*7);
            bar.getStyleClass().add(i<=n?"planBar":"planEmpty");bars.getChildren().add(bar);
        }
        return bars;
    }
    private void quiz(){
        answered=false;forward.setDisable(true);
        headline.setText(t("Что выведет код?","What will this print?"));
        hint.setText(t("Задание ","Question ")+(question+1)+t(" из 3. Баллы за уроки не изменятся."," of 3. This won’t affect lesson scores."));
        var l=new Lesson(Lesson.key(course,new int[]{1,5,8}[question]),app.english);
        var code=label(l.code(true,l.parameter()),"normal");code.getStyleClass().add("planCode");
        var result=label("","muted");result.setMinHeight(42);
        var row=row();
        for(int i=0;i<3;i++){
            int answer=l.choices().get(i);
            var b=button("planAnswer"+i,""+answer,"outline",()->{});
            b.setOnAction(e->{
                if(answered)return;
                answered=true;
                row.getChildren().forEach(item->item.setDisable(item!=b));
                boolean ok=answer==l.answer();
                if(ok)score++;
                cat.react(ok);
                b.getStyleClass().add(ok?"planRight":"planWrong");
                result.setText((ok?t("Верно! ","Correct! "):t("Ответ: ","Answer: ")+l.answer()+". ")+l.feedback(answer));
                forward.setDisable(false);
                Motion.reveal(result,app.motion);
            });
            row.getChildren().add(expand(b));
        }
        choices.getChildren().addAll(expand(code),row,result);
    }
    private void duration(){
        headline.setText(t("За сколько дней пройдём курс?","How long should your plan run?"));
        hint.setText(t("Считаю оставшиеся уроки. Темп можно изменить в профиле.",
            "I’ll count the remaining lessons. You can adjust the pace in Profile."));
        for(int i=0;i<3;i++){
            int n=StudyPlan.DURATIONS.get(i);
            var plan=new StudyPlan(course,level,n,LocalDate.now());
            int left=plan.remaining(history);
            String pace=left==0?t("Уроки уже пройдены. Можно повторять.","All lessons done. Ready for review."):
                t("Осталось уроков: ","Lessons remaining: ")+left+t("   ·   в среднем за неделю: ","   ·   weekly average: ")+Math.ceilDiv(7*left,n);
            choices.getChildren().add(option(i,n+t(" дней"," days"),pace,bars(2-i)));
        }
        select(StudyPlan.DURATIONS.indexOf(days));
    }
    private void summary(){
        var plan=draft();
        headline.setText(t("Твой план готов!","Your plan is ready!"));
        hint.setText(plan.language()+"    ·    "+plan.levelName(app.english)+"    ·    "+days+t(" дней"," days"));
        var first=new Lesson(plan.next(history),app.english);
        var card=box("card",row(languageIcon(course,38),label(plan.language(),"heading"),gap(),
            label(t("До ","Through ")+plan.deadline().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),"sub")),
            label(plan.remaining(history)==0?t("Можно перейти к финальному испытанию.","Ready for the final challenge."):
                t("Начнём с урока «","First lesson: “")+first.title()+t("».","”."),"sub"),
            label(t("Стартовая глава: ","Starting chapter: ")+CoursePath.stage(course,plan.chapter(),app.english),"body"),
            label(t("Осталось пройти: ","Lessons left: ")+plan.remaining(history)+t("   ·   цель на сегодня: ","   ·   today’s goal: ")+plan.target(history,LocalDate.now()),"muted"));
        choices.getChildren().add(card);cat.react(true);
    }
}
