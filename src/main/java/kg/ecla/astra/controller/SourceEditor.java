package kg.ecla.astra.controller;

import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.util.Duration;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.*;
import org.fxmisc.richtext.model.StyleSpansBuilder;
import kg.ecla.astra.editor.LanguageSupport;
import java.util.*;

/** Highlighting is separate from plain text, so copied and executed code stays unchanged. */
final class SourceEditor extends StackPane {
    final CodeArea area=new CodeArea();
    private final LanguageSupport support;
    private final int language;
    private final boolean en;
    private final VBox menu=new VBox(1);
    private final PauseTransition paintDelay=new PauseTransition(Duration.millis(50));
    private final PauseTransition suggestDelay=new PauseTransition(Duration.millis(75));
    private LanguageSupport.Suggestions options;
    private int selected;
    private static final int ROWS=6;
    private static final String LEFT="([{\"'",RIGHT=")]}\"'";

    SourceEditor(String source,int language,boolean english){
        support=new LanguageSupport(language);
        this.language=language;en=english;
        setMinWidth(0);setPrefHeight(355);setMinHeight(285);
        area.setId("source");area.setWrapText(false);
        area.setParagraphGraphicFactory(LineNumberFactory.get(area));
        area.replaceText(source);area.moveTo(0);area.getUndoManager().forgetHistory();
        menu.setManaged(false);menu.setVisible(false);menu.setId("suggestions");
        menu.getStyleClass().add("suggestions");
        getChildren().addAll(new VirtualizedScrollPane<>(area),menu);
        paintDelay.setOnFinished(e->highlight());
        suggestDelay.setOnFinished(e->{if(area.isFocused())suggest(false);});
        area.textProperty().addListener((o,b,v)->{hide();paintDelay.playFromStart();});
        area.focusedProperty().addListener((o,b,v)->{if(!v)hide();});
        area.editableProperty().addListener((o,b,v)->hide());
        area.addEventFilter(MouseEvent.MOUSE_PRESSED,e->hide());
        area.addEventFilter(ScrollEvent.SCROLL,e->hide());
        area.addEventFilter(KeyEvent.KEY_PRESSED,this::pressed);
        area.addEventFilter(KeyEvent.KEY_TYPED,this::typed);
        area.caretBoundsProperty().addListener((o,b,v)->{if(menu.isVisible())position();});
        sceneProperty().addListener((o,b,v)->{if(v==null){hide();paintDelay.stop();}});
        highlight();
    }
    private void highlight(){
        String source=area.getText();
        if(source.isEmpty())return;
        var builder=new StyleSpansBuilder<Collection<String>>();
        int last=0;
        for(var token:support.scan(source)){
            if(last<token.start())builder.add(List.of(),token.start()-last);
            builder.add(List.of("tok-"+token.style()),token.end()-token.start());
            last=token.end();
        }
        if(last<source.length())builder.add(List.of(),source.length()-last);
        area.setStyleSpans(0,builder.create());
    }
    private void hide(){menu.setVisible(false);suggestDelay.stop();}
    private void suggest(boolean manual){
        hide();
        if(!area.isEditable()||!area.getSelectedText().isEmpty())return;
        options=support.suggest(area.getText(),area.getCaretPosition(),manual);
        if(options.items().isEmpty())return;
        selected=0;
        redraw();
    }
    private void position(){
        var bounds=area.getCaretBounds().orElse(null);
        if(bounds==null){menu.setVisible(false);return;}
        var p=screenToLocal(bounds.getMinX(),bounds.getMaxY());
        if(p==null)return;
        double w=Math.min(340,getWidth()-8),h=menu.prefHeight(w);
        double y=p.getY()+3;
        if(y+h>getHeight()&&p.getY()>h+24)y=p.getY()-h-24;
        menu.resizeRelocate(Math.max(3,Math.min(p.getX(),getWidth()-w-3)),
            Math.max(0,Math.min(y,getHeight()-h)),w,h);
        menu.setVisible(true);
    }
    private String kind(String name){
        return en?name:switch(name){
            case "snippet"->"шаблон";case "local"->"в файле";case "type"->"тип";
            case "function"->"функция";case "method"->"метод";case "field"->"поле";
            case "keyword"->"ключевое слово";default->"значение";
        };
    }
    private void redraw(){
        menu.getChildren().clear();
        int start=Math.max(0,selected-ROWS+1);
        for(int i=start;i<Math.min(options.items().size(),start+ROWS);i++){
            int index=i;
            var item=options.items().get(i);
            var badge=new Label(switch(item.kind()){
                case "snippet"->"{}";case "function","method"->"ƒ";case "local"->"x";case "type"->"T";default->"◇";
            });
            badge.getStyleClass().add("badge");
            var title=new Label(item.name()+(item.template().equals(item.name()+"(|)")?"()":""));
            title.getStyleClass().add("completionText");title.setMinWidth(0);
            var detail=new Label(kind(item.kind()));detail.setMinWidth(Region.USE_PREF_SIZE);
            detail.getStyleClass().add("completionType");
            var row=new HBox(8,badge,title,Ui.gap(),detail);
            row.getStyleClass().add(i==selected?"choiceActive":"choiceItem");
            row.setAlignment(Pos.CENTER_LEFT);
            row.setOnMousePressed(e->{e.consume();selected=index;insert();});
            menu.getChildren().add(row);
        }
        menu.applyCss();position();
    }
    private void insert(){
        var item=options.items().get(selected);
        String code=area.getText();
        int start=options.start(),end=options.end();
        String before=code.substring(0,start);
        String line=before.substring(before.lastIndexOf('\n')+1);
        String indent=line.substring(0,line.length()-line.stripLeading().length());
        String text=item.template().replace("\n","\n"+indent);
        if(end<code.length()&&code.charAt(end)=='('&&text.startsWith(item.name()+"("))text=item.name();
        int offset=text.indexOf('|');
        if(offset<0)offset=text.length();
        hide();
        area.replaceText(start,end,text.replace("|",""));
        area.moveTo(start+offset);area.requestFollowCaret();
    }
    private void pressed(KeyEvent e){
        if(!area.isEditable())return;
        var key=e.getCode();
        if(key==KeyCode.SPACE&&e.isControlDown()){
            e.consume();suggest(true);return;
        }
        if(menu.isVisible()){
            if(key==KeyCode.DOWN||key==KeyCode.UP){
                selected=Math.floorMod(selected+(key==KeyCode.DOWN?1:-1),options.items().size());
                e.consume();redraw();return;
            }
            if(key==KeyCode.ESCAPE){hide();e.consume();return;}
            if((key==KeyCode.ENTER||key==KeyCode.TAB)&&!e.isControlDown()&&!e.isShiftDown()){
                e.consume();insert();return;
            }
            if(key.isNavigationKey()||key==KeyCode.HOME||key==KeyCode.END||e.isControlDown())hide();
        }
        if(e.isControlDown()||e.isAltDown()||e.isMetaDown())return;
        int at=area.getSelection().getStart();
        String text=area.getText();
        if(key==KeyCode.BACK_SPACE&&at>0&&at<text.length()&&area.getSelectedText().isEmpty()){
            int i=LEFT.indexOf(text.charAt(at-1));
            if(i>=0&&RIGHT.charAt(i)==text.charAt(at)){e.consume();area.replaceText(at-1,at+1,"");}
            else queue();
        }else if(key==KeyCode.TAB){
            e.consume();
            if(!e.isShiftDown()&&!area.getSelectedText().contains("\n"))area.replaceSelection("    ");
            else{
                int start=text.lastIndexOf('\n',at-1)+1;
                int end=area.getSelection().getEnd();
                String segment=text.substring(start,end);
                String replacement=e.isShiftDown()?segment.replaceAll("(?m)^(?: {1,4}|\\t)",""):
                    segment.replaceAll("(?m)^","    ");
                area.replaceText(start,end,replacement);
                if(end>at)area.selectRange(start,start+replacement.length());
            }
            area.requestFollowCaret();
        }else if(key==KeyCode.ENTER&&!e.isShiftDown()){
            String line=text.substring(text.lastIndexOf('\n',at-1)+1,at);
            String indent=line.substring(0,line.length()-line.stripLeading().length());
            boolean deeper=line.stripTrailing().endsWith(language==1?":":"{");
            String next="\n"+indent+(deeper?"    ":"");
            boolean block=deeper&&text.startsWith("}",at);
            area.replaceSelection(next+(block?"\n"+indent:""));area.moveTo(at+next.length());
            area.requestFollowCaret();e.consume();
        }
    }
    private void queue(){
        javafx.application.Platform.runLater(()->{if(area.isFocused()&&getScene()!=null)suggestDelay.playFromStart();});
    }
    private void typed(KeyEvent e){
        if(!area.isEditable()||e.isControlDown()||e.isMetaDown()||e.getCharacter().length()!=1)return;
        char c=e.getCharacter().charAt(0);
        if(Character.isLetterOrDigit(c)||"_$.:".indexOf(c)>=0){queue();return;}
        int i=LEFT.indexOf(c);
        if(i<0&&RIGHT.indexOf(c)<0)return;
        int at=area.getSelection().getStart();
        String text=area.getText(),selection=area.getSelectedText();
        if(RIGHT.indexOf(c)>=0&&selection.isEmpty()&&at<text.length()&&text.charAt(at)==c){
            area.moveTo(at+1);e.consume();hide();return;
        }
        if(i<0||support.inText(text,at,support.scan(text)))return;
        if(selection.isEmpty()&&at<text.length()&&Character.isLetterOrDigit(text.charAt(at)))return;
        e.consume();
        area.replaceSelection(c+selection+RIGHT.charAt(i));
        area.selectRange(at+1,at+1+selection.length());area.requestFollowCaret();
    }
}
