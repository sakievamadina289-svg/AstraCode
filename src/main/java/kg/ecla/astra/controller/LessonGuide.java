package kg.ecla.astra.controller;

import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import kg.ecla.astra.model.Walkthrough;
import static kg.ecla.astra.controller.Ui.*;

/** One explanation per execution step, in the same order as TracePlayer. */
final class LessonGuide {
    private final Walkthrough walk;
    private final VBox editor,panel,quiz;
    private final Runnable experiment;
    private final java.util.function.IntConsumer remember;
    private int position=-1;
    LessonGuide(Walkthrough walk,VBox editor,VBox panel,VBox quiz,Runnable experiment,java.util.function.IntConsumer remember){
        this.remember=remember;
        this.walk=walk;this.editor=editor;this.panel=panel;this.quiz=quiz;this.experiment=experiment;
    }
    private String t(String ru,String en){return walk.lesson().en()?en:ru;}
    private String explanation(int index){
        var l=walk.lesson();
        if(l.topic()==0){
            if(index==0)return t("У игрока 3 очка. Дадим этому числу имя score. Теперь программа может найти счёт по имени и изменить его.",
                "The player has 3 points. We name this value score so the program can find it and change it.");
            if(index==1)return t("Игрок получил ещё 2 очка. Знак += означает «прибавь и сохрани». В score теперь 5 вместо 3.",
                "The player earns 2 points. The += operator adds them and saves the result. Now score holds 5 instead of 3.");
            return t("Команда вывода показывает текущее значение score. На экране увидим 5. Сам счёт при этом не меняется.",
                "Print the current value of score. We see 5 on the screen. Printing leaves the score unchanged.");
        }
        if(l.topic()==1&&index==1)return t("Проверяем, больше ли 5, чем 3. Да, поэтому программа применит скидку. При равной цене скидки бы не было.",
            "Is 5 greater than 3? Yes, so the discount applies. Equal values would not qualify.");
        if(l.topic()==3&&index==0){
            String command=java.util.List.of("System.out.println","print","console.log","std::cout","Console.WriteLine").get(l.course());
            return t("Команда "+command+" выводит текст на экран. Кавычки отмечают начало и конец текста. Сами кавычки на экране не появятся.",
                command+" displays text on the screen. Quotes mark the start and end of the text. The quotes themselves do not appear.");
        }
        return walk.explain(index);
    }
    void show(int index){
        int size=walk.steps().size();
        var step=walk.steps().get(index);
        boolean last=index==size-1;
        var active=editor.lookup("#sourceRow"+step.line());
        for(Node line:editor.lookupAll(".guideLine"))line.getStyleClass().remove("guideLine");
        if(active!=null)active.getStyleClass().add("guideLine");
        var title=label(t("Строка ","Line ")+(step.line()+1),"sub");
        var status=label(t("Шаг ","Step ")+(index+1)+" / "+size,"muted");
        var body=label(explanation(index),"body");body.setId("stepExplanation");
        String detail=last?walk.output():step.detail();
        if(!last&&walk.lesson().topic()==3)detail="\""+walk.output()+"\"  →  "+walk.output();
        if(walk.lesson().topic()==0&&index==1)detail="score = 3 + 2  →  5";
        var value=label((last?t("Вывод   ","Output   "):"")+detail,"guideValue");
        var text=new VBox(12,body);
        if(!detail.isBlank()&&!detail.equals(body.getText()))text.getChildren().add(value);
        if(index==0&&walk.lesson().topic()==0)text.getChildren().add(label(
            t("До запуска подумай, каким станет score после второй строки. Почему?",
              "Before running, predict score after line two. Why?"),"inset"));
        var back=new Button("←");back.setId("guideBack");back.getStyleClass().add("outline");
        back.setAccessibleText(t("Предыдущий шаг","Previous step"));back.setDisable(index==0);
        back.setOnAction(e->show(index-1));
        var next=new Button(last?t("Попробовать  →","Try it  →"):t("Следующий шаг  →","Next step  →"));
        next.setId("guideNext");next.getStyleClass().add("primary");
        next.setOnAction(e->{if(last)experiment.run();else show(index+1);});
        panel.getChildren().setAll(row(title,gap(),status),text,row(back,expand(next)));
        if(last){
            if(walk.lesson().workshop()&&walk.lesson().topic()!=3){
                var explanation=label(walk.lesson().lab(0).theory(),"body");
                var recap=new TitledPane(t("Главная идея","Key idea"),explanation);
                recap.setExpanded(false);
                panel.getChildren().add(recap);
            }
            var review=new Button(t("Проверить понимание","Quick check"));
            review.getStyleClass().add("plain");
            review.setOnAction(e->{
                panel.getChildren().set(panel.getChildren().indexOf(review),quiz);
                Motion.reveal(quiz,true);
            });
            panel.getChildren().add(expand(review));
        }
        if(position!=-1){
            Motion.page(text,index-position,true);
            if(active!=null)Motion.number(active,index-position);
        }
        position=index;
        remember.accept(index);
    }
}
