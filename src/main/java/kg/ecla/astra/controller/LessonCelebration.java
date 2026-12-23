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
        layer.sceneProperty().addListener((o,was,now)->{if(now==null)dismiss();});
    }
    boolean visible(){return !layer.getChildren().isEmpty();}
    void dismiss(){
        animation.stop();
        animation.setOnFinished(null);
        animation.getKeyFrames().clear();
        layer.getChildren().clear();
    }
    void show(App app,Lesson unit,long completed,Runnable onComplete){
        dismiss();
        animation.setOnFinished(e->{dismiss();onComplete.run();});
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
        var card=new HBox(8,cat,details);
        card.getStyleClass().add("winCard");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setManaged(false);card.resizeRelocate(118,56,444,140);
        stage.getChildren().add(card);
        layer.getChildren().add(stage);
        cat.react(true);
        if(!app.motion){
            animation.getKeyFrames().add(new KeyFrame(millis(1150)));
        }else{
            pose(card,0,.82,-22,0);
            pose(card,305,1.035,3,1);
            pose(card,520,1,0,1);
            pose(card,1120,1,0,1);
            pose(card,1380,.94,-26,0);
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
        int delay=200+i*37%220,life=710+i*17%230;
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
