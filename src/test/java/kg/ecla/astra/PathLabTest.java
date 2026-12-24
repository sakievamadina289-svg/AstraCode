package kg.ecla.astra;
import kg.ecla.astra.model.*;
import kg.ecla.astra.runner.LocalRunner;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.*;
class PathLabTest {
    @Test void coverage(){
        for(int c=0;c<5;c++)for(int i=0;i<PathLab.SIZE;i++){
            var p=new PathLab(c,i,false);var en=new PathLab(c,i,true);
            assertEquals(p.example(),en.example());
            assertFalse(p.goal.isBlank());
            assertTrue(p.probes().stream().map(p::answer).distinct().count()>1,p.title);
            if(i%4==2)assertNotEquals(p.example(),p.broken(),p.title);
            if(i%4==1)assertTrue(p.example().lines().count()>=3,p.title);
        }
    }
    @Test void realPrograms(){
        org.junit.jupiter.api.Assumptions.assumeTrue(Boolean.getBoolean("lab.execute"));
        for(int c=0;c<5;c++){
            var methods=new StringBuilder();var calls=new StringBuilder();var want=new ArrayList<Integer>();
            var first=new PathLab(c,0,false);
            for(int i=0;i<48;i++){
                var lab=new PathLab(c,i,true);
                String name="lab"+i;
                methods.append(lab.definition(lab.example(),name));
                for(int n:lab.probes()){calls.append(lab.call(name,n));want.add(lab.answer(n));}
            }
            String extra=new PathLab(c,28,true).helpers()+"\n"+new PathLab(c,36,true).helpers()+"\n";
            var r=new LocalRunner().run(c,first.wrap(methods.toString(),calls.toString(),extra),"");
            assertEquals(LocalRunner.State.OK,r.state(),r.text());
            var lines=r.text().strip().lines().toList();
            assertEquals(want.size(),lines.size(),r.text().substring(0,Math.min(350,r.text().length())));
            for(int n=0;n<lines.size();n++)assertEquals(""+want.get(n),lines.get(n),"course "+c+" line "+n);
        }
    }
}
