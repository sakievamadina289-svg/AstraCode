package kg.ecla.astra;

import javafx.application.Platform;
import org.fxmisc.richtext.CodeArea;
import javafx.stage.Stage;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.input.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.util.concurrent.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import static org.junit.jupiter.api.Assertions.*;

/** Run explicitly with -Dtest=ScreenCheck on a graphical Windows desktop. */
class ScreenCheck {
    Stage stage;
    MotionPreview preview;
    App app;
    @TempDir Path dir;
    private void fx(Runnable action)throws Exception{
        var future=new FutureTask<Void>(action,null);
        Platform.runLater(future);future.get(15,TimeUnit.SECONDS);
    }
    private Parent root(){return stage.getScene().getRoot();}
    private void pressId(String id){((Button)root().lookup("#"+id)).fire();}
    private void click(String s){
        root().lookupAll(".button").stream().filter(n->n instanceof Button b&&s.equals(b.getText()))
            .map(n->(Button)n).findFirst().orElseThrow(()->new AssertionError("Missing: "+s)).fire();
    }
    private void shot(String title){
        try{
            root().applyCss();root().layout();
            var image=root().snapshot(null,null);
            int w=(int)image.getWidth(),h=(int)image.getHeight();
            var out=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
            for(int x=0;x<w;x++)for(int y=0;y<h;y++)out.setRGB(x,y,image.getPixelReader().getArgb(x,y));
            ImageIO.write(out,"png",Path.of("target",title+".png").toFile());
        }catch(Exception e){throw new AssertionError(e);}
    }
    private void fillDialog(String title,String body){
        var pane=(DialogPane)javafx.stage.Window.getWindows().stream()
                .filter(w->w.isShowing()&&w.getScene().getRoot() instanceof DialogPane)
                .findFirst().orElseThrow().getScene().getRoot();
        ((TextField)pane.lookup(".text-field")).setText(title);
        ((TextArea)pane.lookup(".text-area")).setText(body);
        pane.getButtonTypes().stream().filter(t->t.getButtonData()==ButtonBar.ButtonData.OK_DONE)
            .findFirst().ifPresent(t->((Button)pane.lookupButton(t)).fire());
    }
    private void approveTestDialog(){
        var pane=(DialogPane)javafx.stage.Window.getWindows().stream()
            .filter(w->w.isShowing()&&w.getScene().getRoot() instanceof DialogPane)
            .findFirst().orElseThrow().getScene().getRoot();
        ((Button)pane.lookupButton(ButtonType.OK)).fire();
    }
    private void awaitCode()throws Exception{
        for(int i=0;i<200;i++){
            var ready=new java.util.concurrent.atomic.AtomicBoolean();
            fx(()->ready.set(!root().lookup("#runCode").isDisabled()));
            if(ready.get())return;
            Thread.sleep(100);
        }
        fail("Runner did not finish");
    }
    private void press(CodeArea area,KeyCode key,boolean control){
        area.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED,"","",key,false,control,false,false));
    }
    private void awaitNode(String selector)throws Exception{
        for(int i=0;i<(selector.equals("#why")?500:100);i++){
            var found=new java.util.concurrent.atomic.AtomicBoolean();
            fx(()->found.set(root().lookup(selector)!=null));
            if(found.get())return;
            Thread.sleep(50);
        }
        fail("Missing automatic transition to "+selector);
    }
    private void awaitMarker()throws Exception{
        for(int i=0;i<60;i++){
            Thread.sleep(25);
            var ready=new java.util.concurrent.atomic.AtomicBoolean();
            fx(()->{
                var mark=root().lookup(".tabMarker");
                var selected=root().lookup("#destinations .selected");
                ready.set(mark.getLayoutX()==selected.getLayoutX() &&
                    mark.getLayoutBounds().getWidth()==selected.getLayoutBounds().getWidth() &&
                    ((javafx.scene.layout.VBox)root().lookup("#content")).getChildren().size()==1);
            });
            if(ready.get())return;
        }
        fail("Page and selection did not settle");
    }
    private void closeLessonCoach(){
        var player=javafx.stage.Window.getWindows().stream()
            .filter(w->w instanceof Stage s&&s.getOwner()==stage&&s.isShowing()).findFirst().orElseThrow();
        assertNotNull(player.getScene().lookup("#naviMemory"));
        var parent=player.getScene().getRoot();
        ((Button)parent.lookupAll(".button").stream().filter(n->n instanceof Button b&&
            (b.getText().equals("Дай подсказку")||b.getText().equals("Give me a hint"))).findFirst().orElseThrow()).fire();
        var check=(Button)parent.lookup("#checkReasoning");
        assertTrue(check.isDisabled());
        for(String answer:java.util.List.of("12","15")){
            ((RadioButton)parent.lookupAll(".radio-button").stream()
                .filter(n->((RadioButton)n).getText().equals(answer)).findFirst().orElseThrow()).fire();
            check.fire();
        }
        assertNull(parent.lookup("#checkReasoning"));
        ((Stage)player).close();
    }
    private void clickEye(){
        var field=root().lookup("#revealed");
        boolean before=field.isVisible();
        ((Button)root().lookup("#eye")).fire();
        assertNotEquals(before,field.isVisible());
    }
    @Test void screens()throws Exception{
        Platform.startup(()->Platform.setImplicitExit(false));
        try{
            fx(()->{app=new App(dir);stage=new Stage();app.start(stage);});
            fx(()->{
                shot("register");
                assertNull(root().lookup("#motion"));
                pressId("themeToggle");
                ((TextField)root().lookup("#username")).setText("Madina");
                for(String key:new String[]{"#password","#confirm"})((TextField)root().lookup(key)).setText("example-only");
                clickEye();
                clickEye();
                ((Button)root().lookup("#submit")).fire();
            });
            for(int i=0;i<120;i++){
                Thread.sleep(120);
                var ready=new java.util.concurrent.atomic.AtomicBoolean();
                fx(()->ready.set(root().lookup("#header")!=null));
                if(ready.get())break;
            }
            Thread.sleep(550);
            fx(()->{
                assertNotNull(root().lookup("#planSetup"));
                assertTrue(root().lookup("#planOption0").getLayoutBounds().getHeight()<=105);
                assertNull(root().lookup("#planNext"));
                shot("plan-language");pressId("planOption0");
            });
            Thread.sleep(830);
            fx(()->{shot("plan-level");pressId("planBack");});
            Thread.sleep(710);
            fx(()->{
                assertTrue(root().lookup("#planOption0").getStyleClass().contains("picked"));
                pressId("planOption0");
            });
            Thread.sleep(800);
            fx(()->pressId("planQuiz"));
            Thread.sleep(710);
            fx(()->shot("plan-quiz"));
            for(int answer:new int[]{1,2,0}){
                fx(()->{
                    pressId("planAnswer"+answer);
                    assertNull(root().lookup(".planRight"));
                    assertNull(root().lookup(".planWrong"));
                    pressId("checkPlacement");
                });
                Thread.sleep(2700);
            }
            fx(()->{
                assertTrue(root().lookup("#planOption2").getStyleClass().contains("picked"));
                pressId("planOption0");
            });
            Thread.sleep(830);
            fx(()->{shot("plan-time");pressId("planOption1");});
            Thread.sleep(830);
            fx(()->{
                shot("plan-minutes");
                if(Boolean.getBoolean("demo.routine")){
                    preview=new MotionPreview(root().lookup("#planSetup"),.76);
                    preview.start();
                }
            });
            Thread.sleep(390);
            fx(()->pressId("planOption2"));
            Thread.sleep(830);
            Thread.sleep(320);
            fx(()->pressId("planBack"));
            Thread.sleep(800);
            fx(()->{
                assertTrue(root().lookup("#planOption2").getStyleClass().contains("picked"));
                pressId("planOption1");
            });
            Thread.sleep(830);
            fx(()->{
                if(preview!=null){preview.save("routine.gif");preview=null;}
                shot("plan-summary");
                pressId("planFinish");
                assertNotNull(root().lookup("#module"));
                pressId("openProfile");pressId("openMail");
                var owner=stage;
                stage=(Stage)javafx.stage.Window.getWindows().stream()
                    .filter(w->w instanceof Stage s&&s.getOwner()==owner&&s.isShowing()).findFirst().orElseThrow();
                shot("mail-settings");
                assertNotNull(root().lookup("#reminderEmail"));
                assertInstanceOf(PasswordField.class,root().lookup("#reminderPassword"));
                pressId("closeMail");stage=owner;click("Уроки");
                assertNotNull(root().lookup("#module"));
                assertNull(root().lookup("#planSetup"));
                pressId("openProfile");pressId("editPlan");pressId("planOption1");pressId("cancelPlan");
                click("Главная");
                assertNull(root().lookup(".course"));
                assertNull(((Button)root().lookup("#dailyGoal")).getTooltip());
                assertTrue(root().lookupAll(".tag").stream().anyMatch(n->n instanceof Label l&&l.getText().startsWith("JAVA")));
            });
            Thread.sleep(600);
            fx(()->{
                root().applyCss();root().layout();
                preview=new MotionPreview(root().lookup("#destinations"));
                if(Boolean.getBoolean("demo.tabs"))preview.start();
                click("Заметки");
            });
            awaitMarker();
            fx(()->{
                var marker=root().lookup(".tabMarker");
                assertEquals(root().lookup("#destinations .selected").getLayoutX(),marker.getLayoutX(),.1);
                click("Уроки");
            });
            Thread.sleep(125);
            fx(()->{
                double x=root().lookup(".tabMarker").getLayoutX();
                click("Статистика");
                assertEquals(x,root().lookup(".tabMarker").getLayoutX(),.1);
            });
            Thread.sleep(590);
            fx(()->click("Главная"));
            awaitMarker();
            fx(()->{
                var marker=root().lookup(".tabMarker");
                var home=root().lookup("#destinations .selected");
                assertEquals(home.getLayoutX(),marker.getLayoutX(),.1);
                assertEquals(home.getLayoutBounds().getWidth(),marker.getLayoutBounds().getWidth(),.1);
                if(Boolean.getBoolean("demo.tabs"))preview.save("tabs.gif");
                preview=null;
            });
            fx(()->{
                assertEquals(7,root().lookupAll(".studyMark").size());
                assertEquals("0 дней",((Label)root().lookup("#streakCount")).getText());
                assertEquals("Первый вывод",((Label)root().lookup("#recommendedLesson")).getText());
                shot("home");click("Попробовать");
                assertNotNull(root().lookup("#dayAnswer"));pressId("themeToggle");
            });
            Thread.sleep(400);
            fx(()->{shot("dark-home");pressId("themeToggle");pressId("naviToday");});
            Thread.sleep(410);
            fx(()->{shot("intro");
                assertNotNull(root().lookup("#stepExplanation"));
                click("Измени");
                var panels=((Parent)root().lookup("#lessonBody")).getChildrenUnmodifiable();
                assertEquals(2,panels.size());
                for(var panel:panels)assertTrue(panel.getTranslateX()>0);
            });
            Thread.sleep(550);
            fx(()->{
                for(var panel:((Parent)root().lookup("#lessonBody")).getChildrenUnmodifiable()){
                    assertEquals(0.0,panel.getTranslateX(),0.01);
                    assertEquals(1.0,panel.getOpacity(),0.01);
                }
                var guess=(TextField)root().lookup("#predictOutput");
                guess.setText("Hi");click("Проверить");
                assertNotNull(root().lookup(".positive"));
                assertNotNull(root().lookup(".naviYes"));
                assertNull(root().lookup("#lessonReward"));
                if(Boolean.getBoolean("demo.motion")){
                    preview=new MotionPreview(root().lookup("#lessonBody .card"));
                    preview.start();
                }
            });
            Thread.sleep(760);
            fx(()->{
                if(preview!=null)preview.save();
                shot("check-success");
                click("Разбери");
                ((Button)root().lookup("#lessonCoach")).fire();
                var owner=stage;
                stage=(Stage)javafx.stage.Window.getWindows().stream().filter(w->w instanceof Stage s&&s.getOwner()==owner).findFirst().orElseThrow();
            });
            Thread.sleep(460);
            fx(()->{
                shot("coach");
                click("Дай подсказку");
                assertTrue(((Button)root().lookup("#checkReasoning")).isDisabled());
                assertEquals(2,root().lookupAll(".radio-button").size());
                ((Button)root().lookup("#coachTab1")).fire();
                click("Открыть разбор");
                ((Button)root().lookup("#coachNext")).fire();
            });
            Thread.sleep(350);
            fx(()->{
                var owner=stage.getOwner();
                shot("steps");
                ((Button)root().lookup("#coachTab2")).fire();
                assertNotNull(root().lookup("#naviQuestion"));
                stage.close();stage=(Stage)owner;stage.requestFocus();
                click("Предскажи");});
            fx(()->{
                ((TextField)root().lookup("#part0")).setText("\"Navi\"");
                ((TextField)root().lookup("#part1")).setText("Navi");
                ((Button)root().lookup("#checkLab")).fire();
                assertNotNull(root().lookup(".good"));
                ((Button)root().lookup("#unit5")).fire();click("Предскажи");
            });
            fx(()->{
                assertNull(root().lookup("#openTrace"));
                int i=0;
                for(var value:new String[]{"*","-","change","19"})
                    ((TextField)root().lookup("#part"+i++)).setText(value);
                ((Button)root().lookup("#checkLab")).fire();
                assertFalse(((Label)root().lookup("#labFeedback")).getText().isBlank());
                assertNotNull(root().lookup(".naviThink"));
                assertNull(root().lookup("#lessonReward"));
                ((TextField)root().lookup("#part3")).setText("18");
                ((Button)root().lookup("#checkLab")).fire();
                assertNull(root().lookup("#lessonReward"));
                assertTrue(((Button)root().lookup("#extraCheck")).isDisabled());
                ((TextField)root().lookup("#extraAnswer")).setText("5");
                pressId("extraCheck");
                assertNotNull(root().lookup("#lessonReward"));
                if(Boolean.getBoolean("demo.reward")){
                    preview=new MotionPreview(root().lookup("#lessonReward"));
                    preview.start();
                }
            });
            Thread.sleep(830);
            fx(()->{shot("reward");assertEquals("+10 XP",((Label)root().lookup(".winPoints")).getText());});
            awaitNode("#trailViewport");
            Thread.sleep(650);
            fx(()->{
                assertNull(root().lookup("#lessonReward"));
                if(preview!=null){preview.save("reward.gif");preview=null;}
                assertEquals("pathUnit1",root().lookup(".trailUnit.now").getId());
                assertNull(root().lookup("#landingPrompt"));
                assertNotNull(root().lookup("#trailNavi"));
                pressId("pathUnit1");
            });
            Thread.sleep(410);
            fx(()->{
                shot("lesson");
                pressId("guideNext");
                assertNotNull(root().lookup("#sourceRow1.guideLine"));
                assertTrue(((Label)root().lookup("#stepExplanation")).getText().contains("+="));
                click("Заметки");click("Уроки");
                assertNotNull(root().lookup("#sourceRow1.guideLine"));
                pressId("guideBack");
                ((Button)root().lookup("#openTrace")).fire();
                var owner=stage;
                stage=(Stage)javafx.stage.Window.getWindows().stream()
                    .filter(w->w instanceof Stage s&&s.getOwner()==owner&&s.isShowing()).findFirst().orElseThrow();
                assertEquals("3",((Label)root().lookup(".walkValue")).getText());
                if(Boolean.getBoolean("demo.trace")){
                    preview=new MotionPreview(root(),.70);
                    preview.start();
                }
            });
            Thread.sleep(800);
            fx(()->((Button)root().lookup("#traceNext")).fire());
            Thread.sleep(650);
            fx(()->{
                shot("walkthrough");
                assertEquals("3  →  5",((Label)root().lookup(".walkValue")).getText());
            });
            if(Boolean.getBoolean("demo.trace")){
                Thread.sleep(1050);
                fx(()->((Button)root().lookup("#traceNext")).fire());
                Thread.sleep(800);
                fx(()->{
                    preview.save("walkthrough.gif");preview=null;
                    ((Button)root().lookup("#traceBack")).fire();
                });
            }
            fx(()->{
                ((Button)root().lookup("#traceBack")).fire();
                assertEquals("3",((Label)root().lookup(".walkValue")).getText());
                ((ComboBox<?>)root().lookup("#traceSpeed")).getSelectionModel().select(2);
                ((Button)root().lookup("#tracePlay")).fire();
                assertEquals("Пауза",((Button)root().lookup("#tracePlay")).getText());
            });
            for(int i=0;i<80;i++){
                Thread.sleep(100);
                var ready=new java.util.concurrent.atomic.AtomicBoolean();
                fx(()->ready.set(root().lookup("#traceNext").isDisabled()));
                if(ready.get())break;
            }
            fx(()->{
                assertEquals("5",((Label)root().lookup("#traceOutput")).getText());
                ((Button)root().lookup("#traceReset")).fire();
                assertEquals("Пока пусто",((Label)root().lookup("#traceOutput")).getText());
                var owner=stage.getOwner();stage.close();stage=(Stage)owner;stage.requestFocus();
                pressId("themeToggle");click("Измени");
            });
            Thread.sleep(410);
            fx(()->{
                assertNull(root().lookup("#experimentResult"));
                assertFalse(root().lookup("#checkExperiment").isVisible());
                for(int i=0;i<5;i++)pressId("increase");
                assertEquals("7",((Label)root().lookup("#experimentValue")).getText());
                assertNull(root().lookup("#experimentResult"));
                assertNull(root().lookup("#experimentOutput"));
            });
            Thread.sleep(320);
            fx(()->{
                shot("experiment");
                ((TextField)root().lookup("#value0")).setText("3");
                ((TextField)root().lookup("#value1")).setText("10");
                ((TextField)root().lookup("#why")).setText("Добавляем бонус к старому значению.");
                pressId("compare");pressId("compare");
                assertNotNull(root().lookup("#experimentResult.positive"));
                assertTrue(((Label)root().lookup("#experimentOutput")).getText().contains("10"));
                pressId("decrease");
                assertNull(root().lookup("#experimentResult"));
                assertNull(root().lookup("#experimentOutput"));
                click("Предскажи");
            });
            fx(()->{
                click("6");click("Проверить");
                assertTrue(((Label)root().lookup("#feedback")).getText().contains("начальный"));
                click("Разобрать с Navi");
                closeLessonCoach();
            });
            Thread.sleep(410);
            fx(()->{
                assertNotNull(root().lookup(".naviThink"));
                shot("feedback");
                click("8");click("Проверить");assertNull(root().lookup("#feedback"));
                assertNull(root().lookup("#lessonReward"));
                click("Главная");
                assertEquals("1 день",((Label)root().lookup("#streakCount")).getText());
                assertEquals("Закрепить тему",((Button)root().lookup("#naviToday")).getText());
                pressId("naviToday");
                assertNotNull(root().lookup("#extraAnswer"));
            });
            Thread.sleep(410);
            fx(()->{
                shot("adaptive");
                click("С чего начать?");
                assertTrue(((Label)root().lookup("#extraFeedback")).getText().contains("+="));
                click("К теории");assertNotNull(root().lookup("#stepExplanation"));
                click("Вернуться к закреплению");
                ((TextField)root().lookup("#extraAnswer")).setText("11");
                pressId("extraCheck");
                assertNull(root().lookup("#lessonReward"));
                ((RadioButton)root().lookupAll(".radio-button").stream().filter(n->
                    ((RadioButton)n).getText().equals("Новая сумма")).findFirst().orElseThrow()).fire();
                pressId("extraCheck");
                assertFalse(((Label)root().lookup("#extraFeedback")).getText().isBlank());
                pressId("extraCheck");
                ((TextField)root().lookup("#extraAnswer")).setText("19");
                pressId("extraCheck");
                assertNotNull(root().lookup("#lessonReward"));
                shot("exercise");
            });
            // No click after the correct answer. Wait for the automatic course view.
            awaitNode("#trailViewport");
            Thread.sleep(340);
            fx(()->{
                if(Boolean.getBoolean("demo.hop")){
                    preview=new MotionPreview(root().lookup("#trailViewport"),.78);
                    preview.start();
                }
            });
            Thread.sleep(425);
            fx(()->{
                assertNotNull(root().lookup("#jumpingNavi"));
                shot("trail-hop");
            });
            awaitNode("#trailNavi");
            fx(()->{
                assertEquals(3,root().lookupAll(".trailUnit.solved").size());
                assertEquals(1,root().lookupAll(".trailUnit.now").size());
                assertTrue(root().lookup("#jumpStage0").getLayoutBounds().getHeight()<=40);
                var cat=root().lookup("#trailNavi");
                assertNotNull(cat);
                var now=root().lookup(".trailUnit.now");
                assertEquals(now.localToScene(now.getLayoutBounds()).getCenterY(),
                    cat.localToScene(cat.getLayoutBounds()).getCenterY(),3);
                if(preview!=null){preview.save("navi-hop.gif");preview=null;}
                var prompt=root().lookup("#landingPrompt");
                assertEquals(1,prompt.getOpacity(),.001);
                assertEquals("Вычисления",((Label)root().lookup("#landingTitle")).getText());
                assertTrue(prompt.localToScene(prompt.getLayoutBounds()).getMaxY()<=
                    cat.localToScene(cat.getLayoutBounds()).getMinY());
                shot("java-trail");
                pressId("startLanding");
                assertTrue(root().lookup("#unit3").getStyleClass().contains("selected"));
                pressId("unit2");
                click("Предскажи");
                assertNull(root().lookup("#lessonReward"));
                click("8");click("Проверить");
                assertNull(root().lookup("#lessonReward"));
                var repeat=(Label)root().lookup(".positive");
                assertNotNull(repeat.getGraphic().lookup(".naviYes"));
                click("Написать самостоятельно");
            });
            Thread.sleep(410);
            fx(()->{
                ((Button)root().lookup("#readLine3")).fire();
                click("Показать значения");
            });
            Thread.sleep(460);
            fx(()->{
                shot("writing");
                ((Button)root().lookup("#writePhase1")).fire();
            });
            Thread.sleep(250);
            fx(()->{
                shot("writing-guided");
                ((TextField)root().lookup("#writeLine")).setText("int score = 6");
                ((Button)root().lookup("#lineCheck")).fire();
                assertNotNull(root().lookup("#writeLine"));
                for(String s:new String[]{"int score = 6;","score += 2;","System.out.println(score);"}){
                    ((TextField)root().lookup("#writeLine")).setText(s);

                    ((Button)root().lookup("#lineCheck")).fire();
                }
                click("Начать с нуля →");
            });
            fx(()->{
                var code=(CodeArea)root().lookup("#source");
                assertTrue(code.getText().isEmpty());
                code.replaceText("int points = score + 5;\nSystem.out.println(points);");
                Platform.runLater(this::approveTestDialog);
                ((Button)root().lookup("#writeRun")).fire();
            });
            for(int i=0;i<180;i++){
                Thread.sleep(100);
                var done=new java.util.concurrent.atomic.AtomicBoolean();
                fx(()->done.set(!root().lookup("#writeRun").isDisabled()));
                if(done.get())break;
            }
            fx(()->{
                assertEquals("✓  6 → 11\n✓  0 → 5\n✓  20 → 25",((TextArea)root().lookup("#writeConsole")).getText().strip());
                shot("writing-blank");
                click("Новая задача · заряд телефона");
                ((CodeArea)root().lookup("#source")).replaceText("charge += 15;\ncharge += 20;\nSystem.out.println(charge);");
                pressId("writeRun");
            });
            awaitNode("#why");
            fx(()->{
                ((TextField)root().lookup("#value0")).setText("4");
                ((TextField)root().lookup("#value1")).setText("10");
                ((TextField)root().lookup("#why")).setText("До изменения сохранена копия.");
                pressId("compare");pressId("compare");
                shot("transfer");

                ((Button)root().lookup("#writePhase0")).fire();
                ((Button)root().lookup("#writePhase2")).fire();
                var code=(CodeArea)root().lookup("#source");
                assertTrue(code.getText().contains("charge"));
                code.clear();
                click("‹  К уроку");
                pressId("unit1");pressId("writeLesson");pressId("writePhase2");
                ((CodeArea)root().lookup("#source")).replaceText("System.out.println(\"Hi\");");
                pressId("writeRun");
            });
            for(int i=0;i<240;i++){
                Thread.sleep(100);
                var done=new java.util.concurrent.atomic.AtomicBoolean();
                fx(()->done.set(!root().lookup("#writeRun").isDisabled()));
                if(done.get())break;
            }
            fx(()->{
                assertNull(root().lookup("#why"));
                assertTrue(((TextArea)root().lookup("#writeConsole")).getText().contains("×"));
                shot("logic-constant");
                ((CodeArea)root().lookup("#source")).replaceText("System.out.println(word);");
                pressId("writeRun");
            });
            awaitNode("#why");
            fx(()->{
                assertTrue(((TextArea)root().lookup("#writeConsole")).getText().contains("007"));
                ((TextField)root().lookup("#value0")).setText("Sun");
                ((TextField)root().lookup("#value1")).setText("Go!");
                ((TextField)root().lookup("#why")).setText("Выводим текст, записанный под этим именем.");
                pressId("compare");pressId("compare");
                shot("logic-transfer");
                click("‹  К уроку");pressId("unit2");
                click("Заметки");
            });
            fx(()->{Platform.runLater(()->fillDialog("Loops","A counter starts at zero."));click("+ Создать");});
            fx(()->{
                var table=(TableView<?>)root().lookup(".table-view");
                assertEquals(1,table.getItems().size());
                table.getSelectionModel().select(0);
                Platform.runLater(()->fillDialog("Score","The value changes from 3 to 5."));
                click("Изменить");
            });
            fx(()->{
                var table=(TableView<?>)root().lookup(".table-view");
                TextField search=(TextField)root().lookup(".text-field");
                search.setText("missing");assertTrue(table.getItems().isEmpty());
                search.setText("Переменные");assertEquals(1,table.getItems().size());
                search.setText("score");assertEquals(1,table.getItems().size());
                table.getSelectionModel().select(0);shot("notes");click("Статистика");
            });
            Thread.sleep(550);
            fx(()->{assertEquals(7,((javafx.scene.layout.HBox)root().lookup("#weekChart")).getChildren().size());
                shot("stats");
                assertNotNull(root().lookup(".javaCup"));
                assertNotNull(root().lookup(".javaSteam"));
                pressId("themeToggle");});
            Thread.sleep(350);
            fx(()->{shot("stats-light");pressId("themeToggle");
                click("Заметки");
                assertEquals("score",((TextField)root().lookup("#noteSearch")).getText());
                click("Главная");});
            Thread.sleep(550);
            fx(()->{shot("home-done");pressId("finishDay");click("На главную");click("План курса");});
            Thread.sleep(900);
            fx(()->{
                assertNull(root().lookup("#jumpingNavi"));
                assertNull(root().lookup("#landingPrompt"));
                assertNotNull(root().lookup("#trailNavi"));
                pressId("openProfile");
            });
            fx(()->{
                assertNull(root().lookup("#motionPreference"));
                pressId("editIdentity");
            });
            Thread.sleep(580);
            fx(()->{
                shot("profile-edit");
                ((TextField)root().lookup("#nickname")).setText("Madi");
                click("Главная");pressId("openProfile");
                assertEquals("Madi",((TextField)root().lookup("#nickname")).getText());
                pressId("saveIdentity");
                assertEquals("Madi",((Label)root().lookup("#profileName")).getText());
                assertTrue(app.motion);
            });
            Thread.sleep(650);
            fx(()->{shot("profile");Platform.runLater(this::approveTestDialog);click("Выйти");assertNotNull(root().lookup("#username"));assertTrue(app.dark);assertNull(root().lookup("#motion"));shot("login");((TextField)root().lookup("#password")).requestFocus();});
            Thread.sleep(600);
            fx(()->{shot("covered");});
            fx(()->{
                click("EN");
                ((TextField)root().lookup("#username")).setText("Madina");
                ((TextField)root().lookup("#password")).setText("example-only");
                ((Button)root().lookup("#submit")).fire();
            });
            for(int i=0;i<100;i++){
                Thread.sleep(100);
                var ready=new java.util.concurrent.atomic.AtomicBoolean();
                fx(()->ready.set(root().lookup("#header")!=null));
                if(ready.get())break;
            }
            fx(()->{assertNull(root().lookup("#planSetup"));assertNotNull(root().lookup("#module"));click("EN");pressId("themeToggle");click("Home");});
            Thread.sleep(550);
            fx(()->{shot("english-home");click("Lessons");((Button)root().lookup("#unit5")).fire();click("Predict");});
            Thread.sleep(410);
            fx(()->{
                shot("english-project");
                ((ComboBox<?>)root().lookup("#module")).getSelectionModel().select(3);
                ((Button)root().lookup("#unit15")).fire();click("Predict");
            });
            fx(()->{
                int n=0;
                for(String value:new String[]{"4","i",">=","+=","2","bonus","4"})
                    ((TextField)root().lookup("#part"+n++)).setText(value);
                ((Button)root().lookup("#checkLab")).fire();
                assertNotNull(root().lookup(".good"));
                shot("final-project");
                click("Write");
                ((Button)root().lookup("#readLine5")).fire();
                click("Show values");
            });
            Thread.sleep(250);
            fx(()->{
                shot("writing-final");
                click("‹  Lesson");
            });
            fx(()->{
                root().applyCss();root().layout();
                ((ComboBox<?>)root().lookup("#module")).getSelectionModel().select(0);
                ((Button)root().lookup("#unit2")).fire();
            });
            Thread.sleep(410);
            fx(()->{shot("english-lesson");click("Change");});
            Thread.sleep(450);
            fx(()->{shot("english-lab");click("Predict");});
            fx(()->{click("6");click("Check");click("Think with Navi");closeLessonCoach();});
            Thread.sleep(410);
            fx(()->{shot("english-practice");click("Notes");});
            Thread.sleep(480);
            fx(()->{((TableView<?>)root().lookup(".table-view")).getSelectionModel().select(0);shot("english-notes");click("Progress");});
            Thread.sleep(410);
            fx(()->{shot("english-progress");click("Lessons");click("Edit code");});
            fx(()->{
                var a=(CodeArea)root().lookup("#source");
                assertTrue(a.getText().contains("class Main"));
                a.replaceText("public class Main {\n    public static void main(String[] args) {\n        // Player score\n        int score = 3;\n        String name = \"Navi\";\n        System.out.pr\n    }\n}");
                int end=a.getText().indexOf(".pr")+3;
                a.deleteText(end-1,end);a.moveTo(end-1);a.requestFollowCaret();
                stage.toFront();stage.requestFocus();a.requestFocus();
            });
            Thread.sleep(350);
            fx(()->{
                var a=(CodeArea)root().lookup("#source");
                a.fireEvent(new KeyEvent(KeyEvent.KEY_TYPED,"r","r",KeyCode.UNDEFINED,false,false,false,false));
            });
            for(int attempt=0;attempt<30;attempt++){
                Thread.sleep(100);
                var visible=new java.util.concurrent.atomic.AtomicBoolean();
                fx(()->visible.set(root().lookup("#suggestions").isVisible()));
                if(visible.get())break;
            }
            fx(()->{
                var a=(CodeArea)root().lookup("#source");
                assertTrue(a.getStyleOfChar(0).contains("tok-keyword"));
                assertTrue(root().lookup("#suggestions").isVisible(),"automatic suggestions focus="+a.isFocused()+" owner="+stage.getScene().getFocusOwner()+" caret="+a.getCaretPosition()+" bounds="+a.getCaretBounds()+" text="+a.getText());
                press(a,KeyCode.ESCAPE,false);
                assertFalse(root().lookup("#suggestions").isVisible());
                press(a,KeyCode.SPACE,true);
                assertTrue(root().lookup("#suggestions").isVisible());
                shot("completion");
                press(a,KeyCode.DOWN,false);press(a,KeyCode.UP,false);
                press(a,KeyCode.TAB,false);
                assertTrue(a.getText().contains("System.out.println()"));
                assertEquals(')',a.getText().charAt(a.getCaretPosition()));
                a.fireEvent(new KeyEvent(KeyEvent.KEY_TYPED,"\"","",KeyCode.UNDEFINED,false,false,false,false));
                assertTrue(a.getText().contains("println(\"\")"));
                ((ComboBox<?>)root().lookup("#studioLanguage")).getSelectionModel().select(1);
                ((ComboBox<?>)root().lookup("#studioLanguage")).getSelectionModel().select(0);
                var restored=(CodeArea)root().lookup("#source");
                assertEquals(a.getText(),restored.getText());
                assertEquals(a.getCaretPosition(),restored.getCaretPosition());
                assertTrue(root().lookup("#draftStatus").isVisible());
                ((ComboBox<?>)root().lookup("#studioLanguage")).getSelectionModel().select(1);
                click("Example");
                assertEquals("40",((TextArea)root().lookup("#stdin")).getText());
                ((TextArea)root().lookup("#stdin")).clear();
                ((CodeArea)root().lookup("#source")).replaceText("score = 3\nscore += 2\nprint(score / 0)");
                Platform.runLater(this::approveTestDialog);
                click("Run");
            });
            awaitCode();
            fx(()->{
                assertTrue(((Label)root().lookup("#naviMessage")).getText().contains("What are you dividing by?"));
                ((Button)root().lookup("#errorLine")).fire();
                var source=(CodeArea)root().lookup("#source");
                assertEquals("print(score / 0)",source.getSelectedText());
                shot("english-editor");
                click("RU");pressId("themeToggle");
            });
            Thread.sleep(460);
            fx(()->{
                shot("editor");
            });
            if(Boolean.getBoolean("navi.live")){
                var editor=stage;
                fx(()->{
                    ((Button)root().lookup("#studioCoach")).fire();
                    stage=(Stage)javafx.stage.Window.getWindows().stream().filter(w->w instanceof Stage s&&s.getOwner()==editor).findFirst().orElseThrow();
                    ((TextField)root().lookup("#naviQuestion")).setText("Почему у меня ошибка в третьей строке?");
                    ((Button)root().lookup("#askNavi")).fire();
                });
                for(int i=0;i<320;i++){
                    Thread.sleep(500);
                    var done=new java.util.concurrent.atomic.AtomicBoolean();
                    fx(()->done.set(!root().lookup("#naviQuestion").isDisabled()));
                    if(done.get())break;
                }
                fx(()->{
                    assertFalse(root().lookup("#naviQuestion").isDisabled());
                    String reply=((Label)root().lookup("#coachReply")).getText();
                    assertTrue(reply.matches("(?s).*[а-яА-Я].*"));
                    assertFalse(reply.contains("Не удалось"));
                    shot("live-chat");
                    stage.close();stage=editor;
                });
            }
            fx(()->{
                CodeArea source;
                click("EN");pressId("themeToggle");
                source=(CodeArea)root().lookup("#source");
                source.replaceText("print(int(input()) + 2)");
                ((TextArea)root().lookup("#stdin")).setText("40");
                press(source,KeyCode.ENTER,true);
            });
            awaitCode();
            fx(()->{
                assertEquals("42",((TextArea)root().lookup("#console")).getText().strip());
                pressId("openProfile");
                assertEquals("Madi",((Label)root().lookup("#profileName")).getText());
                pressId("editPlan");
            });
            for(int index:new int[]{1,0,1,1}){
                Thread.sleep(810);
                fx(()->pressId("planOption"+index));
            }
            Thread.sleep(820);
            fx(()->{
                pressId("planFinish");
                assertNotNull(root().lookup("#module"));
                click("Home");
                assertNull(((Button)root().lookup("#dailyGoal")).getTooltip());
                assertTrue(root().lookupAll(".tag").stream().anyMatch(n->n instanceof Label l&&l.getText().startsWith("PYTHON")));
                click("Course path");
                assertNull(root().lookup("#pathLang1"));
            });
            Thread.sleep(1080);
            fx(()->{
                assertEquals(32,root().lookupAll(".trailUnit").size());
                assertEquals("pathUnit0",root().lookup(".trailUnit.now").getId());
                shot("python-route");
                var map=(ScrollPane)root().lookup("#trailViewport");
                for(int i=0;i<4;i++)map.fireEvent(new ScrollEvent(ScrollEvent.SCROLL,
                    30,30,30,30,false,false,false,false,false,false,0,-40,0,-40,
                    ScrollEvent.HorizontalTextScrollUnits.NONE,0,ScrollEvent.VerticalTextScrollUnits.NONE,0,0,null));
            });
            Thread.sleep(460);
            fx(()->{
                double moved=((ScrollPane)root().lookup("#trailViewport")).getVvalue();
                assertTrue(moved>.03&&moved<.2,"Wheel distance "+moved);
                pressId("jumpStage6");
            });
            Thread.sleep(780);
            fx(()->{
                assertTrue(((ScrollPane)root().lookup("#trailViewport")).getVvalue()>.5);
                pressId("locateLesson");
            });
            Thread.sleep(780);
            fx(()->{
                assertEquals(0,((ScrollPane)root().lookup("#trailViewport")).getVvalue(),.01);
                ((Button)root().lookup("#finalChallenge")).fire();
            });
            fx(()->{
                var code=(CodeArea)root().lookup("#source");
                code.replaceText("def solve(a):\n    return sum(n for n in a if n >= 10)\n");
                Platform.runLater(this::approveTestDialog);
                ((Button)root().lookup("#writeRun")).fire();
            });
            for(int i=0;i<160;i++){
                Thread.sleep(100);
                var done=new java.util.concurrent.atomic.AtomicBoolean();
                fx(()->done.set(!root().lookup("#writeRun").isDisabled()));
                if(done.get())break;
            }
            fx(()->{
                String report=((TextArea)root().lookup("#writeConsole")).getText();
                assertEquals(3,report.lines().filter(s->s.startsWith("✓")).count(),report);
                shot("python-final");
                ((CodeArea)root().lookup("#source")).replaceText(new kg.ecla.astra.model.FinalLab(1,true).starter());
                click("‹  Course path");
            });
            fx(()->{
                ((Button)root().lookup("#pathUnit27")).fire();
            });
            Thread.sleep(410);
            fx(()->{
                assertEquals(6,((ComboBox<?>)root().lookup("#module")).getSelectionModel().getSelectedIndex());
                shot("python-board");
                click("Predict");
                int index=0;
                for(String part:new String[]{"name","+=","scores","sun-3"})
                    ((TextField)root().lookup("#part"+index++)).setText(part);
                ((Button)root().lookup("#checkLab")).fire();
                assertNotNull(root().lookup(".good"));
                click("Home");
                if(Boolean.getBoolean("demo.tabs")){
                    preview=new MotionPreview(root().lookup("#dailyGoal"));
                    preview.start();
                }
            });
            awaitMarker();
            Thread.sleep(450);
            fx(()->{
                if(preview!=null){preview.save("goal.gif");preview=null;}
                var progress=(javafx.scene.shape.Arc)root().lookup(".goalRing");
                var track=(javafx.scene.shape.Circle)root().lookup(".rim");
                assertNotNull(progress);
                assertEquals(track.localToScene(track.getCenterX(),track.getCenterY()),
                    progress.localToScene(progress.getCenterX(),progress.getCenterY()));
                assertTrue(progress.getLength()<0);
                assertTrue(root().lookupAll(".label").stream().anyMatch(node->((Label)node).getText().startsWith("PYTHON")));
                pressId("advancedPath");
            });
            Thread.sleep(600);
            fx(()->{
                assertNotNull(root().lookup("#advanced47"));
                shot("extended-catalogue");
                pressId("advanced1");
                click("seat = n");click("column = seat % 4");click("return column");
                pressId("checkOrder");assertNotNull(root().lookup(".positive"));
                click("Next lesson →");
            });
            Thread.sleep(650);
            fx(()->{
                shot("extended-debug");
                ((CodeArea)root().lookup("#source")).replaceText("return (n + 3) // 4");
                Platform.runLater(this::approveTestDialog);pressId("pathRun");
            });
            awaitNode("#why");
            fx(()->{
                ((TextField)root().lookup("#value0")).setText("4");
                ((TextField)root().lookup("#why")).setText("Each car carries four people and the last one may have spare seats.");
                pressId("compare");pressId("compare");
                assertNotNull(root().lookup(".positive"));click("Progress");
            });
            Thread.sleep(500);
            fx(()->{
                assertNotNull(root().lookup("#advancedStart"));
                var pane=(ScrollPane)root().lookup("#scroll");if(pane!=null)pane.setVvalue(.75);
                pressId("openProfile");
            });
            Thread.sleep(480);
            fx(()->{
                shot("english-profile");Platform.runLater(this::approveTestDialog);click("Sign out");shot("english-login");
            });
        }finally{
            fx(()->{try{stage.close();app.stop();}catch(Exception e){throw new AssertionError(e);}});
            Platform.exit();
        }
    }
}
