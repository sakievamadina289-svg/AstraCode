package kg.ecla.astra.model;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public record Recall(String question,String answer,String other,String reason){
    private static final List<String[]> ITEMS=load();
    private static List<String[]> load(){
        try(var reader=new BufferedReader(new InputStreamReader(
            Objects.requireNonNull(Recall.class.getResourceAsStream("/recall.txt")),StandardCharsets.UTF_8))){
            return reader.lines().map(s->s.split("\\|",-1)).toList();
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    public static Recall forUnit(Lesson l){
        int topic=l.topic();
        int index=topic<24?topic:topic>=28?topic-4:28+4*l.course()+topic-24;
        var row=ITEMS.get(index);
        int start=l.en()?4:0;
        return new Recall(row[start],row[start+1],row[start+2],row[start+3]);
    }
}
