package kg.ecla.astra.model;

import java.util.*;
import java.util.regex.Pattern;

/** A prompt for reflection, never a correctness grade. No learner text is persisted. */
public final class Explanation {
    private static final Pattern WORD=Pattern.compile("[\\p{L}\\d_]+");
    private static final Pattern CAUSE=Pattern.compile("(?iu)потому|поэтому|если|значит|сначала|меня|прибав|остал|сохран|так как|после|кажд|из-за|because|therefore|\\bif\\b|changes|after|first|since|each|then|[+*/%<>=]");
    private static Set<String> words(String text){
        var set=new HashSet<String>();
        var matches=WORD.matcher(text.toLowerCase(Locale.ROOT));
        while(matches.find()){
            String w=matches.group();
            if(w.length()>3)set.add(w.substring(0,Math.min(w.length(),5)));
        }
        return set;
    }
    public static String ask(String text,String example,boolean en){
        if(WORD.matcher(text).results().count()<3)
            return en?"You gave a short answer. Which step caused the result?":"Пока ответ короткий. Какой шаг привёл к этому результату?";
        if(!CAUSE.matcher(text).find())return en?"Can you link the input to the result using “because”?":"Как связать исходные данные и результат словами «потому что»?";
        var shared=words(text);shared.retainAll(words(example));
        if(shared.isEmpty())return en?"You described a cause. Which part of the example matches your explanation?":"Ты описываешь причину. Какой фрагмент примера соответствует твоей мысли?";
        return en?"Test your reasoning. Which change to the input would change the outcome?":"Проверь свою мысль. При каком изменении входных данных результат станет другим?";
    }
}
