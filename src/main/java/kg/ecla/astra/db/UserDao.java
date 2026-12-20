package kg.ecla.astra.db;

import java.util.Arrays;
import java.time.Clock;
import kg.ecla.astra.security.Vault;

public final class UserDao {
    private final Database db;
    private final Clock clock;
    public record Session(String name,int goal,boolean dark,boolean english,Vault vault){}
    public static final class Locked extends Exception {
        public final long seconds;
        Locked(long ms){seconds=(ms+999)/1000;}
    }
    public UserDao(Database db, Clock clock){this.db=db;this.clock=clock;}
    public boolean exists() throws Exception {
        try(var c=db.open();var p=c.prepareStatement("SELECT id FROM users");var r=p.executeQuery()){return r.next();}
    }
    public Session register(String name,char[] password,boolean dark,boolean en) throws Exception {
        try {
            if(name.isBlank()||name.length()>32||password.length<8)throw new IllegalArgumentException();
            String salt=Vault.salt();
            try(var c=db.open();var p=c.prepareStatement("INSERT INTO users(id,name,verifier,key_salt,dark,english) VALUES(1,?,?,?,?,?)")){
                p.setString(1,name);p.setString(2,Vault.verifier(password));p.setString(3,salt);
                p.setBoolean(4,dark);p.setBoolean(5,en);p.executeUpdate();
            }
            return new Session(name,3,dark,en,new Vault(password,salt));
        } finally {Arrays.fill(password,'\0');}
    }
    public Session login(String name,char[] password) throws Exception {
        try(var c=db.open();var p=c.prepareStatement("SELECT * FROM users WHERE id=1");var r=p.executeQuery()){
            if(!r.next())return null;
            long wait=r.getLong("locked_until")-clock.millis();
            if(wait>0)throw new Locked(wait);
            boolean valid=Vault.matches(password,r.getString("verifier"))&&name.equals(r.getString("name"));
            int failures=valid?0:r.getInt("failures")+1;
            try(var update=c.prepareStatement("UPDATE users SET failures=?,locked_until=? WHERE id=1")){
                update.setInt(1,failures%5);
                update.setLong(2,failures==5?clock.millis()+30000:0);
                update.executeUpdate();
            }
            if(failures==5)throw new Locked(30000);
            if(!valid)return null;
            return new Session(name,r.getInt("goal"),r.getBoolean("dark"),r.getBoolean("english"),new Vault(password,r.getString("key_salt")));
        } finally {Arrays.fill(password,'\0');}
    }
    public void preferences(int goal,boolean dark,boolean en)throws Exception {
        try(var c=db.open();var p=c.prepareStatement("UPDATE users SET goal=?,dark=?,english=? WHERE id=1")){
            p.setInt(1,goal);p.setBoolean(2,dark);p.setBoolean(3,en);p.executeUpdate();
        }
    }
}
