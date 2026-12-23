package kg.ecla.astra.controller;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import kg.ecla.astra.App;
import static kg.ecla.astra.controller.Ui.*;

/** Numbers are graded. A learner compares their own explanation with a model. */
final class Reasoning {
    static VBox form(App app,String prompt,String[] rows,int[] expected,String model,Runnable retry,Runnable pass){
        return form(app,prompt,rows,java.util.Arrays.stream(expected).mapToObj(Integer::toString).toArray(String[]::new),
            model,app.text("Проверь эту строку. Что было в переменной до неё?","Check this line. What did the variable hold before it?"),retry,pass);
    }
    static VBox form(App app,String prompt,String[] rows,String[] expected,String model,String clue,Runnable retry,Runnable pass){
        var panel=box("card",label(prompt,"sub"));
        var fields=new TextField[rows.length];
        for(int i=0;i<rows.length;i++){
            var name=label(rows[i],"body");
            var field=new TextField();fields[i]=field;
            field.setMaxWidth(132);field.setId("value"+i);name.setLabelFor(field);
            panel.getChildren().add(row(expand(name),field));
        }
        var why=new TextField();why.setId("why");
        why.setPromptText(app.text("Объясни своими словами","Explain in your own words"));
        var answer=label("","body");
        var check=new Button(app.text("Сверить ответ","Compare answers"));check.setId("compare");
        check.getStyleClass().add("primary");
        check.setOnAction(e->{
            if(why.getText().isBlank()){why.requestFocus();return;}
            for(var f:fields)if(f.getText().isBlank()){f.requestFocus();return;}
            for(int i=0;i<fields.length;i++)if(!fields[i].getText().strip().equals(expected[i])){
                retry.run();fields[i].requestFocus();fields[i].selectAll();
                answer.setText(clue);
                Motion.answer(answer,false,app.motion);return;
            }
            for(var f:fields)f.setEditable(false);
            why.setEditable(false);
            answer.setText(app.text("Значения верны. Сравни свою мысль с примером. ","Values match. Compare your reasoning with this example. ")+model);
            Motion.answer(answer,true,app.motion);
            check.setText(app.text("Объяснение совпало","My reasoning matches"));
            var revisit=new Button(app.text("Нужно повторить","Review later"));
            revisit.setOnAction(event->{retry.run();revisit.setDisable(true);check.setDisable(true);
                panel.getChildren().add(label(app.text("Вернись к этому примеру после перерыва.","Try this example again after a break."),"muted"));});
            check.setOnAction(event->{revisit.setDisable(true);check.setDisable(true);pass.run();});
            panel.getChildren().add(revisit);
        });
        panel.getChildren().addAll(why,answer,check);
        return panel;
    }
}
