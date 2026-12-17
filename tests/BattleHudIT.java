package com.it.zuiwen.ui;

import java.awt.event.*;
import java.util.Arrays;
import java.util.List;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

public class BattleHudIT {
    static void mouse(int event,int x,int y){
        ui.dispatchEvent(new MouseEvent(ui,event,0,0,x,y,1,false,MouseEvent.BUTTON1));
    }
    static void run()throws Exception{
        ui=example();ui.showScreen(GamePanel.Screen.RAID);ui.reduced=false;
        var v=ui.raid;
        for(int i=0;i<3;i++){
            var r=v.r=MotionIT.battle(i,new int[]{7,1,3}[i]);
            var f=r.route.fight;
            f.enemyHp=f.enemyMax;f.round=i==0?4:3;
            r.gold=145;
            f.hand.clear();f.hand.addAll(switch(i){
                case 0 -> List.of(2,6,5,7,4);
                case 1 -> List.of(15,10,1,17,16);
                default -> List.of(18,22,1,21,20);
            });
            f.shield=i*2;
            if(i==0)f.sunder=2;
            if(i==1){f.mark=2;f.poison=3;}
            if(i==2){f.burn=2;f.cold=1;}
            v.refresh();ui.tick(1350);
            var original=RaidCodec.encode(r);
            snap("job-"+i,1440);
            mouse(MouseEvent.MOUSE_MOVED,1105,130);
            snap("intent-detail-"+i,1440);
            mouse(MouseEvent.MOUSE_MOVED,1087,574);
            if(i==1)snap("status",1440);
            mouse(MouseEvent.MOUSE_MOVED,0,0);
            for(int j=0;j<f.hand.size();j++){
                ui.focus=FIRST+j;frame(1440);
            }
            ui.focus=-1;check(Arrays.equals(original,RaidCodec.encode(r)));
            ui.clock=2970;snap("blink-"+i,1440);
            if(i!=1)continue;
            f.enemyHp=13;f.enemyShield=2;
            original=RaidCodec.encode(r);
            var hero=f.simulation();hero.play(0);
            check(hero.enemyHp==0&&hero.impacts.size()==2);
            mouse(MouseEvent.MOUSE_MOVED,350,700);check(ui.focus==FIRST);ui.tick(220);snap("preview",1440);
            mouse(MouseEvent.MOUSE_PRESSED,350,700);
            mouse(MouseEvent.MOUSE_DRAGGED,1090,344);
            check(v.held==0&&v.aimed()&&v.aiming);
            snap("aim",1440);
            mouse(MouseEvent.MOUSE_RELEASED,654,725);
            check(v.held<0&&!ui.busy&&v.motion==null);
            mouse(MouseEvent.MOUSE_PRESSED,350,700);
            mouse(MouseEvent.MOUSE_DRAGGED,1111,345);
            ui.key(KeyEvent.VK_ESCAPE);check(v.held<0&&v.battle()&&!ui.busy);
            check(Arrays.equals(original,RaidCodec.encode(r)));
            f.enemyHp=24;f.enemyShield=15;ui.focus=FIRST;snap("shield",1440);
            ui.focus=-1;mouse(MouseEvent.MOUSE_MOVED,0,0);
            var m=DiscardIT.begin(0);ui.tick(m.lastImpact()+42);snap("residual",1440);ui.tick(950);
        }
        v.r=MotionIT.battle(0,9);
        var f=v.r.route.fight;f.enemyHp=1;v.refresh();ui.focus=FIRST;
        check(f.preview(0).contains("复生"));snap("revive",960);
        ui.focus=-1;ui.reduced=true;f.energy=0;
        snap("empty-turn",960);
        check(f.effects(true).isEmpty());
        var db=RaidStoreIT.testDb();
        var store=db.saves();
        var duel=MotionIT.battle(1,7);
        var fight=duel.route.fight;
        fight.enemyHp=42;fight.mark=2;fight.hand.set(0,15);
        fight.enemyShield=2;
        check(store.readRaid()==null);
        store.writeRaid(0,RaidCodec.encode(duel));
        ui.player="远征旅人";ui.journal=new Journal(store,ui.player);
        ui.reduced=false;v.open(store);awaitForm(ui);
        check(v.error.isEmpty()&&v.battle());
        frame(960);
        mouse(MouseEvent.MOUSE_PRESSED,234,466);
        mouse(MouseEvent.MOUSE_DRAGGED,720,220);check(v.aimed()&&v.held==0);
        mouse(MouseEvent.MOUSE_RELEASED,720,220);
        awaitForm(ui);ui.tick(2000);
        var saved=store.readRaid();
        check(saved.revision()==2&&RaidCodec.decode(saved.payload()).route.fight.enemyHp==29);
        check(v.motion==null&&v.r.route.fight.hand.size()==4);
        System.out.println("PASS intents, status, drag cancellation, preview, isolated saves and drag to play");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
