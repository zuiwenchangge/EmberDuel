package com.it.zuiwen.ui;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.GamePanel.Screen.*;
import static com.it.zuiwen.ui.Preview.*;

public class HeroMotionTest {
    static void verify() throws Exception {
        ui=example();
        ui.reduced=false;
        ui.speed=1;
        var sheet=new BufferedImage(7*244,9*181,BufferedImage.TYPE_INT_RGB);
        var g=sheet.createGraphics();
        g.setColor(new java.awt.Color(0x202c40));
        g.fillRect(0,0,sheet.getWidth(),sheet.getHeight());
        for(var job:Loadout.Job.values()){
            int index=switch(job){case WARRIOR->0;case ROGUE->1;case MAGE->2;};
            var action=ui.arena.art.attacks[index];
            Set<Integer> poses=new HashSet<>();
            ui.tower=new Tower("落日旅人",new int[]{6,10,4},new Random(8),job);
            ui.tower.enter(0);
            ui.d=ui.tower.duel;
            ui.showScreen(PLAY);
            ui.d.enemy.HP=ui.d.enemy.maxHP=1000;
            ui.activate(0);
            check(ui.acting);
            for(int i=1;i<=50;i++){
                ui.advanceFrame(i*1000/60-(i-1)*1000/60);
                check(ui.elapsed==i*1000/60*4/5);
                check(ui.step==(i<20?0:1));
                double age=ui.elapsed*CombatMotion.IMPACT/265.;
                int frame=action.frame(age);
                if(poses.add(frame)){
                    int n=poses.size()-1;
                    var cell=(java.awt.Graphics2D)g.create(n%7*244,(index*3+n/7)*181,244,181);
                    cell.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                            java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    action.draw(cell,index==0?72:96,169,160,age);
                    cell.dispose();
                }
                if(i==18)snap("flow-"+index,960);
            }
            check(poses.size()==(index==1?13:14));
            if(index==1)action.idle(g,6*244+96,5*181-12,160);
            check(action.reaction(0,false,true,false)==14);
            check(action.reaction(80,false,false,true)==16);
            check(action.reaction(133,false,false,false)==18);
            check(action.reaction(369,true,false,false)==-1);
            int[] times={8,74,113,142,192,234,365};
            for(int i=0;i<times.length;i++){
                var cell=(java.awt.Graphics2D)g.create(i*244,(index*3+2)*181,244,181);
                cell.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                        java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                action.react(cell,119,169,160,times[i],false,false,false);
                cell.dispose();
            }
            ui.advanceFrame(244);
            check(ui.step==1);
            frame(960);
            ui.advanceFrame(273);
            check(ui.step==2);
            snap("flow-react-"+index,960);
            ui.advanceFrame(1100);
            check(!ui.acting);
        }
        g.dispose();
        ImageIO.write(sheet,"png",new File("evidence/flow-sequence.png"));
        System.out.println("PASS attack transitions, full block, recoil, real-time 1x, hit timing and turn completion");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{verify();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
