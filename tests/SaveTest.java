package com.it.zuiwen.ui;

import com.it.zuiwen.db.*;
import com.it.zuiwen.db.SaveStore.*;
import com.it.zuiwen.domain.Consumable;
import java.sql.SQLException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;

public class SaveTest {
    static final String PLAYER="落日旅人";
    static Tower copy(Tower t)throws IOException{
        byte[] raw=SaveGame.capture(t).payload();
        Tower restored=SaveGame.restore(t.duel.hero.name,raw);
        check(Arrays.equals(raw,SaveGame.capture(restored).payload()));
        for(int i=0;i<10;i++){
            check(t.count(i)==restored.count(i)&&t.visited(i)==restored.visited(i));
            for(int j=0;j<t.count(i);j++){
                check(t.node(i,j).equals(restored.node(i,j)));
                if(i>0)for(int k=0;k<t.count(i-1);k++)check(t.linked(i,k,j)==restored.linked(i,k,j));
            }
        }
        return restored;
    }
    static Tower sample(String name,int wins)throws IOException{
        Tower t=new Tower(name,new int[]{6,10,4},new Random(0),Loadout.Job.MAGE);
        for(int i=1;i<=wins;i++){
            t.enter(t.lane(t.floor()==1?0:t.routeCount()-1));
            if(t.phase()==Tower.Phase.EVENT){t=copy(t);t.decide(0);t=copy(t);t.fight();}
            Duel d=t.duel;
            d.enemy.HP=1;d.play(0);if(d.enemy.isAlive()){check(d.revived);d.enemy.HP=1;d.play(0);}d.advance();
            t=copy(t);d=t.duel;
            if(i%3==0){
                check(d.rewardPending());TowerTest.blocked(t::proceed);
                d.choose(Duel.Reward.STRENGTH);
                t=copy(t);check(!t.duel.rewardPending());
                int max=t.duel.hero.maxHP;
                t.duel.choose(Duel.Reward.STRENGTH);check(t.duel.hero.maxHP==max);
            }
            t.proceed();t=copy(t);
            if(i==2)t.selectSkill(1);
            if(i==5)t.selectSkill(3);
            if(i==7){
                for(var gear:Loadout.Item.values())
                    if(gear==Loadout.Item.PLATE||gear==Loadout.Item.CLOAK)
                        if(t.duel.kit.active(gear))t.equip(gear);
            }
        }
        return t;
    }
    static void mechanics()throws Exception{
        Tower t=sample(PLAYER,29);
        t.enter(0);Duel d=t.duel;d.enemy.HP=d.enemy.maxHP/2;d.advance();
        t=copy(t);check(t.duel.enraged()&&t.duel.threat()==d.threat());
        check(!t.duel.kit.active(Loadout.Item.PLATE)&&!t.duel.kit.active(Loadout.Item.CLOAK));
        d=t.duel;d.enemy.HP=1;d.play(0);d.advance();t=copy(t);
        check(t.duel.rewardPending()&&t.duel.boss());t.duel.choose(Duel.Reward.REST);
        t=copy(t);t.proceed();check(t.chapter()==4);
        for(var job:Loadout.Job.values()){
            Tower a=new Tower(PLAYER,new int[]{6,10,4},new Random(0),job);a.enter(0);
            a.duel.hero.packageList.add(new Consumable("桃子",10));
            a.duel.enemy.defending=true;
            Tower b=copy(a);check(b.duel.enemy.defending);
            for(Tower x:List.of(a,b)){
                x.duel.play(2);check(!x.duel.enemy.defending);x.duel.counter();x.duel.advance();
                x.duel.useFood(0);x.duel.counter();x.duel.advance();
                x.duel.enemy.HP=1;x.duel.play(0);x.duel.advance();x.proceed();
            }
            byte[] bytes=SaveGame.capture(a).payload();
            check(Arrays.equals(bytes,SaveGame.capture(b).payload()));
            try{SaveGame.restore("其他玩家",bytes);throw new AssertionError();}catch(IOException expected){}
            bytes[20]^=1;try{SaveGame.restore(PLAYER,bytes);throw new AssertionError();}catch(IOException expected){}
        }
        System.out.println("PASS: 30 wins, RNG, 3 jobs, equipment, alternate skills, paths, defense, boss, corruption and owner");
    }

    static class Fake implements Accounts,SaveStore {
        final Map<Slot,Entry> rows=new EnumMap<>(Slot.class);
        boolean offline;
        public SaveStore saves(){return this;}
        public Map<Slot,Entry> read()throws SQLException{
            if(offline)throw new SQLException("offline","08001");return rows;
        }
        public void write(Slot slot,long rev,Data data)throws SQLException{
            if(offline)throw new SQLException("offline","08001");
            rows.put(slot,new Entry(rev+1,LocalDateTime.now(),data.payload()));
        }
        public Result register(String name,char[] p,String phone){return Result.REGISTERED;}
        public Result lookup(String name){return Result.FOUND;}
        public Result verifyPhone(String name,String phone){return Result.PHONE_OK;}
        public Result reset(String name,String phone,char[] p){return Result.RESET;}
        public Result bind(String name,String phone){return Result.SUCCESS;}
        public Result login(String name,char[] p){return Result.SUCCESS;}
    }
    static void login(Accounts db,String player){
        ui=new GamePanel(new Random(0),db);ui.activate(7);
        ui.name.setText(player);ui.pass.setText("abc123");ui.code.setText(ui.codeText);ui.submit();awaitForm(ui);
        check(ui.screen==HOME);
    }
    static void act(int id){ui.activate(id);awaitForm(ui);}
    static void gui()throws Exception{
        Fake f=new Fake();login(f,PLAYER);
        act(11);
        check(ui.screen==JOBS);ui.reduced=true;ui.activate(45);
        for(int i=0;i<20;i++)ui.activate(i<6?21:i<16?23:25);
        act(12);check(f.rows.size()==1);
        act(35);act(1);check(ui.d.round==2);
        act(4);snap("save-menu",960);act(64);snap("save-empty",960);
        act(63);check(f.rows.size()==2);
        act(63);check(ui.confirmSave);act(66);
        f.write(Slot.AUTO,1,SaveGame.capture(sample(PLAYER,7)));
        login(f,PLAYER);act(64);check(ui.screen==SAVES);snap("saves-full",1440);snap("saves",960);
        click(728,194);check(ui.screen==ROUTE&&ui.d.wins==7);
        act(4);act(64);act(63);snap("save-confirm",960);act(66);
        act(60);check(ui.screen==PLAY&&ui.d.round==2);
        f.offline=true;act(4);act(64);check(ui.readFailed);snap("save-offline",960);
        f.offline=false;act(61);check(!ui.readFailed);
        act(66);act(5);ui.reduced=true;
        f.offline=true;act(1);check(!ui.busy);frame(960);check(ui.buttons.containsKey(67));
        f.offline=false;act(67);frame(960);check(!ui.buttons.containsKey(67));
        f.rows.get(Slot.AUTO).payload()[0]^=1;
        login(f,PLAYER);act(64);check(ui.screen==SAVES);snap("save-damaged",960);act(59);check(ui.screen==SAVES);
        act(60);check(ui.screen==PLAY&&ui.d.round==2);
        System.out.println("PASS: UI autosave, manual overwrite confirmation, resume, failed read/write and retry");
    }
    public static void main(String[] args)throws Exception{
        mechanics();
        SwingUtilities.invokeAndWait(()->{try{gui();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
