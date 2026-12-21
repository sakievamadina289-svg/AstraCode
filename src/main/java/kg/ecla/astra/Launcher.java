package kg.ecla.astra;
public final class Launcher {
    public static void main(String[] args){
        if(args.length==1&&args[0].equals("--lesson-reminder")){
            try{new GmailReminder(java.nio.file.Path.of(System.getProperty("user.home"),".astracode")).runDue();}
            catch(Exception failure){System.exit(1);}
            return;
        }
        App.main(args);
    }
}
