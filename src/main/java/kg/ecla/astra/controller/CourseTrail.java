package kg.ecla.astra.controller;

import java.util.Map;
import java.util.function.IntConsumer;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.scene.shape.*;
import kg.ecla.astra.App;
import kg.ecla.astra.model.*;
import static kg.ecla.astra.controller.Ui.*;
import static javafx.util.Duration.millis;

/** The map scrolls independently so the course controls stay within reach. */
final class CourseTrail extends HBox {
    private static final Interpolator EASE=Interpolator.SPLINE(.22,.75,.24,1);
    private static final double STEP=98;
    private final App app;
    private final StudyPlan plan;
    private final Map<Integer,Progress> history;
    private final IntConsumer open;
    private final int target,course;
    private final boolean finished;
    private final Navi navi;
    private final int jumpFrom;
    private final Timeline jump=new Timeline();
    private static final double PROMPT_WIDTH=210, PROMPT_HEIGHT=110, PROMPT_SPACE=124;
    private final int landing;
    private final Pane prompt=new Pane();
    private final Polygon pointer=new Polygon(0,0,22,0,11,12);
    private final VBox road=new VBox(){
        @Override protected void layoutChildren(){
            super.layoutChildren();
            if(current==null)return;
            var point=anchor(current);
            navi.resizeRelocate(point.getX(),point.getY(),106,86);
            if(landing>=0){
                double tip=point.getX()+53;
                double x=Math.clamp(tip-PROMPT_WIDTH/2,12,Math.max(12,getWidth()-PROMPT_WIDTH-12));
                prompt.resizeRelocate(x,point.getY()-PROMPT_HEIGHT-4,PROMPT_WIDTH,PROMPT_HEIGHT);
                pointer.relocate(tip-x-11,PROMPT_HEIGHT-13);
            }
        }
    };
    private final ScrollPane viewport=new ScrollPane(road);
    private final TrailScroll glide=new TrailScroll();
    private final ParallelTransition entrance=new ParallelTransition();
    private final FadeTransition pulse=new FadeTransition(millis(1150));
    private Node current,currentChapter;
    private final Button[] units=new Button[Lesson.SIZE];
    // Retarget one continuous motion instead of stopping and restarting on each wheel event.
    private final class TrailScroll extends AnimationTimer {
        private double destination,velocity,frequency;
        private long last;
        private boolean active;
        void move(double target,double speed){
            destination=Math.clamp(target,0d,1d);frequency=speed;
            if(!active){active=true;last=System.nanoTime();start();}
        }
        void wheel(double delta){
            move((active?destination:viewport.getVvalue())+delta,28);
        }
        @Override public void stop(){super.stop();active=false;velocity=0;}
        @Override public void handle(long now){
            if(getScene()==null){stop();return;}
            double dt=Math.clamp((now-last)*1e-9,0d,.04d);last=now;
            double dx=viewport.getVvalue()-destination;
            double decay=Math.exp(-frequency*dt),v=velocity+frequency*dx;
            double remaining=(dx+v*dt)*decay;
            velocity=(velocity-v*frequency*dt)*decay;
            if(Math.abs(remaining)*range()<.35&&Math.abs(velocity)*range()<10){
                viewport.setVvalue(destination);stop();
            }else viewport.setVvalue(Math.clamp(destination+remaining,0d,1d));
        }
    }

    CourseTrail(App app,StudyPlan plan,Map<Integer,Progress> history,Button launch,
                Node review,IntConsumer open,int jumpFrom){
        this.app=app;this.plan=plan;this.history=history;this.open=open;
        course=plan.course();target=plan.next(history);finished=plan.remaining(history)==0;
        this.jumpFrom=app.motion?jumpFrom:-1;
        landing=jumpFrom<0?-1:finished?Lesson.SIZE:new Lesson(target,true).position();
        navi=new Navi(app.motion);navi.setManaged(false);navi.setMouseTransparent(true);
        navi.setId("trailNavi");
        road.getStyleClass().add("trailRoad");road.setMinHeight(USE_PREF_SIZE);
        setId("courseTrail");setMaxWidth(1130);setMinHeight(0);setSpacing(18);
        viewport.setId("trailViewport");viewport.setFitToWidth(true);viewport.setMinWidth(0);
        viewport.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        road.setSpacing(16);
        var menu=box("trailMenu");menu.setSpacing(3);
        int total=0,projects=0;
        for(int stage=0;stage<Lesson.STAGES;stage++){
            int first=Lesson.start(stage),end=Lesson.start(stage+1),done=0;
            for(int i=first;i<end;i++)if(at(i).complete())done++;
            total+=done;
            if(at(end-1).complete())projects++;
            String name=CoursePath.stage(course,stage,app.english);
            String progress=done==end-first?t("Завершено","Completed"):stage<plan.chapter()?t("Для повторения","Optional review"):
                done+" / "+(end-first);
            var banner=row(label(name,"sub"),gap(),label(progress,"muted"));
            banner.getStyleClass().add("trailBanner");
            boolean active=!finished&&new Lesson(target,true).stage()==stage;
            if(active)banner.getStyleClass().add("live");
            var chapter=box("trailChapter",banner,steps(first,end));
            road.getChildren().add(chapter);
            if(active)currentChapter=chapter;
            var jump=new Button();
            jump.setId("jumpStage"+stage);jump.setAccessibleText(name);
            jump.getStyleClass().add(active?"selected":"plain");
            var caption=label(name,"trailName");caption.setWrapText(false);caption.setMinWidth(0);
            var score=label(done==end-first?"✓":done+"/"+(end-first),done==end-first?"good":"muted");
            score.setWrapText(false);score.setMinWidth(USE_PREF_SIZE);
            var line=row(caption,gap(),score);
            jump.setMinHeight(35);jump.setPrefHeight(35);jump.setMaxHeight(35);
            line.prefWidthProperty().bind(jump.widthProperty().subtract(23));
            jump.setGraphic(line);jump.setMaxWidth(Double.MAX_VALUE);jump.setMinWidth(0);
            jump.setOnAction(e->travel(chapter,12));
            menu.getChildren().add(jump);
        }
        var endCard=box("card",label(new FinalLab(course,app.english).title(),"sub"),expand(launch));
        road.getChildren().add(endCard);
        if(finished){
            current=endCard;
            endCard.setStyle("-fx-padding:22 22 22 132;");
        }
        road.getChildren().add(navi);
        if(landing>=0){
            if(finished)VBox.setMargin(endCard,new Insets(PROMPT_SPACE,0,0,0));
            buildPrompt(launch);
            road.getChildren().add(prompt);
        }
        var info=box("trailInfo",row(languageIcon(course,32),label(plan.language(),"heading"),gap(),label(t("План курса","Course path"),"muted")),
            row(label(t("Уроки","Lessons")+"  "+total+"/"+Lesson.SIZE,"body"),gap(),
                label(t("Проекты","Projects")+"  "+projects+"/"+Lesson.STAGES,"muted")),
            expand(new ProgressBar(total/(double)Lesson.SIZE)));
        var locate=new Button(finished?t("К финалу","Show finale"):t("К текущему уроку","Show current lesson"));
        locate.setId("locateLesson");locate.getStyleClass().add("outline");
        locate.setOnAction(e->{if(range()>0)slide(focusOffset()/range(),520);});
        var side=box("trailSide",info,expand(locate));
        if(review!=null)side.getChildren().add(review);
        side.getChildren().add(menu);
        var rail=new ScrollPane(side);rail.setFitToWidth(true);rail.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        rail.setMinWidth(324);rail.setPrefWidth(340);rail.setMaxWidth(340);
        getChildren().addAll(expand(viewport),rail);
        viewport.addEventFilter(ScrollEvent.SCROLL,e->{
            if(!app.motion||e.isDirect()||e.getDeltaY()==0||e.isControlDown())return;
            double range=range();
            if(range<=0)return;
            cancelFollow();
            glide.wheel(-e.getDeltaY()*(e.isInertia()?1:2.15)/range);
            e.consume();
        });
        viewport.setOnMousePressed(e->{cancelFollow();glide.stop();});
        viewport.setOnKeyPressed(e->{cancelFollow();glide.stop();});
        sceneProperty().addListener((o,a,b)->{
            if(b==null){glide.stop();entrance.stop();pulse.stop();jump.stop();}
            else Platform.runLater(this::start);
        });
    }

    private void buildPrompt(Button launch){
        String title=finished?new FinalLab(course,app.english).title():new Lesson(target,app.english).title();
        var heading=label(title,"landingTitle");
        heading.setId("landingTitle");
        heading.setMaxWidth(PROMPT_WIDTH-24);heading.setAlignment(Pos.CENTER);
        heading.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        var start=new Button(t("Начать","Start"));
        start.setId("startLanding");start.getStyleClass().add("landingStart");
        start.setAccessibleText(start.getText()+" · "+title);
        var play=new SVGPath();play.setContent("M0 0 L10 6 L0 12 Z");
        start.setGraphic(play);start.setGraphicTextGap(9);
        start.setOnAction(e->{if(finished)launch.fire();else open.accept(target);});
        var body=new VBox(7,heading,expand(start));
        body.setAlignment(Pos.CENTER);body.getStyleClass().add("landingBody");
        body.setPrefSize(PROMPT_WIDTH,PROMPT_HEIGHT-12);
        pointer.getStyleClass().add("landingPointer");
        prompt.getChildren().addAll(pointer,body);
        prompt.setManaged(false);prompt.setId("landingPrompt");
        if(!app.motion)return;
        prompt.setOpacity(0);prompt.setTranslateY(12);prompt.setScaleX(.88);prompt.setScaleY(.88);
        prompt.disableProperty().bind(prompt.opacityProperty().lessThan(.8));
        // Use the same clock as the jump so the pointer appears on touchdown.
        jump.getKeyFrames().addAll(
            new KeyFrame(millis(1120),new KeyValue(prompt.opacityProperty(),0),
                new KeyValue(prompt.translateYProperty(),12),new KeyValue(prompt.scaleXProperty(),.88),
                new KeyValue(prompt.scaleYProperty(),.88)),
            new KeyFrame(millis(1370),new KeyValue(prompt.opacityProperty(),1,EASE),
                new KeyValue(prompt.translateYProperty(),-3,EASE),new KeyValue(prompt.scaleXProperty(),1.025,EASE),
                new KeyValue(prompt.scaleYProperty(),1.025,EASE)),
            new KeyFrame(millis(1550),new KeyValue(prompt.translateYProperty(),0,Interpolator.EASE_BOTH),
                new KeyValue(prompt.scaleXProperty(),1,Interpolator.EASE_BOTH),
                new KeyValue(prompt.scaleYProperty(),1,Interpolator.EASE_BOTH)));
    }

    private String t(String ru,String en){return app.text(ru,en);}
    private Progress at(int pos){return history.getOrDefault(Lesson.key(course,pos),Progress.EMPTY);}
    private double range(){return Math.max(0,road.getHeight()-viewport.getViewportBounds().getHeight());}
    private double top(Node node){
        return road.sceneToLocal(node.localToScene(node.getLayoutBounds())).getMinY();
    }
    // Layout coordinates exclude the page slide, hover and entry transforms.
    private Point2D anchor(Node unit){
        double x=finished&&unit==current?14:-105;
        double y=finished&&unit==current?(unit.getLayoutBounds().getHeight()-86)/2:1;
        for(Node n=unit;n!=road;n=n.getParent()){
            x+=n.getLayoutX();y+=n.getLayoutY();
        }
        return new Point2D(x,y);
    }
    private void start(){
        if(getScene()==null)return;
        getScene().getRoot().applyCss();getScene().getRoot().layout();
        double h=viewport.getViewportBounds().getHeight();
        double offset=focusOffset();
        if(range()>0)viewport.setVvalue(Math.clamp(offset/range(),0,1));
        if(!app.motion)return;
        if(!finished)pulse.playFromStart();
        if(jumpFrom>=0){
            var previous=units[jumpFrom];
            var delta=anchor(previous).subtract(anchor(current));
            var disc=(StackPane)previous.lookup(".trailDisc");
            TrailJump.light(jump,(StackPane)disc.getParent(),disc,31);
            TrailJump.hop(jump,navi,delta.getX(),delta.getY(),42);
            // Keep both endpoints visible when crossing into another chapter.
            if(range()>0&&top(previous)-offset<48){
                double from=Math.clamp((top(previous)-66)/range(),0,1);
                double to=viewport.getVvalue();
                viewport.setVvalue(from);
                jump.getKeyFrames().add(new KeyFrame(millis(520),e->{
                    if(follow)glide.move(to,15);
                }));
            }
            navi.setId("jumpingNavi");
            navi.setMotion(false);
            navi.setCache(true);navi.setCacheHint(javafx.scene.CacheHint.SPEED);
            jump.setOnFinished(e->{
                navi.setCache(false);navi.setMotion(true);navi.landed();
                navi.setId("trailNavi");
            });
            // Hold the takeoff pose until the page slide finishes, even on slow frames.
            jump.playFromStart();
            if(getTranslateX()!=0){
                jump.pause();
                translateXProperty().addListener((o,old,x)->{
                    if(x.doubleValue()==0&&jump.getStatus()==Animation.Status.PAUSED)jump.play();
                });
            }
            return;
        }
        int sequence=0;
        for(int i=0;i<Lesson.SIZE;i++){
            var unit=units[i];
            double y=top(unit)-viewport.getVvalue()*range();
            if(y < -STEP||y>h)continue;
            var reveal=new TranslateTransition(millis(430),unit);
            reveal.setFromY(16);reveal.setToY(0);reveal.setInterpolator(EASE);
            var fade=new FadeTransition(millis(340),unit);
            fade.setFromValue(.05);fade.setToValue(1);
            var both=new ParallelTransition(reveal,fade);
            both.setDelay(millis(sequence++*48));unit.setOpacity(.05);
            entrance.getChildren().add(both);
        }
        entrance.play();
    }
    private double focusOffset(){
        double height=viewport.getViewportBounds().getHeight();
        double margin=height*.36;
        if(landing>=0)margin=Math.max(margin,Math.min(STEP+PROMPT_SPACE+20,height*.56));
        double offset=Math.max(0,top(current)-margin);
        if(!finished){
            double start=top(currentChapter)-12;
            if(top(current)-start<height*.62)return Math.max(0,start<20?0:start);
        }
        return offset;
    }
    private void travel(Node node,double margin){
        if(range()>0)slide((top(node)-margin)/range(),520);
    }
    private void slide(double value,double ms){
        cancelFollow();
        if(!app.motion){viewport.setVvalue(Math.clamp(value,0d,1d));return;}
        glide.move(value,11000/ms);
    }

    private boolean follow=true;
    private void cancelFollow(){follow=false;}

    private double center(int i){return 175+56*Math.sin(i*Math.PI/2);}
    private double stepTop(int i,int first){
        return (i-first)*STEP+(landing>=first&&i>=landing?PROMPT_SPACE:0);
    }
    private StackPane steps(int first,int end){
        var lane=new Pane();lane.setMinWidth(0);lane.setMaxWidth(566);
        StackPane.setAlignment(lane,Pos.CENTER);
        double height=(end-first)*STEP+(landing>=first&&landing<end?PROMPT_SPACE:0);
        lane.setMinHeight(height);lane.setPrefHeight(height);lane.setMaxHeight(height);
        for(int i=first;i<end-1;i++){
            double y=stepTop(i,first)+STEP/2, next=stepTop(i+1,first)+STEP/2;
            var curve=new CubicCurve(center(i),y,center(i),y+(next-y)*.48,center(i+1),y+(next-y)*.52,center(i+1),next);
            curve.getStyleClass().add("trailCurve");
            if(at(i).complete())curve.getStyleClass().add("traced");
            curve.setMouseTransparent(true);lane.getChildren().add(curve);
        }
        for(int i=first;i<end;i++){
            var button=step(i);units[i]=button;
            button.setLayoutX(center(i)-44);button.setLayoutY(stepTop(i,first)+5);
            button.prefWidthProperty().bind(lane.widthProperty().subtract(center(i)-44));
            lane.getChildren().add(button);
        }
        return new StackPane(lane);
    }

    private Button step(int i){
        int key=Lesson.key(course,i);
        var unit=new Lesson(key,app.english);
        var p=at(i);
        boolean now=!finished&&key==target;
        var coin=new StackPane();
        coin.setMinSize(88,88);coin.setMaxSize(88,88);
        if(now){
            var halo=new Circle(40);halo.getStyleClass().add("trailHalo");
            coin.getChildren().add(halo);
            pulse.setNode(halo);pulse.setFromValue(.24);pulse.setToValue(.85);
            pulse.setCycleCount(Animation.INDEFINITE);pulse.setAutoReverse(true);
        }
        var disc=new StackPane();disc.getStyleClass().add("trailDisc");disc.setMaxSize(62,62);disc.setMinSize(62,62);
        if(p.complete()||unit.project()||now){
            var icon=new SVGPath();
            icon.setContent(p.complete()?"M1 13 L6 8 L12 14 L25 1 L30 6 L12 24 Z":
                unit.project()?"M15 0 L20 10 L31 11 L23 19 L25 30 L15 25 L5 30 L7 19 L0 11 L11 10 Z":
                "M0 0 L21 13 L0 26 Z");
            icon.getStyleClass().add("trailIcon");
            if(now&&!unit.project())icon.setTranslateX(2);
            disc.getChildren().add(icon);
        }else disc.getChildren().add(label(String.format("%02d",i+1),"sub"));
        coin.getChildren().add(disc);
        String state=now?t("Сейчас","Current"):p.complete()?t("Пройдено","Completed"):
            unit.stage()<plan.chapter()?t("Для повторения","Optional review"):t("Впереди","Upcoming");
        if(p.wrong())state+=t("  ·  Разбор ошибки","  ·  Review mistake");
        if(unit.project())state+=t("  ·  Мини-проект","  ·  Mini-project");
        var copy=new VBox(3,label(state,"trailState"),label(unit.title(),"sub"));
        copy.setMinWidth(0);copy.setAlignment(Pos.CENTER_LEFT);
        var line=row(coin,expand(copy));line.setSpacing(15);
        var button=new Button();button.setId("pathUnit"+i);
        button.getStyleClass().addAll("trailUnit",now?"now":p.complete()?"solved":"ahead");
        if(now)current=button;
        button.setAccessibleText((i+1)+" "+unit.title()+". "+state);
        button.setMinWidth(0);button.setMinHeight(88);button.setMaxHeight(88);
        line.prefWidthProperty().bind(button.widthProperty().subtract(6));
        button.setGraphic(line);button.setOnAction(e->open.accept(key));
        if(app.motion){
            var lift=new TranslateTransition(millis(165),disc);lift.setInterpolator(EASE);
            button.hoverProperty().addListener((o,a,b)->{
                lift.stop();lift.setToY(b?-4:0);lift.playFromStart();
            });
        }
        return button;
    }
}
