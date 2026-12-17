package com.it.zuiwen.ui;

import javax.swing.*;
import java.awt.event.KeyEvent;
import static com.it.zuiwen.ui.Preview.*;
import static com.it.zuiwen.ui.SaveTest.*;
import static com.it.zuiwen.ui.GamePanel.Screen.*;

/** 用测试旅途覆盖地图的三章及交互状态，截图不接入真实存档。 */
public class MapArtTest {
    static void place(int wins)throws Exception{
        ui.tower=sample(PLAYER,wins);ui.d=ui.tower.duel;ui.player=PLAYER;
        ui.intro=ui.acting=false;ui.showScreen(ROUTE);ui.tick(400);
    }
    static void run()throws Exception{
        ui=example(0);ui.animatePages=true;
        ui.journal=new Journal(new SaveTest.Fake(),PLAYER);
        for(var job:Loadout.Job.values()){
            ui.tower=new Tower(PLAYER,new int[]{6,10,4},new java.util.Random(8),job);
            ui.d=ui.tower.duel;ui.player=PLAYER;
            ui.showScreen(ROUTE);ui.tick(400);snap("atlas-"+job,1440);
        }
        place(4);ui.focus=35;ui.tick(300);snap("atlas-choice",1440);
        place(0);frame(1440);
        var initial=SaveGame.capture(ui.tower).payload();
        var first=ui.buttons.get(40);
        check(first.y>450&&ui.buttons.get(TowerView.THIRD_NODE).x>first.x);
        clickButton(TowerView.UP);frame(1440);
        check(ui.buttons.get(40).y>first.y);
        for(int i=0;i<12;i++)ui.key(KeyEvent.VK_UP);
        snap("atlas-overview",1440);
        check(!ui.buttons.containsKey(40)&&!ui.buttons.containsKey(TowerView.UP));
        ui.key(KeyEvent.VK_SPACE);frame(1440);
        check(first.equals(ui.buttons.get(40))&&java.util.Arrays.equals(initial,SaveGame.capture(ui.tower).payload()));
        for(int i=0;i<10;i++){
            place(i);frame(960);
            for(int j=0;j<ui.tower.routeCount();j++)check(ui.buttons.containsKey(TowerView.nodeId(j)));
        }
        for(int i=0;i<3;i++){
            place(10*i);snap("atlas-start-"+i,1440);
            place(10*i+1);ui.focus=36;ui.tick(145);snap("atlas-fork-"+i,960);
            place(10*i+2);ui.reduced=true;snap("atlas-pass-"+i,960);ui.reduced=false;
            place(10*i+8);snap("atlas-ninth-"+i,960);
            place(10*i+9);snap("atlas-summit-"+i,960);
            for(int lane=0;lane<2;lane++){
                place(10*i+1);
                frame(1440);
                var node=ui.buttons.get(40+lane);
                check(node!=null&&ui.buttons.containsKey(35+lane));
                click((int)node.getCenterX(),(int)node.getCenterY());awaitForm(ui);
                check(ui.tower.phase()==Tower.Phase.EVENT&&ui.tower.visited(1)==lane);
            }
        }
        for(int width:new int[]{960,1440,1920}){
            place(0);frame(width);
            clickButton(TowerView.THIRD_NODE);awaitForm(ui);
            check(ui.screen==PLAY&&ui.d.foe==3&&ui.tower.visited(0)==2);
            place(0);ui.key(KeyEvent.VK_3);awaitForm(ui);
            check(ui.screen==PLAY&&ui.d.foe==3);
        }
        place(1);frame(960);clickButton(40);awaitForm(ui);check(ui.tower.phase()==Tower.Phase.EVENT);
        snap("atlas-event",1440);ui.key(KeyEvent.VK_1);awaitForm(ui);check(ui.tower.phase()==Tower.Phase.RESULT);
        snap("atlas-result",960);ui.key(KeyEvent.VK_ENTER);awaitForm(ui);check(ui.screen==PLAY);
        System.out.println("PASS: all chapter views, node click, event choice and battle entry");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{run();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
