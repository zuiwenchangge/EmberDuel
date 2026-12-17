package com.it.zuiwen.ui;
import com.it.zuiwen.db.*;
import java.nio.file.*;
import java.sql.SQLException;
import static com.it.zuiwen.db.Accounts.Result.*;

public class RaidStoreIT {
    static SqliteAccounts testDb() throws Exception {
        Path dir=Files.createTempDirectory(Files.createDirectories(Path.of("build")),"raid-test-");
        var db=new SqliteAccounts(dir.resolve("test.db"));
        if(db.register("远征旅人","abc123".toCharArray(),"10000000000")!=REGISTERED
            || db.login("远征旅人","abc123".toCharArray())!=SUCCESS)throw new AssertionError();
        return db;
    }
    public static void main(String[] args)throws Exception{
        var db=testDb();
        var a=db.saves();
        assert a.readRaid()==null;
        a.writeRaid(0,new byte[]{7});
        var entry=a.readRaid();
        assert entry.revision()==1&&entry.payload()[0]==7;
        db.saves().writeRaid(1,new byte[]{9});
        for(int i=0;i<2;i++){
            try{a.writeRaid(i,new byte[]{8});throw new AssertionError();}
            catch(SQLException stale){assert "40001".equals(stale.getSQLState());}
        }
        assert a.readRaid().payload()[0]==9&&a.read().isEmpty();
        db.register("第二旅人","abc123".toCharArray(),"10000000001");
        assert db.login("第二旅人","abc123".toCharArray())==SUCCESS;
        assert db.saves().readRaid()==null;
        try{a.readRaid();throw new AssertionError();}
        catch(SQLException expired){assert "28000".equals(expired.getSQLState());}
        System.out.println("RaidStoreIT OK");
    }
}
