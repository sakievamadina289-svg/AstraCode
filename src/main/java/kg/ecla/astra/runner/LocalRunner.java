package kg.ecla.astra.runner;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** Runs only code explicitly approved by the local user. This is not a security sandbox. */
public final class LocalRunner {
    public enum State { OK, ERROR, MISSING, TIMEOUT, LIMIT, STOPPED, IO }
    public record Result(State state,String text,int exitCode){}
    public static final List<String> FILES=List.of("Main.java","main.py","main.js","main.cpp","Program.cs");
    public static final List<String> TOOLS=List.of("JDK 25","Python 3","Node.js","g++ (C++20)","C# (.NET Framework)");
    private final AtomicBoolean cancelled=new AtomicBoolean();
    private static final int LIMIT=64*1024;
    private volatile Process active;
    private final int seconds;
    public LocalRunner(){this(10);}
    LocalRunner(int seconds){this.seconds=seconds;}

    public void cancel(){
        cancelled.set(true);
        var process=active;
        if(process!=null)terminate(process);
    }
    private static void terminate(Process process){
        var children=process.descendants().toList();
        process.destroyForcibly();
        for(var child:children)if(child.isAlive())child.destroyForcibly();
    }
    private static Path find(String name,String... folders){
        List<String> paths=new ArrayList<>(Arrays.asList(folders));
        paths.addAll(Arrays.asList(System.getenv().getOrDefault("PATH","").split(File.pathSeparator)));
        for(String folder:paths){
            if(folder==null||folder.isBlank()||folder.toLowerCase(Locale.ROOT).contains("windowsapps"))continue;
            try{
                var dir=Path.of(folder.replace("\"",""));
                if(!dir.isAbsolute())continue;
                var exe=dir.resolve(name+".exe");
                if(Files.isRegularFile(exe))return exe;
            }catch(InvalidPathException ignored){}
        }
        return null;
    }
    public static Path tool(int language){
        return switch(language){
            case 0 -> {
                Path javac=find("javac",System.getenv("JAVA_HOME")+"\\bin",System.getProperty("java.home")+"\\bin");
                yield javac==null?null:javac.resolveSibling("java.exe");
            }
            case 1 -> find("python",System.getenv("LOCALAPPDATA")+"\\Programs\\Python\\Python313");
            case 2 -> find("node",System.getenv("ProgramFiles")+"\\nodejs");
            case 3 -> find("g++","C:\\msys64\\ucrt64\\bin","C:\\msys64\\mingw64\\bin");
            case 4 -> find("csc",System.getenv("SystemRoot")+"\\Microsoft.NET\\Framework64\\v4.0.30319");
            default -> throw new IllegalArgumentException();
        };
    }

    public Result run(int language,String code,String input){
        if(cancelled.get())return new Result(State.STOPPED,"",-1);
        Path tool=tool(language);
        if(tool==null||!Files.isRegularFile(tool))return new Result(State.MISSING,TOOLS.get(language),-1);
        Path dir=null;
        try{
            dir=Files.createTempDirectory("AstraCode-");
            String file=FILES.get(language);
            Files.writeString(dir.resolve(file),code,StandardCharsets.UTF_8);
            var exe=dir.resolve("exercise.exe").toString();
            String bin=tool.toString();
            List<String> compile=switch(language){
                case 3 -> List.of(bin,"-std=c++20","-fdiagnostics-color=never","-fmax-errors=6",file,"-o",exe);
                case 4 -> List.of(bin,"/nologo","/utf8output","/codepage:65001","/debug:full","/out:exercise.exe",file);
                default -> List.of();
            };
            String warnings="";
            if(!compile.isEmpty()){
                var build=execute(dir,compile,"",30,tool.getParent());
                if(build.state()!=State.OK)return build;
                warnings=build.text();
            }
            // Console encodings on .NET Framework default to a Windows code page.
            // Set both in a separate child before the student's entry point starts.
            if(language==4){
                Files.writeString(dir.resolve("UnicodeConsole.cs"),"""
                    using System;
                    using System.Text;
                    class UnicodeConsole {
                        static int Main() {
                            Console.InputEncoding = new UTF8Encoding(false);
                            Console.OutputEncoding = new UTF8Encoding(false);
                            try { return AppDomain.CurrentDomain.ExecuteAssembly("exercise.exe"); }
                            catch (Exception e) {
                                Console.Error.WriteLine(e.GetBaseException());
                                return 1;
                            }
                        }
                    }
                    """);
                var helper=execute(dir,List.of(bin,"/nologo","/utf8output","UnicodeConsole.cs"),"",30,tool.getParent());
                if(helper.state()!=State.OK)return helper;
                exe=dir.resolve("UnicodeConsole.exe").toString();
            }
            // JDK source-file mode compiles in memory and supports user-defined class names.
            var command=switch(language){
                case 0 -> List.of(bin,"-Xmx128m","-Dfile.encoding=UTF-8","-Dstdout.encoding=UTF-8",
                    "-Dstderr.encoding=UTF-8","-Duser.language=en",file);
                case 1 -> List.of(bin,"-I","-X","utf8","-u",file);
                case 2 -> List.of(bin,"--max-old-space-size=128",file);
                default -> List.of(exe);
            };
            var result=execute(dir,command,input,seconds,tool.getParent());
            return new Result(result.state(),warnings+result.text(),result.exitCode());
        }catch(IOException|SecurityException ex){
            return new Result(State.IO,"",-1);
        }catch(InterruptedException ex){
            Thread.currentThread().interrupt();
            return new Result(State.STOPPED,"",-1);
        }finally{
            if(dir!=null)clean(dir);
        }
    }
    private Result execute(Path dir,List<String> command,String input,int timeout,Path bin)throws IOException,InterruptedException{
        if(cancelled.get())return new Result(State.STOPPED,"",-1);
        var builder=new ProcessBuilder(command).directory(dir.toFile()).redirectErrorStream(true);
        var env=builder.environment();
        String path=env.getOrDefault("PATH","");
        env.keySet().removeIf(name->!Set.of("SYSTEMROOT","WINDIR","COMSPEC","PATHEXT","USERPROFILE","LOCALAPPDATA","APPDATA","SYSTEMDRIVE")
            .contains(name.toUpperCase(Locale.ROOT)));
        env.put("PATH",bin+File.pathSeparator+path);
        env.put("TMP",dir.toString());env.put("TEMP",dir.toString());env.put("LANG","C");
        Process p=builder.start();
        active=p;
        var data=new ByteArrayOutputStream();
        var overflow=new AtomicBoolean();
        try{
            if(cancelled.get()){terminate(p);return new Result(State.STOPPED,"",-1);}
            Thread.startVirtualThread(()->{
                try(OutputStream in=p.getOutputStream()){
                    in.write((input.isEmpty()||input.endsWith("\n")?input:input+"\n").getBytes(StandardCharsets.UTF_8));
                }catch(IOException ignored){/* The program can exit without reading input. */}
            });
            Thread reader=Thread.startVirtualThread(()->{
                try(InputStream out=p.getInputStream()){
                    byte[] buffer=new byte[4096];int n;
                    while((n=out.read(buffer))!=-1){
                        int remaining=LIMIT-data.size();
                        data.write(buffer,0,Math.min(remaining,n));
                        if(n>remaining){overflow.set(true);terminate(p);break;}
                    }
                }catch(IOException ignored){/* Closing a stopped process closes its pipe. */}
            });
            boolean ended=p.waitFor(timeout,TimeUnit.SECONDS);
            if(!ended)terminate(p);
            reader.join(1200);
            int exit=ended?p.exitValue():-1;
            State state=cancelled.get()?State.STOPPED:overflow.get()?State.LIMIT:!ended?State.TIMEOUT:exit==0?State.OK:State.ERROR;
            return new Result(state,data.toString(StandardCharsets.UTF_8).replace("\r\n","\n").replace(dir+File.separator,""),exit);
        }finally{
            if(p.isAlive())terminate(p);
            active=null;
        }
    }
    private static void clean(Path dir){
        // Do not traverse links or files outside this run's temporary directory.
        try(var files=Files.list(dir)){
            for(Path file:files.toList()){
                if(Files.isDirectory(file,LinkOption.NOFOLLOW_LINKS))continue;
                try{Files.deleteIfExists(file);}catch(IOException ignored){file.toFile().deleteOnExit();}
            }
        }catch(IOException ignored){}
        try{Files.deleteIfExists(dir);}catch(IOException ignored){}
    }
}
