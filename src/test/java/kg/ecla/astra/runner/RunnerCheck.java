package kg.ecla.astra.runner;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static kg.ecla.astra.runner.LocalRunner.*;
import kg.ecla.astra.model.Lesson;
import java.util.concurrent.*;

/** Explicit integration checks on Windows with all five developer tools installed. */
class RunnerCheck {
    @Test void allLanguagesAndStdin(){
        String[] programs={
            "public class Hello { public static void main(String[] a){ System.out.println(new java.util.Scanner(System.in).nextInt()+2); }}",
            "print(int(input()) + 2)",
            "console.log(Number(require('fs').readFileSync(0,'utf8')) + 2)",
            "#include <iostream>\nint main(){ int x; std::cin >> x; std::cout << x+2; }",
            "using System; class Program {static void Main(){Console.WriteLine(int.Parse(Console.ReadLine())+2);}}"
        };
        for(int i=0;i<5;i++){
            var r=new LocalRunner().run(i,programs[i],"40");
            assertEquals(State.OK,r.state(),i+" "+r);
            assertEquals("42",r.text().strip());
            var sample=new Lesson(Lesson.key(i,14),true).lab(1);
            var run=new LocalRunner().run(i,sample.runnable(),"");
            assertEquals(sample.output(),run.text().strip(),i+" "+run);
        }
    }
    @Test void russianConsole(){
        String[] programs={
            "class Main {public static void main(String[] a)throws Exception{System.out.println(new java.io.BufferedReader(new java.io.InputStreamReader(System.in)).readLine());}}",
            "print(input())",
            "console.log(require('fs').readFileSync(0,'utf8').trim())",
            "#include <iostream>\n#include <string>\nint main(){std::string s; std::getline(std::cin,s); std::cout<<s;}",
            "using System; class Program {static void Main(){Console.WriteLine(Console.ReadLine());}}"
        };
        for(int i=0;i<5;i++){
            var result=new LocalRunner().run(i,programs[i],"Привет, Нави");
            assertEquals("Привет, Нави",result.text().strip(),i+" "+result);
        }
    }
    @Test void diagnostics(){
        String[] broken={
            "class Main { public static void main(String[] a){\nSystem.out.println(1)\n}}",
            "x=0\nprint(2/x)",
            "let x=2;\nconsole.log(missing)",
            "int main(){\nreturn mystery;\n}",
            "class Program {static void Main(){\nint x = 4\n;bad();}}"
        };
        for(int i=0;i<5;i++){
            var r=new LocalRunner().run(i,broken[i],"");
            assertEquals(State.ERROR,r.state(),i+" "+r);
            var d=Diagnosis.explain(r,false);
            assertEquals(i==4?3:2,d.line(),i+" "+r);
            assertFalse(d.message().startsWith("Посмотри"),i+" "+r);
        }
    }
    @Test void stopTimeoutAndOutputLimit()throws Exception{
        assertEquals(State.TIMEOUT,new LocalRunner(1).run(1,"while True: pass","").state());
        assertEquals(State.LIMIT,new LocalRunner().run(1,"print('a'*120000)","").state());
        var execution=new LocalRunner();
        var future=CompletableFuture.supplyAsync(()->execution.run(1,"while True: pass",""));
        Thread.sleep(350);execution.cancel();
        assertEquals(State.STOPPED,future.get(5,TimeUnit.SECONDS).state());
        assertEquals("Привет",new LocalRunner().run(1,"print(input())","Привет").text().strip());
    }
}
