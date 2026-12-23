package kg.ecla.astra.controller;

import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import kg.ecla.astra.App;
import kg.ecla.astra.model.Lesson;
import static javafx.util.Duration.millis;

/** One short, non-interactive overlay per newly saved completion. */
final class LessonCelebration {
    private final StackPane layer;
    private final Timeline animation=new Timeline();
    private static final Interpolator OUT=Interpolator.SPLINE(.18,.75,.24,1);
    private static final String[] INK={"#73edcf","#8299ff","#ffc570","#bf9cff","#5dc9ff"};

    LessonCelebration(StackPane layer){
        this.layer=layer;
        animation.setOnFinished(e->dismiss());
        layer.sceneProperty().addListener((o,was,now)->{if(now==null)dismiss();});
    }
    boolean visible(){return !layer.getChildren().isEmpty();}
    void dismiss(){
        animation.stop();
        animation.getKeyFrames().clear();
        layer.getChildren().clear();
    }
    void show(App app,Lesson unit,long completed,boolean advances){
        dismiss();
        var stage=new Pane();
        stage.setId("lessonReward");
        stage.setMinSize(680,260);stage.setPrefSize(680,260);stage.setMaxSize(680,260);
        var cat=new Navi(app.mark(),app.motion);
        cat.setMinSize(146,124);cat.setMaxSize(146,124);cat.setPrefSize(146,124);
        var heading=new Label(unit.project()?app.text("Проект готов!","Project complete!")
            :app.text("Урок пройден!","Lesson complete!"));
        heading.getStyleClass().add("winTitle");
        var status=new Label(unit.language()+"     ·     "+completed+" / "+Lesson.SIZE);
        status.getStyleClass().add("winStatus");
        var track=bar(244,"#394570");
        var fill=bar(244d*completed/Lesson.SIZE,"#70eed0");
        var rail=new StackPane(track,fill);
        rail.setAlignment(Pos.CENTER_LEFT);
        rail.setMaxWidth(244);
        var xp=new Label("+10 XP");
        xp.getStyleClass().add("winPoints");
        var stats=Ui.row(status,Ui.gap(),xp);
        stats.setMaxWidth(244);
        var details=new VBox(8,heading,stats,rail);
        details.setAlignment(Pos.CENTER_LEFT);
        var card=new HBox(8,advances&&app.motion?miniTrail(cat):cat,details);
        card.getStyleClass().add("winCard");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setManaged(false);card.resizeRelocate(118,56,444,140);
        stage.getChildren().add(card);
        layer.getChildren().add(stage);
        if(!advances||!app.motion)cat.react(true);
        if(!app.motion){
            animation.getKeyFrames().add(new KeyFrame(millis(2450)));
        }else{
            pose(card,0,.82,-22,0);
            pose(card,305,1.035,3,1);
            pose(card,520,1,0,1);
            pose(card,2220,1,0,1);
            pose(card,2550,.94,-26,0);
            animation.getKeyFrames().addAll(
                new KeyFrame(millis(300),new KeyValue(fill.widthProperty(),244d*(completed-1)/Lesson.SIZE)),
                new KeyFrame(millis(960),new KeyValue(fill.widthProperty(),244d*completed/Lesson.SIZE,OUT)));
            pose(xp,360,.6,8,0);
            pose(xp,640,1.14,-2,1);
            pose(xp,810,1,0,1);
            for(int i=0;i<38;i++)spark(stage,i);
        }
        animation.playFromStart();
    }
    private Pane miniTrail(Navi cat){
        var lane=new Pane();lane.setId("rewardTrail");
        lane.setMinSize(146,124);lane.setPrefSize(146,124);lane.setMaxSize(146,124);
        var path=new javafx.scene.shape.Line(40,103,106,103);
        path.setStroke(Color.web("#6374a5"));path.setStrokeWidth(3);
        path.getStrokeDashArray().addAll(4d,5d);
        var coin=new StackPane();coin.setMinSize(42,42);coin.setMaxSize(42,42);coin.relocate(19,82);
        var green=new javafx.scene.shape.Circle(14,Color.web("#12b388"));
        var tick=new javafx.scene.shape.SVGPath();tick.setContent("M0 6 L3 3 L7 7 L14 0 L17 3 L7 13 Z");
        tick.setFill(Color.WHITE);
        // The animated tick replaces the static one until the landing.
        var face=new StackPane(green,tick);
        coin.getChildren().add(face);
        var next=new javafx.scene.shape.Circle(106,103,14,Color.web("#587aff"));
        var play=new javafx.scene.shape.SVGPath();play.setContent("M0 0 L10 6 L0 12 Z");
        play.setFill(Color.WHITE);play.relocate(102,97);
        cat.setMinSize(92,74);cat.setMaxSize(92,74);cat.setPrefSize(92,74);
        cat.relocate(60,16);
        lane.getChildren().addAll(path,coin,next,play,cat);
        TrailJump.light(animation,coin,face,14);
        TrailJump.hop(animation,cat,-66,0,20);
        return lane;
    }
    private Rectangle bar(double width,String color){
        var bar=new Rectangle(width,6,Color.web(color));
        bar.setArcWidth(6);bar.setArcHeight(6);
        return bar;
    }
    private void pose(Node node,int ms,double scale,double y,double opacity){
        animation.getKeyFrames().add(new KeyFrame(millis(ms),
            new KeyValue(node.scaleXProperty(),scale,OUT),new KeyValue(node.scaleYProperty(),scale,OUT),
            new KeyValue(node.translateYProperty(),y,OUT),new KeyValue(node.opacityProperty(),opacity,OUT)));
    }
    private void spark(Pane stage,int i){
        int side=i%2==0?-1:1;
        double x=340+side*192,y=148;
        double drift=side*(37+i*43%92),rise=57+i*29%84;
        int delay=260+i*37%440,life=830+i*17%350;
        var color=Color.web(INK[i%INK.length]);
        Node piece;
        if(i%5==0){
            var code=new Label(new String[]{"{ }","< >", ";","✦","( )"}[i/5%5]);
            code.setStyle("-fx-font-size: 17px; -fx-font-weight: bold;");
            code.setTextFill(color);
            piece=code;
        }else{
            var chip=new Rectangle(5,9,color);
            chip.setArcWidth(4);chip.setArcHeight(4);
            piece=chip;
        }
        piece.setOpacity(0);piece.setLayoutX(x);piece.setLayoutY(y);
        stage.getChildren().add(piece);
        animation.getKeyFrames().addAll(
            new KeyFrame(millis(delay),new KeyValue(piece.opacityProperty(),0),
                new KeyValue(piece.translateXProperty(),0),new KeyValue(piece.translateYProperty(),0)),
            new KeyFrame(millis(delay+90),new KeyValue(piece.opacityProperty(),1)),
            new KeyFrame(millis(delay+life*.42),new KeyValue(piece.translateYProperty(),-rise,Interpolator.EASE_OUT)),
            new KeyFrame(millis(delay+life*.65),new KeyValue(piece.opacityProperty(),1)),
            new KeyFrame(millis(delay+life),new KeyValue(piece.opacityProperty(),0),
                new KeyValue(piece.rotateProperty(),side*(i%5==0?38:285)),
                new KeyValue(piece.translateXProperty(),drift,Interpolator.EASE_OUT),
                new KeyValue(piece.translateYProperty(),95,Interpolator.EASE_IN)));
    }
}
