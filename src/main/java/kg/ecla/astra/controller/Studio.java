package kg.ecla.astra.controller;

import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import kg.ecla.astra.App;
import kg.ecla.astra.model.Lesson;
import kg.ecla.astra.runner.*;

import java.nio.file.*;
import java.io.IOException;
import java.util.*;
import static kg.ecla.astra.controller.Ui.*;
import static kg.ecla.astra.runner.LocalRunner.*;

/** A separate, in-memory draft for each language. All process I/O stays off the FX thread. */
final class Studio {
    private static final String[] START={
        "public class Main {\n    public static void main(String[] args) {\n        int score = 3;\n        score += 2;\n        System.out.println(score);\n    }\n}",
        "score = 3\nscore += 2\nprint(score)",
        "let score = 3;\nscore += 2;\nconsole.log(score);",
        "#include <iostream>\n\nint main() {\n    int score = 3;\n    score += 2;\n    std::cout << score;\n    return 0;\n}",
        "using System;\n\nclass Program {\n    static void Main() {\n        int score = 3;\n        score += 2;\n        Console.WriteLine(score);\n    }\n}"
    };
    private final App app;
    private final Runnable refresh;
    private final String[] drafts=START.clone(),inputs={"","","","",""};
    private final boolean[] dirty=new boolean[5];
    private final Result[] results=new Result[5];
    private int language;
    private boolean trusted;
    private LocalRunner current;
    private TextArea source,input,console;
    private Button run,stop,location;
    private Label note,status;
    private Navi navi;

    Studio(App app,Runnable refresh){this.app=app;this.refresh=refresh;}
    private String t(String ru,String en){return app.text(ru,en);}
    private Button btn(String text,String style,Runnable onClick){
        var b=new Button(text);b.getStyleClass().add(style);
        b.setOnAction(e->onClick.run());b.setMinWidth(Region.USE_PREF_SIZE);return b;
    }
    boolean example(int lang,String program){
        if(dirty[lang]&&!drafts[lang].equals(program)&&!confirm(app,t(
            "Заменить несохранённый код в редакторе примером?","Replace unsaved code with this example?")))return false;
        language=lang;drafts[lang]=program;inputs[lang]="";results[lang]=null;dirty[lang]=false;
        return true;
    }
    boolean unsaved(){
        for(boolean d:dirty)if(d)return true;
        return false;
    }
    void cancel(){
        var process=current;
        current=null;
        if(process!=null)process.cancel();
    }
    void clear(){
        cancel();
        Arrays.fill(drafts,"");Arrays.fill(inputs,"");Arrays.fill(results,null);Arrays.fill(dirty,false);
        trusted=false;
    }
    VBox view(){
        var select=new ComboBox<String>();
        select.getItems().setAll(Lesson.LANGUAGES);
        select.getSelectionModel().select(language);
        select.setId("studioLanguage");select.setPrefWidth(145);
        select.setOnAction(e->{language=select.getSelectionModel().getSelectedIndex();refresh.run();});
        var open=btn(t("Открыть","Open"),"outline",()->file(false));
        var save=btn(t("Сохранить как…","Save as…"),"outline",()->file(true));
        run=btn(t("Запустить","Run"),"primary",this::start);
        run.setId("runCode");run.setGraphic(glyph("M3 2L15 9L3 16Z"));
        run.setTooltip(new Tooltip("Ctrl + Enter"));
        stop=btn(t("Стоп","Stop"),"outline",()->{if(current!=null)current.cancel();});
        stop.setId("stopCode");
        var top=row(label(t("Редактор","Editor"),"heading"),select,gap(),open,save,stop,run);
        var caret=label("1 : 1","codeHead");
        var title=row(label(FILES.get(language),"codeHead"),gap(),caret);
        source=area("source",drafts[language],15);
        source.setAccessibleText(t("Код программы","Source code"));
        source.setWrapText(false);
        var numbers=new javafx.scene.text.Text();numbers.setTextOrigin(VPos.TOP);numbers.setWrappingWidth(32);
        numbers.getStyleClass().add("numbers");
        numbers.setManaged(false);numbers.setMouseTransparent(true);
        var gutter=new Pane(numbers);gutter.setMinWidth(42);gutter.setPrefWidth(42);
        var clip=new Rectangle(42,0);clip.heightProperty().bind(gutter.heightProperty());gutter.setClip(clip);
        numbers.translateYProperty().bind(source.scrollTopProperty().negate());
        Runnable renumber=()->{
            int count=1+(int)source.getText().chars().filter(c->c=='\n').count();
            var text=new StringBuilder();
            for(int i=1;i<=count;i++)text.append(i).append('\n');
            numbers.setText(text.toString());
        };
        source.textProperty().addListener((o,b,v)->{
            drafts[language]=v;dirty[language]=true;invalidate();renumber.run();
        });
        source.caretPositionProperty().addListener((o,b,v)->{
            int end=Math.min(source.getLength(),v.intValue());
            String prefix=source.getText(0,end);
            caret.setText((1+prefix.chars().filter(c->c=='\n').count())+" : "+(end-prefix.lastIndexOf('\n')));
        });
        source.addEventFilter(KeyEvent.KEY_PRESSED,e->{
            if(e.getCode()==KeyCode.TAB&&!e.isControlDown()&&!e.isShiftDown()){
                e.consume();source.replaceSelection("    ");
            }else if(e.getCode()==KeyCode.ENTER&&!e.isControlDown()&&!e.isShiftDown()){
                String before=source.getText(0,source.getSelection().getStart());
                String last=before.substring(before.lastIndexOf('\n')+1);
                String indent=last.substring(0,last.length()-last.stripLeading().length());
                if(last.stripTrailing().endsWith(language==1?":":"{"))indent+="    ";
                source.replaceSelection("\n"+indent);e.consume();
            }
        });
        var edit=new HBox(gutter,expand(source));VBox.setVgrow(edit,Priority.ALWAYS);
        var editor=box("editor",title,edit,row(label(TOOLS.get(language),"codeHead"),gap(),label("Ctrl + Enter","codeHead")));
        editor.getStyleClass().add("studioEditor");editor.setSpacing(5);editor.setMinWidth(325);
        input=area("stdin",inputs[language],2);input.setWrapText(true);
        input.setPromptText(t("До запуска, каждое значение с новой строки","Before running, one value per line"));
        input.textProperty().addListener((o,b,v)->{inputs[language]=v;invalidate();});
        console=area("console","",5);console.setEditable(false);console.setWrapText(true);
        console.setPromptText(t("Здесь появится вывод программы","Program output will appear here"));
        status=label("","muted");
        location=btn("","selected",this::jump);
        location.setId("errorLine");
        note=label("","body");note.setId("naviMessage");
        navi=new Navi(app.mark(),app.motion);navi.setPrefSize(90,75);navi.setMaxSize(90,75);
        var mentor=box("inset",row(navi,label("Navi","sub"),gap(),location),note);
        mentor.setSpacing(3);
        var sample=btn(t("Пример","Example"),"plain",()->{
            String demo=switch(language){
                case 0 -> "import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner input = new Scanner(System.in);\n        int x = input.nextInt();\n        System.out.println(x + 2);\n    }\n}";
                case 1 -> "x = int(input())\nprint(x + 2)";
                case 2 -> "const fs = require('fs');\nconst x = Number(fs.readFileSync(0, 'utf8'));\nconsole.log(x + 2);";
                case 3 -> "#include <iostream>\n\nint main() {\n    int x;\n    std::cin >> x;\n    std::cout << x + 2;\n    return 0;\n}";
                default -> "using System;\n\nclass Program {\n    static void Main() {\n        int x = int.Parse(Console.ReadLine());\n        Console.WriteLine(x + 2);\n    }\n}";
            };
            if(example(language,demo)){inputs[language]="40";refresh.run();}
        });
        sample.setId("inputExample");sample.disableProperty().bind(select.disableProperty());
        var right=box("card",row(label(t("Входные данные","Input"),"sub"),gap(),sample),input,
            row(label(t("Консоль","Console"),"sub"),gap(),status),console,mentor);
        right.setMinWidth(335);right.setSpacing(9);right.setPrefWidth(400);
        VBox.setVgrow(console,Priority.ALWAYS);
        var split=new HBox(16,expand(editor),right);
        right.prefWidthProperty().bind(split.widthProperty().multiply(.42));
        var view=box("frame",top,split,label(t("Локальный запуск   ·   Только свой код   ·   Черновики хранятся до выхода",
            "Local execution   ·   Trusted code only   ·   Drafts last until sign out"),"muted"));
        view.setMaxWidth(1400);view.setSpacing(12);
        view.addEventFilter(KeyEvent.KEY_PRESSED,e->{
            if(e.isControlDown()&&e.getCode()==KeyCode.ENTER){e.consume();run.fire();}
        });
        select.disableProperty().bind(stop.disableProperty().not());
        open.disableProperty().bind(select.disableProperty());
        showResult();
        renumber.run();
        return view;
    }
    private TextArea area(String id,String text,int rows){
        var area=new TextArea(text);area.setId(id);area.setPrefRowCount(rows);area.setMinWidth(0);
        area.setTextFormatter(new TextFormatter<String>(c->c.getControlNewText().length()<=131072?c:null));
        return area;
    }
    private void invalidate(){
        if(results[language]!=null){results[language]=null;showResult();}
    }
    private void showResult(){
        boolean busy=current!=null;
        stop.setDisable(!busy);run.setDisable(busy);
        source.setEditable(!busy);input.setEditable(!busy);
        var r=results[language];
        var d=r==null?null:Diagnosis.explain(r,app.english);
        console.setText(r==null?"":r.text());console.positionCaret(0);
        status.setText(busy?t("Запуск…","Running…"):r==null?"":switch(r.state()){
            case OK->t("Готово","Finished");
            case STOPPED->t("Остановлено","Stopped");
            case TIMEOUT,LIMIT->t("Лимит","Limit");
            default->t("Ошибка","Error");
        });
        boolean hasLine=d!=null&&d.line()>0&&d.line()<=source.getParagraphs().size();
        location.setVisible(hasLine);location.setManaged(hasLine);
        if(hasLine)location.setText(t("Строка ","Line ")+d.line()+" ↗");
        note.setText(d!=null?d.message():busy?t("Проверяю программу…","Running your program…"):
            t("Попробуй предсказать результат. После запуска я помогу разобраться с ошибками.",
              "Predict the result first. After you run the program, I can help explain errors."));
    }
    private void jump(){
        int line=Diagnosis.explain(results[language],app.english).line();
        int start=0;
        for(int i=1;i<line;i++)start+=source.getParagraphs().get(i-1).length()+1;
        source.requestFocus();source.selectRange(start,start+source.getParagraphs().get(line-1).length());
    }
    private void start(){
        if(current!=null)return;
        if(source.getText().isBlank()){note.setText(t("Сначала напиши код.","Write some code first."));return;}
        if(!trusted){
            trusted=confirm(app,t("Запускай только свой или проверенный код. Программа работает с твоими правами Windows и может читать или менять файлы и обращаться к сети. Продолжить?",
                "Run only code you trust. Programs have your Windows permissions and can read or modify files and access the network. Continue?"));
            if(!trusted)return;
        }
        int index=language;
        String code=drafts[index],stdin=inputs[index];
        var job=new LocalRunner();current=job;results[index]=null;showResult();
        Thread.startVirtualThread(()->{
            Result value;
            try{value=job.run(index,code,stdin);}
            catch(RuntimeException ex){value=new Result(State.IO,"",-1);}
            Result finished=value;
            Platform.runLater(()->{
                if(current!=job)return;
                current=null;results[index]=finished;showResult();
                if(finished.state()==State.OK)navi.celebrate();
            });
        });
    }
    private void file(boolean save){
        var picker=new FileChooser();
        String ext=FILES.get(language).substring(FILES.get(language).lastIndexOf('.'));
        picker.getExtensionFilters().add(new FileChooser.ExtensionFilter(Lesson.LANGUAGES.get(language),"*"+ext));
        if(save)picker.setInitialFileName(FILES.get(language));
        var f=save?picker.showSaveDialog(app.window()):picker.showOpenDialog(app.window());
        if(f==null)return;
        try{
            if(!f.getName().toLowerCase(Locale.ROOT).endsWith(ext))throw new IOException();
            if(save){
                Files.writeString(f.toPath(),source.getText());dirty[language]=false;
                note.setText(t("Файл сохранён.","File saved."));
            }else{
                if(Files.size(f.toPath())>131072)throw new IOException();
                var text=Files.readString(f.toPath());
                if(example(language,text)){trusted=false;refresh.run();}
            }
        }catch(IOException ex){app.error(t("Проверь доступ к файлу, расширение и размер до 128 КиБ. Нужна кодировка UTF-8.",
                "Check file access and extension. Use UTF-8 files up to 128 KiB."));}
    }
}
