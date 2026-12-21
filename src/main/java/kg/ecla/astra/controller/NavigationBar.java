package kg.ecla.astra.controller;

import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.List;
import java.util.function.IntFunction;

/** One moving selection shared by the five destinations, in display order. */
final class NavigationBar extends HBox {
    private static final List<Integer> ORDER=List.of(0,1,5,2,3);
    private final Region marker=new Region();
    private final List<Button> buttons;
    private Button active;
    private boolean moving;
    private double velocity, widthVelocity;
    private long last;
    // Critically damped motion. Retargeting preserves position and velocity.
    private final AnimationTimer flight=new AnimationTimer(){
        @Override public void handle(long now){
            if(getScene()==null || active==null){settle();return;}
            if(last==0){last=now;return;}
            double dt=Math.min(.045,(now-last)*1e-9);
            last=now;
            double goal=active.getLayoutX()+active.getWidth()/2;
            double dx=marker.getLayoutX()+marker.getWidth()/2-goal;
            double decay=Math.exp(-29*dt),v=velocity+29*dx;
            double center=goal+(dx+v*dt)*decay;
            velocity=(velocity-29*v*dt)*decay;
            double widthGoal=active.getWidth()+Math.min(26,Math.abs(velocity)*.012);
            double dw=marker.getWidth()-widthGoal;
            double w=widthVelocity+36*dw,fall=Math.exp(-36*dt);
            double width=widthGoal+(dw+w*dt)*fall;
            widthVelocity=(widthVelocity-36*w*dt)*fall;
            marker.resizeRelocate(center-width/2,active.getLayoutY(),width,active.getHeight());
            if(Math.abs(dx)<.12 && Math.abs(velocity)<3 && Math.abs(width-active.getWidth())<.15)settle();
        }
    };
    private void settle(){
        flight.stop();moving=false;last=0;velocity=widthVelocity=0;
        if(active!=null)marker.resizeRelocate(active.getLayoutX(),active.getLayoutY(),active.getWidth(),active.getHeight());
    }

    static int position(int page){
        return page==4?ORDER.size():ORDER.indexOf(page>=6?1:page);
    }

    NavigationBar(IntFunction<Button> factory){
        super(6);
        setAlignment(Pos.CENTER_LEFT);
        setId("destinations");
        marker.setManaged(false);
        marker.setSnapToPixel(false);
        marker.setMouseTransparent(true);
        marker.getStyleClass().add("tabMarker");
        getChildren().add(marker);
        buttons=ORDER.stream().map(i->factory.apply(i)).toList();
        getChildren().addAll(buttons);
    }

    void select(int page,boolean animate,String... labels){
        for(int i=0;i<buttons.size();i++)buttons.get(i).setText(labels[i]);
        Button target=page==4?null:buttons.get(position(page));
        if(animate!=getStyleClass().contains("animated")){
            if(animate)getStyleClass().add("animated");else getStyleClass().remove("animated");
        }
        if(active==target){if(!animate)settle();return;}
        boolean travel=animate && active!=null && target!=null && marker.getWidth()>0;
        if(active!=null){
            active.getStyleClass().remove("selected");
            active.getStyleClass().add("plain");
        }
        active=target;
        marker.setVisible(target!=null);
        if(target!=null){
            target.getStyleClass().remove("plain");
            target.getStyleClass().add("selected");
        }
        if(!travel){settle();requestLayout();}
        else if(!moving){moving=true;flight.start();}
    }

    @Override protected void layoutChildren(){
        super.layoutChildren();
        if(active!=null && !moving)
            marker.resizeRelocate(active.getLayoutX(),active.getLayoutY(),active.getWidth(),active.getHeight());
    }
}
