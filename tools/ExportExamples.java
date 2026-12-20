import kg.ecla.astra.model.Lesson;
import java.nio.file.*;
import java.util.List;

/** Export only the built-in examples for independent toolchain checks. */
class ExportExamples {
    public static void main(String[] args)throws Exception{
        for(int i=0;i<Lesson.TOTAL;i++){
            var lesson=new Lesson(i,true);
            if(!lesson.workshop())continue;
            for(int n=0;n<3;n++){
                var sample=lesson.lab(n);
                var folder=Files.createDirectories(Path.of("target","examples",""+i+"-"+n));
                String ext=List.of("java","py","js","cpp","cs").get(lesson.course());
                Files.writeString(folder.resolve("Main."+ext),sample.runnable());
                Files.writeString(folder.resolve("expected.txt"),sample.output());
            }
        }
    }
}
