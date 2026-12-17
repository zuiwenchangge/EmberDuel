package com.it.zuiwen.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import static com.it.zuiwen.ui.Preview.*;

/** 从实际战斗和图鉴共同使用的模型生成全员预览。只使用测试旅途。 */
public class BestiaryIT {
    private static final int[][] CAST={{0,1,2,4},{3,5,6,10},{7,8,9,11}};
    private static void run()throws Exception{
        ui=example();
        ui.showScreen(GamePanel.Screen.RAID);
        var art=ui.arena.art;
        var v=ui.raid;
        var lineup=new BufferedImage(1440,1200,BufferedImage.TYPE_INT_RGB);
        var g=lineup.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int seen=0;
        for(int map=0;map<CAST.length;map++){
            var row=(Graphics2D)g.create(0,map*400,1440,400);
            row.translate(0,-184);
            Stage.backdrop(row,art,map,true);
            row.setColor(new Color(7,8,21,155));
            row.fillRect(0,514,1440,70);
            check(art.mapBosses[map].getHeight()>0);
            for(int col=0;col<4;col++){
                int id=CAST[map][col],x=col==3?1240:174+348*col;
                int sprite=Duel.sprite(id);
                var m=art.monsters[id];
                check(art.bodies[sprite]==m.idle()&&art.hurt[sprite]==m.hurt());
                check(art.attack[sprite]==m.strike()&&art.windup[sprite]==m.ready());
                seen|=1<<id;
                m.draw(row,x,Stage.RAID_FLOOR,m.raidSize(),0,false,false,false,false);
                Ink.text(row,Duel.foeName(id),x,548,Ink.KAI,29,Duel.isBoss(id)?Ink.GOLD:Ink.BONE);
                v.r=MotionIT.battle(new int[]{1,0,2}[map],id);
                v.r.map=map;
                var f=v.r.route.fight;
                f.enemyHp=f.enemyMax;
                v.refresh();
                check(v.battle());
                snap("foe-"+id,1440);
            }
            row.dispose();
        }
        check(seen==(1<<art.monsters.length)-1);
        g.dispose();
        ImageIO.write(lineup,"png",new File("evidence/lineup.png"));
        System.out.println("PASS all enemies, catalog poses, map bosses and raid portraits");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            try{run();}catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
