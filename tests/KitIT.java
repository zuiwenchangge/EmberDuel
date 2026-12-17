package com.it.zuiwen.ui;

import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;
import static com.it.zuiwen.ui.RivalIT.tap;
import java.awt.event.KeyEvent;

public class KitIT {
    static void run()throws Exception{
        var db=RaidStoreIT.testDb();SaveTest.login(db,"远征旅人");
        var v=ui.raid;var r=new Raid();r.rng.setSeed(64);r.wanderer=true;r.depart();
        r.bag.add(RaidKit.stone());
        db.saves().readRaid();db.saves().writeRaid(0,RaidCodec.encode(r));
        ui.reduced=true;ui.activate(OPEN);awaitForm(ui);
        snap("kit-map",1440);tap(RELICS);snap("kit-relics",1440);
        tap(FIRST+1);tap(NO);assert !v.r.kit.chosen;
        tap(FIRST+1);tap(YES);assert v.r.kit.has(1);
        tap(FIRST+1);tap(YES);assert v.r.kit.worn.get(0).physical;
        tap(FIRST+1);assert !v.r.kit.has(1)&&v.r.safe.size()==1;
        ui.key(KeyEvent.VK_K);assert v.onMap();
        tap(REGION);ui.key(KeyEvent.VK_P);snap("kit-skills",960);
        tap(FIRST+1);tap(YES);tap(FIRST+2);tap(YES);
        ui.key(KeyEvent.VK_P);snap("kit-zone",1440);
        tap(FIRST+1);assert v.r.route.zone.turn==0;
        tap(BACK);ui.activate(OPEN);awaitForm(ui);
        assert v.r.route.zone.pos==1&&v.r.safe.size()==1&&v.r.kit.charges[1]==0;
        tap(ABANDON);tap(YES);
        assert v.r.vault.size()==1&&v.r.vault.get(0).relic();
        System.out.println("KitIT OK");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
