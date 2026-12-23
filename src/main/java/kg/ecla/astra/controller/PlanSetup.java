package kg.ecla.astra.controller;

import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.util.*;
import java.util.function.BiConsumer;
import javafx.animation.*;
import javafx.util.Duration;
import kg.ecla.astra.App;
import kg.ecla.astra.model.*;
import static kg.ecla.astra.controller.Ui.*;

/** One local draft. Only the last step persists it, including after a placement check. */
final class PlanSetup extends VBox {
    private final App app;
    private final Map<Integer,Progress> history;
    private final BiConsumer<StudyPlan,Boolean> save;
    private final StudyPlan existing;
    private int minutes,mail=-1;
    private final int[] answers={-1,-1,-1};
    private final VBox copy;
    private final PauseTransition pending=new PauseTransition();
    private Timeline turn;
    private boolean moving;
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
    PlanSetup(App app,StudyPlan existing,Map<Integer,Progress> history,BiConsumer<StudyPlan,Boolean> save,Runnable cancel){
        super(18);
        this.app=app;this.history=history;this.save=save;this.existing=existing;
        if(existing!=null){course=existing.course();level=existing.level();days=existing.days();minutes=existing.minutes();if(minutes==0)page=3;}
        setId("planSetup");setMaxWidth(820);setPadding(new Insets(25,32,25,32));
        cat=new Navi(app.motion);cat.setMinSize(135,114);cat.setMaxSize(135,114);cat.setPrefSize(135,114);
        var brand=row(picture("brand-128",30),label("AstraCode","heading"),gap(),number);
        if(cancel!=null)brand.getChildren().add(button("cancelPlan",t("Отмена","Cancel"),"plain",cancel));
        copy=new VBox(6,headline,hint);copy.setMinWidth(0);
        var intro=row(cat,expand(copy));intro.setSpacing(20);
        back=button("planBack","","plain",this::previous);
        back.setGraphic(glyph("M18 10H2M9 3L2 10L9 17"));
        back.setAccessibleText(t("Назад","Back"));
        back.setTooltip(new Tooltip(back.getAccessibleText()));
        forward=button("planFinish","","primary",()->save.accept(draft(),mail==0));forward.setMinWidth(180);
        getChildren().addAll(brand,row(back,expand(progress)),intro,choices,row(gap(),forward));
        sceneProperty().addListener((o,a,b)->{if(b==null){pending.stop();if(turn!=null)turn.stop();}});
        showPage(1);
    }
    private StudyPlan draft(){
        boolean same=existing!=null&&existing.course()==course&&existing.level()==level&&existing.days()==days;
        return new StudyPlan(course,level,days,same?existing.start():LocalDate.now(),minutes);
    }
    private void previous(){
        if(moving)return;
        pending.stop();
        if(question>=0)question--;
        else if(page>0)page--;
        transition(-1);
    }
    private void advance(int delay){
        if(moving)return;
        pending.stop();
        pending.setDuration(Duration.millis(delay));
        pending.setOnFinished(e->{
            if(question>=0){
                if(++question==3){
                    score=0;
                    for(int i=0;i<3;i++)if(answers[i]==quizLesson(i).answer())score++;
                    assessed=true;level=StudyPlan.recommend(score);question=-1;
                }
            }else page++;
            transition(1);
        });
        pending.playFromStart();
    }
    private void transition(int direction){
        moving=true;
        choices.setMouseTransparent(true);
        if(!app.motion){showPage(direction);return;}
        var exit=new KeyFrame(Duration.millis(145),
            new KeyValue(choices.translateXProperty(),-direction*38,Interpolator.EASE_IN),
            new KeyValue(choices.opacityProperty(),0,Interpolator.EASE_IN),
            new KeyValue(copy.opacityProperty(),0,Interpolator.EASE_IN));
        turn=new Timeline(exit);
        turn.setOnFinished(e->showPage(direction));
        turn.play();
    }
    private void showPage(int direction){
        choices.getChildren().clear();options.clear();
        forward.setManaged(page==5);forward.setVisible(page==5);
        forward.setText(mail==0?t("Сохранить и настроить Gmail","Save and set up Gmail"):
            existing==null?t("Начать обучение","Start learning"):t("Сохранить план","Save plan"));
        back.setVisible(page>0);
        number.setText(t("Мой план","My plan")+"    "+(page+1)+" / 6");
        double goal=(page+1)/6d;
        if(fill!=null)fill.stop();
        if(app.motion){fill=new Timeline(new KeyFrame(Duration.millis(345),
            new KeyValue(progress.progressProperty(),goal,Interpolator.EASE_BOTH)));fill.play();}
        else progress.setProgress(goal);
        if(question>=0)quiz();
        else switch(page){
            case 0->languages();
            case 1->levels();
            case 2->duration();
            case 3->dailyTime();
            case 4->reminders();
            default->summary();
        }
        choices.setTranslateX(0);choices.setOpacity(1);copy.setOpacity(1);
        if(app.motion){
            Motion.page(choices,direction,true);
            Motion.page(copy,direction,true);
        }
        choices.setMouseTransparent(false);moving=false;
    }
    private Button option(int i,String title,String subtitle,Node icon){
        var b=button("planOption"+i,"","outline",()->{
            if(moving)return;
            if(page==0){
                if(course!=i){level=-1;score=0;assessed=false;}
                course=i;
            }else if(page==1)level=i;
            else if(page==2)days=StudyPlan.DURATIONS.get(i);
            else if(page==3)minutes=StudyPlan.MINUTES.get(i);
            else mail=i;
            select(i);cat.celebrate();advance(app.motion?125:1);
        });
        b.getStyleClass().add("planChoice");
        var names=new VBox(3,label(title,"sub"),label(subtitle,"muted"));
        var check=label("✓","planTick");check.setVisible(false);
        names.setMinWidth(0);
        var line=row(icon,expand(names),check);line.setSpacing(18);
        line.prefWidthProperty().bind(b.widthProperty().subtract(44));
        int height=page==0?74:54;
        line.setMinHeight(height);line.setPrefHeight(height);line.setMaxHeight(height);
        b.setMinHeight(height+28);b.setPrefHeight(height+28);b.setMaxHeight(height+28);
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

    }
    private void languages(){
        headline.setText(t("Какой язык хочешь изучать?","Which language would you like to learn?"));
        hint.setText(t("Сменить язык программирования можно в профиле. Прогресс сохранится.",
            "You can switch programming languages in your profile without losing progress."));
        String[] hints=app.english?new String[]{
            "Java powers banking services and Android apps.",
            "Python helps you analyze data and automate tasks.",
            "JavaScript makes websites respond to clicks and typing.",
            "C++ powers game engines and fast graphics software.",
            "C# is used for Windows apps and Unity games."}:
            new String[]{
            "На Java создают банковские сервисы и приложения для Android.",
            "На Python анализируют данные и автоматизируют задачи.",
            "JavaScript помогает сайтам реагировать на клики и ввод текста.",
            "На C++ пишут игровые движки и графические редакторы.",
            "На C# создают приложения для Windows и игры на Unity."};
        var grid=new GridPane();grid.setHgap(12);grid.setVgap(10);
        for(int col=0;col<2;col++){var size=new ColumnConstraints();size.setPercentWidth(50);grid.getColumnConstraints().add(size);}
        for(int i=0;i<5;i++){
            var b=option(i,Lesson.LANGUAGES.get(i),hints[i],languageIcon(i,35));
            grid.add(b,i%2,i/2,i==4?2:1,1);
        }
        choices.getChildren().add(grid);select(course);
    }
    private void levels(){
        headline.setText(t("Насколько хорошо ты знаешь ","How well do you know ")+Lesson.LANGUAGES.get(course)+"?");
        hint.setText(assessed?t("Результат: ","Score: ")+score+"/3. "+t("Рекомендую уровень «","Suggested level: “")+new StudyPlan(course,StudyPlan.recommend(score),7,LocalDate.now()).levelName(app.english)+t("». Выбор можно изменить.","”. You can change it."):
            t("Выбери уровень или пройди три задания. Пропущенные уроки останутся открыты.",
              "Pick a level or try three questions. Earlier lessons stay open."));
        String[] descriptions=app.english?new String[]{"I’m new. Start with printing and variables.","I know conditions. Start with loops and lists.","I know functions and collections. Start with language-specific tools."}:
            new String[]{"Начинаю с нуля. Хочу понять вывод и переменные.","Знаю условия. Начну с циклов и списков.","Знаю функции и коллекции. Перейду к особенностям языка."};
        for(int i=0;i<3;i++)choices.getChildren().add(option(i,new StudyPlan(course,i,7,LocalDate.now()).levelName(app.english),descriptions[i],bars(i)));
        select(level);
        choices.getChildren().add(button("planQuiz",t("Подобрать уровень с Navi","Check my level with Navi"),"plain",()->{
            if(moving)return;pending.stop();assessed=false;score=0;Arrays.fill(answers,-1);question=0;transition(1);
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
    private Lesson quizLesson(int n){return new Lesson(Lesson.key(course,new int[]{1,5,8}[n]),app.english);}
    private void quiz(){
        answered=false;
        headline.setText(t("Что выведет код?","What will this print?"));
        hint.setText(t("Задание ","Question ")+(question+1)+t(" из 3. Баллы за уроки не изменятся."," of 3. This won’t affect lesson scores."));
        var l=quizLesson(question);
        var code=label(l.code(true,l.parameter()),"normal");code.getStyleClass().add("planCode");
        var result=label("","muted");result.setMinHeight(42);
        var row=row();
        var selection=new javafx.beans.property.SimpleIntegerProperty(-1);
        var check=button("checkPlacement",t("Проверить","Check"),"primary",()->{
            if(answered||moving||selection.get()<0)return;
            answered=true;
            int answer=selection.get();
            boolean ok=answer==l.answer();
            answers[question]=answer;
            for(var item:row.getChildren()){
                if(item.getStyleClass().contains("selected")){
                    item.getStyleClass().remove("selected");
                    item.getStyleClass().add(ok?"planRight":"planWrong");
                }else item.setDisable(true);
            }
            cat.react(ok);
            result.setText((ok?t("Верно! ","Correct! "):t("Ответ — ","Answer — ")+l.answer()+". ")+l.feedback(answer));
            advance(ok?1900:4200);
            Motion.reveal(result,app.motion);
        });
        check.disableProperty().bind(selection.lessThan(0));
        for(int i=0;i<3;i++){
            int answer=l.choices().get(i);
            var b=button("planAnswer"+i,""+answer,"outline",()->{});
            b.setOnAction(e->{
                if(answered||moving)return;
                row.getChildren().forEach(item->item.getStyleClass().remove("selected"));
                b.getStyleClass().add("selected");
                selection.set(answer);
            });
            if(answers[question]==answer){b.getStyleClass().add("selected");selection.set(answer);}
            row.getChildren().add(expand(b));
        }
        choices.getChildren().addAll(expand(code),row,expand(check),result);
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
    private void dailyTime(){
        headline.setText(t("Сколько минут в день?","How much time can you spend each day?"));
        hint.setText(t("Выбирай удобный ритм. Даже короткое занятие помогает закрепить навык.",
            "Pick a pace that fits your day. Even a short session helps."));
        String[] tips=app.english?new String[]{"Review one idea","Study an example and practise","Write code and review mistakes"}:
            new String[]{"Повторить одну тему","Разобрать пример и потренироваться","Написать код и разобрать ошибки"};
        for(int i=0;i<3;i++)choices.getChildren().add(option(i,StudyPlan.MINUTES.get(i)+t(" минут"," minutes"),tips[i],bars(i)));
        select(StudyPlan.MINUTES.indexOf(minutes));
    }
    private void reminders(){
        headline.setText(t("Напоминать об уроках по почте?","Would you like email reminders?"));
        hint.setText(t("Время и адрес можно настроить после сохранения плана или позже в профиле.",
            "Set the time and address after saving your plan or later in Profile."));
        choices.getChildren().addAll(
            option(0,t("Настроить Gmail","Set up Gmail"),t("Письмо от Navi в дни без пройденного урока.","A note from Navi on days without a completed lesson."),glyph("M1 3H21V18H1ZM1 4L11 12L21 4")),
            option(1,t("Позже","Later"),t("Оставить настройки почты без изменений.","Leave email settings unchanged."),glyph("M11 1A10 10 0 1 1 10.99 1M11 5V11L15 14")));
        select(mail);
    }
    private void summary(){
        var plan=draft();
        headline.setText(t("Твой план готов!","Your plan is ready!"));
        hint.setText(plan.language()+"    ·    "+plan.levelName(app.english)+"    ·    "+days+t(" дней"," days")+"    ·    "+minutes+t(" мин в день"," min/day"));
        var first=new Lesson(plan.next(history),app.english);
        var card=box("card",row(languageIcon(course,38),label(plan.language(),"heading")),
            label(plan.remaining(history)==0?t("Можно перейти к финальному испытанию.","Ready for the final challenge."):
                t("Начнём с урока «","First lesson: “")+first.title()+t("».","”."),"sub"),
            label(t("Стартовая глава: ","Starting chapter: ")+CoursePath.stage(course,plan.chapter(),app.english),"body"),
            label(t("Осталось пройти: ","Lessons left: ")+plan.remaining(history)+t("   ·   цель на сегодня: ","   ·   today’s goal: ")+plan.target(history,LocalDate.now()),"muted"));
        choices.getChildren().add(card);cat.react(true);
    }
}
