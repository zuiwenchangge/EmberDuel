package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import java.util.*;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;
import static com.it.zuiwen.ui.Practice.*;
import static com.it.zuiwen.ui.RivalIT.tap;

public class PracticeIT {
    static void run()throws Exception{
        var db=RaidStoreIT.testDb();
        var r=new Raid();r.depart();r.gold=1200;r.bag.add(RaidKit.stone());
        var store=db.saves();store.readRaid();store.writeRaid(0,RaidCodec.encode(r));
        var original=store.readRaid();
        SaveTest.login(db,"远征旅人");
        var v=ui.raid;ui.reduced=true;
        snap("forms-home",960);
        tap(HomeView.TRAINING);assert v.practice!=null;
        var t=v.practice;
        snap("forms-practice",1440);
        var art=new HashSet<java.awt.image.BufferedImage>();
        for(int job=0;job<3;job++){
            tap(JOB+job);
            for(int id=33;id<60;id++)if(Forms.job(id)==job){
                var pic=v.paint.cardArt(id);assert pic!=null&&art.add(pic);
                assert pic==v.paint.cardArt(id+100);
            }
            for(int i=0;i<4;i++){
                tap(STYLE+i);tap(PRESET);assert t.cards.contains(Forms.line(job,i)+3);
                tap(START);assert v.battle()&&v.r.route.fight.hand.size()==5;
                assert v.r.route.fight.dummy&&v.r.route.fight.attack()==0;
                tap(BACK);
            }
            tap(STYLE+2);tap(PRESET);
            snap("forms-job-"+job,960);
        }
        assert art.size()==27;
        tap(TARGET_PREV);tap(STYLE+3);tap(PRESET);tap(START);
        snap("forms-arena",1440);
        tap(BACK);tap(TARGET);
        tap(STYLE+3);tap(ADD);tap(REMOVE+10);
        tap(CLEAR);frame(960);assert !ui.buttons.containsKey(START);
        for(int i=0;i<5;i++)tap(ADD);
        tap(TARGET);tap(RELIC_PREV);assert t.relic==7;
        tap(RELIC);assert t.relic==-1;
        tap(START);var hand=List.copyOf(v.r.route.fight.hand);
        ui.reduced=false;ui.key(KeyEvent.VK_1);
        assert v.motion!=null;
        ui.tick(290);frame(1440);ui.tick(2500);
        assert v.motion==null&&t.damage==5;
        ui.reduced=true;
        tap(ABANDON);assert t.damage==0&&hand.equals(v.r.route.fight.hand);
        tap(DECK);tap(BACK);
        snap("forms-fight",1440);
        for(int i=0;i<20&&!t.ended(v.r);i++){
            var f=v.r.route.fight;
            if(f.energy==0||f.hand.isEmpty())ui.key(KeyEvent.VK_SPACE);else ui.key(KeyEvent.VK_1);
        }
        assert t.ended(v.r)&&t.damage==32&&t.peak==15:t.damage+" / "+t.peak;
        snap("forms-report",960);
        tap(START);tap(BACK);tap(BACK);
        assert ui.screen==GamePanel.Screen.HOME&&v.practice==null;
        var after=store.readRaid();
        assert original.revision()==after.revision()&&Arrays.equals(original.payload(),after.payload());
        ui.key(KeyEvent.VK_T);assert v.practice!=null;tap(BACK);
        tap(OPEN);assert v.onMap()&&v.r.gold==1200&&v.r.bag.size()==1;
        tap(ABANDON);tap(YES);
        tap(PICK_HERO);snap("forms-starter",1440);
        for(int i=3;i<6;i++){
            tap(v.starterId(i));assert v.step==Step.PACK&&v.r.starter==v.r.starters()[i];
            tap(BACK);
        }
        System.out.println("PASS training, 12 presets, 27 illustrations, real combat, deck, retry, report, save isolation and starters");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
