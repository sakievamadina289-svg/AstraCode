package kg.ecla.astra.controller;

import kg.ecla.astra.App;
import javafx.scene.*;
import javafx.scene.layout.*;
import javafx.scene.control.*;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;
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
    private static final String[] LANGUAGE_ICONS = {"java","python","javascript","cplusplus","csharp"};
    private static final java.util.Map<String, javafx.scene.image.Image> images=new java.util.HashMap<>();

    static javafx.scene.image.ImageView picture(String resource, double width){
        var image=images.computeIfAbsent(resource, key -> new javafx.scene.image.Image(
                Ui.class.getResource("/icons/"+key+".png").toExternalForm()));
        var view=new javafx.scene.image.ImageView(image);
        view.setSmooth(true);
        view.setPreserveRatio(true);
        view.setFitWidth(width);
        return view;
    }
    static javafx.scene.image.ImageView languageIcon(int course,double width){
        return picture(LANGUAGE_ICONS[course],course==2?width*.86:width);
    }


    static javafx.scene.shape.SVGPath glyph(String path){
        var shape=new javafx.scene.shape.SVGPath();
        shape.setContent(path);
        shape.getStyleClass().add("glyph");
        return shape;
    }

    static void themeIcon(Button button,App app){
        button.setId("themeToggle");
        button.setText("");
        var icon=glyph(app.dark?
            "M15 10A5 5 0 1 0 5 10A5 5 0 1 0 15 10 M10 0V2 M10 18V20 M0 10H2 M18 10H20 M3 3L4.5 4.5 M15.5 15.5L17 17 M3 17L4.5 15.5 M15.5 4.5L17 3":
            "M18.8 12.5A8.9 8.9 0 1 1 7.5 1.2A7.9 7.9 0 0 0 18.8 12.5Z");
        button.setGraphic(icon);
        String name=app.dark?app.text("Светлая тема","Light theme"):app.text("Тёмная тема","Dark theme");
        button.setAccessibleText(name);
        button.setTooltip(new Tooltip(name));
    }

    static Node navigationIcon(int index){
        return glyph(switch(index){
            case 5 -> "M6 5L1 10L6 15M14 5L19 10L14 15M12 2L8 18";
            case 0 -> "M2 8L10 1L18 8V18H12V12H8V18H2Z";
            case 1 -> "M10 5Q6 2 1 3V16Q6 15 10 18Q14 15 19 16V3Q14 2 10 5V18";
            case 2 -> "M4 2H16Q18 2 18 4V16Q18 18 16 18H4ZM1 6H6M1 10H6M1 14H6M9 7H14M9 11H13";
            default -> "M3 17V10M10 17V3M17 17V7M1 19H19";
        });
    }
    static HBox segments(int course,boolean[] solved){
        var track=new HBox(2);
        track.getStyleClass().add("segments");
        for(boolean complete:solved){
            var part=new Region();
            part.setPrefSize(1,5);
            part.setMinHeight(5);
            part.getStyleClass().add(complete?"done":"remaining");
            part.getStyleClass().add("color"+course);
            track.getChildren().add(expand(part));
        }
        return track;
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
