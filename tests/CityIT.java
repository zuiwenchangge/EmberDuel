package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;
import static com.it.zuiwen.ui.CityView.*;

public class CityIT {
    static void tap(int id){
        frame(960);assert ui.buttons.containsKey(id):id+" / "+ui.buttons.keySet()+" / "+ui.raid.error;
        clickButton(id);awaitForm(ui);assert ui.raid.error.isEmpty():ui.raid.error;
    }
    static void buy(){tap(APPLY);tap(YES);}
    static void verify()throws Exception{
        var db=RaidStoreIT.testDb();
        SaveTest.login(db,"远征旅人");ui.reduced=true;
        var store=db.saves();store.readRaid();
        Raid r=new Raid();r.bank=16000;
        for(int i=0;i<7;i++){
            r.vault.add(RaidFind.treasure(i,0));
            if(i<6)r.city.rows(r,0,0).get(i).run().run();
        }
        for(int j=0;j<3;j++)for(int t=0;t<4;t++)for(int n=0;n<3;n++)r.vault.add(RaidFind.treasure(t,j));
        store.writeRaid(0,RaidCodec.encode(r));
        snap("city-home",1440);
        tap(HomeView.VAULT);tap(CityView.EXHIBIT);
        assert ui.raid.cityOpen&&ui.raid.city.index==6;tap(BACK);
        tap(HomeView.CITY);
        var v=ui.raid;
        assert v.cityOpen;tap(ROW+6);snap("city-gallery",1440);
        tap(APPLY);tap(NO);
        assert store.readRaid().revision()==1&&v.r.city.total()==6;
        buy();assert v.r.city.complete(0);
        snap("city-complete",960);
        tap(TAB+1);snap("city-build",1440);buy();
        assert v.r.bank==15700&&v.r.city.level(0)==1;
        tap(ROW+2);buy();tap(ROW+3);buy();
        tap(TAB+2);tap(ROW+1);snap("city-orders",960);buy();
        assert v.r.city.delivered==1;
        tap(TAB+4);buy();tap(ROW+3);buy();buy();buy();
        tap(TAB+3);buy();tap(SECTION+2);snap("city-craft",960);buy();
        assert v.r.vault.stream().anyMatch(i->i.code==3&&i.card());
        tap(TAB+5);tap(NEXT);buy();assert v.r.city.stored()==1;
        tap(SECTION+1);buy();assert v.r.city.stored()==0;
        tap(BACK);ui.key(KeyEvent.VK_C);awaitForm(ui);
        assert v.cityOpen&&v.r.city.complete(0)&&v.r.city.delivered==1;
        tap(OPEN);assert v.selecting();
        tap(BACK);
        var revision=store.readRaid();r=RaidCodec.decode(revision.payload());
        r.depart();r.route.floor=10;r.route.title="营地";r.route.info="第 10 层营地";
        store.writeRaid(revision.revision(),RaidCodec.encode(r));
        tap(HomeView.CITY);frame(960);assert !ui.buttons.containsKey(APPLY);
        tap(OPEN);tap(FIRST+2);tap(YES);assert v.r.route.hidden;
        snap("city-boss",1440);
        tap(BACK);tap(HomeView.CITY);tap(TAB+4);frame(960);
        assert !ui.buttons.containsKey(APPLY);
        tap(OPEN);assert v.battle()&&v.r.route.hidden;
        System.out.println("CityIT OK");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{verify();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
