package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;

public final class MonsterMotionTest {
    static void verify() throws Exception {
        ui=example();
        ui.reduced=false;
        ui.showScreen(GamePanel.Screen.RAID);
        var page=new BufferedImage(6*236,12*152,BufferedImage.TYPE_INT_RGB);
        var g=page.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        for(int i=0;i<=Duel.DRAGON;i++){
            var m=ui.arena.art.monsters[i];
            for(boolean heavy:new boolean[]{false,true}){
                int mask=0;
                for(int t=-248;t<370;t+=13){
                    mask|=1<<m.frame(t,true,false,false,heavy);
                    mask|=1<<m.frame(t,false,true,false,heavy);
                }
                check(mask==511);
                check(m.frame(-16,true,false,false,heavy)==3);
                check(m.frame(-1,false,true,false,heavy)==0);
                check(m.frame(0,false,true,false,heavy)==6);
                check(m.frame(235,false,true,true,heavy)==7);
                check(m.frame(355,false,true,false,heavy)==0);
            }
            var r=MotionIT.battle(i%3,i);
            var f=r.route.fight;
            f.enemyHp=f.enemyMax;
            if(Duel.isBoss(i))f.round=2;
            for(int pass=0;pass<2;pass++){
                var motion=new CombatMotion(r,pass==0?0:f.hand.size());
                r=RaidCodec.decode(RaidCodec.encode(r));
                var next=r.route.fight;
                if(pass==0)next.play(0);else next.end();
                ui.raid.r=r;ui.raid.refresh();ui.raid.motion=motion;
                motion.resolve(next);
                ui.advanceFrame(309);
                check(motion.visible()==f);
                frame(960);
                ui.advanceFrame(1);
                if(pass==1&&i==1){
                    check(motion.visible().hp==f.hp-3&&motion.visible()!=next);
                    frame(960);
                    ui.advanceFrame(Combo.GAP*5/4);
                }
                check(motion.visible()==next);
                check(pass==0?next.enemyHp<f.enemyHp:next.hp<f.hp);
                frame(960);
                int delay=motion.deal()==null?0:motion.deal().duration;
                ui.advanceFrame(Math.max(650,(delay*5+3)/4));
                check(ui.raid.motion==null);
                f=next;
            }
            for(int j=0;j<6;j++){
                int x=j*236,y=i*152;
                g.setColor(new Color(i%2==0?0x213345:0x192636));
                g.fillRect(x,y,236,152);
                int t=switch(j){case 0->-248;case 1->-140;case 2->-15;case 3->88;case 4->90;default->175;};
                m.draw(g,x+120,y+144,124,t,j>0&&j<4,j>=4,false,false);
            }
        }
        g.dispose();
        ImageIO.write(page,"png",new File("evidence/monster-sequence.png"));
        System.out.println("PASS twelve enemies, nine poses each, first hit, counters, settle and defeat");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{try{verify();}catch(Exception e){throw new RuntimeException(e);}});
    }
}
