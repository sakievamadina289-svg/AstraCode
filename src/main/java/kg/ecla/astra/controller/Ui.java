package kg.ecla.astra.controller;

import kg.ecla.astra.App;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.*;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;
import javafx.beans.binding.Bindings;
import java.io.File;

final class Ui {
    static Label label(String text,String style){
        var l=new Label(text);l.setWrapText(true);l.getStyleClass().add(style);l.setMinHeight(Region.USE_PREF_SIZE);return l;
    }
    static HBox row(Node... nodes){
        var h=new HBox(10,nodes);h.setAlignment(Pos.CENTER_LEFT);return h;
    }
    static VBox box(String style, Node... nodes){
        var v=new VBox(14,nodes);v.getStyleClass().add(style);v.setMinHeight(Region.USE_PREF_SIZE);return v;
    }
    static Region gap(){var g=new Region();HBox.setHgrow(g,Priority.ALWAYS);return g;}
    static <T extends Region> T expand(T node){
        node.setMaxWidth(Double.MAX_VALUE);HBox.setHgrow(node,Priority.ALWAYS);return node;
    }
    static Canvas art(){
        Canvas canvas=new Canvas(355,240);
        var g=canvas.getGraphicsContext2D();
        g.setFill(Color.web("#7094e0",.25));
        for(int x=7;x<355;x+=15)for(int y=7;y<240;y+=15)g.fillOval(x,y,1.6,1.6);
        double[] xs={48,177,306,177};
        String[] colors={"#214eda","#7da5ff","#dce9ff"};
        for(int i=0;i<3;i++){
            double y=163-43*i;
            double[] ys={y,y-64,y,y+64};
            g.setFill(new LinearGradient(0,0,1,1,true,CycleMethod.NO_CYCLE,new Stop(0,Color.web(colors[i],.94)),new Stop(1,Color.web("#ccddff",.75))));
            g.fillPolygon(xs,ys,4);g.setStroke(Color.web("#4a70d9"));g.strokePolygon(xs,ys,4);
        }
        g.setLineWidth(4);g.setStroke(Color.web("#234ec5"));
        g.strokePolyline(new double[]{149,126,149},new double[]{66,77,88},3);
        g.strokePolyline(new double[]{205,228,205},new double[]{66,77,88},3);
        g.strokeLine(188,59,166,95);
        return canvas;
    }
    static boolean confirm(App a,String message){
        var dialog=new Alert(Alert.AlertType.CONFIRMATION,message,ButtonType.CANCEL,ButtonType.OK);
        dialog.initOwner(a.window());dialog.setHeaderText(null);dialog.setTitle("AstraCode");
        return dialog.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK;
    }
    static FileChooser chooser(){
        var picker=new FileChooser();
        picker.getExtensionFilters().add(new FileChooser.ExtensionFilter("AstraCode (*.db)","*.db"));
        return picker;
    }
    static boolean restore(App a)throws Exception{
        File source=chooser().showOpenDialog(a.window());
        if(source==null||!confirm(a,a.text("Заменить все данные выбранной копией? Потребуется пароль от копии.","Replace all data with this backup? You will need its original password.")))return false;
        a.database().restore(source.toPath());return true;
    }
}
