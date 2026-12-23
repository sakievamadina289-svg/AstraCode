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
    // Draw the small Java mark at display resolution so fine lines survive DPI scaling.
    private static Node javaCup(double width){
        var bounds=new javafx.scene.shape.Rectangle(32,32,javafx.scene.paint.Color.TRANSPARENT);
        var steam=new javafx.scene.shape.SVGPath();
        steam.setContent("M17.5 0.5 C21 6 5 7 14.8 15 C11 8.3 24 7.6 17.5 0.5Z "
            +"M24 6 C18 7.4 12 11 19.5 15.4 C16.6 11.5 20.7 9.4 24 6Z");
        steam.getStyleClass().add("javaSteam");
        var cup=new javafx.scene.shape.SVGPath();
        cup.setContent("M11 14.2 C-4 16.4 9 21.7 23.5 16.2 C13.2 17.6 3.5 16.7 11 14.2Z "
            +"M24 15.6 C31 11.5 34 21 23.5 22.6 C29 19.9 30 15.4 24 15.6Z "
            +"M9 19 C3 22.7 15 24 22.8 20.8 L20.7 19.4 C13 21 8 20.5 9 19Z "
            +"M10 23 C5 26.6 16.4 28.1 22.2 24.6 L19.8 23.2 C14.5 24.6 9 24.4 10 23Z "
            +"M7 24.5 C-4 26.2 0.5 30.6 16 30 C24 29.7 32 27 27 24.4 C30 28 2 29.6 4 26.7Z");
        cup.getStyleClass().add("javaCup");
        var icon=new Group(bounds,steam,cup);
        icon.getTransforms().add(new javafx.scene.transform.Scale(width/32,width/32));
        return new Group(icon);
    }

    static Node languageIcon(int course,double width){
        if(course==0)return javaCup(width);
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
