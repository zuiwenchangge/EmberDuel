package com.it.zuiwen.ui;

import com.it.zuiwen.db.*;
import java.nio.file.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.SaveTest.act;
import static com.it.zuiwen.db.SaveStore.Slot.*;
import static com.it.zuiwen.db.Accounts.Result.*;

public final class LocalIT {
    private static final String NAME="离线旅人";
    private static final String PHONE="10000000000";
    private static final String PASS="abc123";
    private static void start(boolean first)throws Exception{
        ui=new GamePanel();ui.reduced=true;
        check(ui.screen==REGISTER&&ui.local);
        if(first){
            check(!Files.exists(DbSettings.SQLITE));snap("local-register",960);
            ui.name.setText(NAME);ui.pass.setText(PASS);ui.again.setText(PASS);ui.phone.setText(PHONE);
            ui.submit();awaitForm(ui);
            if(ui.screen!=LOGIN)throw new AssertionError(ui.message);
            check(Files.size(DbSettings.SQLITE)>0);
            act(16);snap("local-settings",960);act(77);check(ui.local&&ui.screen==LOGIN);
        }else{
            act(7);
        }
        ui.name.setText(NAME);ui.pass.setText(PASS);ui.code.setText(ui.codeText);
        ui.submit();awaitForm(ui);
        check(ui.screen==HOME);
        if(first){
            act(11);
            check(ui.screen==JOBS);
            act(45);for(int i=0;i<20;i++)act(i<6?21:i<16?23:25);
            act(12);act(92);act(93);act(5);act(35);act(1);
            check(ui.d.round==2&&ui.d.effects.rounds()==1);
            act(4);act(64);act(63);act(66);act(5);act(1);
            check(ui.screen==WIN&&ui.d.wins==1);
            check(ui.journal.unlocked().contains(Career.Badge.FIRST));
            act(10);act(80);check(ui.screen==SHOP);
            act(81);check(ui.d.gold==9&&ui.d.sold==1);
            act(5);act(68);snap("local-leaderboard",960);
        }else{
            act(64);if(ui.screen!=SAVES)throw new AssertionError(ui.message);
            snap("local-resume",960);
            var page=ui.journal.career(0,0);
            check(page.rank()==1&&page.battles()==1&&page.earned().size()==1);
            check(ui.journal.load(AUTO).duel.gold==9&&ui.journal.load(AUTO).duel.sold==1);
            check(ui.journal.load(AUTO).floor()==2&&ui.journal.load(MANUAL).duel.round==2);
            act(60);check(ui.d.round==2&&ui.screen==PLAY);
            check(ui.d.kit.style()==Loadout.Style.BLAZE&&ui.d.effects.rounds()==1);
            act(1);
            check(ui.screen==WIN&&ui.journal.career(0,0).battles()==1);
            var db=new SqliteAccounts(DbSettings.SQLITE);
            check(db.register(NAME,PASS.toCharArray(),PHONE)==DUPLICATE);
            check(db.lookup(NAME)==FOUND);
            check(db.verifyPhone(NAME,"12345678901")==WRONG_PHONE);
            check(db.reset(NAME,PHONE,"new123".toCharArray())==Accounts.Result.RESET);
            check(db.login(NAME,PASS.toCharArray())==WRONG_PASSWORD);
            check(db.login(NAME,"new123".toCharArray())==SUCCESS);
            var stale=new Journal(db.saves(),NAME);stale.refresh(true);
            act(10);
            try{stale.write(AUTO,SaveGame.capture(SaveTest.sample(NAME,7)));throw new AssertionError();}
            catch(java.sql.SQLException expected){check("40001".equals(expected.getSQLState()));}
            check(db.register("本地新玩家",PASS.toCharArray(),PHONE)==REGISTERED);
            check(db.login("本地新玩家",PASS.toCharArray())==SUCCESS);
            check(db.saves().read().isEmpty()&&db.saves().career(0,0).battles()==0);
        }
        check(!Files.exists(DbSettings.FILE));
    }
    public static void main(String[] args)throws Exception{
        if(!DbSettings.HOME.toString().contains("local-it-"))throw new IllegalArgumentException("Use isolated test storage");
        SwingUtilities.invokeAndWait(()->{try{start(args[0].equals("write"));}catch(Exception e){throw new RuntimeException(e);}});
        System.out.println("PASS independent SQLite "+args[0]+" on "+System.getProperty("java.version"));
    }
}
