package com.it.zuiwen.ui;

import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.db.SaveStore.Slot.AUTO;

public class HomeIT {
    static void tap(int id){
        frame(960);
        check(ui.buttons.containsKey(id));
        clickButton(id);awaitForm(ui);
    }
    static void escape(){
        ui.key(KeyEvent.VK_ESCAPE);awaitForm(ui);
    }
    static void verify()throws Exception{
        var db=RaidStoreIT.testDb();
        String name="远征旅人";
        SaveTest.login(db,name);
        ui.reduced=true;
        for(int width:new int[]{960,1440,1920}){
            snap("home-"+width,width);
            check(ui.buttons.keySet().containsAll(java.util.List.of(11,64,RaidView.OPEN,HomeView.VAULT,HomeView.LIBRARY,CatalogView.OPEN)));
            check(!ui.buttons.containsKey(59));
            for(var b:ui.buttons.entrySet()){
                check(new Rectangle(0,0,1440,810).contains(b.getValue()));
                for(var c:ui.buttons.entrySet())if(b.getKey()<c.getKey())check(!b.getValue().intersects(c.getValue()));
            }
        }
        tap(64);check(ui.screen==SAVES);tap(66);check(ui.screen==HOME);
        tap(11);check(ui.screen==JOBS);tap(5);check(ui.screen==HOME);
        tap(HomeView.SETTINGS);check(ui.screen==OPTIONS);
        tap(91);check(ui.speed==2);snap("home-options",1440);tap(5);
        tap(68);check(ui.screen==CAREER);escape();
        tap(CatalogView.OPEN);check(ui.screen==CATALOG);escape();check(ui.screen==HOME);
        tap(RaidView.OPEN);check(ui.raid.selecting());tap(RaidView.BACK);check(ui.screen==HOME);
        tap(HomeView.VAULT);check(ui.raid.homeVault);tap(RaidView.OPEN);
        check(ui.raid.selecting());escape();check(ui.screen==HOME);
        var store=db.saves();
        var r=new Raid();
        for(int i=0;i<14;i++)r.vault.add(RaidFind.treasure(i%7,i%3));
        r.vault.add(new RaidItem(20,true));
        store.writeRaid(0,RaidCodec.encode(r));
        tap(HomeView.VAULT);tap(RaidView.ITEM+4);snap("home-vault",1440);escape();
        check(ui.screen==HOME&&store.readRaid().revision()==1);
        r.depart();
        var actions=new java.util.ArrayList<RaidAction>();
        r.route.actions(actions);actions.get(0).run().run();
        check(r.route.fight!=null);
        store.writeRaid(1,RaidCodec.encode(r));
        tap(HomeView.VAULT);tap(RaidView.NEXT);
        check(ui.raid.selected==12&&ui.raid.actions.isEmpty());
        ui.key(KeyEvent.VK_1);ui.key(KeyEvent.VK_I);ui.key(KeyEvent.VK_SPACE);
        snap("home-vault-away",1440);
        tap(RaidView.LIBRARY);tap(RaidView.ITEM);
        check(ui.raid.cardOpen&&ui.raid.actions.isEmpty());
        ui.key(KeyEvent.VK_SPACE);ui.key(KeyEvent.VK_1);escape();
        check(!ui.raid.cardOpen&&ui.raid.homeVault&&store.readRaid().revision()==2);
        tap(RaidView.OPEN);check(ui.raid.battle());escape();
        check(ui.screen==HOME&&store.readRaid().revision()==2);
        frame(960);check(ui.buttons.containsKey(59));
        ui.key(KeyEvent.VK_DOWN);check(ui.focus==11);
        ui.key(KeyEvent.VK_DOWN);check(ui.focus==RaidView.OPEN);
        ui.key(KeyEvent.VK_ENTER);awaitForm(ui);check(ui.raid.battle());escape();
        store.write(AUTO,0,SaveGame.capture(SaveTest.sample(name,7)));
        tap(7);check(ui.screen==LOGIN);
        SaveTest.login(db,name);ui.reduced=true;
        // 旧版本可以同时存在两种进度。首次选择之前不写回任意一边。
        tap(59);escape();
        check(store.readRaid().revision()==2&&store.read().get(AUTO).revision()==1);
        tap(11);tap(HomeView.CONFIRM);check(ui.screen==ROUTE&&ui.d.wins==7);
        escape();check(ui.screen==MENU);tap(HomeView.RETURN);
        check(ui.screen==HOME&&ui.d==null);
        snap("home-continue",1440);
        tap(59);check(ui.screen==ROUTE&&ui.d.wins==7);
        System.out.println("PASS home, saves, mode selection, vault isolation, career, catalog, settings and return");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{verify();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
