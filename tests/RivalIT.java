package com.it.zuiwen.ui;

import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

public class RivalIT {
    static void tap(int id){
        frame(960);
        assert ui.buttons.containsKey(id):id+" / "+ui.buttons.keySet()+" / "+ui.raid.error;
        clickButton(id);awaitForm(ui);assert ui.raid.error.isEmpty():ui.raid.error;
    }
    static void run()throws Exception{
        var db=RaidStoreIT.testDb();
        SaveTest.login(db,"远征旅人");
        var v=ui.raid;
        var r=new Raid();r.rng.setSeed(64);r.wanderer=true;r.depart();
        db.saves().readRaid();db.saves().writeRaid(0,RaidCodec.encode(r));
        ui.reduced=true;
        ui.activate(OPEN);awaitForm(ui);
        snap("rival-entry",960);
        tap(REGION);snap("rival-zone",1440);
        int first=FIRST+v.r.route.zone.count();
        tap(FIRST+1);snap("rival-contact",960);
        assert v.r.route.zone.turn==1;
        tap(BAG);tap(BAG);assert v.r.route.zone.turn==1;
        tap(first+4);tap(NO);tap(first+4);tap(YES);
        assert v.battle();snap("rival-battle",1440);
        var intent=v.r.route.fight.intent();
        tap(BACK);ui.activate(OPEN);awaitForm(ui);
        assert intent.equals(v.r.route.fight.intent());
        ui.reduced=false;
        tap(FIRST+v.r.route.fight.hand.size());
        assert v.motion!=null;
        ui.tick(280);frame(1440);ui.tick(1300+v.motion.extra());
        assert v.motion==null&&!v.r.route.fight.history.isEmpty();
        snap("rival-history",960);
        var f=v.r.route.fight;
        f.enemyHp=1;f.enemyShield=0;f.hand.clear();f.hand.add(0);v.refresh();
        tap(FIRST);ui.tick(300);frame(960);ui.tick(1500);
        assert v.r.route.searching();
        if(v.salvage.scanning())ui.key(java.awt.event.KeyEvent.VK_SPACE);
        snap("rival-loot",960);
        tap(FIRST);
        if(v.r.route.remaining()>0){tap(FIRST+v.actions.size()-1);tap(YES);}
        tap(first+2);tap(YES);
        assert v.onMap()&&!v.r.route.canExplore();
        System.out.println("RivalIT OK");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
