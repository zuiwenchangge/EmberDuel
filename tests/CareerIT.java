package com.it.zuiwen.ui;

import com.it.zuiwen.db.*;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.db.Accounts.Result.*;
import static com.it.zuiwen.db.SaveStore.Slot.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.SaveTest.act;

/** 仅用于独立实例。两个 JVM 分别创建战绩并检查重启后数据。 */
public final class CareerIT {
    private static final String NAME="落日旅人";
    private static final char[] PASSWORD="abc123".toCharArray();
    private static MySqlAccounts db;
    static Journal login(String name,boolean create)throws Exception{
        if(create)check(db.register(name,PASSWORD,"10000000000")==REGISTERED);
        check(db.login(name,PASSWORD)==SUCCESS);
        var journal=new Journal(db.saves(),name);
        journal.refresh(true);
        return journal;
    }
    private static void enter(Tower t){
        t.enter(t.lane(0));
        if(t.phase()==Tower.Phase.EVENT){t.decide(0);t.fight();}
    }
    private static void finish(Tower t,Journal book,boolean win)throws Exception{
        Duel d=t.duel;
        if(win){d.enemy.HP=1;d.play(0);if(d.revived&&d.enemy.isAlive()){d.enemy.HP=1;d.play(0);}}
        else d.hero.HP=0;
        d.advance();
        var save=SaveGame.capture(t);
        book.write(AUTO,save);
        if(win&&d.wins==1&&d.kit.job==Loadout.Job.MAGE)check(book.unlocked().contains(Career.Badge.FIRST));
        var unlocked=book.career(0,0).earned();
        book.write(AUTO,save);check(book.unlocked().isEmpty());
        if(d.rewardPending()){d.choose(Duel.Reward.REST);book.write(AUTO,SaveGame.capture(t));}
        check(book.career(0,0).earned().equals(unlocked));
    }
    private static void write()throws Exception{
        var book=login(NAME,true);
        check(book.career(0,0).rank()==0);
        var t=new Tower(NAME,new int[]{6,10,4},new Random(800),Loadout.Job.MAGE);
        for(int n=1;n<=10;n++){
            enter(t);
            if(n==3)book.write(MANUAL,SaveGame.capture(t));
            finish(t,book,true);t.proceed();
        }
        var before=book.career(0,0);
        check(before.battles()==10&&before.stats().total()==10&&before.stats().bosses()==1);
        t=book.load(MANUAL);
        finish(t,book,true);
        check(book.career(0,0).battles()==10&&book.career(0,0).stats().best()==10);
        t.proceed();enter(t);finish(t,book,false);
        // 新开两局，验证职业成就和相同楼层跨局累加。
        for(var job:List.of(Loadout.Job.WARRIOR,Loadout.Job.ROGUE)){
            t=new Tower(NAME,new int[]{6,10,4},new Random(450+job.ordinal()),job);
            enter(t);
            while(t.duel.enemy.isAlive()){
                var d=t.duel;
                d.play(d.damage(0)>=d.enemy.HP?0:1);
                if(d.enemy.isAlive())d.counter();
                d.advance();
            }
            book.write(AUTO,SaveGame.capture(t));
        }
        var end=book.career(0,0);
        check(end.battles()==13&&end.stats().total()==12&&end.earned().size()==5);
        check(end.earned().containsKey(Career.Badge.ALL_JOBS));
        check(end.history().size()==6&&book.career(0,2).history().size()==1);
        var stale=new Journal(db.saves(),NAME);
        stale.refresh(true);
        book.write(AUTO,SaveGame.capture(t));
        var staleTower=SaveTest.sample(NAME,19);enter(staleTower);
        staleTower.duel.enemy.HP=1;staleTower.duel.play(0);staleTower.duel.advance();
        try{stale.write(AUTO,SaveGame.capture(staleTower));throw new AssertionError();}
        catch(SQLException ex){check("40001".equals(ex.getSQLState()));}
        check(book.career(0,0).equals(end));
        int n=0;
        for(String other:List.of("守钟人","折光","WWWWWWWWWWWWWWWW","暮色","迟风","石桥","灰烬")){
            var alt=login(other,true);
            check(alt.career(0,0).battles()==0&&alt.career(0,0).earned().isEmpty());
            // 模拟 1.8 版留下的地图快照。导入时只恢复胜场，不凭空补造战斗。
            int wins=new int[]{21,10,8,6,5,4,2}[n++];
            db.saves().write(AUTO,0,SaveGame.capture(SaveTest.sample(other,wins)));
            alt.refresh(true);alt.refresh(true);
            var page=alt.career(0,0);
            check(page.stats().total()==wins&&page.battles()==0);
        }
        System.out.println("PASS career save, rewind, duplicate settlement, achievements, rollback, 1.8 import and privacy");
    }
    private static void read()throws Exception{
        var book=login(NAME,false);
        var page=book.career(0,0);
        check(page.rank()==2&&page.battles()==13&&page.stats().total()==12);
        check(page.earned().size()==5&&page.board().get(2).position()==2&&page.board().get(3).position()==4);
        check(book.career(1,1).rank()==2);
        check(book.career(1,1).board().stream().noneMatch(Career.Rank::self));
        SwingUtilities.invokeAndWait(()->{
            try{
                SaveTest.login(db,NAME);act(64);check(ui.screen==SAVES);
                snap("career-entry",960);click(865,29);awaitForm(ui);check(ui.screen==CAREER);
                snap("leaderboard",1440);snap("leaderboard-small",960);
                ui.key(KeyEvent.VK_2);snap("achievements",960);snap("achievements-full",1440);
                ui.key(KeyEvent.VK_3);snap("history",960);snap("history-full",1440);
                ui.key(KeyEvent.VK_PAGE_DOWN);awaitForm(ui);snap("history-next",960);
                ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==SAVES);
                act(59);check(ui.screen==WIN);
                act(68);act(75);check(ui.screen==WIN);act(10);check(ui.screen==ROUTE);
                act(4);snap("career-menu",960);act(68);act(75);check(ui.screen==MENU);
                act(5);check(ui.screen==ROUTE);
                check(db.register("晨曦旅者",PASSWORD,"10000000000")==REGISTERED);
                SaveTest.login(db,"晨曦旅者");ui.reduced=true;
                act(11);
                check(ui.screen==JOBS);act(68);act(71);snap("career-empty",960);
                act(75);act(43);
                for(int i=0;i<20;i++)act(i<6?21:i<16?23:25);
                act(12);act(35);act(1);act(1);
                check(ui.screen==WIN&&ui.journal.unlocked().contains(Career.Badge.FIRST));
                snap("badge-toast",960);
                act(68);act(71);act(75);check(ui.screen==WIN&&ui.d.wins==1);
                check(ui.journal.career(0,0).battles()==1);
                var fake=new SaveTest.Fake(){
                    @Override public Career.Page career(int board,int history)throws SQLException{
                        if(offline)throw new SQLException("offline","08001");
                        return new Career.Page(new Career.Stats(0,0,0,0),0,0,List.of(),Map.of(),0,List.of());
                    }
                };
                SaveTest.login(fake,NAME);fake.offline=true;act(68);snap("career-offline",960);
                check(ui.buttons.containsKey(74));fake.offline=false;act(74);snap("career-no-ranks",960);
                check(ui.buttons.containsKey(75));
                System.out.println("PASS Swing leaderboard, history, achievements and navigation");
            }catch(Exception ex){throw new RuntimeException(ex);}
        });
        var finalBook=login(NAME,false);
        finalBook.write(AUTO,SaveGame.capture(SaveTest.sample(NAME,30)));
        finalBook.refresh(true);
        check(finalBook.career(0,0).earned().size()==Career.Badge.values().length);
        System.out.println("PASS career persisted, tied ranks, personal rank, pagination and all badges");
    }
    public static void main(String[] args)throws Exception{
        int port=Integer.parseInt(System.getenv("EMBER_TEST_PORT"));
        String secret=System.getenv("EMBER_TEST_SECRET");
        if(port<30000||port==33060||secret==null)throw new IllegalArgumentException();
        db=new MySqlAccounts(new DbSettings(port,"emberdueltest","embercheck",""),secret);
        db.setup(false);
        if(args[0].equals("write"))write();else read();
    }
}
