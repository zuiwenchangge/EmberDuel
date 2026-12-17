package com.it.zuiwen.ui;

import javax.swing.SwingUtilities;
import java.awt.event.KeyEvent;
import java.io.IOException;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.Preview.*;

/** 只通过配点、选路和游戏操作完成一整座塔。视频省略中间几场重复战斗。 */
public class Climb {
    interface Capture {void frame() throws IOException;}
    static void waitFrames(Capture capture,int count) throws IOException{
        for(int i=0;i<count;i++){
            ui.tick(40);
            if(capture!=null)capture.frame();
            else ui.sound.mix(new byte[1920]);
        }
    }
    static void run(Capture capture)throws IOException{
        ui.player="落日旅人";ui.showScreen(STATS);
        for(int i=0;i<20;i++)ui.activate(i<4?21:23);
        ui.activate(12);waitFrames(capture,94);check(!ui.chronicle.active());
        Tower t=ui.tower;
        Duel d=ui.d;
        boolean rage=false;
        for(int floor=1;floor<=10;floor++){
            check(ui.screen==ROUTE&&t.floor()==floor&&t.phase()==Tower.Phase.MAP);
            Capture map=floor==1||floor==2||floor==5||floor==10?capture:null;
            waitFrames(map,map==null?8:43);
            if(floor==10)snap("summit",960);
            if(floor==4||floor==7){
                ui.key(KeyEvent.VK_B);check(ui.screen==SHOP);
                ui.key(KeyEvent.VK_6);check(d.kit.bonus(0)==(floor==4?1:2));
                ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==ROUTE);
            }
            int option=0;
            for(int k=0;k<t.routeCount();k++)if(Duel.isElite(t.node(floor-1,t.lane(k)).foe())){option=k;break;}
            ui.key(KeyEvent.VK_1+option);
            if(floor>1&&floor<10){
                check(t.phase()==Tower.Phase.EVENT);
                if(floor==3){
                    ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==MENU);
                    ui.key(KeyEvent.VK_ESCAPE);check(ui.screen==ROUTE&&t.phase()==Tower.Phase.EVENT);
                }
                waitFrames(map,map==null?8:47);
                if(capture==null)snap("event-"+t.current().event().name(),960);
                int action=TowerTest.choice(t);
                ui.key(KeyEvent.VK_1+action);check(t.phase()==Tower.Phase.RESULT);
                waitFrames(map,map==null?8:29);
                ui.key(KeyEvent.VK_ENTER);
            }
            check(ui.screen==PLAY&&t.phase()==Tower.Phase.BATTLE&&d.wins==floor-1);
            System.out.println("floor "+floor+" hp="+d.hero.HP+" attack="+d.hero.attack+" mp="+d.hero.mp);
            Capture battle=floor==10?capture:null;
            waitFrames(battle,floor==10?110:29);check(!ui.chronicle.active());
            while(ui.screen==PLAY){
                check(!ui.acting&&!ui.intro);
                int action=TowerTest.action(d);
                if(d.boss()){
                    if(d.round==1)snap("boss",1440);
                    if(d.round==2)snap("bell",960);
                    if(d.enraged()&&!rage){snap("rage",960);rage=true;}
                    System.out.println("boss round "+d.round+" hp "+d.enemy.HP+" incoming "+d.threat());
                }
                ui.focus=Math.min(action,2);
                waitFrames(battle,14);
                if(action<3)ui.key(KeyEvent.VK_1+action);
                else {ui.key(KeyEvent.VK_4);ui.key(KeyEvent.VK_1+action-3);}
                check(ui.acting);
                waitFrames(battle,27);
                if(floor==10&&ui.acting&&d.round==2)snap("bell-fire",960);
                waitFrames(battle,13);
            }
            check(ui.screen==WIN&&d.wins==floor&&d.rewardPending()==(floor%3==0));
            if(d.rewardPending()){
                ui.key(KeyEvent.VK_ENTER);
                check(d.rewardPending());
                waitFrames(floor==3?capture:null,40);
                ui.activate(TowerTest.reward(d)==Duel.Reward.STRENGTH?14:15);
                check(!d.rewardPending());
            }
            waitFrames(floor==10?capture:null,45);
            if(floor==10)snap("cleared",960);
            ui.key(KeyEvent.VK_ENTER);
        }
        check(t.chapter()==2&&t.floor()==1&&d.wins==10&&ui.screen==ROUTE);
        check(ui.chronicle.playing());waitFrames(capture,96);
        ui.key(KeyEvent.VK_1);
        check(ui.screen==PLAY && d.wins==10 && !d.boss());
        System.out.println("PASS: 10 wins, 3 rewards, next tower");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            try{ui=example(0);ui.animatePages=true;run(null);}
            catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
