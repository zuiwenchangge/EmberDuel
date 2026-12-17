package com.it.zuiwen.ui;

import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import com.it.zuiwen.db.*;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.db.Accounts.Result.*;
import static com.it.zuiwen.db.SaveStore.Slot.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;

/** 仅在隔离的本地 MySQL 实例上分两个 JVM 执行。 */
public class SaveIT {
    public static void main(String[] args)throws Exception{
        int port=Integer.parseInt(System.getenv("EMBER_TEST_PORT"));
        String secret=System.getenv("EMBER_TEST_SECRET");
        if(port<30000||port==33060||secret==null)throw new IllegalArgumentException();
        var config=new DbSettings(port,"emberdueltest","embercheck","");
        var db=new MySqlAccounts(config,secret);
        String a="旅人Alpha",b="旅人Beta";
        char[] pass="abc123".toCharArray();
        boolean first=args[0].equals("write");
        db.setup(first);
        if(first){
            check(db.register(a,pass,"10000000000")==REGISTERED);
            check(db.register(b,pass,"10000000001")==REGISTERED);
            check(db.login(a,pass)==SUCCESS);
            var store=db.saves();
            check(store.read().isEmpty());
            store.write(AUTO,0,SaveGame.capture(SaveTest.sample(a,7)));
            var manual=SaveTest.sample(a,2);
            manual.enter(manual.lane(0));manual.decide(0);manual.fight();
            manual.duel.enemy.HP=1;manual.duel.play(0);manual.duel.advance();
            store.write(MANUAL,0,SaveGame.capture(manual));
            check(db.login(b,pass)==SUCCESS);
            try{store.read();throw new AssertionError();}catch(SQLException expected){check("28000".equals(expected.getSQLState()));}
            check(db.saves().read().isEmpty());
            var ice=SaveTest.sample(b,1);
            ice.attune(Loadout.Style.RIME);
            ice.enter(0);ice.decide(0);ice.fight();
            ice.duel.play(1);ice.duel.counter();ice.duel.advance();
            db.saves().write(AUTO,0,SaveGame.capture(ice));
            var night=SaveTest.sample(b,29);
            night.enter(0);night.duel.play(1);night.duel.counter();night.duel.advance();
            db.saves().write(MANUAL,0,SaveGame.capture(night));
            check(db.login(a,"wrong".toCharArray())==WRONG_PASSWORD);
            TowerTest.blocked(db::saves);
        }else{
            check(db.login(b,pass)==SUCCESS);
            var beta=db.saves().read();check(beta.size()==2&&SaveGame.restore(b,beta.get(AUTO).payload()).duel.wins==1);
            var dragon=SaveGame.restore(b,beta.get(MANUAL).payload()).duel;
            check(dragon.foe==Duel.DRAGON&&dragon.interrupted&&dragon.round==2);
            var resumed=SaveGame.restore(b,beta.get(AUTO).payload());
            check(resumed.duel.kit.style()==Loadout.Style.RIME&&resumed.duel.effects.rounds()==1);
            check(db.login(a,pass)==SUCCESS);
            var rows=db.saves().read();check(rows.size()==2);
            check(Arrays.equals(rows.get(AUTO).payload(),SaveGame.capture(SaveTest.sample(a,7)).payload()));
            var other=new MySqlAccounts(config,secret);
            check(other.login(a,pass)==SUCCESS);
            var stale=other.saves();
            SwingUtilities.invokeAndWait(()->{
                SaveTest.login(db,a);check(ui.screen==HOME);
                SaveTest.act(59);check(ui.screen==ROUTE&&ui.d.wins==7&&ui.d.kit.selected(2)==Loadout.Skill.FLUX);
                SaveTest.act(4);SaveTest.act(64);SaveTest.act(60);check(ui.screen==WIN&&ui.d.rewardPending());
                SaveTest.act(15);check(!ui.d.rewardPending());SaveTest.act(10);check(ui.screen==ROUTE);
                SaveTest.act(4);SaveTest.act(64);SaveTest.act(63);SaveTest.act(63);
            });
            try{stale.write(AUTO,1,SaveGame.capture(SaveTest.sample(a,2)));throw new AssertionError();}
            catch(SQLException expected){check("40001".equals(expected.getSQLState()));}
            for(var e:db.saves().read().values()){
                var t=SaveGame.restore(a,e.payload());
                check(t.phase()==Tower.Phase.MAP&&t.floor()==4&&!t.duel.rewardPending());
            }
            check(db.login(b,pass)==SUCCESS);
            check(Arrays.equals(beta.get(AUTO).payload(),db.saves().read().get(AUTO).payload()));
        }
        System.out.println("PASS MySQL "+args[0]+" two accounts, separate slots");
    }
}
