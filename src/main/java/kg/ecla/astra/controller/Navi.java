package kg.ecla.astra.controller;

import javafx.animation.*;
import javafx.scene.*;
import javafx.scene.layout.Region;
import javafx.scene.transform.*;
import javafx.util.Duration;

/** Layer positions use the original illustration's 720 by 580 coordinates. */
final class Navi extends Region {
    private final Node headArt=part("head"), ear=part("ear"), face=part("face"),
        eyes=part("eyes"), happy=part("happy"), tail=part("tail"), syntax=part("syntax");
    private final Group gaze=new Group(eyes,happy,face);
    private final Group head=new Group(ear,headArt,gaze);
    private final Group left=arm(false),right=arm(true);
    private final Group cat=new Group(tail,head,left,right);
    private final Group art;
    private final Scale zoom=new Scale();
    private final Scale blink=new Scale(1,1,360,229);
    private final Rotate wag=new Rotate(0,227,427), twitch=new Rotate(0,260,189);
    private final Rotate tilt=new Rotate(0,360,240);
    private final Timeline reaction=new Timeline();
    private final Timeline idle=new Timeline();
    private final Timeline smile=new Timeline();
    private final Timeline cover=new Timeline();
    private final Timeline look=new Timeline();
    private boolean hidden, motion;

    Navi(boolean enabled){
        art=new Group(syntax,cat,part("laptop"));
        art.setManaged(false);
        art.getTransforms().add(zoom);
        getChildren().add(art);
        setMinSize(0,0);
        setPrefSize(560,440);
        setMaxSize(740,590);
        head.getTransforms().add(tilt);
        eyes.getTransforms().add(blink);
        tail.getTransforms().add(wag);
        ear.getTransforms().add(twitch);
        happy.setVisible(false);
        for(int i=0;i<=4;i++){
            double direction=i%2==0?0:1;
            idle.getKeyFrames().add(new KeyFrame(Duration.seconds(i*1.65),
                ease(head.translateYProperty(),-8*direction),ease(wag.angleProperty(),-11*direction),
                ease(syntax.translateYProperty(),9*direction)));
        }
        idle.getKeyFrames().addAll(
            new KeyFrame(Duration.seconds(2.8),ease(blink.yProperty(),1)),
            new KeyFrame(Duration.seconds(2.89),ease(blink.yProperty(),.06)),
            new KeyFrame(Duration.seconds(3),ease(blink.yProperty(),1)),
            new KeyFrame(Duration.seconds(4.8),ease(twitch.angleProperty(),0)),
            new KeyFrame(Duration.seconds(4.94),ease(twitch.angleProperty(),-8)),
            new KeyFrame(Duration.seconds(5.15),ease(twitch.angleProperty(),0)));
        idle.setCycleCount(Animation.INDEFINITE);
        smile.getKeyFrames().addAll(
            new KeyFrame(Duration.ZERO,ease(cat.translateYProperty(),0)),
            new KeyFrame(Duration.millis(185),ease(cat.translateYProperty(),-19)),
            new KeyFrame(Duration.millis(450),ease(cat.translateYProperty(),0)),
            new KeyFrame(Duration.seconds(1),e->expression(false)));
        setOnMouseClicked(e->celebrate());
        sceneProperty().addListener((o,old,scene)->{
            if(scene==null){idle.stop();reaction.stop();look.stop();cover.stop();smile.stop();}
            else if(motion)idle.play();
        });
        setMotion(enabled);
    }
    private static Node part(String name){return Ui.picture("navi-"+name,720);}
    private static KeyValue ease(javafx.beans.property.DoubleProperty property,double value){
        return new KeyValue(property,value,Interpolator.EASE_BOTH);
    }
    private static Group arm(boolean mirror){
        var image=part("arm");
        image.getTransforms().add(new Scale(mirror?-1:1,1,100,100));
        // Mirroring around the full image centre would move the wrist.
        image.setTranslateX(-100);image.setTranslateY(-100);
        var group=new Group(image);
        group.getTransforms().add(new Scale(.68,.68));
        group.setTranslateX(mirror?425:295);
        group.setTranslateY(376);
        return group;
    }
    @Override protected void layoutChildren(){
        double scale=Math.min(getWidth()/720,getHeight()/580);
        zoom.setX(scale);zoom.setY(scale);
        art.setLayoutX((getWidth()-720*scale)/2);
        art.setLayoutY((getHeight()-580*scale)/2);
    }
    void setMotion(boolean enabled){
        motion=enabled;
        if(enabled){if(getScene()!=null)idle.play();}
        else{
            idle.stop();reaction.stop();look.stop();smile.stop();cover.stop();
            head.setTranslateY(0);cat.setTranslateY(0);blink.setY(1);
            gaze.setTranslateX(0);gaze.setTranslateY(0);expression(false);
            pose(false);
        }
    }
    void watch(double x,double y){
        if(hidden||!motion)return;
        look.stop();
        look.getKeyFrames().setAll(new KeyFrame(Duration.millis(135),
            ease(gaze.translateXProperty(),x*10),ease(gaze.translateYProperty(),y*7)));
        look.playFromStart();
    }
    void coverEyes(boolean value){
        if(hidden==value)return;
        hidden=value;
        look.stop();smile.stop();cat.setTranslateY(0);
        gaze.setTranslateX(0);gaze.setTranslateY(0);
        expression(false);
        pose(motion);
    }
    private void pose(boolean animate){
        cover.stop();
        double y=hidden?227:376;
        for(var paw:new Group[]{left,right}){
            Scale scale=(Scale)paw.getTransforms().getFirst();
            double size=hidden?1:.68;
            if(animate){
                var transition=new Timeline(new KeyFrame(Duration.millis(325),ease(scale.xProperty(),size),ease(scale.yProperty(),size)));
                transition.play();
            }else{scale.setX(size);scale.setY(size);}
        }
        if(!animate){left.setTranslateY(y);right.setTranslateY(y);return;}
        cover.getKeyFrames().setAll(
            new KeyFrame(Duration.millis(330),ease(left.translateYProperty(),y)),
            new KeyFrame(Duration.millis(390),ease(right.translateYProperty(),y)));
        cover.playFromStart();
    }
    private void expression(boolean smiling){
        happy.setVisible(smiling);
        eyes.setVisible(!smiling);
    }
    /** Lesson feedback has its own pose, independent of the password animation. */
    void react(boolean correct){
        if(hidden)return;
        reaction.stop();smile.stop();look.stop();
        cat.setTranslateY(0);right.setTranslateY(376);tilt.setAngle(0);
        gaze.setTranslateX(0);gaze.setTranslateY(0);
        expression(correct);
        getStyleClass().removeAll("naviYes","naviThink");
        getStyleClass().add(correct?"naviYes":"naviThink");
        if(!motion){tilt.setAngle(correct?0:9);return;}
        if(correct){
            reaction.getKeyFrames().setAll(
                beat(90,12,376,0,0,0),beat(300,-45,260,-7,0,0),
                beat(430,-16,304,-4,0,0),beat(565,-24,245,-6,0,0),
                beat(810,4,376,1,0,0),beat(960,0,376,0,0,0),
                new KeyFrame(Duration.millis(1700),e->expression(false)));
        }else{
            reaction.getKeyFrames().setAll(
                beat(215,6,376,-5,6,6),beat(510,-5,345,13,14,6),
                beat(830,0,362,9,12,8),beat(1360,0,362,9,12,8),beat(1760,0,376,0,0,0));
        }
        reaction.playFromStart();
    }
    private KeyFrame beat(int ms,int lift,int paw,int angle,int x,int y){
        return new KeyFrame(Duration.millis(ms),ease(cat.translateYProperty(),lift),
            ease(right.translateYProperty(),paw),ease(tilt.angleProperty(),angle),
            ease(gaze.translateXProperty(),x),ease(gaze.translateYProperty(),y));
    }
    void landed(){
        if(!motion)return;
        expression(true);
        smile.playFrom(Duration.millis(450));
    }
    void celebrate(){
        if(hidden||!motion)return;
        expression(true);smile.playFromStart();
    }
}
