package com.it.zuiwen.ui;

import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.Random;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.Preview.*;

/** 不读取玩家存档，按真实窗口缩放验证战场留白与操作区域。 */
public final class ArenaHudTest {
    private static void press(int id, int width) {
        Rectangle r=ui.buttons.get(id);
        check(r!=null);
        click((int)(r.getCenterX()*width/1440), (int)(r.getCenterY()*width/1440));
    }

    private static void verify() throws Exception {
        ui=example();
        for(var job:Loadout.Job.values()) {
            ui.tower=new Tower("落日旅人",new int[]{6,10,4},new Random(8),job);
            ui.tower.enter(0);
            ui.d=ui.tower.duel;
            ui.d.special=true;
            ui.showScreen(PLAY);
            for(int width:new int[]{960,1440,1920}) {
                snap("hud-"+job+"-"+width,width);
                check(!ui.buttons.containsKey(92));
                for(Rectangle r:ui.buttons.values()) {
                    check(r.getMaxY()<=80 || r.y>=475);
                    check(new Rectangle(0,0,1440,810).contains(r));
                }
                for(int a:ui.buttons.keySet())for(int b:ui.buttons.keySet())
                    if(a<b)check(!ui.buttons.get(a).intersects(ui.buttons.get(b)));
                ui.key(KeyEvent.VK_V);check(ui.screen==PLAY);
                press(42,width);check(ui.screen==PROFILE);
                frame(width);check(!ui.buttons.containsKey(92));
                ui.key(KeyEvent.VK_V);check(ui.screen==PROFILE);ui.key(KeyEvent.VK_ESCAPE);
                frame(width);press(27,width);check(ui.screen==BAG);ui.key(KeyEvent.VK_ESCAPE);
                frame(width);ui.key(KeyEvent.VK_RIGHT);check(ui.focus==0);
                ui.focus=-1;
            }
            for(int i=0;i<3;i++){
                int width=960+480*i;
                if(i>0)ui.d.enemy.HP=ui.d.enemy.maxHP=1000;
                ui.focus=i;
                frame(width);
                check(ui.buttons.get(i).y>=475);
                press(i,width);check(ui.acting&&ui.card==i);
                frame(width);check(ui.buttons.isEmpty());
                if(i==0){
                    String prefix=job.name().toLowerCase(java.util.Locale.ROOT);
                    ui.tick(85);snap(prefix+"-ready",1440);
                    ui.tick(150);snap(prefix+"-action",1440);
                    ui.tick(950);snap(prefix+"-hit",1440);
                    ui.tick(345);
                }else ui.tick(1530);
                check(!ui.acting);
            }
        }
        ui.d.encounter(9);
        snap("hud-elite",960);
        ui.d.encounter(Duel.QUEEN);
        ui.d.enemy.defending=true;
        snap("hud-queen",960);
        ui.d.encounter(Duel.DRAGON);
        ui.d.hero.mp=0;
        snap("hud-dragon",1440);
        check(!ui.buttons.containsKey(1)&&!ui.buttons.containsKey(2));
        System.out.println("PASS arena layout, turn controls and skill hit areas at 960, 1440 and 1920");
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(()->{
            try{verify();}catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
