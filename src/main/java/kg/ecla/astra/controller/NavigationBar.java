package kg.ecla.astra.controller;

import javafx.animation.Interpolator;
import javafx.animation.Transition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.util.Duration;
import java.util.List;
import java.util.function.IntFunction;

/** One moving selection shared by the five destinations, in display order. */
final class NavigationBar extends HBox {
    private static final List<Integer> ORDER=List.of(0,1,5,2,3);
    private final Region marker=new Region();
    private final List<Button> buttons;
    private Button active;
    private Transition flight;

    static int position(int page){
        return page==4?ORDER.size():ORDER.indexOf(page>=6?1:page);
    }

    NavigationBar(IntFunction<Button> factory){
        super(6);
        setAlignment(Pos.CENTER_LEFT);
        setId("destinations");
        marker.setManaged(false);
        marker.setMouseTransparent(true);
        marker.getStyleClass().add("tabMarker");
        getChildren().add(marker);
        buttons=ORDER.stream().map(i->factory.apply(i)).toList();
        getChildren().addAll(buttons);
    }

    void select(int page,boolean animate,String... labels){
        for(int i=0;i<buttons.size();i++)buttons.get(i).setText(labels[i]);
        Button target=page==4?null:buttons.get(position(page));
        if(active==target)return;
        // Capture the live bounds before stopping, including mid-flight reversals.
        double x=marker.getLayoutX(),width=marker.getWidth();
        boolean travel=animate && active!=null && target!=null && width>0;
        if(flight!=null){flight.stop();flight=null;}
        if(active!=null){
            active.getGraphic().setTranslateY(0);
            active.getStyleClass().remove("selected");
            active.getStyleClass().add("plain");
        }
        active=target;
        marker.setVisible(target!=null);
        if(target==null)return;
        target.getStyleClass().remove("plain");
        target.getStyleClass().add("selected");
        if(!travel){requestLayout();return;}
        flight=new Transition(){
            {
                setCycleDuration(Duration.millis(385));
                setInterpolator(Interpolator.SPLINE(.28,.05,.18,1));
            }
            @Override protected void interpolate(double t){
                double stretch=Math.min(26,Math.abs(target.getLayoutX()-x)*.16)*Math.sin(Math.PI*t);
                marker.resizeRelocate(x+(target.getLayoutX()-x)*t-stretch/2,target.getLayoutY(),
                    width+(target.getWidth()-width)*t+stretch,target.getHeight());
                target.getGraphic().setTranslateY(-3.5*Math.sin(Math.PI*t));
            }
        };
        flight.setOnFinished(e->{flight=null;target.getGraphic().setTranslateY(0);requestLayout();});
        flight.play();
    }

    @Override protected void layoutChildren(){
        super.layoutChildren();
        if(active!=null && flight==null)
            marker.resizeRelocate(active.getLayoutX(),active.getLayoutY(),active.getWidth(),active.getHeight());
    }
}
