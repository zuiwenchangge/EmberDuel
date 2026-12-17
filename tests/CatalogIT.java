package com.it.zuiwen.ui;

import com.it.zuiwen.db.*;
import java.sql.SQLException;
import java.util.*;
import javax.swing.SwingUtilities;
import static java.awt.event.KeyEvent.*;
import static com.it.zuiwen.db.Accounts.Result.*;
import static com.it.zuiwen.db.SaveStore.Slot.*;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.SaveTest.*;

/** 两个独立 JVM，测试数据仅写入临时 SQLite 文件或指定的独立测试实例。 */
public final class CatalogIT {
    private static final String NAME="霜夜旅人",OTHER="拾穗者";
    private static final char[] PASS="abc123".toCharArray();
    static Journal book(Accounts db,String player)throws Exception{
        check(db.login(player,PASS)==SUCCESS);
        Journal j=new Journal(db.saves(),player);j.refresh(true);
        return j;
    }
    static void write(Accounts db)throws Exception{
        check(db.register(NAME,PASS,"10000000000")==REGISTERED);
        check(db.register(OTHER,PASS,"10000000001")==REGISTERED);
        var j=book(db,NAME);
        check(j.catalog().entries().isEmpty()&&j.catalog().total().equals(Career.Results.NONE));
        long rounds=0;
        for(var job:Loadout.Job.values()){
            var t=new Tower(NAME,new int[]{6,10,4},new Random(800+job.ordinal()),job);
            j.write(AUTO,SaveGame.capture(t));
            if(job==Loadout.Job.WARRIOR)check(j.catalog().entries().isEmpty());
            int n=switch(job){case WARRIOR->3;case ROGUE->5;case MAGE->30;};
            for(int i=1;i<=n;i++){
                int lane=t.lane(0);
                for(int k=0;k<t.routeCount();k++)
                    if(Duel.isElite(t.node(t.floor()-1,t.lane(k)).foe()))lane=t.lane(k);
                t.enter(lane);
                if(t.phase()==Tower.Phase.EVENT){
                    if(i==2&&job==Loadout.Job.WARRIOR){
                        j.write(AUTO,SaveGame.capture(t));
                        check(!j.catalog().entries().containsKey("FOE_"+t.current().foe()));
                    }
                    t.decide(0);t.fight();
                }
                var d=t.duel;
                if(i==1&&job==Loadout.Job.WARRIOR){
                    j.write(MANUAL,SaveGame.capture(t));
                    check(j.catalog().entries().containsKey("FOE_0")&&j.catalog().total().fights()==0);
                }
                d.round=1+i%5;rounds+=d.round;
                if(i==n&&n<30)d.hero.HP=0;
                else while(d.enemy.isAlive()){d.enemy.HP=1;d.play(0);}
                d.advance();
                var data=SaveGame.capture(t);j.write(AUTO,data);j.write(AUTO,data);
                if(!d.hero.isAlive())break;
                if(d.rewardPending())d.choose(Duel.Reward.REST);
                t.proceed();
            }
            if(n==30){
                Market shop=new Market(t);shop.buy(4);
                for(int k=0;k<3;k++)shop.buy(5);
                j.write(AUTO,SaveGame.capture(t));
            }
        }
        var c=j.catalog();
        check(c.total().equals(new Career.Results(38,36,rounds,1)));
        check(c.jobs().get("MAGE").fights()==30&&c.jobs().get("ROGUE").wins()==4);
        check(c.foes().get("霜镜女皇").wins()==1&&c.career().bosses()==3);
        check(c.entries().containsKey("SEAL")&&c.entries().containsValue(3));
        j.write(AUTO,SaveGame.capture(j.load(MANUAL)));
        check(c.equals(j.catalog()));
        var blank=book(db,OTHER);
        check(blank.catalog().entries().isEmpty()&&blank.catalog().total().fights()==0);
        try{j.catalog();throw new AssertionError();}catch(SQLException expected){check("28000".equals(expected.getSQLState()));}
        var stale=book(db,OTHER);
        blank.write(AUTO,SaveGame.capture(sample(OTHER,0)));
        try{stale.write(AUTO,SaveGame.capture(sample(OTHER,15)));throw new AssertionError();}
        catch(SQLException expected){check("40001".equals(expected.getSQLState()));}
        check(blank.catalog().entries().isEmpty());
        // 模拟升级前两个旧档位，未记逐场战绩，不推算虚构的胜率。
        db.saves().write(MANUAL,0,SaveGame.capture(sample(OTHER,8)));
        blank.refresh(true);blank.refresh(true);
        check(blank.catalog().entries().containsKey("PLATE")&&blank.catalog().total().fights()==0);
    }
    static void key(int k){ui.key(k);awaitForm(ui);}
    static void screens(Accounts db)throws Exception{
        login(db,NAME);act(64);check(ui.screen==SAVES);ui.reduced=true;
        act(60);check(ui.screen==PLAY);
        byte[] before=SaveGame.capture(ui.tower).payload();
        key(VK_G);check(ui.screen==CATALOG&&ui.catalog.data!=null);
        snap("catalog-monsters",1440);
        click(502,160);check(ui.catalog.group==3);key(VK_RIGHT);
        snap("catalog-queen",960);key(VK_RIGHT);snap("catalog-dragon",1440);
        key(VK_2);key(VK_RIGHT);key(VK_RIGHT);snap("catalog-gear",960);
        key(VK_F);key(VK_LEFT);check(ui.catalog.index==6);snap("catalog-relics",1440);
        key(VK_TAB);check(ui.catalog.tab==2);snap("catalog-stats",1440);snap("catalog-small",960);
        key(VK_F5);check(ui.catalog.tab==2);key(VK_ESCAPE);
        check(ui.screen==PLAY&&Arrays.equals(before,SaveGame.capture(ui.tower).payload()));
        key(VK_ESCAPE);act(CatalogView.OPEN);key(VK_G);check(ui.screen==MENU);
        act(68);act(CatalogView.OPEN);key(VK_ESCAPE);check(ui.screen==CAREER);
        ui.tower=sample(NAME,12);ui.d=ui.tower.duel;ui.showScreen(ROUTE);
        snap("catalog-map",960);clickButton(CatalogView.OPEN);awaitForm(ui);check(ui.screen==CATALOG);
        key(VK_ESCAPE);check(ui.screen==ROUTE);
        ui.tower=sample(NAME,19);ui.d=ui.tower.duel;ui.tower.enter(0);ui.showScreen(PLAY);
        key(VK_G);check(ui.catalog.index==10);key(VK_ESCAPE);check(ui.screen==PLAY&&ui.d.round==1);
        login(db,OTHER);key(VK_G);snap("catalog-partial",960);
        key(VK_3);snap("catalog-empty",960);
        var fake=new Fake(){
            public Career.Catalog catalog()throws SQLException{
                if(offline)throw new SQLException("offline","08001");
                return new Career.Catalog(Map.of(),Map.of(),Map.of(),Career.Results.NONE,new Career.Stats(0,0,0,0));
            }
        };
        ui.journal=new Journal(fake,OTHER);
        fake.offline=true;key(VK_F5);check(ui.catalog.data==null);
        snap("catalog-retry",960);fake.offline=false;key(VK_ENTER);check(ui.catalog.data!=null);
    }
    public static void main(String[] args)throws Exception{
        Accounts db;
        boolean mysql=args[0].startsWith("mysql");
        if(mysql){
            int port=Integer.parseInt(System.getenv("EMBER_TEST_PORT"));
            String secret=System.getenv("EMBER_TEST_SECRET");
            if(port<30000||port==33060||secret==null)throw new IllegalArgumentException();
            var server=new MySqlAccounts(new DbSettings(port,"emberdueltest","embercheck",""),secret);
            server.setup(false);db=server;
        }else{
            if(!DbSettings.HOME.toString().contains("local-it-"))throw new IllegalArgumentException();
            db=new SqliteAccounts(DbSettings.HOME.resolve("catalog.db"));
        }
        if(args[0].endsWith("write"))write(db);
        else{
            var c=book(db,NAME).catalog();
            check(c.total().fights()==38&&c.total().wins()==36&&c.entries().containsValue(3));
            check(c.entries().containsKey("SEAL")&&c.jobs().size()==3);
            if(!mysql)SwingUtilities.invokeAndWait(()->{try{screens(db);}catch(Exception e){throw new RuntimeException(e);}});
        }
        System.out.println("PASS catalog "+args[0]);
    }
}
