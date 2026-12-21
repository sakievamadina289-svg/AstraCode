package kg.ecla.astra.model;

import java.util.*;

/** Three calls exercise ordinary, boundary and empty inputs in one local execution. */
public record FinalLab(int course,boolean en) {
    private String t(String ru,String english){return en?english:ru;}
    private String by(String... options){return options[course];}
    public String title(){
        return en?by("Café loyalty","Study planner","Post analytics","Battery monitor","Team ranking"):
            by("Бонусы кафе","Планировщик занятий","Аналитика постов","Монитор батарей","Рейтинг команды");
    }
    public String goal(){
        return en?by("Award 2 stars per purchase of 10 or more. Return the total number of stars.",
            "Return the total minutes for sessions lasting at least 10 minutes. Ignore shorter sessions.",
            "Count posts with at least 10 likes. Return the count, not the sum.",
            "Each battery needs at least 10 units. Return the total charge needed to bring low batteries up to 10.",
            "Each player keeps only points above 10. Return the sum of these excess points."):
            by("За каждую покупку от 10 начисли 2 звезды. Верни общее число звёзд.",
            "Верни сумму минут за занятия длиной от 10 минут включительно. Пропусти более короткие занятия.",
            "Сколько постов набрали от 10 лайков включительно? Верни количество таких постов.",
            "Каждой батарее нужно минимум 10 единиц заряда. Верни, сколько всего единиц нужно добавить разряженным батареям до 10.",
            "Каждому игроку засчитываются только очки сверх 10. Верни сумму этих превышений.");
    }
    public String hint(){
        return en?by("Count qualifying purchases, then double the count.","Filter before summing. A session of exactly 10 counts.",
            "Filter the array, then read its length.","If n is below 10, add 10 minus n. Other batteries contribute zero.",
            "Keep values above 10. Subtract 10 from each before summing."):
            by("Сначала посчитай подходящие покупки. Удвой это количество.","Сначала отфильтруй минуты. Занятие ровно в 10 минут тоже подходит.",
            "Отбери подходящие элементы и узнай длину нового массива.","Если n меньше 10, добавь к сумме 10 минус n. Полная батарея ничего не добавляет.",
            "Оставь числа больше 10. Перед суммированием вычти 10 из каждого.");
    }
    public String solution(){
        return by("return a.stream().filter(n -> n >= 10).count() * 2;",
            "return sum(n for n in a if n >= 10)",
            "return a.filter(n => n >= 10).length;",
            "int total = 0;\n    for (int n : a) {\n        if (n < 10) total += 10 - n;\n    }\n    return total;",
            "return a.Where(n => n > 10).Sum(n => n - 10);");
    }
    public String starter(){
        return by("import java.util.*;\nclass Main {\n    static long solve(List<Integer> a) {\n        return 0;\n    }\n",
            "def solve(a):\n    return 0\n","function solve(a) {\n    return 0;\n}\n",
            "#include <iostream>\n#include <vector>\nint solve(std::vector<int> a) {\n    return 0;\n}\n",
            "using System;\nusing System.Linq;\nclass Program {\n    static int solve(int[] a) {\n        return 0;\n    }\n");
    }
    public String tested(String source){
        var run=new StringBuilder(source+"\n");
        run.append(by("public static void main(String[] args) {\n","\n","\n","int main() {\n","static void Main() {\n"));
        for(String values:inputs())
            run.append(by("System.out.println(solve(List.of("+values+")));",
                "print(solve(["+values+"]))","console.log(solve(["+values+"]));",
                "std::cout << solve({"+values+"}) << '\\n';",
                "Console.WriteLine(solve(new int[]{"+values+"}));")).append('\n');
        return run.append(by("}}","","","}","}}")).toString();
    }
    private List<String> inputs(){return List.of("4, 10, 16","10, 8, 2","");}
    public int passed(String text){
        var lines=text.strip().lines().toList();
        if(lines.size()>3)return 0;
        int score=0;
        for(int i=0;i<lines.size();i++)if(expected(i).equals(lines.get(i).strip()))score++;
        return score;
    }
    private String expected(int i){
        return new String[][]{{"4","2","0"},{"26","10","0"},{"2","1","0"},{"6","10","0"},{"6","0","0"}}[course][i];
    }
    public String report(String text){
        var lines=text.strip().lines().toList();
        var rows=new StringJoiner("\n");
        for(int i=0;i<3;i++){
            String actual=i<lines.size()?lines.get(i).strip():"—";
            boolean ok=actual.equals(expected(i));
            rows.add((ok?"✓  ":"×  ")+"["+inputs().get(i)+"] → "+actual+
                (ok?"":t("   ожидалось ","   expected ")+expected(i)));
        }
        if(lines.size()>3)rows.add(t("Убери лишний вывод.","Remove extra printed lines."));
        return rows.toString();
    }
}
