package com.it.zuiwen.ui;

import java.awt.event.KeyEvent;
import java.util.Arrays;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.RaidView.*;

public class BattleHeaderIT {
    static void run()throws Exception{
        ui=example();
        ui.showScreen(GamePanel.Screen.RAID);
        var v=ui.raid;
        for(int map=0;map<3;map++){
            v.r=MotionIT.battle(map,new int[]{7,1,3}[map]);
            var r=v.r;
            var f=r.route.fight;
            f.enemyHp=f.enemyMax;
            r.gold=new int[]{268,30,0}[map];
            r.route.floor=new int[]{12,5,1}[map];
            r.route.threat=new int[]{62,22,0}[map];
            f.round=new int[]{14,2,3}[map];
            v.refresh();
            snap("battle-"+map,1440);
        }
        snap("compact",960);
        var r=v.r;
        for(int id:new int[]{0,1,3,4,5,7})r.kit.worn.add(RaidKit.relic(id));
        r.gold=123456;r.route.floor=20;r.route.threat=100;r.kit.clock=5;
        r.route.fight.round=100;
        v.refresh();
        snap("danger",960);
        var before=RaidCodec.encode(r);
        for(int w:new int[]{960,1440,2560}){
            frame(w);
            int edge=0;
            for(int id:new int[]{DECK,BACK,GUIDE,ABANDON}){
                var hit=ui.buttons.get(id);
                check(hit!=null&&hit.x>=edge&&hit.width>=90&&hit.height>=48);
                edge=hit.x+hit.width;
            }
            check(edge<=1440);
            ui.focus=DECK;
            if(w==1440)snap("hover",w);
            clickButton(DECK);check(v.deckOpen);
            ui.key(KeyEvent.VK_ESCAPE);check(!v.deckOpen);
            frame(w);clickButton(GUIDE);check(v.guide);
            ui.key(KeyEvent.VK_ESCAPE);check(!v.guide);
            frame(w);clickButton(ABANDON);check(v.pending!=null);
            ui.key(KeyEvent.VK_ESCAPE);check(v.pending==null&&v.battle());
            check(Arrays.equals(before,RaidCodec.encode(v.r)));
        }
        System.out.println("PASS battle header, three maps, shortcut hints, menu actions and unchanged save");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
